/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_WIFI_ANDROIDAUTO;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_WIFI_CARPLAY;
import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.*;
import static org.mockito.Mockito.mock;

import android.content.Context;
import android.support.annotation.NonNull;

import com.mitsubishielectric.ahu.efw.cms.statemachine.TableValidationException;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;

import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class CountryCodeTableProviderTest {
    private static final String BASE_TABLE_PATH = "country-code-table/";
    private static final int VALID_TABLE_ROW_COUNT = 53;
    private static final int VALID_TABLE_ISO_LENGTH = 2;
    private Context mContext = Mockito.mock(Context.class);

    @Test
    public void testCountryCodeTableProviderCreation() throws IOException {
        CountryCodeTableProviderEx cctp = new CountryCodeTableProviderEx(mContext,
                BASE_TABLE_PATH + "country-code-table");
        assertNotNull(cctp);
    }

    @Test
    public void testCountryCodeTableProviderCreation_21_07_2019() throws IOException {
        CountryCodeTableProviderEx cctp = new CountryCodeTableProviderEx(mContext,
                BASE_TABLE_PATH + "country-code-table-21-07-2019");
        assertNotNull(cctp);
    }

    @Test
    public void testValidTableRead() throws Exception {
        List<CountryCodeRecord> records = checkTableReading("country-code-table");
        assertEquals(VALID_TABLE_ROW_COUNT, records.size());
    }

    @Test
    public void testValidTableFormat() throws Exception {
        List<CountryCodeRecord> records = checkTableReading("country-code-table");

        List<Integer> idList = new ArrayList<>();
        List<Integer> recordBandsList = new ArrayList<>();
        List<Integer> validBandsList = new ArrayList<>(Arrays.asList(-1, 0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13,
                14, 131, 132, 133, 134, 135, 136, 137, 138, 36, 40, 44, 48, 52, 56, 60, 64, 100, 104, 108, 112, 116,
                120, 124, 128, 132, 136, 140, 149, 153, 157, 161, 165));

        boolean fLenghtISOhValid;
        for (CountryCodeRecord record : records) {
            assertFalse(idList.contains(record.getId()));
            idList.add(record.getId());
            fLenghtISOhValid = record.getISO().length() >= VALID_TABLE_ISO_LENGTH;
            assertTrue(fLenghtISOhValid);

            recordBandsList.clear();
            recordBandsList.add(record.getBand(CAP_WIFI_CARPLAY, Constants.WIFI_2HGZ_BAND));
            recordBandsList.add(record.getBand(CAP_WIFI_ANDROIDAUTO, Constants.WIFI_2HGZ_BAND));
            recordBandsList.add(record.getBand(CAP_WIFI_CARPLAY, Constants.WIFI_5HGZ_BAND));
            recordBandsList.add(record.getBand(CAP_WIFI_ANDROIDAUTO, Constants.WIFI_5HGZ_BAND));

            for (Integer band : recordBandsList) {
                assertTrue(validBandsList.contains(band));
            }
        }
    }

    @Test
    public void testInvalidRowRead() throws Exception {
        boolean isThrown = false;
        try {
            List<CountryCodeRecord> records = checkTableReading("invalid-row-items-number");
        } catch (TableValidationException e) {
            isThrown = true;
        }
        assertTrue(isThrown);
    }

    @Test
    public void testInvalidValueRead() throws Exception {
        boolean isThrown = false;
        try {
            List<CountryCodeRecord> records = checkTableReading("invalid-value-type");
        } catch (TableValidationException e) {
            isThrown = true;
        }
        assertTrue(isThrown);
    }

    @Test
    public void testReadTableException() throws Exception {
        try {
            checkTableReading("invalid-value-in-row");
        } catch (TableValidationException e) {
            assertThat(e.getMessage(), is("Country code cannot be parsed: "
                    + "There are no column separator in a row"));
        }
    }

    @Test
    public void testReadRecord() throws Exception {
        CountryCodeRecord record = checkRecordReading("country-code-table", (byte) 0);
        assertEquals(0, record.getId());
    }

    @Test
    public void testReadRecordEmptyTable() throws Exception {
        CountryCodeRecord record = checkRecordReading("country-code-table", (byte) -100);
        assertNull(record);
    }

    private List<CountryCodeRecord> checkTableReading(String tablePath) throws Exception {
        return new CountryCodeTableProviderEx(mContext, BASE_TABLE_PATH + tablePath)
                .readTable();
    }

    private CountryCodeRecord checkRecordReading(String tablePath, byte id) throws Exception {
        return new CountryCodeTableProviderEx(mContext, BASE_TABLE_PATH + tablePath)
                .readRecord(id);
    }

    private class CountryCodeTableProviderEx extends CountryCodeTableProvider {

        private String mTablePath;

        public CountryCodeTableProviderEx(Context ctx, String tableName) throws IOException {
            super(getStream(tableName));
            mTablePath = tableName;
        }

        @NonNull
        @Override
        protected InputStream getTableStream() {
            String rootRelatedResourcePath = "/" + mTablePath;
            InputStream stream = CountryCodeTableProvider
                    .class
                    .getResourceAsStream(rootRelatedResourcePath);

            assertNotNull("Resource stream is null. Resource path: "
                            + rootRelatedResourcePath, stream);
            return stream;
        }
    }
}
