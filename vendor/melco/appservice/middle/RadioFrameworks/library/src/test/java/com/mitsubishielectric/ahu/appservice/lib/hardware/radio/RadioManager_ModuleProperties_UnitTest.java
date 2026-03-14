package com.mitsubishielectric.ahu.appservice.lib.hardware.radio;

import static org.junit.Assert.*;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import android.os.Parcel;
import android.os.Parcelable;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;

@RunWith(RobolectricTestRunner.class )
@Config(sdk = 27)
@PowerMockIgnore({ "org.mockito.*", "org.powermock.*", "org.robolectric.*", "android.os.*" })
public class RadioManager_ModuleProperties_UnitTest {

    RadioManager.ModuleProperties mModuleProperties = makeModuleProperties();

    /*
     * UnitTest_ModuleProperties_1
     */

    @Test
    public void UnitTest_ModuleProperties_1() {

        assertEquals(1, mModuleProperties.getId());
    }

    /*
     * UnitTest_ModuleProperties_2
     */

    @Test
    public void UnitTest_ModuleProperties_2() {

        assertEquals("UnitTest", mModuleProperties.getServiceName());
    }

    /*
     * UnitTest_ModuleProperties_3
     */

    @Test
    public void UnitTest_ModuleProperties_3() {

        assertEquals("melco", mModuleProperties.getImplementor());
    }

    /*
     * UnitTest_ModuleProperties_4
     */

    @Test
    public void UnitTest_ModuleProperties_4() {

        assertEquals("ExtendedRadioFramework", mModuleProperties.getProduct());
    }

    /*
     * UnitTest_ModuleProperties_5
     */

    @Test
    public void UnitTest_ModuleProperties_5() {

        assertEquals("00.00.01.00", mModuleProperties.getVersion());
    }

    /*
     * UnitTest_ModuleProperties_6
     */

    @Test
    public void UnitTest_ModuleProperties_6() {

        assertEquals("14564812315", mModuleProperties.getSerial());
    }

    /*
     * UnitTest_ModuleProperties_7
     */

    @Test
    @SuppressWarnings("deprecation")
    public void UnitTest_ModuleProperties_7() throws Exception {

        // FM/AM/DABは必ず入れる
        int len = 3;
        List<RadioManager.BandDescriptor> bands = new ArrayList<>(len);

        HashMap<String, Integer> map = new HashMap<String, Integer>();
        map.put(" 5A", new Integer(174928));
        map.put(" 5B", new Integer(176640));
        map.put(" 5C", new Integer(178352));
        map.put(" 5D", new Integer(180064));
        map.put(" 6A", new Integer(181936));

        // FMのBandDescriptor作成
        bands.add(new RadioManager.FmBandDescriptor(RadioStandard.BAND_FM,
                    87500,
                    10800,
                    100,
                    100,
                    true,    // 必ずFMはサポート
                    RadioStandard.DEEMPHASIS_D50,
                    RadioStandard.RDS_TYPE_RDS
        ));
        // AMのBandDescriptor作成
        bands.add(new RadioManager.AmBandDescriptor(RadioStandard.BAND_AM,
                    531,
                    1629,
                    9,
                    9,
                    true,                   // 必ずAMはサポート
                    false,                  // TI Support (japan only)
                    false                   // TI Announcement Support (japan only)
        ));
        // DABのBandDescriptor作成
        // TODO DABはDAB実装時に考えること
        bands.add(new RadioManager.DabBandDescriptor(RadioStandard.BAND_DAB,
                    0,
                    0,
                    0,
                    0,
                    false,                              // 必ずDABは非サポート
                map,
                    RadioStandard.SERVICELINK_TYPE_ON   // 全ての種別を強制有効
        ));

        RadioManager.BandDescriptor[] descriptors = bands.toArray(new RadioManager.BandDescriptor[bands.size()]);
        boolean flg = Objects.equals(descriptors, mModuleProperties.getBands());
        assertEquals(descriptors, mModuleProperties.getBands());
    }

    /*
     * UnitTest_ModuleProperties_8
     */

    @Test
    @SuppressWarnings("deprecation")
    public void UnitTest_ModuleProperties_8() {

        assertEquals(true, mModuleProperties.isProgramIdentifierSupported(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY));
        assertEquals(true, mModuleProperties.isProgramIdentifierSupported(ProgramSelector.IDENTIFIER_TYPE_RDS_PI));
        assertEquals(true, mModuleProperties.isProgramIdentifierSupported(ProgramSelector.IDENTIFIER_TYPE_DAB_SIDECC));
    }

    /*
     * UnitTest_ModuleProperties_9
     */

    @Test
    public void UnitTest_ModuleProperties_9() {

        Map<String, String> vendorInfos = new HashMap<>();
        vendorInfos.put("RDS Type", "RDS");
        vendorInfos.put("Support Bands", "FM,AM,DAB");
        boolean flg = Objects.equals(vendorInfos, mModuleProperties.getVendorInfo());
        assertEquals(true, flg);
    }

    /*
     * UnitTest_ModuleProperties_10
     */

    @Test
    public void UnitTest_ModuleProperties_10() {

        List<RadioManager.TunerProperties> tunerPropertiesList = mModuleProperties.getTunerProperties();

        for(int i=0; i<tunerPropertiesList.size(); i++) {
            RadioManager.TunerProperties tunerProperties = tunerPropertiesList.get(i);
            assertEquals(true, tunerProperties instanceof RadioManager.TunerProperties);
        }
    }

    /*
     * UnitTest_arrayToSet_1
     */

    @Test
    public void arrayToSet() throws Exception {

        int[] testIntAray = new int[1];
        testIntAray[0] = 1;

        Set<Integer> testSet = new TreeSet<>();
        testSet.add(1);

        Method method = RadioManager.ModuleProperties.class.getDeclaredMethod("arrayToSet", int[].class);
        method.setAccessible(true);

        assertEquals(testSet, method.invoke(mModuleProperties, testIntAray));
    }

    /*
     * UnitTest_setToArray_1
     */

    @Test
    public void setToArray() throws Exception {

        Set<Integer> testSet = new TreeSet<>();
        testSet.add(1);

        Method method = RadioManager.ModuleProperties.class.getDeclaredMethod("setToArray", Set.class);
        method.setAccessible(true);

        assertEquals(true, method.invoke(mModuleProperties, testSet) instanceof int[]);
    }

    /*
     * UnitTest_getId_1
     */

    @Test
    public void UnitTest_getId_1() {

        assertEquals(1, mModuleProperties.getId());
    }

    /*
     * UnitTest_getServiceName_1
     */

    @Test
    public void UnitTest_getServiceName_1() {

        assertEquals("UnitTest", mModuleProperties.getServiceName());
    }

    /*
     * UnitTest_getImplementor_1
     */

    @Test
    public void UnitTest_getImplementor_1() {

        assertEquals("melco", mModuleProperties.getImplementor());
    }

    /*
     * UnitTest_getProduct_1
     */

    @Test
    public void UnitTest_getProduct_1() {

        assertEquals("ExtendedRadioFramework", mModuleProperties.getProduct());
    }

    /*
     * UnitTest_getVersion_1
     */

    @Test
    public void UnitTest_getVersion_1() {

        assertEquals("00.00.01.00", mModuleProperties.getVersion());
    }

    /*
     * UnitTest_getSerial_1
     */

    @Test
    public void UnitTest_getSerial_1() {

        assertEquals("14564812315", mModuleProperties.getSerial());
    }

    /*
     * UnitTest_isProgramIdentifierSupported_1
     */

    @Test
    public void UnitTest_isProgramIdentifierSupported_1() {

        assertEquals(true,
                mModuleProperties.isProgramIdentifierSupported(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY));
    }

    /*
     * UnitTest_isProgramIdentifierSupported_2
     */

    @Test
    public void UnitTest_isProgramIdentifierSupported_2() {

        assertEquals(false, mModuleProperties.isProgramIdentifierSupported(-1));// 無効な値
    }

    /*
     * UnitTest_getVendorInfo_1
     */

    @Test
    public void UnitTest_getVendorInfo_1() {

        Map<String, String> vendorInfos = new HashMap<>();
        vendorInfos.put("RDS Type", "RDS");
        vendorInfos.put("Support Bands", "FM,AM,DAB");

        assertEquals(vendorInfos, mModuleProperties.getVendorInfo());
    }

    /*
     * UnitTest_getBand_1
     */

