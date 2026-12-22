package com.unpri.charactermanager.view;

import javafx.scene.control.Control;
import javafx.scene.control.Button;
import com.unpri.charactermanager.model.Character;
import com.unpri.charactermanager.model.CharacterManager;
import com.unpri.charactermanager.model.CharacterType;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.VBox;
import java.util.List;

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
    @FXML private Label nameCounter;
    @FXML private Button saveButton;
    @FXML private Button deleteButton;
    @FXML private ComboBox<String> filterCombo;


    private CharacterManager manager;                         // Model, diserahkan oleh Application
    private static final String BASE = "-fx-background-radius: 6; -fx-padding: 8 12;";
    private static final String ALL_ROLES = "SEMUA";
    private static final String CARD_NORMAL   = "-fx-background-color: #dfe6e9; " + BASE;
    private static final String CARD_HOVER    = "-fx-background-color: #b2bec3; " + BASE;
    private static final String CARD_SELECTED = "-fx-background-color: #6c5ce7; -fx-text-fill: white; " + BASE;
    private Label selectedCard;          // kartu terpilih (null = tidak ada)
    private Character selectedCharacter;     // data karakter dari kartu terpilih (null = tidak ada)

    /** Dipanggil FXMLLoader setelah semua field @FXML terisi. */
    @FXML
    private void initialize() {
        typeCombo.getItems().setAll(CharacterType.values());  // isi pilihan role dari enum
        typeCombo.getSelectionModel().selectFirst();          // pilihan awal = role pertama
        levelSpinner.setValueFactory(
                new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 99, 1)); // level 1-99, awal 1

            saveButton.setDisable(true);                                 // nama masih kosong
            deleteButton.setDisable(true);                               // belum ada kartu terpilih
                
                filterCombo.getItems().add(ALL_ROLES);                       // pilihan pertama: tampilkan semua
        for (CharacterType type : CharacterType.values()) {
            filterCombo.getItems().add(type.name());                 // satu pilihan per role
        }
        filterCombo.getSelectionModel().selectFirst();
                nameField.textProperty().addListener(                        // LISTENER: dipanggil tiap teks berubah
                        (observable, oldText, newText) -> onNameChanged(newText));
                clearMessage();
    }

        /** Dipanggil listener setiap isi kolom nama berubah. */
    private void onNameChanged(String newText) {
        nameCounter.setText(newText.length() + "/20");           // counter langsung
        saveButton.setDisable(newText.trim().isEmpty());         // aktif hanya bila ada isi
        clearMessage();                                          // error lama hilang saat mengetik
    }
        /** Dipanggil Application setelah FXML dimuat: menyerahkan Model lalu menggambar daftar. */
    public void setManager(CharacterManager manager) {
        this.manager = manager;
        refreshList();
    }

        /** Membangun ulang kartu dari data Model dan memperbarui penghitung dan bar status. */
    private void refreshList() {
        cardsBox.getChildren().clear();
        selectedCard = null;                                         // kartu lama sudah dibuang
        selectedCharacter = null;
        deleteButton.setDisable(true);
        List<Character> visible = visibleCharacters();
        for (Character c : visible) {
            cardsBox.getChildren().add(createCard(c));
        }
        int total = manager.getTotalCharacters();
        countLabel.setText(visible.size() == total
                ? total + " karakter"
                : visible.size() + " dari " + total + " karakter");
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
        card.setStyle(CARD_NORMAL);

        card.setOnMouseEntered(e -> {                                // pointer masuk
            if (card != selectedCard) card.setStyle(CARD_HOVER);
        });
        card.setOnMouseExited(e -> {                                 // pointer keluar
            if (card != selectedCard) card.setStyle(CARD_NORMAL);
        });
               card.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {                            // klik ganda: salin nama ke form
                nameField.setText(c.getName());
                nameField.requestFocus();
                nameField.end();                                     // kursor di akhir teks
            } else {                                                 // klik tunggal: pilih kartu
                selectCard(card, c);
            }
        });
        card.setTooltip(new Tooltip("HP: " + c.getHitPoints() + "  |  ATK: " + c.getAttackPower()));
        return card;
    }

            private void selectCard(Label card, Character c) {
        if (selectedCard != null) {
            selectedCard.setStyle(CARD_NORMAL);                      // kartu lama kembali normal
        }
        if (selectedCard == card) {                                  // klik kartu yang sama = batalkan pilihan
            selectedCard = null;
            selectedCharacter = null;
            deleteButton.setDisable(true);
            statusLabel.setText("Total: " + manager.getTotalCharacters() + " karakter  |  Siap");
            return;
        }
        selectedCard = card;
        selectedCharacter = c;
        deleteButton.setDisable(false);
        card.setStyle(CARD_SELECTED);
        statusLabel.setText("Dipilih: " + c.getName() + " | " + c.getType() + " | Lv." + c.getLevel());
    }

        /** Dari onAction="#handleSave": baca, bersihkan, validasi, serahkan ke Model. */
    @FXML
    private void handleSave() {
        clearMessage();

        String name = nameField.getText().trim();
        String problem = validateName(name);
        if (problem != null) {
            showError(problem, nameField);
            nameField.requestFocus();
            return;
        }

        int level;
        try {
            level = Integer.parseInt(levelSpinner.getEditor().getText().trim());
        } catch (NumberFormatException ex) {
            showError("Level harus berupa angka", levelSpinner);
            return;
        }

        CharacterType role = typeCombo.getValue();

        try {
            manager.addCharacter(new Character(name, role, level));
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage(), levelSpinner);
            return;
        }

        resetInputs();
        showSuccess("Tersimpan: " + name);
        nameField.requestFocus();
        refreshList();
    }

    /** Mengembalikan pesan error pertama, atau null bila nama lolos. Hanya MEMERIKSA. */
    private String validateName(String name) {
        if (name.isEmpty())                 return "Nama wajib diisi";
        if (name.length() < 3 || name.length() > 20)
                                            return "Nama harus 3-20 karakter";
        if (!name.matches("[A-Za-z ]+"))    return "Nama hanya huruf dan spasi";
        if (manager.isNameTaken(name))      return "Nama sudah dipakai";
        return null;
    }

    private void resetInputs() {
        nameField.clear();
        typeCombo.getSelectionModel().selectFirst();
        levelSpinner.getValueFactory().setValue(1);
        levelSpinner.getEditor().setText("1");
    }

    private void showError(String text, Control source) {
        messageLabel.setText(text);
        messageLabel.setStyle("-fx-text-fill: #d63031;");
        source.setStyle("-fx-border-color: #d63031; -fx-border-width: 2;");
    }

    private void showSuccess(String text) {
        messageLabel.setText(text);
        messageLabel.setStyle("-fx-text-fill: #0a8f6a;");
    }

        /** Dari onAction="#handleReset": kosongkan input dan pesan, tanpa menyimpan. */
    @FXML
    private void handleReset() {
        clearMessage();
        resetInputs();
        nameField.requestFocus();

    }

        /** Dari onKeyPressed="#handleNameKey" di FXML. */
    @FXML
    private void handleNameKey(KeyEvent event) {
        if (event.getCode() == KeyCode.ESCAPE) {                 // Esc = batalkan isian
            handleReset();
            event.consume();
        }
    }

        /** Dari onAction="#handleDelete": minta Model menghapus karakter terpilih, lalu gambar ulang. */
    @FXML
    private void handleDelete() {
        if (selectedCharacter == null) {
            return;
        }
        manager.removeCharacter(selectedCharacter);                  // penghapusan dikerjakan Model
        refreshList();
    }   
    
    /** Dari onAction="#handleFilter" pada filterCombo. */

    @FXML
    private void handleFilter() {
        if (manager == null) {                                       // bisa terpicu saat initialize(), sebelum setManager()
            return;
        }
        refreshList();
    }

    /** Daftar yang ditampilkan sesuai filter; pencarian per role dilakukan oleh Model. */
    private List<Character> visibleCharacters() {
        String choice = filterCombo.getValue();
        if (choice == null || ALL_ROLES.equals(choice)) {
            return manager.getAllCharacters();
        }
        return manager.findByType(CharacterType.valueOf(choice));
    }
    
    private void clearMessage() { 
        messageLabel.setText(" ");
        messageLabel.setStyle("");
        nameField.setStyle("");
        levelSpinner.setStyle("");
    }
}