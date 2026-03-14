/*
 * @file      SiriusxmServiceHandlerTest.java
 * @brief     SiriusXM service handler testing class file.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth TS
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data;

        import android.os.Bundle;
        import android.os.Handler;
        import android.os.Message;
        import android.os.RemoteCallbackList;
        import android.os.RemoteException;


        import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.listener.AudioPlayerServiceListener;
        import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.ServiceUtil;
        import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmCommonInfo;
        import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmNotifications;
        import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.TestUtils;
        import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.BrowseChannelInfo;
        import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.CategoryInfoList;
        import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
        import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.DownloadingImageStatus;
        import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ForYouInfo;
        import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ISiriusxmDiagCallback;
        import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ISiriusxmServiceCallback;
        import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.LeagueInfo;
        import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.LiveProgress;
        import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetaData;
        import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetadataInfo;
        import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.NowPlayingSportsTeamAlertInfo;
        import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.PlayHeadControl;
        import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
        import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmPresetInfo;
        import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SportsTeamAlertInfo;
        import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.UserMessageInfo;
        import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
        import com.siriusxm.emma.generated.ArtistSongAlertEvent;
        import com.siriusxm.emma.generated.IAudioPlayerService;
        import com.siriusxm.emma.generated.IServiceListenerWeakPtr;
        import com.siriusxm.emma.generated.ServiceEvent;
        import com.siriusxm.emma.generated.ServiceManager;
        import com.siriusxm.emma.generated.ServiceState;
        import com.siriusxm.emma.generated.ServiceStatus;

        import junit.framework.TestCase;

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

        import java.lang.ref.WeakReference;
        import java.util.ArrayList;
        import java.util.List;
        import java.util.concurrent.atomic.AtomicLong;

        import static org.mockito.ArgumentMatchers.any;
        import static org.mockito.ArgumentMatchers.anyInt;
        import static org.mockito.Mockito.atLeastOnce;
        import static org.mockito.Mockito.verify;
        import static org.powermock.api.mockito.PowerMockito.doThrow;
        import static org.powermock.api.mockito.PowerMockito.mock;
        import static org.powermock.api.mockito.PowerMockito.when;

@RunWith(PowerMockRunner.class)
@PrepareForTest({
        LogUtility.class,
        Message.class,
        Handler.class,
        RemoteCallbackList.class,
        SiriusxmServiceHandler.class,
        ISiriusxmServiceCallback.class,
        RemoteException.class,
        SiriusxmServiceManager.class,
        SiriusxmCommonInfo.class})
@PowerMockListener(AnnotationEnabler.class)
/*
 * @brief Junit Test class for SiriusxmServiceHandler.
 */
public class  SiriusxmServiceHandlerTest {


    /**
     * Member variable for keeping the SiriusxmServiceHandler instance
     */
    @InjectMocks
    private SiriusxmServiceHandler mSiriusxmServiceHandler = new SiriusxmServiceHandler(mock(SiriusxmServiceManager.class));

    /**
     * Member variable for keeping the SiriusxmServiceManager instance
     */
    @Mock
    private WeakReference<SiriusxmServiceManager> mSiriusxmServiceInstance;

    /**
     * Member variable for keeping the instance of Message
     */
    @Mock
    private Message mMessage;

    /**
     * Member variable for keeping the instance of SiriusxmServiceManager
     */
    private SiriusxmServiceManager mSiriusxmServiceManager;

    /**
     * Member variable for keeping the instance of ISiriusxmServiceCallback
     */
    @Mock
    private ISiriusxmServiceCallback siriusxmServiceCallback;

    /**
     * Member variable for keeping the ISiriusxmDiagCallback instance
     */
    @Mock
    private ISiriusxmDiagCallback siriusxmDiagCallback;

    /**
     * Member variable for keeping the ISiriusxmServiceCallback instance
     */
    @Mock
    private RemoteCallbackList<ISiriusxmServiceCallback> mCallBacks;

    /**
     * Member variable for keeping the ISiriusxmDiagCallback instance
     */
    @Mock
    private RemoteCallbackList<ISiriusxmDiagCallback> mDiagCallBacks;

    /**
     * Member variable for keeping the LogUtility instance
     */
    @Mock
    private LogUtility mLogUtility;

    @Mock
    SiriusxmCommonInfo mSiriusxmCommonInfo;

