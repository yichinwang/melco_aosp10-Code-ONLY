/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.cms.usbmanager;

import static com.mitsubishielectric.ahu.efw.cms.CmsUtils.readfile;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.InternalUsbDeviceEnum.FIND_USB_NET_IFNAME1;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.INTERNAL_USB_DEVICE;
import static com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubDescriptor.GroupMode;
import static com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubDescriptor.Location;
import static com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubDescriptor.Usb;

import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.text.TextUtils;
import com.mitsubishielectric.ahu.efw.cms.CmsUtils;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import com.mitsubishielectric.ahu.efw.lib.cms.CmsUsbDevice;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubDescriptor;
import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Used to retrieve and manager data about device from sysfs */
public class InternalUsbDevice extends CmsUsbDevice {

    private static final LogdogCMS mLog = new LogdogCMSImpl(INTERNAL_USB_DEVICE);
    private static final Pattern PORT_PATTERN =
            Pattern.compile("^.*\\/[0-9]+-([0-9]+)\\.?([0-9]+)?$");
    private final int mDevnum;
    private final int mBusnum;
    private final String mSerial;
    private final int mIdProduct;
    private final int mIdVendor;
    private final String mModalias;
    private final String mProductName;
    private final int mPortnum;
    private final int mDevClass;
    private final String mPathEntry;
    private final String mNcmIface;
    private final int mHwPortNum;
    private final SysfsAdapter.MHDescriptorProvider mDescriptorProvider;

    public InternalUsbDevice(
            @NonNull String path, @NonNull List<InternalMHDescriptor> descriptors) {
        this(path, () -> descriptors);
    }

    public InternalUsbDevice(
            @NonNull String path, @NonNull SysfsAdapter.MHDescriptorProvider descriptorProvider) {
        int pathEntryIndex = path.lastIndexOf("/");
        mPathEntry = pathEntryIndex > 0 ? path.substring(pathEntryIndex + 1) : null;
        mNcmIface = findUsbNetIfname(path, mPathEntry);
        mBusnum = readIntFromFile(path + "/busnum", 10);
        mSerial = UsbUtils.adjustSerialNumber(readfile(path + "/serial"));
        mProductName = readfile(path + "/product");
        mIdProduct = readIntFromFile(path + "/idProduct", 16);
        mIdVendor = readIntFromFile(path + "/idVendor", 16);
        mDevClass = readIntFromFile(path + "/bDeviceClass", 16);
        mDevnum = readIntFromFile(path + "/devnum", 10);
        mModalias = readfile(path + "/modalias");
        mPortnum = getPort(path, 1);
        mHwPortNum = getPort(path, 2);
        mDescriptorProvider = descriptorProvider;
    }

    /**
     * Finds and transform USB path entry to NCM interfaces split with coma:<br>
     * "<driver folder 1>:<net iface 1>,<driver folder 2>:<net iface 2>, ..."
     *
     * <p>e.g.<br>
     * pathEntry = "3-1.5"; <br>
     * usbNetIfaces = { <br>
     * "<some path>/usb3/3-1/3-1.5:1.5/net/usb1", <br>
     * "<some path>/usb3/3-1/3-1.5:1.20/net/usb2" <br>
     * "<some path>/usb1/1-1/1-1:1.200/net/usb5" }; <br>
     * String ncm = findNcmIface(pathEntry, usbNetIfaces); <br>
     * assertEquals("5:usb1,20:usb2", ncm); <br>
     *
     * <p>for more details please see CACDF-44021
     */
    @Nullable
    private static String findUsbNetIfname(@NonNull String path, @Nullable String pathEntry) {
        mLog.i(FIND_USB_NET_IFNAME1, "findUsbNetIfname: " + path + ", " + pathEntry);
        StringBuilder result = new StringBuilder();
        for (String usbNetIface : findUsbNetIfname(new File(path), false)) {
            String driverNum = getDriverFolderNum(usbNetIface, pathEntry);
            if (!TextUtils.isEmpty(driverNum)) {
                int netIfaceNameIndex = usbNetIface.lastIndexOf("/");
                if (result.length() > 0) {
                    result.append(",");
                }
                result.append(driverNum)
                        .append(":")
                        .append(usbNetIface.substring(netIfaceNameIndex + 1));
            }
        }
        return result.length() > 0 ? result.toString() : null;
    }

    @NonNull
    private static List<String> findUsbNetIfname(@NonNull File entry, boolean netFolder) {
        List<String> result = new ArrayList<>();
        List<File> files = CmsUtils.getFiles(entry);
        for (File file : files) {
            String name = file.getName();
            if (file.isDirectory()) {
                if (!name.contains(":")) {
                    if (name.equals("net")) {
                        result.addAll(findUsbNetIfname(file, true));
                    }
                } else {
                    result.addAll(findUsbNetIfname(file, false));
                }
            }
            if (netFolder && name.startsWith("usb")) {
                result.add(file.getAbsolutePath());
            }
        }
        return result;
    }

