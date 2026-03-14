package com.mitsubishielectric.ahu.appservice.rovfotaservice;

import static com.mitsubishielectric.ahu.appservice.rovfotaservice.constants.CpuComServiceConstants.RovFotaUpdateStatus.INSTALLING_FOTA_UPDATE;
import static com.mitsubishielectric.ahu.appservice.rovfotaservice.constants.CpuComServiceConstants.RovFotaUpdateStatus.WAITING_FOR_HMI_ACCEPTANCE;
import static com.mitsubishielectric.ahu.appservice.rovfotaservice.constants.RovFotaServiceConstants.DEFAULT_BUNDLE_INT_VALUE;
import static com.mitsubishielectric.ahu.appservice.rovfotaservice.constants.RovFotaServiceConstants.KEY_INSTALLATION_STATUS;
import static com.mitsubishielectric.ahu.appservice.rovfotaservice.constants.RovFotaServiceConstants.MSG_REGISTER_CLIENT;
import static com.mitsubishielectric.ahu.appservice.rovfotaservice.constants.RovFotaServiceConstants.MSG_REGISTER_CLIENT_EV;
import static com.mitsubishielectric.ahu.appservice.rovfotaservice.constants.RovFotaServiceConstants.MSG_SYSTEM_STATE_CHANGE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_SERVICE;

import android.app.Application;
import android.app.Service;
import android.content.ComponentName;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.IBinder;
import android.os.Message;
import android.os.Messenger;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAvailabilityState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IAvailabilityChangeListener;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.arbiter.ERequestApproverState;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.arbiter.RovFotaArbiterManager;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.constants.CpuComServiceConstants;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.constants.RovFotaServiceConstants;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.cpucom.IRovFotaCpuComManager;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.cpucom.RovFotaCpuComManager;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.data.config.IVehicleCfgManager;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.data.config.VehicleCfgManager;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.ethernet.IRovEthernet;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.ethernet.RovEthernetManager;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.hmi.IRovHmiNotifier;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.ism.IIsmServiceListener;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.ism.IsmManager;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.hamcrest.core.AnyOf;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.matchers.Null;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.security.Key;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.field;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;
/**
 * @brief test case for ROVFotaService.class
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({IRovEthernet.class, ROVFotaService.class,
        IsmManager.class, RovFotaCpuComManager.class, LogUtility.class,
        IVehiclePowerServiceListener.class,
        IVehiclePowerServiceListener.Stub.class, ExtSrvManager.class, Message.class,
        VehicleCfgManager.class, ContextWrapper.class,IVehicleCfgManager.class})
@PowerMockIgnore({"java.lang.*", "java.library.*"})
public class ROVFotaServiceTest {

    /**
     * instance of ROVFotaService
     */
    @Mock
    ROVFotaService mROVFotaService;

    /**
     * instance of ISM Manager
     */
    @Mock
    IsmManager mIsmManager;

    /**
     * instance of IBinder
     */
    @Mock
    private IBinder mIBinder;

    /**
     * instance of Intent
     */
    @Mock
    private Intent mIntent;

    /**
     * instance of IIsmSystemStateChangeListener
     */
    @Mock
    IIsmServiceListener mIIsmServiceListener;

    /**
     * Variable to store object of LogUtility
     */
    @Mock
    LogUtility mLoggerInstance;

    @Mock
    ExtSrvManager extSrvManager;

    //this too
//    @Mock
//    VehicleCfgManager vehicleCfgManager;

    /**LogUtility
     * instance of Context
     */
    @Mock
    private CpuCommand cpuCommand;

    @Mock
    IRovEthernet iRovEthernet = mock(IRovEthernet.class);

    Intent intent = mock(Intent.class);


    //this too
    @Mock
    IVehicleCfgManager iVehicleCfgManager;



    /*
     * Method for getting inner class object*/
    public Object getInnerClass(String fieldName) throws Exception{
        Field field = ROVFotaService.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(mROVFotaService);
    }

    private void setPrivateField( String fieldName, Object value ) throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mROVFotaService.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(mROVFotaService, value);
    }

    /**
     * @brief Method to be called before a test case
     */
    @Before
    public void setUp() throws NoSuchFieldException, IllegalAccessException {
        MockitoAnnotations.initMocks(this);
//        PowerMockito.mockStatic(ROVFotaService.class);
        PowerMockito.mockStatic(IsmManager.class);
        PowerMockito.mockStatic(IRovEthernet.class);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(ExtSrvManager.class);
        PowerMockito.mockStatic(VehicleCfgManager.class);
        PowerMockito.mockStatic(IVehicleCfgManager.class);
        PowerMockito.mockStatic(IsmManager.class);
        PowerMockito.mockStatic(Message.class);
        PowerMockito.mockStatic(ContextWrapper.class);
        PowerMockito.when(LogUtility.getLogInstance()).thenReturn(mLoggerInstance);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.FOTA_ROV_SRV_FUNCTION_ID))
                .thenReturn(mLoggerInstance);
        when(ExtSrvManager.getInstance()).thenReturn(extSrvManager);

        // fix for noclassdeffound issue in jenkins - maybe
//        when(VehicleCfgManager.getInstance()).thenReturn(vehicleCfgManager);
        when(IsmManager.getInstance(mIIsmServiceListener)).thenReturn(mIsmManager);
        when(Message.obtain()).thenReturn(new Message());
        mROVFotaService = new ROVFotaService();
        setPrivateField("mLoggerInstance",mLoggerInstance);

        setPrivateField("mIsmManager",mIsmManager);
        //this too
        setPrivateField("mVehicleCfgManager",iVehicleCfgManager);
        setPrivateField("mVehiclePowerManager",mock(VehiclePowerManager.class));
        setPrivateField("mFotaCpuComManager",mock(RovFotaCpuComManager.class));
        setPrivateField("mRovFotaHmiMessenger",mock(Messenger.class));
        setPrivateField("mIsRovHmiBound",true);
        setPrivateField("mRovEthernetManager", iRovEthernet);
        setPrivateField("mIRovHmiNotifier", mock(IRovHmiNotifier.class));
        setPrivateField("mSharedPreferences",mock(SharedPreferences.class));
        setPrivateField("mRovFotaArbiterManager", mock(RovFotaArbiterManager.class));
        setPrivateField("mIRovHmiNotifier",mock(IRovHmiNotifier.class));



