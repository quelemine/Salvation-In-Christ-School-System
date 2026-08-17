# Salvation In Christ Mission School System (SICMSS)

A comprehensive school management platform with offline-first capabilities, built for modern educational institutions.

## Overview

SICMSS is a full-featured school management system that enables administrators, teachers, students, and parents to manage academic operations efficiently. The system includes robust offline capabilities, allowing users to continue working without internet connectivity.

## Technology Stack

### Backend
- **Java 21** - Runtime environment
- **Spring Boot 3.x** - Application framework
- **Spring Security** - Authentication and authorization
- **Hibernate/JPA** - ORM and database management
- **MySQL 8.0+** - Database
- **Maven** - Build tool

### Frontend
- **React 18** - UI framework
- **TypeScript** - Type-safe JavaScript
- **Vite** - Build tool and dev server
- **TailwindCSS** - CSS framework
- **Dexie.js** - IndexedDB wrapper for offline storage
- **Axios** - HTTP client

## Features

### Core Modules
- **Authentication & RBAC** - JWT-based authentication with role-based access control
- **User Management** - User CRUD operations and role assignment
- **Student Management** - Student profiles, status tracking, and academic records
- **Finance Management** - Invoices, payments, receipts, and financial reporting
- **Communication** - Messaging and notification system
- **Attendance** - Attendance marking, tracking, and reporting
- **Grades** - Grade entry, calculations, and report cards
- **Dashboard** - Overview and statistics

### Offline-First Capabilities
- **Attendance Offline Support** - Mark attendance offline with automatic sync
- **Grades Offline Support** - Enter grades offline with conflict resolution
- **Finance Offline Support** - Create payment drafts offline with backend approval
- **Student Read-Only Cache** - Access student profiles offline with 24-hour expiration

## Project Structure

```
SICMSS/
├── backend/                 # Spring Boot backend application
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       │   └── com/sicmss/
│   │       │       ├── attendance/
│   │       │       ├── common/
│   │       │       ├── communication/
│   │       │       ├── finance/
│   │       │       ├── grades/
│   │       │       ├── students/
│   │       │       ├── sync/
│   │       │       └── users/
│   │       └── resources/
│   │           ├── application.yml
│   │           ├── application-prod.yml
│   │           └── db/migration/
│   ├── pom.xml
│   └── seed-data.sql
├── frontend/               # React frontend application
│   ├── src/
│   │   ├── components/
│   │   ├── hooks/
│   │   ├── pages/
│   │   ├── services/
│   │   ├── sync/
│   │   └── routes/
│   ├── public/
│   ├── package.json
│   ├── vite.config.ts
│   └── tailwind.config.js
├── docs/                   # Documentation
└── README.md               # This file
```

## Getting Started

### Prerequisites

- Java 21
- Node.js 18+ LTS
- MySQL 8.0+
- Maven 3.8+

### Backend Setup

1. **Clone the repository**
   ```bash
   git clone https://github.com/quelemine/Salvation-In-Christ-School-System.git
   cd Salvation-In-Christ-School-System/backend
   ```

2. **Configure database**
   ```bash
   # Create database
   mysql -u root -p
   CREATE DATABASE sicmss_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```

3. **Configure application**
   ```bash
   # Copy example configuration
   cp .env.example .env
   
   # Edit .env with your database credentials
   DB_HOST=localhost
   DB_PORT=3306
   DB_NAME=sicmss_db
   DB_USERNAME=your_username
   DB_PASSWORD=your_password
   JWT_SECRET=your_256_bit_secret
   ```

4. **Run migrations**
   ```bash
   # The application will auto-migrate on startup with ddl-auto=update
   # Or run manually:
   mysql -u your_username -p sicmss_db < src/main/resources/db/migration/V1__add_sync_support.sql
   ```

5. **Build and run**
   ```bash
   mvn clean install
   mvn spring-boot:run
   ```

   The backend will start on `http://localhost:8081/api/v1`

### Frontend Setup

1. **Navigate to frontend directory**
   ```bash
   cd frontend
   ```

2. **Install dependencies**
   ```bash
   npm install
   ```

3. **Configure environment**
   ```bash
   # Copy example configuration
   cp .env.example .env
   
   # Edit .env with your API URL
   VITE_API_BASE_URL=http://localhost:8081/api/v1
   ```

4. **Run development server**
   ```bash
   npm run dev
   ```

   The frontend will start on `http://localhost:3002`

## Production Deployment

For production deployment, refer to the comprehensive deployment documentation:

- **[PRODUCTION_DEPLOYMENT_GUIDE.md](PRODUCTION_DEPLOYMENT_GUIDE.md)** - Step-by-step deployment instructions
- **[INFRASTRUCTURE_REQUIREMENTS.md](INFRASTRUCTURE_REQUIREMENTS.md)** - Infrastructure specifications
- **[INFRASTRUCTURE_TEAM_HANDOFF.md](INFRASTRUCTURE_TEAM_HANDOFF.md)** - Infrastructure team handoff document

### Production Build

**Backend:**
```bash
cd backend
mvn clean package -DskipTests
# Output: backend/target/sicmss-backend-1.0.0.jar
```

