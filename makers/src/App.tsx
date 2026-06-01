import { Navigate, Route, Routes } from "react-router-dom"
import type { ReactNode } from "react"
import { useAuth } from "@/context/auth-context"
import { ProtectedRoute } from "@/components/protected-route"
import { LoginPage } from "@/pages/login"
import { RegisterPage } from "@/pages/register"
import { MyLoansPage } from "@/pages/my-loans"
import { AdminLoansPage } from "@/pages/admin-loans"

function PublicOnly({ children }: { children: ReactNode }) {
  const { isAuthenticated } = useAuth()
  return isAuthenticated ? <Navigate to="/" replace /> : <>{children}</>
}

function Home() {
  const { isAdmin } = useAuth()
  return isAdmin ? <AdminLoansPage /> : <MyLoansPage />
}

function App() {
  return (
    <Routes>
      <Route path="/login" element={<PublicOnly><LoginPage /></PublicOnly>} />
      <Route path="/register" element={<PublicOnly><RegisterPage /></PublicOnly>} />
      <Route
        path="/"
        element={
          <ProtectedRoute>
            <Home />
          </ProtectedRoute>
        }
      />
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  )
}

export default App
