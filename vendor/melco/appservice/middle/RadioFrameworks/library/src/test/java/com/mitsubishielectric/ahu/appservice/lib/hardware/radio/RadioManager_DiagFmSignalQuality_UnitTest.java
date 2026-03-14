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
public class RadioManager_DiagFmSignalQuality_UnitTest {

    RadioManager.DiagFmSignalQuality mDiagFmSignalQuality =
            new  RadioManager.DiagFmSignalQuality
                    (RadioCommon.TUNER_TYPE_MAIN, 89900, 50, 60, 70, 80, 90, 100, 110, 120, 130, 140, 150);

    /*
     * UnitTest_DiagFmSignalQuality_1
     */

    @Test
    public void UnitTest_DiagFmSignalQuality_1() {

        assertEquals(RadioCommon.TUNER_TYPE_MAIN, mDiagFmSignalQuality.getTypeTuner());
    }

    /*
     * UnitTest_DiagFmSignalQuality_2
     */

    @Test
    public void UnitTest_DiagFmSignalQuality_2() {

        assertEquals(89900, mDiagFmSignalQuality.getFrequency());
    }

    /*
     * UnitTest_DiagFmSignalQuality_3
     */

    @Test
    public void UnitTest_DiagFmSignalQuality_3() {

        assertEquals(50, mDiagFmSignalQuality.getLevel());
    }

    /*
     * UnitTest_DiagFmSignalQuality_4
     */

    @Test
    public void UnitTest_DiagFmSignalQuality_4() {

        assertEquals(60, mDiagFmSignalQuality.getMutipath());
    }

    /*
     * UnitTest_DiagFmSignalQuality_5
     */

    @Test
    public void UnitTest_DiagFmSignalQuality_5() {

        assertEquals(70, mDiagFmSignalQuality.getUsn());
    }

    /*
     * UnitTest_DiagFmSignalQuality_6
     */

    @Test
    public void UnitTest_DiagFmSignalQuality_6() {

        assertEquals(80, mDiagFmSignalQuality.getIfKHz());
    }

    /*
     * UnitTest_DiagFmSignalQuality_7
     */

    @Test
    public void UnitTest_DiagFmSignalQuality_7() {

        assertEquals(90, mDiagFmSignalQuality.getBw());
    }

    /*
     * UnitTest_DiagFmSignalQuality_8
     */

    @Test
    public void UnitTest_DiagFmSignalQuality_8() {

        assertEquals(100, mDiagFmSignalQuality.getMod());
    }

    /*
     * UnitTest_DiagFmSignalQuality_9
     */

    @Test
    public void UnitTest_DiagFmSignalQuality_9() {

        assertEquals(110, mDiagFmSignalQuality.getInputAgc());
    }

    /*
     * UnitTest_DiagFmSignalQuality_10
     */

    @Test
    public void UnitTest_DiagFmSignalQuality_10() {

        assertEquals(120, mDiagFmSignalQuality.getFeadbackAgc());
    }

    /*
     * UnitTest_DiagFmSignalQuality_11
     */

    @Test
    public void UnitTest_DiagFmSignalQuality_11() {

        assertEquals(130, mDiagFmSignalQuality.getLevelMain());
    }

    /*
     * UnitTest_DiagFmSignalQuality_12
     */

    @Test
    public void UnitTest_DiagFmSignalQuality_12() {

        assertEquals(140, mDiagFmSignalQuality.getLevelSub());
    }

    /*
     * UnitTest_DiagFmSignalQuality_13
     */

    @Test
    public void UnitTest_DiagFmSignalQuality_13() {

        assertEquals(150, mDiagFmSignalQuality.getQLevel());
    }

    /*
     * UnitTest_getTypeTuner_1
     */

    @Test
    public void UnitTest_getTypeTuner_1() {

        assertEquals(RadioCommon.TUNER_TYPE_MAIN, mDiagFmSignalQuality.getTypeTuner());
    }

    /*
     * UnitTest_getFrequency_1
     */

    @Test
    public void UnitTest_getFrequency_1() {

        assertEquals(89900, mDiagFmSignalQuality.getFrequency());
    }

    /*
     * UnitTest_getLevel_1
     */

