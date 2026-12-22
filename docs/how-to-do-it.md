# Források

https://www.youtube.com/watch?v=X7pGCmVxx10&list=PLe4o91HFEtAL0eV8S0iTdXwbFcjK1-8QA&index=5

https://github.com/Alanlands1/springbootBackend/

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

# Workflow beállítása (GitHub Actions)

Ide hozd létre a fájlt:
.github/workflows/ci.yml

Mit csinál ez a workflow?

Push és Pull Request eseményekre fut: Automatikusan elindul kódmódosításkor és PR-eknél.

Java 21 és Maven cache: Beállítja az Eclipse Temurin 21-et, és gyorsítótárazza a letöltött Maven függőségeket (cache: maven).

Tesztek és csomagolás: A ./mvnw -B -ntp verify lefuttatja a unit/integrációs teszteket és ellenőrzi a csomagolást (a -B batch módot, a -ntp pedig tisztább logokat ad CI környezetben).

Docker build ellenőrzés: A sikeres Maven futás után kipróbálja, hogy a Dockerfile hiba nélkül lefordul-e.

A felhasználónevet és a jelszót hozd létre a github projekt beállításain belül secretként (Settings -> Secret and variables -> Actions -> New repository secret).
A változók nevét a .env fájlban találod. 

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

Tartalma:
```java

package hu.nagraggini.budget_tracker.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

// Konfigurációs osztályt jelöl.
@Configuration
public class SecurityConfig {

        // A Spring számára létrehoz egy kezelendő objektumot.
        @Bean
        // PasswordEncoder: egy interfész, amely meghatározza a jelszókezelés
        // műveleteit.
        public PasswordEncoder passwordEncoder() {
                // BCryptPasswordEncoder: ennek egy konkrét megvalósítása.
                return new BCryptPasswordEncoder();
                // A Spring ezután automatikusan be tudja injektálni a PasswordEncoder
                // objektumot a UserService osztályba.
        }

        @Bean
        public SecurityFilterChain securityFilterChain(HttpSecurity http)
                        throws Exception {

                http.authorizeHttpRequests(auth -> auth
                                .requestMatchers(
                                                "/api/auth/register",
                                                "/css/**",
                                                "/js/**",
                                                "/login")
                                // A megadott útvonalakat bejelentkezés nélkül is el lehet érni. A
                                // regisztrációhoz ez szükséges.
                                .permitAll()
                                // Minden más végpont csak hitelesített felhasználó számára érhető el.
                                .anyRequest().authenticated())
                                // formLogin: Bekapcsolja a Spring Security alapértelmezett bejelentkezési
                                // oldalát. Később
                                // ezt saját Thymeleaf login oldallal váltjuk le.
                                .formLogin(Customizer.withDefaults());

                return http.build();
        }

}
```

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
    "teszt2@example.com",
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

## AuthController

Elkészítjük az első REST Controllerünket. Ez lesz a Budget Tracker regisztrációs végpontja.

Most létrehozzuk az első REST végpontunkat:
POST /api/auth/register

A működése:
1. Fogadja a frontend JSON-kérését.
2. A RegisterRequest DTO-ba alakítja.
3. Ellenőrzi a validációs szabályokat.
4. Meghívja a UserService.registerUser() metódust.
5. A felhasználót elmenti MongoDB-be.
6. JSON-választ küld vissza.

AuthController.java fájlt hozd létre a controller package-ben. 

Hogyan épül fel az URL?

A két mapping összeadódik:
@RequestMapping("/api/auth")
@PostMapping("/register")

Eredmény:
POST http://localhost:8080/api/auth/register

A ResponseEntity segítségével mi határozhatjuk meg a HTTP-válasz státuszkódját és tartalmát.
A 201 Created azt jelenti, hogy a regisztráció sikeres volt, és létrejött egy új felhasználó.

Később a sima szöveges válasz helyett saját JSON-válasz DTO-t is készítünk.

Mi történik ennél a sornál?

`@Valid @RequestBody RegisterRequest request`

@Valid – elindítja a validációt, vagyis ellenőrzi a DTO-ban megadott szabályokat.
@RequestBody – a HTTP-kérés törzsében (body) érkező JSON-adatot Java objektummá alakítja.
RegisterRequest – a változó típusa, vagyis milyen osztályú objektumot várunk.
request – a változó neve, amelyen keresztül elérjük a kapott adatokat

Egy fontos összefüggés

Ha a frontend ezt a JSON-t küldi:
```json
{
  "email": "teszt@example.com",
  "password": "StrongPassword123"
}
```

A Spring automatikusan létrehoz egy RegisterRequest objektumot, és beállítja a két mező értékét.

Ezután a @Valid ellenőrzi például, hogy:
- az email megfelelő formátumú-e;
- a jelszó legalább 8 karakteres-e;
- egyik mező sem üres-e.

Mielőtt tesztelnénk a regisztrációt, érdemes egy dolgot javítani: jelenleg az AuthController csak sikeres regisztráció esetén ad választ. A hibákat – például a már regisztrált e-mail-címet vagy a hibás adatokat – kulturált JSON-válaszként kell visszaküldenünk.

Fontos backend-fejlesztési lépés következik: hibakezelés a REST API-ban.

Jelenleg az AuthController sikeres regisztráció esetén 201 Created választ ad. De mi történik, ha:
- már regisztrált e-mail-címet adnak meg;
- hibás e-mail-címet küldenek;
- a jelszó rövidebb 8 karakternél?

