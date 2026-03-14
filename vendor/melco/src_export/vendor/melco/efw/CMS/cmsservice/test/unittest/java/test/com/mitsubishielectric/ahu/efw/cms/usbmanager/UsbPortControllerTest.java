/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.usbmanager;

import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_HUBPORTNUM;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_ID;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_SYSFS_ENT;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.USBPortUsageEnum.CHARGE_ONLY;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.USBPortUsageEnum.DATA_TRANSFER;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.USBPortUsageEnum.UNUSED;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_CARPLAY;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.anyFloat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbInterface;
import android.hardware.usb.UsbManager;
import android.os.Handler;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.cms.BaseLogCompareTest;
import com.mitsubishielectric.ahu.efw.cms.CallbackManager;
import com.mitsubishielectric.ahu.efw.cms.ICmsContext;
import com.mitsubishielectric.ahu.efw.cms.IRemoteCallbackList;
import com.mitsubishielectric.ahu.efw.cms.IUsbPortChangeCallbackList;
import com.mitsubishielectric.ahu.efw.cms.android.CmsRemoteCallbackList;
import com.mitsubishielectric.ahu.efw.cms.android.CmsUsbPortChangeCallbackList;
import com.mitsubishielectric.ahu.efw.cms.callbackmanager.ICallbackManager;
import com.mitsubishielectric.ahu.efw.cms.deviceinfomanager.DeviceInformationManager;
import com.mitsubishielectric.ahu.efw.cms.deviceinfomanager.IDeviceInfoManager;
import com.mitsubishielectric.ahu.efw.cms.mocks.CmsContext;
import com.mitsubishielectric.ahu.efw.cms.mocks.MockDeviceStorage;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.IUsbPortChangeCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubDescriptor;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubInfoResult;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubPortGroupInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubPortInformation;

