# Sistema de Gestión de Contenidos Audiovisuales (POO - Unidad 4)
## Refactorización, Código Limpio, Principios SOLID, MVC y Pruebas Unitarias con JUnit 5

**Institución:** Universidad Politécnica Salesiana  
**Carrera:** Ingeniería en Software  
**Asignatura:** Programación Orientada a Objetos  
**Autor:** Mateo Erazo (@Mateoer59)  
**Período:** 2026-2027  
**Repositorio GitHub:** [https://github.com/Mateoer59/poo-unidad4-codigo-limpio](https://github.com/Mateoer59/poo-unidad4-codigo-limpio)  

---

## 1. Descripción y Propósito

Este proyecto constituye la evolución arquitectónica y técnica del sistema de **Contenido Audiovisual** desarrollado a lo largo del curso. El objetivo primordial es transformar una base de código imperativa en una solución profesional, desacoplada y mantenible, aplicando de forma estricta:

1. **Manejo de Archivos CSV:** Persistencia bidireccional (lectura y escritura) para películas, series de TV, documentales, actores, temporadas e investigadores, con codificación UTF-8 y control riguroso de excepciones de E/S.
2. **Refactorización y Código Limpio:** Nombres intencionales, métodos breves con responsabilidad atómica, eliminación total de duplicación y comentarios reducidos exclusivamente al contexto de diseño no obvio.
3. **Principios SOLID:** Arquitectura gobernada por abstracciones e interfaces segregadas, permitiendo extender nuevas producciones audiovisuales o motores de almacenamiento sin tocar código en producción.
4. **Patrón Arquitectónico MVC:** Separación nítida entre Modelo (entidades y reglas de negocio), Vista (interfaz interactiva de consola) y Controlador (coordinador de flujo).
5. **Pruebas Unitarias Exhaustivas:** Suite de 25 pruebas con JUnit 5 que cubren caminos felices, casos de borde y escenarios excepcionales con 100 % de éxito.

---

## 2. Estructura del Proyecto

```text
GestionContenidosLimpio/
├── .gitignore
├── README.md
├── lib/
│   └── junit-platform-console-standalone-1.10.2.jar # Runner JUnit 5 independiente
├── data/
│   ├── contenidos.csv                                # Registro maestro de obras
│   ├── actores.csv                                   # Elenco vinculado (Agregación)
│   ├── temporadas.csv                                # Temporadas de series (Composición)
│   └── investigadores.csv                            # Asesores científicos (Asociación/Agregación)
├── docs/
│   └── diagrama_clases_u4.png                        # Diagrama UML exportado en alta resolución
├── src/
│   └── com/ups/audiovisual/
│       ├── model/
│       │   ├── ContenidoAudiovisual.java             # Clase abstracta base del catálogo
│       │   ├── Pelicula.java                         # Especialización cinematográfica
│       │   ├── SerieTV.java                          # Especialización serial episódica
│       │   ├── Documental.java                       # Especialización científica y documental
│       │   ├── Actor.java                            # Entidad agregada al reparto
│       │   ├── Temporada.java                        # Componente vital de series
│       │   └── Investigador.java                     # Entidad asociada a divulgación
│       ├── repository/
│       │   ├── ContenidoRepository.java              # Contrato de persistencia (ISP/DIP)
│       │   ├── CsvContenidoRepository.java           # Implementación de I/O en archivos CSV
│       │   └── CsvDataException.java                 # Excepción de dominio para errores CSV
│       ├── service/
│       │   ├── ContenidoService.java                 # Interfaz de lógica de negocio y consultas
│       │   └── GestorContenidoService.java           # Caso de uso e intermediario de dominio
│       ├── view/
│       │   └── VistaConsola.java                     # Presentación CLI e interacción de usuario
│       ├── controller/
│       │   └── ContenidoController.java              # Mediador MVC
│       └── app/
│           └── Main.java                             # Punto de entrada y composición del grafo
└── test/
    └── com/ups/audiovisual/
        ├── model/
        │   ├── ContenidoAudiovisualTest.java         # Validación de invariantes y contratos
        │   ├── PeliculaTest.java                     # Pruebas de agregación de actores
        │   ├── SerieTVTest.java                      # Pruebas de composición y episodios
        │   └── DocumentalTest.java                   # Pruebas de asociación de investigadores
        ├── repository/
        │   └── CsvContenidoRepositoryTest.java       # Pruebas de lectura/escritura CSV con @TempDir
        └── service/
            └── GestorContenidoServiceTest.java       # Pruebas de negocio, filtros y búsquedas
```

---

## 3. Justificación de Principios SOLID

- **Single Responsibility Principle (SRP):** Cada clase atiende una sola razón de cambio. Las entidades (`Pelicula`, `SerieTV`) solo modelan datos y relaciones; `CsvContenidoRepository` se encarga exclusivamente del parsing y escritura física; `VistaConsola` solo imprime y captura teclado; `ContenidoController` únicamente coordina.
- **Open/Closed Principle (OCP):** Nuevos formatos (p. ej., Cortometrajes o Podcasts) pueden crearse heredando de `ContenidoAudiovisual` sin modificar el motor de persistencia ni la lógica del servicio.
- **Liskov Substitution Principle (LSP):** Cualquier subclase de `ContenidoAudiovisual` cumple estrictamente con los contratos de `getTipo()` y `obtenerFichaTecnica()` sin alterar invariantes ni lanzar excepciones inesperadas cuando se manipula polimórficamente.
- **Interface Segregation Principle (ISP):** Se definieron interfaces concisas (`ContenidoRepository`, `ContenidoService`) orientadas exclusivamente a las necesidades reales del consumidor, evitando métodos vacíos o innecesarios.
- **Dependency Inversion Principle (DIP):** Las capas de alto nivel (`ContenidoController`, `GestorContenidoService`) dependen únicamente de interfaces abstractas. La instanciación concreta se efectúa en `Main.java` mediante inyección por constructor.

---

## 4. Compilación y Ejecución

### Prerrequisitos
- OpenJDK 17 o superior instalado y configurado en el `PATH` (verificado con JDK 25).

### 4.1. Compilación del Código Fuente
Desde la raíz del proyecto (`GestionContenidosLimpio/`):
```bash
# Crear directorio de binarios
mkdir -p bin/main bin/test

# Compilar código de producción
javac -encoding UTF-8 -d bin/main $(find src -name "*.java")
```
*(En Windows PowerShell: `javac -encoding UTF-8 -d bin\main (Get-ChildItem -Recurse src -Filter "*.java").FullName`)*

### 4.2. Ejecución de la Aplicación
```bash
java -cp bin/main com.ups.audiovisual.app.Main
```

### 4.3. Compilación y Ejecución de Pruebas Unitarias (JUnit 5)
```bash
# Compilar pruebas unitarias enlazando el standalone de JUnit 5
javac -encoding UTF-8 -cp "bin/main:lib/junit-platform-console-standalone-1.10.2.jar" -d bin/test $(find test -name "*.java")

# Ejecutar el suite completo de pruebas
java -jar lib/junit-platform-console-standalone-1.10.2.jar --class-path "bin/main:bin/test" --scan-class-path
```
*(En Windows PowerShell: `javac -encoding UTF-8 -cp "bin\main;lib\junit-platform-console-standalone-1.10.2.jar" -d bin\test (Get-ChildItem -Recurse test -Filter "*.java").FullName` seguido de `java -jar lib\junit-platform-console-standalone-1.10.2.jar --class-path "bin\main;bin\test" --scan-class-path`)*

---

## 5. Resultados de las Pruebas Unitarias
El suite ejecuta **25 pruebas unitarias** que abarcan:
- Control de excepciones ante IDs negativos, duraciones nulas o títulos vacíos.
- Inmutabilidad de colecciones expuestas al exterior (`Collections.unmodifiableList`).
- Integridad referencial en agregación de actores, composición de temporadas y asociación de científicos.
- Persistencia reversible en archivos temporales aislados (`@TempDir`) y detección de filas corruptas o malformadas con `CsvDataException`.
- Filtrado por categorías y búsquedas insensibles a mayúsculas/minúsculas.