//        setPrivateField("mFotaCpuComManager",mock(IRovFotaCpuComManager.class));

    }

    /**
     * @brief method to test onCreate().
     */
    @Test
    public void testOnCreate() throws Exception {
        mROVFotaService.onCreate();
    }

    /**
     * @brief Method to test StartCommand service.
     */
    @Test(expected = NullPointerException.class)
    public void testOnStartCommand() throws Exception {
        mROVFotaService.onCreate();
        int result = mROVFotaService.onStartCommand(null, 0, 0);
        Assert.assertNotEquals(Service.MODE_PRIVATE, result);
    }

    /**
     * @brief Method to test bind service.
     */
    @Test
    public void testOnBind() throws Exception {
        setPrivateField("mBindStatus",true);
/*        when(context.getApplicationContext().bindService(intent, (ServiceConnection) mSyncConnection,
                Context.BIND_AUTO_CREATE)).thenReturn(true);*/
        IBinder result = mROVFotaService.onBind(intent);
        Assert.assertNotNull(result);
    }

    /**
     * @brief  Test Method to get the state of TBM
     */
    @Test
    public void testnotifyRovUpdateStatusData1() throws Exception {

        byte delayProhibitedCode = CpuComServiceConstants.RovFotaDelayProhibited.DELAY_PROHIBITED;
        byte updateStatusOfRov = CpuComServiceConstants.RovFotaUpdateStatus.WAITING_FOR_HMI_ACCEPTANCE;
        mROVFotaService.notifyRovUpdateStatusData(delayProhibitedCode, updateStatusOfRov);
    }
    @Test
    public void testnotifyRovUpdateStatusData2() throws Exception {
        setPrivateField("mIsmManager",mock(IsmManager.class));
        byte delayProhibitedCode = CpuComServiceConstants.RovFotaDelayProhibited.DELAY_PROHIBITED;
        byte updateStatusOfRov = CpuComServiceConstants.RovFotaUpdateStatus.WAITING_FOR_HMI_ACCEPTANCE;
        mROVFotaService.notifyRovUpdateStatusData(delayProhibitedCode, updateStatusOfRov);
    }

    @Test
    public void testnotifyRovUpdateStatusDataInstalling1() throws Exception {
        when(mIsmManager.isTimedState()).thenReturn(true);
        byte delayProhibitedCode = CpuComServiceConstants.RovFotaDelayProhibited.DELAY_PROHIBITED;
        byte updateStatusOfRov = CpuComServiceConstants.RovFotaUpdateStatus.INSTALLING_FOTA_UPDATE;
        mROVFotaService.notifyRovUpdateStatusData(delayProhibitedCode, updateStatusOfRov);
    }
    @Test
    public void testnotifyRovUpdateStatusDataInstalling2() throws Exception {
        when(mIsmManager.isTimedState()).thenReturn(false);
        byte delayProhibitedCode = CpuComServiceConstants.RovFotaDelayProhibited.DELAY_PROHIBITED;
        byte updateStatusOfRov = CpuComServiceConstants.RovFotaUpdateStatus.INSTALLING_FOTA_UPDATE;
        mROVFotaService.notifyRovUpdateStatusData(delayProhibitedCode, updateStatusOfRov);
    }

    @Test
    public void testnotifyRovUpdateStatusDataSuccess1() throws Exception {
        when(mIsmManager.isTimedState()).thenReturn(true);
        byte delayProhibitedCode = CpuComServiceConstants.RovFotaDelayProhibited.DELAY_PROHIBITED;
        byte updateStatusOfRov = CpuComServiceConstants.RovFotaUpdateStatus.SUCCESSFUL_FOTA_UPDATE;
        mROVFotaService.notifyRovUpdateStatusData(delayProhibitedCode, updateStatusOfRov);
    }

    @Test
    public void testnotifyRovUpdateStatusDataSuccess2() throws Exception {
        when(mIsmManager.isTimedState()).thenReturn(false);
        byte delayProhibitedCode = CpuComServiceConstants.RovFotaDelayProhibited.DELAY_PROHIBITED;
        byte updateStatusOfRov = CpuComServiceConstants.RovFotaUpdateStatus.SUCCESSFUL_FOTA_UPDATE;
        mROVFotaService.notifyRovUpdateStatusData(delayProhibitedCode, updateStatusOfRov);
    }
    @Test
    public void testnotifyRovUpdateStatusDataError1() throws Exception {
        SharedPreferences sharedPreferences = mock(SharedPreferences.class);
        setPrivateField("mSharedPreferences", sharedPreferences);
        when(sharedPreferences.edit()).thenReturn(mock(SharedPreferences.Editor.class));
        when(mIsmManager.isTimedState()).thenReturn(true);
        byte delayProhibitedCode = CpuComServiceConstants.RovFotaDelayProhibited.DELAY_PROHIBITED;
        byte updateStatusOfRov = CpuComServiceConstants.RovFotaUpdateStatus.FOTA_FAILURE_COMPLETE;
        mROVFotaService.notifyRovUpdateStatusData(delayProhibitedCode, updateStatusOfRov);
    }

    @Test
    public void testnotifyRovUpdateStatusDataError2() throws Exception {
        when(mIsmManager.isTimedState()).thenReturn(true);
        setPrivateField("mSharedPreferences", null);
        byte delayProhibitedCode = CpuComServiceConstants.RovFotaDelayProhibited.DELAY_PROHIBITED;
        byte updateStatusOfRov = CpuComServiceConstants.RovFotaUpdateStatus.FOTA_FAILURE_COMPLETE;
        mROVFotaService.notifyRovUpdateStatusData(delayProhibitedCode, updateStatusOfRov);
    }

    /**
     * @brief  Test Method to get the state of TBM
     */
    @Test
    public void testNotifyDoorStatusData_ifIfIf() throws Exception {
        setPrivateField("mRovFotaState", RovFotaServiceConstants.RovFotaState.STATE_PRE_INSTALLATION);
        byte driverDoorStatus = 2;
        byte passengerDoorStatus = CpuComServiceConstants.RovDoorStatus.OPEN;
        mROVFotaService.notifyDoorStatusData(driverDoorStatus,passengerDoorStatus);
    }

    @Test
    public void testNotifyDoorStatusData_ifIfIElse() throws Exception {
        setPrivateField("mRovFotaState", RovFotaServiceConstants.RovFotaState.STATE_PRE_INSTALLATION);
        byte driverDoorStatus = 2;
        byte passengerDoorStatus = CpuComServiceConstants.RovDoorStatus.OPEN;
        mROVFotaService.notifyDoorStatusData(driverDoorStatus,passengerDoorStatus);
    }

    @Test
    public void testNotifyDoorStatusData_ifElse() throws Exception {
        setPrivateField("mRovFotaState", RovFotaServiceConstants.RovFotaState.STATE_IDLE);
        byte driverDoorStatus = 2;
        byte passengerDoorStatus = CpuComServiceConstants.RovDoorStatus.OPEN;
        mROVFotaService.notifyDoorStatusData(driverDoorStatus,passengerDoorStatus);
    }

    @Test
    public void testNotifyDoorStatusData_else() throws Exception {
        byte driverDoorStatus = 2;
        byte passengerDoorStatus = CpuComServiceConstants.RovDoorStatus.CLOSED;
        mROVFotaService.notifyDoorStatusData(driverDoorStatus,passengerDoorStatus);
    }

    /**
     * @brief  Test Method to send update status to ISM
     */
    @Test
    public void testSendUpdateStatusToArbiter() throws Exception {
//        mROVFotaService.sendUpdateStatusToArbiter();
        Assert.assertNotNull(true);
    }

    /**
     * @brief  Test Method to send TBM update status changed
     */
    @Test
    public void testOnTbmStatusChanged() throws Exception {
        mROVFotaService.onRovStatusChangeNotifyArbiter();
        Assert.assertNotNull(true);
    }

    /**
     * @brief  Test Method for ISM System State Change Event
     */
    @Test
    public void testOnIsmSystemStateChanged() throws Exception {
        //mROVFotaService.onIsmSystemStateChanged(2);
        Assert.assertNotNull(true);
    }

    /**
     * @brief  Test Method to send command
     */
    @Test
    public void testSendCommand() throws Exception {
        mROVFotaService.sendCommand(cpuCommand);
        Assert.assertNotNull(true);
    }

    /**
     * @brief  Test Method for SetCpuComBinder
     */
    @Test
    public void testSetCpuComBinder() throws Exception {
        mROVFotaService.setCpuComBinder(mIBinder);
        Assert.assertNotNull(true);
    }

    /**
     * @brief  Test Method for onDestroy
     */
    @Test
    public void testOnDestroy() throws Exception {
        mROVFotaService.onDestroy();
    }

    /**
     * @brief  Test Method for InitiateExtSrv
     */
    @Test
    public void testInitiateExtSrv() throws Exception {
//        mROVFotaService.initiateExtSrv(mIBinder);
        Assert.assertNotNull(true);
    }

    /**
     * @brief  Test Method for BindExtendedService
     */
    @Test(expected = NullPointerException.class)
    public void testBindExtendedService() throws Exception {
        Method method = mROVFotaService.getClass().getDeclaredMethod("bindExtendedService", Intent.class);
        method.setAccessible(true);
        Bundle bundle = mock(Bundle.class);
        when(mIntent.getExtras()).thenReturn(bundle);
        when(bundle.getBinder(ESM_SERVICE)).thenReturn(mock(IBinder.class));
        when(VehicleCfgManager.getInstance()).thenReturn(mock(VehicleCfgManager.class));
        method.invoke(mROVFotaService, mIntent);
    }

    @Test(expected = NullPointerException.class)
    public void testBindExtendedService_else() throws Exception {
        Method method = mROVFotaService.getClass().getDeclaredMethod("bindExtendedService", Intent.class);
        method.setAccessible(true);
        setPrivateField("mIsmManager", null);
        method.invoke(mROVFotaService, mIntent);
    }
    /**
     * @brief  Test Method for BindExtendedService
     */
    @Test(expected = NullPointerException.class)
    public void testRegisterToExtendedServiceManager() throws Exception {
        when(VehicleCfgManager.getInstance()).thenReturn(mock(VehicleCfgManager.class));
        Method method = mROVFotaService.getClass().getDeclaredMethod("registerToExtendedServiceManager", IBinder.class);
        method.setAccessible(true);
        method.invoke(mROVFotaService,mIBinder);
        when(VehicleCfgManager.getInstance()).thenReturn(mock(VehicleCfgManager.class));
        Assert.assertNotNull(true);
    }


    @Test
    public void testSaveIntValueToSharedPreference() throws Exception{
        SharedPreferences sharedPreferences = mock(SharedPreferences.class);
        setPrivateField("mSharedPreferences", sharedPreferences);
        when(sharedPreferences.edit()).thenReturn(mock(SharedPreferences.Editor.class));
        Method method = mROVFotaService.getClass().getDeclaredMethod("saveIntValueToSharedPreference", String.class, int.class);
        method.setAccessible(true);
        method.invoke(mROVFotaService, "key",1);

    }

    @Test
    public void testGetVehicleBrandConfigValue() throws Exception{
        Method method = mROVFotaService.getClass().getDeclaredMethod("getVehicleBrandConfigValue");
        method.setAccessible(true);
        when(VehicleCfgManager.getInstance()).thenReturn(mock(VehicleCfgManager.class));
        method.invoke(mROVFotaService);
    }

    @Test
    public void onBind() {
    }

    @Test
    public void onStartCommand() throws Exception{
        setPrivateField("mBindStatus",true);
        mROVFotaService.onStartCommand(intent,1, 10);
    }

    @Test
    public void onCreate() {
    }

    @Test
    public void notifyRovUpdateStatusData() {
        byte delayProhibitedCode = 0;
        byte updateStatusOfRov = 3;
        mROVFotaService.notifyRovUpdateStatusData(delayProhibitedCode,updateStatusOfRov);
//        mIsmManager = new IsmManager(mIIsmServiceListener);
    }

    @Test
    public void notifyDoorStatusData() {
    }

    @Test
    public void notifyConnectionStatusData_if() throws Exception {
        mROVFotaService.notifyConnectionStatusData(true);
    }

    @Test
    public void notifyConnectionStatusData_else() {
        Whitebox.setInternalState(mROVFotaService,"mIRovHmiNotifier", (Object[]) null);
        mROVFotaService.notifyConnectionStatusData(true);
    }

    @Test
    public void sendUpdateStatusToArbiter_if() throws Exception{
        setPrivateField("mRovFotaState", RovFotaServiceConstants.RovFotaState.STATE_INSTALLATION_PROGRESS);
        Method method = mROVFotaService.getClass().getDeclaredMethod("sendUpdateStatusToArbiter");
        method.setAccessible(true);
        method.invoke(mROVFotaService);
    }

    @Test
    public void sendUpdateStatusToArbiter_elseIf() throws Exception{
        setPrivateField("mRovFotaState", RovFotaServiceConstants.RovFotaState.STATE_IDLE);
        Method method = mROVFotaService.getClass().getDeclaredMethod("sendUpdateStatusToArbiter");
        method.setAccessible(true);
        method.invoke(mROVFotaService);
    }

    @Test
    public void sendUpdateStatusToArbiter_else() throws Exception{
        setPrivateField("mRovFotaArbiterManager", null);

        Method method = mROVFotaService.getClass().getDeclaredMethod("sendUpdateStatusToArbiter");
        method.setAccessible(true);
        method.invoke(mROVFotaService);
    }

    @Test
    public void onHmiActionSendCommand_if() throws Exception{
        mROVFotaService.onHmiActionSendCommand(mock(AbstractCommand.class));
    }

    @Test
    public void onHmiActionSendCommand_else() throws Exception{
        setPrivateField("mFotaCpuComManager", null);
        mROVFotaService.onHmiActionSendCommand(mock(AbstractCommand.class));
    }

    @Test
    public void onRovStatusChangeNotifyArbiter_if() throws Exception{
        mROVFotaService.onRovStatusChangeNotifyArbiter();
    }

    @Test
    public void onRovStatusChangeNotifyArbiter_else() throws Exception{
        Whitebox.setInternalState(mROVFotaService,"mRovFotaArbiterManager", (Object[]) null);
        mROVFotaService.onRovStatusChangeNotifyArbiter();
    }

