/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice.log;

import static android.content.pm.PackageInstaller.STATUS_FAILURE;
import static android.content.pm.PackageInstaller.STATUS_FAILURE_ABORTED;
import static android.content.pm.PackageInstaller.STATUS_FAILURE_BLOCKED;
import static android.content.pm.PackageInstaller.STATUS_FAILURE_CONFLICT;
import static android.content.pm.PackageInstaller.STATUS_FAILURE_INCOMPATIBLE;
import static android.content.pm.PackageInstaller.STATUS_FAILURE_INVALID;
import static android.content.pm.PackageInstaller.STATUS_FAILURE_STORAGE;
import static android.content.pm.PackageInstaller.STATUS_PENDING_USER_ACTION;
import static android.content.pm.PackageInstaller.STATUS_SUCCESS;

import static com.fca.uconnect.appmanager.AppManager.ERROR_APK_NOT_FOUND;
import static com.fca.uconnect.appmanager.AppManager.ERROR_APK_NOT_SIGNED;
import static com.fca.uconnect.appmanager.AppManager.ERROR_DRM_EXPIRY;
import static com.fca.uconnect.appmanager.AppManager.ERROR_DRM_GRANTLIST;
import static com.fca.uconnect.appmanager.AppManager.ERROR_FILESIZE;
import static com.fca.uconnect.appmanager.AppManager.ERROR_INSTALL_CONDITION;
import static com.fca.uconnect.appmanager.AppManager.ERROR_INTENT_FAILURE;
import static com.fca.uconnect.appmanager.AppManager.ERROR_IO;
import static com.fca.uconnect.appmanager.AppManager.ERROR_NO_ACTIVE_SUBSCRIPTION;
import static com.fca.uconnect.appmanager.AppManager.ERROR_NO_APPS_LISTED;
import static com.fca.uconnect.appmanager.AppManager.ERROR_NO_DRM;
import static com.fca.uconnect.appmanager.AppManager.ERROR_PARSE_FILE;
import static com.fca.uconnect.appmanager.AppManager.ERROR_SIGNATURE;
import static com.fca.uconnect.appmanager.AppManager.ERROR_VEH_NOT_REGISTERED;
import static com.fca.uconnect.appmanager.AppManager.STATE_INSTALL_FAILED;
import static com.fca.uconnect.appmanager.AppManager.STATE_INSTALL_FINISHED;
import static com.fca.uconnect.appmanager.AppManager.STATE_INSTALL_STARTED;
import static com.fca.uconnect.appmanager.AppManager.STATE_UNINSTALL_FAILED;
import static com.fca.uconnect.appmanager.AppManager.STATE_UNINSTALL_FINISHED;
import static com.fca.uconnect.appmanager.AppManager.STATE_UNINSTALL_STARTED;
import static com.fca.uconnect.appmanager.AppManager.STATE_UNKNOWN;
import static com.fca.uconnectservice.log.AppManagerInstallerLog.LOG_ID_IC_FAILED_LID_128;
import static com.fca.uconnectservice.log.AppManagerInstallerLog.LOG_ID_IC_FAILED_LID_256;
import static com.fca.uconnectservice.log.AppManagerInstallerLog.LOG_ID_IC_FAILED_LID_32;
import static com.fca.uconnectservice.log.AppManagerInstallerLog.LOG_ID_IC_FAILED_LID_512;
import static com.fca.uconnectservice.log.AppManagerInstallerLog.LOG_ID_IC_FAILED_LID_64;
import static com.fca.uconnectservice.log.Const.DELIMITER_COLON;
import static com.fca.uconnectservice.log.Const.TAG_SIZE_128_CHARS;
import static com.fca.uconnectservice.log.Const.TAG_SIZE_256_CHARS;
import static com.fca.uconnectservice.log.Const.TAG_SIZE_32_CHARS;
import static com.fca.uconnectservice.log.Const.TAG_SIZE_512_CHARS;
import static com.fca.uconnectservice.log.Const.TAG_SIZE_64_CHARS;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

@PrepareForTest(MLog.class)
@SuppressStaticInitializationFor("com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog")
@RunWith(PowerMockRunner.class)
public class LogUtilTest {

    private static final int INT_VALUE = -42;

    private static final int OTHER_INT_VALUE = Integer.MIN_VALUE;

    private static final int ANOTHER_INT_VALUE = Integer.MAX_VALUE;

