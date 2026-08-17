# SICMSS - Project Folder Structure

## Complete Directory Structure

```
SICMSS/
├── docs/                           # Documentation
│   ├── 01_REQUIREMENTS.md
│   ├── 02_SYSTEM_ARCHITECTURE.md
│   ├── 03_DATABASE_ARCHITECTURE.md
│   ├── 04_FOLDER_STRUCTURE.md
│   ├── 05_DEVELOPMENT_ROADMAP.md
│   ├── 06_TECHNOLOGY_STACK.md
│   ├── API_DOCUMENTATION.md
│   ├── DEPLOYMENT_GUIDE.md
│   └── CONTRIBUTING_GUIDE.md
│
├── backend/                        # NestJS Backend Application
│   ├── src/
│   │   ├── main.ts                # Application entry point
│   │   ├── app.module.ts          # Root module
│   │   │
│   │   ├── common/                # Shared utilities and services
│   │   │   ├── decorators/        # Custom decorators
│   │   │   ├── dto/               # Common DTOs
│   │   │   ├── filters/           # Exception filters
│   │   │   ├── guards/            # Auth guards
│   │   │   ├── interceptors/      # Interceptors
│   │   │   ├── middlewares/       # Custom middlewares
│   │   │   ├── pipes/             # Validation pipes
│   │   │   └── utils/             # Utility functions
│   │   │
│   │   ├── config/                # Configuration management
│   │   │   ├── config.module.ts
│   │   │   ├── database.config.ts
│   │   │   ├── jwt.config.ts
│   │   │   ├── redis.config.ts
│   │   │   └── email.config.ts
│   │   │
│   │   ├── auth/                  # Authentication Module
│   │   │   ├── auth.module.ts
│   │   │   ├── auth.controller.ts
│   │   │   ├── auth.service.ts
│   │   │   ├── dto/
│   │   │   ├── strategies/
│   │   │   └── guards/
│   │   │
│   │   ├── users/                 # Users Module
│   │   │   ├── users.module.ts
│   │   │   ├── users.controller.ts
│   │   │   ├── users.service.ts
│   │   │   ├── entities/
│   │   │   └── dto/
│   │   │
│   │   ├── students/              # Student Module
│   │   │   ├── students.module.ts
│   │   │   ├── students.controller.ts
│   │   │   ├── students.service.ts
│   │   │   ├── entities/
│   │   │   ├── dto/
│   │   │   └── sub-modules/
│   │   │       ├── enrollment/
│   │   │       ├── documents/
│   │   │       └── discipline/
│   │   │
│   │   ├── academic/              # Academic Module
│   │   │   ├── academic.module.ts
│   │   │   ├── academic.controller.ts
│   │   │   ├── academic.service.ts
│   │   │   ├── entities/
│   │   │   ├── dto/
│   │   │   └── sub-modules/
│   │   │       ├── classes/
│   │   │       ├── sections/
│   │   │       ├── subjects/
│   │   │       ├── grades/
│   │   │       ├── exams/
│   │   │       └── attendance/
│   │   │
│   │   ├── staff/                 # Staff Module
│   │   │   ├── staff.module.ts
│   │   │   ├── staff.controller.ts
│   │   │   ├── staff.service.ts
│   │   │   ├── entities/
│   │   │   ├── dto/
│   │   │   └── sub-modules/
│   │   │       ├── teachers/
│   │   │       ├── attendance/
│   │   │       ├── leave/
│   │   │       └── payroll/
│   │   │
│   │   ├── fees/                  # Fee Module
│   │   │   ├── fees.module.ts
│   │   │   ├── fees.controller.ts
│   │   │   ├── fees.service.ts
│   │   │   ├── entities/
│   │   │   ├── dto/
│   │   │   └── sub-modules/
│   │   │       ├── structure/
│   │   │       ├── payments/
│   │   │       └── invoices/
│   │   │
│   │   ├── library/               # Library Module
│   │   │   ├── library.module.ts
│   │   │   ├── library.controller.ts
│   │   │   ├── library.service.ts
│   │   │   ├── entities/
│   │   │   ├── dto/
│   │   │   └── sub-modules/
│   │   │       ├── books/
│   │   │       ├── members/
│   │   │       └── borrowings/
│   │   │
│   │   ├── transport/             # Transport Module
│   │   │   ├── transport.module.ts
│   │   │   ├── transport.controller.ts
│   │   │   ├── transport.service.ts
│   │   │   ├── entities/
│   │   │   ├── dto/
│   │   │   └── sub-modules/
│   │   │       ├── vehicles/
│   │   │       ├── drivers/
│   │   │       ├── routes/
│   │   │       └── assignments/
│   │   │
│   │   ├── inventory/             # Inventory Module
│   │   │   ├── inventory.module.ts
│   │   │   ├── inventory.controller.ts
│   │   │   ├── inventory.service.ts
│   │   │   ├── entities/
│   │   │   ├── dto/
│   │   │   └── sub-modules/
│   │   │       ├── items/
│   │   │       └── stock/
│   │   │
│   │   ├── communication/         # Communication Module
│   │   │   ├── communication.module.ts
│   │   │   ├── communication.controller.ts
│   │   │   ├── communication.service.ts
│   │   │   ├── entities/
│   │   │   ├── dto/
│   │   │   └── sub-modules/
│   │   │       ├── announcements/
│   │   │       ├── messages/
│   │   │       └── notifications/
│   │   │
│   │   ├── reporting/             # Reporting Module
│   │   │   ├── reporting.module.ts
│   │   │   ├── reporting.controller.ts
│   │   │   ├── reporting.service.ts
│   │   │   ├── dto/
│   │   │   └── templates/
│   │   │
│   │   ├── school/                # School Configuration Module
│   │   │   ├── school.module.ts
│   │   │   ├── school.controller.ts
│   │   │   ├── school.service.ts
│   │   │   ├── entities/
│   │   │   └── dto/
│   │   │
│   │   └── audit/                 # Audit Logging Module
│   │       ├── audit.module.ts
│   │       ├── audit.service.ts
│   │       └── entities/
│   │
│   ├── prisma/                    # Prisma ORM
│   │   ├── schema.prisma          # Database schema
│   │   ├── seed.ts                # Database seeding
│   │   └── migrations/            # Migration files
│   │
│   ├── test/                      # Backend tests
│   │   ├── unit/
│   │   ├── integration/
│   │   └── e2e/
│   │
│   ├── .env.example              # Environment variables template
│   ├── .env.development          # Development environment
│   ├── .env.production           # Production environment
│   ├── nest-cli.json             # NestJS CLI config
│   ├── tsconfig.json             # TypeScript config
│   ├── tsconfig.build.json       # Build TypeScript config
│   ├── package.json              # Dependencies
│   ├── Dockerfile                # Docker image
│   └── docker-compose.yml        # Docker compose config
│
├── frontend/                      # React Frontend Application
│   ├── public/                   # Static assets
│   │   ├── favicon.ico
│   │   ├── logo.svg
│   │   └── robots.txt
│   │
│   ├── src/
│   │   ├── main.tsx              # Application entry
│   │   ├── App.tsx               # Root component
│   │   ├── index.css            # Global styles
│   │   │
│   │   ├── assets/               # Images, fonts, icons
│   │   │   ├── images/
│   │   │   ├── fonts/
│   │   │   └── icons/
│   │   │
│   │   ├── components/           # Reusable components
│   │   │   ├── ui/              # shadcn/ui components
│   │   │   ├── common/          # Common components
│   │   │   │   ├── Button.tsx
│   │   │   │   ├── Input.tsx
│   │   │   │   ├── Card.tsx
│   │   │   │   ├── Modal.tsx
│   │   │   │   ├── Table.tsx
│   │   │   │   ├── Dropdown.tsx
│   │   │   │   └── ...
│   │   │   ├── layout/          # Layout components
│   │   │   │   ├── Header.tsx
│   │   │   │   ├── Sidebar.tsx
│   │   │   │   ├── Footer.tsx
│   │   │   │   └── Layout.tsx
│   │   │   └── forms/           # Form components
│   │   │       ├── FormField.tsx
│   │   │       ├── Select.tsx
│   │   │       ├── DatePicker.tsx
│   │   │       └── ...
│   │   │
│   │   ├── pages/               # Page components
│   │   │   ├── auth/            # Authentication pages
│   │   │   │   ├── Login.tsx
│   │   │   │   ├── Register.tsx
│   │   │   │   ├── ForgotPassword.tsx
│   │   │   │   └── ResetPassword.tsx
│   │   │   │
│   │   │   ├── dashboard/       # Dashboard pages
│   │   │   │   ├── AdminDashboard.tsx
│   │   │   │   ├── TeacherDashboard.tsx
│   │   │   │   ├── ParentDashboard.tsx
│   │   │   │   └── StudentDashboard.tsx
│   │   │   │
│   │   │   ├── students/        # Student management pages
│   │   │   │   ├── StudentList.tsx
│   │   │   │   ├── StudentDetails.tsx
│   │   │   │   ├── StudentForm.tsx
│   │   │   │   └── StudentProfile.tsx
│   │   │   │
│   │   │   ├── academic/        # Academic management pages
│   │   │   │   ├── ClassList.tsx
│   │   │   │   ├── SubjectList.tsx
│   │   │   │   ├── GradeBook.tsx
│   │   │   │   ├── Attendance.tsx
│   │   │   │   └── ReportCards.tsx
│   │   │   │
│   │   │   ├── staff/           # Staff management pages
│   │   │   │   ├── StaffList.tsx
│   │   │   │   ├── StaffDetails.tsx
│   │   │   │   ├── StaffForm.tsx
│   │   │   │   ├── Payroll.tsx
│   │   │   │   └── LeaveManagement.tsx
│   │   │   │
│   │   │   ├── fees/            # Fee management pages
│   │   │   │   ├── FeeStructure.tsx
│   │   │   │   ├── FeeCollection.tsx
│   │   │   │   ├── FeeReports.tsx
│   │   │   │   └── PaymentHistory.tsx
│   │   │   │
│   │   │   ├── library/         # Library management pages
│   │   │   │   ├── BookCatalog.tsx
│   │   │   │   ├── BookIssue.tsx
│   │   │   │   ├── BookReturn.tsx
│   │   │   │   └── MemberManagement.tsx
│   │   │   │
│   │   │   ├── transport/       # Transport management pages
│   │   │   │   ├── VehicleList.tsx
│   │   │   │   ├── RouteList.tsx
│   │   │   │   ├── DriverList.tsx
│   │   │   │   └── TransportAssignment.tsx
│   │   │   │
│   │   │   ├── inventory/       # Inventory management pages
│   │   │   │   ├── ItemList.tsx
│   │   │   │   ├── StockMovement.tsx
│   │   │   │   └── PurchaseOrders.tsx
│   │   │   │
│   │   │   ├── communication/   # Communication pages
│   │   │   │   ├── Announcements.tsx
│   │   │   │   ├── Messages.tsx
│   │   │   │   └── Notifications.tsx
│   │   │   │
│   │   │   ├── reports/         # Reporting pages
│   │   │   │   ├── ReportBuilder.tsx
│   │   │   │   ├── StudentReports.tsx
│   │   │   │   ├── FinancialReports.tsx
│   │   │   │   └── CustomReports.tsx
│   │   │   │
│   │   │   ├── settings/        # Settings pages
│   │   │   │   ├── SchoolSettings.tsx
│   │   │   │   ├── UserManagement.tsx
│   │   │   │   ├── RolePermissions.tsx
│   │   │   │   └── SystemSettings.tsx
│   │   │   │
│   │   │   └── errors/          # Error pages
│   │   │       ├── NotFound.tsx
│   │   │       ├── Unauthorized.tsx
│   │   │       └── ServerError.tsx
│   │   │
│   │   ├── hooks/               # Custom React hooks
│   │   │   ├── useAuth.ts
│   │   │   ├── useApi.ts
│   │   │   ├── usePagination.ts
│   │   │   ├── useLocalStorage.ts
│   │   │   └── ...
│   │   │
│   │   ├── services/            # API services
│   │   │   ├── api.ts           # Axios instance
│   │   │   ├── auth.service.ts
│   │   │   ├── student.service.ts
│   │   │   ├── academic.service.ts
│   │   │   ├── staff.service.ts
│   │   │   ├── fee.service.ts
│   │   │   └── ...
│   │   │
│   │   ├── store/               # Redux store
│   │   │   ├── index.ts
│   │   │   ├── store.ts
│   │   │   ├── slices/
│   │   │   │   ├── authSlice.ts
│   │   │   │   ├── userSlice.ts
│   │   │   │   ├── studentSlice.ts
│   │   │   │   └── ...
│   │   │   └── api/             # RTK Query API
│   │   │       ├── apiSlice.ts
│   │   │       ├── authApi.ts
│   │   │       ├── studentApi.ts
│   │   │       └── ...
│   │   │
│   │   ├── types/               # TypeScript types
│   │   │   ├── index.ts
│   │   │   ├── auth.types.ts
│   │   │   ├── student.types.ts
│   │   │   ├── academic.types.ts
│   │   │   └── ...
│   │   │
│   │   ├── utils/               # Utility functions
│   │   │   ├── formatters.ts
│   │   │   ├── validators.ts
│   │   │   ├── constants.ts
│   │   │   └── helpers.ts
│   │   │
│   │   ├── contexts/            # React contexts
│   │   │   ├── AuthContext.tsx
│   │   │   ├── ThemeContext.tsx
│   │   │   └── ...
│   │   │
│   │   └── config/              # Configuration files
│   │       ├── api.config.ts
│   │       ├── routes.config.ts
│   │       └── constants.ts
│   │
│   ├── .env.example             # Environment variables template
│   ├── .env.development         # Development environment
│   ├── .env.production          # Production environment
│   ├── index.html               # HTML entry
│   ├── vite.config.ts           # Vite config
│   ├── tsconfig.json            # TypeScript config
│   ├── tsconfig.node.json       # Node TypeScript config
│   ├── tailwind.config.js       # TailwindCSS config
│   ├── postcss.config.js        # PostCSS config
│   ├── package.json             # Dependencies
│   ├── Dockerfile               # Docker image
│   └── docker-compose.yml       # Docker compose config
│
├── mobile/                       # React Native Mobile App (Future)
│   ├── src/
│   │   ├── screens/             # Screen components
│   │   ├── components/          # Reusable components
│   │   ├── navigation/          # Navigation config
│   │   ├── services/            # API services
│   │   ├── store/               # State management
│   │   ├── hooks/               # Custom hooks
│   │   ├── types/               # TypeScript types
│   │   └── utils/               # Utility functions
│   ├── android/                 # Android native code
│   ├── ios/                     # iOS native code
│   ├── package.json
│   └── tsconfig.json
│
├── shared/                       # Shared code between frontend/backend
│   ├── types/                   # Shared TypeScript types
│   ├── constants/               # Shared constants
│   ├── validations/             # Shared validation schemas
│   └── utils/                   # Shared utility functions
│
├── scripts/                      # Utility scripts
│   ├── setup.sh                 # Initial setup script
│   ├── seed-database.sh         # Database seeding script
│   ├── backup.sh                # Backup script
│   ├── deploy.sh                # Deployment script
│   └── test.sh                  # Test runner script
│
├── .github/                      # GitHub configuration
│   └── workflows/               # GitHub Actions workflows
│       ├── ci.yml              # Continuous integration
│       ├── cd.yml              # Continuous deployment
│       └── test.yml            # Testing workflow
│
├── .docker/                      # Docker configurations
│   ├── nginx.conf               # Nginx configuration
│   ├── php.ini                  # PHP config (if needed)
│   └── supervisord.conf         # Process manager config
│
├── tests/                        # E2E tests (Playwright)
│   ├── e2e/
│   │   ├── auth.spec.ts
│   │   ├── students.spec.ts
│   │   ├── academic.spec.ts
│   │   └── ...
│   ├── playwright.config.ts
│   └── package.json
│
├── .gitignore                    # Git ignore rules
├── .env.example                  # Root environment template
├── docker-compose.yml            # Root Docker compose
├── docker-compose.prod.yml       # Production Docker compose
├── README.md                     # Project README
├── LICENSE                       # License file
└── CHANGELOG.md                  # Changelog
```

