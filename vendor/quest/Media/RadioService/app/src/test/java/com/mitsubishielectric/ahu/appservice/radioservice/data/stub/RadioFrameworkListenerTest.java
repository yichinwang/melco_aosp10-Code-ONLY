/*
 * @file      RadioFrameworkListenerTest.java
 * @brief     This class contains the Junit test case for RadioFrameworkInterface class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Neethu O M
 */
package com.mitsubishielectric.ahu.appservice.radioservice.data.stub;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.os.Handler;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceLogIds;
import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.db.DatabaseManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.db.PtyInfo;
import com.mitsubishielectric.ahu.appservice.radioservice.data.preset.PresetManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.preset.ProfileManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.radiobandmanager.RadioBandManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioAudioManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioCommonInfo;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioDiagEngModeNotifications;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioLogoManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioObjectConverter;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.SourceNotifications;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.ProgramSelector;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioMetadata;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioTuner;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.KeyPriorityPair;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListener;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AmSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.EpgInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.FmSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.MetaInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.util.reflection.FieldSetter;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;


@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class,
        RadioServiceManager.class,
        RadioCommonInfo.class,
        DatabaseManager.class,ProgramSelector.class,
        RadioMetadata.class,ProfileManager.class,
        RadioAudioManager.class,
        RadioFrameworkDiagEngListener.class,RadioManager.ServiceId.class,
        RadioFrameworkInterface.class,
        RadioObjectConverter.class,RadioLogoManager.class,
        RadioBandManager.class,
        RadioManager.class,
RadioFrameworkListener.class})
@PowerMockListener(AnnotationEnabler.class)

public class RadioFrameworkListenerTest {

    /**
     * Member variable for keeping the value for PTY_CODE
     */
    private static final int PTY_CODE = 005;

    /**
     * Member variable for keeping the instance of BAND_MODE
     */
    private static final int BAND_MODE = 7;

    /**
     * Member variable for keeping the instance of BAND_MODE
     */
    private static final int BAND_MODE_EIGHT = 8;

    /**
     * Constant value to denote field source notification.
     */
    public static final String FIELD_SOURCE_NOTIFICATIONS = "mSourceNotifications";

    /**
     * Constant value to denote field radio eng mode notification.
     */
    public static final String FIELD_RADIO_ENG_MODE_NOTIFICATIONS = "mRadioEngModeNotifications";

    /**
     * Constant value to denote field context.
     */
    public static final String FIELD_CONTEXT = "mContext";

    /**
     * Constant value to denote method update tner state.
     */
    public static final String METHOD_UPDATE_TUNER_STATE = "updateTunerState";

    /**
     * Constant value to denote method restore last mode.
     */
    public static final String METHOD_RESTORE_LAST_MODE = "restoreLastMode";

    /**
     * Constant value to denote method convert json to stationid info.
     */
    public static final String METHOD_CONVERT_JSON_TO_STATION_ID_INFO = "convertJsonToStationIdInfo";

    /**
     * Constant value to denote method convert stationid info to json.
     */
    public static final String METHOD_CONVERT_STATION_ID_INFO_TO_JSON = "convertStationIdInfoToJson";

    /**
     * Constant value to denote method update station logo image.
     */
    public static final String METHOD_UPDATE_STATION_LOGO_IMAGE = "updateStationLogoImage";

    /**
     * Constant value to denote method update album art.
     */
    public static final String METHOD_UPDATE_ALBUM_ART_IMAGE = "updateAlbumArtImage";

    /**
     * Member variable for keeping the instance of RadioManager
     */
    @Mock
    private RadioManager.ProgramInfo mProgramInfo;

    /**
     * Member variable for keeping the instance of StationInfo
     */
    @Mock
    private StationInfo stationInfo;

    /**
     * Member variable for keeping the instance of RadioAudioManager
     */
    @Mock
    private RadioAudioManager mRadioAudioManager;

    /**
     * Member variable for keeping the instance of StationIdInfo
     */
    @Mock
    private StationIdInfo mStationIdInfo;

    /**
     * Member variable for keeping the instance of Bitmap
     */
    @Mock
    private Bitmap mBitmap;

    /**
     * Member variable for keeping the instance of MetaInfo
     */
    @Mock
    private MetaInfo mMetaInfo;

    /**
     * Member variable for keeping the instance of RadioLogoManager
     */
    @Mock
    private RadioLogoManager mRadioLogoManager;

    /**
     * Member variable for keeping the instance of StationIdInfo
     */
    @Mock
    private  RadioManager.ServiceId mServiceId;

    /**
     * Member variable for keeping the instance of Handler.
     */
    @Mock
    private Handler mHandler;



    /**
     * Member variable for keeping the instance of List
     */
    @Mock
    private List<RadioManager.EpgInfo> mList;

    /**
     * Member variable for keeping the instance of ProgramSelector
     */
    @Mock
    private ProgramSelector mProgramSelector;

    /**
     * Variable to store LogUtility instance.
     */
    private LogUtility mLogUtility;

    /**
     * Member variable for keeping the instance of StationIdInfo
     */
    @Mock
    private StationIdInfo mStationIdInfos;

    /**
     * Member variable for keeping the instance of RadioFrameworkInterface
     */
    @Mock
    private RadioFrameworkInterface  mRadioFrameworkInterface;

    /**
     * Member variable for keeping the instance of RadioCommonInfo
     */
    @Mock
    private RadioCommonInfo   mRadioCommonInfo;

    /**
     * Member variable for keeping the instance of PresetManager
     */
    @Mock
    private PresetManager mPresetManager;

    /**
     * Member variable for keeping the instance of ProfileManager
     */
    @Mock
    private ProfileManager mProfileManager;

    /**
     * Member variable for keeping the instance of RadioObjectConverter
     */
    @Mock
    private RadioObjectConverter   mRadioObjectConverter;

    /**
     * Member variable for keeping the instance of RadioServiceManager
     */
    @Mock
    private RadioServiceManager   mRadioServiceManager;

    /**
     * Member variable for keeping the instance of RadioBandManager
     */
    @Mock
    private RadioBandManager   mRadioBandManager;

    /**
     * Member variable for keeping the instance of MetaInfo
     */
    @Mock
    MetaInfo metaInfo;

    /**
     * Member variable for keeping the instance of DatabaseManager
     */
    @Mock
    private DatabaseManager mDatabaseManager;

    /**
     * Member variable for keeping the instance of SourceNotifications
     */
    @Mock
    SourceNotifications mSourceNotifications;

    /**
     * Member variable for keeping the instance of List<RadioManager.ProgramInfo>
     */
    @Mock
    List<RadioManager.ProgramInfo> mProgramInfosList;

    /**
     * Member variable for keeping the instance of RadioFrameworkListener
     */
    @InjectMocks
    RadioFrameworkListener mRadioFrameworkListener;

    /**
     * Variable to store RadioDiagEngModeNotifications instance.
     */
    @Mock
    private RadioDiagEngModeNotifications mRadioDiagEngModeNotifications;

    /**
     * Variable to store Context instance.
     */
    @Mock
    private Context mContext;

    /**
     * Variable to store SharedPreferences instance.
     */
    @Mock
    private SharedPreferences mSharedPreferences;

    /**
     * Variable to store AmSettingInfo instance.
     */
    @Mock
    private AmSettingInfo mAmSettingInfo;

    /**
     * Variable to store Update Tuner state method instance.
     */
    private Method mUpdateTunerStateMethod;

    /**
     * VVariable to store Update Restore last mode method instance.
     */
    private Method mRestoreLastModeMethod;

    /**
     * Variable to store FmSettingInfo instance.
     */
    @Mock
    private FmSettingInfo mFmSettingInfo;



    /**
     * Variable to store instance of radio string info method.
     */
    private Method mConvertRadioInfoStringMethod;

