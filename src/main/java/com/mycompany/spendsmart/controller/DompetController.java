package com.mycompany.spendsmart.controller;

import com.mycompany.spendsmart.model.Dompet;
import com.mycompany.spendsmart.model.Goals;
import com.mycompany.spendsmart.model.Kategori;
import com.mycompany.spendsmart.model.Pengeluaran;
import com.mycompany.spendsmart.model.Transaksi;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Penghubung Model dan View: memvalidasi input teks lalu memanggil {@link Dompet}.
 * Kelas ini tidak bergantung pada JavaFX sehingga mudah diuji.
 * Semua kegagalan validasi dilaporkan lewat {@link IllegalArgumentException}.
 */
public class DompetController {

    /** Pilihan filter riwayat yang menampilkan semua transaksi. */
    public static final String FILTER_SEMUA = "Semua";

    private static final String DESKRIPSI_TABUNGAN = "Tabungan";
    private static final String DESKRIPSI_SALDO_AWAL = "Saldo awal";
    private static final String RIWAYAT_KOSONG = "Belum ada riwayat.";
    private static final String PENGELUARAN_KOSONG = "Belum ada pengeluaran.";
    private static final double PERSEN_PENUH = 100;

    private final Dompet dompet;

    /**
     * @param dompet model keuangan yang dikelola
     */
    public DompetController(Dompet dompet) {
        this.dompet = dompet;
    }

    // ---------- validasi input ----------