## Folder Structure Explanations

### Backend Structure
- **src/main.ts**: Application entry point with NestJS bootstrap
- **src/app.module.ts**: Root module that imports all feature modules
- **src/common/**: Shared utilities, guards, interceptors, pipes used across modules
- **src/config/**: Configuration management for database, JWT, Redis, email, etc.
- **src/auth/**: Authentication and authorization logic
- **src/users/**: User management (separate from auth)
- **src/students/**: Student management with enrollment, documents, discipline
- **src/academic/**: Academic management (classes, subjects, grades, exams, attendance)
- **src/staff/**: Staff management (teachers, attendance, leave, payroll)
- **src/fees/**: Fee management (structure, payments, invoices)
- **src/library/**: Library management (books, members, borrowings)
- **src/transport/**: Transport management (vehicles, drivers, routes, assignments)
- **src/inventory/**: Inventory management (items, stock)
- **src/communication/**: Communication (announcements, messages, notifications)
- **src/reporting/**: Report generation and analytics
- **src/school/**: School configuration and settings
- **src/audit/**: Audit logging for compliance
- **prisma/**: Database schema, migrations, and seeding
- **test/**: Unit, integration, and E2E tests

### Frontend Structure
- **src/main.tsx**: React application entry point
- **src/App.tsx**: Root component with routing
- **src/components/**: Reusable UI components (shadcn/ui, common, layout, forms)
- **src/pages/**: Page components organized by feature
- **src/hooks/**: Custom React hooks for reusable logic
- **src/services/**: API service layer for backend communication
- **src/store/**: Redux store with slices and RTK Query API
- **src/types/**: TypeScript type definitions
- **src/utils/**: Utility functions and helpers
- **src/contexts/**: React contexts for global state
- **src/config/**: Configuration files

### Shared Structure
- **shared/**: Code shared between frontend and backend to avoid duplication

### Scripts Structure
- **scripts/**: Utility scripts for setup, seeding, backup, deployment, testing

### CI/CD Structure
- **.github/workflows/**: GitHub Actions for CI/CD pipelines

### Docker Structure
- **.docker/**: Docker configuration files for containers

### Tests Structure
- **tests/**: Playwright E2E tests for the frontend application
