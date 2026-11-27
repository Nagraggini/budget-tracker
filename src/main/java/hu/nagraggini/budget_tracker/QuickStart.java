package hu.nagraggini.budget_tracker;

import org.bson.Document;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;

public class QuickStart {
    public static void main(String[] args) {
        String uri = "mongodb+srv://<db_username>:<db_password>@cluster0.ozvh3zr.mongodb.net/";
        try (MongoClient mongoClient = MongoClients.create(uri)) {
            MongoDatabase database = mongoClient.getDatabase("sample_mflix");
            MongoCollection<Document> collection = database.getCollection("movies");
            Document doc = collection.find(new Document("title", "Back to the Future")).first();
            System.out.println(doc != null ? doc.toJson() : "No matching documents found.");
        }
    }
}