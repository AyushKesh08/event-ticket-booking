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

Create the frontend `.env` file before starting the frontend.

## API Endpoints

Base URL:

```text
http://localhost:8981
```

### Authentication

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/register` | Register a user |
| POST | `/api/auth/login` | Login a user |

### Events

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/events` | Get events |
| GET | `/api/events/{id}` | Get event details |
| POST | `/api/events` | Create an event (Admin) |
| PUT | `/api/events/{id}` | Update an event (Admin) |
| DELETE | `/api/events/{id}` | Delete an event (Admin) |
| GET | `/api/events/search` | Search and filter events |
| POST | `/api/events/{id}/add-seats` | Add event seats (Admin) |

### Bookings

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/events/{id}/book` | Book event tickets |
| GET | `/api/bookings/me` | Get logged-in user's bookings |
| POST | `/api/bookings/{bookingId}/cancel` | Cancel an eligible booking |

Protected endpoints require a valid JWT access token.

### Example Booking Request

```json
{
  "tickets": 2
}
```

### Example Event Request

```json
{
  "eventCode": "ENC016",
  "name": "Example Event",
  "venue": "Example Venue",
  "category": "CONCERT",
  "dateTime": "2027-01-15T18:00:00",
  "ticketPrice": 999.00,
  "availableSeats": 100
}
```

Use valid future dates and the supported event categories:

- `CONCERT`
- `CONFERENCE`
- `SPORTS`
- `THEATRE`
- `OTHER`

## Testing

Backend tests can be executed using:

```powershell
.\mvnw.cmd test
```

Frontend production build can be verified using:

```bash
npm run build
```

The project includes automated backend tests covering application functionality.

**Latest recorded test run:** 91 tests executed, 91 passed, 0 failures, 0 errors, and 0 skipped. The test suite completed successfully with a 100% pass rate. The earlier `EventBookingApplicationTests.contextLoads` error, related to environment variable configuration (`JWT_SECRET`) and database connectivity, was addressed by configuring the required environment variables in the Maven Build Configuration. The successful test result was reported after this configuration.

## Screenshots

Add screenshots of the following application screens:

1. Home / Event Discovery
2. Event Details
3. User Registration and Login
4. My Bookings
5. Admin Dashboard
6. Event Creation / Management

Suggested location:

```text
screenshots/
```

## My AI Usage

AI tools were used as development assistance during the project.

### Tools Used
- ChatGPT

### How AI Was Used
- Understanding implementation approaches and resolving development issues.
- Assistance with debugging and interpreting errors.
- Reviewing API design and application functionality.
- Assistance with frontend and backend development.
- Guidance on testing, configuration, and documentation.

### Reflection
AI assistance helped accelerate development and understand unfamiliar implementation details. Generated suggestions were reviewed, adapted, and tested during development. The final implementation and project decisions were handled as part of the development process.

Actual AI conversation histories used during the assignment are maintained separately in the `prompts/` directory, as required by the assignment instructions.

## Future Improvements

- Online payment gateway integration.
- Email booking confirmations.
- QR-code-based ticket validation.
- Event reviews and ratings.
- Advanced analytics for administrators.


## Application Screenshots

### Home Page
![Home Page](screenshots/home.png)

### Event Details
![Event Details](screenshots/event-details.png)

### Login / Register
![Login / Register](screenshots/login.png)

### My Bookings
![My Bookings](screenshots/my-bookings.png)

### Admin Dashboard
![Admin Dashboard](screenshots/admin-dashboard.png)

## Author

**Ayush Kesharwani**

GitHub: [AyushKesh08](https://github.com/AyushKesh08)

Project: [Encore — Event Ticket Booking](https://github.com/AyushKesh08/event-ticket-booking)

---

