package co.plexplay.docente.ui;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import co.plexplay.docente.R;
import co.plexplay.docente.datos.ClienteApi;

/** Pantalla de inicio de sesión del docente. */
public class LoginActivity extends Activity {

    @Override
    protected void onCreate(Bundle estado) {
        super.onCreate(estado);
        setContentView(R.layout.activity_login);
        EditText usuario = findViewById(R.id.campo_usuario);
        EditText clave = findViewById(R.id.campo_clave);
        TextView error = findViewById(R.id.texto_error);
        Button ingresar = findViewById(R.id.boton_ingresar);
        ProgressBar cargando = findViewById(R.id.progreso);

        ingresar.setOnClickListener(v -> {
            String u = usuario.getText().toString().trim();
            String c = clave.getText().toString();
            if (u.isEmpty() || c.isEmpty()) {
                mostrar(error, "Escribe tu usuario y tu contraseña.");
                return;
            }
            error.setVisibility(View.GONE);
            ingresar.setEnabled(false);
            cargando.setVisibility(View.VISIBLE);
            ClienteApi.get().login(u, c, new ClienteApi.Callback<String>() {
                @Override
                public void exito(String nombre) {
                    Intent ir = new Intent(LoginActivity.this, EstudiantesActivity.class);
                    ir.putExtra(EstudiantesActivity.EXTRA_DOCENTE, nombre);
                    startActivity(ir);
                    finish();
                }

                @Override
                public void error(String mensaje) {
                    ingresar.setEnabled(true);
                    cargando.setVisibility(View.GONE);
                    clave.setText("");
                    mostrar(error, mensaje);
                }
            });
        });
    }

    private static void mostrar(TextView vista, String texto) {
        vista.setText(texto);
        vista.setVisibility(View.VISIBLE);
    }
}
