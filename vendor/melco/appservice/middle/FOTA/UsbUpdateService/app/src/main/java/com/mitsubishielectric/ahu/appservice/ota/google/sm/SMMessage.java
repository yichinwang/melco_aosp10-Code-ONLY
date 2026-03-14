/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.google.sm;

import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.PackageVersionInfo;

import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * State machine messages enumeration
 */
public enum SMMessage {
    SM_MESSAGE_ISM_CONNECTED(1),
    SM_MESSAGE_USB_COPY_SERVICE_CONNECTED(2),

    SM_MESSAGE_USB_SERVICE_ON_MEDIA_MOUNTED(5),
    SM_MESSAGE_USB_SERVICE_ON_MEDIA_UNMOUNTED(6),

    SM_MESSAGE_USB_MEDIA_IS_MOUNTED(7),
    SM_MESSAGE_USB_MEDIA_IS_UNMOUNTED(8),

    SM_MESSAGE_HMI_EVENT_USB_INSTALLATION_ACCEPTED(10),
    SM_MESSAGE_HMI_EVENT_USB_INSTALLATION_CANCELED(11),
    SM_MESSAGE_HMI_EVENT_USB_REBOOT_RESPONSE(12),
    SM_MESSAGE_HMI_EVENT_USB_UPDATE_NOW_ACCEPTED(13),
    SM_MESSAGE_HMI_EVENT_UPDATE_COMPLETE_RESPONSE(14),

    SM_MESSAGE_AUTO_UPDATE_IS_ENABLED(15),
    SM_MESSAGE_AUTO_UPDATE_IS_NOT_ENABLED(16),

    SM_MESSAGE_AUTO_UPDATE_ENABLED_PROGRESS_DELAYED(18),

    SM_MESSAGE_OTA_UPDATE_STARTED(22),
    SM_MESSAGE_OTA_UPDATE_FINISHED(23),

    SM_MESSAGE_PACKAGE_UNPACK_STARTED(25),
    SM_MESSAGE_PACKAGE_UNPACK_SUCCESS(26),
    SM_MESSAGE_PACKAGE_UNPACK_ERROR(27),

    SM_MESSAGE_PRECONDITION_CHECK_UPDATE_ALLOWED(32),
    SM_MESSAGE_PRECONDITION_CHECK_UPDATE_NOT_ALLOWED(33),

    SM_MESSAGE_ENOUGH_FREE_SPACE_AVAILABLE(35),
    SM_MESSAGE_NOT_ENOUGH_FREE_SPACE_AVAILABLE(36),

    SM_MESSAGE_UPDATE_FILE_COPY_SUCCESS(37),
    SM_MESSAGE_UPDATE_FILE_COPY_FAILED(38),

    SM_MESSAGE_MCPU_IS_UNPACKED(42),
    SM_MESSAGE_MCPU_IS_NOT_UNPACKED(43),

    SM_MESSAGE_VCPU_IS_UNPACKED(40),
    SM_MESSAGE_VCPU_IS_NOT_UNPACKED(41),

    /*
     * SM_MESSAGE_ECU_UPDATE_MCPU_PROGRESS
     *
     * Message arg1 contains EEcuType, arg2 progress value
     */
    SM_MESSAGE_ECU_UPDATE_MCPU_PROGRESS(46),
    /*
     * SM_MESSAGE_ECU_UPDATE_MCPU_ERROR
     *
     * Message arg1 contains EEcuType, arg2 error code
     */
    SM_MESSAGE_ECU_UPDATE_MCPU_ERROR(47),
    /*
     * SM_MESSAGE_ECU_UPDATE_MCPU_COMPLETED
     *
     * Message arg1 contains EEcuType
     *
     * arg2 completion phase (actual for VCPU update only)
     */
    SM_MESSAGE_ECU_UPDATE_MCPU_COMPLETED(48),

    /*
     * SM_MESSAGE_ECU_UPDATE_VCPU_PROGRESS
     *
     * Message arg1 contains EEcuType, arg2 progress value
     */
    SM_MESSAGE_ECU_UPDATE_VCPU_PROGRESS(50),
    /*
     * SM_MESSAGE_ECU_UPDATE_VCPU_ERROR
     *
     * Message arg1 contains EEcuType, arg2 error code
     */
    SM_MESSAGE_ECU_UPDATE_VCPU_ERROR(51),
    /*
     * SM_MESSAGE_ECU_UPDATE_VCPU_COMPLETED
     *
     * Message arg1 contains EEcuType
     *
     * arg2 completion phase (actual for VCPU update only)
     */
    SM_MESSAGE_ECU_UPDATE_VCPU_COMPLETED(52),

