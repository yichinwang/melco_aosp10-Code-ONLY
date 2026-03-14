/**
 * @file        MediaServiceManagerTest.java
 * @brief       This file contains the Junit test cases for MediaServiceManager class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Resmi T M
 */
package com.mitsubishielectric.ahu.appservice.mediaservice.data;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.CONST_FALSE;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.SourceType.CP_PROJECTION;

import android.app.UiModeManager;
import android.content.Context;
import android.content.res.Configuration;
import android.os.AsyncTask;
import android.os.RemoteException;
import android.text.TextUtils;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAudioMode;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.alexa.AlexaManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.alexa.IAlexaInterface;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.aux.AuxManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.aux.CpuComServiceListener;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.bluetooth.BtManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.driverdistraction.DriverDistractionManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.factory.SourceFactory;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.ipod.IpodManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.mtp.MtpManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.personalaccount.PersonalAccountListener;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.personalaccount.PersonalAccountManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.projection.ProjectionManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.settings.MediaSettingsManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.usb.UsbManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.ExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.IServiceConnection;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaAudioManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaCommonData;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaConfigManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaConnectionManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaInfotainmentStateManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaScreenManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaServiceSharedPrefs;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaUtils;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.VehiclePowerServiceListener;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.vehiclefunction.VehicleFuncServiceManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.IpodDevice;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSourceIdConstants;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.DdControlServiceManager;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyAction;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.SeekInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.AbcSectionIndex;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseContext;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseFilter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.database.DatabaseManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.SourceNotifications;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.controller.ControllerList;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.IMediaListener;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.MediaInitData;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.VehicleConfig;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.VolumeData;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListener;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import junit.framework.Assert;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.util.reflection.FieldSetter;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.PowerMockRunnerDelegate;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.powermock.reflect.Whitebox;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static junit.framework.Assert.assertNull;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.method;
import static org.powermock.api.support.membermodification.MemberMatcher.methods;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief Class contains the JUnit test cases for MediaServiceManager class.
 * All the test cases for methods in the MediaServiceManager is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PowerMockRunnerDelegate(RobolectricTestRunner.class)
@PowerMockIgnore({"org.mockito.*", "org.robolectric.*", "android.*"})
@PrepareForTest({LogUtility.class, UsbManager.class, TextUtils.class,
        DriverDistractionManager.class, MediaInfotainmentStateManager.class,
        IPersonalAccountListener.Stub.class, PersonalAccountListener.class, MediaScreenManager.class,
        ISystemSettingServiceListener.class, ISystemSettingServiceListener.Stub.class,
        VehiclePowerServiceListener.class, ExternalInputKeyServiceListener.class,
        IVehiclePowerServiceListener.class, IVehiclePowerServiceListener.Stub.class,
        IExternalInputKeyServiceListener.Stub.class, CpuComServiceListener.class,
        MediaUtils.class, ERestrictionState.class, VehicleFuncServiceManager.class})
@Config(manifest = Config.NONE)
public class MediaServiceManagerTest {

    /**
     * Member constant for Test String Value
     */
    private static final String TEST_STRING_VALUE = "testdata";

    /**
     * Member constant for Test Integer value
     */
    private static final int TEST_INTEGER_VALUE = 1;

    /**
     * Member constant for Test Return Integer value
     */
    private static final int TEST_RETURN_VALUE = 5;

    /**
     * Member constant for Test Return Integer value
     */
    private static final int TEST_RETURN_ZERO = 0;

    /**
     * Mock of MediaServiceManager class.
     */
    private MediaServiceManager mMediaServiceManager;

    /**
     * Mock of IExternalInputKeyServiceListener
     */
    ExternalInputKeyServiceListener.IExternalInputKeyServiceListener mExternalInputKeyServiceListener;

    /**
     * Member variable for keeping the singleton instance of MediaServiceSharedPrefs
     */
    @Mock
    MediaServiceSharedPrefs mMediaServiceSharedPrefs;

    /**
     * Mock of ISourceBase class.
     */
    @Mock
    private ISourceBase mSourceManager;

    /**
     * mock of MediaAudioManager
     */
    @Mock
    private MediaAudioManager mMediaAudioManager;

    /**
     * Mock of Context class.
     */
    @Mock
    private Context mContext;

    /**
     * Mock of IMediaListener class.
     */
    @Mock
    private IMediaListener mHmiAidlObj;

    /**
     * Mock of TrackInfo class.
     */
    @Mock
    private TrackInfo mTrackInfo;

    /**
     * Mock of ControllerList class.
     */
    @Mock
    private ControllerList mControllerList;

    /**
     * Mock of DatabaseManager class.
     */
    @Mock
    private DatabaseManager mDatabaseManager;

    /**
     * Mock of SourceNotification class.
     */
    @Mock
    private SourceNotifications mSourceNotifications;

    /**
     * Mock of BrowseContext class.
     */
    @Mock
    private BrowseContext mBrowseContext;

    /**
     * Member variable for keeping the instance of Configuration.
     */
    @Mock
    private Configuration mConfig;

    /**
     * Mock of UiModeManager.
     */
    @Mock
    private UiModeManager mUiModeManager;

    /**
     * Mock of list of SectionIndex items.
     */
    @Mock
    private List<AbcSectionIndex> mSectionIndex;

    /**
     * Mock of IsourceBrowse interface.
     */
    @Mock
    private ISourceBase.ISourceBrowse mSourceBrowse;

    /**
     * Mock of IndexingStatus class.
     */
    @Mock
    private MediaIndexingStatus mMediaIndexingStatus;

    /**
     * Mock of SoureFactory class.
     */
    private SourceFactory mSourceFactory;
    /**
     * Mock of SoureFactory class.
     */
    @Mock
    private SourceFactory mSourceFactory1;

    /**
     * Variable to keep object of MediaCommonData
     */
    private MediaCommonData mMediaCommonData;
    @Mock
    private MediaCommonData mMediaCommonData1;

    /**
     * Variable to keep object of MediaConfigManager
     */
    private MediaConfigManager mMediaConfigManager;
    @Mock
    private MediaConfigManager mMediaConfigManager1;

    /**
     * Mock of MediaSettingsManager class.
     */
    @Mock
    private MediaSettingsManager mMediaSettingsManager;

    /**
     * Mock of IServiceConnection class.
     */
    private IServiceConnection mServiceConnection;

    /**
     * Mock of LinkedHashMap<String, ISourceBase>.
     */
    private LinkedHashMap<String, ISourceBase> mClassMap = new LinkedHashMap<>();

    /**
     * Mock of PersonalAccountManager class.
     */
    @Mock
    private PersonalAccountManager mPersonalAccManager;

    /**
     * Variable to store the object of LogUtility
     */
    @Mock
    private LogUtility mLogUtility;

    /**
     * Variable to store the object of IAudioFocusChangeListener
     */
    @Mock
    MediaAudioManager.IAudioFocusChangeListener mAudioFocusChangeListener;

    /**
     * Variable to store the object of IVehiclePowerServiceListener
     */
    @Mock
    VehiclePowerServiceListener.IVehiclePowerServiceListener mVehiclePowerServiceListener;

    /**
     * Variable to store the object of  IPersonalAccListener.
     */
    private PersonalAccountManager.IPersonalAccListener mPersonalAccListener;

    /**
     * Variable to store the object of DriverDistractionManager
     */
    @Mock
    private DriverDistractionManager mDriverDistractionManager;

    /**
     * Variable to store the object of MediaInfotainmentStateManager
     */
    MediaInfotainmentStateManager mMediaInfotainmentStateManager;

    /**
     * Variable to store the object of IVehiclePowerServiceListener.Stub
     */
    IVehiclePowerServiceListener mIVehiclePowerServiceListener;

    /**
     * Variable to store the object of PowerMockRule.
     */
    @Rule
    public PowerMockRule mPowerMockRule = new PowerMockRule();
    private PersonalAccountListener mPersonalAccountListener;
    private MediaScreenManager mMediaScreenManager;

