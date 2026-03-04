# Literalura - Catálogo de Libros

## Descripción

Aplicación de consola desarrollada en Java con Spring Boot que permite buscar, registrar y consultar información sobre libros.  
Integra la API Gutendex (más de 70,000 libros del Proyecto Gutenberg) con una base de datos PostgreSQL local.

---

## Características Principales

- Buscar libros por título desde la API Gutendex
- Registrar libros y autores en la base de datos
- Listar todos los libros registrados
- Consultar autores registrados con sus libros
- Filtrar autores vivos en un año específico
- Filtrar libros por idioma (ES, EN, FR, PT)
- Validación de duplicados y manejo robusto de errores

---

## Requisitos

- Java 17+
- PostgreSQL 12+
- Maven 3.6+

---

# Instalación

## 1. Clonar el repositorio

```bash
git clone https://github.com/tu-usuario/literalura.git
cd literalura
```

## 2. Crear base de datos PostgreSQL

```sql
CREATE DATABASE literalura;
```

## 3. Configurar credenciales en `application.properties`

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/literalura
spring.datasource.username=postgres
spring.datasource.password=tu_contrasena
spring.datasource.driver-class-name=org.postgresql.Driver

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect
```

## 4. Instalar dependencias

```bash
mvn clean install
```

---

# Uso

### Desde IntelliJ IDEA

Click derecho en `LiteraturaApplication.java` → Run

### Desde terminal

```bash
mvn spring-boot:run
```

La aplicación muestra un menú interactivo:

```text
1. Buscar libro por titulo
2. Listar libros registrados
3. Listar autores registrados
4. Listar autores vivos en un año
5. Listar libros por idioma
0. Salir
```

---

# Arquitectura

La aplicación sigue una arquitectura de capas:

- UI: `ConsoleUI.java` (interfaz de usuario)
- Service: lógica de negocio (`LibroService`, `AutorService`, `GutendexService`)
- Repository: acceso a datos (`LibroRepository`, `AutorRepository`)
- Model: entidades (`Libro`, `Autor`, `GutendexResponse`)

---

# Tecnologías Utilizadas

- Java 17
- Spring Boot 3.2.4
- Spring Data JPA
- PostgreSQL
- RestTemplate
- Jackson

---

# Estructura del Proyecto

```text
literalura/
├── src/main/java/com/alura/literalura/
│   ├── model/
│   │   ├── Autor.java
│   │   ├── Libro.java
│   │   └── GutendexResponse.java
│   ├── repository/
│   │   ├── AutorRepository.java
│   │   └── LibroRepository.java
│   ├── service/
│   │   ├── AutorService.java
│   │   ├── LibroService.java
│   │   └── GutendexService.java
│   ├── ui/
│   │   └── ConsoleUI.java
│   └── LiteraturaApplication.java
├── src/main/resources/
│   └── application.properties
├── pom.xml
└── README.md
```

---

# Base de Datos

## Tabla `autores`

| Campo | Tipo | Restricciones |
|------|------|---------------|
| id | SERIAL | PRIMARY KEY |
| nombre | VARCHAR | UNIQUE |
| fechaNacimiento | INTEGER | Nullable |
| fechaMuerte | INTEGER | Nullable |

## Tabla `libros`

| Campo | Tipo | Restricciones |
|------|------|---------------|
| id | SERIAL | PRIMARY KEY |
| titulo | VARCHAR | UNIQUE, NOT NULL |
| idioma | VARCHAR | |
| descargas | INTEGER | |
| autor_id | INTEGER | FOREIGN KEY |

---

# Ejemplos de Uso

## Buscar un libro

```text
Ingresa el titulo del libro: Pride and Prejudice
Conectando a Gutendex...
Libro registrado exitosamente
```

## Listar autores vivos en 1800

```text
Ingresa el año: 1800
Autores vivos en 1800:
- Jane Austen (1775-1817)
- Mary Shelley (1797-1851)
```
