package android.bluetooth;

public class BluetoothClass {
    private int mClassOfDevice;

    public BluetoothClass(int classOfDevice) {
        mClassOfDevice = classOfDevice;
    }

    public int getClassOfDevice() {
        return mClassOfDevice;
    }

    public static class Device {
        public static final int PHONE_SMART = 524;
    }
}