Ezekre nem szeretnénk hosszú Java stack trace-t vagy általános szerverhibát visszaküldeni. Helyette értelmes JSON-válaszokat készítünk.

1. Készítsünk egy ErrorResponse DTO-t

A meglévő dto package-be hozz létre egy új osztályt:
ErrorResponse.java

A DTO-ba két adatot teszünk:
- status: HTTP-státuszkód (például 400 vagy 409).
- message: a hiba érthető leírása.

2. Készítsünk központi hibakezelőt

Hozz létre egy új package-et: exception

Ebben hozz létre egy osztályt:
GlobalExceptionHandler.java

3. Mit csinál a @RestControllerAdvice?

Ez egy nagyon hasznos Spring annotáció.

Azt teszi lehetővé, hogy a Controller osztályoktól elkülönítve, központilag kezeljük a REST API hibáit.

Például:
Helyzet	HTTP státuszkód
Sikeres regisztráció	201 Created
Hibás e-mail vagy jelszó	400 Bad Request
Már létező e-mail-cím	409 Conflict

Egy hibás e-mail esetén például ilyen JSON-választ kaphat a frontend:

```json
{
  "status": 400,
  "message": "Érvényes e-mail-címet adj meg!"
}
```

Különösen fontos, hogy a @RestControllerAdvice segítségével a hibakezelést nem kell minden Controllerben újra és újra megírnunk.

## Projekt felépítése

```bash
hu.nagraggini.budget_tracker
│
├── config
│   └── SecurityConfig.java
│
├── controller
│   └── AuthController.java
│
├── dto
│   ├── RegisterRequest.java
│   └── ErrorResponse.java
│
├── exception
│   └── GlobalExceptionHandler.java
│
├── model
│   └── User.java
│
├── repository
│   └── UserRepository.java
│
└── service
    └── UserService.java
```

## Egy fontos ellenőrzés a SecurityConfigban

Mivel Spring Securityt használunk, a REST API végpontjainkat is megfelelően kell konfigurálnunk.

A regisztrációs végpontnak bejelentkezés nélkül is elérhetőnek kell lennie.

Kiegészítjük a SecurityConfig osztályt a securityFilterChain metódussal.

Ezt az importot is add hozzá az osztályhoz:
`import org.springframework.security.config.Customizer;`

### SecurityFilterChain

A metódus határozza meg, hogyan kezelje a Spring Security a beérkező HTTP-kéréseket.

.requestMatchers("/api/auth/register", "/css/**", "/js/**", "/login")

Kiválasztja azokat az útvonalakat, amelyekre a következő szabály vonatkozik: a regisztrációs API-végpont, a statikus CSS/JS fájlok (hogy a bejelentkezési oldal formázása és scriptjei belépés előtt is betöltődjenek), valamint a /login útvonal

permitAll()

A megadott útvonalakat bejelentkezés nélkül is el lehet érni. A regisztrációhoz ez szükséges.

anyRequest().authenticated()

Minden más végpont csak hitelesített felhasználó számára érhető el.

formLogin()

Bekapcsolja a Spring Security alapértelmezett bejelentkezési oldalát. Később ezt saját Thymeleaf login oldallal váltjuk le.

**Fontos: CSRF**

A CSRF-védelmet szándékosan nem kapcsoltuk ki. Ezért a regisztrációs POST-kéréshez is CSRF-token szükséges. Amikor a JavaScriptes frontendhez érünk, beállítjuk a token továbbítását a fetch() kérésekben.

Most ellenőrizzük le a működést.
Terminálba: `./run.sh`

Ellenőrizd, hogy nincs-e piros hibaüzenet a terminálban. ctrl+c-vel tudod leállítani a localhost-ot.

# Regisztráció létrehozása

## Végpontok ellenőrzése Postmannel

Innen tudod letölteni: https://www.postman.com/downloads/

A postman-linux-x64.tar.gz egy tömörített archívum, amely a Linuxra szánt Postman asztali alkalmazást tartalmazza. A kicsomagolása és futtatása terminálból néhány lépésben elvégezhető.

Lépések terminálban
Lépj be abba a mappába, ahová letöltötted a fájlt (általában a ~/Downloads vagy ~/Letöltések mappa):

`cd ~/Downloads`

Csomagold ki a fájlt a /opt könyvtárba (így rendszerszinten, rendezetten fog elhelyezkedni; ehhez sudo jogosultság kell):

`sudo tar -xzf postman-linux-x64.tar.gz -C /opt`
Ez létrehozza a /opt/Postman könyvtárat.

Hozz létre egy szimbolikus linket a /usr/local/bin mappába, hogy bárhonnan a terminálból egyszerűen postman néven indíthasd:

`sudo ln -sf /opt/Postman/Postman /usr/local/bin/postman`

Indítsd el a Postmant:
`postman`

Alkalmazásmenü ikon létrehozása (opcionális)
Ha azt szeretnéd, hogy az alkalmazásmenüből (például Cinnamon / Mint menüjéből) is indítható legyen, hozz létre egy .desktop fájlt:

```bash
cat << 'EOF' > ~/.local/share/applications/postman.desktop
[Desktop Entry]
Encoding=UTF-8
Name=Postman
Exec=/opt/Postman/Postman %U
Icon=/opt/Postman/app/resources/app/assets/icon.png
Terminal=false
Type=Application
Categories=Development;
EOF
```

