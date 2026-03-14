/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// IFcaRseService.aidl
package com.mitsubishielectric.ahu.appservice.fcarseserviceinterface;

import android.os.Binder;
import android.os.RemoteException;
import android.view.MotionEvent;

import com.mitsubishielectric.ahu.appservice.fcarseserviceinterface.IFcaCabinAudioStatusChange;
import com.mitsubishielectric.ahu.appservice.fcarseserviceinterface.IFcaFPDListenInChange;
import com.mitsubishielectric.ahu.appservice.fcarseserviceinterface.IFcaFPDMAudioStatusChange;
import com.mitsubishielectric.ahu.appservice.fcarseserviceinterface.IFcaRSESettingsChange;
import com.mitsubishielectric.ahu.appservice.fcarseserviceinterface.IFcaRearSeatNavigationStatusChange;

public interface IFcaRseService {

    /**
     * Activate Listen In for the requested RSE screen over cabin audio.
     *
     * @return true if the activation is successful and false otherwise.
     * @throws PropertyNotSupported if the platform does not support this API.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_RSE_WRITE_HIGH)
     */
    boolean activateListenIn(int audioListenInScreenNumber) throws RemoteException;

    /**
     * Activate Listen In for the requested RSE screen over the FPDM
     * (Front Passenger Display Module) headset.
     *
     * @return true if the activation is successful and false otherwise.
     * @throws PropertyNotSupported if the platform does not support this API.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_RSE_WRITE_HIGH)
     */
    boolean activateFPDMListenIn(int audioListenInScreenNumber) throws RemoteException;

    /**
     * Deactivate the cabin audio Listen In for currently active Listen In screen.
     *
     * @return true if the deactivation is successful and false otherwise.
     * @throws PropertyNotSupported if the platform does not support this API.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_RSE_WRITE_HIGH)
     */
    boolean deactivateListenIn() throws RemoteException;

    /**
     * Deactivate the FPDM (Front Passenger Display Module) headset audio Listen In for currently
     * active Listen In screen.
     *
     * @return true if the deactivation is successful and false otherwise.
     * @throws PropertyNotSupported if the platform does not support this API.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_RSE_WRITE_HIGH)
     */
    boolean deactivateFPDMListenIn() throws RemoteException;

    /**
     * Get the cabin audio status for RSE.
     *
     * @return AUDIO_STATUS
     * @throws PropertyNotSupported if the platform does not support this API.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_RSE_READ_LOW)
     */
    int getCabinAudioStatus() throws RemoteException;

    /**
     * Get the FPDM headset audio status for RSE.
     *
     * @return AUDIO_STATUS
     * @throws PropertyNotSupported if the platform does not support this API.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_RSE_READ_LOW)
     */
    int getFPDMAudioStatus() throws RemoteException;

    /**
     * Get the video read back button setting.
     *
     * @return true if the video read back button is on false if it is off.
     * @throws PPropertyNotSupported if the platform does not support this API.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_RSE_READ_LOW)
     */
    boolean getVideoReadbackButtonStatus() throws RemoteException;

    /**
     * Get the Rear Seat Screen Permissions -> Navigation [ON/OFF] setting.
     *
     * @return true if the Rear Seat Navigation is on, false if it is off.
     * @throws PropertyNotSupported
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_RSE_READ_LOW)
     */
    boolean getRearSeatNavigation() throws RemoteException;

    /**
     * Get the rear seat navigation status for the requested RSE screen.
     * This method must be called only when the rear seat Navigation is on.
     *
     * @param rseScreenNumber requested screen number.
     * @return REAR_SEAT_NAV_STATUS
     * @throws PropertyNotSupported if the platform does not support this API.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_RSE_READ_LOW)
     */
    int getRearSeatNavigationStatus(int rseScreenNumber) throws RemoteException;

    /**
     * Gets the Passenger Screen Permissions -> Uconnect Theater [ON/OFF] setting.
     *
     * @return true if the Uconnect Theater on Passenger Screen is on, false if it is off.
     * @throws PropertyNotSupported
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_RSE_READ_LOW)
     */
    boolean getPassengerScreenUconnectTheater() throws RemoteException;

    /**
     * Get Front Passenger Display Listen In status.
     *
     * @return true if the front passenger display Listen In has been activated and
     * false if it has been deactivated.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_RSE_READ_LOW)
     */
    boolean getFPDListenInStatus() throws RemoteException;

