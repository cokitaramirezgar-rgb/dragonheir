package com.dragonheir.net;

/** Estado del jugador local, actualizado por SyncPayload. Sin imports de cliente: seguro en servidor. */
public class ClientDragonState {
    private static boolean active;
    private static int chi;

    public static void set(boolean a, int c) {
        active = a;
        chi = c;
    }

    public static boolean active() { return active; }
    public static int chi() { return chi; }
}
