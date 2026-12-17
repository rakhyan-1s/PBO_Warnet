package com.belajarjavafx.util;

import com.belajarjavafx.models.SesiModel;

import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Membuat file Excel (.xlsx) berisi Laporan Penyewaan VOID NET.
 * Data yang ditulis berasal dari query database (SesiModel.laporan),
 * bukan data contoh. Dengan Apache POI.
 */
public final class ExcelExporter {

    private static final DateTimeFormatter FORMAT_PERIODE =
            DateTimeFormatter.ofPattern("dd-MM-yyyy");

    /** Warna tema VOID NET. */
    private static final byte[] UNGU_TUA = {(byte) 0x6D, 0x28, (byte) 0xD9};   // header tabel
    private static final byte[] UNGU_MUDA = {(byte) 0xF3, (byte) 0xF0, (byte) 0xFF}; // baris zebra
    private static final byte[] ABU_BORDER = {(byte) 0xD1, (byte) 0xD5, (byte) 0xDB};

    private ExcelExporter() {
        // utility class, tidak boleh diinstansiasi
    }

    /**
     * Menulis workbook laporan ke file .xlsx yang dipilih pengguna.
     *
     * @param tujuan           file .xlsx hasil dialog Save
     * @param data             baris laporan dari database (SesiModel.laporan)
     * @param dari             tanggal awal filter
     * @param sampai           tanggal akhir filter
     * @param totalPendapatan  total pendapatan pada periode (PembayaranModel.totalPendapatan)
     */
    public static void tulis(File tujuan, List<SesiModel.BarisSesi> data,
                             LocalDate dari, LocalDate sampai,
                             BigDecimal totalPendapatan) throws IOException {
        try (XSSFWorkbook wb = bangunWorkbook(data, dari, sampai, totalPendapatan);
             FileOutputStream out = new FileOutputStream(tujuan)) {
            wb.write(out);
        }
    }

