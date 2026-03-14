///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    LinkConst.java
/// @brief   The Device Status class
/// @details The status of device ,include LinkConst.LinkStatus, StatusConst.AoaStatus etc.
/// @version 1.0
/// @author  chaoyankai
/// @date    2019-10-14
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                              DESCRIPTION
/// 2019-10-14                     chaoyankai                           Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.cp.iap2manager;

import android.os.SystemClock;

import com.mitsubishielectric.ahu.appservice.smartprojection.cp.CarPlayManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;

import java.util.Timer;
import java.util.TimerTask;

/**
 * The status of device ,include LinkConst.LinkStatus, StatusConst.AoaStatus etc.
 */
public class CarPlayCallState {

    private static final String TAG = "CarPlayCallState";

    private static final int CALL_DURATION_CYCLE_TIME = 1000;
    private static final int THOUSAND_COUNT = 1000;

    private long mCallingTick = 0;

    private int mCallStatus;

    private CarPlayManager mCarPlayManager = null;

    private String mDisplayName;

    private String mCallUuid;

    private long   mStartTimestamp;

    private long   mStartTimeOffset;

    private boolean mIsConference;

    private boolean mIsCallTicking;

    private int mCallId;

    private boolean mIsUpdateTime;

    public CarPlayCallState(CarPlayManager manager) {
        mCarPlayManager = manager;
    }

    public int getCallStatus() {
        return mCallStatus;
    }

    public void setCallStatus(int status) {
        this.mCallStatus = status;
    }

    public int getCallId() {
        return mCallId;
    }

    public void setCallId(int callId) {
        mCallId = callId;
    }

    public boolean getIsCallTicking() {
        return mIsCallTicking;
    }

    /**
     * Set status of call ticking.
     * @param ticking ticking
     */
    public void setIsCallTicking(boolean ticking) {
        LogUtil.info(TAG, "setIsCallTicking mIsCallTicking:" + mIsCallTicking);

        if (!mIsCallTicking && ticking) {
            mCallingTick = mStartTimeOffset;
            mIsCallTicking = ticking;
            startCallDurationTimeUpdate();
        }

        mIsCallTicking = ticking;
    }

    public long getCallingTick() {
        return mCallingTick;
    }

    public void setCallingTick(long callingTick) {
        this.mCallingTick = callingTick;
    }

    public String getDisplayName() {
        return mDisplayName;
    }

    public void setDisplayName(String remoteId) {
        this.mDisplayName = remoteId;
    }

    public String getCallUuid() {
        return mCallUuid;
    }

    public void setCallUuid(String remoteId) {
        this.mCallUuid = remoteId;
    }

    public long getStartTimestamp() {
        return mStartTimestamp;
    }

    public void setStartTimestamp(long startTimestamp) {
        this.mStartTimestamp = startTimestamp;
    }

    public long getStartTimeOffset() {
        return mStartTimeOffset;
    }

    public void setStartTimeOffset(long startTimeOffset) {
        this.mStartTimeOffset = startTimeOffset;
    }

    public boolean getIsConference() {
        return mIsConference;
    }

    public void setIsConference(boolean isConference) {
        this.mIsConference = isConference;
    }

    public boolean getIsUpdateTime() {
        return mIsUpdateTime;
    }

    public void setIsUpdateTime(boolean isUpdateTime) {
        this.mIsUpdateTime = isUpdateTime;
    }
    /**
     * Used to check if is same call through remoteId.
     * @param uuid uuid
     */
    public boolean isSameCall(String uuid) {
        if ((uuid != null) && (mCallUuid != null)
            && (uuid.equals(mCallUuid))) {
            return true;
        }

        return false;
    }

    @Override
    public String toString() {
        return "CarPlayCallState{" + "CallUuid :'" + mCallUuid
                + ", DisplayName :" + mDisplayName
                + ", CallStatus :" + mCallStatus
                + '}';
    }

    /**
     * start a thread to update calling call duration.
     */
    public void startCallDurationTimeUpdate() {
        try {
            new Thread(new Runnable() {
                @Override
                public void run() {
                    while (mIsCallTicking) {
                        if (mIsUpdateTime) {
                            mCarPlayManager.notifyPhoneCallTime(mCallId,
                                (mCallingTick + 0) * THOUSAND_COUNT);
                            LogUtil.info(TAG, "notifyPhoneCallTime mCallingTime="
                                + (mCallingTick - 0) + ", CallID=" + mCallId);
                        }
                        mCallingTick++;
                        SystemClock.sleep(CALL_DURATION_CYCLE_TIME);

                    }
                }
            }).start();
        } catch (Exception ex) {
            LogUtil.info(TAG, "startCallDurationTimeUpdate Exception");
        }

        LogUtil.info(TAG, "startCallDurationTimeUpdate end");
    }
}

