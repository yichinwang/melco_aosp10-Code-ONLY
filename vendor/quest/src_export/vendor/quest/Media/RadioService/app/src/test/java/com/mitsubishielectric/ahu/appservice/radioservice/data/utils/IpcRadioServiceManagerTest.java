/**
 * @file       IpcRadioServiceManagerTest.java
 * @brief      This class contains the Junit test case for IpcRadioServiceManagerTest.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Arjun M R
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data.utils;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.res.Resources;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.ArrayMap;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclic;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.FeatureSet;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IipcManagerTelematicRequestInterface;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IipcMangerServiceListener;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.Iipcmanagerserviceinterface;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManager;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.MetaDataInformation;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.MetaDataRadioAndDlsData;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DabComponentInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DabServiceInfo;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.MetaInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.util.reflection.FieldSetter;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

/**
 * @brief Junit Test class for IpcRadioServiceManager.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({SysInterfaceConstant.class,RadioCommonInfo.class, LogUtility.class, LogdogCyclic.class,
        IpcRadioServiceManager.class,IpcManager.class,SettingsValueConstants.class})
@PowerMockListener(AnnotationEnabler.class)
public class IpcRadioServiceManagerTest {

    /**
     * Member variable for keeping the instance of mIpcRadioServiceManager.
     */
    private IpcRadioServiceManager mIpcRadioServiceManager;

    @Mock
    IpcManager ipcManager;

    /**
     * Member variable for keeping the instance of StationInfo.
     */
    @Mock
    private StationInfo mStationInfo;

    /**
     * Member variable for keeping the instance of DabServiceInfo.
     */
    @Mock
    private DabServiceInfo mDabServiceInfo;

    /**
     * Member variable for keeping the instance of ArrayList<MetaDataRadioAndDlsData>.
     */
    private ArrayList<MetaDataRadioAndDlsData> mRadioTextList;

    /**
     * Member variable for keeping the instance of DabComponentInfo.
     */
    @Mock
    private DabComponentInfo mDabComponentInfo;

    /**
     * Member variable for keeping the instance of IpcManager.
     */
    @Mock
    private IpcManager mIpcManager;

    /**
     * Member variable for keeping the instance of StationIdInfo.
     */
    @Mock
    private StationIdInfo mId;

    /**
     * Member variable for keeping the instance of mRadioCommonInfo.
     */
    @Mock
    private RadioCommonInfo mRadioCommonInfo;

    /**
     * Member variable for keeping the instance of MetaInfo.
     */
    @Mock
    private MetaInfo mMetaInfo;

    /**
     * Member variable for keeping the instance of MetaDataInformation.
     */
    @Mock
    private MetaDataInformation mMetaDataInformation;

    /**
     * Member variable for keeping the instance of ComponentName.
     */
    private ComponentName mComponentName;

    /**
     * Member variable for keeping the instance of IBinder.
     */
    @Mock
    private IBinder mIBinder;

    /**
     * Member variable for keeping the instance of Context.
     */
    @Mock
    private Context mContext;

    /**
     * Member variable for keeping the instance of Resources.
     */
    @Mock
    private Resources mResources;

    /**
     * Member variable for keeping the instance of ArrayMap<Integer, Integer>.
     */
    ArrayMap<Integer, Integer> mSettingsList;

    /**
     * Member variable for keeping the instance of SettingsValueConstants.
     */
    @Mock
    SettingsValueConstants mSettingsValueConstants;

    @Mock
    private IipcMangerServiceListener.Stub mIpcMangerServiceListener;

    /**
     * Variable to store object of IInfotainmentStateManagerService.
     */
    @Mock
    private Iipcmanagerserviceinterface mIipcmanagerserviceinterface;

    /**
     * Member variable for keeping the value for ServiceConnection
     */
    @Mock
    private ServiceConnection mServiceConnection;

    /**
     * Member variable to hold the instance on IipcManagerTelematicRequestInterface.
     */
    @Mock
    private IipcManagerTelematicRequestInterface mIpcServiceCallback ;


    /**
     * Member variable for keeping the instance of ESystemState.
     */
    ESystemState eSystemState;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * @brief Method which initialize mocks
     */
    @Before
    public void setup() throws Exception {
        mLogUtility = mock(LogUtility.class);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID))
                .thenReturn(mLogUtility);
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(IpcManager.class);
        when(IpcManager.getInstance()).thenReturn(mIpcManager);
        PowerMockito.mockStatic(RadioCommonInfo.class);
        when(RadioCommonInfo.getInstance()).thenReturn(mRadioCommonInfo);
        PowerMockito.mockStatic(SettingsValueConstants.class);
        when(SettingsValueConstants.getInstance()).thenReturn(mSettingsValueConstants);

        when(mMetaInfo.getStationInfo()).thenReturn(mStationInfo);
        when(mRadioCommonInfo.getContext()).thenReturn(mContext);
        when(mContext.getResources()).thenReturn(mResources);
        when(mStationInfo.getGenreName()).thenReturn("");
        mIpcRadioServiceManager = IpcRadioServiceManager.getInstance();
        mIpcMangerServiceListener = Whitebox.getInternalState(mIpcRadioServiceManager, "mIpcMangerServiceListener");
        mServiceConnection = Whitebox.getInternalState(mIpcRadioServiceManager, "mServiceConnection");
        Whitebox.setInternalState(mIpcRadioServiceManager, "mIpcServiceCallback", mIpcServiceCallback);

    }

    /**
     * @brief Method to test registerIpcService
     */
    @Test
    public void test_registerIpcService(){
        mIpcRadioServiceManager = IpcRadioServiceManager.getInstance();
        mIpcRadioServiceManager.registerIpcService(mContext);
    }

    /**
     * @brief Method to test sIpcRadioServiceManager is null
     */
    @Test
    public void test_registerIpcService_null() throws NoSuchFieldException {
        mIpcRadioServiceManager = IpcRadioServiceManager.getInstance();
        Field stepExprField = mIpcRadioServiceManager.getClass().getDeclaredField("sIpcRadioServiceManager");
        FieldSetter.setField(mIpcRadioServiceManager, stepExprField, mIpcRadioServiceManager);
        mIpcRadioServiceManager.registerIpcService(mContext);
    }

    @Test
    public void  test_notifyStatus() {
        try {
            mIpcMangerServiceListener.notifyStatus(1,1);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void  test_notifyAllStatus() {
        try {
            mIpcMangerServiceListener.notifyAllStatus(null);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void  test_notifyStatusWithRequestRes() {
        try {
            mIpcMangerServiceListener.notifyStatusWithRequestRes(1,1,1);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    @Test (expected = NullPointerException.class)
    public void test_serviceConnected() {
        IBinder mock = mock(IBinder.class);
        when(Iipcmanagerserviceinterface.Stub.asInterface(mock))
                .thenReturn(mIipcmanagerserviceinterface);
        mServiceConnection.onServiceConnected(mock(ComponentName.class), mock);
    }

    @Test
    public void test_serviceDisconnected() {
        mServiceConnection.onServiceDisconnected(mock(ComponentName.class));
    }

    /**
     * @brief Method to test registerIpcService
     */
    @Test
    public void test_registerIpcServiceSuccess()throws RemoteException, NoSuchFieldException,
            IllegalAccessException {
        ServiceConnection mServiceConnection = mock(ServiceConnection.class);;
        Field field = null;
        field = mIpcRadioServiceManager.getClass().getDeclaredField("mServiceConnection");
        field.setAccessible(true);
        mServiceConnection = (ServiceConnection) field.get(mIpcRadioServiceManager);
        Intent lcMock = mock(Intent.class);
        try {
            whenNew(Intent.class).withArguments(RadioConstants.IPC_SERVICE_PACKAGE_NAME).thenReturn(lcMock);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        when(mContext.bindService(lcMock, mServiceConnection, Context.BIND_AUTO_CREATE)).thenReturn(true);
        mIpcRadioServiceManager.registerIpcService(mContext);
    }

    /**
     * @brief Method to test registerIpcService
     */
    @Test
    public void test_registerIpcServiceFailed()throws RemoteException, NoSuchFieldException,
            IllegalAccessException {
        ServiceConnection mServiceConnection = mock(ServiceConnection.class);;
        Field field = null;
        field = mIpcRadioServiceManager.getClass().getDeclaredField("mServiceConnection");
        field.setAccessible(true);
        mServiceConnection = (ServiceConnection) field.get(mIpcRadioServiceManager);
        Intent lcMock = mock(Intent.class);
        try {
            whenNew(Intent.class).withArguments(RadioConstants.IPC_SERVICE_PACKAGE_NAME).thenReturn(lcMock);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        when(mContext.bindService(lcMock, mServiceConnection, Context.BIND_AUTO_CREATE)).thenReturn(false);
        mIpcRadioServiceManager.registerIpcService(mContext);
    }

    /**
     * @brief Method to test notifyStationInfoStatus
     */
    @Test
    public void test_notifyStationInfoStatus(){
        mIpcRadioServiceManager.notifyStationInfoStatus(mStationInfo,false);
    }


    /**
     * @brief Method to test notifyMetaInfoStatus
     */
    @Test
    public void test_notifyMetaInfoStatusFM_NOT_Toro_MCA() {
        double expectedFrequency = 0.0;
        String expectedStationName = "testStationName";
        Field field = null;
        try {

        field = mIpcRadioServiceManager.getClass().getDeclaredField("mServiceConnection");
        field.setAccessible(true);

        } catch (NoSuchFieldException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }

        when(mStationInfo.getBandMode()).thenReturn(RadioConstants.Band.BAND_FM);

        try {
        Field stepExprField = mIpcRadioServiceManager.getClass().getDeclaredField("mMetaInfo");
        FieldSetter.setField(mIpcRadioServiceManager, stepExprField, mMetaInfo);
        Field stepExprFieldInfo = mIpcRadioServiceManager.getClass().getDeclaredField("mStationInfo");
        FieldSetter.setField(mIpcRadioServiceManager, stepExprFieldInfo, mStationInfo);

        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }

        PowerMockito.mockStatic(RadioCommonInfo.class);
        when(RadioCommonInfo.getInstance()).thenReturn(mRadioCommonInfo);

        when((mStationInfo.getFrequency() / RadioConstants.FM_FREQUENCY_DIVISION)).thenReturn((int) expectedFrequency);
        when(mMetaInfo.getStationInfo()).thenReturn(mStationInfo);
        when(mMetaInfo.getStationInfo().getBandMode()).thenReturn(1003);
        when(mStationInfo.getId()).thenReturn(mId);
        when(mId.getPhysicalid()).thenReturn(1003L);
        when(mRadioCommonInfo.getInstance().getVehicleModelString()).thenReturn("Compass");
        when(mRadioCommonInfo.getInstance().isGen3BaseModel(new String[]{"Compass"})).thenReturn(false);
        when(mRadioCommonInfo.getInstance().getAudioRepetition()).thenReturn(1);
        mIpcRadioServiceManager.notifyMetaInfoStatus(mMetaInfo);
    }

    /**
     * @brief Method to test notifyMetaInfoStatus
     */
    @Test
    public void test_notifyMetaInfoStatusFM_NOT_Toro_MCA_notifyAudioStatustoIpc_else_case(){
        double expectedFrequency = 0.0;
        String expectedStationName = "testStationName";
        Field field = null;
        try {
            field = mIpcRadioServiceManager.getClass().getDeclaredField("mServiceConnection");
            field.setAccessible(true);

        } catch (NoSuchFieldException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        when(mStationInfo.getBandMode()).thenReturn(RadioConstants.Band.BAND_FM);

        try {
            Field stepExprField = mIpcRadioServiceManager.getClass().getDeclaredField("mMetaInfo");
            FieldSetter.setField(mIpcRadioServiceManager, stepExprField, mMetaInfo);
            Field stepExprFieldInfo = mIpcRadioServiceManager.getClass().getDeclaredField("mStationInfo");
            FieldSetter.setField(mIpcRadioServiceManager, stepExprFieldInfo, mStationInfo);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }

        PowerMockito.mockStatic(RadioCommonInfo.class);
        when(RadioCommonInfo.getInstance()).thenReturn(mRadioCommonInfo);

        when((mStationInfo.getFrequency() / RadioConstants.FM_FREQUENCY_DIVISION)).thenReturn((int) expectedFrequency);
        when(mMetaInfo.getStationInfo()).thenReturn(mStationInfo);
        when(mMetaInfo.getStationInfo().getBandMode()).thenReturn(1003);
        when(RadioCommonInfo.getInstance().getVehicleModelString()).thenReturn("");
        when(RadioCommonInfo.getInstance().isGen3BaseModel(new String[]{"DT"})).thenReturn(true);
        when(RadioCommonInfo.getInstance().getAudioRepetition()).thenReturn(0);
        mIpcRadioServiceManager.notifyMetaInfoStatus(mMetaInfo);
    }

    /**
     * @brief Method to test notifyMetaInfoStatus
     */
    @Test
    public void test_notifyAudioStatus() throws Exception {
        PowerMockito.mockStatic(IpcManager.class);
        whenNew(MetaDataInformation.class).withNoArguments().thenReturn(mMetaDataInformation);
        Field stepExprField = mIpcRadioServiceManager.getClass().getDeclaredField("mVehicleModel");
        FieldSetter.setField(mIpcRadioServiceManager, stepExprField, "500BEV");
        Field stepExprField1 = mIpcRadioServiceManager.getClass().getDeclaredField("mStationInfo");
        FieldSetter.setField(mIpcRadioServiceManager, stepExprField1, mStationInfo);
        when(mSettingsValueConstants.getSettings()).thenReturn(mSettingsList);
        when(IpcManager.getInstance()).thenReturn(mIpcManager);

        //Method to get private class coverage
        Method method=mIpcRadioServiceManager.getClass()
                .getDeclaredMethod("notifyAudioStatus", int.class,String.class,String.class,String.class);
        method.setAccessible(true);
        method.invoke(mIpcRadioServiceManager, 1,"","","");
    }

    /**
     * @brief Method to test notifyMetaInfoStatus
     */
    @Test
    public void test_notifyMetaInfoStatus_else_case() throws NoSuchFieldException {
        double expectedFrequency = 0.0;
        String expectedStationName = "testStationName";
        Field field = null;
        try {
            field = mIpcRadioServiceManager.getClass().getDeclaredField("mServiceConnection");
            field.setAccessible(true);

        } catch (NoSuchFieldException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        when(mStationInfo.getBandMode()).thenReturn(RadioConstants.Band.BAND_FM);

        try {
            Field stepExprField = mIpcRadioServiceManager.getClass().getDeclaredField("mMetaInfo");
            FieldSetter.setField(mIpcRadioServiceManager, stepExprField, mMetaInfo);
            Field stepExprFieldInfo = mIpcRadioServiceManager.getClass().getDeclaredField("mStationInfo");
            FieldSetter.setField(mIpcRadioServiceManager, stepExprFieldInfo, mStationInfo);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }

        PowerMockito.mockStatic(RadioCommonInfo.class);
        when(RadioCommonInfo.getInstance()).thenReturn(mRadioCommonInfo);

        when((mStationInfo.getFrequency() / RadioConstants.FM_FREQUENCY_DIVISION)).thenReturn((int) expectedFrequency);
        when(mMetaInfo.getStationInfo()).thenReturn(mStationInfo);
        when(RadioCommonInfo.getInstance().getSeekProgress()).thenReturn(true);
        when(RadioCommonInfo.getInstance().getFastSeekProgress()).thenReturn(true);
        Field stepExprField = mIpcRadioServiceManager.getClass().getDeclaredField("mMetaInfo");
        FieldSetter.setField(mIpcRadioServiceManager, stepExprField, null);
        mIpcRadioServiceManager.notifyMetaInfoStatus(null);

    }

    /**
     * @brief Method to test notifyMetaInfoStatus DAB
     */
    @Test
    public void test_notifyMetaInfoStatusFM_DAB_Toro_MCA(){
        ServiceConnection mServiceConnection=null;
        double expectedFrequency = 0.0;
        String expectedStationName = "testStationName";
        Field field = null;
        try {
            field = mIpcRadioServiceManager.getClass().getDeclaredField("mServiceConnection");
            field.setAccessible(true);
        } catch (NoSuchFieldException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        when(mStationInfo.getBandMode()).thenReturn(RadioConstants.Band.BAND_FM);

        try {
            Field stepExprField = mIpcRadioServiceManager.getClass().getDeclaredField("mMetaInfo");
            FieldSetter.setField(mIpcRadioServiceManager, stepExprField, mMetaInfo);
            Field stepExprFieldInfo = mIpcRadioServiceManager.getClass().getDeclaredField("mStationInfo");
            FieldSetter.setField(mIpcRadioServiceManager, stepExprFieldInfo, mStationInfo);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }

        PowerMockito.mockStatic(RadioCommonInfo.class);
        when(RadioCommonInfo.getInstance()).thenReturn(mRadioCommonInfo);

        when((mStationInfo.getFrequency() / RadioConstants.FM_FREQUENCY_DIVISION)).thenReturn((int) expectedFrequency);
        when(mMetaInfo.getStationInfo()).thenReturn(mStationInfo);
        when(mMetaInfo.getStationInfo().getBandMode()).thenReturn(1003);
        when(RadioCommonInfo.getInstance().getVehicleModelString()).thenReturn("Toro MCA");
        mIpcRadioServiceManager.notifyMetaInfoStatus(mMetaInfo);
    }

    /**
     * @brief Method to test notifyMetaInfoStatus AM
     */
    @Test
    public void test_notifyMetaInfoStatus_AM(){
        double expectedFrequency = 0.0;
        String expectedStationName = "testStationName";
        Field field = null;
        try {
            field = mIpcRadioServiceManager.getClass().getDeclaredField("mServiceConnection");
            field.setAccessible(true);

        } catch (NoSuchFieldException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        when(mStationInfo.getBandMode()).thenReturn(RadioConstants.Band.BAND_FM);

        try {
            Field stepExprField = mIpcRadioServiceManager.getClass().getDeclaredField("mMetaInfo");
            FieldSetter.setField(mIpcRadioServiceManager, stepExprField, mMetaInfo);
            Field stepExprFieldInfo = mIpcRadioServiceManager.getClass().getDeclaredField("mStationInfo");
            FieldSetter.setField(mIpcRadioServiceManager, stepExprFieldInfo, mStationInfo);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }

        PowerMockito.mockStatic(RadioCommonInfo.class);
        when(RadioCommonInfo.getInstance()).thenReturn(mRadioCommonInfo);

        when((mStationInfo.getFrequency() / RadioConstants.FM_FREQUENCY_DIVISION)).thenReturn((int) expectedFrequency);
        when(mMetaInfo.getStationInfo()).thenReturn(mStationInfo);
        when(mMetaInfo.getStationInfo().getBandMode()).thenReturn(0);
        when(RadioCommonInfo.getInstance().getVehicleModelString()).thenReturn("");
        when(RadioCommonInfo.getInstance().isGen3BaseModel(new String[]{"DT"})).thenReturn(true);
        when(RadioCommonInfo.getInstance().getAudioRepetition()).thenReturn(0);
        mIpcRadioServiceManager.notifyMetaInfoStatus(mMetaInfo);
    }

    /**
     * @brief Method to test notifyMetaInfoStatus FM
     */
    @Test 
    public void test_notifyMetaInfoStatus_FM(){


        when(mMetaInfo.getStationInfo()).thenReturn(mStationInfo);
        when(mMetaInfo.getStationInfo().getBandMode()).thenReturn(0);
        when(RadioCommonInfo.getInstance().getVehicleModelString()).thenReturn("");
        when(RadioCommonInfo.getInstance().isGen3BaseModel(new String[]{"DT"})).thenReturn(true);
        when(RadioCommonInfo.getInstance().getAudioRepetition()).thenReturn(0);
        mIpcRadioServiceManager.notifyMetaInfoStatus(mMetaInfo);
    }

    /**
     * @brief Method to test test_notifyMetaDataInformation
     */
    @Test
    public void test_notifyMetaDataInformation(){



        when(mMetaInfo.getStationInfo()).thenReturn(mStationInfo);
        when(mMetaInfo.getStationInfo().getBandMode()).thenReturn(0);
        when(RadioCommonInfo.getInstance().getVehicleModelString()).thenReturn("");
        when(RadioCommonInfo.getInstance().isGen3BaseModel(new String[]{"DT"})).thenReturn(true);
        when(RadioCommonInfo.getInstance().getAudioRepetition()).thenReturn(0);
        when(IpcManager.getInstance()).thenReturn(ipcManager);
        mIpcRadioServiceManager.notifyMetaDataInformation(2,
                "", "", "", 1);
    }

    /**
     * @brief Method to test test_notifyMetaDataInformation_else
     */
    @Test
    public void test_notifyMetaDataInformation_else(){



        when(IpcManager.getInstance()).thenReturn(ipcManager);
        when(mMetaInfo.getStationInfo()).thenReturn(mStationInfo);
        when(mMetaInfo.getStationInfo().getBandMode()).thenReturn(0);
        when(RadioCommonInfo.getInstance().getVehicleModelString()).thenReturn("");
        when(RadioCommonInfo.getInstance().isGen3BaseModel(new String[]{"RU"})).thenReturn(true);
        when(RadioCommonInfo.getInstance().getAudioRepetition()).thenReturn(0);
        mIpcRadioServiceManager.notifyMetaDataInformation(1,"","","",1);
    }


    /**
     * @brief Method to test test_getArtistName getArtist
     */
    @Test
    public void test_getArtistName_getArtist() throws InvocationTargetException, IllegalAccessException, NoSuchMethodException {

        when(mMetaInfo.getArtist()).thenReturn("");
        Method method = mIpcRadioServiceManager.getClass()
                .getDeclaredMethod("getArtistName");
        method.setAccessible(true);
        method.invoke(mIpcRadioServiceManager);
    }

    /**
     * @brief Method to test getArtistName getComposer
     */
    @Test
    public void test_getArtistName_getComposer() throws InvocationTargetException, IllegalAccessException, NoSuchMethodException {

        when(mMetaInfo.getComposer()).thenReturn("");
        Method method=mIpcRadioServiceManager.getClass()
                .getDeclaredMethod("getArtistName");
        method.setAccessible(true);
        method.invoke(mIpcRadioServiceManager);
    }

    /**
     * @brief Method to test getArtistName getConductor
     */
    @Test
    public void test_getArtistName_getConductor() throws InvocationTargetException, IllegalAccessException, NoSuchMethodException {

        when(mMetaInfo.getConductor()).thenReturn("");
        Method method=mIpcRadioServiceManager.getClass()
                .getDeclaredMethod("getArtistName");
        method.setAccessible(true);
        method.invoke(mIpcRadioServiceManager);
    }

    /**
     * @brief Method to test getArtistName getComment
     */
    @Test
    public void test_getArtistName_getComment() throws InvocationTargetException, IllegalAccessException, NoSuchMethodException {

        when(mMetaInfo.getComment()).thenReturn("");
        Method method=mIpcRadioServiceManager.getClass()
                .getDeclaredMethod("getArtistName");
        method.setAccessible(true);
        method.invoke(mIpcRadioServiceManager);
    }

    /**
     * @brief Method to test getArtistName getComment
     */
    @Test
    public void test_getArtistName_else_case() throws InvocationTargetException, IllegalAccessException, NoSuchMethodException {
        Method method=mIpcRadioServiceManager.getClass()
                .getDeclaredMethod("getArtistName");
        method.setAccessible(true);
        method.invoke(mIpcRadioServiceManager);
    }

    /**
     * @brief Method to test getArtistName metaInfo null
     */
    @Test
    public void test_getArtistName_metaInfo_null() throws InvocationTargetException, IllegalAccessException, NoSuchMethodException, NoSuchFieldException {

        Field stepExprField = mIpcRadioServiceManager.getClass().getDeclaredField("mMetaInfo");
        FieldSetter.setField(mIpcRadioServiceManager, stepExprField, null);

        Method method=mIpcRadioServiceManager.getClass()
                .getDeclaredMethod("getArtistName");
        method.setAccessible(true);
        method.invoke(mIpcRadioServiceManager);
    }

    /**
     * @brief Method to test getStationName
     */
    @Test
    public void test_getStationName() throws NoSuchFieldException, NoSuchMethodException, InvocationTargetException, IllegalAccessException {

        Method method=mIpcRadioServiceManager.getClass()
                .getDeclaredMethod("getStationName",String.class,String.class,String.class);
        method.setAccessible(true);
        method.invoke(mIpcRadioServiceManager,"","","");
    }


    /**
     * @brief Method to test getSongName getTitle
     */
    @Test
    public void test_getSongName_getTitle() throws NoSuchFieldException, NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        when(mMetaInfo.getTitle()).thenReturn("");

        Method method=mIpcRadioServiceManager.getClass()
                .getDeclaredMethod("getSongName");
        method.setAccessible(true);
        method.invoke(mIpcRadioServiceManager);
    }

    /**
     * @brief Method to test getSongName getComposition
     */
    @Test
    public void test_getSongName_getComposition() throws NoSuchFieldException, NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        when(mMetaInfo.getComposition()).thenReturn("");

        Method method=mIpcRadioServiceManager.getClass()
                .getDeclaredMethod("getSongName");
        method.setAccessible(true);
        method.invoke(mIpcRadioServiceManager);
    }

    /**
     * @brief Method to test getSongName getMovement
     */
    @Test
    public void test_getSongName_getMovement() throws NoSuchFieldException, NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        when(mMetaInfo.getMovement()).thenReturn("");

        Method method=mIpcRadioServiceManager.getClass()
                .getDeclaredMethod("getSongName");
        method.setAccessible(true);
        method.invoke(mIpcRadioServiceManager);
    }

    /**
     * @brief Method to test getSongName_else case
     */
    @Test
    public void test_getSongName_else() throws NoSuchFieldException, NoSuchMethodException, InvocationTargetException, IllegalAccessException {

        Method method=mIpcRadioServiceManager.getClass()
                .getDeclaredMethod("getSongName");
        method.setAccessible(true);
        method.invoke(mIpcRadioServiceManager);
    }

    /**
     * @brief Method to test getSongName mMetaInfo null
     */
    @Test
    public void test_getSongName_MetaInfo_null() throws NoSuchFieldException, NoSuchMethodException, InvocationTargetException, IllegalAccessException {

        Field stepExprField = mIpcRadioServiceManager.getClass().getDeclaredField("mMetaInfo");
        FieldSetter.setField(mIpcRadioServiceManager, stepExprField, null);

        Method method=mIpcRadioServiceManager.getClass()
                .getDeclaredMethod("getSongName");
        method.setAccessible(true);
        method.invoke(mIpcRadioServiceManager);
    }

    /**
     * @brief Method to test notifyAudioStatusDirectly
     */
    @Test
    public void test_notifyAudioStatusDirectly() throws NoSuchFieldException, NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        Method method=mIpcRadioServiceManager.getClass()
                .getDeclaredMethod("notifyAudioStatusDirectly",int.class,String.class,String.class,String.class);
        method.setAccessible(true);
        method.invoke(mIpcRadioServiceManager,1,"","","");
    }

    /**
     * @brief Method to test notifyAudioStatusDirectly infoCode 2
     */
    @Test
    public void test_notifyAudioStatusDirectly_infoCode_2() throws NoSuchFieldException, NoSuchMethodException, InvocationTargetException, IllegalAccessException {

        Method method=mIpcRadioServiceManager.getClass()
                .getDeclaredMethod("notifyAudioStatusDirectly",int.class,String.class,String.class,String.class);
        method.setAccessible(true);
        method.invoke(mIpcRadioServiceManager,2,"","","");
    }

    /**
     * @brief Method to test notifyAudioStatusDirectly mIpcManager null
     */
    @Test
    public void test_notifyAudioStatusDirectly_mIpcManager_null() throws NoSuchFieldException, NoSuchMethodException, InvocationTargetException, IllegalAccessException {

        Field stepExprField = mIpcRadioServiceManager.getClass().getDeclaredField("mIpcManager");
        FieldSetter.setField(mIpcRadioServiceManager, stepExprField, null);

        Method method=mIpcRadioServiceManager.getClass()
                .getDeclaredMethod("notifyAudioStatusDirectly",int.class,String.class,String.class,String.class);
        method.setAccessible(true);
        method.invoke(mIpcRadioServiceManager,1,"","","");
    }

    /**
     * @brief Method to test checkStationInfo
     */
    @Test
    public void test_checkStationInfo() throws NoSuchFieldException, NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        Whitebox.setInternalState(mIpcRadioServiceManager, "mStationInfo", mStationInfo);
        when(mMetaInfo.getStationInfo()).thenReturn(mStationInfo);
        when(mMetaInfo.getStationInfo().getBandMode()).thenReturn(0);
        when(mStationInfo.getBandMode()).thenReturn(1003);
        when(mStationInfo.getId()).thenReturn(mId);
        when(mId.getPhysicalid()).thenReturn(1003L);
        when(RadioCommonInfo.getInstance().getVehicleModelString()).thenReturn("");
        mIpcRadioServiceManager.checkStationInfo(mStationInfo);
    }

    /**
     * @brief Method to test_checkStationInfo_Not_BAND_DAB
     */
    @Test
    public void test_checkStationInfo_Not_BAND_DAB() throws NoSuchFieldException, NoSuchMethodException, InvocationTargetException, IllegalAccessException {



        when(mMetaInfo.getStationInfo()).thenReturn(mStationInfo);
        when(mMetaInfo.getStationInfo().getBandMode()).thenReturn(0);
        when(mStationInfo.getBandMode()).thenReturn(1004);
        when(mStationInfo.getId()).thenReturn(mId);
        when(mId.getPhysicalid()).thenReturn(1004L);
        when(RadioCommonInfo.getInstance().getVehicleModelString()).thenReturn("");
        mIpcRadioServiceManager.checkStationInfo(mStationInfo);
    }

    /**
     * @brief Method to test_checkStationInfo Toro MCA
     */
    @Test
    public void test_checkStationInfo_Toro_MCA() throws NoSuchFieldException, NoSuchMethodException, InvocationTargetException, IllegalAccessException {



        when(mMetaInfo.getStationInfo()).thenReturn(mStationInfo);
        when(mMetaInfo.getStationInfo().getBandMode()).thenReturn(0);
        when(mStationInfo.getBandMode()).thenReturn(1004);
        when(mStationInfo.getId()).thenReturn(mId);
        when(mId.getPhysicalid()).thenReturn(1004L);
        when(RadioCommonInfo.getInstance().getVehicleModelString()).thenReturn("Toro MCA");
        mIpcRadioServiceManager.checkStationInfo(mStationInfo);
    }

    /**
     * @brief Method to test_checkMetaInfo
     */
    @Test
    public void test_checkMetaInfo() throws NoSuchFieldException, NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        Whitebox.setInternalState(mIpcRadioServiceManager, "mStationInfo", mStationInfo);
        when(mMetaInfo.getStationInfo()).thenReturn(mStationInfo);
        when(mMetaInfo.getStationInfo().getBandMode()).thenReturn(0);
        when(mStationInfo.getBandMode()).thenReturn(1003);
        when(mStationInfo.getId()).thenReturn(mId);
        when(mId.getPhysicalid()).thenReturn(1003L);
        when(RadioCommonInfo.getInstance().getVehicleModelString()).thenReturn("");
        when(mStationInfo.getDabComponentInfo()).thenReturn(mDabComponentInfo);
        when(mStationInfo.getDabServiceInfo()).thenReturn(mDabServiceInfo);
        when(mDabServiceInfo.getLabel()).thenReturn("");
        when(mDabComponentInfo.getLabel()).thenReturn("");
        when(mDabComponentInfo.getShortLabel()).thenReturn("");
        when(mRadioCommonInfo.getVehicleModelString()).thenReturn("DT");
        mIpcRadioServiceManager.checkMetaInfo(mMetaInfo);
    }

    /**
     * @brief Method to test_amAudioStatusInit
     */
    @Test
    public void test_amAudioStatusInit() throws NoSuchFieldException, NoSuchMethodException, InvocationTargetException, IllegalAccessException {



        when(mMetaInfo.getStationInfo()).thenReturn(mStationInfo);
        when(mMetaInfo.getStationInfo().getBandMode()).thenReturn(0);
        when(RadioCommonInfo.getInstance().getContext()).thenReturn(mContext);
        when(mContext.getResources()).thenReturn(mResources);
        when(mResources.getIdentifier("", RadioConstants.RESOURSE_TYPE_STRING,
                        RadioConstants.RESOURSE_PACKAGE_NAME)).thenReturn(0);
        mIpcRadioServiceManager.amAudioStatusInit("");
        mIpcRadioServiceManager.amAudioStatusInit("Toro");
        mIpcRadioServiceManager.amAudioStatusInit("250");
        mIpcRadioServiceManager.amAudioStatusInit("G.Cherokee");
    }


    /**
     * @brief Method to test_amAudioStatusInit
     */
    @Test
    public void test_amAudioStatusInit_mStationInfo_null() throws NoSuchFieldException, NoSuchMethodException, InvocationTargetException, IllegalAccessException {



        when(mMetaInfo.getStationInfo()).thenReturn(mStationInfo);
        when(mMetaInfo.getStationInfo().getBandMode()).thenReturn(0);
        when(RadioCommonInfo.getInstance().getContext()).thenReturn(mContext);
        when(mContext.getResources()).thenReturn(mResources);
        when(mResources.getIdentifier("", RadioConstants.RESOURSE_TYPE_STRING,
                        RadioConstants.RESOURSE_PACKAGE_NAME)).thenReturn(0);
        Field stepExprField = mIpcRadioServiceManager.getClass().getDeclaredField("mStationInfo");
        FieldSetter.setField(mIpcRadioServiceManager, stepExprField, null);

        mIpcRadioServiceManager.amAudioStatusInit("");

    }

    /**
     * @brief Method to test_fmAudioStatusInit
     */
    @Test
    public void test_fmAudioStatusInit() throws NoSuchFieldException, NoSuchMethodException, InvocationTargetException, IllegalAccessException {


        when(mMetaInfo.getStationInfo()).thenReturn(mStationInfo);
        when(mMetaInfo.getStationInfo().getBandMode()).thenReturn(0);
        when(RadioCommonInfo.getInstance().getContext()).thenReturn(mContext);
        when(mContext.getResources()).thenReturn(mResources);
        when(mResources.getIdentifier("", RadioConstants.RESOURSE_TYPE_STRING,
                        RadioConstants.RESOURSE_PACKAGE_NAME)).thenReturn(0);

        when(mSettingsValueConstants.getSettings()).thenReturn(mSettingsList);
        mIpcRadioServiceManager.fmAudioStatusInit("");
        mIpcRadioServiceManager.fmAudioStatusInit("Toro");
        mIpcRadioServiceManager.fmAudioStatusInit("250");
        mIpcRadioServiceManager.fmAudioStatusInit("G.Cherokee");
    }

    /**
     * @brief Method to test_fmAudioStatusInit
     */
    @Test
    public void test_fmAudioStatusInit_Switch_Tipo() throws NoSuchFieldException, NoSuchMethodException, InvocationTargetException, IllegalAccessException {



        when(mMetaInfo.getStationInfo()).thenReturn(mStationInfo);
        when(mMetaInfo.getStationInfo().getBandMode()).thenReturn(0);
        when(RadioCommonInfo.getInstance().getContext()).thenReturn(mContext);
        when(mContext.getResources()).thenReturn(mResources);
        when(mResources.getIdentifier("", RadioConstants.RESOURSE_TYPE_STRING,
                        RadioConstants.RESOURSE_PACKAGE_NAME)).thenReturn(0);
        when(mSettingsValueConstants.getSettings()).thenReturn(null);
        PowerMockito.mockStatic(SysInterfaceConstant.class);

        when(mSettingsValueConstants.getSettings()).thenReturn(mSettingsList);
        mIpcRadioServiceManager.fmAudioStatusInit("Tipo");
    }


    /**
     * @brief Method to test_fmAudioStatusInit
     */
    @Test
    public void test_fmAudioStatusInit_mStationInfo_null() throws NoSuchFieldException, NoSuchMethodException, InvocationTargetException, IllegalAccessException {


        when(mMetaInfo.getStationInfo()).thenReturn(mStationInfo);
        when(mMetaInfo.getStationInfo().getBandMode()).thenReturn(0);
        when(RadioCommonInfo.getInstance().getContext()).thenReturn(mContext);
        when(mContext.getResources()).thenReturn(mResources);
        when(mResources.getIdentifier("", RadioConstants.RESOURSE_TYPE_STRING,
                        RadioConstants.RESOURSE_PACKAGE_NAME)).thenReturn(0);
        Field stepExprField = mIpcRadioServiceManager.getClass().getDeclaredField("mStationInfo");
        FieldSetter.setField(mIpcRadioServiceManager, stepExprField, null);
        mIpcRadioServiceManager.fmAudioStatusInit("");

    }

     /**
     * @brief Method to test_setPresetCount
     */
    @Test
    public void test_setPresetCount() {

        mIpcRadioServiceManager.setPresetCount(2);

    }

     /**
     * @brief Method to test_isVehicleModelBevDucatoPromaster
     */
    @Test
    public void test_isVehicleModelBevDucatoPromaster() {

        mIpcRadioServiceManager.isVehicleModelBevDucatoPromaster();

    }

    /**
     * @brief Method to test_clearMetaInfo
     */
    @Test
    public void test_clearMetaInfo() {
        mIpcRadioServiceManager.clearMetaInfo();
    }

    /**
     * @brief Method to test_clearStationInfo
     */
    @Test
    public void test_clearStationInfo() {
        mIpcRadioServiceManager.clearStationInfo();
    }

    /**
     * @brief Method to test_addDlsInfo
     */
    @Test
    public void test_addDlsInfo() {
        mIpcRadioServiceManager.addDlsInfo(mRadioTextList, 2, "");
    }

    /**
     * @brief Method to test_getDabStationName
     */
    @Test
    public void test_getDabStationName() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        when(mStationInfo.getDabComponentInfo()).thenReturn(mDabComponentInfo);
        when(mStationInfo.getDabServiceInfo()).thenReturn(mDabServiceInfo);
        when(mDabServiceInfo.getLabel()).thenReturn("label");
        when(mDabServiceInfo.getShortLabel()).thenReturn("");
        when(mDabComponentInfo.getSCIdSType()).thenReturn(1);
        when(mDabComponentInfo.getShortLabel()).thenReturn("Component Name");
        Method method = mIpcRadioServiceManager.getClass()
                .getDeclaredMethod("getDabStationName");
        method.setAccessible(true);
        method.invoke(mIpcRadioServiceManager);


    }

    /**
     * @brief Method to test_getDabStationName component name empty
     */
    @Test
    public void test_getDabStationName_empty_component_name() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        when(mStationInfo.getDabComponentInfo()).thenReturn(mDabComponentInfo);
        when(mStationInfo.getDabServiceInfo()).thenReturn(mDabServiceInfo);
        when(mDabServiceInfo.getLabel()).thenReturn("label");
        when(mDabServiceInfo.getShortLabel()).thenReturn("");
        when(mDabComponentInfo.getSCIdSType()).thenReturn(1);
        when(mDabComponentInfo.getShortLabel()).thenReturn("");
        Method method = mIpcRadioServiceManager.getClass()
                .getDeclaredMethod("getDabStationName");
        method.setAccessible(true);
        method.invoke(mIpcRadioServiceManager);


    }

    /**
     * @brief Method to test_getDabStationName else case
     */
    @Test
    public void test_getDabStationName_else_case() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        when(mStationInfo.getDabComponentInfo()).thenReturn(mDabComponentInfo);
        when(mStationInfo.getDabServiceInfo()).thenReturn(mDabServiceInfo);
        when(mDabServiceInfo.getLabel()).thenReturn("");
        when(mDabServiceInfo.getShortLabel()).thenReturn("");
        Method method = mIpcRadioServiceManager.getClass()
                .getDeclaredMethod("getDabStationName");
        method.setAccessible(true);
        method.invoke(mIpcRadioServiceManager);


    }

    /**
     * @brief Method to test_dabAudioStatusInit
     */
    @Test
    public void test_dabAudioStatusInit() throws Exception {



        when(mMetaInfo.getStationInfo()).thenReturn(mStationInfo);
        when(mMetaInfo.getStationInfo().getBandMode()).thenReturn(0);
        when(RadioCommonInfo.getInstance().getContext()).thenReturn(mContext);
        when(mContext.getResources()).thenReturn(mResources);
        when(mSettingsValueConstants.getSettings()).thenReturn(mSettingsList);
        mIpcRadioServiceManager.fmAudioStatusInit("");
        mIpcRadioServiceManager.fmAudioStatusInit("Toro");
        mIpcRadioServiceManager.fmAudioStatusInit("250");
        mIpcRadioServiceManager.fmAudioStatusInit("G.Cherokee");


    }

    /**
     * @brief Method to test_dabAudioStatusInit Ducato
     */
    @Test
    public void test_dabAudioStatusInit_DUCATO() throws Exception {



        when(mMetaInfo.getStationInfo()).thenReturn(mStationInfo);
        when(mMetaInfo.getStationInfo().getBandMode()).thenReturn(1003);
        when(mStationInfo.getId()).thenReturn(mId);
        when(mId.getPhysicalid()).thenReturn(1003L);
        when(RadioCommonInfo.getInstance().getVehicleModelString()).thenReturn("");
        when(RadioCommonInfo.getInstance().isGen3BaseModel(new String[]{"Compass"})).thenReturn(false);
        when(RadioCommonInfo.getInstance().getAudioRepetition()).thenReturn(1);
        whenNew(MetaDataInformation.class).withNoArguments().thenReturn(mMetaDataInformation);
        when(RadioCommonInfo.getInstance().getContext()).thenReturn(mContext);
        when(mContext.getResources()).thenReturn(mResources);
        when(mResources.getIdentifier("", RadioConstants.RESOURSE_TYPE_STRING,
                RadioConstants.RESOURSE_PACKAGE_NAME)).thenReturn(0);
        mIpcRadioServiceManager.dabAudioStatusInit(Constants.VehicleModelString.DUCATO);

    }

    /**
     * @brief Method to test_dabAudioStatusInit G_Cherokke
     */
    @Test
    public void test_dabAudioStatusInit_G_Cherokke() throws Exception {


        when(mMetaInfo.getStationInfo()).thenReturn(mStationInfo);
        when(mMetaInfo.getStationInfo().getBandMode()).thenReturn(1003);
        when(mStationInfo.getId()).thenReturn(mId);
        when(mId.getPhysicalid()).thenReturn(1003L);
        when(RadioCommonInfo.getInstance().getVehicleModelString()).thenReturn("");
        when(RadioCommonInfo.getInstance().isGen3BaseModel(new String[]{"Compass"})).thenReturn(false);
        when(RadioCommonInfo.getInstance().getAudioRepetition()).thenReturn(1);
        whenNew(MetaDataInformation.class).withNoArguments().thenReturn(mMetaDataInformation);
        when(RadioCommonInfo.getInstance().getContext()).thenReturn(mContext);
        when(mContext.getResources()).thenReturn(mResources);
        when(mResources.getIdentifier("", RadioConstants.RESOURSE_TYPE_STRING,
                RadioConstants.RESOURSE_PACKAGE_NAME)).thenReturn(0);
        mIpcRadioServiceManager.dabAudioStatusInit(Constants.VehicleModelString.G_CHEROKEE);

    }



    /**
     * @brief Method to test fmAudioStatusInit for Renegade MCA car model with display type TFT_COLOR_DISPLAY.
     */
    @Test
    public void test_fmAudioStatusInitRenegadeMca() throws Exception {

        when(mRadioCommonInfo.getClusterDisplayType())
                .thenReturn(RadioConstants.ClusterDisplayType.TFT_COLOR_DISPLAY);
        when(mRadioCommonInfo.isRenegadeMca()).thenReturn(true);
        when(mStationInfo.getFrequency()).thenReturn(RadioConstants.FM_LOWER_FREQUENCY_BRAZIL);
        mIpcRadioServiceManager.fmAudioStatusInit(Constants.VehicleModelString.RENEGADE);
        String frequency = String.valueOf((double) RadioConstants.FM_LOWER_FREQUENCY_BRAZIL
                / RadioConstants.FM_FREQUENCY_DIVISION);
        Class[] classes = new Class[1];
        classes[0] = List.class;
        Method method = null;
        try {
            method = mIpcRadioServiceManager.getClass().getDeclaredMethod("notifyAudioStatus", int.class, String.class,String.class,String.class);
            method.setAccessible(true);
            method.invoke(mIpcRadioServiceManager, 0, "", "", "");
            verify(method, atLeastOnce());
        } catch (Exception e){
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }

    }

    /**
     * @brief Method to test fmAudioStatusInit for Renegade MCA car model with display type  not TFT_COLOR_DISPLAY.
     */
    @Test
    public void test_fmAudioStatusInitRenegadeMcaBase(){

        when(mRadioCommonInfo.getClusterDisplayType())
                .thenReturn(RadioConstants.ClusterDisplayType.BASE_DISPLAY);
        when(mRadioCommonInfo.isRenegadeMca()).thenReturn(true);
        when(mStationInfo.getFrequency()).thenReturn(RadioConstants.FM_LOWER_FREQUENCY_BRAZIL);
        mIpcRadioServiceManager.fmAudioStatusInit(Constants.VehicleModelString.RENEGADE);
        String frequency = String.valueOf((double) RadioConstants.FM_LOWER_FREQUENCY_BRAZIL
                / RadioConstants.FM_FREQUENCY_DIVISION);
        Class[] classes = new Class[1];
        classes[0] = List.class;
        Method method = null;
        try {
            method = IpcRadioServiceManager.class.getDeclaredMethod("notifyAudioStatus", classes);
            method.setAccessible(true);
            method.invoke(mIpcRadioServiceManager, IpcManagerConstants.MediaInfoCode.FM, frequency, null, null, false);
            verify(method, atLeastOnce());

        } catch (NoSuchMethodException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        } catch (InvocationTargetException e) {
            e.printStackTrace();
        }
    }

    /**
     * @brief Method to test notifyAudioStatus To Ipc
     */
    @Test
    public void test_notifyAudioStatusToIpc(){
        PowerMockito.mockStatic(RadioCommonInfo.class);
        when(RadioCommonInfo.getInstance()).thenReturn(mRadioCommonInfo);
        when(RadioCommonInfo.getInstance().getVehicleModelString()).thenReturn("");
        when(RadioCommonInfo.getInstance().isGen3BaseModel(new String[]{"DT"})).thenReturn(true);
        when(RadioCommonInfo.getInstance().getAudioRepetition()).thenReturn(0);
        mIpcRadioServiceManager.notifyAudioStatustoIpc();
    }

    /**
     * @brief Method to test fmAudioStatusInit for Renegade MCA car model with display type  not TFT_COLOR_DISPLAY.
     */
    @Test
    public void test_fmAudioStatusInitRenegadeMcaNonBase(){
        try {
            Field stepExprField = mIpcRadioServiceManager.getClass().getDeclaredField("mMetaInfo");
            FieldSetter.setField(mIpcRadioServiceManager, stepExprField, mMetaInfo);
            Field stepExprFieldInfo = mIpcRadioServiceManager.getClass().getDeclaredField("mStationInfo");
            FieldSetter.setField(mIpcRadioServiceManager, stepExprFieldInfo, mStationInfo);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        when(mRadioCommonInfo.getClusterDisplayType())
                .thenReturn(RadioConstants.ClusterDisplayType.HIGH_DISPLAY);
        when(mRadioCommonInfo.isRenegadeMca()).thenReturn(true);
        when(mStationInfo.getFrequency()).thenReturn(RadioConstants.FM_LOWER_FREQUENCY_BRAZIL);

        mIpcRadioServiceManager.fmAudioStatusInit(Constants.VehicleModelString.RENEGADE);
        String frequency = String.valueOf((double) RadioConstants.FM_LOWER_FREQUENCY_BRAZIL
                / RadioConstants.FM_FREQUENCY_DIVISION);
        Class[] classes = new Class[1];
        classes[0] = List.class;
        Method method = null;
        try {
            method = IpcRadioServiceManager.class.getDeclaredMethod("notifyAudioStatus", int.class,String.class,String.class,String.class);
        } catch (NoSuchMethodException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        method.setAccessible(true);
        try {
            method.invoke(mIpcRadioServiceManager, 1, "", "", "");
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        } catch (InvocationTargetException e) {
            e.printStackTrace();
        }

    }

    /**
     * @brief Method to test updateNotifyAudioStatus
     */
    @Test
    public void test_updateNotifyAudioStatus() throws NoSuchFieldException, NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        Method method = mIpcRadioServiceManager.getClass()
                .getDeclaredMethod("updateNotifyAudioStatus", int.class, int.class);
        method.setAccessible(true);
        method.invoke(mIpcRadioServiceManager, 1, 1);
        try {
            Field stepExprField = mIpcRadioServiceManager.getClass().getDeclaredField("mIpcManager");
            FieldSetter.setField(mIpcRadioServiceManager, stepExprField, mIpcManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
    }

    @Test
    public void test_updateNotifyAudioStatus1() throws Exception {
        Whitebox.invokeMethod(mIpcRadioServiceManager, "updateNotifyAudioStatus",1,1 );
    }

}