    private static final int ONE_MORE_INT_VALUE = 12345;

    private static final int LOG_ID_NEGATIVE = -123;

    private static final int LOG_ID_ZERO = 0;

    private static final int LOG_ID = 321;

    private static final int FUNC_ID_NEGATIVE = -987;

    private static final int FUNC_ID_ZERO = 0;

    private static final int FUNC_ID = 789;

    private static final int CHUNK_SIZE = 42;

    private static final Set<Number> SET_OF_NUMBERS = new HashSet<Number>() {{
        add(1); add(2); add(3); add(4); add(5);
    }};

    private static final Set<Number> EMPTY_SET_OF_NUMBERS = new HashSet<>();

    private static final String SOME_STRING = "someString";

    private static final String EMPTY_STRING = "";

    /** ":null(actual_lid_value):null(acceptable_values)" */
    private static final int DEF_FORMAT_PART_LENGTH = 1 + 4 + 1 + 4;

    private static class TestEntry {

        public final int input;

        public final String expectedOutput;

        public TestEntry(int input, String expectedOutput) {
            this.input = input;
            this.expectedOutput = expectedOutput;
        }
    }

    private static final ArrayList<TestEntry> INSTALLER_STATUS_TO_STRING_TEST_DATA =
            new ArrayList<TestEntry>() {{
                add(new TestEntry(STATUS_PENDING_USER_ACTION, "STATUS_PENDING_USER_ACTION"));
                add(new TestEntry(STATUS_SUCCESS, "STATUS_SUCCESS"));
                add(new TestEntry(STATUS_FAILURE, "STATUS_FAILURE"));
                add(new TestEntry(STATUS_FAILURE_BLOCKED, "STATUS_FAILURE_BLOCKED"));
                add(new TestEntry(STATUS_FAILURE_ABORTED, "STATUS_FAILURE_ABORTED"));
                add(new TestEntry(STATUS_FAILURE_INVALID, "STATUS_FAILURE_INVALID"));
                add(new TestEntry(STATUS_FAILURE_CONFLICT, "STATUS_FAILURE_CONFLICT"));
                add(new TestEntry(STATUS_FAILURE_STORAGE, "STATUS_FAILURE_STORAGE"));
                add(new TestEntry(STATUS_FAILURE_INCOMPATIBLE, "STATUS_FAILURE_INCOMPATIBLE"));
                add(new TestEntry(ERROR_NO_APPS_LISTED, "ERROR_NO_APPS_LISTED"));
                add(new TestEntry(ERROR_SIGNATURE, "ERROR_SIGNATURE"));
                add(new TestEntry(ERROR_NO_DRM, "ERROR_NO_DRM"));
                add(new TestEntry(ERROR_DRM_GRANTLIST, "ERROR_DRM_GRANTLIST"));
                add(new TestEntry(ERROR_DRM_EXPIRY, "ERROR_DRM_EXPIRY"));
                add(new TestEntry(ERROR_VEH_NOT_REGISTERED, "ERROR_VEH_NOT_REGISTERED"));
                add(new TestEntry(ERROR_NO_ACTIVE_SUBSCRIPTION, "ERROR_NO_ACTIVE_SUBSCRIPTION"));
                add(new TestEntry(ERROR_PARSE_FILE, "ERROR_PARSE_FILE"));
                add(new TestEntry(ERROR_APK_NOT_FOUND, "ERROR_APK_NOT_FOUND"));
                add(new TestEntry(ERROR_APK_NOT_SIGNED, "ERROR_APK_NOT_SIGNED"));
                add(new TestEntry(ERROR_FILESIZE, "ERROR_FILESIZE"));
                add(new TestEntry(ERROR_IO, "ERROR_IO"));
                add(new TestEntry(ERROR_INTENT_FAILURE, "ERROR_INTENT_FAILURE"));
                add(new TestEntry(ERROR_INSTALL_CONDITION, "ERROR_INSTALL_CONDITION"));
                add(new TestEntry(INT_VALUE, Integer.toString(INT_VALUE)));
                add(new TestEntry(OTHER_INT_VALUE, Integer.toString(OTHER_INT_VALUE)));
                add(new TestEntry(ANOTHER_INT_VALUE, Integer.toString(ANOTHER_INT_VALUE)));
                add(new TestEntry(ONE_MORE_INT_VALUE, Integer.toString(ONE_MORE_INT_VALUE)));
            }};

