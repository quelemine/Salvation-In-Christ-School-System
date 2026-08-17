import { useState, useEffect, useCallback } from 'react'
import { indexedDBManager } from '../sync/IndexedDBManager'
import { syncManager } from '../sync/SyncManager'
import { connectionMonitor } from '../sync/ConnectionMonitor'
import apiClient from '../services/api'
import { v4 as uuidv4 } from 'uuid'

/**
 * Hook for offline finance operations.
 * Handles both online and offline payment draft creation with automatic synchronization.
 * Finance requires stricter controls - offline payments are drafts until validated by backend.
 */

export interface PaymentRecord {
  id?: string
  studentId: string
  invoiceId: string | null
  studentFeeId: string | null
  amount: number
  currencyId: string
  currencyCode: string
  currencySymbol: string
  paymentDate: string
  paymentMethod: 'CASH' | 'BANK_TRANSFER' | 'MOBILE_MONEY' | 'CARD' | 'CHEQUE'
  referenceNumber: string | null
  provider: string | null
  mobileNumber: string | null
  bankName: string | null
  accountName: string | null
  terminalId: string | null
  cardLastFour: string | null
  clientTransactionId: string | null
  receivedById: string | null
  receivedByName: string | null
  notes: string | null
  paymentStatus: 'PAID' | 'REVERSED' | 'PENDING'
  receiptId: string | null
  receiptNumber: string | null
  syncVersion: number
  lastSyncedAt: string | null
  syncSource: 'SERVER' | 'CLIENT'
  createdAt: string
  updatedAt: string
  deletedAt: string | null
  pendingSync?: boolean
  requiresApproval?: boolean
}

export interface FinanceStats {
  totalCollected: number
  pendingPayments: number
  syncedPayments: number
  failedPayments: number
}

