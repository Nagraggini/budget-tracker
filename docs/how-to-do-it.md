# Projekt létrehozása

https://start.spring.io/

Projektbeállítások

Beállítás	Érték
Project	Maven
Language	Java
Spring Boot	Legfrissebb stabil 4.0.x
Group	hu.nagraggini
Artifact	budget-tracker
Name	Budget Tracker
Package name	hu.nagraggini.budgettracker
Packaging	Jar
Java	21

Szükséges függőségek
Ezeket add hozzá:
Dependency	Mire használjuk?
Spring Web	Webes végpontok és MVC
Thymeleaf	HTML sablonok
Spring Data MongoDB	MongoDB kommunikáció
Spring Security	Bejelentkezés és jogosultságok
Validation	Adatok ellenőrzése
Spring Boot DevTools	Fejlesztés közbeni újratöltés

Generate gombra katt.

Ellenőrző feladat
Indítsd el az alkalmazást:
Terminálba: `./mvnw spring-boot:run`

Ha sikeresen elindult, a konzolban keresd a Started BudgetTrackerApplication üzenetet.

ctrl+c-vel tudod leállítani.

# MongoDB kapcsolat kialakítása

## MongoDB Atlas

Nyisd meg: MongoDB Atlas
- Hozz létre egy ingyenes Free clustert.
- Hozz létre egy adatbázis-felhasználót.
- Állítsd be a Network Access hozzáférést.
- Keresd ki a MongoDB connection stringet.

A db adatait tartalmazó env fájlt a weboldalról töltsd le és csak .env legyen a neve.

## Spring Boot konfiguráció

A src/main/resources/application.properties fájlban konfiguráld be a MongoDB-kapcsolatot.

A MONGODB_URI connection stringet környezeti változóban abban amit az atlas oldaláról letöltöttél. 
spring.mongodb.uri=${MONGODB_URI}

spring.mongodb.database=budget_tracker

## Teszteld a kapcsolatot

Terminálba: `./mvnw spring-boot:run`

Itt megjelenik egy bejelentkező felület:
http://localhost:8080/


Leteszteljük, hogy működik-e a MongoDB-s kapcsolat. Most készítünk egy egyszerű diagnosztikai végpontot.

controller/DatabaseController.java

Linux Mint-en környezeti változó beállítása:
Terminálba: `export MONGODB_URI='mongodb+srv://FELHASZNALO:JELSZO@cluster....mongodb.net/budget_tracker?retryWrites=true&w=majority'`
Ez mongodb+srv://FELHASZNALO:JELSZO@cluster....mongodb.net/budget_tracker?retryWrites=true&w=majority
cseréld le arra amit az .env fájlban a BASE_URI ként szerepel.

Utána ezt futtasd a terminálban `printenv MONGODB_URI`, ha kiírja az értéket, akkor sikerült beállítanom.

Fontos: az export csak az adott terminál munkamenetében és annak gyermekfolyamataiban érvényes.

Env fájl betöltése:
`
set -a
source .env
set +a
`

Indítsd el az alkalmazást
Terminálba: `./mvnw spring-boot:run`

http://localhost:8080/

Ha Whitelabel Error Page jelenik meg az jó, mert még nincsen beállítva index.html oldal az src/main/resources/static/ -ben.

http://localhost:8080/database-status

Ez kell, hogy megjelenjen: MongoDB connection successful!

Ez azt jelenti, hogy a teljes kapcsolat működik:
1. A Spring Boot beolvassa a MONGODB_URI környezeti változót.
2. A Spring Boot csatlakozik a MongoDB Atlas klaszterhez.
3. A MongoTemplate elküldi a ping parancsot.
4. A MongoDB sikeresen válaszol.

# Domain modellek

Most elkezdjük megtervezni, hogyan tároljuk az adatokat MongoDB-ben.

Elsőként az User modellt készítjük el. Ez lesz a rendszer felhasználóinak adatait tároló osztály.

A tervezett mezők:

Mező	Java-típus	Jelentés
id	String	MongoDB dokumentumazonosító
email	String	E-mail-cím
passwordHash	String	BCrypt-tel hash-elt jelszó
role	String	Jogosultság
preferredCurrency	String	Alapértelmezett pénznem
theme	String	Light vagy dark mód

MongoDB-ben nem táblákat és sorokat használunk, hanem collectionöket és dokumentumokat. Az User osztály például egy users collection dokumentumainak szerkezetét fogja meghatározni.

