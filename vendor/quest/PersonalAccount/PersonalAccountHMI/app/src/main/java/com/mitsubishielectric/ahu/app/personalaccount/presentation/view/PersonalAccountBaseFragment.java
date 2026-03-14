/**
 * @file        PersonalAccountBaseFragment.java
 * @brief       PersonalAccountBaseFragment class loads All-Profile and Edit-Profile tab.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED.
 * @author      Rohith Krishnan
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.view;

import static com.mitsubishielectric.ahu.app.personalaccount.common.constant.UiConstants.DATA_VALUE_ZERO;
import static com.mitsubishielectric.ahu.app.personalaccount.common.constant.UiConstants.DEFAULT_STATUS_FALSE;
import static com.mitsubishielectric.ahu.app.personalaccount.common.constant.UiConstants.DEFAULT_STATUS_TRUE;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.FrameLayout;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.personalaccount.IRootUpdater;
import com.mitsubishielectric.ahu.app.personalaccount.PersonalAccountThemeBaseActivity;
import com.mitsubishielectric.ahu.app.personalaccount.R;
import com.mitsubishielectric.ahu.app.personalaccount.common.PersonalAccountUtilities;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.LocalProperties;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.LogUtilityConstants;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.UiConstants;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.ValetDeactivationEntry;
import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountPopupModel;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter.PersonalAccountBasePresenter;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter.PersonalAccountPopupPresenter;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.hmi.support.systemui.StatusBarSupport;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.MultiPagerFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.PagerFragment;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.util.ArrayList;


/**
 * @brief PersonalAccountBaseFragment loads the Fragments like All-Profile and Edit-Profile.
 */
