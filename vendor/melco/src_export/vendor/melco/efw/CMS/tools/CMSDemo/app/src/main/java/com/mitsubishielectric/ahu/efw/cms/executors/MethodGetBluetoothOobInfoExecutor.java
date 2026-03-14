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

public final class MethodGetBluetoothOobInfoExecutor extends MethodBaseExecutor
        <MethodGetBluetoothOobInfoExecutor.MethodParams,
                MethodGetBluetoothOobInfoExecutor.MethodResult> {
    @Override
    protected Status<MethodGetBluetoothOobInfoExecutor.MethodParams> parse(
            @NonNull JSONObject params) {
        return new Status<>(null, NO_ERROR);
    }

    @Override
    public Status<MethodGetBluetoothOobInfoExecutor.MethodResult> invokeCmsMethod(
            @NonNull IConnectionManagementService iCms,
            @Nullable MethodGetBluetoothOobInfoExecutor.MethodParams data
    ) {
        MethodGetBluetoothOobInfoExecutor.MethodResult methodResult;

        Map<String, Object> bluetoothOobInfo = iCms.getBluetoothOobInfo();
        methodResult = new MethodGetBluetoothOobInfoExecutor.MethodResult(bluetoothOobInfo);

        return new Status<>(methodResult, NO_ERROR);
    }

    @Override
    protected Status<JSONObject> wrap(
            @Nullable MethodGetBluetoothOobInfoExecutor.MethodResult data) {
        JSONObject result = new JSONObject();
        Error error = NO_ERROR;

        if (data != null) {
            try {
                Map<String, Object> bluetoothOobInfo = data.getBluetoothOobInfo();
                result.put("name", bluetoothOobInfo.get("name").toString());
                result.put("macAddress", bluetoothOobInfo.get("macAddress").toString());
                result.put("deviceClass", (int) bluetoothOobInfo.get("deviceClass"));
            } catch (JSONException e) {
                error = WRAPPING_RESPONSE_ERROR.setMessage(e.getMessage());
            }
        }

        return new Status<>(result, error);
    }

    class MethodParams {
    }

    class MethodResult {
        private final Map<String, Object> bluetoothOobInfo;

        public MethodResult(Map<String, Object> bluetoothOobInfo) {
            this.bluetoothOobInfo = bluetoothOobInfo;
        }

        public Map<String, Object> getBluetoothOobInfo() {
            return bluetoothOobInfo;
        }
    }
}