    @Test
    @SuppressWarnings("deprecation")
    public void UnitTest_getBand_1() {

        // FM/AM/DABは必ず入れる
        int len = 3;
        List<RadioManager.BandDescriptor> bands = new ArrayList<>(len);

        HashMap<String, Integer> map = new HashMap<String, Integer>();
        map.put(" 5A", new Integer(174928));
        map.put(" 5B", new Integer(176640));
        map.put(" 5C", new Integer(178352));
        map.put(" 5D", new Integer(180064));
        map.put(" 6A", new Integer(181936));

        // FMのBandDescriptor作成
        bands.add(new RadioManager.FmBandDescriptor(RadioStandard.BAND_FM,
                    87500,
                    10800,
                    100,
                    100,
                    true,    // 必ずFMはサポート
                    RadioStandard.DEEMPHASIS_D50,
                    RadioStandard.RDS_TYPE_RDS
        ));
        // AMのBandDescriptor作成
        bands.add(new RadioManager.AmBandDescriptor(RadioStandard.BAND_AM,
                    531,
                    1629,
                    9,
                    9,
                    true,                   // 必ずAMはサポート
                    false,                  // TI Support (japan only)
                    false                   // TI Announcement Support (japan only)
        ));
        // DABのBandDescriptor作成
        // TODO DABはDAB実装時に考えること
        bands.add(new RadioManager.DabBandDescriptor(RadioStandard.BAND_DAB,
                    0,
                    0,
                    0,
                    0,
                    false,                              // 必ずDABは非サポート
                map,
                    RadioStandard.SERVICELINK_TYPE_ON   // 全ての種別を強制有効
        ));

        RadioManager.BandDescriptor[] descriptors = bands.toArray(new RadioManager.BandDescriptor[bands.size()]);

        assertEquals(descriptors, mModuleProperties.getBands());
    }

    /*
     * UnitTest_getTunerProperties_1
     */

    @Test
    public void UnitTest_getTunerProperties_1() {

        List<RadioManager.TunerProperties> tunerPropertiesList = mModuleProperties.getTunerProperties();

        for(int i=0; i<tunerPropertiesList.size(); i++) {
            RadioManager.TunerProperties tunerProperties = tunerPropertiesList.get(i);
            assertEquals(true, tunerProperties instanceof RadioManager.TunerProperties);
        }
    }

    /*
     * UnitTest_getVariantCoding_1
     */

    @Test
    public void UnitTest_getVariantCoding_1() {

        RadioManager.VariantCoding variantCoding = mModuleProperties.getVariantCoding();

        assertNotNull(variantCoding.getAm());
        assertNotNull(variantCoding.getFm());
        assertNotNull(variantCoding.getDab());
    }

    /*
     * UnitTest_getVariantCoding_2
     */

    @Test
    @SuppressWarnings("deprecation")
    public void UnitTest_getVariantCoding_2() {

        // FM/AM/DABは必ず入れる
        int len = 3;
        List<RadioManager.BandDescriptor> bands = new ArrayList<>(len);

        HashMap<String, Integer> map = new HashMap<String, Integer>();
        map.put(" 5A", new Integer(174928));
        map.put(" 5B", new Integer(176640));
        map.put(" 5C", new Integer(178352));
        map.put(" 5D", new Integer(180064));
        map.put(" 6A", new Integer(181936));

        // FMのBandDescriptor作成
        bands.add(new RadioManager.FmBandDescriptor(RadioStandard.BAND_FM_HD,
                87500,
                10800,
                100,
                100,
                true,    // 必ずFMはサポート
                RadioStandard.DEEMPHASIS_D50,
                RadioStandard.RDS_TYPE_RDS
        ));
        // AMのBandDescriptor作成
        bands.add(new RadioManager.AmBandDescriptor(RadioStandard.BAND_AM_HD,
                531,
                1629,
                9,
                9,
                true,                   // 必ずAMはサポート
                false,                  // TI Support (japan only)
                false                   // TI Announcement Support (japan only)
        ));
        // DABのBandDescriptor作成
        // TODO DABはDAB実装時に考えること
        bands.add(new RadioManager.DabBandDescriptor(RadioStandard.BAND_INVALID,
                0,
                0,
                0,
                0,
                false,                              // 必ずDABは非サポート
                map,
                RadioStandard.SERVICELINK_TYPE_ON   // 全ての種別を強制有効
        ));

        int[] supportedIdentifierTypes = {
                ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY,
                ProgramSelector.IDENTIFIER_TYPE_RDS_PI,
                ProgramSelector.IDENTIFIER_TYPE_DAB_SIDECC
        };

        RadioManager.TunerProperties properties = new RadioManager.TunerProperties(RadioStandard.BAND_FM, RadioCommon.TUNER_TYPE_MAIN);
        List<RadioManager.TunerProperties> tunerProperties = new ArrayList<>();
        tunerProperties.add(properties);

        Map<String, String> vendorInfos = new HashMap<>();
        vendorInfos.put("RDS Type", "RDS");
        vendorInfos.put("Support Bands", "FM,AM,DAB");

        RadioManager.ModuleProperties moduleProperties = new RadioManager.ModuleProperties(
                1,
                "UnitTest",

                "melco",
                "ExtendedRadioFramework",
                "00.00.01.00",
                "14564812315",

                bands.toArray(new RadioManager.BandDescriptor[bands.size()]),
                supportedIdentifierTypes,
                vendorInfos,
                tunerProperties
        );

        RadioManager.VariantCoding variantCoding = moduleProperties.getVariantCoding();

        assertNotNull(variantCoding.getAm());
        assertNotNull(variantCoding.getFm());
        assertNull(variantCoding.getDab());
    }

    /*
     * UnitTest_ModuleProperties_11
     */

    @Test
    public void UnitTest_ModuleProperties_11() throws Exception {
        Parcel in = Parcel.obtain();
        RadioManager.ModuleProperties moduleProperties = makeModuleProperties();
        moduleProperties.writeToParcel(in, 0);
        in.setDataPosition(0);

        Class<?>[] param = new Class[]{Parcel.class};
        Constructor<?> constructor = RadioManager.ModuleProperties.class.getDeclaredConstructor(param);
        constructor.setAccessible(true);
        RadioManager.ModuleProperties moduleProperties1 = (RadioManager.ModuleProperties)constructor.newInstance(in);

        assertEquals(moduleProperties.getId(), moduleProperties1.getId());
        assertEquals(moduleProperties.getServiceName(), moduleProperties1.getServiceName());
        assertEquals(moduleProperties.getImplementor(), moduleProperties1.getImplementor());
        assertEquals(moduleProperties.getProduct(), moduleProperties1.getProduct());
        assertEquals(moduleProperties.getVersion(), moduleProperties1.getVersion());
        assertEquals(moduleProperties.getSerial(), moduleProperties1.getSerial());
        assertEquals(moduleProperties.getVendorInfo(), moduleProperties1.getVendorInfo());
        assertEquals(moduleProperties.getTunerProperties(), moduleProperties1.getTunerProperties());
        assertEquals(moduleProperties.getVariantCoding(), moduleProperties1.getVariantCoding());
        assertEquals(moduleProperties.toString(), moduleProperties1.toString());
    }

    /*
     * UnitTest_ModuleProperties_12
     */

    @Test
    @Ignore("ParcelのwriteToPacelにmSupportedIdentifierTypesの書き込みが足りていないので試験が出来ない")
    public void UnitTest_ModuleProperties_12() {
    }

    /*
     * UnitTest_ModuleProperties_13
     */
    @Test
    @Ignore("ParcelのwriteToPacelにmSupportedIdentifierTypesの書き込みが足りていないので試験が出来ない")
    public void UnitTest_ModuleProperties_13() {
    }

    /*
     * UnitTest_ModuleProperties_14
     */
    @Test
    @Ignore("ParcelのwriteToPacelにmSupportedIdentifierTypesの書き込みが足りていないので試験が出来ない")
    public void UnitTest_ModuleProperties_14() {
    }

    /*
     * UnitTest_ModuleProperties_15
     */
    @Test
    @Ignore("ParcelのwriteToPacelにmSupportedIdentifierTypesの書き込みが足りていないので試験が出来ない")
    public void UnitTest_ModuleProperties_15() {
    }

    /*
     * UnitTest_ModuleProperties_16
     */
    @Test
    @Ignore("ParcelのwriteToPacelにmSupportedIdentifierTypesの書き込みが足りていないので試験が出来ない")
    public void UnitTest_ModuleProperties_16() {
    }

    /*
     * UnitTest_ModuleProperties_17
     */
    @Test
    @Ignore("ParcelのwriteToPacelにmSupportedIdentifierTypesの書き込みが足りていないので試験が出来ない")
    public void UnitTest_ModuleProperties_17() {
    }

