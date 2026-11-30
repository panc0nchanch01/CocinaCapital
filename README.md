# Cocina Capital

Aplicación Android para comparar beneficios gastronómicos de Viña del Mar y alrededores, comprar tickets con saldo de demostración y consultar el voucher en el teléfono. Erik Carrasco, Juan Pablo Campos, Karen Gajardo y Pablo Retamal figuran como integrantes en el proyecto original.

## Funciones y datos

* Kotlin y Jetpack Compose para bienvenida, registro, acceso, filtros, promociones, tickets, perfil y administración.
* La búsqueda incluye mapas OSMdroid, ubicación GPS y filtros por comuna y distancia. Las consultas de geocodificación usan Nominatim.
* Room conserva cuentas, sesiones, saldo simulado e historial por dispositivo. El catálogo inicial permite explorar la app cuando el servidor está desconectado. Inicio indica si la lista está sincronizada.
* Spring Boot administra el catálogo compartido. H2 guarda los cambios en disco. Los cinco registros iniciales provienen del proyecto móvil. Volver a Inicio o pulsar **Actualizar catálogo** vuelve a consultar el servicio.
* Retrofit consulta TheMealDB. Inicio muestra el nombre y origen del plato sugerido y permite pedir otro. Una falla de la API de recetas deja disponibles los tickets y el catálogo.

## Contratos

| Método | Ruta | Uso |
|---|---|---|
| GET | `/api/locales` | Listado público con identificadores asignados por el servidor |
| POST | `/api/locales` | Crear la ficha, respuesta 201 |
| PUT | `/api/locales/{id}` | Reemplazar la ficha, respuesta 204 |
| DELETE | `/api/locales/{id}` | Eliminar, respuesta 204 |
| GET | `https://www.themealdb.com/api/json/v1/1/random.php` | Receta externa, campos meals[].strMeal y strArea |

Para probar POST, obtener una ficha con GET, cambiar el nombre y enviarla como JSON. El servidor asigna el ID. Las operaciones de escritura requieren `Authorization: Bearer <CATALOGO_CLAVE>`. El panel solicita la clave al operador. Un JSON inválido devuelve 400, una clave incorrecta devuelve 401 y una actualización o eliminación de un ID inexistente devuelve 404.

## Ejecutar la defensa en el laboratorio

Requisitos: JDK 17 o 21, Maven, Android SDK 35 y un teléfono o emulador con Android 8.0 (API 26) o superior. Ejecutar desde la raíz, en Bash.

1. Compilar el backend con `mvn -f backend/pom.xml verify`.
2. En una terminal, definir la clave del servicio y arrancarlo. En esta máquina se generó una clave en `firma-privada/catalogo.pass`. También puedes elegir una propia en otra máquina con `read -rs CATALOGO_CLAVE`.

   ```bash
   read -r CATALOGO_CLAVE < firma-privada/catalogo.pass
   export CATALOGO_CLAVE
   java -jar backend/target/catalogo-1.0.0.jar --server.address=127.0.0.1
   ```
3. Con el backend abierto, verificar en otra terminal `curl http://127.0.0.1:8080/api/locales`. Enchufar el teléfono con depuración USB o iniciar el emulador. Ejecutar `adb reverse tcp:8080 tcp:8080` y `adb install -r entrega/CocinaCapital-release.apk`.
4. Abrir **Cocina Capital**, crear una cuenta de prueba y entrar. Revisar la receta en Inicio, buscar locales, comprar con saldo de demostración y abrir Mis tickets. Los correos y contraseñas de la demostración deben ser ficticios porque el prototipo guarda credenciales en Room.
5. Para el CRUD, entrar con la cuenta local de demostración `admin@cocinacapital.cl` y su contraseña de muestra `admin123`. Abrir administración desde Perfil e ingresar la clave del servicio. Crear un local de prueba, actualizar el catálogo, editar su precio y eliminar solo ese registro. Comprobar los cambios desde GET o un segundo dispositivo conectado al mismo backend.

## Acceso desde otras redes

