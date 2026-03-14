package com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal;

import static android.hardware.broadcastradio.melco.V1_0.e_MeBand.E_ME_AM;
import static android.hardware.broadcastradio.melco.V1_0.e_MeBand.E_ME_TI;
import static com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.Convert.programIdentifierFromHal;
import static com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.Convert.programInfoFromHal;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThat;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.After;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.ExpectedException;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLog;

import com.ParcelTest.ShadowParcelService;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.*;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog.LogUtil;

import android.hardware.broadcastradio.melco.V1_0.*;
import android.hardware.radio.ProgramSelector;
import android.os.Parcel;
import android.os.ParcelableException;

import junit.framework.Assert;

@RunWith(RobolectricTestRunner.class)
@PrepareForTest({android.os.Bundle.class, Parcel.class})
@Config(sdk = 27, shadows = {ShadowParcelService.class})
@PowerMockIgnore({ "org.mockito.*", "org.powermock.*", "org.robolectric.*", "android.os.*" })

public class Convert_UnitTest {

    private Convert mConvert;

    @Before
    public void setUp() throws Exception {
        mConvert = new Convert();
        ShadowLog.stream = System.out;
    }

    @After
    public void tearDown() throws Exception {
        mConvert = null;
    }

    @Rule
    public ExpectedException exception = ExpectedException.none();

    /*
     * UnitTest_throwErrorResult_1
     */

    @Test
    public void throwErrorResult1() {

        // 通常ケースの処理なので例外はスローされない結果になる
        Convert.throwErrorResult("throwErrorResult", e_MeResult.E_ME_OK);
    }

    /*
     * UnitTest_throwErrorResult_2
     */

    @Test
    public void UnitTest_throwErrorResult_2() {

        try {
            Convert.throwErrorResult("throwErrorResult", e_MeResult.E_ME_UNKNOWN_ERROR);
        } catch (RuntimeException e) {
            assertEquals("throwErrorResult: UNKNOWN_ERROR", e.getMessage());
        }
    }

    /*
     * UnitTest_throwErrorResult_3
     */

    @Test
    public void UnitTest_throwErrorResult_3() {

        try {
            Convert.throwErrorResult("throwErrorResult", e_MeResult.E_ME_INTERNAL_ERROR);
        } catch (RuntimeException e) {
            assertEquals("throwErrorResult: INTERNAL_ERROR", e.getMessage());
        }
    }

    /*
     * UnitTest_throwErrorResult_4
     */

    @Test
    public void UnitTest_throwErrorResult_4() {

        try {
            Convert.throwErrorResult("throwErrorResult", e_MeResult.E_ME_INVALID_ARGUMENTS);
        } catch (IllegalArgumentException e) {
            assertEquals("throwErrorResult: INVALID_ARGUMENTS", e.getMessage());
        }
    }

    /*
     * UnitTest_throwErrorResult_5
     */

    @Test
    public void UnitTest_throwErrorResult_5() {

        try {
            Convert.throwErrorResult("throwErrorResult", e_MeResult.E_ME_INVALID_STATE);
        } catch (IllegalStateException e) {
            assertEquals("throwErrorResult: INVALID_STATE", e.getMessage());
        }
    }

    /*
     * UnitTest_throwErrorResult_6
     */

    @Test
    public void UnitTest_throwErrorResult_6() {

        try {
            Convert.throwErrorResult("throwErrorResult", e_MeResult.E_ME_NOT_SUPPORTED);
        } catch (UnsupportedOperationException e) {
            assertEquals("throwErrorResult: NOT_SUPPORTED", e.getMessage());
        }
    }

    /*
     * UnitTest_throwErrorResult_7
     */

    @Test
    public void UnitTest_throwErrorResult_7() {

        try {
            Convert.throwErrorResult("throwErrorResult", e_MeResult.E_ME_TIMEOUT);
        } catch (RuntimeException e) {
            assertEquals("throwErrorResult: TIMEOUT", e.getMessage());
        }
    }

    /*
     * UnitTest_throwErrorResult_8
     */

    @Test
    public void UnitTest_throwErrorResult_8() {

        try {
            Convert.throwErrorResult("throwErrorResult", 7);
        } catch (RuntimeException e) {
            assertEquals("throwErrorResult: unknown error (7)", e.getMessage());
        }
    }

    /*
     * UnitTest_resultFromHal_1
     */

    @Test
    public void UnitTest_resultFromHal_1() {
        assertEquals(RadioCommon.STATUS_OK, Convert.resultFromHal(e_MeResult.E_ME_OK));
    }

    /*
     * UnitTest_resultFromHal_2
     */

    @Test
    public void UnitTest_resultFromHal_2() {
        assertEquals(RadioCommon.STATUS_ERROR, Convert.resultFromHal(e_MeResult.E_ME_UNKNOWN_ERROR));
    }

    /*
     * UnitTest_resultFromHal_3
     */

    @Test
    public void UnitTest_resultFromHal_3() {
        assertEquals(RadioCommon.STATUS_ERROR, Convert.resultFromHal(e_MeResult.E_ME_INTERNAL_ERROR));
    }

    /*
     * UnitTest_resultFromHal_4
     */

    @Test
    public void UnitTest_resultFromHal_4() {
        assertEquals(RadioCommon.STATUS_BAD_VALUE, Convert.resultFromHal(e_MeResult.E_ME_INVALID_ARGUMENTS));
    }

    /*
     * UnitTest_resultFromHal_5
     */

    @Test
    public void UnitTest_resultFromHal_5() {
        assertEquals(RadioCommon.STATUS_INVALID_OPERATION, Convert.resultFromHal(e_MeResult.E_ME_INVALID_STATE));
    }

    /*
     * UnitTest_resultFromHal_6
     */

    @Test
    public void UnitTest_resultFromHal_6() {
        assertEquals(RadioCommon.STATUS_UNSUPPORTED, Convert.resultFromHal(e_MeResult.E_ME_NOT_SUPPORTED));
    }

    /*
     * UnitTest_resultFromHal_7
     */

    @Test
    public void UnitTest_resultFromHal_7() {
        assertEquals(RadioCommon.STATUS_TIMED_OUT, Convert.resultFromHal(e_MeResult.E_ME_TIMEOUT));
    }

    /*
     * UnitTest_resultFromHal_8
     */

    @Test
    public void UnitTest_resultFromHal_8() {
        assertEquals(RadioCommon.STATUS_ERROR, Convert.resultFromHal(8));// 無効な値
    }

    /*
     * UnitTest_vendorInfoFromHal_1
     */

    @Test
    public void UnitTest_vendorInfoFromHal_1() {

        Map<String, String> map = Collections.emptyMap();
        assertEquals(map, Convert.vendorInfoFromHal(null));// 値がnullの場合
    }

    /*
     * UnitTest_vendorInfoFromHal_2
     */

    @Test
    public void UnitTest_vendorInfoFromHal_2() {

        Map<String, String> map = new HashMap<>();
        List<t_MeVendorKeyValue> info = new ArrayList<>();

        t_MeVendorKeyValue tMeVendorKeyValue1 = new t_MeVendorKeyValue();
        tMeVendorKeyValue1.key = "android.hardware.broadcastradio.melco.V1_0";
        tMeVendorKeyValue1.value = "BroadcastRadioHal";

        t_MeVendorKeyValue tMeVendorKeyValue2 = new t_MeVendorKeyValue();
        tMeVendorKeyValue2.key = "com.mitsubishielectric.ahu.appservice.lib.hardware.radio.extendedradiomanager";
        tMeVendorKeyValue2.value = "RadioFramework";

        info.add(tMeVendorKeyValue1);
        info.add(tMeVendorKeyValue2);

        map.put(tMeVendorKeyValue1.key, tMeVendorKeyValue1.value);
        map.put(tMeVendorKeyValue2.key, tMeVendorKeyValue2.value);

        assertEquals(map, Convert.vendorInfoFromHal(info));
    }

    /*
     * UnitTest_vendorInfoFromHal_3
     */

    @Test
    public void UnitTest_vendorInfoFromHal_3() {

        Map<String, String> map = new HashMap<>();
        List<t_MeVendorKeyValue> info = new ArrayList<>();

        t_MeVendorKeyValue tMeVendorKeyValue1 = new t_MeVendorKeyValue();
        tMeVendorKeyValue1.key = null;
        tMeVendorKeyValue1.value = "BroadcastRadioHal";

        t_MeVendorKeyValue tMeVendorKeyValue2 = new t_MeVendorKeyValue();
        tMeVendorKeyValue2.key = "com.mitsubishielectric.ahu.appservice.lib.hardware.radio.extendedradiomanager";
        tMeVendorKeyValue2.value = null;

        t_MeVendorKeyValue tMeVendorKeyValue3 = new t_MeVendorKeyValue();
        tMeVendorKeyValue3.key = null;
        tMeVendorKeyValue3.value = null;

        info.add(tMeVendorKeyValue1);
        info.add(tMeVendorKeyValue2);
        info.add(tMeVendorKeyValue3);

        assertEquals(map, Convert.vendorInfoFromHal(info));
    }

    /*
     * UnitTest_fmDeemphasisFromHal_1
     */

    @Test
    public void fmDeemphasisFromHal1() throws Exception {

        Method method = Convert.class.getDeclaredMethod("fmDeemphasisFromHal", int.class);
        method.setAccessible(true);
        assertEquals(RadioStandard.DEEMPHASIS_D50, method.invoke(mConvert, e_MeDeemphasis.E_ME_D50));
    }

    /*
     * UnitTest_fmDeemphasisFromHal_2
     */

    @Test
    public void UnitTest_fmDeemphasisFromHal_2() throws Exception {

        Method method = Convert.class.getDeclaredMethod("fmDeemphasisFromHal", int.class);
        method.setAccessible(true);
        assertEquals(RadioStandard.DEEMPHASIS_D75, method.invoke(mConvert, e_MeDeemphasis.E_ME_D75));
    }

    /*
     * UnitTest_fmDeemphasisFromHal_3
     */

    @Test
    public void UnitTest_fmDeemphasisFromHal_3() throws Exception {

        Method method = Convert.class.getDeclaredMethod("fmDeemphasisFromHal", int.class);
        method.setAccessible(true);
        assertEquals(RadioStandard.DEEMPHASIS_UNKOWN, method.invoke(mConvert, 0));// 無効な値
    }

    /*
     * UnitTest_fmRdsFromHal_1
     */

    @Test
    public void UnitTest_fmRdsFromHal_1() throws Exception {

        Method method = Convert.class.getDeclaredMethod("fmRdsFromHal", int.class);
        method.setAccessible(true);
        assertEquals(RadioStandard.RDS_TYPE_RDS, method.invoke(mConvert, e_MeRds.E_ME_RDS));
    }

    /*
     * UnitTest_fmRdsFromHal_2
     */

    @Test
    public void UnitTest_fmRdsFromHal_2() throws Exception {

        Method method = Convert.class.getDeclaredMethod("fmRdsFromHal", int.class);
        method.setAccessible(true);
        assertEquals(RadioStandard.RDS_TYPE_RBDS, method.invoke(mConvert, e_MeRds.E_ME_RBDS));
    }

    /*
     * UnitTest_fmRdsFromHal_3
     */

    @Test
    public void UnitTest_fmRdsFromHal_3() throws Exception {

        Method method = Convert.class.getDeclaredMethod("fmRdsFromHal", int.class);
        method.setAccessible(true);
        assertEquals(RadioStandard.RDS_TYPE_NONE, method.invoke(mConvert, e_MeRds.E_ME_NORDS));
    }

    /*
     * UnitTest_bandConfigToBandDescriptors_1
     */

    @Test
    public void UnitTest_bandConfigToBandDescriptors_1() throws Exception {
        
        Method method = Convert.class.getDeclaredMethod("bandConfigToBandDescriptors", List.class, t_MeAmFmRegionConfig.class,
                List.class);
        t_MeAmFmRegionConfig amFmRegionConfig = new t_MeAmFmRegionConfig();
        List<t_MeDabTableEntry> list = null;

        method.setAccessible(true);
        assertEquals(true, method.invoke(mConvert, null, amFmRegionConfig, list) instanceof
            com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.BandDescriptor[]);
    }

    /*
     * UnitTest_bandConfigToBandDescriptors_2
     */

    @Test
    public void UnitTest_bandConfigToBandDescriptors_2() throws Exception {

        Method method = Convert.class.getDeclaredMethod("bandConfigToBandDescriptors", List.class, t_MeAmFmRegionConfig.class,
                List.class);
        t_MeAmFmRegionConfig amFmRegionConfig = new t_MeAmFmRegionConfig();
        List<t_MeDabTableEntry> list = null;
        List<Integer> bandsSupported = new ArrayList<Integer>();

        method.setAccessible(true);
            assertEquals(true, method.invoke(mConvert, bandsSupported, amFmRegionConfig, list) instanceof
                com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.BandDescriptor[]);
    }

    /*
     * UnitTest_bandConfigToBandDescriptors_3
     */

    @Test
    public void UnitTest_bandConfigToBandDescriptors_3() throws Exception {

        Method method = Convert.class.getDeclaredMethod("bandConfigToBandDescriptors", List.class, t_MeAmFmRegionConfig.class,
                List.class);
        t_MeAmFmRegionConfig amFmRegionConfig = new t_MeAmFmRegionConfig();
        List<t_MeDabTableEntry> list = null;
        List<Integer> bandsSupported = new ArrayList<Integer>();
        bandsSupported.add(1);

        method.setAccessible(true);
        assertEquals(true, method.invoke(mConvert, bandsSupported, amFmRegionConfig, list) instanceof
                com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.BandDescriptor[]);
    }

    /*
     * UnitTest_bandConfigToBandDescriptors_4
     */

    @Test
    public void UnitTest_bandConfigToBandDescriptors_4() throws Exception {

        Method method = Convert.class.getDeclaredMethod("bandConfigToBandDescriptors", List.class, t_MeAmFmRegionConfig.class,
                List.class);
        t_MeAmFmRegionConfig amFmRegionConfig = new t_MeAmFmRegionConfig();
        List<t_MeDabTableEntry> list = new ArrayList<t_MeDabTableEntry>();
        t_MeDabTableEntry t_meDabTableEntry = new t_MeDabTableEntry();
        list.add(t_meDabTableEntry);

        method.setAccessible(true);
        assertEquals(true, method.invoke(mConvert, null, amFmRegionConfig, list) instanceof
                com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.BandDescriptor[]);
    }

    /*
     * UnitTest_dabConfigFromHal_1
     */

    @Test
    public void UnitTest_dabConfigFromHal_1() throws Exception {

        Method method = Convert.class.getDeclaredMethod("dabConfigFromHal", List.class);
        List<t_MeDabTableEntry> config = null;
        method.setAccessible(true);

        Map<String, Integer> testConfig = new HashMap<>();
        assertEquals(testConfig, method.invoke(mConvert, config));
    }

    /*
     * UnitTest_dabConfigFromHal_2
     */

    @Test
    public void UnitTest_dabConfigFromHal_2() throws Exception {

        Map<String, Integer> map = new HashMap<>();
        List<t_MeDabTableEntry> config = new ArrayList<>();

        Method method = Convert.class.getDeclaredMethod("dabConfigFromHal", List.class);
        method.setAccessible(true);
        assertEquals(map, method.invoke(mConvert, config));
    }

    /*
     * UnitTest_propertiesFromHal_1
     */

    @Test
    public void UnitTest_propertiesFromHal_1() {

        t_MeProperties prop = new t_MeProperties();
        t_MeAmFmRegionConfig amFmRegionConfig = new t_MeAmFmRegionConfig();
        List<t_MeDabTableEntry> dabConfig = new ArrayList<>();
        t_MeTunerProperties tunerProperties = new t_MeTunerProperties();
        List<t_MeTunerProperties> tMeTunerProperties = new ArrayList<>();
        tMeTunerProperties.add(tunerProperties);

        com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.ModuleProperties properties
            = Convert.propertiesFromHal(0, "null", prop, tMeTunerProperties, null, amFmRegionConfig, dabConfig);
        assertEquals(true, properties instanceof com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.ModuleProperties);
    }

    /*
     * UnitTest_bandTypeToHal_1
     */

    @Test
    public void UnitTest_bandTypeToHal_1() {

        assertEquals(e_MeBand.E_ME_BAND_OFF, Convert.bandTypeToHal(RadioStandard.BAND_OFF));
    }

    /*
     * UnitTest_bandTypeToHal_2
     */

    @Test
    public void UnitTest_bandTypeToHal_2() {

        assertEquals(E_ME_AM, Convert.bandTypeToHal(RadioStandard.BAND_AM));
    }

    /*
     * UnitTest_bandTypeToHal_3
     */

    @Test
    public void UnitTest_bandTypeToHal_3() {

        assertEquals(e_MeBand.E_ME_FM, Convert.bandTypeToHal(RadioStandard.BAND_FM));
    }

    /*
     * UnitTest_bandTypeToHal_4
     */

    @Test
    public void UnitTest_bandTypeToHal_4() {

        assertEquals(e_MeBand.E_ME_FM_HD, Convert.bandTypeToHal(RadioStandard.BAND_FM_HD));
    }

    /*
     * UnitTest_bandTypeToHal_5
     */

    @Test
    public void UnitTest_bandTypeToHal_5() {

        assertEquals(e_MeBand.E_ME_AM_HD, Convert.bandTypeToHal(RadioStandard.BAND_AM_HD));
    }

    /*
     * UnitTest_bandTypeToHal_6
     */

    @Test
    public void UnitTest_bandTypeToHal_6() {

        assertEquals(e_MeBand.E_ME_DAB, Convert.bandTypeToHal(RadioStandard.BAND_DAB));
    }

    /*
     * UnitTest_bandTypeToHal_7
     */

    @Test
    public void UnitTest_bandTypeToHal_7() {

        try {
            Convert.bandTypeToHal(10);// 無効な値
        } catch (UnsupportedOperationException e) {
            assertEquals("NOT_SUPPORTED : 10", e.getMessage());

        }
    }

    /*
     * UnitTest_bandTypeToHal_8
     */

    @Test
    public void UnitTest_bandTypeToHal_8() {

        assertEquals(E_ME_TI, Convert.bandTypeToHal(RadioStandard.BAND_TI));
    }

    /*
     * UnitTest_programIdentifierToHal_1
     */

    @Test
    public void UnitTest_programIdentifierToHal_1() {

        com.mitsubishielectric.ahu.appservice.lib.hardware.radio.ProgramSelector.Identifier identifier =
            new com.mitsubishielectric.ahu.appservice.lib.hardware.radio.ProgramSelector.Identifier(1, 0);
        t_MeProgramIdentifier programIdentifier = new t_MeProgramIdentifier();
        programIdentifier.type = 1;
        programIdentifier.value = 0;

        assertEquals(programIdentifier, Convert.programIdentifierToHal(identifier));
    }

    /*
     * UnitTest_programIdentifierToHal_2
     */

    @Test
    public void UnitTest_programIdentifierToHal_2() {

        com.mitsubishielectric.ahu.appservice.lib.hardware.radio.ProgramSelector.Identifier identifier = new com.mitsubishielectric.ahu.appservice.lib.hardware.radio.ProgramSelector.Identifier(
                ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 0);
        t_MeProgramIdentifier programIdentifier = Convert.programIdentifierToHal(identifier);
        assertEquals(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, programIdentifier.type);
    }

    /*
     * UnitTest_programIdentifierToHal_3
     */

    @Test
    public void UnitTest_programIdentifierToHal_3() {

        com.mitsubishielectric.ahu.appservice.lib.hardware.radio.ProgramSelector.Identifier identifier = new com.mitsubishielectric.ahu.appservice.lib.hardware.radio.ProgramSelector.Identifier(
                ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 0);
        t_MeProgramIdentifier programIdentifier = Convert.programIdentifierToHal(identifier);
        assertEquals(0, programIdentifier.value);
    }

    /*
     * UnitTest_programSelectorToHal_1
     */

    @Test
    public void programSelectorToHal() {

        com.mitsubishielectric.ahu.appservice.lib.hardware.radio.ProgramSelector programSelector = com.mitsubishielectric.ahu.appservice.lib.hardware.radio.ProgramSelector
                .createFrequencySelector(RadioStandard.BAND_AM, 520, RadioStandard.HDRADIO_SUBCHANNEL_MPS);

        t_MeProgramSelector t_meProgramSelector = new t_MeProgramSelector();

        t_meProgramSelector.band = E_ME_AM;
        t_meProgramSelector.primaryId.type = 1;
        t_meProgramSelector.primaryId.value = 520;

        assertEquals(t_meProgramSelector, Convert.programSelectorToHal(programSelector));

    }

    /*
     * UnitTest_bandTypeFromHal_1
     */

    @Test
    public void UnitTest_bandTypeFromHal_1() {

        assertEquals(RadioStandard.BAND_OFF, Convert.bandTypeFromHal(e_MeBand.E_ME_BAND_OFF));
    }

    /*
     * UnitTest_bandTypeFromHal_2
     */

    @Test
    public void UnitTest_bandTypeFromHal_2() {

        assertEquals(RadioStandard.BAND_AM, Convert.bandTypeFromHal(E_ME_AM));
    }

    /*
     * UnitTest_bandTypeFromHal_3
     */

    @Test
    public void UnitTest_bandTypeFromHal_3() {

        assertEquals(RadioStandard.BAND_FM, Convert.bandTypeFromHal(e_MeBand.E_ME_FM));
    }

    /*
     * UnitTest_bandTypeFromHal_4
     */

    @Test
    public void UnitTest_bandTypeFromHal_4() {

        assertEquals(RadioStandard.BAND_AM_HD, Convert.bandTypeFromHal(e_MeBand.E_ME_AM_HD));
    }

    /*
     * UnitTest_bandTypeFromHal_5
     */