    /*
     * UnitTest_ModuleProperties_18
     */
    @Test
    @Ignore("ParcelのwriteToPacelにmSupportedIdentifierTypesの書き込みが足りていないので試験が出来ない")
    public void UnitTest_ModuleProperties_18() {
    }

    /*
     * UnitTest_ModuleProperties_19
     */
    @Test
    @Ignore("ParcelのwriteToPacelにmSupportedIdentifierTypesの書き込みが足りていないので試験が出来ない")
    public void UnitTest_ModuleProperties_19() {
    }

    /*
     * UnitTest_ModuleProperties_20
     */
    @Test
    @Ignore("ParcelのwriteToPacelにmSupportedIdentifierTypesの書き込みが足りていないので試験が出来ない")
    public void UnitTest_ModuleProperties_20() {
    }

    /*
     * UnitTest_ModuleProperties_21
     */
    @Test
    @Ignore("ParcelのwriteToPacelにmSupportedIdentifierTypesの書き込みが足りていないので試験が出来ない")
    public void UnitTest_ModuleProperties_21() {
    }

    /*
     * UnitTest_ModuleProperties_22
     */
    @Test
    @Ignore("ParcelのwriteToPacelにmSupportedIdentifierTypesの書き込みが足りていないので試験が出来ない")
    public void UnitTest_ModuleProperties_22() {
    }

    /*
     * UnitTest_ModuleProperties_23
     */
    @Test
    @Ignore("ParcelのwriteToPacelにmSupportedIdentifierTypesの書き込みが足りていないので試験が出来ない")
    public void UnitTest_ModuleProperties_23() {
    }

    /*
     * UnitTest_ModuleProperties_24
     */
    @Test
    @SuppressWarnings("deprecation")
    public void UnitTest_ModuleProperties_24() {
        int len = 3;
        List<RadioManager.BandDescriptor> bands = new ArrayList<>(len);

        HashMap<String, Integer> map = new HashMap<String, Integer>();
        map.put(" 5A", new Integer(174928));
        map.put(" 5B", new Integer(176640));
        map.put(" 5C", new Integer(178352));
        map.put(" 5D", new Integer(180064));
        map.put(" 6A", new Integer(181936));

        // FMのBandDescriptor作成
        bands.add(new RadioManager.FmBandDescriptor(RadioStandard.BAND_FM,
                87500,
                10800,
                100,
                100,
                true,    // 必ずFMはサポート
                RadioStandard.DEEMPHASIS_D50,
                RadioStandard.RDS_TYPE_RDS
        ));
        // AMのBandDescriptor作成
        bands.add(new RadioManager.AmBandDescriptor(RadioStandard.BAND_AM,
                531,
                1629,
                9,
                9,
                true,                   // 必ずAMはサポート
                false,                  // TI Support (japan only)
                false                   // TI Announcement Support (japan only)
        ));
        // DABのBandDescriptor作成
        // TODO DABはDAB実装時に考えること
        bands.add(new RadioManager.DabBandDescriptor(RadioStandard.BAND_DAB,
                0,
                0,
                0,
                0,
                false,                              // 必ずDABは非サポート
                map,
                RadioStandard.SERVICELINK_TYPE_ON   // 全ての種別を強制有効
        ));

        int[] supportedIdentifierTypes = {
                ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY,
                ProgramSelector.IDENTIFIER_TYPE_RDS_PI,
                ProgramSelector.IDENTIFIER_TYPE_DAB_SIDECC
        };

        RadioManager.TunerProperties properties = new RadioManager.TunerProperties(RadioStandard.BAND_FM, RadioCommon.TUNER_TYPE_MAIN);
        List<RadioManager.TunerProperties> tunerProperties = new ArrayList<>();
        tunerProperties.add(properties);

        Map<String, String> vendorInfos = new HashMap<>();
        vendorInfos.put("RDS Type", "RDS");
        vendorInfos.put("Support Bands", "FM,AM,DAB");

        RadioManager.ModuleProperties moduleProperties = new RadioManager.ModuleProperties(
                1,
                "UnitTest",

                "melco",
                "ExtendedRadioFramework",
                "00.00.01.00",
                "14564812315",

                bands.toArray(new RadioManager.BandDescriptor[bands.size()]),
                supportedIdentifierTypes,
                null,
                tunerProperties
        );


        boolean result = moduleProperties.getVendorInfo().isEmpty();

        assertEquals(true, result);
    }


    /*
     * UnitTest_createFromParcel_1
     */
    @Test
    @Ignore("ParcelのwriteToPacelにmSupportedIdentifierTypesの書き込みが足りていないので試験が出来ない")
    public void UnitTest_createFromParcel_1() {
    }

    /*
     * UnitTest_newArray_1
     */
    @Test
    @Ignore("ParcelにてAOSP部分でエクセプションが出るため保留")
    public void UnitTest_newArray_1() {
    }

    /*
     * UnitTest_writeToParcel_1
     */
    @Test
    public void UnitTest_writeToParcel_1() {
        Parcel dest = Parcel.obtain();
        int flags = 1;

        mModuleProperties.writeToParcel(dest, flags);
    }

    /*
     * UnitTest_writeToParcel_2
     */
    @Test
    @Ignore("ParcelにてAOSP部分でエクセプションが出るため保留")
    public void UnitTest_writeToParcel_2() {
    }

    /*
     * UnitTest_writeToParcel_3
     */
    @Test
    @Ignore("ParcelにてAOSP部分でエクセプションが出るため保留")
    public void UnitTest_writeToParcel_3() {
    }

    /*
     * UnitTest_writeToParcel_4
     */
    @Test
    @Ignore("ParcelにてAOSP部分でエクセプションが出るため保留")
    public void UnitTest_writeToParcel_4() {
    }

    /*
     * UnitTest_writeToParcel_5
     */
    @Test
    @Ignore("ParcelにてAOSP部分でエクセプションが出るため保留")
    public void UnitTest_writeToParcel_5() {
    }

    /*
     * UnitTest_writeToParcel_6
     */
    @Test
    @Ignore("ParcelにてAOSP部分でエクセプションが出るため保留")
    public void UnitTest_writeToParcel_6() {
    }

    /*
     * UnitTest_writeToParcel_7
     */
    @Test
    @Ignore("ParcelにてAOSP部分でエクセプションが出るため保留")
    public void UnitTest_writeToParcel_7() {
    }

    /*
     * UnitTest_writeToParcel_8
     */
    @Test
    @Ignore("ParcelにてAOSP部分でエクセプションが出るため保留")
    public void UnitTest_writeToParcel_8() {
    }

    /*
     * UnitTest_writeToParcel_9
     */
    @Test
    @Ignore("ParcelにてAOSP部分でエクセプションが出るため保留")
    public void UnitTest_writeToParcel_9() {
    }

    /*
     * UnitTest_describeContents_1
     */
    @Test
    public void UnitTest_describeContents_1() {

        assertEquals(0 , mModuleProperties.describeContents());
    }

    /*
     * UnitTest_toString_1
     */

    @Test

    public void UnitTest_toString_1() {

        String str = mModuleProperties.toString();
        boolean flgNotEqual = !str.equals("");

        // 空文字以外の文字列返却をOKとする
        assertEquals(true, flgNotEqual);
    }


    /*
     * UnitTest_hashCode_1
     */
    @Test
    public void UnitTest_hashCode_1() {

        int hash = mModuleProperties.hashCode();
        boolean flgNotEqual = false;
        if(hash != 0) {
            flgNotEqual = true;
        }

        // 0でなければをOKとする
        assertEquals(true, flgNotEqual);

    }


