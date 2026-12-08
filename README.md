# AppRecordatorios 📱📝

**AppRecordatorios** es una aplicación móvil nativa para Android construida con **Kotlin** y **Jetpack Compose**, siguiendo los principios de la arquitectura moderna de Android (**MVVM + Local-First Repository Pattern**).

La aplicación permite a los usuarios registrarse, iniciar sesión y gestionar sus recordatorios personales con soporte **100% Offline-First**, sincronización en la nube mediante **Firebase Firestore** y aislamiento estricto de datos por usuario.

---

## 🚀 Características Principales

- **🔐 Autenticación de Usuarios (Firebase Auth):**
  - Registro e Inicio de Sesión con correo electrónico y contraseña.
  - Mensajes de error amigables en español traducidos desde las excepciones de Firebase.
  - Cierre de sesión seguro con borrado automático de la caché local para prevenir fuga de datos entre usuarios.

- **💾 Arquitectura Local-First (Room + Firestore):**
  - **Aislamiento por Usuario:** Todos los datos locales en Room y remotos en Firestore están asociados al `uid` del usuario autenticado (`users/{uid}/reminders/{reminderId}`).
  - **Funcionamiento Sin Conexión:** Los cambios (crear, editar, eliminar) se guardan primero en la base de datos local de Room en estado `PENDING` y se sincronizan en segundo plano al recuperar la conexión.
  - **Identadores Estables:** Evita duplicados en Firestore y Room mediante IDs unificados.

- **🎨 Interfaz de Usuario Moderna (Jetpack Compose & Material 3):**
  - Pantallas adaptativas con soporte para modo Claro / Oscuro.
  - Filtros interactivos por estado (completado/pendiente) y ordenamiento por fecha o prioridad.
  - Indicadores visuales en tiempo real del estado de sincronización (`✓ Sincronizado`, `⏳ Pendiente`).
  - Formulario controlado con validación de entradas.
  - Navegación segura orientada a tipos mediante **Navigation Compose + Kotlin Serialization**.

- **⚙️ Preferencias del Usuario (Preferences DataStore):**
  - Persistencia de opciones de configuración (tema oscuro, visibilidad de completados y criterio de ordenamiento).

- **🔒 Versionado, Firma Segura y Ofuscación:**
  - Configuración Release optimizada con **R8 / ProGuard** (`isMinifyEnabled = true`, `isShrinkResources = true`).
  - Firma digital con archivo Keystore (`.jks`) cuyas credenciales se leen desde `local.properties` (sin exponérselas en el control de versiones).

---

## 🛠️ Tecnologías y Librerías Utilizadas

| Categoría | Tecnología / Librería |
| :--- | :--- |
| **Lenguaje** | [Kotlin 2.0.21](https://kotlinlang.org/) |
| **UI Toolkit** | [Jetpack Compose](https://developer.android.com/jetpack/compose) + Material 3 |
| **Arquitectura** | MVVM, Repository Pattern, StateFlow, Coroutines |
| **Base de Datos Local** | [Room Database](https://developer.android.com/training/data-storage/room) (procesado con KSP) |
| **Backend & Cloud** | [Firebase Authentication](https://firebase.google.com/docs/auth) & [Cloud Firestore](https://firebase.google.com/docs/firestore) |
| **Navegación** | [Jetpack Navigation Compose](https://developer.android.com/guide/navigation/design) (Type-Safe Routes) |
| **Preferencias** | [Jetpack DataStore Preferences](https://developer.android.com/topic/libraries/architecture/datastore) |
| **Red & REST API** | Retrofit 2 + Moshi + OkHttp |
| **Serialización** | Kotlinx Serialization |

---

## 📁 Estructura del Proyecto

```text
com.example.apprecordatorios/
├── data/
│   ├── auth/                      # Firebase Auth Repository y Estados de Autenticación
│   ├── local/                     # Room Database, Entities, DAOs y Converters
│   ├── preferences/               # Repository de DataStore para preferencias de usuario
│   ├── remote/                    # DataSources remotos (Firestore & Retrofit)
│   ├── OfflineFirstRecordatorioRepository.kt # Repositorio principal Local-First
│   └── ReminderMappers.kt         # Mapeadores entre Entity, DTO, Firestore y Dominio
├── navigation/
│   ├── recordatoriosNavHost.kt    # Grafo de navegación de Compose
│   └── recordatoriosRoutes.kt     # Rutas tipadas (AuthRoute, ListaRoute, etc.)
├── ui/
│   ├── AuthScreen.kt & AuthViewModel.kt
│   ├── listadoScreen.kt & ListaRecordatoriosViewModel.kt
│   ├── crearRecordatorioScreen.kt & CrearRecordatorioViewModel.kt
│   ├── detalleRecordatorioScreen.kt
│   ├── componentesReutilizables.kt
│   └── theme/                     # Sistema de diseño Material 3 (Colores, Tipografía)
└── MainActivity.kt                # Punto de entrada y composición del contenedor principal
```

---

## ⚙️ Requisitos para Compilar

- **Android Studio:** Ladybug / 2024.2.1 o superior.
- **JDK:** Java 11 o superior.
- **Android SDK:**
  - `compileSdk`: 37
  - `minSdk`: 24 (Android 7.0+)
  - `targetSdk`: 37

---

## 📦 Compilación y Ejecución

### 1. Clonar el repositorio
```bash
git clone https://github.com/santiprogramacion6-crypto/AppRecordatorioss-Api1.git
cd AppRecordatorios
```

### 2. Configurar Firebase
Asegúrate de copiar tu archivo `google-services.json` dentro de la carpeta `app/`:
```text
AppRecordatorios/app/google-services.json
```

### 3. Configurar `local.properties`
Crea o edita el archivo `local.properties` en la raíz del proyecto para definir la URL base y credenciales de firma:
```properties
API_BASE_URL=https://jsonplaceholder.typicode.com/
KEYSTORE_FILE=../release.jks
KEYSTORE_PASSWORD=tu_password
KEY_ALIAS=tu_alias
KEY_PASSWORD=tu_password
```

### 4. Compilar Debug
```bash
./gradlew assembleDebug
```

### 5. Generar Artefactos Release (APK y AAB)
```bash
./gradlew assembleRelease   # Genera app-release.apk
./gradlew bundleRelease     # Genera app-release.aab
```

---

## 📜 Licencia
Este proyecto es desarrollado con fines educativos y de demostración de arquitectura en Android. Todos los derechos reservados.
