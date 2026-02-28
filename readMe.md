# Lore - Content Management System

A Spring Boot-based content management system with user authentication, article management, categorization, and tagging capabilities.

---

## Entities

### User
Represents application users with authentication and authorization.
- **Fields**: id, userName, userEmail, userPassword, userRole, isAccountVerified, otp, resetOtp, createdAt
- **Role-based Access**: USER, MODERATOR, ADMIN
- **Features**: Email verification, OTP-based password reset, one-to-many relationship with Articles
- **Relationships**: 1:M with Article (cascade delete)

### Article
Represents blog posts and content pieces.
- **Fields**: id, title, slug, summary, content, type, isFeatured, createdAt, updatedAt
- **Timestamps**: Auto-managed via @PrePersist and @PreUpdate
- **Relationships**: M:1 with User (author), M:1 with Category, M:M with Tag (via article_tags table)

### Category
Organizes articles into hierarchical sections.
- **Fields**: id, name, parent_id (optional for hierarchical structure)
- **Relationships**: 1:M with Article

### Tag
Provides flexible labeling for articles.
- **Fields**: id, name, slug
- **Relationships**: M:M with Article (via article_tags join table)

### TagRelationship
Captures semantic relationships between tags for recommendations.
- **Fields**: id, sourceTag, targetTag, weight, relationshipType
- **Features**: Indexed columns for efficient querying

---

## Data Transfer Objects (DTOs)

### User Management DTOs

| DTO | Purpose | Key Fields |
|-----|---------|-----------|
| **UserAddDto** | Registration | user_name, user_email, user_password (min 8 chars, all required) |
| **UserUpdateDto** | Update profile | user_name, user_email, user_password (all optional) |

### Profile DTOs

| DTO | Purpose | Key Fields |
|-----|---------|-----------|
| **ProfileRequestDto** | Auth requests | userName, userEmail, userPassword, userRepeatPassword, userRole, token |
| **ProfileResponseDto** | Profile responses | user_name, user_email, role, is_account_verified, created_at |

### Verification DTOs

| DTO                         | Purpose                           | Key Fields                           |
|-----------------------------|-----------------------------------|--------------------------------------|
| **VerifyEmailDto**          | Email verification                | email, code (both required)          |
| **VerificationRequestDto**  | OTP verification                  | email, verificationCode (both required) |
| **VerificationResponseDto** | Verification result               | email, message, verifiedAt           |
| **PasswordResetRequestDto** | passwordResetOTP verification     | newPassword, verificationCode, email |
| **PasswordResetResponseDto** | passwordReset Verification result | email, message, verifiedAt           |

**Validation Rules:**
- Email fields must match valid email format (@Email)
- Passwords must be at least 8 characters (@Size)
- Required fields are marked with @NotBlank
- All DTOs use snake_case for JSON properties via @JsonProperty

---

## REST Controllers

### UserController
**Base URL**: `/api/users`

Currently a foundation for user-related endpoints. Full implementation pending.

### ProfileController
**Base URL**: `/api/profile`

| Method | Endpoint | Request | Response | Status | Description |
|--------|----------|---------|----------|--------|-------------|
| POST | `/register` | ProfileRequestDto | ProfileResponseDto | 201 | Register new user |
| GET | `/profile` | - | ProfileResponseDto | 200 | Get authenticated user's profile |
| GET | `/is-authenticated` | - | Boolean | 200 | Check authentication status |
| POST | `/login` | ProfileRequestDto | JWT Token | 200 | Authenticate and get token |
| POST | `/verify-account` | VerificationRequestDto | VerificationResponseDto | 200 | Generate verification OTP |
| POST | `/verify-otp` | VerificationRequestDto | VerificationResponseDto | 200 | Verify OTP code |
| POST | `/reset-otp` | ?mail=email | void | 200 | Send password reset OTP |
| GET | `/test` | - | String | 200 | Test authentication (requires auth) |

