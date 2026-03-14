/**
 * @file        RvcAppServiceInterface.java
 * @brief       Rvc app service interface class which will provide basic camera functionality's.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Zubair KK
 */

package com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.stubs;

import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.TAG;

import android.os.RemoteException;
import android.view.Surface;

import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.appservice.normalrvcappservice.NormalRvcAppServiceManager;
import com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.stubs.engineeringmode.EngineeringModeInterface;

import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.ICameraAppOptionsManager;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.ICameraZoomManager;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.IDiagInterface;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.IDisplayViewListenerInterface;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.IDtcListener;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.IFrontCameraManagerAidl;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.IHatchOpenStatusListener;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.IMoreCamsStatusListener;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.IParkAssistanceManager;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.IRvcAppServiceCameraInterface;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.IShiftLeverPositionListener;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.ISvcCameraIconStatusListener;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.ITouchControlInfoListener;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.ITouchManager;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.ITrgLockOutPopupStatusListener;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.engineeringmode.IEngineeringModeInterface;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.normalrvc.IEngineeringMode;

import java.util.HashMap;
import java.util.Map;

/**
 * @brief Rvc app service interface class which will provide basic camera functionality's.
 */
class RvcAppServiceInterface extends IRvcAppServiceCameraInterface.Stub {

    /**
     * Member variable to store {@link NormalRvcAppServiceManager} object.
     */
    private final NormalRvcAppServiceManager mNormalRvcAppServiceManager =
            NormalRvcAppServiceManager.getNormalRvcAppServiceManager();

    /**
     * @brief Api to get camera type.
     * @return int : Camera type
     */
    @Override
    public int getCameraType() {
        return mNormalRvcAppServiceManager.getCameraType();
    }

    /**
     * @brief Api to start camera preview.
     * @param cameraView : Camera View Type
     */
    @Override
    public void startCamera(int cameraView) {
        mNormalRvcAppServiceManager.startCamera(cameraView);
    }

    /**
     * @brief Api to start optional camera preview.
     * @param targetCamera : target camera
     * @param view : view
     * @throws RemoteException : RemoteException
     */
    @Override
    public void startOptionalCamera(int targetCamera, int view)  throws RemoteException {
        new CameraOptionsManager().start(targetCamera, view);
    }

    /**
     * @brief Method to stop camera preview
     */
    @Override
    public void stopCamera() {
        mNormalRvcAppServiceManager.stopCamera();
    }

    /**
     * Method to get Surface for drawing icon and text
     * @return Surface : surface for drawing icon and text
     */
    @Nullable
    @Override
    public Surface getSurface() {
        return mNormalRvcAppServiceManager.getSurface();
    }

    /**
     * @brief Method to get camera status
     * @return int : camera status
     */
    @Override
    public int getCameraStatus() {
        return mNormalRvcAppServiceManager.getCameraStatus();
    }

    /**
     * @brief Method to get video input status
     * @return int : camera video input status
     */
    @Override
    public int getVideoInputStatus() {
        return mNormalRvcAppServiceManager.getVideoInputStatus();
    }

    /**
     * @brief Method to get Hatch open status of vehicle
     * @return boolean :  Hatch open status
     */
    @Override
    public boolean getHatchOpenedStatus() {
        return mNormalRvcAppServiceManager.getHatchOpenedStatus();
    }

    /**
     * @brief Method to getTouch Control status.
     * @return  boolean : boolean value status of touch control
     */
    @Override
    public boolean getTouchControlStatus() {
        return mNormalRvcAppServiceManager.getTouchControlStatus();
    }

    /**
     * @brief Method to get vehicle configuration match status.
     * @return  boolean : vehicle configuration match status.
     */
    @Override
    public boolean getVehicleConfigurationMatch() {
        return mNormalRvcAppServiceManager.getVehicleConfigurationMatch();
    }

