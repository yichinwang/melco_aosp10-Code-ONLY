package com.mitsubishielectric.ahu.app.vehicle.domain.model.keysense;

import android.util.Log;

import com.mitsubishielectric.ahu.app.vehicle.common.components.IVehicleSettingsPropertyObserver;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiLogId;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.SystemSettingsInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.VsmServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.keysense.IKeySenseModelNotify;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

/**
 * @brief KeySenseModel to show keySense.
 */
public class KeySenseModel implements IKeySenseModel, IVehicleSettingsPropertyObserver {

    VsmServiceInterfaceManager mVsmServiceInterfaceManager = VsmServiceInterfaceManager
            .getInstance();

    SystemSettingsInterfaceManager mSystemSettingsInterfaceManager = SystemSettingsInterfaceManager
            .getInstance();

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Instance of IPersonalAccountBaseModelNotify.
     */
    private IKeySenseModelNotify mKeySensePresenter;

    /**
     * @brief constructor
     */
    public KeySenseModel() {
        TraceLog.entryLog();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
        TraceLog.exitLog();
    }

    @Override
    public void addPresenterListener(IKeySenseModelNotify presenterListener) {
        mKeySensePresenter = presenterListener;
    }

    /**
     * @param settingsId  : settingsID
     * @param keySensePin : keySensePin
     * @brief Method to set keysense pin number
     */
    @Override
    public void setKeySensePin(int settingsId, String keySensePin) {
        mVsmServiceInterfaceManager.setStatus(settingsId, Integer.parseInt(keySensePin));
    }

    /**
     * @param popupId : popupid
     * @brief Method to shoe error popup
     */
    @Override
    public void validateInCorrectKeySensePin(int popupId) {
        mVsmServiceInterfaceManager.setStatus(popupId, 1);
    }

    /**
     * @param status : restriction state
     * @brief Method to set restriction status
     */
    @Override
    public void setRestrictionStatus(boolean status) {
    }

    /**
     * @brief Method to show keysense confirm fragment
     * @param settingsId settings id
     */
    @Override
    public void showKeySenseConfirmPopup(int settingsId) {
        mVsmServiceInterfaceManager.setStatus(settingsId, 0);
    }

    /**
     * @brief get statusbar
     * @param settingsId - setting id
     */
    @Override
    public void applyStyleForKeySenseKeyPad(int settingsId) {
        mVsmServiceInterfaceManager.setStatus(settingsId, 0);
    }

    /**
     * @brief get keysense status
     */
    @Override
    public int getKeySenseStatus() {
        return mVsmServiceInterfaceManager.getmKeySenseStatus();
    }

    /**
     * @brief Method to show incorrect pin popup
     * @param settingsId settings id
     */
    @Override
    public void showIncorrectPinPopUp(int settingsId) {
        mVsmServiceInterfaceManager.setStatus(settingsId, 0);
    }

    /**
     * @brief Method to show  pin entry blocked popup
     * @param settingsId settings id
     */
    @Override
    public void showKeysensePinEntryBlocked(int settingsId) {
        mVsmServiceInterfaceManager.setStatus(settingsId, 0);
    }

    /**
     * @brief Method to start timer
     */
    @Override
    public void startTimer() {
        mVsmServiceInterfaceManager.startKeysenseTimer();
    }

    /**
     * @brief Method to compare input pin and saved pin
     * @param pin input pin
     */
    @Override
    public int comparePiN(int pin) {
        return mVsmServiceInterfaceManager.comparePiN(pin);
    }

    /**
     * @brief Method to load settingslist
     * @param settingsId settings id
     */
    @Override
    public void startKeySenseSettingsList(int settingsId) {
        mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_KEYSENSE_MODEL_START_KEYSENSE_SETTINGS_LIST, settingsId);
        mVsmServiceInterfaceManager.showKeysenseSettings(settingsId);
        mSystemSettingsInterfaceManager.setStatus(VsmServiceInterfaceConstants.Kind.KEYSENSE_PIN_STATUS_OK,
                VehicleHmiConstants.DEFAULT_INT_VALUE_ONE);
    }

    @Override
    public void notifySettingsPropertyChange(int propertyType, int data) {
        mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_KEY_SENSE_MODEL_NOTIFY_OBSERVERS,
                new Integer[]{propertyType, data});
        switch (data) {
            case VehicleHmiConstants.DEFAULT_INT_VALUE_ONE:
                if (propertyType == VsmServiceInterfaceConstants.Kind.KEY_SENSE_CLOSE_KEYPAD) {
                    mKeySensePresenter.closeKeyPad();
                }
                break;
            default:
                TraceLog.log(Log.WARN, "Test", "Observer Not Supported ."
                        + propertyType);
                break;
        }

    }
}
