/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice.appmanagerdrm;

import static com.fca.uconnectservice.appmanagerdrm.DRMProperties.JSON_ACCOUNTDN;
import static com.fca.uconnectservice.appmanagerdrm.DRMProperties.JSON_APPIDENTIFIER;
import static com.fca.uconnectservice.appmanagerdrm.DRMProperties.JSON_APPLAUNCHERMASK;
import static com.fca.uconnectservice.appmanagerdrm.DRMProperties.JSON_APPSTARTSEQUENCE;
import static com.fca.uconnectservice.appmanagerdrm.DRMProperties.JSON_CONTENTID;
import static com.fca.uconnectservice.appmanagerdrm.DRMProperties.JSON_EMAILID;
import static com.fca.uconnectservice.appmanagerdrm.DRMProperties.JSON_EXPIRYTIMESPAN;
import static com.fca.uconnectservice.appmanagerdrm.DRMProperties.JSON_EXPIRYTIMESPAN_BEGIN;
import static com.fca.uconnectservice.appmanagerdrm.DRMProperties.JSON_EXPIRYTIMESPAN_END;
import static com.fca.uconnectservice.appmanagerdrm.DRMProperties.JSON_EXPIRYTS;
import static com.fca.uconnectservice.appmanagerdrm.DRMProperties.JSON_FEATUREMASK;
import static com.fca.uconnectservice.appmanagerdrm.DRMProperties.JSON_FILECHECKSUM;
import static com.fca.uconnectservice.appmanagerdrm.DRMProperties.JSON_FILELENGTH;
import static com.fca.uconnectservice.appmanagerdrm.DRMProperties.JSON_FILENAME;
import static com.fca.uconnectservice.appmanagerdrm.DRMProperties.JSON_INSTALLERTYPE;
import static com.fca.uconnectservice.appmanagerdrm.DRMProperties.JSON_STAGE;
import static com.fca.uconnectservice.appmanagerdrm.DRMProperties.JSON_VERSION;
import static com.fca.uconnectservice.log.AppManagerDrmLog.FUNC_ID;
import static com.fca.uconnectservice.log.AppManagerDrmLog.LOG_ID_DRMPROPS_PARSED;
import static com.fca.uconnectservice.log.AppManagerDrmLog.LOG_ID_EXCEPTION_JSON;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import com.fca.uconnectservice.appmanagerdrm.DRMProperties.GrantInfo;
import com.fca.uconnectservice.appmanagerdrm.DrmPropertiesBuilder.AppType;
import com.fca.uconnectservice.appmanagerdrm.DrmPropertiesBuilder.AppsDrm;
import com.fca.uconnectservice.appmanagerdrm.DrmPropertiesBuilder.FirmwareVersion;
import com.fca.uconnectservice.appmanagerdrm.DrmPropertiesBuilder.GrantListEntry;
import com.fca.uconnectservice.appmanagerdrm.DrmPropertiesBuilder.Registration;
import com.fca.uconnectservice.appmanagerdrm.DrmPropertiesBuilder.RegistrationExempt;
import com.fca.uconnectservice.appmanagerdrm.DrmPropertiesBuilder.RstExempt;
import com.fca.uconnectservice.log.LogUtil;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.lib.utillib.log.json.JSONLogger;

import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

import java.io.IOException;
import java.io.StringReader;
import java.util.Iterator;
import java.util.Properties;

@PrepareForTest({
        DRMProperties.class,
        JSONLogger.class,
        JSONObject.class,
        LogUtil.class,
        MLog.class})
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
@RunWith(PowerMockRunner.class)
public final class DRMPropertiesTest {

    private static final String STRING_VALUE = "STRING_VALUE";

    private static final String RST_EXEMPT_APP_ID = "RST_EXEMPT_APP_ID";

    private static final String OTHER_RST_EXEMPT_APP_ID = "OTHER_RST_EXEMPT_APP_ID";

    private static final String REG_EXEMPT_APP_ID = "REG_EXEMPT_APP_ID";

    private static final String OTHER_REG_EXEMPT_APP_ID = "OTHER_REG_EXEMPT_APP_ID";

    private static final String MALFORMED_RAW_PROPERTIES = "MALFORMED_RAW_PROPERTIES";

    private static final String EMPTY_STRING = "";

    private static final String VALID_APP_TYPE_VALUE = "DRM";

    private static final String FIRST_APP_IDENTIFIER = "FIRST_APP_IDENTIFIER";

    private static final String SECOND_APP_IDENTIFIER = "SECOND_APP_IDENTIFIER";

    private static final int APP_START_SEQUENCE_FIRST = 1;

    private static final int APP_START_SEQUENCE_SECOND = 0;

    private static final long APP_START_SEQUENCE_UNSUPPORTED = 7;

