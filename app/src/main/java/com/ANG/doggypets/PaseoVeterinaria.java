package com.ANG.doggypets;

import android.Manifest;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.ContentValues;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.location.Location;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.RatingBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.io.OutputStream;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class PaseoVeterinaria extends AppCompatActivity implements SensorEventListener {

    private TextView tvMascotaRecibida, tvCoordenadas, tvSensorEstado;
    private Spinner spTipoActividad;
    private RadioGroup rgIntensidad;
    private ProgressBar pbSimulacionPaseo;
    private RatingBar rbCalificacionPaseo;
    private ImageView imgHuellaAnimada;

    private SensorManager sensorManager;
    private Sensor acelerometro;
    private LocationManager locationManager;

    private double latitudActual = -33.5985;
    private double longitudActual = -70.6195;
    private double ultimaMagnitudSensor = 9.8;

    private final ExecutorService executorService = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private ObjectAnimator animacionPulso;

    private final ActivityResultLauncher<String[]> permisosUbicacionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> {
                Boolean fineGranted = result.getOrDefault(Manifest.permission.ACCESS_FINE_LOCATION, false);
                Boolean coarseGranted = result.getOrDefault(Manifest.permission.ACCESS_COARSE_LOCATION, false);
                if (Boolean.TRUE.equals(fineGranted) || Boolean.TRUE.equals(coarseGranted)) {
                    obtenerCoordenadas();
                } else {
                    Toast.makeText(this, "Permiso de ubicación denegado", Toast.LENGTH_SHORT).show();
                    if (tvCoordenadas != null) {
                        tvCoordenadas.setText(String.format(Locale.US, "Ref: %.4f, %.4f", latitudActual, longitudActual));
                    }
                }
            });

    private final ActivityResultLauncher<Void> camaraLauncher =
            registerForActivityResult(new ActivityResultContracts.TakePicturePreview(), bitmap -> {
                if (bitmap != null) {
                    if (imgHuellaAnimada != null) {
                        imgHuellaAnimada.setImageBitmap(bitmap);
                    }
                    guardarFotoEnGaleria(bitmap);
                } else {
                    Toast.makeText(this, "No se capturó foto", Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            setContentView(R.layout.activity_paseo_veterinaria);

            imgHuellaAnimada = findViewById(R.id.imgHuellaAnimada);
            tvMascotaRecibida = findViewById(R.id.tvMascotaRecibida);
            tvCoordenadas = findViewById(R.id.tvCoordenadas);
            tvSensorEstado = findViewById(R.id.tvSensorEstado);
            spTipoActividad = findViewById(R.id.spTipoActividad);
            rgIntensidad = findViewById(R.id.rgIntensidad);
            pbSimulacionPaseo = findViewById(R.id.pbSimulacionPaseo);
            rbCalificacionPaseo = findViewById(R.id.rbCalificacionPaseo);

            String nombreMascota = getIntent().getStringExtra(CrudMascotasActivity.EXTRA_NOMBRE_MASCOTA);
            if (tvMascotaRecibida != null && nombreMascota != null && !nombreMascota.isEmpty()) {
                tvMascotaRecibida.setText("Mascota: " + nombreMascota);
            }

            if (spTipoActividad != null) {
                String[] opciones = {"Paseo diario", "Visita veterinaria", "Parque y juego"};
                ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, opciones);
                spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spTipoActividad.setAdapter(spinnerAdapter);
            }

            try {
                sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
                if (sensorManager != null) {
                    acelerometro = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
                }
            } catch (Exception ignored) {
            }

            try {
                locationManager = (LocationManager) getSystemService(LOCATION_SERVICE);
            } catch (Exception ignored) {
            }

            iniciarAnimacionMultimedia();

            configurarClick(R.id.btnIniciarProcesoHilo, v -> ejecutarTareaEnSegundoPlano());
            configurarClick(R.id.btnObtenerUbicacion, v -> verificarPermisoYObtenerUbicacion());

            configurarClick(R.id.btnAbrirMapa, v -> {
                try {
                    Uri uriMapa = Uri.parse("geo:" + latitudActual + "," + longitudActual + "?q=veterinaria");
                    Intent intentMapa = new Intent(Intent.ACTION_VIEW, uriMapa);
                    startActivity(Intent.createChooser(intentMapa, "Abrir mapa con"));
                } catch (Exception e) {
                    Toast.makeText(this, "No hay aplicación de mapas disponible", Toast.LENGTH_SHORT).show();
                }
            });

            configurarClick(R.id.btnCompartirResumen, v -> {
                try {
                    Intent intentCompartir = new Intent(Intent.ACTION_SEND);
                    intentCompartir.setType("text/plain");
                    intentCompartir.putExtra(Intent.EXTRA_TEXT, construirResumenPaseo());
                    startActivity(Intent.createChooser(intentCompartir, "Compartir resumen"));
                } catch (Exception e) {
                    Toast.makeText(this, "No se pudo compartir", Toast.LENGTH_SHORT).show();
                }
            });

            configurarClick(R.id.btnLlamarVet, v -> {
                try {
                    Intent intentDial = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:+56972386910"));
                    startActivity(intentDial);
                } catch (Exception e) {
                    Toast.makeText(this, "No se pudo abrir el marcador", Toast.LENGTH_SHORT).show();
                }
            });

            configurarClick(R.id.btnCorreoVet, v -> {
                try {
                    Intent intentCorreo = new Intent(Intent.ACTION_SENDTO);
                    intentCorreo.setData(Uri.parse("mailto:"));
                    intentCorreo.putExtra(Intent.EXTRA_SUBJECT, "Resumen DoggyPets");
                    intentCorreo.putExtra(Intent.EXTRA_TEXT, construirResumenPaseo());
                    startActivity(Intent.createChooser(intentCorreo, "Enviar correo"));
                } catch (Exception e) {
                    Toast.makeText(this, "No se pudo abrir correo", Toast.LENGTH_SHORT).show();
                }
            });

            configurarClick(R.id.btnWebCuidados, v -> {
                try {
                    Intent intentWeb = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.who.int"));
                    startActivity(intentWeb);
                } catch (Exception e) {
                    Toast.makeText(this, "No se pudo abrir el navegador", Toast.LENGTH_SHORT).show();
                }
            });

            configurarClick(R.id.btnIrHorarios, v ->
                    startActivity(new Intent(this, HorariosActivity.class)));

            configurarClick(R.id.btnIrMascotas, v ->
                    startActivity(new Intent(this, CrudMascotasActivity.class)));

            String modoInicial = getIntent().getStringExtra(CrudMascotasActivity.EXTRA_MODO_INICIAL);
            if ("CAMARA".equals(modoInicial)) {
                abrirCamara();
            } else if ("GPS".equals(modoInicial)) {
                verificarPermisoYObtenerUbicacion();
            } else if ("SENSOR_HILO".equals(modoInicial)) {
                if (tvSensorEstado != null) {
                    tvSensorEstado.setText(String.format(Locale.US, "Acelerómetro activo: %.1f m/s²", ultimaMagnitudSensor));
                }
            }
        } catch (Exception e) {
            Toast.makeText(this, "Error al iniciar pantalla: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void configurarClick(int idVista, View.OnClickListener listener) {
        View vista = findViewById(idVista);
        if (vista != null) {
            vista.setOnClickListener(listener);
        }
    }

    public void abrirCamara() {
        try {
            camaraLauncher.launch(null);
        } catch (Exception e) {
            Toast.makeText(this, "Error al abrir cámara: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void guardarFotoEnGaleria(Bitmap bitmap) {
        try {
            ContentValues values = new ContentValues();
            values.put(MediaStore.Images.Media.DISPLAY_NAME, "DoggyPets_" + System.currentTimeMillis() + ".jpg");
            values.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
            values.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/DoggyPets");

            Uri uri = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
            if (uri == null) {
                Toast.makeText(this, "No se pudo crear archivo en galería", Toast.LENGTH_SHORT).show();
                return;
            }

            try (OutputStream out = getContentResolver().openOutputStream(uri)) {
                if (out != null && bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)) {
                    Toast.makeText(this, "Foto guardada en la galería", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "No se pudo guardar la foto", Toast.LENGTH_SHORT).show();
                }
            }
        } catch (Exception e) {
            Toast.makeText(this, "Error al guardar en galería: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void iniciarAnimacionMultimedia() {
        if (imgHuellaAnimada == null) return;
        animacionPulso = ObjectAnimator.ofFloat(imgHuellaAnimada, "scaleX", 1.0f, 1.15f);
        animacionPulso.setDuration(700);
        animacionPulso.setRepeatCount(ValueAnimator.INFINITE);
        animacionPulso.setRepeatMode(ValueAnimator.REVERSE);
        animacionPulso.start();
    }

    private String construirResumenPaseo() {
        String mascotaTexto = tvMascotaRecibida != null ? tvMascotaRecibida.getText().toString() : "Mascota";
        String actividad = (spTipoActividad != null && spTipoActividad.getSelectedItem() != null)
                ? spTipoActividad.getSelectedItem().toString() : "Paseo";
        String intensidad = "Normal";
        if (rgIntensidad != null && rgIntensidad.getCheckedRadioButtonId() != -1) {
            RadioButton rb = findViewById(rgIntensidad.getCheckedRadioButtonId());
            if (rb != null) {
                intensidad = rb.getText().toString();
            }
        }
        float estrellas = rbCalificacionPaseo != null ? rbCalificacionPaseo.getRating() : 0f;
        return mascotaTexto
                + " | Actividad: " + actividad
                + " | Intensidad: " + intensidad
                + " | GPS: " + latitudActual + ", " + longitudActual
                + " | Valoración: " + estrellas + "/5";
    }

    private void verificarPermisoYObtenerUbicacion() {
        try {
            boolean fineOk = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                    == PackageManager.PERMISSION_GRANTED;
            boolean coarseOk = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                    == PackageManager.PERMISSION_GRANTED;

            if (fineOk || coarseOk) {
                obtenerCoordenadas();
            } else {
                permisosUbicacionLauncher.launch(new String[]{
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                });
            }
        } catch (Exception e) {
            Toast.makeText(this, "GPS no disponible en este equipo", Toast.LENGTH_SHORT).show();
        }
    }

    private void obtenerCoordenadas() {
        if (locationManager == null || tvCoordenadas == null) return;
        try {
            Location lastKnown = null;
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                    == PackageManager.PERMISSION_GRANTED) {
                lastKnown = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
            }
            if (lastKnown == null && ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                    == PackageManager.PERMISSION_GRANTED) {
                lastKnown = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
            }

            if (lastKnown != null) {
                latitudActual = lastKnown.getLatitude();
                longitudActual = lastKnown.getLongitude();
                tvCoordenadas.setText(String.format(Locale.US, "%.5f, %.5f", latitudActual, longitudActual));
            } else {
                tvCoordenadas.setText(String.format(Locale.US, "Ref: %.4f, %.4f", latitudActual, longitudActual));
            }
        } catch (SecurityException e) {
            Toast.makeText(this, "Error de permisos GPS: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "Error al leer GPS: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void ejecutarTareaEnSegundoPlano() {
        if (pbSimulacionPaseo != null) {
            pbSimulacionPaseo.setProgress(0);
        }
        executorService.execute(() -> {
            for (int i = 1; i <= 10; i++) {
                try {
                    Thread.sleep(200);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
                int progreso = i * 10;
                mainHandler.post(() -> {
                    if (pbSimulacionPaseo != null) {
                        pbSimulacionPaseo.setProgress(progreso);
                    }
                });
            }
            mainHandler.post(() -> Toast.makeText(this, "Recorrido procesado en segundo plano", Toast.LENGTH_SHORT).show());
        });
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER && tvSensorEstado != null) {
            float x = event.values[0];
            float y = event.values[1];
            float z = event.values[2];
            ultimaMagnitudSensor = Math.sqrt(x * x + y * y + z * z);
            if (ultimaMagnitudSensor > 13.5) {
                tvSensorEstado.setText(String.format(Locale.US, "Movimiento detectado (%.1f m/s²)", ultimaMagnitudSensor));
            } else {
                tvSensorEstado.setText(String.format(Locale.US, "Reposo / leve (%.1f m/s²)", ultimaMagnitudSensor));
            }
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (sensorManager != null && acelerometro != null) {
            try {
                sensorManager.registerListener(this, acelerometro, SensorManager.SENSOR_DELAY_UI);
            } catch (Exception ignored) {
            }
        }
        if (animacionPulso != null && animacionPulso.isPaused()) {
            animacionPulso.resume();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (sensorManager != null) {
            try {
                sensorManager.unregisterListener(this);
            } catch (Exception ignored) {
            }
        }
        if (animacionPulso != null && animacionPulso.isRunning()) {
            animacionPulso.pause();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (animacionPulso != null) {
            animacionPulso.cancel();
        }
        executorService.shutdown();
    }
}