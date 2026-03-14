package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.cms.Error.NO_ERROR;

import android.content.Intent;

import org.json.JSONException;
import org.json.JSONObject;

public class ResponseIntentProvider {

    public Intent getResponseIntent(JSONObject result, Error error, int id) {
        String responseJson = getResponseJson(result, error, id);

        Intent responseIntent = new Intent();
        responseIntent.setAction("com.mitsubishielectric.ahu.efw.lib.cms.intent.action.TEST");
        responseIntent.putExtra("responseJson", responseJson);

        return responseIntent;
    }

    private String getResponseJson(JSONObject result, Error err, int id) {
        JSONObject response = new JSONObject();
        JSONObject error = new JSONObject();

        result = (result == null) ? new JSONObject() : result;
        err = (err == null) ? NO_ERROR : err;

        try {
            error.put("code", err.getCode());
            error.put("message", err.getMessage());

            response.put("result", result);
            response.put("error", error);
            response.put("id", id);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        return response.toString();
    }
}