### Postman felülete

A legfontosabb részek:
Elem	Feladat
HTTP Method	GET, POST, PUT, DELETE
URL	API végpont címe
Params	Query paraméterek
Headers	HTTP fejlécek
Body	Kérés törzse, például JSON
Send	Kérés elküldése
Response	Backend válasza

Első Postman-feladatunk
Miután telepítetted, hozz létre egy új HTTP-kérést:
- Method: POST (Felül a keresés részhez írd be.)
- URL: http://localhost:8080/api/auth/register
A Body fülön válaszd a raw lehetőséget, majd a formátumnál a JSON-t.

Ezt a tesztadatot fogjuk használni:
```json
{
  "email": "postman-test@example.com",
  "password": "StrongPassword123"
}
```

A Headers fülön a Postman automatikusan beállítja a JSON Content-Type fejlécet, ha a Body formátumaként JSON-t választasz.

Egyelőre még ne nyomd meg a Send gombot!

A jelenlegi Spring Security konfigurációnkban aktív a CSRF-védelem, ezért előbb be kell állítanunk, hogyan küldjük el a CSRF-tokent Postmanből.

## Kérés létrehozása CSRF tokennel

1. Készítsünk egy CSRF-token végpontot

A Postmannek szüksége lesz egy CSRF-tokenre, amit a Spring Security ellenőrizni fog.

Az AuthController.java fájlban a meglévő regisztrációs metódus mellé ideiglenesen vegyünk fel egy GET végpontot.

Először az importokhoz add hozzá:
```java
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
```

Majd az AuthController osztályon belül:
```java
@GetMapping("/csrf")
public CsrfToken csrf(CsrfToken token) {
    return token;
}
```

Ez egy JSON-válaszban visszaadja a CSRF-token adatait.

A SecurityConfig.java fájlban pedig a publikus útvonalakhoz add hozzá: `"/api/auth/csrf",`

Így a konfiguráció releváns része:
.requestMatchers(
    "/api/auth/register",
    "/api/auth/csrf",
    "/css/**",
    "/js/**",
    "/login"
).permitAll()

2. Indítsd újra az alkalmazást, terminálba: `./run.sh`

3. Kérjünk CSRF-tokent Postmanből
   
Hozz létre egy új kérést:
Beállítás	Érték
Method	GET
URL	http://localhost:8080/api/auth/csrf

Kattints a Send gombra.

Siker esetén egy ehhez hasonló JSON-választ kell kapnod:
{
  "headerName": "X-CSRF-TOKEN",
  "parameterName": "_csrf",
  "token": "..."
}


A Postmannek a GET-kérés során kapott JSESSIONID sütit is meg kell őriznie. Ezt automatikusan kezeli a cookie jar, ha ugyanazt a localhost címet használod.

A Spring Security létrehozta a CSRF-tokent, és JSON formátumban visszaadta.

Nézzük meg, mit jelentenek az adatok:

Mező	Jelentése
headerName	Ezt a HTTP fejlécnevet kell használnunk a POST-kérésnél.
parameterName	A CSRF-paraméter neve.
token	Maga a biztonsági token.

Következő lépés: regisztráció Postmannel

Most hozz létre egy új kérést Postmanben.

1. Kérés beállításai
- Method: POST
- URL: http://localhost:8080/api/auth/register
  
1. Headers fül

Adj hozzá egy fejlécet:
Key	Value
X-CSRF-TOKEN	Az előző válaszban kapott token

3. Body fül

Válaszd a raw → JSON lehetőséget, és add meg:
```json
{
    "email": "postman-test@example.com",
    "password": "StrongPassword123"
}
```
A GET és POST kérések között ugyanazt a Postman cookie-t (JSESSIONID) kell megtartani. Ne töröld a cookie-kat, és ugyanazt a localhost:8080 címet használd.

Ezután kattints a Send gombra.

Ilyen válasz üzenetet várunk:
```json
{
    "message": "Sikeres regisztráció!"
}
```

És a kérés típusa 201 Created.

A regisztráció működési folyamata:

Frontend
Regisztrációs űrlap
    ⬇️ 
AuthController
POST /api/auth/register
    ⬇️ 
UserService
Validáció, BCrypt jelszóhash-elés
    ⬇️ 
MongoDB Atlas
Felhasználó mentése

# Az email egyediségének biztosítása

Most a UserService ellenőrzi, hogy létezik-e az email:

```java
if (userRepository.findByEmail(normalizedEmail).isPresent()) {
    throw new IllegalArgumentException(
            "Ez az e-mail-cím már regisztrálva van!");
}
```

Ez jó, de önmagában nem teljesen biztonságos. Két egyidejű kérés esetén mindkettő átjuthat az ellenőrzésen.

A MongoDB-ben is érdemes egyedi indexet beállítani az email mezőre.

## MongoDB egyedi index

A User.java osztályban az email mezőt így módosíthatjuk:
```java
import org.springframework.data.mongodb.core.index.Indexed;

@Indexed(unique = true)
private String email;
```

Ez azt jelenti, hogy a MongoDB nem enged két azonos email-címmel rendelkező felhasználót menteni.

Az automatikus indexlétrehozást is ellenőriznünk kell az application.properties fájlban:
spring.data.mongodb.auto-index-creation=true

Csekkoljuk le, hogy jók-e a végpontok a leírást ebbena  fejezetben találod -> Kérés létrehozása CSRF tokennel


