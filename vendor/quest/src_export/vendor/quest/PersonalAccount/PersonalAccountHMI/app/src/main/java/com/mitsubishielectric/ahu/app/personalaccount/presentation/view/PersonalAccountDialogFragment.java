/**
 * @file        PersonalAccountDialogFragment.java
 * @brief       This Class loads of base DialogFragment.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION .
 *              ALL RIGHTS RESERVED.
 * @author      Rohith Krishnan
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.view;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.personalaccount.R;
import com.mitsubishielectric.ahu.app.personalaccount.common.PersonalAccountUtilities;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.LocalProperties;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.LogUtilityConstants;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.UiConstants;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter.PersonalAccountDialogPresenter;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.util.Objects;



/**
 * @brief PersonalAccountDialogFragment loads base DialogFragment.
 */
public class PersonalAccountDialogFragment extends DialogFragment implements IPersonalAccountDialogView {

    /**
     * Instance of OnDismissListener.
     */
    protected OnDismissListener mOnDismissListener;

    /**
     * Instance of Personal Account Dialog Presenter.
     */
    private PersonalAccountDialogPresenter mPersonalAccountDialogPresenter;

    /**
     * Decor View for dialog.
     */
    private View mDialogDecorView;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);
    private boolean mIsFullScreen = true;

    /**
     * @brief Constructor of PersonalAccountDialogFragment.
     */
    public PersonalAccountDialogFragment() {
        mLogUtility.info(LogUtilityConstants.PA_DIALOG_FRAGMENT_CONSTRUCTOR);
        super.setStyle(STYLE_NORMAL, R.style.DialogTheme);
    }

    /**
     * @brief Method invokes when view is created.
     * @param view : Contains the view to be attached.
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                            onSaveInstanceState(Bundle).
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        mLogUtility.info(LogUtilityConstants.PA_DIALOG_FRAGMENT_ON_VIEW_CREATED);
        mDialogDecorView = Objects.requireNonNull(getDialog().getWindow()).getDecorView();
        // Initialize presenter object.
        mPersonalAccountDialogPresenter = new PersonalAccountDialogPresenter(this);
        if (isFullScreen()) {
            Objects.requireNonNull(getDialog().getWindow()).setLayout(ViewGroup.LayoutParams
                    .MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        } else {
            mLogUtility.info(LogUtilityConstants.PA_DIALOG_FRAGMENT_ON_VIEW_CREATED_NOT_IN_FULL_SCREEN);
        }
    }

    /**
     * @brief Called when the Fragment is visible to the user.
     */
    @Override
    public void onStart() {
        super.onStart();
        mLogUtility.info(LogUtilityConstants.PA_DIALOG_FRAGMENT_ON_START);
        //Start observing account property when dialog display.
        if (mPersonalAccountDialogPresenter != null) {
            mPersonalAccountDialogPresenter.startObserving();
        } else {
            mLogUtility.warn(LogUtilityConstants.PA_DIALOG_FRAGMENT_ON_START_PA_NULL_PRESENTER);
        }
        if (isFullScreen()) {
            Dialog dialog = getDialog();
            if (dialog != null) {
                int width = ViewGroup.LayoutParams.MATCH_PARENT;
                int height = ViewGroup.LayoutParams.MATCH_PARENT;
                Objects.requireNonNull(dialog.getWindow()).setLayout(width, height);
                setDialogWindowDecoration();
            }
        } else {
            mLogUtility.info(LogUtilityConstants.PA_DIALOG_FRAGMENT_ON_START_NOT_IN_FULLSCREEN);
            mDialogDecorView.setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
        }
    }

    /**
     * @brief Method to check whether full screen is needed.
     * @return boolean : Status.
     */
    protected boolean isFullScreen() {
        mLogUtility.info(LogUtilityConstants.PA_DIALOG_FRAGMENT_FULL_SCREEN);
        return mIsFullScreen;
    }

    /**
     * @brief Method to check whether full screen is needed.
     * @return boolean : Status.
     */
    protected void setFullScreen(boolean isFullScreen) {
        mLogUtility.info(LogUtilityConstants.PA_DIALOG_FRAGMENT_FULL_SCREEN);
        this.mIsFullScreen = isFullScreen;

    }

    /**
     * @brief Method to build custom Dialog container.
     * @param savedInstanceState : The last saved instance state of the Fragment,
     *                            or null if this is a freshly created Fragment.
     * @return Dialog: Return a new Dialog instance to be displayed by the Fragment.
     */
    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        mLogUtility.info(LogUtilityConstants.PA_DIALOG_FRAGMENT_CREATE_DIALOG);
        Dialog dialog = super.onCreateDialog(savedInstanceState);
        setDialogWindowDecoration();
        dialog.setCancelable(true);
        setCancelable(true);
        dialog.setCanceledOnTouchOutside(true);
        return dialog;
    }

    /**
     * @brief Method to dismiss the current dialog.
     */
    @Override
    public void dismiss() {
        if (mLogUtility == null) {
            mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);
        }
        mLogUtility.info(LogUtilityConstants.PA_DIALOG_FRAGMENT_DISMISS);
        if (getDialog() != null) {
            setDialogWindowDecoration();
            if (mOnDismissListener != null) {
                mOnDismissListener.onDismiss();
            } else {
                mLogUtility.info(LogUtilityConstants.PA_DIALOG_FRAGMENT_DISMISS_LISTNER_NULL);
            }
        } else {
            mLogUtility.info(LogUtilityConstants.PA_DIALOG_FRAGMENT_DISMISS_DIALOG_NULL);
        }
        super.dismissAllowingStateLoss();
        //Stop observing account property when dialog close.
        if (mPersonalAccountDialogPresenter != null) {
            mPersonalAccountDialogPresenter.stopObserving();
        } else {
            mLogUtility.info(LogUtilityConstants.PA_DIALOG_FRAGMENT_DISMISS_PRESENTER_NULL);
        }
    }

    /**
     * @brief Method to notify driver distraction.
     */
    @Override
    public void enableRestrictionMode() {
        mLogUtility.info(LogUtilityConstants.PA_DIALOG_FRAGMENT_ENABLE_DD_MODE);
        FragmentManager manager = getFragmentManager();
        if (manager != null) {
            Fragment prev = manager.findFragmentByTag(UiConstants.PA_POPUP_SIZE_FRAGMENT);
            Fragment avatarCategoryFragment = manager.findFragmentByTag(UiConstants.PA_AVATAR_CATEGORY_FRAGMENT);
            Fragment chooseAvatarFragment = manager.findFragmentByTag(UiConstants.PA_CHOOSE_AVATAR_FRAGMENT);
            if ((avatarCategoryFragment != null && avatarCategoryFragment.isAdded())
                    || (chooseAvatarFragment != null && chooseAvatarFragment.isAdded())) {
                LocalProperties.getInstance().setSetupCancelled(false);
            }
            if (prev == null) {
                mLogUtility.info(LogUtilityConstants.PA_DIALOG_FRAGMENT_ENABLE_DD_MODE_CLEAR_DIALOGS);
                clearDialogs();
            } else {
                mLogUtility.info(LogUtilityConstants
                        .PA_DIALOG_FRAGMENT_ENABLE_DD_MODE_DIALOG_WITHOUT_AFFECT_DISTRACTION);
            }
        } else {
            mLogUtility.info(LogUtilityConstants.PA_DIALOG_FRAGMENT_ENABLE_DD_MODE_FRAGMNT_MNGR_NULL);
        }
    }

    /**
     * @brief Method to notify driver distraction ended.
     */
    @Override
    public void disableRestrictionMode() {
        mLogUtility.info(LogUtilityConstants.PA_DIALOG_FRAGMENT_DISABLE_DD_MODE);
        // Nothing to do
    }

    /**
     * @brief Method to notify rvc state change
     */
    @Override
    public void onRvcStateChanged() {
        Handler handler = new Handler(Looper.getMainLooper());
        handler.post(new Runnable() {
            @Override
            public void run() {
                setDialogWindowDecoration();
            }
        });
    }

    /**
     * @brief Method to clear all dialogs in the account.
     */
    public void clearDialogs() {
        mLogUtility.info(LogUtilityConstants.PA_DIALOG_FRAGMENT_CLEAR_DIALOGS);
        // Id of all fragments in the add new profile functionality.
        String[] fragments = {UiConstants.PA_ADD_NAME_FRAGMENT,
            UiConstants.PA_CHOOSE_AVATAR_FRAGMENT,
            UiConstants.PA_PREFERENCE_FRAGMENT,
            UiConstants.PA_CANCEL_EDIT_FRAGMENT,
            UiConstants.PA_DELETE_FRAGMENT,
            UiConstants.PA_CHANGE_NAME_FRAGMENT,
            UiConstants.PA_CHANGE_AVATAR_FRAGMENT,
            UiConstants.PA_INFO_FRAGMENT,
            UiConstants.PA_VALET_MODE_KEYPAD_FRAGMENT,
            UiConstants.PA_AVATAR_CATEGORY_FRAGMENT,
            UiConstants.PA_CLOUD_INFO_FRAGMENT};
        FragmentManager accountFragmentManager = getFragmentManager();
        FragmentTransaction clearTransaction = null;
        // Clear all dialogs
        if (accountFragmentManager != null) {
            clearTransaction = accountFragmentManager.beginTransaction();
            for (String popupName : fragments) {
                Fragment accountDialogFragment = accountFragmentManager.findFragmentByTag(popupName);
                clearPopup(accountDialogFragment, clearTransaction);
            }
            hideKeyboard();
        } else {
            mLogUtility.info(LogUtilityConstants.PA_DIALOG_FRAGMENT_CLEAR_DIALOGS_ACC_FRGMNT_MNGR_NULL);
        }
        // To commit all fragment transactions.
        if (clearTransaction != null) {
            clearTransaction.commitAllowingStateLoss();
        } else {
            mLogUtility.info(LogUtilityConstants.PA_DIALOG_FRAGMENT_CLEAR_DIALOGS_TRANSACTN_NULL);
        }
        //Stop observing profile property when dialog close.
        if (mPersonalAccountDialogPresenter != null) {
            mPersonalAccountDialogPresenter.stopObserving();
        } else {
            mLogUtility.info(LogUtilityConstants.PA_DIALOG_FRAGMENT_CLEAR_DIALOGS_ACC_DIALOG_PRESENTER_NULL);
        }
    }

    /**
     *@brief Method to update account screens.
     */
    public void updateAccountScreens() {
        mLogUtility.info(LogUtilityConstants.PA_DIALOG_FRAGMENT_UPDATE_SCREENS);
        if (getParentFragment() instanceof PersonalAccountBaseFragment) {
            if (PersonalAccountUtilities.isNewProfileSetupValue()
                    == UiConstants.PROFILE_SETUP_START_EDIT_USERNAME) {
                PersonalAccountUtilities.setAddNameKeyboardShowing(false);
                PersonalAccountUtilities.setChangeNameKeyboardShowing(false);
                ((PersonalAccountBaseFragment) getParentFragment()).newProfileSetupAvatarChange();
            } else if (PersonalAccountUtilities.isNewProfileSetupValue() == UiConstants.PROFILE_SETUP_EDIT_AVATAR) {
                PersonalAccountUtilities.setAddNameKeyboardShowing(false);
                PersonalAccountUtilities.setChangeNameKeyboardShowing(false);
                PersonalAccountUtilities.setNewProfileSetupValue(UiConstants.FINISH_PROFILE_SETUP);
                ((PersonalAccountBaseFragment) getParentFragment()).updateEditTabView();
                ((PersonalAccountBaseFragment) getParentFragment()).updateAllTabView();

            } else {
                ((PersonalAccountBaseFragment) getParentFragment()).updateEditTabView();
                ((PersonalAccountBaseFragment) getParentFragment()).updateAllTabView();
            }
        } else {
            mLogUtility.info(LogUtilityConstants.PA_DIALOG_FRAGMENT_UPDATE_SCREENS_GET_PARENT_FRAGMENT_NULL);
        }
        dismiss();
    }

    /**
     * @brief Method to set dismiss listener from screen.
     * @param onDismissListener : Object of OnDismissListener.
     */
    public void setOnDismissListener(OnDismissListener onDismissListener) {
        mLogUtility.info(LogUtilityConstants.PA_DIALOG_FRAGMENT_DISMISS_LISTENER);
        mOnDismissListener = onDismissListener;
    }

    /**
     * @brief Method to hide menu bar when dialog is dismissed.
     */
    public void hideMenuBar() {
        mLogUtility.info(LogUtilityConstants.PA_DIALOG_FRAGMENT_HIDE_MENU_BAR);
        setDialogWindowDecoration();
    }

    /**
     * @brief Method to show menu bar.
     */
    public void showMenuAndStatusBar() {
        mLogUtility.info(LogUtilityConstants.PA_DIALOG_FRAGMENT_HIDE_MENU_BAR);
        getDialog().getWindow().setLayout(WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.WRAP_CONTENT);
        getDialog().getWindow().setFlags(WindowManager.LayoutParams.FLAG_FORCE_NOT_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FORCE_NOT_FULLSCREEN);
    }

    /**
     * @brief Method to set Flags for window decoration for dialogs.
     */
    private void setDialogWindowDecoration() {
        mLogUtility.info(LogUtilityConstants.PA_DIALOG_FRAGMENT_DIALOG_WINDOW_DECORATION);
        if (mDialogDecorView != null) {
            if (isFullScreen()) {
                mDialogDecorView.setSystemUiVisibility(
                        View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                                | View.SYSTEM_UI_FLAG_FULLSCREEN
                                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                                | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
            } else {
                mDialogDecorView.setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
            }
        } else {
            mLogUtility.info(LogUtilityConstants.PA_DIALOG_FRAGMENT_DIALOG_WINDOW_DECORATION_VIEW_NULL);
        }
    }

    /**
     * @brief Method to clear dialog popup
     * @param accountDialogFragment : Instance of fragment
     * @param clearTransaction : Instance of fragment transaction
     */
    private void clearPopup(Fragment accountDialogFragment, FragmentTransaction clearTransaction) {
        if (accountDialogFragment != null) {
            // Remove current dialog fragment.
            clearTransaction.remove(accountDialogFragment);
            if (mOnDismissListener != null) {
                mOnDismissListener.onDismiss();
            } else {
                mLogUtility.info(LogUtilityConstants.PA_DIALOG_FRAGMENT_CLEAR_POPUP_DISMISS_LISTNER_NULL);
            }
        } else {
            mLogUtility.info(LogUtilityConstants.PA_DIALOG_FRAGMENT_CLEAR_POPUP_ACC_DIALOG_FRGMNT_NULL);
        }
    }

    @Override
    public void setCancelable(boolean cancelable) {
        super.setCancelable(cancelable);
    }

    /**
     * @brief Method to hide keyboard
     */
    public void hideKeyboard() {
        View view1;
        InputMethodManager imm;

        if (getActivity() != null) {
            view1 = Objects.requireNonNull(getActivity()).getCurrentFocus();
            imm = (InputMethodManager) getActivity().getSystemService(Context.INPUT_METHOD_SERVICE);
        } else {
            view1 = Objects.requireNonNull(getDialog().getWindow()).getCurrentFocus();
            imm = (InputMethodManager) getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
        }

        if (imm != null && view1 != null) {
            PersonalAccountUtilities.setKeyBoardVisiblility(false);
            imm.hideSoftInputFromWindow(view1.getWindowToken(), 0);
        }
    }

    /**
     * @brief Method is called when destroying a view.
     */
    @Override
    public void onDestroyView() {
        hideKeyboard();
        mDialogDecorView = null;
        mLogUtility = null;
        if (mPersonalAccountDialogPresenter != null) {
            mPersonalAccountDialogPresenter.stopObserving();
            mPersonalAccountDialogPresenter.nullifyInstance();
        }
        mPersonalAccountDialogPresenter = null;
        super.onDestroyView();
    }

    /**
     * @brief Interface for dismiss dialog.
     */
    public interface OnDismissListener {
        /**
         * @brief Method to notify dialog dismissed.
         */
        void onDismiss();
    }
}
