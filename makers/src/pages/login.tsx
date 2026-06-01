import { useForm } from "react-hook-form"
import { Link, useNavigate } from "react-router-dom"
import { toast } from "sonner"
import { Landmark, Loader2, ShieldCheck, User } from "lucide-react"
import { Button } from "@/components/ui/button"
import {
  Card,
  CardContent,
  CardDescription,
  CardFooter,
  CardHeader,
  CardTitle,
} from "@/components/ui/card"
import { Input } from "@/components/ui/input"
import { Label } from "@/components/ui/label"
import { Separator } from "@/components/ui/separator"
import { useAuth } from "@/context/auth-context"
import { getApiErrorMessage } from "@/api/client"

interface FormValues {
  email: string
  password: string
}

interface DemoUser {
  role: string
  email: string
  password: string
  icon: typeof ShieldCheck
}

const DEMO_USERS: DemoUser[] = (
  [
    {
      role: "Administrador",
      icon: ShieldCheck,
      email: import.meta.env.VITE_DEMO_ADMIN_EMAIL,
      password: import.meta.env.VITE_DEMO_ADMIN_PASSWORD,
    },
    {
      role: "Usuario",
      icon: User,
      email: import.meta.env.VITE_DEMO_USER_EMAIL,
      password: import.meta.env.VITE_DEMO_USER_PASSWORD,
    },
  ] as Array<{ role: string; icon: typeof ShieldCheck; email?: string; password?: string }>
).filter((u): u is DemoUser => Boolean(u.email && u.password))

export function LoginPage() {
  const { login } = useAuth()
  const navigate = useNavigate()
  const {
    register,
    handleSubmit,
    setValue,
    formState: { errors, isSubmitting },
  } = useForm<FormValues>({ defaultValues: { email: "", password: "" } })

  async function doLogin(values: FormValues) {
    await login(values.email, values.password)
    toast.success("Sesión iniciada")
    navigate("/", { replace: true })
  }

  async function onSubmit(values: FormValues) {
    try {
      await doLogin(values)
    } catch (error) {
      toast.error(getApiErrorMessage(error, "No se pudo iniciar sesión"))
    }
  }

  async function quickLogin(email: string, password: string) {
    setValue("email", email)
    setValue("password", password)
    try {
      await doLogin({ email, password })
    } catch (error) {
      toast.error(getApiErrorMessage(error, "No se pudo iniciar sesión"))
    }
  }

  return (
    <div className="flex min-h-screen items-center justify-center bg-muted/30 p-4">
      <Card className="w-full max-w-sm">
        <CardHeader className="items-center text-center">
          <div className="mb-2 flex size-10 items-center justify-center rounded-xl bg-primary text-primary-foreground">
            <Landmark className="size-5" />
          </div>
          <CardTitle>Makers</CardTitle>
          <CardDescription>Ingresa para gestionar tus préstamos</CardDescription>
        </CardHeader>
        <form onSubmit={handleSubmit(onSubmit)}>
          <CardContent className="flex flex-col gap-4">
            <div className="flex flex-col gap-2">
              <Label htmlFor="email">Correo</Label>
              <Input
                id="email"
                type="email"
                placeholder="tucorreo@makers.com"
                aria-invalid={!!errors.email}
                {...register("email", { required: "El correo es obligatorio" })}
              />
              {errors.email && (
                <p className="text-xs text-destructive">{errors.email.message}</p>
              )}
            </div>
            <div className="flex flex-col gap-2">
              <Label htmlFor="password">Contraseña</Label>
              <Input
                id="password"
                type="password"
                placeholder="••••••••"
                aria-invalid={!!errors.password}
                {...register("password", { required: "La contraseña es obligatoria" })}
              />
              {errors.password && (
                <p className="text-xs text-destructive">{errors.password.message}</p>
              )}
            </div>
          </CardContent>
          <CardFooter className="mt-2 flex flex-col gap-3">
            <Button type="submit" className="w-full" size="lg" disabled={isSubmitting}>
              {isSubmitting && <Loader2 className="animate-spin" />}
              Iniciar sesión
            </Button>
            <p className="text-center text-sm text-muted-foreground">
              ¿No tienes cuenta?{" "}
              <Link to="/register" className="font-medium text-foreground underline-offset-4 hover:underline">
                Regístrate
              </Link>
            </p>
          </CardFooter>
        </form>

        {DEMO_USERS.length > 0 && (
        <CardContent className="flex flex-col gap-3">
          <div className="flex items-center gap-3">
            <Separator className="flex-1" />
            <span className="text-xs text-muted-foreground">Cuentas de prueba</span>
            <Separator className="flex-1" />
          </div>
          <div className="grid gap-2">
            {DEMO_USERS.map((u) => {
              const Icon = u.icon
              return (
                <Button
                  key={u.email}
                  type="button"
                  variant="outline"
                  size="lg"
                  className="h-auto justify-start py-2"
                  disabled={isSubmitting}
                  onClick={() => void quickLogin(u.email, u.password)}
                >
                  <Icon />
                  <span className="flex flex-col items-start leading-tight">
                    <span className="text-sm font-medium">{u.role}</span>
                    <span className="text-xs text-muted-foreground">
                      {u.email} · {u.password}
                    </span>
                  </span>
                </Button>
              )
            })}
          </div>
          <p className="text-center text-xs text-muted-foreground">
            Haz clic en una cuenta para entrar directamente.
          </p>
        </CardContent>
        )}
      </Card>
    </div>
  )
}
