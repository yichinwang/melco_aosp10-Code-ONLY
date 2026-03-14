/*
 * COPYRIGHT (c) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.utils;

import android.support.annotation.NonNull;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceCallback;

/** Obligates RequestQueue instance to process queue item */
public interface IRequestQueueItem {
    /**
     * Process queue item
     *
     * @param callback - triggered on request process finish
     */
    void processRequest(@NonNull IConnectionManagementServiceCallback callback);

    /**
     * Process result for the request
     *
     * @param response - request result
     */
    default void onFinish(int response) {}
}
