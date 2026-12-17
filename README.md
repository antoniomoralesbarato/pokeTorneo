[README.md](https://github.com/user-attachments/files/36034405/README.md)
# Torneos Pokémon

Aplicación para **organizar y seguir torneos de combates Pokémon**: crear el torneo, registrar los equipos de cada participante, anotar quién gana cada combate y consultar la clasificación en tiempo real.

Proyecto intermodular de 2.º de Desarrollo de Aplicaciones Multiplataforma (DAM).

---

## ¿De qué trata?

Organizar un torneo con hojas de cálculo o papel es lento y propenso a errores: hay que preparar los emparejamientos a mano, apuntar qué equipo llevó cada jugador, recalcular la clasificación tras cada combate y avisar a todos de cómo va la cosa.

Esta aplicación lo resuelve con dos tipos de usuario:

- **El organizador (administrador)** crea el torneo, da de alta a los participantes con sus equipos (hasta 6 Pokémon con sus ataques, objeto y habilidad) y registra el resultado de cada combate: ganador, turnos y qué Pokémon y ataques se usaron.
- **Los participantes** no necesitan cuenta ni instalar nada: el organizador les manda un **enlace** y desde el móvil o el ordenador ven la clasificación y el detalle de los combates. Es de **solo lectura**: nadie puede modificar datos con ese enlace.

El sistema se encarga del resto: genera los emparejamientos, valida las reglas (por ejemplo, máximo 4 ataques por Pokémon, o que un Pokémon pueda aprender de verdad ese ataque) y recalcula la clasificación automáticamente tras cada resultado.

## Funcionalidades del MVP

1. Inicio de sesión del administrador y creación de un torneo en formato **liguilla** (todos contra todos), con participantes y equipos validados con datos oficiales de la [PokéAPI](https://pokeapi.co/).
2. Registro del resultado de un combate, con validación de reglas.
3. Cálculo automático de la clasificación (puntos y desempates).
4. Enlace público de solo lectura para que los participantes consulten la clasificación.

Fuera del MVP (posibles ampliaciones): formatos de eliminación y suizo, estadísticas avanzadas y exportación a PDF. Los detalles están en [`ESPECIFICACIONES.md`](ESPECIFICACIONES.md).

## Arquitectura

```mermaid
flowchart LR
    ADM["App de escritorio JavaFX<br/>(administrador)"] -->|"HTTP + JSON, Basic Auth"| API["API REST<br/>Spring Boot"]
    PAR["Web de solo lectura<br/>(participantes)"] -->|"GET público"| API
    API -->|"JPA / Hibernate"| DB[("MySQL")]
    API -->|"REST + JSON"| POKE["PokéAPI<br/>(servicio externo)"]
```

El servidor es el único que accede a la base de datos. La app de escritorio y la web no guardan datos propios: los piden a la API.

## Tecnologías

| Parte | Tecnología |
|---|---|
| Servidor y API | Java 17+, Spring Boot 3.5, Spring Web (REST + JSON) |
| Persistencia | MySQL 8, Spring Data JPA / Hibernate |
| Seguridad | Spring Security (HTTP Basic), contraseñas con BCrypt |
| Datos de Pokémon | PokéAPI, con `RestClient` de Spring |
| Formatos de torneo | Patrón Strategy (una clase por formato) |
| App del administrador | JavaFX *(en desarrollo)* |
| Web de participantes | HTML + CSS + JavaScript *(en desarrollo)* |
| Pruebas | JUnit 5, AssertJ, Mockito, MockMvc, H2 en memoria |
| Control de versiones | Git y GitHub |

## Estado del proyecto

| Parte | Estado |
|---|---|
| API: login del administrador, torneos, equipos, resultados, clasificación y consulta de Pokémon | Implementada |
| Endpoint público de clasificación (enlace de participantes) | Implementado |
| App de escritorio del administrador (JavaFX) | En desarrollo |
| Web de solo lectura para participantes | En desarrollo |

## Puesta en marcha

### Requisitos

- JDK 17 o superior
- Maven 3.9+ (o el que incluye IntelliJ IDEA)
- MySQL 8 (por ejemplo, en Docker)
- Conexión a internet (para consultar la PokéAPI al crear equipos)

### 1. Base de datos

Con Docker, esta orden crea el servidor MySQL, la base de datos `torneos` y un usuario con acceso desde cualquier origen (así funciona también desde fuera del contenedor):

```bash
docker run --name mysql-torneos \
  -e MYSQL_ROOT_PASSWORD=TU_CLAVE_ROOT \
  -e MYSQL_DATABASE=torneos \
  -e MYSQL_USER=torneos \
  -e MYSQL_PASSWORD=TU_CLAVE \
  -p 3306:3306 -d mysql:8
```

Si ya tienes un MySQL en marcha, crea el usuario para cualquier origen (`'%'`), no solo para `localhost`:

```sql
CREATE DATABASE IF NOT EXISTS torneos CHARACTER SET utf8mb4;
CREATE USER IF NOT EXISTS 'torneos'@'%' IDENTIFIED BY 'TU_CLAVE';
GRANT ALL PRIVILEGES ON torneos.* TO 'torneos'@'%';
FLUSH PRIVILEGES;
```

### 2. Configuración

Crea el fichero `config/application.properties` en la raíz del proyecto (junto a `pom.xml`). Spring Boot lo lee automáticamente y tiene prioridad sobre la configuración del proyecto. **Está en `.gitignore`: nunca subas contraseñas reales a Git.**

```properties
spring.datasource.password=TU_CLAVE
app.admin.usuario=admin
app.admin.password=TU_CLAVE_ADMIN
```

También puedes usar variables de entorno: `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER` y `DB_PASSWORD` para la base de datos, y `APP_ADMIN_USUARIO` y `APP_ADMIN_PASSWORD` para el administrador. La tabla completa está en [`ESPECIFICACIONES.md`](ESPECIFICACIONES.md#9-configuración).

El administrador solo se crea la primera vez que arranca la aplicación con la tabla vacía. Para cambiarlo después, borra su fila (`DELETE FROM administrador;`) y reinicia.

### 3. Arrancar

```bash
mvn spring-boot:run
```

o ejecuta `TorneosApplication` desde el IDE. Comprueba que funciona abriendo <http://localhost:8080/api/salud>: debe aparecer `OK`.

### 4. Pruebas automáticas

```bash
mvn test
```

Los tests usan una base de datos H2 en memoria y una PokéAPI simulada, así que no necesitan MySQL ni internet.

## Uso rápido de la API

Los ejemplos usan Postman (o `curl`). Los endpoints de administrador piden *Basic Auth* con el usuario y la contraseña del administrador.

**1. Crear un torneo** (`POST /api/admin/torneos`):

```json
{
  "nombre": "Liga Otoño DAM",
  "jugadores": [
    {"nombre": "Ana",  "equipo": [{"nombre": "garchomp", "habilidad": "rough-skin", "ataques": ["earthquake", "outrage"]}]},
    {"nombre": "Luis", "equipo": [{"nombre": "corviknight", "ataques": ["brave-bird", "roost"]}]}
  ]
}
```

La respuesta incluye los identificadores y el `codigoPublico` del torneo (por ejemplo, `k8f3x92a`). Los nombres de Pokémon y ataques van en inglés y en minúsculas, como en la PokéAPI.

**2. Registrar un resultado** (`POST /api/admin/combates/{id}/resultado`):

```json
{
  "ganadorId": 1,
  "turnos": 5,
  "pokemon": [
    {"pokemonEquipoId": 1, "ataques": ["earthquake", "outrage"]},
    {"pokemonEquipoId": 2, "ataques": ["brave-bird"]}
  ]
}
```

**3. Ver la clasificación, sin login** (`GET /api/torneo/{codigoPublico}/clasificacion`): es la dirección que se le manda a los participantes.

## Probar desde el móvil

1. Arranca la aplicación en el PC y averigua su IP en la red local con `ipconfig` (la *Dirección IPv4* del adaptador wifi o Ethernet, no la de Docker ni WSL).
2. Con el móvil en **la misma wifi**, abre `http://IP_DEL_PC:8080/api/torneo/CODIGO/clasificacion`.
3. Si no carga, permite Java en **redes privadas** en el cortafuegos de Windows y comprueba que la red no aísla los dispositivos entre sí.

## Estructura del código

```
src/main/java/es/dam/torneos/
├── TorneosApplication.java   Punto de entrada
├── model/                    Entidades JPA (Torneo, Jugador, Equipo, PokemonEquipo, Combate...)
├── repository/               Acceso a datos (Spring Data JPA)
├── service/                  Lógica de negocio (crear torneos, registrar resultados, clasificación)
├── formato/                  Patrón Strategy: formatos de torneo (liguilla)
├── clasificacion/            Cálculo de puntos y desempates
├── pokeapi/                  Cliente de la PokéAPI
├── security/                 Login del administrador (Spring Security + BCrypt)
├── web/                      Controladores REST
├── dto/                      Objetos de petición y respuesta
└── error/                    Excepciones y respuestas de error en JSON
```

## Documentación

- [`ESPECIFICACIONES.md`](ESPECIFICACIONES.md): requisitos, arquitectura, modelo de datos, API, reglas de negocio, configuración, pruebas y planificación.

## Equipo

- *[Antonio Morales Barato]*
- 2.º DAM, módulo de Proyecto intermodular, curso *[2026-2027]*
- Repositorio: *[(https://github.com/antoniomoralesbarato/pokeTorneo)]*
