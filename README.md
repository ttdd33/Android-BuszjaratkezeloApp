# DÉZS-BusBusters – Vállalati Buszjáratok

Android beadandó (Java, Android Studio) – csapattagok: **Dávid**, **Évi**, **Zsófi**.

## Az alkalmazás célja

Egy üzem dolgozói a vállalati buszjáratokra (munkásjáratokra) előre foglalhatnak helyet a telefonjukon.
A dolgozó kiválasztja az utazás napját, megnézi az aznapi járatokat és a szabad helyeket, helyet foglal,
és a saját foglalásait is kezelheti (megtekintés, lemondás). Az adatok egy közös Firebase adatbázisban vannak,
így minden dolgozó telefonja ugyanazt a foglaltságot látja; a cég előre tudja, melyik járatra hányan utaznak,
a dolgozó pedig biztosan kap helyet.

## A felhasználó által elérhető funkciók

1. **Bejelentkezés** törzsszámmal / felhasználónévvel és jelszóval. A belépés megmarad, amíg ki nem jelentkezik.
2. **Nap kiválasztása** naptárból (múltbeli nap nem választható).
3. **Járatok listája** a kiválasztott napra: név, időtartam, férőhelyek, foglalt helyek (betelt járatnál piros).
   - **Keresés** járat neve alapján (gépelés közben szűr).
4. **Járat részletei**: rendszám, férőhelyek, foglaltak, megállók listája.
5. **Helyfoglalás** a listából vagy a részletes nézetből.
   - Sikeres foglalás üzenet.
   - „A járat betelt” üzenet, ha nincs szabad hely.
   - Egy dolgozó egy napon egy járatra csak egyszer foglalhat.
6. **Saját foglalásaim**: „Aktuális” és „Korábbi” fül, kattintásra a járat részletei.
   - **Lemondás** („Mégse” gomb) megerősítéssel és visszajelzéssel.
   - Üres állapot, ha nincs foglalás.
7. **Menü** az Action Bar-on: Kezdőlap, Saját foglalásaim, Kijelentkezés.
8. **Offline mód**: internet nélkül is látszanak a legutóbb letöltött járatok és foglalások (foglalni és lemondani csak online lehet).

## Firebase beállítása (egyszer kell megcsinálni)

1. [Firebase konzol](https://console.firebase.google.com) › új projekt › **Build › Realtime Database › Create database** (helyszín: europe-west1).
2. **Data** fül › ⋮ menü › **Import JSON** › a `firebase/adatbazis.json` fájl kiválasztása.
3. **Rules** fül › a `firebase/szabalyok.json` tartalmának bemásolása › **Publish**.
4. A Data fül tetején látható címet (pl. `https://valami-default-rtdb.europe-west1.firebasedatabase.app/`)
   írjátok be a `FirebaseService.java` `BASE_URL` konstansába (a végén legyen `/`).

## Teszt felhasználók

| Felhasználónév | Jelszó |
| evi | 1234 |
| david | 1234 |
| zsofi | 1234 |

Tesztadatok (a Firebase-be importálva): 5 járat. A „Ballószög → Üzem” járat szándékosan tele van (a „betelt” üzenet kipróbálásához),
a „Széchenyiváros → Üzem” járaton csak 4 szabad hely van.

## Technikai megvalósítás

- Egy Activity (`MainActivity`) + több Fragment, Navigation Component (`nav_graph.xml`)
- Felületek: ConstraintLayout
- Listák: RecyclerView (`ListAdapter` + `DiffUtil`)
- Navigáció: Toolbar (Action Bar) menü
- Szerver: Firebase Realtime Database, a REST API-ján keresztül **Retrofit**-tel elérve (`FirebaseClient`, `FirebaseService`)
- Lokális adatbázis: Room (`users`, `routes`, `reservations` táblák) – a Firebase adatainak helyi másolata, a felület ezt figyeli LiveData-val
- Nagy felbontású képek: Glide
- Minimum Android verzió: 8.0 (API 26), fordítás: API 37

## Feladatmegosztás

| Tag | Feladatkör |

| **Dávid** | Projekt létrehozása, Gradle függőségek, internet engedély, Retrofit réteg (FirebaseClient, FirebaseService), MainActivity, Toolbar és menü, kijelentkezés, bejelentkezés (LoginFragment, User, UserDao, UserResponse, SessionManager), Glide, README |
| **Évi** | Firebase projekt és kezdő adatok (adatbazis.json, szabalyok.json), Room adatbázis (BusDatabase), szinkronizálás (SyncService, FirebaseMapper), járatok (Route, RouteDao, RouteWithReserved, RouteResponse), naptár, járatlista kereséssel, járat részletei, navigációs gráf, DateUtils |
| **Zsófi** | Foglalások (Reservation, ReservationDao, ReservationWithRoute, ReservationResponse, PushResponse), foglalás és lemondás a Firebase-ben (ReservationService), dialógusok (DialogHelper), Saját foglalásaim képernyő, lemondás, üres állapot |
