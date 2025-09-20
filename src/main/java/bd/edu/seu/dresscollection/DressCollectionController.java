package bd.edu.seu.dresscollection;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.paint.Color;

import java.io.File;
import java.net.URL;
import java.sql.*;
import java.util.ResourceBundle;

public class DressCollectionController implements Initializable {

    // ডাটাবেজ কানেকশনের জন্য তথ্য
    private static final String DB_URL = "jdbc:mysql://localhost/dress_collection_db";
    private static final String USER = "root";
    private static final String PASSWORD = "mymacbookm1"; // অনুগ্রহ করে আপনার নিজের পাসওয়ার্ড দিন

    // FXML Components
    @FXML
    public Button backEvent;
    @FXML
    public Label boostinglav;
    @FXML
    public TableColumn<Dress, Boolean> bostedCol;
    @FXML
    public TableColumn<Dress, String> colorCol;
    @FXML
    public Label colorLev;
    @FXML
    public TableColumn<Dress, String> dateCol;
    @FXML
    public Label dateLav;
    @FXML
    public Label detailsLav;
    @FXML
    public Label disCodeLav;
    @FXML
    public Label genderLav;
    @FXML
    public TableColumn<Dress, String> nameCol;
    @FXML
    public Label nameLav;
    @FXML
    public TableColumn<Dress, Number> priceCol;
    @FXML
    public Label priceLav;
    @FXML
    public TableColumn<Dress, Number> quantityCol;
    @FXML
    public Label quantityLav;
    @FXML
    public TextField serachField;
    @FXML
    public Label sizeLav;
    @FXML
    public TableView<Dress> tableView;
    @FXML
    public TableColumn<Dress, String> typeCol;
    @FXML
    public Label typeLav;
    @FXML
    private ImageView imageView;

    private Dress selectedDress;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        // টেবিলের কলামগুলোকে Dress ক্লাসের property-এর সাথে বাইন্ড করা
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        typeCol.setCellValueFactory(new PropertyValueFactory<>("type"));
        colorCol.setCellValueFactory(new PropertyValueFactory<>("color"));
        priceCol.setCellValueFactory(new PropertyValueFactory<>("price"));
        dateCol.setCellValueFactory(new PropertyValueFactory<>("date"));
        quantityCol.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        bostedCol.setCellValueFactory(new PropertyValueFactory<>("checkBox"));

        // ডাটাবেজ থেকে তথ্য লোড করে টেবিলে দেখানো
        loadDressesFromDatabase();

