package sipeka.model;

import java.time.LocalDateTime;

public final class UserSession {
    private final int id;
    private final String nama;
    private final String username;
    private final String peran;
    private LocalDateTime aktivitasTerakhir;

    public UserSession(int id, String nama, String username, String peran) {
        this.id = id;
        this.nama = nama;
        this.username = username;
        this.peran = peran;
        this.aktivitasTerakhir = LocalDateTime.now();
    }

    public int getId() { return id; }
    public String getNama() { return nama; }
    public String getUsername() { return username; }
    public String getPeran() { return peran; }
    public LocalDateTime getAktivitasTerakhir() { return aktivitasTerakhir; }
    public void touch() { aktivitasTerakhir = LocalDateTime.now(); }
    public boolean expired() { return aktivitasTerakhir.plusMinutes(30).isBefore(LocalDateTime.now()); }
    public boolean isAdmin() { return "admin".equals(peran); }
    public boolean isDesa() { return "pemerintah desa".equals(peran); }
    public boolean isWarga() { return "warga".equals(peran); }
}
