# Electricity Bill Calculator

This is a Spring Boot web application for electricity bill calculation, visualization, suggestions, and PDF report generation.

Features
- User registration and login (Spring Security)
- Input meter readings and calculate bills
- Domestic (monthly) and Industrial (option for yearly) billing
- Consumption visualization using JFreeChart
- Energy-saving suggestions
- PDF bill generation using iText
- Email notifications (Spring Mail) and SMS placeholder (Twilio optional)

Prerequisites
- Java 17
- Maven 3.6+
- (Optional) Docker & Docker Compose

Quick start (local, Maven)
1. Configure environment variables (see `.env.example`) or set `MAIL_USERNAME` and `MAIL_PASSWORD` in your environment. You can run the app with default H2 in-memory DB for testing.

In PowerShell:

```powershell
# Build
mvn clean package -DskipTests

# Run
java -jar target/bill-calculator-1.0.0.jar
```

Default application URL: `http://localhost:8080`

Docker (build & run)

```powershell
# Build and start with docker-compose
docker compose up --build -d
```

Environment variables / `.env` (see `.env.example`)
- `MAIL_USERNAME` - email address for sending mail (Gmail or SMTP user)
- `MAIL_PASSWORD` - SMTP password or app password
- `TWILIO_ACCOUNT_SID` - Twilio account SID (optional for SMS)
- `TWILIO_AUTH_TOKEN` - Twilio auth token (optional)
- `TWILIO_PHONE_NUMBER` - Twilio sender number (optional)

Notes & limitations
- This project uses H2 in-memory DB by default (`application.properties`). All data is lost on restart. Configure MySQL in `application.properties` for persistence.
- The industrial yearly billing option assumes meter readings are provided for the full interval; for a precise yearly bill you should provide readings spaced one year apart or extend the service to aggregate 12 monthly readings.
- SMS sending is only scaffolded; to enable it configure Twilio credentials and implement the Twilio call (credentials stored via environment variables).

Next steps I can help with
- Run `mvn package` here and check for build errors
- Wire a persistent DB (MySQL) and run migrations
- Implement a background job for sending reminders
- Improve UI/UX or add client-side validation

If you want I can now build the project, or add Docker build logs and example `.env` values.