    private static final ArrayList<TestEntry> INSTALLER_STATE_TO_STRING_TEST_DATA =
            new ArrayList<TestEntry>() {{
                add(new TestEntry(STATE_UNKNOWN, "STATE_UNKNOWN"));
                add(new TestEntry(STATE_INSTALL_STARTED, "STATE_INSTALL_STARTED"));
                add(new TestEntry(STATE_INSTALL_FINISHED, "STATE_INSTALL_FINISHED"));
                add(new TestEntry(STATE_INSTALL_FAILED, "STATE_INSTALL_FAILED"));
                add(new TestEntry(STATE_UNINSTALL_STARTED, "STATE_UNINSTALL_STARTED"));
                add(new TestEntry(STATE_UNINSTALL_FINISHED, "STATE_UNINSTALL_FINISHED"));
                add(new TestEntry(STATE_UNINSTALL_FAILED, "STATE_UNINSTALL_FAILED"));
                add(new TestEntry(INT_VALUE, Integer.toString(INT_VALUE)));
                add(new TestEntry(OTHER_INT_VALUE, Integer.toString(OTHER_INT_VALUE)));
                add(new TestEntry(ANOTHER_INT_VALUE, Integer.toString(ANOTHER_INT_VALUE)));
                add(new TestEntry(ONE_MORE_INT_VALUE, Integer.toString(ONE_MORE_INT_VALUE)));
            }};

    @Before
    public void before() {
        PowerMockito.mockStatic(MLog.class);
    }

    @Test
    public void REF_30222_UT_001_installerStatusToString() {
        for (TestEntry entry : INSTALLER_STATUS_TO_STRING_TEST_DATA) {
            assertEquals(entry.expectedOutput, LogUtil.installerStatusToString(entry.input));
        }
    }

    @Test
    public void REF_30222_UT_002_installerStateToString() {
        for (TestEntry entry : INSTALLER_STATE_TO_STRING_TEST_DATA) {
            assertEquals(entry.expectedOutput, LogUtil.installerStateToString(entry.input));
        }
    }

    @Test
    public void REF_30222_UT_003_logFailedIcLidCheck_nulled_name() {
        final String expectedLog = expectedLogFromArgs(null, INT_VALUE, SET_OF_NUMBERS, false);
        final int expectedLogId = expectedLogIdFromLog(expectedLog);

        LogUtil.logFailedIcLidCheck(null, INT_VALUE, SET_OF_NUMBERS, false);

        PowerMockito.verifyStatic(MLog.class);
        MLog.i(AppManagerInstallerLog.FUNC_ID, expectedLogId, expectedLog);
    }

    @Test
    public void REF_30222_UT_004_logFailedIcLidCheck_nulled_actualValue() {
        final String expectedLog = expectedLogFromArgs(SOME_STRING, null, SET_OF_NUMBERS, false);
        final int expectedLogId = expectedLogIdFromLog(expectedLog);

        LogUtil.logFailedIcLidCheck(SOME_STRING, null, SET_OF_NUMBERS, false);

        PowerMockito.verifyStatic(MLog.class);
        MLog.i(AppManagerInstallerLog.FUNC_ID, expectedLogId, expectedLog);
    }

    @Test
    public void REF_30222_UT_005_logFailedIcLidCheck_nulled_acceptableValues() {
        final String expectedLog = expectedLogFromArgs(SOME_STRING, INT_VALUE, null, false);
        final int expectedLogId = expectedLogIdFromLog(expectedLog);

        LogUtil.logFailedIcLidCheck(SOME_STRING, INT_VALUE, null, false);

        PowerMockito.verifyStatic(MLog.class);
        MLog.i(AppManagerInstallerLog.FUNC_ID, expectedLogId, expectedLog);
    }

    @Test
    public void REF_30222_UT_006_logFailedIcLidCheck_nulled_name_nulled_actualValue() {
        final String expectedLog = expectedLogFromArgs(null, null, SET_OF_NUMBERS, false);
        final int expectedLogId = expectedLogIdFromLog(expectedLog);

        LogUtil.logFailedIcLidCheck(null, null, SET_OF_NUMBERS, false);

        PowerMockito.verifyStatic(MLog.class);
        MLog.i(AppManagerInstallerLog.FUNC_ID, expectedLogId, expectedLog);
    }

