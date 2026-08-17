import apiClient from '../services/api'
import { indexedDBManager } from './IndexedDBManager'
import { v4 as uuidv4 } from 'uuid'

/**
 * Sync Manager for offline-first synchronization.
 * Handles push/pull of changes between client and server.
 */

export type SyncStatus = 'IDLE' | 'SYNCING' | 'SUCCESS' | 'ERROR'
export type ConnectionStatus = 'ONLINE' | 'OFFLINE'

interface SyncConfig {
  enabled: boolean
  autoSync: boolean
  syncInterval: number // in milliseconds
  maxRetries: number
}

class SyncManager {
  private status: SyncStatus = 'IDLE'
  private connectionStatus: ConnectionStatus = 'ONLINE'
  private config: SyncConfig
  private syncInterval: NodeJS.Timeout | null = null
  private lastSyncTimestamp: string | null = null
  private listeners: Set<(status: SyncStatus) => void> = new Set()

  constructor(config: Partial<SyncConfig> = {}) {
    this.config = {
      enabled: import.meta.env.VITE_OFFLINE_SYNC_ENABLED === 'true',
      autoSync: true,
      syncInterval: 60000, // 1 minute
      maxRetries: 3,
      ...config
    }

    this.initializeConnectionMonitoring()
  }

  /**
   * Initialize connection monitoring
   */
  private initializeConnectionMonitoring(): void {
    if (typeof window !== 'undefined') {
      this.connectionStatus = navigator.onLine ? 'ONLINE' : 'OFFLINE'
      
      window.addEventListener('online', () => {
        console.log('[SyncManager] Connection restored')
        this.connectionStatus = 'ONLINE'
        if (this.config.autoSync && this.config.enabled) {
          this.sync()
        }
      })

      window.addEventListener('offline', () => {
        console.log('[SyncManager] Connection lost')
        this.connectionStatus = 'OFFLINE'
      })
    }
  }

  /**
   * Add status listener
   */
  onStatusChange(callback: (status: SyncStatus) => void): () => void {
    this.listeners.add(callback)
    return () => this.listeners.delete(callback)
  }

  /**
   * Notify listeners of status change
   */
  private notifyListeners(): void {
    this.listeners.forEach(callback => callback(this.status))
  }

  /**
   * Get current sync status
   */
  getStatus(): SyncStatus {
    return this.status
  }

  /**
   * Get connection status
   */
  getConnectionStatus(): ConnectionStatus {
    return this.connectionStatus
  }

  /**
   * Check if sync is enabled
   */
  isEnabled(): boolean {
    return this.config.enabled
  }

  /**
   * Enable/disable sync
   */
  setEnabled(enabled: boolean): void {
    this.config.enabled = enabled
    
    if (enabled && this.config.autoSync) {
      this.startAutoSync()
    } else {
      this.stopAutoSync()
    }
  }

  /**
   * Start automatic sync
   */
  startAutoSync(): void {
    if (this.syncInterval) {
      clearInterval(this.syncInterval)
    }
    
    if (this.config.enabled && this.config.autoSync) {
      this.syncInterval = setInterval(() => {
        if (this.connectionStatus === 'ONLINE') {
          this.sync()
        }
      }, this.config.syncInterval)
      
      console.log('[SyncManager] Auto-sync started with interval:', this.config.syncInterval)
    }
  }

  /**
   * Stop automatic sync
   */
  stopAutoSync(): void {
    if (this.syncInterval) {
      clearInterval(this.syncInterval)
      this.syncInterval = null
      console.log('[SyncManager] Auto-sync stopped')
    }
  }

  /**
   * Perform full synchronization
   */
  async sync(): Promise<void> {
    if (!this.config.enabled) {
      console.log('[SyncManager] Sync is disabled')
      return
    }

    if (this.connectionStatus === 'OFFLINE') {
      console.log('[SyncManager] Cannot sync while offline')
      return
    }

    if (this.status === 'SYNCING') {
      console.log('[SyncManager] Sync already in progress')
      return
    }

    try {
      this.status = 'SYNCING'
      this.notifyListeners()
      
      console.log('[SyncManager] Starting synchronization...')
      
      // Initialize IndexedDB if not already initialized
      await indexedDBManager.initialize()
      
      // Step 1: Push pending changes to server
      await this.pushChanges()
      
      // Step 2: Pull server changes to client
      await this.pullChanges()
      
      // Step 3: Update last sync timestamp
      this.lastSyncTimestamp = new Date().toISOString()
      
      this.status = 'SUCCESS'
      this.notifyListeners()
      
      console.log('[SyncManager] Synchronization completed successfully')
      
    } catch (error) {
      console.error('[SyncManager] Synchronization failed:', error)
      this.status = 'ERROR'
      this.notifyListeners()
      throw error
    }
  }