    /**
     * @brief Method to get front camera manager.
     * @return IFrontCameraManagerAidl : IFrontCameraManagerAidl object
     */
    @Override
    public IFrontCameraManagerAidl getFrontCameraManager() {
        return mNormalRvcAppServiceManager.getFrontCameraMgr();
    }

    /**
     * @brief Method to enable engineering mode
     * @return boolean : true/false
     */
    @Override
    public boolean enableEngineeringMode() throws RemoteException {
        return mNormalRvcAppServiceManager.getEngineeringModeManager().enableEngineeringMode();
    }

    /**
     * @brief Method to diasble engineering mode
     * @return boolean : true/false
     */
    @Override
    public boolean disableEngineeringMode() throws RemoteException {
        return mNormalRvcAppServiceManager.getEngineeringModeManager().disableEngineeringMode();
    }

    /**
     * @brief Method to get engineering mode
     * @return IEngineeringModeInterface : object with engineering mode interfaces
     */
    @Override
    public IEngineeringModeInterface getEngineeringMode() throws RemoteException {
        IEngineeringMode engineeringMode = NormalRvcAppServiceManager
                .getNormalRvcAppServiceManager().getEngineeringModeManager().getEngineeringMode();
        EngineeringModeInterface engineeringModeInterface = null;
        if (engineeringMode != null) {
            engineeringModeInterface = new EngineeringModeInterface(engineeringMode);
        }
        TraceLog.log(TAG, "getEngineeringMode:  " + engineeringModeInterface);
        return engineeringModeInterface;
    }

    /**
     * @brief Method to check if it is engineering mode or not
     * @return boolean : true/false
     */
    @Override
    public boolean isEngineeringMode() throws RemoteException {
        return mNormalRvcAppServiceManager.getEngineeringModeManager().isEngineeringMode();
    }

    /**
     * @brief Method to add DTC listener.
     * @param  listener : DTC listener object
     */
    @Override
    public void addDtcListener(IDtcListener listener) {
        mNormalRvcAppServiceManager.getDtcManager().registerAsyncConnection(listener);
    }

    /**
     * @brief Method to remove DTC listener.
     * @param  listener : DTC listener object
     */
    @Override
    public void removeDtcListener(IDtcListener listener) {
        mNormalRvcAppServiceManager.getDtcManager().unregisterAsyncConnection(listener);
    }

    /**
     * @brief Method to get diagnostic.
     * @return IDiagInterface: IDiagInterface object
     */
    @Override
    public IDiagInterface getDiagnostic() {
        return new DiagInterface();
    }

    /**
     * @brief Method to add hatch listener.
     * @param listener : Hatch listener object
     */
    @Override
    public void addHatchStatusListener(IHatchOpenStatusListener listener) {
        mNormalRvcAppServiceManager.registerAsyncConnectionForHatch(listener);
    }

    /**
     * @brief Method to remove hatch listener.
     * @param listener : Hatch listener object
     */
    @Override
    public void removeHatchStatusListener(IHatchOpenStatusListener listener) {
        mNormalRvcAppServiceManager.unregisterAsyncConnectionForHatch(listener);
    }

    /**
     * @brief Method to add touch control info listener.
     * @param listener : touch control listener object
     */
    @Override
    public void addTouchControlListener(ITouchControlInfoListener listener) {
        mNormalRvcAppServiceManager.registerAsyncConnectionForTouchControl(listener);
    }

    /**
     * @brief Method to remove touch control info listener.
     * @param listener : touch control listener object
     */
    @Override
    public void removeTouchControlListener(ITouchControlInfoListener listener) {
        mNormalRvcAppServiceManager.unregisterAsyncConnectionForTouchControl(listener);
    }

    /**
     * @brief Method to get zoom manager.
     * @return ICameraZoomManager : ICameraZoomManager object
     */
    @Override
    public ICameraZoomManager getZoomManager() {
        return new CameraZoomManager();
    }

    /**
     * @brief Api to get vehicle model.
     * @return int : vehicle model
     */
    @Override
    public int getVehicleModel() {
        return mNormalRvcAppServiceManager.getVehicleModel();
    }