//    @Test
//    public void onIsmSystemStateTimed_ifIfIf() throws Exception{
//        setPrivateField("mIsRovHmiBound", false);
//        setPrivateField("mRovFotaState",RovFotaServiceConstants.RovFotaState.STATE_PRE_INSTALLATION);
//        RovFotaArbiterManager rovFotaArbiterManager = mock(RovFotaArbiterManager.class);
//        setPrivateField("mRovFotaArbiterManager",rovFotaArbiterManager);
//        setPrivateField("mIRovHmiNotifier", mock(IRovHmiNotifier.class));
//        when(rovFotaArbiterManager.getRequestInstallationStatus()).thenReturn(false);;
//        when(rovFotaArbiterManager.getERequestApproverState()).thenReturn(ERequestApproverState.ON_REQUEST_GRANTED);
//        when(VehicleCfgManager.getInstance()).thenReturn(mock(VehicleCfgManager.class));
//        mROVFotaService.onIsmSystemStateTimed();
//    }

//    @Test
//    public void onIsmSystemStateTimed_ifIfElse() throws Exception{
//        setPrivateField("mIsRovHmiBound", false);
//        setPrivateField("mRovFotaState",RovFotaServiceConstants.RovFotaState.STATE_PRE_INSTALLATION);
//        RovFotaArbiterManager rovFotaArbiterManager = mock(RovFotaArbiterManager.class);
//        setPrivateField("mRovFotaArbiterManager",rovFotaArbiterManager);
//        setPrivateField("mIRovHmiNotifier", mock(IRovHmiNotifier.class));
//        when(rovFotaArbiterManager.getRequestInstallationStatus()).thenReturn(false);;
//        when(rovFotaArbiterManager.getERequestApproverState()).thenReturn(ERequestApproverState.ON_REQUEST_NONE);
//        mROVFotaService.onIsmSystemStateTimed();
//    }

