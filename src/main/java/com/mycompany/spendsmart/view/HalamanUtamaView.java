package com.mycompany.spendsmart.view;

import java.util.List;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

/** View utama SpendSmart dengan navigasi sidebar dan halaman terpisah. */
public class HalamanUtamaView extends BorderPane {
    private static final String TEAL = "#2F6265";
    private static final String TEAL_LIGHT = "#527D7F";
    private static final String CREAM = "#F5F2EA";
    private static final String MUTED = "#8A8D8C";
    private static final String GOLD = "#B69A5D";
    private static final double SIDEBAR_WIDTH = 285;
    private final StackPane pages = new StackPane();
    private final VBox sidebar = new VBox(9);
    private final Label pageTitle = new Label();
    private final TextField pemasukanDeskripsi = new TextField();
    private final TextField pemasukanNominal = new TextField();
    private final TextField pengeluaranDeskripsi = new TextField();
    private final TextField pengeluaranNominal = new TextField();
    private final ComboBox<String> pengeluaranKategori = new ComboBox<>();
    private final TextField goalNama = new TextField();
    private final TextField goalTarget = new TextField();
    private final ListView<String> goalList = new ListView<>();
    private final Label goalDetail = new Label("Pilih goal untuk melihat progres.");
    private final ProgressBar goalProgress = new ProgressBar(0);
    private final TextField goalSetoran = new TextField();
    private final TextField goalEditNama = new TextField();
    private final TextField goalEditTarget = new TextField();
    private final ComboBox<String> batasKategori = new ComboBox<>();
    private final TextField batasNominal = new TextField();
    private final TextArea riwayatText = new TextArea();
    private final TextArea batasStatusText = new TextArea();
    private final TextField riwayatCari = new TextField();
    private final ComboBox<String> riwayatJenis = new ComboBox<>();
    private final ComboBox<String> riwayatFilterKategori = new ComboBox<>();
    private final TableView<String[]> ringkasanTable = new TableView<>();
    private final Label totalPengeluaran = new Label();
    private final Label kategoriTerbesar = new Label();
    private final Label saldoCard = new Label();
    private final Label goalsCard = new Label();
    private final Label pengeluaranHariCard = new Label();
    private final TextArea aktivitasTerakhir = new TextArea();
    private final Button navBeranda = navButton("Beranda");
    private final Button navPemasukan = navButton("Pemasukan");
    private final Button navPengeluaran = navButton("Pengeluaran");
    private final Button navGoals = navButton("Goals");
    private final Button navRiwayat = navButton("Riwayat");
    private final Button navBatas = navButton("Batas Harian");
    private final Button navRingkasan = navButton("Ringkasan");
    private Runnable onRefresh = () -> {};
    private Runnable onExport = () -> {};
    private Runnable onAddIncome = () -> {};
    private Runnable onAddExpense = () -> {};
    private Runnable onAddGoal = () -> {};
    private Runnable onDepositGoal = () -> {};
    private Runnable onUpdateGoal = () -> {};
    private Runnable onSaveLimit = () -> {};

    /** Membuat kerangka GUI dan seluruh halaman fitur. @param kategori daftar kategori pengeluaran */
    public HalamanUtamaView(List<String> kategori) {
        setStyle("-fx-background-color:" + CREAM + ";");
        buildSidebar();
        pengeluaranKategori.getItems().setAll(kategori);
        batasKategori.getItems().setAll(kategori);
        riwayatFilterKategori.getItems().add("Semua");
        riwayatFilterKategori.getItems().addAll(kategori);
        riwayatFilterKategori.setValue("Semua");
        riwayatJenis.getItems().addAll("Semua", "PEMASUKAN", "PENGELUARAN");
        riwayatJenis.setValue("Semua");
        buildPages();
        riwayatCari.textProperty().addListener((o,a,b)->onRefresh.run());
        riwayatJenis.valueProperty().addListener((o,a,b)->onRefresh.run());
        riwayatFilterKategori.valueProperty().addListener((o,a,b)->onRefresh.run());
        setLeft(sidebar);
        setCenter(pages);
        showPage("Beranda");
    }

