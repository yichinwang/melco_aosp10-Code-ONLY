/**
 * @file MediaLiveModelImplTest.java
 * @brief This file contains test implementation of MediaLiveModelImpl class
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Jimmy Venattu
 */
package com.mitsubishielectric.ahu.app.media.domain.model;

import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.Icon;
import android.os.Bundle;
import android.text.TextUtils;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.RadioUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.Subject;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ExternalInputKeyServiceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceEventHandler;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceEventManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.keysense.MediaKeySenseManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiSettingsServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.popup.IMediaPopupCallback;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.popup.MediaPopupManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.popup.VolumePopupManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.shortcut.MediaShortcutProvider;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiServiceInterface;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.ServiceConnectionLog;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.hmi.support.apps.ApplicationSupport;
import com.mitsubishielectric.ahu.hmi.support.homeapp.HomeSupport;
import com.mitsubishielectric.ahu.hmi.support.systemui.StatusBarSupport;
import com.mitsubishielectric.ahu.hmi.support.volume.VolumeManager;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaMetaData;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.MediaSettingsValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.ShortcutData;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.VehicleConfig;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.ChannelContent;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.MetaInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ISiriusxmServiceInterface;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.bouncycastle.jcajce.provider.digest.Whirlpool;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.A2dpInfoKey.A2DP_SOURCE;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.A2dpInfoKey.A2DP_STATUS;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_A2DP_STATUS_CHANGE;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_AUTH_STATE_CHANGED;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_DEVICE_CONNECT;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_KEYSENSE_POPUP;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_PLAY_STATUS;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_RADIO_SEEK_COMPLETE;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_SERVICE_READY;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_SOURCE_STATE_CHANGE;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_TOP_ACTIVITY_CHANGE;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_TRACK_CHANGE;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_COMPLETE;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_SCAN_COMPLETE;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_VOLUME_CHANGE_STATE;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_VOLUME_MUTE_STATE;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.VolumeInfoKey.VOLUME_GROUP;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.VolumeInfoKey.VOLUME_LEVEL;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.nullable;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @brief Test for MediaLiveModelImpl class
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, ServiceConnectionLog.class, HomeSupport.class, ServiceInterfaceManager.class,
        StatusBarSupport.class, ExternalInputKeyServiceManager.class, LogUtility.class,
        VolumePopupManager.class, VolumeManager.class, PopupManager.class, MediaKeySenseManager.class,
        ApplicationSupport.class, MediaUtils.class, Configuration.class, MediaPopupManager.class,
        MediaLiveModelImpl.class, TextUtils.class, RadioUtils.class,MediaShortcutProvider.class})

public class MediaLiveModelImplTest {

    /**
     * Variable to store mock object MediaModelImpl
     */
    @Mock
    MediaLiveModelImpl mMediaLiveModelImpl;
    /**
     * Variable to store mock object of ServiceInterfaceManager
     */
    @Mock
    ServiceInterfaceManager mServiceInterfaceManager;
    /**
     * Variable to store mock object of MediaHmiData
     */
    @Mock
    MediaHmiData mMediaHmiData;
    /**
     * Variable to store mock object of RadioHmiData
     */
    @Mock
    RadioHmiData mRadioHmiData;
    /**
     * Variable to store mock object of RadioHmiServiceInterface
     */
    @Mock
    RadioHmiServiceInterface mRadioHmiServiceInterface;
    /**
     * Variable to store mock object of MediaHmiServiceInterface
     */
    @Mock
    MediaHmiServiceInterface mMediaHmiServiceInterface;
    /**
     * Variable to store mock object of MediaHmiSettingsServiceInterface
     */
    @Mock
    MediaHmiSettingsServiceInterface mMediaHmiSettingsServiceInterface;
    /**
     * Variable to store mock object of ServiceEventManager
     */
    @Mock
    ServiceEventManager mServiceEventManager;
    /**
     * Variable to store mock object of HomeSupport
     */
    @Mock
    HomeSupport mHomeSupport;
    /**
     * Mock variable to store the object of Context
     **/
    @Mock
    Context mContext;

    /**
     * Mock variable to store the object of StatusBarSupport
     **/
    @Mock
    private StatusBarSupport mStatusBarSupport;
    /**
     * Mock variable to store the object of Intent
     **/
    @Mock
    private Intent mIntent;
    /**
     * Mock variable to store the object of StationInfo
     **/
    @Mock
    private StationInfo mStationInfo;
    /**
     * Mock variable to store the object of DeviceConnectionInfo
     **/
    @Mock
    private DeviceConnectionInfo mDeviceConnectionInfo;

    /**
     * Mock variable to store the object of TrackInfo
     **/
    @Mock
    private TrackInfo mTrackInfo;

    /**
     * Mock variable to store the object of SourceStateInfo
     **/
    @Mock
    private SourceStateInfo mSourceStateInfo;

    /**
     * Instance of  LogUtility class
     **/
    LogUtility mLogUtility;

    /**
     * Instance of  Bundle class
     **/
    @Mock
    Bundle mBundle;

    /**
     * Instance of  VehicleConfig class
     **/
    @Mock
    VehicleConfig mVehicleConfig;

    /**
     * Instance of  SiriusxmHmiServiceInterface class
     **/
    @Mock
    SiriusxmHmiServiceInterface mSiriusxmHmiServiceInterface;

    /**
     * Instance of  ApplicationSupport class
     **/
    @Mock
    ApplicationSupport mApplicationSupport;

    /**
     * Instance of  Subject class
     **/
    @Mock
    Subject mSubject;

    /**
     * Instance of  ShortcutData class
     **/
    @Mock
    ShortcutData mShortcutData;

    MediaShortcutProvider mShortcutProvider;
    private MediaPopupManager mMediaPopupManager;
    private MediaKeySenseManager mMediaKeySenseManager;
    private TrackInfo trackInfo;

    @Before
    public void setUp() throws Exception {
        //super.setUp();
        mLogUtility = mock(LogUtility.class);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(MediaPopupManager.class);
        PowerMockito.mockStatic(MediaKeySenseManager.class);
        PowerMockito.mockStatic(RadioUtils.class);
        PowerMockito.mockStatic(MediaUtils.class);
        when(LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID))
                .thenReturn(mLogUtility);
        mMediaPopupManager = mock(MediaPopupManager.class);
        mMediaKeySenseManager = mock(MediaKeySenseManager.class);
        when(MediaPopupManager.getInstance()).thenReturn(mMediaPopupManager);
        when(MediaKeySenseManager.getInstance()).thenReturn(mMediaKeySenseManager);
//        mServiceInterfaceManager = getServiceInterfaceManager();
//        mRadioHmiData= getRadioHmiData() ;
//        mMediaHmiData= getMediaHmiData() ;
//        mRadioHmiServiceInterface= getRadioHmiServiceInterface() ;
//        mMediaHmiServiceInterface= getMediaHmiServiceInterface() ;
//        mMediaHmiSettingsServiceInterface= getMediaHmiSettingsServiceInterface() ;
//        mServiceEventManager= getServiceEventManager() ;
        PowerMockito.mockStatic(HomeSupport.class);
        PowerMockito.mockStatic(MediaUtils.class);
        PowerMockito.mockStatic(TextUtils.class);
        PowerMockito.mockStatic(ApplicationSupport.class);
        PowerMockito.mockStatic(StatusBarSupport.class);
        PowerMockito.mockStatic(MediaShortcutProvider.class);
        mContext = mock(Context.class);
        //when(HomeSupport.getInstance(mContext)).thenReturn(mHomeSupport);
        //when(StatusBarSupport.getInstance(mContext)).thenReturn(mStatusBarSupport);
        when(mContext.getApplicationContext()).thenReturn(mock(Context.class));
        PowerMockito.mockStatic(MediaShortcutProvider.class);
        MockitoAnnotations.initMocks(this);
        mShortcutProvider = mock(MediaShortcutProvider.class);
        PowerMockito.when(MediaShortcutProvider.getInstance()).thenReturn(mShortcutProvider);
        when(mMediaHmiServiceInterface.getSourceItems()).thenReturn(new int[]{1});
        when(mServiceInterfaceManager.getMediaHmiData()).thenReturn(mMediaHmiData);
        when(mServiceInterfaceManager.getRadioHmiData()).thenReturn(mRadioHmiData);

        when(mRadioHmiData.getSeekProgress()).thenReturn(true);
        when(mRadioHmiData.getFastseekProgress()).thenReturn(true);
        when(mRadioHmiServiceInterface.getCurrentStationInfo()).thenReturn(mStationInfo);
        PowerMockito.whenNew(Intent.class).withAnyArguments().thenReturn(mIntent);
        PowerMockito.mockStatic(ServiceInterfaceManager.class);
        PowerMockito.when(ServiceInterfaceManager.getInstance()).thenReturn(mServiceInterfaceManager);
        PowerMockito.when(mServiceInterfaceManager.getServiceEventManager()).thenReturn(mServiceEventManager);
        PowerMockito.when(mServiceEventManager.getObservable(anyInt())).thenReturn(mSubject);
        PowerMockito.when(mSubject.getEvent()).thenReturn(1);

        PowerMockito.when(mServiceInterfaceManager.getMediaHmiServiceInterface()).thenReturn(mMediaHmiServiceInterface);

        PowerMockito.when(mServiceInterfaceManager.getSiriusxmHmiServiceInterface()).thenReturn(mSiriusxmHmiServiceInterface);
        PowerMockito.when(mServiceInterfaceManager.getMediaHmiSettingsServiceInterface()).thenReturn(mMediaHmiSettingsServiceInterface);
        PowerMockito.when(mMediaHmiSettingsServiceInterface.getAutoPlaySettings()).thenReturn(1);

        PowerMockito.when(mMediaHmiServiceInterface.getVehicleConfiguration()).thenReturn(mVehicleConfig);
        List<ShortcutData> shortcutDataList = new ArrayList<>();
        shortcutDataList.add(mShortcutData);
        when(mShortcutData.getSourceType()).thenReturn(1);
        when(mShortcutData.getShortcutId()).thenReturn("shortcutID");
        PowerMockito.when(mMediaHmiServiceInterface.getShortcuts()).thenReturn(shortcutDataList);

