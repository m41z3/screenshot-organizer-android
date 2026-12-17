<p align="center">
  <img src="docs/id/banner.png" alt="Screenshot Organizer: mengubah folder tangkapan layar tanpa ujung menjadi sesi yang mudah dirapikan">
</p>

<p align="center">
  <a href="README.md">English</a> ·
  <b>Bahasa Indonesia</b> ·
  <a href="README.de.md">Deutsch</a> ·
  <a href="README.es.md">Español</a> ·
  <a href="README.fr.md">Français</a> ·
  <a href="README.pt.md">Português</a> ·
  <a href="README.ru.md">Русский</a> ·
  <a href="README.ar.md">العربية</a> ·
  <a href="README.ur.md">اردو</a> ·
  <a href="README.hi.md">हिन्दी</a> ·
  <a href="README.bn.md">বাংলা</a> ·
  <a href="README.zh.md">简体中文</a>
</p>

<p align="center">
  <a href="https://github.com/m41z3/screenshot-organizer-android/releases/latest"><img src="https://img.shields.io/badge/Unduh-APK-12544B?style=for-the-badge&logo=android&logoColor=white" alt="Unduh: APK"></a>
  <img src="https://img.shields.io/badge/Android-11%2B-23806F?style=for-the-badge" alt="Android 11 atau lebih baru">
  <img src="https://img.shields.io/badge/Akses_internet-tidak_ada-23806F?style=for-the-badge" alt="Akses internet: tidak ada">
  <a href="LICENSE"><img src="https://img.shields.io/badge/Lisensi-GPL--3.0-23806F?style=for-the-badge" alt="Lisensi: GPL 3.0"></a>
</p>

<p align="center">
  <a href="#masalahnya">Masalahnya</a> ·
  <a href="#gagasannya">Gagasannya</a> ·
  <a href="#cara-kerjanya">Cara kerjanya</a> ·
  <a href="#fitur">Fitur</a> ·
  <a href="#instalasi">Instalasi</a> ·
  <a href="#privasi">Privasi</a> ·
  <a href="#transparansi">Transparansi</a>
</p>

## Masalahnya

Tangkapan layar adalah cara tercepat untuk menyimpan sesuatu: rute, produk, resep, atau satu langkah dalam tutorial. Itu juga cara tercepat untuk kehilangannya, karena Android menaruh semua tangkapan layar di folder yang sama. Setelah beberapa bulan, isinya ribuan gambar tanpa susunan, dan merapikannya satu per satu begitu melelahkan sehingga jarang dilakukan.

<p><picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/id/problem-dark.svg">
  <img src="docs/id/problem-light.svg" width="100%" alt="Sebelum: satu folder berisi ribuan tangkapan layar yang bercampur. Sesudah: sesi yang tersusun di folder Perjalanan, Rumah, dan Resep.">
</picture></p>

## Gagasannya

Tangkapan layar jarang diambil sendirian. Saat merencanakan perjalanan atau membandingkan sofa, Anda mengambil beberapa dalam hitungan menit, lalu tidak sama sekali untuk sementara waktu. Screenshot Organizer berangkat dari hal ini:

> <b>Tangkapan layar yang berkaitan diambil dalam waktu berdekatan.</b> Sesi adalah sekelompok tangkapan layar yang berurutan, dan jeda yang lebih panjang memulai sesi berikutnya.

<p><picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/id/timeline-dark.svg">
  <img src="docs/id/timeline-light.svg" width="100%" alt="Garis waktu dengan tiga sesi tangkapan layar yang dipisahkan jeda panjang.">
</picture></p>

Jadi, Anda tidak lagi merapikan ribuan gambar, melainkan sesi yang jumlahnya jauh lebih sedikit. Setiap sesi mudah dikenali dari gambar mini, waktu, dan aplikasi asalnya.

Namun, kadang hal yang berkaitan tersebar selama berbulan-bulan, misalnya semua yang Anda simpan dari aplikasi yang sama. Untuk itulah ada <b>perjalanan waktu</b>: Anda <b>menjelajahi</b> tangkapan layar serupa di semua sesi dan melihat kapan diambil. <b>Catatan perjalanan</b> mengubah penjelajahan menjadi <b>pemilihan</b>. Catatan ini mengingat setiap gambar yang dikunjungi, dan Anda menentukan mana yang dipindahkan bersama.

Dan jika Anda hanya ingat tulisan di sebuah tangkapan layar, <b>pencarian</b> menemukannya lewat teksnya, bahkan di antara tangkapan layar yang belum pernah Anda rapikan. Pengenalan teks di ponsel Anda sudah membacanya untuk Anda.