# Hibakezelés
<!--TODO-->
Ha valaki már regisztrált emaillel próbálkozik, jelenleg egy IllegalArgumentException keletkezik. Ezt később kezeljük egy központi @RestControllerAdvice osztállyal, hogy megfelelő HTTP 409 Conflict választ kapjunk.

# MongoDB csekkolása

Menj fel az oldalra: https://cloud.mongodb.com/

Jelentkez be.
Katt jobb szélén a Browse collections-re.
Bal oldalt meg fog jelenni a budget_tracker
Katt a users-re.
Itt láthatod a PostMan-es post http kéréseidet, a sikeres regisztrációkat.

Ez fog megjelenni: 
```json
{
  email: 'postman-test@example.com',
  passwordHash: '$2a$10$kHQVqZn4MjhYHs2iARz/cO4WY4Ru.26FPspfXVlzbO8JvcFzar2Y2',
  role: 'USER',
  preferredCurrency: 'HUF',
  theme: 'dark',
  _class: 'hu.nagraggini.budget_tracker.model.User'
}
```
A _class mezőt a Spring Data MongoDB automatikusan helyezi el. Ez az objektum Java-osztályára utal.

## MongoDB-alapú bejelentkezés

Most azt fogjuk megvalósítani, hogy a Spring Security ne a memóriában tárolt felhasználókat használja, hanem a MongoDB-ből töltse be a regisztrált felhasználókat.

Ehhez létrehozunk egy új osztályt:

service/CustomUserDetailsService.java

```java
package hu.nagraggini.budget_tracker.service;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import hu.nagraggini.budget_tracker.model.User;
import hu.nagraggini.budget_tracker.repository.UserRepository;

@Service // A UserDetailsService interfészt implementálja.
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    // A loadUserByUsername() metódust a Spring Security hívja meg bejelentkezéskor.
    public UserDetails loadUserByUsername(String email)
            throws UsernameNotFoundException {

        // Az email alapján megkeresi a felhasználót a MongoDB-ben.
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Felhasználó nem található: " + email));

        return org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                // A BCrypt hash-t visszaadja a Spring Security számára.
                .password(user.getPasswordHash())
                // A roles() segítségével beállítja a felhasználó szerepkörét.
                .roles(user.getRole())
                .build();
    }
}
```

Fontos: a PasswordEncoder segítségével a Spring Security ellenőrzi majd a bejelentkezéskor megadott jelszót a MongoDB-ben tárolt hash alapján.

## Következő lépés: SecurityConfig bekötése

Most két dolgot kell elérnünk:
1. A Spring Security a saját CustomUserDetailsService osztályodat használja a MongoDB-ben tárolt felhasználók betöltéséhez.
2. A bejelentkezésnél az email-címet használja felhasználónév helyett.

Régi SecurityConfig osztály:
```java

package hu.nagraggini.budget_tracker.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

// Konfigurációs osztályt jelöl.
@Configuration
public class SecurityConfig {

        // A Spring számára létrehoz egy kezelendő objektumot.
        @Bean
        // PasswordEncoder: egy interfész, amely meghatározza a jelszókezelés
        // műveleteit.
        public PasswordEncoder passwordEncoder() {
                // BCryptPasswordEncoder: ennek egy konkrét megvalósítása.
                return new BCryptPasswordEncoder();
                // A Spring ezután automatikusan be tudja injektálni a PasswordEncoder
                // objektumot a UserService osztályba.
        }

        @Bean
        public SecurityFilterChain securityFilterChain(HttpSecurity http)
                        throws Exception {

                http.authorizeHttpRequests(auth -> auth
                                .requestMatchers(
                                                "/api/auth/register",
                                                "/api/auth/csrf",
                                                "/css/**",
                                                "/js/**",
                                                "/login")
                                // A megadott útvonalakat bejelentkezés nélkül is el lehet érni. A
                                // regisztrációhoz ez szükséges.
                                .permitAll()
                                // Minden más végpont csak hitelesített felhasználó számára érhető el.
                                .anyRequest().authenticated())
                                // formLogin: Bekapcsolja a Spring Security alapértelmezett bejelentkezési
                                // oldalát. Később
                                // ezt saját Thymeleaf login oldallal váltjuk le.
                                .formLogin(Customizer.withDefaults());

                return http.build();
        }

}
```

Itt az új SecurityConfig osztály:
```java

package hu.nagraggini.budget_tracker.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

        // A Spring számára létrehoz egy kezelendő objektumot.
        @Bean
        // PasswordEncoder: egy interfész, amely meghatározza a jelszókezelés
        // műveleteit.
        public PasswordEncoder passwordEncoder() {
                return new BCryptPasswordEncoder();
                // A Spring ezután automatikusan be tudja injektálni a PasswordEncoder
                // objektumot a UserService osztályba.
        }

        @Bean
        // A Spring Security szűrőkön (filtereken) keresztül engedi át a beérkező HTTP
        // kéréseket. Ez a metódus rakja össze ezt a szűrőláncot.
        public SecurityFilterChain securityFilterChain(HttpSecurity http)
                        throws Exception {

                http.authorizeHttpRequests(auth -> auth
                                .requestMatchers(
                                                "/api/auth/register",
                                                "/api/auth/csrf",
                                                "/css/**",
                                                "/js/**",
                                                "/login")
                                // A megadott útvonalakat bejelentkezés nélkül is el lehet érni. A
                                // regisztrációhoz ez szükséges.
                                .permitAll()
                                // Minden más végpont csak hitelesített felhasználó számára érhető el.
                                .anyRequest().authenticated())

                                // Bekapcsolja a klasszikus bejelentkezési űrlapos (session-alapú) hitelesítést.
                                .formLogin(form -> form
                                                .usernameParameter("email")
                                                .permitAll());

                return http.build();
        }
}
```

