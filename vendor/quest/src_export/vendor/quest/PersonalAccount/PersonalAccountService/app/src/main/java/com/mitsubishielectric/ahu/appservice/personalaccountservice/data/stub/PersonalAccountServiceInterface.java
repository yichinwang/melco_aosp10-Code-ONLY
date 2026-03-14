/**
 * @file        PersonalAccountServiceInterface.java
 * @brief       PersonalAccountServiceInterface provides interface for account service.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Anila.
 */

package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.stub;

import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.OPERATION_FALSE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.OPERATION_TRUE;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountLogUtilityConstants;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.externalinputkey.ExternalInputKeyServiceManager;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.personalaccount.PersonalAccountManager;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.personalaccount.PersonalAccountScreenManager;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.vehiclefunction.VehicleSettingManager;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.IPersonalAccountServiceInterface;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountData;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAvatarData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.util.List;



/**
 * @brief Interface implementation for account service Interface.
 * */

public class PersonalAccountServiceInterface extends IPersonalAccountServiceInterface.Stub {

    /**
     * Member variable for keeping the instance of PersonalAccountManager.
     */
    private final PersonalAccountManager mPersonalAccountManagerInstance =
            PersonalAccountManager.getAccountManagerInstance();

    /**
     * Member variable for keeping the instance of ExternalInputKeyServiceManager
     */
    private final ExternalInputKeyServiceManager mExternalInputKeyServiceManager;

    /**
     * Instance of LogUtility.
     */
    private LogUtility mLogUtility = LogUtility
            .getLogUtilityInstance(LogUtility.PA_SRV_FUNCTION_ID);

    /**
     * @brief Default constructor.
     */
    public PersonalAccountServiceInterface() {
        mExternalInputKeyServiceManager = ExternalInputKeyServiceManager.getInstance();
    }

    /**
     * @brief Method to get all information about available account.
     * @return List&lt;PersonalAccountData&gt; : List of all accounts.
     */
    @Override
    public List<PersonalAccountData> getAllAccounts() {
        return mPersonalAccountManagerInstance.getAllAccounts();
    }

    /**
     * @brief Method to add new account.
     * @param accountName : account name.
     * @param avatarId : Avatar id.
     * @param preference : To decide whether to keep current account or default account.
     * @return int : Status of operation.
     */
    @Override
    public int addAccount(String accountName, int avatarId, int preference) {
        return mPersonalAccountManagerInstance.addAccount(accountName, avatarId, preference);
    }

    /**
     * @brief Method to add new account.
     * @param profileName : account name.
     * @param avatarId : Avatar id.
     * @return int : Status of operation.
     */
    @Override
    public int addAccounts(String profileName, int avatarId, int cloudAccountStatus) throws RemoteException {
        return mPersonalAccountManagerInstance.addAccounts(profileName, avatarId, cloudAccountStatus);
    }

    /**
     * @brief Method to add new account.
     * @param accountId : account id.
     * @param preference : To decide whether to keep current account or default account.
     * @return int : Status of operation.
     */
    @Override
    public int addKeepCurrentRestoreDefaultDetails(int accountId, int preference) throws RemoteException {
        return mPersonalAccountManagerInstance.addKeepCurrentRestoreDefaultDetails(accountId, preference);
    }

    /**
     * @brief Method to delete an existing account.
     * @param accountId : id of account.
     * @return int : Status of operation.
     */
    @Override
    public int deleteAccount(int accountId) {
        return mPersonalAccountManagerInstance.deleteAccount(accountId);
    }

    /**
     * @brief Method to get number of memory seat available in vehicle.
     * @return int: Number of memory seats.
     */
    @Override
    public int getAvailableMemorySeatCount() {
        return mPersonalAccountManagerInstance.getAvailableMemorySeatCount();
    }

    /**
     * @brief Method to set active account using account id.
     * @param accountId : id of account.
     * @return int : Status of operation.
     */
    @Override
    public int setActiveAccount(int accountId) {
        return mPersonalAccountManagerInstance.setActiveAccount(accountId,
                OPERATION_TRUE, OPERATION_FALSE);
    }