1. lépés – Az User modell létrehozása
Először hozzunk létre egy új package-et:

hu.nagraggini.budget_tracker.model

VS Code-ban:
1. Nyisd meg a src/main/java mappát.
2. Jobb klikk a hu.nagraggini.budget_tracker package-en.
3. New Folder
4. Név: model
Ezután hozz létre benne egy Java osztályt User néven.

Mielőtt kódolnánk, három fontos fogalom:
- @Document: jelzi a Spring Data MongoDB-nek, hogy az osztály MongoDB-dokumentumot reprezentál.
- @Id: megjelöli a dokumentum egyedi azonosítóját.
- @Field: opcionálisan megadhatjuk vele, milyen néven szerepeljen egy mező a MongoDB-ben.

**MongoDB Repository**

Most elkészítjük azt az interfészt, amelyen keresztül majd adatbázis-műveleteket végzünk.

Hozz létre egy új package-et:

hu.nagraggini.budget_tracker.repository

Majd benne egy UserRepository nevű interfészt.

A MongoRepository többek között automatikusan biztosítja:
Metódus	Feladat
save()	Mentés vagy módosítás
findAll()	Összes dokumentum lekérdezése
findById()	Keresés azonosító alapján
deleteById()	Törlés azonosító alapján
existsById()	Létezés ellenőrzése

Fontos: ezeket nem kell neked implementálnod. A Spring Data MongoDB automatikusan biztosítja a működésüket.


**Service réteg létrehozása**

Most jön egy fontos Spring Boot architekturális fogalom: a Service réteg.

Eddig:
- User – az adatmodellünk.
- UserRepository – adatbázis-műveletek.
  
A Service réteg feladata az üzleti logika kezelése.

Az alkalmazás rétegei

Controller (Fogadja a felhasználó HTTP-kérését.)        
     ⬇️⬆️         
Service (Elvégzi az üzleti logikát.)        
     ⬇️⬆️     
Repository (Kommunikál az adatbázissal.)        
     ⬇️⬆️     
MongoDB Atlas (Tárolja a felhasználói adatokat.)

Például amikor valaki bejelentkezik:
1. A Controller megkapja az e-mail-címet.
2. A Service ellenőrzi a felhasználót.
3. A Repository megkeresi az adatbázisban.
4. A MongoDB visszaadja a felhasználót, ha létezik.

1. Hozz létre egy új package-et -> Név: service
Ebben hozz létre egy UserService nevű Java osztályt.

1. Mire lesz szükségünk?   
A Service-nek el kell érnie a UserRepository-t.

Ehhez konstruktoros dependency injectiont (függőséginjektálást) használunk.

# Hosztolás render.com

## Docker beállítása

A projekt gyökérében található a Dockerfile.

render.com -> New -> Web Service 
Válaszd ki projektet:
Aztán Docker , Free csomag, Environment Variables részen importáld be az .env fájlt. 
Majd Deploy web service

# Projekt helyi futtatása

Létrehoztam egy run.sh fájlt.

Utána egyszer kell ezt beírni a terminálba, hogy futtatható legyen: `chmod +x run.sh`

Mostantól, így indítható a projekt, terminálba: `./run.sh`

A script automatikusan betölti a .env változóit, majd elindítja a Spring Boot alkalmazást.

Az alkalmazás itt érhetó el: http://localhost:8080/
Felhasználónév: user
Jelszó: A terminálban van kiírva.

Ezt be lehet állítani fixre.

application.properties-be:
spring.security.user.name=${APP_USERNAME}
spring.security.user.password=${APP_PASSWORD}
spring.security.user.roles=USER

Az env fájlba írd be a APP_USERNAME, APP_PASSWORD és az értéküket.
A render.com-on nyisd meg a projektet, bal oldal Environment, majd az Environment Variables files részen töltsd be a .env fájlt. 

A régieket töröld ki, hogy ne legyen duplázás. 

Utána Redeploy-ra nyomj. 

# Főoldal beállítása

Eddig Whitelabel Error Page jelent mega  sikeres belépés után.

Hozzuk létre ez a fájlt ide, a tarlamát a projektben láthatod:
src/main/resources/templates/home.html

Hozz létre egy HomeController.java fájlt a controller package-ben.

Ezek után az alkalmazás elindításakor a spring security-es bejelentkezés után a home.html tölt majd be.

## Főoldal stílusának beállítása

