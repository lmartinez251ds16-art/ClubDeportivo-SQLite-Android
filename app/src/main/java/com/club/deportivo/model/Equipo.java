package com.club.deportivo.model;

/**
 * Fila de la tabla equipo.
 */
public class Equipo {
    public long idEquipo;
    public String dniDelegado;
    public String nombre;
    public String logotipoUrl;
    public String estado = "ACTIVO";

    /** Nombre completo del delegado obtenido mediante JOIN con persona. */
    public String delegadoNombre;
}
