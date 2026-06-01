import { useCallback, useEffect, useMemo, useState } from "react"
import { toast } from "sonner"
import { Check, RefreshCw, X } from "lucide-react"
import { AppLayout } from "@/components/app-layout"
import { LoansTable } from "@/components/loans-table"
import { ConfirmDialog } from "@/components/confirm-dialog"
import { Button } from "@/components/ui/button"
import { Card, CardContent } from "@/components/ui/card"
import { Tabs, TabsList, TabsTrigger } from "@/components/ui/tabs"
import { approveCredit, getAllCredits, rejectCredit } from "@/api/credits"
import { getApiErrorMessage } from "@/api/client"
import type { Credit, CreditStatus } from "@/types"

type Filter = "ALL" | CreditStatus

interface PendingAction {
  credit: Credit
  type: "approve" | "reject"
}

export function AdminLoansPage() {
  const [credits, setCredits] = useState<Credit[]>([])
  const [loading, setLoading] = useState(true)
  const [filter, setFilter] = useState<Filter>("ALL")
  const [action, setAction] = useState<PendingAction | null>(null)
  const [actionLoading, setActionLoading] = useState(false)

  const load = useCallback(async () => {
    setLoading(true)
    try {
      setCredits(await getAllCredits())
    } catch (error) {
      toast.error(getApiErrorMessage(error, "No se pudieron cargar los préstamos"))
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    void load()
  }, [load])

  const stats = useMemo(
    () => ({
      total: credits.length,
      pending: credits.filter((c) => c.status === "PENDING").length,
      approved: credits.filter((c) => c.status === "APPROVED").length,
      rejected: credits.filter((c) => c.status === "REJECTED").length,
    }),
    [credits]
  )

  const filtered = useMemo(
    () => (filter === "ALL" ? credits : credits.filter((c) => c.status === filter)),
    [credits, filter]
  )

  async function confirmAction() {
    if (!action) return
    setActionLoading(true)
    try {
      const updated =
        action.type === "approve"
          ? await approveCredit(action.credit.id)
          : await rejectCredit(action.credit.id)
      setCredits((prev) => prev.map((c) => (c.id === updated.id ? updated : c)))
      toast.success(action.type === "approve" ? "Préstamo aprobado" : "Préstamo rechazado")
      setAction(null)
    } catch (error) {
      toast.error(getApiErrorMessage(error, "No se pudo actualizar el préstamo"))
    } finally {
      setActionLoading(false)
    }
  }

  return (
    <AppLayout>
      <div className="flex flex-col gap-6">
        <div className="flex items-start justify-between gap-4">
          <div>
            <h1 className="text-2xl font-semibold">Administración de préstamos</h1>
            <p className="text-muted-foreground">Revisa y decide las solicitudes de préstamo.</p>
          </div>
          <Button variant="outline" size="sm" onClick={() => void load()} disabled={loading}>
            <RefreshCw className={loading ? "animate-spin" : undefined} />
            Actualizar
          </Button>
        </div>

        <div className="grid grid-cols-2 gap-3 sm:grid-cols-4">
          <StatCard label="Total" value={stats.total} />
          <StatCard label="Pendientes" value={stats.pending} />
          <StatCard label="Aprobados" value={stats.approved} />
          <StatCard label="Rechazados" value={stats.rejected} />
        </div>

        <Tabs value={filter} onValueChange={(v) => setFilter(v as Filter)}>
          <TabsList>
            <TabsTrigger value="ALL">Todos</TabsTrigger>
            <TabsTrigger value="PENDING">Pendientes</TabsTrigger>
            <TabsTrigger value="APPROVED">Aprobados</TabsTrigger>
            <TabsTrigger value="REJECTED">Rechazados</TabsTrigger>
          </TabsList>
        </Tabs>

        <LoansTable
          credits={filtered}
          loading={loading}
          showApplicant
          emptyMessage="No hay préstamos en esta categoría."
          renderActions={(credit) =>
            credit.status === "PENDING" ? (
              <div className="flex justify-end gap-2">
                <Button
                  size="sm"
                  onClick={() => setAction({ credit, type: "approve" })}
                >
                  <Check />
                  Aprobar
                </Button>
                <Button
                  size="sm"
                  variant="destructive"
                  onClick={() => setAction({ credit, type: "reject" })}
                >
                  <X />
                  Rechazar
                </Button>
              </div>
            ) : (
              <span className="text-xs text-muted-foreground">Sin acciones</span>
            )
          }
        />
      </div>

      <ConfirmDialog
        open={action !== null}
        onOpenChange={(open) => !open && setAction(null)}
        title={action?.type === "approve" ? "Aprobar préstamo" : "Rechazar préstamo"}
        description={
          action
            ? `Préstamo #${action.credit.id} de ${action.credit.userEmail}. Esta acción no se puede deshacer.`
            : undefined
        }
        confirmLabel={action?.type === "approve" ? "Aprobar" : "Rechazar"}
        confirmVariant={action?.type === "approve" ? "default" : "destructive"}
        loading={actionLoading}
        onConfirm={confirmAction}
      />
    </AppLayout>
  )
}

function StatCard({ label, value }: { label: string; value: number }) {
  return (
    <Card size="sm">
      <CardContent>
        <p className="text-xs text-muted-foreground">{label}</p>
        <p className="text-2xl font-semibold">{value}</p>
      </CardContent>
    </Card>
  )
}
