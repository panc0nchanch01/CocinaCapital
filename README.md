# Cocina Capital - Aplicación Móvil

Aplicación móvil desarrollada de forma nativa en **Kotlin** utilizando **Jetpack Compose** y **Android Studio**, diseñada para el sistema de beneficios gastronómicos, filtrado inteligente por radio de proximidad y billetera digital de cupones (*Ticket App*).

## Integrantes
Erik Carrasco
Juan Pablo Campos
Karen Gajardo
Pablo Retamal

## Funcionalidades Implementadas
- **Filtro Inteligente de Preferencias:** Configuración de radio de proximidad (de 1 km a 10 km máx.), cantidad de comensales y especialidades culinarias.
- **Ranking y Propuestas a Medida:** Visualización de un listado dinámico de restaurantes filtrados con calificaciones, distancias, beneficios adicionales y comparación matemática del ahorro con *Ticket App*.
- **Voucher Digital (Billetera):** Generación automatizada de código QR visual y código manual alfanumérico (formato `CC-XXXX-V`) junto con temporizador de control para canje en caja.
- **Gestión de Cuenta y Perfil:** Registro, actualización de datos de usuario y control de tickets activos mediante persistencia estructurada local.
- **Persistencia Local con Room:** Almacenamiento seguro y eficiente de la base de datos local embebida ejecutando consultas asíncronas mediante corrutinas de Kotlin (`Dispatchers.IO`).
- **Validación Desacoplada de Formularios:** Reglas de negocio centralizadas en clases de utilidad independientes para garantizar la retroalimentación visual inmediata.
- **Recursos Nativos:** Integración de servicios y APIs nativas del sistema operativo Android.

## Arquitectura del Proyecto
El proyecto está estructurado bajo el patrón **MVVM (Model-View-ViewModel)**, asegurando una separación estricta de responsabilidades:
- `data/room`: Entidades, DAOs y configuración de la base de datos local.
- `ui/views`: Pantallas principales de la interfaz (Home, Búsqueda, Locales, Canje, Perfil).
- `ui/theme`: Definición de la paleta de colores corporativa (Azul petróleo y Celeste ice-blue) y tipografías.
- `utils`: Clases de validación lógica desacoplada.

## Pasos para Ejecutar
1. Clona este repositorio o descarga el código fuente en formato ZIP.
2. Abre **Android Studio** (versión recomendada: Hedgehog o superior).
3. Selecciona **"Open an Existing Project"** y busca la carpeta raíz del proyecto.
4. Espera a que **Gradle** sincronice y descargue todas las dependencias necesarias automáticamente.
5. Ejecuta la aplicación en un emulador Android (con API mínima 24 o superior) o conecta un dispositivo físico mediante depuración USB.