Para la defensa con internet, instalar [CocinaCapital-AWS.apk](entrega/CocinaCapital-AWS.apk). Este APK consulta el [catálogo público en EC2](https://50-19-99-72.sslip.io/api/locales) desde Wi-Fi o datos móviles. Las cuentas y tickets siguen siendo locales a cada teléfono. Para reproducir esta compilación firmada:

```bash
bash gradlew -PcatalogoUrl=https://50-19-99-72.sslip.io/ -Pkotlin.incremental=false --no-build-cache --rerun-tasks :app:assembleRelease
```

La instancia **Movil** en AWS Academy ejecuta dos contenedores. `cocina-https` recibe las conexiones en el puerto 443 y las pasa a `cocina-catalogo` por la red Docker `cocina-red`. Caddy gestiona el certificado con la [configuración HTTPS](backend/Caddyfile). El volumen `cocina-datos` conserva la base H2 al reiniciar los contenedores. La instancia debe estar encendida y mantener asociada la IP elástica para la defensa.

La lectura del catálogo es pública. Para crear, editar y eliminar locales desde el panel, el operador usa la clave de AWS guardada en `~/cocinacapital/catalogo.pass` bajo su cuenta SSH en Movil. El secreto se mantiene fuera del APK y del material de entrega. Para revisar el servicio desde la instancia, ejecutar `sudo docker ps` y `sudo docker logs --tail 30 cocina-catalogo`.

SHA-256 del APK de AWS: `9000fff272bba46d69bead30f62862c439b757ac48e7f1d771b2115b101927d8`. Verifiqué en Android 17 que el panel cargó los cinco locales por HTTPS..

## Firma y pruebas

Los APK en `entrega/` corresponden a la entrega original de la rama `apk`. Para probar los mapas de la versión integrada, compilar e instalar desde Android Studio o ejecutar `bash gradlew :app:installDebug` con un emulador abierto.

El APK preparado para el laboratorio está en [entrega/CocinaCapital-release.apk](entrega/CocinaCapital-release.apk). Gradle lee `firma-privada/cocina.jks` (alias `cocina`) y `firma-privada/firma.pass` en la máquina del equipo. Conservar ambos para firmar actualizaciones. Entregar la llave académica por el canal privado que indique el docente y mantener la contraseña fuera del repositorio público.

```bash
bash gradlew :app:testDebugUnitTest :app:createDebugUnitTestCoverageReport
bash gradlew :app:connectedDebugAndroidTest
bash gradlew :app:assembleRelease
"$ANDROID_HOME/build-tools/35.0.0/apksigner" verify --verbose --print-certs entrega/CocinaCapital-release.apk
```

El reporte de cobertura se genera bajo `app/build/reports/coverage/test/debug/`. Las pruebas locales ejercitan validaciones, filtros, compra y presentación de recetas. El test de Spring usa una base en memoria y verifica permisos y CRUD sin tocar los datos de la defensa.

## Evidencia verificada el 21 de noviembre de 2026

Pasaron 12 pruebas JVM (incluida una prueba de ejemplo), 2 instrumentadas en el emulador API 37 y 1 prueba de integración de Spring con H2. La aplicación release se instaló y arrancó en frío. Con el GPS y las notificaciones denegados, Inicio mostró una receta real de TheMealDB. El panel de administración leyó los cinco locales del servicio mediante el túnel USB.

| Clases medidas por JaCoCo | Líneas cubiertas/medidas |
|---|---:|
| Beneficios (compra y filtros) | 13/13 |
| Validaciones | 21/21 |
| CartaRepository | 4/4 |
| RecetaViewModel y la corrutina de carga (contadores de clase) | 10/12 |

Estas clases superan el 80 %. El reporte completo cuenta 113 de 4.422 líneas del módulo (2,56 %), incluidas las pantallas Compose y código generado. Aún queda lógica de sesión, perfil y ubicación mezclada con las pantallas y servicios Android. La medición por clase no acredita por sí sola el 80 % de toda la lógica de la app.

[Reportes de ejecución y cobertura](entrega/reportes-pruebas.zip) · [Bienvenida](entrega/bienvenida-release.png) · [Catálogo conectado](entrega/catalogo-release.png) · [Receta recibida](entrega/receta-release.png) · [Inicio después de girar el emulador](entrega/inicio-horizontal.png)

![Verificación del APK y de la llave académica](entrega/verificacion-firma.png)

Firma v2, certificado RSA de 3072 bits. SHA-256 del APK de laboratorio: `97e8a9d06d916cb115a62f67c29ba6a9c3ff092e22a81be9bafaf7d18c7e6bf1`.

## Evidencia de equipo y entrega

La pauta pide repositorio público accesible al docente, historial de commits reales por integrante y captura del tablero Trello con tareas asignadas. Confirmar la pareja y número de equipo con el docente porque el README original lista cuatro integrantes. Un integrante sube el material grupal a AVA y cada estudiante activa su entrega individual antes del plazo. Conservar la versión entregada sin cambios después del cierre.
