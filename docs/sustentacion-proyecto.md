# Documento de Sustentacion - Parkkbus Suite

## 1. Objetivo del documento

Este documento resume y justifica la evolucion arquitectonica implementada en Parkkbus Suite, alineada con la actividad academica y con los cinco Architecture Decision Records (ADR) definidos.

Se presenta:

- composicion tecnica del proyecto,
- decisiones implementadas,
- evidencia por ADR,
- forma de ejecucion y validacion,
- guion sugerido para sustentacion.

## 2. Resumen del proyecto

Parkkbus Suite es una aplicacion Spring Boot con Maven evolucionada hacia un enfoque DDD + arquitectura hexagonal, incorporando separacion de responsabilidades operacionales y de observabilidad.

La solucion actual integra:

- Command/Query separados para operaciones transaccionales y de consulta,
- mensajeria asincrona para desacoplar integraciones,
- servicio de notificaciones con despliegue separado,
- entrada unica a traves de Ingress (gateway a nivel de plataforma),
- monitoreo y logs centralizados con stack de observabilidad.

## 3. Composicion del proyecto

### 3.1 Estructura por capas

- Capa de dominio:
  - entidades y reglas de negocio (Ticket)
  - eventos de dominio
  - puertos de repositorio

- Capa de aplicacion:
  - Command side para escrituras
  - Query side para lecturas
  - puertos de salida para publicacion de eventos

- Capa de infraestructura:
  - REST controllers
  - seguridad JWT
  - persistencia JPA
  - mensajeria RabbitMQ
  - notificaciones
  - proyecciones read model

### 3.2 Archivos clave por responsabilidad

- Arranque y configuracion principal:
  - src/main/java/com/parkkbus/ParkkbusSuiteApplication.java
  - src/main/resources/application.properties

- Command y Query:
  - src/main/java/com/parkkbus/application/command/ParkingCommandService.java
  - src/main/java/com/parkkbus/application/query/ParkingQueryService.java

- Dominio y eventos:
  - src/main/java/com/parkkbus/domain/model/Ticket.java
  - src/main/java/com/parkkbus/domain/event/VehicleEnteredEvent.java
  - src/main/java/com/parkkbus/domain/event/VehicleExitedEvent.java

- Read model y proyecciones:
  - src/main/java/com/parkkbus/infrastructure/persistence/readmodel/ParkingReadModelEntity.java
  - src/main/java/com/parkkbus/infrastructure/persistence/readmodel/ParkingReadModelRepository.java
  - src/main/java/com/parkkbus/infrastructure/events/ParkingReadModelProjector.java

- Mensajeria:
  - src/main/java/com/parkkbus/infrastructure/messaging/RabbitMessagingConfig.java
  - src/main/java/com/parkkbus/infrastructure/messaging/IntegrationEventPublisher.java
  - src/main/java/com/parkkbus/infrastructure/messaging/IntegrationEventBridge.java

- Notificaciones:
  - src/main/java/com/parkkbus/infrastructure/notification/NotificationBrokerConsumer.java
  - src/main/java/com/parkkbus/infrastructure/rest/NotificationController.java

- Seguridad:
  - src/main/java/com/parkkbus/infrastructure/security/SecurityConfig.java
  - src/main/java/com/parkkbus/infrastructure/security/JwtFilter.java
  - src/main/java/com/parkkbus/infrastructure/security/JwtUtils.java

- Despliegue y observabilidad:
  - k8s-deployment.yaml
  - k8s-observability.yaml
  - Dockerfile

- Evidencias y soporte:
  - docs/adr-evidencias.md
  - test-api.http
  - README.md

## 4. Decisiones y cumplimiento por ADR

## ADR-01 - Separacion de reportes mediante CQRS

### Implementacion

- Se separaron casos de uso de escritura (command) y lectura (query).
- Se implemento un modelo de lectura independiente (parking_read_model).
- Se sincroniza read model por eventos de dominio.

### Evidencia tecnica

- ParkingCommandService y ParkingQueryService en capas separadas.
- ParkingReadModelProjector proyecta eventos a modelo de lectura.
- Endpoints de reportes consumen query side.

### Criterio cubierto

- Operaciones de lectura y escritura separadas.
- Reportes sobre modelo de lectura independiente.

## ADR-02 - Mensajeria asincrona para integraciones externas

### Implementacion

- Se introdujo broker RabbitMQ como canal de integracion.
- El core publica eventos de integracion.
- El procesamiento de notificaciones consume eventos de forma asincrona.

### Evidencia tecnica

- RabbitMessagingConfig configura exchange, queue, binding y listeners.
- IntegrationEventPublisher publica eventos al broker.
- NotificationBrokerConsumer consume eventos desde la cola.

