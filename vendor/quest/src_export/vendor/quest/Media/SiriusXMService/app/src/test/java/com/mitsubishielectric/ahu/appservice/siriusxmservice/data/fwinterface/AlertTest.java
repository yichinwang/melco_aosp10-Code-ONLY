/*
 * @file      AlertTest.java
 * @brief     SiriusXM testing class file for Alert.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth TS
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.fwinterface;

import static org.mockito.ArgumentMatchers.any;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

import android.app.NotificationManager;
import android.util.ArrayMap;
import android.util.ArraySet;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.messagequeue.NotificationQueueManger;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.messagequeue.QueueItem;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.AsyncResult;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.Counter;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.ServiceUtil;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.KeyPriorityPair;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclic;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.ServiceLog;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ArtistSongAlertInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.LeagueInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.NowPlayingSportsTeamAlertInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SportsTeamAlertInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.siriusxm.emma.generated.Artist;
import com.siriusxm.emma.generated.ArtistAndSongAlert;
import com.siriusxm.emma.generated.ArtistAndSongAlerts;
import com.siriusxm.emma.generated.AsyncStatus;
import com.siriusxm.emma.generated.Bool;
import com.siriusxm.emma.generated.Cut;
import com.siriusxm.emma.generated.IAudioPlayerService;
import com.siriusxm.emma.generated.ISportsService;
import com.siriusxm.emma.generated.IUserDataService;
import com.siriusxm.emma.generated.NeriticLink;
import com.siriusxm.emma.generated.NowPlayingLiveChannelInformation;
import com.siriusxm.emma.generated.ServiceManager;
import com.siriusxm.emma.generated.ServiceStatus;
import com.siriusxm.emma.generated.SportsAlertItem;
import com.siriusxm.emma.generated.SportsLeague;
import com.siriusxm.emma.generated.SportsTeam;
import com.siriusxm.emma.generated.Status;
import com.siriusxm.emma.generated.StatusCode;
import com.siriusxm.emma.generated.StringType;
import com.siriusxm.emma.generated.UserNotification;
import com.siriusxm.emma.generated.VectorArtistAndSongAlert;
import com.siriusxm.emma.generated.VectorSportsFavoriteItem;
import com.siriusxm.emma.generated.VectorSportsLeague;
import com.siriusxm.emma.generated.VectorSportsTeam;
import com.siriusxm.emma.generated.VectorUserNotificationType;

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
import java.util.ArrayList;
import java.util.List;

/**
 * @brief SiriusXM testing class file for Alert.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({AlertTest.class,LogUtility.class,
        ServiceUtil.class, NotificationManager.class,NotificationQueueManger.class,UserNotification.class})
@PowerMockListener(AnnotationEnabler.class)
public class AlertTest {

    /**
     * Member variable for keeping the ServiceManager instance
     */
    @Mock
    ServiceManager mServiceManager;

    /**
     * Member variable for keeping the Alert instance
     */
    @InjectMocks
    private Alert alert;

    /**
     * Variable to store the value of LogUtility
     */
    @Mock
    private LogUtility mLogUtility;

    /**
     * Variable to store the value of SportsTeam
     */
    @Mock
    private SportsTeam sportsTeam;

    /**
     * Member variable for keeping array list of PresetList instance..
     */
    @Mock
    private ArrayList<ArtistSongAlertInfo> marrayList;

    /**
     * Variable to store the value of NowPlayingSportsTeamAlertInfo
     */
    @Mock
    NowPlayingSportsTeamAlertInfo nowPlayingSportsTeamAlertInfo;

    /**
     * Variable to store the value of SportsTeamAlertInfo
     */
    @Mock
    SportsTeamAlertInfo sportsTeamAlertInfo;

    /**
     * Variable to store the value of ArrayList<SportsTeamAlertInfo>
     */
    @Mock
    ArrayList<SportsTeamAlertInfo> sportsTeamAlertInfoArrayList;

    /**
     * Variable to store the value of ArrayMap<Integer, ArraySet<Integer>>
     */
    @Mock
    ArrayMap<Integer, ArraySet<Integer>> arrayMap;

    /**
     * Variable to store the value of AsyncResult<Boolean>
     */
    @Mock
    AsyncResult<Boolean> favTeamsAsyncResult;

    /**
     * Variable to store the value of ArtistAndSongAlert
     */
    @Mock
    ArtistAndSongAlert artistAndSongAlert;

    /**
     * Variable to store the value of ArrayList<SportsTeamAlertInfo>
     */
    @Mock
    ArrayList<SportsTeamAlertInfo> list;

    /**
     * Variable to store the value of SportsLeague
     */
    @Mock
    SportsLeague league;

    /**
     * Variable to store the value of  AsyncResult<VectorSportsTeam>
     */
    @Mock
    AsyncResult<VectorSportsTeam> asyncResult;

    /**
     * Variable to store the value of IUserDataService
     */
    @Mock
    IUserDataService userDataService;

    /**
     * Variable to store the value of QueueItem
     */
    @Mock
    QueueItem queueItem;

    /**
     * Variable to store the value of
     */
    @Mock
    int addOrRemove;

    /**
     * Variable to store the value of Artist
     */
    @Mock
    Artist artist;

    /**
     * Variable to store the value of
     */
    @Mock
    int status;

    /**
     * Variable to store the value of VectorSportsFavoriteItem
     */
    @Mock
    VectorSportsFavoriteItem vectorSportsFavoriteItem;

    /**
     * Variable to store the value of VectorArtistAndSongAlert
     */
    @Mock
    VectorArtistAndSongAlert vectorArtistAndSongAlert;

    /**
     * Variable to store the value of ArtistAndSongAlerts
     */
    @Mock
    ArtistAndSongAlerts artistAndSongAlerts;

    /**
     * Variable to store the value of SportsAlertItem
     */
    @Mock
    SportsAlertItem sportsAlertItem;

    /**
     * Variable to store the value of Cut
     */
    @Mock
    Cut cut;

    /**
     * Variable to store the value of NeriticLink
     */
    @Mock
    NeriticLink neriticLink;

    /**
     * Variable to store the value of Counter
     */
    @Mock
    Counter counter;

    /**
     * Variable to store the value of AsyncResult<VectorSportsLeague>
     */
    @Mock
    AsyncResult<VectorSportsLeague> vectorSportsLeagueAsyncResult;

    /**
     * Variable to store the value of ArrayList<LeagueInfo>
     */
    @Mock
    ArrayList<LeagueInfo> leagueInfo;

    /**
     * Variable to store the value of NotificationQueueManger
     */
    @Mock
    NotificationQueueManger notificationQueueManger;



    /**
     * @brief The setup method which will be invoked before all test cases.
     */
    @Before
    public void setUp() {
        PowerMockito.mockStatic(LogUtility.class);
        when(LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID)).thenReturn(mLogUtility);
        Whitebox.setInternalState(alert, "mLogUtility", mLogUtility);
        PowerMockito.mockStatic(ServiceUtil.class);
        PowerMockito.mockStatic(NotificationQueueManger.class);
        when(NotificationQueueManger.getInstance()).thenReturn(notificationQueueManger);
        PowerMockito.mockStatic(UserNotification.class);
        //MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief Method to test getArtistAndSongAlerts.
     */
    @Test
    public void test_getArtistAndSongAlerts() throws Exception {
        ServiceManager mServiceManager = Mockito.mock(ServiceManager.class);
        Field field = alert.getClass().getDeclaredField("mServiceManager");
        field.setAccessible(true);
        Mockito.when(mServiceManager.getUserDataService(any())).thenReturn(Mockito.mock(ServiceStatus.class));
        field.set(alert,mServiceManager);
        PowerMockito.mockStatic(ServiceUtil.class);
        IUserDataService userDataService = Mockito.mock(IUserDataService.class);
        Mockito.when(ServiceUtil.getUserDataService(any())).thenReturn(userDataService);
        Mockito.when(userDataService.getArtistAndSongAlerts(any())).thenReturn(Mockito.mock(StatusCode.class));
        alert.getArtistAndSongAlerts();
    }

    /**
     * @brief Method to test handleArtistAndSongAlertType.
     */
    @Test
    public void test_handleArtistAndSongAlertType() throws Exception {
        ArrayList<ArtistSongAlertInfo> arrayList = new ArrayList<>();
        ArtistSongAlertInfo artistSongAlertInfo = mock(ArtistSongAlertInfo.class);
        arrayList.add(artistSongAlertInfo);
        Whitebox.invokeMethod(alert, "handleArtistAndSongAlertType",vectorArtistAndSongAlert,arrayList);
    }

     /**
     * @brief Method to test removeArtistAndSongAlert.
     */
    @Test
    public void test_removeArtistAndSongAlert() throws Exception {
        ServiceManager mServiceManager = Mockito.mock(ServiceManager.class);
        Field field = alert.getClass().getDeclaredField("mServiceManager");
        field.setAccessible(true);
        Mockito.when(mServiceManager.getUserDataService(any())).thenReturn(Mockito.mock(ServiceStatus.class));
        field.set(alert,mServiceManager);
        PowerMockito.mockStatic(ServiceUtil.class);
        IUserDataService userDataService = Mockito.mock(IUserDataService.class);
        Mockito.when(ServiceUtil.getUserDataService(any())).thenReturn(userDataService);
        Mockito.when(userDataService.getArtistAndSongAlerts(any())).thenReturn(Mockito.mock(StatusCode.class));
        Mockito.when(userDataService.getArtistAndSongAlerts(any()).isSuccessful()).thenReturn(true);
        alert.removeArtistAndSongAlert(1);
    }

     /**
     * @brief Method to test removeAllArtistAndSongAlerts.
     */
    @Test
    public void test_removeAllArtistAndSongAlerts() throws Exception {
        ServiceManager mServiceManager = Mockito.mock(ServiceManager.class);
        Field field = alert.getClass().getDeclaredField("mServiceManager");
        field.setAccessible(true);
        Mockito.when(mServiceManager.getUserDataService(any())).thenReturn(Mockito.mock(ServiceStatus.class));
        field.set(alert,mServiceManager);
        PowerMockito.mockStatic(ServiceUtil.class);
        IUserDataService userDataService = Mockito.mock(IUserDataService.class);
        Mockito.when(ServiceUtil.getUserDataService(any())).thenReturn(userDataService);
        Mockito.when(userDataService.getArtistAndSongAlerts(any())).thenReturn(Mockito.mock(StatusCode.class));
        Mockito.when(userDataService.getArtistAndSongAlerts(any()).isSuccessful()).thenReturn(true);
        when(artistAndSongAlerts.getAlerts(any())).thenReturn(Status.OK);
        alert.removeAllArtistAndSongAlerts();
    }

     /**
     * @brief Method to test enableOrDisableArtistAndSongAlert.
     */
    @Test
    public void test_enableOrDisableArtistAndSongAlert() throws Exception {
        ServiceManager mServiceManager = Mockito.mock(ServiceManager.class);
        Field field = alert.getClass().getDeclaredField("mServiceManager");
        field.setAccessible(true);
        Mockito.when(mServiceManager.getUserDataService(any())).thenReturn(Mockito.mock(ServiceStatus.class));
        field.set(alert,mServiceManager);
        PowerMockito.mockStatic(ServiceUtil.class);
        IUserDataService userDataService = Mockito.mock(IUserDataService.class);
        Mockito.when(ServiceUtil.getUserDataService(any())).thenReturn(userDataService);
        Mockito.when(userDataService.getArtistAndSongAlerts(any())).thenReturn(Mockito.mock(StatusCode.class));
        Mockito.when(userDataService.getArtistAndSongAlerts(any()).isSuccessful()).thenReturn(true);
        alert.enableOrDisableArtistAndSongAlert(1, 1);
    }

     /**
     * @brief Method to test checkAlertTypeEnableOrDisable.
     */
    @Test
    public void test_checkAlertTypeEnableOrDisable() throws Exception {
        Whitebox.invokeMethod(alert, "checkAlertTypeEnableOrDisable",artistAndSongAlert,1,artistAndSongAlerts,0);
        Whitebox.invokeMethod(alert, "checkAlertTypeEnableOrDisable",artistAndSongAlert,2,artistAndSongAlerts,0);
    }

     /**
     * @brief Method to test enableArtistAndSongAlertAll.
     */
    @Test
    public void test_enableArtistAndSongAlertAll() throws Exception {
        ServiceManager mServiceManager = Mockito.mock(ServiceManager.class);
        Field field = alert.getClass().getDeclaredField("mServiceManager");
        field.setAccessible(true);
        Mockito.when(mServiceManager.getUserDataService(any())).thenReturn(Mockito.mock(ServiceStatus.class));
        field.set(alert,mServiceManager);
        PowerMockito.mockStatic(ServiceUtil.class);
        IUserDataService userDataService = Mockito.mock(IUserDataService.class);
        Mockito.when(ServiceUtil.getUserDataService(any())).thenReturn(userDataService);
        Mockito.when(userDataService.getArtistAndSongAlerts(any())).thenReturn(Mockito.mock(StatusCode.class));
        Mockito.when(userDataService.getArtistAndSongAlerts(any()).isSuccessful()).thenReturn(true);
        alert.enableArtistAndSongAlertAll(1);
    }

     /**
     * @brief Method to test getCurrentArtistAndSongAlertDetails.
     */
    @Test
    public void test_getCurrentArtistAndSongAlertDetails() throws Exception {
        ServiceManager mServiceManager = Mockito.mock(ServiceManager.class);
        Field field = alert.getClass().getDeclaredField("mServiceManager");
        field.setAccessible(true);
        field.set(alert,mServiceManager);
        PowerMockito.mockStatic(ServiceUtil.class);
        IAudioPlayerService audioPlayerService = Mockito.mock(IAudioPlayerService.class);
        Mockito.when(ServiceUtil.getAudioPlayerService(any())).thenReturn(audioPlayerService);
        Mockito.when(audioPlayerService.getNowPlayingLiveChannelInformation(any())).thenReturn(Mockito.mock(StatusCode.class));
        Mockito.when(audioPlayerService.getNowPlayingLiveChannelInformation(any()).isSuccessful()).thenReturn(true);
        NowPlayingLiveChannelInformation nowPlayingLiveChannelInformation = mock(NowPlayingLiveChannelInformation.class);
        when(nowPlayingLiveChannelInformation.getCut(cut)).thenReturn(mock(Status.class));
        alert.getCurrentArtistAndSongAlertDetails();
    }

     /**
     * @brief Method to test addOrRemoveArtistAlert.
     */
    @Test
    public void test_addOrRemoveArtistAlert() throws Exception {
        ServiceManager mServiceManager = Mockito.mock(ServiceManager.class);
        Field field = alert.getClass().getDeclaredField("mServiceManager");
        field.setAccessible(true);
        Mockito.when(mServiceManager.getUserDataService(any())).thenReturn(Mockito.mock(ServiceStatus.class));
        field.set(alert,mServiceManager);
        PowerMockito.mockStatic(ServiceUtil.class);
        IUserDataService userDataService = Mockito.mock(IUserDataService.class);
        Mockito.when(ServiceUtil.getUserDataService(any())).thenReturn(userDataService);
        IAudioPlayerService audioPlayerService = Mockito.mock(IAudioPlayerService.class);
        Mockito.when(ServiceUtil.getAudioPlayerService(any())).thenReturn(audioPlayerService);
        Mockito.when(audioPlayerService.getNowPlayingLiveChannelInformation(any())).thenReturn(mock(StatusCode.class));
        Mockito.when(audioPlayerService.getNowPlayingLiveChannelInformation(any()).isSuccessful()).thenReturn(true);
        NowPlayingLiveChannelInformation nowPlayingLiveChannelInformation = mock(NowPlayingLiveChannelInformation.class);
        alert.addOrRemoveArtistAlert(1);
    }

     /**
     * @brief Method to test artistAlertAvailable.
     */
    @Test
    public void test_artistAlertAvailable() throws Exception {
        ServiceManager mServiceManager = Mockito.mock(ServiceManager.class);
        Field field = alert.getClass().getDeclaredField("mServiceManager");
        field.setAccessible(true);
        Mockito.when(mServiceManager.getUserDataService(any())).thenReturn(Mockito.mock(ServiceStatus.class));
        field.set(alert,mServiceManager);
        PowerMockito.mockStatic(ServiceUtil.class);
        IUserDataService userDataService = Mockito.mock(IUserDataService.class);
        Mockito.when(userDataService.getArtistAndSongAlerts(any())).thenReturn(Mockito.mock(StatusCode.class));
        Mockito.when(userDataService.getArtistAndSongAlerts(any()).isSuccessful()).thenReturn(true);
        Whitebox.invokeMethod(alert, "artistAlertAvailable",userDataService,1,artist,1);
        Whitebox.invokeMethod(alert, "artistAlertAvailable",userDataService,2,artist,1);
        Mockito.when(userDataService.getArtistAndSongAlerts(any()).isSuccessful()).thenReturn(false);
        Whitebox.invokeMethod(alert, "artistAlertAvailable",userDataService,1,artist,1);
    }

     /**
     * @brief Method to test removeArtistAlert.
     */
    @Test
    public void test_removeArtistAlert() throws Exception {
        Whitebox.invokeMethod(alert, "removeArtistAlert",artistAndSongAlerts,artist,1);
    }

     /**
     * @brief Method to test addArtistAlert.
     */
    @Test
    public void test_addArtistAlert() throws Exception {
        Whitebox.invokeMethod(alert, "addArtistAlert", artistAndSongAlerts,artist,status);
    }

     /**
     * @brief Method to test addOrRemoveSongAlert
     */
    @Test
    public void test_addOrRemoveSongAlert() throws Exception {
        ServiceManager mServiceManager = Mockito.mock(ServiceManager.class);
        Field field = alert.getClass().getDeclaredField("mServiceManager");
        field.setAccessible(true);
        Mockito.when(mServiceManager.getUserDataService(any())).thenReturn(Mockito.mock(ServiceStatus.class));
        field.set(alert,mServiceManager);
        PowerMockito.mockStatic(ServiceUtil.class);
        IUserDataService userDataService = Mockito.mock(IUserDataService.class);
        Mockito.when(ServiceUtil.getUserDataService(any())).thenReturn(userDataService);
        IAudioPlayerService audioPlayerService = Mockito.mock(IAudioPlayerService.class);
        Mockito.when(ServiceUtil.getAudioPlayerService(any())).thenReturn(audioPlayerService);
        Mockito.when(audioPlayerService.getNowPlayingLiveChannelInformation(any())).thenReturn(mock(StatusCode.class));
        Mockito.when(audioPlayerService.getNowPlayingLiveChannelInformation(any()).isSuccessful()).thenReturn(true);
        Mockito.when(userDataService.getArtistAndSongAlerts(any())).thenReturn(mock(StatusCode.class));
        Mockito.when(userDataService.getArtistAndSongAlerts(any()).isSuccessful()).thenReturn(true);

        alert.addOrRemoveSongAlert(1);
    }

     /**
     * @brief Method to test songAlertAvailable.
     */
    @Test
    public void test_songAlertAvailable() throws Exception {
        Whitebox.invokeMethod(alert, "songAlertAvailable",1,artistAndSongAlerts,cut,1);
    }

     /**
     * @brief Method to test removeSongAlert.
     */
    @Test
    public void test_removeSongAlert() throws Exception {
        Whitebox.invokeMethod(alert, "removeSongAlert",artistAndSongAlerts,cut,1);
    }

     /**
     * @brief Method to test addSongAlert.
     */
    @Test
    public void test_addSongAlert() throws Exception {
        Whitebox.invokeMethod(alert, "addSongAlert",artistAndSongAlerts,cut,1);
    }

     /**
     * @brief Method to test getCurrentArtistSongAlertCount.
     */
    @Test
    public void test_getCurrentArtistSongAlertCount() throws Exception {
        ServiceManager mServiceManager = Mockito.mock(ServiceManager.class);
        Field field = alert.getClass().getDeclaredField("mServiceManager");
        field.setAccessible(true);
        Mockito.when(mServiceManager.getUserDataService(any())).thenReturn(Mockito.mock(ServiceStatus.class));
        field.set(alert,mServiceManager);
        PowerMockito.mockStatic(ServiceUtil.class);
        IUserDataService userDataService = Mockito.mock(IUserDataService.class);
        Mockito.when(ServiceUtil.getUserDataService(any())).thenReturn(userDataService);
        Mockito.when(userDataService.getArtistAndSongAlerts(any())).thenReturn(Mockito.mock(StatusCode.class));
        alert.getCurrentArtistSongAlertCount();
    }

     /**
     * @brief Method to test getCurrentSportsAlertDetails.
     */
    @Test
    public void test_getCurrentSportsAlertDetails() throws Exception {
        ServiceManager mServiceManager = Mockito.mock(ServiceManager.class);
        Field field = alert.getClass().getDeclaredField("mServiceManager");
        field.setAccessible(true);
        field.set(alert,mServiceManager);
        PowerMockito.mockStatic(ServiceUtil.class);
        IAudioPlayerService audioPlayerService  = Mockito.mock(IAudioPlayerService.class);
        Mockito.when(ServiceUtil.getAudioPlayerService(any())).thenReturn(audioPlayerService);
        when(audioPlayerService.getNowPlayingSportsChannelInformation(any())).thenReturn(mock(StatusCode.class));
        alert.getCurrentSportsAlertDetails();
    }

     /**
     * @brief Method to test getSportsTeamAlertCoun.
     */
    @Test
    public void test_getSportsTeamAlertCount() throws Exception {
        ServiceManager mServiceManager = Mockito.mock(ServiceManager.class);
        Field field = alert.getClass().getDeclaredField("mServiceManager");
        field.setAccessible(true);
        Mockito.when(mServiceManager.getUserDataService(any())).thenReturn(Mockito.mock(ServiceStatus.class));
        field.set(alert,mServiceManager);
        PowerMockito.mockStatic(ServiceUtil.class);
        IUserDataService userDataService = Mockito.mock(IUserDataService.class);
        Mockito.when(ServiceUtil.getUserDataService(any())).thenReturn(userDataService);
        Mockito.when(userDataService.getSportsFavoritesAsync(any())).thenReturn(Mockito.mock(StatusCode.class));
        Mockito.when(userDataService.getSportsFavoritesAsync(any()).isSuccessful()).thenReturn(true);
        alert.getSportsTeamAlertCount(nowPlayingSportsTeamAlertInfo, arrayMap, favTeamsAsyncResult);
    }

     /**
     * @brief Method to test addFavoriteItem.
     */
    @Test
    public void test_addFavoriteItem() throws Exception {
        Whitebox.invokeMethod(alert, "addFavoriteItem",vectorSportsFavoriteItem,arrayMap);
    }

     /**
     * @brief Method to test addSportsTeamAlert.
     */
    @Test
    public void test_addSportsTeamAlert() throws Exception {
        ServiceManager mServiceManager = Mockito.mock(ServiceManager.class);
        Field field = alert.getClass().getDeclaredField("mServiceManager");
        field.setAccessible(true);
        Mockito.when(mServiceManager.getUserDataService(any())).thenReturn(Mockito.mock(ServiceStatus.class));
        field.set(alert,mServiceManager);
        PowerMockito.mockStatic(ServiceUtil.class);
        ISportsService sportsService = Mockito.mock(ISportsService.class);
        Mockito.when(ServiceUtil.getSportsService(any())).thenReturn(sportsService);
        Mockito.when(sportsService.getLeagueListAsync(any())).thenReturn(mock(StatusCode.class));
        alert.addSportsTeamAlert(1, 1, 1);
    }

     /**
     * @brief Method to test addSportsTeamAlertState.
     */
    @Test
    public void test_addSportsTeamAlertState() throws Exception {
        ServiceManager mServiceManager = Mockito.mock(ServiceManager.class);
        Field field = alert.getClass().getDeclaredField("mServiceManager");
        field.setAccessible(true);
        Mockito.when(mServiceManager.getUserDataService(any())).thenReturn(Mockito.mock(ServiceStatus.class));
        field.set(alert,mServiceManager);
        PowerMockito.mockStatic(ServiceUtil.class);
        ISportsService sportsService = Mockito.mock(ISportsService.class);
        Mockito.when(ServiceUtil.getSportsService(any())).thenReturn(sportsService);
        Mockito.when(sportsService.getLeagueListAsync(any())).thenReturn(mock(StatusCode.class));
        Mockito.when(sportsService.getLeagueListAsync(any()).isSuccessful()).thenReturn(true);
        alert.addSportsTeamAlertState(1, 1, true, 1);
    }

     /**
     * @brief Method to test removeSportsTeamAlert
     */
    @Test
    public void test_removeSportsTeamAlert() throws Exception {
        ServiceManager mServiceManager = Mockito.mock(ServiceManager.class);
        Field field = alert.getClass().getDeclaredField("mServiceManager");
        field.setAccessible(true);
        Mockito.when(mServiceManager.getUserDataService(any())).thenReturn(Mockito.mock(ServiceStatus.class));
        field.set(alert,mServiceManager);
        PowerMockito.mockStatic(ServiceUtil.class);
        ISportsService sportsService = Mockito.mock(ISportsService.class);
        Mockito.when(ServiceUtil.getSportsService(any())).thenReturn(sportsService);
        Mockito.when(sportsService.getLeagueListAsync(any())).thenReturn(mock(StatusCode.class));
        alert.removeSportsTeamAlert(1, 1, 1);
    }

     /**
     * @brief Method to test getAllSportTeamAlerts.
     */
    @Test
    public void test_getAllSportTeamAlerts() throws Exception {
        ServiceManager mServiceManager = Mockito.mock(ServiceManager.class);
        Field field = alert.getClass().getDeclaredField("mServiceManager");
        field.setAccessible(true);
        Mockito.when(mServiceManager.getUserDataService(any())).thenReturn(Mockito.mock(ServiceStatus.class));
        field.set(alert,mServiceManager);
        PowerMockito.mockStatic(ServiceUtil.class);
        IUserDataService userDataService = Mockito.mock(IUserDataService.class);
        Mockito.when(ServiceUtil.getUserDataService(any())).thenReturn(userDataService);
        Mockito.when(userDataService.getSportsFavoritesAsync(any())).thenReturn(Mockito.mock(StatusCode.class));
        Mockito.when(userDataService.getSportsFavoritesAsync(any()).isSuccessful()).thenReturn(true);
        alert.getAllSportTeamAlerts();
    }

     /**
     * @brief Method to test removeAllSportsAlerts.
     */
    @Test
    public void test_removeAllSportsAlerts() throws Exception {
        ServiceManager mServiceManager = Mockito.mock(ServiceManager.class);
        Field field = alert.getClass().getDeclaredField("mServiceManager");
        field.setAccessible(true);
        Mockito.when(mServiceManager.getUserDataService(any())).thenReturn(Mockito.mock(ServiceStatus.class));
        field.set(alert,mServiceManager);
        PowerMockito.mockStatic(ServiceUtil.class);
        IUserDataService userDataService = Mockito.mock(IUserDataService.class);
        Mockito.when(ServiceUtil.getUserDataService(any())).thenReturn(userDataService);
        Mockito.when(userDataService.getSportsFavoritesAsync(any())).thenReturn(Mockito.mock(StatusCode.class));
        Mockito.when(userDataService.getSportsFavoritesAsync(any()).isSuccessful()).thenReturn(true);
        alert.removeAllSportsAlerts();
    }

     /**
     * @brief Method to test getAllSportsLeague.
     */
    @Test
    public void test_getAllSportsLeague() throws Exception {
        ServiceManager mServiceManager = Mockito.mock(ServiceManager.class);
        Field field = alert.getClass().getDeclaredField("mServiceManager");
        field.setAccessible(true);
        Mockito.when(mServiceManager.getSportsService(any())).thenReturn(Mockito.mock(ServiceStatus.class));
        field.set(alert,mServiceManager);
        ISportsService sportsService = Mockito.mock(ISportsService.class);
        PowerMockito.mockStatic(ServiceUtil.class);
        Mockito.when(ServiceUtil.getSportsService(any())).thenReturn(sportsService);
        when(sportsService.getLeagueListAsync(any())).thenReturn(mock(StatusCode.class));
        alert.getAllSportsLeague();
    }

     /**
     * @brief Method to test getSportTeamForLeague
     */
    @Test
    public void test_getSportTeamForLeague() throws Exception {
        ServiceManager mServiceManager = Mockito.mock(ServiceManager.class);
        Field field = alert.getClass().getDeclaredField("mServiceManager");
        field.setAccessible(true);
        Mockito.when(mServiceManager.getUserDataService(any())).thenReturn(Mockito.mock(ServiceStatus.class));
        field.set(alert,mServiceManager);
        ISportsService sportsService = Mockito.mock(ISportsService.class);
        PowerMockito.mockStatic(ServiceUtil.class);
        Mockito.when(ServiceUtil.getSportsService(any())).thenReturn(sportsService);
        Mockito.when(userDataService.getArtistAndSongAlerts(any())).thenReturn(Mockito.mock(StatusCode.class));
        Mockito.when(userDataService.getArtistAndSongAlerts(any()).isSuccessful()).thenReturn(true);
        Mockito.when(sportsService.getLeagueListAsync(any())).thenReturn(Mockito.mock(StatusCode.class));
        alert.getSportTeamForLeague(1);
    }

     /**
     * @brief Method to test toggleSportsTeamAlert.
     */
    @Test
    public void test_toggleSportsTeamAlert() throws Exception {
        ServiceManager mServiceManager = Mockito.mock(ServiceManager.class);
        Field field = alert.getClass().getDeclaredField("mServiceManager");
        field.setAccessible(true);
        Mockito.when(mServiceManager.getUserDataService(any())).thenReturn(Mockito.mock(ServiceStatus.class));
        field.set(alert,mServiceManager);
        PowerMockito.mockStatic(ServiceUtil.class);
        IUserDataService userDataService = Mockito.mock(IUserDataService.class);
        Mockito.when(ServiceUtil.getUserDataService(any())).thenReturn(userDataService);
        Mockito.when(userDataService.getArtistAndSongAlerts(any())).thenReturn(Mockito.mock(StatusCode.class));
        Mockito.when(userDataService.getArtistAndSongAlerts(any()).isSuccessful()).thenReturn(true);
        Mockito.when(userDataService.getSportsFavoritesAsync(any())).thenReturn(Mockito.mock(StatusCode.class));
        Mockito.when(userDataService.getSportsFavoritesAsync(any()).isSuccessful()).thenReturn(true);
        alert.toggleSportsTeamAlert(1, 1);
        Mockito.when(userDataService.getSportsFavoritesAsync(any()).isSuccessful()).thenReturn(false);
        alert.toggleSportsTeamAlert(1, 1);
    }

     /**
     * @brief Method to test removeTeamFromFavorites.
     */
    @Test
    public void test_removeTeamFromFavorites() throws Exception {
        ServiceManager mServiceManager = Mockito.mock(ServiceManager.class);
        Field field = alert.getClass().getDeclaredField("mServiceManager");
        field.setAccessible(true);
        Mockito.when(mServiceManager.getUserDataService(any())).thenReturn(Mockito.mock(ServiceStatus.class));
        field.set(alert,mServiceManager);
        PowerMockito.mockStatic(ServiceUtil.class);
        IUserDataService userDataService = Mockito.mock(IUserDataService.class);
        Mockito.when(ServiceUtil.getUserDataService(any())).thenReturn(userDataService);
        Mockito.when(userDataService.removeFavoriteItemAsync(any(),any())).thenReturn(Mockito.mock(StatusCode.class));
        Mockito.when(userDataService.removeFavoriteItemAsync(any(),any()).isSuccessful()).thenReturn(true);
        Whitebox.invokeMethod(alert, "removeTeamFromFavorites",sportsTeam);
    }

     /**
     * @brief Method to test userMessageEventFeedback.
     */
    @Test
    public void test_userMessageEventFeedback() throws Exception {
        alert.userMessageEventFeedback(1, 1);
    }

     /**
     * @brief Method to test userMessageEventFeedback1.
     */
    @Test
    public void test_userMessageEventFeedback1() throws Exception {
        when(NotificationQueueManger.getInstance(). getInboxMessages(any())).thenReturn(mock(VectorUserNotificationType.class));
        alert.userMessageEventFeedback(1, "");
    }

     /**
     * @brief Method to test getButton.
     */
    @Test
    public void test_getButton() throws Exception {
        Whitebox.invokeMethod(alert, "getButton",1);
        Whitebox.invokeMethod(alert, "getButton",2);
        Whitebox.invokeMethod(alert, "getButton",3);
        Whitebox.invokeMethod(alert, "getButton",4);
    }

     /**
     * @brief Method to test getMessageWithQueueId
     */
    @Test
    public void test_getMessageWithQueueId() throws Exception {
        Whitebox.invokeMethod(alert, "getMessageWithQueueId",1);
    }

     /**
     * @brief Method to test getMessageWithGuId
     */
    @Test
    public void test_getMessageWithGuId() throws Exception {
        when(NotificationQueueManger.getInstance().getInboxMessages(any())).thenReturn(mock(VectorUserNotificationType.class));
        Whitebox.invokeMethod(alert, "getMessageWithGuId","guId");
    }

     /**
     * @brief Method to test handleNotificationState
     */
    @Test
    public void test_handleNotificationState() throws Exception {
        Whitebox.invokeMethod(alert, "handleNotificationState");
    }

     /**
     * @brief Method to test handleNeriticLink
     */
    @Test
    public void test_handleNeriticLink() throws Exception {
        Whitebox.invokeMethod(alert, "handleNeriticLink", neriticLink);
    }

     /**
     * @brief Method to test removeInboxMessage.
     */
    @Test
    public void test_removeInboxMessage() throws Exception {
        when(NotificationQueueManger.getInstance(). getInboxMessages(any())).thenReturn(mock(VectorUserNotificationType.class));
        alert.removeInboxMessage("");
    }

     /**
     * @brief Method to test enableAllSportsTeamAlert.
     */
    @Test
    public void test_enableAllSportsTeamAlert() throws Exception {
        when( ServiceUtil.getUserDataService(any())).thenReturn(userDataService);
        when(userDataService.setSportsNotifications(any())).thenReturn(mock(StatusCode.class));
        when(userDataService.setSportsNotifications(new Bool(any())).isSuccessful()).thenReturn(true);
        alert.enableAllSportsTeamAlert(1);
    }

     /**
     * @brief Method to test setAllNotifications.
     */
    @Test
    public void test_setAllNotifications() throws Exception {
        ServiceManager mServiceManager = Mockito.mock(ServiceManager.class);
        Field field = alert.getClass().getDeclaredField("mServiceManager");
        field.setAccessible(true);
        Mockito.when(mServiceManager.getUserDataService(any())).thenReturn(Mockito.mock(ServiceStatus.class));
        field.set(alert,mServiceManager);
        PowerMockito.mockStatic(ServiceUtil.class);
        IUserDataService userDataService = Mockito.mock(IUserDataService.class);
        Mockito.when(ServiceUtil.getUserDataService(any())).thenReturn(userDataService);
        Mockito.when(userDataService.setAllNotificationsAsync(any(),any())).thenReturn(Mockito.mock(StatusCode.class));
        Mockito.when(userDataService.setAllNotificationsAsync(any(),any()).isSuccessful()).thenReturn(true);
        alert.setAllNotifications(1);
    }

     /**
     * @brief Method to test getAllNotificationStatus.
     */
    @Test
    public void test_getAllNotificationStatus() throws Exception {
        ServiceManager mServiceManager = Mockito.mock(ServiceManager.class);
        Field field = alert.getClass().getDeclaredField("mServiceManager");
        field.setAccessible(true);
        Mockito.when(mServiceManager.getUserDataService(any())).thenReturn(Mockito.mock(ServiceStatus.class));
        field.set(alert,mServiceManager);
        PowerMockito.mockStatic(ServiceUtil.class);
        IUserDataService userDataService = Mockito.mock(IUserDataService.class);
        Mockito.when(ServiceUtil.getUserDataService(any())).thenReturn(userDataService);
        Mockito.when(userDataService.getUserSettingsAsync(any())).thenReturn(Mockito.mock(StatusCode.class));
        Mockito.when(userDataService.getUserSettingsAsync(any()).isSuccessful()).thenReturn(true);
        alert.getAllNotificationStatus();
    }

     /**
     * @brief Method to test getAllArtistAndSongAlertStatus.
     */
    @Test
    public void test_getAllArtistAndSongAlertStatus() throws Exception {
        when(ServiceUtil.getUserDataService(any())).thenReturn(userDataService);
        when(userDataService.getArtistAndSongAlerts(any())).thenReturn(mock(StatusCode.class));
        when(userDataService.getArtistAndSongAlerts(any()).isSuccessful()).thenReturn(true);
        alert.getAllArtistAndSongAlertStatus();
    }

     /**
     * @brief Method to test test_getAllSportsTeamAlertStatus.
     */
    @Test
    public void test_getAllSportsTeamAlertStatus() throws Exception {
        ServiceManager mServiceManager = Mockito.mock(ServiceManager.class);
        Field field = alert.getClass().getDeclaredField("mServiceManager");
        field.setAccessible(true);
        Mockito.when(mServiceManager.getUserDataService(any())).thenReturn(Mockito.mock(ServiceStatus.class));
        field.set(alert,mServiceManager);
        PowerMockito.mockStatic(ServiceUtil.class);
        IUserDataService userDataService = Mockito.mock(IUserDataService.class);
        Mockito.when(ServiceUtil.getUserDataService(any())).thenReturn(userDataService);
        Mockito.when(userDataService.getUserSettingsAsync(any())).thenReturn(Mockito.mock(StatusCode.class));
        Mockito.when(userDataService.getUserSettingsAsync(any()).isSuccessful()).thenReturn(true);
        alert.getAllSportsTeamAlertStatus();
    }

     /**
     * @brief Method to test getNowPlayingCut.
     */
    @Test
    public void test_getNowPlayingCut() throws Exception {
        ServiceManager mServiceManager = Mockito.mock(ServiceManager.class);
        Field field = alert.getClass().getDeclaredField("mServiceManager");
        field.setAccessible(true);
        Mockito.when(mServiceManager.getUserDataService(any())).thenReturn(Mockito.mock(ServiceStatus.class));
        field.set(alert,mServiceManager);
        PowerMockito.mockStatic(ServiceUtil.class);
        IAudioPlayerService audioPlayerService = Mockito.mock(IAudioPlayerService.class);
        Mockito.when(ServiceUtil.getAudioPlayerService(any())).thenReturn(audioPlayerService);
        Mockito.when(audioPlayerService.getNowPlayingLiveChannelInformation(any())).thenReturn(mock(StatusCode.class));
        Mockito.when(audioPlayerService.getNowPlayingLiveChannelInformation(any()).isSuccessful()).thenReturn(true);
        Whitebox.invokeMethod(alert, "getNowPlayingCut");
    }

     /**
     * @brief Method to test getAlertTeamDetails.
     */
    @Test
    public void test_getAlertTeamDetails() throws Exception {
        Whitebox.invokeMethod(alert, "getAlertTeamDetails", nowPlayingSportsTeamAlertInfo, arrayMap, true);
    }

     /**
     * @brief Method to test notifyCurrentSportsDetails.
     */
    @Test
    public void test_notifyCurrentSportsDetails() throws Exception {
        Whitebox.invokeMethod(alert, "checkAndNotifyCurrentSportsDetails", nowPlayingSportsTeamAlertInfo);
    }

     /**
     * @brief Method to test setHomeAwayTeam.
     */
    @Test
    public void test_setHomeAwayTeam() throws Exception {
        Whitebox.invokeMethod(alert, "setHomeAwayTeam",true,nowPlayingSportsTeamAlertInfo,sportsTeamAlertInfo);
        Whitebox.invokeMethod(alert, "setHomeAwayTeam",false,nowPlayingSportsTeamAlertInfo,sportsTeamAlertInfo);
    }

     /**
     * @brief Method to test setHomeAwayTeam1.
     */
    @Test
    public void test_setHomeAwayTeam1() throws Exception {
        Whitebox.invokeMethod(alert, "setHomeAwayTeam",true,nowPlayingSportsTeamAlertInfo);
        Whitebox.invokeMethod(alert, "setHomeAwayTeam",false,nowPlayingSportsTeamAlertInfo);
    }

     /**
     * @brief Method to test getSportTeamAlertLogo.
     */
    @Test
    public void test_getSportTeamAlertLogo() throws Exception {
        Whitebox.invokeMethod(alert, "getSportTeamAlertLogo", nowPlayingSportsTeamAlertInfo, 1, 1, true);
    }

     /**
     * @brief Method to test setHomeAwayTeamLogoUriString.
     */
    @Test
    public void test_setHomeAwayTeamLogoUriString() throws Exception {
        Whitebox.invokeMethod(alert, "setHomeAwayTeamLogoUriString", true, nowPlayingSportsTeamAlertInfo, "uriString");
        Whitebox.invokeMethod(alert, "setHomeAwayTeamLogoUriString", false, nowPlayingSportsTeamAlertInfo, "uriString");
    }

     /**
     * @brief Method to test checkAndNotifyCurrentSportsDetails.
     */
    @Test
    public void test_checkAndNotifyCurrentSportsDetails() throws Exception {
        Whitebox.invokeMethod(alert, "checkAndNotifyCurrentSportsDetails", nowPlayingSportsTeamAlertInfo);
    }

     /**
     * @brief Method to test getSportsLeagueList.
     */
    @Test
    public void test_getSportsLeagueList() throws Exception {
        ServiceManager mServiceManager = Mockito.mock(ServiceManager.class);
        Field field = alert.getClass().getDeclaredField("mServiceManager");
        field.setAccessible(true);
        Mockito.when(mServiceManager.getUserDataService(any())).thenReturn(Mockito.mock(ServiceStatus.class));
        field.set(alert,mServiceManager);
        PowerMockito.mockStatic(ServiceUtil.class);
        ISportsService sportsService = Mockito.mock(ISportsService.class);
        Mockito.when(ServiceUtil.getSportsService(any())).thenReturn(sportsService);
        Mockito.when(sportsService.getLeagueListAsync(any())).thenReturn(mock(StatusCode.class));
        Whitebox.invokeMethod(alert, "getSportsLeagueList", vectorSportsLeagueAsyncResult);
    }

    /**
     * @brief Method to test getSportsTeamList(.
     */

    @Test
    public void test_getSportsTeamList() throws Exception {
        Whitebox.invokeMethod(alert, "getSportsTeamList",league,asyncResult);
    }

    /**
     * @brief Method to test getAsyncResultForSportsTeam.
     */

    @Test
    public void test_getAsyncResultForSportsTeam() throws Exception {
        Whitebox.invokeMethod(alert, "getAsyncResultForSportsTeam",1,true,true,1);
    }

    /**
     * @brief Method to test addOrRemoveSportsTeamAlert.
     */

    @Test
    public void test_addOrRemoveSportsTeamAlert() throws Exception {
        PowerMockito.mockStatic(ServiceUtil.class);
        IUserDataService userDataService = mock(IUserDataService.class);
        Mockito.when(mServiceManager.getUserDataService(any())).thenReturn(mock(ServiceStatus.class));
        Mockito.when(ServiceUtil.getUserDataService(any())).thenReturn(userDataService);
        Mockito.when(userDataService.addFavoriteItemAsync(any(),any())).thenReturn(Mockito.mock(StatusCode.class));
        Mockito.when(userDataService.addFavoriteItemAsync(any(),any()).isSuccessful()).thenReturn(true);
        Whitebox.invokeMethod(alert, "addOrRemoveSportsTeamAlert", sportsTeam, true, true, 1);
        Whitebox.invokeMethod(alert, "addOrRemoveSportsTeamAlert", sportsTeam, false, true, 1);
    }

    /**
     * @brief Method to test addSportTeamAlert.
     */

    @Test
    public void test_addSportTeamAlert() throws Exception {
        ServiceManager mServiceManager = Mockito.mock(ServiceManager.class);
        Field field = alert.getClass().getDeclaredField("mServiceManager");
        field.setAccessible(true);
        Mockito.when(mServiceManager.getUserDataService(any())).thenReturn(Mockito.mock(ServiceStatus.class));
        field.set(alert,mServiceManager);
        PowerMockito.mockStatic(ServiceUtil.class);
        Mockito.when(ServiceUtil.getUserDataService(any())).thenReturn(userDataService);
        when(userDataService.addSportsFavoriteItemAsync(any(),any())).thenReturn(mock(StatusCode.class));
        Whitebox.invokeMethod(alert, "addSportTeamAlert",sportsTeam,true,1);
    }

    /**
     * @brief Method to test notifySportsAlert.
     */

    @Test
    public void test_notifySportsAlert() throws Exception {
        Whitebox.invokeMethod(alert, "notifySportsAlert", 1,status);
    }

    /**
     * @brief Method to test removeSportTeamAlert.
     */

    @Test
    public void test_removeSportTeamAlert() throws Exception {
        ServiceManager mServiceManager = Mockito.mock(ServiceManager.class);
        Field field = alert.getClass().getDeclaredField("mServiceManager");
        field.setAccessible(true);
        Mockito.when(mServiceManager.getUserDataService(any())).thenReturn(Mockito.mock(ServiceStatus.class));
        field.set(alert,mServiceManager);
        PowerMockito.mockStatic(ServiceUtil.class);
        IUserDataService userDataService = Mockito.mock(IUserDataService.class);
        when(ServiceUtil.getUserDataService(any())).thenReturn(userDataService);
        when(userDataService.removeSportsFavoriteItemAsync(any(),any())).thenReturn(mock(StatusCode.class));
        Whitebox.invokeMethod(alert, "removeSportTeamAlert",sportsTeam,1);
    }

    /**
     * @brief Method to test getSportsFavoritesItems.
     */

    @Test
    public void test_getSportsFavoritesItems() throws Exception {
        ServiceManager mServiceManager = Mockito.mock(ServiceManager.class);
        Field field = alert.getClass().getDeclaredField("mServiceManager");
        field.setAccessible(true);
        Mockito.when(mServiceManager.getUserDataService(any())).thenReturn(Mockito.mock(ServiceStatus.class));
        field.set(alert,mServiceManager);
        PowerMockito.mockStatic(ServiceUtil.class);
        IUserDataService userDataService = Mockito.mock(IUserDataService.class);
        Mockito.when(ServiceUtil.getUserDataService(any())).thenReturn(userDataService);
        Mockito.when(userDataService.getSportsFavoritesAsync(any())).thenReturn(Mockito.mock(StatusCode.class));
        Mockito.when(userDataService.getSportsFavoritesAsync(any()).isSuccessful()).thenReturn(true);
        Whitebox.invokeMethod(alert, "getSportsFavoritesItems",asyncResult);
        Mockito.when(userDataService.getSportsFavoritesAsync(any()).isSuccessful()).thenReturn(false);
        Whitebox.invokeMethod(alert, "getSportsFavoritesItems",asyncResult);
    }

    /**
     * @brief Method to test notifyAllSportsTeamAlerts.
     */

    @Test
    public void test_notifyAllSportsTeamAlerts() throws Exception {
        Whitebox.invokeMethod(alert, "notifyAllSportsTeamAlerts",vectorSportsFavoriteItem,true,true);
    }

    /**
     * @brief Method to test setupCallBack.
     */

    @Test
    public void test_setupCallBack() throws Exception {
        Whitebox.invokeMethod(alert, "setupCallBack",sportsTeam,sportsTeamAlertInfoArrayList,true,counter,1,sportsAlertItem);
    }

    /**
     * @brief Method to test getSportTeamAlertLogoForList.
     */

    @Test
    public void test_getSportTeamAlertLogoForList() throws Exception {
        Whitebox.invokeMethod(alert, "getSportTeamAlertLogoForList",list,1,1,1,counter);
    }

    /**
     * @brief Method to test checkAndNotifySportsTeamAlertList.
     */

    @Test
    public void test_checkAndNotifySportsTeamAlertList() throws Exception {
        Whitebox.invokeMethod(alert, "checkAndNotifySportsTeamAlertList", counter, sportsTeamAlertInfoArrayList);
    }

    /**
     * @brief Method to test checkAndNotifyLeagueList.
     */

    @Test
    public void test_checkAndNotifyLeagueList() throws Exception {
        Whitebox.invokeMethod(alert, "checkAndNotifyLeagueList",counter,leagueInfo);
    }

    /**
     * @brief Method to test getAsyncResultForSportsTeamForLeague.
     */

    @Test
    public void test_getAsyncResultForSportsTeamForLeague() throws Exception {
        Whitebox.invokeMethod(alert, "getAsyncResultForSportsTeamForLeague", 1);
    }

    /**
     * @brief Method to test getSportTeamListLogo.
     */

    @Test
    public void test_getSportTeamListLogo() throws Exception {
        Whitebox.invokeMethod(alert, "getSportTeamListLogo", sportsTeamAlertInfoArrayList, 1, 1, counter, 1);
    }

    /**
     * @brief Method to test checkAndNotifySportsTeamListForLeague.
     */

    @Test
    public void test_checkAndNotifySportsTeamListForLeague() throws Exception {
        Whitebox.invokeMethod(alert, "checkAndNotifySportsTeamListForLeague", counter, sportsTeamAlertInfoArrayList, 1);
    }

    /**
     * @brief Method to test updateSportTeamAlert.
     */

    @Test
    public void test_updateSportTeamAlert() throws Exception {
        ServiceManager mServiceManager = Mockito.mock(ServiceManager.class);
        Field field = alert.getClass().getDeclaredField("mServiceManager");
        field.setAccessible(true);
        Mockito.when(mServiceManager.getUserDataService(any())).thenReturn(Mockito.mock(ServiceStatus.class));
        field.set(alert,mServiceManager);
        PowerMockito.mockStatic(ServiceUtil.class);
        Mockito.when(ServiceUtil.getUserDataService(any())).thenReturn(userDataService);
        when(userDataService.updateSportsFavoriteItemAsync(any(),any())).thenReturn(mock(StatusCode.class));
        Whitebox.invokeMethod(alert, "updateSportTeamAlert",sportsAlertItem);
    }

     /**
     * @brief Method to test handleNeriticApiLink.
     */
    @Test
    public void test_handleNeriticApiLink() throws Exception {
        Whitebox.invokeMethod(alert, " handleNeriticApiLink", neriticLink);
    }

    /**
     * @brief Method to test saveTunedChannelData(.
     */
    @Test
    public void test_saveTunedChannelData() throws Exception {
        ServiceManager mServiceManager = Mockito.mock(ServiceManager.class);
        Field field = alert.getClass().getDeclaredField("mServiceManager");
        field.setAccessible(true);
        Mockito.when(mServiceManager.getUserDataService(any())).thenReturn(Mockito.mock(ServiceStatus.class));
        field.set(alert,mServiceManager);
        PowerMockito.mockStatic(ServiceUtil.class);
        Mockito.when(ServiceUtil.getUserDataService(any())).thenReturn(userDataService);
        Whitebox.invokeMethod(alert, "saveTunedChannelData","wSid");
    }

    /**
     * @brief Method to test handleNeriticAppLink.
     */
    @Test
    public void test_handleNeriticAppLink() throws Exception {
        Whitebox.invokeMethod(alert, "handleNeriticAppLink",neriticLink);
    }

    /**
     * @brief Method to test notifyAllNotificationState.
     */
    @Test
    public void test_notifyAllNotificationState() throws Exception {
        Whitebox.invokeMethod(alert, "notifyAllNotificationState");
    }

    /**
     * @brief Method to test setCurrentMessageEventVisible.
     */
    @Test
    public void test_setCurrentMessageEventVisible() throws Exception {
        when(NotificationQueueManger.getInstance()).thenReturn(notificationQueueManger);
        UserNotification message = mock(UserNotification.class);
//        when(message.isNull()).thenReturn(false);
        alert.setCurrentMessageEventVisible(1);
    }

    /**
     * @brief Method to test clearArrayMap.
     */
    @Test
    public void test_clearArrayMap() throws Exception {
        Whitebox.invokeMethod(alert, "clearArrayMap");
    }

}






































































































































































































































