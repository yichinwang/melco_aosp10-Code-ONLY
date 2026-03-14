package com.mitsubishielectric.ahu.appservice.lib.hardware.radio;

import static org.junit.Assert.*;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import android.os.BatteryStats;
import android.os.Parcel;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RunWith(RobolectricTestRunner.class )
@Config(sdk = 27)
@PowerMockIgnore({ "org.mockito.*", "org.powermock.*", "org.robolectric.*", "android.os.*" })
public class RadioManager_EpgCalendar_UnitTest {

  RadioManager.EpgCalendar mEpgCalendar = Prepare_EpgCalendar();


    /*
     * UnitTest_EpgCalendar__1
     */

    @Test
    public void UnitTest_EpgCalendar_1() throws Exception {

        Parcel in = Parcel.obtain();
        in.writeInt(1);

        Class<?>[] param = new Class[]{Parcel.class};
        Constructor<?> constructor = RadioManager.EpgCalendar.class.getDeclaredConstructor(param);
        constructor.setAccessible(true);
        constructor.newInstance(in);

    }

    /*
     * UnitTest_EpgCalendar_2
     */

    @Test
    public void UnitTest_EpgCalendar_2() {

        RadioManager.EpgCalendar mEpgCalendar =
                new RadioManager.EpgCalendar(1, 1, 1, 1, 1, 1, 1, 1);

    }

    /*
     * UnitTest_writeToParcel__1
     */

    @Test
    public void UnitTest_writeToParcel_1() {

        long plong = 8;
        android.os.Parcel _data = android.os.Parcel.obtain();
        int flags = 0;

        RadioManager.EpgCalendar mEpgCalendar =
                new RadioManager.EpgCalendar(1, 1, 1, 1, 1, 1, 1, 1);

        mEpgCalendar.writeToParcel(_data, flags);
//        assertEquals(false, mEpgCalendar.writeToParcel(_data, flags) );
    }

    /*
     * UnitTest_cloneInstance__1
     */

    @Test
    public void UnitTest_cloneInstance_1() {
        RadioManager.EpgCalendar mEpgCalendar =
                new RadioManager.EpgCalendar(1, 1, 1, 1, 1, 1, 1, 1);

        mEpgCalendar.cloneInstance();
//        assertEquals(false, mEpgCalendar.writeToParcel(_data, flags) );
    }

    /*
     * UnitTest_getYear__1
     */

    @Test
    public void UnitTest_getYear_1() {
        RadioManager.EpgCalendar mEpgCalendar =
                new RadioManager.EpgCalendar(1, 2, 3, 4, 5, 6, 7, 8);

        assertEquals(1, mEpgCalendar.getYear() );
    }

    /*
     * UnitTest_getMonth__1
     */

    @Test
    public void UnitTest_getMonth_1() {
        RadioManager.EpgCalendar mEpgCalendar =
                new RadioManager.EpgCalendar(1, 2, 3, 4, 5, 6, 7, 8);

        assertEquals(2, mEpgCalendar.getMonth() );
    }

    /*
     * UnitTest_getHourOfDay_1
     */

    @Test
    public void UnitTest_getHourOfDay_1() {
        RadioManager.EpgCalendar mEpgCalendar =
                new RadioManager.EpgCalendar(1, 2, 3, 4, 5, 6, 7, 8);

        assertEquals(4, mEpgCalendar.getHourOfDay() );
    }

    /*
     * UnitTest_getHourOfDay_1
     */

    @Test
    public void UnitTest_getMinute_1() {
        RadioManager.EpgCalendar mEpgCalendar =
                new RadioManager.EpgCalendar(1, 2, 3, 4, 5, 6, 7, 8);

        assertEquals(5, mEpgCalendar.getMinute() );
    }

    /*
     * UnitTest_getHourOfDay_1
     */

