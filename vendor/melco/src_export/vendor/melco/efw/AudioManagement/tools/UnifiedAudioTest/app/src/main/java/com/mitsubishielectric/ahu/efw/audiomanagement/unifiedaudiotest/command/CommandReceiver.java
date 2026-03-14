package com.mitsubishielectric.ahu.efw.audiomanagement.unifiedaudiotest.command;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

public class CommandReceiver extends BroadcastReceiver {

    CommandHandler mCommandHandler = null;
    String LOG_TAG = "CommandReceiver";
    public CommandReceiver(CommandHandler handler) {
        mCommandHandler = handler;
        Log.i(LOG_TAG, "Start");
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        Log.i(LOG_TAG, "OnReceive");

        try {
            String data = intent.getStringExtra("commandJson");
            Log.i(LOG_TAG, "Received" + data);
            if(data != null) {
                mCommandHandler.onReceive(data);
            }
        } catch (Exception e) {
            Log.e(LOG_TAG, "Error received data is not valid." + "Exception: " + e.toString());
        }
    }
}
//NOTE: Testing commands:
//adb shell am broadcast -a com.example.audiomanagertestsequenceapp.intent.action.TEST --es commandJson "{sequence:[{commandId:sourceChangeStart,value:4}]}"
//adb shell "am broadcast -a com.example.audiomanagertestsequenceapp.intent.action.TEST --es commandJson '"'{sequence:[{commandId:fade,value:2},{commandId:balance,value:6}]}'"'"
