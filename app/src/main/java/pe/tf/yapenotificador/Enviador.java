package pe.tf.yapenotificador;

import android.content.Context;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

final class Enviador {

    private static final long[] ESPERAS_MS = {0, 3000, 8000};

    private Enviador() {
    }

    static void enviar(Context contexto, String mensaje) {
        final Context app = contexto.getApplicationContext();
        final String texto = mensaje;
        new Thread(() -> intentarEnvio(app, texto)).start();
    }

    private static void intentarEnvio(Context app, String mensaje) {
        String codigo = Config.getCodigo(app);
        if (codigo.isEmpty()) {
            Config.registrar(app, "No se envió: falta el código de enlace");
            return;
        }
        for (int intento = 0; intento < ESPERAS_MS.length; intento++) {
            try {
                if (ESPERAS_MS[intento] > 0) {
                    Thread.sleep(ESPERAS_MS[intento]);
                }
                URL url = new URL("https://ntfy.sh/" + URLEncoder.encode(codigo, "UTF-8"));
                HttpURLConnection con = (HttpURLConnection) url.openConnection();
                con.setRequestMethod("POST");
                con.setDoOutput(true);
                con.setConnectTimeout(8000);
                con.setReadTimeout(8000);
                con.setRequestProperty("Content-Type", "text/plain; charset=utf-8");
                byte[] datos = mensaje.getBytes(StandardCharsets.UTF_8);
                con.setFixedLengthStreamingMode(datos.length);
                try (OutputStream os = con.getOutputStream()) {
                    os.write(datos);
                }
                int respuesta = con.getResponseCode();
                con.disconnect();
                if (respuesta == 200) {
                    Config.registrar(app, "Enviado a la web: " + corto(mensaje));
                    return;
                }
                Config.registrar(app, "Error " + respuesta + " (intento " + (intento + 1) + ")");
            } catch (Exception e) {
                Config.registrar(app, "Sin conexión (intento " + (intento + 1) + ")");
            }
        }
        Config.registrar(app, "No se pudo enviar: " + corto(mensaje));
    }

    static String corto(String texto) {
        return texto.length() > 60 ? texto.substring(0, 60) + "…" : texto;
    }
}
