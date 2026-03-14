package com.fca.uconnect.managers;

import com.fca.uconnect.PropertyNotSupported;

import android.view.MotionEvent;

/**
 * IRSEManager is an interface to HU behavior that relates to Rear Seat Entertainment.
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
 *          <td style="text - align: left; ">2019-05-23
 *          </td>
 *          <td style="text - align: left; ">2.1
 *          </td>
 *          <td style="text - align: left; ">DCR 16346-16347
 *          </td>
 *          <td style="text - align: left; ">MY22 - added to support RSE.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2020-07-21
 *          </td>
 *          <td style="text - align: left; ">2.2
 *          </td>
 *          <td style="text - align: left; ">DCR 16562-16563
 *          </td>
 *          <td style="text - align: left; ">MY22, added navigation and passenger display
 *          settings retrieval.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2020-12-09
 *          </td>
 *          <td style="text - align: left; ">2.3
 *          </td>
 *          <td style="text - align: left; ">DCR 17648-17649
 *          </td>
 *          <td style="text - align: left; ">MY22, version number updated as part of the package release.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2021-02-07
 *          </td>
 *          <td style="text - align: left; ">2.4
 *          </td>
 *          <td style="text - align: left; ">DCR 17816-17941
 *          </td>
 *          <td style="text - align: left; ">MY22, version number updated as part of the package release.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2021-02-07
 *          </td>
 *          <td style="text - align: left; ">2.5
 *          </td>
 *          <td style="text - align: left; ">DCR 18410
 *          </td>
 *          <td style="text - align: left; ">MY22, added API for interface to receive touch coordinates from VRM and
 *          interface to start/stop the navigation map video streaming.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2021-05-07
 *          </td>
 *          <td style="text - align: left; ">2.6
 *          </td>
 *          <td style="text - align: left; ">DCR DCR18819-18820
 *          </td>
 *          <td style="text - align: left; ">MY22, added API to support TTS based on requirement in
 *          CFTS019.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2021-05-13
 *          </td>
 *          <td style="text - align: left; ">3.0
 *          </td>
 *          <td style="text - align: left; ">DCR 18784
 *          </td>
 *          <td style="text - align: left; ">MY23, version number updated as part of the package release.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2021-07-02
 *          </td>
 *          <td style="text - align: left; ">3.1
 *          </td>
 *          <td style="text - align: left; ">DCR 18820
 *          </td>
 *          <td style="text - align: left; ">MY23, includes changes from 2.6 DCR 18819-18820 and 
 *          2.7 DCR 18872. Version number updated as part of the package release.
 *          </td>
 *      </tr>
 *      <tr>
 *             <td style="text - align: left; ">2021-10-25
 *             </td>
 *             <td style="text - align: left; ">3.2
 *             </td>
 *             <td style="text - align: left; ">DCR 19975
 *             </td>
 *             <td style="text - align: left; ">MY23, version number updated as part of the package
 *              release.
 *            </td>
 *      </tr>
 *</table>
 *
 */
public interface IRSEManager extends IFcaBaseInterface {
    
    /**
     * This interface version.
     */
    public static final String version = "3.2";
    
    public static final int AUDIO_STATUS_NOT_ACTIVE = 1;
    public static final int AUDIO_STATUS_SCREEN_ONE_AUDIO_ACTIVE = 2;
    public static final int AUDIO_STATUS_SCREEN_TWO_AUDIO_ACTIVE = 3;
    
    public static final int AUDIO_LISTEN_IN_SCREEN_ONE = 1;
    public static final int AUDIO_LISTEN_IN_SCREEN_TWO = 2;
    
    /**
     * State of a Rear Seat Navigation.
     */
    public static final int REAR_SEAT_NAV_STATUS_FAILED = -1;
    public static final int REAR_SEAT_NAV_STATUS_STARTED = 1;
    public static final int REAR_SEAT_NAV_STATUS_PAUSED = 2;
    public static final int REAR_SEAT_NAV_STATUS_STOPPED = 3;
    /**
     * If the IRSEManager has not connected to the service yet,
     * call any of the rear seat API will get this error and caller can try it later.
     */
    public static final int REAR_SEAT_NAV_STATUS_RETRY_LATE = 4;
    
