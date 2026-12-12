package hu.nagraggini.budget_tracker.repository;

import java.util.Optional;

// MongoRepository: biztosítja az alapvető adatbázis-műveleteket.
//User: megmondja, milyen dokumentumokkal dolgozunk.
import org.springframework.data.mongodb.repository.MongoRepository;

import hu.nagraggini.budget_tracker.model.User;

// String: az id mező típusa
public interface UserRepository extends MongoRepository<User, String> {

    // Optional<User>-t ad vissza, így a hívó fél biztonságosan kezelheti a hiányzó
    // felhasználót.
    Optional<User> findByEmail(String email);

    // Verifikációs token alapján is megkeressük a felhasználót.
    Optional<User> findByVerificationToken(String verificationToken);

}