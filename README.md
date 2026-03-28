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
