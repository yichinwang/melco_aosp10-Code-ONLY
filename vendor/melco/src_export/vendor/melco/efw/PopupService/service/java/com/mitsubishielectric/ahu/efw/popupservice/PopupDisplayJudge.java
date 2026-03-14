/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.popupservice;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogConstants;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclic;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData;
import com.mitsubishielectric.ahu.efw.lib.popupservice.BaseExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupUpdateInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.IPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.LogConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.popupservice.utils.Logger;

import java.util.List;

/**
 * The class function of popup displayable judgement.
 */
public class PopupDisplayJudge {

    /**
     * TAG for debug message.
     */
    private static final String TAG = Configuration.IS_SAME_TAG ? Configuration.TAG : "PopupDisplayJudge";

    /**
     * Context.
     */
    private Context mContext;

    /**
     * Reference of PopupStateManager.
     */
    private PopupStateManager mPopupStateManager;

    /**
     * Processing thread.
     */
    private HandlerThread mThread;

    /**
     * Constructor.
     */
    public PopupDisplayJudge(final Context context) {
        mContext = context;
    }

    /**
     * Start.
     */
    public void start() {
        mThread = new HandlerThread("PopupDisplayJudge");
        mThread.start();
    }

    /**
     * Stop.
     */
    public void stop() {
        mThread.quit();
        mThread = null;
    }

    /**
     * Set up this class.
     *
     * @param popupStateManager Reference of PopupStateManager.
     */
    public void setUp(PopupStateManager popupStateManager) {
        mPopupStateManager = popupStateManager;
    }

    /**
     * Post show.
     *
     * @param receiptNumber Receipt number.
     * @param popupReqInfo  Display request information.
     * @param listener      Listener.
     * @param requestorUid  Requestor uid.
     */
    public void postShow(int receiptNumber, BaseExtPopupReqInfo popupReqInfo,
        IPopupNotificationListener listener, int requestorUid) {
        Handler handler = new Handler(mThread.getLooper());
        handler.post(() -> show(receiptNumber, popupReqInfo, listener, requestorUid));
    }

