package com.mitsubishielectric.ahu.efw.cms.executors;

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

public final class MethodSwitchWifiModeExecutor extends MethodBaseExecutor
        <MethodSwitchWifiModeExecutor.MethodParams, MethodSwitchWifiModeExecutor.MethodResult> {

    @Override
    protected Status<MethodParams> parse(@NonNull JSONObject params) {
        MethodParams methodParams = null;
        Error error = NO_ERROR;

        try {
            int mode = params.getInt("mode");
            boolean auto = params.getBoolean("auto");

            methodParams = new MethodParams(mode, auto);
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

        if (data != null) {
            int mode = data.getMode();
            boolean auto = data.isAuto();

            boolean isStateSwitched = iCms.switchWifiMode(mode, auto);
            methodResult = new MethodResult(isStateSwitched);
        }

        return new Status<>(methodResult, NO_ERROR);
    }

    @Override
    protected Status<JSONObject> wrap(@Nullable MethodResult data) {
        JSONObject result = new JSONObject();
        Error error = NO_ERROR;

        if (data != null) {
            try {
                result.put("isStateSwitched", data.isStateSwitched());
            } catch (JSONException e) {
                error = WRAPPING_RESPONSE_ERROR.setMessage(e.getMessage());
            }
        }

        return new Status<>(result, error);
    }

    class MethodParams {
        private final int mode;
        private final boolean auto;

        public MethodParams(int mode, boolean auto) {
            this.mode = mode;
            this.auto = auto;
        }

        public int getMode() {
            return mode;
        }

        public boolean isAuto() {
            return auto;
        }
    }

    class MethodResult {
        private final boolean isStateSwitched;

        public MethodResult(boolean isStateSwitched) {
            this.isStateSwitched = isStateSwitched;
        }

        public boolean isStateSwitched() {
            return isStateSwitched;
        }
    }
}