    private static double parseAngka(String teks) {
        if (teks == null || teks.isBlank()) {
            throw new IllegalArgumentException("Kolom angka tidak boleh kosong.");
        }
        double nilai;
        try {
            nilai = Double.parseDouble(teks.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Nominal harus berupa angka! Tulis tanpa titik atau koma (contoh: 25000).", e);
        }
        if (Double.isNaN(nilai) || Double.isInfinite(nilai)) {
            throw new IllegalArgumentException("Nominal harus berupa angka biasa.");
        }
        return nilai;
    }

    /**
     * Mengubah teks nominal menjadi angka yang valid.
     *
     * @param teks teks yang diketik pengguna
     * @return nominal bernilai lebih dari 0
     * @throws IllegalArgumentException jika kosong, bukan angka, atau tidak lebih dari 0
     */
    public static double parseNominal(String teks) {
        double nilai = parseAngka(teks);
        if (nilai <= 0) {
            throw new IllegalArgumentException("Nominal harus lebih dari 0!");
        }
        return nilai;
    }

    private static double parseSaldoAwal(String teks) {
        double nilai = parseAngka(teks);
        if (nilai < 0) {
            throw new IllegalArgumentException("Saldo awal tidak boleh negatif!");
        }
        return nilai;
    }

    private static String wajibIsi(String teks, String namaField) {
        if (teks == null || teks.isBlank()) {
            throw new IllegalArgumentException(namaField + " wajib diisi!");
        }
        return teks.trim();
    }

    // ---------- awal aplikasi ----------

    /**
     * Memuat data dari file.
     *
     * @return true jika aplikasi pernah dipakai (file berisi data)
     */
    public boolean muatData() {
        return dompet.muatDariFile();
    }

    /**
     * Menyimpan pengaturan awal: goal pertama dan saldo awal (jika lebih dari 0).
     *
     * @param saldoAwalTeks saldo awal, boleh 0
     * @param namaGoal nama target tabungan
     * @param targetTeks nominal target
     * @throws IllegalArgumentException jika ada input kosong atau tidak valid; tidak ada data yang disimpan
     */
    public void mulai(String saldoAwalTeks, String namaGoal, String targetTeks) {
        double saldoAwal = parseSaldoAwal(saldoAwalTeks);
        String nama = wajibIsi(namaGoal, "Nama target");
        double target = parseNominal(targetTeks);
        dompet.tambahGoal(nama, target);
        if (saldoAwal > 0) {
            dompet.tambahPemasukan(DESKRIPSI_SALDO_AWAL, saldoAwal);
        }
    }

    // ---------- transaksi ----------

    /**
     * @return nama tampilan semua kategori pengeluaran
     */
    public List<String> getDaftarKategori() {
        List<String> hasil = new ArrayList<>();
        for (int i = 0; i < Kategori.jumlah(); i++) {
            hasil.add(Kategori.getNama(i));
        }
        return hasil;
    }

    /**
     * @return saldo saat ini dalam format rupiah
     */
    public String getSaldoTeks() {
        return Transaksi.rupiah(dompet.getSaldo());
    }

    /**
     * Menambah tabungan (pemasukan). Keterangan kosong diganti "Tabungan".
     *
     * @param deskripsi keterangan, boleh kosong
     * @param nominalTeks nominal dalam bentuk teks
     * @return pesan sukses
     * @throws IllegalArgumentException jika nominal tidak valid
     */
    public String tambahTabungan(String deskripsi, String nominalTeks) {
        double nominal = parseNominal(nominalTeks);
        String keterangan = (deskripsi == null || deskripsi.isBlank()) ? DESKRIPSI_TABUNGAN : deskripsi.trim();
        dompet.tambahPemasukan(keterangan, nominal);
        return "Tabungan " + Transaksi.rupiah(nominal) + " berhasil ditambahkan.";
    }

    /**
     * Mencatat pengeluaran lalu memeriksa batas harian kategori.
     *
     * @param deskripsi keterangan pengeluaran
     * @param nominalTeks nominal dalam bentuk teks
     * @param kategori nama kategori
     * @return pesan sukses, atau peringatan jika mendekati/melewati batas harian
     * @throws IllegalArgumentException jika input tidak valid atau saldo tidak cukup
     */
    public HasilAksi catatPengeluaran(String deskripsi, String nominalTeks, String kategori) {
        String keterangan = wajibIsi(deskripsi, "Deskripsi");
        String kategoriBersih = wajibIsi(kategori, "Kategori");
        double nominal = parseNominal(nominalTeks);
        if (!dompet.catatPengeluaran(keterangan, nominal, kategoriBersih)) {
            throw new IllegalArgumentException("Saldo kamu hanya " + getSaldoTeks() + ".");
        }
        String peringatan = dompet.cekBatas(kategoriBersih);
        if (peringatan.isEmpty()) {
            return new HasilAksi("Pengeluaran " + Transaksi.rupiah(nominal) + " untuk "
                    + kategoriBersih + " tercatat.", false);
        }
        return new HasilAksi(peringatan, true);
    }

    /**
     * Mengatur batas pengeluaran harian sebuah kategori.
     *
     * @param kategori nama kategori
     * @param batasTeks batas dalam bentuk teks
     * @return pesan sukses, atau peringatan jika pengeluaran hari ini sudah mendekati batas
     * @throws IllegalArgumentException jika kategori kosong atau nominal tidak valid
     */
    public HasilAksi aturBatas(String kategori, String batasTeks) {
        String kategoriBersih = wajibIsi(kategori, "Kategori");
        double batas = parseNominal(batasTeks);
        dompet.setBatas(kategoriBersih, batas);
        String peringatan = dompet.cekBatas(kategoriBersih);
        if (peringatan.isEmpty()) {
            return new HasilAksi("Batas harian " + kategoriBersih + " diatur menjadi "
                    + Transaksi.rupiah(batas) + " per hari.", false);
        }
        return new HasilAksi(peringatan, true);
    }

    /**
     * @param filter "Semua" atau nama kategori; null dianggap "Semua"
     * @return teks riwayat (terbaru di atas), satu transaksi per baris
     */
    public String getRiwayatTeks(String filter) {
        List<String> baris = new ArrayList<>();
        if (filter == null || FILTER_SEMUA.equals(filter)) {
            for (Transaksi t : dompet.getRiwayat()) {
                baris.add(t.tampilkan());
            }
        } else {
            for (Pengeluaran p : dompet.getPengeluaranKategori(filter)) {
                baris.add(p.tampilkan());
            }
        }
        if (baris.isEmpty()) {
            return RIWAYAT_KOSONG;
        }
        Collections.reverse(baris);
        return String.join("\n", baris);
    }

    /**
     * @return ringkasan total pengeluaran per kategori, hari ini, batas, dan kategori terbesar
     */
    public String ringkasanPengeluaran() {
        StringBuilder teks = new StringBuilder();
        double totalSemua = 0;
        double terbesar = 0;
        String namaTerbesar = null;
        for (String nama : getDaftarKategori()) {
            double total = dompet.totalPengeluaran(nama);
            teks.append(barisKategori(nama, total));
            totalSemua = totalSemua + total;
            if (total > terbesar) {
                terbesar = total;
                namaTerbesar = nama;
            }
        }
        teks.append("\nTotal pengeluaran: ").append(Transaksi.rupiah(totalSemua)).append("\n");
        if (namaTerbesar == null) {
            teks.append(PENGELUARAN_KOSONG);
        } else {
            teks.append("Kategori terbesar: ").append(namaTerbesar).append(" (")
                    .append(String.format("%.0f", terbesar / totalSemua * PERSEN_PENUH))
                    .append("% dari total)");
        }
        return teks.toString();
    }

    private String barisKategori(String nama, double total) {
        StringBuilder baris = new StringBuilder();
        baris.append(nama).append(": ").append(Transaksi.rupiah(total));
        baris.append("   | hari ini ").append(Transaksi.rupiah(dompet.totalPengeluaranHariIni(nama)));
        if (dompet.punyaBatas(nama)) {
            baris.append(" / batas harian ").append(Transaksi.rupiah(dompet.getBatas(nama)));
        }
        return baris.append("\n").toString();
    }

    // ---------- goals ----------

    /**
     * @return nama semua goal, sesuai urutan
     */
    public List<String> getNamaGoals() {
        List<String> hasil = new ArrayList<>();
        for (Goals g : dompet.getDaftarGoals()) {
            hasil.add(g.getNama());
        }
        return hasil;
    }

    /**
     * Mengambil goal berdasarkan urutannya di daftar.
     *
     * @param indeks urutan goal, dimulai dari 0
     * @return goal yang dipilih
     * @throws IllegalArgumentException jika tidak ada goal pada indeks tersebut
     */
    public Goals getGoal(int indeks) {
        List<Goals> daftar = dompet.getDaftarGoals();
        if (indeks < 0 || indeks >= daftar.size()) {
            throw new IllegalArgumentException("Pilih goal terlebih dahulu.");
        }
        return daftar.get(indeks);
    }

    /**
     * @param indeks urutan goal
     * @return teks "Goals: nama (target Rp...)"
     * @throws IllegalArgumentException jika goal tidak ada
     */
    public String judulGoal(int indeks) {
        Goals g = getGoal(indeks);
        return "Goals: " + g.getNama() + " (target " + Transaksi.rupiah(g.getTarget()) + ")";
    }

    /**
     * @param indeks urutan goal
     * @return persentase pencapaian 0 sampai 100
     * @throws IllegalArgumentException jika goal tidak ada
     */
    public double persenGoal(int indeks) {
        return getGoal(indeks).hitungPersen();
    }

    /**
     * @param indeks urutan goal
     * @return teks progres dan sisa dana yang dibutuhkan
     * @throws IllegalArgumentException jika goal tidak ada
     */
    public String progresGoalTeks(int indeks) {
        Goals g = getGoal(indeks);
        return "Progres " + String.format("%.1f", g.hitungPersen()) + "%  |  Terkumpul "
                + Transaksi.rupiah(g.getTerkumpul()) + "  |  Sisa " + Transaksi.rupiah(g.hitungSisa());
    }

    /**
     * @param indeks urutan goal
     * @return kalimat motivasi
     * @throws IllegalArgumentException jika goal tidak ada
     */
    public String motivasiGoal(int indeks) {
        return getGoal(indeks).pesanMotivasi();
    }

    /**
     * Menyetor dana ke goal (tidak mengubah saldo).
     *
     * @param indeks urutan goal
     * @param nominalTeks jumlah setoran dalam bentuk teks
     * @return pesan sukses; berisi ucapan jika setoran melewati milestone 50%, 90%, atau 100%
     * @throws IllegalArgumentException jika goal belum dipilih atau nominal tidak valid
     */
    public String setorGoal(int indeks, String nominalTeks) {
        Goals g = getGoal(indeks);
        double nominal = parseNominal(nominalTeks);
        int milestone = dompet.setorGoal(g, nominal);
        String pesan = "Setoran " + Transaksi.rupiah(nominal) + " ke goal " + g.getNama() + " tersimpan.";
        if (milestone > 0) {
            pesan = pesan + "\n\nHebat! Goal sudah mencapai " + milestone + "%.";
        }
        return pesan;
    }
    /** @return total dana yang sudah disetor ke seluruh goal. */
    public String getTotalGoalsTeks() { return Transaksi.rupiah(dompet.totalTerkumpulGoals()); }

    /** @return total pengeluaran hari ini untuk seluruh kategori. */
    public String getPengeluaranHariIniTeks() {
        double total = 0;
        for (String kategori : getDaftarKategori()) total += dompet.totalPengeluaranHariIni(kategori);
        return Transaksi.rupiah(total);
    }

    /** @return aktivitas transaksi terbaru untuk dashboard. */
    public String getAktivitasTerakhir() {
        List<String> lines = new ArrayList<>();
        List<Transaksi> all = dompet.getRiwayat();
        for (int i = all.size() - 1; i >= 0 && lines.size() < 10; i--) lines.add(all.get(i).tampilkan());
        return lines.isEmpty() ? RIWAYAT_KOSONG : String.join("\n", lines);
    }

    /** Membuat goal baru dan menyimpannya.
     * @param nama nama goal
     * @param targetTeks target dalam rupiah
     * @throws IllegalArgumentException jika nama kosong atau target tidak valid
     */
    public void tambahGoal(String nama, String targetTeks) {
        dompet.tambahGoal(wajibIsi(nama, "Nama goal"), parseNominal(targetTeks));
    }

    /** Mengubah goal yang dipilih.
     * @param indeks indeks goal
     * @param nama nama baru
     * @param targetTeks target baru
     * @throws IllegalArgumentException jika goal tidak ditemukan atau input tidak valid
     */
    public void ubahGoal(int indeks, String nama, String targetTeks) {
        dompet.ubahGoal(getGoal(indeks), wajibIsi(nama, "Nama goal"), parseNominal(targetTeks));
    }

    /** Mengambil riwayat setoran goal untuk panel detail.
     * @param indeks indeks goal yang dipilih
     * @return daftar catatan setoran atau teks jika belum ada setoran
     * @throws IllegalArgumentException jika indeks goal tidak valid
     */
    public String riwayatSetoranGoal(int indeks) {
        List<String> catatan = getGoal(indeks).getCatatan();
        return catatan.isEmpty() ? "Belum ada setoran." : String.join("\n", catatan);
    }

    /** @return daftar baris tabel ringkasan: kategori, total, hari ini. */
    public List<String[]> getBarisRingkasan() {
        List<String[]> rows = new ArrayList<>();
        for (String kategori : getDaftarKategori()) rows.add(new String[]{kategori,
                Transaksi.rupiah(dompet.totalPengeluaran(kategori)),
                Transaksi.rupiah(dompet.totalPengeluaranHariIni(kategori))});
        return rows;
    }

    /** @return total pengeluaran seluruh kategori dalam teks. */
    public String getTotalPengeluaranTeks() {
        double total = 0;
        for (String kategori : getDaftarKategori()) total += dompet.totalPengeluaran(kategori);
        return Transaksi.rupiah(total);
    }

    /** @return kategori dengan pengeluaran terbesar. */
    public String getKategoriTerbesar() {
        double max = 0, total = 0; String terbesar = "Belum ada pengeluaran.";
        for (String kategori : getDaftarKategori()) {
            double value = dompet.totalPengeluaran(kategori); total += value;
            if (value > max) { max = value; terbesar = kategori; }
        }
        return max == 0 ? terbesar : "Kategori terbesar: " + terbesar + " (" + String.format("%.0f", max / total * 100) + "% dari total)";
    }

    /** @return status penggunaan batas harian setiap kategori. */
    public String getStatusBatas() {
        StringBuilder out = new StringBuilder("Kategori                 Hari ini              Batas harian          Status\n");
        for (String kategori : getDaftarKategori()) {
            String batas = dompet.punyaBatas(kategori) ? Transaksi.rupiah(dompet.getBatas(kategori)) : "-";
            String status = dompet.punyaBatas(kategori) ? dompet.cekBatas(kategori).isEmpty() ? "Aman" : dompet.cekBatas(kategori) : "Belum ada batas";
            out.append(String.format("%-22s %-20s %-20s %s%n", kategori,
                    Transaksi.rupiah(dompet.totalPengeluaranHariIni(kategori)), batas, status));
        }
        return out.toString();
    }

}
