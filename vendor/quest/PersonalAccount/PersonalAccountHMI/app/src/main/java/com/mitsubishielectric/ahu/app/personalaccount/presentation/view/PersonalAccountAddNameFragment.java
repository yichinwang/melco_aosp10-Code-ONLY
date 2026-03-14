/**
 * @file        PersonalAccountAddNameFragment.java
 * @brief       This Class loads of Account Add-Name Fragment Class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION .
 *              ALL RIGHTS RESERVED.
 * @author      Rohith Krishnan
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.view;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.personalaccount.R;
import com.mitsubishielectric.ahu.app.personalaccount.common.PersonalAccountUtilities;
import com.mitsubishielectric.ahu.app.personalaccount.common.components.CustomActionModeCursor;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.LocalProperties;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.LogUtilityConstants;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.UiConstants;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter.PersonalAccountChangeNamePresenter;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter.PersonalAccountPopupPresenter;
import com.mitsubishielectric.ahu.hmi.support.systemui.StatusBarSupport;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;


/**
 * @brief PersonalAccountAddNameFragment loads the Fragment Account Add Name.
 */
public class PersonalAccountAddNameFragment extends PersonalAccountChangeNameFragment implements
        View.OnClickListener, IBackDismissListener, IPersonalAccountDialogListener,
        ICloseAddNameFragment {

    /**
     * Linearlayout instance
     */
    private LinearLayout mCloseLinearLayout;
    /**
     * Application Context.
     */
    private Context mContext;
    /**
     * Edit text for entering account name.
     */
    private EditText mTextAccountName;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);

    /**
     * Instance of the StatusBarSupport
     */
    private StatusBarSupport mStatusBarSupport;

    /**
     * Instance of PersonalAccountChangeNamePresenter.
     */
    private PersonalAccountChangeNamePresenter mPersonalAccountChangeNamePresenter =
            new PersonalAccountChangeNamePresenter(this);


    /**
     * Instance of PersonalAccountConfirm popup
     */

    private PersonalAccountConfirmPopup mAccountConfirmPopup;

    /**
     * @brief Constructor of PersonalAccountChangeNameFragment.
     */
    public PersonalAccountAddNameFragment() {
        super();
        mLogUtility.info(LogUtilityConstants.PA_ADD_NAME_FRAGMENT_CONSTRUCTOR);
        super.setCancelable(false);
    }

    /**
     * @brief Method invokes when view is created.
     * @param view : Contains the view to be attached.
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                            onSaveInstanceState(Bundle).
     */
    @Override
    public void onViewCreated(@NonNull final View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (savedInstanceState == null) {
            mLogUtility.info(LogUtilityConstants.PA_ADD_NAME_FRAGMENT_ON_VIEW_CREATED);
            mContext = getActivity().getApplicationContext();
            mTextAccountName = view.findViewById(R.id.text_profile_name);
            mTextAccountName.setOnClickListener(this);
            // Display image from external apk
            ImageView backSpace = view.findViewById(R.id.image_back_space);
            backSpace.setOnClickListener(this);
            mCloseLinearLayout = view.findViewById(R.id.image_button_close_container);
            mCloseLinearLayout.setOnClickListener(this);

            initializeKeyboard();

            onSendDatas(view);
            mTextAccountName.setOnFocusChangeListener(new View.OnFocusChangeListener() {
                @Override
                public void onFocusChange(View v, boolean hasFocus) {
                    if (hasFocus) {
                        mLogUtility.info(LogUtilityConstants.PA_ADD_NAME_FRAGMENT_ON_VIEW_CREATED_ADD_NAME_HASFOCUS);
                        if (PersonalAccountUtilities.isAddNameKeyboardShowing()) {
                            onSendDatas(v);
                        }
                    }
                }
            });
            //CACDF-136391 - disable copy,paste,share all options
            mTextAccountName.setCustomSelectionActionModeCallback(new CustomActionModeCursor());
            mTextAccountName.setCustomInsertionActionModeCallback(new CustomActionModeCursor());
            mTextAccountName.addTextChangedListener(
                    new TextWatcher() {
                        @Override
                        public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                        }

                        @Override
                        public void onTextChanged(CharSequence s, int start, int before, int count) {
                            onSendDatas(view);
                        }

                        @Override
                        public void afterTextChanged(Editable s) {
                        }
                    }
            );

            if (mContext != null) {
                mAccountConfirmPopup = new PersonalAccountConfirmPopup(
                        mContext.getApplicationContext());
                mAccountConfirmPopup.setCloseAddNewFragment(PersonalAccountAddNameFragment.this);
                PersonalAccountUtilities.setAvatarIdPosition(UiConstants.ACCOUNT_DEFAULT_SELECTED_IMAGE);
            } else {
                mLogUtility.info(LogUtilityConstants.PA_ADD_NAME_FRAGMENT_ON_VIEW_CREATED_NULL_CONTEXT);

            }
        } else {
            mLogUtility.info(LogUtilityConstants.PA_ADD_NAME_FRAGMENT_ON_VIEW_CREATED_NULL_SAVED_INSTANCE);

        }
    }

    /**
     * @brief Method for send data to smart keyboard
     * @param v view
     */
    private void onSendDatas(View v) {
        if (mTextAccountName.getText().toString().trim().length() > 0) {
            PersonalAccountMeaaKeyBoard.getInstance().onSendData(v, UiConstants.TEXT_DATA);
            mLogUtility.info(LogUtilityConstants.PA_ADD_NAME_FRAGMENT_ON_SEND_DATA_ADDNAME_TEXT_DATA);

        } else {
            PersonalAccountMeaaKeyBoard.getInstance().onSendData(v, UiConstants.TEXT_DATA_EMPTY);
            mLogUtility.info(LogUtilityConstants.PA_ADD_NAME_FRAGMENT_ON_SEND_DATA_ADDNAME_TEXT_DATA_EMPTY);
        }
    }

    /**
     * @brief method invoked when the dialog is created
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                            onSaveInstanceState(Bundle).
     * @return dialog : returns the instance of the currently shown dialog.
     */
    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        if (getContext() != null) {
            StatusBarSupport.init(getContext().getApplicationContext());
            StatusBarSupport.getInstance(statusBarSupport -> mStatusBarSupport = statusBarSupport);
            if (mStatusBarSupport != null) {
                mStatusBarSupport.setStatusBarStyle(StatusBarSupport.THEME_DEFAULT);
            }
        }
        return super.onCreateDialog(savedInstanceState);
    }

    /**
     * @brief Method used to init custom keyboard.
     */
    private void initializeKeyboard() {
        mLogUtility.info(LogUtilityConstants.PA_ADD_NAME_FRAGMENT_INIT_KEYBOARD);
        mTextAccountName.setOnEditorActionListener(new PersonalAccountEditorAction());
        PersonalAccountUtilities.PersonalAccountTextWatcher accountTextWatcher =
                new PersonalAccountUtilities.PersonalAccountTextWatcher();
        accountTextWatcher.setChangeNamePresenter(mPersonalAccountChangeNamePresenter);
        mTextAccountName.addTextChangedListener(accountTextWatcher);
        PersonalAccountUtilities.setAddNameKeyboardShowing(true);
    }

    /**
     * @brief Method to handle click events.
     * @param view : View the click has detected.
     */
    @Override
    public void onClick(View view) {
        if (view != null) {
            int clickedView = view.getId();
            mLogUtility.info(LogUtilityConstants.PA_ADD_NAME_FRAGMENT_CLICK_ID, clickedView);
            if (clickedView == R.id.image_button_close_container) {
                // Action on close button click.
                hideKeyboard();
                openCancelScreen();
            } else {
                super.onClick(view);
            }
        } else {
            mLogUtility.info(LogUtilityConstants.PA_ADD_NAME_FRAGMENT_ONCLICK_NULL);

        }
    }


    /**
     * @brief Method to open cancel confirmation screen.
     */
    private void openCancelScreen() {
        mLogUtility.info(LogUtilityConstants.PA_ADD_NAME_FRAGMENT_OPEN_CANCEL_SCREEN);
        if (getFragmentManager() != null) {
            mCloseLinearLayout.setEnabled(false);
            FragmentTransaction cancelTransaction = getFragmentManager().beginTransaction();
            PersonalAccountConfirmDialogFragment cancelFragment = new PersonalAccountConfirmDialogFragment();
            cancelFragment.setOnBackListener(PersonalAccountAddNameFragment.this);
            cancelFragment.setOnCloseAddListener(PersonalAccountAddNameFragment.this);
            cancelFragment.setIsAddName(true);
            cancelFragment.setOnDialogLoadListener(PersonalAccountAddNameFragment.this);
            cancelFragment.show(cancelTransaction, UiConstants
                    .PA_CANCEL_EDIT_FRAGMENT);
        } else {
            mLogUtility.info(LogUtilityConstants.PA_ADD_NAME_FRAGMENT_OPEN_CANCEL_SCREEN_TRANSACTN_NULL);
        }
    }

    /**
     * @brief Method to handle back button events
     */
    @Override
    public void onBack() {
        mLogUtility.info(LogUtilityConstants.PA_ADD_NAME_FRAGMENT_ONBACK_ADDNAME_ONBACK);
    }

    /**
     * @brief Method to handle back button events from cancel confirm popup
     */
    @Override
    public void onBackToAddNewProfile() {
        View v = getView();
        onSendDatas(v);
    }

    /**
     * @brief Method to handle dialog loaded events
     */
    @Override
    public void onDialogLoaded() {
        mLogUtility.info(LogUtilityConstants.PA_ADD_NAME_FRAGMENT_ONBACK_ADDNAME_ONBACK);


    }

    /**
     * @brief Method to dismiss the popup
     */
    @Override
    public void onDismiss() {
        mCloseLinearLayout.setEnabled(true);
    }

    @Override
    public void closeAddNameFragment() {
        hideKeyboard();
        LocalProperties.getInstance().setSetupCancelled(false);
        PersonalAccountUtilities.setAddNameKeyboardShowing(false);
        mLogUtility.info(LogUtilityConstants.PA_ADD_NAME_FRAGMENT_CLOSE_ADDNAMEFRAGMENT_ENTRY);
        mLogUtility.info(LogUtilityConstants.PA_KEYBOARD_SHOWING_FALSE);
        clearDialogs();
        if (getActivity() != null) {
            getActivity().finish();
        }
    }

    /**
     * :Overlapping keyboard All Profile screen
     * @brief Class to handle editor action listener
     */
    private class PersonalAccountEditorAction implements TextView.OnEditorActionListener {

        /**
         * @brief Method to handle editor action
         * @param view : Instance of text view
         * @param actionId : action id
         * @param event : Instance of key event
         * @return boolean : status of operation
         */
        @Override
        public boolean onEditorAction(TextView view, int actionId, KeyEvent event) {
            boolean actionStatus = false;
            if ((event != null && (event.getKeyCode() == KeyEvent.KEYCODE_ENTER))
                    || (actionId == EditorInfo.IME_ACTION_DONE)) {
                if (mTextAccountName.getText() != null
                        && mTextAccountName.getText().length() > UiConstants.ACCOUNT_NAME_LENGTH_ZERO) {
                    hideKeyboard();
                    showChooseAvatarView();
                    actionStatus = false;
                } else {
                    actionStatus = true;
                }
            }
            return actionStatus;
        }

        /**
         * @brief Method to show the Choose Avatar dialog.
         */
        private void showChooseAvatarView() {
            mLogUtility.info(LogUtilityConstants.PA_ADD_NAME_FRAGMENT_SHOW_CHOOSE_AVATAR_VIEW);

            if (getFragmentManager() != null) {
                PersonalAccountUtilities.setAddNameKeyboardShowing(false);
                PersonalAccountUtilities.setAvatarPageMode(UiConstants.CHOOSE_AVATAR_MODE);
                mLogUtility.info(LogUtilityConstants.PA_KEYBOARD_SHOWING_FALSE);
                PersonalAccountPopupPresenter.getInstance(mContext).dismissWithType(UiConstants
                        .POPUP_TYPE_CONFIRM_CANCEL);
                // Add the name to profile data and pass to choose avatar fragment.
                String accountName = mTextAccountName.getText().toString().trim();
                PersonalAccountData personalAccountData = new PersonalAccountData();
                personalAccountData.setName(accountName);
                personalAccountData.setCpaConnect(PersonalAccountConstants.LOCAL_ACCOUNT);

                int screenSize = ScreenResolution.getInstance(mContext).getScreenSize();
                if (screenSize == CommonControlConstants.ScreenSize.SEVEN_INCH
                        || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                    PersonalAccountAvatarCategoryFragment newFragment = new PersonalAccountAvatarCategoryFragment();
                    newFragment.setOnBackListener(PersonalAccountAddNameFragment.this);
                    newFragment.setFullScreen(false);
                    Bundle bundle = new Bundle();
                    bundle.putParcelable(UiConstants.PA_DATA_BUNDLE_KEY, personalAccountData);
                    bundle.putString(UiConstants.ACCOUNT_NAME_BUNDLE_KEY, accountName);
                    bundle.putString(UiConstants.MODE, UiConstants.CHOOSE_AVATAR_MODE);
                    newFragment.setArguments(bundle);
                    FragmentTransaction chooseAvatarTransaction = getFragmentManager().beginTransaction();
                    newFragment.show(chooseAvatarTransaction, UiConstants.PA_AVATAR_CATEGORY_FRAGMENT);
                } else {
                    PersonalAccountChooseAvatarFragment newFragment = new PersonalAccountChooseAvatarFragment();
                    newFragment.setOnBackListener(PersonalAccountAddNameFragment.this);
                    newFragment.setFullScreen(false);
                    Bundle bundle = new Bundle();
                    bundle.putParcelable(UiConstants.PA_DATA_BUNDLE_KEY, personalAccountData);
                    bundle.putString(UiConstants.ACCOUNT_NAME_BUNDLE_KEY, accountName);
                    newFragment.setArguments(bundle);
                    FragmentTransaction chooseAvatarTransaction = getFragmentManager().beginTransaction();
                    newFragment.show(chooseAvatarTransaction, UiConstants.PA_CHOOSE_AVATAR_FRAGMENT);
                }

            } else {
                mLogUtility.info(LogUtilityConstants.PA_ADD_NAME_FRAGMENT_SHOW_CHOOSE_AVATAR_VIEW_NULL);

            }
        }
    }

    /**
     * @brief Method is called when view is no more visible
     */
    @Override
    public void onPause() {
        super.onPause();
        if (PersonalAccountUtilities.isAddNameKeyboardShowing() && mTextAccountName.getText() != null) {
            PersonalAccountUtilities.setAddUserTempName(mTextAccountName.getText().toString());
        } else {
            PersonalAccountUtilities.setAddUserTempName(null);
        }
    }

    /**
     * @brief Method is called when destroying a view.
     */
    @Override
    public void onDestroyView() {
        if (mAccountConfirmPopup != null) {
            mAccountConfirmPopup.nullifyInstance();
            mAccountConfirmPopup = null;
        }
        super.onDestroyView();
        if (!PersonalAccountUtilities.isAddNameKeyboardShowing()) {
            PersonalAccountUtilities.setAddUserTempName(null);
        }
    }

    /**
     * @brief Method is called when ser statrs interaction
     */
    @Override
    public void onResume() {
        super.onResume();
        PersonalAccountUtilities.setAddNameKeyboardShowing(true);
        LocalProperties.getInstance().setSetupCancelled(true);
        String userName = PersonalAccountUtilities.getAddUserTempName();
        if (!TextUtils.isEmpty(userName)) {
            mTextAccountName.setText(userName);
            mTextAccountName.setSelection(userName.length());
        }
    }
}
