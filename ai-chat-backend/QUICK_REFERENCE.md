# AI Chat Backend - Quick Reference Guide

## Quick Start (5 Minutes)

### 1. Clone and Navigate
```bash
cd ai-chat-backend
```

### 2. Configure Database
```sql
CREATE DATABASE ai_chat_db;
```

### 3. Update Settings
Edit `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/ai_chat_db
spring.datasource.username=root
spring.datasource.password=root
jwt.secret=your-32-char-minimum-secret-key
```

### 4. Build & Run
```bash
mvn clean install
mvn spring-boot:run
```

### 5. Access API
- Swagger UI: `http://localhost:8080/api/swagger-ui.html`
- API Base: `http://localhost:8080/api`

---

## Common Tasks

### Register a User
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "user@example.com",
    "username": "testuser",
    "password": "Password123!",
    "firstName": "John",
    "lastName": "Doe"
  }'
```

### Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "user@example.com",
    "password": "Password123!"
  }'
```

### Create Chat Session
```bash
curl -X POST http://localhost:8080/api/chat/sessions \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Python Help",
    "description": "Questions about Python"
  }'
```

### Send Message
```bash
curl -X POST http://localhost:8080/api/chat/sessions/1/messages \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"content": "How do I learn Python?"}'
```

---

## API Endpoints Cheat Sheet

### Authentication
| Method | Endpoint | Auth Required |
|--------|----------|---------------|
| POST | `/auth/register` | No |
| POST | `/auth/login` | No |

### Users
| Method | Endpoint | Auth Required | Role Required |
|--------|----------|---------------|---------------|
| GET | `/users/profile` | Yes | USER |
| GET | `/users/{id}` | Yes | USER |
| PUT | `/users/profile` | Yes | USER |
| GET | `/users/all` | Yes | ADMIN |
| GET | `/users` | Yes | ADMIN |
| DELETE | `/users/{id}` | Yes | ADMIN |

### Chat
| Method | Endpoint | Auth Required |
|--------|----------|---------------|
| POST | `/chat/sessions` | Yes |
| GET | `/chat/sessions` | Yes |
| GET | `/chat/sessions/{id}` | Yes |
| DELETE | `/chat/sessions/{id}` | Yes |
| DELETE | `/chat/sessions` | Yes |
| POST | `/chat/sessions/{id}/messages` | Yes |
| GET | `/chat/sessions/{id}/history` | Yes |

---

## Configuration Profiles

### Development
```bash
mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=dev"
```

### Production
```bash
mvn clean package
java -Dspring.profiles.active=prod -jar target/ai-chat-backend-1.0.0.jar
```

### Testing
```bash
mvn test
```

---

## Docker Commands

### Build
```bash
docker build -t ai-chat-backend .
```

### Run
```bash
docker run -p 8080:8080 \
  -e SPRING_DATASOURCE_URL=jdbc:mysql://host.docker.internal:3306/ai_chat_db \
  -e SPRING_DATASOURCE_USERNAME=root \
  -e SPRING_DATASOURCE_PASSWORD=root \
  ai-chat-backend
```

### Docker Compose
```bash
docker-compose up -d
docker-compose logs -f api
docker-compose down
```

---

## File Locations

| Component | Location |
|-----------|----------|
| Main App | `src/main/java/com/aichat/backend/` |
| Controllers | `src/main/java/com/aichat/backend/controller/` |
| Services | `src/main/java/com/aichat/backend/service/` |
| Entities | `src/main/java/com/aichat/backend/entity/` |
| DTOs | `src/main/java/com/aichat/backend/dto/` |
| Tests | `src/test/java/com/aichat/backend/` |
| Config | `src/main/resources/application*.properties` |

---

## Troubleshooting

### Error: "Can't connect to MySQL"
- Ensure MySQL is running
- Check port 3306 is accessible
- Verify credentials in application.properties

### Error: "Port 8080 already in use"
- Change port: `server.port=8081` in application.properties
- Or kill process: `lsof -ti:8080 | xargs kill -9`

