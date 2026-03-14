package com.mitsubishielectric.ahu.appservice.lib.hardware.radio;

import static org.junit.Assert.*;

import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.*;
import org.mockito.Mock;
import org.mockito.Mockito;

import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.*;

import android.Manifest;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.provider.MediaStore.Audio.Radio;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;

public class RadioCommon_UnitTest {

    /*
     * UnitTest_RadioCommon_1
     */

    @Test
    public void UnitTest_RadioCommon_1() throws Exception {

        Class<?> asClass = Class.forName("com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioCommon");
        Constructor<?> constructor = asClass.getDeclaredConstructor();
        constructor.setAccessible(true);
        Object object = constructor.newInstance();
        RadioCommon radioCommon = (RadioCommon)object;

        assertEquals(true, radioCommon instanceof RadioCommon);
    }


    /*
     * UnitTest_checkStatus_1
     */

    @Test
    public void UnitTest_checkStatus_1() {
      assertEquals(true, RadioCommon.checkStatus(RadioCommon.STATUS_OK));

    }

    /*
     * UnitTest_checkStatus_2
     */

    @Test
    public void UnitTest_checkStatus_2() {
      assertEquals(true, RadioCommon.checkStatus(RadioCommon.STATUS_ERROR));
    }

    /*
     * UnitTest_checkStatus_3
     */

    @Test
    public void UnitTest_checkStatus_3() {
      assertEquals(true, RadioCommon.checkStatus(RadioCommon.STATUS_PERMISSION_DENIED));
    }

    /*
     * UnitTest_checkStatus_4
     */

    @Test
    public void UnitTest_checkStatus_4() {
      assertEquals(true, RadioCommon.checkStatus(RadioCommon.STATUS_NO_INIT));
    }

    /*
     * UnitTest_checkStatus_5
     */

    @Test
    public void UnitTest_checkStatus_5() {
      assertEquals(true, RadioCommon.checkStatus(RadioCommon.STATUS_BAD_VALUE));
    }

    /*
     * UnitTest_checkStatus_6
     */

    @Test
    public void UnitTest_checkStatus_6() {
      assertEquals(true, RadioCommon.checkStatus(RadioCommon.STATUS_DEAD_OBJECT));
    }

    /*
     * UnitTest_checkStatus_7
     */

    @Test
    public void UnitTest_checkStatus_7() {
      assertEquals(true, RadioCommon.checkStatus(RadioCommon.STATUS_INVALID_OPERATION));
    }

    /*
     * UnitTest_checkStatus_8
     */

    @Test
    public void UnitTest_checkStatus_8() {
      assertEquals(true, RadioCommon.checkStatus(RadioCommon.STATUS_TIMED_OUT));
    }

    /*
     * UnitTest_checkStatus_9
     */

    @Test
    public void UnitTest_checkStatus_9() {
      assertEquals(true, RadioCommon.checkStatus(RadioCommon.STATUS_UNSUPPORTED));
    }

    /*
     * UnitTest_checkStatus_10
     */

    @Test
    public void UnitTest_checkStatus_10() {
      assertEquals(false, RadioCommon.checkStatus(1));// 不正な値
    }

    /*
     * UnitTest_checkTunerType_1
     */

    @Test
    public void UnitTest_checkTunerType_1() {
      assertEquals(true, RadioCommon.checkTunerType(RadioCommon.TUNER_TYPE_MAIN));
    }

    /*
     * UnitTest_checkTunerType_2
     */

    @Test
    public void UnitTest_checkTunerType_2() {
      assertEquals(true, RadioCommon.checkTunerType(RadioCommon.TUNER_TYPE_SUB));
    }

    /*
     * UnitTest_checkTunerType_3
     */

    @Test
    public void UnitTest_checkTunerType_3() {
      assertEquals(true, RadioCommon.checkTunerType(RadioCommon.TUNER_TYPE_PHASEDIVER));
    }

    /*
     * UnitTest_checkTunerType_4
     */

