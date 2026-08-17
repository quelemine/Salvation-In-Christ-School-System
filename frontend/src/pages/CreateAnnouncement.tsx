import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { announcementService } from '../services/communicationService'
import { ArrowLeft, Save } from 'lucide-react'
import type { AnnouncementCreate } from '../types/communication'
import { Priority as PriorityEnum, TargetAudience as TargetAudienceEnum } from '../types/communication'

const CreateAnnouncement = () => {
  const navigate = useNavigate()
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState<string | null>(null)

  const [formData, setFormData] = useState<AnnouncementCreate>({
    title: '',
    content: '',
    targetAudience: TargetAudienceEnum.ALL,
    targetClassId: '',
    targetDepartmentId: '',
    priority: PriorityEnum.NORMAL,
    publishDate: new Date().toISOString().split('T')[0],
    expiryDate: '',
  })

  const handleChange = (e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement | HTMLSelectElement>) => {
    const { name, value } = e.target
    setFormData(prev => ({
      ...prev,
      [name]: value,
    }))
  }

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault()
    
    if (!formData.title || !formData.content) {
      setError('Please fill in all required fields')
      return
    }

    try {
      setLoading(true)
      setError(null)
      
      const dataToSubmit = {
        ...formData,
        targetClassId: formData.targetClassId || undefined,
        targetDepartmentId: formData.targetDepartmentId || undefined,
        expiryDate: formData.expiryDate || undefined,
      }
      
      await announcementService.createAnnouncement(dataToSubmit)
      navigate('/communication/announcements')
    } catch (err: any) {
      setError(err.message || 'Failed to create announcement')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="p-6">
      <div className="mb-6">
        <button
          onClick={() => navigate('/communication/announcements')}
          className="flex items-center space-x-2 text-gray-600 hover:text-gray-900 mb-4"
        >
          <ArrowLeft className="w-5 h-5" />
          <span>Back to Announcements</span>
        </button>
        <h1 className="text-2xl font-bold text-gray-900">Create Announcement</h1>
      </div>

      {error && (
        <div className="bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded-lg mb-4">
          {error}
        </div>
      )}

      <div className="bg-white rounded-lg shadow p-6">
        <form onSubmit={handleSubmit} className="space-y-6">
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-2">
              Title *
            </label>
            <input
              type="text"
              name="title"
              value={formData.title}
              onChange={handleChange}
              className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
              placeholder="Enter announcement title"
              required
            />
          </div>

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-2">
              Content *
            </label>
            <textarea
              name="content"
              value={formData.content}
              onChange={handleChange}
              rows={6}
              className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
              placeholder="Enter announcement content"
              required
            />
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-2">
                Target Audience *
              </label>
              <select
                name="targetAudience"
                value={formData.targetAudience}
                onChange={handleChange}
                className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                required
              >
                <option value={TargetAudienceEnum.ALL}>All</option>
                <option value={TargetAudienceEnum.STUDENTS}>Students</option>
                <option value={TargetAudienceEnum.PARENTS}>Parents</option>
                <option value={TargetAudienceEnum.TEACHERS}>Teachers</option>
                <option value={TargetAudienceEnum.STAFF}>Staff</option>
                <option value={TargetAudienceEnum.SPECIFIC_CLASS}>Specific Class</option>
                <option value={TargetAudienceEnum.SPECIFIC_DEPARTMENT}>Specific Department</option>
              </select>
            </div>

            <div>
              <label className="block text-sm font-medium text-gray-700 mb-2">
                Priority *
              </label>
              <select
                name="priority"
                value={formData.priority}
                onChange={handleChange}
                className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                required
              >
                <option value={PriorityEnum.LOW}>Low</option>
                <option value={PriorityEnum.NORMAL}>Normal</option>
                <option value={PriorityEnum.HIGH}>High</option>
                <option value={PriorityEnum.URGENT}>Urgent</option>
              </select>
            </div>
          </div>

          {formData.targetAudience === TargetAudienceEnum.SPECIFIC_CLASS && (
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-2">
                Target Class
              </label>
              <input
                type="text"
                name="targetClassId"
                value={formData.targetClassId}
                onChange={handleChange}
                className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                placeholder="Enter class ID"
              />
            </div>
          )}

          {formData.targetAudience === TargetAudienceEnum.SPECIFIC_DEPARTMENT && (
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-2">
                Target Department
              </label>
              <input
                type="text"
                name="targetDepartmentId"
                value={formData.targetDepartmentId}
                onChange={handleChange}
                className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                placeholder="Enter department ID"
              />
            </div>
          )}

          <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-2">
                Publish Date *
              </label>
              <input
                type="date"
                name="publishDate"
                value={formData.publishDate}
                onChange={handleChange}
                className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                required
              />
            </div>

            <div>
              <label className="block text-sm font-medium text-gray-700 mb-2">
                Expiry Date
              </label>
              <input
                type="date"
                name="expiryDate"
                value={formData.expiryDate}
                onChange={handleChange}
                className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
              />
            </div>
          </div>

          <div className="flex justify-end space-x-4">
            <button
              type="button"
              onClick={() => navigate('/communication/announcements')}
              className="px-6 py-2 border border-gray-300 rounded-lg text-gray-700 hover:bg-gray-50 transition-colors"
            >
              Cancel
            </button>
            <button
              type="submit"
              disabled={loading}
              className="flex items-center space-x-2 px-6 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition-colors disabled:opacity-50 disabled:cursor-not-allowed"
            >
              <Save className="w-5 h-5" />
              <span>{loading ? 'Creating...' : 'Create Announcement'}</span>
            </button>
          </div>
        </form>
      </div>
    </div>
  )
}

export default CreateAnnouncement
