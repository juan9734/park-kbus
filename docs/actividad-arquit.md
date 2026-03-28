> <img src="./4p3el5rj.png"
> style="width:8.5718in;height:2.09722in" />**Facultad** **de**
> **Ingeniería**
>
> **Asignatura** **Arquitectura** **y** **diseño** **de** **software**

**Actividad** **Integral** **—** **Unidad** **1:** **“Re-arquitectura**
**de** **un** **sistema** **existente:** **de** **crecimiento**
**acelerado** **a** **arquitectura** **resiliente”**

**Propósito** **de** **la** **actividad**

Analizar un sistema realista ya construido y en operación, identificar
problemas derivados de decisiones arquitectónicas, y proponer una
re-arquitectura justificada mediante patrones, estilos y conceptos
vistos en la unidad.

**1)** **Contexto** **del** **caso** **(Sistema** **ya** **existente)**

1.1**Organización**

CORHUILA Mobility S.A.S. es una empresa regional que opera una red de
parqueaderos (centros comerciales, universidades, clínicas) y ofrece una
app para usuarios, un portal web para administradores y un sistema de
control interno para vigilancia.

1.2**Sistema** **actual**

El sistema se llama ParkKbus Suite y lleva 3 años operando. Nació como
una solución rápida para un parqueadero pequeño, pero ahora atiende:

> • 28 parqueaderos (multi-sede)
>
> • 1.200 ingresos/salidas al día (picos de 3.500)
>
> • 75.000 usuarios registrados
>
> • 90 puntos de control (entradas/salidas) con dispositivos diferentes

Actualmente el sistema presenta caídas, lentitud y altos costos de
mantenimiento.

<img src="./f41cgcgl.png"
style="width:8.5718in;height:2.09722in" />**2)** **Descripción**
**técnica** **del** **estado** **actual** **(AS-IS)**

2.1 **Arquitectura** **actual**

Arquitectura monolítica desplegada en un solo servidor (VM). Todo está
en un único proyecto backend.

**Componentes** **actuales:**

> • Backend: Java Spring Boot (Monolito) • Frontend admin: Angular
>
> • App móvil: Flutter
>
> • Base de datos: PostgreSQL (una sola instancia)
>
> • Integraciones: pasarela de pagos, facturación, notificaciones por
> correo/SMS • Reportería: consultas directas y pesadas a la BD
>
> • Logs: archivos locales en el servidor

2.2 **Módulos** **dentro** **del** **monolito**

> 1\. Usuarios y autenticación 2. Gestión de sedes y zonas 3. Tipos de
> vehículo y tarifas 4. Control de ingreso/salida 5. Facturación y pagos
>
> 6\. Reportes y analítica
>
> 7\. Notificaciones (correo/SMS/push)
>
> 8\. Integración con cámaras (captura manual o lectura básica)

2.3 **Problemas** **actuales** **reportados** **(síntomas)**

> • En horas pico el sistema se vuelve lento (tiempo de respuesta \>
> 8s).
>
> • Cada despliegue tarda mucho y genera riesgo: “si falla una parte,
> cae todo”. • Reportes bloquean la base de datos: el resto del sistema
> se afecta.
>
> • El equipo tiene miedo de cambiar: el monolito es grande y frágil. •
> Escalar implica duplicar toda la VM (costoso).
>
> • Dificultad para probar: muchas dependencias acopladas. •
> Integraciones externas fallan y afectan todo el flujo.

2.4 **Restricciones** **actuales**

> • No se puede parar operación más de 2 horas.
>
> • La empresa no puede contratar más de 2 desarrolladores adicionales.
>
> <img src="./x12r4olb.png"
> style="width:8.5718in;height:2.09722in" />• El presupuesto de
> infraestructura es limitado.
>
> • Debe mantenerse el mismo PostgreSQL al menos durante la transición.

**3)** **Requerimientos** **del** **sistema** **(TO-BE)**

3.1 **Requerimientos** **funcionales** **(RF)**

