package com.mycompany.spendsmart.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * Pengelola utama data keuangan: riwayat transaksi, goals, dan batas harian.
 * Setiap perubahan langsung ditulis ke {@link RiwayatFile}.
 */
public class Dompet {

    private static final String JENIS_GOAL = "GOAL";
    private static final String JENIS_SETORAN_GOAL = "SETORAN_GOAL";
    private static final String JENIS_BATAS = "BATAS";
    private static final String KATEGORI_KOSONG = "-";
    private static final String KETERANGAN_BATAS = "Batas anggaran";
    private static final String AWALAN_ID_GOAL = "G";
    private static final double AMBANG_PERINGATAN = 0.8;
    private static final int[] MILESTONE_GOAL = {100, 90, 50};
    private static final int KOLOM_WAKTU = 0;
    private static final int KOLOM_JENIS = 1;
    private static final int KOLOM_KATEGORI = 2;
    private static final int KOLOM_NOMINAL = 3;
    private static final int KOLOM_KETERANGAN = 4;

    private final ArrayList<Goals> daftarGoals = new ArrayList<>();
    private final RiwayatFile file;
    private final ArrayList<Transaksi> riwayat = new ArrayList<>();
    private final HashMap<String, Double> batasAnggaran = new HashMap<>();

    /**
     * @param file penyimpanan riwayat yang dipakai
     */
    public Dompet(RiwayatFile file) {
        this.file = file;
    }

    /**
     * Membaca file riwayat dan membangun ulang data di memori.
     * Baris yang rusak dilewati.
     *
     * @return true jika file berisi data (aplikasi pernah dipakai)
     */
    public boolean muatDariFile() {
        ArrayList<String[]> data = file.bacaSemua();
        for (String[] baris : data) {
            try {
                terapkanBaris(baris);
            } catch (RuntimeException e) {
                System.out.println("Satu baris rusak di file dilewati.");
            }
        }
        return !data.isEmpty();
    }

    private void terapkanBaris(String[] baris) {
        String waktu = baris[KOLOM_WAKTU];
        String jenis = baris[KOLOM_JENIS];
        String kode = baris[KOLOM_KATEGORI];
        double nominal = Double.parseDouble(baris[KOLOM_NOMINAL]);
        String keterangan = baris[KOLOM_KETERANGAN];

        if (jenis.equals(JENIS_GOAL)) {
            terapkanGoal(kode, keterangan, nominal);
        } else if (jenis.equals(JENIS_SETORAN_GOAL)) {
            Goals g = cariGoal(kode);
            if (g != null) {
                g.tambahSetoran(waktu, nominal);
            }
        } else if (jenis.equals(JENIS_BATAS)) {
            batasAnggaran.put(kode, nominal);
        } else if (jenis.equals(Transaksi.JENIS_PEMASUKAN)) {
            riwayat.add(new Pemasukan(keterangan, nominal, Transaksi.bacaWaktu(waktu)));
        } else if (jenis.equals(Transaksi.JENIS_PENGELUARAN)) {
            riwayat.add(new Pengeluaran(keterangan, nominal, kode, Transaksi.bacaWaktu(waktu)));
        }
    }

    private void terapkanGoal(String id, String nama, double target) {
        Goals g = cariGoal(id);
        if (g == null) {
            daftarGoals.add(new Goals(id, nama, target));
        } else {
            g.setNama(nama);
            g.setTarget(target);
        }
    }

    private Goals cariGoal(String id) {
        for (Goals g : daftarGoals) {
            if (g.getId().equals(id)) {
                return g;
            }
        }
        return null;
    }

    /**
     * @return salinan daftar semua goal
     */
    public ArrayList<Goals> getDaftarGoals() {
        return new ArrayList<>(daftarGoals);
    }

