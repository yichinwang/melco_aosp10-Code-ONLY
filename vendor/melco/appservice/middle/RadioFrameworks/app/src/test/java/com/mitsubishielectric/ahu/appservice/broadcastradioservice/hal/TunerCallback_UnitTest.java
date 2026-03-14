package com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal;

import android.hardware.broadcastradio.melco.V1_0.*;

import com.ParcelTest.ShadowParcelService;
import com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.proxy.logdog.CyclicLogTunerCallback;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.ITunerCallback;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.ProgramSelector;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioStandard;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.StationList;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog.LogUtil;
import com.test.TestUtils;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.util.ArrayList;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.*;
import static org.powermock.api.mockito.PowerMockito.mock;

@RunWith(RobolectricTestRunner.class)
@PrepareForTest({Convert.class, StationList.Chunk.class, LogUtil.HwLog.class, CyclicLogTunerCallback.class})
@PowerMockIgnore({ "org.mockito.*", "org.powermock.*", "org.robolectric.*", "android.os.*" })
@Config(sdk = 27, shadows = {ShadowParcelService.class})

public class TunerCallback_UnitTest {

    @Rule
    public PowerMockRule rule = new PowerMockRule();

    @Before
    public void setup() {

        PowerMockito.mockStatic(Convert.class);
        PowerMockito.spy(CyclicLogTunerCallback.class);
        PowerMockito.spy(LogUtil.HwLog.class);
    }

    ITunerCallback mTunerCallbackAdapter = new ITunerCallbackStub();
    TunerCallback mTunerCallback = new TunerCallback(mTunerCallbackAdapter);

    /*
     * UnitTest_TunerCallback_1
     */

    @Test
    public void UnitTest_TunerCallback_1() throws Exception {

        Field field = TunerCallback.class.getDeclaredField("mClientCb");
        field.setAccessible(true);
        assertEquals(mTunerCallbackAdapter, field.get(mTunerCallback));
    }

    /*
     * UnitTest_dispatch_1
     */

    @Test
    public void UnitTest_dispatch_1() throws Exception {

        PowerMockito.doNothing().when(CyclicLogTunerCallback.class, "onAntennaStateChange", any(boolean.class));
        TunerCallback.dispatch(() -> mTunerCallback.onAntennaStateChange(true));
    }

    /*
     * UnitTest_dispatch_2
     */

//    @Test
//    public void UnitTest_dispatch_2() throws Exception {
//
//        PowerMockito.doNothing().when(CyclicLogTunerCallback.class, "onAntennaStateChange", any(boolean.class));
//        TunerCallback.dispatch(() -> mTunerCallback.onA);
//    }

    /*
     * UnitTest_onTuneFailed_1
     */

    @Test
    public void UnitTest_onTuneFailed_1() throws Exception {

        PowerMockito.doNothing().when(CyclicLogTunerCallback.class, "onTuneFailed", anyInt(),any());
        t_MeProgramSelector t_meProgramSelector = new t_MeProgramSelector();

        mTunerCallback.onTuneFailed(0, t_meProgramSelector);
    }

    /*
     * UnitTest_onCurrentProgramInfoChanged_1
     */

    @Test
    public void UnitTest_onCurrentProgramInfoChanged_1() throws Exception {

        t_MeProgramInfo t_meProgramSelector = new t_MeProgramInfo();
        RadioManager.ProgramInfo programInfo = TestUtils.getSampleProgramInfo();

        PowerMockito.when(Convert.programInfoFromHal(t_meProgramSelector)).thenReturn(programInfo);
        PowerMockito.doNothing().when(CyclicLogTunerCallback.class, "onCurrentProgramInfoChanged", any());
        PowerMockito.doNothing().when(LogUtil.HwLog.class, "e", anyInt(),any(String.class));

        mTunerCallback.onCurrentProgramInfoChanged(t_meProgramSelector);
    }

    /*
     * UnitTest_onProgramListUpdated_1
     */

    @Test
    public void UnitTest_onProgramListUpdated_1() throws Exception {

        t_MeProgramListChunk t_meProgramListChunk = new t_MeProgramListChunk();
        StationList.Chunk cnvChnuk = mock(StationList.Chunk.class);

        PowerMockito.doNothing().when(CyclicLogTunerCallback.class, "onProgramListUpdated", any());
        PowerMockito.doNothing().when(LogUtil.HwLog.class, "e", anyInt(),any(String.class));
        Mockito.when(Convert.stationListChunkFromHal(t_meProgramListChunk)).thenReturn(cnvChnuk);
        Mockito.when((cnvChnuk.isChangedListSize())).thenReturn(true);

        mTunerCallback.onProgramListUpdated(t_meProgramListChunk);
    }

    /*
     * UnitTest_onProgramListUpdated_2
     */

