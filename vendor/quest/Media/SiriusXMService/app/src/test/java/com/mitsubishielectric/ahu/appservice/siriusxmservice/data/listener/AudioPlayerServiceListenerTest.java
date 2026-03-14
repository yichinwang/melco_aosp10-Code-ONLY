/*
 * @file      AudioPlayerServiceListenerTest.java
 * @brief     SiriusXM testing class file for AudioPlayerServiceListener.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth TS
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.listener;


import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.SiriusxmServiceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.fwinterface.SiriusxmObjectConverter;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.ServiceUtil;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmCommonInfo;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmNotifications;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.TestUtils;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclic;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.siriusxm.emma.generated.AntennaState;
import com.siriusxm.emma.generated.AntennaStateChangeEvent;
import com.siriusxm.emma.generated.ApiNeriticLink;
import com.siriusxm.emma.generated.ArtistSongAlertEvent;
import com.siriusxm.emma.generated.ChannelCutChangeEvent;
import com.siriusxm.emma.generated.IAudioPlayerService;
import com.siriusxm.emma.generated.IServiceListener;
import com.siriusxm.emma.generated.IServiceListenerWeakPtr;
import com.siriusxm.emma.generated.LiveChannel;
import com.siriusxm.emma.generated.MediaController;
import com.siriusxm.emma.generated.NowPlayingInformationType;
import com.siriusxm.emma.generated.NowPlayingSportsChannelInformation;
import com.siriusxm.emma.generated.NowPlayingUpdateServiceEvent;
import com.siriusxm.emma.generated.PlayStateChangeEvent;
import com.siriusxm.emma.generated.PlayableItemInfo;
import com.siriusxm.emma.generated.SatIpIndicator;
import com.siriusxm.emma.generated.SatIpIndicatorType;
import com.siriusxm.emma.generated.ServiceEvent;
import com.siriusxm.emma.generated.ServiceManager;
import com.siriusxm.emma.generated.ServiceState;
import com.siriusxm.emma.generated.ServiceStatus;
import com.siriusxm.emma.generated.SignalState;
import com.siriusxm.emma.generated.SignalStateChangeEvent;
import com.siriusxm.emma.generated.SignalStateType;
import com.siriusxm.emma.generated.SoundStateChangeEvent;
import com.siriusxm.emma.generated.SoundStateScalar;
import com.siriusxm.emma.generated.Status;
import com.siriusxm.emma.generated.StatusCode;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.util.concurrent.atomic.AtomicLong;

import static org.mockito.ArgumentMatchers.any;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructorsDeclaredIn;

/**
 * @brief SiriusXM testing class file for AudioPlayerServiceListener.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ IAudioPlayerService.class, ServiceUtil.class,MediaController.NowPlayingInformation.class,
        MediaController.SignalState.class, SignalState.class,SatIpIndicatorType.class,
        MediaController.SoundState.class,AntennaState.class,SiriusxmCommonInfo.class,
        ApiNeriticLink.class,SoundStateScalar.class,Status.class,SiriusxmServiceManager.class,
        SiriusxmObjectConverter.class,PlayStateChangeEvent.class,
        NowPlayingInformationType.class,LiveChannel.class,SiriusxmNotifications.class,
        PlayableItemInfo.PlayableItemType.class,MediaController.PlayState.class,
        AudioPlayerServiceListener.class, LogUtility.class, LogdogCyclic.class})
@PowerMockListener({AnnotationEnabler.class})
public class AudioPlayerServiceListenerTest {

    /**
     * Member variable for keeping the ServiceManager instance
     */
    @Mock
    ServiceManager mServiceManager;

    /**
     * Member variable for keeping the IServiceListenerWeakPtr instance
     */
    @Mock
    IServiceListenerWeakPtr mWeakPtr;

    /**
     * Member variable for keeping the IAudioPlayerService instance
     */
    @Mock
    IAudioPlayerService mAudioPlayerService;

    @Mock
    NowPlayingUpdateServiceEvent mNowPlayingUpdateServiceEvent;

    /**
     * Member variable for keeping the instance of LogUtility.
     */
    @Mock
    LogUtility mLogUtility;

    @Mock
    IAudioPlayerService iAudioPlayerService;

    @Mock
    SoundStateScalar soundStateScalar;
    /**
     * Member variable for keeping the SiriusxmNotifications instance
     */
    @Mock
    SiriusxmNotifications mSiriusxmNotifications;

    /**
     * Member variable for keeping the AtomicLong instance
     */
    @Mock
    AtomicLong mNowPlayingUpdateFencingToken;

    /**
     * Member variable for keeping the AudioPlayerServiceListener instance
     */
    private AudioPlayerServiceListener mAudioPlayerServiceListener;

    /**
     * Member variable for keeping the IServiceListener instance
     */
    @Mock
    IServiceListener iServiceListener;

    /**
     * @brief The setup method which will be invoked before all test cases.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(IAudioPlayerService.class);
        PowerMockito.mockStatic(LiveChannel.class);
        PowerMockito.whenNew(IAudioPlayerService.class).withNoArguments().thenReturn(iAudioPlayerService);
        mLogUtility = Mockito.mock(LogUtility.class);
        iServiceListener = mock(IServiceListener.class);
        PowerMockito.mockStatic(AudioPlayerServiceListener.class);
        mAudioPlayerServiceListener = new AudioPlayerServiceListener(mServiceManager);
        mNowPlayingUpdateServiceEvent = mock(NowPlayingUpdateServiceEvent.class);
        when(LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID))
                .thenReturn(mLogUtility);
        Whitebox.setInternalState(mAudioPlayerServiceListener, "mLogUtility", mLogUtility);
    }

    /**
     * @brief Method to test AudioPlayerServiceListener.
     */
    @Test
    public void testAudioPlayerServiceListener() {
        iServiceListener = mock(IServiceListener.class);
        PowerMockito.suppress(constructorsDeclaredIn(IServiceListener.class));
        ServiceManager serviceManager = PowerMockito.mock(ServiceManager.class);
        AudioPlayerServiceListener audioPlayerServiceListener = new AudioPlayerServiceListener(serviceManager);
    }

    /**
     * @brief Method to test onServiceStateUpdate.
     */
    @Test
    public void testOnServiceStateUpdate() throws Exception {
        Whitebox.invokeMethod(mAudioPlayerServiceListener,"onServiceStateUpdate",ServiceState.READY);
    }

    /**
     * @brief Method to test onUpdate.
     */
    @Test
    public void testOnUpdate() throws Exception {
        IAudioPlayerService audioPlayerService = mock(IAudioPlayerService.class);
        PowerMockito.mockStatic(MediaController.NowPlayingInformation.class);
        PowerMockito.mockStatic(PlayStateChangeEvent.class);
        ServiceEvent serviceEvent = mock(ServiceEvent.class);
        MediaController.NowPlayingInformation information = mock(MediaController.NowPlayingInformation.class);
        NowPlayingInformationType nowPlayingInformationType = mock(NowPlayingInformationType.class);
        when(mServiceManager.getAudioPlayerService(any())).thenReturn(mock(ServiceStatus.class));
        PowerMockito.mockStatic(ServiceUtil.class);
        when(ServiceUtil.getAudioPlayerService(any())).thenReturn(audioPlayerService);
        when(audioPlayerService.nowPlayingInformationType(any())).thenReturn(mock(StatusCode.class));
        when(audioPlayerService.nowPlayingInformationType(any()).isSuccessful()).thenReturn(false);
        when(nowPlayingInformationType.get()).thenReturn(information);
        mAudioPlayerServiceListener.onUpdate(serviceEvent);
    }

    /**
     * @brief Method to test updateNowPlayingSportsChannel.
     */
    @Test
    public void test_updateNowPlayingSportsChannel() throws Exception {
        IAudioPlayerService iAudioPlayerService = mock(IAudioPlayerService.class);
        PowerMockito.mockStatic(Status.class);
        NowPlayingSportsChannelInformation information = mock(NowPlayingSportsChannelInformation.class);
        when(iAudioPlayerService.getNowPlayingSportsChannelInformation(any())).thenReturn(mock(StatusCode.class));
        when(iAudioPlayerService.getNowPlayingSportsChannelInformation(any()).isSuccessful()).thenReturn(true);
        when(information.getSportsEvent(any())).thenReturn(mock(Status.class));
        when(information.getChannel(any())).thenReturn(mock(Status.class));
        Whitebox.invokeMethod(mAudioPlayerServiceListener,"updateNowPlayingSportsChannel",
                iAudioPlayerService,234L);
    }

    /**
     * @brief Method to test handlePlayStateChangeEvent.
     */
    @Test
    public void test_handlePlayStateChangeEvent() throws Exception {
        IAudioPlayerService playerService = mock(IAudioPlayerService.class);
        NowPlayingInformationType type = mock(NowPlayingInformationType.class);
        MediaController.NowPlayingInformation nowPlayingInformation = mock(MediaController.NowPlayingInformation.class);
        PowerMockito.mockStatic(ServiceUtil.class);
        PlayStateChangeEvent playStateChangeEvent = mock(PlayStateChangeEvent.class);
        PowerMockito.mockStatic(MediaController.PlayState.class);
        MediaController.PlayState playState = mock(MediaController.PlayState.class);
        when(playStateChangeEvent.getData()).thenReturn(playState);
        when(playState.toString()).thenReturn(MediaController.PlayState.Playing.toString());
        when(ServiceUtil.getAudioPlayerService(any())).thenReturn(playerService);
        when(playerService.nowPlayingInformationType(any())).thenReturn(mock(StatusCode.class));
        when(playerService.nowPlayingInformationType(any()).isSuccessful()).thenReturn(true);
        when(type.get()).thenReturn(nowPlayingInformation);
        when(type.get()).thenReturn(MediaController.NowPlayingInformation.LiveChannel);
        Whitebox.invokeMethod(mAudioPlayerServiceListener,"handlePlayStateChangeEvent",playStateChangeEvent);
    }

    /**
     * @brief Method to test handleTuneRequestEvent.
     */
    @Test
    public void test_handleTuneRequestEvent() throws Exception {
        Whitebox.invokeMethod(mAudioPlayerServiceListener,"handleTuneRequestEvent");
    }

    /**
     * @brief Method to test handleSignalOnStartUp.
     */
    @Test
    public void test_handleSignalOnStartUp() throws Exception {
        Whitebox.invokeMethod(mAudioPlayerServiceListener,"handleSignalOnStartUp",true);
        Whitebox.invokeMethod(mAudioPlayerServiceListener,"handleSignalOnStartUp",false);

    }

    /**
     * @brief Method to test handleEvent_Signal.
     */
    @Test
    public void test_handleEvent_Signal() throws Exception {
        PowerMockito.mockStatic(MediaController.SignalState.class);
        PowerMockito.mockStatic(SignalState.class);
        PowerMockito.mockStatic(SatIpIndicatorType.class);
        SignalState signalState = mock(SignalState.class);
//        MediaController.SignalState state = mock(MediaController.SignalState.class);
        SignalStateChangeEvent signalStateChangeEvent = mock(SignalStateChangeEvent.class);
        when(signalStateChangeEvent.getData()).thenReturn(signalState);
        when(signalState.indicator()).thenReturn(mock(SatIpIndicatorType.class));
        when(signalState.indicator().get()).thenReturn(SatIpIndicator.SAT);
        when(signalState.satSignalState()).thenReturn(mock(SignalStateType.class));
        when(signalState.satSignalState().get()).thenReturn(MediaController.SignalState.SignalAvailable);
        Whitebox.invokeMethod(mAudioPlayerServiceListener,"handleEvent",signalStateChangeEvent);
    }

    /**
     * @brief Method to test handleEvent_Channel.
     */
    @Test
    public void test_handleEvent_Channel() throws Exception {
        ChannelCutChangeEvent channelCutChangeEvent = mock(ChannelCutChangeEvent.class);
        when(channelCutChangeEvent.getData()).thenReturn(mock(LiveChannel.class));
        Whitebox.invokeMethod(mAudioPlayerServiceListener,"handleEvent",channelCutChangeEvent);
    }

    /**
     * @brief Method to test handleEvent.
     */
    @Test
    public void test_handleEvent() throws Exception {
        IAudioPlayerService audioPlayerService = mock(IAudioPlayerService.class);
        PlayableItemInfo itemInfo = mock(PlayableItemInfo.class);
        PlayableItemInfo.PlayableItemType itemType = mock(PlayableItemInfo.PlayableItemType.class);
        PowerMockito.mockStatic(PlayableItemInfo.PlayableItemType.class);
        when(mServiceManager.getAudioPlayerService(any())).thenReturn(mock(ServiceStatus.class));
        PowerMockito.mockStatic(ServiceUtil.class);
        when(ServiceUtil.getAudioPlayerService(any())).thenReturn(audioPlayerService);
        when(audioPlayerService.getTuneRequest(any())).thenReturn(mock(StatusCode.class));
        when(audioPlayerService.getTuneRequest(any()).isSuccessful()).thenReturn(true);
        when(itemInfo.getPlayableItemType()).thenReturn(itemType);
        Whitebox.invokeMethod(mAudioPlayerServiceListener,"handleEvent");
    }

    /**
     * @brief Method to test handleEvent_Sound.
     */
    @Test
    public void test_handleEvent_Sound() throws Exception {
        SoundStateChangeEvent soundStateChangeEvent = mock(SoundStateChangeEvent.class);
        SatIpIndicatorType satIpIndicatorType = mock(SatIpIndicatorType.class);
        PowerMockito.mockStatic(MediaController.SoundState.class);
        PowerMockito.mockStatic(SoundStateScalar.class);
        SoundStateScalar soundStateScalar = mock(SoundStateScalar.class);
        PowerMockito.mockStatic(SatIpIndicatorType.class);
        IAudioPlayerService audioPlayerService = mock(IAudioPlayerService.class);
        when(mServiceManager.getAudioPlayerService(any())).thenReturn(mock(ServiceStatus.class));
        PowerMockito.mockStatic(ServiceUtil.class);
        when(ServiceUtil.getAudioPlayerService(any())).thenReturn(audioPlayerService);
        when(soundStateChangeEvent.getData()).thenReturn(satIpIndicatorType);
        when(satIpIndicatorType.get()).thenReturn(SatIpIndicator.SAT);
        when(audioPlayerService.soundState(any(),any())).thenReturn(mock(StatusCode.class));
        when(audioPlayerService.soundState(any(),any()).isSuccessful()).thenReturn(true);
        when(soundStateScalar.get()).thenReturn(MediaController.SoundState.Sound);
        when(mServiceManager.getAudioPlayerService(any()).isSuccessful()).thenReturn(false);
        Whitebox.invokeMethod(mAudioPlayerServiceListener,"handleEvent",soundStateChangeEvent);
    }

    /**
     * @brief Method to test registerListener.
     */
    @Test
    public void testRegisterListener() throws Exception {
        IAudioPlayerService audioPlayerService = mock(IAudioPlayerService.class);
        when(mServiceManager.getAudioPlayerService(any())).thenReturn(mock(ServiceStatus.class));
        PowerMockito.mockStatic(ServiceUtil.class);
        when(ServiceUtil.getAudioPlayerService(any())).thenReturn(audioPlayerService);
        when(audioPlayerService.addServiceListener(any())).thenReturn(mock(ServiceStatus.class));
        when(audioPlayerService.addServiceListener(any()).isSuccessful()).thenReturn(false);
        mAudioPlayerServiceListener.registerListener();
        when(audioPlayerService.addServiceListener(any()).isSuccessful()).thenReturn(true);
        mAudioPlayerServiceListener.registerListener();

    }

    /**
     * @brief Method to test updateNowPlaying.
     */
    @Test
    public void testUpdateNowPlaying() {
        Class[] classes = new Class[1];
        classes[0] = long.class;
        Object[] params = new Object[1];
        params[0] = (long) 1;
        TestUtils.getMethod("updateNowPlaying", mAudioPlayerServiceListener, classes, params);

    }

    /**
     * @brief Method to test handleArtistSongAlertEvent.
     */
    @Test
    public void testHandleArtistSongAlertEvent() {
        Class[] classes = new Class[1];
        classes[0] = ArtistSongAlertEvent.class;

        Object[] params = new Object[1];
        params[0] = null;
        TestUtils.getMethod("handleArtistSongAlertEvent", mAudioPlayerServiceListener, classes, params);
    }

    /**
     * @brief Method to test removeListener.
     */
    @Test
    public void testRemoveListener() throws Exception {
        IAudioPlayerService audioPlayerService = mock(IAudioPlayerService.class);
        when(mServiceManager.getAudioPlayerService(any())).thenReturn(mock(ServiceStatus.class));
        PowerMockito.mockStatic(ServiceUtil.class);
        when(ServiceUtil.getAudioPlayerService(any())).thenReturn(audioPlayerService);
        when(audioPlayerService.removeServiceListener(any())).thenReturn(mock(ServiceStatus.class));
        when(audioPlayerService.removeServiceListener(any()).isSuccessful()).thenReturn(false);
        mAudioPlayerServiceListener.removeListener();
        when(audioPlayerService.removeServiceListener(any()).isSuccessful()).thenReturn(true);
        mAudioPlayerServiceListener.removeListener();
    }

    /**
     * @brief Method to test getPlayableItemInfo.
     */
    @Test
    public void test_getPlayableItemInfo() throws Exception {
        PowerMockito.mockStatic(ApiNeriticLink.class);
        PlayableItemInfo.PlayableItemType playableItemType = mock(PlayableItemInfo.PlayableItemType.class);
        PlayableItemInfo itemInfo = mock(PlayableItemInfo.class);
        when(itemInfo.getPlayableItemType()).thenReturn(playableItemType);
        when(itemInfo.getPlayableItemType()).thenReturn(PlayableItemInfo.PlayableItemType.LiveChannel);
        when(itemInfo.getLiveChannel(any())).thenReturn(mock(Status.class));
        Whitebox.invokeMethod(mAudioPlayerServiceListener,"getPlayableItemInfo",itemInfo);
        when(itemInfo.getPlayableItemType()).thenReturn(PlayableItemInfo.PlayableItemType.SportsEvent);
        when(itemInfo.getSportsEvent(any())).thenReturn(mock(Status.class));
        Whitebox.invokeMethod(mAudioPlayerServiceListener,"getPlayableItemInfo",itemInfo);
        when(itemInfo.getPlayableItemType()).thenReturn(PlayableItemInfo.PlayableItemType.ApiNeriticLink);
        when(itemInfo.getApiNeriticLink(any())).thenReturn(mock(Status.class));
        Whitebox.invokeMethod(mAudioPlayerServiceListener,"getPlayableItemInfo",itemInfo);
    }

    /**
     * @brief Method to test setLoadingStateInfo.
     */
    @Test
    public void test_setLoadingStateInfo() throws Exception {
        Status status = mock(Status.class);
        LiveChannel liveChannel = mock(LiveChannel.class);
        when(status.equals(Status.OK)).thenReturn(true);
        Whitebox.invokeMethod(mAudioPlayerServiceListener,"setLoadingStateInfo",status,liveChannel);
    }

    /**
     * @brief Method to test handleAntennaEvent.
     */
    @Test
    public void test_handleAntennaEvent() throws Exception {
        PowerMockito.mockStatic(AntennaState.class);
        AntennaStateChangeEvent stateChangeEvent = mock(AntennaStateChangeEvent.class);
        when(stateChangeEvent.getData()).thenReturn(mock(AntennaState.class));
        Whitebox.invokeMethod(mAudioPlayerServiceListener,"handleAntennaEvent",stateChangeEvent);
    }

    /**
     * @brief Method to test updatePlayHeadControls.
     */
    @Test
    public void test_updatePlayHeadControls() throws Exception {
        PowerMockito.mockStatic(ServiceUtil.class);
        PowerMockito.mockStatic(NowPlayingInformationType.class);
        IAudioPlayerService iAudioPlayerService = mock(IAudioPlayerService.class);
//        when(mServiceManager.getAudioPlayerService(any())).thenReturn(mock(ServiceStatus.class));
        when(ServiceUtil.getAudioPlayerService(any())).thenReturn(iAudioPlayerService);
        when(iAudioPlayerService.nowPlayingInformationType(any())).thenReturn(mock(StatusCode.class));
        when(iAudioPlayerService.nowPlayingInformationType(any()).isSuccessful()).thenReturn(true);
        NowPlayingInformationType informationType = mock(NowPlayingInformationType.class);
        when(informationType.get()).thenReturn(MediaController.NowPlayingInformation.LiveChannel);
        Whitebox.invokeMethod(mAudioPlayerServiceListener,"updatePlayHeadControls");
        when(informationType.get()).thenReturn(MediaController.NowPlayingInformation.SportsChannel);
        Whitebox.invokeMethod(mAudioPlayerServiceListener,"updatePlayHeadControls");
    }

    /**
     * @brief Method to test parseDirectTuneMetaData.
     */
    @Test
    public void test_parseDirectTuneMetaData() throws Exception {
        PowerMockito.mockStatic(SiriusxmCommonInfo.class);
        PowerMockito.mockStatic(LiveChannel.class);
        PowerMockito.mockStatic(SiriusxmNotifications.class);
        PowerMockito.mockStatic(SiriusxmObjectConverter.class);
        LiveChannel liveChannel = mock(LiveChannel.class);
        SiriusxmCommonInfo commonInfo = mock(SiriusxmCommonInfo.class);
        PowerMockito.mockStatic(SiriusxmServiceManager.class);
        SiriusxmServiceManager manager = mock(SiriusxmServiceManager.class);
        when(SiriusxmCommonInfo.getInstance()).thenReturn(commonInfo);
        when(commonInfo.getDirectTuneChannel()).thenReturn(1L);
        when(liveChannel.channelNumber()).thenReturn(1L);
        Whitebox.invokeMethod(mAudioPlayerServiceListener,"parseDirectTuneMetaData",mock(LiveChannel.class));
    }
}