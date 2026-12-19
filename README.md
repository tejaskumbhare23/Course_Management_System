Course Enrollment Backend

A REST API for creating and browsing courses, enrolling students, and viewing a student’s enrollments. Built with Java, Spring Boot, Maven, Spring Data JPA, and MySQL.

Features

Create courses and retrieve course details.

List courses with pagination and optional title search.

Enroll a student in a course.

Prevent a student from enrolling in the same course more than once.

Validate request data and return consistent error responses.

Explore the API through Swagger UI.

Technologies

Java

Spring Boot

Maven

Spring Data JPA

MySQL

Swagger

Validation and Error Responses

The API validates incoming requests. For example, a course title cannot be blank, a course price cannot be negative, and enrollment IDs must be valid.

Errors use appropriate HTTP status codes:

400 Bad Request — invalid request data or parameters.

404 Not Found — the requested course does not exist.

409 Conflict — the student is already enrolled in that course.

Project Layers

Controller — receives HTTP requests and returns responses.

Service — applies application rules.

Repository — accesses the database through Spring Data JPA.

Entity — represents database records.

DTO — defines API request and response data.

Exception handling — returns meaningful error responses.
