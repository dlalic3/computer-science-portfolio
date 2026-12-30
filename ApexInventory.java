import java.util.*;

public class ApexInventory {
    abstract static class WarehouseEntity {
        private final String id;
        private final String name;
        protected WarehouseEntity(String id,String name){
            if(id==null||id.isBlank()||name==null||name.isBlank())throw new IllegalArgumentException("ID and name required");
            this.id=id;this.name=name;
        }
        public final String id(){return id;}
        public final String name(){return name;}
        public abstract String displayInfo();
    }
    static class Employee extends WarehouseEntity {
        private final String role;
        Employee(String id,String name,String role){super(id,name);this.role=Objects.requireNonNull(role);}
        public String displayInfo(){return id()+" | "+name()+" | "+role;}
    }
    static final class ForkliftDriver extends Employee {
        private final boolean certified;
        ForkliftDriver(String id,String name,boolean certified){super(id,name,"Forklift driver");this.certified=certified;}
        public boolean certified(){return certified;}
        @Override public String displayInfo(){return super.displayInfo()+" | certified: "+certified;}
    }
    static final class Product extends WarehouseEntity {
        private int stock;
        Product(String id,String name,int stock){super(id,name);if(stock<0)throw new IllegalArgumentException("Negative stock");this.stock=stock;}
        public int stock(){return stock;}
        public void receive(int count){if(count<=0)throw new IllegalArgumentException("Positive quantity required");stock=Math.addExact(stock,count);}
        private void allocate(int count){if(count<=0||count>stock)throw new IllegalArgumentException("Insufficient stock or invalid quantity");stock-=count;}
        @Override public String displayInfo(){return id()+" | "+name()+" | stock: "+stock;}
    }
    enum OrderStatus{PENDING,FULFILLED}
    static final class BingoOrder extends WarehouseEntity {
        private final Map<String,Integer> lines;
        private OrderStatus status=OrderStatus.PENDING;
        BingoOrder(String id,String name,Map<String,Integer> lines){
            super(id,name);
            if(lines.isEmpty()||lines.values().stream().anyMatch(q->q==null||q<=0))throw new IllegalArgumentException("Positive order quantities required");
            this.lines=Map.copyOf(lines);
        }
        public OrderStatus status(){return status;}
        @Override public String displayInfo(){return id()+" | "+name()+" | "+status+" | "+lines;}
    }
    static final class Warehouse{
        private final Map<String,WarehouseEntity> entities=new LinkedHashMap<>();
        void add(WarehouseEntity item){if(entities.putIfAbsent(item.id(),item)!=null)throw new IllegalArgumentException("Duplicate ID");}
        void fulfill(String orderId,String driverId){
            if(!(entities.get(orderId) instanceof BingoOrder order))throw new IllegalArgumentException("Order not found");
            if(!(entities.get(driverId) instanceof ForkliftDriver driver)||!driver.certified())throw new IllegalArgumentException("Certified driver required");
            if(order.status!=OrderStatus.PENDING)throw new IllegalArgumentException("Order already fulfilled");
            // Validate all lines before mutating stock.
            for(var entry:order.lines.entrySet()){
                if(!(entities.get(entry.getKey()) instanceof Product p)||p.stock()<entry.getValue())throw new IllegalArgumentException("Insufficient inventory: "+entry.getKey());
            }
            order.lines.forEach((id,count)->((Product)entities.get(id)).allocate(count));
            order.status=OrderStatus.FULFILLED;
        }
        void print(){entities.values().forEach(e->System.out.println(e.displayInfo()));}
    }
    static void require(boolean b,String message){if(!b)throw new AssertionError(message);System.out.println("PASS "+message);}
    static void expectError(Runnable action,String message){try{action.run();throw new AssertionError(message);}catch(IllegalArgumentException e){System.out.println("PASS "+message);}}
    static void run(boolean test){
        Warehouse w=new Warehouse();Product boxes=new Product("P1","Storage boxes",12),tape=new Product("P2","Packing tape",5);
        ForkliftDriver driver=new ForkliftDriver("E1","Morgan Example",true);
        BingoOrder order=new BingoOrder("O1","Outbound shipment",Map.of("P1",4,"P2",2));
        for(WarehouseEntity e:List.of(boxes,tape,driver,new ForkliftDriver("E2","Casey Example",false),order))w.add(e);
        if(test){
            expectError(()->w.fulfill("O1","E2"),"uncertified driver rejected");
            require(boxes.stock()==12,"inventory unchanged after prohibited action");
            var bad=new BingoOrder("O2","Oversubscribed order",Map.of("P1",2,"P2",99));w.add(bad);
            expectError(()->w.fulfill("O2","E1"),"insufficient stock rejected");
            require(boxes.stock()==12&&tape.stock()==5,"no partial allocation");
        }
        w.fulfill("O1","E1");
        if(test){
            require(boxes.stock()==8&&tape.stock()==3,"stock adjusted on fulfillment");
            require(order.status()==OrderStatus.FULFILLED,"order fulfilled");
            expectError(()->w.fulfill("O1","E1"),"duplicate fulfillment rejected");
            expectError(()->w.add(boxes),"duplicate ID rejected");
            require(driver.displayInfo().contains("certified: true"),"polymorphic display");
        }else w.print();
    }
    public static void main(String[] args){run(args.length>0&&args[0].equals("--test"));}
}
