/**
 * @file      IpcSiriusxmServiceManagerTest.java
 * @brief     This class contains the Junit test case for IpcSiriusxmServiceManager.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Abhijith
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.res.Resources;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IipcManagerTelematicRequestInterface;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IipcMangerServiceListener;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.Iipcmanagerserviceinterface;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManager;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.TelematicSettingRequest;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetadataInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.Assert;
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

import java.lang.reflect.Field;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.whenNew;

/**
 * @brief Junit Test class for IpcSiriusxmServiceManager.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({IpcSiriusxmServiceManager.class,IpcManager.class,
        Iipcmanagerserviceinterface.class})
@PowerMockListener(AnnotationEnabler.class)
public class IpcSiriusxmServiceManagerTest {

    /**
     * Member variable for keeping the instance of IpcSiriusxmServiceManager.
     */
    private IpcSiriusxmServiceManager mIpcSiriusxmServiceManager;

    /**
     * Member variable for keeping the instance of MetadataInfo.
     */
    @Mock
    MetadataInfo mMetadataInfo;

    /**
     * Member variable for keeping the instance of ChannelInfo.
     */
    @Mock
    ChannelInfo mChannelInfo;

    /**
     * Member variable for keeping the instance of mIpcManagerServiceInterface.
     */
    @Mock
    private IpcManager mIpcManagerServiceInterface;

    /**
     * Member variable for keeping the instance of SiriusxmCommonInfo.
     */
    @InjectMocks
    SiriusxmCommonInfo mSiriusxmCommonInfo;

    /**
     * Member variable for keeping the instance of ComponentName.
     */
    @Mock
    private ComponentName mComponentName;

    /**
     * Member variable for keeping the instance of IBinder.
     */
    @Mock
    private IBinder mIBinder;

    /**
     * Member variable for keeping context.
     */
    @Mock
    private Context mContext;

    /**
     * @brief Method which initialize mocks.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(IpcManager.class);
        PowerMockito.mockStatic(Iipcmanagerserviceinterface.class);
        mIpcSiriusxmServiceManager = IpcSiriusxmServiceManager.getInstance();
        mSiriusxmCommonInfo = mock(SiriusxmCommonInfo.class);
    }

    /**
     * @brief Method to test registerIpcService success.
     */
    @Test
    public void test_registerIpcServiceSuccess()throws NoSuchFieldException,
            IllegalAccessException {
        ServiceConnection mServiceConnection = null;
        IpcManager.setBinder(mIBinder);
        when(IpcManager.getInstance()).thenReturn(mIpcManagerServiceInterface);
        Field field = null;
        field = mIpcSiriusxmServiceManager.getClass().getDeclaredField("mServiceConnection");
        field.setAccessible(true);
        mServiceConnection = (ServiceConnection) field.get(mIpcSiriusxmServiceManager);
        Intent lcMock = mock(Intent.class);
        try {
            whenNew(Intent.class).withArguments(SiriusxmConstants.IPC_SERVICE_PACKAGE_NAME).thenReturn(lcMock);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, e.getMessage());
        }
        when(mContext.bindService(lcMock, mServiceConnection, Context.BIND_AUTO_CREATE)).thenReturn(true);
        mIpcSiriusxmServiceManager.registerIpcService(mContext);
    }

    /**
     * @brief Method to test getInstance.
     */
    @Test
    public void testGetInstance() {
        IpcSiriusxmServiceManager result = IpcSiriusxmServiceManager.getInstance();
        Assert.assertEquals(mIpcSiriusxmServiceManager, result);
    }

    /**
     * @brief Method to test notifyChannelInfoStatus.
     */
    @Test
    public void test_notifyChannelInfoStatus() throws  Exception {
        when(mMetadataInfo.getTrackName()).thenReturn("getTrackNameResponse");
        when(mMetadataInfo.getArtistName()).thenReturn("getArtistNameResponse");
        when(mMetadataInfo.getGameVisitorScore()).thenReturn("getGameVisitorScoreResponse");
        when(mMetadataInfo.getGameHomeScore()).thenReturn("getGameHomeScoreResponse");
        when(mMetadataInfo.getGameTime()).thenReturn("getGameTimeResponse");
        when(mChannelInfo.getChannelNumber()).thenReturn(0L);
        when(mChannelInfo.getDisplayChannelName()).thenReturn("getDisplayChannelNameResponse");
        when(mChannelInfo.getChannelType()).thenReturn(0);
        SiriusxmCommonInfo.getInstance().setIsVehicleModelAvailable(true);
        SiriusxmCommonInfo.getInstance().setVehicleModelString(Constants.VehicleModelString.PROMASTER);
        mIpcSiriusxmServiceManager.notifyChannelInfoStatus(new ChannelInfo(0,
                0L, null, null, true));
    }

    /**
     * @brief Method to test notifyMetadataInfoStatus.
     */
    @Test
    public void test_notifyMetadataInfoStatus() throws Exception{
        SiriusxmCommonInfo s = mock(SiriusxmCommonInfo.class);
        when(mMetadataInfo.getTrackName()).thenReturn("getTrackNameResponse");
        when(mMetadataInfo.getArtistName()).thenReturn("getArtistNameResponse");
        when(mMetadataInfo.getGameVisitorScore()).thenReturn("getGameVisitorScoreResponse");
        when(mMetadataInfo.getGameHomeScore()).thenReturn("getGameHomeScoreResponse");
        when(mMetadataInfo.getGameTime()).thenReturn("getGameTimeResponse");
        when(mChannelInfo.getChannelNumber()).thenReturn(0L);
        when(mChannelInfo.getDisplayChannelName()).thenReturn("getDisplayChannelNameResponse");
        when(mChannelInfo.getChannelType()).thenReturn(0);
        when(s.getIsVehicleModelAvailable()).thenReturn(true);
        mIpcSiriusxmServiceManager.notifyMetadataInfoStatus(new MetadataInfo());
    }

    /**
     * @brief Method to test notifySeekStatus.
     */
    @Test
    public void test_notifySeekStatus() throws Exception{
        mIpcSiriusxmServiceManager.notifySeekStatus();
    }

    /**
     * @brief Method to test notifyAudioInfoToIpc.
     */
    @Test
    public void testNotifyAudioInfoToIpc() throws Exception{
        mIpcSiriusxmServiceManager.notifyAudioInfoToIpc();
    }

    /**
     * @brief Method to test updateNotifyAudioStatus.
     */
    @Test
    public void testupdateNotifyAudioStatus() throws Exception {
        IpcManager ipcManager = mock(IpcManager.class);
        when(IpcManager.getInstance()).thenReturn(mIpcManagerServiceInterface);
        TestUtils.setMethod("updateNotifyAudioStatus", mIpcSiriusxmServiceManager);
        Whitebox.invokeMethod(mIpcSiriusxmServiceManager,
                "updateNotifyAudioStatus",1,1);

    }

    /**
     * @brief Method to test populateAudioStatus.
     */
    @Test (expected = NullPointerException.class)
    public void testPopulateAudioStatus() throws Exception {
        TestUtils.setMethod("populateAudioStatus",mIpcSiriusxmServiceManager);
        TestUtils.setFieldValue("mChannelInfo",mIpcSiriusxmServiceManager,mChannelInfo);
        TestUtils.setFieldValue("mMetadataInfo",mIpcSiriusxmServiceManager,mMetadataInfo);
        TestUtils.setFieldValue("mContext",mIpcSiriusxmServiceManager,mContext);
        when(mContext.getResources()).thenReturn(mock(Resources.class));
        when(mChannelInfo.getChannelType()).thenReturn(2);
        Whitebox.invokeMethod(mIpcSiriusxmServiceManager,"populateAudioStatus",1);
    }

    /**
     * @brief Method to test populateAudioStatus else case.
     */
    @Test
    public void test_PopulateAudio_else() throws Exception {
        TestUtils.setMethod("populateAudioStatus",mIpcSiriusxmServiceManager);
        TestUtils.setFieldValue("mChannelInfo",mIpcSiriusxmServiceManager,mChannelInfo);
        TestUtils.setFieldValue("mMetadataInfo",mIpcSiriusxmServiceManager,mMetadataInfo);
        when(mChannelInfo.getChannelType()).thenReturn(1);
        Whitebox.invokeMethod(mIpcSiriusxmServiceManager,"populateAudioStatus",1);
    }

    /**
     * @brief Method to test notifyStatus.
     */
    @Test
    public void testNotifyStatus() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        Field field = mIpcSiriusxmServiceManager.getClass().getDeclaredField("mIpcMangerServiceListener");
        field.setAccessible(true);
        IipcMangerServiceListener mIpcMangerServiceListener = (IipcMangerServiceListener) field.get(mIpcSiriusxmServiceManager);
        mIpcMangerServiceListener.notifyStatus(2,2);
    }

    /**
     * @brief Method to test notifyAllStatus.
     */
    @Test
    public void testNotifyAllStatus() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        TelematicSettingRequest telematicSettingRequest = mock(TelematicSettingRequest.class);
        Field field = mIpcSiriusxmServiceManager.getClass().getDeclaredField("mIpcMangerServiceListener");
        field.setAccessible(true);
        IipcMangerServiceListener mIpcMangerServiceListener = (IipcMangerServiceListener) field.get(mIpcSiriusxmServiceManager);
        mIpcMangerServiceListener.notifyAllStatus(telematicSettingRequest);
    }

    /**
     * @brief Method to test notifyStatusWithRequestRes.
     */
    @Test
    public void testnotifyStatusWithRequestRes() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        TelematicSettingRequest telematicSettingRequest = mock(TelematicSettingRequest.class);
        Field field = mIpcSiriusxmServiceManager.getClass().getDeclaredField("mIpcMangerServiceListener");
        field.setAccessible(true);
        IipcMangerServiceListener ipcMangerServiceListener = (IipcMangerServiceListener) field.get(mIpcSiriusxmServiceManager);
        ipcMangerServiceListener.notifyStatusWithRequestRes(1,1,3);
    }

    /**
     * @brief Method to test onServiceConnected.
     */
    @Test
    public void testonServiceConnected() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        IipcManagerTelematicRequestInterface ipcTelematicRequest = mock(IipcManagerTelematicRequestInterface.class);
        Field field = mIpcSiriusxmServiceManager.getClass().getDeclaredField("mServiceConnection");
        field.setAccessible(true);
        ServiceConnection serviceConnection = (ServiceConnection) field.get(mIpcSiriusxmServiceManager);
        Whitebox.setInternalState(mIpcSiriusxmServiceManager,"mIpcServiceCallback",ipcTelematicRequest);
        serviceConnection.onServiceConnected(mComponentName, mIBinder);
    }

    /**
     * @brief Method to test onServiceDisconnected.
     */
    @Test
    public void testOnServiceDisconnected() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        IipcManagerTelematicRequestInterface ipcTelematicRequest = mock(IipcManagerTelematicRequestInterface.class);
        Field field = mIpcSiriusxmServiceManager.getClass().getDeclaredField("mServiceConnection");
        field.setAccessible(true);
        ServiceConnection serviceConnection = (ServiceConnection) field.get(mIpcSiriusxmServiceManager);
        Whitebox.setInternalState(mIpcSiriusxmServiceManager,"mIpcServiceCallback",ipcTelematicRequest);
        serviceConnection.onServiceDisconnected(mComponentName);
    }

    /**
     * @brief Method to test isSystemStateNotIdle.
     */
    @Test
    public void testisSystemStateNotIdle() throws Exception {
         TestUtils.setMethod("isSystemStateNotIdle",mIpcSiriusxmServiceManager);
         Whitebox.invokeMethod(mIpcSiriusxmServiceManager,"isSystemStateNotIdle");
    }

    /**
     * @brief Method to test notifyMetaDataInformation.
     */
    @Test
    public void testNotifyMetaDataInformation() throws Exception {
        TestUtils.setMethod("notifyMetaDataInformation",mIpcSiriusxmServiceManager);
        TestUtils.setFieldValue("mIpcManager",mIpcSiriusxmServiceManager,mIpcManagerServiceInterface);
        Whitebox.invokeMethod(mIpcSiriusxmServiceManager,"notifyMetaDataInformation","");
    }

    /**
     * @brief Method to test getChannelInfo.
     */
    @Test
    public void testGetChannelInfo() throws Exception {
        TestUtils.setFieldValue("mChannelInfo",mIpcSiriusxmServiceManager,mChannelInfo);
        TestUtils.setMethod("getChannelInfo",mIpcSiriusxmServiceManager);
        Whitebox.invokeMethod(mIpcSiriusxmServiceManager,"getChannelInfo");
    }

    /**
     * @brief Method to test setCurrentStationPresetIndex.
     */
    @Test
    public void testSetCurrentStationPresetIndex() {
        mIpcSiriusxmServiceManager.setCurrentStationPresetIndex(1);
    }

    /**
     * @brief Method to test updateNotifyAudioStatus.
     */
    @Test
    public void test_updateNotifyAudioStatus() throws Exception {
        SiriusxmCommonInfo.getInstance().setVehicleModelString(Constants.VehicleModelString.PROMASTER);
        TestUtils.setMethod("updateNotifyAudioStatus",mIpcSiriusxmServiceManager);
        Whitebox.invokeMethod(mIpcSiriusxmServiceManager,"updateNotifyAudioStatus",1360,1);
    }

    /**
     * @brief Method to test updateNotifyAudioStatus else case.
     */
    @Test
    public void test_updateNotifyAudioStatus_elseif() throws Exception {
        SiriusxmCommonInfo.getInstance().setVehicleModelString(Constants.VehicleModelString.PROMASTER);
        TestUtils.setMethod("updateNotifyAudioStatus",mIpcSiriusxmServiceManager);
        Whitebox.invokeMethod(mIpcSiriusxmServiceManager,"updateNotifyAudioStatus",1360,0);
    }

    /**
     * @brief Method to test the vehicle model is DT25.
     */
    @Test
    public void test_isVehicleDT25() {
        SiriusxmCommonInfo.getInstance().setVehicleModelString(SiriusxmConstants.VehicleModelYearText.DT);
        SiriusxmCommonInfo.getInstance().setVehicleModelYear(25);
        mIpcSiriusxmServiceManager.isVehicleDT25();
    }

}