
## 1. Requerimientos Funcionales 

- RF01 – Autenticación: El empleado (EMPLOYEE) inicia sesión con sus credenciales y recibe un token JWT para acceder a los endpoints protegidos.
- RF02 – Gestión de Clientes: Registrar, consultar, actualizar y listar clientes (nombre completo, dirección, fecha de nacimiento y teléfono).
- RF03 – Gestión de Vehículos y Categorías: Administrar la flotilla (características, categoría como Económico/Sedán/SUV, tarifa y estado actual).
- RF04 – Consulta de Disponibilidad: Visualizar vehículos disponibles para renta (excluyendo los rentados o con fallas mecánicas).
- RF05 – Registro de Rentas: Asignar un vehículo disponible a un cliente por un periodo determinado, aplicando la tarifa correspondiente y cambiando el estado del vehículo a Rentado.
- RF06 – Registro de Devoluciones: Finalizar una renta activa, registrar el estado en el que regresa el vehículo y actualizar su disponibilidad (a Disponible o a Mantenimiento/Falla mecánica según corresponda).
- RF07 – Reportes Básicos: Consultar rentas realizadas, rentas activas y disponibilidad actual de vehículos.

## 2. Reglas de Negocio 

- Unicidad de rol: En esta versión solo existe el rol EMPLOYEE y no habrá interfaz de administración de roles; debe existir al menos un empleado precargado en la base de datos.   
- Disponibilidad exclusiva: Mientras una renta esté activa, el vehículo no puede ser asignado a otra operación.   
- Bloqueo por fallas: Si un vehículo presenta fallas mecánicas, su estado impide que sea rentado hasta que sea reparado.   
- Cálculo de tarifa: El costo total de la renta se calcula multiplicando los días del periodo seleccionado por la tarifa diaria de la categoría o del vehículo.   
- Validación de fechas: La fecha de fin de la renta debe ser igual o posterior a la fecha de inicio.
- Seguridad: Todo endpoint (excepto el login) requiere un token JWT válido.   

## 3. Diagrama Entidad-Relación (ER)

```mermaid

erDiagram
EMPLEADO {
        bigint id PK
        varchar nombre_completo
        varchar numero_empleado UK
        date fecha_nacimiento
        varchar telefono
        varchar password_hash
        varchar rol
    }

    CLIENTE {
        bigint id PK
        varchar nombre_completo
        varchar direccion
        date fecha_nacimiento
        varchar telefono
    }

    CATEGORIA {
        bigint id PK
        varchar nombre UK
        decimal tarifa_diaria
    }

    VEHICULO {
        bigint id PK
        varchar marca
        varchar modelo
        int anio
        varchar placas UK
        varchar color
        varchar estado
        bigint categoria_id FK
    }

    RENTA {
        bigint id PK
        bigint cliente_id FK
        bigint vehiculo_id FK
        bigint empleado_id FK
        date fecha_inicio
        date fecha_fin
        date fecha_devolucion_real
        decimal tarifa_aplicada
        decimal monto_total
        varchar estado
    }

    CATEGORIA ||--o{ VEHICULO : clasifica
    CLIENTE ||--o{ RENTA : solicita
    VEHICULO ||--o{ RENTA : se_asigna_a
    EMPLEADO ||--o{ RENTA : registra
    

```

## 4. Pseudocódigo de los Flujos Principales

Flujo A: Registrar una Renta

```text

INICIO registrarRenta(clienteId, vehiculoId, empleadoId, fechaInicio, fechaFin)
  SI fechaFin < fechaInicio ENTONCES
    LANZAR Error("La fecha de fin no puede ser menor a la de inicio")
  FIN SI

  cliente  = buscarCliente(clienteId)
  vehiculo = buscarVehiculo(vehiculoId)
  empleado = buscarEmpleado(empleadoId)

  SI vehiculo.estado != "DISPONIBLE" ENTONCES
    LANZAR Error("El vehículo no está disponible (rentado o con falla mecánica)")
  FIN SI

  dias = (fechaFin - fechaInicio) + 1
  tarifa = vehiculo.categoria.tarifaDiaria
  montoTotal = dias * tarifa

  nuevaRenta = crearRenta(cliente, vehiculo, empleado, fechaInicio, fechaFin, tarifa, montoTotal, "ACTIVA")
  vehiculo.estado = "RENTADO"

  guardar(nuevaRenta)
  guardar(vehiculo)
  RETORNAR nuevaRenta
FIN

```

Flujo B: Registrar una Devolución

```text

INICIO registrarDevolucion(rentaId, fechaDevolucion, tieneFallaMecanica)
  renta = buscarRenta(rentaId)

  SI renta.estado != "ACTIVA" ENTONCES
    LANZAR Error("La renta ya fue finalizada anteriormente")
  FIN SI

  renta.fechaDevolucionReal = fechaDevolucion
  renta.estado = "FINALIZADA"

  vehiculo = renta.vehiculo
  SI tieneFallaMecanica == VERDADERO ENTONCES
    vehiculo.estado = "FALLA_MECANICA"
  SINO
    vehiculo.estado = "DISPONIBLE"
  FIN SI

  guardar(renta)
  guardar(vehiculo)
  RETORNAR renta
FIN

```