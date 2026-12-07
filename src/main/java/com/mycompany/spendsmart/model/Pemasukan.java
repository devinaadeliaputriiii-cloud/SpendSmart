package com.mycompany.spendsmart.model;

import java.time.LocalDateTime;

/**
 * Subclass {@link Transaksi} untuk uang yang masuk ke saldo.
 */
public class Pemasukan extends Transaksi {

    /**
     * Membuat pemasukan baru dengan waktu saat ini.
     *
     * @param deskripsi keterangan pemasukan
     * @param nominal jumlah uang
     */
    public Pemasukan(String deskripsi, double nominal) {
        super(deskripsi, nominal);
    }

    /**
     * Membuat pemasukan dengan waktu tertentu.
     *
     * @param deskripsi keterangan pemasukan
     * @param nominal jumlah uang
     * @param waktu waktu terjadinya pemasukan
     */
    public Pemasukan(String deskripsi, double nominal, LocalDateTime waktu) {
        super(deskripsi, nominal, waktu);
    }

    /**
     * @return jenis transaksi, yaitu PEMASUKAN
     */
    @Override
    public String getJenis() {
        return JENIS_PEMASUKAN;
    }
}
