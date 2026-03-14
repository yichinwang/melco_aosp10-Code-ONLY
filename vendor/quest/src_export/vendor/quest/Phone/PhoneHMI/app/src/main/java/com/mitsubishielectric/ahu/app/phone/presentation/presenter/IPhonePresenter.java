/**
 * @file      IPhonePresenter.java
 * @brief     Interface presenter for bind view and service
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Karthika K S
 */

package com.mitsubishielectric.ahu.app.phone.presentation.presenter;

import android.content.Context;
import android.content.Intent;

import com.mitsubishielectric.ahu.app.phone.presentation.view.IContactInfoCloseDialogue;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IDialogDismissListener;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IPhoneView;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IProjectionStatusChange;

import java.util.ArrayList;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @brief This is an Interface presenter class used to bind the View with the phone service.
 */
public interface IPhonePresenter {
    /**
     * @brief This method for initializing PhonePresenter.
     */
    void initialize(Context context);

    /**
     * Method to de-initialize PhonePresenter
     */
    void deInitialize(Context context);


    /**
     * @brief This method is to add the view.
     * @param recentsView : View class reference
     */
    void addView(IPhoneView recentsView);

    /**
     * @brief This method is to remove the view.
     * @param recentsView : View class object to be removed
     */
    void removeView(IPhoneView recentsView);

    /**
     * @brief Function used to add listener from connected device.
     */
    void addListener();

    /**
     * @brief Function used to remove listener from connected device.
     */
    void removeListener();

    /**
     * @brief Method to register tune scroll knob key.
     */
    void registerTuneScrollKnobKey();

    /**
     * @brief Method to unregister tune scroll knob key.
     */
    void unregisterTuneScrollKnobKey();

    /**
     * @brief This method is used to stop voice recognition
     */
    void stopVoiceRecognition();

    /**
     * @brief Overridden function used to set the popups list.
     * @param popupList : Contains the popup list
     */
    void setPopupList(ConcurrentHashMap<Integer, Integer> popupList);

    /**
     * @brief Overridden function used to get popups list.
     * @return ConcurrentHashMap&lt;Integer, Integer&gt; : Returns the popup list.
     */
    ConcurrentHashMap<Integer, Integer> getPopupList();

    /**
     * @brief Overridden function used to check and clear the popup Id from popup list.
     * @param popupId : Contains the popup Id which needs to be clear
     * @param receiptNumber : Contains the popup receipt number.
     */
    void clearPopupId(int popupId, int receiptNumber);

    /**
     * @brief Method to reset the auto connection.
     */
    void resetAutoConnection();

    /**
     * @brief Method to notify when phone screen is visible
     */
    void onPhoneScreenVisible();

    /**
     * @brief Method to set when phone module is visible
     * @param status : status of phone module
     */
    void setPhoneModuleActiveStatus(boolean status);

    /**
     * @brief Method to get phone screen is visible
     * @return boolean : Phone active status
     */
    boolean getPhoneModuleActiveStatus();

    /**
     * @brief Method to set when DM screen is visible
     * @param status : status of DM screen
     */
    void setDmScreenActiveStatus(boolean status);

    /**
     * @brief Function used to get DM screen visible statuss.
     * @return boolean : DM screen active status
     */
    boolean getDmScreenActiveStatus();

    /**
     * @brief Method to notify when phone screen is hidden
     */
    void onPhoneScreenHidden();

    /**
     * @brief Method to show device manager
     */
    void showDeviceManager();

    /**
     * @brief Method used to set the last viewed tab id.
     * @param lastViewedTabId : Last viewed tab id.
     */
    void setLastViewedTab(int lastViewedTabId);

    /**
     * @brief Method used to get the last viewed tab id.
     * @return int : return last viewed tab id.
     */
    int getLastViewedTab();

    /**
     * @brief Method to add projection status change
     * @param iProjectionStatusChange : interface to add.
     */
    void addProjectionStatusChangedListener(IProjectionStatusChange iProjectionStatusChange);

    /**
     * @brief Method used to set module switch happened or not.
     * @param isModuleSwitch : Module switch happened or not.
     */
    void setIsModuleSwitch(boolean isModuleSwitch);

    /**
     * @brief Method used to get module switch or not.
     * @return boolean : return Module switch or not.
     */
    boolean getIsModuleSwitch();

    /**
     * @brief Method used to set highlighted module package name.
     * @param highlightedModulePackage : Highlighted module package name.
     */
    void setHighlightedModulePackageName(String highlightedModulePackage);

    /**
     * @brief Method used to get highlighted module package name.
     * @return String: return highlighted module package name.
     */
    String getHighlightedModulePackageName();

    /**
     * @brief Function used to get shortcut activity up status.
     * @return boolean: activity active status
     */
    boolean getShortcutActivityStatus();

