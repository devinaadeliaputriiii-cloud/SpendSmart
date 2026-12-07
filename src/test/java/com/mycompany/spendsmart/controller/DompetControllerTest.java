package com.mycompany.spendsmart.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mycompany.spendsmart.model.Dompet;
import com.mycompany.spendsmart.model.RiwayatFile;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class DompetControllerTest {

    private static final double DELTA = 0.001;

    @TempDir
    Path folder;

    private DompetController controller;

    @BeforeEach
    void siapkan() {
        Dompet dompet = new Dompet(new RiwayatFile(folder.resolve("r.csv").toString()));
        controller = new DompetController(dompet);
    }

    @Test
    void parseNominalMenerimaAngkaValid() {
        assertEquals(25000, DompetController.parseNominal(" 25000 "), DELTA);
    }

    @Test
    void parseNominalMenolakInputTidakValid() {
        assertThrows(IllegalArgumentException.class, () -> DompetController.parseNominal(null));
        assertThrows(IllegalArgumentException.class, () -> DompetController.parseNominal("   "));
        assertThrows(IllegalArgumentException.class, () -> DompetController.parseNominal("abc"));
        assertThrows(IllegalArgumentException.class, () -> DompetController.parseNominal("0"));
        assertThrows(IllegalArgumentException.class, () -> DompetController.parseNominal("-100"));
        assertThrows(IllegalArgumentException.class, () -> DompetController.parseNominal("NaN"));
    }

    @Test
    void muatDataKosongMengembalikanFalse() {
        assertFalse(controller.muatData());
    }

    @Test
    void mulaiMembuatGoalDanSaldoAwal() {
        controller.mulai("300000", "Liburan", "1000000");
        assertEquals("Rp300.000", controller.getSaldoTeks());
        assertEquals(1, controller.getNamaGoals().size());
        assertTrue(controller.judulGoal(0).contains("Liburan"));
    }

    @Test
    void mulaiDenganSaldoAwalNolDiperbolehkan() {
        controller.mulai("0", "Laptop", "500000");
        assertEquals("Rp0", controller.getSaldoTeks());
    }

    @Test
    void mulaiDenganInputBurukTidakMenyimpanApaPun() {
        assertThrows(IllegalArgumentException.class, () -> controller.mulai("-1", "Laptop", "500000"));
        assertThrows(IllegalArgumentException.class, () -> controller.mulai("100", " ", "500000"));
        assertThrows(IllegalArgumentException.class, () -> controller.mulai("100", "Laptop", "0"));
        assertTrue(controller.getNamaGoals().isEmpty());
    }

    @Test
    void tambahTabunganKeteranganKosongMemakaiDefault() {
        String pesan = controller.tambahTabungan("", "10000");
        assertTrue(pesan.contains("Rp10.000"));
        assertTrue(controller.getRiwayatTeks("Semua").contains("Tabungan"));
    }

    @Test
    void pengeluaranMelebihiSaldoMelempariException() {
        controller.tambahTabungan("Gaji", "1000");
        assertThrows(IllegalArgumentException.class,
                () -> controller.catatPengeluaran("Mahal", "2000", "Makanan"));
    }

    @Test
    void pengeluaranTanpaKategoriAtauDeskripsiDitolak() {
        controller.tambahTabungan("Gaji", "100000");
        assertThrows(IllegalArgumentException.class, () -> controller.catatPengeluaran("Makan", "1000", null));
        assertThrows(IllegalArgumentException.class, () -> controller.catatPengeluaran("", "1000", "Makanan"));
    }

    @Test
    void pengeluaranBiasaMengembalikanPesanSukses() {
        controller.tambahTabungan("Gaji", "100000");
        HasilAksi hasil = controller.catatPengeluaran("Makan", "5000", "Makanan");
        assertFalse(hasil.peringatan());
        assertTrue(hasil.pesan().contains("Makanan"));
    }

    @Test
    void pengeluaranMelewatiBatasMengembalikanPeringatan() {
        controller.tambahTabungan("Gaji", "100000");
        controller.aturBatas("Makanan", "10000");
        HasilAksi hasil = controller.catatPengeluaran("Makan", "12000", "Makanan");
        assertTrue(hasil.peringatan());
        assertTrue(hasil.pesan().startsWith("PERINGATAN"));
    }

    @Test
    void aturBatasMengembalikanPesanSukses() {
        HasilAksi hasil = controller.aturBatas("Hiburan", "50000");
        assertFalse(hasil.peringatan());
        assertThrows(IllegalArgumentException.class, () -> controller.aturBatas("Hiburan", "-1"));
    }

    @Test
    void riwayatTerbaruDiAtasDanBisaDifilter() {
        controller.tambahTabungan("Pertama", "100000");
        controller.catatPengeluaran("Bus", "2000", "Transportasi");
        controller.catatPengeluaran("Nasi", "3000", "Makanan");
        String semua = controller.getRiwayatTeks("Semua");
        assertTrue(semua.indexOf("Nasi") < semua.indexOf("Pertama"));
        String makanan = controller.getRiwayatTeks("Makanan");
        assertTrue(makanan.contains("Nasi"));
        assertFalse(makanan.contains("Bus"));
        assertEquals("Belum ada riwayat.", controller.getRiwayatTeks("Hiburan"));
    }

    @Test
    void ringkasanMenyebutKategoriTerbesar() {
        assertTrue(controller.ringkasanPengeluaran().contains("Belum ada pengeluaran."));
        controller.tambahTabungan("Gaji", "100000");
        controller.catatPengeluaran("Bus", "1000", "Transportasi");
        controller.catatPengeluaran("Nasi", "3000", "Makanan");
        String ringkasan = controller.ringkasanPengeluaran();
        assertTrue(ringkasan.contains("Kategori terbesar: Makanan (75% dari total)"));
    }

    @Test
    void goalBelumAdaMelempariException() {
        assertThrows(IllegalArgumentException.class, () -> controller.setorGoal(-1, "1000"));
        assertThrows(IllegalArgumentException.class, () -> controller.judulGoal(0));
    }

    @Test
    void setorGoalMelaporkanMilestoneDanMengubahProgres() {
        controller.mulai("0", "Laptop", "100000");
        assertFalse(controller.setorGoal(0, "10000").contains("Hebat"));
        assertTrue(controller.setorGoal(0, "40000").contains("50%"));
        assertEquals(50, controller.persenGoal(0), DELTA);
        assertTrue(controller.progresGoalTeks(0).contains("Sisa Rp50.000"));
        assertFalse(controller.motivasiGoal(0).isEmpty());
    }

    @Test
    void setorGoalNominalTidakValidDitolak() {
        controller.mulai("0", "Laptop", "100000");
        assertThrows(IllegalArgumentException.class, () -> controller.setorGoal(0, "abc"));
    }

    @Test
    void daftarKategoriBerisiLimaItem() {
        assertEquals(5, controller.getDaftarKategori().size());
    }
    @Test
    void dashboardDanRingkasanMenghasilkanNilaiYangKonsisten() {
        controller.tambahTabungan("Saldo awal", "50000");
        controller.catatPengeluaran("Makan", "10000", "Makanan");
        assertEquals("Rp40.000", controller.getSaldoTeks());
        assertEquals("Rp10.000", controller.getPengeluaranHariIniTeks());
        assertEquals("Rp0", controller.getTotalGoalsTeks());
        assertEquals(5, controller.getBarisRingkasan().size());
        assertTrue(controller.getAktivitasTerakhir().contains("Makan"));
    }

    @Test
    void goalDapatDitambahDanDiubahDenganValidasi() {
        controller.tambahGoal("Laptop", "100000");
        controller.ubahGoal(0, "Laptop Baru", "200000");
        assertTrue(controller.judulGoal(0).contains("Laptop Baru"));
        assertThrows(IllegalArgumentException.class, () -> controller.tambahGoal("", "1000"));
        assertThrows(IllegalArgumentException.class, () -> controller.ubahGoal(4, "Tidak ada", "1000"));
    }

    @Test
    void statusBatasMenunjukkanKategoriYangBelumDiatur() {
        assertTrue(controller.getStatusBatas().contains("Belum ada batas"));
    }

}
