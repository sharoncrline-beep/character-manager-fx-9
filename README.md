## TP19: Sprint #8, Event Handling (v0.8)

Character Manager v0.8 menambah interaksi berbasis event di atas v0.7: hover dan pilih kartu, Esc di kolom nama, counter nama dengan tombol Simpan yang aktif bila ada isi, filter role, serta tiga perluasan Mini-Challenge (klik ganda, tombol Hapus, tooltip). Aturan bisnis tetap di Model; Controller hanya mendengar event dan meneruskan pekerjaan.

### Screenshot

| Counter nama aktif | Kartu hover |
|---|---|
| ![Counter nama aktif](docs/05-counter-nama.png) | ![Kartu hover](docs/06-kartu-hover.png) |

| Kartu terpilih | Filter aktif |
|---|---|
| ![Kartu terpilih](docs/07-kartu-terpilih.png) | ![Filter aktif](docs/08-filter-aktif.png) |

### Peta Handler

| Event | Node | Cara mendaftar | Method |
|---|---|---|---|
| ActionEvent (Simpan) | `saveButton`, `nameField` | FXML `onAction` | `handleSave()` |
| ActionEvent (Reset) | tombol Reset | FXML `onAction` | `handleReset()` |
| ActionEvent (Hapus) | `deleteButton` | FXML `onAction` | `handleDelete()` |
| ActionEvent (filter) | `filterCombo` | FXML `onAction` | `handleFilter()` |
| KeyEvent (KEY_PRESSED, Esc) | `nameField` | FXML `onKeyPressed` | `handleNameKey(KeyEvent)` |
| Perubahan teks nama | `nameField.textProperty()` | Kode `addListener` (ChangeListener) | `onNameChanged(String)` |
| MouseEvent ENTERED / EXITED | setiap Label kartu | Kode `setOnMouseEntered` / `setOnMouseExited` | `createCard()` |
| MouseEvent CLICKED (klik, klik ganda) | setiap Label kartu | Kode `setOnMouseClicked` | `createCard()`, `selectCard()` |
| Hover tooltip | setiap Label kartu | Kode `setTooltip` | `createCard()` |

### Tabel Uji (v0.8)

| No | Aksi | Hasil diharapkan | Hasil nyata | Konsep event |
|----|------|------------------|-------------|--------------|
| 1 | Arahkan pointer ke kartu, lalu keluarkan | Abu gelap saat di atas kartu, kembali normal saat keluar | Sesuai | MouseEvent ENTERED / EXITED |
| 2 | Klik kartu Arjuna | Kartu ungu, status "Dipilih: Arjuna \| WARRIOR \| Lv.5" | Sesuai | MouseEvent CLICKED |
| 3 | Arjuna terpilih, klik Merlin | Arjuna normal, Merlin terpilih, status memuat Merlin | Sesuai | State `selectedCard` |
| 4 | Klik kartu terpilih sekali lagi | Pilihan batal, status "Total: 3 karakter \| Siap" | Sesuai | Toggle pilihan |
| 5 | Hover di atas kartu terpilih | Warna tetap ungu | Sesuai | Pemeriksaan `card != selectedCard` |
| 6 | Ketik "Gan" di kolom nama | Counter "3/20", tombol Simpan aktif | Sesuai | ChangeListener |
| 7 | Hapus semua teks nama | Counter "0/20", tombol Simpan nonaktif | Sesuai | ChangeListener |
| 8 | Isi "Al", Simpan (error), ketik satu huruf | Pesan dan border error hilang saat mengetik | Sesuai | Listener + `clearMessage()` |
| 9 | Isi form sebagian, klik kolom nama, tekan Esc | Nama kosong, role awal, level 1, counter 0/20, pesan hilang | Sesuai (percobaan pertama Esc saat fokus di kolom Level tidak mengosongkan form, lihat kasus 14) | KeyEvent KEY_PRESSED |
| 10 | Nama kosong, tekan Enter di kolom nama | "Nama wajib diisi" (tombol nonaktif, Enter tetap melewati validasi) | Sesuai | Validasi tetap di controller |
| 11 | Pilih filter MAGE | Hanya Merlin, header "1 dari 3 karakter", status total tetap 3 | Sesuai | ActionEvent + `findByType()` |
| 12 | Filter MAGE aktif, simpan "Gandalf" role WARRIOR | Tersimpan, tidak tampil, header "1 dari 4 karakter" | Sesuai | `refreshList()` menghormati filter |
| 13 | Kembalikan filter ke SEMUA | Semua kartu, termasuk Gandalf, tampil | Sesuai | `visibleCharacters()` |
| 14 | (Kasus sendiri) Isi form sebagian, fokus di kolom Level, tekan Esc | Form tidak berubah, karena handler Esc hanya dipasang di `nameField` | Form tidak berubah | KeyEvent hanya mengenai node yang fokus |
| 15 | (Kasus sendiri) Pilih filter HEALER (belum ada karakter) | Daftar kosong, header "0 dari 3 karakter" | Sesuai | ActionEvent + `findByType()` mengembalikan list kosong |
| 16 | (Mini-Challenge) Pilih kartu Athena, klik Hapus | Athena hilang, header "2 karakter", rata-rata level berubah, tombol Hapus nonaktif lagi | Sesuai | ActionEvent + `removeCharacter` di Model |
| 17 | (Mini-Challenge) Filter MAGE, hapus Merlin | Merlin hilang, header "0 dari 1 karakter" | Sesuai | Hapus menghormati filter |
| 18 | (Mini-Challenge) Diamkan pointer di atas kartu | Tooltip "HP: ... \| ATK: ..." muncul | Sesuai | Hover (Tooltip) |

