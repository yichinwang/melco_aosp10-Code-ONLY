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

public final class MethodSetBluetoothOobInfoExecutor extends MethodBaseExecutor
        <MethodSetBluetoothOobInfoExecutor.MethodParams,
                MethodSetBluetoothOobInfoExecutor.MethodResult> {

    @Override
    protected Status<MethodParams> parse(@NonNull JSONObject params) {
        MethodParams methodParams = null;
        Error error = NO_ERROR;

        try {
            String name = params.getString("name");
            String linkKey = params.getString("linkKey");
            String mac = params.getString("mac");
            int linkKeyType = params.getInt("linkKeyType");

            methodParams = new MethodParams(name, linkKey, mac, linkKeyType);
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
            String name = data.getName();
            String linkKey = data.getLinkKey();
            String mac = data.getMac();
            int linkKeyType = data.getLinkKeyType();

            boolean isInfoSetted = iCms.setBluetoothOobInfo(name, linkKey, mac, linkKeyType);
            methodResult = new MethodResult(isInfoSetted);
        }

        return new Status<>(methodResult, NO_ERROR);
    }

    @Override
    protected Status<JSONObject> wrap(@Nullable MethodResult data) {
        JSONObject result = new JSONObject();
        Error error = NO_ERROR;

        if (data != null) {
            try {
                result.put("isInfoSetted", data.isInfoSetted());
            } catch (JSONException e) {
                error = WRAPPING_RESPONSE_ERROR.setMessage(e.getMessage());
            }
        }

        return new Status<>(result, error);
    }

    class MethodParams {
        private final String name;
        private final String linkKey;
        private final String mac;
        private final int linkKeyType;

        public MethodParams(String name, String linkKey, String mac, int linkKeyType) {
            this.name = name;
            this.linkKey = linkKey;
            this.mac = mac;
            this.linkKeyType = linkKeyType;
        }

        public String getName() {
            return name;
        }

        public String getLinkKey() {
            return linkKey;
        }

        public String getMac() {
            return mac;
        }

        public int getLinkKeyType() {
            return linkKeyType;
        }
    }

    class MethodResult {
        private final boolean isInfoSetted;

        public MethodResult(boolean isInfoSetted) {
            this.isInfoSetted = isInfoSetted;
        }

        public boolean isInfoSetted() {
            return isInfoSetted;
        }
    }
}
