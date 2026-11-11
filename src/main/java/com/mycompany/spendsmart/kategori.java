/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Enum.java to edit this template
 */
package com.mycompany.spendsmart;


public enum kategori {
    MAKANAN("Makanan"),
    TRANSPORTASI("Transportasi"),
    HIBURAN("Hiburan"),
    PENDIDIKAN("Pendidikan"),
    LAINNYA("Lainnya");

    private final String nama;

    kategori(String nama) {
        this.nama = nama;
    }

    public String getNama() {
        return nama;
    }

    public static int jumlah() {
        return values().length;
    }

    public static String getNama(int indeks) {
        return values()[indeks].nama;
    }
}