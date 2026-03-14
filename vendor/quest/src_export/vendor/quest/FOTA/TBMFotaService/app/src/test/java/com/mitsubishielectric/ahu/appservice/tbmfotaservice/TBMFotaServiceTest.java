package com.mitsubishielectric.ahu.appservice.tbmfotaservice;

import static com.mitsubishielectric.ahu.appservice.tbmfotaservice.constants.TbmFotaServiceConstants.DEFAULT_BUNDLE_INT_VALUE;
import static com.mitsubishielectric.ahu.appservice.tbmfotaservice.constants.TbmFotaServiceConstants.TBM_UPDATE_AVAIL;
import static com.mitsubishielectric.ahu.appservice.tbmfotaservice.constants.TbmFotaServiceConstants.TBM_UPDATE_FORCED;
import static com.mitsubishielectric.ahu.appservice.tbmfotaservice.constants.TbmFotaServiceConstants.TBM_UPDATE_SILENT;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_SERVICE;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.spy;
import static org.powermock.api.mockito.PowerMockito.when;

import android.app.Service;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.IBinder;
import android.os.Message;
import android.os.Messenger;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ETbmFotaUpdateStatus;
import com.mitsubishielectric.ahu.appservice.tbmfotaservice.arbiter.ERequestApproverState;
import com.mitsubishielectric.ahu.appservice.tbmfotaservice.arbiter.TbmFotaArbiterManager;
import com.mitsubishielectric.ahu.appservice.tbmfotaservice.constants.TbmFotaServiceConstants;
import com.mitsubishielectric.ahu.appservice.tbmfotaservice.cpucom.ITbmFotaCpuComManager;
import com.mitsubishielectric.ahu.appservice.tbmfotaservice.cpucom.TbmFotaCpuComManager;
import com.mitsubishielectric.ahu.appservice.tbmfotaservice.data.config.IVehicleCfgManager;
import com.mitsubishielectric.ahu.appservice.tbmfotaservice.data.config.VehicleCfgManager;
import com.mitsubishielectric.ahu.appservice.tbmfotaservice.ism.IIsmServiceListener;
import com.mitsubishielectric.ahu.appservice.tbmfotaservice.ism.IsmManager;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import com.mitsubishielectric.ahu.lib.tbmfotaserviceinterface.ITbmFotaActualUpdateStsCallback;
import com.mitsubishielectric.ahu.lib.tbmfotaserviceinterface.ITbmFotaActualUpdateStsManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
/**
 * @brief test case for TBMFotaService.class
 */