    @Test
    public void REF_30222_UT_007_logFailedIcLidCheck_nulled_actualValue_nulled_acceptableValues() {
        final String expectedLog = expectedLogFromArgs(null, INT_VALUE, null, false);
        final int expectedLogId = expectedLogIdFromLog(expectedLog);

        LogUtil.logFailedIcLidCheck(null, INT_VALUE, null, false);

        PowerMockito.verifyStatic(MLog.class);
        MLog.i(AppManagerInstallerLog.FUNC_ID, expectedLogId, expectedLog);
    }

    @Test
    public void REF_30222_UT_008_logFailedIcLidCheck_empty_name() {
        final String expectedLog =
                expectedLogFromArgs(EMPTY_STRING, INT_VALUE, SET_OF_NUMBERS, false);
        final int expectedLogId = expectedLogIdFromLog(expectedLog);

        LogUtil.logFailedIcLidCheck(EMPTY_STRING, INT_VALUE, SET_OF_NUMBERS, false);

        PowerMockito.verifyStatic(MLog.class);
        MLog.i(AppManagerInstallerLog.FUNC_ID, expectedLogId, expectedLog);
    }

    @Test
    public void REF_30222_UT_009_logFailedIcLidCheck_empty_acceptableValues() {
        final String expectedLog =
                expectedLogFromArgs(SOME_STRING, INT_VALUE, EMPTY_SET_OF_NUMBERS, false);
        final int expectedLogId = expectedLogIdFromLog(expectedLog);

        LogUtil.logFailedIcLidCheck(SOME_STRING, INT_VALUE, EMPTY_SET_OF_NUMBERS, false);

        PowerMockito.verifyStatic(MLog.class);
        MLog.i(AppManagerInstallerLog.FUNC_ID, expectedLogId, expectedLog);
    }

    @Test
    public void REF_30222_UT_010_logFailedIcLidCheck_empty_name_empty_acceptableValues() {
        final String expectedLog =
                expectedLogFromArgs(EMPTY_STRING, INT_VALUE, EMPTY_SET_OF_NUMBERS, false);
        final int expectedLogId = expectedLogIdFromLog(expectedLog);

        LogUtil.logFailedIcLidCheck(EMPTY_STRING, INT_VALUE, EMPTY_SET_OF_NUMBERS, false);

        PowerMockito.verifyStatic(MLog.class);
        MLog.i(AppManagerInstallerLog.FUNC_ID, expectedLogId, expectedLog);
    }

    @Test
    public void REF_30222_UT_011_logFailedIcLidCheck_all_non_primitive_args_are_null() {
        final String expectedLog = expectedLogFromArgs(null, null, null, false);
        final int expectedLogId = expectedLogIdFromLog(expectedLog);

        LogUtil.logFailedIcLidCheck(null, null, null, false);

        PowerMockito.verifyStatic(MLog.class);
        MLog.i(AppManagerInstallerLog.FUNC_ID, expectedLogId, expectedLog);
    }

    @Test
    public void REF_30222_UT_012_logFailedIcLidCheck_inverted() {
        final String expectedLog = expectedLogFromArgs(SOME_STRING, INT_VALUE, SET_OF_NUMBERS, true);
        final int expectedLogId = expectedLogIdFromLog(expectedLog);

        LogUtil.logFailedIcLidCheck(SOME_STRING, INT_VALUE, SET_OF_NUMBERS, true);

        PowerMockito.verifyStatic(MLog.class);
        MLog.i(AppManagerInstallerLog.FUNC_ID, expectedLogId, expectedLog);
    }

    @Test
    public void REF_30222_UT_013_logFailedIcLidCheck_not_inverted() {
        final String expectedLog = expectedLogFromArgs(SOME_STRING, INT_VALUE, SET_OF_NUMBERS, false);
        final int expectedLogId = expectedLogIdFromLog(expectedLog);

        LogUtil.logFailedIcLidCheck(SOME_STRING, INT_VALUE, SET_OF_NUMBERS, false);

        PowerMockito.verifyStatic(MLog.class);
        MLog.i(AppManagerInstallerLog.FUNC_ID, expectedLogId, expectedLog);
    }

    @Test
    public void REF_30222_UT_014_logFailedIcLidCheck_less_than_32_chars() {
        testLogFailedIcLidCheck(EMPTY_STRING, LOG_ID_IC_FAILED_LID_32);
    }

    @Test
    public void REF_30222_UT_015_logFailedIcLidCheck_equals_to_32_chars() {
        testLogFailedIcLidCheck(stringOfUnits(TAG_SIZE_32_CHARS - DEF_FORMAT_PART_LENGTH),
                LOG_ID_IC_FAILED_LID_32);
    }