Indítsd el az appot, terminálba: `./run.sh`

Ha a terminálban ezt látod:
Global AuthenticationManager configured with UserDetailsService bean
with name customUserDetailsService

Ez azt jelenti, hogy a Spring Security már a saját CustomUserDetailsService osztályodat használja, nem az alapértelmezett memóriabeli felhasználókezelést.

Sikeres bejelentkezés után ide jutunk:
http://localhost:8080/?continue

# Egyedi bejelentkezési felület beállítása

1. Beállítjuk a saját /login oldalt.
2. Engedélyezzük a Thymeleaf login sablon megjelenítését.
3. Beállítjuk a sikeres és sikertelen bejelentkezés kezelését.
4. Létrehozzuk a templates/login.html fájlt Tailwind CSS-sel.

Most azt állítjuk be, hogy a Spring Security ne a saját automatikusan generált bejelentkezési oldalát mutassa, hanem a mi Thymeleaf sablonunkat.

1. A SecurityConfig módosítása
A régi securityFilterChain() metódus:
```java
 // Bekapcsolja a klasszikus bejelentkezési űrlapos (session-alapú) hitelesítést.
    .formLogin(form -> form
    .usernameParameter("email")
    .permitAll());
```

Új:
```java
.formLogin(form -> form
        .loginPage("/login")
        .loginProcessingUrl("/login")
        .usernameParameter("email")
        .failureUrl("/login?error")
        .permitAll());
```

Az egyes sorok jelentése és szerepe:

.formLogin(form -> ...)
Bekapcsolja és testre szabja az űrlapalapú hitelesítést a Spring Securityben (a beépített alapértelmezett bejelentkező oldal helyett).

.loginPage("/login")
Megadja azt a GET végpontot (URL-t), ahol a saját, egyedi bejelentkező oldalunk (HTML űrlap) található. Ha egy nem bejelentkezett felhasználó védett oldalra téved, a rendszer ide irányítja át.

.loginProcessingUrl("/login")
Ez az a POST végpont, ahová a bejelentkező űrlap beküldi az adatokat (<form action="/login" method="post">). Ezt az URL-t nem nekünk kell leprogramoznod a Controllerben – a Spring Security belső szűrője elkapja a kérést, és elvégzi az ellenőrzést.

.usernameParameter("email")
Alapértelmezés szerint a Spring a username nevű input mezőt keresi az űrlapban. Ezzel átállítjuk, hogy ehelyett az email nevű mező (<input name="email">) értékét tekintse felhasználónévnek. (A jelszó mező marad az alapértelmezett password, mivel az nincs felülírva).

.failureUrl("/login?error")
Megadjuk, hová irányítsa vissza a rendszer a felhasználót, ha a bejelentkezés sikertelen (pl. rossz e-mail cím vagy jelszó). Az ?error paraméter alapján a frontend oldalon megjeleníthetsz egy hibaüzenetet.

.permitAll()
Engedélyezi, hogy a fenti bejelentkezési és hibaoldalakat mindenki (tehát a még nem bejelentkezett látogatók is) elérje. Enélkül végtelen átirányítási ciklusba kerülne a böngésző.

## Hozzuk létre a Login oldalt kiszolgáló controllert

A controller package-en belül hozz létre egy új Java osztályt:

AuthPageController.java

Tartalma:
```java

package hu.nagraggini.budget_tracker.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AuthPageController {

    @GetMapping("/login")
    public String login() {
        return "login";
    }
}
```

Miért @Controller, és nem @RestController?

- A @Controller visszatérési String értékét a Spring nézetfeloldója sablonnévként értelmezi (pl. "login" esetén a src/main/resources/templates/login.html Thymeleaf nézetet rendereli ki).

- A @RestController (amely magában foglalja a @ResponseBody-t) a visszatérési értéket közvetlenül a HTTP válasz törzsébe írja (API-knál jellemzően JSON-ként, String esetén nyers szövegként), és nem keres hozzá Thymeleaf sablont.

# Egyedi regisztrációs felület beállítása

A login oldal már működik, most elkészítjük a párját. A cél, hogy a felhasználó a böngészőből is tudjon regisztrálni, ne csak Postmanből.

A folyamat:

1. Felhasználó megnyitja a /register oldalt.
2. Kitölti az email címet és a jelszót.
3. A Thymeleaf űrlap elküldi az adatokat a backendnek.
4. Az AuthController meghívja a UserService regisztrációs metódusát.
5. A jelszó BCrypt kódolással kerül a MongoDB-be.
6. Sikeres regisztráció után a login oldalra irányítjuk.

## Hozzuk létre a Register oldalt kiszolgáló controllert

AuthPageController osztály bővítése bővítése.

Nyisd meg az AuthPageController.java fájlt.

Add hozzá ezt a metódust:
```java
@GetMapping("/register")
public String register() {
    return "register";
}
```

A @GetMapping("/register") kezeli a regisztrációs oldal GET kérését.

A return "register"; a templates/register.html fájlt tölti be.

