Student Management API:-

Project Description:-
Student Management API is a Spring Boot REST API project used to manage student information and user authentication.

Technologies Used:-
- Java
- Spring Boot
- Spring Security
- JWT Authentication
- SQL Server
- Maven
- Postman
- IntelliJ IDEA

Features:-
1. User Registration
2. User Login
3. JWT Authentication
4. Role-Based Access Control (ADMIN and STUDENT)
5. Add Student
6. View Student Details
7. Update Student
8. Delete Student
9. Activity Logs

API Endpoints:-
Method| Endpoint| Description
POST| /auth/register| Register User
POST| /auth/login| User Login
POST| /students| Add Student
GET| /students| View Students
PUT| /students/{id}| Update Student
DELETE| /students/{id}| Delete Student
GET| /activity-logs| View Activity Logs

Security:-
- Passwords are encrypted using BCrypt.
- JWT is used for authentication.
- ADMIN has permission to add, update and delete students.
- STUDENT cannot add, update or delete students.
- Activity Logs are accessible only to ADMIN.

Database:-
SQL Server is used to store user and student information.

Server Port:-
8082

Testing:-
All REST API endpoints are tested using Postman.
Postman collection is included with this project.

Conclusion:-
This project provides a secure and simple way to manage student information using Spring Boot REST APIs.