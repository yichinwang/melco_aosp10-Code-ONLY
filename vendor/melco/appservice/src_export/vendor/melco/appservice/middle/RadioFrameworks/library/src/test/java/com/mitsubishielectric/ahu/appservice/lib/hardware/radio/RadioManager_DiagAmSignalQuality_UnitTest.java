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
public class RadioManager_DiagAmSignalQuality_UnitTest {

    RadioManager.DiagAmSignalQuality mDiagAmSignalQuality =
            new  RadioManager.DiagAmSignalQuality
            (650, 50, 60, 70, 80, 90, 100, 110);

    /**
     * UnitTest_DiagAmSignalQuality_1
     */
    public void UnitTest_DiagAmSignalQuality_1(){
        assertEquals(650, mDiagAmSignalQuality.getFrequency());
    }

    /*
     * UnitTest_DiagAmSignalQuality_2
     */

    @Test
    public void UnitTest_DiagAmSignalQuality_2() {

        assertEquals(50, mDiagAmSignalQuality.getLevel());
    }

    /*
     * UnitTest_DiagAmSignalQuality_3
     */

    @Test
    public void UnitTest_DiagAmSignalQuality_3() {

        assertEquals(60, mDiagAmSignalQuality.getAdjacent());
    }

    /*
     * UnitTest_DiagAmSignalQuality_4
     */

    @Test
    public void UnitTest_DiagAmSignalQuality_4() {

        assertEquals(70, mDiagAmSignalQuality.getIfKHz());
    }

    /*
     * UnitTest_DiagAmSignalQuality_5
     */

    @Test
    public void UnitTest_DiagAmSignalQuality_5() {

        assertEquals(80, mDiagAmSignalQuality.getCoChannel());
    }

    /*
     * UnitTest_DiagAmSignalQuality_6
     */

    @Test
    public void UnitTest_DiagAmSignalQuality_6() {

        assertEquals(90, mDiagAmSignalQuality.getMod());
    }

    /*
     * UnitTest_DiagAmSignalQuality_7
     */

    @Test
    public void UnitTest_DiagAmSignalQuality_7() {

        assertEquals(100, mDiagAmSignalQuality.getInputAgc());
    }

    /*
     * UnitTest_DiagAmSignalQuality_8
     */

    @Test
    public void UnitTest_DiagAmSignalQuality_8() {

        assertEquals(110, mDiagAmSignalQuality.getFeadbackAgc());
    }

    /*
     * UnitTest_getFrequency_1
     */

    @Test
    public void UnitTest_getFrequency_1() {

        assertEquals(650, mDiagAmSignalQuality.getFrequency());
    }


    /*
     * UnitTest_getLevel_1
     */

    @Test
    public void UnitTest_getLevel_1() {

        assertEquals(50, mDiagAmSignalQuality.getLevel());
    }

    /*
     * UnitTest_getAdjacent_1
     */

    @Test
    public void UnitTest_getAdjacent_1() {

        assertEquals(60, mDiagAmSignalQuality.getAdjacent());
    }

    /*
     * UnitTest_getIfKHz_1
     */

    @Test
    public void UnitTest_getIfKHz_1() {

        assertEquals(70, mDiagAmSignalQuality.getIfKHz());
    }

    /*
     * UnitTest_getCoChannel_1
     */

    @Test
    public void UnitTest_getCoChannel_1() {

        assertEquals(80, mDiagAmSignalQuality.getCoChannel());
    }

    /*
     * UnitTest_getMod_1
     */

    @Test
    public void UnitTest_getMod_1() {

        assertEquals(90, mDiagAmSignalQuality.getMod());
    }

    /*
     * UnitTest_getInputAgc_1
     */

    @Test
    public void UnitTest_getInputAgc_1() {

        assertEquals(100, mDiagAmSignalQuality.getInputAgc());
    }

    /*
     * UnitTest_getFeadbackAgc_1
     */

    @Test
    public void UnitTest_getFeadbackAgc_1() {

        assertEquals(110, mDiagAmSignalQuality.getFeadbackAgc());
    }


    /**
     * UnitTest_DiagAmSignalQuality_9
     */
    @Test
    public void UnitTest_DiagAmSignalQuality_9() throws Exception {

        Parcel parcel = Parcel.obtain();
        mDiagAmSignalQuality.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = RadioManager.DiagAmSignalQuality.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.DiagAmSignalQuality parcelDiagAmSignalQuality = (RadioManager.DiagAmSignalQuality)cnst.newInstance(parcel);

        assertEquals(mDiagAmSignalQuality.getFrequency(), parcelDiagAmSignalQuality.getFrequency());
    }

    /*
     * UnitTest_DiagAmSignalQuality_10
     */

