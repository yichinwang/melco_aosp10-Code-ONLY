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

public final class MethodGetAvailableBluetoothDevicesExecutor extends MethodBaseExecutor
        <MethodGetAvailableBluetoothDevicesExecutor.MethodParams,
                MethodGetAvailableBluetoothDevicesExecutor.MethodResult> {
    @Override
    protected Status<MethodGetAvailableBluetoothDevicesExecutor.MethodParams> parse(
            @NonNull JSONObject params) {
        return new Status<>(null, NO_ERROR);
    }

    @Override
    public Status<MethodGetAvailableBluetoothDevicesExecutor.MethodResult> invokeCmsMethod(
            @NonNull IConnectionManagementService iCms,
            @Nullable MethodGetAvailableBluetoothDevicesExecutor.MethodParams data
    ) {
        MethodGetAvailableBluetoothDevicesExecutor.MethodResult methodResult = null;


        List<Map<String, Object>> availableBluetoothDevices =
                iCms.getAvailableBluetoothDevices();
        methodResult = new MethodGetAvailableBluetoothDevicesExecutor.
                MethodResult(availableBluetoothDevices);


        return new Status<>(methodResult, NO_ERROR);
    }

    @Override
    protected Status<JSONObject> wrap(
            @Nullable MethodGetAvailableBluetoothDevicesExecutor.MethodResult data) {
        JSONObject result = new JSONObject();
        Error error = NO_ERROR;

        JSONArray btHfpDevicesJson = new JSONArray();

        if (data != null) {
            try {
                for (Map<String, Object> btHfpDevice : data.getAvailableBluetoothDevices()) {
                    JSONObject btHfpDeviceJson = new JSONObject();

                    JSONObject bluetoothDeviceJson = new JSONObject();
                    Map<String, Object> bluetoothDevice = (Map) btHfpDevice.get("device");

                    bluetoothDeviceJson.put("mac", bluetoothDevice.get("mac").toString());
                    bluetoothDeviceJson.put("name", bluetoothDevice.get("name").toString());

                    btHfpDeviceJson.put("device", bluetoothDeviceJson);
                    btHfpDeviceJson.put("hfpConnected",
                            btHfpDevice.get("hfpConnected"));
                    btHfpDeviceJson.put("a2dpConnected",
                            btHfpDevice.get("a2dpConnected"));
                    btHfpDeviceJson.put("rfcommConnected",
                            btHfpDevice.get("rfcommConnected"));

                    btHfpDevicesJson.put(btHfpDeviceJson);
                }
                result.put("btHfpDevices", btHfpDevicesJson);
            } catch (JSONException e) {
                error = WRAPPING_RESPONSE_ERROR.setMessage(e.getMessage());
            }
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

        public List<Map<String, Object>> getAvailableBluetoothDevices() {
            return btHfpDevices;
        }
    }
}
