import sicmssLogo from '../assets/images/sicmss_logo.jpeg'

const SampleReportCard = () => {
  // Sample student data
  const studentData = {
    name: 'Isaiah Quelemine',
    studentId: 'STU2026001',
    class: 'Grade 10A',
    grade: 'Grade 10',
    department: 'Science Department',
    academicYear: '2026/2027',
    profilePicture: null, // Would use actual profile picture
  }

  // Sample grades data
  const grades = [
    { subject: 'Mathematics', assessment: 'Final Examination', score: 88, grade: 'A', remarks: 'Excellent Performance' },
    { subject: 'English Language', assessment: 'Final Examination', score: 76, grade: 'B', remarks: 'Good Performance' },
    { subject: 'Physics', assessment: 'Final Examination', score: 82, grade: 'A', remarks: 'Very Good Understanding' },
    { subject: 'Chemistry', assessment: 'Final Examination', score: 79, grade: 'B', remarks: 'Good Effort' },
    { subject: 'Biology', assessment: 'Final Examination', score: 85, grade: 'A', remarks: 'Excellent Performance' },
    { subject: 'History', assessment: 'Final Examination', score: 74, grade: 'B', remarks: 'Good Performance' },
    { subject: 'Geography', assessment: 'Final Examination', score: 71, grade: 'C', remarks: 'Satisfactory' },
    { subject: 'Physical Education', assessment: 'Final Examination', score: 90, grade: 'A', remarks: 'Excellent Performance' },
  ]

  // Overall performance data
  const overallPerformance = {
    averageScore: 80.6,
    totalSubjects: 8,
    classPosition: '5th',
    teacherComment: 'Continue working hard and maintain your excellent effort.',
  }

  // Grading scale
  const gradingScale = [
    { range: '90 - 100', grade: 'A', description: 'Excellent' },
    { range: '80 - 89', grade: 'B', description: 'Very Good' },
    { range: '70 - 79', grade: 'C', description: 'Good' },
    { range: '60 - 69', grade: 'D', description: 'Satisfactory' },
    { range: '0 - 59', grade: 'F', description: 'Fail' },
  ]

  // QR Code data
  const qrCodeData = {
    title: 'SICMSS Student Report Verification',
    student: 'Isaiah Quelemine',
    studentId: 'STU2026001',
    academicYear: '2026/2027',
    reportId: 'REPORT-STU2026001-2026',
  }

  // Report metadata
  const reportMetadata = {
    generatedDate: new Date().toLocaleDateString('en-US', { 
      year: 'numeric', 
      month: 'long', 
      day: 'numeric' 
    }),
    reportId: 'REPORT-STU2026001-2026',
  }

  return (
    <div className="min-h-screen bg-gray-100 flex items-center justify-center p-8">
      <div className="bg-white shadow-2xl max-w-4xl w-full" style={{ fontFamily: 'Inter, system-ui, sans-serif' }}>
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
              <p className="text-sm text-blue-100">Academic Year: {studentData.academicYear}</p>
            </div>
          </div>
        </div>

        {/* Student Information Section */}
        <div className="p-6 border-b-2 border-gray-200">
          <div className="flex items-start space-x-6">
            <div className="w-32 h-32 bg-blue-100 rounded-lg flex items-center justify-center flex-shrink-0 border-2 border-blue-300">
              {studentData.profilePicture ? (
                <img src={studentData.profilePicture} alt="Profile" className="w-full h-full rounded-lg object-cover" />
              ) : (
                <div className="text-center">
                  <div className="text-3xl font-bold text-blue-600">
                    {studentData.name.split(' ').map(n => n[0]).join('')}
                  </div>
                  <p className="text-xs text-blue-400 mt-1">Photo</p>
                </div>
              )}
            </div>
            <div className="flex-1 grid grid-cols-2 gap-4">
              <div>
                <p className="text-xs text-gray-500 uppercase tracking-wide">Student Name</p>
                <p className="text-lg font-semibold text-gray-900">{studentData.name}</p>
              </div>
              <div>
                <p className="text-xs text-gray-500 uppercase tracking-wide">Student ID</p>
                <p className="text-lg font-semibold text-gray-900">{studentData.studentId}</p>
              </div>
              <div>
                <p className="text-xs text-gray-500 uppercase tracking-wide">Class</p>
                <p className="text-lg font-semibold text-gray-900">{studentData.class}</p>
              </div>
              <div>
                <p className="text-xs text-gray-500 uppercase tracking-wide">Grade</p>
                <p className="text-lg font-semibold text-gray-900">{studentData.grade}</p>
              </div>
              <div>
                <p className="text-xs text-gray-500 uppercase tracking-wide">Department</p>
                <p className="text-lg font-semibold text-gray-900">{studentData.department}</p>
              </div>
              <div>
                <p className="text-xs text-gray-500 uppercase tracking-wide">Academic Year</p>
                <p className="text-lg font-semibold text-gray-900">{studentData.academicYear}</p>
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
                {grades.map((grade, index) => (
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
              <p className="text-2xl font-bold text-blue-600">{overallPerformance.averageScore}%</p>
            </div>
            <div className="bg-white rounded-lg p-4 shadow-sm">
              <p className="text-xs text-gray-500 uppercase tracking-wide">Total Subjects</p>
              <p className="text-2xl font-bold text-purple-600">{overallPerformance.totalSubjects}</p>
            </div>
            <div className="bg-white rounded-lg p-4 shadow-sm">
              <p className="text-xs text-gray-500 uppercase tracking-wide">Class Position</p>
              <p className="text-2xl font-bold text-green-600">{overallPerformance.classPosition}</p>
            </div>
            <div className="bg-white rounded-lg p-4 shadow-sm">
              <p className="text-xs text-gray-500 uppercase tracking-wide">Performance</p>
              <p className="text-lg font-bold text-orange-600">Very Good</p>
            </div>
          </div>
          <div className="bg-white rounded-lg p-4 shadow-sm">
            <p className="text-xs text-gray-500 uppercase tracking-wide mb-1">Teacher Comment</p>
            <p className="text-gray-700 italic">"{overallPerformance.teacherComment}"</p>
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
                  {/* QR Code Placeholder - In production, use actual QR code library */}
                  <div className="text-center">
                    <div className="text-4xl mb-2">📱</div>
                    <p className="text-xs text-gray-500">QR Code</p>
                  </div>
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
              <p>Generated: {reportMetadata.generatedDate}</p>
              <p>Report ID: {reportMetadata.reportId}</p>
            </div>
          </div>
        </div>
      </div>
    </div>
  )
}

export default SampleReportCard