    /**
     * Activate Listen In for the requested RSE screen over cabin audio.
     * 
     * @return true if the activation is successful and false otherwise.
     * @throws PropertyNotSupported if the platform does not support this API.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_RSE_WRITE_HIGH)
     */
    boolean activateListenIn(int audioListenInScreenNumber) throws PropertyNotSupported;
    
    /**
     * Activate Listen In for the requested RSE screen over the FPDM 
     * (Front Passenger Display Module) headset.
     * 
     * @return true if the activation is successful and false otherwise.
     * @throws PropertyNotSupported if the platform does not support this API.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_RSE_WRITE_HIGH)
     */
    boolean activateFPDMListenIn(int audioListenInScreenNumber) throws PropertyNotSupported;
    
    /**
     * Deactivate the cabin audio Listen In for currently active Listen In screen.
     * 
     * @return true if the deactivation is successful and false otherwise.
     * @throws PropertyNotSupported if the platform does not support this API.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_RSE_WRITE_HIGH)
     */
    boolean deactivateListenIn() throws PropertyNotSupported;

    /**
     * Deactivate the FPDM (Front Passenger Display Module) headset audio Listen In for currently 
     * active Listen In screen.
     * 
     * @return true if the deactivation is successful and false otherwise.
     * @throws PropertyNotSupported if the platform does not support this API.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_RSE_WRITE_HIGH)
     */
    boolean deactivateFPDMListenIn() throws PropertyNotSupported;
     
    /**
     * Get the cabin audio status for RSE.
     * 
     * @return AUDIO_STATUS
     * @throws PropertyNotSupported if the platform does not support this API.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_RSE_READ_LOW)
     */
    int getCabinAudioStatus() throws PropertyNotSupported;
    
    /**
     * Get the FPDM headset audio status for RSE.
     * 
     * @return AUDIO_STATUS
     * @throws PropertyNotSupported if the platform does not support this API.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_RSE_READ_LOW)
     */
    int getFPDMAudioStatus() throws PropertyNotSupported;
    
    /**
     * Get the video read back button setting.
     * 
     * @return true if the video read back button is on false if it is off.
     * @throws PPropertyNotSupported if the platform does not support this API.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_RSE_READ_LOW)
     */
    boolean getVideoReadbackButtonStatus() throws PropertyNotSupported;
    
    /**
     * Get the Rear Seat Screen Permissions -> Navigation [ON/OFF] setting.
     * 
     * @return true if the Rear Seat Navigation is on, false if it is off.
     * @throws PropertyNotSupported
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_RSE_READ_LOW)
     */
    boolean getRearSeatNavigation() throws PropertyNotSupported;
    
    /**
     * Get the rear seat navigation status for the requested RSE screen.
     * This method must be called only when the rear seat Navigation is on.
     *
     * @param rseScreenNumber requested screen number.
     * @return REAR_SEAT_NAV_STATUS
     * @throws PropertyNotSupported if the platform does not support this API.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_RSE_READ_LOW)
     */
    int getRearSeatNavigationStatus(int rseScreenNumber) throws PropertyNotSupported;
    
    /**
     * Gets the Passenger Screen Permissions -> Uconnect Theater [ON/OFF] setting.
     * 
     * @return true if the Uconnect Theater on Passenger Screen is on, false if it is off.
     * @throws PropertyNotSupported
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_RSE_READ_LOW)
     */
    boolean getPassengerScreenUconnectTheater() throws PropertyNotSupported;
    
    /**
     * Get Front Passenger Display Listen In status.
     * 
     * @return true if the front passenger display Listen In has been activated and
     * false if it has been deactivated.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_RSE_READ_LOW)
     */
    abstract public boolean getFPDListenInStatus() throws PropertyNotSupported;
    
    /**
     * Start sending rear seat navigation data for the requested RSE screen over Ethernet AVB.
     * This method must be called only when the rear seat Navigation is on or navigation is in paused state.
     *
     * @param rseScreenNumber requested screen number.
     * @throws PropertyNotSupported if the platform does not support this API.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_RSE_WRITE_HIGH)
     */
    void startRearSeatNavigation(int rseScreenNumber) throws PropertyNotSupported;