    /**
     * Membuat goal baru dan menyimpannya ke file.
     *
     * @param nama nama goal
     * @param target nominal target, harus lebih dari 0
     * @return goal yang baru dibuat
     * @throws IllegalArgumentException jika target nol atau negatif
     */
    public Goals tambahGoal(String nama, double target) {
        periksaPositif(target, "Target goal");
        String id = AWALAN_ID_GOAL + System.currentTimeMillis() + "-" + daftarGoals.size();
        Goals g = new Goals(id, nama, target);
        daftarGoals.add(g);
        simpanGoal(g);
        return g;
    }

    /**
     * Mengubah nama dan target sebuah goal, lalu menyimpannya.
     *
     * @param g goal yang diubah
     * @param nama nama baru
     * @param target target baru, harus lebih dari 0
     * @throws IllegalArgumentException jika target nol atau negatif
     */
    public void ubahGoal(Goals g, String nama, double target) {
        periksaPositif(target, "Target goal");
        g.setNama(nama);
        g.setTarget(target);
        simpanGoal(g);
    }

    private void simpanGoal(Goals g) {
        file.tulis(Transaksi.waktuSekarangFile(), JENIS_GOAL, g.getId(), g.getTarget(), g.getNama());
    }

    /**
     * Menyetor dana ke sebuah goal. Setoran tidak mengubah saldo.
     *
     * @param g goal tujuan
     * @param nominal jumlah setoran, harus lebih dari 0
     * @return 100, 90, atau 50 jika setoran ini baru melewati batas progres tersebut, selain itu 0
     * @throws IllegalArgumentException jika nominal nol atau negatif
     */
    public int setorGoal(Goals g, double nominal) {
        periksaPositif(nominal, "Nominal setoran");
        double sebelum = g.hitungPersen();
        String waktu = Transaksi.waktuSekarangFile();
        g.tambahSetoran(waktu, nominal);
        double sesudah = g.hitungPersen();
        file.tulis(waktu, JENIS_SETORAN_GOAL, g.getId(), nominal, g.getNama());

        for (int milestone : MILESTONE_GOAL) {
            if (sebelum < milestone && sesudah >= milestone) {
                return milestone;
            }
        }
        return 0;
    }

    /**
     * @return jumlah dana terkumpul di semua goal
     */
    public double totalTerkumpulGoals() {
        double total = 0;
        for (Goals g : daftarGoals) {
            total = total + g.getTerkumpul();
        }
        return total;
    }

    /**
     * @return salinan seluruh riwayat transaksi, dari yang paling lama
     */
    public ArrayList<Transaksi> getRiwayat() {
        return new ArrayList<>(riwayat);
    }

    /**
     * Menghitung saldo: total pemasukan dikurangi total pengeluaran.
     *
     * @return saldo saat ini
     */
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

    /**
     * Mencatat pemasukan dan menyimpannya ke file.
     *
     * @param deskripsi keterangan pemasukan
     * @param nominal jumlah uang, harus lebih dari 0
     * @throws IllegalArgumentException jika nominal nol atau negatif
     */
    public void tambahPemasukan(String deskripsi, double nominal) {
        periksaPositif(nominal, "Nominal pemasukan");
        Pemasukan p = new Pemasukan(deskripsi, nominal);
        riwayat.add(p);
        file.tulis(p.getWaktuFile(), p.getJenis(), KATEGORI_KOSONG, p.getNominal(), p.getDeskripsi());
    }

    /**
     * Mencatat pengeluaran jika saldo mencukupi.
     *
     * @param deskripsi keterangan pengeluaran
     * @param nominal jumlah uang, harus lebih dari 0
     * @param kategori nama kategori
     * @return true jika tercatat, false jika saldo tidak cukup
     * @throws IllegalArgumentException jika nominal nol atau negatif
     */
    public boolean catatPengeluaran(String deskripsi, double nominal, String kategori) {
        periksaPositif(nominal, "Nominal pengeluaran");
        if (nominal > getSaldo()) {
            return false;
        }
        Pengeluaran p = new Pengeluaran(deskripsi, nominal, kategori);
        riwayat.add(p);
        file.tulis(p.getWaktuFile(), p.getJenis(), kategori, p.getNominal(), p.getDeskripsi());
        return true;
    }