    @Test
    public void REF_30222_UT_016_logFailedIcLidCheck_less_than_64_chars() {
        testLogFailedIcLidCheck(stringOfUnits(TAG_SIZE_32_CHARS), LOG_ID_IC_FAILED_LID_64);
    }

    @Test
    public void REF_30222_UT_017_logFailedIcLidCheck_equals_to_64_chars() {
        testLogFailedIcLidCheck(stringOfUnits(TAG_SIZE_64_CHARS - DEF_FORMAT_PART_LENGTH),
                LOG_ID_IC_FAILED_LID_64);
    }

    @Test
    public void REF_30222_UT_018_logFailedIcLidCheck_less_than_128_chars() {
        testLogFailedIcLidCheck(stringOfUnits(TAG_SIZE_64_CHARS), LOG_ID_IC_FAILED_LID_128);
    }

    @Test
    public void REF_30222_UT_019_logFailedIcLidCheck_equals_to_128_chars() {
        testLogFailedIcLidCheck(stringOfUnits(TAG_SIZE_128_CHARS - DEF_FORMAT_PART_LENGTH),
                LOG_ID_IC_FAILED_LID_128);
    }

    @Test
    public void REF_30222_UT_020_logFailedIcLidCheck_less_than_256_chars() {
        testLogFailedIcLidCheck(stringOfUnits(TAG_SIZE_128_CHARS), LOG_ID_IC_FAILED_LID_256);
    }

    @Test
    public void REF_30222_UT_021_logFailedIcLidCheck_equals_to_256_chars() {
        testLogFailedIcLidCheck(stringOfUnits(TAG_SIZE_256_CHARS - DEF_FORMAT_PART_LENGTH),
                LOG_ID_IC_FAILED_LID_256);
    }

    @Test
    public void REF_30222_UT_022_logFailedIcLidCheck_less_than_512_chars() {
        testLogFailedIcLidCheck(stringOfUnits(TAG_SIZE_256_CHARS), LOG_ID_IC_FAILED_LID_512);
    }

    @Test
    public void REF_30222_UT_023_logFailedIcLidCheck_equals_to_512_chars() {
        testLogFailedIcLidCheck(stringOfUnits(TAG_SIZE_512_CHARS - DEF_FORMAT_PART_LENGTH),
                LOG_ID_IC_FAILED_LID_512);
    }

    @Test
    public void REF_30222_UT_024_logFailedIcLidCheck_more_than_512_chars() {
        testLogFailedIcLidCheck(stringOfUnits(TAG_SIZE_512_CHARS * 2), LOG_ID_IC_FAILED_LID_512);
    }

    @Test
    public void REF_30222_UT_025_logLongString_one_log() {
        final String log = stringOfUnits(CHUNK_SIZE);

        LogUtil.logLongString(FUNC_ID, LOG_ID, CHUNK_SIZE, log);

        PowerMockito.verifyStatic(MLog.class);
        MLog.i(FUNC_ID, LOG_ID, log);
    }

    @Test
    public void REF_30222_UT_026_logLongString_several_logs() {
        final int logsCount = 3;
        final String log = stringOfUnits(CHUNK_SIZE * logsCount);

        LogUtil.logLongString(FUNC_ID, LOG_ID, CHUNK_SIZE, log);

        PowerMockito.verifyStatic(MLog.class, times(logsCount));
        MLog.i(FUNC_ID, LOG_ID, log.substring(0, CHUNK_SIZE));
    }

    @Test
    public void REF_30222_UT_027_logLongString_one_and_a_half_chunk() {
        final String log = stringOfUnits(CHUNK_SIZE + CHUNK_SIZE / 2);

        LogUtil.logLongString(FUNC_ID, LOG_ID, CHUNK_SIZE, log);

        PowerMockito.verifyStatic(MLog.class);
        MLog.i(FUNC_ID, LOG_ID, log.substring(0, CHUNK_SIZE));
        PowerMockito.verifyStatic(MLog.class);
        MLog.i(FUNC_ID, LOG_ID, log.substring(0, CHUNK_SIZE / 2));
    }

    @Test
    public void REF_30222_UT_028_logLongString_negative_func_id() {
        LogUtil.logLongString(FUNC_ID_NEGATIVE, LOG_ID, CHUNK_SIZE, SOME_STRING);

        PowerMockito.verifyStatic(MLog.class);
        MLog.i(FUNC_ID_NEGATIVE, LOG_ID, SOME_STRING);
    }