    @Test
    public void UnitTest_getLevel_1() {

        assertEquals(50, mDiagFmSignalQuality.getLevel());
    }

    /*
     * UnitTest_getMutipath_1
     */

    @Test
    public void UnitTest_getMutipath_1() {

        assertEquals(60, mDiagFmSignalQuality.getMutipath());
    }

    /*
     * UnitTest_getUsn_1
     */

    @Test
    public void UnitTest_getUsn_1() {

        assertEquals(70, mDiagFmSignalQuality.getUsn());
    }

    /*
     * UnitTest_getIfKHz_1
     */

    @Test
    public void UnitTest_getIfKHz_1() {

        assertEquals(80, mDiagFmSignalQuality.getIfKHz());
    }

    /*
     * UnitTest_getBw_1
     */

    @Test
    public void UnitTest_getBw_1() {

        assertEquals(90, mDiagFmSignalQuality.getBw());
    }

    /*
     * UnitTest_getMod_1
     */

    @Test
    public void UnitTest_getMod_1() {

        assertEquals(100, mDiagFmSignalQuality.getMod());
    }

    /*
     * UnitTest_getInputAgc_1
     */

    @Test
    public void UnitTest_getInputAgc_1() {

        assertEquals(110, mDiagFmSignalQuality.getInputAgc());
    }

    /*
     * UnitTest_getFeadbackAgc_1
     */

    @Test
    public void UnitTest_getFeadbackAgc_1() {

        assertEquals(120, mDiagFmSignalQuality.getFeadbackAgc());
    }

    /*
     * UnitTest_getLevelMain_1
     */

    @Test
    public void UnitTest_getLevelMain_1() {

        assertEquals(130, mDiagFmSignalQuality.getLevelMain());
    }

    /*
     * UnitTest_getLevelSub_1
     */

    @Test
    public void UnitTest_getLevelSub_1() {

        assertEquals(140, mDiagFmSignalQuality.getLevelSub());
    }

    /*
     * UnitTest_getQLevel_1
     */

    @Test
    public void UnitTest_getQLevel_1() {

        assertEquals(150, mDiagFmSignalQuality.getQLevel());
    }

    /*
     * UnitTest_DiagFmSignalQuality_14
     */

    @Test
    public void UnitTest_DiagFmSignalQuality_14() throws Exception {

        Parcel parcel = Parcel.obtain();
        mDiagFmSignalQuality.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = RadioManager.DiagFmSignalQuality.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.DiagFmSignalQuality parcelDiagFmSignalQuality = (RadioManager.DiagFmSignalQuality)cnst.newInstance(parcel);

        assertEquals(mDiagFmSignalQuality.getTypeTuner(), parcelDiagFmSignalQuality.getTypeTuner());
    }

    /*
     * UnitTest_DiagFmSignalQuality_15
     */

    @Test
    public void UnitTest_DiagFmSignalQuality_15() throws Exception {

        Parcel parcel = Parcel.obtain();
        mDiagFmSignalQuality.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = RadioManager.DiagFmSignalQuality.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.DiagFmSignalQuality parcelDiagFmSignalQuality = (RadioManager.DiagFmSignalQuality)cnst.newInstance(parcel);

        assertEquals(mDiagFmSignalQuality.getFrequency(), parcelDiagFmSignalQuality.getFrequency());
    }

    /*
     * UnitTest_DiagFmSignalQuality_16
     */

    @Test
    public void UnitTest_DiagFmSignalQuality_16() throws Exception {

        Parcel parcel = Parcel.obtain();
        mDiagFmSignalQuality.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = RadioManager.DiagFmSignalQuality.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.DiagFmSignalQuality parcelDiagFmSignalQuality = (RadioManager.DiagFmSignalQuality)cnst.newInstance(parcel);

        assertEquals(mDiagFmSignalQuality.getLevel(), parcelDiagFmSignalQuality.getLevel());
    }

    /*
     * UnitTest_DiagFmSignalQuality_17
     */

    @Test
    public void UnitTest_DiagFmSignalQuality_17() throws Exception {

        Parcel parcel = Parcel.obtain();
        mDiagFmSignalQuality.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = RadioManager.DiagFmSignalQuality.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.DiagFmSignalQuality parcelDiagFmSignalQuality = (RadioManager.DiagFmSignalQuality)cnst.newInstance(parcel);

        assertEquals(mDiagFmSignalQuality.getMutipath(), parcelDiagFmSignalQuality.getMutipath());
    }