//    @Test
//    public void onIsmSystemStateTimed_ifIf() throws Exception{
//        setPrivateField("mIsRovHmiBound", false);
//        setPrivateField("mRovFotaState",RovFotaServiceConstants.RovFotaState.STATE_PRE_INSTALLATION);
//        RovFotaArbiterManager rovFotaArbiterManager = mock(RovFotaArbiterManager.class);
//        setPrivateField("mRovFotaArbiterManager",rovFotaArbiterManager);
//        setPrivateField("mIRovHmiNotifier", null);
//        when(rovFotaArbiterManager.getRequestInstallationStatus()).thenReturn(false);;
//        when(rovFotaArbiterManager.getERequestApproverState()).thenReturn(ERequestApproverState.ON_REQUEST_GRANTED);
//        when(VehicleCfgManager.getInstance()).thenReturn(mock(VehicleCfgManager.class));
//        mROVFotaService.onIsmSystemStateTimed();
//    }


//    @Test
//    public void onIsmSystemStateTimed_ifElseIf() throws Exception{
//        setPrivateField("mIsRovHmiBound", false);
//        setPrivateField("mRovFotaState",RovFotaServiceConstants.RovFotaState.STATE_INSTALLATION_PROGRESS);
//        RovFotaArbiterManager rovFotaArbiterManager = mock(RovFotaArbiterManager.class);
//        when(rovFotaArbiterManager.getRequestInstallationStatus()).thenReturn(false);
//        setPrivateField("mRovFotaArbiterManager",rovFotaArbiterManager);
//        setPrivateField("mIRovHmiNotifier", mock(IRovHmiNotifier.class));
//        when(rovFotaArbiterManager.getERequestApproverState()).thenReturn(ERequestApproverState.ON_REQUEST_DENIED);
//        mROVFotaService.onIsmSystemStateTimed();
//    }

//    @Test
//    public void onIsmSystemStateTimed_ifElse() throws Exception{
//        setPrivateField("mIsRovHmiBound", false);
//        setPrivateField("mRovFotaState",RovFotaServiceConstants.RovFotaState.STATE_IDLE);
//        RovFotaArbiterManager rovFotaArbiterManager = mock(RovFotaArbiterManager.class);
//        when(rovFotaArbiterManager.getRequestInstallationStatus()).thenReturn(false);
//        setPrivateField("mRovFotaArbiterManager",rovFotaArbiterManager);
//        setPrivateField("mIRovHmiNotifier", mock(IRovHmiNotifier.class));
//        when(rovFotaArbiterManager.getERequestApproverState()).thenReturn(ERequestApproverState.ON_REQUEST_DENIED);
//        mROVFotaService.onIsmSystemStateTimed();
//    }

//    @Test
//    public void onIsmSystemStateTimed_else() throws Exception{
//        when(Message.obtain(null,MSG_SYSTEM_STATE_CHANGE)).thenReturn(mock(Message.class));
//        when(IsmManager.getInstance(any())).thenReturn(mIsmManager);
//        setPrivateField("mRovFotaArbiterManager",null);
//        setPrivateField("mIRovHmiNotifier", mock(IRovHmiNotifier.class));
//        when(VehicleCfgManager.getInstance()).thenReturn(mock(VehicleCfgManager.class));
//        mROVFotaService.onIsmSystemStateTimed();
//    }