    private void buildSidebar() {
        sidebar.setPrefWidth(SIDEBAR_WIDTH);
        sidebar.setPadding(new Insets(42, 22, 24, 22));
        sidebar.setStyle("-fx-background-color:" + TEAL + ";");
        Label brand = new Label("SpendSmart");
        brand.setStyle("-fx-font-size:30px;-fx-font-weight:bold;-fx-text-fill:white;");
        Label subtitle = new Label("Smart Saving & Expense Tracker");
        subtitle.setStyle("-fx-text-fill:#D5E2E0;-fx-font-size:14px;");
        Region line = new Region(); line.setPrefHeight(2); line.setStyle("-fx-background-color:" + GOLD + ";");
        line.setMaxWidth(Double.MAX_VALUE);
        sidebar.getChildren().addAll(brand, subtitle, line, spacer(18), navBeranda, navPemasukan,
                navPengeluaran, navGoals, navRiwayat, navBatas, navRingkasan);
        navBeranda.setOnAction(e -> showPage("Beranda"));
        navPemasukan.setOnAction(e -> showPage("Pemasukan"));
        navPengeluaran.setOnAction(e -> showPage("Pengeluaran"));
        navGoals.setOnAction(e -> showPage("Goals"));
        navRiwayat.setOnAction(e -> { showPage("Riwayat"); onRefresh.run(); });
        navBatas.setOnAction(e -> { showPage("Batas Harian"); onRefresh.run(); });
        navRingkasan.setOnAction(e -> { showPage("Ringkasan"); onRefresh.run(); });
    }

    private Button navButton(String text) {
        Button b = new Button(text); b.setMaxWidth(Double.MAX_VALUE); b.setAlignment(Pos.CENTER_LEFT);
        b.setPadding(new Insets(14, 16, 14, 18));
        b.setStyle("-fx-background-color:transparent;-fx-text-fill:#E4ECEA;-fx-font-size:16px;-fx-background-radius:5;");
        b.setOnMouseEntered(e -> b.setStyle("-fx-background-color:"+TEAL_LIGHT+";-fx-text-fill:white;-fx-font-size:16px;-fx-background-radius:5;"));
        b.setOnMouseExited(e -> b.setStyle("-fx-background-color:transparent;-fx-text-fill:#E4ECEA;-fx-font-size:16px;-fx-background-radius:5;"));
        return b;
    }

    private void buildPages() {
        pages.getChildren().addAll(homePage(), incomePage(), expensePage(), goalsPage(), historyPage(), limitPage(), summaryPage());
        for (Node n : pages.getChildren()) n.setVisible(false);
    }

