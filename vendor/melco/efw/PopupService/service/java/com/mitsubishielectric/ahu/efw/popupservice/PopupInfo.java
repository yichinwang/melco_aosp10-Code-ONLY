/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.popupservice;

import android.graphics.Rect;

import com.mitsubishielectric.ahu.efw.lib.popupservice.IPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.BaseExtPopupReqInfo;

public class PopupInfo {

    /**
     * Receipt number.
     */
    private int mReceiptNumber;
    /**
     * Display request information.
     */
    private BaseExtPopupReqInfo mPopupReqInfo;
    /**
     * Listener.
     */
    private IPopupNotificationListener mListener;
    /**
     * Requestor uid.
     */
    private int mRequestorUid;
    /**
     * Display start time(uptimeMillis).
     */
    private long mDisplayStartTime;
    /**
     * Remaining display time(msec).
     */
    private int mRemainTime;
    /**
     * Popup rectangle information about the popup view area.
     */
    private Rect mRect;
    /**
     * Popup rectangle information about the total area including popup backround region.
     */
    private Rect mTotalRect = null;
    /**
     * Type of Popup background region (None, Shade or Transparent).
     */
    private int mWindowBackground;
    /**
     * User operation.
     */
    private boolean mUserOperation;
    /**
     * Restart timer.
     */
    private boolean mRestartTimer;
    /**
     * Minimum display time has passed flag.
     */
    private boolean isMinmumDisplayTimePassed;

    /**
     * Constructor.
     *
     * @param receiptNumber Receipt number.
     * @param popupReqInfo  Display request information.
     * @param listener      Listener.
     * @param requestorUid  Requestor uid.
     */
    public PopupInfo(int receiptNumber, BaseExtPopupReqInfo popupReqInfo,
        IPopupNotificationListener listener, int requestorUid) {
        mReceiptNumber = receiptNumber;
        mPopupReqInfo = popupReqInfo;
        mListener = listener;
        mRequestorUid = requestorUid;
        mDisplayStartTime = 0;
        mRemainTime = popupReqInfo.getDisplayTimeMsec();
    }

    /**
     * Get receipt number.
     *
     * @return Receipt number.
     */
    public int getReceiptNumber() {
        return mReceiptNumber;
    }

    /**
     * Get display request information.
     *
     * @return Display request information.
     */
    public BaseExtPopupReqInfo getPopupReqInfo() {
        return mPopupReqInfo;
    }

    /**
     * Get listener.
     *
     * @return Listener.
     */
    public IPopupNotificationListener getListener() {
        return mListener;
    }

    /**
     * Get requestor uid.
     *
     * @return Requestor uid.
     */
    public int getRequestorUid() {
        return mRequestorUid;
    }

    /**
     * Get display start time.
     *
     * @return Display start time.
     */
    public long getDisplayStartTime() {
        return mDisplayStartTime;
    }

    /**
     * Set display start time.
     *
     * @param time Display start time.
     */
    public void setDisplayStartTime(long time) {
        mDisplayStartTime = time;
    }

    /**
     * Get remaining display time.
     *
     * @return Remaining display time.
     */
    public int getRemainTime() {
        return mRemainTime;
    }

    /**
     * Set remaining display time.
     *
     * @param msec Remaining display time.
     */
    public void setRemainTime(int msec) {
        mRemainTime = msec;
    }

    /**
     * Get popup rectangle information about RemoteView area.
     *
     * @return Popup rectangle information.
     */
    public Rect getRect() {
        return mRect;
    }

    /**
     * Set popup rectangle information about RemoteView area.
     *
     * @param rect Popup rectangle information.
     */
    public void setRect(Rect rect) {
        mRect = rect;
    }

    /**
     * Get popup rectangle information about total area including RemoteView and Background region.
     *
     * @return Popup rectangle information.
     */
    public Rect getTotalRect() {
        return mTotalRect;
    }

    /**
     * Set popup rectangle information about total area including RemoteView and Background region.
     *
     * @param rect Popup rectangle information.
     */
    public void setTotalRect(Rect rect) {
        mTotalRect = rect;
    }

    /**
     * Gets type of Popup background region (None, Shade or Transparent).
     *
     * @return type of Popup background region (None, Shade or Transparent).
     */
    public int getWindowBackground() {
        return mWindowBackground;
    }

    /**
     * Sets type of Popup background region (None, Shade or Transparent).
     *
     * @param windowBackground type of Popup background region (None, Shade or Transparent).
     */
    public void setWindowBackground(int windowBackground) {
        this.mWindowBackground = windowBackground;
    }

    /**
     * Get user operation.
     *
     * @return true:User operation enabled. false:Invalid user operation.
     */
    public boolean isUserOperation() {
        return mUserOperation;
    }

    /**
     * Set user operation.
     *
     * @param userOperation true:User operation enabled. false:Invalid user operation.
     */
    public void setUserOperation(boolean userOperation) {
        mUserOperation = userOperation;
    }

    /**
     * Get restart timer.
     *
     * @return
     */
    public boolean isRestartTimer() {
        return mRestartTimer;
    }

    /**
     * Set restart timer.
     *
     * @param isRestart is restart
     */
    public void setRestartTimer(boolean isRestart) {
        mRestartTimer = isRestart;
    }

    /**
     * Check if the minimum display time has passed.
     */
    public synchronized boolean isMinmumDisplayTimePassed() {
        return isMinmumDisplayTimePassed;
    }

    /**
     * Set minimum display time passed flag.
     *
     * @param true: Time has passed.  false: Time has not yet passed.
     */
    public synchronized void setMinimumDisplayTimePassed(boolean timePassed) {
        isMinmumDisplayTimePassed = timePassed;
    }
}
