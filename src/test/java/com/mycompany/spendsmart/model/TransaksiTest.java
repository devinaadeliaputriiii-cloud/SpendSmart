package com.mycompany.spendsmart.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import org.junit.jupiter.api.Test;

class TransaksiTest {

    private static final double DELTA = 0.001;

    @Test
    void rupiahMemakaiTitikPemisahRibuan() {
        assertEquals("Rp25.000", Transaksi.rupiah(25000));
    }

    @Test
    void setNominalNegatifDiabaikan() {
        Transaksi t = new Transaksi("Tes", 100);
        t.setNominal(-1);
        assertEquals(100, t.getNominal(), DELTA);
        t.setNominal(200);
        assertEquals(200, t.getNominal(), DELTA);
    }

    @Test
    void jenisSubclassBenar() {
        assertEquals(Transaksi.JENIS_PEMASUKAN, new Pemasukan("Gaji", 1).getJenis());
        assertEquals(Transaksi.JENIS_PENGELUARAN, new Pengeluaran("Makan", 1, "Makanan").getJenis());
    }

    @Test
    void tampilkanPengeluaranMemuatKategori() {
        Pengeluaran p = new Pengeluaran("Makan", 5000, "Makanan");
        assertTrue(p.tampilkan().contains("Kategori: Makanan"));
    }

    @Test
    void waktuFileBisaDibacaKembali() {
        LocalDateTime waktu = LocalDateTime.of(2026, 3, 5, 8, 30, 15);
        Transaksi t = new Transaksi("Tes", 1, waktu);
        assertEquals(waktu, Transaksi.bacaWaktu(t.getWaktuFile()));
    }

    @Test
    void bacaWaktuFormatSalahMelempariException() {
        assertThrows(DateTimeParseException.class, () -> Transaksi.bacaWaktu("kemarin"));
    }
}
