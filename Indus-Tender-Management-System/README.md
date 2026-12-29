\# Indus Tender Management API



\## Project Description

A secure Spring Boot REST API for managing tenders, vendors, sealed bids and bid rankings.



\## Technologies Used

\- Java 21

\- Spring Boot 3

\- Spring Security

\- JWT Authentication

\- MySQL 8

\- Redis 7

\- Docker and Docker Compose

\- Maven

\- Postman



\## Features

1\. User Registration and Login

2\. JWT Authentication

3\. Role-Based Access Control

4\. Vendor Management

5\. Tender Creation and Management

6\. Secure Bid Submission

7\. AES-GCM Bid Encryption

8\. Duplicate Bid Prevention

9\. Redis Rate Limiting

10\. L1/L2/L3 Bid Ranking

11\. Audit Logging

12\. Docker Containerization

13\. Database Persistence



\## API Endpoints

| Method | Endpoint | Description |

|---|---|---|

| POST | /auth/login | User Login |

| POST | /api/tenders | Create Tender |

| GET | /api/tenders | Get All Tenders |

| PUT | /api/tenders/{tenderId}/close | Close Tender |

| POST | /api/bids | Submit Bid |

| GET | /api/bids/ranking/{tenderId} | Get Bid Ranking |

| GET | /activity-logs | View Audit Logs |



\## Security

\- BCrypt password hashing

\- JWT authentication

\- Role-based authorization

\- AES-GCM bid encryption

\- Redis rate limiting

\- Audit logging



\## Docker Services

\- Spring Boot API: Port 8080

\- MySQL 8

\- Redis 7



\## Testing

Tested using Postman, including login, tender creation, bid submission, duplicate bid rejection, ranking, authorization and validation.



\## Conclusion

This project provides a secure and containerized tender management solution.
