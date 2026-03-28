# ParkKbus Suite

Evolución arquitectónica de ParkKbus Suite hacia un monolito modular con arquitectura hexagonal, CQRS, mensajería asíncrona, servicio de notificaciones desacoplado, API Gateway y observabilidad centralizada.

Implementa los cinco ADRs definidos en la actividad académica de Arquitectura y Diseño de Software (CORHUILA Mobility S.A.S.).

---

## Prerrequisitos

| Herramienta          | Versión mínima               |
| -------------------- | ---------------------------- |
| Java JDK             | 17                           |
| Maven                | 3.9+                         |
| Docker               | 24+ (para despliegue en k8s) |
| Kubernetes / kubectl | 1.28+ (opcional)             |

---

## Ejecución local

### 1. Compilar

```bash
./mvnw clean package -DskipTests
```

### 2. Ejecutar

```bash
./mvnw spring-boot:run
```

La aplicación inicia en `http://localhost:8080` con perfil `core` y base de datos H2 en memoria.

### 3. Consola H2 (solo desarrollo)

Disponible en `http://localhost:8080/h2-console`

- JDBC URL: `jdbc:h2:mem:parkkbusdb`
- User: `root`
- Password: `password`

---

## Ejecución de pruebas

```bash
./mvnw test
```

| Suite                           | Tests | Descripción                                      |
| ------------------------------- | ----- | ------------------------------------------------ |
| `TicketTest`                    | 1     | Lógica de dominio — cálculo de costo             |
| `ParkingCommandServiceTest`     | 2     | Command service con Mockito                      |
| `ParkkbusSuiteApplicationTests` | 1     | Smoke test — contexto Spring carga correctamente |

---

## Variables de entorno

| Variable                | Valor por defecto                  | Descripción                                                            |
| ----------------------- | ---------------------------------- | ---------------------------------------------------------------------- |
| `DB_PASSWORD`           | `password`                         | Contraseña de la base de datos                                         |
| `H2_CONSOLE_ENABLED`    | `true`                             | Habilitar consola H2 (deshabilitar en producción)                      |
| `APP_RUNTIME_ROLE`      | `core`                             | Rol de la instancia: `core` o `notification`                           |
| `RABBITMQ_HOST`         | `rabbitmq`                         | Host del broker RabbitMQ                                               |
| `RABBITMQ_PORT`         | `5672`                             | Puerto AMQP                                                            |
| `RABBITMQ_USER`         | `guest`                            | Usuario del broker                                                     |
| `RABBITMQ_PASS`         | `guest`                            | Contraseña del broker                                                  |
| `JWT_SECRET`            | `12345678901234567890123456789012` | Secreto para firma JWT (mínimo 32 caracteres)                          |
| `JWT_EXPIRATION_MS`     | `86400000`                         | Expiración del token en ms (1 día)                                     |
| `ADMIN_USER`            | `admin`                            | Usuario administrador                                                  |
| `ADMIN_PASSWORD_HASH`   | `{noop}12345`                      | Hash de contraseña (`{noop}` = texto plano, usar BCrypt en producción) |
| `MESSAGING_ENABLED`     | `false`                            | Habilitar publicación al broker RabbitMQ                               |
| `MESSAGING_EXCHANGE`    | `parkkbus.exchange`                | Nombre del exchange de integración                                     |
| `MESSAGING_ROUTING_KEY` | `parkkbus.integration`             | Routing key del exchange                                               |
| `MESSAGING_QUEUE`       | `parkkbus.integration.queue`       | Nombre de la cola de integración                                       |

---

## API — Endpoints principales

Todos los endpoints (excepto `/api/auth/login` y `/actuator/health`) requieren header:

```
Authorization: Bearer <token>
```

### Autenticación

```
POST /api/auth/login
```

### Operaciones — Command side

```
POST /api/parking/entrada?placa={placa}
POST /api/parking/salida?placa={placa}
```

### Reportes — Query side (read model independiente)

```
GET /api/parking/reportes/activos
GET /api/parking/reportes/historial?placa={placa}
```

### Notificaciones (solo instancias con `APP_RUNTIME_ROLE=notification`)