    @Test
    public void REF_30222_UT_029_logLongString_zero_func_id() {
        LogUtil.logLongString(FUNC_ID_ZERO, LOG_ID, CHUNK_SIZE, SOME_STRING);

        PowerMockito.verifyStatic(MLog.class);
        MLog.i(FUNC_ID_ZERO, LOG_ID, SOME_STRING);
    }

    @Test
    public void REF_30222_UT_030_logLongString_negative_log_id() {
        LogUtil.logLongString(FUNC_ID, LOG_ID_NEGATIVE, CHUNK_SIZE, SOME_STRING);

        PowerMockito.verifyStatic(MLog.class);
        MLog.i(FUNC_ID, LOG_ID_NEGATIVE, SOME_STRING);
    }

    @Test
    public void REF_30222_UT_031_logLongString_zero_log_id() {
        LogUtil.logLongString(FUNC_ID, LOG_ID_ZERO, CHUNK_SIZE, SOME_STRING);

        PowerMockito.verifyStatic(MLog.class);
        MLog.i(FUNC_ID, LOG_ID_ZERO, SOME_STRING);
    }

    @Test
    public void REF_30222_UT_032_logLongString_empty_string() {
        LogUtil.logLongString(FUNC_ID, LOG_ID, CHUNK_SIZE, EMPTY_STRING);

        PowerMockito.verifyStatic(MLog.class, never());
        MLog.i(anyInt(), anyInt(), any());
    }

    @Test
    public void REF_30222_UT_033_logLongString_string_length_is_less_than_chunk_size() {
        final String log = stringOfUnits(CHUNK_SIZE);

        LogUtil.logLongString(FUNC_ID, LOG_ID, CHUNK_SIZE * 2, log);

        PowerMockito.verifyStatic(MLog.class);
        MLog.i(FUNC_ID, LOG_ID, log);
    }

    @Test
    public void REF_30222_UT_034_constructor() {
        assertNotNull(new LogUtil());
    }

    @Test
    public void REF_30222_UT_035_logLongString_zero_chunk_size() {
        LogUtil.logLongString(FUNC_ID, LOG_ID, 0, SOME_STRING);

        PowerMockito.verifyStatic(MLog.class, never());
        MLog.i(FUNC_ID, LOG_ID, SOME_STRING);
    }

    @Test
    public void REF_30222_UT_036_logLongString_negative_chunk_size() {
        LogUtil.logLongString(FUNC_ID, LOG_ID, -7, SOME_STRING);

        PowerMockito.verifyStatic(MLog.class, never());
        MLog.i(FUNC_ID, LOG_ID, SOME_STRING);
    }

    private void testLogFailedIcLidCheck(String name, int expectedLogId) {
        final String expectedLog = expectedLogFromArgs(name, null, null, false);

        LogUtil.logFailedIcLidCheck(name, null, null, false);

        PowerMockito.verifyStatic(MLog.class);
        MLog.i(AppManagerInstallerLog.FUNC_ID, expectedLogId, expectedLog);
    }

    private int expectedLogIdFromLog(String logString) {
        int logId;
        int argumentLength = logString.length();
        if (argumentLength <= TAG_SIZE_32_CHARS) {
            logId = LOG_ID_IC_FAILED_LID_32;
        } else if (argumentLength <= TAG_SIZE_64_CHARS) {
            logId = LOG_ID_IC_FAILED_LID_64;
        } else if (argumentLength <= TAG_SIZE_128_CHARS) {
            logId = LOG_ID_IC_FAILED_LID_128;
        } else if (argumentLength <= TAG_SIZE_256_CHARS) {
            logId = LOG_ID_IC_FAILED_LID_256;
        } else {
            logId = LOG_ID_IC_FAILED_LID_512;
        }

        return logId;
    }

    private String expectedLogFromArgs(String name, Number actualValue,
            Set<Number> acceptableValues, boolean isInverted) {
        return (isInverted ? "!" + DELIMITER_COLON : "") +
                name + DELIMITER_COLON +
                actualValue + DELIMITER_COLON +
                acceptableValues;
    }

    private String stringOfUnits(int unitsCount) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < unitsCount; ++i) {
            sb.append("1");
        }
        return sb.toString();
    }

}
