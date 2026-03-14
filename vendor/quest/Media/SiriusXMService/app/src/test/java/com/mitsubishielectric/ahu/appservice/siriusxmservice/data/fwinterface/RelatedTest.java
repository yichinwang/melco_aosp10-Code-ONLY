package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.fwinterface;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.SiriusxmServiceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.AsyncResult;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.ServiceUtil;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.siriusxm.emma.generated.AsyncStatus;
import com.siriusxm.emma.generated.IAudioPlayerService;
import com.siriusxm.emma.generated.LiveChannel;
import com.siriusxm.emma.generated.MediaController;
import com.siriusxm.emma.generated.NowPlayingInformationType;
import com.siriusxm.emma.generated.NowPlayingLiveChannelInformation;
import com.siriusxm.emma.generated.NowPlayingSportsChannelInformation;
import com.siriusxm.emma.generated.Status;
import com.siriusxm.emma.generated.StatusCode;
import com.siriusxm.emma.generated.VectorLiveChannel;
import com.siriusxm.emma.generated.VectorSportsEvent;

import org.checkerframework.checker.units.qual.A;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

/**
 * @brief Junit Test class for Account.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({Related.class,
        LogUtility.class,SiriusxmServiceManager.class,ServiceUtil.class,NowPlayingInformationType.class,AsyncStatus.class})
@PowerMockListener(AnnotationEnabler.class)

public class RelatedTest {

    /**
     * Instance of LogUtility
     */
    @Mock
    private LogUtility mLogUtility;


    /**
     * Member variable for keeping the instance of SiriusxmServiceManager class object.
     */
    @Mock
    SiriusxmServiceManager siriusxmServiceManager;

    /**
     * Member variable for keeping the instance of Related class object.
     */
    @InjectMocks
    Related related;

    /**
     * Member variable for keeping the instance of IAudioPlayerService class object.
     */
    @Mock
    IAudioPlayerService audioPlayerService;

    /**
     * Member variable for keeping the instance of NowPlayingSportsChannelInformation class object.
     */
    @Mock
    NowPlayingSportsChannelInformation nowPlayingSportsChannelInformation;

    /**
     * Member variable for keeping the instance of AsyncStatus class object.
     */
    @InjectMocks
    AsyncStatus asyncStatus;

    /**
     * Member variable for keeping the instance of LiveChannel class object.
     */
    @Mock
    LiveChannel liveChannel;

    /**
     * Member variable for keeping the instance of AsyncResult<String> class object.
     */
    @Mock
    AsyncResult<String> callback;

    /**
     * Member variable for keeping the instance of VectorSportsEvent class object.
     */
    @Mock
    VectorSportsEvent sportsEvents;

    /**
     * Member variable for keeping the instance of VectorLiveChannel class object.
     */
    @Mock
    VectorLiveChannel vectorLiveChannel;

    /**
     * @brief Method to set up the handler.
     */
    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(SiriusxmServiceManager.class);
        PowerMockito.when(SiriusxmServiceManager.getInstance()).thenReturn(siriusxmServiceManager);
        PowerMockito.mockStatic(NowPlayingInformationType.class);
        PowerMockito.mockStatic(AsyncStatus.class);
    }

    /**
     * @brief Method to test getRelatedChannelList.
     */
    @Test
    public void getRelatedChannelList() throws Exception {
        PowerMockito.mockStatic(ServiceUtil.class);
        PowerMockito.mockStatic(NowPlayingInformationType.class);
        IAudioPlayerService audioPlayerService = mock(IAudioPlayerService.class);
        when(ServiceUtil.getAudioPlayerService(any())).thenReturn(audioPlayerService);
        when(audioPlayerService.nowPlayingInformationType(any())).thenReturn(mock(StatusCode.class));
        when(audioPlayerService.nowPlayingInformationType(any()).isSuccessful()).thenReturn(true);
        NowPlayingInformationType type = mock(NowPlayingInformationType.class);
//        when(new NowPlayingInformationType()).thenReturn(type);
        when(type.get()).thenReturn(MediaController.NowPlayingInformation.LiveChannel);
        related.getRelatedChannelList();
        when(type.get()).thenReturn(MediaController.NowPlayingInformation.SportsChannel);
        related.getRelatedChannelList();
    }

    /**
     * @brief Method to test handleLiveSportsRecommendations.
     */
    @Test
    public void testHandleLiveSportsRecommendations() throws Exception {
        when(audioPlayerService
                .getNowPlayingSportsChannelInformation(any())).thenReturn(mock(StatusCode.class));
        when( audioPlayerService
                .getNowPlayingSportsChannelInformation(any())
                .isSuccessful()).thenReturn(true);
        AsyncStatus asyncStatus = mock(AsyncStatus.class);
        when(asyncStatus.swigValue()).thenReturn(0);
        Whitebox.invokeMethod(related,"handleLiveSportsRecommendations",audioPlayerService);
    }

    /**
     * Method to test handleLiveChannelRecommendations
     */
    @Test
    public void test_handleLiveChannelRecommendations() throws Exception {
        when(audioPlayerService.getNowPlayingLiveChannelInformation(any())).thenReturn(mock(StatusCode.class));
        when(audioPlayerService.getNowPlayingLiveChannelInformation(any()).isSuccessful()).thenReturn(true);
        when(asyncStatus.swigValue()).thenReturn(0);
        Whitebox.invokeMethod(related, "handleLiveChannelRecommendations",audioPlayerService );
    }

    /**
     * Method to test notifyRelatedListError
     */
    @Test
    public void test_notifyRelatedListError() throws Exception {
        Whitebox.invokeMethod(related, "notifyRelatedListError",asyncStatus);
    }

    /**
     * Method to test getTileBackground
     */
    @Test
    public void test_getTileBackground() throws Exception {
        when(liveChannel.getPrimaryCategory(any())).thenReturn(mock(Status.class));
        Whitebox.invokeMethod(related, "getTileBackground",liveChannel,1,callback);
    }

    /**
     * Method to test addSportChannelAndNotify
     */
    @Test
    public void test_addSportChannelAndNotify() throws Exception {
        Whitebox.invokeMethod(related, "addSportChannelAndNotify", sportsEvents);
    }

    /**
     * Method to test addLiveChannelAndNotify
     */
    @Test
    public void test_addLiveChannelAndNotify() throws Exception {
        Whitebox.invokeMethod(related, "addLiveChannelAndNotify", vectorLiveChannel);
        when(vectorLiveChannel.isNull()).thenReturn(true);
        Whitebox.invokeMethod(related, "addLiveChannelAndNotify", vectorLiveChannel);
    }
}
