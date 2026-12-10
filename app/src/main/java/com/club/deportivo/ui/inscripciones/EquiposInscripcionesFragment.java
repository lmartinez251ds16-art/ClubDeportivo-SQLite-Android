package com.club.deportivo.ui.inscripciones;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.RecyclerView;

import com.club.deportivo.R;
import com.club.deportivo.data.InscripcionDao;
import com.club.deportivo.databinding.FragmentEquiposInscripcionesBinding;
import com.club.deportivo.databinding.ItemCampeonatoBinding;
import com.club.deportivo.databinding.ItemEquipoBinding;
import com.club.deportivo.databinding.ItemInscripcionBinding;
import com.club.deportivo.model.Campeonato;
import com.club.deportivo.model.Equipo;
import com.club.deportivo.model.InscripcionEquipo;
import com.club.deportivo.model.Persona;
import com.club.deportivo.util.AppExecutors;
import com.club.deportivo.util.SessionManager;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.List;

/**
 * Módulo de Inscripción de Equipos, Campeonatos e Inscripciones.
 */
public class EquiposInscripcionesFragment extends Fragment {

    private FragmentEquiposInscripcionesBinding b;
    private InscripcionDao dao;
    private int currentTab = 0; // 0: Equipos, 1: Campeonatos, 2: Inscripciones

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        b = FragmentEquiposInscripcionesBinding.inflate(inflater, container, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        dao = new InscripcionDao(requireContext());

        b.toolbar.setNavigationOnClickListener(v -> NavHostFragment.findNavController(this).navigateUp());

        b.swipe.setOnRefreshListener(this::cargarDatos);

        b.tabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                currentTab = tab.getPosition();
                cargarDatos();
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });

        b.fab.setOnClickListener(v -> mostrarDialogoRegistro());

        cargarDatos();
    }

    private void cargarDatos() {
        b.swipe.setRefreshing(true);
        if (currentTab == 0) {
            AppExecutors.ejecutar(this, dao::listarEquipos, equipos -> {
                b.swipe.setRefreshing(false);
                b.recyclerView.setAdapter(new EquipoAdapter(equipos));
            }, e -> {
                b.swipe.setRefreshing(false);
                Toast.makeText(requireContext(), R.string.error_titulo, Toast.LENGTH_SHORT).show();
            });
        } else if (currentTab == 1) {
            AppExecutors.ejecutar(this, dao::listarCampeonatos, campeonatos -> {
                b.swipe.setRefreshing(false);
                b.recyclerView.setAdapter(new CampeonatoAdapter(campeonatos));
            }, e -> {
                b.swipe.setRefreshing(false);
                Toast.makeText(requireContext(), R.string.error_titulo, Toast.LENGTH_SHORT).show();
            });
        } else {
            AppExecutors.ejecutar(this, dao::listarInscripciones, inscripciones -> {
                b.swipe.setRefreshing(false);
                b.recyclerView.setAdapter(new InscripcionAdapter(inscripciones));
            }, e -> {
                b.swipe.setRefreshing(false);
                Toast.makeText(requireContext(), R.string.error_titulo, Toast.LENGTH_SHORT).show();
            });
        }
    }

    private void mostrarDialogoRegistro() {
        if (currentTab == 0) {
            // Registrar Equipo
            AppExecutors.ejecutar(this, dao::listarDelegadosDisponibles, delegados -> {
                if (delegados.isEmpty()) {
                    Toast.makeText(requireContext(), "No hay delegados disponibles sin equipo", Toast.LENGTH_LONG).show();
                    return;
                }
                View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_registrar_equipo, null);
                EditText etNombre = dialogView.findViewById(R.id.etNombreEquipo);
                Spinner spinnerDelegados = dialogView.findViewById(R.id.spinnerDelegados);

                List<String> nombresDelegados = new ArrayList<>();
                for (Persona d : delegados) {
                    nombresDelegados.add(d.nombreCompleto() + " (DNI: " + d.dni + ")");
                }
                ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, nombresDelegados);
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spinnerDelegados.setAdapter(adapter);

                new MaterialAlertDialogBuilder(requireContext())
                        .setTitle("Registrar Nuevo Equipo")
                        .setView(dialogView)
                        .setPositiveButton("Guardar", (d, w) -> {
                            String nombre = etNombre.getText().toString().trim();
                            if (nombre.isEmpty()) {
                                Toast.makeText(requireContext(), "Ingrese el nombre del equipo", Toast.LENGTH_SHORT).show();
                                return;
                            }
                            int pos = spinnerDelegados.getSelectedItemPosition();
                            if (pos < 0 || pos >= delegados.size()) return;
                            Persona delegadoSeleccionado = delegados.get(pos);

                            Equipo eq = new Equipo();
                            eq.nombre = nombre;
                            eq.dniDelegado = delegadoSeleccionado.dni;
                            eq.estado = "ACTIVO";

                            AppExecutors.ejecutar(this, () -> dao.insertarEquipo(eq), id -> {
                                Toast.makeText(requireContext(), R.string.guardado_ok, Toast.LENGTH_SHORT).show();
                                cargarDatos();
                            }, err -> Toast.makeText(requireContext(), R.string.error_generico, Toast.LENGTH_SHORT).show());
                        })
                        .setNegativeButton("Cancelar", null)
                        .show();
            }, e -> Toast.makeText(requireContext(), R.string.error_generico, Toast.LENGTH_SHORT).show());

        } else if (currentTab == 1) {
            // Registrar Campeonato
            View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_registrar_campeonato, null);
            EditText etDenominacion = dialogView.findViewById(R.id.etDenominacion);
            EditText etTemporada = dialogView.findViewById(R.id.etTemporada);
            EditText etAnio = dialogView.findViewById(R.id.etAnio);
            EditText etFechaInicio = dialogView.findViewById(R.id.etFechaInicio);
            EditText etFechaFin = dialogView.findViewById(R.id.etFechaFin);

            new MaterialAlertDialogBuilder(requireContext())
                    .setTitle("Registrar Campeonato")
                    .setView(dialogView)
                    .setPositiveButton("Guardar", (d, w) -> {
                        String denom = etDenominacion.getText().toString().trim();
                        String temp = etTemporada.getText().toString().trim();
                        String anioStr = etAnio.getText().toString().trim();
                        String fInicio = etFechaInicio.getText().toString().trim();
                        String fFin = etFechaFin.getText().toString().trim();

                        if (denom.isEmpty() || temp.isEmpty() || anioStr.isEmpty() || fInicio.isEmpty() || fFin.isEmpty()) {
                            Toast.makeText(requireContext(), "Complete todos los campos", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        Campeonato camp = new Campeonato();
                        camp.denominacion = denom;
                        camp.temporada = temp;
                        try {
                            camp.anio = Integer.parseInt(anioStr);
                        } catch (NumberFormatException ex) {
                            camp.anio = 2026;
                        }
                        camp.fechaInicio = fInicio;
                        camp.fechaFin = fFin;
                        camp.estado = "PROGRAMADO";

                        AppExecutors.ejecutar(this, () -> dao.insertarCampeonato(camp), id -> {
                            Toast.makeText(requireContext(), R.string.guardado_ok, Toast.LENGTH_SHORT).show();
                            cargarDatos();
                        }, err -> Toast.makeText(requireContext(), R.string.error_generico, Toast.LENGTH_SHORT).show());
                    })
                    .setNegativeButton("Cancelar", null)
                    .show();

        } else {
            // Registrar Inscripción
            AppExecutors.ejecutar(this, () -> {
                class PairData {
                    List<Equipo> equipos;
                    List<Campeonato> campeonatos;
                }
                PairData pd = new PairData();
                pd.equipos = dao.listarEquipos();
                pd.campeonatos = dao.listarCampeonatos();
                return pd;
            }, pd -> {
                if (pd.equipos.isEmpty() || pd.campeonatos.isEmpty()) {
                    Toast.makeText(requireContext(), "Se requiere al menos un equipo y un campeonato registrados", Toast.LENGTH_LONG).show();
                    return;
                }

                View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_registrar_inscripcion, null);
                Spinner spinnerEquipos = dialogView.findViewById(R.id.spinnerEquipos);
                Spinner spinnerCampeonatos = dialogView.findViewById(R.id.spinnerCampeonatos);

                List<String> nombresEquipos = new ArrayList<>();
                for (Equipo eq : pd.equipos) nombresEquipos.add(eq.nombre);
                ArrayAdapter<String> adapterEq = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, nombresEquipos);
                adapterEq.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spinnerEquipos.setAdapter(adapterEq);

                List<String> nombresCamps = new ArrayList<>();
                for (Campeonato cp : pd.campeonatos) nombresCamps.add(cp.denominacion + " (" + cp.temporada + ")");
                ArrayAdapter<String> adapterCp = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, nombresCamps);
                adapterCp.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spinnerCampeonatos.setAdapter(adapterCp);

                long usuarioId = new SessionManager(requireContext()).getUsuarioId();

                new MaterialAlertDialogBuilder(requireContext())
                        .setTitle("Inscribir Equipo en Campeonato")
                        .setView(dialogView)
                        .setPositiveButton("Inscribir", (d, w) -> {
                            int posEq = spinnerEquipos.getSelectedItemPosition();
                            int posCp = spinnerCampeonatos.getSelectedItemPosition();
                            if (posEq < 0 || posCp < 0) return;

                            Equipo equipoSel = pd.equipos.get(posEq);
                            Campeonato campSel = pd.campeonatos.get(posCp);

                            InscripcionEquipo ins = new InscripcionEquipo();
                            ins.idEquipo = equipoSel.idEquipo;
                            ins.idCampeonato = campSel.idCampeonato;
                            ins.registradoPor = usuarioId;

                            AppExecutors.ejecutar(this, () -> dao.insertarInscripcion(ins), id -> {
                                Toast.makeText(requireContext(), R.string.guardado_ok, Toast.LENGTH_SHORT).show();
                                cargarDatos();
                            }, err -> Toast.makeText(requireContext(), "Error: Es posible que el equipo ya esté inscrito en este campeonato", Toast.LENGTH_LONG).show());
                        })
                        .setNegativeButton("Cancelar", null)
                        .show();
            }, e -> Toast.makeText(requireContext(), R.string.error_generico, Toast.LENGTH_SHORT).show());
        }
    }

    // --- Adapters ---

    private static class EquipoAdapter extends RecyclerView.Adapter<EquipoAdapter.ViewHolder> {
        private final List<Equipo> lista;
        EquipoAdapter(List<Equipo> lista) { this.lista = lista; }

        @NonNull @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            ItemEquipoBinding binding = ItemEquipoBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
            return new ViewHolder(binding);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Equipo e = lista.get(position);
            holder.b.tvNombreEquipo.setText(e.nombre);
            holder.b.tvDelegado.setText("Delegado: " + (e.delegadoNombre != null ? e.delegadoNombre : "Sin asignar"));
            holder.b.tvEstadoEquipo.setText("Estado: " + e.estado);
        }

        @Override public int getItemCount() { return lista.size(); }

        static class ViewHolder extends RecyclerView.ViewHolder {
            ItemEquipoBinding b;
            ViewHolder(ItemEquipoBinding binding) {
                super(binding.getRoot());
                b = binding;
            }
        }
    }

    private static class CampeonatoAdapter extends RecyclerView.Adapter<CampeonatoAdapter.ViewHolder> {
        private final List<Campeonato> lista;
        CampeonatoAdapter(List<Campeonato> lista) { this.lista = lista; }

        @NonNull @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            ItemCampeonatoBinding binding = ItemCampeonatoBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
            return new ViewHolder(binding);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Campeonato c = lista.get(position);
            holder.b.tvDenominacion.setText(c.denominacion);
            holder.b.tvTemporada.setText("Temporada: " + c.temporada + " (" + c.anio + ") - Estado: " + c.estado);
            holder.b.tvFechas.setText("Fechas: " + c.fechaInicio + " al " + c.fechaFin);
        }

        @Override public int getItemCount() { return lista.size(); }

        static class ViewHolder extends RecyclerView.ViewHolder {
            ItemCampeonatoBinding b;
            ViewHolder(ItemCampeonatoBinding binding) {
                super(binding.getRoot());
                b = binding;
            }
        }
    }

    private static class InscripcionAdapter extends RecyclerView.Adapter<InscripcionAdapter.ViewHolder> {
        private final List<InscripcionEquipo> lista;
        InscripcionAdapter(List<InscripcionEquipo> lista) { this.lista = lista; }

        @NonNull @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            ItemInscripcionBinding binding = ItemInscripcionBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
            return new ViewHolder(binding);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            InscripcionEquipo ie = lista.get(position);
            holder.b.tvCampeonatoInscrito.setText(ie.campeonatoDenominacion);
            holder.b.tvEquipoInscrito.setText("Equipo: " + ie.equipoNombre);
            holder.b.tvDetallesInscripcion.setText("Inscrito el: " + ie.fechaInscripcion + " | Registrado por: " + ie.usuarioEmail);
        }

        @Override public int getItemCount() { return lista.size(); }

        static class ViewHolder extends RecyclerView.ViewHolder {
            ItemInscripcionBinding b;
            ViewHolder(ItemInscripcionBinding binding) {
                super(binding.getRoot());
                b = binding;
            }
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        b = null;
    }
}
