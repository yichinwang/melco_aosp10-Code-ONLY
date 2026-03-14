package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.BT_ADDRESS;

import static org.mockito.Matchers.anyString;

import com.mitsubishielectric.ahu.efw.cms.mocks.MockIDeviceManager;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;

import org.mockito.Mockito;

public class DeviceManagerNullTest extends BaseLogCompareTest {

    @Override
    protected void registerDeviceManager(MockIDeviceManager deviceManager) {
        // drop registering DM
    }

    public void testAcceptBluetoothPairingRequestWithNullDm() {
        ConnectionManagementServiceImpl service = getService();
        DeviceInformation device = service.createDevice();
        device.setExtraData(BT_ADDRESS, "AB:AB:AB:AB:AB:AB");
        service.acceptBluetoothPairingRequest(device.getExtraData(BT_ADDRESS));

        Mockito.verify(getContext().getBtAdapter(), Mockito.times(1)).getRemoteDevice(anyString());
    }
}
