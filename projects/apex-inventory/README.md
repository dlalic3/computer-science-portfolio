# Apex Inventory OS — Object-Oriented Design

New Java implementation of the inventory-system class hierarchy studied in coursework. Models warehouse entities, employees, certified forklift drivers, products and outbound orders. All names and inventory are fictional.

```sh
java ApexInventory.java
java ApexInventory.java --test
```
JDK 17+; no external dependencies.

```mermaid
classDiagram
WarehouseEntity <|-- Employee
Employee <|-- ForkliftDriver
WarehouseEntity <|-- Product
WarehouseEntity <|-- BingoOrder
Warehouse o-- WarehouseEntity
class WarehouseEntity {
  <<abstract>>
  +id()
  +name()
  +displayInfo()
}
class Product {
  +stock()
  +receive(count)
}
class BingoOrder {
  +status()
}
```

## Design choices

- Encapsulation: private state; inventory changes only through validated methods.
- Abstraction and inheritance: a base entity class and a specialized employee subclass.
- Polymorphism: a collection of base entities dispatches to each subclass's `displayInfo()`.
- Validate the entire order before allocating stock; prevent duplicate orders and invalid driver assignment.
- Tests cover successful orders, insufficient inventory, unchanged stock after rejection, duplicate fulfillment and polymorphism.

Limitations: in-memory demo, not a production warehouse system; database persistence, concurrent transactions and authentication would be future improvements.
