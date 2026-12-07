package com.mycompany.spendsmart.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class DompetTest {

    private static final double DELTA = 0.001;

    @TempDir
    Path folder;

    private String lokasiFile;
    private Dompet dompet;

    @BeforeEach
    void siapkan() {
        lokasiFile = folder.resolve("riwayat.csv").toString();
        dompet = new Dompet(new RiwayatFile(lokasiFile));
    }

    @Test
    void saldoAwalNol() {
        assertEquals(0, dompet.getSaldo(), DELTA);
    }

    @Test
    void saldoBerubahSesuaiPemasukanDanPengeluaran() {
        dompet.tambahPemasukan("Gaji", 100000);
        assertTrue(dompet.catatPengeluaran("Makan", 30000, "Makanan"));
        assertEquals(70000, dompet.getSaldo(), DELTA);
    }

    @Test
    void pengeluaranSamaDenganSaldoDiterima() {
        dompet.tambahPemasukan("Gaji", 50000);
        assertTrue(dompet.catatPengeluaran("Habis", 50000, "Lainnya"));
        assertEquals(0, dompet.getSaldo(), DELTA);
    }

    @Test
    void pengeluaranMelebihiSaldoDitolak() {
        dompet.tambahPemasukan("Gaji", 10000);
        assertFalse(dompet.catatPengeluaran("Mahal", 10001, "Hiburan"));
        assertEquals(10000, dompet.getSaldo(), DELTA);
    }

    @Test
    void nominalNolAtauNegatifMelempariException() {
        assertThrows(IllegalArgumentException.class, () -> dompet.tambahPemasukan("X", 0));
        assertThrows(IllegalArgumentException.class, () -> dompet.catatPengeluaran("X", -5, "Makanan"));
        assertThrows(IllegalArgumentException.class, () -> dompet.setBatas("Makanan", 0));
    }

    @Test
    void batasHarianMemberiPeringatanBertahap() {
        dompet.tambahPemasukan("Gaji", 100000);
        dompet.setBatas("Makanan", 10000);
        dompet.catatPengeluaran("Siang", 5000, "Makanan");
        assertEquals("", dompet.cekBatas("Makanan"));
        dompet.catatPengeluaran("Snack", 4000, "Makanan");
        assertTrue(dompet.cekBatas("Makanan").startsWith("Hati-hati"));
        dompet.catatPengeluaran("Malam", 3000, "Makanan");
        assertTrue(dompet.cekBatas("Makanan").startsWith("PERINGATAN"));
    }

    @Test
    void kategoriTanpaBatasTidakMemberiPeringatan() {
        assertEquals("", dompet.cekBatas("Hiburan"));
        assertFalse(dompet.punyaBatas("Hiburan"));
        assertEquals(0, dompet.getBatas("Hiburan"), DELTA);
    }

    @Test
    void setorGoalMelaporkanMilestone() {
        Goals g = dompet.tambahGoal("Laptop", 100000);
        assertEquals(0, dompet.setorGoal(g, 10000));
        assertEquals(50, dompet.setorGoal(g, 40000));
        assertEquals(90, dompet.setorGoal(g, 40000));
        assertEquals(100, dompet.setorGoal(g, 10000));
    }

    @Test
    void setorGoalTidakMengubahSaldo() {
        dompet.tambahPemasukan("Gaji", 100000);
        Goals g = dompet.tambahGoal("Liburan", 50000);
        dompet.setorGoal(g, 20000);
        assertEquals(100000, dompet.getSaldo(), DELTA);
        assertEquals(20000, dompet.totalTerkumpulGoals(), DELTA);
    }

    @Test
    void goalDenganTargetTidakValidDitolak() {
        assertThrows(IllegalArgumentException.class, () -> dompet.tambahGoal("X", 0));
    }

    @Test
    void dataDipulihkanDariFile() {
        dompet.tambahPemasukan("Gaji", 100000);
        dompet.catatPengeluaran("Makan", 30000, "Makanan");
        dompet.setBatas("Makanan", 20000);
        Goals g = dompet.tambahGoal("Motor", 500000);
        dompet.setorGoal(g, 100000);

        Dompet baru = new Dompet(new RiwayatFile(lokasiFile));
        assertTrue(baru.muatDariFile());
        assertEquals(70000, baru.getSaldo(), DELTA);
        assertEquals(20000, baru.getBatas("Makanan"), DELTA);
        assertEquals(1, baru.getDaftarGoals().size());
        assertEquals(100000, baru.totalTerkumpulGoals(), DELTA);
    }

    @Test
    void muatDariFileKosongMengembalikanFalse() {
        assertFalse(dompet.muatDariFile());
    }
}