    /**
     * @brief Function used to get shortcut activity up status.
     * @param shortcutActivityStatus : status of shortcut activity.
     */
    void setShortcutActivityStatus(boolean shortcutActivityStatus);

    /**
     * @brief Function used to get intent received from other modules.
     * @param intent : Instance of intent.
     */
    default void onBroadcastReceived(Intent intent) {
        //Do Nothing
    }

    /**
     * @brief Method used to add the instance of IDialogDismissListener
     * @param dialogDismissListener : Instance of listener.
     */
    void setDialogDismissListener(IDialogDismissListener dialogDismissListener);

    /**
     * @brief Method used to remove the instance of IDialogDismissListener
     * @param dialogDismissListener : Instance of listener.
     */
    void removeDialogDismissListener(IDialogDismissListener dialogDismissListener);

    /**
     * @brief Method used to get the instance of IDialogDismissListener
     * @return ArrayList : Return instance of IDialogDismissListener
     */
    ArrayList<IDialogDismissListener> getDialogDismissListener();

    /**
     * @brief Function used to set highlight for menubar icon
     * @param packageName : indicates the package name
     */
    default void setHighlightForMenuBar(String packageName) {
        //Do Nothing
    }

    /**
     * @brief Function used to dismiss dialog fragment
     */
    void dismissDialogFragment();

    /**
     * @brief Function used to dismiss ContactListFragmentWithConstantSearch
     */
    void dismissContactListFragmentWithConstantSearch();

    /**
     * @brief Method used to add the instance of contactInfoCloseDialogue
     * @param contactInfoCloseDialogue : Instance of listener.
     */
    void setContactListFragmentWithConstantSearch(IContactInfoCloseDialogue contactInfoCloseDialogue);

    /**
     * @brief Method used to remove the instance of contactInfoCloseDialogue
     * @param contactInfoCloseDialogue : Instance of listener.
     */
    void removeContactListFragmentWithConstantSearch(IContactInfoCloseDialogue contactInfoCloseDialogue);

    /**
     * @brief Method used to get the instance of contactInfoCloseDialogue
     * @return ArrayList : Return instance of contactInfoCloseDialogue
     */
    ArrayList<IContactInfoCloseDialogue> getContactListFragmentWithConstantSearch();

    /**
     * @brief Method used to highlight APP menu
     * @param context : Current context.
     */
    void highlightAppMenuBarIcon(Context context);

    /**
     * @brief Method to set APP menu highlight status
     * @param isAppHighlighted : represent the highlight status.
     */
    void setAppMenuHighlightStatus(boolean isAppHighlighted);

    /**
     * @brief Method used to get APP menu highlight status
     * @return Boolean : true,if APP menu highlighted.
     */
    boolean isAppMenuHighlighted();

    /**
     * @brief Method used to get highlighted module package name
     * @return Boolean : true,if fake highlight already set
     */
    boolean isFakeHighlightSet();

    /**
     * @brief Method used to store highlighted menu bar
     * @param isSet : true,If fake highlight already set
     */
    void setFakeHighlightFlag(boolean isSet);

    /**
     * @brief Method to store last module details
     * @param packageName : last module package name
     */
    void storeLastModuleDetails(String packageName);

    /**
     * @brief Method used to store highlighted menu bar
     * @param packageName : Highlighted module package name
     */
    void setMenuBarHighlightPackage(String packageName);

    /**
     * @brief Method used to get highlighted module package name
     * @return String : Return package name
     */
    String getMenuBarHighlightPackage();

    /**
     * @brief Method used to reset APP menu highlight flags
     */
    void resetAppMenuHighlightFlags();

    /**
     * @brief Method used to remove APP menu highlight
     * @param context : Current context
     */
    void removeAppMenuHighlight(Context context);

    /**
     * @brief Method used to set Back button Launch Package name
     * @param packageName : Back button launch package name
     */
    void setBackButtonLaunchPackage(String packageName);

    /**
     * @brief Method used to get Back button Launch Package name
     * @return String: return back button launch package name
     */
    String getBackButtonLaunchPackage();

    /**
     * @brief Method used to highlight Menubar icon for PU1274
     * @param context : Current context.
     * @param launchAction : Variable to check whether CP/AA shortcut or Appdrawer click
     */
    void highlightAppMenuBarIconForPU1274(Context context, String launchAction);

    /**
     * @brief Method used to store DeviceManager active status list
     * @param status : true if Device Manager created, false if it is destroyed
     * @param deviceListInstance : stores the device details fragment details
     */
    void storeDmActiveStatusList(boolean status, String deviceListInstance);

    /**
     * @brief Method used to get DeviceManager foreground status
     * @return boolean : true if DM is in foreground else false
     */
    boolean getDmInForegroundStatus();
}
