/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appservice.fcavariantinfoservice.marketconfiguration;

import static org.junit.Assert.assertEquals;

import com.mitsubishielectric.ahu.appservice.fcavariantinfoservice.marketconfiguration.CountryList;

import org.junit.runner.RunWith;
import org.junit.Test;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
public class CountryListTest {

    private final int COUNT_COUNTRIES = 223;
    private final int AFGHANISTAN_INDEX = 0;
    private final int AFGHANISTAN_COUNTRY_CODE = 1;
    private final int UNKNOWN_CODE = -1;
    private final int IVALID_CODE = 500;

    private final String AFGHANISTAN_COUNTRY_NAME = "AFGHANISTAN";

    @Test
    public void REF_8406_UT_001_CountryList_getCount() {
        CountryList list = new Countries();
        assertEquals(list.getCount(), COUNT_COUNTRIES);
    }

    @Test
    public void REF_8406_UT_002_CountryList_getCountryListItem() {
        CountryList list = new Countries();
        CountryList.CountryListItem item = list.getCountryListItem(AFGHANISTAN_INDEX);

        assertEquals(item.getDestinationCode(), AFGHANISTAN_COUNTRY_CODE);
        assertEquals(item.getCountryCode(), AFGHANISTAN_COUNTRY_CODE);
        assertEquals(item.getDestinationCountry(), AFGHANISTAN_COUNTRY_NAME);
    }

    @Test
    public void REF_8406_UT_003_CountryList_getIndexByCountryCode() {
        CountryList list = new Countries();
        assertEquals(list.getIndexByCountryCode(AFGHANISTAN_COUNTRY_CODE), AFGHANISTAN_INDEX);
    }

    @Test
    public void REF_8406_UT_004_CountryList_getIndexByCountryCodeInvalidCode() {
        CountryList list = new Countries();
        assertEquals(list.getIndexByCountryCode(IVALID_CODE), UNKNOWN_CODE);
    }

    @Test
    public void REF_8406_UT_005_CountryList_getIndexByDestinationCode() {
        CountryList list = new Countries();
        assertEquals(list.getIndexByDestinationCode(AFGHANISTAN_COUNTRY_CODE), AFGHANISTAN_INDEX);
    }

    @Test
    public void REF_8406_UT_006_CountryList_getIndexByDestinationCodeInvalidCode() {
        CountryList list = new Countries();
        assertEquals(list.getIndexByDestinationCode(IVALID_CODE), UNKNOWN_CODE);
    }
}
