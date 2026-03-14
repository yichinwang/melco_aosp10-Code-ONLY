/**
 * @file        MediaDiagServiceInterface.java
 * @brief       Class for DiagService to Media Service API calls.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Resmi T M
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.stub;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.mediaservice.data.diag.DiagServiceManager;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.IMediaDiagInterface;


/**
 * @brief Class for DiagService to Media service API calls
 */
public class MediaDiagServiceInterface extends IMediaDiagInterface.Stub {

    /**
     * Member variable for keeping the instance of SourceFactory.
     */
    private final DiagServiceManager mDiagManager = new DiagServiceManager();

    /**
     * @brief constructor to get context
     */
    MediaDiagServiceInterface() {
    }

    /**
     * @brief Method to get total Device Elapsed time.
     * @param sourceType : Source type
     * @return int: total Device Elapsed time.
     * @throws RemoteException : remote exception.
     */
    @Override
    public int getDeviceElapsedTime(int sourceType) throws RemoteException {
        return mDiagManager.getDeviceElapsedTime(sourceType);
    }

    /**
     * @brief Method to get total number of Memory Insertions.
     * @param sourceType : Source type
     * @return int: Total number of Memory Insertions.
     * @throws RemoteException : remote exception.
     */
    @Override
    public int getDeviceMemoryInsertions(int sourceType) throws RemoteException {
        return mDiagManager.getDeviceMemoryInsertions(sourceType);
    }

    /**
     * @brief Method to get total number of Memory Indexing.
     * @param sourceType : Source type
     * @return int: Total number of Memory Indexing.
     * @throws RemoteException : remote exception.
     */
    @Override
    public int getDeviceMemoryIndexing(int sourceType) throws RemoteException {
        return mDiagManager.getDeviceMemoryIndexing(sourceType);
    }

    /**
     * @brief Method to switch the audio source to the requested source type.
     * @param sourceType : Source type
     * @throws RemoteException : remote exception.
     */
    @Override
    public void switchSource(int sourceType) throws RemoteException {
        mDiagManager.switchSource(sourceType);
    }

    /**
     * @brief Method to get the USB device type.
     * @param sourceType : Source type
     * @return int: USB device type.
     * @throws RemoteException : remote exception.
     */
    @Override
    public int getUsbDeviceType(int sourceType) throws RemoteException {
        return mDiagManager.getUsbDeviceType(sourceType);
    }
}