    /*
     * UnitTest_equals_1
     */
    @Test
    @SuppressWarnings("deprecation")
    public void UnitTest_equals_1() {

        int len = 3;
        List<RadioManager.BandDescriptor> bands = new ArrayList<>(len);

        // FMのBandDescriptor作成
        bands.add(new RadioManager.FmBandDescriptor(RadioStandard.BAND_FM,
                    87500,
                    10800,
                    100,
                    100,
                    true,    // 必ずFMはサポート
                    RadioStandard.DEEMPHASIS_D50,
                    RadioStandard.RDS_TYPE_RDS
        ));
        // AMのBandDescriptor作成
        bands.add(new RadioManager.AmBandDescriptor(RadioStandard.BAND_AM,
                    531,
                    1629,
                    9,
                    9,
                    true,                   // 必ずAMはサポート
                    false,                  // TI Support (japan only)
                    false                   // TI Announcement Support (japan only)
        ));
        // DABのBandDescriptor作成
        // TODO DABはDAB実装時に考えること
        bands.add(new RadioManager.DabBandDescriptor(RadioStandard.BAND_DAB,
                    0,
                    0,
                    0,
                    0,
                    false,                              // 必ずDABは非サポート
                    null,
                    RadioStandard.SERVICELINK_TYPE_ON   // 全ての種別を強制有効
        ));

        int[] supportedIdentifierTypes = {
            ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY,
            ProgramSelector.IDENTIFIER_TYPE_RDS_PI,
            ProgramSelector.IDENTIFIER_TYPE_DAB_SIDECC
        };

        RadioManager.TunerProperties properties = new RadioManager.TunerProperties(RadioStandard.BAND_FM, RadioCommon.TUNER_TYPE_MAIN);
        List<RadioManager.TunerProperties> tunerProperties = new ArrayList<>();
        tunerProperties.add(properties);

        Map<String, String> vendorInfos = new HashMap<>();
        vendorInfos.put("RDS Type", "RDS");
        vendorInfos.put("Support Bands", "FM,AM,DAB");

        RadioManager.BandDescriptor[] descriptors = bands.toArray(new RadioManager.BandDescriptor[bands.size()]);

        RadioManager.ModuleProperties modulePropertiesDest = new RadioManager.ModuleProperties(
            1,
            "UnitTest",

            "melco",
            "ExtendedRadioFramework",
            "00.00.01.00",
            "14564812315",

            descriptors,
            supportedIdentifierTypes,
            vendorInfos,
                tunerProperties
        );

        RadioManager.ModuleProperties modulePropertiesSrc = new RadioManager.ModuleProperties(
            1,
            "UnitTest",

            "melco",
            "ExtendedRadioFramework",
            "00.00.01.00",
            "14564812315",

            descriptors,
            supportedIdentifierTypes,
            vendorInfos,
                tunerProperties
        );

        boolean flgEqual = modulePropertiesDest.equals(modulePropertiesSrc);

        assertEquals(true, flgEqual);

    }

    /*
     * UnitTest_equals_2
     */
    @Test
    @SuppressWarnings("deprecation")
    public void UnitTest_equals_2() {

        int len = 3;
        List<RadioManager.BandDescriptor> bands = new ArrayList<>(len);

        // FMのBandDescriptor作成
        bands.add(new RadioManager.FmBandDescriptor(RadioStandard.BAND_FM,
                    87500,
                    10800,
                    100,
                    100,
                    true,    // 必ずFMはサポート
                    RadioStandard.DEEMPHASIS_D50,
                    RadioStandard.RDS_TYPE_RDS
        ));
        // AMのBandDescriptor作成
        bands.add(new RadioManager.AmBandDescriptor(RadioStandard.BAND_AM,
                    531,
                    1629,
                    9,
                    9,
                    true,                   // 必ずAMはサポート
                    false,                  // TI Support (japan only)
                    false                   // TI Announcement Support (japan only)
        ));
        // DABのBandDescriptor作成
        // TODO DABはDAB実装時に考えること
        bands.add(new RadioManager.DabBandDescriptor(RadioStandard.BAND_DAB,
                    0,
                    0,
                    0,
                    0,
                    false,                              // 必ずDABは非サポート
                    null,
                    RadioStandard.SERVICELINK_TYPE_ON   // 全ての種別を強制有効
        ));

        int[] supportedIdentifierTypes = {
            ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY,
            ProgramSelector.IDENTIFIER_TYPE_RDS_PI,
            ProgramSelector.IDENTIFIER_TYPE_DAB_SIDECC
        };

        RadioManager.TunerProperties properties = new RadioManager.TunerProperties(RadioStandard.BAND_FM, RadioCommon.TUNER_TYPE_MAIN);
        List<RadioManager.TunerProperties> tunerProperties = new ArrayList<>();
        tunerProperties.add(properties);

        Map<String, String> vendorInfos = new HashMap<>();
        vendorInfos.put("RDS Type", "RDS");
        vendorInfos.put("Support Bands", "FM,AM,DAB");

        RadioManager.ModuleProperties moduleProperties = new RadioManager.ModuleProperties(
            1,
            "UnitTest",

            "melco",
            "ExtendedRadioFramework",
            "00.00.01.00",
            "14564812315",

            bands.toArray(new RadioManager.BandDescriptor[bands.size()]),
            supportedIdentifierTypes,
            vendorInfos,
                tunerProperties
        );

        boolean flgEqual = moduleProperties.equals(moduleProperties);

        assertEquals(true, flgEqual);

    }

    /*
     * UnitTest_equals_3
     */
    @Test
    public void UnitTest_equals_3() {

        Object target = new Object();
        boolean flgEqual = mModuleProperties.equals(target);

        assertEquals(false, flgEqual);

    }

    /*
     * UnitTest_equals_4
     */
    @Test
    @SuppressWarnings("deprecation")
    public void UnitTest_equals_4() {

        int len = 3;
        List<RadioManager.BandDescriptor> bands = new ArrayList<>(len);

        // FMのBandDescriptor作成
        bands.add(new RadioManager.FmBandDescriptor(RadioStandard.BAND_FM,
                    87500,
                    10800,
                    100,
                    100,
                    true,    // 必ずFMはサポート
                    RadioStandard.DEEMPHASIS_D50,
                    RadioStandard.RDS_TYPE_RDS
        ));
        // AMのBandDescriptor作成
        bands.add(new RadioManager.AmBandDescriptor(RadioStandard.BAND_AM,
                    531,
                    1629,
                    9,
                    9,
                    true,                   // 必ずAMはサポート
                    false,                  // TI Support (japan only)
                    false                   // TI Announcement Support (japan only)
        ));
        // DABのBandDescriptor作成
        // TODO DABはDAB実装時に考えること
        bands.add(new RadioManager.DabBandDescriptor(RadioStandard.BAND_DAB,
                    0,
                    0,
                    0,
                    0,
                    false,                              // 必ずDABは非サポート
                    null,
                    RadioStandard.SERVICELINK_TYPE_ON   // 全ての種別を強制有効
        ));

        int[] supportedIdentifierTypes = {
            ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY,
            ProgramSelector.IDENTIFIER_TYPE_RDS_PI,
            ProgramSelector.IDENTIFIER_TYPE_DAB_SIDECC
        };

        RadioManager.TunerProperties properties = new RadioManager.TunerProperties(RadioStandard.BAND_FM, RadioCommon.TUNER_TYPE_MAIN);
        List<RadioManager.TunerProperties> tunerProperties = new ArrayList<>();
        tunerProperties.add(properties);

        Map<String, String> vendorInfos = new HashMap<>();
        vendorInfos.put("RDS Type", "RDS");
        vendorInfos.put("Support Bands", "FM,AM,DAB");

        RadioManager.ModuleProperties modulePropertiesDest = new RadioManager.ModuleProperties(
            1,
            "UnitTest",

            "melco",
            "ExtendedRadioFramework",
            "00.00.01.00",
            "14564812315",

            bands.toArray(new RadioManager.BandDescriptor[bands.size()]),
            supportedIdentifierTypes,
            vendorInfos,
                tunerProperties
        );

        RadioManager.ModuleProperties modulePropertiesSrc = new RadioManager.ModuleProperties(
            2,
            "UnitTest",

            "melco",
            "ExtendedRadioFramework",
            "00.00.01.00",
            "14564812315",

            bands.toArray(new RadioManager.BandDescriptor[bands.size()]),
            supportedIdentifierTypes,
            vendorInfos,
                tunerProperties
        );

        boolean flgEqual = modulePropertiesDest.equals(modulePropertiesSrc);

        assertEquals(false, flgEqual);

    }

