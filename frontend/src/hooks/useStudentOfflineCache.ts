import { useState, useEffect, useCallback } from 'react'
import { indexedDBManager } from '../sync/IndexedDBManager'
import { connectionMonitor } from '../sync/ConnectionMonitor'
import apiClient from '../services/api'

/**
 * Hook for read-only student offline caching.
 * Provides offline access to student profiles with cache expiration and cleanup.
 * This is READ-ONLY - no offline creation, editing, or deletion of student records.
 */

export interface StudentRecord {
  id?: string
  studentId: string
  admissionNumber: string
  firstName: string
  middleName: string
  lastName: string
  gender: 'MALE' | 'FEMALE'
  dateOfBirth: string
  nationality: string
  profileImage: string | null
  address: string | null
  medicalSummary: string | null
  admissionDate: string
  previousSchool: string | null
  studentStatus: 'ACTIVE' | 'INACTIVE' | 'GRADUATED' | 'SUSPENDED' | 'WITHDRAWN'
  userId: string | null
  
  // Current class information
  currentClassId: string | null
  currentClassName: string | null
  currentClassCode: string | null
  currentAcademicYearId: string | null
  currentAcademicYearName: string | null
  currentDepartmentId: string | null
  currentDepartmentName: string | null
  currentDepartmentCode: string | null
  
  // Sync fields
  syncVersion: number
  lastSyncedAt: string | null
  syncSource: 'SERVER' | 'CLIENT'
  createdAt: string
  updatedAt: string
  deletedAt: string | null
  cachedAt: string // When this record was cached locally
}

export interface CacheStatus {
  isOnline: boolean
  lastSyncTime: string | null
  cacheSize: number
  cacheExpiry: string | null
  isExpired: boolean
}

const CACHE_EXPIRY_HOURS = 24 // Cache expires after 24 hours

