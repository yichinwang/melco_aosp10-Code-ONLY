/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.support.common;

/**
 * Created by Vladyslav Naminas (vladyslav.naminas@globallogic.com)
 *
 * Listener used to notify that some support method failed
 */
public interface OnCallFailureListener {
    /**
     * Callback method called when some support method wasn't called or failed on remote service
     *
     * @param method failed method
     */
    void onCallFailure(SupportMethod method);
}