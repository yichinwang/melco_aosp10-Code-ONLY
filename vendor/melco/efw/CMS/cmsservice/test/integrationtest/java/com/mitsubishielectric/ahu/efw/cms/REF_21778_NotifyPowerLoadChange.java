/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_HUBPORTNUM;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.USBPortUsageEnum.CHARGE_ONLY;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.USBPortUsageEnum.DATA_TRANSFER;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_CARPLAY;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.cms.representation.hardware.HardwareRepr;
import com.mitsubishielectric.ahu.efw.cms.representation.melco.VehicleConfigManagerRepr;
import com.mitsubishielectric.ahu.efw.cms.representation.models.DefaultUsbDevices;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceListener;

import org.mockito.Mockito;

import java.io.IOException;
import java.util.Map;

public class REF_21778_NotifyPowerLoadChange extends BaseOnAppStartIntegrationTest {

    public static final String PORT_NUMBER = "1";
    private static final byte[] MHD_DESCRIPTOR_BYTE_SEQUENCE = {9, 9, 0, 5, 0, 0, 0, 6, 0x32, 0x7f};
    private ConnectionManagementServiceImpl mCmsBinder;
    private HardwareRepr mHardwareRepr;

    @Override
    protected void setUp() {
        super.setUp();
        mCmsBinder = getCmsBinder();
        mHardwareRepr = getHardware();
        getCmsdClientMock().setMhDescriptor(MHD_DESCRIPTOR_BYTE_SEQUENCE);

        try {
            addMediaHub();
        } catch (Exception e) {
            fail();
        }
    }

    public void testNotificationOnSetCapability() {
        DeviceInformation device = mCmsBinder.createDevice();
        device.setExtraData(USB_HUBPORTNUM, PORT_NUMBER);
        mCmsBinder.setCapability(device.getId(), CAP_CARPLAY);

        Map<String, Integer> map = mCmsBinder.getUSBPortUsage();

        assertNotNull(map.get(PORT_NUMBER));
        assertEquals(DATA_TRANSFER, map.get(PORT_NUMBER).intValue());
    }

    public void testNotificationOnUnsetCapability() {
        DeviceInformation device = mCmsBinder.createDevice();
        device.setExtraData(USB_HUBPORTNUM, PORT_NUMBER);

        mCmsBinder.setCapability(device.getId(), CAP_CARPLAY);
        mCmsBinder.unsetCapability(device.getId(), CAP_CARPLAY);

        Map<String, Integer> map = mCmsBinder.getUSBPortUsage();
        assertNotNull(map.get(PORT_NUMBER));
        assertEquals(CHARGE_ONLY, map.get(PORT_NUMBER).intValue());
    }

    public void testNotificationOnChangeCapability() {
        DeviceInformation device = mCmsBinder.createDevice();
        device.setExtraData(USB_HUBPORTNUM, PORT_NUMBER);

        mCmsBinder.changeCapability(device.getId(), CAP_CARPLAY, "");

        Map<String, Integer> map = mCmsBinder.getUSBPortUsage();
        assertNotNull(map.get(PORT_NUMBER));
        assertEquals(DATA_TRANSFER, map.get(PORT_NUMBER).intValue());
    }

    private void addMediaHub() throws IOException, RemoteException {
        getVcsManager().setByte(VehicleConfigManagerRepr.ALT_VEHICLE_LINE, (byte) 0x1F);

        IConnectionManagementServiceListener listener =
                Mockito.mock(IConnectionManagementServiceListener.class);
        mCmsBinder.registerListener(listener);
        mHardwareRepr.attachUsbDevice(DefaultUsbDevices.RAM_3500_HUB.getDevice());
        verify(listener, timeout(100).times(1))
                .onUsbDeviceAttach(anyInt(), any(), anyBoolean(), anyInt());

    }

}
