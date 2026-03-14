package android.net.wifi;

public class WifiDevice {
    public static final int DISCONNECTED = 0;
    public static final int CONNECTED = 1;
    public String deviceAddress = "";

    public WifiDevice(String deviceAddress, boolean isConnected) {}
}