    /*
     * UnitTest_DiagFmSignalQuality_18
     */

    @Test
    public void UnitTest_DiagFmSignalQuality_18() throws Exception {

        Parcel parcel = Parcel.obtain();
        mDiagFmSignalQuality.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = RadioManager.DiagFmSignalQuality.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.DiagFmSignalQuality parcelDiagFmSignalQuality = (RadioManager.DiagFmSignalQuality)cnst.newInstance(parcel);

        assertEquals(mDiagFmSignalQuality.getUsn(), parcelDiagFmSignalQuality.getUsn());
    }

    /*
     * UnitTest_DiagFmSignalQuality_19
     */

    @Test
    public void UnitTest_DiagFmSignalQuality_19() throws Exception {

        Parcel parcel = Parcel.obtain();
        mDiagFmSignalQuality.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = RadioManager.DiagFmSignalQuality.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.DiagFmSignalQuality parcelDiagFmSignalQuality = (RadioManager.DiagFmSignalQuality)cnst.newInstance(parcel);

        assertEquals(mDiagFmSignalQuality.getIfKHz(), parcelDiagFmSignalQuality.getIfKHz());
    }

    /*
     * UnitTest_DiagFmSignalQuality_20
     */

    @Test
    public void UnitTest_DiagFmSignalQuality_20() throws Exception {

        Parcel parcel = Parcel.obtain();
        mDiagFmSignalQuality.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = RadioManager.DiagFmSignalQuality.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.DiagFmSignalQuality parcelDiagFmSignalQuality = (RadioManager.DiagFmSignalQuality)cnst.newInstance(parcel);

        assertEquals(mDiagFmSignalQuality.getBw(), parcelDiagFmSignalQuality.getBw());
    }

    /*
     * UnitTest_DiagFmSignalQuality_21
     */

    @Test
    public void UnitTest_DiagFmSignalQuality_21() throws Exception {

        Parcel parcel = Parcel.obtain();
        mDiagFmSignalQuality.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = RadioManager.DiagFmSignalQuality.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.DiagFmSignalQuality parcelDiagFmSignalQuality = (RadioManager.DiagFmSignalQuality)cnst.newInstance(parcel);

        assertEquals(mDiagFmSignalQuality.getMod(), parcelDiagFmSignalQuality.getMod());
    }

    /*
     * UnitTest_DiagFmSignalQuality_22
     */

    @Test
    public void UnitTest_DiagFmSignalQuality_22() throws Exception {

        Parcel parcel = Parcel.obtain();
        mDiagFmSignalQuality.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = RadioManager.DiagFmSignalQuality.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.DiagFmSignalQuality parcelDiagFmSignalQuality = (RadioManager.DiagFmSignalQuality)cnst.newInstance(parcel);

        assertEquals(mDiagFmSignalQuality.getInputAgc(), parcelDiagFmSignalQuality.getInputAgc());
    }

    /*
     * UnitTest_DiagFmSignalQuality_23
     */

    @Test
    public void UnitTest_DiagFmSignalQuality_23() throws Exception {

        Parcel parcel = Parcel.obtain();
        mDiagFmSignalQuality.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = RadioManager.DiagFmSignalQuality.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.DiagFmSignalQuality parcelDiagFmSignalQuality = (RadioManager.DiagFmSignalQuality)cnst.newInstance(parcel);

        assertEquals(mDiagFmSignalQuality.getFeadbackAgc(), parcelDiagFmSignalQuality.getFeadbackAgc());
    }

    /*
     * UnitTest_DiagFmSignalQuality_24
     */

    @Test
    public void UnitTest_DiagFmSignalQuality_24() throws Exception {

        Parcel parcel = Parcel.obtain();
        mDiagFmSignalQuality.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = RadioManager.DiagFmSignalQuality.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.DiagFmSignalQuality parcelDiagFmSignalQuality = (RadioManager.DiagFmSignalQuality)cnst.newInstance(parcel);

        assertEquals(mDiagFmSignalQuality.getLevelMain(), parcelDiagFmSignalQuality.getLevelMain());
    }

