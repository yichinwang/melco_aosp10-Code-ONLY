package com.mitsubishielectric.ahu.appservice.lib.hardware.radio;

import static org.junit.Assert.*;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import android.os.Parcel;
import java.lang.reflect.Constructor;
import java.util.HashMap;
import java.util.Map;
@RunWith(RobolectricTestRunner.class )
@Config(sdk = 27)
@PowerMockIgnore({ "org.mockito.*", "org.powermock.*", "org.robolectric.*", "android.os.*" })
public class RadioManager_DabBandDescripter_UnitTest {

    // TODO DABはDAB実装時に考えること
    RadioManager.DabBandDescriptor mDabBandDescriptor =
            new RadioManager.DabBandDescriptor(
            RadioStandard.BAND_DAB,
                    174928,
                    293200,
                    1712,
                    1712,
            false, //必ずFMは非サポート
                    makeChannelInfo(),
            RadioStandard.SERVICELINK_TYPE_ON
            );

    /*
     * UnitTest_DabBandDescriptor_1
     */

    @Test
    public void UnitTest_DabBandDescriptor_1() {

        assertEquals(RadioStandard.BAND_DAB, mDabBandDescriptor.getType());
    }

    /*
     * UnitTest_DabBandDescriptor_2
     */

    @Test
    public void UnitTest_DabBandDescriptor_2() {

        assertEquals(174928, mDabBandDescriptor.getLowerLimit());
    }

    /*
     * UnitTest_DabBandDescriptor_3
     */

    @Test
    public void UnitTest_DabBandDescriptor_3() {

        assertEquals(293200, mDabBandDescriptor.getUpperLimit());
    }

    /*
     * UnitTest_DabBandDescriptor_4
     */

    @Test
    public void UnitTest_DabBandDescriptor_4() {

        assertEquals(1712, mDabBandDescriptor.getSpacing());
    }

    /*
     * UnitTest_DabBandDescriptor_5
     */

    @Test
    public void UnitTest_DabBandDescriptor_5() {

        assertEquals(1712, mDabBandDescriptor.getScanSpacing());
    }

    /*
     * UnitTest_DabBandDescriptor_6
     */

    @Test
    public void UnitTest_DabBandDescriptor_6() {

        assertEquals(false, mDabBandDescriptor.isSupported());
    }

    /*
     * UnitTest_DabBandDescriptor_7
     */

    @Test
    public void UnitTest_DabBandDescriptor_7() {

        HashMap<String, Integer> map = new HashMap<String, Integer>();
        map.put(" 5A", new Integer(174928));
        map.put(" 5B", new Integer(176640));
        map.put(" 5C", new Integer(178352));
        map.put(" 5D", new Integer(180064));
        map.put(" 6A", new Integer(181936));

        assertEquals(map, mDabBandDescriptor.getChannelInfo());
    }

    /*
     * UnitTest_DabBandDescriptor_8
     */

    @Test
    public void UnitTest_DabBandDescriptor_8() {

        assertEquals(RadioStandard.SERVICELINK_TYPE_ON, mDabBandDescriptor.getServiceLinkType());
    }

    /*
     * UnitTest_getChannelInfo_1
     */

    @Test
    public void UnitTest_getChannelInfo_1() {

        HashMap<String, Integer> map = new HashMap<String, Integer>();
        map.put(" 5A", new Integer(174928));
        map.put(" 5B", new Integer(176640));
        map.put(" 5C", new Integer(178352));
        map.put(" 5D", new Integer(180064));
        map.put(" 6A", new Integer(181936));

        assertEquals(map, mDabBandDescriptor.getChannelInfo());
    }

    /*
     * UnitTest_getServiceLinkType_1
     */

    @Test
    public void UnitTest_getServiceLinkType_1() {

        assertEquals(RadioStandard.SERVICELINK_TYPE_ON, mDabBandDescriptor.getServiceLinkType());
    }

    /*
     * UnitTest_DabBandDescriptor_9
     */

