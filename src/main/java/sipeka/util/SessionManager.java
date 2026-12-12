package sipeka.util;

import sipeka.model.Pengguna;

public final class SessionManager {
    private static Pengguna current;
    private SessionManager() { }
    public static void login(Pengguna user) { current = user; }
    public static Pengguna current() { return current; }
    public static boolean hasRole(String role) { return current != null && current.peran().equals(role); }
    public static void logout() { current = null; }
}
