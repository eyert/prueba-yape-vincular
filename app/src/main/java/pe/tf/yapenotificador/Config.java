package pe.tf.yapenotificador;

import android.content.Context;
import android.content.SharedPreferences;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

final class Config {

    private static final String ARCHIVO = "yape_notificador";
    private static final String CODIGO = "codigo";
    private static final String REGISTRO = "registro";
    private static final int MAX_LINEAS = 10;

    private Config() {
    }

    static SharedPreferences prefs(Context contexto) {
        return contexto.getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE);
    }

    static String getCodigo(Context contexto) {
        return prefs(contexto).getString(CODIGO, "");
    }

    static void setCodigo(Context contexto, String codigo) {
        prefs(contexto).edit().putString(CODIGO, codigo.trim()).apply();
    }

    static String getRegistro(Context contexto) {
        return prefs(contexto).getString(REGISTRO, "Sin actividad todavía.");
    }

    static synchronized void registrar(Context contexto, String linea) {
        String hora = new SimpleDateFormat("HH:mm:ss", Locale.US).format(new Date());
        String actual = prefs(contexto).getString(REGISTRO, "");
        String nuevo = hora + "  " + linea + (actual.isEmpty() ? "" : "\n" + actual);
        String[] partes = nuevo.split("\n");
        StringBuilder sb = new StringBuilder();
        int limite = Math.min(MAX_LINEAS, partes.length);
        for (int i = 0; i < limite; i++) {
            if (i > 0) {
                sb.append("\n");
            }
            sb.append(partes[i]);
        }
        prefs(contexto).edit().putString(REGISTRO, sb.toString()).apply();
    }
}
