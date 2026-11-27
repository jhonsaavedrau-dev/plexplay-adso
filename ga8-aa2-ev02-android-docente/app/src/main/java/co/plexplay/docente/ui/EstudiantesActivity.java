package co.plexplay.docente.ui;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import co.plexplay.docente.R;
import co.plexplay.docente.datos.ClienteApi;
import co.plexplay.docente.modelo.Modelos.Estudiante;
import co.plexplay.docente.modelo.Modelos.Grupo;
import java.util.ArrayList;
import java.util.List;

/** Lista de estudiantes con filtro por grupo (HU-02). */
public class EstudiantesActivity extends Activity {

    public static final String EXTRA_DOCENTE = "docente";
    private final List<Grupo> grupos = new ArrayList<>();
    private AdaptadorEstudiantes adaptador;
    private TextView estado;
    private Spinner filtro;

    @Override
    protected void onCreate(Bundle guardado) {
        super.onCreate(guardado);
        setContentView(R.layout.activity_estudiantes);
        setTitle(R.string.estudiantes);
        ((TextView) findViewById(R.id.texto_bienvenida)).setText("Hola, " + getIntent().getStringExtra(EXTRA_DOCENTE));
        estado = findViewById(R.id.texto_estado);
        filtro = findViewById(R.id.filtro_grupo);
        ListView lista = findViewById(R.id.lista_estudiantes);
        adaptador = new AdaptadorEstudiantes();
        lista.setAdapter(adaptador);

        // Al tocar un estudiante se abre su progreso
        lista.setOnItemClickListener((padre, vista, posicion, id) -> {
            Estudiante e = adaptador.getItem(posicion);
            Intent ir = new Intent(this, DetalleActivity.class);
            ir.putExtra(DetalleActivity.EXTRA_ID, e.id);
            startActivity(ir);
        });
        findViewById(R.id.boton_registrar).setOnClickListener(v -> startActivity(new Intent(this, RegistroActivity.class)));
        cargarGrupos();
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarEstudiantes(); // refresca al volver del registro
    }

    private void cargarGrupos() {
        ClienteApi.get().grupos(new ClienteApi.Callback<List<Grupo>>() {
            @Override
            public void exito(List<Grupo> datos) {
                grupos.clear();
                grupos.add(new Grupo(0, getString(R.string.todos_los_grupos)));
                grupos.addAll(datos);
                ArrayAdapter<Grupo> a = new ArrayAdapter<>(EstudiantesActivity.this, android.R.layout.simple_spinner_dropdown_item, grupos);
                filtro.setAdapter(a);
                filtro.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(AdapterView<?> p, View v, int pos, long id) {
                        cargarEstudiantes();
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> p) {
                    }
                });
            }

            @Override
            public void error(String mensaje) {
                estado.setText(mensaje);
            }
        });
    }

    private void cargarEstudiantes() {
        Grupo elegido = (Grupo) filtro.getSelectedItem();
        Long idGrupo = elegido == null || elegido.id == 0 ? null : elegido.id;
        estado.setText(R.string.cargando);
        ClienteApi.get().estudiantes(idGrupo, new ClienteApi.Callback<List<Estudiante>>() {
            @Override
            public void exito(List<Estudiante> datos) {
                adaptador.clear();
                adaptador.addAll(datos);
                estado.setText(datos.size() + " estudiante(s). Toca uno para ver su progreso.");
            }

            @Override
            public void error(String mensaje) {
                estado.setText(mensaje);
            }
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        menu.add(R.string.salir);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        ClienteApi.get().salir();
        startActivity(new Intent(this, LoginActivity.class));
        finish();
        return true;
    }

    /** Adaptador (patrón Adapter) que pinta cada estudiante con item_estudiante.xml. */
    private class AdaptadorEstudiantes extends ArrayAdapter<Estudiante> {
        AdaptadorEstudiantes() {
            super(EstudiantesActivity.this, 0);
        }

        @Override
        public View getView(int posicion, View vista, ViewGroup padre) {
            if (vista == null) {
                vista = LayoutInflater.from(getContext()).inflate(R.layout.item_estudiante, padre, false);
            }
            Estudiante e = getItem(posicion);
            ((TextView) vista.findViewById(R.id.item_nombre)).setText(e.nombreCompleto);
            ((TextView) vista.findViewById(R.id.item_detalle)).setText(e.grupo + " · " + e.correo);
            return vista;
        }
    }
}