    /*
     * UnitTest_equals_5
     */
    @Test
    @SuppressWarnings("deprecation")
    public void UnitTest_equals_5() {

        int len = 3;
        List<RadioManager.BandDescriptor> bands = new ArrayList<>(len);

        // FMのBandDescriptor作成
        bands.add(new RadioManager.FmBandDescriptor(RadioStandard.BAND_FM,
                    87500,
                    10800,
                    100,
                    100,
                    true,    // 必ずFMはサポート
                    RadioStandard.DEEMPHASIS_D50,
                    RadioStandard.RDS_TYPE_RDS
        ));
        // AMのBandDescriptor作成
        bands.add(new RadioManager.AmBandDescriptor(RadioStandard.BAND_AM,
                    531,
                    1629,
                    9,
                    9,
                    true,                   // 必ずAMはサポート
                    false,                  // TI Support (japan only)
                    false                   // TI Announcement Support (japan only)
        ));
        // DABのBandDescriptor作成
        // TODO DABはDAB実装時に考えること
        bands.add(new RadioManager.DabBandDescriptor(RadioStandard.BAND_DAB,
                    0,
                    0,
                    0,
                    0,
                    false,                              // 必ずDABは非サポート
                    null,
                    RadioStandard.SERVICELINK_TYPE_ON   // 全ての種別を強制有効
        ));

        int[] supportedIdentifierTypes = {
            ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY,
            ProgramSelector.IDENTIFIER_TYPE_RDS_PI,
            ProgramSelector.IDENTIFIER_TYPE_DAB_SIDECC
        };

        Map<String, String> vendorInfos = new HashMap<>();
        vendorInfos.put("RDS Type", "RDS");
        vendorInfos.put("Support Bands", "FM,AM,DAB");

        RadioManager.TunerProperties properties = new RadioManager.TunerProperties(RadioStandard.BAND_FM, RadioCommon.TUNER_TYPE_MAIN);
        List<RadioManager.TunerProperties> tunerProperties = new ArrayList<>();
        tunerProperties.add(properties);

        RadioManager.ModuleProperties modulePropertiesDest = new RadioManager.ModuleProperties(
            1,
            "Test",

            "melco",
            "ExtendedRadioFramework",
            "00.00.01.00",
            "14564812315",

            bands.toArray(new RadioManager.BandDescriptor[bands.size()]),
            supportedIdentifierTypes,
            vendorInfos,
                tunerProperties
        );

        RadioManager.ModuleProperties modulePropertiesSrc = new RadioManager.ModuleProperties(
            1,
            "UnitTest",

            "melco",
            "ExtendedRadioFramework",
            "00.00.01.00",
            "14564812315",

            bands.toArray(new RadioManager.BandDescriptor[bands.size()]),
            supportedIdentifierTypes,
            vendorInfos,
                tunerProperties
        );

        boolean flgEqual = modulePropertiesDest.equals(modulePropertiesSrc);

        assertEquals(false, flgEqual);

    }

    /*
     * UnitTest_equals_6
     */
    @Test
    @SuppressWarnings("deprecation")
    public void UnitTest_equals_6() {

        int len = 3;
        List<RadioManager.BandDescriptor> bands = new ArrayList<>(len);

        // FMのBandDescriptor作成
        bands.add(new RadioManager.FmBandDescriptor(RadioStandard.BAND_FM,
                    87500,
                    10800,
                    100,
                    100,
                    true,    // 必ずFMはサポート
                    RadioStandard.DEEMPHASIS_D50,
                    RadioStandard.RDS_TYPE_RDS
        ));
        // AMのBandDescriptor作成
        bands.add(new RadioManager.AmBandDescriptor(RadioStandard.BAND_AM,
                    531,
                    1629,
                    9,
                    9,
                    true,                   // 必ずAMはサポート
                    false,                  // TI Support (japan only)
                    false                   // TI Announcement Support (japan only)
        ));
        // DABのBandDescriptor作成
        // TODO DABはDAB実装時に考えること
        bands.add(new RadioManager.DabBandDescriptor(RadioStandard.BAND_DAB,
                    0,
                    0,
                    0,
                    0,
                    false,                              // 必ずDABは非サポート
                    null,
                    RadioStandard.SERVICELINK_TYPE_ON   // 全ての種別を強制有効
        ));

        int[] supportedIdentifierTypes = {
            ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY,
            ProgramSelector.IDENTIFIER_TYPE_RDS_PI,
            ProgramSelector.IDENTIFIER_TYPE_DAB_SIDECC
        };

        RadioManager.TunerProperties properties = new RadioManager.TunerProperties(RadioStandard.BAND_FM, RadioCommon.TUNER_TYPE_MAIN);
        List<RadioManager.TunerProperties> tunerProperties = new ArrayList<>();
        tunerProperties.add(properties);

        Map<String, String> vendorInfos = new HashMap<>();
        vendorInfos.put("RDS Type", "RDS");
        vendorInfos.put("Support Bands", "FM,AM,DAB");

        RadioManager.ModuleProperties modulePropertiesDest = new RadioManager.ModuleProperties(
            1,
            "UnitTest",

            "melco",
            "ExtendedRadioFramework",
            "00.00.01.00",
            "14564812315",

            bands.toArray(new RadioManager.BandDescriptor[bands.size()]),
            supportedIdentifierTypes,
            vendorInfos,
                tunerProperties
        );

        RadioManager.ModuleProperties modulePropertiesSrc = new RadioManager.ModuleProperties(
            1,
            "UnitTest",

            "melcoRadio",
            "ExtendedRadioFramework",
            "00.00.01.00",
            "14564812315",

            bands.toArray(new RadioManager.BandDescriptor[bands.size()]),
            supportedIdentifierTypes,
            vendorInfos,
                tunerProperties
        );

        boolean flgEqual = modulePropertiesDest.equals(modulePropertiesSrc);

        assertEquals(false, flgEqual);

    }

    /*
     * UnitTest_equals_7
     */
    @Test
    @SuppressWarnings("deprecation")
    public void UnitTest_equals_7() {

        int len = 3;
        List<RadioManager.BandDescriptor> bands = new ArrayList<>(len);

        // FMのBandDescriptor作成
        bands.add(new RadioManager.FmBandDescriptor(RadioStandard.BAND_FM,
                    87500,
                    10800,
                    100,
                    100,
                    true,    // 必ずFMはサポート
                    RadioStandard.DEEMPHASIS_D50,
                    RadioStandard.RDS_TYPE_RDS
        ));
        // AMのBandDescriptor作成
        bands.add(new RadioManager.AmBandDescriptor(RadioStandard.BAND_AM,
                    531,
                    1629,
                    9,
                    9,
                    true,                   // 必ずAMはサポート
                    false,                  // TI Support (japan only)
                    false                   // TI Announcement Support (japan only)
        ));
        // DABのBandDescriptor作成
        // TODO DABはDAB実装時に考えること
        bands.add(new RadioManager.DabBandDescriptor(RadioStandard.BAND_DAB,
                    0,
                    0,
                    0,
                    0,
                    false,                              // 必ずDABは非サポート
                    null,
                    RadioStandard.SERVICELINK_TYPE_ON   // 全ての種別を強制有効
        ));

        int[] supportedIdentifierTypes = {
            ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY,
            ProgramSelector.IDENTIFIER_TYPE_RDS_PI,
            ProgramSelector.IDENTIFIER_TYPE_DAB_SIDECC
        };

        RadioManager.TunerProperties properties = new RadioManager.TunerProperties(RadioStandard.BAND_FM, RadioCommon.TUNER_TYPE_MAIN);
        List<RadioManager.TunerProperties> tunerProperties = new ArrayList<>();
        tunerProperties.add(properties);

        Map<String, String> vendorInfos = new HashMap<>();
        vendorInfos.put("RDS Type", "RDS");
        vendorInfos.put("Support Bands", "FM,AM,DAB");

        RadioManager.ModuleProperties modulePropertiesDest = new RadioManager.ModuleProperties(
            1,
            "UnitTest",

            "melco",
            "ExtendedRadioFramework",
            "00.00.01.00",
            "14564812315",

            bands.toArray(new RadioManager.BandDescriptor[bands.size()]),
            supportedIdentifierTypes,
            vendorInfos,
                tunerProperties
        );

        RadioManager.ModuleProperties modulePropertiesSrc = new RadioManager.ModuleProperties(
            1,
            "UnitTest",

            "melco",
            "ExtendedRadio",
            "00.00.01.00",
            "14564812315",

            bands.toArray(new RadioManager.BandDescriptor[bands.size()]),
            supportedIdentifierTypes,
            vendorInfos,
                tunerProperties
        );

        boolean flgEqual = modulePropertiesDest.equals(modulePropertiesSrc);

        assertEquals(false, flgEqual);

    }