    /**
     * @brief Method to get active account name.
     * @return PersonalAccountData : Account data of active account.
     */
    @Override
    public PersonalAccountData getActiveAccount() {
        return mPersonalAccountManagerInstance.getActiveAccount();
    }

    /**
     * @brief Method to get account details of account id.
     * @param accountId : id of account.
     * @return PersonalAccountData : Account data of given account.
     */
    @Override
    public PersonalAccountData getAccountData(int accountId) {
        return mPersonalAccountManagerInstance.getAccountData(accountId);
    }

    /**
     * @brief Method to get available avatars.
     * @return List&lt;PersonalAvatarData&gt; : List of available avatars.
     */
    @Override
    public List<PersonalAvatarData> getAvailableAvatars() {
        return mPersonalAccountManagerInstance.getAvailableAvatars();
    }

    /**
     * @brief Method to get available avatar category.
     * @return List&lt;PersonalAvatarData&gt; : List of available avatar category data instance.
     */
    public List<PersonalAvatarData> getAvatarCategories(boolean editAvatarFlag, int selectedAvatarId) {
        return mPersonalAccountManagerInstance.getAvatarCategories(editAvatarFlag, selectedAvatarId);
    }

    /**
     * @brief Method to get available avatar category.
     * @return List&lt;PersonalAvatarData&gt; : List of available avatar category data instance.
     */
    public List<PersonalAvatarData> getAvatarByCategory(String category) {
        return mPersonalAccountManagerInstance.getAvatarByCategory(category);
    }

    /**
     * @brief Method to change account avatar.
     * @param accountId : id of account.
     * @param avatarId : Avatar Id.
     * @return int : Status of operation.
     */
    @Override
    public int setAccountAvatar(int accountId, int avatarId) {
        return mPersonalAccountManagerInstance.setAccountAvatar(accountId, avatarId);
    }

    /**
     * @brief Method to change memory seat assigned to a account.
     * @param accountId : id of account.
     * @param memorySeatNumber : Memory seat number.
     * @return int : Status of operation.
     */
    @Override
    public int setAccountMemorySeat(int accountId, int memorySeatNumber) {
        return mPersonalAccountManagerInstance.setAccountMemorySeat(accountId, memorySeatNumber);
    }

    /**
     * @brief Method to change memory seat assigned to a account.
     * @param accountId : id of account.
     * @param memorySeatNumber : Memory seat number.
     */
    @Override
    public void changeAccountMemorySeat(int accountId, int memorySeatNumber) throws RemoteException {
        mPersonalAccountManagerInstance.changeAccountMemorySeat(accountId, memorySeatNumber);
    }

    /**
     * @brief Method to change memory seat assigned to a account through hard key.
     * @param accountId : id of account.
     * @param memorySeatNumber : Memory seat number.
     * @return int : Status of operation.
     */
    @Override
    public int setHardKeyMemorySeatToAccount(int accountId, int memorySeatNumber) throws RemoteException {
        return mPersonalAccountManagerInstance.setHardKeyMemorySeatToAccount(accountId, memorySeatNumber);
    }

    /**
     * @brief Method to change account name assigned to a account.
     * @param accountId : id of account.
     * @param newAccountName : Name of new account.
     * @return int : Status of operation.
     */
    @Override
    public int setAccountName(int accountId, String newAccountName) {
        return mPersonalAccountManagerInstance.setAccountName(accountId, newAccountName);
    }

    /**
     * @brief Method to change popup size assigned to a account.
     * @param accountId : id of account.
     * @param size : Size of welcome pop up size.
     * @return int : Status of operation.
     */
    @Override
    public int setAccountPopupSize(int accountId, int size) {
        return mPersonalAccountManagerInstance.setAccountPopupSize(accountId, size, OPERATION_TRUE);
    }

    /**
     * @brief Method to set account order.
     * @param accountOrder : List or account order.
     * @return int : Status of operation.
     */
    @Override
    public int setAccountOrder(List<String> accountOrder)  {
        return mPersonalAccountManagerInstance.setAccountOrder(accountOrder);
    }

