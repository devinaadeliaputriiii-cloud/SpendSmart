package com.mycompany.spendsmart.controller;

/**
 * Hasil sebuah aksi pengguna yang siap ditampilkan oleh View.
 *
 * @param pesan teks yang ditampilkan kepada pengguna
 * @param peringatan true jika pesan berupa peringatan anggaran, false jika pesan sukses biasa
 */
public record HasilAksi(String pesan, boolean peringatan) {
}