        // টেবিলের কোনো Row সিলেক্ট করলে তার তথ্য ডানদিকে দেখানোর জন্য Listener
        tableView.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                selectedDress = newValue;
                displayDressDetails(newValue);
            }
        });

        // সার্চ ফিল্ডে টাইপ করার সাথে সাথে টেবিল ফিল্টার করার জন্য Listener
        serachField.textProperty().addListener((observable, oldValue, newValue) -> {
            filterDressesByName(newValue);
        });
    }

    // ডাটাবেজ থেকে সব ড্রেসের তথ্য লোড করার মেথড
    private void loadDressesFromDatabase() {
        ObservableList<Dress> dresses = FXCollections.observableArrayList();
        String sql = "SELECT * FROM dresses";

        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                Dress dress = new Dress(
                        rs.getString("name"),
                        rs.getString("type"),
                        rs.getString("color"),
                        rs.getString("gender"),
                        rs.getDouble("price"),
                        rs.getString("size"),
                        rs.getString("discount_code"),
                        rs.getInt("quantity"),
                        rs.getString("purchase_date"),
                        rs.getString("details"),
                        rs.getBoolean("boosted"),
                        rs.getString("image_path")
                );
                dress.setId(rs.getInt("id")); // Update ও Delete এর জন্য id সেট করা জরুরি
                dresses.add(dress);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        tableView.setItems(dresses);
    }

    // নাম দিয়ে ড্রেস খোঁজার (Filter) মেথড
    private void filterDressesByName(String searchText) {
        if (searchText == null || searchText.isEmpty()) {
            loadDressesFromDatabase(); // সার্চ বক্স খালি থাকলে সব ডেটা দেখাও
            return;
        }

        ObservableList<Dress> filteredList = FXCollections.observableArrayList();
        String sql = "SELECT * FROM dresses WHERE name LIKE ?";

        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, "%" + searchText + "%");
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Dress dress = new Dress(
                        rs.getString("name"),
                        rs.getString("type"),
                        rs.getString("color"),
                        rs.getString("gender"),
                        rs.getDouble("price"),
                        rs.getString("size"),
                        rs.getString("discount_code"),
                        rs.getInt("quantity"),
                        rs.getString("purchase_date"),
                        rs.getString("details"),
                        rs.getBoolean("boosted"),
                        rs.getString("image_path")
                );
                dress.setId(rs.getInt("id"));
                filteredList.add(dress);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        tableView.setItems(filteredList);
    }

    // সিলেক্ট করা ড্রেসের বিস্তারিত তথ্য ডানদিকের প্যানেলে দেখানোর মেথড
    private void displayDressDetails(Dress dress) {
        nameLav.setText("Dress Name: " + dress.getName());
        typeLav.setText("Dress Type: " + dress.getType());
        sizeLav.setText("Size: " + dress.getSize());
        colorLev.setText("Color: " + dress.getColor());
        priceLav.setText("Price: " + dress.getPrice());
        detailsLav.setText("Details: " + dress.getDetails());
        dateLav.setText("Purchase Date: " + dress.getDate());
        genderLav.setText("Gender: " + dress.getGender());
        boostinglav.setText("Facebook Boosting: " + (dress.isCheckBox() ? "Yes" : "No"));

        if (dress.getQuantity() < 10) {
            quantityLav.setTextFill(Color.RED);
        } else {
            quantityLav.setTextFill(Color.BLACK);
        }
        quantityLav.setText("Available Quantity: " + dress.getQuantity());
        disCodeLav.setText("Discount Code: *******");

        // ছবি দেখানো
        if (dress.getImagePath() != null && !dress.getImagePath().isEmpty()) {
            File imgFile = new File(dress.getImagePath());
            if (imgFile.exists()) {
                imageView.setImage(new Image(imgFile.toURI().toString()));
            } else {
                imageView.setImage(null);
            }
        } else {
            imageView.setImage(null);
        }
    }

    // ড্রেসের তথ্য আপডেট করার ইভেন্ট (Update Button)
    @FXML
    void updateEvent(ActionEvent event) {
        if (selectedDress == null) {
            new Alert(Alert.AlertType.WARNING, "Please select a dress to update.").show();
            return;
        }

        // এখানে আপনি একটি নতুন উইন্ডো বা ডায়ালগ বক্স খুলে ইউজারের কাছ থেকে নতুন তথ্য নিতে পারেন
        // আপাতত আমরা একটি ডেমো আপডেটের কোড লিখছি (যেমন: quantity আপডেট)
        int newQuantity = selectedDress.getQuantity() - 1; // উদাহরণস্বরূপ, পরিমাণ ১ কমানো হলো

        String sql = "UPDATE dresses SET quantity = ? WHERE id = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, newQuantity);
            pstmt.setInt(2, selectedDress.getId());

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                System.out.println("Update successful!");
                loadDressesFromDatabase(); // টেবিল রিফ্রেশ
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ড্রেসের তথ্য ডিলিট করার ইভেন্ট (Delete Button)
    @FXML
    void deleteEvent(ActionEvent event) {
        if (selectedDress == null) {
            new Alert(Alert.AlertType.WARNING, "Please select a dress to delete.").show();
            return;
        }

        String sql = "DELETE FROM dresses WHERE id = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, selectedDress.getId());
            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                System.out.println("Delete successful!");
                loadDressesFromDatabase(); // টেবিল রিফ্রেশ
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    void showEvent(ActionEvent event) {
        if (selectedDress != null) {
            disCodeLav.setText("Discount Code: " + selectedDress.getDiscount());
        }
    }

    @FXML
    void backEvent(ActionEvent event) {
        // HelloApplication.cng("dressForm.fxml", 500, 500);
    }
}