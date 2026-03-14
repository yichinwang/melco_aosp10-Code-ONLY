///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    DeviceModelImpl.java
/// @brief   The Implementation of IDeviceModel.
/// @details TThe Implementation of IDeviceModel.
/// @version 1.0
/// @author  bing-song
/// @date    2018-06-04
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                              DESCRIPTION
/// 2018-06-04                  bing-song                 Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.device;

import android.content.Context;
import android.hardware.usb.UsbDevice;
import android.text.TextUtils;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.DeviceMirrorDevice;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.common.DatabaseOpenHelper;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.database.DbDeviceInfo;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.database.DbDeviceManager;

import java.util.ArrayList;
import java.util.List;


/**
 * The Implementation of IDeviceModel.
 */
public class DeviceModelImpl implements IDeviceModel {

    private static final String TAG = "DeviceModelImpl";

    private DatabaseOpenHelper mDatabaseOpenHelper;
    private DbDeviceManager mDbDeviceManager;


    public DeviceModelImpl(Context context) {
        mDatabaseOpenHelper = DatabaseOpenHelper.getInstance(context);
        mDbDeviceManager = DbDeviceManager.getInstance();
    }

    @Override
    public boolean checkDeviceInDeviceList(DeviceMirrorDevice linkDevice) {
        boolean isInDeviceList = false;
        DbDeviceInfo dbDeviceInfo = getDbDeviceInfo(linkDevice);
        if (dbDeviceInfo != null) {
            isInDeviceList = true;
        }
        LogUtil.info(TAG, "checkDeviceInDeviceList isInDeviceList:" + isInDeviceList);
        return isInDeviceList;
    }

    @Override
    public boolean addDeviceList(List<DeviceMirrorDevice> deviceList) {
        boolean isAdd = false;
        LogUtil.info(TAG, "addDeviceList");
        List<DbDeviceInfo> dbDeviceInfoList = null;
        if (deviceList != null && !deviceList.isEmpty()) {
            dbDeviceInfoList = new ArrayList<DbDeviceInfo>();
            DbDeviceInfo dbDeviceInfo = null;
            int size = deviceList.size();
            for (int i = 0; i < size; i++) {
                DeviceMirrorDevice linkDevice = deviceList.get(i);
                if (linkDevice != null) {
                    dbDeviceInfo = toDbDeviceInfo(linkDevice);
                    dbDeviceInfoList.add(dbDeviceInfo);
                }
            }
        }
        if (mDbDeviceManager != null && mDatabaseOpenHelper != null
                && dbDeviceInfoList != null && !dbDeviceInfoList.isEmpty()) {
            isAdd = mDbDeviceManager.saveDeviceList(mDatabaseOpenHelper.getWritableDatabase(),
                    dbDeviceInfoList);
        }

        return isAdd;
    }

    @Override
    public boolean addDevice(DeviceMirrorDevice linkDevice) {
        boolean isAdd = false;
        LogUtil.info(TAG, "addDevice");
        if (mDbDeviceManager != null && mDatabaseOpenHelper != null && linkDevice != null) {
            DbDeviceInfo dbDeviceInfo = toDbDeviceInfo(linkDevice);
            LogUtil.info(TAG, "addDevice dbDeviceInfo:" + (dbDeviceInfo == null));
            isAdd = mDbDeviceManager.save(mDatabaseOpenHelper.getWritableDatabase(), dbDeviceInfo);
        }
        return isAdd;
    }

    @Override
    public boolean removeDevice(DeviceMirrorDevice linkDevice) {
        boolean isRemoved = false;
        String uuid = "";
        DbDeviceInfo dbDeviceInfo = getDbDeviceInfo(linkDevice);
        if (dbDeviceInfo != null) {
            uuid = dbDeviceInfo.getUuid();
        }
        if (mDbDeviceManager != null && mDatabaseOpenHelper != null
                && !TextUtils.isEmpty(uuid)) {
            isRemoved = mDbDeviceManager.delete(mDatabaseOpenHelper.getWritableDatabase(), uuid);
        }
        return isRemoved;
    }

