# SaborGournet - Sistema de Gestión de Restaurante

Sistema de gestión para restaurante que permite administrar clientes, mesas, usuarios y auditoría de operaciones.

## Requisitos
- Java 21
- Maven 3.9+
- MySQL 8

## Clonación
```bash
git clone https://github.com/USER/SaborGourmet.git
cd SaborGourmet
```

## Configuración

### 1. Base de datos
Ejecutar estos scripts dentro del cliente de MySQL (CLI o Workbench):
```sql
SOURCE src/main/resources/db/squema.sql;
SOURCE src/main/resources/db/seed.sql;
```
Nota: El script `squema.sql` crea toda la estructura requerida (incluye `id_cliente` y su FK en `mesa`).

### 2. application.properties
El puerto configurado es **9095**. Ajustar credenciales MySQL si es necesario.

## Ejecutar
- Opción 1 (rápida):
  ```bash
  mvn spring-boot:run
  ```
- Opción 2 (JAR):
  ```bash
  mvn clean package -DskipTests
  java -jar target/SaborGournet-0.0.1-SNAPSHOT.jar
  ```

Abrir: **http://localhost:9095**

## Credenciales de acceso

Los usuarios se crean automáticamente al iniciar la aplicación:

**Administrador:**
- Correo: `admin@saborgourmet.com`
- Contraseña: `password`
- Dashboard: `/dashboard/admin`

**Mesero:**
- Correo: `mozo1@saborgourmet.com`
- Contraseña: `password`
- Dashboard: `/dashboard/mozo`

## Funcionalidades por Rol

### ROL: MOZO (Mesero)
**Dashboard:** `/dashboard/mozo` - Vista en tiempo real de mesas

**Funcionalidades:**
- ✅ **RF3:** Ver estado de todas las mesas en tiempo real (disponibles, ocupadas, reservadas)
- ✅ **RF2:** Asignar mesas disponibles a clientes con un clic
- ✅ **RF2:** Liberar mesas ocupadas al finalizar servicio
- ✅ **RF1:** Registrar nuevos clientes (opcional para atención rápida)
- ✅ **RF1:** Ver lista de clientes recientes
- 🔄 Auto-refresh cada 30 segundos para actualizar estado de mesas

**Flujo de trabajo:**
1. Ver dashboard con mesas en tiempo real (tarjetas con colores según estado)
2. Registrar cliente (opcional) desde panel lateral
3. Asignar mesa disponible (botón verde) → cambia a OCUPADA (rojo)
4. Al finalizar servicio, liberar mesa → vuelve a DISPONIBLE

### ROL: ADMIN (Administrador)
**Dashboard:** `/dashboard/admin` - Panel completo de control

**Funcionalidades:**
- ✅ **RF1:** Registrar y consultar clientes
- ✅ **RF2:** Asignar y liberar mesas
- ✅ **RF3:** Ver mesas disponibles en tiempo real
- ✅ **RF16:** Crear usuarios y asignar roles (Admin, Mozo, Cocinero, Cajero)
- ✅ **RF17:** Consultar bitácora completa de auditoría
- ✅ **RF18:** Control de accesos según rol

**Dashboard incluye:**
- Estadísticas en tiempo real (total mesas, disponibles, ocupadas, clientes)
- Accesos rápidos a todas las funcionalidades
- Menú de navegación completo (Clientes, Mesas, Usuarios, Bitácora)
- Acciones rápidas (crear cliente, mesa, usuario)

## Seguridad y Autorización (RF18)

| Ruta | Método(s) | Roles permitidos |
|------|-----------|------------------|
| `/login` | GET | Público |
| `/clientes/**` | Todos | ADMIN, MOZO |
| `/mesas` | GET | ADMIN, MOZO |
| `/mesas/nuevo` | GET | ADMIN |
| `/mesas` | POST | ADMIN |
| `/mesas/{id}/editar` | GET | ADMIN |
| `/mesas/{id}` | POST | ADMIN |
| `/mesas/{id}/asignar` | GET, POST | ADMIN, MOZO |
| `/mesas/{id}/liberar` | POST | ADMIN, MOZO |
| `/usuarios/**` | Todos | ADMIN |
| `/bitacora/**` | Todos | ADMIN |

