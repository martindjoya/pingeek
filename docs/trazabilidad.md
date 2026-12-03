# Matriz de trazabilidad — Sprint 1

Versión: 1.0  
Estado: baseline documental pendiente de validación cruzada.

Las marcas de aceptación reproducen el checklist suministrado. “Automatizada” o “manual” describe el tipo de evidencia que debe registrarse; cuando el repositorio no muestra una prueba asociada, no se inventa una ejecución: se indica pendiente. La única prueba fuente observada es `PingeekApplicationTests.contextLoads()`, insuficiente para demostrar estos comportamientos.

| Requisito | Criterio | Prueba / tipo / estado actual | Tarea |
|---|---|---|---|
| REQ-PIN-001 | AC-001.1 | Manual o automatizada específica: evidencia no identificada `[NO VERIFICADO EN CÓDIGO como prueba]`; checklist [x] | T002 |
| REQ-PIN-001 | AC-001.2 | Manual o automatizada específica: evidencia no identificada `[NO VERIFICADO EN CÓDIGO como prueba]`; checklist [x] | T002 |
| REQ-PIN-002 | AC-002.1 | Prueba de detalle/redirección no identificada; checklist [x] | T003 |
| REQ-PIN-003 | AC-003.1 | Prueba de búsqueda no identificada; checklist [x] | T004 |
| REQ-PIN-003 | AC-003.2 | Prueba de filtro por categoría no identificada; checklist [x] | T005 |
| REQ-PIN-004 | AC-004.1 | Prueba de navegación paginada no identificada; checklist [x] | T005 |
| REQ-PIN-004 | AC-004.2 | Prueba de persistencia de filtros al paginar no identificada; checklist [x] | T005 |
| REQ-PIN-005 | AC-005.1 | Prueba de registro válido no identificada; checklist [x]; cierre HU-02 [ ] | T006 |
| REQ-PIN-005 | AC-005.2 | Pruebas de datos obligatorios/duplicado no identificadas; checklist [x]; cierre HU-02 [ ] | T007 |
| REQ-PIN-006 | AC-006.1 | Prueba de login/destino por rol no identificada; checklist [x]; cierre HU-02 [ ] | T008 |
| REQ-PIN-006 | AC-006.2 | Prueba de credenciales inválidas/cuenta inactiva no identificada; checklist [x]; cierre HU-02 [ ] | T009 |
| REQ-PIN-007 | AC-007.1 | Prueba de autorización por rol no identificada; checklist [x] | T010 |
| REQ-PIN-007 | AC-007.2 | Prueba de denegación/no autenticado pendiente; checklist [ ] | T010 |
| REQ-PIN-008 | AC-008.1 | Prueba de navegación pública no identificada; checklist [x] | T011 |
| REQ-PIN-008 | AC-008.2 | Prueba de producto inexistente/inactivo no identificada; checklist [x] | T011 |
| REQ-PIN-009 | AC-009.1 | Flujo y prueba pendientes de aclaración con PO; checklist [ ] | T012 |
| REQ-PIN-009 | AC-009.2 | Caso de error y prueba pendientes de aclaración con PO; checklist [ ] | T012 |

## Requisitos transversales

| Elemento | Prueba/evidencia requerida | Estado | Tarea |
|---|---|---|---|
| NFR-PIN-001 | Revisión de mensajes/estados vacíos con resultado documentado | Checklist [x]; evidencia concreta pendiente de adjuntar | T013 |
| NFR-PIN-002 | Revisión y prueba de almacenamiento/verificación BCrypt | Checklist [ ]; BCrypt aparece en código, verificación formal pendiente | T013 |
| NFR-PIN-003 | Revisión de privacidad, minimización, retención y datos de pago | Checklist [ ]; aprobación pendiente | T013 |
| NFR-PIN-004 | Métricas y prueba de rendimiento/compatibilidad con umbral aprobado | Checklist [ ]; umbral por confirmar | T013 |
| RN-01..RN-12 | Decisión explícita del PO y trazabilidad a criterios/pruebas | [NECESITA ACLARACIÓN] | T012, T013 |
| Puertas SDD / revisión cuatro ojos | Diff, spec y evidencia validados por persona distinta de quien implementó | [ ] pendiente | T014 |
| Cierre Sprint 1 | Historias, tareas, trazabilidad y checklist aprobados | [ ] pendiente | T014 |

## Evidencia por completar antes del cierre

Para cada criterio, registrar referencia de prueba (nombre/ubicación o acta manual), fecha, resultado observado, entorno y persona validadora. No atribuir el resultado a `contextLoads()` salvo que una prueba específica lo demuestre. Asignar un validador diferente al responsable de cada tarjeta. Resolver primero el texto de HU-03 y las reglas de negocio con el PO.