    private static final long LONG_VALUE = 32503611600000L;

    private static final int VALID_GRANT_LIST_ITEMS_COUNT = 2;

    private static final String STAGE_VALUE = "STAGE_VALUE";

    private static final String FILE_NAME_VALUE = "FILE_NAME_VALUE";

    private static final String VERSION_VALUE = "VERSION_VALUE";

    private static final String CHECK_SUM_VALUE = "CHECK_SUM_VALUE";

    private static final String INSTALLER_TYPE_VALUE = "INSTALLER_TYPE_VALUE";

    private static final String ACCOUNT_DN_VALUE = "ACCOUNT_DN_VALUE";

    private static final String EMAIL_ID_VALUE = "EMAIL_ID_VALUE";

    @Mock private JSONLogger mJsonLoggerMock;

    @Before
    public void before() throws Exception {
        mockStatic(MLog.class);
        mockStatic(LogUtil.class);

        whenNew(JSONLogger.class)
                .withArguments(FUNC_ID, LOG_ID_DRMPROPS_PARSED, LOG_ID_EXCEPTION_JSON)
                .thenReturn(mJsonLoggerMock);

        DRMProperties.clearStartSequence();
    }

    @Test
    public void REF_30693_UT_001_create_nulled_raw_properties() {
        assertNull(DRMProperties.create(null));
    }

    @Test
    public void REF_30693_UT_002_create_malformed_raw_properties() {
        assertNull(DRMProperties.create(MALFORMED_RAW_PROPERTIES));
    }

    @Test
    public void REF_30693_UT_003_create_empty_raw_properties() {
        assertNull(DRMProperties.create(EMPTY_STRING));
    }

    @Test
    public void REF_30693_UT_004_create_raw_properties_logged() {
        /*
         * It is vital to log drm.properties before parsing it to be able to investigate
         * possible issues.
         */
        DRMProperties.create(MALFORMED_RAW_PROPERTIES);
        DRMProperties.create(EMPTY_STRING);
        DRMProperties.create(validRawProperties());

        verifyStatic(LogUtil.class);
        LogUtil.logLongString(anyInt(), anyInt(), anyInt(), eq(MALFORMED_RAW_PROPERTIES));
        verifyStatic(LogUtil.class);
        LogUtil.logLongString(anyInt(), anyInt(), anyInt(), eq(EMPTY_STRING));
        verifyStatic(LogUtil.class);
        LogUtil.logLongString(anyInt(), anyInt(), anyInt(), eq(validRawProperties()));
    }

    @Test
    public void REF_30693_UT_005_create_ioException_on_properties_load() {
        setupPropertiesWithExceptionOnLoad(IOException.class);

        assertNull(DRMProperties.create(EMPTY_STRING));
    }

    @Test
    public void REF_30693_UT_006_create_illegalArgumentException_on_properties_load() {
        /*
         * According to the java.util.Properties#load(Reader), it can also throw
         * IllegalArgumentException. This exception is unchecked, but the source code
         * catches Throwable.
         */
        setupPropertiesWithExceptionOnLoad(IllegalArgumentException.class);

        assertNull(DRMProperties.create(EMPTY_STRING));
    }

    @Test
    public void REF_30693_UT_007_create_valid_raw_properties() {
        final DRMProperties props = DRMProperties.create(validRawProperties());

        // verify grant list
        final GrantListEntry firstEntry = validGrantListEntry();
        final GrantListEntry secondEntry = validSecondGrantListEntry();
        verifyGrantListEntry(firstEntry,
                props.appsDRMGrantInfo(firstEntry.getAppIdentifier().toString()));
        verifyGrantListEntry(secondEntry,
                props.appsDRMGrantInfo(secondEntry.getAppIdentifier().toString()));
        // verify start sequence
        assertEquals(VALID_GRANT_LIST_ITEMS_COUNT, props.launchingSequence().size());
        Iterator<String> sequenceIter = props.launchingSequence().iterator();
        assertEquals(FIRST_APP_IDENTIFIER, sequenceIter.next());
        assertEquals(SECOND_APP_IDENTIFIER, sequenceIter.next());
        // verify rst exempt
        assertEquals(VALID_GRANT_LIST_ITEMS_COUNT, props.rstExemptAppIdentifier().size());
        assertTrue(props.rstExemptAppIdentifier().contains(RST_EXEMPT_APP_ID));
        assertTrue(props.rstExemptAppIdentifier().contains(OTHER_RST_EXEMPT_APP_ID));
        // verify registration exempt
        assertEquals(VALID_GRANT_LIST_ITEMS_COUNT, props.registrationExemptAppIdentifier().size());
        assertTrue(props.registrationExemptAppIdentifier().contains(REG_EXEMPT_APP_ID));
        assertTrue(props.registrationExemptAppIdentifier().contains(OTHER_REG_EXEMPT_APP_ID));
        // verify registrationExemptToJsonString
        assertEquals(validRegistrationExempt().value(), props.registrationExemptToJsonString());
        // verify registration stage
        assertEquals(validRegistration().getStage(), props.registrationStage());
    }

