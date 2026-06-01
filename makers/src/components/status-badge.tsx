import { CheckCircle2, Clock, XCircle } from "lucide-react"
import { Badge } from "@/components/ui/badge"
import { STATUS_LABEL } from "@/lib/format"
import type { CreditStatus } from "@/types"

const VARIANT: Record<CreditStatus, "secondary" | "default" | "destructive"> = {
  PENDING: "secondary",
  APPROVED: "default",
  REJECTED: "destructive",
}

const ICON: Record<CreditStatus, typeof Clock> = {
  PENDING: Clock,
  APPROVED: CheckCircle2,
  REJECTED: XCircle,
}

export function StatusBadge({ status }: { status: CreditStatus }) {
  const Icon = ICON[status]
  return (
    <Badge variant={VARIANT[status]}>
      <Icon />
      {STATUS_LABEL[status]}
    </Badge>
  )
}