Engedélyeznünk kell a "/register" oldal hozzáférését a nem bejelentkezett felhasználónak.

A SecurityConfig osztályban, ezt ki kell egészíteni:
```java
.requestMatchers(
    "/api/auth/register",
    "/api/auth/csrf",
    "/css/**",
    "/js/**",
    "/login")
```

Ezzel: ",/register"

Utána így fog kinézni: 

```java
.requestMatchers(
    "/api/auth/register",
    "/api/auth/csrf",
    "/css/**",
    "/js/**",
    "/login",
    "/register")
```

Miért fontos ez?

- /register: a regisztrációs HTML-oldal megjelenítése.
- /api/auth/register: a regisztrációs adatok feldolgozása a backendben.
- Mindkettőnek elérhetőnek kell lennie bejelentkezés nélkül.

## Regisztrációs HTML-oldal

Hozd létre ezt a fájlt:

src/main/resources/templates/register.html

name="email"
A backend ezen a néven fogja megkapni az email címet.

minlength="8"
A böngésző már az elküldés előtt ellenőrzi a minimális jelszóhosszt. A szerveroldali validációt ettől függetlenül megtartjuk.

CSRF token
Ugyanúgy, mint a login oldalon, a Spring Security CSRF-védelmét itt sem kapcsoljuk ki.

### Hogyan kapja meg a Controller a HTML-ben megadott adatokat?

A register.html oldalon a th:action="@{/register}" segít, hogya  form elküldje a /register végpontra az adatokat. 

method="post": POST kérést küld.

name="..." : Ezen azonosító alapján hivatkozunk a Controllerben az adott mezőre. 

A lényeg: a HTML name attribútuma és a Controller @RequestParam paramétere összekapcsolódik.

HTML	                 | Controller
name="email"	         | @RequestParam String email
name="password" 	     | @RequestParam String password
name="confirmPassword"	 | @RequestParam String confirmPassword

A Spring automatikusan elvégzi az összerendelést. Nem kell neked külön lekérned a HTML-ből az adatokat!

@PostMapping("/register"): fogadja a POST kérést.

@RequestParam: átveszi a HTML-ből érkező értéket.

Model model: segítségével adatot, például hibaüzenetet adhatsz át a Thymeleaf oldalnak.
Ez az import szükséges a használatához:
`import org.springframework.ui.Model;`

String: a visszatérési érték megadja, melyik oldalt jelenítse meg a Spring MVC.

Ha a két jelszó nem egyezik, akkor visszadunk a felhasználónak egy hibaüezenetet az errorMessage-n keresztül, így:
```java
if (!password.equals(confirmPassword)) {
    model.addAttribute("errorMessage", "A két jelszó nem egyezik!");
    //Maradunk a "/register" oldalon.
    return "register";
}
```

A regisztrációs oldalon, így néz ki az errorMessage div:
```html
<div th:if="${errorMessage}" th:text="${errorMessage}"></div>
```

Adatok átadása a Controller és a Thymeleaf között

A felhasználótól érkező adatokat a @RequestParam segítségével kapjuk meg a Controllerben.

Visszafelé, a Controller által visszaadott Thymeleaf nézet számára a Model model segítségével tudunk adatokat átadni. Ezek az adatok a HTML-ben Thymeleaf-kifejezésekkel érhetők el, például ${errorMessage} formában.

Röviden:

@RequestParam: adat érkezik a böngészőből a Controllerbe.

Model: adatot adunk át a Controllerből a nézetnek.

Így néz ki az adatáramlás:

register.html
A felhasználó kitölti az űrlapot
    ⬇️ 
POST /register
    ⬇️ 
AuthPageController
@RequestParam átveszi az adatokat
    ⬇️ 
UserService
Ellenőrzés, jelszó hash-elése, mentés
    ⬇️ 
UserRepository
Mentés MongoDB-be

#### UserService injektálása

A Controllernek szüksége van a UserService példányára, hogy el tudja menteni az új felhasználót.

Ezt konstruktoros dependency injectionnel oldjuk meg.

Például:
```java
private final UserService userService;

public AuthPageController(UserService userService) {
    this.userService = userService;
}
```

Itt a final azt jelenti, hogy a mező értékét a konstruktorban kell beállítani, és utána már nem módosítható.

## Sikeres regisztráció üzenet megjelenítése

login.html oldalon:
```html
      <div
                        th:if="${param.registered != null}"
                        class="bg-red-500/10 border border-green-500/30 text-green-400 rounded-lg p-3 mb-5 text-sm"
                    >
                        Sikeres regisztráció! Most már bejelentkezhetsz.
                    </div>
```


# MongoDB elérése bárhonnan

Lépj be a MongoDB Atlas fiókodba (cloud.mongodb.com), és válaszd ki azt a Project-et, amelyikben a cluster0.ozvh3zr.mongodb.net klaszter van.

A bal oldali menüben, a Security szekció alatt kattints a Database & Network Access menüpontra.

Kattints a zöld + ADD IP ADDRESS gombra.

A felugró ablakban kattints az ALLOW ACCESS FROM ANYWHERE gombra — ez automatikusan beírja a 0.0.0.0/0 tartományt (vagy kézzel is beírhatod a 0.0.0.0/0 értéket az Access List Entry mezőbe).

Kattints a Confirm gombra, és várd meg, amíg a státusz Active lesz (általában fél–egy perc).

# Email validáció és JWT Token beállítása

## Email validáció

### Módosítjuk a modelt

