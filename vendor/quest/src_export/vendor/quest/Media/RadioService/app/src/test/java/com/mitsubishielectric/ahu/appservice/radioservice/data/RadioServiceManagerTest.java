/**
 * @file      RadioServiceManagerTest.java
 * @brief     This class contains the Junit test case for RadioServiceManager class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Neethu O M
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data;

import static junit.framework.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.notNull;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import android.util.ArrayMap;
import android.util.Log;

import androidx.collection.ArraySet;

import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog.CyclicLogRadioManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.radiobandmanager.RadioBandManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.db.DatabaseManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.diagengmode.DiagEngModeManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.externalinputkey.ExternalInputKeyServiceManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.preset.PresetManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.settings.RadioSettingsManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.stub.RadioFrameworkDiagEngListener;
import com.mitsubishielectric.ahu.appservice.radioservice.data.stub.RadioFrameworkInterface;
import com.mitsubishielectric.ahu.appservice.radioservice.data.stub.RadioFrameworkListener;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.DabManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.IpcRadioServiceManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioAudioManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioCommonInfo;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioDiagEngModeNotifications;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioExtendedServiceManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioMediaDabPresenceNotification;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioMediaDiagNotifications;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioObjectConverter;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.SettingsValueConstants;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.SourceNotifications;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclic;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AmSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AnnouncementSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagHistoricalData;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.FmSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioDeviceInfoCallback;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioHardwareInspectionCallback;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioMediaCallback;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioServiceDiagCallback;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.MetaInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetList;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.VenderInfo;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * @brief Generated Junit Test class for RadioServiceManager
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({RadioServiceManager.class,
        LogUtility.class, LogdogCyclic.class,
        RadioExtendedServiceManager.class,
        RadioFrameworkDiagEngListener.class,
        RadioFrameworkInterface.class,
        DatabaseManager.class,
        ExternalInputKeyServiceManager.class,
        RadioAudioManager.class,
        RadioCommonInfo.class,
        RadioBandManager.class,
        IpcRadioServiceManager.class,
        DiagEngModeManager.class,
        VehicleConfigManager.class,
        RadioObjectConverter.class,
        RadioSettingsManager.class,
        RadioFrameworkListener.class,
        RadioManager.class, SettingsValueConstants.class,
RadioCpuComManager.class, ExtSrvManager.class})
@PowerMockListener(AnnotationEnabler.class)
public class RadioServiceManagerTest {


    /**
     * Member variable for keeping the instance of IRadioDeviceInfoCallback
     */
    @Mock
    IRadioDeviceInfoCallback iRadioDeviceInfoCallback;

    /**
     * Member variable for keeping the instance of IRadioHardwareInspectionCallback
     */
    @Mock
    IRadioHardwareInspectionCallback iRadioHardwareInspectionCallback;

    /**
     * Member variable for keeping the instance of IRadioMediaCallback
     */
    @Mock
    IRadioMediaCallback iRadioMediaCallback;


    VCByte mMarketType;

    /**
     * Member variable for keeping the instance of RadioAudioManager
     */
    @Mock
    private RadioAudioManager mRadioAudioManager;

    /**
     * Member variable for keeping the instance of sSettingsConstantsValue.
     */
    @Mock
    SettingsValueConstants sSettingsConstantsValue;


    /**
     * Member variable for keeping the instance of SharedPreferences
     */
    @Mock
    private SharedPreferences mSharedPreferences;

    /**
     * Member variable for keeping the instance of SourceNotifications
     */
    @Mock
    private SourceNotifications mSourceNotifications;

    /**
     * Member variable for keeping the instance of PresetManager
     */
    @Mock
    private PresetManager mPresetManager;

    @Mock
    private ArrayMap<Integer, Integer> mArrayMap;

    /**
     * Member variable for keeping the instance of DiagEngModeManager
     */
    @Mock
    private DiagEngModeManager mDiagEngModeManager;


    /**
     * Member variable for keeping the instance of DiagEngModeManager
     */
    @Mock
    private RadioMediaDiagNotifications mRadioMediaDiagNotifications;

    /**
     * Member variable for keeping the instance of Context
     */
    @Mock
    private Context mContext;

    /**
     * Member variable for keeping the instance of RadioServiceManager
     */

    private RadioServiceManager mRadioServiceManager;

    /**
     * Member variable for keeping the instance of IRadioServiceDiagCallback
     */
    @Mock
    private IRadioServiceDiagCallback mIRadioServiceDiagCallback;

    /**
     * Member variable for keeping the instance of DatabaseManager
     */
    @Mock
    private DatabaseManager mDatabaseManager;

    /**
     * Member variable for keeping the instance of ExternalInputKeyServiceManager
     */
    private ExternalInputKeyServiceManager mExternalInputKeyServiceManager;

    /**
     * Member variable for keeping the instance of
     */
    @Mock
    private RadioFrameworkListener mRadioFrameworkListener;

    /**
     * Member variable for keeping the instance of RadioFrameworkDiagEngListener
     */
    @Mock
    private RadioFrameworkDiagEngListener mRadioFrameworkDiagEngListener;

    /**
     * Member variable for keeping the instance of RadioFrameworkInterface
     */
    @Mock
    private RadioFrameworkInterface mRadioFrameworkInterface;

    /**
     * Member variable for keeping the instance of RadioDiagEngModeNotifications
     */
    @Mock
    private RadioDiagEngModeNotifications mRadioDiagEngModeNotifications;

    /**
     * Member variable for keeping the instance of SharedPreferences.Editor
     */
    @Mock
    private SharedPreferences.Editor mMockEditor;

    /**
     * Member variable for keeping the instance of RadioServiceHandler
     */
    @Mock
    private RadioServiceHandler radioServiceHandler;

    /**
     * Member variable for keeping the instance of RadioDiagEngModeHandler
     */
    @Mock
    private RadioDiagEngModeHandler mRadioDiagEngModeHandler;


    /**
     * Variable to store LogUtility instance.
     */
    private LogUtility mLogUtility;


    /**
     * Member variable for keeping the instance of RadioBandManager
     */
    @Mock
    private RadioBandManager mRadioBandManager;

    /**
     * Member variable for keeping the instance of RadioBandManager
     */
    @Mock
    private RadioMediaDabPresenceNotification mMediaDabPresenceNotification;

    /**
     * Member variable for keeping the instance of StationInfo
     */
    @Mock
    private StationInfo mStationInfo;

    /**
     * Member variable for keeping the instance of MetaInfo
     */
    @Mock
    private MetaInfo mMetaInfo;

    /**
     * Member variable for keeping the instance of IRadioDeviceInfoCallback.
     */
    @Mock
    private IRadioDeviceInfoCallback mIRadioDeviceInfoCallback;

    /**
     * Member variable for keeping the instance of IRadioHardwareInspectionCallback
     */
    @Mock
    private IRadioHardwareInspectionCallback mIRadioHardwareInspectionCallback;

    /**
     * Member variable for keeping the instance of IRadioDeviceInfoCallback.
     */
    @Mock
    private IRadioMediaCallback mIRadioMediaCallback;


    /**
     * Member variable for keeping the instance of RemoteCallbackList.
     */
    @Mock
    private RemoteCallbackList<IRadioDeviceInfoCallback> mRadioDeviceInfoCallback;

    /**
     * Member variable for keeping the instance of RemoteCallbackList.
     */
    @Mock
    private RemoteCallbackList<IRadioHardwareInspectionCallback> mRadioHardwareInspectionCallback;


    /**
     * Member variable for keeping the instance of RemoteCallbackList.
     */
    @Mock
    private RemoteCallbackList<IRadioMediaCallback> mRadioMediaCallback;


    /**
     * Member variable for keeping the instance of StationIdInfo
     */
    @Mock
    private StationIdInfo mStationIdInfo;


    /**
     * Member variable for keeping the instance of RadioCommonInfo
     */
    @Mock
    private RadioCommonInfo mRadioCommonInfo;

    /**
     * Member variable for keeping the instance of DabManager
     */
    @Mock
    private DabManager mDabManager;

    /**
     * Variable to store RadioExtendedServiceManager instance.
     */
    private RadioExtendedServiceManager mRadioExtendedServiceManager;

    @Mock
    private VehicleConfigManager mVehicleConfigManager;


    /**
     * Variable to store AmSettingInfo instance.
     */
    @Mock
    private AmSettingInfo mAmSettingInfo;

    /**
     * Variable to store FmSettingInfo instance.
     */
    @Mock
    private FmSettingInfo mFmSettingInfo;

    @Mock
    private RadioCpuComManager mRadioCpuComManager;

    /**
     * Variable to store IpcRadioServiceManager instance.
     */
    @Mock
    private IpcRadioServiceManager mIpcRadioServiceManager;

    /**
     * Member variable for keeping the instance of program info.
     */
    @Mock
    private RadioManager.ProgramInfo mProgramInfo;

    /**
     * Member variable for keeping the instance of RadioObjectConverter
     */
    @Mock
    private RadioObjectConverter mRadioObjectConverter;

    @Mock
    private VenderInfo mVendorInfo;

    /**
     * Member variable for keeping the instance of ArrayMap.
     */
    @Mock
    ArrayMap<Integer, Integer> cacheData;


    /**
     * Variable to store IpcRadioServiceManager instance.
     */
    private String mAmFmManager;

    /**
     * Variable to store RadioSettingsManager instance.
     */
    RadioSettingsManager mRadioSettingsManager;

    /**
     * Instance of ExtSrvManager
     */
    ExtSrvManager mExtSrvManager;
    RadioManager mRadioManager;


    /**
     * @brief Method which initialize mocks
     */
    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        mLogUtility = Mockito.mock(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID))
                .thenReturn(mLogUtility);
        PowerMockito.mockStatic(RadioManager.class);
        mRadioManager = Mockito.mock(RadioManager.class);
        PowerMockito.when(RadioManager.getInstance())
                .thenReturn(mRadioManager);
        PowerMockito.mockStatic(RadioBandManager.class);
        mRadioBandManager = Mockito.mock(RadioBandManager.class);
        PowerMockito.when(RadioBandManager.getInstance())
                .thenReturn(mRadioBandManager);
        mExternalInputKeyServiceManager = Mockito.mock(ExternalInputKeyServiceManager.class);
        PowerMockito.mockStatic(ExternalInputKeyServiceManager.class);
        when(ExternalInputKeyServiceManager.getInstance()).thenReturn(mExternalInputKeyServiceManager);
        mRadioExtendedServiceManager = Mockito.mock(RadioExtendedServiceManager.class);
        PowerMockito.mockStatic(RadioExtendedServiceManager.class);
        when(RadioExtendedServiceManager.getInstance()).thenReturn(mRadioExtendedServiceManager);
        MockitoAnnotations.initMocks(this);

        PowerMockito.mockStatic(RadioFrameworkListener.class);
        when(RadioFrameworkListener.getInstance()).thenReturn(mRadioFrameworkListener);

        PowerMockito.mockStatic(RadioFrameworkDiagEngListener.class);
        when(RadioFrameworkDiagEngListener.getInstance()).thenReturn(mRadioFrameworkDiagEngListener);

        PowerMockito.mockStatic(RadioFrameworkInterface.class);
        when(RadioFrameworkInterface.getInstance()).thenReturn(mRadioFrameworkInterface);

        PowerMockito.mockStatic(RadioBandManager.class);
        when(RadioBandManager.getInstance()).thenReturn(mRadioBandManager);

        PowerMockito.mockStatic(DatabaseManager.class);
        when(DatabaseManager.getDatabaseManagerInstance()).thenReturn(mDatabaseManager);

        Mockito.when(mContext.getSharedPreferences(anyString(), anyInt())).thenReturn(mSharedPreferences);
        when(mSharedPreferences.edit()).thenReturn(mMockEditor);

        PowerMockito.whenNew(RadioServiceHandler.class)
                .withArguments(any(RadioServiceManager.class)).thenReturn(radioServiceHandler);

        PowerMockito.whenNew(RadioDiagEngModeHandler.class)
                .withArguments(any(RadioServiceManager.class)).thenReturn(mRadioDiagEngModeHandler);

