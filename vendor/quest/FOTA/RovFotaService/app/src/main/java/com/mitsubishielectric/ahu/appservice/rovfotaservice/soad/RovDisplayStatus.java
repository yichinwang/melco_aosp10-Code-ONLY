package com.mitsubishielectric.ahu.appservice.rovfotaservice.soad;

import android.util.Log;

import com.mitsubishielectric.ahu.appservice.rovfotaservice.constants.RovFotaServiceConstants;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.constants.RovFotaServiceLogId;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.nio.ByteBuffer;
import java.util.Arrays;

public class RovDisplayStatus implements SoAdMessage {
    private final int mPduId;
    private final byte[] mData;
    private final int mDataLength;

    private int mProgress;
    private int mTimeRemaining;
    private int mEstimatedCompletionTime;

    /**
     * Constructor of RovDisplayStatus.
     * @param rawData : rawData
     */
    public RovDisplayStatus(byte[] rawData) {
        TraceLog.entryLog();
        ByteBuffer byteBuffer = ByteBuffer.wrap(rawData);
        byteBuffer.rewind();
        mPduId = byteBuffer.getInt();
        mDataLength = byteBuffer.getInt();
        mData = Arrays.copyOfRange(rawData, SoAdParser.SOAD_MSG_HEADER_SIZE, rawData.length);
        if (mDataLength < 3) {
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    "Incorrect RovDisplayStatus message: " + Arrays.toString(rawData));
            SoAdParser.LOGGERINSTANCE.info(RovFotaServiceLogId.SOAD_PARSER_INCORRECT_DISPLAY_MESSAGE,
                    "Incorrect RovDisplayStatus message: " + Arrays.toString(rawData));
        } else {
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    " RovDisplayStatus message: " + Arrays.toString(rawData));
            SoAdParser.LOGGERINSTANCE.info(RovFotaServiceLogId.SOAD_PARSER_DISPLAY_MESSAGE_DETAILS,
                    " RovDisplayStatus message: " + Arrays.toString(rawData));
            int idxProgress = 0;
            mProgress = mData[idxProgress];
            int idxRemainingTime = 1;
            mTimeRemaining = mData[idxRemainingTime];
            int idxCompletionTime = 2;
            mEstimatedCompletionTime = mData[idxCompletionTime];
        }
        TraceLog.exitLog();
    }

    @Override
    public int getPduId() {
        return mPduId;
    }

    @Override
    public int getDataPacketLength() {
        return mDataLength;
    }

    @Override
    public byte[] getPayload() {
        return mData;
    }

    public int getProgress() {
        return mProgress;
    }

    public int getTimeRemaining() {
        return mTimeRemaining;
    }

    public int getEstimatedCompletionTime() {
        return mEstimatedCompletionTime;
    }
}