    @Test
    public void UnitTest_onProgramListUpdated_2() throws Exception {

        t_MeProgramListChunk t_meProgramListChunk = new t_MeProgramListChunk();
        StationList.Chunk cnvChnuk = mock(StationList.Chunk.class);
        PowerMockito.doNothing().when(CyclicLogTunerCallback.class, "onProgramListUpdated", any());
        PowerMockito.doNothing().when(LogUtil.HwLog.class, "e", anyInt(),any(String.class));

        Mockito.when(Convert.stationListChunkFromHal(t_meProgramListChunk)).thenReturn(cnvChnuk);
        Mockito.when((cnvChnuk.isChangedListItem())).thenReturn(true);

        mTunerCallback.onProgramListUpdated(t_meProgramListChunk);
    }

    /*
     * UnitTest_onProgramListUpdated_3
     */
    @Test
    public void UnitTest_onProgramListUpdated_3() throws Exception {

        t_MeProgramListChunk t_meProgramListChunk = new t_MeProgramListChunk();
        StationList.Chunk cnvChnuk = mock(StationList.Chunk.class);
        PowerMockito.doNothing().when(CyclicLogTunerCallback.class, "onProgramListUpdated", any());
        Mockito.when(Convert.stationListChunkFromHal(t_meProgramListChunk)).thenReturn(cnvChnuk);
        Mockito.when((cnvChnuk.isChangedListItem())).thenReturn(false);
        Mockito.when((cnvChnuk.isChangedListSize())).thenReturn(false);

        mTunerCallback.onProgramListUpdated(t_meProgramListChunk);
    }

    /*
     * UnitTest_onAntennaStateChange_1
     */
    @Test
    public void UnitTest_onAntennaStateChange_1() throws Exception {

        PowerMockito.doNothing().when(CyclicLogTunerCallback.class, "onAntennaStateChange", any(boolean.class));
        mTunerCallback.onAntennaStateChange(true);
    }

    /*
     * UnitTest_onScanProgress_1
     */
    @Test
    public void UnitTest_onScanProgress_1() throws Exception {

        PowerMockito.doNothing().when(CyclicLogTunerCallback.class, "onScanProgress", anyInt());
        mTunerCallback.onScanProgress(50);
    }

    /*
     * UnitTest_onTunerStateChanged_1
     */
    @Test
    public void UnitTest_onTunerStateChanged_1() throws Exception {

        PowerMockito.doNothing().when(CyclicLogTunerCallback.class, "onTunerStateChanged", any(byte.class));
        mTunerCallback.onTunerStateChanged(e_MeTunerState.E_ME_TUNER_STATE_SEEK);
    }

    /*
     * UnitTest_onTunerStateChanged_2
     */
    @Test
    public void UnitTest_onTunerStateChanged_2() throws Exception {

        PowerMockito.doNothing().when(CyclicLogTunerCallback.class, "onTunerStateChanged", any(byte.class));
        mTunerCallback.onTunerStateChanged(e_MeTunerState.E_ME_TUNER_NOAF);
    }

    /*
     * UnitTest_onAfSwitch_1
     */
    @Test
    public void UnitTest_onAfSwitch_1() throws Exception {

        t_MeProgramInfo t_meProgramInfo = new t_MeProgramInfo();
        RadioManager.ProgramInfo programInfo = TestUtils.getSampleProgramInfo();
        PowerMockito.when(Convert.programInfoFromHal(t_meProgramInfo)).thenReturn(programInfo);
        PowerMockito.doNothing().when(CyclicLogTunerCallback.class, "onAfSwitch", any());
        mTunerCallback.onAfSwitch(t_meProgramInfo);
    }

    /*
     * UnitTest_onError_1
     */
    @Test
    public void UnitTest_onError_1() throws Exception {

        final int ERROR_NO = 1;
        mTunerCallback.onError(ERROR_NO);
    }

    /*
     * UnitTest_onCurrentEpgChanged_1
     */
    @Test
    public void UnitTest_onCurrentEpgChanged_1() throws Exception {

        t_MeProgramSelector t_meProgramInfo = new t_MeProgramSelector();
        ArrayList<t_MeEpgInfo> epgs = new ArrayList<t_MeEpgInfo>();
        t_MeEpgInfo t_meEpgInfo = new t_MeEpgInfo();
        epgs.add(t_meEpgInfo);
        RadioManager.ServiceId serviceId = new RadioManager.ServiceId(RadioStandard.BAND_FM, 0, 87500, 0, 1);
        ProgramSelector selector = ProgramSelector.createServiceIdSelector(serviceId);
        PowerMockito.when(Convert.programSelectorFromHal(t_meProgramInfo)).thenReturn(selector);
        PowerMockito.doNothing().when(CyclicLogTunerCallback.class, "onAfSwitch", any());
        mTunerCallback.onCurrentEpgChanged(t_meProgramInfo, epgs);
    }

}