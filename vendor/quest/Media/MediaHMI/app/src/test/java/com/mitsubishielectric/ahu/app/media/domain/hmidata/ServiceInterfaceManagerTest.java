/**
 * @file       ServiceInterfaceManagerTest.java
 * @brief      This file contains test implementation of ServiceInterfaceManager class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sangeetha Sadanandan
 */

package com.mitsubishielectric.ahu.app.media.domain.hmidata;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiServiceInterface;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.ServiceConnectionLog;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.IMediaServiceCallback;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.VehicleConfig;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioServiceInterface;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ISiriusxmServiceInterface;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * @brief Test for ServiceInterfaceManager class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, ServiceEventManager.class, ServiceInterfaceManager.class,
        IMediaServiceCallback.Stub.class, IRadioServiceInterface.Stub.class, VehiclePowerServiceManager.class,
        ISiriusxmServiceInterface.Stub.class, ExtSrvManager.class})

public class ServiceInterfaceManagerTest  {
    /**
     * Variable to store object of ServiceInterfaceManager
     */
    ServiceInterfaceManager mServiceInterfaceManager;

    /**
     * Variable to store object of mMediaSyncConnection
     */
    ServiceConnection mMediaSyncConnection;

    /**
     * Variable to store object of mRadioSyncConnection
     */
    ServiceConnection mRadioSyncConnection;

    /**
     * Variable to store object of mRadioSyncConnection
     */
    ServiceConnection mSiriusxmSyncConnection;

    /**
     * Variable to store object of mRadioSyncConnection
     */
    ServiceConnection mExtSrvMgrConnection;

    /**
     * Variable to store mock object of Context
     */
    @Mock
    Context mContext;

    /**
     * Variable to store mock object of ServiceConnectionLog
     */
    @Mock
    ServiceConnectionLog mRadioServiceConnectionLog;

    /**
     * Variable to store mock object of ServiceEventManager
     */
    @Mock
    ServiceEventManager mServiceEventManager;

    /**
     * Variable to store mock object of MediaHmiServiceInterface
     */
    @Mock
    MediaHmiServiceInterface mMediaHmiServiceInterface;

    /**
     * Variable to store mock object of SiriusxmHmiServiceInterface.
     */
    @Mock
    SiriusxmHmiServiceInterface mSiriusxmHmiServiceInterface;

    /**
     * Variable to store mock object of RadioHmiServiceInterface
     */
    @Mock
    private RadioHmiServiceInterface mRadioHmiServiceInterface;
    /**
     * Variable to store object of MediaHmiData
     */
    @Mock
    private MediaHmiData mMediaHmiData = null;
    private IMediaServiceCallback mMediaServiceCallback;
    private IRadioServiceInterface mRadioServiceInterface;

    @Mock
    RadioHmiData mRadioHmiData;
    private ISiriusxmServiceInterface mSiriusxmServiceInterface;

    @Mock
    ExtSrvManager mExtSrvManager;
    private VehiclePowerServiceManager mVehiclePowerServiceManager;