    @Test
    public void REF_30693_UT_008_create_grantInfo_no_appIdentifier() {
        final DrmPropertiesBuilder builder = validPropertiesBuilder();
        builder.getFirstMatchingEntry(AppsDrm.class)
                .emptyGrantList().addGrantListEntry(validGrantListEntry().removeAppIdentifier());

        assertNull(DRMProperties.create(builder.build()));
    }

    @Test
    public void REF_30693_UT_009_create_grantInfo_no_appLauncherMask() {
        final DrmPropertiesBuilder builder = validPropertiesBuilder();
        builder.getFirstMatchingEntry(AppsDrm.class)
                .emptyGrantList().addGrantListEntry(validGrantListEntry().removeAppLauncherMask());

        final DRMProperties properties = DRMProperties.create(builder.build());

        final long defaultAppLauncherMask = 0;
        assertEquals(defaultAppLauncherMask,
                properties.appsDRMGrantInfo(FIRST_APP_IDENTIFIER).appLauncherMask);
    }

    @Test
    public void REF_30693_UT_010_create_grantInfo_no_installerType() {
        final DrmPropertiesBuilder builder = validPropertiesBuilder();
        builder.getFirstMatchingEntry(AppsDrm.class)
                .emptyGrantList().addGrantListEntry(validGrantListEntry().removeInstallerType());

        final DRMProperties props = DRMProperties.create(builder.build());

        final String defaultInstallerType = null;
        assertEquals(defaultInstallerType,
                props.appsDRMGrantInfo(FIRST_APP_IDENTIFIER).installerType);
    }

    @Test
    public void REF_30693_UT_011_create_grantInfo_no_contentId() {
        final DrmPropertiesBuilder builder = validPropertiesBuilder();
        builder.getFirstMatchingEntry(AppsDrm.class)
                .emptyGrantList().addGrantListEntry(validGrantListEntry().removeContentId());

        final DRMProperties props = DRMProperties.create(builder.build());

        final long defaultContentId = 0;
        assertEquals(defaultContentId, props.appsDRMGrantInfo(FIRST_APP_IDENTIFIER).contentID);
    }

    @Test
    public void REF_30693_UT_012_create_grantInfo_no_accountDn() {
        final DrmPropertiesBuilder builder = validPropertiesBuilder();
        builder.getFirstMatchingEntry(AppsDrm.class)
                .emptyGrantList().addGrantListEntry(validGrantListEntry().removeAccountDn());

        final DRMProperties props = DRMProperties.create(builder.build());

        final String defaultAccountDn = null;
        assertEquals(defaultAccountDn, props.appsDRMGrantInfo(FIRST_APP_IDENTIFIER).accountDN);
    }

    @Test
    public void REF_30693_UT_013_create_grantInfo_no_expiryTs() {
        final DrmPropertiesBuilder builder = validPropertiesBuilder();
        builder.getFirstMatchingEntry(AppsDrm.class)
                .emptyGrantList().addGrantListEntry(validGrantListEntry().removeExpiryTs());

        final DRMProperties props = DRMProperties.create(builder.build());

        final long defaultExpiryTs = 0;
        assertEquals(defaultExpiryTs, props.appsDRMGrantInfo(FIRST_APP_IDENTIFIER).expiryTS);
    }

    @Test
    public void REF_30693_UT_014_create_grantInfo_no_fileLength() {
        final DrmPropertiesBuilder builder = validPropertiesBuilder();
        builder.getFirstMatchingEntry(AppsDrm.class)
                .emptyGrantList().addGrantListEntry(validGrantListEntry().removeFileLength());

        final DRMProperties props = DRMProperties.create(builder.build());

        final long defaultFileLength = 0;
        assertEquals(defaultFileLength, props.appsDRMGrantInfo(FIRST_APP_IDENTIFIER).fileLength);
    }

    @Test
    public void REF_30693_UT_015_create_grantInfo_no_fileCheckSum() {
        final DrmPropertiesBuilder builder = validPropertiesBuilder();
        builder.getFirstMatchingEntry(AppsDrm.class)
                .emptyGrantList().addGrantListEntry(validGrantListEntry().removeFileChecksum());

        final DRMProperties props = DRMProperties.create(builder.build());

        final String defaultFileCheckSum = null;
        assertEquals(defaultFileCheckSum,
                props.appsDRMGrantInfo(FIRST_APP_IDENTIFIER).fileChecksum);
    }

