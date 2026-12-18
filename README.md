# Theater booking

A simple web application resembling a theater seat booking system, built with Spring Boot, Kotlin, Thymeleaf and Spring Data JPA with a filebased H2-database.

## Tools

- Java 21
- Kotlin 2.2.0
- Spring Boot 4.2.0
- Build with Maven
- Database H2 file-based (`jdbc:h2:file:./theater`)

## How to build application

1. Clone and move into the repo 

`git clone [repo](https://github.com/rutmoaj/Theater.git)`

`cd [repo](https://github.com/rutmoaj/Theater.git)`

2. Build and start application

For linux:

`chmod +x run.sh`

`./run.sh`

For windows:

`run.bat`

## Test application
| Site        | HTTP | URL |
|-------------|---|---|
| Create data | `GET` | `http://localhost:8080/bootstrap` |
| Start page  | `GET` | `http://localhost:8080/` |

