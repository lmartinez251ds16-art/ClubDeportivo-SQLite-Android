package com.club.deportivo.model;

/**
 * Fila de la tabla inscripcion_equipo.
 */
public class InscripcionEquipo {
    public long idCampeonato;
    public long idEquipo;
    public String fechaInscripcion;
    public long registradoPor;

    /** Datos obtenidos mediante JOIN. */
    public String campeonatoDenominacion;
    public String equipoNombre;
    public String usuarioEmail;
}
