/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.saver;

import android.content.Context;

import java.util.Map;

public final class InstallerSaver extends AppManagerSaver {

    private static final String INSTALED_APP_FILE = "Applications";

    public InstallerSaver(Context context) {
        super(context, INSTALED_APP_FILE);
    }

    public void saveApplication(String packageName, String hashArray) {
        saveString(packageName, hashArray);
    }

    public String getApplicationHash(String packageName) {
        return getString(packageName, null);
    }

    public void removeApplication(String packageName) {
        removeValue(packageName);
    }

    public void removeAllApplications() {
        clear();
    }

    public Map<String, ?> getAllInstalledAplication() {
        return getAll();
    }

    public boolean isAppInstalled(String packageName) {
        return contains(packageName);
    }

}
