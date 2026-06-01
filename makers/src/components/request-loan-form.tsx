import { useForm } from "react-hook-form"
import { toast } from "sonner"
import { Loader2, Send } from "lucide-react"
import { Button } from "@/components/ui/button"
import {
  Card,
  CardContent,
  CardDescription,
  CardHeader,
  CardTitle,
} from "@/components/ui/card"
import { Input } from "@/components/ui/input"
import { Label } from "@/components/ui/label"
import { requestCredit } from "@/api/credits"
import { getApiErrorMessage } from "@/api/client"
import type { Credit } from "@/types"

interface FormValues {
  amount: number
  term: number
}

export function RequestLoanForm({ onCreated }: { onCreated: (credit: Credit) => void }) {
  const {
    register,
    handleSubmit,
    reset,
    formState: { errors, isSubmitting },
  } = useForm<FormValues>({ defaultValues: { amount: undefined, term: undefined } })

  async function onSubmit(values: FormValues) {
    try {
      const credit = await requestCredit(Number(values.amount), Number(values.term))
      toast.success("Solicitud enviada", {
        description: "Tu préstamo quedó en estado pendiente de revisión.",
      })
      reset({ amount: undefined, term: undefined })
      onCreated(credit)
    } catch (error) {
      toast.error(getApiErrorMessage(error, "No se pudo enviar la solicitud"))
    }
  }

  return (
    <Card>
      <CardHeader>
        <CardTitle>Solicitar préstamo</CardTitle>
        <CardDescription>Indica el monto y el plazo en meses.</CardDescription>
      </CardHeader>
      <CardContent>
        <form
          onSubmit={handleSubmit(onSubmit)}
          className="flex flex-col gap-4 sm:flex-row sm:items-end"
        >
          <div className="flex flex-1 flex-col gap-2">
            <Label htmlFor="amount">Monto</Label>
            <Input
              id="amount"
              type="number"
              step="0.01"
              min="1"
              placeholder="5000"
              aria-invalid={!!errors.amount}
              {...register("amount", {
                required: "Ingresa un monto",
                min: { value: 1, message: "El monto debe ser mayor a 0" },
              })}
            />
            {errors.amount && <p className="text-xs text-destructive">{errors.amount.message}</p>}
          </div>
          <div className="flex flex-1 flex-col gap-2">
            <Label htmlFor="term">Plazo (meses)</Label>
            <Input
              id="term"
              type="number"
              min="1"
              max="360"
              placeholder="24"
              aria-invalid={!!errors.term}
              {...register("term", {
                required: "Ingresa el plazo",
                min: { value: 1, message: "Mínimo 1 mes" },
                max: { value: 360, message: "Máximo 360 meses" },
              })}
            />
            {errors.term && <p className="text-xs text-destructive">{errors.term.message}</p>}
          </div>
          <Button type="submit" size="lg" disabled={isSubmitting}>
            {isSubmitting ? <Loader2 className="animate-spin" /> : <Send />}
            Enviar
          </Button>
        </form>
      </CardContent>
    </Card>
  )
}
