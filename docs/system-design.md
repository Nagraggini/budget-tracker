# Budget Tracker – Funkciók és állapotuk

| Funkció                   | Állapot          |
| ------------------------- | ---------------- |
| Spring Boot               | Igen             |
| Spring Security           | Igen             |
| Felhasználói regisztráció | Igen             |
| Bejelentkezés             | Igen             |
| BCrypt jelszóhash-elés    | Igen             |
| MongoDB adatbázis         | Igen             |
| REST API                  | Igen, részben    |
| JWT autentikáció          | Igen             |
| Bevétel- és kiadáskezelés | Fejlesztés alatt |

# Tech Stack

- Backend: Java 21 + Spring Boot
- Adatbázis: MongoDB Atlas
- Frontend: Thymeleaf + JavaScript
- Biztonság: Spring Security + BCrypt
- API: REST / JSON
- Pénznemek: HUF, EUR, USD
- Funkció: minden regisztrált felhasználó kizárólag a saját bevételeit és kiadásait kezelheti.
- Megjelenés: sötét és világos téma.

# SpringBoot alapok

1. Controller
2. Services
3. Repository
4. Entity

Egy igazi backned rendszerben, nem csak egy funkció van, hanem rengeteg. Pl.: users, orders, payment, subscription, admin stb.

A tutorial projekt bemutatja a funkciókat több csomagban szétszórva. Az üzleti appokban, nem controller, services, repository-k szerint vannak csoportosítva a csomagok, hanem funkciók szerint (order, product, subscription, user).

A user-en belül lehet API, vagy controller, application, domain, business logic.

Így könnyebb megérteni és skálázni.

A programozásban a scale (skálázás / skálázhatóság) azt a képességet jelenti, hogy egy rendszer vagy szoftver a növekvő terheléshez (több felhasználó, adat vagy kérés) alkalmazkodni tud anélkül, hogy lelassulna vagy összeomlana

# Annotációk

- @Component (Ez az összes többi annotáció őse (általános sztereotípia). Azt jelzi a Springnek, hogy az adott osztályt Spring Bean-ként kell kezelnie (példányosítania és az ApplicationContext-ben tárolnia), így később bárhova beinjectálható (@Autowired). Nem csak rendelésekre vagy felhasználókra vonatkozik, hanem bármilyen általános segédosztályra, ami nem illik bele a másik három kategóriába.)
- @Service (Az osztályokt jelöljük meg vele, amik az üzleti logikát tartalmazzák.)
- @Repository (Azok az osztályok, amik interaktálnak az adatbázissal.)
- @Controller [Összeköti a HTTP végpontokat (URL-eket) a háttérben futó Java metódusokkal, és eldönti, melyik weboldal (pl. Thymeleaf sablon) jelenjen meg a felhasználónak.]

# Rendszer leírás

**config csomag SecurityConfig osztály:**
Összeköti az új felhasználó létrehozását a BCrypt jelszó-összehasonlítással. A securityFilterChain metódusában megadjuk, hogy mely végpontok elérhetőek bejelentkezés nélkül is.

**controller csomag:**
AuthController osztály:
A /register REST API végpontot szolgálja ki és a regisztrációhoz szükséges adatokat JSON-ból RegisterRequest objektummá alakítja ki.

AuthPageController osztály:
Megjeleníti a bejelentkezési meg regisztrációs oldalt. A /register végpontra küldött PostMapping kérés esetén ellenőrizzük, hogy ki van-e töltve az email cím mező, ha nem visszadobjuk a regisztrációt. Így ezzel nem csak a frontend oldalon dobjuk vissza a kérést, hanem a backend odalon is ez a védő háló. Még egy jó pár dolgot ellenőriz, pl.: email cím formátuma.

DatabaseController osztály: Ez az osztály biztosítja a MongoDB-vel a kapcsolatot, melyet le lehet ellenőrizni a /database-status végponton.

HomeController osztály: A Thymeleaf megkeresi a templates/home.html fájlt és azt jelenití meg.

VerificationController osztály:
Ellenőrzi, hogy nem járt-e le a regisztrációs linkben szereplő token.

**dto csomag:**
ErrorResponse osztály:



