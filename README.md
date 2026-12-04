# Nevera 3000

**Aplicación Android para gestionar los ingredientes de tu nevera y controlar sus fechas de caducidad.**

Nevera 3000 es una aplicación desarrollada como proyecto del ciclo formativo de **Desarrollo de Aplicaciones Multiplataforma (DAM)**. Su objetivo es facilitar la gestión de los alimentos disponibles en casa, permitiendo registrar ingredientes, consultar sus cantidades y categorías y controlar sus fechas de caducidad.

## Funcionalidades

- **Registro e inicio de sesión:** creación de cuentas y autenticación de usuarios mediante Firebase Authentication.
- **Gestión de ingredientes:** añadir y eliminar ingredientes de la nevera.
- **Control de cantidades:** registrar la cantidad de cada ingrediente y su unidad de medida.
- **Clasificación por categorías:** organizar los alimentos en diferentes grupos.
- **Fechas de caducidad:** asignar una fecha de caducidad a los ingredientes cuando corresponda.
- **Almacenamiento en la nube:** guardar los datos de cada usuario en Cloud Firestore.
- **Generación de recetas con IA:** integración con Gemini para generar propuestas de recetas a partir de los ingredientes disponibles, priorizando aquellos próximos a caducar.

## Tecnologías utilizadas

| Tecnología | Uso |
|---|---|
| Kotlin | Lenguaje principal de desarrollo |
| Android SDK | Desarrollo de la aplicación Android |
| XML | Diseño de interfaces |
| Material Design 3 | Componentes y estilos visuales |
| Firebase Authentication | Autenticación de usuarios |
| Cloud Firestore | Almacenamiento de datos |
| Google Gemini | Generación de recetas mediante IA |
| Gradle | Gestión y configuración del proyecto |

## Arquitectura y organización

El proyecto sigue una organización por responsabilidades para separar la interfaz, el acceso a datos y la lógica de la aplicación.

```text
app/src/main/
├── java/cat/insmarianao/optpractica/
│   ├── adapters/
│   │   └── IngredientesAdapter.kt
│   ├── models/
│   │   └── Ingrediente.kt
│   ├── services/
│   │   └── Gemini.kt
│   ├── utils/
│   │   └── DatePickerHelper.kt
│   ├── MainActivity.kt
│   ├── RegistroUsuario.kt
│   ├── ClientsActivity.kt
│   ├── IngredientesRepository.kt
│   ├── AuthRepository.kt
│   └── MyApplication.kt
│
└── res/
    ├── layout/
    ├── menu/
    ├── values/
    └── values-night/
```

### Responsabilidades principales

- **Activities:** gestionan las pantallas y la interacción con el usuario.
- **Models:** representan los datos utilizados por la aplicación.
- **Adapters:** conectan los datos de los ingredientes con el RecyclerView.
- **Repositories:** centralizan las operaciones de autenticación y acceso a los datos.
- **Services:** agrupan integraciones con servicios externos, como Gemini.
- **Utils:** contienen herramientas auxiliares reutilizables.

## Modelo de datos

Los ingredientes se representan mediante el modelo `Ingrediente`, que contiene los siguientes campos:

| Campo | Descripción |
|---|---|
| `name` | Nombre del ingrediente |
| `cantidad` | Cantidad almacenada |
| `unidad` | Unidad de medida |
| `categoria` | Categoría del alimento |
| `expiration` | Fecha de caducidad, opcional |

Los datos de cada usuario se almacenan en Cloud Firestore, dentro de la colección `clients`.

## Configuración del proyecto

Para ejecutar el proyecto es necesario disponer de Android Studio y configurar los servicios de Firebase y Gemini.

### 1. Clonar el repositorio

```bash
git clone https://github.com/raulmunoztome/Practica-OPT-1.git
```

### 2. Configurar Firebase

El proyecto utiliza Firebase Authentication y Cloud Firestore.

Es necesario configurar un proyecto Firebase propio o disponer de acceso al proyecto correspondiente y colocar el archivo `google-services.json` en:

```text
app/google-services.json
```

También deben habilitarse los servicios de Authentication y Cloud Firestore.

### 3. Configurar Gemini

El proyecto utiliza una configuración local para almacenar la clave de acceso a Gemini.

El archivo `Env.kt` no se incluye en el repositorio porque contiene información sensible. Debe crearse localmente siguiendo la estructura esperada por el proyecto y proporcionar una clave válida de Gemini.

**No publiques claves API ni credenciales en el repositorio.**

### 4. Ejecutar la aplicación

Abrir el proyecto con Android Studio, sincronizar Gradle y ejecutar la aplicación en un dispositivo o emulador Android compatible.

## Objetivo académico

Este proyecto forma parte de la formación del ciclo de Desarrollo de Aplicaciones Multiplataforma (DAM) y permite trabajar con:

- Desarrollo de aplicaciones Android con Kotlin.
- Diseño de interfaces mediante XML y Material Design.
- Arquitectura organizada por responsabilidades.
- Autenticación y persistencia de datos en Firebase.
- Integración de servicios externos mediante API.
- Gestión de listas dinámicas con RecyclerView.

## Autor

**Raul Muñoz Tomé**

Proyecto académico — Desarrollo de Aplicaciones Multiplataforma (DAM).
