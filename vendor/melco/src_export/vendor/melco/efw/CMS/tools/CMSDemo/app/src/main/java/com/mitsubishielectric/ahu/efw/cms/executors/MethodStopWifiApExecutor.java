package com.mitsubishielectric.ahu.efw.cms.executors;

import static com.mitsubishielectric.ahu.efw.cms.Error.NO_ERROR;

import android.support.annotation.NonNull;
import android.support.annotation.Nullable;

import com.mitsubishielectric.ahu.efw.cms.IConnectionManagementService;
import com.mitsubishielectric.ahu.efw.cms.MethodBaseExecutor;
import com.mitsubishielectric.ahu.efw.cms.Status;

import org.json.JSONObject;

public final class MethodStopWifiApExecutor extends MethodBaseExecutor
        <MethodStopWifiApExecutor.MethodParams, MethodStopWifiApExecutor.MethodResult> {

    @Override
    protected Status<MethodParams> parse(@NonNull JSONObject params) {
        return new Status<>(null, NO_ERROR);
    }

    @Override
    public Status<MethodResult> invokeCmsMethod(
            @NonNull IConnectionManagementService iCms,
            @Nullable MethodParams data
    ) {
        iCms.stopWifiAp();

        return new Status<>(null, NO_ERROR);
    }

    @Override
    protected Status<JSONObject> wrap(@Nullable MethodResult data) {
        return new Status<>(null, NO_ERROR);
    }

    class MethodParams {
    }

    class MethodResult {
    }
}
