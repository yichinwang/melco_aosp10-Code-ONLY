package com.mitsubishielectric.ahu.appservice.rovfotaservice.soad;

import android.util.Log;

import com.mitsubishielectric.ahu.appservice.rovfotaservice.constants.RovFotaServiceConstants;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.constants.RovFotaServiceLogId;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

public class RovWhatsNew implements SoAdMessage {
    private byte[] mData;
    private int mPduId;
    private int mDataPacketLength;
    private Charset mCharacterSet;
    private int mWhatsNewStringLength;
    private String mWhatsNewString;

    /**
     * Constructor of RovWhatsNew.
     *
     * @param rawData : rawData for WhatsNewPopup
     */
    public RovWhatsNew(byte[] rawData) {
        TraceLog.entryLog();
        try {
            ByteBuffer byteBuffer = ByteBuffer.wrap(rawData);
            byteBuffer.rewind();
            mPduId = byteBuffer.getInt();
            mDataPacketLength = byteBuffer.getInt();
            mData = Arrays.copyOfRange(rawData, SoAdParser.SOAD_MSG_HEADER_SIZE, rawData.length);

            if (mDataPacketLength < 3) {
                TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                        "Incorrect RovWhatsNew message: " + Arrays.toString(rawData));
                SoAdParser.LOGGERINSTANCE.info(RovFotaServiceLogId.SOAD_PARSER_INCORRECT_WHATS_NEW_MESSAGE,
                        "Incorrect RovWhatsNew message: " + Arrays.toString(rawData));
            } else if (mDataPacketLength == 3) {
                TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                        "Empty RovWhatsNew message: " + Arrays.toString(rawData));
                SoAdParser.LOGGERINSTANCE.info(RovFotaServiceLogId.SOAD_PARSER_EMPTY_WHATS_NEW_MESSAGE,
                        "Empty RovWhatsNew message: " + Arrays.toString(rawData));
            } else {
                TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                        "RovWhatsNew message size: " + mDataPacketLength + ", content: " + Arrays.toString(rawData));
                SoAdParser.LOGGERINSTANCE.info(RovFotaServiceLogId.SOAD_PARSER_WHATS_NEW_MESSAGE_DETAILS,
                        "RovWhatsNew message size: " + mDataPacketLength + ", content: " + Arrays.toString(rawData));
                ByteBuffer buffer = ByteBuffer.wrap(mData, 0, mData.length);
                buffer.rewind();
                // CharacterSet takes one byte
                int b = buffer.get();
                // Encoding specs:
                // 0x01 = UTF-8
                // 0x02 = UTF-16
                // 0x03 - 0xFF = Reserved
                if (b == 0x01) {
                    mCharacterSet = StandardCharsets.UTF_8;
                } else {
                    mCharacterSet = StandardCharsets.UTF_16;
                }
                TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                        "RovWhatsNew characterSet : " + mCharacterSet);
                // WhatsNew string length takes two bytes
                mWhatsNewStringLength = byteBuffer.getShort();
                TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                        "Sequential RovWhatsNew string length : " + mWhatsNewStringLength);
                if (mWhatsNewStringLength > 0) {
                    // idxStringStart -> 3
                    // 1 byte contains character set
                    // 2 bytes of Whats New String Length
                    int idxStringStart = 3;
                    byte[] whatsNewBytes = Arrays.copyOfRange(mData, idxStringStart, mData.length);
                    // replace all is added to remove unwanted special character in UTF-16 decoding
                    mWhatsNewString = new String(whatsNewBytes, mCharacterSet).replaceAll("[\\uFFFD]",
                            "").trim();
                    TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                            "RovWhatsNew message : " + mWhatsNewString);
                } else {
                    TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                            "RovWhatsNew message length is: " + mWhatsNewStringLength);
                    SoAdParser.LOGGERINSTANCE.info(RovFotaServiceLogId.SOAD_PARSER_WHATS_NEW_MESSAGE_LENGTH_ZERO,
                            "RovWhatsNew message length is: " + mWhatsNewStringLength);
                }
            }
        } catch (SecurityException | IllegalArgumentException e) {
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    "Exception while traversing bytes: " + e.getMessage());
            SoAdParser.LOGGERINSTANCE.info(RovFotaServiceLogId.SOAD_PARSER_BYTE_TRAVERSE_EXCEPTION,
                    "Exception while traversing bytes: " + e.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * Constructor of RovWhatsNew.
     * @param rawData : rawData for WhatsNewPopup
     * @param charset : Sequential RovWhatsNew character set
     */
    public RovWhatsNew(byte[] rawData, Charset charset) {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                "Sequential RovWhatsNew characterSet : " + charset);
        mData = Arrays.copyOfRange(rawData, 0, rawData.length);
        mWhatsNewString = new String(mData, charset).replaceAll("[\\uFFFD]", "").trim();
        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                "Sequential RovWhatsNew message : " + mWhatsNewString);
        TraceLog.exitLog();
    }

    @Override
    public int getPduId() {
        return mPduId;
    }

    @Override
    public int getDataPacketLength() {
        return mDataPacketLength;
    }

    @Override
    public byte[] getPayload() {
        return mData;
    }

    public Charset getCharacterSet() {
        return mCharacterSet;
    }

    public int getWhatsNewStringLength() {
        return mWhatsNewStringLength;
    }

    /**
     * Method used to return whats new string
     * @return Sting : value of whats new string
     */
    public String getWhatsNewString() {
        return mWhatsNewString;
    }
}
