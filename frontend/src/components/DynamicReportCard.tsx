import { useEffect, useState } from 'react'
import sicmssLogo from '../assets/images/sicmss_logo.jpeg'

// TypeScript interfaces for report card data
export interface StudentInfo {
  name: string
  studentId: string
  class: string
  grade: string
  department: string
  academicYear: string
  profilePicture?: string
}

export interface Grade {
  subject: string
  assessment: string
  score: number
  grade: string
  remarks: string
}

export interface OverallPerformance {
  averageScore: number
  totalSubjects: number
  classPosition: string
  teacherComment: string
}

export interface ReportMetadata {
  generatedDate: string
  reportId: string
}

export interface ReportCardData {
  studentInfo: StudentInfo
  grades: Grade[]
  overallPerformance: OverallPerformance
  metadata: ReportMetadata
}

interface DynamicReportCardProps {
  data: ReportCardData
  loading?: boolean
}

const DynamicReportCard = ({ data, loading = false }: DynamicReportCardProps) => {
  const [qrCodeUrl, setQrCodeUrl] = useState<string | null>(null)

  // QR code data
  const qrCodeData = {
    title: 'SICMSS Student Report Verification',
    student: data.studentInfo.name,
    studentId: data.studentInfo.studentId,
    academicYear: data.studentInfo.academicYear,
    reportId: data.metadata.reportId,
  }

  // Generate QR code
  useEffect(() => {
    const generateQRCode = async () => {
      try {
        // Dynamic import to avoid SSR issues
        const QRCode = (await import('qrcode')).default
        const qrData = `
SICMSS Student Report Verification
Student: ${qrCodeData.student}
Student ID: ${qrCodeData.studentId}
Academic Year: ${qrCodeData.academicYear}
Report ID: ${qrCodeData.reportId}
        `.trim()

        const url = await QRCode.toDataURL(qrData, {
          width: 200,
          margin: 2,
          color: {
            dark: '#000000',
            light: '#FFFFFF',
          },
        })
        setQrCodeUrl(url)
      } catch (error) {
        console.error('Failed to generate QR code:', error)
      }
    }

    generateQRCode()
  }, [data])

  if (loading) {
    return (
      <div className="min-h-screen bg-gray-100 flex items-center justify-center p-8">
        <div className="bg-white shadow-2xl max-w-4xl w-full p-12">
          <div className="flex items-center justify-center">
            <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600"></div>
            <span className="ml-4 text-gray-600">Loading report card...</span>
          </div>
        </div>
      </div>
    )
  }

  // Grading scale
  const gradingScale = [
    { range: '90 - 100', grade: 'A', description: 'Excellent' },
    { range: '80 - 89', grade: 'B', description: 'Very Good' },
    { range: '70 - 79', grade: 'C', description: 'Good' },
    { range: '60 - 69', grade: 'D', description: 'Satisfactory' },
    { range: '0 - 59', grade: 'F', description: 'Fail' },
  ]

  return (
    <div className="min-h-screen bg-gray-100 flex items-center justify-center p-8">
      <div id="report-card-content" className="bg-white shadow-2xl max-w-4xl w-full" style={{ fontFamily: 'Inter, system-ui, sans-serif' }}>
        {/* Header Section */}
        <div className="bg-gradient-to-r from-blue-600 to-purple-600 text-white p-6">
          <div className="flex items-center justify-between">
            <div className="flex items-center space-x-4">
              <img 
                src={sicmssLogo} 
                alt="SICMSS Logo" 
                className="w-20 h-20 object-contain bg-white rounded-lg p-1"
              />
              <div>
                <h1 className="text-2xl font-bold">Salvation In Christ Mission School System</h1>
                <p className="text-sm text-blue-100 mt-1">123 Education Street, Lagos, Nigeria</p>
                <p className="text-sm text-blue-100">Phone: +234 123 456 7890 | Email: info@sicmss.com</p>
              </div>
            </div>
            <div className="text-right">
              <p className="text-lg font-semibold">STUDENT GRADE REPORT</p>
              <p className="text-sm text-blue-100">Academic Year: {data.studentInfo.academicYear}</p>
            </div>
          </div>
        </div>

        {/* Student Information Section */}
        <div className="p-6 border-b-2 border-gray-200">
          <div className="flex items-start space-x-6">
            <div className="w-32 h-32 bg-blue-100 rounded-lg flex items-center justify-center flex-shrink-0 border-2 border-blue-300">
              {data.studentInfo.profilePicture ? (
                <img src={data.studentInfo.profilePicture} alt="Profile" className="w-full h-full rounded-lg object-cover" />
              ) : (
                <div className="text-center">
                  <div className="text-3xl font-bold text-blue-600">
                    {data.studentInfo.name.split(' ').map(n => n[0]).join('')}
                  </div>
                  <p className="text-xs text-blue-400 mt-1">Photo</p>
                </div>
              )}
            </div>
            <div className="flex-1 grid grid-cols-2 gap-4">
              <div>
                <p className="text-xs text-gray-500 uppercase tracking-wide">Student Name</p>
                <p className="text-lg font-semibold text-gray-900">{data.studentInfo.name}</p>
              </div>
              <div>
                <p className="text-xs text-gray-500 uppercase tracking-wide">Student ID</p>
                <p className="text-lg font-semibold text-gray-900">{data.studentInfo.studentId}</p>
              </div>
              <div>
                <p className="text-xs text-gray-500 uppercase tracking-wide">Class</p>
                <p className="text-lg font-semibold text-gray-900">{data.studentInfo.class}</p>
              </div>
              <div>
                <p className="text-xs text-gray-500 uppercase tracking-wide">Grade</p>
                <p className="text-lg font-semibold text-gray-900">{data.studentInfo.grade}</p>
              </div>
              <div>
                <p className="text-xs text-gray-500 uppercase tracking-wide">Department</p>
                <p className="text-lg font-semibold text-gray-900">{data.studentInfo.department}</p>
              </div>
              <div>
                <p className="text-xs text-gray-500 uppercase tracking-wide">Academic Year</p>
                <p className="text-lg font-semibold text-gray-900">{data.studentInfo.academicYear}</p>
              </div>
            </div>
          </div>
        </div>

        {/* Academic Performance Table */}
        <div className="p-6">
          <h2 className="text-xl font-bold text-gray-900 mb-4 border-b-2 border-blue-600 pb-2">Academic Performance</h2>
          <div className="overflow-x-auto">
            <table className="w-full border-collapse">
              <thead>
                <tr className="bg-blue-600 text-white">
                  <th className="border border-blue-700 px-4 py-3 text-left font-semibold">Subject</th>
                  <th className="border border-blue-700 px-4 py-3 text-left font-semibold">Assessment</th>
                  <th className="border border-blue-700 px-4 py-3 text-center font-semibold">Score</th>
                  <th className="border border-blue-700 px-4 py-3 text-center font-semibold">Grade</th>
                  <th className="border border-blue-700 px-4 py-3 text-left font-semibold">Remarks</th>
                </tr>
              </thead>
              <tbody>
                {data.grades.map((grade, index) => (
                  <tr key={index} className={index % 2 === 0 ? 'bg-white' : 'bg-gray-50'}>
                    <td className="border border-gray-300 px-4 py-3 font-medium">{grade.subject}</td>
                    <td className="border border-gray-300 px-4 py-3 text-gray-600">{grade.assessment}</td>
                    <td className="border border-gray-300 px-4 py-3 text-center font-semibold">{grade.score}%</td>
                    <td className="border border-gray-300 px-4 py-3 text-center">
                      <span className={`inline-block px-3 py-1 rounded-full text-sm font-semibold ${
                        grade.grade === 'A' ? 'bg-green-100 text-green-800' :
                        grade.grade === 'B' ? 'bg-blue-100 text-blue-800' :
                        grade.grade === 'C' ? 'bg-yellow-100 text-yellow-800' :
                        grade.grade === 'D' ? 'bg-orange-100 text-orange-800' :
                        'bg-red-100 text-red-800'
                      }`}>
                        {grade.grade}
                      </span>
                    </td>
                    <td className="border border-gray-300 px-4 py-3 text-gray-600 text-sm">{grade.remarks}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>

        {/* Overall Performance Section */}
        <div className="p-6 bg-gradient-to-r from-blue-50 to-purple-50 border-t-2 border-gray-200">
          <h2 className="text-xl font-bold text-gray-900 mb-4">Overall Performance</h2>
          <div className="grid grid-cols-4 gap-4 mb-4">
            <div className="bg-white rounded-lg p-4 shadow-sm">
              <p className="text-xs text-gray-500 uppercase tracking-wide">Average Score</p>
              <p className="text-2xl font-bold text-blue-600">{data.overallPerformance.averageScore}%</p>
            </div>
            <div className="bg-white rounded-lg p-4 shadow-sm">
              <p className="text-xs text-gray-500 uppercase tracking-wide">Total Subjects</p>
              <p className="text-2xl font-bold text-purple-600">{data.overallPerformance.totalSubjects}</p>
            </div>
            <div className="bg-white rounded-lg p-4 shadow-sm">
              <p className="text-xs text-gray-500 uppercase tracking-wide">Class Position</p>
              <p className="text-2xl font-bold text-green-600">{data.overallPerformance.classPosition}</p>
            </div>
            <div className="bg-white rounded-lg p-4 shadow-sm">
              <p className="text-xs text-gray-500 uppercase tracking-wide">Performance</p>
              <p className="text-lg font-bold text-orange-600">
                {data.overallPerformance.averageScore >= 90 ? 'Excellent' :
                 data.overallPerformance.averageScore >= 80 ? 'Very Good' :
                 data.overallPerformance.averageScore >= 70 ? 'Good' :
                 data.overallPerformance.averageScore >= 60 ? 'Satisfactory' : 'Needs Improvement'}
              </p>
            </div>
          </div>
          <div className="bg-white rounded-lg p-4 shadow-sm">
            <p className="text-xs text-gray-500 uppercase tracking-wide mb-1">Teacher Comment</p>
            <p className="text-gray-700 italic">"{data.overallPerformance.teacherComment}"</p>
          </div>
        </div>

        {/* Grading Scale Section */}
        <div className="p-6 border-t-2 border-gray-200">
          <h2 className="text-xl font-bold text-gray-900 mb-4 border-b-2 border-blue-600 pb-2">Grading Scale</h2>
          <div className="grid grid-cols-5 gap-2">
            {gradingScale.map((scale, index) => (
              <div key={index} className="bg-gray-50 rounded-lg p-3 text-center border border-gray-200">
                <p className="text-xs text-gray-500">{scale.range}</p>
                <p className="text-2xl font-bold text-blue-600">{scale.grade}</p>
                <p className="text-xs text-gray-600">{scale.description}</p>
              </div>
            ))}
          </div>
        </div>

        {/* Signature and QR Code Section */}
        <div className="p-6 border-t-2 border-gray-200">
          <div className="grid grid-cols-2 gap-8">
            {/* Signatures */}
            <div>
              <h2 className="text-xl font-bold text-gray-900 mb-4 border-b-2 border-blue-600 pb-2">Signatures</h2>
              <div className="space-y-6">
                <div>
                  <p className="text-sm text-gray-600 mb-2">Class Teacher Signature:</p>
                  <div className="border-b-2 border-gray-400 w-64"></div>
                </div>
                <div>
                  <p className="text-sm text-gray-600 mb-2">Principal Signature:</p>
                  <div className="border-b-2 border-gray-400 w-64"></div>
                </div>
                <div>
                  <p className="text-sm text-gray-600 mb-2">Date:</p>
                  <div className="border-b-2 border-gray-400 w-64"></div>
                </div>
              </div>
            </div>

            {/* QR Code */}
            <div>
              <h2 className="text-xl font-bold text-gray-900 mb-4 border-b-2 border-blue-600 pb-2">Report Verification</h2>
              <div className="bg-white border-2 border-gray-200 rounded-lg p-4">
                <div className="w-40 h-40 bg-gray-100 rounded-lg flex items-center justify-center mb-3 mx-auto">
                  {qrCodeUrl ? (
                    <img src={qrCodeUrl} alt="QR Code" className="w-full h-full rounded-lg" />
                  ) : (
                    <div className="text-center">
                      <div className="text-4xl mb-2">📱</div>
                      <p className="text-xs text-gray-500">Loading QR...</p>
                    </div>
                  )}
                </div>
                <div className="text-xs text-gray-600 space-y-1">
                  <p className="font-semibold text-blue-600">{qrCodeData.title}</p>
                  <p>Student: {qrCodeData.student}</p>
                  <p>ID: {qrCodeData.studentId}</p>
                  <p>Year: {qrCodeData.academicYear}</p>
                  <p>Report: {qrCodeData.reportId}</p>
                </div>
              </div>
            </div>
          </div>
        </div>

        {/* Footer */}
        <div className="bg-gradient-to-r from-blue-600 to-purple-600 text-white p-4">
          <div className="flex items-center justify-between">
            <div>
              <p className="text-sm font-semibold">This is an official academic document of SICMSS</p>
              <p className="text-xs text-blue-100">Salvation In Christ Mission School System</p>
            </div>
            <div className="text-right text-xs text-blue-100">
              <p>Generated: {data.metadata.generatedDate}</p>
              <p>Report ID: {data.metadata.reportId}</p>
            </div>
          </div>
        </div>
      </div>
    </div>
  )
}

export default DynamicReportCard