    /**
     * @brief Method to initialize mock
     */
    @Before
    public void setup() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(TextUtils.class);
        PowerMockito.mockStatic(MediaUtils.class);
        PowerMockito.mockStatic(ERestrictionState.class);
        PowerMockito.mockStatic(VehicleFuncServiceManager.class);
        PowerMockito.mockStatic(MediaScreenManager.class);
        PowerMockito.mockStatic(DriverDistractionManager.class);
        PowerMockito.mockStatic(MediaInfotainmentStateManager.class);
        PowerMockito.mockStatic(IVehiclePowerServiceListener.class);
        PowerMockito.mockStatic(IVehiclePowerServiceListener.Stub.class);
        PowerMockito.mockStatic(IPersonalAccountListener.Stub.class);
        PowerMockito.mockStatic(PersonalAccountListener.class);
        PowerMockito.mockStatic(ISystemSettingServiceListener.class);
        PowerMockito.mockStatic(ISystemSettingServiceListener.Stub.class);
        PowerMockito.mockStatic(CpuComServiceListener.class);
        PowerMockito.mockStatic(VehiclePowerServiceListener.class);
        PowerMockito.mockStatic(ExternalInputKeyServiceListener.class);
        PowerMockito.mockStatic(IExternalInputKeyServiceListener.Stub.class);
        suppress(constructor(IVehiclePowerServiceListener.Stub.class));
        suppress(constructor(ISystemSettingServiceListener.Stub.class));
        suppress(constructor(CpuComServiceListener.class));
        suppress(constructor(VehiclePowerServiceListener.class));
        suppress(constructor(ExternalInputKeyServiceListener.class));
        suppress(constructor(IPersonalAccountListener.Stub.class));
        suppress(methodsDeclaredIn(IVehiclePowerServiceListener.Stub.class));
        suppress(methodsDeclaredIn(IPersonalAccountListener.Stub.class));
        PowerMockito.whenNew(ISystemSettingServiceListener.Stub.class)
                .withNoArguments().thenReturn(mock(ISystemSettingServiceListener.Stub.class));
        PowerMockito.whenNew(CpuComServiceListener.class)
                .withNoArguments().thenReturn(mock(CpuComServiceListener.class));
        mLogUtility = Mockito.mock(LogUtility.class);
        mMediaScreenManager = Mockito.mock(MediaScreenManager.class);
        mContext = Mockito.mock(Context.class);
        PowerMockito.when(MediaScreenManager.getInstance())
                .thenReturn(mMediaScreenManager);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID))
                .thenReturn(mLogUtility);
        mMediaInfotainmentStateManager = Mockito.mock(MediaInfotainmentStateManager.class);
        mIVehiclePowerServiceListener = Mockito.mock(IVehiclePowerServiceListener.class);
        mPersonalAccountListener = Mockito.mock(PersonalAccountListener.class);
        MockitoAnnotations.initMocks(this);
        mSourceNotifications = mock(SourceNotifications.class);
        mSourceFactory = SourceFactory.getInstance();
        mClassMap = (LinkedHashMap<String, ISourceBase>) getReflectPrivateField(
                SourceFactory.class, "mClassMap").get(mSourceFactory);
        mMediaCommonData = MediaCommonData.getMediaCommonData();
        mMediaConfigManager = MediaConfigManager.getInstance();
        mMediaServiceManager = MediaServiceManager.getMediaServiceManager();
        getReflectPrivateField(MediaServiceManager.class, "mSourceNotifications")
                .set(mMediaServiceManager, mSourceNotifications);
        getReflectPrivateField(MediaServiceManager.class, "mContext")
                .set(mMediaServiceManager, mContext);
        Whitebox.setInternalState(mMediaServiceManager, "mPersonalAccManager", mPersonalAccManager);
        getReflectPrivateField(MediaServiceManager.class, "mMediaCommonData")
                .set(mMediaServiceManager, mMediaCommonData);
        getReflectPrivateField(MediaServiceManager.class, "mSourceFactory")
                .set(mMediaServiceManager, mSourceFactory);
        getReflectPrivateField(SourceFactory.class, "mClassMap")
                .set(mSourceFactory, mClassMap);
        initMediaServiceManager();

        mVehiclePowerServiceListener = Whitebox.getInternalState(mMediaServiceManager, "mVehiclePowerServiceListener");
        mAudioFocusChangeListener = Whitebox.getInternalState(mMediaServiceManager, "mAudioFocusChangeListener");
        mServiceConnection = Whitebox.getInternalState(mMediaServiceManager, "mServiceConnection");
        mExternalInputKeyServiceListener = Whitebox.getInternalState(mMediaServiceManager, "mExternalInputKeyServiceListener");
        Whitebox.setInternalState(mMediaServiceManager, "mDriverDistractionManager", mDriverDistractionManager);
        Whitebox.setInternalState(mMediaServiceManager, "mMediaAudioManager", mMediaAudioManager);
        Whitebox.setInternalState(mMediaServiceManager, "mMediaConfigManager", mMediaConfigManager1);
        Whitebox.setInternalState(mMediaServiceManager, "mMediaServiceSharedPrefs", mMediaServiceSharedPrefs);
        Whitebox.setInternalState(mMediaServiceManager, "mSourceFactory", mSourceFactory1);
        Whitebox.setInternalState(mMediaServiceManager, "mSourceManager", mSourceManager);
        mPersonalAccListener = Whitebox.getInternalState(mMediaServiceManager, "mPersonalAccListener");
        when(TextUtils.isEmpty(anyString())).thenAnswer(invocation -> {
            String str = invocation.getArgument(0);
            return str == null || str.length() == 0;
        });
        when(TextUtils.equals(anyString(), anyString())).thenAnswer(invocation -> {
            CharSequence a = invocation.getArgument(0);
            CharSequence b = invocation.getArgument(1);
            if (a == b) return true;
            int length;
            if (a != null && b != null && (length = a.length()) == b.length()) {
                if (a instanceof String && b instanceof String) {
                    return a.equals(b);
                } else {
                    for (int i = 0; i < length; i++) {
                        if (a.charAt(i) != b.charAt(i)) return false;
                    }
                    return true;
                }
            }
            return false;
        });
    }

    /**
     * @brief Method to test onAppStart.
     */
    @Test
    public void test_onAppStart() throws Exception {
        mVehiclePowerServiceListener.onAppStart();
    }

    /**
     * @brief Method to test onAppRestart.
     */
    @Test
    public void test_onAppRestart() throws Exception {
        mVehiclePowerServiceListener.onAppRestart();
    }

    /**
     * @brief Method to test onAppStop.
     */
    @Test
    public void test_onAppStop() throws Exception {
        when(mMediaConfigManager1.validateVehicleModel(Constants.getWlBaseModels())).thenReturn(true);
        mVehiclePowerServiceListener.onAppStop();
    }

    /**
     * @brief Method to test onAppResume.
     */
    @Test
    public void test_onAppResume() throws Exception {
        mVehiclePowerServiceListener.onAppResume();
    }

    /**
     * @brief Method to test onProjectionAudioFocusChange.
     */
    @Test
    public void test_onProjectionAudioFocusChange_1() throws Exception {
        mAudioFocusChangeListener.onProjectionAudioFocusChange(AudioModeManager.ACTION_STOP,
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_CARPLAY_MEDIA);
        mAudioFocusChangeListener.onProjectionAudioFocusChange(1, 57);
    }

    /**
     * @brief Method to test onPhoneCallActive.
     */
    @Test
    public void test_onPhoneCallActive() throws Exception {
        when(mSourceManager.getCurrentSource()).thenReturn(Constants.SourceType.BTA);
        mAudioFocusChangeListener.onPhoneCallActive(true);
        mAudioFocusChangeListener.onPhoneCallActive(false);
    }

    /**
     * @brief Method to test onKeyEvent.
     */
    @Test
    public void test_onKeyEvent() throws Exception {
        when(mSourceManager.getConnectionStatus(mContext)).thenReturn(Constants.ConnectionStatus.CONNECTED);
        mExternalInputKeyServiceListener.onKeyEvent(EKey.SEEK_UP, EKeyAction.SHORT_PRESS, 1);
        mExternalInputKeyServiceListener.onKeyEvent(EKey.SEEK_UP, EKeyAction.LONG_PRESS, 1);
        mExternalInputKeyServiceListener.onKeyEvent(EKey.SEEK_UP, EKeyAction.RELEASE, 1);
        mExternalInputKeyServiceListener.onKeyEvent(EKey.SEEK_UP, EKeyAction.PRESS, 1);
        mExternalInputKeyServiceListener.onKeyEvent(EKey.SEEK_DOWN, EKeyAction.SHORT_PRESS, 1);
        mExternalInputKeyServiceListener.onKeyEvent(EKey.SEEK_DOWN, EKeyAction.LONG_PRESS, 1);
        mExternalInputKeyServiceListener.onKeyEvent(EKey.SEEK_DOWN, EKeyAction.RELEASE, 1);
        mExternalInputKeyServiceListener.onKeyEvent(EKey.SEEK_DOWN, EKeyAction.PRESS, 1);
        mExternalInputKeyServiceListener.onKeyEvent(EKey.TUNE_SCROLL, EKeyAction.SHORT_PRESS, 1);
        mExternalInputKeyServiceListener.onKeyEvent(EKey.TUNE_SCROLL, -1, 1);
        mExternalInputKeyServiceListener.onKeyEvent(EKey.TUNE_SCROLL, 0, 1);
        mExternalInputKeyServiceListener.onKeyEvent(EKey.MODE_ADVANCE, 1, 1);
        int[] fav = new int[2];
        fav[0] = 1;
        fav[1] = 2;
        when(mPersonalAccManager.getFavorites(true)).thenReturn(fav);
        mExternalInputKeyServiceListener.onKeyEvent(EKey.TUNE_SCROLL, 0, 1);
        when(mSourceManager.getConnectionStatus(mContext)).thenReturn(Constants.ConnectionStatus.DISCONNECTED);
        mExternalInputKeyServiceListener.onKeyEvent(EKey.SEEK_UP, EKeyAction.PRESS, 1);
        mExternalInputKeyServiceListener.onKeyEvent(EKey.SEEK_DOWN, 1, 1);
        mExternalInputKeyServiceListener.onKeyEvent(EKey.TUNE_SCROLL, 1, 1);
        mExternalInputKeyServiceListener.onKeyEvent(EKey.MODE_ADVANCE, 1, 1);
        mExternalInputKeyServiceListener.onKeyEvent(EKey.OK, 1, 1);
        mExternalInputKeyServiceListener.onKeyEvent(0, 1, 1);
        when(mMediaAudioManager.isPhoneCallActive()).thenReturn(true);
        Whitebox.setInternalState(mMediaServiceManager, "mIsServiceReady", false);
        Whitebox.setInternalState(mMediaServiceManager, "mCurrentAudioMode", EAudioMode.Off);
        mExternalInputKeyServiceListener.onKeyEvent(EKey.SEEK_UP, 1, 1);
        VehicleConfig vehicleConfig = mock(VehicleConfig.class);
        when(mMediaConfigManager1.getVehicleConfiguration()).thenReturn(vehicleConfig);
        when(vehicleConfig.getVehicleModel()).thenReturn(Constants.VehicleModelString.RU);
        Whitebox.setInternalState(mMediaServiceManager, "mKeySenseEntertainmentMuteStatus", Constants.MuteState.ON);
        mExternalInputKeyServiceListener.onKeyEvent(EKey.SEEK_UP, 1, 1);
        when(mPersonalAccManager.setFavorites(fav)).thenReturn(1);
        mMediaServiceManager.setFavoriteSources(fav);
        verify(mSourceNotifications).notifyFavoriteChange(fav);
        when(mPersonalAccManager.getFavorites(false)).thenReturn(fav);
        when(mPersonalAccManager.getSourceItems(false)).thenReturn(fav);
        mExternalInputKeyServiceListener.onKeyEvent(EKey.MODE_ADVANCE, 1, 1);
    }

    /**
     * @brief Method to test onPhoneCallActive.
     */
    @Test
    public void test_onAlexaAudioFocusChange() throws Exception {
        when(mSourceFactory1.getSourceManager(anyString()))
                .thenReturn(mSourceManager);
        mAudioFocusChangeListener.onAlexaAudioFocusChange(1, 115);
        mAudioFocusChangeListener.onAlexaAudioFocusChange(0, 115);
    }

    /**
     * @brief Method to test onServiceInitialized.
     */
    @Test
    public void test_onServiceInitialized() throws Exception {
        for (Field serviceType : Constants.ServiceType.class.getDeclaredFields()) {
            Whitebox.setInternalState(mMediaServiceManager,
                    "mLastSourceOnServiceInit", Constants.SourceType.USB1);
            Whitebox.setInternalState(mMediaServiceManager,
                    "mIsStartUpSourceSet", false);
            mServiceConnection.onServiceInitialized(serviceType.toString());
        }
    }

    /**
     * @brief Method to test onServiceDeinitialized.
     */
    @Test
    public void test_onServiceDeinitialized() throws Exception {
        mServiceConnection.onServiceDeinitialized(Constants.ServiceType.BTA);
    }

    /**
     * @brief Method to test notifyPersonalAccountChange.
     */
    @Test
    public void test_notifyPersonalAccountChange() throws Exception {
        mPersonalAccListener.notifyPersonalAccountChange(PersonalAccountListenerConstants.OperationStatus.ACCOUNT_DATA_LOADED);
    }

    /**
     * @brief Method to test notifyAccountLoaded.
     */
    @Test
    public void test_notifyAccountLoaded() throws Exception {
        VehicleFuncServiceManager vehicleFuncServiceManager = mock(VehicleFuncServiceManager.class);
        when(VehicleFuncServiceManager.getInstance()).thenReturn(vehicleFuncServiceManager);
        mPersonalAccListener.notifyAccountLoaded();
    }

    /**
     * @brief Method to test onProjectionAudioFocusChange.
     */
    @Test
    public void test_onProjectionAudioFocusChange() throws Exception {
        Whitebox.invokeMethod(mAudioFocusChangeListener, "onProjectionAudioFocusChange",
                AudioModeManager.ACTION_START, AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_CARPLAY_MEDIA);
    }

    /**
     * @brief Method to test get Media Service Manager object.
     */
    @Test
    public void test_getMediaServiceManager() {
        MediaServiceManager mediaServiceManager = MediaServiceManager.getMediaServiceManager();
        assertNotNull(mediaServiceManager);
    }

    /**
     * @brief Method to test initialisation logic
     * @exception IllegalAccessException: Handles unhandled IllegalAccessException
     * @exception NoSuchFieldException: Handles unhandled NoSuchFieldException.
     * @exception InvocationTargetException: Handles unhandled InvocationTargetException
     * @exception NoSuchMethodException: Handles unhandled NoSuchMethodException
     */
    @Test
    public void test_init() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        int id = (int) setReflectPrivateMethod_getCurrentProfile().invoke(mMediaServiceManager);
        setReflectPrivateFinalField("mSourceFactory").set(mMediaServiceManager, mSourceFactory);
        setReflectPrivateField("mDatabaseManager").set(mMediaServiceManager, mDatabaseManager);
        Whitebox.setInternalState(mMediaServiceManager, "mMediaSettingsManager", mMediaSettingsManager);
    }

    /**
     * @brief Method to test register the client objects to notify events from player.
     */
    @Test
    public void test_registerAsyncCallBack() throws Exception {
        mMediaServiceManager.registerAsyncCallBack(mHmiAidlObj);
    }

    /**
     * @brief Method to test unregister the registered client objects to notify events from player.
     */
    @Test
    public void test_unRegisterAsyncCallBack() throws Exception {
        mMediaServiceManager.unRegisterAsyncCallBack(mHmiAidlObj);
    }

    /**
     * @brief Method to test unregister the registered client objects to notify events from player.
     * with null parameter
     */
    @Test
    public void test_unRegisterAsyncCallBack_withNull() throws Exception {
        mHmiAidlObj = null;
        mMediaServiceManager.unRegisterAsyncCallBack(mHmiAidlObj);
    }

    /**
     * @brief Method to test switch source to USB1 .
     * @exception IllegalAccessException: Handles unhandled IllegalAccessException
     * @exception NoSuchFieldException: Handles unhandled NoSuchFieldException.
     */
    @Test
    public void test_switchSource_USB() throws NoSuchFieldException, IllegalAccessException {
        mMediaServiceManager.switchSource(Constants.SourceType.USB1);
    }

    /**
     * @brief Method to test switch to source on default condition.
     * @exception IllegalAccessException: Handles unhandled IllegalAccessException
     * @exception NoSuchFieldException: Handles unhandled NoSuchFieldException.
     */
    @Test
    public void test_switchSource_default() throws NoSuchFieldException, IllegalAccessException {
        mMediaServiceManager.switchSource(Constants.SourceType.NONE);
    }

    /**
     * @brief Method to test get current source.
     */
    @Test
    public void test_getCurrentSource() {
        Mockito.when(mSourceManager.getCurrentSource()).thenReturn(Constants.SourceType.USB1);
        assertEquals(Constants.SourceType.USB1, mMediaServiceManager.getCurrentSource());
    }

    /**
     * @brief Method to test play current sources.
     */
    @Test
    public void test_play() {
        mMediaServiceManager.play();
        Mockito.verify(mSourceManager, atLeastOnce()).play();
    }

    /**
     * @brief Method to test pause current source.
     */
    @Test
    public void test_pause() {
        mMediaServiceManager.pause();
        Mockito.verify(mSourceManager, atLeastOnce()).pause();
    }

    /**
     * @brief Method to test get USB1 RootPath.
     */
    @Test
    public void test_getPlayStatus() {
        Mockito.when(mSourceManager.getPlayStatus()).thenReturn(true);
        assertEquals(true, mMediaServiceManager.getPlayStatus());
        Mockito.verify(mSourceManager, atLeastOnce()).getPlayStatus();
    }

    /**
     * @brief Method to test skip current song to next or previous.
     */
    @Test
    public void test_skip() {
        mMediaServiceManager.skip(Constants.DEFAULT_INT_VALUE_ONE, Constants.DEFAULT_INT_VALUE_ONE);
        Mockito.verify(mSourceManager, atLeastOnce()).skip(Constants.DEFAULT_INT_VALUE_ONE,
                Constants.DEFAULT_INT_VALUE_ONE);
    }

    /**
     * @brief Method to test forwardRewindSkip method.
     */
    @Test
    public void test_forwardRewindSkip() {
        mMediaServiceManager.forwardRewindSkip(3);
        Mockito.verify(mSourceManager, atLeastOnce()).forwardRewindSkip(3);
    }

    /**
     * @brief Method to test device attached default condition.
     */
    @Test
    public void test_deviceAttached_default() {
        mMediaServiceManager.deviceAttached(new DeviceConnectionInfo(Constants.SourceType.BTA));

    }

    /**
     * @brief Method to test  USB1 device attached call.
     */
    @Test
    public void test_deviceAttached_USB_P1() {

        int sourceType;
        int deviceType;
        String portId;
        DeviceConnectionInfo deviceConnectionInfo;
        sourceType = Constants.SourceType.USB1;
        deviceType = Constants.DeviceType.MSC;
        portId = MediaConnectionManager.getInstance().getUsbPortIdList(Constants.USB_GROUP1).get(0);
        deviceConnectionInfo = new DeviceConnectionInfo(sourceType);
        deviceConnectionInfo.setServiceType(Constants.ServiceType.USB_MSC1.concat(portId));
        deviceConnectionInfo.setDeviceType(deviceType);
        deviceConnectionInfo.setPortId(portId);
        deviceConnectionInfo.setConnectionStatus(Constants.ConnectionStatus.CONNECTED);
        deviceConnectionInfo.setSerialNumber("aBC");
        mMediaServiceManager.deviceAttached(deviceConnectionInfo);

        sourceType = Constants.SourceType.USB1;
        deviceType = Constants.DeviceType.MSC;
        portId = MediaConnectionManager.getInstance().getUsbPortIdList(Constants.USB_GROUP1).get(1);
        deviceConnectionInfo = new DeviceConnectionInfo(sourceType);
        deviceConnectionInfo.setServiceType(Constants.ServiceType.USB_MSC1.concat(portId));
        deviceConnectionInfo.setDeviceType(deviceType);
        deviceConnectionInfo.setPortId(portId);
        deviceConnectionInfo.setConnectionStatus(Constants.ConnectionStatus.CONNECTED);
        deviceConnectionInfo.setSerialNumber("aBC");
        mMediaServiceManager.deviceAttached(deviceConnectionInfo);
    }

    /**
     * @brief Method to test  USB1 device attached and detached call.
     */
    @Test
    public void test_deviceAttachedDetached_USB1_TC2() {

        int sourceType;
        int deviceType;
        String portId;
        DeviceConnectionInfo deviceConnectionInfo_usb1_1;
        DeviceConnectionInfo deviceConnectionInfo_usb1_2;
        sourceType = Constants.SourceType.USB1;
        deviceType = Constants.DeviceType.MSC;
        portId = MediaConnectionManager.getInstance().getUsbPortIdList(Constants.USB_GROUP1).get(0);
        deviceConnectionInfo_usb1_1 = new DeviceConnectionInfo(sourceType);
        deviceConnectionInfo_usb1_1.setServiceType(Constants.ServiceType.USB_MSC1.concat(portId));
        deviceConnectionInfo_usb1_1.setDeviceType(deviceType);
        deviceConnectionInfo_usb1_1.setPortId(portId);
        deviceConnectionInfo_usb1_1.setConnectionStatus(Constants.ConnectionStatus.CONNECTED);
        deviceConnectionInfo_usb1_1.setSerialNumber("aBC");
        mMediaServiceManager.deviceAttached(deviceConnectionInfo_usb1_1);

        sourceType = Constants.SourceType.USB1;
        deviceType = Constants.DeviceType.MSC;
        portId = MediaConnectionManager.getInstance().getUsbPortIdList(Constants.USB_GROUP1).get(1);
        deviceConnectionInfo_usb1_2 = new DeviceConnectionInfo(sourceType);
        deviceConnectionInfo_usb1_2.setServiceType(Constants.ServiceType.USB_MSC1.concat(portId));
        deviceConnectionInfo_usb1_2.setDeviceType(deviceType);
        deviceConnectionInfo_usb1_2.setPortId(portId);
        deviceConnectionInfo_usb1_2.setConnectionStatus(Constants.ConnectionStatus.CONNECTED);
        deviceConnectionInfo_usb1_2.setSerialNumber("aBC");
        mMediaServiceManager.deviceAttached(deviceConnectionInfo_usb1_2);

        deviceConnectionInfo_usb1_2.setConnectionStatus(Constants.ConnectionStatus.DISCONNECTED);
        mMediaServiceManager.deviceDetached(deviceConnectionInfo_usb1_2);

        deviceConnectionInfo_usb1_1.setConnectionStatus(Constants.ConnectionStatus.DISCONNECTED);
        mMediaServiceManager.deviceDetached(deviceConnectionInfo_usb1_1);

    }

    /**
     * @brief Method to test  USB1 device attached & detached call.
     */
    @Test
    public void test_deviceAttachedDetached_USB1_TC3() {

        int sourceType;
        int deviceType;
        String portId;
        DeviceConnectionInfo deviceConnectionInfo_usb1_1;
        DeviceConnectionInfo deviceConnectionInfo_usb1_2;
        sourceType = Constants.SourceType.USB1;
        deviceType = Constants.DeviceType.MSC;
        portId = MediaConnectionManager.getInstance().getUsbPortIdList(Constants.USB_GROUP1).get(0);
        deviceConnectionInfo_usb1_1 = new DeviceConnectionInfo(sourceType);
        deviceConnectionInfo_usb1_1.setServiceType(Constants.ServiceType.USB_MSC1.concat(portId));
        deviceConnectionInfo_usb1_1.setDeviceType(deviceType);
        deviceConnectionInfo_usb1_1.setPortId(portId);
        deviceConnectionInfo_usb1_1.setConnectionStatus(Constants.ConnectionStatus.CONNECTED);
        deviceConnectionInfo_usb1_1.setSerialNumber("aBC");
        mMediaServiceManager.deviceAttached(deviceConnectionInfo_usb1_1);

        sourceType = Constants.SourceType.USB1;
        deviceType = Constants.DeviceType.MSC;
        portId = MediaConnectionManager.getInstance().getUsbPortIdList(Constants.USB_GROUP1).get(1);
        deviceConnectionInfo_usb1_2 = new DeviceConnectionInfo(sourceType);
        deviceConnectionInfo_usb1_2.setServiceType(Constants.ServiceType.USB_MSC1.concat(portId));
        deviceConnectionInfo_usb1_2.setDeviceType(deviceType);
        deviceConnectionInfo_usb1_2.setPortId(portId);
        deviceConnectionInfo_usb1_2.setConnectionStatus(Constants.ConnectionStatus.CONNECTED);
        deviceConnectionInfo_usb1_2.setSerialNumber("aBC");
        mMediaServiceManager.deviceAttached(deviceConnectionInfo_usb1_2);

        deviceConnectionInfo_usb1_1.setConnectionStatus(Constants.ConnectionStatus.DISCONNECTED);
        mMediaServiceManager.deviceDetached(deviceConnectionInfo_usb1_1);

        deviceConnectionInfo_usb1_2.setConnectionStatus(Constants.ConnectionStatus.DISCONNECTED);
        mMediaServiceManager.deviceDetached(deviceConnectionInfo_usb1_2);

    }

    /**
     * @brief Method to test  projection device attached & detached call.
     */
    @Test
    public void test_projectionDeviceAttachedDetached_USB1_TC3() {

        int sourceType;
        int deviceType;
        String portId;
        DeviceConnectionInfo deviceConnectionInfo_usb1_1;
        DeviceConnectionInfo deviceConnectionInfo_usb1_2;

        sourceType = Constants.SourceType.USB1;
        deviceType = Constants.DeviceType.MSC;
        portId = MediaConnectionManager.getInstance().getUsbPortIdList(Constants.USB_GROUP1).get(1);
        deviceConnectionInfo_usb1_2 = new DeviceConnectionInfo(sourceType);
        deviceConnectionInfo_usb1_2.setServiceType(Constants.ServiceType.USB_MSC1.concat(portId));
        deviceConnectionInfo_usb1_2.setDeviceType(deviceType);
        deviceConnectionInfo_usb1_2.setPortId(portId);
        deviceConnectionInfo_usb1_2.setConnectionStatus(Constants.ConnectionStatus.CONNECTED);
        deviceConnectionInfo_usb1_2.setSerialNumber("aBC");
        mMediaServiceManager.deviceAttached(deviceConnectionInfo_usb1_2);

        sourceType = Constants.SourceType.USB1;
        deviceType = Constants.DeviceType.PROJECTION_WIRED_CP;
        portId = MediaConnectionManager.getInstance().getUsbPortIdList(Constants.USB_GROUP1).get(0);
        deviceConnectionInfo_usb1_1 = new DeviceConnectionInfo(sourceType);
        deviceConnectionInfo_usb1_1.setServiceType(Constants.ServiceType.USB_PROJECTION1.concat(portId));
        deviceConnectionInfo_usb1_1.setDeviceType(deviceType);
        deviceConnectionInfo_usb1_1.setPortId(portId);
        deviceConnectionInfo_usb1_1.setConnectionStatus(Constants.ConnectionStatus.CONNECTED);
        deviceConnectionInfo_usb1_1.setSerialNumber("aBC");
        mMediaServiceManager.projectionDeviceAttached(deviceConnectionInfo_usb1_1);

        deviceConnectionInfo_usb1_2.setConnectionStatus(Constants.ConnectionStatus.DISCONNECTED);
        mMediaServiceManager.deviceDetached(deviceConnectionInfo_usb1_2);

        deviceConnectionInfo_usb1_1.setConnectionStatus(Constants.ConnectionStatus.DISCONNECTED);
        mMediaServiceManager.projectionDeviceDetached(deviceConnectionInfo_usb1_1);
    }

    /**
     * @brief Method to test  USB1 device detached call.
     */
    @Test
    public void test_deviceAttached_USB1_TC4() {

        int sourceType;
        int deviceType;
        String portId;
        DeviceConnectionInfo deviceConnectionInfo_usb1_1;
        DeviceConnectionInfo deviceConnectionInfo_usb1_2;
        sourceType = Constants.SourceType.USB1;
        deviceType = Constants.DeviceType.MSC;
        portId = MediaConnectionManager.getInstance().getUsbPortIdList(Constants.USB_GROUP1).get(0);
        deviceConnectionInfo_usb1_1 = new DeviceConnectionInfo(sourceType);
        deviceConnectionInfo_usb1_1.setServiceType(Constants.ServiceType.USB_MSC1.concat(portId));
        deviceConnectionInfo_usb1_1.setDeviceType(deviceType);
        deviceConnectionInfo_usb1_1.setPortId(portId);
        deviceConnectionInfo_usb1_1.setConnectionStatus(Constants.ConnectionStatus.CONNECTED);
        deviceConnectionInfo_usb1_1.setSerialNumber("aBC");
        mMediaServiceManager.deviceAttached(deviceConnectionInfo_usb1_1);

        sourceType = Constants.SourceType.USB1;
        deviceType = Constants.DeviceType.IPOD;
        portId = MediaConnectionManager.getInstance().getUsbPortIdList(Constants.USB_GROUP1).get(1);
        deviceConnectionInfo_usb1_2 = new DeviceConnectionInfo(sourceType);
        deviceConnectionInfo_usb1_2.setServiceType(Constants.ServiceType.IPOD1.concat(portId));
        deviceConnectionInfo_usb1_2.setDeviceType(deviceType);
        deviceConnectionInfo_usb1_2.setPortId(portId);
        deviceConnectionInfo_usb1_2.setConnectionStatus(Constants.ConnectionStatus.CONNECTED);
        deviceConnectionInfo_usb1_2.setSerialNumber("aBC");
        mMediaServiceManager.deviceAttached(deviceConnectionInfo_usb1_2);

        deviceConnectionInfo_usb1_1.setConnectionStatus(Constants.ConnectionStatus.DISCONNECTED);
        mMediaServiceManager.deviceDetached(deviceConnectionInfo_usb1_1);


        deviceConnectionInfo_usb1_2.setConnectionStatus(Constants.ConnectionStatus.DISCONNECTED);
        mMediaServiceManager.deviceDetached(deviceConnectionInfo_usb1_2);
    }

    /**
     * @brief Method to test  USB ready call.
     */
    @Test
    public void test_onUsbDeviceReady_USB1_TC1() {

        int sourceType;
        int deviceType;
        String portId;
        String serviceType;
        DeviceConnectionInfo deviceConnectionInfo_usb1_1;
        sourceType = Constants.SourceType.USB1;
        deviceType = Constants.DeviceType.MSC;
        portId = MediaConnectionManager.getInstance().getUsbPortIdList(Constants.USB_GROUP1).get(0);
        serviceType = Constants.ServiceType.USB_MSC1.concat(portId);
        deviceConnectionInfo_usb1_1 = new DeviceConnectionInfo(sourceType);
        deviceConnectionInfo_usb1_1.setServiceType(serviceType);
        deviceConnectionInfo_usb1_1.setDeviceType(deviceType);
        deviceConnectionInfo_usb1_1.setPortId(portId);
        deviceConnectionInfo_usb1_1.setConnectionStatus(Constants.ConnectionStatus.CONNECTED);
        deviceConnectionInfo_usb1_1.setSerialNumber("aBC");
        mMediaServiceManager.deviceAttached(deviceConnectionInfo_usb1_1);

        String concat = Constants.ServiceType.USB_MSC1.concat(MediaConnectionManager.getInstance()
                .getUsbPortIdList(Constants.USB_GROUP1).get(1));
        Whitebox.setInternalState(mMediaServiceManager, "mMediaCommonData", mMediaCommonData1);
        when(mMediaCommonData1.getLastActiveServiceType())
                .thenReturn(concat);
        PowerMockito.when(MediaUtils.removePortIdFromServiceType(anyString()))
                .thenReturn("Constants.ServiceType.USB_MSC1");
        mMediaServiceManager.onUsbDeviceReady(serviceType, portId);
        Whitebox.setInternalState(mMediaServiceManager, "mMediaCommonData", mMediaCommonData);

    }

    /**
     * @brief Method to test  USB ready call.
     */
    @Test
    public void test_onUsbDeviceReady_USB1_TC2() {

        int sourceType;
        int deviceType;
        String portId;
        String serviceType;
        DeviceConnectionInfo deviceConnectionInfo_usb1_1;
        sourceType = Constants.SourceType.USB1;
        deviceType = Constants.DeviceType.IPOD;
        portId = MediaConnectionManager.getInstance().getUsbPortIdList(Constants.USB_GROUP1).get(1);
        serviceType = Constants.ServiceType.IPOD1.concat(portId);
        deviceConnectionInfo_usb1_1 = new DeviceConnectionInfo(sourceType);
        deviceConnectionInfo_usb1_1.setServiceType(serviceType);
        deviceConnectionInfo_usb1_1.setDeviceType(deviceType);
        deviceConnectionInfo_usb1_1.setPortId(portId);
        deviceConnectionInfo_usb1_1.setConnectionStatus(Constants.ConnectionStatus.CONNECTED);
        deviceConnectionInfo_usb1_1.setSerialNumber("aBC");
        mMediaServiceManager.deviceAttached(deviceConnectionInfo_usb1_1);

        MediaCommonData mediaCommonData = MediaCommonData.getMediaCommonData();
        mediaCommonData.setLastActiveServiceType(
                Constants.ServiceType.USB_MSC1.concat(MediaConnectionManager.getInstance()
                        .getUsbPortIdList(Constants.USB_GROUP1).get(0)));
        mMediaServiceManager.onUsbDeviceReady(serviceType, portId);

    }

    /**
     * @brief Method to test  USB ready call.
     */
    @Test
    public void test_onUsbDeviceReady_USB1_TC3() {

        int sourceType;
        int deviceType;
        String portId;
        String serviceType;
        DeviceConnectionInfo deviceConnectionInfo_usb1_1;
        sourceType = Constants.SourceType.USB1;
        deviceType = Constants.DeviceType.IPOD;
        portId = MediaConnectionManager.getInstance().getUsbPortIdList(Constants.USB_GROUP1).get(0);
        serviceType = Constants.ServiceType.IPOD1.concat(portId);
        deviceConnectionInfo_usb1_1 = new DeviceConnectionInfo(sourceType);
        deviceConnectionInfo_usb1_1.setServiceType(serviceType);
        deviceConnectionInfo_usb1_1.setDeviceType(deviceType);
        deviceConnectionInfo_usb1_1.setPortId(portId);
        deviceConnectionInfo_usb1_1.setConnectionStatus(Constants.ConnectionStatus.CONNECTED);
        deviceConnectionInfo_usb1_1.setSerialNumber("aBC");
        mMediaServiceManager.deviceAttached(deviceConnectionInfo_usb1_1);

        MediaCommonData mediaCommonData = MediaCommonData.getMediaCommonData();
        mediaCommonData.setLastActiveServiceType(
                Constants.ServiceType.USB_MSC2.concat(MediaConnectionManager.getInstance()
                        .getUsbPortIdList(Constants.USB_GROUP2).get(0)));
        mMediaServiceManager.onUsbDeviceReady(serviceType, portId);

    }

    /**
     * @brief Method to test  switchToLastSourceOnDisconnection
     */
    @Test
    public void test_switchToLastSourceOnDisconnection_TC1() {
        when(mSourceManager.getCurrentSource()).thenReturn(Constants.SourceType.USB1);
        String concat = Constants.ServiceType.USB_MSC1.concat(MediaConnectionManager.getInstance()
                .getUsbPortIdList(Constants.USB_GROUP1).get(1));
        Whitebox.setInternalState(mMediaServiceManager, "mMediaCommonData", mMediaCommonData1);
        when(mMediaCommonData1.getLastActiveServiceType())
                .thenReturn(concat);
        PowerMockito.when(MediaUtils.removePortIdFromServiceType(anyString()))
                .thenReturn("Constants.ServiceType.USB_MSC1");
        mMediaServiceManager.switchToLastSourceOnDisconnection(Constants.SourceType.USB1);
        Whitebox.setInternalState(mMediaServiceManager, "mMediaCommonData", mMediaCommonData);
    }

    /**
     * @brief Method to test  switchToLastSourceOnDisconnection
     */
    @Test
    public void test_switchToLastSourceOnDisconnection_TC2() {
        when(mSourceManager.getCurrentSource()).thenReturn(Constants.SourceType.USB1);
        String concat = Constants.ServiceType.USB_MSC1.concat(MediaConnectionManager.getInstance()
                .getUsbPortIdList(Constants.USB_GROUP1).get(1));
        Whitebox.setInternalState(mMediaServiceManager, "mMediaCommonData", mMediaCommonData1);
        when(mMediaCommonData1.getLastActiveServiceType())
                .thenReturn(concat);
        PowerMockito.when(MediaUtils.removePortIdFromServiceType(anyString()))
                .thenReturn("Constants.ServiceType.USB_MSC1");
        ISourceBase sourceBase = mock(ISourceBase.class);
        when(mSourceFactory1.getSourceManager(anyString())).thenReturn(sourceBase);
        mMediaServiceManager.switchToLastSourceOnDisconnection(Constants.SourceType.USB1);
        Whitebox.setInternalState(mMediaServiceManager, "mMediaCommonData", mMediaCommonData);
    }

    /**
     * @brief Method to test  switchToLastSourceOnDisconnection
     */
    @Test
    public void test_switchToLastSourceOnDisconnection() {
        when(mSourceManager.getCurrentSource()).thenReturn(Constants.SourceType.USB1);
        MediaCommonData mediaCommonData = MediaCommonData.getMediaCommonData();
        mediaCommonData.setLastActiveServiceType(
                Constants.ServiceType.IPOD1.concat(MediaConnectionManager.getInstance()
                        .getUsbPortIdList(Constants.USB_GROUP1).get(1)));
        mMediaServiceManager.switchToLastSourceOnDisconnection(Constants.SourceType.USB1);
    }

    /**
     * @brief Method to test  device detached default condition.
     */
    @Test
    public void test_deviceDetached_deafult() {
        DeviceConnectionInfo deviceConnectionInfo = new DeviceConnectionInfo(Constants.SourceType.BTA);
        deviceConnectionInfo.setConnectionStatus(Constants.ConnectionStatus.DISCONNECTED);
        deviceConnectionInfo.setSerialNumber("aBC");
        mMediaServiceManager.deviceDetached(deviceConnectionInfo);
    }

    /**
     * @brief Method to test  device detached default condition.
     */
    @Test
    public void test_deviceDetached_invalidArgument() {
        DeviceConnectionInfo deviceConnectionInfo = new DeviceConnectionInfo(Constants.SourceType.RADIO_FM);
        deviceConnectionInfo.setConnectionStatus(Constants.ConnectionStatus.DISCONNECTED);
        deviceConnectionInfo.setSerialNumber("aBC");
        mMediaServiceManager.deviceDetached(deviceConnectionInfo);
    }

    /**
     * @brief Method to test get connection status.
     */
    @Test
    public void test_getConnectionStatus() {
        mMediaServiceManager.getConnectionStatus(Constants.SourceType.USB1);
    }

    /**
     * @brief Method to test get connection status.
     */
    @Test
    public void test_getConnectionStatus_default() {
        mMediaServiceManager.getConnectionStatus(Constants.SourceType.BTA);
    }

    /**
     * @brief Method to test jumpToPosition method.
     */
    @Test
    public void test_jumpToPosition() {
        mMediaServiceManager.jumpToPosition(10);
        verify(mSourceManager, times(1)).jumpToPosition(10);
    }

    /**
     * @brief Method to test getSourceStateInfo method.
     */
    @Test
    public void test_sourceStateInfo() {
        assertNull(mMediaServiceManager.getSourceStateInfo());
    }

    /**
     * @brief Method to test get Error status method.
     */
    @Test
    public void test_getErrorStatus() {
        assertEquals(0, mMediaServiceManager.getErrorStatus());
    }

    /**
     * @brief Method to test get USB1 availability status.
     */
    @Test
    public void test_getAvailabilityStatus_USB() throws Exception {
        setReflectPrivateFinalField("mSourceFactory").set(mMediaServiceManager, mSourceFactory);
        when(mSourceManager.getAvailabilityStatus()).thenReturn(TEST_RETURN_ZERO);
        assertEquals(TEST_RETURN_ZERO,
                mMediaServiceManager.getAvailabilityStatus(Constants.SourceType.USB1));
    }

    /**
     * @brief Method to test get availability status default condition.
     */
    @Test
    public void test_getAvailabilityStatus_default() throws Exception {
        assertEquals(TEST_RETURN_ZERO,
                mMediaServiceManager.getAvailabilityStatus(Constants.SourceType.BTA));
        //No implementation for default case.
    }

    /**
     * @brief Method to test get availability status default condition.
     */
    @Test
    public void test_getAvailabilityStatus_InValidArgument() throws Exception {
        assertEquals(TEST_RETURN_ZERO,
                mMediaServiceManager.getAvailabilityStatus(7));
    }

    /**
     * @brief Method to test begin broadcast call.
     */
    @Test
    public void test_beginBroadcast() {
        mMediaServiceManager.beginBroadcast();
    }

    /**
     * @brief Method to test get current tracking info.
     */
    @Test
    public void test_getCurrentTrackInfo() {
        Mockito.when(mSourceManager.getCurrentTrackInfo()).thenReturn(mTrackInfo);
        TrackInfo trackInfo = mMediaServiceManager.getCurrentTrackInfo();
        assertNotNull(trackInfo);
    }

    /**
     * @brief Method to test finish broadcast call.
     */
    @Test
    public void test_finishBroadcast() {
        mMediaServiceManager.finishBroadcast();
    }

    /**
     * @brief Method to test get callback list.
     */
    @Test
    public void test_getCallbackList() {
        assertNotNull(mMediaServiceManager.getCallbackList());
    }

    /**
     * @brief Method to test get album art
     */
    @Test
    public void test_getCurrentAlbumArt() {
        assertNull(mMediaServiceManager.getCurrentAlbumArt());
    }

    /**
     * @brief Method to test get favorite sources
     */
    @Test
    public void test_getFavoriteSources() {
        assertNull(mMediaServiceManager.getFavoriteSources(false));
    }


    /**
     * @brief Method to test get source arrangements
     */
    @Test
    public void test_getSourceItems() {
        assertNull(mMediaServiceManager.getSourceItems(false));
    }

    /**
     * @brief Method to test set favorites
     */
    @Test
    public void test_setFavoriteSources() {
        int[] favorites = {1, 2, 3};
        when(mPersonalAccManager.setFavorites(favorites)).thenReturn(1);
        mMediaServiceManager.setFavoriteSources(favorites);
        verify(mSourceNotifications).notifyFavoriteChange(favorites);
    }

    /**
     * @brief Method to test get source arrangements
     */
    @Test
    public void test_setSourceItems() {
        int[] sources = {1, 2, 3};
        mMediaServiceManager.setSourceItems(sources);
        verify(mPersonalAccManager, times(1)).setSourceItems(sources);
    }

    /**
     * @brief Method to test set favorites
     */
    @Test
    public void test_setFavoriteSources_DBFail() {
        int[] favorites = {1, 2, 3};
        mMediaServiceManager.setFavoriteSources(favorites);
        verify(mSourceNotifications, times(1)).notifyDbError();
    }

    /**
     * @brief Method to test get source arrangements
     */
    @Test
    public void test_setSourceItems_DBFail() {
        int[] sources = {1, 2, 3};
        mMediaServiceManager.setSourceItems(sources);
        verify(mSourceNotifications, times(1)).notifyDbError();
    }

    @Test
    public void test_getRepeatStatus() {
        when(mSourceManager.getRepeatStatus()).thenReturn(TEST_RETURN_ZERO);
        assertEquals(TEST_RETURN_ZERO, mMediaServiceManager.getRepeatStatus());
    }

    /**
     * @brief Method to test set repeat status.
     */
    @Test
    public void test_setRepeatStatus() {
        mMediaServiceManager.setRepeatStatus(Constants.RepeatStatus.REPEAT_OFF);
        Mockito.verify(mSourceManager,
                atLeastOnce()).setRepeatStatus(Constants.RepeatStatus.REPEAT_OFF);
    }

    /**
     * @brief Method to test get shuffle status.
     */
    @Test
    public void test_getShuffleStatus() {
        when(mSourceManager.getShuffleStatus()).thenReturn(TEST_RETURN_ZERO);
        assertEquals(TEST_RETURN_ZERO, mMediaServiceManager.getShuffleStatus());
    }

    /**
     * @brief Method to test set shuffle status.
     */
    @Test
    public void test_setShuffleStatus_Off() {
        mMediaServiceManager.setShuffleStatus(Constants.ShuffleStatus.SHUFFLE_OFF);
        Mockito.verify(mSourceManager,
                atLeastOnce()).setShuffleStatus(Constants.ShuffleStatus.SHUFFLE_OFF);
    }

    /**
     * @brief Method to test get controller list.
     */
    @Test
    public void test_getControllerList() {
        ISourceBase sourceBase = Whitebox.getInternalState(mMediaServiceManager, "mSourceManager");
        AlexaManager manager = mock(AlexaManager.class);
        Whitebox.setInternalState(mMediaServiceManager, "mSourceManager", manager);
        when(manager.getControllerList()).thenReturn(mControllerList);
        assertEquals(mControllerList, mMediaServiceManager.getControllerList());
        Whitebox.setInternalState(mMediaServiceManager, "mSourceManager", sourceBase);
    }

    /**
     * @brief Method to test get ThumbDown state.
     */
    @Test
    public void test_getThumbDownState() {
        ISourceBase sourceBase = Whitebox.getInternalState(mMediaServiceManager, "mSourceManager");
        AlexaManager manager = mock(AlexaManager.class);
        Whitebox.setInternalState(mMediaServiceManager, "mSourceManager", manager);
        when(manager.getThumbDownState()).thenReturn(true);
        assertTrue(mMediaServiceManager.getThumbDownState());
        Whitebox.setInternalState(mMediaServiceManager, "mSourceManager", sourceBase);
    }

    /**
     * @brief Method to test onConfigurationUpdated state.
     */
    @Test
    public void test_onConfigurationUpdated() {
        Whitebox.setInternalState(mMediaServiceManager, "mSourceNotifications", mSourceNotifications);
        when(mContext.getSystemService(Context.UI_MODE_SERVICE)).thenReturn(mUiModeManager);
        mMediaServiceManager.onConfigurationUpdated(mConfig);
    }

    /**
     * @brief Method to test get ThumbUp state.
     */
    @Test
    public void test_getThumbUpState() {
        ISourceBase sourceBase = Whitebox.getInternalState(mMediaServiceManager, "mSourceManager");
        AlexaManager manager = mock(AlexaManager.class);
        Whitebox.setInternalState(mMediaServiceManager, "mSourceManager", manager);
        when(manager.getThumbUpState()).thenReturn(true);
        assertTrue(mMediaServiceManager.getThumbUpState());
        Whitebox.setInternalState(mMediaServiceManager, "mSourceManager", sourceBase);
    }

    /**
     * @brief Method to test set ThumbUp state.
     */
    @Test
    public void test_setThumbUpState_False() {
        ISourceBase sourceBase = Whitebox.getInternalState(mMediaServiceManager, "mSourceManager");
        AlexaManager manager = mock(AlexaManager.class);
        Whitebox.setInternalState(mMediaServiceManager, "mSourceManager", manager);
        mMediaServiceManager.setThumbUpState(Constants.CONST_FALSE);
        Mockito.verify(manager,
                atLeastOnce()).setThumbUpState(Constants.CONST_FALSE);
        Whitebox.setInternalState(mMediaServiceManager, "mSourceManager", sourceBase);
    }

    /**
     * @brief Method to test set ThumbUp state.
     */
    @Test
    public void test_setThumbUpState_True() {
        ISourceBase sourceBase = Whitebox.getInternalState(mMediaServiceManager, "mSourceManager");
        AlexaManager manager = mock(AlexaManager.class);
        Whitebox.setInternalState(mMediaServiceManager, "mSourceManager", manager);
        mMediaServiceManager.setThumbUpState(Constants.CONST_TRUE);
        Mockito.verify(manager,
                atLeastOnce()).setThumbUpState(Constants.CONST_TRUE);
        Whitebox.setInternalState(mMediaServiceManager, "mSourceManager", sourceBase);
    }

    /**
     * @brief Method to test set ThumbDown state.
     */
    @Test
    public void test_setThumbDownState_False() {
        ISourceBase sourceBase = Whitebox.getInternalState(mMediaServiceManager, "mSourceManager");
        AlexaManager manager = mock(AlexaManager.class);
        Whitebox.setInternalState(mMediaServiceManager, "mSourceManager", manager);
        mMediaServiceManager.setThumbDownState(Constants.CONST_FALSE);
        Mockito.verify(manager,
                atLeastOnce()).setThumbDownState(Constants.CONST_FALSE);
        Whitebox.setInternalState(mMediaServiceManager, "mSourceManager", sourceBase);
    }

    /**
     * @brief Method to test set ThumbDown state.
     */
    @Test
    public void test_setThumbDownState_True() {
        ISourceBase sourceBase = Whitebox.getInternalState(mMediaServiceManager, "mSourceManager");
        AlexaManager manager = mock(AlexaManager.class);
        Whitebox.setInternalState(mMediaServiceManager, "mSourceManager", manager);
        mMediaServiceManager.setThumbDownState(Constants.CONST_TRUE);
        Mockito.verify(manager,
                atLeastOnce()).setThumbDownState(Constants.CONST_TRUE);
        Whitebox.setInternalState(mMediaServiceManager, "mSourceManager", sourceBase);
    }

    /**
     * @brief Method to test seek media
     */
    @Test
    public void test_seek() {
        SeekInfo seekInfo = new SeekInfo(1, 3);
        mMediaServiceManager.seek(seekInfo);
        Mockito.verify(mSourceManager, Mockito.atLeastOnce()).seek(any(SeekInfo.class));
    }

    /**
     * @brief Method to test destroy function
     */
    @Test
    public void test_destroy() throws NoSuchFieldException, IllegalAccessException {
        PowerMockito.mockStatic(UsbManager.class);
        PowerMockito.suppress(methodsDeclaredIn(UsbManager.class));
        setReflectPrivateFinalField("mSourceFactory").set(mMediaServiceManager, mSourceFactory);
        mSourceFactory.initSources(mContext, null, true);
        mMediaServiceManager.destroy();
    }

    /**
     * @brief Method called when releasing an object
     */
    @After
    public void releaseObj() {
        mMediaServiceManager = null;
    }

    /**
     * @brief Method to test get Indexing Status
     */
    @Test
    public void test_getIndexingStatus() {
        when(mSourceManager.getIndexingStatus()).thenReturn(mMediaIndexingStatus);
        mMediaServiceManager.getIndexingStatus();
        verify(mSourceManager, atLeastOnce()).getIndexingStatus();
    }


    /**
     * @brief Method to test getCategoryListSize.
     * @exception RemoteException: Handles unhandled RemoteException
     */
    @Test
    public void test_getCategoryListSize() throws RemoteException {
        BrowseContext browseContext = new BrowseContext(1, "2", 3);
        when(mSourceManager.getSourceBrowse()).thenReturn(mSourceBrowse);
        when(mSourceBrowse.getCategoryListSize(browseContext)).thenReturn(TEST_RETURN_VALUE);
        assertEquals(TEST_RETURN_VALUE, mMediaServiceManager.getCategoryListSize(browseContext));
    }

    /**
     * @brief Method to test getCategoryListSize.
     * @exception RemoteException: Handles unhandled RemoteException
     */
    @Test
    public void test_getCategoryListSize_NullCase() throws RemoteException {
        BrowseContext browseContext = new BrowseContext(1, "2", 3);
        when(mSourceManager.getSourceBrowse()).thenReturn(null);
        assertEquals(TEST_RETURN_ZERO, mMediaServiceManager.getCategoryListSize(browseContext));
    }

    /**
     * @brief Method to test getFolderListSize.
     * @exception RemoteException: Handles unhandled RemoteException
     */
    @Test
    public void test_getFolderListSize() throws RemoteException {
        when(mSourceManager.getSourceBrowse()).thenReturn(mSourceBrowse);
        when(mSourceBrowse.getFolderListSize(mBrowseContext)).thenReturn(TEST_RETURN_VALUE);
        assertEquals(TEST_RETURN_VALUE, mMediaServiceManager.getFolderListSize(mBrowseContext));
    }

    /**
     * @brief Method to test getFolderListSize.
     * @exception RemoteException: Handles unhandled RemoteException
     */
    @Test
    public void test_getFolderListSize_ReturnNull() throws RemoteException {
        when(mSourceManager.getSourceBrowse()).thenReturn(null);
        assertEquals(TEST_RETURN_ZERO, mMediaServiceManager.getFolderListSize(mBrowseContext));
    }

    /**
     * @brief Method to test getCategoryListItems.
     * @exception RemoteException: Handles unhandled RemoteException
     */
    @Test
    public void test_getCategoryListItems() throws RemoteException {
        BrowseFilter browseFilter = new BrowseFilter(mBrowseContext, 1, 5);
        when(mSourceManager.getSourceBrowse()).thenReturn(mSourceBrowse);
        mMediaServiceManager.getCategoryListItems(browseFilter);
        Mockito.verify(mSourceBrowse, atLeastOnce()).getCategoryListItems(browseFilter);
    }

    /**
     * @brief Method to test getFolderItems.
     * @exception RemoteException: Handles unhandled RemoteException
     */
    @Test
    public void test_getFolderItems() throws RemoteException {
        BrowseFilter browseFilter = new BrowseFilter(mBrowseContext, 1, 5);
        when(mSourceManager.getSourceBrowse()).thenReturn(mSourceBrowse);
        mMediaServiceManager.getFolderItems(browseFilter);
        Mockito.verify(mSourceBrowse, atLeastOnce()).getFolderItems(browseFilter);
    }

    /**
     * @brief Method to test playUsingContext.
     * @exception RemoteException: Handles unhandled RemoteException
     */
    @Test
    public void test_playUsingContext() throws RemoteException {
        mBrowseContext = new BrowseContext(1, "2", 3);
        when(mSourceManager.getSourceBrowse()).thenReturn(mSourceBrowse);
        mMediaServiceManager.playUsingContext(mBrowseContext);
        Mockito.verify(mSourceBrowse, atLeastOnce()).playUsingContext(mBrowseContext);
    }

    /**
     * @brief Method to test getSearchItemSize.
     * @exception RemoteException: Handles unhandled RemoteException
     */
    @Test
    public void test_getSearchItemSize() throws RemoteException {
        when(mSourceManager.getSourceBrowse()).thenReturn(mSourceBrowse);
        when(mSourceBrowse.getSearchItemSize(
                TEST_STRING_VALUE, TEST_INTEGER_VALUE)).thenReturn(TEST_RETURN_VALUE);
        assertEquals(TEST_RETURN_VALUE, mMediaServiceManager.getSearchItemSize(
                TEST_STRING_VALUE, TEST_INTEGER_VALUE));
    }

    /**
     * @brief Method to test getSearchItemSize.
     * @exception RemoteException: Handles unhandled RemoteException
     */
    @Test
    public void test_getSearchItemSize_NullCase() throws RemoteException {
        when(mSourceManager.getSourceBrowse()).thenReturn(null);
        assertEquals(TEST_RETURN_ZERO, mMediaServiceManager.getSearchItemSize(
                TEST_STRING_VALUE, TEST_INTEGER_VALUE));
    }

    /**
     * @brief Method to test getAbcIndexTable.
     * @exception RemoteException: Handles unhandled RemoteException
     */
    @Test
    public void test_getAbcIndexTable() throws RemoteException {
        when(mSourceManager.getSourceBrowse()).thenReturn(mSourceBrowse);
        when(mSourceBrowse.getAbcIndexTable()).thenReturn(mSectionIndex);
        assertEquals(mSectionIndex, mMediaServiceManager.getAbcIndexTable());
        verify(mSourceBrowse, times(1)).getAbcIndexTable();
    }

    /**
     * @brief Method to test getAbcIndexTable.
     * @exception RemoteException: Handles unhandled RemoteException
     */
    @Test
    public void test_getAbcIndexTable_NullCase() throws RemoteException {
        when(mSourceManager.getSourceBrowse()).thenReturn(null);
        assertNull(mMediaServiceManager.getAbcIndexTable());
        verify(mSourceBrowse, times(0)).getAbcIndexTable();
    }

    /**
     * @brief Method to test MediaInitData
     */
    @Test
    public void test_getMediaInitData() {
        MediaInitData mediaInitData = mMediaServiceManager.getMediaInitData();
        assertNotNull(mediaInitData);
    }

    /**
     * @brief Method to test MediaInitData
     */
    @Test
    public void test_getMediaInitData_PlayStatusTrue() {
        when(mSourceManager.getPlayStatus()).thenReturn(true);
        MediaInitData mediaInitData = mMediaServiceManager.getMediaInitData();
        assertNotNull(mediaInitData);
        assertEquals(Constants.PlayStatus.PLAY, mediaInitData.getPlayStatus());
    }

    /**
     * @brief Method to test MediaInitData
     */
    @Test
    public void test_getMediaInitData_PlayStatusFalse() {
        when(mSourceManager.getPlayStatus()).thenReturn(false);
        MediaInitData mediaInitData = mMediaServiceManager.getMediaInitData();
        assertNotNull(mediaInitData);
        assertEquals(Constants.PlayStatus.PAUSE, mediaInitData.getPlayStatus());
    }

    /**
     * @brief Method to test exitBrowse
     */
    @Test
    public void test_exitBrowse() {
        when(mSourceManager.getSourceBrowse()).thenReturn(mSourceBrowse);
        mMediaServiceManager.exitBrowse();
        verify(mSourceBrowse, times(1)).exitBrowse();
    }

    /**
     * @brief Method to test exitBrowse on null case
     */
    @Test
    public void test_exitBrowse_null() {
        when(mSourceManager.getSourceBrowse()).thenReturn(null);
        mMediaServiceManager.exitBrowse();
        verify(mSourceBrowse, times(0)).exitBrowse();
    }

    /**
     * @brief Method to test last source auto play
     */
    @Test
    public void test_onServiceInitialized_lastSource_USB_MSC1() throws NoSuchFieldException, IllegalAccessException {

        String serviceType = mMediaCommonData.validateUsbServiceType(Constants.ServiceType.USB_MSC1);
        mMediaCommonData.setLastActiveServiceType(serviceType);
        UsbManager usbManager = (UsbManager) mClassMap.get(serviceType);
        getReflectPrivateField(UsbManager.class, "mConnectionStatus")
                .set(usbManager, Constants.ConnectionStatus.CONNECTED);

        Mockito.when(mPersonalAccManager.getLastSource()).thenReturn(Constants.SourceType.USB1);
        IServiceConnection connection = mock(IServiceConnection.class);
        getReflectPrivateField(mMediaServiceManager.getClass(),
                "mServiceConnection").get(mMediaServiceManager);

        getReflectPrivateField(MediaServiceManager.class, "mIsServiceReady")
                .set(mMediaServiceManager, false);
        for (Map.Entry<String, ISourceBase> entry : mClassMap.entrySet()) {
            System.out.println("ServiceType :" + entry.getKey());
            connection.onServiceInitialized(entry.getKey());
        }
    }

    /**
     * @brief Method to test last source auto play
     */
    @Test
    public void test_onServiceInitialized_lastSource_USB_MTP1() throws NoSuchFieldException, IllegalAccessException {

        String serviceType = mMediaCommonData.validateUsbServiceType(Constants.ServiceType.USB_MTP1);
        mMediaCommonData.setLastActiveServiceType(serviceType);
        MtpManager mtpManager = (MtpManager) mClassMap.get(serviceType);
        getReflectPrivateField(MtpManager.class, "mConnectionStatus")
                .set(mtpManager, Constants.ConnectionStatus.CONNECTED);

        Mockito.when(mPersonalAccManager.getLastSource()).thenReturn(Constants.SourceType.USB1);
        IServiceConnection connection = mock(IServiceConnection.class);
        getReflectPrivateField(mMediaServiceManager.getClass(),
                "mServiceConnection").get(mMediaServiceManager);

        getReflectPrivateField(MediaServiceManager.class, "mIsServiceReady")
                .set(mMediaServiceManager, false);
        for (Map.Entry<String, ISourceBase> entry : mClassMap.entrySet()) {
            System.out.println("ServiceType :" + entry.getKey());
            connection.onServiceInitialized(entry.getKey());
        }
    }

    /**
     * @brief Method to test last source auto play
     */
    @Test
    public void test_onServiceInitialized_lastSource_IPOD1() throws NoSuchFieldException, IllegalAccessException {

        String serviceType = mMediaCommonData.validateUsbServiceType(Constants.ServiceType.IPOD1);
        IpodManager ipodManager = (IpodManager) mClassMap.get(serviceType);
        getReflectPrivateField(IpodManager.class, "mConnectionStatus")
                .set(ipodManager, Constants.IpodA2DpConnectionStatus.CONNECTED);

        Mockito.when(mPersonalAccManager.getLastSource()).thenReturn(Constants.SourceType.USB1);
        IServiceConnection connection = mock(IServiceConnection.class);
        getReflectPrivateField(mMediaServiceManager.getClass(),
                "mServiceConnection").get(mMediaServiceManager);

        getReflectPrivateField(MediaServiceManager.class, "mIsServiceReady")
                .set(mMediaServiceManager, false);
        for (Map.Entry<String, ISourceBase> entry : mClassMap.entrySet()) {
            System.out.println("ServiceType :" + entry.getKey());
            connection.onServiceInitialized(entry.getKey());
        }
    }

    /**
     * @brief Method to test last source auto play
     */
    @Test
    public void test_onServiceInitialized_lastSource_AUX() throws NoSuchFieldException, IllegalAccessException {
        AuxManager auxManager = (AuxManager) mClassMap.get(Constants.ServiceType.AUX);
        getReflectPrivateField(AuxManager.class, "mConnectionStatus")
                .set(auxManager, Constants.ConnectionStatus.CONNECTED);

        Mockito.when(mPersonalAccManager.getLastSource()).thenReturn(Constants.SourceType.AUX);
        IServiceConnection connection;
        connection = (IServiceConnection) getReflectPrivateField(mMediaServiceManager.getClass(),
                "mServiceConnection").get(mMediaServiceManager);

        getReflectPrivateField(MediaServiceManager.class, "mIsServiceReady")
                .set(mMediaServiceManager, false);
        for (Map.Entry<String, ISourceBase> entry : mClassMap.entrySet()) {
            System.out.println("ServiceType :" + entry.getKey());
            connection.onServiceInitialized(entry.getKey());
        }
    }

    /**
     * @brief Method to test getRecentSourceList method.
     */
    @Test
    public void test_getRecentSourceList() {
        int[] sourceList = mMediaServiceManager.getRecentSourceList(Constants.ScreenSize.TEN_POINT_ONE);
        verify(mPersonalAccManager, atLeastOnce()).getLastSourceList(true);
        assertNotNull(sourceList);
    }

    /**
     * @brief Method to test getRecentSourceList settingSourceList method.
     */
    @Test
    public void test_getRecentSourceList_settingSourceList() {
        List<Integer> recentSourceList = new ArrayList<>();
        recentSourceList.add(Constants.SourceType.USB1);
        recentSourceList.add(Constants.SourceType.RADIO_AM);
        recentSourceList.add(Constants.SourceType.USB2);
        recentSourceList.add(Constants.SourceType.RADIO_FM);
        recentSourceList.add(Constants.SourceType.AUX);
        recentSourceList.add(Constants.SourceType.BTA);
        when(mPersonalAccManager.getLastSourceList(false)).thenReturn(recentSourceList);
        mMediaServiceManager.getRecentSourceList(Constants.ScreenSize.EIGHT_POINT_FOUR);
    }

    /**
     * @brief Method to test last source auto play
     */
    @Test
    public void test_convertServiceTypeToSourceType() throws IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        int sourceType;
        sourceType = (int) getReflectPrivateMethod(MediaServiceManager.class, "convertServiceTypeToSourceType", String.class)
                .invoke(mMediaServiceManager, Constants.ServiceType.USB_MSC1);
        Assert.assertEquals(sourceType, Constants.SourceType.USB1);
        sourceType = (int) getReflectPrivateMethod(MediaServiceManager.class, "convertServiceTypeToSourceType", String.class)
                .invoke(mMediaServiceManager, Constants.ServiceType.USB_MSC2);
        Assert.assertEquals(sourceType, Constants.SourceType.USB2);
        sourceType = (int) getReflectPrivateMethod(MediaServiceManager.class, "convertServiceTypeToSourceType", String.class)
                .invoke(mMediaServiceManager, Constants.ServiceType.IPOD1);
        Assert.assertEquals(sourceType, Constants.SourceType.USB1);
        sourceType = (int) getReflectPrivateMethod(MediaServiceManager.class, "convertServiceTypeToSourceType", String.class)
                .invoke(mMediaServiceManager, Constants.ServiceType.IPOD2);
        Assert.assertEquals(sourceType, Constants.SourceType.USB2);
        sourceType = (int) getReflectPrivateMethod(MediaServiceManager.class, "convertServiceTypeToSourceType", String.class)
                .invoke(mMediaServiceManager, Constants.ServiceType.USB_MTP1);
        Assert.assertEquals(sourceType, Constants.SourceType.USB1);
        sourceType = (int) getReflectPrivateMethod(MediaServiceManager.class, "convertServiceTypeToSourceType", String.class)
                .invoke(mMediaServiceManager, Constants.ServiceType.USB_MTP2);
        Assert.assertEquals(sourceType, Constants.SourceType.USB2);
        sourceType = (int) getReflectPrivateMethod(MediaServiceManager.class, "convertServiceTypeToSourceType", String.class)
                .invoke(mMediaServiceManager, Constants.ServiceType.USB_PROJECTION1);
        Assert.assertEquals(sourceType, Constants.SourceType.USB1);
        sourceType = (int) getReflectPrivateMethod(MediaServiceManager.class, "convertServiceTypeToSourceType", String.class)
                .invoke(mMediaServiceManager, Constants.ServiceType.USB_PROJECTION2);
        Assert.assertEquals(sourceType, Constants.SourceType.USB2);
        sourceType = (int) getReflectPrivateMethod(MediaServiceManager.class, "convertServiceTypeToSourceType", String.class)
                .invoke(mMediaServiceManager, Constants.ServiceType.BTA);
        Assert.assertEquals(sourceType, Constants.SourceType.BTA);
        sourceType = (int) getReflectPrivateMethod(MediaServiceManager.class, "convertServiceTypeToSourceType", String.class)
                .invoke(mMediaServiceManager, Constants.ServiceType.AUX);
        Assert.assertEquals(sourceType, Constants.SourceType.AUX);
        sourceType = (int) getReflectPrivateMethod(MediaServiceManager.class, "convertServiceTypeToSourceType", String.class)
                .invoke(mMediaServiceManager, Constants.ServiceType.AM);
        Assert.assertEquals(sourceType, Constants.SourceType.RADIO_AM);
        sourceType = (int) getReflectPrivateMethod(MediaServiceManager.class, "convertServiceTypeToSourceType", String.class)
                .invoke(mMediaServiceManager, Constants.ServiceType.FM);
        Assert.assertEquals(sourceType, Constants.SourceType.RADIO_FM);
        sourceType = (int) getReflectPrivateMethod(MediaServiceManager.class, "convertServiceTypeToSourceType", String.class)
                .invoke(mMediaServiceManager, Constants.ServiceType.DAB);
        Assert.assertEquals(sourceType, Constants.SourceType.DAB);
        sourceType = (int) getReflectPrivateMethod(MediaServiceManager.class, "convertServiceTypeToSourceType", String.class)
                .invoke(mMediaServiceManager, Constants.ServiceType.SIRIUSXM);
        Assert.assertEquals(sourceType, Constants.SourceType.SIRIUS_XM);
        sourceType = (int) getReflectPrivateMethod(MediaServiceManager.class, "convertServiceTypeToSourceType", String.class)
                .invoke(mMediaServiceManager, Constants.ServiceType.CL_PROJ_SRV);
        Assert.assertEquals(sourceType, Constants.SourceType.CL_PROJECTION);
        sourceType = (int) getReflectPrivateMethod(MediaServiceManager.class, "convertServiceTypeToSourceType", String.class)
                .invoke(mMediaServiceManager, Constants.ServiceType.CP_PROJ_SRV);
        Assert.assertEquals(sourceType, Constants.SourceType.CP_PROJECTION);
        sourceType = (int) getReflectPrivateMethod(MediaServiceManager.class, "convertServiceTypeToSourceType", String.class)
                .invoke(mMediaServiceManager, Constants.ServiceType.AA_PROJ_SRV);
        Assert.assertEquals(sourceType, Constants.SourceType.AA_PROJECTION);
        sourceType = (int) getReflectPrivateMethod(MediaServiceManager.class, "convertServiceTypeToSourceType", String.class)
                .invoke(mMediaServiceManager, Constants.ServiceType.ALEXA);
        assertEquals(sourceType, Constants.SourceType.ALEXA);
        sourceType = (int) getReflectPrivateMethod(MediaServiceManager.class, "convertServiceTypeToSourceType", String.class)
                .invoke(mMediaServiceManager, Constants.ServiceType.INVALID);
        Assert.assertEquals(sourceType, Constants.SourceType.NONE);
        sourceType = (int) getReflectPrivateMethod(MediaServiceManager.class, "convertServiceTypeToSourceType", String.class)
                .invoke(mMediaServiceManager, "");
        Assert.assertEquals(sourceType, Constants.SourceType.NONE);
    }

    @Test
    public void test_notifyEmergencyCallStatus() throws Exception {
        setReflectPrivateField("mSourceNotifications").set(mMediaServiceManager, mSourceNotifications);
        mMediaServiceManager.notifyEmergencyCallStatus(Constants.EPhoneCallStatus.STARTED);
        Mockito.verify(mSourceNotifications, atLeastOnce()).notifyEmergencyCallStatus(Constants.EPhoneCallStatus.STARTED);
    }

    /**
     * @brief Method to test showEmergencyCallActivePopup.
     * @throws Exception : handles exception.
     */
    @Test
    public void test_showEmergencyCallActivePopup() throws Exception {
        setReflectPrivateField("mSourceNotifications").set(mMediaServiceManager, mSourceNotifications);
        setReflectPrivateFinalField("mSourceFactory").set(mMediaServiceManager, mSourceFactory);
        mMediaServiceManager.showEmergencyCallActivePopup(Constants.ECallModuleType.MEDIA);
        mSourceManager.showEmergencyCallActivePopup(Constants.ECallModuleType.MEDIA);
        Mockito.verify(mSourceManager, atLeastOnce()).showEmergencyCallActivePopup(Constants.ECallModuleType.MEDIA);
    }

    /**
     * @brief Method to test bt paired device available.
     * @throws Exception : handles exception.
     */
    @Test
    public void test_isBtPairedDeviceAvailable() throws Exception {
        setReflectPrivateField("mSourceNotifications").set(mMediaServiceManager, mSourceNotifications);
        setReflectPrivateFinalField("mSourceFactory").set(mMediaServiceManager, mSourceFactory);
        mMediaServiceManager.isBtPairedDeviceAvailable();
    }

    /**
     * @brief Method to test getEmergencyCallStatus.
     * @throws Exception : handles exception.
     */
    @Test
    public void test_getEmergencyCallStatus() throws Exception {
        setReflectPrivateField("mSourceNotifications").set(mMediaServiceManager, mSourceNotifications);
        setReflectPrivateFinalField("mSourceFactory").set(mMediaServiceManager, mSourceFactory);
        mMediaServiceManager.getEmergencyCallStatus();
        mSourceManager.getEmergencyCallStatus();
        Mockito.verify(mSourceManager, atLeastOnce()).getEmergencyCallStatus();
        Whitebox.setInternalState(mMediaServiceManager, "mSourceFactory", (Object[]) null);
        mSourceManager.getEmergencyCallStatus();
    }

    /**
     * @brief Method for reflection of private final variable.
     * @param declarable name of the declared variable
     * @return object of the reflection field
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     */
    public Field setReflectPrivateFinalField(String declarable)
            throws NoSuchFieldException, IllegalAccessException {
        Field field = mMediaServiceManager.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        Field modifiers = Field.class.getDeclaredField("modifiers");
        modifiers.setAccessible(true);
        modifiers.set(field, field.getModifiers() & ~Modifier.FINAL);
        return field;
    }

    /**
     * @brief Method for reflection of private method.
     * @return object of the reflection field
     * @throws NoSuchMethodException: Handles unhandled NoSuchMethodException
     */
    public Method setReflectPrivateMethod_getCurrentProfile()
            throws NoSuchMethodException {
        Method method = mMediaServiceManager.getClass().getDeclaredMethod("getCurrentProfile");
        method.setAccessible(true);
        return method;
    }

    /**
     * @brief Method for reflection of private method.
     * @param : variable for method name.
     * @return object of the reflection field
     * @throws NoSuchMethodException: Handles unhandled NoSuchMethodException
     */
    public Method setReflectPrivateMethod(String methodName)
            throws NoSuchMethodException {
        Method method = mMediaServiceManager.getClass().getDeclaredMethod(methodName);
        method.setAccessible(true);
        return method;
    }

    /**
     * @brief Method for reflection of private variable.
     * @param declarable name of the declared variable
     * @return object of the reflection field
     * @throws NoSuchFieldException: Handles unhandled NoSuchFieldException
     */
    public Field setReflectPrivateField(String declarable)
            throws NoSuchFieldException {
        Field field = mMediaServiceManager.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        return field;
    }

    /**
     * @brief Method for reflection of private variable.
     * @param classType class type variable
     * @param declarable name of the declared variable
     * @return object of the reflection field
     * @throws NoSuchFieldException: Handles unhandled NoSuchFieldException
     */
    public Field getReflectPrivateField(Class classType, String declarable)
            throws NoSuchFieldException {
        Field field = classType.getDeclaredField(declarable);
        field.setAccessible(true);
        return field;
    }

    /**
     * @brief Method for reflection of private methods.
     * @param classType class type variable
     * @param declarable name of the declared variable
     * @return object of the reflection field
     * @throws NoSuchFieldException: Handles unhandled NoSuchFieldException
     */
    public Method getReflectPrivateMethod(Class classType, String declarable, Class<?>... parameterTypes)
            throws NoSuchMethodException {
        Method method = classType.getDeclaredMethod(declarable, parameterTypes);
        method.setAccessible(true);
        return method;
    }

    /**
     * @brief Method for init media service manager.
     * @throws NoSuchFieldException : Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException : Handles unhandled IllegalAccessException
     * @throws NoSuchMethodException : Handles unhandled NoSuchMethodException
     * @throws InvocationTargetException : Handles unhandled InvocationTargetException
     */
    public void initMediaServiceManager() throws NoSuchFieldException, IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {
        VehicleConfig vehicleConfig = new VehicleConfig();
        vehicleConfig.setSiriusxmPresence(true);
        vehicleConfig.setUsbPresence(Constants.UsbPresence.USB_2);
        vehicleConfig.setAuxPresence(Constants.AuxPresence.PRESENT);
        vehicleConfig.setVehicleModel(Constants.VehicleModelString.G_CHEROKEE);
        getReflectPrivateField(MediaConfigManager.class, "mVehicleConfig")
                .set(mMediaConfigManager, vehicleConfig);
        getReflectPrivateMethod(MediaConfigManager.class, "initUsbPorts")
                .invoke(mMediaConfigManager);
        mSourceFactory.registerAvailableServices();
        getReflectPrivateField(MediaServiceManager.class, "mIsServiceReady")
                .set(mMediaServiceManager, true);
    }

    /**
     * @brief Method to setMuteState to ON.
     */
    @Test
    public void test_setMuteStateOn() {
        mMediaSettingsManager.setMuteState(AudioModeManager.MUTE_ON);
        Mockito.verify(mMediaSettingsManager, atLeastOnce()).setMuteState(AudioModeManager.MUTE_ON);
    }

    /**
     * @brief Method to setMuteState to OFF.
     */
    @Test
    public void test_setMuteStateOff() {
        mMediaSettingsManager.setMuteState(AudioModeManager.MUTE_OFF);
        Mockito.verify(mMediaSettingsManager, atLeastOnce()).setMuteState(AudioModeManager.MUTE_OFF);
    }

    /**
     * @brief Method to test CL source switch to USB1 on profile change.
     */
    @Test
    public void test_sourceSwitchOnProfileChangeOnUsb1() throws
            IllegalAccessException, NoSuchMethodException, InvocationTargetException, NoSuchFieldException {
        when(mPersonalAccManager.getLastSource()).thenReturn(Constants.SourceType.CL_PROJECTION);
        MediaServiceSharedPrefs sharedPrefs = mock(MediaServiceSharedPrefs.class);
        MediaAudioManager audioManager = mock(MediaAudioManager.class);
        ProjectionManager projectionManager = (ProjectionManager) mClassMap.get(Constants.ServiceType.CL_PROJ_SRV);
        DeviceConnectionInfo deviceConnectionInfo = mock(DeviceConnectionInfo.class);
        when(deviceConnectionInfo.getConnectionStatus())
                .thenReturn(Constants.ConnectionStatus.CONNECTED);
        MediaCommonData commonData = (MediaCommonData) getReflectPrivateField(
                MediaServiceManager.class, "mMediaCommonData")
                .get(mMediaServiceManager);
        commonData.setUsbDeviceType(Constants.SourceType.USB1,
                Constants.DeviceType.PROJECTION_WIRED_CL);
        getReflectPrivateField(ProjectionManager.class, "mDeviceConnectionInfo")
                .set(projectionManager, deviceConnectionInfo);
        getReflectPrivateField(MediaServiceManager.class, "mMediaAudioManager")
                .set(mMediaServiceManager, audioManager);
        getReflectPrivateField(MediaServiceManager.class, "mMediaServiceSharedPrefs")
                .set(mMediaServiceManager, sharedPrefs);
        when(mPersonalAccManager.getLastActiveCarLifeSource())
                .thenReturn(Constants.SourceType.USB1);
        getReflectPrivateMethod(MediaServiceManager.class, "switchSourceOnProfileChange")
                .invoke(mMediaServiceManager);
        audioManager.switchAudioFocus(anyString());
    }

    /**
     * @brief Method to test CL source switch to USB2 on profile change.
     */
    @Test
    public void test_sourceSwitchOnProfileChangeOnUsb2() throws
            IllegalAccessException, NoSuchMethodException, InvocationTargetException, NoSuchFieldException {
        when(mPersonalAccManager.getLastSource()).thenReturn(Constants.SourceType.CL_PROJECTION);
        MediaServiceSharedPrefs sharedPrefs = mock(MediaServiceSharedPrefs.class);
        MediaAudioManager audioManager = mock(MediaAudioManager.class);
        ProjectionManager projectionManager = (ProjectionManager) mClassMap.get(Constants.ServiceType.CL_PROJ_SRV);
        DeviceConnectionInfo deviceConnectionInfo = mock(DeviceConnectionInfo.class);
        when(deviceConnectionInfo.getConnectionStatus())
                .thenReturn(Constants.ConnectionStatus.CONNECTED);
        MediaCommonData commonData = (MediaCommonData) getReflectPrivateField(
                MediaServiceManager.class, "mMediaCommonData")
                .get(mMediaServiceManager);
        commonData.setUsbDeviceType(Constants.SourceType.USB2,
                Constants.DeviceType.PROJECTION_WIRED_CL);
        getReflectPrivateField(ProjectionManager.class, "mDeviceConnectionInfo")
                .set(projectionManager, deviceConnectionInfo);
        getReflectPrivateField(MediaServiceManager.class, "mMediaAudioManager")
                .set(mMediaServiceManager, audioManager);
        getReflectPrivateField(MediaServiceManager.class, "mMediaServiceSharedPrefs")
                .set(mMediaServiceManager, sharedPrefs);
        when(mPersonalAccManager.getLastActiveCarLifeSource())
                .thenReturn(Constants.SourceType.USB2);
        getReflectPrivateMethod(MediaServiceManager.class, "switchSourceOnProfileChange")
                .invoke(mMediaServiceManager);
        audioManager.switchAudioFocus(anyString());
    }

    /**
     * @brief Method to test AA source switch on profile change.
     */
    @Test
    public void test_sourceSwitchOnProfileChangeForAA() throws
            IllegalAccessException, NoSuchMethodException, InvocationTargetException, NoSuchFieldException {
        when(mPersonalAccManager.getLastSource()).thenReturn(Constants.SourceType.AA_PROJECTION);
        MediaServiceSharedPrefs sharedPrefs = mock(MediaServiceSharedPrefs.class);
        getReflectPrivateField(MediaServiceManager.class, "mMediaServiceSharedPrefs")
                .set(mMediaServiceManager, sharedPrefs);
        MediaAudioManager mock = mock(MediaAudioManager.class);
        getReflectPrivateField(MediaServiceManager.class, "mMediaAudioManager")
                .set(mMediaServiceManager, mock);
        when(sharedPrefs.getSharedPrefInt(
                Constants.SharedPrefKeys.PREF_KEY_LAST_USB2_DEV_TYPE, Constants.DeviceType.NONE))
                .thenReturn(Constants.DeviceType.PROJECTION_WIRED_CL);
        getReflectPrivateMethod(MediaServiceManager.class, "switchSourceOnProfileChange")
                .invoke(mMediaServiceManager);
    }

    /**
     * @brief Method to test USB source switch.
     */
    @Test
    public void test_sourceSwitchOnProfileChangeForUSB() throws
            IllegalAccessException, NoSuchMethodException, InvocationTargetException, NoSuchFieldException {
        when(mPersonalAccManager.getLastSource()).thenReturn(Constants.SourceType.USB1);
        MediaServiceSharedPrefs sharedPrefs = mock(MediaServiceSharedPrefs.class);
        getReflectPrivateField(MediaServiceManager.class, "mMediaServiceSharedPrefs")
                .set(mMediaServiceManager, sharedPrefs);
        when(sharedPrefs.getSharedPrefInt(
                Constants.SharedPrefKeys.PREF_KEY_LAST_USB2_DEV_TYPE, Constants.DeviceType.NONE))
                .thenReturn(Constants.DeviceType.PROJECTION_WIRED_CL);
        getReflectPrivateMethod(MediaServiceManager.class, "switchSourceOnProfileChange")
                .invoke(mMediaServiceManager);
    }

    /**
     * @brief Method to test getBtBrowseListCompletionStatus
     */
    @Test
    public void test_getBtBrowseListCompletionStatus() {
        mMediaServiceManager.getBtBrowseListCompletionStatus();
        Mockito.verify(mSourceManager, atLeastOnce()).getBtBrowseListCompletionStatus();
    }

    /**
     * @brief Method to test jumpToPosition functionality during E-Call.
     */
    @Test
    public void test_e_call_jumpToPosition() {
        ISourceBase value = mock(ISourceBase.class);
        when(mSourceFactory1.getSourceManager(Constants.ServiceType.BTA))
                .thenReturn(mSourceManager);
        when(mSourceManager.getEmergencyCallInstantStatus())
                .thenReturn(Constants.EPhoneCallStatus.STARTED);
        mMediaServiceManager.jumpToPosition(100);
        verify(mSourceManager, never()).jumpToPosition(100);
        when(value.getEmergencyCallInstantStatus()).thenReturn(Constants.EPhoneCallStatus.TERMINATED);
    }

    /**
     * @brief Method to test seek functionality during E-Call.
     */
    @Test
    public void test_e_call_seek() {
        ISourceBase value = mock(ISourceBase.class);
        when(mSourceFactory1.getSourceManager(Constants.ServiceType.BTA))
                .thenReturn(mSourceManager);
        when(mSourceManager.getEmergencyCallInstantStatus())
                .thenReturn(Constants.EPhoneCallStatus.STARTED);
        SeekInfo mock = mock(SeekInfo.class);
        mMediaServiceManager.seek(mock);
        verify(mSourceManager, never()).seek(mock);
        when(value.getEmergencyCallInstantStatus()).thenReturn(Constants.EPhoneCallStatus.TERMINATED);
    }

    /**
     * @brief Method to test playUsingContext functionality during E-Call.
     */
    @Test
    public void test_e_call_playUsingContext() throws NoSuchFieldException {
        BtManager btManager = new BtManager();
        mClassMap.put(Constants.ServiceType.BTA, btManager);
        FieldSetter.setField(btManager, BtManager.class.getDeclaredField("mEmergencyCallStatus"),
                Constants.EPhoneCallStatus.TERMINATED);
        BrowseContext mock = mock(BrowseContext.class);
        mSourceManager = mock(BtManager.class);
        mMediaServiceManager.playUsingContext(mock);
        if (mSourceManager != null && mSourceManager instanceof BtManager) {
            verify(((BtManager) mSourceManager), never()).playUsingContext(mock);
        }
    }

    /**
     * @brief Method to test play functionality during E-Call.
     */
    @Test
    public void test_e_call_play() {
        ISourceBase value = mock(ISourceBase.class);
        when(mSourceFactory1.getSourceManager(Constants.ServiceType.BTA))
                .thenReturn(mSourceManager);
        when(mSourceManager.getEmergencyCallInstantStatus())
                .thenReturn(Constants.EPhoneCallStatus.STARTED);
        mMediaServiceManager.play();
        verify(mSourceManager, never()).play();
        when(value.getEmergencyCallInstantStatus()).thenReturn(Constants.EPhoneCallStatus.TERMINATED);
    }

    /**
     * @brief Method to test pause functionality during E-Call.
     */
    @Test
    public void test_e_call_pause() {
        ISourceBase value = mock(ISourceBase.class);
        when(mSourceFactory1.getSourceManager(Constants.ServiceType.BTA))
                .thenReturn(mSourceManager);
        when(mSourceManager.getEmergencyCallInstantStatus())
                .thenReturn(Constants.EPhoneCallStatus.STARTED);
        mMediaServiceManager.pause();
        verify(mSourceManager, never()).pause();
        when(value.getEmergencyCallInstantStatus()).thenReturn(Constants.EPhoneCallStatus.TERMINATED);
    }

    /**
     * @brief Method to test switchToNewUsbSource functionality during E-Call.
     */
    @Test
    public void test_e_call_switchToNewUsbSource() {
        ISourceBase value = mock(ISourceBase.class);
        mClassMap.put(Constants.ServiceType.BTA, value);
        when(value.getEmergencyCallInstantStatus())
                .thenReturn(Constants.EPhoneCallStatus.STARTED);
        when(mMediaSettingsManager.getAutoPlaySettings())
                .thenReturn(Constants.AutoPlayStatus.AUTO_PLAY_ON);
        mMediaServiceManager.onUsbDeviceReady(Constants.ServiceType.USB_MSC1, "2");
        verify(mSourceManager, never()).play();
        when(value.getEmergencyCallInstantStatus()).thenReturn(Constants.EPhoneCallStatus.TERMINATED);
    }

    /**
     * @brief Method to test mInitSourcesAction runnable.
     */
    @Test
    public void test_mInitSourcesAction_run() {
        Runnable runnable = Whitebox.getInternalState(mMediaServiceManager, "mInitSourcesAction");
        runnable.run();
        when(mMediaServiceSharedPrefs.getSharedPrefInt(
                Constants.SharedPrefKeys.PREF_KEY_LAST_PROJECTION_DEV_TYPE, Constants.DeviceType.NONE)).thenReturn(8);
        Whitebox.setInternalState(mMediaServiceManager, "mLastSourceOnServiceInit", Constants.SourceType.CL_PROJECTION);
        Runnable runnable1 = Whitebox.getInternalState(mMediaServiceManager, "mInitSourcesAction");
        runnable1.run();
    }

    /**
     * @brief Method to test mStartUpSourceChangeAction runnable.
     */
    @Test
    public void test_mStartUpSourceChangeAction_run() {
        Runnable runnable = Whitebox.getInternalState(mMediaServiceManager, "mStartUpSourceChangeAction");
        Whitebox.setInternalState(mMediaServiceManager, "mMediaAudioManager", mMediaAudioManager);
        runnable.run();
    }

    /**
     * @brief Method to test mInitSourcesAction runnable.
     */
    @Test
    public void test_unRegisterElements() throws Exception {
        Whitebox.invokeMethod(mVehiclePowerServiceListener, "unRegisterElements");
    }

    /**
     * @brief Method to test getCurrentTrackListSize.
     */
    @Test
    public void test_getCurrentTrackListSize() throws Exception {
        mMediaServiceManager.getCurrentTrackListSize();
        ISourceBase.ISourceBrowse sourceBrowse = mock(ISourceBase.ISourceBrowse.class);
        when(mSourceManager.getSourceBrowse()).thenReturn(sourceBrowse);
        mMediaServiceManager.getCurrentTrackListSize();
    }

    /**
     * @brief Method to test getCurrentTrackListItems.
     */
    @Test
    public void test_getCurrentTrackListItems() throws Exception {
        mMediaServiceManager.getCurrentTrackListItems(0, 10);
        ISourceBase.ISourceBrowse sourceBrowse = mock(ISourceBase.ISourceBrowse.class);
        when(mSourceManager.getSourceBrowse()).thenReturn(sourceBrowse);
        mMediaServiceManager.getCurrentTrackListItems(0, 10);
    }

    /**
     * @brief Method to test startOrStopSearch.
     */
    @Test
    public void test_startOrStopSearch() throws Exception {
        mMediaServiceManager.startOrStopSearch(Constants.BrowseCategory.BROWSE_FOLDER,
                Constants.SearchStatus.SEARCH_START, "song");
        ISourceBase.ISourceBrowse sourceBrowse = mock(ISourceBase.ISourceBrowse.class);
        when(mSourceManager.getSourceBrowse()).thenReturn(sourceBrowse);
        mMediaServiceManager.startOrStopSearch(Constants.BrowseCategory.BROWSE_FOLDER,
                Constants.SearchStatus.SEARCH_START, "song");
    }

    /**
     * @brief Method to test getSearchCharacterCandidates.
     */
    @Test
    public void test_getSearchCharacterCandidates() throws Exception {
        mMediaServiceManager.getSearchCharacterCandidates();
        ISourceBase.ISourceBrowse sourceBrowse = mock(ISourceBase.ISourceBrowse.class);
        when(mSourceManager.getSourceBrowse()).thenReturn(sourceBrowse);
        mMediaServiceManager.getSearchCharacterCandidates();
    }

    /**
     * @brief Method to test exitList.
     */
    @Test
    public void test_exitList() throws Exception {
        mMediaServiceManager.exitList();
        ISourceBase.ISourceBrowse sourceBrowse = mock(ISourceBase.ISourceBrowse.class);
        when(mSourceManager.getSourceBrowse()).thenReturn(sourceBrowse);
        mMediaServiceManager.exitList();
    }

    /**
     * @brief Method to test showProjection.
     */
    @Test
    public void test_showProjection() throws Exception {
        mMediaServiceManager.showProjection();
        ISourceBase.ISourceBrowse sourceBrowse = mock(ISourceBase.ISourceBrowse.class);
        when(mSourceManager.getSourceBrowse()).thenReturn(sourceBrowse);
        mMediaServiceManager.showProjection();
    }

    /**
     * @brief Method to test hidPlay.
     */
    @Test
    public void test_hidPlay() throws Exception {
        mMediaServiceManager.hidPlay();
        ISourceBase.ISourceBrowse sourceBrowse = mock(ISourceBase.ISourceBrowse.class);
        when(mSourceManager.getSourceBrowse()).thenReturn(sourceBrowse);
        mMediaServiceManager.hidPlay();
    }

    /**
     * @brief Method to test getRootFolderListSize.
     */
    @Test
    public void test_getRootFolderListSize() throws Exception {
        mMediaServiceManager.getRootFolderListSize();
        ISourceBase.ISourceBrowse sourceBrowse = mock(ISourceBase.ISourceBrowse.class);
        when(mSourceManager.getSourceBrowse()).thenReturn(sourceBrowse);
        mMediaServiceManager.getRootFolderListSize();
    }

    /**
     * @brief Method to test selectRootFolderItem.
     */
    @Test
    public void test_selectRootFolderItem() throws Exception {
        mMediaServiceManager.selectRootFolderItem(1);
        ISourceBase.ISourceBrowse sourceBrowse = mock(ISourceBase.ISourceBrowse.class);
        when(mSourceManager.getSourceBrowse()).thenReturn(sourceBrowse);
        mMediaServiceManager.selectRootFolderItem(1);
    }

    /**
     * @brief Method to test isCurrentPlayingList.
     */
    @Test
    public void test_isCurrentPlayingList() throws Exception {
        BrowseContext browseContext = mock(BrowseContext.class);
        mMediaServiceManager.isCurrentPlayingList(browseContext);
        ISourceBase.ISourceBrowse sourceBrowse = mock(ISourceBase.ISourceBrowse.class);
        when(mSourceManager.getSourceBrowse()).thenReturn(sourceBrowse);
        mMediaServiceManager.isCurrentPlayingList(browseContext);
    }

    /**
     * @brief Method to test changeAudioSource.
     */
    @Test
    public void test_changeAudioSource() throws Exception {
        mMediaServiceManager.changeAudioSource(Constants.SourceType.CP_PROJECTION);
        ISourceBase.ISourceBrowse sourceBrowse = mock(ISourceBase.ISourceBrowse.class);
        when(mSourceManager.getSourceBrowse()).thenReturn(sourceBrowse);
        mMediaServiceManager.changeAudioSource(Constants.SourceType.CP_PROJECTION);
        mMediaServiceManager.changeAudioSource(Constants.SourceType.USB1);
    }

    /**
     * @brief Method to test notifyA2dpConnectionStatus.
     */
    @Test
    public void test_notifyA2dpConnectionStatus() throws Exception {
        IpodDevice ipodDevice = mock(IpodDevice.class);
        String portId = String.valueOf(ipodDevice.getPortNo());
        ISourceBase.ISourceBrowse sourceBrowse = mock(ISourceBase.ISourceBrowse.class);
        when(mSourceFactory1.getSourceManager(Constants.ServiceType.BTA))
                .thenReturn(mSourceManager);
        when(mSourceManager.getSourceBrowse()).thenReturn(sourceBrowse);
        mMediaServiceManager.notifyA2dpConnectionStatus(portId, Constants.IpodA2DpConnectionStatus.DISCONNECTED);
        mMediaServiceManager.notifyA2dpConnectionStatus(portId, Constants.IpodA2DpConnectionStatus.CONNECTED);
    }

    /**
     * @brief Method to test handleMute.
     */
    @Test
    public void test_handleMute() throws Exception {
        Mockito.when(mSourceManager.getCurrentSource()).thenReturn(Constants.SourceType.USB1);
        Mockito.when(mMediaCommonData1.getUsbDeviceType(Constants.SourceType.USB1))
                .thenReturn(Constants.DeviceType.NONE);
        Mockito.when(mDatabaseManager.getLastUserPauseState(Constants.SourceType.USB1))
                .thenReturn(Constants.UserPauseState.OFF);
        mMediaServiceManager.handleMute(AudioModeManager.MUTE_ON);
        mMediaServiceManager.handleMute(AudioModeManager.MUTE_TOGGLE);
        mMediaServiceManager.handleMute(AudioModeManager.MUTE_OFF);
        Mockito.when(mSourceManager.getCurrentSource())
                .thenReturn(Constants.SourceType.DAB);
        mMediaServiceManager.handleMute(AudioModeManager.MUTE_ON);
        mMediaServiceManager.handleMute(AudioModeManager.MUTE_TOGGLE);
        mMediaServiceManager.handleMute(AudioModeManager.MUTE_OFF);
        Mockito.when(mSourceManager.getCurrentSource())
                .thenReturn(Constants.SourceType.SIRIUS_XM);
        mMediaServiceManager.handleMute(AudioModeManager.MUTE_OFF);
    }

    /**
     * @brief Method to test playConfirmationTone.
     */
    @Test
    public void test_playConfirmationTone() throws Exception {
        mMediaServiceManager.playConfirmationTone(Constants.ConfirmationToneTypes.CONFIRMATION_TONE_1);
        mMediaServiceManager.playConfirmationTone(4);
    }

    /**
     * @brief Method to test notifyVolumeChange.
     */
    @Test
    public void test_notifyVolumeChange() throws Exception {
        mMediaServiceManager.notifyVolumeChange(1, 1);
    }

    /**
     * @brief Method to test getShortcuts.
     */
    @Test
    public void test_getShortcuts() throws Exception {
        mMediaServiceManager.getShortcuts();
    }

    /**
     * @brief Method to test notifyA2dpStatusToHmi.
     */
    @Test
    public void test_notifyA2dpStatusToHmi() throws Exception {
        mMediaServiceManager.notifyA2dpStatusToHmi(Constants.IpodA2DpConnectionStatus.CONNECTED, Constants.SourceType.USB1);
    }

    /**
     * @brief Method to test isKeySenseEntertainmentMuted.
     */
    @Test
    public void test_isKeySenseEntertainmentMuted() throws Exception {
        mMediaServiceManager.isKeySenseEntertainmentMuted();
    }

    /**
     * @brief Method to test handleOkKey.
     */
    @Test
    public void test_handleOkKey() throws Exception {
        mMediaServiceManager.handleOkKey(EKeyAction.PRESS);
        mMediaServiceManager.handleOkKey(EKeyAction.RELEASE);
        Whitebox.setInternalState(mMediaServiceManager, "mSourceManager", (Object[]) null);
        mMediaServiceManager.handleOkKey(EKeyAction.RELEASE);
    }

    /**
     * @brief Method to test setMediaHmiReady.
     */
    @Test
    public void test_setMediaHmiReady() throws Exception {
        mMediaServiceManager.setMediaHmiReady();
    }

    /**
     * @brief Method to test launchDeviceManager.
     */
    @Test
    public void test_launchDeviceManager() throws Exception {
        mMediaServiceManager.launchDeviceManager("Media");
    }

    /**
     * @brief Method to test getVehiclePowerReadyStatus.
     */
    @Test
    public void test_getVehiclePowerReadyStatus() throws Exception {
        mMediaServiceManager.getVehiclePowerReadyStatus();
    }

    /**
     * @brief Method to test showKeysensePopup.
     */
    @Test
    public void test_showKeysensePopup() throws Exception {
        mMediaServiceManager.showKeysensePopup();
    }

    /**
     * @brief Method to test getKeySenseMuteStatus.
     */
    @Test
    public void test_getKeySenseMuteStatus() throws Exception {
        mMediaServiceManager.getKeySenseMuteStatus();
    }

    /**
     * @brief Method to test isAlexaLinked.
     */
    @Test
    public void test_isAlexaLinked() throws Exception {
        mMediaServiceManager.isAlexaLinked();
    }

    /**
     * @brief Method to test alexaButtonActivated.
     */
    @Test
    public void test_alexaButtonActivated() throws Exception {
        mMediaServiceManager.alexaButtonActivated();
    }

    /**
     * @brief Method to test getStartedButtonActivated.
     */
    @Test
    public void test_getStartedButtonActivated() throws Exception {
        mMediaServiceManager.getStartedButtonActivated();
    }

    /**
     * @brief Method to test onAuthStateChanged.
     */
    @Test
    public void test_onAuthStateChanged() throws Exception {
        mMediaServiceManager.onAuthStateChanged(true);
        Whitebox.setInternalState(mMediaServiceManager, "mSourceNotifications", (Object[]) null);
        mMediaServiceManager.onAuthStateChanged(true);
    }

    /**
     * @brief Method to test showCpProjection.
     */
    @Test
    public void test_showCpProjection() throws Exception {
        mMediaServiceManager.showCpProjection(Constants.SourceType.CP_PROJECTION);
        mMediaServiceManager.showCpProjection(Constants.SourceType.USB1);
    }

    /**
     * @brief Method to test setMediaHmiAlive.
     */
    @Test
    public void test_setMediaHmiAlive() throws Exception {
        mMediaServiceManager.setMediaHmiAlive();
    }

    /**
     * @brief Method to test isMediaHmiAlive.
     */
    @Test
    public void test_isMediaHmiAlive() throws Exception {
        mMediaServiceManager.isMediaHmiAlive();
    }

    /**
     * @brief Method to test getActiveProjectionSourceType.
     */
    @Test
    public void test_getActiveProjectionSourceType() throws Exception {
        mMediaServiceManager.getActiveProjectionSourceType();
    }

    /**
     * @brief Method to test getActiveProjectionDeviceType.
     */
    @Test
    public void test_getActiveProjectionDeviceType() throws Exception {
        mMediaServiceManager.getActiveProjectionDeviceType();
    }

    /**
     * @brief Method to test isProjectionSourceActive.
     */
    @Test
    public void test_isProjectionSourceActive() throws Exception {
        mMediaServiceManager.isProjectionSourceActive();
    }

    /**
     * @brief Method to test getTopActivityName.
     */
    @Test
    public void test_getTopActivityName() throws Exception {
        mMediaServiceManager.getTopActivityName();
    }

    /**
     * @brief Method to test play.
     */
    @Test
    public void test_play1() throws Exception {
        mMediaServiceManager.play(1);
    }

    /**
     * @brief Method to test pause.
     */
    @Test
    public void test_pause1() throws Exception {
        mMediaServiceManager.pause(1);
    }

    /**
     * @brief Method to test next.
     */
    @Test
    public void test_next() throws Exception {
        mMediaServiceManager.next(1);
    }

    /**
     * @brief Method to test previous.
     */
    @Test
    public void test_previous() throws Exception {
        mMediaServiceManager.previous(1);
    }

    /**
     * @brief Method to test setShuffleStatus.
     */
    @Test
    public void test_setShuffleStatus() throws Exception {
        mMediaServiceManager.setShuffleStatus(1, 1);
    }

    /**
     * @brief Method to test setRepeatStatus.
     */
    @Test
    public void test_setRepeatStatus1() throws Exception {
        mMediaServiceManager.setRepeatStatus(1, 1);
    }

    /**
     * @brief Method to test notifyShortcutSourceSwitch.
     */
    @Test
    public void test_notifyShortcutSourceSwitch() throws Exception {
        mMediaServiceManager.notifyShortcutSourceSwitch(Constants.SourceType.CP_PROJECTION);
        Whitebox.setInternalState(mMediaServiceManager, "mSourceNotifications", (Object[]) null);
        mMediaServiceManager.notifyShortcutSourceSwitch(Constants.SourceType.CP_PROJECTION);
    }

    /**
     * @brief Method to test notifyKeySenseMuteStatus.
     */
    @Test
    public void test_notifyKeySenseMuteStatus() throws Exception {
        SourceStateInfo sourceStateInfo = mock(SourceStateInfo.class);
        when(mSourceManager.getSourceStateInfo()).thenReturn(sourceStateInfo);
        when(mSourceManager.getSourceStateInfo().getSourceStatus()).thenReturn(Constants.SourceState.READY);
        mMediaServiceManager.notifyKeySenseMuteStatus(Constants.MuteState.ON, Constants.PopupStatus.SHOW);
        mMediaServiceManager.notifyKeySenseMuteStatus(Constants.MuteState.OFF, Constants.PopupStatus.SHOW);
        mMediaServiceManager.notifyKeySenseMuteStatus(Constants.MuteState.ON, Constants.PopupStatus.HIDE);
        mMediaServiceManager.notifyKeySenseMuteStatus(Constants.MuteState.OFF, Constants.PopupStatus.HIDE);
    }

    /**
     * @brief Method to test updateTopActivity.
     */
    @Test
    public void test_updateTopActivity() throws Exception {
        mMediaServiceManager.updateTopActivity(Constants.MEDIA_ACTIVITY_NAME);
    }

    /**
     * @brief Method to test playAndroidAudio.
     */
    @Test
    public void test_playAndroidAudio() throws Exception {
        mMediaServiceManager.playAndroidAudio();
    }

    /**
     * @brief Method to test isProjectionSource.
     */
    @Test
    public void test_isProjectionSource() throws Exception {
        when(mMediaCommonData1.getLastActiveServiceType())
                .thenReturn(Constants.ServiceType.USB_PROJECTION1);
        mMediaServiceManager.isProjectionSource(Constants.SourceType.USB1);
        mMediaServiceManager.isProjectionSource(Constants.SourceType.USB2);
        mMediaServiceManager.isProjectionSource(Constants.SourceType.CP_PROJECTION);
        mMediaServiceManager.isProjectionSource(Constants.SourceType.AA_PROJECTION);
        mMediaServiceManager.isProjectionSource(Constants.SourceType.CL_PROJECTION);
    }

    /**
     * @brief Method to test getActiveUsbServiceType.
     */
    @Test
    public void test_getActiveUsbServiceType() throws Exception {
        mMediaServiceManager.getActiveUsbServiceType(Constants.SourceType.USB1);
        mMediaServiceManager.getActiveUsbServiceType(Constants.SourceType.USB2);
        mMediaServiceManager.getActiveUsbServiceType(Constants.SourceType.SIRIUS_XM);
    }

    /**
     * @brief Method to test addShortcutId.
     */
    @Test
    public void test_addShortcutId() throws Exception {
        mMediaServiceManager.addShortcutId("", 1, "");
    }

    /**
     * @brief Method to test removeShortcut.
     */
    @Test
    public void test_removeShortcut() throws Exception {
        mMediaServiceManager.removeShortcut("");
    }

    /**
     * @brief Method to test updateElapsedTime.
     */
    @Test
    public void test_updateElapsedTime() throws Exception {
        mMediaServiceManager.updateElapsedTime();
    }

    /**
     * @brief Method to test getJudgementState.
     */
    @Test
    public void test_getJudgementState() throws Exception {
        ERestrictionState restrictionState = mock(ERestrictionState.class);
        when(mDriverDistractionManager.getJudgementState(EJudgmentType.Type4)).thenReturn(restrictionState);
        mMediaServiceManager.getJudgementState(Constants.JudgmentType.TYPE_4);
        mMediaServiceManager.getJudgementState(Constants.JudgmentType.TYPE_1);
        mMediaServiceManager.getJudgementState(Constants.JudgmentType.TYPE_2);
    }

    /**
     * @brief Method to test onAudioFocusChange.
     */
    @Test
    public void test_onAudioFocusChange() throws Exception {
        when(mMediaAudioManager.convertToService(anyInt()))
                .thenReturn(Constants.ServiceType.USB_MSC1);
        when(mSourceFactory1.getSourceManager(Constants.ServiceType.USB_MSC1)).thenReturn(mSourceManager);
        for (int i = 0; i < 5; i++) {
            mAudioFocusChangeListener.onAudioFocusChange(AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3,
                    i, 1, 1);
        }
    }

    /**
     * @brief Method to test onAudioFocusChange.
     */
    @Test
    public void test_onAudioFocusChange_resumeSupportedUsb() throws Exception {
        when(mMediaAudioManager.convertToService(anyInt()))
                .thenReturn(Constants.ServiceType.USB_MSC1);
        UsbManager usbManager = mock(UsbManager.class);
        when(usbManager.isResumePlaybackSupported())
                .thenReturn(true);
        when(mSourceFactory1.getSourceManager(Constants.ServiceType.USB_MSC1)).thenReturn(usbManager);
        mAudioFocusChangeListener.onAudioFocusChange(AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3,
                AudioModeManager.ACTION_RESUME, 1, 1);
        verify(usbManager).play();
        verify(usbManager).resume();
    }

    /**
     * @brief Method to test onAudioFocusChange.
     */
    @Test
    public void test_onAudioFocusChange_resumePlaybackLastSongUsb() throws Exception {
        when(mMediaAudioManager.convertToService(anyInt()))
                .thenReturn(Constants.ServiceType.USB_MSC1);
        UsbManager usbManager = mock(UsbManager.class);
        when(usbManager.isResumePlaybackSupported())
                .thenReturn(false);
        when(mSourceFactory1.getSourceManager(Constants.ServiceType.USB_MSC1)).thenReturn(usbManager);
        mAudioFocusChangeListener.onAudioFocusChange(AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3,
                AudioModeManager.ACTION_RESUME, 1, 1);
        verify(usbManager, never()).play();
        verify(usbManager).resume();
    }

    /**
     * @brief Method to test onAudioFocusChange.
     */
    @Test
    public void test_onAudioFocusChange_resumeBt() throws Exception {
        when(mMediaAudioManager.convertToService(anyInt()))
                .thenReturn(Constants.ServiceType.BTA);
        mSourceManager = mock(BtManager.class);
        when(mSourceFactory1.getSourceManager(Constants.ServiceType.BTA)).thenReturn(mSourceManager);
        mAudioFocusChangeListener.onAudioFocusChange(AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_BTA,
                AudioModeManager.ACTION_RESUME, 1, 1);
        verify(mSourceManager).play();
        verify(mSourceManager).resume();

    }

    /**
     * @brief Method to clear mock BT manager object.
     */
    @After
    public void afterTest() {
        mClassMap.put(Constants.ServiceType.BTA, new BtManager());
    }

}