    /**
     * @brief Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setup() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(VehiclePowerServiceManager.class);
        PowerMockito.mockStatic(ExtSrvManager.class);
        PowerMockito.mockStatic(IMediaServiceCallback.Stub.class);
        PowerMockito.mockStatic(IRadioServiceInterface.Stub.class);
        PowerMockito.mockStatic(ISiriusxmServiceInterface.Stub.class);
        LogUtility logUtility = mock(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt()))
                .thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);
        mServiceInterfaceManager = ServiceInterfaceManager.getInstance();
        Whitebox.setInternalState(mServiceInterfaceManager, "mServiceEventManager",
                mServiceEventManager);
        Whitebox.setInternalState(mServiceInterfaceManager, "mMediaHmiData",
                mMediaHmiData);
        Whitebox.setInternalState(mServiceInterfaceManager, "mMediaHmiServiceInterface",
                mMediaHmiServiceInterface);
        Whitebox.setInternalState(mServiceInterfaceManager, "mContext", mContext);
        Whitebox.setInternalState(mServiceInterfaceManager, "mRadioHmiServiceInterface",
                mRadioHmiServiceInterface);
        Whitebox.setInternalState(mServiceInterfaceManager, "mSiriusxmHmiServiceInterface",
                mSiriusxmHmiServiceInterface);
        mVehiclePowerServiceManager = mock(VehiclePowerServiceManager.class);
        when(VehiclePowerServiceManager.getInstance()).thenReturn(mVehiclePowerServiceManager);
        mRadioHmiData = mock(RadioHmiData.class);
        Whitebox.setInternalState(mServiceInterfaceManager, "mRadioHmiData",
                mRadioHmiData);
        Whitebox.setInternalState(mServiceInterfaceManager, "mRadioServiceConnectionLog",
                mRadioServiceConnectionLog);

        when(ExtSrvManager.getInstance()).thenReturn(mExtSrvManager);

        mMediaSyncConnection = Whitebox.getInternalState(mServiceInterfaceManager, "mMediaSyncConnection");
        mRadioSyncConnection = Whitebox.getInternalState(mServiceInterfaceManager, "mRadioSyncConnection");
        mSiriusxmSyncConnection = Whitebox.getInternalState(mServiceInterfaceManager, "mSiriusxmSyncConnection");
        mExtSrvMgrConnection = Whitebox.getInternalState(mServiceInterfaceManager, "mExtSrvMgrConnection");

        mMediaServiceCallback = mock(IMediaServiceCallback.class);
        mRadioServiceInterface = mock(IRadioServiceInterface.class);
        mSiriusxmServiceInterface = mock(ISiriusxmServiceInterface.class);
    }

    /**
     * @brief Method to test getServiceEventManager()
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_getServiceEventManager() throws Exception {
        Whitebox.setInternalState(mServiceInterfaceManager, "mServiceEventManager", mServiceEventManager);
        assertEquals(mServiceEventManager, mServiceInterfaceManager.getServiceEventManager());
    }

    /**
     * @brief Method to test getMediaHmiServiceInterface()
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_getMediaHmiServiceInterface() throws Exception {
        assertEquals(mMediaHmiServiceInterface, mServiceInterfaceManager.getMediaHmiServiceInterface());
    }

    /**
     * @brief Method to test getRadioHmiServiceInterface()
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_getRadioHmiServiceInterface() throws Exception {
        assertEquals(mRadioHmiServiceInterface, mServiceInterfaceManager.getRadioHmiServiceInterface());
    }

    /**
     * @brief Method to test getCurrentMetadata()
     */
    @Test
    public void test_getMediaHmiData() throws Exception {
        assertEquals(mMediaHmiData, mServiceInterfaceManager.getMediaHmiData());
    }

    /**
     * @brief Method to test bindService()
     */
    @Test
    public void test_bindService() {
        mServiceInterfaceManager.bindService(mContext);

        when(mMediaHmiData.isServiceReady()).thenReturn(true);
        mServiceInterfaceManager.bindService(mContext);

    }

    /**
     * @brief Method to test unbindService()
     */
    @Test
    public void test_unbindService() {
        mServiceInterfaceManager.unbindService();

        Whitebox.setInternalState(mServiceInterfaceManager, "mEsmBroadcastReceiver", (Object[]) null);
        mServiceInterfaceManager.unbindService();

        Whitebox.setInternalState(mServiceInterfaceManager, "mExtServiceBindStatus", true);
        mServiceInterfaceManager.unbindService();

        Whitebox.setInternalState(mServiceInterfaceManager, "mContext", (Object[]) null);
        mServiceInterfaceManager.unbindService();
    }

