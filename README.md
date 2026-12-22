## TP19 — Event Handling (Sprint #8)

### 1. Screenshot Pengujian

Dokumentasi berikut menunjukkan hasil implementasi event handling pada aplikasi Character Manager FX.

**a. Counter Nama Aktif**

Counter menunjukkan jumlah karakter yang diketik pada kolom nama. Tombol Simpan aktif ketika kolom nama berisi teks.

![Counter Nama Aktif](docs/01-counter-nama.png)

**b. Kartu Hover**

Ketika pointer diarahkan ke kartu karakter, kartu menampilkan efek hover dan tooltip yang berisi informasi HP dan ATK karakter.

![Kartu Hover](docs/02-kartu-hover.png)

**c. Kartu Terpilih dengan Status Detail**

Ketika kartu karakter diklik, kartu berubah menjadi warna terpilih dan status menampilkan informasi nama, role, serta level karakter.

![Kartu Terpilih](docs/03-kartu-terpilih.png)

**d. Filter Aktif**

Filter digunakan untuk menampilkan karakter berdasarkan role. Header menampilkan jumlah karakter yang terlihat dibandingkan jumlah seluruh karakter.

![Filter Aktif](docs/04-filter-aktif.png)

### 2. Tabel Pengujian Event Handling

### 2. Tabel Pengujian Event Handling

**Pengujian 1 — Hover Kartu**

- **Aksi:** Arahkan pointer ke kartu karakter, kemudian arahkan keluar.
- **Hasil yang diharapkan:** Kartu berubah warna saat pointer diarahkan dan kembali normal ketika pointer keluar.
- **Hasil aktual:** Kartu berhasil berubah warna saat hover dan kembali normal.
- **Konsep event:** `MouseEvent ENTERED / EXITED`

**Pengujian 2 — Memilih Kartu**

- **Aksi:** Klik kartu karakter Arjuna.
- **Hasil yang diharapkan:** Kartu berubah menjadi warna terpilih dan status menampilkan detail karakter.
- **Hasil aktual:** Kartu berhasil terpilih dan detail karakter muncul.
- **Konsep event:** `MouseEvent CLICKED`

**Pengujian 3 — Mengganti Pilihan Kartu**

- **Aksi:** Klik kartu Merlin ketika Arjuna sedang terpilih.
- **Hasil yang diharapkan:** Pilihan berpindah dari Arjuna ke Merlin.
- **Hasil aktual:** Kartu Merlin berhasil menjadi terpilih.
- **Konsep event:** Selected Card State

**Pengujian 4 — Membatalkan Pilihan**

- **Aksi:** Klik kembali kartu yang sedang terpilih.
- **Hasil yang diharapkan:** Kartu kembali ke kondisi normal.
- **Hasil aktual:** Pilihan kartu berhasil dibatalkan.
- **Konsep event:** Toggle Selection

**Pengujian 5 — Hover pada Kartu Terpilih**

- **Aksi:** Arahkan pointer ke kartu yang sedang terpilih.
- **Hasil yang diharapkan:** Warna terpilih tetap terlihat.
- **Hasil aktual:** Warna kartu tetap menunjukkan kondisi terpilih.
- **Konsep event:** Conditional Hover

**Pengujian 6 — Counter Nama Bertambah**

- **Aksi:** Ketik nama karakter pada kolom nama.
- **Hasil yang diharapkan:** Counter bertambah sesuai jumlah karakter.
- **Hasil aktual:** Counter berhasil diperbarui.
- **Konsep event:** `ChangeListener`

**Pengujian 7 — Counter Nama Kosong**

- **Aksi:** Hapus seluruh teks pada kolom nama.
- **Hasil yang diharapkan:** Counter menjadi 0/20 dan tombol Simpan nonaktif.
- **Hasil aktual:** Counter kembali ke 0/20 dan tombol Simpan nonaktif.
- **Konsep event:** `ChangeListener`

**Pengujian 8 — Menghapus Pesan Error**

- **Aksi:** Ketik ulang nama setelah pesan validasi muncul.
- **Hasil yang diharapkan:** Pesan error dan tanda error pada kolom nama menghilang.
- **Hasil aktual:** Pesan error berhasil dibersihkan.
- **Konsep event:** `ChangeListener`

**Pengujian 9 — Reset Form dengan Esc**

- **Aksi:** Isi form lalu tekan tombol Esc.
- **Hasil yang diharapkan:** Form kembali ke kondisi awal.
- **Hasil aktual:** Form berhasil direset.
- **Konsep event:** `KeyEvent KEY_PRESSED`

**Pengujian 10 — Validasi dengan Enter**

- **Aksi:** Kosongkan nama lalu tekan Enter pada kolom nama.
- **Hasil yang diharapkan:** Pesan "Nama wajib diisi" muncul.
- **Hasil aktual:** Pesan validasi berhasil muncul.
- **Konsep event:** `ActionEvent`

**Pengujian 11 — Filter MAGE**