    SM_MESSAGE_REAR_CAMERA_NOT_DISPLAYED(53),

    /*
     * SM_MESSAGE_ECU_UPDATE_SXM_PROGRESS
     *
     * Message arg1 contains EEcuType, arg2 progress value
     */
    SM_MESSAGE_ECU_UPDATE_SXM_PROGRESS(54),
    /*
     * SM_MESSAGE_ECU_UPDATE_SXM_ERROR
     *
     * Message arg1 contains EEcuType, arg2 error code
     */
    SM_MESSAGE_ECU_UPDATE_SXM_ERROR(55),
    /*
     * SM_MESSAGE_ECU_UPDATE_SXM_COMPLETED
     *
     * Message arg1 contains EEcuType
     */
    SM_MESSAGE_ECU_UPDATE_SXM_COMPLETED(56),

    SM_MESSAGE_SXM_UPDATE_REQUIRED(57),
    SM_MESSAGE_SXM_UPDATE_NOT_REQUIRED(58),

    /*
     * SM_MESSAGE_OTA_SYSTEM_INSTALLATION_FINISHED
     *
     * Message to set defer ISM NOT_AVAILABLE via ArbiterService
     */
    SM_MESSAGE_OTA_SYSTEM_INSTALLATION_FINISHED(60),
    /*************************************************************************/
    /*********** Events from Arbiter service to update service ***************/
    /*************************************************************************/
    SM_MESSAGE_USB_SYSTEM_INSTALLATION_ALLOWED(61),
    SM_MESSAGE_USB_SYSTEM_INSTALLATION_NOT_ALLOWED(62),
    SM_MESSAGE_USB_SYSTEM_INSTALLATION_GRANTED(63),
    SM_MESSAGE_USB_SYSTEM_INSTALLATION_DENIED(64),

    SM_MESSAGE_MCPU_UPDATE_AB_SYNC_START(80),
    SM_MESSAGE_MCPU_UPDATE_AB_SYNC_FINISHED(81),
    SM_MESSAGE_MCPU_UPDATE_AB_SYNC_HASH_VERIFY_FAILED(82),
    SM_MESSAGE_MCPU_UPDATE_AB_SYNC_HASH_VERIFY_SUCESS(83),
    SM_MESSAGE_TIMEOUT_FOR_AB_SYNC_FINISH_PASSED(84),
    SM_MESSAGE_TIMEOUT_FOR_AB_SYNC_START_PASSED(85),

    SM_MESSAGE_SW_MCPU_CONSISTENCY_CHECK_PASSED(130),
    SM_MESSAGE_SW_MCPU_CONSISTENCY_CHECK_FAILED(131),
    SM_MESSAGE_SW_VCPU_CONSISTENCY_CHECK_PASSED(132),
    SM_MESSAGE_SW_VCPU_CONSISTENCY_CHECK_FAILED(133),
    SM_MESSAGE_SW_CONSISTENCY_FILES_PRESENT(134),
    SM_MESSAGE_SW_CONSISTENCY_FILES_NOT_PRESENT(135),
    SM_MESSAGE_SW_PACKAGE_VERSION_CONSISTENCY_CHECK_PASSED(136),
    SM_MESSAGE_SW_PACKAGE_VERSION_CONSISTENCY_CAN_BE_RECOVERED(137),
    SM_MESSAGE_SW_PACKAGE_VERSION_CONSISTENCY_CHECK_FAILED(138),

    SM_MESSAGE_SYSTEM_STATE_FULL_ENTER(140),
    SM_MESSAGE_SYSTEM_STATE_STANDBY_ENTER(141),

    SM_MESSAGE_ETHERNET_ENDPOINT_UPDATE_REQUIRED(150),
    SM_MESSAGE_ETHERNET_ENDPOINT_UPDATE_NOT_REQUIRED(151),

    /*
     * SM_MESSAGE_ECU_UPDATE_ETHERNET_ENDPOINT_PROGRESS
     *
     * Message arg1 contains EEcuType, arg2 progress value
     */
    SM_MESSAGE_ECU_UPDATE_ETHERNET_ENDPOINT_PROGRESS(152),
    /*
     * SM_MESSAGE_ECU_UPDATE_ETHERNET_ENDPOINT_ERROR
     *
     * Message arg1 contains EEcuType, arg2 error code
     */
    SM_MESSAGE_ECU_UPDATE_ETHERNET_ENDPOINT_ERROR(153),
    /*
     * SM_MESSAGE_ECU_UPDATE_ETHERNET_ENDPOINT_COMPLETED
     *
     * Message arg1 contains EEcuType
     */
    SM_MESSAGE_ECU_UPDATE_ETHERNET_ENDPOINT_COMPLETED(154);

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
