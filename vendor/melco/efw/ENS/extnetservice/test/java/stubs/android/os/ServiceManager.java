package android.os;

public final class ServiceManager {

    public static IBinder sBinder = new Binder();

    private ServiceManager() {}

    public static IBinder getService(String name) {
        return sBinder;
    }
}
