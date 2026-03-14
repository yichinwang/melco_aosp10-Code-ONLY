package com.mitsubishielectric.ahu.efw.cms.executors;

import static com.mitsubishielectric.ahu.efw.cms.Error.CMS_RESPONSE_TIMEOUT_ERROR;
import static com.mitsubishielectric.ahu.efw.cms.Error.NO_ERROR;
import static com.mitsubishielectric.ahu.efw.cms.Error.PARSING_REQUEST_ERROR;
import static com.mitsubishielectric.ahu.efw.cms.Error.WRAPPING_RESPONSE_ERROR;

import android.support.annotation.NonNull;
import android.support.annotation.Nullable;

import com.mitsubishielectric.ahu.efw.cms.Error;
import com.mitsubishielectric.ahu.efw.cms.IConnectionManagementService;
import com.mitsubishielectric.ahu.efw.cms.MethodBaseExecutor;
import com.mitsubishielectric.ahu.efw.cms.Status;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

public final class MethodSetProjectionChannelForDebugExecutor extends MethodBaseExecutor
        <MethodSetProjectionChannelForDebugExecutor.MethodParams,
                MethodSetProjectionChannelForDebugExecutor.MethodResult> {

    private int mStatus = 0;

    @Override
    protected Status<MethodParams> parse(@NonNull JSONObject params) {
        MethodParams methodParams = null;
        Error error = NO_ERROR;

        try {
            int channel = params.getInt("channel");

            methodParams = new MethodParams(channel);
        } catch (JSONException e) {
            error = PARSING_REQUEST_ERROR.setMessage(e.getMessage());
        }

        return new Status<>(methodParams, error);
    }

    @Override
    protected Status<MethodResult> invokeCmsMethod(
            @NonNull IConnectionManagementService iCms,
            @Nullable MethodParams data
    ) {
        MethodResult methodResult = null;
        Error error = NO_ERROR;

        if (data != null) {
            try {
                Semaphore semaphore = new Semaphore(1);
                semaphore.acquire();

                int channel = data.getChannel();

                iCms.setProjectionChannelForDebug(channel, status -> {
                    mStatus = status;
                    semaphore.release();
                });

                boolean isAcquired = semaphore.tryAcquire(1000, TimeUnit.MILLISECONDS);

                if (isAcquired) {
                    methodResult = new MethodResult(mStatus);
                } else {
                    error = CMS_RESPONSE_TIMEOUT_ERROR;
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        return new Status<>(methodResult, error);
    }

    @Override
    protected Status<JSONObject> wrap(@Nullable MethodResult data) {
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
        private final int channel;

        MethodParams(int channel) {
            this.channel = channel;
        }

        public int getChannel() {
            return channel;
        }
    }

    class MethodResult {
        private final int status;

        MethodResult(int status) {
            this.status = status;
        }

        public int getStatus() {
            return status;
        }
    }
}