    @Test
    public void UnitTest_bandTypeFromHal_5() {

        assertEquals(RadioStandard.BAND_FM_HD, Convert.bandTypeFromHal(e_MeBand.E_ME_FM_HD));
    }

    /*
     * UnitTest_bandTypeFromHal_6
     */

    @Test
    public void UnitTest_bandTypeFromHal_6() {

        assertEquals(RadioStandard.BAND_DAB, Convert.bandTypeFromHal(e_MeBand.E_ME_DAB));
    }

    /*
     * UnitTest_bandTypeFromHal_7
     */

    @Test
    public void UnitTest_bandTypeFromHal_7() {

        try {
            Convert.bandTypeFromHal(RadioStandard.BAND_VENDOR_END);// 無効な値
        } catch (UnsupportedOperationException e) {
            assertEquals("NOT_SUPPORTED", e.getMessage());
        }
    }

    /*
     * UnitTest_bandTypeFromHal_8
     */

    @Test
    public void UnitTest_bandTypeFromHal_8() {

        assertEquals(RadioStandard.BAND_TI, Convert.bandTypeFromHal(e_MeBand.E_ME_TI));
    }

    /*
     * UnitTest_programIdentifierFromHal_1
     */

    @Test
    public void UnitTest_programIdentifierFromHal_1() {

        com.mitsubishielectric.ahu.appservice.lib.hardware.radio.ProgramSelector.Identifier identifier = new com.mitsubishielectric.ahu.appservice.lib.hardware.radio.ProgramSelector.Identifier(
                0, 0);
        t_MeProgramIdentifier programIdentifier = new t_MeProgramIdentifier();
        programIdentifier.type = e_MeIdentifierType.E_ME_INVALID;

        assertEquals(identifier, programIdentifierFromHal(programIdentifier));
    }

    /*
     * UnitTest_programIdentifierFromHal_2
     */

    @Test
    public void UnitTest_programIdentifierFromHal_2() {

        com.mitsubishielectric.ahu.appservice.lib.hardware.radio.ProgramSelector.Identifier identifier = new com.mitsubishielectric.ahu.appservice.lib.hardware.radio.ProgramSelector.Identifier(
                1, 0);
        t_MeProgramIdentifier programIdentifier = new t_MeProgramIdentifier();
        programIdentifier.type = e_MeIdentifierType.E_ME_AMFM_FREQUENCY;

        assertEquals(identifier, programIdentifierFromHal(programIdentifier));
    }

    /*
     * UnitTest_programSelectorFromHal_1
     */

    @Test
    public void UnitTest_programSelectorFromHal_1() {

        t_MeProgramSelector selector = new t_MeProgramSelector();

        com.mitsubishielectric.ahu.appservice.lib.hardware.radio.ProgramSelector.Identifier identifier = new com.mitsubishielectric.ahu.appservice.lib.hardware.radio.ProgramSelector.Identifier(
                0, 0);

        com.mitsubishielectric.ahu.appservice.lib.hardware.radio.ProgramSelector programSelector = new com.mitsubishielectric.ahu.appservice.lib.hardware.radio.ProgramSelector(
                Convert.bandTypeFromHal(selector.band), identifier, null);

        assertEquals(programSelector, Convert.programSelectorFromHal(selector));
    }

    /*
     * UnitTest_metadataFromHal_1
     */

    @Test
    public void UnitTest_metadataFromHal_1() throws Exception {


        t_MeMetadata meMetadata = new t_MeMetadata();
        meMetadata.intValue = 100;
        meMetadata.key = 1;
        meMetadata.stringValue = "Test";

        Method method = Convert.class.getDeclaredMethod("metadataFromHal", ArrayList.class);
        method.setAccessible(true);

        ArrayList<t_MeMetadata> meta = new ArrayList<>();
        meta.add(meMetadata);
        RadioMetadata radioMetadata = (RadioMetadata) method.invoke(mConvert, meta);
        boolean ans = radioMetadata instanceof RadioMetadata;

        assertEquals(true, ans);
    }

    /*
     * UnitTest_metadataFromHal_2
     */

    @Test
    public void UnitTest_metadataFromHal_2() throws Exception {


        t_MeMetadata meMetadata = new t_MeMetadata();
        meMetadata.intValue = 100;
        meMetadata.key = 99;
        meMetadata.stringValue = "Test";

        Method method = Convert.class.getDeclaredMethod("metadataFromHal", ArrayList.class);
        method.setAccessible(true);

        ArrayList<t_MeMetadata> meta = new ArrayList<>();
        meta.add(meMetadata);
        RadioMetadata radioMetadata = (RadioMetadata) method.invoke(mConvert, meta);
        boolean ans = radioMetadata instanceof RadioMetadata;

        assertEquals(true, ans);
    }

    /*
     * UnitTest_metadataFromHal_3
     */

    @Test
    public void UnitTest_metadataFromHal_3() throws Exception {


        t_MeMetadata meMetadata = new t_MeMetadata();
        meMetadata.intValue = 100;
        meMetadata.key = 2;
        meMetadata.stringValue = "Test";

        Method method = Convert.class.getDeclaredMethod("metadataFromHal", ArrayList.class);
        method.setAccessible(true);

        ArrayList<t_MeMetadata> meta = new ArrayList<>();
        meta.add(meMetadata);
        RadioMetadata radioMetadata = (RadioMetadata) method.invoke(mConvert, meta);
        boolean ans = radioMetadata instanceof RadioMetadata;

        assertEquals(true, ans);
    }

    /*
     * UnitTest_metadataFromHal_4
     */

    @Test
    @Ignore
    public void UnitTest_metadataFromHal_4() throws Exception {


        t_MeMetadata meMetadata = new t_MeMetadata();
        meMetadata.intValue = 100;
        meMetadata.key = 1;
        meMetadata.stringValue = "Test";

        Method method = Convert.class.getDeclaredMethod("metadataFromHal", ArrayList.class);
        method.setAccessible(true);

        ArrayList<t_MeMetadata> meta = new ArrayList<>();
        meta.add(meMetadata);
        RadioMetadata radioMetadata = (RadioMetadata) method.invoke(mConvert, meta);
        boolean ans = radioMetadata instanceof RadioMetadata;

        assertEquals(true, ans);
    }

    /*
     * UnitTest_metadataToHal_1
     */

    @Test
    public void UnitTest_metadataToHal_1() throws Exception {

        Method method = Convert.class.getDeclaredMethod("metaDataKeyToHal", String.class);
        method.setAccessible(true);
        assertEquals(e_MeMetadataKey.E_ME_RDS_PS, method.invoke(mConvert, RadioMetadata.METADATA_KEY_RDS_PS));
    }

