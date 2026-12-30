const assert=require("node:assert/strict");
const fs=require("node:fs");
const path=require("node:path");
const docs=JSON.parse(fs.readFileSync(path.join(__dirname,"seed.json"),"utf8"));
assert.equal(new Set(docs.map(d=>d.sku)).size,docs.length,"unique SKUs");
for(const d of docs){
 for(const field of ["stock","reorderPoint","priceCents"])assert.ok(Number.isInteger(d[field])&&d[field]>=0,field);
 assert.ok(d.name&&d.category&&d.supplier.name&&Array.isArray(d.tags));
}
assert.deepEqual(docs.filter(d=>d.stock<d.reorderPoint).map(d=>d.sku).sort(),["F-300","P-200"]);
assert.equal(docs.reduce((sum,d)=>sum+d.stock*d.priceCents,0),94000);
console.log("PASS fixture uniqueness, integer values, reorder report, stock value");
