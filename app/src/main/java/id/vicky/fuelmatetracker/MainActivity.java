package id.vicky.fuelmatetracker;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private TextView tvNamaKendaraan, tvInfoKendaraan, tvRataRataKml, tvBiayaPerKm,
            tvBiayaBulanIni, tvTotalJarak, tvTotalLiter;
    private Button btnProfilKendaraan, btnMenuStatistik, btnMenuKalkulator, btnMenuServis,
            btnMenuGrafik, btnMenuAnggaran, btnMenuKomparasi, btnMenuPajak;
    private Spinner spFilterJenis;
    private RecyclerView rvRiwayatBbm;
    private ExtendedFloatingActionButton fabIsiBensin;

    private FuelDatabaseHelper dbHelper;
    private SharedPreferences prefs;

    private final String[] FILTER_BBM = {"Semua BBM", "Pertalite", "Pertamax", "Pertamax Turbo", "Shell Super", "Shell V-Power", "Dexlite", "Solar"};
    private String selectedFilter = "Semua BBM";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvNamaKendaraan = findViewById(R.id.tvNamaKendaraan);
        tvInfoKendaraan = findViewById(R.id.tvInfoKendaraan);
        tvRataRataKml = findViewById(R.id.tvRataRataKml);
        tvBiayaPerKm = findViewById(R.id.tvBiayaPerKm);
        tvBiayaBulanIni = findViewById(R.id.tvBiayaBulanIni);
        tvTotalJarak = findViewById(R.id.tvTotalJarak);
        tvTotalLiter = findViewById(R.id.tvTotalLiter);

        btnProfilKendaraan = findViewById(R.id.btnProfilKendaraan);
        btnMenuStatistik = findViewById(R.id.btnMenuStatistik);
        btnMenuKalkulator = findViewById(R.id.btnMenuKalkulator);
        btnMenuServis = findViewById(R.id.btnMenuServis);
        btnMenuGrafik = findViewById(R.id.btnMenuGrafik);
        btnMenuAnggaran = findViewById(R.id.btnMenuAnggaran);
        btnMenuKomparasi = findViewById(R.id.btnMenuKomparasi);
        btnMenuPajak = findViewById(R.id.btnMenuPajak);

        spFilterJenis = findViewById(R.id.spFilterJenis);
        rvRiwayatBbm = findViewById(R.id.rvRiwayatBbm);
        fabIsiBensin = findViewById(R.id.fabIsiBensin);

        dbHelper = new FuelDatabaseHelper(this);
        prefs = getSharedPreferences("KendaraanPref", Context.MODE_PRIVATE);

        rvRiwayatBbm.setLayoutManager(new LinearLayoutManager(this));

        ArrayAdapter<String> filterAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, FILTER_BBM);
        spFilterJenis.setAdapter(filterAdapter);
        spFilterJenis.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedFilter = FILTER_BBM[position];
                refreshDashboard();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        // Navigasi ke semua Activity
        btnProfilKendaraan.setOnClickListener(v -> startActivity(new Intent(this, VehicleProfileExportActivity.class)));
        btnMenuStatistik.setOnClickListener(v -> startActivity(new Intent(this, StatisticsActivity.class)));
        btnMenuKalkulator.setOnClickListener(v -> startActivity(new Intent(this, TripCalculatorActivity.class)));
        btnMenuServis.setOnClickListener(v -> startActivity(new Intent(this, ServiceReminderActivity.class)));

        // Navigasi 4 Menu Baru
        btnMenuGrafik.setOnClickListener(v -> startActivity(new Intent(this, VisualChartActivity.class)));
        btnMenuAnggaran.setOnClickListener(v -> startActivity(new Intent(this, FuelBudgetActivity.class)));
        btnMenuKomparasi.setOnClickListener(v -> startActivity(new Intent(this, FuelComparisonActivity.class)));
        btnMenuPajak.setOnClickListener(v -> startActivity(new Intent(this, TaxDocumentReminderActivity.class)));

        fabIsiBensin.setOnClickListener(v -> startActivity(new Intent(this, AddEditFuelActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshDashboard();
    }

    private void refreshDashboard() {
        Locale idLocale = new Locale("in", "ID");
        String namaMotor = prefs.getString("NAMA_KENDARAAN", "Honda Vario 125");
        String platNomor = prefs.getString("PLAT_NOMOR", "B 1234 XYZ");
        float targetIrit = prefs.getFloat("TARGET_IRIT", 45.0f);

        tvNamaKendaraan.setText(namaMotor);
        tvInfoKendaraan.setText(String.format(idLocale, "%s • Target Irit: %.1f km/L", platNomor, targetIrit));

        String bulanIni = new SimpleDateFormat("yyyy-MM", Locale.US).format(new Date());
        double biayaBulanIni = dbHelper.getBiayaBulanIni(bulanIni);
        double[] stats = dbHelper.getStatistikGlobal();

        double totalJarak = stats[0];
        double literValid = stats[1];
        double totalSemuaLiter = stats[2];
        double biayaValid = stats[3];

        double rataRataKml = (literValid > 0) ? (totalJarak / literValid) : 0;
        double biayaPerKm = (totalJarak > 0) ? (biayaValid / totalJarak) : 0;

        tvRataRataKml.setText(String.format(idLocale, "%.1f km/L", rataRataKml));
        tvBiayaPerKm.setText(FuelAdapter.formatRupiah(biayaPerKm) + "/km");
        tvBiayaBulanIni.setText(FuelAdapter.formatRupiah(biayaBulanIni));
        tvTotalJarak.setText(String.format(idLocale, "%,.0f km", totalJarak));
        tvTotalLiter.setText(String.format(idLocale, "%.1f L", totalSemuaLiter));

        List<FuelLog> logs = dbHelper.getAllLogs(selectedFilter);
        FuelAdapter adapter = new FuelAdapter(logs, targetIrit, log -> {
            String[] pilihan = {"Detail Struk & Lampiran Foto", "Edit Catatan BBM", "Hapus Catatan BBM"};
            new AlertDialog.Builder(this)
                    .setTitle(log.getJenisBbm() + " (" + log.getTanggal() + ")")
                    .setItems(pilihan, (dialog, which) -> {
                        if (which == 0) {
                            Intent intent = new Intent(this, RefuelReceiptGalleryActivity.class);
                            intent.putExtra("LOG_ID", log.getId());
                            intent.putExtra("LOG_TANGGAL", log.getTanggal());
                            intent.putExtra("LOG_JENIS", log.getJenisBbm());
                            intent.putExtra("LOG_ODO", log.getOdometer());
                            intent.putExtra("LOG_JARAK", log.getJarakTempuh());
                            intent.putExtra("LOG_LITER", log.getLiter());
                            intent.putExtra("LOG_HARGA", log.getHargaPerLiter());
                            intent.putExtra("LOG_BAYAR", log.getTotalBayar());
                            intent.putExtra("LOG_KML", log.getKmPerLiter());
                            intent.putExtra("LOG_CATATAN", log.getCatatan());
                            startActivity(intent);
                        } else if (which == 1) {
                            Intent intent = new Intent(this, AddEditFuelActivity.class);
                            intent.putExtra("EDIT_ID", log.getId());
                            intent.putExtra("EDIT_JENIS", log.getJenisBbm());
                            intent.putExtra("EDIT_ODO", log.getOdometer());
                            intent.putExtra("EDIT_BAYAR", log.getTotalBayar());
                            intent.putExtra("EDIT_HARGA", log.getHargaPerLiter());
                            intent.putExtra("EDIT_TANGGAL", log.getTanggal());
                            intent.putExtra("EDIT_CATATAN", log.getCatatan());
                            startActivity(intent);
                        } else {
                            dbHelper.hapusLog(log.getId());
                            Toast.makeText(this, "Catatan berhasil dihapus", Toast.LENGTH_SHORT).show();
                            refreshDashboard();
                        }
                    })
                    .show();
        });
        rvRiwayatBbm.setAdapter(adapter);
    }
}