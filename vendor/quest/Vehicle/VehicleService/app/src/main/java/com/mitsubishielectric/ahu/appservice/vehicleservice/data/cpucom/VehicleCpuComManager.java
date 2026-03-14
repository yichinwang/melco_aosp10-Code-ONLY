/**
 * @file VehicleCpuComManager.java
 * @brief This class interacts with CpuComService.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *     ALL RIGHTS RESERVED.
 * @author Jayadev
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.log;

import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.controller.ClimateCallProperty;
import com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.ComfortSeatServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.ComfortSeatServiceLogId;
import com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.Cswma1StatusGettingRequest;
import com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.Cswma1StatusNotification;
import com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.StatusCswmGettingRequest;
import com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.StatusCswmNotification;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.PropertyValueConstant;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.CpuComServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceLogId;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.command.BatteryResetRequestCommand;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.command.BatteryResetResponseCommand;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.command.BcmFd10StatusNotification;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.command.BhBcm1StatusGettingRequest;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.command.BhBcm1StatusNotification;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.command.BhBcm2StatusGettingRequest;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.command.BhBcm2StatusNotification;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.command.GwCI10StatNotification;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.command.GwCI10StatusGettingRequest;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.command.GwCI7StatNotification;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.command.GwCI7StatusGettingRequest;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.command.HybridPowerTrain1StatusGettingRequest;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.command.HybridPowerTrain1StatusNotification;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.command.StatusCcan3GettingRequest;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.command.StatusCcan3StatusNotification;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.command.TripStatusChangeNotification;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.command.TripStatusChangeRequest;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.featureset.FeatureSetServiceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.power.VehiclePwrManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.timeanddatecommand.OutSideRtcGetResponse;
import com.mitsubishielectric.ahu.appservice.vehicleservice.etservice.AmbTempDispStatusGettingRequest;
import com.mitsubishielectric.ahu.appservice.vehicleservice.etservice.AmbTempDispStatusNotification;
import com.mitsubishielectric.ahu.appservice.vehicleservice.etservice.BcmFd10ResponseStructure;
import com.mitsubishielectric.ahu.appservice.vehicleservice.etservice.BcmFd10StatusGettingRequest;
import com.mitsubishielectric.ahu.appservice.vehicleservice.etservice.BhBcm2ResponseStructure;
import com.mitsubishielectric.ahu.appservice.vehicleservice.etservice.constant.EtServiceConstants;

import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.Climate1StatusGettingRequest;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.Climate1StatusNotification;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.Climate2StatusGettingRequest;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.Climate2StatusNotification;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.Climate3StatusGettingRequest;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.Climate3StatusNotification;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.Climate8StatusGettingRequest;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.Climate8StatusNotification;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.ClimateBcmStatusGettingRequest;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.ClimateBcmStatusNotification;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.FtHvacIcsStatStatusGettingRequest;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.FtHvacIcsStatStatusNotification;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.HvacA1StatusGettingRequest;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.HvacA1StatusNotification;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.RHvacIcsStatStatusGettingRequest;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.RHvacIcsStatStatusNotification;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.constant.HvacServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.tripservice.TripResetResponse;

import com.mitsubishielectric.ahu.appservice.vehicleservice.tripservice.TripResponseStructure;
import com.mitsubishielectric.ahu.appservice.vehicleservice.tripservice.constant.TripServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vehiclecontrolservice.BodyCntrl3StatusGettingRequest;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vehiclecontrolservice.BodyCntrl3StatusNotification;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vehiclecontrolservice.GwCI13StatusGettingRequest;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vehiclecontrolservice.GwCI13StatusNotification;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vehiclecontrolservice.Gwb1StatusGettingRequest;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vehiclecontrolservice.Gwb1StatusNotification;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vehiclecontrolservice.Gwb4StatusGettingRequest;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vehiclecontrolservice.Gwb4StatusNotification;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vehiclecontrolservice.constant.VehicleControlServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vehiclecontrolservice.constant.VehicleControlsValue;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.ActiveLaneManagementStatusNotification;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.ActiveLaneManagementStatusRequest;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.BsmA1GettingRequest;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.BsmA1StatusNotification;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.CbcCfg1GettingRequest;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.CbcCfg1StatusNotification;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.CbcI1GettingRequest;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.CbcI1StatusNotification;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.CbcI4StatusNotification;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.CbcI4StatusRequest;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.CbcI6GettingRequest;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.CbcI6StatusNotification;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.CbcVehicleGettingRequest;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.CbcVehicleStatusNotification;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.CbcVtaStatusGettingRequest;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.CbcVtaStatusNotification;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.CswmA1GettingRequest;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.DcmDMsgGettingRequest;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.DcmDMsgStatusNotification;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.DisplayModeGetRequestCommand;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.DisplayModeGetResponseCommand;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.EpbStatusGettingRequest;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.EpbStatusNotification;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.FsmA1GettingRequest;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.FsmA1StatusNotification;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.GwC12StatusNotification;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.GwC13StatusNotification;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.GwC17StatusNotification;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.GwC1StatusGettingRequest;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.GwC1StatusNotification;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.GwCI10StatusNotification;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.GwCI10StatusSettingRequest;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.GwCI9StatusNotification;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.GwLinCI2StatusGettingRequest;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.GwLinCI2StatusNotification;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.GwLinCI3StatusGettingRequest;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.GwLinCI3StatusNotification;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.GwLinCI4StatusGettingRequest;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.GwLinCI4StatusNotification;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.GwLinCI5StatusGettingRequest;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.GwLinCI5StatusNotification;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.Gwc12GettingRequest;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.Gwc13GettingRequest;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.Gwc17GettingRequest;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.GwcI9GettingRequest;

import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.InteractionStatusNotification;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.InteractionStatusRequest;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.IpcVehicleSetting2StatusNotification;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.IpcVehicleSetting3StatusGettingRequest;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.IpcVehicleSetting3StatusNotification;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.IpcVehicleSetting4StatusGettingRequest;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.IpcVehicleSetting4StatusNotification;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.IpcVehicleSettingStatusNotification;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.MsmA1StatusGettingRequest;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.MsmA1StatusNotification;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.PlgA1StatusGettingRequest;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.PlgA1StatusNotification;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.PssmA1StatusGettingRequest;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.PssmA1StatusNotification;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.RfhubA2StatusGettingRequest;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.RfhubA2StatusNotification;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.SettingDataSource;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.TelematicSettingResponse;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.TelematicsVehicleSetting2Request;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.TpmA6StatusGettingRequest;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.TpmA6StatusNotification;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.TrailerLengthStatusGettingRequest;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.TrailerLengthStatusNotification;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.VehicleSpeedInfoStatusNotification;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.VsmServiceManager;

import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.constant.VsmServiceConstants;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceErrorListener;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import com.mitsubishielectric.ahu.lib.etserviceinterface.EtServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

/**
 * @breif This class interacts with CpuComService.
 */
public class VehicleCpuComManager implements IVehicleCpuComManager {

    /**
     * Member variable to store static instance of VehicleCpuComManager.
     */
    private static VehicleCpuComManager sVehicleCpuComManager;

    /**
     * Member Variable to hold the value of HEXA Decimal.
     */
    private static final String HEXES = "0123456789ABCDEF";

    /**
     * Constant for Message CpuComManager.getInstance is null
     */
    private static final String CPU_COM_MANAGER_INSTANCE_NULL = "CpuComManager.getInstance is null";

    /**
     * Variable contains reference of LogUtility.
     */
    private LogUtility mLoggerInstance;

    /**
     * Member variable holds list of mapping data between property name and corresponding property
     * value
     */
    private HashMap<Integer, Integer> mPropertyValueMap;

    /**
     * Member to hold the listeners of IVehicleCpuComServiceListener.
     */
    private ArrayList<IVehicleCpuComServiceListener> mVehicleCpuComServiceListener =
        new ArrayList<>();

    /**
     * Member variable to store the instance of BhBcm2ResponseStructure.
     */
    private BhBcm2ResponseStructure mBhBcm2Response = new BhBcm2ResponseStructure();

    /**
     * Member variable to store the instance of BcmFd10ResponseStructure.
     */
    private BcmFd10ResponseStructure mBcmFd10Response = new BcmFd10ResponseStructure();

    /**
     * Member variable to hold the value of Ign Off.
     */
    private boolean mIsIgnOff = false;

    /**
     * Member variable to hold the value of Ign on received.
     */
    private boolean mIsIgnOnReceived = false;

    /**
     * Instance of Util
     */
    private Util mUtil = new Util();

    /**
     * Member variable to hold the value of Ign Off.
     */
    private boolean mSendTelematic2SignalStatus = false;

    /**
     * Member variable to hold the value of Ign Off.
     */
    private boolean mSendTelematic3SignalStatus = false;

    /**
     * Member variable to hold the value of Ign Off.
     */
    private boolean mSendTelematic4SignalStatus = false;

    /**
     * Member variable to hold the value of working condition.
     */
    private boolean mWorkingCondition = false;


