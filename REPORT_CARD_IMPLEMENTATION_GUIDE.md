# SICMSS Sample Report Card - Implementation Guide

## Overview

This document provides instructions for the sample professional student report card design and how to connect it to real student data for PDF generation.

---

## Component Location

### Files Created

1. **Sample Report Card Component**
   - **Path**: `c:\Projects\SICMSS\frontend\src\components\SampleReportCard.tsx`
   - **Purpose**: Static mockup with sample data for design approval
   - **Status**: Ready for review

2. **Preview Page**
   - **Path**: `c:\Projects\SICMSS\frontend\src\pages\SampleReportCardPreview.tsx`
   - **Purpose**: Wrapper page to display the sample report card with print functionality
   - **Status**: Ready for use

3. **Route Configuration**
   - **Path**: `c:\Projects\SICMSS\frontend\src\routes\index.tsx`
   - **Route**: `/sample-report-card`
   - **Access**: Public route (no authentication required for preview)

---

## How to View the Sample Report Card

### Method 1: Direct URL
1. Start the frontend development server: `npm run dev`
2. Navigate to: `http://localhost:3001/sample-report-card`
3. The sample report card will display with static data

### Method 2: Through Application
1. Login to the application
2. Manually navigate to: `/sample-report-card`
3. The sample report card will display

### Print Functionality
- Click the "Print Report Card" button in the preview header
- The browser's print dialog will open
- Select "Save as PDF" to save the report card

---

## Design Features Implemented

### ✅ Header Section
- SICMSS logo from `assets/images/sicmss_logo.jpeg`
- School name: "Salvation In Christ Mission School System"
- School information (address, phone, email)
- Document title: "STUDENT GRADE REPORT"
- Academic year display

### ✅ Student Information Section
- Profile picture placeholder (initials when no image)
- Student name, ID, class, grade, department, academic year
- Professional layout with grid structure

### ✅ Academic Performance Table
- Subject, Assessment, Score, Grade, Remarks columns
- Color-coded grade badges (A=green, B=blue, C=yellow, etc.)
- Alternating row colors for readability
- Sample data for 8 subjects

### ✅ Overall Performance Section
- Average score display
- Total subjects count
- Class position
- Teacher comment section
- Summary cards with statistics

### ✅ Grading Scale Section
- Visual grading scale (90-100=A, 80-89=B, etc.)
- Color-coded boxes for each grade range
- Clear descriptions

### ✅ Signature Section
- Class Teacher signature line
- Principal signature line
- Date line
- Professional layout

### ✅ QR Code Section
- QR code placeholder (emoji icon for now)
- Verification data display:
  - Student name
  - Student ID
  - Academic year
  - Report ID

### ✅ Footer
- Official document text
- School name
- Generated date
- Report ID
- SICMSS branding (blue to purple gradient)

---

## SICMSS Branding Colors Used

The report card uses the official SICMSS color palette from `tailwind.config.js`:

- **Primary Blue**: `#2563eb` to `#1d4ed8` (header gradient)
- **Accent Purple**: `#a855f7` to `#9333ea` (header gradient)
- **Grade Colors**:
  - A (Excellent): Green (`#22c55e`)
  - B (Very Good): Blue (`#2563eb`)
  - C (Good): Yellow (`#eab308`)
  - D (Satisfactory): Orange (`#f97316`)
  - F (Fail): Red (`#ef4444`)

---

## Connecting to Real Student Data

### Step 1: Create Dynamic Report Card Component

Create a new component: `c:\Projects\SICMSS\frontend\src\components\DynamicReportCard.tsx`

```typescript
import sicmssLogo from '../assets/images/sicmss_logo.jpeg'

interface ReportCardProps {
  studentData: {
    name: string
    studentId: string
    class: string
    grade: string
    department: string
    academicYear: string
    profilePicture?: string
  }
  grades: Array<{
    subject: string
    assessment: string
    score: number
    grade: string
    remarks: string
  }>
  overallPerformance: {
    averageScore: number
    totalSubjects: number
    classPosition: string
    teacherComment: string
  }
  reportMetadata: {
    generatedDate: string
    reportId: string
  }
}

const DynamicReportCard = ({ studentData, grades, overallPerformance, reportMetadata }: ReportCardProps) => {
  // Use the same layout as SampleReportCard
  // Replace static data with props
  // ... implementation
}

export default DynamicReportCard
```

### Step 2: Fetch Real Data from Backend

Create API service method in `studentService.ts`:

```typescript
export const getStudentReportCard = async (studentId: string) => {
  const response = await apiClient.get(`/students/${studentId}/report-card`)
  return response.data.data
}
```

### Step 3: Backend API Endpoint

Create endpoint in `StudentController.java`:

```java
@GetMapping("/{studentId}/report-card")
@PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'TEACHER', 'STUDENT', 'PARENT')")
public ResponseEntity<ApiResponse<StudentReportCardDto>> getStudentReportCard(
    @PathVariable UUID studentId,
    @AuthenticationPrincipal User currentUser
) {
    // Fetch student data
    // Fetch grades for current academic year
    // Calculate overall performance
    // Generate report ID
    // Return complete report card data
}
```

### Step 4: Create Report Card Page

Create: `c:\Projects\SICMSS\frontend\src\pages\StudentReportCard.tsx`

```typescript
import { useEffect, useState } from 'react'
import { useParams } from 'react-router-dom'
import DynamicReportCard from '../components/DynamicReportCard'
import { studentService } from '../services/studentService'

const StudentReportCard = () => {
  const { studentId } = useParams()
  const [reportData, setReportData] = useState(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    const fetchReportData = async () => {
      try {
        const data = await studentService.getStudentReportCard(studentId)
        setReportData(data)
      } catch (error) {
        console.error('Failed to fetch report card:', error)
      } finally {
        setLoading(false)
      }
    }
    fetchReportData()
  }, [studentId])

  if (loading) return <div>Loading...</div>
  if (!reportData) return <div>Report not found</div>

  return <DynamicReportCard {...reportData} />
}

export default StudentReportCard
```

