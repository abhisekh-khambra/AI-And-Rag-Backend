# AI Chat Backend API Documentation

## Overview
Complete REST API documentation for the AI Chat Assistant Backend application.

## API Base URL
```
http://localhost:8080/api
```

## Authentication
All endpoints (except `/auth/register` and `/auth/login`) require JWT authentication.

Include token in Authorization header:
```
Authorization: Bearer YOUR_JWT_TOKEN
```

## Response Format
All API responses follow this standard format:

### Success Response (200, 201)
```json
{
  "success": true,
  "message": "Operation successful",
  "data": { /* response data */ },
  "statusCode": 200
}
```

### Error Response (4xx, 5xx)
```json
{
  "success": false,
  "message": "Error description",
  "error": "Detailed error message",
  "statusCode": 400
}
```

## Authentication Endpoints

### 1. Register User
```
POST /auth/register
Content-Type: application/json
```

**Request Body:**
```json
{
  "email": "user@example.com",
  "username": "johndoe",
  "password": "SecurePassword123!",
  "firstName": "John",
  "lastName": "Doe"
}
```

**Response (201 Created):**
```json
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
  },
  "statusCode": 201
}
```

**Error Responses:**
- **400 Bad Request** - Validation error
- **409 Conflict** - Email or username already exists

---

### 2. User Login
```
POST /auth/login
Content-Type: application/json
```

**Request Body:**
```json
{
  "email": "user@example.com",
  "password": "SecurePassword123!"
}
```

**Response (200 OK):**
```json
{
  "success": true,
  "message": "Login successful",
  "data": {
    "access_token": "eyJhbGciOiJIUzUxMiIsInR5cCI6IkpXVCJ9...",
    "token_type": "Bearer",
    "expires_in": 86400000,
    "user": {
      "id": 1,
      "email": "user@example.com",
      "username": "johndoe",
      "firstName": "John",
      "lastName": "Doe",
      "roles": ["USER"],
      "active": true
    }
  },
  "statusCode": 200
}
```

**Error Responses:**
- **401 Unauthorized** - Invalid email or password

---

## User Management Endpoints

### 3. Get User Profile
```
GET /users/profile
Authorization: Bearer <token>
```

**Response (200 OK):**
```json
{
  "success": true,
  "message": "User profile retrieved successfully",
  "data": {
    "id": 1,
    "email": "user@example.com",
    "username": "johndoe",
    "firstName": "John",
    "lastName": "Doe",
    "bio": "AI Enthusiast",
    "roles": ["USER"],
    "active": true,
    "createdAt": "2024-01-15T10:30:00",
    "updatedAt": "2024-01-15T10:35:00"
  },
  "statusCode": 200
}
```

---

### 4. Get User by ID
```
GET /users/{id}
Authorization: Bearer <token>
```

**Parameters:**
- `id` (path) - User ID

**Response (200 OK):** Same as Get User Profile

**Error Responses:**
- **404 Not Found** - User not found

---

### 5. Update User Profile
```
PUT /users/profile
Authorization: Bearer <token>
Content-Type: application/json
```

**Request Body:**
```json
{
  "firstName": "John",
  "lastName": "Smith",
  "bio": "Senior Software Engineer"
}
```

**Response (200 OK):** Updated user profile

---

### 6. Get All Users (Admin Only)
```
GET /users/all
Authorization: Bearer <admin-token>
```

**Response (200 OK):**
```json
{
  "success": true,
  "message": "Users retrieved successfully",
  "data": [
    { /* user 1 */ },
    { /* user 2 */ }
  ],
  "statusCode": 200
}
```

**Error Responses:**
- **403 Forbidden** - User is not admin

---

### 7. Get All Users with Pagination (Admin Only)
```
GET /users?page=0&size=10&sort=id,desc
Authorization: Bearer <admin-token>
```

**Parameters:**
- `page` (query) - Page number (0-indexed)
- `size` (query) - Page size
- `sort` (query) - Sort criteria

**Response (200 OK):**
```json
{
  "success": true,
  "data": {
    "content": [ /* users array */ ],
    "total_elements": 25,
    "total_pages": 3,
    "current_page": 0,
    "page_size": 10,
    "is_last": false,
    "is_first": true
  }
}
```

---

### 8. Delete User (Admin Only)
```
DELETE /users/{id}
Authorization: Bearer <admin-token>
```

**Response (200 OK):**
```json
{
  "success": true,
  "message": "User deleted successfully",
  "statusCode": 200
}
```

---

## Chat Management Endpoints

### 9. Create Chat Session
```
POST /chat/sessions
Authorization: Bearer <token>
Content-Type: application/json
```

**Request Body:**
```json
{
  "title": "Python Programming",
  "description": "Learning Python basics and advanced concepts"
}
```

**Response (201 Created):**
```json
{
  "success": true,
  "message": "Chat session created successfully",
  "data": {
    "id": 1,
    "title": "Python Programming",
    "description": "Learning Python basics and advanced concepts",
    "message_count": 0,
    "messages": [],
    "created_at": "2024-01-15T10:30:00",
    "updated_at": "2024-01-15T10:30:00"
  },
  "statusCode": 201
}
```

---

### 10. Get User's Chat Sessions
```
GET /chat/sessions?page=0&size=10&sort=updatedAt,desc
Authorization: Bearer <token>
```

