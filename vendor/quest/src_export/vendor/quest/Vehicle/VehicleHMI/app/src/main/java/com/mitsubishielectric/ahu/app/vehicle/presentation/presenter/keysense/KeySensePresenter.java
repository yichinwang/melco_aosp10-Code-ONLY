package com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.keysense;

import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiLogId;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.keysense.KeySenseModel;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.keysense.IKeySenseView;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.keysense.KeySenseKeyPadFragment;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

public class KeySensePresenter implements IKeySensePresenter, IKeySenseModelNotify {

    /**
     * Instance of KeySenseModel.
     */
    private KeySenseModel mKeySenseModel = null;

    /**
     * Instance of MvpTemplate main view interface.
     */
    private IKeySenseView mIKeySenseView = null;

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * @brief constructor
     */
    public KeySensePresenter(KeySenseKeyPadFragment keySenseKeyPadFragment) {
        TraceLog.entryLog();
        mIKeySenseView = keySenseKeyPadFragment;
        mKeySenseModel = new KeySenseModel();
        mKeySenseModel.addPresenterListener(KeySensePresenter.this);
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
        TraceLog.exitLog();
    }

    /**
     * @param settingsId - settingsId
     * @param pinNumber  - pinNumber
     * @brief setPinNumber for keysense
     */
    @Override
    public void setPinNumber(int settingsId, String pinNumber) {
        TraceLog.entryLog();
        mKeySenseModel.setKeySensePin(settingsId, pinNumber);
        TraceLog.exitLog();
    }

    /**
     * @param settingsId - settingsId
     * @brief setPinNumber for keysense
     */
    @Override
    public void showIncorrectPinPopUp(int settingsId) {
        TraceLog.entryLog();
        mKeySenseModel.showIncorrectPinPopUp(settingsId);
        TraceLog.exitLog();
    }

    @Override
    public void showKeysensePinEntryBlocked(int settingsId) {
        TraceLog.entryLog();
        mKeySenseModel.showKeysensePinEntryBlocked(settingsId);
        TraceLog.exitLog();
    }

    /**
     * @param popupId - popupId
     * @brief errorPinNumber for keysense
     */
    @Override
    public void errorPinNumber(int popupId) {
        TraceLog.entryLog();
        mKeySenseModel.validateInCorrectKeySensePin(popupId);
        TraceLog.exitLog();
    }

    /**
     * @brief get PinNumber for keysense
     */
    @Override
    public String getPin() {
        return "";
    }

    /**
     * @brief activater keysense
     */
    @Override
    public int activateKeySense() {
        return 0;
    }

    /**
     * @brief deactivate keysense
     */
    @Override
    public int deactivateKeySense() {
        return 0;
    }

    /**
     * @brief start timer for keysense
     */
    @Override
    public void startTimer() {
        mKeySenseModel.startTimer();
    }

    /**
     * @param status - status
     * @brief set restriction status for keysense
     */
    @Override
    public void setRestrictionStatus(boolean status) {
    }

    /**
     * @param settingsId - setting ID
     * @brief show confirm popup
     */
    @Override
    public void showConfirmPopup(int settingsId) {
        mKeySenseModel.showKeySenseConfirmPopup(settingsId);
    }

    /**
     * @param settingsId - setting id
     * @brief get statusbar
     */
    @Override
    public void applyStyleForKeySenseKeyPad(int settingsId) {
        mKeySenseModel.applyStyleForKeySenseKeyPad(settingsId);
    }

    /**
     * @brief get keysense status
     */
    @Override
    public int getKeySenseStatus() {
        return mKeySenseModel.getKeySenseStatus();
    }

    /**
     * @param pin input pin
     * @brief Method to compare input pin and saved pin
     */
    @Override
    public int comparePiN(int pin) {
        return mKeySenseModel.comparePiN(pin);
    }

    /**
     * @param settingsId settings id
     * @brief Method to load settingslist
     */
    @Override
    public void startKeySenseSettingsList(int settingsId) {
        mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_KEYSENSE_PRESENTER_START_KEYSENSE_SETTINGS_LIST);
        mKeySenseModel.startKeySenseSettingsList(settingsId);
    }

    /**
     * @breif method for close key sense key pad
     */
    @Override
    public void closeKeyPad() {
        mIKeySenseView.closeKeyPad();
    }
}
