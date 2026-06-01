import { useCallback, useEffect, useState } from "react"
import { toast } from "sonner"
import { AppLayout } from "@/components/app-layout"
import { RequestLoanForm } from "@/components/request-loan-form"
import { LoansTable } from "@/components/loans-table"
import { getMyCredits } from "@/api/credits"
import { getApiErrorMessage } from "@/api/client"
import type { Credit } from "@/types"

export function MyLoansPage() {
  const [credits, setCredits] = useState<Credit[]>([])
  const [loading, setLoading] = useState(true)

  const load = useCallback(async () => {
    setLoading(true)
    try {
      setCredits(await getMyCredits())
    } catch (error) {
      toast.error(getApiErrorMessage(error, "No se pudieron cargar tus préstamos"))
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    void load()
  }, [load])

  return (
    <AppLayout>
      <div className="flex flex-col gap-6">
        <div>
          <h1 className="text-2xl font-semibold">Mis préstamos</h1>
          <p className="text-muted-foreground">Solicita un préstamo y consulta su estado.</p>
        </div>

        <RequestLoanForm onCreated={(credit) => setCredits((prev) => [credit, ...prev])} />

        <div className="flex flex-col gap-3">
          <h2 className="text-lg font-medium">Historial</h2>
          <LoansTable
            credits={credits}
            loading={loading}
            emptyMessage="Aún no has solicitado préstamos."
          />
        </div>
      </div>
    </AppLayout>
  )
}
