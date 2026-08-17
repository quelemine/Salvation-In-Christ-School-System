/**
 * Connection Monitor for offline-first functionality.
 * Monitors network connectivity and provides status updates.
 */

export type ConnectionStatus = 'ONLINE' | 'OFFLINE'
export type ConnectionQuality = 'HIGH' | 'MEDIUM' | 'LOW'

interface ConnectionConfig {
  checkInterval: number // in milliseconds
  pingUrl: string
  timeout: number // in milliseconds
}

class ConnectionMonitor {
  private status: ConnectionStatus = 'ONLINE'
  private quality: ConnectionQuality = 'HIGH'
  private listeners: Set<(status: ConnectionStatus, quality: ConnectionQuality) => void> = new Set()
  private checkInterval: NodeJS.Timeout | null = null
  private config: ConnectionConfig

  constructor(config: Partial<ConnectionConfig> = {}) {
    this.config = {
      checkInterval: 30000, // 30 seconds
      pingUrl: '/api/v1/actuator/health',
      timeout: 5000, // 5 seconds
      ...config
    }

    this.initialize()
  }

  /**
   * Initialize connection monitoring
   */
  private initialize(): void {
    if (typeof window !== 'undefined') {
      // Set initial status
      this.status = navigator.onLine ? 'ONLINE' : 'OFFLINE'
      
      // Listen for browser online/offline events
      window.addEventListener('online', () => this.handleOnline())
      window.addEventListener('offline', () => this.handleOffline())
      
      // Start periodic connection checks
      this.startPeriodicChecks()
      
      console.log('[ConnectionMonitor] Initialized with status:', this.status)
    }
  }

  /**
   * Handle online event
   */
  private handleOnline(): void {
    console.log('[ConnectionMonitor] Connection restored')
    this.status = 'ONLINE'
    this.checkQuality()
    this.notifyListeners()
  }

  /**
   * Handle offline event
   */
  private handleOffline(): void {
    console.log('[ConnectionMonitor] Connection lost')
    this.status = 'OFFLINE'
    this.quality = 'LOW'
    this.notifyListeners()
  }

  /**
   * Start periodic connection checks
   */
  private startPeriodicChecks(): void {
    this.checkInterval = setInterval(() => {
      this.checkConnection()
    }, this.config.checkInterval)
  }

  /**
   * Check connection status
   */
  private async checkConnection(): Promise<void> {
    try {
      const controller = new AbortController()
      const timeoutId = setTimeout(() => controller.abort(), this.config.timeout)
      
      const response = await fetch(this.config.pingUrl, {
        method: 'HEAD',
        signal: controller.signal,
        cache: 'no-cache'
      })
      
      clearTimeout(timeoutId)
      
      if (response.ok) {
        if (this.status === 'OFFLINE') {
          this.handleOnline()
        }
        this.checkQuality()
      } else {
        this.handleOffline()
      }
    } catch (error) {
      if (this.status === 'ONLINE') {
        this.handleOffline()
      }
    }
  }

  /**
   * Check connection quality
   */
  private async checkQuality(): Promise<void> {
    try {
      const startTime = performance.now()
      
      await fetch(this.config.pingUrl, {
        method: 'HEAD',
        cache: 'no-cache'
      })
      
      const endTime = performance.now()
      const latency = endTime - startTime
      
      if (latency < 200) {
        this.quality = 'HIGH'
      } else if (latency < 500) {
        this.quality = 'MEDIUM'
      } else {
        this.quality = 'LOW'
      }
      
      console.log(`[ConnectionMonitor] Connection quality: ${this.quality} (${latency.toFixed(0)}ms)`)
      
    } catch (error) {
      this.quality = 'LOW'
    }
  }

  /**
   * Add status listener
   */
  onStatusChange(callback: (status: ConnectionStatus, quality: ConnectionQuality) => void): () => void {
    this.listeners.add(callback)
    return () => this.listeners.delete(callback)
  }

  /**
   * Notify listeners of status change
   */
  private notifyListeners(): void {
    this.listeners.forEach(callback => callback(this.status, this.quality))
  }

  /**
   * Get current status
   */
  getStatus(): ConnectionStatus {
    return this.status
  }

  /**
   * Get current quality
   */
  getQuality(): ConnectionQuality {
    return this.quality
  }

  /**
   * Check if currently online
   */
  isOnline(): boolean {
    return this.status === 'ONLINE'
  }

  /**
   * Manually trigger connection check
   */
  async checkNow(): Promise<void> {
    await this.checkConnection()
  }

  /**
   * Stop monitoring
   */
  stop(): void {
    if (this.checkInterval) {
      clearInterval(this.checkInterval)
      this.checkInterval = null
    }
    this.listeners.clear()
    console.log('[ConnectionMonitor] Stopped')
  }

  /**
   * Restart monitoring
   */
  restart(): void {
    this.stop()
    this.initialize()
  }
}

// Export singleton instance
export const connectionMonitor = new ConnectionMonitor()
export default connectionMonitor
