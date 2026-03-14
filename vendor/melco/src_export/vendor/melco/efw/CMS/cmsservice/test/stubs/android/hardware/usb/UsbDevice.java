package android.hardware.usb;

import android.os.Parcel;
import android.os.Parcelable;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;

public class UsbDevice implements Parcelable {
    private final String mName;
    private final String mProductName;
    private final String mSerialNumber;
    private final int mVendorId;
    private final int mProductId;
    private final int mClass;

    public UsbDevice(
            String name,
            int vendorId,
            int productId,
            int Class,
            int subClass,
            int protocol,
            String manufacturerName,
            String productName,
            String version,
            String serialNumber) {
        this.mName = name;
        this.mVendorId = vendorId;
        this.mProductId = productId;
        this.mClass = Class;
        this.mProductName = productName;
        this.mSerialNumber = serialNumber;
    }

    @Nullable
    public String getSerialNumber() {
        return this.mSerialNumber;
    }

    @NonNull
    public String getDeviceName() {
        return this.mName;
    }

    public int getVendorId() {
        return this.mVendorId;
    }

    public int getProductId() {
        return this.mProductId;
    }

    @Nullable
    public String getProductName() {
        return this.mProductName;
    }

    public int getDeviceClass() {
        return this.mClass;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel var1, int var2) {}

    public void setConfigurations(UsbConfiguration[] configuration) {}

    public int getDeviceId() {
        return 0;
    }

    public int getInterfaceCount() {
        return 0;
    }

    public UsbInterface getInterface(int index) {
        return null;
    }
}
