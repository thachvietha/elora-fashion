const STORAGE_PREFIX = import.meta.env.VITE_STORAGE_PREFIX || ''
const DEFAULT_EXPIRE_SECONDS = 60 * 60 * 24 * 7

interface StorageData<T> {
  value: T
  expire: number | null
}

function decodeJwtPayload(token: string) {
  try {
    const [, payload] = token.split('.')
    if (!payload)
      return null

    const normalizedPayload = payload.replace(/-/g, '+').replace(/_/g, '/')
    const paddedPayload = normalizedPayload.padEnd(
      normalizedPayload.length + ((4 - (normalizedPayload.length % 4)) % 4),
      '=',
    )
    const json = window.atob(paddedPayload)
    return JSON.parse(json) as { exp?: number }
  }
  catch {
    return null
  }
}

function getAccessTokenExpireAt(token: string) {
  const payload = decodeJwtPayload(token)
  const expireSeconds = payload?.exp

  if (typeof expireSeconds !== 'number' || Number.isNaN(expireSeconds)) {
    return null
  }

  return expireSeconds * 1000
}
/**
 * LocalStorage部分操作
 */
function createLocalStorage<T extends Storage.Local>() {
  function setWithExpireAt<K extends keyof T>(key: K, value: T[K], expireAt: number | null) {
    const storageData: StorageData<T[K]> = {
      value,
      expire: expireAt,
    }
    const json = JSON.stringify(storageData)
    window.localStorage.setItem(`${STORAGE_PREFIX}${String(key)}`, json)
  }

  function set<K extends keyof T>(key: K, value: T[K], expire: number | null = DEFAULT_EXPIRE_SECONDS) {
    const expireAt = expire === null ? null : Date.now() + expire * 1000
    setWithExpireAt(key, value, expireAt)
  }

  function get<K extends keyof T>(key: K) {
    const json = window.localStorage.getItem(`${STORAGE_PREFIX}${String(key)}`)
    if (!json)
      return null

    const storageData: StorageData<T[K]> | null = JSON.parse(json)

    if (storageData) {
      const { value, expire } = storageData
      if (expire === null || expire >= Date.now())
        return value
    }
    remove(key)
    return null
  }

  function remove(key: keyof T) {
    window.localStorage.removeItem(`${STORAGE_PREFIX}${String(key)}`)
  }

  const clear = window.localStorage.clear

  function setAccessToken(token: T['accessToken']) {
    const expireAt = getAccessTokenExpireAt(token)
    setWithExpireAt('accessToken', token, expireAt)
  }

  function setRefreshToken(token: T['refreshToken'], expire: number = DEFAULT_EXPIRE_SECONDS) {
    set('refreshToken', token, expire)
  }

  return {
    set,
    setAccessToken,
    setRefreshToken,
    get,
    remove,
    clear,
  }
}
/**
 * sessionStorage部分操作
 */

function createSessionStorage<T extends Storage.Session>() {
  function set<K extends keyof T>(key: K, value: T[K]) {
    const json = JSON.stringify(value)
    window.sessionStorage.setItem(`${STORAGE_PREFIX}${String(key)}`, json)
  }
  function get<K extends keyof T>(key: K) {
    const json = sessionStorage.getItem(`${STORAGE_PREFIX}${String(key)}`)
    if (!json)
      return null

    const storageData: T[K] | null = JSON.parse(json)

    if (storageData)
      return storageData

    return null
  }
  function remove(key: keyof T) {
    window.sessionStorage.removeItem(`${STORAGE_PREFIX}${String(key)}`)
  }
  const clear = window.sessionStorage.clear

  return {
    set,
    get,
    remove,
    clear,
  }
}

export const local = createLocalStorage()
export const session = createSessionStorage()
