/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.spendsmart;

public class Goals {

    private String nama;
    private double target;

    public Goals(String nama, double target) {
        this.nama = nama;
        this.target = target;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public double getTarget() {
        return target;
    }

    public void setTarget(double target) {
        if (target > 0) {
            this.target = target;
        }
    }

    public double hitungPersen(double saldo) {
        if (target <= 0) {
            return 0;
        }
        double persen = saldo / target * 100;
        if (persen > 100) {
            persen = 100;
        }
        if (persen < 0) {
            persen = 0;
        }
        return persen;
    }

    public double hitungSisa(double saldo) {
        double sisa = target - saldo;
        if (sisa < 0) {
            sisa = 0;
        }
        return sisa;
    }

    public String pesanMotivasi(double saldo) {
        double persen = hitungPersen(saldo);
        if (persen >= 100) {
            return "Selamat! Target tercapai, kamu hebat!";
        } else if (persen >= 75) {
            return "Sedikit lagi! Target sudah di depan mata.";
        } else if (persen >= 50) {
            return "Sudah lebih dari setengah jalan, terus semangat!";
        } else if (persen >= 25) {
            return "Awal yang bagus, pertahankan kebiasaan menabungmu!";
        } else {
            return "Setiap rupiah berarti, ayo mulai menabung!";
        }
    }
}