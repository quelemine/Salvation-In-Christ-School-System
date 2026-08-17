# SICMSS Sample Data Guide

This document provides sample data for populating the SICMSS (School Information and Content Management System) for testing and demonstration purposes.

---

## Academic Years

### Sample Academic Years

| Name | Start Date | End Date | Status |
|------|------------|----------|--------|
| 2024-2025 | 2024-09-01 | 2025-07-31 | ACTIVE |
| 2025-2026 | 2025-09-01 | 2026-07-31 | UPCOMING |
| 2023-2024 | 2023-09-01 | 2024-07-31 | INACTIVE |

### API Endpoint
```
POST /api/academic-years
```

### Request Body Example
```json
{
  "name": "2024-2025",
  "startDate": "2024-09-01",
  "endDate": "2025-07-31",
  "status": "ACTIVE"
}
```

---

## Departments

### Sample Departments

| Name | Code | Description | Status |
|------|------|-------------|--------|
| Science | SCI | Science and Technology Department | ACTIVE |
| Arts | ART | Arts and Humanities Department | ACTIVE |
| Commercial | COM | Business and Commerce Department | ACTIVE |
| Technical | TEC | Technical and Vocational Department | ACTIVE |
| General Studies | GEN | General Studies Department | ACTIVE |

### API Endpoint
```
POST /api/departments
```

### Request Body Example
```json
{
  "name": "Science",
  "code": "SCI",
  "description": "Science and Technology Department",
  "status": "ACTIVE"
}
```

---

## Classes

### Sample Classes by Department

#### Science Department (SCI)
| Name | Code | Capacity | Status |
|------|------|----------|--------|
| Grade 10 Science | G10-SCI | 40 | ACTIVE |
| Grade 11 Science | G11-SCI | 40 | ACTIVE |
| Grade 12 Science | G12-SCI | 35 | ACTIVE |

#### Arts Department (ART)
| Name | Code | Capacity | Status |
|------|------|----------|--------|
| Grade 10 Arts | G10-ART | 40 | ACTIVE |
| Grade 11 Arts | G11-ART | 40 | ACTIVE |
| Grade 12 Arts | G12-ART | 35 | ACTIVE |

#### Commercial Department (COM)
| Name | Code | Capacity | Status |
|------|------|----------|--------|
| Grade 10 Commercial | G10-COM | 40 | ACTIVE |
| Grade 11 Commercial | G11-COM | 40 | ACTIVE |
| Grade 12 Commercial | G12-COM | 35 | ACTIVE |

#### Technical Department (TEC)
| Name | Code | Capacity | Status |
|------|------|----------|--------|
| Grade 10 Technical | G10-TEC | 30 | ACTIVE |
| Grade 11 Technical | G11-TEC | 30 | ACTIVE |
| Grade 12 Technical | G12-TEC | 25 | ACTIVE |

#### General Studies Department (GEN)
| Name | Code | Capacity | Status |
|------|------|----------|--------|
| Grade 10 General | G10-GEN | 45 | ACTIVE |
| Grade 11 General | G11-GEN | 45 | ACTIVE |
| Grade 12 General | G12-GEN | 40 | ACTIVE |

### API Endpoint
```
POST /api/classes
```

### Request Body Example
```json
{
  "name": "Grade 10 Science",
  "code": "G10-SCI",
  "departmentId": "uuid-of-science-department",
  "capacity": 40,
  "status": "ACTIVE"
}
```

---

## Student Registration Sample Data

### Sample Student 1
```json
{
  "email": "john.doe@example.com",
  "firstName": "John",
  "middleName": "William",
  "lastName": "Doe",
  "phoneNumber": "+231 777 123 456",
  "dateOfBirth": "2008-05-15",
  "gender": "MALE",
  "nationality": "Liberia",
  "address": "123 Monrovia Street, Paynesville, Liberia",
  "medicalSummary": "No known allergies or medical conditions",
  "admissionDate": "2024-09-01",
  "previousSchool": "St. Mary's Catholic School",
  "departmentId": "uuid-of-science-department",
  "classId": "uuid-of-grade-10-science",
  "academicYearId": "uuid-of-2024-2025"
}
```

### Sample Student 2
```json
{
  "email": "jane.smith@example.com",
  "firstName": "Jane",
  "middleName": "Elizabeth",
  "lastName": "Smith",
  "phoneNumber": "+231 777 234 567",
  "dateOfBirth": "2008-08-20",
  "gender": "FEMALE",
  "nationality": "Nigeria",
  "address": "456 Lagos Road, Buchanan, Liberia",
  "medicalSummary": "Mild asthma - carries inhaler",
  "admissionDate": "2024-09-01",
  "previousSchool": "International School of Lagos",
  "departmentId": "uuid-of-arts-department",
  "classId": "uuid-of-grade-10-arts",
  "academicYearId": "uuid-of-2024-2025"
}
```

