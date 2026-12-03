# La fuga de la mazmorra

Trabajo práctico 2 de Algoritmos y Estructuras de Datos (CB100)
Grupo AAA

Juego por turnos en el que el héroe recorre una mazmorra generada al azar, abre cofres, esquiva
monstruos y busca la salida administrando su energía

## Requisitos

- Java 25
- Gradle 9.6.0, que no hace falta instalar: el repositorio incluye `gradlew` y `gradlew.bat`
- Conexión a internet en la primera ejecución para que Gradle descargue sus dependencias

Las dependencias están declaradas en `build.gradle`: Gson 2.14.0, MP3SPI 1.9.5.4 y JUnit Jupiter 5.11.3

## Cómo ejecutar

Desde la raíz del repositorio:

```
./gradlew run          (Linux y macOS)
.\gradlew.bat run      (Windows)
```

La configuración del juego está en `src/main/resources/configuracion.json`

## Tests

```
./gradlew test
```

El reporte queda en `build/reports/tests/test/index.html`

## Estructura del proyecto

Paquete base: `ar.uba.fi.cb100.clases.a2026.c02.tps.tp2`

| Paquete | Contenido |
|---|---|
| `configuracion` | Lectura y validación de `configuracion.json` |
| `generacion` | Generador de laberintos y validador |
| `modelo` | Mundo, celdas, entidades (héroe, monstruos, cofres) y agenda |
| `motores` | Generación, movimiento, monstruos, interacciones y efectos |
| `ranking` | Ranking de puntajes |
| `interfaz` | Vistas, entrada y menús |
| `utilidades.estructuras` | Estructuras de datos de la materia |

## Documentación

Las decisiones de diseño, el diagrama de clases, las respuestas al cuestionario y los manuales de
usuario y del programador están en el informe

## Integrantes

| Nombre y apellido | Padrón | Área |
|---|---|---|
| Erick Fernando Carvalho Sanchez | 115509 | Generación, mundo y celdas, agenda |
| Daniela Ailen Grigera | 114348 | Entidades, efectos, estrategias de movimiento e interacciones |
| Luis Perez | 115066 | Interfaz, configuración, persistencia y ranking |
| Ezequiel Widder | 113830 | Entrypoint, juego y motores |