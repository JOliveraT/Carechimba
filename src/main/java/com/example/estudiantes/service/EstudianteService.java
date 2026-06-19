package com.example.estudiantes.service;

import com.example.estudiantes.model.Estudiante;
import com.example.estudiantes.repository.FirestoreRepository;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class EstudianteService {

    private final FirestoreRepository repository;

    public EstudianteService(FirestoreRepository repository) {
        this.repository = repository;
    }

    public List<Estudiante> listar() throws ExecutionException, InterruptedException {
        return repository.listar();
    }

    public void guardar(Estudiante estudiante) throws ExecutionException, InterruptedException {
        repository.guardar(estudiante);
    }

    public Optional<Estudiante> buscarPorCorreo(String correo) throws ExecutionException, InterruptedException {
        return repository.buscarPorCorreo(correo);
    }

    public void actualizar(String correoOriginal, Estudiante estudiante) throws ExecutionException, InterruptedException {
        repository.actualizar(correoOriginal, estudiante);
    }

    public void eliminar(String correo) throws ExecutionException, InterruptedException {
        repository.eliminar(correo);
    }

    public int importarCsv(MultipartFile archivo) throws IOException, ExecutionException, InterruptedException {
        if (archivo == null || archivo.isEmpty()) {
            throw new IllegalArgumentException("Debe seleccionar un archivo CSV.");
        }

        CSVFormat formato = CSVFormat.DEFAULT.builder()
                .setHeader()
                .setSkipHeaderRecord(true)
                .setIgnoreHeaderCase(true)
                .setTrim(true)
                .build();

        int importados = 0;
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(archivo.getInputStream(), StandardCharsets.UTF_8));
             CSVParser parser = formato.parse(reader)) {
            for (CSVRecord record : parser) {
                Estudiante estudiante = desdeCsv(record);
                validarCsv(estudiante, record.getRecordNumber());
                repository.guardar(estudiante);
                importados++;
            }
        }
        return importados;
    }

    private Estudiante desdeCsv(CSVRecord record) {
        Estudiante estudiante = new Estudiante();
        estudiante.setNombre(record.get("nombre"));
        estudiante.setApellido(record.get("apellido"));
        estudiante.setEdad(Integer.valueOf(record.get("edad")));
        estudiante.setCorreo(record.get("correo"));
        estudiante.setTelefono(record.get("telefono"));
        estudiante.setUniversidad(record.get("universidad"));
        estudiante.setSemestre(record.get("semestre"));
        estudiante.setCiudad(record.get("ciudad"));
        estudiante.setJornada(record.get("jornada"));
        estudiante.setSexo(record.get("sexo"));
        estudiante.normalizarCorreo();
        return estudiante;
    }

    private void validarCsv(Estudiante estudiante, long fila) {
        if (esVacio(estudiante.getNombre()) || esVacio(estudiante.getApellido()) || estudiante.getEdad() == null
                || esVacio(estudiante.getCorreo()) || esVacio(estudiante.getTelefono()) || esVacio(estudiante.getUniversidad())
                || esVacio(estudiante.getSemestre()) || esVacio(estudiante.getCiudad()) || esVacio(estudiante.getJornada())
                || esVacio(estudiante.getSexo())) {
            throw new IllegalArgumentException("La fila " + fila + " tiene campos obligatorios vacíos.");
        }
    }

    private boolean esVacio(String valor) {
        return valor == null || valor.isBlank();
    }
}
