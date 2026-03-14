/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.popupservice;

import android.content.Context;
import android.graphics.PixelFormat;
import android.graphics.Point;
import android.graphics.Rect;
import android.os.Handler;
import android.os.Looper;
import android.os.RemoteException;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;

import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogConstants;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclic;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData;
import com.mitsubishielectric.ahu.efw.lib.popupservice.BaseExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.IPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.LogConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.popupservice.utils.Logger;

import java.util.List;

/**
 * The class function of adding or deleting views for popups.
 */
public class PopupViewControl {

    /**
     * TAG for debug message.
     */
    private static final String TAG = Configuration.IS_SAME_TAG ? Configuration.TAG : "PopupViewControl";

    /**
     * Context.
     */
    private Context mContext;

    /**
     * Popup display layer.
     */
    private static final int POPUP_LAYER = WindowManager.LayoutParams.TYPE_NAVIGATION_BAR_PANEL;

    /**
     * Displaying popup.
     */
    private ExtPopup mDispPopup;

    /**
     * ReceiptNumber of Displaying popup.
     */
    private int mDispReceiptNumber;

    /**
     * Reference of PopupStateManager.
     */
    private PopupStateManager mPopupStateManager;
    /**
     * Reference of PopupNotificator.
     */
    private PopupNotificator mPopupNotificator;

    private WindowManager mWindowManager;

    private WindowManager.LayoutParams mLayoutParams;

    /**
     * Flag to avoid receiving touch event for previous popup.
     */
    private boolean mTouchOutsideDisabled;

    /**
     * Constructor.
     *
     * @param context Context.
     */
    PopupViewControl(final Context context) {
        mContext = context;
    }

    /**
     * Set up this class.
     *
     * @param popupStateManager Reference of PopupStateManager.
     * @param popupNotificator  Reference of PopupNotificator.
     */
    void setUp(PopupStateManager popupStateManager, PopupNotificator popupNotificator) {
        mPopupStateManager = popupStateManager;
        PopupStateManager.StackUpdateListener stackUpdateListenerImpl = (index, stackChange) -> {
            if (index == 0) {
                Handler handler = new Handler(Looper.getMainLooper());
                try {
                    mPopupStateManager.setWaitUpdate();
                    handler.post(() -> {
                        try {
                            if (stackChange) {
                                updateDisplay();
                            } else {
                                updateView();
                            }
                        } finally {
                            mPopupStateManager.notifyUpdated();
                        }
                    });
                } catch (RuntimeException e) {
                    mPopupStateManager.notifyUpdated();
                    Logger.e(TAG, "setUp", e);
                }
            }
        };
        mPopupStateManager.addStackUpdateListener(stackUpdateListenerImpl);
        mPopupNotificator = popupNotificator;
    }

    void tearDown() {
        if (mDispPopup != null && mDispPopup.getView() != null) {
            mWindowManager.removeView(mDispPopup.getView());
        }
    }

