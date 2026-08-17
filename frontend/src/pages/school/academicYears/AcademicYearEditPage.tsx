import { useEffect, useState } from 'react'
import { useDispatch, useSelector } from 'react-redux'
import { useNavigate, useParams } from 'react-router-dom'
import { fetchAcademicYearById, updateAcademicYear } from '../../../store/academicYearSlice'
import type { RootState } from '../../../store'
import type { AppDispatch } from '../../../store'
import type { AcademicYearUpdateRequest } from '../../../types/school.types'
import { AcademicYearStatus } from '../../../types/school.types'
import { ArrowLeft } from 'lucide-react'

const AcademicYearEditPage = () => {
  const dispatch = useDispatch<AppDispatch>()
  const navigate = useNavigate()
  const { id } = useParams<{ id: string }>()
  const { currentAcademicYear, loading, operationLoading, error } = useSelector((state: RootState) => state.academicYears)

  const [formData, setFormData] = useState<AcademicYearUpdateRequest>({
    name: '',
    startDate: '',
    endDate: '',
    status: AcademicYearStatus.INACTIVE,
    description: '',
  })

  const [errors, setErrors] = useState<Record<string, string>>({})

  useEffect(() => {
    if (id) {
      dispatch(fetchAcademicYearById(id))
    }
  }, [dispatch, id])

  useEffect(() => {
    if (currentAcademicYear) {
      setFormData({
        name: currentAcademicYear.name,
        startDate: currentAcademicYear.startDate,
        endDate: currentAcademicYear.endDate,
        status: currentAcademicYear.status,
        description: currentAcademicYear.description || '',
      })
    }
  }, [currentAcademicYear])

  const handleChange = (e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement | HTMLSelectElement>) => {
    const { name, value } = e.target
    setFormData((prev) => ({ ...prev, [name]: value }))
    if (errors[name]) {
      setErrors((prev) => ({ ...prev, [name]: '' }))
    }
  }

  const validate = (): boolean => {
    const newErrors: Record<string, string> = {}

    if (formData.name && formData.name.length > 50) {
      newErrors.name = 'Academic year name must not exceed 50 characters'
    }

    if (formData.startDate && formData.endDate && new Date(formData.startDate) >= new Date(formData.endDate)) {
      newErrors.endDate = 'End date must be after start date'
    }

    if (formData.description && formData.description.length > 500) {
      newErrors.description = 'Description must not exceed 500 characters'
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
      const result = await dispatch(updateAcademicYear({ id, data: formData }))
      if (updateAcademicYear.fulfilled.match(result)) {
        navigate('/academic-years')
      }
    }
  }

  const handleCancel = () => {
    navigate('/academic-years')
  }

  if (loading) {
    return (
      <div className="flex items-center justify-center h-64">
        <div className="text-slate-500">Loading academic year...</div>
      </div>
    )
  }

  return (
    <div>
      <div className="flex items-center space-x-4 mb-6">
        <button onClick={handleCancel} className="p-2 hover:bg-slate-100 rounded-lg">
          <ArrowLeft className="w-5 h-5 text-slate-600" />
        </button>
        <h1 className="text-3xl font-bold text-slate-900">Edit Academic Year</h1>
      </div>

      {error && (
        <div className="bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded mb-4">
          {error}
        </div>
      )}

      <div className="card max-w-2xl">
        <form onSubmit={handleSubmit} className="space-y-6">
          <div>
            <label htmlFor="name" className="block text-sm font-medium text-slate-700 mb-2">
              Academic Year Name
            </label>
            <input
              id="name"
              name="name"
              type="text"
              value={formData.name}
              onChange={handleChange}
              className={`input ${errors.name ? 'border-red-500' : ''}`}
              placeholder="e.g., 2024-2025"
              maxLength={50}
            />
            {errors.name && <p className="text-red-500 text-sm mt-1">{errors.name}</p>}
          </div>

          <div className="grid grid-cols-2 gap-4">
            <div>
              <label htmlFor="startDate" className="block text-sm font-medium text-slate-700 mb-2">
                Start Date
              </label>
              <input
                id="startDate"
                name="startDate"
                type="date"
                value={formData.startDate}
                onChange={handleChange}
                className={`input ${errors.startDate ? 'border-red-500' : ''}`}
              />
              {errors.startDate && <p className="text-red-500 text-sm mt-1">{errors.startDate}</p>}
            </div>

            <div>
              <label htmlFor="endDate" className="block text-sm font-medium text-slate-700 mb-2">
                End Date
              </label>
              <input
                id="endDate"
                name="endDate"
                type="date"
                value={formData.endDate}
                onChange={handleChange}
                className={`input ${errors.endDate ? 'border-red-500' : ''}`}
              />
              {errors.endDate && <p className="text-red-500 text-sm mt-1">{errors.endDate}</p>}
            </div>
          </div>

          <div>
            <label htmlFor="status" className="block text-sm font-medium text-slate-700 mb-2">
              Status
            </label>
            <select
              id="status"
              name="status"
              value={formData.status}
              onChange={handleChange}
              className="input"
            >
              <option value="INACTIVE">Inactive</option>
              <option value="UPCOMING">Upcoming</option>
              <option value="ACTIVE">Active</option>
              <option value="COMPLETED">Completed</option>
            </select>
          </div>

          <div>
            <label htmlFor="description" className="block text-sm font-medium text-slate-700 mb-2">
              Description
            </label>
            <textarea
              id="description"
              name="description"
              value={formData.description}
              onChange={handleChange}
              className={`input ${errors.description ? 'border-red-500' : ''}`}
              rows={4}
              placeholder="Enter academic year description"
              maxLength={500}
            />
            {errors.description && <p className="text-red-500 text-sm mt-1">{errors.description}</p>}
            <p className="text-slate-400 text-xs mt-1">{formData.description?.length || 0}/500</p>
          </div>

          <div className="flex items-center space-x-4 pt-4">
            <button
              type="submit"
              disabled={operationLoading}
              className="btn-primary flex-1 disabled:opacity-50 disabled:cursor-not-allowed"
            >
              {operationLoading ? 'Updating...' : 'Update Academic Year'}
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

export default AcademicYearEditPage
