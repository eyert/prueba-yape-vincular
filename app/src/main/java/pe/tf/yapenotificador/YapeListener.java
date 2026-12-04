package pe.tf.yapenotificador;

import android.app.Notification;
import android.content.ComponentName;
import android.os.Bundle;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;

import java.util.Locale;

public class YapeListener extends NotificationListenerService {

    private static String ultimoTexto = "";
    private static long ultimoMomento = 0;

    @Override
    public void onNotificationPosted(StatusBarNotification sbn) {
        if (sbn == null) {
            return;
        }
        String paquete = sbn.getPackageName();
        if (paquete == null || !paquete.toLowerCase(Locale.ROOT).contains("yape")) {
            return;
        }
        Notification notificacion = sbn.getNotification();
        if (notificacion == null || (notificacion.flags & Notification.FLAG_GROUP_SUMMARY) != 0) {
            return;
        }
        Bundle extras = notificacion.extras;
        if (extras == null) {
            return;
        }
        String titulo = texto(extras.getCharSequence(Notification.EXTRA_TITLE));
        String cuerpo = texto(extras.getCharSequence(Notification.EXTRA_BIG_TEXT));
        if (cuerpo.isEmpty()) {
            cuerpo = texto(extras.getCharSequence(Notification.EXTRA_TEXT));
        }
        String mensaje = (titulo + " " + cuerpo).trim();
        if (!mensaje.contains("S/")) {
            return;
        }
        String minusculas = mensaje.toLowerCase(Locale.ROOT);
        if (minusculas.contains("yapeaste") || minusculas.contains("enviaste") || minusculas.contains("pagaste")) {
            return;
        }
        long ahora = System.currentTimeMillis();
        synchronized (YapeListener.class) {
            if (mensaje.equals(ultimoTexto) && ahora - ultimoMomento < 4000) {
                return;
            }
            ultimoTexto = mensaje;
            ultimoMomento = ahora;
        }
        Config.registrar(this, "Yape detectado: " + Enviador.corto(mensaje));
        Enviador.enviar(this, mensaje);
    }

    @Override
    public void onListenerDisconnected() {
        requestRebind(new ComponentName(this, YapeListener.class));
    }

    private static String texto(CharSequence valor) {
        return valor == null ? "" : valor.toString().trim();
    }
}
