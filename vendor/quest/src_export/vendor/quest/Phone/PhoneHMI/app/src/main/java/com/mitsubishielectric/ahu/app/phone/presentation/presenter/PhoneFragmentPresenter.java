/**
 * @file      PhoneFragmentPresenter.java
 * @brief     Presenter class which passes device details
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Karthika K S
 */

package com.mitsubishielectric.ahu.app.phone.presentation.presenter;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.app.phone.PhoneMainActivity;
import com.mitsubishielectric.ahu.app.phone.PhoneMenuBarSupport;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.domain.model.IPhoneModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.PhoneBaseModel;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IContactInfoCloseDialogue;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IDialogDismissListener;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IPhoneView;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IProjectionStatusChange;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @brief This class is a presenter class used to initialise device.
 */
public class PhoneFragmentPresenter implements IPhonePresenter, IPhoneModel.IInitializeFinished,
        IPhoneModel.ISwitchPhoneTab, IPhoneModel.IConnectionChange,
        IPhoneModel.IVoiceRecognitionChange {

    /**
     * Static instance of PhoneFragmentPresenter.
     */
    private static IPhonePresenter sInstance = null;

    /**
     * Repeating text in trace log.
     */
    private static final String LOG_MSG_PHONE_VIEW_IS_NULL = "IPhoneView is null";

    /**
     * instance of Cyclic Log
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * Store value to check whether module switch happens or not.
     */
    private Boolean mModuleSwitch = false;

    /**
     * Store highlighted module package name.
     */
    private String mHighlightedModulePackageName;

    /**
     * Store application to be launched while pressing back button.
     */
    private String mBackButtonLaunchPackage;

    /**
     * Model instance of Phone
     */
    private final IPhoneModel mPhoneModel;

    /**
     * List of IPhoneView.
     */
    private final List<IPhoneView> mPhoneViewList;

    /**
     * Instance of Iterator.
     */
    private Iterator<IPhoneView> mIterator;

    /**
     * Instance of IProjectionStatusChange interface
     */
    private IProjectionStatusChange mIProjectionStatusChange;

    /**
     * Instance of IContactInfoCloseDialogue interface
     */
    private ArrayList<IContactInfoCloseDialogue> mContactInfoCloseDialogue = new ArrayList<>();

    /**
     * Array list to store Device Manager active status list
     */
    private ArrayList<String> mDmActiveStatusList = new ArrayList<>();

    /**
     * instance of IDialogDismissListener
     */
    private ArrayList<IDialogDismissListener> mDialogDismissListener = new ArrayList<>();

    /**
     * variable to check APP menu Highlighted
     */
    private boolean mAppHighlighted = false;

    /**
     * Boolean Instance to store highlighted menu package name.
     */
    private String mMenuHighlighted = null;

    /**
     * Boolean Instance to identify fake highlight already set by other modules.
     */
    private boolean mFakeHighlightSet = false;


    /**
     * @brief Constructor used to set deviceDetails presenter object.
     */
    private PhoneFragmentPresenter() {
        mPhoneViewList = new ArrayList<>();
        mPhoneModel = PhoneBaseModel.getInstance();
        setListener();
    }

    /**
     * @brief Method used to set Listener.
     */
    private void setListener() {
        TraceLog.entryLog();
        mPhoneModel.setInitializeFinishedListener(this);
        mPhoneModel.setDeviceDataStatusChangeListener(this);
        mPhoneModel.setPhonePresenter(this);
        mPhoneModel.setVrStatusChangeListener(this);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for singleton class creation.
     */
    public static synchronized IPhonePresenter getInstance() {
        TraceLog.entryLog();
        if (sInstance == null) {
            sInstance = new PhoneFragmentPresenter();
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Instance already exist");
            sLogUtility.info(PhoneHmiLogIds.PHONE_FRAGMNENT_PRESENTER_GET_INSTANCE_INSTANCE_EXIST,
                    "Instance already exist");
        }
        TraceLog.exitLog();
        return sInstance;
    }

    /**
     * @brief Overridden function used to initialize the phone model.
     * @param context : Object of context
     */
    @Override
    public void initialize(Context context) {
        TraceLog.entryLog();
        if (mPhoneModel != null) {
            mPhoneModel.initialize(context);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to de initialize the phone model.
     * @param context : Object of context
     */
    @Override
    public void deInitialize(Context context) {
        TraceLog.entryLog();
        if (mPhoneModel != null) {
            mPhoneModel.deInitialize(context);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief The method is to add the view.
     * @param phoneView : View class reference.
     */
    @Override
    public void addView(IPhoneView phoneView) {
        TraceLog.entryLog();
        /* Fix for 111986 */
        if (phoneView != null && !mPhoneViewList.contains(phoneView)) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, phoneView.toString());
            sLogUtility.info(PhoneHmiLogIds.PFP_AV_IPHONE_VIEW_ADDED, phoneView.toString());
            mPhoneViewList.add(phoneView); /* Fix for 111986 */
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_PHONE_VIEW_IS_NULL);
            sLogUtility.warn(PhoneHmiLogIds.PFP_AV_IPHONE_VIEW_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief The method is to remove the view.
     * @param phoneView : View class object to be removed.
     */
    @Override
    public void removeView(IPhoneView phoneView) {
        TraceLog.entryLog();

        if (phoneView != null) {
            mPhoneViewList.remove(phoneView);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_PHONE_VIEW_IS_NULL);
            sLogUtility.warn(PhoneHmiLogIds.PFP_RV_IPHONE_VIEW_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to add listener of CallbackManager.
     */
    @Override
    public void addListener() {
        TraceLog.entryLog();
        mPhoneModel.addListener();
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to remove listener of CallbackManager.
     */
    @Override
    public void removeListener() {
        TraceLog.entryLog();
        mPhoneModel.removeListener();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to register tune scroll knob key.
     */
    @Override
    public void registerTuneScrollKnobKey() {
        TraceLog.entryLog();
        mPhoneModel.registerTuneScrollKnobKey();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to unregister tune scroll knob key.
     */
    @Override
    public void unregisterTuneScrollKnobKey() {
        TraceLog.entryLog();
        mPhoneModel.unregisterTuneScrollKnobKey();
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to stop voice recognition
     */
    @Override
    public void stopVoiceRecognition() {
        TraceLog.entryLog();
        mPhoneModel.stopVoiceRecognition();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify when phone screen is shown
     */
    @Override
    public void onPhoneScreenVisible() {
        TraceLog.entryLog();
        mPhoneModel.setPhoneDisplayStatus(PhoneConstants.PhoneDisplayState.SHOW);
        sLogUtility.info(PhoneHmiLogIds.PHONE_FRAG_PRESENTER_PHONE_SCREEN_VISIBLE);
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to set module up status.
     * @param status : status of phone module.
     */
    @Override
    public void setPhoneModuleActiveStatus(boolean status) {
        sLogUtility.info(PhoneHmiLogIds.PHONE_FRAG_PRESENTER_SET_PHONE_MODULE_UP, status);
        mPhoneModel.setPhoneModuleActiveStatus(status);
    }

    /**
     * @brief Function used to get module up status.
     * @return boolean : Phone active status
     */
    @Override
    public boolean getPhoneModuleActiveStatus() {
        return mPhoneModel.getPhoneModuleActiveStatus();
    }

    /**
     * @brief Function used to set dispaly status of DM screen.
     * @param status : status of DM screen.
     */
    @Override
    public void setDmScreenActiveStatus(boolean status) {
        sLogUtility.info(PhoneHmiLogIds.PHONE_FRAG_PRESENTER_SET_DM_ACTIVE_STATUS, status);
        mPhoneModel.setDmScreenActiveStatus(status);
    }

    /**
     * @brief Function used to get DM screen visible status.
     * @return boolean : DM screen active status
     */
    @Override
    public boolean getDmScreenActiveStatus() {
        return mPhoneModel.getDmScreenActiveStatus();
    }

    /**
     * @brief Method to notify when phone screen is hidden
     */
    @Override
    public void onPhoneScreenHidden() {
        TraceLog.entryLog();
        mPhoneModel.setPhoneDisplayStatus(PhoneConstants.PhoneDisplayState.HIDE);
        sLogUtility.info(PhoneHmiLogIds.PHONE_FRAG_PRESENTER_PHONE_SCREEN_HIDDEN);
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden Method to show device manager
     */
    @Override
    public void showDeviceManager() {
        TraceLog.entryLog();
        mIterator = mPhoneViewList.iterator();
        while (mIterator.hasNext()) {
            IPhoneView phoneView = mIterator.next();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PhoneView " + phoneView);
            if (phoneView != null) {
                phoneView.showDeviceManager();
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_PHONE_VIEW_IS_NULL);
                sLogUtility.warn(PhoneHmiLogIds.PFP_SDM_IPHONE_VIEW_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to set highlight for menubar icon
     * @param packageName : indicates the package name
     */
    @Override
    public void setHighlightForMenuBar(String packageName) {
        TraceLog.entryLog();
        if (mPhoneViewList != null) {
            mIterator = mPhoneViewList.iterator();
            while (mIterator.hasNext()) {
                IPhoneView phoneView = mIterator.next();
                if (phoneView != null) {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PFP:setHighlightForMenuBar Req");
                    sLogUtility.info(PhoneHmiLogIds.PFP_MENUBAR_HGLT_REQUESTED);
                    phoneView.setAndHighlightMenuBar(packageName);
                } else {
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_PHONE_VIEW_IS_NULL);
                    sLogUtility.warn(PhoneHmiLogIds.PFP_SMH_IPHONE_VIEW_NULL);
                }
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_PHONE_VIEW_IS_NULL);
            sLogUtility.warn(PhoneHmiLogIds.PFP_PHONEVIEWLIST_IS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to dismiss dialog fragment
     */
    @Override
    public void dismissDialogFragment() {
        TraceLog.entryLog();
        if (mDialogDismissListener != null
                && !mDialogDismissListener.isEmpty()) {
            for (IDialogDismissListener dialogDismissListener : mDialogDismissListener) {
                if (dialogDismissListener != null) {
                    dialogDismissListener.dismissDialogFragment();
                } else {
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "DialogListener null");
                    sLogUtility.warn(PhoneHmiLogIds.PF_SHOWDEVICEDETALS_DIALOG_LISTENER_IS_NULL);
                }
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "dialogDismissListenerArrayList"
                    + " null or empty");
            sLogUtility.warn(PhoneHmiLogIds.PF_SHOWDEVICEDETALS_ARRAY_LIST_NULL_OR_EMPTY);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to dismiss ContactListFragmentWithConstantSearch
     */
    @Override
    public void dismissContactListFragmentWithConstantSearch() {
        TraceLog.entryLog();
        if (mContactInfoCloseDialogue != null
                && !mContactInfoCloseDialogue.isEmpty()) {
            for (IContactInfoCloseDialogue contactInfoCloseDialogue : mContactInfoCloseDialogue) {
                if (contactInfoCloseDialogue != null) {
                    contactInfoCloseDialogue.removeContactListFragmentWithConstantSearch();
                } else {
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "ContactInfoCloseDialogue null");
                    sLogUtility.warn(PhoneHmiLogIds.PFP_CONTACT_INFO_CLOSE_DIALOG_LISTENER_IS_NULL);
                }
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mContactInfoCloseDialogue null");
            sLogUtility.warn(PhoneHmiLogIds.PFP_CONTACT_INFO_CLOSE_DIALOG_ARRAY_IS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set the last viewed tab id.
     * @param lastViewedTabId : Last viewed tab id.
     */
    @Override
    public void setLastViewedTab(int lastViewedTabId) {
        mPhoneModel.setLastViewedTab(lastViewedTabId);
    }

    /**
     * @brief Method used to get the last viewed tab id.
     * @return int : return last viewed tab id.
     */
    @Override
    public int getLastViewedTab() {
        return mPhoneModel.getLastViewedTab();
    }

    /**
     * @brief Method to add projection status change
     * @param iProjectionStatusChange : interface to add.
     */
    @Override
    public void addProjectionStatusChangedListener(IProjectionStatusChange iProjectionStatusChange) {
        TraceLog.entryLog();
        mIProjectionStatusChange = iProjectionStatusChange;
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set whether module is switched or not.
     * @param isModuleSwitch : value for whether module is switched or not.
     */
    @Override
    public void setIsModuleSwitch(boolean isModuleSwitch) {
        sLogUtility.info(PhoneHmiLogIds.PH_PFP_ON_SET_IS_MODULE_SWITCH, isModuleSwitch);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Set_IsModuleSwitch : "
                + isModuleSwitch);
        mModuleSwitch = isModuleSwitch;
        handleDeviceManagerPopup(isModuleSwitch);
    }

    /**
     * @brief Method used to get the value whether module switched or not.
     * @return boolean: return value whether module switched or not.
     */
    @Override
    public boolean getIsModuleSwitch() {
        sLogUtility.info(PhoneHmiLogIds.PH_PFP_ON_GET_IS_MODULE_SWITCH, mModuleSwitch);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Get_IsModuleSwitch : "
                + mModuleSwitch);
        return mModuleSwitch;
    }

    /**
     * @brief Method used to set highlighted module package name.
     * @param highlightedModulePackage : Highlighted module package name.
     */
    @Override
    public void setHighlightedModulePackageName(String highlightedModulePackage) {
        sLogUtility.info(PhoneHmiLogIds.PH_PFP_ON_SET_LAST_MODULE_PACKAGE_NAME, highlightedModulePackage);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Set_HighlightedModulePackage: "
                + highlightedModulePackage);
        mHighlightedModulePackageName = highlightedModulePackage;
    }

    /**
     * @brief Method used to get highlighted module package name.
     * @return String: return highlighted module package name.
     */
    @Override
    public String getHighlightedModulePackageName() {
        sLogUtility.info(PhoneHmiLogIds.PH_PFP_ON_GET_LAST_MODULE_PACKAGE_NAME,
                mHighlightedModulePackageName);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Get_HighlightedModulePackage: "
                + mHighlightedModulePackageName);
        return mHighlightedModulePackageName;
    }

    /**
     * @brief Function used to get shortcut activity up status.
     */
    @Override
    public boolean getShortcutActivityStatus() {
        return mPhoneModel.getShortcutActivityStatus();
    }

    /**
     * @brief Function used to get shortcut activity up status.
     * @param shortcutActivityStatus : status of shortcut activity.
     */
    @Override
    public void setShortcutActivityStatus(boolean shortcutActivityStatus) {
        TraceLog.entryLog();
        mPhoneModel.setShortcutActivityStatus(shortcutActivityStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to get intent received from other modules.
     * @param intent : Instance of intent.
     */
    @Override
    public void onBroadcastReceived(Intent intent) {
        TraceLog.entryLog();
        mIterator = mPhoneViewList.iterator();
        while (mIterator.hasNext()) {
            IPhoneView phoneView = mIterator.next();
            if (phoneView != null) {
                phoneView.onBroadcastReceived(intent);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_PHONE_VIEW_IS_NULL);
                sLogUtility.warn(PhoneHmiLogIds.PFP_OBR_IPHONE_VIEW_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to load the phone view.
     */
    @Override
    public void onBindSuccess() {
        TraceLog.entryLog();
        mIterator = mPhoneViewList.iterator();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PhoneView size " + mPhoneViewList.size());
        sLogUtility.info(PhoneHmiLogIds.PH_PFP_ON_BIND_SUCESS, mPhoneViewList.size());
        while (mIterator.hasNext()) {
            IPhoneView phoneView = mIterator.next();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PhoneView " + phoneView);
            sLogUtility.info(PhoneHmiLogIds.PH_PFP_ON_BIND_SUCESS_VIEW, "View " + phoneView);
            if (phoneView != null) {
                phoneView.loadScreen();
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_PHONE_VIEW_IS_NULL);
                sLogUtility.warn(PhoneHmiLogIds.PFP_OBS_IPHONE_VIEW_NULL);
            }
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to set service reference.
     */
    @Override
    public void onRebindSuccess() {
        TraceLog.entryLog();
        if (mPhoneViewList != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PhoneView size " + mPhoneViewList.size());
            sLogUtility.info(PhoneHmiLogIds.PH_PFP_ON_BIND_SUCESS, mPhoneViewList.size());

            mIterator = mPhoneViewList.iterator();
            while (mIterator.hasNext()) {
                IPhoneView phoneView = mIterator.next();
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PhoneView " + phoneView);
                sLogUtility.info(PhoneHmiLogIds.PH_PFP_ON_BIND_SUCESS_VIEW, "View " + phoneView);
                if (phoneView != null) {
                    phoneView.loadScreenOnRebind();
                } else {
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_PHONE_VIEW_IS_NULL);
                    sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL);
                }
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_PHONE_VIEW_IS_NULL);
            sLogUtility.warn(PhoneHmiLogIds.PFP_PHONEVIEWLIST_IS_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to handle device disconnection.
     * @param deviceId : Id of a particular device.
     */
    @Override
    public void onDisconnected(@NonNull String deviceId) {
        TraceLog.entryLog();

        mIterator = mPhoneViewList.iterator();
        while (mIterator.hasNext()) {
            IPhoneView phoneView = mIterator.next();
            if (phoneView != null) {
                phoneView.onDisconnected(deviceId);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_PHONE_VIEW_IS_NULL);
                sLogUtility.warn(PhoneHmiLogIds.PFP_OD_IPHONE_VIEW_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to handle device connection.
     */
    @Override
    public void onConnected() {
        TraceLog.entryLog();

        mIterator = mPhoneViewList.iterator();
        while (mIterator.hasNext()) {
            IPhoneView phoneView = mIterator.next();
            if (phoneView != null) {
                phoneView.onConnected();
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_PHONE_VIEW_IS_NULL);
                sLogUtility.warn(PhoneHmiLogIds.PFP_OC_IPHONE_VIEW_NULL);
            }
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to handle tab enable and disable states.
     */
    @Override
    public void changeTabEnableStatus() {
        TraceLog.entryLog();

        mIterator = mPhoneViewList.iterator();
        while (mIterator.hasNext()) {
            IPhoneView phoneView = mIterator.next();
            if (phoneView != null) {
                phoneView.changeTabEnableStatus();
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_PHONE_VIEW_IS_NULL);
                sLogUtility.warn(PhoneHmiLogIds.PFP_CTES_IPHONE_VIEW_NULL);
            }
        }

        TraceLog.exitLog();
    }

    /**
     * @brief This method will be invoked when Projection connection status change is received
     *        from Device manager service.
     * @param deviceId : Device address.
     * @param projectionStatus : Projection status.
     * @param profileType : Type of Projection used.
     */
    @Override
    public void onProjectionConnectionStatusChanged(String deviceId, int projectionStatus, int profileType) {
        TraceLog.entryLog();
        if (mIProjectionStatusChange != null) {
            mIProjectionStatusChange.onProjectionConnectionStatusChanged(deviceId, projectionStatus, profileType);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to switch to call tab.
     *
     * @param callDataList : Contains the call detail list
     */
    @Override
    public void switchToCallTab(List<CallData> callDataList) {
        TraceLog.entryLog();
        mIterator = mPhoneViewList.iterator();
        while (mIterator.hasNext()) {
            IPhoneView phoneView = mIterator.next();
            if (phoneView != null) {
                if (callDataList != null && !callDataList.isEmpty()) {
                    phoneView.switchToCallTab(callDataList);
                } else {
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                            "callDataList value is null or empty");
                    sLogUtility.warn(PhoneHmiLogIds.PFP_STCT_CALLDATA_LIST_VALUE_NULL_OR_EMPTY);
                }
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_PHONE_VIEW_IS_NULL);
                sLogUtility.warn(PhoneHmiLogIds.PFP_STCT_IPHONE_VIEW_NULL);
            }
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to enable shortcut calls.
     * @param deviceId : Contains device id
     */
    @Override
    public void isShortcutEnable(String deviceId) {
        TraceLog.entryLog();
        mIterator = mPhoneViewList.iterator();
        while (mIterator.hasNext()) {
            IPhoneView phoneView = mIterator.next();
            if (phoneView != null) {
                phoneView.isShortcutEnable(deviceId);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_PHONE_VIEW_IS_NULL);
                sLogUtility.warn(PhoneHmiLogIds.PFP_ISE_IPHONE_VIEW_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to reset the phone tab.
     */
    @Override
    public void resetPhoneTab() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PFP Entering resetPhoneTab");
        sLogUtility.info(PhoneHmiLogIds.PFP_RESET_PHONE_TAB_ENTRY);
        mIterator = mPhoneViewList.iterator();
        while (mIterator.hasNext()) {
            IPhoneView phoneView = mIterator.next();
            if (phoneView != null) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        " phoneView.resetPhoneTab() called in resetPhoneTab, phonefragmentpresenter");
                phoneView.resetPhoneTab();
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_PHONE_VIEW_IS_NULL);
                sLogUtility.warn(PhoneHmiLogIds.PFP_RPT_IPHONE_VIEW_NULL);
            }
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method used to send incoming call status to the view.
     * @param callData : Contains the Incoming call details
     * @param incomingStatus : Contains the call status used to check whether it is an Incoming call
     */
    @Override
    public void incomingCallStatusChanged(CallData callData, boolean incomingStatus) {
        TraceLog.entryLog();

        mIterator = mPhoneViewList.iterator();
        while (mIterator.hasNext()) {
            IPhoneView phoneView = mIterator.next();
            if (phoneView != null) {
                phoneView.incomingCallStatusChanged(callData, incomingStatus);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_PHONE_VIEW_IS_NULL);
                sLogUtility.warn(PhoneHmiLogIds.PFP_ICSC_IPHONE_VIEW_NULL);
            }
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Overridden method to notify voice recognition status
     * @param vrStatus : Voice recognition status.1 if voice recognition starts else 0.
     */
    @Override
    public void voiceRecognitionStatusChanged(@PhoneHmiConstants.VoiceRecognition int vrStatus) {
        TraceLog.entryLog();
        mIterator = mPhoneViewList.iterator();
        while (mIterator.hasNext()) {
            IPhoneView phoneView = mIterator.next();
            if (phoneView != null) {
                phoneView.voiceRecognitionStatusChanged(vrStatus);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_PHONE_VIEW_IS_NULL);
                sLogUtility.warn(PhoneHmiLogIds.PFP_VRSC_IPHONE_VIEW_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to set the popups list.
     * @param popupList : Contains the popup list
     */
    @Override
    public void setPopupList(ConcurrentHashMap<Integer, Integer> popupList) {
        TraceLog.entryLog();
        mPhoneModel.setPopupList(popupList);
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to get popups list.
     * @return ConcurrentHashMap&lt;Integer, Integer&gt; : Returns the popup list.
     */
    @Override
    public ConcurrentHashMap<Integer, Integer> getPopupList() {
        return mPhoneModel.getPopupList();
    }

    /**
     * @brief Overridden function used to check and clear the popup Id from popup list.
     * @param popupId : Contains the popup Id which needs to be clear
     * @param receiptNumber : Contains the popup receipt number.
     */
    @Override
    public void clearPopupId(int popupId, int receiptNumber) {
        TraceLog.entryLog();
        mPhoneModel.clearPopupId(popupId, receiptNumber);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to reset the auto connection.
     */
    @Override
    public void resetAutoConnection() {
        TraceLog.entryLog();
        mPhoneModel.resetAutoConnection();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle device manager popup
     * @param showStatus : represent the screen device manager popup status.
     */
    private void handleDeviceManagerPopup(boolean showStatus) {
        TraceLog.entryLog();
        if (mPhoneViewList != null) {
            mIterator = mPhoneViewList.iterator();
            while (mIterator.hasNext()) {
                IPhoneView phoneView = mIterator.next();
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PhoneView " + phoneView);
                if (phoneView != null) {
                    // CACAQ-11345 : Inorder to track the DM popup loaded
                    // for other module in 7 variants
                    phoneView.handleDeviceManagerPopup(showStatus);
                } else {
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_PHONE_VIEW_IS_NULL);
                    sLogUtility.warn(PhoneHmiLogIds.PFP_SDM_IPHONE_VIEW_NULL);
                }
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_PHONE_VIEW_IS_NULL);
            sLogUtility.warn(PhoneHmiLogIds.PFP_PHONEVIEWLIST_IS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to add the instance of IDialogDismissListener
     * @param dialogDismissListener : Instance of listener.
     */
    @Override
    public void setDialogDismissListener(IDialogDismissListener dialogDismissListener) {
        if (dialogDismissListener != null && mDialogDismissListener != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "setDialogDismissListener "
                    + dialogDismissListener.toString());
            sLogUtility.info(PhoneHmiLogIds.PFP_SET_DIALOG_DISMISS_LISTENER, dialogDismissListener.toString());
            mDialogDismissListener.add(dialogDismissListener);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "setDialogDismissListener null");
            sLogUtility.warn(PhoneHmiLogIds.PFP_SET_DIALOG_DISMISS_LISTENER_NULL);
        }
    }

    /**
     * @brief Method used to remove the instance of IDialogDismissListener
     * @param dialogDismissListener : Instance of listener.
     */
    @Override
    public void removeDialogDismissListener(IDialogDismissListener dialogDismissListener) {
        if (dialogDismissListener != null && mDialogDismissListener != null) {
            mDialogDismissListener.remove(dialogDismissListener);
            sLogUtility.info(PhoneHmiLogIds.PFP_REMOVE_DIALOG_DISMISS_LISTENER, dialogDismissListener.toString());
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "IDialogDismissListener not removed");
            sLogUtility.warn(PhoneHmiLogIds.PFP_DIALOG_DISMISS_LISTENER_NOT_REMOVED);
        }
    }

    /**
     * @brief Method used to get the instance of IDialogDismissListener
     * @return ArrayList : Return instance of IDialogDismissListener
     */
    @Override
    public ArrayList<IDialogDismissListener> getDialogDismissListener() {
        return new ArrayList<>(mDialogDismissListener);
    }

    /**
     * @brief Method used to add the instance of IContactInfoCloseDialogue
     * @param contactInfoCloseDialogue : Instance of listener.
     */
    @Override
    public void setContactListFragmentWithConstantSearch(IContactInfoCloseDialogue contactInfoCloseDialogue) {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Entering setContactListFragmentWithConstantSearch");
        if (contactInfoCloseDialogue != null && mContactInfoCloseDialogue != null) {
            mContactInfoCloseDialogue.add(contactInfoCloseDialogue);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "ContactInfoCloseDialogue is null");
            sLogUtility.warn(PhoneHmiLogIds.PFP_SET_CONTACT_INFO_CLOSE_LISTENER_IS_NULL);
        }
    }

    /**
     * @brief Method used to remove the instance of IContactInfoCloseDialogue
     * @param contactInfoCloseDialogue : Instance of listener.
     */
    @Override
    public void removeContactListFragmentWithConstantSearch(IContactInfoCloseDialogue contactInfoCloseDialogue) {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Entering removeContactListFragmentWithConstantSearch");
        if (contactInfoCloseDialogue != null && mContactInfoCloseDialogue != null) {
            mContactInfoCloseDialogue.remove(contactInfoCloseDialogue);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "contactInfoCloseDialogue is null");
            sLogUtility.warn(PhoneHmiLogIds.PFP_CONTACT_INFO_CLOSE_LISTENER_NOT_REMOVED);
        }
    }

    /**
     * @brief Method used to get the instance of ContactInfoCloseDialogue
     * @return ArrayList : Return instance of ContactInfoCloseDialogue
     */
    @Override
    public ArrayList<IContactInfoCloseDialogue> getContactListFragmentWithConstantSearch() {
        return new ArrayList<>(mContactInfoCloseDialogue);
    }

    /**
     * @brief Method used to highlight APP menu
     * @param context : Current context.
     */
    @Override
    public void highlightAppMenuBarIcon(Context context) {
        //Highlight APP menu if projection active and APP menu is not highlighted
        if (DeviceDetailsPresenter.getInstance().isAnyAaCpActive() && !isAppMenuHighlighted()) {
            sLogUtility.info(PhoneHmiLogIds.PFP_PROJECTION_ACTIVE);
            PhoneMenuBarSupport.getInstance(context)
                    .setOrRemoveMenuBarHighlight(PhoneHmiConstants.APPS_PACKAGE, true);
        } else {
            sLogUtility.info(PhoneHmiLogIds.PFP_PROJECTION_NOT_ACTIVE);
        }
    }

    /**
     * @brief Method used to highlight Menubar icon for PU1274
     * @param context : Current context.
     * @param launchAction : Variable to check whether CP/AA shortcut or Appdrawer click
     */
    @Override
    public void highlightAppMenuBarIconForPU1274(Context context, String launchAction) {
        //Highlight APP menu if clicked from App drawer and APP menu is not highlighted
        if (PhoneHmiConstants.ProjectionLaunchAction.AA_APPDRAWER.equals(launchAction) && !isAppMenuHighlighted()) {
            sLogUtility.info(PhoneHmiLogIds.PFP_AA_APPDRAWER_CLICK);
            PhoneMenuBarSupport.getInstance(context)
                    .setOrRemoveMenuBarHighlight(PhoneHmiConstants.APPS_PACKAGE, true);
        } else if (PhoneHmiConstants.ProjectionLaunchAction.AA_SHORTCUT.equals(launchAction)
                || PhoneHmiConstants.ProjectionLaunchAction.CP_SHORTCUT.equals(launchAction)) {
            sLogUtility.info(PhoneHmiLogIds.PFP_AA_OR_CP_SHORTCUT_CLICK);
            PhoneMenuBarSupport.getInstance(context)
                    .setOrRemoveMenuBarHighlight(PhoneHmiConstants.LAUNCHER_PACKAGE, true);
        } else {
            //Do Nothing
        }
    }

    /**
     * @brief Method to set APP menu highlight status
     * @param isAppHighlighted : represent the highlight status.
     */
    @Override
    public void setAppMenuHighlightStatus(boolean isAppHighlighted) {
        sLogUtility.info(PhoneHmiLogIds.PFP_SET_APP_HIGHLIGHT, isAppHighlighted);
        this.mAppHighlighted = isAppHighlighted;
    }

    /**
     * @brief Method used to get APP menu highlight status
     * @return Boolean : true,if APP menu highlighted.
     */
    @Override
    public boolean isAppMenuHighlighted() {
        sLogUtility.info(PhoneHmiLogIds.PFP_IS_APP_MENU_HIGHLIGHTED, mAppHighlighted);
        return mAppHighlighted;
    }

    /**
     * @brief Method used to get highlighted module package name
     * @return Boolean : true,if fake highlight already set
     */
    @Override
    public boolean isFakeHighlightSet() {
        sLogUtility.info(PhoneHmiLogIds.PFP_IS_FAKE_HIGHLIGHT_SET, mFakeHighlightSet);
        return mFakeHighlightSet;
    }

    /**
     * @brief Method used to store highlighted menu bar
     * @param isSet : true,If fake highlight already set
     */
    @Override
    public void setFakeHighlightFlag(boolean isSet) {
        sLogUtility.info(PhoneHmiLogIds.PFP_SET_FAKE_HIGHLIGHT_FLAG, isSet);
        mFakeHighlightSet = isSet;
    }

    /**
     * @brief Method to store last module details
     * @param packageName : last module package name
     */
    @Override
    public void storeLastModuleDetails(String packageName) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PFP_PACKAGE_NAME, packageName);
        //if projection active and APP menu is not highlighted store last module package
        if (DeviceDetailsPresenter.getInstance().isAnyAaCpActive() && !isAppMenuHighlighted()) {
            sLogUtility.info(PhoneHmiLogIds.PFP_STORE_LAST_MODULE);
            setHighlightedModulePackageName(packageName);
            setIsModuleSwitch(true);
            setAppMenuHighlightStatus(true);
            setMenuBarHighlightPackage(PhoneHmiConstants.APPS_PACKAGE);
            setBackButtonLaunchPackage(packageName);
        } else {
            sLogUtility.info(PhoneHmiLogIds.PFP_NOT_STORE_LAST_MODULE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to store highlighted menu bar
     * @param packageName : Highlighted module package name
     */
    @Override
    public void setMenuBarHighlightPackage(String packageName) {
        sLogUtility.info(PhoneHmiLogIds.PFP_SET_MENU_BAR_HIGHLIGHT_PACKAGE, packageName);
        mMenuHighlighted = packageName;
    }

    /**
     * @brief Method used to get highlighted module package name
     * @return String : Return package name
     */
    @Override
    public String getMenuBarHighlightPackage() {
        sLogUtility.info(PhoneHmiLogIds.PFP_GET_MENU_BAR_HIGHLIGHT_PACKAGE, mMenuHighlighted);
        return mMenuHighlighted;
    }

    /**
     * @brief Method used to reset APP menu highlight flags
     */
    @Override
    public void resetAppMenuHighlightFlags() {
        setAppMenuHighlightStatus(false);
        setFakeHighlightFlag(false);
        setIsModuleSwitch(false);
        ProjectionDetailsPresenter.getInstance().setLastActiveProjectionScreen(false);
    }

    /**
     * @brief Method used to remove APP menu highlight
     * @param context : Current context
     */
    @Override
    public void removeAppMenuHighlight(Context context) {
        if (isAppMenuHighlighted()) {
            sLogUtility.info(PhoneHmiLogIds.PFP_REMOVE_HIGHLIGHT);
            PhoneMenuBarSupport.getInstance(context)
                    .setOrRemoveMenuBarHighlight(PhoneHmiConstants.APPS_PACKAGE, false);
            resetAppMenuHighlightFlags();
        }
    }

    /**
     * @brief Method used to set Back button Launch Package name
     * @param packageName : Back button launch package name
     */
    @Override
    public void setBackButtonLaunchPackage(String packageName) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_PFP_SET_BACK_BUTTON_PACKAGE, packageName);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Set_BackButtonPackage: "
                + packageName);
        mBackButtonLaunchPackage = packageName;
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to get Back button Launch Package name
     * @return String: return back button launch package name
     */
    @Override
    public String getBackButtonLaunchPackage() {
        sLogUtility.info(PhoneHmiLogIds.PH_PFP_GET_BACK_BUTTON_PACKAGE, mBackButtonLaunchPackage);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Get_BackButtonPackage: "
                + mBackButtonLaunchPackage);
        return mBackButtonLaunchPackage;
    }

    /**
     * @brief Method used to store DeviceManager active status list
     * @param status : true if Device Manager created, false if it is destroyed
     * @param deviceListInstance : stores the device details fragment details
     */
    @Override
    public void storeDmActiveStatusList(boolean status, String deviceListInstance) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PFP_setDmActiveStatus: " + status
                + "deviceListInstance: " + deviceListInstance + "mIsDmActiveStatusList: "
                + mDmActiveStatusList.toString());
        sLogUtility.info(PhoneHmiLogIds.PFP_SET_DM_ACTIVE_STATUS, "Status:" + status
                + "deviceList:" + deviceListInstance);
        sLogUtility.info(PhoneHmiLogIds.PFP_DM_STATUS_LIST, "Size:" + mDmActiveStatusList.size()
                + " Before_Update:" + mDmActiveStatusList.toString());
        if (status) {
            mDmActiveStatusList.add(deviceListInstance);
        } else {
            if (!mDmActiveStatusList.isEmpty() && mDmActiveStatusList.contains(deviceListInstance)) {
                mDmActiveStatusList.remove(deviceListInstance);
            }
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mIsDmActiveStatusList_Count: "
                + mDmActiveStatusList.size() + "mIsDmActiveStatusList: " + mDmActiveStatusList.toString());
        sLogUtility.info(PhoneHmiLogIds.PFP_DM_STATUS_LIST, "Size:" + mDmActiveStatusList.size()
                + " After_Update:" + mDmActiveStatusList.toString());
        boolean isDmInForeground = getDmInForegroundStatus();
        notifyDmInForegroundStatus(isDmInForeground);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to notify DeviceManager foreground status
     * @param status : true if Device Manager in foreground else false
     */
    private void notifyDmInForegroundStatus(boolean status) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "notifyDmInForegroundStatus_Status: " + status);
        sLogUtility.info(PhoneHmiLogIds.PFP_NOTIFY_DM_IN_FG_STATUS, status);
        if (mPhoneViewList != null) {
            mIterator = mPhoneViewList.iterator();
            while (mIterator.hasNext()) {
                IPhoneView phoneView = mIterator.next();
                if (phoneView != null) {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PFP:notify_DM_Foreground_Status:" + status);
                    sLogUtility.info(PhoneHmiLogIds.PFP_NOTIFY_DM_FOREGROUND_STATUS, status);
                    phoneView.notifyDmInForegroundStatus(status);
                } else {
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_PHONE_VIEW_IS_NULL);
                    sLogUtility.warn(PhoneHmiLogIds.PFP_SMH_IPHONE_VIEW_NULL);
                }
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_PHONE_VIEW_IS_NULL);
            sLogUtility.warn(PhoneHmiLogIds.PFP_PHONEVIEWLIST_IS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to get DeviceManager foreground status
     * @return boolean : true if DM is in foreground else false
     */
    public boolean getDmInForegroundStatus() {
        TraceLog.entryLog();
        boolean isDmInForeground = false;
        if (PhoneMainActivity.getInstance() != null && PhoneMainActivity.getAppContext() != null) {
            boolean isEightPointFourOrTenPointOne = PhoneUtilities
                    .isEightPointFourOrTenPointOneVariant(PhoneMainActivity.getAppContext());
            boolean isPhoneScreenShowing = PhoneMainActivity.getInstance().isPhoneScreenShowing();
            if (isEightPointFourOrTenPointOne) {
                /*For 8.4, we will consider device manager to be in foreground when DeviceDetailsFragment is
                    created and Phone application is resumed*/
                if (mDmActiveStatusList.size() == PhoneHmiConstants.CONST_NUMBER_ONE && isPhoneScreenShowing) {
                    isDmInForeground = true;
                }
            } else {
                /*For 7, we will consider device manager to be in foreground if
                    1.DeviceDetailsFragment is created in Tab and tab displayed is of Devices Tab,  Or
                    2.DeviceDetailsFragment is created in Tab and Popup and Phone application is resumed*/
                if ((mDmActiveStatusList.size() == PhoneHmiConstants.CONST_NUMBER_ONE
                        && getLastViewedTab() == PhoneHmiConstants.TAB_ID_DEVICE)
                        || (mDmActiveStatusList.size() == PhoneHmiConstants.CONST_NUMBER_TWO
                        && isPhoneScreenShowing)) {
                    isDmInForeground = true;
                }
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "PhoneMainActivity Instance null");
            sLogUtility.warn(PhoneHmiLogIds.PHONE_MAIN_ACTIVITY_INSTANCE_NULL);
        }
        sLogUtility.info(PhoneHmiLogIds.PFP_DM_IN_FG_STATUS, isDmInForeground);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "getDmInForegroundStatus: " + isDmInForeground);
        TraceLog.exitLog();
        return isDmInForeground;
    }
}


