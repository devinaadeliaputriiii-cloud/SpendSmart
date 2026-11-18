package com.mycompany.spendsmart;

import java.util.ArrayList;

public class Goals {

    private String id;
    private String nama;
    private double target;
    private double terkumpul;
    private ArrayList<String> catatan = new ArrayList<>();

    public Goals(String id, String nama, double target) {
        this.id = id;
        this.nama = nama;
        this.target = target;
    }

    public String getId() {
        return id;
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

    public double getTerkumpul() {
        return terkumpul;
    }

    public ArrayList<String> getCatatan() {
        return new ArrayList<>(catatan);
    }

    // Dana goal ini hanya bertambah lewat setoran khusus goal (terpisah dari saldo)
    public void tambahSetoran(String waktu, double nominal) {
        terkumpul = terkumpul + nominal;
        catatan.add(waktu + "   +" + Transaksi.rupiah(nominal));
    }

    public double hitungPersen() {
        if (target <= 0) {
            return 0;
        }
        double persen = terkumpul / target * 100;
        if (persen > 100) {
            persen = 100;
        }
        if (persen < 0) {
            persen = 0;
        }
        return persen;
    }

    public double hitungSisa() {
        double sisa = target - terkumpul;
        if (sisa < 0) {
            sisa = 0;
        }
        return sisa;
    }

    public String pesanMotivasi() {
        double persen = hitungPersen();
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