### Step 5: Add Route

Add to `routes/index.tsx`:

```typescript
{
  path: '/students/:studentId/report-card',
  element: <ProtectedRoute><StudentReportCard /></ProtectedRoute>,
}
```

---

## PDF Generation Implementation

### Option 1: Using jsPDF (Current Approach)

Update `GradeReportPDF.tsx` to use the new design:

```typescript
import jsPDF from 'jspdf'
import html2canvas from 'html2canvas'

export const generateReportCardPDF = async (elementId: string) => {
  const element = document.getElementById(elementId)
  const canvas = await html2canvas(element, {
    scale: 2, // Higher quality
    useCORS: true,
  })
  
  const imgData = canvas.toDataURL('image/png')
  const pdf = new jsPDF('p', 'mm', 'a4')
  
  const imgWidth = 210 // A4 width in mm
  const pageHeight = 297 // A4 height in mm
  const imgHeight = (canvas.height * imgWidth) / canvas.width
  
  pdf.addImage(imgData, 'PNG', 0, 0, imgWidth, imgHeight)
  pdf.save(`ReportCard_${studentId}_${date}.pdf`)
}
```

### Option 2: Using React-PDF (Recommended for Production)

Install package:
```bash
npm install @react-pdf/renderer
```

Create PDF document component:

```typescript
import { Document, Page, Text, View, Image, StyleSheet } from '@react-pdf/renderer'

const ReportCardPDF = ({ data }) => (
  <Document>
    <Page size="A4" style={styles.page}>
      {/* Header */}
      <View style={styles.header}>
        <Image src={sicmssLogo} style={styles.logo} />
        <Text style={styles.schoolName}>Salvation In Christ Mission School System</Text>
      </View>
      
      {/* Student Info */}
      <View style={styles.studentInfo}>
        <Text>Student: {data.studentData.name}</Text>
        <Text>ID: {data.studentData.studentId}</Text>
      </View>
      
      {/* Grades Table */}
      {/* ... */}
      
      {/* QR Code */}
      {/* Use qrcode library to generate QR code image */}
    </Page>
  </Document>
)

const styles = StyleSheet.create({
  page: {
    padding: 30,
    fontFamily: 'Helvetica',
  },
  header: {
    marginBottom: 20,
  },
  // ... other styles
})

export default ReportCardPDF
```

---

## QR Code Implementation

### Install QR Code Library

```bash
npm install qrcode
```

### Generate QR Code

```typescript
import QRCode from 'qrcode'

const generateQRCode = async (data: any) => {
  const qrData = `
SICMSS Student Report Verification
Student: ${data.studentData.name}
Student ID: ${data.studentData.studentId}
Academic Year: ${data.studentData.academicYear}
Report ID: ${data.reportMetadata.reportId}
  `.trim()
  
  const qrCodeUrl = await QRCode.toDataURL(qrData, {
    width: 200,
    margin: 2,
    color: {
      dark: '#000000',
      light: '#FFFFFF',
    },
  })
  
  return qrCodeUrl
}
```

### Integrate QR Code into Report Card

Replace the placeholder in `SampleReportCard.tsx`:

```typescript
const [qrCodeUrl, setQrCodeUrl] = useState<string | null>(null)

useEffect(() => {
  const generateQR = async () => {
    const url = await generateQRCode(qrCodeData)
    setQrCodeUrl(url)
  }
  generateQR()
}, [])

// In JSX:
{qrCodeUrl ? (
  <img src={qrCodeUrl} alt="QR Code" className="w-40 h-40" />
) : (
  <div className="w-40 h-40 bg-gray-100">Loading QR...</div>
)}
```

---

## Backend Data Structure

### StudentReportCardDto

Create DTO in backend:

```java
public class StudentReportCardDto {
    private StudentInfoDto studentInfo;
    private List<GradeDto> grades;
    private OverallPerformanceDto overallPerformance;
    private ReportMetadataDto metadata;
}

public class StudentInfoDto {
    private String name;
    private String studentId;
    private String className;
    private String grade;
    private String department;
    private String academicYear;
    private String profileImage;
}

public class GradeDto {
    private String subject;
    private String assessment;
    private Integer score;
    private String grade;
    private String remarks;
}

public class OverallPerformanceDto {
    private Double averageScore;
    private Integer totalSubjects;
    private String classPosition;
    private String teacherComment;
}

public class ReportMetadataDto {
    private String generatedDate;
    private String reportId;
}
```

---

## Next Steps After Design Approval

1. **Review the sample report card** at `/sample-report-card`
2. **Approve the design** (layout, colors, information placement)
3. **Implement dynamic version** following the steps above
4. **Add QR code generation** using the qrcode library
5. **Integrate PDF generation** using React-PDF or enhanced jsPDF
6. **Test with real student data** from the database
7. **Add role-based access** to report card viewing
8. **Implement download/print functionality** for students and parents

---

## Notes

- The sample report card uses static data for design approval only
- All colors match the SICMSS branding from `tailwind.config.js`
- The layout is responsive and print-friendly
- QR code is currently a placeholder (emoji icon)
- Signature lines are placeholders for manual signatures
- The design follows professional school report card standards

---

## Contact

For questions or modifications to the report card design, refer to:
- Component: `frontend/src/components/SampleReportCard.tsx`
- Preview: `frontend/src/pages/SampleReportCardPreview.tsx`
- Route: `/sample-report-card`