export function useStudentOfflineCache() {
  const [isOnline, setIsOnline] = useState(true)
  const [cacheStatus, setCacheStatus] = useState<CacheStatus>({
    isOnline: true,
    lastSyncTime: null,
    cacheSize: 0,
    cacheExpiry: null,
    isExpired: false
  })

  // Initialize IndexedDB and monitor connection
  useEffect(() => {
    const initDB = async () => {
      try {
        await indexedDBManager.initialize()
        console.log('[useStudentOfflineCache] IndexedDB initialized')
        await updateCacheStatus()
      } catch (error) {
        console.error('[useStudentOfflineCache] Failed to initialize IndexedDB:', error)
      }
    }

    initDB()

    // Monitor connection status
    const unsubscribe = connectionMonitor.onStatusChange((status) => {
      setIsOnline(status === 'ONLINE')
      setCacheStatus(prev => ({ ...prev, isOnline: status === 'ONLINE' }))
      
      if (status === 'ONLINE') {
        // Auto-sync when connection is restored
        syncStudentCache()
      }
    })

    return () => {
      unsubscribe()
    }
  }, [])

  /**
   * Update cache status information
   */
  const updateCacheStatus = useCallback(async () => {
    try {
      const students = await indexedDBManager.getAllStudents()
      const now = new Date()
      
      // Find most recent sync time
      let lastSync: string | null = null
      for (const student of students) {
        if (student.lastSyncedAt && (!lastSync || new Date(student.lastSyncedAt) > new Date(lastSync))) {
          lastSync = student.lastSyncedAt
        }
      }

      // Calculate cache expiry
      const cacheExpiry = lastSync 
        ? new Date(new Date(lastSync).getTime() + CACHE_EXPIRY_HOURS * 60 * 60 * 1000).toISOString()
        : null
      const isExpired = cacheExpiry ? now > new Date(cacheExpiry) : true

      setCacheStatus({
        isOnline,
        lastSyncTime: lastSync,
        cacheSize: students.length,
        cacheExpiry,
        isExpired
      })
    } catch (error) {
      console.error('[useStudentOfflineCache] Failed to update cache status:', error)
    }
  }, [isOnline])

  /**
   * Sync student cache from server
   * Downloads student data for offline access
   */
  const syncStudentCache = useCallback(async (): Promise<{ success: boolean; error?: string; count?: number }> => {
    if (!isOnline) {
      return { success: false, error: 'Cannot sync while offline' }
    }

    try {
      const response = await apiClient.get('/students/cache/sync', {
        params: { page: 0, size: 1000 } // Fetch up to 1000 students
      })

      const students = response.data.data.content || []
      const now = new Date().toISOString()

      // Cache each student locally
      for (const student of students) {
        const studentRecord: StudentRecord = {
          id: student.id,
          studentId: student.studentId,
          admissionNumber: student.admissionNumber,
          firstName: student.firstName,
          middleName: student.middleName || '',
          lastName: student.lastName,
          gender: student.gender,
          dateOfBirth: student.dateOfBirth,
          nationality: student.nationality || '',
          profileImage: student.profileImage || null,
          address: student.address || null,
          medicalSummary: student.medicalSummary || null,
          admissionDate: student.admissionDate,
          previousSchool: student.previousSchool || null,
          studentStatus: student.studentStatus,
          userId: student.userId || null,
          currentClassId: student.currentClassId || null,
          currentClassName: student.currentClassName || null,
          currentClassCode: student.currentClassCode || null,
          currentAcademicYearId: student.currentAcademicYearId || null,
          currentAcademicYearName: student.currentAcademicYearName || null,
          currentDepartmentId: student.currentDepartmentId || null,
          currentDepartmentName: student.currentDepartmentName || null,
          currentDepartmentCode: student.currentDepartmentCode || null,
          syncVersion: student.syncVersion || 1,
          lastSyncedAt: student.lastSyncedAt || now,
          syncSource: student.syncSource || 'SERVER',
          createdAt: student.createdAt,
          updatedAt: student.updatedAt,
          deletedAt: null,
          cachedAt: now
        }

        await indexedDBManager.addStudent(studentRecord as any)
      }

      await updateCacheStatus()
      console.log(`[useStudentOfflineCache] Synced ${students.length} students`)
      
      return { success: true, count: students.length }
    } catch (error) {
      console.error('[useStudentOfflineCache] Failed to sync student cache:', error)
      return { success: false, error: 'Failed to sync student cache' }
    }
  }, [isOnline, updateCacheStatus])

  /**
   * Get student by ID (from cache or server)
   */
  const getStudentById = useCallback(async (id: string): Promise<StudentRecord | null> => {
    try {
      // Try local cache first
      const localStudent = await indexedDBManager.getStudent(id)
      if (localStudent) {
        return localStudent as unknown as StudentRecord
      }

      // If online and not in cache, fetch from server
      if (isOnline) {
        try {
          const response = await apiClient.get(`/students/${id}`)
          const student = response.data.data
          
          const studentRecord: StudentRecord = {
            id: student.id,
            studentId: student.studentId,
            admissionNumber: student.admissionNumber,
            firstName: student.firstName,
            middleName: student.middleName || '',
            lastName: student.lastName,
            gender: student.gender,
            dateOfBirth: student.dateOfBirth,
            nationality: student.nationality || '',
            profileImage: student.profileImage || null,
            address: student.address || null,
            medicalSummary: student.medicalSummary || null,
            admissionDate: student.admissionDate,
            previousSchool: student.previousSchool || null,
            studentStatus: student.studentStatus,
            userId: student.userId || null,
            currentClassId: student.currentClassId || null,
            currentClassName: student.currentClassName || null,
            currentClassCode: student.currentClassCode || null,
            currentAcademicYearId: student.currentAcademicYearId || null,
            currentAcademicYearName: student.currentAcademicYearName || null,
            currentDepartmentId: student.currentDepartmentId || null,
            currentDepartmentName: student.currentDepartmentName || null,
            currentDepartmentCode: student.currentDepartmentCode || null,
            syncVersion: student.syncVersion || 1,
            lastSyncedAt: student.lastSyncedAt || null,
            syncSource: student.syncSource || 'SERVER',
            createdAt: student.createdAt,
            updatedAt: student.updatedAt,
            deletedAt: null,
            cachedAt: new Date().toISOString()
          }

          await indexedDBManager.addStudent(studentRecord as any)
          return studentRecord
        } catch (serverError) {
          console.warn('[useStudentOfflineCache] Server fetch failed:', serverError)
        }
      }

      return null
    } catch (error) {
      console.error('[useStudentOfflineCache] Failed to get student:', error)
      return null
    }
  }, [isOnline])

  /**
   * Search students by name
   */
  const searchStudents = useCallback(async (query: string): Promise<StudentRecord[]> => {
    try {
      const allStudents = await indexedDBManager.getAllStudents()
      const lowerQuery = query.toLowerCase()
      
      return allStudents
        .filter((student: any) => {
          const fullName = `${student.firstName} ${student.lastName}`.toLowerCase()
          const studentId = student.studentId?.toLowerCase() || ''
          return fullName.includes(lowerQuery) || studentId.includes(lowerQuery)
        })
        .map((student: any) => student as unknown as StudentRecord)
    } catch (error) {
      console.error('[useStudentOfflineCache] Failed to search students:', error)
      return []
    }
  }, [])

  /**
   * Get all cached students
   */
  const getAllCachedStudents = useCallback(async (): Promise<StudentRecord[]> => {
    try {
      const students = await indexedDBManager.getAllStudents()
      return students.map((s: any) => s as unknown as StudentRecord)
    } catch (error) {
      console.error('[useStudentOfflineCache] Failed to get cached students:', error)
      return []
    }
  }, [])

  /**
   * Clear student cache (for logout or manual cleanup)
   */
  const clearCache = useCallback(async (): Promise<{ success: boolean; error?: string }> => {
    try {
      await indexedDBManager.clearAll()
      await updateCacheStatus()
      console.log('[useStudentOfflineCache] Student cache cleared')
      return { success: true }
    } catch (error) {
      console.error('[useStudentOfflineCache] Failed to clear cache:', error)
      return { success: false, error: 'Failed to clear cache' }
    }
  }, [updateCacheStatus])

  /**
   * Check if cache is expired
   */
  const isCacheExpired = useCallback((): boolean => {
    return cacheStatus.isExpired
  }, [cacheStatus.isExpired])

  return {
    cacheStatus,
    syncStudentCache,
    getStudentById,
    searchStudents,
    getAllCachedStudents,
    clearCache,
    isCacheExpired
  }
}
