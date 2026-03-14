package com.fca.uconnect.managers;

import com.fca.uconnect.PropertyNotSupported;

/**
 * IAudioManager provides an interface allowing applications to monitor and interact with the
 * vehicles analog audio system.
 *
 * This API is required as Android O-MR1 does not support analog audio visualization. The
 * IAudioManager
 * implementation will contain an instance of the visualizer.
 *
 * @author Fiat Chrysler Automobiles
 *
 *         <b>Change Log</b>
 *
 *         <table>
 *         <tr>
 *         <th class="colFirst" scope="col">Date</th>
 *         <th class="colFirst" scope="col">Version</th>
 *         <th class="colFirst" scope="col">CR</th>
 *         <th class="colLast" scope="col">Description</th>
 *         </tr>
 *         <tr>
 *         <td style="text - align: left; ">2020-10-20
 *         </td>
 *         <td style="text - align: left; ">1.6
 *         </td>
 *         <td style="text - align: left; ">DCR 17256
 *         </td>
 *         <td style="text - align: left; ">MY21, initial version to support analog audio. Use
 *         Android
 *         API for digital visualization.
 *         </td>
 *         </tr>
 *         <tr>
 *         <td style="text - align: left; ">2020-12-09
 *         </td>
 *         <td style="text - align: left; ">2.3
 *         </td>
 *         <td style="text - align: left; ">DCR 17648-17649
 *         </td>
 *         <td style="text - align: left; ">MY22, version number updated as part of the package
 *         release.
 *         </td>
 *         </tr>
 *         <tr>
 *         <td style="text - align: left; ">2021-02-07
 *         </td>
 *         <td style="text - align: left; ">2.4
 *         </td>
 *         <td style="text - align: left; ">DCR 17816-17941
 *         </td>
 *         <td style="text - align: left; ">MY22, version number updated as part of the package
 *         release.
 *         </td>
 *         </tr>
 *         <tr>
 *         <td style="text - align: left; ">2021-02-07
 *         </td>
 *         <td style="text - align: left; ">2.5
 *         </td>
 *         <td style="text - align: left; ">DCR 18410
 *         </td>
 *         <td style="text - align: left; ">MY22, version number updated as part of the package
 *         release.
 *         </td>
 *         </tr>
 *         <tr>
 *         <td style="text - align: left; ">2021-05-13
 *         </td>
 *         <td style="text - align: left; ">3.0
 *         </td>
 *         <td style="text - align: left; ">DCR 18784
 *         </td>
 *         <td style="text - align: left; ">MY23, added bluetooth to getConnectedAudioSources().
 *         use-case.
 *         </td>
 *         </tr>
 *         <tr>
 *             <td style="text - align: left; ">2021-07-02
 *             </td>
 *             <td style="text - align: left; ">3.1
 *             </td>
 *             <td style="text - align: left; ">DCR 18820
 *             </td>
 *             <td style="text - align: left; ">MY23, includes changes from 2.6 DCR 18819-18820 and
 *             2.7 DCR 18872. Added methods to get audio playback, audio settings, and RDS formation.
 *             Added constants for audio source definition.
 *            </td>
 *         </tr>
 *         <tr>
 *             <td style="text - align: left; ">2021-10-25
 *             </td>
 *             <td style="text - align: left; ">3.2
 *             </td>
 *             <td style="text - align: left; ">DCR 19975
 *             </td>
 *             <td style="text - align: left; ">MY23, removed the getTone API. It is already covered in the
 *             mid high and low frequency API.
 *            </td>
 *         </tr>
 *</table>
 *
 */
public interface IAudioManager extends IFcaBaseInterface
{

    /**
     * This interface version.
     */
    public static final String version = "3.2";

    /**
     * State of a Visualizer object that was not successfully initialized upon creation
     */
    public static final int STATE_UNINITIALIZED = 0;

    /**
     * State of a Visualizer object that is ready to be used.
     */
    public static final int STATE_INITIALIZED = 1;

    /**
     * State of a Visualizer object that is active.
     */
    public static final int STATE_ENABLED = 2;

