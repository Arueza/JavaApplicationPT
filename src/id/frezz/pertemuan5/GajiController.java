/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package id.frezz.pertemuan5;

import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JComboBox;

import model.Karyawan;
import model.Pekerjaan;
import model.Gaji;
import id.frezz.pertemuan2.FormLihatKaryawan;
import id.frezz.pertemuan3.FormLihatPekerjaan;
import id.frezz.pertemuan1.FormUtama;

/**
 *
 * @author Arueza
 */
public class GajiController {
    private final Karyawan karyawan = new Karyawan();
    private final Pekerjaan pekerjaan = new Pekerjaan();
    private final Gaji gaji = new Gaji();
    private FormLihatKaryawan formLihatKaryawan;
    private FormLihatPekerjaan formLihatPekerjaan;

    /**
     * Mencari data karyawan berdasarkan KTP
     */
    public void cariKaryawan(JTextField ktp) {
        if (ktp.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "KTP tidak boleh kosong!", "Kesalahan", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!karyawan.baca(ktp.getText())) {
            FormUtama.formGaji.setNama("");
            FormUtama.formGaji.setRuang("");
            FormUtama.formGaji.clearGajiTable();
            JOptionPane.showMessageDialog(null, karyawan.getPesan(), "Kesalahan", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Jika berhasil dibaca
        FormUtama.formGaji.setNama(karyawan.getNama());
        FormUtama.formGaji.setRuang(Integer.toString(karyawan.getRuang()));
        FormUtama.formGaji.clearGajiTable();

        int jumlahGaji = 0;
        if (gaji.baca(ktp.getText())) {
            Object[][] listGaji = gaji.getListGaji();
            if (listGaji != null && listGaji.length > 0) {
                for (Object[] row : listGaji) {
                    if (row[0] != null && !((String) row[0]).isEmpty()) {
                        String namaPekerjaan = "";
                        if (pekerjaan.baca((String) row[0])) {
                            namaPekerjaan = pekerjaan.getNamaPekerjaan();
                        }
                        FormUtama.formGaji.setTambahGaji(new Object[]{
                            row[0], namaPekerjaan, row[1], row[2], row[3]
                        });
                        jumlahGaji++;
                    }
                }
            }
        }

        if (jumlahGaji == 0) {
            FormUtama.formGaji.setTambahGaji(new Object[]{});
        }
    }

    /**
     * Menampilkan daftar karyawan dalam dialog
     */
    public void tampilkanFormLihatKaryawan() {
        formLihatKaryawan = new FormLihatKaryawan(null, true);
        if (!karyawan.bacaData()) {
            JOptionPane.showMessageDialog(null, karyawan.getPesan());
            return;
        }

        formLihatKaryawan.tampilkanData(karyawan.getList());
        formLihatKaryawan.setVisible(true);

        if (formLihatKaryawan.getKtpDipilih().isEmpty()) return;

        if (!karyawan.baca(formLihatKaryawan.getKtpDipilih())) {
            JOptionPane.showMessageDialog(null, karyawan.getPesan());
            return;
        }

        FormUtama.formGaji.setKtp(karyawan.getKtp());
        FormUtama.formGaji.setNama(karyawan.getNama());
        FormUtama.formGaji.setRuang(Integer.toString(karyawan.getRuang()));
        FormUtama.formGaji.clearGajiTable();

        int jumlahGaji = 0;
        if (gaji.baca(formLihatKaryawan.getKtpDipilih())) {
            Object[][] listGaji = gaji.getListGaji();
            if (listGaji != null && listGaji.length > 0) {
                for (Object[] row : listGaji) {
                    if (row[0] != null && !((String) row[0]).isEmpty()) {
                        String namaPekerjaan = "";
                        if (pekerjaan.baca((String) row[0])) {
                            namaPekerjaan = pekerjaan.getNamaPekerjaan();
                        }
                        FormUtama.formGaji.setTambahGaji(new Object[]{
                            row[0], namaPekerjaan, row[1], row[2], row[3]
                        });
                        jumlahGaji++;
                    }
                }
            }
        }

        if (jumlahGaji == 0) {
            FormUtama.formGaji.setTambahGaji(new Object[]{});
        }
    }

    /**
     * Menampilkan daftar pekerjaan
     */
    public void tampilkanFormLihatPekerjaan() {
        formLihatPekerjaan = new FormLihatPekerjaan(null, true);
        if (!pekerjaan.bacaData()) {
            JOptionPane.showMessageDialog(null, pekerjaan.getPesan());
            return;
        }

        formLihatPekerjaan.tampilkanData(pekerjaan.getList());
        formLihatPekerjaan.setVisible(true);

        String kodePekerjaan = formLihatPekerjaan.getKodePekerjaanDipilih();
        if (kodePekerjaan.isEmpty()) return;

        if (pekerjaan.baca(kodePekerjaan)) {
            FormUtama.formGaji.setTambahGaji(new Object[]{
                pekerjaan.getKodePekerjaan(), pekerjaan.getNamaPekerjaan(), "", "", ""
            });
        } else {
            FormUtama.formGaji.setTambahGaji(new Object[]{
                kodePekerjaan, "", "", "", ""
            });
        }
    }
    

    /**
     * Mencari pekerjaan berdasarkan kode
     */
    public void cariPekerjaan(String kodePekerjaan) {
        if (pekerjaan.baca(kodePekerjaan)) {
            FormUtama.formGaji.setNamaPekerjaan(pekerjaan.getNamaPekerjaan());
        } else {
            FormUtama.formGaji.setNamaPekerjaan("");
            FormUtama.formGaji.hapusGaji();
            JOptionPane.showMessageDialog(null, pekerjaan.getPesan(), "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }
    

    /**
     * Menyimpan data gaji
     */
    public void simpan(JTextField ktp, JTable gajiTable) {
        if (ktp.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "KTP tidak boleh kosong!", "Kesalahan", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (gajiTable.getRowCount() == 0) {
            JOptionPane.showMessageDialog(null, "Tabel gaji masih kosong!", "Kesalahan", JOptionPane.ERROR_MESSAGE);
            return;
        }

        gaji.setKtp(ktp.getText());
        Object[][] listGaji = new Object[gajiTable.getRowCount()][4];
        for (int i = 0; i < gajiTable.getRowCount(); i++) {
            listGaji[i][0] = gajiTable.getValueAt(i, 0);
            listGaji[i][1] = gajiTable.getValueAt(i, 2);
            listGaji[i][2] = gajiTable.getValueAt(i, 3);
            listGaji[i][3] = gajiTable.getValueAt(i, 4);
        }
        gaji.setListGaji(listGaji);

        if (gaji.simpan()) {
            JOptionPane.showMessageDialog(null, "Data gaji berhasil disimpan!");
            FormUtama.formGaji.setKtp("");
            FormUtama.formGaji.setNama("");
            FormUtama.formGaji.setRuang("");
            FormUtama.formGaji.clearGajiTable();
        } else {
            JOptionPane.showMessageDialog(null, gaji.getPesan(), "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }
    

    /**
     * Cetak laporan gaji berdasarkan ruang
     */
    public void cetakLaporan(JComboBox ruangComboBox) {
        int ruang = 0;
        if (ruangComboBox.getSelectedIndex() > 0) {
            ruang = Integer.parseInt(ruangComboBox.getSelectedItem().toString());
        }

        if (!gaji.cetakLaporan(ruang)) {
            JOptionPane.showMessageDialog(null, gaji.getPesan(), "Kesalahan", JOptionPane.ERROR_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(null, "Laporan gaji berhasil dicetak!");
        }
    }
    

    
}
