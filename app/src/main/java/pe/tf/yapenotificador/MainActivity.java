package pe.tf.yapenotificador;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {

    private EditText campoCodigo;
    private TextView estado;
    private TextView registro;

    private final SharedPreferences.OnSharedPreferenceChangeListener escucha =
            (prefs, clave) -> runOnUiThread(this::actualizar);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ScrollView scroll = new ScrollView(this);
        LinearLayout columna = new LinearLayout(this);
        columna.setOrientation(LinearLayout.VERTICAL);
        columna.setPadding(dp(20), dp(28), dp(20), dp(28));
        scroll.addView(columna);

        columna.addView(texto("Yape Notificador", 26, true));
        columna.addView(texto("Lee las notificaciones de Yape y las envía a tu página web.", 14, false));

        estado = texto("", 17, true);
        estado.setPadding(0, dp(18), 0, dp(10));
        columna.addView(estado);

        columna.addView(texto("Código de enlace (el mismo que escribes en la página web):", 14, false));
        campoCodigo = new EditText(this);
        campoCodigo.setSingleLine(true);
        campoCodigo.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        campoCodigo.setText(Config.getCodigo(this));
        columna.addView(campoCodigo);

        columna.addView(boton("Guardar código", v -> guardar()));
        columna.addView(texto("Configuración (una sola vez):", 14, true));
        columna.addView(boton("1. Permitir ajustes restringidos (Android 13 o más)", v -> abrirAjustesApp()));
        columna.addView(boton("2. Dar acceso a las notificaciones", v -> abrirAccesoNotificaciones()));
        columna.addView(boton("3. Quitar restricción de batería", v -> abrirBateria()));
        columna.addView(boton("4. Enviar mensaje de prueba", v -> enviarPrueba()));

        TextView tituloRegistro = texto("Actividad reciente:", 14, true);
        tituloRegistro.setPadding(0, dp(18), 0, dp(6));
        columna.addView(tituloRegistro);

        registro = texto("", 13, false);
        registro.setTypeface(Typeface.MONOSPACE);
        columna.addView(registro);

        setContentView(scroll);
    }

    @Override
    protected void onResume() {
        super.onResume();
        actualizar();
        Config.prefs(this).registerOnSharedPreferenceChangeListener(escucha);
    }

    @Override
    protected void onPause() {
        super.onPause();
        Config.prefs(this).unregisterOnSharedPreferenceChangeListener(escucha);
    }

    private void guardar() {
        Config.setCodigo(this, campoCodigo.getText().toString());
        Toast.makeText(this, "Código guardado", Toast.LENGTH_SHORT).show();
        actualizar();
    }

    private void abrirAjustesApp() {
        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        intent.setData(Uri.parse("package:" + getPackageName()));
        startActivity(intent);
        Toast.makeText(this, "Pulsa los 3 puntos arriba y elige «Permitir ajustes restringidos»", Toast.LENGTH_LONG).show();
    }

    private void abrirAccesoNotificaciones() {
        startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS));
    }

    private void abrirBateria() {
        startActivity(new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS));
    }

    private void enviarPrueba() {
        Config.setCodigo(this, campoCodigo.getText().toString());
        Config.registrar(this, "Enviando prueba...");
        Enviador.enviar(this, "Prueba Notificador te envió un pago por S/ 1");
    }

    private boolean accesoActivo() {
        String lista = Settings.Secure.getString(getContentResolver(), "enabled_notification_listeners");
        return lista != null && lista.contains(getPackageName());
    }

    private void actualizar() {
        boolean acceso = accesoActivo();
        boolean codigo = !Config.getCodigo(this).isEmpty();
        if (acceso && codigo) {
            estado.setText("Listo: escuchando las notificaciones de Yape");
            estado.setTextColor(Color.rgb(20, 108, 67));
        } else {
            String falta = !acceso && !codigo ? "el acceso a notificaciones y el código"
                    : !acceso ? "el acceso a notificaciones" : "el código de enlace";
            estado.setText("Falta: " + falta);
            estado.setTextColor(Color.rgb(168, 29, 29));
        }
        registro.setText(Config.getRegistro(this));
    }

    private TextView texto(String contenido, int sp, boolean negrita) {
        TextView t = new TextView(this);
        t.setText(contenido);
        t.setTextSize(sp);
        t.setTextColor(Color.rgb(29, 36, 51));
        if (negrita) {
            t.setTypeface(Typeface.DEFAULT_BOLD);
        }
        return t;
    }

    private Button boton(String contenido, View.OnClickListener accion) {
        Button b = new Button(this);
        b.setText(contenido);
        b.setAllCaps(false);
        b.setOnClickListener(accion);
        return b;
    }

    private int dp(int valor) {
        return (int) (valor * getResources().getDisplayMetrics().density);
    }
}
