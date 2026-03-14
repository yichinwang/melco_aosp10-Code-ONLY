/*
 * COPYRIGHT (C) 2018, 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appservice.ota.rb.sm;

import java.util.Collections;
import java.util.concurrent.ConcurrentHashMap;
import java.util.HashMap;
import java.util.Map;

/**
 * State machine messages enumeration
 */
public enum SMMessage {
    SM_MESSAGE_B2D_DM_STARTED_UI(2),
    /*
     * SM_MESSAGE_B2D_DM_ERROR_UI
     *
     * arg1 contains DMA_VAR_ERROR value
     */
    SM_MESSAGE_B2D_DM_ERROR_UI(3),
    SM_MESSAGE_B2D_DM_COMPLETED_UI(4),
    SM_MESSAGE_B2D_DM_ABORTED_UI(5),
    SM_MESSAGE_B2D_SCOMO_END_UI(6),
    SM_MESSAGE_B2D_SCOMO_DL_INIT(7),
    /*
     * SM_MESSAGE_B2D_DNLD_FAILURE
     *
     * arg1 contains DMA_VAR_ERROR value
     *
     * arg2 contains DMA_VAR_NETWORK_UI_REASONS value
     *    0: Success
     *    1: Unknown error
     *    2: Device is roaming
     *    3: Network unavailable
     *    4: Wi-Fi connection required
     */
    SM_MESSAGE_B2D_DNLD_FAILURE(8),
    /*
     * SM_MESSAGE_B2D_SCOMO_DL_CONFIRM_UI
     *
     * arg1 contains silent flag
     *    0: not silent
     *    1: silent
     *
     * arg2 not used, always returns -1
     *
     * obj: DlConfirmUi
     */
    SM_MESSAGE_B2D_SCOMO_DL_CONFIRM_UI(9),
    SM_MESSAGE_B2D_SCOMO_FLOW_END_UI(10),
    /*
     * SM_MESSAGE_B2D_DL_INST_ERROR_UI
     *
     * arg1 contains DMA_VAR_ERROR value
     */
    SM_MESSAGE_B2D_DL_INST_ERROR_UI(11),
    /*
     * SM_MESSAGE_B2D_SCOMO_DL_PROGRESS
     *
     * arg1 contains DMA_VAR_DL_PROGRESS value
     */
    SM_MESSAGE_B2D_SCOMO_DL_PROGRESS(12),
    SM_MESSAGE_B2D_SET_DL_COMPLETED_ICON(13),
    /*
     * SM_MESSAGE_B2D_SCOMO_DL_CANCELED_UI
     *
     * Downloding of DP canceled by UI
     */
    SM_MESSAGE_B2D_SCOMO_DL_CANCELED_UI(14),
    /*
     * SM_MESSAGE_B2D_SCOMO_INS_CONFIRM_UI
     *
     * Confirm installation request from BL
     */
    SM_MESSAGE_B2D_SCOMO_INS_CONFIRM_UI(15),
    SM_MESSAGE_UNPACK_STARTED(16),
    /*
     * SM_MESSAGE_UNPACK_ERROR
     *
     * arg1 contains error code
     */
    SM_MESSAGE_UNPACK_ERROR(17),
    /*
     * SM_MESSAGE_UNPACK_SUCCESS
     *
     *  Message.bundle contains serializable PackageVersionInfo
     */
    SM_MESSAGE_UNPACK_SUCCESS(18),
    /*
     * SM_MESSAGE_B2D_USER_SESSION_TRIGGERED
     *
     * Message arg1 contains DMA_VAR_LOADING_MSG_TYPE value
     */
    SM_MESSAGE_B2D_USER_SESSION_TRIGGERED(19),
    /*
     * SM_MESSAGE_ECU_UPDATE_PROGRESS
     *
     * Message arg1 contains EEcuType, arg2 progress value
     */
    SM_MESSAGE_ECU_UPDATE_PROGRESS(20),
    /*
     * SM_MESSAGE_ECU_UPDATE_ERROR
     *
     * Message arg1 contains EEcuType, arg2 error code
     */
    SM_MESSAGE_ECU_UPDATE_ERROR(21),
    /*
     * SM_MESSAGE_ECU_UPDATE_COMPLETED
     *
     * Message arg1 contains EEcuType
     *
     * arg2 completion phase (actual for VCPU update only)
     */
    SM_MESSAGE_ECU_UPDATE_COMPLETED(22),
    SM_MESSAGE_ECU_UPDATE_START(23),
    SM_MESSAGE_B2D_ECU_READY_TO_SYNC(24),
    SM_MESSAGE_B2D_SYNC_ECU_HW_REQUEST(25),
    SM_MESSAGE_B2D_HW_SYNC_INV_DONE(26),
    SM_MESSAGE_B2D_DL_STARTED(27),
    SM_MESSAGE_B2D_ECU_GET_NEXT_COMP_REQUEST(28),
    SM_MESSAGE_B2D_ECU_INSTALL_COMP_REQUEST(29),
    SM_MESSAGE_B2D_SCOMO_NOTIFY_DL_UI(30),
    /*
     * SM_MESSAGE_B2D_ECU_GET_ATTR_REQUEST
     *
     * arg1 specify type of attribute to response
     */
    SM_MESSAGE_B2D_ECU_GET_ATTR_REQUEST(31),
    SM_MESSAGE_B2D_SCOMO_INSTALL_DONE(32),
    SM_MESSAGE_B2D_FINAL_DP_RESULT_UI(33),
    SM_MESSAGE_B2D_SCOMO_DL_PAUSED_UI(34),
    SM_MESSAGE_B2D_HTTP_COMMAND_RESPONSE(35),

