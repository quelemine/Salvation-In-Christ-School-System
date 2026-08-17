import { useState, useEffect, useCallback } from 'react'
import { indexedDBManager } from '../sync/IndexedDBManager'
import { syncManager } from '../sync/SyncManager'
import { connectionMonitor } from '../sync/ConnectionMonitor'
import apiClient from '../services/api'
import { v4 as uuidv4 } from 'uuid'

/**
 * Hook for offline grade operations.
 * Handles both online and offline grade entry with automatic synchronization.
 */

export interface GradeRecord {
  id?: string
  assessmentId: string
  assessmentTitle: string
  assessmentType: string
  assessmentMaximumScore: string
  studentId: string
  studentFirstName: string
  studentLastName: string
  studentIdNumber: string
  score: number
  percentage: number
  gradeLetter: string
  gradePoint: number
  remarks: string
  status: 'DRAFT' | 'SUBMITTED' | 'APPROVED' | 'REJECTED'
  enteredById: string
  syncVersion: number
  lastSyncedAt: string | null
  syncSource: 'SERVER' | 'CLIENT'
  createdAt: string
  updatedAt: string
  deletedAt: string | null
  pendingSync?: boolean
}

export interface GradeStats {
  average: number
  passed: number
  failed: number
  total: number
  passRate: number
}

