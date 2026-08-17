import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { messageService } from '../services/communicationService'
import { Plus, Search, Trash2, Mail, Send, Check } from 'lucide-react'
import type { Message } from '../types/communication'

const Messages = () => {
  const navigate = useNavigate()
  const [messages, setMessages] = useState<Message[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)
  const [searchTerm, setSearchTerm] = useState('')
  const [activeTab, setActiveTab] = useState<'inbox' | 'sent'>('inbox')
  const [unreadCount, setUnreadCount] = useState(0)

  useEffect(() => {
    fetchMessages()
    fetchUnreadCount()
  }, [activeTab])

  const fetchMessages = async () => {
    try {
      setLoading(true)
      console.log('[Messages] Fetching messages for tab:', activeTab)
      const response = activeTab === 'inbox' 
        ? await messageService.getInbox()
        : await messageService.getSent()
      console.log('[Messages] Fetched data:', response)
      console.log('[Messages] Response type:', typeof response)
      console.log('[Messages] Is array:', Array.isArray(response))
      setMessages(response || [])
      setError(null)
    } catch (err: any) {
      console.error('[Messages] Fetch error:', err)
      console.error('[Messages] Error response:', err.response)
      setError(err.message || 'Failed to fetch messages')
      setMessages([])
    } finally {
      setLoading(false)
    }
  }

  const fetchUnreadCount = async () => {
    try {
      const response = await messageService.getUnreadCount()
      setUnreadCount(response || 0)
    } catch (err) {
      console.error('Failed to fetch unread count:', err)
    }
  }

  const handleDelete = async (id: string) => {
    if (!window.confirm('Are you sure you want to delete this message?')) return

    try {
      await messageService.deleteMessage(id)
      setMessages(messages.filter(m => m.id !== id))
      if (activeTab === 'inbox') {
        fetchUnreadCount()
      }
    } catch (err: any) {
      setError(err.message || 'Failed to delete message')
    }
  }

  const handleMarkAsRead = async (id: string) => {
    try {
      await messageService.markAsRead(id)
      setMessages(messages.map(m => 
        m.id === id ? { ...m, readStatus: true } : m
      ))
      fetchUnreadCount()
    } catch (err: any) {
      setError(err.message || 'Failed to mark message as read')
    }
  }

  const filteredMessages = messages.filter(message => {
    return message.subject.toLowerCase().includes(searchTerm.toLowerCase()) ||
           message.messageBody.toLowerCase().includes(searchTerm.toLowerCase())
  })

  if (loading) {
    return (
      <div className="flex items-center justify-center h-64">
        <div className="text-gray-500">Loading messages...</div>
      </div>
    )
  }

  return (
    <div className="p-6">
      <div className="flex justify-between items-center mb-6">
        <h1 className="text-2xl font-bold text-gray-900">Messages</h1>
        <button
          onClick={() => navigate('/communication/messages/compose')}
          className="flex items-center space-x-2 bg-blue-600 text-white px-4 py-2 rounded-lg hover:bg-blue-700 transition-colors"
        >
          <Plus className="w-5 h-5" />
          <span>Compose Message</span>
        </button>
      </div>

      {error && (
        <div className="bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded-lg mb-4">
          {error}
        </div>
      )}

      <div className="bg-white rounded-lg shadow">
        <div className="border-b border-gray-200">
          <div className="flex">
            <button
              onClick={() => setActiveTab('inbox')}
              className={`flex items-center space-x-2 px-6 py-4 font-medium transition-colors ${
                activeTab === 'inbox' 
                  ? 'text-blue-600 border-b-2 border-blue-600' 
                  : 'text-gray-500 hover:text-gray-700'
              }`}
            >
              <Mail className="w-5 h-5" />
              <span>Inbox</span>
              {unreadCount > 0 && (
                <span className="bg-red-500 text-white text-xs px-2 py-1 rounded-full">
                  {unreadCount}
                </span>
              )}
            </button>
            <button
              onClick={() => setActiveTab('sent')}
              className={`flex items-center space-x-2 px-6 py-4 font-medium transition-colors ${
                activeTab === 'sent' 
                  ? 'text-blue-600 border-b-2 border-blue-600' 
                  : 'text-gray-500 hover:text-gray-700'
              }`}
            >
              <Send className="w-5 h-5" />
              <span>Sent</span>
            </button>
          </div>
        </div>

        <div className="p-4 border-b border-gray-200">
          <div className="relative">
            <Search className="absolute left-3 top-1/2 transform -translate-y-1/2 text-gray-400 w-5 h-5" />
            <input
              type="text"
              placeholder="Search messages..."
              value={searchTerm}
              onChange={(e) => setSearchTerm(e.target.value)}
              className="w-full pl-10 pr-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
            />
          </div>
        </div>

        <div className="divide-y divide-gray-200">
          {filteredMessages.length === 0 ? (
            <div className="p-12 text-center text-gray-500">
              No messages found
            </div>
          ) : (
            filteredMessages.map((message) => (
              <div 
                key={message.id} 
                className={`p-4 hover:bg-gray-50 transition-colors ${
                  !message.readStatus && activeTab === 'inbox' ? 'bg-blue-50' : ''
                }`}
              >
                <div className="flex items-start justify-between">
                  <div className="flex-1 min-w-0">
                    <div className="flex items-center space-x-3 mb-1">
                      {!message.readStatus && activeTab === 'inbox' && (
                        <div className="w-2 h-2 bg-blue-600 rounded-full" />
                      )}
                      <h3 className={`text-sm font-medium truncate ${
                        !message.readStatus && activeTab === 'inbox' ? 'text-gray-900' : 'text-gray-600'
                      }`}>
                        {message.subject}
                      </h3>
                      <span className="text-xs text-gray-500">
                        {new Date(message.sentAt).toLocaleDateString()}
                      </span>
                    </div>
                    <p className="text-sm text-gray-500 truncate mb-2">
                      {message.messageBody}
                    </p>
                    <div className="flex items-center space-x-2 text-xs text-gray-500">
                      <span>
                        {activeTab === 'inbox' 
                          ? `From: ${message.senderFirstName} ${message.senderLastName}`
                          : `To: ${message.receiverFirstName} ${message.receiverLastName}`
                        }
                      </span>
                    </div>
                  </div>
                  <div className="flex items-center space-x-2 ml-4">
                    {!message.readStatus && activeTab === 'inbox' && (
                      <button
                        onClick={() => handleMarkAsRead(message.id)}
                        className="p-2 text-green-600 hover:bg-green-50 rounded-lg transition-colors"
                        title="Mark as read"
                      >
                        <Check className="w-5 h-5" />
                      </button>
                    )}
                    <button
                      onClick={() => handleDelete(message.id)}
                      className="p-2 text-red-600 hover:bg-red-50 rounded-lg transition-colors"
                      title="Delete"
                    >
                      <Trash2 className="w-5 h-5" />
                    </button>
                  </div>
                </div>
              </div>
            ))
          )}
        </div>
      </div>
    </div>
  )
}

export default Messages