## Cara kerjanya

<table>
  <tr>
    <th width="33%">1. Temukan sesi</th>
    <th width="33%">2. Periksa pilihan</th>
    <th width="33%">3. Pilih folder</th>
  </tr>
  <tr>
    <td align="center"><img src="docs/id/sessions.png" width="250" alt="1. Temukan sesi"></td>
    <td align="center"><img src="docs/id/selection.png" width="250" alt="2. Periksa pilihan"></td>
    <td align="center"><img src="docs/id/folders.png" width="250" alt="3. Pilih folder"></td>
  </tr>
  <tr>
    <td valign="top">Telusuri tangkapan layar Anda, yang terbaru lebih dulu. <b>Pindahkan</b> membawa seluruh sesi.</td>
    <td valign="top">Atau buka sesinya, lihat gambar dalam ukuran besar, dan batalkan pilihan yang tidak sesuai.</td>
    <td valign="top">Pilih folder yang ada atau ketik nama baru. Jika keliru, pemindahan bisa langsung diurungkan.</td>
  </tr>
</table>

### Anda yang menentukan panjang jeda

<table>
  <tr>
    <td width="42%" align="center"><img src="docs/id/slider.gif" width="240" alt="Anda yang menentukan panjang jeda"></td>
    <td>
      Jeda yang tepat bergantung pada kebiasaan Anda. Penggesernya mencakup <b>1 menit hingga 8 jam</b> dan dimulai dari <b>30 menit</b>. Daftar disusun ulang saat Anda menggeser, jadi hasilnya langsung terlihat.
      <br><br>
      <b>Jeda lebih pendek:</b> sesi lebih banyak dan lebih kecil<br>
      <b>Jeda lebih panjang:</b> sesi lebih sedikit dan lebih besar
    </td>
  </tr>
</table>

### Menjelajahi waktu

<b>Geser ke atas ke masa lalu, ke bawah menuju hari ini.</b> Buka sebuah gambar, lalu geser untuk menuju tangkapan layar serupa dari waktu lain, termasuk yang sudah Anda rapikan. Geser ke samping untuk tetap menelusuri sesi. Tanggal selalu terlihat, dan diagram batang menunjukkan kapan tangkapan layar serupa diambil. Ketuk atau seret diagram untuk melompat.

<p align="center">
  <img src="docs/travel.gif" width="240" alt="Geser ke atas ke masa lalu, ke bawah menuju hari ini.">
</p>

Dua tangkapan layar dianggap serupa jika berasal dari <b>aplikasi yang sama</b>. Nama aplikasi dibaca dari nama file, jadi diperlukan ponsel yang menyimpannya di sana, misalnya Samsung Galaxy.

### Catatan perjalanan: rute Anda melintasi waktu

<b>Ikuti benang merahnya.</b> Catatan perjalanan menampilkan semua gambar yang dikunjungi dan menghubungkan tanggalnya melintasi diagram. Batalkan pilihan gambar, saring menurut periode atau aplikasi, tambahkan semua gambar dari satu aplikasi, lalu pindahkan pilihan sekaligus.

<p align="center">
  <img src="docs/id/trail.gif" width="240" alt="Ikuti benang merahnya.">
</p>

### Mencari lewat teks

Ketuk <b>kaca pembesar</b> bundar di daftar sesi dan ketik kata yang Anda ingat dari sebuah tangkapan layar. Pencarian menoleransi kesalahan baca kecil dan menampilkan hasil terbaik lebih dulu. Ketuk salah satu hasil untuk menjelajahi waktu dari sana.

<p align="center">
  <img src="docs/id/search.gif" width="240" alt="Mencari Oslo menemukan tangkapan layar dari banyak sesi dan folder, satu ketukan membuka salah satunya">
</p>

Pengenalan teks aktif secara bawaan. Fitur ini membaca tangkapan layar Anda di latar belakang dan menampilkan kemajuannya di notifikasi, tempat Anda dapat menjedanya. Selama belum selesai, hasil pencarian makin lengkap. Yang dibaca adalah bahasa yang Anda gunakan di aplikasi, ditambah bahasa Inggris untuk bahasa yang tidak memakai aksara Latin. Setelah bahasa diganti, semua tangkapan layar dibaca ulang. Menonaktifkannya di setelan akan menghapus semua teks yang dikenali.

## Fitur

