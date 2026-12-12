package sipeka.model;

public final class OpsiItem {
    private final int id;
    private final String kelompok;
    private final String label;
    private final int nilai;

    public OpsiItem(int id, String kelompok, String label, int nilai) {
        this.id = id;
        this.kelompok = kelompok;
        this.label = label;
        this.nilai = nilai;
    }

    public int getId() { return id; }
    public String getKelompok() { return kelompok; }
    public String getLabel() { return label; }
    public int getNilai() { return nilai; }
    @Override public String toString() { return label + " (nilai " + nilai + ")"; }
}
