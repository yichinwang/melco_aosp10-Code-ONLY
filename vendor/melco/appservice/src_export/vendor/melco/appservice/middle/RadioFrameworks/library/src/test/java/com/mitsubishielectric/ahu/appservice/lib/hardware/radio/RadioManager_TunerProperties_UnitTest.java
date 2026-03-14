package com.mitsubishielectric.ahu.appservice.lib.hardware.radio;

import static org.junit.Assert.*;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import android.os.Parcel;
import java.lang.reflect.Constructor;

@RunWith(RobolectricTestRunner.class )
@Config(sdk = 27)
@PowerMockIgnore({ "org.mockito.*", "org.powermock.*", "org.robolectric.*", "android.os.*" })
public class RadioManager_TunerProperties_UnitTest {

    RadioManager.TunerProperties mTunerProperties
            = new RadioManager.TunerProperties(RadioStandard.BAND_FM, RadioCommon.TUNER_TYPE_MAIN);

    /*
     * UnitTest_TunerProperties_1
     */

    @Test
    public void UnitTest_TunerProperties_1() {

        assertEquals(RadioStandard.BAND_FM, mTunerProperties.getBand());
    }

    /*
     * UnitTest_TunerProperties_2
     */

    @Test
    public void UnitTest_TunerProperties_2() {

        assertEquals(RadioCommon.TUNER_TYPE_MAIN, mTunerProperties.getType());
    }

    /*
     * UnitTest_getBand_1
     */

    @Test
    public void UnitTest_getBand_1() {

        assertEquals(RadioStandard.BAND_FM, mTunerProperties.getBand());
    }

    /*
     * UnitTest_getType_1
     */

    @Test
    public void UnitTest_getType_1() {

        assertEquals(RadioCommon.TUNER_TYPE_MAIN, mTunerProperties.getType());
    }

    /*
     * UnitTest_TunerProperties_3
     */

    @Test
    public void UnitTest_TunerProperties_3() throws Exception {

        Parcel parcel = Parcel.obtain();
        mTunerProperties.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = RadioManager.TunerProperties.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.TunerProperties parcelTunerProPerties = (RadioManager.TunerProperties)cnst.newInstance(parcel);

        assertEquals(parcelTunerProPerties.getBand(), mTunerProperties.getBand());
    }

    /*
     * UnitTest_TunerProperties_4
     */

    @Test
    public void UnitTest_TunerProperties_4() throws Exception {

        Parcel parcel = Parcel.obtain();
        mTunerProperties.writeToParcel(parcel, 0);
        Class<?> cls = RadioManager.TunerProperties.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.TunerProperties parcelTunerProPerties = (RadioManager.TunerProperties)cnst.newInstance(parcel);

        assertEquals(parcelTunerProPerties.getType(), mTunerProperties.getType());
    }

    /*
     * UnitTest_createFromParcel_13
     */

    @Test
    public void UnitTest_createFromParcel_13() {

        Parcel parcel = Parcel.obtain();
        mTunerProperties.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.TunerProperties tunerProperties = RadioManager.TunerProperties.CREATOR.createFromParcel(parcel);
        assertEquals(mTunerProperties, tunerProperties);
    }

    /*
     * UnitTest_newArray_14
     */

    @Test
    public void UnitTest_newArray_14() {

        int size = 1;
        RadioManager.TunerProperties[] tunerProperties = RadioManager.TunerProperties.CREATOR.newArray(size);
        RadioManager.TunerProperties[] testTunerProperties = new RadioManager.TunerProperties[size];
        assertArrayEquals(tunerProperties, testTunerProperties);
    }

    /*
     * UnitTest_writeToParcel_74
     */

    @Test
    public void UnitTest_writeToParcel_74() {

        Parcel parcel = Parcel.obtain();
        mTunerProperties.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.TunerProperties testTunerProperties =
                RadioManager.TunerProperties.CREATOR.createFromParcel(parcel);
        assertEquals(mTunerProperties.getBand(), testTunerProperties.getBand());
    }

