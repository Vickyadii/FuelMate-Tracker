package id.vicky.fuelmatetracker;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class FuelDatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "fuelmate.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_FUEL = "fuel_logs";
    private static final String COL_ID = "id";
    private static final String COL_TANGGAL = "tanggal";
    private static final String COL_JENIS = "jenis_bbm";
    private static final String COL_ODOMETER = "odometer";
    private static final String COL_JARAK = "jarak_tempuh";
    private static final String COL_LITER = "liter";
    private static final String COL_HARGA_LITER = "harga_per_liter";
    private static final String COL_TOTAL_BAYAR = "total_bayar";
    private static final String COL_KML = "km_per_liter";
    private static final String COL_CATATAN = "catatan";

    public FuelDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String sql = "CREATE TABLE " + TABLE_FUEL + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_TANGGAL + " TEXT, " +
                COL_JENIS + " TEXT, " +
                COL_ODOMETER + " REAL, " +
                COL_JARAK + " REAL, " +
                COL_LITER + " REAL, " +
                COL_HARGA_LITER + " REAL, " +
                COL_TOTAL_BAYAR + " REAL, " +
                COL_KML + " REAL, " +
                COL_CATATAN + " TEXT)";
        db.execSQL(sql);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_FUEL);
        onCreate(db);
    }

    public double getLastOdometer() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT MAX(" + COL_ODOMETER + ") FROM " + TABLE_FUEL, null);
        double maxOdo = 0;
        if (cursor.moveToFirst()) {
            maxOdo = cursor.getDouble(0);
        }
        cursor.close();
        return maxOdo;
    }

    public boolean tambahLog(String tanggal, String jenisBbm, double odometer, double liter,
                             double hargaPerLiter, double totalBayar, String catatan) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_TANGGAL, tanggal);
        values.put(COL_JENIS, jenisBbm);
        values.put(COL_ODOMETER, odometer);
        values.put(COL_JARAK, 0);
        values.put(COL_LITER, liter);
        values.put(COL_HARGA_LITER, hargaPerLiter);
        values.put(COL_TOTAL_BAYAR, totalBayar);
        values.put(COL_KML, 0);
        values.put(COL_CATATAN, catatan);

        long res = db.insert(TABLE_FUEL, null, values);
        recalculateAllMetrics();
        return res != -1;
    }

    public boolean updateLog(int id, String tanggal, String jenisBbm, double odometer, double liter,
                             double hargaPerLiter, double totalBayar, String catatan) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_TANGGAL, tanggal);
        values.put(COL_JENIS, jenisBbm);
        values.put(COL_ODOMETER, odometer);
        values.put(COL_LITER, liter);
        values.put(COL_HARGA_LITER, hargaPerLiter);
        values.put(COL_TOTAL_BAYAR, totalBayar);
        values.put(COL_CATATAN, catatan);

        int rows = db.update(TABLE_FUEL, values, COL_ID + "=?", new String[]{String.valueOf(id)});
        recalculateAllMetrics();
        return rows > 0;
    }

    public boolean hapusLog(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_FUEL, COL_ID + "=?", new String[]{String.valueOf(id)});
        recalculateAllMetrics();
        return rows > 0;
    }

    public void recalculateAllMetrics() {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + COL_ID + ", " + COL_ODOMETER + ", " + COL_LITER +
                " FROM " + TABLE_FUEL + " ORDER BY " + COL_ODOMETER + " ASC, " + COL_ID + " ASC", null);

        double prevOdo = -1;
        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(0);
                double currentOdo = cursor.getDouble(1);
                double liter = cursor.getDouble(2);

                double jarak = 0;
                double kml = 0;

                if (prevOdo >= 0 && currentOdo > prevOdo) {
                    jarak = currentOdo - prevOdo;
                    if (liter > 0) {
                        kml = jarak / liter;
                    }
                }
                prevOdo = currentOdo;

                ContentValues cv = new ContentValues();
                cv.put(COL_JARAK, jarak);
                cv.put(COL_KML, kml);
                db.update(TABLE_FUEL, cv, COL_ID + "=?", new String[]{String.valueOf(id)});
            } while (cursor.moveToNext());
        }
        cursor.close();
    }

    public List<FuelLog> getAllLogs(String filterJenis) {
        List<FuelLog> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT * FROM " + TABLE_FUEL;
        String[] args = null;
        if (!filterJenis.equals("Semua BBM")) {
            query += " WHERE " + COL_JENIS + "=?";
            args = new String[]{filterJenis};
        }
        query += " ORDER BY " + COL_ODOMETER + " DESC, " + COL_ID + " DESC";

        Cursor cursor = db.rawQuery(query, args);
        if (cursor.moveToFirst()) {
            do {
                list.add(new FuelLog(
                        cursor.getInt(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getDouble(3),
                        cursor.getDouble(4),
                        cursor.getDouble(5),
                        cursor.getDouble(6),
                        cursor.getDouble(7),
                        cursor.getDouble(8),
                        cursor.getString(9)
                ));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public double getBiayaBulanIni(String prefixBulan) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT SUM(" + COL_TOTAL_BAYAR + ") FROM " + TABLE_FUEL +
                " WHERE " + COL_TANGGAL + " LIKE ?", new String[]{prefixBulan + "%"});
        double total = c.moveToFirst() ? c.getDouble(0) : 0;
        c.close();
        return total;
    }

    public double[] getStatistikGlobal() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT SUM(" + COL_JARAK + "), " +
                "SUM(CASE WHEN " + COL_JARAK + " > 0 THEN " + COL_LITER + " ELSE 0 END), " +
                "SUM(" + COL_LITER + "), " +
                "SUM(CASE WHEN " + COL_JARAK + " > 0 THEN " + COL_TOTAL_BAYAR + " ELSE 0 END) " +
                "FROM " + TABLE_FUEL, null);

        double[] stats = new double[4];
        if (c.moveToFirst()) {
            stats[0] = c.getDouble(0);
            stats[1] = c.getDouble(1);
            stats[2] = c.getDouble(2);
            stats[3] = c.getDouble(3);
        }
        c.close();
        return stats;
    }

    public List<String> getStatistikPerJenisBbm() {
        List<String> hasil = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT " + COL_JENIS + ", COUNT(*), SUM(" + COL_LITER + "), " +
                "SUM(" + COL_TOTAL_BAYAR + "), AVG(CASE WHEN " + COL_KML + " > 0 THEN " + COL_KML + " END) " +
                "FROM " + TABLE_FUEL + " GROUP BY " + COL_JENIS, null);

        if (c.moveToFirst()) {
            do {
                String jenis = c.getString(0);
                int kaliIsi = c.getInt(1);
                double totalLiter = c.getDouble(2);
                double totalBiaya = c.getDouble(3);
                double avgKml = c.getDouble(4);

                hasil.add(String.format(new Locale("in", "ID"),
                        "• %s (%dx isi)\n   Total: %.1f L | %s | Rata-rata: %.1f km/L",
                        jenis, kaliIsi, totalLiter, FuelAdapter.formatRupiah(totalBiaya), avgKml));
            } while (c.moveToNext());
        }
        c.close();
        return hasil;
    }

    // Ambil maksimal 6 titik efisiensi terbaru untuk VisualChartActivity
    public List<FuelLog> getRecentEfficiencyChartData() {
        List<FuelLog> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_FUEL + " WHERE " + COL_KML + " > 0 " +
                "ORDER BY " + COL_ODOMETER + " DESC LIMIT 6", null);
        if (cursor.moveToFirst()) {
            do {
                list.add(new FuelLog(
                        cursor.getInt(0), cursor.getString(1), cursor.getString(2),
                        cursor.getDouble(3), cursor.getDouble(4), cursor.getDouble(5),
                        cursor.getDouble(6), cursor.getDouble(7), cursor.getDouble(8),
                        cursor.getString(9)
                ));
            } while (cursor.moveToNext());
        }
        cursor.close();
        Collections.reverse(list); // Urutkan dari lama ke baru untuk grafik kiri -> kanan
        return list;
    }

    // Ambil rata-rata km/L untuk jenis BBM tertentu (untuk FuelComparisonActivity)
    public double getAverageKmlByJenis(String jenisBbm) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT AVG(" + COL_KML + ") FROM " + TABLE_FUEL +
                " WHERE " + COL_JENIS + "=? AND " + COL_KML + " > 0", new String[]{jenisBbm});
        double avg = c.moveToFirst() ? c.getDouble(0) : 0;
        c.close();
        return avg;
    }
}