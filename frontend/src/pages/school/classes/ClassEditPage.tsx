import { useEffect, useState } from 'react'
import { useDispatch, useSelector } from 'react-redux'
import { useNavigate, useParams } from 'react-router-dom'
import { fetchClassById, updateClass } from '../../../store/classSlice'
import { fetchDepartments } from '../../../store/departmentSlice'
import type { RootState } from '../../../store'
import type { AppDispatch } from '../../../store'
import type { ClassUpdateRequest } from '../../../types/school.types'
import { ClassStatus } from '../../../types/school.types'
import { ArrowLeft } from 'lucide-react'

const ClassEditPage = () => {
  const dispatch = useDispatch<AppDispatch>()
  const navigate = useNavigate()
  const { id } = useParams<{ id: string }>()
  const { currentClass, loading, operationLoading, error } = useSelector((state: RootState) => state.classes)
  const { departments } = useSelector((state: RootState) => state.departments)

  const [formData, setFormData] = useState<ClassUpdateRequest>({
    name: '',
    code: '',
    description: '',
    status: ClassStatus.ACTIVE,
    departmentId: '',
    capacity: undefined,
  })

  const [errors, setErrors] = useState<Record<string, string>>({})

  useEffect(() => {
    dispatch(fetchDepartments())
  }, [dispatch])

  useEffect(() => {
    if (id) {
      dispatch(fetchClassById(id))
    }
  }, [dispatch, id])

  useEffect(() => {
    if (currentClass) {
      setFormData({
        name: currentClass.name,
        code: currentClass.code,
        description: currentClass.description || '',
        status: currentClass.status,
        departmentId: currentClass.departmentId || '',
        capacity: currentClass.capacity || undefined,
      })
    }
  }, [currentClass])

  const handleChange = (e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement | HTMLSelectElement>) => {
    const { name, value } = e.target
    setFormData((prev) => ({ 
      ...prev, 
      [name]: name === 'capacity' ? (value ? parseInt(value) : undefined) : value 
    }))
    if (errors[name]) {
      setErrors((prev) => ({ ...prev, [name]: '' }))
    }
  }

  const validate = (): boolean => {
    const newErrors: Record<string, string> = {}

    if (formData.name && formData.name.length > 50) {
      newErrors.name = 'Class name must not exceed 50 characters'
    }

    if (formData.code && formData.code.length > 20) {
      newErrors.code = 'Class code must not exceed 20 characters'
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
      const result = await dispatch(updateClass({ id, data: formData }))
      if (updateClass.fulfilled.match(result)) {
        navigate('/classes')
      }
    }
  }

  const handleCancel = () => {
    navigate('/classes')
  }

  if (loading) {
    return (
      <div className="flex items-center justify-center h-64">
        <div className="text-slate-500">Loading class...</div>
      </div>
    )
  }

  return (
    <div>
      <div className="flex items-center space-x-4 mb-6">
        <button onClick={handleCancel} className="p-2 hover:bg-slate-100 rounded-lg">
          <ArrowLeft className="w-5 h-5 text-slate-600" />
        </button>
        <h1 className="text-3xl font-bold text-slate-900">Edit Class</h1>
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
              Class Name
            </label>
            <input
              id="name"
              name="name"
              type="text"
              value={formData.name}
              onChange={handleChange}
              className={`input ${errors.name ? 'border-red-500' : ''}`}
              placeholder="e.g., Grade 5"
              maxLength={50}
            />
            {errors.name && <p className="text-red-500 text-sm mt-1">{errors.name}</p>}
          </div>

          <div>
            <label htmlFor="code" className="block text-sm font-medium text-slate-700 mb-2">
              Class Code
            </label>
            <input
              id="code"
              name="code"
              type="text"
              value={formData.code}
              onChange={handleChange}
              className={`input ${errors.code ? 'border-red-500' : ''}`}
              placeholder="e.g., G5"
              maxLength={20}
              style={{ textTransform: 'uppercase' }}
            />
            {errors.code && <p className="text-red-500 text-sm mt-1">{errors.code}</p>}
          </div>

          <div>
            <label htmlFor="departmentId" className="block text-sm font-medium text-slate-700 mb-2">
              Department
            </label>
            <select
              id="departmentId"
              name="departmentId"
              value={formData.departmentId}
              onChange={handleChange}
              className="input"
            >
              <option value="">Select a department</option>
              {departments.filter(d => d.status === 'ACTIVE').map((dept) => (
                <option key={dept.id} value={dept.id}>
                  {dept.name} ({dept.code})
                </option>
              ))}
            </select>
          </div>

          <div>
            <label htmlFor="capacity" className="block text-sm font-medium text-slate-700 mb-2">
              Capacity
            </label>
            <input
              id="capacity"
              name="capacity"
              type="number"
              value={formData.capacity || ''}
              onChange={handleChange}
              className="input"
              placeholder="e.g., 30"
              min="1"
            />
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
              placeholder="Enter class description"
              maxLength={500}
            />
            {errors.description && <p className="text-red-500 text-sm mt-1">{errors.description}</p>}
            <p className="text-slate-400 text-xs mt-1">{formData.description?.length || 0}/500</p>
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
              <option value="ACTIVE">Active</option>
              <option value="INACTIVE">Inactive</option>
            </select>
          </div>

          <div className="flex items-center space-x-4 pt-4">
            <button
              type="submit"
              disabled={operationLoading}
              className="btn-primary flex-1 disabled:opacity-50 disabled:cursor-not-allowed"
            >
              {operationLoading ? 'Updating...' : 'Update Class'}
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

export default ClassEditPage
