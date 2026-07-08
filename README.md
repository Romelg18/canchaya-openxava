# CanchaYA

## Descripción del proyecto

CanchaYA es una aplicación web académica desarrollada con OpenXava para la gestión de reservas de canchas deportivas. El sistema permite administrar catálogos de tipos de deporte, canchas, horarios, usuarios y reservas, aplicando validaciones funcionales para evitar conflictos de disponibilidad y registros inconsistentes.

El proyecto fue desarrollado como parte de la asignatura Validación y Verificación de Software, con el objetivo de aplicar análisis de requisitos, diseño de casos de uso, arquitectura C4, diseño de clases, base de datos, implementación en una herramienta Time-To-Market y ejecución de pruebas de software.

## Objetivo general

Diseñar, implementar y validar un sistema web de gestión de reservas de canchas deportivas utilizando OpenXava, aplicando técnicas de validación y verificación de software para comprobar el correcto funcionamiento de sus módulos principales y reglas de negocio.

## Funcionalidades principales

- Registrar, consultar, modificar y eliminar tipos de deporte.
- Registrar y administrar canchas deportivas.
- Registrar horarios disponibles por cancha.
- Validar que la hora de fin sea posterior a la hora de inicio.
- Registrar usuarios básicos.
- Registrar reservas asociando usuario, cancha y horario.
- Validar disponibilidad antes de guardar una reserva.
- Evitar reservas activas duplicadas para la misma cancha y horario.
- Asignar estado inicial Activa a las reservas creadas correctamente.
- Cancelar reservas activas cambiando su estado a Cancelada.
- Conservar reservas canceladas para consulta y trazabilidad.
- Validar duración máxima de reserva según el tipo de deporte.


## Tecnologías utilizadas

| Herramienta | Propósito |
|---|---|
| Java | Lenguaje principal del proyecto. |
| OpenXava | Framework Time-To-Market para generación de módulos web CRUD. |
| Maven | Gestión de dependencias, compilación y ejecución. |
| JPA / ORM | Persistencia de entidades. |
| Base de datos relacional | Almacenamiento de catálogos, horarios, usuarios y reservas. |
| Visual Studio Code | Edición del código fuente. |
| Git | Control de versiones. |
| GitHub | Repositorio remoto del proyecto. |
| Navegador web | Acceso a la aplicación en entorno local. |

## Estructura principal del proyecto

Las entidades principales se encuentran en:

src/main/java/com/canchaya/canchaya/model

Entidades implementadas:

- TipoDeporte.java
- Usuario.java
- Cancha.java
- Horario.java
- Reserva.java

## Cómo ejecutar el proyecto

### 1. Clonar el repositorio

git clone https://github.com/Romelg18/canchaya-openxava.git

### 2. Entrar a la carpeta del proyecto

cd canchaya-openxava

En caso de tener el proyecto localmente en otra ruta, ingresar a la carpeta donde se encuentre el archivo pom.xml.

Ejemplo:

cd C:\ProyectosOpenXava\canchaya

### 3. Compilar el proyecto

mvn clean package

Si todo está correcto, debe aparecer:

BUILD SUCCESS

### 4. Ejecutar la aplicación

mvn exec:java

### 5. Abrir la aplicación en el navegador

http://localhost:8080/canchaya

### 6. Credenciales de acceso

Usuario: admin  
Contraseña: admin

## Módulos disponibles

Una vez ejecutado el sistema, se pueden visualizar los siguientes módulos:

- TipoDeporte
- Usuario
- Cancha
- Horario
- Reserva



El sistema cumple con los requisitos principales definidos para el proyecto:

- Administración de catálogos.
- Registro de horarios.
- Gestión de reservas.
- Validación de disponibilidad.
- Prevención de reservas duplicadas.
- Validación de duración por deporte.
- Conservación de trazabilidad mediante estados de reserva.

Para un entorno productivo real, se recomienda fortalecer:

- Control de roles.
- Seguridad.
- Concurrencia.
- Reportes administrativos.
- Notificaciones.
- Despliegue en servidor.

## Autores

- Romel Gualoto
- Mateo Ortega
- Sebastián Vallejo
- Mateo Sotomayor
- Jhonathan Tipan

## Materia

Validación y Verificación de Software  
Facultad de Ingeniería y Ciencias Aplicadas  
Universidad de Las Américas  
2026

## Repositorio

https://github.com/Romelg18/canchaya-openxava.git