export function useFinanceOffline() {
  const [isOnline, setIsOnline] = useState(true)
  const [isSyncing, setIsSyncing] = useState(false)
  const [pendingSyncCount, setPendingSyncCount] = useState(0)
  const [lastSyncTime, setLastSyncTime] = useState<string | null>(null)

  // Initialize IndexedDB and monitor connection
  useEffect(() => {
    const initDB = async () => {
      try {
        await indexedDBManager.initialize()
        console.log('[useFinanceOffline] IndexedDB initialized')
      } catch (error) {
        console.error('[useFinanceOffline] Failed to initialize IndexedDB:', error)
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
        const paymentsPending = pendingItems.filter(item => item.entityType === 'PAYMENT')
        setPendingSyncCount(paymentsPending.length)
      } catch (error) {
        console.error('[useFinanceOffline] Failed to get pending count:', error)
      }
    }

    updatePendingCount()
    const interval = setInterval(updatePendingCount, 5000) // Update every 5 seconds

    return () => clearInterval(interval)
  }, [])

  /**
   * Create payment draft (works both online and offline)
   * IMPORTANT: Offline payments are drafts until validated by backend
   */
  const createPaymentDraft = useCallback(async (
    studentId: string,
    amount: number,
    currencyId: string,
    paymentMethod: 'CASH' | 'BANK_TRANSFER' | 'MOBILE_MONEY' | 'CARD' | 'CHEQUE',
    paymentDate: string,
    invoiceId: string | null = null,
    studentFeeId: string | null = null,
    referenceNumber: string | null = null,
    receivedById: string | null = null,
    notes: string | null = null
  ): Promise<{ success: boolean; error?: string; pendingSync?: boolean; requiresApproval?: boolean }> => {
    try {
      const paymentId = uuidv4()
      const now = new Date().toISOString()
      
      // Generate unique client transaction ID for offline payments
      const clientTransactionId = `OFFLINE-${paymentId}-${Date.now()}`
      
      const paymentRecord: PaymentRecord = {
        id: paymentId,
        studentId,
        invoiceId,
        studentFeeId,
        amount,
        currencyId,
        currencyCode: '', // Will be filled from server response
        currencySymbol: '', // Will be filled from server response
        paymentDate,
        paymentMethod,
        referenceNumber: referenceNumber || clientTransactionId,
        provider: null,
        mobileNumber: null,
        bankName: null,
        accountName: null,
        terminalId: null,
        cardLastFour: null,
        clientTransactionId,
        receivedById,
        receivedByName: '',
        notes,
        paymentStatus: 'PENDING', // Draft status until validated
        receiptId: null,
        receiptNumber: null,
        syncVersion: 1,
        lastSyncedAt: null,
        syncSource: 'CLIENT',
        createdAt: now,
        updatedAt: now,
        deletedAt: null,
        pendingSync: true,
        requiresApproval: true // Finance requires backend validation
      }

      if (isOnline) {
        // Try to save to server first
        try {
          const response = await apiClient.post('/finance/payments', {
            studentId,
            invoiceId,
            studentFeeId,
            amount,
            currencyId,
            paymentDate,
            paymentMethod,
            referenceNumber: referenceNumber || clientTransactionId,
            receivedBy: receivedById,
            notes,
            syncSource: 'CLIENT'
          })

          // Save to local cache with server data
          const serverPayment = response.data.data
          await indexedDBManager.addPayment({
            ...paymentRecord,
            currencyCode: serverPayment.currencyCode || '',
            currencySymbol: serverPayment.currencySymbol || '',
            receivedByName: serverPayment.receivedByName || '',
            receiptId: serverPayment.receiptId || null,
            receiptNumber: serverPayment.receiptNumber || null,
            paymentStatus: serverPayment.paymentStatus || 'PAID',
            pendingSync: false,
            requiresApproval: false,
            lastSyncedAt: now
          } as any)

          setLastSyncTime(now)
          return { success: true, pendingSync: false, requiresApproval: false }

        } catch (serverError) {
          console.warn('[useFinanceOffline] Server save failed, saving locally as draft:', serverError)
          // Fall through to offline save
        }
      }

      // Save locally (offline or server failed) - as draft
      await indexedDBManager.addPayment(paymentRecord as any)

      // Queue for sync
      await syncManager.queueChange('PAYMENT', paymentId, 'CREATE', paymentRecord)

      return { success: true, pendingSync: true, requiresApproval: true }

    } catch (error) {
      console.error('[useFinanceOffline] Failed to create payment draft:', error)
      return { success: false, error: 'Failed to create payment draft' }
    }
  }, [isOnline])

  /**
   * Get payments by student
   */
  const getPaymentsByStudent = useCallback(async (
    studentId: string
  ): Promise<PaymentRecord[]> => {
    try {
      if (isOnline) {
        // Try to fetch from server
        try {
          const response = await apiClient.get(`/finance/payments/student/${studentId}`)
          const serverPayments = response.data.data || []

          // Cache server data locally
          for (const payment of serverPayments) {
            const localRecord: PaymentRecord = {
              id: payment.id,
              studentId: payment.studentId,
              invoiceId: payment.invoiceId || null,
              studentFeeId: payment.studentFeeId || null,
              amount: payment.amount,
              currencyId: payment.currencyId,
              currencyCode: payment.currencyCode || '',
              currencySymbol: payment.currencySymbol || '',
              paymentDate: payment.paymentDate,
              paymentMethod: payment.paymentMethod,
              referenceNumber: payment.referenceNumber || null,
              provider: null,
              mobileNumber: null,
              bankName: null,
              accountName: null,
              terminalId: null,
              cardLastFour: null,
              clientTransactionId: null,
              receivedById: payment.receivedById || null,
              receivedByName: payment.receivedByName || '',
              notes: payment.notes || null,
              paymentStatus: payment.paymentStatus || 'PAID',
              receiptId: payment.receiptId || null,
              receiptNumber: payment.receiptNumber || null,
              syncVersion: payment.syncVersion || 1,
              lastSyncedAt: payment.lastSyncedAt || null,
              syncSource: payment.syncSource || 'SERVER',
              createdAt: payment.createdAt,
              updatedAt: payment.updatedAt,
              deletedAt: null,
              pendingSync: false,
              requiresApproval: false
            }

            await indexedDBManager.addPayment(localRecord as any)
          }

          return serverPayments.map((p: any) => ({
            ...p,
            paymentStatus: p.paymentStatus as 'PAID' | 'REVERSED' | 'PENDING'
          }))
        } catch (serverError) {
          console.warn('[useFinanceOffline] Server fetch failed, using local cache:', serverError)
        }
      }

      // Fetch from local cache
      const localPayments = await indexedDBManager.getPaymentsByStudent(studentId)
      return localPayments.map((p: any) => ({
        ...p,
        paymentStatus: p.paymentStatus as 'PAID' | 'REVERSED' | 'PENDING'
      }))

    } catch (error) {
      console.error('[useFinanceOffline] Failed to get payments:', error)
      return []
    }
  }, [isOnline])

  /**
   * Get pending payment drafts
   */
  const getPendingDrafts = useCallback(async (): Promise<PaymentRecord[]> => {
    try {
      const pendingItems = await indexedDBManager.getPendingSyncItems()
      const paymentIds = pendingItems
        .filter(item => item.entityType === 'PAYMENT')
        .map(item => item.entityId)

      const drafts: PaymentRecord[] = []
      for (const id of paymentIds) {
        const payment = await indexedDBManager.getPayment(id)
        if (payment && payment.pendingSync) {
          drafts.push(payment as unknown as PaymentRecord)
        }
      }

      return drafts
    } catch (error) {
      console.error('[useFinanceOffline] Failed to get pending drafts:', error)
      return []
    }
  }, [])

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
      console.error('[useFinanceOffline] Sync failed:', error)
      return { success: false, error: 'Sync failed' }
    }
  }, [isOnline])

  return {
    isOnline,
    isSyncing,
    pendingSyncCount,
    lastSyncTime,
    createPaymentDraft,
    getPaymentsByStudent,
    getPendingDrafts,
    syncNow
  }
}
