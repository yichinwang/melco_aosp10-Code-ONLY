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

import java.util.Map;

public final class MethodGetUsbDeviceByIdExecutor extends MethodBaseExecutor
        <MethodGetUsbDeviceByIdExecutor.MethodParams, MethodGetUsbDeviceByIdExecutor.MethodResult> {

    @Override
    protected Status<MethodParams> parse(@NonNull JSONObject params) {
        MethodParams methodParams = null;
        Error error = NO_ERROR;

        try {
            int deviceId = params.getInt("deviceId");

            methodParams = new MethodParams(deviceId);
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
            int deviceId = data.getDeviceId();

            Map<String, Object> usbDevice = iCms.getUsbDeviceById(deviceId);
            methodResult = new MethodResult(usbDevice);
        }

        return new Status<>(methodResult, NO_ERROR);
    }

    @Override
    protected Status<JSONObject> wrap(@Nullable MethodResult data) {
        JSONObject result = new JSONObject();
        Error error = NO_ERROR;

        try {
            if (data != null) {
                Map<String, Object> usbDevice = data.getUsbDevice();

                result.put("name", usbDevice.get("name").toString());
                result.put("vendorId", (int) usbDevice.get("vendorId"));
                result.put("productId", (int) usbDevice.get("productId"));
                result.put("class", (int) usbDevice.get("class"));
                result.put("subClass", (int) usbDevice.get("subClass"));
                result.put("protocol", (int) usbDevice.get("protocol"));
                result.put("manufacturerName", usbDevice.get("manufacturerName").toString());
                result.put("productName", usbDevice.get("productName").toString());
                result.put("version", usbDevice.get("version").toString());
                result.put("serialNumber", usbDevice.get("serialNumber").toString());
            }
        } catch (JSONException e) {
            error = WRAPPING_RESPONSE_ERROR.setMessage(e.getMessage());
        }

        return new Status<>(result, error);
    }

    class MethodParams {
        private final int deviceId;

        public MethodParams(int deviceId) {
            this.deviceId = deviceId;
        }

        public int getDeviceId() {
            return deviceId;
        }
    }

    class MethodResult {
        private final Map<String, Object> usbDevice;

        public MethodResult(Map<String, Object> usbDevice) {
            this.usbDevice = usbDevice;
        }

        public Map<String, Object> getUsbDevice() {
            return usbDevice;
        }
    }
}
