package com.mycompany.spendsmart.model;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * Menyimpan dan membaca riwayat aktivitas dari file CSV.
 * Format satu baris: waktu,jenis,kategori,nominal,keterangan.
 */
public class RiwayatFile {

    private static final String PEMISAH = ",";
    private static final int JUMLAH_KOLOM = 5;

    private final String namaFile;

    /**
     * @param namaFile nama atau path file riwayat
     */
    public RiwayatFile(String namaFile) {
        this.namaFile = namaFile;
    }

    /**
     * Menambahkan satu baris ke akhir file tanpa menghapus isi lama.
     * Koma dan baris baru pada keterangan diganti spasi agar format CSV tidak rusak.
     *
     * @param waktu teks waktu kejadian
     * @param jenis jenis aktivitas
     * @param kategori kategori atau kode terkait
     * @param nominal jumlah uang
     * @param keterangan keterangan aktivitas
     */
    public void tulis(String waktu, String jenis, String kategori, double nominal, String keterangan) {
        String bersih = keterangan.replace(PEMISAH, " ").replace("\n", " ").trim();
        String baris = String.join(PEMISAH, waktu, jenis, kategori, String.valueOf(nominal), bersih);
        try (FileWriter penulis = new FileWriter(namaFile, true)) {
            penulis.write(baris + System.lineSeparator());
        } catch (IOException e) {
            System.out.println("Gagal menyimpan ke file: " + e.getMessage());
        }
    }

    /**
     * Membaca semua baris file. Baris kosong atau yang kolomnya kurang dilewati.
     *
     * @return daftar baris, tiap baris berupa array 5 kolom; kosong jika file belum ada
     */
    public ArrayList<String[]> bacaSemua() {
        ArrayList<String[]> hasil = new ArrayList<>();
        File fileBaca = new File(namaFile);
        if (!fileBaca.exists()) {
            return hasil;
        }
        try (Scanner pembaca = new Scanner(fileBaca)) {
            while (pembaca.hasNextLine()) {
                String baris = pembaca.nextLine().trim();
                String[] bagian = baris.split(PEMISAH, JUMLAH_KOLOM);
                if (!baris.isEmpty() && bagian.length == JUMLAH_KOLOM) {
                    hasil.add(bagian);
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("File riwayat tidak ditemukan.");
        }
        return hasil;
    }
}