    /*
     * UnitTest_equals_8
     */
    @Test
    @SuppressWarnings("deprecation")
    public void UnitTest_equals_8() {

        int len = 3;
        List<RadioManager.BandDescriptor> bands = new ArrayList<>(len);

        // FMのBandDescriptor作成
        bands.add(new RadioManager.FmBandDescriptor(RadioStandard.BAND_FM,
                    87500,
                    10800,
                    100,
                    100,
                    true,    // 必ずFMはサポート
                    RadioStandard.DEEMPHASIS_D50,
                    RadioStandard.RDS_TYPE_RDS
        ));
        // AMのBandDescriptor作成
        bands.add(new RadioManager.AmBandDescriptor(RadioStandard.BAND_AM,
                    531,
                    1629,
                    9,
                    9,
                    true,                   // 必ずAMはサポート
                    false,                  // TI Support (japan only)
                    false                   // TI Announcement Support (japan only)
        ));
        // DABのBandDescriptor作成
        // TODO DABはDAB実装時に考えること
        bands.add(new RadioManager.DabBandDescriptor(RadioStandard.BAND_DAB,
                    0,
                    0,
                    0,
                    0,
                    false,                              // 必ずDABは非サポート
                    null,
                    RadioStandard.SERVICELINK_TYPE_ON   // 全ての種別を強制有効
        ));

        int[] supportedIdentifierTypes = {
            ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY,
            ProgramSelector.IDENTIFIER_TYPE_RDS_PI,
            ProgramSelector.IDENTIFIER_TYPE_DAB_SIDECC
        };

        RadioManager.TunerProperties properties = new RadioManager.TunerProperties(RadioStandard.BAND_FM, RadioCommon.TUNER_TYPE_MAIN);
        List<RadioManager.TunerProperties> tunerProperties = new ArrayList<>();
        tunerProperties.add(properties);

        Map<String, String> vendorInfos = new HashMap<>();
        vendorInfos.put("RDS Type", "RDS");
        vendorInfos.put("Support Bands", "FM,AM,DAB");

        RadioManager.ModuleProperties modulePropertiesDest = new RadioManager.ModuleProperties(
            1,
            "UnitTest",

            "melco",
            "ExtendedRadioFramework",
            "00.00.01.00",
            "14564812315",

            bands.toArray(new RadioManager.BandDescriptor[bands.size()]),
            supportedIdentifierTypes,
            vendorInfos,
                tunerProperties
        );

        RadioManager.ModuleProperties modulePropertiesSrc = new RadioManager.ModuleProperties(
            1,
            "UnitTest",

            "melco",
            "ExtendedRadioFramework",
            "00.00.02.00",
            "14564812315",

            bands.toArray(new RadioManager.BandDescriptor[bands.size()]),
            supportedIdentifierTypes,
            vendorInfos,
                tunerProperties
        );

        boolean flgEqual = modulePropertiesDest.equals(modulePropertiesSrc);

        assertEquals(false, flgEqual);

    }

    /*
     * UnitTest_equals_9
     */
    @Test
    @SuppressWarnings("deprecation")
    public void UnitTest_equals_9() {

        int len = 3;
        List<RadioManager.BandDescriptor> bands = new ArrayList<>(len);

        // FMのBandDescriptor作成
        bands.add(new RadioManager.FmBandDescriptor(RadioStandard.BAND_FM,
                    87500,
                    10800,
                    100,
                    100,
                    true,    // 必ずFMはサポート
                    RadioStandard.DEEMPHASIS_D50,
                    RadioStandard.RDS_TYPE_RDS
        ));
        // AMのBandDescriptor作成
        bands.add(new RadioManager.AmBandDescriptor(RadioStandard.BAND_AM,
                    531,
                    1629,
                    9,
                    9,
                    true,                   // 必ずAMはサポート
                    false,                  // TI Support (japan only)
                    false                   // TI Announcement Support (japan only)
        ));
        // DABのBandDescriptor作成
        // TODO DABはDAB実装時に考えること
        bands.add(new RadioManager.DabBandDescriptor(RadioStandard.BAND_DAB,
                    0,
                    0,
                    0,
                    0,
                    false,                              // 必ずDABは非サポート
                    null,
                    RadioStandard.SERVICELINK_TYPE_ON   // 全ての種別を強制有効
        ));

        int[] supportedIdentifierTypes = {
            ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY,
            ProgramSelector.IDENTIFIER_TYPE_RDS_PI,
            ProgramSelector.IDENTIFIER_TYPE_DAB_SIDECC
        };

        RadioManager.TunerProperties properties = new RadioManager.TunerProperties(RadioStandard.BAND_FM, RadioCommon.TUNER_TYPE_MAIN);
        List<RadioManager.TunerProperties> tunerProperties = new ArrayList<>();
        tunerProperties.add(properties);

        Map<String, String> vendorInfos = new HashMap<>();
        vendorInfos.put("RDS Type", "RDS");
        vendorInfos.put("Support Bands", "FM,AM,DAB");

        RadioManager.ModuleProperties modulePropertiesDest = new RadioManager.ModuleProperties(
            1,
            "UnitTest",

            "melco",
            "ExtendedRadioFramework",
            "00.00.01.00",
            "14564812315",

            bands.toArray(new RadioManager.BandDescriptor[bands.size()]),
            supportedIdentifierTypes,
            vendorInfos,
                tunerProperties
        );

        RadioManager.ModuleProperties modulePropertiesSrc = new RadioManager.ModuleProperties(
            1,
            "UnitTest",

            "melco",
            "ExtendedRadioFramework",
            "00.00.01.00",
            "14564812316",

            bands.toArray(new RadioManager.BandDescriptor[bands.size()]),
            supportedIdentifierTypes,
            vendorInfos,
                tunerProperties
        );

        boolean flgEqual = modulePropertiesDest.equals(modulePropertiesSrc);

        assertEquals(false, flgEqual);

    }

    /*
     * UnitTest_equals_10
     */
    @Test
    @SuppressWarnings("deprecation")
    public void UnitTest_equals_10() {

        int len = 3;
        List<RadioManager.BandDescriptor> bands = new ArrayList<>(len);
        List<RadioManager.BandDescriptor> melcoBands = new ArrayList<>(len);

        // FMのBandDescriptor作成
        bands.add(new RadioManager.FmBandDescriptor(RadioStandard.BAND_FM,
                    87500,
                    10800,
                    100,
                    100,
                    true,    // 必ずFMはサポート
                    RadioStandard.DEEMPHASIS_D50,
                    RadioStandard.RDS_TYPE_RDS
        ));
        // AMのBandDescriptor作成
        bands.add(new RadioManager.AmBandDescriptor(RadioStandard.BAND_AM,
                    531,
                    1629,
                    9,
                    9,
                    true,                   // 必ずAMはサポート
                    false,                  // TI Support (japan only)
                    false                   // TI Announcement Support (japan only)
        ));
        // DABのBandDescriptor作成
        // TODO DABはDAB実装時に考えること
        bands.add(new RadioManager.DabBandDescriptor(RadioStandard.BAND_DAB,
                    0,
                    0,
                    0,
                    0,
                    false,                              // 必ずDABは非サポート
                    null,
                    RadioStandard.SERVICELINK_TYPE_ON   // 全ての種別を強制有効
        ));

        // Test用FMのBandDescriptor作成
        melcoBands.add(new RadioManager.FmBandDescriptor(RadioStandard.BAND_FM,
                    87500,
                    10800,
                    100,
                    100,
                    false,    // 必ずFMはサポートだが今回はTest用にfalseにする
                    RadioStandard.DEEMPHASIS_D50,
                    RadioStandard.RDS_TYPE_RDS
        ));

        // Test用AMのBandDescriptor作成
        melcoBands.add(new RadioManager.AmBandDescriptor(RadioStandard.BAND_AM,
                    531,
                    1629,
                    9,
                    9,
                    false,                   // 必ずAMはサポートだが今回はTest用にfalseにする
                    false,                  // TI Support (japan only)
                    false                   // TI Announcement Support (japan only)
        ));
        // Test用DABのBandDescriptor作成
        // TODO DABはDAB実装時に考えること
        melcoBands.add(new RadioManager.DabBandDescriptor(RadioStandard.BAND_DAB,
                    0,
                    0,
                    0,
                    0,
                    false,                              // 必ずDABは非サポート
                   null,
                    RadioStandard.SERVICELINK_TYPE_ON   // 全ての種別を強制有効
        ));


        int[] supportedIdentifierTypes = {
            ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY,
            ProgramSelector.IDENTIFIER_TYPE_RDS_PI,
            ProgramSelector.IDENTIFIER_TYPE_DAB_SIDECC
        };

        RadioManager.TunerProperties properties = new RadioManager.TunerProperties(RadioStandard.BAND_FM, RadioCommon.TUNER_TYPE_MAIN);
        List<RadioManager.TunerProperties> tunerProperties = new ArrayList<>();
        tunerProperties.add(properties);

        Map<String, String> vendorInfos = new HashMap<>();
        vendorInfos.put("RDS Type", "RDS");
        vendorInfos.put("Support Bands", "FM,AM,DAB");

        RadioManager.ModuleProperties modulePropertiesDest = new RadioManager.ModuleProperties(
            1,
            "UnitTest",

            "melco",
            "ExtendedRadioFramework",
            "00.00.01.00",
            "14564812315",

            bands.toArray(new RadioManager.BandDescriptor[bands.size()]),
            supportedIdentifierTypes,
            vendorInfos,
                tunerProperties
        );

        RadioManager.ModuleProperties modulePropertiesSrc = new RadioManager.ModuleProperties(
            1,
            "UnitTest",

            "melco",
            "ExtendedRadioFramework",
            "00.00.01.00",
            "14564812315",

            melcoBands.toArray(new RadioManager.BandDescriptor[melcoBands.size()]),
            supportedIdentifierTypes,
            vendorInfos,
                tunerProperties
        );

        boolean flgEqual = modulePropertiesDest.equals(modulePropertiesSrc);

        assertEquals(false, flgEqual);
    }