    @Test
    public void REF_30693_UT_016_create_grantInfo_no_emailId() {
        final DrmPropertiesBuilder builder = validPropertiesBuilder();
        builder.getFirstMatchingEntry(AppsDrm.class)
                .emptyGrantList().addGrantListEntry(validGrantListEntry().removeEmailID());

        final DRMProperties props = DRMProperties.create(builder.build());

        final String defaultEmailId = null;
        assertEquals(defaultEmailId, props.appsDRMGrantInfo(FIRST_APP_IDENTIFIER).emailID);
    }

    @Test
    public void REF_30693_UT_017_create_grantInfo_no_featureMask() {
        final DrmPropertiesBuilder builder = validPropertiesBuilder();
        builder.getFirstMatchingEntry(AppsDrm.class)
                .emptyGrantList().addGrantListEntry(validGrantListEntry().removeFeatureMask());

        final DRMProperties props = DRMProperties.create(builder.build());

        final long defaultFeatureMask = Long.MAX_VALUE;
        assertEquals(defaultFeatureMask, props.appsDRMGrantInfo(FIRST_APP_IDENTIFIER).featureMask);
    }

    @Test
    public void REF_30693_UT_018_create_grantInfo_no_expiryTimeSpan() {
        final DrmPropertiesBuilder builder = validPropertiesBuilder();
        builder.getFirstMatchingEntry(AppsDrm.class)
                .emptyGrantList().addGrantListEntry(validGrantListEntry().removeExpiryTimeSpan());

        final DRMProperties props = DRMProperties.create(builder.build());

        final long defaultTimeSpans = 0;
        assertEquals(defaultTimeSpans,
                props.appsDRMGrantInfo(FIRST_APP_IDENTIFIER).expiryTimeSpanBegin);
        assertEquals(defaultTimeSpans,
                props.appsDRMGrantInfo(FIRST_APP_IDENTIFIER).expiryTimeSpanEnd);
    }

    @Test
    public void REF_30693_UT_019_create_grantInfo_no_expiryTimeSpanBegin() {
        final DrmPropertiesBuilder builder = validPropertiesBuilder();
        builder.getFirstMatchingEntry(AppsDrm.class).emptyGrantList()
                .addGrantListEntry(validGrantListEntry().removeExpiryTimeSpanBegin());

        final DRMProperties props = DRMProperties.create(builder.build());

        final long defaultTimeSpanBegin = 0;
        assertEquals(defaultTimeSpanBegin,
                props.appsDRMGrantInfo(FIRST_APP_IDENTIFIER).expiryTimeSpanBegin);
        assertEquals(LONG_VALUE, props.appsDRMGrantInfo(FIRST_APP_IDENTIFIER).expiryTimeSpanEnd);
    }

    @Test
    public void REF_30693_UT_020_create_grantInfo_no_expiryTimeSpanEnd() {
        final DrmPropertiesBuilder builder = validPropertiesBuilder();
        builder.getFirstMatchingEntry(AppsDrm.class).emptyGrantList()
                .addGrantListEntry(validGrantListEntry().removeExpiryTimeSpanEnd());

        final DRMProperties props = DRMProperties.create(builder.build());

        final long defaultTimeSpanEnd = 0;
        assertEquals(LONG_VALUE, props.appsDRMGrantInfo(FIRST_APP_IDENTIFIER).expiryTimeSpanBegin);
        assertEquals(defaultTimeSpanEnd,
                props.appsDRMGrantInfo(FIRST_APP_IDENTIFIER).expiryTimeSpanEnd);
    }

    @Test
    public void REF_30693_UT_021_create_grantInfo_no_fileName() {
        final DrmPropertiesBuilder builder = validPropertiesBuilder();
        builder.getFirstMatchingEntry(AppsDrm.class).emptyGrantList()
                .addGrantListEntry(validGrantListEntry().removeFileName());

        final DRMProperties props = DRMProperties.create(builder.build());

        final String defaultFileName = null;
        assertEquals(defaultFileName, props.appsDRMGrantInfo(FIRST_APP_IDENTIFIER).fileName);
    }

    @Test
    public void REF_30693_UT_022_create_grantInfo_no_version() {
        final DrmPropertiesBuilder builder = validPropertiesBuilder();
        builder.getFirstMatchingEntry(AppsDrm.class).emptyGrantList()
                .addGrantListEntry(validGrantListEntry().removeVersion());

        final DRMProperties props = DRMProperties.create(builder.build());

        final String defaultVersion = null;
        assertEquals(defaultVersion, props.appsDRMGrantInfo(FIRST_APP_IDENTIFIER).version);
    }

