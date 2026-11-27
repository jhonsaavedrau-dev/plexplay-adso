package co.plexplay.docente.ui;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import co.plexplay.docente.R;
import co.plexplay.docente.datos.ClienteApi;
import co.plexplay.docente.modelo.Modelos.Grupo;
import co.plexplay.docente.util.Validaciones;
import java.time.LocalDate;
import java.util.List;

/** Formulario para registrar un estudiante (HU-01), con validación local y de la API. */
public class RegistroActivity extends Activity {

    private Spinner grupo;

    @Override
    protected void onCreate(Bundle guardado) {
        super.onCreate(guardado);
        setContentView(R.layout.activity_registro);
        setTitle("Nuevo estudiante");
        EditText nombre = findViewById(R.id.campo_nombre);
        EditText correo = findViewById(R.id.campo_correo);
        EditText fecha = findViewById(R.id.campo_fecha);
        grupo = findViewById(R.id.campo_grupo);
        Button guardar = findViewById(R.id.boton_guardar);

        ClienteApi.get().grupos(new ClienteApi.Callback<List<Grupo>>() {
            @Override
            public void exito(List<Grupo> datos) {
                grupo.setAdapter(new ArrayAdapter<>(RegistroActivity.this, android.R.layout.simple_spinner_dropdown_item, datos));
            }

            @Override
            public void error(String mensaje) {
                mostrar(R.id.error_general, mensaje);
            }
        });

        guardar.setOnClickListener(v -> {
            boolean ok = mostrar(R.id.error_nombre, Validaciones.nombre(nombre.getText().toString()))
                    & mostrar(R.id.error_correo, Validaciones.correo(correo.getText().toString()))
                    & mostrar(R.id.error_fecha, Validaciones.fechaNacimiento(fecha.getText().toString(), LocalDate.now()));
            Grupo g = (Grupo) grupo.getSelectedItem();
            if (!ok || g == null) return;
            guardar.setEnabled(false);
            mostrar(R.id.error_general, null);
            ClienteApi.get().registrarEstudiante(nombre.getText().toString().trim(), correo.getText().toString().trim(),
                    fecha.getText().toString().trim(), g.id, new ClienteApi.Callback<String>() {
                        @Override
                        public void exito(String mensaje) {
                            Toast.makeText(RegistroActivity.this, mensaje, Toast.LENGTH_LONG).show();
                            finish();
                        }

                        @Override
                        public void error(String mensaje) {
                            guardar.setEnabled(true);
                            mostrar(R.id.error_general, mensaje);
                        }
                    });
        });
    }

    /** Muestra u oculta un mensaje de error; devuelve true si no hay error. */
    private boolean mostrar(int idVista, String error) {
        TextView vista = findViewById(idVista);
        vista.setText(error == null ? "" : error);
        vista.setVisibility(error == null ? View.GONE : View.VISIBLE);
        return error == null;
    }
}
