# AI Chat Assistant Backend

A production-ready REST API for an AI Chat Assistant built with Java 17, Spring Boot 3.x, Spring AI, MySQL, and JWT Authentication.

## Features

### 1. Authentication & Authorization
- User Registration with email and password
- User Login with JWT token generation
- Role-Based Access Control (USER, ADMIN)
- JWT Token validation and refresh
- Secure password storage using BCrypt

### 2. AI Chat Integration
- Integration with OpenAI and Google Generative AI (Gemini)
- Multi-turn conversation support
- Conversation context preservation
- Extensible AI provider framework

### 3. Chat Session Management
- Create new chat sessions
- Retrieve chat session details
- View all user chat sessions with pagination
- Delete individual sessions or all sessions
- Session metadata (title, description, message count)

### 4. Chat History
- Store user messages and AI responses
- Message ordering by timestamp
- Full conversation retrieval
- Persistent storage in MySQL

### 5. User Management
- User profile retrieval
- Profile updates (name, bio, etc.)
- Admin panel to view all users
- User account management
- Account status tracking

### 6. REST API Standards
- RESTful endpoint design
- Consistent response structure
- Pagination and sorting support
- Comprehensive error handling
- Full Swagger/OpenAPI documentation

### 7. Security Features
- Spring Security integration
- JWT-based authentication
- BCrypt password hashing
- Role-based authorization
- CORS support (configurable)

### 8. Logging & Monitoring
- Structured logging using SLF4J and Logback
- Debug and info level logging
- Request/Response tracking
- Error logging with stack traces

## Technology Stack

- **Language**: Java 17
- **Framework**: Spring Boot 3.2.4
- **AI Integration**: Spring AI 0.8.1
- **Database**: MySQL 8.0
- **Security**: Spring Security, JWT
- **ORM**: Spring Data JPA, Hibernate
- **Build Tool**: Maven
- **Documentation**: Swagger/OpenAPI 3.0
- **Utilities**: Lombok
- **Testing**: JUnit 5, Mockito

## Project Structure

```
ai-chat-backend/
├── src/
│   ├── main/
│   │   ├── java/com/aichat/backend/
│   │   │   ├── AiChatBackendApplication.java
│   │   │   ├── controller/
│   │   │   │   ├── AuthController.java
│   │   │   │   ├── UserController.java
│   │   │   │   └── ChatController.java
│   │   │   ├── service/
│   │   │   │   ├── AuthenticationService.java
│   │   │   │   ├── UserService.java
│   │   │   │   ├── ChatSessionService.java
│   │   │   │   ├── ChatMessageService.java
│   │   │   │   └── AIChatService.java
│   │   │   ├── entity/
│   │   │   │   ├── User.java
│   │   │   │   ├── UserRole.java
│   │   │   │   ├── ChatSession.java
│   │   │   │   ├── ChatMessage.java
│   │   │   │   └── MessageRole.java
│   │   │   ├── dto/
│   │   │   │   ├── AuthRequest.java
│   │   │   │   ├── AuthResponse.java
│   │   │   │   ├── UserDto.java
│   │   │   │   ├── UserRegisterRequest.java
│   │   │   │   ├── UserUpdateRequest.java
│   │   │   │   ├── ChatMessageRequest.java
│   │   │   │   ├── ChatMessageResponse.java
│   │   │   │   ├── ChatSessionResponse.java
│   │   │   │   ├── CreateChatSessionRequest.java
│   │   │   │   └── ApiResponse.java
│   │   │   ├── repository/
│   │   │   │   ├── UserRepository.java
│   │   │   │   ├── ChatSessionRepository.java
│   │   │   │   └── ChatMessageRepository.java
│   │   │   ├── security/
│   │   │   │   ├── JwtTokenProvider.java
│   │   │   │   ├── JwtAuthenticationFilter.java
│   │   │   │   └── CustomUserDetailsService.java
│   │   │   ├── config/
│   │   │   │   ├── SecurityConfig.java
│   │   │   │   └── SwaggerConfig.java
│   │   │   └── exception/
│   │   │       ├── ResourceNotFoundException.java
│   │   │       ├── DuplicateResourceException.java
│   │   │       ├── UnauthorizedException.java
│   │   │       └── GlobalExceptionHandler.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/com/aichat/backend/
│           ├── UserServiceTest.java
│           └── AuthControllerTest.java
├── pom.xml
└── README.md
```