    /*
     * UnitTest_equals_11
     */
    @Test
    @SuppressWarnings("deprecation")
    public void UnitTest_equals_11() {

        int len = 3;
        List<RadioManager.BandDescriptor> bands = new ArrayList<>(len);

        // FMのBandDescriptor作成
        bands.add(new RadioManager.FmBandDescriptor(RadioStandard.BAND_FM,
                87500,
                10800,
                100,
                100,
                true,    // 必ずFMはサポート
                RadioStandard.DEEMPHASIS_D50,
                RadioStandard.RDS_TYPE_RDS
        ));
        // AMのBandDescriptor作成
        bands.add(new RadioManager.AmBandDescriptor(RadioStandard.BAND_AM,
                531,
                1629,
                9,
                9,
                true,                   // 必ずAMはサポート
                false,                  // TI Support (japan only)
                false                   // TI Announcement Support (japan only)
        ));
        // DABのBandDescriptor作成
        // TODO DABはDAB実装時に考えること
        bands.add(new RadioManager.DabBandDescriptor(RadioStandard.BAND_DAB,
                0,
                0,
                0,
                0,
                false,                              // 必ずDABは非サポート
                null,
                RadioStandard.SERVICELINK_TYPE_ON   // 全ての種別を強制有効
        ));

        int[] supportedIdentifierTypes = {
                ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY,
                ProgramSelector.IDENTIFIER_TYPE_RDS_PI,
                ProgramSelector.IDENTIFIER_TYPE_DAB_SIDECC
        };

        int[] supportedIdentifierTypes2 = {
                ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY,
                ProgramSelector.IDENTIFIER_TYPE_RDS_PI,
                ProgramSelector.IDENTIFIER_TYPE_DAB_FREQUENCY
        };

        RadioManager.TunerProperties properties = new RadioManager.TunerProperties(RadioStandard.BAND_FM, RadioCommon.TUNER_TYPE_MAIN);
        List<RadioManager.TunerProperties> tunerProperties = new ArrayList<>();
        tunerProperties.add(properties);

        Map<String, String> vendorInfos = new HashMap<>();
        vendorInfos.put("RDS Type", "RDS");
        vendorInfos.put("Support Bands", "FM,AM,DAB");

        RadioManager.BandDescriptor[] descriptors = bands.toArray(new RadioManager.BandDescriptor[bands.size()]);

        RadioManager.ModuleProperties modulePropertiesDest = new RadioManager.ModuleProperties(
                1,
                "UnitTest",

                "melco",
                "ExtendedRadioFramework",
                "00.00.01.00",
                "14564812315",

                descriptors,
                supportedIdentifierTypes,
                vendorInfos,
                tunerProperties
        );

        RadioManager.ModuleProperties modulePropertiesSrc = new RadioManager.ModuleProperties(
                1,
                "UnitTest",

                "melco",
                "ExtendedRadioFramework",
                "00.00.01.00",
                "14564812315",

                descriptors,
                supportedIdentifierTypes2,
                vendorInfos,
                tunerProperties
        );


        boolean flgEqual = modulePropertiesDest.equals(modulePropertiesSrc);

        assertEquals(false, flgEqual);

    }

    /*
     * UnitTest_equals_12
     */
    @Test
    @SuppressWarnings("deprecation")
    public void UnitTest_equals_12() {

        int len = 3;
        List<RadioManager.BandDescriptor> bands = new ArrayList<>(len);

        // FMのBandDescriptor作成
        bands.add(new RadioManager.FmBandDescriptor(RadioStandard.BAND_FM,
                    87500,
                    10800,
                    100,
                    100,
                    true,    // 必ずFMはサポート
                    RadioStandard.DEEMPHASIS_D50,
                    RadioStandard.RDS_TYPE_RDS
        ));
        // AMのBandDescriptor作成
        bands.add(new RadioManager.AmBandDescriptor(RadioStandard.BAND_AM,
                    531,
                    1629,
                    9,
                    9,
                    true,                   // 必ずAMはサポート
                    false,                  // TI Support (japan only)
                    false                   // TI Announcement Support (japan only)
        ));
        // DABのBandDescriptor作成
        // TODO DABはDAB実装時に考えること
        bands.add(new RadioManager.DabBandDescriptor(RadioStandard.BAND_DAB,
                    0,
                    0,
                    0,
                    0,
                    false,                              // 必ずDABは非サポート
                    null,
                    RadioStandard.SERVICELINK_TYPE_ON   // 全ての種別を強制有効
        ));

        int[] supportedIdentifierTypes = {
            ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY,
            ProgramSelector.IDENTIFIER_TYPE_RDS_PI,
            ProgramSelector.IDENTIFIER_TYPE_DAB_SIDECC
        };

        RadioManager.TunerProperties properties = new RadioManager.TunerProperties(RadioStandard.BAND_FM, RadioCommon.TUNER_TYPE_MAIN);
        List<RadioManager.TunerProperties> tunerProperties = new ArrayList<>();
        tunerProperties.add(properties);

        Map<String, String> vendorInfos = new HashMap<>();
        vendorInfos.put("RDS Type", "RDS");
        vendorInfos.put("Support Bands", "FM,AM,DAB");

        Map<String, String> melcoVendorInfos = new HashMap<>();
        vendorInfos.put("RBDS Type", "RBDS");
        vendorInfos.put("Support Bands", "FM,AM,DAB");

        RadioManager.BandDescriptor[] descriptors = bands.toArray(new RadioManager.BandDescriptor[bands.size()]);

        RadioManager.ModuleProperties modulePropertiesDest = new RadioManager.ModuleProperties(
            1,
            "UnitTest",

            "melco",
            "ExtendedRadioFramework",
            "00.00.01.00",
            "14564812315",

            descriptors,
            supportedIdentifierTypes,
            vendorInfos,
                tunerProperties
        );

        RadioManager.ModuleProperties modulePropertiesSrc = new RadioManager.ModuleProperties(
            1,
            "UnitTest",

            "melco",
            "ExtendedRadioFramework",
            "00.00.01.00",
            "14564812315",

            descriptors,
            supportedIdentifierTypes,
            melcoVendorInfos,
                tunerProperties
        );

        boolean flgEqual = modulePropertiesDest.equals(modulePropertiesSrc);

        assertEquals(false, flgEqual);

    }