    @Test
    public void UnitTest_checkTunerType_4() {
      assertEquals(false, RadioCommon.checkTunerType(3));// 不正な値
    }

    /*
     * UnitTest_checkAntennaType_1
     */

    @Test
    public void UnitTest_checkAntennaType_1() {
      assertEquals(true, RadioCommon.checkAntennaType(RadioCommon.ANTENNA_TYPE_MAIN));
    }

    /*
     * UnitTest_checkAntennaType_2
     */

    @Test
    public void UnitTest_checkAntennaType_2() {
      assertEquals(true, RadioCommon.checkAntennaType(RadioCommon.ANTENNA_TYPE_SUB));
    }

    /*
     * UnitTest_checkAntennaType_3
     */

    @Test
    public void UnitTest_checkAntennaType_3() {
      assertEquals(true, RadioCommon.checkAntennaType(RadioCommon.ANTENNA_TYPE_PHASEDIVER));
    }

    /*
     * UnitTest_checkAntennaType_4
     */
    @Test
    public void UnitTest_checkAntennaType_4() {
      assertEquals(false, RadioCommon.checkAntennaType(3));// 不正な値
    }

    /*
     * UnitTest_checkAntennaStatus_1
     */

    @Test
    public void UnitTest_checkAntennaStatus_1() {
      assertEquals(true, RadioCommon.checkAntennaStatus(RadioCommon.ANTENNA_STATUS_NOMAL));
    }

    /*
     * UnitTest_checkAntennaStatus_2
     */

    @Test
    public void UnitTest_checkAntennaStatus_2() {
      assertEquals(true, RadioCommon.checkAntennaStatus(RadioCommon.ANTENNA_STATUS_OPEN));
    }

    /*
     * UnitTest_checkAntennaStatus_3
     */

     @Test
     public void UnitTest_checkAntennaStatus_3() {
       assertEquals(true, RadioCommon.checkAntennaStatus(RadioCommon.ANTENNA_STATUS_SHORT_GROUND));
      }

    /*
     * UnitTest_checkAntennaStatus_4
     */

     @Test
     public void UnitTest_checkAntennaStatus_4() {
       assertEquals(true, RadioCommon.checkAntennaStatus(RadioCommon.ANTENNA_STATUS_SHORT_BATTERY));
    }

    /*
     * UnitTest_checkAntennaStatus_5
     */

    @Test
    public void UnitTest_checkAntennaStatus_5() {
      assertEquals(false, RadioCommon.checkAntennaStatus(4));// 不正な値
    }

    /*
     * UnitTest_checkDirection_1
     */

    @Test
    public void UnitTest_checkDirection_1() {
      assertEquals(true, RadioCommon.checkDirection(RadioCommon.DIRECTION_UP));
    }

    /*
     * UnitTest_checkDirection_2
     */

    @Test
    public void UnitTest_checkDirection_2() {
      assertEquals(true, RadioCommon.checkDirection(RadioCommon.DIRECTION_DOWN));
    }

    /*
     * UnitTest_checkDirection_3
     */

    @Test
    public void UnitTest_checkDirection_3() {
      assertEquals(false, RadioCommon.checkDirection(3));// 不正な値
    }

    /*
     * UnitTest_checkTunerScanType_1
     */

    @Test
    public void UnitTest_checkTunerScanType_1() {
      assertEquals(true, RadioCommon.checkTunerScanType(RadioCommon.TUNER_SCAN_TYPE_FORETUNER));
    }

    /*
     * UnitTest_checkTunerScanType_2
     */

    @Test
    public void UnitTest_checkTunerScanType_2() {
      assertEquals(true, RadioCommon.checkTunerScanType(RadioCommon.TUNER_SCAN_TYPE_BCAKTUNER));
    }

    /*
     * UnitTest_checkTunerScanType_3
     */

    @Test
    public void UnitTest_checkTunerScanType_3() {
      assertEquals(false, RadioCommon.checkTunerScanType(3));// 不正な値
    }

    /*
     * UnitTest_checkMuteType_1
     */

