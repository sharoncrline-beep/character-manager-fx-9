# Character Manager FX v0.7 — Kelompok 9

Migrasi Character Manager dari Swing (v0.6) ke JavaFX + FXML (v0.7).
Mata Kuliah Java Visual (SIH-6406) · UNPRI Prodi Sistem Informasi.

## Anggota dan Peran

| Nama             | NIM          | Peran             | Username GitHub    | Branch                                 |
|------------------|--------------|-------------------|--------------------|----------------------------------------|
| Yapriani Damenta | 253303621271 | Model Manager     | yaprianidamenta    | feature/model                          |
| Sharon Caroline  | 253303621274 | View + Controller | sharoncrline-beep  | feature/view, feature/controller       |

## Teknologi

Java 17 · JavaFX 21 · Maven · Scene Builder · VS Code

## Cara Menjalankan

```bash
git clone https://github.com/sharoncrline-beep/character-manager-fx-9
cd character-manager-fx-9
mvn javafx:run
```

## Struktur Project

```
pom.xml                                  (Controller, Sharon)
src/main/java/com/unpri/charactermanager/
  CharacterManagerApp.java               (Controller, Sharon)
  model/                                 (Model, Yapriani)
    Character.java
    CharacterType.java
    CharacterManager.java
    ModelCheck.java
  view/
    CharacterController.java             (Controller, Sharon)
src/main/resources/com/unpri/charactermanager/view/
  CharacterView.fxml                     (View, Sharon)
```

## Alur MVC (tombol Simpan)

```
View (klik Simpan)
  -> Controller.handleSave()
  -> Model.addCharacter()
  -> Controller.refreshList()
  -> View (kartu, penghitung, dan bar status diperbarui)
```

| Langkah | Lapisan    | Yang terjadi                                                              |
|---------|------------|---------------------------------------------------------------------------|
| 1       | View       | Pengguna mengisi form lalu klik Simpan (`onAction="#handleSave"`)         |
| 2       | Controller | `handleSave()` membaca input, `trim()`, `validateName()`, `parseInt`      |
| 3       | Model      | `new Character(...)` dan `addCharacter()` menjaga aturan bisnis           |
| 4       | Controller | `refreshList()` membangun ulang kartu dari `getAllCharacters()`           |
| 5       | View       | Kartu baru, jumlah karakter, dan rata-rata level tampil di layar          |

## Screenshot

![Aplikasi kosong](docs/01-kosong.png)
![Aplikasi berisi data](docs/02-data.png)
![Pesan error validasi](docs/03-error.png)
![Scene Builder](docs/04-scene-builder.png)

## Bukti Model Tidak Berubah

Perintah:

```bash
diff -r --exclude=ModelCheck.java "/d/CharacterManager/src/com/unpri/charactermanager/model" "src/main/java/com/unpri/charactermanager/model"
```

Hasil:

```
diff -r '--exclude=ModelCheck.java' /d/CharacterManager/src/com/unpri/charactermanager/model/Character.java src/main/java/com/unpri/charactermanager/model/Character.java
0a1
> 
84c85
< }
\ No newline at end of file
---
> }
```

Hanya `Character.java` yang berbeda, dan hanya pada format (satu baris kosong di awal file dan newline di akhir file). Tidak ada perubahan kode. `CharacterManager.java` dan `CharacterType.java` identik dengan v0.6. `getAverageLevel()` sudah ada di v0.6 (mini-challenge TP5), sehingga tidak ada penambahan method di Model pada sprint ini. `ModelCheck.java` dikecualikan karena merupakan berkas tambahan dari tugas.

## Bukti Model Bebas JavaFX dan Swing

Perintah:

```bash
grep -RnE "import javafx|import javax\.swing" src/main/java/com/unpri/charactermanager/model/
```

Hasil: (kosong, tidak ada kecocokan)

Pemeriksaan ini mencari baris `import` dari `javafx` dan `javax.swing`. Tidak ada yang ditemukan, jadi package `model` tidak bergantung pada JavaFX maupun Swing.

## Perluasan dan Mini-Challenge

| Fitur                  | Model                              | View                              | Controller                              |
|------------------------|------------------------------------|-----------------------------------|-----------------------------------------|
| Tombol Reset           | -                                  | Tombol `Reset` (`#handleReset`)   | `handleReset()` mengosongkan input dan pesan, tanpa menyimpan |
| Rata-rata level        | `getAverageLevel()` (0 bila kosong)| Label `avgLevelLabel`             | `refreshList()` hanya memanggil dan menampilkan, tidak menghitung |
| Fitur pilihan kelompok | TODO                               | TODO                              | TODO                                    |