A User osztályt ki kell egészíteni email validációval és jelszó reset beállítással.

- verificationtoken
- isverified
- resettoken

Módosítjuk a konstruktort. 

Ha valaki regisztrál az oldalra, akkor a backend készít egy egyedi tokent a számára. A tokent az adatbázisban tároljuk el és kiküldjük emailben. Pl.: http://domain.com/token=abcefg
Amikor a felhazsnáló rákattint a linkre, akkor az applikáció megkapja a token az urlből és lecsekkolja, hogy szerepel-e a token az adatbázisban. Ha egyezik a token, akkor a fiók validált lesz (isverified=true).

pom.xml-hez add hozzá ezeket:
```xml
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>

        	<!-- JWT API -->
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-api</artifactId>
            <version>0.11.5</version>
        </dependency>
      
            <!-- JWT implementáció -->
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-impl</artifactId>
            <version>0.11.5</version>
            <scope>runtime</scope>
        </dependency>

        <!-- JWT JSON feldolgozás -->
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-jackson</artifactId>
            <version>0.11.5</version>
            <scope>runtime</scope>
        </dependency>

        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-mail</artifactId>
        </dependency>
```

### Naplózás + verifikációs link útvonal összehangolása

EmailService.java osztályban. A System.err.println helyett SLF4J Logger-t használunk, és a /req/signup/verify útvonalat úgy kezeli, hogy később könnyen legyen hozzá controller-végponthoz.

### Token generálás, lejárat, emailküldés és verifikáló metódus

UserService.java

Regisztrációnál generálunk egy egyedi UUID tokent, beállítunk rá egy lejáratot (pl. 24 óra), elmentjük a usert, és elküldjük a verifikációs emailt. Később egy controllerből könnyen meghívható verifyUser(String token) metódust is hozzáteszünk.

### Verifikálatlan fiók tiltása

CustomUserDetailsService.java 

A Spring Security UserDetails builderében a .disabled(!user.isVerified()) segítségével megakadályozzuk, hogy nem verifikált email-címmel be tudjon lépni a felhasználó.

### Email validáció beállítása

Nem lehet, majd hamis email címmel regisztrálni.

UserRepository interfészben kell ezt hozzáadni:

```java
   // Verifikációs token alapján is megkeressük a felhasználót.
    Optional<User> findByVerificationToken(String verificationToken);
```

RegistrationController osztályt kell ehhez módosítani.

application.properties fájlban be kell állítani a gmail smtp, és a jwt kulcsot.
```properties
# Email konfiguráció - Gmail SMTP
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=${MAIL_USERNAME}
spring.mail.password=${MAIL_PASSWORD}
spring.mail.protocol=smtp
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true
```

AuthController.java: Tisztán a REST API /api/auth/register végpontját kezeli @Valid @RequestBody RegisterRequest DTO-val, a validációs és ütközési hibákat (400, 409) pedig továbbra is a GlobalExceptionHandler fogja meg. A sikeres regisztráció üzenetét is pontosítjuk arra, hogy a verifikációs e-mail kiküldésre került.   

AuthPageController.java: Kivesszük a felesleges PasswordEncoder importot, megtartjuk a böngészős /login és /register űrlap-validációt/hibakijelzést a Model segítségével, és átirányításkor (redirect:/login?registered) jelezzük, hogy szükséges a fiók aktiválása az e-mailben kapott linkkel.  


# JWT konfiguráció
jwt.secret=${JWT_SECRET}

# Hibakezelés
server.error.include-message=always
server.error.include-binding-errors=always
```

TLS-t beállítjuk.

TLS: E-mail verifikációnál (e-mail-címek valódiságának ellenőrzésénél) a TLS (Transport Layer Security) 
egy biztonsági protokoll, amely titkosítja a kapcsolatot az ellenőrzést végző rendszer és a címzett 
levelezőszervere között.
 **`Spring Security`**         | Hozzáférés engedélyezése vagy elutasítása                         |

#### smtp gmail beállítása

Kell egy gmail-es fiók.

https://myaccount.google.com/
Kapcsold be rajta a kétlépcsős azonosítást.

Alkalmazásjelszavak

Add meg az alkalmazás nevét.
Utána látni fogsz egy jelszót.

Hozd létre a .env fájlt a projekt gyökerében:

```.env