    /**
     * Method to test unbindMediaService.
     **/
    @Test
    public void test_unbindMediaService() throws Exception {
        Whitebox.setInternalState(mServiceInterfaceManager, "mMediaServiceBindStatus", true);
        Whitebox.setInternalState(mServiceInterfaceManager, "mMediaServiceCallback", mMediaServiceCallback);
        Whitebox.invokeMethod(mServiceInterfaceManager, "unbindMediaService");

        Whitebox.setInternalState(mServiceInterfaceManager, "mMediaServiceBindStatus", true);
        doThrow(RemoteException.class).when(mMediaServiceCallback).unRegisterSettingsSyncConnection(any());
        Whitebox.invokeMethod(mServiceInterfaceManager, "unbindMediaService");

        Whitebox.setInternalState(mServiceInterfaceManager, "mMediaServiceCallback", (Object[]) null);
        Whitebox.setInternalState(mServiceInterfaceManager, "mMediaServiceBindStatus", true);
        Whitebox.invokeMethod(mServiceInterfaceManager, "unbindMediaService");

        doThrow(IllegalArgumentException.class).when(mContext).unbindService(any());
        Whitebox.setInternalState(mServiceInterfaceManager, "mMediaServiceBindStatus", true);
        Whitebox.invokeMethod(mServiceInterfaceManager, "unbindMediaService");
    }

    /**
     * Method to test unbindRadioService.
     **/
    @Test
    public void test_unbindRadioService() throws Exception {
        Whitebox.setInternalState(mServiceInterfaceManager, "mRadioServiceBindStatus", true);
        Whitebox.setInternalState(mServiceInterfaceManager, "mRadioServiceInterface", mock(IRadioServiceInterface.class));
        Whitebox.invokeMethod(mServiceInterfaceManager, "unbindRadioService");

        Whitebox.setInternalState(mServiceInterfaceManager, "mRadioServiceBindStatus", true);
        Whitebox.setInternalState(mServiceInterfaceManager, "mRadioServiceInterface", mRadioServiceInterface);
        doThrow(RemoteException.class).when(mRadioServiceInterface).removeTunerImageCallback(any());
        Whitebox.invokeMethod(mServiceInterfaceManager, "unbindRadioService");

        Whitebox.setInternalState(mServiceInterfaceManager, "mRadioServiceBindStatus", true);
        Whitebox.setInternalState(mServiceInterfaceManager, "mRadioServiceInterface", (Object[]) null);
        Whitebox.invokeMethod(mServiceInterfaceManager, "unbindRadioService");

        Whitebox.setInternalState(mServiceInterfaceManager, "mRadioServiceBindStatus", true);
        doThrow(IllegalArgumentException.class).when(mContext).unbindService(any());
        Whitebox.invokeMethod(mServiceInterfaceManager, "unbindRadioService");
    }

    /**
     * Method to test unbindSiriusxmService.
     **/
    @Test
    public void test_unbindSiriusxmService() throws Exception {
        Whitebox.setInternalState(mServiceInterfaceManager, "mSiriusxmServiceBindStatus", true);
        Whitebox.setInternalState(mServiceInterfaceManager, "mSiriusxmServiceInterface", mock(ISiriusxmServiceInterface.class));
        Whitebox.invokeMethod(mServiceInterfaceManager, "unbindSiriusxmService");

        Whitebox.setInternalState(mServiceInterfaceManager, "mSiriusxmServiceBindStatus", true);
        Whitebox.setInternalState(mServiceInterfaceManager, "mSiriusxmServiceInterface", mSiriusxmServiceInterface);
        doThrow(RemoteException.class).when(mSiriusxmServiceInterface).removeExternalInputKeyCallback(any());
        Whitebox.invokeMethod(mServiceInterfaceManager, "unbindSiriusxmService");

        Whitebox.setInternalState(mServiceInterfaceManager, "mSiriusxmServiceBindStatus", true);
        Whitebox.setInternalState(mServiceInterfaceManager, "mSiriusxmServiceInterface", (Object[]) null);
        Whitebox.invokeMethod(mServiceInterfaceManager, "unbindSiriusxmService");

        Whitebox.setInternalState(mServiceInterfaceManager, "mSiriusxmServiceBindStatus", true);
        doThrow(IllegalArgumentException.class).when(mContext).unbindService(any());
        Whitebox.invokeMethod(mServiceInterfaceManager, "unbindSiriusxmService");
    }

