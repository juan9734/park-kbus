# Evidencias por ADR

## ADR-01 - CQRS

- Separacion de servicios:
  - `application.command.ParkingCommandService`
  - `application.query.ParkingQueryService`
- Modelo de lectura:
  - `infrastructure.persistence.readmodel.ParkingReadModelEntity`
  - `infrastructure.persistence.readmodel.ParkingReadModelRepository`
- Proyeccion por eventos:
  - `infrastructure.events.ParkingReadModelProjector`

## ADR-02 - Mensajeria asincrona

- Publicador:
  - `infrastructure.messaging.IntegrationEventPublisher`
- Consumidor broker:
  - `infrastructure.notification.NotificationBrokerConsumer`
- Bridge de eventos de dominio:
  - `infrastructure.messaging.IntegrationEventBridge`
- Configuracion de broker:
  - `infrastructure.messaging.RabbitMessagingConfig`
  - propiedades `app.messaging.*`
  - despliegue `rabbitmq-deployment` en `k8s-deployment.yaml`

## ADR-03 - Servicio de notificaciones

- Modulo desacoplado:
  - `infrastructure.notification.*`
- API dedicada:
  - `infrastructure.rest.NotificationController`
- Consumidor asincrono:
  - `infrastructure.notification.NotificationBrokerConsumer`
- Despliegue separado:
  - `notification-deployment` + `notification-service` en `k8s-deployment.yaml`

## ADR-04 - API Gateway

- Entrada unica en Kubernetes:
  - `k8s-deployment.yaml` (objeto Ingress `parkkbus-gateway`)
- Enrutamiento separado:
  - `/api/parking` y `/api/auth` al core
  - `/api/notifications` al servicio de notificaciones

## ADR-05 - Observabilidad

- Dependencias:
  - Actuator
  - Prometheus registry
- Endpoints:
  - `/actuator/health`
  - `/actuator/prometheus`
- Stack de monitoreo:
  - `k8s-observability.yaml` con Prometheus + Grafana
- Centralizacion de logs:
  - Loki (`loki-deployment`)
  - Promtail (`promtail-daemonset`)
  - datasource Loki provisionado automaticamente en Grafana

## Pruebas

- Unitarias:
  - `TicketTest`
  - `ParkingCommandServiceTest`
- Smoke:
  - `ParkkbusSuiteApplicationTests`
