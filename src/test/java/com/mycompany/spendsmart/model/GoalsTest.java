package com.mycompany.spendsmart.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class GoalsTest {

    private static final double DELTA = 0.001;
    private static final String WAKTU = "2026-01-01 10:00:00";

    @Test
    void persenDihitungDariTarget() {
        Goals g = new Goals("G1", "Laptop", 200);
        g.tambahSetoran(WAKTU, 50);
        assertEquals(25, g.hitungPersen(), DELTA);
        assertEquals(150, g.hitungSisa(), DELTA);
    }

    @Test
    void persenDanSisaDibatasi() {
        Goals g = new Goals("G1", "Laptop", 100);
        g.tambahSetoran(WAKTU, 250);
        assertEquals(100, g.hitungPersen(), DELTA);
        assertEquals(0, g.hitungSisa(), DELTA);
    }

    @Test
    void setTargetNegatifDiabaikan() {
        Goals g = new Goals("G1", "Laptop", 100);
        g.setTarget(-10);
        assertEquals(100, g.getTarget(), DELTA);
    }

    @Test
    void pesanMotivasiBerubahSesuaiPersen() {
        Goals g = new Goals("G1", "Laptop", 100);
        assertTrue(g.pesanMotivasi().startsWith("Setiap rupiah"));
        g.tambahSetoran(WAKTU, 100);
        assertTrue(g.pesanMotivasi().startsWith("Selamat"));
    }

    @Test
    void catatanBerisiSetoran() {
        Goals g = new Goals("G1", "Laptop", 100);
        g.tambahSetoran(WAKTU, 10000);
        assertEquals(1, g.getCatatan().size());
    }
}