    /**
     * Bluetooth Audio Source
     */
    public static final String VALUE_AUDIOSOURCE_BT = "BT";
    /**
     * AM Audio Source
     */
    public static final String VALUE_AUDIOSOURCE_AM = "AM";
    /**
     * FM Audio Source
     */
    public static final String VALUE_AUDIOSOURCE_FM = "FM";
    /**
     * SXM (satellite) Audio Source
     */
    public static final String VALUE_AUDIOSOURCE_SXM = "SXM";
    /**
     * AUX Audio Source
     */
    public static final String VALUE_AUDIOSOURCE_AUX = "AUX";
    /**
     * USB Audio Source
     */
    public static final String VALUE_AUDIOSOURCE_USB1 = "USB1";
    /**
     * IPOD Audio Source
     */
    public static final String VALUE_AUDIOSOURCE_IPOD = "IPOD";
    /**
     * Projection Audio Source like Android Auto.
     */
    public static final String VALUE_AUDIOSOURCE_PROJECTION = "PROJ";
    /**
     * DAB Audio Source
     */
    public static final String VALUE_AUDIOSOURCE_DAB = "DAB";

    /**
     * State for AudioPlayback
     */
    public static enum AudioPlaybackState
    {
        PLAYING, PAUSED
    }

    /**
     * Current audio play back status.
     *
     * @return AudioPlaybackInfo is the current audio play back status and audio
     *         metadata that identifies the audio content (title, track length, ecc).
     * @throws PropertyNotSupported if the platform does not support this API.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_AUDIO_READ_LOW)
     */
    AudioPlaybackInfo getAudioPlaybackStatus() throws PropertyNotSupported;

    /**
     * Get current audio settings (Tone, Equilization, Balance, Fader)
     *
     * @return AudioSettings with tone, eq, balance and fader settings
     *
     * @throws PropertyNotSupported if the platform does not support this API.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_AUDIO_READ_LOW)
     */
    AudioSettings getCurrentAudioSettings() throws PropertyNotSupported;

    /**
     * Get the minimum dB value that can be returned from the left or right audio
     * channel.
     *
     * @return minimum decibel value.
     * @throws PropertyNotSupported if the platform does not support this API.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_AUDIO_READ_LOW)
     */
    public double getMindBValue() throws PropertyNotSupported;

    /**
     * Get the maximum dB value that can be returned from the left or right audio
     * channel.
     *
     * @return maximum decibel value.
     * @throws PropertyNotSupported if the platform does not support this API.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_AUDIO_READ_LOW)
     */
    public double getMaxdBValue() throws PropertyNotSupported;

    /**
     * Get the actual decibel value applied on the audio signal played on left audio channel.
     * This is the dB applied by the platform on the actual audio signal from the source, based on
     * user selected Volume level, Balance level and source gain matching value per the
     * selected audio source by user.
     *
     * @return decibel value applied on the audio signal played on left audio channel.
     * @throws PropertyNotSupported if the platform does not support this API.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_AUDIO_READ_LOW)
     */
    public double getLeftAudioChanneldBLevel() throws PropertyNotSupported;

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
    RadioDataSystem getCurrentRadioDataStation() throws PropertyNotSupported;

    /**
     * Get the actual decibel value applied on the audio signal played on right audio channel.
     * This is the dB applied by the platform on the actual audio signal from the source, based on
     * user selected Volume level, Balance level and source gain matching value per
     * the selected audio source by user.
     *
     * @return decibel value applied on the audio signal played on right audio channel.
     * @throws PropertyNotSupported if the platform does not support this API.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_AUDIO_READ_LOW)
     */
    public double getRightAudioChanneldBLevel() throws PropertyNotSupported;

    /**
     * Releases the native Visualizer resources. It is a good practice to release the
     * visualization engine when not in use.
     *
     * Note - the IAudioManager implementation will contain an instance of the visualizer. Release
     * will
     * only release resources for the visualizer that is associated with the IAudioManager
     * implementation.
     * This will allow multiple apps to use this interface and each app can use an instance of the
     * visualizer.
     *
     * @throws PropertyNotSupported if the platform does not support this API.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_AUDIO_READ_LOW)
     */
    public void release() throws PropertyNotSupported;

