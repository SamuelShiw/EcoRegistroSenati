# EcoRegistro
Aplicación móvil para el registro y control de residuos sólidos en instituciones.

Proyecto académico desarrollado para el curso **PIAD-525 – Desarrollo de Aplicaciones Móviles**.

---

# 📱 Descripción del proyecto

**EcoRegistro** es una aplicación móvil desarrollada en **Android Studio (Java)** que permite a recolectores registrar residuos sólidos generados en instituciones o centros de trabajo.

La aplicación permite capturar evidencia fotográfica, clasificar los residuos por tipo, registrar el peso en kilogramos y almacenar la información localmente.

Al finalizar la jornada, el usuario puede generar reportes en PDF o sincronizar los datos con **Firebase Firestore** para almacenamiento en la nube.

---

# 🎯 Objetivo

Digitalizar el proceso de registro de residuos que actualmente se realiza en formatos físicos, reduciendo:

- errores en la clasificación
- pérdida de información
- retrasos en la consolidación de reportes

---

# 🧩 Funcionalidades principales

### 🔐 Autenticación
- Registro de usuarios con **DNI y contraseña**
- Inicio de sesión
- Persistencia de sesión

### 📸 Registro de residuos
El recolector puede:

- Tomar **fotografía del residuo**
- Registrar **lugar o institución**
- Registrar **fecha**
- Seleccionar **tipos de residuos**
- Registrar **peso en kg**

Tipos de residuos soportados:

- Orgánicos
- Papel y Cartón
- Vidrio
- Metales
- Plásticos
- Tetrapak
- Resto / No reciclables

---

### 💾 Almacenamiento local
Los registros se guardan en **SQLite** dentro del dispositivo.

Esto permite:

- uso de la aplicación **sin conexión a internet**
- almacenamiento temporal durante la jornada

---

### ☁️ Sincronización con Firebase

Al finalizar la jornada, el usuario puede enviar los registros a:

**Firebase Firestore**

Los datos enviados incluyen:

- ID local
- usuario
- lugar
- fecha
- tipos de residuos
- peso total
- evidencia fotográfica
- timestamp de sincronización

---

### 📊 Reporte de jornada

El sistema permite visualizar registros mediante filtros:

- por **fecha**
- por **tipo de residuo**
- por **lugar**

También permite:

- generar **reporte PDF**
- enviar registros a **Firebase**

---

# 🏗 Arquitectura del proyecto

La aplicación sigue una arquitectura modular basada en capas.

````
presentation
│
├── login
├── registro
└── reporte


domain
│
└── modelos y lógica de negocio

data
│
├── local (SQLite)
└── remote (Firebase)

utils
│
└── utilidades (PDF, fechas, sesión, imágenes)

````
Esto permite:

- separación de responsabilidades
- mantenimiento más sencillo
- escalabilidad del proyecto

---

# 🗄 Tecnologías utilizadas

- **Android Studio**
- **Java**
- **SQLite**
- **Firebase Firestore**
- **Material Design**
- **Camera API**
- **PDF Generator**

---

# 📁 Estructura del proyecto

````
com.ecoregistro.app
data
├── local
│ ├── db
│ ├── dao
│ └── entity
│
└── remote
└── firebase
domain
└── models
presentation
├── login
├── registro
└── reporte
utils
````

---

# 📷 Flujo de funcionamiento

1. El recolector abre la aplicación
2. Inicia sesión con su DNI
3. Se dirige a una institución
4. Toma fotografía del residuo
5. Selecciona tipo de residuo
6. Registra peso en kg
7. Guarda el registro localmente
8. Al finalizar la jornada:
    - genera PDF
    - sincroniza con Firebase

---

# 📊 Base de datos Firebase

Colección principal:


registros_residuos


Campos almacenados:


localId
usuarioId
usuarioNombre
usuarioDni
lugar
fecha
pesoTotalKg
fotoUri
tiposResiduo
fechaCreacion
timestampSync


---

# 📄 Generación de reportes

La aplicación permite exportar registros en formato **PDF**, incluyendo:

- lugar
- fecha
- peso
- tipo de residuos
- evidencia fotográfica

---

# 👨‍💻 Autor

**Jose Samuel Quispe Mamani**

Carrera:
Ingeniería de Software con Inteligencia Artificial

Institución:
CFP SENATI – Puno

Curso:
PIAD-525 – Desarrollo de Aplicaciones Móviles

Año:
2026

---

# ⚠️ Uso académico

Este proyecto fue desarrollado **con fines educativos** como trabajo final del curso.

No está destinado a uso comercial.

---

# 🚀 Posibles mejoras futuras

- escaneo de código QR para instituciones
- estadísticas gráficas
- sistema multiusuario
- dashboard web
- sincronización automática en segundo plano
- autenticación segura con Firebase Auth