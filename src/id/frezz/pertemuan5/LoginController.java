/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package id.frezz.pertemuan5;

import javax.swing.JOptionPane;
import model.Enkripsi;
import model.Karyawan;
import id.frezz.pertemuan6.FormLogin;

/**
 *
 * @author Arueza
 */
public class LoginController {
    private final Karyawan karyawan = new Karyawan();
    private final Enkripsi enkripsi = new Enkripsi();

    public boolean validasi(javax.swing.JTextField userIdTextField, javax.swing.JPasswordField passwordField) {
        boolean valid = false, userIdSalah = false;
        String hashedInputPassword = "";

        if (!userIdTextField.getText().equals("")) {
            if (!valid) {
                if (karyawan.baca(userIdTextField.getText())) {
                    try {
                        hashedInputPassword = enkripsi.hashMD5(new String(passwordField.getPassword()));
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }

                    if (karyawan.getPassword().equalsIgnoreCase(hashedInputPassword)) {
                        valid = true;
                        FormLogin.tipe = "Karyawan";

                        // === Tambahan: Notifikasi berhasil login ===
                        JOptionPane.showMessageDialog(null,
                                "Login berhasil!\nSelamat datang, " + karyawan.getNama() + "!",
                                "Sukses",
                                JOptionPane.INFORMATION_MESSAGE);

                    } else {
                        userIdSalah = true;
                    }
                } else {
                    if (karyawan.getPesan().substring(0, 3).equalsIgnoreCase("KTP")) {
                        userIdSalah = true;
                    }
                }

                if (!valid) {
                    if (userIdSalah) {
                        JOptionPane.showMessageDialog(null,
                                "User ID atau password salah",
                                "Kesalahan",
                                JOptionPane.ERROR_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(null,
                                karyawan.getPesan(),
                                "Kesalahan",
                                JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
        } else {
            JOptionPane.showMessageDialog(null,
                    "User ID (KTP) tidak boleh kosong",
                    "Kesalahan",
                    JOptionPane.ERROR_MESSAGE);
        }

        return valid;
    }
}