    @Test
    public void test_notifyServiceReady() throws Exception {
        Whitebox.setInternalState(mServiceInterfaceManager, "mMediaServiceBindSuccess", true);
        Whitebox.setInternalState(mServiceInterfaceManager, "mRadioServiceBindSuccess", true);
        Whitebox.setInternalState(mServiceInterfaceManager, "mSiriusxmServiceBindSuccess", true);
        when(mMediaHmiServiceInterface.isMediaServiceReady()).thenReturn(true);
        Whitebox.invokeMethod(mServiceInterfaceManager, "notifyServiceReady", true);

        Whitebox.setInternalState(mServiceInterfaceManager, "mMediaServiceBindSuccess", true);
        Whitebox.setInternalState(mServiceInterfaceManager, "mRadioServiceBindSuccess", true);
        when(mMediaHmiServiceInterface.getVehicleConfiguration()).thenReturn(mock(VehicleConfig.class));
        Whitebox.setInternalState(mServiceInterfaceManager, "mSiriusxmServiceBindSuccess", false);
        Whitebox.invokeMethod(mServiceInterfaceManager, "notifyServiceReady", true);


        Whitebox.setInternalState(mServiceInterfaceManager, "mMediaServiceBindSuccess", true);
        Whitebox.setInternalState(mServiceInterfaceManager, "mRadioServiceBindSuccess", true);
        when(mMediaHmiServiceInterface.getVehicleConfiguration()).thenReturn(mock(VehicleConfig.class));
        when(mMediaHmiServiceInterface.getVehicleConfiguration().getSiriusxmPresence()).thenReturn(true);
        Whitebox.setInternalState(mServiceInterfaceManager, "mSiriusxmServiceBindSuccess", false);
        Whitebox.invokeMethod(mServiceInterfaceManager, "notifyServiceReady", true);

        Whitebox.setInternalState(mServiceInterfaceManager, "mMediaServiceBindSuccess", true);
        Whitebox.setInternalState(mServiceInterfaceManager, "mRadioServiceBindSuccess", true);
        when(mMediaHmiServiceInterface.getVehicleConfiguration()).thenReturn(null);
        Whitebox.setInternalState(mServiceInterfaceManager, "mSiriusxmServiceBindSuccess", false);
        Whitebox.invokeMethod(mServiceInterfaceManager, "notifyServiceReady", true);

        Whitebox.invokeMethod(mServiceInterfaceManager, "notifyServiceReady", false);
    }

    /**
     * Method to test getPopupBindStatus.
     **/
    @Test
    public void testgetPopupBindStatus() throws Exception {
        mServiceInterfaceManager.getPopupBindStatus();
    }
    /**
     * Method to test getMediaHmiSettingsServiceInterface.
     **/
    @Test
    public void testgetMediaHmiSettingsServiceInterface() throws Exception {
        mServiceInterfaceManager.getMediaHmiSettingsServiceInterface();
    }

    /**
     * Method to test getSiriusxmServiceInterface.
     **/
    @Test
    public void testgetSiriusxmServiceInterface() throws Exception {
        mServiceInterfaceManager.getSiriusxmServiceInterface();
    }

    @Test
    public void test_getMediaHmiSettingsServiceInterface() {
        assertEquals(mMediaHmiServiceInterface,
                mServiceInterfaceManager.getMediaHmiServiceInterface());
    }

    @Test
    public void test_getSiriusxmHmiServiceInterface(){
        assertEquals(mSiriusxmHmiServiceInterface,
                mServiceInterfaceManager.getSiriusxmHmiServiceInterface());
    }


