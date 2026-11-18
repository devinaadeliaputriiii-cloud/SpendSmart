package com.mycompany.spendsmart;

import java.util.ArrayList;
import java.util.Random;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class App extends Application {

    // ===== Palet warna: netral hangat + hijau teal tua, aksen emas redup =====
    private static final String BG = "#F4F1EC";
    private static final String PRIMARY = "#2F5D62";
    private static final String PRIMARY_DARK = "#244A4E";
    private static final String ACCENT = "#B08D57";
    private static final String TEXT = "#2B2F33";
    private static final String MUTED = "#7A7F85";
    private static final String BORDER = "#E3DED5";

    private static final String[] QUOTE_50 = {
        "Separuh jalan sudah kamu lewati. Yang tersisa hanyalah konsistensi.",
        "Setengah perjalanan selesai. Langkah kecil yang rutin selalu sampai tujuan.",
        "Kamu sudah sejauh ini karena disiplin. Teruskan, sisanya lebih ringan dari yang kamu kira."
    };
    private static final String[] QUOTE_90 = {
        "Garis akhir sudah terlihat. Jangan kendur sekarang.",
        "Tinggal sedikit lagi. Bertahan sebentar, hasilnya akan terasa sepadan.",
        "Sembilan puluh persen sudah di tangan. Tuntaskan dengan tenang."
    };
    private static final String[] QUOTE_100 = {
        "Target tercapai. Kerja kerasmu hari ini adalah ketenangan di masa depan.",
        "Selesai dengan baik. Disiplin kecil yang kamu jaga sudah membuahkan hasil.",
        "Selamat, goal ini resmi tercapai. Rayakan sewajarnya, lalu tentukan tujuan berikutnya."
    };

    private Dompet dompet;
    private Stage stage;
    private final Random acak = new Random();
    private boolean sedangRefresh = false;

    // Beranda
    private final Label lblSaldo = new Label();
    private final Label lblGoalTotal = new Label();
    private final Label lblHariIni = new Label();
    private final TextArea areaAktivitas = new TextArea();

    // Goals
    private final ListView<Goals> listGoals = new ListView<>();
    private final Label lblGoalNama = new Label();
    private final ProgressBar pbGoal = new ProgressBar(0);
    private final Label lblGoalPersen = new Label();
    private final Label lblGoalAngka = new Label();
    private final Label lblGoalMotivasi = new Label();
    private final TextArea areaCatatanGoal = new TextArea();
    private final TextField tfSetor = new TextField();
    private final TextField tfUbahNama = new TextField();
    private final TextField tfUbahTarget = new TextField();

    // Lainnya
    private final TextArea areaRiwayat = new TextArea();
    private final TextArea areaBatas = new TextArea();
    private final TextArea areaRingkasan = new TextArea();
    private final ComboBox<String> cbFilter = new ComboBox<>();

    @Override
    public void start(Stage stage) {
        this.stage = stage;
        stage.setTitle("SpendSmart - Smart Saving and Expense Tracker");

        RiwayatFile file = new RiwayatFile("riwayat.csv");
        dompet = new Dompet(file);

        if (dompet.muatDariFile()) {
            tampilkanMenuUtama();
        } else {
            tampilkanSetup();
        }
        stage.show();
    }

    // =====================================================
    // HELPER TAMPILAN
    // =====================================================
    private Label teks(String isi, int ukuran, String warna, boolean tebal) {
        Label l = new Label(isi);
        l.setWrapText(true);
        l.setStyle("-fx-font-size: " + ukuran + "px; -fx-text-fill: " + warna + ";"
                + (tebal ? " -fx-font-weight: bold;" : ""));
        return l;
    }

    private Button tombol(String isi) {
        Button b = new Button(isi);
        String normal = "-fx-background-color: " + PRIMARY + "; -fx-text-fill: white; -fx-font-size: 13px;"
                + " -fx-background-radius: 8; -fx-padding: 9 20; -fx-cursor: hand;";
        String hover = normal.replace(PRIMARY, PRIMARY_DARK);
        b.setStyle(normal);
        b.setOnMouseEntered(e -> b.setStyle(hover));
        b.setOnMouseExited(e -> b.setStyle(normal));
        return b;
    }

    private Button tombolSekunder(String isi) {
        Button b = new Button(isi);
        String normal = "-fx-background-color: transparent; -fx-text-fill: " + PRIMARY + "; -fx-font-size: 13px;"
                + " -fx-border-color: " + PRIMARY + "; -fx-border-radius: 8; -fx-background-radius: 8;"
                + " -fx-padding: 8 18; -fx-cursor: hand;";
        String hover = "-fx-background-color: rgba(47,93,98,0.08); -fx-text-fill: " + PRIMARY
                + "; -fx-font-size: 13px; -fx-border-color: " + PRIMARY
                + "; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 8 18; -fx-cursor: hand;";
        b.setStyle(normal);
        b.setOnMouseEntered(e -> b.setStyle(hover));
        b.setOnMouseExited(e -> b.setStyle(normal));
        return b;
    }

    private TextField isian(String prompt) {
        TextField tf = new TextField();
        gayaIsian(tf, prompt);
        return tf;
    }

    private void gayaIsian(TextField tf, String prompt) {
        tf.setPromptText(prompt);
        tf.setStyle("-fx-background-color: white; -fx-background-radius: 8; -fx-border-color: " + BORDER
                + "; -fx-border-radius: 8; -fx-padding: 8 10; -fx-font-size: 13px;");
    }

    private void gayaArea(TextArea area, double tinggi) {
        area.setEditable(false);
        area.setWrapText(true);
        area.setPrefHeight(tinggi);
        area.setStyle("-fx-control-inner-background: white; -fx-background-color: white;"
                + " -fx-background-radius: 10; -fx-border-color: " + BORDER
                + "; -fx-border-radius: 10; -fx-font-size: 13px; -fx-text-fill: " + TEXT + ";");
    }

    private void gayaCombo(ComboBox<String> cb) {
        cb.setStyle("-fx-background-color: white; -fx-background-radius: 8; -fx-border-color: " + BORDER
                + "; -fx-border-radius: 8; -fx-font-size: 13px;");
    }

    private VBox kartu(Node... isi) {
        VBox k = new VBox(12, isi);
        k.setPadding(new Insets(18));
        k.setStyle("-fx-background-color: white; -fx-background-radius: 12; -fx-border-color: " + BORDER
                + "; -fx-border-radius: 12; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.06), 8, 0, 0, 2);");
        return k;
    }

    private VBox kartuStat(String judul, Label nilai) {
        nilai.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: " + PRIMARY + ";");
        VBox k = kartu(teks(judul, 12, MUTED, false), nilai);
        HBox.setHgrow(k, Priority.ALWAYS);
        k.setMaxWidth(Double.MAX_VALUE);
        return k;
    }

    private VBox halaman(String judul, String sub, Node... isi) {
        VBox v = new VBox(16);
        v.setPadding(new Insets(28));
        v.getChildren().add(teks(judul, 26, TEXT, true));
        v.getChildren().add(teks(sub, 13, MUTED, false));
        v.getChildren().addAll(isi);
        return v;
    }

    private GridPane grid() {
        GridPane g = new GridPane();
        g.setHgap(14);
        g.setVgap(12);
        return g;
    }

    private ScrollPane bungkus(Node isi) {
        ScrollPane sp = new ScrollPane(isi);
        sp.setFitToWidth(true);
        sp.setStyle("-fx-background: " + BG + "; -fx-background-color: transparent;");
        return sp;
    }

    private void alert(Alert.AlertType tipe, String judul, String pesan) {
        Alert a = new Alert(tipe);
        a.setTitle(judul);
        a.setHeaderText(null);
        a.setContentText(pesan);
        a.getDialogPane().setStyle("-fx-background-color: " + BG + "; -fx-font-size: 13px;");
        a.showAndWait();
    }

    // Popup quote saat progres goal melewati 50%, 90%, atau 100%
    private void tampilkanQuote(Goals g, int milestone) {
        String[] daftar = (milestone == 100) ? QUOTE_100 : (milestone == 90) ? QUOTE_90 : QUOTE_50;
        String quote = daftar[acak.nextInt(daftar.length)];

        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle("Pencapaian");
        a.setHeaderText("Goal \"" + g.getNama() + "\" mencapai " + milestone + "%");
        a.setContentText("\"" + quote + "\"\n\nTerkumpul " + Transaksi.rupiah(g.getTerkumpul())
                + " dari " + Transaksi.rupiah(g.getTarget()));
        a.getDialogPane().setStyle("-fx-background-color: " + BG + "; -fx-font-size: 14px;");
        a.showAndWait();
    }

    // =====================================================
    // HELPER INPUT
    // =====================================================
    private double ambilNominal(TextField field, String namaKolom, boolean bolehNol) {
        String isi = field.getText().trim();
        if (isi.isEmpty()) {
            throw new IllegalArgumentException(namaKolom + " belum diisi.");
        }
        double angka;
        try {
            angka = Double.parseDouble(isi);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(namaKolom + " harus berupa angka (tanpa titik pemisah ribuan).");
        }
        if (Double.isNaN(angka) || Double.isInfinite(angka)) {
            throw new IllegalArgumentException(namaKolom + " tidak valid.");
        }
        if (angka < 0 || (angka == 0 && !bolehNol)) {
            throw new IllegalArgumentException(namaKolom + " harus lebih dari 0.");
        }
        return angka;
    }

    private String ambilTeks(TextField field, String namaKolom) {
        String isi = field.getText().trim();
        if (isi.isEmpty()) {
            throw new IllegalArgumentException(namaKolom + " belum diisi.");
        }
        return isi.replace(",", " ").replace(";", " ").replace("|", " ");
    }

    private ComboBox<String> buatComboKategori() {
        ComboBox<String> cb = new ComboBox<>();
        for (int i = 0; i < kategori.jumlah(); i++) {
            cb.getItems().add(kategori.getNama(i));
        }
        cb.setPromptText("Pilih kategori");
        gayaCombo(cb);
        return cb;
    }

    // =====================================================
    // LAYAR SETUP (pertama kali dipakai)
    // =====================================================
    private void tampilkanSetup() {
        TextField tfSaldo = isian("contoh: 1000000 (boleh 0)");
        TextField tfNamaGoal = isian("contoh: Beli Laptop (boleh dikosongkan)");
        TextField tfTarget = isian("contoh: 5000000");

        GridPane form = grid();
        form.add(teks("Saldo awal (Rp)", 13, MUTED, false), 0, 0);
        form.add(tfSaldo, 1, 0);
        form.add(teks("Goal pertama", 13, MUTED, false), 0, 1);
        form.add(tfNamaGoal, 1, 1);
        form.add(teks("Target goal (Rp)", 13, MUTED, false), 0, 2);
        form.add(tfTarget, 1, 2);
        GridPane.setHgrow(tfSaldo, Priority.ALWAYS);

        Button btn = tombol("Mulai");
        btn.setOnAction(e -> {
            try {
                double saldoAwal = ambilNominal(tfSaldo, "Saldo awal", true);
                boolean adaGoal = !tfNamaGoal.getText().trim().isEmpty() || !tfTarget.getText().trim().isEmpty();
                String namaGoal = null;
                double target = 0;
                if (adaGoal) {
                    namaGoal = ambilTeks(tfNamaGoal, "Nama goal");
                    target = ambilNominal(tfTarget, "Target goal", false);
                }
                if (saldoAwal > 0) {
                    dompet.tambahPemasukan("Saldo awal", saldoAwal);
                }
                if (adaGoal) {
                    dompet.tambahGoal(namaGoal, target);
                }
                tampilkanMenuUtama();
            } catch (IllegalArgumentException ex) {
                alert(Alert.AlertType.WARNING, "Input tidak valid", ex.getMessage());
            }
        });

        VBox k = kartu(
                teks("Selamat datang di SpendSmart", 22, TEXT, true),
                teks("Atur saldo awal dan, jika mau, goal pertamamu. Goal lain bisa ditambah kapan saja.", 13, MUTED, false),
                form, btn);
        k.setMaxWidth(500);
        k.setPadding(new Insets(28));

        StackPane root = new StackPane(k);
        root.setPadding(new Insets(30));
        root.setStyle("-fx-background-color: " + BG + ";");
        stage.setScene(new Scene(root, 640, 420));
    }

    // =====================================================
    // LAYAR UTAMA: sidebar + halaman
    // =====================================================
    private void tampilkanMenuUtama() {
        String[] namaMenu = {"Beranda", "Pemasukan", "Pengeluaran", "Goals", "Riwayat", "Batas Harian", "Ringkasan"};
        Node[] isiHalaman = {
            bungkus(halamanBeranda()),
            bungkus(halamanPemasukan()),
            bungkus(halamanPengeluaran()),
            bungkus(halamanGoals()),
            bungkus(halamanRiwayat()),
            bungkus(halamanBatas()),
            bungkus(halamanRingkasan())
        };

        StackPane tumpukan = new StackPane(isiHalaman);

        VBox sidebar = new VBox(6);
        sidebar.setPadding(new Insets(26, 14, 24, 14));
        sidebar.setPrefWidth(210);
        sidebar.setStyle("-fx-background-color: " + PRIMARY + ";");
        Label logo = new Label("SpendSmart");
        logo.setStyle("-fx-text-fill: white; -fx-font-size: 22px; -fx-font-weight: bold;");
        Label tagline = new Label("Smart Saving & Expense Tracker");
        tagline.setWrapText(true);
        tagline.setStyle("-fx-text-fill: #CFE0E0; -fx-font-size: 11px;");
        Region garis = new Region();
        garis.setPrefHeight(1);
        garis.setMinHeight(1);
        garis.setStyle("-fx-background-color: " + ACCENT + ";");
        VBox.setMargin(garis, new Insets(12, 0, 12, 0));
        sidebar.getChildren().addAll(logo, tagline, garis);

        ToggleGroup grup = new ToggleGroup();
        ToggleButton[] tombolNav = new ToggleButton[namaMenu.length];
        for (int i = 0; i < namaMenu.length; i++) {
            final int indeks = i;
            ToggleButton tb = new ToggleButton(namaMenu[i]);
            tb.setToggleGroup(grup);
            tb.setMaxWidth(Double.MAX_VALUE);
            tb.setAlignment(Pos.CENTER_LEFT);
            gayaNav(tb, false);
            tb.selectedProperty().addListener((obs, lama, baru) -> {
                gayaNav(tb, baru);
                if (baru) {
                    for (int j = 0; j < isiHalaman.length; j++) {
                        isiHalaman[j].setVisible(j == indeks);
                        isiHalaman[j].setManaged(j == indeks);
                    }
                }
            });
            tombolNav[i] = tb;
            sidebar.getChildren().add(tb);
        }
        grup.selectedToggleProperty().addListener((obs, lama, baru) -> {
            if (baru == null && lama != null) {
                lama.setSelected(true);
            }
        });
        tombolNav[0].setSelected(true);

        BorderPane root = new BorderPane();
        root.setLeft(sidebar);
        root.setCenter(tumpukan);
        root.setStyle("-fx-background-color: " + BG + ";");

        stage.setScene(new Scene(root, 1060, 700));
        refresh();
    }

    private void gayaNav(ToggleButton b, boolean aktif) {
        b.setStyle("-fx-background-color: " + (aktif ? "rgba(255,255,255,0.16)" : "transparent")
                + "; -fx-text-fill: " + (aktif ? "white" : "#CFE0E0")
                + "; -fx-font-size: 14px; -fx-padding: 11 14; -fx-background-radius: 8; -fx-cursor: hand;");
    }

    // ---------- Beranda ----------
    private VBox halamanBeranda() {
        HBox stat = new HBox(16,
                kartuStat("Saldo (dana bebas)", lblSaldo),
                kartuStat("Terkumpul di semua goals", lblGoalTotal),
                kartuStat("Pengeluaran hari ini", lblHariIni));
        gayaArea(areaAktivitas, 320);
        VBox aktivitas = kartu(teks("Aktivitas terakhir", 15, TEXT, true), areaAktivitas);
        return halaman("Beranda", "Ringkasan keuanganmu saat ini.", stat, aktivitas);
    }

    // ---------- Pemasukan ----------
    private VBox halamanPemasukan() {
        TextField tfDeskripsi = isian("contoh: Uang saku (boleh dikosongkan)");
        TextField tfNominal = isian("contoh: 500000");
        Button btn = tombol("Tambah Pemasukan");

        GridPane form = grid();
        form.add(teks("Keterangan", 13, MUTED, false), 0, 0);
        form.add(tfDeskripsi, 1, 0);
        form.add(teks("Nominal (Rp)", 13, MUTED, false), 0, 1);
        form.add(tfNominal, 1, 1);
        GridPane.setHgrow(tfDeskripsi, Priority.ALWAYS);

        btn.setOnAction(e -> {
            try {
                double nominal = ambilNominal(tfNominal, "Nominal pemasukan", false);
                String ket = tfDeskripsi.getText().trim().isEmpty() ? "Pemasukan" : ambilTeks(tfDeskripsi, "Keterangan");
                dompet.tambahPemasukan(ket, nominal);
                tfDeskripsi.clear();
                tfNominal.clear();
                refresh();
                alert(Alert.AlertType.INFORMATION, "Berhasil",
                        "Pemasukan " + Transaksi.rupiah(nominal) + " ditambahkan.\nSaldo sekarang "
                        + Transaksi.rupiah(dompet.getSaldo()));
            } catch (IllegalArgumentException ex) {
                alert(Alert.AlertType.WARNING, "Input tidak valid", ex.getMessage());
            }
        });

        VBox k = kartu(form, btn);
        k.setMaxWidth(640);
        return halaman("Pemasukan", "Pemasukan masuk ke saldo. Dana untuk goals diisi terpisah di menu Goals.", k);
    }

    // ---------- Pengeluaran ----------
    private VBox halamanPengeluaran() {
        TextField tfDeskripsi = isian("contoh: Makan siang");
        TextField tfNominal = isian("contoh: 25000");
        ComboBox<String> cbKat = buatComboKategori();
        Button btn = tombol("Catat Pengeluaran");

        GridPane form = grid();
        form.add(teks("Deskripsi", 13, MUTED, false), 0, 0);
        form.add(tfDeskripsi, 1, 0);
        form.add(teks("Nominal (Rp)", 13, MUTED, false), 0, 1);
        form.add(tfNominal, 1, 1);
        form.add(teks("Kategori", 13, MUTED, false), 0, 2);
        form.add(cbKat, 1, 2);
        GridPane.setHgrow(tfDeskripsi, Priority.ALWAYS);

        btn.setOnAction(e -> {
            try {
                String deskripsi = ambilTeks(tfDeskripsi, "Deskripsi");
                double nominal = ambilNominal(tfNominal, "Nominal", false);
                String pilihan = cbKat.getValue();
                if (pilihan == null) {
                    throw new IllegalArgumentException("Kategori belum dipilih.");
                }
                if (dompet.catatPengeluaran(deskripsi, nominal, pilihan)) {
                    tfDeskripsi.clear();
                    tfNominal.clear();
                    cbKat.setValue(null);
                    refresh();
                    alert(Alert.AlertType.INFORMATION, "Berhasil",
                            "Pengeluaran tercatat.\nSaldo sekarang " + Transaksi.rupiah(dompet.getSaldo()));
                    String peringatan = dompet.cekBatas(pilihan);
                    if (!peringatan.isEmpty()) {
                        alert(Alert.AlertType.WARNING, "Batas harian", peringatan);
                    }
                } else {
                    alert(Alert.AlertType.WARNING, "Saldo tidak cukup",
                            "Saldo tidak cukup! Saldo kamu: " + Transaksi.rupiah(dompet.getSaldo()));
                }
            } catch (IllegalArgumentException ex) {
                alert(Alert.AlertType.WARNING, "Input tidak valid", ex.getMessage());
            }
        });

        VBox k = kartu(form, btn);
        k.setMaxWidth(640);
        return halaman("Pengeluaran", "Catat pengeluaran harian beserta kategorinya.", k);
    }

    // ---------- Goals (banyak) ----------
    private VBox halamanGoals() {
        // Form goal baru
        TextField tfNama = isian("Nama goal, contoh: Beli Laptop");
        TextField tfTarget = isian("Target (Rp)");
        Button btnTambah = tombol("Tambah Goal");
        HBox formBaru = new HBox(10, tfNama, tfTarget, btnTambah);
        HBox.setHgrow(tfNama, Priority.ALWAYS);
        btnTambah.setOnAction(e -> {
            try {
                String nama = ambilTeks(tfNama, "Nama goal");
                double target = ambilNominal(tfTarget, "Target goal", false);
                dompet.tambahGoal(nama, target);
                tfNama.clear();
                tfTarget.clear();
                refresh();
                listGoals.getSelectionModel().selectLast();
            } catch (IllegalArgumentException ex) {
                alert(Alert.AlertType.WARNING, "Input tidak valid", ex.getMessage());
            }
        });
        VBox kartuBaru = kartu(teks("Buat goal baru", 15, TEXT, true), formBaru);

        // Daftar goals
        listGoals.setPrefWidth(270);
        listGoals.setMinWidth(270);
        listGoals.setPrefHeight(470);
        listGoals.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-border-color: " + BORDER
                + "; -fx-border-radius: 10;");
        listGoals.setPlaceholder(teks("Belum ada goal.\nBuat satu di atas.", 13, MUTED, false));
        listGoals.setCellFactory(lv -> new ListCell<Goals>() {
            @Override
            protected void updateItem(Goals g, boolean kosong) {
                super.updateItem(g, kosong);
                if (kosong || g == null) {
                    setText(null);
                } else {
                    setText(g.getNama() + "   " + String.format("%.0f", g.hitungPersen()) + "%");
                }
            }
        });
        listGoals.getSelectionModel().selectedItemProperty().addListener((obs, lama, baru) -> {
            if (!sedangRefresh) {
                tampilDetailGoal(true);
            }
        });

        // Panel detail
        lblGoalNama.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: " + TEXT + ";");
        lblGoalPersen.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + ACCENT + ";");
        lblGoalAngka.setStyle("-fx-font-size: 13px; -fx-text-fill: " + TEXT + ";");
        lblGoalAngka.setWrapText(true);
        lblGoalMotivasi.setStyle("-fx-font-size: 13px; -fx-text-fill: " + MUTED + "; -fx-font-style: italic;");
        lblGoalMotivasi.setWrapText(true);
        pbGoal.setMaxWidth(Double.MAX_VALUE);
        pbGoal.setPrefHeight(14);
        pbGoal.setStyle("-fx-accent: " + PRIMARY + ";");

        gayaIsian(tfSetor, "Nominal setoran ke goal ini (Rp)");
        Button btnSetor = tombol("Setor ke Goal");
        HBox.setHgrow(tfSetor, Priority.ALWAYS);
        btnSetor.setOnAction(e -> {
            try {
                Goals g = listGoals.getSelectionModel().getSelectedItem();
                if (g == null) {
                    throw new IllegalArgumentException("Pilih goal terlebih dahulu.");
                }
                double nominal = ambilNominal(tfSetor, "Nominal setoran", false);
                int milestone = dompet.setorGoal(g, nominal);
                tfSetor.clear();
                refresh();
                if (milestone > 0) {
                    tampilkanQuote(g, milestone);
                } else {
                    alert(Alert.AlertType.INFORMATION, "Berhasil",
                            "Setoran " + Transaksi.rupiah(nominal) + " masuk ke goal \"" + g.getNama() + "\".");
                }
            } catch (IllegalArgumentException ex) {
                alert(Alert.AlertType.WARNING, "Input tidak valid", ex.getMessage());
            }
        });

        gayaArea(areaCatatanGoal, 110);

        gayaIsian(tfUbahNama, "Nama goal");
        gayaIsian(tfUbahTarget, "Target (Rp)");
        Button btnUbah = tombolSekunder("Simpan Perubahan");
        HBox.setHgrow(tfUbahNama, Priority.ALWAYS);
        btnUbah.setOnAction(e -> {
            try {
                Goals g = listGoals.getSelectionModel().getSelectedItem();
                if (g == null) {
                    throw new IllegalArgumentException("Pilih goal terlebih dahulu.");
                }
                String nama = ambilTeks(tfUbahNama, "Nama goal");
                double target = ambilNominal(tfUbahTarget, "Target goal", false);
                dompet.ubahGoal(g, nama, target);
                refresh();
                alert(Alert.AlertType.INFORMATION, "Berhasil", "Goal diperbarui.");
            } catch (IllegalArgumentException ex) {
                alert(Alert.AlertType.WARNING, "Input tidak valid", ex.getMessage());
            }
        });

        VBox detail = kartu(
                lblGoalNama, pbGoal, lblGoalPersen, lblGoalAngka, lblGoalMotivasi,
                new HBox(10, tfSetor, btnSetor),
                teks("Riwayat setoran goal ini", 13, MUTED, false), areaCatatanGoal,
                teks("Ubah goal", 13, MUTED, false), new HBox(10, tfUbahNama, tfUbahTarget, btnUbah));
        HBox.setHgrow(detail, Priority.ALWAYS);

        HBox isi = new HBox(16, listGoals, detail);
        return halaman("Goals",
                "Setiap goal punya dana sendiri, terpisah dari saldo. Setoran goal diinput di sini.",
                kartuBaru, isi);
    }

    private void tampilDetailGoal(boolean isiFormUbah) {
        Goals g = listGoals.getSelectionModel().getSelectedItem();
        if (g == null) {
            lblGoalNama.setText("Belum ada goal dipilih");
            pbGoal.setProgress(0);
            lblGoalPersen.setText("");
            lblGoalAngka.setText("Buat goal baru atau pilih salah satu dari daftar.");
            lblGoalMotivasi.setText("");
            areaCatatanGoal.setText("");
            return;
        }
        lblGoalNama.setText(g.getNama());
        pbGoal.setProgress(g.hitungPersen() / 100.0);
        lblGoalPersen.setText(String.format("%.1f", g.hitungPersen()) + "% tercapai");
        lblGoalAngka.setText("Terkumpul " + Transaksi.rupiah(g.getTerkumpul()) + " dari "
                + Transaksi.rupiah(g.getTarget()) + "   |   Sisa " + Transaksi.rupiah(g.hitungSisa()));
        lblGoalMotivasi.setText(g.pesanMotivasi());

        ArrayList<String> catatan = g.getCatatan();
        StringBuilder sb = new StringBuilder();
        for (int i = catatan.size() - 1; i >= 0; i--) {
            sb.append(catatan.get(i)).append("\n");
        }
        areaCatatanGoal.setText(catatan.isEmpty() ? "Belum ada setoran." : sb.toString());

        if (isiFormUbah) {
            tfUbahNama.setText(g.getNama());
            tfUbahTarget.setText(String.format("%.0f", g.getTarget()));
        }
    }

    // ---------- Riwayat ----------
    private VBox halamanRiwayat() {
        cbFilter.getItems().add("Semua");
        for (int i = 0; i < kategori.jumlah(); i++) {
            cbFilter.getItems().add(kategori.getNama(i));
        }
        cbFilter.setValue("Semua");
        gayaCombo(cbFilter);
        cbFilter.setOnAction(e -> refresh());

        gayaArea(areaRiwayat, 430);
        HBox filter = new HBox(10, teks("Tampilkan", 13, MUTED, false), cbFilter);
        filter.setAlignment(Pos.CENTER_LEFT);
        return halaman("Riwayat", "Semua pemasukan dan pengeluaran, terbaru di atas.", kartu(filter, areaRiwayat));
    }

    // ---------- Batas harian ----------
    private VBox halamanBatas() {
        ComboBox<String> cbKat = buatComboKategori();
        TextField tfBatas = isian("Batas per hari (Rp)");
        Button btn = tombol("Simpan Batas");
        HBox form = new HBox(10, cbKat, tfBatas, btn);
        HBox.setHgrow(tfBatas, Priority.ALWAYS);

        btn.setOnAction(e -> {
            try {
                String pilihan = cbKat.getValue();
                if (pilihan == null) {
                    throw new IllegalArgumentException("Kategori belum dipilih.");
                }
                double batas = ambilNominal(tfBatas, "Batas harian", false);
                dompet.setBatas(pilihan, batas);
                tfBatas.clear();
                refresh();
                alert(Alert.AlertType.INFORMATION, "Berhasil",
                        "Batas " + pilihan + " diatur menjadi " + Transaksi.rupiah(batas) + " per hari.");
            } catch (IllegalArgumentException ex) {
                alert(Alert.AlertType.WARNING, "Input tidak valid", ex.getMessage());
            }
        });

        gayaArea(areaBatas, 300);
        return halaman("Batas Harian", "Batas anggaran berlaku per hari untuk setiap kategori.",
                kartu(form), kartu(areaBatas));
    }

    // ---------- Ringkasan ----------
    private VBox halamanRingkasan() {
        gayaArea(areaRingkasan, 430);
        return halaman("Ringkasan", "Total pengeluaran per kategori.", kartu(areaRingkasan));
    }

    // =====================================================
    // REFRESH: perbarui semua tampilan
    // =====================================================
    private void refresh() {
        double saldo = dompet.getSaldo();
        lblSaldo.setText(Transaksi.rupiah(saldo));
        lblGoalTotal.setText(Transaksi.rupiah(dompet.totalTerkumpulGoals()));

        double hariIniSemua = 0;
        for (int i = 0; i < kategori.jumlah(); i++) {
            hariIniSemua = hariIniSemua + dompet.totalPengeluaranHariIni(kategori.getNama(i));
        }
        lblHariIni.setText(Transaksi.rupiah(hariIniSemua));

        // Aktivitas terakhir (8 teratas, terbaru dulu)
        ArrayList<Transaksi> semua = dompet.getRiwayat();
        StringBuilder sbAktif = new StringBuilder();
        int mulai = Math.max(0, semua.size() - 8);
        for (int i = semua.size() - 1; i >= mulai; i--) {
            sbAktif.append(semua.get(i).tampilkan()).append("\n");
        }
        areaAktivitas.setText(semua.isEmpty() ? "Belum ada aktivitas." : sbAktif.toString());

        // Daftar goals (pertahankan pilihan)
        Goals terpilih = listGoals.getSelectionModel().getSelectedItem();
        String idTerpilih = (terpilih == null) ? null : terpilih.getId();
        sedangRefresh = true;
        listGoals.getItems().setAll(dompet.getDaftarGoals());
        Goals pilih = null;
        for (Goals g : listGoals.getItems()) {
            if (g.getId().equals(idTerpilih)) {
                pilih = g;
            }
        }
        if (pilih == null && !listGoals.getItems().isEmpty()) {
            pilih = listGoals.getItems().get(0);
        }
        if (pilih != null) {
            listGoals.getSelectionModel().select(pilih);
        } else {
            listGoals.getSelectionModel().clearSelection();
        }
        sedangRefresh = false;
        listGoals.refresh();
        tampilDetailGoal(terpilih == null || pilih == null || !pilih.getId().equals(idTerpilih));

        // Riwayat dengan filter
        String filter = cbFilter.getValue();
        StringBuilder sbRiwayat = new StringBuilder();
        if (filter == null || filter.equals("Semua")) {
            for (int i = semua.size() - 1; i >= 0; i--) {
                sbRiwayat.append(semua.get(i).tampilkan()).append("\n");
            }
        } else {
            ArrayList<Pengeluaran> hasil = dompet.getPengeluaranKategori(filter);
            for (int i = hasil.size() - 1; i >= 0; i--) {
                sbRiwayat.append(hasil.get(i).tampilkan()).append("\n");
            }
        }
        areaRiwayat.setText(sbRiwayat.length() == 0 ? "Belum ada riwayat." : sbRiwayat.toString());

        // Status batas harian
        StringBuilder sbBatas = new StringBuilder("Status batas HARI INI:\n\n");
        for (int i = 0; i < kategori.jumlah(); i++) {
            String nama = kategori.getNama(i);
            double hariIni = dompet.totalPengeluaranHariIni(nama);
            sbBatas.append(nama).append(": ").append(Transaksi.rupiah(hariIni));
            if (dompet.punyaBatas(nama)) {
                double batas = dompet.getBatas(nama);
                sbBatas.append(" / batas ").append(Transaksi.rupiah(batas)).append(" per hari");
                if (hariIni > batas) {
                    sbBatas.append("  [MELEWATI BATAS]");
                } else {
                    sbBatas.append("  (sisa ").append(Transaksi.rupiah(batas - hariIni)).append(")");
                }
            } else {
                sbBatas.append(" (belum ada batas)");
            }
            sbBatas.append("\n");
        }
        areaBatas.setText(sbBatas.toString());

        // Ringkasan
        StringBuilder sbRingkas = new StringBuilder();
        double totalSemua = 0;
        double terbesar = 0;
        int indeksTerbesar = -1;
        for (int i = 0; i < kategori.jumlah(); i++) {
            String nama = kategori.getNama(i);
            double total = dompet.totalPengeluaran(nama);
            sbRingkas.append(nama).append(": ").append(Transaksi.rupiah(total))
                    .append("   (hari ini: ").append(Transaksi.rupiah(dompet.totalPengeluaranHariIni(nama)))
                    .append(")\n");
            totalSemua = totalSemua + total;
            if (total > terbesar) {
                terbesar = total;
                indeksTerbesar = i;
            }
        }
        sbRingkas.append("\nTotal pengeluaran: ").append(Transaksi.rupiah(totalSemua)).append("\n");
        if (indeksTerbesar == -1) {
            sbRingkas.append("Belum ada pengeluaran.");
        } else {
            double persen = terbesar / totalSemua * 100;
            sbRingkas.append("Kategori terbesar: ").append(kategori.getNama(indeksTerbesar))
                    .append(" (").append(String.format("%.0f", persen)).append("% dari total)");
        }
        areaRingkasan.setText(sbRingkas.toString());
    }

    public static void main(String[] args) {
        launch(args);
    }
}