    SM_MESSAGE_D2B_SESS_INITIATOR_USER_SCOMO(39),
    /*
     * SM_MESSAGE_DEFFER_FOTA_UPDATE_STATE_NOT_AVAILABLE
     *
     * Use in case if need to change state after transition
     */
    SM_MESSAGE_DEFFER_FOTA_UPDATE_STATE_NOT_AVAILABLE(40),
    /*
     * SM_MESSAGE_DEFFER_SYSTEM_STATE_TIMED_EXIT
     *
     * Use in case if need to notify second state about timed state exit and prevent
     * future conflict with original message SM_MESSAGE_SYSTEM_STATE_TIMED_EXIT
     */
    SM_MESSAGE_DEFFER_SYSTEM_STATE_TIMED_EXIT(41),
    /*
     * SM_MESSAGE_DEFFER_SYSTEM_STATE_STANDBY_EXIT
     *
     * Use in case if need to notify second state that current system state is standby and prevent
     * future conflict with original message SM_MESSAGE_SYSTEM_STATE_STANDBY
     */
    SM_MESSAGE_DEFFER_SYSTEM_STATE_STANDBY_EXIT(42),

    SM_MESSAGE_SYSTEM_STATE_STANDBY_ENTER(43),
    SM_MESSAGE_SYSTEM_STATE_STANDBY_EXIT(44),