### Criterio cubierto

- Integraciones desacopladas del flujo principal.
- Productor y consumidor de mensajes implementados.

## ADR-03 - Extraccion del servicio de notificaciones

### Implementacion

- Se separo el despliegue de notificaciones en su propio Deployment/Service.
- Se usa APP_RUNTIME_ROLE para activar componentes por rol.
- El endpoint de notificaciones queda activo en el servicio de notificaciones.

### Evidencia tecnica

- notification-deployment y notification-service en k8s-deployment.yaml.
- NotificationController condicionado al rol notification.

### Criterio cubierto

- Servicio separado con comunicacion desacoplada.

## ADR-04 - Introduccion de API Gateway

### Implementacion

- Se configura entrada unica por Ingress.
- Se enrutan paths segun capacidad:
  - /api/auth y /api/parking hacia core,
  - /api/notifications hacia servicio de notificaciones.

### Evidencia tecnica

- Objeto Ingress parkkbus-gateway en k8s-deployment.yaml.

### Criterio cubierto

- Clientes consumen a traves de un punto de entrada unico.
- Rutas centralizadas y documentadas.

## ADR-05 - Centralizacion de observabilidad y monitoreo

### Implementacion

- Metricas centralizadas con Prometheus.
- Dashboards y exploracion en Grafana.
- Logs centralizados con Loki + Promtail.
- Datasources provisionadas automaticamente en Grafana.

### Evidencia tecnica

- k8s-observability.yaml contiene Prometheus, Grafana, Loki y Promtail.
- Scrape de /actuator/prometheus para core y notification.

### Criterio cubierto

- Metricas disponibles.
- Dashboards habilitados.
- Logs centralizados funcionando.

## 5. Seguridad aplicada

- JWT con secreto configurable por entorno.
- Filtro JWT stateless en requests protegidos.
- Credenciales administrativas externalizadas en propiedades.
- Endpoint de notificaciones restringido al rol de runtime notification.

## 6. Pruebas y validacion

### 6.1 Pruebas automatizadas

- Unitarias:
  - src/test/java/com/parkkbus/TicketTest.java
  - src/test/java/com/parkkbus/ParkingCommandServiceTest.java

- Smoke test de contexto:
  - src/test/java/com/parkkbus/ParkkbusSuiteApplicationTests.java

### 6.2 Validacion funcional manual

- Coleccion HTTP de validacion:
  - test-api.http

- Flujo recomendado:
  - login,
  - registrar entrada,
  - registrar salida,
  - consultar reportes,
  - enviar notificacion,
  - revisar health endpoint.

## 7. Despliegue y ejecucion

### 7.1 Local

1. Ejecutar pruebas:

./mvnw clean test

2. Levantar aplicacion:

./mvnw spring-boot:run

### 7.2 Kubernetes

1. Desplegar arquitectura principal:

kubectl apply -f k8s-deployment.yaml

2. Desplegar observabilidad:

kubectl apply -f k8s-observability.yaml

3. Verificar recursos:

kubectl get pods
kubectl get svc
kubectl get ingress

## 8. Guion sugerido para sustentacion

### 8.1 Estructura (7 a 10 minutos)

1. Problema inicial y necesidad de evolucion.
2. Arquitectura resultante por capas y componentes.
3. Recorrido ADR por ADR con evidencia puntual.
4. Demo tecnica corta:
   - flujo funcional,
   - mensajeria,
   - gateway,
   - monitoreo y logs.
5. Cierre con beneficios y limitaciones.

### 8.2 Mensaje de cierre sugerido

La solucion no solo agrega tecnologia; reduce acoplamiento, mejora resiliencia, permite escalar capacidades especificas y aporta observabilidad operacional con trazabilidad de eventos y logs.

## 9. Riesgos y mejoras futuras

- Reemplazar credenciales de ejemplo por secretos productivos gestionados en Kubernetes.
- Fortalecer pruebas de integracion para validacion end-to-end de broker.
- Añadir dashboards funcionales preconfigurados por dominio de negocio.
- Incorporar trazabilidad distribuida con OpenTelemetry si el alcance evoluciona.

## 10. Anexo de trazabilidad

Para trazabilidad de entrega, este documento se complementa con:

- docs/adr-evidencias.md
- README.md
- k8s-deployment.yaml
- k8s-observability.yaml
- test-api.http

## 11. Guion de exposicion (integrado)

### 11.1 Version corta (3 minutos)

#### 1. Apertura (20-30s)

