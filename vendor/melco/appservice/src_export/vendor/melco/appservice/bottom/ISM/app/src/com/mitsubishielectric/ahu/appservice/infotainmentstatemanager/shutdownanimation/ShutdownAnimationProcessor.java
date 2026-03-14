/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.shutdownanimation;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SAP_ON_SHUTDOWN_ANIM_CANCEL_BEGIN_NOTIFY;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SAP_ON_SHUTDOWN_ANIM_CANCEL_FINISH_NOTIFY;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SAP_ON_SHUTDOWN_ANIM_REQUEST_BEGIN_NOTIFY;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SAP_ON_SHUTDOWN_ANIM_REQUEST_FINISH_NOTIFY;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SAP_SUBSCRIBE;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SAP_SUBSCRIBE_ERROR;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SAP_UNSUBSCRIBE;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SAP_UNSUBSCRIBE_ERROR;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IShutdownAnimationProcessor;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.ArrayList;
import java.util.List;

/**
 * This class is responsible for notification internal listeners about shutdown animation requests.
 */
public final class ShutdownAnimationProcessor implements IShutdownAnimationProcessor {

    private final List<IShutdownAnimationEventListener> mListeners;

    public ShutdownAnimationProcessor(List<IShutdownAnimationEventListener> listeners) {
        mListeners = new ArrayList<>(listeners);
    }

    public ShutdownAnimationProcessor() {
        mListeners = new ArrayList<>();
    }

    /** Notify all internal subscribers that received request for cancel show shutdown animation. */
    @Override
    public void onShutdownAnimationCancel() {
        MLog.i(ISM_FUNCTION_ID, SAP_ON_SHUTDOWN_ANIM_CANCEL_BEGIN_NOTIFY);

        for (IShutdownAnimationEventListener listener : mListeners) {
            listener.onShutdownAnimationCancel();
        }

        MLog.i(ISM_FUNCTION_ID, SAP_ON_SHUTDOWN_ANIM_CANCEL_FINISH_NOTIFY);
    }

    /** Notify all internal subscribers that received request for show shutdown animation. */
    @Override
    public void onShutdownAnimationRequest() {
        MLog.i(ISM_FUNCTION_ID, SAP_ON_SHUTDOWN_ANIM_REQUEST_BEGIN_NOTIFY);

        for (IShutdownAnimationEventListener listener : mListeners) {
            listener.onShutdownAnimationRequest();
        }

        MLog.i(ISM_FUNCTION_ID, SAP_ON_SHUTDOWN_ANIM_REQUEST_FINISH_NOTIFY);
    }

    /** Subscribe internal listener for notifications. */
    public void subscribe(IShutdownAnimationEventListener listener) {
        if (!mListeners.contains(listener)) {
            MLog.i(ISM_FUNCTION_ID, SAP_SUBSCRIBE);
            mListeners.add(listener);
        } else {
            MLog.i(ISM_FUNCTION_ID, SAP_SUBSCRIBE_ERROR);
        }
    }

    /** Unsubscribe internal listener from notifications. */
    public void unsubscribe(IShutdownAnimationEventListener listener) {
        if (mListeners.contains(listener)) {
            MLog.i(ISM_FUNCTION_ID, SAP_UNSUBSCRIBE);
            mListeners.remove(listener);
        } else {
            MLog.i(ISM_FUNCTION_ID, SAP_UNSUBSCRIBE_ERROR);
        }
    }
}