/css/style.css és 	/js/script.js fájlok.

# BCrypt jelszótitkosítás

Mielőtt elkészítjük a regisztrációt, gondoskodnunk kell a jelszavak biztonságos tárolásáról.

A jelszavakat nem szabad sima szövegként elmenteni a MongoDB-be.

Erre használjuk a BCrypt algoritmust.

* **Eredeti jelszó:** `TitkosJelszo123`     
  ⬇️
* **Kódoló:** `BCryptPasswordEncoder`           
  ⬇️
* **MongoDB-ben tárolt érték:** BCrypt hash – nem az eredeti jelszó (`$2a$10$...`)

A BCrypt egyirányú hash-elést használ. Bejelentkezéskor nem visszafejtjük a jelszót, hanem ellenőrizzük, hogy a megadott jelszó megfelel-e az eltárolt hashnek.

A config package-be hozz létre egy osztályt: SecurityConfig.java

1. Kössük be a PasswordEncoder-t a UserService-be!
   
Nyisd meg a meglévő UserService.java és cseréld le a tartalmát.

Ez volt a régi tartalom:
```java
package hu.nagraggini.budget_tracker.service;

import java.util.Optional;

import org.springframework.stereotype.Service;

import hu.nagraggini.budget_tracker.model.User;
import hu.nagraggini.budget_tracker.repository.UserRepository;

// Ez egy Service komponens.
@Service
public class UserService {

    // A repository referenciája a konstruktorban kap értéket, később nem cserélhető
    // le.
    private final UserRepository userRepository;

    // Konstruktor: a Spring automatikusan átadja a szükséges UserRepository
    // példányt.
    public UserService(UserRepository userRepository) {
        // Ez a constructor injection, vagyis konstruktoron keresztüli
        // függőséginjektálás.
        this.userRepository = userRepository;
    }

    public Optional<User> findByEmail(String email) {
        // return: továbbadjuk a repository által visszaadott Optional<User> értéket.
        /*
         * Optional<User>
         * Azt jelenti, hogy a keresés eredménye lehet felhasználó, de lehet üres is.
         */
        return userRepository.findByEmail(email);
    }

    public User saveUser(User user) {
        return userRepository.save(user);
    }
}
```

Az újat magában  a fájlban láthatod. 

2. Nézzük meg, mi történik!
   
Amikor meghívjuk ezt:
userService.registerUser(
    "teszt@example.com",
    "TitkosJelszo123"
);

```
A folyamat:
1. E-mail ellenőrzése
   
   Megnézzük, hogy szerepel-e már a MongoDB-ben.
2. Jelszó hash-elése
   
   A passwordEncoder.encode() előállítja a BCrypt hash-t.
3. User objektum létrehozása
   
   Az eredeti jelszó helyett a hash kerül a passwordHash mezőbe.
4. Mentés
   
   A userRepository.save(user) elmenti a MongoDB-be.
```

3. Egy fontos biztonsági részlet
   
Az e-mail ellenőrzése önmagában nem garantálja, hogy két párhuzamos regisztrációval ne jöhessen létre duplikáció. Később ezért egyedi MongoDB-indexet is beállítunk az e-mail mezőre.

# RegisterRequest DTO

Folytassuk a regisztrációval. A következő lépésben létrehozzuk a RegisterRequest DTO-t, amely a regisztrációs űrlap adatait fogadja és validálja.

1. Mi az a DTO?
A DTO jelentése: Data Transfer Object (adatátviteli objektum).

Arra használjuk, hogy meghatározzuk, milyen adatokat küldhet a frontend a backendnek, illetve milyen adatokat kaphat vissza. A DTO biztosítja az adatok biztonságos és struktúrált továbbítását a frontend és a backend között. 

A regisztrációnál például a frontendnek csak két adatot kell elküldenie:
- email
- password
Nem kell elküldenie a passwordHash, role, preferredCurrency vagy theme mezőket. Ezeket a backend állítja be.

2. Hozzuk létre a dto package-et
   Package: dto

Ebben hozz létre egy új Java osztályt: RegisterRequest.java

3. Hogyan fog működni?

   
Thymeleaf + JavaScript      
Regisztrációs űrlap     
⬇️               
JSON        

RegisterRequest DTO       
Email + password validálása     
⬇️                   
AuthController → UserService        
Regisztráció és BCrypt hash-elés             
⬇️                
MongoDB     
Felhasználó mentése     

