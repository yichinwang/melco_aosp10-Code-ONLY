/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// IVoiceRecognitionService.aidl

package com.mitsubishielectric.ahu.appservice.fcavoicerecognitionserviceinterface;

import android.os.Binder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.fcavoicerecognitionserviceinterface.IFCAIVoiceRecognitionCallback;

import java.util.Map;

public interface IVoiceRecognitionService {

    /**
     * Number of TTS Text Messages Received.
     * A TTS received refers to the system that reads the text of a message received.
     *
     * @return number of TTS text messages received.
     * @throws PropertyNotSupported if the platform does not support this API.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VOICE_RECOGNITION_READ_LOW)
     */
    long getNumTTSMessageReceived() throws RemoteException;

    /**
     * Number of TTS Text Messages Initiated. A new TTS message is counted when
     * the user starts the request.
     * A TTS Initiated represents user's dictated text.
     *
     * @return number of TTS Text messages initiated.
     * @throws PropertyNotSupported if the platform does not support this API.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VOICE_RECOGNITION_READ_LOW)
     */
    long getTTSMessageInitiated() throws RemoteException;

    /**
     * Return whether there is an ongoing Voice Recognition Session
     *
     * @return a boolean set to true if a Voice Recognition Session is ongoing
     * @throws PropertyNotSupported if the platform does not support this API.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VOICE_RECOGNITION_READ_LOW)
     */
    boolean getVRStatus() throws RemoteException;

    /**
     * Get Voice Recognition Status for each external device currently connected.
     * Can be considered an external VR any device capable of start a VR session through
     * soft/hard car button or able to interact with the system through its own VR.
     * (e.g. Android Auto, CarPlay, etc )
     *
     * @return an HashMap where each entry's key is external device ID and value is a VRSessionStatus enum value
     *      represented as an ordinal value
     * @throws PropertyNotSupported if the platform does not support this API.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VOICE_RECOGNITION_READ_LOW)
     */
    Map getExtDeviceVRStatus() throws RemoteException;

    /**
     * Get On-Board voice recognition session status
     *
     * @return a VRSessionStatus enum value that represents On-Board Voice Recognition Session Status
     *      represented as an ordinal value
     * @throws PropertyNotSupported if the platform does not support this API.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VOICE_RECOGNITION_READ_LOW)
     */
    int getOnBoardVRStatus() throws RemoteException;

    /**
     * Registers listening for Voice Recognition change callback
     *
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VOICE_RECOGNITION_READ_LOW
     */
    boolean registerVoiceRecognitionCallback(IFCAIVoiceRecognitionCallback callback) throws RemoteException;

    /**
     * Unregisters listening for Voice Recognition change callback
     *
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VOICE_RECOGNITION_READ_LOW
     */
    boolean unregisterVoiceRecognitionCallback(IFCAIVoiceRecognitionCallback callback) throws RemoteException;

    public static abstract class Stub extends Binder implements IVoiceRecognitionService {

    }
}