> • RF1. Registrar ingreso y salida de vehículos con sello de tiempo.
>
> • RF2. Calcular tarifa según modalidad (hora/día/noche/mensual) por
> tipo de vehículo.
>
> • RF3. Generar ticket de entrada y salida (PDF) y soportar impresión
> local. • RF4. Soportar múltiples sedes, zonas y cupos por tipo de
> vehículo.
>
> • RF5. Permitir pagos: efectivo, tarjeta, transferencia y
> convenio/membresía.
>
> • RF6. Gestión de usuarios, roles y permisos (admin, cajero,
> vigilante, auditor).
>
> • RF7. Enviar notificaciones por correo/SMS/push (eventos: ingreso,
> salida, pago, alertas).
>
> • RF8. Reportes: ingresos por sede/zona, ocupación, facturación
> diaria/mensual, top clientes, anomalías.
>
> •     RF9. Integración con cámaras: eventos de placa detectada
> (opcional) y evidencia. •     RF10. Auditoría: registrar acciones
> críticas (anulación, cambio de tarifa, reversos).

3.2 **Requerimientos** **no** **funcionales** **(RNF)**

> • RNF1. Disponibilidad: 99.5% mensual.
>
> • RNF2. Tiempo de respuesta: \< 2s en operaciones críticas
> (ingreso/salida/pago). • RNF3. Escalabilidad: soportar duplicar sedes
> sin reescribir el sistema.
>
> • RNF4. Mantenibilidad: despliegues independientes por módulo cuando
> sea posible. • RNF5. Observabilidad: logs centralizados y trazabilidad
> de transacciones.
>
> • RNF6. Seguridad: RBAC, auditoría, cifrado de datos sensibles.
>
> • RNF7. Resiliencia: fallos de integraciones no deben tumbar el core.
>
> • RNF8. Testabilidad: permitir pruebas unitarias del core sin depender
> de BD/servicios externos.
>
> <img src="./bbaikr3k.png"
> style="width:8.5718in;height:2.09722in" />**4)** **La** **necesidad**
> **del** **negocio** **(lo** **que** **se** **espera** **lograr)**
>
> La organización quiere evolucionar el sistema para: • reducir el
> riesgo de despliegues,
>
> • escalar módulos críticos de forma independiente,
>
> • permitir integraciones modernas (cámaras, analítica, nuevas sedes),
> • y mejorar la resiliencia ante cambios disruptivos de tecnología.
>
> Importante: NO se te impone una arquitectura. Tú debes analizar y
> decidir con justificación.
>
> **5)** **Lo** **que** **debe** **hacer** **el** **estudiante**
> **(Guía** **de** **trabajo)**
>
> **Entregable** **A** **—** **Diagnóstico** **arquitectónico** **del**
> **sistema** **actual** **(AS-IS)**
>
> 1\. Describe en 1–2 páginas la arquitectura actual (monolito): •
> componentes, módulos, BD, integraciones, despliegue.
>
> 2\. Identifica:
>
> • 5 problemas críticos (causa–efecto), • 3 riesgos técnicos,
>
> • 3 riesgos de negocio.
>
> 3\. Explica cómo estas fallas se relacionan con principios
> fundamentales: • modularidad,
>
> • separación de preocupaciones, • abstracción.
>
> Salida mínima: Diagrama AS-IS + análisis escrito.
>
> **Entregable** **B** **—** **Comparación:** **monolito** **vs**
> **distribuida** **(decisión)**
>
> 1\. Elabora una comparación profunda:
>
> • ventajas del monolito en este caso,
>
> • desventajas del monolito en este caso, • ventajas de arquitectura
> distribuida,
>
> • desventajas (complejidad, despliegue, datos). 2. Define cuál enfoque
> adoptarás y por qué:
>
> • monolito modular, • distribuida parcial, • microservicios,
>
> • híbrida.
>
> **Condición:** Debes justificarlo con los RNF y la realidad del
> negocio (restricciones).
>
> <img src="./av2lsjjb.png"
> style="width:8.5718in;height:2.09722in" />**Entregable** **C** **—**
> **Propuesta** **arquitectónica** **(TO-BE)** **basada** **en**
> **estilos** **modernos**
>
> Tu propuesta debe incluir y justificar:
>
> **1)** **Estilo** **arquitectónico** **elegido**
>
> Debes elegir y justificar al menos uno (puedes combinar): • Hexagonal
> (Ports & Adapters)
>
> •      Onion •      CQRS
>
> **Obligatorio:** explicar ventajas, desventajas y alcance real de
> adopción.
>
> **2)** **Patrones** **de** **diseño** **aplicables** Selecciona y
> explica al menos:
>
> • 2 creacionales (ej. Factory, Abstract Factory, Singleton) • 2
> estructurales (ej. Adapter, Decorator, Composite)
>
> • 2 de comportamiento (ej. Strategy, Observer, Command)
>
> No bastalistarlos: debes decir**dónde**los usarías enel sistema(ej.
> cálculodetarifas, notificaciones, integraciones, reportes).
>
> **3)** **Decisiones** **arquitectónicas** **y** **su** **impacto**
>
> Incluye un apartado de “Decisiones clave” donde expliques: • decisión,
>
> • alternativa descartada,
>
> • impacto esperado (rendimiento, escalabilidad, mantenibilidad).
>
> **Entregable** **D** **—** **Stack** **tecnológico** **propuesto**
> **(con** **justificación)**
>
> Define el stack completo:
>
> • backend (lenguaje/framework) • frontend (web y móvil si aplica)
>
> • BD (si cambias o mantienes, justifica) • mensajería / integración
>
> • despliegue (VM, contenedores, nube)
>
> • herramientas de modelado (PlantUML/draw.io/EA/etc.)
>
> **Obligatorio:** explicar por qué cada elección encaja con el RNF y la
> arquitectura.
>
> <img src="./5dnx2b1y.png"
> style="width:8.5718in;height:2.09722in" />**Entregable** **E** **—**
> **Modelado** **completo** **del** **sistema** **(arquitectura** **+**
> **diseño)**
>
> Debes entregar un paquete de modelado con mínimo:
>
> 1\. **Diagrama** **de** **contexto** **(C1)**: actores, sistemas
> externos, límites. 2. **Diagrama** **de** **contenedores** **(C2)**:
> apps/servicios/BD/colas.
>
> 3\. **Diagrama** **de** **componentes** **(C3)**: módulos principales
> y relaciones. 4. **Diagramas** **de** **despliegue** (nodos,
> contenedores, redes).
>
> 5\. **Modelo** **de** **datos** **conceptual** (entidades clave,
> relaciones). 6. **Diagramas** **de** **secuencia** (mínimo 3 casos
> críticos):
>
> • Ingreso de vehículo
>
> • Salida + cálculo + pago
>
> • Generación de reporte sin afectar operaciones Puedes usar draw.io,
> PlantUML, Visio, Lucidchart, etc.
>
> **Entregable** **F** **—** **Plan** **de** **migración**
> **(transición** **sin** **apagar** **operación)**
>
> Debes proponer una estrategia realista: • fases (mínimo 3)
>
> • qué se migra primero y por qué • cómo evitar interrupciones
>
> • cómo validar que funciona • riesgos y mitigación
>
> *Importante:* no se exige código, se exige diseño razonado.
>
> **Entregable** **G** **—** **Presupuesto** **estimado** **(infra**
> **+** **equipo)**
>
> Debes estimar:
>
> 1\. Infraestructura mensual:
>
> • cómputo (VM/containers) • BD
>
> • almacenamiento • monitoreo/logs
>
> 2\. Costos de personal: • roles requeridos
>
> • tiempo estimado por fase (semanas) 3. Justificación:
>
> • por qué ese presupuesto se alinea con la solución.
>
> No necesitas valores exactos reales de AWS, pero sí una **estimación**
> **coherente** **y** **defendible**.
>
> <img src="./tm13gat3.png"
> style="width:8.5718in;height:2.09722in" />**6)** **Criterios** **de**
> **evaluación** **(rúbrica** **resumida)**
>
> • Diagnóstico AS-IS: 15%
>
> • Comparación monolito vs distribuida: 15%
>
> • Propuesta arquitectónica (estilos + patrones): 25% • Stack
> tecnológico y justificación: 15%
>
> • Modelado completo: 20%
>
> • Plan de migración + presupuesto: 10%
>
> **7)** **Formato** **de** **entrega**
>
> 1\. Documento PDF (10–20 páginas aprox.)
>
> 2\. Carpeta “Modelado/” con diagramas (PNG/PDF) + fuente (draw.io /
> plantuml) 3. (Opcional) Presentación corta (5 diapositivas) para
> sustentación
>
> **8)** **Sugerencia** **de** **estructura** **del** **documento**
> **del** **estudiante** 1. Resumen ejecutivo
>
> 2\. AS-IS: arquitectura actual + problemas
>
> 3\. Comparación monolito vs distribuida + decisión
>
> 4\. TO-BE: propuesta arquitectónica (Hexagonal/Onion/CQRS) 5. Patrones
> aplicados (con casos concretos)
>
> 6\. Stack tecnológico + justificación 7. Modelado completo (diagramas)
> 8. Plan de migración
>
> 9\. Presupuesto estimado 10.Conclusiones