//        PowerMockito.whenNew(SourceNotifications.class)
//                .withArguments(radioServiceHandler).thenReturn(mSourceNotifications);

        PowerMockito.whenNew(RadioDiagEngModeNotifications.class)
                .withArguments(mRadioDiagEngModeHandler).thenReturn(mRadioDiagEngModeNotifications);

        PowerMockito.whenNew(PresetManager.class)
                .withArguments(mContext, mSourceNotifications).thenReturn(mPresetManager);

        PowerMockito.mockStatic(VehicleConfigManager.class);
        when(VehicleConfigManager.getInstance()).thenReturn(mVehicleConfigManager);

        PowerMockito.mockStatic(RadioObjectConverter.class);
        Mockito.when(RadioObjectConverter.getInstance())
                .thenReturn(mRadioObjectConverter);

        PowerMockito.mockStatic(RadioCpuComManager.class);
        Mockito.when(RadioCpuComManager.getInstance())
                .thenReturn(mRadioCpuComManager);

        mExtSrvManager = mock(ExtSrvManager.class);
        PowerMockito.mockStatic(ExtSrvManager.class);
        when(ExtSrvManager.getInstance()).thenReturn(mExtSrvManager);

        PowerMockito.mockStatic(RadioCommonInfo.class);
        when(RadioCommonInfo.getInstance()).thenReturn(mRadioCommonInfo);
        when(mRadioCommonInfo.getAmSettingInfo()).thenReturn(mAmSettingInfo);
        when(mRadioCommonInfo.getFmSettingInfo()).thenReturn(mFmSettingInfo);

        PowerMockito.mockStatic(RadioSettingsManager.class);
        mRadioSettingsManager = mock(RadioSettingsManager.class);
        when(RadioSettingsManager.getRadioSettingsManager()).thenReturn(mRadioSettingsManager);
        mRadioServiceManager = RadioServiceManager.getRadioServiceManagerInstance();

        try {
            Field fieldRadioAudioManager = mRadioServiceManager.getClass().getDeclaredField("mRadioAudioManager");
            FieldSetter.setField(mRadioServiceManager, fieldRadioAudioManager, mRadioAudioManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        PowerMockito.mockStatic(SettingsValueConstants.class);
        Set<Integer> set = new ArraySet<>();
        set.add(10);
        when(mArrayMap.get(anyInt())).thenReturn(0);
        when(mArrayMap.keySet()).thenReturn(set);
        when(SettingsValueConstants.getInstance()).thenReturn(sSettingsConstantsValue);
        when(sSettingsConstantsValue.getSettings()).thenReturn(mArrayMap);
        when(sSettingsConstantsValue.getSettings())
                .thenReturn(cacheData);
        when(cacheData.get(anyInt()))
                .thenReturn(0);
        ArraySet<Integer> arraySet = new ArraySet<>();
        arraySet.add(0);
        when(cacheData.keySet())
                .thenReturn(arraySet);
    }

    /**
     * @brief Method to test init()
     */
    @Test
    public void test_Init() {
        PowerMockito.mockStatic(DiagEngModeManager.class);
        when(DiagEngModeManager.getInstance()).thenReturn(mDiagEngModeManager);
        mRadioServiceManager.init(mContext);
        verify(mDiagEngModeManager, atLeastOnce()).init(any(RadioDiagEngModeNotifications.class));
    }

    /**
     * @brief Method to test RadioAudioManager.getRadioAudioManagerInstance()
     */
    @Test
    public void test_getRadioServiceManagerInstance() {
        RadioServiceManager result = RadioServiceManager.getRadioServiceManagerInstance();
        Assert.assertEquals(RadioServiceManager.getRadioServiceManagerInstance(), result);
    }

    /**
     * @brief Method to test beginDiagEngDeviceInfoBroadcast
     */
    @Test
    public void test_beginDiagEngDeviceInfoBroadcast() {
        int result = mRadioServiceManager.beginDiagEngDeviceInfoBroadcast();
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to test  beginHardwareInspectionBroadcast
     */
    @Test
    public void test_beginHardwareInspectionBroadcast() {
        int result = mRadioServiceManager.beginHardwareInspectionBroadcast();
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to test finishBroadcast()
     */
    @Test
    public void test_finishBroadcast() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mBroadCastConnection");
            FieldSetter.setField(mRadioServiceManager, stepExprField, true);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.finishBroadcast();
    }

    /**
     * @brief Method to test finishAnnouncementBroadcast
     */
    @Test
    public void test_finishAnnouncementBroadcast() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mAnnouncementBroadCastConnection");
            FieldSetter.setField(mRadioServiceManager, stepExprField, true);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.finishAnnouncementBroadcast();
    }


    /**
     * @brief Method to test finishRadioMediaDiagBroadcast
     */
    @Test
    public void test_finishRadioMediaDiagBroadcast() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mRadioMediaDiagBroadcastConnection");
            FieldSetter.setField(mRadioServiceManager, stepExprField, true);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.finishRadioMediaDiagBroadcast();
    }

    /**
     * @brief Method to test finishRadioMediaDiagBroadcast
     */
    @Test
    public void test_finishRadioMediaDabPresenceBroadcast() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mRadioMediaDabpresenceBroadcastConnection");
            FieldSetter.setField(mRadioServiceManager, stepExprField, true);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.finishRadioMediaDabPresenceBroadcast();
    }


    /**
     * @brief Method to test finishImageInfoBroadcast
     */
    @Test
    public void test_finishImageInfoBroadcast() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mImageInfoBroadCastConnection");
            FieldSetter.setField(mRadioServiceManager, stepExprField, true);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.finishImageInfoBroadcast();
    }

    /**
     * @brief Method to test finishConnectionInfoBroadcast
     */
    @Test
    public void test_finishConnectionInfoBroadcast() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mConnectionInfoBroadCastConnection");
            FieldSetter.setField(mRadioServiceManager, stepExprField, true);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.finishConnectionInfoBroadcast();
    }

    /**
     * @brief Method to test finishDiagEngDeviceInfoBroadcast
     */
    @Test
    public void test_finishDiagEngDeviceInfoBroadcast() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mRadioDeviceInfoBroadcastConnection");
            FieldSetter.setField(mRadioServiceManager, stepExprField, true);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.finishDiagEngDeviceInfoBroadcast();
    }

    /**
     * @brief Method to test finishHardwareInspectionBroadcast
     */
    @Test
    public void test_finishHardwareInspectionBroadcast() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mRadioDeviceInfoBroadcastConnection");
            FieldSetter.setField(mRadioServiceManager, stepExprField, true);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.finishHardwareInspectionBroadcast();
    }

    /**
     * @brief Method to test changeWaveBand
     */
    @Test
    public void test_changeWaveBand() {
        mRadioServiceManager.changeWaveBand(0, RadioConstants.ONE_VALUE);
    }

    /**
     * @brief Method to test registerAsyncCallBack
     */
    @Test
    public void test_registerAsyncCallBack() {
        mRadioServiceManager.registerAsyncCallBack(null);
    }

    /**
     * @brief Method to test unregisterAsyncCallBack
     */
    @Test
    public void test_unregisterAsyncCallBack() {
        mRadioServiceManager.unregisterAsyncCallBack(null);
    }

    /**
     * @brief Method to test unregisterAsyncAnnouncementCallBack
     */
    @Test
    public void test_unregisterAsyncAnnouncementCallBack() {
        mRadioServiceManager.unregisterAsyncAnnouncementCallBack(null);
    }

    /**
     * @brief Method to test registerConnectionCallBack
     */
    @Test
    public void test_registerConnectionCallBack() {
        mRadioServiceManager.registerConnectionCallBack(null);
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mRadioBandManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, mRadioBandManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mRadioBandManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, null);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }

    }

    /**
     * @brief Method to test unregisterConnectionCallBack
     */
    @Test
    public void test_unregisterConnectionCallBack() {
        mRadioServiceManager.unregisterConnectionCallBack(null);
    }

    /**
     * @brief Method to test unregisterAsyncImageCallBack
     */
    @Test
    public void test_unregisterAsyncImageCallBack() {
        mRadioServiceManager.unregisterAsyncImageCallBack(null);
    }

    /**
     * @brief Method to test registerAsyncCallBack
     */
    @Test
    public void test_registerAsyncAnnouncementCallBack() {
        mRadioServiceManager.registerAsyncAnnouncementCallBack(null);
    }

    /**
     * @brief Method to test registerAsyncCallBack
     */
    @Test
    public void test_registerAsyncImageCallBack() {
        mRadioServiceManager.registerAsyncImageCallBack(null);
    }


    /**
     * @brief Method to test seek
     */
    @Test
    public void test_seek() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mAmFmManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, mAmFmManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.seek(0, 0);
    }

    /**
     * @brief Method to test seek null
     */
    @Test
    public void test_seek_null() {
        mRadioServiceManager.seek(0, 0);
        verify(mRadioBandManager, never()).seek(0, 0);
    }

    /**
     * @brief Method to test getCurrentStationInfo
     */
    @Test
    public void test_getCurrentStationInfo() {
        mRadioServiceManager.getCurrentStationInfo();
    }

    /**
     * @brief Method to test getCurrentMetaData
     */
    @Test
    public void test_getCurrentMetaData() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mAmFmManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, mAmFmManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.getCurrentMetaData();
    }

    /**
     * @brief Method to test getCurrentMetaData null.
     */
    @Test
    public void test_getCurrentMetaData_null() {
        mRadioServiceManager.getCurrentMetaData();
        verify(mRadioBandManager, never()).getCurrentMetaData();
    }


    /**
     * @brief Method to test getCurrentBand
     */
    @Test
    public void test_getCurrentBand() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mAmFmManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, mAmFmManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.getCurrentBand();
    }

    /**
     * @brief Method to test getCurrentBand null
     */
    @Test
    public void test_getCurrentBandNull() {
        mRadioServiceManager.getCurrentBand();
        verify(mRadioBandManager, never()).getCurrentBand();
    }

    /**
     * @brief Method to test step
     */
    @Test
    public void test_step() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mAmFmManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, mAmFmManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.step(0, 0, 0, 0);
    }

    /**
     * @brief Method to test step null
     */
    @Test
    public void test_step_null() {
        mRadioServiceManager.step(0, 0, 0, 0);
        verify(mRadioBandManager, never()).step(0, 0, 0, 0);
    }


    /**
     * @brief Method to test tuneFrequency
     */
    @Test
    public void test_tuneFrequency() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mAmFmManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, mAmFmManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.tuneFrequency(anyInt(), anyInt());
    }

    /**
     * @brief Method to test tuneFrequency null
     */
    @Test
    public void test_tuneFrequencyNull() {
        mRadioServiceManager.tuneFrequency(anyInt(), anyInt());
        verify(mRadioBandManager, never()).tuneFrequency(anyInt(), anyInt());
    }

    /**
     * @brief Method to test requestScanStationList
     */
    @Test
    public void test_requestScanStationList() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mAmFmManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, mAmFmManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.requestScanStationList(RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY);
    }

    /**
     * @brief Method to test requestScanStationList null
     */
    @Test
    public void test_requestScanStationListNull() {
        mRadioServiceManager.requestScanStationList(RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY);
        verify(mRadioBandManager, never()).requestScanStationList();
    }

    /**
     * @brief Method to test cancelRequestScanStationList
     */
    @Test
    public void test_cancelRequestScanStationList() {

        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mAmFmManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, mAmFmManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.cancelRequestScanStationList();
    }

    /**
     * @brief Method to test cancelRequestScanStationList null
     */
    @Test
    public void test_cancelRequestScanStationListNull() {
        mRadioServiceManager.cancelRequestScanStationList();
        verify(mRadioBandManager, never()).cancelRequestScanStationList();
    }


    /**
     * @brief Method to test tuneService
     */
    @Test
    public void test_tuneService() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mAmFmManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, mAmFmManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.tuneService(new StationIdInfo());
    }

    /**
     * @brief Method to test cancelRequestScanStationList null
     */
    @Test
    public void test_tuneServiceNull() {
        mRadioServiceManager.tuneService(new StationIdInfo());
        verify(mRadioBandManager, never()).tuneService(any(StationIdInfo.class));
    }

    /**
     * @brief Method to test getPresetList
     */
    @Test
    public void test_getPresetList() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mPresetManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, mPresetManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.getPresetList();
        verify(mPresetManager, atLeastOnce()).getPresetList();
    }

    /**
     * @brief Method to test getPresetListVisibleItems
     */
    @Test
    public void test_getPresetListVisibleItems() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mPresetManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, mPresetManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.getPresetListVisibleItems(0);
        verify(mPresetManager, atLeastOnce()).getPresetListVisibleItems(0);
    }

    /**
     * @brief Method to test storePreset
     */
    @Test
    public void test_storePreset() throws org.json.JSONException {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mPresetManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, mPresetManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.storePreset(0, new StationInfo(), "stationIcon");
        verify(mPresetManager, atLeastOnce()).storePreset(eq(0), any(StationInfo.class), eq("stationIcon"));
    }

    /**
     * @brief Method to test deletePreset
     */
    @Test
    public void test_deletePreset() throws org.json.JSONException {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mPresetManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, mPresetManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.deletePreset(1);
        verify(mPresetManager, atLeastOnce()).deletePreset(1);
    }

    /**
     * @brief Method to test tunePreset
     */
    @Test
    public void test_tunePreset() {
        when(mRadioBandManager.tunePreset(any(PresetList.class), any(StationIdInfo.class))).thenReturn(0);
        when(mPresetManager.tunePresetList(anyInt())).thenReturn(new PresetList());
        int result = mRadioServiceManager.tunePreset(0, new StationIdInfo());
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test tuneScan
     */
    @Test
    public void test_tuneScan() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mAmFmManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, mAmFmManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.tuneScan(1, 1, true);
    }

    /**
     * @brief Method to test tuneScan error
     */
    @Test
    public void test_tuneScanError() {
        when(mRadioBandManager.tuneScan(anyInt(), anyInt(), anyBoolean())).thenReturn(0);
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mRadioBandManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, null);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        int result = mRadioServiceManager.tuneScan(0, 0, true);
        Assert.assertEquals(-1, result);
    }

    /**
     * @brief Method to test cancelTuneScan
     */
    @Test
    public void test_cancelTuneScan() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mAmFmManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, mAmFmManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.cancelTuneScan();
    }

    /**
     * @brief Method to test cancelTuneScan null
     */
    @Test
    public void test_cancelTuneScanNull() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mRadioBandManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, null);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        int result = mRadioServiceManager.cancelTuneScan();
        Assert.assertEquals(-1, result);
    }

    /**
     * @brief Method to test stopTuneScan
     */
    @Test
    public void test_stopTuneScan() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mAmFmManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, mAmFmManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.stopTuneScan();
        ;
    }

    /**
     * @brief Method to test stopTuneScan null
     */
    @Test
    public void test_stopTuneScanNull() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mRadioBandManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, null);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        int result = mRadioServiceManager.stopTuneScan();
        Assert.assertEquals(-1, result);
    }

    /**
     * @brief Method to test requestGetStationList
     */
    @Test
    public void test_requestGetStationList() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mAmFmManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, mAmFmManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.requestGetStationList(0, 0, 0, RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY);
    }

    /**
     * @brief Method to test requestGetStationList null
     */
    @Test
    public void test_requestGetStationListRadioBandMangerNull() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mRadioBandManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, null);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.requestGetStationList(0, 0, 0,
                RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY);
        verify(mRadioBandManager, never()).requestGetStationList(0, 0, 0,
                RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY);
    }

    /**
     * @brief Method to test cancelSeek
     */
    @Test
    public void test_cancelSeek() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mAmFmManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, mAmFmManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }

        mRadioServiceManager.cancelSeek();
    }

    /**
     * @brief Method to test cancelSeek else part
     */
    @Test
    public void test_cancelSeekRadioBandMangerNull() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mRadioBandManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, null);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        int result = mRadioServiceManager.cancelSeek();
        Assert.assertEquals(-1, result);
    }

    /**
     * @brief Method to test stopSeek
     */
    @Test
    public void test_stopSeek() {
        when(mRadioBandManager.stopSeek()).thenReturn(0);
        int result = mRadioServiceManager.stopSeek();
        Assert.assertEquals(-1, result);
    }

    /**
     * @brief Method to test stopSeek else part
     */
    @Test
    public void test_stopSeekRadioBandMangerNull() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mRadioBandManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, null);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        int result = mRadioServiceManager.stopSeek();
        Assert.assertEquals(-1, result);
    }

    /**
     * @brief Method to test requestRadioMuteState
     */
    @Test
    public void test_requestRadioMuteState() {
        when(mRadioAudioManager.requestRadioMuteState()).thenReturn(0);
        int result = mRadioServiceManager.requestRadioMuteState();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test changeRadioMute
     */
    @Test
    public void test_changeRadioMute() {
        mRadioServiceManager.changeRadioMute(0);
        verify(mRadioAudioManager, atLeastOnce()).changeRadioMute(0);
    }

    /**
     * @brief Method to test beginBroadcast
     */
    @Test
    public void test_beginBroadcast() {
        int result = mRadioServiceManager.beginBroadcast();
        Assert.assertEquals(0, result);
    }


    /**
     * @brief Method to test beginAnnouncementBroadcast
     */
    @Test
    public void test_beginAnnouncementBroadcast() {
        int result = mRadioServiceManager.beginAnnouncementBroadcast();
        Assert.assertEquals(0, result);
    }


    /**
     * @brief Method to test beginRadioMediaDiagBroadcast
     */
    @Test
    public void test_beginRadioMediaDiagBroadcast() {
        int result = mRadioServiceManager.beginRadioMediaDiagBroadcast();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test beginRadioMediaDabPresenceBroadcast
     */
    @Test
    public void test_beginRadioMediaDabPresenceBroadcast() {
        int result = mRadioServiceManager.beginRadioMediaDabPresenceBroadcast();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test beginImageInfoBroadcast
     */
    @Test
    public void test_beginImageInfoBroadcast() {
        int result = mRadioServiceManager.beginImageInfoBroadcast();
        Assert.assertEquals(0, result);
    }


    /**
     * @brief Method to test beginDiagEngBroadcast
     */
    @Test
    public void test_beginDiagEngBroadcast() {
        int result = mRadioServiceManager.beginDiagEngBroadcast();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test beginConnectionInfoBroadcast
     */
    @Test
    public void test_beginConnectionInfoBroadcast() {
        int result = mRadioServiceManager.beginConnectionInfoBroadcast();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test finishDiagEngBroadcast
     */
    @Test
    public void test_finishDiagEngBroadcast() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mRadioServiceDiagEngBroadcastConnection");
            FieldSetter.setField(mRadioServiceManager, stepExprField, true);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.finishDiagEngBroadcast();
    }

    /**
     * @brief Method to test getCallbackList
     */
    @Test
    public void test_getCallbackList() {
        mRadioServiceManager.getCallbackList();
    }

    /**
     * @brief Method to test getAnnouncementCallbackList
     */
    @Test
    public void test_getAnnouncementCallbackList() {
        mRadioServiceManager.getAnnouncementCallbackList();
    }

    /**
     * @brief Method to test getDiagCallbackList
     */
    @Test
    public void test_getDiagCallbackList() {
        mRadioServiceManager.getDiagCallbackList();
    }

    /**
     * @brief Method to test getCallbackList
     */
    @Test
    public void test_getRadioDeviceInfoList() {
        mRadioServiceManager.getRadioDeviceInfoList();
    }

    /**
     * @brief Method to test getRadioDeviceImageInfoList
     */
    @Test
    public void test_getRadioDeviceImageInfoList() {
        mRadioServiceManager.getRadioDeviceImageInfoList();
    }

    /**
     * @brief Method to test getRadioConnectionInfoList
     */
    @Test
    public void test_getRadioConnectionInfoList() {
        mRadioServiceManager.getRadioConnectionInfoList();
    }

    /**
     * @brief Method to test getRadioHardwareInspectionCallback
     */
    @Test
    public void test_getRadioHardwareInspectionCallback() {
        mRadioServiceManager.getRadioHardwareInspectionCallback();
    }

    /**
     * @brief Method to test getRadioMediaDiagCallbackList
     */
    @Test
    public void test_getRadioMediaDiagCallbackList() {
        mRadioServiceManager.getRadioMediaDiagCallbackList();
    }

    /**
     * @brief Method to test onAudioFocusChange
     */
    @Test
    public void test_onAudioFocusChange() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mAmFmManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, mAmFmManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.onAudioFocusChange(0, 0);
    }

    /**
     * @brief Method to test onAudioFocusChange Stop Condition
     */
    @Test
    public void test_onAudioFocusChangeStopCondition() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mAmFmManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, mAmFmManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.onAudioFocusChange(0, 1);
    }

    /**
     * @brief Method to test onAudioFocusChange Else Condition
     */
    @Test
    public void test_onAudioFocusChangeRadioBandMangerNull() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mRadioBandManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, null);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.onAudioFocusChange(0, 0);
        verify(mRadioBandManager, never()).changeWaveBand(0);
    }

    /**
     * @brief Method to test onAudioFocusChange Else Condition second
     */
    @Test
    public void test_onAudioFocusChangeElseConditionSecond() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mRadioBandManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, null);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.onAudioFocusChange(0, 1);
        verify(mRadioBandManager, never()).changeWaveBand(0);
    }

    /**
     * @brief Method to test onAudioFocusChange default Condition
     */
    @Test
    public void test_onAudioFocusChangeDefault() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mRadioBandManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, null);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.onAudioFocusChange(0, 3);
        verify(mRadioBandManager, never()).changeWaveBand(0);
    }

    /**
     * @brief Method to test playConfirmationTone
     */
    @Test
    public void test_playConfirmationTone() {
        mRadioServiceManager.playConfirmationTone(0);
        verify(mRadioAudioManager, atLeastOnce()).playConfirmationTone(0);
    }

    /**
     * @brief Method to test playConfirmationTone with tone CONFIRMATION_TONE_3
     */
    @Test
    public void test_playConfirmationToneWithTone3() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mPresetManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, mPresetManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.playConfirmationTone(2);
        verify(mRadioAudioManager, never()).playConfirmationTone(2);
    }

    /**
     * @brief Method to test playConfirmationTone Invalid tone
     */
    @Test
    public void test_playConfirmationToneInvalidTone() {
        mRadioServiceManager.playConfirmationTone(3);
        verify(mRadioAudioManager, never()).playConfirmationTone(3);
    }

    /**
     * @brief Method to test startDiagEngineeringMode
     */
    @Test
    public void test_startDiagEngineeringMode() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mDiagEngModeManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, mDiagEngModeManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        when(mDiagEngModeManager.startDiagEngineeringMode(anyInt())).thenReturn(0);
        int result = mRadioServiceManager.startDiagEngineeringMode(0, mIRadioServiceDiagCallback);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test endDiagEngineeringMode
     */
    @Test
    public void test_endDiagEngineeringMode() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mDiagEngModeManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, mDiagEngModeManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.startDiagEngineeringMode(0, mIRadioServiceDiagCallback);
        when(mDiagEngModeManager.endDiagEngineeringMode(0)).thenReturn(0);
        int result = mRadioServiceManager.endDiagEngineeringMode(0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test endDiagEngineeringMode else
     */
    @Test
    public void test_endDiagEngineeringModeManagerNull() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mDiagEngModeManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, mDiagEngModeManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.startDiagEngineeringMode(0, mIRadioServiceDiagCallback);
        when(mDiagEngModeManager.endDiagEngineeringMode(0)).thenReturn(0);
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mDiagEngModeManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, null);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.endDiagEngineeringMode(0);
    }

    /**
     * @brief Method to test requestGetCurrentStation
     */
    @Test
    public void test_requestGetCurrentStation() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mDiagEngModeManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, mDiagEngModeManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        when(mDiagEngModeManager.requestGetCurrentStation(anyInt(), anyInt())).thenReturn(0);
        int result = mRadioServiceManager.requestGetCurrentStation(anyInt(), anyInt());
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test requestGetCurrentStation else
     */
    @Test
    public void test_requestGetCurrentStationModeManagerNull() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mDiagEngModeManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, mDiagEngModeManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        when(mDiagEngModeManager.requestGetCurrentStation(anyInt(), anyInt())).thenReturn(0);
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mDiagEngModeManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, null);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.requestGetCurrentStation(anyInt(), anyInt());
    }

    /**
     * @brief Method to test requestGetSignalQualityAm
     */
    @Test
    public void test_requestGetSignalQualityAm() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mDiagEngModeManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, mDiagEngModeManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.startDiagEngineeringMode(0, mIRadioServiceDiagCallback);
        when(mDiagEngModeManager.requestGetSignalQualityAm(anyInt(), anyInt())).thenReturn(0);
        int result = mRadioServiceManager.requestGetSignalQualityAm(anyInt(), anyInt());
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test requestGetSignalQualityAm else
     */
    @Test
    public void test_requestGetSignalQualityManagerNull() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mDiagEngModeManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, mDiagEngModeManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        when(mDiagEngModeManager.requestGetSignalQualityAm(anyInt(), anyInt())).thenReturn(0);
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mDiagEngModeManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, null);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.requestGetSignalQualityAm(anyInt(), anyInt());
    }

    /**
     * @brief Method to test requestGetAntennaStatus
     */
    @Test
    public void test_requestGetAntennaStatus() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mDiagEngModeManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, mDiagEngModeManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        when(mDiagEngModeManager.requestGetAntennaStatus(anyInt(), anyInt())).thenReturn(0);
        int result = mRadioServiceManager.requestGetAntennaStatus(anyInt(), anyInt());
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test requestGetAntennaStatus else
     */
    @Test
    public void test_requestGetAntennaStatusZero() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mDiagEngModeManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, mDiagEngModeManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.startDiagEngineeringMode(0, mIRadioServiceDiagCallback);
        when(mDiagEngModeManager.requestGetAntennaStatus(anyInt(), anyInt())).thenReturn(0);
        mRadioServiceManager.requestGetAntennaStatus(anyInt(), anyInt());
    }

    /**
     * @brief Method to test requestGetSignalQualityFm
     */
    @Test
    public void test_requestGetSignalQualityFm() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mDiagEngModeManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, mDiagEngModeManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.startDiagEngineeringMode(0, mIRadioServiceDiagCallback);
        when(mDiagEngModeManager.requestGetSignalQualityFm(anyInt(), anyInt())).thenReturn(0);
        int result = mRadioServiceManager.requestGetSignalQualityFm(anyInt(), anyInt());
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test requestGetSignalQualityFm DiagEngModeManagerNull
     */
    @Test
    public void test_requestGetSignalQualityFmModeManagerNull() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mDiagEngModeManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, mDiagEngModeManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.startDiagEngineeringMode(0, mIRadioServiceDiagCallback);
        when(mDiagEngModeManager.requestGetSignalQualityFm(anyInt(), anyInt())).thenReturn(0);
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mDiagEngModeManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, null);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.requestGetSignalQualityFm(anyInt(), anyInt());
    }

    /**
     * @brief Method to test requestGetSignalQualityDab
     */
    @Test
    public void test_requestGetSignalQualityDab() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mDiagEngModeManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, mDiagEngModeManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.startDiagEngineeringMode(0, mIRadioServiceDiagCallback);
        when(mDiagEngModeManager.requestGetSignalQualityDab(anyInt(), anyInt())).thenReturn(0);
        int result = mRadioServiceManager.requestGetSignalQualityDab(anyInt(), anyInt());
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test requestGetSignalQualityDab DiagEngModeManagerNull
     */
    @Test
    public void test_requestGetSignalQualityDabModeManagerNull() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mDiagEngModeManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, mDiagEngModeManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.startDiagEngineeringMode(0, mIRadioServiceDiagCallback);
        when(mDiagEngModeManager.requestGetSignalQualityDab(anyInt(), anyInt())).thenReturn(0);
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mDiagEngModeManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, null);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.requestGetSignalQualityDab(anyInt(), anyInt());
    }

    /**
     * @brief Method to test getAf
     */
    @Test
    public void test_getAf() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mDiagEngModeManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, mDiagEngModeManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.startDiagEngineeringMode(0, mIRadioServiceDiagCallback);
        when(mDiagEngModeManager.getAf()).thenReturn(0);
        int result = mRadioServiceManager.getAf();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test getAf DiagEngModeManagerNull
     */
    @Test
    public void test_getAfDiagEngModeManagerNull() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mDiagEngModeManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, mDiagEngModeManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.startDiagEngineeringMode(0, mIRadioServiceDiagCallback);
        when(mDiagEngModeManager.getAf()).thenReturn(0);
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mDiagEngModeManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, null);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.getAf();
    }


    /**
     * @brief Method to test requestGetRadioHistoricalData
     */
    @Test
    public void test_requestGetRadioHistoricalData() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mDiagEngModeManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, mDiagEngModeManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.startDiagEngineeringMode(0, mIRadioServiceDiagCallback);
        when(mDiagEngModeManager.requestGetRadioHistoricalData(anyInt(), anyInt())).thenReturn(0);
        int result = mRadioServiceManager.requestGetRadioHistoricalData(anyInt(), anyInt());
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test requestGetRadioHistoricalData
     */
    @Test
    public void test_requestGetRadioHistoricalModeManagerNull() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mDiagEngModeManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, mDiagEngModeManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.startDiagEngineeringMode(0, mIRadioServiceDiagCallback);
        when(mDiagEngModeManager.requestGetRadioHistoricalData(anyInt(), anyInt())).thenReturn(0);
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mDiagEngModeManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, null);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.requestGetRadioHistoricalData(anyInt(), anyInt());
    }

    /**
     * @brief Method to test requestTuneFrequency
     */
    @Test
    public void test_requestTuneFrequency() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mDiagEngModeManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, mDiagEngModeManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.startDiagEngineeringMode(0, mIRadioServiceDiagCallback);
        when(mDiagEngModeManager.requestTuneFrequency(anyInt(), anyInt(), anyInt())).thenReturn(0);
        int result = mRadioServiceManager.requestTuneFrequency(0, 0, 0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test requestTuneFrequency else part
     */
    @Test
    public void test_requestTuneFrequencyModeManagerNull() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mDiagEngModeManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, null);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.requestTuneFrequency(0, 0, 0);
    }

    /**
     * @brief Method to test requestStep
     */
    @Test
    public void test_requestStep() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mDiagEngModeManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, mDiagEngModeManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.startDiagEngineeringMode(0, mIRadioServiceDiagCallback);
        when(mDiagEngModeManager.requestStep(anyInt(), anyInt(), anyInt())).thenReturn(0);
        int result = mRadioServiceManager.requestStep(0, 0, 0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test requestStep DiagEngModeManagerNull
     */
    @Test
    public void test_requestStepDiagEngModeManagerNull() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mDiagEngModeManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, null);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.requestStep(0, 0, 0);
    }

    /**
     * @brief Method to test requestSeek
     */
    @Test
    public void test_requestSeek() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mDiagEngModeManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, mDiagEngModeManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        int result = mRadioServiceManager.requestSeek(0, 0, 0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test requestSeek else
     */
    @Test
    public void test_requestSeekDiagManagerNull() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mDiagEngModeManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, null);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.requestSeek(0, 0, 0);
    }

    /**
     * @brief Method to test requestCancelSeek
     */
    @Test
    public void test_requestCancelSeek() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mDiagEngModeManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, mDiagEngModeManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        int result = mRadioServiceManager.requestCancelSeek();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test requestCancelSeek else
     */
    @Test
    public void test_requestCancelSeekModeManagerNull() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mDiagEngModeManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, null);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.requestCancelSeek();
    }

    /**
     * @brief Method to test requestStopSeek
     */
    @Test
    public void test_requestStopSeek() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mDiagEngModeManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, mDiagEngModeManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        when(mDiagEngModeManager.requestStopSeek()).thenReturn(0);
        int result = mRadioServiceManager.requestStopSeek();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test requestStopSeek else part
     */
    @Test
    public void test_requestStopSeekModeManagerNull() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mDiagEngModeManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, mDiagEngModeManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        when(mDiagEngModeManager.requestStopSeek()).thenReturn(0);
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mDiagEngModeManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, null);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.requestStopSeek();
    }


    /**
     * @brief Method to test announcementBandChange
     */
    @Test
    public void test_announcementBandChange() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mRadioMediaDiagNotifications");
            FieldSetter.setField(mRadioServiceManager, stepExprField, mRadioMediaDiagNotifications);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        when(mDiagEngModeManager.requestChangeBand(anyInt())).thenReturn(0);
        int result = mRadioServiceManager.announcementBandChange(0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test requestChangeBand else part
     */
    @Test
    public void test_announcementBandChangeNull() {
        mRadioServiceManager.startDiagEngineeringMode(0, mIRadioServiceDiagCallback);
        when(mDiagEngModeManager.requestChangeBand(anyInt())).thenReturn(0);
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mRadioMediaDiagNotifications");
            FieldSetter.setField(mRadioServiceManager, stepExprField, null);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.announcementBandChange(0);
    }

    /**
     * @brief Method to test requestChangeBand
     */
    @Test
    public void test_requestChangeBand() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mRadioMediaDiagNotifications");
            FieldSetter.setField(mRadioServiceManager, stepExprField, mRadioMediaDiagNotifications);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        when(mDiagEngModeManager.requestChangeBand(anyInt())).thenReturn(0);
        int result = mRadioServiceManager.requestChangeBand(0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test requestChangeBand else part
     */
    @Test
    public void test_requestChangeBandManagerNull() {
        mRadioServiceManager.startDiagEngineeringMode(0, mIRadioServiceDiagCallback);
        when(mDiagEngModeManager.requestChangeBand(anyInt())).thenReturn(0);
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mRadioMediaDiagNotifications");
            FieldSetter.setField(mRadioServiceManager, stepExprField, null);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.requestChangeBand(0);
    }

    /**
     * @brief Method to test onDiagAudioFocusChange
     */
    @Test
    public void test_onDiagAudioFocusChange() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mDiagEngModeManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, mDiagEngModeManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.onDiagAudioFocusChange(0);
    }

    /**
     * @brief Method to test onDiagAudioFocusChange else part
     */
    @Test
    public void test_onDiagAudioFocusChangeNull() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mDiagEngModeManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, null);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.onDiagAudioFocusChange(0);
    }


    /**
     * @brief Method to test requestWriteDevice
     */
    @Test
    public void test_requestWriteDevice() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mDiagEngModeManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, mDiagEngModeManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        when(mDiagEngModeManager.requestWriteDevice(anyInt(), anyString())).thenReturn(0);
        int result = mRadioServiceManager.requestWriteDevice(0, "writeData");
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test requestWriteDevice else part
     */
    @Test
    public void test_requestWriteDeviceManagerNull() {
        mRadioServiceManager.startDiagEngineeringMode(0, mIRadioServiceDiagCallback);
        when(mDiagEngModeManager.requestWriteDevice(anyInt(), anyString())).thenReturn(0);
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mDiagEngModeManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, null);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.requestWriteDevice(0, "writeData");
    }

    /**
     * @brief Method to test requestReadDevice
     */
    @Test
    public void test_requestReadDevice() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mDiagEngModeManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, mDiagEngModeManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        when(mDiagEngModeManager.requestReadDevice(anyInt(), anyString())).thenReturn(0);
        int result = mRadioServiceManager.requestReadDevice(0, "readAddress");
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test requestReadDevice else part
     */
    @Test
    public void test_requestReadDeviceEngModeManagerNull() {
        mRadioServiceManager.startDiagEngineeringMode(0, mIRadioServiceDiagCallback);
        when(mDiagEngModeManager.requestReadDevice(anyInt(), anyString())).thenReturn(0);
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mDiagEngModeManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, null);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.requestReadDevice(0, "readAddress");
    }

    /**
     * @brief Method to test setMixedPresetIndex
     */
    @Test
    public void test_setMixedPresetIndex() {
        mRadioServiceManager.setMixedPresetIndex(0);
    }

    /**
     * @brief Method to test changeActiveRadio
     */
    @Test
    public void test_changeActiveRadio() {
        int result = mRadioServiceManager.changeActiveRadio(true);
        Assert.assertEquals(-1, result);
    }

    /**
     * @brief Method to test changeActiveRadio false condition
     */
    @Test
    public void test_changeActiveRadioFalse() {
        int result = mRadioServiceManager.changeActiveRadio(false);
        Assert.assertEquals(-1, result);
    }

    /**
     * @brief Method to test getConfiguredRegion
     */
    @Test
    public void test_getConfiguredRegion() {
        String expected = "test";
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mDiagEngModeManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, mDiagEngModeManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.startDiagEngineeringMode(0, mIRadioServiceDiagCallback);
        when(mDiagEngModeManager.getConfiguredRegion()).thenReturn(expected);
        String result = mRadioServiceManager.getConfiguredRegion();
        Assert.assertEquals(expected, result);
    }

    /**
     * @brief Method to test getConfiguredRegion else
     */
    @Test
    public void test_getConfiguredRegionModeManagerNull() {
        String expected = "test";
        mRadioServiceManager.startDiagEngineeringMode(0, mIRadioServiceDiagCallback);
        when(mDiagEngModeManager.getConfiguredRegion()).thenReturn(expected);
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mDiagEngModeManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, null);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.getConfiguredRegion();
    }

    /**
     * @throws NoSuchFieldException:   Thrown when intended field is not found
     * @throws IllegalAccessException: Thrown when field is illegally accessed
     * @brief Method called when releasing an object
     */
    @After
    public void releaseObj() throws NoSuchFieldException, IllegalAccessException {
        mRadioServiceManager = null;
        String CONST_SINGLETON_INSTANCE_NAME = "sRadioServiceManager";
        resetSingleton(RadioServiceManager.class, CONST_SINGLETON_INSTANCE_NAME);
    }

    /**
     * @brief Method to test skipStation with valid parameters
     */
    @Test
    public void test_skipStationNormal() {
        try {
            setReflectPrivateField("mDabManager")
                    .set(mRadioServiceManager, mDabManager);
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        }
        mRadioServiceManager.skipStation(RadioConstants.Direction.DIRECTION_UP, RadioConstants.ZERO_VALUE,
                RadioConstants.ONE_VALUE);
        assertNotNull(mRadioServiceManager);
    }

    /**
     * @brief Method to test skipStation with invalid parameters
     */
    @Test
    public void test_skipStationAbnormal() {
        try {
            setReflectPrivateField("mDabManager")
                    .set(mRadioServiceManager, null);
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        }
        mRadioServiceManager.skipStation(RadioConstants.Direction.DIRECTION_UP, RadioConstants.ZERO_VALUE,
                RadioConstants.ONE_VALUE);
        assertNotNull(mRadioServiceManager);
    }

    /**
     * @brief Method to test getEnsembleList with valid parameters
     */
    @Test
    public void test_getEnsembleListNormal() {
        try {
            setReflectPrivateField("mDabManager")
                    .set(mRadioServiceManager, mDabManager);
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        }
        mRadioServiceManager.getEnsembleList();
        assertNotNull(mRadioServiceManager);
    }

    /**
     * @brief Method to test getEnsembleList with invalid parameters
     */
    @Test
    public void test_getEnsembleListAbnormal() {
        try {
            setReflectPrivateField("mDabManager")
                    .set(mRadioServiceManager, null);
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        }
        mRadioServiceManager.getEnsembleList();
        assertNotNull(mRadioServiceManager);
    }

    /**
     * @brief Method to test getGenreList with valid parameters
     */
    @Test
    public void test_getGenreListNormal() {
        try {
            setReflectPrivateField("mDabManager")
                    .set(mRadioServiceManager, mDabManager);
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        }
        mRadioServiceManager.getGenreList(RadioConstants.Band.BAND_DAB);
        assertNotNull(mRadioServiceManager);
    }

    /**
     * @brief Method to test getGenreList with invalid parameters
     */
    @Test
    public void test_getGenreListAbnormal() {
        try {
            setReflectPrivateField("mDabManager")
                    .set(mRadioServiceManager, null);
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        }
        mRadioServiceManager.getGenreList(RadioConstants.Band.BAND_DAB);
        assertNotNull(mRadioServiceManager);
    }

    /**
     * @brief Method to test setFilteredStationListByPty with valid parameters
     */
    @Test
    public void test_setFilteredStationListByPtyNormal() {
        try {
            setReflectPrivateField("mDabManager")
                    .set(mRadioServiceManager, mDabManager);
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        }
        mRadioServiceManager.setFilteredStationListByPty(RadioConstants.Band.BAND_DAB,
                RadioConstants.ONE_VALUE,
                RadioConstants.SORT_ORDER.SORT_ORDER_ASCENDING, RadioConstants.SORT_MODE.SORT_MODE_SERVICENAME);
        assertNotNull(mRadioServiceManager);
    }

    /**
     * @brief Method to test setFilteredStationListByPty with invalid parameters
     */
    @Test
    public void test_setFilteredStationListByPtyAbnormal() {
        try {
            setReflectPrivateField("mDabManager")
                    .set(mRadioServiceManager, null);
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        }
        mRadioServiceManager.setFilteredStationListByPty(RadioConstants.Band.BAND_DAB, RadioConstants.ONE_VALUE,
                RadioConstants.SORT_ORDER.SORT_ORDER_ASCENDING, RadioConstants.SORT_MODE.SORT_MODE_SERVICENAME);
        assertNotNull(mRadioServiceManager);
    }

    /**
     * @brief Method to test setFilteredStationListByEnsemble with valid parameters
     */
    @Test
    public void test_setFilteredStationListByEnsembleNormal() {
        try {
            setReflectPrivateField("mDabManager")
                    .set(mRadioServiceManager, mDabManager);
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        }
        mRadioServiceManager.setFilteredStationListByEnsemble(RadioConstants.Band.BAND_DAB, RadioConstants.ONE_VALUE,
                RadioConstants.SORT_ORDER.SORT_ORDER_ASCENDING, RadioConstants.SORT_MODE.SORT_MODE_SERVICENAME);
        assertNotNull(mRadioServiceManager);
    }

    /**
     * @brief Method to test setFilteredStationListByEnsemble with invalid parameters
     */
    @Test
    public void test_setFilteredStationListByEnsembleAbnormal() {
        try {
            setReflectPrivateField("mDabManager")
                    .set(mRadioServiceManager, null);
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        }
        mRadioServiceManager.setFilteredStationListByEnsemble(RadioConstants.Band.BAND_DAB,
                RadioConstants.ONE_VALUE,
                RadioConstants.SORT_ORDER.SORT_ORDER_ASCENDING, RadioConstants.SORT_MODE.SORT_MODE_SERVICENAME);
        assertNotNull(mRadioServiceManager);
    }

    /**
     * @param declarable: name of the declared variable
     * @return field: Object of the reflection field
     * @throws NoSuchFieldException: Handles unhandled NoSuchFieldException
     * @brief Method for reflection of private variable.
     */
    private Field setReflectPrivateField(String declarable) throws NoSuchFieldException {
        Field field = mRadioServiceManager.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        return field;
    }

    /**
     * @param className: The SingleTon class name
     * @param fieldName: SingleTon field name
     * @throws NoSuchFieldException:   Thrown when intended field is not found
     * @throws IllegalAccessException: Thrown when field is illegally accessed
     * @brief Method to reset Singleton instance
     */
    public void resetSingleton(Class className, String fieldName) throws NoSuchFieldException, IllegalAccessException {
        Field instance;
        instance = className.getDeclaredField(fieldName);
        if (instance != null) {
            instance.setAccessible(true);
            instance.set(null, null);
        }
    }

    /**
     * @brief Method to test getMarketArea
     */
    @Test
    public void test_getMarketArea() {
        try {
            PowerMockito.whenNew(VCByte.class).withNoArguments().thenReturn(mMarketType);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.getMarketArea();
    }

    /**
     * @brief Method to test getMarketArea Invalid
     */
    @Test
    public void test_getMarketAreaInvalid() {
        try {
            PowerMockito.whenNew(VCByte.class).withNoArguments().thenReturn(mMarketType);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        when(VehicleConfigManager.getInstance().getByte(
                RadioConstants.VehicleConfigProxi.PROXI_FM2_PRESENCE, mMarketType)).thenReturn(-1);
        mRadioServiceManager.getFm2Presence();
    }

    /**
     * @brief Method to test getFm2Presence
     */
    @Test
    public void test_getFm2Presence() {
        try {
            PowerMockito.whenNew(VCByte.class).withNoArguments().thenReturn(mMarketType);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        PowerMockito.when(RadioManager.getInstance())
                .thenReturn(mRadioManager);
        RadioManager.ModuleProperties moduleProperties = null;
        PowerMockito.when(RadioManager.getInstance().getProperties())
                .thenReturn(moduleProperties);
        mRadioServiceManager.getFm2Presence();
        /*verify(VehicleConfigManager.getInstance(), atLeast(1))
                .getByte(RadioConstants.VehicleConfigProxi.PROXI_FM2_PRESENCE, mock(VCByte.class));*/
    }

    /**
     * @brief Method to test addRadioMediaDiagCallback
     */
    @Test
    public void test_addRadioMediaDiagCallback() throws RemoteException {
        mRadioServiceManager.addRadioMediaDiagCallback(iRadioMediaCallback);
    }

    /**
     * @brief Method to test removeRadioDeviceInfoCallback Null condition
     */
    @Test
    public void test_addRadioMediaDiagCallbackNull() throws RemoteException {
        mRadioServiceManager.addRadioMediaDiagCallback(null);
    }

    /**
     * @brief Method to test addRadioMediaDabPresenceCallback
     */
    @Test
    public void test_addRadioMediaDabPresenceCallback() throws RemoteException {
        mRadioServiceManager.addRadioMediaDabPresenceCallback(iRadioMediaCallback);
    }

    /**
     * @brief Method to test addRadioMediaDabPresenceCallback Null condition
     */
    @Test
    public void test_addRadioMediaDabPresenceCallbackNull() throws RemoteException {
        mRadioServiceManager.addRadioMediaDabPresenceCallback(null);
    }

    /**
     * @brief Method to test removeRadioMediaDiagCallback
     */
    @Test
    public void test_removeRadioMediaDiagCallback() throws RemoteException {
        mRadioServiceManager.removeRadioMediaDiagCallback(iRadioMediaCallback);
    }

    /**
     * @brief Method to test removeRadioMediaDiagCallback Null condition
     */
    @Test
    public void test_removeRadioMediaDiagCallbackNull() throws RemoteException {
        mRadioServiceManager.removeRadioMediaDiagCallback(null);
    }


    /**
     * @brief Method to test removeRadioMediaDabPresenceCallback
     */
    @Test
    public void test_removeRadioMediaDabPresenceCallback() throws RemoteException {
        mRadioServiceManager.removeRadioMediaDabPresenceCallback(iRadioMediaCallback);
    }

    /**
     * @brief Method to test removeRadioMediaDabPresenceCallback Null condition
     */
    @Test
    public void test_removeRadioMediaDabPresenceCallbackNull() throws RemoteException {
        mRadioServiceManager.removeRadioMediaDabPresenceCallback(null);
    }


    /**
     * @brief Method to test getFm2Presence Invalid
     */
    @Test
    public void test_getFm2PresenceInvalid() {
        try {
            PowerMockito.whenNew(VCByte.class).withNoArguments().thenReturn(mMarketType);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        when(VehicleConfigManager.getInstance().getByte(
                RadioConstants.VehicleConfigProxi.PROXY_MARKET_AREA, mMarketType)).thenReturn(-1);
        mRadioServiceManager.getMarketArea();
    }

    /**
     * @brief Method to test getServiceFollowing
     */
    @Test
    public void test_getServiceFollowing() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mRadioBandManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, mRadioBandManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.getServiceFollowing();
    }

    /**
     * @brief Method to test getServiceFollowing else part
     */
    @Test
    public void test_getServiceFollowingNull() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mRadioBandManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, null);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.getServiceFollowing();
    }

    /**
     * @brief Method to test getMarketType
     */
    @Test
    public void test_getMarketType() {
        mRadioServiceManager.getMarketType();
    }

    /**
     * @brief Method to test setServiceFollowing
     */
    @Test
    public void test_setServiceFollowing() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mRadioSettingsManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, mRadioSettingsManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mRadioSettingsManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, null);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.setServiceFollowing(1);
    }

    /**
     * @brief Method to test setAnnouncementType
     */
    @Test
    public void test_setAnnouncementType() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mRadioBandManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, mRadioBandManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }

        List<AnnouncementSettingInfo> a = new ArrayList<>();
        mRadioServiceManager.setAnnouncementType(a, 1);
    }

    /**
     * @brief Method to test setAnnouncementType else part
     */
    @Test
    public void test_setAnnouncementTypeNull() {

        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mRadioBandManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, null);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        List<AnnouncementSettingInfo> a = new ArrayList<>();
        mRadioServiceManager.setAnnouncementType(a, 1);
    }

    /**
     * @brief Method to test setAnnouncementDisableButton
     */
    @Test
    public void test_setAnnouncementDisableButton() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mRadioBandManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, mRadioBandManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        List<AnnouncementSettingInfo> a = new ArrayList<>();
        mRadioServiceManager.setAnnouncementDisableButton(a, 1);
    }

    /**
     * @brief Method to test setAnnouncementDisableButton else part
     */
    @Test
    public void test_setAnnouncementDisableButtonNull() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mRadioBandManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, null);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        List<AnnouncementSettingInfo> a = new ArrayList<>();
        mRadioServiceManager.setAnnouncementDisableButton(a, 1);
    }


    /**
     * @brief Method to test removeRadioDeviceInfoCallback
     */
    @Test
    public void test_removeRadioDeviceInfoCallback() {
        mRadioServiceManager.removeRadioDeviceInfoCallback(0, iRadioDeviceInfoCallback);
    }

    /**
     * @brief Method to test removeRadioDeviceInfoCallback Null condition
     */
    @Test
    public void test_removeRadioDeviceInfoCallbackNull() {
        mRadioServiceManager.removeRadioDeviceInfoCallback(0, null);
    }

    /**
     * @brief Method to test addRadioDeviceInfoCallback
     */
    @Test
    public void test_addRadioDeviceInfoCallback() {
        mRadioServiceManager.addRadioDeviceInfoCallback(0, iRadioDeviceInfoCallback);
    }

    /**
     * @brief Method to test removeRadioDeviceInfoCallback Null condition
     */
    @Test
    public void test_addRadioDeviceInfoCallbackNull() {
        mRadioServiceManager.addRadioDeviceInfoCallback(0, null);
    }


    /**
     * @brief Method to test  removeHardwareInspectionCallback
     */
    @Test
    public void test_removeHardwareInspectionCallback() {
        mRadioServiceManager.removeHardwareInspectionCallback(iRadioHardwareInspectionCallback);
    }

    /**
     * @brief Method to test removeRadioDeviceInfoCallback Null condition
     */
    @Test
    public void test_removeHardwareInspectionCallbackNull() {
        mRadioServiceManager.removeHardwareInspectionCallback(null);
    }

    /**
     * @brief Method to test addHardwareInspectionCallbac
     */
    @Test
    public void test_addHardwareInspectionCallback() {
        mRadioServiceManager.addHardwareInspectionCallback(iRadioHardwareInspectionCallback);
    }


    /**
     * @brief Method to test removeRadioDeviceInfoCallback .
     */
    @Test
    public void test_setAudioState() {
        PowerMockito.mockStatic(IpcRadioServiceManager.class);
        when(IpcRadioServiceManager.getInstance()).thenReturn(mIpcRadioServiceManager);
        when(mRadioCommonInfo.isRadioSource()).thenReturn(true);
        when(mRadioCommonInfo.getCurrentStationInfo()).thenReturn(new StationInfo());
        mRadioServiceManager.setAudioState(0);

    }

    /**
     * @brief Method to test removeRadioDeviceInfoCallback .
     */
    @Test
    public void test_setAudioStateNotRadio() {
        PowerMockito.mockStatic(IpcRadioServiceManager.class);
        when(IpcRadioServiceManager.getInstance()).thenReturn(mIpcRadioServiceManager);
        when(mRadioCommonInfo.isRadioSource()).thenReturn(false);
        when(mRadioCommonInfo.getCurrentStationInfo()).thenReturn(new StationInfo());
        mRadioServiceManager.setAudioState(0);

    }

    /**
     * @brief Method to test getVehicleModel .
     */
    @Test
    public void test_getVehicleModel() {
        int model = mRadioServiceManager.getVehicleModel();
        Assert.assertTrue(model >= 0);
    }

    /**
     * @brief Method to test getConvertedStepToFrequency.
     */
    @Test
    public void test_getConvertedStepToFrequency_am() throws RemoteException {
        when(mAmSettingInfo.getLowerFrequency()).thenReturn(RadioConstants.AM_LOWER_FREQUENCY);
        when(mAmSettingInfo.getStep()).thenReturn(RadioConstants.AM_SPACING);
        int frequency = mRadioServiceManager.getConvertedStepToFrequency(RadioConstants.Band.BAND_AM, 1);
        Assert.assertEquals(540, frequency);
    }

    /**
     * @brief Method to test getConvertedStepToFrequency.
     */
    @Test
    public void test_getConvertedStepToFrequency_fm() throws RemoteException {
        when(mFmSettingInfo.getLowerFrequency()).thenReturn(RadioConstants.FM_LOWER_FREQUENCY);
        when(mFmSettingInfo.getStep()).thenReturn(RadioConstants.FM_SPACING);
        int frequency = mRadioServiceManager.getConvertedStepToFrequency(RadioConstants.Band.BAND_FM, 1);
        Assert.assertEquals(87600, frequency);
    }

    /**
     * @brief Method to test getConvertedStepToFrequency.
     */
    @Test
    public void test_getConvertedStepToFrequency_same() throws RemoteException {
        when(mAmSettingInfo.getLowerFrequency()).thenReturn(RadioConstants.AM_LOWER_FREQUENCY);
        when(mAmSettingInfo.getStep()).thenReturn(RadioConstants.AM_SPACING);
        int frequency = mRadioServiceManager.getConvertedStepToFrequency(RadioConstants.Band.BAND_CURRENT, 1);
        Assert.assertEquals(540, frequency);
    }

    /**
     * @brief Method to test getConvertedStepToFrequency.
     */
    @Test
    public void test_getConvertedStepToFrequency_invalid() throws RemoteException {
        mRadioServiceManager.getConvertedStepToFrequency(RadioConstants.Band.BAND_DAB, 1);
        verify(mAmSettingInfo, never()).getLowerFrequency();
        verify(mFmSettingInfo, never()).getLowerFrequency();
    }

    /**
     * @brief Method to test getConvertedFrequencyToStep.
     */
    @Test
    public void test_getConvertedFrequencyToStep_am() throws RemoteException {
        when(mAmSettingInfo.getLowerFrequency()).thenReturn(RadioConstants.AM_LOWER_FREQUENCY);
        when(mAmSettingInfo.getStep()).thenReturn(RadioConstants.AM_SPACING);
        int step = mRadioServiceManager.getConvertedFrequencyToStep(RadioConstants.Band.BAND_AM,
                540);
        Assert.assertEquals(1, step);
    }

    /**
     * @brief Method to test getConvertedFrequencyToStep.
     */
    @Test
    public void test_getConvertedFrequencyToStep_fm() throws RemoteException {
        when(mFmSettingInfo.getLowerFrequency()).thenReturn(RadioConstants.FM_LOWER_FREQUENCY);
        when(mFmSettingInfo.getStep()).thenReturn(RadioConstants.FM_SPACING);
        int step = mRadioServiceManager.getConvertedFrequencyToStep(RadioConstants.Band.BAND_FM,
                87600);
        Assert.assertEquals(1, step);
    }

    /**
     * @brief Method to test getConvertedFrequencyToStep.
     */
    @Test
    public void test_getConvertedFrequencyToStep_same() throws RemoteException {
        when(mAmSettingInfo.getLowerFrequency()).thenReturn(RadioConstants.AM_LOWER_FREQUENCY);
        when(mAmSettingInfo.getStep()).thenReturn(RadioConstants.AM_SPACING);
        int step = mRadioServiceManager.getConvertedFrequencyToStep(RadioConstants.Band.BAND_CURRENT,
                540);
        Assert.assertEquals(1, step);
    }

    /**
     * @brief Method to test getConvertedFrequencyToStep.
     */
    @Test
    public void test_getConvertedFrequencyToStep_invalid() throws RemoteException {
        mRadioServiceManager.getConvertedFrequencyToStep(RadioConstants.Band.BAND_DAB,
                RadioConstants.AM_LOWER_FREQUENCY);
        verify(mAmSettingInfo, never()).getLowerFrequency();
        verify(mFmSettingInfo, never()).getLowerFrequency();
    }

    /**
     * @brief Method to test getAmSettingInfo().
     */
    @Test
    public void test_getAmSettingInfo() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mAmFmManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, mAmFmManager);

        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mRadioBandManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, mRadioBandManager);

        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        AmSettingInfo amSettingInfo = mRadioServiceManager.getAmSettingInfo();
        Assert.assertNull(amSettingInfo);
    }

    /**
     * @brief Method to test getAmSettingInfo().
     */
    @Test
    public void test_getAmSettingInfo_else() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mAmFmManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, null);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mRadioBandManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, null);

        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        AmSettingInfo amSettingInfo = mRadioServiceManager.getAmSettingInfo();
        Assert.assertNull(amSettingInfo);
    }

    /**
     * @brief Method to test getFmSettingInfo().
     */
    @Test
    public void test_getFmSettingInfo() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mAmFmManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, mAmFmManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mRadioBandManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, mRadioBandManager);

        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        when(mRadioBandManager.getFmSettingInfo()).thenReturn(mFmSettingInfo);
        FmSettingInfo fmSettingInfo = mRadioServiceManager.getFmSettingInfo();
        Assert.assertNotNull(fmSettingInfo);
    }

    /**
     * @brief Method to test getFmSettingInfo().
     */
    @Test
    public void test_getFmSettingInfo_else() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mAmFmManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, null);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mRadioBandManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, null);

        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        FmSettingInfo fmSettingInfo = mRadioServiceManager.getFmSettingInfo();
        Assert.assertNull(fmSettingInfo);
    }

    /**
     * @brief Method to test getLinkMetadataInfo().
     */
    @Test
    public void test_getLinkMetadataInfo() {
        when(mRadioFrameworkInterface.getLinkProgramInformation()).thenReturn(mProgramInfo);
        when(mRadioObjectConverter.convertToRadioMetaInfo(mProgramInfo)).thenReturn(mMetaInfo);
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mMetaInfo");
            FieldSetter.setField(mRadioServiceManager, stepExprField, mMetaInfo);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mMetaInfo");
            FieldSetter.setField(mRadioServiceManager, stepExprField, null);

        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.getLinkMetadataInfo();
    }

    /**
     * @brief Method to test clearFilteredStationList.
     */
    @Test
    public void test_clearFilteredStationList() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mDabManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, mDabManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mDabManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, null);

        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }

        mRadioServiceManager.clearFilteredStationList(1);
    }


    /**
     * @brief Method to test cancelCurrentAnnouncement.
     */
    @Test
    public void test_cancelCurrentAnnouncement() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mRadioBandManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, mRadioBandManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mRadioBandManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, null);

        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }

        mRadioServiceManager.cancelCurrentAnnouncement();
    }

    /**
     * @brief Method to test cancelAnnouncement
     */
    @Test
    public void test_cancelAnnouncement() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mRadioBandManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, mRadioBandManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mRadioBandManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, null);

        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }

        mRadioServiceManager.cancelAnnouncement(new StationIdInfo(), 1);
    }

    /**
     * @brief Method to test tuneAnnouncement
     */
    @Test
    public void test_tuneAnnouncement() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mRadioBandManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, mRadioBandManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mRadioBandManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, null);

        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.tuneAnnouncement(new StationIdInfo(), 1);
    }

    /**
     * @brief Method to test requestAlbumArt
     */
    @Test
    public void test_requestAlbumArt() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mRadioBandManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, mRadioBandManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mRadioBandManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, null);

        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.requestAlbumArt(1);
    }

    /**
     * @brief Method to test setPhaseDiversity
     */
    @Test
    public void test_setPhaseDiversity() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mRadioBandManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, mRadioBandManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mRadioBandManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, null);

        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.setPhaseDiversity(1);
    }

    /**
     * @brief Method to test getDabSettingsInfo
     */
    @Test
    public void test_getDabSettingsInfo() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mRadioBandManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, mRadioBandManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mRadioBandManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, null);

        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.getDabSettingsInfo();
    }

    /**
     * @brief Method to test updateDabPresence
     */
    @Test
    public void test_updateDabPresence() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mMediaDabPresenceNotification ");
            FieldSetter.setField(mRadioServiceManager, stepExprField, mMediaDabPresenceNotification);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mRadioBandManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, null);

        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.updateDabPresence(true);
    }

    /**
     * @brief Method to test requestDabPresence
     */
    @Test
    public void test_requestDabPresence() {
        mRadioServiceManager.requestDabPresence();
    }

    /**
     * @brief Method to test getVenderInfo
     */
    @Test
    public void test_getVenderInfo() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mVendorInfo");
            FieldSetter.setField(mRadioServiceManager, stepExprField, mVendorInfo);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mVendorInfo");
            FieldSetter.setField(mRadioServiceManager, stepExprField, null);

        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.getVenderInfo();
    }

    /**
     * @brief Method to test getMixedPresetCount
     */
    @Test
    public void test_getMixedPresetCount() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mPresetManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, mPresetManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mPresetManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, null);

        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.getMixedPresetCount();
    }

    /**
     * @brief Method to test savePresetCount
     */
    @Test
    public void test_savePresetCount() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mPresetManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, mPresetManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mPresetManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, null);

        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
            mRadioServiceManager.savePresetCount(1);

        }
    }

    /**
     * @brief Method to test updateListWhenDabAnnouncementEnabled
     */
    @Test
    public void test_updateListWhenDabAnnouncementEnabled() {
        try {
            Whitebox.invokeMethod(mRadioServiceManager, "updateListWhenDabAnnouncementEnabled");
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    /**
     * @brief Method to test disableAllAnnouncements
     */

    @Test
    public void test_disableAllAnnouncements() {
        try {
            Whitebox.invokeMethod(mRadioServiceManager, "disableAllAnnouncements");
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    /**
     * @brief Method to test updateAnnouncementDataWithSettingValue
     */

    @Test
    public void test_updateAnnouncementDataWithSettingValue() {
        try {
            Whitebox.invokeMethod(mRadioServiceManager, "updateAnnouncementDataWithSettingValue");
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    /**
     * @brief Method to test notifyFrameworkRadioSettings
     */
    @Test
    public void test_notifyFrameworkRadioSettings() {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mRadioBandManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, mRadioBandManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.notifyFrameworkRadioSettings();
    }

    /**
     * @brief Method to test disableAnnouncement
     */
    @Test
    public void test_disableAnnouncement() {
        mRadioServiceManager.disableAnnouncement(0);
    }

    /**
     * @brief Method to test getSlideShowStatusFromCache
     */
    @Test
    public void test_getSlideShowStatusFromCache() {
        mRadioServiceManager.getSlideShowStatusFromCache();

    }

    @Test
    public void test_getAfStatusFromCashe() throws Exception {
       mRadioServiceManager .getAfStatusFromCashe();
    }

    @Test
    public void test_setAf() throws Exception {
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mRadioBandManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, mRadioBandManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.setAf(1);
        try {
            Field stepExprField = mRadioServiceManager.getClass().getDeclaredField("mRadioBandManager");
            FieldSetter.setField(mRadioServiceManager, stepExprField, null);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mRadioServiceManager.setAf(1);
    }

    @Test (expected = IllegalArgumentException.class)
    public void test_getConvertedFrequencyToChannelLabel() throws Exception {
        mRadioServiceManager.getConvertedFrequencyToChannelLabel(1,1);
    }

    @Test (expected = IllegalArgumentException.class)
    public void test_getConvertedChannelLabelToFrequency() throws Exception {
        mRadioServiceManager.getConvertedChannelLabelToFrequency(1,"");
    }

    @Test
    public void test_createAnnouncmentListWithAlarm() throws Exception {
        Whitebox.invokeMethod(mRadioServiceManager, "createAnnouncmentListWithAlarm", new ArrayList<>());
    }

    @Test
    public void test_announcementParser() throws Exception {
        ArrayList<Integer> arrayList = new ArrayList<>();
        arrayList.add(RadioConstants.AnnouncementType.TYPE_DAB_ALARM);
        arrayList.add(RadioConstants.AnnouncementType.TYPE_RDS_PTY_ALARM);
        arrayList.add(RadioConstants.AnnouncementType.TYPE_DAB_EVENT_ANNOUNCEMENTS);
        arrayList.add(RadioConstants.AnnouncementType.TYPE_DAB_FIANANCIAL_REPORT);
        arrayList.add(RadioConstants.AnnouncementType.TYPE_DAB_NEWS_FLASH);
        arrayList.add(RadioConstants.AnnouncementType.TYPE_DAB_PROGRAM_INFORMATION);
        arrayList.add(RadioConstants.AnnouncementType.TYPE_DAB_SPECIAL_EVENT);
        arrayList.add(RadioConstants.AnnouncementType.TYPE_DAB_SPORT_REPORT);
        arrayList.add(RadioConstants.AnnouncementType.TYPE_DAB_TRANSPORT_FLASH);
        arrayList.add(RadioConstants.AnnouncementType.TYPE_DAB_WARNING_AND_SERVICE);
        arrayList.add(RadioConstants.AnnouncementType.TYPE_DAB_AREA_WEATHER_FLASH);
        arrayList.add(RadioConstants.AnnouncementType.TYPE_DAB_ROAD_TRAFFIC_FLASH);
        arrayList.add(RadioConstants.AnnouncementType.TYPE_RDS_TRAFFIC);
        arrayList.add(RadioConstants.AnnouncementType.TYPE_DAB_DAB_ANNOUNCEMENT);
        List<AnnouncementSettingInfo> list = new ArrayList<>();
        for (Integer integer : arrayList) {
            AnnouncementSettingInfo settingInfo = new AnnouncementSettingInfo();
            settingInfo.setType(integer);
            list.add(settingInfo);
        }
        Whitebox.invokeMethod(mRadioServiceManager, "announcementParser", list);
    }

    @Test
    public void test_getAnnouncementStatusFromCache() throws Exception {
        ArrayList<Integer> arrayList = new ArrayList<>();
        arrayList.add(SysInterfaceConstant.Kind.RADIO_DAB_ALARM_RES);
        arrayList.add(SysInterfaceConstant.Kind.RADIO_DAB_EVENT_ANNOUNCEMENT_RES);
        arrayList.add(SysInterfaceConstant.Kind.RADIO_DAB_FINANCIAL_REPORT_RES);
        arrayList.add(SysInterfaceConstant.Kind.RADIO_DAB_NEWS_FLASH_RES);
        arrayList.add(SysInterfaceConstant.Kind.RADIO_DAB_PROGRAM_INFORMATION_RES);
        arrayList.add(SysInterfaceConstant.Kind.RADIO_DAB_SPECIAL_EVENT_RES);
        arrayList.add(SysInterfaceConstant.Kind.RADIO_DAB_SPORT_REPORT_RES);
        arrayList.add(SysInterfaceConstant.Kind.RADIO_DAB_TRANSPORT_FLASH_RES);
        arrayList.add(SysInterfaceConstant.Kind.RADIO_DAB_WARNING_ANNOUNCEMENT_RES);
        arrayList.add(SysInterfaceConstant.Kind.RADIO_DAB_WEATHER_FLASH_RES);
        arrayList.add(SysInterfaceConstant.Kind.RADIO_DAB_ROAD_TRAFFIC_FLASH_RES);
        arrayList.add(SysInterfaceConstant.Kind.RADIO_TRAFFIC_ANNOUNCEMENT_RES);
        arrayList.add(SysInterfaceConstant.Kind.RADIO_DAB_ANNOUNCEMENT_RES);
        arrayList.add(SysInterfaceConstant.Kind.RADIO_EMERGENCY_ALARM_RES);
        List<AnnouncementSettingInfo> list = new ArrayList<>();
        for (Integer integer : arrayList) {
            AnnouncementSettingInfo settingInfo = new AnnouncementSettingInfo();
            settingInfo.setType(integer);
            list.add(settingInfo);
        }
        Whitebox.invokeMethod(mRadioServiceManager, "getAnnouncementStatusFromCache", true);
    }

    @Test
    public void test_getServiceFollowingFromCache() throws Exception {
        mRadioServiceManager.getServiceFollowingFromCache();
    }
}