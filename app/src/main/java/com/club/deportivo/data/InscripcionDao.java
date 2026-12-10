package com.club.deportivo.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;

import com.club.deportivo.data.DbContract.CampeonatoT;
import com.club.deportivo.data.DbContract.EquipoT;
import com.club.deportivo.data.DbContract.InscripcionEquipoT;
import com.club.deportivo.data.DbContract.PersonaT;
import com.club.deportivo.model.Campeonato;
import com.club.deportivo.model.Equipo;
import com.club.deportivo.model.InscripcionEquipo;
import com.club.deportivo.model.Persona;
import com.club.deportivo.model.Posicion;

import java.util.ArrayList;
import java.util.List;

/**
 * Acceso a datos para Equipos, Campeonatos e Inscripciones.
 */
public class InscripcionDao {

    private final DbHelper helper;

    public InscripcionDao(Context context) {
        this.helper = DbHelper.get(context);
    }

    // ------------------------------------------------------------------ EQUIPOS

    public List<Equipo> listarEquipos() {
        String sql = "SELECT e.*, (p.nombre || ' ' || p.apellidos) AS delegado_nombre " +
                     "FROM equipo e LEFT JOIN persona p ON p.dni = e.dni_delegado " +
                     "ORDER BY e.nombre COLLATE NOCASE";
        List<Equipo> lista = new ArrayList<>();
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql, null)) {
            int iId = c.getColumnIndexOrThrow(EquipoT.ID);
            int iDni = c.getColumnIndexOrThrow(EquipoT.DNI_DELEGADO);
            int iNombre = c.getColumnIndexOrThrow(EquipoT.NOMBRE);
            int iLogo = c.getColumnIndexOrThrow(EquipoT.LOGOTIPO_URL);
            int iEstado = c.getColumnIndexOrThrow(EquipoT.ESTADO);
            int iDelegado = c.getColumnIndexOrThrow("delegado_nombre");

            while (c.moveToNext()) {
                Equipo e = new Equipo();
                e.idEquipo = c.getLong(iId);
                e.dniDelegado = c.getString(iDni);
                e.nombre = c.getString(iNombre);
                e.logotipoUrl = c.getString(iLogo);
                e.estado = c.getString(iEstado);
                e.delegadoNombre = c.getString(iDelegado);
                lista.add(e);
            }
        }
        return lista;
    }

    public long insertarEquipo(Equipo e) {
        ContentValues v = new ContentValues();
        v.put(EquipoT.DNI_DELEGADO, e.dniDelegado);
        v.put(EquipoT.NOMBRE, e.nombre);
        v.put(EquipoT.LOGOTIPO_URL, e.logotipoUrl);
        v.put(EquipoT.ESTADO, e.estado);
        return helper.getWritableDatabase().insertOrThrow(EquipoT.TABLA, null, v);
    }

    public void actualizarEquipo(Equipo e) {
        ContentValues v = new ContentValues();
        v.put(EquipoT.DNI_DELEGADO, e.dniDelegado);
        v.put(EquipoT.NOMBRE, e.nombre);
        v.put(EquipoT.LOGOTIPO_URL, e.logotipoUrl);
        v.put(EquipoT.ESTADO, e.estado);
        helper.getWritableDatabase().update(EquipoT.TABLA, v,
                EquipoT.ID + " = ?", new String[]{String.valueOf(e.idEquipo)});
    }

    // ------------------------------------------------------------------ DELEGADOS DISPONIBLES

    public List<Persona> listarDelegadosDisponibles() {
        String sql = "SELECT * FROM persona " +
                     "WHERE activo = 1 AND es_delegado = 1 " +
                     "AND dni NOT IN (SELECT dni_delegado FROM equipo) " +
                     "ORDER BY apellidos COLLATE NOCASE, nombre COLLATE NOCASE";
        List<Persona> lista = new ArrayList<>();
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql, null)) {
            int iId = c.getColumnIndexOrThrow(PersonaT.ID);
            int iDni = c.getColumnIndexOrThrow(PersonaT.DNI);
            int iNombre = c.getColumnIndexOrThrow(PersonaT.NOMBRE);
            int iApellidos = c.getColumnIndexOrThrow(PersonaT.APELLIDOS);
            int iFecha = c.getColumnIndexOrThrow(PersonaT.FECHA_NACIMIENTO);
            int iActivo = c.getColumnIndexOrThrow(PersonaT.ACTIVO);
            int iJug = c.getColumnIndexOrThrow(PersonaT.ES_JUGADOR);
            int iDel = c.getColumnIndexOrThrow(PersonaT.ES_DELEGADO);
            int iPos = c.getColumnIndexOrThrow(PersonaT.POSICION);
            int iFoto = c.getColumnIndexOrThrow(PersonaT.FOTO);
            int iTel = c.getColumnIndexOrThrow(PersonaT.TELEFONO);
            int iCorreo = c.getColumnIndexOrThrow(PersonaT.CORREO);
            int iCons = c.getColumnIndexOrThrow(PersonaT.CONSENTIMIENTO);
            int iReg = c.getColumnIndexOrThrow(PersonaT.FECHA_REGISTRO);

            while (c.moveToNext()) {
                Persona p = new Persona();
                p.id = c.getLong(iId);
                p.dni = c.getString(iDni);
                p.nombre = c.getString(iNombre);
                p.apellidos = c.getString(iApellidos);
                p.fechaNacimiento = c.getString(iFecha);
                p.activo = c.getInt(iActivo) == 1;
                p.esJugador = c.getInt(iJug) == 1;
                p.esDelegado = c.getInt(iDel) == 1;
                p.posicion = Posicion.desdeBd(c.getString(iPos));
                p.foto = c.getString(iFoto);
                p.telefono = c.getString(iTel);
                p.correo = c.getString(iCorreo);
                p.consentimientoAdulto = c.getInt(iCons) == 1;
                p.fechaRegistro = c.getString(iReg);
                lista.add(p);
            }
        }
        return lista;
    }

    // ------------------------------------------------------------------ CAMPEONATOS

    public List<Campeonato> listarCampeonatos() {
        String sql = "SELECT * FROM campeonato ORDER BY anio DESC, fecha_inicio DESC";
        List<Campeonato> lista = new ArrayList<>();
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql, null)) {
            int iId = c.getColumnIndexOrThrow(CampeonatoT.ID);
            int iDenom = c.getColumnIndexOrThrow(CampeonatoT.DENOMINACION);
            int iTemp = c.getColumnIndexOrThrow(CampeonatoT.TEMPORADA);
            int iAnio = c.getColumnIndexOrThrow(CampeonatoT.ANIO);
            int iInicio = c.getColumnIndexOrThrow(CampeonatoT.FECHA_INICIO);
            int iFin = c.getColumnIndexOrThrow(CampeonatoT.FECHA_FIN);
            int iVic = c.getColumnIndexOrThrow(CampeonatoT.PUNTOS_VICTORIA);
            int iEmp = c.getColumnIndexOrThrow(CampeonatoT.PUNTOS_EMPATE);
            int iEst = c.getColumnIndexOrThrow(CampeonatoT.ESTADO);

            while (c.moveToNext()) {
                Campeonato camp = new Campeonato();
                camp.idCampeonato = c.getLong(iId);
                camp.denominacion = c.getString(iDenom);
                camp.temporada = c.getString(iTemp);
                camp.anio = c.getInt(iAnio);
                camp.fechaInicio = c.getString(iInicio);
                camp.fechaFin = c.getString(iFin);
                camp.puntosVictoria = c.getInt(iVic);
                camp.puntosEmpate = c.getInt(iEmp);
                camp.estado = c.getString(iEst);
                lista.add(camp);
            }
        }
        return lista;
    }

    public long insertarCampeonato(Campeonato c) {
        ContentValues v = new ContentValues();
        v.put(CampeonatoT.DENOMINACION, c.denominacion);
        v.put(CampeonatoT.TEMPORADA, c.temporada);
        v.put(CampeonatoT.ANIO, c.anio);
        v.put(CampeonatoT.FECHA_INICIO, c.fechaInicio);
        v.put(CampeonatoT.FECHA_FIN, c.fechaFin);
        v.put(CampeonatoT.PUNTOS_VICTORIA, c.puntosVictoria);
        v.put(CampeonatoT.PUNTOS_EMPATE, c.puntosEmpate);
        v.put(CampeonatoT.ESTADO, c.estado);
        return helper.getWritableDatabase().insertOrThrow(CampeonatoT.TABLA, null, v);
    }

    // ------------------------------------------------------------------ INSCRIPCIONES

    public List<InscripcionEquipo> listarInscripciones() {
        String sql = "SELECT i.*, c.denominacion AS campeonato_denominacion, eq.nombre AS equipo_nombre, u.email AS usuario_email " +
                     "FROM inscripcion_equipo i " +
                     "JOIN campeonato c ON c.id_campeonato = i.id_campeonato " +
                     "JOIN equipo eq ON eq.id_equipo = i.id_equipo " +
                     "JOIN usuario u ON u.id = i.registrado_por " +
                     "ORDER BY c.anio DESC, c.fecha_inicio DESC, eq.nombre COLLATE NOCASE";
        List<InscripcionEquipo> lista = new ArrayList<>();
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql, null)) {
            int iCamp = c.getColumnIndexOrThrow(InscripcionEquipoT.ID_CAMPEONATO);
            int iEq = c.getColumnIndexOrThrow(InscripcionEquipoT.ID_EQUIPO);
            int iFecha = c.getColumnIndexOrThrow(InscripcionEquipoT.FECHA_INSCRIPCION);
            int iReg = c.getColumnIndexOrThrow(InscripcionEquipoT.REGISTRADO_POR);
            int iCampDenom = c.getColumnIndexOrThrow("campeonato_denominacion");
            int iEqNombre = c.getColumnIndexOrThrow("equipo_nombre");
            int iUsuEmail = c.getColumnIndexOrThrow("usuario_email");

            while (c.moveToNext()) {
                InscripcionEquipo ie = new InscripcionEquipo();
                ie.idCampeonato = c.getLong(iCamp);
                ie.idEquipo = c.getLong(iEq);
                ie.fechaInscripcion = c.getString(iFecha);
                ie.registradoPor = c.getLong(iReg);
                ie.campeonatoDenominacion = c.getString(iCampDenom);
                ie.equipoNombre = c.getString(iEqNombre);
                ie.usuarioEmail = c.getString(iUsuEmail);
                lista.add(ie);
            }
        }
        return lista;
    }

    public long insertarInscripcion(InscripcionEquipo i) {
        ContentValues v = new ContentValues();
        v.put(InscripcionEquipoT.ID_CAMPEONATO, i.idCampeonato);
        v.put(InscripcionEquipoT.ID_EQUIPO, i.idEquipo);
        v.put(InscripcionEquipoT.REGISTRADO_POR, i.registradoPor);
        return helper.getWritableDatabase().insertOrThrow(InscripcionEquipoT.TABLA, null, v);
    }
}
