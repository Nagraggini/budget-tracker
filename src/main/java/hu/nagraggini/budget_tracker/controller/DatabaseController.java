package hu.nagraggini.budget_tracker.controller;

import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DatabaseController {

    // MongoTemplate: a Spring Data MongoDB egyik központi osztálya.
    private final MongoTemplate mongoTemplate;

    public DatabaseController(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @GetMapping("/database-status")
    public String checkDatabase() {
        // getDb(): lekéri az aktuális MongoDB adatbázis-kapcsolatot.
        // runCommand(): végrehajt egy MongoDB parancsot.
        mongoTemplate.getDb().runCommand(
                // Ha a kapcsolat sikeres, a MongoDB válaszol a ping parancsra.
                new org.bson.Document("ping", 1));

        return "MongoDB connection successful!";
    }
}
