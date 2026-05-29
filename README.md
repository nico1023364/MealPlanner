# MealPlan

Aplicación web para la organización de menús semanales.

**Universidad Compensar** — Desarrollo de Software Web Back-End — 2026-1
**Integrantes:** Maria Camila Urrego Zambrano · Jhoan Nicolas Obando Alfonso
**Docente:** Carlos Hugo Neira

---

## Stack tecnológico

- **Java 17** + **Spring Boot 3.2**
- **Spring Data JPA** (Hibernate) para persistencia
- **Spring Security** + **BCrypt** para autenticación
- **Bean Validation** para validación de entrada
- **MySQL 8** como base de datos relacional
- **springdoc-openapi** (Swagger UI) para documentar y probar la API
- **Maven** para gestión de dependencias
- **Apache Tomcat 10** embebido en Spring Boot

---

## Requisitos previos

| Software | Versión | Notas |
| --- | --- | --- |
| **JDK** | 17 o superior | Verifique con `java -version` |
| **NetBeans** | 17+ | (o IntelliJ, Eclipse, VS Code) |
| **XAMPP** | 8.x | Provee MySQL + phpMyAdmin |

---

## Pasos de instalación (primera vez)

### 1. Iniciar MySQL desde XAMPP

1. Abra el **panel de control de XAMPP**.
2. Pulse **Start** en el módulo **MySQL** (debe quedar en verde).
3. *(Opcional)* También puede iniciar **Apache** si quiere acceder a phpMyAdmin desde el navegador.

### 2. Importar la base de datos en phpMyAdmin

1. Abra http://localhost/phpmyadmin en su navegador.
2. Vaya a la pestaña **Importar**.
3. Haga clic en **Seleccionar archivo** y elija **`mealplan.sql`** (está en la raíz de este proyecto).
4. Pulse **Continuar** al final de la página.
5. phpMyAdmin creará la base de datos `mealplan` con sus 8 tablas y todos los datos cargados:
   - 8 categorías
   - 29 ingredientes
   - 1 usuario demo
   - 5 recetas con sus ingredientes y pasos
   - 1 plan semanal con 13 comidas

> Si MySQL le pide contraseña diferente a la de XAMPP por defecto (vacía con usuario `root`), edite el archivo `src/main/resources/application-mysql.properties` y ajuste `spring.datasource.username` y `spring.datasource.password`.

### 3. Abrir el proyecto en NetBeans

1. **File → Open Project...**
2. Seleccione la carpeta `mealplan-backend` (la que contiene el `pom.xml`).
3. Espere 1–3 minutos la primera vez mientras NetBeans descarga las dependencias de Spring Boot.

### 4. Ejecutar el proyecto

Pulse **F6** o haga clic derecho en el proyecto → **Run**.

NetBeans usa automáticamente el goal `spring-boot:run` (configurado en `nbactions.xml`). Cuando vea en la consola:

```
Tomcat started on port(s): 8080 (http)
Started MealPlanApplication in X seconds
=== Aplicación lista en http://localhost:8080 ===
```

¡Ya está listo! Abra el navegador en http://localhost:8080.

---

## URLs disponibles

| Recurso | URL |
| --- | --- |
| Front-end estático | http://localhost:8080/ |
| **Swagger UI** (API interactiva) | http://localhost:8080/swagger-ui.html |
| OpenAPI JSON | http://localhost:8080/v3/api-docs |
| phpMyAdmin (gestión de datos) | http://localhost/phpmyadmin |

---

## Credenciales del usuario demo

| Campo | Valor |
| --- | --- |
| Email | `demo@mealplan.co` |
| Contraseña | `demo1234` |

---

## Probar la API con Swagger UI

1. Abra http://localhost:8080/swagger-ui.html
2. Clic en **Authorize** (esquina superior derecha) e ingrese las credenciales del usuario demo.
3. Pruebe los endpoints:
   - `GET /api/recetas` para listar las recetas del usuario.
   - `GET /api/planes/activo` para ver el plan semanal activo.
   - `GET /api/lista-compras?planId=1` para generar la lista de compras consolidada.

### Ejemplos con curl

```bash
# Listar categorías (público)
curl http://localhost:8080/api/categorias

# Listar mis recetas (autenticado)
curl -u demo@mealplan.co:demo1234 http://localhost:8080/api/recetas

# Obtener el plan activo
curl -u demo@mealplan.co:demo1234 http://localhost:8080/api/planes/activo

# Generar la lista de compras del plan 1
curl -u demo@mealplan.co:demo1234 "http://localhost:8080/api/lista-compras?planId=1"

# Registrar un nuevo usuario
curl -X POST http://localhost:8080/api/auth/registro \
  -H "Content-Type: application/json" \
  -d "{\"nombre\":\"Juan\",\"email\":\"juan@test.co\",\"password\":\"juan1234\"}"
```

