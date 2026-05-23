export const ROLES = {
  ADMIN: 'ADMIN',
  STAFF: 'STAFF',
  CUSTOMER: 'CUSTOMER',
} as const

export type UserRole = (typeof ROLES)[keyof typeof ROLES]

// Cookie names
export const OAUTH_COOKIES = {
  SCREEN_FOR_ROLE: 'screen_for_role',
  REDIRECT_URI: 'redirect_uri',
  ACCOUNT_NOT_EXIST: 'ACCOUNT_NOT_EXIST',
  ACCOUNT_NOT_HAVE_PERMISSION: 'ACCOUNT_NOT_HAVE_PERMISSION',
} as const
