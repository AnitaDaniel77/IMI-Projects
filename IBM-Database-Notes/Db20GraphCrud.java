import org.neo4j.driver.AuthTokens;
import org.neo4j.driver.Driver;
import org.neo4j.driver.GraphDatabase;
import org.neo4j.driver.Record;
import org.neo4j.driver.Result;
import org.neo4j.driver.Session;
import org.neo4j.driver.Values;

// db-20: the social graph CRUD from Java with the Neo4j driver
public class Db20GraphCrud {

    public static void main(String[] args) {
        // Bolt connection, closed automatically at the end
        try (Driver driver = GraphDatabase.driver("bolt://localhost:7687",
                AuthTokens.basic("neo4j", "password"));
             Session session = driver.session()) {

            // Create: $a and $b are parameters, like ? in a PreparedStatement
            session.run("CREATE (a:User {name: $a})-[:FOLLOWS]->(b:User {name: $b})",
                    Values.parameters("a", "Alice", "b", "Bob"));

            // Read: loop through the results like a ResultSet
            Result result = session.run(
                    "MATCH (a:User {name: $name})-[:FOLLOWS]->(f:User) RETURN f.name AS name",
                    Values.parameters("name", "Alice"));
            System.out.println("Alice follows:");
            while (result.hasNext()) {
                Record row = result.next();
                System.out.println("- " + row.get("name").asString());
            }

            // Update: new post, then a LIKES relationship
            session.run("CREATE (p:Post {id: $id, title: $title})",
                    Values.parameters("id", 1, "title", "My first post"));
            session.run("MATCH (a:User {name: $name}), (p:Post {id: $id}) CREATE (a)-[:LIKES]->(p)",
                    Values.parameters("name", "Alice", "id", 1));

            // Update a property
            session.run("MATCH (a:User {name: $name}) SET a.city = $city",
                    Values.parameters("name", "Alice", "city", "Stellenbosch"));

            // Delete: only the FOLLOWS relationship
            session.run("MATCH (a:User {name: $a})-[r:FOLLOWS]->(b:User {name: $b}) DELETE r",
                    Values.parameters("a", "Alice", "b", "Bob"));
            System.out.println("Alice unfollowed Bob");
        }
    }
}