    /*
     * UnitTest_DiagFmSignalQuality_25
     */

    @Test
    public void UnitTest_DiagFmSignalQuality_25() throws Exception {

        Parcel parcel = Parcel.obtain();
        mDiagFmSignalQuality.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = RadioManager.DiagFmSignalQuality.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.DiagFmSignalQuality parcelDiagFmSignalQuality = (RadioManager.DiagFmSignalQuality)cnst.newInstance(parcel);

        assertEquals(mDiagFmSignalQuality.getLevelSub(), parcelDiagFmSignalQuality.getLevelSub());
    }

    /*
     * UnitTest_DiagFmSignalQuality_26
     */

    @Test
    public void UnitTest_DiagFmSignalQuality_26() throws Exception {

        Parcel parcel = Parcel.obtain();
        mDiagFmSignalQuality.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = RadioManager.DiagFmSignalQuality.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.DiagFmSignalQuality parcelDiagFmSignalQuality = (RadioManager.DiagFmSignalQuality)cnst.newInstance(parcel);

        assertEquals(mDiagFmSignalQuality.getQLevel(), parcelDiagFmSignalQuality.getQLevel());
    }

    /*
     * UnitTest_createFromParcel_13
     */

    @Test
    public void UnitTest_createFromParcel_13() {

        Parcel parcel = Parcel.obtain();
        mDiagFmSignalQuality.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.DiagFmSignalQuality diagFmSignalQuality = RadioManager.DiagFmSignalQuality.CREATOR.createFromParcel(parcel);

        assertEquals(mDiagFmSignalQuality, diagFmSignalQuality);
    }

    /*
     * UnitTest_newArray_9
     */

    @Test
    public void UnitTest_newArray_9() {

        int size = 1;
        RadioManager.DiagFmSignalQuality[] diagFmSignalQualities = RadioManager.DiagFmSignalQuality.CREATOR.newArray(size);
        RadioManager.DiagFmSignalQuality[] testDiagFmSignalQualities = new RadioManager.DiagFmSignalQuality[size];

        assertArrayEquals(diagFmSignalQualities, testDiagFmSignalQualities);
    }

    /*
     * UnitTest_writeToParcel_44
     */

    @Test
    public void UnitTest_writeToParcel_44() {

        Parcel parcel = Parcel.obtain();
        parcel.setDataPosition(0);
        mDiagFmSignalQuality.writeToParcel(parcel, 0);
        RadioManager.DiagFmSignalQuality testDiagFmSignalQuality =
                RadioManager.DiagFmSignalQuality.CREATOR.createFromParcel(parcel);

        assertEquals(mDiagFmSignalQuality.getTypeTuner(), testDiagFmSignalQuality.getTypeTuner());
    }

    /*
     * UnitTest_writeToParcel_45
     */

    @Test
    public void UnitTest_writeToParcel_45() {

        Parcel parcel = Parcel.obtain();
        mDiagFmSignalQuality.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.DiagFmSignalQuality testDiagFmSignalQuality =
                RadioManager.DiagFmSignalQuality.CREATOR.createFromParcel(parcel);

        assertEquals(mDiagFmSignalQuality.getFrequency(), testDiagFmSignalQuality.getFrequency());
    }

    /*
     * UnitTest_writeToParcel_46
     */

    @Test
    public void UnitTest_writeToParcel_46() {

        Parcel parcel = Parcel.obtain();
        mDiagFmSignalQuality.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.DiagFmSignalQuality testDiagFmSignalQuality =
                RadioManager.DiagFmSignalQuality.CREATOR.createFromParcel(parcel);

        assertEquals(mDiagFmSignalQuality.getLevel(), testDiagFmSignalQuality.getLevel());
    }

    /*
     * UnitTest_writeToParcel_47
     */

    @Test
    public void UnitTest_writeToParcel_47() {

        Parcel parcel = Parcel.obtain();
        mDiagFmSignalQuality.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.DiagFmSignalQuality testDiagFmSignalQuality =
                RadioManager.DiagFmSignalQuality.CREATOR.createFromParcel(parcel);

        assertEquals(mDiagFmSignalQuality.getMutipath(), testDiagFmSignalQuality.getMutipath());
    }