**Parameters:**
- `page` (query) - Page number
- `size` (query) - Page size
- `sort` (query) - Sort criteria

**Response (200 OK):**
```json
{
  "success": true,
  "message": "Chat sessions retrieved successfully",
  "data": {
    "content": [
      {
        "id": 1,
        "title": "Python Programming",
        "description": "Learning Python...",
        "message_count": 5,
        "messages": [],
        "created_at": "2024-01-15T10:30:00",
        "updated_at": "2024-01-15T11:00:00"
      }
    ],
    "total_elements": 3,
    "total_pages": 1,
    "current_page": 0,
    "page_size": 10
  },
  "statusCode": 200
}
```

---

### 11. Get Chat Session Details
```
GET /chat/sessions/{sessionId}
Authorization: Bearer <token>
```

**Parameters:**
- `sessionId` (path) - Chat session ID

**Response (200 OK):**
```json
{
  "success": true,
  "message": "Chat session retrieved successfully",
  "data": {
    "id": 1,
    "title": "Python Programming",
    "description": "...",
    "message_count": 2,
    "messages": [
      {
        "id": 1,
        "userMessage": "What is Python?",
        "aiResponse": null,
        "created_at": "2024-01-15T10:31:00"
      },
      {
        "id": 2,
        "userMessage": null,
        "aiResponse": "Python is a high-level programming language...",
        "created_at": "2024-01-15T10:31:05"
      }
    ],
    "created_at": "2024-01-15T10:30:00",
    "updated_at": "2024-01-15T10:31:05"
  },
  "statusCode": 200
}
```

---

### 12. Send Message
```
POST /chat/sessions/{sessionId}/messages
Authorization: Bearer <token>
Content-Type: application/json
```

**Parameters:**
- `sessionId` (path) - Chat session ID

**Request Body:**
```json
{
  "content": "What are the key features of Python?"
}
```

**Response (201 Created):**
```json
{
  "success": true,
  "message": "Message sent successfully",
  "data": {
    "id": 3,
    "userMessage": "What are the key features of Python?",
    "aiResponse": "Python has several key features including: 1. Simple syntax...",
    "created_at": "2024-01-15T10:32:00"
  },
  "statusCode": 201
}
```

**Error Responses:**
- **404 Not Found** - Chat session not found
- **400 Bad Request** - Content is required

---

### 13. Get Chat History
```
GET /chat/sessions/{sessionId}/history
Authorization: Bearer <token>
```

**Parameters:**
- `sessionId` (path) - Chat session ID

**Response (200 OK):**
```json
{
  "success": true,
  "message": "Chat history retrieved successfully",
  "data": [
    {
      "id": 1,
      "userMessage": "What is Python?",
      "aiResponse": null,
      "created_at": "2024-01-15T10:31:00"
    },
    {
      "id": 2,
      "userMessage": null,
      "aiResponse": "Python is a high-level programming language...",
      "created_at": "2024-01-15T10:31:05"
    }
  ],
  "statusCode": 200
}
```

---

### 14. Delete Chat Session
```
DELETE /chat/sessions/{sessionId}
Authorization: Bearer <token>
```

**Parameters:**
- `sessionId` (path) - Chat session ID

**Response (200 OK):**
```json
{
  "success": true,
  "message": "Chat session deleted successfully",
  "statusCode": 200
}
```

---

### 15. Delete All Chat Sessions
```
DELETE /chat/sessions
Authorization: Bearer <token>
```

**Response (200 OK):**
```json
{
  "success": true,
  "message": "All chat sessions deleted successfully",
  "statusCode": 200
}
```

---

## HTTP Status Codes

| Code | Meaning |
|------|---------|
| 200 | OK - Request successful |
| 201 | Created - Resource created successfully |
| 400 | Bad Request - Invalid request parameters |
| 401 | Unauthorized - Authentication required |
| 403 | Forbidden - Insufficient permissions |
| 404 | Not Found - Resource not found |
| 409 | Conflict - Resource already exists |
| 500 | Internal Server Error - Server error |

---

## Error Examples

### Validation Error
```json
{
  "success": false,
  "message": "email: Email should be valid; password: Password must be between 6 and 50 characters; ",
  "error": "email: Email should be valid; password: Password must be between 6 and 50 characters; ",
  "statusCode": 400
}
```

### Authentication Error
```json
{
  "success": false,
  "message": "Invalid email or password",
  "error": "Invalid email or password",
  "statusCode": 401
}
```

### Authorization Error
```json
{
  "success": false,
  "message": "Access Denied",
  "error": "Access Denied",
  "statusCode": 403
}
```

### Not Found Error
```json
{
  "success": false,
  "message": "Chat session not found with id: 999",
  "error": "Chat session not found with id: 999",
  "statusCode": 404
}
```

---

## Rate Limiting

Currently, there is no rate limiting implemented. Future versions will include:
- Request rate limits per user
- IP-based rate limiting
- API quota management

---

## Pagination

Paginated endpoints support the following query parameters:

```
?page=0&size=10&sort=field,direction
```

- `page` - 0-indexed page number (default: 0)
- `size` - Number of items per page (default: 10)
- `sort` - Field and direction (e.g., id,desc or name,asc)

---

## Filtering and Sorting

Future versions will support:
- Advanced filtering by multiple fields
- Complex search queries
- Custom aggregations

---

## Version History

- **v1.0.0** - Initial release with core features

---

Last Updated: January 2024
