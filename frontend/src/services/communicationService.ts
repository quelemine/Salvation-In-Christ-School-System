import apiClient from './api'
import type {
  AnnouncementCreate,
  AnnouncementUpdate,
  MessageCreate,
  NotificationCreate,
  TargetAudience,
  Priority,
  AnnouncementStatus,
  NotificationType,
} from '../types/communication'

// Announcement API
export const announcementService = {
  getAllAnnouncements: async (params?: any) => {
    const response = await apiClient.get('/announcements', { params })
    return response.data.data
  },

  getAnnouncementById: async (id: string) => {
    const response = await apiClient.get(`/announcements/${id}`)
    return response.data.data
  },

  createAnnouncement: async (data: AnnouncementCreate) => {
    const response = await apiClient.post('/announcements', data)
    return response.data.data
  },

  updateAnnouncement: async (id: string, data: AnnouncementUpdate) => {
    const response = await apiClient.put(`/announcements/${id}`, data)
    return response.data.data
  },

  deleteAnnouncement: async (id: string) => {
    const response = await apiClient.delete(`/announcements/${id}`)
    return response.data.data
  },

  getAnnouncementsByStatus: async (status: AnnouncementStatus, params?: any) => {
    const response = await apiClient.get(`/announcements/status/${status}`, { params })
    return response.data.data
  },

  getAnnouncementsByAudience: async (audience: TargetAudience, params?: any) => {
    const response = await apiClient.get(`/announcements/audience/${audience}`, { params })
    return response.data.data
  },

  getAnnouncementsByPriority: async (priority: Priority, params?: any) => {
    const response = await apiClient.get(`/announcements/priority/${priority}`, { params })
    return response.data.data
  },

  getActiveAnnouncements: async (params?: any) => {
    const response = await apiClient.get('/announcements/active', { params })
    return response.data.data
  },

  getAnnouncementsByCreatedBy: async (userId: string, params?: any) => {
    const response = await apiClient.get(`/announcements/created-by/${userId}`, { params })
    return response.data.data
  },

  searchAnnouncements: async (keyword: string, params?: any) => {
    const response = await apiClient.get('/announcements/search', { params: { ...params, keyword } })
    return response.data.data
  },
}

// Message API
export const messageService = {
  getInbox: async (params?: any) => {
    const response = await apiClient.get('/messages/inbox', { params })
    return response.data.data
  },

  getSent: async (params?: any) => {
    const response = await apiClient.get('/messages/sent', { params })
    return response.data.data
  },

  getUnread: async (params?: any) => {
    const response = await apiClient.get('/messages/unread', { params })
    return response.data.data
  },

  getMessageById: async (id: string) => {
    const response = await apiClient.get(`/messages/${id}`)
    return response.data.data
  },

  createMessage: async (data: MessageCreate) => {
    const response = await apiClient.post('/messages', data)
    return response.data.data
  },

  markAsRead: async (id: string) => {
    const response = await apiClient.put(`/messages/${id}/read`)
    return response.data.data
  },

  deleteMessage: async (id: string) => {
    const response = await apiClient.delete(`/messages/${id}`)
    return response.data.data
  },

  getUnreadCount: async () => {
    const response = await apiClient.get('/messages/unread/count')
    return response.data.data
  },

  searchInbox: async (keyword: string, params?: any) => {
    const response = await apiClient.get('/messages/inbox/search', { params: { keyword, ...params } })
    return response.data.data
  },

  getConversation: async (otherUserId: string) => {
    const response = await apiClient.get('/messages/conversation', { params: { otherUserId } })
    return response.data.data
  },
}

// Notification API
export const notificationService = {
  getNotifications: async (params?: any) => {
    const response = await apiClient.get('/notifications', { params })
    return response.data.data
  },

  getUnreadNotifications: async (params?: any) => {
    const response = await apiClient.get('/notifications/unread', { params })
    return response.data.data
  },

  getNotificationById: async (id: string) => {
    const response = await apiClient.get(`/notifications/${id}`)
    return response.data.data
  },

  createNotification: async (data: NotificationCreate) => {
    const response = await apiClient.post('/notifications', data)
    return response.data.data
  },

  markAsRead: async (id: string) => {
    const response = await apiClient.put(`/notifications/${id}/read`)
    return response.data.data
  },

  markAllAsRead: async () => {
    const response = await apiClient.put('/notifications/read-all')
    return response.data.data
  },

  deleteNotification: async (id: string) => {
    const response = await apiClient.delete(`/notifications/${id}`)
    return response.data.data
  },

  getUnreadCount: async () => {
    const response = await apiClient.get('/notifications/unread/count')
    return response.data.data
  },

  getNotificationsByType: async (type: NotificationType, params?: any) => {
    const response = await apiClient.get(`/notifications/type/${type}`, { params })
    return response.data.data
  },

  searchNotifications: async (keyword: string, params?: any) => {
    const response = await apiClient.get('/notifications/search', { params: { keyword, ...params } })
    return response.data.data
  },

  getRecentUnread: async () => {
    const response = await apiClient.get('/notifications/recent-unread')
    return response.data.data
  },
}

export default {
  announcement: announcementService,
  message: messageService,
  notification: notificationService,
}
