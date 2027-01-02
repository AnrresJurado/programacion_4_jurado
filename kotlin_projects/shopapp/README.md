# ShopApp — Android (Jetpack Compose)

Aplicación Android desarrollada en Kotlin y Jetpack Compose siguiendo Clean Architecture, MVVM e inyección de dependencias con Hilt, conectada a una API REST para la gestión de catálogo, carrito, pedidos, usuarios, carga de imágenes y notificaciones por correo.

## Estudiante
**Andrés Felipe Jurado Hernández**  
Universidad UTE — Escuela de Tecnologías — Desarrollo de Software

## Descripción del proyecto
ShopApp es una aplicación móvil multi-rol (cliente y staff/administrador) que implementa el flujo completo de una tienda en línea:
- Autenticación, registro y recuperación de contraseña.
- Exploración de catálogo, categorías y detalle de productos.
- Gestión de perfil de usuario con carga de avatar.
- Historial y detalle de pedidos.
- Panel de administración con dashboard, CRUD de categorías y productos, gestión de pedidos/usuarios y envío de notificaciones por correo.
- Tema claro (`Light Theme`) personalizado e identificación del estudiante en las pantallas principales (`LoginScreen`, `HomeScreen`, `ProfileScreen`, `DashboardScreen` y `AdminScaffold`).

## Tecnologías utilizadas
- **Lenguaje y UI:** Kotlin, Jetpack Compose, Material 3 (`Light Theme`)
- **Arquitectura:** Clean Architecture, MVVM, Coroutines y StateFlow
- **Inyección de dependencias:** Hilt
- **Red y multimedia:** Retrofit, OkHttp (`multipart/form-data`), Coil
- **Control de versiones:** Git y GitHub (flujo por ramas `FEATURE-*` y commits por checkpoint)
- **Entorno:** Android Studio, dispositivo físico Android vía ADB

## Instrucciones para ejecutar la aplicación
1. Clonar el repositorio:
   git clone https://github.com/AnrresJurado/programacion_4_jurado.git
   cd programacion_4_jurado
2. Abrir la carpeta del proyecto en Android Studio y esperar a que Gradle sincronice las dependencias.
3. Verificar que `local.properties` tenga la ruta local del SDK de Android (este archivo no se versiona en GitHub).
4. Conectar un dispositivo Android físico (o iniciar un emulador) y ejecutar la configuración `app` (o compilar con `./gradlew assembleDebug`).

## Checkpoints completados
- **Checkpoint 01:** Configuración inicial del proyecto con Clean Architecture.
- **Módulo Auth Interceptors:** Interceptores y manejo de autenticación.
- **Checkpoint 03:** Pantallas y lógica de Login y Register.
- **Checkpoint 04:** Pantalla de catálogo y navegación.
- **Checkpoint 05:** Pantalla de detalle de productos.
- **Checkpoint 06:** Órdenes, historial y detalle.
- **Checkpoint 07:** Módulo de administración.
- **Checkpoint 08:** CRUD de categorías.
- **Checkpoint 09:** CRUD de productos.
- **Checkpoints 10–11:** Complementos de flujo cliente/administración.
- **Checkpoint 12:** Subida de imágenes (avatar e imágenes de productos con `multipart/form-data`).
- **Checkpoint 13:** Flujo de correos (recuperación/confirmación de contraseña y notificaciones de staff).
- **Cierre final:** Migración integral a tema claro (`Light Theme`), identificación del estudiante en pantallas principales y documentación (`README.md`).

## Enlace al tutorial de referencia
- [Tutorial ShopApp Kotlin — Francisco Higuera](https://francisco-higuera.site/tutorials/shop-app-kotlin)