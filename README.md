# Shree BalaJi Shuttering House - ERP & Rental Management System

![Project Banner](https://img.shields.io/badge/Status-Completed-success) ![Java](https://img.shields.io/badge/Java-Spring_Boot-blue) ![MySQL](https://img.shields.io/badge/Database-MySQL-orange) ![Frontend](https://img.shields.io/badge/Frontend-HTML%2FCSS%2FJS-yellow)

## 📖 About The Project
This is a full-stack **Enterprise Resource Planning (ERP) & Rental Management System** developed specifically for **Shree BalaJi Shuttering House**. 

The system digitizes the entire business workflow of a shuttering and construction equipment rental business. It eliminates manual ledger books, automates bill calculations, and provides a seamless experience for both the business owner (Admin) and the customers.

## 🚀 Key Features
- **👥 Dual Dashboard System:** Separate, secure login portals for the Admin and Customers.
- **📦 Inventory Management:** Track real-time stock of construction materials (Patree, Bally, Chahali, Phrma).
- **📝 Online Rental Requests:** Customers can raise requests for materials directly from their phones.
- **🧾 Automated Billing & Invoices:** Dynamically calculates total days and rental prices based on the return date.
- **💳 Payment Tracking:** Track partial payments, pending balances, and completely paid bills.
- **📊 Customer Ledger (Khata):** A dedicated ledger page for every customer showing their rental history, current holdings, and return bills.
- **📱 Fully Responsive UI:** The frontend is optimized for mobile phones (Card-based tables for easy viewing) and desktop screens.

## 🛠️ Technology Stack
- **Backend:** Java 17, Spring Boot 3.x, Spring Data JPA, Spring Security (JWT Authentication)
- **Database:** MySQL
- **Frontend:** Vanilla JavaScript (ES6), HTML5, Custom CSS3 (CSS Grid & Flexbox)
- **Build Tool:** Maven

## 💻 How to Run Locally

1. **Clone the repository:**
   ```bash
   git clone <YOUR_GITHUB_REPO_URL>
   cd ShreeBalaJi_Complete_Project
   ```

2. **Database Setup:**
   Create a MySQL database named `shreebalaji_db` or update the credentials in `src/main/resources/application-dev.properties` to match your local MySQL server.

3. **Run the Application:**
   ```bash
   mvn clean spring-boot:run
   ```

4. **Access the App:**
   Open your browser and navigate to: `http://localhost:8080/`

## ☁️ Deployment (Render / Cloud)
The application is structured to be deployed as a **Single Web Service**. The frontend is bundled within the Spring Boot static resources.

To deploy on Render:
1. Create a new Web Service.
2. Set Build Command: `mvn clean package -DskipTests`
3. Set Start Command: `java -jar target/ShreeBalaJiSettringHouseApp-0.0.1-SNAPSHOT.jar`
4. Set Environment Variables:
   - `SPRING_PROFILES_ACTIVE=prod`
   - `DB_URL=jdbc:mysql://<your-cloud-db-url>`
   - `DB_USERNAME=<your-db-username>`
   - `DB_PASSWORD=<your-db-password>`
   - `JWT_SECRET=<your-secure-random-string>`

## 🔒 Security
All sensitive information (like local database passwords and JWT secrets) has been excluded from this repository using `.gitignore` to maintain strict security standards.