    /**
     * Enable or disable the visualization engine.
     *
     * @param enabled requested enable state
     * @return {@link #SUCCESS} in case of success,
     *         {@link #ERROR_INVALID_OPERATION} or {@link #ERROR_DEAD_OBJECT} in case of failure.
     * @throws PropertyNotSupported if the platform does not support this API.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_AUDIO_WRITE_LOW)
     */
    public int setEnabled(boolean enabled) throws PropertyNotSupported;

    /**
     * Get current activation state of the visualizer.
     *
     * @return true if the visualizer is active, false otherwise
     * @throws PropertyNotSupported if the platform does not support this API.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_AUDIO_READ_LOW)
     */
    public boolean getEnabled() throws PropertyNotSupported;

    /**
     * Returns the capture size range.
     *
     * @return the minimum capture size is returned in first array element and the maximum in second
     *         array element.
     * @throws PropertyNotSupported if the platform does not support this API.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_AUDIO_READ_LOW)
     */
    public int[] getCaptureSizeRange() throws PropertyNotSupported;

    /**
     * Returns the maximum capture rate for the callback capture method. This is the maximum value
     * for the rate parameter of the
     * {@link #setDataCaptureListener(OnDataCaptureListener, int, boolean, boolean)} method.
     *
     * @return the maximum capture rate expressed in milliHertz
     * @throws PropertyNotSupported if the platform does not support this API.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_AUDIO_READ_LOW)
     */
    public int getMaxCaptureRate() throws PropertyNotSupported;

    /**
     * Sets the capture size, i.e. the number of bytes returned by {@link #getWaveForm(byte[])} and
     * {@link #getFft(byte[])} methods. The capture size must be a power of 2 in the range returned
     * by {@link #getCaptureSizeRange()}.
     * This method must not be called when the Visualizer is enabled.
     *
     * @param size requested capture size
     * @return {@link #SUCCESS} in case of success,
     *         {@link #ERROR_BAD_VALUE} in case of failure.
     * @throws IllegalStateException signals that a method has been invoked at an illegal or
     *         inappropriate time.
     *         The Visualizer must be enabled by calling the setEnabled(boolean)
     * @throws PropertyNotSupported if the platform does not support this API.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_AUDIO_WRITE_LOW)
     */
    public int setCaptureSize(int size) throws IllegalStateException, PropertyNotSupported;

    /**
     * Returns current capture size.
     *
     * @return the capture size in bytes.
     * @throws PropertyNotSupported if the platform does not support this API.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_AUDIO_READ_LOW)
     */
    public int getCaptureSize() throws PropertyNotSupported;

    /**
     * Returns the sampling rate of the captured audio.
     *
     * @return the sampling rate in milliHertz.
     * @throws PropertyNotSupported if the platform does not support this API.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_AUDIO_READ_LOW)
     */
    public int getSamplingRate() throws PropertyNotSupported;

    /**
     * Gets the connected audio sources.
     *
     * Gets the current connected audio source list. Eg: USB2 is not Present and BT is disconnected
     * then the returned audio sources will be will be BT, FM, AM, SXM, AUX, USB1, IPOD.
     *
     * @return array of available audio source names (VALUE_AUDIOSOURCE).
     * @throws PropertyNotSupported if the platform does not support this API.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_AUDIO_READ_LOW)
     */
    public String[] getConnectedAudioSources() throws PropertyNotSupported;

    /**
     * Get the current connected (playing) audio source.
     *
     * @return the current audio source name (VALUE_AUDIOSOURCE).
     * @throws PropertyNotSupported if the platform does not support this API.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_AUDIO_READ_LOW)
     */
    public String getCurrentConnectedAudioSource() throws PropertyNotSupported;

    /**
     * Set the connected audio source.
     *
     * @param audioSourceName to set.
     * @throws IllegalArgumentException when the audioSourceName is not a connected audio source
     *         name.
     * @throws PropertyNotSupported if the platform does not support this API.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_AUDIO_WRITE_LOW)
     */
    public void setConnectedAudioSource(String audioSourceName) throws IllegalArgumentException, PropertyNotSupported;

