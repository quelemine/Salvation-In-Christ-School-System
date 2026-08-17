import { Wifi, WifiOff, RefreshCw, CheckCircle, AlertCircle } from 'lucide-react'
import { useAttendanceOffline } from '../hooks/useAttendanceOffline'

/**
 * Component to display sync status indicators for attendance operations.
 * Shows online/offline status, pending sync count, and sync activity.
 */

export function SyncStatusIndicator() {
  const { isOnline, isSyncing, pendingSyncCount, lastSyncTime, syncNow } = useAttendanceOffline()

  const handleSyncClick = async () => {
    if (isOnline && !isSyncing) {
      await syncNow()
    }
  }

  const formatLastSync = (timestamp: string | null) => {
    if (!timestamp) return 'Never'
    const date = new Date(timestamp)
    const now = new Date()
    const diffMs = now.getTime() - date.getTime()
    const diffMins = Math.floor(diffMs / 60000)
    
    if (diffMins < 1) return 'Just now'
    if (diffMins < 60) return `${diffMins}m ago`
    const diffHours = Math.floor(diffMins / 60)
    if (diffHours < 24) return `${diffHours}h ago`
    return date.toLocaleDateString()
  }

  return (
    <div className="flex items-center gap-3 bg-white dark:bg-gray-800 rounded-lg px-4 py-2 shadow-sm border border-gray-200 dark:border-gray-700">
      {/* Connection Status */}
      <div className="flex items-center gap-2">
        {isOnline ? (
          <div className="flex items-center gap-1.5 text-green-600 dark:text-green-400">
            <Wifi className="w-4 h-4" />
            <span className="text-sm font-medium">Online</span>
          </div>
        ) : (
          <div className="flex items-center gap-1.5 text-orange-600 dark:text-orange-400">
            <WifiOff className="w-4 h-4" />
            <span className="text-sm font-medium">Offline</span>
          </div>
        )}
      </div>

      {/* Divider */}
      <div className="w-px h-4 bg-gray-300 dark:bg-gray-600" />

      {/* Sync Status */}
      <div className="flex items-center gap-2">
        {isSyncing ? (
          <div className="flex items-center gap-1.5 text-blue-600 dark:text-blue-400">
            <RefreshCw className="w-4 h-4 animate-spin" />
            <span className="text-sm font-medium">Syncing...</span>
          </div>
        ) : pendingSyncCount > 0 ? (
          <div className="flex items-center gap-1.5 text-orange-600 dark:text-orange-400">
            <AlertCircle className="w-4 h-4" />
            <span className="text-sm font-medium">{pendingSyncCount} pending</span>
          </div>
        ) : (
          <div className="flex items-center gap-1.5 text-green-600 dark:text-green-400">
            <CheckCircle className="w-4 h-4" />
            <span className="text-sm font-medium">Synced</span>
          </div>
        )}
      </div>

      {/* Divider */}
      <div className="w-px h-4 bg-gray-300 dark:bg-gray-600" />

      {/* Last Sync Time */}
      <div className="text-xs text-gray-500 dark:text-gray-400">
        Last sync: {formatLastSync(lastSyncTime)}
      </div>

      {/* Manual Sync Button */}
      {isOnline && !isSyncing && (
        <button
          onClick={handleSyncClick}
          className="p-1.5 rounded-md hover:bg-gray-100 dark:hover:bg-gray-700 transition-colors"
          title="Sync now"
        >
          <RefreshCw className="w-4 h-4 text-gray-600 dark:text-gray-400" />
        </button>
      )}
    </div>
  )
}
