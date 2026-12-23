# Smart Appointment Booking and Scheduling System

A full-stack web application that allows customers to book appointments with service providers based on available dates and time slots. Providers can manage their services and availability, while administrators can manage users, providers, services, and appointments.

## Project Overview

The Smart Appointment Booking and Scheduling System simplifies appointment management by providing separate functionalities for customers, service providers, and administrators.

The application prevents double booking of active time slots and provides role-based access to different operations.

## Technologies Used

### Frontend

- React.js
- JavaScript
- HTML5
- CSS3
- Axios
- React Router

### Backend

- Java 17
- Spring Boot
- Spring Security
- Spring Data JPA
- Hibernate
- REST APIs
- JWT Authentication
- Maven

### Database

- MySQL 8

### Development Tools

- Eclipse IDE
- Visual Studio Code
- MySQL Workbench
- Postman
- Git and GitHub

## Features

### Customer

- Register and log in securely.
- View available services.
- View service prices and durations.
- Check provider availability by date.
- Select available time slots.
- Book appointments.
- View personal appointments.
- Cancel booked appointments.

### Service Provider

- Register as a service provider.
- Log in securely.
- View provider dashboard.
- Add and manage services.
- Create and manage availability.
- View customer appointments.
- Filter appointments.
- Mark appointments as completed.

### Administrator

- Secure administrator login.
- View dashboard statistics.
- View and manage users.
- Activate and deactivate user accounts.
- View registered service providers.
- View available services.
- View all appointments.
- Filter appointments by status.

## Key Functionalities

- JWT-based authentication.
- Role-based authorization.
- Password hashing using BCrypt.
- RESTful API architecture.
- Input validation and error handling.
- Appointment cancellation and completion.
- Prevention of duplicate active bookings.
- MySQL database integration.
- Separate dashboards for customers, providers, and administrators.

## Application Architecture

The application follows a three-layer architecture:

1. **Frontend:** React handles the user interface and communicates with backend APIs using Axios.
2. **Backend:** Spring Boot handles business logic, authentication, authorization, and REST API requests.
3. **Database:** MySQL stores users, service providers, services, availability, and appointment details.

## Database Tables

The application uses the following main tables:

- `users`
- `service_providers`
- `service_categories`
- `services`
- `availability`
- `appointments`

## Appointment Workflow

1. A service provider registers and creates a provider profile.
2. The provider adds services.
3. The provider creates available date and time slots.
4. A customer logs in and selects a service.
5. The customer selects an available date and time slot.
6. The system validates the slot and creates the appointment.
7. The provider views the appointment and can mark it as completed.
8. The customer can cancel a booked appointment.

## Installation and Setup

### Prerequisites

Install the following:

- Java JDK 17
- Node.js and npm
- MySQL Server 8
- Maven
- Git

### 1. Clone the Repository

```bash
git clone https://github.com/YOUR_USERNAME/smart-appointment-system.git
```

### 2. Backend Setup

Navigate to the backend project directory.

Configure your MySQL database and application properties.

Create the database:

```sql
CREATE DATABASE smart_appointment_db;
```

Configure the database connection and JWT secret using your local environment configuration.

Start the Spring Boot application:

```bash
mvn spring-boot:run
```

Backend URL:

```text
http://localhost:8080
```

### 3. Frontend Setup

Navigate to the frontend directory:

```bash
cd smart-appointment-frontend
```

Install dependencies:

```bash
npm install
```

Start the React development server:

```bash
npm run dev
```

Frontend URL:

```text
http://localhost:5173
```

## User Roles

| Role     | Access                                          |
| -------- | ----------------------------------------------- |
| CUSTOMER | Browse services and book appointments           |
| PROVIDER | Manage services, availability, and appointments |
| ADMIN    | Manage users and monitor the application        |

## Future Enhancements

- Email notifications for appointment confirmations.
- Online payment integration.
- Advanced appointment analytics.
- Improved search and filtering.
- Automated appointment reminders.

## Author

**Srivalli Rachuri**

B.Tech – Computer Science and Engineering

Pragati Engineering College

GitHub: [https://github.com/srivallirachuri](https://github.com/srivallirachuri)

---

**Note:** This project was developed as an individual full-stack application for learning and demonstrating Java Full Stack development.
