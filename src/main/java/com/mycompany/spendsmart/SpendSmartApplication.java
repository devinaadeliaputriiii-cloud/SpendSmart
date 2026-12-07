package com.mycompany.spendsmart;

import com.mycompany.spendsmart.controller.DompetController;
import com.mycompany.spendsmart.controller.MainController;
import com.mycompany.spendsmart.model.Dompet;
import com.mycompany.spendsmart.model.RiwayatFile;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Lifecycle JavaFX dan perakitan dependensi aplikasi SpendSmart.
 */
public class SpendSmartApplication extends Application {

    private static final String FILE_RIWAYAT = "riwayat.csv";
    private static final String JUDUL_JENDELA = "SpendSmart";

    /**
     * Membuat Model dan Controller lalu menampilkan jendela utama.
     *
     * @param stage jendela utama JavaFX
     */
    @Override
    public void start(Stage stage) {
        stage.setTitle(JUDUL_JENDELA);
        Dompet dompet = new Dompet(new RiwayatFile(FILE_RIWAYAT));
        new MainController(stage, new DompetController(dompet)).mulai();
    }
}
