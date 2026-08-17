import { useEffect, useState } from 'react'
import { useDispatch, useSelector } from 'react-redux'
import { useNavigate, useParams } from 'react-router-dom'
import { fetchStudentById, updateStudent } from '../../store/studentSlice'
import type { RootState } from '../../store'
import type { AppDispatch } from '../../store'
import type { StudentUpdateRequest } from '../../types/school.types'
import { Gender, StudentStatus } from '../../types/school.types'
import { ArrowLeft } from 'lucide-react'

const StudentEditPage = () => {
  const dispatch = useDispatch<AppDispatch>()
  const navigate = useNavigate()
  const { id } = useParams<{ id: string }>()
  const { currentStudent, loading, operationLoading, error } = useSelector((state: RootState) => state.students)

  const [formData, setFormData] = useState<StudentUpdateRequest>({
    firstName: '',
    middleName: '',
    lastName: '',
    gender: Gender.MALE,
    dateOfBirth: '',
    nationality: '',
    profileImage: '',
    address: '',
    medicalSummary: '',
    previousSchool: '',
    studentStatus: StudentStatus.ACTIVE,
    userId: undefined,
  })

  const [errors, setErrors] = useState<Record<string, string>>({})

  useEffect(() => {
    if (id) {
      dispatch(fetchStudentById(id))
    }
  }, [dispatch, id])

  useEffect(() => {
    if (currentStudent) {
      setFormData({
        firstName: currentStudent.firstName,
        middleName: currentStudent.middleName || '',
        lastName: currentStudent.lastName,
        gender: currentStudent.gender,
        dateOfBirth: currentStudent.dateOfBirth,
        nationality: currentStudent.nationality || '',
        profileImage: currentStudent.profileImage || '',
        address: currentStudent.address || '',
        medicalSummary: currentStudent.medicalSummary || '',
        previousSchool: currentStudent.previousSchool || '',
        studentStatus: currentStudent.studentStatus,
        userId: currentStudent.userId || undefined,
      })
    }
  }, [currentStudent])

  const handleChange = (e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement | HTMLSelectElement>) => {
    const { name, value } = e.target
    setFormData((prev) => ({ ...prev, [name]: value }))
    if (errors[name]) {
      setErrors((prev) => ({ ...prev, [name]: '' }))
    }
  }

  const validate = (): boolean => {
    const newErrors: Record<string, string> = {}

    if (formData.firstName && formData.firstName.length > 100) {
      newErrors.firstName = 'First name must not exceed 100 characters'
    }

    if (formData.lastName && formData.lastName.length > 100) {
      newErrors.lastName = 'Last name must not exceed 100 characters'
    }

    if (formData.middleName && formData.middleName.length > 100) {
      newErrors.middleName = 'Middle name must not exceed 100 characters'
    }

    if (formData.dateOfBirth) {
      const dob = new Date(formData.dateOfBirth)
      const today = new Date()
      if (dob >= today) {
        newErrors.dateOfBirth = 'Date of birth must be in the past'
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

    setErrors(newErrors)
    return Object.keys(newErrors).length === 0
  }

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault()

    if (!validate()) {
      return
    }

    if (id) {
      const result = await dispatch(updateStudent({ id, data: formData }))
      if (updateStudent.fulfilled.match(result)) {
        navigate('/students')
      }
    }
  }

  const handleCancel = () => {
    navigate('/students')
  }

  if (loading) {
    return (
      <div className="flex items-center justify-center h-64">
        <div className="text-slate-500">Loading student...</div>
      </div>
    )
  }

  return (
    <div>
      <div className="flex items-center space-x-4 mb-6">
        <button onClick={handleCancel} className="p-2 hover:bg-slate-100 rounded-lg">
          <ArrowLeft className="w-5 h-5 text-slate-600" />
        </button>
        <h1 className="text-3xl font-bold text-slate-900">Edit Student</h1>
      </div>

      {error && (
        <div className="bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded mb-4">
          {error}
        </div>
      )}

      <div className="card max-w-4xl">
        <form onSubmit={handleSubmit} className="space-y-8">
          {/* Personal Information */}
          <div>
            <h2 className="text-lg font-semibold text-slate-900 mb-4 pb-2 border-b border-slate-200">
              Personal Information
            </h2>
            <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
              <div>
                <label htmlFor="firstName" className="block text-sm font-medium text-slate-700 mb-2">
                  First Name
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
                  Last Name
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
                <label htmlFor="gender" className="block text-sm font-medium text-slate-700 mb-2">
                  Gender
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
                  Date of Birth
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
                <input
                  id="nationality"
                  name="nationality"
                  type="text"
                  value={formData.nationality}
                  onChange={handleChange}
                  className={`input ${errors.nationality ? 'border-red-500' : ''}`}
                  placeholder="e.g., Kenyan"
                  maxLength={100}
                />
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

              <div>
                <label htmlFor="studentStatus" className="block text-sm font-medium text-slate-700 mb-2">
                  Student Status
                </label>
                <select
                  id="studentStatus"
                  name="studentStatus"
                  value={formData.studentStatus}
                  onChange={handleChange}
                  className="input"
                >
                  <option value={StudentStatus.ACTIVE}>Active</option>
                  <option value={StudentStatus.INACTIVE}>Inactive</option>
                  <option value={StudentStatus.SUSPENDED}>Suspended</option>
                  <option value={StudentStatus.GRADUATED}>Graduated</option>
                  <option value={StudentStatus.TRANSFERRED}>Transferred</option>
                  <option value={StudentStatus.WITHDRAWN}>Withdrawn</option>
                </select>
              </div>
            </div>
          </div>

          {/* Additional Information */}
          <div>
            <h2 className="text-lg font-semibold text-slate-900 mb-4 pb-2 border-b border-slate-200">
              Additional Information
            </h2>
            <div className="space-y-4">
              <div>
                <label htmlFor="profileImage" className="block text-sm font-medium text-slate-700 mb-2">
                  Profile Image URL
                </label>
                <input
                  id="profileImage"
                  name="profileImage"
                  type="text"
                  value={formData.profileImage}
                  onChange={handleChange}
                  className={`input ${errors.profileImage ? 'border-red-500' : ''}`}
                  placeholder="https://example.com/image.jpg"
                  maxLength={500}
                />
                {errors.profileImage && <p className="text-red-500 text-sm mt-1">{errors.profileImage}</p>}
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
              disabled={operationLoading}
              className="btn-primary flex-1 disabled:opacity-50 disabled:cursor-not-allowed"
            >
              {operationLoading ? 'Updating...' : 'Update Student'}
            </button>
            <button
              type="button"
              onClick={handleCancel}
              disabled={operationLoading}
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

export default StudentEditPage
