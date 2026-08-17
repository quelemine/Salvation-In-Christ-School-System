import { useEffect, useState } from 'react'
import { useParams, useNavigate } from 'react-router-dom'
import { announcementService } from '../services/communicationService'
import { ArrowLeft, Edit, Trash2, Calendar, User, Tag, AlertCircle } from 'lucide-react'
import type { Announcement } from '../types/communication'
import { Priority, AnnouncementStatus } from '../types/communication'

const AnnouncementDetails = () => {
  const { id } = useParams<{ id: string }>()
  const navigate = useNavigate()
  const [announcement, setAnnouncement] = useState<Announcement | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    if (id) {
      fetchAnnouncement(id)
    }
  }, [id])

  const fetchAnnouncement = async (announcementId: string) => {
    try {
      setLoading(true)
      const response = await announcementService.getAnnouncementById(announcementId)
      setAnnouncement(response.data)
      setError(null)
    } catch (err: any) {
      setError(err.message || 'Failed to fetch announcement')
    } finally {
      setLoading(false)
    }
  }

  const handleDelete = async () => {
    if (!window.confirm('Are you sure you want to delete this announcement?')) return
    if (!id) return

    try {
      await announcementService.deleteAnnouncement(id)
      navigate('/communication/announcements')
    } catch (err: any) {
      setError(err.message || 'Failed to delete announcement')
    }
  }

  const getPriorityColor = (priority: Priority) => {
    switch (priority) {
      case Priority.URGENT: return 'bg-red-100 text-red-800 border-red-200'
      case Priority.HIGH: return 'bg-orange-100 text-orange-800 border-orange-200'
      case Priority.NORMAL: return 'bg-blue-100 text-blue-800 border-blue-200'
      case Priority.LOW: return 'bg-gray-100 text-gray-800 border-gray-200'
      default: return 'bg-gray-100 text-gray-800 border-gray-200'
    }
  }

  const getStatusColor = (status: AnnouncementStatus) => {
    switch (status) {
      case AnnouncementStatus.PUBLISHED: return 'bg-green-100 text-green-800 border-green-200'
      case AnnouncementStatus.DRAFT: return 'bg-yellow-100 text-yellow-800 border-yellow-200'
      case AnnouncementStatus.ARCHIVED: return 'bg-gray-100 text-gray-800 border-gray-200'
      default: return 'bg-gray-100 text-gray-800 border-gray-200'
    }
  }

  if (loading) {
    return (
      <div className="flex items-center justify-center h-64">
        <div className="text-gray-500">Loading announcement...</div>
      </div>
    )
  }

  if (error || !announcement) {
    return (
      <div className="p-6">
        <button
          onClick={() => navigate('/communication/announcements')}
          className="flex items-center space-x-2 text-gray-600 hover:text-gray-900 mb-4"
        >
          <ArrowLeft className="w-5 h-5" />
          <span>Back to Announcements</span>
        </button>
        <div className="bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded-lg">
          {error || 'Announcement not found'}
        </div>
      </div>
    )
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
      </div>

      <div className="bg-white rounded-lg shadow">
        <div className="p-6 border-b border-gray-200">
          <div className="flex justify-between items-start">
            <div className="flex-1">
              <h1 className="text-2xl font-bold text-gray-900 mb-2">{announcement.title}</h1>
              <div className="flex flex-wrap gap-2 mb-4">
                <span className={`px-3 py-1 rounded-full text-sm font-medium border ${getPriorityColor(announcement.priority)}`}>
                  {announcement.priority}
                </span>
                <span className={`px-3 py-1 rounded-full text-sm font-medium border ${getStatusColor(announcement.status)}`}>
                  {announcement.status}
                </span>
                <span className="px-3 py-1 rounded-full text-sm font-medium bg-purple-100 text-purple-800 border-purple-200">
                  {announcement.targetAudience}
                </span>
              </div>
            </div>
            <div className="flex space-x-2">
              <button
                onClick={() => navigate(`/communication/announcements/${announcement.id}/edit`)}
                className="p-2 text-blue-600 hover:bg-blue-50 rounded-lg transition-colors"
                title="Edit"
              >
                <Edit className="w-5 h-5" />
              </button>
              <button
                onClick={handleDelete}
                className="p-2 text-red-600 hover:bg-red-50 rounded-lg transition-colors"
                title="Delete"
              >
                <Trash2 className="w-5 h-5" />
              </button>
            </div>
          </div>
        </div>

        <div className="p-6">
          <div className="prose max-w-none mb-6">
            <div className="whitespace-pre-wrap text-gray-700">{announcement.content}</div>
          </div>

          <div className="border-t border-gray-200 pt-6 mt-6">
            <h3 className="text-sm font-medium text-gray-500 uppercase tracking-wider mb-4">Announcement Details</h3>
            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
              <div className="flex items-center space-x-3">
                <User className="w-5 h-5 text-gray-400" />
                <div>
                  <div className="text-sm text-gray-500">Created By</div>
                  <div className="text-sm font-medium text-gray-900">
                    {announcement.createdByFirstName} {announcement.createdByLastName}
                  </div>
                </div>
              </div>
              <div className="flex items-center space-x-3">
                <Calendar className="w-5 h-5 text-gray-400" />
                <div>
                  <div className="text-sm text-gray-500">Created At</div>
                  <div className="text-sm font-medium text-gray-900">
                    {new Date(announcement.createdAt).toLocaleString()}
                  </div>
                </div>
              </div>
              {announcement.publishDate && (
                <div className="flex items-center space-x-3">
                  <Calendar className="w-5 h-5 text-gray-400" />
                  <div>
                    <div className="text-sm text-gray-500">Publish Date</div>
                    <div className="text-sm font-medium text-gray-900">
                      {new Date(announcement.publishDate).toLocaleDateString()}
                    </div>
                  </div>
                </div>
              )}
              {announcement.expiryDate && (
                <div className="flex items-center space-x-3">
                  <AlertCircle className="w-5 h-5 text-gray-400" />
                  <div>
                    <div className="text-sm text-gray-500">Expiry Date</div>
                    <div className="text-sm font-medium text-gray-900">
                      {new Date(announcement.expiryDate).toLocaleDateString()}
                    </div>
                  </div>
                </div>
              )}
              {announcement.targetClassName && (
                <div className="flex items-center space-x-3">
                  <Tag className="w-5 h-5 text-gray-400" />
                  <div>
                    <div className="text-sm text-gray-500">Target Class</div>
                    <div className="text-sm font-medium text-gray-900">
                      {announcement.targetClassName}
                    </div>
                  </div>
                </div>
              )}
              {announcement.targetDepartmentName && (
                <div className="flex items-center space-x-3">
                  <Tag className="w-5 h-5 text-gray-400" />
                  <div>
                    <div className="text-sm text-gray-500">Target Department</div>
                    <div className="text-sm font-medium text-gray-900">
                      {announcement.targetDepartmentName}
                    </div>
                  </div>
                </div>
              )}
            </div>
          </div>
        </div>
      </div>
    </div>
  )
}

export default AnnouncementDetails
