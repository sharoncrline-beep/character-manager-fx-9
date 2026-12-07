
package com.unpri.charactermanager.model;

public class ModelCheck {

    public static void main(String[] args) {

        System.out.println("=== MODEL CHECK ===");

        CharacterManager manager = new CharacterManager();

        // Pemeriksaan 1: Daftar karakter awal harus kosong
        check(
            "Daftar karakter awal kosong",
            manager.getTotalCharacters() == 0
        );

        // Pemeriksaan 2: Rata-rata level saat kosong harus 0
        check(
            "Rata-rata level saat kosong adalah 0",
            manager.getAverageLevel() == 0
        );

        // Membuat karakter pertama
        Character arjuna = new Character(
            "Arjuna",
            CharacterType.WARRIOR,
            10
        );

        // Pemeriksaan 3: Nama karakter sesuai
        check(
            "Nama karakter sesuai",
            arjuna.getName().equals("Arjuna")
        );

        // Pemeriksaan 4: Level karakter sesuai
        check(
            "Level karakter sesuai",
            arjuna.getLevel() == 10
        );

        // Menambahkan karakter pertama
        manager.addCharacter(arjuna);

        // Pemeriksaan 5: Karakter berhasil ditambahkan
        check(
            "Karakter berhasil ditambahkan",
            manager.getTotalCharacters() == 1
        );

        // Pemeriksaan 6: Nama karakter terdeteksi
        check(
            "Nama karakter terdeteksi",
            manager.isNameTaken("Arjuna")
        );

        // Pemeriksaan 7: Jumlah karakter berdasarkan role
        check(
            "Jumlah karakter WARRIOR benar",
            manager.countByRole(CharacterType.WARRIOR) == 1
        );

        // Menambahkan karakter kedua
        Character merlin = new Character(
            "Merlin",
            CharacterType.MAGE,
            20
        );

        manager.addCharacter(merlin);

        // Pemeriksaan 8: Rata-rata level dua karakter
        check(
            "Rata-rata level dua karakter benar",
            manager.getAverageLevel() == 15.0
        );

        // Pemeriksaan 9: Karakter berhasil dihapus
        manager.removeCharacter(arjuna);

        check(
            "Karakter berhasil dihapus",
            manager.getTotalCharacters() == 1
        );

        // Pemeriksaan 10: Penambahan null harus ditolak
        boolean nullRejected = false;

        try {
            manager.addCharacter(null);
        } catch (IllegalArgumentException e) {
            nullRejected = true;
        }

        check(
            "Penambahan karakter null ditolak",
            nullRejected
        );

        //Pemeriksaan 11: Pencarian nama tidak membedakan huruf besar dan kecil
        check(
            "Nama karakter terdeteksi tanpa membedakan huruf besar dan kecil",
            manager.isNameTaken("MERLIN")
        );

        System.out.println("====================");
        System.out.println("Semua pemeriksaan selesai.");
    }

    private static void check(String description, boolean result) {
        if (result) {
            System.out.println("[PASS] " + description);
        } else {
            System.out.println("[FAIL] " + description);
            throw new AssertionError(description);
        }
    }
}