    @Test
    public void UnitTest_getSecond_1() {
        RadioManager.EpgCalendar mEpgCalendar =
                new RadioManager.EpgCalendar(1, 2, 3, 4, 5, 6, 7, 8);

        assertEquals(6, mEpgCalendar.getSecond() );
    }

    /*
     * UnitTest_getLtoSign_1
     */

    @Test
    public void UnitTest_getLtoSign_1() {
        RadioManager.EpgCalendar mEpgCalendar =
                new RadioManager.EpgCalendar(1, 2, 3, 4, 5, 6, 7, 8);

        assertEquals(7, mEpgCalendar.getLtoSign() );
    }

    /*
     * UnitTest_getLtoOffset_1
     */

    @Test
    public void UnitTest_getLtoOffset_1() {
        RadioManager.EpgCalendar mEpgCalendar =
                new RadioManager.EpgCalendar(1, 2, 3, 4, 5, 6, 7, 8);

        assertEquals(8, mEpgCalendar.getLtoOffset() );
    }

    /*
     * UnitTest_describeContents_1
     */

    @Test
    public void UnitTest_describeContents_1() {
        RadioManager.EpgCalendar mEpgCalendar =
                new RadioManager.EpgCalendar(1, 2, 3, 4, 5, 6, 7, 8);

        assertEquals(0, mEpgCalendar.describeContents() );
    }

    public RadioManager.EpgCalendar Prepare_EpgCalendar() {

        int year = 0;
        int month = 0;
        int dayOfMonth = 0;
        int hourOfDay = 0;
        int minute = 0;
        int second = 0;
        int ltoSign = 0;
        int ltoOffset = 0;

        return new RadioManager.EpgCalendar(year, month, dayOfMonth, hourOfDay, minute, second, ltoSign, ltoOffset);
//        return new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 50, radioMetadata, null);
    }

    /*
     * UnitTest_equals_127
     */

    @Test
    public void UnitTest_equals_127() {
        RadioManager.EpgCalendar mEpgCalendar =
                new RadioManager.EpgCalendar(1, 2, 3, 4, 5, 6, 7, 8);
        RadioManager.EpgCalendar epgCalendar =
                new RadioManager.EpgCalendar(1, 2, 3, 4, 5, 6, 7, 8);

        assertEquals(true, mEpgCalendar.equals(epgCalendar) );
    }

    /*
     * UnitTest_equals_129
     */

    @Test
    public void UnitTest_equals_129() {
        RadioManager.EpgCalendar mEpgCalendar =
                new RadioManager.EpgCalendar(1, 2, 3, 4, 5, 6, 7, 8);
        Object obj = null;

        assertEquals(false, mEpgCalendar.equals(obj) );
    }

    /*
     * UnitTest_equals_130
     */

    @Test
    public void UnitTest_equals_130() {
        RadioManager.EpgCalendar mEpgCalendar =
                new RadioManager.EpgCalendar(1, 2, 3, 4, 5, 6, 7, 8);
        IRadioServiceStub iRadioServiceStub = new IRadioServiceStub();

        assertEquals(false, mEpgCalendar.equals(iRadioServiceStub) );
    }

    /*
     * UnitTest_equals_131
     */

    @Test
    public void UnitTest_equals_131() {
        RadioManager.EpgCalendar mEpgCalendar =
                new RadioManager.EpgCalendar(1, 2, 3, 4, 5, 6, 7, 8);
        RadioManager.EpgCalendar epgCalendar =
                new RadioManager.EpgCalendar(2, 2, 3, 4, 5, 6, 7, 8);

        assertEquals(false, mEpgCalendar.equals(epgCalendar) );
    }

    /*
     * UnitTest_equals_132
     */

    @Test
    public void UnitTest_equals_132() {
        RadioManager.EpgCalendar mEpgCalendar =
                new RadioManager.EpgCalendar(1, 2, 3, 4, 5, 6, 7, 8);
        RadioManager.EpgCalendar epgCalendar =
                new RadioManager.EpgCalendar(1, 3, 3, 4, 5, 6, 7, 8);

        assertEquals(false, mEpgCalendar.equals(epgCalendar) );
    }

