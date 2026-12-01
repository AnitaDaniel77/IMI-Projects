package com.example.nosql;

import org.springframework.data.neo4j.repository.Neo4jRepository;

import java.util.Optional;

// save, findAll and deleteById come for free
public interface Db21UserRepository extends Neo4jRepository<Db21User, String> {

    Optional<Db21User> findByName(String name); // empty if nobody has that name
}