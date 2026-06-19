# Gestión de estudiantes con Spring Boot 3 y Firebase Firestore

Aplicación web CRUD para gestionar estudiantes en Firebase Firestore e importar registros desde archivos CSV.

## Tecnologías

- Java 17
- Spring Boot 3
- Spring MVC
- Thymeleaf
- Bootstrap 5 por CDN
- Firebase Admin SDK
- Apache Commons CSV
- Maven

No usa SQL, JPA, Hibernate, MySQL ni PostgreSQL.

## Configuración de Firebase

1. Crea un proyecto en [Firebase Console](https://console.firebase.google.com/).
2. Activa Firestore Database en modo nativo.
3. En **Configuración del proyecto > Cuentas de servicio**, genera una nueva clave privada.
4. Renombra el archivo descargado como `serviceAccountKey.json`.
5. Ubica el archivo en la carpeta `config/`:

```text
config/serviceAccountKey.json
```

El archivo está ignorado por Git para proteger tus credenciales.

## Ejecución

```bash
mvn spring-boot:run
```

Luego abre:

```text
http://localhost:8080
```

## Colección Firestore

- Colección: `estudiantes`
- ID de documento: correo electrónico en minúsculas.

## Estructura del CSV

El archivo debe estar en UTF-8 y tener encabezados exactamente así:

```csv
nombre,apellido,edad,correo,telefono,universidad,semestre,ciudad,jornada,sexo
Ana,Pérez,20,ana@example.com,3001234567,Universidad Nacional,4,Bogotá,Diurna,Femenino
```

Todos los campos son obligatorios. Si un correo viene en mayúsculas o con espacios, se normaliza a minúsculas y sin espacios externos.

## Funcionalidades

- Listar estudiantes en `/`.
- Registrar estudiantes en `/estudiantes/nuevo`.
- Editar estudiantes en `/estudiantes/editar/{correo}`.
- Eliminar estudiantes desde la tabla principal.
- Buscar estudiante por correo desde la pantalla de inicio.
- Importar estudiantes desde CSV en `/estudiantes/importar`.
- Mostrar mensajes de éxito, error e información con Bootstrap Alerts.

## Estructura principal

```text
src/main/java/com/example/estudiantes
├── controller
├── firebase
├── model
├── repository
└── service

src/main/resources
├── templates
└── static
    ├── css
    └── js
```
