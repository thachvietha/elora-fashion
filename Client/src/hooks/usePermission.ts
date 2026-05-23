import { useAuthStore } from '@/store'
import { isArray } from 'radash'

export function usePermission() {
  const authStore = useAuthStore()

  function hasPermission(permission?: string | string[]) {
    if (!permission) return true

    const role = authStore.userInfo?.role

    if (!role) return false

    // ADMIN full quyền
    if (role === 'ADMIN') return true

    // permission là array
    if (isArray(permission)) {
      return permission.includes(role)
    }

    // permission là string
    return permission === role
  }

  return {
    hasPermission,
  }
}