    /*
     * UnitTest_equals_133
     */

    @Test
    public void UnitTest_equals_133() {
        RadioManager.EpgCalendar mEpgCalendar =
                new RadioManager.EpgCalendar(1, 2, 3, 4, 5, 6, 7, 8);
        RadioManager.EpgCalendar epgCalendar =
                new RadioManager.EpgCalendar(1, 2, 4, 4, 5, 6, 7, 8);

        assertEquals(false, mEpgCalendar.equals(epgCalendar) );
    }

    /*
     * UnitTest_equals_134
     */

    @Test
    public void UnitTest_equals_134() {
        RadioManager.EpgCalendar mEpgCalendar =
                new RadioManager.EpgCalendar(1, 2, 3, 4, 5, 6, 7, 8);
        RadioManager.EpgCalendar epgCalendar =
                new RadioManager.EpgCalendar(1, 2, 3, 5, 5, 6, 7, 8);

        assertEquals(false, mEpgCalendar.equals(epgCalendar) );
    }

    /*
     * UnitTest_equals_135
     */

    @Test
    public void UnitTest_equals_135() {
        RadioManager.EpgCalendar mEpgCalendar =
                new RadioManager.EpgCalendar(1, 2, 3, 4, 5, 6, 7, 8);
        RadioManager.EpgCalendar epgCalendar =
                new RadioManager.EpgCalendar(1, 2, 3, 4, 6, 6, 7, 8);

        assertEquals(false, mEpgCalendar.equals(epgCalendar) );
    }

    /*
     * UnitTest_equals_136
     */

    @Test
    public void UnitTest_equals_136() {
        RadioManager.EpgCalendar mEpgCalendar =
                new RadioManager.EpgCalendar(1, 2, 3, 4, 5, 6, 7, 8);
        RadioManager.EpgCalendar epgCalendar =
                new RadioManager.EpgCalendar(1, 2, 3, 4, 5, 7, 7, 8);

        assertEquals(false, mEpgCalendar.equals(epgCalendar) );
    }

    /*
     * UnitTest_equals_137
     */

    @Test
    public void UnitTest_equals_137() {
        RadioManager.EpgCalendar mEpgCalendar =
                new RadioManager.EpgCalendar(1, 2, 3, 4, 5, 6, 7, 8);
        RadioManager.EpgCalendar epgCalendar =
                new RadioManager.EpgCalendar(1, 2, 3, 4, 5, 6, 8, 8);

        assertEquals(false, mEpgCalendar.equals(epgCalendar) );
    }

    /*
     * UnitTest_equals_138
     */

    @Test
    public void UnitTest_equals_138() {
        RadioManager.EpgCalendar mEpgCalendar =
                new RadioManager.EpgCalendar(1, 2, 3, 4, 5, 6, 7, 8);
        RadioManager.EpgCalendar epgCalendar =
                new RadioManager.EpgCalendar(1, 2, 3, 4, 5, 6, 7, 9);

        assertEquals(false, mEpgCalendar.equals(epgCalendar) );
    }

    /*
     * UnitTest_epgCalendar_createFromParcel_1
     */

    @Test
    public void UnitTest_epgCalendar_createFromParcel_1() {                 // ジャンルコード<BR>Genre Code

        Parcel parcel = Parcel.obtain();
        RadioManager.EpgCalendar epgCalendar = RadioManager.EpgCalendar.CREATOR.createFromParcel(parcel);

        assertEquals(true, epgCalendar instanceof RadioManager.EpgCalendar);
    }

    /*
     * UnitTest_epgCalendar_createFromParcel_1
     */

    @Test
    public void UnitTest_epgCalendar_newArray_1() {

        RadioManager.EpgCalendar[] epgCalendar = RadioManager.EpgCalendar.CREATOR.newArray(5);

        assertEquals(5, epgCalendar.length);
    }

}