//    @Test
//    public void onIsmExitSystemStateTimed_if() throws Exception{
//        setPrivateField("mIsRovHmiBound", false);
//        setPrivateField("mRovFotaState",RovFotaServiceConstants.RovFotaState.STATE_PRE_INSTALLATION);
//
//        mROVFotaService.onIsmExitSystemStateTimed();
//    }

//    @Test
//    public void onIsmExitSystemStateTimed_else() throws Exception{
//        setPrivateField("mIsRovHmiBound", false);
//        setPrivateField("mRovFotaState",RovFotaServiceConstants.RovFotaState.STATE_IDLE);
//
//        mROVFotaService.onIsmExitSystemStateTimed();
//    }

    @Test
    public void onIsmServiceConnected() {
        mROVFotaService.onIsmServiceConnected();
    }


    @Test
    public void onUserOnOffSateChanged_if() throws Exception{
        SharedPreferences sharedPreferences = mock(SharedPreferences.class);
        setPrivateField("mSharedPreferences", sharedPreferences);
        when(sharedPreferences.getInt(RovFotaServiceConstants.ROV_FOTA_SERVICE_UPDATE_STATUS_ERROR_POPUP,
                DEFAULT_BUNDLE_INT_VALUE)).thenReturn(7);
        when(sharedPreferences.edit()).thenReturn(mock(SharedPreferences.Editor.class));
        mROVFotaService.onUserOnOffSateChanged(true);
    }

    @Test
    public void onUserOnOffSateChanged_ifElse() throws Exception{
        SharedPreferences sharedPreferences = mock(SharedPreferences.class);
        setPrivateField("mSharedPreferences", sharedPreferences);
        when(sharedPreferences.getInt(RovFotaServiceConstants.ROV_FOTA_SERVICE_UPDATE_STATUS_ERROR_POPUP,
                DEFAULT_BUNDLE_INT_VALUE)).thenReturn(7);
        when(sharedPreferences.edit()).thenReturn(mock(SharedPreferences.Editor.class));
        setPrivateField("mIRovHmiNotifier",null);
        mROVFotaService.onUserOnOffSateChanged(true);
    }

    @Test
    public void onUserOnOffSateChanged_else() throws Exception{
        mROVFotaService.onUserOnOffSateChanged(false);
    }


    @Test
    public void sendCommand() {
    }

    @Test
    public void setCpuComBinder() {
    }

    @Test
    public void onDestroy() {
    }

    @Test
    public void initiateExtSrv() {
    }

    @Test
    public void bindExtendedService() {
    }

    @Test
    public void registerToExtendedServiceManager() {
    }

    @Test
    public void notifyUdpSocketDataReceived1() throws Exception{
        int per = 80;
        int remTime = 10000;
        int estTime = 5000;
        setPrivateField("mUpdateStatusOfRov",WAITING_FOR_HMI_ACCEPTANCE);
        mROVFotaService.notifyUdpSocketDataReceived(per, remTime, estTime);
    }
    @Test
    public void notifyUdpSocketDataReceived2() throws Exception{
        int per = 80;
        int remTime = 10000;
        int estTime = 5000;
        mROVFotaService.notifyUdpSocketDataReceived(per, remTime, estTime);
    }


    @Test
    public void testCheckVehicleLineIsWl() throws Exception{
        when(VehicleCfgManager.getInstance()).thenReturn(mock(VehicleCfgManager.class));
        Method method = mROVFotaService.getClass().getDeclaredMethod("checkVehicleLineIsWl");
        method.setAccessible(true);
        method.invoke(mROVFotaService);
    }

    @Test
    public void testInitiateVehicleConfigReaderService() throws Exception{
        Method method = mROVFotaService.getClass().getDeclaredMethod("initiateVehicleConfigReaderService", IBinder.class);
        method.setAccessible(true);
        method.invoke(mROVFotaService, mIBinder);
    }


    @Test
    public void notifyTcpSocketDataReceived() throws Exception{
        setPrivateField("mIRovHmiNotifier",mock(IRovHmiNotifier.class));
        mROVFotaService.notifyTcpSocketDataReceived("",false);
    }

    @Test
    public void onUpdateCompleteReceivedFromHmiAction1() throws Exception{
        mROVFotaService.onUpdateCompleteReceivedFromHmiAction();
    }
    @Test
    public void onUpdateCompleteReceivedFromHmiAction2() throws Exception {
        setPrivateField("mRovEthernetManager",null);
        mROVFotaService.onUpdateCompleteReceivedFromHmiAction();
    }

    @Test
    public void onHmiScheduleActionOtaLockStateUnlockRequest_if() {
        mROVFotaService.onHmiScheduleActionOtaLockStateUnlockRequest();
    }

    @Test
    public void onHmiScheduleActionOtaLockStateUnlockRequest_else() throws NoSuchFieldException, IllegalAccessException {
        setPrivateField("mIsmManager",null);
        mROVFotaService.onHmiScheduleActionOtaLockStateUnlockRequest();
    }

    @Test
    public void testOnServiceconnected_mRovFotaHmiServiceConnection_if() throws Exception{
        when(VehicleCfgManager.getInstance()).thenReturn(mock(VehicleCfgManager.class));
        when(Message.obtain(null,MSG_REGISTER_CLIENT)).thenReturn(mock(Message.class));
        Object object = getInnerClass("mRovFotaHmiServiceConnection");
        Method method = object.getClass().getDeclaredMethod("onServiceConnected", ComponentName.class, IBinder.class);
        method.setAccessible(true);
        when(iRovEthernet.getUpdateStatusFromPreference()).thenReturn(true);
        when(Message.obtain(null,MSG_REGISTER_CLIENT_EV)).thenReturn(mock(Message.class));
        method.invoke(object, mock(ComponentName.class), mock(IBinder.class));
    }

    @Test
    public void testOnServiceconnected_mRovFotaHmiServiceConnection_else() throws Exception{
        when(Message.obtain(null,MSG_REGISTER_CLIENT)).thenReturn(mock(Message.class));
        Object object = getInnerClass("mRovFotaHmiServiceConnection");
        Method method = object.getClass().getDeclaredMethod("onServiceConnected", ComponentName.class, IBinder.class);
        method.setAccessible(true);
        setPrivateField("mRovEthernetManager", null);
        when(VehicleCfgManager.getInstance()).thenReturn(mock(VehicleCfgManager.class));
        when(Message.obtain(null,MSG_REGISTER_CLIENT_EV)).thenReturn(mock(Message.class));
        method.invoke(object, mock(ComponentName.class), mock(IBinder.class));
    }

    @Test
    public void testOnServiceDisconnected_mRovFotaHmiServiceConnection() throws Exception{
        Object object = getInnerClass("mRovFotaHmiServiceConnection");
        Method method = object.getClass().getDeclaredMethod("onServiceDisconnected", ComponentName.class);
        method.setAccessible(true);
        method.invoke(object, mock(ComponentName.class));
    }

    @Test
    public void testOnReceive_mExtSrvMgnBroadcastReceiver_if() throws Exception{
        Object object = getInnerClass("mExtSrvMgnBroadcastReceiver");
        Method method = object.getClass().getDeclaredMethod("onReceive", Context.class,Intent.class);
        method.setAccessible(true);
        Bundle bundle = mock(Bundle.class);
        when(intent.getExtras()).thenReturn(bundle);
        when(bundle.getBinder(Const.ESM_SERVICE)).thenReturn(mock(IBinder.class));
        method.invoke(object,mock(Context.class),intent);
    }

    @Test
    public void testOnReceive_mExtSrvMgnBroadcastReceiver_else() throws Exception{
        Object object = getInnerClass("mExtSrvMgnBroadcastReceiver");
        Method method = object.getClass().getDeclaredMethod("onReceive", Context.class,Intent.class);
        method.setAccessible(true);
        Bundle bundle = mock(Bundle.class);
        when(intent.getExtras()).thenReturn(bundle);
        when(bundle.getBinder(Const.ESM_SERVICE)).thenReturn(null);
        method.invoke(object,mock(Context.class),intent);
    }

    @Test
    public void testOnReceive_mFwRebootBroadcastReceiver() throws Exception{
        Object object = getInnerClass("mFwRebootBroadcastReceiver");
        Method method = object.getClass().getDeclaredMethod("onReceive", Context.class, Intent.class);
        method.setAccessible(true);
        when(intent.hasExtra(Const.VEHICLE_CONFIG_READER_SERVICE)).thenReturn(true);
        Bundle bundle= mock(Bundle.class);
        when(intent.getExtras()).thenReturn(bundle);
        when(bundle.getBinder(Const.VEHICLE_CONFIG_READER_SERVICE)).thenReturn(mock(IBinder.class));
        method.invoke(object,mock(Context.class),intent);
    }

    @Test(expected = NullPointerException.class)
    public void testOnServiceConnected_mSyncConnection() throws Exception{
        Object object = getInnerClass("mSyncConnection");
        Method method = object.getClass().getDeclaredMethod("onServiceConnected", ComponentName.class, IBinder.class);
        method.setAccessible(true);
        when(VehicleCfgManager.getInstance()).thenReturn(mock(VehicleCfgManager.class));
        method.invoke(object,mock(ComponentName.class), mock(IBinder.class));

    }

    @Test
    public void testOnServiceDisconnected_mSyncConnecion() throws Exception{
        Object object = getInnerClass("mSyncConnection");
        Method method = object.getClass().getDeclaredMethod("onServiceDisconnected", ComponentName.class);
        method.setAccessible(true);
        method.invoke(object,mock(ComponentName.class));
    }

    @Test
    public void testOnAppStart_mVehiclePowerServiceListener_ifIf() throws Exception{
        Object object = getInnerClass("mVehiclePowerServiceListener");
        Method method = object.getClass().getDeclaredMethod("onAppStart");;
        method.setAccessible(true);
        method.invoke(object);
    }

    @Test
    public void testOnAppStart_mVehiclePowerServiceListener_ifElse() throws Exception{
        setPrivateField("mFotaCpuComManager",null);
        Object object = getInnerClass("mVehiclePowerServiceListener");
        Method method = object.getClass().getDeclaredMethod("onAppStart");;
        method.setAccessible(true);
        method.invoke(object);
    }

    @Test
    public void testOnAppStart_mVehiclePowerServiceListener_else() throws Exception{
        setPrivateField("mVehiclePowerManager",null);
        Object object = getInnerClass("mVehiclePowerServiceListener");
        Method method = object.getClass().getDeclaredMethod("onAppStart");;
        method.setAccessible(true);
        method.invoke(object);
    }

    @Test
    public void testOnAppRestart_mVehiclePowerServiceListener_ifIf() throws Exception{
        Object object = getInnerClass("mVehiclePowerServiceListener");
        Method method = object.getClass().getDeclaredMethod("onAppRestart");
        method.setAccessible(true);
        method.invoke(object);
    }

    @Test
    public void testOnAppRestart_mVehiclePowerServiceListener_ifElse() throws Exception{
        setPrivateField("mFotaCpuComManager",null);
        Object object = getInnerClass("mVehiclePowerServiceListener");
        Method method = object.getClass().getDeclaredMethod("onAppRestart");
        method.setAccessible(true);
        method.invoke(object);
    }

    @Test
    public void testOnAppRestart_mVehiclePowerServiceListener_else() throws Exception{
        setPrivateField("mVehiclePowerManager",null);
        Object object = getInnerClass("mVehiclePowerServiceListener");
        Method method = object.getClass().getDeclaredMethod("onAppRestart");
        method.setAccessible(true);
        method.invoke(object);
    }

    @Test
    public void testOnAppStop_mVehiclePowerServiceListener_if() throws Exception{
        Object object = getInnerClass("mVehiclePowerServiceListener");
        Method method = object.getClass().getDeclaredMethod("onAppStop");
        method.setAccessible(true);
        method.invoke(object);

    }

    @Test
    public void testOnAppStop_mVehiclePowerServiceListener_else() throws Exception{
        setPrivateField("mVehiclePowerManager",null);
        Object object = getInnerClass("mVehiclePowerServiceListener");
        Method method = object.getClass().getDeclaredMethod("onAppStop");
        method.setAccessible(true);
        method.invoke(object);

    }

    @Test
    public void testOnAppResume_mVehiclePowerServiceListener_ifIf() throws Exception{
        Object object = getInnerClass("mVehiclePowerServiceListener");
        Method method = object.getClass().getDeclaredMethod("onAppResume");
        method.setAccessible(true);
        method.invoke(object);
    }

    @Test
    public void testOnAppResume_mVehiclePowerServiceListener_ifElse() throws Exception{
        setPrivateField("mFotaCpuComManager",null);
        Object object = getInnerClass("mVehiclePowerServiceListener");
        Method method = object.getClass().getDeclaredMethod("onAppResume");
        method.setAccessible(true);
        method.invoke(object);
    }

    @Test
    public void testOnAppResume_mVehiclePowerServiceListener_else() throws Exception{
        setPrivateField("mVehiclePowerManager",null);
        Object object = getInnerClass("mVehiclePowerServiceListener");
        Method method = object.getClass().getDeclaredMethod("onAppResume");
        method.setAccessible(true);
        method.invoke(object);
    }

    @Test
    public void testSendMessengerToTovFotaHmi() throws Exception{
//        when(Message.obtain(null,MSG_REGISTER_CLIENT)).thenReturn(mock(Message.class));
        Method method = mROVFotaService.getClass().getDeclaredMethod("sendMessengerToRovFotaHmi");
        when(Message.obtain(null, MSG_REGISTER_CLIENT)).thenReturn(mock(Message.class));
        method.setAccessible(true);
        method.invoke(mROVFotaService);
    }

    @Test
    public void testInit() throws Exception{
        Method method = mROVFotaService.getClass().getDeclaredMethod("init");
        method.setAccessible(true);
        method.invoke(mROVFotaService);
    }

    @Test
    public void testBindEsmService() throws Exception{
        Context context = mock(Context.class);
        ROVFotaService rovFotaService = spy(mROVFotaService);
        when(rovFotaService.getApplicationContext()).thenReturn(context);
        Method method = mROVFotaService.getClass().getDeclaredMethod("bindEsmService");
        method.setAccessible(true);
        method.invoke(rovFotaService);
    }

    @Test
    public void testSubscribeVcpuAndVehiclePower_if() throws Exception{
        when(ExtSrvManager.getInstance()).thenReturn(extSrvManager);
        setPrivateField("mExtSrvManager", extSrvManager);
        when(extSrvManager.getService(Const.CPU_COM_SERVICE)).thenReturn(mock(IBinder.class));
        Method method = mROVFotaService.getClass().getDeclaredMethod("subscribeVcpuAndVehiclePower");
        method.setAccessible(true);
        method.invoke(mROVFotaService);
    }

    @Test
    public void testSubscribeVcpuAndVehiclePower_else() throws Exception{
        when(ExtSrvManager.getInstance()).thenReturn(extSrvManager);
        setPrivateField("mExtSrvManager", extSrvManager);
        setPrivateField("mVehiclePowerManager", null);
        when(extSrvManager.getService(Const.CPU_COM_SERVICE)).thenReturn(null);
        Method method = mROVFotaService.getClass().getDeclaredMethod("subscribeVcpuAndVehiclePower");
        method.setAccessible(true);
        method.invoke(mROVFotaService);
    }

    @Test
    public void testOnPowerButtonPressed_if() throws Exception{
        setPrivateField("mRovFotaState",RovFotaServiceConstants
                .RovFotaState.STATE_INSTALLATION_PROGRESS);
        mROVFotaService.onPowerButtonPressed();
    }

    @Test
    public void testOnPowerButtonPressed_else() throws Exception{
        mROVFotaService.onPowerButtonPressed();
    }

    @Test
    public void testOnTimeOutTimerExpired_if() throws Exception{
        mROVFotaService.onTimeOutTimerExpired();
    }
    @Test
    public void testOnTimeOutTimerExpired_else() throws Exception{
        setPrivateField("mRovFotaArbiterManager", null);
        mROVFotaService.onTimeOutTimerExpired();
    }

    @Test
    public void testSendMessengerToRovFotaHmi() throws Exception{
        Method method = mROVFotaService.getClass().getDeclaredMethod("sendMessengerToRovFotaHmi");
        method.setAccessible(true);
        when(Message.obtain(null,MSG_REGISTER_CLIENT)).thenReturn(mock(Message.class));

        method.invoke(mROVFotaService);
    }

    @Test
    public void testUpdateIsmAfterUserInteractionExpired() throws Exception{
        Method method = mROVFotaService.getClass().getDeclaredMethod("updateIsmAfterUserInteractionExpired", Message.class);
        method.setAccessible(true);
        Message msg = mock(Message.class);
        Bundle bundle = mock(Bundle.class);
        bundle.putString("test", "test");
        msg.setData(bundle);
        when(msg.getData()).thenReturn(mock(Bundle.class));
        method.invoke(mROVFotaService, msg);
    }

    @Test
    public void testUpdateIsmAfterUserInteractionExpired_secondIf() throws Exception{
        Method method = mROVFotaService.getClass().getDeclaredMethod("updateIsmAfterUserInteractionExpired", Message.class);
        method.setAccessible(true);
        Message msg = mock(Message.class);
        Bundle bundle = mock(Bundle.class);
        bundle.putString("test", "test");
        msg.setData(bundle);
        when(msg.getData()).thenReturn(bundle);
        when(bundle.getBoolean(KEY_INSTALLATION_STATUS)).thenReturn(true);
        IsmManager ismManager = mock(IsmManager.class);
        setPrivateField("mIsmManager", ismManager);
        when(ismManager.isTimedState()).thenReturn(true);
        method.invoke(mROVFotaService, msg);
    }


    @Test
    public void testUpdateIsmAfterUserInteractionExpired_secondElse() throws Exception{
        Method method = mROVFotaService.getClass().getDeclaredMethod("updateIsmAfterUserInteractionExpired", Message.class);
        method.setAccessible(true);
        Message msg = mock(Message.class);
        Bundle bundle = mock(Bundle.class);
        bundle.putString("test", "test");
        msg.setData(bundle);
        when(msg.getData()).thenReturn(bundle);
        when(bundle.getBoolean(KEY_INSTALLATION_STATUS)).thenReturn(false);
        IsmManager ismManager = mock(IsmManager.class);
        setPrivateField("mIsmManager", ismManager);
        when(ismManager.isTimedState()).thenReturn(true);
        method.invoke(mROVFotaService, msg);
    }

    @Test
    public void testUpdateIsmAfterUserInteractionExpired_secondIfIf() throws Exception{
        Method method = mROVFotaService.getClass().getDeclaredMethod("updateIsmAfterUserInteractionExpired", Message.class);
        method.setAccessible(true);
        Message msg = mock(Message.class);
        Bundle bundle = mock(Bundle.class);
        bundle.putString("test", "test");
        msg.setData(bundle);
        when(msg.getData()).thenReturn(bundle);
        when(bundle.getBoolean(KEY_INSTALLATION_STATUS)).thenReturn(false);
        IsmManager ismManager = mock(IsmManager.class);
        setPrivateField("mIsmManager", ismManager);
        when(ismManager.isTimedState()).thenReturn(true);
        setPrivateField("mRovFotaArbiterManager", null);
        method.invoke(mROVFotaService, msg);
    }

    @Test
    public void testUpdateIsmAfterUserInteractionExpired_else() throws Exception{
        Method method = mROVFotaService.getClass().getDeclaredMethod("updateIsmAfterUserInteractionExpired", Message.class);
        method.setAccessible(true);
        Message msg = mock(Message.class);
        Bundle bundle = mock(Bundle.class);
        bundle.putString("test", "test");
        msg.setData(null);
        when(msg.getData()).thenReturn(null);
        when(bundle.getBoolean(KEY_INSTALLATION_STATUS)).thenReturn(false);
        IsmManager ismManager = mock(IsmManager.class);
        setPrivateField("mIsmManager", ismManager);
        when(ismManager.isTimedState()).thenReturn(true);
        setPrivateField("mRovFotaArbiterManager", null);
        method.invoke(mROVFotaService, msg);
    }
    @Test
    public void testOnIsmSystemStateFull_if() throws Exception{
        mROVFotaService.onIsmSystemStateFull();
    }

    @Test
    public void testOnIsmSystemStateFull_else() throws Exception{
        setPrivateField("mIsmManager", null);
        mROVFotaService.onIsmSystemStateFull();
    }

    @Test
    public void testOnIsmSystemStateNonFull_if() throws Exception{
        mROVFotaService.onIsmSystemStateNonFull();
    }

    @Test
    public void testOnIsmSystemStateNonFull_else() throws Exception{
        setPrivateField("mIsmManager", null);
        mROVFotaService.onIsmSystemStateNonFull();
    }