    @Test
    public void UnitTest_DiagAmSignalQuality_10() throws Exception {

        Parcel parcel = Parcel.obtain();
        mDiagAmSignalQuality.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = RadioManager.DiagAmSignalQuality.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.DiagAmSignalQuality parcelDiagAmSignalQuality = (RadioManager.DiagAmSignalQuality)cnst.newInstance(parcel);

        assertEquals(mDiagAmSignalQuality.getLevel(), parcelDiagAmSignalQuality.getLevel());
    }

    /*
     * UnitTest_DiagAmSignalQuality_11
     */

    @Test
    public void UnitTest_DiagAmSignalQuality_11() throws Exception {

        Parcel parcel = Parcel.obtain();
        mDiagAmSignalQuality.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = RadioManager.DiagAmSignalQuality.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.DiagAmSignalQuality parcelDiagAmSignalQuality = (RadioManager.DiagAmSignalQuality)cnst.newInstance(parcel);

        assertEquals(mDiagAmSignalQuality.getAdjacent(), parcelDiagAmSignalQuality.getAdjacent());
    }

    /*
     * UnitTest_DiagAmSignalQuality_12
     */

    @Test
    public void UnitTest_DiagAmSignalQuality_12() throws Exception {

        Parcel parcel = Parcel.obtain();
        mDiagAmSignalQuality.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = RadioManager.DiagAmSignalQuality.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.DiagAmSignalQuality parcelDiagAmSignalQuality = (RadioManager.DiagAmSignalQuality)cnst.newInstance(parcel);

        assertEquals(mDiagAmSignalQuality.getIfKHz(), parcelDiagAmSignalQuality.getIfKHz());
    }

    /*
     * UnitTest_DiagAmSignalQuality_13
     */

    @Test
    public void UnitTest_DiagAmSignalQuality_13() throws Exception {

        Parcel parcel = Parcel.obtain();
        mDiagAmSignalQuality.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = RadioManager.DiagAmSignalQuality.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.DiagAmSignalQuality parcelDiagAmSignalQuality = (RadioManager.DiagAmSignalQuality)cnst.newInstance(parcel);

        assertEquals(mDiagAmSignalQuality.getCoChannel(), parcelDiagAmSignalQuality.getCoChannel());
    }

    /*
     * UnitTest_DiagAmSignalQuality_14
     */

    @Test
    public void UnitTest_DiagAmSignalQuality_14() throws Exception {

        Parcel parcel = Parcel.obtain();
        mDiagAmSignalQuality.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = RadioManager.DiagAmSignalQuality.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.DiagAmSignalQuality parcelDiagAmSignalQuality = (RadioManager.DiagAmSignalQuality)cnst.newInstance(parcel);

        assertEquals(mDiagAmSignalQuality.getMod(), parcelDiagAmSignalQuality.getMod());
    }

    /*
     * UnitTest_DiagAmSignalQuality_15
     */

    @Test
    public void UnitTest_DiagAmSignalQuality_15() throws Exception {

        Parcel parcel = Parcel.obtain();
        mDiagAmSignalQuality.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = RadioManager.DiagAmSignalQuality.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.DiagAmSignalQuality parcelDiagAmSignalQuality = (RadioManager.DiagAmSignalQuality)cnst.newInstance(parcel);

        assertEquals(mDiagAmSignalQuality.getInputAgc(), parcelDiagAmSignalQuality.getInputAgc());
    }

    /*
     * UnitTest_DiagAmSignalQuality_16
     */

    @Test
    public void UnitTest_DiagAmSignalQuality_16() throws Exception {

        Parcel parcel = Parcel.obtain();
        mDiagAmSignalQuality.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = RadioManager.DiagAmSignalQuality.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.DiagAmSignalQuality parcelDiagAmSignalQuality = (RadioManager.DiagAmSignalQuality)cnst.newInstance(parcel);

        assertEquals(mDiagAmSignalQuality.getFeadbackAgc(), parcelDiagAmSignalQuality.getFeadbackAgc());
    }

    /*
     * UnitTest_createFromParcel_14
     */

    @Test
    public void UnitTest_createFromParcel_14() {

        Parcel parcel = Parcel.obtain();
        mDiagAmSignalQuality.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.DiagAmSignalQuality diagAmSignalQuality = RadioManager.DiagAmSignalQuality.CREATOR.createFromParcel(parcel);

        assertEquals(mDiagAmSignalQuality, diagAmSignalQuality);
    }

    /*
     * UnitTest_newArray_10
     */

