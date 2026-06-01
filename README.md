# Sistema de Gestión de Préstamos Bancarios

Aplicación full-stack para solicitar, aprobar/rechazar y consultar préstamos
bancarios. Se compone de dos proyectos:

| Carpeta | Descripción | Stack |
|---------|-------------|-------|
| [`makers-api/`](makers-api) | API REST (backend) | Spring Boot 4 · Java 25 · Spring Security (JWT) · Spring Data JPA · PostgreSQL · Caffeine |
| [`makers/`](makers) | Interfaz web (frontend) | React 19 · Vite · TypeScript · Tailwind v4 · shadcn/ui |

Cada proyecto tiene su propio README con más detalle:
[backend](makers-api/README.md) · [frontend](makers/README.md).

---

## ¿Qué hace?

- **Usuarios**: se registran, inician sesión, solicitan préstamos (monto + plazo)
  y consultan el estado de sus solicitudes (Pendiente / Aprobado / Rechazado).
- **Administradores**: ven todas las solicitudes y las aprueban o rechazan.
- La seguridad garantiza que **solo los administradores** puedan aprobar/rechazar.

---


El backend aplica **arquitectura hexagonal** (dominio / aplicación / infraestructura)
y el frontend consume la API mediante un cliente axios con JWT.

---

## Puesta en marcha

### Requisitos

- Java 25 y (opcional) PostgreSQL en `localhost:5432` con una base de datos `makers`.
- Node.js + pnpm.

### 1) Backend

```bash
cd makers-api
./gradlew bootRun          # API en http://localhost:8080
```

Al arrancar se crean dos usuarios de prueba (ver tabla abajo). Para los tests:

```bash
./gradlew test             # usa H2 en memoria, no requiere PostgreSQL
```

> La base de datos se configura en `makers-api/src/main/resources/application.properties`.

### 2) Frontend

```bash
cd makers
pnpm install
cp .env.example .env       # ajusta VITE_API_URL si hace falta
pnpm dev                   # web en http://localhost:5173
```

---

## Usuarios de prueba

Creados automáticamente por el backend al iniciar:

| Rol     | Email              | Password   |
|---------|--------------------|------------|
| Admin   | `admin@makers.com` | `Admin123` |
| Usuario | `user@makers.com`  | `User1234` |

También puedes registrar un usuario nuevo (se crea con rol `ROLE_USER`).
En la pantalla de login hay botones para entrar directamente con estas cuentas.

---

## Endpoints principales de la API

| Método | Ruta                          | Acceso        | Descripción                    |
|--------|-------------------------------|---------------|--------------------------------|
| POST   | `/api/auth/register`          | Público       | Registrar usuario              |
| POST   | `/api/auth/login`             | Público       | Iniciar sesión (devuelve JWT)  |
| POST   | `/api/credits`                | Autenticado   | Solicitar préstamo             |
| GET    | `/api/credits/me`             | Autenticado   | Mis préstamos                  |
| GET    | `/api/credits/{id}`           | Dueño o Admin | Detalle de un préstamo         |
| GET    | `/api/credits`                | Admin         | Todos los préstamos            |
| PATCH  | `/api/credits/{id}/approve`   | Admin         | Aprobar préstamo               |
| PATCH  | `/api/credits/{id}/reject`    | Admin         | Rechazar préstamo              |
| GET    | `/api/users`                  | Admin         | Listar usuarios                |

Autenticación: incluir el token en la cabecera `Authorization: Bearer <jwt>`.

---

## Características técnicas

**Backend**
- Arquitectura hexagonal (puertos y adaptadores).
- Spring Security + JWT; aprobación/rechazo restringido a administradores.
- Transacciones en los cambios de estado de los préstamos.
- Caché (Caffeine) en las lecturas de préstamos, con invalidación al escribir.
- Validación con Hibernate Validator y manejo global de errores (respuestas JSON claras).
- Tests unitarios (JUnit 5 + Mockito) de las operaciones críticas.

**Frontend**
- Rutas protegidas y vista según el rol (usuario / administrador).
- Sesión con JWT persistida en `localStorage` e interceptor de axios.
- Componentes de shadcn/ui; notificaciones con toasts; diálogos de confirmación.
- Configuración por variables de entorno (`.env`), sin valores quemados.