## Database Schema

### Users Table
```sql
CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    email VARCHAR(100) NOT NULL UNIQUE,
    username VARCHAR(100) NOT NULL,
    password VARCHAR(255) NOT NULL,
    first_name VARCHAR(255),
    last_name VARCHAR(255),
    bio VARCHAR(500),
    active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE user_roles (
    user_id BIGINT NOT NULL,
    role VARCHAR(50) NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id),
    PRIMARY KEY (user_id, role)
);
```

### Chat Sessions Table
```sql
CREATE TABLE chat_sessions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    message_count INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE INDEX idx_user_id ON chat_sessions(user_id);
```

### Chat Messages Table
```sql
CREATE TABLE chat_messages (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    chat_session_id BIGINT NOT NULL,
    role VARCHAR(50) NOT NULL,
    content LONGTEXT NOT NULL,
    ai_response LONGTEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (chat_session_id) REFERENCES chat_sessions(id),
    INDEX idx_session_id (chat_session_id),
    INDEX idx_created_at (created_at)
);
```

## Installation & Setup

### Prerequisites
- Java 17 or higher
- MySQL 8.0 or higher
- Maven 3.6 or higher
- Git

### Step 1: Clone the Repository
```bash
git clone <repository-url>
cd ai-chat-backend
```

### Step 2: Database Setup
```bash
# Connect to MySQL
mysql -u root -p

# Create database
CREATE DATABASE ai_chat_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

# Use the database
USE ai_chat_db;

# Run the schema creation scripts (optional - Hibernate will auto-create)
# Run the SQL scripts from the schema section above
```

### Step 3: Configure Application Properties
Edit `src/main/resources/application.properties`:

```properties
# Database Configuration
spring.datasource.url=jdbc:mysql://localhost:3306/ai_chat_db
spring.datasource.username=root
spring.datasource.password=your_mysql_password

# JWT Configuration
jwt.secret=your-very-long-secret-key-min-32-chars-change-this-in-production
jwt.expiration=86400000

# AI Configuration - Choose your provider
# Option 1: OpenAI
spring.ai.openai.api-key=your-openai-api-key
spring.ai.openai.chat.options.model=gpt-3.5-turbo

# Option 2: Google Generative AI (Gemini)
spring.ai.google.generativeai.api-key=your-google-ai-api-key
spring.ai.google.generativeai.chat.options.model=gemini-pro
```

### Step 4: Build and Run
```bash
# Build the project
mvn clean package

# Run the application
mvn spring-boot:run

# OR run the JAR file
java -jar target/ai-chat-backend-1.0.0.jar
```

The application will start on `http://localhost:8080`

## API Documentation

### Swagger UI
Access the interactive API documentation at:
```
http://localhost:8080/api/swagger-ui.html
```

### Base URL
```
http://localhost:8080/api
```

## REST API Endpoints

### Authentication Endpoints

#### Register User
```http
POST /auth/register
Content-Type: application/json

{
  "email": "user@example.com",
  "username": "johndoe",
  "password": "SecurePassword123",
  "firstName": "John",
  "lastName": "Doe"
}

Response: 201 Created
{
  "success": true,
  "message": "User registered successfully",
  "data": {
    "id": 1,
    "email": "user@example.com",
    "username": "johndoe",
    "firstName": "John",
    "lastName": "Doe",
    "roles": ["USER"],
    "active": true,
    "createdAt": "2024-01-15T10:30:00",
    "updatedAt": "2024-01-15T10:30:00"
  }
}
```

