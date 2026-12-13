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
ErrorResponse osztály: A hibakezeléseknél lesz hasznos, hogy itt a konstruktoron keresztül tudunk létrehozni ErrorResponse objektumot, aminek be tudjuk állítani a status és a message értékeit. Természetesen vannak getter-ei meg setter-ei is az osztálynak.

RegisterRequest osztály: Új felhasználóról tudunk itt létrehozni egy objektumot, aminek tartalmaznia kell az email címet és a jelszót. Van benne egy kis hibakezelés is pl.: nem engedi üresen elmenteni a mezőket stb.

**exception csomag:**
GlobalExceptionHandler osztály: Lehetővé teszi, hogy a Controller osztályoktól elkülönítve, központilag kezeljük a REST API hibáit. DTO validációs hibák kezelése. Már regisztrált e-mail-cím kezelése.

**model:**
User osztály: Itt tudunk létrehozni User objektumot, aminek be tudjuk állítani az alap adatait, melyeket az adatbázisban fogunk eltárolni.

Alap adatok:
- id
- email
- password (BCrypt hash formátumban tárolt jelszó.)
- role
- preferredCurrency
- theme
- verificationToken (JWT token, amit emailben küldünk ki a felhasználónak.)
- verified (Már validálta-e az email címét.)
- verificationTokenExpiry (A token lejárata, 24 óra után lejár.)
- resetToken (Elfelejtett jelszó / reset flow-hoz előkészített mezők.)
- resetTokenExpiry (Elfelejtett jelszó / reset flow-hoz előkészített mezők.)

A canLogin metódusban ellenőrizzük le, hogy validálva van-e az email cím, ha nem, akkor a csekkoluk, hogy lejárt-e a token. Ha lejért, akkor nem engedjük be a felhasználót. 

**repository:**
UserRepository interfész: Ez egy szerződés, amiben megmondjuk, hogy melyik metódusokat kötelező megvalósítania az őt implementáló osztálynak. 

findByEmail metódus: Optional<User>-t ad vissza, így a hívó fél biztonságosan kezelheti a hiányzó felhasználót.

findByVerificationToken metódus: Verifikációs token alapján is megkeressük a felhasználót.

**security csomag:**
JwtAuthenticationFilter osztály: A JwtAuthenticationFilter a szűrő a stateless (állapotmentes) JWT-alapú hitelesítés hídszerepét tölti be a beérkező HTTP-kérések és a Spring Security között.

Mivel a szerver nem tárolja el a hitelesítést, ezért ha rákattintunk valamire az oldalon, akkor a hitelesítés nélküli védett kéréseket automatikusan elutasítja az oldal.

A JwtAuthenticationFilter szerveroldali Spring szűrő – a beérkező kérés Authorization fejlécéből kiolvassa a már meglévő Bearer <token> értéket.

Magát a tokent a kliens (böngészőbeli JS/fetch/Axios, mobilapp vagy Postman/teszt) tárolja el a bejelentkezés után, és a kliens csatolja oda a kimenő kérésekhez. (Válasznál sem ő rakja bele a tokent; a válaszoldalon legfeljebb a kéréshez tartozó SecurityContext él a kérés feldolgozásáig.)

A Spring Security tudni fogja, hogy be vagyunk lépve.
 
**service csomag:**
CustomUserDetailsService osztály: Megvalósítja a UserDetailsService interfészt, amely a Spring Security hivatalos felülete a felhasználói adatok betöltésére a bejelentkezési folyamat során.

EmailService osztály: Ez az osztály felel azért, hogy kiküldjük a validációs emailt a felhasználónak a JWT tokennel. 

UserService osztály: Beállítjuk, hogy a validációs JWT token 24 óráig legyen, csak érvényes.
A findByEmail metódus a UserRepository osztály ugyanilyen nevű metódusát használja és extrában leveszi a szóközöket és mindent kisbetűsre állít át.

A registerUser metódus felel az új felhasználó regisztrálása és az email-verifikációs folyamat elindításáért. 

verifyUser metódus: E-mail-cím megerősítése a linkben kapott token alapján. Igaz értékkel tér vissza, ha a verifikáció sikeres; hamissal, ha érvénytelen vagy lejárt a token.

**utils csomag:**
JwtTokenUtil osztály: A JWT tokenek előállításáért, aláírás-ellenőrzéséért és kiolvasásáért felelős segédosztály, amelyet a bejelentkezési logika és a hitelesítési szűrő használ. A ${jwt.secret} értékét Base64-ből dekódolva HMAC titkos kulcsot hoz létre, és 24 órás érvényességű tokeneket állít elő. A jwt.secret változót a saját gépünkön kell egyszer létrehoz és az értékét el kell tárolnunk egy .env fájlba, ami nincs verziókövetve (szerepel a .gitignore-ban) és fel kell tölteni secretként a GitHub-os projektbe, valamint a render.com-on létrehozott projektbe. 

generateToken metódus: Új, 24 óráig érvényes JWT tokent generál a felhasználó e-mail-címére (subject), beállítja a kiállítási és lejárati időt, majd aláírja és kompakt formátumba alakítja a tokent.

validateToken metódus: Ellenőrzi a JWT token érvényességét, aláírását és lejáratát; érvénytelen, módosított vagy lejárt token esetén false értékkel tér vissza.

extractEmail metódus: Kinyeri és visszaadja a JWT token törzséből (subject) a felhasználó e-mail-címét.

isTokenValid metódus: Összetett ellenőrzést végez: megvizsgálja, hogy a token érvényes-e, és a benne tárolt e-mail-cím egyezik-e a várt felhasználói e-maillel.

 