    /** Menyusun workbook lengkap: judul, periode, header tabel, data, dan total. */
    static XSSFWorkbook bangunWorkbook(List<SesiModel.BarisSesi> data,
                                       LocalDate dari, LocalDate sampai,
                                       BigDecimal totalPendapatan) {
        XSSFWorkbook wb = new XSSFWorkbook();
        XSSFSheet sheet = wb.createSheet("Laporan Penyewaan");

        // ----- Gaya-gaya yang dipakai berulang -----
        XSSFFont fontJudul = wb.createFont();
        fontJudul.setBold(true);
        fontJudul.setFontHeightInPoints((short) 14);
        fontJudul.setColor(new XSSFColor(new byte[]{(byte) 0x1F, 0x24, 0x2B}, null));

        XSSFFont fontPutihBold = wb.createFont();
        fontPutihBold.setBold(true);
        fontPutihBold.setFontHeightInPoints((short) 11);
        fontPutihBold.setColor(new XSSFColor(new byte[]{(byte) 0xFF, (byte) 0xFF, (byte) 0xFF}, null));

        XSSFCellStyle styleJudul = (XSSFCellStyle) wb.createCellStyle();
        styleJudul.setFont(fontJudul);
        styleJudul.setAlignment(HorizontalAlignment.CENTER);
        styleJudul.setVerticalAlignment(VerticalAlignment.CENTER);

        XSSFCellStyle stylePeriode = (XSSFCellStyle) wb.createCellStyle();
        XSSFFont fontPeriode = wb.createFont();
        fontPeriode.setItalic(true);
        fontPeriode.setFontHeightInPoints((short) 11);
        fontPeriode.setColor(new XSSFColor(new byte[]{(byte) 0x55, 0x5B, 0x66}, null));
        stylePeriode.setFont(fontPeriode);
        stylePeriode.setAlignment(HorizontalAlignment.CENTER);

        XSSFCellStyle styleHeader = (XSSFCellStyle) wb.createCellStyle();
        styleHeader.setFont(fontPutihBold);
        styleHeader.setFillForegroundColor(new XSSFColor(UNGU_TUA, null));
        styleHeader.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        styleHeader.setAlignment(HorizontalAlignment.CENTER);
        styleHeader.setVerticalAlignment(VerticalAlignment.CENTER);
        pasangBorder(styleHeader);

        CellStyle styleTanggal = wb.createCellStyle();
        styleTanggal.setDataFormat(wb.createDataFormat().getFormat("dd/mm/yyyy hh:mm"));
        pasangBorder(styleTanggal);

        CellStyle styleAngka = wb.createCellStyle();
        styleAngka.setDataFormat(wb.createDataFormat().getFormat("#,##0"));
        pasangBorder(styleAngka);

        XSSFCellStyle styleTeks = (XSSFCellStyle) wb.createCellStyle();
        pasangBorder(styleTeks);

        XSSFCellStyle styleTeksTengah = (XSSFCellStyle) wb.createCellStyle();
        styleTeksTengah.setAlignment(HorizontalAlignment.CENTER);
        pasangBorder(styleTeksTengah);

        // Baris zebra (warna ungu muda) untuk baris data genap
        XSSFCellStyle styleZebraTeks = (XSSFCellStyle) wb.createCellStyle();
        styleZebraTeks.setFillForegroundColor(new XSSFColor(UNGU_MUDA, null));
        styleZebraTeks.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        pasangBorder(styleZebraTeks);

        XSSFCellStyle styleZebraTengah = (XSSFCellStyle) wb.createCellStyle();
        styleZebraTengah.setFillForegroundColor(new XSSFColor(UNGU_MUDA, null));
        styleZebraTengah.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        styleZebraTengah.setAlignment(HorizontalAlignment.CENTER);
        pasangBorder(styleZebraTengah);

        XSSFCellStyle styleZebraTanggal = (XSSFCellStyle) wb.createCellStyle();
        styleZebraTanggal.setDataFormat(wb.createDataFormat().getFormat("dd/mm/yyyy hh:mm"));
        styleZebraTanggal.setFillForegroundColor(new XSSFColor(UNGU_MUDA, null));
        styleZebraTanggal.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        pasangBorder(styleZebraTanggal);

        XSSFCellStyle styleZebraAngka = (XSSFCellStyle) wb.createCellStyle();
        styleZebraAngka.setDataFormat(wb.createDataFormat().getFormat("#,##0"));
        styleZebraAngka.setFillForegroundColor(new XSSFColor(UNGU_MUDA, null));
        styleZebraAngka.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        pasangBorder(styleZebraAngka);

        // ----- Baris 1: judul laporan -----
        Row judul = sheet.createRow(0);
        judul.setHeightInPoints(24);
        Cell cJudul = judul.createCell(0);
        cJudul.setCellValue("LAPORAN PENYEWAAN - VOID NET");
        cJudul.setCellStyle(styleJudul);
        sheet.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(0, 0, 0, 7));

