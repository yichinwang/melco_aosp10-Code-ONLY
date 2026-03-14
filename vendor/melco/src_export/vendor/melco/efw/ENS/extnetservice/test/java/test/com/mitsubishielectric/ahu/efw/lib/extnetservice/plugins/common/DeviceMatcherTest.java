/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.common;

import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.extnetservice.ExtNetworkServiceBinderAdapter;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.NetworkDeviceInformation;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class DeviceMatcherTest {

    private final MockServiceBinder mBinder = new MockServiceBinder();

    @Before
    public void setUp() throws RemoteException {
        ExtNetworkManager.setBinder(mBinder.asBinder());
        mBinder.setDeviceList(Collections.emptyList());
    }

    @Test
    public void testMatchDeviceEmptyDeviceList() {
        Entity link = new Entity(Entity.EntityType.LINK);
        Assert.assertNull(DeviceMatcher.matchDevice(link));
    }

    @Test
    public void testMatchDeviceAllPropertiesMatched() {
        int deviceId = 0x123;
        int vendorId = 0x456;
        int vlanId = 7;

        NetworkDeviceInformation deviceInfo = Mockito.mock(NetworkDeviceInformation.class);
        Mockito.when(deviceInfo.getDeviceId()).thenReturn(deviceId);
        Mockito.when(deviceInfo.getVendorId()).thenReturn(vendorId);
        Mockito.when(deviceInfo.getVlanId()).thenReturn(vlanId);
        mBinder.setDeviceList(Collections.singletonList(deviceInfo));

        Entity link = new Entity(Entity.EntityType.LINK);
        link.setExtraData(Constants.ExtraData.PRODUCT_ID, String.valueOf(deviceId));
        link.setExtraData(Constants.ExtraData.VENDOR_ID, String.valueOf(vendorId));
        link.setExtraData(Constants.ExtraData.IFNAME, "eth\\d+");
        link.setExtraData(Constants.ExtraData.VLANPLG_VID, String.valueOf(vlanId));
        Assert.assertEquals(deviceInfo, DeviceMatcher.matchDevice(link));
    }

    @Test
    public void testMatchDeviceComparisonFailed() {
        int deviceId = 0x123;
        int vendorId = 0x456;
        int vlanId = 7;
        NetworkDeviceInformation deviceInfo = Mockito.mock(NetworkDeviceInformation.class);
        mBinder.setDeviceList(Collections.singletonList(deviceInfo));

        Entity link = new Entity(Entity.EntityType.LINK);
        link.setExtraData(Constants.ExtraData.PRODUCT_ID, String.valueOf(deviceId));
        link.setExtraData(Constants.ExtraData.VENDOR_ID, String.valueOf(vendorId));
        link.setExtraData(Constants.ExtraData.IFNAME, "eth\\d+");
        link.setExtraData(Constants.ExtraData.VLANPLG_VID, String.valueOf(vlanId));
        Assert.assertNull(DeviceMatcher.matchDevice(link));
    }

    private static class MockServiceBinder extends ExtNetworkServiceBinderAdapter {

        private List<NetworkDeviceInformation> mDevices = Collections.emptyList();

        @Override
        public List<NetworkDeviceInformation> getAllNetworksDeviceInformation() {
            return mDevices;
        }

        public void setDeviceList(List<NetworkDeviceInformation> devices) {
            mDevices = new ArrayList<>(devices);
        }
    }
}