    /**
     * Show.
     *
     * @param receiptNumber Receipt number.
     * @param popupReqInfo  Display request information.
     * @param listener      Listener.
     * @param uid           Requestor uid.
     */
    public void show(int receiptNumber, BaseExtPopupReqInfo popupReqInfo,
        IPopupNotificationListener listener, int uid) {
        Logger.d(TAG, "show start run thread:" + Thread.currentThread().getName());

        List<PopupInfo> popupStack = mPopupStateManager.getPopupStack();
        synchronized (popupStack) {
            try {
                mPopupStateManager.waitUpdate();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }

            if (popupStack.size() >= Configuration.POPUP_STACK_MAX) {
                Logger.d(TAG, "Popup stack size over!");
                // logdogCyclic start
                LogdogCyclic.getInstance(LogConstants.POPS_FID).write(
                    new LogdogCyclicData(LogConstants.LOGID_PS_POPUP_STACK_SIZE_OVER)
                        .put(popupStack.size())
                        .make(), LogdogConstants.LOG_LEVEL_ERROR);
                // logdogCyclic end
                return;
            }

            JudgeShowResult result = judgeShow(popupStack, popupReqInfo);

            // Stack update notice of top loser (to notify before update).
            if (result.mOppDisplayStatus != -1) {
                try {
                    int extInfo = (result.mOppDisplayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE)
                        ? PopupConstants.DISPOSE_OTHER_REQUEST : 0;

                    // logdogCyclic start
                    LogdogCyclic.getInstance(LogConstants.POPS_FID).write(
                        new LogdogCyclicData(LogConstants.LOGID_PS_ONSTATECHANGED)
                            .put(result.mOppDisplayStatus)
                            .put(extInfo)
                            .put(result.mOppPopupInfo.getReceiptNumber())
                            .put(LogConstants.PS_ONSTATECHANGED_CALLNO_SHOW_JUDGE_TOP)
                            .put(popupStack.size())
                            .make(), LogdogConstants.LOG_LEVEL_INFO);
                    // logdogCyclic end

                    result.mOppPopupInfo.getListener().onStateChanged(result.mOppDisplayStatus,
                        extInfo, result.mOppPopupInfo.getReceiptNumber());
                } catch (RemoteException e) {
                    e.printStackTrace();
                }
            }
            // Stack update of winner.
            if ((result.mOppDisplayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE)
                && (result.mReqDisplayStatus != PopupConstants.DISPLAY_STATUS_SHOW)) {
                mPopupStateManager.pop();
            }

            // Stack update for request.
            PopupInfo popupInfo = new PopupInfo(receiptNumber, popupReqInfo, listener, uid);
            if (result.mReqDisplayStatus == PopupConstants.DISPLAY_STATUS_SHOW) {
                if (result.mOppDisplayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
                    mPopupStateManager.replace(popupInfo);
                } else {
                    mPopupStateManager.push(popupInfo);
                }
            } else if (result.mReqDisplayStatus == PopupConstants.DISPLAY_STATUS_REMAIN) {
                mPopupStateManager.insert(result.mReqInsertPos, popupInfo);
            }

            // Stack update notice for request.
            try {
                int extInfo = (result.mReqDisplayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE)
                    ? PopupConstants.DISPOSE_OTHER_REQUEST : 0;

                // logdogCyclic start
                LogdogCyclic.getInstance(LogConstants.POPS_FID).write(
                    new LogdogCyclicData(LogConstants.LOGID_PS_ONSTATECHANGED)
                        .put(result.mReqDisplayStatus)
                        .put(extInfo)
                        .put(receiptNumber)
                        .put(LogConstants.PS_ONSTATECHANGED_CALLNO_SHOW_JUDGE_REQ)
                        .put(popupStack.size())
                        .make(), LogdogConstants.LOG_LEVEL_INFO);
                // logdogCyclic end

                listener.onStateChanged(result.mReqDisplayStatus, extInfo, receiptNumber);
            } catch (RemoteException e) {
                e.printStackTrace();
            }
        }

        //mPopupStateManager.dumpStack(); // for debug
        Logger.d(TAG, "show end");
    }

    /**
     * Winning or losing judgment result.
     */
    static class JudgeShowResult {
        int mReqDisplayStatus = -1;
        int mReqInsertPos = 0;
        int mOppDisplayStatus = -1;
        PopupInfo mOppPopupInfo = null;
    }

    /**
     * Winning or losing judgment when show request.
     *
     * @param popupStack   Popup stack.
     * @param popupReqInfo Display request information.
     * @return Winning or losing judgment result.
     */
    private JudgeShowResult judgeShow(List<PopupInfo> popupStack, BaseExtPopupReqInfo popupReqInfo) {
        Logger.d(TAG, "judgeShow start");
        JudgeShowResult result = new JudgeShowResult();

        if (mPopupStateManager.isStackEmpty()) {
            result.mReqDisplayStatus = PopupConstants.DISPLAY_STATUS_SHOW;    // req popup push
            Logger.d(TAG, "judgeShow end because stack is empty.");
            return result;
        }

        boolean isLoopEnd = false;
        for (int i = 0; i < popupStack.size(); i++) {
            if (!PopupConstants.SAME_PRIORITY_POPUP_AFTER_WIN) {
                isLoopEnd = judgeWhenBeforeWins(popupReqInfo, result, i, popupStack);
            } else {
                Logger.d(TAG, "judgeShow after win");
                if (!PopupConstants.SAME_PRIORITY_POPUP_APPLY_MINIMUM_DISPLAY_TIME) {
                    isLoopEnd = judgeWhenAfterWinsAndNotApplyMinimumDisplayTime(popupReqInfo, result, i, popupStack);
                } else {
                    isLoopEnd = judgeWhenAfterWinsAndApplyMinimumDisplayTime(popupReqInfo, result, i, popupStack);
                }
            }
            if (isLoopEnd) break;
        }
        Logger.d(TAG, "judgeShow end");
        return result;
    }

