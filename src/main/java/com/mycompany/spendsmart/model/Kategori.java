package com.mycompany.spendsmart.model;

/**
 * Daftar kategori pengeluaran yang tersedia di SpendSmart.
 */
public enum Kategori {
    MAKANAN("Makanan"),
    TRANSPORTASI("Transportasi"),
    HIBURAN("Hiburan"),
    PENDIDIKAN("Pendidikan"),
    LAINNYA("Lainnya");

    private final String nama;

    Kategori(String nama) {
        this.nama = nama;
    }

    /**
     * Menghitung banyaknya kategori.
     *
     * @return jumlah kategori yang tersedia
     */
    public static int jumlah() {
        return values().length;
    }

    /**
     * Mengambil nama tampilan kategori berdasarkan urutannya.
     *
     * @param indeks urutan kategori, dimulai dari 0
     * @return nama tampilan kategori
     * @throws ArrayIndexOutOfBoundsException jika indeks di luar daftar kategori
     */
    public static String getNama(int indeks) {
        return values()[indeks].nama;
    }
}
