/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement;

import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;

public final class RequestObject {

    public static final int REQUEST_TYPE_SOURCE_CHANGE_START = 1;
    public static final int REQUEST_TYPE_SOURCE_CHANGE_END = 2;
    public static final int REQUEST_TYPE_INTERRUPT_START = 3;
    public static final int REQUEST_TYPE_INTERRUPT_STOP = 4;
    public static final int REQUEST_TYPE_INTERRUPT_CANCEL = 5;

    /**
     * Signal Source has become active
     * <p>
     * 7.1.6.2.1 Signal Source (R1L Add)
     */
    public static final int REQUEST_TYPE_SIGNAL_SOURCE_ACTIVE = 6;

    /**
     * Signal Source has become inactive
     * <p>
     * 7.1.6.2.1 Signal Source (R1L Add)
     */
    public static final int REQUEST_TYPE_SIGNAL_SOURCE_INACTIVE = 7;

    /**
     * Confirmation Tone has started playback
     * <p>
     * 7.1.6.2.2 Confirmation Tones (R1L Add)
     */
    public static final int REQUEST_TYPE_CONF_TONE_PLAY_START = 8;

    /**
     * Confirmation Tone has stopped playback
     * <p>
     * 7.1.6.2.2 Confirmation Tones (R1L Add)
     */
    public static final int REQUEST_TYPE_CONF_TONE_PLAY_STOP = 9;

    /**
     * Entertainment and Information Alert has started playback
     * <p>
     * 7.1.6.2.3 Entertainment and Information Alerts (R1L Add)
     */
    public static final int REQUEST_TYPE_ALERT_PLAY_START = 10;

    /**
     * Entertainment and Information Alert has stopped playback
     * <p>
     * 7.1.6.2.3 Entertainment and Information Alerts (R1L Add)
     */
    public static final int REQUEST_TYPE_ALERT_PLAY_STOP = 11;

    /**
     * Stop all audio sources in Shutdown and SuspendToRam.
     * Should notify all audio sources in parallel
     * <p>
     * 6.3.1.8.2 Sound control in Shutdown and 6.3.1.8.3 Sound control in SuspendToRam/Resume
     */
    public static final int REQUEST_TYPE_STOP_ALL = 12;

    /**
     * 6.3.1.3.9.1 mode off
     */
    public static final int REQUEST_TYPE_AUDIO_MODE_OFF = 13;

    /**
     * 6.3.1.3.9.2 mode on
     */
    public static final int REQUEST_TYPE_AUDIO_MODE_ON = 14;

    /**
     * 6.3.1.3.9.3 mode on(Not start Entertainment)
     */
    public static final int REQUEST_TYPE_AUDIO_MODE_ON_NOT_START_ENTERTAINMENT = 15;

    /**
     * Audio Focus request from 2ndPartyApp/3rdPartyApp/PrivilegedApp
     */
    public static final int REQUEST_TYPE_3RD_REQUEST_FOCUS = 16;

    /**
     * Audio Focus abandon from 2ndPartyApp/3rdPartyApp/PrivilegedApp
     */
    public static final int REQUEST_TYPE_3RD_ABANDON_FOCUS = 17;

    /**
     * 6.3.1.3.3.4 Basic sequence (TA cancel)
     */
    public static final int REQUEST_TYPE_TA_CANCEL = 18;

    /**
     * Mute Control Request
     * <p>
     * 6.3.1.5.5.2 Mute control from 1stPartyApp/AppService
     */
    public static final int REQUEST_ENTERTAINMENT_MUTE_CONTROL = 19;

    /**
     * Forced Entertainment source change start
     * <p>
     * 6.3.1.3.10 Entertainment source change at Profile Change
     */
    public static final int REQUEST_TYPE_FORCE_SOURCE_CHANGE_START = 20;

    /**
     * Sequence Number(0x01 - 0xFF)
     */
    private int mSeqNo;

    /**
     * Audio Source Type
     */
    private int mAudioSourceId;

    /**
     * Audio Session Id
     */
    private String mSessionId;

    /**
     * Audio Request Type
     */
    private int mRequestType;

    /**
     * status change source
     */
    private boolean mChangeSource;

    /**
     * current status
     */
    private int mCurrentStatus;

