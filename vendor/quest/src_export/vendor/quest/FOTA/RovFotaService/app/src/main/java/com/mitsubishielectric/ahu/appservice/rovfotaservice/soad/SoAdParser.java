package com.mitsubishielectric.ahu.appservice.rovfotaservice.soad;

import android.util.Log;

import com.mitsubishielectric.ahu.appservice.rovfotaservice.constants.RovFotaServiceConstants;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.constants.RovFotaServiceLogId;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.util.Arrays;

public class SoAdParser {
    // RovDisplayStatus SoAdParser message type
    public static final int SOAD_MSG_FOTA_DISPLAY_STATUS = 0x200;
    // RovWhatsNew SoAdParser message type
    public static final int SOAD_MSG_FOTA_WHATS_NEW = 0x201;
    // Message required length
    public static final int SOAD_MSG_REQUIRED_LENGTH = 3;
    // SoAdParser field which specifies PDU Id
    public static final int SOAD_MSG_PDU_ID_SIZE = 4;
    // SoAdParser field which specifies the data length
    public static final int SOAD_MSG_DATA_LENGTH_SIZE = 4;
    /**
     * [SWS_SoAd_00198] The SoAdParser PDU header shall consist of a 4 byte ID field
     * for unique identification of the PDU at the receiver
     * and a 4 byte length field specifying the data length of
     * the PDU. Both in BigEndian byte order.
     */
    public static final int SOAD_MSG_HEADER_SIZE = SOAD_MSG_PDU_ID_SIZE + SOAD_MSG_DATA_LENGTH_SIZE;

    /**
     * Variable contains reference of LogUtility.
     */
    public static final LogUtility LOGGERINSTANCE = LogUtility
            .getLogUtilityInstance(LogUtility.FOTA_ROV_SRV_FUNCTION_ID);


    /**
     * Parse raw data and create SoAdParser message object with display status data
     *
     * @param rawData - byte array representation of SoAdParser message
     * @return valid SoAdMessage object
     */
    public static SoAdMessage parseUdpMessage(byte[] rawData) {
        return new RovDisplayStatus(rawData);
    }

    /**
     * Parse raw data and create SoAdParser message object with whats new data
     *
     * @param rawData - byte array representation of SoAdParser message
     * @return valid SoAdMessage object
     */
    public static SoAdMessage parseTcpMessage(byte[] rawData) {
        return new RovWhatsNew(rawData);
    }

    /**
     * Parse raw data and create SoAdParser message object with whats new data
     *
     * @param rawData - byte array representation of SoAdParser message
     * @param charset - character encoding of the string
     * @return valid SoAdMessage object
     */
    public static SoAdMessage parseTcpMessageWithoutHeader(byte[] rawData, Charset charset) {
        return new RovWhatsNew(rawData, charset);
    }

    /**
     * Method used to get the message PDU ID
     *
     * @param rawData : TCP/UDP message bytes
     * @return Message PDU ID
     */
    public static int getMessagePduId(byte[] rawData) {
        TraceLog.entryLog();
        int messagePduid;
        if (rawData == null || rawData.length < SOAD_MSG_HEADER_SIZE) {
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    "Incorrect message length: " + Arrays.toString(rawData));
            LOGGERINSTANCE.info(RovFotaServiceLogId.SOAD_PARSER_DATA_NULL_OR_NOT_OF_REQ_SIZE,
                    "Incorrect message length: " + Arrays.toString(rawData));
            messagePduid = 0;
        } else {
            ByteBuffer byteBuffer = ByteBuffer.wrap(rawData);
            byteBuffer.rewind();
            messagePduid = byteBuffer.getInt();
        }

        TraceLog.exitLog();
        return messagePduid;
    }
}
