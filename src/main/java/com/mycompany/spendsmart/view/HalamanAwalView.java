package com.mycompany.spendsmart.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

/**
 * Halaman pertama untuk mengisi saldo awal dan target tabungan.
 */
public class HalamanAwalView extends VBox {

    private static final double JARAK = 16;
    private static final double PADDING = 30;
    private static final double JARAK_GRID = 12;

    private final TextField txtSaldoAwal = new TextField();
    private final TextField txtNamaGoal = new TextField();
    private final TextField txtTarget = new TextField();
    private final Button btnMulai = new Button("Mulai");

    /**
     * Membuat halaman awal kosong.
     */
    public HalamanAwalView() {
        super(JARAK);
        Label judul = new Label("SpendSmart");
        judul.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: " + Gaya.WARNA_AKSEN + ";");
        Label sub = new Label("Atur saldo awal dan target tabunganmu untuk memulai.");
        sub.setStyle("-fx-text-fill: " + Gaya.WARNA_REDUP + ";");

        txtSaldoAwal.setPromptText("Contoh: 300000");
        txtNamaGoal.setPromptText("Contoh: Liburan");
        txtTarget.setPromptText("Contoh: 1000000");
        GridPane grid = Gaya.buatGrid();
        grid.setAlignment(Pos.CENTER);
        grid.setVgap(JARAK_GRID);
        Gaya.tambahBaris(grid, 0, "Saldo awal (Rp):", txtSaldoAwal);
        Gaya.tambahBaris(grid, 1, "Nama target tabungan:", txtNamaGoal);
        Gaya.tambahBaris(grid, 2, "Nominal target (Rp):", txtTarget);
        Gaya.gayaTombol(btnMulai, Gaya.WARNA_AKSEN);

        getChildren().addAll(judul, sub, grid, btnMulai);
        setAlignment(Pos.CENTER);
        setPadding(new Insets(PADDING));
        setStyle("-fx-background-color: " + Gaya.WARNA_LATAR + ";");
    }

    /**
     * @return teks saldo awal
     */
    public String getSaldoAwal() {
        return txtSaldoAwal.getText();
    }

    /**
     * @return teks nama target tabungan
     */
    public String getNamaGoal() {
        return txtNamaGoal.getText();
    }

    /**
     * @return teks nominal target
     */
    public String getTarget() {
        return txtTarget.getText();
    }

    /**
     * @param aksi dijalankan saat tombol Mulai ditekan
     */
    public void setOnMulai(Runnable aksi) {
        btnMulai.setOnAction(e -> aksi.run());
    }
}
