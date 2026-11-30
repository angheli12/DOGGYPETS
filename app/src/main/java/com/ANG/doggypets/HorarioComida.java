package com.ANG.doggypets;

import java.util.List;

public class HorarioComida {
    private String id_horario;
    private String id_mascota;
    private String nombre_mascota;
    private float peso_mascota;
    private float racion_mascota;
    private String hora;
    private int cantidad_gramos;
    private List<String> dias;

    public HorarioComida() {
    }

    public String getId_horario() {
        return id_horario;
    }

    public void setId_horario(String id_horario) {
        this.id_horario = id_horario;
    }

    public String getId_mascota() {
        return id_mascota;
    }

    public void setId_mascota(String id_mascota) {
        this.id_mascota = id_mascota;
    }

    public String getNombre_mascota() {
        return nombre_mascota;
    }

    public void setNombre_mascota(String nombre_mascota) {
        this.nombre_mascota = nombre_mascota;
    }

    public float getPeso_mascota() {
        return peso_mascota;
    }

    public void setPeso_mascota(float peso_mascota) {
        this.peso_mascota = peso_mascota;
    }

    public float getRacion_mascota() {
        return racion_mascota;
    }

    public void setRacion_mascota(float racion_mascota) {
        this.racion_mascota = racion_mascota;
    }

    public String getHora() {
        return hora;
    }

    public void setHora(String hora) {
        this.hora = hora;
    }

    public int getCantidad_gramos() {
        return cantidad_gramos;
    }

    public void setCantidad_gramos(int cantidad_gramos) {
        this.cantidad_gramos = cantidad_gramos;
    }

    public List<String> getDias() {
        return dias;
    }

    public void setDias(List<String> dias) {
        this.dias = dias;
    }
}