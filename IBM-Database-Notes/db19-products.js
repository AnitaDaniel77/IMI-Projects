// db-19: CRUD on a products collection, run in mongosh
use("shop"); // switch to the shop database, created if missing

// Create: products collection is made on the first insert
db.products.insertOne({
  product_id: "A123",
  name: "Wireless Mouse",
  price: 249.99,
  category: "Electronics",
  stock: 50,
  tags: ["computer", "accessory"] // an array inside a document
});

// a second product with different fields, Mongo allows it
db.products.insertOne({
  product_id: "B456",
  name: "Desk Lamp",
  price: 399.0,
  category: "Home",
  warranty: { years: 2, provider: "LightCo" } // nested object
});

// Read: every product
db.products.find();

// Read: only the first match
db.products.findOne({ product_id: "A123" });

// Update: change stock only, everything else stays
db.products.updateOne(
  { product_id: "A123" },
  { $set: { stock: 75 } }
);

// Delete: one product
db.products.deleteOne({ product_id: "A123" });

// Delete: every product in a category
db.products.deleteMany({ category: "Electronics" });