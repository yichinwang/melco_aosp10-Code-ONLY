package com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Executor;
import android.content.ComponentName;
import android.content.Context;
import android.content.ServiceConnection;
import android.os.Handler;
import android.os.IBinder;
import android.os.RemoteException;
import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog.LogConstId;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog.RadioCyclicLog;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclic;
import com.test.IBinderStub;
import com.test.TestUtils;

@RunWith(RobolectricTestRunner.class )
@PrepareForTest(LogdogCyclic.class)
@Config(sdk = 27)
@PowerMockIgnore({ "org.mockito.*", "org.powermock.*", "org.robolectric.*", "android.os.*" })
public class CyclicLogTunerCallbackAdapter_UnitTest {

    /*
     * UnitTest_close_1
     */
    @Test
    public void UnitTest_close_1() throws Exception {
        boolean result = true;
        set_enable_log_cyclic(true);
        try {
            CyclicLogTunerCallbackAdapter.close();
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_getCurrentProgramInfo_1
     */
    @Test
    public void UnitTest_getCurrentProgramInfo_1() throws Exception {
        boolean result = true;
        set_enable_log_cyclic(true);
        try {
            CyclicLogTunerCallbackAdapter.getCurrentProgramInfo();
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_isAntennaConnected_1
     */
    @Test
    public void UnitTest_isAntennaConnected_1() throws Exception {
        boolean result = true;
        set_enable_log_cyclic(true);
        try {
            CyclicLogTunerCallbackAdapter.isAntennaConnected();
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_onError_1
     */
    @Test
    public void UnitTest_onError_1() throws Exception {
        boolean result = true;
        final int ERROR_STATUS = 0;
        try {
            CyclicLogTunerCallbackAdapter.onError(ERROR_STATUS);
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_onCurrentProgramInfoChanged_1
     */
    @Test
    public void UnitTest_onCurrentProgramInfoChanged_1() throws Exception {
        boolean result = true;
        set_enable_log_cyclic(true);
        RadioManager.ProgramInfo programInfo = TestUtils.getSampleProgramInfo();
        try {
            CyclicLogTunerCallbackAdapter.onCurrentProgramInfoChanged(programInfo);
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_onCurrentProgramInfoChanged_2
     */
    @Test
    public void UnitTest_onCurrentProgramInfoChanged_2() throws Exception {
        boolean result = true;
        set_enable_log_cyclic(false);
        RadioManager.ProgramInfo programInfo = TestUtils.getSampleProgramInfo();
        try {
            CyclicLogTunerCallbackAdapter.onCurrentProgramInfoChanged(programInfo);
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_onAntennaStateChange_1
     */
    @Test
    public void UnitTest_onAntennaStateChange_1() throws Exception {
        boolean result = true;
        final boolean antenna_state = true;
        set_enable_log_cyclic(true);
        try {
            CyclicLogTunerCallbackAdapter.onAntennaStateChange(antenna_state);
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_onAntennaStateChange_1
     */
    @Test
    public void UnitTest_onStationListUpdated_1() throws Exception {
        boolean result = true;
        set_enable_log_cyclic(true);
        try {
            CyclicLogTunerCallbackAdapter.onStationListUpdated();
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_onStationListUpdatedItem_1
     */
    @Test
    public void UnitTest_onStationListUpdatedItem_1() throws Exception {
        boolean result = true;
        set_enable_log_cyclic(true);
        List<RadioManager.ProgramInfo> list = new ArrayList<RadioManager.ProgramInfo>();
        RadioManager.ProgramInfo programInfo = TestUtils.getSampleProgramInfo();
        list.add(programInfo);
        try {
            CyclicLogTunerCallbackAdapter.onStationListUpdatedItem(list);
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_onStationListUpdatedItem_2
     */
    @Test
    public void UnitTest_onStationListUpdatedItem_2() throws Exception {
        boolean result = true;
        set_enable_log_cyclic(false);
        List<RadioManager.ProgramInfo> list = new ArrayList<RadioManager.ProgramInfo>();
        RadioManager.ProgramInfo programInfo = TestUtils.getSampleProgramInfo();
        list.add(programInfo);
        try {
            CyclicLogTunerCallbackAdapter.onStationListUpdatedItem(list);
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_onStationListNoReceived_1
     */
    @Test
    public void UnitTest_onStationListNoReceived_1() throws Exception {
        boolean result = true;
        set_enable_log_cyclic(true);
        try {
            CyclicLogTunerCallbackAdapter.onStationListNoReceived();
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_onServiceChanged_1
     */
    @Test
    public void UnitTest_onServiceChanged_1() throws Exception {
        boolean result = true;
        set_enable_log_cyclic(true);
        RadioManager.ProgramInfo programInfo = TestUtils.getSampleProgramInfo();
        try {
            CyclicLogTunerCallbackAdapter.onServiceChanged(programInfo);
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_onServiceChanged_2
     */
    @Test
    public void UnitTest_onServiceChanged_2() throws Exception {
        boolean result = true;
        set_enable_log_cyclic(false);
        RadioManager.ProgramInfo programInfo = TestUtils.getSampleProgramInfo();
        try {
            CyclicLogTunerCallbackAdapter.onServiceChanged(programInfo);
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_onScanProgress_1
     */
    @Test
    public void UnitTest_onScanProgress_1() throws Exception {
        boolean result = true;
        set_enable_log_cyclic(true);
        final int programInfo = 0;
        try {
            CyclicLogTunerCallbackAdapter.onScanProgress(programInfo);
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_onTunerStateChanged_1
     */
    @Test
    public void UnitTest_onTunerStateChanged_1() throws Exception {
        boolean result = true;
        set_enable_log_cyclic(true);
        try {
            CyclicLogTunerCallbackAdapter.onTunerStateChanged(RadioManager.TUNER_STATUS_SCAN);
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_onFailedServiceChanged_1
     */
    @Test
    public void UnitTest_onFailedServiceChanged_1() throws Exception {
        boolean result = true;
        set_enable_log_cyclic(true);
        try {
            CyclicLogTunerCallbackAdapter.onFailedServiceChanged();
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_onCurrentEpgChanged_1
     */
    @Test
    public void UnitTest_onCurrentEpgChanged_1() throws Exception {
        boolean result = true;
        set_enable_log_cyclic(true);
        List<RadioManager.EpgInfo> fwEpgs = new ArrayList<RadioManager.EpgInfo>();


        final RadioManager.EpgCalendar START_TIME =     // 開始時刻<BR>Start Time
                new RadioManager.EpgCalendar(1, 2, 3, 4, 5, 6, 7, 8);

        final RadioManager.EpgCalendar END_TIME =       // 終了時刻<BR>End Time
                new RadioManager.EpgCalendar(2, 3, 4, 5, 6, 7, 8, 9);
        final String SHORTNAME = "shortName";                       // 簡易番組名<BR>Program Short Name
        final String MEDIUMNAME = "mediumName";                      // 番組名<BR>Program Name
        final String LONGNAME = "longName";                        // 番組名詳細<BR>Program Long Name
        final String DETAIL = "detail";                          // 番組詳細<BR>Program Detail
        final long GENRE = 100;                            // ジャンルコード<BR>Genre Code


        fwEpgs.add(new RadioManager.EpgInfo(START_TIME, END_TIME, SHORTNAME, MEDIUMNAME, LONGNAME, DETAIL, GENRE));
        try {
            CyclicLogTunerCallbackAdapter.onCurrentEpgChanged(fwEpgs);
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    private void set_enable_log_cyclic(boolean enable_log_cyclic) throws Exception {
        Field field = RadioCyclicLog.class.getDeclaredField("ENABLE_LOG_CYCLIC");
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(field, field.getModifiers() & ~Modifier.PRIVATE & ~Modifier.FINAL);
        field.set(null, enable_log_cyclic);
    }

}
