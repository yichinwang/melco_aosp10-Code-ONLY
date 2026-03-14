/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.common.wireless;

import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.SWITCHER_QUEUE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.SwitcherQueueEnum.CLEAR_REQUESTS_QUEUE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.SwitcherQueueEnum.IS_ADAPTER_IN_REQUIRED_STATE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.SwitcherQueueEnum.NOTIFY_STATE_CHANGED;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.SwitcherQueueEnum.ON_APP_START;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.SwitcherQueueEnum.PROCESS_NEXT_REQUEST;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.SwitcherQueueEnum.PROCESS_REQUEST;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.SwitcherQueueEnum.SKIP_REQUEST;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.SwitcherQueueEnum.SWITCH_ADAPTER;

import android.os.Handler;
import android.support.annotation.NonNull;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.Objects;

/** Common queue for switching wireless adapters. */
public class SwitcherQueue {
    public static final int SWITCH_STATE_ENABLED = 0;
    public static final int SWITCH_STATE_DISABLED = 1;
    public static final int SWITCH_STATE_ERROR = 2;
    public static final int SWITCH_STATE_SKIPPED = 3;
    private static final LogdogCMS mLogdog = new LogdogCMSImpl(SWITCHER_QUEUE);
    private final ISwitchPerformer mSwitchPerformer;
    private final LinkedList<SwitchRequest> mQueue = new LinkedList<>();
    private final Handler mHandler;
    private AdapterState mState = AdapterState.DISABLED;

    public SwitcherQueue(@NonNull ISwitchPerformer switchPerformer, @NonNull Handler handler) {
        Objects.requireNonNull(switchPerformer);
        Objects.requireNonNull(handler);
        mSwitchPerformer = switchPerformer;
        mHandler = handler;
    }

    public void onAppStart() {
        mState = mSwitchPerformer.getState();
        mLogdog.i(ON_APP_START, "init state: " + mState);
    }

    /**
     * Notifies when wireless adapters state changed.
     *
     * @param state represents wireless adapter state
     */
    public void notifyStateChanged(@NonNull AdapterState state) {
        mLogdog.i(NOTIFY_STATE_CHANGED, state);
        Objects.requireNonNull(state);
        AdapterState old = mState;
        setState(state);
        if (old != getState()) {
            mHandler.post(this::processNextRequest);
        }
    }

    /** Creates {@link SwitchRequest} and add it to requests queue. */
    public void switchAdapter(@NonNull ISwitchCallback callback, boolean action) {
        mLogdog.i(SWITCH_ADAPTER, action);
        Objects.requireNonNull(callback);
        synchronized (mQueue) {
            mQueue.add(new SwitchRequest(callback, action));
            mHandler.post(this::processNextRequest);
        }
        mLogdog.m(SWITCH_ADAPTER);
    }

    /** Clear requests queue. */
    public void clearRequestsQueue() {
        mLogdog.m(CLEAR_REQUESTS_QUEUE);
        synchronized (mQueue) {
            mQueue.forEach(r -> r.getCallback().onFinish(SWITCH_STATE_ERROR));
            mQueue.clear();
        }
        mLogdog.m(CLEAR_REQUESTS_QUEUE);
    }

    /** Gets next request from queue and process it. */
    private void processNextRequest() {
        mLogdog.m(PROCESS_NEXT_REQUEST);
        synchronized (mQueue) {
            SwitchRequest request = mQueue.peek();
            if (request != null) {
                Iterator<SwitchRequest> it = mQueue.iterator();
                it.next();
                while (it.hasNext()) {
                    SwitchRequest req = it.next();
                    if (it.hasNext()) {
                        it.remove();
                        skipRequest(req);
                    }
                }

                boolean result = processRequest(request);
                if (result) {
                    mQueue.remove(request);
                    mHandler.post(this::processNextRequest);
                }
            }
        }
        mLogdog.m(PROCESS_NEXT_REQUEST);
    }

    /** Returns adapters state. */
    @NonNull
    public AdapterState getState() {
        return mState;
    }

    /**
     * Set adapter state.
     *
     * @param state
     */
    private void setState(@NonNull AdapterState state) {
        Objects.requireNonNull(state);
        mState = state;
    }

    /**
     * Processing of the request: if adapter is in required state, return callback, if adapter is in
     * unstable state, do nothing, otherwise try to switch adapter to opposite state.
     *
     * @param request - switch request
     * @return true if processing of request is finished, otherwise return false
     */
    private boolean processRequest(@NonNull SwitchRequest request) {
        mLogdog.i(PROCESS_REQUEST, request);
        Objects.requireNonNull(request);
        boolean result = false;
        if (isAdapterInRequiredState(request)) {
            if (request.isEnable()) {
                request.getCallback().onFinish(SWITCH_STATE_ENABLED);
            } else {
                request.getCallback().onFinish(SWITCH_STATE_DISABLED);
            }
            result = true;
        } else if (mState.isStable()) {
            if (request.isPerformed()) {
                request.getCallback().onFinish(SWITCH_STATE_ERROR);
                result = true;
            } else {
                boolean doSwitchResult = mSwitchPerformer.doSwitch(request.isEnable());
                request.performed();
                if (doSwitchResult) {
                    if (request.isEnable()) {
                        notifyStateChanged(AdapterState.ENABLING);
                    } else {
                        notifyStateChanged(AdapterState.DISABLING);
                    }
                } else {
                    request.getCallback().onFinish(SWITCH_STATE_ERROR);
                    result = true;
                }
            }
        } else {
            result = false;
        }
        mLogdog.i(PROCESS_REQUEST, result);
        return result;
    }

    /**
     * Skipping of the request: Do nothing with adapter state and notify callback with
     * SWITCH_STATE_SKIPPED result.
     *
     * @param request - switch request
     */
    private void skipRequest(@NonNull SwitchRequest request) {
        mLogdog.i(SKIP_REQUEST, request);
        Objects.requireNonNull(request);
        request.getCallback().onFinish(SWITCH_STATE_SKIPPED);
    }

    /**
     * Checks that adapter in required state.
     *
     * @param request - switch request
     * @return true if adapter is in required state, otherwise return false
     */
    private boolean isAdapterInRequiredState(@NonNull SwitchRequest request) {
        mLogdog.i(IS_ADAPTER_IN_REQUIRED_STATE, request);
        Objects.requireNonNull(request);
        boolean result =
                (request.isEnable() && mState == AdapterState.ENABLED)
                        || (!request.isEnable() && mState == AdapterState.DISABLED);
        mLogdog.i(IS_ADAPTER_IN_REQUIRED_STATE, result);
        return result;
    }
}