    @Test
    public void UnitTest_checkMuteType_1() {
      assertEquals(true, RadioCommon.checkMuteType(RadioCommon.MUTE_TYPE_AUDIOMUTE_OFF));
    }

    /*
     * UnitTest_checkMuteType_2
     */

    @Test
    public void UnitTest_checkMuteType_2() {
      assertEquals(true, RadioCommon.checkMuteType(RadioCommon.MUTE_TYPE_AUDIOMUTE_ON));
    }

    /*
     * UnitTest_checkMuteType_3
     */

    @Test
    public void UnitTest_checkMuteType_3() {
      assertEquals(false, RadioCommon.checkMuteType(3));// 不正な値
    }

    /*
     * UnitTest_checkSortOrder_1
     */

    @Test
    public void UnitTest_checkSortOrder_1() {
      assertEquals(true, RadioCommon.checkSortOrder(RadioCommon.SORT_ORDER_ASCENDING));
    }

    /*
     * UnitTest_checkSortOrder_2
     */

    @Test
    public void UnitTest_checkSortOrder_2() {
      assertEquals(true, RadioCommon.checkSortOrder(RadioCommon.SORT_ORDER_DESCENDING));
    }

    /*
     * UnitTest_checkSortOrder_3
     */

    @Test
    public void UnitTest_checkSortOrder_3() {
      assertEquals(false, RadioCommon.checkSortOrder(2));// 不正な値
    }

    /*
     * UnitTest_checkSortMode_1
     */

    @Test
    public void UnitTest_checkSortMode_1() {
      assertEquals(true, RadioCommon.checkSortMode(RadioCommon.SORT_MODE_FREQUENCY));
    }

    /*
     * UnitTest_checkSortMode_2
     */

    @Test
    public void UnitTest_checkSortMode_2() {
      assertEquals(true, RadioCommon.checkSortMode(RadioCommon.SORT_MODE_SERVICENAME));
    }

    /*
     * UnitTest_checkSortMode_3
     */

    @Test
    public void UnitTest_checkSortMode_3() {
      assertEquals(true, RadioCommon.checkSortMode(RadioCommon.SORT_MODE_SERVICEID));
    }

    /*
     * UnitTest_checkSortMode_4
     */

    @Test
    public void UnitTest_checkSortMode_4() {
      assertEquals(true, RadioCommon.checkSortMode(RadioCommon.SORT_MODE_PTYCODE));
    }

    /*
     * UnitTest_checkSortMode_5
     */

    @Test
    public void UnitTest_checkSortMode_5() {
      assertEquals(true, RadioCommon.checkSortMode(RadioCommon.SORT_MODE_FREQUENCYORSIGNALSTRENGTH));
    }

    /*
     * UnitTest_checkSortMode_6
     */

    @Test
    public void UnitTest_checkSortMode_6() {
        assertEquals(false, RadioCommon.checkSortMode(6));//不正な値
    }

    /*
     * UnitTest_checkPhaseDiversityType_1
     */

    @Test
    public void UnitTest_checkPhaseDiversityType_1() {
      assertEquals(true, RadioCommon.checkPhaseDiversityType(RadioCommon.PHASEDIVERSITY_TYPE_ON));
    }

    /*
     * UnitTest_checkPhaseDiversityType_2
     */

    @Test
    public void UnitTest_checkPhaseDiversityType_2() {
      assertEquals(true, RadioCommon.checkPhaseDiversityType(RadioCommon.PHASEDIVERSITY_TYPE_OFF));
    }

    /*
     * UnitTest_checkPhaseDiversityType_3
     */

    @Test
    public void UnitTest_checkPhaseDiversityType_3() {
      assertEquals(true, RadioCommon.checkPhaseDiversityType(RadioCommon.PHASEDIVERSITY_TYPE_AUTO));
    }

    /*
     * UnitTest_checkPhaseDiversityType_4
     */

    @Test
    public void UnitTest_checkPhaseDiversityType_4() {
        assertEquals(false, RadioCommon.checkPhaseDiversityType(RadioCommon.STATUS_BAD_VALUE));//不正な値
    }

}
