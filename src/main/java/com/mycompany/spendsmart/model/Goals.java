package com.mycompany.spendsmart.model;

import java.util.ArrayList;

/**
 * Target tabungan. Setiap goal punya dana sendiri yang terpisah dari saldo.
 */
public class Goals {

    private static final double PERSEN_PENUH = 100;
    private static final double PERSEN_HAMPIR = 75;
    private static final double PERSEN_SETENGAH = 50;
    private static final double PERSEN_AWAL = 25;

    private final String id;
    private String nama;
    private double target;
    private double terkumpul;
    private final ArrayList<String> catatan = new ArrayList<>();

    /**
     * Membuat goal baru dengan dana terkumpul 0.
     *
     * @param id kode unik goal
     * @param nama nama goal
     * @param target nominal target yang ingin dicapai
     */
    public Goals(String id, String nama, double target) {
        this.id = id;
        this.nama = nama;
        this.target = target;
    }

    /**
     * @return kode unik goal
     */
    public String getId() {
        return id;
    }

    /**
     * @return nama goal
     */
    public String getNama() {
        return nama;
    }

    /**
     * @param nama nama goal yang baru
     */
    public void setNama(String nama) {
        this.nama = nama;
    }

    /**
     * @return nominal target goal
     */
    public double getTarget() {
        return target;
    }

    /**
     * Mengubah target. Nilai nol atau negatif diabaikan.
     *
     * @param target target baru, harus lebih dari 0
     */
    public void setTarget(double target) {
        if (target > 0) {
            this.target = target;
        }
    }

    /**
     * @return total dana yang sudah terkumpul
     */
    public double getTerkumpul() {
        return terkumpul;
    }

    /**
     * @return salinan daftar catatan setoran, dari yang paling lama
     */
    public ArrayList<String> getCatatan() {
        return new ArrayList<>(catatan);
    }

    /**
     * Menambah dana goal dan mencatat setorannya.
     *
     * @param waktu teks waktu setoran
     * @param nominal jumlah setoran
     */
    public void tambahSetoran(String waktu, double nominal) {
        terkumpul = terkumpul + nominal;
        catatan.add(waktu + "   +" + Transaksi.rupiah(nominal));
    }

    /**
     * Menghitung persentase pencapaian, dibatasi antara 0 dan 100.
     *
     * @return persentase pencapaian
     */
    public double hitungPersen() {
        if (target <= 0) {
            return 0;
        }
        double persen = terkumpul / target * PERSEN_PENUH;
        return Math.max(0, Math.min(PERSEN_PENUH, persen));
    }

    /**
     * @return sisa dana yang masih dibutuhkan, minimal 0
     */
    public double hitungSisa() {
        return Math.max(0, target - terkumpul);
    }

    /**
     * Memilih kalimat motivasi berdasarkan persentase pencapaian.
     *
     * @return kalimat motivasi
     */
    public String pesanMotivasi() {
        double persen = hitungPersen();
        if (persen >= PERSEN_PENUH) {
            return "Selamat! Target tercapai, kamu hebat!";
        } else if (persen >= PERSEN_HAMPIR) {
            return "Sedikit lagi! Target sudah di depan mata.";
        } else if (persen >= PERSEN_SETENGAH) {
            return "Sudah lebih dari setengah jalan, terus semangat!";
        } else if (persen >= PERSEN_AWAL) {
            return "Awal yang bagus, pertahankan kebiasaan menabungmu!";
        }
        return "Setiap rupiah berarti, ayo mulai menabung!";
    }
}