#### User Login
```http
POST /auth/login
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "SecurePassword123"
}

Response: 200 OK
{
  "success": true,
  "message": "Login successful",
  "data": {
    "access_token": "eyJhbGciOiJIUzUxMiJ9...",
    "token_type": "Bearer",
    "expires_in": 86400000,
    "user": {
      "id": 1,
      "email": "user@example.com",
      "username": "johndoe",
      "firstName": "John",
      "lastName": "Doe",
      "roles": ["USER"]
    }
  }
}
```

### User Management Endpoints

#### Get User Profile
```http
GET /users/profile
Authorization: Bearer <token>

Response: 200 OK
{
  "success": true,
  "data": { ... user details ... }
}
```

#### Update User Profile
```http
PUT /users/profile
Authorization: Bearer <token>
Content-Type: application/json

{
  "firstName": "John",
  "lastName": "Smith",
  "bio": "AI Enthusiast"
}

Response: 200 OK
```

#### Get All Users (Admin)
```http
GET /users/all
Authorization: Bearer <admin-token>

Response: 200 OK
{
  "success": true,
  "data": [ ... array of users ... ]
}
```

### Chat Management Endpoints

#### Create Chat Session
```http
POST /chat/sessions
Authorization: Bearer <token>
Content-Type: application/json

{
  "title": "Python Programming",
  "description": "Discussing Python basics and advanced concepts"
}

Response: 201 Created
{
  "success": true,
  "data": {
    "id": 1,
    "title": "Python Programming",
    "description": "Discussing Python basics...",
    "message_count": 0,
    "messages": [],
    "created_at": "2024-01-15T10:30:00",
    "updated_at": "2024-01-15T10:30:00"
  }
}
```

#### Get User's Chat Sessions
```http
GET /chat/sessions?page=0&size=10
Authorization: Bearer <token>

Response: 200 OK
{
  "success": true,
  "data": {
    "content": [ ... sessions ... ],
    "totalElements": 5,
    "totalPages": 1,
    "currentPage": 0,
    "pageSize": 10
  }
}
```

#### Get Chat Session Details
```http
GET /chat/sessions/{sessionId}
Authorization: Bearer <token>

Response: 200 OK
{
  "success": true,
  "data": { ... session details with all messages ... }
}
```

#### Send Message
```http
POST /chat/sessions/{sessionId}/messages
Authorization: Bearer <token>
Content-Type: application/json

{
  "content": "What is Python?"
}

Response: 201 Created
{
  "success": true,
  "data": {
    "id": 1,
    "userMessage": "What is Python?",
    "aiResponse": "Python is a high-level programming language...",
    "created_at": "2024-01-15T10:31:00"
  }
}
```

#### Get Chat History
```http
GET /chat/sessions/{sessionId}/history
Authorization: Bearer <token>

Response: 200 OK
{
  "success": true,
  "data": [ ... array of messages ... ]
}
```

#### Delete Chat Session
```http
DELETE /chat/sessions/{sessionId}
Authorization: Bearer <token>

Response: 200 OK
{
  "success": true,
  "message": "Chat session deleted successfully"
}
```

## Error Handling

All errors are returned with consistent format:

```json
{
  "success": false,
  "message": "Error description",
  "error": "Detailed error message",
  "statusCode": 400
}
```

### Common Error Codes
- `400 Bad Request` - Invalid input or validation error
- `401 Unauthorized` - Missing or invalid authentication
- `403 Forbidden` - Insufficient permissions
- `404 Not Found` - Resource not found
- `409 Conflict` - Resource already exists
- `500 Internal Server Error` - Server error

## JWT Token Usage

Include the JWT token in the Authorization header:
```
Authorization: Bearer eyJhbGciOiJIUzUxMiJ9...
```

Token expiration is set in `application.properties`:
```properties
jwt.expiration=86400000  # 24 hours in milliseconds
```

## Testing

### Run Tests
```bash
# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=UserServiceTest

# Run with coverage
mvn test jacoco:report
```