    /**
     * Audio Source Type
     */
    private int mAudioSourceType;

    /**
     * Object parameter to pass to action callback
     */
    private Object mParameter;

    /**
     * Reason for entertainment and information action
     *
     * @see AudioModeManager#REASON_SOURCE_CHANGE
     * @see AudioModeManager#REASON_INTERRUPT
     * @see AudioModeManager#REASON_SHUTDOWN
     * @see AudioModeManager#REASON_AUDIOMODE
     */
    private int mReason;

    /**
     * Constructor
     *
     * @param seqNo         Sequence No
     * @param audioSourceId Audio Source Id
     * @param sessionId     ID of the session
     */
    public RequestObject(int seqNo, int audioSourceId, String sessionId) {
        // Sequence Number
        mSeqNo = seqNo;
        // Audio Source Id
        mAudioSourceId = audioSourceId;
        // Audio Session Id
        mSessionId = sessionId;
    }

    /**
     * Copy constructor
     * @param requestObject object that should be copied
     */
    public RequestObject(RequestObject requestObject) {
        mSeqNo = requestObject.getSeqNo();
        mAudioSourceId = requestObject.getAudioSourceId();
        mAudioSourceType = requestObject.getAudioSourceType();
        mCurrentStatus = requestObject.getCurrentStatus();
        mChangeSource = requestObject.getChangeSource();
        mParameter = requestObject.getParameter();
        mReason = requestObject.getReason();
        mRequestType = requestObject.getRequestType();
        mSessionId = requestObject.getSessionId();
    }

    /**
     * Set the source has been changed flag
     */
    public void setSourceChanged(boolean newStatus) {
        mChangeSource = newStatus;
    }

    /**
     * @return true if this source has been changed
     */
    public boolean getChangeSource() {
        return mChangeSource;
    }

    /**
     * Set requestType
     */
    public void setRequestType(int requestType) {
        mRequestType = requestType;
    }

    /**
     * Get mSessionId
     *
     * @return Session ID
     */
    public String getSessionId() {
        return mSessionId;
    }

    /**
     * Get requestType
     *
     * @return request type
     */
    public int getRequestType() {
        return mRequestType;
    }


    /**
     * Set setCurrentStatus
     */
    public void setCurrentStatus(int newStatus) {
        mCurrentStatus = newStatus;
    }


    /**
     * Get mCurrentStatus
     *
     * @return current status
     */
    public int getCurrentStatus() {
        return mCurrentStatus;
    }


    /**
     * Get Sequence No
     *
     * @return Sequence No
     */
    public int getSeqNo() {
        return mSeqNo;
    }

    /**
     * Get Audio Source Id
     *
     * @return Audio Source Id
     */
    public int getAudioSourceId() {
        return mAudioSourceId;
    }

    /**
     * Set Audio Source Id
     *
     * @param audioSourceId Audio Source ID
     */
    public void setAudioSourceId(int audioSourceId) {
        mAudioSourceId = audioSourceId;
    }

    /**
     * Get Audio Stream Type
     *
     * @return Audio Stream Type
     */
    public int getAudioSourceType() {
        return mAudioSourceType;
    }

    /**
     * Set Audio Stream Type
     *
     * @param audioStreamType Audio Stream Type
     */
    public void setAudioSourceType(int audioStreamType) {
        mAudioSourceType = audioStreamType;
    }

    public Object getParameter() {
        return mParameter;
    }

    public void setParameter(Object parameter) {
        mParameter = parameter;
    }

    /**
     * Get mReason
     *
     * @return reason for entertainment and information action
     */
    @AudioModeManager.Reason
    public int getReason() {
        return mReason;
    }

    /**
     * Set reason for entertainment and information action
     *
     * @param reason reason for entertainment and information action
     */
    public void setReason(@AudioModeManager.Reason int reason) {
        mReason = reason;
    }

    public boolean isStartOrResume() {
        return mCurrentStatus == AudioModeManager.ACTION_START
                || mCurrentStatus == AudioModeManager.ACTION_RESUME;
    }

    boolean isStopOrPause() {
        return mCurrentStatus == AudioModeManager.ACTION_STOP
                || mCurrentStatus == AudioModeManager.ACTION_PAUSE;
    }
}
