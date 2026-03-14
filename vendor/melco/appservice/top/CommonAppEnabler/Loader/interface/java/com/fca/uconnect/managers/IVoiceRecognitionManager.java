package com.fca.uconnect.managers;

import java.util.HashMap;

import com.fca.uconnect.PropertyNotSupported;

/**
 * IVoiceRecognitionManager is an interface to the radio's voice recognition and designed for collecting
 * data associated with the customers use of VR.
 *
 * @author Fiat Chrysler Automobiles
 *
 * <b>Change Log</b>
 *
 *<table>
 *      <tr>
 *          <th class="colFirst" scope="col">Date</th>
 *          <th class="colFirst" scope="col">Version</th>
 *          <th class="colFirst" scope="col">CR</th>
 *          <th class="colLast" scope="col">Description</th>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2021-07-09
 *          </td>
 *          <td style="text - align: left; ">3.1
 *          </td>
 *          <td style="text - align: left; ">DCR 18820
 *          </td>
 *          <td style="text - align: left; ">MY23, initial version.
 *          </td>
 *      </tr>
 *      <tr>
 *             <td style="text - align: left; ">2021-10-25
 *             </td>
 *             <td style="text - align: left; ">3.2
 *             </td>
 *             <td style="text - align: left; ">DCR 19975
 *             </td>
 *             <td style="text - align: left; ">MY23, clarified WAKE_UP_WORD_GENERIC.
 *            </td>
 *      </tr>
 *</table>
 *
 */
 public interface IVoiceRecognitionManager extends IFcaBaseInterface {

   /**
    * This interface version.
    */
   public static final String version = "3.2";

   /**
    * COMMAND_GENERIC, standard category for any command that is not a wake up word
    * WAKE_UP_WORD_GENERIC, wake up word valid as a default like "Uconnect" or "Maserati Connect".
    * WAKE_UP_WORD_VEHICLE_SPECIFIC, wake up word valid only for specific car lines or vehicles
    * WAKE_UP_WORD_PROFILE_SPECIFIC, wake up word valid only for specific profiles
    * COMMAND_REJECTED, set this category in case the command is rejected/not successful thus is not possible to specify a category
    */
   public static enum Category {
      COMMAND_GENERIC,
      WAKE_UP_WORD_GENERIC,
      WAKE_UP_WORD_VEHICLE_SPECIFIC,
      WAKE_UP_WORD_PROFILE_SPECIFIC,
      COMMAND_REJECTED
   }

   /**
    * STARTED, a VR session is started when the first VR prompt is played.
    * ENDED, a VR session is ended when
    * PROMPTED, is when VR has sent a prompt and is waiting for a response.
    * LISTENING, waiting for a command or response.
    * PROCESSING, response received, utterance being analyzed for a command.
    * CONFIRMING, VR asking for command confirmation.
    * CANCELLED, VR received a cancel command.
    */
   public static enum VRSessionStatus {
      STARTED,
      ENDED,
      PROMPTED,
      LISTENING,
      PROCESSING,
      CONFIRMING,
      CANCELLED
   }

   /**
    * Number of TTS Text Messages Received.
    * A TTS received refers to the system that reads the text of a message received.
    * 
    * @return number of TTS text messages received. 
    * @throws PropertyNotSupported if the platform does not support this API.
    * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VOICE_RECOGNITION_READ_LOW)
    */
   public long getNumTTSMessageReceived() throws PropertyNotSupported;

   /**
    * Number of TTS Text Messages Initiated. A new TTS message is counted when
    * the user starts the request.
    * A TTS Initiated represents user's dictated text.
    * 
    * @return number of TTS Text messages initiated.
    * @throws PropertyNotSupported if the platform does not support this API.
    * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VOICE_RECOGNITION_READ_LOW)
    */
   public long getTTSMessageInitiated() throws PropertyNotSupported;

   /**
    * Return whether there is an ongoing Voice Recognition Session
    * 
    * @return a boolean set to true if a Voice Recognition Session is ongoing
    * @throws PropertyNotSupported if the platform does not support this API.
    * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VOICE_RECOGNITION_READ_LOW)
    */
   boolean getVRStatus() throws PropertyNotSupported;

   /**
    * Get Voice Recognition Status for each external device currently connected.
    * Can be considered an external VR any device capable of start a VR session through
    * soft/hard car button or able to interact with the system through its own VR.
    * (e.g. Android Auto, CarPlay, etc )
    * 
    * @return an HashMap where each entry's key is external device ID and value is a VRSessionStatus enum value
    * @throws PropertyNotSupported if the platform does not support this API.
    * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VOICE_RECOGNITION_READ_LOW)
    */
   HashMap<String,VRSessionStatus> getExtDeviceVRStatus() throws PropertyNotSupported;

   /**
    * Get On-Board voice recognition session status
    * 
    * @return a VRSessionStatus enum value that represents On-Board Voice Recognition Session Status
    * @throws PropertyNotSupported if the platform does not support this API.
    * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VOICE_RECOGNITION_READ_LOW)
    */
   VRSessionStatus getOnBoardVRStatus() throws PropertyNotSupported;

   /**
    * Registers listening for Voice Recognition change callback
    *
    * @param callback
    * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
    * @return boolean value to determine success
    * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VOICE_RECOGNITION_READ_LOW
    */
   boolean registerVoiceRecognitionCallback(FCAIVoiceRecognitionCallback callback) throws PropertyNotSupported;

   /**
    * Unregisters listening for Voice Recognition change callback
    *
    * @param callback
    * @return boolean value to determine success
    * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VOICE_RECOGNITION_READ_LOW
    */
   boolean unregisterVoiceRecognitionCallback(FCAIVoiceRecognitionCallback callback);

   /**
   * Callbacks
   */
   public interface FCAIVoiceRecognitionCallback {

      public void onTTSMessageReceived();
      public void onTTSMessageInitiated();

      /**
       * @param category is an enum representing the category of the command (MEDIA, PHONE, COMFORT_HVAC, NAVIGATION, VEHICLE, OTHER)
       * @param cmd is a string representing requested command
       * @param ts_request is a timestamp (UNIX epoch) of the request
       * @param successful is a boolean set to true if the command has been successfully executed
       * @param ts_completion is a timestamp (UNIX epoch) once command is completed
       * @param passengerRequest is a boolean set to true only if this is a Passenger Voice Command request
       * @param isDialog is a boolean set to true if the entire command is a dialog
       */
      public void onVRCommandUsage(Category category, String cmd, long ts_request, boolean successful, long ts_completion, boolean passengerRequest, boolean isDialog);

      /**
       * @param audio is the binary data associated to the audio file
       * @param ts_request is the timestamp (UNIX epoch) associated to the request
       * @param TTS is the text to speech of the command request
       */
      public void onTTSPlaybackUnrecognized(Byte[] audio, long ts_request, String TTS);

      /**
       * @param category is an enum representing category of command
       * @param cmd is a string representing requested command
       * @param ts is a timestamp (UNIX epoch) for the cancel request
       */
      public void onCancelCommand(Category category, String cmd, long ts);

      /**
       * @param isActive set to true if a voice recognition session is active
       */
      public void onVRStatusChange(boolean isActive);

      /**
       * @param deviceID is a unique identifier for each device
       * @param status represents current status of Voice Recognition based on VRSessionStatus enum values
       */
      public void onExtDeviceVRStatusChange(String deviceID, VRSessionStatus status);

      /**
       * @param status represents current status of voice recognition based on VRSessionStatus enum values
       */
      public void onOnBoardVRStatusChange(VRSessionStatus status);
   }   

 }