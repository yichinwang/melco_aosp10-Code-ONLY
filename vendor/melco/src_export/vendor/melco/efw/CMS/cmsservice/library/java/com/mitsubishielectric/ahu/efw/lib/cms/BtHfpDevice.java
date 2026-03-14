/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.cms;

import android.bluetooth.BluetoothDevice;
import android.os.Parcel;
import android.os.Parcelable;
import android.support.annotation.NonNull;
import java.util.Objects;

/** Implementation of BtHfpDevice.aidl */
public class BtHfpDevice implements Parcelable {

    private static final LogCMS mLog = new LogCMS(BtHfpDevice.class.getSimpleName());

    /** Device which is described */
    private BluetoothDevice mDevice;

    /** Profile connection status storage */
    private int mStatus;

    /** HFP profile connected mask */
    private static final int HFP_CONNECTED_MASK = 0x01;

    /** A2DP profile connected mask */
    private static final int A2DP_CONNECTED_MASK = 0x02;

    /** RFCOMM profile connected mask */
    private static final int RFCOMM_CONNECTED_MASK = 0x04;

    private BtHfpDevice(@NonNull BluetoothDevice device, int status) {
        mLog.d("create BtHfpDevice(device=" + device + ",status=" + status + ")");
        mDevice = device;
        mStatus = status;
    }

    public BtHfpDevice(
            @NonNull BluetoothDevice device,
            boolean hfpConnected,
            boolean a2dpConnected,
            boolean rfcommConnected) {
        this(device, getConnection(hfpConnected, a2dpConnected, rfcommConnected));
    }

    public BtHfpDevice(@NonNull Parcel in) {
        this(
                Objects.requireNonNull(
                        in.readParcelable(Thread.currentThread().getContextClassLoader())),
                in.readInt());
    }

    /**
     * Get described BluetoothDevice.
     *
     * @return non <code>null</code> value of {@link BluetoothDevice}
     */
    @NonNull
    public BluetoothDevice getBluetoothDevice() {
        return mDevice;
    }

    /**
     * Get HFP profile connection status
     *
     * @return <code>true</code> if connected
     */
    public boolean isHfpConnected() {
        return (mStatus & HFP_CONNECTED_MASK) > 0;
    }

    /**
     * Get A2DP profile connection status
     *
     * @return <code>true</code> if connected
     */
    public boolean isA2dpConnected() {
        return (mStatus & A2DP_CONNECTED_MASK) > 0;
    }

    /**
     * Get RFCOMM connection status
     *
     * @return <code>true</code> if connected
     */
    public boolean isRfcommConnected() {
        return (mStatus & RFCOMM_CONNECTED_MASK) > 0;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeParcelable(mDevice, flags);
        dest.writeInt(mStatus);
    }

    public static final Parcelable.Creator<BtHfpDevice> CREATOR =
            new Parcelable.Creator<BtHfpDevice>() {
                @NonNull
                public BtHfpDevice createFromParcel(@NonNull Parcel in) {
                    BtHfpDevice btHfpDevice = new BtHfpDevice(in);
                    return btHfpDevice;
                }

                @NonNull
                public BtHfpDevice[] newArray(int size) {
                    BtHfpDevice[] btHfpDevicesArr = new BtHfpDevice[size];
                    return btHfpDevicesArr;
                }
            };

    private static int getConnection(
            boolean hfpConnected, boolean a2dpConnected, boolean rfcommConnected) {
        return (hfpConnected ? HFP_CONNECTED_MASK : 0)
                | (a2dpConnected ? A2DP_CONNECTED_MASK : 0)
                | (rfcommConnected ? RFCOMM_CONNECTED_MASK : 0);
    }
}
