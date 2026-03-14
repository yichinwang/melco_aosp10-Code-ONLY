/*
 * @file      ControlsTest.java
 * @brief     SiriusXM testing class file for Controls.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth TS
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.fwinterface;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import android.os.CountDownTimer;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EPhoneCallState;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.ServiceUtil;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclic;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.siriusxm.emma.generated.IAudioPlayerService;
import com.siriusxm.emma.generated.IUserDataService;
import com.siriusxm.emma.generated.NowPlayingInformationType;
import com.siriusxm.emma.generated.PlayableItem;
import com.siriusxm.emma.generated.PlayableItemInfo;
import com.siriusxm.emma.generated.ServiceManager;
import com.siriusxm.emma.generated.ServiceStatus;
import com.siriusxm.emma.generated.Status;
import com.siriusxm.emma.generated.StatusCode;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;

/**
 * @brief Junit Test class for Control
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, Controls.class,
        ServiceUtil.class, LogdogCyclic.class, LogdogCyclicData.class,
        PlayableItemInfo.class,IAudioPlayerService.class})
@PowerMockListener(AnnotationEnabler.class)

/**
 * @brief SiriusXM testing class file for Controls.
 */
public class ControlsTest {

    /**
     * Member variable for keeping the ServiceManager instance
     */
    @Mock
    ServiceManager mServiceManager;

    @Mock
    private ServiceUtil mServiceUtil;

    /**
     * Member variable for keeping the Controls instance
     */
    @InjectMocks
    Controls controls;

    /**
     * CountDownTimer for hard key tuning.
     */
    @Mock
    private CountDownTimer mHardKeyTimer;

    /**
     * CountDownTimer for tune knob tuning.
     */
    @Mock
    private CountDownTimer mTuneKnobTimer;


    /**
     * Variable to store LogUtility instance.
     */
    private LogUtility mLogUtility;