    @Test
    public void REF_30693_UT_023_create_grantInfo_no_appStartSequence() {
        final DrmPropertiesBuilder builder = validPropertiesBuilder();
        builder.getFirstMatchingEntry(AppsDrm.class).emptyGrantList()
                .addGrantListEntry(validGrantListEntry().removeAppStartSequence());

        final DRMProperties props = DRMProperties.create(builder.build());

        final int defaultAppStartSequence = 0;
        assertEquals(defaultAppStartSequence,
                props.appsDRMGrantInfo(FIRST_APP_IDENTIFIER).appStartSequence);
    }

    @Test
    public void REF_30693_UT_024_create_check_startSequence() {
        final DRMProperties props = DRMProperties.create(validRawProperties());

        Iterator<String> sequenceIterator = props.launchingSequence().iterator();

        assertEquals(FIRST_APP_IDENTIFIER, sequenceIterator.next());
        assertEquals(SECOND_APP_IDENTIFIER, sequenceIterator.next());
    }

    @Test
    public void REF_30693_UT_025_clear_startSequence() {
        final DRMProperties props = DRMProperties.create(validRawProperties());

        final Iterator<String> sequenceIterator = props.launchingSequence().iterator();

        assertEquals(FIRST_APP_IDENTIFIER, sequenceIterator.next());
        assertEquals(SECOND_APP_IDENTIFIER, sequenceIterator.next());

        DRMProperties.clearStartSequence();

        assertTrue(props.launchingSequence().isEmpty());
    }

    @Test
    public void REF_30693_UT_026_create_startSequence_already_contains_apps() {
        final DrmPropertiesBuilder builder = validPropertiesBuilder();
        builder.getFirstMatchingEntry(AppsDrm.class)
                .emptyGrantList().addGrantListEntry(validGrantListEntry());

        Iterator<String> sequenceIterator =
                DRMProperties.create(builder.build()).launchingSequence().iterator();

        assertEquals(FIRST_APP_IDENTIFIER, sequenceIterator.next());
        assertFalse(sequenceIterator.hasNext());

        builder.getFirstMatchingEntry(AppsDrm.class).addGrantListEntry(validSecondGrantListEntry());

        sequenceIterator =
                DRMProperties.create(builder.build()).launchingSequence().iterator();

        assertEquals(FIRST_APP_IDENTIFIER, sequenceIterator.next());
        assertEquals(SECOND_APP_IDENTIFIER, sequenceIterator.next());
        assertFalse(sequenceIterator.hasNext());

        sequenceIterator =
                DRMProperties.create(builder.build()).launchingSequence().iterator();

        assertEquals(FIRST_APP_IDENTIFIER, sequenceIterator.next());
        assertEquals(SECOND_APP_IDENTIFIER, sequenceIterator.next());
        assertFalse(sequenceIterator.hasNext());
    }

    @Test
    public void REF_30693_UT_027_create_startSequence_unsupported_value() {
        final DrmPropertiesBuilder builder = validPropertiesBuilder();
        builder.getFirstMatchingEntry(AppsDrm.class).emptyGrantList()
                .addGrantListEntry(validGrantListEntry()
                        .setAppStartSequence(APP_START_SEQUENCE_UNSUPPORTED));

        final DRMProperties properties = DRMProperties.create(builder.build());

        assertTrue(properties.launchingSequence().isEmpty());
    }

    @Test
    public void REF_30693_UT_028_create_no_registrationStage_property() {
        final String rawProps = validPropertiesBuilder()
                .removeFirstMatchingEntry(Registration.class).build();

        assertNull(DRMProperties.create(rawProps));
    }

    @Test
    public void REF_30693_UT_029_create_no_registrationStage_json() {
        final DrmPropertiesBuilder builder = validPropertiesBuilder();
        builder.getFirstMatchingEntry(Registration.class).setStage(JSONObject.NULL);

        final DRMProperties props = DRMProperties.create(builder.build());

        assertNull(props.registrationStage());
    }

    @Test
    public void REF_30693_UT_030_create_no_registrationExempt_property() {
        final String rawProps = validPropertiesBuilder()
                .removeFirstMatchingEntry(RegistrationExempt.class).build();

        assertNull(DRMProperties.create(rawProps));
    }

    @Test
    public void REF_30693_UT_031_create_no_registrationExempt_json() {
        final DrmPropertiesBuilder builder = validPropertiesBuilder();
        builder.getFirstMatchingEntry(RegistrationExempt.class)
                .setAppIdentifierList(JSONObject.NULL);

        assertNull(DRMProperties.create(builder.build()));
    }

    @Test
    public void REF_30693_UT_032_create_registrationExempt_not_an_array() {
        final DrmPropertiesBuilder builder = validPropertiesBuilder();
        builder.getFirstMatchingEntry(RegistrationExempt.class).setAppIdentifierList(STRING_VALUE);

        assertNull(DRMProperties.create(builder.build()));
    }