### Error: "JWT token invalid"
- Check token hasn't expired (24 hours default)
- Verify `jwt.secret` is configured
- Ensure token format: `Authorization: Bearer <token>`

### Error: "Access Denied"
- Check user has correct role (ADMIN/USER)
- Verify JWT token is included in headers
- Check token is valid and not expired

---

## Development Best Practices

### Code Style
- Use Lombok annotations for getters/setters
- Add @Slf4j for logging
- Follow REST conventions
- Use DTOs for API responses

### Security
- Never commit secrets
- Use environment variables
- Change JWT secret in production
- Always validate input

### Testing
- Write unit tests for services
- Use Mockito for mocking
- Test error cases
- Run all tests before commit

### Logging
- Use appropriate log levels
- Avoid logging sensitive data
- Include context in messages
- Use structured logging

---

## Performance Tips

### Database
- Add indexes for frequently queried fields
- Use pagination for large result sets
- Avoid N+1 queries
- Consider caching with Redis

### API
- Use response compression
- Implement caching headers
- Limit response size
- Use pagination

### Code
- Use connection pooling
- Implement proper error handling
- Cache frequently used data
- Use lazy loading for relationships

---

## Security Checklist

- [ ] Change JWT secret (32+ characters)
- [ ] Change database password
- [ ] Enable HTTPS in production
- [ ] Configure CORS properly
- [ ] Use environment variables for secrets
- [ ] Enable audit logging
- [ ] Regular security updates
- [ ] Rate limiting configured
- [ ] Input validation everywhere
- [ ] No sensitive data in logs

---

## Useful Maven Commands

```bash
# Clean and build
mvn clean install

# Run tests
mvn test

# Run with logging
mvn spring-boot:run -X

# Skip tests
mvn clean package -DskipTests

# Generate javadoc
mvn javadoc:javadoc

# Check dependencies
mvn dependency:tree

# Update all plugins
mvn clean

# Run specific test class
mvn test -Dtest=UserServiceTest
```

---

## Useful MySQL Commands

```sql
-- Show databases
SHOW DATABASES;

-- Use database
USE ai_chat_db;

-- Show tables
SHOW TABLES;

-- Show table structure
DESCRIBE users;

-- Count records
SELECT COUNT(*) FROM users;

-- View all data
SELECT * FROM users;

-- Delete all data
TRUNCATE TABLE users;

-- Backup
mysqldump -u root -p ai_chat_db > backup.sql;

-- Restore
mysql -u root -p ai_chat_db < backup.sql;
```

---

## Documentation Links

- **Full README**: See [README.md](README.md)
- **API Documentation**: See [API_DOCUMENTATION.md](API_DOCUMENTATION.md)
- **Setup Guide**: See [SETUP.md](SETUP.md)
- **Project Summary**: See [PROJECT_SUMMARY.md](PROJECT_SUMMARY.md)
- **Swagger UI**: `http://localhost:8080/api/swagger-ui.html`

---

## Support Resources

### Local Testing
- Import `postman-collection.json` into Postman
- Use `http://localhost:8080/api` as base URL
- Include JWT token in Authorization header

### Logs
- Check console output for errors
- View log file at `logs/ai-chat.log`
- Adjust log levels in application.properties

### Database Schema
- See `database-schema.sql` for complete schema
- Tables auto-created if using `spring.jpa.hibernate.ddl-auto=update`

---

## Production Deployment

### Environment Variables
```bash
export SERVER_PORT=8080
export DB_URL=jdbc:mysql://db:3306/ai_chat_db
export DB_USERNAME=prod_user
export DB_PASSWORD=strong_password
export JWT_SECRET=very-long-secret-key-32-chars-min
export OPENAI_API_KEY=your_openai_key
export GOOGLE_AI_API_KEY=your_google_key
```

### Run
```bash
java -jar ai-chat-backend-1.0.0.jar
```

---

## Version Info

- **Java**: 17+
- **Spring Boot**: 3.2.4
- **MySQL**: 8.0+
- **Maven**: 3.6+

---

**Last Updated**: January 2024
**For More Help**: See full documentation files