    SM_MESSAGE_SYSTEM_STATE_IDLE_ENTER(45),
    SM_MESSAGE_SYSTEM_STATE_IDLE_EXIT(46),
    /*
     * SM_MESSAGE_SYSTEM_STATE_TIMED_EXIT
     *
     * ISM SystemState Timed
     */
    SM_MESSAGE_SYSTEM_STATE_TIMED_EXIT(49),
    SM_MESSAGE_SYSTEM_STATE_TIMED_ENTER(50),
    SM_MESSAGE_DRIVER_DOOR_OPEN(51),
    SM_MESSAGE_DRIVER_DOOR_CLOSED(52),
    /*
     * SM_MESSAGE_INSTALLATION_RESCHEDULED_TIME_PASSED
     *
     * Installation can be started, rescheduled time has meet
     */
    SM_MESSAGE_INSTALLATION_RESCHEDULED_TIME_PASSED_VCPU(53),
    SM_MESSAGE_INSTALLATION_RESCHEDULED_TIME_PASSED_MCPU(54),
    SM_MESSAGE_INSTALLATION_RESCHEDULED_TIME_PASSED_CUSTOM(201),
    SM_MESSAGE_DOWNLOAD_SESSION_RESTORE(55),
    SM_MESSAGE_ISM_CONNECTED(56),
    SM_MESSAGE_ISM_RESUMED(57),
    SM_MESSAGE_DOWNLOAD_TIME_PASSED(58),
    SM_MESSAGE_DATA_RECEIVING_TIME_PASSED(59),
    /*
     *SM_MESSAGE_DOWNLOAD_VIA_TBM_COMPLETED
     *
     * Notify next state about DP download completion
     */
    SM_MESSAGE_DOWNLOAD_VIA_TBM_COMPLETED(60),
    /*
     * SM_MESSAGE_ESTIMATED_REPORTING_TIME_PASSED
     *
     * Leave ReportingState if reporting time out has left
     */
    SM_MESSAGE_ESTIMATED_REPORTING_TIME_PASSED(61),
    SM_MESSAGE_ESTIMATED_WIFI_CONNECTION_BY_USER_TIME_PASSED(62),
    SM_MESSAGE_ESTIMATED_WIFI_CONNECTION_TIME_PASSED(63),
    SM_MESSAGE_ESTIMATED_UPDATE_CHECK_TIME_PASSED(64),
    SM_MESSAGE_7_DAYS_FOR_DOWNLOADING_VIA_WIFI_PASSED(65),
    /*
     * SM_MESSAGE_WIFI_CONNECTION_ESTABLISHED
     *
     * Wifi connection established
     */
    SM_MESSAGE_WIFI_CONNECTION_ESTABLISHED(75),
    SM_MESSAGE_TBM_CONNECTION_ESTABLISHED(76),
    SM_MESSAGE_WIFI_NETWORK_AVAILABLE(77),
    SM_MESSAGE_VPS_EVENT_APP_RESUME(80),
    SM_MESSAGE_VPS_EVENT_APP_RESTART(81),
    SM_MESSAGE_VPS_EVENT_APP_START(82),
    SM_MESSAGE_VPS_EVENT_APP_STOP(83),
    SM_MESSAGE_WIFI_CONNECTION_LOST(84),
    SM_MESSAGE_TBM_CONNECTION_LOST(85),

    /*
     * SM_MESSAGE_TBM_FREE_UPDATE_TRIGGER
     *
     * Update trigger for TBM free hardware
     */
    SM_MESSAGE_TBM_FREE_UPDATE_TRIGGER(100),
    SM_MESSAGE_SERVER_INITIATED_UPDATE(110),
    /*
     * SM_MESSAGE_OTA_SYSTEM_INSTALLATION_FINISHED
     *
     * Message to set defer ISM NOT_AVAILABLE via ArbiterService
     */
    SM_MESSAGE_OTA_SYSTEM_INSTALLATION_FINISHED(111),
    /*
     * Messages to handle rollback procedure
     */
    SM_MESSAGE_ROLL_BACK_PROGRESS(114),
    SM_MESSAGE_ROLL_BACK_START(115),
    SM_MESSAGE_ROLL_BACK_COMPLETED(116),
    SM_MESSAGE_ROLL_BACK_FAILED(117),
    SM_MESSAGE_NON_IDLE_MONITOR_RESET(118),
    SM_MESSAGE_DELAYED_STOP_WIFI_SERVICE_ON_NON_IDLE_MONITOR_RESET(119),