    /**
     * Popup listener implementation.
     */
    private ExtPopup.PopupListener mPopupListenerImpl = new ExtPopup.PopupListener() {
        @Override
        public void onTimeout(int receiptNumber) {
            Logger.d(TAG, "onTimeout run thread:" + Thread.currentThread().getName());
            List<PopupInfo> popupStack = mPopupStateManager.getPopupStack();
            synchronized (popupStack) {
                int index = -1;
                if (popupStack.isEmpty() ||
                        (index = mPopupStateManager.getIndexByReceiptNumber(receiptNumber)) == -1) {
                    return;
                }
                try {
                    final PopupInfo popupInfo = popupStack.get(index);

                    // logdogCyclic start
                    LogdogCyclic.getInstance(LogConstants.POPS_FID).write(
                        new LogdogCyclicData(LogConstants.LOGID_PS_ONSTATECHANGED)
                            .put(PopupConstants.DISPLAY_STATUS_DISPOSE)
                            .put(PopupConstants.DISPOSE_EXPIRED)
                            .put(popupInfo.getReceiptNumber())
                            .put(LogConstants.PS_ONSTATECHANGED_CALLNO_TIMEOUT_REQ)
                            .put(popupStack.size())
                            .make(), LogdogConstants.LOG_LEVEL_INFO);
                    // logdogCyclic end

                    popupInfo.getListener().onStateChanged(PopupConstants.DISPLAY_STATUS_DISPOSE,
                        PopupConstants.DISPOSE_EXPIRED, popupInfo.getReceiptNumber());

                    mPopupStateManager.remove(index);
                    if (mPopupStateManager.getStackSize() > 0) {
                        // Notice to the request source of the popup newly becoming the top of the stack.
                        PopupInfo newTop = mPopupStateManager.getPopupInfo(0);

                        // logdogCyclic start
                        LogdogCyclic.getInstance(LogConstants.POPS_FID).write(
                            new LogdogCyclicData(LogConstants.LOGID_PS_ONSTATECHANGED)
                                .put(PopupConstants.DISPLAY_STATUS_SHOW)
                                .put(0)
                                .put(newTop.getReceiptNumber())
                                .put(LogConstants.PS_ONSTATECHANGED_CALLNO_TIMEOUT_TOP)
                                .put(popupStack.size())
                                .make(), LogdogConstants.LOG_LEVEL_INFO);
                        // logdogCyclic end

                        newTop.getListener().onStateChanged(PopupConstants.DISPLAY_STATUS_SHOW,
                            0, newTop.getReceiptNumber());
                    }
                } catch (RemoteException e) {
                    Logger.e(TAG, "onTimeout", e);
                }

            }
        }

        @Override
        public void onMinDispTimeout() {
            Logger.d(TAG, "onMinDispTimeout run thread:" + Thread.currentThread().getName());
            List<PopupInfo> popupStack = mPopupStateManager.getPopupStack();
            synchronized (popupStack) {
                if (popupStack.isEmpty()) {
                    return;
                }
                mPopupStateManager.getPopupInfo(0).setMinimumDisplayTimePassed(true);

                if (popupStack.size() < 2) {
                    return;
                }

                BaseExtPopupReqInfo stack0ReqInfo = mPopupStateManager.getPopupInfo(0).getPopupReqInfo();
                BaseExtPopupReqInfo stack1ReqInfo = mPopupStateManager.getPopupInfo(1).getPopupReqInfo();

                ExtPopupReqInfo extStack0ReqInfo = (ExtPopupReqInfo)stack0ReqInfo;
                ExtPopupReqInfo extStack1ReqInfo = (ExtPopupReqInfo)stack1ReqInfo;
                if ((extStack0ReqInfo.getShowPriority() == extStack1ReqInfo.getShowPriority()) &&
                    (PopupConstants.SAME_PRIORITY_POPUP_AFTER_WIN)) {
                    try {
                        // logdogCyclic start
                        LogdogCyclic.getInstance(LogConstants.POPS_FID).write(
                            new LogdogCyclicData(LogConstants.LOGID_PS_ONSTATECHANGED)
                                .put(PopupConstants.DISPLAY_STATUS_DISPOSE)
                                .put(PopupConstants.DISPOSE_EXPIRED)
                                .put(popupStack.get(0).getReceiptNumber())
                                .put(LogConstants.PS_ONSTATECHANGED_CALLNO_MIN_TIMEOUT_REQ)
                                .put(popupStack.size())
                                .make(), LogdogConstants.LOG_LEVEL_INFO);
                        // logdogCyclic end

                        popupStack.get(0).getListener().onStateChanged(PopupConstants.DISPLAY_STATUS_DISPOSE,
                            PopupConstants.DISPOSE_EXPIRED, popupStack.get(0).getReceiptNumber());

                        mPopupStateManager.pop();
                        if (mPopupStateManager.getStackSize() > 0) {
                            // Notice to the request source of the popup newly becoming the top of the stack.
                            PopupInfo newTop = mPopupStateManager.getPopupInfo(0);

                            // logdogCyclic start
                            LogdogCyclic.getInstance(LogConstants.POPS_FID).write(
                                new LogdogCyclicData(LogConstants.LOGID_PS_ONSTATECHANGED)
                                    .put(PopupConstants.DISPLAY_STATUS_SHOW)
                                    .put(0)
                                    .put(newTop.getReceiptNumber())
                                    .put(LogConstants.PS_ONSTATECHANGED_CALLNO_MIN_TIMEOUT_TOP)
                                    .put(popupStack.size())
                                    .make(), LogdogConstants.LOG_LEVEL_INFO);
                            // logdogCyclic end

                            newTop.getListener().onStateChanged(PopupConstants.DISPLAY_STATUS_SHOW,
                                0, newTop.getReceiptNumber());
                        }
                    } catch (RemoteException e) {
                        Logger.e(TAG, "onMinDispTimeout", e);
                    }
                }
            }
        }

        @Override
        public void onLayout(int x, int y, int width, int height) {
            Logger.d(TAG, "onLayout run thread:" + Thread.currentThread().getName());
            List<PopupInfo> popupStack = mPopupStateManager.getPopupStack();
            synchronized (popupStack) {
                if (popupStack.isEmpty()) {
                    return;
                }
                Rect prevRect = popupStack.get(0).getRect();
                Rect rect = new Rect(x, y, x + width, y + height);  // left, top, right, bottom
              
                mTouchOutsideDisabled = false;

                // logdogCyclic start
                LogdogCyclic.getInstance(LogConstants.POPS_FID).write(
                    new LogdogCyclicData(LogConstants.LOGID_PS_ONLAYOUT)
                        .put(popupStack.get(0).getReceiptNumber())
                        .put(x)
                        .put(y)
                        .put(width)
                        .put(height)
                        .make(), LogdogConstants.LOG_LEVEL_INFO);
                // logdogCyclic end

                if (rect.equals(prevRect)) {
                    return;
                }
                popupStack.get(0).setRect(rect);

                if (mPopupNotificator != null) {
                    mPopupNotificator.notifyPopupDisplay();
                }
            }
        }

        @Override
        public void onTotalLayout(int x, int y, int width, int height) {
            Logger.d(TAG, "onTotalLayout run thread:" + Thread.currentThread().getName());
            List<PopupInfo> popupStack = mPopupStateManager.getPopupStack();
            synchronized (popupStack) {
                if (popupStack.isEmpty()) {
                    return;
                }
                PopupInfo popupInfo = popupStack.get(0);
                Rect prevRect = popupInfo.getTotalRect();
                Rect rect = null;
                if (popupInfo.getWindowBackground() != PopupConstants.WINDOW_BACKGROUND_NONE) {
                    rect = new Rect(x, y, x + width, y + height);  // left, top, right, bottom
                } else {
                    // When "Not Notify TouchEvent of Outside" is set to "unavailable", null is set
                    width = height = 0;  // to indicate in log about rect == null
                }

                // logdogCyclic start
                LogdogCyclic.getInstance(LogConstants.POPS_FID).write(
                        new LogdogCyclicData(LogConstants.LOGID_PS_ONTOTALLAYOUT)
                                .put(popupStack.get(0).getReceiptNumber())
                                .put(x)
                                .put(y)
                                .put(width)
                                .put(height)
                                .make(), LogdogConstants.LOG_LEVEL_INFO);
                // logdogCyclic end

                if (prevRect == rect  // because null
                        || (rect != null && rect.equals(prevRect))) {
                    return;
                }
                popupStack.get(0).setTotalRect(rect);
            }
        }

        @Override
        public void setWindowBackground(int windowBackground) {
            Logger.d(TAG, "setWindowBackground run thread:" + Thread.currentThread().getName());
            List<PopupInfo> popupStack = mPopupStateManager.getPopupStack();
            synchronized (popupStack) {
                if (popupStack.isEmpty()) {
                    return;
                }
                popupStack.get(0).setWindowBackground(windowBackground);
            }
        }

        @Override
        public void onTouchOutside() {
            if (mTouchOutsideDisabled) {
                // logdogCyclic start
                LogdogCyclic.getInstance(LogConstants.POPS_FID).write(
                    new LogdogCyclicData(LogConstants.LOGID_PS_TOUCHOUTSIDEDISABLED)
                        .make(), LogdogConstants.LOG_LEVEL_WARN);
                // logdogCyclic end
                return;
            }
            Logger.d(TAG, "onTouchOutside run thread:" + Thread.currentThread().getName());
            List<PopupInfo> popupStack = mPopupStateManager.getPopupStack();
            synchronized (popupStack) {
                if (popupStack.isEmpty()) {
                    return;
                }
                try {
                    // logdogCyclic start
                    LogdogCyclic.getInstance(LogConstants.POPS_FID).write(
                        new LogdogCyclicData(LogConstants.LOGID_PS_ONSTATECHANGED)
                            .put(PopupConstants.DISPLAY_STATUS_DISPOSE)
                            .put(PopupConstants.DISPOSE_TOUCH_OUTSIDE)
                            .put(popupStack.get(0).getReceiptNumber())
                            .put(LogConstants.PS_ONSTATECHANGED_CALLNO_TOUCH_OUTSIDE_REQ)
                            .put(popupStack.size())
                            .make(), LogdogConstants.LOG_LEVEL_INFO);
                    // logdogCyclic end

                    popupStack.get(0).getListener().onStateChanged(PopupConstants.DISPLAY_STATUS_DISPOSE,
                        PopupConstants.DISPOSE_TOUCH_OUTSIDE, popupStack.get(0).getReceiptNumber());

                    mPopupStateManager.pop();
                    if (mPopupStateManager.getStackSize() > 0) {
                        // Notice to the request source of the popup newly becoming the top of the stack.
                        PopupInfo newTop = mPopupStateManager.getPopupInfo(0);

                        // logdogCyclic start
                        LogdogCyclic.getInstance(LogConstants.POPS_FID).write(
                            new LogdogCyclicData(LogConstants.LOGID_PS_ONSTATECHANGED)
                                .put(PopupConstants.DISPLAY_STATUS_SHOW)
                                .put(0)
                                .put(newTop.getReceiptNumber())
                                .put(LogConstants.PS_ONSTATECHANGED_CALLNO_TOUCH_OUTSIDE_TOP)
                                .put(popupStack.size())
                                .make(), LogdogConstants.LOG_LEVEL_INFO);
                        // logdogCyclic end

                        newTop.getListener().onStateChanged(PopupConstants.DISPLAY_STATUS_SHOW,
                            0, newTop.getReceiptNumber());
                    }
                } catch (RemoteException e) {
                    Logger.e(TAG, "onTouchOutside", e);
                }

            }
        }

    };

