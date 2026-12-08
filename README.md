# Kütüphane Yönetim Sistemi (PRJ-1)

Kırklareli Üniversitesi – Yazılım Mühendisliği – **Yazılım Mimarisi ve Tasarımı** dönem projesi.
Java + Swing masaüstü uygulaması, SQLite (ilişkisel) veritabanı.

## Amaç ve kapsam
Üyelerin kitap arama, ödünç alma durumu görme ve rezervasyon işlemlerini; personelin kitap, kopya (envanter), üye, ödünç/iade ve rezervasyon süreçlerini yönetebildiği bir kütüphane uygulaması.

## Özellikler
**Üye:** kullanıcı adı / e-posta / üye no ile giriş • kitap arama (ad, yazar, ISBN, kategori; toplam/ödünçte/uygun kopya ve raf bilgisi) • mevcut ödünçler, son iade tarihleri, gecikme ve ceza • rezervasyon (bekleme listesi) ve iptal • geçmiş işlemler • iletişim bilgisi güncelleme • bildirimler.

**Personel:** üye kaydı, listeleme/arama, üye detayı (ödünç, geçmiş, gecikme, ceza), aktif/pasif yapma • kitap CRUD • kopya ekleme, durum yönetimi (Rafta, Ödünçte, Rezervasyon için ayrılmış, Kayıp, Hasarlı) • ödünç verme (üye uygunluğu, maksimum kitap sayısı, kopya müsaitliği kontrolü) • iade (gecikme günü ve ceza otomatik) • rezervasyonlara kopya atama • sistem ayarları (maks. ödünç sayısı, ödünç süresi, günlük ceza).

**İş kuralları:** ödünçteki kopya tekrar ödünç verilemez • rezerve kopya yalnızca rezerve eden üyeye verilir • gecikmiş kitabı olan üye yeni kitap alamaz • aynı kitabın iki kopyası aynı üyeye verilemez • iade/iptal kopya durumunu doğru günceller • ISBN, e-posta, kullanıcı adı, üye no benzersizdir • şifreler PBKDF2 ile özetlenerek saklanır.

## Teknolojiler
Java 17+, Swing, SQLite (`sqlite-jdbc`), Maven.

## Kurulum ve çalıştırma
1. JDK 17 veya üzeri ve Maven kurulu olmalı.
2. Depoyu klonlayın:  `git clone <depo-baglantisi>`
3. Çalıştırın (veritabanı `library.db` ve örnek veriler ilk açılışta otomatik oluşur):
   ```
   mvn compile exec:java
   ```
   veya tek jar üretmek için: `mvn package` ardından `java -jar target/library-management-system-1.0.0.jar`

**Demo hesaplar:** personel `admin / admin123` • üye `ogrenci1 / 123456` (No: M00001), `ogrenci2 / 123456` (M00002)

## Katmanlı mimari
```
ui (Swing)  →  service (iş kuralları + yetki)  →  dao (JDBC)  →  SQLite
                    ↓ olay yayını
               observer (bildirim, rezervasyon sırası)
model • state • factory • strategy • util
```
Yetki kontrolü servis katmanında (`Session.requireStaff()` / `requireMember()`) yapılır; üye servisleri yalnızca oturumdaki üyenin kayıtlarını döndürür.

## Kullanılan tasarım desenleri (toplam 6)
| # | Desen | Sınıflar | Neden / olmasaydı |
|---|-------|----------|-------------------|
| 1 | **Singleton** | `DatabaseManager`, `AppSettings` | Tek bağlantı ve tek ayar noktası; olmasaydı her DAO ayrı bağlantı açar, transaction yönetimi dağılır. |
| 2 | **Factory** | `UserFactory`, `CopyStateFactory` | Rol / durum değerine göre doğru alt sınıfı üretir; olmasaydı DAO ve servislerde `new Member()/new Staff()` ve if-else dağılırdı. |
| 3 | **Observer** | `EventManager`, `LibraryObserver`, `NotificationObserver`, `ReservationQueueObserver` | İade/ödünç olayında bildirim ve rezervasyon sırası ilerletme `LoanService`'ten bağımsız yürür; olmasaydı `LoanService` her yan etkiyi bilmek zorunda kalırdı. |
| 4 | **State** | `CopyState`, `AvailableState`, `LoanedState`, `ReservedState`, `LostState`, `DamagedState`, `BookCopy` | Kopyanın davranışı durumuna göre değişir, geçersiz geçişler reddedilir; olmasaydı her yerde `if(status==...)` zincirleri olurdu. |
| 5 | **Strategy** (ek) | `FineStrategy`, `DailyRateFineStrategy`, `CappedFineStrategy` | Ceza algoritması değiştirilebilir (ör. üst limitli ceza) ve `LoanService` değişmez. |
| 6 | **DAO / Repository** (ek) | `BaseDao`, `UserDao`, `BookDao`, `CopyDao`, `LoanDao`, `ReservationDao`... | SQL erişimi iş mantığından ayrılır; veritabanı değişirse yalnızca DAO değişir. |