    @Override
    public boolean updateDevice(DeviceMirrorDevice linkDevice) {
        DbDeviceInfo dbDeviceInfo = getDbDeviceInfo(linkDevice);
        if (dbDeviceInfo != null) {
            String uuid = dbDeviceInfo.getUuid();
            LogUtil.info(TAG, "updateDevice uuid:" + uuid);
            dbDeviceInfo = toDbDeviceInfo(linkDevice);
            if (dbDeviceInfo != null) {
                dbDeviceInfo.setUuid(uuid);
            }
            if (mDbDeviceManager != null && mDatabaseOpenHelper != null) {
                mDbDeviceManager.save(mDatabaseOpenHelper.getWritableDatabase(), dbDeviceInfo);
            }
        }
        return false;
    }

    @Override
    public List<DeviceMirrorDevice> getDeviceList() {
        List<DeviceMirrorDevice> deviceList = null;
        if (mDbDeviceManager != null && mDatabaseOpenHelper != null) {
            List<DbDeviceInfo> deviceInfoList = mDbDeviceManager
                    .getAllDbDeviceList(mDatabaseOpenHelper.getReadableDatabase());
            if (deviceInfoList != null && !deviceInfoList.isEmpty()) {
                int size = deviceInfoList.size();
                LogUtil.info(TAG, "getDeviceList size:" + size);
                deviceList = new ArrayList<DeviceMirrorDevice>();
                DeviceMirrorDevice linkDevice = null;
                for (int i = 0; i < size; i++) {
                    DbDeviceInfo dbDeviceInfo = deviceInfoList.get(i);
                    if (dbDeviceInfo != null) {
                        linkDevice = toLinkDevice(dbDeviceInfo);
                        deviceList.add(linkDevice);
                    }
                }
                LogUtil.info(TAG, "deviceList size:" + deviceList.size());
            }
        }
        return deviceList;
    }

    private DbDeviceInfo getDbDeviceInfo(DeviceMirrorDevice linkDevice) {
        DbDeviceInfo dbDeviceInfo = null;
        String serialNumber = "";
        if (linkDevice != null && linkDevice.getUsbDevice() != null) {
            serialNumber = linkDevice.getUsbDevice().getSerialNumber();
        }
        LogUtil.info(TAG, "getDbDeviceInfo serialNumber:" + serialNumber);
        if (mDbDeviceManager != null && mDatabaseOpenHelper != null
                && !TextUtils.isEmpty(serialNumber)) {
            dbDeviceInfo = mDbDeviceManager.getDbDeviceInfo(
                    mDatabaseOpenHelper.getReadableDatabase(), serialNumber);
        }
        return dbDeviceInfo;
    }


    private DbDeviceInfo toDbDeviceInfo(DeviceMirrorDevice linkDevice) {
        DbDeviceInfo dbDeviceInfo = null;
        if (linkDevice != null) {
            dbDeviceInfo = new DbDeviceInfo();
            dbDeviceInfo.setMode(linkDevice.getCurrentMode());
            dbDeviceInfo.setStatus(linkDevice.getStatus());
            dbDeviceInfo.setLinkType(linkDevice.getLinkType());
            UsbDevice usbDevice = linkDevice.getUsbDevice();
            if (usbDevice != null) {
                dbDeviceInfo.setDeviceName(usbDevice.getDeviceName());
                dbDeviceInfo.setManufacturerName(usbDevice.getManufacturerName());
                dbDeviceInfo.setProductName(usbDevice.getProductName());
                dbDeviceInfo.setVersion(usbDevice.getVersion());
                dbDeviceInfo.setSerialNumber(usbDevice.getSerialNumber());
                dbDeviceInfo.setVendorId(usbDevice.getVendorId());
            }
            dbDeviceInfo.setUsbDevice(usbDevice);
        }
        return dbDeviceInfo;
    }

    private DeviceMirrorDevice toLinkDevice(DbDeviceInfo dbDeviceInfo) {
        DeviceMirrorDevice linkDevice = null;
        if (dbDeviceInfo != null) {
            linkDevice = new DeviceMirrorDevice();
            linkDevice.setCurrentMode(dbDeviceInfo.getMode());
            linkDevice.setStatus(dbDeviceInfo.getStatus());
            UsbDevice usbDevice = (UsbDevice) dbDeviceInfo.getUsbDevice();
            linkDevice.setUsbDevice(usbDevice);
            linkDevice.setLinkType(dbDeviceInfo.getLinkType());
        }
        return linkDevice;
    }
}