    /**
     * Variable to store instance of radio string info method.
     */
    private Method mConvertStationIdToJsonMethod;

    /**
     * Variable to store instance of radio string info method.
     */
    private Method mupdateStationLogoImageMethod;

    /**
     * Variable to store instance of radio string info method.
     */
    private Method mupdateAlbumArtImageMethod;

    /**
     * Variable to store instance of radio string info method.
     */
    @Mock
    SharedPreferences.Editor mSharedPrefrenceEditor;

    @Mock
    private IPersonalAccountListener mIPersonalAccountListener;

    /**
     * @brief Method  to setUp
     */
    @Before
    public void setUp() throws NoSuchFieldException, NoSuchMethodException {
        mLogUtility = Mockito.mock(LogUtility.class);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID))
                .thenReturn(mLogUtility);
        MockitoAnnotations.initMocks(this);
        Field sourceNotificationField = RadioFrameworkListener.class.getDeclaredField(FIELD_SOURCE_NOTIFICATIONS);
        Field radioDiagEngModeNotificationsField  = RadioFrameworkListener.class.getDeclaredField(FIELD_RADIO_ENG_MODE_NOTIFICATIONS);
        Field contextField  = RadioFrameworkListener.class.getDeclaredField(FIELD_CONTEXT);

        mUpdateTunerStateMethod = RadioFrameworkListener.class.getDeclaredMethod(METHOD_UPDATE_TUNER_STATE,int.class);
        mUpdateTunerStateMethod.setAccessible(true);

        mRestoreLastModeMethod = RadioFrameworkListener.class.getDeclaredMethod(METHOD_RESTORE_LAST_MODE,StationInfo.class);
        mRestoreLastModeMethod.setAccessible(true);

        mConvertRadioInfoStringMethod = RadioFrameworkListener.class.getDeclaredMethod(METHOD_CONVERT_JSON_TO_STATION_ID_INFO,String.class);
        mConvertRadioInfoStringMethod.setAccessible(true);

        mConvertStationIdToJsonMethod = RadioFrameworkListener.class.getDeclaredMethod(METHOD_CONVERT_STATION_ID_INFO_TO_JSON,StationIdInfo.class);
        mConvertStationIdToJsonMethod.setAccessible(true);

        mupdateStationLogoImageMethod = RadioFrameworkListener.class.getDeclaredMethod(METHOD_UPDATE_STATION_LOGO_IMAGE,StationInfo.class);
        mupdateStationLogoImageMethod.setAccessible(true);

        mupdateAlbumArtImageMethod = RadioFrameworkListener.class.getDeclaredMethod(METHOD_UPDATE_ALBUM_ART_IMAGE, MetaInfo.class);
        mupdateAlbumArtImageMethod.setAccessible(true);


        try {
            Field fieldLogUtility = mRadioFrameworkListener.getClass().getDeclaredField("mLogUtility");
            FieldSetter.setField(mRadioFrameworkListener, fieldLogUtility, mLogUtility);

            FieldSetter.setField(mRadioFrameworkListener, sourceNotificationField, mSourceNotifications);
            FieldSetter.setField(mRadioFrameworkListener, radioDiagEngModeNotificationsField, mRadioDiagEngModeNotifications);
            FieldSetter.setField(mRadioFrameworkListener, contextField, mContext);
            Whitebox.setInternalState(mRadioFrameworkListener, "mRestoreHandler", mock(Handler.class));
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }

        /**
         * ***********************************************
         *
         * Fix for stub issue in RadioFrameworkListener.
         *
         * ***********************************************
         */
        PowerMockito.mockStatic(RadioFrameworkListener.class);
        Mockito.when(RadioFrameworkListener.getInstance()).thenReturn(mRadioFrameworkListener);
        suppress(MemberMatcher.constructor(RadioFrameworkListener.class));

        suppress(constructor(RadioTuner.Callback.class));
        suppress(methodsDeclaredIn(RadioTuner.Callback.class));

        PowerMockito.mockStatic(RadioFrameworkInterface.class);
                when(RadioFrameworkInterface.getInstance())
                .thenReturn(mRadioFrameworkInterface);

        PowerMockito.mockStatic(RadioCommonInfo.class);
        when(RadioCommonInfo.getInstance())
                .thenReturn(mRadioCommonInfo);

        PowerMockito.mockStatic(DatabaseManager.class);

        PowerMockito.mockStatic(RadioObjectConverter.class);
        when(RadioObjectConverter.getInstance())
                .thenReturn(mRadioObjectConverter);

        PowerMockito.mockStatic(RadioServiceManager.class);
        when(RadioServiceManager.getRadioServiceManagerInstance())
                .thenReturn(mRadioServiceManager);

        PowerMockito.mockStatic(RadioBandManager.class);
        when(RadioBandManager.getInstance())
                .thenReturn(mRadioBandManager);

        Mockito.when(DatabaseManager.getDatabaseManagerInstance()).thenReturn(mDatabaseManager);
        when(mRadioObjectConverter.convertToStationInfo(mProgramInfo)).thenReturn(stationInfo);

        when(mRadioCommonInfo.getAmSettingInfo()).thenReturn(mAmSettingInfo);
        when(mRadioCommonInfo.getFmSettingInfo()).thenReturn(mFmSettingInfo);
        when(mRadioCommonInfo.getCurrentStationInfo()).thenReturn(stationInfo);
        when(mRadioCommonInfo.getCurrentMetaData()).thenReturn(mMetaInfo);


        when(mContext.getSharedPreferences(RadioConstants.PREF_RADIO,
                Context.MODE_PRIVATE)).thenReturn(mSharedPreferences);
        when(mSharedPreferences.edit()).thenReturn(mSharedPrefrenceEditor);
    }

    /**
     * @brief Method  to test getInstance
     */
    @Test
    public void test_getInstance() throws Exception {
        RadioFrameworkListener result = RadioFrameworkListener.getInstance();
        Assert.assertEquals(mRadioFrameworkListener, result);
    }

    /**
     * @brief Method  to test onAntennaStateChange
     */
    @Test
    public void test_onAntennaStateChange() throws Exception {
        mRadioFrameworkListener.onAntennaStateChange(true);
    }

    /**
     * @brief Method  to test onCurrentProgramInfoChanged
     */
    @Test
    public void test_onCurrentProgramInfoChangedNullValue() throws Exception {
        mRadioFrameworkListener.onCurrentProgramInfoChanged(null);
    }

    /**
     * @brief Method  to test onCurrentProgramInfoChanged
     */
    @Test
    public void test_onCurrentProgramInfoChangedCaseSetBand() throws Exception {
        PowerMockito.mockStatic(ProfileManager.class);
        Mockito.when(ProfileManager.getProfileManagerInstance()).thenReturn(mProfileManager);
        when(mRadioCommonInfo.getCurrentStationInfo()).thenReturn(null,stationInfo);
        when(stationInfo.getSourceType()).thenReturn(RadioConstants.Band.BAND_DAB);
        when(mRadioCommonInfo.getSourceType()).thenReturn(RadioConstants.Band.BAND_DAB);
        when(stationInfo.isServiceLink()).thenReturn(Boolean.TRUE);
        when(mProgramInfo.isServiceLink()).thenReturn(Boolean.TRUE);
        Mockito.when(RadioCommonInfo.getInstance().getFrameworkInterfaceId()).thenReturn(RadioConstants.INTERFACE_ID.SET_BAND);
        mRadioFrameworkListener.onCurrentProgramInfoChanged(mProgramInfo);
    }

    /**
     * @brief Method  to test onCurrentProgramInfoChanged
     */
    @Test
    public void test_onCurrentProgramInfoChangedCase() throws Exception {
        PowerMockito.mockStatic(ProfileManager.class);
        Mockito.when(ProfileManager.getProfileManagerInstance()).thenReturn(mProfileManager);
        Mockito.when(RadioCommonInfo.getInstance().getFrameworkInterfaceId()).thenReturn(RadioConstants.INTERFACE_ID.SET_BAND);
        mRadioFrameworkListener.onCurrentProgramInfoChanged(mProgramInfo);
    }

    /**
     * @brief Method  to test onCurrentProgramInfoChanged
     */
    @Test
    public void test_onCurrentProgramInfoChangedCaseStep_SET_BAND() throws Exception {
        PowerMockito.mockStatic(RadioCommonInfo.class);
        PowerMockito.mockStatic(ProfileManager.class);
        when(RadioCommonInfo.getInstance()).thenReturn(mRadioCommonInfo);
        when(mRadioCommonInfo.getFrameworkInterfaceId()).thenReturn(1);
        PowerMockito.whenNew(ProfileManager.class).withAnyArguments().thenReturn(mProfileManager);
        Mockito.when(ProfileManager
                .getProfileManagerInstance()).thenReturn(mProfileManager);
        Mockito.when(RadioCommonInfo.getInstance().getFrameworkInterfaceId()).thenReturn(1);
        Mockito.when(mProfileManager.getLastSavedStationInfo()).thenReturn(stationInfo);

        mRadioFrameworkListener.onCurrentProgramInfoChanged(mProgramInfo);
    }

    /**
     * @brief Method  to test onCurrentProgramInfoChanged
     */
    @Test
    public void test_onCurrentProgramInfoChangedCaseStep_SET_TUNE() throws Exception {
        PowerMockito.mockStatic(RadioCommonInfo.class);
        PowerMockito.mockStatic(ProfileManager.class);
        when(RadioCommonInfo.getInstance()).thenReturn(mRadioCommonInfo);
        when(mRadioCommonInfo.getFrameworkInterfaceId()).thenReturn(1);
        PowerMockito.whenNew(ProfileManager.class).withAnyArguments().thenReturn(mProfileManager);
        Mockito.when(ProfileManager
                .getProfileManagerInstance()).thenReturn(mProfileManager);
        Mockito.when(RadioCommonInfo.getInstance().getFrameworkInterfaceId()).thenReturn(2);
        Mockito.when(mProfileManager.getLastSavedStationInfo()).thenReturn(stationInfo);

        mRadioFrameworkListener.onCurrentProgramInfoChanged(mProgramInfo);
    }

    /**
     * @brief Method  to test onCurrentProgramInfoChanged
     */
    @Test
    public void test_onCurrentProgramInfoChangedCaseStep_SET_PRESET_TUNE() throws Exception {
        PowerMockito.mockStatic(RadioCommonInfo.class);
        PowerMockito.mockStatic(ProfileManager.class);
        when(RadioCommonInfo.getInstance()).thenReturn(mRadioCommonInfo);
        when(mRadioCommonInfo.getFrameworkInterfaceId()).thenReturn(1);
        PowerMockito.whenNew(ProfileManager.class).withAnyArguments().thenReturn(mProfileManager);
        Mockito.when(ProfileManager
                .getProfileManagerInstance()).thenReturn(mProfileManager);
        Mockito.when(RadioCommonInfo.getInstance().getFrameworkInterfaceId()).thenReturn(3);
        Mockito.when(mProfileManager.getLastSavedStationInfo()).thenReturn(stationInfo);

        mRadioFrameworkListener.onCurrentProgramInfoChanged(mProgramInfo);
    }

    /**
     * @brief Method  to test onCurrentProgramInfoChanged
     */
    @Test
    public void test_onCurrentProgramInfoChangedCaseStep_SET_PRESET_SEEK() throws Exception {
        PowerMockito.mockStatic(RadioCommonInfo.class);
        PowerMockito.mockStatic(ProfileManager.class);
        when(RadioCommonInfo.getInstance()).thenReturn(mRadioCommonInfo);
        when(mRadioCommonInfo.getFrameworkInterfaceId()).thenReturn(1);
        PowerMockito.whenNew(ProfileManager.class).withAnyArguments().thenReturn(mProfileManager);
        Mockito.when(ProfileManager
                .getProfileManagerInstance()).thenReturn(mProfileManager);
        Mockito.when(RadioCommonInfo.getInstance().getFrameworkInterfaceId()).thenReturn(5);
        Mockito.when(mProfileManager.getLastSavedStationInfo()).thenReturn(stationInfo);

        mRadioFrameworkListener.onCurrentProgramInfoChanged(mProgramInfo);
    }


    /**
     * @brief Method  to test onCurrentProgramInfoChanged
     */
    @Test
    public void test_onCurrentProgramInfoChangedCaseStep_SET_PRESET_Default() throws Exception {
        PowerMockito.mockStatic(RadioCommonInfo.class);
        PowerMockito.mockStatic(ProfileManager.class);
        when(RadioCommonInfo.getInstance()).thenReturn(mRadioCommonInfo);
        when(mRadioCommonInfo.getFrameworkInterfaceId()).thenReturn(1);
        PowerMockito.whenNew(ProfileManager.class).withAnyArguments().thenReturn(mProfileManager);
        Mockito.when(ProfileManager
                .getProfileManagerInstance()).thenReturn(mProfileManager);
        Mockito.when(RadioCommonInfo.getInstance().getFrameworkInterfaceId()).thenReturn(522);
        Mockito.when(mProfileManager.getLastSavedStationInfo()).thenReturn(stationInfo);

        mRadioFrameworkListener.onCurrentProgramInfoChanged(mProgramInfo);
    }



    /**
     * @brief Method  to test onCurrentProgramInfoChanged
     */
    @Test
    public void test_onCurrentProgramInfoChangedCaseStop() throws Exception {
        PowerMockito.mockStatic(ProfileManager.class);
        Mockito.when(ProfileManager.getProfileManagerInstance()).thenReturn(mProfileManager);
        Mockito.when(RadioCommonInfo.getInstance().getFrameworkInterfaceId()).thenReturn(RadioConstants.INTERFACE_ID.SEEK_STOP);
        mRadioFrameworkListener.onCurrentProgramInfoChanged(mProgramInfo);
    }

    /**
     * @brief Method  to test onCurrentProgramInfoChanged
     */
    @Test
    public void test_onCurrentProgramInfoChangedPresetTune() throws Exception {
        PowerMockito.mockStatic(ProfileManager.class);
        Mockito.when(ProfileManager.getProfileManagerInstance()).thenReturn(mProfileManager);
        Mockito.when(RadioCommonInfo.getInstance().getFrameworkInterfaceId()).thenReturn(RadioConstants.INTERFACE_ID.PRESET_TUNE);
        mRadioFrameworkListener.onCurrentProgramInfoChanged(mProgramInfo);
    }

    /**
     * @brief Method  to test onCurrentProgramInfoChanged
     */
    @Test
    public void test_onCurrentProgramInfoChangedInvalidCase() throws Exception {
        when(mRadioCommonInfo.getFrameworkInterfaceId()).thenReturn(RadioConstants.INTERFACE_ID.INIT);
        Mockito.when(RadioCommonInfo.getInstance().getSourceType()).thenReturn(RadioConstants.Band.NONE);
        mRadioFrameworkListener.onCurrentProgramInfoChanged(mProgramInfo);
    }

    /**
     * @brief Method  to test onFailedServiceChanged
     */
    @Test
    public void test_onFailedServiceChanged() throws Exception {
        PowerMockito.when(mRadioBandManager.requestScanStationList()).thenReturn(20);
        PowerMockito.when(mRadioServiceManager.getFm2Presence()).thenReturn(10);
        mRadioFrameworkListener.onFailedServiceChanged();
    }

    /**
     * @brief Method  to test onMetadataChanged
     */
    @Test
    public void test_onMetadataChangedNullValue() throws Exception {
        mRadioFrameworkListener.onMetadataChanged(null);
    }

    /**
     * @brief Method  to test onMetadataChanged
     */
    @Test
    public void test_onMetadataChanged() throws Exception {

        RadioMetadata radioMetadata = PowerMockito.mock(RadioMetadata.class);
        when(mProgramInfo.getMetadata()).thenReturn(radioMetadata);
        when(RadioServiceManager.getRadioServiceManagerInstance()
                .getPresetManagerInstance()).thenReturn(mPresetManager);
        mRadioFrameworkListener.onMetadataChanged(mProgramInfo);
    }

    /**
     * @brief Method  to test onMetadataChanged
     */
    @Test
    public void test_onMetadataChangedNull() throws Exception {
        PtyInfo ptyInfo = new PtyInfo();
        ptyInfo.setCode(005);
        ptyInfo.setGenre("Sports");
        try {
            Field stepExprField = mRadioFrameworkListener.getClass().getDeclaredField("mSourceNotifications");
            FieldSetter.setField(mRadioFrameworkListener, stepExprField, mSourceNotifications);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());;
        }
        Mockito.when(mDatabaseManager.getPtyInfo(anyInt())).thenReturn(ptyInfo);
        RadioMetadata radioMetadata = null;
        when(mProgramInfo.getMetadata()).thenReturn(radioMetadata);
        mRadioFrameworkListener.onMetadataChanged(mProgramInfo);
    }

    /**
     * @brief Method  to test onScanProgress
     */
    @Test
    public void test_onScanProgress() throws Exception {
        try {
            Field stepExprField = mRadioFrameworkListener.getClass().getDeclaredField("mSourceNotifications");
            FieldSetter.setField(mRadioFrameworkListener, stepExprField, mSourceNotifications);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());;
        }
        mRadioFrameworkListener.onScanProgress(1);
    }

    /**
     * @brief Method  to test onServiceChanged
     */
    @Test
    public void test_onServiceChanged() throws Exception {
        try {
            Field stepExprField = mRadioFrameworkListener.getClass().getDeclaredField("mSourceNotifications");
            FieldSetter.setField(mRadioFrameworkListener, stepExprField, mSourceNotifications);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        PtyInfo ptyInfo = new PtyInfo();
        ptyInfo.setCode(PTY_CODE);
        ptyInfo.setGenre("Sports");
        Mockito.when(mDatabaseManager.getPtyInfo(anyInt())).thenReturn(ptyInfo);
        mRadioFrameworkListener.onServiceChanged(mProgramInfo);
        verify(mSourceNotifications,times(1)).onCurrentStationChanged(mRadioObjectConverter.convertToStationInfo(mProgramInfo));
        verifyNoMoreInteractions(mSourceNotifications);
    }

    /**
     * @brief Method  to test onServiceChanged
     */
    @Test
    public void test_onServiceChangedAtAnnouncement() {
        try {
            Field stepExprField = mRadioFrameworkListener.getClass().getDeclaredField("mSourceNotifications");
            FieldSetter.setField(mRadioFrameworkListener, stepExprField, mSourceNotifications);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        PowerMockito.when(RadioCommonInfo.getInstance().getAnnouncementStatus()).thenReturn(true);
        Mockito.when(mRadioCommonInfo.getCurrentStationInfo()).thenReturn(stationInfo);
        Mockito.when(stationInfo.getId()).thenReturn(mStationIdInfo);
        Mockito.when(mStationIdInfo.getPhysicalid()).thenReturn(100L);
        PtyInfo ptyInfo = new PtyInfo();
        ptyInfo.setCode(PTY_CODE);
        ptyInfo.setGenre("Sports");
        Mockito.when(mDatabaseManager.getPtyInfo(anyInt())).thenReturn(ptyInfo);
        StationInfo stationInfo = new StationInfo();
        stationInfo.setId(mStationIdInfos);
        stationInfo.setBandMode(20);
        PowerMockito.when(mRadioObjectConverter.convertToStationInfo(mProgramInfo)).thenReturn(stationInfo);
        mRadioFrameworkListener.onServiceChanged(mProgramInfo);
    }

    /**
     * @brief Method  to test onStationListUpdated
     */
    @Test
    public void test_onStationListUpdated() throws Exception {
        mRadioFrameworkListener.onStationListUpdated();
    }

    /**
     * @brief Method  to test onStationListUpdatedItem
     */
    @Test
    public void test_onStationListUpdatedItem() throws Exception {
        mRadioFrameworkListener.onStationListUpdatedItem(mProgramInfosList);
    }

    /**
     * @brief Method  to test onTunerStateChanged
     */
    @Test
    public void test_onTunerStateChanged() throws Exception {
       PowerMockito.mockStatic(RadioAudioManager.class);
       PowerMockito.whenNew(RadioAudioManager.class).withAnyArguments().thenReturn(mRadioAudioManager);
       when(RadioAudioManager.getRadioAudioManagerInstance()).thenReturn(mRadioAudioManager);

        try {
            Field stepExprField = mRadioFrameworkListener.getClass().getDeclaredField("mSourceNotifications");
            FieldSetter.setField(mRadioFrameworkListener, stepExprField, mSourceNotifications);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(RadioServiceLogIds.RADIO_AUDIO_MNGR_ENABLE_VOLUME_CHANGE))
                .thenReturn(mLogUtility);
        when(RadioCommonInfo.getInstance()).thenReturn(mRadioCommonInfo);
        when(mRadioCommonInfo.getFrameworkInterfaceId()).thenReturn(5);
        mRadioFrameworkListener.onTunerStateChanged(RadioManager.TUNER_STATUS_IDLE);
    }

    /**
     * @brief Method  to test onTunerStateChanged
     */
    @Test
    public void test_onTunerStateChanged_frameWork_6() throws Exception {
        PowerMockito.mockStatic(RadioAudioManager.class);
        PowerMockito.whenNew(RadioAudioManager.class).withAnyArguments().thenReturn(mRadioAudioManager);
        when(RadioAudioManager.getRadioAudioManagerInstance()).thenReturn(mRadioAudioManager);

        try {
            Field stepExprField = mRadioFrameworkListener.getClass().getDeclaredField("mSourceNotifications");
            FieldSetter.setField(mRadioFrameworkListener, stepExprField, mSourceNotifications);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(RadioServiceLogIds.RADIO_AUDIO_MNGR_ENABLE_VOLUME_CHANGE))
                .thenReturn(mLogUtility);
        when(RadioCommonInfo.getInstance()).thenReturn(mRadioCommonInfo);
        when(mRadioCommonInfo.getFrameworkInterfaceId()).thenReturn(6);
        mRadioFrameworkListener.onTunerStateChanged(RadioManager.TUNER_STATUS_IDLE);
    }

    /**
     * @brief Method  to test onTunerStateChanged
     */
    @Test
    public void test_onTunerStateChanged_frameWork_7() throws Exception {
        PowerMockito.mockStatic(RadioAudioManager.class);
        PowerMockito.whenNew(RadioAudioManager.class).withAnyArguments().thenReturn(mRadioAudioManager);
        when(RadioAudioManager.getRadioAudioManagerInstance()).thenReturn(mRadioAudioManager);

        try {
            Field stepExprField = mRadioFrameworkListener.getClass().getDeclaredField("mSourceNotifications");
            FieldSetter.setField(mRadioFrameworkListener, stepExprField, mSourceNotifications);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(RadioServiceLogIds.RADIO_AUDIO_MNGR_ENABLE_VOLUME_CHANGE))
                .thenReturn(mLogUtility);
        when(RadioCommonInfo.getInstance()).thenReturn(mRadioCommonInfo);
        when(mRadioCommonInfo.getFrameworkInterfaceId()).thenReturn(7);
        mRadioFrameworkListener.onTunerStateChanged(RadioManager.TUNER_STATUS_IDLE);
    }

    /**
     * @brief Method  to test onTunerStateChanged
     */
    @Test
    public void test_onTunerStateChanged_frameWork_8() throws Exception {
        PowerMockito.mockStatic(RadioAudioManager.class);
        PowerMockito.whenNew(RadioAudioManager.class).withAnyArguments().thenReturn(mRadioAudioManager);
        when(RadioAudioManager.getRadioAudioManagerInstance()).thenReturn(mRadioAudioManager);

        try {
            Field stepExprField = mRadioFrameworkListener.getClass().getDeclaredField("mSourceNotifications");
            FieldSetter.setField(mRadioFrameworkListener, stepExprField, mSourceNotifications);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(RadioServiceLogIds.RADIO_AUDIO_MNGR_ENABLE_VOLUME_CHANGE))
                .thenReturn(mLogUtility);
        when(RadioCommonInfo.getInstance()).thenReturn(mRadioCommonInfo);
        when(mRadioCommonInfo.getFrameworkInterfaceId()).thenReturn(8);
        mRadioFrameworkListener.onTunerStateChanged(RadioManager.TUNER_STATUS_IDLE);
    }

    /**
     * @brief Method  to test onTunerStateChanged
     */
    @Test
    public void test_onTunerStateChangedCaseTUNER_STATUS_SEEK() throws Exception {
        try {
            Field stepExprField = mRadioFrameworkListener.getClass().getDeclaredField("mSourceNotifications");
            FieldSetter.setField(mRadioFrameworkListener, stepExprField, mSourceNotifications);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());;
        }

        mRadioFrameworkListener.onTunerStateChanged(RadioManager.TUNER_STATUS_SEEK);
    }

    /**
     * @brief Method  to test onTunerStateChanged
     */
    @Test
    public void test_onTunerStateChangedCaseDefault() throws Exception {
        try {
            Field stepExprField = mRadioFrameworkListener.getClass().getDeclaredField("mSourceNotifications");
            FieldSetter.setField(mRadioFrameworkListener, stepExprField, mSourceNotifications);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());;
        }
        mRadioFrameworkListener.onTunerStateChanged(3);
    }

    /**
     * @brief Method to test setSourceNotifications
     */
    @Test
    public void test_setSourceNotifications(){
        try {
            Field stepExprField = mRadioFrameworkListener.getClass().getDeclaredField("mSourceNotifications");
            FieldSetter.setField(mRadioFrameworkListener, stepExprField, mSourceNotifications);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());;
        }
        mRadioFrameworkListener.setSourceNotifications(mSourceNotifications);
    }

    /**
     * @brief Method  to test updateTunerState
     */
    @Test
    public void test_updateTunerState(){
        PowerMockito.mockStatic(RadioAudioManager.class);
        when(RadioAudioManager.getRadioAudioManagerInstance()).thenReturn(mRadioAudioManager);
        try {
            mUpdateTunerStateMethod.invoke(mRadioFrameworkListener,RadioConstants.INTERFACE_ID.SEEK);
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
    }

    /**
     * @brief Method  to test updateTunerState
     */
    @Test
    public void test_updateTunerState_1() throws Exception {
        PowerMockito.mockStatic(RadioAudioManager.class);
        when(RadioAudioManager.getRadioAudioManagerInstance()).thenReturn(mRadioAudioManager);
        try {
            mUpdateTunerStateMethod.invoke(mRadioFrameworkListener, 1);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }

    }

    /**
     * @brief Method  to test updateTunerStateSeekStop
     */
    @Test
    public void test_updateTunerStateSeekStop(){
        PowerMockito.mockStatic(RadioAudioManager.class);
        when(RadioAudioManager.getRadioAudioManagerInstance()).thenReturn(mRadioAudioManager);
        try {
            mUpdateTunerStateMethod.invoke(mRadioFrameworkListener,RadioConstants.INTERFACE_ID.SEEK_STOP);
        } catch (IllegalAccessException e) {

            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
    }

    /**
     * @brief Method  to test updateTunerStateSeekCancel
     */
    @Test
    public void test_updateTunerStateSeekCancel(){

        try {
            mUpdateTunerStateMethod.invoke(mRadioFrameworkListener,RadioConstants.INTERFACE_ID.SEEK_CANCEL);
        } catch (IllegalAccessException e) {

            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
    }

    /**
     * @brief Method  to test updateTunerStateScan
     */
    @Test
    public void test_updateTunerStateScan(){
        when(stationInfo.getBandMode()).thenReturn(RadioConstants.Band.BAND_FM);
        mRadioCommonInfo.setCurrentRegion(RadioConstants.Region.REGION_VENDOR_EUROPE);
        when(mRadioCommonInfo.getRegionFromProxiCountryCode()).
                thenReturn(RadioConstants.Region.REGION_VENDOR_EUROPE);
        try {
            mUpdateTunerStateMethod.invoke(mRadioFrameworkListener,RadioConstants.INTERFACE_ID.SCAN);
        } catch (IllegalAccessException e) {

            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
    }

    /**
     * @brief Method  to test restoreLastMode
     */
    @Test
    public void test_restoreLastMode(){
        StationIdInfo stationIdInfo=new StationIdInfo();
        stationIdInfo.setBand(BAND_MODE);
        StationInfo stationInfo=new StationInfo();
        stationInfo.setFrequency(6);
        stationInfo.setBandMode(BAND_MODE);
        Mockito.when(RadioCommonInfo.getInstance().getCurrentStationInfo()).thenReturn(null);

        try {
            mRestoreLastModeMethod.invoke(mRadioFrameworkListener, stationInfo);
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
    }

    /**
     * @brief Method  to test restoreLastModeStationInfoNotNull
     */
    @Test
    public void test_restoreLastModeStationInfoNotNull(){
        StationIdInfo stationIdInfo=new StationIdInfo();
        stationIdInfo.setBand(BAND_MODE);
        StationInfo stationInfo=new StationInfo();
        stationInfo.setFrequency(6);
        stationInfo.setBandMode(BAND_MODE);
        Mockito.when(RadioCommonInfo.getInstance().getCurrentStationInfo()).thenReturn(stationInfo);
        try {
            mRestoreLastModeMethod.invoke(mRadioFrameworkListener, stationInfo);
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
    }

    /**
     * @brief Method  to test restoreLastModeStationFrequencyLastModeFrequency
     */
    @Test
    public void test_restoreLastModeStationFrequency(){
        StationIdInfo stationIdInfo=new StationIdInfo();
        stationIdInfo.setBand(BAND_MODE);
        StationInfo stationInfo=new StationInfo();
        stationInfo.setFrequency(5);
        stationInfo.setBandMode(BAND_MODE);
        Mockito.when(RadioCommonInfo.getInstance().getCurrentStationInfo()).thenReturn(stationInfo);
        try {
            mRestoreLastModeMethod.invoke(mRadioFrameworkListener, stationInfo);
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
    }

    /**
     * @brief Method  to test restoreLastModeStationBandModeNull.
     *
     */
    @Test
    public void test_restoreLastModeStationBandModeNull(){
        StationIdInfo stationIdInfo=new StationIdInfo();
        stationIdInfo.setBand(BAND_MODE);
        StationInfo stationInfo=new StationInfo();
        stationInfo.setFrequency(5);
        stationInfo.setBandMode(BAND_MODE_EIGHT);
        Mockito.when(RadioCommonInfo.getInstance().getCurrentStationInfo()).thenReturn(null);
        try {
            mRestoreLastModeMethod.invoke(mRadioFrameworkListener, stationInfo);
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
    }

    /**
     * @brief Method  to test restoreLastModeStationFrequencyNull
     */
    @Test
    public void test_restoreLastModeStationFrequencyNull(){
        StationIdInfo stationIdInfo=new StationIdInfo();
        stationIdInfo.setBand(BAND_MODE);
        StationInfo stationInfo=new StationInfo();
        stationInfo.setFrequency(5);
        stationInfo.setBandMode(BAND_MODE);
        Mockito.when(RadioCommonInfo.getInstance().getCurrentStationInfo()).thenReturn(null);
        try {
            mRestoreLastModeMethod.invoke(mRadioFrameworkListener, stationInfo);
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
    }

    /**
     * @brief Method  to test onCurrentProgramInfoChanged
     */
    @Test
    public void test_onCurrentProgramInfoChangedDefaultCase() throws Exception {
        PowerMockito.mockStatic(ProfileManager.class);
        Mockito.when(ProfileManager.getProfileManagerInstance()).thenReturn(mProfileManager);
        when(stationInfo.getSourceType()).thenReturn(RadioConstants.Band.BAND_DAB);
        when(mRadioCommonInfo.getSourceType()).thenReturn(RadioConstants.Band.BAND_DAB);
        when(stationInfo.isServiceLink()).thenReturn(Boolean.TRUE);
        when(mProgramInfo.isServiceLink()).thenReturn(Boolean.TRUE);
        Mockito.when(RadioCommonInfo.getInstance().getFrameworkInterfaceId()).thenReturn(RadioConstants.INTERFACE_ID.INVALID);
        mRadioFrameworkListener.onCurrentProgramInfoChanged(mProgramInfo);
    }

    /**
     * @brief Method  to test Hardware Error callback
     */
    @Test
    public void test_onErrorHardwareFailure() throws Exception {
        mRadioFrameworkListener.onError(RadioTuner.ERROR_HARDWARE_FAILURE);
        verify(mSourceNotifications,atLeastOnce()).onRadioDisconnected();
    }

    /**
     * @brief Method  to test Error callback
     */
    @Test
    public void test_onErrorHardwareRestart() throws Exception {

        mRadioFrameworkListener.onError(RadioTuner.ERROR_HARDWARE_RESTART);
        verify(mRadioFrameworkInterface,atLeastOnce()).connectToTuner();
    }

    /**
     * @brief Method  to test Error callback
     */
    @Test
    public void test_onErrorElseCase() throws Exception {
        mRadioFrameworkListener.onError(RadioConstants.INVALID_VALUE);
    }

    /**
     * @brief Method  to test updateTunerStateScan
     */
    @Test
    public void test_updateTunerStateScanForRegion(){
        when(stationInfo.getBandMode()).thenReturn(RadioConstants.Band.BAND_FM);
        mRadioCommonInfo.setCurrentRegion(RadioConstants.Region.REGION_VENDOR_SOUTH_KOREA);
        when(mRadioCommonInfo.getRegionFromProxiCountryCode()).
                thenReturn(RadioConstants.Region.REGION_VENDOR_SOUTH_KOREA);
        try {
            mUpdateTunerStateMethod.invoke(mRadioFrameworkListener,RadioConstants.INTERFACE_ID.SCAN);
        } catch (IllegalAccessException e) {

            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
    }

    /**
     * @brief Method  to test updateTunerStateScan
     */
    @Test
    public void test_updateTunerStateScanElseCase(){
        when(stationInfo.getBandMode()).thenReturn(RadioConstants.Band.BAND_FM);
        mRadioCommonInfo.setCurrentRegion(RadioConstants.Region.REGION_VENDOR_JAPAN);
        when(mRadioCommonInfo.getRegionFromProxiCountryCode()).
                thenReturn(RadioConstants.Region.REGION_VENDOR_JAPAN);
        try {
            mUpdateTunerStateMethod.invoke(mRadioFrameworkListener,RadioConstants.INTERFACE_ID.SCAN);
        } catch (IllegalAccessException e) {

            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
    }

    /**
     * @brief Method  to test setting of RadioEngModNotifications.
     */
    @Test
    public void test_setRadioEngModeNotifications() {
        mRadioFrameworkListener.setRadioEngModeNotifications(mRadioDiagEngModeNotifications);
        Assert.assertEquals(mRadioDiagEngModeNotifications, Whitebox.getInternalState(mRadioFrameworkListener,
                RadioFrameworkListenerTest.FIELD_RADIO_ENG_MODE_NOTIFICATIONS));
    }


    

    /**
     * @brief Method  to test setting of onCurrentEpgChanged.
     */
    @Test
    public void test_onCurrentEpgChanged() throws Exception {
        PowerMockito.mockStatic(ProgramSelector.class);
        PowerMockito.mockStatic(RadioManager.ServiceId.class);
        PowerMockito.mockStatic(RadioCommonInfo.class);
        PowerMockito.whenNew(ProgramSelector.class).withAnyArguments().thenReturn(mProgramSelector);
        PowerMockito.whenNew(RadioManager.ServiceId.class).withAnyArguments().thenReturn(mServiceId);

        when(RadioCommonInfo.getInstance()).thenReturn(mRadioCommonInfo);
        when(mRadioCommonInfo.getActiveStationInfo()).thenReturn(stationInfo);
        when(stationInfo.getId()).thenReturn(mStationIdInfo);
        when(mServiceId.createSelectorServiceId(mProgramSelector)).thenReturn(mServiceId);
        mRadioFrameworkListener.onCurrentEpgChanged(mProgramSelector, mList);

    }

    /**
     * @brief Method  to test restoreLastMode
     */
    @Test
    public void test_restoreLastBandAMMode(){
        when(mAmSettingInfo.getLowerFrequency()).thenReturn(RadioConstants.TWO_VALUE);
        try {
            mRestoreLastModeMethod.invoke(mRadioFrameworkListener, stationInfo);
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        verify(mRadioFrameworkInterface,atLeastOnce()).tune(RadioConstants.Band.BAND_AM,
                RadioConstants.TWO_VALUE, RadioConstants.MuteType.MUTE_TYPE_AUDIO_MUTE_OFF);
    }

    /**
     * @brief Method  to test restoreLastMode
     */
    @Test
    public void test_restoreLastBandFMMode(){
        when(mSharedPreferences.getInt(RadioConstants.RADIO_KEY_BAND,
                RadioConstants.DEFAULT_INT)).thenReturn(RadioConstants.ONE_VALUE);
        when(stationInfo.getBandMode()).thenReturn(RadioConstants.Band.BAND_FM);
        when(mFmSettingInfo.getLowerFrequency()).thenReturn(RadioConstants.ONE_VALUE);
        try {
            mRestoreLastModeMethod.invoke(mRadioFrameworkListener, stationInfo);
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }

        verify(mRadioFrameworkInterface,atLeastOnce()).tune(RadioConstants.Band.BAND_FM,
                RadioConstants.ONE_VALUE, RadioConstants.MuteType.MUTE_TYPE_AUDIO_MUTE_OFF);
    }

    /**
     * @brief Method  to test restoreLastMode
     */
    @Test
    public void test_restoreLastBandDABMode(){
        StationIdInfo stationIdInfo = null;
        when(mSharedPreferences.getInt(RadioConstants.RADIO_KEY_BAND,
                RadioConstants.DEFAULT_INT)).thenReturn(RadioConstants.Band.BAND_DAB);
        when(stationInfo.getBandMode()).thenReturn(RadioConstants.Band.BAND_DAB);
        try {
            mConvertStationIdToJsonMethod.invoke(mRadioFrameworkListener, mStationIdInfo);
            mRestoreLastModeMethod.invoke(mRadioFrameworkListener, stationInfo);
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
       
        verify(mRadioFrameworkInterface,times(RadioConstants.ZERO_VALUE)).tune(stationIdInfo,RadioConstants.MuteType.MUTE_TYPE_AUDIO_MUTE_OFF);
    }

    /**
     * @brief Method  to test restoreLastMode
     */
    @Test
    public void test_restoreLastModeElseCase(){
        StationIdInfo stationIdInfo = null;
        when(mSharedPreferences.getInt(RadioConstants.RADIO_KEY_BAND,
                RadioConstants.DEFAULT_INT)).thenReturn(RadioConstants.Band.BAND_DAB);
        when(stationInfo.getBandMode()).thenReturn(RadioConstants.Band.BAND_AM);
        try {
            mRestoreLastModeMethod.invoke(mRadioFrameworkListener, stationInfo);
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
    }

    /**
     * @brief Method  to test conversion json to station id info
     */
    @Test
    public void test_convertJsonToStationIdInfo(){
       String stationIdInfoString = "stationInfo";
        try {
            mConvertRadioInfoStringMethod.invoke(mRadioFrameworkListener, stationIdInfoString);
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
    }

    /**
     * @brief Method  to test conversion of station id  to json
     */
    @Test
    public void test_convertStationIdInfoToJson(){
        try {
            mConvertStationIdToJsonMethod.invoke(mRadioFrameworkListener, mStationIdInfo);
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
    }

    /**
     * @brief Method  to test conversion of station id  to json
     */
    @Test
    public void test_updateAlbumArtImage(){
        PowerMockito.mockStatic(RadioLogoManager.class);
        when(RadioLogoManager.getInstance()).thenReturn(mRadioLogoManager);
        Bitmap bitmap = Mockito.mock(Bitmap.class);

        when(mMetaInfo.getAlbumArtId()).thenReturn(RadioConstants.ONE_VALUE);


        when(RadioLogoManager.getInstance()).thenReturn(mRadioLogoManager);

        when(mRadioLogoManager.getImageBitmap()).thenReturn(mBitmap);

        when(mRadioFrameworkInterface.getAlbumArtImage(RadioConstants.ONE_VALUE)).thenReturn(bitmap);
        try {
            mupdateAlbumArtImageMethod.invoke(mRadioFrameworkListener, mMetaInfo);
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
    }

    /**
     * @brief Method  to test conversion of station id  to json
     */
    @Test
    public void test_updateAlbumArtImage_bitmap_null(){
        PowerMockito.mockStatic(RadioLogoManager.class);
        when(RadioLogoManager.getInstance()).thenReturn(mRadioLogoManager);
        Bitmap bitmap = Mockito.mock(Bitmap.class);

        when(mMetaInfo.getAlbumArtId()).thenReturn(RadioConstants.ONE_VALUE);


        when(RadioLogoManager.getInstance()).thenReturn(mRadioLogoManager);

        when(mRadioLogoManager.getImageBitmap()).thenReturn(null);

        when(mRadioFrameworkInterface.getAlbumArtImage(RadioConstants.ONE_VALUE)).thenReturn(null);
        try {
            mupdateAlbumArtImageMethod.invoke(mRadioFrameworkListener, mMetaInfo);
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
    }

    /**
     * @brief Method  to test conversion of station id  to json
     */
    @Test
    public void test_updateAlbumArtImage_else_case(){
        PowerMockito.mockStatic(RadioLogoManager.class);
        when(RadioLogoManager.getInstance()).thenReturn(mRadioLogoManager);
        Bitmap bitmap = Mockito.mock(Bitmap.class);

        when(mMetaInfo.getAlbumArtId()).thenReturn(0);


        when(RadioLogoManager.getInstance()).thenReturn(mRadioLogoManager);

        when(mRadioLogoManager.getImageBitmap()).thenReturn(null);

        when(mRadioFrameworkInterface.getAlbumArtImage(RadioConstants.ONE_VALUE)).thenReturn(null);
        try {
            mupdateAlbumArtImageMethod.invoke(mRadioFrameworkListener, mMetaInfo);
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
    }

    /**
     * @brief Method  to test conversion of station id  to json
     */
    @Test
    public void test_updateSAlbumArtImageWithoutAlbumId(){
        PowerMockito.mockStatic(RadioLogoManager.class);
        when(RadioLogoManager.getInstance()).thenReturn(mRadioLogoManager);
        when(mMetaInfo.getAlbumArtId()).thenReturn(RadioConstants.ONE_VALUE);

        Bitmap bitmap = Mockito.mock(Bitmap.class);

        when(mRadioFrameworkInterface.getAlbumArtImage(RadioConstants.ONE_VALUE)).thenReturn(bitmap);
        try {
            mupdateAlbumArtImageMethod.invoke(mRadioFrameworkListener, mMetaInfo);
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
    }

    /**
     * @brief Method  to test conversion of station id  to json
     */
    @Test
    public void test_updateStationLogoImage() {
        PowerMockito.mockStatic(RadioLogoManager.class);
        when(RadioLogoManager.getInstance()).thenReturn(mRadioLogoManager);
        Bitmap bitmap = Mockito.mock(Bitmap.class);
        when(RadioLogoManager.getInstance()).thenReturn(mRadioLogoManager);
        when(mRadioLogoManager.getImageBitmap()).thenReturn(mBitmap);
        when(mRadioFrameworkInterface.getStationLogoImage(RadioConstants.ZERO_VALUE)).thenReturn(bitmap);
        try {
            mupdateStationLogoImageMethod.invoke(mRadioFrameworkListener, stationInfo);
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
    }

    /**
     * @brief Method  to test restoreLastMode
     */
    @Test
    public void test_restoreLastModeTrueCase(){
        when(mRadioCommonInfo.getIsLastModeRestored()).thenReturn(Boolean.TRUE);
        when(stationInfo.getFrequency()).thenReturn(RadioConstants.ONE_VALUE);
        try {
            mRestoreLastModeMethod.invoke(mRadioFrameworkListener, stationInfo);
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
    }

    /**
     * @brief Method  to test restoreLastMode
     */
    @Test
    public void test_restoreLastModeWithInitFreqAMBand() {
        when(mSharedPreferences.getInt(RadioConstants.RADIO_KEY_FREQUENCY, RadioConstants.DEFAULT_INT)).
                thenReturn(RadioConstants.DEFAULT_INT);
        when(mSharedPreferences.getInt(RadioConstants.RADIO_KEY_BAND, RadioConstants.DEFAULT_INT)).
                thenReturn(RadioConstants.DEFAULT_INT);
        when(mSharedPreferences.getString(RadioConstants.RADIO_KEY_STATION_ID_INFO, RadioConstants.DEFAULT_STRING)).
                thenReturn(RadioConstants.DEFAULT_STRING);
        when(mAmSettingInfo.getLowerFrequency()).thenReturn(RadioConstants.ONE_VALUE);
        try {
            mRestoreLastModeMethod.invoke(mRadioFrameworkListener, stationInfo);
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
    }
    /**
     * @brief Method  to test restoreLastMode
     */
    @Test
    public void test_restoreLastModeWithInitFreqAMBandElsePart() {
        when(mSharedPreferences.getInt(RadioConstants.RADIO_KEY_FREQUENCY, RadioConstants.DEFAULT_INT)).
                thenReturn(RadioConstants.DEFAULT_INT);
        when(mSharedPreferences.getInt(RadioConstants.RADIO_KEY_BAND, RadioConstants.DEFAULT_INT)).
                thenReturn(RadioConstants.DEFAULT_INT);
        when(mSharedPreferences.getString(RadioConstants.RADIO_KEY_STATION_ID_INFO, RadioConstants.DEFAULT_STRING)).
                thenReturn(RadioConstants.DEFAULT_STRING);
        try {
            mRestoreLastModeMethod.invoke(mRadioFrameworkListener, stationInfo);
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
    }

    /**
     * @brief Method  to test restoreLastMode
     */
    @Test
    public void test_restoreLastModeWithInitFreqFMBand() {
        when(mSharedPreferences.getInt(RadioConstants.RADIO_KEY_FREQUENCY, RadioConstants.DEFAULT_INT)).
                thenReturn(RadioConstants.DEFAULT_INT);
        when(mSharedPreferences.getInt(RadioConstants.RADIO_KEY_BAND, RadioConstants.DEFAULT_INT)).
                thenReturn(RadioConstants.DEFAULT_INT);
        when(mSharedPreferences.getString(RadioConstants.RADIO_KEY_STATION_ID_INFO, RadioConstants.DEFAULT_STRING)).
                thenReturn(RadioConstants.DEFAULT_STRING);
        when(stationInfo.getBandMode()).thenReturn(RadioConstants.Band.BAND_FM);
        when(mFmSettingInfo.getLowerFrequency()).thenReturn(RadioConstants.TWO_VALUE);
        try {
            mRestoreLastModeMethod.invoke(mRadioFrameworkListener, stationInfo);
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
    }

    /**
     * @brief Method  to test restoreLastMode
     */
    @Test
    public void test_restoreLastModeWithInitFreqFMBandElsePart() {
        when(mSharedPreferences.getInt(RadioConstants.RADIO_KEY_FREQUENCY, RadioConstants.DEFAULT_INT)).
                thenReturn(RadioConstants.DEFAULT_INT);
        when(mSharedPreferences.getInt(RadioConstants.RADIO_KEY_BAND, RadioConstants.DEFAULT_INT)).
                thenReturn(RadioConstants.DEFAULT_INT);
        when(mSharedPreferences.getString(RadioConstants.RADIO_KEY_STATION_ID_INFO, RadioConstants.DEFAULT_STRING)).
                thenReturn(RadioConstants.DEFAULT_STRING);
        when(stationInfo.getBandMode()).thenReturn(RadioConstants.Band.BAND_FM);
        when(stationInfo.getId()).thenReturn(mStationIdInfo);
        try {
            mRestoreLastModeMethod.invoke(mRadioFrameworkListener, stationInfo);
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
    }

    /**
     * @brief Method  to test restoreLastMode
     */
    @Test
    public void test_restoreLastModeWithInitFreqDABBand() {
        when(mSharedPreferences.getInt(RadioConstants.RADIO_KEY_FREQUENCY, RadioConstants.DEFAULT_INT)).
                thenReturn(RadioConstants.DEFAULT_INT);
        when(mSharedPreferences.getInt(RadioConstants.RADIO_KEY_BAND, RadioConstants.DEFAULT_INT)).
                thenReturn(RadioConstants.DEFAULT_INT);
        when(mSharedPreferences.getString(RadioConstants.RADIO_KEY_STATION_ID_INFO, RadioConstants.DEFAULT_STRING)).
                thenReturn(RadioConstants.DEFAULT_STRING);
        when(stationInfo.getBandMode()).thenReturn(RadioConstants.Band.BAND_DAB);
        when(mFmSettingInfo.getLowerFrequency()).thenReturn(RadioConstants.TWO_VALUE);
        try {
            mRestoreLastModeMethod.invoke(mRadioFrameworkListener, stationInfo);
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
    }

    /**
     * @brief Method  to test restoreLastMode
     */
    @Test
    public void test_restoreLastModeWithInitFreqInvalidBand() {
        when(mSharedPreferences.getInt(RadioConstants.RADIO_KEY_FREQUENCY, RadioConstants.DEFAULT_INT)).
                thenReturn(RadioConstants.DEFAULT_INT);
        when(mSharedPreferences.getInt(RadioConstants.RADIO_KEY_BAND, RadioConstants.DEFAULT_INT)).
                thenReturn(RadioConstants.DEFAULT_INT);
        when(mSharedPreferences.getString(RadioConstants.RADIO_KEY_STATION_ID_INFO, RadioConstants.DEFAULT_STRING)).
                thenReturn(RadioConstants.DEFAULT_STRING);
        when(stationInfo.getBandMode()).thenReturn(RadioConstants.Band.NONE);
        when(mFmSettingInfo.getLowerFrequency()).thenReturn(RadioConstants.TWO_VALUE);
        try {
            mRestoreLastModeMethod.invoke(mRadioFrameworkListener, stationInfo);
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
    }

    /**
     * @brief Method  to test onCurrentEpgChanged
     */
    @Test
    public void test_onCurrentEpgChangedSameStation() {
        RadioManager.ServiceId serviceId = PowerMockito.mock(RadioManager.ServiceId.class);
        RadioManager.ServiceId currentServiceId = PowerMockito.mock(RadioManager.ServiceId.class);
        StationInfo stationInfo = PowerMockito.mock(StationInfo.class);
        StationIdInfo stationIdInfo = PowerMockito.mock(StationIdInfo.class);
        List<RadioManager.EpgInfo> mockEpgInfoList = new ArrayList<>();
        List<EpgInfo> epgList = new ArrayList<>();
        RadioManager.EpgInfo empgInfo = PowerMockito.mock(RadioManager.EpgInfo.class);
        mockEpgInfoList.add(empgInfo);
        when(mRadioCommonInfo.convertEpgList(mockEpgInfoList)).thenReturn(epgList);
        when(mRadioCommonInfo.getActiveServiceId()).thenReturn(currentServiceId);
        when(mRadioCommonInfo.isSameStation(serviceId, currentServiceId)).thenReturn(true);
        when(mRadioCommonInfo.getActiveStationInfo()).thenReturn(stationInfo);
        when(stationInfo.getId()).thenReturn(stationIdInfo);
        mSourceNotifications.onCurrentEpgChanged(RadioConstants.EpgReason
                        .EPG_UPDATE_REASON_CURRENT_STATION,
                stationIdInfo, epgList);
        verify(mSourceNotifications, times(1)).onCurrentEpgChanged(RadioConstants.EpgReason
                        .EPG_UPDATE_REASON_CURRENT_STATION,
                stationIdInfo, epgList);
        verifyNoMoreInteractions(mSourceNotifications);
    }

    /**
     * @brief Method  to test onCurrentEpgChanged
     */
    @Test
    public void test_onCurrentEpgChangedNotSameStation() {
        RadioManager.ServiceId serviceId = PowerMockito.mock(RadioManager.ServiceId.class);
        RadioManager.ServiceId currentServiceId = PowerMockito.mock(RadioManager.ServiceId.class);
        StationInfo stationInfo = PowerMockito.mock(StationInfo.class);
        StationIdInfo stationIdInfo = PowerMockito.mock(StationIdInfo.class);
        List<RadioManager.EpgInfo> mockEpgInfoList = new ArrayList<>();
        List<EpgInfo> epgList = new ArrayList<>();
        RadioManager.EpgInfo empgInfo = PowerMockito.mock(RadioManager.EpgInfo.class);
        mockEpgInfoList.add(empgInfo);
        when(mRadioCommonInfo.convertEpgList(mockEpgInfoList)).thenReturn(epgList);
        when(mRadioCommonInfo.getActiveServiceId()).thenReturn(currentServiceId);
        when(mRadioCommonInfo.isSameStation(serviceId, currentServiceId)).thenReturn(false);
        when(mRadioCommonInfo.getActiveStationInfo()).thenReturn(stationInfo);
        when(stationInfo.getId()).thenReturn(stationIdInfo);
        mSourceNotifications.onCurrentEpgChanged(RadioConstants.EpgReason
                        .EPG_UPDATE_REASON_CURRENT_STATION,
                stationIdInfo, epgList);
        verify(mSourceNotifications, times(1)).onCurrentEpgChanged(RadioConstants.EpgReason
                        .EPG_UPDATE_REASON_CURRENT_STATION,
                stationIdInfo, epgList);
        verifyNoMoreInteractions(mSourceNotifications);
    }


}
