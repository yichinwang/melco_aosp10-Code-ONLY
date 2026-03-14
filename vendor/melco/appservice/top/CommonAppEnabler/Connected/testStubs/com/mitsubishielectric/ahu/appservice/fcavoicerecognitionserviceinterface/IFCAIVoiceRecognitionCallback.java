/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// IFCAIVoiceRecognitionCallback.aidl
package com.mitsubishielectric.ahu.appservice.fcavoicerecognitionserviceinterface;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.RemoteException;

public interface IFCAIVoiceRecognitionCallback extends IInterface {

    void onTTSMessageReceived() throws RemoteException;
    void onTTSMessageInitiated() throws RemoteException;

    /**
     * @param category is an enum representing the category of the command (MEDIA, PHONE, COMFORT_HVAC, NAVIGATION, VEHICLE, OTHER)
     *      represented as an ordinal value
     * @param cmd is a string representing requested command
     * @param ts_request is a timestamp (UNIX epoch) of the request
     * @param successful is a boolean set to true if the command has been successfully executed
     * @param ts_completion is a timestamp (UNIX epoch) once command is completed
     * @param passengerRequest is a boolean set to true only if this is a Passenger Voice Command request
     * @param isDialog is a boolean set to true if the entire command is a dialog
     */
    void onVRCommandUsage(int category, String cmd, long ts_request, boolean successful, long ts_completion, boolean passengerRequest, boolean isDialog) throws RemoteException;

    /**
     * @param audio is the binary data associated to the audio file
     * @param ts_request is the timestamp (UNIX epoch) associated to the request
     * @param TTS is the text to speech of the command request
     */
    void onTTSPlaybackUnrecognized(byte[] audio, long ts_request, String TTS) throws RemoteException;

    /**
     * @param category is an enum representing category of command
     *      represented as an ordinal value
     * @param cmd is a string representing requested command
     * @param ts is a timestamp (UNIX epoch) for the cancel request
     */
    void onCancelCommand(int category, String cmd, long ts) throws RemoteException;

    /**
     * @param isActive set to true if a voice recognition session is active
     */
    void onVRStatusChange(boolean isActive) throws RemoteException;

    /**
     * @param deviceID is a unique identifier for each device
     * @param status represents current status of Voice Recognition based on VRSessionStatus enum values
     *      represented as an ordinal value
     */
    void onExtDeviceVRStatusChange(String deviceID, int status) throws RemoteException;

    /**
     * @param status represents current status of voice recognition based on VRSessionStatus enum values
     *      represented as an ordinal value
     */
    void onOnBoardVRStatusChange(int status) throws RemoteException;

    public static abstract class Stub extends Binder implements IFCAIVoiceRecognitionCallback {
        @Override
        public IBinder asBinder () {return new Binder();}
    }
}