<table>
  <tr>
    <td width="36%" align="center" rowspan="8"><img src="docs/id/settings.png" width="250" alt="Tampilan"></td>
    <td><b>Merapikan</b><br>Sesi dengan gambar mini, waktu, dan aplikasi. Pindahkan seluruh sesi atau gambar tertentu ke folder di <code>DCIM</code> dan <code>Pictures</code>, dan urungkan bila perlu. Folder yang sudah berisi tangkapan layar serupa disarankan lebih dulu.</td>
  </tr>
  <tr><td><b>Perjalanan waktu</b><br>Tangkapan layar serupa dari semua sesi dan diagram batang sepanjang waktu. Geser, ketuk, atau seret untuk menjelajah.</td></tr>
  <tr><td><b>Catatan perjalanan</b><br>Rute Anda melintasi waktu, digambarkan sebagai benang merah. Tinjau gambar yang dikunjungi, batalkan pilihan sebagian, saring menurut periode atau aplikasi, dan pindahkan banyak gambar sekaligus.</td></tr>
  <tr><td><b>Pencarian</b><br>Ketuk kaca pembesar untuk menemukan tangkapan layar lewat teks di dalamnya. Pengenalan teks berjalan sepenuhnya di ponsel Anda, membaca bahasa yang Anda gunakan di aplikasi, dan dapat dinonaktifkan kapan saja.</td></tr>
  <tr><td><b>Tampilan</b><br>Tema terang dan gelap, warna dari wallpaper (Android 12 ke atas) atau empat warna tetap, tiga ukuran pratinjau.</td></tr>
  <tr><td><b>Aksesibilitas</b><br>Tema kontras tinggi, penyesuaian dengan huruf besar (diuji pada 200%), deskripsi yang jelas untuk pembaca layar. Efek terowongan tidak muncul jika animasi dimatikan di Android.</td></tr>
  <tr><td><b>Bahasa</b><br>Dua belas bahasa, dapat dipilih di aplikasi.</td></tr>
  <tr><td><b>Minim perawatan</b><br>Tanpa akun, tanpa internet, tanpa iklan. Aplikasi selalu menampilkan apa yang ada di ponsel Anda. Hanya pengenalan teks yang membaca tangkapan layar baru di latar belakang dan menyimpan teksnya secara terenkripsi dalam berkas di dalam aplikasi, dengan kemajuan di notifikasi.</td></tr>
</table>

## Instalasi

