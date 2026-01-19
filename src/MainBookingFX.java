import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.sql.*; 
import java.time.LocalDate;
import java.sql.Date;

public class MainBookingFX extends Application { //class utama

    private TableView<BookingTurunan> tableView = new TableView<>();  //deklarasi komponen table view
    private ObservableList<BookingTurunan> bookingList = FXCollections.observableArrayList();  //list data yg akan ditampilkan ke tableview
    
    // Input fields
    private TextField tfNama = new TextField();
    private TextField tfAlamat = new TextField();
    private DatePicker dpTanggal = new DatePicker();
    private ComboBox<String> cbBarang = new ComboBox<>();
    private ComboBox<String> cbKerusakan = new ComboBox<>();
    private Label lblStatus = new Label();
    private Label lblTotalBooking = new Label("Total Booking: 0");
    
    private int selectedId = -1; // untuk nyimpan ID yang sedang dipilih

    @Override
    public void start(Stage stage) {  //methis start buat program dijalankan
        
        // Load data dari database saat aplikasi start
        loadDataFromDatabase();

        // ====== HEADER APLIKASI ======
        Label lblHeader = new Label("🔧 SISTEM BOOKING SERVIS ELEKTRONIK");
        lblHeader.setFont(Font.font("Segoe UI", FontWeight.BOLD, 24));
        lblHeader.setTextFill(Color.WHITE);
        
        HBox header = new HBox(lblHeader);
        header.setAlignment(Pos.CENTER);
        header.setPadding(new Insets(20));
        header.setStyle("-fx-background-color: linear-gradient(to right, #667eea 0%, #764ba2 100%); -fx-background-radius: 15;");

        // ====== PANEL KIRI - FORM INPUT ======
        VBox leftPanel = createFormPanel();
        
        // ====== PANEL KANAN - TABLE DATA ======
        VBox rightPanel = createTablePanel();

        // ====== LAYOUT UTAMA ======
        HBox mainContent = new HBox(20, leftPanel, rightPanel);
        mainContent.setPadding(new Insets(20));
        HBox.setHgrow(rightPanel, Priority.ALWAYS);
        VBox root = new VBox(20, header, mainContent);
        root.setPadding(new Insets(15));
        root.setStyle("-fx-background-color: #f0f2f5;");
        //==== SCENE DAN STAGE =====
        Scene scene = new Scene(root, 1200, 750);
        stage.setTitle("Sistem Booking Servis Elektronik - projectupdate2");
        stage.setScene(scene);
        stage.show();
    }
    // ======== MEMBUAT FROM INPUT ========
    private VBox createFormPanel() {
        Label lblFormTitle = new Label("📝 Form Booking");
        lblFormTitle.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        lblFormTitle.setTextFill(Color.web("#667eea"));

        // Setup input fields
        tfNama.setPromptText("Masukkan nama pelanggan");
        tfNama.setStyle("-fx-font-size: 13px; -fx-padding: 8;");
        
        tfAlamat.setPromptText("Masukkan alamat lengkap");
        tfAlamat.setStyle("-fx-font-size: 13px; -fx-padding: 8;");
        
        dpTanggal.setEditable(false);
        dpTanggal.setPromptText("Pilih Tanggal Servis");
        dpTanggal.setMaxWidth(Double.MAX_VALUE);
        dpTanggal.setStyle("-fx-font-size: 13px;");

        cbBarang.getItems().addAll("Mesin Cuci", "Kipas Angin", "Setrika", "Lampu");
        cbBarang.setPromptText("Pilih Barang Servis");
        cbBarang.setMaxWidth(Double.MAX_VALUE);
        cbBarang.setStyle("-fx-font-size: 13px;");

        cbKerusakan.getItems().addAll("Ringan", "Berat");
        cbKerusakan.setPromptText("Pilih Kondisi Kerusakan");
        cbKerusakan.setMaxWidth(Double.MAX_VALUE);
        cbKerusakan.setStyle("-fx-font-size: 13px;");

        // Create form layout
        GridPane form = new GridPane();
        form.setPadding(new Insets(20));
        form.setVgap(15);
        form.setHgap(10);

        ColumnConstraints colLabel = new ColumnConstraints();
        colLabel.setMinWidth(100);
        ColumnConstraints colInput = new ColumnConstraints();
        colInput.setHgrow(Priority.ALWAYS);
        form.getColumnConstraints().addAll(colLabel, colInput);

        // Labels with styling
        Label[] labels = {
            new Label("Nama:"),
            new Label("Alamat:"),
            new Label("Tanggal:"),
            new Label("Barang:"),
            new Label("Kerusakan:")
        };

        for (Label lbl : labels) {
            lbl.setFont(Font.font("Arial", FontWeight.BOLD, 13));
            lbl.setTextFill(Color.web("#2c3e50"));
        }
        // GRID FORM
        form.add(labels[0], 0, 0);
        form.add(tfNama, 1, 0);
        form.add(labels[1], 0, 1);
        form.add(tfAlamat, 1, 1);
        form.add(labels[2], 0, 2);
        form.add(dpTanggal, 1, 2);
        form.add(labels[3], 0, 3);
        form.add(cbBarang, 1, 3);
        form.add(labels[4], 0, 4);
        form.add(cbKerusakan, 1, 4);

        // Buttons (TOMBOL)
        Button btnSimpan = createStyledButton("💾 SIMPAN", "#27ae60");
        Button btnUpdate = createStyledButton("✏️ UPDATE", "#f39c12");
        Button btnDelete = createStyledButton("🗑️ HAPUS", "#e74c3c");
        Button btnClear = createStyledButton("🔄 BERSIHKAN", "#3498db");

        btnSimpan.setOnAction(e -> simpanBooking());
        btnUpdate.setOnAction(e -> updateBooking());
        btnDelete.setOnAction(e -> deleteBooking());
        btnClear.setOnAction(e -> clearForm());

        HBox buttonBox1 = new HBox(10, btnSimpan, btnUpdate);
        HBox buttonBox2 = new HBox(10, btnDelete, btnClear);
        buttonBox1.setAlignment(Pos.CENTER);
        buttonBox2.setAlignment(Pos.CENTER);

        VBox buttonContainer = new VBox(10, buttonBox1, buttonBox2);
        form.add(buttonContainer, 0, 5, 2, 1);

        // Status label
        lblStatus.setWrapText(true);
        lblStatus.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        lblStatus.setPadding(new Insets(10));
        lblStatus.setStyle("-fx-background-color: #ecf0f1; -fx-background-radius: 8; -fx-border-radius: 8;");
        lblStatus.setPrefHeight(80);
        lblStatus.setAlignment(Pos.TOP_LEFT);

        VBox formContainer = new VBox(15, lblFormTitle, form, lblStatus);
        formContainer.setStyle("-fx-background-color: white; -fx-background-radius: 15; -fx-border-color: #dcdde1; -fx-border-radius: 15; -fx-border-width: 2;");
        formContainer.setPadding(new Insets(20));
        formContainer.setPrefWidth(450);

        return formContainer;
    }
    // ==== MEMBUAT TABLE VIEW DATA BOOKING =====
    private VBox createTablePanel() {
        Label lblTableTitle = new Label("📊 History Data Booking");
        lblTableTitle.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        lblTableTitle.setTextFill(Color.web("#667eea"));

        // Setup table
        setupTableView();

        // Statistics panel
        lblTotalBooking.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        lblTotalBooking.setTextFill(Color.web("#2c3e50"));
        
        HBox statsBox = new HBox(20, lblTotalBooking);
        statsBox.setPadding(new Insets(10));
        statsBox.setStyle("-fx-background-color: #e8f5e9; -fx-background-radius: 10;");
        statsBox.setAlignment(Pos.CENTER_LEFT);

        VBox tableContainer = new VBox(15, lblTableTitle, statsBox, tableView);
        tableContainer.setStyle("-fx-background-color: white; -fx-background-radius: 15; -fx-border-color: #dcdde1; -fx-border-radius: 15; -fx-border-width: 2;");
        tableContainer.setPadding(new Insets(20));
        VBox.setVgrow(tableView, Priority.ALWAYS);

        return tableContainer;
    }

