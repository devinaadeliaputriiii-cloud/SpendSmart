package com.mycompany.spendsmart;

import java.util.ArrayList;
import java.util.Scanner;

public class App {

    static Scanner input = new Scanner(System.in);

    static double bacaAngka(String pesan, boolean bolehNol) {
        while (true) {
            System.out.print(pesan);
            try {
                double angka = Double.parseDouble(input.nextLine());
                if (angka > 0 || (bolehNol && angka == 0)) {
                    return angka;
                }
                System.out.println("Angka tidak valid, harus lebih dari 0.");
            } catch (NumberFormatException e) {
                System.out.println("Input harus berupa angka.");
            }
        }
    }

    static String pilihKategori() {
        while (true) {
            System.out.println("Pilih kategori:");
            for (int i = 0; i < kategori.jumlah(); i++) {
                System.out.println("  " + (i + 1) + ". " + kategori.getNama(i));
            }
            int nomor = (int) bacaAngka("Nomor kategori: ", false);
            if (nomor >= 1 && nomor <= kategori.jumlah()) {
                return kategori.getNama(nomor - 1);
            }
            System.out.println("Nomor tidak ada, coba lagi.");
        }
    }

    static void tampilkanProgres(Dompet dompet) {
        Goals goals = dompet.getGoals();
        double saldo = dompet.getSaldo();
        System.out.println("\n--- STATUS GOALS ---");
        System.out.println("Saldo   : " + Transaksi.rupiah(saldo));
        System.out.println("Goals   : " + goals.getNama() + " (target " + Transaksi.rupiah(goals.getTarget()) + ")");
        System.out.println("Progres : " + String.format("%.1f", goals.hitungPersen(saldo)) + "%");
        System.out.println("Sisa    : " + Transaksi.rupiah(goals.hitungSisa(saldo)));
        System.out.println("Motivasi: " + goals.pesanMotivasi(saldo));
    }

    static void tampilkanRiwayat(Dompet dompet) {
        ArrayList<Transaksi> semua = dompet.getRiwayat();
        if (semua.isEmpty()) {
            System.out.println("Belum ada riwayat.");
            return;
        }
        System.out.println("1. Semua riwayat");
        System.out.println("2. Per kategori pengeluaran");
        System.out.print("Pilih: ");
        String pilihan = input.nextLine();

        if (pilihan.equals("2")) {
            String kat = pilihKategori();
            ArrayList<Pengeluaran> hasil = dompet.getPengeluaranKategori(kat);
            System.out.println("\n--- RIWAYAT KATEGORI " + kat.toUpperCase() + " ---");
            if (hasil.isEmpty()) {
                System.out.println("Belum ada pengeluaran di kategori ini.");
            }
            for (int i = 0; i < hasil.size(); i++) {
                System.out.println((i + 1) + ". " + hasil.get(i).tampilkan());
            }
        } else {
            System.out.println("\n--- RIWAYAT TRANSAKSI ---");
            for (int i = 0; i < semua.size(); i++) {
                System.out.println((i + 1) + ". " + semua.get(i).tampilkan());
            }
        }
    }

    static void tampilkanRingkasan(Dompet dompet) {
        System.out.println("\n--- RINGKASAN PENGELUARAN ---");
        double totalSemua = 0;
        double terbesar = 0;
        int indeksTerbesar = -1;

        for (int i = 0; i < kategori.jumlah(); i++) {
            double total = dompet.totalPengeluaran(kategori.getNama(i));
            System.out.println(kategori.getNama(i) + ": " + Transaksi.rupiah(total));
            totalSemua = totalSemua + total;
            if (total > terbesar) {
                terbesar = total;
                indeksTerbesar = i;
            }
        }

        System.out.println("Total pengeluaran: " + Transaksi.rupiah(totalSemua));
        if (indeksTerbesar == -1) {
            System.out.println("Belum ada pengeluaran.");
        } else {
            double persen = terbesar / totalSemua * 100;
            System.out.println("Kategori terbesar: " + kategori.getNama(indeksTerbesar)
                    + " (" + String.format("%.0f", persen) + "% dari total)");
        }
    }

    public static void main(String[] args) {
        System.out.println("=== SELAMAT DATANG DI SPENDSMART ===");

        RiwayatFile file = new RiwayatFile("riwayat.csv");
        Dompet dompet = new Dompet(file);

        boolean dataLama = dompet.muatDariFile();
        if (dataLama) {
            System.out.println("Riwayat ditemukan. " + dompet.getRiwayat().size() + " transaksi berhasil dimuat.");
            tampilkanProgres(dompet);
        } else {
            double saldoAwal = bacaAngka("Masukkan saldo awal: Rp", true);
            System.out.print("Nama target tabungan (goals): ");
            String namaGoals = input.nextLine();
            double targetGoals = bacaAngka("Nominal target: Rp", false);

            dompet.setGoals(new Goals(namaGoals, targetGoals));
            if (saldoAwal > 0) {
                dompet.tambahPemasukan("Saldo awal", saldoAwal);
            }
        }

        boolean jalan = true;
        while (jalan) {
            System.out.println("\n--- MENU ---");
            System.out.println("1. Tambah tabungan");
            System.out.println("2. Catat pengeluaran");
            System.out.println("3. Lihat goals");
            System.out.println("4. Lihat riwayat");
            System.out.println("5. Atur batas anggaran");
            System.out.println("6. Ringkasan pengeluaran");
            System.out.println("7. Keluar");
            System.out.print("Pilih menu: ");
            String pilihan = input.nextLine();

            switch (pilihan) {
                case "1":
                    double setoran = bacaAngka("Nominal tabungan: Rp", false);
                    dompet.tambahPemasukan("Tabungan", setoran);
                    System.out.println("Berhasil menabung " + Transaksi.rupiah(setoran) + ".");
                    tampilkanProgres(dompet);
                    break;

                case "2":
                    System.out.print("Deskripsi pengeluaran: ");
                    String deskripsi = input.nextLine();
                    double nominal = bacaAngka("Nominal: Rp", false);
                    String kat = pilihKategori();

                    if (dompet.catatPengeluaran(deskripsi, nominal, kat)) {
                        System.out.println("Pengeluaran tercatat.");
                        String peringatan = dompet.cekBatas(kat);
                        if (!peringatan.isEmpty()) {
                            System.out.println(peringatan);
                        }
                        tampilkanProgres(dompet);
                    } else {
                        System.out.println("Saldo tidak cukup! Saldo kamu: "
                                + Transaksi.rupiah(dompet.getSaldo()));
                    }
                    break;

                case "3":
                    tampilkanProgres(dompet);
                    break;

                case "4":
                    tampilkanRiwayat(dompet);
                    break;

                case "5":
                    String katBatas = pilihKategori();
                    double batas = bacaAngka("Batas anggaran " + katBatas + ": Rp", false);
                    dompet.setBatas(katBatas, batas);
                    System.out.println("Batas " + katBatas + " diatur menjadi " + Transaksi.rupiah(batas) + ".");
                    break;

                case "6":
                    tampilkanRingkasan(dompet);
                    break;

                case "7":
                    System.out.println("Terima kasih sudah memakai SpendSmart!");
                    jalan = false;
                    break;

                default:
                    System.out.println("Pilihan tidak ada, coba lagi.");
            }
        }
    }
}