    @Test
    public void REF_30693_UT_033_create_registrationExempt_empty_array() {
        final DrmPropertiesBuilder builder = validPropertiesBuilder();
        builder.getFirstMatchingEntry(RegistrationExempt.class).emptyList();

        final DRMProperties props = DRMProperties.create(builder.build());

        assertTrue(props.registrationExemptAppIdentifier().isEmpty());
    }

    @Test
    public void REF_30693_UT_034_create_no_rstExempt_property() {
        final String rawProps =
                validPropertiesBuilder().removeFirstMatchingEntry(RstExempt.class).build();

        final DRMProperties props = DRMProperties.create(rawProps);

        assertTrue(props.rstExemptAppIdentifier().isEmpty());
    }

    @Test
    public void REF_30693_UT_035_create_no_rstExempt_json() {
        final DrmPropertiesBuilder builder = validPropertiesBuilder();
        builder.getFirstMatchingEntry(RstExempt.class).setAppIdentifierList(JSONObject.NULL);

        final DRMProperties props = DRMProperties.create(builder.build());

        assertTrue(props.rstExemptAppIdentifier().isEmpty());
    }

    @Test
    public void REF_30693_UT_036_create_rstExempt_not_an_array() {
        final DrmPropertiesBuilder builder = validPropertiesBuilder();
        builder.getFirstMatchingEntry(RstExempt.class).setAppIdentifierList(STRING_VALUE);

        assertNull(DRMProperties.create(builder.build()));
    }

    @Test
    public void REF_30693_UT_037_create_rstExempt_empty_array() {
        final DrmPropertiesBuilder builder = validPropertiesBuilder();
        builder.getFirstMatchingEntry(RstExempt.class).emptyList();

        final DRMProperties props = DRMProperties.create(builder.build());

        assertTrue(props.rstExemptAppIdentifier().isEmpty());
    }

    @Test
    public void REF_30693_UT_038_registrationToJsonString() throws JSONException {
        final DRMProperties props = DRMProperties.create(validRawProperties());

        final String expected = new JSONObject()
                .put(JSON_STAGE, (String) validRegistration().getStage())
                .toString();
        assertEquals(expected, props.registrationToJsonString());
    }

    @Test
    public void REF_30693_UT_039_registrationToJsonString_nulled_stage() {
        final DrmPropertiesBuilder builder = validPropertiesBuilder();
        builder.getFirstMatchingEntry(Registration.class).setStage(JSONObject.NULL);

        final DRMProperties props = DRMProperties.create(builder.build());

        assertEquals(new JSONObject().toString(), props.registrationToJsonString());
    }

    @Test
    public void REF_30693_UT_040_registrationToJsonString_jsonException() throws Exception {
        final DRMProperties props = DRMProperties.create(validRawProperties());

        when(mockJsonObject().put(eq(JSON_STAGE), any())).thenThrow(JSONException.class);

        assertNull(props.registrationToJsonString());
    }

    @Test
    public void REF_30693_UT_041_registrationExemptToJsonString_jsonException() throws Exception {
        final DRMProperties props = DRMProperties.create(validRawProperties());

        when(mockJsonObject().put(eq(JSON_APPIDENTIFIER), any())).thenThrow(JSONException.class);

        assertNull(props.registrationExemptToJsonString());
    }

    @Test
    public void REF_30693_UT_042_appsDRMGrantInfo_nulled_package_arg() {
        final DRMProperties props = DRMProperties.create(validRawProperties());

        assertNull(props.appsDRMGrantInfo(null));
    }

    @Test
    public void REF_30693_UT_043_appsDRMGrantInfo_empty_package_arg() {
        final DRMProperties props = DRMProperties.create(validRawProperties());

        assertNull(props.appsDRMGrantInfo(EMPTY_STRING));
    }

    @Test
    public void REF_30693_UT_044_appsDRMGrantInfo_no_such_appId() {
        final DRMProperties props = DRMProperties.create(validRawProperties());

        assertNull(props.appsDRMGrantInfo(STRING_VALUE));
    }

    @Test
    public void REF_30693_UT_045_toJsonString() throws JSONException {
        final DRMProperties props = DRMProperties.create(validRawProperties());

        verifyJsonGrantList(validGrantListEntry(),
                new JSONObject(props.appsDRMGrantInfo(FIRST_APP_IDENTIFIER).toJsonString()));
    }

    @Test
    public void REF_30693_UT_046_toJsonString_not_initialized_object() throws JSONException {
        final DRMProperties props = DRMProperties.create(rawDrmPropertiesWithNotInitGrantList());

        verifyNotInitializedJsonGrantList(
                new JSONObject(props.appsDRMGrantInfo(FIRST_APP_IDENTIFIER).toJsonString()));
    }

