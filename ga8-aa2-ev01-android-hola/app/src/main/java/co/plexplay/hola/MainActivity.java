package co.plexplay.hola;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

/**
 * Primera aplicación Android (GA8-220501096-AA2-EV01).
 * Muestra un mensaje de bienvenida y saluda al usuario por su nombre.
 */
public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle estadoGuardado) {
        super.onCreate(estadoGuardado);
        setContentView(R.layout.activity_main);

        EditText campoNombre = findViewById(R.id.campo_nombre);
        Button botonSaludar = findViewById(R.id.boton_saludar);
        TextView mensaje = findViewById(R.id.mensaje);

        // Al tocar el botón se arma el saludo con el nombre escrito
        botonSaludar.setOnClickListener(vista -> {
            String nombre = campoNombre.getText().toString().trim();
            mensaje.setText(nombre.isEmpty()
                    ? getString(R.string.falta_nombre)
                    : getString(R.string.saludo, nombre));
        });
    }
}
