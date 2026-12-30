// Run from this directory: mongosh --file inventory.js
// Only touches the explicitly named portfolio demo database.
const demo = db.getSiblingDB("portfolio_inventory_demo");
const fs = require("fs");
const docs = JSON.parse(fs.readFileSync("seed.json", "utf8"));
const validator = {
  $jsonSchema: {
    bsonType: "object",
    required: ["sku","name","category","stock","reorderPoint","priceCents","supplier","tags"],
    properties: {
      sku: {bsonType:"string"}, name:{bsonType:"string"}, category:{bsonType:"string"},
      stock:{bsonType:["int","long","double"],minimum:0,multipleOf:1},
      reorderPoint:{bsonType:["int","long","double"],minimum:0,multipleOf:1},
      priceCents:{bsonType:["int","long","double"],minimum:0,multipleOf:1},
      supplier:{bsonType:"object",required:["name","region"]},
      tags:{bsonType:"array",items:{bsonType:"string"}}
    }
  }
};
if (!demo.getCollectionNames().includes("products")) {
  demo.createCollection("products",{validator});
}
const products=demo.products;
products.createIndex({sku:1},{unique:true});
products.createIndex({category:1});
for (const doc of docs) products.updateOne({sku:doc.sku},{$set:doc},{upsert:true});
function requireCondition(condition,message){if(!condition)throw new Error(message);print("PASS "+message);}
const skus=docs.map(d=>d.sku);
const scope={sku:{$in:skus}};
requireCondition(products.countDocuments(scope)===4,"four seed records");
print("Hardware products");printjson(products.find({...scope,category:"hardware"},{_id:0,sku:1,name:1,stock:1}).sort({sku:1}).toArray());
print("Reorder report");printjson(products.find({...scope,$expr:{$lt:["$stock","$reorderPoint"]}},{_id:0,sku:1,stock:1,reorderPoint:1}).sort({sku:1}).toArray());
print("Category stock value (cents)");
printjson(products.aggregate([{$match:scope},{$group:{_id:"$category",valueCents:{$sum:{$multiply:["$stock","$priceCents"]}}}},{$sort:{_id:1}}]).toArray());
const temp = {sku:"PORTFOLIO-TEMP",name:"Temporary item",category:"tools",stock:3,reorderPoint:1,priceCents:100,supplier:{name:"Demo",region:"Test"},tags:[]};
// Demonstrate CRUD and a guarded stock update on a dedicated temporary record.
products.updateOne({sku:temp.sku},{$set:temp},{upsert:true});
try {
  requireCondition(products.findOne({sku:temp.sku}).stock===3,"create and read");
  const result=products.updateOne({sku:temp.sku,stock:{$gte:2}},{$inc:{stock:-2}});
  requireCondition(result.modifiedCount===1 && products.findOne({sku:temp.sku}).stock===1,"atomic stock decrement");
  requireCondition(products.updateOne({sku:temp.sku,stock:{$gte:2}},{$inc:{stock:-2}}).modifiedCount===0,"prevent negative stock");
} finally {products.deleteOne({sku:temp.sku});}
requireCondition(products.findOne({sku:temp.sku})===null,"delete temporary record");