**Frontend:**
```bash
cd frontend
npm run build
# Output: frontend/dist/
```

## Environment Variables

### Backend
- `DB_HOST` - Database host
- `DB_PORT` - Database port (default: 3306)
- `DB_NAME` - Database name
- `DB_USERNAME` - Database username
- `DB_PASSWORD` - Database password
- `JWT_SECRET` - JWT secret key (256 bits)
- `SERVER_PORT` - Server port (default: 8080)
- `LOG_PATH` - Log file path
- `CORS_ALLOWED_ORIGINS` - Allowed CORS origins

### Frontend
- `VITE_API_BASE_URL` - Backend API URL
- `VITE_OFFLINE_SYNC_ENABLED` - Enable offline sync (true/false)
- `VITE_APP_NAME` - Application name
- `VITE_APP_VERSION` - Application version
- `VITE_ENVIRONMENT` - Environment (development/production)

## Documentation

### Implementation Reports
- [ATTENDANCE_OFFLINE_IMPLEMENTATION_REPORT.md](ATTENDANCE_OFFLINE_IMPLEMENTATION_REPORT.md) - Module 1 details
- [GRADES_OFFLINE_IMPLEMENTATION_REPORT.md](GRADES_OFFLINE_IMPLEMENTATION_REPORT.md) - Module 2 details
- [FINANCE_OFFLINE_IMPLEMENTATION_REPORT.md](FINANCE_OFFLINE_IMPLEMENTATION_REPORT.md) - Module 3 details
- [STUDENT_OFFLINE_CACHE_IMPLEMENTATION_REPORT.md](STUDENT_OFFLINE_CACHE_IMPLEMENTATION_REPORT.md) - Module 4 details

### Validation & Testing
- [OFFLINE_FOUNDATION_FINAL_VALIDATION_REPORT.md](OFFLINE_FOUNDATION_FINAL_VALIDATION_REPORT.md) - Validation results (42/42 tests passed)
- [SICMSS_PRODUCTION_READINESS_REPORT.md](SICMSS_PRODUCTION_READINESS_REPORT.md) - Production readiness assessment (9.5/10)

### Deployment Documentation
- [PRODUCTION_DEPLOYMENT_GUIDE.md](PRODUCTION_DEPLOYMENT_GUIDE.md) - Deployment instructions
- [INFRASTRUCTURE_REQUIREMENTS.md](INFRASTRUCTURE_REQUIREMENTS.md) - Infrastructure specifications
- [INFRASTRUCTURE_TEAM_HANDOFF.md](INFRASTRUCTURE_TEAM_HANDOFF.md) - Handoff document
- [INFRASTRUCTURE_ACCEPTANCE_TRACKING.md](INFRASTRUCTURE_ACCEPTANCE_TRACKING.md) - Acceptance tracking
- [DEPLOYMENT_EXECUTION_REQUIREMENTS.md](DEPLOYMENT_EXECUTION_REQUIREMENTS.md) - Execution requirements
- [SICMSS_GO_LIVE_REPORT.md](SICMSS_GO_LIVE_REPORT.md) - Go-live report template

### Final Documentation
- [FINAL_DELIVERY_SUMMARY.md](FINAL_DELIVERY_SUMMARY.md) - Complete delivery summary
- [SICMSS_PRODUCTION_DEPLOYMENT_REPORT.md](SICMSS_PRODUCTION_DEPLOYMENT_REPORT.md) - Deployment report

## Security

- JWT-based authentication with 15-minute access token expiration
- 7-day refresh token expiration
- Role-based access control (RBAC)
- SQL injection prevention
- XSS protection
- CSRF protection
- Input validation
- Sync endpoint protection with @PreAuthorize

**Important:** Never commit sensitive information (passwords, secrets, keys) to the repository. Use environment variables for production configuration.

## Offline Architecture

The system uses an offline-first architecture with the following components:

- **SyncQueue** - Tracks changes made offline
- **IndexedDB** - Local storage for offline data
- **ConnectionMonitor** - Monitors network status
- **SyncManager** - Orchestrates synchronization
- **Conflict Resolution** - Server-wins strategy for conflicts

### Sync States
- `PENDING_SYNC` - Change queued locally
- `SYNCING` - Currently synchronizing
- `SYNCED` - Successfully synchronized
- `FAILED` - Synchronization failed
- `REQUIRES_APPROVAL` - Needs backend approval (Finance)
- `CONFLICT` - Version conflict detected

## Known Limitations

1. **IndexedDB Encryption** - Local storage not encrypted (deferred for post-deployment)
2. **Permission Filtering** - Full role-based filtering partially implemented
3. **Incremental Sync** - Full sync each time (optimization deferred)

See [SICMSS_PRODUCTION_READINESS_REPORT.md](SICMSS_PRODUCTION_READINESS_REPORT.md) for details.

## Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add some amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## License

This project is proprietary software for Salvation In Christ Mission School.

## Support

For deployment support, refer to the infrastructure team handoff documentation.

---

**Version:** 1.0
**Last Updated:** August 17, 2026
**Production Readiness:** 9.5/10 - Approved for Deployment
