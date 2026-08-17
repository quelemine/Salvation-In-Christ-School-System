import { useState } from 'react'
import { useDispatch, useSelector } from 'react-redux'
import { useNavigate } from 'react-router-dom'
import { createDepartment, clearError } from '../../../store/departmentSlice'
import type { RootState } from '../../../store'
import type { AppDispatch } from '../../../store'
import type { DepartmentCreateRequest } from '../../../types/school.types'
import { DepartmentStatus } from '../../../types/school.types'
import { ArrowLeft } from 'lucide-react'

const DepartmentCreatePage = () => {
  const dispatch = useDispatch<AppDispatch>()
  const navigate = useNavigate()
  const { operationLoading, error } = useSelector((state: RootState) => state.departments)

  const [formData, setFormData] = useState<DepartmentCreateRequest>({
    name: '',
    code: '',
    description: '',
    status: DepartmentStatus.ACTIVE,
  })

  const [errors, setErrors] = useState<Record<string, string>>({})

  const handleChange = (e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement | HTMLSelectElement>) => {
    const { name, value } = e.target
    setFormData((prev) => ({ ...prev, [name]: value }))
    if (errors[name]) {
      setErrors((prev) => ({ ...prev, [name]: '' }))
    }
  }

  const validate = (): boolean => {
    const newErrors: Record<string, string> = {}

    if (!formData.name.trim()) {
      newErrors.name = 'Department name is required'
    } else if (formData.name.length > 100) {
      newErrors.name = 'Department name must not exceed 100 characters'
    }

    if (!formData.code.trim()) {
      newErrors.code = 'Department code is required'
    } else if (formData.code.length > 10) {
      newErrors.code = 'Department code must not exceed 10 characters'
    }

    if (formData.description && formData.description.length > 500) {
      newErrors.description = 'Description must not exceed 500 characters'
    }

    setErrors(newErrors)
    return Object.keys(newErrors).length === 0
  }

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault()
    dispatch(clearError())

    if (!validate()) {
      return
    }

    const result = await dispatch(createDepartment(formData))
    if (createDepartment.fulfilled.match(result)) {
      navigate('/departments')
    }
  }

  const handleCancel = () => {
    navigate('/departments')
  }

  return (
    <div>
      <div className="flex items-center space-x-4 mb-6">
        <button onClick={handleCancel} className="p-2 hover:bg-slate-100 rounded-lg">
          <ArrowLeft className="w-5 h-5 text-slate-600" />
        </button>
        <h1 className="text-3xl font-bold text-slate-900">Create Department</h1>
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
              Department Name <span className="text-red-500">*</span>
            </label>
            <input
              id="name"
              name="name"
              type="text"
              value={formData.name}
              onChange={handleChange}
              className={`input ${errors.name ? 'border-red-500' : ''}`}
              placeholder="e.g., Primary School"
              maxLength={100}
            />
            {errors.name && <p className="text-red-500 text-sm mt-1">{errors.name}</p>}
          </div>

          <div>
            <label htmlFor="code" className="block text-sm font-medium text-slate-700 mb-2">
              Department Code <span className="text-red-500">*</span>
            </label>
            <input
              id="code"
              name="code"
              type="text"
              value={formData.code}
              onChange={handleChange}
              className={`input ${errors.code ? 'border-red-500' : ''}`}
              placeholder="e.g., PRI"
              maxLength={10}
              style={{ textTransform: 'uppercase' }}
            />
            {errors.code && <p className="text-red-500 text-sm mt-1">{errors.code}</p>}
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
              placeholder="Enter department description"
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
              {operationLoading ? 'Creating...' : 'Create Department'}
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

export default DepartmentCreatePage
