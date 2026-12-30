import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;
import java.util.logging.Logger;

public class RenovationApp {
    static final Logger LOG = Logger.getLogger(RenovationApp.class.getName());
    record Customer(int id, String name, String email) {}
    record Project(int id, int customerId, String name, String status) {}
    record Line(String description, String kind, int quantity, BigDecimal price) {
        Line {
            description = required(description, "Description");
            if (!Set.of("SERVICE", "MATERIAL").contains(kind)) throw new IllegalArgumentException("Invalid line type");
            if (quantity <= 0 || price.signum() < 0 || price.scale() > 2) throw new IllegalArgumentException("Use a positive quantity and nonnegative price with at most 2 decimal places");
        }
        BigDecimal total() { return price.multiply(BigDecimal.valueOf(quantity)).setScale(2, RoundingMode.HALF_UP); }
    }
    record Invoice(int id, int projectId, LocalDate issued, List<Line> lines) {
        Invoice { lines = List.copyOf(lines); if (lines.isEmpty()) throw new IllegalArgumentException("Invoice requires at least one line"); }
        BigDecimal total() { return lines.stream().map(Line::total).reduce(new BigDecimal("0.00"), BigDecimal::add); }
    }
    interface Store extends AutoCloseable {
        Customer addCustomer(String name, String email) throws SQLException;
        Project addProject(int customer, String name) throws SQLException;
        Invoice addInvoice(int project, List<Line> lines) throws SQLException;
        List<Customer> customers() throws SQLException;
        List<Project> projects() throws SQLException;
        List<Invoice> invoices() throws SQLException;
        void updateStatus(int project, String status) throws SQLException;
        default void close() throws SQLException {}
    }
    static String required(String value, String field) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(field + " is required");
        return value.strip();
    }
    static String email(String s) {
        s = required(s, "Email");
        if (!s.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) throw new IllegalArgumentException("Invalid email");
        return s;
    }
    static String status(String s) {
        if (!Set.of("PLANNED", "ACTIVE", "COMPLETED").contains(s)) throw new IllegalArgumentException("Invalid status");
        return s;
    }
    static class MemoryStore implements Store {
        final Map<Integer,Customer> customers = new LinkedHashMap<>();
        final Map<Integer,Project> projects = new LinkedHashMap<>();
        final Map<Integer,Invoice> invoices = new LinkedHashMap<>();
        public Customer addCustomer(String name, String email) {
            Customer c = new Customer(customers.size()+1, required(name,"Name"), email(email)); customers.put(c.id(),c); return c;
        }
        public Project addProject(int customer, String name) {
            if (!customers.containsKey(customer)) throw new IllegalArgumentException("Customer not found");
            Project p = new Project(projects.size()+1,customer,required(name,"Name"),"PLANNED"); projects.put(p.id(),p); return p;
        }
        public Invoice addInvoice(int project,List<Line> lines) {
            if (!projects.containsKey(project)) throw new IllegalArgumentException("Project not found");
            Invoice i = new Invoice(invoices.size()+1, project,LocalDate.now(),lines); invoices.put(i.id(),i); return i;
        }
        public List<Customer> customers(){return List.copyOf(customers.values());}
        public List<Project> projects(){return List.copyOf(projects.values());}
        public List<Invoice> invoices(){return List.copyOf(invoices.values());}
        public void updateStatus(int id,String value){
            Project p=projects.get(id); if(p==null)throw new IllegalArgumentException("Project not found");
            projects.put(id,new Project(id,p.customerId(),p.name(),status(value)));
        }
    }
    static class JdbcStore implements Store {
        final Connection db;
        JdbcStore(String url, String user, String pass) throws SQLException { db=DriverManager.getConnection(url,user,pass); }
        int insert(String sql, Object... args) throws SQLException {
            try(PreparedStatement ps=db.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS)){
                for(int i=0;i<args.length;i++)ps.setObject(i+1,args[i]);
                ps.executeUpdate();
                try(ResultSet rs=ps.getGeneratedKeys()){if(rs.next())return rs.getInt(1);throw new SQLException("Missing generated id");}
            }
        }
        public Customer addCustomer(String name,String mail)throws SQLException {
            name=required(name,"Name");mail=email(mail);
            return new Customer(insert("INSERT INTO customers(name,email) VALUES(?,?)",name,mail),name,mail);
        }
        public Project addProject(int customer,String name)throws SQLException {
            name=required(name,"Name");
            return new Project(insert("INSERT INTO projects(customer_id,name,status) VALUES(?,?,'PLANNED')",customer,name),customer,name,"PLANNED");
        }
        public Invoice addInvoice(int project,List<Line> lines)throws SQLException {
            List<Line> snapshot=List.copyOf(lines);if(snapshot.isEmpty())throw new IllegalArgumentException("Invoice requires at least one line");
            LocalDate day=LocalDate.now();db.setAutoCommit(false);
            try{
                int id=insert("INSERT INTO invoices(project_id,issued) VALUES(?,?)",project,day);
                try(PreparedStatement ps=db.prepareStatement("INSERT INTO invoice_lines(invoice_id,description,kind,quantity,unit_price) VALUES(?,?,?,?,?)")){
                    for(Line l:snapshot){
                        ps.setInt(1,id);ps.setString(2,l.description());ps.setString(3,l.kind());ps.setInt(4,l.quantity());ps.setBigDecimal(5,l.price());ps.addBatch();
                    }
                    ps.executeBatch();
                }
                db.commit();return new Invoice(id,project,day,snapshot);
            }catch(SQLException|RuntimeException e){db.rollback();throw e;}finally{db.setAutoCommit(true);}
        }
        public List<Customer> customers()throws SQLException {
            List<Customer> out=new ArrayList<>();
            try(PreparedStatement s=db.prepareStatement("SELECT id,name,email FROM customers ORDER BY id");ResultSet r=s.executeQuery()){
                while(r.next())out.add(new Customer(r.getInt(1),r.getString(2),r.getString(3)));
            }return out;
        }
        public List<Project> projects()throws SQLException {
            List<Project> out=new ArrayList<>();
            try(PreparedStatement s=db.prepareStatement("SELECT id,customer_id,name,status FROM projects ORDER BY id");ResultSet r=s.executeQuery()){
                while(r.next())out.add(new Project(r.getInt(1),r.getInt(2),r.getString(3),r.getString(4)));
            }return out;
        }
        public List<Invoice> invoices()throws SQLException {
            List<Invoice> out=new ArrayList<>();
            try(PreparedStatement s=db.prepareStatement("SELECT id,project_id,issued FROM invoices ORDER BY id");ResultSet r=s.executeQuery()){
                while(r.next()){
                    List<Line> lines=new ArrayList<>();
                    try(PreparedStatement q=db.prepareStatement("SELECT description,kind,quantity,unit_price FROM invoice_lines WHERE invoice_id=? ORDER BY id")){
                        q.setInt(1,r.getInt(1));
                        try(ResultSet t=q.executeQuery()){while(t.next())lines.add(new Line(t.getString(1),t.getString(2),t.getInt(3),t.getBigDecimal(4)));}
                    }
                    out.add(new Invoice(r.getInt(1),r.getInt(2),r.getDate(3).toLocalDate(),lines));
                }
            }return out;
        }
        public void updateStatus(int id,String value)throws SQLException {
            try(PreparedStatement s=db.prepareStatement("UPDATE projects SET status=? WHERE id=?")){
                s.setString(1,status(value));s.setInt(2,id);if(s.executeUpdate()==0)throw new IllegalArgumentException("Project not found");
            }
        }
        public void close()throws SQLException{db.close();}
    }
    static void seedDemo(Store s)throws SQLException {
        Customer c=s.addCustomer("Morgan Example","morgan@example.test");
        Project p=s.addProject(c.id(),"Kitchen cabinet refresh");
        s.updateStatus(p.id(),"ACTIVE");
        s.addInvoice(p.id(),List.of(new Line("Cabinet installation","SERVICE",6,new BigDecimal("85.00")),new Line("Hardware kit","MATERIAL",3,new BigDecimal("24.50"))));
    }
    static void report(Store s)throws SQLException {
        s.projects().forEach(System.out::println);
        BigDecimal total=BigDecimal.ZERO;
        for(Invoice i:s.invoices()){System.out.printf("Invoice %d | Project %d | %s | $%s%n",i.id(),i.projectId(),i.issued(),i.total());total=total.add(i.total());}
        System.out.println("Total invoiced: $"+total.setScale(2));
    }
    static String ask(Scanner in,String label){System.out.print(label+": ");return in.nextLine();}
    static void menu(Store s)throws SQLException {
        Scanner in=new Scanner(System.in);
        while(true){
            System.out.println("\n1 Customer | 2 Project | 3 Invoice | 4 Update status | 5 Report | 6 Customers | 0 Exit");
            if(!in.hasNextLine())return;
            String choice=ask(in,"Choice");
            try{
                switch(choice){
                    case "1" -> System.out.println(s.addCustomer(ask(in,"Name"),ask(in,"Email")));
                    case "2" -> System.out.println(s.addProject(Integer.parseInt(ask(in,"Customer ID")),ask(in,"Project name")));
                    case "3" -> {
                        int id=Integer.parseInt(ask(in,"Project ID"));List<Line> lines=new ArrayList<>();
                        while(true){
                            String desc=ask(in,"Line description (blank to finish)");if(desc.isBlank())break;
                            lines.add(new Line(desc,ask(in,"SERVICE or MATERIAL").toUpperCase(Locale.ROOT),Integer.parseInt(ask(in,"Quantity")),new BigDecimal(ask(in,"Unit price"))));
                        }
                        System.out.println("Invoice total: $"+s.addInvoice(id,lines).total());
                    }
                    case "4" -> s.updateStatus(Integer.parseInt(ask(in,"Project ID")),ask(in,"PLANNED, ACTIVE, COMPLETED").toUpperCase(Locale.ROOT));
                    case "5" -> report(s);
                    case "6" -> s.customers().forEach(System.out::println);
                    case "0" -> {return;}
                    default -> System.out.println("Choose an option from 0 to 6.");
                }
            }catch(IllegalArgumentException e){System.out.println("Invalid input: "+e.getMessage());}
            catch(SQLException e){LOG.warning("Database operation failed; SQLState="+e.getSQLState());System.out.println("Database action failed. Review connection and referenced IDs.");}
        }
    }
    static void check(boolean b,String name){if(!b)throw new AssertionError(name);System.out.println("PASS "+name);}
    static void reject(Runnable r,String name){try{r.run();throw new AssertionError(name);}catch(IllegalArgumentException e){System.out.println("PASS "+name);}}
    static void test()throws SQLException {
        MemoryStore s=new MemoryStore();seedDemo(s);
        check(s.customers().size()==1,"customer created");
        check(s.projects().get(0).status().equals("ACTIVE"),"status updated");
        check(s.invoices().get(0).total().equals(new BigDecimal("583.50")),"invoice total");
        reject(()->s.addCustomer("","x@example.test"),"reject empty customer");
        reject(()->s.addCustomer("X","bad"),"reject invalid email");
        reject(()->s.addProject(99,"Unknown"),"reject missing customer");
        reject(()->s.addInvoice(1,List.of()),"reject empty invoice");
reject(() -> s.addInvoice(99, List.of(
    new Line("Demo service", "SERVICE", 1, new BigDecimal("25.00"))
)), "reject missing project");
        reject(()->new Line("Part","MATERIAL",0,BigDecimal.ONE),"reject quantity");
        reject(()->new Line("Part","MATERIAL",1,new BigDecimal("-1.00")),"reject negative price");
        reject(()->s.updateStatus(1,"BAD"),"reject invalid status");
    }
    public static void main(String[] args)throws Exception {
        String mode=args.length==0?"--demo":args[0];
        switch(mode){
            case "--test" -> test();
            case "--demo" -> {try(Store s=new MemoryStore()){seedDemo(s);report(s);}}
            case "--memory" -> {try(Store s=new MemoryStore()){menu(s);}}
            case "--db" -> {
                String url=System.getenv("RENOVATION_DB_URL"),user=System.getenv("RENOVATION_DB_USER"),pass=System.getenv("RENOVATION_DB_PASSWORD");
                if(url==null||user==null||pass==null)throw new IllegalArgumentException("Set RENOVATION_DB_URL, RENOVATION_DB_USER, RENOVATION_DB_PASSWORD");
                try(Store s=new JdbcStore(url,user,pass)){menu(s);}
            }
            default -> System.out.println("Use --demo, --test, --memory, or --db");
        }
    }
}
