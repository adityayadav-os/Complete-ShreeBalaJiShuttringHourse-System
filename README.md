# Shree Balaji Shuttering House App — Complete Project

Aapne jo zip diya tha usme sirf **naye/modified files** thi (ye ek existing project ka "patch"
tha — poora project nahi). Maine us zip ke andar ki har file check karke dekha ki wo kin
classes ko use/import kar rahi hain, aur jo bhi cheez missing thi (base project files jo
zip me nahi thi) wo maine khud bana di hai taaki poora project compile/run ho sake.

## Maine ye NAYI files add ki (pehle missing thi)

| File | Kyun chahiye thi |
|---|---|
| `pom.xml` | Maven dependencies (Spring Web, JPA, Security, Validation, Mail, JWT, MySQL driver) |
| `src/main/resources/application.properties` | DB connection, JWT secret, mail settings, shop defaults |
| `ShreeBalaJiSettringHouseAppApplication.java` | Spring Boot ka main entry point (bina iske app start hi nahi hoga) |
| `entity/UserEntity.java` | Admin/Staff login record — `AuthService`, `UserDetailsServiceImpl` isko use karte the |
| `entity/ProductEntity.java` | Stock item (patree/bally/chahali/phrma + rate) — Invoice/Request/Public sab isko use karte the |
| `repository/UserRepo.java`, `repository/ProductRepo.java`, `repository/InvoiceRepo.java` | Zip ki files inhe import kar rahi thi, defined kahin nahi thi |
| `service/ProductService.java`, `service/CustomerService.java` | `PublicController` aur `CustomerController` ke liye |
| `controller/ProductController.java`, `controller/CustomerController.java` | Product/Customer ka CRUD API |
| `security/JwtUtil.java`, `security/JwtAuthFilter.java` | JWT bina koi login/security kaam nahi karta |
| `dto/AuthResponse.java`, `dto/LoginRequest.java`, `dto/RegisterRequest.java` | `AuthController`/`AuthService` inhe use kar rahe the |
| `exception/ResourceNotFoundException.java`, `DuplicateResourceException.java`, `InvalidRoleException.java`, `ErrorResponse.java` | `GlobalExceptionHandler` inhe use kar raha tha |

Aapke original zip ki saari 25 files (controllers, services, entities, security, repos)
bilkul waisi hi hain — unme maine kuch change nahi kiya.

## ⚠️ Important — test karne se pehle ye 3 cheeze zaroor karo

Maine is sandbox me **Maven/internet na hone ki wajah se actual `mvn` build nahi chala
paaya** — maine sirf har file ka code manually line-by-line verify kiya hai (imports,
method signatures, cross-references sab match ho rahe hain). Isliye pehli baar build karte
waqt agar koi chhoti typo error aaye to mujhe error message bhej dena, turant fix kar dunga.

1. **MySQL database bana lo**:
   ```sql
   CREATE DATABASE shreebalaji_db;
   ```
   (Ya `application.properties` me `spring.datasource.url` change karke apna DB use karo.)

2. **`application.properties` me ye values apni daalo** (abhi placeholder hain):
   - `spring.datasource.password` — apna MySQL password
   - `spring.mail.username` / `spring.mail.password` — Gmail id + 16-char App Password
   - `admin.notification.email`, `admin.name`, `admin.phone` — pehli baar seed hone wale defaults
   - `jwt.secret` — chaho to apna random string daal do (already ek default daala hai, chalega bhi)

3. **Run karo**:
   ```bash
   mvn spring-boot:run
   ```
   ya IntelliJ/Eclipse me `ShreeBalaJiSettringHouseAppApplication.java` run karo.

App `http://localhost:8080` par start hoga. Pehla ADMIN account banane ke liye:
```
POST /api/auth/register
{ "name": "Aditya", "email": "you@gmail.com", "password": "yourpass", "role": "ADMIN" }
```

Baaki sab endpoints ke liye `SETUP_INSTRUCTIONS.md` dekho (usi zip ke saath tha).
