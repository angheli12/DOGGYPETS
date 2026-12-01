# DOGGYPETS

Aplicación Android desarrollada en Java y XML para la gestión de mascotas, horarios/paseos, registro con ubicación GPS y sensor, captura multimedia y almacenamiento local (SQLite) y en la nube (Firebase Authentication y Cloud Firestore).

## Resumen
DOGGYPETS permite registrar y administrar mascotas, organizar horarios o paseos, obtener coordenadas GPS y ver información de sensores, capturar imágenes mediante cámara/galería, compartir resúmenes de actividad y gestionar usuarios y datos remotos en Firebase junto con persistencia local en SQLite.

## Requisitos de ejecución y versiones
* **IDE:** Android Studio
* **Lenguaje e interfaz:** Java y layouts XML
* *Versión de Android (SDK):* 'minSdk = 31', 'targetsdk = 36', 'compilesdk = 36'
* *Versión de Android Gradle Plugin (AGP):* '9.0.1'
* *Versión de la aplicacion: ** '1.0'
* **Entorno de ejecución:** Disposito emulador con GPS/ubicación, cámara y conexión a internet (para servicios de Firebase)
* **Servicios externos:** Proyecto Firebase configurado con `google-services.json`, Authentication y Cloud Firestore activos

### Intents explícitos
* Navegación entre pantallas internas de la aplicación ( Mascotas, Horarios, Paseo/GPS/Sensor, Cámara y Galería), enviando datos relevantes entre Activities según corresponda.

### Intents implícitos
* **Compartir resumen (`ACTION_SEND`):** Envía el resumen del paseo o actividad (mascota, actividad, intensidad, coordenadas GPS y valoración) a aplicaciones compatibles.
* **Llamada / Marcado (`ACTION_DIAL`):** Abre el marcador telefónico con el número de contacto de veterinaria.
* **Correo electrónico (`ACTION_SENDTO` / `mailto:`):** Abre la aplicación de correo para enviar información o fichas.
* **Navegador web (`ACTION_VIEW`):** Abre enlaces externos (como guías de cuidado) en el navegador.
* **Cámara / Multimedia (`MediaStore.ACTION_IMAGE_CAPTURE` / selección de imagen):** Captura o selecciona imágenes para mostrarlas en la aplicación.

## Pasos de prueba
1. **Abrir el proyecto:** Clona el repositorio en Android Studio y espera a que finalice la sincronización de Gradle.
2. **Compilar e instalar:** Ejecuta la aplicación en un emulador o dispositivo Android, o instala el archivo `app/build/outputs/apk/debug/app-debug.apk`.
3. **Autenticación y Cloud Firestore:** Registra o inicia sesión con una cuenta de prueba y comprueba la creación, lectura, actualización y eliminación de documentos en Firestore.
4. **Persistencia local (SQLite):** Realiza operaciones CRUD locales, cierra la aplicación (incluso sin conexión a internet) y vuelve a abrirla para verificar que los datos se mantienen.
5. **Permisos, GPS, sensor, cámara e Intents:** Acepta los permisos requeridos, obtén la ubicación GPS, revisa la lectura del sensor, captura una foto y prueba los *Intents* de compartir, marcador, correo o navegador.

## Capturas de pantalla
**se encuentra en carpeta captura