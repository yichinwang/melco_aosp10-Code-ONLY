/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.usbmanager;

import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.ChangedStatusReason.NOTIFY_CHANGED_CAPABILITY;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.ChangedStatusReason.NOTIFY_CHANGED_NAME;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_HUBPORTNUM;

import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.cms.ICmsContext;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;

import org.junit.Before;
import org.junit.Test;

public class UsbPortStatusListenerTest {

    private UsbPortStatusListener mUsbPortStatusListener;
    private IUsbManager mUsbManager;

    @Before
    public void setup() {
        ICmsContext context = mock(ICmsContext.class);
        mUsbPortStatusListener = new UsbPortStatusListener(context);
        mUsbManager = mock(IUsbManager.class);
        doReturn(mUsbManager).when(context).getLocalService(IUsbManager.class);
    }

    @Test
    public void testCapabilityChanged() throws RemoteException {
        DeviceInformation info = new DeviceInformation(1);
        info.setExtraData(USB_HUBPORTNUM, "1");
        mUsbPortStatusListener.changedDeviceStatus(info.getId(), NOTIFY_CHANGED_CAPABILITY, info);

        verify(mUsbManager).updateUsbPortUsageStatus(1);
    }

    @Test
    public void testDeviceNameChanged() throws RemoteException {
        DeviceInformation info = new DeviceInformation(1);
        info.setExtraData(USB_HUBPORTNUM, "1");
        mUsbPortStatusListener.changedDeviceStatus(info.getId(), NOTIFY_CHANGED_NAME, info);

        verify(mUsbManager, never()).updateUsbPortUsageStatus(1);
    }

    @Test
    public void testCapabilityChangedWithoutPort() throws RemoteException {
        DeviceInformation info = new DeviceInformation(1);
        mUsbPortStatusListener.changedDeviceStatus(info.getId(), NOTIFY_CHANGED_CAPABILITY, info);

        verify(mUsbManager, never()).updateUsbPortUsageStatus(1);
    }
}
