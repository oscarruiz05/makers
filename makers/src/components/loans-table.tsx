import type { ReactNode } from "react"
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from "@/components/ui/table"
import { Skeleton } from "@/components/ui/skeleton"
import { StatusBadge } from "@/components/status-badge"
import { formatCurrency, formatDate } from "@/lib/format"
import type { Credit } from "@/types"

interface Props {
  credits: Credit[]
  loading?: boolean
  showApplicant?: boolean
  renderActions?: (credit: Credit) => ReactNode
  emptyMessage?: string
}

export function LoansTable({
  credits,
  loading = false,
  showApplicant = false,
  renderActions,
  emptyMessage = "No hay préstamos para mostrar.",
}: Props) {
  const colSpan = 5 + (showApplicant ? 1 : 0) + (renderActions ? 1 : 0)

  return (
    <div className="overflow-hidden rounded-lg border bg-background">
      <Table>
        <TableHeader>
          <TableRow>
            <TableHead className="w-16">#</TableHead>
            {showApplicant && <TableHead>Solicitante</TableHead>}
            <TableHead>Monto</TableHead>
            <TableHead>Plazo</TableHead>
            <TableHead>Estado</TableHead>
            <TableHead>Solicitado</TableHead>
            {renderActions && <TableHead className="text-right">Acciones</TableHead>}
          </TableRow>
        </TableHeader>
        <TableBody>
          {loading ? (
            Array.from({ length: 3 }).map((_, i) => (
              <TableRow key={i}>
                {Array.from({ length: colSpan }).map((__, j) => (
                  <TableCell key={j}>
                    <Skeleton className="h-5 w-full" />
                  </TableCell>
                ))}
              </TableRow>
            ))
          ) : credits.length === 0 ? (
            <TableRow>
              <TableCell colSpan={colSpan} className="py-10 text-center text-muted-foreground">
                {emptyMessage}
              </TableCell>
            </TableRow>
          ) : (
            credits.map((credit) => (
              <TableRow key={credit.id}>
                <TableCell className="font-medium text-muted-foreground">{credit.id}</TableCell>
                {showApplicant && <TableCell>{credit.userEmail}</TableCell>}
                <TableCell className="font-medium">{formatCurrency(credit.amount)}</TableCell>
                <TableCell>{credit.term} meses</TableCell>
                <TableCell>
                  <StatusBadge status={credit.status} />
                </TableCell>
                <TableCell className="text-muted-foreground">{formatDate(credit.createdAt)}</TableCell>
                {renderActions && (
                  <TableCell className="text-right">{renderActions(credit)}</TableCell>
                )}
              </TableRow>
            ))
          )}
        </TableBody>
      </Table>
    </div>
  )
}
