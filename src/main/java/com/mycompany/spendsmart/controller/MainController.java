package com.mycompany.spendsmart.controller;

import com.mycompany.spendsmart.view.HalamanAwalView;
import com.mycompany.spendsmart.view.HalamanUtamaView;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.stage.Stage;

/** Controller aplikasi: menangani event GUI dan menghubungkan View dengan layanan Model. */
public class MainController {

    private static final double LEBAR_UTAMA = 1400;
    private static final double TINGGI_UTAMA = 900;
    private static final double LEBAR_AWAL = 520;
    private static final double TINGGI_AWAL = 420;

    private final Stage stage;
    private final DompetController controller;
    private HalamanUtamaView view;

    /**
     * Membuat controller utama.
     *
     * @param stage jendela aplikasi
     * @param controller pengendali data keuangan
     */
    public MainController(Stage stage, DompetController controller) {
        this.stage = stage;
        this.controller = controller;
    }

    /** Memuat data dan menampilkan halaman yang sesuai. */
    public void mulai() {
        try {
            if (controller.muatData()) {
                tampilkanUtama();
            } else {
                tampilkanAwal();
            }
            stage.show();
        } catch (RuntimeException e) {
            dialog(AlertType.ERROR, "Gagal memuat data", e.getMessage());
            tampilkanAwal();
            stage.show();
        }
    }

    private void tampilkanAwal() {
        HalamanAwalView awal = new HalamanAwalView();
        awal.setOnMulai(() -> jalankan(() -> {
            controller.mulai(awal.getSaldoAwal(), awal.getNamaGoal(), awal.getTarget());
            tampilkanUtama();
            dialog(AlertType.INFORMATION, "Berhasil", "Pengaturan awal tersimpan.");
        }));
        stage.setScene(new Scene(awal, LEBAR_AWAL, TINGGI_AWAL));
        stage.centerOnScreen();
    }

    private void tampilkanUtama() {
        view = new HalamanUtamaView(controller.getDaftarKategori());
        pasangAksi();
        refresh();
        stage.setTitle("SpendSmart - Smart Saving and Expense Tracker");
        stage.setMinWidth(1050);
        stage.setMinHeight(700);
        stage.setScene(new Scene(view, LEBAR_UTAMA, TINGGI_UTAMA));
        stage.centerOnScreen();
    }

    private void pasangAksi() {
        view.setOnRefresh(this::refresh);
        view.setOnAddIncome(() -> jalankan(() -> {
            String pesan = controller.tambahTabungan(view.getIncomeDescription(), view.getIncomeAmount());
            view.clearIncome();
            refresh();
            dialog(AlertType.INFORMATION, "Berhasil", pesan);
        }));
        view.setOnAddExpense(() -> jalankan(() -> {
            HasilAksi hasil = controller.catatPengeluaran(view.getExpenseDescription(),
                    view.getExpenseAmount(), view.getExpenseCategory());
            view.clearExpense();
            refresh();
            tampilkanHasil(hasil);
        }));
        view.setOnAddGoal(() -> jalankan(() -> {
            controller.tambahGoal(view.getGoalName(), view.getGoalTarget());
            view.clearGoal();
            refresh();
            dialog(AlertType.INFORMATION, "Berhasil", "Goal berhasil ditambahkan.");
        }));
        view.setOnDepositGoal(() -> jalankan(() -> {
            String pesan = controller.setorGoal(view.getSelectedGoal(), view.getGoalDeposit());
            view.clearDeposit();
            refresh();
            dialog(AlertType.INFORMATION, "Berhasil", pesan);
        }));
        view.setOnUpdateGoal(() -> jalankan(() -> {
            controller.ubahGoal(view.getSelectedGoal(), view.getGoalEditName(), view.getGoalEditTarget());
            refresh();
            dialog(AlertType.INFORMATION, "Berhasil", "Goal berhasil diperbarui.");
        }));
        view.setOnSaveLimit(() -> jalankan(() -> {
            HasilAksi hasil = controller.aturBatas(view.getLimitCategory(), view.getLimitAmount());
            view.clearLimit();
            refresh();
            tampilkanHasil(hasil);
        }));
        view.setOnExport(() -> jalankan(this::eksporRiwayat));
    }

