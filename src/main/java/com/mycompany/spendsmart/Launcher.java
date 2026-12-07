package com.mycompany.spendsmart;

/** Launcher alternatif untuk menjalankan aplikasi SpendSmart. */
public final class Launcher {

    private Launcher() {
        // Kelas utilitas tidak perlu diinstansiasi.
    }

    /**
     * Meneruskan argumen ke entry point aplikasi.
     *
     * @param args argumen command line
     */
    public static void main(String[] args) {
        App.main(args);
    }
}
