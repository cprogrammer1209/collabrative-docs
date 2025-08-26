# Collaborative Text Editor - Google Docs Clone

A real-time collaborative text editor built with Spring Boot microservices architecture, featuring document management, real-time collaboration, permissions, and export functionality.

## 🏗️ Architecture Overview

This project implements a scalable microservices architecture with the following components:

### Backend Services
- **Auth Service** (Port 8081) - User authentication and JWT management
- **Document Service** (Port 8082) - Document CRUD and versioning
- **Collaboration Service** (Port 8083) - Real-time WebSocket collaboration
- **Permission Service** (Port 8084) - Document sharing and access control
- **Export Service** (Port 8085) - Asynchronous document export

### Infrastructure
- **PostgreSQL** - Primary database
- **Redis** - Caching and WebSocket scaling
- **RabbitMQ** - Message queuing for async operations
- **Nginx** - Load balancer and API gateway

## 🚀 Quick Start

### Prerequisites
- Docker and Docker Compose
- Java 17+ (for local development)
- Maven 3.8+ (for local development)

### Running with Docker

1. **Clone and navigate to the project**
   ```bash
   cd collaborative-editor
   ```

2. **Start all services**
   ```bash
   docker-compose up -d
   ```

3. **Verify services are running**
   ```bash
   docker-compose ps
   ```

### Service Endpoints

- **API Gateway**: http://localhost
- **Auth Service**: http://localhost:8081
- **Document Service**: http://localhost:8082
- **Collaboration Service**: http://localhost:8083 (WebSocket: ws://localhost:8083/ws)
- **Permission Service**: http://localhost:8084
- **Export Service**: http://localhost:8085
- **RabbitMQ Management**: http://localhost:15672 (guest/guest)

## 📋 API Documentation

### Authentication Endpoints

```bash
# Register a new user
POST /api/auth/register
{
  "username": "john_doe",
  "email": "john@example.com",
  "password": "password123",
  "firstName": "John",
  "lastName": "Doe"
}

# Login
POST /api/auth/login
{
  "emailOrUsername": "john@example.com",
  "password": "password123"
}

# Validate token
POST /api/auth/validate?token=<jwt_token>
```

### Document Management

```bash
# Create document
POST /api/documents
{
  "title": "My Document",
  "description": "Document description",
  "initialContent": "Initial content"
}

# Get user documents
GET /api/documents

# Get specific document
GET /api/documents/{id}

# Get document history
GET /api/documents/{id}/history

# Save document snapshot
POST /api/documents/{id}/snapshots
{
  "content": "Updated content",
  "contentDelta": "{\"ops\":[...]}",
  "isAutoSave": false
}
```

### Document Sharing

```bash
# Share document
POST /api/documents/{id}/share
{
  "email": "collaborator@example.com",
  "role": "EDITOR",
  "message": "Please collaborate on this document"
}

# Get document permissions
GET /api/documents/{id}/permissions

# Accept invitation
POST /api/documents/invitations/accept
{
  "invitationToken": "invitation_token_here"
}
```

### Export Operations

```bash
# Create export job
POST /api/exports
{
  "documentId": 1,
  "format": "PDF"
}

# Get user export jobs
GET /api/exports

# Download exported file
GET /api/exports/download/{filename}
```

## 🔌 WebSocket Integration

### Connecting to Collaboration Service

```javascript
const socket = new SockJS('http://localhost:8083/ws');
const stompClient = Stomp.over(socket);

stompClient.connect({
  'Authorization': 'Bearer ' + jwtToken
}, function(frame) {
  console.log('Connected: ' + frame);
  
  // Join document collaboration
  stompClient.send('/app/doc/1/join', {}, {});
  
  // Subscribe to document operations
  stompClient.subscribe('/topic/document/1/operations', function(message) {
    const operation = JSON.parse(message.body);
    // Apply operation to editor
  });
  
  // Subscribe to cursor updates
  stompClient.subscribe('/topic/document/1/cursors', function(message) {
    const cursorUpdate = JSON.parse(message.body);
    // Update cursor positions
  });
  
  // Subscribe to presence events
  stompClient.subscribe('/topic/document/1/presence', function(message) {
    const presenceEvent = JSON.parse(message.body);
    // Update user presence
  });
});

// Send document operation
function sendOperation(operation) {
  stompClient.send('/app/doc/1/edit', {}, JSON.stringify({
    operationData: JSON.stringify(operation),
    operationType: 'INSERT'
  }));
}

// Send cursor update
function sendCursorUpdate(position) {
  stompClient.send('/app/doc/1/cursor', {}, JSON.stringify({
    cursorPosition: position
  }));
}
```

## 🛠️ Development Setup

### Local Development