    /**
     * @brief Api to get vehicle model year.
     * @return int : vehicle model year
     */
    @Override
    public int getVehicleModelYear() {
        return mNormalRvcAppServiceManager.getVehicleModelYear();
    }

    /**
     * @brief Method to get touch manager.
     * @return ITouchManager : ITouchManager object
     */
    @Override
    public ITouchManager getTouchManager() {
        return new CameraTouchManager();
    }

    /**
     * @brief Method to get park assistance manager.
     * @return IParkAssistanceManager : IParkAssistanceManager object
     */
    @Override
    public IParkAssistanceManager getParkingAssistanceManager() {
        return new ParkAssistanceManager();
    }

    /**
     * @brief Method to get camera options manager.
     * @return ICameraAppOptionsManager : ICameraAppOptionsManager object
     */
    @Override
    public ICameraAppOptionsManager getICameraOptionsManager() throws RemoteException {
        return new CameraOptionsManager();
    }

    /**
     * @brief Method to get aux camera availability
     * @return Map : to store aux1, aux2 camera availability
     */
    @Override
    public Map getAuxCameraAvailability() {
        return mNormalRvcAppServiceManager.getFeatureSetServiceManager().requestAuxCameraAvailability();
    }

    /**
     * @brief Method to get trailer svc camera availability
     * @return boolean : to store trailer camera availability
     */
    @Override
    public boolean getTrailerSvcAvailability() {
        return mNormalRvcAppServiceManager.getFeatureSetServiceManager().getTrailerSvcAvailability();
    }

    /**
     * @brief Method to get trg camera availability
     * @return boolean : to store trg availability
     */
    @Override
    public boolean getTrgAvailability() {
        return mNormalRvcAppServiceManager.getFeatureSetServiceManager().getTrgAvailability();
    }

    /**
     * @brief Method to get back up camera availability
     * @return boolean : to store backup camera availability
     */
    @Override
    public boolean getBackupCamAvailability() {
        return mNormalRvcAppServiceManager.getFeatureSetServiceManager().getBackupCamAvailability();
    }

    /**
     * @brief Method to get pnet architecture
     * @return int : to store pnet vehicle model
     */
    @Override
    public int getPnetVehicleModel() throws RemoteException {
        return mNormalRvcAppServiceManager.getPnetVehicleModel();
    }

    /**
     * @brief Method to get svc camera availability
     * @return boolean : to store svc availability
     */
    @Override
    public boolean getSurroundViewCamAvailability() {
        return mNormalRvcAppServiceManager.getFeatureSetServiceManager().getSurroundCamAvailability();
    }

    /**
     * @brief Method to get cargo camera availability
     * @return boolean : to store cargo camera availability
     */
    @Override
    public boolean getChmslCamAvailability() {
        return mNormalRvcAppServiceManager.getFeatureSetServiceManager().getChmslCameraAvailability();
    }

    /**
     * @brief Method to get Trailer SvcSettingsProgram Status.
     * @return  boolean : TrailerSvcSettingsProgramStatus
     */
    @Override
    public boolean getTrailerSvcSettingsProgramStatus() throws RemoteException {
        return mNormalRvcAppServiceManager.getCameraSettingsManager().getTrailerSvcSettingsProgramStatus();
    }

    /**
     * @brief Method to add more cams status listener.
     * @param listener : more cams listener object
     */
    @Override
    public void addMoreCamsStatusListener(IMoreCamsStatusListener listener) {
        mNormalRvcAppServiceManager.registerAsyncConnectionForMoreCamsStatus(listener);
    }

    /**
     * @brief Method to remove more cams status listener.
     * @param listener : more cams listener object
     */
    @Override
    public void removeMoreCamsStatusListener(IMoreCamsStatusListener listener) {
        mNormalRvcAppServiceManager.unregisterAsyncConnectionForMoreCams(listener);
    }

