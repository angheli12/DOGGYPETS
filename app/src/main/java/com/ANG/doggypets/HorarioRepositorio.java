package com.ANG.doggypets;

import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.ListenerRegistration;

public class HorarioRepositorio {

    private final CollectionReference collectionReference;
    private final String idMascotaFiltro;

    public HorarioRepositorio() {
        this("");
    }

    public HorarioRepositorio(String idMascota) {

        FirebaseFirestore db = FirebaseFirestore.getInstance();

        this.idMascotaFiltro = idMascota != null
                ? idMascota.trim() : "";

        this.collectionReference = db.collection("horarios");
    }

    public Task<Void> crear(HorarioComida horario) {

        String id = collectionReference.document().getId();

        horario.setId_horario(id);

        return collectionReference.document(id).set(horario);
    }

    public ListenerRegistration escucharHorarios(
            EventListener<QuerySnapshot> listener) {

        if (!idMascotaFiltro.isEmpty()) {

            return collectionReference
                    .whereEqualTo("id_mascota", idMascotaFiltro)
                    .addSnapshotListener(listener);

        } else {

            return collectionReference
                    .addSnapshotListener(listener);
        }
    }

    public Task<Void> actualizar(HorarioComida horario) {

        return collectionReference
                .document(horario.getId_horario())
                .set(horario);
    }

    public Task<Void> eliminar(String idHorario) {

        return collectionReference
                .document(idHorario)
                .delete();
    }
}