1. **Start infrastructure services**
   ```bash
   docker-compose up postgres redis rabbitmq -d
   ```

2. **Run services individually**
   ```bash
   # Auth Service
   cd auth-service
   mvn spring-boot:run

   # Document Service
   cd document-service
   mvn spring-boot:run

   # Collaboration Service
   cd collaboration-service
   mvn spring-boot:run

   # Permission Service
   cd permission-service
   mvn spring-boot:run

   # Export Service
   cd export-service
   mvn spring-boot:run
   ```

### Building the Project

```bash
# Build all modules
mvn clean package

# Build specific module
mvn clean package -pl auth-service -am

# Skip tests
mvn clean package -DskipTests
```

## 🔧 Configuration

### Environment Variables

| Variable | Description | Default |
|----------|-------------|---------|
| `SPRING_PROFILES_ACTIVE` | Active Spring profile | `local` |
| `SPRING_DATASOURCE_URL` | PostgreSQL connection URL | `jdbc:postgresql://localhost:5432/collaborative_editor` |
| `SPRING_REDIS_HOST` | Redis host | `localhost` |
| `SPRING_RABBITMQ_HOST` | RabbitMQ host | `localhost` |
| `JWT_SECRET` | JWT signing secret | Base64 encoded secret |
| `JWT_EXPIRATION` | JWT expiration time (ms) | `86400000` (24 hours) |

### Database Schema

The application uses JPA with automatic schema generation. Key entities:

- **Users** - User authentication and profile data
- **Documents** - Document metadata and ownership
- **DocumentSnapshots** - Document content versions
- **Permissions** - Document access control
- **ShareInvitations** - Document sharing invitations
- **ExportJobs** - Export job tracking

## 🔐 Security Features

- **JWT Authentication** - Stateless authentication with refresh tokens
- **Role-based Access Control** - Owner/Editor/Viewer permissions
- **CORS Configuration** - Cross-origin request handling
- **Rate Limiting** - API endpoint protection
- **Input Validation** - Request payload validation
- **SQL Injection Protection** - JPA/Hibernate ORM

## 📊 Monitoring & Health Checks

### Health Endpoints

```bash
# Service health
GET /actuator/health

# Service info
GET /actuator/info

# Metrics
GET /actuator/metrics
```

### Logging

- **Development**: DEBUG level with detailed SQL logging
- **Production**: INFO level with structured logging
- **WebSocket**: Dedicated logging for real-time operations

## 🚀 Deployment

### Production Deployment

1. **Update configuration for production**
   ```yaml
   spring:
     profiles:
       active: production
   ```

2. **Use external databases**
   ```yaml
   spring:
     datasource:
       url: jdbc:postgresql://prod-db:5432/collaborative_editor
   ```

3. **Configure SSL/TLS**
   ```yaml
   server:
     ssl:
       enabled: true
       key-store: classpath:keystore.p12
   ```

### Scaling Considerations

- **Horizontal Scaling**: Services are stateless and can be scaled horizontally
- **Database**: Use read replicas for read-heavy operations
- **Redis Cluster**: For high availability caching
- **Load Balancing**: Nginx handles load distribution
- **Message Queues**: RabbitMQ clustering for high throughput

## 🧪 Testing

```bash
# Run all tests
mvn test

# Run tests for specific module
mvn test -pl auth-service

# Integration tests with TestContainers
mvn verify
```

## 📝 Frontend Integration

This backend is designed to work with modern frontend frameworks:

### Recommended Frontend Stack
- **Angular 17+** with TypeScript
- **NgRx** for state management
- **RxJS** for reactive programming
- **Quill.js** for rich text editing
- **Socket.IO** or **STOMP** for WebSocket communication

### Key Integration Points
1. **Authentication**: JWT token management
2. **Real-time Collaboration**: WebSocket connection for live editing
3. **Document Operations**: RESTful APIs for CRUD operations
4. **File Export**: Async job handling with progress notifications

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests
5. Submit a pull request

## 📄 License

This project is licensed under the MIT License.

## 🆘 Troubleshooting

### Common Issues

1. **Port conflicts**: Ensure ports 8081-8085 are available
2. **Database connection**: Verify PostgreSQL is running
3. **WebSocket issues**: Check CORS and proxy configuration
4. **Export failures**: Ensure export directory permissions

### Debug Commands

```bash
# Check service logs
docker-compose logs auth-service

# Check database connection
docker-compose exec postgres psql -U postgres -d collaborative_editor

# Check Redis connection
docker-compose exec redis redis-cli ping

# Check RabbitMQ queues
docker-compose exec rabbitmq rabbitmqctl list_queues
```

---

**Built with ❤️ in Chennai, Tamil Nadu, India**
