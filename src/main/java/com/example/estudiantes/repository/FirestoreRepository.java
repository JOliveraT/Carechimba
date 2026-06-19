package com.example.estudiantes.repository;

import com.example.estudiantes.model.Estudiante;
import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.CollectionReference;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QuerySnapshot;
import com.google.cloud.firestore.WriteResult;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import org.springframework.stereotype.Repository;

@Repository
public class FirestoreRepository {

    private static final String COLECCION = "estudiantes";
    private final Firestore firestore;

    public FirestoreRepository(Firestore firestore) {
        this.firestore = firestore;
    }

    public void guardar(Estudiante estudiante) throws ExecutionException, InterruptedException {
        estudiante.normalizarCorreo();
        ApiFuture<WriteResult> future = coleccion().document(estudiante.getCorreo()).set(estudiante);
        future.get();
    }

    public List<Estudiante> listar() throws ExecutionException, InterruptedException {
        ApiFuture<QuerySnapshot> future = coleccion().get();
        return future.get().getDocuments().stream()
                .map(document -> document.toObject(Estudiante.class))
                .filter(estudiante -> estudiante != null)
                .sorted(Comparator.comparing(Estudiante::getApellido, String.CASE_INSENSITIVE_ORDER)
                        .thenComparing(Estudiante::getNombre, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    public Optional<Estudiante> buscarPorCorreo(String correo) throws ExecutionException, InterruptedException {
        String correoNormalizado = normalizarCorreo(correo);
        if (correoNormalizado.isBlank()) {
            return Optional.empty();
        }
        DocumentSnapshot document = coleccion().document(correoNormalizado).get().get();
        return document.exists() ? Optional.ofNullable(document.toObject(Estudiante.class)) : Optional.empty();
    }

    public void actualizar(String correoOriginal, Estudiante estudiante) throws ExecutionException, InterruptedException {
        estudiante.normalizarCorreo();
        String idOriginal = normalizarCorreo(correoOriginal);
        if (!idOriginal.equals(estudiante.getCorreo())) {
            eliminar(idOriginal);
        }
        coleccion().document(estudiante.getCorreo()).set(estudiante).get();
    }

    public void eliminar(String correo) throws ExecutionException, InterruptedException {
        String correoNormalizado = normalizarCorreo(correo);
        if (!correoNormalizado.isBlank()) {
            coleccion().document(correoNormalizado).delete().get();
        }
    }

    private CollectionReference coleccion() {
        return firestore.collection(COLECCION);
    }

    private String normalizarCorreo(String correo) {
        return correo == null ? "" : correo.trim().toLowerCase();
    }
}