public class PersonalAccountBaseFragment extends Fragment implements IPersonalAccountBaseView,
        ILoadingPopDismissListener, IRootUpdater, IPopupDismissListener,
        IPersonalAccountDragListener, IValetDeactivateConfirmListener,
        IPopupValetDismissListener, MultiPagerFragment.IPageChangeListener {

    private static final String HOME_LAUNCHER = "com.mitsubishielectric.ahu.launcher";
    /**
     * Profile Base/Main fragment presenter instance.
     */
    private  PersonalAccountBasePresenter mProfileBasePresenter = new PersonalAccountBasePresenter(this);

    /**
     * Array to keep the fragments for Pager.
     */
    private final ArrayList<PagerFragment> mPagerFragments = new ArrayList<>();

    /**
     * Application context.
     */
    private Context mContext;

    /**
     * Integer used to denote tab index.
     */
    private int mPageIndex = UiConstants.INVALID_POSITION;

    /**
     * Pager fragment instance for Tab-View creation.
     */
    private MultiPagerFragment mPageGroupViewFragment;

    /**
     * All-Profile screen fragment object.
     */
    private PersonalAccountAllTabFragment mAllProfileFragment;

    /**
     * Edit-Profile screen fragment object.
     */
    private PersonalAccountEditTabFragment mEditProfileFragment;

    /**
     * Instance of PersonalAccountCustomLargeWelcomeFragment.
     */
    private PersonalAccountCustomLargeWelcomeFragment mCustomWelcomeFragment;

    /**
     * Instance of PersonalAccountData.
     */
    private PersonalAccountData mActiveProfile;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);

    /**
     * Instance of the StatusBarSupport
     */
    private StatusBarSupport mStatusBarSupport;

    /**
     * Instance of FragmentLog
     */
    private FragmentLog mFragmentLog = new FragmentLog(LogUtility.PA_HMI_FUNCTION_ID,
            PersonalAccountBaseFragment.class.getName());

    /**
     * Variable to store show status of valet mode deactivated popup
     */
    private boolean mShowValetDeactivatedPopup = false;

    /**
     * Variable to store show status of valet mode deactivated entry popup
     */
    private boolean mShowValetDeactivatedEntryPopup = false;

    /**
     * Variable to store show status of valet mode deactivated entry popup
     */
    private boolean mLastActiveScreenCall = false;

    /**
     * Variable to store show status of startup welcome popup
     */
    private boolean mIsStartUpWelcomePopupShown = false;

    /**
     * Variable to store frame layout instance
     */
    private FrameLayout mDragBackground;

    /**
     * Instance of Handler
     */
    private Handler mLoadingPopupDismissHandler = new Handler();

    /**
     * @brief Method to dismiss popup.
     */
    private Runnable mLoadingPopupDismissRunnable = this::onLoadingPopupDismissed;

    /**
     * Instance of Handler
     */
    private Handler mWelcomePopupShowStatusHandler = new Handler();

    /**
     * @brief Method to reset welcome popup show Status.
     */
    private Runnable mWelcomePopupShowStatusRunnable = this::resetWelcomePopupShowStatus;

    /**
     * @brief Constructor of PersonalAccountBaseFragment Class.
     */
    public PersonalAccountBaseFragment() {
        mLogUtility.info(LogUtilityConstants.PA_BASE_FRAGMENT_CONSTRUCTOR);
        // Required empty public constructor
    }

    /**
     * @brief Method invokes when view is created.
     *
     * @param inflater : LayoutInflater object that can be used to inflate any views
     *                  in the fragment
     * @param container : Contains the view to be attached
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                            onSaveInstanceState(Bundle)
     * @return View: Profile base fragment view.
     */
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        mFragmentLog.logOnCreateView();
        mLogUtility.info(LogUtilityConstants.PA_BASE_FRAGMENT_ON_CREATE);
        // Inflate the layout for this fragment.
        View profileBaseView = inflater.inflate(R.layout.fragment_profile_base, container, false);
        mContext = getActivity().getApplicationContext();
        // Initialize pager and tabs.
        mDragBackground = profileBaseView.findViewById(R.id.relative_layout_drag_bg);

        profileBaseView.setOnApplyWindowInsetsListener((v, insets) -> insets.consumeSystemWindowInsets());

        profileBaseView.setOnApplyWindowInsetsListener((v, insets) -> {
            ((ViewGroup.MarginLayoutParams) v.getLayoutParams()).setMargins(
                    insets.getStableInsetLeft(),
                    insets.getStableInsetTop(),
                    insets.getStableInsetRight(),
                    insets.getStableInsetBottom());

            return insets.consumeStableInsets();
        });

        if (savedInstanceState == null) {
            mPageGroupViewFragment = new MultiPagerFragment();
            mPageGroupViewFragment.addOnPageChangeListener(this);
            mAllProfileFragment = new PersonalAccountAllTabFragment();
            mAllProfileFragment.setAccountDragListener(this);
            mEditProfileFragment = new PersonalAccountEditTabFragment();

            Bundle bundle = getArguments();
            if (PersonalAccountUtilities.isNewProfileSetupValue() == UiConstants
                    .PROFILE_SETUP_START_EDIT_USERNAME) {
                mPageIndex = UiConstants.EDIT_PROFILE_TAB_INDEX;
            } else {
                if (bundle != null) {
                    mPageIndex = bundle.getInt(UiConstants.PERSONAL_ACCOUNT_HMI_TAB_POSITION,
                            UiConstants.INVALID_POSITION);
                }
            }
            initialize();
        }
        return profileBaseView;
    }


    /**
     * @brief Method to open custom Large Welcome fragment
     */
    public void customLargeWelcomePopup(PersonalAccountData personalAccountData) {
        mIsStartUpWelcomePopupShown = true;
        mLogUtility.info(LogUtilityConstants.PA_BASE_FRAGMENT_OPEN_CUSTOM_LARGE_WELCOME);
        FragmentTransaction sCustomWelcomeTransaction;
        String topActivity = getTopActivity();
        if (getFragmentManager() != null
                && (topActivity == null
                || !topActivity.equalsIgnoreCase(PersonalAccountConstants.PROJECTION_ACTIVITY_NAME))) {
            if (!mProfileBasePresenter.isServiceConnected()) {
                mLogUtility.warn(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_SERVICE_DISCONNECTED);
                new Handler().postDelayed(() -> customLargeWelcomePopup(personalAccountData),
                        UiConstants.SERVICE_CONNECTION_DELAY_MILLIS);
            } else {
                mCustomWelcomeFragment = new PersonalAccountCustomLargeWelcomeFragment();
                sCustomWelcomeTransaction = getFragmentManager().beginTransaction();
                mCustomWelcomeFragment.setTargetFragment(this, UiConstants.REQUEST_CODE_CUSTOM_WELCOME);
                mCustomWelcomeFragment.show(sCustomWelcomeTransaction, UiConstants.PA_CUSTOM_WELCOME_FRAGMENT);
                mCustomWelcomeFragment.showDialog(personalAccountData);
            }
        } else {
            mLogUtility.warn(LogUtilityConstants.PA_BASE_FRAGMENT_CUSTOM_LARGE_WELCOME_POPUP_NULL_FRGMNT_MANAGR);
        }
    }


    /**
     * @brief Method to update tab when service is connected successfully.
     */
    @Override
    public void updateTabs() {

        if (mPageGroupViewFragment != null) {
            mLogUtility.info(LogUtilityConstants.PA_BASE_FRAGMENT_UPDATE_TABS);
            PagerFragment pagerFragment;

            // All profile tab creation.
            pagerFragment = new PagerFragment();
            pagerFragment.setFragmentTabName(
                    mContext.getString(hmi.common.resources.R.string.pa_all_profiles_tab_name));
            pagerFragment.setFragment(mAllProfileFragment);
            mPagerFragments.add(UiConstants.ALL_PROFILE_TAB_INDEX, pagerFragment);

            // Edit profile tab creation.
            pagerFragment = new PagerFragment();
            pagerFragment.setFragmentTabName(
                    mContext.getString(hmi.common.resources.R.string.pa_edit_profile_tab_name));
            pagerFragment.setFragment(mEditProfileFragment);
            mPagerFragments.add(UiConstants.EDIT_PROFILE_TAB_INDEX, pagerFragment);

            //Add Tabs into the Pager
            mPageGroupViewFragment.setPagerFragments(mPagerFragments);
            mPageGroupViewFragment.setTabHighlightWidth(
                    mContext.getResources().getInteger(R.integer.profile_home_tab_highlight_width));
            if (isAdded()) {
                getChildFragmentManager().beginTransaction().replace(R.id.frame_layout_pgv_holder,
                        mPageGroupViewFragment).commitAllowingStateLoss();
                getChildFragmentManager().executePendingTransactions();
                switchTabView(mPageIndex, mLastActiveScreenCall);
                mLastActiveScreenCall = false;
            }
        }
    }

    /**
     * @brief Method to notify onActivityResult.
     */
    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        switch (requestCode) {
            case UiConstants.REQUEST_CODE_CUSTOM_WELCOME:
                if (resultCode == UiConstants.RESULT_CODE_MORE_OPTIONS) {
                    switchTabView(UiConstants.EDIT_PROFILE_TAB_INDEX, DEFAULT_STATUS_FALSE);
                }
                break;
            default:
                mLogUtility.warn(LogUtilityConstants.PA_BASE_FRAGMENT_ON_ACTIVITY_RESULT_INVALID);
        }
    }

    /**
     * @brief Method to notify profile switching completed to reload contents.
     */
    @Override
    public void onAccountSwitchCompleted() {
        if (mIsStartUpWelcomePopupShown) {
            PersonalAccountUtilities.setWelComePopupDisplayed(true);
        } else {
            PersonalAccountUtilities.setWelComePopupDisplayed(false);
        }
        PersonalAccountUtilities.setTuneKnobSelection(false);
        mLogUtility.info(LogUtilityConstants.PA_BASE_FRAGMENT_ACCOUNT_SWITCH_COMPLETED);
        if (mEditProfileFragment != null && mAllProfileFragment != null
                && mEditProfileFragment.ismContextAvailable() && mAllProfileFragment.ismContextAvailable()) {
            mAllProfileFragment.enableAccountSwitch();
            updateEditTabView();
            PersonalAccountPopupPresenter.getInstance(mContext).dismissWithType(UiConstants.POPUP_TYPE_LOADING);
            if (!mIsStartUpWelcomePopupShown && !PersonalAccountUtilities.isOnConfigChanges()) {
                mLoadingPopupDismissHandler.postDelayed(mLoadingPopupDismissRunnable, 200);
            }
            mAllProfileFragment.loadAllProfileView();
        } else {
            mLogUtility.info(LogUtilityConstants.PA_BASE_FRAGMENT_ACCOUNT_SWITCH_COMPLETED_CONTEXT_NULL);
        }
        mIsStartUpWelcomePopupShown = false;
    }

    /**
     * @brief Method to notify profile details updated to reload contents.
     */
    @Override
    public void onAccountDetailsUpdate() {
        mLogUtility.info(LogUtilityConstants.PA_BASE_FRAGMENT_ACCOUNT_DETAILS_UPDATE);
        mAllProfileFragment.loadAllProfileView();
    }

    /**
     * @brief Method used when Account is loading.
     * @param personalAccountData : Instance of personalAccountData.
     */
    @Override
    public void onAccountLoading(PersonalAccountData personalAccountData) {
        mLogUtility.info(LogUtilityConstants.PA_BASE_FRAGMENT_ACCOUNT_LOADING);
        mActiveProfile = personalAccountData;
        mAllProfileFragment.disableAccountSwitch();
        int driverDistractionStatus = mAllProfileFragment.getDriverDistractionStatus();
        int valetModeStatus = mAllProfileFragment.getValetModeStatus();
        if (driverDistractionStatus == PersonalAccountConstants.JudgmentState.NOT_RESTRICTED
                && valetModeStatus == PersonalAccountConstants.VALET_MODE_NOT_ACTIVE
                && !mShowValetDeactivatedPopup) {
            PersonalAccountUtilities.setWelComePopupDisplayed(false);
            showAccountLoadingPopup();
        }
    }

    /**
     * @brief Interface to notify when account is switching to presenter.
     * @param accountId : account data.
     */
    @Override
    public void onAccountSwitching(int accountId) {
        mLogUtility.info(LogUtilityConstants.PA_BASE_FRAGMENT_ACCOUNT_SWITCHING_ID, accountId);
        mProfileBasePresenter.onAccountSwitch(accountId);
        mAllProfileFragment.disableAccountSwitch();
    }

    /**
     * @brief Method used to switch to last active account.
     */
    @Override
    public void onSwitchToLastAccount() {
        mLogUtility.info(LogUtilityConstants.PA_BASE_FRAGMENT_SWITCH_TO_LAST_ACCOUNT);
        mProfileBasePresenter.switchToLastAccount();
    }

    /**
     * @brief Method to hide keyboard
     */
    public void hideKeyboard() {
        View view = null;
        InputMethodManager imm = null;
        if (getActivity() != null) {
            view = getActivity().getCurrentFocus();
            imm = (InputMethodManager) getActivity()
                    .getSystemService(Context.INPUT_METHOD_SERVICE);
        } else {
            mLogUtility.info(LogUtilityConstants.PA_BASE_FRAGMENT_HIDE_KEYBOARD_GETACTIVITY_NULL);
            if (getTargetFragment() != null && getTargetFragment().getActivity() != null) {
                view = getTargetFragment().getActivity().getCurrentFocus();
                imm = (InputMethodManager) getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
            } else {
                mLogUtility.info(LogUtilityConstants
                        .PA_BASE_FRAGMENT_HIDE_KEYBOARD_GRAGMNT_NOT_ATTACHED_TO_ACTIVITY);
            }
        }
        if (imm != null && view != null) {
            PersonalAccountUtilities.setKeyBoardVisiblility(false);
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
    }

    /**
     * Method for update fragment with config changes
     */
    @Override
    public void updateConfiguration() {
        mLogUtility.info(LogUtilityConstants.PA_BASE_FRAGMENT_UPDATE_CONFIG_ENTRY);
        if (isAdded() && mPageGroupViewFragment != null) {
            for (int index = UiConstants.DEFAULT_SHOWING_STATUS; index < mPagerFragments.size()
                    ; index++) {
                String tabTitle = null;
                switch (index) {
                    case UiConstants.ALL_PROFILE_TAB_INDEX:
                        tabTitle = mContext.getString(hmi.common.resources.R.string.pa_all_profiles_tab_name);
                        break;
                    case UiConstants.EDIT_PROFILE_TAB_INDEX:
                        tabTitle = mContext.getString(hmi.common.resources.R.string.pa_edit_profile_tab_name);
                        break;
                    default:
                        mLogUtility.warn(LogUtilityConstants.PA_BASE_FRAGMENT_UPDATE_CONFIG_INVALID_INDEX);
                        break;
                }
                mLogUtility.info(LogUtilityConstants.PA_BASE_FRAGMENT_UPDATE_CONFIG_TAB_TITLE, tabTitle);
                if (!TextUtils.isEmpty(tabTitle)) {
                    mPageGroupViewFragment.setTabTitleAt(index, tabTitle);
                }
            }
            mPageGroupViewFragment.updateViewPager();
        }
        mLogUtility.info(LogUtilityConstants.PA_BASE_FRAGMENT_UPDATE_CONFIG_EXIT);
    }

    /**
     * @brief Method to notify restriction on tab click
     */
    @Override
    public void onRestrictTabClick() {
        enableDisableEditView(false);
    }

    /**
     * @brief Method is called on resume
     */
    @Override
    public void onResume() {
        super.onResume();
        if (!PersonalAccountUtilities.isWelComePopupDisplayed()) {
            mLoadingPopupDismissHandler.post(mLoadingPopupDismissRunnable);
        }
        //Due to theme change,Personal account will recreate 2-3 times.
        //Handler is used to avoiding.it will reset the flag after last recreation of PA activity.
        mWelcomePopupShowStatusHandler.postDelayed(mWelcomePopupShowStatusRunnable,
                UiConstants.WELCOME_POPUP_SHOW_STATUS_DELAY_MILLIS);
    }

    /**
     * @brief Method to reset welcome popup  show status
     */
    private void resetWelcomePopupShowStatus() {
        PersonalAccountUtilities.resetWelcomePopupFlags();
    }

    /**
     * @brief Method to notify clear personal account
     */
    @Override
    public void onClearPersonalAccount() {
        FragmentManager fragmentManager = getFragmentManager();
        if (fragmentManager != null) {
            PersonalAccountUtilities.dismissAllDialogs(fragmentManager);
            switchTabView(UiConstants.ALL_PROFILE_TAB_INDEX, DEFAULT_STATUS_FALSE);
        } else {
            mLogUtility.warn(LogUtilityConstants.PA_BASE_FRAGMENT_ONCLEAR_PA_FRGMNT_MNGR_NULL);
        }
    }

    @Override
    public void onFinishProfileHmi() {
        LocalProperties.getInstance().setSetupCancelled(false);
        PersonalAccountPopupPresenter.getInstance(mContext.getApplicationContext())
                .dismissAllPopup();
        Activity mActivity = getActivity();
        if (mActivity != null) {
            mActivity.finish();
        } else {
            mLogUtility.info(LogUtilityConstants.PA_BASE_FRAGMENT_ONFINISH_PHMI_ACTIVITY_NULL);

        }
    }

    @Override
    public void onCancelProfileCreation() {
        PersonalAccountUtilities.setmModuleSwitchStatus(true);
        PersonalAccountUtilities.setAddNameKeyboardShowing(false);
        PersonalAccountUtilities.setChangeNameKeyboardShowing(false);
        hideKeyboard();
        if (mCustomWelcomeFragment != null) {
            mCustomWelcomeFragment.moduleSwitch();
        }

        try {
            openConfirmpopup();
        } catch (RuntimeException e) {
            mLogUtility.warn(LogUtilityConstants.PA_BASE_FRAGMENT_ONCANCEL_PROFILE_CREATN_RUNTIME_EXCEPTION);
        }
    }

    /**
     * @brief Method to enable restriction mode in Base.
     */
    @Override
    public void enableRestrictionMode() {
        mLogUtility.info(LogUtilityConstants.PA_BASE_FRAGMENT_ENABLE_RESTICTION_MODE_ENTRY);
        if (mPageGroupViewFragment.getCurrentPageIndex() == UiConstants.PA_ALL_TAB) {
            mAllProfileFragment.showDdPopUp();
        } else if (mPageGroupViewFragment.getCurrentPageIndex() == UiConstants.PA_EDIT_TAB) {
            mEditProfileFragment.showDdPopUp();
        } else {
            mLogUtility.info(LogUtilityConstants.PA_BASE_FRAGMENT_ENABLE_RESTICTION_MODE_INVALID);
        }
        mLogUtility.info(LogUtilityConstants.PA_BASE_FRAGMENT_ENABLE_RESTICTION_MODE_EXIT);
    }

    /**
     * @brief Method to disable restriction mode in Base.
     */
    @Override
    public void disableRestrictionMode() {
        mLogUtility.info(LogUtilityConstants.PA_BASE_FRAGMENT_DISABLE_RESTRICTION_MODE);
        if (mPageGroupViewFragment.getCurrentPageIndex() == UiConstants.PA_ALL_TAB) {
            mAllProfileFragment.showPreviousPopup();
        }
    }

    /**
     * @brief Method for clear all Welocme popup
     */
    @Override
    public void onClearAllPopup() {
        if (mCustomWelcomeFragment != null) {
            mCustomWelcomeFragment.moduleSwitch();
        }
    }

    /**
     * @brief Method is called to un un initialize fragment
     */
    private void unInitialize() {
        mProfileBasePresenter.stopObserving();
        mProfileBasePresenter.unInitialize(getContext().getApplicationContext());
    }

    /**
     * @param accountId : account data.
     * @brief Interface to notify when account is deleting to presenter.
     */
    @Override
    public void onAccountDeleting(int accountId) {
        mLogUtility.info(LogUtilityConstants.PA_BASE_FRAGMENT_ACCOUNT_DELETING_ID, accountId);
        mAllProfileFragment.disableAccountSwitch();
    }

    /**
     * @brief Method used to show loading popup.
     */
    private void showAccountLoadingPopup() {
        mLogUtility.info(LogUtilityConstants.PA_BASE_FRAGMENT_SHOW_LOADING_POPUP);
        if (mActiveProfile != null) {
            LocalProperties.getInstance().setSetupCancelled(false);
            PersonalAccountLoadingPopup personalAccountLoadingPopup = new PersonalAccountLoadingPopup(mContext);
            personalAccountLoadingPopup.setDismissListener();
            personalAccountLoadingPopup.showPopup(mActiveProfile);
        } else {
            mLogUtility.info(LogUtilityConstants.PA_BASE_FRAGMENT_SHOW_LOADING_POPUP_NULL);
        }
    }

    /**
     * @brief Method to switch the profile tabs.
     * @param tabId : Id of the tab need to switch.
     */
    public void switchTabView(int tabId, boolean lastActiveScreen) {
        mLogUtility.info(LogUtilityConstants.PA_BASE_FRAGMENT_SWITCH_TAB_ID, tabId);
        mLogUtility.info(LogUtilityConstants.PA_BASE_FRAGMENT_SWITCH_TAB_LAST_ACTV_SCREEN, lastActiveScreen);
        if (mPageGroupViewFragment != null) {
            if (mAllProfileFragment.getValetModeStatus() == PersonalAccountConstants.VALET_MODE_NOT_ACTIVE) {
                if (lastActiveScreen) {
                    mLastActiveScreenCall = true;
                    int lastActiveProfileScreen = mProfileBasePresenter.getLastActiveProfileScreen();
                    mPageGroupViewFragment.switchTab(lastActiveProfileScreen);
                } else {
                    mPageGroupViewFragment.switchTab(tabId);
                }
            } else {
                checkValetMode();
            }
        } else {
            mLogUtility.info(LogUtilityConstants.PA_BASE_FRAGMENT_SWITCH_VIEW_FRAGMENT_NULL);
        }
    }

    /**
     * @brief Method to start NewProfileSetup
     */
    public void newProfileSetupAvatarChange() {
        mEditProfileFragment.nweProfileSetupAvatarChange();
    }

    /**
     * @brief Method to load valet mode deactivate fragment
     */
    private void loadValetModeDeactivateFragment() {
        int timerRunningStatus = mProfileBasePresenter.getTimerRunningStatus();
        mLogUtility.info(LogUtilityConstants.PA_BASE_FRAGMENT_LOAD_VALETMODE_DEACTIVATE_FRAGMNT_ENTRY);
        if (timerRunningStatus == PersonalAccountConstants.TIMER_RUNNNING) {
            PersonalAccountValetIncorrectPinTimerPopup personalAccountValetIncorrectPinTimerPopup
                    = new PersonalAccountValetIncorrectPinTimerPopup(mContext);
            PersonalAccountValetIncorrectPinTimerPopup.setListener(this);
            personalAccountValetIncorrectPinTimerPopup.showPopup(null);
        } else {
            if (getFragmentManager() != null) {
                Fragment valetModeKeypadActivationDialogFragment = getFragmentManager()
                        .findFragmentByTag(UiConstants.PA_VALET_MODE_KEYPAD_FRAGMENT);
                if (valetModeKeypadActivationDialogFragment == null) {
                    FragmentTransaction valetModeKeypadDeactivationTransaction = getFragmentManager()
                            .beginTransaction();
                    PersonalAccountValetKeypadFragment valetModeKeypadDeactivation
                            = new PersonalAccountValetKeypadFragment();
                    valetModeKeypadDeactivation.setDismissListener(this);
                    valetModeKeypadDeactivation.setKeyPadMode(false);
                    valetModeKeypadDeactivation.setFullScreen(false);
                    try {
                        valetModeKeypadDeactivation.show(valetModeKeypadDeactivationTransaction,
                                UiConstants.PA_VALET_MODE_KEYPAD_FRAGMENT);
                    } catch (IllegalStateException e) {
                        mLogUtility.warn(LogUtilityConstants
                                .PA_BASE_FRAGMENT_LOAD_VALETMODE_DEACTIVTION_SHOW, e.getMessage());
                    }
                } else {
                    mLogUtility.info(LogUtilityConstants
                            .PA_BASE_FRGMNT_LOAD_VALETMOD_DEACTVTE_FRGMNT_PAVALET_KEYPADFRGMNT_INSTNC_AVBLE);
                }
            } else {
                mLogUtility.info(LogUtilityConstants.PA_BASE_FRMNT_LOAD_VALETMODE_DEACTIVTE_FRGMNT_TRNSCTN_NULL);
            }
        }
    }

    /**
     * @brief Check valet mode
     */
    public void checkValetMode() {
        if (mAllProfileFragment != null) {
            int ddStatus = mAllProfileFragment.getDriverDistractionStatus();
            int valetModeStatus = mAllProfileFragment.getValetModeStatus();
            boolean isDdActive = (ddStatus == PersonalAccountConstants.JudgmentState.RESTRICTED);
            boolean isValetActive = (valetModeStatus == PersonalAccountConstants.VALET_MODE_ACTIVE);

            mLogUtility.info(LogUtilityConstants.PA_BASE_FRAGMENT_CHECK_VALET_DD_STATUS,
                    (isDdActive ? "Restricted" : "Not restricted"));
            mLogUtility.info(LogUtilityConstants.PA_BASE_FRAGMENT_CHECK_VALET_STATUS,
                    (isValetActive ? "Valet Active" : "Valet not Active"));

            if (isDdActive && isValetActive) {
                PersonalAccountPopupPresenter.getInstance(mContext).dismissAllPopup();
                showDdPopup();
            } else if (isValetActive) {
                showValetModeDeactivateEntryPopup();
                //If its valet mode YES/NO both conditions ALL profiles will be loaded. SO unregister.
                unregisterTuneKnobEvents();
            } else {
                mLogUtility.info(LogUtilityConstants.PA_BASE_FRAGMENT_CHECK_VALET_MODE_ACTIVE);
            }
        } else {
            mLogUtility.info(LogUtilityConstants.PA_BASE_FRAGMENT_CHECK_VALET_MODE_FRAGMENT_NULL);
        }
    }

    /**
     * Method to register tune knob.
     */
    public void registerTuneKnobForEditTab() {
        if (mPageGroupViewFragment.getCurrentPageIndex() == UiConstants.EDIT_PROFILE_TAB_INDEX) {
            registerTuneKnobEvents();
        }
    }

    /**
     * Method to show driver distraction pop up.
     */
    private void showDdPopup() {
        PersonalAccountDriverDistractionPopup personalAccountDriverDistractionPopup =
                new PersonalAccountDriverDistractionPopup(mContext);
        String popupText =
                mContext.getString(hmi.common.resources.R.string.pa_valet_mode_vehicle_motion_text);
        personalAccountDriverDistractionPopup.setPopupText(popupText);
        personalAccountDriverDistractionPopup.showPopup(null);
    }

    /**
     * @brief Method to show valet mode deactivate entry popup
     */
    public void showValetModeDeactivateEntryPopup() {
        mLogUtility.info(LogUtilityConstants.PA_BASE_FRAGMENT_VALET_DEACTIVATE_POPUP_SHOWN,
                mShowValetDeactivatedEntryPopup);
        if (!mShowValetDeactivatedEntryPopup) {
            boolean isDdDismissed = PersonalAccountPopupPresenter.getInstance(mContext)
                    .dismissWithType(UiConstants.POPUP_DRIVER_DISTRACTION);
            mLogUtility.info(LogUtilityConstants.PA_BASE_FRAGMENT_SHOW_VALET_DEACTIVATE_POPUP,
                    isDdDismissed);
            boolean displayStatus = PersonalAccountPopupModel.getInstance(mContext)
                    .getPopupDisplayStatus(UiConstants.POPUP_TYPE_VALET_MODE_DEACTIVATE_ENTRY);
            boolean valetModeThemeFlag = PersonalAccountUtilities.getValetModePopup();
            mLogUtility.info(LogUtilityConstants.PA_BASE_FRAGMENT_SHOW_VALET_DEACTIVATE_POPUP,
                    displayStatus);
            mLogUtility.info(LogUtilityConstants.PA_BASE_FRAGMENT_SHOW_VALET_DEACTIVATE_POPUP,
                    valetModeThemeFlag);
            if (displayStatus) {
                PersonalAccountPopupModel.getInstance(mContext)
                        .dismissWithType(UiConstants.POPUP_TYPE_VALET_MODE_DEACTIVATE_ENTRY);
                displayStatus = PersonalAccountPopupModel.getInstance(mContext)
                        .getPopupDisplayStatus(UiConstants.POPUP_TYPE_VALET_MODE_DEACTIVATE_ENTRY);
            }
            if (!displayStatus && valetModeThemeFlag) {
                PersonalAccountValetDeactivateEntryPopup personalAccountValetDeactivateEntryPopup
                        = new PersonalAccountValetDeactivateEntryPopup(getActivity()
                        .getApplicationContext());
                personalAccountValetDeactivateEntryPopup.setDismissListener(this);
                personalAccountValetDeactivateEntryPopup.setListener(this);
                personalAccountValetDeactivateEntryPopup.showPopup(null);
            } else {
                mLogUtility.info(LogUtilityConstants
                        .PA_BASE_FRAGMENT_SHOW_VALET_MODE_DEACTIVATE_ENTRY_POPUP_DISPLAY_STATUS, displayStatus);
            }
        }
    }

    /**
     * @brief Method to reload contents in all profile view.
     */
    public void updateAllTabView() {
        mLogUtility.info(LogUtilityConstants.PA_BASE_FRAGMENT_UPDATE_ALL_TAB_VIEW);
        mAllProfileFragment.loadAllProfileView();
        updateEditTabView();
        hideKeyboard();
    }

    /**
     * @brief Method to reload contents in edit profile view.
     */
    public void updateEditTabView() {
        mLogUtility.info(LogUtilityConstants.PA_BASE_FRAGMENT_UPDATE_EDIT_TAB_VIEW);
        mEditProfileFragment.updatedEditProfileView(false);
        hideKeyboard();
    }

    /**
     * @brief Method to initialize the service.
     */
    private void initialize() {
        mLogUtility.info(LogUtilityConstants.PA_BASE_FRAGMENT_INITIALIZE);
        mProfileBasePresenter.startObserving();
        mProfileBasePresenter.initialize(getActivity().getApplicationContext());
    }

    /**
     * @brief Method used to fetch last active screen.
     */
    public int fetchLastActiveScreen() {
        return mProfileBasePresenter.getLastActiveProfileScreen();
    }

    /**
     * @brief Method used to register tuneKnob events.
     */
    public void registerTuneKnobEvents() {
        mLogUtility.info(LogUtilityConstants.PA_BASE_FRAGMENT_REGISTER_TUNE_KNOB);
        mEditProfileFragment.registerTuneKnobEvents();
    }

    /**
     * @brief Method used to unregister tuneKnob events.
     */
    public void unregisterTuneKnobEvents() {
        mLogUtility.info(LogUtilityConstants.PA_BASE_FRAGMENT_UNREGISTER_TUNE_KNOB);
        mEditProfileFragment.unregisterTuneKnobEvents();
    }

    /**
     * @brief Method called when view destroyed
     */
    @Override
    public void onDestroyView() {
        mWelcomePopupShowStatusHandler.removeCallbacks(mWelcomePopupShowStatusRunnable);
        mLoadingPopupDismissHandler.removeCallbacks(mLoadingPopupDismissRunnable);
        if (mProfileBasePresenter != null) {
            mProfileBasePresenter.nullifyActivityContext();
        }
        if (requireContext() instanceof PersonalAccountThemeBaseActivity) {
            ((PersonalAccountThemeBaseActivity) requireContext()).removeRootUpdate(UiConstants.PA_BASE_FRAGMENT);
        }
        unInitialize();
        mPagerFragments.clear();
        mLoadingPopupDismissHandler = null;
        mWelcomePopupShowStatusHandler = null;
        mLoadingPopupDismissRunnable = null;
        mWelcomePopupShowStatusRunnable = null;
        mAllProfileFragment = null;
        mEditProfileFragment = null;
        mProfileBasePresenter = null;
        mPageGroupViewFragment = null;
        super.onDestroyView();
    }

    /**
     * @brief Method used to show welcome popup after loading popup dismissed.
     */
    @Override
    public void onLoadingPopupDismissed() {
        if (mActiveProfile == null) {
            mActiveProfile = mProfileBasePresenter.getActiveAccount();
        }
        if (mActiveProfile != null && mAllProfileFragment != null
                && mAllProfileFragment.getDriverDistractionStatus() == PersonalAccountConstants
                .JudgmentState.NOT_RESTRICTED && mAllProfileFragment
                .getValetModeStatus() == PersonalAccountConstants.VALET_MODE_NOT_ACTIVE) {
            mLogUtility.info(LogUtilityConstants.PA_BASE_FRAGMENT_ON_LOADING_POPUP_DISMISSED);
            PersonalAccountUtilities.setPopupLoadingFlag(false);
            PersonalAccountData data  = mProfileBasePresenter.getActiveAccount();
            if (data != null) {
                mActiveProfile = data;
            }
            PersonalAccountWelcomePopup personalAccountWelcomePopup = new PersonalAccountWelcomePopup(mContext);
            personalAccountWelcomePopup.showPopup(mActiveProfile);
            enableDisableEditView(true);
        }
    }

    /**
     * @brief Method is called when fragment is first attached to its context
     * @param context : Instance of context
     */
    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        if (context instanceof PersonalAccountThemeBaseActivity) {
            ((PersonalAccountThemeBaseActivity) context).setRootUpdater(UiConstants.PA_BASE_FRAGMENT, this);
        } else {
            mLogUtility.warn(LogUtilityConstants.PA_BASE_FRAGMENT_ON_ATTACH_CONTEXT_IS_NOT_AN_INSTANCE_PA_BASED);
        }
    }

    /**
     * @brief Method to update root view on theme update
     */
    @Override
    public void onRootViewUpdate() {
        if (mPageGroupViewFragment != null) {
            mPageGroupViewFragment.updateViewPager();
        }
    }

    /**
     * @brief Method to dismiss popup
     */
    @Override
    public void onPopupDismissed() {
        updateAllTabView();
        updateEditTabView();
        if (mAllProfileFragment != null) {
            int valetModeStatus = mAllProfileFragment.getValetModeStatus();
            if (valetModeStatus == PersonalAccountConstants.VALET_MODE_ACTIVE) {
                mLogUtility.info(LogUtilityConstants.PA_BASE_FRAGMENT_ON_POPUP_DISMISSED_VALET_MODE_ACTIVE);
            } else {
                mProfileBasePresenter.switchToLastAccount();
                if (ValetDeactivationEntry.getInstance().getDeactivationEntryStatus() == DATA_VALUE_ZERO) {
                    mLogUtility.info(LogUtilityConstants.PA_BASE_FRAGMENT_ON_POPUP_DISMISSED_DATA_VALUE_ZERO);
                } else {
                    ValetDeactivationEntry.getInstance().setDeactivationEntryStatus(DATA_VALUE_ZERO);
                    Intent homeAction = mContext.getPackageManager()
                            .getLaunchIntentForPackage(HOME_LAUNCHER);
                    startActivity(homeAction);
                }
            }
        }
    }

    /**
     * @brief Method to block valet mode deactivation
     */
    @Override
    public void onValetModeDeactivateBlocked() {
        PersonalAccountValetIncorrectPinTimerPopup valetModeIncorrectPinConditionPopup
                = new PersonalAccountValetIncorrectPinTimerPopup(getActivity());
        PersonalAccountValetIncorrectPinTimerPopup.setListener(this);
        valetModeIncorrectPinConditionPopup.showPopup(null);
    }

    /**
     * @brief Method to enable or disable edit tab view
     * @param status : True for enabling, False for disabling.
     */
    public void enableDisableEditView(boolean status) {
        if (mPageGroupViewFragment != null) {
            mPageGroupViewFragment.setTabState(UiConstants.EDIT_PROFILE_TAB_INDEX, status);
            mPageGroupViewFragment.enableDisableMultiPagerSwipe(status);
        }
    }

    /**
     * @brief Gets the status of Valet mode deactivated entry popup.
     * @return boolean: true for visible; false for not visible
     */
    public boolean getValetDeactivateEntryPopupStatus() {
        mLogUtility.info(LogUtilityConstants.PA_BASE_FRAGMENT_DEACTIVATE_ENTRY_POPUP_STATUS,
                mShowValetDeactivatedEntryPopup);
        return mShowValetDeactivatedEntryPopup;
    }

    /**
     * @brief Method to update valet mode deactivated popup show status
     * @param status : true for visible; false for not visible
     */
    @Override
    public void onValetModeDeactivatedPopupShow(boolean status) {
        mShowValetDeactivatedPopup = status;
    }

    /**
     * @brief Method to notify cloud account event
     */
    @Override
    public void onCpaEvent(int event) {
        mLogUtility.warn(LogUtilityConstants.PA_BASE_FRAGMENT_ON_CPA_EVENT);

    }

    /**
     * @brief Method to notify cloud account may be later
     */
    @Override
    public void onNotifyMayBeLater() {
        mAllProfileFragment.notifyMayBeLater();
    }

    /**
     * @brief Method to notify update HMI
     */
    @Override
    public void updateHmi() {
        if (getActivity() != null) {
            mAllProfileFragment.reloadContents();
            mEditProfileFragment.reloadContents();
        }
    }

    /**
     * @brief Method to update valet mode deactivated entry popup show status
     * @param status : true for visible; false for not visible
     */
    @Override
    public void onValetModeDeactivateEntryPopupShow(boolean status) {
        mLogUtility.info(LogUtilityConstants.PA_BASE_FRAGMENT_VALET_DEACTIVATE_ENTRY_POPUP_STATUS,
                status);
        mShowValetDeactivatedEntryPopup = status;
    }

    @Override
    public void onValetModeEntryPopupShow(boolean status) {
        mLogUtility.info(LogUtilityConstants.PA_BASE_FRAGMENT_ON_VALETMODE_ENTRY_POPUP_SHOW);
    }

    /**
     * @brief Method to notify the profile item drag started
     */
    @Override
    public void onDragStarted() {
        mLogUtility.info(LogUtilityConstants.PA_BASE_FRAGMENT_DRAG_STARTED);
        StatusBarSupport.init(getContext());
        StatusBarSupport.getInstance(statusBarSupport -> mStatusBarSupport = statusBarSupport);
        if (mStatusBarSupport != null) {
            mStatusBarSupport.setStatusBarStyle(StatusBarSupport.THEME_DEFAULT);
        }
        mDragBackground.setVisibility(View.VISIBLE);
    }

    /**
     * @brief Method to notify the profile item drag ended
     */
    @Override
    public void onDragEnded() {
        mLogUtility.info(LogUtilityConstants.PA_BASE_FRAGMENT_DRAG_ENDED);
        StatusBarSupport.init(getContext());
        StatusBarSupport.getInstance(statusBarSupport -> mStatusBarSupport = statusBarSupport);
        if (mStatusBarSupport != null) {
            mStatusBarSupport.setStatusBarStyle(StatusBarSupport.THEME_DEFAULT);
        }
        mDragBackground.setVisibility(View.GONE);
    }

    /**
     * @brief Method to show valet mode deactivate keypad
     */
    @Override
    public void onValetModeDeactivateConfirm() {
        if (mProfileBasePresenter != null) {
            loadValetModeDeactivateFragment();
        }
    }

    /**
     * @brief Method to setHardKeyMemorySeatToAccount
     * @param accountId : current accountData id.
     * @param memorySeat : new memory seat to account
     */
    public void setHardKeyMemorySeatToAccount(int accountId, int memorySeat) {
        mAllProfileFragment.setHardKeyMemorySeatToAccount(accountId, memorySeat);
    }

    /**
     * @brief Method to open confirm popup
     */
    private void openConfirmpopup() {
        if (mAllProfileFragment != null) {
            int ddDtatus = mAllProfileFragment.getDriverDistractionStatus();
            if (LocalProperties.getInstance().isSetupCancelled() && ddDtatus == 0) {
                LocalProperties.getInstance().setSetupCancelled(false);
                PersonalAccountConfirmPopup personalAccountConfirmPopup = new PersonalAccountConfirmPopup(mContext);
                personalAccountConfirmPopup.showPopup(null);
            } else {
                if (LocalProperties.getInstance().isSetupCancelled()) {
                    LocalProperties.getInstance().setSetupCancelled(false);
                }
                FragmentManager fragmentManager = getFragmentManager();
                if (fragmentManager != null) {
                    PersonalAccountUtilities.dismissAllDialogs(fragmentManager);
                }
            }
        }
    }

    /**
     * @brief method to get last active profile screen
     * @return last active profile screen id
     */
    public int getLastActiveProfileScreen() {
        return mProfileBasePresenter.getLastActiveProfileScreen();
    }

    /**
     * @brief method to set last active profile screen
     * @param lastActiveProfileScreen : id of lastActiveProfileScreen
     */
    public void setLastActiveProfileScreen(int lastActiveProfileScreen) {
        mProfileBasePresenter.setLastActiveProfileScreen(lastActiveProfileScreen);
    }

    public String getTopActivity() {
        return mProfileBasePresenter.getTopActivity();
    }

    /**
     * @brief This method will be invoked when a new page becomes selected.
     * @param position : Position of the selected page.
     */
    @Override
    public void onPageSelected(int position) {
        //listener function for page swipe CACDF-117990
    }

    /**
     * @brief This method is checking the current screen is Camera or not.
     */
    private boolean isNormalRvcDisplayed() {
        String mTopActivityName = getTopActivity();
        boolean isNormalRvcDisplayed = DEFAULT_STATUS_FALSE;
        if (!TextUtils.isEmpty(mTopActivityName)
                && mTopActivityName.equalsIgnoreCase(PersonalAccountUtilities.NORMAL_RVC_PACKAGE)) {
            isNormalRvcDisplayed = DEFAULT_STATUS_TRUE;
        }
        return isNormalRvcDisplayed;
    }

}
