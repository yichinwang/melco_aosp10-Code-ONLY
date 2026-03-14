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

public final class MethodGetPairedAndConnectedBtDevicesExecutor extends MethodBaseExecutor
        <MethodGetPairedAndConnectedBtDevicesExecutor.MethodParams,
                MethodGetPairedAndConnectedBtDevicesExecutor.MethodResult> {

    @Override
    protected Status<MethodParams> parse(@NonNull JSONObject params) {
        return new Status<>(null, NO_ERROR);
    }

    @Override
    protected Status<MethodResult> invokeCmsMethod(
            @NonNull IConnectionManagementService iCms,
            @Nullable MethodParams data
    ) {
        List<Map<String, Object>> btHfpDevices = iCms.getPairedAndConnectedBtDevices();
        MethodResult methodResult = new MethodResult(btHfpDevices);

        return new Status<>(methodResult, NO_ERROR);
    }

    @Override
    protected Status<JSONObject> wrap(@Nullable MethodResult data) {
        JSONObject result = new JSONObject();
        Error error = NO_ERROR;

        JSONArray btHfpDevices = new JSONArray();

        try {
            if (data != null) {
                for (int i = 0; i < data.getBtHfpDevices().size(); i++) {
                    Map<String, Object> device = data.getBtHfpDevices().get(i);

                    JSONObject btHfpDevice = new JSONObject();

                    JSONObject bluetoothDevice = new JSONObject();
                    bluetoothDevice.put("mac", device.get("deviceMac"));
                    bluetoothDevice.put("name", device.get("deviceName"));

                    btHfpDevice.put("device", bluetoothDevice);
                    btHfpDevice.put("hfpConnected", (boolean) device.get("hfpConnected"));
                    btHfpDevice.put("a2dpConnected", (boolean) device.get("a2dpConnected"));
                    btHfpDevice.put("rfcommConnected", (boolean) device.get("rfcommConnected"));

                    btHfpDevices.put(i, btHfpDevice);
                }
            }
            result.put("btHfpDevices", btHfpDevices);
        } catch (JSONException e) {
            error = WRAPPING_RESPONSE_ERROR.setMessage(e.getMessage());
        }

        return new Status<>(result, error);
    }

    class MethodParams {
    }

    class MethodResult {
        private final List<Map<String, Object>> btHfpDevices;

        public MethodResult(List<Map<String, Object>> btHfpDevices) {
            this.btHfpDevices = btHfpDevices;
        }

        public List<Map<String, Object>> getBtHfpDevices() {
            return btHfpDevices;
        }
    }
}