MAIL_USERNAME="sajat.cimed@gmail.com"
MAIL_PASSWORD="a16karakteresjelszo"
JWT_SECRET="KESOBB_LESZ ERROL_ SZO"
```

Add hozzá a .gitignore fájlhoz, hogy véletlenül se töltsd fel GitHubra: .env

GitHub-os projekted Secrets részére is tölts fel a felhasználónevet és jelszót.

## JWT

Mi az a JWT?
A JWT egy digitális token, amely igazolja, hogy egy felhasználó sikeresen hitelesítette magát.

Például:

1. A felhasználó bejelentkezik.
2. A szerver ellenőrzi a felhasználónevet és jelszót.
3. Ha minden rendben, a szerver generál egy JWT tokent.
4. A kliens eltárolja a tokent.
5. A következő kéréseknél elküldi a tokent.
6. A szerver ellenőrzi a tokent, és az alapján azonosítja a felhasználót.

Minden alkalmazásindításkor új kulcs generálódik.

Ez azt jelenti, hogy:

- Újraindítás előtt generált tokenek érvénytelenné válnak.
- Több alkalmazáspéldány esetén eltérő kulcsok keletkezhetnek.

Éles alkalmazásban a kulcsot konfigurációból, például környezeti változóból kell betölteni.

JWT token generáláse Linux Mint-en:
Terminálba:
```
sudo apt update
sudo apt install openssl
openssl rand -base64 32
```

A .env fájlba másold be a generált kulcsot.

GitHub-os projekted Secrets részére is tölts fel a jelszót.

Töltsd fel a .env fájlt a render.com-on a settings rlszen az environment-en belül.

Terminálba: `mvn clean install`

### A célarchitektúra

| Komponens                     | Feladatkör / Felelősség                                           |
| :---------------------------- | :---------------------------------------------------------------- |
| **`AuthController`**          | Regisztráció és bejelentkezés kezelése                            |
| **`UserService`**             | Felhasználó kezelése, BCrypt jelszó-titkosítás, email-verifikáció |
| **`MongoDB`**                 | User adatok perzisztens tárolása                                  |
| **`JwtService`**              | JWT token generálása és érvényességének ellenőrzése               |
| **`JwtAuthenticationFilter`** | Bearer token ellenőrzése minden védett kérésnél                   |
|                               |

A utils package-be hozd létre a JwtTokenUtil osztályt. Ez lesz a biztosági réteg (security layer).

controller package-ben hozd létre a VerificationController osztályt.

### Bearer JWT ellenőrzés

JwtTokenUtil.java: Megtartjuk a generateToken, validateToken és extractEmail metódusokat, és hozzáteszünk egy isTokenValid(String token, String email) segédmetódust is, hogy a filter kényelmesen össze tudja vetni a tokenből kiolvasott e-mail-címet a felhasználóval.

JwtAuthenticationFilter.java: Új OncePerRequestFilter osztály, amely minden kérésnél ellenőrzi az Authorization: Bearer <token> fejlécet. Ha érvényes a token, betölti a felhasználót a CustomUserDetailsService-en keresztül, és beállítja a SecurityContextHolder-ben.

SecurityConfig.java: Beállítjuk az AuthenticationManager bean-t, engedélyezzük a nyilvános végpontokat (/api/auth/**, /login, /register, /css/**, /js/**), és a JwtAuthenticationFilter-t a UsernamePasswordAuthenticationFilter elé helyezzük a szűrőláncban.

security package-be JwtAuthenticationFilter osztály.

SecurityConfig

Email-verifikációs végpont beállítása a VerificationController osztályban.

Terminálba: `mvn clean install`

# Debugging

Terminálba: `mvn clean compile`

`./run.sh`

# 24 órás türelmi idő beállítása az email cím megerősítéséhez

Ezeket az osztályokat kell módosítani hozzá:
User
CustomUserDetailsService

# STMP helyett Brevo Free

Brevo ingyenes csomagjában is szükséges egy elfogadott, ellenőrzött feladó. A Gmail-címedet feladóként külön ellenőrizheted, saját domaint viszont nem feltétlenül kell vásárolnod. 
Home+1


Amit beállítunk:
1. Bárki megadhatja a saját emailcímét a regisztrációkor.
2. A Budget Tracker generál egy ellenőrző tokent.
3. A Brevo elküldi az ellenőrző linket.
4. A felhasználó rákattint.
5. A Spring Boot ellenőrzi a tokent, és aktiválja a fiókot.
A napi 300 emailes ingyenes keret ehhez bőven elegendő.

Regisztrálj ide:
https://onboarding.brevo.com/account/register

## Brevo API-kulcs létrehozása

A Brevo Dashboardon:
1. Keresd meg a Settings menüpontot.
2. Nyisd meg az SMTP & API részt.
3. Válaszd az API Keys fület.
4. Kattints a Generate a new API key gombra.
5. Nevezd el: budget-tracker.
6. Másold ki az API-kulcsot.
   
Environment variable	Érték
BREVO_API_KEY	Saját Brevo API-kulcs
BREVO_SENDER_EMAIL	Brevo-ban ellenőrzött feladó emailcímed

Biztonság
 Az API-kulcsot ne töltsd fel GitHub-ra, secret-nek állítsd be, valamint render.com-ra is.

## Feladó emailcím ellenőrzése

A Brevo felületén keresd meg:

Settings → Senders, Domains & Dedicated IPs → Senders

Add hozzá a feladó emailcímedet, és végezd el az ellenőrzést.

Az új folyamat:
EmailService → RestClient → Brevo HTTPS API → felhasználó

A Brevo API végpontja:
https://api.brevo.com/v3/smtp/email

A Brevo JSON formátumú kérést vár, amely tartalmazza a feladót, a címzettet, a tárgyat és a HTML-tartalmat.

## IP címek engedélyezése

### Lokális

https://app.brevo.com/security/authorised_ips oldalon engdélyezd a saját ip címedet, melyet itt tudsz lecsekkolni: https://www.whatismyip.com/

### Render.com

A Renderen a következőket kell tennünk:

1. Nyisd meg a Render Dashboard oldalt.
2. Válaszd ki a Budget Tracker Web Service-t.
3. Kattints a Connect menüre.
4. Válaszd az Outbound fület.
5. Másold ki az ott megjelenő IP-tartományokat a https://app.brevo.com/security/authorised_ips-ra.

# Oracle VM hosztolás beállítása

<!--TODO -->

https://chatgpt.com/s/t_6b0bdfb03eb88191876f0c2041e0cf88