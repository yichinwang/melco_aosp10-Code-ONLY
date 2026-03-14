/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appservice.fcavariantinfoservice.marketconfiguration;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import com.mitsubishielectric.ahu.appservice.fcavariantinfoservice.VehLineConstants;
import com.mitsubishielectric.ahu.appservice.fcavariantinfoservice.marketconfiguration.MarketConfiguration;

import org.junit.runner.RunWith;
import org.junit.Test;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
public class MarketConfigurationTest {

    private final int UKRAINE_COUNTRY_CODE = 203;
    private final int UKRAINE_DESTINATION_CODE = UKRAINE_COUNTRY_CODE;
    private final int UNKNOWN_COUNTRY_CODE = 500;

    private final String UKRAINE_COUNTRY_NAME = "UKRAINE";
    private final String UKRAINE_REGION_NAME = "EMEA";

    @Test
    public void REF_8406_UT_001_MarketConfiguration_setVehLine() {
        MarketConfiguration.setVehLine(VehLineConstants.VEH_LINE_PNET_DT);
    }

    @Test
    public void REF_8406_UT_002_MarketConfiguration_setVehLineUnknown() {
        MarketConfiguration.setVehLine(VehLineConstants.VEH_LINE_UNKNOWN);

        // coverage case when input vehLine equals current vehLine
        MarketConfiguration.setVehLine(VehLineConstants.VEH_LINE_UNKNOWN);
    }

    @Test
    public void REF_8406_UT_003_MarketConfiguration_getByCountryCode() {
        MarketConfiguration.setVehLine(VehLineConstants.VEH_LINE_PNET_DT);
        MarketConfiguration res = MarketConfiguration.getByCountryCode(UKRAINE_COUNTRY_CODE);

        assertEquals(res.getCountryName(), UKRAINE_COUNTRY_NAME);
        assertEquals(res.getRegionName(), UKRAINE_REGION_NAME);
    }

    @Test
    public void REF_8406_UT_004_MarketConfiguration_getByDestinationCode() {
        MarketConfiguration.setVehLine(VehLineConstants.VEH_LINE_PNET_DT);
        MarketConfiguration res = MarketConfiguration.getByDestinationCode(
                UKRAINE_DESTINATION_CODE);

        assertEquals(res.getCountryName(), UKRAINE_COUNTRY_NAME);
        assertEquals(res.getRegionName(), UKRAINE_REGION_NAME);
    }

    @Test
    public void REF_8406_UT_005_MarketConfiguration_getByCountryCode_regionListNull() {
        MarketConfiguration.setVehLine(VehLineConstants.VEH_LINE_UNKNOWN);
        assertNull(MarketConfiguration.getByCountryCode(UKRAINE_COUNTRY_CODE));
    }

    @Test
    public void REF_8406_UT_006_MarketConfiguration_getByDestinationCode_regionListNull() {
        MarketConfiguration.setVehLine(VehLineConstants.VEH_LINE_UNKNOWN);
        assertNull(MarketConfiguration.getByDestinationCode(UKRAINE_DESTINATION_CODE));
    }

    @Test
    public void REF_8406_UT_007_MarketConfiguration_getByCountryCode_InvalidCountyIndex() {
        MarketConfiguration.setVehLine(VehLineConstants.VEH_LINE_PNET_DT);
        assertNull(MarketConfiguration.getByCountryCode(UNKNOWN_COUNTRY_CODE));
    }

    @Test
    public void REF_8406_UT_008_MarketConfiguration_getByDestinationCode_InvalidDestinationIndex() {
        MarketConfiguration.setVehLine(VehLineConstants.VEH_LINE_PNET_DT);
        assertNull(MarketConfiguration.getByDestinationCode(UNKNOWN_COUNTRY_CODE));
    }
}
