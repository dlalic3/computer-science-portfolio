import com.sun.net.httpserver.*;
import java.io.*;
import java.net.*;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.Executors;

public class HealthApi {
    record Project(int id,String name,String status){}
    static final List<Project> PROJECTS=List.of(new Project(101,"Kitchen refresh","ACTIVE"),new Project(102,"Deck inspection","PLANNED"));
    static String jsonString(String raw){
        StringBuilder out=new StringBuilder("\"");
        for(char c:raw.toCharArray()){
            switch(c){case '"' -> out.append("\\\"");case '\\' -> out.append("\\\\");case '\n' -> out.append("\\n");case '\r' -> out.append("\\r");case '\t' -> out.append("\\t");default -> {if(c<32)out.append(String.format("\\u%04x",(int)c));else out.append(c);}}
        }return out.append('"').toString();
    }
    static String json(Project p){return "{\"id\":"+p.id()+",\"name\":"+jsonString(p.name())+",\"status\":"+jsonString(p.status())+"}";}
    static void send(HttpExchange ex,int status,String body)throws IOException{
        byte[] data=body.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type","application/json; charset=utf-8");
        ex.getResponseHeaders().set("Cache-Control","no-store");
        ex.sendResponseHeaders(status,data.length);
        try(OutputStream os=ex.getResponseBody()){os.write(data);}
    }
    static HttpServer start(int port)throws IOException{
        HttpServer server=HttpServer.create(new InetSocketAddress("127.0.0.1",port),0);
        server.createContext("/",ex->{
            try{
                if(!ex.getRequestMethod().equals("GET")){ex.getResponseHeaders().set("Allow","GET");send(ex,405,"{\"error\":\"method not allowed\"}");return;}
                String path=ex.getRequestURI().getPath();
                if(path.equals("/health"))send(ex,200,"{\"status\":\"UP\"}");
                else if(path.equals("/projects"))send(ex,200,"["+String.join(",",PROJECTS.stream().map(HealthApi::json).toList())+"]");
                else if(path.matches("/projects/[0-9]+")){
                    try{
                        int id=Integer.parseInt(path.substring("/projects/".length()));
                        Optional<Project> p=PROJECTS.stream().filter(x->x.id()==id).findFirst();
                        if(p.isPresent())send(ex,200,json(p.get()));else send(ex,404,"{\"error\":\"project not found\"}");
                    }catch(NumberFormatException e){send(ex,400,"{\"error\":\"invalid id\"}");}
                }else send(ex,404,"{\"error\":\"route not found\"}");
            }finally{ex.close();}
        });
        server.start();return server;
    }
    static void check(boolean condition,String message){if(!condition)throw new AssertionError(message);System.out.println("PASS "+message);}
    static HttpResponse<String> request(HttpClient c,int port,String method,String path)throws Exception{
        return c.send(HttpRequest.newBuilder(URI.create("http://127.0.0.1:"+port+path)).method(method,HttpRequest.BodyPublishers.noBody()).build(),HttpResponse.BodyHandlers.ofString());
    }
    static void test()throws Exception{
        HttpServer s=start(0);int port=s.getAddress().getPort();
        try{
            HttpClient c=HttpClient.newHttpClient();
            var health=request(c,port,"GET","/health");
            check(health.statusCode()==200&&health.body().contains("UP"),"health endpoint");
            check(health.headers().firstValue("Content-Type").orElse("").startsWith("application/json"),"JSON headers");
            check(request(c,port,"GET","/projects").body().contains("Deck inspection"),"project listing");
            check(request(c,port,"GET","/projects/101").body().contains("\"id\":101"),"project detail");
            check(request(c,port,"GET","/projects/999").statusCode()==404,"missing project");
            check(request(c,port,"GET","/projects/999999999999999").statusCode()==400,"invalid ID");
            check(request(c,port,"POST","/projects").statusCode()==405,"unsupported method");
            check(request(c,port,"GET","/not-here").statusCode()==404,"unknown route");
            check(jsonString("a\"b\\c").equals("\"a\\\"b\\\\c\""),"JSON escaping");
        }finally{s.stop(0);}
    }
    public static void main(String[] args)throws Exception{
        if(args.length>0&&args[0].equals("--test")){test();return;}
        int port=args.length>0?Integer.parseInt(args[0]):8080;
        try{HttpServer s=start(port);Runtime.getRuntime().addShutdownHook(new Thread(()->s.stop(0)));System.out.println("Listening on http://127.0.0.1:"+s.getAddress().getPort());}
        catch(BindException e){System.err.println("Port "+port+" is in use. Choose a free port, e.g. 8081.");System.exit(1);}
    }
}
