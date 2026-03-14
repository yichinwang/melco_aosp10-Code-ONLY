/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// IFcaAudioService.aidl
package com.mitsubishielectric.ahu.appservice.fcaaudioserviceinterface;

import android.os.Binder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.fcaaudioserviceinterface.IFcaIAudioCallback;
import com.mitsubishielectric.ahu.appservice.fcaaudioserviceinterface.IFCAIDataCaptureCallback;
import com.mitsubishielectric.ahu.appservice.fcaaudioserviceinterface.ParcelRadioDataSystem;
import com.mitsubishielectric.ahu.appservice.fcaaudioserviceinterface.ParcelAudioPlaybackInfo;
import com.mitsubishielectric.ahu.appservice.fcaaudioserviceinterface.ParcelAudioSettings;

public interface IFcaAudioService {

    /**
     * Current audio play back status.
     *
     * @return AudioPlaybackInfo is the current audio play back status and audio
     *         metadata that identifies the audio content (title, track length, ecc).
     * @throws PropertyNotSupported if the platform does not support this API.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_AUDIO_READ_LOW)
     */
    ParcelAudioPlaybackInfo getAudioPlaybackStatus() throws RemoteException;

    /**
     * Get current audio settings (Tone, Equilization, Balance, Fader)
     *
     * @return AudioSettings with tone, eq, balance and fader settings
     *
     * @throws PropertyNotSupported if the platform does not support this API.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_AUDIO_READ_LOW)
     */
    ParcelAudioSettings getCurrentAudioSettings() throws RemoteException;

    /**
     * Get the minimum dB value that can be returned from the left or right audio
     * channel.
     *
     * @return minimum decibel value.
     */
    double getMindBValue() throws RemoteException;

    /**
     * Get the maximum dB value that can be returned from the left or right audio
     * channel.
     *
     * @return maximum decibel value.
     */
    double getMaxdBValue() throws RemoteException;

    /**
     * Get the actual decibel value applied on the audio signal played on left audio channel.
     * This is the dB applied by the platform on the actual audio signal from the source, based on
     * user selected Volume level, Balance level and source gain matching value per the
     * selected audio source by user.
     *
     * @return decibel value applied on the audio signal played on left audio channel.
     */
    double getLeftAudioChanneldBLevel() throws RemoteException;

    /**
     * Get active Radio Data Station, RDS information.
     *
     * @return a RadioDataSystem identification details such as the call sign
     *         (unique designation for a transmitter station) or its brand name. Return null if
     *         there
     *         is no active RDS.
     * @throws PropertyNotSupported if the platform does not support this API.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_AUDIO_READ_LOW)
     */
    ParcelRadioDataSystem getCurrentRadioDataStation() throws RemoteException;

    /**
     * Get the actual decibel value applied on the audio signal played on right audio channel.
     * This is the dB applied by the platform on the actual audio signal from the source, based on
     * user selected Volume level, Balance level and source gain matching value per
     * the selected audio source by user.
     *
     * @return decibel value applied on the audio signal played on right audio channel.
     */
    double getRightAudioChanneldBLevel() throws RemoteException;

    /**
     * Releases the native Visualizer resources. It is a good practice to release the
     * visualization engine when not in use.
     *
     * Note - the IAudioManager implementation will contain an instance of the visualizer. Release will
     * only release resources for the visualizer that is associated with the IAudioManager implementation.
     * This will allow multiple apps to use this interface and each app can use an instance of the visualizer.
     *
     */
    void release() throws RemoteException;

    /**
     * Enable or disable the visualization engine.
     *
     * @param enabled requested enable state
     * @return {@link #SUCCESS} in case of success,
     * {@link #ERROR_INVALID_OPERATION} or {@link #ERROR_DEAD_OBJECT} in case of failure.
     */
    int setEnabled(boolean enabled) throws RemoteException;

    /**
     * Get current activation state of the visualizer.
     *
     * @return true if the visualizer is active, false otherwise
     */
    boolean getEnabled() throws RemoteException;

    /**
     * Returns the capture size range.
     *
     * @return the minimum capture size is returned in first array element and the maximum in second
     * array element.
     */
    int[] getCaptureSizeRange() throws RemoteException;

    /**
     * Returns the maximum capture rate for the callback capture method. This is the maximum value
     * for the rate parameter of the
     * {@link #setDataCaptureListener(OnDataCaptureListener, int, boolean, boolean)} method.
     * @return the maximum capture rate expressed in milliHertz
     */
    int getMaxCaptureRate() throws RemoteException;

    /**
     * Sets the capture size, i.e. the number of bytes returned by {@link #getWaveForm(byte[])} and
     * {@link #getFft(byte[])} methods. The capture size must be a power of 2 in the range returned
     * by {@link #getCaptureSizeRange()}.
     * This method must not be called when the Visualizer is enabled.
     * @param size requested capture size
     * @return {@link #SUCCESS} in case of success,
     * {@link #ERROR_BAD_VALUE} in case of failure.
     * The Visualizer must be enabled by calling the setEnabled(boolean)
     */
    int setCaptureSize(int size) throws RemoteException;

    /**
     * Returns current capture size.
     *
     * @return the capture size in bytes.
     */
    int getCaptureSize() throws RemoteException;

    /**
     * Returns the sampling rate of the captured audio.
     *
     * @return the sampling rate in milliHertz.
     */
    int getSamplingRate() throws RemoteException;

    /**
     * Gets the connected audio sources.
     *
     * Gets the current connected audio source list. Eg: USB2 is not Present and BT is disconnected
     * then the returned audio sources will be will be FM, AM, SXM, AUX, USB1, IPOD.
     *
     * @return array of available audio source names.
     */
    String[] getConnectedAudioSources() throws RemoteException;

    /**
     * Get the current connected (playing) audio source.
     *
     * @return the current audio source name.
     */
    String getCurrentConnectedAudioSource() throws RemoteException;

    /**
     * Set the connected audio source.
     *
     * @param audioSourceName to set.
     */
    void setConnectedAudioSource(String audioSourceName) throws RemoteException;

    /**
     * Register for audio change callbacks.
     *
     * @param callBack implementation.
     * @return boolean value to determine success. True for success false for failure.
     */
    boolean registerAudioCallback(IFcaIAudioCallback callBack) throws RemoteException;

    /**
     * Unregister for audio change callbacks.
     *
     * @param callBack implementation.
     * @return boolean value to determine success. True for success false for failure.
     */
    boolean unregisterAudioCallback(IFcaIAudioCallback callBack) throws RemoteException;

   /**
    * Registers a FCAIDataCaptureCallback interface and specifies the rate at which the capture
    * should be updated.
    *
    * Before capturing data, the Visualizer must be enabled by calling the setEnabled(boolean).
    *
    * @param callback FCAIDataCaptureCallback registered
    * @param rate in milliHertz at which the capture should be updated
    * the onFftDataCaptureChange(byte[], int) method will be called on the FCAIDataCaptureCallback interface.
    * @return boolean value to determine success. True for success false for failure.
    */
   boolean registerDataCaptureCallback(IFCAIDataCaptureCallback callBack, int rate) throws RemoteException;

   /**
    * Unregister FCAIDataCaptureCallback.
    *
    * @param callBack implementation.
    * @return boolean value to determine success. True for success false for failure.
    */
   boolean unregisterDataCaptureCallback(IFCAIDataCaptureCallback callBack) throws RemoteException;

   public static abstract class Stub extends Binder implements IFcaAudioService {

    }

}
