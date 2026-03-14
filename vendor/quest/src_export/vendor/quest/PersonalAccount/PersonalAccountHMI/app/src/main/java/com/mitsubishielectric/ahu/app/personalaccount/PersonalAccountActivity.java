/**
 * @file PersonalAccountActivity.java
 * @brief Main activity class for profile application.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * @author Rohith Krishnan
 */

package com.mitsubishielectric.ahu.app.personalaccount;

import static com.mitsubishielectric.ahu.app.personalaccount.common.constant.UiConstants.DEFAULT_STATUS_FALSE;
import static com.mitsubishielectric.ahu.app.personalaccount.common.constant.UiConstants.DEFAULT_STATUS_TRUE;
import static com.mitsubishielectric.ahu.app.personalaccount.common.constant.UiConstants.INVALID_TAB_INDEX;
import static com.mitsubishielectric.ahu.app.personalaccount.common.constant.UiConstants.SCROLL_INDEX_ZERO;

import android.content.BroadcastReceiver;
import android.content.Intent;
import android.content.res.Configuration;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.ArrayMap;

import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.personalaccount.common.PersonalAccountUtilities;
import com.mitsubishielectric.ahu.app.personalaccount.common.components.BroadCastReceiverUtility;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.LocalProperties;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.LogUtilityConstants;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.UiConstants;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter.PersonalAccountPopupPresenter;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.view.PersonalAccountBaseFragment;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.view.PersonalAccountMeaaKeyBoard;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.ActivityLog;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.util.Map;


/**
 * @brief Main activity class for profile hmi application.
 */
public class PersonalAccountActivity extends PersonalAccountThemeBaseActivity {

    /**
     * Integer value used to denote current tab position.
     */
    private int mTabPosition = UiConstants.INVALID_POSITION;

    /**
     * Integer value used to denote welcome flag.
     */
    private int mWelcomeScreen = UiConstants.INVALID_POSITION;

    /**
     * Instance of PersonalAccountBaseFragment.
     */
    private PersonalAccountBaseFragment mPersonalAccountBaseFragment;

    /**
     * Instance of Log utility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);

    /**
     * Instance of Activity Log
     */
    private ActivityLog mActivityLog = new ActivityLog(LogUtility.PA_HMI_FUNCTION_ID,
            PersonalAccountActivity.class.getName());

    /**
     * Status to denote module switching state.
     */
    private boolean mModuleSwitchStatus = false;

    /**
     * Integer value used to denote account id.
     */
    private int mPersonalAccountDataId;

    /**
     * Integer value used to denote selected memory seat.
     */
    private int mSelectedMemorySeat;

    /**
     * Instance of theme change receiver
     */
    private BroadcastReceiver mThemeChangeReceiver;

    /**
     *  Instance of callback array map
     */
    private ArrayMap<String, IRootUpdater> mCallbackList = new ArrayMap<>();

    /**
     * Handler for root view update
     */
    private Handler mHandler = new Handler(Looper.getMainLooper());

    /**
     * Handler for valetmode deactivate entry popoup
     */
    private Handler mValetModeDeactivatePopupHandler = new Handler(Looper.getMainLooper());

    /**
     * Runnable instance for root view method
     */
    private Runnable mRunnable = this::sendRootViewUpdateCallBacks;

    /**
     * Runnable instance for valet mode deactivate entry popup
     */
    private Runnable mValetModeDeactivatePopupRunnable = new Runnable() {
        @Override
        public void run() {
            if (mPersonalAccountBaseFragment != null) {
                mPersonalAccountBaseFragment.checkValetMode();
            }
        }
    };

    /**
     * int value to store current theme mode
     */
    private int mUiMode;

    /**
     * boolean for valet mode deactivate entry popup show status
     */
    private boolean isValetModeDeactivatePopupShown = true;