```
POST /api/notifications
```

### Observabilidad

```
GET /actuator/health
GET /actuator/prometheus
```

Ver [test-api.http](test-api.http) para ejemplos completos listos para ejecutar con IntelliJ HTTP Client o VS Code REST Client.

---

## Despliegue en Kubernetes

```bash
# Desplegar core, notificaciones, RabbitMQ e Ingress
kubectl apply -f k8s-deployment.yaml

# Desplegar stack de observabilidad (Prometheus, Grafana, Loki, Promtail)
kubectl apply -f k8s-observability.yaml
```

Acceso via Ingress en `http://parkkbus.local`.

| Servicio       | URL                                       |
| -------------- | ----------------------------------------- |
| API core       | `http://parkkbus.local/api/parking`       |
| API auth       | `http://parkkbus.local/api/auth`          |
| Notificaciones | `http://parkkbus.local/api/notifications` |
| Grafana        | `http://<node-ip>:3000`                   |
| Prometheus     | `http://<node-ip>:9090`                   |

---

## Estructura del proyecto

```
park-kbus/
│
├── Dockerfile                          # Imagen Docker de la aplicación
├── pom.xml                             # Dependencias Maven (Spring Boot 3, AMQP, Actuator, JWT)
├── README.md                           # Documentación principal del proyecto
├── test-api.http                       # Peticiones HTTP de prueba (IntelliJ / VS Code)
├── k8s-deployment.yaml                 # Despliegue Kubernetes: core, notificaciones, RabbitMQ, Ingress
├── k8s-observability.yaml              # Stack de observabilidad: Prometheus, Grafana, Loki, Promtail
│
├── src/
│   ├── main/
│   │   ├── java/com/parkkbus/
│   │   │   │
│   │   │   ├── ParkkbusSuiteApplication.java          # Punto de entrada Spring Boot
│   │   │   │
│   │   │   ├── domain/                                # ── CAPA DE DOMINIO ──────────────────
│   │   │   │   ├── model/
│   │   │   │   │   └── Ticket.java                    # Entidad de negocio (sin JPA, lógica pura)
│   │   │   │   ├── event/
│   │   │   │   │   ├── VehicleEnteredEvent.java        # Evento: vehículo ingresó
│   │   │   │   │   └── VehicleExitedEvent.java         # Evento: vehículo salió
│   │   │   │   └── repository/
│   │   │   │       └── TicketRepository.java           # Puerto de salida (interfaz, sin framework)
│   │   │   │
│   │   │   ├── application/                           # ── CAPA DE APLICACIÓN ───────────────
│   │   │   │   ├── command/
│   │   │   │   │   └── ParkingCommandService.java      # Casos de uso de escritura (CQRS Command)
│   │   │   │   ├── query/
│   │   │   │   │   ├── ParkingQueryService.java        # Casos de uso de lectura (CQRS Query)
│   │   │   │   │   └── dto/
│   │   │   │   │       └── ParkingReadItem.java        # DTO de respuesta del read model
│   │   │   │   ├── port/
│   │   │   │   │   └── out/
│   │   │   │   │       └── DomainEventPublisher.java   # Puerto de salida para publicar eventos
│   │   │   │   └── service/
│   │   │   │       └── ParkingService.java             # Servicio de aplicación (legado)
│   │   │   │
│   │   │   └── infrastructure/                        # ── CAPA DE INFRAESTRUCTURA ──────────
│   │   │       ├── config/
│   │   │       │   └── BeanConfiguration.java          # Wiring manual de beans
│   │   │       │
│   │   │       ├── persistence/                        # Adaptador de persistencia JPA
│   │   │       │   ├── TicketEntity.java               # Entidad JPA (@Entity)
│   │   │       │   ├── JpaTicketRepository.java        # Repositorio Spring Data JPA
│   │   │       │   ├── TicketPersistenceAdapter.java   # Adaptador: implementa TicketRepository
│   │   │       │   └── readmodel/
│   │   │       │       ├── ParkingReadModelEntity.java     # Entidad JPA del modelo de lectura
│   │   │       │       └── ParkingReadModelRepository.java # Repositorio del read model (CQRS)
│   │   │       │
│   │   │       ├── events/                             # Publicación y proyección de eventos
│   │   │       │   ├── SpringDomainEventPublisher.java  # Implementa DomainEventPublisher con Spring
│   │   │       │   └── ParkingReadModelProjector.java   # Proyecta eventos → read model (CQRS)
│   │   │       │
│   │   │       ├── messaging/                          # Mensajería asíncrona RabbitMQ
│   │   │       │   ├── IntegrationEvent.java            # DTO del evento de integración
│   │   │       │   ├── IntegrationEventBridge.java      # Puente: eventos dominio → integración
│   │   │       │   ├── IntegrationEventPublisher.java   # Productor RabbitMQ (con fallback local)
│   │   │       │   ├── MessagingProperties.java         # Propiedades app.messaging.*
│   │   │       │   └── RabbitMessagingConfig.java       # Exchange, Queue, Binding, Converter
│   │   │       │
│   │   │       ├── notification/                       # Módulo de notificaciones desacoplado
│   │   │       │   ├── NotificationService.java         # Puerto interno de notificaciones
│   │   │       │   ├── DefaultNotificationService.java  # Implementación (log / email simulado)
│   │   │       │   ├── NotificationMessage.java         # DTO de mensaje de notificación
│   │   │       │   ├── NotificationBrokerConsumer.java  # Consumidor RabbitMQ [role=notification]
│   │   │       │   └── NotificationIntegrationConsumer.java # Consumidor de eventos internos
│   │   │       │
│   │   │       ├── rest/                               # Controladores REST
│   │   │       │   ├── ParkingController.java           # /api/parking (entrada, salida, reportes)
│   │   │       │   ├── AuthController.java              # /api/auth/login (JWT)
│   │   │       │   └── NotificationController.java      # /api/notifications [role=notification]
│   │   │       │
│   │   │       └── security/                           # Seguridad JWT stateless
│   │   │           ├── SecurityConfig.java              # Filtro de rutas, CSRF off, sesión stateless
│   │   │           ├── JwtFilter.java                   # Filtro que valida el token en cada request
│   │   │           └── JwtUtils.java                    # Generación y validación de tokens JWT
│   │   │
│   │   └── resources/
│   │       └── application.properties                 # Configuración con soporte de env vars
│   │
│   └── test/
│       └── java/com/parkkbus/
│           ├── TicketTest.java                         # Test unitario: lógica de dominio (Ticket)
│           ├── ParkingCommandServiceTest.java          # Test unitario: command service con Mockito
│           └── ParkkbusSuiteApplicationTests.java      # Smoke test: contexto Spring carga OK
│
└── docs/
    ├── actividad-arquit.md             # Enunciado de la actividad académica
    ├── adr.md                          # 5 Architecture Decision Records completos
    ├── adr-evidencias.md               # Mapeo ADR → clases y archivos del proyecto
    ├── diagramas-arquitectura.md       # Diagramas Mermaid: hexagonal, secuencia, k8s
    ├── solucion-propuesta.md           # Diagnóstico AS-IS y propuesta TO-BE
    └── sustentacion-proyecto.md        # Sustentación técnica del proyecto
```

### Resumen por capa

| Capa                | Package            | Responsabilidad                                                                  |
| ------------------- | ------------------ | -------------------------------------------------------------------------------- |
| **Dominio**         | `domain.*`         | Entidades, eventos y puertos. Sin dependencias externas. Lógica pura de negocio. |
| **Aplicación**      | `application.*`    | Casos de uso. Orquesta el dominio. Separa Command (escritura) y Query (lectura). |
| **Infraestructura** | `infrastructure.*` | Adaptadores técnicos: JPA, RabbitMQ, REST, JWT, notificaciones, observabilidad.  |
| **Tests**           | `src/test`         | Pruebas unitarias (Mockito) y smoke test de contexto Spring.                     |
| **Despliegue**      | `k8s-*.yaml`       | Manifiestos Kubernetes con Deployments, Services, Ingress y observabilidad.      |
| **Docs**            | `docs/`            | ADRs, diagramas, análisis AS-IS/TO-BE y sustentación.                            |

---