    /**
     * @brief Method to switch to last active account.
     * @return int : Status of operation.
     */
    @Override
    public int switchToLastActiveAccount()  {
        return mPersonalAccountManagerInstance.switchToLastActiveAccount();
    }

    /**
     * @brief Method to get judgement state of driver distraction.
     * @return int : Judgement state of driver distraction.
     */
    @Override
    public int getDriverDistractionState() {
        return mPersonalAccountManagerInstance.getDriverDistractionState();
    }

    /**
     * @brief Interface to register tune knob service.
     */
    @Override
    public void tuneKnobRegisterService() {
        if (mExternalInputKeyServiceManager != null) {
            mExternalInputKeyServiceManager.setPersonalAccountHmiStatus(true);
            mExternalInputKeyServiceManager.registeringExternalKeyInputService();
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PERSONAL_ACCOUNT_SERVICE_INTERFACE_TUNE_KNOB_REGISTER_SUCCESS);
        } else {
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PERSONAL_ACCOUNT_SERVICE_INTERFACE_TUNE_KNOB_REGISTER_FAILED);
        }
    }

    /**
     * @brief Interface to unregister tune knob service.
     */
    @Override
    public void tuneKnobUnRegisterService() {
        if (mExternalInputKeyServiceManager != null) {
            mExternalInputKeyServiceManager.setPersonalAccountHmiStatus(false);
            mExternalInputKeyServiceManager.unRegisteringExternalKeyInputService();
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PERSONAL_ACCOUNT_SERVICE_INTERFACE_TUNE_KNOB_UNREGISTER_SUCCESS);
        } else {
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PERSONAL_ACCOUNT_SERVICE_INTERFACE_TUNE_KNOB_UNREGISTER_FAILED);
        }
    }

    /**
     * @brief Method to play bonk sound for driver distraction
     */
    @Override
    public void playBonkTone() {
        mPersonalAccountManagerInstance.playBonkTone();
    }

    /**
     * @brief This method request to play confirm tone after a key press.
     */
    @Override
    public void playKeyPressTone() {
        if (VehicleSettingManager.getInstance().isTouchScreenBeepEnabled()) {
            mPersonalAccountManagerInstance.playKeyPressTone();
        } else {
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PERSONAL_ACCOUNT_SERVICE_PLAY_KEYPRESS_TONE_TCH_SCREEN_BEEP_ENBLD_FALSE);
        }
    }

    /**
     * @brief Method to get vehicle model
     * @return int : vehicle model
     */
    @Override
    public int getVehicleModel() {
        return mPersonalAccountManagerInstance.getVehicleModel();
    }

    /**
     * @brief Method to set valet mode pin number
     * @param pinNumber : Valet mode pin number
     */
    @Override
    public void setValetModePinNumber(String pinNumber) {
        mPersonalAccountManagerInstance.setValetModePinNumber(pinNumber);
    }

    /**
     * @brief Method to get valet mode pin number
     * @return String : Valet mode pin number
     */
    @Override
    public String getValetModePinNumber() {
        return mPersonalAccountManagerInstance.getValetModePinNumber();
    }

    /**
     * @brief Method to activate valet mode
     * @return int : Status of operation
     */
    @Override
    public int activateValetMode() {
        return mPersonalAccountManagerInstance.activateValetMode();
    }

    /**
     * @brief Method to deactivate valet mode
     * @return int : Status of operation
     */
    @Override
    public int deactivateValetMode() {
        return mPersonalAccountManagerInstance.deactivateValetMode();
    }

    /**
     * @brief Method to get valet mode status
     * @return int : Status of valet mode
     */
    @Override
    public int valetModeStatus() {
        return mPersonalAccountManagerInstance.valetModeStatus();
    }

    /**
     * @brief Method to get account switch status
     * @return int : Status of account switch
     */
    @Override
    public int accountSwitchStatus() throws RemoteException {
        return mPersonalAccountManagerInstance.accountSwitchStatus();
    }

    /**
     * @brief Method to start timer
     */
    @Override
    public void startTimer() {
        mPersonalAccountManagerInstance.startTimer();
    }

    /**
     * @brief Method to get timer running status
     * @return int : Timer running status
     */
    @Override
    public int getTimerRunningStatus() {
        return mPersonalAccountManagerInstance.getTimerRunningStatus();
    }

    /**
     * @brief Method to get top activity
     * @return String : get top activity name
     */
    @Override
    public String getTopActivity() {
        return PersonalAccountScreenManager.getInstance().getTopActivity();
    }

    /**
     * @brief Method to get lastActiveProfileScreen
     * @return int : lastActiveProfileScreen
     */
    @Override
    public int getLastActiveProfileScreen() throws RemoteException {
        return mPersonalAccountManagerInstance.getLastActiveProfileScreen();
    }

    /**
     * @brief Method to set lastActiveProfileScreen
     * @param lastActiveProfileScreen : lastActiveProfileScreen
     */
    @Override
    public void setLastActiveProfileScreen(int lastActiveProfileScreen) throws RemoteException {
        mPersonalAccountManagerInstance.setLastActiveProfileScreen(lastActiveProfileScreen);
    }

    /**
     * @brief Interface to register back key service.
     */
    @Override
    public void backKeyRegisterService() {
        if (mExternalInputKeyServiceManager != null) {
            mExternalInputKeyServiceManager.setPersonalAccountHmiStatus(true);
            mExternalInputKeyServiceManager.registeringBackKeyInputService();
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PERSONAL_ACCOUNT_SERVICE_INTERFACE_BACK_KEY_REGISTER_SUCCESS);
        } else {
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PERSONAL_ACCOUNT_SERVICE_INTERFACE_BACK_KEY_REGISTER_FAILED);
        }
    }

    /**
     * @brief Interface to unregister back key service.
     */
    @Override
    public void backKeyUnRegisterService() {
        if (mExternalInputKeyServiceManager != null) {
            mExternalInputKeyServiceManager.setPersonalAccountHmiStatus(false);
            mExternalInputKeyServiceManager.unRegisteringBackKeyInputService();
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PERSONAL_ACCOUNT_SERVICE_INTERFACE_BACK_KEY_UNREGISTER_SUCCESS);
        } else {
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PERSONAL_ACCOUNT_SERVICE_INTERFACE_BACK_KEY_UNREGISTER_FAILED);
        }
    }

    /**
     * @brief get the current account name
     * @return name
     * @throws RemoteException exception throwing
     */
    @Override
    public String getCurrentCpaAccountName() throws RemoteException {
        return mPersonalAccountManagerInstance.getCurrentCpaAccountName();
    }

    @Override
    public boolean getCloudConnectionStatus() throws RemoteException {
        return mPersonalAccountManagerInstance.getCloudConnectionStatus();
    }


    /**
     * @brief Method is called to get memory seat feature availability
     * @param vehicleModel : vehicle model
     * @return boolean : Returns memory seat availability
     */
    @Override
    public boolean getMemorySeatProxiAvailability(int vehicleModel) {
        return mPersonalAccountManagerInstance.getMemorySeatAvailability(vehicleModel);
    }

    /**
     * @brief Method is called to get avatar shape square
     * @return boolean : avatar shape square or not
     * @throws RemoteException exception throwing
     */
    @Override
    public boolean isAvatarShapeSquare() throws RemoteException {
        return mPersonalAccountManagerInstance.getAvatarShapeFromXMl();
    }

    /**
     * @brief Method to notify an event top service
     * @param eventType : Event type
     */
    @Override
    public void notifyAppEvent(int eventType) {
        mPersonalAccountManagerInstance.notifyAppEvent(eventType);
    }

    /**
     * @brief Method to check hmi is connected to service
     * @param connection : connection status
     * @throws RemoteException exception throwing
     */
    @Override
    public void setHmiIsConnected(boolean connection) throws RemoteException {
        mPersonalAccountManagerInstance.setHmiIsConnected(connection);
    }
}