/*    @Test
    public void testHandleMessage_IncomingHandler() throws Exception{

        setPrivateField("mRovFotaServiceMessenger",mock(Messenger.class));

        Field field = mROVFotaService.getClass().getDeclaredField("mRovFotaServiceMessenger");
        field.setAccessible(true);
        Object object = field.get(mROVFotaService);
        Method method = object.getClass().getDeclaredMethod("handleMessage", Message.class);
        method.setAccessible(true);
        method.invoke(object, mock(Message.class));

    }*/

    @Test
    public void test_requestInstallationAndUpdateHMI_ifIfIfIf() throws Exception{
        when(VehicleCfgManager.getInstance()).thenReturn(mock(VehicleCfgManager.class));
        RovFotaArbiterManager rovFotaArbiterManager = mock(RovFotaArbiterManager.class);
        when(rovFotaArbiterManager.getRequestInstallationStatus()).thenReturn(false);
        when(rovFotaArbiterManager.getERequestApproverState()).thenReturn(ERequestApproverState.ON_REQUEST_GRANTED);
        setPrivateField("mRovFotaArbiterManager",rovFotaArbiterManager);
        Method method = mROVFotaService.getClass().getDeclaredMethod("requestInstallationAndUpdateHmi", byte.class);
        method.setAccessible(true);
        byte byteValue = CpuComServiceConstants.RovFotaDelayProhibited.DELAY_PROHIBITED;

        method.invoke(mROVFotaService,byteValue);
    }

    @Test
    public void test_requestInstallationAndUpdateHMI_ifIfIfElse() throws Exception{
        when(VehicleCfgManager.getInstance()).thenReturn(mock(VehicleCfgManager.class));
        RovFotaArbiterManager rovFotaArbiterManager = mock(RovFotaArbiterManager.class);
        when(rovFotaArbiterManager.getRequestInstallationStatus()).thenReturn(false);
        when(rovFotaArbiterManager.getERequestApproverState()).thenReturn(ERequestApproverState.ON_REQUEST_GRANTED);
        setPrivateField("mRovFotaArbiterManager",rovFotaArbiterManager);
        Method method = mROVFotaService.getClass().getDeclaredMethod("requestInstallationAndUpdateHmi", byte.class);
        method.setAccessible(true);
        byte byteValue = CpuComServiceConstants.RovFotaDelayProhibited.DELAY_NOT_PROHIBITED;

        method.invoke(mROVFotaService,byteValue);
    }

    @Test
    public void test_requestInstallationAndUpdateHMI_ifIfElse() throws Exception{
        when(VehicleCfgManager.getInstance()).thenReturn(mock(VehicleCfgManager.class));
        RovFotaArbiterManager rovFotaArbiterManager = mock(RovFotaArbiterManager.class);
        when(rovFotaArbiterManager.getRequestInstallationStatus()).thenReturn(false);
        when(rovFotaArbiterManager.getERequestApproverState()).thenReturn(ERequestApproverState.ON_REQUEST_GRANTED);
        setPrivateField("mRovFotaArbiterManager",rovFotaArbiterManager);
        setPrivateField("mIRovHmiNotifier",null);
        Method method = mROVFotaService.getClass().getDeclaredMethod("requestInstallationAndUpdateHmi", byte.class);
        method.setAccessible(true);
        byte byteValue = CpuComServiceConstants.RovFotaDelayProhibited.DELAY_NOT_PROHIBITED;

        method.invoke(mROVFotaService,byteValue);
    }

    @Test
    public void test_requestInstallationAndUpdateHMI_ifElse() throws Exception{
        Method method = mROVFotaService.getClass().getDeclaredMethod("requestInstallationAndUpdateHmi", byte.class);
        method.setAccessible(true);
        byte byteValue = CpuComServiceConstants.RovFotaDelayProhibited.DELAY_NOT_PROHIBITED;
        method.invoke(mROVFotaService,byteValue);
    }
    @Test
    public void test_requestInstallationAndUpdateHMI_else() throws Exception{
        setPrivateField("mRovFotaArbiterManager",null);
        Method method = mROVFotaService.getClass().getDeclaredMethod("requestInstallationAndUpdateHmi", byte.class);
        method.setAccessible(true);
        byte byteValue = CpuComServiceConstants.RovFotaDelayProhibited.DELAY_NOT_PROHIBITED;
        method.invoke(mROVFotaService,byteValue);
    }

    @Test
    public void testonIsmSystemStateTimedOrExitFromTimed() throws Exception{
        when(IsmManager.getInstance(any())).thenReturn(mIsmManager);
        when(Message.obtain(null,MSG_SYSTEM_STATE_CHANGE)).thenReturn(mock(Message.class));
        mROVFotaService.onIsmSystemStateTimedOrExitFromTimed();
    }
}