    @Test
    public void REF_30693_UT_047_toJsonString_jsonException() throws Exception {
        final DRMProperties props = DRMProperties.create(validRawProperties());

        when(mockJsonObject().put(any(), any())).thenThrow(JSONException.class);

        assertNull(props.appsDRMGrantInfo(FIRST_APP_IDENTIFIER).toJsonString());
    }

    private JSONObject mockJsonObject() throws Exception {
        JSONObject jsonMock = mock(JSONObject.class);
        whenNew(JSONObject.class).withAnyArguments().thenReturn(jsonMock);
        return jsonMock;
    }

    private void verifyNotInitializedJsonGrantList(JSONObject jsonGrantInfo) throws JSONException {
        assertEquals(FIRST_APP_IDENTIFIER, jsonGrantInfo.getString(JSON_APPIDENTIFIER));
        assertEquals(0, jsonGrantInfo.getLong(JSON_APPLAUNCHERMASK));
        assertTrue(jsonGrantInfo.isNull(JSON_INSTALLERTYPE));
        assertEquals(0, jsonGrantInfo.getLong(JSON_CONTENTID));
        assertTrue(jsonGrantInfo.isNull(JSON_ACCOUNTDN));
        assertTrue(jsonGrantInfo.isNull(JSON_EXPIRYTS));
        assertTrue(jsonGrantInfo.isNull(JSON_FILELENGTH));
        assertTrue(jsonGrantInfo.isNull(JSON_FILECHECKSUM));
        assertTrue(jsonGrantInfo.isNull(JSON_EMAILID));
        assertTrue(jsonGrantInfo.isNull(JSON_FEATUREMASK));
        JSONObject expiryTimeSpan = jsonGrantInfo.getJSONObject(JSON_EXPIRYTIMESPAN);
        assertTrue(expiryTimeSpan.isNull(JSON_EXPIRYTIMESPAN_BEGIN));
        assertTrue(expiryTimeSpan.isNull(JSON_EXPIRYTIMESPAN_END));
        assertTrue(jsonGrantInfo.isNull(JSON_FILENAME));
        assertTrue(jsonGrantInfo.isNull(JSON_VERSION));
        assertEquals("0", jsonGrantInfo.getString(JSON_APPSTARTSEQUENCE));
    }

    private String rawDrmPropertiesWithNotInitGrantList() {
        return new DrmPropertiesBuilder()
                .addEntry(validAppsDrm().emptyGrantList()
                        .addGrantListEntry(notInitGrantListEntry()))
                .addEntry(validAppType())
                .addEntry(validFirmwareVersion())
                .addEntry(validRegistration())
                .addEntry(validRegistrationExempt())
                .addEntry(validRstExempt())
                .build();
    }

    private void verifyGrantListEntry(GrantListEntry expected, GrantInfo actual) {
        assertEquals(expected.getAccountDN(), actual.accountDN);
        assertEquals(expected.getAppIdentifier(), actual.appIdentifier);
        assertEquals(expected.getAppLauncherMask(), actual.appLauncherMask);
        assertEquals(expected.getAppStartSequence(), actual.appStartSequence);
        assertEquals(expected.getContentId(), actual.contentID);
        assertEquals(expected.getEmailID(), actual.emailID);
        assertEquals(expected.getExpiryTs(), actual.expiryTS);
        assertEquals(expected.getExpiryTimeSpanBegin(), actual.expiryTimeSpanBegin);
        assertEquals(expected.getExpiryTimeSpanEnd(), actual.expiryTimeSpanEnd);
        assertEquals(expected.getFeatureMask(), actual.featureMask);
        assertEquals(expected.getFileChecksum(), actual.fileChecksum);
        assertEquals(expected.getFileLength(), actual.fileLength);
        assertEquals(expected.getFileName(), actual.fileName);
        assertEquals(expected.getInstallerType(), actual.installerType);
        assertEquals(expected.getVersion(), actual.version);
    }

    private void verifyJsonGrantList(GrantListEntry expected, JSONObject actual)
            throws JSONException {
        assertEquals(expected.getAccountDN(), actual.get(JSON_ACCOUNTDN));
        assertEquals(expected.getAppIdentifier(), actual.get(JSON_APPIDENTIFIER));
        assertEquals(expected.getAppLauncherMask(), actual.get(JSON_APPLAUNCHERMASK));
        assertEquals(String.valueOf(expected.getAppStartSequence()),
                actual.get(JSON_APPSTARTSEQUENCE));
        assertEquals(expected.getContentId(), actual.get(JSON_CONTENTID));
        assertEquals(expected.getEmailID(), actual.get(JSON_EMAILID));
        assertEquals(expected.getExpiryTs(), actual.get(JSON_EXPIRYTS));
        JSONObject expiryTimeSpan = actual.getJSONObject(JSON_EXPIRYTIMESPAN);
        assertEquals(expected.getExpiryTimeSpanBegin(),
                expiryTimeSpan.get(JSON_EXPIRYTIMESPAN_BEGIN));
        assertEquals(expected.getExpiryTimeSpanEnd(), expiryTimeSpan.get(JSON_EXPIRYTIMESPAN_END));
        assertEquals(expected.getFeatureMask(), actual.get(JSON_FEATUREMASK));
        assertEquals(expected.getFileChecksum(), actual.get(JSON_FILECHECKSUM));
        assertEquals(expected.getFileLength(), actual.get(JSON_FILELENGTH));
        assertEquals(expected.getFileName(), actual.get(JSON_FILENAME));
        assertEquals(expected.getInstallerType(), actual.get(JSON_INSTALLERTYPE));
        assertEquals(expected.getVersion(), actual.get(JSON_VERSION));
    }

