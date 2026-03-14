/*
 * COPYRIGHT (C) 2018, 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.scheduler;

import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.common.cpucom.CpuComException;
import com.mitsubishielectric.ahu.appservice.ota.common.cpucom.CpuComHelper;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.vcpu.CpuNotificationTask;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.vcpu.VCpuRecvCodes;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.vcpu.VCpuSendCodes;
import com.mitsubishielectric.ahu.appservice.ota.rb.OtaLog;
import com.mitsubishielectric.ahu.appservice.ota.rb.OtaWifiRBUpdateLog;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.FOTAStateMachine;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.SMMessage;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;

import java.util.GregorianCalendar;

public class UpdateScheduler {
    public static final int DIVISOR = 2000;

    // Retry settings for CpuCom commands
    private static final int CONFIRM_THE_SCHEDULE_UPDATE_RETRY_COUNT = 2;
    private static final long CONFIRM_THE_SCHEDULE_UPDATE_DELAY_MSEC = 3000L;

    private static final int COMMITING_SCHEDULE_OF_INSTALLATION_RETRY_COUNT = 2;
    private static final long COMMITING_SCHEDULE_OF_INSTALLATION_DELAY_MSEC = 3000L;
    // End of retry settings

    private final FOTAStateMachine mFOTAStateMachine;

    public UpdateScheduler(FOTAStateMachine stateMachine) {
        mFOTAStateMachine = stateMachine;
    }

    private final ICpuComServiceListener mScheduleUpdateListener = new ICpuComServiceListener.Stub() {
        @Override
        public void onReceiveCmd(CpuCommand cpuCommand) {
            OtaLog.d(OtaWifiRBUpdateLog.LogID.US_EXECUTE_SCHEDULE_UPDATE);
            mFOTAStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_INSTALLATION_RESCHEDULED_TIME_PASSED_VCPU);
        }
    };

    public void subscribeForExecuteScheduleUpdate() {
        CpuComHelper cpuComHelper = new CpuComHelper();
        CpuCommand scheduleUpdateCommand = cpuComHelper.createCpuCommand(
                VCpuSendCodes.EXECUTE_SCHEDULE_UPDATE_CMD,
                VCpuSendCodes.EXECUTE_SCHEDULE_UPDATE_SUB_CMD);
        CpuComManager.getInstance().subscribeCB(scheduleUpdateCommand, mScheduleUpdateListener);
    }

    public void unSubscribeFromExecuteScheduleUpdate() {
        CpuComHelper cpuComHelper = new CpuComHelper();
        CpuCommand scheduleUpdateCommand = cpuComHelper.createCpuCommand(
                VCpuSendCodes.EXECUTE_SCHEDULE_UPDATE_CMD,
                VCpuSendCodes.EXECUTE_SCHEDULE_UPDATE_SUB_CMD);
        CpuComManager.getInstance().unsubscribeCB(scheduleUpdateCommand, mScheduleUpdateListener);
    }

    public ConfirmScheduleUpdate confirmScheduleUpdate() {
        ConfirmScheduleUpdate result = ConfirmScheduleUpdate.UNEXPECTED_RESULT;
        CpuComHelper cpuComHelper = new CpuComHelper();
        CpuCommand sendCpuCommand = cpuComHelper.createCpuCommand(
                VCpuSendCodes.CONFIRM_THE_SCHEDULE_UPDATE_CMD,
                VCpuSendCodes.CONFIRM_THE_SCHEDULE_UPDATE_SUB_CMD);

        CpuCommand responseCpuCommand = cpuComHelper.createCpuCommand(
                VCpuRecvCodes.CONFIRM_THE_SCHEDULE_UPDATE_CMD,
                VCpuRecvCodes.CONFIRM_THE_SCHEDULE_UPDATE_SUB_CMD);

        try {
            CpuNotificationTask task = new CpuNotificationTask(sendCpuCommand, responseCpuCommand);

            CpuCommand respCommand = cpuComHelper.doWithRetry(task, "Confirm schedule update",
                                                 CONFIRM_THE_SCHEDULE_UPDATE_RETRY_COUNT,
                                                 CONFIRM_THE_SCHEDULE_UPDATE_DELAY_MSEC);

            // 0x00: The set time has not passed yet
            // 0x01: The set time has passed
            // 0xFF: Not scheduled
            switch(new Command_0x82_0x86(respCommand).mConfirmScheduleUpdate) {
            case 0x00:
                result = ConfirmScheduleUpdate.TIME_HAS_NOT_PASSED;
                break;
            case 0x01:
                result = ConfirmScheduleUpdate.TIME_HAS_PASSED;
                break;
            case (byte) 0xff:
                result = ConfirmScheduleUpdate.TIME_HAS_NOT_SCHEDULED;
                break;
            default:
                OtaLog.i(OtaWifiRBUpdateLog.LogID.US_CONFIRM_SCHEDULE_UPDATE, "default command");
                break;
            }
        } catch (CpuComException e) {
            OtaLog.w(OtaWifiRBUpdateLog.LogID.US_CPU_COM_EXCEPTION, e.toString());
        }
        OtaLog.d(OtaWifiRBUpdateLog.LogID.US_CONFIRM_SCHEDULE_UPDATE, result.toString());
        return result;
    }

    public void scheduleUpdate(GregorianCalendar calendar) {
        byte [] byteDate = toDataCommand(calendar);
        CpuComHelper cpuComHelper = new CpuComHelper();

        CpuCommand sendCpuCommand = cpuComHelper.createCpuCommand(
                VCpuSendCodes.COMMITTING_SCHEDULE_OF_INSTALLATION_CMD,
                VCpuSendCodes.COMMITTING_SCHEDULE_OF_INSTALLATION_SUB_CMD);

        CpuCommand responseCpuCommand = cpuComHelper.createCpuCommand(
                VCpuRecvCodes.COMMITTING_SCHEDULE_OF_INSTALLATION_CMD,
                VCpuRecvCodes.COMMITTING_SCHEDULE_OF_INSTALLATION_SUB_CMD);

        sendCpuCommand.data = byteDate;

        OtaLog.d(OtaWifiRBUpdateLog.LogID.US_SCHEDULE_UPDATE, MelcoPL.convertToString(calendar));

        try {
            CpuNotificationTask task = new CpuNotificationTask(sendCpuCommand, responseCpuCommand);

            CpuCommand respCommand = cpuComHelper.doWithRetry(task, "Schedule of installation",
                                                 COMMITING_SCHEDULE_OF_INSTALLATION_RETRY_COUNT,
                                                 COMMITING_SCHEDULE_OF_INSTALLATION_DELAY_MSEC);

            byte [] resultOfSchedule = {new Command_0x82_0x8B(respCommand).mComfirmScheduleInstallation};
            // 0x00: NG
            // 0x01: OK
            OtaLog.w(OtaWifiRBUpdateLog.LogID.US_SCHEDULE_UPDATE_RESULT, MelcoPL.byteToHexadecimalSTR(resultOfSchedule));
        } catch (CpuComException e) {
            OtaLog.w(OtaWifiRBUpdateLog.LogID.US_CPU_COM_EXCEPTION, e.toString());
        }
    }

    private byte [] toDataCommand(GregorianCalendar calendar) {
        byte[] data = new byte[5];

        data[0] = (byte)(calendar.get(GregorianCalendar.YEAR) % DIVISOR);
        // GregorianCalendar's months enumeration starts from 0
        // but VCPU [0x82, 0x0B] command expects (1..12) range for month value
        data[1] = (byte)(calendar.get(GregorianCalendar.MONTH) + 1);
        data[2] = (byte)calendar.get(GregorianCalendar.DAY_OF_MONTH);
        data[3] = (byte)calendar.get(GregorianCalendar.HOUR_OF_DAY);
        data[4] = (byte)calendar.get(GregorianCalendar.MINUTE);

        return data;
    }
}