    /**
     * This function judges the priority when setting before win.
     *
     * @param popupReqinfo Request side popup info.
     * @param result       Winning judgment result.
     * @param index        Stack's index.
     * @param popupInfo    compare stack.
     * @return Whether the loop ends.
     */
    private boolean judgeWhenBeforeWins(BaseExtPopupReqInfo popupReqInfo, JudgeShowResult result, int index,
        List<PopupInfo> popupStack) {
        Logger.d(TAG, "judgeShow before win");

        boolean isLoopEnd = false;
        int oppShowPriority = popupStack.get(index).getPopupReqInfo().getShowPriority();

        if (popupReqInfo.getShowPriority() > oppShowPriority) {
            judgeShowReqWin(result, index, popupStack.get(index));
            isLoopEnd = true;
        } else {
            isLoopEnd = judgeShowReqLose(popupReqInfo, result, index, popupStack);
        }
        return isLoopEnd;
    }

    /**
     * This function judges the priority when setting after win and not apply minimum display time.
     *
     * @param popupReqinfo Request side popup info.
     * @param result       Winning judgment result.
     * @param index        Stack's index.
     * @param popupInfo    compare stack.
     * @return Whether the loop ends.
     */
    private boolean judgeWhenAfterWinsAndNotApplyMinimumDisplayTime(BaseExtPopupReqInfo popupReqInfo, JudgeShowResult result,
        int index, List<PopupInfo> popupStack) {
        Logger.d(TAG, "judgeShow after win and not apply minimum display time");

        boolean isLoopEnd = false;
        int oppShowPriority = popupStack.get(index).getPopupReqInfo().getShowPriority();

        if (popupReqInfo.getShowPriority() >= oppShowPriority) {
            judgeShowReqWin(result, index, popupStack.get(index));
            isLoopEnd = true;
        } else {
            isLoopEnd = judgeShowReqLose(popupReqInfo, result, index, popupStack);
        }
        return isLoopEnd;
    }

    /**
     * This function judges the priority when setting after win and apply minimum display time.
     *
     * @param popupReqinfo Request side popup info.
     * @param result       Winning judgment result.
     * @param index        Stack's index.
     * @param popupInfo    compare stack.
     * @return Whether the loop ends.
     */
    private boolean judgeWhenAfterWinsAndApplyMinimumDisplayTime(BaseExtPopupReqInfo popupReqInfo, JudgeShowResult result,
        int index, List<PopupInfo> popupStack) {
        Logger.d(TAG, "judgeShow after win and apply minimum display time");

        boolean isLoopEnd = false;
        int oppShowPriority = popupStack.get(index).getPopupReqInfo().getShowPriority();

        if (popupReqInfo.getShowPriority() > oppShowPriority) {
            judgeShowReqWin(result, index, popupStack.get(index));
            isLoopEnd = true;
        } else if (popupReqInfo.getShowPriority() == oppShowPriority) {
            isLoopEnd = judgeWhenAfterWinsAndSamePriority(popupReqInfo, result, index, popupStack);
        } else {
            isLoopEnd = judgeShowReqLose(popupReqInfo, result, index, popupStack);
        }

        return isLoopEnd;
    }

