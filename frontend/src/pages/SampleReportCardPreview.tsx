import SampleReportCard from '../components/SampleReportCard'

const SampleReportCardPreview = () => {
  return (
    <div className="min-h-screen bg-gray-100">
      <div className="bg-white shadow-md p-4 mb-4">
        <div className="max-w-4xl mx-auto flex items-center justify-between">
          <div>
            <h1 className="text-2xl font-bold text-gray-900">Sample Report Card Preview</h1>
            <p className="text-sm text-gray-600">Professional Student Report Card Design Mockup</p>
          </div>
          <button
            onClick={() => window.print()}
            className="bg-blue-600 text-white px-4 py-2 rounded-lg hover:bg-blue-700 transition-colors"
          >
            Print Report Card
          </button>
        </div>
      </div>
      <SampleReportCard />
    </div>
  )
}

export default SampleReportCardPreview
