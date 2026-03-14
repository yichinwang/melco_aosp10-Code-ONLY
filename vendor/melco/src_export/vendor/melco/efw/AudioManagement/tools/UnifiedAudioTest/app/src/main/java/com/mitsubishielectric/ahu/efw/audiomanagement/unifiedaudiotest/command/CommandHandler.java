package com.mitsubishielectric.ahu.efw.audiomanagement.unifiedaudiotest.command;

import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.Map;
import java.util.TreeMap;

public class CommandHandler {
    private String LOG_TAG = "CommandHandler";

    private Map<String, IHandleCommand> mapCallback = new TreeMap<>();

    public CommandHandler(ICommandSetup[] initArray) {
        for (ICommandSetup objectSetup : initArray) {
            objectSetup.setupCommandCallbacks(mapCallback);
        }
    }

    public void onReceive(String commandJsonString) {
        Log.i(LOG_TAG, "OnReceive");

        try {
            JSONObject commandJson = new JSONObject(commandJsonString);
            JSONArray array = commandJson.getJSONArray("sequence");
            for (int i=0; i < array.length(); i++) {
                JSONObject json = array.getJSONObject(i);
                String commandName = json.get("commandId").toString();
                Log.d(LOG_TAG, "commandName : " + commandName);
                try {
                    mapCallback.get(commandName).handle(commandName, json.get("value"));
                } catch (Exception e) {
                    Log.e(LOG_TAG, "Error executing command: " + e.getMessage());
                }
            }

        } catch (Exception e) {
            Log.e(LOG_TAG, "Error parsing JSON:" + e.getMessage());
        }
    }
}
