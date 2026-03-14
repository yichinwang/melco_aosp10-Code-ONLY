/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.FAILURE_STATUS;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.SUBSTITUTE_COUNTRY_CODE_TABLE_NAME;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceCallback;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class REF_12412_UpdateCountryCodeRecord extends BaseOnAppStartIntegrationTest {

    private static final String ORIGINAL_TABLE_PATH = "test/unittest/java/data/country-code-table/";
    private static final String TEST_TABLE_PATH =
            "test/unittest/java/data/country-code-table/test/";

    private final CountryCodeTableProvider mOriginalTable = new OriginalCountryCodeTableProvider();
    private final File mTestFile = new File(TEST_TABLE_PATH + SUBSTITUTE_COUNTRY_CODE_TABLE_NAME);
    private final File mTestDir = new File(TEST_TABLE_PATH);

    @Override
    protected void setUp() {
        getCmsContext().getSharedPreferences().edit()
                .putString(Constants.COUNTRY_CODE_TABLE_ROOT_PATH_KEY, TEST_TABLE_PATH).apply();

        createTestTmpTable();

        getCmsContext().setOriginalCountryCodeTable(mOriginalTable);

        super.setUp();
    }

    @Override
    protected void tearDown() throws Exception {
        removeTestTmpTable();
        super.tearDown();
    }

    public void testResetFileToDefault() throws RemoteException, IOException {
        IConnectionManagementServiceCallback callback =
                mock(IConnectionManagementServiceCallback.class);

        getCmsBinder().setProjectionChannelForDebug(6, callback);
        verify(callback, timeout(100).times(0)).onFinish(FAILURE_STATUS);
        assertTrue(isTableSubstituted(6));

        getCmsBinder().setProjectionChannelForDebug(-1, callback);

        List<String> defaultRecords = mOriginalTable.readTable().stream()
                .map(r -> {
                    List<String> values =
                            Arrays.asList(
                                    Integer.toString(r.getId()),
                                    r.getISO(),
                                    Integer.toString(r.getAndroidAutoBand()),
                                    Integer.toString(r.getCarPlayBand()),
                                    Integer.toString(r.getAndroidAutoBand2_4()),
                                    Integer.toString(r.getCarPlayBand2_4()),
                                    r.getComment());
                    return String.join(",", values);
                })
                .collect(Collectors.toList());

        List<String> testFileLines = Files.readAllLines(Paths.get(mTestFile.getPath()));
        assertEquals(defaultRecords, testFileLines);
    }

    public void testModifyRoRequestedBand() throws RemoteException, IOException {
        final int requestedBand = 11;
        IConnectionManagementServiceCallback callback =
                mock(IConnectionManagementServiceCallback.class);

        getCmsBinder().setProjectionChannelForDebug(requestedBand, callback);

        verify(callback, timeout(100).times(0)).onFinish(FAILURE_STATUS);

        assertTrue(isTableSubstituted(requestedBand));
    }

    private boolean isTableSubstituted(int requestedBand) throws IOException {
        List<CountryCodeRecord> modifiedTable =
                new CountryCodeTableProvider(new FileInputStream(mTestFile)).readTable();
        return modifiedTable.stream()
                .allMatch(countryCodeRecord ->
                        countryCodeRecord.getAndroidAutoBand2_4() == requestedBand
                                && countryCodeRecord.getCarPlayBand2_4() == requestedBand);
    }

    private void createTestTmpTable() {
        File originalFile = new File(ORIGINAL_TABLE_PATH + SUBSTITUTE_COUNTRY_CODE_TABLE_NAME);

        if (!mTestDir.exists()) {
            mTestDir.mkdir();
        }
        if (!mTestFile.exists() && originalFile.exists()) {
            try {
                Files.copy(originalFile.toPath(), mTestFile.toPath());
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private void removeTestTmpTable() {
        mTestFile.delete();
        mTestDir.delete();
    }

}
