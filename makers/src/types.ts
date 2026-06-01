export type Role = "ROLE_USER" | "ROLE_ADMIN"

export type CreditStatus = "PENDING" | "APPROVED" | "REJECTED"

export interface User {
  id: number
  name: string
  email: string
  role: Role
}

export interface AuthResponse {
  token: string
  tokenType: string
  expiresInMs: number
  user: User
}

export interface Credit {
  id: number
  userId: number
  userEmail: string
  amount: number
  term: number
  status: CreditStatus
  createdAt: string
  updatedAt: string
}

export interface ApiError {
  timestamp: string
  status: number
  error: string
  message: string
  path: string
  fieldErrors?: Record<string, string>
}