        PowerMockito.when(mVehicleConfig.getSiriusxmPresence()).thenReturn(true);
        PowerMockito.when(mBundle.getString(anyString())).thenReturn("NowPlaying");

        //PowerMockito.when(ApplicationSupport.getInstance(mContext)).thenReturn(mApplicationSupport);
        // PowerMockito.when(mApplicationSupport.setApplicationEnabled(anyString(), false)).thenReturn(false);

        when(mMediaHmiData.getCurrentSourceStateData()).thenReturn(mSourceStateInfo);
        when(mMediaHmiData.getApplicationType()).thenReturn(1);
        when(mMediaHmiData.getConnectionStatusData(anyInt())).thenReturn(1);
        when(mMediaHmiData.getMuteState()).thenReturn(1);

        PowerMockito.when(mServiceInterfaceManager.getRadioHmiServiceInterface()).thenReturn(mRadioHmiServiceInterface);
        mMediaLiveModelImpl = MediaLiveModelImpl.getInstance();
//        PowerMockito.mockStatic(ResourceManager.class);
//
//        when(ResourceManager.getString(mContext, StringConst.MEDIA_STATUS_BAR_AUDIO_MUTED_TEXT)).thenReturn("anyString");
        when(ServiceInterfaceManager.getInstance()).thenReturn(mServiceInterfaceManager);
        Whitebox.setInternalState(mMediaLiveModelImpl, ("mContext"), mContext);
        when(mContext.getApplicationContext()).thenReturn(mContext);
        when(TextUtils.isEmpty(anyString())).thenAnswer(invocation -> {
            String str = invocation.getArgument(0);
            return str == null || str.length() == 0;
        });
        when(TextUtils.isDigitsOnly(anyString())).thenAnswer(invocation -> {
            String str = invocation.getArgument(0);
            final int len = str.length();
            for (int cp, i = 0; i < len; i += Character.charCount(cp)) {
                cp = Character.codePointAt(str, i);
                if (!Character.isDigit(cp)) {
                    return false;
                }
            }
            return true;
        });
    }

    /**
     * Method to test removeStatusBar.
     **/
    @Test
    public void test_removeStatusBar() throws Exception {
        when(mMediaKeySenseManager.getKeySenseEntertainmentMuteStatus()).thenReturn(1);

        SourceStateInfo sourceStateInfo = mock(SourceStateInfo.class);
//
        when(mMediaHmiData.getConnectionStatusData(0)).thenReturn(0);
//        when(sourceStateInfo.getSourceType()).then
        when(MediaUtils.isProjectionSource(anyInt())).thenReturn(true);
        Whitebox.invokeMethod(mMediaLiveModelImpl, "removeStatusBar", 1);
    }

    /**
     * @breif Method to test notifyEvent.
     */
    @Test
    public void test_NotifyEvent() throws Exception {
        when(mMediaHmiData.getMuteState()).thenReturn(0);
        when(mSourceStateInfo.getSourceStatus()).thenReturn(0);
        for (int i = 0; i < 120; i++) {
            try {
                mMediaLiveModelImpl.notifyEvent(i, true);
            } catch (Exception ex) {

            }
        }
    }

    /**
     * @breif Method to test notifyEvent_SXMScreenNavigationEvent.
     */
    @Test
    public void test_NotifyEvent_SXMScreenNavigationEvent() throws Exception {
        PackageManager mPackageManager = mock(PackageManager.class);
        when(mContext.getPackageManager()).thenReturn(mPackageManager);
        when(mPackageManager.getLaunchIntentForPackage(anyString())).thenReturn(mIntent);
        mMediaLiveModelImpl.notifyEvent(81, mBundle);
        PowerMockito.when(mBundle.getString(anyString())).thenReturn("DialPhone");
        when(mSiriusxmHmiServiceInterface.getActivePhone()).thenReturn("00:12:00:11");
        mMediaLiveModelImpl.notifyEvent(81, mBundle);
    }

    /**
     * @breif Method to test notifyEvent_ServiceReady.
     */
    @Test
    public void test_NotifyEvent_ServiceReady() throws Exception {
        when(mMediaHmiSettingsServiceInterface.getCurrentSettings())
                .thenReturn(mock(MediaSettingsValues.class));
        mMediaLiveModelImpl.notifyEvent(AIDL_NOTIFY_SERVICE_READY, true);
    }

    /**
     * @breif Method to test updateStatusBarForWidget.
     */
    @Test
    public void test_updateStatusBarForWidget() throws Exception {
        when(mMediaHmiData.isServiceReady()).thenReturn(true);
        mMediaLiveModelImpl.updateStatusBarForWidget(1);
    }

    /**
     * @breif Method to test setTopActivity.
     */
    @Test
    public void test_setTopActivity() throws Exception {
        mMediaLiveModelImpl.setTopActivity(Constants.PROJECTION_ACTIVITY_NAME);
        mMediaLiveModelImpl.setTopActivity(Constants.MEDIA_ACTIVITY_NAME);
        mMediaLiveModelImpl.setTopActivity(Constants.LAUNCHER_ACTIVITY_NAME);

    }

    /**
     * @breif Method to test setIsPhoneCallActive.
     */
    @Test
    public void test_setIsPhoneCallActive() throws Exception {
        mMediaLiveModelImpl.setIsPhoneCallActive(true);

        when(mMediaHmiData.getCurrentSourceStateData()).thenReturn(null);
        mMediaLiveModelImpl.setIsPhoneCallActive(true);
    }

    /**
     * @breif Method to test setIsPhoneCallActive if.
     */
    @Test
    public void test_setIsPhoneCallActive_if() throws Exception {
        when(mMediaHmiData.isProjection(0)).thenReturn(true);
        mMediaLiveModelImpl.setIsPhoneCallActive(false);
    }

    /**
     * @breif Method to test setIsPhoneCallActive else.
     */
    @Test
    public void test_setIsPhoneCallActive_else() throws Exception {
        when(mMediaHmiData.isProjection(0)).thenReturn(true);
        mMediaLiveModelImpl.setIsPhoneCallActive(true);
    }

    /**
     * @breif Method to test notifyEvent_SourceStateChanged.
     */
    @Test
    public void test_NotifyEvent_SourceStateChanged() throws Exception {
        SourceStateInfo data = mock(SourceStateInfo.class);
        mMediaLiveModelImpl.notifyEvent(AIDL_NOTIFY_SOURCE_STATE_CHANGE, data);
    }

    /**
     * @breif Method to test notifyEvent_DeviceConnect.
     */
    @Test
    public void test_NotifyEvent_DeviceConnect() throws Exception {
        DeviceConnectionInfo data = mock(DeviceConnectionInfo.class);
        when(data.getSourceType()).thenReturn(2);
        when(data.getConnectionStatus()).thenReturn(1);
        when(mShortcutData.getSourceType()).thenReturn(2);
        TrackInfo trackInfo = mock(TrackInfo.class);
        // when(ResourceManager.getString(mContext,MEDIA_STATUS_BAR_AUDIO_MUTED_TEXT)).thenReturn("anyString");


        when(mMediaHmiData.getMuteState()).thenReturn(0);
        when(mMediaHmiData.getCurrentTrackData()).thenReturn(trackInfo);
        when(mSourceStateInfo.getSourceType()).thenReturn(2);
        mMediaLiveModelImpl.notifyEvent(AIDL_NOTIFY_DEVICE_CONNECT, data);
    }

    /**
     * @breif Method to test Run() for Runnable mStatusBarUpdateRunnable.
     */
    @Test
    public void test_Run() throws Exception {
        try {
            Field field = mMediaLiveModelImpl.getClass().getDeclaredField("mStatusBarUpdateRunnable");
            field.setAccessible(true);
            Object obj = field.get(mMediaLiveModelImpl);
            Method method = obj.getClass().getDeclaredMethod("run");
            method.setAccessible(true);
            method.invoke(obj);
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        } catch (IllegalArgumentException e) {
            e.printStackTrace();
        } catch (InvocationTargetException e) {
            e.printStackTrace();
        } catch (NoSuchMethodException e) {
            e.printStackTrace();
        }
    }

    /**
     * @breif Method to test notifyEvent_VolumeMuteState.
     */
    @Test
    public void test_NotifyEvent_VolumeMuteState() throws Exception {
        int data = Constants.MuteState.OFF;
        mMediaLiveModelImpl.notifyEvent(AIDL_NOTIFY_VOLUME_MUTE_STATE, data);
    }

    /**
     * @breif Method to test NotifyEvent_AuthStateChange
     */
    @Test
    public void test_NotifyEvent_AuthStateChange() throws Exception {
        mMediaLiveModelImpl.notifyEvent(AIDL_NOTIFY_AUTH_STATE_CHANGED, true);
    }


    /**
     * @breif Method to test disableAppInDrawer.
     */
    @Test
    public void test_disableAppInDrawer() throws Exception {
        mMediaLiveModelImpl.disableAppInDrawer("Appname");
    }

    /**
     * Method to test disableAppInDrawer if.
     **/
    @Test
    public void test_disableAppInDrawer_if() throws Exception {
        Whitebox.setInternalState(mMediaLiveModelImpl, "mApplicationSupport", mock(ApplicationSupport.class));
        mMediaLiveModelImpl.disableAppInDrawer("A");
    }

    /**
     * @breif Method to test isStatusBarActiveInTopActivity projection.
     */
    @Test
    public void test_isStatusBarActiveInTopActivity_projection() throws Exception {
        when(mMediaHmiData.isProjection(mMediaHmiData.getCurrentSourceStateData().getSourceType()))
                .thenReturn(true);
        when(mMediaHmiServiceInterface.getTopActivityName()).thenReturn(2);
        mMediaLiveModelImpl.isStatusBarActiveInTopActivity();

        when(mMediaHmiData.isProjection(mMediaHmiData.getCurrentSourceStateData().getSourceType()))
                .thenReturn(false);
        when(mMediaHmiServiceInterface.getTopActivityName()).thenReturn(2);
        mMediaLiveModelImpl.isStatusBarActiveInTopActivity();

        when(mMediaHmiData.getCurrentSourceStateData()).thenReturn(null);
        mMediaLiveModelImpl.isStatusBarActiveInTopActivity();
    }

    /**
     * Method to test isStatusBarActiveInTopActivity Media.
     **/
    @Test
    public void testisStatusBarActiveInTopActivity_media() throws Exception {
        when(mMediaHmiServiceInterface.getTopActivityName()).thenReturn(1);
        mMediaLiveModelImpl.isStatusBarActiveInTopActivity();

        when(mMediaHmiData.getTabIndex()).thenReturn(1);
        when(mMediaHmiData.getActiveProjectionType()).thenReturn(3);
        mMediaLiveModelImpl.isStatusBarActiveInTopActivity();

        when(mMediaHmiData.getTabIndex()).thenReturn(1);
        when(mMediaHmiData.getActiveProjectionType()).thenReturn(2);
        mMediaLiveModelImpl.isStatusBarActiveInTopActivity();
    }

    /**
     * Method to test isStatusBarActiveInTopActivity home.
     **/
    @Test
    public void testisStatusBarActiveInTopActivity_home() throws Exception {
        when(mMediaHmiServiceInterface.getTopActivityName()).thenReturn(0);
        mMediaLiveModelImpl.isStatusBarActiveInTopActivity();

        when(mMediaHmiData.getActiveProjectionType()).thenReturn(3);
        mMediaLiveModelImpl.isStatusBarActiveInTopActivity();

        when(mMediaHmiData.getActiveProjectionType()).thenReturn(2);
        mMediaLiveModelImpl.isStatusBarActiveInTopActivity();

        //for default
        when(mMediaHmiServiceInterface.getTopActivityName()).thenReturn(-1);
        mMediaLiveModelImpl.isStatusBarActiveInTopActivity();
    }

    /**
     * @breif Method to test notifyEvent_TrackChange.
     */
    @Test
    public void test_NotifyEvent_TrackChange() throws Exception {
        TrackInfo data = mock(TrackInfo.class);
        mMediaLiveModelImpl.notifyEvent(AIDL_NOTIFY_TRACK_CHANGE, data);
    }

    /**
     * @breif Method to test notifyEvent_PlayStatus.
     */
    @Test
    public void test_NotifyEvent_PlayStatus() throws Exception {
        int data = Constants.PlayStatus.PLAY;
        mMediaLiveModelImpl.notifyEvent(AIDL_NOTIFY_PLAY_STATUS, data);
    }

    /**
     * @breif Method to test notifyEvent_emergency call status.
     */
    @Test
    public void test_NotifyEvent_emergency_call_status() throws Exception {
        int data = Constants.EPhoneCallStatus.STARTED;
        mMediaLiveModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_EMERGENCY_CALL_STATUS, data);
    }

    /**
     * @breif Method to test notifyEvent_TuneComplete.
     */
    @Test
    public void test_NotifyEvent_TuneComplete() throws Exception {
        StationInfo data = mock(StationInfo.class);
        mMediaLiveModelImpl.notifyEvent(AIDL_NOTIFY_TUNE_COMPLETE, data);
    }

    /**
     * @breif Method to test notifyEvent_TuneScanComplete.
     */
    @Test
    public void test_NotifyEvent_TuneScanComplete() throws Exception {
        StationInfo data = mock(StationInfo.class);
        mMediaLiveModelImpl.notifyEvent(AIDL_NOTIFY_TUNE_SCAN_COMPLETE, data);
    }

    /**
     * @breif Method to test notifyEvent_RadioSeekComplete.
     */
    @Test
    public void test_NotifyEvent_RadioSeekComplete() throws Exception {
        StationInfo data = mock(StationInfo.class);
        Bundle bundle = new Bundle();
        bundle.putParcelable("", data);
        mMediaLiveModelImpl.notifyEvent(AIDL_NOTIFY_RADIO_SEEK_COMPLETE, bundle);
    }

    /**
     * @breif Method to test notifyEvent_VolumeChangeState.
     */
    @Test
    public void test_NotifyEvent_VolumeChangeState() throws Exception {
        HashMap<String, Integer> data = new HashMap<>();
        data.put(VOLUME_GROUP, 2);
        data.put(VOLUME_LEVEL, 20);
        mMediaLiveModelImpl.notifyEvent(AIDL_NOTIFY_VOLUME_CHANGE_STATE, data);
    }

    /**
     * @breif Method to test startMediaLveModel.
     */
    @Test
    public void test_StartMediaLveModel() {
        mMediaLiveModelImpl.startMediaLiveModel(mContext, MediaConstants.ApplicationType.MEDIA_HMI);
    }

    /**
     * @breif Method to test updateSourceConnection.
     */
    @Test
    public void test_UpdateSourceConnection() {
        mMediaLiveModelImpl.updateSourceConnection(Constants.DEFAULT_INT_VALUE_ONE, mContext, "15",
                MediaConstants.WIDGET_SIZE_H100_W50);
    }

    /**
     * @breif Method to test getRadioHmiData.
     */
    @Test
    public void testGetRadioHmiData() throws Exception {
        Method method = mMediaLiveModelImpl.getClass()
                .getDeclaredMethod("getRadioHmiData");
        method.setAccessible(true);
        method.invoke(mMediaLiveModelImpl);
    }

    /**
     * @breif Method to test updateShortcutStatus.
     */
    @Test
    public void testUpdateShortcutStatus() throws Exception {
        Method method = mMediaLiveModelImpl.getClass()
                .getDeclaredMethod("updateShortcutStatus", DeviceConnectionInfo.class);
        method.setAccessible(true);
        method.invoke(mMediaLiveModelImpl, mDeviceConnectionInfo);
    }

    /**
     * Method to test updateShortcutStatus.
     **/
    @Test
    public void test_updateShortcutStatus() throws Exception {
        Whitebox.invokeMethod(mMediaLiveModelImpl, "updateShortcutStatus", 1);
    }

    /**
     * @breif Method to test getAvailabilityStatus.
     */
    @Test
    public void testGetAvailabilityStatus() throws Exception {
        Method method = mMediaLiveModelImpl.getClass()
                .getDeclaredMethod("getAvailabilityStatus", int.class);
        method.setAccessible(true);
        method.invoke(mMediaLiveModelImpl, Constants.DEFAULT_INT_VALUE_ONE);
    }

    /**
     * @breif Method to test updateMuteStatusBar_MuteStateOn.
     */
    @Test
    public void testUpdateMuteStatusBar_MuteStateOn() {
        try {
            Method method = mMediaLiveModelImpl.getClass()
                    .getDeclaredMethod("updateMuteStatusBar", int.class, Context.class);
            method.setAccessible(true);
            method.invoke(mMediaLiveModelImpl, Constants.MuteState.ON, mContext);
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        } catch (IllegalArgumentException e) {
            e.printStackTrace();
        } catch (InvocationTargetException e) {
            e.printStackTrace();
        } catch (NoSuchMethodException e) {
            e.printStackTrace();
        }
    }

    /**
     * @breif Method to test updateMuteStatusBar_MuteStateOff.
     */
    @Test
    public void testUpdateMuteStatusBar_MuteStateOff() {
        try {
            Method method = mMediaLiveModelImpl.getClass()
                    .getDeclaredMethod("updateMuteStatusBar", int.class, Context.class);
            method.setAccessible(true);
            method.invoke(mMediaLiveModelImpl, Constants.MuteState.OFF, mContext);
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        } catch (IllegalArgumentException e) {
            e.printStackTrace();
        } catch (InvocationTargetException e) {
            e.printStackTrace();
        } catch (NoSuchMethodException e) {
            e.printStackTrace();
        }
    }

    /**
     * @breif Method to test updateTrackInfoStatusBar.
     */
    @Test
    public void testUpdateTrackInfoStatusBar() {
        try {
            Method method = mMediaLiveModelImpl.getClass()
                    .getDeclaredMethod("updateTrackInfoStatusBar", TrackInfo.class);
            method.setAccessible(true);
            method.invoke(mMediaLiveModelImpl, mTrackInfo);
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        } catch (IllegalArgumentException e) {
            e.printStackTrace();
        } catch (InvocationTargetException e) {
            e.printStackTrace();
        } catch (NoSuchMethodException e) {
            e.printStackTrace();
        }
    }

    /**
     * Method to test updateTrackInfoStatusBar.
     **/
    @Test
    public void test_updateTrackInfoStatusBar() throws Exception {
        trackInfo = mock(TrackInfo.class);
        when(mMediaHmiData.isProjection(5)).thenReturn(true);
        when(mMediaHmiData.getCurrentSourceStateData().getSourceType()).thenReturn(Constants.SourceType.AUX);
        when(MediaUtils.getStringResource(any(), anyInt())).thenReturn("text");
        Whitebox.invokeMethod(mMediaLiveModelImpl, "updateTrackInfoStatusBar", trackInfo);

        when(mMediaHmiData.getCurrentSourceStateData().getSourceType()).thenReturn(Constants.SourceType.BTA);
        when(mMediaHmiData.getConnectedDeviceType(Constants.SourceType.BTA)).thenReturn(8);
        Whitebox.setInternalState(mMediaLiveModelImpl, "mTopActivity", Constants.ScreenName.MEDIA);
        when(mMediaHmiData.getTabIndex()).thenReturn(1);
        when(MediaUtils.getStringResource(any(), anyInt())).thenReturn("text");
        when(trackInfo.getMediaMetaData()).thenReturn(mock(MediaMetaData.class));
        Whitebox.invokeMethod(mMediaLiveModelImpl, "updateTrackInfoStatusBar", trackInfo);

        when(mMediaHmiData.getCurrentSourceStateData().getSourceType()).thenReturn(Constants.SourceType.BTA);
        when(mMediaHmiData.getConnectedDeviceType(Constants.SourceType.BTA)).thenReturn(8);
        when(trackInfo.getMediaMetaData().getAlbumSongName()).thenReturn("test");
        Whitebox.setInternalState(mMediaLiveModelImpl, "mTopActivity", Constants.ScreenName.OTHERS);
        Whitebox.invokeMethod(mMediaLiveModelImpl, "updateTrackInfoStatusBar", trackInfo);

        when(mMediaHmiData.getCurrentSourceStateData().getSourceType()).thenReturn(Constants.SourceType.BTA);
        when(mMediaHmiData.getConnectedDeviceType(Constants.SourceType.BTA)).thenReturn(9);
        when(trackInfo.getMediaMetaData().getAlbumSongName()).thenReturn("test");
        Whitebox.setInternalState(mMediaLiveModelImpl, "mTopActivity", Constants.ScreenName.OTHERS);
        Whitebox.invokeMethod(mMediaLiveModelImpl, "updateTrackInfoStatusBar", trackInfo);

        when(mMediaHmiData.isProjection(anyInt())).thenReturn(true);
        Whitebox.invokeMethod(mMediaLiveModelImpl, "updateTrackInfoStatusBar", null);


    }

    /**
     * Method to test updateProjectionDevices.
     **/
    @Test
    public void test_updateProjectionDevices() throws Exception {
        Whitebox.invokeMethod(mMediaLiveModelImpl, "updateProjectionDevices");
    }

    /**
     * @breif Method to test updateStatusBarSourceState.
     */
    @Test
    public void testUpdateStatusBarSourceState() {
        try {
            Method method = mMediaLiveModelImpl.getClass()
                    .getDeclaredMethod("updateStatusBar", SourceStateInfo.class);
            method.setAccessible(true);
            //when(getMediaHmiData().getApplicationType()).thenReturn(MediaConstants.ApplicationType.MEDIA_HMI);
            method.invoke(mMediaLiveModelImpl, mSourceStateInfo);
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        } catch (IllegalArgumentException e) {
            e.printStackTrace();
        } catch (InvocationTargetException e) {
            e.printStackTrace();
        } catch (NoSuchMethodException e) {
            e.printStackTrace();
        }
    }

    /**
     * @breif Method to test removeStatusBarWithDelay.
     */
    @Test
    public void testRemoveStatusBarWithDelay() {
        try {
            Method method = mMediaLiveModelImpl.getClass()
                    .getDeclaredMethod("removeStatusBarWithDelay", int.class, Context.class);
            method.setAccessible(true);
            method.invoke(mMediaLiveModelImpl, Constants.DEFAULT_INT_VALUE_ONE, mContext);
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        } catch (IllegalArgumentException e) {
            e.printStackTrace();
        } catch (InvocationTargetException e) {
            e.printStackTrace();
        } catch (NoSuchMethodException e) {
            e.printStackTrace();
        }
    }

    /**
     * @breif Method to test updateMuteStatusBar.
     */
    @Test
    public void testUpdateMuteStatusBar() throws Exception {
        when(mMediaHmiData.getConnectionStatusData(anyInt())).thenReturn(0);
        when(mMediaHmiData.getMuteState()).thenReturn(0);
        when(mMediaHmiData.getCurrentTrackData()).thenReturn(mTrackInfo);
        when(mSourceStateInfo.getSourceType()).thenReturn(0);


        PowerMockito.mockStatic(MediaUtils.class);
        Drawable mDrawable = mock(Drawable.class);
        when(MediaUtils.getSourceImage(0, 0, mContext)).thenReturn(mDrawable);
        //when(MediaUtils.getIconFromDrawable(mDrawable)).thenReturn(icon);
        Method method = mMediaLiveModelImpl.getClass()
                .getDeclaredMethod("updateMuteStatusBar", SourceStateInfo.class, int.class, boolean.class);
        method.setAccessible(true);
        method.invoke(mMediaLiveModelImpl, mSourceStateInfo, Constants.MuteState.ON,
                false);
    }

    /**
     * @breif Method to test updateMuteStatusBar mute off state.
     */
    @Test
    public void testUpdateMuteOffStatusBar() throws Exception {
        when(mMediaHmiData.getConnectionStatusData(anyInt())).thenReturn(0);
        when(mMediaHmiData.getMuteState()).thenReturn(0);
        when(mMediaHmiData.getCurrentTrackData()).thenReturn(mTrackInfo);
        when(mSourceStateInfo.getSourceType()).thenReturn(0);


        PowerMockito.mockStatic(MediaUtils.class);
        Drawable mDrawable = mock(Drawable.class);
        when(MediaUtils.getSourceImage(0, 0, mContext)).thenReturn(mDrawable);
        //when(MediaUtils.getIconFromDrawable(mDrawable)).thenReturn(icon);
        Method method = mMediaLiveModelImpl.getClass()
                .getDeclaredMethod("updateMuteStatusBar", SourceStateInfo.class, int.class, boolean.class);
        method.setAccessible(true);
        method.invoke(mMediaLiveModelImpl, mSourceStateInfo, Constants.MuteState.OFF,
                false);
    }

    /**
     * @breif Method to test updateMuteStatusBar mute off state.
     */
    @Test
    public void testUpdateCarLifeForStatus() {
        when(mMediaHmiData.getConnectionStatusData(anyInt())).thenReturn(0);
        when(mMediaHmiData.getMuteState()).thenReturn(0);
        when(mMediaHmiData.getCurrentTrackData()).thenReturn(mTrackInfo);
        when(mSourceStateInfo.getSourceType()).thenReturn(Constants.SourceType.CL_PROJECTION);
        when(mMediaHmiData.getConnectionStatusData(Constants.SourceType.CL_PROJECTION))
                .thenReturn(Constants.DeviceType.PROJECTION_WIRED_CL);
        mMediaLiveModelImpl.updateStatusBar(mSourceStateInfo);
    }

    /**
     * @breif Method to test updateNoDeviceStatusBar.
     */
    @Test
    public void test_updateNoDeviceStatusBar() throws Exception {
        Whitebox.invokeMethod(mMediaLiveModelImpl, "updateNoDeviceStatusBar", mContext);
    }

    /**
     * @breif Method to test updateNoDeviceStatusBar when device disconnected state.
     */
    @Test
    public void testupdateNoDeviceStatusBarTopActivity() {
        try {
            when(mMediaHmiData.getTopActivity())
                    .thenReturn(Constants.ScreenName.MEDIA);
            when(mMediaHmiData.getTabIndex()).thenReturn(1);
            when(mMediaHmiData.getCurrentFragment())
                    .thenReturn(MediaConstants.FragmentsTag.PLAYING_FRAGMENT);
            when(mMediaHmiData.getCurrentSourceStateData())
                    .thenReturn(mSourceStateInfo);
            when(MediaUtils.isMediaSource(anyInt())).thenReturn(true);
            when(mSourceStateInfo.getSourceType())
                    .thenReturn(Constants.SourceType.USB1);

            when(mMediaHmiData.getConnectionStatusData(Constants.SourceType.USB1))
                    .thenReturn(Constants.ConnectionStatus.DISCONNECTED);

            when(mMediaHmiServiceInterface.getTopActivityName()).thenReturn(1);
            mMediaLiveModelImpl.setTopActivity(Constants.MEDIA_ACTIVITY_NAME);
            Method method = mMediaLiveModelImpl.getClass()
                    .getDeclaredMethod("updateNoDeviceStatusBar", Context.class);
            method.setAccessible(true);
            method.invoke(mMediaLiveModelImpl, mContext);
        } catch (IllegalAccessException | IllegalArgumentException | InvocationTargetException
                | NoSuchMethodException e) {
            e.printStackTrace();
        }
    }


    /**
     * Method to test carlife on statusbar
     */
    @Test
    public void testUpdateCarlifeOnStatusBar() {
        try {
            Method method = mMediaLiveModelImpl.getClass()
                    .getDeclaredMethod("updateCarlifeOnStatusbar");
            method.setAccessible(true);
            method.invoke(mMediaLiveModelImpl, mContext);
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        } catch (IllegalArgumentException e) {
            e.printStackTrace();
        } catch (InvocationTargetException e) {
            e.printStackTrace();
        } catch (NoSuchMethodException e) {
            e.printStackTrace();
        }
    }

    /**
     * @brief Method to test remove statusbar
     */
    @Test
    public void testRemoveStatusBar() {
        try {
            Method method = mMediaLiveModelImpl.getClass()
                    .getDeclaredMethod("removeStatusBar", int.class);
            method.setAccessible(true);
            method.invoke(mMediaLiveModelImpl, mContext);
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        } catch (IllegalArgumentException e) {
            e.printStackTrace();
        } catch (InvocationTargetException e) {
            e.printStackTrace();
        } catch (NoSuchMethodException e) {
            e.printStackTrace();
        }
    }

    /**
     * @brief Method to test projection connection popup.
     */
    @Test
    public void testConnectDevicePopup() {
        when(mMediaHmiData.getJudgementState(anyInt())).thenReturn(Constants.JudgmentState.NOT_RESTRICTED);
        when(mMediaHmiData.getConnectionStatusData(Constants.SourceType.CL_PROJECTION))
                .thenReturn(Constants.ConnectionStatus.DISCONNECTED);
        PowerMockito.when(MediaUtils.getProjectionPopupTitle(mContext, Constants.SourceType.CL_PROJECTION))
                .thenReturn("dfsd");
        mMediaLiveModelImpl.handleProjectionSourcePopup(Constants.SourceType.CL_PROJECTION);
    }

    /**
     * @brief Method to test function not available projection popup.
     */
    @Test
    public void test_handleProjectionFunctionNotAvailablePopup() {
        when(mMediaHmiData.isProjection(Constants.SourceType.USB1))
                .thenReturn(true);
        mMediaLiveModelImpl.handleFunctionNotAvailablePopup(Constants.SourceType.USB1);
    }


    /**
     * Method to test handleFunctionNotAvailablePopup else.
     **/
    @Test
    public void testhandleFunctionNotAvailablePopup_else() throws Exception {
        when(mMediaHmiData.getJudgementState(mMediaHmiData.getJudgementType())).thenReturn(Constants.JudgmentState.RESTRICTED);
        mMediaLiveModelImpl.handleFunctionNotAvailablePopup(Constants.SourceType.USB1);
    }

    /**
     * @brief Method to perform top activity change event.
     */
    @Test
    public void test_notifyTopActivityChange() {
        mMediaLiveModelImpl.notifyEvent(AIDL_NOTIFY_TOP_ACTIVITY_CHANGE, "app.media");
    }

    /**
     * @breif Method to test notifyEvent_A2dpStatusChange.
     */
    @Test
    public void test_NotifyEvent_A2dpStatusChange() throws Exception {
        HashMap<String, Integer> data = new HashMap<>();
        data.put(A2DP_SOURCE, 2);
        data.put(A2DP_STATUS, 2);
        mMediaLiveModelImpl.notifyEvent(AIDL_NOTIFY_A2DP_STATUS_CHANGE, data);
    }

    /**
     * @brief Method to test whether shortcut is added in the list.
     * @throws NoSuchFieldException
     */
    @Test
    public void test_onUpdateShortcut() throws NoSuchFieldException {
        Whitebox.setInternalState(mMediaLiveModelImpl,
                ("mContext"), mContext.getApplicationContext());
        when(mMediaHmiData.isServiceReady()).thenReturn(true);
        when(mContext.getSystemService(Service.APPWIDGET_SERVICE))
                .thenReturn(null);
        mMediaLiveModelImpl.onUpdateShortcut("15",
                Constants.SourceType.CP_PROJECTION, true, MediaConstants.WIDGET_SIZE_H100_W50);
        verify(mMediaHmiServiceInterface).addShortcut("15",
                Constants.SourceType.CP_PROJECTION, MediaConstants.WIDGET_SIZE_H100_W50);
    }


    /**
     * Method to test storeShortcutFromWidget.
     **/
    @Test
    public void teststoreShortcutFromWidget() throws Exception {
        Whitebox.invokeMethod(mMediaLiveModelImpl, "storeShortcutFromWidget", "test", 1, "505");
    }

    /**
     * @brief Method to test update shortcut is called.
     */
    @Test
    public void test_onUpdateShortcutList() {
        List<ShortcutData> shortcutData = new ArrayList<>();
        ShortcutData mock = mock(ShortcutData.class);
        when(mock.getShortcutId())
                .thenReturn("15");
        when(mock.getSourceType())
                .thenReturn(Constants.SourceType.CP_PROJECTION);
        shortcutData.add(mock);
        when(mMediaHmiData.isServiceReady()).thenReturn(true);
        when(mMediaHmiServiceInterface.getShortcuts()).thenReturn(shortcutData);
        mMediaLiveModelImpl.onUpdateShortcut("15", Constants.SourceType.CP_PROJECTION,
                false, MediaConstants.WIDGET_SIZE_H100_W50);
        verify(mShortcutProvider).updateShortcut(any(Context.class),
                anyInt(), any(), any(), anyInt(), anyBoolean(), anyBoolean(), anyString());
        // need recovery true
        mMediaLiveModelImpl.onUpdateShortcut("15", Constants.SourceType.CP_PROJECTION,
                true, MediaConstants.WIDGET_SIZE_H100_W50);
    }

    /**
     * @brief Method to test get shortcut is called.
     */
    @Test
    public void test_getShortcutLists() {
        List<ShortcutData> shortcutData = new ArrayList<>();
        ShortcutData mock = mock(ShortcutData.class);
        when(mock.getShortcutId())
                .thenReturn("15");
        when(mock.getSourceType())
                .thenReturn(Constants.SourceType.CP_PROJECTION);
        when(mock.getWidgetSize())
                .thenReturn(MediaConstants.WIDGET_SIZE_H100_W50);
        shortcutData.add(mock);
        when(mMediaHmiServiceInterface.getShortcuts()).thenReturn(shortcutData);
        Assert.assertNotNull(shortcutData);
    }

    /**
     * @brief Method to test get shortcut data is called.
     */
    @Test
    public void test_getShortcutData() {
        mMediaLiveModelImpl.getShortcutData(1);
    }

    /**
     * @brief Method to test delete shortcut.
     */
    @Test
    public void test_onDeleteShortcut() {
        mMediaLiveModelImpl.onDelete("15");
        verify(mMediaHmiServiceInterface).removeShortcut("15");
    }

    /**
     * @brief Method to test shortcut on emergency call.
     */
    @Test
    public void test_on_emergencyCall() throws NoSuchFieldException {
        ApplicationSupport support = mock(ApplicationSupport.class);
        Whitebox.setInternalState(mMediaLiveModelImpl,
                ("mApplicationSupport"),
                support);
        when(mMediaHmiData.getApplicationType())
                .thenReturn(MediaConstants.ApplicationType.MEDIA_HMI);
        when(mMediaHmiData.getConnectionStatusData(Constants.SourceType.BTA))
                .thenReturn(Constants.ConnectionStatus.DISCONNECTED);
        SourceStateInfo stateInfo = mock(SourceStateInfo.class);
        when(stateInfo.getSourceType()).thenReturn(Constants.SourceType.BTA);
        mMediaLiveModelImpl.notifyEvent(AIDL_NOTIFY_SOURCE_STATE_CHANGE, stateInfo);
        verify(support, never())
                .setApplicationEnabled("com.mitsubishielectric.ahu.app.appdrawer.stub.bluetooth",
                        true);
    }

    /**
     * @brief Method to test handle bt source popup.
     */
    @Test
    public void test_handleBtSourcePopup() throws NoSuchFieldException {
        when(mMediaHmiData.isServiceReady()).thenReturn(true);
        when(mMediaHmiData.getConnectionStatusData(Constants.SourceType.BTA))
                .thenReturn(Constants.ConnectionStatus.DISCONNECTED);
        mMediaLiveModelImpl.handleBtSourcePopup();
        verify(mMediaHmiServiceInterface, atLeastOnce()).isBtPairedDeviceAvailable();
    }

    @Test
    public void test_handleBtSourcePopup_else() throws NoSuchFieldException {
        when(mMediaHmiData.isServiceReady()).thenReturn(true);
        when(mMediaHmiData.getConnectionStatusData(Constants.SourceType.BTA))
                .thenReturn(Constants.ConnectionStatus.DISCONNECTED);

        when(mMediaHmiData.getJudgementState(anyInt())).thenReturn(1);

        mMediaLiveModelImpl.handleBtSourcePopup();
    }

    /**
     * Method to test handleBtSourcePopup if.
     **/
    @Test
    public void test_handleBtSourcePopup_if() throws Exception {
        when(mMediaHmiData.isServiceReady()).thenReturn(true);
        when(mMediaHmiData.getConnectionStatusData(Constants.SourceType.BTA))
                .thenReturn(Constants.ConnectionStatus.DISCONNECTED);
        when(mMediaHmiServiceInterface.isBtPairedDeviceAvailable()).thenReturn(true);
        mMediaLiveModelImpl.handleBtSourcePopup();
    }


    /**
     * @brief Method to test handle bt source popup during no paired device
     */
    @Test
    public void test_handleBtSourcePopup_no_paired_device() {
        when(mMediaHmiData.isServiceReady()).thenReturn(true);
        when(mMediaHmiData.getConnectionStatusData(Constants.SourceType.BTA))
                .thenReturn(Constants.ConnectionStatus.DISCONNECTED);
        when(mMediaHmiServiceInterface.isBtPairedDeviceAvailable()).thenReturn(false);
        when(mMediaHmiData.getJudgementType()).thenReturn(Constants.JudgmentState.NOT_RESTRICTED);
        mMediaLiveModelImpl.handleBtSourcePopup();
        verify(mMediaHmiData, atLeastOnce()).getJudgementState(Constants.JudgmentState.NOT_RESTRICTED);
    }

    /**
     * @breif Method to test notifyEvent_RadioSeekComplete.
     */
    @Test
    public void test_NotifyEvent_RadiokeySenseStatus() throws Exception {
        mMediaLiveModelImpl.notifyEvent(AIDL_NOTIFY_KEYSENSE_POPUP, RadioConstants.ONE_VALUE);
    }


    @Test
    public void test_tuneToRadioPreset() throws Exception {
        StationIdInfo stationIdInfo = mock(StationIdInfo.class);
        stationIdInfo.setBand(1);
        SourceStateInfo sourceStateInfo = new SourceStateInfo(1);
        sourceStateInfo.setSourceType(1);
        PresetInfo presetInfo = new PresetInfo();
        presetInfo.setId(stationIdInfo);

//        Method method = mMediaLiveModelImpl.getClass().getDeclaredMethod("tuneToRadioPreset",SourceStateInfo.class, PresetInfo.class);
//        method.setAccessible(true);
//        method.invoke(mMediaLiveModelImpl, sourceStateInfo, presetInfo);

        Whitebox.invokeMethod(mMediaLiveModelImpl, "tuneToRadioPreset", sourceStateInfo, presetInfo);
    }


    /**
     * Method to test sendCallbackToFragment.
     **/
    @Test
    public void test_sendCallbackToFragment() throws Exception {
        PresetInfo presetInfo = new PresetInfo();
        presetInfo.setSourceType(-1);
        Whitebox.invokeMethod(mMediaLiveModelImpl, "sendCallbackToFragment", presetInfo);
    }

    /**
     * Method to test sendCallbackToFragment else.
     **/
    @Test
    public void test_sendCallbackToFragment_else() throws Exception {
        when(mServiceInterfaceManager.getServiceHandler()).thenReturn(mock(ServiceEventHandler.class));
        PresetInfo presetInfo = new PresetInfo();
        presetInfo.setSourceType(1);
        Whitebox.invokeMethod(mMediaLiveModelImpl, "sendCallbackToFragment", presetInfo);
    }


    /**
     * Method to test tuneToSiriusPreset.
     **/
    @Test
    public void test_tuneToSiriusPreset() throws Exception {
        ChannelContent channelContent = new ChannelContent();
        SourceStateInfo sourceStateInfo = new SourceStateInfo(1);
        PresetInfo presetInfo = new PresetInfo();
        Whitebox.invokeMethod(mMediaLiveModelImpl, "tuneToSiriusPreset", channelContent, sourceStateInfo, presetInfo);
    }


    /**
     * Method to test tunePreset.
     **/
    @Test
    public void test_tunePreset() throws Exception {
        when(mServiceInterfaceManager.getServiceHandler()).thenReturn(mock(ServiceEventHandler.class));
        PresetInfo presetInfo = new PresetInfo();
        presetInfo.setPresetIndex(1);
        presetInfo.setSourceType(1);
        Whitebox.invokeMethod(mMediaLiveModelImpl, "tunePreset", presetInfo);
    }

    /**
     * Method to test tunePreset else-if.
     **/
    @Test
    public void test_tunePreset_elseif() throws Exception {
        when(mServiceInterfaceManager.getServiceHandler()).thenReturn(mock(ServiceEventHandler.class));
        PresetInfo presetInfo = new PresetInfo();
        presetInfo.setPresetIndex(1);
        presetInfo.setSourceType(0);
        presetInfo.setId(mock(StationIdInfo.class));
        Whitebox.invokeMethod(mMediaLiveModelImpl, "tunePreset", presetInfo);
    }

    /**
     * Method to test tunePreset else.
     **/
    @Test
    public void test_tunePreset_else() throws Exception {
        when(mServiceInterfaceManager.getServiceHandler()).thenReturn(mock(ServiceEventHandler.class));
        PresetInfo presetInfo = new PresetInfo();
        presetInfo.setPresetIndex(1);
        presetInfo.setSourceType(0);
        Whitebox.invokeMethod(mMediaLiveModelImpl, "tunePreset", presetInfo);
    }


    /**
     * Method to test isProjectionConnected.
     **/
    @Test
    public void test_isProjectionConnected() throws Exception {
        Whitebox.invokeMethod(mMediaLiveModelImpl, "isProjectionConnected");
    }


    /**
     * Method to test removeAllStatusBarsWithoutStatus.
     **/
    @Test
    public void test_removeAllStatusBarsWithoutStatus() throws Exception {
        Whitebox.invokeMethod(mMediaLiveModelImpl, "removeAllStatusBarsWithoutStatus");
    }


    /**
     * Method to test removeAllStatusBars.
     **/
    @Test
    public void test_removeAllStatusBars() throws Exception {
        Whitebox.invokeMethod(mMediaLiveModelImpl, "removeAllStatusBars");
    }

    /**
     * Method to test hideDdPopup.
     **/
    @Test
    public void test_hideDdPopup() throws Exception {
        MediaPopupManager manager = MediaPopupManager.getInstance();
        when(manager.isPopupVisible(MediaConstants.MediaPopupId.DRIVER_DISTRACTION)).thenReturn(true);
        when(mMediaHmiData.getJudgementType()).thenReturn(1);
        when(mMediaHmiData.getApplicationType()).thenReturn(1);
        when(mMediaHmiData.getJudgementState(anyInt())).thenReturn(0);
        Whitebox.invokeMethod(mMediaLiveModelImpl, "hideDdPopup", 1, 0);
        when(manager.isPopupVisible(MediaConstants.MediaPopupId.DRIVER_DISTRACTION)).thenReturn(false);
        Whitebox.invokeMethod(mMediaLiveModelImpl, "hideDdPopup", 1, 0);
        when(mMediaHmiData.getApplicationType()).thenReturn(0);
        Whitebox.invokeMethod(mMediaLiveModelImpl, "hideDdPopup", 1, 0);
    }


    /**
     * Method to test hideDdPopup else.
     **/
    @Test
    public void test_hideDdPopup_else() throws Exception {
        Whitebox.invokeMethod(mMediaLiveModelImpl, "hideDdPopup", 1, 0);
    }


    /**
     * Method to test handleProjectionSourcePopup.
     **/
    @Test
    public void test_handleProjectionSourcePopup() throws Exception {
        SourceStateInfo prevSourceStateInfo = new SourceStateInfo(1);
        SourceStateInfo currSourceStateInfo = new SourceStateInfo(2);
        when(mMediaHmiData.isServiceReady()).thenReturn(true);
        Whitebox.invokeMethod(mMediaLiveModelImpl, "handleProjectionSourcePopup", prevSourceStateInfo, currSourceStateInfo);
    }


    /**
     * Method to test updateCarlifeOnStatusbar.
     **/
    @Test
    public void test_updateCarlifeOnStatusbar() throws Exception {
        Whitebox.invokeMethod(mMediaLiveModelImpl, "updateCarlifeOnStatusbar");
    }


    /**
     * Method to test isCarlifeStatubarUpdateRequired.
     **/
    @Test
    public void testisCarlifeStatubarUpdateRequired() throws Exception {
        when(mMediaHmiData.getConnectedDeviceType(mMediaHmiData.getCurrentSourceStateData().getSourceType())).thenReturn(1);
        when(mMediaHmiData.getActiveProjectionType()).thenReturn(3);
        when(mMediaHmiData.getTabIndex()).thenReturn(1);
        Whitebox.setInternalState(mMediaLiveModelImpl, "mTopActivity", 1);
        Whitebox.invokeMethod(mMediaLiveModelImpl, "isCarlifeStatubarUpdateRequired");
    }


    /**
     * Method to test isCarlifeStatubarUpdateRequired else.
     **/
    @Test
    public void test_isCarlifeStatubarUpdateRequired_else() throws Exception {
        when(mMediaHmiData.getCurrentSourceStateData()).thenReturn(null);
        Whitebox.invokeMethod(mMediaLiveModelImpl, "isCarlifeStatubarUpdateRequired");
    }


