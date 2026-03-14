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
import android.util.Log;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@RunWith(RobolectricTestRunner.class )
@Config(sdk = 27)
@PowerMockIgnore({ "org.mockito.*", "org.powermock.*", "org.robolectric.*", "android.os.*" })
public class RadioManager_TunerUseStatus_UnitTest {

    int mBand = 1;
    int mTuner = 2;
    int mStatus = 3;

    /*
     * UnitTest_TunerUseStatus_1
     */

    @Test
    public void UnitTest_TunerUseStatus_1() throws Exception {
        Parcel in = Parcel.obtain();
        in.writeInt(1);

        Class<?>[] param = new Class[]{Parcel.class};
        Constructor<?> constructor = RadioManager.TunerUseStatus.class.getDeclaredConstructor(param);
        constructor.setAccessible(true);
        constructor.newInstance(in);
    }

    /*
     * UnitTest_toString_1
     */

    @Test
    public void UnitTest_toString_1() {
        RadioManager.TunerUseStatus tunerUseStatus = Prepare_TunerUseStatusCalendar();
        String check = "TunerUseStatus"
                + "[mBand=" + mBand
                + ", mTuner=" + mTuner
                + ", mStatus=" + mStatus
                + "]";
        assertEquals(check, tunerUseStatus.toString() );
    }

    /*
     * UnitTest_hashCode_1
     */

    @Test
    public void UnitTest_hashCode_1() {
        RadioManager.TunerUseStatus tunerUseStatus = Prepare_TunerUseStatusCalendar();
        assertEquals(Objects.hash(mBand, mTuner, mStatus), tunerUseStatus.hashCode() );
    }

    /*
     * UnitTest_writeToParcel_1
     */

    @Test
    public void UnitTest_writeToParcel_1() {
        Parcel parcel = Parcel.obtain();
        RadioManager.TunerUseStatus tunerUseStatus = Prepare_TunerUseStatusCalendar();
        tunerUseStatus.writeToParcel(parcel, 1);
    }

    /*
     * UnitTest_getBand_1
     */

    @Test
    public void UnitTest_getBand_1() {
        RadioManager.TunerUseStatus tunerUseStatus = Prepare_TunerUseStatusCalendar();
        assertEquals(mBand, tunerUseStatus.getBand() );
    }

    /*
     * UnitTest_getTuner_1
     */

    @Test
    public void UnitTest_getTuner_1() {
        RadioManager.TunerUseStatus tunerUseStatus = Prepare_TunerUseStatusCalendar();
        assertEquals(mTuner, tunerUseStatus.getTuner() );
    }

    /*
     * UnitTest_getStatus_1
     */

    @Test
    public void UnitTest_getStatus_1() {
        RadioManager.TunerUseStatus tunerUseStatus = Prepare_TunerUseStatusCalendar();
        assertEquals(mStatus, tunerUseStatus.getStatus() );
    }

    /*
     * UnitTest_createFromParcel_1
     */

    @Test
    public void UnitTest_createFromParcel_1() {
        Parcel in = Parcel.obtain();
        RadioManager.TunerUseStatus tunerUseStatus = RadioManager.TunerUseStatus.CREATOR.createFromParcel(in);
        assertEquals(true, tunerUseStatus instanceof RadioManager.TunerUseStatus);
    }

    /*
     * UnitTest_newArray_1
     */

    @Test
    public void UnitTest_newArray_1() {
        RadioManager.TunerUseStatus[] tunerUseStatus = RadioManager.TunerUseStatus.CREATOR.newArray(5);
        assertEquals(5, tunerUseStatus.length);
    }

    /*
     * UnitTest_equals_145
     */

    @Test
    public void UnitTest_equals_145() {
        RadioManager.TunerUseStatus tunerUseStatus = Prepare_TunerUseStatusCalendar();

        int band = 1;
        int tuner = 2;
        int status = 3;
        RadioManager.TunerUseStatus tunerUseStatus_check = new RadioManager.TunerUseStatus(band, tuner, status);
        assertEquals(true, tunerUseStatus.equals(tunerUseStatus_check) );
    }

    /*
     * UnitTest_equals_146
     */

    @Test
    public void UnitTest_equals_146() {
        RadioManager.TunerUseStatus tunerUseStatus = Prepare_TunerUseStatusCalendar();
        assertEquals(true, tunerUseStatus.equals(tunerUseStatus) );
    }

    /*
     * UnitTest_equals_147
     */

    @Test
    public void UnitTest_equals_147() {
        RadioManager.TunerUseStatus tunerUseStatus = Prepare_TunerUseStatusCalendar();
        assertEquals(false, tunerUseStatus.equals(null) );
    }

    /*
     * UnitTest_equals_148
     */

    @Test
    public void UnitTest_equals_148() {
        RadioManager.TunerUseStatus tunerUseStatus = Prepare_TunerUseStatusCalendar();
        RadioManager.ServiceId serviceId = new RadioManager.ServiceId
                (RadioStandard.BAND_FM_HD, 0, 0, 87500, ProgramSelector.IDENTIFIER_TYPE_HD_STATION_ID_EXT);
        assertEquals(false, tunerUseStatus.equals(serviceId) );
    }

    /*
     * UnitTest_equals_149
     */

    @Test
    public void UnitTest_equals_149() {
        RadioManager.TunerUseStatus tunerUseStatus = Prepare_TunerUseStatusCalendar();

        int band = 2;
        int tuner = 2;
        int status = 3;
        RadioManager.TunerUseStatus tunerUseStatus_check = new RadioManager.TunerUseStatus(band, tuner, status);
        assertEquals(false, tunerUseStatus.equals(tunerUseStatus_check) );
    }

    /*
     * UnitTest_equals_150
     */

    @Test
    public void UnitTest_equals_150() {
        RadioManager.TunerUseStatus tunerUseStatus = Prepare_TunerUseStatusCalendar();

        int band = 1;
        int tuner = 3;
        int status = 3;
        RadioManager.TunerUseStatus tunerUseStatus_check = new RadioManager.TunerUseStatus(band, tuner, status);
        assertEquals(false, tunerUseStatus.equals(tunerUseStatus_check) );
    }

    /*
     * UnitTest_equals_151
     */

    @Test
    public void UnitTest_equals_151() {
        RadioManager.TunerUseStatus tunerUseStatus = Prepare_TunerUseStatusCalendar();

        int band = 1;
        int tuner = 2;
        int status = 4;
        RadioManager.TunerUseStatus tunerUseStatus_check = new RadioManager.TunerUseStatus(band, tuner, status);
        assertEquals(false, tunerUseStatus.equals(tunerUseStatus_check) );
    }

    public RadioManager.TunerUseStatus Prepare_TunerUseStatusCalendar(){
        return new RadioManager.TunerUseStatus(mBand,mTuner,mStatus);
    }

}
