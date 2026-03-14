/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.popupservice;

import android.content.Context;
import android.os.Bundle;

import com.mitsubishielectric.ahu.efw.lib.popupservice.BaseExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.popupservice.utils.Logger;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The class function of popup state management.
 */
public class PopupStateManager {

    /**
     * TAG for debug message.
     */
    private static final String TAG = Configuration.IS_SAME_TAG ? Configuration.TAG : "PopupStateManager";

    /**
     * Context.
     */
    private Context mContext;

    /**
     * Popup stack.
     */
    private final List<PopupInfo> mPopupStack = Collections.synchronizedList(new ArrayList<PopupInfo>());

    /**
     * Wait for update flag.
     */
    private boolean mWaitUpdate;

    /**
     * Release waiting for update.
     */
    void notifyUpdated() {
        synchronized (mPopupStack) {
            Logger.d(TAG, "notifyUpdated");
            mWaitUpdate = false;
            mPopupStack.notifyAll();
        }
    }

    /**
     * Set update wait.
     */
    void setWaitUpdate() {
        synchronized (mPopupStack) {
            Logger.d(TAG, "setWaitUpdate");
            mWaitUpdate = true;
        }
    }

    /**
     * Check if wating for updates.
     */
    boolean isWaitUpdate() {
        synchronized (mPopupStack) {
            Logger.d(TAG, "isWaitUpdate : " + mWaitUpdate);
            return mWaitUpdate;
        }
    }

    /**
     * Wait for updates.
     */
    void waitUpdate() throws InterruptedException {
        synchronized (mPopupStack) {
            while (mWaitUpdate) {
                Logger.d(TAG, "waitUpdate");
                mPopupStack.wait(1000);
            }
        }
    }

    /**
     * Stack information update notification listener interface.
     */
    public interface StackUpdateListener {
        void onStackUpdate(int index, boolean stackChange);
    }

    /**
     * Stack information update notification listener.
     */
    private final List<StackUpdateListener> mStackUpdateListeners = new ArrayList<>();

    /**
     * Constructor.
     */
    public PopupStateManager(final Context context) {
        mContext = context;
    }

    /**
     * Get number of stack storage.
     *
     * @return Number of stack storage
     */
    public int getStackSize() {
        return mPopupStack.size();
    }

    /**
     * Stack empty check.
     *
     * @return true:Stack is empty. false:Stack is not empty.
     */
    public boolean isStackEmpty() {
        return mPopupStack.isEmpty();
    }

    /**
     * Get Popup stack.
     *
     * @return Popup stack.
     */
    public List<PopupInfo> getPopupStack() {
        return mPopupStack;
    }

    /**
     * Get stack element.
     *
     * @param index Index of the element to retrieve.
     * @return Stack element.
     */
    public PopupInfo getPopupInfo(int index) {
        return mPopupStack.get(index);
    }

    /**
     * Get the stack element of the specified reception number.
     *
     * @param receiptNumber ReceiptNumber.
     * @return Stack element.
     */
    public int getIndexByReceiptNumber(int receiptNumber) {
        int ret = -1;
        synchronized (mPopupStack) {
            for (int i = 0; i < mPopupStack.size(); i++) {
                if (mPopupStack.get(i).getReceiptNumber() == receiptNumber) {
                    ret = i;
                    break;
                }
            }
        }
        return ret;
    }

    /**
     * Push.
     *
     * @param info Stack element to push.
     */
    public void push(PopupInfo info) {
        Logger.d(TAG, "push");
        mPopupStack.add(0, info);
        notifyStackUpdate(0, true);
    }

    /**
     * Insert.
     *
     * @param index Position to insert.
     * @param info  Stack element to insert.
     */
    public void insert(int index, PopupInfo info) {
        Logger.d(TAG, "insert index:" + index);
        mPopupStack.add(index, info);
        notifyStackUpdate(index, true);
    }

    /**
     * Pop.
     */
    public void pop() {
        Logger.d(TAG, "pop");
        mPopupStack.remove(0);
        notifyStackUpdate(0, true);
    }

    /**
     * Remove.
     *
     * @param index Position to remove.
     */
    public void remove(int index) {
        Logger.d(TAG, "remove index:" + index);
        mPopupStack.remove(index);
        notifyStackUpdate(index, true);
    }

    /**
     * Replace. (pop and push)
     *
     * @param info Stack element to push.
     */
    public void replace(PopupInfo info) {
        Logger.d(TAG, "replace");
        mPopupStack.remove(0);
        mPopupStack.add(0, info);
        notifyStackUpdate(0, true);
    }

    /**
     * Update.
     *
     * @param index Position to update.
     * @param info  Stack element to update.
     */
    public void update(int index, PopupInfo info) {
        Logger.d(TAG, "update");
        mPopupStack.set(index, info);
        notifyStackUpdate(index, false);
    }

    /**
     * Stack information update notice listener registration.
     *
     * @param listener Listener.
     */
    public void addStackUpdateListener(StackUpdateListener listener) {
        mStackUpdateListeners.add(listener);
    }

    /**
     * Stack information update notification listener deleted.
     *
     * @param listener Listener.
     */
    public void removeStackChangeListener(StackUpdateListener listener) {
        mStackUpdateListeners.remove(listener);
    }

    /**
     * Stack information update notification.
     *
     * @param index       Updated element number.
     * @param stackChange True if stack element interchange occurred.
     */
    private void notifyStackUpdate(int index, boolean stackChange) {
        Logger.d(TAG, "notifyStackUpdate start index:" + index + " stackChange:" + stackChange);
        dumpStack();    // for debug
        for (StackUpdateListener listener : mStackUpdateListeners) {
            listener.onStackUpdate(index, stackChange);
        }
        Logger.d(TAG, "notifyStackUpdate end");
    }

    /**
     * dump stack. only debug on.
     */
    public void dumpStack() {
        if (!Configuration.DEBUG) {
            return;
        }

        synchronized (mPopupStack) {
            Logger.d(TAG, "===== stack dump =====");
            Logger.d(TAG, "SIZE:" + mPopupStack.size());
            int i = 0;
            for (PopupInfo info : mPopupStack) {
                Logger.d(TAG, "--------------------");
                BaseExtPopupReqInfo reqInfo = info.getPopupReqInfo();
                if (reqInfo instanceof ExtPopupReqInfo) {
                    // Ext Popup Request.
                    ExtPopupReqInfo popupReqInfo = (ExtPopupReqInfo)reqInfo;
                    Logger.d(TAG, "[" + i + "] Ext Popup");
                    Logger.d(TAG, " rnumber:" + info.getReceiptNumber() + " prio:"
                        + popupReqInfo.getShowPriority()
                        + " timeout:" + popupReqInfo.getDisplayTimeMsec()
                        + "  uid:" + info.getRequestorUid());
                    Logger.d(TAG, " remaintime:" + info.getRemainTime() + " useOpe:" + info.isUserOperation());
                } else {
                    Logger.d(TAG, "[" + i + "] Unknown");
                }
                i++;
            }
            Logger.d(TAG, "======================");
        }
    }

    /**
     * Dump Bundle. only debug on.
     *
     * @param b    Target Bundle
     * @param head Header comment
     */
    private void dumpBundle(Bundle b, String head) {
        if (b != null) {
            for (final String key : b.keySet()) {
                final String val = (String)b.get(key);
                Logger.d(TAG, head + "[" + key + " | " + val + "]");
            }
        }
    }
}