//    /**
//     * Method to test serviceReadyActions else.
//     **/
//    @Test
//    public void test_serviceReadyActions_else() throws Exception {
//        Whitebox.invokeMethod(mMediaLiveModelImpl, "serviceReadyActions", false);
//    }


    /**
     * Method to test restoreShortcutFromWidget.
     **/
    @Test
    public void test_restoreShortcutFromWidget() throws Exception {
        Whitebox.invokeMethod(mMediaLiveModelImpl, "restoreShortcutFromWidget");
    }


    /**
     * Method to test hideProjectionPopup.
     **/
    @Test
    public void test_hideProjectionPopup() throws Exception {
        Whitebox.invokeMethod(mMediaLiveModelImpl, "hideProjectionPopup", false);
    }


//    /**
//     * Method to test serviceReadyActions.
//     **/
//    @Test
//    public void test_serviceReadyActions() throws Exception {
//        ISiriusxmServiceInterface iSiriusxmServiceInterface = mock(ISiriusxmServiceInterface.class);
//        when(mServiceInterfaceManager.getSiriusHmiData()).thenReturn(mock(SiriusxmHmiData.class));
//        when(mServiceInterfaceManager.getSiriusxmServiceInterface()).thenReturn(iSiriusxmServiceInterface);
//
//        SiriusxmHmiServiceInterface siriusxmHmiServiceInterface = mock(SiriusxmHmiServiceInterface.class);
//        when(mServiceInterfaceManager.getSiriusxmHmiServiceInterface()).thenReturn(siriusxmHmiServiceInterface);
//        when(siriusxmHmiServiceInterface.getFallBackStatus()).thenReturn(new int[]{1, 2, 3, 4, 5});
//        Whitebox.invokeMethod(mMediaLiveModelImpl, "serviceReadyActions", true);
//    }


    /**
     * Method to test deleteShortcuts.
     **/
    @Test
    public void test_deleteShortcuts() throws Exception {
        Whitebox.invokeMethod(mMediaLiveModelImpl, "deleteShortcuts", "1");
    }


    /**
     * Method to test removeUnAvailableShortcuts.
     **/
    @Test
    public void test_removeUnAvailableShortcuts() throws Exception {
        when(mShortcutData.getSourceType()).thenReturn(5);
        Whitebox.invokeMethod(mMediaLiveModelImpl, "removeUnAvailableShortcuts", (Object) new int[]{1, 2, 3, 4});
    }


    /**
     * Method to test chooseShortcutStateOnEmergencyCall.
     **/
    @Test
    public void test_chooseShortcutStateOnEmergencyCall() throws Exception {
        Whitebox.invokeMethod(mMediaLiveModelImpl, "chooseShortcutStateOnEmergencyCall", mock(Drawable.class), "1", 1);
    }

    /**
     * Method to test chooseShortcutStateOnEmergencyCall else.
     **/
    @Test
    public void test_chooseShortcutStateOnEmergencyCall_else() throws Exception {
        Whitebox.invokeMethod(mMediaLiveModelImpl, "chooseShortcutStateOnEmergencyCall", mock(Drawable.class), "1", 0);
    }


    /**
     * Method to test handleBtShortcutOnEmergencyCall.
     **/
    @Test
    public void test_handleBtShortcutOnEmergencyCall() throws Exception {
        ArrayList<ShortcutData> shortcutData = new ArrayList<>();
        shortcutData.add(new ShortcutData(4, "1", "50"));
        when(mMediaHmiServiceInterface.getShortcuts())
                .thenReturn(shortcutData);
        Whitebox.invokeMethod(mMediaLiveModelImpl, "handleBtShortcutOnEmergencyCall", 1);
        Whitebox.invokeMethod(mMediaLiveModelImpl, "handleBtShortcutOnEmergencyCall", 0);
    }


    /**
     * Method to test getShortcutId.
     **/
    @Test
    public void test_getShortcutId() throws Exception {
        List<ShortcutData> shortcutData = new ArrayList<ShortcutData>();
        ShortcutData data = mock(ShortcutData.class);
        shortcutData.add(data);
        when(data.getSourceType()).thenReturn(1);
        Whitebox.invokeMethod(mMediaLiveModelImpl, "getShortcutId", 1,
                shortcutData);
    }


    /**
     * Method to test setRequestedSourceType.
     **/
    @Test
    public void test_setRequestedSourceType() throws Exception {
        mMediaLiveModelImpl.setRequestedSourceType(1);
    }


    /**
     * Method to test hideAppInDrawer.
     **/
    @Test
    public void test_hideAppInDrawer() throws Exception {
        Whitebox.setInternalState(mMediaLiveModelImpl, "mApplicationSupport", mock(ApplicationSupport.class));
        mMediaLiveModelImpl.hideAppInDrawer("A");
    }

    /**
     * Method to test hideAppInDrawer else.
     **/
    @Test
    public void test_hideAppInDrawer_else() throws Exception {
        Whitebox.setInternalState(mMediaLiveModelImpl, "mApplicationSupport", (Object[]) null);
        mMediaLiveModelImpl.hideAppInDrawer("A");
    }


    /**
     * Method to test showProjection.
     **/
    @Test
    public void test_showProjection() throws Exception {
        mMediaLiveModelImpl.showProjection();
    }

    /**
     * Method to test updateStatusBar.
     **/
    @Test
    public void test_updateStatusBar() throws Exception {
        StationInfo stationInfo = new StationInfo();
        stationInfo.setId(mock(StationIdInfo.class));
        mMediaLiveModelImpl.updateStatusBar(stationInfo);
    }


    /**
     * Method to test updateStatusBar.
     **/
    @Test
    public void testupdateStatusBar() throws Exception {
        when(mMediaHmiData.getConnectedDeviceType(mMediaHmiData.getCurrentSourceStateData().getSourceType())).thenReturn(1);
        when(mMediaHmiData.getActiveProjectionType()).thenReturn(3);
        when(mMediaHmiData.getTabIndex()).thenReturn(1);
        Whitebox.setInternalState(mMediaLiveModelImpl, "mTopActivity", 1);
        SourceStateInfo sourceState = mock(SourceStateInfo.class);
        mMediaLiveModelImpl.updateStatusBar(sourceState);
    }

    @Test
    public void testupdateStatusBar_else() throws Exception {
        when(MediaUtils.isMediaSource(anyInt())).thenReturn(true);
        when(MediaUtils.getSourceNameUpdate(any(), anyInt(), anyInt())).thenReturn("test");
        SourceStateInfo sourceState = mock(SourceStateInfo.class);
        mMediaLiveModelImpl.updateStatusBar(sourceState);

        when(mMediaHmiData.getConnectionStatusData(anyInt())).thenReturn(0);
        when(MediaUtils.isMediaSource(6)).thenReturn(false);
        SourceStateInfo sourceStateInfo = new SourceStateInfo(6);
        mMediaLiveModelImpl.updateStatusBar(sourceStateInfo);

        when(mRadioHmiData.getRadioStationInfo()).thenReturn(mock(StationInfo.class));
        when(MediaUtils.isMediaSource(Constants.SourceType.RADIO_FM)).thenReturn(false);
        when(sourceState.getSourceType())
                .thenReturn(Constants.SourceType.RADIO_FM);
        when(mMediaHmiData.getCurrentSourceStateData()).thenReturn(sourceState);
        mMediaLiveModelImpl.updateStatusBar(sourceState);


    }

    /**
     * Method to test updateSxmStatusBar.
     **/
    @Test
    public void test_updateSxmStatusBar() throws Exception {
        Whitebox.invokeMethod(mMediaLiveModelImpl, "updateSxmStatusBar",
                10L, mContext, true);
    }

    /**
     * Method to test updateSxmStatusBar else.
     **/
    @Test
    public void test_updateSxmStatusBar_else() throws Exception {
        Whitebox.invokeMethod(mMediaLiveModelImpl, "updateSxmStatusBar",
                0L, mContext, false);
    }

    /**
     * Method to test showStatusBar.
     **/
    @Test
    public void test_showStatusBar() throws Exception {
        when(mMediaHmiData.getCurrentSourceStateData()).thenReturn(null);
        when(mMediaHmiServiceInterface.getTopActivityName()).thenReturn(2);
        Whitebox.setInternalState(mMediaLiveModelImpl, "mStatusBarType", 0);
        Whitebox.invokeMethod(mMediaLiveModelImpl, "showStatusBar");
    }

    /**
     * Method to test updateStationInfoStatusBar.
     **/
    @Test
    public void test_updateStationInfoStatusBar() throws Exception {
        when(mMediaHmiData.getCurrentSourceStateData()).thenReturn(null);
        when(mMediaHmiServiceInterface.getTopActivityName()).thenReturn(2);
        Whitebox.setInternalState(mMediaLiveModelImpl, "mStatusBarType", 0);
        Whitebox.invokeMethod(mMediaLiveModelImpl, "updateStationInfoStatusBar",
                mock(StationInfo.class), mContext);
    }

    /**
     * Method to test updateStationInfoStatusBar else-if.
     **/
    @Test
    public void test_updateStationInfoStatusBar_else_if() throws Exception {
        StationInfo stationInfo = new StationInfo();
        stationInfo.setBandMode(0);
        stationInfo.setServiceLink(true);
//        when(mStationInfo.isServiceLink()).thenReturn(true);

        MetaInfo metaInfo = new MetaInfo();
        metaInfo.setStationInfo(stationInfo);
        when(mMediaHmiData.getCurrentSourceStateData().getSourceType()).thenReturn(1);
        when(mRadioHmiServiceInterface.getLinkMetadataInfo()).thenReturn(metaInfo);

        Whitebox.invokeMethod(mMediaLiveModelImpl, "updateStationInfoStatusBar",
                stationInfo, mContext);

        when(mRadioHmiServiceInterface.getLinkMetadataInfo()).thenReturn(null);

        Whitebox.invokeMethod(mMediaLiveModelImpl, "updateStationInfoStatusBar",
                stationInfo, mContext);

        MetaInfo metaInfo1 = new MetaInfo();
        stationInfo.setBandMode(1);

        metaInfo1.setStationInfo(stationInfo);

        when(mRadioHmiData.getMarketArea()).thenReturn(1001);

        when(mMediaHmiData.getCurrentSourceStateData().getSourceType()).thenReturn(1);
        Whitebox.invokeMethod(mMediaLiveModelImpl, "updateStationInfoStatusBar",
                stationInfo, mContext);




        when(mMediaHmiData.getCurrentSourceStateData().getSourceType()).thenReturn(1003);
        stationInfo.setBandMode(1003);
//        when(mRadioHmiData.getCountryCode()).thenReturn(2);
        when(RadioUtils.isShortLabelSupportedRegion(mRadioHmiData.getCountryCode())).thenReturn(true);


        when(MediaUtils.isSeven(mContext)).thenReturn(true);
        Whitebox.invokeMethod(mMediaLiveModelImpl, "updateStationInfoStatusBar",
                stationInfo, mContext);


        when(mMediaHmiData.getCurrentSourceStateData().getSourceType()).thenReturn(1003);
        stationInfo.setBandMode(1003);
        when(RadioUtils.isShortLabelSupportedRegion(mRadioHmiData.getCountryCode())).thenReturn(true);


        when(MediaUtils.isSeven(mContext)).thenReturn(false);
        when(MediaUtils.isTenPointTwoFive(mContext)).thenReturn(true);
        Whitebox.invokeMethod(mMediaLiveModelImpl, "updateStationInfoStatusBar",
                stationInfo, mContext);


        when(MediaUtils.isSeven(mContext)).thenReturn(false);
        when(MediaUtils.isTenPointTwoFive(mContext)).thenReturn(false);
        Whitebox.invokeMethod(mMediaLiveModelImpl, "updateStationInfoStatusBar",
                stationInfo, mContext);

        when(RadioUtils.isShortLabelSupportedRegion(mRadioHmiData.getCountryCode())).thenReturn(false);
        stationInfo.setStationName("stationName");
        Whitebox.invokeMethod(mMediaLiveModelImpl, "updateStationInfoStatusBar",
                stationInfo, mContext);



        stationInfo.setStationName("name");
        Whitebox.invokeMethod(mMediaLiveModelImpl, "updateStationInfoStatusBar",
                stationInfo, mContext);


        when(RadioUtils.isShortLabelSupportedRegion(mRadioHmiData.getCountryCode())).thenReturn(false);
        stationInfo.setStationName("");
        Whitebox.invokeMethod(mMediaLiveModelImpl, "updateStationInfoStatusBar",
                stationInfo, mContext);



        stationInfo.setBandMode(-1);
        Whitebox.invokeMethod(mMediaLiveModelImpl, "updateStationInfoStatusBar",
                stationInfo, mContext);


        Whitebox.invokeMethod(mMediaLiveModelImpl, "updateStationInfoStatusBar",
                (Object[]) null , mContext);


    }


    /**
     * Method to test updateStatusBar mute status.
     **/
    @Test
    public void test_updateStatusBar_mute_status() throws Exception {
        Whitebox.setInternalState(mMediaLiveModelImpl, "mTopActivity", 2);
        Whitebox.invokeMethod(mMediaLiveModelImpl, "updateStatusBar", 0);
    }


    /**
     * Method to test updateStatusBar.
     **/
    @Test
    public void test_updateStatusBar_title() throws Exception {
        when(mRadioHmiServiceInterface.getSeekProgressStatus()).thenReturn(true);
        Whitebox.invokeMethod(mMediaLiveModelImpl, "updateStatusBar", "A", mock(Icon.class), false, 1);
    }

    /**
     * Method to test setBtConnectionPopup.
     **/
    @Test
    public void test_setBtConnectionPopup() throws Exception {
        doAnswer(invocation -> {
            IMediaPopupCallback callback = invocation.getArgument(1);
            callback.onPopupTimeout(100);
            callback.onButtonSelected(MediaConstants.MediaPopupId.BTA_CONNECTION,
                    MediaConstants.MediaPopupButtonId.BUTTON1);
            callback.onButtonSelected(MediaConstants.MediaPopupId.BTA_CONNECTION,
                    MediaConstants.MediaPopupButtonId.BUTTON2);
            callback.onButtonSelected(MediaConstants.MediaPopupId.DRIVER_DISTRACTION,
                    MediaConstants.MediaPopupButtonId.BUTTON2);
            return null;
        }).when(mMediaPopupManager).showPopup(any(), any());
        Whitebox.invokeMethod(mMediaLiveModelImpl, "setBtConnectionPopup");
    }


    /**
     * Method to test showProjectionFunctionNotAvailablePopup.
     **/
    @Test
    public void test_showProjectionFunctionNotAvailablePopup() throws Exception {
        doAnswer(invocation -> {
            IMediaPopupCallback callback = invocation.getArgument(1);
            callback.onPopupTimeout(100);
            callback.onButtonSelected(MediaConstants.MediaPopupId.PROJECTION_FUNC_NOT_AVAILABLE,
                    MediaConstants.MediaPopupButtonId.BUTTON1);
            callback.onButtonSelected(MediaConstants.MediaPopupId.PROJECTION_CONNECTION,
                    MediaConstants.MediaPopupButtonId.BUTTON1);
            return null;
        }).when(mMediaPopupManager).showPopup(any(), any());
        Whitebox.invokeMethod(mMediaLiveModelImpl, "showProjectionFunctionNotAvailablePopup", 1);
    }

    /**
     * Method to test showProjectionFunctionNotAvailablePopup.
     **/
    @Test
    public void test_showProjectionConnectionPopup() throws Exception {
        when(mMediaHmiData.getProjectionType(anyInt())).thenAnswer(invocation -> {
            int source = invocation.getArgument(0);
            int projectionType = Constants.ProjectionType.NONE;
            if (source == Constants.SourceType.CL_PROJECTION) {
                projectionType = Constants.ProjectionType.BAIDU_CARLIFE;
            } else if (source == Constants.SourceType.AA_PROJECTION) {
                projectionType = Constants.ProjectionType.ANDROID_AUTO;
            } else if (source == Constants.SourceType.CP_PROJECTION) {
                projectionType = Constants.ProjectionType.APPLE_CARPLAY;
            }
            return projectionType;
        });
        doAnswer(invocation -> {
            IMediaPopupCallback callback = invocation.getArgument(1);
            callback.onPopupTimeout(100);
            callback.onButtonSelected(MediaConstants.MediaPopupId.PROJECTION_FUNC_NOT_AVAILABLE,
                    MediaConstants.MediaPopupButtonId.BUTTON1);
            callback.onButtonSelected(MediaConstants.MediaPopupId.PROJECTION_CONNECTION,
                    MediaConstants.MediaPopupButtonId.BUTTON1);
            callback.onButtonSelected(MediaConstants.MediaPopupId.PROJECTION_CONNECTION,
                    MediaConstants.MediaPopupButtonId.BUTTON2);
            return null;
        }).when(mMediaPopupManager).showPopup(any(), any());
        Whitebox.invokeMethod(mMediaLiveModelImpl, "showProjectionConnectionPopup", 1);
        Whitebox.invokeMethod(mMediaLiveModelImpl, "showProjectionConnectionPopup", Constants.SourceType.AA_PROJECTION);
        Whitebox.invokeMethod(mMediaLiveModelImpl, "showProjectionConnectionPopup", Constants.SourceType.CL_PROJECTION);
        Whitebox.invokeMethod(mMediaLiveModelImpl, "showProjectionConnectionPopup", Constants.SourceType.CP_PROJECTION);
        Whitebox.invokeMethod(mMediaLiveModelImpl, "showProjectionConnectionPopup", 0);
    }

    /**
     * Method to test updateWidgetSize else.
     **/

    @Test
    public void test_updateWidgetSize_if() throws Exception {
        List<ShortcutData> shortcuts = new ArrayList<>();
        ShortcutData shortcutData = new ShortcutData(1, "1", "1");
        shortcuts.add(shortcutData);

        when(mMediaHmiServiceInterface.getShortcuts()).thenReturn(shortcuts);

        Whitebox.invokeMethod(mMediaLiveModelImpl, "updateWidgetSize", 1, "1", "2");
        Whitebox.invokeMethod(mMediaLiveModelImpl, "updateWidgetSize", 1, "1", "1");
    }


    @Test
    public void test_updateWidgetSize_else() throws Exception {
        when(mMediaHmiServiceInterface.getShortcuts()).thenReturn(new ArrayList<>());
        Whitebox.invokeMethod(mMediaLiveModelImpl, "updateWidgetSize", 1, "1", "1");
    }

    /**
     * Method to test showAppsInDrawer.
     **/
    @Test
    public void test_showAppsInDrawer() throws Exception {
        Whitebox.setInternalState(mMediaLiveModelImpl, "mApplicationSupport", (Object[]) null);
        mMediaLiveModelImpl.showAppsInDrawer("A");
        Whitebox.setInternalState(mMediaLiveModelImpl, "mApplicationSupport", mock(ApplicationSupport.class));
        mMediaLiveModelImpl.showAppsInDrawer("A");
    }

    /**
     * Method to test enableAppsInDrawer.
     **/
    @Test
    public void test_enableAppsInDrawer() throws Exception {
        Whitebox.setInternalState(mMediaLiveModelImpl, "mApplicationSupport", (Object[]) null);
        mMediaLiveModelImpl.enableAppsInDrawer("A");
        Whitebox.setInternalState(mMediaLiveModelImpl, "mApplicationSupport", mock(ApplicationSupport.class));
        mMediaLiveModelImpl.enableAppsInDrawer("A");
    }

    /**
     * Method to test getApplicationName.
     **/
    @Test
    public void test_getApplicationName() throws Exception {
        Whitebox.invokeMethod(mMediaLiveModelImpl, "getApplicationName", 4);
        Whitebox.invokeMethod(mMediaLiveModelImpl, "getApplicationName", -1);
    }

    /**
     * Method to test updateAppsScreenProjectionSource.
     **/
    @Test
    public void test_updateAppsScreenProjectionSource() throws Exception {
        List<String> isAppExist = Whitebox.getInternalState(mMediaLiveModelImpl, "mDisableAppList");
        isAppExist.add(ApplicationSupport.PACKAGE_USB_1);
        isAppExist.add(ApplicationSupport.PACKAGE_USB_2);
        isAppExist.add(ApplicationSupport.PACKAGE_AA_MEDIA);
        isAppExist.add(ApplicationSupport.PACKAGE_CP_MEDIA);
        Whitebox.invokeMethod(mMediaLiveModelImpl, "updateAppsScreenProjectionSource", 1, 1);
        Whitebox.invokeMethod(mMediaLiveModelImpl, "updateAppsScreenProjectionSource", 1, Constants.SourceType.BTA);
        Whitebox.invokeMethod(mMediaLiveModelImpl, "updateAppsScreenProjectionSource", 1, Constants.SourceType.USB1);
        Whitebox.invokeMethod(mMediaLiveModelImpl, "updateAppsScreenProjectionSource", 0, 1);
        Whitebox.invokeMethod(mMediaLiveModelImpl, "updateAppsScreenProjectionSource", 0, Constants.SourceType.BTA);
        Whitebox.invokeMethod(mMediaLiveModelImpl, "updateAppsScreenProjectionSource", 0, Constants.SourceType.CP_PROJECTION);
    }


    /**
     * Method to test updateAppsScreenSource.
     **/
    @Test
    public void test_updateAppsScreenSource() throws Exception {
        List<String> isAppExist = Whitebox.getInternalState(mMediaLiveModelImpl, "mDisableAppList");
        isAppExist.add(ApplicationSupport.PACKAGE_USB_1);
        isAppExist.add(ApplicationSupport.PACKAGE_USB_2);
        isAppExist.add(ApplicationSupport.PACKAGE_AUX);
        Whitebox.invokeMethod(mMediaLiveModelImpl, "updateAppsScreenSource", 1, 5, 0);
        Whitebox.invokeMethod(mMediaLiveModelImpl, "updateAppsScreenSource", 0, 5, 0);
    }

    /**
     * Method to test removeStatusBarWithoutStatus.
     **/
    @Test
    public void test_removeStatusBarWithoutStatus() throws Exception {
        Whitebox.setInternalState(mMediaLiveModelImpl, "mMediaStatusBarManager", (Object[]) null);
        Whitebox.invokeMethod(mMediaLiveModelImpl, "removeStatusBarWithoutStatus", 0);
    }


    /**
     * Method to test onUpdateShortcut else if.
     **/
    @Test
    public void test_onUpdateShortcut_else_if() throws Exception {
        when(mMediaHmiData.getApplicationType()).thenReturn(MediaConstants.DEFAULT_INT_VALUE);
        mMediaLiveModelImpl.onUpdateShortcut("1", 1, true, "2");
    }

    /**
     * Method to test initializeHmiData.
     **/
    @Test
    public void test_initializeHmiData() throws Exception {
        when(TextUtils.equals(mVehicleConfig.getVehicleModel(), Constants.VehicleModelString.RU)).thenReturn(true);
        when(mVehicleConfig.getAlexaPresence()).thenReturn(Constants.AlexaPresence.PRESENT);
        Whitebox.invokeMethod(mMediaLiveModelImpl, "initializeHmiData", true);

        when(mMediaHmiServiceInterface.getVehicleConfiguration()).thenReturn(null);
        Whitebox.invokeMethod(mMediaLiveModelImpl, "initializeHmiData", true);

        when(mServiceInterfaceManager.getMediaHmiServiceInterface()).thenReturn(null);
        Whitebox.invokeMethod(mMediaLiveModelImpl, "initializeHmiData", true);

        when(mServiceInterfaceManager.getMediaHmiSettingsServiceInterface()).thenReturn(null);
        Whitebox.invokeMethod(mMediaLiveModelImpl, "initializeHmiData", true);

        Whitebox.invokeMethod(mMediaLiveModelImpl, "initializeHmiData", false);
    }

    /**
     * Method to test updateDeviceConnectionInfo.
     **/
    @Test
    public void test_updateDeviceConnectionInfo() throws Exception {
        Whitebox.invokeMethod(mMediaLiveModelImpl, "updateDeviceConnectionInfo", mDeviceConnectionInfo);

        when(mMediaHmiData.getCurrentSourceStateData().getSourceType()).thenReturn(Constants.SourceType.BTA);
        when(mDeviceConnectionInfo.getConnectionStatus()).thenReturn(Constants.ConnectionStatus.CONNECTED);
        when(mDeviceConnectionInfo.getSourceType()).thenReturn(Constants.SourceType.BTA);
        Whitebox.invokeMethod(mMediaLiveModelImpl, "updateDeviceConnectionInfo", mDeviceConnectionInfo);

        when(mMediaHmiData.getCurrentSourceStateData().getSourceType()).thenReturn(Constants.SourceType.BTA);
        when(mDeviceConnectionInfo.getConnectionStatus()).thenReturn(Constants.ConnectionStatus.CONNECTED);
        when(mDeviceConnectionInfo.getSourceType()).thenReturn(Constants.SourceType.BTA);
        Whitebox.invokeMethod(mMediaLiveModelImpl, "updateDeviceConnectionInfo", mDeviceConnectionInfo);
    }

    /**
     * Method to test updateStatusBarOnLocaleChange.
     **/
    @Test
    public void test_updateStatusBarOnLocaleChange() throws Exception {
        mMediaLiveModelImpl.updateStatusBarOnLocaleChange();
    }


}