Este proyecto corresponde a la evolucion arquitectonica de Parkkbus Suite. El objetivo fue mejorar escalabilidad, resiliencia, desacoplamiento y observabilidad, implementando los 5 ADR definidos en la actividad.

#### 2. Que se implemento (1m 20s)

Primero, ADR-01: separamos Command y Query con CQRS parcial. Las escrituras van por servicios de comando y los reportes por un modelo de lectura independiente actualizado por eventos.

Segundo, ADR-02: introdujimos mensajeria asincrona con RabbitMQ para desacoplar integraciones del flujo principal.

Tercero, ADR-03: extraimos notificaciones en despliegue separado por rol de runtime, de modo que el core no depende de notificaciones para operar.

Cuarto, ADR-04: configuramos una entrada unica con Ingress como gateway, centralizando rutas.

Quinto, ADR-05: centralizamos observabilidad con metricas y logs usando Prometheus, Grafana, Loki y Promtail.

#### 3. Evidencia tecnica (50s)

Se valido con pruebas Maven en verde, endpoints funcionales de entrada/salida/reportes/notificaciones, proyeccion del read model por eventos, despliegues separados en Kubernetes, y monitoreo con dashboard y consulta de logs centralizados.

#### 4. Cierre (20s)

Con esto pasamos de una base acoplada a una arquitectura mas evolutiva y resiliente, alineada con los ADR del taller y lista para sustentacion tecnica.

### 11.2 Version completa (8 minutos)

#### 1. Contexto y problema (1 min)

Parkkbus crecio en complejidad y necesitaba evolucionar sin perder operacion. El riesgo principal era el acoplamiento entre operaciones criticas, integraciones externas y reporteria. La solucion debia aplicar los 5 ADR, con enfoque incremental y evidencia funcional.

#### 2. Arquitectura objetivo (1 min)

La arquitectura se estructuro con DDD y hexagonal: dominio aislado, servicios de aplicacion para casos de uso, y adaptadores de infraestructura para REST, persistencia, seguridad y mensajeria.

La evolucion se implemento por capas para reducir impacto y mantener trazabilidad de cambios.

#### 3. ADR-01 CQRS (1 min)

Separamos escritura y lectura.

El command side maneja registrar entrada y salida.

El query side consulta activos e historial desde un read model independiente.

Ese read model no depende de consultas transaccionales pesadas y se actualiza por eventos de dominio.

Beneficio: reportes sin afectar el core operacional.

#### 4. ADR-02 Mensajeria asincrona (1 min)

Los eventos de negocio se publican a RabbitMQ.

Asi, el core publica y no espera respuesta de sistemas externos.

Esto evita bloquear operaciones cuando hay latencia o fallas de integracion.

Se implemento productor y consumidor real de mensajes con configuracion AMQP y serializacion JSON.

#### 5. ADR-03 Servicio de notificaciones (1 min)

Notificaciones se desacoplaron y quedaron en despliegue separado.

El servicio corre con rol notification y consume eventos del broker.

El core queda enfocado en operacion y no en canales de comunicacion.

Beneficio: escalamiento independiente y menor blast radius.

#### 6. ADR-04 API Gateway (1 min)

Se configuro Ingress como punto de entrada unico.

Rutea auth y parking al core, y notifications al servicio desacoplado.

Esto simplifica clientes, centraliza rutas y prepara el terreno para politicas de seguridad y control de trafico.

#### 7. ADR-05 Observabilidad centralizada (1 min)

Se habilitaron metricas con Actuator + Prometheus y visualizacion en Grafana.

Ademas, logs centralizados con Loki y Promtail.

Resultado: diagnostico mas rapido, trazabilidad operativa y soporte a decisiones de capacidad/rendimiento.

#### 8. Validacion, resultados y cierre (1 min)

Se ejecutaron pruebas automatizadas con Maven y flujos funcionales por API.

Se documentaron evidencias por ADR y composicion del proyecto para sustentacion.

En conclusion, la solucion cumple tecnicamente los 5 ADR, mejora resiliencia y mantenibilidad, y deja una base lista para crecimiento controlado.

### 11.3 Preguntas tipicas del jurado (respuesta breve)

#### 1. Por que CQRS parcial y no total?

Porque el problema critico era reporteria; aplicarlo parcial reduce complejidad y entrega valor rapido.

#### 2. Que pasa si RabbitMQ cae?

El core sigue operando; los eventos se desacoplan y la integracion no bloquea transacciones criticas.

#### 3. Por que separar notificaciones?

Es un modulo de alta variabilidad y no critico para confirmar la transaccion principal.

#### 4. Como evidencian observabilidad real?

Con metricas scrapeadas en Prometheus, dashboards en Grafana y logs consultables en Loki.