    @Test
    public void UnitTest_DabBandDescriptor_9() throws Exception {

        Parcel parcel = Parcel.obtain();
        mDabBandDescriptor.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = RadioManager.DabBandDescriptor.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.DabBandDescriptor parcelDabBandDescripter = (RadioManager.DabBandDescriptor)cnst.newInstance(parcel);
        assertEquals(mDabBandDescriptor.getType(), parcelDabBandDescripter.getType());
        assertEquals(mDabBandDescriptor.getLowerLimit(), parcelDabBandDescripter.getLowerLimit());
        assertEquals(mDabBandDescriptor.getUpperLimit(), parcelDabBandDescripter.getUpperLimit());
        assertEquals(mDabBandDescriptor.getSpacing(), parcelDabBandDescripter.getSpacing());
        assertEquals(mDabBandDescriptor.getScanSpacing(), parcelDabBandDescripter.getScanSpacing());
        assertEquals(mDabBandDescriptor.isSupported(), parcelDabBandDescripter.isSupported());
    }

    /*
     * UnitTest_DabBandDescriptor_10
     */

    @Test
    public void UnitTest_DabBandDescriptor_10() throws Exception {

        Parcel parcel = Parcel.obtain();
        mDabBandDescriptor.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = RadioManager.DabBandDescriptor.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.DabBandDescriptor parcelDabBandDescripter = (RadioManager.DabBandDescriptor)cnst.newInstance(parcel);
        assertEquals(mDabBandDescriptor.getChannelInfo(), parcelDabBandDescripter.getChannelInfo());
    }

    /*
     * UnitTest_DabBandDescriptor_11
     */

    @Test
    public void UnitTest_DabBandDescriptor_11() throws Exception {

        Parcel parcel = Parcel.obtain();
        mDabBandDescriptor.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = RadioManager.DabBandDescriptor.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.DabBandDescriptor parcelDabBandDescripter = (RadioManager.DabBandDescriptor)cnst.newInstance(parcel);
        assertEquals(mDabBandDescriptor.getServiceLinkType(), parcelDabBandDescripter.getServiceLinkType());
    }

    /*
     * UnitTest_createFromParcel_10
     */

    @Test
    public void UnitTest_createFromParcel_10() {

        Parcel parcel = Parcel.obtain();
        mDabBandDescriptor.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.DabBandDescriptor bandDescriptor = RadioManager.DabBandDescriptor.CREATOR.createFromParcel(parcel);
        assertEquals(mDabBandDescriptor, bandDescriptor);
    }

    /*
     * UnitTest_newArray_5
     */

    @Test
    public void UnitTest_newArray_5() {

        int size = 1;
        RadioManager.DabBandDescriptor[] dabBandDescriptors = RadioManager.DabBandDescriptor.CREATOR.newArray(size);
        RadioManager.DabBandDescriptor[] testDabBandDescripter = new RadioManager.DabBandDescriptor[size];
        assertArrayEquals(dabBandDescriptors, testDabBandDescripter);
    }

    /*
     * UnitTest_writeToParcel_25
     */

    @Test
    public void UnitTest_writeToParcel_25() {

        Parcel parcel = Parcel.obtain();
        mDabBandDescriptor.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.DabBandDescriptor testDabBandDescripter =
                RadioManager.DabBandDescriptor.CREATOR.createFromParcel(parcel);

        assertEquals(mDabBandDescriptor.getType(), testDabBandDescripter.getType());
        assertEquals(mDabBandDescriptor.getLowerLimit(), testDabBandDescripter.getLowerLimit());
        assertEquals(mDabBandDescriptor.getUpperLimit(), testDabBandDescripter.getUpperLimit());
        assertEquals(mDabBandDescriptor.getSpacing(), testDabBandDescripter.getSpacing());
        assertEquals(mDabBandDescriptor.getScanSpacing(), testDabBandDescripter.getScanSpacing());
        assertEquals(mDabBandDescriptor.isSupported(), testDabBandDescripter.isSupported());
    }