**Fitur pilihan kelompok:** TODO (nama fitur, mis. pesan "Belum ada karakter" saat daftar kosong).

**Alasan pembagian lapisan:** TODO (jelaskan mengapa tiap bagian ditaruh di lapisan itu. Contoh: teks pesan kosong adalah urusan tampilan, sedangkan keputusan kapan menampilkannya diambil Controller berdasarkan `getTotalCharacters()` dari Model, sehingga Model tidak berubah).

## Tabel Uji

| No | Input | Hasil diharapkan | Hasil nyata | Lapisan yang menangkap |
|----|-------|------------------|-------------|------------------------|
| 1  | Nama kosong, klik Simpan | "Nama wajib diisi", border nama merah, fokus ke nama | TODO | View (`validateName`) |
| 2  | Nama "Al" | "Nama harus 3-20 karakter" | TODO | View |
| 3  | Nama "Arjuna99" | "Nama hanya huruf dan spasi" | TODO | View |
| 4  | Nama "arjuna" (Arjuna sudah ada) | "Nama sudah dipakai" | TODO | Model (`isNameTaken`) lewat View |
| 5  | Nama " Arjuna " (spasi di tepi) | "Nama sudah dipakai" karena `trim()` | TODO | View (`trim`) + Model |
| 6  | Nama "Gandalf", level diketik "abc" | "Level harus berupa angka", border level merah | TODO | View (`NumberFormatException`) |
| 7  | Nama "Gandalf", level "0" | "Level harus 1-99" | TODO | Model (`IllegalArgumentException`) |
| 8  | Nama "Gandalf", level "100" | "Level harus 1-99" | TODO | Model |
| 9  | Nama "Gandalf", MAGE, level 10 | "Tersimpan: Gandalf", kartu baru, penghitung 4, rata-rata 5.5 | TODO | Lolos semua lapisan |
| 10 | Tekan Enter di kolom nama (nama valid) | Sama seperti klik Simpan | TODO | FXML (`onAction` pada TextField) |
| 11 | Isi nama dan level sembarang, klik Reset | Input dan pesan kosong, kartu tidak bertambah | TODO | View + Controller (`handleReset`) |
| 12 | Nama 21 karakter | "Nama harus 3-20 karakter" | TODO | View (`validateName`) |

Catatan: TODO (jika ada hasil nyata yang berbeda dari harapan, tulis bug-nya dan perbaikannya. Jika semua sesuai, tulis "Semua hasil nyata sesuai harapan").

## Kolaborasi Git

- Merge strategy: **Merge commit**
- Pull Request yang sudah merged:
  -PR #1 feat(controller): setup maven javafx project- #1 (https://github.com/sharoncrline-beep/character-manager-fx-9/pull/1)
  - feat(model): copy v0.6 model unchanged (https://github.com/sharoncrline-beep/character-manager-fx-9/pull/2)
  - feat(view): add BorderPane layout with form, cards and status bar (https://github.com/sharoncrline-beep/character-manager-fx-9/pull/3)
  - 
- Tag `v0.7` diberikan oleh ketua pada `main` setelah semua PR final merged.

## Pembagian Kerja

Kelompok terdiri dari dua orang. Yapriani Damenta memegang Model (package `model` dan `ModelCheck`). Sharon Caroline merangkap View (`CharacterView.fxml`) dan Controller (`pom.xml`, `CharacterManagerApp`, `CharacterController`). Review silang: Yapriani mereview PR View dan Controller, Sharon mereview PR Model.

## Kompromi Sementara

Pada sprint ini ada dua kompromi sementara. Pertama, gaya tampilan ditulis langsung di kode dan FXML lewat `setStyle` dan atribut `style`, bukan di berkas CSS. Kedua, controller memanggil `CharacterManager` secara langsung lewat `setManager()`, tanpa lapisan perantara. Keduanya dipilih agar sprint ini tetap sederhana. Pemisahan gaya ke CSS dibahas di TP22, dan penanganan event yang lebih rapi dibahas di Pertemuan 9.

## Analisis Individu (Google Docs, Bagian E di AP22)

- Yapriani Damenta: https://docs.google.com/document/d/17JD9OiZMVJTdj3VAaRFfhRytvAUzd1Gx1xjF5CJzdAI/edit?usp=sharing
- Sharon Caroline: https://docs.google.com/document/d/1vrZ5apPgnSCjB07MDpcTErfkeFLpI3w_N_-waRpBPxY/edit?tab=t.0#heading=h.2ssat4wbankg