    /**
     * @brief The setup method which will be invoked before all test cases.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        //mLogUtility = Mockito.mock(LogUtility.class);
        //PowerMockito.mockStatic(LogUtility.class);
        /*PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID))
                .thenReturn(mLogUtility);*/
        PowerMockito.mockStatic(ServiceUtil.class);
        PowerMockito.mockStatic(PlayableItemInfo.class);
        PowerMockito.mockStatic(IAudioPlayerService.class);

    }

    /**
     * @brief Method to test tuneToLast.
     */
    @Test
    public void testTuneToLast() throws Exception {
        ServiceManager mServiceManager = mock(ServiceManager.class);
        Field field = controls.getClass().getDeclaredField("mServiceManager");
        field.setAccessible(true);
        when(mServiceManager.getUserDataService(any())).thenReturn(mock(ServiceStatus.class));
        field.set(controls,mServiceManager);
        PowerMockito.mockStatic(ServiceUtil.class);
        IUserDataService userDataService = mock(IUserDataService.class);
        when(ServiceUtil.getUserDataService(any())).thenReturn(userDataService);
        when(ServiceUtil.getUserDataService(mServiceManager).getLastChannel(any())).thenReturn(mock(StatusCode.class));
        PlayableItemInfo playableItemInfo = mock(PlayableItemInfo.class);
        when(playableItemInfo.getLiveChannel(any())).thenReturn(mock(Status.class));
        controls.tuneToLast();
    }

    /**
     * @brief Method to test tuneToDefaultChannel.
     */
    @Test
    public void testTuneToDefaultChannel() throws Exception {
        ServiceManager mServiceManager = mock(ServiceManager.class);
        Field field = controls.getClass().getDeclaredField("mServiceManager");
        field.setAccessible(true);
        when(mServiceManager.getAudioPlayerService(any())).thenReturn(mock(ServiceStatus.class));
        when(mServiceManager.getUserDataService(any())).thenReturn(mock(ServiceStatus.class));
        field.set(controls,mServiceManager);
        PowerMockito.mockStatic(ServiceUtil.class);
        IUserDataService userDataService = mock(IUserDataService.class);
        IAudioPlayerService audioPlayerService = mock(IAudioPlayerService.class);
        when(ServiceUtil.getAudioPlayerService(any())).thenReturn(audioPlayerService);
        when(ServiceUtil.getUserDataService(any())).thenReturn(userDataService);
        when(userDataService.getChannelByChannelNumber(any(),any())).thenReturn(mock(StatusCode.class));
        when(userDataService.getChannelByChannelNumber(any(),any()).isSuccessful()).thenReturn(true);
        when(audioPlayerService.tune(any())).thenReturn(mock(StatusCode.class));
        controls.tuneToDefaultChannel();
        when(userDataService.getChannelByChannelNumber(any(),any()).isSuccessful()).thenReturn(false);
        controls.tuneToDefaultChannel();
    }

    /**
     * @brief Method to test tuneToChannel.
     */
    @Test
    public void testTuneToChannel() throws Exception {
        controls.tuneToChannel(0L,true);
    }

    /**
     * @brief Method to test requestPlayState with default.
     */
    @Test
    public void testRequestPlayStateWithDefault() throws Exception {
        int result = controls.requestPlayState(0, true);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test requestPlayState with play.
     */
    @Test
    public void testRequestPlayStateWithPlay() throws Exception {
        controls.requestPlayState(1,true);
    }

    /**
     * @brief Method to test requestPlayState with pause.
     */
    @Test (expected = NullPointerException.class)
    public void testRequestPlayStateWithPause() throws Exception {
        int result = controls.requestPlayState(2, true);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test requestTimeShift.
     */
    @Test
    public void testRequestTimeShift() throws Exception {
//        int result = controls.requestTimeShift(1);
//        Assert.assertEquals(0, result);
        IAudioPlayerService audioPlayerService = mock(IAudioPlayerService.class);
        PowerMockito.mockStatic(ServiceUtil.class);
        when(mServiceManager.getAudioPlayerService(any())).thenReturn(mock(ServiceStatus.class));
        when(ServiceUtil.getAudioPlayerService(any())).thenReturn(audioPlayerService);
        controls.requestTimeShift(1);
        controls.requestTimeShift(2);
        controls.requestTimeShift(3);
        controls.requestTimeShift(4);
    }

    /**
     * @brief Method to test setAutoPlayEnabled.
     */
    @Test
    public void testSetAutoPlayEnabled() throws Exception {
        when(ServiceUtil.getAudioPlayerService(any())).thenReturn(mock(IAudioPlayerService.class));
        controls.setAutoPlayEnabled(true);
    }

    /**
     * @brief Method to test stopPlay.
     */
    @Test
    public void testStopPlay() throws Exception {
        ServiceManager mServiceManager = mock(ServiceManager.class);
        Field field = controls.getClass().getDeclaredField("mServiceManager");
        field.setAccessible(true);
        when(mServiceManager.getAudioPlayerService(any())).thenReturn(mock(ServiceStatus.class));
        field.set(controls,mServiceManager);
        PowerMockito.mockStatic(ServiceUtil.class);
        PowerMockito.mockStatic(IAudioPlayerService.class);
        when(ServiceUtil.getAudioPlayerService(any())).thenReturn(Mockito.mock(IAudioPlayerService.class));
        IAudioPlayerService audioPlayerService = mock(IAudioPlayerService.class);
        when(audioPlayerService.stopPlay()).thenReturn(mock(StatusCode.class));
        controls.stopPlay();
    }

    /**
     * @brief Method to test hardKeyTuneChannel.
     */
    @Test
    public void testHardKeyTuneChannel() throws Exception {
        ServiceManager mServiceManager = mock(ServiceManager.class);
        Field field = controls.getClass().getDeclaredField("mServiceManager");
        field.setAccessible(true);
        when(mServiceManager.getUserDataService(any())).thenReturn(mock(ServiceStatus.class));
        when(mServiceManager.getAudioPlayerService(any())).thenReturn(mock(ServiceStatus.class));
        field.set(controls,mServiceManager);
        PowerMockito.mockStatic(ServiceUtil.class);
        IUserDataService userDataService = mock(IUserDataService.class);
        IAudioPlayerService audioPlayerService = mock(IAudioPlayerService.class);
        when(ServiceUtil.getUserDataService(any())).thenReturn(userDataService);
        when(ServiceUtil.getAudioPlayerService(any())).thenReturn(audioPlayerService);
        when(userDataService.getLastChannel(any())).thenReturn(mock(StatusCode.class));
        when(audioPlayerService.getTuneRequest(any())).thenReturn(mock(StatusCode.class));
        when(audioPlayerService.tune(any())).thenReturn(mock(StatusCode.class));
        controls.hardKeyTuneChannel(1);
    }

    /**
     * @brief Method to test hardKeyTuneChannel.
     */
    @Test
    public void testHardKeyTuneChannel2() throws Exception {
        ServiceManager mServiceManager = mock(ServiceManager.class);
        Field field = controls.getClass().getDeclaredField("mServiceManager");
        field.setAccessible(true);
        when(mServiceManager.getUserDataService(any())).thenReturn(mock(ServiceStatus.class));
        field.set(controls,mServiceManager);
        PowerMockito.mockStatic(ServiceUtil.class);
        IUserDataService userDataService = mock(IUserDataService.class);
        IAudioPlayerService audioPlayerService = mock(IAudioPlayerService.class);
        when(ServiceUtil.getUserDataService(any())).thenReturn(userDataService);
        when(ServiceUtil.getAudioPlayerService(any())).thenReturn(audioPlayerService);
        when(userDataService.getLastChannel(any())).thenReturn(mock(StatusCode.class));
        when(userDataService.getLastChannel(any()).isSuccessful()).thenReturn(true);
        when(userDataService.getChannels(any())).thenReturn(mock(StatusCode.class));
        when(audioPlayerService.tune(any())).thenReturn(mock(StatusCode.class));
        when(audioPlayerService.getTuneRequest(any())).thenReturn(mock(StatusCode.class));
        controls.hardKeyTuneChannel(1,1);
    }

    /**
     * @brief Method to test getChannelAvailability.
     */
    @Test
    public void testGetChannelAvailability() throws Exception {
        ServiceManager mServiceManager = mock(ServiceManager.class);
        Field field = controls.getClass().getDeclaredField("mServiceManager");
        field.setAccessible(true);
        when(mServiceManager.getUserDataService(any())).thenReturn(mock(ServiceStatus.class));
        field.set(controls,mServiceManager);
        PowerMockito.mockStatic(ServiceUtil.class);
        IUserDataService userDataService = mock(IUserDataService.class);
        when(ServiceUtil.getUserDataService(any())).thenReturn(userDataService);
        when(userDataService.getChannels(any())).thenReturn(mock(StatusCode.class));
        when(userDataService.getChannels(any()).isSuccessful()).thenReturn(true);
        controls.getChannelAvailability(0);
    }

    /**
     * @brief Method to test tuneToTeamBroadcast
     */
    @Test
    public void testTuneToTeamBroadcast() throws Exception {
        ServiceManager mServiceManager = mock(ServiceManager.class);
        Field field = controls.getClass().getDeclaredField("mServiceManager");
        field.setAccessible(true);
        when(mServiceManager.getAudioPlayerService(any())).thenReturn(mock(ServiceStatus.class));
        field.set(controls,mServiceManager);
        PowerMockito.mockStatic(ServiceUtil.class);
        IAudioPlayerService audioPlayerService = mock(IAudioPlayerService.class);
        when(ServiceUtil.getAudioPlayerService(any())).thenReturn(audioPlayerService);
        when(audioPlayerService.nowPlayingInformationType(any())).thenReturn(mock(StatusCode.class));
        when(audioPlayerService.nowPlayingInformationType(any()).isSuccessful()).thenReturn(true);
        controls.tuneToTeamBroadcast(1);
        when(audioPlayerService.nowPlayingInformationType(any()).isSuccessful()).thenReturn(false);
        controls.tuneToTeamBroadcast(1);
    }

    /**
     * @brief Method to test hardKeyTuneChannelBackGround.
     */
    @Test
    public void testHardKeyTuneChannelBackGround() throws Exception {
        ServiceManager mServiceManager = mock(ServiceManager.class);
        Field field = controls.getClass().getDeclaredField("mServiceManager");
        field.setAccessible(true);
        when(mServiceManager.getAudioPlayerService(any())).thenReturn(mock(ServiceStatus.class));
        when(mServiceManager.getUserDataService(any())).thenReturn(mock(ServiceStatus.class));
        field.set(controls,mServiceManager);
        PowerMockito.mockStatic(ServiceUtil.class);
        IAudioPlayerService audioPlayerService = mock(IAudioPlayerService.class);
        IUserDataService userDataService = mock(IUserDataService.class);
        when(ServiceUtil.getAudioPlayerService(any())).thenReturn(audioPlayerService);
        when(ServiceUtil.getUserDataService(any())).thenReturn(userDataService);
        when(audioPlayerService.nowPlayingInformationType(any())).thenReturn(mock(StatusCode.class));
        controls.hardKeyTuneChannelBackGround(1);
    }

    /**
     * @brief Method to test requestTimeShift with forward.
     */
    @Test
    public void testRequestTimeShiftWithForward() throws Exception {
        /*int result = controls.requestTimeShift(2);
        Assert.assertEquals(0, result);*/
    }

    /**
     * @brief Method to test switch source.
     */
    @Test
    public void testTuneOnSwitchSource() throws Exception {
        controls.tuneOnSwitchSource();
    }
    /**
     * @brief Method to test killHardKeyTimer.
     */
    @Test
    public void testKllHardKeyTimer() throws Exception {
        Whitebox.setInternalState(controls,"mHardKeyTimer",mHardKeyTimer);
        controls.killHardKeyTimer();
        Whitebox.setInternalState(controls,"mHardKeyTimer", (Object[]) null);
        controls.killHardKeyTimer();
        Whitebox.setInternalState(controls,"mHardKeyTimer",mTuneKnobTimer);
        controls.killHardKeyTimer();
    }
}

