/*
 * COPYRIGHT (c) 2021. MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.executors;

import static com.mitsubishielectric.ahu.efw.cms.Error.CMS_RESPONSE_TIMEOUT_ERROR;
import static com.mitsubishielectric.ahu.efw.cms.Error.NO_ERROR;
import static com.mitsubishielectric.ahu.efw.cms.Error.WRAPPING_RESPONSE_ERROR;

import android.support.annotation.NonNull;
import android.support.annotation.Nullable;

import com.mitsubishielectric.ahu.efw.cms.Error;
import com.mitsubishielectric.ahu.efw.cms.IConnectionManagementService;
import com.mitsubishielectric.ahu.efw.cms.MethodBaseExecutor;
import com.mitsubishielectric.ahu.efw.cms.Status;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Objects;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

public class MethodTurnOffBluetoothExecutor extends MethodBaseExecutor
        <MethodTurnOffBluetoothExecutor.MethodParams, MethodTurnOffBluetoothExecutor.MethodResult> {
    public static final int TIMEOUT = 1000;
    private int mStatus = 0;

    @Override
    protected Status<MethodTurnOffBluetoothExecutor.MethodParams> parse(
            @NonNull JSONObject params) {
        return new Status<>(null, NO_ERROR);
    }

    @Override
    protected Status<MethodTurnOffBluetoothExecutor.MethodResult> invokeCmsMethod(
            @NonNull IConnectionManagementService iCms,
            @Nullable MethodTurnOffBluetoothExecutor.MethodParams data
    ) {
        MethodTurnOffBluetoothExecutor.MethodResult methodResult = null;
        Error error = NO_ERROR;
        Objects.requireNonNull(iCms);

        try {
            Semaphore semaphore = new Semaphore(1);
            semaphore.acquire();

            iCms.turnOffBluetooth(status -> {
                mStatus = status;
                semaphore.release();
            });

            boolean isAcquired = semaphore.tryAcquire(TIMEOUT, TimeUnit.MILLISECONDS);

            if (isAcquired) {
                methodResult = new MethodTurnOffBluetoothExecutor.MethodResult(mStatus);
            } else {
                error = CMS_RESPONSE_TIMEOUT_ERROR;
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        return new Status<>(methodResult, error);
    }

    @Override
    protected Status<JSONObject> wrap(@Nullable MethodTurnOffBluetoothExecutor.MethodResult data) {
        JSONObject result = new JSONObject();
        Error error = NO_ERROR;

        if (data != null) {
            try {
                result.put("status", data.getStatus());
            } catch (JSONException e) {
                error = WRAPPING_RESPONSE_ERROR.setMessage(e.getMessage());
            }
        }

        return new Status<>(result, error);
    }

    class MethodParams {
    }

    class MethodResult {
        private final int status;

        public MethodResult(int status) {
            this.status = status;
        }

        public int getStatus() {
            return status;
        }
    }
}
