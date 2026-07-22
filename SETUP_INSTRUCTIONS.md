# Setup Instructions

## 1. pom.xml me ek dependency add karo (email bhejne ke liye)

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-mail</artifactId>
</dependency>
```

## 2. application.properties me ye lines add karo (sirf PEHLI BAAR ke defaults ke liye)

Ye values sirf tab use hongi jab app **pehli baar** start hoga aur database khaali hoga. Uske baad shop name / admin name / phone / notification-email sab `/api/settings` API se hi change hoga — properties file dobara edit ya restart karne ki zaroorat nahi.

```properties
# Pehli baar seed karne ke liye defaults - baad me /api/settings se override ho jayega
shop.name=Shree Balaji Shuttering House
admin.notification.email=YOUR_ADMIN_EMAIL@gmail.com
admin.name=YOUR_NAME
admin.phone=YOUR_PHONE_NUMBER

# Gmail SMTP settings (ye hamesha properties me hi rahega, email bhejne ke liye)
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=YOUR_GMAIL_ID@gmail.com
spring.mail.password=YOUR_16_CHAR_APP_PASSWORD
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true
```

**Gmail App Password kaise banayein** (normal Gmail password nahi chalega):
1. Google Account -> Security -> 2-Step Verification ON karo
2. Security -> "App passwords" me jao
3. "Mail" select karke ek 16-character password generate karo
4. Wahi password `spring.mail.password` me daalo (spring.mail.username me apna gmail id daalo)

## 3. Naye/Modified files (is zip me)

**Modified:**
- entity/Role.java — CUSTOMER role add hua
- entity/CustomerEntity.java — email, password, fatherName add hue (registered customer = yahi record)
- entity/InvoiceEntity.java — paymentStatus, amountPaid add hue (price/date calculation waisa hi hai)
- repository/CustomerRepo.java — findByEmail, existsByEmail
- security/UserDetailsServiceImpl.java — ab UserRepo aur CustomerRepo dono check karta hai
- security/SecurityConfig.java — naye endpoints ke liye rules
- service/AuthService.java — customer register/login add hua
- service/InvoiceService.java — markPayment() add hua
- controller/AuthController.java — /api/auth/customer/register add hua
- controller/InvoiceController.java — PUT /api/invoices/{id}/payment add hua
- exception/GlobalExceptionHandler.java — 3 naye exception handlers

**New:**
- entity/RequestStatus.java, RecipientType.java, PaymentStatus.java
- entity/RentalRequestEntity.java, NotificationEntity.java
- repository/RentalRequestRepo.java, NotificationRepo.java
- dto/CustomerRegisterRequest.java, PaymentUpdateRequest.java
- exception/ShopNameMismatchException.java, InsufficientStockException.java, InvalidRequestStateException.java
- service/EmailService.java, NotificationService.java, RentalRequestService.java, ShopSettingsService.java
- controller/PublicController.java, RentalRequestController.java, NotificationController.java, SettingsController.java
- entity/ShopSettingsEntity.java, repository/ShopSettingsRepo.java

## Settings API example (admin ke liye)

```
PUT /api/settings
Authorization: Bearer <admin JWT>
Content-Type: application/json

{
  "shopName": "Shree Balaji Shuttering House",
  "adminName": "Aditya",
  "adminPhone": "9876543210",
  "adminNotificationEmail": "admin@example.com"
}
```
Isse shop name, admin ka naam/phone/email — sab kabhi bhi bina redeploy/restart ke change ho sakta hai.

**Unchanged (as requested — no change to product/price/invoice calculation logic):**
- ProductEntity.java, ProductRepo.java, ProductService.java, ProductController.java
- CustomerController.java, CustomerService.java
- JwtUtil.java, JwtAuthFilter.java
- UserEntity.java, UserRepo.java

## 4. Naye API endpoints (summary)

| Kaam | Method | Endpoint | Kaun |
|---|---|---|---|
| Customer register (shop name verify) | POST | `/api/auth/customer/register` | Public |
| Login (admin/staff/customer sab ke liye same) | POST | `/api/auth/login` | Public |
| Bina login stock dekhna (shop name daal ke) | GET | `/api/public/products?shopName=Shree Balaji Shuttering House` | Public |
| Customer material request bhejta hai | POST | `/api/requests` | CUSTOMER |
| Customer apni requests dekhta hai | GET | `/api/requests/my` | CUSTOMER |
| Admin/Staff saari requests dekhte hain | GET | `/api/requests` | ADMIN/STAFF |
| Admin/Staff pending requests dekhte hain | GET | `/api/requests/pending` | ADMIN/STAFF |
| Admin/Staff request deliver karte hain (invoice ban jata hai) | PUT | `/api/requests/{id}/deliver?productId=1` | ADMIN/STAFF |
| Admin/Staff request reject karte hain | PUT | `/api/requests/{id}/reject` | ADMIN/STAFF |
| Admin apni notifications dekhta hai | GET | `/api/notifications/admin` | ADMIN/STAFF |
| Customer apni notifications dekhta hai | GET | `/api/notifications/me` | CUSTOMER |
| Notification read mark karna | PUT | `/api/notifications/{id}/read` | Any logged in |
| Admin payment update karta hai | PUT | `/api/invoices/{id}/payment` | ADMIN/STAFF |
| Shop name/admin naam/phone/email dekhna | GET | `/api/settings` | Public |
| Shop name/admin naam/phone/email change karna | PUT | `/api/settings` | ADMIN |

## 5. Flow kaise kaam karta hai (aapke 6 points ke hisaab se)

1. **Alag dashboard**: Login response me `role` field (ADMIN/STAFF/CUSTOMER) aata hai — frontend usi se decide karega kaunsa dashboard dikhana hai. Har role ke apne-apne endpoints hain (upar table dekho).
2. **Product/price/calculation**: `ProductEntity`, `ProductService`, invoice ka `calculateTotalDays()`/`calculateTotalPrice()` — kuch bhi touch nahi kiya.
3. **Customer register/login -> admin ko notification**: `AuthService.registerCustomer()` aur `login()` dono `notificationService.notifyAdmin(...)` call karte hain — email + dashboard dono par jata hai.
4. **Bina login product dekhna**: `PublicController` — shop name match hote hi stock dikh jata hai, login nahi chahiye.
5. **Customer request bharta hai -> admin ko notification -> deliver karne par customer ko message**: `RentalRequestController` + `RentalRequestService.deliverRequest()` — stock deduct hota hai, invoice banta hai, customer ko notification jata hai.
6. **Invoice ka date/return date/payment**: Existing `PUT /api/invoices/{id}` se return date (`localDate`) set hote hi calculation automatic ho jata hai (jaisa pehle tha). Payment ke liye naya `PUT /api/invoices/{id}/payment` — admin "PAID"/"PARTIAL" mark karega, customer ko message jayega. Baki payment ho to admin existing customer CRUD (`/api/customers/**`) se manage kar sakta hai.
