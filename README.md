# NexusPrime — Sistema de Gestión de Citas Médicas v2.0

## Estructura del proyecto

```
NexusPrime/
├── src/
│   ├── Main.java               ← Punto de entrada
│   ├── NexusPrime.java         ← Login + Registro
│   ├── SistemaSaludGUI.java    ← Dashboard principal
│   ├── DatabaseManager.java    ← Capa de datos (SQLite)
│   ├── CalendarioPanel.java    ← Calendario sin fechas pasadas
│   ├── UITheme.java            ← Paleta y tipografías
│   ├── Datos.java              ← Clase abstracta base
│   ├── Paciente.java           ← Modelo de paciente
│   ├── GestionCita.java        ← Interfaz de citas
│   └── logo-nexusPrime.png     ← Logo del sistema
├── lib/
│   └── sqlite-jdbc-3.x.x.jar  ← ¡Descargar! (ver abajo)
└── README.md
```

## Dependencia requerida: SQLite JDBC

El sistema usa **SQLite embebido** (no requiere instalar ningún servidor de BD).
Solo necesitas agregar el driver JAR:

### Paso 1 — Descargar el JAR
- URL directa: https://github.com/xerial/sqlite-jdbc/releases
- Descarga `sqlite-jdbc-3.46.0.0.jar` (o la versión más reciente)
- Colócalo en la carpeta `lib/`

### Paso 2 — Compilar

```bash
# Desde la raíz del proyecto
javac -cp "lib/sqlite-jdbc-3.46.0.0.jar" -d out src/*.java
```

### Paso 3 — Ejecutar

```bash
java -cp "out:lib/sqlite-jdbc-3.46.0.0.jar" Main
# En Windows usa ; en lugar de :
java -cp "out;lib/sqlite-jdbc-3.46.0.0.jar" Main
```

> La base de datos `nexusprime.db` se crea automáticamente en la raíz del proyecto
> al primer arranque. No necesitas configurar nada.

## En IntelliJ IDEA

1. File → Project Structure → Libraries → `+` → Java → selecciona el JAR
2. Apply → OK
3. Run `Main`

## En Eclipse

1. Clic derecho en el proyecto → Build Path → Add External Archives
2. Selecciona el JAR descargado
3. Run As → Java Application

## Usuarios por defecto

| Usuario   | Contraseña    | Rol       |
|-----------|---------------|-----------|
| admin     | admin123      | admin     |
| Doctor    | Doctor2024    | doctor    |
| Enfermero | Hospital1234  | enfermero |

Puedes crear nuevos usuarios desde la pantalla de login → botón **REGISTRARSE**.

## Novedades v2.0

- ✅ Base de datos SQLite embebida (no requiere instalación)
- ✅ Registro de usuarios con contraseñas hasheadas (SHA-256)
- ✅ Calendario visual con bloqueo de fechas pasadas
- ✅ Tabla de citas con colores por estado (activa / cancelada)
- ✅ Interfaz oscura inspirada en el logo NexusPrime (cyan + magenta)
- ✅ Selector de hora para las citas