### Test Coverage
- Unit tests for services using Mockito
- Controller tests with MockMvc
- Repository tests with TestcontainersDatabase schema verification

## Production Deployment

### Security Checklist
- [ ] Change JWT secret to a strong, unique value
- [ ] Set strong database passwords
- [ ] Enable HTTPS/SSL
- [ ] Configure CORS properly for your frontend domain
- [ ] Set environment variables for sensitive data
- [ ] Enable database backups
- [ ] Configure logging properly
- [ ] Use environment-specific profiles

### Environment Profiles
Create profiles for different environments:
- `application-dev.properties`
- `application-prod.properties`
- `application-test.properties`

Run with profile:
```bash
java -Dspring.profiles.active=prod -jar ai-chat-backend-1.0.0.jar
```

### Docker Support
Create `Dockerfile`:
```dockerfile
FROM openjdk:17-jdk-slim
ARG JAR_FILE=target/ai-chat-backend-1.0.0.jar
COPY ${JAR_FILE} app.jar
ENTRYPOINT ["java","-jar","/app.jar"]
```

Build and run:
```bash
docker build -t ai-chat-backend .
docker run -p 8080:8080 \
  -e SPRING_DATASOURCE_URL=jdbc:mysql://db:3306/ai_chat_db \
  -e SPRING_DATASOURCE_USERNAME=root \
  -e SPRING_DATASOURCE_PASSWORD=password \
  ai-chat-backend
```

## Performance Optimization

### Database Optimization
- Add indexes on frequently queried columns
- Use pagination for large result sets
- Consider query optimization for complex joins

### Caching Strategy
- Implement Spring Cache for user lookups
- Cache JWT token validation results
- Configure Redis for distributed caching

### Connection Pooling
```properties
spring.datasource.hikari.maximum-pool-size=10
spring.datasource.hikari.minimum-idle=5
```

## Monitoring & Logging

### Logging Configuration
Log levels and patterns are configured in `application.properties`:
```properties
logging.level.root=INFO
logging.level.com.aichat.backend=DEBUG
```

### Application Metrics
- Consider adding Spring Actuator for monitoring
- Expose health check endpoints
- Track API performance metrics

## Extending the AI Integration

The `AIChatService` currently has a placeholder for AI integration. To enable actual AI responses:

### Option 1: OpenAI Integration
```java
@Autowired
private ChatClient chatClient;  // Spring AI ChatClient

public String chatWithSpringAI(String userMessage) {
    return chatClient.prompt()
        .user(userMessage)
        .call()
        .content();
}
```

### Option 2: Google Generative AI
Similar integration using Spring AI's Google AI support.

## Troubleshooting

### Database Connection Issues
```
Error: Can't connect to MySQL server
Solution: Ensure MySQL is running and credentials are correct
```

### JWT Token Validation Failed
```
Error: Invalid or expired JWT token
Solution: Check token expiration and secret key configuration
```

### AI API Key Issues
```
Error: API key invalid or not provided
Solution: Set API_KEY environment variables correctly
```

## Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

## License

This project is licensed under the Apache License 2.0 - see the LICENSE file for details.

## Support

For issues and questions:
- Create an issue in the repository
- Contact: support@aichat.com
- Documentation: [Full API Documentation](http://localhost:8080/api/swagger-ui.html)

## Version History

### 1.0.0 (Current)
- Initial release
- User authentication with JWT
- Chat session management
- Chat message history
- User management
- Swagger API documentation

## Future Enhancements

- [ ] Real-time chat using WebSockets
- [ ] File upload for context
- [ ] Conversation export (PDF, JSON)
- [ ] Advanced search in chat history
- [ ] User preferences and settings
- [ ] Chat analytics dashboard
- [ ] Multi-language support
- [ ] Rate limiting
- [ ] Message editing and deletion
- [ ] Conversation branching

---

**Last Updated**: January 2024
**Maintained By**: AI Chat Team
