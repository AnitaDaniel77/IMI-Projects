package com.example.nosql;

import org.springframework.data.neo4j.core.schema.GeneratedValue;
import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;
import org.springframework.data.neo4j.core.schema.Relationship;
import org.springframework.data.neo4j.core.support.UUIDStringGenerator;

import java.util.ArrayList;
import java.util.List;

// a person in the graph, with arrows to their friends
@Node("User")
public class Db21User {

    @Id
    @GeneratedValue(UUIDStringGenerator.class) // random unique id
    private String id;

    private String name;

    @Relationship(type = "FRIENDS_WITH", direction = Relationship.Direction.OUTGOING) // arrow from me to them
    private List<Db21User> friends = new ArrayList<>();

    public Db21User() {
    }

    public Db21User(String name) {
        this.name = name;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public List<Db21User> getFriends() { return friends; }

    public void addFriend(Db21User friend) {
        friends.add(friend); // saved as an edge when this user is saved
    }
}