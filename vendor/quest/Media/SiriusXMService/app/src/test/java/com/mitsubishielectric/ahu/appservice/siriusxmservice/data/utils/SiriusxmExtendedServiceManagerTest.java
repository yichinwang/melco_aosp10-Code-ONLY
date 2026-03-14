/*
 * @file      SiriusxmExtendedServiceManagerTest.java
 * @brief     SiriusXM testing class file SiriusxmExtendedServiceManager.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth TS
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Handler;
import android.os.IBinder;
import android.os.Message;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.externalinputkey.ExternalInputKeyServiceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.fwinterface.FwInitialization;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.io.File;
import java.lang.reflect.Method;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.whenNew;

/**
 * @brief SiriusXM testing class file SiriusxmExtendedServiceManager.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({SiriusxmCommonInfo.class, ExtSrvManager.class,
        ExternalInputKeyManager.class,Context.class,AudioModeManager.class,
        VehiclePowerServiceManager.class,VehiclePowerServiceListener.class,
        LogUtility.class,SiriusxmExtendedServiceManager.class,
        VehiclePowerServiceListener.IVehiclePowerServiceListener.class,
        IVehiclePowerServiceListener.class, VehiclePowerServiceManager.class,
        VehicleConfigManager.class, VCString.class, LogUtility.class})
@PowerMockListener(AnnotationEnabler.class)
public class SiriusxmExtendedServiceManagerTest {

    /**
     * Variable to store object of ServiceConnection.
     */
    @Mock
    ServiceConnection mServiceConnection;

    /**
     * Variable to store object of SiriusxmExtendedServiceManager.
     */
    @Mock
    SiriusxmExtendedServiceManager mSiriusxmExtendedServiceManager;

    /**
     * Variable to store object of ComponentName.
     */
    @Mock
    ComponentName name;

    /**
     * Variable to store object of IBinder.
     */
    @Mock
    IBinder service;

    /**
     * Variable to store object of VehiclePowerServiceManager.
     */
    @Mock
    VehiclePowerServiceManager mVehiclePowerServiceManager;

    /**
     * Variable to store object of Intent.
     */
    Intent mIntent;

    /**
     * Variable to store object of VehicleConfigManager.
     */
    @Mock
    VehicleConfigManager vehicleConfigManager;

    /**
     * Instance of VCString.
     */
    @Mock
    VCString vehicleModel;

    /**
     * Variable to store object of SiriusxmCommonInfo.
     */
    @Mock
    SiriusxmCommonInfo mSiriusxmCommonInfo;

    /**
     * Variable to store object of ExtSrvManager.
     */
    @Mock
    ExtSrvManager mExtSrvManager;

    /**
     * Variable to store object of ExternalInputKeyManager.
     */
    @Mock
    ExternalInputKeyManager mExternalInputKeyManager;

    /**
     * Variable to store object of ExternalInputKeyServiceManager.
     */
    @Mock
    ExternalInputKeyServiceManager mExternalInputKeyServiceManager;

    /**
     * Variable to store object of SiriusxmInfotainmentStateManager.
     */
    @Mock
    SiriusxmInfotainmentStateManager.ISiriusxmInfotainmentStateManagerListener s;

    /**
     * Variable to keep instance of getVehicleModelMethod.
     */
    private Method getVehicleModelMethod;

    /**
     * Variable to keep instance of getVehicleModelStringMethod.
     */
    private Method getVehicleModelStringMethod;

    /**
     * Variable to keep instance of resetStartUpStatus.
     */
    private Method resetStartUpStatus;

    /**
     * Variable to keep instance of getAudioRepetition.
     */
    private Method getAudioRepetition;

    @Mock
    VehiclePowerServiceListener mVehiclePowerServiceListener;

    /**
     * Variable to store object of LogUtility.
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Variable to store object of Context.
     */
    @Mock
    Context mContext;

    /**
     * Variable to store object of AudioModeManager.
     */
    @Mock
    AudioModeManager mAudioModeManager;

    /**
     * Variable to store object of FwInitialization.
     */
    @Mock
    FwInitialization mfwInitialization;

    /**
     * Variable to store object of VehicleConfigManager.
     */
    @Mock
    VehicleConfigManager mVehicleConfigManager;

    /**
     * Variable to store object of IVehiclePowerServiceListener.
     */
    @Mock
    VehiclePowerServiceListener.IVehiclePowerServiceListener vs;


    /**
     * @brief The setup method which will be invoked before all test cases.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);

        getVehicleModelMethod = SiriusxmExtendedServiceManager.class
                .getDeclaredMethod("checkVehicleModel");
        getVehicleModelMethod.setAccessible(true);

        getVehicleModelStringMethod = SiriusxmExtendedServiceManager.class
                .getDeclaredMethod("getVehicleModelString");
        getVehicleModelStringMethod.setAccessible(true);

        resetStartUpStatus = SiriusxmExtendedServiceManager.class.getDeclaredMethod("resetStartUpStatus");
        resetStartUpStatus.setAccessible(true);

        getAudioRepetition = SiriusxmExtendedServiceManager.class.getDeclaredMethod("getAudioRepetition");
        getAudioRepetition.setAccessible(true);

        PowerMockito.mockStatic(IVehiclePowerServiceListener.class);
        PowerMockito.mockStatic(SiriusxmExtendedServiceManager.class);
        PowerMockito.mockStatic(VehiclePowerServiceListener.class);
        PowerMockito.mockStatic(SiriusxmCommonInfo.class);

        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(mLogUtility);

        mContext = mock(Context.class);
        mSiriusxmExtendedServiceManager =
                mock(SiriusxmExtendedServiceManager.class);
        mExtSrvManager = mock(ExtSrvManager.class);
        mVehiclePowerServiceListener = mock(VehiclePowerServiceListener.class);
        vs = mock(VehiclePowerServiceListener.IVehiclePowerServiceListener.class);
        PowerMockito.mockStatic(VehiclePowerServiceListener.IVehiclePowerServiceListener.class);
        PowerMockito.whenNew(VehiclePowerServiceListener.class)
                .withNoArguments()
                .thenReturn(mVehiclePowerServiceListener);
        PowerMockito.mockStatic(VehiclePowerServiceManager.class);
        when(SiriusxmExtendedServiceManager.getInstance()).thenReturn(mSiriusxmExtendedServiceManager);
        PowerMockito.whenNew(VCString.class).withNoArguments().thenReturn(vehicleModel);
        when(SiriusxmCommonInfo.getInstance()).thenReturn(mSiriusxmCommonInfo);

        PowerMockito.mockStatic(VehicleConfigManager.class);
        PowerMockito.when(VehicleConfigManager.getInstance()).thenReturn(mVehicleConfigManager);

        TestUtils.setFieldValue("mExtSrvManager",mSiriusxmExtendedServiceManager,mExtSrvManager);
        TestUtils.setFieldValue("mVehiclePowerServiceListener",mSiriusxmExtendedServiceManager,
                mVehiclePowerServiceListener);
    }

    /**
     * @brief Method to test init.
     */
    @Test
    public void testInit() {
        FeatureSetManager featureSetManager = FeatureSetManager.getInstance();
        TestUtils.setFieldValue("mIntent",featureSetManager,mIntent);
        mSiriusxmExtendedServiceManager = new SiriusxmExtendedServiceManager();
        mSiriusxmExtendedServiceManager.init(mContext, mIntent);
    }

    /**
     * @brief Method to test connectToVehicleConfigManager.
     */
    @Test
    public void testConnectToVehicleConfigManager() throws Exception {
        mSiriusxmExtendedServiceManager = new SiriusxmExtendedServiceManager();
        PowerMockito.mockStatic(VehicleConfigManager.class);
        VehicleConfigManager.setReaderBinder(service);
        mSiriusxmExtendedServiceManager.connectToVehicleConfigManager(service);
    }

    /**
     * @brief Method to test getModelYear.
     */
    @Test
    public void test_getModelYear() throws Exception {
        Whitebox.setInternalState(mSiriusxmExtendedServiceManager, "mLogUtility", mLogUtility);
        TestUtils.setMethod("getModelYear", mSiriusxmExtendedServiceManager);
        Whitebox.invokeMethod(mSiriusxmExtendedServiceManager, "getModelYear");
    }


    /**
     * @brief Method to test isVehicleLockout.
     */
    @Test
    public void testIsVehicleLockout() throws Exception {
        mSiriusxmExtendedServiceManager.isVehicleLockout(true);
    }

    /**
     * @brief Test method to test getVehicleModelString Method
     */
    @Test
    public void test_getVehicleModelString() throws Exception {
        PowerMockito.mockStatic(VehicleConfigManager.class);
        mSiriusxmExtendedServiceManager = new SiriusxmExtendedServiceManager();
        when(VehicleConfigManager.getInstance()).thenReturn(vehicleConfigManager);
        vehicleModel.value = Constants.VehicleModelString.G_CHEROKEE;
        PowerMockito.whenNew(VCString.class).withNoArguments().thenReturn(vehicleModel);

        getVehicleModelStringMethod.invoke(mSiriusxmExtendedServiceManager);

        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(mLogUtility);

    }

    /**
     * @brief Method to test vehicle model.
     */
    @Test
    public void test_checkVehicleModel() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(mLogUtility);
        PowerMockito.mockStatic(VehicleConfigManager.class);
        mSiriusxmExtendedServiceManager = new SiriusxmExtendedServiceManager();
        when(VehicleConfigManager.getInstance()).thenReturn(vehicleConfigManager);
        vehicleModel.value = Constants.VehicleModelString.PROMASTER;
        PowerMockito.whenNew(VCString.class).withNoArguments().thenReturn(vehicleModel);
        Assert.assertEquals(true,getVehicleModelMethod.invoke(mSiriusxmExtendedServiceManager));
    }

    /**
     * @brief Method to test resetStartUpStatus.
     */
    @Test
    public void testResetStartUpStatus() throws Exception {
        mSiriusxmCommonInfo.setStartUpStatus(true);
        mSiriusxmCommonInfo.setSignalOnStartup(false);

        resetStartUpStatus.invoke(mSiriusxmExtendedServiceManager);
    }

    /**
     * @brief Method to test processNextMessage.
     */
    @Test
    public void testProcessNextMessage() {
        mSiriusxmExtendedServiceManager = new SiriusxmExtendedServiceManager();
        TestUtils.setFieldValue("mFwInitialization",mSiriusxmExtendedServiceManager,
                mfwInitialization);
        mSiriusxmExtendedServiceManager.processNextMessage();
    }

    /**
     * @brief Method to test isVehicleLockout.
     */
    @Test
    public void testisVehicleLockout() {
        mSiriusxmExtendedServiceManager = new SiriusxmExtendedServiceManager();
        TestUtils.setFieldValue("mFwInitialization",mSiriusxmExtendedServiceManager,
                mfwInitialization);
        mSiriusxmExtendedServiceManager.isVehicleLockout(true);
    }

    /**
     * @brief Method to test AudioRepetition.
     */
    @Test
    public void test_getAudioRepetition() throws Exception {
        mSiriusxmExtendedServiceManager = new SiriusxmExtendedServiceManager();
        getAudioRepetition.invoke(mSiriusxmExtendedServiceManager);
    }

    /**
     * @brief Method to test shutDownEmma.
     */
    @Test
    public void testShutDownEmma() throws Exception {
        EmmaHelper emmaHelper = EmmaHelper.getInstance();
        Handler handler = mock(Handler.class);
        TestUtils.setFieldValue("mHandler",emmaHelper,handler);
        when(handler.obtainMessage()).thenReturn(mock(Message.class));
        mSiriusxmExtendedServiceManager = new SiriusxmExtendedServiceManager();
        mVehiclePowerServiceManager = mock(VehiclePowerServiceManager.class);
        PowerMockito.whenNew(VehiclePowerServiceManager.class)
                .withNoArguments()
                .thenReturn(mVehiclePowerServiceManager);
        when(VehiclePowerServiceManager.getInstance()).thenReturn(mVehiclePowerServiceManager);
        mSiriusxmExtendedServiceManager.shutDownEmma();
    }

    /**
     * @brief Method to test InitSecond Method.
     */
    @Test
    public void testInitSecond() throws Exception {
        PowerMockito.mockStatic(Context.class);
        SiriusxmInfotainmentStateManager siriusxmInfo = mock(SiriusxmInfotainmentStateManager.class);
        mSiriusxmExtendedServiceManager = new SiriusxmExtendedServiceManager();
        mExternalInputKeyServiceManager = ExternalInputKeyServiceManager.getInstance();
        Intent intent = mock(Intent.class);
        ServiceConnection mServiceConnection  = mock(ServiceConnection.class);
        mContext = mock(Context.class);
        Whitebox.setInternalState(siriusxmInfo,
                "mIsmConnection",mServiceConnection);
        whenNew(ExternalInputKeyManager.class)
                .withNoArguments()
                .thenReturn(mExternalInputKeyManager);
        whenNew(Intent.class).withArguments(SiriusxmConstants.ISM_PACKAGE_NAME).thenReturn(intent);
        whenNew(Context.class).withNoArguments().thenReturn(mContext);
        mExtSrvManager=mock(ExtSrvManager.class);
        mExternalInputKeyManager = mock(ExternalInputKeyManager.class);
        PowerMockito.mockStatic(ExtSrvManager.class);
        PowerMockito.mockStatic(ExternalInputKeyManager.class);
        PowerMockito.when(ExternalInputKeyManager.getInstance())
                .thenReturn(mExternalInputKeyManager);
        PowerMockito.when(ExtSrvManager.getInstance()).thenReturn(mExtSrvManager);
        IBinder iBinder = mock(IBinder.class);
        TestUtils.setFieldValue("mExtSrvManager",mSiriusxmExtendedServiceManager,mExtSrvManager);
        TestUtils.setFieldValue("mContext",mExternalInputKeyServiceManager,mContext);
        TestUtils.setFieldValue("mExtKeyManager",mExternalInputKeyServiceManager,mExternalInputKeyManager);
        mSiriusxmExtendedServiceManager.init(mContext,iBinder);
    }

    /**
     * @brief Method to test onAppStart Method.
     */
    @Test
    public void testOnAppStart() throws RemoteException, NoSuchFieldException, IllegalAccessException {
        mVehiclePowerServiceListener = new VehiclePowerServiceListener();
        mSiriusxmExtendedServiceManager = new SiriusxmExtendedServiceManager();
        TestUtils.setFieldValue("mIVehiclePowerServiceListener",
                mSiriusxmExtendedServiceManager,vs);
        vs.onAppStart();
   }

    /**
     * @brief Method to test ClearMetadata Method.
     */
    @Test
    public void testClearMetadata() {
        mSiriusxmExtendedServiceManager = new SiriusxmExtendedServiceManager();
        mSiriusxmExtendedServiceManager.clearMetadata();
    }

    /**
     * @brief Method to test EmmaInitialize Method.
     */
    @Test
    public void testEmmaInitialize() throws Exception {
        FwInitialization f = new FwInitialization();
        File file = mock(File.class);
        when(mContext.getFilesDir()).thenReturn(file);
        String v = mContext.getFilesDir().getPath();
        mSiriusxmExtendedServiceManager = new SiriusxmExtendedServiceManager();
        TestUtils.setMethod("emmaInitialize",mSiriusxmExtendedServiceManager);
        TestUtils.setFieldValue("mFileDirPath",f,v);
        TestUtils.setFieldValue("mContext",mSiriusxmExtendedServiceManager,mContext);
        Whitebox.invokeMethod(mSiriusxmExtendedServiceManager,"emmaInitialize");
    }

    /**
     * @brief Method to test StartApplication Method.
     */
    @Test
    public void testStartApplication() throws Exception {
        IBinder iBinder = mock(IBinder.class);
        PowerMockito.mockStatic(AudioModeManager.class);
        AudioModeManager.setBinder(iBinder);
        mSiriusxmExtendedServiceManager = new SiriusxmExtendedServiceManager();
        TestUtils.setFieldValue("mExtSrvManager",mSiriusxmExtendedServiceManager,mExtSrvManager);
        TestUtils.setFieldValue("mContext",mSiriusxmExtendedServiceManager,mContext);
        mSiriusxmExtendedServiceManager.startApplication();
    }

    /**
     * @brief Method to test ConnectToVehiclePowerService Method.
     */
    @Test
    public void TestConnectToVehiclePowerService() throws Exception {
        IBinder iBinder = mock(IBinder.class);
        mSiriusxmExtendedServiceManager = new SiriusxmExtendedServiceManager();
        TestUtils.setMethod("connectToVehiclePowerService",mSiriusxmExtendedServiceManager);
        TestUtils.setFieldValue("mExtSrvManager",mSiriusxmExtendedServiceManager,mExtSrvManager);
        TestUtils.setFieldValue("mVehiclePowerServiceListener",
                mSiriusxmExtendedServiceManager,mVehiclePowerServiceListener);
        when(mExtSrvManager.getService(anyString())).thenReturn(iBinder);
        PowerMockito.whenNew(VehiclePowerServiceManager.class)
                .withNoArguments()
                .thenReturn(mVehiclePowerServiceManager);
        when(VehiclePowerServiceManager.getInstance()).thenReturn(mVehiclePowerServiceManager);
        Whitebox.invokeMethod(mSiriusxmExtendedServiceManager,"connectToVehiclePowerService");
    }
}
