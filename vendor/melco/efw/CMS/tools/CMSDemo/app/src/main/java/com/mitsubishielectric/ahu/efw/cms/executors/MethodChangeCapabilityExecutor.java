package com.mitsubishielectric.ahu.efw.cms.executors;

import static com.mitsubishielectric.ahu.efw.cms.Error.NO_ERROR;
import static com.mitsubishielectric.ahu.efw.cms.Error.PARSING_REQUEST_ERROR;

import android.support.annotation.NonNull;
import android.support.annotation.Nullable;

import com.mitsubishielectric.ahu.efw.cms.Error;
import com.mitsubishielectric.ahu.efw.cms.IConnectionManagementService;
import com.mitsubishielectric.ahu.efw.cms.MethodBaseExecutor;
import com.mitsubishielectric.ahu.efw.cms.Status;

import org.json.JSONException;
import org.json.JSONObject;

public final class MethodChangeCapabilityExecutor extends MethodBaseExecutor
        <MethodChangeCapabilityExecutor.MethodParams, MethodChangeCapabilityExecutor.MethodResult> {

    @Override
    protected Status<MethodParams> parse(@NonNull JSONObject params) {
        MethodParams methodParams = null;
        Error error = NO_ERROR;

        try {
            int deviceInfoId = params.getInt("deviceInfoId");
            String setCap = params.getString("setCap");
            String unsetCap = params.getString("unsetCap");

            methodParams = new MethodParams(deviceInfoId, setCap, unsetCap);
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
        if (data != null) {
            int deviceInfoId = data.getDeviceInfoId();
            String setCap = data.getSetCap();
            String unsetCap = data.getUnsetCap();

            iCms.changeCapability(deviceInfoId, setCap, unsetCap);
        }

        return new Status<>(null, NO_ERROR);
    }

    @Override
    protected Status<JSONObject> wrap(@Nullable MethodResult data) {
        return new Status<>(null, NO_ERROR);
    }

    class MethodParams {
        private final int deviceInfoId;
        private final String setCap;
        private final String unsetCap;

        public MethodParams(int deviceInfoId, String setCap, String unsetCap) {
            this.deviceInfoId = deviceInfoId;
            this.setCap = setCap;
            this.unsetCap = unsetCap;
        }

        public int getDeviceInfoId() {
            return deviceInfoId;
        }

        public String getSetCap() {
            return setCap;
        }

        public String getUnsetCap() {
            return unsetCap;
        }
    }

    class MethodResult {
    }
}
