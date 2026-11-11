/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.spendsmart;

import java.util.ArrayList;
import java.util.HashMap;

public class Dompet {

    private Goals goals;
    private RiwayatFile file;
    private ArrayList<Transaksi> riwayat = new ArrayList<>();
    private HashMap<String, Double> batasAnggaran = new HashMap<>();

    public Dompet(RiwayatFile file) {
        this.file = file;
    }

    public boolean muatDariFile() {
        ArrayList<String[]> data = file.bacaSemua();
        for (String[] baris : data) {
            try {
                String waktu = baris[0];
                String jenis = baris[1];
                String kategori = baris[2];
                double nominal = Double.parseDouble(baris[3]);
                String keterangan = baris[4];

                if (jenis.equals("GOAL")) {
                    goals = new Goals(keterangan, nominal);
                } else if (jenis.equals("BATAS")) {
                    batasAnggaran.put(kategori, nominal);
                } else if (jenis.equals("PEMASUKAN")) {
                    riwayat.add(new Pemasukan(keterangan, nominal, Transaksi.bacaWaktu(waktu)));
                } else if (jenis.equals("PENGELUARAN")) {
                    riwayat.add(new Pengeluaran(keterangan, nominal, kategori, Transaksi.bacaWaktu(waktu)));
                }
            } catch (Exception e) {
                System.out.println("Satu baris rusak di file dilewati.");
            }
        }
        return goals != null;
    }

    public Goals getGoals() {
        return goals;
    }

    public void setGoals(Goals goals) {
        this.goals = goals;
        file.tulis(Transaksi.waktuSekarangFile(), "GOAL", "-", goals.getTarget(), goals.getNama());
    }

    public ArrayList<Transaksi> getRiwayat() {
        return new ArrayList<>(riwayat);
    }

    public double getSaldo() {
        double saldo = 0;
        for (Transaksi t : riwayat) {
            if (t instanceof Pemasukan) {
                saldo = saldo + t.getNominal();
            } else if (t instanceof Pengeluaran) {
                saldo = saldo - t.getNominal();
            }
        }
        return saldo;
    }

    public void tambahPemasukan(String deskripsi, double nominal) {
        Pemasukan p = new Pemasukan(deskripsi, nominal);
        riwayat.add(p);
        file.tulis(p.getWaktuFile(), "PEMASUKAN", "-", p.getNominal(), p.getDeskripsi());
    }

    public boolean catatPengeluaran(String deskripsi, double nominal, String kategori) {
        if (nominal > getSaldo()) {
            return false;
        }
        Pengeluaran p = new Pengeluaran(deskripsi, nominal, kategori);
        riwayat.add(p);
        file.tulis(p.getWaktuFile(), "PENGELUARAN", kategori, p.getNominal(), p.getDeskripsi());
        return true;
    }

    public void setBatas(String kategori, double batas) {
        batasAnggaran.put(kategori, batas);
        file.tulis(Transaksi.waktuSekarangFile(), "BATAS", kategori, batas, "Batas anggaran");
    }

    public boolean punyaBatas(String kategori) {
        return batasAnggaran.containsKey(kategori);
    }

    public double getBatas(String kategori) {
        if (batasAnggaran.containsKey(kategori)) {
            return batasAnggaran.get(kategori);
        }
        return 0;
    }

    public double totalPengeluaran(String kategori) {
        double total = 0;
        for (Transaksi t : riwayat) {
            if (t instanceof Pengeluaran) {
                Pengeluaran p = (Pengeluaran) t;
                if (p.getKategori().equals(kategori)) {
                    total = total + p.getNominal();
                }
            }
        }
        return total;
    }

    public ArrayList<Pengeluaran> getPengeluaranKategori(String kategori) {
        ArrayList<Pengeluaran> hasil = new ArrayList<>();
        for (Transaksi t : riwayat) {
            if (t instanceof Pengeluaran) {
                Pengeluaran p = (Pengeluaran) t;
                if (p.getKategori().equals(kategori)) {
                    hasil.add(p);
                }
            }
        }
        return hasil;
    }

    public String cekBatas(String kategori) {
        if (!punyaBatas(kategori)) {
            return "";
        }
        double batas = getBatas(kategori);
        double total = totalPengeluaran(kategori);

        if (total > batas) {
            return "PERINGATAN: pengeluaran " + kategori + " (" + Transaksi.rupiah(total)
                    + ") sudah MELEWATI batas " + Transaksi.rupiah(batas) + "!";
        } else if (total >= batas * 0.8) {
            return "Hati-hati: pengeluaran " + kategori + " sudah " + Transaksi.rupiah(total)
                    + " dari batas " + Transaksi.rupiah(batas) + ".";
        }
        return "";
    }
}