# Encore — Event Ticket Booking System

A full-stack event ticket booking platform where users can discover upcoming events, book tickets, manage reservations, and cancel bookings. Administrators can manage events and available ticket inventory.

## Features

### User Features
- User registration and login.
- JWT-based authentication.
- Browse upcoming events.
- Search and filter events.
- Filter by event name, venue, category, date range, and price range.
- View event details and ticket availability.
- Book multiple tickets.
- View personal booking history.
- Cancel eligible bookings.
- Receive validation for unavailable or invalid bookings.

### Admin Features
- Role-based access control.
- Create new events.
- Update existing events.
- Delete events.
- Add seats to existing events.
- Manage event details and ticket availability.

### Booking and Validation
- Prevent booking more tickets than available.
- Validate ticket quantity.
- Prevent booking past events.
- Calculate total booking price.
- Maintain booking status and booking timestamp.
- Restore available seats after an eligible cancellation.
- Prevent duplicate cancellation.

## Technology Stack

| Layer | Technologies |
|---|---|
| Frontend | React, Vite, JavaScript |
| Styling | CSS3, Tailwind CSS |
| Backend | Java 17, Spring Boot |
| Security | Spring Security, JWT |
| Database | MySQL |
| ORM | Spring Data JPA, Hibernate |
| Build Tool | Maven |
| API Testing | Postman |
| IDE | Spring Tool Suite, VS Code |

## Project Structure

```text
EventTicketBooking/
│
├── src/
│   ├── main/
│   │   ├── java/com/event/ticket/booking/
│   │   │   ├── configs/
│   │   │   ├── controllers/
│   │   │   ├── dtos/
│   │   │   ├── entities/
│   │   │   ├── repos/
│   │   │   ├── security/
│   │   │   └── services/
│   │   └── resources/
│   │       └── application.properties
│   │
│   └── test/
│
├── frontend/
│   ├── public/
│   ├── src/
│   ├── package.json
│   └── package-lock.json
│
├── prompts/
├── README.md
└── pom.xml
```

## Prerequisites

Install the following before running the project:

- Java 17
- Maven
- Node.js and npm
- MySQL Server
- Git

## Environment Configuration

Sensitive credentials are supplied through environment variables and should not be committed to the repository.

### Backend Environment Variables

Configure these variables in your environment or IDE run configuration:

| Variable | Description |
|---|---|
| `DB_URL` | MySQL JDBC connection URL |
| `DB_USERNAME` | MySQL username |
| `DB_PASSWORD` | MySQL password |
| `JWT_SECRET` | Secure JWT signing secret |

Example database URL:

```text
jdbc:mysql://localhost:3306/event_ticket_booking
```

Create the database in MySQL if it does not already exist:

```sql
CREATE DATABASE event_ticket_booking;
```

Make sure the database name matches your configured `DB_URL`.

### Frontend Environment Variables

Create a `.env` file inside the `frontend/` directory:

```env
VITE_API_BASE_URL=http://localhost:8981
VITE_ADMIN_EMAILS=your-admin-email@example.com
```

Replace the example admin email with the appropriate configured admin email.

Do not commit `.env` files or actual credentials.

## Running the Backend

1. Open the backend project in Spring Tool Suite or your preferred Java IDE.
2. Configure the required environment variables.
3. Ensure MySQL is running.
4. Run the main Spring Boot application.

The backend runs on:

```text
http://localhost:8981
```

Alternatively, from the project root:

```bash
./mvnw spring-boot:run
```

On Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

Ensure the required environment variables are available to the process running Maven.

## Running the Frontend

Open a terminal inside the `frontend/` directory.

Install dependencies:

```bash
npm install
```

Start the development server:

```bash
npm run dev
```

Open:

```text
http://localhost:5173
```

Create the