    /**
     * Member variable to store instance of Cpu Com Service Listener.
     */
    private ICpuComServiceListener mCpuComServiceListener = new ICpuComServiceListener.Stub() {
        @Override
        public void onReceiveCmd(CpuCommand cpuCommand) throws RemoteException {
            entryLog();

            int command = cpuCommand.cmd;
            int subCommand = cpuCommand.subCmd;
            byte[] data = cpuCommand.data;

            if (data != null) {
                String cpuCmd = "command.cmd : "
                    + Integer.toHexString(command) + " command.subCmd : "
                    + Integer.toHexString(subCommand) + " command.data : "
                    + Arrays.toString(data);
                log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG, cpuCmd);
                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_CPU_COM_COMMAND, cpuCmd);

                if (command == VCpuCommands.CMD_SYSTEM_SETTING) {
                    if (mUtil.isPNetArchitecture()) {
                        switch (subCommand) {
                            //Todo :-Add cases for PNet subcommands under 85h here.

                            case VCpuCommands.SUBCMD_CBC_I4_STATUS_NOTIFICATION:
                                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_SUB_CMD_CBC_I4_STAT_NOTIFY,
                                     subCommand);
                                cbcI4StatusNotificationHandling(data);
                                break;
                            case VCpuCommands.SUBCMD_INTERACTION_STATUS_CHANGE_NOTIFICATION:
                                handleSystemState(data[EtServiceConstants.SYSTEM_STATE_STATUS_POSITION]);
                                interactionStatusHandling(data);
                                break;
                            default:
                                mLoggerInstance.debug(VehicleServiceLogId.VEHICLE_SERVICE_INVALID_VEHICLE_CMD,
                                    new Integer[]{command, subCommand});
                                break;
                        }
                    } else {
                        switch (subCommand) {
                            case VCpuCommands.SUBCMD_BH_BCM1_STATUS_NOTIFICATION:
                                if (mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
                                    == VsmServiceInterfaceConstants.VehicleModel.TORO
                                    || mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
                                    == VsmServiceInterfaceConstants.VehicleModel.STRADA) {
                                    bcm1StatusNotificationHandling(data);
                                }
                                break;
                            case VCpuCommands.SUBCMD_BH_BCM2_STATUS_NOTIFICATION:
                                int vehicleModelValue = mPropertyValueMap.get(
                                        VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL);
                                if (vehicleModelValue == VsmServiceInterfaceConstants.VehicleModel.G_CHEROKEE
                                    || vehicleModelValue
                                    == VsmServiceInterfaceConstants.VehicleModel.PROMASTER
                                        || mUtil.isDT25()) {
                                    bcm2StatusNotificationHandling(data);
                                }
                                setTemperatureValue(data);
                                break;
                            case VCpuCommands.SUBCMD_INTERACTION_STATUS_CHANGE_NOTIFICATION:
                                interactionStatusHandling(data);
                                notifyData(VsmServiceConstants.VsmCpuComKindConstants.INTERACTION_STATUS, data);
                                break;
                            default:
                                mLoggerInstance.debug(VehicleServiceLogId.VEHICLE_SERVICE_INVALID_CMD_SUBCMD,
                                    new Integer[]{command, subCommand});
                                break;
                        }
                    }
                } else if (command == VCpuCommands.CMD_VFUNC) {
                    if (mUtil.isPNetArchitecture()) {
                        switch (subCommand) {
                            //Todo :-Add cases for PNet subcommands under B5h here.

                            case VCpuCommands.SUB_CMD_GW_C_I_13_STATUS_NOTIFICATION:
                                notifyData(VehicleControlServiceConstants.ControlsCpuComKindConstants
                                    .GW_C_I_13_SETTING_STATUS, data);
                                break;
                            case VCpuCommands.SUBCMD_MSM_A1_STATUS_NOTIFICATION:
                                notifyData(VsmServiceConstants.VsmCpuComKindConstants.MSM_A1_STATUS, data);
                                break;
                            case VCpuCommands.SUBCMD_PSSM_A1_STATUS_NOTIFICATION:
                                notifyData(VsmServiceConstants.VsmCpuComKindConstants.PSSM_A1_STATUS, data);
                                break;
                            case VCpuCommands.SUBCMD_RFHUB_A2_STATUS_NOTIFICATION:
                                notifyData(VsmServiceConstants.VsmCpuComKindConstants.RFHUB_A2_STATUS, data);
                                break;
                            case VCpuCommands.SUBCMD_TPM_A6_STATUS_NOTIFICATION:
                                notifyData(VsmServiceConstants.VsmCpuComKindConstants.TPM_A6_STATUS, data);
                                break;
                            case VCpuCommands.SUBCMD_BSM_A1_STATUS_NOTIFICATION:
                                notifyData(VsmServiceConstants.VsmCpuComKindConstants.BSM_A1_STATUS, data);
                                break;
                            case VCpuCommands.SUBCMD_CBC_CFG1_STATUS_NOTIFICATION:
                                notifyThirdRowHeadRest(data[19]);
                                notifyData(VsmServiceConstants.VsmCpuComKindConstants.CBC_CFG1_STATUS, data);
                                break;
                            case VCpuCommands.SUBCMD_CBC_I1_STATUS_NOTIFICATION:
                                notifyData(VsmServiceConstants.VsmCpuComKindConstants.CBC_I1_STATUS, data);
                                break;
                            case VCpuCommands.SUBCMD_CBC_I6_STATUS_NOTIFICATION:
                                notifyData(VsmServiceConstants.VsmCpuComKindConstants.CBC_I6_STATUS, data);
                                break;
                            case VCpuCommands.SUBCMD_CSWM_A1_STATUS_NOTIFICATION:
                                notifyData(VsmServiceConstants.VsmCpuComKindConstants.CSWM_A1_STATUS, data);

                                //Notification related to ComfortSeatService
                                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SRV_SUB_CMD_CSWM_A1_STATUS_NOTIFY,
                                     subCommand);
                                notifyData(ComfortSeatServiceConstants.ComfortSeatCpuComKindConstants
                                    .STATUS_CSWM_A1_NOTIFICATION, data);
                                break;

                            case VCpuCommands.SUBCMD_PLG_A1_STATUS_NOTIFICATION:
                                notifyData(VsmServiceConstants.VsmCpuComKindConstants.PLG_A1_STATUS, data);
                                break;
                            case VCpuCommands.SUBCMD_DCM_D_MSG_STATUS_NOTIFICATION:
                                notifyData(VsmServiceConstants.VsmCpuComKindConstants.DCM_D_MSG_STATUS, data);
                                break;
                            case VCpuCommands.SUBCMD_GW_LIN_C_I2_STATUS_NOTIFICATION:
                                if (!FeatureSetServiceManager.getInstance()
                                    .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.UNIT_SET)) {
                                    notifyData(VsmServiceConstants.VsmCpuComKindConstants.GW_LIN_C_I2_STATUS, data);
                                }
                                break;
                            case VCpuCommands.SUBCMD_GW_LIN_C_I3_STATUS_NOTIFICATION:
                                notifyData(VsmServiceConstants.VsmCpuComKindConstants.GW_LIN_C_I3_STATUS, data);
                                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SRV_GW_LIN_C_I3_STATUS_NOTIFY,
                                     subCommand);
                                break;
                            case VCpuCommands.SUBCMD_GW_LIN_C_I5_STATUS_NOTIFICATION:
                                notifyData(VsmServiceConstants.VsmCpuComKindConstants.GW_LIN_C_I5_STATUS, data);
                                break;
                            case VCpuCommands.SUBCMD_GW_C_I_10_STATUS_NOTIFICATION:
                                notifyData(VsmServiceConstants.VsmCpuComKindConstants.GW_C_I_10_STATUS, data);
                                //Notification related to ComfortSeatService
                                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SRV_SUBCMD_GW_C_I_10_STAT_NOTIFY,
                                     subCommand);
                                notifyData(ComfortSeatServiceConstants.ComfortSeatCpuComKindConstants
                                    .GW_C_I_10_NOTIFICATION, data);
                                break;
                            case VCpuCommands.SUBCMD_GW_C1_STATUS_NOTIFICATION:
                                notifyData(VsmServiceConstants.VsmCpuComKindConstants.GW_C1_STATUS, data);
                                break;
                            case VCpuCommands.SUBCMD_AMB_TEMP_DISP_STATUS_NOTIFICATION:
                                setAmbTempDispValue(data);
                                break;
                            case VCpuCommands.SUB_CMD_GW_C_I7_STATUS_NOTIFICATION:
                                notifyData(VsmServiceConstants.VsmCpuComKindConstants.GW_C_I7_STATUS, data);
                                //Notification related to ComfortSeatService
                                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SRV_SUB_CMD_GW_C_I7_STAT_NOTIFY,
                                     subCommand);
                                notifyData(ComfortSeatServiceConstants.ComfortSeatCpuComKindConstants
                                    .GW_C_I7_NOTIFICATION, data);
                                break;
                            case VCpuCommands.SUB_CMD_GW_C_I2_STATUS_NOTIFICATION:
                                notifyData(VsmServiceConstants.VsmCpuComKindConstants.GW_C_I2_STATUS, data);
                                //Notification related to ComfortSeatService
                                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SRV_SUB_CMD_GW_C_I2_STAT_NOTIFY,
                                     subCommand);
                                notifyData(ComfortSeatServiceConstants.ComfortSeatCpuComKindConstants
                                    .GW_C_I2_NOTIFICATION, data);
                                break;
                            case VCpuCommands.SUB_CMD_GW_C_I3_STATUS_NOTIFICATION:

                                notifyData(VsmServiceConstants.VsmCpuComKindConstants.GW_C_I3_STATUS, data);
                                break;
                            case VCpuCommands.SUB_CMD_GW_C_I9_STATUS_NOTIFICATION:

                                notifyData(VsmServiceConstants.VsmCpuComKindConstants.GW_C_I9_STATUS, data);
                                break;
                            case VCpuCommands.SUBCMD_HVAC_A1_STATUS_NOTIFICATION:
                                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SRV_SUB_CMD_HVAC_A1_STAT_NOTIFY,
                                     subCommand);
                                notifyData(HvacServiceConstants.HvacCpuComKindConstants.HVACA1_SETTING_STATUS,
                                    data);
                                break;
                            case VCpuCommands.SUBCMD_FT_HVAC_ICS_STAT_STATUS_NOTIFICATION:
                                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SRV_SUBCMD_FT_HVAC_ICS_STAT_NOTIFY,
                                     subCommand);
                                notifyData(HvacServiceConstants.HvacCpuComKindConstants.FT_HVAC_ICS_STAT_SETTING_STATUS,
                                    data);
                                break;
                            case VCpuCommands.SUBCMD_GW_LIN_C_I4_STATUS_NOTIFICATION:
                                notifyData(VsmServiceConstants.VsmCpuComKindConstants.GW_LIN_C_I4_STATUS, data);
                                break;
                            case VCpuCommands.SUBCMD_FSM_A1_RESPONSE:
                                Log.d("VCPUMAnger", "SUBCMD_FSM_A1_RESPONSE" + data);
                                notifyData(VsmServiceConstants.VsmCpuComKindConstants.FSM_A1, data);
                                break;
                            case VCpuCommands.SUBCMD_R_HVAC_ICS_STATUS_NOTIFICATION:
                                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SRV_SUBCMD_R_HVAC_ICS_STATUS_NOTIFY,
                                     subCommand);
                                notifyData(HvacServiceConstants.HvacCpuComKindConstants.R_HVAC_ICS_STAT_SETTING_STATUS,
                                    data);
                                break;
                            case VCpuCommands.SUBCMD_CBC_VEHICLE_STATUS_NOTIFICATION:
                                notifyData(VsmServiceConstants.VsmCpuComKindConstants.CBC_VEHICLE_STATUS, data);
                                updateUnits(data);
                                break;
                            case VCpuCommands.SUBCMD_CBC_VTA_STATUS_NOTIFICATION:
                                notifyData(VsmServiceConstants.VsmCpuComKindConstants.CBC_VTA, data);
                                break;
                            default:
                                mLoggerInstance.debug(VehicleServiceLogId.VEHICLE_SERVICE_INVALID_VEHICLE_CMD,
                                    new Integer[]{command, subCommand});
                                break;
                        }
                    } else {
                        switch (subCommand) {
                            case VCpuCommands.SUBCMD_TRIP_A_STATUS_CHANGE_NOTIFICATION:
                                setDataTripA(data);
                                break;
                            case VCpuCommands.SUBCMD_TRIP_B_STATUS_CHANGE_NOTIFICATION:
                                setDataTripB(data);
                                break;
                            case VCpuCommands.SUBCMD_TRIP_A_B_STATUS_CHANGE_NOTIFICATION:
                                setDataCurrentTrip(data);
                                break;
                            case VCpuCommands.SUBCMD_TRIP_A_RESET_RESPONSE:
                                notifyData(TripServiceConstants.TripCpuComKindConstants.RESET_TRIP_A_ACK,
                                    (int) data[TripServiceConstants.TRIP_A_ACK]);
                                break;
                            case VCpuCommands.SUBCMD_TRIP_B_RESET_RESPONSE:
                                notifyData(TripServiceConstants.TripCpuComKindConstants.RESET_TRIP_B_ACK,
                                    (int) data[TripServiceConstants.TRIP_B_ACK]);
                                break;
                            case VCpuCommands.SUBCMD_IPC_VEHICLE_SETTING2_STATUS_NOTIFICATION:
                                notifyData(VsmServiceConstants.VsmCpuComKindConstants.IPC_VEHICLE_SETTING2_STATUS,
                                    data);
                                break;
                            case VCpuCommands.SUB_CMD_IPC_VEHICLE_SETTING3_STATUS_NOTIFICATION:
                                notifyData(VsmServiceConstants.VsmCpuComKindConstants.IPC_VEHICLE_SETTING3_STATUS,
                                    data);
                                break;
                            case VCpuCommands.SUB_CMD_IPC_VEHICLE_SETTING4_STATUS_NOTIFICATION:
                                notifyData(VsmServiceConstants.VsmCpuComKindConstants.IPC_VEHICLE_SETTING4_STATUS,
                                    data);
                                break;
                            case VCpuCommands.SUBCMD_TELEMATIC_SETUP_RESPONSE:
                                notifyData(TripServiceConstants.TripCpuComKindConstants.IPC_ACK,
                                    (int) data[TripServiceConstants.DEFAULT_INT_VALUE]);
                                notifyData(VsmServiceConstants.VsmCpuComKindConstants.TELEMATIC_SETUP_RESPONSE,
                                    (int) data[TripServiceConstants.DEFAULT_INT_VALUE]);
                                break;
                            case VCpuCommands.SUBCMD_TELEMATICS_CLIMATE1_STATUS_NOTIFICATION:
                                notifyData(HvacServiceConstants.HvacCpuComKindConstants.CLIMATE1_SETTING_STATUS,
                                    data);
                                break;
                            case VCpuCommands.SUBCMD_TELEMATICS_CLIMATE2_STATUS_NOTIFICATION:
                                notifyData(HvacServiceConstants.HvacCpuComKindConstants.CLIMATE2_SETTING_STATUS,
                                    data);
                                break;
                            case VCpuCommands.SUBCMD_TELEMATICS_CLIMATE3_STATUS_NOTIFICATION:
                                notifyData(HvacServiceConstants.HvacCpuComKindConstants.CLIMATE3_SETTING_STATUS,
                                    data);
                                break;
                            case VCpuCommands.SUBCMD_TELEMATICS_CLIMATE8_STATUS_NOTIFICATION:
                                notifyData(HvacServiceConstants.HvacCpuComKindConstants.CLIMATE8_SETTING_STATUS,
                                    data);
                                break;
                            case VCpuCommands.EPB_MAINTENANCE_MODE_REQUEST_SUB_COMMAND:
                                notifyData(VsmServiceConstants.VsmCpuComKindConstants.EPB_MAINTENANCE_MODE,
                                    data);
                                break;
                            case VCpuCommands.SUB_CMD_GW_B_1_STATUS_NOTIFICATION:
                                notifyData(VehicleControlServiceConstants.ControlsCpuComKindConstants
                                    .GW_B_1_SETTING_STATUS, data);
                                break;
                            case VCpuCommands.SUB_CMD_GW_B_4_STATUS_NOTIFICATION:
                                notifyData(VehicleControlServiceConstants.ControlsCpuComKindConstants
                                    .GW_B_4_SETTING_STATUS, data);
                                break;
                            case VCpuCommands.STATUS_CSWM_STATUS_NOTIFICATION:
                                notifyData(ComfortSeatServiceConstants.ComfortSeatCpuComKindConstants
                                    .STATUS_CSWM_NOTIFICATION, data);
                                break;
                            case VCpuCommands.SUBCMD_BCM_FD10_STATUS_NOTIFICATION:
                                setBcmFd10TemperatureValue(data);
                                if (mUtil.isDT25()) {
                                    bcmFd10StatusNotificationHandling(data);
                                }
                                break;
                            case VCpuCommands.SUBCMD_HYBRID_POWERTRAIN1_STATUS_NOTIFICATION:
                                notifyData(ComfortSeatServiceConstants.ComfortSeatCpuComKindConstants
                                    .HYBRID_POWER_TRAIN1_NOTIFICATION, data);
                                notifyData(VsmServiceConstants.VsmCpuComKindConstants.INTERACTION_STATUS,
                                    data);
                                break;
                            case VCpuCommands.SUBCMD_STATUS_CCAN3_STATUS_NOTIFICATION:
                                notifyData(ComfortSeatServiceConstants.ComfortSeatCpuComKindConstants
                                    .STATUS_CCAN3_NOTFICATION, data);
                                break;
                            case VCpuCommands.SUBCMD_TELEMATICS_BODY_CNTRL3_STATUS_NOTIFICATION:
                                notifyData(VehicleControlServiceConstants.ControlsCpuComKindConstants
                                    .BODY_CNTRL3_SETTING_STATUS, data);
                                break;
                            case VCpuCommands.SUBCMD_TRAILER_LENGTH_STATUS_NOTIFICATION:
                                notifyData(VsmServiceConstants.VsmCpuComKindConstants.TRAILER_LENGTH_CONNECTION_STATUS,
                                    data);
                                break;
                            case VCpuCommands.SUBCMD_CLIMATE_BCM_STATUS_NOTIFICATION:
                                notifyData(HvacServiceConstants.HvacCpuComKindConstants.CLIMATE_BCM_SETTING_STATUS,
                                    data);
                                break;
                            case VCpuCommands.SUBCMD_ADAS_FD_HMI_STATUS_NOTIFICATION:
                                if (mUtil.isWL23() || mUtil.isDT25()) {
                                    notifyData(VsmServiceConstants.VsmCpuComKindConstants.ADAS_FD_HMI_STATUS,
                                            data);
                                }
                                break;
                            case VCpuCommands.SUBCMD_TPM_A6_STATUS_NOTIFICATION:
                                if (mUtil.isDT25()) {
                                    notifyData(VsmServiceConstants.VsmCpuComKindConstants.TPM_A6_STATUS, data);
                                }
                                break;
                            default:
                                mLoggerInstance.debug(VehicleServiceLogId.VEHICLE_SERVICE_INVALID_VEHICLE_CMD,
                                    new Integer[]{command, subCommand});
                                break;
                        }
                    }
                } else if (command == VCpuCommands.CMD_VEHICLE_INFO_FUNC) {
                    if (subCommand == VCpuCommands.SUBCMD_VEHICLE_SPEED_NOTIFICATION) {
                        notifyData(VsmServiceConstants.VsmCpuComKindConstants.VEHICLE_SPEED_INFO_STATUS, data);
                    }
                } else if (command == VCpuCommands.CMD_TIME_DATE) {
                    if (subCommand == VCpuCommands.SUBCMD_OUTSIDE_RTC_GET_RESPONSE) {
                        VsmServiceManager.getInstance().rtcGetResponse(data);
                        mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_SRV_GET_OUTSIDE_RTC_RESPONSE);
                    }
                } else if (command == VCpuCommands.CMD_BATTERY_RESET) {
                    mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_SRV_KEY_SENSE_CMD_BATTERY_RESET);
                    if (subCommand == VCpuCommands.SUB_CMD_BATTERY_RESET_RESPONSE) {
                        mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_SRV_KEY_SENSE_SUB_CMD_BATTERY_RESET);
                        VsmServiceManager.getInstance().batteryResetResponse(data);
                    }
                } else {
                    mLoggerInstance.debug(VehicleServiceLogId.VEHICLE_SERVICE_INVALID_RECEIVED_DETAIL,
                        new Integer[]{command, subCommand});
                }
            } else {
                mLoggerInstance.debug(VehicleServiceLogId.VEHICLE_SERVICE_ON_RECEIVED_DATA_NULL,
                    new Integer[]{command, subCommand});
            }
            exitLog();
        }
    };

    /**
     * Member variable to store instance of Cpu Com Service Error Listener.
     */
    private ICpuComServiceErrorListener mCpuComServiceErrorListener = new
        ICpuComServiceErrorListener.Stub() {
            @Override
            public void onError(int i, CpuCommand cpuCommand) throws RemoteException {
                entryLog();
                exitLog();
            }
        };

    /**
     * Default constructor
     */
    private VehicleCpuComManager() {
        entryLog();
        mPropertyValueMap = PropertyValueConstant.getInstance()
            .getProprtyValue();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);
        exitLog();
    }

    /**
     * @return VehicleCpuComManager: Instance of VehicleCpuComManager class.
     * @brief Method to get instance of VehicleCpuComManager class.
     */
    public static VehicleCpuComManager getInstance() {
        TraceLog.entryLog();
        if (sVehicleCpuComManager == null) {
            synchronized (VehicleCpuComManager.class) {
                sVehicleCpuComManager = new VehicleCpuComManager();
            }
        }
        TraceLog.exitLog();
        return sVehicleCpuComManager;
    }

    /**
     * @param cmd : Cpu command.
     * @brief Method to send command to CpuComService.
     */
    @Override
    public void sendCommand(CpuCommand cmd) {
        entryLog();
        CpuComManager sCpuComManager;
        sCpuComManager = CpuComManager.getInstance();
        if (sCpuComManager != null && (!VehiclePwrManager.getInstance()
            .onAppStopReceived())) {
            if (cmd != null) {
                sCpuComManager.sendCmd(cmd);
                TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "cmd.cmd : "
                    + Integer.toHexString(cmd.cmd) + " cmd.subCmd : " + Integer.toHexString(cmd
                    .subCmd) + " cmd.data : " + Arrays.toString(cmd.data));

                mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_SERVICE_SEND_COMMAND,
                    new Integer[]{cmd.cmd, cmd.subCmd});
                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_CPUCOM_SENDCMD_DATA,
                    byteArrayToHex(cmd.data));
            } else {
                log(Log.WARN, VehicleServiceConstants.TAG, "Invalid CpuCommand");
                mLoggerInstance.warn(VehicleServiceLogId.INVALID_CPU_SEND_COMMAND);
            }
        } else {
            log(Log.WARN, VehicleServiceConstants.TAG,
                CPU_COM_MANAGER_INSTANCE_NULL);
            mLoggerInstance.warn(VehicleServiceLogId.CPUCOM_MANAGER_SEND_INSTANCE_NULL);
        }
        exitLog();
    }

    /**
     * @param raw : Data byte array.
     * @brief Method to print the cpu command.
     */
    public static String byteArrayToHex(byte[] raw) {
        String result = "Data is Empty";
        if (raw != null) {
            final StringBuilder hex = new StringBuilder(2 * raw.length);
            for (final byte b : raw) {
                hex.append(HEXES.charAt((b & 0xF0) >> 4))
                    .append(HEXES.charAt((b & 0x0F)));
            }
            result = hex.toString();
        }
        return result;
    }

    /**
     * @param cmdList  :  Cpu command.
     * @param callback : Instance of Cpu com service listener.
     * @brief Method to subscribe list of command for CpuComService.
     */
    private void subscribeList(List<CpuCommand> cmdList, ICpuComServiceListener callback) {
        entryLog();
        if (CpuComManager.getInstance() != null) {
            CpuComManager.getInstance().subscribeListCB(cmdList, callback);
        } else {
            mLoggerInstance.warn(VehicleServiceLogId
                .CPUCOM_MANAGER_SUBSCRIBE_LIST_INSTANCE_NULL);
        }
        exitLog();
    }


    /**
     * @param callback : Instance of Cpu com service error listener.
     * @brief Method to subscribe error listener for CpuComService.
     */
    private void subscribeError(ICpuComServiceErrorListener callback) {
        entryLog();
        if (CpuComManager.getInstance() != null) {
            CpuComManager.getInstance().subscribeErrorCB(callback);
        } else {
            log(Log.WARN, VehicleServiceConstants.TAG,
                CPU_COM_MANAGER_INSTANCE_NULL);
            mLoggerInstance.warn(VehicleServiceLogId.CPUCOM_MANAGER_ERROR_INSTANCE_NULL);
        }
        exitLog();
    }

    /**
     * @param service : Binder instance of CpuComService.
     * @brief Method to set binder of CpuComService.
     */
    @Override
    public void setCpuComBinder(IBinder service) {
        entryLog();
        if (service != null) {
            CpuComManager.setBinder(service);
            log(Log.INFO, VehicleServiceConstants.TAG, "CpuComService binder is set");
            mLoggerInstance.debug(VehicleServiceLogId.VEHICLE_SERVICE_SET_CPUCOM_SERVICE_BINDER_INSTANCE);
            subscribeList(getCmdList(), mCpuComServiceListener);
            subscribeError(mCpuComServiceErrorListener);
            getVsmNotification();
            getTripNotification();
            getEtNotification();
            getHvacNotification();
            getComfortSeatNotification();
            getControlsNotification();
            sendBatteryResetReq();
        } else {
            log(Log.WARN, VehicleServiceConstants.TAG,
                "Null binder received for CpuComService");
            mLoggerInstance.warn(VehicleServiceLogId.CPUCOM_NULL_BINDER_RECEIVED);
        }
        exitLog();
    }

    /**
     * @param vehicleCpuComServiceListener : Instance of IVehicleCpuComServiceListener.
     * @brief Method to subscribe for VehicleCpuComService Notification
     */
    @Override
    public void subscribeVehicleCpuComListener(IVehicleCpuComServiceListener vehicleCpuComServiceListener) {
        entryLog();
        if (vehicleCpuComServiceListener != null) {
            mVehicleCpuComServiceListener.add(vehicleCpuComServiceListener);
        } else {
            mLoggerInstance.debug(VehicleServiceLogId.VEHICLE_SERVICE_NULL_PARAMETER_RECEIVED,
                "Null parameters received for subscribeVehicleCpuComListener");
        }
        exitLog();
    }

    /**
     * @brief Interface to get Notification related to EtService from CpuComService.
     */
    @Override
    public void getEtNotification() {
        entryLog();
        if (mUtil.isPNetArchitecture()) {
            mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_SRV_GET_PNET_ET_NOTIFICATION);
            sendCommand(new GwLinCI2StatusGettingRequest());
            sendCommand(new CbcI4StatusRequest());
            sendCommand(new AmbTempDispStatusGettingRequest());
        } else {
            sendCommand(new BhBcm2StatusGettingRequest());
            sendCommand(new BhBcm1StatusGettingRequest());
            sendCommand(new BhBcm1StatusNotification());

            if (PropertyValueConstant.getInstance().getProprtyValue().containsKey(
                VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)) {

                int vehicleModelValue = PropertyValueConstant.getInstance().getProprtyValue().get(
                    VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL);
                if (vehicleModelValue == VsmServiceInterfaceConstants.VehicleModel.G_CHEROKEE
                        || mUtil.isDT25()) {
                    sendCommand(new BcmFd10StatusGettingRequest());
                }
            }
        }
        exitLog();
    }

    /**
     * @brief Interface to get Notification related to TripService from CpuComService.
     */
    public void getTripNotification() {
        entryLog();
        //send command to start listening trip A status change
        sendCommand(new TripStatusChangeRequest(VsmServiceInterfaceConstants.TripId.TRIP_A_ID));
        //send command to start listening trip B status change
        sendCommand(new TripStatusChangeRequest(VsmServiceInterfaceConstants.TripId.TRIP_B_ID));
        //send command to start listening Trip A_B status change
        sendCommand(new TripStatusChangeRequest(VsmServiceInterfaceConstants.TripId.CURRENT_TRIP_ID));
        exitLog();
    }

    /**
     * @brief Interface to get Notification related to VsmService from CpuComService.
     */
    @Override
    public void getVsmNotification() {
        entryLog();
        if (mUtil.isPNetArchitecture()) {
            //send command to get BSM_A1 status.
            sendCommand(new BsmA1GettingRequest());
            //send command to get CBC_CFG1 status.
            sendCommand(new CbcCfg1GettingRequest());
            //send command to get CBC_I1 status.
            sendCommand(new CbcI1GettingRequest());
            //send command to get CBC_I6 status.
            sendCommand(new CbcI6GettingRequest());
            //send command to get CSWM_A1 status.
            sendCommand(new CswmA1GettingRequest());
            //send command to get DCM_D_MSG status.
            sendCommand(new DcmDMsgGettingRequest());
            //send command to get MSM_A1 status.
            sendCommand(new MsmA1StatusGettingRequest());
            //send command to get PSSM_A1 status.setThirdRowHeadRestStatus
            sendCommand(new PssmA1StatusGettingRequest());
            //send command to get RFHUB_A2 status.
            sendCommand(new RfhubA2StatusGettingRequest());
            //send command to get GW_LIN_C_I2_STATUS.
            sendCommand(new GwLinCI2StatusGettingRequest());
            //send command to get GW_LIN_C_I3_STATUS.
            sendCommand(new GwLinCI3StatusGettingRequest());
            //send command to get GW_LIN_C_I4_STATUS.
            sendCommand(new GwLinCI4StatusGettingRequest());
            //send command to get GW_LIN_C_I5_STATUS.
            sendCommand(new GwLinCI5StatusGettingRequest());
            //send command to get GW_C_I_10_STATUS.
            sendCommand(new GwCI10StatusSettingRequest());
            //send command to get GW_C1_STATUS.
            sendCommand(new GwC1StatusGettingRequest());
            //send command to get AMB_TEMP_DISP_STATUS.
            sendCommand(new AmbTempDispStatusGettingRequest());
            //send command to get Gwc12 STATUS.
            sendCommand(new Gwc12GettingRequest());
            //send command to get Gwc13 STATUS.
            sendCommand(new Gwc13GettingRequest());
            //send command to get FsmA1 STATUS.
            sendCommand(new FsmA1GettingRequest());
            //send command to get GwcI9 STATUS.
            sendCommand(new GwcI9GettingRequest());
            //send command to get Gwc17_STATUS.
            sendCommand(new Gwc17GettingRequest());
            //send command to get ignition status.
            sendCommand(new CbcI4StatusRequest());
            //send command to get TPM_A6 status.
            sendCommand(new TpmA6StatusGettingRequest());
            //send command to get PLG_A1 status.
            sendCommand(new PlgA1StatusGettingRequest());
            //send command to get Interaction status.
            sendCommand(new InteractionStatusRequest());
            //send command to get CBC Vehicle status.
            sendCommand(new CbcVehicleGettingRequest());
            //send command to get CBC VTA status notification
            sendCommand(new CbcVtaStatusGettingRequest());

        } else {
            //send command to get Interaction status.
            sendCommand(new InteractionStatusRequest());
            //send command to get display mode
            sendCommand(new DisplayModeGetRequestCommand());
            //send command to get the ignition status
            sendCommand(new BhBcm1StatusGettingRequest());
            //send command to get the Epb service mode status
            sendCommand(new EpbStatusGettingRequest());
            //send command to get the Trailer Length for Blind Spot Alert connection status
            sendCommand(new TrailerLengthStatusGettingRequest());
            if (mUtil.isWL23() || mUtil.isDT25()) {
                //send command to get the status of active line management.
                sendCommand(new ActiveLaneManagementStatusRequest());
            }
            if (mUtil.isDT25()) {
                //send command to get TPM_A6 status.
                sendCommand(new TpmA6StatusGettingRequest());
            }
            getVsmNotificationBasedOnVehicleModel();
        }
        exitLog();
    }

    /**
     * @brief Method for request battery reset
     */
    public void sendBatteryResetReq() {
        entryLog();
        sendCommand(new BatteryResetRequestCommand());
    }


    /**
     * @brief Interface to get Notification related to Telematic from CpuComService.
     */
    public void getVsmNotificationBasedOnVehicleModel() {
        entryLog();
        if (PropertyValueConstant.getInstance().getProprtyValue().containsKey(
            VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)) {

            int vehicleModelValue = PropertyValueConstant.getInstance().getProprtyValue().get(
                VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL);

            if (vehicleModelValue == VsmServiceInterfaceConstants.VehicleModel.BEV
                || vehicleModelValue == VsmServiceInterfaceConstants.VehicleModel.DUCATO
                || vehicleModelValue == VsmServiceInterfaceConstants.VehicleModel.TIPO
                || vehicleModelValue == VsmServiceInterfaceConstants.VehicleModel.B_UV
                || vehicleModelValue == VsmServiceInterfaceConstants.VehicleModel.FASTBACK
                || vehicleModelValue == VsmServiceInterfaceConstants.VehicleModel.D_UV) {

                //send command to get Telematic setting 3 status
                sendCommand(new IpcVehicleSetting3StatusGettingRequest());
                //send command to get Telematic setting 4 status
                sendCommand(new IpcVehicleSetting4StatusGettingRequest());
                if (vehicleModelValue == VsmServiceInterfaceConstants.VehicleModel.DUCATO) {
                    //send command to get the Trailer Length for Blind Spot Alert connection status
                    sendCommand(new TrailerLengthStatusGettingRequest());
                }

            } else if (vehicleModelValue == VsmServiceInterfaceConstants.VehicleModel.TORO_MCA
                || vehicleModelValue == VsmServiceInterfaceConstants.VehicleModel.RENEGADE) {

                //send command to get Telematic setting 2 status
                sendCommand(new TelematicsVehicleSetting2Request());
                //send command to get Telematic setting 3 status
                sendCommand(new IpcVehicleSetting3StatusGettingRequest());
                //send command to get Telematic setting 4 status
                sendCommand(new IpcVehicleSetting4StatusGettingRequest());

            } else if (vehicleModelValue == VsmServiceInterfaceConstants.VehicleModel.PROMASTER) {

                //send command to get Telematic setting 4 status
                sendCommand(new IpcVehicleSetting4StatusGettingRequest());

            } else if (vehicleModelValue == VsmServiceInterfaceConstants.VehicleModel.G_CHEROKEE
                    || mUtil.isDT25()) {
                //send command to get BhBcm2 status
                sendCommand(new BhBcm2StatusGettingRequest());
            } else {
                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SRV_GET_VSM_NOTIFY_VEHICLE_MODEL, vehicleModelValue);
            }
        }

        exitLog();
    }

    /**
     * @brief Method to get Notification related to HvacService from CpuComService.
     */
    public void getHvacNotification() {
        entryLog();

        //Method to set that call is from initial api
        // call to called all the details no need show popup
        ClimateCallProperty.getUpdater().updateInitialCall(true);


        if (mUtil.isPNetArchitecture()) {
            mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_SRV_GET_PNET_HVAC_NOTIFICATION);
            //send command to start listening HvacA1 status change
            sendCommand(new HvacA1StatusGettingRequest());
            //send command to start listening FtHvacIcsStat status change
            sendCommand(new FtHvacIcsStatStatusGettingRequest());
            //send command to start listening Temp Unit status change
            sendCommand(new GwLinCI2StatusGettingRequest());
            //send command to start listening RHvacIcsStat status change
            sendCommand(new RHvacIcsStatStatusGettingRequest());
        } else {
            //send command to start listening Climate1 status change
            sendCommand(new Climate1StatusGettingRequest());
            //send command to start listening Climate2 status change
            sendCommand(new Climate2StatusGettingRequest());
            //send command to start listening Climate3 status change
            sendCommand(new Climate3StatusGettingRequest());
            //send command to start listening Climate8 status change
            sendCommand(new Climate8StatusGettingRequest());
            //send command to start listening Climate BCM status change
            if (PropertyValueConstant.getInstance().getProprtyValue().containsKey(
                VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)) {
                int vehicleModelValue = PropertyValueConstant.getInstance().getProprtyValue().get(
                    VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL);
                if (vehicleModelValue == VsmServiceInterfaceConstants.VehicleModel.D_UV) {
                    sendCommand(new ClimateBcmStatusGettingRequest());
                }
            }

        }

        exitLog();
    }

    /**
     * @brief Method to get Notification related to Comfort seat service from CpuComService.
     */
    public void getComfortSeatNotification() {
        entryLog();
        if (mUtil.isPNetArchitecture()) {
            mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_SRV_GET_PNET_COMFORT_SEAT_NOTIFICATION);
            //send command to start listening CSWM_A1 status change
            sendCommand(new Cswma1StatusGettingRequest());

            //send command to start listening GW_C_I_10 status change
            sendCommand(new GwCI10StatusGettingRequest());

            //send command to start listening GW_C_I7 status change
            sendCommand(new GwCI7StatusGettingRequest());

            //send command to start listening GW_C_I2 status change
            sendCommand(new Gwc12GettingRequest());


        } else {
            //send command to start listening Status CSWM status change
            sendCommand(new StatusCswmGettingRequest());

            //send command to start listening Status CCAN3 status change
            sendCommand(new StatusCcan3GettingRequest());

            //send command to start listening HYBRID_POWERTRAIN1 status change
            sendCommand(new HybridPowerTrain1StatusGettingRequest());

        }

        exitLog();
    }

    /**
     * @brief Method to get Notification related to ControlsService from CpuComService.
     */
    public void getControlsNotification() {
        entryLog();
        if (mUtil.isPNetArchitecture()) {
            //Todo :-Add PNet request commands related to controls here.

            //send command to start listening Body Control3 status change
            sendCommand(new GwCI13StatusGettingRequest());
            sendCommand(new CbcI1GettingRequest());
        } else {
            //send command to start listening Body Control3 status change
            sendCommand(new BodyCntrl3StatusGettingRequest());
            sendCommand(new Gwb1StatusGettingRequest());
            sendCommand(new Gwb4StatusGettingRequest());
        }
        exitLog();
    }

    /**
     * @return List of cpu command.
     * @brief Method to get list of Cpu command for the subscription of vehicle related features
     */
    private List<CpuCommand> getCmdList() {
        entryLog();

        List<CpuCommand> cmdList = new ArrayList<>();
        AbstractCommand cpucmd;

        if (mUtil.isPNetArchitecture()) {
            //Todo :-Add PNet commands here for subscribing.
            //Commands for Tire Pressure status
            cpucmd = new GwCI13StatusNotification();
            cmdList.add(cpucmd);

            cpucmd = new CbcI1StatusNotification();
            cmdList.add(cpucmd);

            cpucmd = new BsmA1StatusNotification();
            cmdList.add(cpucmd);

            cpucmd = new CbcCfg1StatusNotification();
            cmdList.add(cpucmd);

            cpucmd = new CbcI1StatusNotification();
            cmdList.add(cpucmd);

            cpucmd = new CbcI6StatusNotification();
            cmdList.add(cpucmd);

            cpucmd = new DcmDMsgStatusNotification();
            cmdList.add(cpucmd);

            cpucmd = new MsmA1StatusNotification();
            cmdList.add(cpucmd);

            cpucmd = new PssmA1StatusNotification();
            cmdList.add(cpucmd);

            cpucmd = new RfhubA2StatusNotification();
            cmdList.add(cpucmd);

            cpucmd = new TpmA6StatusNotification();
            cmdList.add(cpucmd);

            cpucmd = new GwLinCI2StatusNotification();
            cmdList.add(cpucmd);

            cpucmd = new GwLinCI3StatusNotification();
            cmdList.add(cpucmd);

            cpucmd = new GwLinCI4StatusNotification();
            cmdList.add(cpucmd);

            cpucmd = new GwLinCI5StatusNotification();
            cmdList.add(cpucmd);

            cpucmd = new GwCI10StatusNotification();
            cmdList.add(cpucmd);

            cpucmd = new GwC1StatusNotification();
            cmdList.add(cpucmd);

            cpucmd = new AmbTempDispStatusNotification();
            cmdList.add(cpucmd);

            cpucmd = new GwC12StatusNotification();
            cmdList.add(cpucmd);

            cpucmd = new GwC13StatusNotification();
            cmdList.add(cpucmd);

            cpucmd = new GwCI9StatusNotification();
            cmdList.add(cpucmd);

            cpucmd = new GwC17StatusNotification();
            cmdList.add(cpucmd);

            cpucmd = new GwCI10StatNotification();
            cmdList.add(cpucmd);

            cpucmd = new GwCI7StatNotification();
            cmdList.add(cpucmd);

            cpucmd = new CbcI4StatusNotification();
            cmdList.add(cpucmd);

            cpucmd = new HvacA1StatusNotification();
            cmdList.add(cpucmd);

            cpucmd = new Cswma1StatusNotification();
            cmdList.add(cpucmd);

            cpucmd = new FtHvacIcsStatStatusNotification();
            cmdList.add(cpucmd);

            cpucmd = new PlgA1StatusNotification();
            cmdList.add(cpucmd);

            cpucmd = new BatteryResetResponseCommand();
            cmdList.add(cpucmd);

            cpucmd = new OutSideRtcGetResponse();
            cmdList.add(cpucmd);

            cpucmd = new InteractionStatusNotification();
            cmdList.add(cpucmd);

            cpucmd = new RHvacIcsStatStatusNotification();
            cmdList.add(cpucmd);

            cpucmd = new FsmA1StatusNotification();
            cmdList.add(cpucmd);

            cpucmd = new CbcVehicleStatusNotification();
            cmdList.add(cpucmd);

            cpucmd = new CbcVtaStatusGettingRequest();
            cmdList.add(cpucmd);

            cpucmd = new CbcVtaStatusNotification();
            cmdList.add(cpucmd);

        } else {
            //Command related to EtService
            cpucmd = new IpcVehicleSettingStatusNotification();
            cmdList.add(cpucmd);

            cpucmd = new BhBcm1StatusNotification();
            cmdList.add(cpucmd);

            cpucmd = new BhBcm2StatusNotification();
            cmdList.add(cpucmd);

            //Command related to TripService
            cpucmd = new TripStatusChangeNotification(VsmServiceInterfaceConstants.TripId.TRIP_A_ID);
            cmdList.add(cpucmd);

            cpucmd = new TripStatusChangeNotification(VsmServiceInterfaceConstants.TripId.TRIP_B_ID);
            cmdList.add(cpucmd);

            cpucmd = new TripStatusChangeNotification(VsmServiceInterfaceConstants.TripId.CURRENT_TRIP_ID);
            cmdList.add(cpucmd);

            cpucmd = new TelematicSettingResponse();
            cmdList.add(cpucmd);

            cpucmd = new TripResetResponse(VsmServiceInterfaceConstants.TripId.TRIP_A_ID);
            cmdList.add(cpucmd);

            cpucmd = new TripResetResponse(VsmServiceInterfaceConstants.TripId.TRIP_B_ID);
            cmdList.add(cpucmd);

            //Command related to TVVsmService
            cpucmd = new IpcVehicleSetting2StatusNotification();
            cmdList.add(cpucmd);

            cpucmd = new DisplayModeGetResponseCommand();
            cmdList.add(cpucmd);

            cpucmd = new InteractionStatusNotification();
            cmdList.add(cpucmd);

            //Command related to Hvac service
            cpucmd = new Climate1StatusNotification();
            cmdList.add(cpucmd);

            cpucmd = new Climate2StatusNotification();
            cmdList.add(cpucmd);

            cpucmd = new Climate3StatusNotification();
            cmdList.add(cpucmd);

            cpucmd = new Climate8StatusNotification();
            cmdList.add(cpucmd);

            //Command related to Comfort Seat service
            cpucmd = new StatusCswmNotification();
            cmdList.add(cpucmd);

            cpucmd = new StatusCcan3StatusNotification();
            cmdList.add(cpucmd);

            cpucmd = new HybridPowerTrain1StatusNotification();
            cmdList.add(cpucmd);

            //Commands for Controls service
            cpucmd = new BodyCntrl3StatusNotification();
            cmdList.add(cpucmd);

            //Commands for Tire Pressure status
            cpucmd = new Gwb1StatusNotification();
            cmdList.add(cpucmd);

            cpucmd = new Gwb4StatusNotification();
            cmdList.add(cpucmd);

            /*
             * Commands for EPB status listener.*/
            cpucmd = new EpbStatusNotification();
            cmdList.add(cpucmd);

            /*
             * Commands for Trailer Length for Blind Spot Alert connection status listener.*/
            cpucmd = new TrailerLengthStatusNotification();
            cmdList.add(cpucmd);

            cpucmd = new IpcVehicleSetting3StatusNotification();
            cmdList.add(cpucmd);

            /*
             * Commands for speed info status listener.*/
            cpucmd = new VehicleSpeedInfoStatusNotification();
            cmdList.add(cpucmd);

            /*
             * Commands for battery listener.*/
            cpucmd = new BatteryResetResponseCommand();
            cmdList.add(cpucmd);

            /*
             * Commands for rtc listener.*/
            cpucmd = new OutSideRtcGetResponse();
            cmdList.add(cpucmd);

            /**
             * Commands for External Temp.
             */
            cpucmd = new BcmFd10StatusNotification();
            cmdList.add(cpucmd);


            /**
             * Command for Active lane management status listener.
             */
            if (mUtil.isWL23() || mUtil.isDT25()) {
                cpucmd = new ActiveLaneManagementStatusNotification();
                cmdList.add(cpucmd);
            }

            if (mUtil.isDT25()) {
                cpucmd = new TpmA6StatusNotification();
                cmdList.add(cpucmd);
            }

            if (PropertyValueConstant.getInstance().getProprtyValue().containsKey(
                VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)) {

                int vehicleModelValue = PropertyValueConstant.getInstance().getProprtyValue().get(
                    VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL);

                if (vehicleModelValue == VsmServiceInterfaceConstants.VehicleModel.BEV
                    || vehicleModelValue == VsmServiceInterfaceConstants.VehicleModel.DUCATO
                    || vehicleModelValue == VsmServiceInterfaceConstants.VehicleModel.TIPO
                    || vehicleModelValue == VsmServiceInterfaceConstants.VehicleModel.B_UV
                    || vehicleModelValue == VsmServiceInterfaceConstants.VehicleModel.FASTBACK
                    || vehicleModelValue == VsmServiceInterfaceConstants.VehicleModel.D_UV) {

                    cpucmd = new IpcVehicleSetting3StatusNotification();
                    cmdList.add(cpucmd);

                    cpucmd = new IpcVehicleSetting4StatusNotification();
                    cmdList.add(cpucmd);

                } else if (vehicleModelValue == VsmServiceInterfaceConstants.VehicleModel.TORO_MCA
                    || vehicleModelValue == VsmServiceInterfaceConstants.VehicleModel.RENEGADE) {

                    cpucmd = new IpcVehicleSetting2StatusNotification();
                    cmdList.add(cpucmd);

                    cpucmd = new IpcVehicleSetting3StatusNotification();
                    cmdList.add(cpucmd);

                    cpucmd = new IpcVehicleSetting4StatusNotification();
                    cmdList.add(cpucmd);

                } else if (vehicleModelValue == VsmServiceInterfaceConstants.VehicleModel.PROMASTER) {

                    cpucmd = new IpcVehicleSetting4StatusNotification();
                    cmdList.add(cpucmd);

                } else {
                    mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SRV_GET_CMD_LIST_VEHICLE_MODEL_VAL,
                         vehicleModelValue);
                }


                if (vehicleModelValue == VsmServiceInterfaceConstants.VehicleModel.D_UV) {
                    cpucmd = new ClimateBcmStatusNotification();
                    cmdList.add(cpucmd);
                }
            }
        }

        exitLog();
        return cmdList;
    }

    /**
     * @param data : Data byte array of BHBCM1.
     * @brief Method to check the Operation Mode
     */
    private void bcm1StatusNotificationHandling(byte[] data) {
        entryLog();
        int operationModeStatus = data[EtServiceConstants.OPERATION_MODE_STATUS_POSITION];

        if (operationModeStatus == EtServiceConstants.OperationModeStatus.IGNITION_OFF || operationModeStatus
            == EtServiceConstants.OperationModeStatus.IGNITION_ACC || operationModeStatus
            == EtServiceConstants.OperationModeStatus.IGNITION_PRE_ACC || operationModeStatus
            == EtServiceConstants.OperationModeStatus.IGNITION_PRE_OFF) {
            notifyData(EtServiceConstants.EtCpuComKindConstants.WORKING_CONDITION, false);
            notifyData(TripServiceConstants.TripCpuComKindConstants.WORKING_CONDITION, false);
            notifyData(VsmServiceConstants.VsmCpuComKindConstants.WORKING_CONDITION, false);
        } else if (operationModeStatus == EtServiceConstants.OperationModeStatus.IGNITION_ON || operationModeStatus
            == EtServiceConstants.OperationModeStatus.IGNITION_PRE_START || operationModeStatus
            == EtServiceConstants.OperationModeStatus.IGNITION_START || operationModeStatus
            == EtServiceConstants.OperationModeStatus.IGNITION_CRANKING || operationModeStatus
            == EtServiceConstants.OperationModeStatus.IGNITION_ON_ENG_ON) {
            notifyData(EtServiceConstants.EtCpuComKindConstants.WORKING_CONDITION, true);
            notifyData(TripServiceConstants.TripCpuComKindConstants.WORKING_CONDITION, true);
            notifyData(VsmServiceConstants.VsmCpuComKindConstants.WORKING_CONDITION, true);
        } else {
            mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SRV_BCM1_STATUS_NOTIFICATION, operationModeStatus);
        }
        exitLog();
    }

    /**
     * @param data : Data byte system state status change.
     * @brief Method to check the system state status
     */
    private void handleSystemState(byte data) {
        int systemStateStatus = data;
        notifyData(HvacServiceConstants.HvacCpuComKindConstants.SYSTEM_STATE_STATUS, systemStateStatus);
    }

    /**
     * @param data : Data byte array of Interaction status change.
     * @brief Method to check the Operation Mode
     */
    private void interactionStatusHandling(byte[] data) {
        entryLog();
        int operationModeStatus = data[EtServiceConstants.IGNITION_STATUS_POSITION];
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SRV_INTERACTION_STATUS_HANDLING, operationModeStatus);
        if (mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
            == VsmServiceInterfaceConstants.VehicleModel.BEV
            || mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
            == VsmServiceInterfaceConstants.VehicleModel.COMPASS
            || mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
            == VsmServiceInterfaceConstants.VehicleModel.RENEGADE
            || mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
            == VsmServiceInterfaceConstants.VehicleModel.TORO_MCA
            || mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
            == VsmServiceInterfaceConstants.VehicleModel.TIPO
            || mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
            == VsmServiceInterfaceConstants.VehicleModel.B_UV
            || mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
            == VsmServiceInterfaceConstants.VehicleModel.FASTBACK
            || mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
            == VsmServiceInterfaceConstants.VehicleModel.D_UV) {
            notifyData(ComfortSeatServiceConstants.ComfortSeatCpuComKindConstants
                .WORKING_CONDITION, operationModeStatus);
            checkIgnConditionForSendingTelematicSignals(operationModeStatus);
            if (mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
                == VsmServiceInterfaceConstants.VehicleModel.BEV) {
                if (operationModeStatus == EtServiceConstants.OperationModeStatus.IGNITION_ON || operationModeStatus
                    == EtServiceConstants.OperationModeStatus.IGNITION_START || operationModeStatus
                    == EtServiceConstants.OperationModeStatus.IGNITION_ON_ENG_ON) {
                    SettingDataSource.getInstance().updateWorkingCondition(VsmServiceInterfaceConstants
                        .WorkingConditionStatus.VALID);
                    notifyData(VsmServiceConstants.VsmCpuComKindConstants.WORKING_CONDITION, true);

                } else if (operationModeStatus != EtServiceConstants.OperationModeStatus.SNA) {
                    SettingDataSource.getInstance().updateWorkingCondition(VsmServiceInterfaceConstants
                        .WorkingConditionStatus.INVALID);
                    notifyData(VsmServiceConstants.VsmCpuComKindConstants.WORKING_CONDITION, false);
                } else {
                    mLoggerInstance.info(VehicleServiceLogId.CPUCOM_OPERATION_MODE_SNA);
                }
            } else if (mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
                == VsmServiceInterfaceConstants.VehicleModel.PROMASTER) {
                if (operationModeStatus == EtServiceConstants.OperationModeStatus.IGNITION_ON || operationModeStatus
                    == EtServiceConstants.OperationModeStatus.IGNITION_START || operationModeStatus
                    == EtServiceConstants.OperationModeStatus.IGNITION_ON_ENG_ON) {
                    SettingDataSource.getInstance().updateWorkingCondition(VsmServiceInterfaceConstants
                        .WorkingConditionStatus.VALID);
                    notifyData(VsmServiceConstants.VsmCpuComKindConstants.WORKING_CONDITION, true);
                } else if (operationModeStatus != EtServiceConstants.OperationModeStatus.SNA) {
                    SettingDataSource.getInstance().updateWorkingCondition(VsmServiceInterfaceConstants
                        .WorkingConditionStatus.INVALID);
                    notifyData(VsmServiceConstants.VsmCpuComKindConstants.WORKING_CONDITION, false);
                } else {
                    mLoggerInstance.info(VehicleServiceLogId.CPUCOM_OPERATION_MODE_SNA);
                }
            } else {
                if (operationModeStatus == EtServiceConstants.OperationModeStatus.IGNITION_ON || operationModeStatus
                    == EtServiceConstants.OperationModeStatus.IGNITION_START || operationModeStatus
                    == EtServiceConstants.OperationModeStatus.IGNITION_ON_ENG_ON || operationModeStatus
                    == EtServiceConstants.OperationModeStatus.IGNITION_PRE_START || operationModeStatus
                    == EtServiceConstants.OperationModeStatus.IGNITION_CRANKING) {
                    SettingDataSource.getInstance().updateWorkingCondition(VsmServiceInterfaceConstants
                        .WorkingConditionStatus.VALID);
                    notifyData(VsmServiceConstants.VsmCpuComKindConstants.WORKING_CONDITION, true);
                } else if (operationModeStatus != EtServiceConstants.OperationModeStatus.SNA) {
                    SettingDataSource.getInstance().updateWorkingCondition(VsmServiceInterfaceConstants
                        .WorkingConditionStatus.INVALID);
                    notifyData(VsmServiceConstants.VsmCpuComKindConstants.WORKING_CONDITION, false);
                } else {
                    mLoggerInstance.info(VehicleServiceLogId.CPUCOM_OPERATION_MODE_SNA);
                }
            }
            if (operationModeStatus == EtServiceConstants.OperationModeStatus.IGNITION_ON || operationModeStatus
                == EtServiceConstants.OperationModeStatus.IGNITION_START || operationModeStatus
                == EtServiceConstants.OperationModeStatus.IGNITION_ON_ENG_ON || operationModeStatus
                == EtServiceConstants.OperationModeStatus.IGNITION_PRE_START || operationModeStatus
                == EtServiceConstants.OperationModeStatus.IGNITION_CRANKING) {
                notifyData(TripServiceConstants.TripCpuComKindConstants.WORKING_CONDITION, true);
            } else if (operationModeStatus != EtServiceConstants.OperationModeStatus.SNA) {
                notifyData(TripServiceConstants.TripCpuComKindConstants.WORKING_CONDITION, false);
            } else {
                mLoggerInstance.info(VehicleServiceLogId.CPUCOM_OPERATION_MODE_SNA);
            }
            if (operationModeStatus == EtServiceConstants.OperationModeStatus.IGNITION_ON || operationModeStatus
                == EtServiceConstants.OperationModeStatus.IGNITION_START || operationModeStatus
                == EtServiceConstants.OperationModeStatus.IGNITION_ON_ENG_ON || operationModeStatus
                == EtServiceConstants.OperationModeStatus.IGNITION_PRE_START || operationModeStatus
                == EtServiceConstants.OperationModeStatus.IGNITION_CRANKING) {
                notifyData(EtServiceConstants.EtCpuComKindConstants.WORKING_CONDITION, true);
            } else {
                notifyData(EtServiceConstants.EtCpuComKindConstants.WORKING_CONDITION, false);
            }

            if (operationModeStatus == EtServiceConstants.OperationModeStatus.IGNITION_OFF || operationModeStatus
                == EtServiceConstants.OperationModeStatus.IGNITION_ON || operationModeStatus
                == EtServiceConstants.OperationModeStatus.IGNITION_START || operationModeStatus
                == EtServiceConstants.OperationModeStatus.IGNITION_ON_ENG_ON) {
                notifyData(VsmServiceConstants.VsmCpuComKindConstants.POWER_LEVEL_WORKING_CONDITION, false);
            } else {
                notifyData(VsmServiceConstants.VsmCpuComKindConstants.POWER_LEVEL_WORKING_CONDITION, true);
            }
        } else if (mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
            == VsmServiceInterfaceConstants.VehicleModel.DUCATO) {
            checkIgnConditionForSendingTelematicSignals(operationModeStatus);
            if (operationModeStatus == EtServiceConstants.OperationModeStatus.IGNITION_ON || operationModeStatus
                == EtServiceConstants.OperationModeStatus.IGNITION_START || operationModeStatus
                == EtServiceConstants.OperationModeStatus.IGNITION_ON_ENG_ON) {
                notifyData(EtServiceConstants.EtCpuComKindConstants.WORKING_CONDITION, true);
                notifyData(TripServiceConstants.TripCpuComKindConstants.WORKING_CONDITION, true);
                SettingDataSource.getInstance().updateWorkingCondition(VsmServiceInterfaceConstants
                    .WorkingConditionStatus.VALID);
                notifyData(VsmServiceConstants.VsmCpuComKindConstants.WORKING_CONDITION, true);
            } else {
                notifyData(EtServiceConstants.EtCpuComKindConstants.WORKING_CONDITION, false);
                notifyData(TripServiceConstants.TripCpuComKindConstants.WORKING_CONDITION, false);
                if (operationModeStatus != EtServiceConstants.OperationModeStatus.SNA) {
                    SettingDataSource.getInstance().updateWorkingCondition(VsmServiceInterfaceConstants
                        .WorkingConditionStatus.INVALID);
                    notifyData(VsmServiceConstants.VsmCpuComKindConstants.WORKING_CONDITION, false);
                }
            }
        } else if (mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
            == VsmServiceInterfaceConstants.VehicleModel.PROMASTER) {
            checkIgnConditionForSendingTelematicSignals(operationModeStatus);
            if (operationModeStatus == EtServiceConstants.OperationModeStatus.IGNITION_ON
                || operationModeStatus == EtServiceConstants.OperationModeStatus.IGNITION_START
                || operationModeStatus == EtServiceConstants.OperationModeStatus.IGNITION_ON_ENG_ON) {
                notifyData(EtServiceConstants.EtCpuComKindConstants.WORKING_CONDITION, true);
                notifyData(TripServiceConstants.TripCpuComKindConstants.WORKING_CONDITION, true);
            } else {
                notifyData(EtServiceConstants.EtCpuComKindConstants.WORKING_CONDITION, false);
                notifyData(TripServiceConstants.TripCpuComKindConstants.WORKING_CONDITION, false);
            }
        } else if (mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
            == VsmServiceInterfaceConstants.VehicleModel.HDCC
            || (mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
            == VsmServiceInterfaceConstants.VehicleModel.DT && !mUtil.isDT25())
            || mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
            == VsmServiceInterfaceConstants.VehicleModel.DS
            || mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
            == VsmServiceInterfaceConstants.VehicleModel.RU) {
            if (operationModeStatus == EtServiceConstants.CmdIgnStsPNet.IGN_RUN) {
                notifyData(EtServiceConstants.EtCpuComKindConstants.WORKING_CONDITION, true);
                SettingDataSource.getInstance().updateWorkingCondition(VsmServiceInterfaceConstants
                    .WorkingConditionStatus.VALID);
                notifyData(VsmServiceConstants.VsmCpuComKindConstants.WORKING_CONDITION, true);
            } else if (operationModeStatus != EtServiceConstants.CmdIgnStsPNet.SNA) {
                notifyData(EtServiceConstants.EtCpuComKindConstants.WORKING_CONDITION, false);
                SettingDataSource.getInstance().updateWorkingCondition(VsmServiceInterfaceConstants
                    .WorkingConditionStatus.INVALID);
                notifyData(VsmServiceConstants.VsmCpuComKindConstants.WORKING_CONDITION, false);
            } else {
                mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_SRV_INTERACTION_STATUS_HANDLING_SNA);
            }
        } else {
            mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_SRV_INTERACTION_STATUS_INVALID);
        }

        if (operationModeStatus == EtServiceConstants.OperationModeStatus.IGNITION_OFF || operationModeStatus
            == EtServiceConstants.OperationModeStatus.IGNITION_ON || operationModeStatus
            == EtServiceConstants.OperationModeStatus.IGNITION_ON_ENG_ON || operationModeStatus
            == EtServiceConstants.OperationModeStatus.IGNITION_PRE_OFF) {
            notifyData(HvacServiceConstants.HvacCpuComKindConstants.WORKING_CONDITION, true);
        } else {
            notifyData(HvacServiceConstants.HvacCpuComKindConstants.WORKING_CONDITION, false);
        }

        notifyData(HvacServiceConstants.HvacCpuComKindConstants.WORKING_CONDITION, operationModeStatus);

        handleSystemState(data[EtServiceConstants.SYSTEM_STATE_STATUS_POSITION]);

        exitLog();
    }

    /**
     * @param data : Data byte array of Operation Mode status change.
     * @brief Method to check the Operation Mode
     */
    private void cbcI4StatusNotificationHandling(byte[] data) {
        entryLog();
        mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_SRV_CBC_I4_STATUS_NOTI_HANDLING);
        int operationModeStatus = data[VsmServiceConstants.ZERO_INDEX];
        mLoggerInstance.warn(ComfortSeatServiceLogId.COMFORT_SEAT_SERVICE_CBC_I4, operationModeStatus);
        notifyData(ComfortSeatServiceConstants.ComfortSeatCpuComKindConstants.WORKING_CONDITION, operationModeStatus);
        if (operationModeStatus == EtServiceConstants.CmdIgnStsPNet.IGN_RUN) {
            TraceLog.log(ComfortSeatServiceConstants.COMFORT_SEAT_TAG, "cbcI4StatusNotificationhandling" + data);
            mWorkingCondition = true;
            notifyData(VsmServiceConstants.VsmCpuComKindConstants.WORKING_CONDITION, true);
            notifyData(EtServiceConstants.EtCpuComKindConstants.WORKING_CONDITION, true);
            notifyData(HvacServiceConstants.HvacCpuComKindConstants.WORKING_CONDITION, true);
        } else {
            TraceLog.log(ComfortSeatServiceConstants.COMFORT_SEAT_TAG, "cbcI4StatusNotificationhandling" + data);
            mWorkingCondition = false;
            if (operationModeStatus != EtServiceConstants.CmdIgnStsPNet.SNA) {
                mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_SRV_CBC_I4_STATUS_NOTI_HANDLING_ELSE);
                notifyData(VsmServiceConstants.VsmCpuComKindConstants.WORKING_CONDITION, false);
                notifyData(EtServiceConstants.EtCpuComKindConstants.WORKING_CONDITION, false);
                notifyData(HvacServiceConstants.HvacCpuComKindConstants.WORKING_CONDITION, false);
            } else {
                mLoggerInstance.info(VehicleServiceLogId.CPUCOM_OPERATION_MODE_SNA);
            }
        }
        if (data.length > VsmServiceConstants.FIRST_INDEX && data[VsmServiceConstants.FIRST_INDEX]
            != VsmServiceConstants.DEFAULT_BYTE_VALUE_FF) {
            mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SRV_CPU_COM_MANAGER_TEEN_KEY,
                    (int) data[VsmServiceInterfaceConstants.FIRST_INDEX]);
            notifyData(VsmServiceConstants.VsmCpuComKindConstants.CBC_I4, data);
        } else {
            mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_SRV_TEEN_KEY_SIGNAL_LESS_THAN_TWO);
        }
        notifyThirdRowHeadRestPower(operationModeStatus);
        exitLog();
    }

    /**
     * @param data : Data byte array of Operation Mode status change.
     * @brief Method to check the Operation Mode
     */
    private void bcmFd10StatusNotificationHandling(byte[] data) {
        entryLog();
        int operationModeStatus = data[VsmServiceConstants.ZERO_INDEX];
        if (operationModeStatus == EtServiceConstants.CmdIgnSts.RUN) {
            TraceLog.log(VehicleServiceConstants.TAG, "bcmFd10StatusNotificationHandling" + operationModeStatus);
            notifyData(VsmServiceConstants.VsmCpuComKindConstants.TRAILER_WORKING_CONDITION, true);
        } else {
            TraceLog.log(VehicleServiceConstants.TAG, "bcmFd10StatusNotificationHandling" + operationModeStatus);
            if (operationModeStatus != EtServiceConstants.CmdIgnSts.SNA) {
                notifyData(VsmServiceConstants.VsmCpuComKindConstants.TRAILER_WORKING_CONDITION, false);

            } else {
                mLoggerInstance.info(VehicleServiceLogId.CPUCOM_OPERATION_MODE_SNA);
            }
        }
    }

    /**
     * @param powerModeStatus :power mode status
     */
    private void notifyThirdRowHeadRestPower(int powerModeStatus) {
        if (mUtil.isPNetArchitecture()) {
            if (VehicleControlsValue.getInstance()
                .getControlValue().get(VsmServiceInterfaceConstants
                    .Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST_ACC_DELAY) == null) {
                VehicleControlsValue
                    .getInstance()
                    .getControlValue()
                    .put(VsmServiceInterfaceConstants
                        .Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST_ACC_DELAY, VehicleServiceConstants.INVALID_VALUE);
            }

            int accDelayStatus = VehicleControlsValue.getInstance()
                .getControlValue().get(VsmServiceInterfaceConstants.Kind
                    .VEHICLE_CONTROLS_THIRD_ROW_HEADREST_ACC_DELAY);
            mLoggerInstance.info(VehicleServiceLogId
                .VEHICLE_SRV_NOTIFY_THIRD_ROW_HEAD_REST_POWER_ACC_DEL, accDelayStatus);
            mLoggerInstance.info(VehicleServiceLogId
                .VEHICLE_SRV_NOTIFY_THIRD_ROW_HEAD_REST_POWER_MODE_STAT, powerModeStatus);
            if ((accDelayStatus == VsmServiceConstants.FIRST_INDEX
                && powerModeStatus == EtServiceConstants.CmdIgnStsPNet.IGN_LK)
                || powerModeStatus == EtServiceConstants.CmdIgnStsPNet.IGN_OFF_ACC
                || powerModeStatus == EtServiceConstants.CmdIgnStsPNet.IGN_RUN) {
                VehicleControlsValue
                    .getInstance()
                    .getControlValue()
                    .put(VsmServiceInterfaceConstants.Kind
                            .VEHICLE_CONTROLS_THIRD_ROW_HEADREST_WORKING_CONDITION,
                        VehicleServiceConstants.INITIAL_VALUE_ONE);
                notifyData(VsmServiceInterfaceConstants.Kind
                        .VEHICLE_CONTROLS_THIRD_ROW_HEADREST_WORKING_CONDITION,
                    VehicleServiceConstants.INITIAL_VALUE_ONE);

            } else if ((accDelayStatus == VsmServiceConstants.ZERO_INDEX
                && powerModeStatus == EtServiceConstants.CmdIgnStsPNet.IGN_LK)
                || powerModeStatus == EtServiceConstants.CmdIgnStsPNet.IGN_START) {
                VehicleControlsValue
                    .getInstance()
                    .getControlValue()
                    .put(VsmServiceInterfaceConstants.Kind
                            .VEHICLE_CONTROLS_THIRD_ROW_HEADREST_WORKING_CONDITION,
                        VehicleServiceConstants.ZERO_INDEX);
                notifyData(VsmServiceInterfaceConstants.Kind
                        .VEHICLE_CONTROLS_THIRD_ROW_HEADREST_WORKING_CONDITION,
                    VehicleServiceConstants.ZERO_INDEX);
            } else {
                TraceLog.log("notifyThirdRowHeadRestPower_accDel " + accDelayStatus
                    + " powerModeStatus " + powerModeStatus);
            }
            TraceLog.log("ThirdRowHeadRest working" + VehicleControlsValue.getInstance()
                .getControlValue().get(VsmServiceInterfaceConstants.Kind
                    .VEHICLE_CONTROLS_THIRD_ROW_HEADREST_WORKING_CONDITION));
            TraceLog.log("ThirdRowHeadRest delay" + VehicleControlsValue.getInstance()
                .getControlValue().get(VsmServiceInterfaceConstants.Kind
                    .VEHICLE_CONTROLS_THIRD_ROW_HEADREST_ACC_DELAY));
            TraceLog.log("ThirdRowHeadRest" + VehicleControlsValue.getInstance()
                .getControlValue().get(VsmServiceInterfaceConstants.Kind
                    .VEHICLE_CONTROLS_THIRD_ROW_HEADREST));
        } else {
            TraceLog.log(" powerModeStatus " + powerModeStatus);
            if (powerModeStatus == VehicleControlServiceConstants.CmdIgnStsWl.IGN_LK
                || powerModeStatus == VehicleControlServiceConstants.CmdIgnStsWl.IGN_OFF_ACC
                || powerModeStatus == VehicleControlServiceConstants.CmdIgnStsWl.IGN_RUN) {
                VehicleControlsValue
                    .getInstance()
                    .getControlValue()
                    .put(VsmServiceInterfaceConstants.Kind
                            .VEHICLE_CONTROLS_THIRD_ROW_HEAD_REST_WORKING_CONDITION,
                        VehicleServiceConstants.INITIAL_VALUE_ONE);
                notifyData(VsmServiceInterfaceConstants.Kind
                    .VEHICLE_CONTROLS_THIRD_ROW_HEAD_REST_WORKING_CONDITION,
                    VehicleServiceConstants.INITIAL_VALUE_ONE);
            } else if (powerModeStatus == VehicleControlServiceConstants.CmdIgnStsWl.IGN_START) {
                VehicleControlsValue.getInstance()
                    .getControlValue()
                    .put(VsmServiceInterfaceConstants.Kind
                        .VEHICLE_CONTROLS_THIRD_ROW_HEAD_REST_WORKING_CONDITION,
                        VehicleServiceConstants.ZERO_INDEX);
                notifyData(VsmServiceInterfaceConstants.Kind
                    .VEHICLE_CONTROLS_THIRD_ROW_HEAD_REST_WORKING_CONDITION,
                    VehicleServiceConstants.ZERO_INDEX);
            } else {
                TraceLog.log(Log.WARN, VehicleControlServiceConstants.TAG, "powerModeStatus "
                    + powerModeStatus);
            }
        }
    }


    private void notifyThirdRowHeadRest(int accDelay) {
        TraceLog.log("notifyThirdRowHeadRestPower_accDelayStatus_Main " + accDelay);
        int powerStatus = VehicleControlsValue
            .getInstance()
            .getControlValue()
            .get(VsmServiceInterfaceConstants
                .Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST_WORKING_CONDITION);
        VehicleControlsValue
            .getInstance()
            .getControlValue()
            .put(VsmServiceInterfaceConstants
                .Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST_ACC_DELAY, accDelay);
        notifyThirdRowHeadRestPower(powerStatus);

    }

    /**
     * @param operationModeStatus : Ignition Status
     * @brief Member variable to check Ignition condition for Renegade
     */
    private void checkIgnConditionForSendingTelematicSignals(int operationModeStatus) {
        entryLog();
        mLoggerInstance.info(VehicleServiceLogId.VSM_CHECK_IGN, operationModeStatus);
        switch (operationModeStatus) {
            case EtServiceConstants.OperationModeStatus.IGNITION_OFF:
                mIsIgnOff = true;
                mIsIgnOnReceived = false;
                break;
            case EtServiceConstants.OperationModeStatus.IGNITION_ON:
            case EtServiceConstants.OperationModeStatus.IGNITION_ON_ENG_ON:
                if (mIsIgnOff || !mIsIgnOnReceived) {
                    getVsmNotificationBasedOnVehicleModel();
                    sendTelematicSignals();
                    TraceLog.log(Log.INFO, VsmServiceConstants.TAG,
                        "checkIgnConditionForSendingTelematicSignals " + operationModeStatus);
                    mIsIgnOnReceived = true;
                } else {
                    TraceLog.log(Log.INFO, VsmServiceConstants.TAG,
                        "Previous ignition status was not OFF");
                }
                break;
            default:
                TraceLog.log(Log.INFO, VsmServiceConstants.TAG, "Ignition status-" + operationModeStatus);
                break;
        }
        exitLog();
    }

    /**
     * @brief Member variable to Send Telematic signal based on vehicle model
     */
    private void sendTelematicSignals() {
        int modelYear = mUtil.getModelYear();
        if (mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
            == VsmServiceInterfaceConstants.VehicleModel.BEV
            || mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
            == VsmServiceInterfaceConstants.VehicleModel.DUCATO
            || mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
            == VsmServiceInterfaceConstants.VehicleModel.TIPO) {
            mLoggerInstance.info(VehicleServiceLogId.VSM_CHECK_IGN_ON_TELEMATIC_SIGNAL3_4_TRUE);
            mSendTelematic3SignalStatus = true;
            mSendTelematic4SignalStatus = true;
        } else if ((mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
            == (VsmServiceInterfaceConstants.VehicleModel.RENEGADE))
            && (modelYear >= VsmServiceInterfaceConstants.ModelYear.TWENTYTWO)) {
            mLoggerInstance.info(VehicleServiceLogId.VSM_CHECK_IGN_ON_TELEMATIC_SIGNAL3_TRUE);
            mLoggerInstance.info(VehicleServiceLogId.VSM_CHECK_IGN_ON_TELEMATIC_SIGNAL2_TRUE);
            mSendTelematic2SignalStatus = true;
            mSendTelematic3SignalStatus = true;
        } else if (mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
            == VsmServiceInterfaceConstants.VehicleModel.RENEGADE) {
            mLoggerInstance.info(VehicleServiceLogId.VSM_CHECK_IGN_ON_TELEMATIC_SIGNAL2_TRUE);
            mSendTelematic2SignalStatus = true;
        } else {
            mLoggerInstance.info(VehicleServiceLogId.VSM_CHECK_IGN_ON_TELEMATIC_SIGNAL_NOT_REQUIRED);
            TraceLog.log(Log.INFO, VsmServiceConstants.TAG, "sendTelematic signal not required");
        }
    }

    /**
     * @return boolean : status
     * @brief Method to get the status to send Telematic2 Req
     */
    public boolean getTelematic2SendReqStatus() {
        entryLog();
        exitLog();
        mLoggerInstance.info(VehicleServiceLogId.VSM_GET_TELEMATIC2_REQ_STATUS, mSendTelematic2SignalStatus);
        return mSendTelematic2SignalStatus;
    }

    /**
     * @brief Method needs to be called after sending Telematic setting 2
     */
    public void telematic2SendReqSent() {
        entryLog();
        mLoggerInstance.info(VehicleServiceLogId.VSM_TELEMATIC2_REQ_SENT);
        mSendTelematic2SignalStatus = false;
        mIsIgnOff = false;
        exitLog();
    }

    /**
     * @return boolean : status
     * @brief Method to get the status to send Telematic3 Req
     */
    public boolean getTelematic3SendReqStatus() {
        entryLog();
        exitLog();
        mLoggerInstance.info(VehicleServiceLogId.VSM_GET_TELEMATIC3_REQ_STATUS, mSendTelematic3SignalStatus);
        return mSendTelematic3SignalStatus;
    }

    /**
     * @brief Method needs to be called after sending Telematic setting 3
     */
    public void telematic3SendReqSent() {
        entryLog();
        mLoggerInstance.info(VehicleServiceLogId.VSM_TELEMATIC3_REQ_SENT);
        mSendTelematic3SignalStatus = false;
        mIsIgnOff = false;
        exitLog();
    }

    /**
     * @return boolean : status
     * @brief Method to get the status to send Telematic4 Req
     */
    public boolean getTelematic4SendReqStatus() {
        entryLog();
        exitLog();
        mLoggerInstance.info(VehicleServiceLogId.VSM_GET_TELEMATIC4_REQ_STATUS, mSendTelematic4SignalStatus);
        return mSendTelematic4SignalStatus;
    }

    /**
     * @brief Method needs to be called after sending Telematic setting 4
     */
    public void telematic4SendReqSent() {
        entryLog();
        mLoggerInstance.info(VehicleServiceLogId.VSM_TELEMATIC4_REQ_SENT);
        mSendTelematic4SignalStatus = false;
        mIsIgnOff = false;
        exitLog();
    }

    /**
     * @param data : Data byte array of BHBCM2.
     * @brief Method to check the Operation Mode
     */
    private void bcm2StatusNotificationHandling(byte[] data) {
        entryLog();
        int operationModeStatus = data[EtServiceConstants.CMD_IGNITION_STATUS_POSITION];
        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
            "VS bcm2StatusNotificationHandling 8588 : " + operationModeStatus);
        notifyData(ComfortSeatServiceConstants.ComfortSeatCpuComKindConstants
            .WORKING_CONDITION, operationModeStatus);
        if (operationModeStatus == EtServiceConstants.CmdIgnSts.RUN) {
            SettingDataSource.getInstance().updateWorkingCondition(VsmServiceInterfaceConstants
                .WorkingConditionStatus.VALID);
            notifyData(TripServiceConstants.TripCpuComKindConstants.WORKING_CONDITION, true);
            notifyData(VsmServiceConstants.VsmCpuComKindConstants.WORKING_CONDITION, true);
            notifyData(VsmServiceConstants.VsmCpuComKindConstants.EPB_WORKING_CONDITION, true);
        } else {
            notifyData(TripServiceConstants.TripCpuComKindConstants.WORKING_CONDITION, false);
            notifyData(VsmServiceConstants.VsmCpuComKindConstants.EPB_WORKING_CONDITION, false);
            if (operationModeStatus != EtServiceConstants.CmdIgnSts.SNA) {
                SettingDataSource.getInstance().updateWorkingCondition(VsmServiceInterfaceConstants
                    .WorkingConditionStatus.INVALID);
                notifyData(VsmServiceConstants.VsmCpuComKindConstants.WORKING_CONDITION, false);
            } else {
                mLoggerInstance.info(VehicleServiceLogId.CPUCOM_OPERATION_MODE_SNA);
            }
        }

        if (operationModeStatus == EtServiceConstants.OperationModeStatus.IGNITION_OFF || operationModeStatus
            == EtServiceConstants.OperationModeStatus.IGNITION_ON || operationModeStatus
            == EtServiceConstants.OperationModeStatus.IGNITION_START || operationModeStatus
            == EtServiceConstants.OperationModeStatus.IGNITION_ON_ENG_ON) {
            notifyData(VsmServiceConstants.VsmCpuComKindConstants.POWER_LEVEL_WORKING_CONDITION, false);
        } else {
            notifyData(VsmServiceConstants.VsmCpuComKindConstants.POWER_LEVEL_WORKING_CONDITION, true);
        }

        notifyThirdRowHeadRestPower(operationModeStatus);
        exitLog();
    }

    /**
     * @param data : BhBcm2 data.
     * @brief Method to set external temperature value
     */
    private void setTemperatureValue(byte[] data) {
        entryLog();
        // The below notifyData is for Comfort Seat service.
        notifyData(ComfortSeatServiceConstants.ComfortSeatCpuComKindConstants
            .BH_BCM2_NOTIFICATION, data);
        int vehicleModelValue = mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL);
        if (vehicleModelValue != VsmServiceInterfaceConstants.VehicleModel.G_CHEROKEE
                && !mUtil.isDT25()) {

            if (data.length == EtServiceConstants.BH_BCM2_DATA_LENGTH) {

                if ((data[EtServiceConstants.EXT_TEMP_FAIL_STATUS])
                    == EtServiceConstants.EXT_TEMP_FAIL_STATUS_PRESENT) {
                    mBhBcm2Response.setExternalTemperatureCelsiusValue(
                        EtServiceInterfaceConstants.INVALID_EXT_TEMP_VALUE);
                    mBhBcm2Response.setExternalTemperatureFahrenheitValue(
                        EtServiceInterfaceConstants
                            .INVALID_EXT_TEMP_VALUE);

                    mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_EXTERNALTEMPERATUREFAILSTS_PRESENT);
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "setData Temp Fail Status Present");
                } else {
                    mBhBcm2Response.setData(data);
                }

            } else {
                mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_SERVICE_INVALID_LENGTH, data.length);
            }

            notifyData(EtServiceConstants.EtCpuComKindConstants.ET_VALUE_C,
                mBhBcm2Response.getExternalTemperatureCelsiusValue());
            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "notifyData Temp C value "
                + mBhBcm2Response.getExternalTemperatureCelsiusValue());
            notifyData(EtServiceConstants.EtCpuComKindConstants.ET_VALUE_F,
                mBhBcm2Response.getExternalTemperatureFahrenheitValue());
            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "notifyData Temp F value "
                + mBhBcm2Response.getExternalTemperatureFahrenheitValue());
        }
        exitLog();
    }

    /**
     * @param data : BcmFd10 data.
     * @brief Method to set external temperature value
     */
    private void setBcmFd10TemperatureValue(byte[] data) {
        entryLog();
        if (PropertyValueConstant.getInstance().getProprtyValue().containsKey(
            VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)) {

            int vehicleModelValue = PropertyValueConstant.getInstance().getProprtyValue().get(
                VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL);
            if (vehicleModelValue == VsmServiceInterfaceConstants.VehicleModel.G_CHEROKEE
                    || mUtil.isDT25()) {

                if (((int) data[EtServiceConstants.CMD_IGN_STATUS_POSITION])
                    != EtServiceConstants.CmdIgnSts.RUN) {
                    mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_BCMFD10_EXTERNAL_TEMP);
                    mBcmFd10Response.setExternalTemperatureCelsiusValue(
                        EtServiceInterfaceConstants.INVALID_EXT_TEMP_VALUE);
                    mBcmFd10Response.setExternalTemperatureFahrenheitValue(
                        EtServiceInterfaceConstants.INVALID_EXT_TEMP_VALUE);
                    notifyData(EtServiceConstants.EtCpuComKindConstants.WORKING_CONDITION, false);

                } else {
                    notifyData(EtServiceConstants.EtCpuComKindConstants.WORKING_CONDITION, true);
                    mBcmFd10Response.setData(data);
                }

                notifyData(EtServiceConstants.EtCpuComKindConstants.ET_VALUE_C,
                    mBcmFd10Response.getExternalTemperatureCelsiusValue());
                notifyData(EtServiceConstants.EtCpuComKindConstants.ET_VALUE_F,
                    mBcmFd10Response.getExternalTemperatureFahrenheitValue());

            }
        }

        exitLog();
    }

    /**
     * @param data : AMB_TEMP_DISP data.
     * @brief Method to set external temperature value
     */
    private void setAmbTempDispValue(byte[] data) {
        entryLog();

        if (!mWorkingCondition) {
            mBcmFd10Response.setExternalTemperatureCelsiusValue(
                EtServiceInterfaceConstants.INVALID_EXT_TEMP_VALUE);
            mBcmFd10Response.setExternalTemperatureFahrenheitValue(
                EtServiceInterfaceConstants.INVALID_EXT_TEMP_VALUE);

        } else {
            mBcmFd10Response.setData(data);
        }
        notifyData(EtServiceConstants.EtCpuComKindConstants.ET_VALUE_C,
            mBcmFd10Response.getExternalTemperatureCelsiusValue());
        notifyData(EtServiceConstants.EtCpuComKindConstants.ET_VALUE_F,
            mBcmFd10Response.getExternalTemperatureFahrenheitValue());

        exitLog();
    }

    /**
     * @param data : CbcVehicleStatus data.
     * @brief Method to set units as per the unit set selected
     */
    private void updateUnits(byte[] data) {
        entryLog();

        if (FeatureSetServiceManager.getInstance()
            .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.UNIT_SET)) {
            if (data.length > 0 && data[0] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF) {
                byte[] unitValue;
                switch (data[0]) {
                    case CpuComServiceConstants.UnitSet.US:
                        unitValue = new byte[]{
                            CpuComServiceConstants.ConsumptionUnit.MILES_PER_GALLON_US,
                            CpuComServiceConstants.DistanceUnit.MILES,
                            CpuComServiceConstants.PowerUnit.HP_US,
                            CpuComServiceConstants.SpeedUnitPNetId.MPH,
                            CpuComServiceConstants.TemperatureUnit.FAHRENHEIT,
                            CpuComServiceConstants.TorqueUnit.LB_FT,
                            CpuComServiceConstants.PressureUnit.PSI};
                        notifyData(VsmServiceConstants.VsmCpuComKindConstants.GW_LIN_C_I2_STATUS,
                            unitValue);
                        break;

                    case CpuComServiceConstants.UnitSet.METRIC:
                        unitValue = new byte[]{
                            CpuComServiceConstants.ConsumptionUnit.LITRES_PER_100KM,
                            CpuComServiceConstants.DistanceUnit.KM,
                            CpuComServiceConstants.PowerUnit.KW,
                            CpuComServiceConstants.SpeedUnitPNetId.KPH,
                            CpuComServiceConstants.TemperatureUnit.CELSIUS,
                            CpuComServiceConstants.TorqueUnit.NM,
                            CpuComServiceConstants.PressureUnit.BAR};
                        notifyData(VsmServiceConstants.VsmCpuComKindConstants.GW_LIN_C_I2_STATUS,
                            unitValue);
                        break;

                    default:
                        break;

                }
            }
        }

        exitLog();
    }

    /**
     * @param data : Byte array consisting CpuCom data
     * @brief Method to set Trip A details.
     */
    private void setDataTripA(byte[] data) {
        entryLog();
        TripResponseStructure tripResponseStructure = new TripResponseStructure(data);
        if (data != null && tripResponseStructure.isValidData(
            VsmServiceInterfaceConstants.TripId.TRIP_A_ID)) {
            if (data.length == TripServiceConstants.TRIP_DATA_LENGTH) {

                String[] tripAData = new String[]{tripResponseStructure.getAvgFuelConsumptionValue(),
                    tripResponseStructure.getAvgSpeedValue(), tripResponseStructure
                    .getPartialOdometerValue(), tripResponseStructure.getTravelTimeHourValue(),
                    tripResponseStructure.getTravelTimeMinuteValue(), tripResponseStructure
                    .getTravelTimeSecondValue()};

                notifyData(TripServiceConstants.TripCpuComKindConstants.TRIP_A, tripAData);
            }
        }
        exitLog();
    }

    /**
     * @param data : Byte array consisting CpuCom data
     * @brief Method to set Trip B details.
     */
    private void setDataTripB(byte[] data) {
        entryLog();
        TripResponseStructure tripResponseStructure = new TripResponseStructure(data);
        if (data != null && tripResponseStructure.isValidData(
            VsmServiceInterfaceConstants.TripId.TRIP_A_ID)) {
            if (data.length == TripServiceConstants.TRIP_DATA_LENGTH) {

                String[] tripBData = new String[]{tripResponseStructure.getAvgFuelConsumptionValue(),
                    tripResponseStructure.getAvgSpeedValue(), tripResponseStructure
                    .getPartialOdometerValue(), tripResponseStructure.getTravelTimeHourValue(),
                    tripResponseStructure.getTravelTimeMinuteValue(), tripResponseStructure
                    .getTravelTimeSecondValue()};

                notifyData(TripServiceConstants.TripCpuComKindConstants.TRIP_B, tripBData);
            }
        }
        exitLog();
    }

    /**
     * @param data : Byte array consisting CpuCom data
     * @brief Method to set Trip B details.
     */
    private void setDataCurrentTrip(byte[] data) {
        entryLog();
        TripResponseStructure tripResponseStructure = new TripResponseStructure(data);
        if (data != null && tripResponseStructure.isValidData(
            VsmServiceInterfaceConstants.TripId.TRIP_A_ID)) {
            if (data.length == TripServiceConstants.CURRENT_TRIP_DATA_LENGTH) {

                String[] currentTripData = new String[]{tripResponseStructure.getAutonomyDistanceValue(),
                    tripResponseStructure.getFuelConsumption1Value(), tripResponseStructure
                    .getFuelConsumption2Value(), tripResponseStructure.getFuelConsumption3Value(),
                    tripResponseStructure.getTotalOdometerValue()};

                notifyData(TripServiceConstants.TripCpuComKindConstants.TRIP_A_B, currentTripData);
            }
        }
        exitLog();
    }

    /**
     * @param data : Byte array consisting CpuCom data
     * @brief Method to set Trip B details.
     */
    private void setDataFuelTrip(byte[] data) {
        entryLog();
        TripResponseStructure tripResponseStructure = new TripResponseStructure(data);
        if (data != null && tripResponseStructure.isValidData(
            VsmServiceInterfaceConstants.TripId.FUEL_ID)) {
            if (data.length == TripServiceConstants.FUEL_TRIP_STRING_LENGTH) {

                String[] fuelTripData = new String[]{tripResponseStructure.getAutonomyDistanceValue(),
                    tripResponseStructure.getFuelConsumption1Value(), tripResponseStructure
                    .getFuelConsumption2Value(), tripResponseStructure.getFuelConsumption3Value(),
                    tripResponseStructure.getAvgFuelConsumptionValue(),
                    tripResponseStructure.getTotalOdometerValue()};

                notifyData(TripServiceConstants.TripCpuComKindConstants.FUEL_TRIP, fuelTripData);
            }
        }
        exitLog();
    }

    /**
     * @param kind : Kind constant.
     * @param data : CpuCom data.
     * @brief Interface to notify data.
     */
    private void notifyData(int kind, boolean data) {
        entryLog();
        if (mVehicleCpuComServiceListener != null) {
            for (int index = VehicleServiceConstants.DEFAULT_INT_VALUE;
                 index < mVehicleCpuComServiceListener.size(); index++) {
                mVehicleCpuComServiceListener.get(index).notifyData(kind, data);
            }
        } else {
            mLoggerInstance.debug(VehicleServiceLogId.VEHICLE_SERVICE_NULL_CPUCOM_NOTIFY_DATA);
        }
        exitLog();
    }

    /**
     * @param kind : Kind constant.
     * @param data : CpuCom data.
     * @brief Interface to notify data.
     */
    private void notifyData(int kind, int data) {
        entryLog();
        TraceLog.log("notifyData:Kind-" + kind + " Value: " + data);
        if (mVehicleCpuComServiceListener != null) {
            for (int index = VehicleServiceConstants.DEFAULT_INT_VALUE;
                 index < mVehicleCpuComServiceListener.size(); index++) {
                mVehicleCpuComServiceListener.get(index).notifyData(kind, data);
            }
        } else {
            mLoggerInstance.debug(VehicleServiceLogId.VEHICLE_SERVICE_NULL_LISTENER_RECEIVED);
        }
        exitLog();
    }

    /**
     * @param kind : Kind constant.
     * @param data : CpuCom data.
     * @brief Interface to notify data.
     */
    private void notifyData(int kind, String[] data) {
        entryLog();
        if (mVehicleCpuComServiceListener != null) {
            for (int index = VehicleServiceConstants.DEFAULT_INT_VALUE;
                 index < mVehicleCpuComServiceListener.size(); index++) {
                mVehicleCpuComServiceListener.get(index).notifyData(kind, data);
            }
        } else {
            mLoggerInstance.debug(VehicleServiceLogId.VEHICLE_SERVICE_NULL_CPU_COM_LISTENER);
        }
        exitLog();
    }

    /**
     * @param kind : Kind constant.
     * @param data : CpuCom data.
     * @brief Interface to notify data.
     */
    private void notifyData(int kind, byte[] data) {
        entryLog();
        if (mVehicleCpuComServiceListener != null) {
            for (int index = VehicleServiceConstants.DEFAULT_INT_VALUE;
                 index < mVehicleCpuComServiceListener.size(); index++) {
                mVehicleCpuComServiceListener.get(index).notifyData(kind, data);
            }
        } else {
            mLoggerInstance.debug(VehicleServiceLogId.VEHICLE_SERVICE_NULL_CPUCOM_SERVICE_LISTENER);
        }
        exitLog();
    }

}
