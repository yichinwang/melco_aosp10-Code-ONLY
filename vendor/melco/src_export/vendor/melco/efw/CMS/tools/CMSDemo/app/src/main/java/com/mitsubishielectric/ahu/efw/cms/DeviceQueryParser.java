package com.mitsubishielectric.ahu.efw.cms;

import com.mitsubishielectric.ahu.efw.lib.cms.DeviceQuery;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class DeviceQueryParser {

    public DeviceQuery getDeviceQuery(JSONArray jsonArray) throws JSONException {
        DeviceQuery deviceQuery = new DeviceQuery();

        for (int i = 0; i < jsonArray.length(); i++) {
            JSONObject jsonObject = jsonArray.getJSONObject(i);

            String key = jsonObject.keys().next();

            if ("hasBTMac".equals(key)) {
                deviceQuery = applyHasBTMac(deviceQuery);
            } else if ("fromId".equals(key)) {
                deviceQuery = applyFromId(deviceQuery, jsonObject, key);
            } else if ("fromIds".equals(key)) {
                deviceQuery = applyFromIds(deviceQuery, jsonObject, key);
            } else if ("hasCapability".equals(key)) {
                deviceQuery = applyHasCapability(deviceQuery, jsonObject, key);
            } else if ("nothaveCapability".equals(key)) {
                deviceQuery = applyNothaveCapability(deviceQuery, jsonObject, key);
            } else if ("actCapability".equals(key)) {
                deviceQuery = applyActCapability(deviceQuery, jsonObject, key);
            } else if ("notActCapability".equals(key)) {
                deviceQuery = applyNotActCapability(deviceQuery, jsonObject, key);
            } else if ("disactCapability".equals(key)) {
                deviceQuery = applyDisactCapability(deviceQuery, jsonObject, key);
            } else if ("notDisactCapability".equals(key)) {
                deviceQuery = applyNotDisactCapability(deviceQuery, jsonObject, key);
            } else if ("isConnected".equals(key)) {
                deviceQuery = applyIsConnected(deviceQuery, jsonObject, key);
            } else if ("isNotConnected".equals(key)) {
                deviceQuery = applyIsNotConnected(deviceQuery, jsonObject, key);
            } else if ("eqBTMac".equals(key)) {
                deviceQuery = applyEqBTMac(deviceQuery, jsonObject, key);
            } else if ("matchExtra".equals(key)) {
                deviceQuery = applyMatchExtra(deviceQuery, jsonObject, key);
            } else if ("notMatchExtra".equals(key)) {
                deviceQuery = applyNotMatchExtra(deviceQuery, jsonObject, key);
            } else if ("and".equals(key)) {
                deviceQuery = applyAnd(deviceQuery, jsonObject, key);
            } else if ("or".equals(key)) {
                deviceQuery = applyOr(deviceQuery, jsonObject, key);
            } else if ("xor".equals(key)) {
                deviceQuery = applyXor(deviceQuery, jsonObject, key);
            } else if ("exclude".equals(key)) {
                deviceQuery = applyExclude(deviceQuery, jsonObject, key);
            }
        }

        return deviceQuery;
    }

    private DeviceQuery applyHasBTMac(DeviceQuery deviceQuery) {
        return deviceQuery.hasBTMac();
    }

    private DeviceQuery applyFromId(DeviceQuery deviceQuery,
            JSONObject jsonObject, String key) throws JSONException {
        return deviceQuery.fromId(jsonObject.getInt(key));
    }

    private DeviceQuery applyFromIds(DeviceQuery deviceQuery,
            JSONObject jsonObject, String key) throws JSONException {
        JSONArray idsJsonArray = jsonObject.getJSONArray(key);
        int[] ids = new int[idsJsonArray.length()];

        for (int i = 0; i < idsJsonArray.length(); i++) {
            ids[i] = idsJsonArray.getInt(i);
        }

        return deviceQuery.fromIds(ids);
    }

    private DeviceQuery applyHasCapability(DeviceQuery deviceQuery,
            JSONObject jsonObject, String key) throws JSONException {
        return deviceQuery.hasCapability(jsonObject.getString(key));
    }

    private DeviceQuery applyNothaveCapability(DeviceQuery deviceQuery,
            JSONObject jsonObject, String key) throws JSONException {
        return deviceQuery.nothaveCapability(jsonObject.getString(key));
    }

    private DeviceQuery applyActCapability(DeviceQuery deviceQuery,
            JSONObject jsonObject, String key) throws JSONException {
        return deviceQuery.actCapability(jsonObject.getString(key));
    }

    private DeviceQuery applyNotActCapability(DeviceQuery deviceQuery,
            JSONObject jsonObject, String key) throws JSONException {
        return deviceQuery.notActCapability(jsonObject.getString(key));
    }

    private DeviceQuery applyDisactCapability(DeviceQuery deviceQuery,
            JSONObject jsonObject, String key) throws JSONException {
        return deviceQuery.disactCapability(jsonObject.getString(key));
    }

    private DeviceQuery applyNotDisactCapability(DeviceQuery deviceQuery,
            JSONObject jsonObject, String key) throws JSONException {
        return deviceQuery.notDisactCapability(jsonObject.getString(key));
    }

    private DeviceQuery applyIsConnected(DeviceQuery deviceQuery,
            JSONObject jsonObject, String key) throws JSONException {
        return deviceQuery.isConnected(jsonObject.getString(key));
    }

    private DeviceQuery applyIsNotConnected(DeviceQuery deviceQuery,
            JSONObject jsonObject, String key) throws JSONException {
        return deviceQuery.isNotConnected(jsonObject.getString(key));
    }

    private DeviceQuery applyEqBTMac(DeviceQuery deviceQuery,
            JSONObject jsonObject, String key) throws JSONException {
        return deviceQuery.eqBTMac(jsonObject.getString(key));
    }

    private DeviceQuery applyMatchExtra(DeviceQuery deviceQuery,
            JSONObject jsonObject, String key) throws JSONException {
        JSONObject matchExtraJsonObject = jsonObject.getJSONObject(key);

        String matchExtraKey = matchExtraJsonObject.getString("key");
        String matchExtraValue = matchExtraJsonObject.getString("value");

        return deviceQuery.matchExtra(matchExtraKey, matchExtraValue);
    }

    private DeviceQuery applyNotMatchExtra(DeviceQuery deviceQuery,
            JSONObject jsonObject, String key) throws JSONException {
        JSONObject notMatchExtraJsonObject = jsonObject.getJSONObject(key);

        String notMatchExtraKey = notMatchExtraJsonObject.getString("key");
        String notMatchExtraValue = notMatchExtraJsonObject.getString("value");

        return deviceQuery.notMatchExtra(notMatchExtraKey, notMatchExtraValue);
    }

    private DeviceQuery applyAnd(DeviceQuery deviceQuery,
            JSONObject jsonObject, String key) throws JSONException {
        JSONObject andJsonObject = jsonObject.getJSONObject(key);
        JSONArray deviceQueryJsonArray = andJsonObject.getJSONArray("deviceQuery");

        DeviceQuery innerQuery = getDeviceQuery(deviceQueryJsonArray);

        return deviceQuery.and(innerQuery);
    }

    private DeviceQuery applyOr(DeviceQuery deviceQuery,
            JSONObject jsonObject, String key) throws JSONException {
        JSONObject orJsonObject = jsonObject.getJSONObject(key);
        JSONArray deviceQueryJsonArray = orJsonObject.getJSONArray("deviceQuery");

        DeviceQuery innerQuery = getDeviceQuery(deviceQueryJsonArray);

        return deviceQuery.or(innerQuery);
    }

    private DeviceQuery applyXor(DeviceQuery deviceQuery,
            JSONObject jsonObject, String key) throws JSONException {
        JSONObject xorJsonObject = jsonObject.getJSONObject(key);
        JSONArray deviceQueryJsonArray = xorJsonObject.getJSONArray("deviceQuery");

        DeviceQuery innerQuery = getDeviceQuery(deviceQueryJsonArray);

        return deviceQuery.xor(innerQuery);
    }

    private DeviceQuery applyExclude(DeviceQuery deviceQuery,
            JSONObject jsonObject, String key) throws JSONException {
        JSONObject excludeJsonObject = jsonObject.getJSONObject(key);
        JSONArray deviceQueryJsonArray = excludeJsonObject.getJSONArray("deviceQuery");

        DeviceQuery innerQuery = getDeviceQuery(deviceQueryJsonArray);

        return deviceQuery.exclude(innerQuery);
    }
}
