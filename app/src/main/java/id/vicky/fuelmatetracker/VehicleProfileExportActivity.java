package id.vicky.fuelmatetracker;

import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class VehicleProfileExportActivity extends AppCompatActivity {

    private FuelDatabaseHelper db;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vehicle_profile_export);

        EditText etNama = findViewById(R.id.etProfNama);
        EditText etPlat = findViewById(R.id.etProfPlat);
        EditText etTarget = findViewById(R.id.etProfTarget);
        Button btnSimpan = findViewById(R.id.btnSimpanProfil);
        Button btnExportPdf = findViewById(R.id.btnExportShareCsv);
        Button btnKembali = findViewById(R.id.btnBackProfile);

        prefs = getSharedPreferences("KendaraanPref", Context.MODE_PRIVATE);
        db = new FuelDatabaseHelper(this);

        etNama.setText(prefs.getString("NAMA_KENDARAAN", "Honda Vario 125"));
        etPlat.setText(prefs.getString("PLAT_NOMOR", "B 1234 XYZ"));
        etTarget.setText(String.valueOf(prefs.getFloat("TARGET_IRIT", 45.0f)));

        btnSimpan.setOnClickListener(v -> {
            String nama = etNama.getText().toString().trim();
            String plat = etPlat.getText().toString().trim();
            String target = etTarget.getText().toString().trim();

            if (!nama.isEmpty() && !target.isEmpty()) {
                prefs.edit()
                        .putString("NAMA_KENDARAAN", nama)
                        .putString("PLAT_NOMOR", plat)
                        .putFloat("TARGET_IRIT", Float.parseFloat(target))
                        .apply();
                Toast.makeText(this, "Profil kendaraan diperbarui!", Toast.LENGTH_SHORT).show();
            }
        });

        btnExportPdf.setOnClickListener(v -> generateDanBagikanPdf());
        btnKembali.setOnClickListener(v -> finish());
    }

    private void generateDanBagikanPdf() {
        List<FuelLog> logs = db.getAllLogs("Semua BBM");
        if (logs.isEmpty()) {
            Toast.makeText(this, "Belum ada data pengisian BBM untuk diekspor!", Toast.LENGTH_SHORT).show();
            return;
        }

        Locale idLocale = new Locale("in", "ID");
        String namaKendaraan = prefs.getString("NAMA_KENDARAAN", "Honda Vario 125");
        String platNomor = prefs.getString("PLAT_NOMOR", "B 1234 XYZ");
        String tanggalCetak = new SimpleDateFormat("dd MMMM yyyy, HH:mm", idLocale).format(new Date());

        double[] stats = db.getStatistikGlobal();
        double totalPengeluaranSemua = 0;
        for (FuelLog l : logs) {
            totalPengeluaranSemua += l.getTotalBayar();
        }
        double totalJarak = stats[0];
        double rataKml = stats[1] > 0 ? (stats[0] / stats[1]) : 0;

        PdfDocument pdfDocument = new PdfDocument();
        Paint paintTitle = new Paint();
        Paint paintHeader = new Paint();
        Paint paintText = new Paint();
        Paint paintBox = new Paint();
        Paint paintLine = new Paint();

        paintTitle.setColor(Color.parseColor("#1565C0"));
        paintTitle.setTextSize(18f);
        paintTitle.setFakeBoldText(true);

        paintHeader.setColor(Color.WHITE);
        paintHeader.setTextSize(10f);
        paintHeader.setFakeBoldText(true);

        paintText.setColor(Color.BLACK);
        paintText.setTextSize(10f);

        paintLine.setColor(Color.LTGRAY);
        paintLine.setStrokeWidth(1f);

        int pageNumber = 1;
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(595, 842, pageNumber).create();
        PdfDocument.Page page = pdfDocument.startPage(pageInfo);
        Canvas canvas = page.getCanvas();

        int y = 45;

        // 1. Judul & Identitas Kendaraan
        canvas.drawText("LAPORAN RIWAYAT PENGISIAN BBM - FUELMATE TRACKER", 35, y, paintTitle);
        y += 20;
        paintText.setColor(Color.DKGRAY);
        canvas.drawText("Kendaraan: " + namaKendaraan + " (" + platNomor + ")   |   Dicetak: " + tanggalCetak, 35, y, paintText);
        y += 18;

        // 2. Kotak Ringkasan Utama
        paintBox.setColor(Color.parseColor("#E3F2FD"));
        canvas.drawRect(35, y, 560, y + 62, paintBox);

        paintText.setColor(Color.BLACK);
        paintText.setFakeBoldText(true);
        paintText.setTextSize(11f);
        canvas.drawText("Total Pengeluaran BBM : " + FuelAdapter.formatRupiah(totalPengeluaranSemua), 48, y + 22, paintText);
        canvas.drawText(String.format(idLocale, "Total Jarak Tempuh     : %,.0f km", totalJarak), 48, y + 44, paintText);

        canvas.drawText(String.format(idLocale, "Total Volume BBM   : %.2f Liter", stats[2]), 330, y + 22, paintText);
        canvas.drawText(String.format(idLocale, "Rata-rata Efisiensi : %.1f km/L", rataKml), 330, y + 44, paintText);

        y += 80;

        // 3. Header Tabel Riwayat + Lokasi SPBU
        paintBox.setColor(Color.parseColor("#1565C0"));
        canvas.drawRect(35, y, 560, y + 24, paintBox);
        int textY = y + 16;
        canvas.drawText("Tanggal", 42, textY, paintHeader);
        canvas.drawText("BBM", 110, textY, paintHeader);
        canvas.drawText("SPBU / Catatan Lokasi", 175, textY, paintHeader);
        canvas.drawText("Odo (km)", 335, textY, paintHeader);
        canvas.drawText("Jarak", 400, textY, paintHeader);
        canvas.drawText("Liter", 450, textY, paintHeader);
        canvas.drawText("Total Bayar", 495, textY, paintHeader);

        y += 38;
        paintText.setFakeBoldText(false);
        paintText.setTextSize(9.5f);

        // 4. Isi Baris Tabel
        for (FuelLog log : logs) {
            if (y > 790) {
                pdfDocument.finishPage(page);
                pageNumber++;
                pageInfo = new PdfDocument.PageInfo.Builder(595, 842, pageNumber).create();
                page = pdfDocument.startPage(pageInfo);
                canvas = page.getCanvas();
                y = 45;
            }

            String lokasiSpbu = (log.getCatatan() == null || log.getCatatan().trim().isEmpty())
                    ? "-" : log.getCatatan().trim();
            if (lokasiSpbu.length() > 26) {
                lokasiSpbu = lokasiSpbu.substring(0, 23) + "...";
            }

            canvas.drawText(log.getTanggal(), 42, y, paintText);
            canvas.drawText(log.getJenisBbm(), 110, y, paintText);
            canvas.drawText(lokasiSpbu, 175, y, paintText);
            canvas.drawText(String.format(idLocale, "%,.0f", log.getOdometer()), 335, y, paintText);
            canvas.drawText(log.getJarakTempuh() > 0 ? String.format(idLocale, "+%.0f km", log.getJarakTempuh()) : "Awal", 400, y, paintText);
            canvas.drawText(String.format(idLocale, "%.2f L", log.getLiter()), 450, y, paintText);
            canvas.drawText(FuelAdapter.formatRupiah(log.getTotalBayar()), 495, y, paintText);

            canvas.drawLine(35, y + 6, 560, y + 6, paintLine);
            y += 22;
        }

        pdfDocument.finishPage(page);

        // 5. Simpan File PDF ke Folder Downloads & Buka Dialog Share
        String fileName = "Laporan_BBM_" + namaKendaraan.replaceAll("\\s+", "_") + "_" +
                new SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(new Date()) + ".pdf";

        try {
            Uri pdfUri = null;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentValues values = new ContentValues();
                values.put(MediaStore.Downloads.DISPLAY_NAME, fileName);
                values.put(MediaStore.Downloads.MIME_TYPE, "application/pdf");
                values.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);

                pdfUri = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
                if (pdfUri != null) {
                    OutputStream out = getContentResolver().openOutputStream(pdfUri);
                    pdfDocument.writeTo(out);
                    if (out != null) out.close();
                }
            } else {
                File dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                if (!dir.exists()) dir.mkdirs();
                File file = new File(dir, fileName);
                FileOutputStream fos = new FileOutputStream(file);
                pdfDocument.writeTo(fos);
                fos.close();
                pdfUri = Uri.fromFile(file);
            }

            pdfDocument.close();
            Toast.makeText(this, "PDF tersimpan di folder Downloads:\n" + fileName, Toast.LENGTH_LONG).show();

            if (pdfUri != null) {
                Intent shareIntent = new Intent(Intent.ACTION_SEND);
                shareIntent.setType("application/pdf");
                shareIntent.putExtra(Intent.EXTRA_STREAM, pdfUri);
                shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Laporan BBM - " + namaKendaraan);
                shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                startActivity(Intent.createChooser(shareIntent, "Buka atau Bagikan Laporan PDF"));
            }
        } catch (Exception e) {
            pdfDocument.close();
            Toast.makeText(this, "Gagal membuat PDF: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
}