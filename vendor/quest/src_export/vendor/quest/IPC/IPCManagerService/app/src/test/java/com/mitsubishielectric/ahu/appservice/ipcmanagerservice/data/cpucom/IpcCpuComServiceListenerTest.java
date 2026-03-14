package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.navigation.DuvTelematicsNavigationRequest;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.navigation.NavigationManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.navigation.TurnByTurnInfoMessage;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListenerService;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import static org.mockito.ArgumentMatchers.any;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.os.IBinder;


@RunWith(PowerMockRunner.class)
@PrepareForTest({IpcCpuComServiceListener.class, Util.class, IIpcCpuComServiceListener.class, NavigationManager.class
        , CpuCommand.class, IpcServiceCpuComManager.class, DuvTelematicsNavigationRequest.class})
public class IpcCpuComServiceListenerTest {

    IpcCpuComServiceListener ipcCpuComServiceListener;

    @Mock
    Util util;

    @Mock
    NavigationManager navigationManager;

    @Mock
    CpuCommand cpuCommand;

    @Mock
    IpcServiceCpuComManager ipcServiceCpuComManager;


    @Mock
    DuvTelematicsNavigationRequest duvTelematicsNavigationRequest;

    @Mock
    IIpcCpuComServiceListener iIpcCpuComServiceListener;

    @Mock
    IBinder mIBinder;

    byte[] dummyData = new byte[]{1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14,
            0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10};

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(Util.class);
        when(Util.getInstance()).thenReturn(util);
        PowerMockito.mockStatic(IpcServiceCpuComManager.class);
        when(IpcServiceCpuComManager.getInstance()).thenReturn(ipcServiceCpuComManager);
        PowerMockito.mockStatic(NavigationManager.class);
        when(NavigationManager.getInstance()).thenReturn(navigationManager);
        whenNew(DuvTelematicsNavigationRequest.class).withArguments(any(TurnByTurnInfoMessage.class), any(boolean.class), any(boolean.class))
                .thenReturn(duvTelematicsNavigationRequest);
        PowerMockito.when(ICpuComServiceListener.Stub.asInterface(mIBinder)).thenReturn(ipcCpuComServiceListener);

