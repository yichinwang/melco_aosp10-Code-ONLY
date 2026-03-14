package com.mitsubishielectric.ahu.efw.cms.service;

import static org.junit.Assert.assertEquals;

import com.mitsubishielectric.ahu.efw.cms.CountryCodeRecord;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;

public class CountryCodeSubstitutorTest {

    @Test
    public void testCountryCodeConverting() {
        List<CountryCodeRecord> records = Arrays.asList(
                new CountryCodeRecord(22, "US", -1, 2, -1, 4, "comment"),
                new CountryCodeRecord(33, "JP", 2, -1, 20, -1, "comment"));

        String tableFor2_4 = "22,US,-1,-1,2,2,comment\n"
                + "33,JP,-1,-1,2,2,comment";
        assertEquals(tableFor2_4, CountryCodeSubstitutor.
                convertToTableAndUpdateChannels(2, records));

        String tableFor5 = "22,US,31,31,-1,-1,comment\n"
                + "33,JP,31,31,-1,-1,comment";
        assertEquals(tableFor5, CountryCodeSubstitutor.
                convertToTableAndUpdateChannels(31, records));
    }
}
