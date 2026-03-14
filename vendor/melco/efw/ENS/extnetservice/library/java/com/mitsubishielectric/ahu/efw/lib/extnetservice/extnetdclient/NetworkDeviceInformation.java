/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient;

import static com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.FileUtils.exists;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.FileUtils.getCanonicalPath;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.FileUtils.readIntFromFile;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.FileUtils.readStringValue;

import android.annotation.NonNull;
import android.os.Parcel;
import android.os.Parcelable;
import android.text.TextUtils;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Logger;
import java.io.IOException;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Class that represents information about network devices, which stores in appropriate sysfs
 * entries.
 */
public final class NetworkDeviceInformation implements Parcelable {

    private static final Logger mLog =
            new Logger(
                    NetworkDeviceInformation.class.getSimpleName(), Constants.PumlTags.TAG_CLIENT);

    static final int INVALID_DEV_PROPERTY = -1;
    private static final String EMPTY_STRING = "";
    private static final String SYS_CLASS_NET = "/sys/class/net/";
    private static final String SYS_DEVICES = "/sys/devices/";
    private static final String NET_DEVICE = "/net/device/";

    private static final String DEV_TYPE_USB = "usb";
    private static final String USB_DEV_SUBTYPE_ECM = "06";
    private static final String USB_DEV_SUBTYPE_NCM = "0d";

    private String mIfname = EMPTY_STRING;
    private int mVlanId = INVALID_DEV_PROPERTY;
    private int mBus = INVALID_DEV_PROPERTY;
    private int mDeviceNum = INVALID_DEV_PROPERTY;
    private String mInterfaceType = EMPTY_STRING;
    private String mInterfaceSubType = EMPTY_STRING;
    private String mModAlias = EMPTY_STRING;
    private int mPortNumber = INVALID_DEV_PROPERTY;
    private int mDeviceId = INVALID_DEV_PROPERTY;
    private int mVendorId = INVALID_DEV_PROPERTY;
    private String mSerialNumber = EMPTY_STRING;
    private String mIfacePath = EMPTY_STRING;

    /**
     * Class constructor.
     *
     * @param iface network interface name
     * @throws IllegalArgumentException if interface name is null or empty
     */
    public NetworkDeviceInformation(@NonNull String iface) {
        if (TextUtils.isEmpty(iface)) {
            String errMessage = "Iface can not be null";
            mLog.e(errMessage);
            throw new IllegalArgumentException(errMessage);
        }
        initDeviceInfo(iface);
    }

    public String getIfname() {
        return mIfname;
    }

    public int getDeviceId() {
        return mDeviceId;
    }

    public int getVendorId() {
        return mVendorId;
    }

    public int getVlanId() {
        return mVlanId;
    }

    public String getBusType() {
        String[] splitModAlias = mModAlias.split(":");
        return splitModAlias.length == 2 ? splitModAlias[0] : EMPTY_STRING;
    }

    public String getSerialNumber() {
        return mSerialNumber;
    }

    public String getModAlias() {
        return mModAlias;
    }

    public int getBus() {
        return mBus;
    }

    public int getPortNumber() {
        return mPortNumber;
    }

    public String getInterfaceSubType() {
        String result = mInterfaceSubType;
        if (DEV_TYPE_USB.equals(getBusType())) {
            switch (mInterfaceSubType.toLowerCase()) {
                case USB_DEV_SUBTYPE_ECM:
                    result = "ecm";
                    break;
                case USB_DEV_SUBTYPE_NCM:
                    result = "ncm";
                    break;
                default:
                    break;
            }
        }
        return result;
    }

    public String getIfacePath() {
        return mIfacePath;
    }

    /**
     * Checks if instance properties was successfully initialized or it is currently empty. If
     * interface entries do not exist in sysfs and were not successfully read, it returns true,
     * otherwise returns false.
     *
     * @return appropriate device information status
     */
    public boolean isEmpty() {
        return mDeviceId == INVALID_DEV_PROPERTY && mVendorId == INVALID_DEV_PROPERTY;
    }

    /**
     * Initializes device information if passed interface exists in system.
     *
     * @param iface interface name
     */
    private void initDeviceInfo(String iface) {
        if (!exists(SYS_CLASS_NET + iface)) {
            String err = "error, iface " + iface + " does not exist";
            mLog.e(err);
        } else {
            setDeviceIfnameAndVlanId(iface);
            setDetailedDeviceInfo(iface);
        }
    }

    /**
     * Checks passed interface name with regex and sets mVlanId and mIfname fields for current
     * instance.
     *
     * @param iface network interface name
     */
    private void setDeviceIfnameAndVlanId(String iface) {
        final String ifaceMatcher = "^(.*)\\.([0-9]+)$";
        Pattern pattern = Pattern.compile(ifaceMatcher);
        Matcher matcher = pattern.matcher(iface);
        if (matcher.find()) {
            String vlanId = matcher.group(2);
            mVlanId = Integer.parseInt(vlanId);
        }
        mIfname = iface;
    }

