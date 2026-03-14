/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.representation.hardware;

import static org.junit.Assert.assertTrue;

import static java.util.Collections.singleton;

import com.mitsubishielectric.ahu.efw.cms.CmsUtils;
import com.mitsubishielectric.ahu.efw.cms.representation.models.UsbDeviceProto;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

public class HardwareRepr {

    private final AtomicInteger mUsbDeviceIncrement = new AtomicInteger(1);

    private final List<HardwareReprListener> mListeners = new ArrayList<>();
    private final Map<UsbDeviceProto, File> mProtoToSysfs = new HashMap<>();
    private final File mSysfsUsbDevices;

    public HardwareRepr() {
        try {
            mSysfsUsbDevices = Files.createTempDirectory("sys_bus_usb_devices").toFile();
        } catch (IOException e) {
            throw new RuntimeException("Cannot create sysfs temp directory", e);
        }
    }

    public void destroy() {
        if (mSysfsUsbDevices != null) {
            mSysfsUsbDevices.delete();
        }
    }

    public File getSysfsUsbDevices() {
        return mSysfsUsbDevices;
    }

    public Map<UsbDeviceProto, File> getUsbDevices() {
        return mProtoToSysfs;
    }

    public void detachUsbDevice(UsbDeviceProto proto) {
        File path = mProtoToSysfs.remove(proto);
        removeRecursively(path);

        mListeners.forEach(l -> l.onUsbDeviceDetach(proto));
    }

    public boolean removeRecursively(File f) {
        boolean result = true;
        if (f != null) {
            if (f.isDirectory()) {
                for (File inner : CmsUtils.getFiles(f)) {
                    if (!removeRecursively(inner)) {
                        result = false;
                        break;
                    }
                }
            }
            if (result) {
                result = f.delete();
            }
        }
        return result;
    }

    public int attachUsbDevice(UsbDeviceProto proto) throws IOException {
        int devNum = mUsbDeviceIncrement.getAndIncrement();
        File path = new File(
                mSysfsUsbDevices.getCanonicalPath() + "/" + proto.getConnection().getBusPortPath());
        assertTrue(path.mkdir());

        File serial = new File(path.getCanonicalPath() + "/" + "serial");
        Files.write(serial.toPath(), singleton(proto.getSerial()));

        File idProduct = new File(path.getCanonicalPath() + "/" + "idProduct");
        Files.write(idProduct.toPath(), singleton(Integer.toHexString(proto.getIdProduct())));

        File idVendor = new File(path.getCanonicalPath() + "/" + "idVendor");
        Files.write(idVendor.toPath(), singleton(Integer.toHexString(proto.getIdVendor())));

        File devnum = new File(path.getCanonicalPath() + "/" + "devnum");
        Files.write(devnum.toPath(), singleton("" + devNum));

        File devClass = new File(path.getCanonicalPath() + "/" + "bDeviceClass");
        Files.write(devClass.toPath(), singleton(Integer.toHexString(proto.getDevClass())));

        File maxPower = new File(path.getCanonicalPath() + "/" + "bMaxPower");
        Files.write(maxPower.toPath(), singleton(proto.getMaxPower()));

        String name = "/00" + proto.getConnection().getBus() + "/" + devNum;

        mProtoToSysfs.put(proto, path);

        mListeners.forEach(l -> l.onUsbDeviceAttached(name, proto));

        return devNum;
    }

    public void subscribe(HardwareReprListener l) {
        mListeners.add(l);
    }

    public interface HardwareReprListener {
        default void onUsbDeviceAttached(String deviceName, UsbDeviceProto proto) {
        }

        default void onUsbDeviceDetach(UsbDeviceProto proto) {

        }
    }

    public enum Type {
        CARLIFE, CARPLY, AOAP, UNDEFINED
    }
}