    /*
     * UnitTest_writeToParcel_48
     */

    @Test
    public void UnitTest_writeToParcel_48() {

        Parcel parcel = Parcel.obtain();
        mDiagFmSignalQuality.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.DiagFmSignalQuality testDiagFmSignalQuality =
                RadioManager.DiagFmSignalQuality.CREATOR.createFromParcel(parcel);

        assertEquals(mDiagFmSignalQuality.getUsn(), testDiagFmSignalQuality.getUsn());
    }

    /*
     * UnitTest_writeToParcel_49
     */

    @Test
    public void UnitTest_writeToParcel_49() {

        Parcel parcel = Parcel.obtain();
        mDiagFmSignalQuality.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.DiagFmSignalQuality testDiagFmSignalQuality =
                RadioManager.DiagFmSignalQuality.CREATOR.createFromParcel(parcel);

        assertEquals(mDiagFmSignalQuality.getIfKHz(), testDiagFmSignalQuality.getIfKHz());
    }

    /*
     * UnitTest_writeToParcel_50
     */

    @Test
    public void UnitTest_writeToParcel_50() {

        Parcel parcel = Parcel.obtain();
        mDiagFmSignalQuality.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.DiagFmSignalQuality testDiagFmSignalQuality =
                RadioManager.DiagFmSignalQuality.CREATOR.createFromParcel(parcel);

        assertEquals(mDiagFmSignalQuality.getBw(), testDiagFmSignalQuality.getBw());
    }

    /*
     * UnitTest_writeToParcel_51
     */

    @Test
    public void UnitTest_writeToParcel_51() {

        Parcel parcel = Parcel.obtain();
        mDiagFmSignalQuality.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.DiagFmSignalQuality testDiagFmSignalQuality =
                RadioManager.DiagFmSignalQuality.CREATOR.createFromParcel(parcel);

        assertEquals(mDiagFmSignalQuality.getMod(), testDiagFmSignalQuality.getMod());
    }

    /*
     * UnitTest_writeToParcel_52
     */

    @Test
    public void UnitTest_writeToParcel_52() {

        Parcel parcel = Parcel.obtain();
        mDiagFmSignalQuality.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.DiagFmSignalQuality testDiagFmSignalQuality =
                RadioManager.DiagFmSignalQuality.CREATOR.createFromParcel(parcel);

        assertEquals(mDiagFmSignalQuality.getInputAgc(), testDiagFmSignalQuality.getInputAgc());
    }

    /*
     * UnitTest_writeToParcel_53
     */

    @Test
    public void UnitTest_writeToParcel_53() {

        Parcel parcel = Parcel.obtain();
        mDiagFmSignalQuality.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.DiagFmSignalQuality testDiagFmSignalQuality =
                RadioManager.DiagFmSignalQuality.CREATOR.createFromParcel(parcel);

        assertEquals(mDiagFmSignalQuality.getFeadbackAgc(), testDiagFmSignalQuality.getFeadbackAgc());
    }

    /*
     * UnitTest_writeToParcel_54
     */

    @Test
    public void UnitTest_writeToParcel_54() {

        Parcel parcel = Parcel.obtain();
        mDiagFmSignalQuality.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.DiagFmSignalQuality testDiagFmSignalQuality =
                RadioManager.DiagFmSignalQuality.CREATOR.createFromParcel(parcel);

        assertEquals(mDiagFmSignalQuality.getLevelMain(), testDiagFmSignalQuality.getLevelMain());
    }

    /*
     * UnitTest_writeToParcel_55
     */

    @Test
    public void UnitTest_writeToParcel_55() {

        Parcel parcel = Parcel.obtain();
        mDiagFmSignalQuality.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.DiagFmSignalQuality testDiagFmSignalQuality =
                RadioManager.DiagFmSignalQuality.CREATOR.createFromParcel(parcel);

        assertEquals(mDiagFmSignalQuality.getLevelSub(), testDiagFmSignalQuality.getLevelSub());
    }

    /*
     * UnitTest_writeToParcel_56
     */

