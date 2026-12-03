# TechLab - E-commerce (Proyecto final Java Back-End)

API REST hecha con **Spring Boot**, **JPA** y **MySQL**, con un frontend simple en HTML/JS.

## Tecnologías
- Java 17
- Spring Boot 3.3.5 (Web, Data JPA, Validation)
- MySQL 8
- Maven

## Estructura
```
com.techlab
 ├── controller   (endpoints REST)
 ├── service      (lógica de negocio)
 ├── repository   (acceso a la BD con JPA)
 ├── model        (entidades)
 ├── dto          (PedidoRequest)
 └── exception    (excepciones propias + @RestControllerAdvice)
```

## Cómo ejecutarlo
1. Tener instalado Java 17, Maven y MySQL.
2. Abrir `src/main/resources/application.properties` y poner tu usuario y contraseña de MySQL
   (la base `techlab` se crea sola).
3. Ejecutar:
   ```
   mvn spring-boot:run
   ```
4. Abrir en el navegador: http://localhost:8080

Al iniciar se cargan 3 categorías y un usuario demo para poder probar.

## Endpoints

### Productos
| Método | URL | Descripción | Códigos |
|--------|-----|-------------|---------|
| GET | /api/productos | Listar productos | 200 |
| GET | /api/productos/{id} | Buscar por ID | 200, 404 |
| GET | /api/productos/buscar?nombre=xxx | Buscar por nombre | 200 |
| GET | /api/productos/stock-bajo | Productos con stock mínimo (<= 5) | 200 |
| POST | /api/productos | Crear producto | 201, 400, 404 |
| PUT | /api/productos/{id} | Actualizar producto | 200, 400, 404 |
| DELETE | /api/productos/{id} | Eliminar producto | 204, 404 |

Ejemplo de body:
```json
{
  "nombre": "Café Premium",
  "descripcion": "Café colombiano tostado",
  "precio": 12.50,
  "categoriaId": 3,
  "imagenUrl": "http://ejemplo.com/cafe.jpg",
  "stock": 100
}
```

### Categorías
| Método | URL | Descripción |
|--------|-----|-------------|
| GET | /api/categorias | Listar |
| GET | /api/categorias/{id} | Obtener una |
| POST | /api/categorias | Crear |
| PUT | /api/categorias/{id} | Actualizar |
| DELETE | /api/categorias/{id} | Eliminar |

### Usuarios
| Método | URL | Descripción |
|--------|-----|-------------|
| GET | /api/usuarios | Listar usuarios |
| GET | /api/usuarios/{id} | Obtener usuario |
| POST | /api/usuarios | Crear usuario |
| GET | /api/usuarios/{id}/pedidos | Historial de pedidos del usuario |

### Pedidos
| Método | URL | Descripción | Códigos |
|--------|-----|-------------|---------|
| GET | /api/pedidos | Listar pedidos | 200 |
| GET | /api/pedidos/{id} | Obtener pedido | 200, 404 |
| POST | /api/pedidos | Crear pedido (descuenta stock, estado PENDIENTE) | 201, 400, 404 |
| PUT | /api/pedidos/{id}/estado | Cambiar estado | 200, 400, 404 |

Body para crear pedido:
```json
{
  "usuarioId": 1,
  "itemsPedido": [
    { "productoId": 1, "cantidad": 2 }
  ]
}
```
Body para cambiar estado: `{ "estado": "CONFIRMADO" }`

Estados: PENDIENTE, CONFIRMADO, ENVIADO, ENTREGADO, CANCELADO
(si se cancela un pedido se devuelve el stock).

## Validaciones y errores
- Nombre obligatorio, precio mayor a 0, stock no negativo, cantidad mínima 1, email válido.
- `StockInsuficienteException` -> 400 cuando se pide más cantidad que el stock.
- `RecursoNoEncontradoException` -> 404.
- Todo se maneja en `GlobalExceptionHandler` (`@RestControllerAdvice`).

## Cómo abrirlo en Visual Studio Code
1. Instalar **JDK 17**, **MySQL** y **VS Code**.
2. En VS Code instalar las extensiones (te las va a sugerir al abrir la carpeta):
   - Extension Pack for Java
   - Spring Boot Extension Pack
3. `Archivo > Abrir carpeta...` y elegir la carpeta `techlab`.
4. Esperar a que VS Code termine de descargar las dependencias de Maven (barra de abajo a la derecha).
5. Poner tu usuario y contraseña de MySQL en `src/main/resources/application.properties`.
6. Ejecutar de alguna de estas formas:
   - Abrir `TechlabApplication.java` y hacer clic en **Run** (arriba del `main`).
   - O ir a `Run and Debug` (Ctrl+Shift+D) y elegir **Ejecutar TechLab**.
   - O en la pestaña **Spring Boot Dashboard**, botón de play en `techlab`.
7. Abrir http://localhost:8080 en el navegador.