    /**
     * Register for audio change callbacks.
     *
     * @param callBack implementation.
     * @return boolean value to determine success. True for success false for failure.
     * @throws PropertyNotSupported if the platform does not support this API.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_AUDIO_READ_LOW)
     */
    public boolean registerAudioCallback(FcaIAudioCallback callBack) throws PropertyNotSupported;

    /**
     * Unregister for audio change callbacks.
     *
     * @param callBack implementation.
     * @return boolean value to determine success. True for success false for failure.
     * @throws PropertyNotSupported if the platform does not support this API.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_AUDIO_READ_LOW)
     */
    public boolean unregisterAudioCallback(FcaIAudioCallback callBack) throws PropertyNotSupported;

    /**
     * Registers a FCAIDataCaptureCallback interface and specifies the rate at which the capture
     * should be updated.
     *
     * Before capturing data, the Visualizer must be enabled by calling the setEnabled(boolean).
     *
     * @param callback FCAIDataCaptureCallback registered
     * @param rate in milliHertz at which the capture should be updated
     *        the onFftDataCaptureChange(byte[], int) method will be called on the
     *        FCAIDataCaptureCallback interface.
     * @return boolean value to determine success. True for success false for failure.
     * @throws PropertyNotSupported if the platform does not support this API.
     * @throws IllegalArgumentException for an invalid rate.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_AUDIO_READ_LOW)
     */
    public boolean registerDataCaptureCallback(FCAIDataCaptureCallback callBack, int rate)
            throws IllegalArgumentException, PropertyNotSupported;

    /**
     * Unregister FCAIDataCaptureCallback.
     *
     * @param callBack implementation.
     * @return boolean value to determine success. True for success false for failure.
     * @throws PropertyNotSupported if the platform does not support this API.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_AUDIO_READ_LOW)
     */
    public boolean unregisterDataCaptureCallback(FCAIDataCaptureCallback callBack) throws PropertyNotSupported;

    /**
     * Audio callbacks.
     */
    public interface FcaIAudioCallback
    {

        /**
         * Update the actual decibel value applied on the audio signal played on right audio
         * channel.
         * This is the dB applied by the platform on the actual audio signal from the source, based
         * on
         * user selected Volume level, Balance level and source gain matching value per the selected
         * audio source by user.
         *
         * @param db level applied on the audio signal played on right audio channel.
         */
        public void onRightAudioChanneldBLevelChange(double dbLevel);

        /**
         * Update the actual decibel value applied on the audio signal played on left audio channel.
         * This is the dB level applied by the platform on the actual audio signal from the source,
         * based on
         * user selected Volume level, Balance level and source gain matching value per the selected
         * audio source by user.
         *
         * @param db level applied on the audio signal played on left audio channel.
         */
        public void onLeftAudioChanneldBlevelChange(double dbLevel);

        /**
         * Audio source change callback.
         *
         * @param currentAudioSourceName reflects the name of the audio source changed to.
         */
        public void onAudioSourceChange(String currentAudioSourceName);

        /**
         * Notification that a connected audio source was disconnected so an app can
         * remove the disconnected device from user selection.
         *
         * @param disconnected audio sources
         */
        public void onConnectedAudioSourcesChanged(String[] disconnectedAudioSources);

        /**
         * Audio Playback status change
         *
         * @param AudioPlaybackInfo for current audio source.
         */
        public void onAudioPlaybackStatusChange(AudioPlaybackInfo audioPlaybackInfo);

        /**
         * Audio Settings change.
         *
         * An audio settings change is only sent if all of the settings in AudioSettings
         * have not changed in 2 seconds.
         *
         * @param AudioSettings currently set.
         */
        public void onAudioSettingsChange(AudioSettings audioSettings);

        /**
         * Radio station change
         *
         * @param rds a RadioDataSystem object
         */
        public void onRadioDataStationChange(RadioDataSystem rds);
    }

    /**
     * Data Capture Callback is an FFT Callback.
     *
     * Separated from Audio Callbacks so entities interested only in source changes do not need to
     * set up FFT parameters.
     */
    public interface FCAIDataCaptureCallback
    {