    /**
     * Mengatur batas pengeluaran per hari untuk sebuah kategori.
     *
     * @param kategori nama kategori
     * @param batas batas per hari, harus lebih dari 0
     * @throws IllegalArgumentException jika batas nol atau negatif
     */
    public void setBatas(String kategori, double batas) {
        periksaPositif(batas, "Batas harian");
        batasAnggaran.put(kategori, batas);
        file.tulis(Transaksi.waktuSekarangFile(), JENIS_BATAS, kategori, batas, KETERANGAN_BATAS);
    }

    /**
     * @param kategori nama kategori
     * @return true jika kategori sudah punya batas harian
     */
    public boolean punyaBatas(String kategori) {
        return batasAnggaran.containsKey(kategori);
    }

    /**
     * @param kategori nama kategori
     * @return batas harian kategori, atau 0 jika belum diatur
     */
    public double getBatas(String kategori) {
        return batasAnggaran.getOrDefault(kategori, 0.0);
    }

    /**
     * @param kategori nama kategori
     * @return total pengeluaran kategori sepanjang waktu
     */
    public double totalPengeluaran(String kategori) {
        return jumlahkan(filterPengeluaran(kategori, ""));
    }

    /**
     * @param kategori nama kategori
     * @return total pengeluaran kategori pada hari ini saja
     */
    public double totalPengeluaranHariIni(String kategori) {
        return jumlahkan(filterPengeluaran(kategori, LocalDate.now().toString()));
    }

    /**
     * @param kategori nama kategori
     * @return daftar pengeluaran pada kategori tersebut, dari yang paling lama
     */
    public ArrayList<Pengeluaran> getPengeluaranKategori(String kategori) {
        return filterPengeluaran(kategori, "");
    }

    /**
     * Memeriksa pengeluaran hari ini terhadap batas harian kategori.
     *
     * @param kategori nama kategori
     * @return peringatan jika mencapai 80% atau melewati batas; teks kosong jika aman atau tanpa batas
     */
    public String cekBatas(String kategori) {
        if (!punyaBatas(kategori)) {
            return "";
        }
        double batas = getBatas(kategori);
        double total = totalPengeluaranHariIni(kategori);

        if (total > batas) {
            return "PERINGATAN: pengeluaran " + kategori + " hari ini (" + Transaksi.rupiah(total)
                    + ") sudah MELEWATI batas harian " + Transaksi.rupiah(batas) + "!";
        } else if (total >= batas * AMBANG_PERINGATAN) {
            return "Hati-hati: pengeluaran " + kategori + " hari ini sudah " + Transaksi.rupiah(total)
                    + " dari batas harian " + Transaksi.rupiah(batas) + ".";
        }
        return "";
    }

    private ArrayList<Pengeluaran> filterPengeluaran(String kategori, String awalanTanggal) {
        ArrayList<Pengeluaran> hasil = new ArrayList<>();
        for (Transaksi t : riwayat) {
            if (t instanceof Pengeluaran) {
                Pengeluaran p = (Pengeluaran) t;
                if (p.getKategori().equals(kategori) && p.getWaktuFile().startsWith(awalanTanggal)) {
                    hasil.add(p);
                }
            }
        }
        return hasil;
    }

    private double jumlahkan(List<Pengeluaran> daftar) {
        double total = 0;
        for (Pengeluaran p : daftar) {
            total = total + p.getNominal();
        }
        return total;
    }

    private void periksaPositif(double nilai, String namaNilai) {
        if (nilai <= 0) {
            throw new IllegalArgumentException(namaNilai + " harus lebih dari 0.");
        }
    }
}
