package bd.edu.seu.dresscollection;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;

import java.io.File;
import java.net.URL;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ResourceBundle;

public class DressFormController implements Initializable {

    // ডাটাবেজ কানেকশনের জন্য তথ্য
    private static final String DB_URL = "jdbc:mysql://localhost/dress_collection_db";
    private static final String USER = "root";
    private static final String PASSWORD = "mymacbookm1"; // অনুগ্রহ করে আপনার নিজের পাসওয়ার্ড দিন

    // FXML Components
    @FXML
    private TextField dressNameField;
    @FXML
    private ChoiceBox<String> dressTypeChoiceBox;
    @FXML
    private ChoiceBox<String> sizeChoiseBox; // FXML-এ টাইপো অনুযায়ী নাম
    @FXML
    private ColorPicker dressColorPicker;
    @FXML
    private Slider priceSlider;
    @FXML
    private TextArea dressDetailsField;
    @FXML
    private DatePicker datePicker;
    @FXML
    private TextField quantitySpinner;
    @FXML
    private PasswordField discountCodeField;
    @FXML
    private ToggleGroup genderGroup;
    @FXML
    private CheckBox checkerBox;
    @FXML
    private ImageView imageView;

    // Error Labels
    @FXML
    private Label nameError;
    @FXML
    private Label typeError;
    // ... অন্যান্য error label গুলোও এখানে @FXML দিয়ে যুক্ত করতে পারেন

    private String imagePath; // আপলোড করা ছবির পাথ রাখার জন্য

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        // ChoiceBox গুলোকে ডেটা দিয়ে পপুলেট করা
        dressTypeChoiceBox.getItems().addAll("Hoodie", "Sweater", "T-Shirt", "Jacket");
        dressTypeChoiceBox.setValue("Hoodie"); // ডিফল্ট ভ্যালু

        sizeChoiseBox.getItems().addAll("S", "M", "L", "XL", "XXL");
        sizeChoiseBox.setValue("M"); // ডিফল্ট ভ্যালু
    }

    @FXML
    void saveEvent(ActionEvent event) {
        // আগের error মেসেজ মুছে ফেলা
        clearErrors();

        // ফর্ম থেকে ডেটা সংগ্রহ করা
        String name = dressNameField.getText();
        String type = dressTypeChoiceBox.getValue();
        String size = sizeChoiseBox.getValue();
        Color color = dressColorPicker.getValue();
        double price = priceSlider.getValue();
        String details = dressDetailsField.getText();
        LocalDate date = datePicker.getValue();
        String quantityText = quantitySpinner.getText();
        String discountCode = discountCodeField.getText();
        RadioButton selectedGenderRadio = (RadioButton) genderGroup.getSelectedToggle();
        boolean isBoosted = checkerBox.isSelected();

        // Validation
        boolean hasError = false;
        if (name.isEmpty()) {
            nameError.setText("Name is required.");
            hasError = true;
        }
        if (date == null) {
            // dateError.setText("Date is required."); // dateError লেবেলটি FXML-এ যুক্ত করতে হবে
            hasError = true;
        }
        // ... অন্যান্য 필্ডের জন্য validation যোগ করুন

        if (hasError) {
            return; // কোনো error থাকলে আর এগোবে না
        }

        int quantity = 0;
        try {
            quantity = Integer.parseInt(quantityText);
        } catch (NumberFormatException e) {
            // qunatityError.setText("Invalid quantity."); // qunatityError লেবেলটি FXML-এ যুক্ত করতে হবে
            return;
        }

        String gender = selectedGenderRadio != null ? selectedGenderRadio.getText() : "";
        String colorHex = String.format("#%02x%02x%02x",
                (int) (color.getRed() * 255),
                (int) (color.getGreen() * 255),
                (int) (color.getBlue() * 255));

        // ডাটাবেজে ডেটা Insert করার কোড
        String sql = "INSERT INTO dresses (name, type, color, gender, price, size, discount_code, quantity, purchase_date, details, boosted, image_path) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, name);
            pstmt.setString(2, type);
            pstmt.setString(3, colorHex);
            pstmt.setString(4, gender);
            pstmt.setDouble(5, price);
            pstmt.setString(6, size);
            pstmt.setString(7, discountCode);
            pstmt.setInt(8, quantity);
            pstmt.setString(9, date.toString());
            pstmt.setString(10, details);
            pstmt.setBoolean(11, isBoosted);
            pstmt.setString(12, imagePath);

            pstmt.executeUpdate();

            // সফলভাবে সেভ হলে একটি Alert দেখানো
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Success");
            alert.setHeaderText("Data Saved");
            alert.setContentText("Dress information has been saved to the database successfully!");
            alert.showAndWait();

            clearForm();

        } catch (SQLException e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Database Error");
            alert.setHeaderText("Could not save data");
            alert.setContentText("An error occurred while saving data to the database.");
            alert.showAndWait();
        }
    }

    @FXML
    void listEvent(ActionEvent event) {
        // এই মেথডটি dress collection list (TableView) scene-এ ফেরত নিয়ে যাবে
        // আপনার সিন চেঞ্জ করার কোড এখানে লিখুন, যেমন:
        // HelloApplication.cng("dressCollection.fxml", 600, 600);
    }

    @FXML
    void uploadEvetn(ActionEvent event) { // FXML-এ টাইপো অনুযায়ী নাম
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Open Image File");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.gif")
        );

        File selectedFile = fileChooser.showOpenDialog(null);

        if (selectedFile != null) {
            imagePath = selectedFile.getAbsolutePath();
            Image image = new Image(selectedFile.toURI().toString());
            imageView.setImage(image);
        }
    }

    private void clearForm() {
        dressNameField.clear();
        dressTypeChoiceBox.setValue("Hoodie");
        sizeChoiseBox.setValue("M");
        dressColorPicker.setValue(Color.WHITE);
        priceSlider.setValue(500);
        dressDetailsField.clear();
        datePicker.setValue(null);
        quantitySpinner.clear();
        discountCodeField.clear();
        if (genderGroup.getSelectedToggle() != null) {
            genderGroup.getSelectedToggle().setSelected(false);
        }
        checkerBox.setSelected(false);
        imageView.setImage(null);
        imagePath = null;
    }

    private void clearErrors() {
        nameError.setText("");
        // ... অন্যান্য error লেবেলও খালি করে দিন
    }
}