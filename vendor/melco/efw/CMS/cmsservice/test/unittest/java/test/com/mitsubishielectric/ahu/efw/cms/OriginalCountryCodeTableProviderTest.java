/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.Before;
import org.junit.Test;

import java.io.IOException;

public class OriginalCountryCodeTableProviderTest {

    private OriginalCountryCodeTableProvider mProvider;

    @Before
    public void setup() throws IOException {
        mProvider = new OriginalCountryCodeTableProvider();
    }

    @Test
    public void testGetCountryCode() {
        CountryCodeRecord record = mProvider.readRecord((byte) -91);
        assertNotNull(record);
        assertEquals(165, record.getId());
    }
}
