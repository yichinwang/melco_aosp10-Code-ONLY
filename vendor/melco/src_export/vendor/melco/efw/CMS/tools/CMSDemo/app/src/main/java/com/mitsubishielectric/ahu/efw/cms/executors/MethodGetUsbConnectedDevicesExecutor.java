package com.mitsubishielectric.ahu.efw.cms.executors;

import static com.mitsubishielectric.ahu.efw.cms.Error.NO_ERROR;
import static com.mitsubishielectric.ahu.efw.cms.Error.WRAPPING_RESPONSE_ERROR;

import android.support.annotation.NonNull;
import android.support.annotation.Nullable;

import com.mitsubishielectric.ahu.efw.cms.Error;
import com.mitsubishielectric.ahu.efw.cms.IConnectionManagementService;
import com.mitsubishielectric.ahu.efw.cms.MethodBaseExecutor;
import com.mitsubishielectric.ahu.efw.cms.Status;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class MethodGetUsbConnectedDevicesExecutor extends MethodBaseExecutor
        <MethodGetUsbConnectedDevicesExecutor.MethodParams,
                MethodGetUsbConnectedDevicesExecutor.MethodResult> {

    @Override
    protected Status<MethodParams> parse(@NonNull JSONObject params) {
        return new Status<>(null, NO_ERROR);
    }

    @Override
    protected Status<MethodResult> invokeCmsMethod(
            @NonNull IConnectionManagementService iCms,
            @Nullable MethodParams data
    ) {
        List<Map<String, Object>> usbConnectedDevices = iCms.getUsbConnectedDevices();
        MethodResult methodResult = new MethodResult(usbConnectedDevices);

        return new Status<>(methodResult, NO_ERROR);
    }

    @Override
    protected Status<JSONObject> wrap(@Nullable MethodResult data) {
        JSONObject result = new JSONObject();
        Error error = NO_ERROR;

        JSONArray usbConnectedDevices = new JSONArray();

        try {
            if (data != null) {

                List<Map<String, Object>> devices = data.getUsbConnectedDevices();

                if (devices != null) {
                    for (int i = 0; i < devices.size(); i++) {
                        Map<String, Object> device = devices.get(i);
                        JSONObject usbConnectedDevice = new JSONObject();

                        usbConnectedDevice.put("name",
                                Objects.requireNonNull(device).get("name"));
                        usbConnectedDevice.put("vendorId",
                                Objects.requireNonNull(device).get("vendorId"));
                        usbConnectedDevice.put("productId",
                                Objects.requireNonNull(device).get("productId"));
                        usbConnectedDevice.put("class",
                                Objects.requireNonNull(device).get("class"));
                        usbConnectedDevice.put("subClass",
                                Objects.requireNonNull(device).get("subClass"));
                        usbConnectedDevice.put("protocol",
                                Objects.requireNonNull(device).get("protocol"));
                        usbConnectedDevice.put("manufacturerName",
                                Objects.requireNonNull(device).get("manufacturerName"));
                        usbConnectedDevice.put("productName",
                                Objects.requireNonNull(device).get("productName"));
                        usbConnectedDevice.put("version",
                                Objects.requireNonNull(device).get("version"));
                        usbConnectedDevice.put("serialNumber",
                                Objects.requireNonNull(device).get("serialNumber"));

                        usbConnectedDevices.put(i, usbConnectedDevice);
                    }
                }
            }
            result.put("usbConnectedDevices", usbConnectedDevices);
        } catch (JSONException e) {
            error = WRAPPING_RESPONSE_ERROR.setMessage(e.getMessage());
        }

        return new Status<>(result, error);
    }

    class MethodParams {
    }

    class MethodResult {
        private final List<Map<String, Object>> usbConnectedDevices;

        public MethodResult(List<Map<String, Object>> devices) {
            usbConnectedDevices = devices;
        }

        public List<Map<String, Object>> getUsbConnectedDevices() {
            return usbConnectedDevices;
        }
    }
}
