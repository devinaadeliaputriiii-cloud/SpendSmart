package com.mycompany.spendsmart.view;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;

/** Utilitas gaya dan tata letak yang digunakan oleh halaman awal. */
final class Gaya {

    static final String WARNA_LATAR = "#F5F2EA";
    static final String WARNA_AKSEN = "#2F6265";
    static final String WARNA_REDUP = "#8A8D8C";
    private static final double JARAK_GRID = 12;

    private Gaya() {
        // Kelas utilitas tidak perlu diinstansiasi.
    }

    /**
     * Memberi gaya pada tombol utama.
     *
     * @param tombol tombol yang diberi gaya
     * @param warna warna latar tombol
     */
    static void gayaTombol(Button tombol, String warna) {
        tombol.setStyle("-fx-background-color: " + warna + "; -fx-text-fill: white; "
                + "-fx-font-weight: bold; -fx-background-radius: 6; -fx-padding: 8 16 8 16;");
    }

    /**
     * Membuat grid dengan jarak antar sel standar.
     *
     * @return grid formulir
     */
    static GridPane buatGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(JARAK_GRID);
        grid.setVgap(JARAK_GRID);
        return grid;
    }

    /**
     * Menambah satu baris label dan input ke grid.
     *
     * @param grid grid tujuan
     * @param baris nomor baris
     * @param teksLabel tulisan label
     * @param input komponen input
     */
    static void tambahBaris(GridPane grid, int baris, String teksLabel, Node input) {
        grid.add(new Label(teksLabel), 0, baris);
        grid.add(input, 1, baris);
    }
}
