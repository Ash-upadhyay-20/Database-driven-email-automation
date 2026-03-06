# Database Driven Email Automation (Spring Boot)

A **Spring Boot based bulk email automation system** that reads contacts from a **MySQL database** and sends personalized emails with attachments using **SMTP (Gmail)**.

The application supports both:

* **Automated scheduled sending** using Cron
* **Manual triggering via REST API**

It also includes features like **daily send limits**, **delay between emails**, and **automatic database status updates** to avoid duplicate emails.

---

# Features

* Send emails directly from **database contacts**
* **Automatic scheduling** using cron
* **Manual email trigger API**
* **Daily email sending limit**
* **Configurable delay between emails**
* **Resume attachment support**
* **Prevents duplicate emails using `sent` flag**
* **Transactional email marking (sent only after success)**

---

# Tech Stack

| Technology   | Usage                 |
| ------------ | --------------------- |
| Java 25      | Backend language      |
| Spring Boot  | Application framework |
| Spring JDBC  | Database operations   |
| MySQL        | Contact storage       |
| Jakarta Mail | SMTP email sending    |
| Maven        | Dependency management |

---

# Project Structure

```
database-driven-email-automation
│
├── controller
│   └── MailController.java
│
├── model
│   └── Contact.java
│
├── repository
│   └── ContactRepository.java
│
├── scheduler
│   └── MailScheduler.java
│
├── service
│   ├── MailService.java
│   └── SmtpMailSender.java
│
├── BulkEmailApplication.java
│
├── resources
│   └── application.properties
│
└── pom.xml
```

---

# System Architecture

```
                ┌──────────────────────────┐
                │  BulkEmailApplication    │
                │  (Spring Boot Start)     │
                └───────────────┬──────────┘
                                │
                        Enable Scheduling
                                │
                ┌───────────────┴───────────────┐
                │                               │
        MailScheduler                     MailController
        (Cron Job)                        (Manual API)
                │                               │
                └───────────────┬───────────────┘
                                │
                           MailService
                                │
              ┌─────────────────┴─────────────────┐
              │                                   │
        ContactRepository                   SmtpMailSender
              │                                   │
           MySQL DB                          Gmail SMTP
```

---

# How It Works

### Step 1 — Fetch Contacts

The application reads **unsent contacts** from the database:

```sql
SELECT id, first_name, email
FROM contacts
WHERE sent = 0
LIMIT daily_limit;
```

---

### Step 2 — Send Email

Each email is sent through **Gmail SMTP** using Jakarta Mail.

Email includes:

* Personalized greeting
* Email subject
* Resume attachment

---

### Step 3 — Mark Email as Sent

After a successful email send:

```sql
UPDATE contacts
SET sent = 1
WHERE id = ?
```

This prevents sending duplicate emails.

---

### Step 4 — Delay Between Emails

A configurable delay prevents SMTP throttling:

```
app.delay-ms=10000
```

Example:

```
10 seconds between each email
```

---

# Database Setup

Create a MySQL table for storing contacts.

```sql
CREATE TABLE contacts (
    id INT PRIMARY KEY AUTO_INCREMENT,
    first_name VARCHAR(100),
    email VARCHAR(255),
    sent TINYINT DEFAULT 0
);
```

Insert sample contacts:

```sql
INSERT INTO contacts(first_name,email,sent)
VALUES
('John','john@example.com',0),
('Alice','alice@example.com',0);
```

---

# Configuration

Edit **`application.properties`**

```
# Database configuration
spring.datasource.url=jdbc:mysql://localhost:3306/your_database_name
spring.datasource.username=your_mysql_username
spring.datasource.password=your_mysql_password
spring.datasource.name=contacts


# Daily email limit
app.daily-limit=100

# Delay between emails (milliseconds)
app.delay-ms=10000


# Mail configuration
mail.username=your_email@gmail.com
mail.app-password=your_email_app_password
mail.subject=Job Application
mail.attachment=/path/to/resume.pdf


# Cron schedule (runs every day at 9 AM)
app.mail.cron=0 0 9 * * ?
app.mail.timezone=Asia/Kolkata
```

---

# Gmail Setup (Important)

You must use a **Gmail App Password**.

Steps:

1. Enable **2-Step Verification**
2. Open **Google Account → Security**
3. Generate **App Password**
4. Use that password in:

```
mail.app-password
```

---

# Running the Application

### 1. Build Project

```
mvn clean install
```

### 2. Run Spring Boot

```
mvn spring-boot:run
```

or run:

```
BulkEmailApplication.java
```

---

# Manual Email Trigger API

Send emails manually using REST API.

### Endpoint

```
POST /api/mail/send
```

### Example Request

```
POST http://localhost:8080/api/mail/send
```

### Response

```
Emails sent: 5
```

---

# Automatic Email Scheduling

Emails automatically run according to the cron schedule:

```
app.mail.cron=0 0 9 * * ?
```

Example:

```
Runs every day at 9:00 AM
```

Scheduler class:

```
MailScheduler.java
```

---

# Email Format Example

```
Hi John,

I hope you're doing well.

I am a recent graduate with hands-on experience in Java, Spring Boot, SQL, and REST APIs.
I am actively seeking a fresher opportunity.

Please find my resume attached.

Best Regards,
Ashish Upadhyay
```

---

# Error Handling

If an email fails:

* The email **is NOT marked as sent**
* The system logs the error
* Next scheduled run will retry

---

# Future Improvements

Possible enhancements:

* HTML email templates
* Multiple attachments
* Email tracking
* Retry queue system
* Admin dashboard
* Rate limiting for SMTP providers
* Support for multiple email providers

---

# Author

**Ashish Upadhyay**

Java Developer
Skills: Java, Spring Boot, REST APIs, SQL

---

# License

This project is open-source and free to use for learning purposes.