    /**
     * @brief Method to get fav camera list
     * @return List : to store fav camera list
     */
    @Override
    public int[] getFavouriteCameraList() {
        return mNormalRvcAppServiceManager.getFavCameraList();
    }

    /**
     * @brief Api to get Trailer Svc connection status
     * @return boolean : Trailer Svc connection status
     */
    @Override
    public boolean getTrailerSvcConnectionStatus() throws RemoteException {
        return mNormalRvcAppServiceManager.getTrailerSvcConnectionStatus();
    }

    /**
     * @brief Method to send more cams close button pressed status to NCD
     */
    @Override
    public void sendMoreCamsCloseButtonPressedStatusToDaemon() {
        mNormalRvcAppServiceManager.sendMoreCamsCloseButtonPressedStatusToDaemon();
    }

    /**
     * @brief Method to get cargo camera availability
     * @return boolean : to store cargo camera availability
     */
    @Override
    public boolean getForwardCamAvailability() {
        return mNormalRvcAppServiceManager.getFeatureSetServiceManager().getForwardCamAvailability();
    }

    /**
     * @brief Method to get Aux Camera Availability.
     * @return int : Aux Camera Availability
     */
    @Override
    public int getAuxCameraButtonStatus() {
        return mNormalRvcAppServiceManager.getAuxCameraButtonStatus();
    }

    /**
     * @brief Method to get getGearEngaged status
     * @return int : getGearEngaged status
     */
    @Override
    public int getGearEngagedStatus() {
        return mNormalRvcAppServiceManager.getGearEngagedStatus();
    }


    /**
     * @brief Method to get THA status
     * @return int : THA status
     */
    @Override
    public int getThaStatus() {
        return mNormalRvcAppServiceManager.getThaStatus();
    }

    /**
     * @brief Method to get camera icon status
     * @return int : camera icon status
     */
    @Override
    public HashMap<Integer, Boolean> getCameraIconStatus() {
        return mNormalRvcAppServiceManager.getCameraIconStatus();
    }

    /**
     * @brief Method to get optional camera status
     * @return int : optional camera values
     */
    @Override
    public HashMap<Integer, Integer> getOptionalCameraValues() {
        return mNormalRvcAppServiceManager.getOptionalCameraValues();
    }

    /**
     * @brief Method to add trg status status listener.
     * @param listener : trg status listener object
     */
    @Override
    public void addTrgLockOutStatusListener(ITrgLockOutPopupStatusListener listener) {
        mNormalRvcAppServiceManager.registerAsyncConnectionForTrgLockOutStatus(listener);
    }

    /**
     * @brief Method to remove trg status listener.
     * @param listener : trg status listener object
     */
    @Override
    public void removeTrgLockOutStatusListener(ITrgLockOutPopupStatusListener listener) {
        mNormalRvcAppServiceManager.unregisterAsyncConnectionForTrgLockOutStatus(listener);
    }

    /**
     * @brief Method to add carmera icon status listener.
     * @param listener : camera icon status listener object
     */
    @Override
    public void addSvcCameraIconStatusListener(ISvcCameraIconStatusListener listener) {
        mNormalRvcAppServiceManager.registerAsyncConnectionForCameraIconStatus(listener);
    }

    /**
     * @brief Method to remove camera icon status listener.
     * @param listener : camera icon status listener object
     */
    @Override
    public void removeSvcCameraIconStatusListener(ISvcCameraIconStatusListener listener) {
        mNormalRvcAppServiceManager.unregisterAsyncConnectionForCameraIconStatus(listener);
    }

    /**
     * @brief Method to get Trg lockout popup Status.
     * @return  boolean : Trg lockout status
     */
    @Override
    public boolean getTrgLockOutPopupStatus() throws RemoteException {
        return mNormalRvcAppServiceManager.getTrgLockOutPopupStatus();
    }