    @Test
    public void UnitTest_newArray_10() {

        int size = 1;
        RadioManager.DiagAmSignalQuality[] diagAmSignalQualities = RadioManager.DiagAmSignalQuality.CREATOR.newArray(size);
        RadioManager.DiagAmSignalQuality[] testDiagAmSignalQualities = new RadioManager.DiagAmSignalQuality[size];

        assertArrayEquals(diagAmSignalQualities, testDiagAmSignalQualities);
    }

    /*
     * UnitTest_writeToParcel_57
     */

    @Test
    public void UnitTest_writeToParcel_57() {

        Parcel parcel = Parcel.obtain();
        mDiagAmSignalQuality.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.DiagAmSignalQuality testDiagAmSignalQuality =
                RadioManager.DiagAmSignalQuality.CREATOR.createFromParcel(parcel);

        assertEquals(mDiagAmSignalQuality.getFrequency(), testDiagAmSignalQuality.getFrequency());
    }

    /*
     * UnitTest_writeToParcel_58
     */

    @Test
    public void UnitTest_writeToParcel_58() {

        Parcel parcel = Parcel.obtain();
        mDiagAmSignalQuality.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.DiagAmSignalQuality testDiagAmSignalQuality =
                RadioManager.DiagAmSignalQuality.CREATOR.createFromParcel(parcel);

        assertEquals(mDiagAmSignalQuality.getLevel(), testDiagAmSignalQuality.getLevel());
    }

    /*
     * UnitTest_writeToParcel_58
     */

    @Test
    public void UnitTest_writeToParcel_59() {

        Parcel parcel = Parcel.obtain();
        mDiagAmSignalQuality.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.DiagAmSignalQuality testDiagAmSignalQuality =
                RadioManager.DiagAmSignalQuality.CREATOR.createFromParcel(parcel);

        assertEquals(mDiagAmSignalQuality.getAdjacent(), testDiagAmSignalQuality.getAdjacent());
    }

    /*
     * UnitTest_writeToParcel_59
     */

    @Test
    public void UnitTest_writeToParcel_60() {

        Parcel parcel = Parcel.obtain();
        mDiagAmSignalQuality.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.DiagAmSignalQuality testDiagAmSignalQuality =
                RadioManager.DiagAmSignalQuality.CREATOR.createFromParcel(parcel);

        assertEquals(mDiagAmSignalQuality.getIfKHz(), testDiagAmSignalQuality.getIfKHz());
    }

    /*
     * UnitTest_writeToParcel_60
     */

    @Test
    public void UnitTest_writeToParcel_61() {

        Parcel parcel = Parcel.obtain();
        mDiagAmSignalQuality.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.DiagAmSignalQuality testDiagAmSignalQuality =
                RadioManager.DiagAmSignalQuality.CREATOR.createFromParcel(parcel);

        assertEquals(mDiagAmSignalQuality.getCoChannel(), testDiagAmSignalQuality.getCoChannel());
    }

    /*
     * UnitTest_writeToParcel_61
     */

    @Test
    public void UnitTest_writeToParcel_62() {

        Parcel parcel = Parcel.obtain();
        mDiagAmSignalQuality.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.DiagAmSignalQuality testDiagAmSignalQuality =
                RadioManager.DiagAmSignalQuality.CREATOR.createFromParcel(parcel);

        assertEquals(mDiagAmSignalQuality.getMod(), testDiagAmSignalQuality.getMod());
    }

    /*
     * UnitTest_writeToParcel_62
     */

    @Test
    public void UnitTest_writeToParcel_63() {

        Parcel parcel = Parcel.obtain();
        mDiagAmSignalQuality.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.DiagAmSignalQuality testDiagAmSignalQuality =
                RadioManager.DiagAmSignalQuality.CREATOR.createFromParcel(parcel);

        assertEquals(mDiagAmSignalQuality.getInputAgc(), testDiagAmSignalQuality.getInputAgc());
    }

    /*
     * UnitTest_writeToParcel_63
     */

    @Test
    public void UnitTest_writeToParcel_64() {

        Parcel parcel = Parcel.obtain();
        mDiagAmSignalQuality.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.DiagAmSignalQuality testDiagAmSignalQuality =
                RadioManager.DiagAmSignalQuality.CREATOR.createFromParcel(parcel);

        assertEquals(mDiagAmSignalQuality.getFeadbackAgc(), testDiagAmSignalQuality.getFeadbackAgc());
    }

    /*
     * UnitTest_describeContents_10
     */

    @Test
    public void UnitTest_describeContents_10() {

        assertEquals(0, mDiagAmSignalQuality.describeContents());
    }

    /*
     * UnitTest_toString_10
     */

    @Test
    public void UnitTest_toString_10() {

        String str = mDiagAmSignalQuality.toString();
        boolean flgNotEqual = !str.equals("");

        // 空文字以外の文字列返却をOKとする
        assertEquals(true, flgNotEqual);
    }