## Abstract class'lar
* `User` (abstract) → `Member`, `Staff` — ortak alanlar + `getRole()`, `canManageLibrary()`
* `CopyState` (abstract) → `AvailableState`, `LoanedState`, `ReservedState`, `LostState`, `DamagedState`
* `BaseDao<T>` (abstract) → `UserDao`, `BookDao`, `CopyDao`, `LoanDao`, `ReservationDao`, `NotificationDao`, `SettingsDao`
* `BaseFrame` (abstract) → `MemberFrame`, `StaffFrame`

## UML diyagramları (Mermaid)

### Use-Case
```mermaid
flowchart LR
  M([Üye]) --- U1(Giriş yap)
  M --- U2(Kitap ara)
  M --- U3(Ödünç/gecikme/ceza görüntüle)
  M --- U4(Rezervasyon yap/iptal et)
  M --- U5(Geçmişi görüntüle)
  M --- U6(İletişim bilgisi güncelle)
  S([Personel]) --- U1
  S --- P1(Üye kaydı ve yönetimi)
  S --- P2(Kitap CRUD)
  S --- P3(Kopya ve envanter yönetimi)
  S --- P4(Ödünç ver / iade al)
  S --- P5(Rezervasyona kopya ata)
  S --- P6(Sistem ayarları)
```

### ER
```mermaid
erDiagram
  USERS ||--o{ LOANS : "member_id"
  USERS ||--o{ RESERVATIONS : "member_id"
  USERS ||--o{ NOTIFICATIONS : "user_id"
  BOOKS ||--o{ BOOK_COPIES : "book_id"
  BOOKS ||--o{ RESERVATIONS : "book_id"
  BOOK_COPIES ||--o{ LOANS : "copy_id"
  BOOK_COPIES ||--o| RESERVATIONS : "copy_id"
  USERS { int id PK  string username  string email  string user_no  string password_hash  string role  string first_name  string last_name  string phone  int active }
  BOOKS { int id PK  string title  string author  string publisher  int publish_year  string category  string isbn  string description  string shelf }
  BOOK_COPIES { int id PK  int book_id FK  string barcode  string status }
  LOANS { int id PK  int copy_id FK  int member_id FK  string loan_date  string due_date  string return_date  real fine_amount }
  RESERVATIONS { int id PK  int book_id FK  int member_id FK  string created_at  string status  int copy_id FK }
  NOTIFICATIONS { int id PK  int user_id FK  string message  string created_at }
  SETTINGS { string key PK  string value }
```

### Class Diagram (abstract class'lar ve ilişkili sınıflar)
```mermaid
classDiagram
  class User { <<abstract>> +getRole() Role +canManageLibrary() bool }
  User <|-- Member
  User <|-- Staff
  class CopyState { <<abstract>> +status() +loan() +returnCopy() +reserve() +cancelReservation() +markLost() +markDamaged() +restore() }
  CopyState <|-- AvailableState
  CopyState <|-- LoanedState
  CopyState <|-- ReservedState
  CopyState <|-- LostState
  CopyState <|-- DamagedState
  BookCopy o-- CopyState : state
  class BaseDao~T~ { <<abstract>> #map(rs) T #query() #update() #insertRow() }
  BaseDao <|-- UserDao
  BaseDao <|-- BookDao
  BaseDao <|-- CopyDao
  BaseDao <|-- LoanDao
  BaseDao <|-- ReservationDao
  class LibraryObserver { <<interface>> +update(event) }
  LibraryObserver <|.. NotificationObserver
  LibraryObserver <|.. ReservationQueueObserver
  EventManager o-- LibraryObserver
  LoanService --> EventManager : publish
  class FineStrategy { <<interface>> +calculate(days) double }
  FineStrategy <|.. DailyRateFineStrategy
  FineStrategy <|.. CappedFineStrategy
  LoanService --> FineStrategy
  UserFactory ..> User : creates
  CopyStateFactory ..> CopyState : creates
```

### Sequence — Personel ödünç verme
```mermaid
sequenceDiagram
  actor Personel
  participant UI as StaffFrame
  participant LS as LoanService
  participant D as DAO'lar
  participant C as BookCopy(State)
  participant EM as EventManager
  participant N as NotificationObserver
  Personel->>UI: üye no + barkod, "Ödünç Ver"
  UI->>LS: lend(memberNo, barcode)
  LS->>LS: Session.requireStaff()
  LS->>D: üye, kopya, ödünç sayısı, gecikme kontrolleri
  LS->>C: loan()  (Available/Reserved → Loaned)
  LS->>D: kopya durumu + loans kaydı (transaction)
  LS->>EM: publish(LOAN_CREATED)
  EM->>N: update(event)
  N->>D: bildirim kaydı
  LS-->>UI: Loan
  UI-->>Personel: "Ödünç verildi, son iade tarihi ..."
```

## Ekip
| Ad Soyad | Öğrenci No | GitHub |
|----------|-----------|--------|
| ... | ... | https://github.com/... |
