package com.mycompany.sistemmanajemenstudiofoto;

import javafx.application.Application;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class SistemManajemenStudioFoto extends Application {

    private StudioFoto studioKreatif;
    private Stage primaryStage;
    private Scene sceneLogin;
    private Scene sceneDashboard;

    private Label lblPetugasAktif;
    private Label lblStatistik;
    private Label lblStatusBar;
    private TextArea taDaftarLayanan;
    private TextField tfCari;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;

        studioKreatif = new StudioFoto("Studio Foto Kreatif");
        studioKreatif.bukaStudio();
        
        if (!studioKreatif.muatDataDariFile()) {
            try {
                studioKreatif.tambahLayanan(new LayananStudio("Wisuda Ceria", 250000, 1, "Vintage Wood"));
                studioKreatif.tambahLayanan(new LayananStudio("Foto Family Premium", 500000, 2, "Minimalis Modern"));
                studioKreatif.tambahLayanan(new LayananOutdoor("Prewedding Nature", 1200000, 4, 150000));
                studioKreatif.tambahLayanan(new LayananDokumentasi("Wedding Day Full", 3500000, 8, 3));
            } catch (Exception e) {
                System.out.println("Gagal menambahkan data awal: " + e.getMessage());
            }
            studioKreatif.tambahPelanggan(new Pelanggan("PLG001", "Ahmad Kholifah"));
            studioKreatif.tambahPelanggan(new Pelanggan("PLG002", "Tiara Mira"));
            studioKreatif.tambahPelanggan(new Pelanggan("PLG003", "Bunga Susanti"));
        }

        sceneLogin = buatSceneLogin();
        sceneDashboard = buatSceneDashboard();

        primaryStage.setTitle("Studio Foto Kreatif - Login Petugas");
        primaryStage.setScene(sceneLogin);
        primaryStage.setResizable(false);
        primaryStage.setMinWidth(420);
        primaryStage.setMinHeight(320);
        primaryStage.centerOnScreen();

        primaryStage.setOnCloseRequest(event -> {
            studioKreatif.simpanDataKeFile();
            System.out.println("Aplikasi ditutup. Data otomatis tersimpan.");
        });

        primaryStage.show();
    }

    private Scene buatSceneLogin() {
        VBox rootLogin = new VBox(15);
        rootLogin.setPadding(new Insets(25));
        rootLogin.setAlignment(Pos.CENTER);
        rootLogin.setStyle("-fx-background-color: #f4f6f9;");

        Label lblJudul = new Label("STUDIO FOTO KREATIF");
        lblJudul.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #1f3a5f;");
        Label lblSubjudul = new Label("Silakan login menggunakan akun petugas (admin / 1234)");
        lblSubjudul.setStyle("-fx-font-size: 12px; -fx-text-fill: #555555;");

        GridPane gridForm = new GridPane();
        gridForm.setHgap(10);
        gridForm.setVgap(10);
        gridForm.setAlignment(Pos.CENTER);

        Label lblUser = new Label("Username:");
        TextField tfUsername = new TextField();
        tfUsername.setPromptText("Masukkan username...");
        tfUsername.setPrefWidth(210);

        Label lblPass = new Label("Password:");
        PasswordField pfPassword = new PasswordField();
        pfPassword.setPromptText("Masukkan password...");
        pfPassword.setPrefWidth(210);

        gridForm.add(lblUser, 0, 0);
        gridForm.add(tfUsername, 1, 0);
        gridForm.add(lblPass, 0, 1);
        gridForm.add(pfPassword, 1, 1);

        Label lblInfoLogin = new Label("Tips: Tekan Enter untuk masuk, atau ESC untuk reset form.");
        lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #666666;");

        Button btnLogin = new Button("Masuk");
        btnLogin.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold;");
        btnLogin.setPrefWidth(100);

        Button btnReset = new Button("Reset");
        btnReset.setStyle("-fx-background-color: #e2e8f0; -fx-text-fill: #1e293b;");
        btnReset.setPrefWidth(100);

        HBox boxTombol = new HBox(10, btnLogin, btnReset);
        boxTombol.setAlignment(Pos.CENTER);

        rootLogin.getChildren().addAll(lblJudul, lblSubjudul, gridForm, boxTombol, lblInfoLogin);
        Scene scene = new Scene(rootLogin, 420, 300);

        Runnable aksiLogin = () -> {
            String user = tfUsername.getText().trim();
            String pass = pfPassword.getText();

            if (user.equalsIgnoreCase("admin") && pass.equals("1234")) {
                lblPetugasAktif.setText("Petugas: " + user);
                perbaruiTampilanLayanan();
                lblStatusBar.setText("Berhasil login sebagai " + user + ".");

                primaryStage.setTitle("Studio Foto Kreatif - Dashboard Utama");
                primaryStage.setScene(sceneDashboard);
                primaryStage.setResizable(true);
                primaryStage.setMinWidth(820);
                primaryStage.setMinHeight(540);
                primaryStage.centerOnScreen();

                tfUsername.clear();
                pfPassword.clear();
                lblInfoLogin.setText("Tips: Tekan Enter untuk masuk, atau ESC untuk reset form.");
                lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #666666;");
            } else {
                lblInfoLogin.setText("Login gagal! Gunakan username 'admin' dan password '1234'.");
                lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #dc2626;");
            }
        };

        btnLogin.setOnAction(event -> aksiLogin.run());
        pfPassword.setOnAction(event -> aksiLogin.run());
        btnReset.setOnAction(event -> {
            tfUsername.clear();
            pfPassword.clear();
            lblInfoLogin.setText("Form login telah dibersihkan.");
            lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #666666;");
        });

        btnLogin.setOnMouseEntered(event ->
                btnLogin.setStyle("-fx-background-color: #1d4ed8; -fx-text-fill: white; -fx-font-weight: bold;"));
        btnLogin.setOnMouseExited(event ->
                btnLogin.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold;"));

        scene.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                tfUsername.clear();
                pfPassword.clear();
                lblInfoLogin.setText("Shortcut [ESC] ditekan: Form direset.");
                lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #0284c7;");
            }
        });

        return scene;
    }

    private Scene buatSceneDashboard() {
        BorderPane rootDashboard = new BorderPane();

        HBox navbar = new HBox(15);
        navbar.setPadding(new Insets(12, 20, 12, 20));
        navbar.setAlignment(Pos.CENTER_LEFT);
        navbar.setStyle("-fx-background-color: #1f3a5f;");

        Label lblAppTitle = new Label("STUDIO FOTO KREATIF - DASHBOARD");
        lblAppTitle.setStyle("-fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        lblPetugasAktif = new Label("Petugas: -");
        lblPetugasAktif.setStyle("-fx-text-fill: #e2e8f0; -fx-font-size: 13px;");

        Button btnLogout = new Button("Logout");
        btnLogout.setStyle("-fx-background-color: #ef4444; -fx-text-fill: white; -fx-font-weight: bold;");

        navbar.getChildren().addAll(lblAppTitle, spacer, lblPetugasAktif, btnLogout);
        rootDashboard.setTop(navbar);

        VBox sidebar = new VBox(12);
        sidebar.setPadding(new Insets(15));
        sidebar.setPrefWidth(210);
        sidebar.setStyle("-fx-background-color: #e9eef5; -fx-border-color: #cbd5e1; -fx-border-width: 0 1 0 0;");

        Label lblMenu = new Label("PANEL KONTROL");
        lblMenu.setStyle("-fx-font-weight: bold; -fx-text-fill: #1f3a5f;");

        lblStatistik = new Label();
        lblStatistik.setStyle("-fx-font-size: 12px; -fx-text-fill: #334155;");

        Button btnSimpanFile = new Button("Simpan Data (.dat)");
        btnSimpanFile.setMaxWidth(Double.MAX_VALUE);

        Button btnRefresh = new Button("Muat Ulang Daftar");
        btnRefresh.setMaxWidth(Double.MAX_VALUE);

        Label lblHintMouse = new Label("Tip: Klik ganda area daftar layanan untuk refresh cepat.");
        lblHintMouse.setWrapText(true);
        lblHintMouse.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748b;");

        sidebar.getChildren().addAll(lblMenu, lblStatistik, btnSimpanFile, btnRefresh, lblHintMouse);
        rootDashboard.setLeft(sidebar);

        VBox kontenUtama = new VBox(12);
        kontenUtama.setPadding(new Insets(15));

        Label lblFormHeader = new Label("Tambah Paket Layanan Baru");
        lblFormHeader.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #1f3a5f;");

        GridPane gridLayanan = new GridPane();
        gridLayanan.setHgap(10);
        gridLayanan.setVgap(8);

        ComboBox<String> cbJenis = new ComboBox<>();
        cbJenis.getItems().addAll("Layanan Studio", "Layanan Outdoor", "Layanan Dokumentasi");
        cbJenis.setValue("Layanan Studio");
        cbJenis.setPrefWidth(220);

        TextField tfNamaPaket = new TextField();
        tfNamaPaket.setPromptText("Contoh: Wisuda Ceria");
        tfNamaPaket.setPrefWidth(220);

        TextField tfHarga = new TextField();
        tfHarga.setPromptText("Contoh: 350000");

        TextField tfDurasi = new TextField();
        tfDurasi.setPromptText("Contoh: 2");

        Label lblKhusus = new Label("Nama Backdrop:");
        TextField tfKhusus = new TextField();
        tfKhusus.setPromptText("Contoh: Vintage Wood");

        Button btnTambah = new Button("Tambah Layanan");
        btnTambah.setStyle("-fx-background-color: #16a34a; -fx-text-fill: white; -fx-font-weight: bold;");

        gridLayanan.add(new Label("Jenis Layanan:"), 0, 0);
        gridLayanan.add(cbJenis, 1, 0);
        gridLayanan.add(new Label("Nama Paket:"), 0, 1);
        gridLayanan.add(tfNamaPaket, 1, 1);
        gridLayanan.add(new Label("Harga Paket (Rp):"), 0, 2);
        gridLayanan.add(tfHarga, 1, 2);
        gridLayanan.add(new Label("Durasi (Jam):"), 0, 3);
        gridLayanan.add(tfDurasi, 1, 3);
        gridLayanan.add(lblKhusus, 0, 4);
        gridLayanan.add(tfKhusus, 1, 4);
        gridLayanan.add(btnTambah, 1, 5);

        HBox barCari = new HBox(10);
        barCari.setAlignment(Pos.CENTER_LEFT);
        tfCari = new TextField();
        tfCari.setPromptText("Ketik nama paket untuk Live Search...");
        HBox.setHgrow(tfCari, Priority.ALWAYS);
        barCari.getChildren().addAll(new Label("Cari Layanan:"), tfCari);

        taDaftarLayanan = new TextArea();
        taDaftarLayanan.setEditable(false);
        taDaftarLayanan.setPrefRowCount(8);
        taDaftarLayanan.setStyle("-fx-font-family: 'Monospaced'; -fx-font-size: 12px;");
        VBox.setVgrow(taDaftarLayanan, Priority.ALWAYS);

        kontenUtama.getChildren().addAll(lblFormHeader, gridLayanan, barCari, taDaftarLayanan);
        rootDashboard.setCenter(kontenUtama);

        HBox statusBar = new HBox();
        statusBar.setPadding(new Insets(8, 15, 8, 15));
        statusBar.setStyle("-fx-background-color: #f1f5f9; -fx-border-color: #cbd5e1; -fx-border-width: 1 0 0 0;");
        lblStatusBar = new Label("Siap digunakan.");
        lblStatusBar.setStyle("-fx-font-size: 12px; -fx-text-fill: #334155;");
        statusBar.getChildren().add(lblStatusBar);
        rootDashboard.setBottom(statusBar);

        cbJenis.setOnAction(event -> {
            String jenis = cbJenis.getValue();
            if ("Layanan Studio".equals(jenis)) {
                lblKhusus.setText("Nama Backdrop:");
                tfKhusus.setPromptText("Contoh: Vintage Wood");
            } else if ("Layanan Outdoor".equals(jenis)) {
                lblKhusus.setText("Biaya Transpor (Rp):");
                tfKhusus.setPromptText("Contoh: 150000");
            } else {
                lblKhusus.setText("Jumlah Kamera:");
                tfKhusus.setPromptText("Contoh: 3");
            }
        });

        btnTambah.setOnAction(event -> {
            try {
                String jenis = cbJenis.getValue();
                String namaPaket = tfNamaPaket.getText().trim();
                double harga = Double.parseDouble(tfHarga.getText().trim());
                int durasi = Integer.parseInt(tfDurasi.getText().trim());

                if (namaPaket.isEmpty() || tfKhusus.getText().trim().isEmpty()) {
                    lblStatusBar.setText("Gagal: Semua kolom wajib diisi!");
                    return;
                }

                if ("Layanan Studio".equals(jenis)) {
                    String backdrop = tfKhusus.getText().trim();
                    studioKreatif.tambahLayanan(new LayananStudio(namaPaket, harga, durasi, backdrop));
                } else if ("Layanan Outdoor".equals(jenis)) {
                    double transpor = Double.parseDouble(tfKhusus.getText().trim());
                    studioKreatif.tambahLayanan(new LayananOutdoor(namaPaket, harga, durasi, transpor));
                } else {
                    int kamera = Integer.parseInt(tfKhusus.getText().trim());
                    studioKreatif.tambahLayanan(new LayananDokumentasi(namaPaket, harga, durasi, kamera));
                }

                tfNamaPaket.clear();
                tfHarga.clear();
                tfDurasi.clear();
                tfKhusus.clear();
                perbaruiTampilanLayanan();
                lblStatusBar.setText("Sukses: Paket \"" + namaPaket + "\" berhasil ditambahkan.");
            } catch (NumberFormatException e) {
                lblStatusBar.setText("Error: Harga / durasi / transpor / kamera harus berupa angka!");
            } catch (Exception e) {
                lblStatusBar.setText("Error: " + e.getMessage());
            }
        });

        btnSimpanFile.setOnAction(event -> {
            studioKreatif.simpanDataKeFile();
            lblStatusBar.setText("Data layanan & pelanggan berhasil disimpan ke data_studio.dat.");
        });

        btnRefresh.setOnAction(event -> {
            tfCari.clear();
            perbaruiTampilanLayanan();
            lblStatusBar.setText("Daftar layanan berhasil dimuat ulang.");
        });

        btnLogout.setOnAction(event -> {
            studioKreatif.simpanDataKeFile();
            primaryStage.setTitle("Studio Foto Kreatif - Login Petugas");
            primaryStage.setScene(sceneLogin);
            primaryStage.setResizable(false);
            primaryStage.setMinWidth(420);
            primaryStage.setMinHeight(320);
            primaryStage.setWidth(420);
            primaryStage.setHeight(330);
            primaryStage.centerOnScreen();
        });

        tfCari.setOnKeyReleased(event -> {
            String kataKunci = tfCari.getText();
            taDaftarLayanan.setText(studioKreatif.cariLayananLiveTeks(kataKunci));
            lblStatusBar.setText("Filter pencarian aktif: \"" + kataKunci + "\"");
        });

        btnTambah.setOnMouseEntered(event -> {
            btnTambah.setStyle("-fx-background-color: #15803d; -fx-text-fill: white; -fx-font-weight: bold;");
            lblStatusBar.setText("Klik untuk menambahkan paket layanan baru ke studio.");
        });
        btnTambah.setOnMouseExited(event ->
                btnTambah.setStyle("-fx-background-color: #16a34a; -fx-text-fill: white; -fx-font-weight: bold;"));

        taDaftarLayanan.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                tfCari.clear();
                perbaruiTampilanLayanan();
                lblStatusBar.setText("Double-click terdeteksi: Daftar layanan disegarkan.");
            }
        });

        return new Scene(rootDashboard, 860, 560);
    }

    private void perbaruiTampilanLayanan() {
        taDaftarLayanan.setText(studioKreatif.getSemuaLayananTeks());
        lblStatistik.setText(
                "Nama: " + studioKreatif.getNamaStudio() + "\n"
              + "Total Layanan  : " + studioKreatif.getJumlahLayanan() + "\n"
              + "Total Pelanggan: " + studioKreatif.getJumlahPelanggan()
        );
    }

    public static void main(String[] args) {
        launch(args);
    }
}