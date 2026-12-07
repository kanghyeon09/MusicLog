# MusicLog Backend

Spring Boot backend for MusicLog.

## Project setup

- Java 25 and Spring Boot 4.2.0
- Gradle Groovy, executable JAR
- Package: `com.example.musiclog`
- Dependencies: Lombok, Spring Data JPA, MySQL Driver, Spring Web MVC, Spring Boot DevTools

## Run locally

Create a MySQL database named `musiclog`. Set the connection variables if they differ from the defaults:

```sh
export DB_URL='jdbc:mysql://localhost:3306/musiclog?sslMode=DISABLED&serverTimezone=Asia/Seoul&characterEncoding=UTF-8'
export DB_USERNAME='root'
export DB_PASSWORD='your-local-password'
```

Start the application:

```sh
./gradlew bootRun
```

The server listens on port `8080` by default; override it with `PORT`. For a production database, set `JPA_DDL_AUTO` to `validate` and manage schema changes with database migrations.