- **Aksi:** Pilih role MAGE pada filter.
- **Hasil yang diharapkan:** Hanya karakter dengan role MAGE yang ditampilkan.
- **Hasil aktual:** Karakter MAGE berhasil ditampilkan.
- **Konsep event:** `ActionEvent`

**Pengujian 12 — Simpan saat Filter Aktif**

- **Aksi:** Aktifkan filter MAGE lalu simpan karakter dengan role WARRIOR.
- **Hasil yang diharapkan:** Karakter berhasil disimpan tetapi tidak tampil pada daftar MAGE.
- **Hasil aktual:** Karakter tersimpan dan daftar tetap mengikuti filter.
- **Konsep event:** `ActionEvent`

**Pengujian 13 — Reset Filter**

- **Aksi:** Ubah filter menjadi ALL.
- **Hasil yang diharapkan:** Semua karakter kembali ditampilkan.
- **Hasil aktual:** Semua karakter berhasil ditampilkan.
- **Konsep event:** `ActionEvent`

**Pengujian 14 — Klik Ganda Kartu**

- **Aksi:** Klik ganda kartu karakter.
- **Hasil yang diharapkan:** Nama masuk ke nameField, fokus berpindah, dan kartu tetap terpilih.
- **Hasil aktual:** Nama masuk ke kolom nama, fokus berpindah, dan kartu tetap terpilih.
- **Konsep event:** `MouseEvent CLICKED`

**Pengujian 15 — Tooltip Karakter**

- **Aksi:** Arahkan pointer ke kartu karakter.
- **Hasil yang diharapkan:** Tooltip menampilkan HP dan ATK karakter.
- **Hasil aktual:** Tooltip berhasil menampilkan HP dan ATK karakter.
- **Konsep event:** Mouse Hover / Tooltip

### 3. Hasil Regresi Matriks v0.7

Pengujian regresi dilakukan untuk memastikan fitur-fitur utama dari versi v0.7 tetap berjalan setelah penambahan event handling pada Sprint #8.

| No. |    Fitur yang Diuji     | Hasil Pengujian |           Keterangan              |
| 1   | Menampilkan karakter    | Lulus           | Karakter tampil pada aplikasi.    |
| 2   | Menambahkan karakter    | Lulus           | Karakter berhasil disimpan.       |
| 3   | Validasi nama karakter  | Lulus           | Validasi nama berjalan.           |
| 4   | Validasi level karakter | Lulus           | Batas level tetap berjalan.       |
| 5   | Filter berdasarkan role | Lulus           | Filter berdasarkan role berjalan. |
| 6   | Menghapus karakter      | Lulus           | Karakter berhasil dihapus.        |

### 4. Peta Handler

Peta handler berikut menjelaskan hubungan antara event, komponen antarmuka (node), cara pendaftaran event, dan method yang menangani event tersebut.

|        Event          |    Node      |        Cara Mendaftar          |              Method                     |
| Klik tombol Simpan    | saveButton   | FXML `onAction`                | `handleSave()`                          |
| Klik tombol Hapus     | deleteButton | FXML `onAction`                | `handleDelete()`                        |
| Klik tombol Reset     | Tombol Reset | FXML `onAction`                | `handleReset()`                         |
| Pilih filter karakter | filterCombo  | FXML `onAction`                | `handleFilter()`                        |
| Perubahan teks nama   | nameField    | `textProperty().addListener()` | `onNameChanged()`                       |
| Tekan Enter pada nama | nameField    | FXML `onAction`                | `handleSave()`                          |
| Tekan tombol Esc      | nameField    | FXML `onKeyPressed`            | `handleNameKey()`                       |
| Pointer masuk kartu   | Card Label   | `setOnMouseEntered()`          | Lambda pada `createCard()`              |
| Pointer keluar kartu  | Card Label   | `setOnMouseExited()`           | Lambda pada `createCard()`              |
| Klik kartu karakter   | Card Label   | `setOnMouseClicked()`          | `selectCard()`                          |
| Klik ganda kartu      | Card Label   | `setOnMouseClicked()`          | Logika double-click pada `createCard()` |
| Menampilkan Tooltip   | Card Label   | `Tooltip.install()`            | `createCard()`                          |


### 5. Mini-Challenge: Tooltip Informasi Karakter

Pada TP19, ditambahkan fitur Tooltip pada kartu karakter. Ketika pointer diarahkan ke kartu, aplikasi menampilkan informasi HP (Hit Points) dan ATK (Attack Power) karakter tanpa harus membuka detail karakter terlebih dahulu.

Event yang digunakan:
- Mouse hover pada kartu karakter.
- Tooltip.install() untuk memasang Tooltip pada kartu.

Fitur ini memudahkan pengguna melihat informasi HP dan ATK karakter secara cepat.

### ANALISIS BAGIAN D
https://docs.google.com/document/d/1i-c1vu-QwEkxWr66vpUsetKHXspxd0nrD_4JsScrlOg/edit?usp=sharing