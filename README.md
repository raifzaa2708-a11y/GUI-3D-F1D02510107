# GUI-3D-F1D02510107
Aurora Hotel
Berikut 5 komponen utama GUI yang dipakai di `HotelBookingApp.java`. Semuanya berasal dari package `javax.swing`.

## 1. JFrame (jendela utama)
- **Fungsi:** wadah tingkat atas yang menjadi jendela aplikasi.
- **Di program:** kelas 'HotelBookingApp extends JFrame'.
- **Method yang dipakai:**
  - `setDefaultCloseOperation(EXIT_ON_CLOSE)`: program berhenti saat jendela ditutup.
  - `setContentPane(root)`: memasang panel utama.
  - `setSize()` dan `setMinimumSize()`: mengatur ukuran jendela.
  - `setLocationRelativeTo(null)`: jendela muncul di tengah layar.
  - `setVisible(true)`: dipanggil di `main` untuk menampilkan jendela.

## 2. JPanel (wadah dan pengelompok komponen)
- **Fungsi:** wadah untuk menyusun komponen lain, dengan tata letak yang diatur oleh *layout manager*.
- **Di program:**
  - `root = new JPanel(cardLayout)` memakai `CardLayout` untuk berpindah antara halaman *Welcome* dan halaman *Reservasi*.
  - Kartu form dan ringkasan memakai `GridBagLayout`, `GridLayout`, dan `BorderLayout`.
  - Ada dua subclass buatan sendiri: `RoundedPanel` (sudut membulat, `paintComponent` di-override) dan `ScrollPanel` (mengimplementasikan interface `Scrollable` agar lebarnya mengikuti `JScrollPane`).

## 3. JTextField (input teks satu baris)
- **Fungsi:** menerima teks dari pengguna.
- **Di program:** `nameField` untuk **nama pelanggan**.
- **Cara kerja:**
  - `getText().trim()` membaca isian, lalu divalidasi (tidak boleh kosong dan hanya huruf).
  - `DocumentListener` memperbarui ringkasan pesanan setiap kali pengguna mengetik.
  - `FocusListener` mengganti warna border saat kolom dipilih.

## 4. JRadioButton + ButtonGroup (pilihan tunggal)
- **Fungsi:** memilih satu opsi dari beberapa pilihan. `ButtonGroup` memastikan hanya satu yang aktif dalam satu kelompok.
- **Di program:**
  - **Tipe kamar:** Single Bed, Double Bed, Family Room.
  - **Paket sarapan:** tanpa sarapan, Continental, Indonesian, American.
- **Cara kerja:** `isSelected()` dipakai untuk mengetahui pilihan aktif, dan `ActionListener` menghitung ulang harga saat pilihan berubah.

## 5. JCheckBox (pilihan ganda)
- **Fungsi:** memilih nol, satu, atau beberapa opsi sekaligus.
- **Di program:** 6 layanan dan fasilitas (Spa, Salon, Gym, Kolam Renang, Taman Bermain, Cafe), disimpan dalam `EnumMap<Facility, JCheckBox>`.
- **Cara kerja:** `isSelected()` menentukan fasilitas yang masuk ke total harga, dan `setSelected(false)` dipakai pada tombol *Reset Form*.

## Komponen pendukung
Selain lima di atas, program juga memakai:
- **JButton**: tombol *Mulai Pemesanan*, *Konfirmasi Pesanan*, *Reset Form*, dan *Kembali* (subclass `RoundedButton`).
- **JSpinner**: input tanggal check-in, lama menginap, dan jumlah tamu, dengan `SpinnerDateModel` dan `SpinnerNumberModel`.
- **JLabel**: teks judul, harga, dan ringkasan.
- **JOptionPane**: dialog konfirmasi, peringatan validasi, dan bukti reservasi.
- **Interface ActionListener**: menangani klik tombol, radio button, dan checkbox lewat lambda.

Kalau perlu untuk laporan, saya bisa merapikannya jadi tabel atau dokumen Word/PDF, atau menambahkan potongan kode dari tiap komponen.
