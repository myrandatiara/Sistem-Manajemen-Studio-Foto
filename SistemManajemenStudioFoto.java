package com.mycompany.sistemmanajemenstudiofoto;

import javafx.application.Application;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;

public class SistemManajemenStudioFoto extends Application {

    private StudioFoto studioKreatif;
    private Stage primaryStage;
    private Scene sceneLogin;
    private Scene sceneDashboard;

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
        
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("DashboardView.fxml"));
            Parent rootDashboard = loader.load();
            DashboardController controller = loader.getController();
            controller.initData(studioKreatif, "admin", () -> {

                primaryStage.setTitle("Studio Foto Kreatif - Login Petugas");
                primaryStage.setScene(sceneLogin);
                primaryStage.setResizable(false);
                primaryStage.setMinWidth(420);
                primaryStage.setMinHeight(320);
                primaryStage.centerOnScreen();

            });
                sceneDashboard = new Scene(rootDashboard, 960, 660);
                sceneDashboard.setOnKeyPressed(e -> {
                    if (e.isControlDown() && e.getCode() == KeyCode.S) {
                        controller.handleSimpanData();
                    }
                });
            } catch (Exception e) {
                DialogHelper.tampilkanAlert(Alert.AlertType.ERROR, "Error FXML",
                        "Gagal Memuat DashboardView.fxml", e.getMessage());
            }
            primaryStage.setTitle("Studio Foto Kreatif - Login Petugas");
            primaryStage.setScene(sceneLogin);
            primaryStage.setResizable(false);
            primaryStage.setMinWidth(420);
            primaryStage.setMinHeight(320);
            primaryStage.centerOnScreen();
        
        
            primaryStage.setOnCloseRequest(event -> {
             boolean yakinKeluar = DialogHelper.tampilkanKonfirmasi(
                     "Konfirmasi Keluar",
                     "Simpan & Tutup Aplikasi?",
                     "Data akan disimpan otomatis sebelum aplikasi ditutup. Lanjutkan?");
             if (yakinKeluar) {
                 studioKreatif.simpanDataKeFile();
             } else {
                 event.consume(); // Membatalkan penutupan jendela
             }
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
    public static void main(String[] args) {
        launch(args);
    }
}