    /**
     * Pause sending rear seat navigation data for the requested RSE screen over Ethernet AVB.
     * This method must be called only when rear seat navigation is in started state.
     *
     * @param rseScreenNumber requested screen number.
     * @throws IllegalStateException signals that a method has been invoked at an illegal or inappropriate time.
     * @throws PropertyNotSupported  if the platform does not support this API.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_RSE_WRITE_HIGH)
     */
    void pauseRearSeatNavigation(int rseScreenNumber) throws PropertyNotSupported, IllegalStateException;

    /**
     * Stop sending rear seat navigation data for the requested RSE screen over Ethernet AVB.
     * This method must be called only when reat seat navigation is in started or in paused state.
     *
     * @param rseScreenNumber requested screen number.
     * @throws IllegalStateException signals that a method has been invoked at an illegal or inappropriate time.
     * @throws PropertyNotSupported  if the platform does not support this API.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_RSE_WRITE_HIGH)
     */
    void stopRearSeatNavigation(int rseScreenNumber) throws PropertyNotSupported, IllegalStateException;
    
    /**
     * Play read back text
     * 
     * If accessibility responses are turned off in customer settings, no accessibility response audio shall 
     * issue from the HU.
     * Read back text shall be played back at volume step 15 or current entertainment volume step which
     * ever is greater.
     * Playing the read back text shall not be subject to muting that affects entertainment audio (e.g. mute).
     * 
     * @return 0 if read back success or otherwise error code
     * @throws PropertyNotSupported if the platform does not support this API.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_RSE_READ_LOW)
     */
    int playReadbackText(String text) throws PropertyNotSupported;
    
    /**
     * Process touch events for the requested RSE screen rear seat navigation.
     * This method must be called only when rear seat navigation is in started state.
     *
     * @param event motionEvent for touch co-ordinates.
     * @param rseScreenNumber requested screen number.
     * @throws IllegalStateException signals that a method has been invoked at an illegal or inappropriate time.
     * @throws PropertyNotSupported  if the platform does not support this API.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_RSE_WRITE_HIGH)
     */
    void processRearSeatNavigationTouchEvents(MotionEvent event, int rseScreenNumber) throws PropertyNotSupported,
            IllegalStateException;

    /**
     * Register a listener to CabinAudioStatus changes.
     * 
     * @param listener for the CabinAudioStatus.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_RSE_READ_LOW)
     */
    abstract public boolean registerCabinAudioStatusChange(final FcaCabinAudioStatusChange fcaCabinAudioStatusChange)
            throws PropertyNotSupported;
    
    /**
     * Remove a listener to CabinAudioStatus changes.
     * 
     * @param listener for the CabinAudioStatus.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_RSE_READ_LOW)
     */
    abstract public boolean unregisterCabinAudioStatusChange(final FcaCabinAudioStatusChange fcaCabinAudioStatusChange)
            throws PropertyNotSupported;
 
    /**
     * Register a listener to FPDMAudioStatus changes.
     * 
     * @param listener for the FPDMAudioStatus.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_RSE_READ_LOW)
     */
    abstract public boolean registerFPDMAudioStatusChange(final FcaFPDMAudioStatusChange fcaFPDMAudioStatusChange)
            throws PropertyNotSupported;
    
    /**
     * Remove a listener to FPDMAudioStatus changes.
     * 
     * @param listener for the FPDMAudioStatus.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_RSE_READ_LOW)
     */
    abstract public boolean unregisterFPDMAudioStatusChange(final FcaFPDMAudioStatusChange fcaFPDMAudioStatusChange)
            throws PropertyNotSupported;
    
    /**
     * Register a listener for RSE settings changes.
     * 
     * @param listener for the FcaRSESettingsChange.
     * @return true for success false otherwise.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_RSE_READ_LOW)
     */
    abstract public boolean registerRSESettingsChange(final FcaRSESettingsChange fcaRSESettingsChange)
            throws PropertyNotSupported;
    
    /**
     * Remove a listener for the RSE settings changes.
     * 
     * @param listener for the FcaRSESettingsChange.
     * @return true for success false otherwise.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_RSE_READ_LOW)
     */
    abstract public boolean unregisterRSESettingsChange(final FcaRSESettingsChange fcaRSESettingsChange)
            throws PropertyNotSupported;
    
    /**
     * Register a listener for the front passenger display Listen In changes.
     * 
     * @param listener for the FPDListenInChange.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_RSE_READ_LOW)
     */
    abstract public boolean registerFPDListenInChange(final FcaFPDListenInChange fcaFPDListenInChange)
            throws PropertyNotSupported;
 
