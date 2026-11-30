package com.ANG.doggypets;

import android.app.AlertDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.DocumentSnapshot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class HorariosActivity extends AppCompatActivity implements HorarioAdapter.OnHorarioClickListener {

    private HorarioRepositorio repositorio;
    private HorarioAdapter adapter;
    private String horaSeleccionada = "";

    private String idMascota = "";
    private String nombreMascota = "";
    private float pesoMascota = 0f;
    private float racionMascota = 0f;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_horarios);

        if (getIntent() != null) {
            String extraId = getIntent().getStringExtra(CrudMascotasActivity.EXTRA_ID_MASCOTA);
            String extraNombre = getIntent().getStringExtra(CrudMascotasActivity.EXTRA_NOMBRE_MASCOTA);
            String extraPeso = getIntent().getStringExtra(CrudMascotasActivity.EXTRA_PESO_MASCOTA);
            String extraRacion = getIntent().getStringExtra(CrudMascotasActivity.EXTRA_RACION_MASCOTA);

            if (extraId != null) {
                idMascota = extraId.trim();
            }
            if (extraNombre != null) {
                nombreMascota = extraNombre.trim();
            }
            try {
                if (extraPeso != null && !extraPeso.trim().isEmpty()) {
                    pesoMascota = Float.parseFloat(extraPeso.trim());
                }
            } catch (NumberFormatException ignored) {
            }
            try {
                if (extraRacion != null && !extraRacion.trim().isEmpty()) {
                    racionMascota = Float.parseFloat(extraRacion.trim());
                }
            } catch (NumberFormatException ignored) {
            }
        }

        TextView tvTitulo = findViewById(R.id.tvTitulo);
        if (tvTitulo != null && !nombreMascota.isEmpty()) {
            tvTitulo.setText("Horarios - " + nombreMascota);
        }

        repositorio = new HorarioRepositorio(idMascota);

        RecyclerView rvHorarios = findViewById(R.id.rvHorarios);
        rvHorarios.setLayoutManager(new LinearLayoutManager(this));
        adapter = new HorarioAdapter(this);
        rvHorarios.setAdapter(adapter);

        View btnAgregar = findViewById(R.id.btnAgregar);
        if (btnAgregar != null) {
            btnAgregar.setOnClickListener(v -> mostrarDialogoHorario(null));
        }

        repositorio.escucharHorarios((value, error) -> {
            if (error != null) {
                Toast.makeText(this, "Error al cargar horarios: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                return;
            }
            if (value != null) {
                List<HorarioComida> lista = new ArrayList<>();
                for (DocumentSnapshot doc : value.getDocuments()) {
                    HorarioComida item = doc.toObject(HorarioComida.class);
                    if (item != null) {
                        if (item.getId_horario() == null || item.getId_horario().isEmpty()) {
                            item.setId_horario(doc.getId());
                        }
                        lista.add(item);
                    }
                }
                Collections.sort(lista, Comparator.comparing(
                        h -> h.getHora() != null ? h.getHora() : "",
                        Comparator.naturalOrder()
                ));
                adapter.setHorarios(lista);
            }
        });
    }

    private void mostrarDialogoHorario(HorarioComida horarioExistente) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_horario, null);
        builder.setView(view);

        Button btnSeleccionarHora = view.findViewById(R.id.btnSeleccionarHora);
        TextView tvHoraSeleccionada = view.findViewById(R.id.tvHoraSeleccionada);
        EditText etGramos = view.findViewById(R.id.etGramos);

        CheckBox cbLun = view.findViewById(R.id.cbLun);
        CheckBox cbMar = view.findViewById(R.id.cbMar);
        CheckBox cbMie = view.findViewById(R.id.cbMie);
        CheckBox cbJue = view.findViewById(R.id.cbJue);
        CheckBox cbVie = view.findViewById(R.id.cbVie);
        CheckBox cbSab = view.findViewById(R.id.cbSab);
        CheckBox cbDom = view.findViewById(R.id.cbDom);

        if (horarioExistente != null) {
            horaSeleccionada = horarioExistente.getHora() != null ? horarioExistente.getHora() : "";
            tvHoraSeleccionada.setText("Hora: " + horaSeleccionada);
            etGramos.setText(String.valueOf(horarioExistente.getCantidad_gramos()));
            List<String> dias = horarioExistente.getDias() != null ? horarioExistente.getDias() : new ArrayList<>();
            cbLun.setChecked(dias.contains("Lunes"));
            cbMar.setChecked(dias.contains("Martes"));
            cbMie.setChecked(dias.contains("Miércoles"));
            cbJue.setChecked(dias.contains("Jueves"));
            cbVie.setChecked(dias.contains("Viernes"));
            cbSab.setChecked(dias.contains("Sábado"));
            cbDom.setChecked(dias.contains("Domingo"));
        } else {
            horaSeleccionada = "";
            if (racionMascota > 0) {
                etGramos.setText(String.valueOf((int) racionMascota));
            }
        }

        btnSeleccionarHora.setOnClickListener(v -> {
            TimePickerDialog timePickerDialog = new TimePickerDialog(this, (view1, hourOfDay, minute) -> {
                horaSeleccionada = String.format(Locale.getDefault(), "%02d:%02d", hourOfDay, minute);
                tvHoraSeleccionada.setText("Hora: " + horaSeleccionada);
            }, 12, 0, true);
            timePickerDialog.show();
        });

        builder.setPositiveButton("Guardar", null);
        builder.setNegativeButton("Cancelar", (dialog, which) -> dialog.dismiss());

        AlertDialog dialog = builder.create();
        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String gramosStr = etGramos.getText().toString().trim();
            List<String> diasSeleccionados = new ArrayList<>();
            if (cbLun.isChecked()) diasSeleccionados.add("Lunes");
            if (cbMar.isChecked()) diasSeleccionados.add("Martes");
            if (cbMie.isChecked()) diasSeleccionados.add("Miércoles");
            if (cbJue.isChecked()) diasSeleccionados.add("Jueves");
            if (cbVie.isChecked()) diasSeleccionados.add("Viernes");
            if (cbSab.isChecked()) diasSeleccionados.add("Sábado");
            if (cbDom.isChecked()) diasSeleccionados.add("Domingo");

            if (horaSeleccionada.isEmpty()) {
                Toast.makeText(this, "Selecciona una hora", Toast.LENGTH_SHORT).show();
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
                etGramos.setError("Debe ser entre 50 y 500");
                return;
            }

            if (diasSeleccionados.isEmpty()) {
                Toast.makeText(this, "Selecciona al menos un día", Toast.LENGTH_SHORT).show();
                return;
            }

            HorarioComida nuevoHorario = new HorarioComida();
            nuevoHorario.setId_mascota(idMascota);
            nuevoHorario.setNombre_mascota(nombreMascota);
            nuevoHorario.setPeso_mascota(pesoMascota);
            nuevoHorario.setRacion_mascota(racionMascota);
            nuevoHorario.setHora(horaSeleccionada);
            nuevoHorario.setCantidad_gramos(gramos);
            nuevoHorario.setDias(diasSeleccionados);

            if (horarioExistente == null) {
                repositorio.crear(nuevoHorario);
                Toast.makeText(this, "Horario guardado", Toast.LENGTH_SHORT).show();
            } else {
                nuevoHorario.setId_horario(horarioExistente.getId_horario());
                repositorio.actualizar(nuevoHorario);
                Toast.makeText(this, "Horario actualizado", Toast.LENGTH_SHORT).show();
            }
            dialog.dismiss();
        });
    }

    @Override
    public void onEditClick(HorarioComida horario) {
        mostrarDialogoHorario(horario);
    }

    @Override
    public void onDeleteClick(HorarioComida horario) {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar")
                .setMessage("¿Estás seguro de eliminar este horario?")
                .setPositiveButton("Sí", (dialog, which) -> {
                    repositorio.eliminar(horario.getId_horario());
                    Toast.makeText(this, "Horario eliminado", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("No", null)
                .show();
    }
}