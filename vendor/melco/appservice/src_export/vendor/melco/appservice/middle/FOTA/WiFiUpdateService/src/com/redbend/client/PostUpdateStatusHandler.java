/*
 *******************************************************************************
 *
 * PostUpdateStatusHandler.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

package com.redbend.client;


import com.mitsubishielectric.ahu.appservice.ota.rb.util.Log;
import android.content.Context;

import com.redbend.app.Event;
import com.redbend.app.EventVar;
import com.redbend.app.EventHandler;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;

/**
 * This module is a simulation for post update status request and response
 */
public class PostUpdateStatusHandler extends EventHandler {
    private static String LOG_TAG = "PostUpdateStatusHandler";
    private static String POST_UPDATE_FAILING_GROUPS_FILE = "post_update_failing_groups.csv";
    private String mFailingGroups;

    public PostUpdateStatusHandler(Context ctx) {
        super(ctx);
    }

    @Override
    protected void genericHandler(Event ev) {
        int postUpdateResult = getFailingGroups();
        Event event = new Event("D2B_POST_UPDATE_STATUS_RES")
                .addVar(new EventVar("VAR_POST_UPDATE_STATUS_FAILING_GROUPS", mFailingGroups))
                .addVar(new EventVar("VAR_POST_UPDATE_STATUS_RESULT", postUpdateResult));

        Log.d(LOG_TAG, "Sending event " + event.getName());
        ((ClientService)ctx).sendEvent(event);
    }

    /**
     * get the failing groups from CSV.
     * @return result of the post update, if there are failing groups returns fail, else success
     */
    private int getFailingGroups() {
        try {
            mFailingGroups = readCsvFile();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return mFailingGroups.length() > 0 ? 1 : 0;
    }

    private String readCsvFile() throws IOException {
        File file = new File(POST_UPDATE_FAILING_GROUPS_FILE);
        String line = "";
        if (!file.exists()){
            Log.d(LOG_TAG,   "The file:" +POST_UPDATE_FAILING_GROUPS_FILE+  " not found!");
            return line;
        }
        Log.d(LOG_TAG, POST_UPDATE_FAILING_GROUPS_FILE + "Was found!");
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            line = br.readLine();
        }
        return line;
    }
}