    /**
     * @brief Method for set more-cams selected category.
     * @param category : selected category
     */
    @Override
    public void setMoreCamsSelectedCategory(int category) {
        TraceLog.entryLog();
        mNormalRvcAppServiceManager.setMoreCamsSelectedCategory(category);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get more-cams selected category.
     * @return int : more-cams selected category.
     */
    @Override
    public int getMoreCamsSelectedCategory() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mNormalRvcAppServiceManager.getMoreCamsSelectedCategory();
    }

    /**
     * @brief Method for set more-cams popup status.
     * @param status : more-cams popup status
     */
    @Override
    public void setIsMoreCamsPopupActive(boolean status) {
        TraceLog.entryLog();
        mNormalRvcAppServiceManager.setIsMoreCamsPopupActive(status);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the status of termination of camera hmi.
     * @param status : camera activity termination status
     */
    @Override
    public void setIsFinishHmiSequenceStarted(boolean status) {
        TraceLog.entryLog();
        mNormalRvcAppServiceManager.setIsFinishHmiSequenceStarted(status);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get aux camera activated status
     * @return boolean : aux camera activation status
     */
    @Override
    public boolean getAuxCameraActivationStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mNormalRvcAppServiceManager.getAuxCameraActivationStatus();
    }

    /**
     * @brief Method to get system config change status.
     * @return boolean : system config change status.
     */
    @Override
    public boolean getSystemConfigChangedStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mNormalRvcAppServiceManager.getSystemConfigChangedStatus();
    }

    /**
     * @brief Method to get last started optional camera
     * @return int : last started camera.
     */
    @Override
    public int getLastStartedOptionalCamera() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mNormalRvcAppServiceManager.getLastStartedOptionalCamera();
    }

    /**
     * @brief Method to get current view
     * @return int : current svc display view.
     */
    @Override
    public int getDisplayView() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mNormalRvcAppServiceManager.getDisplayView();
    }

    /**
     * @brief Method to add display view status listener.
     * @param listener : trg status listener object
     */
    @Override
    public void addDisplayViewListener(IDisplayViewListenerInterface listener) throws RemoteException {
        mNormalRvcAppServiceManager.registerDisplayViewChangedStatus(listener);
    }

    /**
     * @brief Method to remove display view status listener.
     * @param listener : trg status listener object
     */
    @Override
    public void removeDisplayViewListener(IDisplayViewListenerInterface listener) {
        mNormalRvcAppServiceManager.unregisterDisplayViewChanged(listener);
    }


    /**
     * @brief Method to get reverse gear insert status
     * @return boolean : reverse gear activation status.
     */
    @Override
    public boolean getReverseGearActivatedStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mNormalRvcAppServiceManager.getReverseGearActivatedStatus();
    }

    /**
     * @brief Method to status is all cameras are closed or not
     * @return boolean : all cameras are closed or not status.
     */
    @Override
    public boolean isAllCamerasAreClosed() throws RemoteException {
        return mNormalRvcAppServiceManager.isAllCamerasAreClosed();
    }

    /**
     * @brief Method to check trailer hitch assist function is available
     * @return boolean : trailer hitch assist function available or not.
     */
    @Override
    public boolean isTrailerHitchAssistFunctionAvailable() throws RemoteException {
        return mNormalRvcAppServiceManager.isTrailerHitchAssistFunctionAvailable();
    }

    /**
     * @brief Method to add lever position status listener.
     * @param listener : lever position status listener object
     */
    @Override
    public void addShiftLeverPositionStatusListener(IShiftLeverPositionListener listener) {
        mNormalRvcAppServiceManager.registerAsyncConnectionForShiftLeverPositionStatus(listener);
    }

    /**
     * @brief Method to remove lever position status listener.
     * @param listener : lever position status listener object
     */
    @Override
    public void removeShiftLeverPositionStatusListener(IShiftLeverPositionListener listener) {
        mNormalRvcAppServiceManager.unregisterAsyncConnectionForShiftLeverPositionStatus(listener);
    }
}