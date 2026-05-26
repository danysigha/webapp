# Reactive Web Service - Spring Boot REST API

A production-ready RESTful API built with Spring Boot WebFlux, featuring JWT authentication, user management, and health monitoring. This service uses reactive programming patterns with blocking JPA/PostgreSQL integration.

## Features

- 🔐 **JWT Authentication** - Secure token-based authentication
- 👤 **User Management** - Complete CRUD operations for user accounts
- 🏥 **Health Monitoring** - Database health check endpoint for load balancers
- 🔒 **Security** - BCrypt password hashing, input validation, SQL injection protection
- 📊 **Data Integrity** - Transaction management, JPA auditing, database constraints
- 🐳 **Containerized** - Full Docker support with Docker Compose
- ✅ **Production Ready** - Comprehensive error handling, timeouts, validation

## Tech Stack

- **Framework**: Spring Boot 4.0.2 (WebFlux)
- **Language**: Java 21
- **Database**: PostgreSQL 17
- **Authentication**: HTTP Basic Auth
- **Build Tool**: Gradle
- **Containerization**: Docker & Docker Compose

## Architecture

![Reactive Web Service Architecture](docs/webapp-architecture.jpeg)

## Prerequisites

- Docker Desktop (or Docker Engine + Docker Compose)
- Docker Compose v2.x or higher
- Port 8080 and 5432 available on your machine

## Quick Start

For detailed deployment instructions, API documentation, usage examples, testing, and troubleshooting, see the [Deployment Guide](DEPLOYMENT_GUIDE.md).

## Related Repositories

- [**tf-infra**](https://github.com/dany-sigha-csye6225/tf-infra) - Terraform infrastructure as code for AWS deployment
- [**serverless**](https://github.com/dany-sigha-csye6225/serverless) - Serverless functions and utilities