    private VBox page(String title, String subtitle) {
        VBox root = new VBox(16); root.setPadding(new Insets(40, 38, 32, 38));
        Label h = new Label(title); h.setStyle("-fx-font-size:34px;-fx-font-weight:bold;-fx-text-fill:#252B2C;");
        Label s = new Label(subtitle); s.setStyle("-fx-font-size:16px;-fx-text-fill:"+MUTED+";");
        root.getChildren().addAll(h, s); return root;
    }
    private VBox panel() {
        VBox box = new VBox(15); box.setPadding(new Insets(24)); box.setStyle("-fx-background-color:white;-fx-border-color:#E2E0DA;-fx-border-width:1;");
        box.setMaxWidth(Double.MAX_VALUE); return box;
    }
    private Label label(String text) { Label l = new Label(text); l.setStyle("-fx-text-fill:#777D7D;-fx-font-size:14px;"); return l; }
    private Button action(String text) { Button b = new Button(text); b.setPadding(new Insets(13,22,13,22)); b.setStyle("-fx-background-color:"+TEAL+";-fx-text-fill:white;-fx-font-size:14px;"); return b; }
    private GridPane formGrid() { GridPane g = new GridPane(); g.setHgap(18); g.setVgap(16); ColumnConstraints c1 = new ColumnConstraints(); c1.setPercentWidth(18); ColumnConstraints c2 = new ColumnConstraints(); c2.setPercentWidth(82); g.getColumnConstraints().addAll(c1,c2); return g; }
    private void addField(GridPane g, int row, String name, Node field) { g.add(label(name),0,row); g.add(field,1,row); if (field instanceof Region r) r.setMaxWidth(Double.MAX_VALUE); }
    private Node homePage() {
        VBox root = page("Beranda", "Ringkasan keuanganmu saat ini.");
        HBox cards = new HBox(18); cards.getChildren().addAll(statCard("Saldo (dana bebas)",saldoCard),statCard("Terkumpul di semua goals",goalsCard),statCard("Pengeluaran hari ini",pengeluaranHariCard));
        VBox activity = panel(); Label title = new Label("Aktivitas terakhir"); title.setStyle("-fx-font-size:19px;-fx-font-weight:bold;");
        aktivitasTerakhir.setEditable(false); aktivitasTerakhir.setPrefRowCount(14); VBox.setVgrow(aktivitasTerakhir,Priority.ALWAYS); activity.getChildren().addAll(title,aktivitasTerakhir); VBox.setVgrow(activity,Priority.ALWAYS);
        root.getChildren().addAll(cards,activity); VBox.setVgrow(cards,Priority.NEVER); return root;
    }
    private VBox statCard(String title, Label value) { VBox c=panel(); c.setPrefHeight(125); c.getChildren().add(label(title)); value.setStyle("-fx-font-size:27px;-fx-font-weight:bold;-fx-text-fill:"+TEAL+";"); c.getChildren().add(value); HBox.setHgrow(c,Priority.ALWAYS); return c; }
    private Node incomePage() {
        VBox root=page("Pemasukan","Pemasukan masuk ke saldo utama. Dana untuk goals diisi terpisah di menu Goals.");
        VBox form=panel(); GridPane g=formGrid(); pemasukanDeskripsi.setPromptText("Contoh: Gaji, uang saku"); pemasukanNominal.setPromptText("Contoh: 500000");
        addField(g,0,"Keterangan (opsional)",pemasukanDeskripsi); addField(g,1,"Nominal (Rp)",pemasukanNominal); Button b=action("Tambah Pemasukan"); b.setOnAction(e->onAddIncome.run()); form.getChildren().addAll(g,b); root.getChildren().add(form); return root;
    }
    private Node expensePage() {
        VBox root=page("Pengeluaran","Catat pengeluaran harian beserta kategorinya."); VBox form=panel(); GridPane g=formGrid();
        pengeluaranDeskripsi.setPromptText("Contoh: Makan siang"); pengeluaranNominal.setPromptText("Contoh: 25000"); pengeluaranKategori.setPromptText("Pilih kategori");
        addField(g,0,"Deskripsi",pengeluaranDeskripsi); addField(g,1,"Nominal (Rp)",pengeluaranNominal); addField(g,2,"Kategori",pengeluaranKategori);
        Button b=action("Catat Pengeluaran"); b.setOnAction(e->onAddExpense.run()); form.getChildren().addAll(g,b); root.getChildren().add(form); return root;
    }
    private Node goalsPage() {
        VBox root=page("Goals","Setiap goal punya dana sendiri, terpisah dari saldo utama. Setoran goal diinput di sini.");
        VBox create=panel(); Label t=new Label("Buat goal baru"); t.setStyle("-fx-font-size:19px;-fx-font-weight:bold;"); HBox row=new HBox(12,goalNama,goalTarget); HBox.setHgrow(goalNama,Priority.ALWAYS); goalNama.setPromptText("Nama goal"); goalTarget.setPromptText("Target (Rp)"); Button add=action("Tambah Goal"); add.setOnAction(e->onAddGoal.run()); create.getChildren().addAll(t,row,label("Nama goal dan target (Rp)"),add);
        HBox body=new HBox(18); VBox left=panel(); left.setPrefWidth(280); Label lt=new Label("Daftar goals"); lt.setStyle("-fx-font-size:19px;-fx-font-weight:bold;"); goalList.setPrefHeight(400); goalList.getSelectionModel().selectedIndexProperty().addListener((o,a,b)->onRefresh.run()); left.getChildren().addAll(lt,goalList); VBox right=panel(); Label rt=new Label("Detail goal"); rt.setStyle("-fx-font-size:21px;-fx-font-weight:bold;"); goalDetail.setWrapText(true); goalSetoran.setPromptText("Nominal setoran (Rp)"); Button deposit=action("Setor ke Goal"); deposit.setOnAction(e->onDepositGoal.run()); goalEditNama.setPromptText("Nama goal"); goalEditTarget.setPromptText("Target baru (Rp)"); Button update=action("Simpan Perubahan"); update.setOnAction(e->onUpdateGoal.run()); goalProgress.setMaxWidth(Double.MAX_VALUE); goalProgress.setStyle("-fx-accent:"+GOLD+";");
        right.getChildren().addAll(rt,goalDetail,goalProgress,goalSetoran,deposit,label("Ubah goal"),goalEditNama,goalEditTarget,update); HBox.setHgrow(right,Priority.ALWAYS); body.getChildren().addAll(left,right); root.getChildren().addAll(create,body); return root;
    }
    private Node historyPage() {
        VBox root=page("Riwayat","Semua pemasukan dan pengeluaran. Gunakan filter untuk menemukan transaksi."); VBox box=panel(); HBox filters=new HBox(12,label("Cari"),riwayatCari,label("Jenis"),riwayatJenis,label("Kategori"),riwayatFilterKategori); Button reset=action("Reset"); Button export=action("Ekspor CSV"); reset.setOnAction(e->{riwayatCari.clear();riwayatJenis.setValue("Semua");riwayatFilterKategori.setValue("Semua");onRefresh.run();}); export.setOnAction(e->onExport.run()); filters.getChildren().addAll(reset,export); riwayatText.setEditable(false); riwayatText.setPrefRowCount(22); box.getChildren().addAll(filters,riwayatText); root.getChildren().add(box); return root;
    }
    private Node limitPage() {
        VBox root=page("Batas Harian","Batas anggaran berlaku per hari untuk setiap kategori."); VBox form=panel(); HBox row=new HBox(14,batasKategori,batasNominal); HBox.setHgrow(batasNominal,Priority.ALWAYS); batasNominal.setPromptText("Batas per hari (Rp)"); Button save=action("Simpan Batas"); save.setOnAction(e->onSaveLimit.run()); form.getChildren().addAll(row,label("Pilih kategori dan isi batas per hari (Rp)"),save); VBox status=panel(); Label h=new Label("Status batas hari ini"); h.setStyle("-fx-font-size:19px;-fx-font-weight:bold;"); batasStatusText.setEditable(false); batasStatusText.setPrefRowCount(16); status.getChildren().addAll(h,batasStatusText); root.getChildren().addAll(form,status); return root;
    }
    private Node summaryPage() {
        VBox root=page("Ringkasan","Total pengeluaran per kategori."); VBox box=panel(); TableColumn<String[],String> c1=new TableColumn<>("Kategori"); c1.setCellValueFactory(v->new javafx.beans.property.SimpleStringProperty(v.getValue()[0])); c1.setPrefWidth(300); TableColumn<String[],String> c2=new TableColumn<>("Total (semua waktu)"); c2.setCellValueFactory(v->new javafx.beans.property.SimpleStringProperty(v.getValue()[1])); c2.setPrefWidth(300); TableColumn<String[],String> c3=new TableColumn<>("Hari ini"); c3.setCellValueFactory(v->new javafx.beans.property.SimpleStringProperty(v.getValue()[2])); c3.setPrefWidth(220); ringkasanTable.getColumns().addAll(c1,c2,c3); ringkasanTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY); ringkasanTable.setPrefHeight(480); totalPengeluaran.setStyle("-fx-font-size:18px;-fx-font-weight:bold;"); kategoriTerbesar.setStyle("-fx-text-fill:"+MUTED+";"); box.getChildren().addAll(ringkasanTable,totalPengeluaran,kategoriTerbesar); root.getChildren().add(box); return root;
    }
    private Region spacer(double h){Region r=new Region();r.setMinHeight(h);return r;}
    private void showPage(String title) {
        pageTitle.setText(title);
        int selected = switch (title) {
            case "Beranda" -> 0;
            case "Pemasukan" -> 1;
            case "Pengeluaran" -> 2;
            case "Goals" -> 3;
            case "Riwayat" -> 4;
            case "Batas Harian" -> 5;
            default -> 6;
        };
        for (int i = 0; i < pages.getChildren().size(); i++) {
            Node node = pages.getChildren().get(i);
            node.setVisible(i == selected);
            node.setManaged(i == selected);
        }
        Button[] navigation = {navBeranda, navPemasukan, navPengeluaran, navGoals,
            navRiwayat, navBatas, navRingkasan};
        for (int i = 0; i < navigation.length; i++) {
            String background = i == selected ? TEAL_LIGHT : "transparent";
            navigation[i].setStyle("-fx-background-color:" + background
                    + ";-fx-text-fill:white;-fx-font-size:16px;-fx-background-radius:5;");
        }
    }

    /** Mendaftarkan aksi pemasukan. @param r aksi yang dijalankan saat tombol ditekan */ public void setOnAddIncome(Runnable r){onAddIncome=r;}
    /** Mendaftarkan aksi pengeluaran. @param r aksi yang dijalankan saat tombol ditekan */ public void setOnAddExpense(Runnable r){onAddExpense=r;}
    /** Mendaftarkan aksi pembuatan goal. @param r aksi yang dijalankan saat tombol ditekan */ public void setOnAddGoal(Runnable r){onAddGoal=r;}
    /** Mendaftarkan aksi setoran goal. @param r aksi yang dijalankan saat tombol ditekan */ public void setOnDepositGoal(Runnable r){onDepositGoal=r;}
    /** Mendaftarkan aksi ubah goal. @param r aksi yang dijalankan saat tombol ditekan */ public void setOnUpdateGoal(Runnable r){onUpdateGoal=r;}
    /** Mendaftarkan aksi simpan batas. @param r aksi yang dijalankan saat tombol ditekan */ public void setOnSaveLimit(Runnable r){onSaveLimit=r;}
    /** Mendaftarkan aksi refresh. @param r aksi untuk memuat ulang data tampilan */ public void setOnRefresh(Runnable r){onRefresh=r;}
    /** Mendaftarkan aksi ekspor. @param r aksi ekspor data */ public void setOnExport(Runnable r){onExport=r;}
    /** @return deskripsi pemasukan */ public String getIncomeDescription(){return pemasukanDeskripsi.getText();}
    /** @return nominal pemasukan */ public String getIncomeAmount(){return pemasukanNominal.getText();}
    /** @return deskripsi pengeluaran */ public String getExpenseDescription(){return pengeluaranDeskripsi.getText();}
    /** @return nominal pengeluaran */ public String getExpenseAmount(){return pengeluaranNominal.getText();}
    /** @return kategori pengeluaran */ public String getExpenseCategory(){return pengeluaranKategori.getValue();}
    /** @return nama goal baru */ public String getGoalName(){return goalNama.getText();}
    /** @return target goal baru */ public String getGoalTarget(){return goalTarget.getText();}
    /** @return indeks goal terpilih */ public int getSelectedGoal(){return goalList.getSelectionModel().getSelectedIndex();}
    /** @return nominal setoran */ public String getGoalDeposit(){return goalSetoran.getText();}
    /** @return nama goal untuk perubahan */ public String getGoalEditName(){return goalEditNama.getText();}
    /** @return target goal untuk perubahan */ public String getGoalEditTarget(){return goalEditTarget.getText();}
    /** @return kategori batas */ public String getLimitCategory(){return batasKategori.getValue();}
    /** @return nominal batas */ public String getLimitAmount(){return batasNominal.getText();}
    /** @return teks pencarian riwayat */ public String getHistorySearch(){return riwayatCari.getText();}
    /** @return jenis filter riwayat */ public String getHistoryType(){return riwayatJenis.getValue();}
    /** @return kategori filter riwayat */ public String getHistoryCategory(){return riwayatFilterKategori.getValue();}
    /** Mengosongkan formulir pemasukan. */ public void clearIncome(){pemasukanDeskripsi.clear();pemasukanNominal.clear();}
    /** Mengosongkan formulir pengeluaran. */ public void clearExpense(){pengeluaranDeskripsi.clear();pengeluaranNominal.clear();pengeluaranKategori.setValue(null);}
    /** Mengosongkan formulir goal. */ public void clearGoal(){goalNama.clear();goalTarget.clear();}
    /** Mengosongkan formulir setoran. */ public void clearDeposit(){goalSetoran.clear();}
    /** Mengosongkan formulir batas. */ public void clearLimit(){batasNominal.clear();}
    /** Memperbarui kartu beranda. @param saldo saldo utama @param terkumpul dana seluruh goals @param hariIni total pengeluaran hari ini @param aktivitas teks aktivitas terbaru */ public void setDashboard(String saldo,String terkumpul,String hariIni,String aktivitas){saldoCard.setText(saldo);goalsCard.setText(terkumpul);pengeluaranHariCard.setText(hariIni);aktivitasTerakhir.setText(aktivitas);}
    /** Memperbarui daftar dan detail goals. @param names nama goal @param detail informasi goal terpilih @param progress progres goal dalam persen */ public void setGoals(List<String> names,String detail,double progress){int selected=goalList.getSelectionModel().getSelectedIndex();boolean changed=!goalList.getItems().equals(names);if(changed)goalList.getItems().setAll(names);if(!names.isEmpty()){if(changed)goalList.getSelectionModel().select(Math.min(Math.max(selected,0),names.size()-1));goalEditNama.setText(names.get(goalList.getSelectionModel().getSelectedIndex()));}goalDetail.setText(detail);goalProgress.setProgress(Math.max(0,Math.min(1,progress/100.0)));}
    /** Memperbarui riwayat transaksi. @param text teks riwayat yang akan ditampilkan */ public void setHistory(String text){riwayatText.setText(text);}
    /** Memperbarui tabel ringkasan kategori. @param rows baris tabel kategori @param total total seluruh pengeluaran @param largest informasi kategori terbesar */ public void setSummary(List<String[]> rows,String total,String largest){ringkasanTable.getItems().setAll(rows);totalPengeluaran.setText(total);kategoriTerbesar.setText(largest);}
    /** Memperbarui status batas harian. @param text status setiap kategori */ public void setLimitStatus(String text){batasStatusText.setText(text);}
    /** Memperbarui pilihan kategori filter. @param categories daftar kategori yang tersedia */ public void refreshCategoryFilters(List<String> categories){if(!riwayatFilterKategori.getItems().containsAll(categories))riwayatFilterKategori.getItems().setAll("Semua");}
}
