\# Tours \& Travels Management System



A full-stack Tours and Travels Management System built to simplify travel planning, tour management, and online bookings. The application provides an intuitive interface for customers to explore and book travel plans, while administrators can manage tours, destinations, accommodations, transportation, and customer bookings.



The project follows a client-server architecture, integrating a React.js frontend with a Spring Boot REST API backend and PostgreSQL database.



\\<p align="center">   \\<a href="\[https://docs.google.com/document/d/144co9yDRkcmQIlzcOYuUG-\\\_2vi0Y3yRyDH8-a75mLT0/edit?tab=t.0](https://docs.google.com/document/d/144co9yDRkcmQIlzcOYuUG-\_2vi0Y3yRyDH8-a75mLT0/edit?tab=t.0)">View Project Documentation\\</a> \\</p>







\---



\## Table of Contents



\- \[Project Overview](#project-overview)

\- \[Project UI](#project-ui)

\- \[Features](#features)

&#x20; - \[Administrator Module](#1-administrator-module)

&#x20; - \[Customer Module](#2-customer-module)

&#x20; - \[Functional Features](#functional-features)

\- \[Application Architecture](#application-architecture)

\- \[Technologies Used](#technologies-used)

\- \[Project Structure](#project-structure)

\- \[Installation and Setup](#installation-and-setup)

&#x20; - \[Prerequisites](#prerequisites)

&#x20; - \[Clone Repository](#1-clone-the-repository)

&#x20; - \[Backend Setup](#2-backend-setup)

&#x20; - \[Frontend Setup](#3-frontend-setup)

\- \[Swagger API Documentation](#swagger-api-documentation)

\- \[Postman API Collection](#postman-api-collection)

\- \[Project Documentation](#project-documentation)

\- \[License](#license)



\---



\## Project Overview



The Tours and Travels Management System is designed to provide a centralized platform for managing travel packages and customer bookings.



It offers two main modules:



\- \*\*Administrator:\*\* Manages destinations, lodging, transportation, tours, ticket availability, and customer bookings.

\- \*\*Customer:\*\* Registers, logs in, explores available tours, views tour details, makes bookings, and completes online payments.



The frontend communicates with the backend through RESTful APIs. The backend handles business logic, authentication, authorization, database operations, and third-party integrations.



\## Project UI



\### Application Screenshots















\---



\## Features



\### 1. Administrator Module



\- \*\*Dashboard Management:\*\* Monitor bookings, sales, and tour availability.

\- \*\*Location Management:\*\* Add, update, and delete travel destinations.

\- \*\*Lodging Management:\*\* Manage accommodation details, including name, type, address, and ratings.

\- \*\*Transport Management:\*\* Manage transportation options associated with tours.

\- \*\*Tour Management:\*\* Create and update tours by associating destinations, lodging, and transportation.

\- \*\*Ticket Management:\*\* Manage ticket availability and related tour information.

\- \*\*Booking Management:\*\* View and manage customer bookings and booking details.



\### 2. Customer Module



\- \*\*Registration and Login:\*\* Create an account or securely log in.

\- \*\*Google Authentication:\*\* Sign in using Google OAuth2.

\- \*\*Tour Exploration:\*\* Browse available tours and view detailed information.

\- \*\*Tour Details:\*\* Explore destinations, lodging, transportation, and other tour information.

\- \*\*Tour Booking:\*\* Check availability and book tours.

\- \*\*My Bookings:\*\* View personal booking details and booking history.

\- \*\*Online Payments:\*\* Complete payments through Razorpay.

\- \*\*WhatsApp Integration:\*\* Contact through WhatsApp for communication.



\### Functional Features



\#### 1. Security and Authentication



\- Spring Security for authentication and authorization.

\- JWT-based authentication for securing API requests.

\- Google OAuth2 login integration.

\- Role-based access control for administrators and customers.

\- Password encryption and protected resources.

\- Protected frontend routes.



\#### 2. User Experience



\- Responsive user interface.

\- Dynamic navigation and protected routes.

\- Search and filtering functionality.

\- Dedicated administrator and customer dashboards.

\- User-friendly booking and tour management workflows.



\#### 3. Data Management



\- PostgreSQL database integration.

\- Spring Data JPA for database operations.

\- Entity relationships between tours, bookings, locations, lodging, and transportation.

\- Input validation and custom exception handling.

\- Automated image deletion and image management.



\#### 4. Payment Integration



\- Razorpay integration for online payments.

\- Backend payment processing and transaction handling.



\#### 5. Image Management



\- Cloudinary integration for image uploads and storage.

\- Image management for tours and related entities.



\#### 6. API Documentation and Logging



\- Swagger UI for interactive API documentation.

\- Structured logging using SLF4J and Logback.

\- Custom exceptions and centralized exception handling.



\#### 7. Additional Integrations



\- Google OAuth2 authentication.

\- WhatsApp integration for customer communication.



\---



\## Application Architecture



The application uses a client-server architecture with three main layers.



```text

&#x20;            CUSTOMER / ADMIN

&#x20;                   |

&#x20;                   v

&#x20;         REACT.JS FRONTEND

&#x20;         -----------------

&#x20;         React Components

&#x20;         Redux State Management

&#x20;         React Router

&#x20;         Axios API Requests

&#x20;                   |

&#x20;                   | HTTP / REST APIs

&#x20;                   v

&#x20;         SPRING BOOT BACKEND

&#x20;         -------------------

&#x20;         REST Controllers

&#x20;         Service Layer

&#x20;         Spring Security

&#x20;         JWT Authentication

&#x20;         OAuth2 Integration

&#x20;         Spring Data JPA

&#x20;                   |

&#x20;                   v

&#x20;            POSTGRESQL

&#x20;             DATABASE



&#x20;         External Integrations

&#x20;         ---------------------

&#x20;         Razorpay

&#x20;         Cloudinary

&#x20;         Google OAuth2

&#x20;         WhatsApp

```



\### Application Workflow



1\. Customers and administrators interact with the React frontend.

2\. The frontend communicates with Spring Boot through REST APIs using Axios.

3\. Spring Security and JWT handle authentication and authorization.

4\. Controllers receive requests and delegate business logic to service classes.

5\. Spring Data JPA performs database operations with PostgreSQL.

6\. External services handle payment processing, image storage, and authentication.



\---



\## Technologies Used



\### Backend







\\





\- Java 21

\- Spring Boot 3

\- Spring Framework 6

\- Spring Security

\- Spring Data JPA

\- JWT Authentication

\- OAuth2 Client

\- Hibernate Validator

\- Lombok

\- SLF4J and Logback

\- Springdoc OpenAPI / Swagger



\### Frontend









\\





\- React.js

\- JavaScript

\- Vite

\- Redux Toolkit

\- React Router

\- Axios

\- Tailwind CSS



\### Database







\- PostgreSQL



\### External Services





\\





\- Cloudinary – Image upload and storage.

\- Razorpay – Online payment processing.

\- Google OAuth2 – Social authentication.

\- WhatsApp API – Customer communication.



\### Development and Testing Tools









\\





\---



\## Project Structure



The repository contains both the backend and frontend applications.



```text

Tours-and-Travels-Management-System/

│

├── backend/

│   └── tours\_telusko/

│       ├── src/

│       │   ├── main/

│       │   │   ├── java/com/tours/

│       │   │   │   ├── Config/

│       │   │   │   ├── Controller/

│       │   │   │   ├── Entities/

│       │   │   │   ├── Exception/

│       │   │   │   ├── Logging/

│       │   │   │   ├── Repo/

│       │   │   │   └── Service/

│       │   │   │

│       │   │   └── resources/

│       │   │       ├── application.properties

│       │   │       ├── application-test.properties

│       │   │       ├── data.sql

│       │   │       └── schema.sql

│       │   │

│       │   └── test/

│       │

│       ├── pom.xml

│       └── README.md

│

├── frontend/

│   └── tours\_frontend/

│       ├── public/

│       ├── src/

│       │   ├── assets/

│       │   ├── Redux/

│       │   ├── Routing/

│       │   └── components/

│       │

│       ├── package.json

│       ├── package-lock.json

│       ├── vite.config.js

│       └── README.md

│

├── .gitignore

└── README.md

```



\### Backend Folder Organization



\- \*\*Config:\*\* Security configuration, JWT filters, OAuth2 handlers, and application configuration.

\- \*\*Controller:\*\* REST API endpoints.

\- \*\*Entities:\*\* JPA entity classes.

\- \*\*Exception:\*\* Custom exceptions and global exception handling.

\- \*\*Logging:\*\* Application logging.

\- \*\*Repo:\*\* Spring Data JPA repositories.

\- \*\*Service:\*\* Business logic and external service integrations.



\### Frontend Folder Organization



\- \*\*assets:\*\* Application images and other static assets.

\- \*\*Redux:\*\* API configuration, slices, and store.

\- \*\*Routing:\*\* Application routes and protected routes.

\- \*\*components:\*\* Authentication, administrator pages, customer pages, and reusable UI components.



\---



\## Installation and Setup



Follow the instructions below to run the complete application locally.



\### Prerequisites



Install the following:



\- Java JDK 21

\- Maven

\- Node.js and npm

\- PostgreSQL

\- Git

\- IntelliJ IDEA or another Java IDE

\- Visual Studio Code or another frontend editor



\### 1. Clone the Repository



```bash

git clone https://github.com/Sanjanaachar24/Tours-and-Travels-Management-System.git

```



Navigate to the project directory:



```bash

cd Tours-and-Travels-Management-System

```



\### 2. Backend Setup



Navigate to the backend directory:



```bash

cd backend/tours\_telusko

```



\#### Configure PostgreSQL



Create a PostgreSQL database and configure the database connection in:



`src/main/resources/application.properties`



Example configuration:



```properties

spring.datasource.url=jdbc:postgresql://localhost:5432/TeluskoTours

spring.datasource.username=your\_username

spring.datasource.password=your\_password

spring.datasource.driver-class-name=org.postgresql.Driver

spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect

```



\#### Configure Google OAuth2



1\. Open the \[Google Cloud Console](https://console.cloud.google.com/).

2\. Create a Google Cloud project.

3\. Configure the OAuth consent screen.

4\. Create OAuth 2.0 client credentials.

5\. Configure the authorized redirect URI according to your backend port.



Example:



```properties

spring.security.oauth2.client.registration.google.client-name=google

spring.security.oauth2.client.registration.google.client-id=your\_client\_id

spring.security.oauth2.client.registration.google.client-secret=your\_client\_secret

spring.security.oauth2.client.registration.google.scope=openid,email,profile

spring.security.oauth2.client.registration.google.redirect-uri={baseUrl}/login/oauth2/code/{registrationId}

```



\#### Configure Cloudinary



Create an account at \[Cloudinary](https://cloudinary.com/) and obtain your credentials from the dashboard.



Configure the required Cloudinary properties:



```properties

cloudinary.cloud-name=your\_cloud\_name

cloudinary.api-key=your\_api\_key

cloudinary.api-secret=your\_api\_secret

```



\#### Configure Razorpay



Create an account at \[Razorpay](https://razorpay.com/) and generate API credentials.



Configure the required keys:



```properties

Razorpay.secret.key=your\_secret\_key

Razorpay.publishable.key=your\_publishable\_key

```



Use the exact property names expected by the application.



\#### Configure JWT



Provide a secure JWT signing secret using the configuration expected by the backend.



\*\*Important:\*\* Replace all placeholder values with your own credentials. Never commit real database passwords, OAuth secrets, Razorpay keys, Cloudinary secrets, or JWT secrets to GitHub. Use environment variables or a private local configuration.



\#### Run the Backend



From the `backend/tours\_telusko` directory, run:



```bash

mvn spring-boot:run

```



Alternatively, open the backend folder in IntelliJ IDEA, allow Maven dependencies to load, and run the Spring Boot main application class.



The backend will start on the port configured in `application.properties`.



\### 3. Frontend Setup



Open another terminal and navigate to the frontend directory from the project root:



```bash

cd frontend/tours\_frontend

```



\#### Configure Environment Variables



Create a `.env` file in the frontend root directory.



Configure the backend API URL:



```env

VITE\_BASE\_URL=http://localhost:8484

```



Replace the URL with your actual backend address and port if different.



\#### Install Dependencies



```bash

npm install

```



\#### Run the Frontend



```bash

npm run dev

```



Vite will display the local development URL in the terminal, usually:



```text

http://localhost:5173

```



Open that URL in your browser to access the application.



\---



\## Swagger API Documentation



The backend provides interactive API documentation through Swagger UI.



After starting the backend, open:



```text

http://localhost:8484/swagger-ui/index.html

```



If your backend runs on another port, replace `8484` with the configured port.



Swagger allows you to explore available REST endpoints and test API requests.



\## Postman API Collection



The APIs can also be explored and tested using the Postman collection:



\[Open Postman API Documentation](https://teluskotoursproject.postman.co/workspace/27b211b1-7de4-4207-ab26-f61659e3da96/documentation/33063124-66e92c37-6eb2-4bdd-80cd-927289b0d746)



\---



\## Project Documentation



For additional information about the application, implementation, and project details:



\[View Complete Project Documentation](https://docs.google.com/document/d/144co9yDRkcmQIlzcOYuUG-\_2vi0Y3yRyDH8-a75mLT0/edit?tab=t.0)



\## License



This project is licensed under the MIT License. See the \[LICENSE](LICENSE) file for details.



\---



\\<p align="center">

\&#x20; Developed as a Full Stack Development Project

\\</p>