---

## Solución de problemas comunes

### "Communications link failure" o "Access denied for user 'root'"
- Verifique que MySQL esté corriendo en XAMPP.
- Verifique las credenciales en `src/main/resources/application-mysql.properties`. Por defecto usa `root` con contraseña vacía (típico de XAMPP).

### "Port 8080 was already in use"
- Hay otro proceso usando el puerto. Encuéntrelo:
  - Windows: `netstat -ano | findstr :8080`
  - Mate el proceso: `taskkill /PID <numero> /F`
- O bien cambie el puerto en `src/main/resources/application.properties`: `server.port=8081`

### "Could not find or load main class ${start-class}"
- NetBeans está intentando usar `exec:exec` en lugar de `spring-boot:run`. El proyecto incluye `nbactions.xml` para evitar esto. Si aún ocurre, cierre el proyecto en NetBeans, bórrelo de la lista de proyectos y vuelva a abrirlo desde **File → Open Project**.

### Modo desarrollo sin MySQL (alternativa rápida)
Si quiere ejecutar el proyecto sin instalar MySQL/XAMPP, puede cambiar el perfil a `dev` en `src/main/resources/application.properties`:

```properties
spring.profiles.active=dev
```

Esto usa **H2 en memoria** (los datos se cargan automáticamente al arrancar y se pierden al cerrar la app). Útil solo para pruebas rápidas. La consola de H2 queda disponible en http://localhost:8080/h2-console (JDBC URL: `jdbc:h2:mem:mealplan`, usuario `sa`, sin contraseña).

---

## Arquitectura del proyecto

```
co.com.compensar.mealplan
├── MealPlanApplication.java       Punto de entrada
├── config/                        Configuración (Security, OpenAPI, DataSeeder)
├── controller/                    REST Controllers (capa de presentación)
├── service/                       Lógica de negocio
├── repository/                    Repositorios JPA (acceso a datos)
├── model/                         Entidades JPA y enums
├── dto/                           Objetos de transferencia
└── exception/                     Excepciones y manejador global
```

La arquitectura sigue el patrón de **3 capas** (presentación → negocio → datos) con componentes transversales para seguridad, validación y manejo de errores. Ver el documento del Segundo Corte para los diagramas detallados (clases, MER, secuencia, arquitectura).

---

## Endpoints de la API

| Método | Endpoint | Descripción |
| :----: | -------- | ----------- |
| POST | `/api/auth/registro` | Registra un nuevo usuario |
| POST | `/api/auth/login` | Inicia sesión |
| POST | `/api/auth/logout` | Cierra sesión |
| GET  | `/api/auth/me` | Datos del usuario autenticado |
| GET  | `/api/categorias` | Lista categorías |
| GET  | `/api/ingredientes` | Lista ingredientes |
| POST | `/api/ingredientes` | Crea ingrediente |
| GET  | `/api/ingredientes/{id}` | Obtiene ingrediente |
| PUT  | `/api/ingredientes/{id}` | Actualiza ingrediente |
| DELETE | `/api/ingredientes/{id}` | Elimina ingrediente |
| GET  | `/api/recetas` | Lista las recetas del usuario |
| POST | `/api/recetas` | Crea una receta |
| GET  | `/api/recetas/{id}` | Detalle de una receta |
| PUT  | `/api/recetas/{id}` | Actualiza una receta |
| DELETE | `/api/recetas/{id}` | Elimina una receta |
| PUT  | `/api/recetas/{id}/favorita` | Marca/desmarca favorita |
| GET  | `/api/planes` | Lista planes del usuario |
| GET  | `/api/planes/activo` | Plan activo |
| GET  | `/api/planes/{id}` | Detalle de un plan |
| POST | `/api/planes` | Crea un plan |
| GET  | `/api/comidas?planId={id}` | Comidas de un plan |
| POST | `/api/comidas` | Asigna comida al plan |
| PUT  | `/api/comidas/{id}` | Modifica asignación |
| DELETE | `/api/comidas/{id}` | Elimina asignación |
| GET  | `/api/lista-compras?planId={id}` | Lista de compras consolidada + presupuesto estimado |

---

## Funcionalidad destacada: presupuesto estimado

Cada ingrediente del catálogo tiene un **precio de referencia** (por su unidad base).
Al generar la lista de compras, el sistema calcula automáticamente:

- el **subtotal por ingrediente** (cantidad consolidada × precio de referencia),
- el **subtotal por categoría**, y
- el **presupuesto estimado total** del plan semanal.

El precio es opcional: si un ingrediente no tiene precio, se cuenta con costo cero
y la lista de compras sigue funcionando con normalidad.
