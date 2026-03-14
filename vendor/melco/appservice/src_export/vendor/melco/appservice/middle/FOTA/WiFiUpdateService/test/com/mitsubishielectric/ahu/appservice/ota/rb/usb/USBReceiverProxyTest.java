package com.mitsubishielectric.ahu.appservice.ota.rb.usb;

import com.mitsubishielectric.ahu.appservice.ota.rb.OtaLog;
import com.mitsubishielectric.ahu.appservice.ota.rb.OtaWifiRBUpdateLog;
import com.mitsubishielectric.ahu.appservice.ota.rb.engmode.EngModeDatabase;
import com.mitsubishielectric.ahu.appservice.ota.rb.smm.SmmAdapter;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.mockito.Matchers.anyString;
import static org.mockito.Matchers.eq;
import static org.mockito.Mockito.times;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

@RunWith(PowerMockRunner.class)
@PrepareForTest({
        OtaLog.class,
        USBReceiverProxy.class,
        SmmAdapter.class,
        EngModeDatabase.class
})
public class USBReceiverProxyTest {

    @Mock
    private SmmAdapter mockSmmAdapter;
    @Mock
    private EngModeDatabase mockEngModeDatabase;

    private USBReceiverProxy usbReceiverProxy;

    @Before
    public void init() {
        mockStatic(OtaLog.class);
        usbReceiverProxy = new USBReceiverProxy(mockEngModeDatabase, mockSmmAdapter);
    }

    @Test
    public void onUSBAttach() {
        usbReceiverProxy.onUSBAttach("test");
        PowerMockito.verifyStatic(OtaLog.class, times(2));
        OtaLog.d(eq(OtaWifiRBUpdateLog.LogID.WIFI_GENERAL), anyString());
    }

    @Test
    public void onUSBDetach() {
        usbReceiverProxy.onUSBDetach();
        PowerMockito.verifyStatic(OtaLog.class, times(2));
        OtaLog.d(eq(OtaWifiRBUpdateLog.LogID.WIFI_GENERAL), anyString());
    }
}