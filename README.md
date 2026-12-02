## Fundoo Notes Backend

#### Description

Fundoo Notes is a Spring Boot-based, token-authenticated note management application that allows users to register, log in, and securely manage their personal notes. 

It provides features such as creating, updating, deleting, pinning, archiving, trash management, labels, search, reminders, and notifications. 

The project also incorporates backend concepts like Spring Data JPA, REST APIs, exception handling, caching, asynchronous processing, and messaging to build a scalable backend system.

#### Use Case 1: Create Spring Boot Project and Set Up Package Structure
Initialize the Fundoo Notes backend using Spring Boot, configure the required dependencies, and establish the base package structure for organized development.

#### Use Case 2: Configure Database and JPA Settings
Configure the MySQL database connection and JPA properties in application.properties to enable database connectivity and ORM functionality.

#### Use Case 3: Create User Entity and Repository
Create the User entity to map user details to the MySQL database and implement the UserRepository interface to perform database operations using Spring Data JPA.
#### Use Case 4: Create Request and Response DTOs for Registration and Login
Create registration and login request DTOs with validation and response DTOs that safely return user details or authentication information.
#### Use Case 5: Implement UserService and UserController
Implement user registration and login flows using the service layer and expose REST endpoints for registration and login.
#### Use Case 6: Add Password Encoding and JWT Token Generation Utility
Implement BCrypt password encoding, password verification, and signed JWT token generation for successful user login.
#### Use Case 7: Add Global Exception Classes and Handler
Add custom user exceptions and centralized REST exception handling with consistent HTTP error responses.
#### Use Case 8: Create Note Entity and NoteRepository
Create the Note entity and repository for note persistence and user-note relationships.
#### Use Case 9: Implement NoteService and NoteController for Create and Read Operations
Implement authenticated note creation and retrieval APIs using JWT user identity and note repository operations.
#### Use Case 10: Add PATCH Endpoints for Pin, Archive, and Trash State Changes
Add toggle endpoints for note pin, archive, and trash states with authenticated ownership validation.
#### Use Case 11: Add Logging Statements at Important Service Points
Add structured SLF4J INFO, DEBUG, and WARN logging to important user and note service operations without exposing sensitive data.
#### Use Case 13: Implement JMS-Based Asynchronous Messaging
Integrate ActiveMQ JMS messaging for asynchronous registration notifications after successful user registration.
#### Use Case 14: Implement RabbitMQ-Based Asynchronous Messaging
Integrate RabbitMQ note-created events with a direct exchange, durable queue, routing key, JSON serialization, producer, and consumer.
#### Use Case 15: Redis Integration
Integrate Redis key-value storage with a configurable RedisTemplate and dedicated set, get, and delete test endpoints.
#### Use Case 16: Spring Caching with Redis
Configure Redis-backed Spring caching with JSON note serialization and ownership-safe cache keys.
#### Use Case 18: Spring Batch Integration
Integrate a JDBC-backed Spring Batch note-processing job with MySQL metadata tables and controlled execution/status endpoints.