    /**
     * Method to test onServiceConnected.
     **/
    @Test
    public void test_onServiceConnected() throws Exception {
        when(IMediaServiceCallback.Stub.asInterface(any()))
                .thenReturn(mMediaServiceCallback);
        mMediaSyncConnection.onServiceConnected(mock(ComponentName.class), mock(IBinder.class));

        doThrow(RemoteException.class).when(mMediaServiceCallback).registerAsyncConnection(any());
        mMediaSyncConnection.onServiceConnected(mock(ComponentName.class), mock(IBinder.class));
    }

    /**
     * Method to test onServiceDisconnected.
     **/
    @Test
    public void test_onServiceDisconnected() throws Exception {
        mMediaSyncConnection.onServiceDisconnected(mock(ComponentName.class));
    }

    /**
     * Method to test onServiceConnected radio.
     **/
    @Test
    public void test_onServiceConnected_radio() throws Exception {
        when(IRadioServiceInterface.Stub.asInterface(any()))
                .thenReturn(mRadioServiceInterface);
        mRadioSyncConnection.onServiceConnected(mock(ComponentName.class), mock(IBinder.class));

        doThrow(RemoteException.class).when(mRadioServiceInterface).addTunerCallback(any());
        mRadioSyncConnection.onServiceConnected(mock(ComponentName.class), mock(IBinder.class));
    }

    /**
     * Method to test onServiceDisconnected radio.
     **/
    @Test
    public void test_onServiceDisconnected_radio() throws Exception {
        mRadioSyncConnection.onServiceDisconnected(mock(ComponentName.class));
    }

    /**
     * Method to test onServiceConnected sxm.
     **/
    @Test
    public void test_onServiceConnected_sxm() throws Exception {
        when(ISiriusxmServiceInterface.Stub.asInterface(any()))
                .thenReturn(mSiriusxmServiceInterface);
        mSiriusxmSyncConnection.onServiceConnected(mock(ComponentName.class), mock(IBinder.class));

        doThrow(RemoteException.class).when(mSiriusxmServiceInterface).addTunerCallback(any());
        mSiriusxmSyncConnection.onServiceConnected(mock(ComponentName.class), mock(IBinder.class));
    }

    /**
     * Method to test onServiceDisconnected sxm.
     **/
    @Test
    public void test_onServiceDisconnected_sxm() throws Exception {
        mSiriusxmSyncConnection.onServiceDisconnected(mock(ComponentName.class));
    }

    /**
     * Method to test onServiceConnected esm.
     **/
    @Test
    public void test_onServiceConnected_esm() throws Exception {
        mExtSrvMgrConnection.onServiceConnected(mock(ComponentName.class), mock(IBinder.class));
    }

    /**
     * Method to test onServiceDisconnected esm.
     **/
    @Test
    public void test_onServiceDisconnected_esm() throws Exception {
        mExtSrvMgrConnection.onServiceDisconnected(mock(ComponentName.class));
    }

    /**
     * Method to test registerEsmFwReceiver.
     **/
    @Test
    public void test_registerEsmFwReceiver() throws Exception {
        mServiceInterfaceManager.registerEsmFwReceiver();
    }

    /**
     * Method to test bindSiriusxmService.
     **/
    @Test
    public void test_bindSiriusxmService() throws Exception {
        Whitebox.setInternalState(mServiceInterfaceManager, "mIsAppEarlyStarted", true);
        mServiceInterfaceManager.bindSiriusxmService();
    }

    /**
     * Method to test onExtendedServiceConnected.
     **/
    @Test
    public void test_onExtendedServiceConnected() throws Exception {
        Whitebox.invokeMethod(mServiceInterfaceManager, "onExtendedServiceConnected", mock(IBinder.class));
        Whitebox.invokeMethod(mServiceInterfaceManager, "onExtendedServiceConnected", null);
    }