    private void eksporRiwayat() {
        Path sumber = Path.of("riwayat.csv");
        Path tujuan = Path.of("riwayat-export.csv");
        if (!Files.exists(sumber)) {
            dialog(AlertType.WARNING, "Ekspor CSV", "Belum ada file riwayat untuk diekspor.");
            return;
        }
        try {
            Files.copy(sumber, tujuan, StandardCopyOption.REPLACE_EXISTING);
            dialog(AlertType.INFORMATION, "Ekspor CSV",
                    "Data berhasil diekspor ke: " + tujuan.toAbsolutePath());
        } catch (IOException e) {
            throw new IllegalStateException("Gagal mengekspor CSV: " + e.getMessage(), e);
        }
    }

    private void refresh() {
        if (view == null) {
            return;
        }
        perbaruiDashboard();
        perbaruiGoals();
        perbaruiRiwayat();
        view.setSummary(controller.getBarisRingkasan(),
                "Total pengeluaran: " + controller.getTotalPengeluaranTeks(),
                controller.getKategoriTerbesar());
        view.setLimitStatus(controller.getStatusBatas());
    }

    private void perbaruiDashboard() {
        view.setDashboard(controller.getSaldoTeks(), controller.getTotalGoalsTeks(),
                controller.getPengeluaranHariIniTeks(), controller.getAktivitasTerakhir());
    }

    private void perbaruiGoals() {
        List<String> namaGoals = controller.getNamaGoals();
        int indeks = view.getSelectedGoal();
        String detail = "Belum ada goal. Buat goal baru untuk mulai menabung.";
        double progress = 0;
        if (!namaGoals.isEmpty()) {
            int indeksAman = Math.max(0, Math.min(indeks, namaGoals.size() - 1));
            progress = controller.persenGoal(indeksAman);
            detail = controller.judulGoal(indeksAman) + "\n\n"
                    + controller.progresGoalTeks(indeksAman) + "\n\n"
                    + controller.motivasiGoal(indeksAman) + "\n\nRiwayat setoran:\n"
                    + controller.riwayatSetoranGoal(indeksAman);
        }
        view.setGoals(namaGoals, detail, progress);
    }

    private void perbaruiRiwayat() {
        String riwayat = controller.getRiwayatTeks(view.getHistoryCategory());
        String jenis = view.getHistoryType();
        String pencarian = view.getHistorySearch() == null
                ? "" : view.getHistorySearch().trim().toLowerCase();

        if (!"Semua".equals(jenis) || !pencarian.isEmpty()) {
            riwayat = Arrays.stream(riwayat.split("\\n"))
                    .filter(baris -> "Semua".equals(jenis) || baris.contains(jenis))
                    .filter(baris -> pencarian.isEmpty() || baris.toLowerCase().contains(pencarian))
                    .collect(Collectors.joining("\n"));
        }
        view.setHistory(riwayat.isBlank() ? "Tidak ada transaksi yang cocok." : riwayat);
    }

    private void jalankan(Runnable aksi) {
        try {
            aksi.run();
        } catch (IllegalArgumentException e) {
            dialog(AlertType.WARNING, "Periksa input", e.getMessage());
        } catch (RuntimeException e) {
            dialog(AlertType.ERROR, "Kesalahan aplikasi", "Terjadi kesalahan: " + e.getMessage());
        }
    }

    private void tampilkanHasil(HasilAksi hasil) {
        AlertType tipe = hasil.peringatan() ? AlertType.WARNING : AlertType.INFORMATION;
        String judul = hasil.peringatan() ? "Pengingat Anggaran" : "Berhasil";
        dialog(tipe, judul, hasil.pesan());
    }

    private void dialog(AlertType tipe, String judul, String pesan) {
        Alert alert = new Alert(tipe);
        alert.setTitle(judul);
        alert.setHeaderText(null);
        alert.setContentText(pesan == null ? "Terjadi kesalahan yang tidak diketahui." : pesan);
        alert.showAndWait();
    }
}