1. Unduh APK dari [rilis terbaru](https://github.com/m41z3/screenshot-organizer-android/releases/latest).
2. Buka file itu dan izinkan browser atau pengelola file Anda memasang aplikasi. Di ponsel Samsung, <b>Auto Blocker</b> (pemblokir otomatis, di setelan keamanan) mungkin perlu dimatikan selama pemasangan.
3. Jalankan aplikasi dan izinkan akses ke <b>semua</b> gambar. Jika hanya sebagian yang diizinkan, beberapa tangkapan layar dan folder tidak akan muncul.

<b>Persyaratan:</b> Android 11 atau lebih baru. Aplikasi ini dikembangkan untuk ponsel Samsung Galaxy, yang nama filenya memuat aplikasi asal tangkapan layar (`Screenshot_20261215_120500_Chrome.jpg`). Di ponsel lain, sesi bekerja dengan cara yang sama, tetapi nama aplikasi mungkin tidak ada. Perjalanan waktu lalu tidak menemukan gambar serupa.

## Privasi

Aplikasi ini <b>tidak memiliki izin akses internet</b>. Aplikasi tidak dapat mengunggah apa pun, dan gambar Anda tetap di ponsel. Pengembang tidak menerima data apa pun dari aplikasi. Rinciannya ada di [kebijakan privasi](PRIVACY.md) (bahasa Inggris, [Deutsch](PRIVACY.de.md)).

| Izin | Kegunaan |
| --- | --- |
| Foto (semua gambar) | Menampilkan tangkapan layar dan folder |
| Lokasi foto | Diwajibkan Android untuk memindahkan gambar tanpa bertanya setiap kali; aplikasi tidak membaca lokasi |
| Pengelolaan media (opsional) | Menghilangkan konfirmasi Android sebelum setiap pemindahan |
| Notifikasi (opsional) | Menampilkan kemajuan pengenalan teks |

## Transparansi

### Mengapa gratis

Saya membuat aplikasi ini untuk mengatasi masalah tangkapan layar saya sendiri, dan membagikannya karena orang lain mungkin mengalami hal yang sama. Tidak ada harga, iklan, tautan donasi, atau pelacakan, dan saya tidak berniat mencari uang darinya. Saya merawatnya di waktu luang, jadi mohon jangan mengharapkan jadwal rilis tetap atau dukungan yang terjamin. Lisensi GPL memungkinkan siapa pun melanjutkan proyek ini secara mandiri.

### Mengapa GPL

Saya memilih GNU General Public License (GPL) agar niat baik ini tidak disalahgunakan. Siapa pun boleh menggunakan, mempelajari, mengubah, dan membagikan aplikasi ini. Namun, siapa pun yang menyebarkan suatu versi, diubah atau tidak, juga harus menyediakan kode sumbernya dan memberi semua orang kebebasan yang sama. Memungut biaya tidak dilarang, tetapi tidak seorang pun boleh menjadikan aplikasi ini produk tertutup dan menghalangi orang lain demi keuntungan.

### Cara aplikasi ini dibuat

Aplikasi ini dikembangkan dengan AI. Gagasan (sesi, perjalanan waktu, dan catatan perjalanan), keputusan, dan pengujian di ponsel sungguhan berasal dari saya. Sebagian besar kode, pengujian otomatis, terjemahan, ilustrasi, dan dokumentasi ini ditulis oleh <b>Claude Opus 5.5</b> (`claude-opus-5-5`), model AI dari Anthropic, mengikuti arahan saya. Commit mencantumkan model ini sebagai rekan penulis (`Co-Authored-By: Claude Opus 5.5`). Sebelum diterbitkan, aplikasi dikembangkan secara tertutup, jadi riwayatnya dimulai dari versi publik pertama.

**Selain pengenalan teks opsional, aplikasi ini tidak berisi AI.** Untuk pencarian, mesin sumber terbuka Tesseract membaca teks pada tangkapan layar Anda dengan jaringan saraf kecil, sepenuhnya di ponsel Anda. Menonaktifkannya menghapus semua teks yang dikenali. Sesi hanya didasarkan pada waktu tiap tangkapan layar, dan nama aplikasi berasal dari nama berkas. Perjalanan waktu juga hanya membandingkan nama-nama ini.

### Apa yang sudah dan belum diperiksa

- Pengujian otomatis mencakup pengelompokan, perjalanan waktu, pemindahan, pengurungan, pencarian teks, setelan, bahasa, dan huruf besar. Pengujian berjalan di lingkungan Android simulasi.
- Di perangkat sungguhan, aplikasi ini sejauh ini hanya digunakan di satu Samsung Galaxy.
- Belum ada pihak independen yang meninjau kodenya. Tinjauan sangat diterima.
- Selain bahasa Jerman, belum ada teks yang diperiksa oleh penutur asli.

### Verifikasi unduhan Anda

Setiap rilis ditandatangani dengan kunci yang sama. Sidik jari SHA-256 sertifikatnya adalah:

```
4f862c0e95e0782d9a8a63b92f9f2edcaa7160ac365ad9324040bee4a99449a3
```

Untuk membandingkannya, jalankan `apksigner verify --print-certs` pada APK. Alat ini merupakan bagian dari Android SDK.

## Perlu diketahui

- <b>Topik bercampur:</b> jika Anda mencari dua hal sekaligus, keduanya masuk ke sesi yang sama. Batalkan pilihan gambar sebelum memindahkan, atau coba jeda yang lebih pendek.
- <b>Folder sumber:</b> aplikasi membaca setiap folder bernama `Screenshots`. Gambar yang dipindahkan ke tempat lain tidak lagi muncul di daftar, tetapi tetap dapat dijangkau lewat perjalanan waktu.
- <b>Folder kosong:</b> Android hanya melaporkan folder yang berisi gambar. Untuk memakai folder kosong di `DCIM`, ketik namanya.
- <b>Cadangan:</b> Aplikasi memindahkan gambar dan tidak menghapusnya. Meski begitu, cadangkan dahulu gambar penting, karena perangkat lunak yang sudah diuji pun bisa memiliki kesalahan. Penggunaan tanpa jaminan, lihat [lisensi](LICENSE).

## Pengembangan

Struktur kode, cara membangun, dan pengujian dijelaskan dalam [versi bahasa Inggris](README.md#development).

### Ikut membantu

Laporan bug, gagasan, tinjauan kode, dan terjemahan yang lebih baik sangat diterima, sebaiknya dalam bahasa Inggris atau Jerman. Ingat bahwa laporan bersifat publik, jadi jangan lampirkan tangkapan layar pribadi. [Buat laporan](https://github.com/m41z3/screenshot-organizer-android/issues).

## Lisensi

[GPL-3.0-or-later](LICENSE) © 2026 m41z3

Aplikasi ini juga berisi pustaka dari Google, JetBrains, dan lainnya, serta ikon dari Material Icons milik Google, semuanya berlisensi Apache 2.0. Daftar lengkapnya ada di setelan aplikasi, di bagian “Lisensi”.