        /**
         * Method called when a new frequency capture is available.
         *
         * The capture provided with byte[] fft is an 8-bit magnitude FFT, the frequency range
         * covered being 0 (DC) to half of the sampling rate . The capture returns the real and
         * imaginary parts of a number of frequency points equal to half of the capture size plus
         * one.
         * Note: only the real part is returned for the first point (DC) and the last point
         * (sampling frequency / 2).
         *
         * Data in the fft buffer is valid only within the scope of the callback.
         * Applications which needs access to the fft data after returning from the callback
         * should make a copy of the data instead of holding a reference.
         *
         * This call back returns changes to the visualizer associated with this IAudioManager.
         *
         * @param fft array of bytes containing the frequency representation.
         * @param samplingRate sampling rate of the audio visualized.
         */
        public void onFftDataCaptureChange(byte[] fft, int samplingRate);
    }

    public interface AudioPlaybackInfo {

        /**
         * Get Audio Playback state
         *
         * @return the Audio Playback state.
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         */
        public AudioPlaybackState getAudioPlaybackStatus() throws PropertyNotSupported;

        /**
         * Get audio Metadata in JSON format. JSON object keys are
         * artist, album, track_title, genre, year
         * and values are all String
         *
         * <pre>
         * <code>
         *{
         *    "artist" : { "type" : "string" },
         *    "album" : { "type" : "string" },
         *    "track_title" : { "type" : "string" },
         *    "genre" : { "type" : "string" },
         *    "year" : { "type" : "string" }
         *}
         * </code>
         * </pre>
         *
         * @return a String representing audio metadata in JSON format
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         */
        public String getAudioMetadata() throws PropertyNotSupported;
    }

    public interface AudioSettings {

        /**
         * Get High Frequency equalization (treble) settings. An integer with value in range [-9,+9].
         *
         * @return the High Frequency equalization settings
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         */
        public int getHighFreqEQSettings() throws PropertyNotSupported;

        /**
         * Get Mid Frequency equalization settings. An integer with value in range [-9,+9].
         *
         * @return the Mid Frequency equalization settings
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         */
        public int getMidFreqEQSettings() throws PropertyNotSupported;

        /**
         * Get Low Frequency equalization settings. An integer with value in range [-9,+9].
         *
         * @return the Low Frequency equalization settings
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         */
        public int getLowFreqEQSettings() throws PropertyNotSupported;

        /**
         * Get balance settings. Positive int = right, Negative int = left
         *
         * @return the balance settings
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         */
        public int getBalanceSettings() throws PropertyNotSupported;

        /**
         * Get fader settings. Positive int = front, Negative int = rear
         *
         * @return the fader settings
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         */
        public int getFaderSettings() throws PropertyNotSupported;
    }

    public interface RadioDataSystem {

        /**
         * Get radio ID. Radio station's identification such as the call sign
         * (unique designation for a transmitter station) or its brand name
         *
         * @return String radioID
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         */
        public String getRadioID() throws PropertyNotSupported;

        /**
         * Get program ID.
         *
         * @return String programID
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         */
        public String getProgramID() throws PropertyNotSupported;

        /**
         * Get the request time (Unix Epoch time in ms)
         *
         * @return long RequestTime
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         */
        public long getRequestTime() throws PropertyNotSupported;

        /**
         * Get the timezone ID (as a String) retrieved with TimeZone.getID() (such as "PST", "CTT",
         * "AST")
         *
         * @return String timeZone
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         */
        public String getTimezone() throws PropertyNotSupported;

        /**
         * Get the GPS location latitude
         *
         * @return double GPS Latitude
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         */
        public double getGPSLatitude() throws PropertyNotSupported;

        /**
         * Get the GPS location longitude
         *
         * @return double GPS longitude
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         */
        public double getGPSLongitude() throws PropertyNotSupported;

        /**
         * Get audio Metadata in JSON format. JSON object keys are
         * artist, album, track_title, genre, year
         * and values are all String
         *
         *<pre>
         *<code>
         *{
         *    "artist" : { "type" : "string" },
         *    "album" : { "type" : "string" },
         *    "track_title" : { "type" : "string" },
         *    "genre" : { "type" : "string" },
         *    "year" : { "type" : "string" }
         *}
         *</code>
         *</pre>
         *
         * @return a String representing audio metadata in JSON format
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         */
        public String getAudioMetadata() throws PropertyNotSupported;
    }
}
