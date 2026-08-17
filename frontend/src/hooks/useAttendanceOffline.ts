import { useState, useEffect, useCallback } from 'react'
import { indexedDBManager } from '../sync/IndexedDBManager'
import { syncManager } from '../sync/SyncManager'
import { connectionMonitor } from '../sync/ConnectionMonitor'
import apiClient from '../services/api'
import { v4 as uuidv4 } from 'uuid'

/**
 * Hook for offline attendance operations.
 * Handles both online and offline attendance marking with automatic synchronization.
 */

export interface AttendanceRecord {
  id?: string
  studentId: string
  classId: string
  attendanceDate: string
  checkInTime: string | null
  checkOutTime: string | null
  status: 'PRESENT' | 'ABSENT' | 'LATE' | 'EXCUSED' | 'HALF_DAY'
  remarks: string
  markedById: string
  syncVersion: number
  lastSyncedAt: string | null
  syncSource: 'SERVER' | 'CLIENT'
  createdAt: string
  updatedAt: string
  deletedAt: string | null
  pendingSync?: boolean
}

export interface AttendanceStats {
  present: number
  absent: number
  late: number
  excused: number
  halfDay: number
  total: number
  percentage: number
}

export function useAttendanceOffline() {
  const [isOnline, setIsOnline] = useState(true)
  const [isSyncing, setIsSyncing] = useState(false)
  const [pendingSyncCount, setPendingSyncCount] = useState(0)
  const [lastSyncTime, setLastSyncTime] = useState<string | null>(null)

  // Initialize IndexedDB and monitor connection
  useEffect(() => {
    const initDB = async () => {
      try {
        await indexedDBManager.initialize()
        console.log('[useAttendanceOffline] IndexedDB initialized')
      } catch (error) {
        console.error('[useAttendanceOffline] Failed to initialize IndexedDB:', error)
      }
    }

    initDB()

    // Monitor connection status
    const unsubscribe = connectionMonitor.onStatusChange((status) => {
      setIsOnline(status === 'ONLINE')
      if (status === 'ONLINE') {
        // Trigger sync when connection is restored
        syncManager.sync()
      }
    })

    // Monitor sync status
    const syncUnsubscribe = syncManager.onStatusChange((status) => {
      setIsSyncing(status === 'SYNCING')
    })

    return () => {
      unsubscribe()
      syncUnsubscribe()
    }
  }, [])

  // Update pending sync count periodically
  useEffect(() => {
    const updatePendingCount = async () => {
      try {
        const pendingItems = await indexedDBManager.getPendingSyncItems()
        const attendancePending = pendingItems.filter(item => item.entityType === 'ATTENDANCE')
        setPendingSyncCount(attendancePending.length)
      } catch (error) {
        console.error('[useAttendanceOffline] Failed to get pending count:', error)
      }
    }

    updatePendingCount()
    const interval = setInterval(updatePendingCount, 5000) // Update every 5 seconds

    return () => clearInterval(interval)
  }, [])

  /**
   * Mark attendance (works both online and offline)
   */
  const markAttendance = useCallback(async (
    studentId: string,
    classId: string,
    date: string,
    status: 'PRESENT' | 'ABSENT' | 'LATE' | 'EXCUSED' | 'HALF_DAY',
    remarks: string = '',
    markedById: string
  ): Promise<{ success: boolean; error?: string; pendingSync?: boolean }> => {
    try {
      const attendanceId = uuidv4()
      const now = new Date().toISOString()

      const attendanceRecord: AttendanceRecord = {
        id: attendanceId,
        studentId,
        classId,
        attendanceDate: date,
        checkInTime: status === 'PRESENT' || status === 'LATE' ? now.split('T')[1].substring(0, 5) : null,
        checkOutTime: null,
        status,
        remarks,
        markedById,
        syncVersion: 1,
        lastSyncedAt: null,
        syncSource: 'CLIENT',
        createdAt: now,
        updatedAt: now,
        deletedAt: null,
        pendingSync: true
      }

      if (isOnline) {
        // Try to save to server first
        try {
          await apiClient.post('/attendance', {
            studentId,
            classId,
            attendanceDate: date,
            status,
            remarks,
            markedById,
            syncSource: 'CLIENT'
          })

          // Save to local cache
          await indexedDBManager.addAttendance({
            ...attendanceRecord,
            lastSyncedAt: now
          })

          setLastSyncTime(now)
          return { success: true, pendingSync: false }

        } catch (serverError) {
          console.warn('[useAttendanceOffline] Server save failed, saving locally:', serverError)
          // Fall through to offline save
        }
      }

      // Save locally (offline or server failed)
      await indexedDBManager.addAttendance({
        ...attendanceRecord,
        lastSyncedAt: null
      })

      // Queue for sync
      await syncManager.queueChange('ATTENDANCE', attendanceId, 'CREATE', attendanceRecord)

      return { success: true, pendingSync: true }

    } catch (error) {
      console.error('[useAttendanceOffline] Failed to mark attendance:', error)
      return { success: false, error: 'Failed to mark attendance' }
    }
  }, [isOnline])

  /**
   * Get attendance for a class on a specific date
   */
  const getAttendanceByClassAndDate = useCallback(async (
    classId: string,
    date: string
  ): Promise<AttendanceRecord[]> => {
    try {
      if (isOnline) {
        // Try to fetch from server
        try {
          const response = await apiClient.get(`/attendance/class/${classId}/date/${date}`)
          const serverAttendance = response.data.data || []

          // Cache server data locally
          for (const attendance of serverAttendance) {
            const localRecord: AttendanceRecord = {
              id: attendance.id,
              studentId: attendance.studentId,
              classId: attendance.classId,
              attendanceDate: attendance.attendanceDate,
              checkInTime: attendance.checkInTime,
              checkOutTime: attendance.checkOutTime,
              status: attendance.status as 'PRESENT' | 'ABSENT' | 'LATE' | 'EXCUSED' | 'HALF_DAY',
              remarks: attendance.remarks,
              markedById: attendance.markedById,
              syncVersion: attendance.syncVersion || 1,
              lastSyncedAt: attendance.lastSyncedAt || null,
              syncSource: attendance.syncSource || 'SERVER',
              createdAt: attendance.createdAt,
              updatedAt: attendance.updatedAt,
              deletedAt: null,
              pendingSync: false
            }

            await indexedDBManager.addAttendance(localRecord as any)
          }

          return serverAttendance.map((a: any) => ({
            ...a,
            status: a.status as 'PRESENT' | 'ABSENT' | 'LATE' | 'EXCUSED' | 'HALF_DAY'
          }))
        } catch (serverError) {
          console.warn('[useAttendanceOffline] Server fetch failed, using local cache:', serverError)
        }
      }

      // Fetch from local cache
      const localAttendance = await indexedDBManager.getAttendanceByClass(classId, date)
      return localAttendance.map((a: any) => ({
        ...a,
        status: a.status as 'PRESENT' | 'ABSENT' | 'LATE' | 'EXCUSED' | 'HALF_DAY'
      }))

    } catch (error) {
      console.error('[useAttendanceOffline] Failed to get attendance:', error)
      return []
    }
  }, [isOnline])

  /**
   * Get attendance statistics for a class on a specific date
   */
  const getAttendanceStats = useCallback(async (
    classId: string,
    date: string
  ): Promise<AttendanceStats> => {
    try {
      const attendance = await getAttendanceByClassAndDate(classId, date)

      const stats: AttendanceStats = {
        present: attendance.filter(a => a.status === 'PRESENT').length,
        absent: attendance.filter(a => a.status === 'ABSENT').length,
        late: attendance.filter(a => a.status === 'LATE').length,
        excused: attendance.filter(a => a.status === 'EXCUSED').length,
        halfDay: attendance.filter(a => a.status === 'HALF_DAY').length,
        total: attendance.length,
        percentage: 0
      }

      stats.percentage = stats.total > 0 
        ? ((stats.present + stats.halfDay * 0.5) / stats.total) * 100 
        : 0

      return stats

    } catch (error) {
      console.error('[useAttendanceOffline] Failed to get stats:', error)
      return {
        present: 0,
        absent: 0,
        late: 0,
        excused: 0,
        halfDay: 0,
        total: 0,
        percentage: 0
      }
    }
  }, [getAttendanceByClassAndDate])

  /**
   * Update attendance record
   */
  const updateAttendance = useCallback(async (
    attendanceId: string,
    updates: Partial<AttendanceRecord>
  ): Promise<{ success: boolean; error?: string }> => {
    try {
      if (isOnline) {
        // Try to update on server
        try {
          await apiClient.put(`/attendance/${attendanceId}`, {
            ...updates,
            syncSource: 'CLIENT'
          })

          // Update local cache
          await indexedDBManager.updateAttendance(attendanceId, updates)
          return { success: true }

        } catch (serverError) {
          console.warn('[useAttendanceOffline] Server update failed, updating locally:', serverError)
        }
      }

      // Update locally
      await indexedDBManager.updateAttendance(attendanceId, {
        ...updates,
        updatedAt: new Date().toISOString(),
        pendingSync: true
      })

      // Queue for sync
      await syncManager.queueChange('ATTENDANCE', attendanceId, 'UPDATE', updates)

      return { success: true }

    } catch (error) {
      console.error('[useAttendanceOffline] Failed to update attendance:', error)
      return { success: false, error: 'Failed to update attendance' }
    }
  }, [isOnline])

  /**
   * Manually trigger synchronization
   */
  const syncNow = useCallback(async () => {
    if (!isOnline) {
      return { success: false, error: 'Cannot sync while offline' }
    }

    try {
      await syncManager.sync()
      setLastSyncTime(new Date().toISOString())
      return { success: true }
    } catch (error) {
      console.error('[useAttendanceOffline] Sync failed:', error)
      return { success: false, error: 'Sync failed' }
    }
  }, [isOnline])

  return {
    isOnline,
    isSyncing,
    pendingSyncCount,
    lastSyncTime,
    markAttendance,
    getAttendanceByClassAndDate,
    getAttendanceStats,
    updateAttendance,
    syncNow
  }
}
