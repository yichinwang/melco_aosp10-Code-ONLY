/**
 * @file PersonalAccountAllTabFragment.java
 * @brief PersonalAccountAllTabFragment class loads All-Profile fragment.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED.
 * @author Rohith Krishnan
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.view;

import static com.mitsubishielectric.ahu.app.personalaccount.common.constant.UiConstants.DEFAULT_STATUS_FALSE;

import android.content.ClipData;
import android.content.Context;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.DragEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.GridView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.personalaccount.IRootUpdater;
import com.mitsubishielectric.ahu.app.personalaccount.PersonalAccountThemeBaseActivity;
import com.mitsubishielectric.ahu.app.personalaccount.R;
import com.mitsubishielectric.ahu.app.personalaccount.common.PersonalAccountUtilities;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.LogUtilityConstants;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.UiConstants;
import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter.PersonalAccountAllTabPresenter;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter.PersonalAccountPopupPresenter;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.view.adapter.PersonalAccountListAdapter;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.view.animation.ProfileDragShadowBuilder;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.IBasePager;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;



/**
 * @brief PersonalAccountAllTabFragment loads the Fragment All-Profile.
 */
public class PersonalAccountAllTabFragment extends Fragment implements IBasePager,
        IPersonalAccountAllProfileTabView, AdapterView.OnItemClickListener,
        View.OnClickListener, AdapterView.OnItemLongClickListener, IRootUpdater,
        IPersonalAccountValetModeEntryPopupListener, IPopupValetDismissListener,
        IPopupDdDismissListener {

    /**
     * Instance of PersonalAccountAllTabPresenter.
     */
    private final PersonalAccountAllTabPresenter mProfileAllTabPresenter =
            new PersonalAccountAllTabPresenter(this);
    /**
     * Instance of DragAvatarListener.
     */
    private final DragAvatarListener mDragAvatarListener = new DragAvatarListener();
    /**
     * Instance of LogUtility
     */
    private final LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);
    /**
     * Instance of FragmentLog
     */
    private final FragmentLog mFragmentLog = new FragmentLog(LogUtility.PA_HMI_FUNCTION_ID,
            PersonalAccountAllTabFragment.class.getName());
    /**
     * Application context.
     */
    private Context mContext;
    /**
     * The order of the source items currently in View.
     */
    private ArrayList<PersonalAccountData> mAllProfiles = new ArrayList<>();
    /**
     * Grid view for profile item display.
     */
    private GridView mProfileGridView;
    /**
     * Text view for display maximum profile reached text.
     */
    private TextView mTextMaxProfile;

    /**
     * Image view for adding new account.
     */
    private LinearLayout mLinearLayout;

    /**
     * Ui component for info button.
     */
    private LinearLayout mInfoButton;

    /**
     * Ui component for valet mode button
     */
    private View mValetModeButton;

    /**
     * Adapter for profile item.
     */
    private PersonalAccountListAdapter mProfileItemAdapter;

    /**
     * Base fragment instance for switching tabs and notify update to other tabs.
     */
    private PersonalAccountBaseFragment mProfileBaseFragment;

    /**
     * Variable to store show status of valet mode deactivated entry popup
     */
    private boolean mShowValetEntryPopup = false;
    /**
     * Instance of IPersonalAccountDragListener
     */
    private IPersonalAccountDragListener mAccountDragListener;

    /**
     * Variable to track event time
     */
    private long mLastClickTime = 0;

    /**
     * Decides whether to show Valet mode entry popup after DD status is Not Restricted.
     */
    private boolean mShouldShowValetModeEntryPopup = false;

    /**
     * Decides whether to show Valet mode deactivate entry popup after DD status is Not Restricted.
     */
    private boolean mShouldShowValetModeDeactivateEntryPopup = false;

    /**
     * Temporarily holds the restriction status to decide whether to show valet Activation/Deactivation popups.
     */
    private  boolean mRestrictionStatus = false;

    /**
     * Decides whether fragment state is already saved.
     */
    private boolean mIsStateAlreadySaved = false;

    /**
     * Decides whether dialog is pending to show.
     */
    private boolean mPendingShowDialog = false;

    /**
     * On Account switch context availability flag
     */
    private boolean mIsContextAvailable = false;

    /**
     * Variable for dragview.
     */
    private View mDragview;

    /**
     * @brief Method invokes when view is created.
     * @param inflater           : LayoutInflater object that can be used to inflate any views
     *                           in the fragment
     * @param container          : Contains the view to be attached
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle)
     * @return View : View of profile all tab fragment.
     */
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle
            savedInstanceState) {
        mFragmentLog.logOnCreateView();
        mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_ON_CREATE);
        // Inflate the layout for this fragment
        final View view = inflater.inflate(R.layout.fragment_profile_all_tab, container, false);
        mContext = view.getContext();
        mProfileBaseFragment = (PersonalAccountBaseFragment) getParentFragment();
        mProfileGridView = view.findViewById(R.id.grid_view_dynamic_profile);
        mLinearLayout = view.findViewById(R.id.linear_layout_add_new);
        mInfoButton = view.findViewById(R.id.layout_image_profile_info);
        mTextMaxProfile = view.findViewById(R.id.text_profile_reach_number);
        mValetModeButton = view.findViewById(R.id.layout_valet_button);
        // Start observing the properties.
        mProfileAllTabPresenter.startObserving();
        mProfileGridView.setOnItemClickListener(this);
        mLinearLayout.setOnClickListener(this);
        mProfileItemAdapter = new PersonalAccountListAdapter(getContext(), mAllProfiles,
                mProfileAllTabPresenter.isMemorySeatAvailable());
        mProfileGridView.setAdapter(mProfileItemAdapter);
        setmContextAvailable(true);
        // Load all profile tab view contents.
        loadAllProfileView();
        // Get distraction status.
        mInfoButton.setOnClickListener(this);
        mValetModeButton.setOnClickListener(this);
        mProfileAllTabPresenter.getDriverDistractionStatus();
        mProfileGridView.setOnItemLongClickListener(this);
        return view;
    }

    /**
     * Method to activate profile drag on grid item long press.
     *
     * @param adapterView AdapterView: The GridView where the click happened.
     * @param view        View: The view within the GridView that was clicked.
     * @param i           int: The position of the view in the list.
     * @param l           long: The row id of the item that was clicked.
     * @return Boolean : true if the callback consumed the long click, false otherwise.
     */
    @Override
    public boolean onItemLongClick(AdapterView<?> adapterView, View view, int i, long l) {
        if (getValetModeStatus() == PersonalAccountConstants.VALET_MODE_NOT_ACTIVE) {
            GridView profileGridView = (GridView) adapterView;
            int count = profileGridView.getChildCount();
            for (int index = 0; index < count; index++) {
                View currView = profileGridView.getChildAt(index);
                currView.setOnDragListener(mDragAvatarListener);
            }
            View targetItem = profileGridView.getChildAt(i);
            ClipData data = ClipData.newPlainText("", "");
            targetItem.startDragAndDrop(data, new ProfileDragShadowBuilder(targetItem),
                    targetItem, UiConstants.DEFAULT_VIEW_FLAG);
        } else {
            mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_ACTIVATE_VALET_MODE);
        }
        return true;
    }

    /**
     * @brief Overridden function called when the current tab is selected.
     */
    @Override
    public void onPageSelected() {
        mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_PAGE_SELECTED);
        // Start observing the properties.
        mProfileAllTabPresenter.startObserving();
        mProfileAllTabPresenter.getDriverDistractionStatus();
        mProfileAllTabPresenter.setLastActiveProfileScreen(UiConstants.LAST_ACTIVE_ALL_PROFILE_SCREEN);
        if (mProfileBaseFragment != null) {
            mProfileBaseFragment.unregisterTuneKnobEvents();
        }
    }

    /**
     * @brief Overridden function called when the current tab is not selected.
     */
    @Override
    public void onPageUnSelected() {
        mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_PAGE_UNSELECTED);
        // Stop observing the properties.
        mProfileAllTabPresenter.stopObserving();
    }

    /**
     * @brief Method to update all profile view with available profiles.
     * @param profileList : List of the currently available profiles.
     */
    @Override
    public void updatedAllProfileView(List<PersonalAccountData> profileList) {
        mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_UPDATE_VIEW);
        if (profileList != null && isAdded()) {
            mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_UPDATE_VIEW_PROFILE_LIST_NOT_NULL);
            // Get the list of profiles and calculate the grid width
            mAllProfiles = (ArrayList<PersonalAccountData>) profileList;
            int profileSize = mAllProfiles.size();
            mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_UPDATE_VIEW_PROFILE_SIZE, profileSize);
            // Set to maximum count.
            if (profileSize > UiConstants.MAX_PROFILE) {
                profileSize = UiConstants.MAX_PROFILE;
            }
            mProfileGridView.setNumColumns(profileSize);
            mProfileGridView.getLayoutParams().width =
                    profileSize * getResources().getInteger(R.integer.account_profile_grid_width);
            // Populate the adapter using the new profile list.
            mProfileItemAdapter.reloadContents(profileList);
        } else {
            mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_UPDATE_VIEW_PROFILE_LIST_NULL);
        }
        mProfileAllTabPresenter.getDriverDistractionStatus();
        mProfileAllTabPresenter.setRestrictionStatus(false);
    }

    @Override
    public void updatedProfileViewWithMemorySeat(List<PersonalAccountData> profileList) {
        if (profileList != null && mProfileItemAdapter != null) {
            mProfileItemAdapter.reloadContents(profileList);
        }
    }

    /**
     * @brief Method to reload All Tab profile
     */
    public void reloadContents() {
        ArrayList<PersonalAccountData> profileList = (ArrayList<PersonalAccountData>)
                PersonalAccountServiceInterfaceManager.getInstance().getAllAccounts();
        if (mProfileItemAdapter != null) {
            mProfileItemAdapter.reloadContents(profileList);
        } else {
            mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_PA_ADAPTER_NULL);
        }
    }

    /**
     * @brief Method to notify profile switching is completed to reload profile contents.
     */
    @Override
    public void onProfileSwitchCompleted() {
        mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_PROFILE_SWITCH_COMPLETED);
        loadAllProfileView();
        mProfileBaseFragment.onAccountSwitchCompleted();
    }

    /**
     * @brief Method is called when all tab fragment is resumed.
     */
    @Override
    public void onResume() {
        super.onResume();
        mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_ON_RESUME);
        mIsStateAlreadySaved = false;
        if (mPendingShowDialog) {
            mPendingShowDialog = false;
            openAddNewFragment();
        }
        mFragmentLog.logOnResume();
        loadAllProfileView();
    }

    /**
     * @brief Method is called when all tab fragment is paused.
     */
    @Override
    public void onPause() {
        mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_ON_PAUSE);
        mIsStateAlreadySaved = true;
        super.onPause();
    }

    /**
     * @brief Method is called when all tab fragment is stopped.
     */
    @Override
    public void onStop() {
        mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_ON_STOP);
        super.onStop();
    }

    /**
     * @brief Method is called when all tab fragment is destroyed.
     */
    @Override
    public void onDestroyView() {
        mProfileAllTabPresenter.stopObserving();
        if (requireContext() instanceof PersonalAccountThemeBaseActivity) {
            ((PersonalAccountThemeBaseActivity) requireContext()).removeRootUpdate(UiConstants.PA_ALL_TAB_FRAGMENT);
        }
        mProfileAllTabPresenter.stopObserving();
        mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_ON_DESTROY_VIEW);
        setmContextAvailable(false);
        super.onDestroyView();
    }

    /**
     * @brief Method to enable restriction mode in All Tab.
     */
    @Override
    public void enableRestrictionMode() {
        mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_ENABLE_RESTRICTION);
        mRestrictionStatus = true;
        float disableText = PersonalAccountUtilities.getFloatFromId(mContext,
                R.dimen.pa_text_disable_alpha_value);
        if (mLinearLayout != null) {
            mLinearLayout.setAlpha(disableText);
            mLinearLayout.setSoundEffectsEnabled(false);
        }
        if (mInfoButton != null) {
            mInfoButton.setSoundEffectsEnabled(false);
            mInfoButton.setAlpha(disableText);
        }
        if (mValetModeButton != null) {
            mValetModeButton.setAlpha(disableText);
            mValetModeButton.setSoundEffectsEnabled(false);
        }
        if (getActivity() != null) {
            getActivity().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
        } else {
            mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_ENABLE_RESTRICTION_GET_ACTIVITY_NULL);
        }
    }

    /**
     * @brief Method for call distraction popup
     */
    public void showDdPopUp() {
        mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_RESTRICTION_SHOW_DRIVER_DISTRACTION_POP_ENTRY);
        boolean valetDeactivateEntryPopupShown = false;
        if (mProfileBaseFragment != null) {
            valetDeactivateEntryPopupShown = mProfileBaseFragment.getValetDeactivateEntryPopupStatus();
        } else {
            mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_SHOW_DD_POPUP_PROFILE_BASE_FRAGMENT_NULL);
        }
        mShouldShowValetModeEntryPopup = false;
        mShouldShowValetModeDeactivateEntryPopup = false;
        String topActivity = mProfileAllTabPresenter.getTopActivity();
        if (mShowValetEntryPopup) {
            mShouldShowValetModeEntryPopup = PersonalAccountPopupPresenter.getInstance(mContext)
                    .dismissWithType(UiConstants.POPUP_TYPE_VALET_MODE_ENTRY);
            mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_SHOW_DD_POPUP_VALET_ENTRY,
                    mShouldShowValetModeEntryPopup);
            showDistractionPopupWithTone(null);
        } else if (valetDeactivateEntryPopupShown) {
            mShouldShowValetModeDeactivateEntryPopup = PersonalAccountPopupPresenter.getInstance(mContext)
                    .dismissWithType(UiConstants.POPUP_TYPE_VALET_MODE_DEACTIVATE_ENTRY);
            mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_SHOW_DD_POPUP_VALET_DEACTIVATE_ENTRY,
                    mShouldShowValetModeDeactivateEntryPopup);
            showDistractionPopupWithTone(null);
        } else if (Objects.equals(topActivity, UiConstants.PA_ACTIVITY_NAME)) {
            Fragment chooseAvatarFragment = getFragmentManager()
                    .findFragmentByTag(UiConstants.PA_CHOOSE_AVATAR_FRAGMENT);
            if (chooseAvatarFragment != null && chooseAvatarFragment.isVisible()) {
                PersonalAccountUtilities.setAddNameKeyboardShowing(true);
            }
            int fragmentCount = PersonalAccountUtilities.dismissAllDialogs(getFragmentManager());
            if (fragmentCount > UiConstants.INITIAL_FRAGMENT_COUNT) {
                mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_SHOW_DD_POPUP);
                showDistractionPopupWithTone(null);
            }
        } else {
            if (isAdded()) {
                mLogUtility.info(LogUtilityConstants
                        .PA_ALL_FRGMNT_RESTRCTN_SHOW_DRIVER_DISTRACTN_POP_INVALID);
                Fragment fragment = getChildFragmentManager().findFragmentByTag(UiConstants.PA_CANCEL_EDIT_FRAGMENT);
                boolean isConfirmPopupShowing = PersonalAccountPopupPresenter.getInstance(mContext).getPopupDisplayStatus(UiConstants.POPUP_TYPE_CONFIRM_CANCEL);
                if (isConfirmPopupShowing || (fragment != null && fragment.isAdded() && fragment.isVisible())) {
                    PersonalAccountPopupPresenter.getInstance(getActivity()).dismissAllPopup();
                    showDistractionPopupWithTone(null);
                }
            }
            mLogUtility.info(LogUtilityConstants
                    .PA_ALL_FRAGMENT_RESTRICTION_SHOW_DRIVER_DISTRACTION_POP_EXIT);
        }
    }

    /**
     * @brief Displays the previously shown popup (valet mode) when distraction is removed.
     */
    public void showPreviousPopup() {
        mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_SHOW_PREVIOUS_POPUP);
        if (mShouldShowValetModeEntryPopup) {
            mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_PREVIOUS_POPUP_VALET_ENTRY);
            showValetModeEntryPopup();
            mShouldShowValetModeEntryPopup = false;
        } else if (mShouldShowValetModeDeactivateEntryPopup) {
            mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_PREVIOUS_POPUP_VALET_DEACTIVATE_ENTRY);
            mProfileBaseFragment.showValetModeDeactivateEntryPopup();
            mShouldShowValetModeDeactivateEntryPopup = false;
        } else {
            mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_NOT_SHOW_PREVIOUS_POPUP);

        }
    }

    /**
     * @brief Method which get executed when profile reorder is success in service side
     * @param status : status returned from service
     */
    @Override
    public void setProfileOrderSuccess(int status) {
        mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_PROFILE_ORDER_SUCCESS_STATUS, status);
    }

    /**
     * @brief Method which get executed when profile reorder is failure in service side.
     * @param status : status returned from service
     */
    @Override
    public void setProfileOrderFailure(int status) {
        mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_PROFILE_ORDER_FAILURE_STATUS, status);
    }

    /**
     * @brief Method to disable restriction mode in All Tab.
     */
    @Override
    public void disableRestrictionMode() {
        mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_DISABLE_RESTRICTION);
        mRestrictionStatus = false;
        if (mContext != null) {
            float enableText = PersonalAccountUtilities.getFloatFromId(mContext,
                    R.dimen.pa_text_enable_alpha_value);
            if (getValetModeStatus() == PersonalAccountConstants.VALET_MODE_NOT_ACTIVE) {
                mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_DISABLE_RESTRICTION_VALET_ACTIVE);
                if (mLinearLayout != null) {
                    mLinearLayout.setAlpha(enableText);
                    mLinearLayout.setSoundEffectsEnabled(true);
                }
                if (mInfoButton != null) {
                    mInfoButton.setSoundEffectsEnabled(true);
                    mInfoButton.setAlpha(enableText);
                }
                if (mValetModeButton != null) {
                    mValetModeButton.setAlpha(enableText);
                    mValetModeButton.setSoundEffectsEnabled(true);
                }
                PersonalAccountPopupPresenter.getInstance(mContext)
                        .dismissWithType(UiConstants.POPUP_DRIVER_DISTRACTION);
            } else {
                mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_DISABLE_RESTRICTION_VALET_NOT_ACTIVE);
                if (mInfoButton != null) {
                    mInfoButton.setSoundEffectsEnabled(true);
                    mInfoButton.setAlpha(enableText);
                }
            }
            if (PersonalAccountUtilities.isAddNameKeyboardShowing()) {
                openAddNewFragment();
            }
        } else {
            mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_DISABLE_RESTRICTION_CONTEXT_NULL);
        }
    }

    /**
     * @brief Method to activate valet mode
     */
    @Override
    public void activateValetMode() {
        mProfileAllTabPresenter.setRestrictionStatus(true);
        mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_ACTIVATE_VALET_MODE);
        mProfileBaseFragment.enableDisableEditView(false);
        float disableText = PersonalAccountUtilities.getFloatFromId(mContext,
                R.dimen.pa_text_disable_alpha_value);
        mLinearLayout.setAlpha(disableText);
        mLinearLayout.setSoundEffectsEnabled(false);
        mLinearLayout.setClickable(false);
        mLinearLayout.setFocusable(false);
        mValetModeButton.setAlpha(disableText);
        mValetModeButton.setSoundEffectsEnabled(false);
        mValetModeButton.setClickable(false);
        mValetModeButton.setFocusable(false);
        mProfileGridView.setAlpha(disableText);
        mProfileGridView.setClickable(false);
        mProfileGridView.setFocusable(false);
        mProfileGridView.setSoundEffectsEnabled(false);
    }

    /**
     * @brief Method to deactivate valet mode
     */
    @Override
    public void deactivateValetMode() {
        mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_DEACTIVATE_VALET_MODE);
        mProfileBaseFragment.enableDisableEditView(true);
        float enableText = PersonalAccountUtilities.getFloatFromId(mContext,
                R.dimen.pa_text_enable_alpha_value);
        float disableText = PersonalAccountUtilities.getFloatFromId(mContext,
                R.dimen.pa_text_disable_alpha_value);
        mProfileGridView.setAlpha(enableText);
        mProfileGridView.setClickable(true);
        mProfileGridView.setFocusable(true);
        mProfileGridView.setSoundEffectsEnabled(true);
        int ddStatus = mProfileAllTabPresenter.getDriverDistractionStatus();
        if (ddStatus == PersonalAccountConstants.JudgmentState.RESTRICTED) {
            mValetModeButton.setAlpha(disableText);
            mValetModeButton.setSoundEffectsEnabled(false);
            mLinearLayout.setAlpha(disableText);
            mLinearLayout.setSoundEffectsEnabled(false);
            mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_DEACTIVATE_VALET_MODE_DD_ON);
        } else {
            mValetModeButton.setAlpha(enableText);
            mValetModeButton.setSoundEffectsEnabled(true);
            mLinearLayout.setAlpha(enableText);
            mLinearLayout.setSoundEffectsEnabled(true);
            mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_DEACTIVATE_VALET_MODE_DD_OFF);
        }
        mValetModeButton.setClickable(true);
        mValetModeButton.setFocusable(true);
        mLinearLayout.setClickable(true);
        mLinearLayout.setFocusable(true);
    }

    /**
     * @brief Method to set visibility of max profile reached text
     * @param visibilityStatus : true for show, false for hide
     */
    @Override
    public void maxProfileReachedTextVisibility(boolean visibilityStatus) {
        if (visibilityStatus) {
            mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_MAX_REACHED_TEXT_VISIBLE);
            mTextMaxProfile.setVisibility(View.VISIBLE);
            mLinearLayout.setVisibility(View.GONE);
        } else {
            mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_MAX_REACHED_TEXT_INVISIBLE);
            mTextMaxProfile.setVisibility(View.INVISIBLE);
            mLinearLayout.setVisibility(View.VISIBLE);
            mLinearLayout.setEnabled(true);
        }
    }

    @Override
    public void showDriverDistractionPopupWithTone(PersonalAccountData personalAccountData) {
        showMemorySeatNotRecallPopup(personalAccountData);
    }

    /**
     * @brief Method to handle click event of grid view adapter item.
     * @param parent   : The AdapterView where the click happened.
     * @param view     : The view within the AdapterView that was clicked (this
     *                 will be a view provided by the adapter)
     * @param position : The position of the view in the adapter.
     * @param id       : The row id of the item that was clicked.
     */
    @Override
    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
        mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_ITEM_CLICK_POSITION, position);
        mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_ITEM_CLICK_ID, (int) id);
        int mProfileSwitchStatus = getAccountSwitchStatus();
        if (mAllProfiles != null && mAllProfiles.size() != UiConstants.DATA_VALUE_ZERO
                && mProfileSwitchStatus == PersonalAccountConstants.ACCOUNT_SWITCH_COMPLETED
                && !mProfileAllTabPresenter.getRestrictionStatus()) {
            mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_ITEM_CLICK_ALL_PROFILE_NOT_NULL);
            int valetModeStatus = getValetModeStatus();
            if (valetModeStatus == PersonalAccountConstants.VALET_MODE_NOT_ACTIVE) {
                mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_ITEM_CLICK_VALET_NOT_ACTIVE);
                PersonalAccountData selectedAccount = mAllProfiles.get(position);
                int activeStatus = selectedAccount.isSelected();
                // Check whether the account is active to switch tab or switch account accordingly.
                if (activeStatus == UiConstants.ACTIVE_ACCOUNT) {
                    mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_ITEM_CLICK_SWITCH_TO_EDIT);
                    switchToEditTab();
                } else {
                    mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_ITEM_CLICK_SWITCH_ACCOUNT);
                    PersonalAccountUtilities.setPopupLoadingFlag(true);
                    mProfileAllTabPresenter.switchAccount(selectedAccount.getId());
                }
            } else {
                mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_ITEM_CLICK_VALET_ACTIVE);
            }
        } else {
            mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_ITEM_CLICK_ALL_PROFILE_NULL);
        }
    }

    /**
     * @brief Method to handle click event of view.
     * @param view : View clicked.
     */
    @Override
    public void onClick(View view) {
        int driverDistractionStatus = mProfileAllTabPresenter.getDriverDistractionStatus();
        if (SystemClock.elapsedRealtime() - mLastClickTime < UiConstants.ONE_SECOND) {
            mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_ON_CLICK_MULTIPLE_ONCLICK);
            return;
        }
        mLastClickTime = SystemClock.elapsedRealtime();
        int viewId = view.getId();
        if (!mProfileAllTabPresenter.getRestrictionStatus()) {
            mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_ON_CLICK_NO_RESTRICTION_FOR_CLICK);
            if (driverDistractionStatus == PersonalAccountConstants.JudgmentState.RESTRICTED) {
                mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_ON_CLICK_DD_ON);
                showDistractionPopupWithTone(null);
            } else {
                mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_ON_CLICK_DD_OFF);
                switch (viewId) {
                    case R.id.linear_layout_add_new:
                        openAddNewFragment();
                        break;
                    case R.id.layout_image_profile_info:
                        showInfoPage();
                        break;
                    case R.id.layout_valet_button:
                        showValetModeEntryPopup();
                        break;
                    default:
                        mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_ON_CLICK_VIEW_NULL);
                        break;
                }
            }
        } else if (viewId == R.id.layout_image_profile_info) {
            if (driverDistractionStatus == PersonalAccountConstants.JudgmentState.RESTRICTED) {
                mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_ON_CLICK_DD_ON);
                showDistractionPopupWithTone(null);
            } else {
                showInfoPage();
            }
        } else {
            mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_ON_CLICK_RESTRICTION_FOR_CLICK);
        }
    }

    /**
     * Method to show valet mode entry popup
     */
    private void showValetModeEntryPopup() {
        if (!mShowValetEntryPopup) {
            PersonalAccountValetModeEntryPopup valetModeEntryPopup
                    = new PersonalAccountValetModeEntryPopup(mContext);
            valetModeEntryPopup.setDismissListener(this);
            valetModeEntryPopup.setValetModeConfirmEntryReceiver(this);
            valetModeEntryPopup.showPopup(null);
        } else {
            mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_SHOW_VALETMODE_ENTRY_POPUP);
        }
    }

    /**
     * @brief Method to open add new account fragment
     */
    private void openAddNewFragment() {
        mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_OPEN_ADD_NEW);
        if (mIsStateAlreadySaved) {
            mPendingShowDialog = true;
            mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_OPEN_ADD_NEW_INSTANCE_SAVED);
        } else {
            if (getFragmentManager() != null) {
                Fragment addNameDialogFragment = getFragmentManager().findFragmentByTag(UiConstants
                        .PA_ADD_NAME_FRAGMENT);
                if (addNameDialogFragment == null) {
                    PersonalAccountUtilities.setAddNameKeyboardShowing(false);
                    PersonalAccountUtilities.setChangeNameKeyboardShowing(false);
                    FragmentTransaction addNameTransaction = getFragmentManager().beginTransaction();
                    PersonalAccountAddNameFragment addNameFragment = new PersonalAccountAddNameFragment();
                    addNameFragment.setFullScreen(false);
                    addNameFragment.show(addNameTransaction, UiConstants.PA_ADD_NAME_FRAGMENT);
                    PersonalAccountUtilities.setEditAvatar(false);
                } else {
                    mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_OPEN_ADD_NEW_FRAGMENT);
                }
            } else {
                mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_OPEN_ADD_NEW_FRAGMENT_ADDNAME_TRANSACTION_NULL);
            }
        }
    }

    /**
     * @brief Method to notify maybe later
     */
    public void notifyMayBeLater() {
        FragmentTransaction addNameTransaction = getFragmentManager().beginTransaction();
        PersonalAccountAddNameFragment addNameFragment = new PersonalAccountAddNameFragment();
        addNameFragment.setFullScreen(false);
        addNameFragment.show(addNameTransaction, UiConstants.PA_ADD_NAME_FRAGMENT);
        PersonalAccountUtilities.setEditAvatar(false);
    }


    /**
     * @brief Method to show driver distraction popup with bonk tone
     */
    private void showDistractionPopupWithTone(String text) {
        mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_POPUP_WITH_BONK_TONE);
        mProfileAllTabPresenter.playBonkTone();
        PersonalAccountDriverDistractionPopup personalAccountDriverDistractionPopup =
                new PersonalAccountDriverDistractionPopup(mContext);
        String popupText;
        if (text == null) {
            popupText = mContext.getString(hmi.common.resources.R.string.pa_title_feature_not_available);
        } else {
            popupText = "";
        }
        personalAccountDriverDistractionPopup.setDismissListener(this);
        personalAccountDriverDistractionPopup.setPopupText(popupText);
        personalAccountDriverDistractionPopup.showPopup(null);
    }

    /**
     * @brief Method to show memory not recall popup when profile in vehicle is in motion
     */
    private void showMemorySeatNotRecallPopup(PersonalAccountData personalAccountData) {
        mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_POPUP_WITH_BONK_TONE);
        PersonalAccountMemorySeatNotRecallPopup personalAccountMemorySeatNotRecallPopup =
                new PersonalAccountMemorySeatNotRecallPopup(mContext);
        personalAccountMemorySeatNotRecallPopup.showPopup(personalAccountData);
    }

    /**
     * @brief Method used to show info page.
     */
    private void showInfoPage() {
        mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_SHOW_INFO_PAGE);
        FragmentTransaction infoProfileTransaction;
        if (getFragmentManager() != null) {
            infoProfileTransaction = getFragmentManager().beginTransaction();
            PersonalAccountInfoDialogFragment newFragment = new PersonalAccountInfoDialogFragment();
            int vehicleModelStatus = mProfileAllTabPresenter.getVehicleModel();
            newFragment.setVehicleModel(vehicleModelStatus);
            newFragment.show(infoProfileTransaction, UiConstants.PA_INFO_FRAGMENT);
        } else {
            mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_SHOW_INFO_PAGE_FRAGMENT_MANAGER_NULL);
        }
    }

    /**
     * @brief Method to load and reload All profile view.
     */
    public void loadAllProfileView() {
        mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_LOAD_VIEW);
        mProfileAllTabPresenter.loadAllProfileView();
    }

    /**
     * @brief Method to switch multi page tab.
     */
    private void switchToEditTab() {
        mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_SWITCH_TO_EDIT_TAB);
        if (mProfileBaseFragment != null) {
            mProfileBaseFragment.switchTabView(UiConstants.EDIT_PROFILE_TAB_INDEX, DEFAULT_STATUS_FALSE);
        } else {
            mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_SWITCH_TO_EDIT_TAB_FAILED);
        }
    }

    /**
     * @brief Method to execute reader action when profile item is dropped.
     * @param view  : View currently touched ( Account item ).
     * @param event : Motion event detected.
     * @return boolean : Status of drop action.
     */
    protected boolean dropProfileItem(View view, DragEvent event) {
        mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_DROP_PROFILE_ITEM_ENTRY);
        boolean dropStatus = true;
        if (event != null) {
            mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_DROP_PROFILE_ITEM_EVENT_NOT_NULL);
            if (event.getLocalState() == view) {
                mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_DROP_PROFILE_ITEM_LOCAL_STATE_EQUAL_VIEW);
                dropStatus = false;
            } else {
                mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_DROP_PROFILE_ITEM_LOCAL_STATE_NOT_EQUAL_VIEW);
                View droppedView = (View) event.getLocalState();
                // Get profile item to be dropped from Grid view
                if (droppedView != null) {
                    mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_DROP_PROFILE_ITEM_DROP_VIEW_NOT_NULL);
                    // Get item to be dropped from Grid view
                    PersonalAccountData dropItem = ((PersonalAccountListAdapter.SourceViewHolder)
                            droppedView.getTag()).getProfileItem();
                    GridView parent = (GridView) droppedView.getParent();
                    PersonalAccountListAdapter adapter = (PersonalAccountListAdapter) parent
                            .getAdapter();
                    List<PersonalAccountData> profileList = adapter.getItems();
                    // Target where the profile item is to be inserted
                    PersonalAccountData targetItem = ((PersonalAccountListAdapter
                            .SourceViewHolder) view.getTag()).getProfileItem();
                    reorderAccountItems(profileList, dropItem, targetItem);
                    List<String> profileOrder = new ArrayList<>();
                    for (int index = 0; index < profileList.size(); index++) {
                        profileOrder.add(String.valueOf(profileList.get(index).getId()));
                    }
                    adapter.notifyDataSetChanged();
                    // Set reordered status to service.
                    mProfileAllTabPresenter.setProfileOrder(profileOrder);

                    // Load all profile view for order change
                    loadAllProfileView();
                } else {
                    mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_DROP_PROFILE_ITEM_DROP_VIEW_NULL);
                }
            }
        } else {
            mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_DROP_PROFILE_ITEM_EVENT_NULL);
        }
        mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_DROP_PROFILE_ITEM_EXIT);
        return dropStatus;
    }

    /**
     * @brief Method for reordering accounts
     * @param items      : List of instance of account data in order
     * @param dropItem   : Item to be dropped
     * @param targetItem : Item on which the account is dropped
     */
    private void reorderAccountItems(List<PersonalAccountData> items, PersonalAccountData
            dropItem, PersonalAccountData targetItem) {
        mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_REORDER_ITEMS_ENTRY);
        if (targetItem != null) {
            mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_REORDER_TARGET_ITEM_NOT_NULL);
            int index = items.indexOf(targetItem);
            mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_REORDER_TARGET_ITEM, "reorderIndex" + index);
            items.remove(dropItem);
            items.add(index, dropItem);
        } else {
            mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_REORDER_TARGET_ITEM_NULL);
        }
        mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_REORDER_ITEMS_EXIT);
    }

    /**
     * @brief Method to disable account switching
     */
    public void disableAccountSwitch() {
        mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_DISABLE_ACCOUNT_SWITCH);
    }

    /**
     * @brief Method to enable account switching
     */
    public void enableAccountSwitch() {
        mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_ENABLE_ACCOUNT_SWITCH);
    }

    /**
     * @brief Method to get driver distraction status
     */
    public int getDriverDistractionStatus() {
        int driverDistractionStatus = mProfileAllTabPresenter.getDriverDistractionStatus();
        mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_GET_DD_STATUS, driverDistractionStatus);
        return driverDistractionStatus;
    }

    /**
     * @brief Method to get valet mode status
     * @return int : valet mode status
     */
    public int getValetModeStatus() {
        int valetModeStatus = mProfileAllTabPresenter.getValetModeStatus();
        mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_GET_VALET_STATUS, valetModeStatus);
        return valetModeStatus;
    }

    /**
     * @brief Method to get account switch status
     * @return int : account switch status
     */
    public int getAccountSwitchStatus() {
        int accountSwitchStatus = mProfileAllTabPresenter.getAccountSwitchStatus();
        mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_GET_ACCOUNT_SWITCH_STATUS, accountSwitchStatus);
        return accountSwitchStatus;
    }

    /**
     * @brief Method to handle valet mode keypad entry
     */
    @Override
    public void onValetModeConfirmEntry() {
        mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_VALET_CONFIRM_POPUP_ENTRY);
        if (getFragmentManager() != null) {
            Fragment valetModeKeypadActivationDialogFragment = getFragmentManager()
                    .findFragmentByTag(UiConstants.PA_VALET_MODE_KEYPAD_FRAGMENT);
            if (valetModeKeypadActivationDialogFragment == null) {
                FragmentTransaction valetModeKeypadActivationTransaction = getFragmentManager().beginTransaction();
                PersonalAccountValetKeypadFragment valetModeKeypadActivation
                        = new PersonalAccountValetKeypadFragment();
                valetModeKeypadActivation.setKeyPadMode(true);
                valetModeKeypadActivation.setFullScreen(false);
                valetModeKeypadActivation.show(valetModeKeypadActivationTransaction,
                        UiConstants.PA_VALET_MODE_KEYPAD_FRAGMENT);
            } else {
                mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_VALET_CONFIRM_KEYPAD_FRAGMENT_AVAILABLE);
            }
        } else {
            mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_VALET_CONFIRM_KEYPAD_ACTIVATION_TRANSACTION_NULL);
        }
        mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_VALET_CONFIRM_POPUP_EXIT);
    }

    /**
     * @brief Method to handle restriction cancel
     */
    @Override
    public void onRestrictionCancel() {
        mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_SET_RESTRICTION_CANCEL);
        mProfileAllTabPresenter.setRestrictionStatus(false);
    }

    /**
     * @brief Method to update valet mode entry popup show status
     * @param status : true for visible; false for not visible
     */
    @Override
    public void onValetModeEntryPopupShow(boolean status) {
        mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_VALET_ENTRY_POPUP_SHOW, status);
        mShowValetEntryPopup = status;
    }

    /**
     * @brief Method to update valet mode deactivated entry popup show status
     * @param status : true for visible; false for not visible
     */
    @Override
    public void onValetModeDeactivateEntryPopupShow(boolean status) {
        mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_VALET_DEACTIVATE_ENTRY_POPUP_SHOW, status);
    }

    /**
     * @brief DD popup visibility status.
     * @param status : true for visible; false for not visible
     */
    @Override
    public void onDdPopupShowStatus(boolean status) {
        mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_DD_POPUP_SHOW, status);
        if (!status && mShouldShowValetModeEntryPopup && mRestrictionStatus) {
            mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_DD_POPUP_SHOW_VALET_ENTRY);
            mShouldShowValetModeEntryPopup = false;
        } else if (!status && mShouldShowValetModeDeactivateEntryPopup && mRestrictionStatus) {
            mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_DD_POPUP_SHOW_VALET_DEACTIVATE_ENTRY);
            mShouldShowValetModeDeactivateEntryPopup = false;
        } else {
            mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_DD_POPUP_NOT_VISIBLE, status);
        }
    }

    /**
     * @brief Method is called when fragment is first attached to its context
     * @param context : Instance of context
     */
    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_ON_ATTACH_ENTRY);
        if (context instanceof PersonalAccountThemeBaseActivity) {
            ((PersonalAccountThemeBaseActivity) context).setRootUpdater(UiConstants.PA_ALL_TAB_FRAGMENT, this);
        } else {
            mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_ON_ATTACH_ENTRY);
        }
        mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_ON_ATTACH_EXIT);
    }

    /**
     * @brief Method used to update root view changes
     */
    @Override
    public void onRootViewUpdate() {
        if (mProfileItemAdapter != null) {
            mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_ON_ROOT_VIEW_UPDATE);
            mProfileItemAdapter.notifyDataSetChanged();
        }
    }

    /**
     * @brief Method used for setting the profile item drag listener
     * @param mAccountDragListener : Instance of IPersonalAccountDragListener
     */
    public void setAccountDragListener(IPersonalAccountDragListener mAccountDragListener) {
        mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_SET_ACCOUNT_DRAG_LISTENER);
        this.mAccountDragListener = mAccountDragListener;
    }

    /**
     * update the profile item drag status
     *
     * @param status drag status of profile item
     */
    public void showDragBackground(boolean status) {
        mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_SHOW_DRAG_BG_STATUS, status);
        if (this.mAccountDragListener != null) {
            mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_SHOW_DRAG_BG_DRAG_LISTENER_NOT_NULL);
            if (status) {
                mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_SHOW_DRAG_BG_DRAG_STARTED);
                this.mAccountDragListener.onDragStarted();
            } else {
                mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_SHOW_DRAG_BG_DRAG_ENDED);
                this.mAccountDragListener.onDragEnded();
            }
        } else {
            mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_SHOW_DRAG_BG_DRAG_LISTENER_NULL);
        }
    }

    /**
     * @brief Method to set setHardKeyMemorySeatToAccount
     */
    public void setHardKeyMemorySeatToAccount(int accountId, int memorySeat) {
        int status = mProfileAllTabPresenter.setHardKeyMemorySeatToAccount(accountId, memorySeat);
        if (status == PersonalAccountConstants.OperationStatus.SUCCESS) {
            mProfileAllTabPresenter.updateProfileViewWithMemorySeat();
        }
    }

    /**
     * @brief Class to listener all tab drag events
     */
    private class DragAvatarListener implements View.OnDragListener {

        /**
         * Instance of LogUtility
         */
        private final LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);

        /**
         * @brief Method to handle onDrag
         * @param view  : View clicked.
         * @param event : Drag event type.
         * @return Status : Status of drag operation.
         */
        @Override
        public boolean onDrag(View view, DragEvent event) {
            boolean result = true;
            if (event != null && view != null) {
                int action = event.getAction();
                mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_ON_DRAG_ACTION, action);
                switch (action) {
                    case DragEvent.ACTION_DRAG_STARTED:
                        mDragview = view;
                        showDragBackground(true);
                        break;
                    case DragEvent.ACTION_DRAG_LOCATION:
                    case DragEvent.ACTION_DRAG_ENTERED:
                    case DragEvent.ACTION_DRAG_EXITED:
                        // Do nothing.
                        break;
                    case DragEvent.ACTION_DRAG_ENDED:
                        mDragview = null;
                        showDragBackground(false);
                        break;
                    case DragEvent.ACTION_DROP:
                        // Initiate drop dragged item.
                        result = dropProfileItem(view, event);
                        break;
                    default:
                        result = false;
                        break;

                }
            } else {
                mLogUtility.info(LogUtilityConstants.PA_ALL_FRAGMENT_ON_DRAG_ACTION_NULL,
                        "View or drag event is null");
            }
            return result;
        }
    }

    /**
     * @brief Interface to notify ign off status to fragment.
     */
    public void onIgnOffEvent() {
        mLogUtility.info(LogUtilityConstants.PA_ALL_TAB_FRAGMENT_IGN_OFF_EVENT);
        if (mDragview != null) {
            mDragview.cancelDragAndDrop();
        }
    }

    /**
     * @brief fetch Context Available status
     * @return mIsContextAvailable
     */
    public boolean ismContextAvailable() {
        return mIsContextAvailable;
    }

    /**
     * @brief set context status availabiity
     * @param contextAvailable : value to set context available
     */
    public void setmContextAvailable(boolean contextAvailable) {
        mIsContextAvailable = contextAvailable;
    }
}