export function useGradesOffline() {
  const [isOnline, setIsOnline] = useState(true)
  const [isSyncing, setIsSyncing] = useState(false)
  const [pendingSyncCount, setPendingSyncCount] = useState(0)
  const [lastSyncTime, setLastSyncTime] = useState<string | null>(null)

  // Initialize IndexedDB and monitor connection
  useEffect(() => {
    const initDB = async () => {
      try {
        await indexedDBManager.initialize()
        console.log('[useGradesOffline] IndexedDB initialized')
      } catch (error) {
        console.error('[useGradesOffline] Failed to initialize IndexedDB:', error)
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
        const gradesPending = pendingItems.filter(item => item.entityType === 'GRADE')
        setPendingSyncCount(gradesPending.length)
      } catch (error) {
        console.error('[useGradesOffline] Failed to get pending count:', error)
      }
    }

    updatePendingCount()
    const interval = setInterval(updatePendingCount, 5000) // Update every 5 seconds

    return () => clearInterval(interval)
  }, [])

  /**
   * Enter grade (works both online and offline)
   */
  const enterGrade = useCallback(async (
    assessmentId: string,
    studentId: string,
    score: number,
    maximumScore: number,
    remarks: string = '',
    enteredById: string,
    assessmentTitle: string = '',
    assessmentType: string = ''
  ): Promise<{ success: boolean; error?: string; pendingSync?: boolean }> => {
    try {
      const gradeId = uuidv4()
      const now = new Date().toISOString()
      
      // Calculate percentage
      const percentage = (score / maximumScore) * 100
      
      // Calculate grade letter (simplified)
      let gradeLetter = 'F'
      if (percentage >= 90) gradeLetter = 'A'
      else if (percentage >= 80) gradeLetter = 'B'
      else if (percentage >= 70) gradeLetter = 'C'
      else if (percentage >= 60) gradeLetter = 'D'
      else if (percentage >= 50) gradeLetter = 'E'

      const gradeRecord: GradeRecord = {
        id: gradeId,
        assessmentId,
        assessmentTitle,
        assessmentType,
        assessmentMaximumScore: maximumScore.toString(),
        studentId,
        studentFirstName: '',
        studentLastName: '',
        studentIdNumber: '',
        score,
        percentage,
        gradeLetter,
        gradePoint: percentage >= 50 ? 1 : 0,
        remarks,
        status: 'DRAFT',
        enteredById,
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
          await apiClient.post('/grades', {
            assessmentId,
            studentId,
            score,
            remarks,
            status: 'DRAFT',
            enteredById,
            syncSource: 'CLIENT'
          })

          // Save to local cache
          await indexedDBManager.addGrade(gradeRecord as any)
          
          // Mark as synced
          await indexedDBManager.updateGrade(gradeId, {
            pendingSync: false,
            lastSyncedAt: now
          } as any)

          setLastSyncTime(now)
          return { success: true, pendingSync: false }

        } catch (serverError) {
          console.warn('[useGradesOffline] Server save failed, saving locally:', serverError)
          // Fall through to offline save
        }
      }

      // Save locally (offline or server failed)
      await indexedDBManager.addGrade({
        ...gradeRecord,
        lastSyncedAt: null
      } as any)

      // Queue for sync
      await syncManager.queueChange('GRADE', gradeId, 'CREATE', gradeRecord)

      return { success: true, pendingSync: true }

    } catch (error) {
      console.error('[useGradesOffline] Failed to enter grade:', error)
      return { success: false, error: 'Failed to enter grade' }
    }
  }, [isOnline])

  /**
   * Get grades by assessment
   */
  const getGradesByAssessment = useCallback(async (
    assessmentId: string
  ): Promise<GradeRecord[]> => {
    try {
      if (isOnline) {
        // Try to fetch from server
        try {
          const response = await apiClient.get(`/grades/assessment/${assessmentId}`)
          const serverGrades = response.data.data || []

          // Cache server data locally
          for (const grade of serverGrades) {
            const localRecord: GradeRecord = {
              id: grade.id,
              assessmentId: grade.assessmentId,
              assessmentTitle: grade.assessmentTitle,
              assessmentType: grade.assessmentType,
              assessmentMaximumScore: grade.assessmentMaximumScore,
              studentId: grade.studentId,
              studentFirstName: grade.studentFirstName,
              studentLastName: grade.studentLastName,
              studentIdNumber: grade.studentIdNumber,
              score: grade.score,
              percentage: grade.percentage,
              gradeLetter: grade.gradeLetter,
              gradePoint: grade.gradePoint,
              remarks: grade.remarks,
              status: grade.status,
              enteredById: grade.enteredById,
              syncVersion: grade.syncVersion || 1,
              lastSyncedAt: grade.lastSyncedAt || null,
              syncSource: grade.syncSource || 'SERVER',
              createdAt: grade.createdAt,
              updatedAt: grade.updatedAt,
              deletedAt: null,
              pendingSync: false
            }

            await indexedDBManager.addGrade(localRecord as any)
          }

          return serverGrades.map((g: any) => ({
            ...g,
            status: g.status as 'DRAFT' | 'SUBMITTED' | 'APPROVED' | 'REJECTED'
          }))
        } catch (serverError) {
          console.warn('[useGradesOffline] Server fetch failed, using local cache:', serverError)
        }
      }

      // Fetch from local cache
      const localGrades = await indexedDBManager.getGradesByAssessment(assessmentId)
      return localGrades.map((g: any) => ({
        ...g,
        status: g.status as 'DRAFT' | 'SUBMITTED' | 'APPROVED' | 'REJECTED'
      }))

    } catch (error) {
      console.error('[useGradesOffline] Failed to get grades:', error)
      return []
    }
  }, [isOnline])

  /**
   * Get grades by student
   */
  const getGradesByStudent = useCallback(async (
    studentId: string
  ): Promise<GradeRecord[]> => {
    try {
      if (isOnline) {
        // Try to fetch from server
        try {
          const response = await apiClient.get(`/grades/student/${studentId}`)
          const serverGrades = response.data.data || []

          // Cache server data locally
          for (const grade of serverGrades) {
            const localRecord: GradeRecord = {
              id: grade.id,
              assessmentId: grade.assessmentId,
              assessmentTitle: grade.assessmentTitle,
              assessmentType: grade.assessmentType,
              assessmentMaximumScore: grade.assessmentMaximumScore,
              studentId: grade.studentId,
              studentFirstName: grade.studentFirstName,
              studentLastName: grade.studentLastName,
              studentIdNumber: grade.studentIdNumber,
              score: grade.score,
              percentage: grade.percentage,
              gradeLetter: grade.gradeLetter,
              gradePoint: grade.gradePoint,
              remarks: grade.remarks,
              status: grade.status,
              enteredById: grade.enteredById,
              syncVersion: grade.syncVersion || 1,
              lastSyncedAt: grade.lastSyncedAt || null,
              syncSource: grade.syncSource || 'SERVER',
              createdAt: grade.createdAt,
              updatedAt: grade.updatedAt,
              deletedAt: null,
              pendingSync: false
            }

            await indexedDBManager.addGrade(localRecord as any)
          }

          return serverGrades.map((g: any) => ({
            ...g,
            status: g.status as 'DRAFT' | 'SUBMITTED' | 'APPROVED' | 'REJECTED'
          }))
        } catch (serverError) {
          console.warn('[useGradesOffline] Server fetch failed, using local cache:', serverError)
        }
      }

      // Fetch from local cache
      const localGrades = await indexedDBManager.getGradesByStudent(studentId)
      return localGrades.map((g: any) => ({
        ...g,
        status: g.status as 'DRAFT' | 'SUBMITTED' | 'APPROVED' | 'REJECTED'
      }))

    } catch (error) {
      console.error('[useGradesOffline] Failed to get grades:', error)
      return []
    }
  }, [isOnline])

  /**
   * Update grade status
   */
  const updateGradeStatus = useCallback(async (
    gradeId: string,
    status: 'DRAFT' | 'SUBMITTED' | 'APPROVED' | 'REJECTED'
  ): Promise<{ success: boolean; error?: string }> => {
    try {
      if (isOnline) {
        // Try to update on server
        try {
          await apiClient.put(`/grades/${gradeId}/status`, status)

          // Update local cache
          await indexedDBManager.updateGrade(gradeId, { status } as any)
          return { success: true }

        } catch (serverError) {
          console.warn('[useGradesOffline] Server update failed, updating locally:', serverError)
        }
      }

      // Update locally
      await indexedDBManager.updateGrade(gradeId, {
        status,
        updatedAt: new Date().toISOString(),
        pendingSync: true
      } as any)

      // Queue for sync
      await syncManager.queueChange('GRADE', gradeId, 'UPDATE', { status })

      return { success: true }

    } catch (error) {
      console.error('[useGradesOffline] Failed to update grade:', error)
      return { success: false, error: 'Failed to update grade' }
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
      console.error('[useGradesOffline] Sync failed:', error)
      return { success: false, error: 'Sync failed' }
    }
  }, [isOnline])

  return {
    isOnline,
    isSyncing,
    pendingSyncCount,
    lastSyncTime,
    enterGrade,
    getGradesByAssessment,
    getGradesByStudent,
    updateGradeStatus,
    syncNow
  }
}
