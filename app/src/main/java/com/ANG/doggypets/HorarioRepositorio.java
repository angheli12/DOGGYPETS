package com.ANG.doggypets;

import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreSettings;
import com.google.firebase.firestore.QuerySnapshot;

public class HorarioRepositorio {

    private final CollectionReference collectionReference;
    private final String idMascotaFiltro;

    public HorarioRepositorio() {
        this("");
    }

    public HorarioRepositorio(String idMascota) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        try {
            FirebaseFirestoreSettings settings = new FirebaseFirestoreSettings.Builder()
                    .setPersistenceEnabled(true)
                    .build();
            db.setFirestoreSettings(settings);
        } catch (Exception ignored) {
        }

        this.idMascotaFiltro = idMascota != null ? idMascota.trim() : "";
        this.collectionReference = db.collection("horarios");
    }

    public void crear(HorarioComida horario) {
        String id = collectionReference.document().getId();
        horario.setId_horario(id);
        collectionReference.document(id).set(horario);
    }

    public void escucharHorarios(EventListener<QuerySnapshot> listener) {
        if (!idMascotaFiltro.isEmpty()) {
            collectionReference.whereEqualTo("id_mascota", idMascotaFiltro)
                    .addSnapshotListener(listener);
        } else {
            collectionReference.addSnapshotListener(listener);
        }
    }

    public void actualizar(HorarioComida horario) {
        if (horario.getId_horario() != null && !horario.getId_horario().isEmpty()) {
            collectionReference.document(horario.getId_horario()).set(horario);
        }
    }

    public void eliminar(String idHorario) {
        if (idHorario != null && !idHorario.isEmpty()) {
            collectionReference.document(idHorario).delete();
        }
    }
}