    /**
     * @brief The setup method which will be invoked before all test cases.
     * @exception Exception : Throws Exceptions.
     */
    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(Message.class);
        PowerMockito.mockStatic(Handler.class);
        PowerMockito.mockStatic(RemoteCallbackList.class);
        PowerMockito.mockStatic(ISiriusxmServiceCallback.class);
        PowerMockito.mockStatic(SiriusxmServiceHandler.class);
        PowerMockito.mockStatic(SiriusxmCommonInfo.class);
//        Mockito.when(SiriusxmServiceManager.getInstance()).thenReturn(mSiriusxmServiceManager);
        Mockito.when(SiriusxmCommonInfo.getInstance()).thenReturn(mSiriusxmCommonInfo);
        PowerMockito.mockStatic(RemoteException.class);
        MockitoAnnotations.initMocks(this);
        Object obj = TestUtils.getFieldValue("mSiriusxmServiceInstance", mSiriusxmServiceHandler);
        mSiriusxmServiceManager = ((WeakReference<SiriusxmServiceManager>)obj).get();

    }

    /**
     * @brief Method to test handleMessage.
     */
    @Test
    public void testHandleMessage()  {
        when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        when(mSiriusxmServiceManager.beginBroadcast()).thenReturn(1);
        when(mSiriusxmServiceManager.getCallbackList()).thenReturn(mCallBacks);
        mSiriusxmServiceHandler.handleMessage(mMessage);
    }

    @Test
    public void test_serviceHandler() throws Exception{
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(mLogUtility);
        boolean onApp = SiriusxmCommonInfo.getInstance().isOnAppStop();
        Mockito.when(SiriusxmCommonInfo.getInstance()).thenReturn(mSiriusxmCommonInfo);
        when(SiriusxmCommonInfo.getInstance().isOnAppStop()).thenReturn(true);
        mMessage.what = SiriusxmConstants.AIDL_NOTIFY_VEHICLE_POWER_SERVICE_ON_APP_STOP;
        when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        when(mSiriusxmServiceManager.beginBroadcast()).thenReturn(1);
        when(mSiriusxmServiceManager.getCallbackList())
                .thenReturn(mCallBacks);
        when(mCallBacks.getBroadcastItem(anyInt()))
                .thenReturn(siriusxmServiceCallback);
        mSiriusxmServiceHandler.handleMessage(mMessage);
        verify(mSiriusxmServiceManager.getCallbackList().getBroadcastItem(anyInt()),atLeastOnce())
                .notifyVehiclePowerServiceOnAppStop();
        verify(mSiriusxmServiceManager, atLeastOnce()).getCallbackList();
        when(SiriusxmCommonInfo.getInstance().isOnAppStop()).thenReturn(false);
        mSiriusxmServiceHandler.handleMessage(mMessage);
    }

    /**
     * @brief Method to test onNotifyPlayState.
     */
    @Test
    public void test_handleMessage_onNotifyPlayState() throws RemoteException {
        mMessage.what = SiriusxmConstants.AIDL_NOTIFY_PLAY_STATE;
        mMessage.obj =1;
        when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        when(mSiriusxmServiceManager.beginBroadcast()).thenReturn(1);
        when(mSiriusxmServiceManager.getCallbackList())
                .thenReturn(mCallBacks);
        when(mCallBacks.getBroadcastItem(anyInt()))
                .thenReturn(siriusxmServiceCallback);
        mSiriusxmServiceHandler.handleMessage(mMessage);
        verify(mSiriusxmServiceManager.getCallbackList().getBroadcastItem(anyInt()),atLeastOnce())
                .onNotifyPlayState((int) mMessage.obj);
        verify(mSiriusxmServiceManager, atLeastOnce()).getCallbackList();
    }

    /**
     * @brief Method to test onNotifyChannelListChangeEvent.
     */
    @Test
    public void test_handleMessage_onNotifyChannelListChangeEvent() throws RemoteException {
        mMessage.what = SiriusxmConstants.AIDL_NOTIFY_CHANNEL_LIST_CHANGE_EVENT;
        mMessage.obj =1;
        when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        when(mSiriusxmServiceManager.beginBroadcast()).thenReturn(1);
        when(mSiriusxmServiceManager.getCallbackList())
                .thenReturn(mCallBacks);
        when(mCallBacks.getBroadcastItem(anyInt()))
                .thenReturn(siriusxmServiceCallback);
        mSiriusxmServiceHandler.handleMessage(mMessage);
        verify(mSiriusxmServiceManager.getCallbackList().getBroadcastItem(anyInt()),atLeastOnce())
                .onNotifyChannelListChangeEvent();
        verify(mSiriusxmServiceManager, atLeastOnce()).getCallbackList();
    }

    /**
     * @brief Method to test onNotifySwitchprofileStatus.
     */
    @Test
    public void test_handleMessage_onNotifySwitchprofileStatus() throws RemoteException {
        mMessage.what = SiriusxmConstants.AIDL_NOTIFY_SXM_CREATE_OR_SWITCH_PROFILE_STATUS;
        mMessage.obj =1;
        when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        when(mSiriusxmServiceManager.beginBroadcast()).thenReturn(1);
        when(mSiriusxmServiceManager.getCallbackList())
                .thenReturn(mCallBacks);
        when(mCallBacks.getBroadcastItem(anyInt()))
                .thenReturn(siriusxmServiceCallback);
        mSiriusxmServiceHandler.handleMessage(mMessage);
        verify(mSiriusxmServiceManager.getCallbackList().getBroadcastItem(anyInt()),atLeastOnce())
                .onNotifyProfileCreateOrSwitch(mMessage.arg1,mMessage.arg2);
        verify(mSiriusxmServiceManager, atLeastOnce()).getCallbackList();
    }

    /**
     * @brief Method to test onNotifyDirectTuneLiveMetaData.
     */
    @Test
    public void test_handleMessage_onNotifyDirectTuneLiveMetaData() throws RemoteException {
        mMessage.what = SiriusxmConstants.AIDL_NOTIFY_DIRECT_TUNE_LIVE_METADATA;
        when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        when(mSiriusxmServiceManager.beginBroadcast()).thenReturn(1);
        when(mSiriusxmServiceManager.getCallbackList())
                .thenReturn(mCallBacks);
        when(mCallBacks.getBroadcastItem(anyInt()))
                .thenReturn(siriusxmServiceCallback);
        mSiriusxmServiceHandler.handleMessage(mMessage);
        verify(mSiriusxmServiceManager.getCallbackList().getBroadcastItem(anyInt()),atLeastOnce())
                .onNotifyDirectTuneLiveMetaData((MetaData) mMessage.obj);
    }

    /**
     * @brief Method to test onNotifyLiveSportsChange.
     */
    @Test
    public void test_handleMessage_onNotifyLiveSportsChange() throws RemoteException {
        mMessage.what = SiriusxmConstants.AIDL_NOTIFY_LIVE_SPORTS_CHANGE;
        when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        when(mSiriusxmServiceManager.beginBroadcast()).thenReturn(1);
        when(mSiriusxmServiceManager.getCallbackList())
                .thenReturn(mCallBacks);
        when(mCallBacks.getBroadcastItem(anyInt()))
                .thenReturn(siriusxmServiceCallback);
        mSiriusxmServiceHandler.handleMessage(mMessage);
        verify(mSiriusxmServiceManager.getCallbackList().getBroadcastItem(anyInt()),atLeastOnce())
                .notifyLiveSportsUpdate();
        verify(mSiriusxmServiceManager, atLeastOnce()).getCallbackList();
    }

    /**
     * @brief Method to test onNotifyLogoUpdateEvent.
     */
    @Test
    public void test_handleMessage_onNotifyLogoUpdateEvent() throws RemoteException {
        mMessage.what = SiriusxmConstants.AIDL_NOTIFY_LOGO_UPDATE_EVENT;
        mMessage.obj =1;
        when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        when(mSiriusxmServiceManager.beginBroadcast()).thenReturn(1);
        when(mSiriusxmServiceManager.getCallbackList())
                .thenReturn(mCallBacks);
        when(mCallBacks.getBroadcastItem(anyInt()))
                .thenReturn(siriusxmServiceCallback);
        mSiriusxmServiceHandler.handleMessage(mMessage);
        verify(mSiriusxmServiceManager.getCallbackList().getBroadcastItem(anyInt()),atLeastOnce())
                .onNotifyLogoUpdateEvent((int) mMessage.obj);
        verify(mSiriusxmServiceManager, atLeastOnce()).getCallbackList();
    }

    /**
     * @brief Method to test onNotifyTimeShift.
     */
    @Test
    public void test_handleMessage_onNotifyTimeShift() throws RemoteException {
        mMessage.what = SiriusxmConstants.AIDL_NOTIFY_TIME_SHIFT;
        mMessage.obj =1;
        when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        when(mSiriusxmServiceManager.beginBroadcast()).thenReturn(1);
        when(mSiriusxmServiceManager.getCallbackList())
                .thenReturn(mCallBacks);
        when(mCallBacks.getBroadcastItem(anyInt()))
                .thenReturn(siriusxmServiceCallback);
        mSiriusxmServiceHandler.handleMessage(mMessage);
        verify(mSiriusxmServiceManager.getCallbackList().getBroadcastItem(anyInt()),atLeastOnce())
                .onNotifyTimeShift((int) mMessage.obj);
        verify(mSiriusxmServiceManager, atLeastOnce()).getCallbackList();
    }


    /**
     * @brief Method to test onNotifyChannelList.
     */
    @Test
    public void test_handleMessage_onNotifyChannelList() throws RemoteException {
        mMessage.what = SiriusxmConstants.AIDL_NOTIFY_CHANNEL_LIST;
        when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        when(mSiriusxmServiceManager.beginBroadcast()).thenReturn(1);
        when(mSiriusxmServiceManager.getCallbackList())
                .thenReturn(mCallBacks);
        when(mCallBacks.getBroadcastItem(anyInt()))
                .thenReturn(siriusxmServiceCallback);
        mSiriusxmServiceHandler.handleMessage(mMessage);
        verify(mSiriusxmServiceManager.getCallbackList().getBroadcastItem(anyInt()),atLeastOnce())
                .onNotifyChannelList();
        verify(mSiriusxmServiceManager, atLeastOnce()).getCallbackList();
    }

    /**
     * @brief Method to test onNotifyChannelListLogo.
     */
    @Test
    public void test_handleMessage_onNotifyChannelListLogo() throws RemoteException {
        mMessage.what = SiriusxmConstants.AIDL_NOTIFY_CHANNEL_LIST_LOGO_READY;
        when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        when(mSiriusxmServiceManager.beginBroadcast()).thenReturn(1);
        when(mSiriusxmServiceManager.getCallbackList())
                .thenReturn(mCallBacks);
        when(mCallBacks.getBroadcastItem(anyInt()))
                .thenReturn(siriusxmServiceCallback);
        mSiriusxmServiceHandler.handleMessage(mMessage);
        verify(mSiriusxmServiceManager.getCallbackList().getBroadcastItem(anyInt()),atLeastOnce())
                .onNotifyChannelListLogo((String) mMessage.obj, mMessage.arg1);
        verify(mSiriusxmServiceManager, atLeastOnce()).getCallbackList();
    }

    /**
     * @brief Method to test onNotifyChannelChange.
     */
    @Test
    public void test_handleMessage_onNotifyChannelChange() throws RemoteException {
        mMessage.what = SiriusxmConstants.AIDL_NOTIFY_CHANNEL_CHANGE;
        when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        when(mSiriusxmServiceManager.beginBroadcast()).thenReturn(1);
        when(mSiriusxmServiceManager.getCallbackList())
                .thenReturn(mCallBacks);
        when(mCallBacks.getBroadcastItem(anyInt()))
                .thenReturn(siriusxmServiceCallback);
        mSiriusxmServiceHandler.handleMessage(mMessage);
        verify(mSiriusxmServiceManager.getCallbackList().getBroadcastItem(anyInt()),atLeastOnce())
                .onNotifyChannelChange((ChannelInfo) mMessage.obj);
        verify(mSiriusxmServiceManager, atLeastOnce()).getCallbackList();
    }

    /**
     * @brief Method to test onNotifyMetaDataChange.
     */
    @Test
    public void test_handleMessage_onNotifyMetaDataChange() throws RemoteException {
        mMessage.what = SiriusxmConstants.AIDL_NOTIFY_METADATA_CHANGE;
        when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        when(mSiriusxmServiceManager.beginBroadcast()).thenReturn(1);
        when(mSiriusxmServiceManager.getCallbackList())
                .thenReturn(mCallBacks);
        when(mCallBacks.getBroadcastItem(anyInt()))
                .thenReturn(siriusxmServiceCallback);
        mSiriusxmServiceHandler.handleMessage(mMessage);
        verify(mSiriusxmServiceManager.getCallbackList().getBroadcastItem(anyInt()),atLeastOnce())
                .onNotifyMetaDataChange((MetadataInfo) mMessage.obj);
        verify(mSiriusxmServiceManager, atLeastOnce()).getCallbackList();
    }

    /**
     * @brief Method to test notifyWaveBandChange.
     */
    @Test
    public void test_handleMessage_notifyWaveBandChange() throws RemoteException {
        mMessage.what = SiriusxmConstants.AIDL_NOTIFY_BAND_CHANGE;
        mMessage.obj = 1;
        when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        when(mSiriusxmServiceManager.beginBroadcast()).thenReturn(1);
        when(mSiriusxmServiceManager.getCallbackList())
                .thenReturn(mCallBacks);
        when(mCallBacks.getBroadcastItem(anyInt()))
                .thenReturn(siriusxmServiceCallback);
        mSiriusxmServiceHandler.handleMessage(mMessage);
        verify(mSiriusxmServiceManager.getCallbackList().getBroadcastItem(anyInt()),atLeastOnce())
                .notifyWaveBandChange((int) mMessage.obj);
        verify(mSiriusxmServiceManager, atLeastOnce()).getCallbackList();
    }

    /**
     * @brief Method to test onNotifyServiceState.
     */
    @Test
    public void test_handleMessage_onNotifyServiceState() throws RemoteException {
        mMessage.what = SiriusxmConstants.AIDL_NOTIFY_SERVICE_STATE;
        mMessage.obj = 1;
        when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        when(mSiriusxmServiceManager.beginBroadcast()).thenReturn(1);
        when(mSiriusxmServiceManager.getCallbackList())
                .thenReturn(mCallBacks);
        when(mCallBacks.getBroadcastItem(anyInt()))
                .thenReturn(siriusxmServiceCallback);
        mSiriusxmServiceHandler.handleMessage(mMessage);
        verify(mSiriusxmServiceManager.getCallbackList().getBroadcastItem(anyInt()),atLeastOnce())
                .onNotifyServiceState((int) mMessage.obj);
        verify(mSiriusxmServiceManager, atLeastOnce()).getCallbackList();
    }

    /**
     * @brief Method to test notifySuperCategoryList.
     */
    @Test
    public void test_handleMessage_notifySuperCategoryList() throws RemoteException {
        mMessage.what = SiriusxmConstants.AIDL_NOTIFY_SUPER_CATEGORY_LIST;
        when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        when(mSiriusxmServiceManager.beginBroadcast()).thenReturn(1);
        when(mSiriusxmServiceManager.getCallbackList())
                .thenReturn(mCallBacks);
        when(mCallBacks.getBroadcastItem(anyInt()))
                .thenReturn(siriusxmServiceCallback);
        mSiriusxmServiceHandler.handleMessage(mMessage);
        verify(mSiriusxmServiceManager.getCallbackList().getBroadcastItem(anyInt()),atLeastOnce())
                .notifySuperCategoryList((CategoryInfoList) mMessage.obj);
        verify(mSiriusxmServiceManager, atLeastOnce()).getCallbackList();
    }

    /**
     * @brief Method to test notifyCategoryList.
     */
    @Test
    public void test_handleMessage_notifyCategoryList() throws RemoteException {
        mMessage.what = SiriusxmConstants.AIDL_NOTIFY_CATEGORY_LIST;
        when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        when(mSiriusxmServiceManager.beginBroadcast()).thenReturn(1);
        when(mSiriusxmServiceManager.getCallbackList())
                .thenReturn(mCallBacks);
        when(mCallBacks.getBroadcastItem(anyInt()))
                .thenReturn(siriusxmServiceCallback);
        mSiriusxmServiceHandler.handleMessage(mMessage);
        verify(mSiriusxmServiceManager.getCallbackList().getBroadcastItem(anyInt()),atLeastOnce())
                .notifyCategoryList((CategoryInfoList) mMessage.obj);
        verify(mSiriusxmServiceManager, atLeastOnce()).getCallbackList();
    }

    /**
     * @brief Method to test notifyFilteredChannelList.
     */
    @Test
    public void test_handleMessage_notifyFilteredChannelList() throws RemoteException {
        mMessage.what = SiriusxmConstants.AIDL_NOTIFY_FILTERED_CHANNEL_LIST;
        when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        when(mSiriusxmServiceManager.beginBroadcast()).thenReturn(1);
        when(mSiriusxmServiceManager.getCallbackList())
                .thenReturn(mCallBacks);
        when(mCallBacks.getBroadcastItem(anyInt()))
                .thenReturn(siriusxmServiceCallback);
        mSiriusxmServiceHandler.handleMessage(mMessage);
        verify(mSiriusxmServiceManager.getCallbackList().getBroadcastItem(anyInt()),atLeastOnce())
                .notifyFilteredChannelList((BrowseChannelInfo) mMessage.obj);
        verify(mSiriusxmServiceManager, atLeastOnce()).getCallbackList();
    }

    /**
     * @brief Method to test notifyLiveSportsList.
     */
    @Test
    public void test_handleMessage_notifyLiveSportsList() throws RemoteException {
        mMessage.what = SiriusxmConstants.AIDL_NOTIFY_LIVE_SPORTS_INFO_LIST;
        when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        when(mSiriusxmServiceManager.beginBroadcast()).thenReturn(1);
        when(mSiriusxmServiceManager.getCallbackList())
                .thenReturn(mCallBacks);
        when(mCallBacks.getBroadcastItem(anyInt()))
                .thenReturn(siriusxmServiceCallback);
        mSiriusxmServiceHandler.handleMessage(mMessage);
        verify(mSiriusxmServiceManager.getCallbackList().getBroadcastItem(anyInt()),atLeastOnce())
                .notifyLiveSportsList((List<MetadataInfo>) mMessage.obj);
        verify(mSiriusxmServiceManager, atLeastOnce()).getCallbackList();
    }

    /**
     * @brief Method to test onNotifyTuneRequestEvent.
     */
    @Test
    public void test_handleMessage_onNotifyTuneRequestEvent() throws RemoteException {
        mMessage.what = SiriusxmConstants.AIDL_NOTIFY_TUNE_REQUEST;
        mMessage.obj = true;
        when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        when(mSiriusxmServiceManager.beginBroadcast()).thenReturn(1);
        when(mSiriusxmServiceManager.getCallbackList())
                .thenReturn(mCallBacks);
        when(mCallBacks.getBroadcastItem(anyInt()))
                .thenReturn(siriusxmServiceCallback);
        mSiriusxmServiceHandler.handleMessage(mMessage);
        verify(mSiriusxmServiceManager.getCallbackList().getBroadcastItem(anyInt()),atLeastOnce())
                .onNotifyTuneRequestEvent(mMessage.arg1,(boolean) mMessage.obj);
        verify(mSiriusxmServiceManager, atLeastOnce()).getCallbackList();
    }

    /**
     * @brief Method to test onNotifyAudioAvailable.
     */
    @Test
    public void test_handleMessage_onNotifyAudioAvailable() throws RemoteException {
        Message mMessage = mock(Message.class);
        mMessage.what = SiriusxmConstants.AIDL_NOTIFY_AUDIO_AVAILABILITY;
        mMessage.obj = false;
        when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        when(mSiriusxmServiceManager.beginBroadcast()).thenReturn(1);
        when(mSiriusxmServiceManager.getCallbackList())
                .thenReturn(mCallBacks);
        when(mCallBacks.getBroadcastItem(anyInt()))
                .thenReturn(siriusxmServiceCallback);
        mSiriusxmServiceHandler.handleMessage(mMessage);
        verify(mSiriusxmServiceManager.getCallbackList().getBroadcastItem(anyInt()),atLeastOnce())
                .onNotifyAudioAvailable(mMessage.arg1,(boolean) mMessage.obj);
    }

    /**
     * @brief Method to test onNotifyRelatedChannelList.
     */
    @Test
    public void test_handleMessage_onNotifyRelatedChannelList() throws RemoteException {
        mMessage.what = SiriusxmConstants.AIDL_NOTIFY_RELATED_CHANNEL_LIST;
        when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        when(mSiriusxmServiceManager.beginBroadcast()).thenReturn(1);
        when(mSiriusxmServiceManager.getCallbackList())
                .thenReturn(mCallBacks);
        when(mCallBacks.getBroadcastItem(anyInt()))
                .thenReturn(siriusxmServiceCallback);
        mSiriusxmServiceHandler.handleMessage(mMessage);
        verify(mSiriusxmServiceManager.getCallbackList().getBroadcastItem(anyInt()),atLeastOnce())
                .onNotifyRelatedChannelList((List<ChannelInfo>) mMessage.obj);
        verify(mSiriusxmServiceManager, atLeastOnce()).getCallbackList();
    }

    /**
     * @brief Method to test notifyForYouList.
     */
    @Test
    public void test_handleMessage_notifyForYouList() throws RemoteException {
        mMessage.what = SiriusxmConstants.AIDL_NOTIFY_FOR_YOU_LIST;

        when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        when(mSiriusxmServiceManager.beginBroadcast()).thenReturn(1);
        when(mSiriusxmServiceManager.getCallbackList())
                .thenReturn(mCallBacks);
        when(mCallBacks.getBroadcastItem(anyInt()))
                .thenReturn(siriusxmServiceCallback);
        mSiriusxmServiceHandler.handleMessage(mMessage);
        verify(mSiriusxmServiceManager.getCallbackList().getBroadcastItem(anyInt()),atLeastOnce())
                .notifyForYouList((List<ForYouInfo>) mMessage.obj);
        verify(mSiriusxmServiceManager, atLeastOnce()).getCallbackList();
    }

    /**
     * @brief Method to test onNotifyImageUpdateState.
     */
    @Test
    public void test_handleMessage_onNotifyImageUpdateState() throws RemoteException {
        mMessage.what = SiriusxmConstants.AIDL_NOTIFY_IMAGE_STATE;

        when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        when(mSiriusxmServiceManager.beginBroadcast()).thenReturn(1);
        when(mSiriusxmServiceManager.getCallbackList())
                .thenReturn(mCallBacks);
        when(mCallBacks.getBroadcastItem(anyInt()))
                .thenReturn(siriusxmServiceCallback);
        mSiriusxmServiceHandler.handleMessage(mMessage);
        verify(mSiriusxmServiceManager.getCallbackList().getBroadcastItem(anyInt()),atLeastOnce())
                .onNotifyImageUpdateState((DownloadingImageStatus) mMessage.obj);
        verify(mSiriusxmServiceManager, atLeastOnce()).getCallbackList();
    }

    /**
     * @brief Method to test onNotifyFamilySafeValue.
     */
    @Test
    public void test_handleMessage_onNotifyFamilySafeValue() throws RemoteException {
        mMessage.what = SiriusxmConstants.AIDL_NOTIFY_FAMILY_SAFE;
        mMessage.obj = false;
        when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        when(mSiriusxmServiceManager.beginBroadcast()).thenReturn(1);
        when(mSiriusxmServiceManager.getCallbackList())
                .thenReturn(mCallBacks);
        when(mCallBacks.getBroadcastItem(anyInt()))
                .thenReturn(siriusxmServiceCallback);
        mSiriusxmServiceHandler.handleMessage(mMessage);
        verify(mSiriusxmServiceManager.getCallbackList().getBroadcastItem(anyInt()),atLeastOnce())
                .onNotifyFamilySafeValue((boolean) mMessage.obj);
    }

    /**
     * @brief Method to test onNotifyTuneStartValue.
     */
    @Test
    public void test_handleMessage_onNotifyTuneStartValue() throws RemoteException {
        mMessage.what = SiriusxmConstants.AIDL_NOTIFY_TUNE_START;
        mMessage.obj = false;
        when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        when(mSiriusxmServiceManager.beginBroadcast()).thenReturn(1);
        when(mSiriusxmServiceManager.getCallbackList())
                .thenReturn(mCallBacks);
        when(mCallBacks.getBroadcastItem(anyInt()))
                .thenReturn(siriusxmServiceCallback);
        mSiriusxmServiceHandler.handleMessage(mMessage);
        verify(mSiriusxmServiceManager.getCallbackList().getBroadcastItem(anyInt()),atLeastOnce())
                .onNotifyTuneStartValue((boolean) mMessage.obj);
    }

    /**
     * @brief Method to test onNotifyCurrentSportsTeamDetails.
     */
    @Test
    public void test_handleMessage_onNotifyCurrentSportsTeamDetails() throws RemoteException {
        mMessage.what = SiriusxmConstants.AIDL_NOTIFY_CURRENT_SPORTS_TEAM_ALERT;
        when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        when(mSiriusxmServiceManager.beginBroadcast()).thenReturn(1);
        when(mSiriusxmServiceManager.getCallbackList())
                .thenReturn(mCallBacks);
        when(mCallBacks.getBroadcastItem(anyInt()))
                .thenReturn(siriusxmServiceCallback);
        mSiriusxmServiceHandler.handleMessage(mMessage);
        verify(mSiriusxmServiceManager.getCallbackList().getBroadcastItem(anyInt()),atLeastOnce())
                .onNotifyCurrentSportsTeamDetails((NowPlayingSportsTeamAlertInfo) mMessage.obj);
    }

    /**
     * @brief Method to test onNotifyFavouriteSportsTeamList.
     */
    @Test
    public void test_handleMessage_onNotifyFavouriteSportsTeamList() throws RemoteException {
        mMessage.what = SiriusxmConstants.AIDL_NOTIFY_FAVORITE_SPORTS_TEAM_LIST;

        when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        when(mSiriusxmServiceManager.beginBroadcast()).thenReturn(1);
        when(mSiriusxmServiceManager.getCallbackList())
                .thenReturn(mCallBacks);
        when(mCallBacks.getBroadcastItem(anyInt()))
                .thenReturn(siriusxmServiceCallback);
        mSiriusxmServiceHandler.handleMessage(mMessage);
        verify(mSiriusxmServiceManager.getCallbackList().getBroadcastItem(anyInt()),atLeastOnce())
                .onNotifyFavouriteSportsTeamList((List<SportsTeamAlertInfo>) mMessage.obj);
        verify(mSiriusxmServiceManager, atLeastOnce()).getCallbackList();
    }

    /**
     * @brief Method to test onNotifySportsLeagueList.
     */
    @Test
    public void test_handleMessage_onNotifySportsLeagueList() throws RemoteException {
        mMessage.what = SiriusxmConstants.AIDL_NOTIFY_SPORTS_LEAGUE_LIST;

        when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        when(mSiriusxmServiceManager.beginBroadcast()).thenReturn(1);
        when(mSiriusxmServiceManager.getCallbackList())
                .thenReturn(mCallBacks);
        when(mCallBacks.getBroadcastItem(anyInt()))
                .thenReturn(siriusxmServiceCallback);
        mSiriusxmServiceHandler.handleMessage(mMessage);
        verify(mSiriusxmServiceManager.getCallbackList().getBroadcastItem(anyInt()),atLeastOnce())
                .onNotifySportsLeagueList((List<LeagueInfo>) mMessage.obj);
        verify(mSiriusxmServiceManager, atLeastOnce()).getCallbackList();
    }

    /**
     * @brief Method to test onNotifyUserMessageNotification.
     */
    @Test
    public void test_handleMessage_onNotifyUserMessageNotification() throws RemoteException {
        mMessage.what = SiriusxmConstants.AIDL_NOTIFY_USER_MESSAGE_NOTIFICATION;
        when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        when(mSiriusxmServiceManager.beginBroadcast()).thenReturn(1);
        when(mSiriusxmServiceManager.getCallbackList())
                .thenReturn(mCallBacks);
        when(mCallBacks.getBroadcastItem(anyInt()))
                .thenReturn(siriusxmServiceCallback);
        mSiriusxmServiceHandler.handleMessage(mMessage);
        verify(mSiriusxmServiceManager.getCallbackList().getBroadcastItem(anyInt()),atLeastOnce())
                .onNotifyUserMessageNotification((UserMessageInfo) mMessage.obj);
    }

    /**
     * @brief Method to test onNotifyScreenNavigationEvent.
     */
    @Test
    public void test_handleMessage_onNotifyScreenNavigationEvent() throws RemoteException {
        mMessage.what = SiriusxmConstants.AIDL_NOTIFY_SCREEN_NAVIGATION_EVENT;
        when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        when(mSiriusxmServiceManager.beginBroadcast()).thenReturn(1);
        when(mSiriusxmServiceManager.getCallbackList())
                .thenReturn(mCallBacks);
        when(mMessage.getData())
                .thenReturn(new Bundle());
        when(mCallBacks.getBroadcastItem(anyInt()))
                .thenReturn(siriusxmServiceCallback);
        mSiriusxmServiceHandler.handleMessage(mMessage);
        verify(mSiriusxmServiceManager.getCallbackList().getBroadcastItem(anyInt()),atLeastOnce())
                .onNotifyScreenNavigationEvent((String) mMessage.obj,
                        mMessage.getData()
                                .getString(SiriusxmConstants.SCREEN_NAVIGATION_PARAM,
                                        null));
    }

    /**
     * @brief Method to test onNotifyAllNotificationStatus.
     */
    @Test
    public void test_handleMessage_onNotifyAllNotificationStatus() throws RemoteException {
        mMessage.what = SiriusxmConstants.AIDL_NOTIFY_ALL_NOTIFICATION_STATUS;
        mMessage.obj = false;
        when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        when(mSiriusxmServiceManager.beginBroadcast()).thenReturn(1);
        when(mSiriusxmServiceManager.getCallbackList())
                .thenReturn(mCallBacks);
        when(mCallBacks.getBroadcastItem(anyInt()))
                .thenReturn(siriusxmServiceCallback);
        mSiriusxmServiceHandler.handleMessage(mMessage);
        verify(mSiriusxmServiceManager.getCallbackList().getBroadcastItem(anyInt()),atLeastOnce())
                .onNotifyAllNotificationStatus((boolean) mMessage.obj);
    }

    /**
     * @brief Method to test onNotifyAllArtistSongAlertStatus.
     */
    @Test
    public void test_handleMessage_onNotifyAllArtistSongAlertStatus() throws RemoteException {
        mMessage.what = SiriusxmConstants.AIDL_NOTIFY_ALL_ARTIST_SONG_ALERT_STATUS;
        mMessage.obj = false;
        when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        when(mSiriusxmServiceManager.beginBroadcast()).thenReturn(1);
        when(mSiriusxmServiceManager.getCallbackList())
                .thenReturn(mCallBacks);
        when(mCallBacks.getBroadcastItem(anyInt()))
                .thenReturn(siriusxmServiceCallback);
        mSiriusxmServiceHandler.handleMessage(mMessage);
        verify(mSiriusxmServiceManager.getCallbackList().getBroadcastItem(anyInt()),atLeastOnce())
                .onNotifyAllArtistSongAlertStatus((boolean) mMessage.obj);
    }

    /**
     * @brief Method to test onNotifyAllSportsTeamAlertStatus.
     */
    @Test
    public void test_handleMessage_onNotifyAllSportsTeamAlertStatus() throws RemoteException {
        mMessage.what = SiriusxmConstants.AIDL_NOTIFY_ALL_SPORT_TEAM_NOTIFICATION_STATUS;
        mMessage.obj = false;
        when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        when(mSiriusxmServiceManager.beginBroadcast()).thenReturn(1);
        when(mSiriusxmServiceManager.getCallbackList())
                .thenReturn(mCallBacks);
        when(mCallBacks.getBroadcastItem(anyInt()))
                .thenReturn(siriusxmServiceCallback);
        mSiriusxmServiceHandler.handleMessage(mMessage);
        verify(mSiriusxmServiceManager.getCallbackList().getBroadcastItem(anyInt()),atLeastOnce())
                .onNotifyAllSportsTeamAlertStatus((boolean) mMessage.obj);
    }

    /**
     * @brief Method to test onNotifySignalStateChangeEvent.
     */
    @Test
    public void test_handleMessage_onNotifySignalStateChangeEvent() throws RemoteException {
        mMessage.what = SiriusxmConstants.AIDL_NOTIFY_SIGNAL_STATE_CHANGE_EVENT;
        mMessage.obj = false;
        when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        when(mSiriusxmServiceManager.beginBroadcast()).thenReturn(1);
        when(mSiriusxmServiceManager.getCallbackList())
                .thenReturn(mCallBacks);
        when(mCallBacks.getBroadcastItem(anyInt()))
                .thenReturn(siriusxmServiceCallback);
        mSiriusxmServiceHandler.handleMessage(mMessage);
        verify(mSiriusxmServiceManager.getCallbackList().getBroadcastItem(anyInt()),atLeastOnce())
                .onNotifySignalStateChangeEvent((boolean) mMessage.obj);
    }

    /**
     * @brief Method to test onPresetChanged.
     */
    @Test
    public void test_handleMessage_onPresetChanged() throws RemoteException {
        mMessage.what = SiriusxmConstants.AIDL_NOTIFY_PRESET_STATUS;
        mMessage.arg1 = 1;
        when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        when(mSiriusxmServiceManager.beginBroadcast()).thenReturn(1);
        when(mSiriusxmServiceManager.getCallbackList())
                .thenReturn(mCallBacks);
        when(mCallBacks.getBroadcastItem(anyInt()))
                .thenReturn(siriusxmServiceCallback);
        mSiriusxmServiceHandler.handleMessage(mMessage);
        verify(mSiriusxmServiceManager.getCallbackList().getBroadcastItem(anyInt()),atLeastOnce())
                .onPresetChanged(mMessage.arg2,
                        (SiriusxmPresetInfo) mMessage.obj);
    }

    /**
     * @brief Method to test onPresetAccountSxmChanged.
     */
    @Test
    public void test_handleMessage_onPresetAccountSxmChanged() throws RemoteException {
        mMessage.what = SiriusxmConstants.AIDL_NOTIFY_PRESET_ACCOUNT_SXM_STATUS;
        mMessage.arg1 = 1;
        when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        when(mSiriusxmServiceManager.beginBroadcast()).thenReturn(1);
        when(mSiriusxmServiceManager.getCallbackList())
                .thenReturn(mCallBacks);
        when(mCallBacks.getBroadcastItem(anyInt()))
                .thenReturn(siriusxmServiceCallback);
        mSiriusxmServiceHandler.handleMessage(mMessage);
        verify(mSiriusxmServiceManager.getCallbackList().getBroadcastItem(anyInt()),atLeastOnce())
                .onPresetAccountSxmChanged(mMessage.arg1,
                        (SiriusxmPresetInfo) mMessage.obj);
    }

    /**
     * @brief Method to test onNotifySportsTeamListForLeague.
     */
    @Test
    public void test_handleMessage_onNotifySportsTeamListForLeague() throws RemoteException {
        mMessage.what = SiriusxmConstants.AIDL_NOTIFY_SPORTS_TEAM_LIST_FOR_LEAGUE;
        mMessage.arg1 = 1;
        when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        when(mSiriusxmServiceManager.beginBroadcast()).thenReturn(1);
        when(mSiriusxmServiceManager.getCallbackList())
                .thenReturn(mCallBacks);
        when(mCallBacks.getBroadcastItem(anyInt()))
                .thenReturn(siriusxmServiceCallback);
        mSiriusxmServiceHandler.handleMessage(mMessage);
        verify(mSiriusxmServiceManager.getCallbackList().getBroadcastItem(anyInt()),atLeastOnce())
                .onNotifySportsTeamListForLeague(mMessage.arg1,
                        (List<SportsTeamAlertInfo>) mMessage.obj);
    }

    /**
     * @brief Method to test onNotifyContactPhoneNumber.
     */
    @Test
    public void test_handleMessage_onNotifyContactPhoneNumber() throws RemoteException {
        mMessage.what = SiriusxmConstants.AIDL_NOTIFY_CONTACT_PHONE_NUMBER;
        when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        when(mSiriusxmServiceManager.beginBroadcast()).thenReturn(1);
        when(mSiriusxmServiceManager.getCallbackList())
                .thenReturn(mCallBacks);
        when(mCallBacks.getBroadcastItem(anyInt()))
                .thenReturn(siriusxmServiceCallback);
        mSiriusxmServiceHandler.handleMessage(mMessage);
        verify(mSiriusxmServiceManager.getCallbackList().getBroadcastItem(anyInt()),atLeastOnce())
                .onNotifyContactPhoneNumber(
                        (String) mMessage.obj);
    }

    /**
     * @brief Method to test onNotifyContactPhoneNumber.
     */
    @Test
    public void test_handleMessage_notifyCallStatusChanged() throws RemoteException {
        mMessage.what = SiriusxmConstants.AIDL_NOTIFY_CALL_STATUS_CHANGE;
        mMessage.obj = false;
        when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        when(mSiriusxmServiceManager.beginBroadcast()).thenReturn(1);
        when(mSiriusxmServiceManager.getCallbackList())
                .thenReturn(mCallBacks);
        when(mCallBacks.getBroadcastItem(anyInt()))
                .thenReturn(siriusxmServiceCallback);
        mSiriusxmServiceHandler.handleMessage(mMessage);
        verify(mSiriusxmServiceManager.getCallbackList().getBroadcastItem(anyInt()),atLeastOnce())
                .notifyCallStatusChanged(
                        (boolean) mMessage.obj);
    }

    /**
     * @brief Method to test onNotifyContactPhoneNumber.
     */
    @Test
    public void test_handleMessage_onNotifyChannelNotAvailable() throws RemoteException {
        mMessage.what = SiriusxmConstants.AIDL_NOTIFY_NOT_CHANNEL_AVAILABLE;
        when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        when(mSiriusxmServiceManager.beginBroadcast()).thenReturn(1);
        when(mSiriusxmServiceManager.getCallbackList())
                .thenReturn(mCallBacks);
        when(mCallBacks.getBroadcastItem(anyInt()))
                .thenReturn(siriusxmServiceCallback);
        mSiriusxmServiceHandler.handleMessage(mMessage);
        verify(mSiriusxmServiceManager.getCallbackList().getBroadcastItem(anyInt()),atLeastOnce())
                .onNotifyChannelNotAvailable();
    }

    /**
     * @brief Method to test onNotifyContactPhoneNumber.
     */
    @Test
    public void test_handleMessage_notifyAntennaStateChangeEvent() throws RemoteException {
        mMessage.what = SiriusxmConstants.AIDL_NOTIFY_ANTENNA_STATE_CHANGE_EVENT;
        mMessage.obj = false;
        when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        when(mSiriusxmServiceManager.beginBroadcast()).thenReturn(1);
        when(mSiriusxmServiceManager.getCallbackList())
                .thenReturn(mCallBacks);
        when(mCallBacks.getBroadcastItem(anyInt()))
                .thenReturn(siriusxmServiceCallback);
        mSiriusxmServiceHandler.handleMessage(mMessage);
        verify(mSiriusxmServiceManager.getCallbackList().getBroadcastItem(anyInt()),atLeastOnce())
                .notifyAntennaStateChangeEvent((boolean) mMessage.obj);
    }

    /**
     * @brief Method to test onNotifyContactPhoneNumber.
     */
    @Test
    public void test_handleMessage_notifyProfileStatusChanged() throws RemoteException {
        mMessage.what = SiriusxmConstants.AIDL_NOTIFY_BT_PROFILE_CHANGE;
        mMessage.obj = false;
        when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        when(mSiriusxmServiceManager.beginBroadcast()).thenReturn(1);
        when(mSiriusxmServiceManager.getCallbackList())
                .thenReturn(mCallBacks);
        when(mCallBacks.getBroadcastItem(anyInt()))
                .thenReturn(siriusxmServiceCallback);
        mSiriusxmServiceHandler.handleMessage(mMessage);
        verify(mSiriusxmServiceManager.getCallbackList().getBroadcastItem(anyInt()),atLeastOnce())
                .notifyProfileStatusChanged((boolean) mMessage.obj);
    }

    /**
     * @brief Method to test onNotifyContactPhoneNumber.
     */
    @Test
    public void test_handleMessage_onNotifyProfileCreateOrSwitch() throws RemoteException {
        mMessage.what = SiriusxmConstants.AIDL_NOTIFY_BT_PROFILE_CHANGE;
        mMessage.obj = false;
        when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        when(mSiriusxmServiceManager.beginBroadcast()).thenReturn(1);
        when(mSiriusxmServiceManager.getCallbackList())
                .thenReturn(mCallBacks);
        when(mCallBacks.getBroadcastItem(anyInt()))
                .thenReturn(siriusxmServiceCallback);
        mSiriusxmServiceHandler.handleMessage(mMessage);
        verify(mSiriusxmServiceManager.getCallbackList().getBroadcastItem(anyInt()),atLeastOnce())
                .notifyProfileStatusChanged((boolean) mMessage.obj);
    }

    /**
     * @brief Method to test onNotifyContactPhoneNumber.
     */
    @Test
    public void test_handleMessage_onNotifyProfileDelete() throws RemoteException {
        mMessage.what = SiriusxmConstants.AIDL_NOTIFY_SXM_DELETE_PROFILE_STATUS;
        mMessage.obj = 1;
        when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        when(mSiriusxmServiceManager.beginBroadcast()).thenReturn(1);
        when(mSiriusxmServiceManager.getCallbackList())
                .thenReturn(mCallBacks);
        when(mCallBacks.getBroadcastItem(anyInt()))
                .thenReturn(siriusxmServiceCallback);
        mSiriusxmServiceHandler.handleMessage(mMessage);
        verify(mSiriusxmServiceManager.getCallbackList().getBroadcastItem(anyInt()),atLeastOnce())
                .onNotifyProfileDelete((int) mMessage.obj);
    }

    /**
     * @brief Method to test onNotifyContactPhoneNumber.
     */
    @Test
    public void test_handleMessage_onNotifySiriusxmPresetList() throws RemoteException {
        mMessage.what = SiriusxmConstants.AIDL_NOTIFY_SXM_PRESET_LIST;
        when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        when(mSiriusxmServiceManager.beginBroadcast()).thenReturn(1);
        when(mSiriusxmServiceManager.getCallbackList())
                .thenReturn(mCallBacks);
        when(mCallBacks.getBroadcastItem(anyInt()))
                .thenReturn(siriusxmServiceCallback);
        mSiriusxmServiceHandler.handleMessage(mMessage);
        verify(mSiriusxmServiceManager.getCallbackList().getBroadcastItem(anyInt()),atLeastOnce())
                .onNotifySiriusxmPresetList((List<SiriusxmPresetInfo>) mMessage.obj);
    }

    /**
     * @brief Method to test onNotifyContactPhoneNumber.
     */
    @Test
    public void test_handleMessage_onNotifyPresetGameEventInfo() throws RemoteException {
        mMessage.what = SiriusxmConstants.AIDL_NOTIFY_SXM_PRESET_GAME_EVENT;
        when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        when(mSiriusxmServiceManager.beginBroadcast()).thenReturn(1);
        when(mSiriusxmServiceManager.getCallbackList())
                .thenReturn(mCallBacks);
        when(mCallBacks.getBroadcastItem(anyInt()))
                .thenReturn(siriusxmServiceCallback);
        mSiriusxmServiceHandler.handleMessage(mMessage);
        verify(mSiriusxmServiceManager.getCallbackList().getBroadcastItem(anyInt()),atLeastOnce())
                .onNotifyPresetGameEventInfo((SiriusxmPresetInfo) mMessage.obj);
    }

    /**
     * @brief Method to test onNotifyContactPhoneNumber.
     */
    @Test
    public void test_handleMessage_onNotifyPresetTuneFailed() throws RemoteException {
        mMessage.what = SiriusxmConstants.AIDL_NOTIFY_SXM_PRESET_TUNE_FAILED;
        mMessage.obj = 1;
        when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        when(mSiriusxmServiceManager.beginBroadcast()).thenReturn(1);
        when(mSiriusxmServiceManager.getCallbackList())
                .thenReturn(mCallBacks);
        when(mCallBacks.getBroadcastItem(anyInt()))
                .thenReturn(siriusxmServiceCallback);
        mSiriusxmServiceHandler.handleMessage(mMessage);
        verify(mSiriusxmServiceManager.getCallbackList().getBroadcastItem(anyInt()),atLeastOnce())
                .onNotifyPresetTuneFailed((int) mMessage.obj);
    }

    /**
     * @brief Method to test onNotifyContactPhoneNumber.
     */
    @Test
    public void test_handleMessage_onNotifySubscriptionStatusChange() throws RemoteException {
        mMessage.what = SiriusxmConstants.AIDL_NOTIFY_SXM_SUBSCRIPTION_CHANGE;
        mMessage.obj = 1;
        when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        when(mSiriusxmServiceManager.beginBroadcast()).thenReturn(1);
        when(mSiriusxmServiceManager.getCallbackList())
                .thenReturn(mCallBacks);
        when(mCallBacks.getBroadcastItem(anyInt()))
                .thenReturn(siriusxmServiceCallback);
        mSiriusxmServiceHandler.handleMessage(mMessage);
        verify(mSiriusxmServiceManager.getCallbackList().getBroadcastItem(anyInt()),atLeastOnce())
                .onNotifySubscriptionStatusChange((int) mMessage.obj);
    }

    /**
     * @brief Method to test onNotifyContactPhoneNumber.
     */
    @Test
    public void test_handleMessage_onNotifyLiveProgressChange() throws RemoteException {
        mMessage.what = SiriusxmConstants.AIDL_NOTIFY_LIVE_PROGRESS_CHANGE;
        when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        when(mSiriusxmServiceManager.beginBroadcast()).thenReturn(1);
        when(mSiriusxmServiceManager.getCallbackList())
                .thenReturn(mCallBacks);
        when(mCallBacks.getBroadcastItem(anyInt()))
                .thenReturn(siriusxmServiceCallback);
        mSiriusxmServiceHandler.handleMessage(mMessage);
        verify(mSiriusxmServiceManager.getCallbackList().getBroadcastItem(anyInt()),atLeastOnce())
                .onNotifyLiveProgressChange((LiveProgress) mMessage.obj);
    }

    /**
     * @brief Method to test onNotifyLiveSportsChange.
     */
    @Test
    public void test_handleMessage_onNotifyLiveSportsChange_remote() throws RemoteException {
        mMessage.what = SiriusxmConstants.AIDL_NOTIFY_LIVE_SPORTS_CHANGE;
        when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        when(mSiriusxmServiceManager.beginBroadcast()).thenReturn(1);
        when(mSiriusxmServiceManager.getCallbackList())
                .thenReturn(mCallBacks);
        when(mCallBacks.getBroadcastItem(anyInt()))
                .thenReturn(siriusxmServiceCallback);
        mSiriusxmServiceHandler.handleMessage(mMessage);
        doThrow(new RemoteException()).when(siriusxmServiceCallback).notifyLiveSportsUpdate();
    }

    /**
     * @brief Method to test onNotifyLiveSportsChange.
     */
    @Test
    public void test_handleMessage_onNotifyLiveSportsChange_IllegalStateException() throws Exception {
        mMessage.what = SiriusxmConstants.AIDL_NOTIFY_LIVE_PROGRESS_CHANGE;
        when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        when(mSiriusxmServiceManager.beginBroadcast()).thenReturn(1);
        when(mSiriusxmServiceManager.getCallbackList())
                .thenReturn(mCallBacks);
        when(mCallBacks.getBroadcastItem(anyInt()))
                .thenReturn(siriusxmServiceCallback);
        mSiriusxmServiceHandler.handleMessage(mMessage);
        doThrow(new IllegalStateException()).when(siriusxmServiceCallback).notifyLiveSportsUpdate();
    }

    /**
     * @brief Method to test onNotifyLiveSportsChange.
     */
    @Test
    public void test_handleMessage_onNotifyLiveSportsChange_default() {
        mMessage.what = SiriusxmConstants.INVALID_VALUE;
        when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        when(mSiriusxmServiceManager.beginBroadcast()).thenReturn(1);
        when(mSiriusxmServiceManager.getCallbackList())
                .thenReturn(mCallBacks);
        when(mCallBacks.getBroadcastItem(anyInt()))
                .thenReturn(siriusxmServiceCallback);
        mSiriusxmServiceHandler.handleMessage(mMessage);
    }

    /**
     * @brief Method to test onNotifyUpdateLowestIndexPreset.
     */
    @Test
    public void test_handleMessage_onNotifyUpdateLowestIndexPreset() throws Exception{
        mMessage.what = SiriusxmConstants.AIDL_NOTIFY_UPDATE_LOWEST_PRESET;
        when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        when(mSiriusxmServiceManager.beginBroadcast()).thenReturn(1);
        when(mSiriusxmServiceManager.getCallbackList())
                .thenReturn(mCallBacks);
        when(mCallBacks.getBroadcastItem(anyInt()))
                .thenReturn(siriusxmServiceCallback);
        mSiriusxmServiceHandler.handleMessage(mMessage);
        verify(mSiriusxmServiceManager.getCallbackList().getBroadcastItem(anyInt()),atLeastOnce())
                .onNotifyUpdateLowestIndexPreset();
        verify(mSiriusxmServiceManager, atLeastOnce()).getCallbackList();
    }

    /**
     * @brief Method to test onNotifySportsTeamAlertStatus.
     */
    @Test
    public void test_onNotifySportsTeamAlertStatus() throws Exception{
        mMessage.what = SiriusxmConstants.AIDL_NOTIFY_SPORTS_TEAM_ALERT_STATUS;
        mMessage.obj =1;
        when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        when(mSiriusxmServiceManager.beginBroadcast()).thenReturn(1);
        when(mSiriusxmServiceManager.getCallbackList())
                .thenReturn(mCallBacks);
        when(mCallBacks.getBroadcastItem(anyInt()))
                .thenReturn(siriusxmServiceCallback);
        mSiriusxmServiceHandler.handleMessage(mMessage);
        verify(mSiriusxmServiceManager.getCallbackList().getBroadcastItem(anyInt()),atLeastOnce())
                .onNotifySportsTeamAlertStatus(mMessage.arg1,mMessage.arg2);
        verify(mSiriusxmServiceManager, atLeastOnce()).getCallbackList();
    }

    /**
     * @brief Method to test notifySportsBannerEvent.
     */
    @Test
    public void test_notifySportsBannerEvent() throws Exception {
        mMessage.what = SiriusxmConstants.AIDL_NOTIFY_SPORTS_BANNER_LIST;
        when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        when(mSiriusxmServiceManager.beginBroadcast()).thenReturn(1);
        when(mSiriusxmServiceManager.getCallbackList())
                .thenReturn(mCallBacks);
        when(mCallBacks.getBroadcastItem(anyInt()))
                .thenReturn(siriusxmServiceCallback);
        mSiriusxmServiceHandler.handleMessage(mMessage);
        verify(mSiriusxmServiceManager.getCallbackList().getBroadcastItem(anyInt()),atLeastOnce())
                .notifySportsBannerEvent((List<ChannelInfo>) mMessage.obj);
        verify(mSiriusxmServiceManager, atLeastOnce()).getCallbackList();
    }

    /**
     * @brief Method to test notifyUserInboxMessageChangeEvent.
     */
    @Test
    public void test_notifyUserInboxMessageChangeEvent() throws Exception {
        mMessage.what = SiriusxmConstants.AIDL_NOTIFY_USER_INBOX_MESSAGE_CHANGE_EVENT;
        when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        when(mSiriusxmServiceManager.beginBroadcast()).thenReturn(1);
        when(mSiriusxmServiceManager.getCallbackList())
                .thenReturn(mCallBacks);
        when(mCallBacks.getBroadcastItem(anyInt()))
                .thenReturn(siriusxmServiceCallback);
        mSiriusxmServiceHandler.handleMessage(mMessage);
        verify(mSiriusxmServiceManager.getCallbackList().getBroadcastItem(anyInt()),atLeastOnce())
                .notifyUserInboxMessageChangeEvent((ArrayList<String>) mMessage.obj);
        verify(mSiriusxmServiceManager, atLeastOnce()).getCallbackList();
    }

    /**
     * @brief Method to test notifyAllInboxMessages.
     */
    @Test
    public void test_notifyAllInboxMessages() throws Exception {
        mMessage.what = SiriusxmConstants.AIDL_NOTIFY_ALL_INBOX_MESSAGES;
        when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        when(mSiriusxmServiceManager.beginBroadcast()).thenReturn(1);
        when(mSiriusxmServiceManager.getCallbackList())
                .thenReturn(mCallBacks);
        when(mCallBacks.getBroadcastItem(anyInt()))
                .thenReturn(siriusxmServiceCallback);
        mSiriusxmServiceHandler.handleMessage(mMessage);
        verify(mSiriusxmServiceManager.getCallbackList().getBroadcastItem(anyInt()),atLeastOnce())
                .notifyAllInboxMessages((ArrayList<UserMessageInfo>) mMessage.obj);
        verify(mSiriusxmServiceManager, atLeastOnce()).getCallbackList();
    }

    /**
     * @brief Method to test notifyPlayHeadControl.
     */
    @Test
    public void test_notifyPlayHeadControl() throws Exception {
        mMessage.what = SiriusxmConstants.AIDL_NOTIFY_PLAY_HEAD_CONTROL;
        when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        when(mSiriusxmServiceManager.beginBroadcast()).thenReturn(1);
        when(mSiriusxmServiceManager.getCallbackList())
                .thenReturn(mCallBacks);
        when(mCallBacks.getBroadcastItem(anyInt()))
                .thenReturn(siriusxmServiceCallback);
        mSiriusxmServiceHandler.handleMessage(mMessage);
        verify(mSiriusxmServiceManager.getCallbackList().getBroadcastItem(anyInt()),atLeastOnce())
                .notifyPlayHeadControl((PlayHeadControl) mMessage.obj);
        verify(mSiriusxmServiceManager, atLeastOnce()).getCallbackList();
    }

    /**
     * @brief Method to test onNotifyIvsmAudioPlayCompleteEvent.
     */
    @Test
    public void test_onNotifyIvsmAudioPlayCompleteEvent () throws Exception {
        mMessage.what = SiriusxmConstants.AIDL_NOTIFY_IVSM_AUDIO_PLAY_COMPLETE;
        when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        when(mSiriusxmServiceManager.beginBroadcast()).thenReturn(1);
        when(mSiriusxmServiceManager.getCallbackList())
                .thenReturn(mCallBacks);
        when(mCallBacks.getBroadcastItem(anyInt()))
                .thenReturn(siriusxmServiceCallback);
        mSiriusxmServiceHandler.handleMessage(mMessage);
        verify(mSiriusxmServiceManager.getCallbackList().getBroadcastItem(anyInt()),atLeastOnce())
                .onNotifyIvsmAudioPlayCompleteEvent();
        verify(mSiriusxmServiceManager, atLeastOnce()).getCallbackList();
    }

    /**
     * @brief Method to test notifyVehiclePowerServiceOnAppStop.
     */
    @Test
    public void test_notifyVehiclePowerServiceOnAppStop() throws Exception {
        mMessage.what = SiriusxmConstants.AIDL_NOTIFY_VEHICLE_POWER_SERVICE_ON_APP_STOP;
        when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        when(mSiriusxmServiceManager.beginBroadcast()).thenReturn(1);
        when(mSiriusxmServiceManager.getCallbackList())
                .thenReturn(mCallBacks);
        when(mCallBacks.getBroadcastItem(anyInt()))
                .thenReturn(siriusxmServiceCallback);
        mSiriusxmServiceHandler.handleMessage(mMessage);
        verify(mSiriusxmServiceManager.getCallbackList().getBroadcastItem(anyInt()),atLeastOnce())
                .notifyVehiclePowerServiceOnAppStop();
        verify(mSiriusxmServiceManager, atLeastOnce()).getCallbackList();
    }

    /**
     * @brief Method to test onNotifyRelatedListError.
     */
    @Test
    public void test_onNotifyRelatedListError() throws Exception {
        mMessage.what = SiriusxmConstants.AIDL_NOTIFY_RELATED_LIST_API_ERROR;
        when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        when(mSiriusxmServiceManager.beginBroadcast()).thenReturn(1);
        when(mSiriusxmServiceManager.getCallbackList())
                .thenReturn(mCallBacks);
        when(mCallBacks.getBroadcastItem(anyInt()))
                .thenReturn(siriusxmServiceCallback);
        mSiriusxmServiceHandler.handleMessage(mMessage);
        verify(mSiriusxmServiceManager.getCallbackList().getBroadcastItem(anyInt()),atLeastOnce())
                .onNotifyRelatedListError();
        verify(mSiriusxmServiceManager, atLeastOnce()).getCallbackList();
    }

    /**
     * @brief Method to test onNotifyFaultEvent.
     */
    @Test
    public void test_onNotifyFaultEvent() throws Exception {
        mMessage.what = SiriusxmConstants.AIDL_NOTIFY_FAULT_EVENT;
        mMessage.obj =1;
        when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        when(mSiriusxmServiceManager.beginBroadcast()).thenReturn(1);
        when(mSiriusxmServiceManager.getCallbackList())
                .thenReturn(mCallBacks);
        when(mCallBacks.getBroadcastItem(anyInt()))
                .thenReturn(siriusxmServiceCallback);
        mSiriusxmServiceHandler.handleMessage(mMessage);
        verify(mSiriusxmServiceManager.getCallbackList().getBroadcastItem(anyInt()),atLeastOnce())
                .onNotifyFaultEvent((int) mMessage.obj);
        verify(mSiriusxmServiceManager, atLeastOnce()).getCallbackList();
    }

    /**
     * @brief Method to test onNotifySiriusKeySensePopupStatus.
     */
    @Test
    public void test_onNotifySiriusKeySensePopupStatus() throws Exception {
        mMessage.what = SiriusxmConstants.AIDL_NOTIFY_SXM_KEY_SENSE_POPUP_STATUS;
        mMessage.obj =1;
        when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        when(mSiriusxmServiceManager.beginBroadcast()).thenReturn(1);
        when(mSiriusxmServiceManager.getCallbackList())
                .thenReturn(mCallBacks);
        when(mCallBacks.getBroadcastItem(anyInt()))
                .thenReturn(siriusxmServiceCallback);
        mSiriusxmServiceHandler.handleMessage(mMessage);
        verify(mSiriusxmServiceManager.getCallbackList().getBroadcastItem(anyInt()),atLeastOnce())
                .onNotifySiriusKeySensePopupStatus((int) mMessage.obj);
        verify(mSiriusxmServiceManager, atLeastOnce()).getCallbackList();
    }

    /**
     * @brief Method to test onNotifyTuneStartedEvent.
     */
    @Test
    public void test_onNotifyTuneStartedEvent() throws Exception {
        mMessage.what = SiriusxmConstants.AIDL_NOTIFY_TUNE_STARTED_EVENT;
        when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        when(mSiriusxmServiceManager.beginBroadcast()).thenReturn(1);
        when(mSiriusxmServiceManager.getCallbackList())
                .thenReturn(mCallBacks);
        when(mCallBacks.getBroadcastItem(anyInt()))
                .thenReturn(siriusxmServiceCallback);
        mSiriusxmServiceHandler.handleMessage(mMessage);
        verify(mSiriusxmServiceManager.getCallbackList().getBroadcastItem(anyInt()),atLeastOnce())
                .onNotifyTuneStartedEvent();
        verify(mSiriusxmServiceManager, atLeastOnce()).getCallbackList();
        doThrow(new IllegalStateException()).when(siriusxmServiceCallback)
                .onNotifyTuneStartedEvent();
        mSiriusxmServiceHandler.handleMessage(mMessage);
    }

    /**
     * @brief Method to test onNotifyStatusBar.
     */
    @Test
    public void test_onNotifyStatusBar() throws Exception {
        mMessage.what = SiriusxmConstants.AIDL_NOTIFY_STATUS_BAR;
        mMessage.obj =1;
        when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        when(mSiriusxmServiceManager.beginBroadcast()).thenReturn(1);
        when(mSiriusxmServiceManager.getCallbackList())
                .thenReturn(mCallBacks);
        when(mCallBacks.getBroadcastItem(anyInt()))
                .thenReturn(siriusxmServiceCallback);
        mSiriusxmServiceHandler.handleMessage(mMessage);
        verify(mSiriusxmServiceManager.getCallbackList().getBroadcastItem(anyInt()),atLeastOnce())
                .onNotifyStatusBar((int) mMessage.obj);
        verify(mSiriusxmServiceManager, atLeastOnce()).getCallbackList();
        doThrow(new RemoteException()).when(siriusxmServiceCallback)
                .onNotifyStatusBar((int)mMessage.obj);
        mSiriusxmServiceHandler.handleMessage(mMessage);
    }

}
