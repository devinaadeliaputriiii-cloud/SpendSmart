/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.spendsmart;

import java.time.LocalDateTime;

public class Pemasukan extends Transaksi {

    public Pemasukan(String deskripsi, double nominal) {
        super(deskripsi, nominal);
    }

    public Pemasukan(String deskripsi, double nominal, LocalDateTime waktu) {
        super(deskripsi, nominal, waktu);
    }

    @Override
    public String getJenis() {
        return "PEMASUKAN";
    }
}