    @Test
    public void UnitTest_writeToParcel_56() {

        Parcel parcel = Parcel.obtain();
        mDiagFmSignalQuality.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.DiagFmSignalQuality testDiagFmSignalQuality =
                RadioManager.DiagFmSignalQuality.CREATOR.createFromParcel(parcel);

        assertEquals(mDiagFmSignalQuality.getQLevel(), testDiagFmSignalQuality.getQLevel());
    }

    /*
     * UnitTest_describeContents_9
     */

    @Test
    public void UnitTest_describeContents_9() {

        assertEquals(0, mDiagFmSignalQuality.describeContents());
    }

    /*
     * UnitTest_toString_9
     */

    @Test
    public void UnitTest_toString_9() {

        String str = mDiagFmSignalQuality.toString();
        boolean flgNotEqual = !str.equals("");

        // 空文字以外の文字列返却をOKとする
        assertEquals(true, flgNotEqual);
    }

    /*
     * UnitTest_hashCode_10
     */

    @Test
    public void UnitTest_hashCode_10() {

        int hash = mDiagFmSignalQuality.hashCode();
        boolean flgNotEqual = false;
        if(hash != 0) {
            flgNotEqual = true;
        }

        // 0でなければをOKとする
        assertEquals(true, flgNotEqual);
    }

    /*
     * UnitTest_equals_66
     */

    @Test
    public void UnitTest_equals_66() {

        RadioManager.DiagFmSignalQuality diagFmSignalQuality = new  RadioManager.DiagFmSignalQuality
        (RadioCommon.TUNER_TYPE_MAIN, 89900, 50, 60, 70, 80, 90, 100, 110, 120, 130, 140, 150);

        assertEquals(true, mDiagFmSignalQuality.equals(diagFmSignalQuality));
    }

    /*
     * UnitTest_equals_67
     */

    @Test
    public void UnitTest_equals_67() {

        RadioManager.DiagFmSignalQuality diagFmSignalQuality = new  RadioManager.DiagFmSignalQuality
        (RadioCommon.TUNER_TYPE_MAIN, 89900, 50, 60, 70, 80, 90, 100, 110, 120, 130, 140, 150);

        assertEquals(true, diagFmSignalQuality.equals(diagFmSignalQuality));
    }

    /*
     * UnitTest_equals_68
     */

    @Test
    public void UnitTest_equals_68() {

        Object target = new Object();
        boolean flgEqual = mDiagFmSignalQuality.equals(target);
        
        assertEquals(false, flgEqual);
    }

    /*
     * UnitTest_equals_69
     */

    @Test
    public void UnitTest_equals_69() {

        RadioManager.DiagFmSignalQuality diagFmSignalQuality = new  RadioManager.DiagFmSignalQuality
        (RadioCommon.TUNER_TYPE_SUB, 89900, 50, 60, 70, 80, 90, 100, 110, 120, 130, 140, 150);

        assertEquals(false, mDiagFmSignalQuality.equals(diagFmSignalQuality));
    }

    /*
     * UnitTest_equals_70
     */

    @Test
    public void UnitTest_equals_70() {

        RadioManager.DiagFmSignalQuality diagFmSignalQuality = new  RadioManager.DiagFmSignalQuality
        (RadioCommon.TUNER_TYPE_MAIN, 650, 60, 60, 70, 80, 90, 100, 110, 120, 130, 140, 150);

        assertEquals(false, mDiagFmSignalQuality.equals(diagFmSignalQuality));
    }

    /*
     * UnitTest_equals_71
     */

    @Test
    public void UnitTest_equals_71() {

        RadioManager.DiagFmSignalQuality diagFmSignalQuality = new  RadioManager.DiagFmSignalQuality
        (RadioCommon.TUNER_TYPE_MAIN, 89900, 60, 60, 70, 80, 90, 100, 110, 120, 130, 140, 150);

        assertEquals(false, mDiagFmSignalQuality.equals(diagFmSignalQuality));
    }

    /*
     * UnitTest_equals_72
     */

    @Test
    public void UnitTest_equals_72() {

        RadioManager.DiagFmSignalQuality diagFmSignalQuality = new  RadioManager.DiagFmSignalQuality
        (RadioCommon.TUNER_TYPE_MAIN, 89900, 50, 70, 70, 80, 90, 100, 110, 120, 130, 140, 150);

        assertEquals(false, mDiagFmSignalQuality.equals(diagFmSignalQuality));
    }

