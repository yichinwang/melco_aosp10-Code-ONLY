/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.ahu.lib.persistfilelib;

import com.mitsubishielectric.ahu.appservice.fcapersistfileserviceinterface.IFcaPersistFileService;

import android.content.Context;
import com.fca.uconnect.managers.IPersistFileManager;

public final class PersistFileManager implements IPersistFileManager {

    public final static long TIME_INVALID = -1;

    private final String mVersion = "PersistFileManager v0.1";

    private final IFcaPersistFileService mService;

    public PersistFileManager(IFcaPersistFileService serviceConnection, Context ctx) {
        mService = serviceConnection;
    }

    @Override
    public String getManagerVersion() {
        return mVersion;
    }

    @Override
    public String[] getPersistFilesList() {
        return null;
    }

    @Override
    public boolean deletePersistFiles(String[] relFilePaths) { return false; }

    @Override
    public boolean retrievePersistFiles(String[] relFilePaths) { return false; }

    @Override
    public boolean writePersistFiles(String[] absFilePaths) { return false; }

}
