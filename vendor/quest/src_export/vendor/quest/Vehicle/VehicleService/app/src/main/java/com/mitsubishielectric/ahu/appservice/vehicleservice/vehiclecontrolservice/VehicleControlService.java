/**
 * @file VehicleControlService.java
 * @brief VehicleControlService Base class. HMI apps can bind to
 *     this class with AIDL interfaces and make communication.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *     ALL RIGHTS RESERVED
 * @author Merlin Thomas
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.vehiclecontrolservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.log;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import android.os.RemoteException;

import android.util.Log;

import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.appservice.vehicleservice.vehiclecontrolservice.constant.VehicleControlServiceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.IVehicleControlsServiceInterface;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.IVehicleControlsServiceListener;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.PlacardTirePressure;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.TirePressureValue;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.VehicleControlOption;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.VehicleControlShortcutOption;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.util.List;

/**
 * @brief VehicleControlService Base class. HMI apps can bind to this class with
 *     AIDL interfaces and make communication.
 */
public class VehicleControlService extends Service {

    /**
     * Member variable to hold the instance on VehicleControlServiceManager.
     */
    private VehicleControlServiceManager mVehicleControlServiceManager = null;

    /**
     * Member variable to hold the instance of Control Service binder.
     */
    private final IVehicleControlsServiceInterface.Stub mControlsServiceInterface = new
        IVehicleControlsServiceInterface.Stub() {

            /**
             * @brief This interface subscribes the listener of IControlsServiceListener.
             * @param listener : Instance of IControlsServiceListener.
             */
            @Override
            public void subscribe(IVehicleControlsServiceListener listener) throws RemoteException {
                log(Log.INFO, VehicleControlServiceConstants.TAG, "subscribe controls service listener "
                    + "for all the control options");
                mVehicleControlServiceManager.subscribe(listener);
            }

            /**
             * @param listener : Instance of IControlsServiceListener.
             */
            @Override
            public void unsubscribe(IVehicleControlsServiceListener listener) throws RemoteException {
                log(Log.INFO, VehicleControlServiceConstants.TAG, "unsubscribe controls service "
                    + "listener for all the features");
                mVehicleControlServiceManager.unsubscribe(listener);
            }

            /**
             * @brief Method subscribes the listener of IControlsServiceListener.
             * @param propertyKind : Instance of propertyKind.
             * @param listener     : Instance of IControlsServiceListener.
             */
            @Override
            public void subscribeVehicleControlsServiceListener(int propertyKind,
                                                                IVehicleControlsServiceListener listener)
                throws RemoteException {
                TraceLog.log(Log.INFO, VehicleControlServiceConstants.TAG, "subscribe controls service"
                    + " listener for individual feature.");
                mVehicleControlServiceManager.subscribeControlServiceListener(propertyKind, listener);
            }

            /**
             * @brief This method unsubscribes the listener of IVehicleControlsServiceListener  for specific property.
             * @param propertyKind : specific property id.
             * @param listener     : Instance of IControlsServiceListener.
             */
            @Override
            public void unsubscribeVehicleControlsServiceListener(int propertyKind,
                                                                  IVehicleControlsServiceListener listener)
                throws RemoteException {
                log(Log.INFO, VehicleControlServiceConstants.TAG, "unsubscribe controls service"
                    + " listener for individual feature.");
                mVehicleControlServiceManager.unsubscribeControlServiceListener(propertyKind, listener);

            }

            /**
             * @brief Method to get the status of EC Mirror.
             * @return int : Value of Ec mirror status
             */
            @Override
            public int getEcMirrorStatus() throws RemoteException {
                entryLog();
                log(Log.INFO, VehicleControlServiceConstants.TAG, " Ec Mirror status :"
                    + mVehicleControlServiceManager.getEcMirrorStatus());
                exitLog();
                return mVehicleControlServiceManager.getEcMirrorStatus();
            }

            /**
             * @brief Method to get the status of kind.
             * @return int : status value
             */
            @Override
            public int getStatus(int kind) throws RemoteException {
                entryLog();
                log(Log.INFO, VehicleControlServiceConstants.TAG, " Status : " + kind + " "
                    + mVehicleControlServiceManager.getStatus(kind));
                exitLog();
                return mVehicleControlServiceManager.getStatus(kind);

            }

            /**
             * @brief Get byte[] value setting status
             * @param kind : setting type
             * @return byte[] : setting value
             */
            @Override
            public byte[] getStatusInByteArray(int kind) throws RemoteException {
                entryLog();
                byte[] value = null;
                if (null != mVehicleControlServiceManager) {
                    value = mVehicleControlServiceManager.getStatusInByteArray(kind);
                }
                exitLog();
                return value;
            }

            /**
             * @brief This interface is used to get the availability status for all controls options in shortcut.
             * @return VehicleControlOption : control option object.
             */
            @Override
            public List<VehicleControlShortcutOption> getAvailableShortcutControlOptions() throws RemoteException {
                entryLog();
                exitLog();
                return mVehicleControlServiceManager.getShortcutControlFunctions();
            }

            /**
             * @brief Function remove a new shortcut.
             */
            @Override
            public void removeShortcut(String shortcutId) throws RemoteException {

            }

            /**
             * @brief This method sets status of EC Mirror.
             * @param value : EC Mirror status.
             */
            @Override
            public void setEcMirrorStatus(int value) throws RemoteException {
                entryLog();
                log(Log.INFO, VehicleControlServiceConstants.TAG, "Update Ec Mirror status :"
                        + value);
                mVehicleControlServiceManager.setEcMirrorStatus(value, false);
                exitLog();
            }

            /**
             * @brief This method sets status of Power Side Step.
             * @param value : Power Side Step status.
             */
            @Override
            public void setPowerSideStepStatus(int value) throws RemoteException {
                entryLog();
                log(Log.INFO, VehicleControlServiceConstants.TAG, "Update Power Side Step status :"
                    + value);
                mVehicleControlServiceManager.setPowerSideStepStatus(value);
                exitLog();
            }

            /**
             * @brief This method sets status of Bed Lowering Mode.
             * @param value : Bed Lowering Mode status.
             */
            @Override
            public void setBedLoweringModeStatus(int value) throws RemoteException {
                entryLog();
                log(Log.INFO, VehicleControlServiceConstants.TAG, "Update Bed Lowering Mode status :"
                    + value);
                mVehicleControlServiceManager.setBedLoweringModeStatus(value);
                exitLog();
            }

            /* *
             * @brief This method sets status of Third Row Headrest
             * @param value : Third Row Headrest status.
             */
            @Override
            public void setThirdRowHeadRestStatus(int value) throws RemoteException {
                entryLog();
                TraceLog.log(Log.INFO, VehicleControlServiceConstants.TAG, "VCserv setThirdRowHeadRestStatus : "
                    + value);
                mVehicleControlServiceManager.setThirdRowHeadRestStatus(value);
                exitLog();
            }

            /* *
             * @brief This method sets status of camera favorite status
             * @param controlId : controlId.
             * @param favStatus : favStatus.
             */
            @Override
            public void setCameraFavoriteStatus(int controlId, boolean favStatus) throws RemoteException {
                entryLog();
                mVehicleControlServiceManager.setCameraFavoriteStatus(controlId, favStatus);
                exitLog();
            }

            /**
             * @brief This interface provides front & rear axle pressure values.
             * @return TirePressureValue : Front & Rear axle values.
             */
            @Override
            public void setTirePressureValue(TirePressureValue values, boolean saveToDb) throws RemoteException {
                entryLog();
                mVehicleControlServiceManager.setTirePressureValue(values, saveToDb);
                exitLog();
            }

            /**
             * @brief This interface to save the shortcut.
             * @param  controlId : control Id of item.
             * @param  widgetId : widgetId of shortCut
             */
            @Override
            public void saveShortCut(int controlId, int widgetId) throws RemoteException {
                entryLog();
                mVehicleControlServiceManager.saveShortCut(controlId, widgetId);
                exitLog();
            }

            /**
             * @brief Method to check shortcut is saved for current profile.
             * @param controlId : Control Id of item
             */
            @Override
            public boolean isShortcutSavedForCurrentProfile(int controlId) throws RemoteException {
                entryLog();
                exitLog();
                return mVehicleControlServiceManager.isShortcutSavedForCurrentProfile(controlId);
            }

            /**
             * @brief This interface used to delete the shortcut.
             * @param  controlId : control Id of item.
             * @param  widgetId : widgetId of shortCut
             */
            @Override
            public void deleteShortCut(int controlId, int widgetId) throws RemoteException {
                entryLog();
                //mVehicleControlServiceManager.deleteShortCut(widgetId);
                exitLog();
            }

            /**
             * @brief This interface provides front & rear axle pressure values.
             * @param index Preset index
             */
            @Override
            public void deleteTirePressureValue(int index) throws RemoteException {
                entryLog();
                mVehicleControlServiceManager.deleteTirePressureValue(index);
                exitLog();
            }

            /**
             * @brief This interface to get front & rear axle tire pressure value.
             * @return PlacardTirePressure : placard tire pressure data.
             */
            @Override
            public List<PlacardTirePressure> getUserPlacardTirePressure() throws RemoteException {
                entryLog();
                exitLog();
                return mVehicleControlServiceManager.getUserPlacardTirePressure();
            }

            /**
             * @return value : PlacardTirePressure with front/rear axle values.
             * @brief This interface to get front & rear axle tire pressure value.
             */
            @Override
            public PlacardTirePressure getPlacardTirePressure() throws RemoteException {
                entryLog();
                exitLog();
                return mVehicleControlServiceManager.getPlacardTirePressure();
            }

            /**
             * @brief This interface to get tire pressure availability status.
             * @return boolean : availability status.
             */
            @Override
            public boolean getTirePressureAvailability() throws RemoteException {
                entryLog();
                exitLog();
                return mVehicleControlServiceManager.getTirePressureAvailabilityStatus();
            }

            /**
             * @brief This interface to get Tire pressure working condition value.
             * @return boolean : working status.
             */
            @Override
            public int getTirePressureWorkingCondition() throws RemoteException {
                entryLog();
                exitLog();
                return mVehicleControlServiceManager.getTirePressureWorkingCondition();
            }

            /**
             * @brief This interface provides value for status of EC Mirror working condition.
             * @return boolean : Value for status of EC Mirror working condition.
             */
            @Override
            public boolean getEcMirrorWorkingCondition() throws RemoteException {
                entryLog();
                exitLog();
                return mVehicleControlServiceManager.getEcMirrorWorkingCondition();
            }

            /**
             * @brief This interface provides the availability status for Vehicle Controls tab.
             * @return boolean : Value of the availability status.
             */
            @Override
            public boolean getControlTabAvailability() throws RemoteException {
                entryLog();
                exitLog();
                return mVehicleControlServiceManager.getControlsTabAvailability();
            }

            /**
             * @brief This interface is used to get the availability status for all controls option functions.
             * @return VehicleControlOption : control option object.
             */
            @Override
            public List<VehicleControlOption> getAvailableControlOptions() throws RemoteException {
                entryLog();
                exitLog();
                return mVehicleControlServiceManager.getControlFunctions();
            }

            /**
             * @brief This interface is used to get the availability status for all camera option functions.
             * @return VehicleControlOption : control option object.
             */
            @Override
            public List<VehicleControlOption> getAvailableCameraListOptions(int settingsId) throws RemoteException {
                entryLog();
                exitLog();
                return mVehicleControlServiceManager.getCameraList(settingsId);
            }

            @Override
            public boolean getCameraTabAvailability() throws RemoteException {
                entryLog();
                exitLog();
                return mVehicleControlServiceManager.getCameraTabAvailabilityStatus();
            }

            /**
             * @brief This function is used to get the favorite status of Vehicle specific cameras.
             * @param kind Camera Id
             * @return boolean : camera favorite status
             */
            @Override
            public boolean getVehicleCameraFavoriteStatus(int kind) throws RemoteException {
                entryLog();
                exitLog();
                return mVehicleControlServiceManager.getVehicleCameraFavoriteStatus(kind);
            }

            /**
             * @brief This interface sets availability status of Camera features
             * @param kind  : Camera Kind
             * @param value : Availability status of camera feature.
             */
            @Override
            public void setCameraStatus(int kind, int value) throws RemoteException {
                mVehicleControlServiceManager.notifyCameraWorkingCondition(kind, value);
            }

        /**
         * @brief This interface sets status of dd popup.
         * @param kind  : Dd popup kind.
         * @param value : Dd popup value.
         * */
        @Override
        public void setStatus(int kind, int value) throws RemoteException {
            if (kind == VsmServiceInterfaceConstants.Kind.DD_POPUP_ON_SHORTCUT) {
                mVehicleControlServiceManager.setDdPopupStatus(kind, value);
            } else if (kind == VsmServiceInterfaceConstants.Kind.DD_POPUP_ON_SHORTCUT_CLOSE) {
                mVehicleControlServiceManager.dismissDdPopupInShortcut(kind, value);
            } else {
                TraceLog.log(Log.INFO, VehicleControlServiceConstants.TAG, "else- kind : " + kind);
            }
            TraceLog.log(Log.INFO, "vehiclecontrolservice:setStatus called",
                    "kind" + kind + "value" + value);
        }
    };

    /**
     * @brief Called by the system when the service is first created.
     *     Do not call this method directly.
     */
    @Override
    public void onCreate() {
        entryLog();
        super.onCreate();
        mVehicleControlServiceManager = VehicleControlServiceManager.getInstance();
        exitLog();
    }

    /**
     * @param intent  : The Intent supplied to startService(Intent)
     * @param flags   : Additional data about this start request
     * @param startId : A unique integer representing this specific request to start
     * @return int : The return value indicates what semantics the system should use for the
     *     service's
     * @brief This function is called when service starts.
     */
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        entryLog();
        exitLog();
        return Service.START_STICKY;
    }

    /**
     * @param intent : The Intent supplied to obBind
     * @return : IBinder object with AIDL object.
     * @brief onBind will bind the server with client and returns the binder object
     */
    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        entryLog();
        exitLog();
        return mControlsServiceInterface;
    }

    /**
     * @brief Method called on onDestroy of Service.
     */
    @Override
    public void onDestroy() {
        entryLog();
        super.onDestroy();
        exitLog();
    }
}
