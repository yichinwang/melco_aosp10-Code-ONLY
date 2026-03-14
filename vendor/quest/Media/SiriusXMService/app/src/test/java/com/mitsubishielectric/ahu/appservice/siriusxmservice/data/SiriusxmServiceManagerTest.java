/*
 * @file      SiriusxmServiceManagerTest.java
 * @brief     SiriusXM service manager testing class file.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth TS
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data;

import android.app.UiModeManager;
import android.content.ContentValues;
import android.content.Context;
import android.content.res.Configuration;
import android.net.Uri;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.RemoteCallbackList;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.diagnostics.EngineeringModeManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.diagnostics.SiriusxmFactoryResetManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.driverdistraction.DriverDistractionManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.externalinputkey.ExternalInputKeyServiceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.fwinterface.Account;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.fwinterface.Alert;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.fwinterface.Browse;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.fwinterface.Controls;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.fwinterface.Diag;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.fwinterface.FwImages;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.fwinterface.FwInitialization;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.fwinterface.Preset;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.fwinterface.Related;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.fwinterface.SiriusxmObjectConverter;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.phone.DeviceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.phone.PhoneManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.preset.PresetManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.profile.ProfileManager;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.EmmaHelper;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.ServiceUtil;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmAudioManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmCommonInfo;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmExtendedServiceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmNotifications;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.TestUtils;
import com.mitsubishielectric.ahu.efw.lib.common.Error;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.DdControlServiceManager;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclic;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.AntennaStatusInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ArtistSongAlertInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.DownloadingImageStatus;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ISiriusxmDiagCallback;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ISiriusxmDiagnosticCallback;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ISiriusxmFirmwareUpdateListener;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ISiriusxmServiceCallback;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetadataInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ModuleVersionInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SignalQualityInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SubscriptionInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.siriusxm.emma.generated.EmmaAntennaStateType;
import com.siriusxm.emma.generated.AntennaState;
import com.siriusxm.emma.generated.EmmaAntennaStateType;
import com.siriusxm.emma.generated.IAntennaStatus;
import com.siriusxm.emma.generated.IAudioPlayerService;
import com.siriusxm.emma.generated.IUserDataService;
import com.siriusxm.emma.generated.ServiceManager;
import com.siriusxm.emma.generated.ServiceStatus;
import com.siriusxm.emma.generated.StatusCode;

import org.junit.After;
import org.junit.Assert;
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
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SxmConstants.LAST_TUNED_CHANNEL_NUMBER;
import static com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants.ImageType.CHANNEL_LIST_LOGO;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.constructorsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief Junit Test class for SiriusxmServiceManager.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({
        VCByte.class,
        Uri.class,
        VehicleConfigManager.class,
        LogUtility.class,
        IAudioPlayerService.class,
        SiriusxmServiceManager.class,
        SiriusxmCommonInfo.class,
        ServiceUtil.class,
        FwImages.class,
        EmmaAntennaStateType.class,
        DdControlServiceManager.class,
        AntennaState.class,
        IAntennaStatus.AntennaState.class,
        EngineeringModeManager.class,
        SiriusxmExtendedServiceManager.class,
        SiriusxmFactoryResetManager.class,
        ExternalInputKeyServiceManager.class,
        SiriusxmObjectConverter.class,
        EmmaHelper.class, LogdogCyclic.class})
@PowerMockListener(AnnotationEnabler.class)
@SuppressStaticInitializationFor({"com.siriusxm.emma.generated.AntennaState"})
public class SiriusxmServiceManagerTest {

    /**
     * Member variable for keeping the SiriusxmServiceManager instance
     */
    private
    SiriusxmServiceManager mSiriusxmServiceManager;

    /**
     * Member variable for keeping array of callback listeners for Engineering mode.
     */
    @Mock
    RemoteCallbackList<ISiriusxmDiagnosticCallback> mEngModeCallbackList;
    /**
     * Member variable for keeping array of callback listeners for Engineering mode.
     */
    @Mock
    private SiriusxmFactoryResetManager mSxmFactoryResetManager;
    /**
     * Member variable for keeping array of callback listeners for Engineering mode.
     */
    @Mock
    RemoteCallbackList<ISiriusxmDiagCallback> mDiagCallbackList;

    /**
     * Member variable for keeping the ISiriusxmServiceCallback instance
     */
    @Mock
    private
    RemoteCallbackList<ISiriusxmServiceCallback> mCallbackList;

    /**
     * Member variable for keeping the ISiriusxmFirmwareUpdateListener instance.
     */
    @Mock
    private
    RemoteCallbackList<ISiriusxmFirmwareUpdateListener> mFwUpdateCallbackList;

    /**
     * Member variable for keeping the SiriusxmNotifications instance
     */
    @Mock
    private
    SiriusxmNotifications mSiriusxmNotifications;

    /**
     * Member variable for keeping the SiriusxmServiceHandler instance
     */
    @Mock
    private
    SiriusxmServiceHandler mSiriusxmServiceHandler;

    /**
     * Member variable for keeping the instance of FwInitialization class object.
     */
    @Mock
    private FwInitialization mFwInitialization;

    /**
     * Member variable for keeping the instance of Control class object.
     */
    @Mock
    private Controls mControl;

    /**
     * Member variable for keeping the instance of Alert class object.
     */
    @Mock
    private Alert mAlert;

    /**
     * Member variable for keeping the instance of Browse class object.
     */
    @Mock
    private Browse mBrowse;

    /**
     * Member variable for keeping the instance of FwImages class object.
     */
    @Mock
    private FwImages mFwImages;

    /**
     * Member variable for keeping the instance of Diag class object.
     */
    @Mock
    private Diag mDiag;

    /**
     * Member variable for keeping the instance of Preset class object.
     */
    @Mock
    private Preset mPreset;

    /**
     * Member variable for keeping the instance of Account class object.
     */
    @Mock
    private Account mAccount;

    /**
     * Member variable for keeping the instance of Related class object.
     */
    @Mock
    private Related mRelated;

    /**
     * Member variable for keeping the instance of PhoneManager class object.
     */
    @Mock
    private PhoneManager mPhoneManager;
    /**
     * Member variable for keeping the instance of PhoneManager class object.
     */
    @Mock
    private ProfileManager mProfileManager;

    /**
     * Member variable for keeping the instance of context.
     */
    @Mock
    private Context mContext;

    /**
     * Member variable for keeping the instance of SiriusxmObjectConverter.
     */
    @Mock
    private SiriusxmObjectConverter mSiriusxmObjectConverter;
    /**
     * Member variable for keeping the instance of SiriusxmExtendedServiceManager.
     */
    @Mock
    private SiriusxmExtendedServiceManager mSiriusxmExtendedServiceManager;

    /**
     * Member variable for keeping the instance of AntennaStateType.
     */
    @Mock
    private SiriusxmCommonInfo mSiriusxmCommonInfo;

    /**
     * Member variable for keeping the instance of DeviceManager.
     */
    @Mock
    private DeviceManager mDeviceManager;

    /**
     * Member variable for keeping the instance of SiriusxmAudioManager class object.
     */
    @Mock
    private SiriusxmAudioManager mSiriusxmAudioManager;

    /**
     * Member variable for keeping the instance of PresetManager class object.
     */
    @Mock
    private PresetManager mPresetManager;

    /**
     * Member variable for keeping the instance of EngineeringModeManager.
     */
    @Mock
    private EngineeringModeManager mEngModeManager;

    /**
     * Variable to store LogUtility instance.
     */
    @Mock
    private LogUtility mLogUtility;

    /**
     * Variable to store SiriusxmFactoryResetManager instance.
     */
    @Mock
    private SiriusxmFactoryResetManager mSiriusxmFactoryResetManager;

    /**
     * Variable to store SiriusxmFactoryResetManager instance.
     */

    private IAudioPlayerService mAudioPlayerService;

    /**
     * Variable to store VehicleConfigManager instance.
     */
    @Mock
    private VehicleConfigManager mVehicleConfigManager;

    /**
     * Variable to store EmmaHelper instance.
     */
    @Mock
    private EmmaHelper mEmmaHelper;

    /**
     * Variable to store EmmaAntennaStateType instance.
     */
    EmmaAntennaStateType mEmmaAntennaStateType;

    /**
     * Variable to store DdControlServiceManager instance.
     */
    @Mock
    DdControlServiceManager ddControlServiceManager;

    /**
     * Variable to store ERestrictionState instance.
     */
    ERestrictionState eRestrictionState ;

    /**
     * Variable to store VCByte instance.
     */
    @Mock
    private VCByte mVCByte;

    @Mock
    ServiceManager serviceManager;

    @Mock
    Handler mHandler;


    /**
     * @brief The setup method which will be invoked before all test cases.
     */
    @Before
    public void setUp() throws Exception {

        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(VCByte.class);
        PowerMockito.mockStatic(VehicleConfigManager.class);
        PowerMockito.mockStatic(SiriusxmFactoryResetManager.class);
        PowerMockito.mockStatic(EngineeringModeManager.class);
        PowerMockito.mockStatic(ServiceUtil.class);
        PowerMockito.mockStatic(SiriusxmCommonInfo.class);
        PowerMockito.mockStatic(IAudioPlayerService.class);
        PowerMockito.mockStatic(SiriusxmExtendedServiceManager.class);
        PowerMockito.mockStatic(EmmaHelper.class);

        PowerMockito.whenNew(SiriusxmExtendedServiceManager.class)
                .withNoArguments()
                .thenReturn(mSiriusxmExtendedServiceManager);
        PowerMockito.whenNew(SiriusxmCommonInfo.class)
                .withNoArguments()
                .thenReturn(mSiriusxmCommonInfo);
        PowerMockito.whenNew(VehicleConfigManager.class)
                .withNoArguments()
                .thenReturn(mVehicleConfigManager);

        PowerMockito.whenNew(SiriusxmServiceHandler.class)
                .withArguments(SiriusxmServiceManager.class)
                .thenReturn(mSiriusxmServiceHandler);
        PowerMockito.whenNew(VCByte.class)
                .withNoArguments()
                .thenReturn(mVCByte);

        PowerMockito.whenNew(SiriusxmNotifications.class)
                .withArguments(SiriusxmServiceHandler.class)
                .thenReturn(mSiriusxmNotifications);
        PowerMockito.whenNew(SiriusxmFactoryResetManager.class)
                .withNoArguments()
                .thenReturn(mSiriusxmFactoryResetManager);

        PowerMockito.whenNew(RemoteCallbackList.class)
                .withNoArguments()
                .thenReturn(mCallbackList);
        PowerMockito.whenNew(RemoteCallbackList.class)
                .withNoArguments()
                .thenReturn(mCallbackList);
        PowerMockito.whenNew(RemoteCallbackList.class)
                .withNoArguments()
                .thenReturn(mEngModeCallbackList);
        PowerMockito.whenNew(RemoteCallbackList.class)
                .withNoArguments()
                .thenReturn(mFwUpdateCallbackList);

        PowerMockito.whenNew(LogUtility.class)
                .withArguments(int.class)
                .thenReturn(mLogUtility);

        PowerMockito.whenNew(FwInitialization.class)
                .withNoArguments()
                .thenReturn(mFwInitialization);
        PowerMockito.whenNew(SiriusxmObjectConverter.class)
                .withNoArguments()
                .thenReturn(mSiriusxmObjectConverter);
        PowerMockito.whenNew(EngineeringModeManager.class)
                .withNoArguments()
                .thenReturn(mEngModeManager);
        PowerMockito.when(EngineeringModeManager.getInstance())
                .thenReturn(mEngModeManager);
        PowerMockito.when(VehicleConfigManager.getInstance())
                .thenReturn(mVehicleConfigManager);
        PowerMockito.when(EmmaHelper.getInstance())
                .thenReturn(mEmmaHelper);


        PowerMockito.whenNew(PresetManager.class).withAnyArguments().thenReturn(mPresetManager);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID)).thenReturn(mLogUtility);
        PowerMockito.when(SiriusxmFactoryResetManager.getInstance()).thenReturn(mSiriusxmFactoryResetManager);
        PowerMockito.when(SiriusxmExtendedServiceManager.getInstance()).thenReturn(mSiriusxmExtendedServiceManager);
        PowerMockito.when(SiriusxmCommonInfo.getInstance()).thenReturn(mSiriusxmCommonInfo);
        PowerMockito.whenNew(DeviceManager.class).withAnyArguments().thenReturn(mDeviceManager);

        mSiriusxmServiceManager = SiriusxmServiceManager.getInstance();
        PowerMockito.mockStatic(EmmaAntennaStateType.class);
        mEmmaAntennaStateType = mock(EmmaAntennaStateType.class);
        PowerMockito.whenNew(EmmaAntennaStateType.class)
                .withNoArguments()
                .thenReturn(mEmmaAntennaStateType);
        mAudioPlayerService = mock(IAudioPlayerService.class);
        when(ServiceUtil.getAudioPlayerService(any())).thenReturn(mAudioPlayerService);
        MockitoAnnotations.initMocks(this);

        TestUtils.setFieldValue("sSiriusxmServiceManager", mSiriusxmServiceManager, mSiriusxmServiceManager);
        TestUtils.setFieldValue("sSiriusxmCommonInfo", mSiriusxmCommonInfo, mSiriusxmCommonInfo);
        TestUtils.setFieldValue("mSiriusxmAudioManager", mSiriusxmServiceManager, mSiriusxmAudioManager);
        TestUtils.setFieldValue("mControl", mSiriusxmServiceManager, mControl);
        TestUtils.setFieldValue("mLogUtility", mSiriusxmServiceManager, mLogUtility);
        TestUtils.setFieldValue("mAlert", mSiriusxmServiceManager, mAlert);
        TestUtils.setFieldValue("mBrowse", mSiriusxmServiceManager, mBrowse);
        TestUtils.setFieldValue("mFwImages", mSiriusxmServiceManager, mFwImages);
        TestUtils.setFieldValue("mPreset", mSiriusxmServiceManager, mPreset);
        TestUtils.setFieldValue("mDiag", mSiriusxmServiceManager, mDiag);
        TestUtils.setFieldValue("mRelated", mSiriusxmServiceManager, mRelated);
        TestUtils.setFieldValue("mAccount", mSiriusxmServiceManager, mAccount);
        TestUtils.setFieldValue("mContext", mSiriusxmServiceManager, mContext);
        TestUtils.setFieldValue("mPhoneManager", mSiriusxmServiceManager, mPhoneManager);
        TestUtils.setFieldValue("mPresetManager", mSiriusxmServiceManager, mPresetManager);
        TestUtils.setFieldValue("mEngModeManager", mSiriusxmServiceManager, mEngModeManager);
        TestUtils.setFieldValue("mCallbackList", mSiriusxmServiceManager, mCallbackList);
        TestUtils.setFieldValue("mSiriusxmNotifications", mSiriusxmServiceManager, mSiriusxmNotifications);
        TestUtils.setFieldValue("mProfileManager", mSiriusxmServiceManager, mProfileManager);
        TestUtils.setFieldValue("mEngModeCallbackList", mSiriusxmServiceManager, mEngModeCallbackList);
        TestUtils.setFieldValue("mDiagCallbackList", mSiriusxmServiceManager, mDiagCallbackList);
        TestUtils.setFieldValue("mFwUpdateCallbackList", mSiriusxmServiceManager, mFwUpdateCallbackList);
        TestUtils.setFieldValue("mDeviceManager", mSiriusxmServiceManager, mDeviceManager);
        TestUtils.setFieldValue("mSxmFactoryResetManager", mSiriusxmServiceManager, mSxmFactoryResetManager);

    }

    /**
     * @brief Method to test getSiriusxmServiceManagerInstance.
     */
    @Test
    public void testGetSiriusxmServiceManagerInstance() {
        SiriusxmServiceManager result = SiriusxmServiceManager.getInstance();
        Assert.assertEquals(mSiriusxmServiceManager, result);
    }

    /**
     * @brief Method to test init.
     */
    @Test
    public void testInit() {
        mSiriusxmServiceManager.init(mContext);
    }

    /**
     * @brief Method to getDiagnosticNotifications.
     */
    @Test
    public void testGetDiagnosticNotifications() {
        mSiriusxmServiceManager.getDiagnosticNotifications();
    }

    /**
     * @brief Method to getFwUpNotifications.
     */
    @Test
    public void testGetFwUpNotifications() {
        mSiriusxmServiceManager.getFwUpNotifications();
    }

    /**
     * @brief Method to beginBroadcastEngMode.
     */
    @Test
    public void testBeginBroadcastEngMode() {
        mSiriusxmServiceManager.beginBroadcastEngMode();
    }

    /**
     * @brief Method to finishBroadcastEngMode.
     */
    @Test
    public void testFinishBroadcastEngMode() {
        TestUtils.setFieldValue("mBroadCastConnection",mSiriusxmServiceManager,true);
        mSiriusxmServiceManager.finishBroadcastEngMode();
    }

    /**
     * @brief Method to test init.
     */
    @Test
    public void testonEmmaReady() throws RemoteException {
        StatusCode statusCode = mock(StatusCode.class);
        suppress(methodsDeclaredIn(Controls.class));
        suppress(methodsDeclaredIn(IAudioPlayerService.class));
        PowerMockito.mockStatic(DdControlServiceManager.class);
        DriverDistractionManager dd = DriverDistractionManager.getInstance();
        ServiceManager mServicemanager = mock(ServiceManager.class);
        PowerMockito.mockStatic(AntennaState.class);
        when(mEmmaAntennaStateType.get()).thenReturn(mock(AntennaState.class));
        when(mAudioPlayerService.antennaState(any())).thenReturn(statusCode);
        when(ServiceUtil.getAudioPlayerService(any(ServiceManager.class))).thenReturn(mAudioPlayerService);
        PowerMockito.when(mAudioPlayerService.antennaState(mEmmaAntennaStateType).isSuccessful()).thenReturn(true);
        TestUtils.setFieldValue("mShouldLoadProfile",mSiriusxmServiceManager,true);
        TestUtils.setFieldValue("mServiceManager",mSiriusxmServiceManager,mServicemanager);
        DdControlServiceManager mockedFinalClass = mock(DdControlServiceManager.class);
        when(DdControlServiceManager.getInstance()).thenReturn(mockedFinalClass);
        TestUtils.setFieldValue("mDdControlServiceManager",dd,mockedFinalClass);
        when(mockedFinalClass.getJudgmentState(EJudgmentType.Type1)).thenReturn(eRestrictionState);
        mSiriusxmServiceManager.onEmmaReady();
    }

    /**
     * @brief Method to test tuneToLast.
     */
    @Test
    public void testtuneToLast() {
        mSiriusxmServiceManager.tuneToLast();
        Whitebox.setInternalState(mSiriusxmServiceManager,"mControl", (Object[]) null);
        mSiriusxmServiceManager.tuneToLast();
    }



    /**
     * @brief Method to test init.
     */
    @Test
    public void testsetServiceManager() {
        mSiriusxmServiceManager.setServiceManager(mock(ServiceManager.class));
    }

    /**
     * @brief Method to test registerAsyncCallBack.
     */
    @Test
    public void testRegisterAsyncCallBack() {
        ISiriusxmServiceCallback test = mock(ISiriusxmServiceCallback.class);
        mSiriusxmServiceManager.registerAsyncCallBack(test);
        verify(mCallbackList, times(1)).register(test);

    }

    /**
     * @brief Method to test unregisterAsyncCallBack.
     */
    @Test
    public void testUnregisterAsyncCallBack() {
        ISiriusxmServiceCallback test = mock(ISiriusxmServiceCallback.class);
        mSiriusxmServiceManager.unregisterAsyncCallBack(test);
    }

    /**
     * @brief Method to test unregisterAsyncCallBack when argument is null.
     */
    @Test
    public void testUnregisterAsyncCallBackNull() {
        mSiriusxmServiceManager.unregisterAsyncCallBack(null);
    }

    /**
     * @brief Method to test tuneChannel.
     */
    @Test
    public void testTuneChannelControlNull() {
        TestUtils.setFieldValue("mControl",mSiriusxmServiceManager,null);
        int result = mSiriusxmServiceManager.tuneChannel(0, false);
        Assert.assertEquals(0, result);
    }
    /**
     * @brief Method to test tuneChannel.
     */
    @Test
    public void testTuneChannel() {
        when(mControl.tuneToChannel(0, false)).thenReturn(1);
        int result = mSiriusxmServiceManager.tuneChannel(0, false);
        Assert.assertEquals(1, result);
    }

    /**
     * @brief Method to test getCurrentChannelInfo.
     */
    @Test
    public void testGetCurrentChannelInfo() {
        ChannelInfo result = mSiriusxmServiceManager.getCurrentChannelInfo();
        Assert.assertNull(result);
    }

    /**
     * @brief Method to test getCurrentMetaData.
     */
    @Test
    public void testGetCurrentMetaData() {
        MetadataInfo result = mSiriusxmServiceManager.getCurrentMetaData();
    }

    /**
     * Method to test cancelTenSecTimer
     */
    @Test
    public void test_cancelTenSecTimer() throws Exception {
        Whitebox.setInternalState(mSiriusxmServiceManager,"mHandler",mHandler);
        mSiriusxmServiceManager.cancelTenSecTimer();
    }

    /**
     * Method to test updateCloudPreset
     */
    @Test
    public void test_updateCloudPreset() throws Exception {
        mSiriusxmServiceManager.updateCloudPreset();
    }

    /**
     * @brief Method to test getChannelList.
     */
    @Test
    public void testGetChannelList() {
        SiriusxmCommonInfo.getInstance().setChannelInfoList(new ArrayList<>());
        mSiriusxmServiceManager.getChannelList();
        verify(mBrowse,times(0)).getChannelList(true);
    }
    /**
     * @brief Method to test getChannelList.
     */
    @Test
    public void testGetChannelList_null() {
        when(SiriusxmCommonInfo.getInstance().getChannelInfoList()).thenReturn(null);
        mSiriusxmServiceManager.getChannelList();
        verify(mBrowse,times(1)).getChannelList(false);
    }

    /**
     * @brief Method to test beginBroadcast.
     */
    @Test
    public void testBeginBroadcast() {
        int result = mSiriusxmServiceManager.beginBroadcast();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test finishBroadcast.
     */
    @Test
    public void testFinishBroadcast() {
        mSiriusxmServiceManager.finishBroadcast();
    }
    /**
     * @brief Method to test finishBroadcast.
     */
    @Test
    public void testFinishBroadcastTrue() {
        TestUtils.setFieldValue("mBroadCastConnection", mSiriusxmServiceManager,true);
        TestUtils.setFieldValue("mCallbackList", mSiriusxmServiceManager,mCallbackList);
        mSiriusxmServiceManager.finishBroadcast();
    }

    /**
     * @brief Method to test getForYouCategoryList.
     */
    @Test
    public void testGetForYouCategoryList() {
        mSiriusxmServiceManager.getForYouList();
    }

    /**
     * @brief Method to test getSuperCategoryList.
     */
    @Test
    public void testGetLiveSportsChannelList() {
        mSiriusxmServiceManager.getLiveSportsChannelList();
    }

    /**
     * @brief Method to test getSuperCategoryList.
     */
    @Test
    public void testGetSuperCategoryList() {

        mSiriusxmServiceManager.getSuperCategoryList();
    }

    /**
     * @brief Method to test getFilteredCategoryList.
     */
    @Test
    public void testGetFilteredChannelList() {
        mSiriusxmServiceManager.getFilteredChannelList("", "");
    }

    /**
     * @brief Method to test getFilteredCategoryList.
     */
    @Test
    public void testGetFilteredCategoryList() {
        mSiriusxmServiceManager.getFilteredCategoryList("");
    }

    /**
     * @brief Method to test getCategoryLogoListForLeague.
     */
    @Test
    public void testGetCategoryLogoListForLeague() {
        mSiriusxmServiceManager.getCategoryLogoListForLeague();
    }

    /**
     * @brief Method to test requestTimeShift.
     */
    @Test
    public void testRequestTimeShift() {
        when(mControl.requestTimeShift(anyInt())).thenReturn(0);
        int result = mSiriusxmServiceManager.requestTimeShift(0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test getArtistAndSongAlerts.
     */
    @Test
    public void testGetArtistAndSongAlerts() {
        when(mAlert.getArtistAndSongAlerts()).thenReturn(null);
        List<ArtistSongAlertInfo> result = mSiriusxmServiceManager.getArtistAndSongAlerts();
        Assert.assertEquals(null, result);
    }

    /**
     * @brief Method to test getCurrentArtistAndSongAlertDetails.
     */
    @Test
    public void testGetCurrentArtistAndSongAlertDetails() {
        when(mAlert.getCurrentArtistAndSongAlertDetails()).thenReturn(null);
        ArtistSongAlertInfo result = mSiriusxmServiceManager.getCurrentArtistAndSongAlertDetails();
        Assert.assertEquals(null, result);
    }

    /**
     * @brief Method to test addArtistAlert.
     */
    @Test
    public void testaddArtistAlert() {
        when(mAlert.addOrRemoveArtistAlert(1)).thenReturn(0);
        int result = mSiriusxmServiceManager.addArtistAlert(1);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test addSongAlert.
     */
    @Test
    public void testaddSongAlert() {
        when(mAlert.addOrRemoveArtistAlert(1)).thenReturn(0);
        int result = mSiriusxmServiceManager.addSongAlert(1);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test removeArtistAndSongAlert.
     */
    @Test
    public void testremoveArtistAndSongAlert() {
        when(mAlert.addOrRemoveArtistAlert(1)).thenReturn(0);
        int result = mSiriusxmServiceManager.removeArtistAndSongAlert(1);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test onNotifyPlenableOrDisableArtistAndSongAlertayState.
     */
    @Test
    public void testenableOrDisableArtistAndSongAlert() {
        when(mAlert.enableOrDisableArtistAndSongAlert(1,1)).thenReturn(0);
        int result = mSiriusxmServiceManager.enableOrDisableArtistAndSongAlert(1, 1);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test enableArtistAndSongAlertAll.
     */
    @Test
    public void testenableArtistAndSongAlertAll() {
        when(mAlert.enableArtistAndSongAlertAll(1)).thenReturn(0);
        int result = mSiriusxmServiceManager.enableArtistAndSongAlertAll( 1);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test getImageUriString.
     */
    @Test
    public void testgetImageUriString() {
        when(mFwImages.getImageUriString(1,1)).thenReturn(null);
        Uri result = mSiriusxmServiceManager.getImageUriString(1, 1);
        Assert.assertEquals(null, result);
    }

    /**
     * @brief Method to test getServiceState.
     */
    @Test
    public void testgetServiceState() {
        int result = mSiriusxmServiceManager.getServiceState();
        Assert.assertEquals(0, result);
    }


    /**
     * @brief Method to test clearCachedBrowseImages.
     */
    @Test
    public void testclearCachedBrowseImages() {
        mSiriusxmServiceManager.clearCachedBrowseImages();
    }

    /**
     * @brief Method to test callGetChannelListApi.
     */
    @Test
    public void testcallGetChannelListApi() {
        mSiriusxmServiceManager.callGetChannelListApi(true);
    }

    /**
     * @brief Method to test getMetaDataByChannelNumber.
     */
    @Test
    public void testgetMetaDataByChannelNumber() {
        mSiriusxmServiceManager.getMetaDataByChannelNumber(4, true);
    }

    /**
     * @brief Method to test getDiagCallbackList.
     */
    @Test
    public void testgetDiagCallbackList() {
        mSiriusxmServiceManager.getDiagCallbackList();
    }

    /**
     * @brief Method to test getRelatedChannelList.
     */
    @Test
    public void testgetRelatedChannelList() {
        mSiriusxmServiceManager.getRelatedChannelList();
    }

    /**
     * @brief Method to test getImageTaskState.
     */
    @Test
    public void testgetImageTaskStateChannelLogo() {
        mSiriusxmServiceManager.getImageTaskState(SiriusxmConstants.ImageType.CHANNEL_LOGO);
    }

    /**
     * @brief Method to test getImageTaskState.
     */
    @Test
    public void testgetImageTaskStateNotReady() {
        mSiriusxmServiceManager.getImageTaskState(-1);
    }

    /**
     * @brief Method to test getCurrentArtistSongAlertCount.
     */
    @Test
    public void testgetCurrentArtistSongAlertCount() {
        mSiriusxmServiceManager.getCurrentArtistSongAlertCount();
    }

    /**
     * @brief Method called when releasing an object
     * @throws NoSuchFieldException:   Thrown when intended field is not found
     * @throws IllegalAccessException: Thrown when field is illegally accessed
     */
    @After
    public void releaseObj() throws NoSuchFieldException, IllegalAccessException {
        mSiriusxmServiceManager = null;
        String CONST_SINGLETON_INSTANCE_NAME = "sSiriusxmServiceManager";
        resetSingleton(SiriusxmServiceManager.class, CONST_SINGLETON_INSTANCE_NAME);
    }

    /**
     * @brief Method to reset Singleton instance
     * @param className: The SingleTon class name
     * @param fieldName: SingleTon field name
     * @throws NoSuchFieldException:   Thrown when intended field is not found
     * @throws IllegalAccessException: Thrown when field is illegally accessed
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
     * @brief Method to test addOrSwitchProfile.
     */
    @Test
    public void testAddOrSwitchProfile() {
        mSiriusxmServiceManager.onProfileChanged();
    }

    /**
     * @brief Method to test stopEngModeCallback.
     */
    @Test
    public void testStopEngModeCallback() {
        Mockito.when(mEngModeManager.stopEngModeCallback()).thenReturn(0);
        mSiriusxmServiceManager.stopEngModeCallback();
        verify(mEngModeManager,times(1)).stopEngModeCallback();
    }

    /**
     * @brief Method to test getEmmaVersion.
     */
    @Test
    public void test_getEmmaVersion() throws Exception {
        mSiriusxmServiceManager.getEmmaVersion();
        verify(mEngModeManager,times(1)).getEmmaVersion();
    }

    /**
     * @brief Method to test getSxmRadioId.
     */
    @Test
    public void test_getSxmRadioId() throws Exception {
        mSiriusxmServiceManager.getSxmRadioId();
        verify(mEngModeManager,times(1)).getRadioId();
    }

    /**
     * @brief Method to test startEngMode.
     */
    @Test
    public void testStartEngMode() {
        mSiriusxmServiceManager.startEngMode();
        verify(mEngModeManager,times(1)).startEngMode();
    }

    /**
     * @brief Method to test removeServiceManager.
     */
    @Test
    public void testRemoveServiceManager() {
        mSiriusxmServiceManager.removeServiceManager();
        Controls mControl = (Controls) TestUtils.getFieldValue("mControl", mSiriusxmServiceManager);
        Assert.assertEquals(null,mControl);
        Alert mAlert = (Alert) TestUtils.getFieldValue("mAlert", mSiriusxmServiceManager);
        Assert.assertEquals(null,mAlert);
        Browse mBrowse = (Browse) TestUtils.getFieldValue("mBrowse", mSiriusxmServiceManager);
        Assert.assertEquals(null,mBrowse);
        FwImages mFwImages = (FwImages) TestUtils.getFieldValue("mFwImages", mSiriusxmServiceManager);
        Assert.assertEquals(null,mFwImages);
        Diag mDiag = (Diag) TestUtils.getFieldValue("mDiag", mSiriusxmServiceManager);
        Assert.assertEquals(null,mDiag);
        Account mAccount = (Account) TestUtils.getFieldValue("mAccount", mSiriusxmServiceManager);
        Assert.assertEquals(null,mAccount);
        Related mRelated = (Related) TestUtils.getFieldValue("mRelated", mSiriusxmServiceManager);
        Assert.assertEquals(null,mRelated);
        Preset mPreset = (Preset) TestUtils.getFieldValue("mPreset", mSiriusxmServiceManager);
        verify(mEngModeManager,times(1)).initDiag(null);
        Assert.assertEquals(null,mPreset);
    }

    /**
     * @brief Method to test stopDirectTuneLiveUpdate.
     */
    @Test
    public void testStopDirectTuneLiveUpdate() {
        mSiriusxmServiceManager.stopDirectTuneLiveUpdate();
    }

    /**
     * @brief Method to test getCurrentUpdatedChannelIndex.
     */
    @Test
    public void testGetCurrentUpdatedChannelIndex() {
        mSiriusxmServiceManager.getCurrentUpdatedChannelIndex();
    }

    /**
     * @brief Method to test getPelletInfo.
     */
    @Test
    public void testGetPelletInfo() {
        mSiriusxmServiceManager.getPelletInfo();
    }

    /**
     * @brief Method to test getSiriusPresetList.
     */
    @Test
    public void testGetSiriusPresetList() {
        mSiriusxmServiceManager.getSiriusPresetList();
        mSiriusxmServiceManager.getSiriusxmPreset();
        verify(mPreset,times(0)).getSiriusxmPreset();
    }

    /**
     * @brief Method to test selectRoutine.
     */
    @Test
    public void testSelectRoutine() {
        mSiriusxmServiceManager.selectRoutine(anyInt());
    }

    /**
     * @brief Method to test validatePackage.
     */
    @Test
    public void testValidatePackage() {
        mSiriusxmServiceManager.validatePackage();
    }

    /**
     * @brief Method to test getSelectRoutineWithResult.
     */
    @Test
    public void testGetSelectRoutineWithResult() {
        mSiriusxmServiceManager.getSelectRoutineWithResult(anyInt());
    }

    /**
     * @brief Method to test tuneToTeamBroadcast.
     */
    @Test
    public void testTuneToTeamBroadcast() {
        mSiriusxmServiceManager.tuneToTeamBroadcast(anyInt());
    }

    /**
     * @brief Method to test getSiriusxmPreset.
     */
    @Test
    public void testGetSiriusxmPreset() {
        mSiriusxmServiceManager.getSiriusxmPreset();
    }

    /**
     * @brief Method to test getRelatedChannelList.
     */
    @Test
    public void testGetRelatedChannelList() {
        mSiriusxmServiceManager.getRelatedChannelList();
    }

    /**
     * @brief Method to test getSdarChannelNumber.
     */
    @Test
    public void testGetSdarChannelNumber() {
        mSiriusxmServiceManager.getSdarChannelNumber();
    }

    /**
     * @brief Method to test getValidatePackageWithResult.
     */
    @Test
    public void testGetValidatePackageWithResult() {
        mSiriusxmServiceManager.getValidatePackageWithResult();
    }

    /**
     * @brief Method to test setPackageIndicationQuery.
     */
    @Test
    public void testsetPackageIndicationQuery() {
        TestUtils.setFieldValue("mDiag",mSiriusxmServiceManager,null);
        mSiriusxmServiceManager.setPackageIndicationQuery(SiriusxmConstants.ApiResult.RESULT_FAIL);
    }

    /**
     * @brief Method to test setUartConnectionEnabled.
     */
    @Test
    public void testSetUartConnectionEnabled() {
        mSiriusxmServiceManager.setUartConnectionEnabled(true);
        verify(SiriusxmExtendedServiceManager.getInstance(),times(0)).shutDownEmma();
    }

    /**
     * @brief Method to test setUartConnectionEnabled.
     */
    @Test
    public void testSetUartConnectionEnabled_false() {
        mSiriusxmServiceManager.setUartConnectionEnabled(false);
        verify(SiriusxmExtendedServiceManager.getInstance(),times(0)).shutDownEmma();
    }

    /**
     * @brief Method to test getUartConnectionEnabled.
     */
    @Test
    public void testGetUartConnectionEnabled() {
        mSiriusxmServiceManager.getUartConnectionEnabled();
    }

    /**
     * @brief Method to test baselineReset.
     */
    @Test
    public void testbBaselineReset() {
        mSiriusxmServiceManager.baselineReset();
    }

    /**
     * @brief Method to test getAntennaStatusInfo.
     */
    @Test
    public void testGetAntennaStatusInfo() {
        Mockito.when(mDiag.getAntennaStatusInfo()).thenReturn(new AntennaStatusInfo());

        AntennaStatusInfo result = mSiriusxmServiceManager.getAntennaStatusInfo();
    }

    /**
     * @brief Method to test getSignalQualityParams.
     */
    @Test
    public void testGetSignalQualityParams() {
        Mockito.when(mDiag.getSignalQualityParams()).thenReturn(new SignalQualityInfo());
        SignalQualityInfo result = mSiriusxmServiceManager.getSignalQualityParams();
    }

    /**
     * @brief Method to test getOverlaySignalQualityParams.
     */
    @Test
    public void testGetOverlaySignalQualityParams() {
        Mockito.when(mDiag.getOverlaySignalQualityParams()).thenReturn(new SignalQualityInfo());
        SignalQualityInfo result = mSiriusxmServiceManager.getOverlaySignalQualityParams();
    }

    /**
     * @brief Method to test getModuleVersionInfo.
     */
    @Test
    public void testGetModuleVersionInfo() {
        Mockito.when(mDiag.getModuleVersionInfo()).thenReturn(new ModuleVersionInfo());
        ModuleVersionInfo result = mSiriusxmServiceManager.getModuleVersionInfo();
    }

    /**
     * @brief Method to test getSubscriptionInfo.
     */
    @Test
    public void testGetSubscriptionInfo() {
        Mockito.when(mDiag.getSubscriptionInfo()).thenReturn(new SubscriptionInfo());
        SubscriptionInfo result = mSiriusxmServiceManager.getSubscriptionInfo();
    }

    /**
     * @brief Method to test AudioModeManager.CONFIRMATION_TONE_1 tone
     */
    @Test
    public void test_playConfirmationTone1() {
        mSiriusxmServiceManager.playConfirmationTone(0);
        verify(mSiriusxmAudioManager, atLeastOnce()).playConfirmationTone(0);
        verify(mSiriusxmAudioManager,never()).playConfirmationTone(1);
        verify(mSiriusxmAudioManager,never()).playConfirmationTone(2);
        verify(mSiriusxmAudioManager,never()).playConfirmationTone(3);
    }

    /**
     * @brief Method to test AudioModeManager.CONFIRMATION_TONE_2 tone
     */
    @Test
    public void test_playConfirmationToneWithTone2() {
        mSiriusxmServiceManager.playConfirmationTone(1);
        verify(mSiriusxmAudioManager, atLeastOnce()).playConfirmationTone(1);
        verify(mSiriusxmAudioManager,never()).playConfirmationTone(0);
        verify(mSiriusxmAudioManager,never()).playConfirmationTone(2);
        verify(mSiriusxmAudioManager,never()).playConfirmationTone(3);

    }

    /**
     * @brief Method to test AudioModeManager.CONFIRMATION_TONE_3 tone
     */
    @Test
    public void test_playConfirmationToneWithTone3() {
        mSiriusxmServiceManager.playConfirmationTone(2);
        verify(mSiriusxmAudioManager, atLeastOnce()).playConfirmationTone(2);
        verify(mSiriusxmAudioManager,never()).playConfirmationTone(0);
        verify(mSiriusxmAudioManager,never()).playConfirmationTone(1);
        verify(mSiriusxmAudioManager,never()).playConfirmationTone(3);
    }

    /**
     * @brief Method to test default case
     */
    @Test
    public void test_playConfirmationDefault() {
        mSiriusxmServiceManager.playConfirmationTone(3);
        verify(mSiriusxmAudioManager,never()).playConfirmationTone(0);
        verify(mSiriusxmAudioManager,never()).playConfirmationTone(2);
        verify(mSiriusxmAudioManager,never()).playConfirmationTone(1);
    }

    /**
     * @brief Method to test AudioManager.FX_KEY_CLICK tone
     */
    @Test
    public void test_playSoundEffect0() {
        mSiriusxmServiceManager.playSoundEffect(0);
        verify(mSiriusxmAudioManager, atLeastOnce()).playSoundEffect(0);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(1);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(2);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(3);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(4);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(5);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(6);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(7);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(8);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(9);
    }

    /**
     * @brief Method to test AudioManager.FX_FOCUS_NAVIGATION_UP tone
     */
    @Test
    public void test_playSoundEffect1() {
        mSiriusxmServiceManager.playSoundEffect(1);
        verify(mSiriusxmAudioManager, atLeastOnce()).playSoundEffect(1);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(0);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(2);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(3);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(4);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(5);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(6);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(7);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(8);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(9);
    }

    /**
     * @brief Method to test AudioManager.FX_FOCUS_NAVIGATION_DOWN tone
     */
    @Test
    public void test_playSoundEffect2() {
        mSiriusxmServiceManager.playSoundEffect(2);
        verify(mSiriusxmAudioManager, atLeastOnce()).playSoundEffect(2);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(1);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(0);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(3);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(4);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(5);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(6);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(7);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(8);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(9);
    }

    /**
     * @brief Method to test AudioManager.FX_FOCUS_NAVIGATION_LEFT tone
     */
    @Test
    public void test_playSoundEffect3() {
        mSiriusxmServiceManager.playSoundEffect(3);
        verify(mSiriusxmAudioManager, atLeastOnce()).playSoundEffect(3);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(1);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(2);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(0);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(4);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(5);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(6);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(7);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(8);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(9);
    }

    /**
     * @brief Method to test AudioManager.FX_FOCUS_NAVIGATION_RIGHT tone
     */
    @Test
    public void test_playSoundEffect4() {
        mSiriusxmServiceManager.playSoundEffect(4);
        verify(mSiriusxmAudioManager, atLeastOnce()).playSoundEffect(4);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(1);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(2);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(3);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(0);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(5);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(6);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(7);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(8);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(9);
    }

    /**
     * @brief Method to test AudioManager.FX_KEYPRESS_STANDARD tone
     */
    @Test
    public void test_playSoundEffect5() {
        mSiriusxmServiceManager.playSoundEffect(5);
        verify(mSiriusxmAudioManager, atLeastOnce()).playSoundEffect(5);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(1);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(2);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(3);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(4);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(0);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(6);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(7);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(8);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(9);
    }

    /**
     * @brief Method to test AudioManager.FX_KEYPRESS_SPACEBAR tone
     */
    @Test
    public void test_playSoundEffect6() {
        mSiriusxmServiceManager.playSoundEffect(6);
        verify(mSiriusxmAudioManager, atLeastOnce()).playSoundEffect(6);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(1);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(2);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(3);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(4);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(5);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(0);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(7);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(8);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(9);
    }

    /**
     * @brief Method to test AudioManager.FX_KEYPRESS_DELETE tone
     */
    @Test
    public void test_playSoundEffect7() {
        mSiriusxmServiceManager.playSoundEffect(7);
        verify(mSiriusxmAudioManager, atLeastOnce()).playSoundEffect(7);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(1);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(2);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(3);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(4);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(5);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(6);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(0);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(8);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(9);
    }

    /**
     * @brief Method to test AudioManager.FX_KEYPRESS_RETURN tone
     */
    @Test
    public void test_playSoundEffect8() {
        mSiriusxmServiceManager.playSoundEffect(8);
        verify(mSiriusxmAudioManager, atLeastOnce()).playSoundEffect(8);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(1);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(2);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(3);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(4);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(5);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(6);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(7);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(0);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(9);
    }

    /**
     * @brief Method to test AudioManager.FX_KEYPRESS_RETURN tone
     */
    @Test
    public void test_playSoundEffect9() {
        mSiriusxmServiceManager.playSoundEffect(9);
        verify(mSiriusxmAudioManager, atLeastOnce()).playSoundEffect(9);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(1);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(2);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(3);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(4);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(5);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(6);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(7);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(8);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(0);
    }

    /**
     * @brief To test default method
     */
    @Test
    public void test_playSoundEffectDefault() {
        mSiriusxmServiceManager.playSoundEffect(10);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(0);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(1);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(2);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(3);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(4);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(5);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(6);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(7);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(8);
        verify(mSiriusxmAudioManager,never()).playSoundEffect(9);
    }

    /**
     * @brief Method to test AudioModeManager.ALERT_TYPE_1 tone
     */
    @Test
    public void test_playAlert0() {
        mSiriusxmServiceManager.playAlert(0);
        verify(mSiriusxmAudioManager, atLeastOnce()).playAlert(0);
        verify(mSiriusxmAudioManager,never()).playAlert(1);
        verify(mSiriusxmAudioManager,never()).playAlert(2);
        verify(mSiriusxmAudioManager,never()).playAlert(3);
        verify(mSiriusxmAudioManager,never()).playAlert(4);
        verify(mSiriusxmAudioManager,never()).playAlert(5);
        verify(mSiriusxmAudioManager,never()).playAlert(6);
        verify(mSiriusxmAudioManager,never()).playAlert(7);
        verify(mSiriusxmAudioManager,never()).playAlert(8);
    }

    /**
     * @brief Method to test AudioModeManager.ALERT_TYPE_2 tone
     */
    @Test
    public void test_playAlert1() {
        mSiriusxmServiceManager.playAlert(1);
        verify(mSiriusxmAudioManager, atLeastOnce()).playAlert(1);
        verify(mSiriusxmAudioManager,never()).playAlert(0);
        verify(mSiriusxmAudioManager,never()).playAlert(2);
        verify(mSiriusxmAudioManager,never()).playAlert(3);
        verify(mSiriusxmAudioManager,never()).playAlert(4);
        verify(mSiriusxmAudioManager,never()).playAlert(5);
        verify(mSiriusxmAudioManager,never()).playAlert(6);
        verify(mSiriusxmAudioManager,never()).playAlert(7);
        verify(mSiriusxmAudioManager,never()).playAlert(8);
    }

    /**
     * @brief Method to test AudioModeManager.ALERT_TYPE_3 tone
     */
    @Test
    public void test_playAlert2() {
        mSiriusxmServiceManager.playAlert(2);
        verify(mSiriusxmAudioManager, atLeastOnce()).playAlert(2);
        verify(mSiriusxmAudioManager,never()).playAlert(1);
        verify(mSiriusxmAudioManager,never()).playAlert(0);
        verify(mSiriusxmAudioManager,never()).playAlert(3);
        verify(mSiriusxmAudioManager,never()).playAlert(4);
        verify(mSiriusxmAudioManager,never()).playAlert(5);
        verify(mSiriusxmAudioManager,never()).playAlert(6);
        verify(mSiriusxmAudioManager,never()).playAlert(7);
        verify(mSiriusxmAudioManager,never()).playAlert(8);
    }

    /**
     * @brief Method to test AudioModeManager.ALERT_TYPE_4 tone
     */
    @Test
    public void test_playAlert3() {
        mSiriusxmServiceManager.playAlert(3);
        verify(mSiriusxmAudioManager, atLeastOnce()).playAlert(3);
        verify(mSiriusxmAudioManager,never()).playAlert(1);
        verify(mSiriusxmAudioManager,never()).playAlert(2);
        verify(mSiriusxmAudioManager,never()).playAlert(0);
        verify(mSiriusxmAudioManager,never()).playAlert(4);
        verify(mSiriusxmAudioManager,never()).playAlert(5);
        verify(mSiriusxmAudioManager,never()).playAlert(6);
        verify(mSiriusxmAudioManager,never()).playAlert(7);
        verify(mSiriusxmAudioManager,never()).playAlert(8);
    }

    /**
     * @brief Method to test AudioModeManager.ALERT_TYPE_5 tone
     */
    @Test
    public void test_playAlert4() {
        mSiriusxmServiceManager.playAlert(4);
        verify(mSiriusxmAudioManager, atLeastOnce()).playAlert(4);
        verify(mSiriusxmAudioManager,never()).playAlert(1);
        verify(mSiriusxmAudioManager,never()).playAlert(2);
        verify(mSiriusxmAudioManager,never()).playAlert(3);
        verify(mSiriusxmAudioManager,never()).playAlert(0);
        verify(mSiriusxmAudioManager,never()).playAlert(5);
        verify(mSiriusxmAudioManager,never()).playAlert(6);
        verify(mSiriusxmAudioManager,never()).playAlert(7);
        verify(mSiriusxmAudioManager,never()).playAlert(8);
    }

    /**
     * @brief Method to test AudioModeManager.ALERT_TYPE_6 tone
     */
    @Test
    public void test_playAlert5() {
        mSiriusxmServiceManager.playAlert(5);
        verify(mSiriusxmAudioManager, atLeastOnce()).playAlert(5);
        verify(mSiriusxmAudioManager,never()).playAlert(1);
        verify(mSiriusxmAudioManager,never()).playAlert(2);
        verify(mSiriusxmAudioManager,never()).playAlert(3);
        verify(mSiriusxmAudioManager,never()).playAlert(4);
        verify(mSiriusxmAudioManager,never()).playAlert(0);
        verify(mSiriusxmAudioManager,never()).playAlert(6);
        verify(mSiriusxmAudioManager,never()).playAlert(7);
        verify(mSiriusxmAudioManager,never()).playAlert(8);
    }

    /**
     * @brief Method to test AudioModeManager.ALERT_TYPE_7 tone
     */
    @Test
    public void test_playAlert6() {
        mSiriusxmServiceManager.playAlert(6);
        verify(mSiriusxmAudioManager, atLeastOnce()).playAlert(6);
        verify(mSiriusxmAudioManager,never()).playAlert(1);
        verify(mSiriusxmAudioManager,never()).playAlert(2);
        verify(mSiriusxmAudioManager,never()).playAlert(3);
        verify(mSiriusxmAudioManager,never()).playAlert(4);
        verify(mSiriusxmAudioManager,never()).playAlert(5);
        verify(mSiriusxmAudioManager,never()).playAlert(0);
        verify(mSiriusxmAudioManager,never()).playAlert(7);
        verify(mSiriusxmAudioManager,never()).playAlert(8);
    }

    /**
     * @brief Method to test AudioModeManager.ALERT_TYPE_8 tone
     */
    @Test
    public void test_playAlert7() {
        mSiriusxmServiceManager.playAlert(7);
        verify(mSiriusxmAudioManager, atLeastOnce()).playAlert(7);
        verify(mSiriusxmAudioManager,never()).playAlert(1);
        verify(mSiriusxmAudioManager,never()).playAlert(2);
        verify(mSiriusxmAudioManager,never()).playAlert(3);
        verify(mSiriusxmAudioManager,never()).playAlert(4);
        verify(mSiriusxmAudioManager,never()).playAlert(5);
        verify(mSiriusxmAudioManager,never()).playAlert(6);
        verify(mSiriusxmAudioManager,never()).playAlert(0);
        verify(mSiriusxmAudioManager,never()).playAlert(8);
    }

    /**
     * @brief test defualt method
     */
    @Test
    public void test_playDefault() {
        mSiriusxmServiceManager.playAlert(8);
        verify(mSiriusxmAudioManager,never()).playAlert(1);
        verify(mSiriusxmAudioManager,never()).playAlert(2);
        verify(mSiriusxmAudioManager,never()).playAlert(3);
        verify(mSiriusxmAudioManager,never()).playAlert(4);
        verify(mSiriusxmAudioManager,never()).playAlert(5);
        verify(mSiriusxmAudioManager,never()).playAlert(6);
        verify(mSiriusxmAudioManager,never()).playAlert(7);
        verify(mSiriusxmAudioManager,never()).playAlert(0);
    }

    /**
     * @brief test getCurrentLiveProgress method
     */
    @Test
    public void test_getCurrentLiveProgress() {
        mSiriusxmServiceManager.getCurrentLiveProgress();
    }

    /**
     * @brief test getSupportWebAddress method
     */
    @Test
    public void test_getSupportWebAddress() {
        mSiriusxmServiceManager.getSupportWebAddress();
        verify(mAccount,atLeastOnce()).getSupportWebAddress();
    }

    /**
     * @brief test loadProfileAfterEmmaReady method
     */
    @Test
    public void test_loadProfileAfterEmmaReady() {
        mSiriusxmServiceManager.loadProfileAfterEmmaReady(false);
    }

    /**
     * @brief test tuneChannelWithStep method
     */
    @Test
    public void test_tuneChannelWithStep() {
        mSiriusxmServiceManager.tuneChannelWithStep(1,1);
        verify(mControl,atLeastOnce()).hardKeyTuneChannel(1, 1);
    }

    /**
     * @brief test tuneChannelWithStepBackground method
     */
    @Test
    public void test_tuneChannelWithStepBackground() {
        mSiriusxmServiceManager.tuneChannelWithStepBackground(1,1);
        verify(mControl,atLeastOnce()).hardKeyTuneChannelBackground(1,1);
    }

    /**
     * @brief test tuneChannelWithDirectionBackground method
     */
    @Test
    public void test_tuneChannelWithDirectionBackground() throws Exception {
        mSiriusxmServiceManager.tuneChannelWithDirectionBackground(1);
        verify(mControl,atLeastOnce()).hardKeyTuneChannelBackGround(1);
    }

    /**
     * @brief test tuneChannelWithDirection method
     */
    @Test
    public void test_tuneChannelWithDirection() {
        mSiriusxmServiceManager.tuneChannelWithDirection(1);
        verify(mControl,atLeastOnce()).hardKeyTuneChannel( 1);
    }

    /**
     * @brief test setMixedPresetIndex method
     */
    @Test
    public void test_setMixedPresetIndex() {
        mSiriusxmServiceManager.setMixedPresetIndex(1);
    }

    /**
     * @brief test changeSource method
     */
    @Test
    public void test_changeSource_false() {
        PowerMockito.mockStatic(ExternalInputKeyServiceManager.class);
        PowerMockito.when(ExternalInputKeyServiceManager.getInstance()).thenReturn(mock
                (ExternalInputKeyServiceManager.class));
        TestUtils.setFieldValue("mIsSiriusxmHardKeyRegistered", mSiriusxmServiceManager, false);
        mSiriusxmServiceManager.changeSource(6);
    }

    /**
     * @brief test changeSource method
     */
    @Test
    public void test_changeSource_true() {
        PowerMockito.mockStatic(ExternalInputKeyServiceManager.class);
        PowerMockito.when(ExternalInputKeyServiceManager.getInstance()).thenReturn(mock
                (ExternalInputKeyServiceManager.class));
        TestUtils.setFieldValue("mIsSiriusxmHardKeyRegistered", mSiriusxmServiceManager, true);
        mSiriusxmServiceManager.changeSource(2);
    }

    /**
     * @brief test isActiveCallAvailable method
     */
    @Test
    public void test_isActiveCallAvailable() {
        mSiriusxmServiceManager.isActiveCallAvailable();
    }

    /**
     * @brief test dial method
     */
    @Test
    public void test_dial() {
        mSiriusxmServiceManager.dial("","");
    }

    /**
     * @brief test getActivePhone method
     */
    @Test
    public void test_getActivePhone() {
        mSiriusxmServiceManager.getActivePhone();
        verify(mDeviceManager, times(1)).getActivePhone();
    }

    /**
     * @brief test getConnectedDeviceList method
     */
    @Test
    public void test_getConnectedDeviceList_null() {
        TestUtils.setFieldValue("mDeviceManager",mSiriusxmServiceManager,null);
        mSiriusxmServiceManager.getConnectedDeviceList(1);
        verify(mDeviceManager, times(0)).getConnectedDeviceList(0);
    }


    /**
     * @brief test getConnectedDeviceList method
     */
    @Test
    public void test_getConnectedDeviceList() {
        mSiriusxmServiceManager.getConnectedDeviceList(1);
        verify(mDeviceManager, times(1)).getConnectedDeviceList(0);
    }

    /**
     * @brief test tunePreset method
     */
    @Test
    public void test_tunePreset() {
        when(mSiriusxmServiceManager.tunePreset(1, true)).thenReturn(0);
        Assert.assertEquals(0, mSiriusxmServiceManager.tunePreset(1, true));
    }

    /**
     * @brief test setCurrentMessageEventVisible method
     */
    @Test
    public void test_setCurrentMessageEventVisible() {
        mSiriusxmServiceManager.setCurrentMessageEventVisible(0);
        verify(mAlert, times(1)).setCurrentMessageEventVisible(0);
    }

    /**
     * @brief test getSiriusxmPreset method
     */
    @Test
    public void test_getSiriusxmPresetTest1() {

        when(mProfileManager.getIsPresetDefault()).thenReturn(null);
        mSiriusxmServiceManager.getSiriusxmPreset();
        verify(mPreset, times(0)).getSiriusxmPreset();
    }

    /**
     * @brief test getSiriusxmPreset method
     */
    @Test
    public void test_getSiriusxmPresetTest2() {
        when(SiriusxmCommonInfo.getInstance().getCurrentState()).thenReturn(SiriusxmConstants.ServiceState.READY);
        when(mProfileManager.getIsPresetDefault()).thenReturn("true");
        mSiriusxmServiceManager.getSiriusxmPreset();
    }
    /**
     * @brief test getSiriusxmPreset method
     */
    @Test
    public void test_getSiriusxmPresetTest3() {
        when(SiriusxmCommonInfo.getInstance().getCurrentState()).thenReturn(SiriusxmConstants.ServiceState.READY);
        when(mProfileManager.getIsPresetDefault()).thenReturn("false");
        mSiriusxmServiceManager.getSiriusxmPreset();
        verify(mPreset, times(0)).getSiriusxmPreset();
    }
    /**
     * @brief test getSiriusxmPreset method
     */
    @Test
    public void test_getSiriusxmPresetTest4() {
        when(mProfileManager.getIsPresetDefault()).thenReturn("true");
        mSiriusxmServiceManager.getSiriusxmPreset();
        verify(mPreset, times(0)).getSiriusxmPreset();
    }



    /**
     * @brief test getPresetListVisibleItems method
     */
    @Test
    public void test_getPresetListVisibleItems() {
        mSiriusxmServiceManager.getPresetListVisibleItems(1);
        verify(mPresetManager, times(1)).getPresetListVisibleItems(1);
    }

    /**
     * @brief test deletePresetInEmma method
     */
    @Test
    public void test_deletePresetInEmma() {
        when(mSiriusxmServiceManager.deletePresetInEmma(1)).thenReturn(0);
        Assert.assertEquals(0, mSiriusxmServiceManager.deletePresetInEmma(1));
    }

    /**
     * @brief test deletePreset method
     */
    @Test
    public void test_deletePreset() {
        mSiriusxmServiceManager.deletePreset(1);
        verify(mPresetManager, times(1)).deletePreset(1);
    }

    /**
     * @brief test getPresetList method
     */
    @Test
    public void test_getPresetList() {
        mSiriusxmServiceManager.getPresetList();
        verify(mPresetManager, times(1)).getPresetList();
    }

    /**
     * @brief test storePresetInEmma method
     */
    @Test
    public void test_storePresetInEmma() {
        mSiriusxmServiceManager.storePresetInEmma(1,1);
        verify(mPreset, times(1)).storePreset(1,1);
    }

    /**
     * @brief test storePreset method
     */
    @Test
    public void test_storePreset() {
        mSiriusxmServiceManager.storePreset(1,1);
        when(SiriusxmCommonInfo.getInstance().getValetMode()).thenReturn(true);
        mSiriusxmServiceManager.storePreset(1,1);
    }

    /**
     * @brief test getChannelAvailability method
     */
    @Test
    public void test_getChannelAvailability() {
        mSiriusxmServiceManager.getChannelAvailability(1);
        verify(mControl, times(1)).getChannelAvailability(1);
    }

    /**
     * @brief test getCurrentSignalAvailability method
     */
    @Test
    public void test_getCurrentSignalAvailability() {
        when(SiriusxmCommonInfo.getInstance().isSignalAvailable()).thenReturn(true);
        boolean result = mSiriusxmServiceManager.getCurrentSignalAvailability();
        Assert.assertEquals(true, result);
    }

    /**
     * @brief test getChannelListOnProfileChange method
     */
    @Test
    public void test_getChannelListOnProfileChange() throws Exception {
        Method method= SiriusxmServiceManager.class
                .getDeclaredMethod("getChannelListOnProfileChange");
        method.setAccessible(true);
        ArrayList<ChannelInfo> channelInfoList = new ArrayList<>();
        when(SiriusxmCommonInfo.getInstance().getAllChannelList()).thenReturn(channelInfoList);
        method.invoke(mSiriusxmServiceManager);
    }

    /**
     * @brief test getAllSportsTeamAlertStatus method
     */
    @Test
    public void test_getAllSportsTeamAlertStatus() {
        mSiriusxmServiceManager.getAllSportsTeamAlertStatus();
        verify(mAlert, times(1)).getAllSportsTeamAlertStatus();

    }

    /**
     * @brief test getAllArtistAndSongAlertStatus method
     */
    @Test
    public void test_getAllArtistAndSongAlertStatus() {
        mSiriusxmServiceManager.getAllArtistAndSongAlertStatus();
        verify(mAlert, times(1)).getAllArtistAndSongAlertStatus();

    }

    /**
     * @brief test getAllNotificationStatus method
     */
    @Test
    public void test_getAllNotificationStatus() {
        mSiriusxmServiceManager.getAllNotificationStatus();
        verify(mAlert, times(1)).getAllNotificationStatus();
    }

    /**
     * @brief test setAllNotifications method
     */
    @Test
    public void test_setAllNotifications() {
        mSiriusxmServiceManager.setAllNotifications(1);
        verify(mAlert, times(1)).setAllNotifications(1);
    }

    /**
     * @brief test enableAllSportsTeamAlert method
     */
    @Test
    public void test_enableAllSportsTeamAlert() {
        mSiriusxmServiceManager.enableAllSportsTeamAlert(1);
        verify(mAlert, times(1)).enableAllSportsTeamAlert(1);
    }

    /**
     * @brief test userMessageEventFeedback method
     */
    @Test
    public void test_userMessageEventFeedback() {
        mSiriusxmServiceManager.userMessageEventFeedback(1,0);
        verify(mAlert, times(1)).userMessageEventFeedback(1,0);
    }

    /**
     * @brief Method to test userMessageEventFeedback.
     */
    @Test
    public void test_userMessageEventFeedback_1() {
        mSiriusxmServiceManager.userMessageEventFeedback(1,null);
        verify(mAlert, times(1)).userMessageEventFeedback(1,null);
    }

    /**
     * @brief Method to test removeInboxMessage.
     */
    @Test
    public void testremoveInboxMessage() {
        mSiriusxmServiceManager.removeInboxMessage(null);
        verify(mAlert, times(1)).removeInboxMessage(null);
    }

    /**
     * @brief test toggleSportsTeamAlert method
     */
    @Test
    public void test_toggleSportsTeamAlert() {
        mSiriusxmServiceManager.toggleSportsTeamAlert(1,1);
        verify(mAlert, times(1)).toggleSportsTeamAlert(1,1);
    }

    /**
     * @brief test removeSportsTeamAlert method
     */
    @Test
    public void test_removeSportsTeamAlert() {
        mSiriusxmServiceManager.removeSportsTeamAlert(1,1,1);
        verify(mAlert, times(1)).removeSportsTeamAlert(1,1,1);
    }

    /**
     * @brief test addSportsTeamAlertState method
     */
    @Test
    public void test_addSportsTeamAlertState() {
        mSiriusxmServiceManager.addSportsTeamAlertState(1,1,true);
        verify(mAlert, times(1)).addSportsTeamAlertState(1,1,true,-1);
    }

    /**
     * @brief test addSportsTeamAlert method
     */
    @Test
    public void test_addSportsTeamAlert() {
        mSiriusxmServiceManager.addSportsTeamAlert(1,1,1);
        verify(mAlert, times(1)).addSportsTeamAlert(1,1,1);
    }

    /**
     * @brief test getCurrentSportsAlertDetails method
     */
    @Test
    public void test_getCurrentSportsAlertDetails() {
        mSiriusxmServiceManager.getCurrentSportsAlertDetails();
        verify(mAlert, times(1)).getCurrentSportsAlertDetails();
    }

    /**
     * @brief test getSportTeamForLeague method
     */
    @Test
    public void test_getSportTeamForLeague() {
        mSiriusxmServiceManager.getSportTeamForLeague(1);
        verify(mAlert, times(1)).getSportTeamForLeague(1);
    }

    /**
     * @brief test getAllSportsLeague method
     */
    @Test
    public void test_getAllSportsLeague() {
        mSiriusxmServiceManager.getAllSportsLeague();
        verify(mAlert, times(1)).getAllSportsLeague();
    }

    /**
     * @brief test getAllSportTeamAlerts method
     */
    @Test
    public void test_getAllSportTeamAlerts() {
        mSiriusxmServiceManager.getAllSportTeamAlerts();
        verify(mAlert, times(1)).getAllSportTeamAlerts();
    }

    /**
     * @brief test getContactPhoneNumber method
     */
    @Test
    public void test_getContactPhoneNumber() {
        mSiriusxmServiceManager.getContactPhoneNumber();
        verify(mAccount, times(1)).getContactPhoneNumber();
    }

    /**
     * @brief test getRadioId method
     */
    @Test
    public void test_getRadioId() {
        mSiriusxmServiceManager.getRadioId();
        verify(mAccount, times(1)).getRadioId();
    }

    /**
     * @brief test setTuneStart method
     */
    @Test
    public void test_setTuneStart() {
        mSiriusxmServiceManager.setTuneStart(true);
        verify(mAccount, times(1)).setTuneStart(true);
    }

    /**
     * @brief test getTuneStart method
     */
    @Test
    public void test_getTuneStart() {
        mSiriusxmServiceManager.getTuneStart();
        verify(mAccount, times(1)).getTuneStart();
    }

    /**
     * @brief test setBlockExplicit method
     */
    @Test
    public void test_setBlockExplicit() {
        mSiriusxmServiceManager.setBlockExplicit(true);
        verify(mAccount, times(1)).setBlockExplicit(true);
    }

    /**
     * @brief test getBlockExplicit method
     */
    @Test
    public void test_getBlockExplicit() {
        mSiriusxmServiceManager.getBlockExplicit();
        verify(mAccount, times(1)).getBlockExplicit();
    }

    /**
     * @brief test getRadioActive method
     */
    @Test
    public void test_getRadioActive() {
        mSiriusxmServiceManager.getRadioActive();
        verify(mAccount, times(1)).getRadioActive();
    }

    /**
     * @brief test getIsSubscribedChannelFta method
     */
    @Test
    public void test_getIsSubscribedChannelFta() {
        mSiriusxmServiceManager.getIsSubscribedChannelFta();
        verify(mAccount, times(1)).getIsSubscribedChannelFta();
    }

    /**
     * @brief test getTrialDaysRemaining method
     */
    @Test
    public void test_getTrialDaysRemaining() {
        mSiriusxmServiceManager.getTrialDaysRemaining();
        verify(mAccount, times(1)).getTrialDaysRemaining();
    }

    /**
     * @brief test getFreeToAirPeriodState method
     */
    @Test
    public void test_getFreeToAirPeriodState() {
        mSiriusxmServiceManager.getFreeToAirPeriodState();
        verify(mAccount, times(1)).getFreeToAirPeriodState();
    }

    /**
     * @brief test getSubscriptionStatus method
     */
    @Test
    public void test_getSubscriptionStatus() {
        mSiriusxmServiceManager.getSubscriptionStatus();
        verify(mAccount, times(1)).getSubscriptionStatus();
    }

    /**
     * @brief Method to test beginBroadcastDiag method
     */
    @Test
    public void testBeginBroadcastDiag() {
        mSiriusxmServiceManager.beginBroadcastDiag();
    }

    /**
     * @brief Method to test finishBroadcastDiag method
     */
    @Test
    public void testFinishBroadcastDiag() {
        TestUtils.setFieldValue("finishBroadcastDiag",mSiriusxmServiceManager,true);
        TestUtils.setFieldValue("mBroadCastConnection",mSiriusxmServiceManager,true);
        mSiriusxmServiceManager.finishBroadcastDiag();
    }

    /**
     * @brief Method to test getAllChannelList method
     */
    @Test
    public void testGetAllChannelList() {
        mSiriusxmServiceManager.getAllChannelList();
    }


    /**
     * @brief Method to test getAllChannelList method
     */
    @Test
    public void testGetAllChannelList_null() {
        when(SiriusxmCommonInfo.getInstance().getAllChannelList()).thenReturn(null);
        mSiriusxmServiceManager.getAllChannelList();
    }

    /**
     * @brief Method to test resetIvsm method
     */
    @Test
    public void testResetIvsm() {
        mSiriusxmServiceManager.resetIvsm();
    }

    /**
     * @brief Method to test userDataReset method
     */
    @Test
    public void testUserDataReset() {
        mSiriusxmServiceManager.userDataReset();
    }

    /**
     * @brief Method to test tuneToNextChannel method
     */
    @Test
    public void testTuneToNextChannel() {
        mSiriusxmServiceManager.tuneToNextChannel(0);
    }

    /**
     * @brief Method to test getSdarChannelNumber method
     */
    @Test
    public void testSdarChannelNumber() {
        mSiriusxmServiceManager.getSdarChannelNumber();
    }

    /**
     * @brief Method to test getSiriusPresetList method
     */
    @Test
    public void testSiriusPresetList() {
        when(SiriusxmCommonInfo.getInstance().getChannelListReady()).thenReturn(true);
        mSiriusxmServiceManager.getSiriusPresetList();
    }

    /**
     * @brief Method to test getSelectRoutineWithResult method
     */
    @Test
    public void testSelectRoutineWithResult() {
        mSiriusxmServiceManager.getSelectRoutineWithResult(2);
    }

    /**
     * @brief Method to test getValidatePackageWithResult method
     */
    @Test
    public void testValidatePackageWithResult() {
        mSiriusxmServiceManager.getValidatePackageWithResult();
    }

    /**
     * @brief Method to test getValidatePackageWithResult method
     */
    @Test
    public void testSetReplayToggleState() {
        mSiriusxmServiceManager.setReplayToggleState(true);
    }

    /**
     * @brief Method to test getValidatePackageWithResult method
     */
    @Test
    public void testGetReplayToggleState() {
        mSiriusxmServiceManager.getReplayToggleState();
    }

    /**
     * @brief Method to test getServiceManager method
     */
    @Test
    public void testGetServiceManager() {
        mSiriusxmServiceManager.getServiceManager();
    }

    /**
     * @brief Method to test onShutdown method
     */
    @Test
    public void testOnShutdown() {
        mSiriusxmServiceManager.onShutdown();
    }

    /**
     * @brief Method to test stopHistoricalDataTimer method
     */
    @Test
    public void testStopHistoricalDataTimer() {
        TestUtils.getMethod("stopHistoricalDataTimer", mSiriusxmServiceManager, null,
                null);
    }

    /**
     * @brief Method to test stopHistoricalDataTimer method
     */
    @Test
    public void testGetCallbackList() {
        RemoteCallbackList<ISiriusxmServiceCallback> result = mSiriusxmServiceManager.getCallbackList();
        Assert.assertEquals(mCallbackList,result);
    }

    /**
     * @brief Method to test stopHistoricalDataTimer method
     */
    @Test
    public void testGetChannelLogo() {
        suppress(methodsDeclaredIn(FwImages.class));
        mSiriusxmServiceManager.getChannelLogo(1);
    }

    /**
     * @brief Method to test getFilesDir method
     */
    @Test
    public void testGetFileDirPath() {
        File file = mock(File.class);
        when(mContext.getFilesDir()).thenReturn(file);
        mSiriusxmServiceManager.getFileDirPath();
    }

    /**
     * @brief Method to test getContext method
     */
    @Test
    public void testGetContext() {
        Context result = mSiriusxmServiceManager.getContext();
        Assert.assertEquals(result,mContext);
    }

    /**
     * @brief Method to test getEngModeCallbackList method
     */
    @Test
    public void testGetEngModeCallbackList() {
        RemoteCallbackList<ISiriusxmDiagnosticCallback> result = mSiriusxmServiceManager.getEngModeCallbackList();
        Assert.assertEquals(result,mEngModeCallbackList);
    }

    /**
     * @brief Method to test registerEngModeCallback method
     */
    @Test
    public void testRegisterEngModeCallback() {
        ISiriusxmDiagnosticCallback objt = mock(ISiriusxmDiagnosticCallback.class);
        mSiriusxmServiceManager.registerEngModeCallback(objt);
        verify(mEngModeCallbackList,times(1)).register(objt);
    }

    /**
     * @brief Method to test unRegisterEngModeCallback method
     */
    @Test
    public void testUnRegisterEngModeCallback() {
        ISiriusxmDiagnosticCallback objt = mock(ISiriusxmDiagnosticCallback.class);
        mSiriusxmServiceManager.unRegisterEngModeCallback(objt);
        verify(mEngModeCallbackList,times(1)).unregister(objt);
    }

    /**
     * @brief Method to test unRegisterEngModeCallback method
     */
    @Test
    public void testUnRegisterEngModeCallback_null() {
        ISiriusxmDiagnosticCallback objt = null;
        mSiriusxmServiceManager.unRegisterEngModeCallback(objt);
        verify(mEngModeCallbackList,times(1)).kill();
    }

    /**
     * @brief Method to test registerDiagnosticsCallback method
     */
    @Test
    public void testRegisterDiagnosticsCallback() {
        ISiriusxmDiagCallback objt = mock(ISiriusxmDiagCallback.class);
        mSiriusxmServiceManager.registerDiagnosticsCallback(objt);
        verify(mDiagCallbackList,times(1)).register(objt);
    }

    /**
     * @brief Method to test registerDiagnosticsCallback method
     */
    @Test
    public void testUnRegisterDiagnosticsCallback() {
        ISiriusxmDiagCallback objt = mock(ISiriusxmDiagCallback.class);
        mSiriusxmServiceManager.unRegisterDiagnosticsCallback(objt);
        verify(mDiagCallbackList,times(1)).unregister(objt);
    }

    /**
     * @brief Method to test registerDiagnosticsCallback method
     */
    @Test
    public void testUnRegisterDiagnosticsCallback_Null() {
        ISiriusxmDiagCallback objt = null;
        mSiriusxmServiceManager.unRegisterDiagnosticsCallback(objt);
        verify(mDiagCallbackList,times(1)).kill();
    }

    /**
     * @brief Method to test getFwUpdateCallbackList method.
     */
    @Test
    public void testGetFwUpdateCallbackList() {
        RemoteCallbackList<ISiriusxmFirmwareUpdateListener> result = mSiriusxmServiceManager.getFwUpdateCallbackList();
        Assert.assertEquals(result, mFwUpdateCallbackList);
    }

    /**
     * @brief Method to test beginBroadcastFwUpdate method.
     */
    @Test
    public void testBeginBroadcastFwUpdate() {
        int result = mFwUpdateCallbackList.beginBroadcast();
        mSiriusxmServiceManager.beginBroadcastFwUpdate();
        Assert.assertEquals(0,result);
    }

    /**
     * @brief Method to finishBroadcastEngMode.
     */
    @Test
    public void testFinishBroadcastFwUpdate() {
        Whitebox.setInternalState(mSiriusxmServiceManager,"mFwUpdateBroadCastConnection",true);
        mSiriusxmServiceManager.finishBroadcastFwUpdate();
    }

    /**
     * @brief Method to test updateImageState method
     */
    @Test
    public void testUpdateImageState() {
        mSiriusxmServiceManager.updateImageState(new DownloadingImageStatus(CHANNEL_LIST_LOGO,1));
        verify(SiriusxmCommonInfo.getInstance(),times(1)).setChannelListLogoState(1);
    }

    /**
     * @brief Method to test updateImageState method
     */
    @Test
    public void testUpdateImageState_default() {
        mSiriusxmServiceManager.updateImageState(new DownloadingImageStatus(-1,1));
        verify(SiriusxmCommonInfo.getInstance(),times(0)).setChannelListLogoState(1);
    }

    /**
     * @brief test setAudioState method
     */
    @Test
    public void test_setAudioState_Play() {
        mSiriusxmServiceManager.setAudioState(SiriusxmConstants.AudioState.AUDIO_STATUS_PLAY);
    }

    /**
     * @brief test setAudioState method
     */
    @Test
    public void test_setAudioState_Pause() {
        mSiriusxmServiceManager.setAudioState(SiriusxmConstants.AudioState.AUDIO_STATUS_PAUSE);
    }

    /**
     * @brief test setAudioState method
     */
    @Test
    public void test_setAudioState_else() {
        mSiriusxmServiceManager.setAudioState(-1);
    }

    /**
     * @brief test getProfileManager method
     */
    @Test
    public void test_getProfileManager() {
        ProfileManager result = mSiriusxmServiceManager.getProfileManager();
        Assert.assertEquals(result, mProfileManager);
    }

    /**
     * @brief test baselineResetFileExchange method
     */
    @Test
    public void test_baselineResetFileExchange() {
        mSiriusxmServiceManager.baselineResetFileExchange();
        verify(mSxmFactoryResetManager,times(1)).baselineResetFileExchange();
    }

    /**
     * @brief test getPackageIndicationValidate method
     */
    @Test
    public void test_getPackageIndicationValidate() {
        mSiriusxmServiceManager.getPackageIndicationValidate();
        verify(mDiag,times(1)).getPackageIndicationValidate();
    }

    /**
     * @brief test getSiriusXmHistoricalData method
     */
    @Test
    public void test_getSiriusXmHistoricalData() {
        mSiriusxmServiceManager.getSiriusXmHistoricalData();
        verify(mDiag,times(1)).getSiriusXmHistoricalData();
    }

    /**
     * @brief test startCallingNotifications method
     */
    @Test
    public void test_notifyProfileSettingChange() {
        mSiriusxmServiceManager.notifyProfileSettingChange();
        verify(mAccount,times(1)).getTuneStart();
        verify(mAccount,times(1)).getBlockExplicit();
        verify(mAlert,times(1)).getAllArtistAndSongAlertStatus();
        verify(mAlert,times(1)).getAllNotificationStatus();
        verify(mAlert,times(1)).getAllSportsTeamAlertStatus();
    }

    /**
     * @brief test startSiriusXmHistoricalData method
     */
    @Test
    public void test_startSiriusXmHistoricalData() {
        mSiriusxmServiceManager.startSiriusXmHistoricalData();
        verify(mDiag,times(1)).startSiriusXmHistoricalData();
    }

    /**
     * @brief test resetTimer method
     */
    @Test
    public void test_resetTimer() {
        mSiriusxmServiceManager.resetTimer();
        verify(mDiag,times(1)).resetTimer();
    }

    /**
     * @brief test tuneToChannel method
     */
    @Test
    public void test_tuneToChannel() {
        mSiriusxmServiceManager.tuneToChannel(1);
        verify(mDiag,times(1)).tuneToChannel(1);
    }

    /**
     * @brief test getFallBackStatus method
     */
    @Test
    public void test_getFallBackStatus() {
        mSiriusxmServiceManager.getFallBackStatus();
    }

    /**
     * @brief Method to test requestSiriusUpdate method.
     */
    @Test
    public void testRequestSiriusUpdate() {
        ISiriusxmFirmwareUpdateListener listener = null;
        mSiriusxmServiceManager.requestSiriusUpdate("",listener);
    }

    /**
     * @brief Method to test unregisterListener method.
     */
    @Test
    public void testUnRegisterListener() {
        ISiriusxmFirmwareUpdateListener listener = null;
        mSiriusxmServiceManager.unregisterListener(listener);
    }

    /**
     * @brief Method to test updatePresetSportsTeamAvailability method.
     */
    @Test
    public void test_updatePresetSportsTeamAvailability() {
        mSiriusxmServiceManager.updatePresetSportsTeamAvailability();
        verify(mPreset, times(1)).updatePresetSportsTeamAvailability();
    }

    /**
     * @brief Method to test handleMute method Play State.
     */
    @Test
    public void test_handleMute_PlayState() {
        mSiriusxmServiceManager.handleMute(0);
    }

    /**
     * @brief Method to test handleMute method Pause State.
     */
    @Test
    public void test_handleMute_PauseState() {
        mSiriusxmServiceManager.handleMute(1);
    }

    /**
     * @brief Method to test onAccountLoaded method.
     */
    @Test
    public void test_onAccountLoaded() {
        mSiriusxmServiceManager.onAccountLoaded();
        verify(mAccount, times(1)).onAccountLoaded();
        verify(mProfileManager, times(1)).onAccountLoaded();
    }

    /**
     * @brief Method to test getLastTunedChannel method.
     */
    @Test
    public void testgetLastTunedChannel() {
        PowerMockito.mockStatic(Uri.class);
        Uri uri = mock(Uri.class);
        TestUtils.setFieldValue("contentUri",mSiriusxmServiceManager,uri);
        mSiriusxmServiceManager.getLastTunedChannel();
    }

    /**
     * @brief Method to test tuneToDefaultChannel method.
     */
    @Test
    public void testtuneToDefaultChannel() {
        mSiriusxmServiceManager.tuneToDefaultChannel();
    }

    /**
     * @brief Method to test getChannelInfoForDirectTune method.
     */
    @Test
    public void testgetChannelInfoForDirectTune() {
        mSiriusxmServiceManager.getChannelInfoForDirectTune();
    }

    /**
     * @brief Method to test getThemeMode method.
     */
    @Test
    public void testgetThemeMode() throws Exception {
        Method method= SiriusxmServiceManager.class
                .getDeclaredMethod("getThemeMode");
        method.setAccessible(true);
        UiModeManager uiModeManager = mock(UiModeManager.class);
        when(SiriusxmServiceManager.getInstance().getContext().getSystemService(Context.UI_MODE_SERVICE)).thenReturn(uiModeManager);
        method.invoke(mSiriusxmServiceManager);
    }

    /**
     * @brief Method to test finishTimer method.
     */
    @Test
    public void testfinishTimer() {
        CountDownTimer countDownTimer = mock(CountDownTimer.class);
        TestUtils.setFieldValue("mIsTimerRunning",mSiriusxmServiceManager,true);
        TestUtils.setFieldValue("mTuneTimer",mSiriusxmServiceManager,countDownTimer);
        mSiriusxmServiceManager.finishTimer();
    }

    /**
     * @brief Method to test startTuneTimer method.
     */
    @Test
    public void teststartTuneTimer() throws Exception {
        CountDownTimer mc = mock(CountDownTimer.class);
        TestUtils.setFieldValue("mTuneTimer",mSiriusxmServiceManager,mc);
        mSiriusxmServiceManager.startTuneTimer();
        Field field = mSiriusxmServiceManager.getClass().getDeclaredField("mTuneTimer");
        field.setAccessible(true);
        CountDownTimer countDownTimer = (CountDownTimer) field.get(mSiriusxmServiceManager);
        countDownTimer.onTick(5);
        countDownTimer.onFinish();
    }

    /**
     * @brief Method to test startTenSecTimer method.
     */
    @Test
    public void teststartTenSecTimer() throws Exception {
        mSiriusxmServiceManager.startTenSecTimer();
        Field field = mSiriusxmServiceManager.getClass().getDeclaredField("mRunnable");
        field.setAccessible(true);
        Runnable runnable = (Runnable) field.get(mSiriusxmServiceManager);
        runnable.run();
    }

    /**
     * @brief Method to test onConfigurationUpdated method.
     */
    @Test
    public void testonConfigurationUpdated() {
        Configuration configuration = mock(Configuration.class);
        UiModeManager uiModeManager = mock(UiModeManager.class);
        when(SiriusxmCommonInfo.getInstance().getSiriusXmPresence()).thenReturn(true);
        Whitebox.setInternalState(mSiriusxmServiceManager,
                "mContext", mContext);
        when(SiriusxmServiceManager.getInstance().getContext().getSystemService(anyString())).thenReturn(uiModeManager);
        mSiriusxmServiceManager.onConfigurationUpdated(configuration);
        verify(mAccount,times(1)).updateLanguageToEmma(configuration);
    }

    @Test
    public void testCancelTimerTracker() {
        mSiriusxmServiceManager.cancelTimerTracker();
    }

    @Test
    public void testUpdateCloudPreset() {
        mSiriusxmServiceManager.updateCloudPreset();
    }
}