    /*************************************************************************/
    /*********** Events from Arbiter service to update service ***************/
    /*************************************************************************/
    SM_MESSAGE_OTA_SYSTEM_INSTALLATION_ALLOWED(120),
    SM_MESSAGE_OTA_SYSTEM_INSTALLATION_NOT_ALLOWED(121),
    SM_MESSAGE_OTA_SYSTEM_INSTALLATION_GRANTED(122),
    SM_MESSAGE_OTA_SYSTEM_INSTALLATION_DENIED(123),
    SM_MESSAGE_ARBITER_SERVICE_CONNECTED(124),
    SM_MESSAGE_ARBITER_SERVICE_DISCONNECTED(125),
    /*************************************************************************/
    /*************** Events of stucked states*********************************/
    /*************************************************************************/
    SM_MESSAGE_UNPACK_STATE_STUCKED(126),
    SM_MESSAGE_MCPU_INSTALLATION_STATE_STUCKED(127),
    SM_MESSAGE_VCPU_INSTALLATION_STATE_STUCKED(128),
    SM_MESSAGE_SXM_INSTALLATION_STATE_STUCKED(129),
    SM_MESSAGE_MCPU_ROLLBACK_STATE_STUCKED(130),
    SM_MESSAGE_VCPU_ROLLBACK_STATE_STUCKED(131),
    SM_MESSAGE_SXM_ROLLBACK_STATE_STUCKED(132),
    SM_MESSAGE_UNPACK_ROLLBACK_STATE_STUCKED(133),
    SM_MESSAGE_ENDPOINT_INSTALLATION_STATE_STUCKED(134),
    SM_MESSAGE_ENDPOINT_ROLLBACK_STATE_STUCKED(135),
    SM_MESSAGE_SW_MCPU_CONSISTENCY_CHECK_PASSED(140),
    SM_MESSAGE_SW_MCPU_CONSISTENCY_CHECK_FAILED(141),
    SM_MESSAGE_SW_VCPU_CONSISTENCY_CHECK_PASSED(142),
    SM_MESSAGE_SW_VCPU_CONSISTENCY_CHECK_FAILED(143),
    SM_MESSAGE_SW_CONSISTENCY_FILES_PRESENT(144),
    SM_MESSAGE_SW_CONSISTENCY_FILES_NOT_PRESENT(145),
    SM_MESSAGE_SW_PACKAGE_VERSION_CONSISTENCY_CHECK_PASSED(146),
    SM_MESSAGE_SW_PACKAGE_VERSION_CONSISTENCY_CAN_BE_RECOVERED(147),
    SM_MESSAGE_SW_PACKAGE_VERSION_CONSISTENCY_CHECK_FAILED(148),
    SM_MESSAGE_STOP_WIFI_SERVICE(149),

    SM_MESSAGE_VCPU_IN_OFFICIAL_MODE(150),
    SM_MESSAGE_VCPU_IN_PBL_MODE(151),

