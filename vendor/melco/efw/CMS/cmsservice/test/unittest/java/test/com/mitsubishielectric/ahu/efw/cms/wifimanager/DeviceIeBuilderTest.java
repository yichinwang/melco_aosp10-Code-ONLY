package com.mitsubishielectric.ahu.efw.cms.wifimanager;

import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WifiModes.WIFI_CARLIFE_2_4GHZ;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WifiModes.WIFI_CARPLAY_5GHZ;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

import android.annotation.NonNull;

import com.mitsubishielectric.ahu.efw.cms.BaseLogCompareTest;
import com.mitsubishielectric.ahu.efw.cms.CountryCodeRecord;

import org.mockito.Mockito;

public class DeviceIeBuilderTest extends BaseLogCompareTest {

    private CountryCodeRecord countryCode;

    private static final String CORRECT_DEVICE_IE_PROPERTY = "dd0800a0400000020023";

    private static final String CORRECT_DEVICE_IE_PROPERTY_5GHZ = "dd0800a0400000020021";

    private static final String CORRECT_DEVICE_IE_PROPERTY_2GHZ = "dd0800a0400000020020";

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        countryCode = new CountryCodeRecord(211, "AR1", 36, 36, 6,6);
    }

    public void testDeviceIeConstruction() {
        DeviceIeBuilder device1 = createDeviceIe(countryCode);
        assertEquals(CORRECT_DEVICE_IE_PROPERTY, device1.getHexString());
    }

    public void testDeviceIeConstructionNullParameter() {
        assertThrows(IllegalArgumentException.class,
                () -> new DeviceIeBuilder(null));
    }

    public void testComposeWithWifiCarplay5Ghz() {
        CountryCodeRecord countryCodeRecord = mock(CountryCodeRecord.class);
        Mockito.when(countryCodeRecord.getAvailableModes()).thenReturn(WIFI_CARPLAY_5GHZ);

        DeviceIeBuilder device1 = createDeviceIe(countryCodeRecord);

        assertEquals(CORRECT_DEVICE_IE_PROPERTY_5GHZ, device1.getHexString());
    }

    public void testComposeWithWifiCarlife2Ghz() {
        CountryCodeRecord countryCodeRecord = mock(CountryCodeRecord.class);
        Mockito.when(countryCodeRecord.getAvailableModes()).thenReturn(WIFI_CARLIFE_2_4GHZ);

        DeviceIeBuilder device1 = createDeviceIe(countryCodeRecord);
        assertEquals(CORRECT_DEVICE_IE_PROPERTY_2GHZ, device1.getHexString());
    }

    private DeviceIeBuilder createDeviceIe(
            @NonNull CountryCodeRecord currentCountry) {
        return new DeviceIeBuilder(currentCountry);
    }
}