    /**
     * Reads sysfs entries for passed interface if they exist and sets returned values to
     * appropriate fields.
     *
     * @param iface network interface name
     */
    private void setDetailedDeviceInfo(String iface) {
        try {
            mIfacePath = getCanonicalPath(SYS_CLASS_NET + iface);
        } catch (IOException e) {
            mLog.e("kernel does not supply path for iface=" + iface);
        }
        final String usbMatcher = "^(.*/)\\d+-(\\d+[.])?(\\d+):\\d+[.]\\d+/net/" + iface + "$";
        Pattern pattern = Pattern.compile(usbMatcher);
        Matcher matcher = pattern.matcher(mIfacePath);

        final String devPath = mIfacePath + "/device/";
        if (matcher.find()) {
            String path = matcher.group(1);
            mPortNumber = Integer.parseInt(matcher.group(3));
            mDeviceId = readIntFromFile(path + "idProduct", 16);
            mVendorId = readIntFromFile(path + "idVendor", 16);
            mSerialNumber = readStringValue(path + "serial");
            mBus = readIntFromFile(path + "busnum", 10);
            mDeviceNum = readIntFromFile(path + "devnum", 10);

            mInterfaceType = readStringValue(devPath + "bInterfaceClass");
            mInterfaceSubType = readStringValue(devPath + "bInterfaceSubClass");
        } else {
            final String path = SYS_DEVICES + iface + NET_DEVICE;

            mDeviceId = readIntFromFile(path + "device", 16);
            mVendorId = readIntFromFile(path + "subsystem_vendor", 16);
        }
        mModAlias = readStringValue(devPath + "modalias");
    }

    private NetworkDeviceInformation(Parcel in) {
        mIfname = in.readString();
        mVlanId = in.readInt();
        mBus = in.readInt();
        mDeviceNum = in.readInt();
        mInterfaceSubType = in.readString();
        mInterfaceType = in.readString();
        mModAlias = in.readString();
        mPortNumber = in.readInt();
        mDeviceId = in.readInt();
        mVendorId = in.readInt();
        mSerialNumber = in.readString();
        mIfacePath = in.readString();
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        mLog.d("writeToParcel " + this.toString());
        dest.writeString(mIfname);
        dest.writeInt(mVlanId);
        dest.writeInt(mBus);
        dest.writeInt(mDeviceNum);
        dest.writeString(mInterfaceSubType);
        dest.writeString(mInterfaceType);
        dest.writeString(mModAlias);
        dest.writeInt(mPortNumber);
        dest.writeInt(mDeviceId);
        dest.writeInt(mVendorId);
        dest.writeString(mSerialNumber);
        dest.writeString(mIfacePath);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Creator<NetworkDeviceInformation> CREATOR =
            new Creator<NetworkDeviceInformation>() {
                @Override
                public NetworkDeviceInformation createFromParcel(Parcel in) {
                    return new NetworkDeviceInformation(in);
                }

                @Override
                public NetworkDeviceInformation[] newArray(int size) {
                    return new NetworkDeviceInformation[size];
                }
            };

    @Override
    public boolean equals(Object obj) {
        boolean result = false;
        if (obj instanceof NetworkDeviceInformation) {
            NetworkDeviceInformation other = (NetworkDeviceInformation) obj;
            if (obj == this) {
                result = true;
            } else {
                String thisString = this.toDetailedString();
                String otherString = other.toDetailedString();
                result = thisString.equals(otherString);
            }
        }
        return result;
    }

    @Override
    public int hashCode() {
        return Objects.hash(
                mIfname,
                mVlanId,
                mBus,
                mDeviceNum,
                mInterfaceType,
                mInterfaceSubType,
                mModAlias,
                mPortNumber,
                mDeviceId,
                mVendorId,
                mSerialNumber,
                mIfacePath);
    }

    @Override
    public String toString() {
        return "[" + mIfname + "]";
    }

    public String toDetailedString() {
        String deviceInfo;
        if (isEmpty()) {
            deviceInfo = "[" + mIfname + "]";
        } else {
            StringBuilder sb = new StringBuilder();
            sb.append("[")
                    .append(mIfname)
                    .append(",")
                    .append(mVlanId)
                    .append(",")
                    .append("0x")
                    .append(Integer.toHexString(mVendorId))
                    .append(",")
                    .append("0x")
                    .append(Integer.toHexString(mDeviceId))
                    .append(",")
                    .append(getBusType())
                    .append(",")
                    .append(mBus)
                    .append(",")
                    .append(mDeviceNum)
                    .append(",")
                    .append(mInterfaceSubType)
                    .append(",")
                    .append(mInterfaceType)
                    .append(",")
                    .append(mModAlias)
                    .append(",")
                    .append(mPortNumber)
                    .append(",")
                    .append(mSerialNumber)
                    .append(",")
                    .append(mIfacePath)
                    .append("]");
            deviceInfo = sb.toString();
        }
        return deviceInfo;
    }
}
