package com.mycompany.spendsmart;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;

public class Dompet {

    private ArrayList<Goals> daftarGoals = new ArrayList<>();
    private RiwayatFile file;
    private ArrayList<Transaksi> riwayat = new ArrayList<>();
    private HashMap<String, Double> batasAnggaran = new HashMap<>();

    public Dompet(RiwayatFile file) {
        this.file = file;
    }

    // Format baris file: waktu, jenis, kategori, nominal, keterangan
    //  GOAL         : kategori = id goal, nominal = target, keterangan = nama goal
    //                 (baris GOAL dengan id yang sama = perubahan nama/target)
    //  SETORAN_GOAL : kategori = id goal, nominal = jumlah setoran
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
                    Goals g = cariGoal(kategori);
                    if (g == null) {
                        daftarGoals.add(new Goals(kategori, keterangan, nominal));
                    } else {
                        g.setNama(keterangan);
                        g.setTarget(nominal);
                    }
                } else if (jenis.equals("SETORAN_GOAL")) {
                    Goals g = cariGoal(kategori);
                    if (g != null) {
                        g.tambahSetoran(waktu, nominal);
                    }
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
        return !data.isEmpty();
    }

    // ===== Goals (banyak) =====
    private Goals cariGoal(String id) {
        for (Goals g : daftarGoals) {
            if (g.getId().equals(id)) {
                return g;
            }
        }
        return null;
    }

    public ArrayList<Goals> getDaftarGoals() {
        return new ArrayList<>(daftarGoals);
    }

    public Goals tambahGoal(String nama, double target) {
        Goals g = new Goals("G" + System.currentTimeMillis(), nama, target);
        daftarGoals.add(g);
        file.tulis(Transaksi.waktuSekarangFile(), "GOAL", g.getId(), g.getTarget(), g.getNama());
        return g;
    }

    public void ubahGoal(Goals g, String nama, double target) {
        g.setNama(nama);
        g.setTarget(target);
        file.tulis(Transaksi.waktuSekarangFile(), "GOAL", g.getId(), g.getTarget(), g.getNama());
    }

    // Setoran khusus goal. TIDAK mengurangi / menambah saldo (uang goal terpisah).
    // Mengembalikan 100, 90, atau 50 jika setoran ini baru saja melewati batas progres tersebut, selain itu 0.
    public int setorGoal(Goals g, double nominal) {
        double sebelum = g.hitungPersen();
        String waktu = Transaksi.waktuSekarangFile();
        g.tambahSetoran(waktu, nominal);
        double sesudah = g.hitungPersen();
        file.tulis(waktu, "SETORAN_GOAL", g.getId(), nominal, g.getNama());

        if (sebelum < 100 && sesudah >= 100) {
            return 100;
        } else if (sebelum < 90 && sesudah >= 90) {
            return 90;
        } else if (sebelum < 50 && sesudah >= 50) {
            return 50;
        }
        return 0;
    }

    public double totalTerkumpulGoals() {
        double total = 0;
        for (Goals g : daftarGoals) {
            total = total + g.getTerkumpul();
        }
        return total;
    }

    // ===== Saldo, pemasukan, pengeluaran =====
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

    // ===== Batas anggaran (per hari) =====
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

    public double totalPengeluaranHariIni(String kategori) {
        String hariIni = LocalDate.now().toString();
        double total = 0;
        for (Transaksi t : riwayat) {
            if (t instanceof Pengeluaran) {
                Pengeluaran p = (Pengeluaran) t;
                if (p.getKategori().equals(kategori) && p.getWaktuFile().startsWith(hariIni)) {
                    total = total + p.getNominal();
                }
            }
        }
        return total;
    }

    public String cekBatas(String kategori) {
        if (!punyaBatas(kategori)) {
            return "";
        }
        double batas = getBatas(kategori);
        double total = totalPengeluaranHariIni(kategori);

        if (total > batas) {
            return "PERINGATAN: pengeluaran " + kategori + " hari ini (" + Transaksi.rupiah(total)
                    + ") sudah MELEWATI batas harian " + Transaksi.rupiah(batas) + "!";
        } else if (total >= batas * 0.8) {
            return "Hati-hati: pengeluaran " + kategori + " hari ini sudah " + Transaksi.rupiah(total)
                    + " dari batas harian " + Transaksi.rupiah(batas) + ".";
        }
        return "";
    }
}