    /*
     * SM_MESSAGE_TIMED_FAILSAFE_TIMEOUT_PASSED
     *
     * HU is stay in TIMED mode
     * and failsafe timeout expired
     * It allows to prevent a battery drain issue when HU stuck
     * somehow in mentioned above states
     */
    SM_MESSAGE_TIMED_FAILSAFE_TIMEOUT_PASSED(152),
    /*
     * SM_MESSAGE_STANDBY_FAILSAFE_TIMEOUT_PASSED
     *
     * HU is stay in STANDBY(keep awake) mode
     * and failsafe timeout expired
     * It allows to prevent a battery drain issue when HU stuck
     * somehow in mentioned above states
     */
    SM_MESSAGE_STANDBY_FAILSAFE_TIMEOUT_PASSED(153),
    /*
     * SM_MESSAGE_SYSTEM_STATE_TRANSITION_BLOCKED
     *
     * System state transition was blocked by FOTA process.
     * E.g., user presses power button in TIMED state
     * during FOTA update process
     */
    SM_MESSAGE_SYSTEM_STATE_TRANSITION_BLOCKED(155),
    /*************************************************************************/
    /*************** Events from HMI to update service ***********************/
    /*************************************************************************/
    SM_MESSAGE_HMI_EVENT_USER_INACTIVITY_TIMER_EXPIRED(950),
    SM_MESSAGE_HMI_EVENT_WIFI_INSTALLATION_ACCEPTED(1000),
    SM_MESSAGE_HMI_EVENT_WIFI_INSTALLATION_CANCELED(1001),
    /*
     * SM_MESSAGE_HMI_EVENT_WIFI_INSTALLATION_RESCHEDULED
     *
     * Message.bundle contains java.util.Calendar object with rescheduled date
     */
    SM_MESSAGE_HMI_EVENT_WIFI_INSTALLATION_RESCHEDULED(1002),
    /*
     * SM_MESSAGE_HMI_EVENT_WIFI_REBOOT_RESPONSE
     *
     * Reboot requested was accepted by user
     */
    SM_MESSAGE_HMI_EVENT_WIFI_REBOOT_RESPONSE(1003),
    SM_MESSAGE_HMI_EVENT_WIFI_UPDATE_CONFIG_CANCELLED(1004),
    SM_MESSAGE_HMI_EVENT_WIFI_UPDATE_CONFIG_ENABLE(1005),
    SM_MESSAGE_HMI_EVENT_WIFI_UPDATE_CONFIG_DISABLE(1006),
    SM_MESSAGE_HMI_EVENT_WIFI_REMINDER_CANCELLED(1007),
    SM_MESSAGE_HMI_EVENT_WIFI_REMINDER_DOWNLOAD_ACCEPTED(1008),
    SM_MESSAGE_HMI_EVENT_WIFI_DO_NOT_SHOW_AGAIN(1009),
    SM_MESSAGE_HMI_EVENT_UPDATE_COMPLETE_RESPONSE(1010),
    SM_MESSAGE_HMI_EVENT_WIFI_OPERATION_SUSPENDED(1011),
    SM_MESSAGE_HMI_EVENT_WIFI_CONNECTION_ESTABLISHED(1012),

    SM_MESSAGE_USB_SYSTEM_UPDATE_STARTED(1013),
    SM_MESSAGE_USB_SYSTEM_UPDATE_FINISHED(1014),

    SM_MESSAGE_SUBSCRIBE_SYSTEM_STATE_RETRY(1015),

    /*
     * SM_MESSAGE_OUTSIDE_RTC_RESPONSE
     *
     * Once FOTA service receives [0xA2 0x82] response with payload [0x01](Set time)
     * FOTA should reschedule installation again using command [0x82 0x0B]
     */
    SM_MESSAGE_OUTSIDE_RTC_RESPONSE(1016),

    /*
     * SM_MESSAGE_PREVENT_LOG_SNAPSHOT_TRIGGER
     *
     * Once FOTA service receives unexpected message in sometimes it's
     * not mandatory to get logdog snapshot in ResettingStateMachine state
     * if SM_MESSAGE_PREVENT_LOG_SNAPSHOT_TRIGGER sent before,
     * logdog snapshot generation going to be ignored
     */
    SM_MESSAGE_PREVENT_LOG_SNAPSHOT_TRIGGER(1018),

    SM_MESSAGE_SILENT_UPDATE_WHATS_NEW_IS_NOT_PROCESSED_BY_USER(1020);

    public final int val;

    private SMMessage(final int value) {
        val = value;
    }

    private static final Map<Integer, SMMessage> mMap;

    static {
        Map<Integer, SMMessage> tempMap = new ConcurrentHashMap<Integer, SMMessage>();
        for (SMMessage msg : SMMessage.values()) {
            tempMap.put(msg.val, msg);
        }
        mMap = Collections.unmodifiableMap(tempMap);
    }

    public static SMMessage from(int value) {
        return mMap.get(value);
    }
}
