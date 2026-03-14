/**
 * @file PersonalAccountConfirmDialogFragment.java
 * @brief This Class loads common confirmation dialogs for Profile Screens.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION .
 * ALL RIGHTS RESERVED.
 * @author Rohith Krishnan
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.view;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.app.personalaccount.R;
import com.mitsubishielectric.ahu.app.personalaccount.common.PersonalAccountUtilities;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.LocalProperties;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.LogUtilityConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.util.Objects;



/**
 * @brief PersonalAccountConfirmDialogFragment loads the common Fragment for confirmation.
 */
public class PersonalAccountConfirmDialogFragment extends PersonalAccountDialogFragment implements
        View.OnClickListener, PersonalAccountDialogFragment.OnDismissListener {

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);

    /**
     * Decor View for dialog.
     */
    private View mDialogDecorView;

    /**
     * addname fragment status.
     */
    private Boolean mIsFromAddNameScreen = false;

    /**
     * Instance of IBackDismissListener.
     */
    private IBackDismissListener mOnBackListener;

    /**
     * Instance of ICloseAddNameFragment.
     */
    private ICloseAddNameFragment mCloseListener;



    /**
     * DialogListener
     */
    private IPersonalAccountDialogListener mPersonalAccountConfirmDialog;

    /**
     * @brief Constructor of ProfileUniqueNameFragment.
     */
    public PersonalAccountConfirmDialogFragment() {
        super();
        mLogUtility.info(LogUtilityConstants.PA_CONFIRM_DIALOG_CONSTRUCTOR);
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
     *                           in the fragment
     * @param container          Contains the view to be attached
     * @param savedInstanceState Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle)
     * @return View: View of profile all tab fragment.
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        mDialogDecorView = Objects.requireNonNull(getDialog().getWindow()).getDecorView();
        Objects.requireNonNull(getDialog().getWindow()).setLayout(ViewGroup.LayoutParams
                .MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        mLogUtility.info(LogUtilityConstants.PA_CONFIRM_DIALOG_ON_CREATE_VIEW);
        mDialogDecorView.setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
        LocalProperties.getInstance().setSetupCancelled(false);
        setFullScreen(false);
        return inflater.inflate(R.layout.fragment_dialog_confirmation, container, false);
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
        LocalProperties.getInstance().setSetupCancelled(false);
        mLogUtility.info(LogUtilityConstants.PA_CONFIRM_DIALOG_ON_VIEW_CREATED);
        LinearLayout buttonBackLayout = view.findViewById(R.id.image_back_btn_layout);
        LinearLayout buttonCloseLayout = view.findViewById(R.id.image_cancel_btn_layout);
        mDialogDecorView.setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
        buttonBackLayout.setOnClickListener(this);
        buttonCloseLayout.setOnClickListener(this);
        loadComponents(view);
    }

    /**
     * @brief Method is called on start
     */
    @Override
    public void onStart() {
        super.onStart();
        showMenuAndStatusBar();
        Objects.requireNonNull(getDialog().getWindow()).setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
    }

    /**
     * @brief Method when view clicked.
     * @param view : Clicked view.
     */
    @Override
    public void onClick(View view) {
        int viewId = view.getId();
        mLogUtility.info(LogUtilityConstants.PA_CONFIRM_DIALOG_CLICK_ID, viewId);
        switch (viewId) {
            case R.id.image_back_btn_layout:
            case R.id.image_cancel_btn_layout:
            case R.id.button_left:
                hideKeyboard();
                LocalProperties.getInstance().setSetupCancelled(true);
                PersonalAccountUtilities.setChangeNameKeyboardShowing(false);
                PersonalAccountUtilities.setAddNameKeyboardShowing(mIsFromAddNameScreen);
                mLogUtility.info(LogUtilityConstants.PA_KEYBOARD_SHOWING_FALSE);
                if (mCloseListener != null) {
                    mCloseListener.onBackToAddNewProfile();
                }
                dismiss();
                break;

            case R.id.button_right:
                hideKeyboard();
                LocalProperties.getInstance().setSetupCancelled(false);
                PersonalAccountUtilities.setAddNameKeyboardShowing(false);
                PersonalAccountUtilities.setChangeNameKeyboardShowing(false);
                mLogUtility.info(LogUtilityConstants.PA_KEYBOARD_SHOWING_FALSE);
                clearDialogs();
                dismiss();
                break;

            default:
                mLogUtility.info(LogUtilityConstants.PA_CONFIRM_DIALOG_FRAGMENT_ONCLICK_UNKNOWN_VIEW);
                break;
        }
    }

    @Override
    public void dismiss() {
        super.dismiss();
        if (mPersonalAccountConfirmDialog != null) {
            mPersonalAccountConfirmDialog.onDismiss();
        }
        mCloseListener = null;
        mOnBackListener = null;
    }

    /**
     * @brief Method to set back listener from screen.
     * @param onBackListener : Object of IBackDismissListener.
     */
    public void setOnBackListener(IBackDismissListener onBackListener) {
        mOnBackListener = onBackListener;
    }

    /**
     * @brief Method to set back listener from screen.
     * @param onCloseListener : Object of ICloseAddNameFragment.
     */
    public void setOnCloseAddListener(ICloseAddNameFragment onCloseListener) {
        mCloseListener = onCloseListener;
    }

    /**
     * @brief Method to set AddName Screen status
     * @param isAddName : status of isAddName.
     */
    public void setIsAddName(boolean isAddName) {
        this.mIsFromAddNameScreen = isAddName;
    }

    /**
     * @brief Method to set back listener from screen.
     * @param personalAccountAddNameFragment : Object of IBackDismissListener.
     */
    public void setOnDialogLoadListener(IPersonalAccountDialogListener personalAccountAddNameFragment) {
        mPersonalAccountConfirmDialog = personalAccountAddNameFragment;
    }

    /**
     * @brief Method when dialog is dismissed.
     */
    @Override
    public void onDismiss() {
        mLogUtility.info(LogUtilityConstants.PA_CONFIRM_DIALOG_ON_DISMISS);
        hideMenuBar();
    }

    /**
     * @brief Method to load screen components.
     * @param view : Current View.
     */
    private void loadComponents(@NonNull View view) {
        mLogUtility.info(LogUtilityConstants.PA_CONFIRM_DIALOG_LOAD_COMPONENTS);

        Button buttonLeft = view.findViewById(R.id.button_left);
        buttonLeft.setOnClickListener(this);

        Button buttonRight = view.findViewById(R.id.button_right);
        buttonRight.setOnClickListener(this);
    }

    @Override
    public void onStop() {
        super.onStop();
        if (LocalProperties.getInstance().isSetupCancelled()) {
            dismiss();
        }
    }
}
