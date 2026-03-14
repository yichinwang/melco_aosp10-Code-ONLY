/**
 * @file        MediaServiceCallback.java
 * @brief       This class is a stub implementation for
 *              {@link com.mitsubishielectric.ahu.appservice.mediaservice.MediaService}. bind AIDL.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Zubair KK
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.stub;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.mediaservice.data.MediaServiceManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.settings.MediaSettingsManager;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.IMediaDiagInterface;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.IMediaListener;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.IMediaServiceCallback;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.IMediaServiceInterface;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.IMediaSettingsInterface;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.IMediaSettingsListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief This class is a stub implementation for
 *       {@link com.mitsubishielectric.ahu.appservice.mediaservice.MediaService}.
 *       bind AIDL.
 */
public class MediaServiceCallback extends IMediaServiceCallback.Stub {

    /**
     * Member variable for keeping the instance of MediaServiceManager.
     */
    private final MediaServiceManager mMediaServiceManager =
            MediaServiceManager.getMediaServiceManager();

    /**
     * Member variable for keeping the instance of MediaSettingsManager.
     */
    private final MediaSettingsManager mMediaSettingsManager =
            MediaSettingsManager.getMediaSettingsManager();

    /**
     * @brief Default constructor
     */
    public MediaServiceCallback() {
        /**
         * Defaul constructor
         */
    }

    /**
     * @brief API to get sync connection object.
     * @return IMediaServiceInterface Provides an AIDL interface which can be used to execute a
     *         task in service.
     */
    @Override
    public IMediaServiceInterface getSyncConnection() throws RemoteException {

        TraceLog.entryLog();
        TraceLog.exitLog();
        return new MediaServiceInterface();
    }

    /**
     * @brief API to register a async connection.
     * @param mediaListener : AIDL interface through which service communicate with HMI.
     */
    @Override
    public void registerAsyncConnection(IMediaListener mediaListener) throws RemoteException {

        TraceLog.entryLog();
        TraceLog.exitLog();
        mMediaServiceManager.registerAsyncCallBack(mediaListener);
    }

    /**
     * @brief API to unregister a async connection.
     * @param mediaListener : AIDL interface through which service communicate with HMI.
     */
    @Override
    public void unRegisterAsyncConnection(IMediaListener mediaListener) throws RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
        mMediaServiceManager.unRegisterAsyncCallBack(mediaListener);
    }

    /**
     * @brief API to get settings sync connection object.
     * @return IMediaSettingsInterface Provides an AIDL interface which can be used to execute a
     *         task in service.
     */
    @Override
    public IMediaSettingsInterface getSettingsSyncConnection() throws RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return new MediaSettingsInterface();
    }

    /**
     * @brief API to register a async connection.
     * @param mediaSettingsListener : AIDL interface through which service communicate with HMI.
     */
    @Override
    public void registerSettingsAsyncConnection(IMediaSettingsListener mediaSettingsListener) throws
            RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
        mMediaSettingsManager.registerSettingsSyncConnection(mediaSettingsListener);
    }

    /**
     * @brief API to unregister a sync connection.
     * @param mediaSettingsListener : AIDL interface through which service communicate with HMI.
     */
    @Override
    public void unRegisterSettingsSyncConnection(IMediaSettingsListener mediaSettingsListener)
            throws RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
        mMediaSettingsManager.unRegisterSettingsSyncConnection(mediaSettingsListener);
    }

    /**
     * @brief API to get syn connection object.
     * @return IMediaDiagInterface : Provides an AIDL interface which can be used to execute a
     *         task in service.
     * @throws RemoteException : remote exception.
     */
    @Override
    public IMediaDiagInterface getMediaDiagInterface() throws RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return new MediaDiagServiceInterface();
    }
}