        ipcCpuComServiceListener = IpcCpuComServiceListener.getInstance();
    }


    @Test
    public void test_getInstance() throws Exception {
        Assert.assertNotNull(ipcCpuComServiceListener);
    }


    @Test
    public void test_reset() {
        ipcCpuComServiceListener.reset();
    }

    @Test
    public void test_addListener() {
        ipcCpuComServiceListener.addListener(iIpcCpuComServiceListener);
    }

    @Test
    public void test_onReceiveCmd() throws Exception {
        int[] commands = new int[]{VCpuCommands.CMD_TELEMATICS_MESSAGE,
                VCpuCommands.CMD_BH_BCM1_STATUS_NOTIFICATION,
                VCpuCommands.CMD_NAVIGATION_FUNC,
                VCpuCommands.CMD_TELEMATICS_REQUEST,
                0
        };

        for (int cmd : commands) {
            cpuCommand.cmd = cmd;
            ipcCpuComServiceListener.onReceiveCmd(cpuCommand);
            if (cmd == VCpuCommands.CMD_NAVIGATION_FUNC) {
                cpuCommand.subCmd = VCpuCommands.SUBCMD_COMFORT_ENABLE_NOTIFICATION;
                cpuCommand.data = new byte[]{1};
                ipcCpuComServiceListener.onReceiveCmd(cpuCommand);
                cpuCommand.subCmd = VCpuCommands.SUBCMD_CMD_TBT_RESPONSE;
                when(util.getVehicleModelName()).thenReturn(IpcServiceManagerConstants.VehicleModel.CHEROKEE);
                Whitebox.setInternalState(ipcCpuComServiceListener, "mUtil", util);
                ipcCpuComServiceListener.onReceiveCmd(cpuCommand);
            }

        }

    }


    @Test
    public void test_checkIpcVehicleSettingStatusNotification() throws Exception {

        when(util.getIsSendRequestAfterIgnOn()).thenReturn(true);
        when(util.getIsSendRequest2AfterIgnOn()).thenReturn(true);
        when(util.getIsSendRequest3AfterIgnOn()).thenReturn(true);
        when(util.getIsSendRequest4AfterIgnOn()).thenReturn(true);
        when(util.getVehicleModelName()).thenReturn(IpcServiceManagerConstants.VehicleModel.CHEROKEE);

        when(util.checkForValidValueForIpc2(dummyData)).thenReturn(true);
        when(util.checkForValidValue(dummyData,
                IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING_STATUS)).thenReturn(true);
        when(util.checkForValidValue(dummyData,
                IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING_STATUS_WL)).thenReturn(true);
        when(util.checkForValidValue(dummyData,
                IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING3_STATUS)).thenReturn(true);
        when(util.checkForValidValue(dummyData,
                IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING4_STATUS)).thenReturn(true);
        when(util.checkForValidValue(dummyData,
                IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING2_STATUS_WL23)).thenReturn(true);

        int[] subCommands = new int[]{
                VCpuCommands.SUBCMD_IPC_VEHICLE_SETTING_STATUS_NOTIFICATION,
                VCpuCommands.SUBCMD_IPC_VEHICLE_SETTING2_STATUS_NOTIFICATION,
                VCpuCommands.SUBCMD_IPC_VEHICLE_SETTING_STATUS_NOTIFICATION_WL,
                VCpuCommands.SUBCMD_IPC_VEHICLE_SETTING3_STATUS_NOTIFICATION,
                VCpuCommands.SUB_CMD_IPC_VEHICLE_SETTING4_STATUS_NOTIFICATION,
                VCpuCommands.SUB_CMD_IPC_VEHICLE_SETTING2_STATUS_NOTIFICATION_DT25,

        };

        Whitebox.setInternalState(ipcCpuComServiceListener, "mUtil", util);
        for (int subCmd : subCommands) {
            Whitebox.invokeMethod(ipcCpuComServiceListener, "checkIpcVehicleSettingStatusNotification",
                    VCpuCommands.CMD_TELEMATICS_REQUEST, subCmd, dummyData);

        }
    }

    @Test
    public void test_checkThematicResponse() throws Exception {
        int[] subCommands = new int[]{
                VCpuCommands.SUBCMD_CMD_TELEMATICS_MESSAGE_RES,
                VCpuCommands.SUBCMD_CMD_PHONE_DETAILS_MESSAGE_NOTIFICATION,
                VCpuCommands.SUBCMD_CMD_TELEMATIC_RESPONSE_FOR_MX
        };
        for (int subCmd : subCommands) {
            Whitebox.invokeMethod(ipcCpuComServiceListener, "checkTelematicResponse",
                    VCpuCommands.CMD_TELEMATICS_MESSAGE, subCmd, dummyData);
        }
    }

    @Test
    public void test_checkNavRepetitionStatus() throws Exception {
        String[] vehicles = new String[]{
                IpcServiceManagerConstants.VehicleModel.RENEGADE_MCA,
                IpcServiceManagerConstants.VehicleModel.DUV598
        };
        dummyData[IpcManagerConstants.IpcVehicleSettingIndex.NAVIGATION_REPETITION] = 0;
        for (String vehicle : vehicles) {
            Whitebox.setInternalState(ipcCpuComServiceListener, "mPreviousNavigationStatus", 1);
            when(util.getVehicleModelName()).thenReturn(vehicle);
            Whitebox.setInternalState(ipcCpuComServiceListener, "mUtil", util);
            Whitebox.invokeMethod(ipcCpuComServiceListener, "checkNavRepitionStatus",
                    dummyData);
        }

    }


    @Test
    public void test_checkSystemStateForClearNavigation() throws Exception {
        Whitebox.invokeMethod(ipcCpuComServiceListener, "checkSystemStateForClearNavigation",
                dummyData);
        dummyData[IpcServiceManagerConstants.SYSTEM_STATE_INDEX_POSITION] = 1;
        when(util.getVehicleModelName()).thenReturn(IpcServiceManagerConstants
                .VehicleModel.MX);
        Whitebox.setInternalState(ipcCpuComServiceListener, "mUtil", util);
        Whitebox.invokeMethod(ipcCpuComServiceListener, "checkSystemStateForClearNavigation",
                dummyData);

    }

    @Test
    public void test_checkWorkingStatus() throws Exception {
        dummyData[IpcServiceManagerConstants.SYSTEM_STATE_INDEX_POSITION] = 1;
        dummyData[IpcServiceManagerConstants.IGN_STATUS_INDEX_POSITION] = 1;
        when(util.getVehicleModelName()).thenReturn(IpcServiceManagerConstants
                .VehicleModel.RENEGADE_MCA);
        Whitebox.setInternalState(ipcCpuComServiceListener, "mUtil", util);
        Whitebox.invokeMethod(ipcCpuComServiceListener, "checkWorkingStatus",
                dummyData);

    }

    @Test
    public void test_checkBcmNotification() throws Exception {

        when(util.getVehicleModelName()).thenReturn(IpcServiceManagerConstants
                .VehicleModel.VEHICLE_RU);
        when(util.isVehicleRu()).thenReturn(false).thenReturn(true);
        when(util.isVehicleMx()).thenReturn(true);
        when(util.isVehiclePromaster()).thenReturn(true);
        Whitebox.setInternalState(ipcCpuComServiceListener, "mUtil", util);

        int[] subCommands = new int[]{
                VCpuCommands.SUBCMD_BH_BCM1_STATUS_NOTIFICATION,
                VCpuCommands.SUBCMD_IGN_STATUS_NOTIFICATION_NAVIGATION,
                VCpuCommands.SUBCMD_BH_BCM2_STATUS_NOTIFICATION
        };
        for (int subCmd : subCommands) {

            Whitebox.invokeMethod(ipcCpuComServiceListener, "checkBcmNotification",
                    VCpuCommands.CMD_BH_BCM1_STATUS_NOTIFICATION, subCmd, dummyData);
        }

    }

    @Test
    public void test_sendStartUpRequest() throws Exception {
        dummyData[IpcServiceManagerConstants.IGN_STATUS_INDEX_POSITION]
                = IpcServiceManagerConstants.OperationModeStatus.IGNITION_ON_ENGINE_ON;
        when(util.getIsIgnStatusOff()).thenReturn(true);
        Whitebox.setInternalState(ipcCpuComServiceListener, "mWorkingModeStatus", true);
        String[] vehicles = new String[]{
                IpcServiceManagerConstants.VehicleModel.TORO_MCA,
                IpcServiceManagerConstants.VehicleModel.RENEGADE_MCA,
                IpcServiceManagerConstants.VehicleModel.MX,
                IpcServiceManagerConstants.VehicleModel.PROMASTER,
                IpcServiceManagerConstants.VehicleModel.VEHICLE_DT25,
        };
        for (String vehicle : vehicles) {
            when(util.getVehicleModelName()).thenReturn(vehicle);
            Whitebox.setInternalState(ipcCpuComServiceListener, "mUtil", util);
            Whitebox.invokeMethod(ipcCpuComServiceListener, "sendStartUpRequest", dummyData);
        }

    }


    @Test
    public void test_checkTbtAndLaneGuidanceRequest() throws Exception {
        AbstractCommand cmd = mock(AbstractCommand.class);
        when(navigationManager.getTurnByTurnObject()).thenReturn(cmd).thenReturn(null).thenReturn(null);
        when(navigationManager.getLaneGuidanceRequest()).thenReturn(cmd).thenReturn(null);
        when(util.getVehicleModelName()).thenReturn(IpcServiceManagerConstants.VehicleModel.DUV598);
        Whitebox.setInternalState(ipcCpuComServiceListener, "mUtil", util);
        Whitebox.invokeMethod(ipcCpuComServiceListener, "checkTbtAndLaneGuidanceRequest");
        Whitebox.invokeMethod(ipcCpuComServiceListener, "checkTbtAndLaneGuidanceRequest");
        Whitebox.invokeMethod(ipcCpuComServiceListener, "checkTbtAndLaneGuidanceRequest");
    }


    @Test
    public void test_getRunningStatus() {
        ipcCpuComServiceListener.getRunningStatus();
    }

    @Test
    public void test_getNavigationWorkingStatusForDjD2Dt() {
        ipcCpuComServiceListener.getNavigationWorkingStatusForDjD2Dt();
    }

    @Test
    public void test_getNavigationWorkingStatusForCherokee() {
        ipcCpuComServiceListener.getNavigationWorkingStatusForCherokee();
    }

    @Test
    public void test_getSystemState() {
        ipcCpuComServiceListener.getSystemState();
    }

    @Test
    public void test_getWorkingStatusOfPhoneForCherokee() {
        ipcCpuComServiceListener.getWorkingStatusOfPhoneForCherokee();
    }

    @Test
    public void test_getWorkingModeStatus() {
        ipcCpuComServiceListener.getWorkingModeStatus();
    }

    @Test
    public void test_getComfortEnableActStatusForCherokee() {
        ipcCpuComServiceListener.getComfortEnableActStatusForCherokee();
    }


}