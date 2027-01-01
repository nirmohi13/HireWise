# HireWise – Smart Recruitment & Talent Matching System

## 1. Project Overview

HireWise is a web-based recruitment and talent matching platform designed to simplify the hiring process by connecting job seekers with recruiters.

The platform allows candidates to create profiles, manage their skills, explore job opportunities and apply for suitable positions. Recruiters can publish job openings, review applications, update application statuses and discover potential candidates through an AI-based matching mechanism.

The system uses Natural Language Processing (NLP) techniques to calculate textual similarity between job requirements and candidate profiles.

## 2. Technologies Used

### Frontend
- Angular 21
- TypeScript
- HTML5
- CSS3
- Angular Router
- Angular HTTP Client

### Backend
- Java 17
- Spring Boot 4
- Spring Security
- Spring Data JPA
- REST APIs
- JWT Authentication
- BCrypt Password Encryption

### Database
- MySQL 8

### AI/ML
- TF-IDF (Term Frequency–Inverse Document Frequency)
- Cosine Similarity

### Development Tools
- Visual Studio Code
- MySQL Command Line Client
- Maven
- Node.js and npm

## 3. Key Features

### Candidate Module
- Candidate registration and login.
- Secure authentication using JWT.
- Create and update candidate profiles.
- Add and delete technical skills.
- Browse available job opportunities.
- Apply for jobs.
- View submitted applications and their current statuses.

### Recruiter Module
- Recruiter registration and login.
- Create and manage job postings.
- View personal job listings.
- Review applications received for posted jobs.
- Update application statuses.
- View AI-based candidate matching results.

### AI-Based Talent Matching
- Analyses job descriptions and candidate profile information.
- Uses TF-IDF to represent text as numerical vectors.
- Applies cosine similarity to calculate textual similarity.
- Displays candidate matching percentages to assist recruiters.

**Note:** The matching percentage is a textual similarity indicator. It is not a probability of selection and does not automatically shortlist or reject candidates.

### Security
- JWT-based authentication.
- Password hashing using BCrypt.
- Role-based access control for candidates and recruiters.
- Recruiter ownership verification for job-related operations.

## 4. Project Structure

```text
HireWise/
│
├── backend/
│   ├── src/
│   │   └── main/
│   │       ├── java/com/hirewise/
│   │       │   ├── config/
│   │       │   ├── controller/
│   │       │   ├── dto/
│   │       │   ├── entity/
│   │       │   ├── exception/
│   │       │   ├── repository/
│   │       │   ├── security/
│   │       │   └── service/
│   │       └── resources/
│   │           └── application.properties
│   └── pom.xml
│
├── frontend/
│   ├── src/
│   │   └── app/
│   │       ├── guards/
│   │       ├── interceptors/
│   │       ├── pages/
│   │       └── services/
│   ├── angular.json
│   └── package.json
│
├── database/
│   └── hirewise_schema.sql
│
└── README.md
```

## 5. Installation and Execution

### Prerequisites
Install the following software:
- Java JDK 17
- Node.js and npm
- Angular CLI
- MySQL Server 8
- Visual Studio Code

### Step 1: Database Configuration

Start the MySQL server and create the database:

```sql
CREATE DATABASE hirewise_db
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;
```

The database structure is provided in:

`database/hirewise_schema.sql`

The Spring Boot application also uses Hibernate's `ddl-auto=update` setting to create or update tables when it starts.

### Step 2: Configure Environment Variables

The backend requires two environment variables:

- `DB_PASSWORD` – MySQL root password.
- `JWT_SECRET` – Base64-encoded JWT signing secret.

Set these variables in your local environment. Do not hardcode passwords or secret keys in the project files or upload them to public repositories.

Example for a PowerShell session:

```powershell
$env:DB_PASSWORD = "your_mysql_password"
$env:JWT_SECRET = "your_base64_jwt_secret"
```

### Step 3: Run the Backend

Open a terminal and navigate to the backend directory:

```powershell
cd backend
```

Run the Spring Boot application:

```powershell
.\mvnw.cmd spring-boot:run
```

The backend runs at:

`http://localhost:8080`

### Step 4: Run the Frontend

Open another terminal and navigate to the frontend directory:

```powershell
cd frontend
```

Install dependencies:

```powershell
npm install
```

Start the Angular development server:

```powershell
ng serve
```

The frontend runs at:

`http://localhost:4200`

### Step 5: Access HireWise

Open the following URL in your browser:

**http://localhost:4200**

Register as a candidate or recruiter to access the corresponding dashboard and features.

## 6. AI Matching Methodology

HireWise implements a text-based matching approach using two NLP techniques.

**TF-IDF:** Converts job descriptions and candidate information into numerical representations based on the importance of words in the text.

**Cosine Similarity:** Measures the similarity between the resulting text vectors.

The similarity score is converted into a percentage and displayed to recruiters to support their candidate evaluation process.

## 7. Future Enhancements

- Resume upload and automated resume parsing.
- Advanced semantic matching using machine learning models.
- Email notifications for application updates.
- Interview scheduling and management.
- Advanced recruiter analytics.
- Improved candidate recommendations.

## 8. Conclusion

HireWise demonstrates how modern web technologies, secure authentication and NLP-based matching techniques can be integrated to develop a recruitment management platform.

It aims to make recruitment more organised, accessible and efficient while supporting recruiters in identifying potentially suitable candidates.

---

**Project Name:** HireWise – Smart Recruitment & Talent Matching System

**Developed using:** Angular, Spring Boot, Java, MySQL and NLP-based matching techniques.