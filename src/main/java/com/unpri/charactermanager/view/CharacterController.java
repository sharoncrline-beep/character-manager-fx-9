package com.unpri.charactermanager.view;

import javafx.scene.control.Button;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

import javafx.scene.control.Tooltip;
import javafx.scene.control.Control;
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
    @FXML private ComboBox<String> filterCombo;
    @FXML private Label nameCounter;
    @FXML private Button saveButton;
    @FXML private Button deleteButton;

    private static final String ALL_ROLES = "SEMUA";

    private CharacterManager manager;                         // Model, diserahkan oleh Application

    // Konstanta gaya kartu
private static final String BASE = "-fx-background-radius: 6; -fx-padding: 8 12;";
private static final String CARD_NORMAL   = "-fx-background-color: #dfe6e9; " + BASE;
private static final String CARD_HOVER    = "-fx-background-color: #b2bec3; " + BASE;
private static final String CARD_SELECTED = "-fx-background-color: #6c5ce7; -fx-text-fill: white; " + BASE;

private Label selectedCard; // kartu terpilih (null = tidak ada)
private Character selectedCharacter;

    /** Dipanggil FXMLLoader setelah semua field @FXML terisi. */
@FXML
private void initialize() {
    typeCombo.getItems().setAll(CharacterType.values());
    typeCombo.getSelectionModel().selectFirst();

    levelSpinner.setValueFactory(
            new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 100, 1));

    filterCombo.getItems().clear();
    filterCombo.getItems().add(ALL_ROLES);

    for (CharacterType role : CharacterType.values()) {
        filterCombo.getItems().add(role.name());
    }

    filterCombo.getSelectionModel().selectFirst();

    saveButton.setDisable(true);

    nameField.textProperty().addListener((observable, oldText, newText) -> {
        onNameChanged(newText);
    });

    clearMessage();
}
private void onNameChanged(String newText) {
    nameCounter.setText(newText.length() + "/20");

    saveButton.setDisable(newText.trim().isEmpty());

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
        selectedCard = null;
        selectedCharacter = null;
        deleteButton.setDisable(true);

    java.util.List<Character> visible = visibleCharacters();

    for (Character c : visible) {
        cardsBox.getChildren().add(createCard(c));
    }

    int total = manager.getTotalCharacters();

    countLabel.setText(visible.size() + " dari " + total + " karakter");

    statusLabel.setText("Total: " + total + " karakter | Siap");
    avgLevelLabel.setText(String.format(
            "Rata-rata level: %.1f", manager.getAverageLevel()));
}

    private Label createCard(Character c) {
    String info = c.getName() + " | " + c.getType()
                + " | Lv." + c.getLevel()
                + " | HP:" + c.getHitPoints()
                + " | ATK:" + c.getAttackPower();

    Label card = new Label(info);
    card.setMaxWidth(Double.MAX_VALUE);
    card.setStyle(CARD_NORMAL);

    Tooltip tooltip = new Tooltip(
        "HP: " + c.getHitPoints()
        + "\nATK: " + c.getAttackPower()
);

Tooltip.install(card, tooltip);

    card.setOnMouseEntered(e -> {
        if (card != selectedCard) card.setStyle(CARD_HOVER);
    });

    card.setOnMouseExited(e -> {
        if (card != selectedCard) card.setStyle(CARD_NORMAL);
    });

    card.setOnMouseClicked(e -> {
        if (e.getClickCount() == 2) {
            nameField.setText(c.getName());
            nameField.requestFocus();
        } else if (e.getClickCount() == 1) {
            selectCard(card, c);
        }
    });

    return card;
}

private void selectCard(Label card, Character c) {
    if (selectedCard != null) {
        selectedCard.setStyle(CARD_NORMAL);
    }

    if (selectedCard == card) {
        selectedCard = null;
        selectedCharacter = null;
        deleteButton.setDisable(true);
        statusLabel.setText("Total: " + manager.getTotalCharacters() + " karakter | Siap");
        return;
    }

    selectedCard = card;
    selectedCharacter = c;
    card.setStyle(CARD_SELECTED);
    deleteButton.setDisable(false);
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

        if (level < 1 || level > 99) {
        showError("Level harus 1-99", levelSpinner);
        return;
        }

        CharacterType role = typeCombo.getValue();

        try {
            manager.addCharacter(new Character(name, role, level));
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage(), levelSpinner);
            return;
        }

        resetForm();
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

    private void resetForm() {
    nameField.clear();
    typeCombo.getSelectionModel().selectFirst();
    levelSpinner.getValueFactory().setValue(1);
    levelSpinner.getEditor().setText("1");
    clearMessage();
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

    @FXML
    private void handleNameKey(KeyEvent event) {
        if (event.getCode() == KeyCode.ESCAPE) {
            resetForm();
            event.consume();
    }
}

        /** Dari onAction="#handleReset": kosongkan input dan pesan, tanpa menyimpan. */
    @FXML
    private void handleReset() {
        clearMessage();
        resetForm();
        nameField.requestFocus();

    }
    @FXML
    private void handleDelete() {
        if (selectedCharacter == null) {
            return;
        }

        String deletedName = selectedCharacter.getName();

        manager.removeCharacter(deletedName);

        selectedCard = null;
        selectedCharacter = null;
        deleteButton.setDisable(true);

        refreshList();

        statusLabel.setText("Karakter " + deletedName + " berhasil dihapus");
    }
    private void clearMessage() { 
        messageLabel.setText(" ");
        messageLabel.setStyle("");
        nameField.setStyle("");
        levelSpinner.setStyle("");
    }

    @FXML
    private void handleFilter() {
        if (manager == null) {
            return;
    }

    refreshList();
}

private java.util.List<Character> visibleCharacters() {
    String choice = filterCombo.getValue();

    if (choice == null || ALL_ROLES.equals(choice)) {
        return manager.getAllCharacters();
    }

    return manager.findByType(CharacterType.valueOf(choice));
}
}