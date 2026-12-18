/*
 * Saya Moch Fadillah Pratama sebagai manusia yang berTuhan, saya mengerjakan evaluasi
 * Tugas Masa Depan dalam mata kuliah Desain dan Pemrograman Berorientasi Objek
 * untuk keberkahanNya maka saya tidak melakukan kecurangan seperti yang telah
 * dispesifikasikan. Aamiin.
 */

/***************************************************
 * Filename   : GameContract.java
 * Deskripsi  : Package presenter berisi kontrak komunikasi dua arah (MVP)
 *              antara layar permainan GameView (Passive View) dan GamePresenter.
 ***************************************************/

package presenter;

/**
 * Kontrak kerja MVP untuk layar permainan (Core Gameplay).
 * Menjamin GameView hanya menggambar snapshot & meneruskan input keyboard,
 * sedangkan seluruh logika game loop dan database berada di GamePresenter.
 */
public interface GameContract {

    /**
     * Kontrak untuk layer View (perintah dari GamePresenter ke GameView).
     */
    interface View {

        /**
         * Mendaftarkan referensi Presenter ke GameView.
         *
         * @param presenter implementasi GameContract.Presenter
         */
        void setPresenter(Presenter presenter);

        /**
         * Menerima snapshot frame terbaru dan meminta kanvas Swing menggambar ulang.
         *
         * @param state potret immutable seluruh keadaan arena dan HUD
         */
        void render(GameRenderState state);

        /**
         * Menampilkan dialog ringkasan akhir sesi (misalnya saat Game Over).
         *
         * @param title   judul dialog
         * @param message isi ringkasan skor yang telah disimpan
         */
        void showSessionSummaryDialog(String title, String message);

        /**
         * Menampilkan pesan error jika terjadi kegagalan penyimpanan database.
         *
         * @param message detail pesan kesalahan
         */
        void showErrorMessage(String message);

        /**
         * Menutup jendela arena permainan dengan aman.
         */
        void closeGameWindow();
    }

    /**
     * Kontrak untuk layer Presenter (event dari GameView ke GamePresenter).
     */
    interface Presenter {

        /**
         * Memulai permainan dan menjalankan Game Loop Thread (Runnable).
         */
        void startGame();

        /**
         * Menerima masukan satu huruf A-Z dari keyboard pemain.
         *
         * @param letter huruf yang ditekan pemain
         */
        void onLetterTyped(char letter);

        /**
         * Menerima masukan tombol Backspace untuk membatalkan ketikan/kunci target saat ini.
         */
        void onBackspacePressed();

        /**
         * Menerima masukan tombol Space untuk menghentikan thread dengan aman,
         * menyimpan akumulasi skor ke database, lalu kembali ke Menu Utama.
         */
        void onSpacePressed();

        /**
         * Menerima masukan shortcut F9 untuk membalikkan status Mute/Unmute audio
         * tanpa mengganggu ketikan huruf A-Z maupun tombol Space.
         */
        void onToggleMutePressed();

        /**
         * Menerima masukan aktivasi salah satu dari 6 jurus (tombol angka 1..6):
         * - 1..3: Jurus Koin (Colony Sync, Hujan Area, Akar Pelilit)
         * - 4..6: Jurus Panen Eksklusif (Gelombang Embun, Perisai Daun, Badai Spora)
         *
         * @param slotNumber nomor slot jurus (1 sampai 6)
         */
        void onSkillPressed(int slotNumber);

        /**
         * Menerima masukan tombol demo F10 untuk langsung melompat ke Wave 6 (Boss Akhir)
         * beserta koin & stok panen uji agar mudah didemonstrasikan saat presentasi.
         */
        void onDemoBossPressed();

        /**
         * Menangani penutupan jendela permainan lewat tombol silang (X) agar thread
         * berhenti rapi dan skor tetap tersimpan tanpa duplikasi.
         */
        void onWindowClosing();
    }
}