    @Nullable
    private static String getDriverFolderNum(
            @NonNull String usbNetIface, @Nullable String pathEntry) {
        // usbNetIface = xxx/3-1/3-1.5/3-1.5:1.42/net/usb3
        // pathEntry = 3-1.5
        pathEntry = "/" + pathEntry + ":";
        String result = null;
        int pathEntryStart = usbNetIface.lastIndexOf(pathEntry);
        if (pathEntryStart > 0) {
            // usbNetIface = 1.42/net/usb3
            usbNetIface = usbNetIface.substring(pathEntryStart + pathEntry.length());

            int pathEntryEnd = usbNetIface.indexOf("/");
            if (pathEntryEnd > 0) {
                // usbNetIface = 1.42
                usbNetIface = usbNetIface.substring(0, pathEntryEnd);

                int driverNumStart = usbNetIface.indexOf(".");
                if (driverNumStart > 0) {
                    result = usbNetIface.substring(driverNumStart + 1);
                }
            }
        }
        return result;
    }

    @NonNull
    public static MediaHubDescriptor findMediaHub(
            @NonNull String path, @NonNull List<InternalMHDescriptor> descriptors, int port) {

        return descriptors.stream()
                .filter(d -> d.checkPath(path))
                .findAny()
                .map(InternalMHDescriptor::getDescriptor)
                .orElseGet(
                        () ->
                                new MediaHubDescriptor(
                                        null,
                                        Usb.UNKNOWN,
                                        Location.UNKNOWN,
                                        GroupMode.UNKNOWN,
                                        -1,
                                        -1,
                                        port));
    }

    private static int getPort(@NonNull String path, int group) {
        int result = -1;
        Matcher matcher = PORT_PATTERN.matcher(path);
        if (matcher.find()) {
            String part = matcher.group(group);
            if (part != null) {
                result = Integer.parseInt(part);
            }
        }
        return result;
    }

    private static int readIntFromFile(@NonNull String path, int system) {
        String tmp = readfile(path);
        return tmp == null ? -1 : Integer.parseInt(tmp, system);
    }

    @NonNull
    public MediaHubDescriptor getMediaHubDescriptor() {
        return findMediaHub(mPathEntry, mDescriptorProvider.getDescriptors(), getHwPortNum());
    }

    @Nullable
    public String getSerialNumber() {
        return mSerial == null && mPathEntry != null && mPathEntry.endsWith("-1") ? "" : mSerial;
    }

    public int getProductId() {
        return mIdProduct;
    }

    public int getVendorId() {
        return mIdVendor;
    }

    @Nullable
    public String getProductName() {
        return mProductName;
    }

    public int getDevClass() {
        return mDevClass;
    }

    public int getBusnum() {
        return mBusnum;
    }

    public int getDevnum() {
        return mDevnum;
    }

    public int getPortnum() {
        return mPortnum;
    }

    @Nullable
    public String getModalias() {
        return mModalias;
    }

    public int getHwPortNum() {
        return mHwPortNum;
    }

    @NonNull
    public HashMap<String, String> toMap() {
        HashMap<String, String> result = new HashMap<>();
        result.put(Constants.DeviceInfoKey.USB_ID, mSerial);
        result.put(Constants.DeviceInfoKey.USB_PRODUCTNAME, mProductName);
        result.put(Constants.DeviceInfoKey.USB_MODALIAS, mModalias);
        result.put(Constants.DeviceInfoKey.USB_DEVNUM, "" + mDevnum);
        result.put(Constants.DeviceInfoKey.USB_BUSNUM, "" + mBusnum);
        result.put(Constants.DeviceInfoKey.USB_PORTNUM, "" + mPortnum);
        result.put(Constants.DeviceInfoKey.USB_IDPRODUCT, "" + mIdProduct);
        result.put(Constants.DeviceInfoKey.USB_IDVENDOR, "" + mIdVendor);
        result.put(Constants.DeviceInfoKey.USB_CLASS, "" + mDevClass);
        result.put(Constants.DeviceInfoKey.USB_SYSFS_ENT, mPathEntry);
        result.put(Constants.DeviceInfoKey.USB_NCM_IFNAME, mNcmIface);
        result.put(Constants.DeviceInfoKey.HW_USB_PORT_NUM, "" + mHwPortNum);

        MediaHubDescriptor d = getMediaHubDescriptor();

        result.put(Constants.DeviceInfoKey.USB_LOC, d.getLocation().toString());
        result.put(Constants.DeviceInfoKey.USB_GROUP, d.getUsb().getGroup());
        result.put(Constants.DeviceInfoKey.USB_GROUP_MODE, d.getStringGroupMode());
        result.put(Constants.DeviceInfoKey.USB_HUBPORTNUM, "" + d.getPort());

        return result;
    }

    @Override
    @NonNull
    public String toString() {
        return "UsbDev["
                + "sn: "
                + mSerial
                + ", pid: "
                + mProductName
                + ", bus: "
                + mBusnum
                + ", dev: "
                + mDevnum
                + ", prt: "
                + mPortnum
                + "]";
    }

    @Nullable
    public String getPathEntry() {
        return mPathEntry;
    }

    @Nullable
    public String getNcmIface() {
        return mNcmIface;
    }
}
