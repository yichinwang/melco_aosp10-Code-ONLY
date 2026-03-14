///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    ProjectionPhoneStatus.java
/// @brief   ProjectionPhoneStatus.
/// @details Phone status  of Aap.
/// @version 1.0
/// @author  zhangshuo
/// @date    2018-06-19
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                              DESCRIPTION
/// 2018-06-19                 zhangshuo                 Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.subdisplay;

public class ProjectionPhoneStatus {
    private String mCallerNumber;
    private String mCallerId;
    private String mCallerNumberType;
    private byte[] mCallerThumbnail;
    private int mPhoneState;
    private int mCallerDurationSeconds;

    /**
     * Get caller number.
     * @return mCallerNumber.
     */
    public String getCallerNumber() {
        return mCallerNumber;
    }

    /**
     * Set caller number.
     * @param callerNumber.
     */
    public void setCallerNumber(String callerNumber) {
        this.mCallerNumber = callerNumber;
    }

    /**
     * Get caller id.
     * @return mCallerId.
     */
    public String getCallerId() {
        return mCallerId;
    }

    /**
     * Set caller id.
     * @param callerId.
     */
    public void setCallerId(String callerId) {
        this.mCallerId = callerId;
    }

    /**
     * Get caller number type.
     * @return mCallerNumberType.
     */
    public String getCallerNumberType() {
        return mCallerNumberType;
    }

    /**
     * Set caller number type .
     * @param callerNumberType.
     */
    public void setCallerNumberType(String callerNumberType) {
        this.mCallerNumberType = callerNumberType;
    }

    /**
     * Get caller thumbnail.
     * @return mCallerThumbnail.
     */
    public byte[] getCallerThumbnail() {
        return mCallerThumbnail;
    }

    /**
     * Set caller thumbnail.
     * @param callerThumbnail.
     */
    public void setCallerThumbnail(byte[] callerThumbnail) {
        this.mCallerThumbnail = callerThumbnail;
    }

    /**
     * Get phone state.
     * @return mPhoneState.
     */
    public int getPhoneState() {
        return mPhoneState;
    }

    /**
     * Set phone state.
     * @param phoneState.
     */
    public void setPhoneState(int phoneState) {
        this.mPhoneState = phoneState;
    }

    /**
     * Get caller duration seconds.
     * @return mCallerDurationSeconds.
     */
    public int getCallerDurationSeconds() {
        return mCallerDurationSeconds;
    }

    /**
     * Set caller duration seconds.
     * @param callerDurationSeconds.
     */
    public void setCallerDurationSeconds(int callerDurationSeconds) {
        this.mCallerDurationSeconds = callerDurationSeconds;
    }

}