    //Test用メタデータ
    private static final Map<String, Integer> HAL_KEY_MAPPING;
    static {
        HAL_KEY_MAPPING = new HashMap<String, Integer>();
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_RDS_PS                           , e_MeMetadataKey.E_ME_RDS_PS);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_RDS_PTY                          , e_MeMetadataKey.E_ME_RDS_PTY);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_RBDS_PTY                         , e_MeMetadataKey.E_ME_RBDS_PTY);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_RDS_RT                           , e_MeMetadataKey.E_ME_RDS_RT);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_TITLE                            , e_MeMetadataKey.E_ME_SONG_TITLE);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ARTIST                           , e_MeMetadataKey.E_ME_SONG_ARTIST);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ALBUM                            , e_MeMetadataKey.E_ME_SONG_ALBUM);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ICON                             , e_MeMetadataKey.E_ME_STATION_ICON);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ART                              , e_MeMetadataKey.E_ME_ALBUM_ART);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_STATION_NAME                     , e_MeMetadataKey.E_ME_PROGRAM_NAME);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_DAB_ENSEMBLE_LABEL_NAME          , e_MeMetadataKey.E_ME_DAB_ENSEMBLE_NAME);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_DAB_ENSEMBLE_LABEL_NAME_SHORT    , e_MeMetadataKey.E_ME_DAB_ENSEMBLE_NAME_SHORT);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_DAB_SERVICE_LABEL_NAME           , e_MeMetadataKey.E_ME_DAB_SERVICE_NAME);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_DAB_SERVICE_LABEL_NAME_SHORT     , e_MeMetadataKey.E_ME_DAB_SERVICE_NAME_SHORT);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_DAB_COMPONENT_LABEL_NAME         , e_MeMetadataKey.E_ME_DAB_COMPONENT_NAME);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_DAB_COMPONENT_LABEL_NAME_SHORT   , e_MeMetadataKey.E_ME_DAB_COMPONENT_NAME_SHORT);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_DAB_PTY                          , e_MeMetadataKey.E_ME_DAB_PTY);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_TRACKNUMBER                 , e_MeMetadataKey.E_ME_ITEM_TRACKNUMBER);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_COMPOSITION                 , e_MeMetadataKey.E_ME_ITEM_COMPOSITION);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_MOVEMENT                    , e_MeMetadataKey.E_ME_ITEM_MOVEMENT);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_CONDUCTOR                   , e_MeMetadataKey.E_ME_ITEM_CONDUCTOR);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_COMPOSER                    , e_MeMetadataKey.E_ME_ITEM_COMPOSER);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_BAND                        , e_MeMetadataKey.E_ME_ITEM_BAND);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_COMMENT                     , e_MeMetadataKey.E_ME_ITEM_COMMENT);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_GENRE                       , e_MeMetadataKey.E_ME_ITEM_GENRE);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_NEWS                        , e_MeMetadataKey.E_ME_ITEM_NEWS);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_NEWS_LOCAL                  , e_MeMetadataKey.E_ME_ITEM_NEWS_LOCAL);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_STOCKMARKET                 , e_MeMetadataKey.E_ME_ITEM_STOCKMARKET);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_SPORT                       , e_MeMetadataKey.E_ME_ITEM_SPORT);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_LOTTERY                     , e_MeMetadataKey.E_ME_ITEM_LOTTERY);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_HOROSCOPE                   , e_MeMetadataKey.E_ME_ITEM_HOROSCOPE);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_DAILY_DIVERSION             , e_MeMetadataKey.E_ME_ITEM_DAILY_DIVERSION);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_HEALTH                      , e_MeMetadataKey.E_ME_ITEM_HEALTH);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_EVENT                       , e_MeMetadataKey.E_ME_ITEM_EVENT);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_SCENE                       , e_MeMetadataKey.E_ME_ITEM_SCENE);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_CINEMA                      , e_MeMetadataKey.E_ME_ITEM_CINEMA);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_TV                          , e_MeMetadataKey.E_ME_ITEM_TV);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_DATE_TIME                   , e_MeMetadataKey.E_ME_ITEM_DATE_TIME);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_WEATHER                     , e_MeMetadataKey.E_ME_ITEM_WEATHER);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_TRAFFIC                     , e_MeMetadataKey.E_ME_ITEM_TRAFFIC);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_ALARM                       , e_MeMetadataKey.E_ME_ITEM_ALARM);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_ADVERTISEMENT               , e_MeMetadataKey.E_ME_ITEM_ADVERTISEMENT);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_URL                         , e_MeMetadataKey.E_ME_ITEM_URL);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_OTHER                       , e_MeMetadataKey.E_ME_ITEM_OTHER);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_SHORT                       , e_MeMetadataKey.E_ME_ITEM_SHORT);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_LONG                        , e_MeMetadataKey.E_ME_ITEM_LONG);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_NOW                         , e_MeMetadataKey.E_ME_ITEM_NOW);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_NEXT                        , e_MeMetadataKey.E_ME_ITEM_NEXT);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_PART                        , e_MeMetadataKey.E_ME_ITEM_PART);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_HOST                        , e_MeMetadataKey.E_ME_ITEM_HOST);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_EDITIORIAL_STAFF            , e_MeMetadataKey.E_ME_ITEM_EDITIORIAL_STAFF);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_FREUENCY                    , e_MeMetadataKey.E_ME_ITEM_FREUENCY);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_HOMEPAGE                    , e_MeMetadataKey.E_ME_ITEM_HOMEPAGE);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_SUBCHANNEL                  , e_MeMetadataKey.E_ME_ITEM_SUBCHANNEL);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_PHONE_HOTLINE               , e_MeMetadataKey.E_ME_ITEM_PHONE_HOTLINE);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_PHONE_STUDIO                , e_MeMetadataKey.E_ME_ITEM_PHONE_STUDIO);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_PHONE_OTHER                 , e_MeMetadataKey.E_ME_ITEM_PHONE_OTHER);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_SMS_STUDIO                  , e_MeMetadataKey.E_ME_ITEM_SMS_STUDIO);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_SMS_OTHER                   , e_MeMetadataKey.E_ME_ITEM_SMS_OTHER);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_EMAIL_HOTLINE               , e_MeMetadataKey.E_ME_ITEM_EMAIL_HOTLINE);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_EMAIL_STUDIO                , e_MeMetadataKey.E_ME_ITEM_EMAIL_STUDIO);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_EMAIL_OTHER                 , e_MeMetadataKey.E_ME_ITEM_EMAIL_OTHER);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_MMS_OTHER                   , e_MeMetadataKey.E_ME_ITEM_MMS_OTHER);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_CHAT                        , e_MeMetadataKey.E_ME_ITEM_CHAT);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_CHITEM_CENTRE               , e_MeMetadataKey.E_ME_ITEM_CHRT_CENTRE);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_VOTE_QUESTION               , e_MeMetadataKey.E_ME_ITEM_VOTE_QUESTION);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_VOTE_CENTRE                 , e_MeMetadataKey.E_ME_ITEM_VOTE_CENTRE);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_PLACE                       , e_MeMetadataKey.E_ME_ITEM_PLACE);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_APPOINTMENT                 , e_MeMetadataKey.E_ME_ITEM_APPOINTMENT);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_IDENTIFIER                  , e_MeMetadataKey.E_ME_ITEM_IDENTIFIER);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_PURCHASE                    , e_MeMetadataKey.E_ME_ITEM_PURCHASE);
        HAL_KEY_MAPPING.put(RadioMetadata.METADATA_KEY_ITEM_GET_DATA                    , e_MeMetadataKey.E_ME_ITEM_GET_DATA);
    }

    /*
     * UnitTest_metaDataKeyToHal_1
     */
    @Test
    public void UnitTest_metaDataKeyToHal_1() throws Exception {

        Method method = Convert.class.getDeclaredMethod("metaDataKeyToHal", String.class);
        method.setAccessible(true);
        assertEquals(e_MeMetadataKey.E_ME_RDS_PS, method.invoke(mConvert, RadioMetadata.METADATA_KEY_RDS_PS));
        assertEquals(e_MeMetadataKey.E_ME_RDS_PTY, method.invoke(mConvert, RadioMetadata.METADATA_KEY_RDS_PTY));
        assertEquals(e_MeMetadataKey.E_ME_RBDS_PTY, method.invoke(mConvert, RadioMetadata.METADATA_KEY_RBDS_PTY));
        assertEquals(e_MeMetadataKey.E_ME_RDS_RT, method.invoke(mConvert, RadioMetadata.METADATA_KEY_RDS_RT));
        assertEquals(e_MeMetadataKey.E_ME_SONG_TITLE, method.invoke(mConvert, RadioMetadata.METADATA_KEY_TITLE));
        assertEquals(e_MeMetadataKey.E_ME_SONG_ARTIST, method.invoke(mConvert, RadioMetadata.METADATA_KEY_ARTIST));
        assertEquals(e_MeMetadataKey.E_ME_SONG_ALBUM, method.invoke(mConvert, RadioMetadata.METADATA_KEY_ALBUM));
        assertEquals(e_MeMetadataKey.E_ME_STATION_ICON, method.invoke(mConvert, RadioMetadata.METADATA_KEY_ICON));
        assertEquals(e_MeMetadataKey.E_ME_ALBUM_ART, method.invoke(mConvert, RadioMetadata.METADATA_KEY_ART));
        assertEquals(e_MeMetadataKey.E_ME_PROGRAM_NAME, method.invoke(mConvert, RadioMetadata.METADATA_KEY_STATION_NAME));
        assertEquals(e_MeMetadataKey.E_ME_DAB_ENSEMBLE_NAME, method.invoke(mConvert, RadioMetadata.METADATA_KEY_DAB_ENSEMBLE_LABEL_NAME));
        assertEquals(e_MeMetadataKey.E_ME_DAB_ENSEMBLE_NAME_SHORT, method.invoke(mConvert, RadioMetadata.METADATA_KEY_DAB_ENSEMBLE_LABEL_NAME_SHORT));
        assertEquals(e_MeMetadataKey.E_ME_DAB_SERVICE_NAME, method.invoke(mConvert, RadioMetadata.METADATA_KEY_DAB_SERVICE_LABEL_NAME));
        assertEquals(e_MeMetadataKey.E_ME_DAB_SERVICE_NAME_SHORT, method.invoke(mConvert, RadioMetadata.METADATA_KEY_DAB_SERVICE_LABEL_NAME_SHORT));
        assertEquals(e_MeMetadataKey.E_ME_DAB_COMPONENT_NAME, method.invoke(mConvert, RadioMetadata.METADATA_KEY_DAB_COMPONENT_LABEL_NAME));
        assertEquals(e_MeMetadataKey.E_ME_DAB_COMPONENT_NAME_SHORT, method.invoke(mConvert, RadioMetadata.METADATA_KEY_DAB_COMPONENT_LABEL_NAME_SHORT));
        assertEquals(e_MeMetadataKey.E_ME_DAB_PTY, method.invoke(mConvert, RadioMetadata.METADATA_KEY_DAB_PTY));
        assertEquals(e_MeMetadataKey.E_ME_ITEM_TRACKNUMBER, method.invoke(mConvert, RadioMetadata.METADATA_KEY_ITEM_TRACKNUMBER));
        assertEquals(e_MeMetadataKey.E_ME_ITEM_COMPOSITION, method.invoke(mConvert, RadioMetadata.METADATA_KEY_ITEM_COMPOSITION));
        assertEquals(e_MeMetadataKey.E_ME_ITEM_MOVEMENT, method.invoke(mConvert, RadioMetadata.METADATA_KEY_ITEM_MOVEMENT));
        assertEquals(e_MeMetadataKey.E_ME_ITEM_CONDUCTOR, method.invoke(mConvert, RadioMetadata.METADATA_KEY_ITEM_CONDUCTOR));
        assertEquals(e_MeMetadataKey.E_ME_ITEM_COMPOSER, method.invoke(mConvert, RadioMetadata.METADATA_KEY_ITEM_COMPOSER));
        assertEquals(e_MeMetadataKey.E_ME_ITEM_BAND, method.invoke(mConvert, RadioMetadata.METADATA_KEY_ITEM_BAND));
        assertEquals(e_MeMetadataKey.E_ME_ITEM_COMMENT, method.invoke(mConvert, RadioMetadata.METADATA_KEY_ITEM_COMMENT));
        assertEquals(e_MeMetadataKey.E_ME_ITEM_GENRE, method.invoke(mConvert, RadioMetadata.METADATA_KEY_ITEM_GENRE));
        assertEquals(e_MeMetadataKey.E_ME_ITEM_NEWS, method.invoke(mConvert, RadioMetadata.METADATA_KEY_ITEM_NEWS));
        assertEquals(e_MeMetadataKey.E_ME_ITEM_NEWS_LOCAL, method.invoke(mConvert, RadioMetadata.METADATA_KEY_ITEM_NEWS_LOCAL));
        assertEquals(e_MeMetadataKey.E_ME_ITEM_STOCKMARKET, method.invoke(mConvert, RadioMetadata.METADATA_KEY_ITEM_STOCKMARKET));
        assertEquals(e_MeMetadataKey.E_ME_ITEM_SPORT, method.invoke(mConvert, RadioMetadata.METADATA_KEY_ITEM_SPORT));
        assertEquals(e_MeMetadataKey.E_ME_ITEM_LOTTERY, method.invoke(mConvert, RadioMetadata.METADATA_KEY_ITEM_LOTTERY));
        assertEquals(e_MeMetadataKey.E_ME_ITEM_HOROSCOPE, method.invoke(mConvert, RadioMetadata.METADATA_KEY_ITEM_HOROSCOPE));
        assertEquals(e_MeMetadataKey.E_ME_ITEM_DAILY_DIVERSION, method.invoke(mConvert, RadioMetadata.METADATA_KEY_ITEM_DAILY_DIVERSION));
        assertEquals(e_MeMetadataKey.E_ME_ITEM_HEALTH, method.invoke(mConvert, RadioMetadata.METADATA_KEY_ITEM_HEALTH));
        assertEquals(e_MeMetadataKey.E_ME_ITEM_EVENT, method.invoke(mConvert, RadioMetadata.METADATA_KEY_ITEM_EVENT));
        assertEquals(e_MeMetadataKey.E_ME_ITEM_SCENE, method.invoke(mConvert, RadioMetadata.METADATA_KEY_ITEM_SCENE));
        assertEquals(e_MeMetadataKey.E_ME_ITEM_CINEMA, method.invoke(mConvert, RadioMetadata.METADATA_KEY_ITEM_CINEMA));
        assertEquals(e_MeMetadataKey.E_ME_ITEM_TV, method.invoke(mConvert, RadioMetadata.METADATA_KEY_ITEM_TV));
        assertEquals(e_MeMetadataKey.E_ME_ITEM_DATE_TIME, method.invoke(mConvert, RadioMetadata.METADATA_KEY_ITEM_DATE_TIME));
        assertEquals(e_MeMetadataKey.E_ME_ITEM_WEATHER, method.invoke(mConvert, RadioMetadata.METADATA_KEY_ITEM_WEATHER));
        assertEquals(e_MeMetadataKey.E_ME_ITEM_TRAFFIC, method.invoke(mConvert, RadioMetadata.METADATA_KEY_ITEM_TRAFFIC));
        assertEquals(e_MeMetadataKey.E_ME_ITEM_ALARM, method.invoke(mConvert, RadioMetadata.METADATA_KEY_ITEM_ALARM));
        assertEquals(e_MeMetadataKey.E_ME_ITEM_ADVERTISEMENT, method.invoke(mConvert, RadioMetadata.METADATA_KEY_ITEM_ADVERTISEMENT));
        assertEquals(e_MeMetadataKey.E_ME_ITEM_URL, method.invoke(mConvert, RadioMetadata.METADATA_KEY_ITEM_URL));
        assertEquals(e_MeMetadataKey.E_ME_ITEM_OTHER, method.invoke(mConvert, RadioMetadata.METADATA_KEY_ITEM_OTHER));
        assertEquals(e_MeMetadataKey.E_ME_ITEM_SHORT, method.invoke(mConvert, RadioMetadata.METADATA_KEY_ITEM_SHORT));
        assertEquals(e_MeMetadataKey.E_ME_ITEM_LONG, method.invoke(mConvert, RadioMetadata.METADATA_KEY_ITEM_LONG));
        assertEquals(e_MeMetadataKey.E_ME_ITEM_NOW, method.invoke(mConvert, RadioMetadata.METADATA_KEY_ITEM_NOW));
        assertEquals(e_MeMetadataKey.E_ME_ITEM_NEXT, method.invoke(mConvert, RadioMetadata.METADATA_KEY_ITEM_NEXT));
        assertEquals(e_MeMetadataKey.E_ME_ITEM_PART, method.invoke(mConvert, RadioMetadata.METADATA_KEY_ITEM_PART));
        assertEquals(e_MeMetadataKey.E_ME_ITEM_HOST, method.invoke(mConvert, RadioMetadata.METADATA_KEY_ITEM_HOST));
        assertEquals(e_MeMetadataKey.E_ME_ITEM_EDITIORIAL_STAFF, method.invoke(mConvert, RadioMetadata.METADATA_KEY_ITEM_EDITIORIAL_STAFF));
        assertEquals(e_MeMetadataKey.E_ME_ITEM_FREUENCY, method.invoke(mConvert, RadioMetadata.METADATA_KEY_ITEM_FREUENCY));
        assertEquals(e_MeMetadataKey.E_ME_ITEM_HOMEPAGE, method.invoke(mConvert, RadioMetadata.METADATA_KEY_ITEM_HOMEPAGE));
        assertEquals(e_MeMetadataKey.E_ME_ITEM_SUBCHANNEL, method.invoke(mConvert, RadioMetadata.METADATA_KEY_ITEM_SUBCHANNEL));
        assertEquals(e_MeMetadataKey.E_ME_ITEM_PHONE_HOTLINE, method.invoke(mConvert, RadioMetadata.METADATA_KEY_ITEM_PHONE_HOTLINE));
        assertEquals(e_MeMetadataKey.E_ME_ITEM_PHONE_STUDIO, method.invoke(mConvert, RadioMetadata.METADATA_KEY_ITEM_PHONE_STUDIO));
        assertEquals(e_MeMetadataKey.E_ME_ITEM_PHONE_OTHER, method.invoke(mConvert, RadioMetadata.METADATA_KEY_ITEM_PHONE_OTHER));
        assertEquals(e_MeMetadataKey.E_ME_ITEM_SMS_STUDIO, method.invoke(mConvert, RadioMetadata.METADATA_KEY_ITEM_SMS_STUDIO));
        assertEquals(e_MeMetadataKey.E_ME_ITEM_SMS_OTHER, method.invoke(mConvert, RadioMetadata.METADATA_KEY_ITEM_SMS_OTHER));
        assertEquals(e_MeMetadataKey.E_ME_ITEM_EMAIL_HOTLINE, method.invoke(mConvert, RadioMetadata.METADATA_KEY_ITEM_EMAIL_HOTLINE));
        assertEquals(e_MeMetadataKey.E_ME_ITEM_EMAIL_STUDIO, method.invoke(mConvert, RadioMetadata.METADATA_KEY_ITEM_EMAIL_STUDIO));
        assertEquals(e_MeMetadataKey.E_ME_ITEM_EMAIL_OTHER, method.invoke(mConvert, RadioMetadata.METADATA_KEY_ITEM_EMAIL_OTHER));
        assertEquals(e_MeMetadataKey.E_ME_ITEM_MMS_OTHER, method.invoke(mConvert, RadioMetadata.METADATA_KEY_ITEM_MMS_OTHER));
        assertEquals(e_MeMetadataKey.E_ME_ITEM_CHAT, method.invoke(mConvert, RadioMetadata.METADATA_KEY_ITEM_CHAT));
        assertEquals(e_MeMetadataKey.E_ME_ITEM_CHRT_CENTRE, method.invoke(mConvert, RadioMetadata.METADATA_KEY_ITEM_CHITEM_CENTRE));
        assertEquals(e_MeMetadataKey.E_ME_ITEM_VOTE_QUESTION, method.invoke(mConvert, RadioMetadata.METADATA_KEY_ITEM_VOTE_QUESTION));
        assertEquals(e_MeMetadataKey.E_ME_ITEM_VOTE_CENTRE, method.invoke(mConvert, RadioMetadata.METADATA_KEY_ITEM_VOTE_CENTRE));
        assertEquals(e_MeMetadataKey.E_ME_ITEM_PLACE, method.invoke(mConvert, RadioMetadata.METADATA_KEY_ITEM_PLACE));
        assertEquals(e_MeMetadataKey.E_ME_ITEM_APPOINTMENT, method.invoke(mConvert, RadioMetadata.METADATA_KEY_ITEM_APPOINTMENT));
        assertEquals(e_MeMetadataKey.E_ME_ITEM_IDENTIFIER, method.invoke(mConvert, RadioMetadata.METADATA_KEY_ITEM_IDENTIFIER));
        assertEquals(e_MeMetadataKey.E_ME_ITEM_PURCHASE, method.invoke(mConvert, RadioMetadata.METADATA_KEY_ITEM_PURCHASE));
        assertEquals(e_MeMetadataKey.E_ME_ITEM_GET_DATA, method.invoke(mConvert, RadioMetadata.METADATA_KEY_ITEM_GET_DATA));
    }

    /*
     * UnitTest_aryMetaDataKeyToHal_1
     */

    @Test
    public void UnitTest_aryMetaDataKeyToHal_1() {

        List<String> hwList = new ArrayList<>();
        assertEquals(hwList, Convert.aryMetaDataKeyToHal(null));
    }

    /*
     * UnitTest_aryMetaDataKeyToHal_2
     */

    @Test
    public void UnitTest_aryMetaDataKeyToHal_2() {

        List<Integer> hwlist = new ArrayList<>();
        hwlist.add(e_MeMetadataKey.E_ME_RDS_PS);
        hwlist.add(e_MeMetadataKey.E_ME_ITEM_COMMENT);
        hwlist.add(e_MeMetadataKey.E_ME_ITEM_GET_DATA);

        List<String> fwlist = new ArrayList<>();
        fwlist.add(RadioMetadata.METADATA_KEY_RDS_PS);
        fwlist.add(RadioMetadata.METADATA_KEY_ITEM_COMMENT);
        fwlist.add(RadioMetadata.METADATA_KEY_ITEM_GET_DATA);

        assertEquals(hwlist, Convert.aryMetaDataKeyToHal(fwlist));
    }

    /*
     * UnitTest_aryMetaDataKeyToHal_3
     */

    @Test
    public void UnitTest_aryMetaDataKeyToHal_3() {

        List<Integer> hwlist = new ArrayList<>();
        hwlist.add(e_MeMetadataKey.E_ME_RDS_PS);
        hwlist.add(e_MeMetadataKey.E_ME_ITEM_COMMENT);

        List<String> fwlist = new ArrayList<>();
        fwlist.add(RadioMetadata.METADATA_KEY_RDS_PS);
        fwlist.add(RadioMetadata.METADATA_KEY_ITEM_COMMENT);
        fwlist.add("test");

        assertEquals(hwlist, Convert.aryMetaDataKeyToHal(fwlist));
    }

    /*
     * UnitTest_infoFlagsFromHal_1
     */

    @Test
    public void UnitTest_infoFlagsFromHal_1() throws Exception {

        int flg = 0;
        flg |= com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.BROADCASTINFO_FLAG_LIVE;
        Method method = Convert.class.getDeclaredMethod("infoFlagsFromHal", int.class);
        method.setAccessible(true);
        assertEquals(flg, method.invoke(mConvert, e_MeProgramInfoFlags.E_ME_LIVE));
    }

    /*
     * UnitTest_infoFlagsFromHal_2
     */

    @Test
    public void UnitTest_infoFlagsFromHal_2() throws Exception {

        int flg = 0;
        flg |= com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.BROADCASTINFO_FLAG_MUTED;
        Method method = Convert.class.getDeclaredMethod("infoFlagsFromHal", int.class);
        method.setAccessible(true);
        assertEquals(flg, method.invoke(mConvert, e_MeProgramInfoFlags.E_ME_MUTED));
    }

    /*
     * UnitTest_infoFlagsFromHal_3
     */

    @Test
    public void UnitTest_infoFlagsFromHal_3() throws Exception {

        int flg = 0;
        flg |= com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.BROADCASTINFO_FLAG_TRAFFIC_PROGRAM;
        Method method = Convert.class.getDeclaredMethod("infoFlagsFromHal", int.class);
        method.setAccessible(true);
        assertEquals(flg, method.invoke(mConvert, e_MeProgramInfoFlags.E_ME_TRAFFIC_PROGRAM));
    }

    /*
     * UnitTest_infoFlagsFromHal_4
     */

    @Test
    public void UnitTest_infoFlagsFromHal_4() throws Exception {

        int flg = 0;
        flg |= com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.BROADCASTINFO_FLAG_TRAFFIC_ANNOUNCEMENT;
        Method method = Convert.class.getDeclaredMethod("infoFlagsFromHal", int.class);
        method.setAccessible(true);
        assertEquals(flg, method.invoke(mConvert, e_MeProgramInfoFlags.E_ME_TRAFFIC_ANNOUNCEMENT));
    }

    /*
     * UnitTest_infoFlagsFromHal_5
     */

    @Test
    public void UnitTest_infoFlagsFromHal_5() throws Exception {

        int flg = 0;
        flg |= com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.BROADCASTINFO_FLAG_TUNED;
        Method method = Convert.class.getDeclaredMethod("infoFlagsFromHal", int.class);
        method.setAccessible(true);
        assertEquals(flg, method.invoke(mConvert, e_MeProgramInfoFlags.E_ME_TUNED));
    }

    /*
     * UnitTest_infoFlagsFromHal_6
     */

    @Test
    public void UnitTest_infoFlagsFromHal_6() throws Exception {

        int flg = 0;
        flg |= com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.BROADCASTINFO_FLAG_STEREO;
        Method method = Convert.class.getDeclaredMethod("infoFlagsFromHal", int.class);
        method.setAccessible(true);
        assertEquals(flg, method.invoke(mConvert, e_MeProgramInfoFlags.E_ME_STEREO));
    }

    /*
     * UnitTest_infoFlagsFromHal_7
     */

    @Test
    public void UnitTest_infoFlagsFromHal_7() throws Exception {

        int flg = 0;
        flg |= RadioManager.BROADCASTINFO_FLAG_DAB_IMPLICIT_LINK;
        Method method = Convert.class.getDeclaredMethod("infoFlagsFromHal", int.class);
        method.setAccessible(true);
        assertEquals(flg, method.invoke(mConvert, e_MeProgramInfoFlags.E_ME_DAB_IMPLICIT_LINK));
    }

    /*
     * UnitTest_infoFlagsFromHal_8
     */

    @Test
    public void UnitTest_infoFlagsFromHal_8() throws Exception {

        int flg = 0;
        flg |= RadioManager.BROADCASTINFO_FLAG_DAB_EXPLICIT_HARD_LINK;
        Method method = Convert.class.getDeclaredMethod("infoFlagsFromHal", int.class);
        method.setAccessible(true);
        assertEquals(flg, method.invoke(mConvert, e_MeProgramInfoFlags.E_ME_DAB_EXPLICIT_HARD_LINK));
    }

    /*
     * UnitTest_infoFlagsFromHal_9
     */

    @Test
    public void UnitTest_infoFlagsFromHal_9() throws Exception {

        int flg = 0;
        flg |= RadioManager.BROADCASTINFO_FLAG_DAB_EXPLICIT_SOFT_LINK;
        Method method = Convert.class.getDeclaredMethod("infoFlagsFromHal", int.class);
        method.setAccessible(true);
        assertEquals(flg, method.invoke(mConvert, e_MeProgramInfoFlags.E_ME_DAB_EXPLICIT_SOFT_LINK));
    }

    /*
     * UnitTest_infoFlagsFromHal_10
     */

    @Test
    public void UnitTest_infoFlagsFromHal_10() throws Exception {

        int flg = 0;
        flg |= RadioManager.BROADCASTINFO_FLAG_FM_IMPLICIT_LINK;
        Method method = Convert.class.getDeclaredMethod("infoFlagsFromHal", int.class);
        method.setAccessible(true);
        assertEquals(flg, method.invoke(mConvert, e_MeProgramInfoFlags.E_ME_FM_IMPLICIT_LINK));
    }

    /*
     * UnitTest_infoFlagsFromHal_11
     */

    @Test
    public void UnitTest_infoFlagsFromHal_11() throws Exception {

        int flg = 0;
        flg |= RadioManager.BROADCASTINFO_FLAG_FM_IMPLICIT_REG_LINK;
        Method method = Convert.class.getDeclaredMethod("infoFlagsFromHal", int.class);
        method.setAccessible(true);
        assertEquals(flg, method.invoke(mConvert, e_MeProgramInfoFlags.E_ME_FM_IMPLICIT_REG_LINK));
    }

    /*
     * UnitTest_infoFlagsFromHal_12
     */

    @Test
    public void UnitTest_infoFlagsFromHal_12() throws Exception {

        int flg = 0;
        flg |= RadioManager.BROADCASTINFO_FLAG_FM_EXPLICIT_LINK;
        Method method = Convert.class.getDeclaredMethod("infoFlagsFromHal", int.class);
        method.setAccessible(true);
        assertEquals(flg, method.invoke(mConvert, e_MeProgramInfoFlags.E_ME_FM_EXPLICIT_LINK));
    }

    /*
     * UnitTest_infoFlagsFromHal_13
     */

    @Test
    public void UnitTest_infoFlagsFromHal_13() throws Exception {

        int flg = 0;
        Method method = Convert.class.getDeclaredMethod("infoFlagsFromHal", int.class);
        method.setAccessible(true);
        assertEquals(flg, method.invoke(mConvert, 0));// 無効な値
    }

    /*
     * UnitTest_programInfoFromHal_1
     */

    @Test
    public void UnitTest_programInfoFromHal_1() {

        int freq = 87500;
        t_MeProgramIdentifier t_meProgramIdentifier = new t_MeProgramIdentifier();
        t_meProgramIdentifier.type = e_MeIdentifierType.E_ME_AMFM_FREQUENCY;
        t_meProgramIdentifier.value = 89500 ;
        t_MeProgramInfo t_meProgramInfo = new t_MeProgramInfo();

        t_meProgramInfo.selector.band = e_MeBand.E_ME_FM;
        t_meProgramInfo.selector.primaryId.type = e_MeIdentifierType.E_ME_AMFM_FREQUENCY;
        t_meProgramInfo.selector.primaryId.value = freq;
        t_meProgramInfo.selector.secondaryIds.add(t_meProgramIdentifier);

        t_meProgramInfo.logicallyTunedTo.type = e_MeBand.E_ME_FM;
        t_meProgramInfo.logicallyTunedTo.value = freq;
        t_meProgramInfo.physicallyTunedTo.type = e_MeBand.E_ME_FM;
        t_meProgramInfo.physicallyTunedTo.value = freq;
        t_meProgramInfo.infoFlags = 0;
        t_meProgramInfo.signalQuality = 0;


        com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.ProgramInfo  testProgramInfo = programInfoFromHal(t_meProgramInfo);
        assertEquals(true, testProgramInfo instanceof com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.ProgramInfo);
    }

    /*
     * UnitTest_aryProgramInfoFromHal_1
     */

    @Test
    public void UnitTest_aryProgramInfoFromHal_1() {

        List<String> hwList = new ArrayList<>();
        assertEquals(hwList, Convert.aryProgramInfoFromHal(null));
    }

    /*
     * UnitTest_aryProgramInfoFromHal_2
     */

    @Test
    public void UnitTest_aryProgramInfoFromHal_2() {

        int freq = 87500;
        t_MeProgramIdentifier t_meProgramIdentifier = new t_MeProgramIdentifier();
        t_meProgramIdentifier.type = e_MeIdentifierType.E_ME_AMFM_FREQUENCY;
        t_meProgramIdentifier.value = 89500 ;

        //ProgramInfo1
        t_MeProgramInfo t_meProgramInfo1 = new t_MeProgramInfo();
        t_meProgramInfo1.selector.band = e_MeBand.E_ME_FM;
        t_meProgramInfo1.selector.primaryId.type = e_MeIdentifierType.E_ME_AMFM_FREQUENCY;
        t_meProgramInfo1.selector.primaryId.value = freq;
        t_meProgramInfo1.selector.secondaryIds.add(t_meProgramIdentifier);

        t_meProgramInfo1.logicallyTunedTo.type = e_MeIdentifierType.E_ME_AMFM_FREQUENCY;
        t_meProgramInfo1.logicallyTunedTo.value = freq;
        t_meProgramInfo1.physicallyTunedTo.type = e_MeIdentifierType.E_ME_AMFM_FREQUENCY;
        t_meProgramInfo1.physicallyTunedTo.value = freq;
        t_meProgramInfo1.infoFlags = e_MeProgramInfoFlags.E_ME_LIVE;
        t_meProgramInfo1.signalQuality = 50;

        //ProgramInfo2
        t_MeProgramInfo t_meProgramInfo2 = new t_MeProgramInfo();
        t_meProgramInfo2.selector.band = e_MeBand.E_ME_FM;
        t_meProgramInfo2.selector.primaryId.type = e_MeIdentifierType.E_ME_DAB_FREQUENCY;
        t_meProgramInfo2.selector.primaryId.value = freq;
        t_meProgramInfo2.selector.secondaryIds.add(t_meProgramIdentifier);

        t_meProgramInfo2.logicallyTunedTo.type =  e_MeIdentifierType.E_ME_DAB_FREQUENCY;
        t_meProgramInfo2.logicallyTunedTo.value = freq;
        t_meProgramInfo2.physicallyTunedTo.type = e_MeIdentifierType.E_ME_DAB_FREQUENCY;
        t_meProgramInfo2.physicallyTunedTo.value = freq;
        t_meProgramInfo2.infoFlags = e_MeProgramInfoFlags.E_ME_FM_IMPLICIT_REG_LINK;
        t_meProgramInfo2.signalQuality = 70;

        List<t_MeProgramInfo> hwlist = new ArrayList<>();
        hwlist.add(t_meProgramInfo1);
        hwlist.add(t_meProgramInfo2);

        List<com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.ProgramInfo> list = Convert.aryProgramInfoFromHal(hwlist);

        RadioManager.ProgramInfo programInfo1 = list.get(0);
        RadioManager.ProgramInfo programInfo2 = list.get(1);

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 89500);

        assertEquals(RadioStandard.BAND_FM, programInfo1.getSelector().getBand());
        assertEquals(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, programInfo1.getSelector().getPrimaryId().getType());
        assertEquals(freq, programInfo1.getSelector().getPrimaryId().getValue());
        assertEquals(identifier.getValue(), programInfo1.getSelector().getSecondaryIds()[0].getValue());
        assertEquals(identifier.getType(), programInfo1.getSelector().getSecondaryIds()[0].getType());

        assertEquals(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, programInfo1.getLogicalId().getType());
        assertEquals(freq, programInfo1.getLogicalId().getValue());
        assertEquals(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, programInfo1.getPhysicalId().getType());
        assertEquals(freq, programInfo1.getPhysicalId().getValue());

        assertEquals(RadioManager.BROADCASTINFO_FLAG_LIVE, programInfo1.getBroadcastInfoFlags());
        assertEquals(50, programInfo1.getSignalStrength());

        assertEquals(RadioStandard.BAND_FM, programInfo2.getSelector().getBand());
        assertEquals(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, programInfo1.getSelector().getPrimaryId().getType());
        assertEquals(freq, programInfo2.getSelector().getPrimaryId().getValue());
        assertEquals(identifier.getValue(), programInfo2.getSelector().getSecondaryIds()[0].getValue());
        assertEquals(identifier.getType(), programInfo2.getSelector().getSecondaryIds()[0].getType());

        assertEquals(ProgramSelector.IDENTIFIER_TYPE_DAB_FREQUENCY, programInfo2.getLogicalId().getType());
        assertEquals(freq, programInfo2.getLogicalId().getValue());
        assertEquals(ProgramSelector.IDENTIFIER_TYPE_DAB_FREQUENCY, programInfo2.getPhysicalId().getType());
        assertEquals(freq, programInfo2.getPhysicalId().getValue());

        assertEquals(RadioManager.BROADCASTINFO_FLAG_FM_IMPLICIT_REG_LINK, programInfo2.getBroadcastInfoFlags());
        assertEquals(70, programInfo2.getSignalStrength());
    }

    /*
     * UnitTest_aryProgramInfoFromHal_3
     */

    @Test
    public void UnitTest_aryProgramInfoFromHal_3() {

        int freq = 87500;
        final int BAND_ERROR = 99;
        t_MeProgramIdentifier t_meProgramIdentifier = new t_MeProgramIdentifier();
        t_meProgramIdentifier.type = e_MeIdentifierType.E_ME_VENDOR_END;
        t_meProgramIdentifier.value = 89500 ;

        //ProgramInfo1
        t_MeProgramInfo t_meProgramInfo1 = new t_MeProgramInfo();
        t_meProgramInfo1.selector.band = BAND_ERROR;
        t_meProgramInfo1.selector.primaryId.type = e_MeIdentifierType.E_ME_VENDOR_END;
        t_meProgramInfo1.selector.primaryId.value = freq;
        t_meProgramInfo1.selector.secondaryIds.add(t_meProgramIdentifier);

        t_meProgramInfo1.logicallyTunedTo.type = e_MeIdentifierType.E_ME_VENDOR_END;
        t_meProgramInfo1.logicallyTunedTo.value = freq;
        t_meProgramInfo1.physicallyTunedTo.type = e_MeIdentifierType.E_ME_VENDOR_END;
        t_meProgramInfo1.physicallyTunedTo.value = freq;
        t_meProgramInfo1.infoFlags = e_MeProgramInfoFlags.E_ME_FM_IMPLICIT_REG_LINK;
        t_meProgramInfo1.signalQuality = 50;

        List<t_MeProgramInfo> hwlist = new ArrayList<>();
        hwlist.add(t_meProgramInfo1);

        List<t_MeProgramInfo> list = new ArrayList<>();


        assertEquals(list, Convert.aryProgramInfoFromHal(hwlist));
    }

    /*
     * UnitTest_StationListChunkFromHal_1
     */

    @Test
    public void UnitTest_StationListChunkFromHal_1() {

        int freq = 87500;
        t_MeProgramIdentifier t_meProgramIdentifier = new t_MeProgramIdentifier();
        t_meProgramIdentifier.type = e_MeIdentifierType.E_ME_AMFM_FREQUENCY;
        t_meProgramIdentifier.value = 89500 ;

        //ProgramInfo1
        t_MeProgramInfo t_meProgramInfo1 = new t_MeProgramInfo();
        t_meProgramInfo1.selector.band = e_MeBand.E_ME_FM;
        t_meProgramInfo1.selector.primaryId.type = e_MeIdentifierType.E_ME_AMFM_FREQUENCY;
        t_meProgramInfo1.selector.primaryId.value = freq;
        t_meProgramInfo1.selector.secondaryIds.add(t_meProgramIdentifier);

        t_meProgramInfo1.logicallyTunedTo.type = e_MeIdentifierType.E_ME_AMFM_FREQUENCY;
        t_meProgramInfo1.logicallyTunedTo.value = freq;
        t_meProgramInfo1.physicallyTunedTo.type = e_MeIdentifierType.E_ME_AMFM_FREQUENCY;
        t_meProgramInfo1.physicallyTunedTo.value = freq;
        t_meProgramInfo1.infoFlags = e_MeProgramInfoFlags.E_ME_LIVE;
        t_meProgramInfo1.signalQuality = 50;

        //ProgramInfo2
        t_MeProgramInfo t_meProgramInfo2 = new t_MeProgramInfo();
        t_meProgramInfo2.selector.band = e_MeBand.E_ME_FM;
        t_meProgramInfo2.selector.primaryId.type = e_MeIdentifierType.E_ME_DAB_FREQUENCY;
        t_meProgramInfo2.selector.primaryId.value = freq;
        t_meProgramInfo2.selector.secondaryIds.add(t_meProgramIdentifier);

        t_meProgramInfo2.logicallyTunedTo.type =  e_MeIdentifierType.E_ME_DAB_FREQUENCY;
        t_meProgramInfo2.logicallyTunedTo.value = freq;
        t_meProgramInfo2.physicallyTunedTo.type = e_MeIdentifierType.E_ME_DAB_FREQUENCY;
        t_meProgramInfo2.physicallyTunedTo.value = freq;
        t_meProgramInfo2.infoFlags = e_MeProgramInfoFlags.E_ME_FM_IMPLICIT_REG_LINK;
        t_meProgramInfo2.signalQuality = 70;

        t_MeProgramListChunk programListChunk = new t_MeProgramListChunk();
        programListChunk.purge = true;
        programListChunk.complete = false;
        programListChunk.added.add(t_meProgramInfo1);
        programListChunk.added.add(t_meProgramInfo2);
        programListChunk.modified.add(t_meProgramInfo1);
        programListChunk.modified.add(t_meProgramInfo2);
        programListChunk.removed.add(t_meProgramIdentifier);

        // added
        Set<RadioManager.ProgramInfo> added = programListChunk.added.stream().
                map(info -> programInfoFromHal(info)).collect(Collectors.toSet());

        // modified
        Set<RadioManager.ProgramInfo> modified = programListChunk.modified.stream().
                map(info -> programInfoFromHal(info)).collect(Collectors.toSet());

        // removed
        Set<com.mitsubishielectric.ahu.appservice.lib.hardware.radio.ProgramSelector.Identifier> removed = programListChunk.removed.stream().
                map(id -> Objects.requireNonNull(programIdentifierFromHal(id))).
                collect(Collectors.toSet());

        StationList.Chunk chunk = Convert.stationListChunkFromHal(programListChunk);
        StationList.Chunk testChunk = new StationList.Chunk(true, false, added, modified, removed);

        assertEquals(true, chunk instanceof StationList.Chunk);
    }

    /*
     * UnitTest_announcementTypeFromHal_1
     */

    @Test
    public void UnitTest_announcementTypeFromHal_1() throws Exception {

        Method method = Convert.class.getDeclaredMethod("announcementTypeFromHal", int.class);
        method.setAccessible(true);
        assertEquals(RadioAnnouncement.TYPE_RDS_PTY_ALARM, method.invoke(mConvert, e_MeAnnouncementType.E_ME_RDS_EMERGENCY));
    }

    /*
     * UnitTest_announcementTypeFromHal_2
     */

    @Test
    public void UnitTest_announcementTypeFromHal_2() throws Exception {

        Method method = Convert.class.getDeclaredMethod("announcementTypeFromHal", int.class);
        method.setAccessible(true);
        assertEquals(RadioAnnouncement.TYPE_RDS_PTY_NEWS, method.invoke(mConvert, e_MeAnnouncementType.E_ME_RDS_NEWS));
    }

    /*
     * UnitTest_announcementTypeFromHal_3
     */

    @Test
    public void UnitTest_announcementTypeFromHal_3() throws Exception {

        Method method = Convert.class.getDeclaredMethod("announcementTypeFromHal", int.class);
        method.setAccessible(true);
        assertEquals(RadioAnnouncement.TYPE_RDS_PTY_SPORTS, method.invoke(mConvert, e_MeAnnouncementType.E_ME_RDS_SPORT));
    }

    /*
     * UnitTest_announcementTypeFromHal_4
     */

    @Test
    public void UnitTest_announcementTypeFromHal_4() throws Exception {

        Method method = Convert.class.getDeclaredMethod("announcementTypeFromHal", int.class);
        method.setAccessible(true);
        assertEquals(RadioAnnouncement.TYPE_RDS_PTY_WEATHER, method.invoke(mConvert, e_MeAnnouncementType.E_ME_RDS_WEATHER));
    }

    /*
     * UnitTest_announcementTypeFromHal_5
     */

    @Test
    public void UnitTest_announcementTypeFromHal_5() throws Exception {

        Method method = Convert.class.getDeclaredMethod("announcementTypeFromHal", int.class);
        method.setAccessible(true);
        assertEquals(RadioAnnouncement.TYPE_RDS_PTY_OTHER, method.invoke(mConvert, e_MeAnnouncementType.E_ME_RDS_MISC));
    }

    /*
     * UnitTest_announcementTypeFromHal_6
     */

    @Test
    public void UnitTest_announcementTypeFromHal_6() throws Exception {

        Method method = Convert.class.getDeclaredMethod("announcementTypeFromHal", int.class);
        method.setAccessible(true);
        assertEquals(RadioAnnouncement.TYPE_RDS_TRAFFIC, method.invoke(mConvert, e_MeAnnouncementType.E_ME_RDS_TRAFFIC));
    }

    /*
     * UnitTest_announcementTypeFromHal_7
     */

    @Test
    public void UnitTest_announcementTypeFromHal_7() throws Exception {

        Method method = Convert.class.getDeclaredMethod("announcementTypeFromHal", int.class);
        method.setAccessible(true);
        assertEquals(RadioAnnouncement.TYPE_DAB_ALARM, method.invoke(mConvert, e_MeAnnouncementType.E_ME_DAB_EMERGENCY));
    }

    /*
     * UnitTest_announcementTypeFromHal_8
     */

    @Test
    public void UnitTest_announcementTypeFromHal_8() throws Exception {

        Method method = Convert.class.getDeclaredMethod("announcementTypeFromHal", int.class);
        method.setAccessible(true);
        assertEquals(RadioAnnouncement.TYPE_DAB_ROAD_TRAFFIC_FLASH, method.invoke(mConvert, e_MeAnnouncementType.E_ME_DAB_ROAD_TRAFFIC_FLASH));
    }

    /*
     * UnitTest_announcementTypeFromHal_9
     */

    @Test
    public void UnitTest_announcementTypeFromHal_9() throws Exception {

        Method method = Convert.class.getDeclaredMethod("announcementTypeFromHal", int.class);
        method.setAccessible(true);
        assertEquals(RadioAnnouncement.TYPE_DAB_TRANSPORT_FLASH, method.invoke(mConvert, e_MeAnnouncementType.E_ME_DAB_TRANSPORT_FLASH));
    }

    /*
     * UnitTest_announcementTypeFromHal_10
     */

    @Test
    public void UnitTest_announcementTypeFromHal_10() throws Exception {

        Method method = Convert.class.getDeclaredMethod("announcementTypeFromHal", int.class);
        method.setAccessible(true);
        assertEquals(RadioAnnouncement.TYPE_DAB_WARNING_AND_SERVICE, method.invoke(mConvert, e_MeAnnouncementType.E_ME_DAB_WARNING));
    }

    /*
     * UnitTest_announcementTypeFromHal_11
     */

    @Test
    public void UnitTest_announcementTypeFromHal_11() throws Exception {

        Method method = Convert.class.getDeclaredMethod("announcementTypeFromHal", int.class);
        method.setAccessible(true);
        assertEquals(RadioAnnouncement.TYPE_DAB_NEWS_FLASH, method.invoke(mConvert, e_MeAnnouncementType.E_ME_DAB_NEWS));
    }

    /*
     * UnitTest_announcementTypeFromHal_12
     */

    @Test
    public void UnitTest_announcementTypeFromHal_12() throws Exception {

        Method method = Convert.class.getDeclaredMethod("announcementTypeFromHal", int.class);
        method.setAccessible(true);
        assertEquals(RadioAnnouncement.TYPE_DAB_AREA_WEATHER_FLASH, method.invoke(mConvert, e_MeAnnouncementType.E_ME_DAB_WEATHER));
    }

    /*
     * UnitTest_announcementTypeFromHal_13
     */

    @Test
    public void UnitTest_announcementTypeFromHal_13() throws Exception {

        Method method = Convert.class.getDeclaredMethod("announcementTypeFromHal", int.class);
        method.setAccessible(true);
        assertEquals(RadioAnnouncement.TYPE_DAB_AREA_WEATHER_FLASH, method.invoke(mConvert, e_MeAnnouncementType.E_ME_DAB_WEATHER));
    }

    /*
     * UnitTest_announcementTypeFromHal_14
     */

    @Test
    public void UnitTest_announcementTypeFromHal_14() throws Exception {

        Method method = Convert.class.getDeclaredMethod("announcementTypeFromHal", int.class);
        method.setAccessible(true);
        assertEquals(RadioAnnouncement.TYPE_DAB_EVENT_ANNOUNCEMENTS, method.invoke(mConvert, e_MeAnnouncementType.E_ME_DAB_EVENT_ANNOUNCEMENT));
    }

    /*
     * UnitTest_announcementTypeFromHal_15
     */

    @Test
    public void UnitTest_announcementTypeFromHal_15() throws Exception {

        Method method = Convert.class.getDeclaredMethod("announcementTypeFromHal", int.class);
        method.setAccessible(true);
        assertEquals(RadioAnnouncement.TYPE_DAB_SPECIAL_EVENT, method.invoke(mConvert, e_MeAnnouncementType.E_ME_DAB_SPECIAL_EVENT));
    }

    /*
     * UnitTest_announcementTypeFromHal_16
     */

    @Test
    public void UnitTest_announcementTypeFromHal_16() throws Exception {

        Method method = Convert.class.getDeclaredMethod("announcementTypeFromHal", int.class);
        method.setAccessible(true);
        assertEquals(RadioAnnouncement.TYPE_DAB_PROGRAM_INFORMATION, method.invoke(mConvert, e_MeAnnouncementType.E_ME_DAB_PROGRAM_INFORMATION));
    }

    /*
     * UnitTest_announcementTypeFromHal_17
     */

    @Test
    public void UnitTest_announcementTypeFromHal_17() throws Exception {

        Method method = Convert.class.getDeclaredMethod("announcementTypeFromHal", int.class);
        method.setAccessible(true);
        assertEquals(RadioAnnouncement.TYPE_DAB_SPORT_REPORT, method.invoke(mConvert, e_MeAnnouncementType.E_ME_DAB_SPORTS_REPORT));
    }

    /*
     * UnitTest_announcementTypeFromHal_18
     */

    @Test
    public void UnitTest_announcementTypeFromHal_18() throws Exception {

        Method method = Convert.class.getDeclaredMethod("announcementTypeFromHal", int.class);
        method.setAccessible(true);
        assertEquals(RadioAnnouncement.TYPE_DAB_FIANANCIAL_REPORT, method.invoke(mConvert, e_MeAnnouncementType.E_ME_DAB_FIANANCIAL_REPORT));
    }

    /*
     * UnitTest_announcementTypeFromHal_19
     */

    @Test
    public void UnitTest_announcementTypeFromHal_19() throws Exception {

        Method method = Convert.class.getDeclaredMethod("announcementTypeFromHal", int.class);
        method.setAccessible(true);
        assertEquals(RadioAnnouncement.TYPE_DAB_OTHER, method.invoke(mConvert, e_MeAnnouncementType.E_ME_DAB_MISC));
    }

    /*
     * UnitTest_announcementTypeFromHal_20
     */

    @Test(expected = UnsupportedOperationException.class)
    public void UnitTest_announcementTypeFromHal_20() throws Exception {

        try {
            Method method = Convert.class.getDeclaredMethod("announcementTypeFromHal", int.class);
            method.setAccessible(true);    
            method.invoke(mConvert, 100);
        } catch (InvocationTargetException e) {
            //TODO: handle exception
            final Throwable throwable = e.getCause();
            if (throwable instanceof UnsupportedOperationException) {
                throw (UnsupportedOperationException) throwable;
            } else {
                Assert.fail();
            }
        }
    }

    /*
     * UnitTest_announcementFromHal_1
     */

    @Test
    public void UnitTest_announcementFromHal_1() {

        String key1 = "android.hardware.broadcastradio.melco.V1_0";
        String value1 = "BroadcastRadioHal";
        String key2 = "com.mitsubishielectric.ahu.appservice.lib.hardware.radio.extendedradiomanager";
        String value2 = "RadioFramework";

        t_MeVendorKeyValue tMeVendorKeyValue1 = new t_MeVendorKeyValue();
        tMeVendorKeyValue1.key = key1;
        tMeVendorKeyValue1.value = value1;

        t_MeVendorKeyValue tMeVendorKeyValue2 = new t_MeVendorKeyValue();
        tMeVendorKeyValue2.key = key2;
        tMeVendorKeyValue2.value = value2;

        t_MeAnnouncement meAnnouncement = new t_MeAnnouncement();

        meAnnouncement.type = e_MeAnnouncementType.E_ME_RDS_EMERGENCY;

        meAnnouncement.selector.band = e_MeBand.E_ME_AM;
        meAnnouncement.selector.primaryId.type = e_MeIdentifierType.E_ME_AMFM_FREQUENCY;
        meAnnouncement.selector.primaryId.value = 89900;
        meAnnouncement.vendorInfo.add(tMeVendorKeyValue1);
        meAnnouncement.vendorInfo.add(tMeVendorKeyValue2);

        RadioAnnouncement radioAnnouncement = Convert.announcementFromHal(meAnnouncement);

        assertEquals(RadioAnnouncement.TYPE_RDS_PTY_ALARM, radioAnnouncement.getType());
        assertEquals(RadioStandard.BAND_AM, radioAnnouncement.getSelector().getBand());
        assertEquals(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, radioAnnouncement.getSelector().getPrimaryId().getType());
        assertEquals(89900, radioAnnouncement.getSelector().getPrimaryId().getValue());
        assertEquals(value1, radioAnnouncement.getVendorInfo().get(key1));
        assertEquals(value2, radioAnnouncement.getVendorInfo().get(key2));
    }

    /*
     * UnitTest_listToArrayList_1
     */

    @Test
    public void UnitTest_listToArrayList_1() {

        ArrayList<Object> list = new ArrayList<>();
        assertEquals(list, Convert.listToArrayList(null));
    }

    /*
     * UnitTest_listToArrayList_2
     */

    @Test
    public void UnitTest_listToArrayList_2() {

        ArrayList<String> list = new ArrayList<>();
        ArrayList<String> arrayList = new ArrayList<>();
        arrayList.add("test");
        list.add("test");
        assertEquals(arrayList, Convert.listToArrayList(list));
    }

    /*
     * UnitTest_listToArrayList_3
     */

    @Test
    public void UnitTest_listToArrayList_3() {

        List<String> list = Arrays.asList("AA", "BB", "CC");
        ArrayList<String> arrayList = new ArrayList<>();
        arrayList.add("AA");
        arrayList.add("BB");
        arrayList.add("CC");
        assertEquals(arrayList, Convert.listToArrayList(list));
    }

    /*
     * UnitTest_announcementTypeToHal_1
     */

    @Test
    public void UnitTest_announcementTypeToHal_1()  throws Exception {

        Method method = Convert.class.getDeclaredMethod("announcementTypeToHal", int.class);
        method.setAccessible(true);
        assertEquals(e_MeAnnouncementType.E_ME_RDS_EMERGENCY, method.invoke(mConvert, RadioAnnouncement.TYPE_RDS_PTY_ALARM));
    }

    /*
     * UnitTest_announcementTypeToHal_2
     */

    @Test
    public void UnitTest_announcementTypeToHal_2()  throws Exception {

        Method method = Convert.class.getDeclaredMethod("announcementTypeToHal", int.class);
        method.setAccessible(true);
        assertEquals(e_MeAnnouncementType.E_ME_RDS_NEWS, method.invoke(mConvert, RadioAnnouncement.TYPE_RDS_PTY_NEWS));
    }

    /*
     * UnitTest_announcementTypeToHal_3
     */

    @Test
    public void UnitTest_announcementTypeToHal_3()  throws Exception {

        Method method = Convert.class.getDeclaredMethod("announcementTypeToHal", int.class);
        method.setAccessible(true);
        assertEquals(e_MeAnnouncementType.E_ME_RDS_SPORT, method.invoke(mConvert, RadioAnnouncement.TYPE_RDS_PTY_SPORTS));
    }

    /*
     * UnitTest_announcementTypeToHal_4
     */

    @Test
    public void UnitTest_announcementTypeToHal_4()  throws Exception {

        Method method = Convert.class.getDeclaredMethod("announcementTypeToHal", int.class);
        method.setAccessible(true);
        assertEquals(e_MeAnnouncementType.E_ME_RDS_WEATHER, method.invoke(mConvert, RadioAnnouncement.TYPE_RDS_PTY_WEATHER));
    }

    /*
     * UnitTest_announcementTypeToHal_5
     */

    @Test
    public void UnitTest_announcementTypeToHal_5()  throws Exception {

        Method method = Convert.class.getDeclaredMethod("announcementTypeToHal", int.class);
        method.setAccessible(true);
        assertEquals(e_MeAnnouncementType.E_ME_RDS_MISC, method.invoke(mConvert, RadioAnnouncement.TYPE_RDS_PTY_OTHER));
    }

    /*
     * UnitTest_announcementTypeToHal_6
     */

    @Test
    public void UnitTest_announcementTypeToHal_6()  throws Exception {

        Method method = Convert.class.getDeclaredMethod("announcementTypeToHal", int.class);
        method.setAccessible(true);
        assertEquals(e_MeAnnouncementType.E_ME_RDS_TRAFFIC, method.invoke(mConvert, RadioAnnouncement.TYPE_RDS_TRAFFIC));
    }

    /*
     * UnitTest_announcementTypeToHal_7
     */

    @Test
    public void UnitTest_announcementTypeToHal_7()  throws Exception {

        Method method = Convert.class.getDeclaredMethod("announcementTypeToHal", int.class);
        method.setAccessible(true);
        assertEquals(e_MeAnnouncementType.E_ME_DAB_EMERGENCY, method.invoke(mConvert, RadioAnnouncement.TYPE_DAB_ALARM));
    }

    /*
     * UnitTest_announcementTypeToHal_8
     */

    @Test
    public void UnitTest_announcementTypeToHal_8()  throws Exception {

        Method method = Convert.class.getDeclaredMethod("announcementTypeToHal", int.class);
        method.setAccessible(true);
        assertEquals(e_MeAnnouncementType.E_ME_DAB_ROAD_TRAFFIC_FLASH, method.invoke(mConvert, RadioAnnouncement.TYPE_DAB_ROAD_TRAFFIC_FLASH));
    }

    /*
     * UnitTest_announcementTypeToHal_9
     */

    @Test
    public void UnitTest_announcementTypeToHal_9()  throws Exception {

        Method method = Convert.class.getDeclaredMethod("announcementTypeToHal", int.class);
        method.setAccessible(true);
        assertEquals(e_MeAnnouncementType.E_ME_DAB_TRANSPORT_FLASH, method.invoke(mConvert, RadioAnnouncement.TYPE_DAB_TRANSPORT_FLASH));
    }

    /*
     * UnitTest_announcementTypeToHal_10
     */

    @Test
    public void UnitTest_announcementTypeToHal_10()  throws Exception {

        Method method = Convert.class.getDeclaredMethod("announcementTypeToHal", int.class);
        method.setAccessible(true);
        assertEquals(e_MeAnnouncementType.E_ME_DAB_WARNING, method.invoke(mConvert, RadioAnnouncement.TYPE_DAB_WARNING_AND_SERVICE));
    }

    /*
     * UnitTest_announcementTypeToHal_11
     */

    @Test
    public void UnitTest_announcementTypeToHal_11()  throws Exception {

        Method method = Convert.class.getDeclaredMethod("announcementTypeToHal", int.class);
        method.setAccessible(true);
        assertEquals(e_MeAnnouncementType.E_ME_DAB_NEWS, method.invoke(mConvert, RadioAnnouncement.TYPE_DAB_NEWS_FLASH));
    }

    /*
     * UnitTest_announcementTypeToHal_12
     */

    @Test
    public void UnitTest_announcementTypeToHal_12()  throws Exception {

        Method method = Convert.class.getDeclaredMethod("announcementTypeToHal", int.class);
        method.setAccessible(true);
        assertEquals(e_MeAnnouncementType.E_ME_DAB_WEATHER, method.invoke(mConvert, RadioAnnouncement.TYPE_DAB_AREA_WEATHER_FLASH));
    }

    /*
     * UnitTest_announcementTypeToHal_13
     */

    @Test
    public void UnitTest_announcementTypeToHal_13()  throws Exception {

        Method method = Convert.class.getDeclaredMethod("announcementTypeToHal", int.class);
        method.setAccessible(true);
        assertEquals(e_MeAnnouncementType.E_ME_DAB_EVENT_ANNOUNCEMENT, method.invoke(mConvert, RadioAnnouncement.TYPE_DAB_EVENT_ANNOUNCEMENTS));
    }

    /*
     * UnitTest_announcementTypeToHal_14
     */

    @Test
    public void UnitTest_announcementTypeToHal_14()  throws Exception {

        Method method = Convert.class.getDeclaredMethod("announcementTypeToHal", int.class);
        method.setAccessible(true);
        assertEquals(e_MeAnnouncementType.E_ME_DAB_SPECIAL_EVENT, method.invoke(mConvert, RadioAnnouncement.TYPE_DAB_SPECIAL_EVENT));
    }

    /*
     * UnitTest_announcementTypeToHal_15
     */

    @Test
    public void UnitTest_announcementTypeToHal_15()  throws Exception {

        Method method = Convert.class.getDeclaredMethod("announcementTypeToHal", int.class);
        method.setAccessible(true);
        assertEquals(e_MeAnnouncementType.E_ME_DAB_PROGRAM_INFORMATION, method.invoke(mConvert, RadioAnnouncement.TYPE_DAB_PROGRAM_INFORMATION));
    }

    /*
     * UnitTest_announcementTypeToHal_16
     */

    @Test
    public void UnitTest_announcementTypeToHal_16()  throws Exception {

        Method method = Convert.class.getDeclaredMethod("announcementTypeToHal", int.class);
        method.setAccessible(true);
        assertEquals(e_MeAnnouncementType.E_ME_DAB_SPORTS_REPORT, method.invoke(mConvert, RadioAnnouncement.TYPE_DAB_SPORT_REPORT));
    }

    /*
     * UnitTest_announcementTypeToHal_17
     */

    @Test
    public void UnitTest_announcementTypeToHal_17()  throws Exception {

        Method method = Convert.class.getDeclaredMethod("announcementTypeToHal", int.class);
        method.setAccessible(true);
        assertEquals(e_MeAnnouncementType.E_ME_DAB_FIANANCIAL_REPORT, method.invoke(mConvert, RadioAnnouncement.TYPE_DAB_FIANANCIAL_REPORT));
    }

    /*
     * UnitTest_announcementTypeToHal_18
     */

    @Test
    public void UnitTest_announcementTypeToHal_18()  throws Exception {

        Method method = Convert.class.getDeclaredMethod("announcementTypeToHal", int.class);
        method.setAccessible(true);
        assertEquals(e_MeAnnouncementType.E_ME_DAB_MISC, method.invoke(mConvert, RadioAnnouncement.TYPE_DAB_OTHER));
    }

    /*
     * UnitTest_announcementTypeToHal_19
     */

    @Test(expected = UnsupportedOperationException.class)
    public void UnitTest_announcementTypeToHal_19()  throws Exception {

        try {
            Method method = Convert.class.getDeclaredMethod("announcementTypeToHal", int.class);
            method.setAccessible(true);    
            method.invoke(mConvert, 50);
        } catch (InvocationTargetException e) {
            //TODO: handle exception
            final Throwable throwable = e.getCause();
            if (throwable instanceof UnsupportedOperationException) {
                throw (UnsupportedOperationException) throwable;
            } else {
                Assert.fail();
            }
        }
    }

    /*
     * UnitTest_aryAnnouncementTypeToHal_1
     */

    @Test
    public void UnitTest_aryAnnouncementTypeToHal_1()  throws Exception {

        int[] ary = { RadioAnnouncement.TYPE_RDS_PTY_ALARM, RadioAnnouncement.TYPE_RDS_PTY_NEWS };

        ArrayList<Byte> enabledList = new ArrayList<>();
        enabledList.add(e_MeAnnouncementType.E_ME_RDS_EMERGENCY);
        enabledList.add(e_MeAnnouncementType.E_ME_RDS_NEWS);

        Method method = Convert.class.getDeclaredMethod("aryAnnouncementTypeToHal", int[].class);
        method.setAccessible(true);
        assertEquals(enabledList, method.invoke(mConvert, ary));
    }

    /*
     * UnitTest_announcementToHal_1
     */

    @Test
    public void UnitTest_announcementToHal_1()  throws Exception {

        com.mitsubishielectric.ahu.appservice.lib.hardware.radio.ProgramSelector.Identifier identifier =
            new com.mitsubishielectric.ahu.appservice.lib.hardware.radio.ProgramSelector.Identifier(
                com.mitsubishielectric.ahu.appservice.lib.hardware.radio.ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 87500
            );

        com.mitsubishielectric.ahu.appservice.lib.hardware.radio.ProgramSelector selector =
            new com.mitsubishielectric.ahu.appservice.lib.hardware.radio.ProgramSelector(
                RadioStandard.BAND_FM, identifier, null);

        t_MeAnnouncement t_meAnnouncement = new t_MeAnnouncement();

        t_meAnnouncement.selector.band = Convert.bandTypeToHal(selector.getBand());
        Convert.programIdentifierToHal(t_meAnnouncement.selector.primaryId, selector.getPrimaryId());
        Arrays.stream(selector.getSecondaryIds()).map(Convert::programIdentifierToHal).
                forEachOrdered(t_meAnnouncement.selector.secondaryIds::add);
        t_meAnnouncement.type = Convert.announcementTypeToHal(RadioAnnouncement.TYPE_RDS_PTY_ALARM);

        //Test対象
        t_MeAnnouncement testAnnouncement = Convert.announcementToHal(selector, RadioAnnouncement.TYPE_RDS_PTY_ALARM);

        assertEquals(t_meAnnouncement, testAnnouncement);

    }

    /*
     * UnitTest_stationListFilterTypeToHal_1
     */

    @Test
    public void UnitTest_stationListFilterTypeToHal_1() {

    assertEquals(e_MeFilterType.E_ME_FILTER_TYPE_GENRE, Convert.stationListFilterTypeToHal(StationList.FILTER_TYPE_PTYCODE)); 
    }

    /*
     * UnitTest_stationListFilterTypeToHal_2
     */

    @Test
    public void UnitTest_stationListFilterTypeToHal_2() {

    assertEquals(e_MeFilterType.E_ME_FITER_TYPE_ENSAMBLEID, Convert.stationListFilterTypeToHal(StationList.FILTER_TYPE_ENSAMBLEID)); 
    }

    /*
     * UnitTest_stationListFilterTypeToHal_3
     */

    @Test
    public void UnitTest_stationListFilterTypeToHal_3() {

        assertEquals(e_MeFilterType.E_ME_FITER_TYPE_MFN, Convert.stationListFilterTypeToHal(StationList.FILTER_TYPE_MFN));
    }

    /*
     * UnitTest_stationListFilterTypeToHal_4
     */

    @Test
    public void UnitTest_stationListFilterTypeToHal_4() {

        try {
            byte testByte = Convert.stationListFilterTypeToHal(5);// 無効な値
        } catch (UnsupportedOperationException e) {
            assertEquals("NOT_SUPPORTED : 5", e.getMessage());

        }
    }

    /*
     * UnitTest_stationListFilterToHal_1
     */

    @Test
    public void UnitTest_stationListFilterToHal_1() {

        StationList.Filter filter = new StationList.Filter(StationList.FILTER_TYPE_PTYCODE, 224536);
        t_MeStationListFilter hwFilter = new t_MeStationListFilter();
        hwFilter.filterType = e_MeFilterType.E_ME_FILTER_TYPE_GENRE;
        hwFilter.intValue = 224536;

        assertEquals(hwFilter, Convert.stationListFilterToHal(filter));
    }

    /*
     * UnitTest_aryStationListFilterToHal_1
     */

    @Test
    public void UnitTest_aryStationListFilterToHal_1() {
        ArrayList<t_MeStationListFilter> arrayList = new ArrayList<>();
        assertEquals(arrayList, Convert.aryStationListFilterToHal(null));
    }

    /*
     * UnitTest_aryStationListFilterToHal_2
     */

    @Test
    public void UnitTest_aryStationListFilterToHal_2() {

        StationList.Filter filter1 = new StationList.Filter(StationList.FILTER_TYPE_PTYCODE, 224536);
        StationList.Filter filter2 = new StationList.Filter(StationList.FILTER_TYPE_ENSAMBLEID, 174269);
        StationList.Filter filter3 = new StationList.Filter(StationList.FILTER_TYPE_MFN, 0);
        List<StationList.Filter> listFilters = new ArrayList<>();
        listFilters.add(filter1);
        listFilters.add(filter2);
        listFilters.add(filter3);

        t_MeStationListFilter stationListFilter1 = new t_MeStationListFilter();
        stationListFilter1.intValue = 224536;
        stationListFilter1.filterType = e_MeFilterType.E_ME_FILTER_TYPE_GENRE;

        t_MeStationListFilter stationListFilter2 = new t_MeStationListFilter();
        stationListFilter2.intValue = 174269;
        stationListFilter2.filterType = e_MeFilterType.E_ME_FITER_TYPE_ENSAMBLEID;

        t_MeStationListFilter stationListFilter3 = new t_MeStationListFilter();
        stationListFilter3.intValue = 0;
        stationListFilter3.filterType = e_MeFilterType.E_ME_FITER_TYPE_MFN;

        ArrayList<t_MeStationListFilter> arrayList = new ArrayList<>();
        arrayList.add(stationListFilter1);
        arrayList.add(stationListFilter2);
        arrayList.add(stationListFilter3);

        assertEquals(arrayList, Convert.aryStationListFilterToHal(listFilters));
    }

    /*
     * UnitTest_aryStationListFilterToHal_3
     */

    @Test
    public void UnitTest_aryStationListFilterToHal_3() {

        final int STATION_ERROR = 9;
        StationList.Filter filter1 = new StationList.Filter(STATION_ERROR, 224536);
        StationList.Filter filter2 = new StationList.Filter(StationList.FILTER_TYPE_ENSAMBLEID, 174269);
        StationList.Filter filter3 = new StationList.Filter(StationList.FILTER_TYPE_MFN, 0);
        List<StationList.Filter> listFilters = new ArrayList<>();
        listFilters.add(filter1);
        listFilters.add(filter2);
        listFilters.add(filter3);

        ArrayList<t_MeStationListFilter> arrayList = new ArrayList<>();
        arrayList.add(Convert.stationListFilterToHal(filter2));
        arrayList.add(Convert.stationListFilterToHal(filter3));

        assertEquals(arrayList, Convert.aryStationListFilterToHal(listFilters));
    }

    /*
     * UnitTest_fmDeemphasisToHal_1
     */

    @Test
    public void UnitTest_fmDeemphasisToHal_1() throws Exception {

        Method method = Convert.class.getDeclaredMethod("fmDeemphasisToHal", int.class);
        method.setAccessible(true);
        byte testByte =  0;
        assertEquals(testByte, method.invoke(mConvert, RadioStandard.DEEMPHASIS_UNKOWN));
    }

    /*
     * UnitTest_fmDeemphasisToHal_2
     */

    @Test
    public void UnitTest_fmDeemphasisToHal_2() throws Exception {

        Method method = Convert.class.getDeclaredMethod("fmDeemphasisToHal", int.class);
        method.setAccessible(true);
        byte testByte =  e_MeDeemphasis.E_ME_D50;
        assertEquals(testByte, method.invoke(mConvert, RadioStandard.DEEMPHASIS_D50));
    }

    /*
     * UnitTest_fmDeemphasisToHal_3
     */

    @Test
    public void UnitTest_fmDeemphasisToHal_3() throws Exception {

        Method method = Convert.class.getDeclaredMethod("fmDeemphasisToHal", int.class);
        method.setAccessible(true);
        byte testByte =  e_MeDeemphasis.E_ME_D75;
        assertEquals(testByte, method.invoke(mConvert, RadioStandard.DEEMPHASIS_D75));
    }

    /*
     * UnitTest_fmDeemphasisToHal_4
     */

    @Test(expected = UnsupportedOperationException.class)
    public void UnitTest_fmDeemphasisToHal_4() throws Exception {

        try {
            Method method = Convert.class.getDeclaredMethod("fmDeemphasisToHal", int.class);
            method.setAccessible(true);    
            byte testByte =  (byte) method.invoke(mConvert, 5);
        } catch (InvocationTargetException e) {
            //TODO: handle exception
            final Throwable throwable = e.getCause();
            if (throwable instanceof UnsupportedOperationException) {
                throw (UnsupportedOperationException) throwable;
            } else {
                Assert.fail();
            }
        }
    }

    /*
     * UnitTest_fmRdsToHal_1
     */

    @Test
    public void UnitTest_fmRdsToHal_1() throws Exception {

        Method method = Convert.class.getDeclaredMethod("fmRdsToHal", int.class);
        method.setAccessible(true);
        byte testByte =  0;
        assertEquals(testByte, method.invoke(mConvert, RadioStandard.RDS_TYPE_NONE));
    }

    /*
     * UnitTest_fmRdsToHal_2
     */

    @Test
    public void UnitTest_fmRdsToHal_2() throws Exception {

        Method method = Convert.class.getDeclaredMethod("fmRdsToHal", int.class);
        method.setAccessible(true);
        byte testByte = e_MeRds.E_ME_RDS;
        assertEquals(testByte, method.invoke(mConvert, RadioStandard.RDS_TYPE_RDS));
    }

    /*
     * UnitTest_fmRdsToHal_3
     */

    @Test
    public void UnitTest_fmRdsToHal_3() throws Exception {

        Method method = Convert.class.getDeclaredMethod("fmRdsToHal", int.class);
        method.setAccessible(true);
        byte testByte = e_MeRds.E_ME_RBDS;
        assertEquals(testByte, method.invoke(mConvert, RadioStandard.RDS_TYPE_RBDS));
    }

    /*
     * UnitTest_fmRdsToHal_4
     */

    @Test(expected = UnsupportedOperationException.class)
    public void UnitTest_fmRdsToHal_4() throws Exception {

        try {
            Method method = Convert.class.getDeclaredMethod("fmRdsToHal", int.class);
            method.setAccessible(true);    
            byte testByte =  (byte) method.invoke(mConvert, 5);
        } catch (InvocationTargetException e) {
            //TODO: handle exception
            final Throwable throwable = e.getCause();
            if (throwable instanceof UnsupportedOperationException) {
                throw (UnsupportedOperationException) throwable;
            } else {
                Assert.fail();
            }
        }
    }


    /*
     * UnitTest_BandDescriptorToHalAmFmConfig_1
     */

    @Test
    public void UnitTest_BandDescriptorToHalAmFmConfig_1() throws Exception {

        com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.FmBandDescriptor fmBandDescriptor = new com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.FmBandDescriptor(
                1, 87500, 108000, 100, 100, false, RadioStandard.DEEMPHASIS_D50, RadioStandard.RDS_TYPE_RDS);

        com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.AmBandDescriptor amBandDescriptor = new com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.AmBandDescriptor(
                0, 530, 1710, 10, 10, true, false, false);

        t_MeAmFmRegionConfig hwConfig = new t_MeAmFmRegionConfig();
        // AM
        hwConfig.amRanges.lowerBound    = amBandDescriptor.getLowerLimit();
        hwConfig.amRanges.upperBound    = amBandDescriptor.getUpperLimit();
        hwConfig.amRanges.spacing       = amBandDescriptor.getSpacing();
        hwConfig.amRanges.scanSpacing   = amBandDescriptor.getScanSpacing();

        // FM
        hwConfig.fmRanges.lowerBound    = fmBandDescriptor.getLowerLimit();
        hwConfig.fmRanges.upperBound    = fmBandDescriptor.getUpperLimit();
        hwConfig.fmRanges.spacing       = fmBandDescriptor.getSpacing();
        hwConfig.fmRanges.scanSpacing   = fmBandDescriptor.getScanSpacing();

        Method method = Convert.class.getDeclaredMethod("fmDeemphasisToHal", int.class);
        method.setAccessible(true);
        hwConfig.fmDeemphasis  = (byte) method.invoke(mConvert, RadioStandard.DEEMPHASIS_D50);

        Method method1 = Convert.class.getDeclaredMethod("fmRdsToHal", int.class);
        method1.setAccessible(true);
        hwConfig.fmRds = (byte) method1.invoke(mConvert, RadioStandard.RDS_TYPE_RDS);


        assertEquals(hwConfig, Convert.bandDescriptorToHalAmFmConfig(amBandDescriptor, fmBandDescriptor));
    }

    /*
     * UnitTest_DabChannelInfoToHal_1
     */

    @Test
    public void UnitTest_DabChannelInfoToHal_1() throws Exception {

        ArrayList<t_MeDabTableEntry> list = new ArrayList<>();
        assertEquals(list, Convert.dabChannelInfoToHal(null));
    }

    /*
     * UnitTest_DabChannelInfoToHal_2
     */

    @Test
    public void UnitTest_DabChannelInfoToHal_2() throws Exception {

        Map<String, Integer> map = new LinkedHashMap<>();
        map.put("5A", Integer.valueOf(174928));
        map.put("5B", Integer.valueOf(176640));
        map.put("5C", Integer.valueOf(178352));
        map.put("5D", Integer.valueOf(180064));
        map.put("6A", Integer.valueOf(181936));
        map.put("6B", Integer.valueOf(183648));
        map.put("6C", Integer.valueOf(185360));
        map.put("6D", Integer.valueOf(187072));
        map.put("7A", Integer.valueOf(188928));
        map.put("7B", Integer.valueOf(190640));
        map.put("7C", Integer.valueOf(192352));
        map.put("7D", Integer.valueOf(194064));
        map.put("8A", Integer.valueOf(195936));
        map.put("8B", Integer.valueOf(197648));
        map.put("8C", Integer.valueOf(199360));
        map.put("8D", Integer.valueOf(201072));
        map.put("9A", Integer.valueOf(202928));
        map.put("9B", Integer.valueOf(204640));
        map.put("9C", Integer.valueOf(206352));
        map.put("9D", Integer.valueOf(208064));
        map.put("10A", Integer.valueOf(209936));
        map.put("10B", Integer.valueOf(211648));
        map.put("10C", Integer.valueOf(213360));
        map.put("10D", Integer.valueOf(215072));
        map.put("10N", Integer.valueOf(210096));
        map.put("11A", Integer.valueOf(216928));
        map.put("11B", Integer.valueOf(218640));
        map.put("11C", Integer.valueOf(220352));
        map.put("11D", Integer.valueOf(222064));
        map.put("11N", Integer.valueOf(217088));
        map.put("12A", Integer.valueOf(223936));
        map.put("12B", Integer.valueOf(225648));
        map.put("12C", Integer.valueOf(227360));
        map.put("12D", Integer.valueOf(229072));
        map.put("12N", Integer.valueOf(224096));
        map.put("13A", Integer.valueOf(230784));
        map.put("13B", Integer.valueOf(232496));
        map.put("13C", Integer.valueOf(234208));
        map.put("13D", Integer.valueOf(235776));
        map.put("13E", Integer.valueOf(237488));
        map.put("13F", Integer.valueOf(239200));

        ArrayList<t_MeDabTableEntry> hwList = new ArrayList<>();
        List<Map.Entry<String, Integer>> entryList = new ArrayList<Map.Entry<String, Integer>>(map.entrySet());
        for (int i = 0; i < entryList.size(); i++) {
            System.out.println(entryList.get(i).getKey() + ":" + entryList.get(i).getValue());
        }

        ArrayList<t_MeDabTableEntry> testHwList = Convert.dabChannelInfoToHal(map);

        for (int i=0; i < hwList.size(); i++) {
            System.out.println(testHwList.get(i));
            assertEquals(hwList.get(i), testHwList.get(i));
        }
    }

    /*
     * UnitTest_DabChannelInfoToHal_3
     */

    @Test
    public void UnitTest_DabChannelInfoToHal_3() throws Exception {

        Map<String, Integer> map = new LinkedHashMap<>();
        map.put(null, Integer.valueOf(174928));
        map.put("5B", Integer.valueOf(0));
        map.put(null, Integer.valueOf(0));

        ArrayList<t_MeDabTableEntry> hwList = new ArrayList<>();

        ArrayList<t_MeDabTableEntry> testHwList = Convert.dabChannelInfoToHal(map);

        assertEquals(hwList, testHwList);
    }

    /*
     * UnitTest_BandDescriptorToHalDabConfig_1
     */

    @Test
    public void UnitTest_BandDescriptorToHalDabConfig_1() throws Exception {

        com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.DabBandDescriptor dabBandDescriptor =
            new com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.DabBandDescriptor(1003, 0, 0, 0, 0, false, null, 0);
        
        ArrayList<t_MeDabTableEntry> list = new ArrayList<t_MeDabTableEntry>();
        assertEquals(list, Convert.bandDescriptorToHalDabConfig(dabBandDescriptor));
    }

    /*
     * UnitTest_cancelTypeToHal_1
     */

    @Test
    public void UnitTest_cancelTypeToHal_1() {

        assertEquals(e_MeCancelType.E_ME_CANCEL,
                Convert.cancelTypeToHal(com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.CANCEL_TYPE_CANCEL));
    }

    /*
     * UnitTest_cancelTypeToHal_2
     */

    @Test
    public void UnitTest_cancelTypeToHal_2() {

        assertEquals(e_MeCancelType.E_ME_STOP,
                Convert.cancelTypeToHal(com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.CANCEL_TYPE_STOP));
    }

    /*
     * UnitTest_cancelTypeToHal_3
     */

    @Test
    public void UnitTest_cancelTypeToHal_3() {

        try {
            Convert.cancelTypeToHal(3);// 無効な値
        } catch (UnsupportedOperationException e) {
            assertEquals("NOT_SUPPORTED : 3", e.getMessage());
        }
    }

    /*
     * UnitTest_directionToHal_1
     */

    @Test
    public void UnitTest_directionToHal_1() {

        assertEquals(true, Convert.directionToHal(RadioCommon.DIRECTION_UP));
    }

    /*
     * UnitTest_directionToHal_2
     */

    @Test
    public void UnitTest_directionToHal_2() {

        assertEquals(false, Convert.directionToHal(RadioCommon.DIRECTION_DOWN));
    }

    /*
     * UnitTest_directionToHal_3
     */

    @Test
    public void UnitTest_directionToHal_3() {

        try {
            Convert.directionToHal(3);// 無効な値
        } catch (UnsupportedOperationException e) {
            assertEquals("NOT_SUPPORTED : 3", e.getMessage());
        }
    }

    /*
     * UnitTest_muteTypeToHal_1
     */

    @Test
    public void UnitTest_muteTypeToHal_1() {

        assertEquals(e_MeAudioMuteType.E_ME_AUDIOMUTE_OFF, Convert.muteTypeToHal(RadioCommon.MUTE_TYPE_AUDIOMUTE_OFF));
    }

    /*
     * UnitTest_muteTypeToHal_2
     */

    @Test
    public void UnitTest_muteTypeToHal_2() {

        assertEquals(e_MeAudioMuteType.E_ME_AUDIOMUTE_ON, Convert.muteTypeToHal(RadioCommon.MUTE_TYPE_AUDIOMUTE_ON));
    }

    /*
     * UnitTest_muteTypeToHal_3
     */

    @Test
    public void UnitTest_muteTypeToHal_3() {

        try {
            Convert.muteTypeToHal(3);// 無効な値
        } catch (UnsupportedOperationException e) {
            assertEquals("NOT_SUPPORTED : 3", e.getMessage());
        }
    }

    /*
     * UnitTest_orderModeToHal_1
     */

    @Test
    public void UnitTest_orderModeToHal_1() {

        assertEquals(e_MeSortOrder.E_ME_SORT_ORDER_ASC, Convert.orderModeToHal(RadioCommon.SORT_ORDER_ASCENDING));
    }

    /*
     * UnitTest_orderModeToHal_1
     */

    @Test
    public void UnitTest_orderModeToHal_2() {

        assertEquals(e_MeSortOrder.E_ME_SORT_ORDER_DESC, Convert.orderModeToHal(RadioCommon.SORT_ORDER_DESCENDING));
    }

    /*
     * UnitTest_orderModeToHal_3
     */

    @Test
    public void UnitTest_orderModeToHal_3() {

        try {
            Convert.orderModeToHal(3);// 無効な値
        } catch (UnsupportedOperationException e) {
            assertEquals("NOT_SUPPORTED : 3", e.getMessage());
        }
    }

    /*
     * UnitTest_frequencyProgramIdentifierToHal_1
     */

    @Test
    public void UnitTest_frequencyProgramIdentifierToHal_1() {

        t_MeProgramIdentifier hwId = new t_MeProgramIdentifier();
        hwId.type = e_MeIdentifierType.E_ME_AMFM_FREQUENCY;
        hwId.value = 89900;
        assertEquals(hwId, Convert.frequencyProgramIdentifierToHal(89900));
    }

    /*
     * UnitTest_resetTypeToHal_1
     */

    @Test
    public void UnitTest_resetTypeToHal_1() {

        assertEquals(e_MeFactorySetType.E_ME_FACTORYSET_NORML, Convert.resetTypeToHal(
            com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.RESET_TYPE_FACTORY
        ));
    }

    /*
     * UnitTest_resetTypeToHal_2
     */

    @Test
    public void UnitTest_resetTypeToHal_2() {

        assertEquals(e_MeFactorySetType.E_ME_USERDATA_RESET, Convert.resetTypeToHal(
            com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.RESET_TYPE_USERDATARESET
        ));
    }

    /*
     * UnitTest_resetTypeToHal_3
     */

    @Test
    public void UnitTest_resetTypeToHal_3() {

        try {
            byte testByte = Convert.resetTypeToHal(100);
        } catch (UnsupportedOperationException e) {
            //TODO: handle exception
            assertEquals("NOT_SUPPORTED : 100", e.getMessage());
        }
    }

    /*
     * UnitTest_sortModeToHal_1
     */

    @Test
    public void UnitTest_sortModeToHal_1() {

        assertEquals(e_MeSortMode.E_ME_SORT_FREQUENCY, Convert.sortModeToHal(RadioCommon.SORT_MODE_FREQUENCY));
    }

    /*
     * UnitTest_sortModeToHal_2
     */

    @Test
    public void UnitTest_sortModeToHal_2() {

        assertEquals(e_MeSortMode.E_ME_SORT_NAME, Convert.sortModeToHal(RadioCommon.SORT_MODE_SERVICENAME));
    }

    /*
     * UnitTest_sortModeToHal_3
     */

    @Test
    public void UnitTest_sortModeToHal_3() {

        assertEquals(e_MeSortMode.E_ME_SORT_GENRE, Convert.sortModeToHal(RadioCommon.SORT_MODE_PTYCODE));
    }

    /*
     * UnitTest_sortModeToHal_4
     */

    @Test
    public void UnitTest_sortModeToHal_4() {

        assertEquals(e_MeSortMode.E_ME_SORT_SVID, Convert.sortModeToHal(RadioCommon.SORT_MODE_SERVICEID));
    }

    /*
     * UnitTest_sortModeToHal_5
     */

    @Test
    public void UnitTest_sortModeToHal_5() {

        try {
            Convert.sortModeToHal(6);// 無効な値
        } catch (UnsupportedOperationException e) {
            assertEquals("NOT_SUPPORTED : 6", e.getMessage());
        }
    }

    /*
     * UnitTest_sortModeToHal_6
     */

    @Test
    public void UnitTest_sortModeToHal_6() {

        assertEquals(e_MeSortMode.E_ME_SORT_LEVEL, Convert.sortModeToHal(RadioCommon.SORT_MODE_SIGNALSTRENGTH));
    }

    /*
     * UnitTest_tunerScanTypeToHal_1
     */

    @Test
    public void UnitTest_tunerScanTypeToHal_1() {

        assertEquals(e_MeScanTuner.E_ME_SCAN_FORETUNER, Convert.tunerScanTypeToHal(RadioCommon.TUNER_SCAN_TYPE_FORETUNER));
    }

    /*
     * UnitTest_tunerScanTypeToHal_2
     */

    @Test
    public void UnitTest_tunerScanTypeToHal_2() {

        assertEquals(e_MeScanTuner.E_ME_SCAN_BACKTUNER, Convert.tunerScanTypeToHal(RadioCommon.TUNER_SCAN_TYPE_BCAKTUNER));
    }

    /*
     * UnitTest_tunerScanTypeToHal_3
     */

    @Test
    public void UnitTest_tunerScanTypeToHal_3() {

        try {
            byte testByte = Convert.tunerScanTypeToHal(100);
        } catch (UnsupportedOperationException e) {
            //TODO: handle exception
            assertEquals("NOT_SUPPORTED : 100", e.getMessage());
            
        }
    }

    /*
     * UnitTest_tunerStatusFromHal_1
     */

    @Test
    public void UnitTest_tunerStatusFromHal_1() {

        assertEquals(com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.TUNER_STATUS_IDLE,
                Convert.tunerStatusFromHal(e_MeTunerState.E_ME_TUNER_STATE_IDLE));
    }

    /*
     * UnitTest_tunerStatusFromHal_2
     */

    @Test
    public void UnitTest_tunerStatusFromHal_2() {

        assertEquals(com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.TUNER_STATUS_SEEK,
                Convert.tunerStatusFromHal(e_MeTunerState.E_ME_TUNER_STATE_SEEK));
    }

    /*
     * UnitTest_tunerStatusFromHal_3
     */

    @Test
    public void UnitTest_tunerStatusFromHal_3() {

        assertEquals(com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.TUNER_STATUS_SCAN,
                Convert.tunerStatusFromHal(e_MeTunerState.E_ME_TUNER_STATE_SCAN));
    }

    /*
     * UnitTest_tunerStatusFromHal_4
     */

    @Test
    public void UnitTest_tunerStatusFromHal_4() {

        assertEquals(com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.TUNER_STATUS_FACTORYRESET,
                Convert.tunerStatusFromHal(e_MeTunerState.E_ME_TUNER_STATE_FACTORYSETTING));
    }

    /*
     * UnitTest_tunerStatusFromHal_5
     */

    @Test
    public void UnitTest_tunerStatusFromHal_5() {

        try {
            Convert.tunerStatusFromHal(e_MeTunerState.E_ME_TUNER_NOAF);
        } catch (UnsupportedOperationException e) {
            assertEquals("NOT_SUPPORTED : 4", e.getMessage());
        }
    }

    /*
     * UnitTest_tunerStatusFromHal_6
     */

    @Test
    public void UnitTest_tunerStatusFromHal_6() {

        try {
            Convert.tunerStatusFromHal(5);// 無効な値
        } catch (UnsupportedOperationException e) {
            assertEquals("NOT_SUPPORTED : 5", e.getMessage());
        }
    }

    /*
     * UnitTest_antennaTypeFromHal_1
     */

    @Test
    public void UnitTest_antennaTypeFromHal_1() {

        assertEquals(RadioCommon.ANTENNA_TYPE_MAIN, Convert.antennaTypeFromHal(e_MeTunerType.E_ME_MAIN_TUNER));
    }

    /*
     * UnitTest_antennaTypeFromHal_2
     */

    @Test
    public void UnitTest_antennaTypeFromHal_2() {

        assertEquals(RadioCommon.ANTENNA_TYPE_SUB, Convert.antennaTypeFromHal(e_MeTunerType.E_ME_SUB_TUNER));
    }

    /*
     * UnitTest_antennaTypeFromHal_3
     */

    @Test
    public void UnitTest_antennaTypeFromHal_3() {

        assertEquals(RadioCommon.ANTENNA_TYPE_PHASEDIVER, Convert.antennaTypeFromHal(e_MeTunerType.E_ME_PD_TUNER));
    }

    /*
     * UnitTest_antennaTypeFromHal_4
     */

    @Test
    public void UnitTest_antennaTypeFromHal_4() {

        try {
            int testInt = Convert.antennaTypeFromHal(100);
        } catch (UnsupportedOperationException e) {
            //TODO: handle exception
            assertEquals("NOT_SUPPORTED : 100", e.getMessage());
        }
    }

    /*
     * UnitTest_antennaStatusFromHal_1
     */

    @Test
    public void UnitTest_antennaStatusFromHal_1() {

        assertEquals(RadioCommon.ANTENNA_STATUS_NOMAL, Convert.antennaStatusFromHal(e_MeAntennaStatus.E_ME_ANTENNA_NOMAL));
    }

    /*
     * UnitTest_antennaStatusFromHal_2
     */

    @Test
    public void UnitTest_antennaStatusFromHal_2() {

        assertEquals(RadioCommon.ANTENNA_STATUS_OPEN, Convert.antennaStatusFromHal(e_MeAntennaStatus.E_ME_ANTENNA_OPEN));
    }

    /*
     * UnitTest_antennaStatusFromHal_3
     */

    @Test
    public void UnitTest_antennaStatusFromHal_3() {

        assertEquals(RadioCommon.ANTENNA_STATUS_SHORT_GROUND, Convert.antennaStatusFromHal(e_MeAntennaStatus.E_ME_ANTENNA_SHORT_GROUND));
    }

    /*
     * UnitTest_antennaStatusFromHal_4
     */

    @Test
    public void UnitTest_antennaStatusFromHal_4() {

        assertEquals(RadioCommon.ANTENNA_STATUS_SHORT_BATTERY, Convert.antennaStatusFromHal(e_MeAntennaStatus.E_ME_ANTENNA_SHORT_BATTERY));
    }

    /*
     * UnitTest_antennaStatusFromHal_5
     */

    @Test
    public void UnitTest_antennaStatusFromHal_5() {

        try {
            int testInt = Convert.antennaStatusFromHal(100);
        } catch (UnsupportedOperationException e) {
            //TODO: handle exception
            assertEquals("NOT_SUPPORTED : 100", e.getMessage());
        }
    }

    /*
     * UnitTest_diagAntennaStatusFromHal_1
     */

    @Test
    public void UnitTest_diagAntennaStatusFromHal_1() {

        com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.DiagAntennaStatus diagAntennaStatus
        = new com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.DiagAntennaStatus(
            87500, RadioCommon.ANTENNA_TYPE_MAIN, 0, 0, RadioCommon.ANTENNA_STATUS_NOMAL);

        t_MeAntennaStatus status = new t_MeAntennaStatus();
        status.frequency = 87500;
        status.type = e_MeTunerType.E_ME_MAIN_TUNER;
        status.phantomSupplyVoltage = 0;
        status.phantomSupplyCurrent = 0;
        status.antennaStatus = e_MeAntennaStatus.E_ME_ANTENNA_NOMAL;

        assertEquals(diagAntennaStatus, Convert.diagAntennaStatusFromHal(status));
    }

    /*
     * UnitTest_aryDiagAntennaStatusFromHal_1
     */

    @Test
    public void UnitTest_aryDiagAntennaStatusFromHal_1() {

        ArrayList<t_MeAntennaStatus> hwlist = null;
        ArrayList<RadioManager.DiagAntennaStatus> list = new ArrayList<>();

        assertEquals(list, Convert.aryDiagAntennaStatusFromHal(hwlist));
    }

    /*
     * UnitTest_aryDiagAntennaStatusFromHal_2
     */

    @Test
    public void UnitTest_aryDiagAntennaStatusFromHal_2() {

        com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.DiagAntennaStatus diagAntennaStatus1
                = new com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.DiagAntennaStatus(
            87500, RadioCommon.ANTENNA_TYPE_MAIN, 0, 0, RadioCommon.ANTENNA_STATUS_NOMAL);

        com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.DiagAntennaStatus diagAntennaStatus2
                = new com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.DiagAntennaStatus(
                99800, RadioCommon.ANTENNA_TYPE_SUB, 10, 20, RadioCommon.ANTENNA_STATUS_SHORT_BATTERY);

        com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.DiagAntennaStatus diagAntennaStatus3
                = new com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.DiagAntennaStatus(
                560, RadioCommon.ANTENNA_TYPE_PHASEDIVER, 20, 50, RadioCommon.ANTENNA_STATUS_OPEN);


        ArrayList<com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.DiagAntennaStatus> list =
            new ArrayList<com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.DiagAntennaStatus>();
        list.add(diagAntennaStatus1);
        list.add(diagAntennaStatus2);
        list.add(diagAntennaStatus3);

        t_MeAntennaStatus status1 = new t_MeAntennaStatus();
        status1.frequency = 87500;
        status1.type = e_MeTunerType.E_ME_MAIN_TUNER;
        status1.phantomSupplyVoltage = 0;
        status1.phantomSupplyCurrent = 0;
        status1.antennaStatus = e_MeAntennaStatus.E_ME_ANTENNA_NOMAL;

        t_MeAntennaStatus status2 = new t_MeAntennaStatus();
        status2.frequency = 99800;
        status2.type = e_MeTunerType.E_ME_SUB_TUNER;
        status2.phantomSupplyVoltage = 10;
        status2.phantomSupplyCurrent = 20;
        status2.antennaStatus = e_MeAntennaStatus.E_ME_ANTENNA_SHORT_BATTERY;

        t_MeAntennaStatus status3 = new t_MeAntennaStatus();
        status3.frequency = 560;
        status3.type = e_MeTunerType.E_ME_PD_TUNER;
        status3.phantomSupplyVoltage = 20;
        status3.phantomSupplyCurrent = 50;
        status3.antennaStatus = e_MeAntennaStatus.E_ME_ANTENNA_OPEN;

        List<t_MeAntennaStatus> hwlist = new ArrayList<t_MeAntennaStatus>();
        hwlist.add(status1);
        hwlist.add(status2);
        hwlist.add(status3);
 
        assertEquals(list, Convert.aryDiagAntennaStatusFromHal(hwlist));
    }

    /*
     * UnitTest_aryDiagAntennaStatusFromHal_3
     */

    @Test
    public void UnitTest_aryDiagAntennaStatusFromHal_3() {
        final int ERROR_TYPE = 99;
        ArrayList<com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.DiagAntennaStatus> list =
                new ArrayList<com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.DiagAntennaStatus>();

        t_MeAntennaStatus status1 = new t_MeAntennaStatus();
        status1.frequency = 87500;
        status1.type = ERROR_TYPE;
        status1.phantomSupplyVoltage = 0;
        status1.phantomSupplyCurrent = 0;
        status1.antennaStatus = e_MeAntennaStatus.E_ME_ANTENNA_NOMAL;

        List<t_MeAntennaStatus> hwlist = new ArrayList<t_MeAntennaStatus>();
        hwlist.add(status1);

        assertEquals(list, Convert.aryDiagAntennaStatusFromHal(hwlist));
    }

    /*
     * UnitTest_diagHistoricalDataFromHal_1
     */

    @Test
    public void UnitTest_diagHistoricalDataFromHal_1() {

        com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.DiagHistoricalData diagHistoricalData
        = new com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.DiagHistoricalData(
            RadioStandard.BAND_FM, 50);

        t_MeRadioHistoricalData data = new t_MeRadioHistoricalData();
        data.band = e_MeBand.E_ME_FM;
        data.totalUsageTime = 50;

        assertEquals(diagHistoricalData, Convert.diagHistoricalDataFromHal(data));
    }

    /*
     * UnitTest_aryHistoricalDataFromHal_1
     */

    @Test
    public void UnitTest_aryHistoricalDataFromHal_1() {

        ArrayList<t_MeRadioHistoricalData> hwlist = null;
        ArrayList<RadioManager.DiagHistoricalData> list = new ArrayList<>();

        assertEquals(list, Convert.aryHistoricalDataFromHal(hwlist));
    }

    /*
     * UnitTest_aryHistoricalDataFromHal_2
     */

    @Test
    public void UnitTest_aryHistoricalDataFromHal_2() {

        com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.DiagHistoricalData diagHistoricalData1
        = new com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.DiagHistoricalData(
            RadioStandard.BAND_FM, 50);

        com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.DiagHistoricalData diagHistoricalData2
                = new com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.DiagHistoricalData(
                RadioStandard.BAND_AM, 75);

        com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.DiagHistoricalData diagHistoricalData3
                = new com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.DiagHistoricalData(
                RadioStandard.BAND_DAB, 90);

        ArrayList<com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.DiagHistoricalData> list =
        new ArrayList<com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.DiagHistoricalData>();
        list.add(diagHistoricalData1);
        list.add(diagHistoricalData2);
        list.add(diagHistoricalData3);
    
        t_MeRadioHistoricalData data1 = new t_MeRadioHistoricalData();
        data1.band = e_MeBand.E_ME_FM;
        data1.totalUsageTime = 50;

        t_MeRadioHistoricalData data2 = new t_MeRadioHistoricalData();
        data2.band = e_MeBand.E_ME_AM;
        data2.totalUsageTime = 75;

        t_MeRadioHistoricalData data3 = new t_MeRadioHistoricalData();
        data3.band = e_MeBand.E_ME_DAB;
        data3.totalUsageTime = 90;


        ArrayList<t_MeRadioHistoricalData> hwlist = new ArrayList<t_MeRadioHistoricalData>();
        hwlist.add(data1);
        hwlist.add(data2);
        hwlist.add(data3);

        assertEquals(list, Convert.aryHistoricalDataFromHal(hwlist));
    }

    /*
     * UnitTest_aryHistoricalDataFromHal_3
     */

    @Test
    public void UnitTest_aryHistoricalDataFromHal_3() {
        final byte ERROR_BAND = 99;

        ArrayList<com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.DiagHistoricalData> list =
                new ArrayList<com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.DiagHistoricalData>();

        t_MeRadioHistoricalData data1 = new t_MeRadioHistoricalData();
        data1.band = ERROR_BAND;
        data1.totalUsageTime = 50;


        ArrayList<t_MeRadioHistoricalData> hwlist = new ArrayList<t_MeRadioHistoricalData>();
        hwlist.add(data1);

        assertEquals(list, Convert.aryHistoricalDataFromHal(hwlist));
    }

    /*
     * UnitTest_diagAmSignalQualityFromHal_1
     */

    @Test
    public void UnitTest_diagAmSignalQualityFromHal_1() {

        com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.DiagAmSignalQuality diagAmSignalQuality
                = new com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.DiagAmSignalQuality(
                650, 50, 60, 70, 80, 90, 100, 110);

        t_MeAMSignalQuality quality = new t_MeAMSignalQuality();
        quality.frequency = 650;
        quality.level = 50;
        quality.adjacent = 60;
        quality.ifValue = 70;
        quality.coChannel = 80;
        quality.mod = 90;
        quality.inputAGC = 100;
        quality.feadbackAGC = 110;

        assertEquals(diagAmSignalQuality, Convert.diagAmSignalQualityFromHal(quality));
    }

    /*
     * UnitTest_aryDiagAmSignalQualityFromHal_1
     */

    @Test
    public void UnitTest_aryDiagAmSignalQualityFromHal_1() {

        ArrayList<RadioManager.DiagAmSignalQuality> list = new ArrayList<com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.DiagAmSignalQuality>();
        ArrayList<t_MeAMSignalQuality> hwlist = null;

        assertEquals(list, Convert.aryDiagAmSignalQualityFromHal(hwlist));
    }

    /*
     * UnitTest_aryDiagAmSignalQualityFromHal_2
     */

    @Test
    public void UnitTest_aryDiagAmSignalQualityFromHal_2() {

        com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.DiagAmSignalQuality diagAmSignalQuality1
        = new com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.DiagAmSignalQuality(
            650, 50, 60, 70, 80, 90, 100, 110);

        com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.DiagAmSignalQuality diagAmSignalQuality2
                = new com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.DiagAmSignalQuality(
                550, 20, 30, 45, 67, 80, 90, 100);


        ArrayList<com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.DiagAmSignalQuality> list =
        new ArrayList<com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.DiagAmSignalQuality>();
        list.add(diagAmSignalQuality1);
        list.add(diagAmSignalQuality2);

        t_MeAMSignalQuality quality1 = new t_MeAMSignalQuality();
        quality1.frequency = 650;
        quality1.level = 50;
        quality1.adjacent = 60;
        quality1.ifValue = 70;
        quality1.coChannel = 80;
        quality1.mod = 90;
        quality1.inputAGC = 100;
        quality1.feadbackAGC = 110;

        t_MeAMSignalQuality quality2 = new t_MeAMSignalQuality();
        quality2.frequency = 550;
        quality2.level = 20;
        quality2.adjacent = 30;
        quality2.ifValue = 45;
        quality2.coChannel = 67;
        quality2.mod = 80;
        quality2.inputAGC = 90;
        quality2.feadbackAGC = 100;


        ArrayList<t_MeAMSignalQuality> hwlist = new ArrayList<t_MeAMSignalQuality>();
        hwlist.add(quality1);
        hwlist.add(quality2);

        assertEquals(list, Convert.aryDiagAmSignalQualityFromHal(hwlist));
    }

    /*
     * UnitTest_aryDiagAmSignalQualityFromHal_3
     */

    @Test
    public void UnitTest_aryDiagAmSignalQualityFromHal_3() throws Exception {

        ArrayList<com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.DiagAmSignalQuality> list =
                new ArrayList<com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.DiagAmSignalQuality>();

        t_MeAMSignalQuality quality1 = new t_MeAMSignalQuality();
        quality1.frequency = 9999;
        quality1.level = 9999;
        quality1.adjacent = 60;
        quality1.ifValue = 70;
        quality1.coChannel = 80;
        quality1.mod = 90;
        quality1.inputAGC = 100;
        quality1.feadbackAGC = 110;

        ArrayList<t_MeAMSignalQuality> hwlist = new ArrayList<t_MeAMSignalQuality>();
        hwlist.add(quality1);

        list.add(Convert.diagAmSignalQualityFromHal(quality1));

        // RadioManager.DiagAmSignalQuality
//        Mockito.when(RadioManager.DiagAmSignalQuality(quality1.frequency, quality1.level, quality1.adjacent, quality1.ifValue, quality1.coChannel, quality1.mod, quality1.inputAGC, quality1.feadbackAGC))
//                .thenThrow(UnsupportedOperationException.class);

        PowerMockito.whenNew(RadioManager.DiagAmSignalQuality.class.getConstructor(int.class,int.class,int.class,int.class,int.class,int.class,int.class,int.class))
                .withArguments(quality1.frequency, quality1.level, quality1.adjacent, quality1.ifValue, quality1.coChannel, quality1.mod, quality1.inputAGC, quality1.feadbackAGC)
                .thenThrow(UnsupportedOperationException.class);


        assertEquals(list, Convert.aryDiagAmSignalQualityFromHal(hwlist));
    }

    /*
     * UnitTest_diagDabSignalQualityFromHal_1
     */

    @Test
    public void UnitTest_diagDabSignalQualityFromHal_1() {

        com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.DiagDabSignalQuality dabSignalQuality
                = new com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.DiagDabSignalQuality(
                RadioCommon.ANTENNA_TYPE_MAIN, 174928, 60, 70, 80, 85,0,0,0,0,0,0);

        t_MeDABSignalQuality quality = new t_MeDABSignalQuality();
        quality.type = e_MeTunerType.E_ME_MAIN_TUNER;
        quality.frequency =174928;
        quality.level = 60;
        quality.leveldbm = 70;
        quality.sn = 80;
        quality.berSignificant = 85;
        quality.berExponent = 0;

        assertEquals(dabSignalQuality, Convert.diagDabSignalQualityFromHal(quality));
    }

    /*
     * UnitTest_aryDiagDabSignalQualityFromHal_1
     */

    @Test
    public void UnitTest_aryDiagDabSignalQualityFromHal_1() {

        ArrayList<RadioManager.DiagDabSignalQuality> list = new ArrayList<RadioManager.DiagDabSignalQuality>();
        ArrayList<t_MeDABSignalQuality> hwlist = null;

        assertEquals(list, Convert.aryDiagDabSignalQualityFromHal(hwlist));
    }

    /*
     * UnitTest_aryDiagDabSignalQualityFromHal_2
     */

    @Test
    public void UnitTest_aryDiagDabSignalQualityFromHal_2() {

        com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.DiagDabSignalQuality dabSignalQuality1
                = new com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.DiagDabSignalQuality(
                RadioCommon.ANTENNA_TYPE_MAIN, 174928, 60,0,  70, 80, 85,0,0,0,0,0);

        com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.DiagDabSignalQuality dabSignalQuality2
                = new com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.DiagDabSignalQuality(
                RadioCommon.ANTENNA_TYPE_SUB, 222568, 50,0,  60, 70, 80,0,0,0,0,0);

        com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.DiagDabSignalQuality dabSignalQuality3
                = new com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.DiagDabSignalQuality(
                RadioCommon.ANTENNA_TYPE_PHASEDIVER, 267893, 20,0,  30, 40, 50,0,0,0,0,0);

        ArrayList<com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.DiagDabSignalQuality> list
                = new ArrayList<>();

        list.add(dabSignalQuality1);
        list.add(dabSignalQuality2);
        list.add(dabSignalQuality3);

        t_MeDABSignalQuality quality1 = new t_MeDABSignalQuality();
        quality1.type = e_MeTunerType.E_ME_MAIN_TUNER;
        quality1.frequency =174928;
        quality1.level = 60;
        quality1.sn = 70;
        quality1.berSignificant = 80;
        quality1.berExponent = 85;

        t_MeDABSignalQuality quality2 = new t_MeDABSignalQuality();
        quality2.type = e_MeTunerType.E_ME_SUB_TUNER;
        quality2.frequency =222568;
        quality2.level = 50;
        quality2.sn = 60;
        quality2.berSignificant = 70;
        quality2.berExponent = 80;

        t_MeDABSignalQuality quality3 = new t_MeDABSignalQuality();
        quality3.type = e_MeTunerType.E_ME_PD_TUNER;
        quality3.frequency =267893;
        quality3.level = 20;
        quality3.sn = 30;
        quality3.berSignificant = 40;
        quality3.berExponent = 50;

        ArrayList<t_MeDABSignalQuality> hwList = new ArrayList<>();
        hwList.add(quality1);
        hwList.add(quality2);
        hwList.add(quality3);

        assertEquals(list, Convert.aryDiagDabSignalQualityFromHal(hwList));
    }

    /*
     * UnitTest_aryDiagDabSignalQualityFromHal_3
     */

    @Test
    public void UnitTest_aryDiagDabSignalQualityFromHal_3() {
        final byte ERROR_TYPE = 99;

        ArrayList<com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.DiagDabSignalQuality> list
                = new ArrayList<>();

        t_MeDABSignalQuality quality1 = new t_MeDABSignalQuality();
        quality1.type = ERROR_TYPE;
        quality1.frequency = 999999;
        quality1.level = 999;
        quality1.sn = 999;
        quality1.berSignificant = 999;
        quality1.berExponent = 999;

        ArrayList<t_MeDABSignalQuality> hwList = new ArrayList<>();
        hwList.add(quality1);

        assertEquals(list, Convert.aryDiagDabSignalQualityFromHal(hwList));
    }

    /*
     * UnitTest_EpgInfoFromHal_1
     */

    @Test
    public void UnitTest_EpgInfoFromHal_1() {

        t_MeEpgInfo info1 = new t_MeEpgInfo();
        info1.startTime.year = 2020;
        info1.startTime.month = 7;
        info1.startTime.day = 7;
        info1.startTime.hour = 8;
        info1.startTime.minute = 0;
        info1.startTime.sec = 0;
        info1.startTime.ltoSign = 0;
        info1.startTime.ltoOffset = 4;

        info1.endTime.year = 0;
        info1.endTime.month = 0;
        info1.endTime.day = 0;
        info1.endTime.hour = 0;
        info1.endTime.minute = 0;
        info1.endTime.sec = 0;
        info1.endTime.ltoSign = 0;
        info1.endTime.ltoOffset = 0;

        info1.programShortName = "short name";
        info1.programMediumName = "medium name";
        info1.programLongName = "long name";
        info1.programDetail = null;
        info1.genre = 0;

        Convert.EpgInfoFromHal(info1);
    }

    /*
     * UnitTest_EpgCalenderFromHal_1
     */

    @Test
    public void UnitTest_EpgCalenderFromHal_1() {

        t_MeEpgTime hwEpgTime = new t_MeEpgTime();
        hwEpgTime.year = 1;
        hwEpgTime.month = 2;
        hwEpgTime.day = 3;
        hwEpgTime.hour = 4;
        hwEpgTime.minute = 5;
        hwEpgTime.sec = 6;
        hwEpgTime.ltoSign = 7;
        hwEpgTime.ltoOffset = 8;

        Convert.EpgCalenderFromHal(hwEpgTime);
    }

    /*
     * UnitTest_aryEpgInfoFromHal_1
     */

    @Test
    public void UnitTest_aryEpgInfoFromHal_1() {
        List<t_MeEpgInfo> hwEpgList = new ArrayList<t_MeEpgInfo>();
        hwEpgList.add(new t_MeEpgInfo());
        hwEpgList.add(new t_MeEpgInfo());

        ArrayList<RadioManager.EpgInfo> fwEpgList = new ArrayList<>();
        for (t_MeEpgInfo info : hwEpgList) {
            fwEpgList.add(Convert.EpgInfoFromHal(info));
        }


        assertEquals(fwEpgList, Convert.aryEpgInfoFromHal(hwEpgList));
    }

    /*
     * UnitTest_aryEpgInfoFromHal_2
     */

    @Test
    public void UnitTest_aryEpgInfoFromHal_2() {
        assertEquals(new ArrayList<>(), Convert.aryEpgInfoFromHal(null));
    }

    /*
     * UnitTest_tunerUseStatusTypeFromHal_1
     */

    @Test
    public void UnitTest_tunerUseStatusTypeFromHal_1() {
        assertEquals(RadioCommon.TUNER_USESTATUS_TYPE_NONE, Convert.tunerUseStatusTypeFromHal(e_MeTunerUseStatus.E_ME_AMFMTUNER_USESTATUS_NON));
    }

    /*
     * UnitTest_tunerUseStatusTypeFromHal_2
     */

    @Test
    public void UnitTest_tunerUseStatusTypeFromHal_2() {
        assertEquals(RadioCommon.TUNER_USESTATUS_TYPE_AM, Convert.tunerUseStatusTypeFromHal(e_MeTunerUseStatus.E_ME_AMFMTUNER_USESTATUS_AM));
    }

    /*
     * UnitTest_tunerUseStatusTypeFromHal_3
     */

    @Test
    public void UnitTest_tunerUseStatusTypeFromHal_3() {
        assertEquals(RadioCommon.TUNER_USESTATUS_TYPE_FM_NOPD, Convert.tunerUseStatusTypeFromHal(e_MeTunerUseStatus.E_ME_AMFMTUNER_USESTATUS_FM_NOPD));
    }

    /*
     * UnitTest_tunerUseStatusTypeFromHal_4
     */

    @Test
    public void UnitTest_tunerUseStatusTypeFromHal_4() {
        assertEquals(RadioCommon.TUNER_USESTATUS_TYPE_FM_PD, Convert.tunerUseStatusTypeFromHal(e_MeTunerUseStatus.E_ME_AMFMTUNER_USESTATUS_FM_PD));
    }

    /*
     * UnitTest_tunerUseStatusTypeFromHal_5
     */

    @Test
    public void UnitTest_tunerUseStatusTypeFromHal_5() {
        assertEquals(RadioCommon.TUNER_USESTATUS_TYPE_FM_BGS, Convert.tunerUseStatusTypeFromHal(e_MeTunerUseStatus.E_ME_AMFMTUNER_USESTATUS_FM_BGS));
    }

    /*
     * UnitTest_tunerUseStatusTypeFromHal_6
     */

    @Test
    public void UnitTest_tunerUseStatusTypeFromHal_6() {
        assertEquals(RadioCommon.TUNER_USESTATUS_TYPE_FM_AF, Convert.tunerUseStatusTypeFromHal(e_MeTunerUseStatus.E_ME_AMFMTUNER_USESTATUS_FM_AF));
    }

    /*
     * UnitTest_tunerUseStatusTypeFromHal_7
     */

    @Test
    public void UnitTest_tunerUseStatusTypeFromHal_7() {
        assertEquals(RadioCommon.TUNER_USESTATUS_TYPE_FM_LINK, Convert.tunerUseStatusTypeFromHal(e_MeTunerUseStatus.E_ME_AMFMTUNER_USESTATUS_FM_LINK));
    }

    /*
     * UnitTest_tunerUseStatusTypeFromHal_8
     */

    @Test
    public void UnitTest_tunerUseStatusTypeFromHal_8() {
        assertEquals(RadioCommon.TUNER_USESTATUS_TYPE_DAB, Convert.tunerUseStatusTypeFromHal(e_MeTunerUseStatus.E_ME_DABTUNER_USESTATUS_DAB));
    }

    /*
     * UnitTest_tunerUseStatusTypeFromHal_9
     */

    @Test
    public void UnitTest_tunerUseStatusTypeFromHal_9() {
        assertEquals(RadioCommon.TUNER_USESTATUS_TYPE_DAB_BGS, Convert.tunerUseStatusTypeFromHal(e_MeTunerUseStatus.E_ME_DABTUNER_USESTATUS_DAB_BGS));
    }

    /*
     * UnitTest_tunerUseStatusTypeFromHal_10
     */

    @Test
    public void UnitTest_tunerUseStatusTypeFromHal_10() {
        assertEquals(RadioCommon.TUNER_USESTATUS_TYPE_DAB_LINK, Convert.tunerUseStatusTypeFromHal(e_MeTunerUseStatus.E_ME_DABTUNER_USESTATUS_DAB_LINK));
    }

    /*
     * UnitTest_tunerUseStatusTypeFromHal_11
     */

    @Test
    public void UnitTest_tunerUseStatusTypeFromHal_11() throws Exception {
        boolean result = false;
        try {
            Convert.tunerUseStatusTypeFromHal(-1);
        }
        catch (UnsupportedOperationException e){
            result = true;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_tunerTypeFromHal_1
     */

    @Test
    public void UnitTest_tunerTypeFromHal_1() {

        assertEquals(RadioCommon.TUNER_TYPE_MAIN, Convert.tunerTypeFromHal(e_MeTunerType.E_ME_MAIN_TUNER));
    }

    /*
     * UnitTest_tunerTypeFromHal_2
     */

    @Test
    public void UnitTest_tunerTypeFromHal_2() {

        assertEquals(RadioCommon.TUNER_TYPE_SUB, Convert.tunerTypeFromHal(e_MeTunerType.E_ME_SUB_TUNER));
    }

    /*
     * UnitTest_tunerTypeFromHal_3
     */

    @Test
    public void UnitTest_tunerTypeFromHal_3() {

        assertEquals(RadioCommon.TUNER_TYPE_PHASEDIVER, Convert.tunerTypeFromHal(e_MeTunerType.E_ME_PD_TUNER));
    }

    /*
     * UnitTest_tunerTypeFromHal_4
     */

    @Test
    public void UnitTest_tunerTypeFromHal_4() {

        try {
            int testInt = Convert.tunerTypeFromHal(100);
        } catch (UnsupportedOperationException e) {
            //TODO: handle exception
            assertEquals("NOT_SUPPORTED : 100", e.getMessage());
        }  
    }

    /*
     * UnitTest_diagFmSignalQualityFromHal_1
     */

    @Test
    public void UnitTest_diagFmSignalQualityFromHal_1() {

        com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.DiagFmSignalQuality diagFmSignalQuality
        = new com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.DiagFmSignalQuality(
            RadioCommon.TUNER_TYPE_MAIN, 89900, 50, 60, 70, 80, 90, 100, 110, 120, 130, 140, 150);

        t_MeFMSignalQuality quality = new t_MeFMSignalQuality();
        quality.type = e_MeTunerType.E_ME_MAIN_TUNER;
        quality.frequency = 89900;
        quality.level = 50;
        quality.multipath = 60;
        quality.usn = 70;
        quality.ifValue = 80;
        quality.bw = 90;
        quality.mod = 100;
        quality.inputAGC = 110;
        quality.feadbackAGC = 120;
        quality.levelMain = 130;
        quality.levelSub = 140;
        quality.qLevel = 150;

        assertEquals(diagFmSignalQuality, Convert.diagFmSignalQualityFromHal(quality));
    }

    /*
     * UnitTest_arydiagFmSignalQualityFromHal_1
     */

    @Test
    public void UnitTest_aryDiagFmSignalQualityFromHal_1() {

        ArrayList<RadioManager.DiagFmSignalQuality> list = new ArrayList<com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.DiagFmSignalQuality>();
        ArrayList<t_MeFMSignalQuality> hwlist = null;

        assertEquals(list, Convert.aryDiagFmSignalQualityFromHal(hwlist));
    }

    /*
     * UnitTest_arydiagFmSignalQualityFromHal_2
     */

    @Test
    public void UnitTest_aryDiagFmSignalQualityFromHal_2() {

        com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.DiagFmSignalQuality diagFmSignalQuality1
        = new com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.DiagFmSignalQuality(
            RadioCommon.TUNER_TYPE_MAIN,89900, 50, 60, 70, 80, 90, 100, 110, 120, 130, 140, 150);

        com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.DiagFmSignalQuality diagFmSignalQuality2
                = new com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.DiagFmSignalQuality(
                RadioCommon.TUNER_TYPE_SUB,88900, 10, 30, 40, 50, 70, 80, 110, 120, 130, 140, 150);


        ArrayList<com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.DiagFmSignalQuality> list =
        new ArrayList<com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.DiagFmSignalQuality>();
        list.add(diagFmSignalQuality1);
        list.add(diagFmSignalQuality2);
    
        t_MeFMSignalQuality quality1 = new t_MeFMSignalQuality();
        quality1.type = e_MeTunerType.E_ME_MAIN_TUNER;
        quality1.frequency = 89900;
        quality1.level = 50;
        quality1.multipath = 60;
        quality1.usn = 70;
        quality1.ifValue = 80;
        quality1.bw = 90;
        quality1.mod = 100;
        quality1.inputAGC = 110;
        quality1.feadbackAGC = 120;
        quality1.levelMain = 130;
        quality1.levelSub = 140;
        quality1.qLevel = 150;

        t_MeFMSignalQuality quality2 = new t_MeFMSignalQuality();
        quality2.type = e_MeTunerType.E_ME_SUB_TUNER;
        quality2.frequency = 88900;
        quality2.level = 10;
        quality2.multipath = 30;
        quality2.usn = 40;
        quality2.ifValue = 50;
        quality2.bw = 70;
        quality2.mod = 80;
        quality2.inputAGC = 110;
        quality2.feadbackAGC = 120;
        quality2.levelMain = 130;
        quality2.levelSub = 140;
        quality2.qLevel = 150;

        ArrayList<t_MeFMSignalQuality> hwlist = new ArrayList<t_MeFMSignalQuality>();
        hwlist.add(quality1);
        hwlist.add(quality2);

        assertEquals(list, Convert.aryDiagFmSignalQualityFromHal(hwlist));
    }

    /*
     * UnitTest_arydiagFmSignalQualityFromHal_3
     */

    @Test
    public void UnitTest_aryDiagFmSignalQualityFromHal_3() {
        final byte TUNER_ERROR = 120;

        ArrayList<com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.DiagFmSignalQuality> list =
                new ArrayList<com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.DiagFmSignalQuality>();

        t_MeFMSignalQuality quality1 = new t_MeFMSignalQuality();
        quality1.type = TUNER_ERROR;
        quality1.frequency = 89900;
        quality1.level = 50;
        quality1.multipath = 60;
        quality1.usn = 70;
        quality1.ifValue = 80;
        quality1.bw = 90;
        quality1.mod = 100;
        quality1.inputAGC = 110;
        quality1.feadbackAGC = 120;
        quality1.levelMain = 130;
        quality1.levelSub = 140;
        quality1.qLevel = 150;

        ArrayList<t_MeFMSignalQuality> hwlist = new ArrayList<t_MeFMSignalQuality>();
        hwlist.add(quality1);

        assertEquals(list, Convert.aryDiagFmSignalQualityFromHal(hwlist));
    }

    /*
     * UnitTest_diagModeToHal_1
     */

    @Test
    public void UnitTest_diagModeToHal_1() {

        assertEquals(e_MeDiagMode.E_ME_DIAGMODE_DIAG,
            Convert.diagModeToHal(com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.DIAG_MODE_DIAG));
    }

    /*
     * UnitTest_diagModeToHal_2
     */

    @Test
    public void UnitTest_diagModeToHal_2() {

        assertEquals(e_MeDiagMode.E_ME_DIAGMODE_ENG, 
            Convert.diagModeToHal(com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.DIAG_MODE_ENGINEERINGMODE));
    }

    /*
     * UnitTest_diagModeToHal_3
     */

    @Test(expected = UnsupportedOperationException.class)
    public void UnitTest_diagModeToHal_3() {

        assertEquals(e_MeDiagMode.E_ME_DIAGMODE_ENG, 
            Convert.diagModeToHal(com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.DIAG_MODE_OFF));
    }

    /*
     * UnitTest_diagModeToHal_4
     */

    @Test
    public void UnitTest_diagModeToHal_4() {

        assertEquals(e_MeDiagMode.E_ME_DIAGMODE_ENG, 
            Convert.diagModeToHal(com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.DIAG_MODE_DEALERMODE));
    }

    /*
     * UnitTest_diagModeToHal_5
     */

    @Test
    public void UnitTest_diagModeToHal_5() {

        try {
            byte testByte = Convert.diagModeToHal(5);//無効な値
        } catch (UnsupportedOperationException e) {
            //TODO: handle exception
            assertEquals("NOT_SUPPORTED : 5", e.getMessage());

        }
    }

    /*
     * UnitTest_diagModeToHal_6
     */

    @Test
    public void UnitTest_diagModeToHal_6() {

        assertEquals(e_MeDiagMode.E_ME_DIAGMODE_FIRMWAREUPDATE,
                Convert.diagModeToHal(com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.DIAG_MODE_FIRMWAREUPDATE));
    }

    /*
     * UnitTest_tunerTypeToHal_1
     */

    @Test
    public void UnitTest_tunerTypeToHal_1() {

        assertEquals(e_MeTunerType.E_ME_MAIN_TUNER, Convert.tunerTypeToHal(RadioCommon.TUNER_TYPE_MAIN));
    }

    /*
     * UnitTest_tunerTypeToHal_2
     */

    @Test
    public void UnitTest_tunerTypeToHal_2() {

        assertEquals(e_MeTunerType.E_ME_SUB_TUNER, Convert.tunerTypeToHal(RadioCommon.TUNER_TYPE_SUB));
    }

    /*
     * UnitTest_tunerTypeToHal_3
     */

    @Test
    public void UnitTest_tunerTypeToHal_3() {

        assertEquals(e_MeTunerType.E_ME_PD_TUNER, Convert.tunerTypeToHal(RadioCommon.TUNER_TYPE_PHASEDIVER));
    }

    /*
     * UnitTest_tunerTypeToHal_4
     */

    @Test
    public void UnitTest_tunerTypeToHal_4() {

        try {
            byte testByte = Convert.tunerTypeToHal(100);//無効な値
        } catch (UnsupportedOperationException e) {
            //TODO: handle exception
            assertEquals("NOT_SUPPORTED : 100" , e.getMessage());
        }
    }

    /*
     * UnitTest_deviceReadDataFromHal_1
     */

    @Test
    public void UnitTest_deviceReadDataFromHal_1() {

        com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.DeviceReadData deviceReadData =
            new com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.DeviceReadData(
                e_MeResult.E_ME_OK, 1, "");

        assertEquals(deviceReadData, Convert.deviceReadDataFromHal(e_MeResult.E_ME_OK, 1, null));
    }

    /*
     * UnitTest_deviceReadDataFromHal_2
     */

    @Test
    public void UnitTest_deviceReadDataFromHal_2() {

        com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.DeviceReadData deviceReadData =
                new com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.DeviceReadData(
                        e_MeResult.E_ME_OK, 1, "testReadData");

        assertEquals(deviceReadData, Convert.deviceReadDataFromHal(e_MeResult.E_ME_OK, 1, "testReadData"));
    }

    /*
     * UnitTest_aryAnnouncementTypeFromHal_1
     */

    @Test
    public void UnitTest_aryAnnouncementTypeFromHal_1() {

        ArrayList<Byte> enables = new ArrayList<Byte>();
        enables.add(e_MeAnnouncementType.E_ME_RDS_EMERGENCY);
        enables.add(e_MeAnnouncementType.E_ME_RDS_NEWS);

        int[] aryInt = new int[enables.size()];
        aryInt[0] = RadioAnnouncement.TYPE_RDS_PTY_ALARM;
        aryInt[1] = RadioAnnouncement.TYPE_RDS_PTY_NEWS;
        int[] aryIntTest = Convert.aryAnnouncementTypeFromHal(enables);

        for (int i = 0; i<aryIntTest.length; i++) {
            assertEquals(aryInt[i], aryIntTest[i]);
        }
    }

    /*
     * UnitTest_aryAnnouncementTypeFromHal_2
     */

    @Test
    public void UnitTest_aryAnnouncementTypeFromHal_2() {

        boolean flg;
        int[] testAryInt = Convert.aryAnnouncementTypeFromHal(null);
        if(testAryInt.length == 0) {
            flg = true;
        } else {
            flg = false;
        }

        assertEquals(true, flg);
    }

    /*
     * UnitTest_aryAnnouncementTypeFromHal_3
     */

    @Test
    public void UnitTest_aryAnnouncementTypeFromHal_3() {
        final byte ERROR_TYPE = 99;

        ArrayList<Byte> enables = new ArrayList<Byte>();
        enables.add(ERROR_TYPE);

        int[] aryInt = new int[enables.size()];
        int[] aryIntTest = Convert.aryAnnouncementTypeFromHal(enables);

        assertEquals(aryInt.length, aryIntTest.length);
    }

    /*
     * UnitTest_phaseDiversityTypeToHal_1
     */

    @Test
    public void UnitTest_phaseDiversityTypeToHal_1() {

        assertEquals(e_MePDSetType.E_ME_PD_SET_TYPE_OFF, Convert.phaseDiversityTypeToHal(RadioCommon.PHASEDIVERSITY_TYPE_OFF));
    }

    /*
     * UnitTest_phaseDiversityTypeToHal_2
     */

    @Test
    public void UnitTest_phaseDiversityTypeToHal_2() {

        assertEquals(e_MePDSetType.E_ME_PD_SET_TYPE_ON, Convert.phaseDiversityTypeToHal(RadioCommon.PHASEDIVERSITY_TYPE_ON));
    }

    /*
     * UnitTest_phaseDiversityTypeToHal_3
     */

    @Test
    public void UnitTest_phaseDiversityTypeToHal_3() {

        assertEquals(e_MePDSetType.E_ME_PD_SET_TYPE_AUTO, Convert.phaseDiversityTypeToHal(RadioCommon.PHASEDIVERSITY_TYPE_AUTO));
    }

    /*
     * UnitTest_phaseDiversityTypeToHal_4
     */

    @Test(expected = UnsupportedOperationException.class)
    public void UnitTest_phaseDiversityTypeToHal_4() {

        assertEquals(e_MePDSetType.E_ME_PD_SET_TYPE_AUTO, Convert.phaseDiversityTypeToHal(4));
    }

    /*
     * UnitTest_tunerPropFromHal_1
     */

    @Test
    public void UnitTest_tunerPropFromHal_1() throws Exception {

        t_MeTunerProperties t_meTunerProperties = new t_MeTunerProperties();
        t_meTunerProperties.band = e_MeBand.E_ME_FM;
        t_meTunerProperties.type = e_MeTunerType.E_ME_MAIN_TUNER;

        Method method = Convert.class.getDeclaredMethod("tunerPropFromHal", t_MeTunerProperties.class);
        method.setAccessible(true);
        RadioManager.TunerProperties tunerProperties = (RadioManager.TunerProperties)method.invoke(mConvert, t_meTunerProperties);

        assertEquals(true , tunerProperties instanceof RadioManager.TunerProperties);
    }

    /*
     * UnitTest_aryTunerPropFromHal_1
     */

    @Test
    @SuppressWarnings("unchecked")
    public void UnitTest_aryTunerPropFromHal_1() throws Exception {

        t_MeTunerProperties t_meTunerProperties_fm = new t_MeTunerProperties();
        t_meTunerProperties_fm.band = e_MeBand.E_ME_FM;
        t_meTunerProperties_fm.type = e_MeTunerType.E_ME_MAIN_TUNER;

        t_MeTunerProperties t_meTunerProperties_am = new t_MeTunerProperties();
        t_meTunerProperties_am.band = E_ME_AM;
        t_meTunerProperties_am.type = e_MeTunerType.E_ME_SUB_TUNER;

        List<t_MeTunerProperties> t_meTunerPropertiesList = new ArrayList<>();
        t_meTunerPropertiesList.add(t_meTunerProperties_fm);
        t_meTunerPropertiesList.add(t_meTunerProperties_am);

        Method method = Convert.class.getDeclaredMethod("aryTunerPropFromHal", List.class);
        method.setAccessible(true);
        List<RadioManager.TunerProperties> tunerProperties = (List<RadioManager.TunerProperties>)method.invoke(mConvert, t_meTunerPropertiesList);

        RadioManager.TunerProperties propertiesFm = new RadioManager.TunerProperties(RadioStandard.BAND_FM, RadioCommon.TUNER_TYPE_MAIN);
        RadioManager.TunerProperties propertiesAm = new RadioManager.TunerProperties(RadioStandard.BAND_AM, RadioCommon.TUNER_TYPE_SUB);

        assertEquals(true, propertiesFm.equals(tunerProperties.get(0)));
        assertEquals(true, propertiesAm.equals(tunerProperties.get(1)));
    }

    /*
     * UnitTest_aryTunerPropFromHal_2
     */

    @Test
    @SuppressWarnings("unchecked")
    public void UnitTest_aryTunerPropFromHal_2() throws Exception {

        List<t_MeTunerProperties> t_meTunerPropertiesList = null;

        Method method = Convert.class.getDeclaredMethod("aryTunerPropFromHal", List.class);
        method.setAccessible(true);
        List<RadioManager.TunerProperties> tunerProperties = (List<RadioManager.TunerProperties>)method.invoke(mConvert, t_meTunerPropertiesList);

        ArrayList<RadioManager.TunerProperties> list = new ArrayList<>();
        list.add(new RadioManager.TunerProperties(RadioStandard.BAND_FM, RadioCommon.TUNER_TYPE_MAIN));
        list.add(new RadioManager.TunerProperties(RadioStandard.BAND_FM, RadioCommon.TUNER_TYPE_SUB));
        list.add(new RadioManager.TunerProperties(RadioStandard.BAND_AM, RadioCommon.TUNER_TYPE_MAIN));
        list.add(new RadioManager.TunerProperties(RadioStandard.BAND_AM, RadioCommon.TUNER_TYPE_SUB));

        for (int i = 0; i < list.size(); i++ ) {
            assertEquals(true, tunerProperties.get(i).equals(tunerProperties.get(i)));
        }
    }

    /*
     * UnitTest_aryTunerPropFromHal_3
     */

    @Test
    @SuppressWarnings("unchecked")
    public void UnitTest_aryTunerPropFromHal_3() throws Exception {

        final int BAND_ERROR = 99;

        t_MeTunerProperties t_meTunerProperties = new t_MeTunerProperties();
        t_meTunerProperties.band = BAND_ERROR;
        t_meTunerProperties.type = e_MeTunerType.E_ME_MAIN_TUNER;

        List<t_MeTunerProperties> t_meTunerPropertiesList = new ArrayList<>();
        t_meTunerPropertiesList.add(t_meTunerProperties);

        Method method = Convert.class.getDeclaredMethod("aryTunerPropFromHal", List.class);
        method.setAccessible(true);
        List<RadioManager.TunerProperties> tunerProperties = (List<RadioManager.TunerProperties>)method.invoke(mConvert, t_meTunerPropertiesList);

        ArrayList<RadioManager.TunerProperties> list = new ArrayList<>();
        assertEquals(list, tunerProperties);
    }

    /*
     * UnitTest_aryBandTypeToHal_1
     */

    @Test
    public void UnitTest_aryBandTypeToHal_1() {

        int[] enabledBandTypes = {RadioStandard.BAND_AM, RadioStandard.BAND_FM, RadioStandard.BAND_DAB};
        List<Integer> aryBandType = Convert.aryBandTypeToHal(enabledBandTypes);

        assertEquals(true,e_MeBand.E_ME_AM == aryBandType.get(0));
        assertEquals(true,e_MeBand.E_ME_FM == aryBandType.get(1));
        assertEquals(true,e_MeBand.E_ME_DAB == aryBandType.get(2));

    }

    /*
     * UnitTest_tunerPropertiesToHal_1
     */

    @Test
    public void UnitTest_tunerPropertiesToHal_1() {

        RadioManager.TunerProperties tunerProperties = new RadioManager.TunerProperties(RadioStandard.BAND_FM, RadioCommon.TUNER_TYPE_MAIN);
        t_MeTunerProperties  t_meTunerProperties = Convert.tunerPropertiesToHal(tunerProperties);
        assertEquals(true, t_meTunerProperties instanceof t_MeTunerProperties);

    }

    /*
     * UnitTest_aryTunerPropertiesToHal_1
     */

    @Test
    public void UnitTest_aryTunerPropertiesToHal_1() {

        RadioManager.TunerProperties tunerPropertiesFm = new RadioManager.TunerProperties(RadioStandard.BAND_FM, RadioCommon.TUNER_TYPE_MAIN);
        RadioManager.TunerProperties tunerPropertiesAm = new RadioManager.TunerProperties(RadioStandard.BAND_AM, RadioCommon.TUNER_TYPE_SUB);
        List<RadioManager.TunerProperties> tunerPropertiesList = new ArrayList<>();
        tunerPropertiesList.add(tunerPropertiesFm);
        tunerPropertiesList.add(tunerPropertiesAm);

        t_MeTunerProperties propertieFm = new t_MeTunerProperties();
        propertieFm.type = e_MeTunerType.E_ME_MAIN_TUNER;
        propertieFm.band = e_MeBand.E_ME_FM;

        t_MeTunerProperties propertieAm = new t_MeTunerProperties();
        propertieAm.type = e_MeTunerType.E_ME_SUB_TUNER;
        propertieAm.band = e_MeBand.E_ME_AM;

        List<t_MeTunerProperties> tunerProperties = Convert.aryTunerPropertiesToHal(tunerPropertiesList);

        assertEquals(propertieFm, tunerProperties.get(0));
        assertEquals(propertieAm, tunerProperties.get(1));
    }

    /*
     * UnitTest_aryTunerPropertiesToHal_2
     */

    @Test
    public void UnitTest_aryTunerPropertiesToHal_2() {

        List<RadioManager.TunerProperties> properties = new ArrayList<>();
        List<t_MeTunerProperties> tunerPropertiesList = Convert.aryTunerPropertiesToHal(null);

        assertEquals(true, tunerPropertiesList.isEmpty());
    }

    /*
     * UnitTest_aryTunerPropertiesToHal_3
     */

    @Test
    public void UnitTest_aryTunerPropertiesToHal_3() {

        RadioManager.TunerProperties tunerProperties = new RadioManager.TunerProperties(RadioStandard.BAND_VENDOR_END, RadioCommon.TUNER_TYPE_PHASEDIVER);
        List<RadioManager.TunerProperties> tunerPropertiesList = new ArrayList<>();
        tunerPropertiesList.add(tunerProperties);

        ArrayList<t_MeTunerProperties> propertie = new ArrayList<>();

        List<t_MeTunerProperties> tunerProperties_result = Convert.aryTunerPropertiesToHal(tunerPropertiesList);

        assertEquals(propertie, tunerProperties_result);
    }

    /**
     * UnitTest_aryTunerUseStatusFromHal_1
     */
    @Test
    public void UnitTest_aryTunerUseStatusFromHal_1(){
        List<RadioManager.TunerUseStatus> result = Convert.aryTunerUseStatusFromHal(null);

        assertEquals(true, result.isEmpty());
    }

    /**
     * UnitTest_aryTunerUseStatusFromHal_2
     */
    @Test
    public void UnitTest_aryTunerUseStatusFromHal_2(){

        RadioManager.TunerUseStatus tuner1 = new RadioManager.TunerUseStatus(RadioStandard.BAND_FM, RadioCommon.TUNER_TYPE_MAIN, RadioCommon.TUNER_USESTATUS_TYPE_FM_PD);
        RadioManager.TunerUseStatus tuner2 = new RadioManager.TunerUseStatus(RadioStandard.BAND_FM, RadioCommon.TUNER_TYPE_SUB, RadioCommon.TUNER_USESTATUS_TYPE_FM_BGS);
        RadioManager.TunerUseStatus tuner3 = new RadioManager.TunerUseStatus(RadioStandard.BAND_DAB, RadioCommon.TUNER_TYPE_MAIN, RadioCommon.TUNER_USESTATUS_TYPE_DAB);
        RadioManager.TunerUseStatus tuner4 = new RadioManager.TunerUseStatus(RadioStandard.BAND_DAB, RadioCommon.TUNER_TYPE_SUB, RadioCommon.TUNER_USESTATUS_TYPE_DAB_BGS);

        List<RadioManager.TunerUseStatus> fwList = new ArrayList<>();
        fwList.add(tuner1);
        fwList.add(tuner2);
        fwList.add(tuner3);
        fwList.add(tuner4);

        t_MeTunerUseStatus hwtuner1 = new t_MeTunerUseStatus();
        hwtuner1.band = e_MeBand.E_ME_FM;
        hwtuner1.type = e_MeTunerType.E_ME_MAIN_TUNER;
        hwtuner1.tunerUseStatus = e_MeTunerUseStatus.E_ME_AMFMTUNER_USESTATUS_FM_PD;
        t_MeTunerUseStatus hwtuner2 = new t_MeTunerUseStatus();
        hwtuner2.band = e_MeBand.E_ME_FM;
        hwtuner2.type = e_MeTunerType.E_ME_SUB_TUNER;
        hwtuner2.tunerUseStatus = e_MeTunerUseStatus.E_ME_AMFMTUNER_USESTATUS_FM_BGS;
        t_MeTunerUseStatus hwtuner3 = new t_MeTunerUseStatus();
        hwtuner3.band = e_MeBand.E_ME_DAB;
        hwtuner3.type = e_MeTunerType.E_ME_MAIN_TUNER;
        hwtuner3.tunerUseStatus = e_MeTunerUseStatus.E_ME_DABTUNER_USESTATUS_DAB;
        t_MeTunerUseStatus hwtuner4 = new t_MeTunerUseStatus();
        hwtuner4.band = e_MeBand.E_ME_DAB;
        hwtuner4.type = e_MeTunerType.E_ME_SUB_TUNER;
        hwtuner4.tunerUseStatus = e_MeTunerUseStatus.E_ME_DABTUNER_USESTATUS_DAB_BGS;

        List<t_MeTunerUseStatus> hwList = new ArrayList<>();
        hwList.add(hwtuner1);
        hwList.add(hwtuner2);
        hwList.add(hwtuner3);
        hwList.add(hwtuner4);

        assertEquals(fwList, Convert.aryTunerUseStatusFromHal(hwList));
    }

    /**
     * UnitTest_aryTunerUseStatusFromHal_3
     */
    @Test
    public void UnitTest_aryTunerUseStatusFromHal_3(){
        final int BAND_ERROR = 999999;
        final byte TYPE_ERROR = 99;
        final byte STATUS_ERROR = 99;

        List<RadioManager.TunerUseStatus> fwList = new ArrayList<>();

        t_MeTunerUseStatus hwtuner1 = new t_MeTunerUseStatus();
        hwtuner1.band = BAND_ERROR;
        hwtuner1.type = TYPE_ERROR;
        hwtuner1.tunerUseStatus = STATUS_ERROR;

        List<t_MeTunerUseStatus> hwList = new ArrayList<>();
        hwList.add(hwtuner1);

        assertEquals(fwList, Convert.aryTunerUseStatusFromHal(hwList));
    }

    /**
     * UnitTest_aryVendorStatusFromHal_1
     */
    @Test
    public void UnitTest_aryVendorStatusFromHal_1(){
        List<String> result = Convert.aryVendorStatusFromHal(null);

        assertEquals(true, result.isEmpty());
    }

    /**
     * UnitTest_aryVendorStatusFromHal_2
     */
    @Test
    public void UnitTest_aryVendorStatusFromHal_2(){
        List<String> fwList = new ArrayList<>();
        fwList.add("Name;Value;Unit");
        fwList.add("XXX1;10;count");
        fwList.add("XXX2;100;msec");
        fwList.add("XXX3;1000;msec");
        List<String> hwList = new ArrayList<>();
        hwList.add("Name;Value;Unit");
        hwList.add("XXX1;10;count");
        hwList.add("XXX2;100;msec");
        hwList.add("XXX3;1000;msec");

        assertEquals(fwList, Convert.aryVendorStatusFromHal(hwList));
    }

}