**Authentication**: Endpoints marked with `@CurrentSecurityContext` require Bearer token

**Error Handling**:
- Invalid input: 400 Bad Request (Bean Validation)
- Server errors: 500 Internal Server Error (OTP sending failures)
- Missing auth: 401 Unauthorized

---

## API Request/Response Examples

### Registration
```bash
POST /api/profile/register
Content-Type: application/json

{
  "userName": "John Doe",
  "userEmail": "john@example.com",
  "userPassword": "securePassword123"
}

# Response 201
{
  "user_name": "John Doe",
  "user_email": "john@example.com",
  "role": "USER",
  "is_account_verified": false,
  "created_at": "2024-01-15T10:30:00Z"
}
```

### Login
```bash
POST /api/profile/login
Content-Type: application/json

{
  "userEmail": "john@example.com",
  "userPassword": "securePassword123"
}

# Response 200
{
  "token": "eyJhbGciOiJIUzI1NiIs...",
  "user": {...}
}
```

### Email Verification
```bash
POST /api/profile/verify-account
Content-Type: application/json
Authorization: Bearer <token>

{
  "email": "john@example.com",
  "verificationCode": "123456"
}

# Response 200
{
  "email": "john@example.com",
  "message": "Email verified successfully",
  "verifiedAt": "2024-01-15T10:35:00"
}
```

### Get Profile
```bash
GET /api/profile/profile
Authorization: Bearer <token>

# Response 200
{
  "user_name": "John Doe",
  "user_email": "john@example.com",
  "role": "USER",
  "is_account_verified": true,
  "created_at": "2024-01-15T10:30:00Z"
}
```

---

## Authentication Flow

```
User Registration
    ↓
POST /register (ProfileRequestDto)
    ↓
User created, email verification required
    ↓
User Login
    ↓
POST /login → JWT Token
    ↓
GET /profile (with Bearer token)
    ↓
Profile data retrieved
    ↓
Email Verification
    ↓
POST /verify-account → OTP sent
    ↓
POST /verify-otp → Account verified
```

---

## Security

- Passwords excluded from JSON serialization (@JsonIgnore, @ToString.Exclude)
- Role-based access control (USER, MODERATOR, ADMIN)
- Spring Security integration with @CurrentSecurityContext
- OTP-based email verification and password recovery
- Bearer token authentication for protected endpoints

---

## Database Schema (Key Tables)

```
users
├── id (PK)
├── user_name
├── user_email
├── user_password
├── role
├── is_verified
└── created_at

articles
├── id (PK)
├── user_id (FK)
├── category_id (FK)
├── title
├── slug
├── content
├── is_featured
├── created_at
└── updated_at

article_category
├── id (PK)
└── name

tags
├── id (PK)
├── tag_name
└── tag_slug

article_tags (M:M Join Table)
├── article_id (FK)
└── tag_id (FK)

tag_relationships
├── id (PK)
├── source_tag_id (FK)
├── target_tag_id (FK)
├── weight
└── relationship_type
```

---

## Dependencies

- Spring Boot 3.x
- Spring Security
- Spring Data JPA
- Jakarta Persistence
- Lombok
- Jackson (JSON serialization)
- Maven

---

## Getting Started

### Prerequisites
- Java 17+
- Maven 3.6+
- MySQL/PostgreSQL database

### Installation

1. Clone the repository
2. Configure database in `application.properties`
3. Run migrations
4. Start the application: `mvn spring-boot:run`

The API will be available at `http://localhost:8080`

---

## Environment Variables

```properties
# Database
spring.datasource.url=jdbc:mysql://localhost:3306/lore
spring.datasource.username=root
spring.datasource.password=password

# JWT
jwt.secret=your_secret_key_here
jwt.expiration=86400000

# Mail
mail.from=noreply@example.com
mail.smtp.host=smtp.gmail.com
mail.smtp.port=587
```

---

## License

This project is licensed under the MIT License.