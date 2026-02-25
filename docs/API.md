# PrepPYQ API Documentation

## Overview

PrepPYQ is a comprehensive practice question platform with multi-provider authentication support including Google OAuth2, Mobile OTP, and traditional email/password login.

**Base URL:** `http://localhost:8080/api/v1`

**Authentication:** Most endpoints require Bearer token authentication via `Authorization: Bearer <token>` header.

---

## Table of Contents

- [Authentication](#authentication)
  - [Local Authentication](#local-authentication)
  - [Mobile OTP Authentication](#mobile-otp-authentication)
  - [Google OAuth2 Authentication](#google-oauth2-authentication)
- [User Management](#user-management)
- [Subjects & Chapters](#subjects--chapters)
- [Questions](#questions)
- [Quiz Sessions](#quiz-sessions)
- [Test Sessions](#test-sessions)
- [Error Handling](#error-handling)

---

## Authentication

### Local Authentication

#### Register New User
Creates a new user account with email and password.

```http
POST /api/v1/auth/register
Content-Type: application/json
```

**Request Body:**
```json
{
  "fullName": "John Doe",
  "email": "john@example.com",
  "password": "securePassword123"
}
```

**Response:**
```json
{
  "success": true,
  "message": "User registered successfully",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIs...",
    "tokenType": "Bearer",
    "user": {
      "id": 1,
      "email": "john@example.com",
      "fullName": "John Doe",
      "provider": "LOCAL",
      "emailVerified": false,
      "mobileVerified": false,
      "role": "ROLE_USER",
      "createdAt": "2026-02-25T08:30:00Z"
    }
  },
  "error": null
}
```

**Error Responses:**
- `400 Bad Request` - Email already registered or invalid input

---

#### Login with Email/Password
Authenticates existing user and returns JWT token.

```http
POST /api/v1/auth/login
Content-Type: application/json
```

**Request Body:**
```json
{
  "email": "john@example.com",
  "password": "securePassword123"
}
```

**Response:**
```json
{
  "success": true,
  "message": "Login successful",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIs...",
    "tokenType": "Bearer",
    "user": {
      "id": 1,
      "email": "john@example.com",
      "fullName": "John Doe",
      "provider": "LOCAL",
      "role": "ROLE_USER"
    }
  },
  "error": null
}
```

---

### Mobile OTP Authentication

#### Send OTP
Generates and sends OTP to mobile number via MSG91.

```http
POST /api/v1/auth/otp/send
Content-Type: application/json
```

**Request Body:**
```json
{
  "mobile": "9876543210"
}
```

**Response:**
```json
{
  "success": true,
  "message": "OTP sent successfully",
  "data": "c8053520-dac0-4564-b5da-1840a28c5214",
  "error": null
}
```

**Notes:**
- Returns `sessionId` (UUID) for verification
- OTP expires in 15 minutes (configurable)
- Max 2 attempts per session
- 60-second cooldown between resends

---

#### Verify OTP
Verifies OTP and authenticates user.

```http
POST /api/v1/auth/otp/verify
Content-Type: application/json
```

**Request Body:**
```json
{
  "mobile": "9876543210",
  "otp": "123456",
  "sessionId": "c8053520-dac0-4564-b5da-1840a28c5214"
}
```

**Response (New User):**
```json
{
  "success": true,
  "message": "OTP verified successfully",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIs...",
    "tokenType": "Bearer",
    "user": {
      "id": 2,
      "mobile": "9876543210",
      "fullName": null,
      "provider": "MOBILE_OTP",
      "mobileVerified": true,
      "role": "ROLE_USER"
    }
  }
}
```

**Error Responses:**
- `400 Bad Request` - Invalid OTP, expired session, or max attempts exceeded

---

### Google OAuth2 Authentication

#### Initiate Google Login
Redirects to Google OAuth2 consent screen.

```http
GET /oauth2/authorization/google
```

**Flow:**
1. User visits above URL
2. Redirected to Google login
3. After authorization, redirected to callback URL
4. Backend processes OAuth2 user info
5. Returns JWT token

**Callback URL:** `http://localhost:8080/api/v1/auth/oauth2/callback/google`

---

#### OAuth2 Success Endpoint
Called internally after Google authorization. Returns auth token.

```http
GET /api/v1/auth/oauth2/success
```

**Response:**
```json
{
  "success": true,
  "message": "OAuth2 login successful",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIs...",
    "tokenType": "Bearer",
    "user": {
      "id": 3,
      "email": "user@gmail.com",
      "fullName": "Google User",
      "avatarUrl": "https://lh3.googleusercontent.com/...",
      "provider": "GOOGLE",
      "emailVerified": true,
      "role": "ROLE_USER"
    }
  }
}
```

---

## User Management

### Get Current User
Retrieves authenticated user's profile.

```http
GET /api/v1/auth/me
Authorization: Bearer <token>
```

**Response:**
```json
{
  "success": true,
  "message": "User retrieved successfully",
  "data": {
    "id": 1,
    "email": "john@example.com",
    "mobile": null,
    "fullName": "John Doe",
    "avatarUrl": null,
    "provider": "LOCAL",
    "emailVerified": false,
    "mobileVerified": false,
    "role": "ROLE_USER",
    "createdAt": "2026-02-25T08:30:00Z"
  },
  "error": null
}
```

---

### Link Google Account
Links Google account to existing local account.

```http
POST /api/v1/auth/link/google
Authorization: Bearer <token>
Content-Type: application/json
```

**Request Body:**
```json
{
  "email": "user@gmail.com"
}
```

---

## Subjects & Chapters

### Get All Subjects
```http
GET /api/v1/subjects
Authorization: Bearer <token>
```

**Response:**
```json
{
  "success": true,
  "message": "Subjects retrieved successfully",
  "data": [
    {
      "id": 1,
      "name": "Mathematics",
      "displayOrder": 1,
      "createdAt": "2026-02-25T08:30:00Z"
    },
    {
      "id": 2,
      "name": "Physics",
      "displayOrder": 2
    }
  ],
  "error": null
}
```

---

### Get Chapters by Subject
```http
GET /api/v1/subjects/{subjectId}/chapters
Authorization: Bearer <token>
```

**Path Parameters:**
- `subjectId` (long) - Subject ID

**Response:**
```json
{
  "success": true,
  "message": "Chapters retrieved successfully",
  "data": [
    {
      "id": 1,
      "subjectId": 1,
      "name": "Algebra",
      "displayOrder": 1
    }
  ]
}
```

---

## Questions

### Get Questions
Retrieves filtered questions with optional randomization.

```http
GET /api/v1/questions
Authorization: Bearer <token>
```

**Query Parameters:**
| Parameter | Type | Description | Default |
|-----------|------|-------------|---------|
| `subjectId` | Long | Filter by subject | - |
| `chapterId` | Long | Filter by chapter | - |
| `type` | String | Question type (MCQ, SA, LA) | - |
| `year` | Integer | Question year | - |
| `limit` | Integer | Max results (1-100) | 10 |
| `randomize` | Boolean | Random order | false |

**Response:**
```json
{
  "success": true,
  "data": [
    {
      "id": 1,
      "chapterId": 1,
      "questionYear": 2024,
      "questionType": "MCQ",
      "questionText": "What is 2+2?",
      "marks": 1,
      "difficulty": "EASY",
      "options": [
        {"id": 1, "optionText": "3", "isCorrect": false},
        {"id": 2, "optionText": "4", "isCorrect": true},
        {"id": 3, "optionText": "5", "isCorrect": false}
      ]
    }
  ]
}
```

---

### Get Answer Key
Retrieves explanation and correct answer for a question.

```http
GET /api/v1/questions/{questionId}/answer-key
Authorization: Bearer <token>
```

**Response:**
```json
{
  "success": true,
  "data": {
    "correctOptionId": 2,
    "explanation": "2+2 equals 4 because...",
    "modelAnswer": "The sum of 2 and 2 is 4.",
    "keyPoints": "Basic arithmetic operation"
  }
}
```

---

### Report Question
Flags a question for review.

```http
POST /api/v1/questions/{questionId}/report
Authorization: Bearer <token>
Content-Type: application/json
```

**Request Body:**
```json
{
  "userId": 1,
  "reason": "Question has incorrect answer"
}
```

**Response:** `204 No Content`

---

## Quiz Sessions

### Create Quiz Session
Creates a practice quiz with random questions.

```http
POST /api/v1/quizzes/sessions
Authorization: Bearer <token>
Content-Type: application/json
```

**Request Body:**
```json
{
  "userId": 1,
  "subjectId": 1,
  "chapterId": 1,
  "questionCount": 10
}
```

**Response:**
```json
{
  "success": true,
  "data": {
    "sessionId": 1,
    "questions": [...],
    "status": "ACTIVE",
    "startedAt": "2026-02-25T08:30:00Z"
  }
}
```

---

### Get Quiz Session State
```http
GET /api/v1/quizzes/sessions/{sessionId}
Authorization: Bearer <token>
```

---

### Submit Quiz Answer
```http
POST /api/v1/quizzes/sessions/{sessionId}/answers
Authorization: Bearer <token>
Content-Type: application/json
```

**Request Body:**
```json
{
  "questionId": 1,
  "selectedOptionId": 2
}
```

**Response:**
```json
{
  "correct": true,
  "correctOptionId": 2,
  "explanation": "...",
  "answeredCount": 5,
  "correctCount": 4
}
```

---

### Pause/Resume/Complete Session
```http
POST /api/v1/quizzes/sessions/{sessionId}/pause
POST /api/v1/quizzes/sessions/{sessionId}/resume
POST /api/v1/quizzes/sessions/{sessionId}/complete
Authorization: Bearer <token>
```

---

## Test Sessions

### Create Test Session
Creates a timed test with specified parameters.

```http
POST /api/v1/tests/sessions
Authorization: Bearer <token>
Content-Type: application/json
```

**Request Body:**
```json
{
  "userId": 1,
  "subjectId": 1,
  "chapterId": 1,
  "testType": "QUICK",
  "questionCount": 20,
  "durationMinutes": 30,
  "questionTypes": ["MCQ", "SA"]
}
```

**Test Types:** `QUICK`, `CHAPTER`, `FULL_SUBJECT`, `CUSTOM`

---

### Get Test Session
```http
GET /api/v1/tests/sessions/{sessionId}
Authorization: Bearer <token>
```

**Response includes:**
- Session metadata
- Timer state (remaining seconds)
- Questions (MCQs with options)
- Previous answers

---

### Submit Test Answer
```http
POST /api/v1/tests/sessions/{sessionId}/answers
Authorization: Bearer <token>
Content-Type: application/json
```

**Request Body (MCQ):**
```json
{
  "questionId": 1,
  "selectedOptionId": 2,
  "markedForReview": false
}
```

**Request Body (Descriptive):**
```json
{
  "questionId": 2,
  "typedAnswer": "Detailed answer text...",
  "markedForReview": true
}
```

---

### Submit Test
Marks test as completed and returns results.

```http
POST /api/v1/tests/sessions/{sessionId}/submit
Authorization: Bearer <token>
```

**Response:**
```json
{
  "success": true,
  "data": {
    "totalQuestions": 20,
    "attempted": 18,
    "correct": 15,
    "wrong": 3,
    "score": 75.0,
    "percentage": 75.0,
    "status": "COMPLETED"
  }
}
```

---

## Error Handling

### Response Format
All errors follow a consistent structure:

```json
{
  "success": false,
  "message": "Error description",
  "data": null,
  "error": {
    "code": "VALIDATION_ERROR",
    "details": {
      "field": "error message"
    }
  }
}
```

### HTTP Status Codes
| Status | Description |
|--------|-------------|
| `200 OK` | Successful GET/POST |
| `201 Created` | Resource created |
| `204 No Content` | Successful deletion |
| `400 Bad Request` | Invalid input |
| `401 Unauthorized` | Missing/invalid token |
| `403 Forbidden` | Insufficient permissions |
| `404 Not Found` | Resource not found |
| `409 Conflict` | Resource already exists |
| `500 Internal Server Error` | Server error |

### Common Error Codes
| Code | Description |
|------|-------------|
| `VALIDATION_ERROR` | Input validation failed |
| `AUTHENTICATION_ERROR` | Invalid credentials |
| `AUTHORIZATION_ERROR` | Access denied |
| `RESOURCE_NOT_FOUND` | Requested resource doesn't exist |
| `OTP_EXPIRED` | OTP session expired |
| `OTP_MAX_ATTEMPTS` | Maximum OTP attempts exceeded |
| `RATE_LIMITED` | Too many requests |

---

## Notes

- All timestamps are in **UTC** format
- Mobile numbers should be **10 digits** without country code
- JWT tokens expire after **15 minutes**
- Rate limiting: 100 requests per minute per IP
- For production, always use **HTTPS**
- Google OAuth2 requires registered redirect URI in Google Cloud Console

---

## Support

For API support or issues, contact the development team or check the [GitHub repository](https://github.com/your-repo/prepPYQ).