import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class UsbPortControllerTest {

    private UsbPortController mPortController;
    private IDeviceInfoManager mDeviceInfoManager;
    private ICmsContext mContext;

    @Before
    public void setUp() throws Exception {
        mContext = Mockito.spy(CmsContext.class);
        Handler handler = new Handler();
        ICallbackManager callbackManager = new CallbackManager(mContext,
                new CmsRemoteCallbackList(handler),
                new CmsUsbPortChangeCallbackList(handler),
                handler);
        doReturn(callbackManager).when(mContext).getLocalService(ICallbackManager.class);
        mPortController = new UsbPortController(mContext);
        mDeviceInfoManager = new DeviceInformationManager(new MockDeviceStorage(), mContext);
        doReturn(mDeviceInfoManager).when(mContext).getLocalService(IDeviceInfoManager.class);
    }

    @Test
    public void updateUsbPortUsageStatusTest() {
        assertEquals(0, mPortController.getUsbPortUsages().size());

        DeviceInformation info1 = mDeviceInfoManager.createDevice();
        info1.setExtraData(USB_HUBPORTNUM, "1");

        UsbManager manager = mock(UsbManager.class);
        UsbDevice device = mock(UsbDevice.class);
        UsbInterface tempIf = mock(UsbInterface.class);
        doReturn(8).when(tempIf).getInterfaceClass();
        doReturn("11111111").when(device).getSerialNumber();
        doReturn(1).when(device).getInterfaceCount();
        doReturn(tempIf).when(device).getInterface(0);
        doReturn("11111111").when(device).getSerialNumber();
        HashMap<String, UsbDevice> map = new HashMap<>();
        map.put("11111111", device);
        doReturn(map).when(manager).getDeviceList();
        doReturn(manager).when(mContext).getAndroidService(UsbManager.class);
        IUsbManager usbManager = mock(IUsbManager.class);
        doReturn(usbManager).when(mContext).getLocalService(IUsbManager.class);
        mockGetDeviceInformation(usbManager);
        int result = mPortController.updateUsbPortUsageStatus(1);
        assertEquals(CHARGE_ONLY, result);

        info1.setExtraData(USB_ID, "11111111");
        result = mPortController.updateUsbPortUsageStatus(1);
        assertEquals(DATA_TRANSFER, result);

        info1.setExtraData(USB_ID, "");
        info1.setCapability(CAP_CARPLAY);
        result = mPortController.updateUsbPortUsageStatus(1);
        assertEquals(DATA_TRANSFER, result);

        result = mPortController.updateUsbPortUsageStatus(3);
        assertEquals(UNUSED, result);

        DeviceInformation info2 = mDeviceInfoManager.createDevice();
        info2.setExtraData(USB_HUBPORTNUM, "2");

        mPortController.updateUsbPortUsageStatus(1);
        mPortController.updateUsbPortUsageStatus(2);
        mPortController.updateUsbPortUsageStatus(3);

        assertEquals(3, mPortController.getUsbPortUsages().size());
    }

    @Test
    public void updateUsbPortPowerLoadStatusTest() throws RemoteException {

        Handler handler = new Handler();
        IUsbPortChangeCallbackList changeCallbackList = new CmsUsbPortChangeCallbackList(handler);
        IRemoteCallbackList remoteCallbackList = new CmsRemoteCallbackList(handler);
        IUsbPortChangeCallback callback = mock(IUsbPortChangeCallback.class);
        changeCallbackList.registerUsbPortChangeCallback(callback);
        ICallbackManager callbackManager = new CallbackManager(mContext, remoteCallbackList,
                changeCallbackList,
                handler);
        IUsbManager usbManager = mock(IUsbManager.class);
        IDeviceInfoManager deviceInfoManager = mock(IDeviceInfoManager.class);

        doReturn(callbackManager).when(mContext).getLocalService(ICallbackManager.class);
        doReturn(usbManager).when(mContext).getLocalService(IUsbManager.class);
        doReturn(deviceInfoManager).when(mContext).getLocalService(IDeviceInfoManager.class);
        String sysFs = BaseLogCompareTest.class.getResource("/FakeSysBusUsbDevices").getPath();
        mContext.getProperties().setProperty(UsbManagerImpl.LINUX_USB_DEVICE_PATH, sysFs);
        List<DeviceInformation> devices = new ArrayList<>();
        DeviceInformation info = new DeviceInformation(1);
        info.setExtraData(USB_HUBPORTNUM, "1");
        info.setExtraData(USB_SYSFS_ENT, "3-1.1");
        mockGetDeviceInformation(usbManager);

        devices.add(info);
        doReturn(devices).when(deviceInfoManager).getDevices();

        mPortController.updateUsbPortPowerLoadStatus(1);
        verify(callback).onPowerPlugLoadChange(anyString(), anyFloat());
        Map<String, Float> portController = mPortController.getUsbPowerLoadStatus();
        float value = portController.getOrDefault("1", 0F);
        assertEquals(2.5F, value, 0.1F);
    }

    @Test
    public void testOnAppStartUpdate() {
        IUsbManager usbManager = mock(IUsbManager.class);
        IDeviceInfoManager deviceInfoManager = mock(IDeviceInfoManager.class);

        doReturn(usbManager).when(mContext).getLocalService(IUsbManager.class);
        doReturn(deviceInfoManager).when(mContext).getLocalService(IDeviceInfoManager.class);

        String sysFs = BaseLogCompareTest.class.getResource("/FakeSysBusUsbDevices").getPath();
        mContext.getProperties().setProperty(UsbManagerImpl.LINUX_USB_DEVICE_PATH, sysFs);
        mockGetDeviceInformation(usbManager);

        List<DeviceInformation> devices = new ArrayList<>();
        for (int i = 1; i < 3; i++) {
            DeviceInformation info = new DeviceInformation(i);
            info.setExtraData(USB_HUBPORTNUM, "" + i);

            if (i == 1) {
                info.setCapability(CAP_CARPLAY);
            }
            info.setExtraData(USB_SYSFS_ENT, "3-1.1");
            devices.add(info);
        }
        doReturn(devices).when(deviceInfoManager).getDevices();

        mPortController.onAppStart();
        assertEquals(3, mPortController.getUsbPortUsages().size());
        assertEquals(DATA_TRANSFER, mPortController.getUsbPortUsages().get("1").intValue());
        assertEquals(CHARGE_ONLY, mPortController.getUsbPortUsages().get("2").intValue());
        assertEquals(UNUSED, mPortController.getUsbPortUsages().get("3").intValue());
        Map<String, Float> portController = mPortController.getUsbPowerLoadStatus();
        float value = portController.getOrDefault("1", 0F);
        assertEquals(2.5F, value, 0.1F);
    }

    private void mockGetDeviceInformation(IUsbManager manager) {
        List<MediaHubPortGroupInformation> groups = new ArrayList<>();
        List<MediaHubPortInformation> ports1 = new ArrayList<>();
        ports1.add(new MediaHubPortInformation(1, true, true, MediaHubDescriptor.Location.FRONT));
        ports1.add(new MediaHubPortInformation(2, true, true, MediaHubDescriptor.Location.FRONT));
        List<MediaHubPortInformation> ports2 = new ArrayList<>();
        ports2.add(new MediaHubPortInformation(3, true, true, MediaHubDescriptor.Location.FRONT));
        MediaHubPortGroupInformation group1 = new MediaHubPortGroupInformation(1, ports1);
        MediaHubPortGroupInformation group2 = new MediaHubPortGroupInformation(2, ports2);
        groups.add(group1);
        groups.add(group2);
        MediaHubInfoResult hubResult = new MediaHubInfoResult(0,
                0,
                0,
                0,
                groups,
                MediaHubInfoResult.ErrorCode.OK);
        doReturn(hubResult).when(manager).getMediaHubInformation();
    }
}