    /**
     * Remove a listener for the front passenger display Listen In changes.
     * 
     * @param listener for the FPDListenInChange.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_RSE_READ_LOW)
     */
    abstract public boolean unregisterFPDListenInChange(final FcaFPDListenInChange fcaFPDListenInChange)
            throws PropertyNotSupported;
 
    /**
     * Register a listener to rear seat navigation Status changes for the requested RSE screen.
     * This method must be called only when the rear seat Navigation is on.
     *
     * @param listener        for the rear seat navigation Status.
     * @param rseScreenNumber requested screen number.
     * @return true for success and false otherwise.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_RSE_READ_LOW)
     */
    abstract public boolean registerRearSeatNavigationStatusChange(final FcaRearSeatNavigationStatusChange fcaRearSeatNavigationStatusChange,
                                                                   int rseScreenNumber)
            throws PropertyNotSupported;

    /**
     * Remove a listener to rear seat navigation status changes for the requested RSE screen.
     * This method must be called only when the rear seat Navigation is on.
     *
     * @param listener        for the rear seat navigation Status.
     * @param rseScreenNumber requested screen number.
     * @return true for success and false otherwise.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_RSE_READ_LOW)
     */
    abstract public boolean unregisterRearSeatNavigationStatusChange(final FcaRearSeatNavigationStatusChange fcaRearSeatNavigationStatusChange,
                                                                     int rseScreenNumber)
            throws PropertyNotSupported;
    
    /**
     * Call Back definition for cabin audio status changes.
     */
    public interface FcaCabinAudioStatusChange {
        
        /**
         * Notification that the cabin audio status for RSE has changed.
         * 
         * @param audioStatus, cabin audio status for the RSE.
         */
        abstract public void onCabinAudioStatusChanged(final int audioStatus);
    }  
    
    /**
     * Call Back definition for FPDM audio status changes.
     */
    public interface FcaFPDMAudioStatusChange {
        
        /**
         * Notification that the FPDM headset audio status for RSE has changed.
         * 
         * @param audioStatus, FPDM audio status for the RSE.
         */
        abstract public void onFPDMAudioStatusChanged(final int audioStatus);
    }  
    
    /**
     * Call Back definition for Front Passenger Display Listen In changes.
     * 
     * This interface is intended for the HU Listen In to the FPDM and not the 
     * FPDM audio status.
     */
    public interface FcaFPDListenInChange {
        
        /**
         * Notification that the Front Passenger Display Listen In has changed.
         * 
         * @param activated, true if the front passenger display Listen In has been activated and
         * false if it has been deactivated.
         */
        abstract public void onFPDListenInChanged(final boolean activated);
    }   
    
    /**
     * Call Back definition for the RSE setting changes.
     */
    public interface FcaRSESettingsChange {
        
        /**
         * Notification that the video read back button setting has changed.
         * 
         * @param videoReadbackOn, true if the video read back Button is on, and
         * false if it is off or greyed out.
         */
        abstract public void onVideoReadbackButtonChanged(final boolean videoReadbackOn);
        
        /**
         * Notification that the Rear Seat Screen Permissions -> Navigation [ON/OFF] setting has changed.
         * 
         * @param rearSeatNavigationOn, true if the rear seat navigation setting is on, and
         * false if it is off or greyed out.
         */
        abstract public void onRearSeatNavigationChanged(final boolean rearSeatNavigationOn);
        
        /**
         * Notification that the Passenger Screen Permissions -> Uconnect Theater [ON/OFF] setting has changed.
         * 
         * @param passengerScreenUconnectTheaterOn, true if the passenger screen Uconnect theater setting is on, and
         * false if it is off or greyed out.
         */
        abstract public void onPassengerScreenUconnectTheaterChanged(final boolean passengerScreenUconnectTheaterOn);
    }
    
    /**
     * Call Back definition for Rear Seat Navigation status changes.
     */
    public interface FcaRearSeatNavigationStatusChange {

        /**
         * Notification that the rear seat navigation status has changed.
         *
         * @param rearSeatNavStatus, REAR_SEAT_NAV_STATUS.
         */
        abstract public void onRearSeatNavigationStatusChanged(final int rearSeatNavStatus);
    }
    
}
