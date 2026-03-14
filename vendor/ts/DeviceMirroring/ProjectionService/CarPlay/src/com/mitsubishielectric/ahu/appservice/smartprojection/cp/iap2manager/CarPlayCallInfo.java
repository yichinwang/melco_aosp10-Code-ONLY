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
public class CarPlayCallInfo {

    private int mCallStatus;

    private String mDisplayName;

    private String mCallUuid;

    private long   mStartTimestamp;

    private boolean mIsConference;

    /**
     * call info.
     *
     * @param callStatus callStatus
     * @param displayName displayName
     * @param callUuid callUuid
     * @param startTimestamp startTimestamp
     * @param isConference isConference
     */
    public CarPlayCallInfo(int callStatus, String displayName,
        String callUuid, long startTimestamp, boolean isConference) {
        mCallStatus = callStatus;
        mDisplayName = displayName;
        mCallUuid = callUuid;
        mStartTimestamp = startTimestamp;
        mIsConference = isConference;
    }

    public int getCallStatus() {
        return mCallStatus;
    }

    public String getDisplayName() {
        return mDisplayName;
    }

    public String getCallUuid() {
        return mCallUuid;
    }

    public long getStartTimestamp() {
        return mStartTimestamp;
    }

    public boolean getIsConference() {
        return mIsConference;
    }

    @Override
    public String toString() {
        return "CarPlayCallInfo{" + "CallUuid :'" + mCallUuid
                + ", DisplayName :" + mDisplayName
                + ", CallStatus :" + mCallStatus
                + ", StartTimestamp :" + mStartTimestamp
                + ", IsConference :" + mIsConference
                + '}';
    }

}


