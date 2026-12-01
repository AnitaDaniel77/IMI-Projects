// db-20: graph CRUD in Neo4j (Cypher)

// Create: two users and Alice follows Bob
CREATE (a:User {name: "Alice"})-[:FOLLOWS]->(b:User {name: "Bob"});

// Read: who does Alice follow?
MATCH (a:User {name: "Alice"})-[:FOLLOWS]->(f:User)
RETURN f.name;

// Update: add a post, then Alice likes it
CREATE (p:Post {id: 1, title: "My first post"});
MATCH (a:User {name: "Alice"}), (p:Post {id: 1})
CREATE (a)-[:LIKES]->(p);

// Update a property with SET
MATCH (a:User {name: "Alice"})
SET a.city = "Stellenbosch";

// Delete: remove the follow, both users stay
MATCH (a:User {name: "Alice"})-[r:FOLLOWS]->(b:User {name: "Bob"})
DELETE r;