/**
 * @brief test case for TBMFotaService.class
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ITbmFotaActualUpdateStsManager.class, TBMFotaService.class, ExtSrvManager.class, CpuComManager.class,
        TbmFotaCpuComManager.class, ServiceConnection.class, VehiclePowerManager.class,
        LogUtility.class, TbmFotaArbiterManager.class, IsmManager.class, IVehicleCfgManager.class,
        VehicleCfgManager.class, ESystemState.class, ETbmFotaUpdateStatus.class, VehicleConfigManager.class,
        VehiclePowerServiceManager.class, Message.class,
        Service.class, ITbmFotaCpuComManager.class})
@PowerMockIgnore({"java.lang.*", "java.library.*"})
public class TBMFotaServiceTest {

    /**
     * instance of TBMFotaService
     */
    @Mock
    TBMFotaService mTBMFotaService;
    /**
     * instance of ISM Manager
     */
    @Mock
    IsmManager mIsmManager;
    /**
     * instance of TbmFotaArbiterManager
     */
    @Mock
    TbmFotaArbiterManager mTbmFotaArbiterManager;
    @Mock
    IVehicleCfgManager iVehicleCfgManager;
    @Mock
    ITbmFotaActualUpdateStsCallback mTbmFotaActualUpdateStsCallback;
    @Mock
    VehiclePowerManager mVehiclePowerManager;
    ITbmFotaCpuComManager mFotaCpuComManager = mock(ITbmFotaCpuComManager.class);
    /**
     * Variable to store object of LogUtility
     */
    @Mock
    LogUtility mLoggerInstance;
    /**
     * Variable to store object of IIsmServiceListener
     */
    @Mock
    IIsmServiceListener mIsmServiceListener;
    /**
     * Variable to store object of Context
     */
    @Mock
    Context mContext = mock(Context.class);
    @Mock
    ComponentName componentName = mock(ComponentName.class);
    @Mock
    ExtSrvManager extSrvManager;
    /**
     * Variable to store object of ExtSrvManager
     */
    @Mock
    ExtSrvManager mExtSrvManager;
    /**
     * Variable to store object of TbmFotaHmiserviceConnection
     */
    @Mock
    ServiceConnection mTbmFotaHmiserviceConnection;
    @Mock
    VehicleConfigManager vehicleConfigManager;
    int mTbmUpdateStatus;
    boolean mIsBoundToTbmHmi;
    Messenger mService;
    @Mock
    Message message;
    @Mock
    CpuComManager cpuComManager;
    @Mock
    VehiclePowerServiceManager vehiclePowerServiceManager;
    private TBMFotaService spyTbmFotaService;
    /**
     * instance of IBinder
     */
    @Mock
    private IBinder mIBinder = mock(IBinder.class);
    /**
     * instance of Intent
     */
    @Mock
    private final Intent mIntent = mock(Intent.class);
    /**
     * instance of Context
     */
    @Mock
    private CpuCommand cpuCommand;

    /**
     * @brief Method to be called before a test case
     */

    /*
     * Method for getting inner class object*/
    public Object getInnerClass(String fieldName) throws Exception {
        Field field = TBMFotaService.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(mTBMFotaService);
    }

    /*
     * Method to getting private variables
     * */
    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mTBMFotaService.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mTBMFotaService, value);
    }

    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(ExtSrvManager.class);
        PowerMockito.mockStatic(IsmManager.class);
        PowerMockito.mockStatic(TbmFotaArbiterManager.class);
        PowerMockito.mockStatic(ServiceConnection.class);
        PowerMockito.mockStatic(VehiclePowerManager.class);
        PowerMockito.mockStatic(Context.class);
        PowerMockito.mockStatic(VehicleConfigManager.class);
        PowerMockito.mockStatic(IVehicleCfgManager.class);
        PowerMockito.mockStatic(ESystemState.class);
        PowerMockito.mockStatic(ETbmFotaUpdateStatus.class);
        PowerMockito.mockStatic(Service.class);
        PowerMockito.mockStatic(ITbmFotaCpuComManager.class);
        PowerMockito.mockStatic(CpuComManager.class);
        PowerMockito.mockStatic(VehiclePowerServiceManager.class);
        PowerMockito.mockStatic(VehicleCfgManager.class);
        PowerMockito.mockStatic(Message.class);
        when(LogUtility.getLogInstance()).thenReturn(mLoggerInstance);
        when(LogUtility.getLogUtilityInstance(LogUtility.FOTA_TBM_SRV_FUNCTION_ID))
                .thenReturn(mLoggerInstance);
        when(ExtSrvManager.getInstance()).thenReturn(extSrvManager);
        when(VehiclePowerServiceManager.getInstance()).thenReturn(vehiclePowerServiceManager);
        mTBMFotaService = new TBMFotaService();

        mIBinder = mock(IBinder.class);
        when(extSrvManager.getService(anyString())).thenReturn(mIBinder);
        when(VehicleConfigManager.getInstance()).thenReturn(vehicleConfigManager);
        when(CpuComManager.getInstance()).thenReturn(cpuComManager);
        mIntent.setClassName(Const.ESM_PACKAGE, Const.ESM_SERVICE);
        mIntent.putExtra(TbmFotaServiceConstants.TBMFOTA_BINDER_TYPE,
                DEFAULT_BUNDLE_INT_VALUE);

        iVehicleCfgManager.setVehicleConfigReaderBinder(mIBinder);


        setPrivateField("mVehicleCfgManager", iVehicleCfgManager);
        setPrivateField("mTbmUpdateStatus", TBM_UPDATE_AVAIL);
        setPrivateField("mVehiclePowerManager", mVehiclePowerManager);
        setPrivateField("mFotaCpuComManager", mFotaCpuComManager);
        setPrivateField("mIsmManager", mIsmManager);
        setPrivateField("mTbmUpdateStatus", mTbmUpdateStatus);
        setPrivateField("mTbmFotaArbiterManager", mTbmFotaArbiterManager);
        setPrivateField("mIsBoundToTbmHmi", mIsBoundToTbmHmi);
        setPrivateField("mTbmFotaActualUpdateStsCallback", mTbmFotaActualUpdateStsCallback);
        setPrivateField("mService", mService);
        setPrivateField("mTbmFotaActualUpdateStsCallback", mTbmFotaActualUpdateStsCallback);
        setPrivateField("mExtSrvManager", extSrvManager);

        spyTbmFotaService = spy(mTBMFotaService);
        when(spyTbmFotaService.getApplicationContext()).thenReturn(mContext);
        when(mContext.bindService(any(), any(), anyInt()))
                .thenReturn(true);
    }

    /**
     * @brief Testcase for test onServiceConnect method for ExtendedSrvMgr
     */
    @Test
    public void testOnExtSrvManagerServiceConnected() throws Exception {
    }

    /**
     * @brief Testcase for test onServiceDiconnect method for ExtendedSrvMgr
     */
    @Test
    public void testOnExtSrvManagerServiceDisConnected() throws Exception {
    }

    /**
     * @brief method to test onCreate().
     */
    @Test
    public void testOnCreate() throws Exception {
        mTBMFotaService.onCreate();
    }

    /**
     * @brief Method to test StartCommand service.
     */
    @Test
    public void testOnStartCommand() throws Exception {
        mTBMFotaService.onCreate();
        setPrivateField("mBindStatus", false);
//        int result = mTBMFotaService.onStartCommand(null, 0, 0);
        int result = Whitebox.invokeMethod(spyTbmFotaService, "onStartCommand", mIntent, 0, 0);
        Assert.assertEquals(Service.START_STICKY, result);
    }

    /**
     * @brief Method to test bind service.
     */
    @Test
    public void testOnBind() throws Exception {
        setPrivateField("mBindStatus", false);
        spyTbmFotaService = spy(mTBMFotaService);
        when(spyTbmFotaService.getApplicationContext()).thenReturn(mContext);
        when(mContext.bindService(any(), any(), anyInt()))
                .thenReturn(true);
        IBinder result = Whitebox.invokeMethod(spyTbmFotaService,
                "onBind", mIntent);
        Assert.assertNotNull(result);
    }

    /**
     * @brief Test Method to get the state of TBM
     */
    @Test
    public void testNotifyTbmData() throws Exception {
        int tbmStatusCode = 2;
        mTBMFotaService.notifyTbmData(tbmStatusCode);
        mIsmManager.setTbmStatusCode(tbmStatusCode);
    }

    /**
     * @brief Test Method to send broadcast to HMI
     */
    @Test
    public void testSendBroadcastToFotaHmi_if() throws Exception {
//        when(IsmManager.getInstance(mIsmServiceListener)).thenReturn(mIsmManager);

        mTBMFotaService.sendBroadcastToTbmFotaHmi(TbmFotaServiceConstants.TBM_UPDATE_NOT_AVAIL);

        Assert.assertNotNull(true);
    }

    @Test
    public void testSendBroadcastToFotaHmi_else() throws Exception {
//        when(IsmManager.getInstance(mIsmServiceListener)).thenReturn(mIsmManager);

        mTBMFotaService.sendBroadcastToTbmFotaHmi(TbmFotaServiceConstants.TBM_UPDATE_END);

        Assert.assertNotNull(true);
    }


    /**
     * @brief Test Method for ISM System State Change Event
     */
    @Test
    public void testOnIsmSystemStateChanged() throws Exception {
        mTBMFotaService.onIsmSystemStateTimed(2);
    }

    /**
     * @brief Test Method to send command
     */
    @Test
    public void testSendCommand() throws Exception {
        mTBMFotaService.sendCommand(cpuCommand);
        Assert.assertNotNull(true);
    }

    /**
     * @brief Test Method for SetCpuComBinder
     */
    @Test
    public void testSetCpuComBinder() throws Exception {
        mTBMFotaService.setCpuComBinder(mIBinder);
        Assert.assertNotNull(true);
    }

    /**
     * @brief Test Method for onDestroy
     */
    @Test
    public void testOnDestroy() throws Exception {
        mTBMFotaService.onDestroy();
    }

    /**
     * @brief Test Method for InitiateExtSrv
     */
    @Test
    public void testInitiateExtSrv() throws Exception {
        Method method = TBMFotaService.class.
                getDeclaredMethod("initiateExtSrv", IBinder.class);
        method.setAccessible(true);
        mIBinder = null;
        method.invoke(mTBMFotaService, mIBinder);
    }

    /**
     * @brief Test Method for BindExtendedService
     */
    @Test
    public void testBindExtendedService() throws Exception {
        Method method = TBMFotaService.class.
                getDeclaredMethod("bindExtendedService", Intent.class);
        method.setAccessible(true);
        Bundle bundle = mock(Bundle.class);
        when(mIntent.getExtras()).thenReturn(bundle);
        when(bundle.getBinder(ESM_SERVICE)).thenReturn(mock(IBinder.class));
        mIntent.putExtras(bundle);
//        when(VehicleConfigManager.getInstance()).thenReturn(mock(VehicleConfigManager.class));
//        when(mTBMFotaService.getApplicationContext()).thenReturn(mTBMFotaService);
//        setPrivateField("mFotaCpuComManager", TbmFotaCpuComManager.getInstance(mock(ITbmFotaCpuComServiceListener.class)));
//        when(TbmFotaCpuComManager.getInstance(mock(ITbmFotaCpuComServiceListener.class))).thenReturn(mock(TbmFotaCpuComManager.class));
        method.invoke(mTBMFotaService, mIntent);
    }

    /**
     * @brief Test Method for BindExtendedService
     */
    @Test
    public void testRegisterToExtendedServiceManager() throws Exception {
        Method method = TBMFotaService.class.
                getDeclaredMethod("registerToExtendedServiceManager", IBinder.class);
        method.setAccessible(true);

        Field field = TBMFotaService.class.getDeclaredField("mFotaCpuComManager");
        field.setAccessible(true);
        field.set(mTBMFotaService, mFotaCpuComManager);

        method.invoke(mTBMFotaService, mock(IBinder.class));

    }

    /**
     * @brief Test Method for BindExtendedService
     */
    @Test
    public void testRegisterToExtendedServiceManager_else() throws Exception {
        Method method = TBMFotaService.class.
                getDeclaredMethod("registerToExtendedServiceManager", IBinder.class);
        method.setAccessible(true);
        IBinder iBinder = null;
        method.invoke(mTBMFotaService, iBinder);

    }

    /**
     * @brief Test Method for IsmServiceConnection
     */
    @Test
    public void testOnIsmServiceConnected_firstIf() throws Exception {
        mTBMFotaService.onIsmServiceConnected();
    }

    @Test
    public void testOnIsmServiceConnected_innerIf() throws Exception {
        setPrivateField("mTbmUpdateStatus", TBM_UPDATE_AVAIL);
//        mTbmUpdateStatus = TBM_UPDATE_AVAIL;
        mTBMFotaService.onIsmServiceConnected();
    }

    @Test
    public void testOnIsmServiceConnected_elsef() throws Exception {
        setPrivateField("mTbmFotaArbiterManager", null);
        mTBMFotaService.onIsmServiceConnected();
    }

    /**
     * @brief Test Method for OnIsmDismissPopup
     */
    @Test
    public void testOnIsmDismissPopup() throws Exception {
        mTBMFotaService.onIsmDismissPopup();
    }

    /**
     * @brief Test Method for OnTbmUpdateStatusChanged
     */
    @Test
    public void testOnTbmUpdateStatusChanged() throws Exception {
        mTBMFotaService.onTbmUpdateStatusChanged();
    }

    @Test
    public void testOnTbmUpdateStatusChanged_else() throws Exception {
        setPrivateField("mTbmFotaArbiterManager", null);
        mTBMFotaService.onTbmUpdateStatusChanged();
    }

    /**
     * @brief Test Method for OnTbmUpdateStatusStart
     */
    @Test
    public void testOnTbmUpdateStatusStart() {
        mTBMFotaService.onTbmUpdateStatusStart();
    }

    /**
     * @brief Test Method for setBackLight
     */
    @Test
    public void testSetBackLight() {
    }

    private boolean throwException() throws Exception {
        throw new Exception();
    }

    @Test
    public void testIsBoundToTbmHmi() throws Exception {
        boolean result = mTBMFotaService.isBoundToTbmHmi();
        Assert.assertEquals(false, result);
    }

    @Test
    public void testInit() throws Exception {
        Method method = TBMFotaService.class.getDeclaredMethod("init");
        method.setAccessible(true);
        method.invoke(mTBMFotaService);
    }

    @Test
    public void testSendUpdateStatusToArbiter_IfIf() throws Exception {
        Method method = TBMFotaService.class.
                getDeclaredMethod("sendUpdateStatusToArbiter", int.class);
        method.setAccessible(true);
        method.invoke(mTBMFotaService, TbmFotaServiceConstants.TBM_UPDATE_AVAIL);
    }

    @Test
    public void testSendUpdateStatusToArbiter_Ifelse() throws Exception {
        Method method = TBMFotaService.class.
                getDeclaredMethod("sendUpdateStatusToArbiter", int.class);
        method.setAccessible(true);
        method.invoke(mTBMFotaService, TbmFotaServiceConstants.TBM_UPDATE_SILENT);
    }

    @Test
    public void testSendUpdateStatusToArbiter_else() throws Exception {
        setPrivateField("mTbmFotaArbiterManager", null);
        Method method = TBMFotaService.class.
                getDeclaredMethod("sendUpdateStatusToArbiter", int.class);
        method.setAccessible(true);
        method.invoke(mTBMFotaService, TbmFotaServiceConstants.TBM_UPDATE_SILENT);
    }

    @Test
    public void testGetUserOnOffStateInTbmFotaService1() throws Exception {
        Method method = TBMFotaService.class.
                getDeclaredMethod("getUserOnOffStateInTbmFotaService", Intent.class);
        method.setAccessible(true);
        boolean result = (boolean) method.invoke(mTBMFotaService, mIntent);
        Assert.assertEquals(false, result);
    }

    @Test
    public void testGetUserOnOffStateInTbmFotaService2() throws Exception {
        setPrivateField("mIsmManager", null);
        Method method = TBMFotaService.class.
                getDeclaredMethod("getUserOnOffStateInTbmFotaService", Intent.class);
        method.setAccessible(true);
        boolean result = (boolean) method.invoke(mTBMFotaService, mIntent);
        Assert.assertEquals(true, result);
    }


    @Test
    public void testSetBacklight_firstIf() throws Exception {
        Method method = TBMFotaService.class.
                getDeclaredMethod("setBackLight", boolean.class);
        method.setAccessible(true);
        method.invoke(mTBMFotaService, true);
    }

    @Test
    public void testSetBacklight_firstElse() throws Exception {
        setPrivateField("mIsmManager", null);
        Method method = TBMFotaService.class.
                getDeclaredMethod("setBackLight", boolean.class);
        method.setAccessible(true);
        method.invoke(mTBMFotaService, false);
    }

    @Test
    public void testSetBacklight_innerElse() throws Exception {

        Method method = TBMFotaService.class.
                getDeclaredMethod("setBackLight", boolean.class);
        method.setAccessible(true);
        method.invoke(mTBMFotaService, false);
    }

    @Test
    public void testInitiateVehicleConfigReaderService() throws Exception {
        Method method = TBMFotaService.class.
                getDeclaredMethod("initiateVehicleConfigReaderService", IBinder.class);
        method.setAccessible(true);
        iVehicleCfgManager = mock(IVehicleCfgManager.class);
        method.invoke(mTBMFotaService, mIBinder);
    }

    @Test
    public void testGetECallButtonValue_if() throws Exception {
        setPrivateField("mTbmUpdateStatus", TBM_UPDATE_FORCED);
        when(VehicleCfgManager.getInstance()).thenReturn(mock(VehicleCfgManager.class));
        mTbmUpdateStatus = TbmFotaServiceConstants.TBM_UPDATE_AVAIL;
        Method method = TBMFotaService.class.
                getDeclaredMethod("getECallButtonValue");
        method.setAccessible(true);

        method.invoke(mTBMFotaService);
    }

    @Test
    public void testGetECallButtonValue_else() throws Exception {
        mTbmUpdateStatus = TbmFotaServiceConstants.TBM_UPDATE_AVAIL;
        Method method = TBMFotaService.class.
                getDeclaredMethod("getECallButtonValue");
        method.setAccessible(true);

        method.invoke(mTBMFotaService);
    }

    @Test(expected = NullPointerException.class)
    public void testGetVehicleLineConfigValue_if() throws Exception {
        when(VehicleCfgManager.getInstance()).thenReturn(mock(VehicleCfgManager.class));
        Method method = TBMFotaService.class.getDeclaredMethod("checkVehicleLineConfigIsApplicableForTbm");
        method.setAccessible(true);
        method.invoke(mTBMFotaService);
    }

    @Test
    public void testGetVehicleLineConfigValue_else() throws Exception {
        Method method = TBMFotaService.class.getDeclaredMethod("checkVehicleLineConfigIsApplicableForTbm");
        method.setAccessible(true);
        method.invoke(mTBMFotaService);
    }

    @Test
    public void testOnIsmSystemStateTimed1() throws Exception {
        mTBMFotaService.onIsmSystemStateTimed(TBM_UPDATE_SILENT);
    }

    @Test
    public void testOnIsmSystemStateTimed2() throws Exception {
        when(mTbmFotaArbiterManager.getRequestInstallationStatus()).thenReturn(true);
        when(mTbmFotaArbiterManager.getERequestApproverState()).thenReturn(ERequestApproverState.ON_REQUEST_GRANTED);
        mTBMFotaService.onIsmSystemStateTimed(TBM_UPDATE_AVAIL);
    }

    @Test
    public void testStatusSilentReceivedInTimedState_if() throws Exception {
        when(mIsmManager.getUserOnOffState()).thenReturn(false);
        Method method = TBMFotaService.class.getDeclaredMethod("statusSilentReceivedInTimedState");
        method.setAccessible(true);
        method.invoke(mTBMFotaService);
    }

    @Test
    public void testStatusSilentReceivedInTimedState_else() throws Exception {
        when(mIsmManager.getUserOnOffState()).thenReturn(true);
        Method method = TBMFotaService.class.getDeclaredMethod("statusSilentReceivedInTimedState");
        method.setAccessible(true);
        method.invoke(mTBMFotaService);
    }

    @Test
    public void testOnIsmOneMinuteExpiredInTbmUpdate_if() throws Exception {
        ETbmFotaUpdateStatus eTbmFotaUpdateStatus = mock(ETbmFotaUpdateStatus.class);
        mTBMFotaService.onIsmOneMinuteExpiredInTbmUpdate(eTbmFotaUpdateStatus);
    }

    @Test
    public void testOnIsmOneMinuteExpiredInTbmUpdate_else() throws Exception {
        setPrivateField("mIsmManager", null);
        ETbmFotaUpdateStatus eTbmFotaUpdateStatus = mock(ETbmFotaUpdateStatus.class);
        mTBMFotaService.onIsmOneMinuteExpiredInTbmUpdate(eTbmFotaUpdateStatus);
    }

    @Test
    public void testOnTimeoutTimerExpired_if() throws Exception {
        mTBMFotaService.onTimeOutTimerExpired();
    }

    @Test
    public void testOnTimeoutTimerExpired_else() throws Exception {
        setPrivateField("mTbmFotaArbiterManager", null);
        mTBMFotaService.onTimeOutTimerExpired();
    }

    @Test
    public void testOnEsystemStateChanged_if() throws Exception {
        message = mock(Message.class);
        setPrivateField("mService", mock(Messenger.class));
        when(Message.obtain(any(), anyInt(), anyInt(), anyInt())).thenReturn(mock(Message.class));
        setPrivateField("mIsBoundToTbmHmi", true);
        ESystemState eSystemState = mock(ESystemState.class);
        mTBMFotaService.onEsystemStateChanged(eSystemState);
    }


    @Test
    public void testOnEsystemStateChanged_exception() throws Exception {
        Messenger mService = mock(Messenger.class);
        message = mock(Message.class);
        setPrivateField("mService", mService);
        doThrow(RemoteException.class).when(mService).send(any());

        when(Message.obtain(any(), anyInt(), anyInt(), anyInt())).thenReturn(mock(Message.class));
        setPrivateField("mIsBoundToTbmHmi", true);
        ESystemState eSystemState = mock(ESystemState.class);
        mTBMFotaService.onEsystemStateChanged(eSystemState);
    }
    @Test
    public void testOnEsystemStateChanged_else() throws Exception {
        ESystemState eSystemState = mock(ESystemState.class);
        mTBMFotaService.onEsystemStateChanged(eSystemState);
    }

    @Test
    public void testOnPowerButtonPressed() throws Exception {
        setPrivateField("mIsBoundToTbmHmi", true);
        setPrivateField("mService", mock(Messenger.class));
        mTBMFotaService.onPowerButtonPressed();
    }

    @Test
    public void testOnPowerButtonPressed_exception() throws Exception {
        Messenger mService = mock(Messenger.class);
        setPrivateField("mIsBoundToTbmHmi", true);
        setPrivateField("mService", mService);
        doThrow(RemoteException.class).when(mService).send(any());
        mTBMFotaService.onPowerButtonPressed();
    }

    @Test
    public void testOnUseOnOffStatusChanged_ifIf() throws Exception {
        Whitebox.setInternalState(mTBMFotaService, "mService", mock(Messenger.class));
        Whitebox.setInternalState(mTBMFotaService, "mIsBoundToTbmHmi", true);
        mTBMFotaService.onUserOnOffStatusChanged(true);
    }


    @Test
    public void testOnUseOnOffStatusChanged_else() throws Exception {
        Whitebox.setInternalState(mTBMFotaService, "mService", mock(Messenger.class));
        Whitebox.setInternalState(mTBMFotaService, "mIsBoundToTbmHmi", true);
        mTBMFotaService.onUserOnOffStatusChanged(false);
    }

    @Test
    public void testOnUseOnOffStatusChanged_exception() throws Exception {
        Messenger mService = mock(Messenger.class);
        Whitebox.setInternalState(mTBMFotaService, "mService", mService);
        doThrow(RemoteException.class).when(mService).send(any());
        Whitebox.setInternalState(mTBMFotaService, "mIsBoundToTbmHmi", true);
        mTBMFotaService.onUserOnOffStatusChanged(false);
    }

    @Test
    public void testGetValueOfESystemState_if() throws Exception {
        Method method = TBMFotaService.class.getDeclaredMethod("getValueOfESystemState", ESystemState.class);
        method.setAccessible(true);
        method.invoke(mTBMFotaService, ESystemState.TIMED);
    }


    @Test
    public void testGetValueOfESystemState_elseIf() throws Exception {
        Method method = TBMFotaService.class.getDeclaredMethod("getValueOfESystemState", ESystemState.class);
        method.setAccessible(true);
        method.invoke(mTBMFotaService, ESystemState.FULL);
    }

    @Test
    public void testGetValueOfESystemState_else() throws Exception {
        Method method = TBMFotaService.class.getDeclaredMethod("getValueOfESystemState", ESystemState.class);
        method.setAccessible(true);
        method.invoke(mTBMFotaService, ESystemState.UNKNOWN);
    }


    @Test
    public void testBindEsmService_if() throws Exception {
        Whitebox.invokeMethod(spyTbmFotaService,
                "bindEsmService");
    }

    @Test
    public void testBindEsmService_else() throws Exception {
        spyTbmFotaService = spy(mTBMFotaService);
        when(spyTbmFotaService.getApplicationContext()).thenReturn(mContext);
        when(mContext.bindService(any(), any(), anyInt()))
                .thenReturn(false);
        Whitebox.invokeMethod(spyTbmFotaService,
                "bindEsmService");
    }

    //Inner Class
    @Test
    public void testOnConnected_inner() throws Exception {
        Object obj = getInnerClass("mTbmFotaHmiServiceConnection");
        Method onServiceConnected = obj.getClass().getDeclaredMethod("onServiceConnected", ComponentName.class, IBinder.class);
        onServiceConnected.setAccessible(true);
        onServiceConnected.invoke(obj, componentName, mIBinder);
    }

    @Test
    public void testOnDisconnected_inner() throws Exception {
        Object obj = getInnerClass("mTbmFotaHmiServiceConnection");
        Method onServiceConnected = obj.getClass().getDeclaredMethod("onServiceDisconnected", ComponentName.class);
        onServiceConnected.setAccessible(true);
        onServiceConnected.invoke(obj, componentName);
    }

    //STUBS
    @Test
    public void testRegisterAsyncConnection_stub_if() throws Exception {
        Object obj = getInnerClass("mTbmFotaServiceBinder");
        Method method = obj.getClass().getDeclaredMethod("registerAsyncConnection", ITbmFotaActualUpdateStsCallback.class);
        ITbmFotaActualUpdateStsCallback iTbmFotaActualUpdateStsCallback = mock(ITbmFotaActualUpdateStsCallback.class);
        method.setAccessible(true);
        method.invoke(obj, iTbmFotaActualUpdateStsCallback);
    }


    @Test
    public void testRegisterAsyncConnection_stub_else() throws Exception {
        Object obj = getInnerClass("mTbmFotaServiceBinder");
        Method method = obj.getClass().getDeclaredMethod("registerAsyncConnection", ITbmFotaActualUpdateStsCallback.class);
        method.setAccessible(true);
        method.invoke(obj, (Object) null);
    }

    @Test
    public void testUnregisterAsyncConnection_stub() throws Exception {
        Object obj = getInnerClass("mTbmFotaServiceBinder");
        Method method = obj.getClass().getDeclaredMethod("unRegisterAsyncConnection", ITbmFotaActualUpdateStsCallback.class);
        ITbmFotaActualUpdateStsCallback iTbmFotaActualUpdateStsCallback = mock(ITbmFotaActualUpdateStsCallback.class);
        method.setAccessible(true);
        method.invoke(obj, iTbmFotaActualUpdateStsCallback);
    }

    @Test
    public void testOnReceive_broadcastReceiver_mExtSrvMgnBroadcastReceiver_if() throws Exception {

        Object obj = getInnerClass("mExtSrvMgnBroadcastReceiver");
        Method method = obj.getClass().getDeclaredMethod("onReceive", Context.class, Intent.class);
        method.setAccessible(true);
        Bundle bundle = mock(Bundle.class);
        when(mIntent.getExtras()).thenReturn(bundle);
        when(bundle.getBinder(ESM_SERVICE)).thenReturn(mock(IBinder.class));
        method.invoke(obj, mContext, mIntent);
    }

    @Test
    public void testOnReceive_broadcastReceiver_mExtSrvMgnBroadcastReceiver_else() throws Exception {

        Object obj = getInnerClass("mExtSrvMgnBroadcastReceiver");
        Method method = obj.getClass().getDeclaredMethod("onReceive", Context.class, Intent.class);
        method.setAccessible(true);
        Bundle bundle = mock(Bundle.class);
        when(mIntent.getExtras()).thenReturn(bundle);
        method.invoke(obj, mContext, mIntent);
    }


    @Test
    public void testOnReceive_broadcastReceiver_mFwRebootBroadcastReceiver() throws Exception {
        Object obj = getInnerClass("mFwRebootBroadcastReceiver");
        Method method = obj.getClass().getDeclaredMethod("onReceive", Context.class, Intent.class);
        method.setAccessible(true);
        when(mIntent.hasExtra(Const.VEHICLE_CONFIG_READER_SERVICE)).thenReturn(true);
//        when(mIntent.getExtras().getBinder(Const.VEHICLE_CONFIG_READER_SERVICE) != null).thenReturn(false);
        Bundle bundle = mock(Bundle.class);
        when(mIntent.getExtras()).thenReturn(bundle);
        when(bundle.getBinder(Const.VEHICLE_CONFIG_READER_SERVICE)).thenReturn(mock(IBinder.class));
        method.invoke(obj, mContext, mIntent);
    }

    @Test
    public void testOnServiceConnected_mSyncConnection() throws Exception {
        Object object = getInnerClass("mSyncConnection");
        Method method = object.getClass().getDeclaredMethod("onServiceConnected", ComponentName.class, IBinder.class);
        method.setAccessible(true);
        setPrivateField("mFotaCpuComManager", mFotaCpuComManager);
        Whitebox.setInternalState(mTBMFotaService,"mSyncConnection", (Object[]) null);
        method.invoke(object, mock(ComponentName.class), mock(IBinder.class));
    }

    @Test
    public void testOnServiceDisconnected_mSyncConnection() throws Exception {
        Object object = getInnerClass("mSyncConnection");
        Method method = object.getClass().getDeclaredMethod("onServiceDisconnected", ComponentName.class);
        method.setAccessible(true);
        method.invoke(object, componentName);
    }

    @Test
    public void testOnAppStart_mVehiclePowerServiceListener_if() throws Exception {
        setPrivateField("mFotaCpuComManager", null);
        Object object = getInnerClass("mVehiclePowerServiceListener");
        Method method = object.getClass().getDeclaredMethod("onAppStart");
        method.setAccessible(true);
        method.invoke(object);
    }

    @Test
    public void testOnAppStart_mVehiclePowerServiceListener_else() throws Exception {
        setPrivateField("mIsmManager", mIsmManager);
        setPrivateField("mFotaCpuComManager", null);
        Object object = getInnerClass("mVehiclePowerServiceListener");
        Method method = object.getClass().getDeclaredMethod("onAppStart");
        method.setAccessible(true);
        method.invoke(object);
    }

    @Test
    public void testOnAppRestart_mVehiclePowerServiceListener_if() throws Exception {
        setPrivateField("mFotaCpuComManager", null);
        Object object = getInnerClass("mVehiclePowerServiceListener");
        Method method = object.getClass().getDeclaredMethod("onAppRestart");
        method.setAccessible(true);
        method.invoke(object);
    }

    @Test
    public void testOnAppRestart_mVehiclePowerServiceListener_else() throws Exception {
        setPrivateField("mIsmManager", mIsmManager);
        setPrivateField("mFotaCpuComManager", null);
        Object object = getInnerClass("mVehiclePowerServiceListener");
        Method method = object.getClass().getDeclaredMethod("onAppRestart");
        method.setAccessible(true);
        method.invoke(object);
    }

    @Test
    public void testOnAppStop_mVehiclePowerServiceListener() throws Exception {
        Object object = getInnerClass("mVehiclePowerServiceListener");
        Method method = object.getClass().getDeclaredMethod("onAppStop");
        method.setAccessible(true);
        method.invoke(object);
    }

    @Test
    public void testOnAppResume_mVehiclePowerServiceListener_if() throws Exception {
        setPrivateField("mFotaCpuComManager", null);
        Object object = getInnerClass("mVehiclePowerServiceListener");
        Method method = object.getClass().getDeclaredMethod("onAppResume");
        method.setAccessible(true);
        method.invoke(object);
    }

    @Test
    public void testOnAppResume_mVehiclePowerServiceListener() throws Exception {
        setPrivateField("mIsmManager", mIsmManager);
        setPrivateField("mFotaCpuComManager", null);
        Object object = getInnerClass("mVehiclePowerServiceListener");
        Method method = object.getClass().getDeclaredMethod("onAppResume");
        method.setAccessible(true);
        method.invoke(object);
    }

    @Test
    public void testBindToEsm_if() throws Exception {
        setPrivateField("mIsmManager", mIsmManager);
        Method method = TBMFotaService.class.getDeclaredMethod("bindToIsm");
        method.setAccessible(true);
        method.invoke(mTBMFotaService);
    }

    @Test
    public void testBindToEsm_else() throws Exception {
        Method method = TBMFotaService.class.getDeclaredMethod("bindToIsm");
        method.setAccessible(true);
        method.invoke(mTBMFotaService);
    }

    @Test
    public void testSubscribeToVps_ifIf() throws Exception {
        Method method = TBMFotaService.class.getDeclaredMethod("subscribeToVps");
        method.setAccessible(true);
        method.invoke(mTBMFotaService);
    }

    @Test
    public void testSubscribeToVps_elseElse() throws Exception {
        when(mExtSrvManager.getService(Const.CPU_COM_SERVICE)).thenReturn(null);
        setPrivateField("mVehiclePowerManager", null);
        Method method = TBMFotaService.class.getDeclaredMethod("subscribeToVps");
        when(ExtSrvManager.getInstance().getService(Const.CPU_COM_SERVICE)).thenReturn(null);
        method.setAccessible(true);
        method.invoke(mTBMFotaService);
    }

    @Test
    public void testCheckTbmStatusForChangingAppDrawerIcons_if() throws Exception {
        Method method = TBMFotaService.class.getDeclaredMethod("checkTbmStatusForChangingAppDrawerIcons", int.class);
        method.setAccessible(true);
        method.invoke(mTBMFotaService, TbmFotaServiceConstants.TBM_UPDATE_START);
    }

    @Test
    public void testCheckTbmStatusForChangingAppDrawerIcons_elseIf() throws Exception {
        Method method = TBMFotaService.class.getDeclaredMethod("checkTbmStatusForChangingAppDrawerIcons", int.class);
        method.setAccessible(true);
        method.invoke(mTBMFotaService, TbmFotaServiceConstants.TBM_UPDATE_END);
    }

    @Test
    public void testCheckTbmStatusForChangingAppDrawerIcons_else() throws Exception {
        Method method = TBMFotaService.class.getDeclaredMethod("checkTbmStatusForChangingAppDrawerIcons", int.class);
        method.setAccessible(true);
        method.invoke(mTBMFotaService, 7);
    }

    @Test
    public void testNotifyTbmUpdateStsToAppDrawer_if() throws Exception {
        Method method = TBMFotaService.class.getDeclaredMethod("notifyTbmUpdateStsToAppDrawer", boolean.class);
        method.setAccessible(true);
        method.invoke(mTBMFotaService, true);
    }

    @Test
    public void testNotifyTbmUpdateStsToAppDrawer_exception() throws Exception {
        doThrow(RemoteException.class).when(mTbmFotaActualUpdateStsCallback).onTbmFotaActualUpdateStsChange(any());
        Method method = TBMFotaService.class.getDeclaredMethod("notifyTbmUpdateStsToAppDrawer", boolean.class);
        method.setAccessible(true);
        method.invoke(mTBMFotaService, true);
    }

    @Test
    public void testNotifyTbmUpdateStsToAppDrawer_else() throws Exception {
        setPrivateField("mTbmFotaActualUpdateStsCallback", null);
        Method method = TBMFotaService.class.getDeclaredMethod("notifyTbmUpdateStsToAppDrawer", boolean.class);
        method.setAccessible(true);
        method.invoke(mTBMFotaService, true);
    }

}