    /**
     * This function judges the priority when setting after win and same priority popup.
     *
     * @param popupReqinfo Request side popup info.
     * @param result       Winning judgment result.
     * @param index        Stack's index.
     * @param popupInfo    compare stack.
     * @return Whether the loop ends.
     */
    private boolean judgeWhenAfterWinsAndSamePriority(BaseExtPopupReqInfo popupReqInfo, JudgeShowResult result,
        int index, List<PopupInfo> popupStack) {
        Logger.d(TAG, "judgeShow after win and same priority");
        boolean isLoopEnd = false;
        BaseExtPopupReqInfo oppPopupReqInfo = popupStack.get(index).getPopupReqInfo();
        ExtPopupReqInfo oppExtPopupReqInfo = (ExtPopupReqInfo)oppPopupReqInfo;

        if ((PopupConstants.DEFAULT_MINIMUM_DISPLAY_TIME_IS_DISPLAY_TIME)
            && (oppExtPopupReqInfo.getMinimumDisplayTimeMsec() == PopupConstants.NOT_SET_VALUE)) {
            Logger.d(TAG, "The minimum display time is the display time. Time: "
                + oppExtPopupReqInfo.getDisplayTimeMsec());
            oppExtPopupReqInfo.setMinimumDisplayTimeMsec(oppExtPopupReqInfo.getDisplayTimeMsec());
        }

        if (oppExtPopupReqInfo.getMinimumDisplayTimeMsec() <= 0) {
            judgeShowReqWin(result, index, popupStack.get(index));
            isLoopEnd = true;
        } else if ((index == 0) && (popupStack.get(index).isMinmumDisplayTimePassed())) {
            judgeShowReqWinWithDisplayPopupTimePassed(result, popupStack.get(index));
            isLoopEnd = true;
        } else {
            // At the same priority and exist minimum display time, insert next index position.
            isLoopEnd = judgeShowRemainDisplayStatus(result, index, popupStack.size(), true);
        }

        return isLoopEnd;
    }

    /**
     * This function sets the status if the request popup loses.
     *
     * @param popupReqinfo Request side popup info.
     * @param result       Winning judgment result.
     * @param index        Stack's index.
     * @param popupInfo    compare stack.
     * @return Whether the loop ends.
     */
    private boolean judgeShowReqLose(BaseExtPopupReqInfo popupReqInfo, JudgeShowResult result, int index,
        List<PopupInfo> popupStack) {
        Logger.d(TAG, "judgeShowReqLose");
        boolean isLoopEnd = false;
        switch (popupReqInfo.getRemovalType()) {
            case PopupConstants.REMOVAL_TYPE_DISPOSE:
                result.mReqDisplayStatus = PopupConstants.DISPLAY_STATUS_DISPOSE;
                isLoopEnd = true;
                Logger.d(TAG, "The result of judgeShowReqLose is disposed.");
                break;
            case PopupConstants.REMOVAL_TYPE_REMAIN:
                isLoopEnd = judgeShowRemainDisplayStatus(result, index, popupStack.size(), false);
                break;

            default:
                Logger.d(TAG, "This case is unexpected.");
                break;
        }
        return isLoopEnd;
    }

    /**
     * This function sets the status if the request popup wins.
     *
     * @param result    Winning judgment result.
     * @param index     Stack's index.
     * @param popupInfo Won stack.
     */
    private void judgeShowReqWin(JudgeShowResult result, int index, PopupInfo popupInfo) {
        Logger.d(TAG, "judgeShowReqWin");
        if (index == 0) {
            // Opp is stack top.
            result.mReqDisplayStatus = PopupConstants.DISPLAY_STATUS_SHOW;
            result.mOppPopupInfo = popupInfo;
            int oppRemovalType = popupInfo.getPopupReqInfo().getRemovalType();
            switch (oppRemovalType) {
                case PopupConstants.REMOVAL_TYPE_DISPOSE:
                    result.mOppDisplayStatus = PopupConstants.DISPLAY_STATUS_DISPOSE;
                    break;
                case PopupConstants.REMOVAL_TYPE_REMAIN:
                    result.mOppDisplayStatus = PopupConstants.DISPLAY_STATUS_REMAIN;
                    break;
                default:
                    break;
            }
        } else {
            // Opp is not stack top.
            result.mReqDisplayStatus = PopupConstants.DISPLAY_STATUS_REMAIN;
            result.mReqInsertPos = index;
        }
    }

    /**
     * This function sets the status if the request popup wins and display popup time passed.
     *
     * @param result    Winning judgment result.
     * @param index     Stack's index.
     * @param popupInfo Won stack.
     */
    private void judgeShowReqWinWithDisplayPopupTimePassed(JudgeShowResult result, PopupInfo popupInfo) {
        Logger.d(TAG, "judgeShowReqWinWithDisplayPopupTimePassed");
        result.mReqDisplayStatus = PopupConstants.DISPLAY_STATUS_SHOW;
        result.mOppPopupInfo = popupInfo;
        result.mOppDisplayStatus = PopupConstants.DISPLAY_STATUS_DISPOSE;
    }