    /*
     * UnitTest_writeToParcel_26
     */

    @Test
    public void UnitTest_writeToParcel_26() {

        Parcel parcel = Parcel.obtain();
        mDabBandDescriptor.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.DabBandDescriptor testDabBandDescripter =
                RadioManager.DabBandDescriptor.CREATOR.createFromParcel(parcel);

        assertEquals(mDabBandDescriptor.getChannelInfo(), testDabBandDescripter.getChannelInfo());
    }

    /*
     * UnitTest_writeToParcel_27
     */

    @Test
    public void UnitTest_writeToParcel_27() {

        Parcel parcel = Parcel.obtain();
        mDabBandDescriptor.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.DabBandDescriptor testDabBandDescripter =
                RadioManager.DabBandDescriptor.CREATOR.createFromParcel(parcel);

        assertEquals(mDabBandDescriptor.getServiceLinkType(), testDabBandDescripter.getServiceLinkType());
    }

    /*
     * UnitTest_describeContents_5
     */

    @Test
    public void UnitTest_describeContents_5() {

        assertEquals(0, mDabBandDescriptor.describeContents());
    }

    /*
     * UnitTest_toString_5
     */

    @Test
    public void UnitTest_toString_5() {

        String str = mDabBandDescriptor.toString();
        boolean flgNotEqual = !str.equals("");

        // 空文字以外の文字列返却をOKとする
        assertEquals(true, flgNotEqual);
    }

    /*
     * UnitTest_hashCode_6
     */

    @Test
    public void UnitTest_hashCode_6() {

        int hash = mDabBandDescriptor.hashCode();
        boolean flgNotEqual = false;
        if(hash != 0) {
            flgNotEqual = true;
        }

        // 0でなければをOKとする
        assertEquals(true, flgNotEqual);
    }

    /*
     * UnitTest_equals_35
     */

    @Test
    public void UnitTest_equals_35() {

        RadioManager.DabBandDescriptor dabBandDescriptor = new RadioManager.DabBandDescriptor(
            RadioStandard.BAND_DAB,
                174928,
                293200,
                1712,
                1712,
            false, //必ずFMは非サポート
            makeChannelInfo(),
            RadioStandard.SERVICELINK_TYPE_ON
            );

        boolean flgEqual = mDabBandDescriptor.equals(dabBandDescriptor);

        assertEquals(true, flgEqual);
    }

    /*
     * UnitTest_equals_36
     */

    @Test
    public void UnitTest_equals_36() {

        RadioManager.DabBandDescriptor dabBandDescriptor = new RadioManager.DabBandDescriptor(
            RadioStandard.BAND_DAB,
            0,
            0,
            0,
            0,
            false, //必ずFMは非サポート
            null,
            RadioStandard.SERVICELINK_TYPE_ON
            );

        boolean flgEqual = dabBandDescriptor.equals(dabBandDescriptor);

        assertEquals(true, flgEqual);
    }

    /*
     * UnitTest_equals_37
     */

    @Test
    public void UnitTest_equals_37() {

        RadioManager.DabBandDescriptor dabBandDescriptor = new RadioManager.DabBandDescriptor(
            RadioStandard.BAND_DAB,
            1,
            0,
            0,
            0,
            false, //必ずFMは非サポート
            null,
            RadioStandard.SERVICELINK_TYPE_ON
            );

        boolean flgEqual = mDabBandDescriptor.equals(dabBandDescriptor);

        assertEquals(false, flgEqual);
    }

    /*
     * UnitTest_equals_38
     */

    @Test
    public void UnitTest_equals_38() {

        RadioManager.AmBandDescriptor mAmBandDescriptor = new RadioManager.AmBandDescriptor(
                RadioStandard.BAND_DAB,
                0,
                0,
                0,
                0,
                false,
                false,
                false
        );

        boolean flgEqual = mDabBandDescriptor.equals(mAmBandDescriptor);
        
        assertEquals(false, flgEqual);
    }

    /*
     * UnitTest_equals_39
     */

