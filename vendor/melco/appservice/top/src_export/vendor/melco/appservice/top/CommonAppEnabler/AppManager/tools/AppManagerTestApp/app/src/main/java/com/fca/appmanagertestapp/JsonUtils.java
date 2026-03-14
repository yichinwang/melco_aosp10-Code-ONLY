package com.fca.appmanagertestapp;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;

import org.json.JSONException;
import org.json.JSONObject;

import static com.fca.appmanagertestapp.MainActivity.TAG;
import static com.fca.appmanagertestapp.MainActivity.TAG_CLI;

public class JsonUtils {

    /* Result Value as a scalar value
     * {"result": true,"id":<id>} */
    private static String resultValue = "";

    /* Result Value as dict/map
    * {"result":{"arg1":<arg1-value1>,"arg2":<arg2-value2>,"id":<id>} */
    private static JSONObject resultDict = new JSONObject();

    /* Data as a nested dictionary to result
    /* {"result":{"data":{"key1":<value1>,"key2":<value2>}},"id":<id>} */
    private static JSONObject data = new JSONObject();

    /* Error response */
    private static JSONObject error = new JSONObject();

    /* Complete response to send*/
    private static JSONObject response = new JSONObject();

    /**
     * Set the result value
     */
    public static void setJsonResult(String value) {
        resultValue = value;
    }

    /**
     * Add key/value to the result dictionary
     */
    public static void addJsonResult(String key, Object value) {
        try {
            resultDict.put(key, value);
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    /**
     * Add extra key/value to the data dictionary
     */
    public static void addJsonData(String key, Object value) {
        try {
            data.put(key, value);
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    public static void addJsonError(String key, Object value) {
        try {
            resultDict.put(key, value);
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    /**
     * Assemble RPC Response
     * Send the response to logcat
     * Clear reset values of all intermediate objects
     * //TODO: May be it should be separated
     */
    public static void sendJsonResponse() {
        try {
            /* The scalar result value exists so response doesn't need any more values */
            if (!resultValue.equals("") ) {
                response.put("result", resultValue);
            }
            /* There isn't a scalar value so send a dictionary */
            else if (resultDict.length() != 0) {
                if (data.length() != 0) {
                    resultDict.put("data", data);
                }
                response.put("result", resultDict);
            } else if (error.length() != 0)
                response.put("error", error);
            response.put("id", ((MainActivity) MainActivity.getContext()).getRequestId());
        } catch (JSONException e) {
            e.printStackTrace();
        }
        Log.i(TAG_CLI, response.toString());
        // Clear json to collect data for next result from scratch
        response = new JSONObject();
        resultDict = new JSONObject();
        error = new JSONObject();
        data = new JSONObject();
        resultValue = "";
    }

    public static void printIntentExtra(Intent intent) {
        Bundle bundle = intent.getExtras();
        if (bundle != null) {
            for (String key : bundle.keySet()) {
                Log.d(TAG_CLI, key + " : " + (bundle.get(key) != null ? bundle.get(key) : "NULL"));
            }
        }
    }

    public static void printError(int errorCode, String message, int id) {
        try {
            JSONObject errorJson = new JSONObject();
            JSONObject responseJson = new JSONObject();
            errorJson.put("code", errorCode);
            errorJson.put("message", message);
            responseJson.put("error", errorJson);
            responseJson.put("id", id);
            Log.e(TAG_CLI, responseJson.toString());
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }
}