  /**
   * Push pending changes to server
   */
  private async pushChanges(): Promise<void> {
    try {
      const pendingItems = await indexedDBManager.getPendingSyncItems()
      
      if (pendingItems.length === 0) {
        console.log('[SyncManager] No pending changes to push')
        return
      }
      
      console.log(`[SyncManager] Pushing ${pendingItems.length} pending changes`)
      
      const changes = pendingItems.map(item => ({
        entityType: item.entityType,
        entityId: item.entityId,
        action: item.actionType,
        payload: JSON.parse(item.payload),
        clientSyncVersion: 1 // Will be enhanced with actual sync version
      }))
      
      const response = await apiClient.post('/sync/push', {
        clientTimestamp: new Date().toISOString(),
        changes
      })
      
      console.log('[SyncManager] Push response:', response.data)
      
      // Update sync queue items based on response
      for (const item of pendingItems) {
        if (response.data.success) {
          await indexedDBManager.updateSyncQueueItem(item.id!, {
            syncStatus: 'COMPLETED',
            processedAt: new Date().toISOString()
          })
          
          // Remove completed items after a delay
          setTimeout(() => {
            indexedDBManager.removeSyncQueueItem(item.id!)
          }, 5000)
        }
      }
      
      console.log('[SyncManager] Push completed')
      
    } catch (error) {
      console.error('[SyncManager] Push failed:', error)
      throw error
    }
  }

  /**
   * Pull server changes to client
   */
  private async pullChanges(): Promise<void> {
    try {
      const lastSync = this.lastSyncTimestamp || new Date(0).toISOString()
      
      console.log('[SyncManager] Pulling changes since:', lastSync)
      
      const response = await apiClient.get('/sync/pull', {
        params: {
          lastSyncTimestamp: lastSync,
          entityTypes: ['ATTENDANCE', 'GRADE', 'PAYMENT', 'STUDENT'],
          clientChangesCount: 0
        }
      })
      
      console.log('[SyncManager] Pull response:', response.data)
      
      if (response.data.success && response.data.entities) {
        // Process pulled entities
        for (const [entityType, entities] of Object.entries(response.data.entities)) {
          if (Array.isArray(entities) && entities.length > 0) {
            console.log(`[SyncManager] Processing ${entities.length} ${entityType} entities`)
            // Entity-specific processing will be implemented when modules are extended
          }
        }
      }
      
      this.lastSyncTimestamp = response.data.syncTimestamp
      
      console.log('[SyncManager] Pull completed')
      
    } catch (error) {
      console.error('[SyncManager] Pull failed:', error)
      throw error
    }
  }

  /**
   * Queue a change for synchronization
   */
  async queueChange(
    entityType: string,
    entityId: string,
    actionType: 'CREATE' | 'UPDATE' | 'DELETE',
    payload: any
  ): Promise<void> {
    if (!this.config.enabled) {
      return
    }
    
    try {
      await indexedDBManager.initialize()
      
      const syncItem = {
        id: uuidv4(),
        entityType,
        entityId,
        actionType,
        payload: JSON.stringify(payload),
        syncStatus: 'PENDING' as const,
        retryCount: 0,
        errorMessage: null,
        clientTimestamp: new Date().toISOString(),
        serverTimestamp: null,
        createdBy: localStorage.getItem('userId') || 'system',
        processedAt: null,
        createdAt: new Date().toISOString(),
        updatedAt: new Date().toISOString(),
        deletedAt: null
      }
      
      await indexedDBManager.addToSyncQueue(syncItem)
      
      console.log(`[SyncManager] Queued ${actionType} for ${entityType}:${entityId}`)
      
      // Trigger sync if online
      if (this.connectionStatus === 'ONLINE' && this.config.autoSync) {
        this.sync()
      }
      
    } catch (error) {
      console.error('[SyncManager] Failed to queue change:', error)
      throw error
    }
  }

  /**
   * Get sync status from server
   */
  async getServerSyncStatus(): Promise<any> {
    try {
      const response = await apiClient.get('/sync/status')
      return response.data
    } catch (error) {
      console.error('[SyncManager] Failed to get server sync status:', error)
      throw error
    }
  }

  /**
   * Cleanup resources
   */
  destroy(): void {
    this.stopAutoSync()
    this.listeners.clear()
    console.log('[SyncManager] Destroyed')
  }
}

// Export singleton instance
export const syncManager = new SyncManager()
export default syncManager