    /**
     * Method to test connectToVehiclePowerService.
     **/
    @Test
    public void test_connectToVehiclePowerService() throws Exception {

        IBinder iBinder = mock(IBinder.class);
        when(mExtSrvManager.getService(Const.VEHICLE_POWER_SERVICE)).thenReturn(iBinder);
        Whitebox.invokeMethod(mServiceInterfaceManager, "connectToVehiclePowerService", mExtSrvManager);

        Whitebox.invokeMethod(mServiceInterfaceManager, "connectToVehiclePowerService", null);
    }

    /**
     * Method to test earlyAppStartedCheck.
     **/
    @Test
    public void test_earlyAppStartedCheck() throws Exception {
        Whitebox.invokeMethod(mServiceInterfaceManager, "earlyAppStartedCheck", 1);
    }

    /**
     * Method to test setPresetCount.
     **/
    @Test
    public void test_setPresetCount() throws Exception {
        when(mRadioHmiServiceInterface.getPresetCount()).thenReturn(1);
        Whitebox.invokeMethod(mServiceInterfaceManager, "setPresetCount");
    }

    /**
     * Method to test bindModules.
     **/
    @Test
    public void test_bindModules() throws Exception {
        Whitebox.invokeMethod(mServiceInterfaceManager, "bindModules");
    }

    /**
     * Method to test fwServiceCrashReceiver.
     **/
    @Test
    public void test_fwServiceCrashReceiver() throws Exception {

        Intent intent = mock(Intent.class);
        when(intent.getExtras()).thenReturn(mock(Bundle.class));
        when(intent.hasExtra(Const.ESM_SERVICE)).thenReturn(true);
        Whitebox.invokeMethod(mServiceInterfaceManager, "fwServiceCrashReceiver", intent);

        when(intent.hasExtra(Const.POPUP_SERVICE)).thenReturn(true);
        Whitebox.invokeMethod(mServiceInterfaceManager, "fwServiceCrashReceiver", intent);


        when(intent.hasExtra(Const.EXTERNAL_INPUT_KEY_SERVICE)).thenReturn(true);
        Whitebox.invokeMethod(mServiceInterfaceManager, "fwServiceCrashReceiver", intent);

        Whitebox.invokeMethod(mServiceInterfaceManager, "fwServiceCrashReceiver", null);

        when(intent.getExtras()).thenReturn(null);
        Whitebox.invokeMethod(mServiceInterfaceManager, "fwServiceCrashReceiver", intent);
    }

    /**
     * Method to test bindExtendedService.
     **/
    @Test
    public void test_bindExtendedService() throws Exception {
        Whitebox.invokeMethod(mServiceInterfaceManager, "bindExtendedService", mContext);

        Whitebox.invokeMethod(mServiceInterfaceManager, "bindExtendedService", null);


    }

    /**
     * Method to test getServiceHandler.
     **/
    @Test
    public void test_getServiceHandler() throws Exception {
        mServiceInterfaceManager.getServiceHandler();
    }

    @Test
    public void test_mVpsStatusRunnable_run() throws Exception {
        Runnable runnable = Whitebox.getInternalState(mServiceInterfaceManager, "mVpsStatusRunnable");
        runnable.run();

        when(mVehiclePowerServiceManager.normalAppServicesStarted()).thenReturn(true);
        runnable.run();

        doThrow(RemoteException.class).when(mVehiclePowerServiceManager).normalAppServicesStarted();
        runnable.run();

        when(VehiclePowerServiceManager.getInstance()).thenReturn(null);
        runnable.run();
    }

    /**
     * @brief Method for reflection of private variable.
     * @param declarable : name of the declared variable
     * @return Field : object of the reflection field
     * @throws NoSuchFieldException : Handles unhandled NoSuchFieldException
     */
    public Field setReflectPrivateField(String declarable)
            throws NoSuchFieldException {
        Field field = mServiceInterfaceManager.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        return field;
    }
}