/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// IPersistFileManager.aidl
package com.mitsubishielectric.ahu.appservice.fcapersistfileserviceinterface;

import android.os.Binder;
import android.os.RemoteException;

public interface IFcaPersistFileService {
    boolean writePersistFiles(String packageName, String absFilePath, byte[] data) throws RemoteException;
    byte[] retrievePersistFiles(String packageName, String relFilePath) throws RemoteException;
    boolean deletePersistFiles(String packageName, String[] relFilePath) throws RemoteException;
    String[] getPersistFilesList(String packageName) throws RemoteException;

    public static abstract class Stub extends Binder implements IFcaPersistFileService {

    }
}
