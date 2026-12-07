package com.mycompany.spendsmart.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class RiwayatFileTest {

    @TempDir
    Path folder;

    @Test
    void fileBelumAdaMengembalikanDaftarKosong() {
        RiwayatFile file = new RiwayatFile(folder.resolve("tidakada.csv").toString());
        assertTrue(file.bacaSemua().isEmpty());
    }

    @Test
    void tulisLaluBacaMenghasilkanLimaKolom() {
        RiwayatFile file = new RiwayatFile(folder.resolve("a.csv").toString());
        file.tulis("2026-01-01 10:00:00", "PEMASUKAN", "-", 5000, "Uang saku");
        List<String[]> data = file.bacaSemua();
        assertEquals(1, data.size());
        assertEquals("Uang saku", data.get(0)[4]);
    }

    @Test
    void komaPadaKeteranganDiganti() {
        RiwayatFile file = new RiwayatFile(folder.resolve("b.csv").toString());
        file.tulis("2026-01-01 10:00:00", "PEMASUKAN", "-", 1000, "a,b,c");
        assertEquals("a b c", file.bacaSemua().get(0)[4]);
    }

    @Test
    void barisRusakDanKosongDilewati() throws IOException {
        Path path = folder.resolve("c.csv");
        Files.writeString(path, "rusak\n\n2026-01-01 10:00:00,PEMASUKAN,-,100.0,ok\n");
        assertEquals(1, new RiwayatFile(path.toString()).bacaSemua().size());
    }
}