        // ----- Baris 2: periode laporan -----
        Row periode = sheet.createRow(1);
        Cell cPeriode = periode.createCell(0);
        cPeriode.setCellValue("Periode: " + dari.format(FORMAT_PERIODE)
                + " s/d " + sampai.format(FORMAT_PERIODE)
                + "  |  Jumlah transaksi: " + data.size());
        cPeriode.setCellStyle(stylePeriode);
        sheet.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(1, 1, 0, 7));

        // ----- Baris 3 kosong sebagai jarak -----

        // ----- Baris 4: header tabel -----
        String[] headers = {"ID Sesi", "Pelanggan", "Komputer", "Waktu Mulai",
                "Durasi (Menit)", "Status", "Total (Rp)", "Pembayaran"};
        Row header = sheet.createRow(3);
        header.setHeightInPoints(20);
        for (int i = 0; i < headers.length; i++) {
            Cell cell = header.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(styleHeader);
        }

        // ----- Baris data (dari database) -----
        int baris = 4;
        for (SesiModel.BarisSesi b : data) {
            boolean zebra = (baris - 4) % 2 == 1;
            Row row = sheet.createRow(baris);

            Cell cId = row.createCell(0);
            cId.setCellValue(b.idSesi());
            cId.setCellStyle(zebra ? styleZebraTengah : styleTeksTengah);

            Cell cPelanggan = row.createCell(1);
            cPelanggan.setCellValue(b.namaPelanggan());
            cPelanggan.setCellStyle(zebra ? styleZebraTeks : styleTeks);

            Cell cPc = row.createCell(2);
            cPc.setCellValue(b.namaPc());
            cPc.setCellStyle(zebra ? styleZebraTeks : styleTeks);

            Cell cWaktu = row.createCell(3);
            if (b.waktuMulai() != null) {
                cWaktu.setCellValue(java.sql.Timestamp.valueOf(b.waktuMulai()));
                cWaktu.setCellStyle(zebra ? styleZebraTanggal : styleTanggal);
            } else {
                cWaktu.setCellValue("-");
                cWaktu.setCellStyle(zebra ? styleZebraTeks : styleTeks);
            }

            Cell cDurasi = row.createCell(4);
            if (b.durasi() != null) {
                cDurasi.setCellValue(b.durasi());
                cDurasi.setCellStyle(zebra ? styleZebraAngka : styleAngka);
            } else {
                cDurasi.setCellValue("-");
                cDurasi.setCellStyle(zebra ? styleZebraTengah : styleTeksTengah);
            }

            Cell cStatus = row.createCell(5);
            cStatus.setCellValue(b.status());
            cStatus.setCellStyle(zebra ? styleZebraTeks : styleTeks);

            Cell cTotal = row.createCell(6);
            cTotal.setCellValue(b.total() == null ? 0 : b.total().doubleValue());
            cTotal.setCellStyle(zebra ? styleZebraAngka : styleAngka);

            Cell cBayar = row.createCell(7);
            cBayar.setCellValue(b.sudahDibayar() ? "Lunas" : "Belum");
            cBayar.setCellStyle(zebra ? styleZebraTengah : styleTeksTengah);

            baris++;
        }

        // ----- Baris total pendapatan -----
        Row totalRow = sheet.createRow(baris);
        Cell cLabelTotal = totalRow.createCell(0);
        cLabelTotal.setCellValue("TOTAL PENDAPATAN");
        XSSFFont fontTotal = wb.createFont();
        fontTotal.setBold(true);
        fontTotal.setFontHeightInPoints((short) 12);
        XSSFCellStyle styleLabelTotal = (XSSFCellStyle) wb.createCellStyle();
        styleLabelTotal.setFont(fontTotal);
        styleLabelTotal.setAlignment(HorizontalAlignment.RIGHT);
        pasangBorder(styleLabelTotal);
        cLabelTotal.setCellStyle(styleLabelTotal);
        sheet.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(baris, baris, 0, 5));

        Cell cNilaiTotal = totalRow.createCell(6);
        cNilaiTotal.setCellValue(totalPendapatan == null ? 0 : totalPendapatan.doubleValue());
        XSSFCellStyle styleNilaiTotal = (XSSFCellStyle) wb.createCellStyle();
        styleNilaiTotal.setFont(fontTotal);
        styleNilaiTotal.setDataFormat(wb.createDataFormat().getFormat("#,##0"));
        pasangBorder(styleNilaiTotal);
        cNilaiTotal.setCellStyle(styleNilaiTotal);

        Cell cKosongTotal = totalRow.createCell(7);
        XSSFCellStyle styleKosongTotal = (XSSFCellStyle) wb.createCellStyle();
        pasangBorder(styleKosongTotal);
        cKosongTotal.setCellStyle(styleKosongTotal);

        // ----- Lebar kolom (1/256 karakter) -----
        int[] lebar = {10, 24, 16, 20, 15, 14, 16, 14};
        for (int i = 0; i < lebar.length; i++) {
            sheet.setColumnWidth(i, lebar[i] * 256);
        }

        // Header tetap terlihat saat pengguna menggulir data panjang
        sheet.createFreezePane(0, 4);

        return wb;
    }

    /** Border tipis abu-abu di keempat sisi sel. */
    private static void pasangBorder(CellStyle style) {
        XSSFCellStyle s = (XSSFCellStyle) style;
        XSSFColor abu = new XSSFColor(ABU_BORDER, null);
        s.setBorderTop(BorderStyle.THIN);
        s.setBorderBottom(BorderStyle.THIN);
        s.setBorderLeft(BorderStyle.THIN);
        s.setBorderRight(BorderStyle.THIN);
        s.setTopBorderColor(abu);
        s.setBottomBorderColor(abu);
        s.setLeftBorderColor(abu);
        s.setRightBorderColor(abu);
    }
}
