package com.club.deportivo.model;

/**
 * Fila de la tabla campeonato.
 */
public class Campeonato {
    public long idCampeonato;
    public String denominacion;
    public String temporada;
    public int anio;
    public String fechaInicio;
    public String fechaFin;
    public int puntosVictoria = 3;
    public int puntosEmpate = 1;
    public String estado = "PROGRAMADO";
}
