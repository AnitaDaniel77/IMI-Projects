import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import org.bson.Document;

import java.util.List;

// db-19: the same products CRUD, done from Java with the MongoDB driver
public class Db19MongoCrud {

    public static void main(String[] args) {
        // try-with-resources closes the connection at the end
        try (MongoClient client = MongoClients.create("mongodb://localhost:27017")) {
            MongoDatabase db = client.getDatabase("shop"); // like "use shop"
            MongoCollection<Document> products = db.getCollection("products"); // made on first insert

            // Create: a Document is Java's version of a JSON object
            Document mouse = new Document("product_id", "A123")
                    .append("name", "Wireless Mouse")
                    .append("price", 249.99)
                    .append("category", "Electronics")
                    .append("stock", 50)
                    .append("tags", List.of("computer", "accessory"));
            products.insertOne(mouse);

            // different fields, still allowed
            Document lamp = new Document("product_id", "B456")
                    .append("name", "Desk Lamp")
                    .append("price", 399.0)
                    .append("category", "Home")
                    .append("warranty", new Document("years", 2).append("provider", "LightCo"));
            products.insertOne(lamp);

            // Read: loop through every product
            System.out.println("All products:");
            for (Document product : products.find()) {
                System.out.println(product.toJson());
            }

            // Read: first match only
            Document found = products.find(Filters.eq("product_id", "A123")).first();
            System.out.println("Found: " + (found != null ? found.toJson() : "nothing"));

            // Update: $set changes stock only
            products.updateOne(Filters.eq("product_id", "A123"), Updates.set("stock", 75));
            System.out.println("Stock now: " + products.find(Filters.eq("product_id", "A123")).first().get("stock"));

            // Delete: one, then a whole category
            products.deleteOne(Filters.eq("product_id", "A123"));
            long removed = products.deleteMany(Filters.eq("category", "Electronics")).getDeletedCount();
            System.out.println("Removed by category: " + removed);
        }
    }
}