    private Registration validRegistration() {
        return new Registration().setStage(STAGE_VALUE).setBasicRegExpiryTs(LONG_VALUE);
    }

    private FirmwareVersion validFirmwareVersion() {
        return new FirmwareVersion().setFirmwareVersion(LONG_VALUE);
    }

    private GrantListEntry validGrantListEntry() {
        return new GrantListEntry()
                .setFileName(FILE_NAME_VALUE)
                .setContentId(LONG_VALUE)
                .setVersion(VERSION_VALUE)
                .setAppIdentifier(FIRST_APP_IDENTIFIER)
                .setFileLength(LONG_VALUE)
                .setFileChecksum(CHECK_SUM_VALUE)
                .setAppLauncherMask(LONG_VALUE)
                .setInstallerType(INSTALLER_TYPE_VALUE)
                .setAccountDN(ACCOUNT_DN_VALUE)
                .setExpiryTs(LONG_VALUE)
                .setFeatureMask(LONG_VALUE)
                .setExpiryTimeSpanBegin(LONG_VALUE)
                .setExpiryTimeSpanEnd(LONG_VALUE)
                .setEmailID(EMAIL_ID_VALUE)
                .setAppStartSequence(APP_START_SEQUENCE_FIRST);
    }

    private GrantListEntry validSecondGrantListEntry() {
        return validGrantListEntry()
                .setAppIdentifier(SECOND_APP_IDENTIFIER)
                .setAppStartSequence(APP_START_SEQUENCE_SECOND);
    }

    private GrantListEntry notInitGrantListEntry() {
        return new GrantListEntry()
                .setFileName(JSONObject.NULL)
                .setContentId(JSONObject.NULL)
                .setVersion(JSONObject.NULL)
                .setAppIdentifier(FIRST_APP_IDENTIFIER)
                .setFileLength(JSONObject.NULL)
                .setFileChecksum(JSONObject.NULL)
                .setAppLauncherMask(JSONObject.NULL)
                .setInstallerType(JSONObject.NULL)
                .setAccountDN(JSONObject.NULL)
                .setExpiryTs(JSONObject.NULL)
                .setFeatureMask(JSONObject.NULL)
                .setExpiryTimeSpanBegin(JSONObject.NULL)
                .setExpiryTimeSpanEnd(JSONObject.NULL)
                .setEmailID(JSONObject.NULL)
                .setAppStartSequence(JSONObject.NULL);
    }

    private AppsDrm validAppsDrm() {
        return new AppsDrm()
                .addGrantListEntry(validGrantListEntry())
                .addGrantListEntry(validSecondGrantListEntry());
    }

    private RegistrationExempt validRegistrationExempt() {
        RegistrationExempt re = new RegistrationExempt();
        re.addAppIdentifier(REG_EXEMPT_APP_ID).addAppIdentifier(OTHER_REG_EXEMPT_APP_ID);
        return re;
    }

    private RstExempt validRstExempt() {
        RstExempt rst = new RstExempt();
        rst.addAppIdentifier(RST_EXEMPT_APP_ID).addAppIdentifier(OTHER_RST_EXEMPT_APP_ID);
        return rst;
    }

    private AppType validAppType() {
        return new AppType().setAppType(VALID_APP_TYPE_VALUE);
    }

    private String validRawProperties() {
        return validPropertiesBuilder().build();
    }

    private DrmPropertiesBuilder validPropertiesBuilder() {
        return new DrmPropertiesBuilder()
                .addEntry(validAppType())
                .addEntry(validAppsDrm())
                .addEntry(validFirmwareVersion())
                .addEntry(validRegistration())
                .addEntry(validRegistrationExempt())
                .addEntry(validRstExempt());
    }

    private void setupPropertiesWithExceptionOnLoad(Class<? extends Throwable> cls) {
        try {
            Properties propertiesMock = mock(Properties.class);
            doThrow(cls).when(propertiesMock).load(any(StringReader.class));
            whenNew(Properties.class).withNoArguments().thenReturn(propertiesMock);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

}