    /*
     * UnitTest_hashCode_11
     */
    @Test
    public void UnitTest_hashCode_11() {

        int hash = mDiagAmSignalQuality.hashCode();
        boolean flgNotEqual = false;
        if(hash != 0) {
            flgNotEqual = true;
        }

        // 0でなければをOKとする
        assertEquals(true, flgNotEqual);
    }

    /*
     * UnitTest_equals_81
     */
    @Test
    public void UnitTest_equals_81() {

        RadioManager.DiagAmSignalQuality diagAmSignalQuality = new RadioManager.DiagAmSignalQuality
            (650, 50, 60, 70, 80, 90, 100, 110);

        assertEquals(true, mDiagAmSignalQuality.equals(diagAmSignalQuality));
    }

    /*
     * UnitTest_equals_82
     */
    @Test
    public void UnitTest_equals_82() {

        RadioManager.DiagAmSignalQuality diagAmSignalQuality = new RadioManager.DiagAmSignalQuality
            (650, 50, 60, 70, 80, 90, 100, 110);

        assertEquals(true, diagAmSignalQuality.equals(diagAmSignalQuality));
    }

    /*
     * UnitTest_equals_83
     */
    @Test
    public void UnitTest_equals_83() {

        Object target = new Object();
        boolean flgEqual = mDiagAmSignalQuality.equals(target);
        
        assertEquals(false, flgEqual);
    }

    /*
     * UnitTest_equals_84
     */
    @Test
    public void UnitTest_equals_84() {

        RadioManager.DiagAmSignalQuality diagAmSignalQuality = new RadioManager.DiagAmSignalQuality
            (620, 50, 60, 70, 80, 90, 100, 110);

        assertEquals(false, mDiagAmSignalQuality.equals(diagAmSignalQuality));
    }

    /*
     * UnitTest_equals_85
     */
    @Test
    public void UnitTest_equals_85() {

        RadioManager.DiagAmSignalQuality diagAmSignalQuality = new RadioManager.DiagAmSignalQuality
            (650, 60, 60, 70, 80, 90, 100, 110);

        assertEquals(false, mDiagAmSignalQuality.equals(diagAmSignalQuality));
    }

    /*
     * UnitTest_equals_86
     */
    @Test
    public void UnitTest_equals_86() {

        RadioManager.DiagAmSignalQuality diagAmSignalQuality = new RadioManager.DiagAmSignalQuality
            (650, 50, 70, 70, 80, 90, 100, 110);

        assertEquals(false, mDiagAmSignalQuality.equals(diagAmSignalQuality));
    }

    /*
     * UnitTest_equals_87
     */
    @Test
    public void UnitTest_equals_87() {

        RadioManager.DiagAmSignalQuality diagAmSignalQuality = new RadioManager.DiagAmSignalQuality
            (650, 50, 60, 80, 80, 90, 100, 110);

        assertEquals(false, mDiagAmSignalQuality.equals(diagAmSignalQuality));
    }

    /*
     * UnitTest_equals_88
     */
    @Test
    public void UnitTest_equals_88() {

        RadioManager.DiagAmSignalQuality diagAmSignalQuality = new RadioManager.DiagAmSignalQuality
            (650, 50, 60, 70, 90, 90, 100, 110);

        assertEquals(false, mDiagAmSignalQuality.equals(diagAmSignalQuality));
    }

    /*
     * UnitTest_equals_89
     */
    @Test
    public void UnitTest_equals_89() {

        RadioManager.DiagAmSignalQuality diagAmSignalQuality = new RadioManager.DiagAmSignalQuality
            (650, 50, 60, 70, 80, 100, 100, 110);

        assertEquals(false, mDiagAmSignalQuality.equals(diagAmSignalQuality));
    }

    /*
     * UnitTest_equals_90
     */
    @Test
    public void UnitTest_equals_90() {

        RadioManager.DiagAmSignalQuality diagAmSignalQuality = new RadioManager.DiagAmSignalQuality
            (650, 50, 60, 70, 80, 90, 110, 110);

        assertEquals(false, mDiagAmSignalQuality.equals(diagAmSignalQuality));
    }

    /*
     * UnitTest_equals_91
     */
    @Test
    public void UnitTest_equals_91() {

        RadioManager.DiagAmSignalQuality diagAmSignalQuality = new RadioManager.DiagAmSignalQuality
            (650, 50, 60, 70, 80, 90, 100, 120);

        assertEquals(false, mDiagAmSignalQuality.equals(diagAmSignalQuality));
    }

    /*
     * UnitTest_equals_169
     */
    @Test
    public void UnitTest_equals_169() {

        assertEquals(false, mDiagAmSignalQuality.equals(null));
    }

}