    /*
     * UnitTest_equals_13
     */
    @Test
    @SuppressWarnings("deprecation")
    public void UnitTest_equals_13() {
        // TODO この試験はUnitTest_equals_12と同じため不要

        int len = 3;
        List<RadioManager.BandDescriptor> bands = new ArrayList<>(len);

        // FMのBandDescriptor作成
        bands.add(new RadioManager.FmBandDescriptor(RadioStandard.BAND_FM,
                    87500,
                    10800,
                    100,
                    100,
                    true,    // 必ずFMはサポート
                    RadioStandard.DEEMPHASIS_D50,
                    RadioStandard.RDS_TYPE_RDS
        ));
        // AMのBandDescriptor作成
        bands.add(new RadioManager.AmBandDescriptor(RadioStandard.BAND_AM,
                    531,
                    1629,
                    9,
                    9,
                    true,                   // 必ずAMはサポート
                    false,                  // TI Support (japan only)
                    false                   // TI Announcement Support (japan only)
        ));
        // DABのBandDescriptor作成
        // TODO DABはDAB実装時に考えること
        bands.add(new RadioManager.DabBandDescriptor(RadioStandard.BAND_DAB,
                    0,
                    0,
                    0,
                    0,
                    false,                              // 必ずDABは非サポート
                    null,
                    RadioStandard.SERVICELINK_TYPE_ON   // 全ての種別を強制有効
        ));

        int[] supportedIdentifierTypes = {
            ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY,
            ProgramSelector.IDENTIFIER_TYPE_RDS_PI,
            ProgramSelector.IDENTIFIER_TYPE_DAB_SIDECC
        };

        RadioManager.TunerProperties properties = new RadioManager.TunerProperties(RadioStandard.BAND_FM, RadioCommon.TUNER_TYPE_MAIN);
        List<RadioManager.TunerProperties> tunerProperties = new ArrayList<>();
        tunerProperties.add(properties);

        Map<String, String> vendorInfos = new HashMap<>();
        vendorInfos.put("RDS Type", "RDS");
        vendorInfos.put("Support Bands", "FM,AM,DAB");

        Map<String, String> melcoVendorInfos = new HashMap<>();
        vendorInfos.put("RBDS Type", "RBDS");
        vendorInfos.put("Support Bands", "FM,AM,DAB");

        RadioManager.BandDescriptor[] descriptors = bands.toArray(new RadioManager.BandDescriptor[bands.size()]);

        RadioManager.ModuleProperties modulePropertiesDest = new RadioManager.ModuleProperties(
            1,
            "UnitTest",

            "melco",
            "ExtendedRadioFramework",
            "00.00.01.00",
            "14564812315",

            descriptors,
            supportedIdentifierTypes,
            vendorInfos,
                tunerProperties
        );

        RadioManager.ModuleProperties modulePropertiesSrc = new RadioManager.ModuleProperties(
            1,
            "UnitTest",

            "melco",
            "ExtendedRadioFramework",
            "00.00.01.00",
            "14564812315",

            descriptors,
            supportedIdentifierTypes,
            melcoVendorInfos,
                tunerProperties
        );

        boolean flgEqual = modulePropertiesDest.equals(modulePropertiesSrc);

        assertEquals(false, flgEqual);

    }

    /*
     * UnitTest_equals_14
     */
    @Test
    @SuppressWarnings("deprecation")
    public void UnitTest_equals_14() {

        int len = 3;
        List<RadioManager.BandDescriptor> bands = new ArrayList<>(len);

        // FMのBandDescriptor作成
        bands.add(new RadioManager.FmBandDescriptor(RadioStandard.BAND_FM,
                87500,
                10800,
                100,
                100,
                true,    // 必ずFMはサポート
                RadioStandard.DEEMPHASIS_D50,
                RadioStandard.RDS_TYPE_RDS
        ));
        // AMのBandDescriptor作成
        bands.add(new RadioManager.AmBandDescriptor(RadioStandard.BAND_AM,
                531,
                1629,
                9,
                9,
                true,                   // 必ずAMはサポート
                false,                  // TI Support (japan only)
                false                   // TI Announcement Support (japan only)
        ));
        // DABのBandDescriptor作成
        // TODO DABはDAB実装時に考えること
        bands.add(new RadioManager.DabBandDescriptor(RadioStandard.BAND_DAB,
                0,
                0,
                0,
                0,
                false,                              // 必ずDABは非サポート
                null,
                RadioStandard.SERVICELINK_TYPE_ON   // 全ての種別を強制有効
        ));

        int[] supportedIdentifierTypes = {
                ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY,
                ProgramSelector.IDENTIFIER_TYPE_RDS_PI,
                ProgramSelector.IDENTIFIER_TYPE_DAB_SIDECC
        };

        RadioManager.TunerProperties properties = new RadioManager.TunerProperties(RadioStandard.BAND_FM, RadioCommon.TUNER_TYPE_MAIN);
        List<RadioManager.TunerProperties> tunerProperties = new ArrayList<>();
        tunerProperties.add(properties);

        RadioManager.TunerProperties propertiesSrc = new RadioManager.TunerProperties(RadioStandard.BAND_AM, RadioCommon.TUNER_TYPE_MAIN);
        List<RadioManager.TunerProperties> tunerPropertiesSrc = new ArrayList<>();
        tunerProperties.add(properties);

        Map<String, String> vendorInfos = new HashMap<>();
        vendorInfos.put("RDS Type", "RDS");
        vendorInfos.put("Support Bands", "FM,AM,DAB");

        RadioManager.BandDescriptor[] descriptors = bands.toArray(new RadioManager.BandDescriptor[bands.size()]);

        RadioManager.ModuleProperties modulePropertiesDest = new RadioManager.ModuleProperties(
                1,
                "UnitTest",

                "melco",
                "ExtendedRadioFramework",
                "00.00.01.00",
                "14564812315",

                descriptors,
                supportedIdentifierTypes,
                vendorInfos,
                tunerProperties
        );

        RadioManager.ModuleProperties modulePropertiesSrc = new RadioManager.ModuleProperties(
                1,
                "UnitTest",

                "melco",
                "ExtendedRadioFramework",
                "00.00.01.00",
                "14564812315",

                descriptors,
                supportedIdentifierTypes,
                vendorInfos,
                tunerPropertiesSrc
        );


        boolean flgEqual = modulePropertiesDest.equals(modulePropertiesSrc);

        assertEquals(false, flgEqual);

    }

    /*
     * UnitTest_equals_15
     */
    @Test
    public void UnitTest_equals_15() {

        Object target = new Object();
        boolean flgEqual = mModuleProperties.equals(null);

        assertEquals(false, flgEqual);

    }

    /*
     * UnitTest_moduleProperties_createFromParcel_1
     */

    @Test
    public void UnitTest_moduleProperties_createFromParcel_1() {                 // ジャンルコード<BR>Genre Code

        Parcel parcel = Parcel.obtain();
        RadioManager.ModuleProperties moduleProperties = RadioManager.ModuleProperties.CREATOR.createFromParcel(parcel);

        assertEquals(true, moduleProperties instanceof RadioManager.ModuleProperties);
    }

    /*
     * UnitTest_moduleProperties_newArray_1
     */

    @Test
    public void UnitTest_moduleProperties_newArray_1() {

        RadioManager.ModuleProperties[] moduleProperties = RadioManager.ModuleProperties.CREATOR.newArray(5);

        assertEquals(5, moduleProperties.length);
    }

    @SuppressWarnings("deprecation")
    public static RadioManager.ModuleProperties makeModuleProperties() {

        // FM/AM/DABは必ず入れる
        int len = 3;
        List<RadioManager.BandDescriptor> bands = new ArrayList<>(len);

        HashMap<String, Integer> map = new HashMap<String, Integer>();
        map.put(" 5A", new Integer(174928));
        map.put(" 5B", new Integer(176640));
        map.put(" 5C", new Integer(178352));
        map.put(" 5D", new Integer(180064));
        map.put(" 6A", new Integer(181936));

        // FMのBandDescriptor作成
        bands.add(new RadioManager.FmBandDescriptor(RadioStandard.BAND_FM,
                87500,
                10800,
                100,
                100,
                true,    // 必ずFMはサポート
                RadioStandard.DEEMPHASIS_D50,
                RadioStandard.RDS_TYPE_RDS
        ));
        // AMのBandDescriptor作成
        bands.add(new RadioManager.AmBandDescriptor(RadioStandard.BAND_AM,
                531,
                1629,
                9,
                9,
                true,                   // 必ずAMはサポート
                false,                  // TI Support (japan only)
                false                   // TI Announcement Support (japan only)
        ));
        // DABのBandDescriptor作成
        // TODO DABはDAB実装時に考えること
        bands.add(new RadioManager.DabBandDescriptor(RadioStandard.BAND_DAB,
                0,
                0,
                0,
                0,
                false,                              // 必ずDABは非サポート
                map,
                RadioStandard.SERVICELINK_TYPE_ON   // 全ての種別を強制有効
        ));

        int[] supportedIdentifierTypes = {
                ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY,
                ProgramSelector.IDENTIFIER_TYPE_RDS_PI,
                ProgramSelector.IDENTIFIER_TYPE_DAB_SIDECC
        };

        RadioManager.TunerProperties properties = new RadioManager.TunerProperties(RadioStandard.BAND_FM, RadioCommon.TUNER_TYPE_MAIN);
        List<RadioManager.TunerProperties> tunerProperties = new ArrayList<>();
        tunerProperties.add(properties);

        Map<String, String> vendorInfos = new HashMap<>();
        vendorInfos.put("RDS Type", "RDS");
        vendorInfos.put("Support Bands", "FM,AM,DAB");

       return new RadioManager.ModuleProperties(
                1,
                "UnitTest",

                "melco",
                "ExtendedRadioFramework",
                "00.00.01.00",
                "14564812315",

                bands.toArray(new RadioManager.BandDescriptor[bands.size()]),
                supportedIdentifierTypes,
                vendorInfos,
                tunerProperties
        );
    }
}