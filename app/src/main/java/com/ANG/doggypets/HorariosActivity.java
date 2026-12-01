package com.ANG.doggypets;

import android.app.AlertDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import com.google.firebase.auth.FirebaseAuth;


import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class HorariosActivity extends AppCompatActivity
        implements HorarioAdapter.OnHorarioClickListener {

    private HorarioRepositorio repositorio;
    private HorarioAdapter adapter;
    private ListenerRegistration listenerHorarios;

    private String horaSeleccionada = "";
    private String idMascota = "";
    private String nombreMascota = "";

    private float pesoMascota = 0f;
    private float racionMascota = 0f;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_horarios);
        // Botón para volver a la pantalla anterior
        Button btnVolver = findViewById(R.id.btnVolver);

        btnVolver.setOnClickListener(v -> {
            finish();
        });

// Botón para cerrar sesión
        Button btnCerrarSesion = findViewById(R.id.btnCerrarSesion);

        btnCerrarSesion.setOnClickListener(v -> {

            new AlertDialog.Builder(this)
                    .setTitle("Cerrar sesión")
                    .setMessage("¿Estás seguro de cerrar sesión?")
                    .setPositiveButton("Sí", (dialog, which) -> {

                        FirebaseAuth.getInstance().signOut();

                        Intent intent = new Intent(
                                HorariosActivity.this,
                                LoginActivity.class
                        );

                        intent.setFlags(
                                Intent.FLAG_ACTIVITY_NEW_TASK |
                                        Intent.FLAG_ACTIVITY_CLEAR_TASK
                        );

                        startActivity(intent);
                        finish();

                    })
                    .setNegativeButton("Cancelar", null)
                    .show();
        });

        if (getIntent() != null) {

            String extraId = getIntent().getStringExtra(
                    CrudMascotasActivity.EXTRA_ID_MASCOTA);

            String extraNombre = getIntent().getStringExtra(
                    CrudMascotasActivity.EXTRA_NOMBRE_MASCOTA);

            String extraPeso = getIntent().getStringExtra(
                    CrudMascotasActivity.EXTRA_PESO_MASCOTA);

            String extraRacion = getIntent().getStringExtra(
                    CrudMascotasActivity.EXTRA_RACION_MASCOTA);

            if (extraId != null) {
                idMascota = extraId.trim();
            }

            if (extraNombre != null) {
                nombreMascota = extraNombre.trim();
            }

            try {
                if (extraPeso != null &&
                        !extraPeso.trim().isEmpty()) {

                    pesoMascota = Float.parseFloat(
                            extraPeso.trim());
                }
            } catch (NumberFormatException ignored) {
            }

            try {
                if (extraRacion != null &&
                        !extraRacion.trim().isEmpty()) {

                    racionMascota = Float.parseFloat(
                            extraRacion.trim());
                }
            } catch (NumberFormatException ignored) {
            }
        }

        TextView tvTitulo = findViewById(R.id.tvTitulo);

        if (tvTitulo != null && !nombreMascota.isEmpty()) {
            tvTitulo.setText("Horarios - " + nombreMascota);
        }

        repositorio = new HorarioRepositorio(idMascota);

        RecyclerView rvHorarios =
                findViewById(R.id.rvHorarios);

        rvHorarios.setLayoutManager(
                new LinearLayoutManager(this));

        adapter = new HorarioAdapter(this);

        rvHorarios.setAdapter(adapter);

        View btnAgregar = findViewById(R.id.btnAgregar);

        if (btnAgregar != null) {
            btnAgregar.setOnClickListener(
                    v -> mostrarDialogoHorario(null));
        }

        cargarHorarios();
    }

    private void cargarHorarios() {

        if (listenerHorarios != null) {
            listenerHorarios.remove();
        }

        listenerHorarios = repositorio.escucharHorarios(
                (value, error) -> {

                    if (error != null) {

                        Log.e("DOGGYPETS",
                                "Error al cargar horarios", error);

                        Toast.makeText(this,
                                "Error al cargar horarios: "
                                        + error.getMessage(),
                                Toast.LENGTH_LONG).show();

                        return;
                    }

                    if (value != null) {

                        List<HorarioComida> lista =
                                new ArrayList<>();

                        for (DocumentSnapshot doc :
                                value.getDocuments()) {

                            try {

                                HorarioComida item =
                                        doc.toObject(HorarioComida.class);

                                if (item != null) {

                                    if (item.getId_horario() == null ||
                                            item.getId_horario().isEmpty()) {

                                        item.setId_horario(doc.getId());
                                    }

                                    lista.add(item);
                                }

                            } catch (Exception e) {

                                Log.e("DOGGYPETS",
                                        "Error al leer horario", e);

                                Toast.makeText(this,
                                        "Error al leer un horario: "
                                                + e.getMessage(),
                                        Toast.LENGTH_LONG).show();
                            }
                        }

                        Collections.sort(lista,
                                Comparator.comparing(
                                        h -> h.getHora() != null
                                                ? h.getHora() : ""));

                        adapter.setHorarios(lista);
                        adapter.notifyDataSetChanged();

                        Log.d("DOGGYPETS",
                                "Horarios encontrados: " + lista.size());
                    }
                });
    }

    private void mostrarDialogoHorario(
            HorarioComida horarioExistente) {

        AlertDialog.Builder builder =
                new AlertDialog.Builder(this);

        View view = LayoutInflater.from(this)
                .inflate(R.layout.dialog_horario, null);

        builder.setView(view);

        Button btnSeleccionarHora =
                view.findViewById(R.id.btnSeleccionarHora);

        TextView tvHoraSeleccionada =
                view.findViewById(R.id.tvHoraSeleccionada);

        EditText etGramos =
                view.findViewById(R.id.etGramos);

        CheckBox cbLun = view.findViewById(R.id.cbLun);
        CheckBox cbMar = view.findViewById(R.id.cbMar);
        CheckBox cbMie = view.findViewById(R.id.cbMie);
        CheckBox cbJue = view.findViewById(R.id.cbJue);
        CheckBox cbVie = view.findViewById(R.id.cbVie);
        CheckBox cbSab = view.findViewById(R.id.cbSab);
        CheckBox cbDom = view.findViewById(R.id.cbDom);

        if (horarioExistente != null) {

            horaSeleccionada =
                    horarioExistente.getHora() != null
                            ? horarioExistente.getHora() : "";

            tvHoraSeleccionada.setText(
                    "Hora: " + horaSeleccionada);

            etGramos.setText(String.valueOf(
                    horarioExistente.getCantidad_gramos()));

            List<String> dias =
                    horarioExistente.getDias() != null
                            ? horarioExistente.getDias()
                            : new ArrayList<>();

            cbLun.setChecked(dias.contains("Lunes"));
            cbMar.setChecked(dias.contains("Martes"));
            cbMie.setChecked(dias.contains("Miércoles"));
            cbJue.setChecked(dias.contains("Jueves"));
            cbVie.setChecked(dias.contains("Viernes"));
            cbSab.setChecked(dias.contains("Sábado"));
            cbDom.setChecked(dias.contains("Domingo"));

        } else {

            horaSeleccionada = "12:00";

            tvHoraSeleccionada.setText(
                    "Hora: " + horaSeleccionada);

            if (racionMascota > 0) {

                etGramos.setText(
                        String.valueOf((int) racionMascota));
            }
        }

        btnSeleccionarHora.setOnClickListener(v -> {

            TimePickerDialog timePickerDialog =
                    new TimePickerDialog(this,
                            (view1, hourOfDay, minute) -> {

                                horaSeleccionada = String.format(
                                        Locale.getDefault(),
                                        "%02d:%02d",
                                        hourOfDay, minute);

                                tvHoraSeleccionada.setText(
                                        "Hora: " + horaSeleccionada);

                            }, 12, 0, true);

            timePickerDialog.show();
        });

        builder.setPositiveButton("Guardar", null);

        builder.setNegativeButton("Cancelar",
                (dialog, which) -> dialog.dismiss());

        AlertDialog dialog = builder.create();

        dialog.show();

        Button btnGuardar = dialog.getButton(
                AlertDialog.BUTTON_POSITIVE);

        btnGuardar.setOnClickListener(v -> {

            String gramosStr =
                    etGramos.getText().toString().trim();

            List<String> diasSeleccionados =
                    new ArrayList<>();

            if (cbLun.isChecked())
                diasSeleccionados.add("Lunes");

            if (cbMar.isChecked())
                diasSeleccionados.add("Martes");

            if (cbMie.isChecked())
                diasSeleccionados.add("Miércoles");

            if (cbJue.isChecked())
                diasSeleccionados.add("Jueves");

            if (cbVie.isChecked())
                diasSeleccionados.add("Viernes");

            if (cbSab.isChecked())
                diasSeleccionados.add("Sábado");

            if (cbDom.isChecked())
                diasSeleccionados.add("Domingo");

            if (horaSeleccionada.isEmpty()) {

                Toast.makeText(this,
                        "Selecciona una hora",
                        Toast.LENGTH_SHORT).show();

                return;
            }

            int gramos;

            try {

                gramos = Integer.parseInt(gramosStr);

            } catch (NumberFormatException e) {

                etGramos.setError("Ingresa un número");

                return;
            }

            if (gramos < 50 || gramos > 500) {

                etGramos.setError(
                        "Debe ser entre 50 y 500");

                return;
            }

            if (diasSeleccionados.isEmpty()) {

                Toast.makeText(this,
                        "Selecciona al menos un día",
                        Toast.LENGTH_SHORT).show();

                return;
            }

            HorarioComida nuevoHorario =
                    new HorarioComida();

            nuevoHorario.setId_mascota(idMascota);
            nuevoHorario.setNombre_mascota(nombreMascota);
            nuevoHorario.setPeso_mascota(pesoMascota);
            nuevoHorario.setRacion_mascota(racionMascota);
            nuevoHorario.setHora(horaSeleccionada);
            nuevoHorario.setCantidad_gramos(gramos);
            nuevoHorario.setDias(diasSeleccionados);

            btnGuardar.setEnabled(false);
            btnGuardar.setText("Guardando...");

            Task<Void> operacion;

            if (horarioExistente == null) {

                operacion = repositorio.crear(nuevoHorario);

            } else {

                nuevoHorario.setId_horario(
                        horarioExistente.getId_horario());

                operacion =
                        repositorio.actualizar(nuevoHorario);
            }

            operacion.addOnSuccessListener(unused -> {

                Toast.makeText(this,
                        horarioExistente == null
                                ? "Horario guardado correctamente"
                                : "Horario actualizado correctamente",
                        Toast.LENGTH_SHORT).show();

                dialog.dismiss();

            }).addOnFailureListener(e -> {

                btnGuardar.setEnabled(true);
                btnGuardar.setText("Guardar");

                Log.e("DOGGYPETS",
                        "Error al guardar horario", e);

                Toast.makeText(this,
                        "Error al guardar: " + e.getMessage(),
                        Toast.LENGTH_LONG).show();
            });
        });
    }

    @Override
    public void onEditClick(HorarioComida horario) {

        mostrarDialogoHorario(horario);
    }

    @Override
    public void onDeleteClick(HorarioComida horario) {

        new AlertDialog.Builder(this)

                .setTitle("Eliminar horario")

                .setMessage(
                        "¿Estás seguro de eliminar este horario?")

                .setPositiveButton("Sí", (dialog, which) -> {

                    repositorio.eliminar(
                                    horario.getId_horario())

                            .addOnSuccessListener(unused -> {

                                Toast.makeText(this,
                                        "Horario eliminado",
                                        Toast.LENGTH_SHORT).show();

                            })

                            .addOnFailureListener(e -> {

                                Toast.makeText(this,
                                        "Error al eliminar: "
                                                + e.getMessage(),
                                        Toast.LENGTH_LONG).show();
                            });
                })

                .setNegativeButton("No", null)

                .show();
    }

    @Override
    protected void onDestroy() {

        if (listenerHorarios != null) {
            listenerHorarios.remove();
        }

        super.onDestroy();
    }
}