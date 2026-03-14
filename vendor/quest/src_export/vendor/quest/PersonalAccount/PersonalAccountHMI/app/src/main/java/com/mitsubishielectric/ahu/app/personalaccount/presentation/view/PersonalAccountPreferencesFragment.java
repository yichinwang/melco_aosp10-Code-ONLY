/**
 * @file        PersonalAccountPreferencesFragment.java
 * @brief       This Class loads of Profile Preference Fragment Class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED.
 * @author      Rohith Krishnan
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.view;

import android.os.Bundle;
import android.os.SystemClock;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.personalaccount.R;
import com.mitsubishielectric.ahu.app.personalaccount.common.PersonalAccountUtilities;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.LogUtilityConstants;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.UiConstants;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter.PersonalAccountPreferencePresenter;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.util.Objects;



/**
 * @brief PersonalAccountPreferencesFragment loads the fragment  Profile Preference.
 */
public class PersonalAccountPreferencesFragment extends PersonalAccountDialogFragment implements View
        .OnClickListener, IPersonalAccountPreferenceView, PersonalAccountDialogFragment.OnDismissListener {

    /**
     * Instance of PersonalAccountPreferencePresenter.
     */
    private final PersonalAccountPreferencePresenter mProfilePreferencePresenter =
            new PersonalAccountPreferencePresenter(this);

    /**
     * Instance of new profile data.
     */
    private PersonalAccountData mNewPersonalAccountData;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);

    /**
     * Decor View for dialog.
     */
    private View mDialogDecorView;

    /**
     * Variable to track event time
     */
    private long mLastClickTime = 0;

    /**
     * @brief Constructor of PersonalAccountPreferencesFragment.
     */
    public PersonalAccountPreferencesFragment() {
        super();
        mLogUtility.info(LogUtilityConstants.PA_PREFERENCES_CONSTRUCTOR);
        // Set cancelable as false.
        super.setCancelable(false);
    }

    /**
     * Method to set custom style for the fragment
     *
     * @param savedInstanceState The Saved instance
     */
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(STYLE_NORMAL, R.style.DialogTheme);
    }

    /**
     * @brief Method invokes when view is created.
     * @param inflater           LayoutInflater object that can be used to inflate any views
     *                           in the fragment.
     * @param container          Contains the view to be attached.
     * @param savedInstanceState Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle).
     * @return View: View of profile cancel edit fragment.
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        mLogUtility.info(LogUtilityConstants.PA_PREFERENCES_ON_CREATE_VIEW);
        mDialogDecorView = Objects.requireNonNull(getDialog().getWindow()).getDecorView();
        // Get account data
        if (getArguments() != null) {
            mNewPersonalAccountData = getArguments().getParcelable(UiConstants
                    .PA_DATA_BUNDLE_KEY);
        } else {
            mLogUtility.info(LogUtilityConstants.PA_PREFERENCES_FRAGMENT_ON_CREATE_VIEW_NULL);
        }
        // Load buttons.
        View view = inflater.inflate(R.layout.fragment_dialog_preferences_profile, container,
                false);
        mDialogDecorView.setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
        setFullScreen(false);
        // To load screen components ( Button , Text etc)
        loadComponents(view);
        return view;
    }

    /**
     * @brief Method when view clicked.
     * @param view : Clicked view.
     */
    @Override
    public void onClick(View view) {
        mLogUtility.info(LogUtilityConstants.PA_PREFERENCES_ON_CLICK_ENTRY);
        if (view != null) {
            if (SystemClock.elapsedRealtime() - mLastClickTime < UiConstants.ONE_SECOND) {
                return;
            }
            mLastClickTime = SystemClock.elapsedRealtime();
            int viewId = view.getId();
            mLogUtility.info(LogUtilityConstants.PA_PREFERENCES_ON_CLICK_VIEW_ID, viewId);
            switch (viewId) {

                case R.id.image_back_btn:
                    dismiss();
                    break;

                case R.id.image_cancel_btn_layout:
                    // Display cancel dialog.
                    displayCancelScreen();
                    break;

                case R.id.button_restore_default:
                    // Save profile wih current account preference.
                    saveProfileWithPreference(UiConstants.ACCOUNT_DEFAULT_PREFERENCE);
                    break;

                case R.id.button_keep_current:
                    // Save profile wih default account preference.
                    saveProfileWithPreference(UiConstants.ACCOUNT_KEEP_CURRENT_PREFERENCE);
                    break;

                default:
                    mLogUtility.info(LogUtilityConstants.PA_PREFERENCES_FRAGMNT_ONCLICK_UNKNOWN_VIEW);
                    break;
            }
        } else {
            mLogUtility.info(LogUtilityConstants.PA_PREFERENCES_FRAGMNT_ONCLICK_NULL);
        }
    }

    /**
     * @brief Method to notify profile created successfully.
     */
    @Override
    public void profileCreationSuccess() {
        mLogUtility.info(LogUtilityConstants.PA_PREFERENCES_PROFILE_CREATION_SUCCESS);
        // To reload content in profile tabs.
        Fragment parentFragment = getParentFragment();
        if (parentFragment instanceof PersonalAccountBaseFragment) {
            mNewPersonalAccountData.setPopUpSize(UiConstants.POPUP_SIZE_SMALL);
            ((PersonalAccountBaseFragment) parentFragment).onAccountLoading(mNewPersonalAccountData);
        } else {
            mLogUtility.info(LogUtilityConstants.PA_PREFERENCES_FRAGMNT_PROFILE_CREATION_SUCCESS_UNKNOWN_PARENT);
        }
        // Clear all dialogs.
        clearDialogs();
    }

    /**
     * @brief Method to notify failure in profile creation.
     */
    @Override
    public void profileCreationFailed() {
        mLogUtility.info(LogUtilityConstants.PA_PREFERENCES_PROFILE_CREATION_FAILED);
        clearDialogs();
    }

    /**
     * @brief Method to notify popup dismiss.
     */
    @Override
    public void onDismiss() {
        mLogUtility.info(LogUtilityConstants.PA_PREFERENCES_ON_DISMISS);
        // Hide menu bar on closing top popup.
        hideMenuBar();
    }

    /**
     * @brief Method is called on start
     */
    @Override
    public void onStart() {
        super.onStart();
        mDialogDecorView.setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
        Objects.requireNonNull(getDialog().getWindow()).setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
    }

    /**
     * @brief Method to load screen components.
     * @param view : Current View.
     */
    private void loadComponents(View view) {
        mLogUtility.info(LogUtilityConstants.PA_PREFERENCES_LOAD_COMPONENTS_ENTRY);
        if (view != null) {
            // Display image from external apk
            ImageView imageBack = view.findViewById(R.id.image_back_btn);
            imageBack.setOnClickListener(this);

            // Display image from external apk
            LinearLayout linearLayoutClose = view.findViewById(R.id.image_cancel_btn_layout);
            linearLayoutClose.setOnClickListener(this);

            // Display image from external apk
            Button buttonKeepCurrent = view.findViewById(R.id.button_keep_current);
            buttonKeepCurrent.setOnClickListener(this);

            // Display image from external apk
            Button buttonRestoreDefault = view.findViewById(R.id.button_restore_default);
            buttonRestoreDefault.setOnClickListener(this);
        } else {
            mLogUtility.info(LogUtilityConstants.PA_PREFERENCES_FRAGMNT_LOAD_COMPONENTS_LOAD_SCREEN_VIEW_NULL);
        }
    }

    /**
     * @brief Method to save or create profile with preference status.
     * @param preferenceStatus : Status of preference
     */
    private void saveProfileWithPreference(int preferenceStatus) {
        mProfilePreferencePresenter.setRestrictionStatus(true);
        mLogUtility.info(LogUtilityConstants.PA_PREFERENCES_SAVE_PROFILE_PREFERENCE_STATUS, preferenceStatus);
        mProfilePreferencePresenter.addProfile(mNewPersonalAccountData.getName(),
                mNewPersonalAccountData.getAvatarData().getAvatarId(), preferenceStatus);
        PersonalAccountUtilities.dismissAllDialogs(getFragmentManager());
    }

    /**
     * @brief Method to display cancel edit screen.
     */
    private void displayCancelScreen() {
        mLogUtility.info(LogUtilityConstants.PA_PREFERENCES_DISPLAY_CANCEL_SCREEN);
        FragmentManager fragmentManager = getFragmentManager();
        if (fragmentManager != null) {
            FragmentTransaction cancelTransaction = fragmentManager.beginTransaction();
            PersonalAccountConfirmDialogFragment cancelFragment = new PersonalAccountConfirmDialogFragment();
            cancelFragment.setOnDismissListener(this);
            cancelFragment.show(cancelTransaction, UiConstants
                    .PA_CANCEL_EDIT_FRAGMENT);
        } else {
            mLogUtility.warn(LogUtilityConstants.PA_PREFERENCES_FRAGMNT_DISPLAY_CANCEL_SCREEN_TRANSCATN_NULL);
        }
    }
}
