/**
 * @file IVehicleControlsServiceManager.java
 * @brief IVehicleControlsServiceManager is the interface for VehicleControlServiceManager.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *     ALL RIGHTS RESERVED
 * @author Merlin Thomas
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.vehiclecontrolservice;

import android.content.Context;

import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.IVehicleControlsServiceListener;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.PlacardTirePressure;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.TirePressureValue;

import java.util.List;

/**
 * @brief IVehicleControlsServiceManager is the interface implementation of VehicleControlServiceManager.
 */
public interface IVehicleControlsServiceManager {

    /**
     * @brief Method to set application context.
     */
    void setContext(Context context);

    /**
     * @param listener : Instance of IControlsServiceListener.
     * @brief This interface subscribes the listener of IControlsServiceListener.
     */
    void subscribe(IVehicleControlsServiceListener listener);

    /**
     * @param listener : Instance of IControlsServiceListener.
     * @brief This interface subscribes the listener of IControlsServiceListener.
     */
    void unsubscribe(IVehicleControlsServiceListener listener);

    /**
     * @return int : Value for Mirror status.
     * @brief This interface provides value for EC Mirror status.
     */
    int getEcMirrorStatus();

    /**
     * @param status           : Value for Mirror status.
     * @param isCalledFromApps : Variable to denote the request is from VehicleHMI or Apps
     * @brief This interface provides sets the value for EC Mirror status.
     */
    void setEcMirrorStatus(int status, boolean isCalledFromApps);

    /**
     * @return int : Bed Lowering Mode status.
     * @brief This interface provides value for Bed Lowering Mode status.
     */
    int getBedLoweringModeStatus();

    /**
     * @param status : Value for Bed Lowering Mode status.
     * @brief This interface sets the value for Bed Lowering Mode.
     */
    void setBedLoweringModeStatus(int status);

    /**
     * @param status : Value for Power Side Step status.
     * @brief This interface sets the value for Power Side Step status.
     */
    void setPowerSideStepStatus(int status);

    /**
     * @param status : Value for Third Row Head Rest status.
     * @brief This interface sets the value forsetThird Row HeadRest status.
     */
    void setThirdRowHeadRestStatus(int status);

    /**
     * @brief This interface sets the value camera favorite status.
     */
    void setCameraFavoriteStatus(int controlId, boolean favStatus);

    /**
     * @return status : Value for Mirror status working condition.
     * @brief This interface provides working condition value for EC Mirror status.
     */
    boolean getEcMirrorWorkingCondition();

    /**
     * @return status : Availability status of control tab.
     * @brief This interface provides availability of control tab for the vehicle model.
     */
    boolean getControlsTabAvailability();

    /**
     * @param values : Front & Rear axle values.
     * @brief This interface provides front & rear axle pressure values.
     */
    void setTirePressureValue(TirePressureValue values, boolean saveToDb);

    /**
     * @param index : index of Preset.
     * @brief This interface provides front & rear axle pressure values.
     */
    void deleteTirePressureValue(int index);

    /**
     * @return PlacardTirePressure : front/rear axle values.
     * @brief This interface to get front & rear axle tire pressure value.
     */
    List<PlacardTirePressure> getUserPlacardTirePressure();

    /**
     * @return PlacardTirePressure : front/rear axle values.
     * @brief This interface to get front & rear axle tire pressure value.
     */
    PlacardTirePressure getPlacardTirePressure();

    /**
     * @return int : tire pressure working condition.
     * @brief This interface to get Tire pressure working condition value.
     */
    int getTirePressureWorkingCondition();

    /**
     * @return boolean : tire pressure availability.
     * @brief This interface to get Tire pressure availability status value.
     */
    boolean getTirePressureAvailabilityStatus();

    /**
     * @param kind : Feature kind id
     * @return int : Value for Mirror status.
     * @brief This interface provides status value for the id passed.
     */
    int getStatus(int kind);

    /**
     * @brief  This interface return byte[] value of the particular kind.
     * @param  kind : Kind constant of SettingsService.
     * @return byte[] : byte[] value of the kind.
     */
    byte[] getStatusInByteArray(int kind);

    /**
     * @param controlId : Feature controlId
     * @param widgetId  : widgetId of shortCut
     * @brief This interface used to save the shortcut.
     */
    void saveShortCut(int controlId, int widgetId);

    /**
     * @param widgetIdList : array of widgetId of shortCut
     * @brief This interface used to delete the shortcut.
     */
    void deleteShortCut(int[] widgetIdList);

    /**
     * @param widgetIdList : array of widgetId of shortCut
     * @brief This interface used to update the shortcutlist.
     */
    void updateShortcuts(int[] widgetIdList);

    /**
     * @param widgetId  : new widgetId of shortCut
     * @param controlId : Control feature Id
     * @brief This interface used to update the shortcutlist.
     */
    void updateControlWidgetId(int widgetId, int controlId);

    /**
     * @return boolean : availability of camera tab.
     * @brief This method is to get camera tab availability status value.
     */
    boolean getCameraTabAvailabilityStatus();

    /**
     * @brief Method to check shortcut is saved for current profile.
     * @param controlId : Control Id of item
     */
    boolean isShortcutSavedForCurrentProfile(int controlId);

}
