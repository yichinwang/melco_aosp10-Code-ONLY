package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.cms.Error.NO_ERROR;
import static com.mitsubishielectric.ahu.efw.cms.Error.PARSING_REQUEST_ERROR;
import static com.mitsubishielectric.ahu.efw.cms.Error.REQUEST_JSON_IS_EMPTY_ERROR;
import static com.mitsubishielectric.ahu.efw.cms.Error.REQUEST_JSON_IS_NULL_ERROR;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public class Receiver extends BroadcastReceiver {
    private static final String TAG = "CMSR";
    private JSONObject mRequest;
    private JSONObject mParams;
    private String mMethod;
    private int mId = 0;

    private final IConnectionManagementService mIcms;

    public Receiver(IConnectionManagementService iCms) {
        mIcms = iCms;
    }

    @Override
    public void onReceive(Context context, Intent requestIntent) {
        Intent responseIntent = handleRequest(requestIntent);
        Log.w(TAG, String.valueOf(responseIntent.getExtras()));
    }

    public Intent handleRequest(Intent requestIntent) {

        String requestJson = requestIntent.getStringExtra("data");
        Error error;

        if (requestJson == null) {
            error = REQUEST_JSON_IS_NULL_ERROR;
        } else if (requestJson.equals("")) {
            error = REQUEST_JSON_IS_EMPTY_ERROR;
        } else {
            error = parseRequest(requestJson);

            if (error == NO_ERROR) {
                List<Function<JSONObject, Error>> steps = new ArrayList<>();
                steps.add(this::parseId);
                steps.add(this::parseMethod);
                steps.add(this::parseParams);

                for (Function<JSONObject, Error> step : steps) {
                    error = step.apply(mRequest);
                    if (error != NO_ERROR) break;
                }
            }
        }

        if (error == NO_ERROR) {
            return new MethodExecuteCommandProvider()
                    .getCommand(mMethod)
                    .execute(mIcms, mParams, mId);
        } else {
            return new ResponseIntentProvider()
                    .getResponseIntent(new JSONObject(), error, mId);
        }
    }

    private Error parseRequest(String requestJson) {
        try {
            mRequest = new JSONObject(requestJson);
            return NO_ERROR;
        } catch (JSONException e) {
            return PARSING_REQUEST_ERROR.setMessage(e.getMessage());
        }
    }

    private Error parseId(JSONObject request) {
        try {
            mId = request.getInt("id");
            return NO_ERROR;
        } catch (JSONException e) {
            return PARSING_REQUEST_ERROR.setMessage(e.getMessage());
        }
    }

    private Error parseMethod(JSONObject request) {
        try {
            mMethod = request.getString("method");
            return NO_ERROR;
        } catch (JSONException e) {
            return PARSING_REQUEST_ERROR.setMessage(e.getMessage());
        }
    }

    private Error parseParams(JSONObject request) {
        try {
            mParams = request.getJSONObject("params");
            return NO_ERROR;
        } catch (JSONException e) {
            return PARSING_REQUEST_ERROR.setMessage(e.getMessage());
        }
    }
}
