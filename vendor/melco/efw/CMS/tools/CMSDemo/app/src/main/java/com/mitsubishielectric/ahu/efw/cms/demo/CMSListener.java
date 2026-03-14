package com.mitsubishielectric.ahu.efw.cms.demo;

import android.hardware.usb.UsbDevice;

import com.mitsubishielectric.ahu.efw.lib.cms.CmsListenerAdapter;
import com.mitsubishielectric.ahu.efw.lib.cms.ConnectionManagementServiceManager;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceEvent;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceListener;
import com.mitsubishielectric.ahu.efw.lib.cms.LogCMS;

import java.util.List;

public class CMSListener {
    private static LogCMS mLog = new LogCMS("CMSListener");

    private final MainActivity mMainActivity;


    private final ConnectionManagementServiceManager cmsManager =
            ConnectionManagementServiceManager.getInstance();

    private IConnectionManagementServiceListener.Stub mCmsListener = new CmsListenerAdapter() {

                @Override
                public void onUsbDeviceAttach(int devId, UsbDevice device,
                        boolean isRoleSwitchOrReset, int portNum) {
                    mLog.d("USB device attach:\n"
                            + "id: " + device + "\n"
                            + "roleSwitch: " + isRoleSwitchOrReset + "\n"
                            + "port: " + portNum + "\n"
                            + "name: " + device.getDeviceName() + "\n"
                            + "serial: " + device.getSerialNumber() + "\n");
                }

                @Override
                public void onUsbDeviceDetach(int devId,
                        UsbDevice device,
                        boolean isRoleSwitchOrReset,
                        int portNum) {
                    mLog.d("USB device detach:\n"
                            + "id: " + device + "\n"
                            + "roleSwitch: " + isRoleSwitchOrReset + "\n"
                            + "port: " + portNum + "\n"
                            + "name: " + device.getDeviceName() + "\n"
                            + "serial: " + device.getSerialNumber() + "\n");
                }

                @Override
                public void changedDeviceList(DeviceEvent deviceEvent) {
                    List<DeviceInformation> devices = cmsManager.getDevices();
                    mMainActivity.updateDevicesList(devices);
                }

                @Override
                public void changedDeviceStatus(int deviceId, int reason, DeviceInformation di) {
                    List<DeviceInformation> devices = cmsManager.getDevices();
                    mMainActivity.updateDevicesList(devices);
                }
            };

    IConnectionManagementServiceListener.Stub getCmsListener() {
        return mCmsListener;
    }

    CMSListener(MainActivity mainActivity) {
        mMainActivity = mainActivity;
    }

}
