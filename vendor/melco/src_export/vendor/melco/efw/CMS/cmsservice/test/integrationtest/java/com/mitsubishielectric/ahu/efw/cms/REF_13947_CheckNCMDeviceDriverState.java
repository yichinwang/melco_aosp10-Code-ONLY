package com.mitsubishielectric.ahu.efw.cms;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.cms.mocks.LockableUsbModeCallback;
import com.mitsubishielectric.ahu.efw.cms.representation.melco.VehicleConfigManagerRepr;
import com.mitsubishielectric.ahu.efw.cms.representation.models.DefaultUsbDevices;
import com.mitsubishielectric.ahu.efw.cms.representation.models.UsbDeviceProto;
import com.mitsubishielectric.ahu.efw.lib.cms.CmsListenerAdapter;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.UsbModeRequest;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.UsbModeResponse;

import java.io.IOException;

public class REF_13947_CheckNCMDeviceDriverState extends BaseOnAppStartIntegrationTest {
    private static final String DEV_NCM_DEVICE_PATH_KEY = "cms.usb.ncm_device_file_path";
    private static final String DEV_FS_PATH_KEY = "cms.usb.dev_fs_path";
    private CmsListenerAdapter mListener;

    @Override
    protected void setUp() {
        super.setUp();
        mListener = mock(CmsListenerAdapter.class);
        getCmsBinder().registerListener(mListener);

        final UsbDeviceProto jeepGrandCherokeeHub = createUsbMicronHubDevice();
        attachUsbDevice(jeepGrandCherokeeHub, 1);
    }

    @Override
    protected void configApp() {
        getNcmDeviceRepr().setDelay(100);
        getOtgModeRepr().setupAptiveSwitch(false);

        final String devPath = BaseIntegrationTest.class.getResource("/").getPath();
        final String ncmPath = devPath + "usb491x";

        getCmsContext()
                .getSharedPreferences()
                .edit()
                .putString(DEV_FS_PATH_KEY, devPath)
                .putString(DEV_NCM_DEVICE_PATH_KEY, ncmPath)
                .apply();
    }

    public void testSwitchToCarplayPeripheralDevFsDir() {
        UsbDeviceProto proto = createUsbDevice();
        attachUsbDevice(proto, 2);

        LockableUsbModeCallback cb = new LockableUsbModeCallback();
        UsbModeRequest request = new UsbModeRequest(3, UsbModeRequest.PERIPHERAL_CARPLAY,
                UsbModeRequest.FLAG_WAIT_RECONNECTING);
        getCmsBinder().requestUsbMode(request, cb);

        UsbModeResponse response = cb.getResult(5000);
        assertEquals(UsbModeResponse.SUCCEED, response.getStatus());
        assertEquals("peripheral", getCmsContext().getSystemProperty("sys.otg.mode"));
        assertEquals("3", getCmsContext().getSystemProperty("sys.usb.port.device"));
    }

    public void testSwitchToCarplayPeripheralRootDir() {
        String devFs = BaseIntegrationTest.class.getResource("/").getPath();
        getCmsContext()
                .getSharedPreferences()
                .edit()
                .putString(DEV_NCM_DEVICE_PATH_KEY, devFs)
                .apply();

        UsbDeviceProto proto = createUsbDevice();
        attachUsbDevice(proto, 2);

        LockableUsbModeCallback cb = new LockableUsbModeCallback();
        UsbModeRequest request = new UsbModeRequest(3, UsbModeRequest.PERIPHERAL_CARPLAY,
                UsbModeRequest.FLAG_WAIT_RECONNECTING);
        getCmsBinder().requestUsbMode(request, cb);

        UsbModeResponse response = cb.getResult(5000);
        assertEquals(UsbModeResponse.SUCCEED, response.getStatus());
        assertEquals("peripheral", getCmsContext().getSystemProperty("sys.otg.mode"));
        assertEquals("3", getCmsContext().getSystemProperty("sys.usb.port.device"));
    }

    @Override
    protected void tearDown() throws Exception {
        getCmsBinder().unregisterListener(mListener);
        super.tearDown();
    }


    private UsbDeviceProto createUsbDevice() {
        return DefaultUsbDevices.TYPICAL_TEST_DEVICE_123_CARPLAY.getDevice();
    }

    private UsbDeviceProto createUsbMicronHubDevice() {
        final UsbDeviceProto jeepGrandCherokeeHub =
                DefaultUsbDevices.JEEP_GRAND_CHEROKEE_HUB_125_CARPLAY.getDevice();
        getVcsManager().setByte(VehicleConfigManagerRepr.ALT_VEHICLE_LINE, (byte) 0x65);
        return jeepGrandCherokeeHub;
    }

    private void attachUsbDevice(UsbDeviceProto proto, int count) {
        try {
            getHardware().attachUsbDevice(proto);
            verify(mListener, timeout(500).times(count))
                    .onUsbDeviceAttach(anyInt(), any(), eq(false), anyInt());
        } catch (RemoteException | IOException exception) {
            fail();
        }
    }
}
