import { api } from "./client"
import type { Credit } from "@/types"

export async function requestCredit(amount: number, term: number): Promise<Credit> {
  const { data } = await api.post<Credit>("/api/credits", { amount, term })
  return data
}

export async function getMyCredits(): Promise<Credit[]> {
  const { data } = await api.get<Credit[]>("/api/credits/me")
  return data
}

export async function getAllCredits(): Promise<Credit[]> {
  const { data } = await api.get<Credit[]>("/api/credits")
  return data
}

export async function approveCredit(id: number): Promise<Credit> {
  const { data } = await api.patch<Credit>(`/api/credits/${id}/approve`)
  return data
}

export async function rejectCredit(id: number): Promise<Credit> {
  const { data } = await api.patch<Credit>(`/api/credits/${id}/reject`)
  return data
}
