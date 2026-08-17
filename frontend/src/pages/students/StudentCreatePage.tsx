import { useState, useEffect } from 'react'
import { useNavigate } from 'react-router-dom'
import type { StudentCreateRequest } from '../../types/school.types'
import { Gender } from '../../types/school.types'
import { ArrowLeft, X, Image as ImageIcon, AlertCircle, CheckCircle, Search } from 'lucide-react'
import apiClient from '../../services/api'
import { uploadImage, validateImageFile } from '../../services/uploadService'
import { studentService } from '../../services/studentService'
import { searchCountries } from '../../data/countries'

const StudentCreatePage = () => {
  const navigate = useNavigate()

  const [formData, setFormData] = useState<StudentCreateRequest & { email: string; phoneNumber: string; academicYearId?: string }>({
    firstName: '',
    middleName: '',
    lastName: '',
    gender: Gender.MALE,
    dateOfBirth: '',
    nationality: '',
    profileImage: '',
    address: '',
    medicalSummary: '',
    admissionDate: '',
    previousSchool: '',
    email: '',
    phoneNumber: '',
    classId: undefined,
    departmentId: undefined,
    academicYearId: undefined,
  })

  const [errors, setErrors] = useState<Record<string, string>>({})
  const [classes, setClasses] = useState<any[]>([])
  const [departments, setDepartments] = useState<any[]>([])
  const [academicYears, setAcademicYears] = useState<any[]>([])
  const [loadingDepartments, setLoadingDepartments] = useState(false)
  const [loadingAcademicYears, setLoadingAcademicYears] = useState(false)

  // Log state changes for debugging
  useEffect(() => {
    console.log('[StudentCreatePage] State changed - Departments:', departments.length, 'AcademicYears:', academicYears.length, 'Classes:', classes.length)
  }, [departments, academicYears, classes])
  const [isSubmitting, setIsSubmitting] = useState(false)
  const [successMessage, setSuccessMessage] = useState<string | null>(null)
  const [temporaryPassword, setTemporaryPassword] = useState<string | null>(null)
  
  // Image upload state
  const [selectedFile, setSelectedFile] = useState<File | null>(null)
  const [imagePreview, setImagePreview] = useState<string | null>(null)
  const [uploadingImage, setUploadingImage] = useState(false)
  const [uploadError, setUploadError] = useState<string | null>(null)

  // Nationality dropdown state
  const [nationalitySearch, setNationalitySearch] = useState('')
  const [showNationalityDropdown, setShowNationalityDropdown] = useState(false)

  const fetchAcademicYears = async () => {
    console.log('[StudentCreatePage] Fetching academic years...')
    try {
      setLoadingAcademicYears(true)
      const response = await apiClient.get('/academic-years')
      console.log('[StudentCreatePage] Full response:', response)
      console.log('[StudentCreatePage] Response data:', response.data)
      const yearsData = (response.data as any)?.data || response.data || []
      console.log('[StudentCreatePage] Extracted academic years:', yearsData)
      console.log('[StudentCreatePage] Academic years count:', yearsData.length)
      setAcademicYears(yearsData)
    } catch (error) {
      console.error('[StudentCreatePage] Error fetching academic years:', error)
      setAcademicYears([])
    } finally {
      setLoadingAcademicYears(false)
    }
  }

  const fetchDepartments = async () => {
    console.log('[StudentCreatePage] Fetching departments...')
    try {
      setLoadingDepartments(true)
      const response = await apiClient.get('/departments')
      console.log('[StudentCreatePage] Full response:', response)
      console.log('[StudentCreatePage] Response data:', response.data)
      const deptData = (response.data as any)?.data || response.data || []
      console.log('[StudentCreatePage] Extracted departments:', deptData)
      console.log('[StudentCreatePage] Departments count:', deptData.length)
      setDepartments(deptData)
    } catch (error) {
      console.error('[StudentCreatePage] Error fetching departments:', error)
      setDepartments([])
    } finally {
      setLoadingDepartments(false)
    }
  }

  useEffect(() => {
    console.log('[StudentCreatePage] Component mounted, fetching dropdown data...')
    fetchDepartments()
    fetchAcademicYears()
  }, [])


  const fetchClasses = async (departmentId: string) => {
    console.log('[StudentCreatePage] Fetching classes for department:', departmentId)
    try {
      const response = await apiClient.get(`/classes/department/${departmentId}`)
      console.log('[StudentCreatePage] Classes response:', response.data)
      const classesData = (response.data as any)?.data || response.data || []
      console.log('[StudentCreatePage] Setting classes:', classesData)
      setClasses(classesData)
    } catch (error) {
      console.error('[StudentCreatePage] Error fetching classes:', error)
      setClasses([])
    }
  }

  // Image upload handlers
  const handleImageSelect = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0]
    if (!file) return

    // Validate file
    const validation = validateImageFile(file)
    if (!validation.valid) {
      setUploadError(validation.error || 'Invalid file')
      return
    }

    setUploadError(null)
    setSelectedFile(file)

    // Create preview
    const reader = new FileReader()
    reader.onloadend = () => {
      setImagePreview(reader.result as string)
    }
    reader.readAsDataURL(file)
  }

  const handleImageRemove = () => {
    setSelectedFile(null)
    setImagePreview(null)
    setUploadError(null)
    setFormData((prev) => ({ ...prev, profileImage: '' }))
  }

  const handleImageUpload = async (): Promise<string | null> => {
    if (!selectedFile) return null

    try {
      setUploadingImage(true)
      setUploadError(null)
      
      const imageUrl = await uploadImage(selectedFile)
      setFormData((prev) => ({ ...prev, profileImage: imageUrl }))
      return imageUrl
    } catch (error: any) {
      const errorMessage = error.message || 'Failed to upload image'
      setUploadError(errorMessage)
      console.error('[StudentCreatePage] Image upload failed:', error)
      return null
    } finally {
      setUploadingImage(false)
    }
  }

  const handleChange = (e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement | HTMLSelectElement>) => {
    const { name, value } = e.target
    console.log('[StudentCreatePage] handleChange:', name, '=', value)
    console.log('[StudentCreatePage] Current departments count:', departments.length)
    console.log('[StudentCreatePage] Current academic years count:', academicYears.length)
    setFormData((prev) => ({ ...prev, [name]: value }))

    // If department is selected, fetch classes for that department
    if (name === 'departmentId' && value) {
      console.log('[StudentCreatePage] Department selected, fetching classes...')
      fetchClasses(value)
      // Reset classId when department changes
      setFormData((prev) => ({ ...prev, classId: undefined }))
    }

    if (errors[name]) {
      setErrors((prev) => ({ ...prev, [name]: '' }))
    }
  }

  const validate = (): boolean => {
    const newErrors: Record<string, string> = {}

    if (!formData.firstName.trim()) {
      newErrors.firstName = 'First name is required'
    } else if (formData.firstName.length > 100) {
      newErrors.firstName = 'First name must not exceed 100 characters'
    }

    if (!formData.lastName.trim()) {
      newErrors.lastName = 'Last name is required'
    } else if (formData.lastName.length > 100) {
      newErrors.lastName = 'Last name must not exceed 100 characters'
    }

    if (formData.middleName && formData.middleName.length > 100) {
      newErrors.middleName = 'Middle name must not exceed 100 characters'
    }

    if (!formData.email.trim()) {
      newErrors.email = 'Email is required'
    } else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(formData.email)) {
      newErrors.email = 'Invalid email format'
    }

    if (!formData.phoneNumber.trim()) {
      newErrors.phoneNumber = 'Phone number is required'
    }

    if (!formData.dateOfBirth) {
      newErrors.dateOfBirth = 'Date of birth is required'
    } else {
      const dob = new Date(formData.dateOfBirth)
      const today = new Date()
      if (dob >= today) {
        newErrors.dateOfBirth = 'Date of birth must be in the past'
      }
    }

    if (!formData.admissionDate) {
      newErrors.admissionDate = 'Admission date is required'
    } else {
      const admissionDate = new Date(formData.admissionDate)
      const today = new Date()
      if (admissionDate > today) {
        newErrors.admissionDate = 'Admission date cannot be in the future'
      }
    }

    if (formData.nationality && formData.nationality.length > 100) {
      newErrors.nationality = 'Nationality must not exceed 100 characters'
    }

    if (formData.profileImage && formData.profileImage.length > 500) {
      newErrors.profileImage = 'Profile image path must not exceed 500 characters'
    }

    if (formData.address && formData.address.length > 1000) {
      newErrors.address = 'Address must not exceed 1000 characters'
    }

    if (formData.medicalSummary && formData.medicalSummary.length > 1000) {
      newErrors.medicalSummary = 'Medical summary must not exceed 1000 characters'
    }

    if (formData.previousSchool && formData.previousSchool.length > 200) {
      newErrors.previousSchool = 'Previous school must not exceed 200 characters'
    }

    if (!formData.departmentId) {
      newErrors.departmentId = 'Department is required'
    }

    if (!formData.classId) {
      newErrors.classId = 'Class is required'
    }

    if (!formData.academicYearId) {
      newErrors.academicYearId = 'Academic year is required'
    }

    setErrors(newErrors)
    return Object.keys(newErrors).length === 0
  }

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault()

    if (!validate()) {
      return
    }

    setIsSubmitting(true)
    setSuccessMessage(null)
    setTemporaryPassword(null)

    try {
      // Upload image if selected
      if (selectedFile) {
        const imageUrl = await handleImageUpload()
        if (!imageUrl) {
          // Upload failed, don't proceed
          setIsSubmitting(false)
          return
        }
      }

      // Use registerStudent endpoint
      const response = await studentService.registerStudent(formData)
      
      setSuccessMessage('Student registered successfully!')
      setTemporaryPassword(response.temporaryPassword || null)
      
      // Reset form
      setFormData({
        firstName: '',
        middleName: '',
        lastName: '',
        gender: Gender.MALE,
        dateOfBirth: '',
        nationality: '',
        profileImage: '',
        address: '',
        medicalSummary: '',
        admissionDate: '',
        previousSchool: '',
        email: '',
        phoneNumber: '',
        classId: undefined,
        departmentId: undefined,
        academicYearId: undefined,
      })
      setSelectedFile(null)
      setImagePreview(null)
      setErrors({})
      
    } catch (err: any) {
      const errorMessage = err.response?.data?.message || err.message || 'Failed to register student'
      setErrors({ submit: errorMessage })
    } finally {
      setIsSubmitting(false)
    }
  }

  const handleCancel = () => {
    navigate('/students')
  }

  return (
    <div className="p-6 min-h-screen">
      <div className="flex items-center space-x-4 mb-6">
        <button onClick={handleCancel} className="p-2 hover:bg-slate-100 rounded-lg">
          <ArrowLeft className="w-5 h-5 text-slate-600" />
        </button>
        <h1 className="text-3xl font-bold text-slate-900">Create Student</h1>
      </div>

      {errors.submit && (
        <div className="bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded mb-4">
          {errors.submit}
        </div>
      )}

      {successMessage && (
        <div className="bg-green-50 border border-green-200 text-green-700 px-4 py-3 rounded mb-4">
          <div className="flex items-center space-x-2">
            <CheckCircle className="w-5 h-5" />
            <div>
              <p className="font-medium">{successMessage}</p>
              {temporaryPassword && (
                <p className="text-sm mt-1">
                  Temporary password: <span className="font-mono bg-green-100 px-2 py-1 rounded">{temporaryPassword}</span>
                </p>
              )}
            </div>
          </div>
        </div>
      )}

      <div className="card max-w-4xl mx-auto bg-white shadow-lg">
        <form onSubmit={handleSubmit} className="space-y-8 p-6">
          {/* Personal Information */}
          <div>
            <h2 className="text-lg font-semibold text-slate-900 mb-4 pb-2 border-b border-slate-200">
              Personal Information
            </h2>
            <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
              <div>
                <label htmlFor="firstName" className="block text-sm font-medium text-slate-700 mb-2">
                  First Name <span className="text-red-500">*</span>
                </label>
                <input
                  id="firstName"
                  name="firstName"
                  type="text"
                  value={formData.firstName}
                  onChange={handleChange}
                  className={`input ${errors.firstName ? 'border-red-500' : ''}`}
                  placeholder="e.g., John"
                  maxLength={100}
                />
                {errors.firstName && <p className="text-red-500 text-sm mt-1">{errors.firstName}</p>}
              </div>

              <div>
                <label htmlFor="middleName" className="block text-sm font-medium text-slate-700 mb-2">
                  Middle Name
                </label>
                <input
                  id="middleName"
                  name="middleName"
                  type="text"
                  value={formData.middleName}
                  onChange={handleChange}
                  className={`input ${errors.middleName ? 'border-red-500' : ''}`}
                  placeholder="e.g., William"
                  maxLength={100}
                />
                {errors.middleName && <p className="text-red-500 text-sm mt-1">{errors.middleName}</p>}
              </div>

              <div>
                <label htmlFor="lastName" className="block text-sm font-medium text-slate-700 mb-2">
                  Last Name <span className="text-red-500">*</span>
                </label>
                <input
                  id="lastName"
                  name="lastName"
                  type="text"
                  value={formData.lastName}
                  onChange={handleChange}
                  className={`input ${errors.lastName ? 'border-red-500' : ''}`}
                  placeholder="e.g., Doe"
                  maxLength={100}
                />
                {errors.lastName && <p className="text-red-500 text-sm mt-1">{errors.lastName}</p>}
              </div>

              <div>
                <label htmlFor="email" className="block text-sm font-medium text-slate-700 mb-2">
                  Email <span className="text-red-500">*</span>
                </label>
                <input
                  id="email"
                  name="email"
                  type="email"
                  value={formData.email}
                  onChange={handleChange}
                  className={`input ${errors.email ? 'border-red-500' : ''}`}
                  placeholder="e.g., john.doe@example.com"
                />
                {errors.email && <p className="text-red-500 text-sm mt-1">{errors.email}</p>}
              </div>

              <div>
                <label htmlFor="phoneNumber" className="block text-sm font-medium text-slate-700 mb-2">
                  Phone Number <span className="text-red-500">*</span>
                </label>
                <input
                  id="phoneNumber"
                  name="phoneNumber"
                  type="tel"
                  value={formData.phoneNumber}
                  onChange={handleChange}
                  className={`input ${errors.phoneNumber ? 'border-red-500' : ''}`}
                  placeholder="e.g., +231 123 456 789"
                />
                {errors.phoneNumber && <p className="text-red-500 text-sm mt-1">{errors.phoneNumber}</p>}
              </div>

              <div>
                <label htmlFor="gender" className="block text-sm font-medium text-slate-700 mb-2">
                  Gender <span className="text-red-500">*</span>
                </label>
                <select
                  id="gender"
                  name="gender"
                  value={formData.gender}
                  onChange={handleChange}
                  className="input"
                >
                  <option value={Gender.MALE}>Male</option>
                  <option value={Gender.FEMALE}>Female</option>
                </select>
              </div>

              <div>
                <label htmlFor="dateOfBirth" className="block text-sm font-medium text-slate-700 mb-2">
                  Date of Birth <span className="text-red-500">*</span>
                </label>
                <input
                  id="dateOfBirth"
                  name="dateOfBirth"
                  type="date"
                  value={formData.dateOfBirth}
                  onChange={handleChange}
                  className={`input ${errors.dateOfBirth ? 'border-red-500' : ''}`}
                />
                {errors.dateOfBirth && <p className="text-red-500 text-sm mt-1">{errors.dateOfBirth}</p>}
              </div>

              <div>
                <label htmlFor="nationality" className="block text-sm font-medium text-slate-700 mb-2">
                  Nationality
                </label>
                <div className="relative">
                  <div className="relative">
                    <input
                      type="text"
                      id="nationality"
                      name="nationality"
                      value={formData.nationality}
                      onChange={(e) => {
                        setFormData({ ...formData, nationality: e.target.value })
                        setNationalitySearch(e.target.value)
                        setShowNationalityDropdown(true)
                      }}
                      onFocus={() => setShowNationalityDropdown(true)}
                      onBlur={() => setTimeout(() => setShowNationalityDropdown(false), 200)}
                      className={`input pr-10 ${errors.nationality ? 'border-red-500' : ''}`}
                      placeholder="Search country..."
                      autoComplete="off"
                    />
                    <Search className="absolute right-3 top-1/2 transform -translate-y-1/2 w-4 h-4 text-slate-400 pointer-events-none" />
                  </div>
                  
                  {showNationalityDropdown && nationalitySearch && (
                    <div className="absolute z-50 w-full mt-1 bg-white border border-slate-300 rounded-lg shadow-lg max-h-60 overflow-y-auto">
                      {searchCountries(nationalitySearch).length === 0 ? (
                        <div className="p-3 text-slate-500 text-sm">No countries found</div>
                      ) : (
                        searchCountries(nationalitySearch).slice(0, 10).map((country) => (
                          <div
                            key={country.code}
                            onClick={() => {
                              setFormData({ ...formData, nationality: country.name })
                              setNationalitySearch('')
                              setShowNationalityDropdown(false)
                            }}
                            className="p-3 hover:bg-slate-100 cursor-pointer text-sm border-b border-slate-100 last:border-b-0"
                          >
                            {country.name}
                          </div>
                        ))
                      )}
                    </div>
                  )}
                </div>
                {errors.nationality && <p className="text-red-500 text-sm mt-1">{errors.nationality}</p>}
              </div>
          </div>
        </div>

        {/* Contact Information */}
        <div>
          <h2 className="text-lg font-semibold text-slate-900 mb-4 pb-2 border-b border-slate-200">
            Contact Information
          </h2>
          <div>
            <label htmlFor="address" className="block text-sm font-medium text-slate-700 mb-2">
              Address
            </label>
            <textarea
              id="address"
              name="address"
              value={formData.address}
              onChange={handleChange}
              className={`input ${errors.address ? 'border-red-500' : ''}`}
              rows={3}
              placeholder="Enter full address"
              maxLength={1000}
            />
            {errors.address && <p className="text-red-500 text-sm mt-1">{errors.address}</p>}
            <p className="text-slate-400 text-xs mt-1">{formData.address?.length || 0}/1000</p>
          </div>
        </div>

        {/* Academic Information */}
        <div>
          <h2 className="text-lg font-semibold text-slate-900 mb-4 pb-2 border-b border-slate-200">
            Academic Information
          </h2>
          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
              <div>
                <label htmlFor="departmentId" className="block text-sm font-medium text-slate-700 mb-2">
                  Department <span className="text-red-500">*</span>
                </label>
                <select
                  id="departmentId"
                  name="departmentId"
                  value={formData.departmentId || ''}
                  onChange={handleChange}
                  className="input"
                  disabled={loadingDepartments}
                >
                  <option value="">
                    {loadingDepartments ? 'Loading departments...' : 'Select Department'}
                  </option>
                  {!loadingDepartments && departments.length === 0 && (
                    <option value="" disabled>No departments available</option>
                  )}
                  {departments.map((dept) => (
                    <option key={dept.id} value={dept.id}>
                      {dept.name}
                    </option>
                  ))}
                </select>
                {errors.departmentId && <p className="text-red-500 text-sm mt-1">{errors.departmentId}</p>}
                {!loadingDepartments && departments.length === 0 && (
                  <p className="text-slate-400 text-xs mt-1">No departments found. Please create departments first.</p>
                )}
              </div>

              <div>
                <label htmlFor="academicYearId" className="block text-sm font-medium text-slate-700 mb-2">
                  Academic Year <span className="text-red-500">*</span>
                </label>
                <select
                  id="academicYearId"
                  name="academicYearId"
                  value={formData.academicYearId || ''}
                  onChange={handleChange}
                  className="input"
                  disabled={loadingAcademicYears}
                >
                  <option value="">
                    {loadingAcademicYears ? 'Loading academic years...' : 'Select Academic Year'}
                  </option>
                  {!loadingAcademicYears && academicYears.length === 0 && (
                    <option value="" disabled>No academic years available</option>
                  )}
                  {academicYears.map((year) => (
                    <option key={year.id} value={year.id}>
                      {year.name}
                    </option>
                  ))}
                </select>
                {errors.academicYearId && <p className="text-red-500 text-sm mt-1">{errors.academicYearId}</p>}
                {!loadingAcademicYears && academicYears.length === 0 && (
                  <p className="text-slate-400 text-xs mt-1">No academic years found. Please create academic years first.</p>
                )}
              </div>

              <div>
                <label htmlFor="classId" className="block text-sm font-medium text-slate-700 mb-2">
                  Class <span className="text-red-500">*</span>
                </label>
                <select
                  id="classId"
                  name="classId"
                  value={formData.classId || ''}
                  onChange={handleChange}
                  className="input"
                  disabled={!formData.departmentId || classes.length === 0}
                >
                  <option value="">
                    {!formData.departmentId ? 'Select a department first' : classes.length === 0 ? 'No classes available' : 'Select Class'}
                  </option>
                  {classes.map((cls) => (
                    <option key={cls.id} value={cls.id}>
                      {cls.name}
                    </option>
                  ))}
                </select>
                {errors.classId && <p className="text-red-500 text-sm mt-1">{errors.classId}</p>}
                {formData.departmentId && classes.length === 0 && (
                  <p className="text-slate-400 text-xs mt-1">No classes found for this department.</p>
                )}
              </div>

              <div>
                <label htmlFor="admissionDate" className="block text-sm font-medium text-slate-700 mb-2">
                  Admission Date <span className="text-red-500">*</span>
                </label>
                <input
                  id="admissionDate"
                  name="admissionDate"
                  type="date"
                  value={formData.admissionDate}
                  onChange={handleChange}
                  className={`input ${errors.admissionDate ? 'border-red-500' : ''}`}
                />
                {errors.admissionDate && <p className="text-red-500 text-sm mt-1">{errors.admissionDate}</p>}
              </div>

              <div>
                <label htmlFor="previousSchool" className="block text-sm font-medium text-slate-700 mb-2">
                  Previous School
                </label>
                <input
                  id="previousSchool"
                  name="previousSchool"
                  type="text"
                  value={formData.previousSchool}
                  onChange={handleChange}
                  className={`input ${errors.previousSchool ? 'border-red-500' : ''}`}
                  placeholder="e.g., St. Mary's Primary School"
                  maxLength={200}
                />
                {errors.previousSchool && <p className="text-red-500 text-sm mt-1">{errors.previousSchool}</p>}
              </div>
            </div>
          </div>

          {/* Additional Information */}
          <div>
            <h2 className="text-lg font-semibold text-slate-900 mb-4 pb-2 border-b border-slate-200">
              Additional Information
            </h2>
            <div className="space-y-4">
              {/* Profile Image Upload */}
              <div>
                <label className="block text-sm font-medium text-slate-700 mb-2">
                  Profile Image
                </label>
                
                {!imagePreview ? (
                  <div className="border-2 border-dashed border-slate-300 rounded-lg p-6 text-center hover:border-primary-500 transition-colors">
                    <input
                      type="file"
                      id="profileImageUpload"
                      accept="image/jpeg,image/jpg,image/png,image/webp"
                      onChange={handleImageSelect}
                      className="hidden"
                      disabled={uploadingImage}
                    />
                    <label
                      htmlFor="profileImageUpload"
                      className="cursor-pointer flex flex-col items-center"
                    >
                      <ImageIcon className="w-12 h-12 text-slate-400 mb-3" />
                      <p className="text-sm text-slate-600 mb-1">
                        Click to upload or drag and drop
                      </p>
                      <p className="text-xs text-slate-400">
                        JPG, JPEG, PNG, or WEBP (max 500KB)
                      </p>
                    </label>
                  </div>
                ) : (
                  <div className="relative">
                    <img
                      src={imagePreview}
                      alt="Profile preview"
                      className="w-32 h-32 object-cover rounded-lg border border-slate-200"
                    />
                    <button
                      type="button"
                      onClick={handleImageRemove}
                      className="absolute -top-2 -right-2 bg-red-500 text-white rounded-full p-1 hover:bg-red-600 transition-colors"
                      title="Remove image"
                    >
                      <X className="w-4 h-4" />
                    </button>
                    {uploadingImage && (
                      <div className="absolute inset-0 bg-white/80 rounded-lg flex items-center justify-center">
                        <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-primary-600"></div>
                      </div>
                    )}
                  </div>
                )}

                {uploadError && (
                  <div className="mt-2 flex items-center text-red-600 text-sm">
                    <AlertCircle className="w-4 h-4 mr-1" />
                    {uploadError}
                  </div>
                )}

                {selectedFile && !uploadingImage && (
                  <p className="text-xs text-slate-500 mt-2">
                    Selected: {selectedFile.name} ({Math.round(selectedFile.size / 1024)} KB)
                  </p>
                )}
              </div>

              <div>
                <label htmlFor="medicalSummary" className="block text-sm font-medium text-slate-700 mb-2">
                  Medical Summary
                </label>
                <textarea
                  id="medicalSummary"
                  name="medicalSummary"
                  value={formData.medicalSummary}
                  onChange={handleChange}
                  className={`input ${errors.medicalSummary ? 'border-red-500' : ''}`}
                  rows={4}
                  placeholder="Any medical conditions, allergies, or special requirements"
                  maxLength={1000}
                />
                {errors.medicalSummary && <p className="text-red-500 text-sm mt-1">{errors.medicalSummary}</p>}
                <p className="text-slate-400 text-xs mt-1">{formData.medicalSummary?.length || 0}/1000</p>
              </div>
            </div>
          </div>

          <div className="flex items-center space-x-4 pt-4">
            <button
              type="submit"
              disabled={isSubmitting}
              className="btn-primary flex-1 disabled:opacity-50 disabled:cursor-not-allowed"
            >
              {isSubmitting ? 'Creating...' : 'Create Student'}
            </button>
            <button
              type="button"
              onClick={handleCancel}
              disabled={isSubmitting}
              className="px-4 py-2 border border-slate-300 rounded-lg hover:bg-slate-50 disabled:opacity-50 disabled:cursor-not-allowed"
            >
              Cancel
            </button>
          </div>
        </form>
      </div>
    </div>
  )
}

export default StudentCreatePage