    /*
     * UnitTest_equals_73
     */

    @Test
    public void UnitTest_equals_73() {

        RadioManager.DiagFmSignalQuality diagFmSignalQuality = new  RadioManager.DiagFmSignalQuality
        (RadioCommon.TUNER_TYPE_MAIN, 89900, 50, 60, 70, 90, 90, 100, 110, 120, 130, 140, 150);

        assertEquals(false, mDiagFmSignalQuality.equals(diagFmSignalQuality));
    }

    /*
     * UnitTest_equals_74
     */

    @Test
    public void UnitTest_equals_74() {

        RadioManager.DiagFmSignalQuality diagFmSignalQuality = new  RadioManager.DiagFmSignalQuality
        (RadioCommon.TUNER_TYPE_MAIN, 89900, 50, 60, 70, 80, 100, 100, 110, 120, 130, 140, 150);

        assertEquals(false, mDiagFmSignalQuality.equals(diagFmSignalQuality));
    }

    /*
     * UnitTest_equals_75
     */

    @Test
    public void UnitTest_equals_75() {

        RadioManager.DiagFmSignalQuality diagFmSignalQuality = new  RadioManager.DiagFmSignalQuality
        (RadioCommon.TUNER_TYPE_MAIN, 89900, 50, 60, 70, 80, 90, 110, 110, 120, 130, 140, 150);

        assertEquals(false, mDiagFmSignalQuality.equals(diagFmSignalQuality));
    }

    /*
     * UnitTest_equals_76
     */

    @Test
    public void UnitTest_equals_76() {

        RadioManager.DiagFmSignalQuality diagFmSignalQuality = new  RadioManager.DiagFmSignalQuality
        (RadioCommon.TUNER_TYPE_MAIN, 89900, 50, 60, 70, 80, 90, 100, 120, 120, 130, 140, 150);

        assertEquals(false, mDiagFmSignalQuality.equals(diagFmSignalQuality));
    }

    /*
     * UnitTest_equals_77
     */

    @Test
    public void UnitTest_equals_77() {

        RadioManager.DiagFmSignalQuality diagFmSignalQuality = new  RadioManager.DiagFmSignalQuality
        (RadioCommon.TUNER_TYPE_MAIN, 89900, 50, 60, 70, 80, 90, 100, 110, 130, 130, 140, 150);

        assertEquals(false, mDiagFmSignalQuality.equals(diagFmSignalQuality));
    }

    /*
     * UnitTest_equals_78
     */

    @Test
    public void UnitTest_equals_78() {

        RadioManager.DiagFmSignalQuality diagFmSignalQuality = new  RadioManager.DiagFmSignalQuality
        (RadioCommon.TUNER_TYPE_MAIN, 89900, 50, 60, 70, 80, 90, 100, 110, 120, 140, 140, 150);

        assertEquals(false, mDiagFmSignalQuality.equals(diagFmSignalQuality));
    }

    /*
     * UnitTest_equals_79
     */

    @Test
    public void UnitTest_equals_79() {

        RadioManager.DiagFmSignalQuality diagFmSignalQuality = new  RadioManager.DiagFmSignalQuality
        (RadioCommon.TUNER_TYPE_MAIN, 89900, 50, 60, 70, 80, 90, 100, 110, 120, 130, 150, 150);

        assertEquals(false, mDiagFmSignalQuality.equals(diagFmSignalQuality));
    }

    /*
     * UnitTest_equals_80
     */

    @Test
    public void UnitTest_equals_80() {

        RadioManager.DiagFmSignalQuality diagFmSignalQuality = new  RadioManager.DiagFmSignalQuality
        (RadioCommon.TUNER_TYPE_MAIN, 89900, 50, 60, 70, 80, 90, 100, 110, 120, 130, 140, 160);

        assertEquals(false, mDiagFmSignalQuality.equals(diagFmSignalQuality));
    }
    /*
     * UnitTest_equals_169
     */

    @Test
    public void UnitTest_equals_169() {

        assertEquals(false, mDiagFmSignalQuality.equals(null));
    }
}