    @Test
    public void UnitTest_equals_39() {

        Object target = new Object();

        boolean flgEqual = mDabBandDescriptor.equals(target);

        assertEquals(false, flgEqual);
    }

    /*
     * UnitTest_equals_40
     */

    @Test
    public void UnitTest_equals_40() {

        RadioManager.DabBandDescriptor dabBandDescriptor = new RadioManager.DabBandDescriptor(
            RadioStandard.BAND_DAB, 
            0, 
            0, 
            0, 
            0, 
            false, //必ずFMは非サポート
            null,
            RadioStandard.SERVICELINK_TYPE_OFF
            );

        boolean flgEqual = mDabBandDescriptor.equals(dabBandDescriptor);

        assertEquals(false, flgEqual);
    }

    /*
     * UnitTest_equals_164
     */

    @Test
    public void UnitTest_equals_164() {

        RadioManager.DiagAmSignalQuality diagAmSignalQuality =
                new  RadioManager.DiagAmSignalQuality
                        (650, 50, 60, 70, 80, 90, 100, 110);

        boolean flgEqual = mDabBandDescriptor.equals(diagAmSignalQuality);

        assertEquals(false, flgEqual);
    }

    /*
     * UnitTest_equals_175
     */

    @Test
    public void UnitTest_equals_175() {

        RadioManager.DiagAmSignalQuality diagAmSignalQuality =
                new  RadioManager.DiagAmSignalQuality
                        (650, 50, 60, 70, 80, 90, 100, 110);

        boolean flgEqual = mDabBandDescriptor.equals(diagAmSignalQuality);

        assertEquals(false, flgEqual);
    }

    /*
     * UnitTest_equals_190
     */

    @Test
    public void UnitTest_equals_190() {

        RadioManager.DabBandDescriptor dabBandDescriptor =
                new RadioManager.DabBandDescriptor(
                        RadioStandard.BAND_DAB,
                        174928,
                        293200,
                        1712,
                        1712,
                        false, //必ずFMは非サポート
                        makeChannelInfo(),
                        RadioStandard.SERVICELINK_TYPE_ON
                );

        RadioManager.DabBandDescriptor dabBandDescriptor1 =
                new RadioManager.DabBandDescriptor(
                        RadioStandard.BAND_DAB,
                        174928,
                        293200,
                        1712,
                        1712,
                        false, //必ずFMは非サポート
                        null,
                        RadioStandard.SERVICELINK_TYPE_ON
                );

        boolean flgEqual = dabBandDescriptor.equals(dabBandDescriptor1);

        assertEquals(false, flgEqual);
    }

    /*
     * UnitTest_equals_191
     */

    @Test
    public void UnitTest_equals_191() {

        RadioManager.DabBandDescriptor dabBandDescriptor =
                new RadioManager.DabBandDescriptor(
                        RadioStandard.BAND_DAB,
                        174928,
                        293200,
                        1712,
                        1712,
                        false, //必ずFMは非サポート
                        makeChannelInfo(),
                        RadioStandard.SERVICELINK_TYPE_ON
                );

        RadioManager.DabBandDescriptor dabBandDescriptor1 =
                new RadioManager.DabBandDescriptor(
                        RadioStandard.BAND_DAB,
                        174928,
                        293200,
                        1712,
                        1712,
                        false, //必ずFMは非サポート
                        makeChannelInfo(),
                        RadioStandard.SERVICELINK_TYPE_OFF
                );

        boolean flgEqual = dabBandDescriptor.equals(dabBandDescriptor1);

        assertEquals(false, flgEqual);
    }

    public static Map<String, Integer> makeChannelInfo(){

        HashMap<String, Integer> map = new HashMap<String, Integer>();
        map.put(" 5A", new Integer(174928));
        map.put(" 5B", new Integer(176640));
        map.put(" 5C", new Integer(178352));
        map.put(" 5D", new Integer(180064));
        map.put(" 6A", new Integer(181936));

        return map;
    }
}