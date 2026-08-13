# URL Shortener (Spring Boot + H2)

## Overview
A lightweight URL shortener prototype built with Spring Boot and H2.  
Features:
- Shorten URLs
- Resolve short codes
- Track click counts
- Expiry handling (1 day default)
- Rate limiting (5 requests/minute per client)
- Error handling with clear messages

## Tech Stack
- Spring Boot 3.x
- Spring Data JPA
- H2 Database (in-memory)
- SLF4J Logging

## Endpoints
- `POST /api/url/shorten?url=<originalUrl>` → returns short code
- `GET /api/url/{shortCode}` → returns original URL
- `GET /api/url/analytics/{shortCode}` → returns click count

## Run
```bash
mvn spring-boot:run