    /**
     * @brief Invokes when activity is created.
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle).
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mActivityLog.logOnCreate();
        if (getIntent() != null) {
            mTabPosition = getIntent().getIntExtra(
                    UiConstants.PERSONAL_ACCOUNT_HMI_TAB_POSITION, UiConstants.INVALID_POSITION);
            mWelcomeScreen = getIntent().getIntExtra(
                    UiConstants.PERSONAL_ACCOUNT_HMI_WELCOME_SCREEN, UiConstants.INVALID_SCREEN);
            if (mTabPosition == UiConstants.HARD_KEY_MEMORY_SEAT) {
                mSelectedMemorySeat = getIntent().getIntExtra(
                        UiConstants.HARD_KEY_MEMORY_SEAT_SELECTED_NUMBER, UiConstants.DATA_VALUE_ONE);
                mPersonalAccountDataId = getIntent().getIntExtra(
                        UiConstants.HARD_KEY_PERSONAL_ACCOUNT_DATA_ID, UiConstants.DATA_VALUE_ONE);
            }
        }
        mLogUtility.info(LogUtilityConstants.PA_ACTIVITY_TAB_POSITION, mTabPosition);
        PersonalAccountMeaaKeyBoard.getInstance().onConnectToService(this);
        PersonalAccountUtilities.setNormalRvcDisplayingStatusOverAddNameFragment(false);
        initPopupServiceConnection();
        addBaseFragment();
        setContentView(R.layout.activity_profile);
        getWindow().getDecorView().setOnApplyWindowInsetsListener((v, insets) ->
                insets.replaceSystemWindowInsets(SCROLL_INDEX_ZERO, SCROLL_INDEX_ZERO,
                        SCROLL_INDEX_ZERO, SCROLL_INDEX_ZERO));
        registerOverlayChangesReceiver();
        if (mWelcomeScreen != UiConstants.INVALID_SCREEN
                && mWelcomeScreen == UiConstants.WELCOME_CUSTOM_LARGE) {
            mLogUtility.info(LogUtilityConstants.PA_ACTIVITY_TAB_POSITION_WELCOME_CUSTOM_LARGE_POPUP);
            PersonalAccountData accountData = getIntent()
                    .getParcelableExtra(UiConstants.PERSONAL_ACCOUNT_CURRENT_ACTIVE_USER);
            mPersonalAccountBaseFragment.customLargeWelcomePopup(accountData);
        }
        printTabPosition();
    }

    /**
     * Method to print Tab position
     */
    private void printTabPosition() {
        mLogUtility.info(LogUtilityConstants.PA_ACTIVITY_PRINT_TAB_POSITION);
    }

    /**
     * @brief Method for onBackPress
     */
    @Override
    public void onBackPressed() {
        super.onBackPressed();
    }

    /**
     * Method for connect popup service
     */
    private void initPopupServiceConnection() {
        boolean popupServiceConnection = PersonalAccountPopupPresenter.getInstance(getApplicationContext())
                .isPopupServiceConnected();
        mLogUtility.info(LogUtilityConstants.PA_ACTIVITY_INIT_POPUP_CONNECTION_STATUS, popupServiceConnection);
        if (!popupServiceConnection) {
            PersonalAccountPopupPresenter.getInstance(getApplicationContext()).connectPopupService();
        }
    }

    /**
     * @brief Lifecycle method which is called when switched to other modules.
     */
    @Override
    protected void onStop() {
        super.onStop();
        mValetModeDeactivatePopupHandler.removeCallbacks(mValetModeDeactivatePopupRunnable);
        if (isValetModeDeactivatePopupShown) {
            PersonalAccountUtilities.setValetModePopup(false);
        }
        mPersonalAccountBaseFragment.unregisterTuneKnobEvents();
        mActivityLog.logOnStop();
        mModuleSwitchStatus = true;
        PersonalAccountUtilities.setmModuleSwitchStatus(true);
    }

    /**
     * @brief instance state save
     * @param outState instance of Bundle
     */
    @Override
    public void onSaveInstanceState(Bundle outState) {
        if (outState != null) {
            super.onSaveInstanceState(outState);
            outState.clear();
        }
    }

