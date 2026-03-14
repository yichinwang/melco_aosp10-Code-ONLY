/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.ahu.lib.persistfilelib;

import android.annotation.NonNull;
import android.content.Context;
import android.os.RemoteException;

import com.fca.uconnect.PersistFileException;
import com.fca.uconnect.managers.IPersistFileManager;
import com.mitsubishielectric.ahu.appservice.fcapersistfileserviceinterface.IFcaPersistFileService;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.SecurityException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;

public final class PersistFileManager implements IPersistFileManager {

    private static final String FOLDER_NAME_DATA = "/data/data/";
    private Context mContext;
    private String mPackageName;
    private final IFcaPersistFileService mService;

    public PersistFileManager(IFcaPersistFileService serviceConnection, Context context) {
        mService = serviceConnection;
        mContext = context;
        mPackageName = getPackageName();
    }

    private byte[] readFileToByteArray(Path filePath) {
        byte[] array = new byte[0];
        try {
            array = Files.readAllBytes(filePath);
        } catch (IOException e) {
            // return null to differentiate empty file data and exception situations
            array = null;
        }
        return array;
    }

    public String getPackageName() {
        return mContext.getPackageName();
    }

    @Override
    public String getManagerVersion() {
        return version;
    }

    @Override
    public boolean writePersistFiles(@NonNull String[] absFilePaths) throws PersistFileException {
        boolean result = true;
        HashMap<String, Integer> fileStatusMap = new HashMap<String, Integer>();
        for (String absFilePath : absFilePaths) {
            boolean currentResult = false;
            try {
                if (absFilePath != null) {
                    File tmpFile = new File(absFilePath);
                    currentResult = tmpFile.exists() &&
                            mService.writePersistFiles(
                                    mPackageName,
                                    absFilePath,
                                    readFileToByteArray(Paths.get(absFilePath)));
                }
                result = currentResult && result;
            } catch (RemoteException e) {
                result = false;
            }
            fileStatusMap.put(absFilePath, currentResult ? PersistFileException.RESPONSE_CODE_SUCCESS
                    : PersistFileException.RESPONSE_CODE_FAIL);
        }
        if (!result) {
            throw new PersistFileException(fileStatusMap);
        }
        return result;
    }

    @Override
    public boolean retrievePersistFiles(@NonNull String[] relFilePaths) throws PersistFileException {
        HashMap<String, Integer> fileStatusMap = new HashMap<String, Integer>();
        boolean anyErrorOccured = false;

        for (String relFilePath : relFilePaths) {
            int status = PersistFileException.RESPONSE_CODE_FAIL;

            byte[] data = new byte[0];
            try {
                data = mService.retrievePersistFiles(mPackageName, relFilePath);
            } catch (RemoteException e) {
                data = null;
            }
            if (data != null) {
                try {
                    final File dataFile =
                            new File(FOLDER_NAME_DATA + mPackageName + "/" + relFilePath);
                    final File parent = dataFile.getParentFile();
                    if ((parent.exists() || parent.mkdirs()) &&
                            (dataFile.exists() || dataFile.createNewFile())) {
                        try (OutputStream os = new FileOutputStream(dataFile, false)) {
                            os.write(data);
                            status = PersistFileException.RESPONSE_CODE_SUCCESS;
                        }
                    }
                } catch (IOException | SecurityException e) {
                }

            }

            if (status != PersistFileException.RESPONSE_CODE_SUCCESS)
                anyErrorOccured = true;

            fileStatusMap.put(relFilePath, status);
        }

        if (anyErrorOccured)
            throw new PersistFileException(fileStatusMap);

        return true;
    }

    @Override
    public boolean deletePersistFiles(@NonNull String[] relFilePaths) throws PersistFileException {
        try {
            return mService.deletePersistFiles(mPackageName, relFilePaths);
        } catch (RemoteException e) {
            throw new PersistFileException();
        }
    }

    @Override
    public String[] getPersistFilesList() throws PersistFileException {
        try {
            return mService.getPersistFilesList(mPackageName);
        } catch (RemoteException e) {
            throw new PersistFileException();
        }
    }
}
