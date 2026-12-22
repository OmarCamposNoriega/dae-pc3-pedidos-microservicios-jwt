# Práctica Calificada 3 - API de pedidos con microservicios y seguridad JWT

Dos servicios Spring Boot independientes que se comunican por REST. `pedidos-service` registra un pedido solo después de verificar en `catalogo-service` que el producto existe y tiene stock.

- **Institución:** TECSUP - Diseño y Desarrollo de Software (Ciclo IV)
- **Curso:** Desarrollo de Aplicaciones Web
- **Estudiante:** Omar Campos Noriega

![Arquitectura](evidencias/diagrama-arquitectura.png)

## Requisitos

- JDK 17 o superior
- Apache Maven 3.9 o superior

## Ejecución (perfil dev)

Abrir dos terminales de PowerShell en la carpeta del proyecto.

```powershell
# Terminal 1 - catálogo (puerto 8081)
cd catalogo-service
mvn spring-boot:run
```

```powershell
# Terminal 2 - pedidos (puerto 8082)
cd pedidos-service
$env:JWT_SECRET="cambia-esta-clave-por-una-de-32-caracteres-o-mas"
mvn spring-boot:run
```

En `dev` y `test`, `JWT_SECRET` es opcional: hay una clave local solo para esos perfiles.

## Perfiles y puertos

| | dev (por defecto) | test | prod |
| :--- | :--- | :--- | :--- |
| catalogo-service | 8081 | 9081 | `CATALOGO_PORT` o 8081 |
| pedidos-service | 8082 | 9082 | `PEDIDOS_PORT` o 8082 |
| URL del catálogo | `http://localhost:8081` | `http://localhost:9081` | `CATALOGO_URL` (obligatoria) |
| Clave JWT | local, reemplazable | local, reemplazable | `JWT_SECRET` (obligatoria) |
| Vigencia del token | 60 min | 5 min | 30 min |
| Log | DEBUG | INFO | WARN |

Para cambiar de perfil, en **ambas** terminales antes de `mvn spring-boot:run`:

```powershell
$env:SPRING_PROFILES_ACTIVE="test"
```

## Variables de entorno

| Variable | Servicio | Uso |
| :--- | :--- | :--- |
| `SPRING_PROFILES_ACTIVE` | ambos | Perfil activo |
| `JWT_SECRET` | pedidos | Clave de firma del JWT (mínimo 32 caracteres) |
| `CATALOGO_URL` | pedidos | Dirección del catálogo |
| `CATALOGO_RETARDO_MS` | catálogo | Retardo artificial para probar el timeout (0 = desactivado) |

## Credenciales de prueba

| Usuario | Contraseña | Rol |
| :--- | :--- | :--- |
| `admin` | `admin123` | ADMIN |
| `cliente1` | `cliente123` | CLIENTE |
| `cliente2` | `cliente123` | CLIENTE |

## Endpoints

| Servicio | Método y ruta | Acceso |
| :--- | :--- | :--- |
| catálogo | `GET /productos` | Público |
| catálogo | `GET /productos/{id}` | Público |
| catálogo | `GET /productos/{id}/disponibilidad?cantidad=N` | Público |
| pedidos | `POST /auth/login` | Público |
| pedidos | `POST /pedidos` | ADMIN, CLIENTE |
| pedidos | `GET /pedidos` | ADMIN |
| pedidos | `GET /pedidos/mis-pedidos` | Usuario autenticado |
| pedidos | `GET /pedidos/{id}` | ADMIN o dueño del pedido |
| pedidos | `GET /actuator/circuitbreakers` | Público, solo en dev y test |

## Ejemplo de uso

```powershell
$login = Invoke-RestMethod http://localhost:8082/auth/login -Method Post -ContentType application/json -Body '{"username":"cliente1","password":"cliente123"}'
Invoke-RestMethod http://localhost:8082/pedidos -Method Post -ContentType application/json -Headers @{ Authorization = "Bearer $($login.token)" } -Body '{"cliente":"cliente1","productoId":1,"cantidad":2}'
```

## Errores

| HTTP | Código | Cuándo |
| :--- | :--- | :--- |
| 400 | `DATOS_INVALIDOS` | Falta un campo o la cantidad es menor que 1 |
| 401 | `CREDENCIALES_INVALIDAS`, `TOKEN_REQUERIDO` | Login incorrecto; token ausente, alterado o vencido |
| 403 | `ACCESO_DENEGADO` | El rol no lo permite o el pedido es de otro cliente |
| 404 | `PRODUCTO_NO_ENCONTRADO`, `PEDIDO_NO_ENCONTRADO` | El id no existe |
| 409 | `STOCK_INSUFICIENTE` | Se pide más de lo disponible |
| 503 | `CATALOGO_NO_DISPONIBLE` | El catálogo está caído o tarda demasiado |
| 503 | `CIRCUITO_ABIERTO` | El Circuit Breaker bloqueó la llamada |

## Resiliencia

- **Timeout:** 2 s para conectar y 3 s para leer.
- **Circuit Breaker:** con 3 llamadas o más y 50 % de fallos se abre durante 20 s. Un producto inexistente no cuenta como fallo.
- **Fallback:** devuelve un error 503 controlado y el pedido no se registra.

## Pruebas

Tests automáticos (11 en total):

```powershell
mvn -f catalogo-service/pom.xml test
mvn -f pedidos-service/pom.xml test
```

Las capturas de `evidencias/` se generaron con `scripts/evidencias.ps1`, disponible en el [repositorio](https://github.com/OmarCamposNoriega/dae-pc3-pedidos-microservicios-jwt) (Windows y PowerShell 7), que enciende los servicios, ejecuta cada caso en una consola y captura la ventana. Antes hay que compilar ambos servicios con `mvn package` y tener libres los puertos 8081, 8082, 9081 y 9082.

## Limitaciones

- Los datos viven en memoria: los pedidos se pierden al reiniciar.
- Registrar un pedido verifica el stock, pero no lo descuenta.

## Problema frecuente

Si Maven falla con `PKIX path building failed`, un antivirus está revisando las conexiones HTTPS. En Windows se resuelve en la misma terminal con:

```powershell
$env:MAVEN_OPTS="-Djavax.net.ssl.trustStoreType=Windows-ROOT"
```