### Regresi Matriks v0.7

Seluruh 12 kasus matriks v0.7 dijalankan ulang di v0.8 (nama kosong, terlalu pendek, berisi angka, duplikat, spasi di tepi, level bukan angka, level 0 dan 100, data valid, Enter di kolom nama, Reset, dan nama 21 karakter). **Semua lulus** dan pesan error sama persis dengan v0.7. Satu perbedaan cara uji: tombol Simpan kini nonaktif saat nama kosong, sehingga kasus nama kosong diuji dengan menekan Enter di kolom nama; hasilnya tetap "Nama wajib diisi". Tidak ada bug yang ditemukan.

### Mini-Challenge

| Fitur | Event | Model | View | Controller |
|-------|-------|-------|------|------------|
| Klik ganda: salin nama ke kolom nama dan fokus ke sana | MouseEvent CLICKED, dibedakan dengan `getClickCount()` | - | `nameField` terisi dan mendapat fokus | `createCard()`: klik ke-2 menyalin nama; klik tunggal tetap memanggil `selectCard()` |
| Tombol Hapus | ActionEvent (`onAction="#handleDelete"`) | `removeCharacter(String)` yang menghapus data | Tombol `deleteButton` di FXML | `handleDelete()` memanggil Model lalu `refreshList()`; tombol aktif hanya saat ada kartu terpilih (diatur di `selectCard()` dan `refreshList()`) |
| Tooltip HP dan ATK (perilaku pilihan sendiri) | Hover pada kartu, ditangani JavaFX di dalam `Tooltip` | `getHitPoints()` dan `getAttackPower()` menyediakan nilai | Kotak tooltip yang tampil | `createCard()` memasang tooltip dan menyusun teksnya |

Catatan klik ganda: klik pertama dari sebuah klik ganda sudah memanggil `selectCard()`. Karena itu klik kedua hanya menyalin nama; kalau ia juga memanggil `selectCard()`, kartu yang sama akan batal terpilih.

Catatan Hapus: Controller tidak memanipulasi list sendiri. Ia menyerahkan nama karakter ke Model, lalu meminta daftar digambar ulang.

### Bukti Model Berubah Terkendali

Pada sprint ini Model bertambah dua method: `findByType(CharacterType)` untuk filter role dan overload `removeCharacter(String)` untuk tombol Hapus. Bagian lain Model tidak berubah.

Perintah:

```bash
diff -r --exclude=ModelCheck.java "/d/CharacterManager/src/com/unpri/charactermanager/model" "src/main/java/com/unpri/charactermanager/model"
```

Hasil:

```
```text
Hasil perbandingan menggunakan perintah diff:

1. Character.java
   - Terdapat perbedaan satu baris kosong.
   - File pada direktori project JavaFX memiliki newline di akhir file.

2. CharacterManager.java
   - Pada Model project JavaFX terdapat method tambahan removeCharacter(String name).
   - Terdapat method tambahan findByType(CharacterType type) untuk mencari karakter berdasarkan tipe.
   - Kedua method tersebut tidak ditemukan pada Model lama.

Kesimpulan:
Hasil diff menunjukkan bahwa terdapat beberapa perbedaan antara Model lama dan Model pada project JavaFX. Perbedaan tersebut meliputi penambahan method pada CharacterManager.java serta perbedaan format akhir file Character.java. Oleh karena itu, Model belum sepenuhnya identik dengan versi sebelumnya.
```
```

### Analisis (Google Docs)

Bagian D dikerjakan di Google Docs: https://docs.google.com/document/d/17vGlXWf6gbG0lt5_8p_ZuPlq9kF0IIQrrkjn5o_sgTA/edit?tab=t.0