    /*
     * UnitTest_writeToParcel_75
     */

    @Test
    public void UnitTest_writeToParcel_75() {

        Parcel parcel = Parcel.obtain();
        mTunerProperties.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.TunerProperties testTunerProperties =
                RadioManager.TunerProperties.CREATOR.createFromParcel(parcel);
        assertEquals(mTunerProperties.getType(), testTunerProperties.getType());
    }

    /*
     * UnitTest_describeContents_14
     */

    @Test
    public void UnitTest_describeContents_14() {

        assertEquals(0, mTunerProperties.describeContents());
    }

    /*
     * UnitTest_toString_14
     */

    @Test
    public void UnitTest_toString_14() {

        String str = mTunerProperties.toString();
        boolean flgNotEqual = !str.equals("");

        // 空文字以外の文字列返却をOKとする
        assertEquals(true, flgNotEqual);

    }

    /*
     * UnitTest_hashCode_15
     */

    @Test
    public void UnitTest_hashCode_15() {

        int hash = mTunerProperties.hashCode();
        boolean flgNotEqual = false;
        if(hash != 0) {
            flgNotEqual = true;
        }

        // 0でなければをOKとする
        assertEquals(true, flgNotEqual);
    }

    /*
     * UnitTest_equals_3
     */

    @Test
    public void UnitTest_equals_3() {

        boolean flgEqual = mTunerProperties.equals(null);

        assertEquals(false, flgEqual);
    }

    /*
     * UnitTest_equals_111
     */

    @Test
    public void UnitTest_equals_111() {

        RadioManager.TunerProperties tunerProperties = new RadioManager.TunerProperties(
                RadioStandard.BAND_FM, RadioCommon.TUNER_TYPE_MAIN);

        boolean flgEqual = mTunerProperties.equals(tunerProperties);

        assertEquals(true, flgEqual);
    }

    /*
     * UnitTest_equals_112
     */

    @Test
    public void UnitTest_equals_112() {

        boolean flgEqual = mTunerProperties.equals(mTunerProperties);

        assertEquals(true, flgEqual);
    }

    /*
     * UnitTest_equals_113
     */

    @Test
    public void UnitTest_equals_113() {

        Object target = new Object();
        boolean flgEqual = mTunerProperties.equals(target);

        assertEquals(false, flgEqual);
    }

    /*
     * UnitTest_equals_114
     */

    @Test
    public void UnitTest_equals_114() {

        RadioManager.TunerProperties tunerProperties = new RadioManager.TunerProperties(
                RadioStandard.BAND_AM, RadioCommon.TUNER_TYPE_MAIN);

        boolean flgEqual = mTunerProperties.equals(tunerProperties);

        assertEquals(false, flgEqual);
    }

    /*
     * UnitTest_equals_115
     */

    @Test
    public void UnitTest_equals_115() {

        RadioManager.TunerProperties tunerProperties = new RadioManager.TunerProperties(
                RadioStandard.BAND_FM, RadioCommon.TUNER_TYPE_SUB);

        boolean flgEqual = mTunerProperties.equals(tunerProperties);

        assertEquals(false, flgEqual);
    }

    /*
     * UnitTest_equals_174
     */

    @Test
    public void UnitTest_equals_174() {

        boolean flgEqual = mTunerProperties.equals(null);

        assertEquals(false, flgEqual);
    }

    /*
     * UnitTest_clone_1
     */

    @Test
    public void UnitTest_clone_1() {

        RadioManager.TunerProperties tunerProperties = new RadioManager.TunerProperties(
                RadioStandard.BAND_FM, RadioCommon.TUNER_TYPE_SUB);

        RadioManager.TunerProperties testTunerProperties = tunerProperties.cloneInstance();
        assertEquals(tunerProperties, testTunerProperties);
    }

}