    /**
     * Locale changed.
     */
    void localeChangeView() {
        Logger.d(TAG, "localeChangeView start run thread:" + Thread.currentThread().getName());
        synchronized (mPopupStateManager.getPopupStack()) {
            if (mDispPopup != null) {
                final View current = mDispPopup.getView();
                if (current != null && !mPopupStateManager.isStackEmpty()) {
                    // ReGenerate popup to display.
                    PopupInfo popupInfo = mPopupStateManager.getPopupInfo(0);
                    PopupBuilder builder = new PopupBuilder(mContext, popupInfo);
                    ExtPopup extPopup = builder.build();
                    if (extPopup != null) {
                        mWindowManager.removeView(current);
                        mDispPopup = extPopup;
                        mWindowManager.addView(mDispPopup.getView(), mLayoutParams);
                    } else {
                        Logger.e(TAG, "localeChangeView: error of view creation");
                    }
                }
            }
        }
    }

    /**
     * Display update.
     */
    private void updateDisplay() {
        Logger.d(TAG, "updateDisplay start run thread:" + Thread.currentThread().getName());

        if (mWindowManager == null) {
            mWindowManager = (WindowManager)mContext.getApplicationContext()
                .getSystemService(Context.WINDOW_SERVICE);
        }

        List<PopupInfo> popupStack = mPopupStateManager.getPopupStack();
        synchronized (popupStack) {
            updateDisplayRemove();

            if (mPopupStateManager.isStackEmpty()) {
                return;
            }

            // Generate popup to display.
            PopupInfo popupInfo = mPopupStateManager.getPopupInfo(0);
            PopupBuilder builder = new PopupBuilder(mContext, popupInfo);
            mDispPopup = builder.build();

            if (mDispPopup == null) {
                return;
            }
            // Maintain reception number of popup to display.
            mDispReceiptNumber = popupInfo.getReceiptNumber();

            // Updated with popup information that shows the presence or
            // absence of operation parts of the corresponding stack.
            mDispPopup.setPopupListener(mPopupListenerImpl);
            popupInfo.setUserOperation(mDispPopup.isUserOperation());

            BaseExtPopupReqInfo popupReqInfo = popupInfo.getPopupReqInfo();

            int flag;
            if (Configuration.POPUP_IS_MODAL) {
                flag = WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH;
            } else {
                flag = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL;
            }
            flag |= WindowManager.LayoutParams.FLAG_TOUCHABLE_WHEN_WAKING;

            int gravity = Gravity.CENTER;
            int posX = 0;
            int posY = 0;

            ExtPopupReqInfo extPopupReqInfo = (ExtPopupReqInfo)popupReqInfo;
            if (extPopupReqInfo.getOnScreenPosition()) {
                flag |= WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN;
            }
            Point position = extPopupReqInfo.getDisplayPosition();
            if (position != null) {
                gravity = Gravity.LEFT | Gravity.TOP;
                posX = position.x;
                posY = position.y;
            }
            if (extPopupReqInfo.getCanceledOnTouchOutside()) {
                flag |= WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH;
            }

            if (extPopupReqInfo.getConsumeOutsideTouches()) {
                mLayoutParams = new WindowManager.LayoutParams(
                        WindowManager.LayoutParams.MATCH_PARENT,
                        WindowManager.LayoutParams.MATCH_PARENT,
                        POPUP_LAYER,
                        flag,
                        PixelFormat.TRANSLUCENT);
            }
            else{
                mLayoutParams = new WindowManager.LayoutParams(
                        WindowManager.LayoutParams.WRAP_CONTENT,
                        WindowManager.LayoutParams.WRAP_CONTENT,
                        POPUP_LAYER,
                        flag,
                        PixelFormat.TRANSLUCENT);
            }

            mLayoutParams.gravity = gravity;
            mLayoutParams.x = posX;
            mLayoutParams.y = posY;

            mWindowManager.addView(mDispPopup.getView(), mLayoutParams);

            long currentTime = SystemClock.uptimeMillis();
            popupInfo.setDisplayStartTime(currentTime);

            int displayTime = popupInfo.getPopupReqInfo().getDisplayTimeMsec();
            if (displayTime > 0) {
                if (popupInfo.isRestartTimer()) {
                    Logger.d(TAG, "RestartTimer is enabled.");
                    popupInfo.setRestartTimer(false);
                    popupInfo.setRemainTime(displayTime);
                } else if ((extPopupReqInfo.getMinimumDisplayTimeMsec() == PopupConstants.NOT_SET_VALUE)
                    && (PopupConstants.DEFAULT_MINIMUM_DISPLAY_TIME_IS_DISPLAY_TIME)) {
                    Logger.d(TAG, "MinimumDisplayTime is not set and the minimum display time is the display time.");
                    popupInfo.setRemainTime(displayTime);
                }
                Logger.d(TAG, "RestartTime executes. RemainTime: " + popupInfo.getRemainTime());
                mDispPopup.startTimer(popupInfo.getRemainTime());
            }

            if (extPopupReqInfo.getMinimumDisplayTimeMsec() > 0) {
                mDispPopup.startMinDispTimer(extPopupReqInfo.getMinimumDisplayTimeMsec());
                popupInfo.setMinimumDisplayTimePassed(false);
            }

            // logdogCyclic start
            LogdogCyclic.getInstance(LogConstants.POPS_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_PS_ADDVIEW)
                    .put(mDispReceiptNumber)
                    .put(displayTime)
                    .put(popupInfo.getRemainTime())
                    .make(), LogdogConstants.LOG_LEVEL_INFO);
            // logdogCyclic end
        }
        mPopupStateManager.dumpStack();
        Logger.d(TAG, "updateDisplay end");
    }

    /**
     * Display Remove.
     */
    private void updateDisplayRemove() {
        if (mDispPopup != null) {
            // Now displaying popup.
            int index = mPopupStateManager.getIndexByReceiptNumber(mDispReceiptNumber);
            if (index >= 0) {
                // Displaying Popup turned to hold.
                PopupInfo info = mPopupStateManager.getPopupInfo(index);
                int displayTime = info.getPopupReqInfo().getDisplayTimeMsec();
                if (displayTime > 0) {
                    // Calculate remaining display time.
                    int remainTime = info.getRemainTime()
                        - (int)(SystemClock.uptimeMillis() - info.getDisplayStartTime());
                    Logger.d(TAG, "remain popup displaytime:" + displayTime
                        + " remain:" + info.getRemainTime() + " remainTime:" + remainTime);

                    ExtPopupReqInfo extPopupReqInfo = (ExtPopupReqInfo)info.getPopupReqInfo();
                    if (extPopupReqInfo.getMinimumDisplayTimeMsec() != PopupConstants.NOT_SET_VALUE) {
                        int minimumDisplayTime = extPopupReqInfo.getMinimumDisplayTimeMsec();
                        if (remainTime < minimumDisplayTime) {
                            int remainTimeOld = remainTime;
                            remainTime = minimumDisplayTime;
                            Logger.d(TAG, "minimumDisplayTime [" + remainTimeOld + "] -> [" + remainTime + "]");
                            // logdogCyclic start
                            LogdogCyclic.getInstance(LogConstants.POPS_FID).write(
                                new LogdogCyclicData(LogConstants.LOGID_PS_EXTENSION_REMAINTIME)
                                    .put(mDispReceiptNumber)
                                    .put(remainTimeOld)
                                    .put(remainTime)
                                    .make(), LogdogConstants.LOG_LEVEL_INFO);
                            // logdogCyclic end
                        }
                    }

                    Logger.d(TAG, "remain popup remaintime:" + remainTime);
                    // Update remaining display time of corresponding stack.
                    info.setRemainTime(remainTime);
                }
                info.setRect(null);
            }
            mDispPopup.stopTimer();
            mDispPopup.stopMinDispTimer();
            mTouchOutsideDisabled = true;
            mWindowManager.removeView(mDispPopup.getView());
            // logdogCyclic start
            LogdogCyclic.getInstance(LogConstants.POPS_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_PS_REMOVEVIEW)
                    .put(mDispReceiptNumber)
                    .make(), LogdogConstants.LOG_LEVEL_INFO);
            // logdogCyclic end
            mDispPopup = null;
        }
    }

    /**
     * Displaying popup update.
     */
    private void updateView() {
        Logger.d(TAG, "updateView start run thread:" + Thread.currentThread().getName());
        if (mDispPopup != null) {
            List<PopupInfo> popupStack = mPopupStateManager.getPopupStack();
            synchronized (popupStack) {
                if (popupStack.isEmpty()) {
                    return;
                }
                PopupInfo popupInfo = mPopupStateManager.getPopupInfo(0);
                if (mDispPopup instanceof ExtPopup) {
                    updateViewExt(popupInfo);
                }
            }
        }
        Logger.d(TAG, "updateView end");
    }

    /**
     * Displaying popup update.
     *
     * @param popupInfo Target popupInfo
     */
    private void updateViewExt(PopupInfo popupInfo) {
        int displayTime = popupInfo.getPopupReqInfo().getDisplayTimeMsec();
        if ((displayTime > 0) && popupInfo.isRestartTimer()) {
            Logger.d(TAG, "isRestartTimer");
            popupInfo.setRestartTimer(false);
            mDispPopup.stopTimer();
            Logger.d(TAG, "mDispPopup.restartTimer remaintime:" + popupInfo.getRemainTime());
            mDispPopup.startTimer(displayTime);
            popupInfo.setRemainTime(displayTime);

            // logdogCyclic start
            LogdogCyclic.getInstance(LogConstants.POPS_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_PS_RESTART_TIMER)
                    .put(mDispReceiptNumber)
                    .put(displayTime)
                    .put(popupInfo.getRemainTime())
                    .make(), LogdogConstants.LOG_LEVEL_INFO);
            // logdogCyclic end
        }

        // content update.
        ExtPopupReqInfo extPopupReqInfo = (ExtPopupReqInfo)popupInfo.getPopupReqInfo();
        ExtPopup extPopup = (ExtPopup)mDispPopup;
        extPopup.update(extPopupReqInfo);

        // position update.
        if (mWindowManager == null) {
            mWindowManager = (WindowManager)mContext.getApplicationContext()
                .getSystemService(Context.WINDOW_SERVICE);
        }
        Point position = extPopupReqInfo.getDisplayPosition();
        mLayoutParams.flags &= ~WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN;
        if (extPopupReqInfo.getOnScreenPosition()) {
            mLayoutParams.flags |= WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN;
        }
        if (position != null) {
            mLayoutParams.gravity = Gravity.LEFT | Gravity.TOP;
            mLayoutParams.x = position.x;
            mLayoutParams.y = position.y;
        } else {
            mLayoutParams.gravity = Gravity.CENTER;
            mLayoutParams.x = 0;
            mLayoutParams.y = 0;
        }
        mWindowManager.updateViewLayout(mDispPopup.getView(), mLayoutParams);
    }

    /**
     * isChecked.
     *
     * @param resourceId id
     * @return isChecked
     */
    boolean isChecked(int resourceId) {
        Logger.d(TAG, "isChecked");
        boolean ret = false;
        if (mDispPopup instanceof ExtPopup) {
            ret = ((ExtPopup)mDispPopup).isChecked(resourceId);
        }
        return ret;
    }
}
