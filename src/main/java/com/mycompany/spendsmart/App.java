package com.mycompany.spendsmart;

import javafx.application.Application;

/**
 * Titik masuk aplikasi. Kelas ini sengaja tidak mewarisi Application agar
 * dapat dijalankan melalui classpath Maven/NetBeans tanpa deteksi JavaFX
 * khusus oleh Java launcher.
 */
public final class App {

    private App() {
        // Kelas entry point tidak perlu diinstansiasi.
    }

    /**
     * Menjalankan aplikasi JavaFX.
     *
     * @param args argumen command line
     */
    public static void main(String[] args) {
        Application.launch(SpendSmartApplication.class, args);
    }
}
