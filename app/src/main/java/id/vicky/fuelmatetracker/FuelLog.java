package id.vicky.fuelmatetracker;

public class FuelLog {
    private int id;
    private String tanggal;
    private String jenisBbm;
    private double odometer;
    private double jarakTempuh;
    private double liter;
    private double hargaPerLiter;
    private double totalBayar;
    private double kmPerLiter;
    private String catatan;

    public FuelLog(int id, String tanggal, String jenisBbm, double odometer, double jarakTempuh,
                   double liter, double hargaPerLiter, double totalBayar, double kmPerLiter, String catatan) {
        this.id = id;
        this.tanggal = tanggal;
        this.jenisBbm = jenisBbm;
        this.odometer = odometer;
        this.jarakTempuh = jarakTempuh;
        this.liter = liter;
        this.hargaPerLiter = hargaPerLiter;
        this.totalBayar = totalBayar;
        this.kmPerLiter = kmPerLiter;
        this.catatan = catatan;
    }

    public int getId() { return id; }
    public String getTanggal() { return tanggal; }
    public String getJenisBbm() { return jenisBbm; }
    public double getOdometer() { return odometer; }
    public double getJarakTempuh() { return jarakTempuh; }
    public double getLiter() { return liter; }
    public double getHargaPerLiter() { return hargaPerLiter; }
    public double getTotalBayar() { return totalBayar; }
    public double getKmPerLiter() { return kmPerLiter; }
    public String getCatatan() { return catatan; }
}