    /**
     * @brief Method called when each intent is triggered from other modules.
     */
    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        PersonalAccountUtilities.resetWelcomePopupFlags();
        isValetModeDeactivatePopupShown = false;
        PersonalAccountUtilities.setValetModePopup(true);
        printLogWithTag(LogUtilityConstants.PA_ACTIVITY_ON_NEW_INTENT, intent.getAction());
        PersonalAccountUtilities.setChangeNameKeyboardShowing(false);
        printTabPosition();
        mTabPosition = getIntent().getIntExtra(
                UiConstants.PERSONAL_ACCOUNT_HMI_TAB_POSITION,  UiConstants.INVALID_TAB_INDEX);
        mLogUtility.info(LogUtilityConstants.PA_ACTIVITY_ON_NEWINTENT_SMODULESWITCHSTATUS,
                PersonalAccountUtilities.ismModuleSwitchStatus());
        if (!PersonalAccountUtilities.ismModuleSwitchStatus()) {
            mPersonalAccountBaseFragment.setLastActiveProfileScreen(UiConstants.LAST_ACTIVE_ALL_PROFILE_SCREEN);
        }
        setIntent(intent);
    }

    /**
     * @brief Lifecycle method which will triggered when the activity switched.
     */
    @Override
    protected void onPause() {
        super.onPause();
        mActivityLog.logOnPause();
        getIntent().removeExtra(UiConstants.PERSONAL_ACCOUNT_HMI_TAB_POSITION);

        printTabPosition();
        if (mPersonalAccountBaseFragment != null) {
            mPersonalAccountBaseFragment.unregisterTuneKnobEvents();
        } else {
            mLogUtility.info(LogUtilityConstants.PA_ACTIVITY_ON_PAUSE_BASE_FRAGMENT_NULL);
        }
    }

    /**
     * @brief Lifecycle method which will triggered when the activity switched back.
     */
    @Override
    protected void onResume() {
        super.onResume();
        mActivityLog.logOnResume();
        mUiMode = getResources().getConfiguration().uiMode;
        mTabPosition = getIntent().getIntExtra(
                UiConstants.PERSONAL_ACCOUNT_HMI_TAB_POSITION, UiConstants.INVALID_TAB_INDEX);
        if (mTabPosition == INVALID_TAB_INDEX) {
            mTabPosition = mPersonalAccountBaseFragment.fetchLastActiveScreen();
        }

        printTabPosition();
        mLogUtility.info(LogUtilityConstants.PA_ACTIVITY_ON_RESUME_MODULE_SWITCH_STATUS, mModuleSwitchStatus);
        mLogUtility.info(LogUtilityConstants.PA_ACTIVITY_ON_RESUME_TAB_POSITION, mTabPosition);
        if (mPersonalAccountBaseFragment != null) {
            mLogUtility.info(LogUtilityConstants.PA_ACTIVITY_ON_RESUME_NEW_PROFILE_SETUP_VALUE,
                    PersonalAccountUtilities.isNewProfileSetupValue());
            if (PersonalAccountUtilities.isNewProfileSetupValue() == UiConstants
                    .PROFILE_SETUP_START_EDIT_USERNAME) {
                mPersonalAccountBaseFragment.registerTuneKnobEvents();
                mPersonalAccountBaseFragment.switchTabView(UiConstants.EDIT_PROFILE_TAB_INDEX, DEFAULT_STATUS_FALSE);
            } else if (mTabPosition == UiConstants.INVALID_POSITION && !mModuleSwitchStatus) {
                //CACDF-146168 - screen transition after hiding RVC
                printLogWithTag(LogUtilityConstants.PA_ACTIVITY_ON_RESUME, "Invalid Tab, ModuleSwitchStatus is false");
                mPersonalAccountBaseFragment.unregisterTuneKnobEvents();
                mPersonalAccountBaseFragment.switchTabView(UiConstants.ALL_PROFILE_TAB_INDEX, DEFAULT_STATUS_TRUE);
            } else if (mTabPosition == UiConstants.ALL_PROFILE_TAB_INDEX && !mModuleSwitchStatus) {
                printLogWithTag(LogUtilityConstants.PA_ACTIVITY_ON_RESUME, "Switch to all tab");
                mPersonalAccountBaseFragment.unregisterTuneKnobEvents();
                mPersonalAccountBaseFragment.switchTabView(UiConstants.ALL_PROFILE_TAB_INDEX, DEFAULT_STATUS_FALSE);
            } else if (mTabPosition == UiConstants.EDIT_PROFILE_TAB_INDEX) {
                printLogWithTag(LogUtilityConstants.PA_ACTIVITY_ON_RESUME, "Switch to edit tab");
                mPersonalAccountBaseFragment.switchTabView(UiConstants.EDIT_PROFILE_TAB_INDEX, DEFAULT_STATUS_FALSE);
                mPersonalAccountBaseFragment.registerTuneKnobEvents();
            } else if (mTabPosition == UiConstants.HARD_KEY_MEMORY_SEAT) {
                setHardKeyMemorySeatToAccount();
            } else if (mTabPosition == UiConstants.VALET_MODE || mModuleSwitchStatus) {
                printLogWithTag(LogUtilityConstants.PA_ACTIVITY_ON_RESUME, "tab position valet mode");
                //For mudule switch this condition is met. So when in edit page if we switch to other module

                // and come back again, tune needs to be registered.
                mPersonalAccountBaseFragment.registerTuneKnobForEditTab();
                mValetModeDeactivatePopupHandler.postDelayed(mValetModeDeactivatePopupRunnable
                        , UiConstants.VALET_MODE_DEACTIVATE_POPUP_DELAY_MILLIS);
            } else if (mTabPosition == UiConstants.LAST_ACTIVE_PROFILE_SCREEN) {
                printLogWithTag(LogUtilityConstants.PA_ACTIVITY_ON_RESUME, "Switch to last active screen");
                mPersonalAccountBaseFragment.unregisterTuneKnobEvents();
                mPersonalAccountBaseFragment.switchTabView(UiConstants.ALL_PROFILE_TAB_INDEX, DEFAULT_STATUS_TRUE);
            } else {
                printLogWithTag(LogUtilityConstants.PA_ACTIVITY_ON_RESUME, "Invalid tab position");
                mPersonalAccountBaseFragment.unregisterTuneKnobEvents();
                mPersonalAccountBaseFragment.switchTabView(UiConstants.ALL_PROFILE_TAB_INDEX, DEFAULT_STATUS_FALSE);
            }
        } else {
            mLogUtility.info(LogUtilityConstants.PA_ACTIVITY_ON_RESUME_BASE_FRAGMENT_NULL);
        }
        mModuleSwitchStatus = false;
        PersonalAccountUtilities.setmModuleSwitchStatus(false);
    }


    /**
     * Method to print log with tag
     *
     * @param tag The tag
     * @param s   The Message
     */
    private void printLogWithTag(int tag, String s) {
        mLogUtility.info(tag, s);
    }

    /**
     * Method to set memory seat from hard key
     */
    private void setHardKeyMemorySeatToAccount() {
        mSelectedMemorySeat = getIntent().getIntExtra(
                UiConstants.HARD_KEY_MEMORY_SEAT_SELECTED_NUMBER, UiConstants.DATA_VALUE_ONE);
        mPersonalAccountDataId = getIntent().getIntExtra(
                UiConstants.HARD_KEY_PERSONAL_ACCOUNT_DATA_ID, UiConstants.DATA_VALUE_ONE);
        mPersonalAccountBaseFragment
                .setHardKeyMemorySeatToAccount(mPersonalAccountDataId, mSelectedMemorySeat);
    }

    /**
     * @brief Function used to add Profile base fragment to the view.
     */
    private void addBaseFragment() {
        mLogUtility.info(LogUtilityConstants.PA_ACTIVITY_ADD_BASE_FRAGMENT);
        mPersonalAccountBaseFragment = new PersonalAccountBaseFragment();
        Bundle bundle = new Bundle();
        if (mTabPosition == INVALID_TAB_INDEX) {
            mTabPosition = mPersonalAccountBaseFragment.fetchLastActiveScreen();
        }
        bundle.putInt(UiConstants.PERSONAL_ACCOUNT_HMI_TAB_POSITION, mTabPosition);
        mPersonalAccountBaseFragment.setArguments(bundle);
        FragmentTransaction fragmentTransaction = getSupportFragmentManager().beginTransaction();
        fragmentTransaction.add(R.id.frame_layout_base_fragment, mPersonalAccountBaseFragment).commit();
    }

    /**
     * @brief Lifecycle method which is called when activity is destroyed.
     */
    @Override
    protected void onDestroy() {
        mCallbackList.clear();
        mCallbackList = null;
        super.onDestroy();
        mLogUtility.terminate();
        mHandler = null;
        mRunnable = null;
        mValetModeDeactivatePopupRunnable = null;
        mValetModeDeactivatePopupHandler = null;
        BroadCastReceiverUtility.getInstance().unregisterAll(getApplicationContext());
        PersonalAccountMeaaKeyBoard.getInstance().unBindKeyboardServiceConnection(this);
        unRegisterOverlayChangesReceiver();
        mLogUtility = null;
        mActivityLog = null;
        mPersonalAccountBaseFragment = null;
    }

    /**
     * Method for handling configuration changes.
     * @param newConfig instance of Configuration
     */
    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        if (mLogUtility != null) {
            mLogUtility.info(LogUtilityConstants.PA_ACTIVITY_UPDATE_CONFIG);
        }
        if (mUiMode != newConfig.uiMode) {
            PersonalAccountUtilities.setOnConfigChangeStatus(true);
            PersonalAccountUtilities.setAddNameKeyboardShowing(false);
            LocalProperties.getInstance().setSetupCancelled(false);
            PersonalAccountUtilities.setChangeNameKeyboardShowing(false);
            PersonalAccountUtilities.dismissAllDialogsOnThemeChange(getSupportFragmentManager());
            mUiMode = newConfig.uiMode;
            PersonalAccountPopupPresenter.getInstance(getApplicationContext())
                    .dismissAllPopup();
            recreate();
        } else {
            onResourceChanged();
            if (mPersonalAccountBaseFragment != null) {
                mPersonalAccountBaseFragment.updateConfiguration();
            }
        }
    }

    /**
     * @brief Method to set root updater
     * @param tag : Class name
     * @param rootUpdater : Instance of IRootUpdater
     */
    @Override
    public void setRootUpdater(String tag, IRootUpdater rootUpdater) {
        mLogUtility.info(LogUtilityConstants.PA_ACTIVITY_SET_ROOT_UPDATER);
        mCallbackList.put(tag, rootUpdater);
    }

    /**
     * @brief Method to remove instance from root updater
     * @param tag : Class name
     */
    @Override
    public void removeRootUpdate(String tag) {
        if (mCallbackList != null) {
            mCallbackList.remove(tag);
        }
    }

    /**
     * @brief Method to register theme overlay changes
     */
    private void registerOverlayChangesReceiver() {

        /**
         * @brief Broad cast receiver to receive theme changes
         */
        /*mThemeChangeReceiver = new BroadcastReceiver() {

            *//**
             * @brief Method to receive theme changes
             * @param context : Instance of context
             * @param intent : Instance of intent
             *//*
            @Override
            public void onReceive(Context context, Intent intent) {
                TraceLog.entryLog();
                TraceLog.log(Log.INFO, UiConstants.TAG, "onReceive main entry");
                mLogUtility.info(LogUtilityConstants.PA_ACTIVITY_THEME_ON_RECEIVE);
                onResourceChanged();
                TraceLog.exitLog();
            }
        };*/
        /*IntentFilter intentFilter = new IntentFilter(ResourceManager.ACTION_OVERLAY_CHANGED);
        getApplicationContext().registerReceiver(mThemeChangeReceiver, intentFilter);*/
    }

    /**
     * @brief Method to unregister overlay changes
     */
    private void unRegisterOverlayChangesReceiver() {
        mLogUtility.info(LogUtilityConstants.PA_ACTIVITY_UNREGISTER_THEME);
    }

    /**
     * @brief This method is called to update resources when theme changes
     */
    private void onResourceChanged() {
        mLogUtility.info(LogUtilityConstants.PA_ACTIVITY_RESOURCE_CHANGED_ENTRY);
        if (!mCallbackList.isEmpty()) {
            if (mHandler != null) {
                mHandler.removeCallbacks(mRunnable);
                mHandler.post(mRunnable);
            } else {
                mLogUtility.info(LogUtilityConstants.PA_ACTIVITY_ON_RESOURCE_CHANGED_HANDLER_NULL);
            }
        } else {
            mLogUtility.info(LogUtilityConstants.PA_ACTIVITY_RESOURCE_CHANGED_CALLBACK_LIST_EMPTY);
        }
        mLogUtility.info(LogUtilityConstants.PA_ACTIVITY_RESOURCE_CHANGED_EXIT);
    }

    /**
     * Method to send root view update callback
     */
    private void sendRootViewUpdateCallBacks() {
        if (mCallbackList != null) {
            for (Map.Entry<String, IRootUpdater> callBackEntry : mCallbackList.entrySet()) {
                mLogUtility.info(LogUtilityConstants.PA_ACTIVITY_RESOURCE_CHANGED_CALLBACK_LIST_UPDATE);
                callBackEntry.getValue().onRootViewUpdate();
            }
        }
    }

}