    /**
     * Judge result lose with remain.
     *
     * @param result Losing judgment result.
     * @param index  Stack's index.
     * @param index  Stack's size.
     * @return Whether the loop ends.
     */
    private boolean judgeShowRemainDisplayStatus(JudgeShowResult result, int index, int size, boolean isSamePriority) {
        Logger.d(TAG, "judgeShowRemainDisplayStatus");
        boolean isLoopEnd = false;
        if (isSamePriority || (index == (size - 1))) {
            result.mReqDisplayStatus = PopupConstants.DISPLAY_STATUS_REMAIN;
            result.mReqInsertPos = index + 1;
            isLoopEnd = true;
        }
        return isLoopEnd;
    }

    /**
     * Post cancel.
     *
     * @param receiptNumber Receipt number.
     * @param needReply     State change notice required.
     */
    public void postCancel(int receiptNumber, boolean needReply) {
        Handler handler = new Handler(mThread.getLooper());
        handler.post(() -> cancel(receiptNumber, needReply));
    }

    /**
     * Post cancel.
     *
     * @param uid Target uid.
     */
    public void postCancel(int uid) {
        Handler handler = new Handler(mThread.getLooper());
        handler.post(() -> cancel(uid));
    }

    /**
     * Cancel.
     *
     * @param receiptNumber Receipt number.
     * @param needReply     State change notice required.
     */
    public void cancel(int receiptNumber, boolean needReply) {
        Logger.d(TAG, "cancel receiptNumber start run thread:" + Thread.currentThread().getName());

        List<PopupInfo> popupStack = mPopupStateManager.getPopupStack();
        synchronized (popupStack) {
            try {
                mPopupStateManager.waitUpdate();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }

            int index = mPopupStateManager.getIndexByReceiptNumber(receiptNumber);
            if (index >= 0) {
                if (needReply) {
                    // Notification of update result (dispose) to requester.
                    try {
                        // logdogCyclic start
                        LogdogCyclic.getInstance(LogConstants.POPS_FID).write(
                            new LogdogCyclicData(LogConstants.LOGID_PS_ONSTATECHANGED)
                                .put(PopupConstants.DISPLAY_STATUS_DISPOSE)
                                .put(PopupConstants.DISPOSE_CANCELED)
                                .put(receiptNumber)
                                .put(LogConstants.PS_ONSTATECHANGED_CALLNO_CANCEL_REQ)
                                .put(popupStack.size())
                                .make(), LogdogConstants.LOG_LEVEL_INFO);
                        // logdogCyclic end

                        mPopupStateManager.getPopupInfo(index).getListener().onStateChanged(
                            PopupConstants.DISPLAY_STATUS_DISPOSE, PopupConstants.DISPOSE_CANCELED, receiptNumber);
                    } catch (RemoteException e) {
                        e.printStackTrace();
                    }
                }
                // Stack update.
                mPopupStateManager.remove(index);
                if ((index == 0) && (!mPopupStateManager.isStackEmpty())) {
                    // top remove.
                    // Notice to the request source of the popup newly becoming the top of the stack.
                    PopupInfo newTop = mPopupStateManager.getPopupInfo(0);
                    try {
                        // logdogCyclic start
                        LogdogCyclic.getInstance(LogConstants.POPS_FID).write(
                            new LogdogCyclicData(LogConstants.LOGID_PS_ONSTATECHANGED)
                                .put(PopupConstants.DISPLAY_STATUS_SHOW)
                                .put(0)
                                .put(newTop.getReceiptNumber())
                                .put(LogConstants.PS_ONSTATECHANGED_CALLNO_CANCEL_TOP)
                                .put(popupStack.size())
                                .make(), LogdogConstants.LOG_LEVEL_INFO);
                        // logdogCyclic end

                        newTop.getListener().onStateChanged(PopupConstants.DISPLAY_STATUS_SHOW,
                            0, newTop.getReceiptNumber());
                    } catch (RemoteException e) {
                        e.printStackTrace();
                    }
                }
            }
        }
        Logger.d(TAG, "cancel receiptNumber end");
    }

