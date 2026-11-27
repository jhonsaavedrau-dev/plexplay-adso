package co.plexplay.docente.ui;

import android.app.Activity;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.ArrayAdapter;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import co.plexplay.docente.R;
import co.plexplay.docente.datos.ClienteApi;
import co.plexplay.docente.modelo.Modelos.Intento;
import co.plexplay.docente.modelo.Modelos.Progreso;
import java.util.ArrayList;
import java.util.List;

/** Progreso e historial de intentos de un estudiante (HU-08). */
public class DetalleActivity extends Activity {

    public static final String EXTRA_ID = "idEstudiante";

    @Override
    protected void onCreate(Bundle guardado) {
        super.onCreate(guardado);
        setContentView(R.layout.activity_detalle);
        setTitle("Progreso");
        long id = getIntent().getLongExtra(EXTRA_ID, 0);

        ClienteApi.get().progreso(id, new ClienteApi.Callback<Progreso>() {
            @Override
            public void exito(Progreso p) {
                ((TextView) findViewById(R.id.detalle_nombre)).setText(p.nombre);
                ((TextView) findViewById(R.id.detalle_grupo)).setText(p.grupo);
                GridLayout datos = findViewById(R.id.detalle_datos);
                tarjeta(datos, "Intentos", String.valueOf(p.intentos));
                tarjeta(datos, "Aprobadas", String.valueOf(p.leccionesAprobadas));
                tarjeta(datos, "XP ganado", String.valueOf(p.xpGanado));
                tarjeta(datos, "Promedio", p.intentos == 0 ? "-" : String.valueOf(p.promedio));
                ((ProgressBar) findViewById(R.id.detalle_barra)).setProgress(Math.min(5, p.leccionesAprobadas));
            }

            @Override
            public void error(String mensaje) {
                ((TextView) findViewById(R.id.detalle_nombre)).setText(mensaje);
            }
        });

        ClienteApi.get().intentos(id, new ClienteApi.Callback<List<Intento>>() {
            @Override
            public void exito(List<Intento> lista) {
                List<String> filas = new ArrayList<>();
                for (Intento i : lista) {
                    filas.add(i.fecha + "  ·  " + i.puntaje + " pts  ·  " + (i.aprobado ? "Aprobada" : "No aprobada") + "\n" + i.leccion);
                }
                if (filas.isEmpty()) filas.add("Todavía no tiene intentos.");
                ((ListView) findViewById(R.id.detalle_intentos)).setAdapter(
                        new ArrayAdapter<>(DetalleActivity.this, android.R.layout.simple_list_item_1, filas));
            }

            @Override
            public void error(String mensaje) {
            }
        });
    }

    /** Agrega una tarjeta con un dato al GridLayout de dos columnas. */
    private void tarjeta(GridLayout grid, String titulo, String valor) {
        LinearLayout caja = new LinearLayout(this);
        caja.setOrientation(LinearLayout.VERTICAL);
        caja.setBackgroundColor(0xFFFFFFFF);
        caja.setPadding(28, 20, 28, 20);
        TextView t = new TextView(this);
        t.setText(titulo);
        t.setTextColor(getColor(R.color.suave));
        TextView v = new TextView(this);
        v.setText(valor);
        v.setTextSize(24);
        v.setTextColor(getColor(R.color.azul_oscuro));
        caja.addView(t);
        caja.addView(v);
        GridLayout.LayoutParams lp = new GridLayout.LayoutParams(GridLayout.spec(GridLayout.UNDEFINED, 1f), GridLayout.spec(GridLayout.UNDEFINED, 1f));
        lp.width = 0;
        lp.setMargins(8, 8, 8, 8);
        lp.setGravity(Gravity.FILL_HORIZONTAL);
        grid.addView(caja, lp);
    }
}