### Sample Student 3
```json
{
  "email": "emmanuel.kou@example.com",
  "firstName": "Emmanuel",
  "middleName": "",
  "lastName": "Kou",
  "phoneNumber": "+231 777 345 678",
  "dateOfBirth": "2007-12-10",
  "gender": "MALE",
  "nationality": "Ivory Coast",
  "address": "789 Abidjan Street, Sinkor, Liberia",
  "medicalSummary": "No known medical conditions",
  "admissionDate": "2024-09-01",
  "previousSchool": "Ecole Française d'Abidjan",
  "departmentId": "uuid-of-commercial-department",
  "classId": "uuid-of-grade-11-commercial",
  "academicYearId": "uuid-of-2024-2025"
}
```

### Sample Student 4
```json
{
  "email": "sarah.johnson@example.com",
  "firstName": "Sarah",
  "middleName": "Marie",
  "lastName": "Johnson",
  "phoneNumber": "+231 777 456 789",
  "dateOfBirth": "2007-03-25",
  "gender": "FEMALE",
  "nationality": "Ghana",
  "address": "321 Accra Highway, Gardnersville, Liberia",
  "medicalSummary": "Allergic to peanuts",
  "admissionDate": "2024-09-01",
  "previousSchool": "Ghana International School",
  "departmentId": "uuid-of-technical-department",
  "classId": "uuid-of-grade-11-technical",
  "academicYearId": "uuid-of-2024-2025"
}
```

### Sample Student 5
```json
{
  "email": "david.brown@example.com",
  "firstName": "David",
  "middleName": "James",
  "lastName": "Brown",
  "phoneNumber": "+231 777 567 890",
  "dateOfBirth": "2006-11-18",
  "gender": "MALE",
  "nationality": "Sierra Leone",
  "address": "654 Freetown Road, Congo Town, Liberia",
  "medicalSummary": "No known allergies",
  "admissionDate": "2024-09-01",
  "previousSchool": "Prince of Wales School",
  "departmentId": "uuid-of-science-department",
  "classId": "uuid-of-grade-12-science",
  "academicYearId": "uuid-of-2024-2025"
}
```

### API Endpoint
```
POST /api/students/register
```

---

## Data Creation Order

To properly set up the system with sample data, follow this order:

1. **Create Academic Years** (Required for student registration)
   - Create at least one active academic year
   - Set the current academic year as active

2. **Create Departments** (Required for classes)
   - Create all departments first
   - Note the UUIDs returned for each department

3. **Create Classes** (Required for student registration)
   - Create classes for each department
   - Use the department UUIDs from step 2
   - Note the UUIDs returned for each class

4. **Register Students** (Final step)
   - Use academic year, department, and class UUIDs
   - Register sample students using the data above

---

## Quick Setup Script

### Using cURL

#### 1. Create Academic Year
```bash
curl -X POST http://localhost:8080/api/academic-years \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -d '{
    "name": "2024-2025",
    "startDate": "2024-09-01",
    "endDate": "2025-07-31",
    "status": "ACTIVE"
  }'
```

#### 2. Create Department
```bash
curl -X POST http://localhost:8080/api/departments \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -d '{
    "name": "Science",
    "code": "SCI",
    "description": "Science and Technology Department",
    "status": "ACTIVE"
  }'
```

#### 3. Create Class
```bash
curl -X POST http://localhost:8080/api/classes \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -d '{
    "name": "Grade 10 Science",
    "code": "G10-SCI",
    "departmentId": "DEPARTMENT_UUID_HERE",
    "capacity": 40,
    "status": "ACTIVE"
  }'
```

#### 4. Register Student
```bash
curl -X POST http://localhost:8080/api/students/register \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -d '{
    "email": "john.doe@example.com",
    "firstName": "John",
    "middleName": "William",
    "lastName": "Doe",
    "phoneNumber": "+231 777 123 456",
    "dateOfBirth": "2008-05-15",
    "gender": "MALE",
    "nationality": "Liberia",
    "address": "123 Monrovia Street, Paynesville, Liberia",
    "medicalSummary": "No known allergies or medical conditions",
    "admissionDate": "2024-09-01",
    "previousSchool": "St. Mary's Catholic School",
    "departmentId": "DEPARTMENT_UUID_HERE",
    "classId": "CLASS_UUID_HERE",
    "academicYearId": "ACADEMIC_YEAR_UUID_HERE"
  }'
```

---

## Notes

- **UUIDs**: When creating departments and classes, save the returned UUIDs as they are needed for creating classes and registering students
- **Status Values**: Use `ACTIVE`, `INACTIVE`, or `UPCOMING` for status fields
- **Gender Values**: Use `MALE` or `FEMALE`
- **Date Format**: All dates should be in ISO 8601 format (YYYY-MM-DD)
- **Phone Format**: Include country code (e.g., +231 for Liberia)
- **Nationality**: Use the full country name from the searchable dropdown in the frontend

---

## Testing Checklist

After populating sample data, verify:

- [ ] Academic years are visible in the dropdown
- [ ] Departments are visible in the dropdown
- [ ] Classes load when a department is selected
- [ ] Student registration form accepts all fields
- [ ] Student appears in the student list after registration
- [ ] Student details page displays all information correctly
- [ ] Nationality displays correctly in student details

---

**Document Version**: 1.0  
**Last Updated**: August 16, 2026  
**System**: SICMSS v1.0