    /**
     * Cancel.
     *
     * @param uid Target uid.
     */
    public void cancel(int uid) {
        Logger.d(TAG, "cancel uid start run thread:" + Thread.currentThread().getName());
        List<PopupInfo> popupStack = mPopupStateManager.getPopupStack();
        synchronized (popupStack) {
            try {
                mPopupStateManager.waitUpdate();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }

            for (int i = mPopupStateManager.getStackSize() - 1; i >= 0; i--) {
                PopupInfo info = mPopupStateManager.getPopupInfo(i);
                if (info.getRequestorUid() == uid) {
                    mPopupStateManager.remove(i);
                    if ((i == 0) && (!mPopupStateManager.isStackEmpty())) {
                        // top remove.
                        // Notice to the request source of the popup newly becoming the top of the stack.
                        PopupInfo newTop = mPopupStateManager.getPopupInfo(0);
                        try {
                            // logdogCyclic start
                            LogdogCyclic.getInstance(LogConstants.POPS_FID).write(
                                new LogdogCyclicData(LogConstants.LOGID_PS_ONSTATECHANGED)
                                    .put(PopupConstants.DISPLAY_STATUS_SHOW)
                                    .put(0)
                                    .put(newTop.getReceiptNumber())
                                    .put(LogConstants.PS_ONSTATECHANGED_CALLNO_CANCEL_UID_TOP)
                                    .put(popupStack.size())
                                    .make(), LogdogConstants.LOG_LEVEL_INFO);
                            // logdogCyclic end

                            newTop.getListener().onStateChanged(PopupConstants.DISPLAY_STATUS_SHOW,
                                0, newTop.getReceiptNumber());
                        } catch (RemoteException e) {
                            e.printStackTrace();
                        }
                    }
                }
            }
        }
        Logger.d(TAG, "cancel uid end");
    }

    /**
     * post update.
     *
     * @param receiptNumber   number
     * @param popupUpdateInfo info
     */
    public void postUpdate(int receiptNumber, ExtPopupUpdateInfo popupUpdateInfo) {
        Handler handler = new Handler(mThread.getLooper());
        handler.post(() -> update(receiptNumber, popupUpdateInfo));
    }

    /**
     * update.
     *
     * @param receiptNumber   number
     * @param popupUpdateInfo info
     */
    public void update(int receiptNumber, ExtPopupUpdateInfo popupUpdateInfo) {
        Logger.d(TAG, "update uid start run thread:" + Thread.currentThread().getName());
        List<PopupInfo> popupStack = mPopupStateManager.getPopupStack();
        synchronized (popupStack) {
            int index = mPopupStateManager.getIndexByReceiptNumber(receiptNumber);
            if (index >= 0) {
                PopupInfo target = popupStack.get(index);

                // Strings update.
                updateString(popupUpdateInfo, target);

                // Images update.
                updateImage(popupUpdateInfo, target);

                // OperationEnabled update.
                if (popupUpdateInfo.isSetOperationEnabled()) {
                    target.getPopupReqInfo().setOperationEnabled(popupUpdateInfo.getOperationEnabled());
                }

                ExtPopupReqInfo extPopupReqInfo = (ExtPopupReqInfo)target.getPopupReqInfo();
                if (popupUpdateInfo.getOperationEnabledParts() != null) {
                    // OperationEnabledParts update.
                    extPopupReqInfo.setOperationEnabledParts(popupUpdateInfo.getOperationEnabledParts());
                }
                // Display position update.
                if (popupUpdateInfo.isSetDisplayPosition()) {
                    extPopupReqInfo.setDisplayPosition(popupUpdateInfo.getDisplayPosition(),
                        popupUpdateInfo.getOnScreenPosition());
                }
                // Progress update.
                if (popupUpdateInfo.getProgress() != null) {
                    extPopupReqInfo.setProgress(popupUpdateInfo.getProgress());
                } else {
                    extPopupReqInfo.setProgress(null);
                }

                // BackgoundImages update.
                updateBackgroundImage(popupUpdateInfo, extPopupReqInfo);

                // Text colors update.
                updateTextColor(popupUpdateInfo, extPopupReqInfo);

                // Visibility update.
                updateVisibility(popupUpdateInfo, extPopupReqInfo);

                // Restart timer update.
                target.setRestartTimer(popupUpdateInfo.getRestartTimer());

                mPopupStateManager.update(index, target);
            }
        }
        Logger.d(TAG, "update uid end");
    }

