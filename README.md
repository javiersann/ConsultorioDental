# Consultorio Dental

Aplicación de escritorio en Java (Swing) para administrar pacientes y citas de un consultorio dental. Proyecto Final de Programación III (ITSON), unidades I a IV.

## Qué hace

- Alta, consulta, modificación y baja de **pacientes** y **citas**, guardados en archivos de acceso aleatorio (`RandomAccessFile`) con registros de longitud fija.
- Tablas con búsqueda por campo.
- Validación de datos con expresiones regulares (nombre, CURP, teléfono, correo, fecha y hora) que indica qué campo está mal.
- Evita pacientes con la misma CURP y citas pendientes a la misma hora.
- Exportar un reporte `.txt` y un `.csv`, e importar pacientes desde un `.csv` con barra de progreso.
- Respaldo y restauración de los datos en un archivo binario `.bak`.
- Administración de archivos: crear carpeta, copiar, mover y eliminar.
- Buscar y reemplazar con expresiones regulares en las notas.
- Tareas en segundo plano: reloj con la próxima cita, respaldo automático (con pausa) e importación de pacientes.

No usa base de datos ni bibliotecas externas.

## Requisitos

- Java JDK 8 o superior.
- NetBeans (recomendado) o cualquier terminal con `javac` y `java`.

## Cómo ejecutarlo

### Con NetBeans

1. Clona el repositorio:
   ```
   git clone https://github.com/javiersann/ConsultorioDental.git
   ```
2. En NetBeans: **File > Open Project** y elige la carpeta `ConsultorioDental`.
3. Clic derecho sobre el proyecto > **Clean and Build**.
4. Clic derecho sobre el proyecto > **Run** (o la tecla F6).

### Con la terminal

Desde la carpeta del proyecto:

Windows:
```
dir /s /b src\*.java > fuentes.txt
javac -encoding UTF-8 -d bin @fuentes.txt
java -cp bin consultorio.Main
```

Linux o macOS:
```
mkdir -p bin
javac -encoding UTF-8 -d bin $(find src -name "*.java")
java -cp bin consultorio.Main
```

Ejecútalo siempre desde la carpeta del proyecto, porque los archivos se guardan en las carpetas `datos`, `reportes` y `respaldos` que se crean ahí.

## Estructura del proyecto

| Paquete | Contenido |
|---|---|
| `consultorio.ui` | Ventana principal y diálogos (Swing) |
| `consultorio.persistencia` | Archivos de acceso aleatorio, exportar, importar y respaldo |
| `consultorio.hilos` | Reloj, respaldo automático e importador |
| `consultorio.validacion` | Validaciones con expresiones regulares |
| `consultorio.modelo` | Clases `Paciente`, `Cita` y la interfaz `Registro` |

## Carpetas de datos

- `datos/`: archivos `pacientes.dat` y `citas.dat`.
- `reportes/`: reportes y CSV exportados.
- `respaldos/`: respaldos `.bak`.

## Integrantes

- Akzel Omar Perez Castro
- Fabiola Alejandra Elguezabal Valencia
- Jesús Javier Fernández Sánchez
- Aaron Alejandor Lopez Cervantes

Profesor: Jorge Alberto Norzagaray Mora