    private Button createStyledButton(String text, String color) {
        Button btn = new Button(text);
        btn.setStyle(String.format(
            "-fx-background-color: %s; -fx-text-fill: white; -fx-font-weight: bold; " +
            "-fx-font-size: 12px; -fx-padding: 10 20; -fx-cursor: hand; -fx-background-radius: 8;", 
            color
        ));
        btn.setMaxWidth(Double.MAX_VALUE);
        
        // Hover effect
        btn.setOnMouseEntered(e -> btn.setStyle(String.format(
            "-fx-background-color: derive(%s, -10%%); -fx-text-fill: white; -fx-font-weight: bold; " +
            "-fx-font-size: 12px; -fx-padding: 10 20; -fx-cursor: hand; -fx-background-radius: 8;", 
            color
        )));
        btn.setOnMouseExited(e -> btn.setStyle(String.format(
            "-fx-background-color: %s; -fx-text-fill: white; -fx-font-weight: bold; " +
            "-fx-font-size: 12px; -fx-padding: 10 20; -fx-cursor: hand; -fx-background-radius: 8;", 
            color
        )));
        
        return btn;
    }
    // KONFIGURASI KOLOM TABLE VIEW
    private void setupTableView() {
        TableColumn<BookingTurunan, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id_booking"));
        colId.setPrefWidth(60);
        colId.setStyle("-fx-alignment: CENTER;");

        TableColumn<BookingTurunan, String> colNama = new TableColumn<>("Nama Pelanggan");
        colNama.setCellValueFactory(new PropertyValueFactory<>("nama"));
        colNama.setPrefWidth(150);

        TableColumn<BookingTurunan, String> colAlamat = new TableColumn<>("Alamat");
        colAlamat.setCellValueFactory(new PropertyValueFactory<>("alamat"));
        colAlamat.setPrefWidth(180);

        TableColumn<BookingTurunan, String> colTanggal = new TableColumn<>("Tanggal Servis");
        colTanggal.setCellValueFactory(new PropertyValueFactory<>("hariTanggal"));
        colTanggal.setPrefWidth(120);
        colTanggal.setStyle("-fx-alignment: CENTER;");

        TableColumn<BookingTurunan, String> colBarang = new TableColumn<>("Barang");
        colBarang.setCellValueFactory(new PropertyValueFactory<>("barang"));
        colBarang.setPrefWidth(120);

        TableColumn<BookingTurunan, String> colKerusakan = new TableColumn<>("Kerusakan");
        colKerusakan.setCellValueFactory(new PropertyValueFactory<>("kerusakan"));
        colKerusakan.setPrefWidth(100);
        colKerusakan.setStyle("-fx-alignment: CENTER;");

        tableView.getColumns().addAll(colId, colNama, colAlamat, colTanggal, colBarang, colKerusakan);
        tableView.setItems(bookingList);
        tableView.setStyle("-fx-font-size: 12px;");

        // Row click listener
        tableView.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                populateForm(newSelection);
            }
        });
    }

    private void loadDataFromDatabase() {
        bookingList.clear();
        
        String sql = "SELECT id_booking, nama, alamat, tanggal, barang, kerusakan FROM booking ORDER BY id_booking DESC";
        
        try (Connection conn = DatabaseConnect.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                BookingTurunan booking = new BookingTurunan();
                booking.setId_booking(rs.getInt("id_booking"));
                booking.setNama(rs.getString("nama"));
                booking.setAlamat(rs.getString("alamat"));
                booking.setHariTanggal(rs.getString("tanggal"));
                booking.setBarang(rs.getString("barang"));
                booking.setKerusakan(rs.getString("kerusakan"));
                
                bookingList.add(booking);
            }
            
            updateStatistics();
            
        } catch (Exception e) {
            showStatus("❌ Error loading data: " + e.getMessage(), "error");
            e.printStackTrace();
        }
    }

    private void simpanBooking() {
        if (!validateInput()) return;

        String sql = "INSERT INTO booking (nama, alamat, tanggal, barang, kerusakan) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, tfNama.getText().trim());
            ps.setString(2, tfAlamat.getText().trim());
            ps.setDate(3, java.sql.Date.valueOf(dpTanggal.getValue()));
            ps.setString(4, cbBarang.getValue());
            ps.setString(5, cbKerusakan.getValue());
            
            int rows = ps.executeUpdate();

            if (rows > 0) {
                loadDataFromDatabase();
                showStatus("✅ BOOKING BERHASIL!\nData telah disimpan ke database.\nKategori Booking: Servis Elektronik\nTerimakasih atas kepercayaannya!", "success");
                clearForm();
            }

        } catch (Exception ex) {
            showStatus("❌ Error menyimpan data: " + ex.getMessage(), "error");
            ex.printStackTrace();
        }
    }

    private void updateBooking() {
        if (selectedId == -1) {
            showStatus("⚠️ Pilih data dari tabel yang akan diupdate!", "warning");
            return;
        }

        if (!validateInput()) return;

        String sql = "UPDATE booking SET nama=?, alamat=?, tanggal=?, barang=?, kerusakan=? WHERE id_booking=?";

        try (Connection conn = DatabaseConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, tfNama.getText().trim());
            ps.setString(2, tfAlamat.getText().trim());
            ps.setDate(3, java.sql.Date.valueOf(dpTanggal.getValue()));
            ps.setString(4, cbBarang.getValue());
            ps.setString(5, cbKerusakan.getValue());
            ps.setInt(6, selectedId);
            
            int rows = ps.executeUpdate();

            if (rows > 0) {
                loadDataFromDatabase();
                showStatus("✅ UPDATE BERHASIL!\nData dengan ID " + selectedId + " telah diperbarui.", "success");
                clearForm();
            }

        } catch (Exception ex) {
            showStatus("❌ Error update data: " + ex.getMessage(), "error");
            ex.printStackTrace();
        }
    }

    private void deleteBooking() {
        if (selectedId == -1) {
            showStatus("⚠️ Pilih data dari tabel yang akan dihapus!", "warning");
            return;
        }

        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Konfirmasi Hapus Data");
        confirmAlert.setHeaderText("Apakah Anda yakin ingin menghapus data ini?");
        confirmAlert.setContentText("ID: " + selectedId + "\nNama: " + tfNama.getText());

        if (confirmAlert.showAndWait().get() == ButtonType.OK) {
            String sql = "DELETE FROM booking WHERE id_booking=?";

            try (Connection conn = DatabaseConnect.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setInt(1, selectedId);
                int rows = ps.executeUpdate();

                if (rows > 0) {
                    loadDataFromDatabase();
                    showStatus("✅ HAPUS BERHASIL!\nData dengan ID " + selectedId + " telah dihapus dari database.", "success");
                    clearForm();
                }

            } catch (Exception ex) {
                showStatus("❌ Error menghapus data: " + ex.getMessage(), "error");
                ex.printStackTrace();
            }
        }
    }

    private void populateForm(BookingTurunan booking) {
        selectedId = booking.getId_booking();
        tfNama.setText(booking.getNama());
        tfAlamat.setText(booking.getAlamat());
        dpTanggal.setValue(LocalDate.parse(booking.getHariTanggal()));
        cbBarang.setValue(booking.getBarang());
        cbKerusakan.setValue(booking.getKerusakan());
        
        showStatus("📝 Data terpilih (ID: " + selectedId + ")\nSilakan edit dan klik UPDATE atau HAPUS.", "info");
    }

    private void clearForm() {
        selectedId = -1;
        tfNama.clear();
        tfAlamat.clear();
        dpTanggal.setValue(null);
        cbBarang.setValue(null);
        cbKerusakan.setValue(null);
        tableView.getSelectionModel().clearSelection();
        lblStatus.setText("");
        lblStatus.setStyle("-fx-background-color: #ecf0f1; -fx-background-radius: 8;");
    }

    private boolean validateInput() {
        if (tfNama.getText().trim().isEmpty()) {
            showStatus("⚠️ Nama pelanggan harus diisi!", "warning");
            tfNama.requestFocus();
            return false;
        }
        if (tfAlamat.getText().trim().isEmpty()) {
            showStatus("⚠️ Alamat harus diisi!", "warning");
            tfAlamat.requestFocus();
            return false;
        }
        if (dpTanggal.getValue() == null) {
            showStatus("⚠️ Tanggal servis harus dipilih!", "warning");
            dpTanggal.requestFocus();
            return false;
        }
        if (cbBarang.getValue() == null) {
            showStatus("⚠️ Barang servis harus dipilih!", "warning");
            cbBarang.requestFocus();
            return false;
        }
        if (cbKerusakan.getValue() == null) {
            showStatus("⚠️ Kondisi kerusakan harus dipilih!", "warning");
            cbKerusakan.requestFocus();
            return false;
        }
        return true;
    }

    private void showStatus(String message, String type) {
        lblStatus.setText(message);
        
        switch (type) {
            case "success":
                lblStatus.setStyle("-fx-background-color: #d5f4e6; -fx-text-fill: #27ae60; -fx-background-radius: 8; -fx-border-color: #27ae60; -fx-border-radius: 8; -fx-border-width: 2;");
                break;
            case "error":
                lblStatus.setStyle("-fx-background-color: #f8d7da; -fx-text-fill: #e74c3c; -fx-background-radius: 8; -fx-border-color: #e74c3c; -fx-border-radius: 8; -fx-border-width: 2;");
                break;
            case "warning":
                lblStatus.setStyle("-fx-background-color: #fff3cd; -fx-text-fill: #f39c12; -fx-background-radius: 8; -fx-border-color: #f39c12; -fx-border-radius: 8; -fx-border-width: 2;");
                break;
            case "info":
                lblStatus.setStyle("-fx-background-color: #d1ecf1; -fx-text-fill: #3498db; -fx-background-radius: 8; -fx-border-color: #3498db; -fx-border-radius: 8; -fx-border-width: 2;");
                break;
        }
    }

    private void updateStatistics() {
        lblTotalBooking.setText("📈 Total Booking: " + bookingList.size() + " data");
    }

    public static void main(String[] args) {
        launch(args);
    }
}