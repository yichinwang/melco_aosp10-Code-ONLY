package com.mitsubishielectric.ahu.fw.cms.wifimanager;

import static com.mitsubishielectric.ahu.fw.cms.Constants.WifiModes.WIFI_CARLIFE_2_4GHZ;
import static com.mitsubishielectric.ahu.fw.cms.Constants.WifiModes.WIFI_CARPLAY_5GHZ;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;

import android.annotation.NonNull;

import com.mitsubishielectric.ahu.fw.cms.BaseLogCompareTest;
import com.mitsubishielectric.ahu.fw.cms.CountryCodeRecord;
import com.mitsubishielectric.ahu.fw.cms.service.IVehicleInfoProvider;

import org.mockito.Mockito;

public class DeviceIeBuilderTest extends BaseLogCompareTest {

    private CountryCodeRecord countryCode;
    private IVehicleInfoProvider provider;
    private String wifiMac;

    private static final String CORRECT_DEVICE_IE_PROPERTY = "dd3500a04000000200230107556e6b6e6f776"
            + "e0207554e4b4e4f574e03043232363104039021810606902181eac1750706902181eac175";

    private static final String CORRECT_DEVICE_IE_PROPERTY_NULL_HU_MANUFACTURER = "dd3200a040000002"
            + "00230107556e6b6e6f776e02046e756c6c03043232363104039021810606902181eac1750706902181ea"
            + "c175";

    private static final String CORRECT_DEVICE_IE_PROPERTY_5GHZ = "dd3500a04000000200210107556e6b6e"
            + "6f776e0207554e4b4e4f574e03043232363104039021810606902181eac1750706902181eac175";

    private static final String CORRECT_DEVICE_IE_PROPERTY_2GHZ = "dd3500a04000000200200107556e6b6e"
            + "6f776e0207554e4b4e4f574e03043232363104039021810606902181eac1750706902181eac175";

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        provider = getContext().getMelcoService(IVehicleInfoProvider.class);
        countryCode = new CountryCodeRecord(211, "AR1", 36, 36, 6, 6);
        wifiMac = "902181eac175";
    }

    public void testDeviceIeConstruction() {
        DeviceIeBuilder device1 = createDeviceIe(wifiMac, provider, countryCode);
        assertEquals(CORRECT_DEVICE_IE_PROPERTY, device1.getHexString());
    }

    public void testDeviceIeConstructionNullParameter() {
        assertThrows(IllegalArgumentException.class,
                () -> new DeviceIeBuilder(null, "null", provider, countryCode));
        assertThrows(IllegalArgumentException.class,
                () -> new DeviceIeBuilder("null", null, provider, countryCode));
        assertThrows(IllegalArgumentException.class,
                () -> new DeviceIeBuilder("null", "null", null, countryCode));
        assertThrows(IllegalArgumentException.class,
                () -> new DeviceIeBuilder("null", "null", provider, null));
    }

    public void testDeviceIeConstructionNullHuManufacturer() {
        IVehicleInfoProvider localProvider = getContext()
                .getMelcoService(IVehicleInfoProvider.class);
        doAnswer(i -> null).when(localProvider).getVehicleManufacturer();

        DeviceIeBuilder device = createDeviceIe(wifiMac, localProvider, countryCode);
        assertEquals(CORRECT_DEVICE_IE_PROPERTY_NULL_HU_MANUFACTURER, device.getHexString());
    }

    public void testComposeWithWifiCarplay5Ghz() {
        CountryCodeRecord countryCodeRecord = mock(CountryCodeRecord.class);
        Mockito.when(countryCodeRecord.getAvailableModes()).thenReturn(WIFI_CARPLAY_5GHZ);

        DeviceIeBuilder device1 = createDeviceIe(wifiMac, provider, countryCodeRecord);

        assertEquals(CORRECT_DEVICE_IE_PROPERTY_5GHZ, device1.getHexString());
    }

    public void testComposeWithWifiCarlife2Ghz() {
        CountryCodeRecord countryCodeRecord = mock(CountryCodeRecord.class);
        Mockito.when(countryCodeRecord.getAvailableModes()).thenReturn(WIFI_CARLIFE_2_4GHZ);

        DeviceIeBuilder device1 = createDeviceIe(wifiMac, provider, countryCodeRecord);
        assertEquals(CORRECT_DEVICE_IE_PROPERTY_2GHZ, device1.getHexString());
    }

    private DeviceIeBuilder createDeviceIe(@NonNull String btMac,
            @NonNull IVehicleInfoProvider provider,
            @NonNull CountryCodeRecord currentCountry) {
        return new DeviceIeBuilder(btMac, "Unknown", provider, currentCountry);
    }
}
