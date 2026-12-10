# Cocina Capital | Beneficios gastronómicos en Viña del Mar

**Examen Transversal de Desarrollo Móvil · DSY1105**

**Integrantes:** Juan Pablo Campos, Erik Carrasco, Karen Gajardo y Pablo Retamal.

[Descargar la APK final firmada para Android](https://github.com/panc0nchanch01/CocinaCapital/raw/refs/heads/main/entrega/CocinaCapital-AWS-mapas.apk)

## El caso que se nos fue asignado

Pensamos en alguien que sale a comer en Con Con y quiere aprovechar una promoción. Antes de elegir necesita responder tres preguntas: ¿qué ofrece el local?, ¿cuánto cuesta? y ¿dónde queda? Hicimos Cocina Capital para que pueda comparar los beneficios, ubicar el local en el mapa y guardar el comprobante de su compra en el mismo teléfono.

## Cómo lo resolvimos

Al entrar, la persona puede revisar promociones o buscar locales por comuna y distancia. En el mapa puede acercarse, mover la vista y tocar un marcador para ver la ficha del local. Si elige una promoción, puede comprar un ticket con saldo de demostración. Después puede volver a **Mis tickets** y consultar su voucher. La compra simula el uso de un beneficio, sin mover dinero real.

Para mantener el catálogo al día, hicimos un panel desde el que se pueden agregar locales, corregir sus datos o retirarlos. Así podemos cambiar una ficha en el servidor y verla en el teléfono al actualizar el catálogo, sin tener que distribuir otra APK.

## La aplicación en pantalla

| Bienvenida | Mapa interactivo |
| --- | --- |
| <img src="entrega/bienvenida-release.png" alt="Pantalla de bienvenida de Cocina Capital" width="260"> | <img src="entrega/mapa-interactivo-apk.png" alt="Mapa de la aplicación con marcadores de locales" width="260"> |
| Desde aquí se puede ingresar o crear una cuenta de prueba. | Cada marcador permite abrir la ficha de un local y decidir si interesa su ubicación. |

## Recorridos dentro de la app

```mermaid
flowchart TD
    A[Bienvenida] --> B[Registro o inicio de sesión]
    B --> C[Inicio]
    C --> D[Buscar locales]
    D --> E[Mapa]
    E --> F[Ficha del local]
    C --> G[Promociones]
    G --> H[Comprar con saldo de demostración]
    H --> I[Ticket guardado]
    C --> J[Mis tickets]
    J --> K[Consultar voucher]
    C --> L[Perfil]
    L --> M[Administración del catálogo]
```

## Qué guardamos en el teléfono y qué compartimos

Elegimos **Kotlin y Jetpack Compose** para las pantallas. Con **Room** guardamos la cuenta de prueba, la sesión, el saldo y los tickets en cada dispositivo. El catálogo sí es compartido: la app consulta una API que hicimos con **Spring Boot**, desplegada en **AWS Academy (EC2)**. Si el laboratorio está apagado, la app permite explorar los locales disponibles en el teléfono. Para sincronizar cambios, el servidor debe estar encendido.

```mermaid
flowchart LR
    A[App Android] -->|Cuenta, saldo y tickets| R[(Room en el teléfono)]
    A -->|Catálogo por HTTPS| C[Caddy en EC2]
    C --> S[API Spring Boot]
    S --> H[(Catálogo en H2)]
    A -->|Mapa| O[OpenStreetMap]
```

| Acción sobre el catálogo | Método y ruta |
| --- | --- |
| Consultar los locales | `GET /api/locales` |
| Agregar un local | `POST /api/locales` |
| Actualizar su ficha | `PUT /api/locales/{id}` |
| Retirarlo del catálogo | `DELETE /api/locales/{id}` |

La consulta es pública. Para modificar el catálogo, el panel pide una clave que el servidor valida en cada operación. La ubicación usa el GPS del teléfono y el mapa se muestra con osmdroid. Usamos Nominatim para las consultas de direcciones.

## Cómo probar la entrega

1. Descargar la APK firmada desde el enlace de arriba e instalarla en un teléfono con Android 8.0 o superior. Si Android lo solicita, autorizar la instalación desde la aplicación que abrió el archivo.
2. Abrir **Cocina Capital**, registrar una cuenta con datos ficticios e iniciar sesión.
3. Buscar un local en el mapa, acercarse y tocar su marcador. Para probar la búsqueda por cercanía, permitir el acceso a la ubicación.
4. Elegir una promoción que alcance con el saldo disponible, comprar el ticket y abrir **Mis tickets** para revisar el voucher.

<details>
<summary>Pruebas del proyecto y verificación de la firma</summary>

Desde la raíz del proyecto, con el SDK de Android instalado y Maven disponible:

```bash
# Validaciones, filtros y lógica de compra
bash gradlew :app:testDebugUnitTest

# Pruebas en un emulador abierto o teléfono conectado
bash gradlew :app:connectedDebugAndroidTest

# Backend y pruebas de integración con H2
mvn -f backend/pom.xml verify

# Firma de la APK que entregamos
"$ANDROID_HOME/build-tools/35.0.0/apksigner" verify --verbose entrega/CocinaCapital-AWS-mapas.apk
```

Verificamos la APK de esta entrega con `apksigner`: tiene firma v2 y un firmante. Su SHA-256 es `99478a4d6f2636ceaf98c090ce2adcaef3558bb27a116c779a625ecccf025168`.

</details>

<a href="entrega/Video%20Cocina%20Capital%20y%20funciones.mp4">
  <img src="entrega/inicio-horizontal.png" alt="Ver video demostración: Cocina Capital y funciones" width="300">
</a>
