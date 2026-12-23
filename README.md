# Smart Appointment Booking and Scheduling System

## Project Overview

The Smart Appointment Booking and Scheduling System is a Java Full Stack web application that allows customers to book appointments with service providers. It provides separate functionalities for customers, service providers, and administrators.

## Technologies Used

**Frontend**
- React.js
- JavaScript
- HTML
- CSS
- Vite

**Backend**
- Java 17
- Spring Boot
- Spring Data JPA
- Spring Security
- JWT Authentication
- Maven

**Database**
- MySQL

## Main Features

### Customer
- Register and log in securely.
- Browse available services.
- View available appointment slots.
- Book appointments.
- View and cancel appointments.

### Service Provider
- Manage services.
- Create and manage availability.
- View customer appointments.
- Complete appointments.
- View dashboard information.

### Administrator
- View dashboard statistics.
- Manage users and account status.
- View service providers.
- Manage and view services.
- View and filter appointments.

## Project Structure

```text
smart-appointment-booking-system/
│
├── frontend/
│   ├── src/
│   ├── public/
│   ├── package.json
│   └── README.md
│
├── backend/
│   ├── src/
│   ├── pom.xml
│   └── mvnw
│
└── README.md
```

## Running the Project Locally

### Backend

1. Configure your MySQL database.
2. Configure database credentials and JWT secret in your local application configuration.
3. Open the backend folder.
4. Run:

```bash
./mvnw spring-boot:run
```

Backend URL: `http://localhost:8080`

### Frontend

1. Open the frontend folder.
2. Install dependencies:

```bash
npm install
```

3. Start the development server:

```bash
npm run dev
```

Frontend URL: `http://localhost:5173`

## Security

- Role-based access control.
- JWT-based authentication.
- Password hashing using BCrypt.
- Backend authorization and ownership validation.

## Future Enhancements

- Email notifications.
- Online payment integration.
- Appointment reminders.
- Advanced reporting.

## Author

**Srivalli Rachuri**

B.Tech – Computer Science and Engineering

Pragati Engineering College
