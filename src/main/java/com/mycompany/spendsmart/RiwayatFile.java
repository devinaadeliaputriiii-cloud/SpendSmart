/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.spendsmart;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;

public class RiwayatFile {

    private String namaFile;

    public RiwayatFile(String namaFile) {
        this.namaFile = namaFile;
    }

    public String getNamaFile() {
        return namaFile;
    }

    public void tulis(String waktu, String jenis, String kategori, double nominal, String keterangan) {
        String bersih = keterangan.replace(",", " ").replace("\n", " ").trim();
        String baris = waktu + "," + jenis + "," + kategori + "," + nominal + "," + bersih;
        try {
            FileWriter pipaTulis = new FileWriter(namaFile, true);
            pipaTulis.write(baris + System.lineSeparator());
            pipaTulis.close();
        } catch (IOException e) {
            System.out.println("Gagal menyimpan ke file: " + e.getMessage());
        }
    }

    public ArrayList<String[]> bacaSemua() {
        ArrayList<String[]> hasil = new ArrayList<>();
        File fileYangDibaca = new File(namaFile);
        if (!fileYangDibaca.exists()) {
            return hasil;
        }
        try {
            Scanner mesinBaca = new Scanner(fileYangDibaca);
            while (mesinBaca.hasNextLine()) {
                String baris = mesinBaca.nextLine().trim();
                if (baris.isEmpty()) {
                    continue;
                }
                String[] bagian = baris.split(",", 5);
                if (bagian.length == 5) {
                    hasil.add(bagian);
                }
            }
            mesinBaca.close();
        } catch (FileNotFoundException e) {
            System.out.println("File riwayat tidak ditemukan.");
        }
        return hasil;
    }
}