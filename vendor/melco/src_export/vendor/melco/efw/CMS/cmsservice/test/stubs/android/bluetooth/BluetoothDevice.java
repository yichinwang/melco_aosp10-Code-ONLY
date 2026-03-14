package android.bluetooth;

import android.os.Parcel;
import android.os.Parcelable;

public class BluetoothDevice implements Parcelable {

    public static final String EXTRA_DEVICE = "android.bluetooth.device.extra.DEVICE";
    public static final int BOND_BONDING = 11;
    public static final String EXTRA_BOND_STATE = "android.bluetooth.device.extra.BOND_STATE";
    public static final String ACTION_BOND_STATE_CHANGED =
            "android.bluetooth.device.action.BOND_STATE_CHANGED";
    public static final int ACCESS_UNKNOWN = 0;
    public static final int ACCESS_ALLOWED = 1;
    public static final int ACCESS_REJECTED = 2;
    public static final Creator<BluetoothDevice> CREATOR =
            new Creator<BluetoothDevice>() {

                @Override
                public BluetoothDevice createFromParcel(Parcel in) {
                    return new BluetoothDevice(in);
                }

                @Override
                public BluetoothDevice[] newArray(int size) {
                    return new BluetoothDevice[size];
                }
            };
    private final String mAddress;
    private final String mName;

    public BluetoothDevice(String mac) {
        this(mac, null);
    }

    public BluetoothDevice(String mac, String name) {
        mAddress = mac;
        mName = name;
    }

    public BluetoothDevice(Parcel in) {
        mName = in.readString();
        mAddress = in.readString();
    }

    public String getAddress() {
        return mAddress;
    }

    public boolean removeBond() {
        return false;
    }

    public boolean setPhonebookAccessPermission(int value) {
        return false;
    }

    public String getName() {
        return mName;
    }

    public boolean isConnected() {
        return true;
    }

    public void cancelBondProcess() {}

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel parcel, int var2) {
        parcel.writeString(mName);
        parcel.writeString(mAddress);
    }

    @Override
    public boolean equals(Object that) {
        if (false == that instanceof BluetoothDevice) {
            return false;
        }
        String thisMac = this.getAddress();
        return thisMac != null && thisMac.equals(((BluetoothDevice) that).getAddress());
    }
}