    /**
     * Start sending rear seat navigation data for the requested RSE screen over Ethernet AVB.
     * This method must be called only when the rear seat Navigation is on or navigation is in paused state.
     *
     * @param rseScreenNumber requested screen number.
     * @throws PropertyNotSupported if the platform does not support this API.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_RSE_WRITE_HIGH)
     */
    void startRearSeatNavigation(int rseScreenNumber) throws RemoteException;

    /**
     * Pause sending rear seat navigation data for the requested RSE screen over Ethernet AVB.
     * This method must be called only when rear seat navigation is in started state.
     *
     * @param rseScreenNumber requested screen number.
     * @throws IllegalStateException signals that a method has been invoked at an illegal or inappropriate time.
     * @throws PropertyNotSupported  if the platform does not support this API.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_RSE_WRITE_HIGH)
     */
    void pauseRearSeatNavigation(int rseScreenNumber) throws RemoteException;

    /**
     * Stop sending rear seat navigation data for the requested RSE screen over Ethernet AVB.
     * This method must be called only when reat seat navigation is in started or in paused state.
     *
     * @param rseScreenNumber requested screen number.
     * @throws IllegalStateException signals that a method has been invoked at an illegal or inappropriate time.
     * @throws PropertyNotSupported  if the platform does not support this API.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_RSE_WRITE_HIGH)
     */
    void stopRearSeatNavigation(int rseScreenNumber) throws RemoteException;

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
    int playReadbackText(String text) throws RemoteException;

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
    void processRearSeatNavigationTouchEvents(MotionEvent event, int rseScreenNumber) throws RemoteException;

    /**
     * Register a listener to CabinAudioStatus changes.
     *
     * @param listener for the CabinAudioStatus.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_RSE_READ_LOW)
     */
    boolean registerCabinAudioStatusChange(IFcaCabinAudioStatusChange fcaCabinAudioStatusChange) throws RemoteException;

    /**
     * Remove a listener to CabinAudioStatus changes.
     *
     * @param listener for the CabinAudioStatus.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_RSE_READ_LOW)
     */
    boolean unregisterCabinAudioStatusChange(IFcaCabinAudioStatusChange fcaCabinAudioStatusChange) throws RemoteException;

    /**
     * Register a listener to FPDMAudioStatus changes.
     *
     * @param listener for the FPDMAudioStatus.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_RSE_READ_LOW)
     */
    boolean registerFPDMAudioStatusChange(IFcaFPDMAudioStatusChange fcaFPDMAudioStatusChange) throws RemoteException;

    /**
     * Remove a listener to FPDMAudioStatus changes.
     *
     * @param listener for the FPDMAudioStatus.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_RSE_READ_LOW)
     */
    boolean unregisterFPDMAudioStatusChange(IFcaFPDMAudioStatusChange fcaFPDMAudioStatusChange) throws RemoteException;

    /**
     * Register a listener for RSE settings changes.
     *
     * @param listener for the FcaRSESettingsChange.
     * @return true for success false otherwise.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_RSE_READ_LOW)
     */
    boolean registerRSESettingsChange(IFcaRSESettingsChange fcaRSESettingsChange) throws RemoteException;

    /**
     * Remove a listener for the RSE settings changes.
     *
     * @param listener for the FcaRSESettingsChange.
     * @return true for success false otherwise.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_RSE_READ_LOW)
     */
    boolean unregisterRSESettingsChange(IFcaRSESettingsChange fcaRSESettingsChange) throws RemoteException;

    /**
     * Register a listener for the front passenger display Listen In changes.
     *
     * @param listener for the FPDListenInChange.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_RSE_READ_LOW)
     */
    boolean registerFPDListenInChange(IFcaFPDListenInChange fcaFPDListenInChange) throws RemoteException;

    /**
     * Remove a listener for the front passenger display Listen In changes.
     *
     * @param listener for the FPDListenInChange.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_RSE_READ_LOW)
     */
    boolean unregisterFPDListenInChange(IFcaFPDListenInChange fcaFPDListenInChange) throws RemoteException;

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
    boolean registerRearSeatNavigationStatusChange(IFcaRearSeatNavigationStatusChange fcaRearSeatNavigationStatusChange, int rseScreenNumber) throws RemoteException;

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
    boolean unregisterRearSeatNavigationStatusChange(IFcaRearSeatNavigationStatusChange fcaRearSeatNavigationStatusChange, int rseScreenNumber) throws RemoteException;

    public static abstract class Stub extends Binder implements IFcaRseService {

    }
}
