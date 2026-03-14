/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.cmsdclient;

import android.support.annotation.NonNull;
import java.util.Arrays;

/**
 * Enumeration of available {@link CmsSocketMessage} types. Appropriate type ID is written as first
 * byte of socket command.
 */
public enum CmsMsgType {

    /** Represents invalid socket message. */
    INVALID_MSG,

    /** Represents uEvent socket message. Could not be sent to cmsd. */
    UEVENT_MSG,

    /** Represents socket command for supported AP channels retrieving. */
    GET_AP_CHANNEL_LIST_MSG,

    /** Represents socket command for current AP channel retrieving. */
    GET_AP_CURRENT_CHANNEL_MSG,

    /**
     * Represents socket command for retrieving MAC and RSSI information for current devices
     * connected to a Wi-Fi AP interface.
     */
    GET_AP_RSSI_MSG,

    /** Represents socket command for retrieving media hub descriptor. */
    READ_MH_DESCRIPTOR,

    /** Represents socket command for switching connected device to AOAP. */
    REQUEST_USB_AOAP_MODE,

    /** Represents socket command for switching connected device to peripheral mode for Carplay. */
    REQUEST_USB_CARPLAY_MODE,

    /** Represents socket command for switching connected device to AOAP CARLIFE. */
    REQUEST_USB_AOAP_CARLIFE_MODE,

    /** Represents socket command for switching connected device to peripheral mode for Carlife. */
    REQUEST_USB_PERIPHERAL_CARLIFE_MODE;

    /**
     * Converts type ordinal to byte value.
     *
     * @return byte representation of type's ordinal
     */
    public byte toByte() {
        return (byte) ordinal();
    }

    /**
     * Returns {@link CmsMsgType} whose ordinal matches with passed byte value.
     *
     * @param value - byte representation of type's ordinal
     * @return appropriate {@link CmsMsgType} if it was found in enumeration, {@link
     *     CmsMsgType#INVALID_MSG} otherwise
     */
    @NonNull
    public static CmsMsgType fromByte(byte value) {
        return Arrays.stream(CmsMsgType.values())
                .filter(t -> t.ordinal() == value)
                .findFirst()
                .orElse(INVALID_MSG);
    }
}
