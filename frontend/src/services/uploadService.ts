import apiClient from './api'

/**
 * Upload Service for handling file uploads
 * 
 * NOTE: This service expects a backend endpoint at /upload/images
 * The backend should:
 * 1. Accept multipart/form-data
 * 2. Validate file type (JPG, JPEG, PNG, WEBP)
 * 3. Validate file size (max 500KB)
 * 4. Store the file and return the URL
 * 5. Return response format: { data: { url: string } }
 */

const MAX_FILE_SIZE = 500 * 1024 // 500KB
const ALLOWED_TYPES = ['image/jpeg', 'image/jpg', 'image/png', 'image/webp']

export interface UploadResponse {
  url: string
}

export const validateImageFile = (file: File): { valid: boolean; error?: string } => {
  // Check file type
  if (!ALLOWED_TYPES.includes(file.type)) {
    return {
      valid: false,
      error: 'Invalid file type. Only JPG, JPEG, PNG, and WEBP are allowed.'
    }
  }

  // Check file size
  if (file.size > MAX_FILE_SIZE) {
    return {
      valid: false,
      error: 'Image size must not exceed 500KB'
    }
  }

  return { valid: true }
}

export const uploadImage = async (file: File): Promise<string> => {
  // Validate file before upload
  const validation = validateImageFile(file)
  if (!validation.valid) {
    throw new Error(validation.error)
  }

  const formData = new FormData()
  formData.append('file', file)

  try {
    const response = await apiClient.post<{ data?: UploadResponse; url?: string }>('/upload/images', formData, {
      headers: {
        'Content-Type': 'multipart/form-data',
      },
    })

    // Handle ApiResponse wrapper format: { success: boolean, message: string, data: { url: string } }
    if (response.data?.data?.url) {
      return response.data.data.url
    } else if (response.data?.url) {
      return response.data.url
    } else {
      throw new Error('Invalid response format from upload endpoint')
    }
  } catch (error: any) {
    console.error('[uploadService] Upload failed:', error)
    
    // Check if it's a 404 (endpoint doesn't exist)
    if (error.response?.status === 404) {
      throw new Error('Image upload endpoint not found. Backend endpoint /upload/images is required.')
    }
    
    // Check if it's a 500 (server error)
    if (error.response?.status === 500) {
      throw new Error('Server error during image upload. Please check backend logs.')
    }
    
    throw error
  }
}

export default {
  uploadImage,
  validateImageFile,
}
