/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.requests;

import android.annotation.NonNull;
import android.annotation.Nullable;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.lib.utillib.UtilLibraryLog;
import com.mitsubishielectric.ahu.lib.utillib.Utils;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.atomic.AtomicReference;

public class CompletableResponse<ProxiType> {
    private CompletableFuture<ProxiType> mFuture;
    private ProxiType mDefVal;
    private AtomicReference<IRepeatRequest> mRepeatingTask = new AtomicReference<>(null);

    private static final long REQUEST_TIMEOUT_MS = 5000;  // 5s

    CompletableResponse(@Nullable ProxiType defVal) {
        mFuture = new CompletableFuture<>();
        mDefVal = defVal;
    }

    /** Checks whether the valid value has been determined. */
    public boolean isDone() {
        return mFuture.isDone();
    }

    /**
     * Returns a value that is considered system's default for the requested proxi. Can be used to
     * switch to some default behaviour based on the returned default value in case {isDone()} or
     * {getNow()} return negative result.
     */
    @Nullable
    public ProxiType getDefaultValue() {
        return mDefVal;
    }

    /** If a valid value is not yet available, then null is returned. */
    @Nullable
    public ProxiType getNow() {
        return mFuture.getNow(null);
    }

    /**
     * The specified callback will be notified once a valid value is determined.
     * Repeated requests occur with a default timeout - REQUEST_TIMEOUT_MS.
     * Even if a valid value is available on this request,
     * the callback will be notified from a background thread.
     *
     * @param cb - callback that will be notified after receiving a valid response
     */
    public void getPostponed(@NonNull IPostponedResult<ProxiType> cb) {
        new Thread(() -> {
            getPostponedAsync(cb, REQUEST_TIMEOUT_MS);
        }).start();

        /**
         * Consider storing Thread entities in some container to forcibly interrupt all
         * the awaiting threads once the VehicleConfigManagerAdapter is terminated
         */
    }

    /**
     * The specified callback will be notified once a valid value is determined.
     * Repeated requests occur with a custom timeout.
     * Even if a valid value is available on this request,
     * the callback will be notified from a background thread.
     *
     * @param cb - callback that will be notified after receiving a valid response
     * @param timeoutMs - time between retries in milliseconds
     */
    public void getPostponed(@NonNull IPostponedResult<ProxiType> cb, long timeoutMs) {
        new Thread(() -> {
            getPostponedAsync(cb, timeoutMs);
        }).start();
    }

    private void getPostponedAsync(@NonNull IPostponedResult<ProxiType> cb, long timeoutMs) {
        ProxiType instantResult = getNow();

        if (instantResult != null) {
            cb.receive(instantResult);
        } else {
            IRepeatRequest submittedPostponedTask = mRepeatingTask.get();
            if (submittedPostponedTask != null) {
                // it is supposed to exit once a valid value is available
                submittedPostponedTask.execute(timeoutMs);

                ProxiType postponedResult = getNow();
                if (postponedResult != null) {
                    cb.receive(postponedResult);
                } else {
                    MLog.w(UtilLibraryLog.FUNC_ID, UtilLibraryLog.
                            LOG_ID_VCM_ADAPTER_REPEATING_TASK_FINISHED_WITH_INVALID_RESULT,
                            String.valueOf(postponedResult));
                }
            } else {
                MLog.w(UtilLibraryLog.FUNC_ID,
                        UtilLibraryLog.LOG_ID_VCM_ADAPTER_REPEATING_TASK_IS_NOT_SET);
            }
        }
    }

    /** Is invoked when a valid value is available */
    void complete(@NonNull ProxiType val) {
        mFuture.complete(val);
    }

    /**
     * This repeating task will be started once a user invokes {@getPostponed} on the condition
     * the instant result is not available (repeated execution is required).
     */
    void submitDeferredRepeatingTask(@NonNull IRepeatRequest repeatingTask) {
        // to ensure that an object of CompletableResponse is utilized only by
        // a single VcmRequest object.
        if (!mRepeatingTask.compareAndSet(null, repeatingTask)) {
            MLog.w(UtilLibraryLog.FUNC_ID, UtilLibraryLog.
                    LOG_ID_VCM_ADAPTER_TASK_SENT_TO_COMPLETABLE_RESPONSE_MORE_THAN_ONCE);
        }
    }

    public interface IPostponedResult<T2> {
        public void receive(@NonNull T2 value);
    }
}
