package com.unpri.charactermanager.view;

import com.unpri.charactermanager.model.Character;
import com.unpri.charactermanager.model.CharacterManager;
import com.unpri.charactermanager.model.CharacterType;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

/** Controller untuk CharacterView.fxml: mengatur alur View dan Model, tanpa aturan bisnis. */
public class CharacterController {

    // Diisi otomatis oleh FXMLLoader: nama HARUS sama dengan fx:id di FXML
    @FXML private Label countLabel;
    @FXML private TextField nameField;
    @FXML private ComboBox<CharacterType> typeCombo;
    @FXML private Spinner<Integer> levelSpinner;
    @FXML private Label messageLabel;
    @FXML private VBox cardsBox;
    @FXML private Label statusLabel;
    @FXML private Label avgLevelLabel;

    private CharacterManager manager;                         // Model, diserahkan oleh Application

    /** Dipanggil FXMLLoader setelah semua field @FXML terisi. */
    @FXML
    private void initialize() {
        typeCombo.getItems().setAll(CharacterType.values());  // isi pilihan role dari enum
        typeCombo.getSelectionModel().selectFirst();          // pilihan awal = role pertama
        levelSpinner.setValueFactory(
                new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 99, 1)); // level 1-99, awal 1
        clearMessage();
    }
        /** Dipanggil Application setelah FXML dimuat: menyerahkan Model lalu menggambar daftar. */
    public void setManager(CharacterManager manager) {
        this.manager = manager;
        refreshList();
    }

    /** Membangun ulang kartu dari data Model dan memperbarui penghitung dan bar status. */
    private void refreshList() {
        cardsBox.getChildren().clear();
        for (Character c : manager.getAllCharacters()) {
            cardsBox.getChildren().add(createCard(c));
        }
        int total = manager.getTotalCharacters();
        countLabel.setText(total + " karakter");
        statusLabel.setText("Total: " + total + " karakter  |  Siap");
        avgLevelLabel.setText(String.format("Rata-rata level: %.1f", manager.getAverageLevel()));
    }

    private Label createCard(Character c) {
        String info = c.getName() + " | " + c.getType()
                    + " | Lv." + c.getLevel()
                    + " | HP:" + c.getHitPoints()
                    + " | ATK:" + c.getAttackPower();
        Label card = new Label(info);
        card.setMaxWidth(Double.MAX_VALUE);
        card.setStyle("-fx-background-color: #dfe6e9; -fx-background-radius: 6; -fx-padding: 8 12;");
        return card;
    }

    private void clearMessage() {
        messageLabel.setText(" ");
        messageLabel.setStyle("");
        nameField.setStyle("");
        levelSpinner.setStyle("");
    }
}