## Reglas del negocio

### Asignación de mesas
- Bloqueo pesimista de escritura (`PESSIMISTIC_WRITE`)
- Validación de estado `DISPONIBLE` antes de asignar
- Control de concurrencia: si dos usuarios intentan asignar la misma mesa simultáneamente, solo uno tendrá éxito
- Registro automático en bitácora con usuario, fecha/hora y descripción

### Bitácora de auditoría (RF17)
Registra todas las acciones críticas:
- Creación/edición/inactivación de clientes
- Creación/edición de mesas
- Asignación/liberación de mesas
- Gestión de usuarios

Cada registro incluye:
- ID usuario que realizó la acción
- Entidad afectada
- Tipo de acción
- Descripción detallada
- Timestamp automático

## Estructura del proyecto

```
src/main/java/com/tecsup/SaborGournet/
├── aop/             BitacoraAspect
├── config/          SecurityConfig
├── controller/      ClienteController, MesaController, UsuarioController, BitacoraController
├── dto/             ClienteForm, MesaForm, UsuarioForm
├── entity/          Cliente, Mesa, Usuario, Bitacora
├── repository/      Repositories con pessimistic lock
├── service/         Business logic
└── exception/       GlobalExceptionHandler

src/main/resources/
├── templates/       Thymeleaf views (layout, clientes, mesas, usuarios, bitacora)
├── db/              squema.sql, seed.sql
└── application.properties
```

## Tests
```bash
mvn test
```

Incluye tests unitarios con Mockito para:
- Mesa disponible → asignación exitosa
- Mesa no disponible → excepción controlada
- Bloqueo concurrente → manejo de conflicto

## Generar hash BCrypt
```java
new BCryptPasswordEncoder().encode("tu_password");
```

## Troubleshooting - Problemas de Login

### Si no puedes iniciar sesión:

**1. Verificar que la base de datos tiene los usuarios correctos:**
```sql
USE saborgourmet;
SELECT id_usuario, correo, rol, estado, SUBSTRING(password, 1, 10) as pwd_prefix FROM usuario;
```

**2. Si la tabla está vacía o tiene datos incorrectos:**
Vuelve a sembrar los usuarios:
```sql
DELETE FROM usuario;
SOURCE src/main/resources/db/seed.sql;
```

**3. Verificar que el campo es `correo` y no `nombre_usuario`:**
```sql
DESCRIBE usuario;
```

**4. Si la columna se llama `nombre_usuario`, cambiarla a `correo`:**
```sql
ALTER TABLE usuario CHANGE COLUMN nombre_usuario correo VARCHAR(100) UNIQUE NOT NULL;
```

**5. Limpiar y reinsertar usuarios:**
```sql
DELETE FROM usuario;
SOURCE src/main/resources/db/seed.sql;
```

### Errores comunes:

**Error: "Usuario no encontrado o inactivo"**
- Verifica que el usuario existe y su estado es 'ACTIVO'
- Verifica que estás usando el correo completo (ej: admin@saborgourmet.com)

**Error: "Bad credentials"**
- La contraseña debe ser "password" (sin comillas)
- Verifica que el hash BCrypt en la BD sea: `$2a$10$7EqJtq98hPqEX7fNZaFWoOaumaSYpj0uJ8i4prnpo2G0o83r8f6Hm`

**La página de login muestra el navbar:**
- Esto está corregido. La página de login ahora es standalone sin navbar.
- Si aún ves el navbar, limpia caché del navegador (Ctrl+Shift+R)

### Verificación rápida:
```bash
# 1. Limpiar compilación
mvn clean

# 2. Compilar
mvn compile

# 3. Ejecutar
mvn spring-boot:run

# 4. Probar en: http://localhost:9095/login
```
