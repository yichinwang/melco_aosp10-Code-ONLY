/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.popupservice;

import android.graphics.Rect;
import android.os.RemoteCallbackList;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogConstants;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclic;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.IPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.IPopupObserver;
import com.mitsubishielectric.ahu.efw.lib.popupservice.LogConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupListItemViewInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupSeekBar;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupStatus;
import com.mitsubishielectric.ahu.efw.popupservice.utils.Logger;

import java.util.List;

/**
 * The class function of popup information notification.
 */
public class PopupNotificator {

    /**
     * TAG for debug message.
     */
    private static final String TAG = Configuration.IS_SAME_TAG ? Configuration.TAG : "PopupNotificator";

    /**
     * Reference of PopupStateManager.
     */
    private PopupStateManager mPopupStateManager;

    /**
     * Observer list.
     */
    private final RemoteCallbackList<IPopupObserver> mObservers = new RemoteCallbackList<>();

    /**
     * Set up this class.
     *
     * @param popupStateManager Reference of PopupStateManager.
     */
    public void setUp(PopupStateManager popupStateManager) {
        mPopupStateManager = popupStateManager;
        PopupStateManager.StackUpdateListener stackUpdateListenerImpl = new PopupStateManager.StackUpdateListener() {
            @Override
            public void onStackUpdate(int index, boolean stackChange) {
                Logger.d(TAG, "onStackUpdate index:" + index + " stackChange:" + stackChange);
                if (mPopupStateManager.isStackEmpty()) {
                    notifyObservers(null);
                }
            }
        };
        mPopupStateManager.addStackUpdateListener(stackUpdateListenerImpl);
    }

    /**
     * Popup display notification.
     */
    public void notifyPopupDisplay() {
        List<PopupInfo> popupStack = mPopupStateManager.getPopupStack();
        synchronized (popupStack) {
            if (!mPopupStateManager.isStackEmpty()) {
                PopupInfo top = mPopupStateManager.getPopupInfo(0);
                PopupStatus popupStatus = new PopupStatus(top.getPopupReqInfo().getShowPriority(),
                    top.getRect(), top.getTotalRect(), top.getWindowBackground(), top.isUserOperation());
                notifyObservers(popupStatus);
            }
        }
    }

    /**
     * Observer notification.
     *
     * @param popupStatus Infomation of Showing Popup.
     */
    private void notifyObservers(PopupStatus popupStatus) {
        int numListeners = mObservers.beginBroadcast();
        for (int i = 0; i < numListeners; i++) {
            try {
                // logdogCyclic start
                logdogOutOnChanged(popupStatus);
                // logdogCyclic end
                mObservers.getBroadcastItem(i).onChange(popupStatus);
            } catch (RemoteException e) {
                e.printStackTrace();
            }
        }
        mObservers.finishBroadcast();
    }

    /**
     * Add observer.
     *
     * @param observer Observer.
     * @return True if accepted.
     */
    public boolean addObserver(IPopupObserver observer) throws RemoteException {
        final boolean ret = mObservers.register(observer);

        List<PopupInfo> popupStack = mPopupStateManager.getPopupStack();
        synchronized (popupStack) {
            PopupStatus popupStatus = null;
            if (!mPopupStateManager.isStackEmpty()) {
                PopupInfo top = mPopupStateManager.getPopupInfo(0);
                if (top.getRect() != null) {
                    popupStatus = new PopupStatus(top.getPopupReqInfo().getShowPriority(),
                            top.getRect(), top.getTotalRect(), top.getWindowBackground(),
                            top.isUserOperation());
                }
            }
            // logdogCyclic start
            logdogOutOnChanged(popupStatus);
            // logdogCyclic end
            observer.onChange(popupStatus);
        }

        return ret;
    }

    /**
     * Remove observer.
     *
     * @param observer Observer.
     * @return True if accepted
     */
    public boolean removeObserver(IPopupObserver observer) {
        return mObservers.unregister(observer);
    }

    /**
     * Get stack infomation.
     *
     * @return Stack Infomation.
     */
    public PopupStatus[] getStackInfo() {
        PopupStatus[] statusArray = null;
        List<PopupInfo> popupStack = mPopupStateManager.getPopupStack();
        synchronized (popupStack) {
            statusArray = new PopupStatus[popupStack.size()];
            int i = 0;
            for (PopupInfo info : popupStack) {
                statusArray[i++] = new PopupStatus(info.getPopupReqInfo().getShowPriority(),
                        info.getRect(), info.getTotalRect(), info.getWindowBackground(),
                        info.isUserOperation());
            }
        }
        return statusArray;
    }

    // logdogCyclic start
    private void logdogOutOnChanged(PopupStatus popupStatus) {
        if (popupStatus == null) {
            LogdogCyclic.getInstance(LogConstants.POPS_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_PS_ONCHANGE_NONE)
                    .make(), LogdogConstants.LOG_LEVEL_INFO);
        } else {
            Rect rect = popupStatus.getRect();
            if (rect == null) {
                rect = new Rect(0, 0, -1, -1);
            }
            Rect totalRect = popupStatus.getTotalRect();
            if (totalRect == null) {
                totalRect = new Rect(0, 0, -1, -1);
            }
            LogdogCyclic.getInstance(LogConstants.POPS_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_PS_ONCHANGE)
                    .put(popupStatus.getShowPriority())
                    .put(rect.left)
                    .put(rect.top)
                    .put(rect.width())
                    .put(rect.height())
                    .put(popupStatus.isUserOperation())
                    .put(totalRect.left)
                    .put(totalRect.top)
                    .put(totalRect.width())
                    .put(totalRect.height())
                    .put(popupStatus.isBackgroundShaded())
                    .make(), LogdogConstants.LOG_LEVEL_INFO);
        }
    }
    // logdogCyclic end
}