    /**
     * Update String.
     *
     * @param popupUpdateInfo info
     * @param target          update target
     */
    private void updateString(ExtPopupUpdateInfo popupUpdateInfo, PopupInfo target) {
        Bundle displayStrings = popupUpdateInfo.getDisplayStrings();
        if (displayStrings == null) {
            return;
        }

        Bundle targetStrings = target.getPopupReqInfo().getDisplayStrings();
        if (targetStrings == null) {
            target.getPopupReqInfo().setDisplayStrings(displayStrings);
            return;
        }

        for (final String key : displayStrings.keySet()) {  // param loop
            for (final String targetKey : targetStrings.keySet()) {  // stack elem loop
                if (key.equals(targetKey)) {
                    targetStrings.remove(key);
                    break;
                }
            }
            targetStrings.putString(key, displayStrings.getString(key));
        }
    }

    /**
     * Update Image.
     *
     * @param popupUpdateInfo info
     * @param target          update target
     */
    private void updateImage(ExtPopupUpdateInfo popupUpdateInfo, PopupInfo target) {
        Bundle targetImages = target.getPopupReqInfo().getDisplayImages(); // old
        Bundle displayImages = popupUpdateInfo.getDisplayImages(); // new
        if (targetImages == null) {
            target.getPopupReqInfo().setDisplayImages(displayImages);
        } else {
            if (displayImages != null) { // add all new normal
                targetImages.putAll(displayImages);
            }
        }
    }

    /**
     * Update Background Image.
     *
     * @param popupUpdateInfo info
     * @param extPopupReqInfo update target
     */
    private void updateBackgroundImage(ExtPopupUpdateInfo popupUpdateInfo, ExtPopupReqInfo extPopupReqInfo) {
        Bundle targetBackgroundImages = extPopupReqInfo.getDisplayBackgroundImages(); // old
        Bundle backgroundImages = popupUpdateInfo.getDisplayBackgroundImages(); // new
        if (targetBackgroundImages == null) {
            extPopupReqInfo.setDisplayBackgroundImages(backgroundImages);
        } else {
            // Large image is not support. So, There is not large image erase logic.

            if (backgroundImages != null) { // add all new normal
                targetBackgroundImages.putAll(backgroundImages);
            }
        }
    }

    /**
     * Update Text Color.
     *
     * @param popupUpdateInfo info
     * @param extPopupReqInfo update target
     */
    private void updateTextColor(ExtPopupUpdateInfo popupUpdateInfo, ExtPopupReqInfo extPopupReqInfo) {
        Bundle targetTextColors = extPopupReqInfo.getTextColor(); // old
        Bundle textColors = popupUpdateInfo.getTextColor(); // new
        if (targetTextColors == null) {
            extPopupReqInfo.setTextColor(textColors);
        } else {
            if (textColors != null) { // add all new text colors
                targetTextColors.putAll(textColors);
            }
        }
    }

    /**
     * Update Visibility.
     *
     * @param popupUpdateInfo info
     * @param extPopupReqInfo update target
     */
    private void updateVisibility(ExtPopupUpdateInfo popupUpdateInfo, ExtPopupReqInfo extPopupReqInfo) {
        Bundle targetVisibility = extPopupReqInfo.getVisibility(); // old
        Bundle visibility = popupUpdateInfo.getVisibility(); // new
        if (targetVisibility == null) {
            extPopupReqInfo.setVisibility(visibility);
        } else {
            if (visibility != null) { // add all new Visibility
                targetVisibility.putAll(visibility);
            }
        }
    }

}
