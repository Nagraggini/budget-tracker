package hu.nagraggini.budget_tracker.repository;

import java.util.Optional;

// MongoRepository: biztosítja az alapvető adatbázis-műveleteket.
//User: megmondja, milyen dokumentumokkal dolgozunk.
import org.springframework.data.mongodb.repository.MongoRepository;

import hu.nagraggini.budget_tracker.model.User;

// String: az id mező típusa
public interface UserRepository extends MongoRepository<User, String> {

    // Teljes User objektummal tér vissza, vagy ha nem találta meg akkor:
    // Optional.empty()
    // a findByEmail metódusnévből automatikusan felismeri, hogy az email mező
    // alapján kell keresnie.
    Optional<User> findByEmail(String email);

}