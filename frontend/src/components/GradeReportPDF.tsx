import jsPDF from 'jspdf'
import { GraduationCap } from 'lucide-react'

interface GradeReportData {
  studentName: string
  studentId: string
  className: string
  grade: string
  department: string
  academicYear: string
  grades: {
    subject: string
    assessment: string
    score: number
    grade: string
    remarks: string
  }[]
  overallPerformance: string
  date: string
}

export const generateGradeReportPDF = (data: GradeReportData) => {
  const doc = new jsPDF()
  const pageWidth = doc.internal.pageSize.getWidth()
  const pageHeight = doc.internal.pageSize.getHeight()
  
  // Colors
  const primaryColor = [59, 130, 246] as const // Blue
  const secondaryColor = [100, 116, 139] as const // Gray
  const accentColor = [16, 185, 129] as const // Green
  
  // Header Section
  doc.setFillColor(primaryColor[0], primaryColor[1], primaryColor[2])
  doc.rect(0, 0, pageWidth, 40, 'F')
  
  // School Name
  doc.setTextColor(255, 255, 255)
  doc.setFontSize(24)
  doc.setFont('helvetica', 'bold')
  doc.text('SICMSS', pageWidth / 2, 20, { align: 'center' })
  
  doc.setFontSize(12)
  doc.setFont('helvetica', 'normal')
  doc.text('Salvation In Christ Mission School System', pageWidth / 2, 30, { align: 'center' })
  
  // Report Title
  doc.setTextColor(primaryColor[0], primaryColor[1], primaryColor[2])
  doc.setFontSize(18)
  doc.setFont('helvetica', 'bold')
  doc.text('Student Grade Report', pageWidth / 2, 55, { align: 'center' })
  
  // Student Information Section
  doc.setFillColor(248, 250, 252)
  doc.rect(15, 65, pageWidth - 30, 50, 'F')
  
  doc.setTextColor(secondaryColor[0], secondaryColor[1], secondaryColor[2])
  doc.setFontSize(10)
  doc.setFont('helvetica', 'bold')
  doc.text('STUDENT INFORMATION', 20, 75)
  
  doc.setTextColor(0, 0, 0)
  doc.setFontSize(10)
  doc.setFont('helvetica', 'normal')
  
  const studentInfo = [
    `Name: ${data.studentName}`,
    `Student ID: ${data.studentId}`,
    `Class: ${data.className}`,
    `Grade: ${data.grade}`,
    `Department: ${data.department}`,
    `Academic Year: ${data.academicYear}`
  ]
  
  studentInfo.forEach((info, index) => {
    const x = index % 2 === 0 ? 20 : pageWidth / 2 + 10
    const y = 85 + Math.floor(index / 2) * 10
    doc.text(info, x, y)
  })
  
  // Grades Table Header
  let yPos = 130
  doc.setFillColor(primaryColor[0], primaryColor[1], primaryColor[2])
  doc.rect(15, yPos, pageWidth - 30, 10, 'F')
  
  doc.setTextColor(255, 255, 255)
  doc.setFontSize(10)
  doc.setFont('helvetica', 'bold')
  doc.text('Subject', 20, yPos + 7)
  doc.text('Assessment', 70, yPos + 7)
  doc.text('Score', 130, yPos + 7)
  doc.text('Grade', 160, yPos + 7)
  doc.text('Remarks', 180, yPos + 7)
  
  // Grades Table Body
  yPos += 10
  doc.setTextColor(0, 0, 0)
  doc.setFont('helvetica', 'normal')
  
  data.grades.forEach((grade, index) => {
    if (yPos > pageHeight - 30) {
      doc.addPage()
      yPos = 20
    }
    
    const bgColor = index % 2 === 0 ? [255, 255, 255] as const : [248, 250, 252] as const
    doc.setFillColor(bgColor[0], bgColor[1], bgColor[2])
    doc.rect(15, yPos, pageWidth - 30, 10, 'F')
    
    doc.setFontSize(9)
    doc.text(grade.subject, 20, yPos + 7)
    doc.text(grade.assessment, 70, yPos + 7)
    doc.text(grade.score.toString(), 130, yPos + 7)
    doc.text(grade.grade, 160, yPos + 7)
    doc.text(grade.remarks.substring(0, 30), 180, yPos + 7)
    
    yPos += 10
  })
  
  // Overall Performance Section
  yPos += 15
  doc.setFillColor(accentColor[0], accentColor[1], accentColor[2])
  doc.rect(15, yPos, pageWidth - 30, 30, 'F')
  
  doc.setTextColor(255, 255, 255)
  doc.setFontSize(12)
  doc.setFont('helvetica', 'bold')
  doc.text('Overall Performance', 20, yPos + 10)
  
  doc.setFontSize(10)
  doc.setFont('helvetica', 'normal')
  doc.text(data.overallPerformance, 20, yPos + 22)
  
  // Footer
  doc.setTextColor(secondaryColor[0], secondaryColor[1], secondaryColor[2])
  doc.setFontSize(8)
  doc.setFont('helvetica', 'normal')
  doc.text(`Generated on: ${data.date}`, pageWidth / 2, pageHeight - 10, { align: 'center' })
  doc.text('Official Grade Report - SICMSS', pageWidth / 2, pageHeight - 5, { align: 'center' })
  
  // Save PDF
  doc.save(`GradeReport_${data.studentId}_${data.date}.pdf`)
}

interface GradeReportPDFProps {
  data: GradeReportData
  onGenerate?: () => void
}

export const GradeReportPDF = ({ data, onGenerate }: GradeReportPDFProps) => {
  const handleGeneratePDF = () => {
    generateGradeReportPDF(data)
    if (onGenerate) onGenerate()
  }
  
  return (
    <button
      onClick={handleGeneratePDF}
      className="flex items-center space-x-2 bg-blue-600 text-white px-4 py-2 rounded-lg hover:bg-blue-700 transition-colors"
    >
      <GraduationCap className="w-5 h-5" />
      <span>Download Report Card PDF</span>
    </button>
  )
}
