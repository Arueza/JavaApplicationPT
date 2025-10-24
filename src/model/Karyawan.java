/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import id.frezz.pertemuan3.PesanDialog;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Arueza
 */
public class Karyawan {
    private String ktp, nama, password;
    private int ruang;
    private String pesan;
    private Object[][] list;

    private final Koneksi koneksi = new Koneksi();
    private final PesanDialog pesanDialog = new PesanDialog();

    // ==================== Getter & Setter ====================

    public String getKtp() {
        return ktp;
    }

    public void setKtp(String ktp) {
        this.ktp = ktp;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public int getRuang() {
        return ruang;
    }

    public void setRuang(int ruang) {
        this.ruang = ruang;
    }

    public String getPesan() {
        return pesan;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Object[][] getList() {
        return list;
    }

    public void setList(Object[][] list) {
        this.list = list;
    }

    // ==================== Fungsi Simpan ====================

    public boolean simpan() {
        boolean adaKesalahan = false;

        try (Connection connection = koneksi.getConnection()) {
            if (connection == null) {
                pesan = "Tidak dapat melakukan koneksi ke server\n" + koneksi.getPesanKesalahan();
                return false;
            }

            boolean simpan = false;
            int jumlahSimpan = 0;
            String SQLStatemen;

            // Cek apakah KTP sudah ada
            SQLStatemen = "SELECT * FROM tbkaryawan WHERE ktp=?";
            try (PreparedStatement psCek = connection.prepareStatement(SQLStatemen)) {
                psCek.setString(1, ktp);
                try (ResultSet rset = psCek.executeQuery()) {
                    if (rset.next()) {
                        if (pesanDialog.tampilkanPilihan("KTP sudah ada\nApakah data diperbaharui?", "Konfirmasi", new Object[]{"Ya", "Tidak"}) == 0) {
                            simpan = true;
                            SQLStatemen = "UPDATE tbkaryawan SET nama=?, ruang=?, password=? WHERE ktp=?";
                            try (PreparedStatement psUpdate = connection.prepareStatement(SQLStatemen)) {
                                psUpdate.setString(1, nama);
                                psUpdate.setInt(2, ruang);
                                psUpdate.setString(3, password);
                                psUpdate.setString(4, ktp);
                                jumlahSimpan = psUpdate.executeUpdate();
                            }
                        }
                    } else {
                        simpan = true;
                        SQLStatemen = "INSERT INTO tbkaryawan(ktp, nama, ruang, password) VALUES (?,?,?,?)";
                        try (PreparedStatement psInsert = connection.prepareStatement(SQLStatemen)) {
                            psInsert.setString(1, ktp);
                            psInsert.setString(2, nama);
                            psInsert.setInt(3, ruang);
                            psInsert.setString(4, password);
                            jumlahSimpan = psInsert.executeUpdate();
                        }
                    }
                }
            }

            if (simpan && jumlahSimpan < 1) {
                adaKesalahan = true;
                pesan = "Gagal menyimpan data karyawan";
            }

        } catch (SQLException ex) {
            adaKesalahan = true;
            pesan = "Tidak dapat membuka tabel tbkaryawan\n" + ex.getMessage();
        }

        return !adaKesalahan;
    }

    // ==================== Fungsi Baca (1 data) ====================

    public boolean baca(String ktp) {
        boolean adaKesalahan = false;

        this.ktp = "";
        this.nama = "";
        this.ruang = 0;
        this.password = "";

        try (Connection connection = koneksi.getConnection()) {
            if (connection == null) {
                pesan = "Tidak dapat melakukan koneksi ke server\n" + koneksi.getPesanKesalahan();
                return false;
            }

            String SQLStatemen = "SELECT * FROM tbkaryawan WHERE ktp=?";
            try (PreparedStatement ps = connection.prepareStatement(SQLStatemen)) {
                ps.setString(1, ktp);
                try (ResultSet rset = ps.executeQuery()) {
                    if (rset.next()) {
                        this.ktp = rset.getString("ktp");
                        this.nama = rset.getString("nama");
                        this.ruang = rset.getInt("ruang");
                        this.password = rset.getString("password");
                    } else {
                        adaKesalahan = true;
                        pesan = "KTP \"" + ktp + "\" tidak ditemukan";
                    }
                }
            }

        } catch (SQLException ex) {
            adaKesalahan = true;
            pesan = "Tidak dapat membuka tabel tbkaryawan\n" + ex.getMessage();
        }

        return !adaKesalahan;
    }

    // ==================== Fungsi Baca Semua Data ====================

    public boolean bacaData() {
        boolean adaKesalahan = false;
        list = new Object[0][0];

        try (Connection connection = koneksi.getConnection()) {
            if (connection == null) {
                pesan = "Tidak dapat melakukan koneksi ke server\n" + koneksi.getPesanKesalahan();
                return false;
            }

            String SQLStatemen = "SELECT ktp, nama FROM tbkaryawan";
            try (PreparedStatement ps = connection.prepareStatement(SQLStatemen)) {
                try (ResultSet rset = ps.executeQuery()) {

                    List<Object[]> tempList = new ArrayList<>();
                    while (rset.next()) {
                        tempList.add(new Object[]{
                            rset.getString("ktp"),
                            rset.getString("nama")
                        });
                    }

                    list = tempList.toArray(new Object[0][0]);
                }
            }

        } catch (SQLException ex) {
            adaKesalahan = true;
            pesan = "Tidak dapat membaca data\n" + ex.getMessage();
        }

        return !adaKesalahan;
    }

    // ==================== Fungsi Hapus ====================

    public boolean hapus(String ktp) {
        boolean adaKesalahan = false;

        try (Connection connection = koneksi.getConnection()) {
            if (connection == null) {
                pesan = "Tidak dapat melakukan koneksi ke server\n" + koneksi.getPesanKesalahan();
                return false;
            }

            String SQLStatemen = "DELETE FROM tbkaryawan WHERE ktp=?";
            try (PreparedStatement ps = connection.prepareStatement(SQLStatemen)) {
                ps.setString(1, ktp);
                int jumlahHapus = ps.executeUpdate();

                if (jumlahHapus < 1) {
                    adaKesalahan = true;
                    pesan = "Data karyawan dengan KTP " + ktp + " tidak ditemukan";
                }
            }

        } catch (SQLException ex) {
            adaKesalahan = true;
            pesan = "Tidak dapat membuka tabel tbkaryawan\n" + ex.getMessage();
        }

        return !adaKesalahan;
    }
}
