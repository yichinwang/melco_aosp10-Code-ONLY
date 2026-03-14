package com.mitsubishielectric.ahu.efw.cms.executors;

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

import java.util.Map;

public final class MethodGetWirelessModeExecutor extends MethodBaseExecutor
        <MethodGetWirelessModeExecutor.MethodParams,
                MethodGetWirelessModeExecutor.MethodResult> {
    @Override
    protected Status<MethodGetWirelessModeExecutor.MethodParams> parse(@NonNull JSONObject params) {
        return new Status<>(null, NO_ERROR);
    }

    @Override
    public Status<MethodGetWirelessModeExecutor.MethodResult> invokeCmsMethod(
            @NonNull IConnectionManagementService iCms,
            @Nullable MethodGetWirelessModeExecutor.MethodParams data
    ) {
        MethodGetWirelessModeExecutor.MethodResult methodResult;

        Map<String, Object> wirelessMode = iCms.getWirelessMode();
        methodResult = new MethodGetWirelessModeExecutor.MethodResult(
                (int) wirelessMode.get("enabled"),
                (int) wirelessMode.get("permissions"));

        return new Status<>(methodResult, NO_ERROR);
    }

    @Override
    protected Status<JSONObject> wrap(@Nullable MethodGetWirelessModeExecutor.MethodResult data) {
        JSONObject result = new JSONObject();
        Error error = NO_ERROR;

        JSONObject wirelessModeInfoJson = new JSONObject();

        if (data != null) {
            try {
                wirelessModeInfoJson.put("enabled", data.getEnabled());
                wirelessModeInfoJson.put("permissions", data.getPermissions());

                result.put("wirelessModeInfo", wirelessModeInfoJson);
            } catch (JSONException e) {
                error = WRAPPING_RESPONSE_ERROR.setMessage(e.getMessage());
            }
        }

        return new Status<>(result, error);
    }

    class MethodParams {
    }

    class MethodResult {
        private final int enabled;
        private final int permissions;

        public MethodResult(int enabled, int permissions) {
            this.enabled = enabled;
            this.permissions = permissions;
        }

        public int getEnabled() {
            return enabled;
        }

        public int getPermissions() {
            return permissions;
        }
    }
}
