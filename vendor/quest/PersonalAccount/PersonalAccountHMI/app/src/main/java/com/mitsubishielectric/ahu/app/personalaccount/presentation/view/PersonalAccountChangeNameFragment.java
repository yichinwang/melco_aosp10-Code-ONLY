/**
 * @file        PersonalAccountChangeNameFragment.java
 * @brief       PersonalAccountChangeNameFragment is used to show change name screen.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Rohith Krishnan
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.view;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Rect;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputFilter;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.app.personalaccount.IRootUpdater;
import com.mitsubishielectric.ahu.app.personalaccount.PersonalAccountThemeBaseActivity;
import com.mitsubishielectric.ahu.app.personalaccount.R;
import com.mitsubishielectric.ahu.app.personalaccount.common.PersonalAccountUtilities;
import com.mitsubishielectric.ahu.app.personalaccount.common.components.CustomActionModeCursor;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.LogUtilityConstants;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.UiConstants;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter.PersonalAccountChangeNamePresenter;
import com.mitsubishielectric.ahu.hmi.support.systemui.StatusBarSupport;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.util.Objects;



/**
 * @brief PersonalAccountChangeNameFragment is used to show change name screen..
 */
public class PersonalAccountChangeNameFragment extends PersonalAccountDialogFragment implements View.OnClickListener,
        IPersonalAccountChangeNameView, IRootUpdater {

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * Textview for heading
     */
    private TextView mTextHeading;

    /**
     * Edit text for active account name.
     */
    private EditText mTextAccountName;

    /**
     * String to hold active account
     */
    private int mAccountId;

    /**
     * Button for backspace.
     */
    private ImageView mBackSpace;

    /**
     * Edit text length.
     */
    private int mTextLength;

    /**
     * Instance of PersonalAccountChangeNamePresenter.
     */
    private PersonalAccountChangeNamePresenter mPersonalAccountChangeNamePresenter =
            new PersonalAccountChangeNamePresenter(this);

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);

    /**
     * Instance of the StatusBarSupport
     */
    private StatusBarSupport mStatusBarSupport;

    /**
     * Instance of the ScreenResolution class
     */
    private ScreenResolution mScreenResolution;

    /**
     * @brief Method to block special characters
     */
    private InputFilter mFilter = new InputFilter() {

        @Override
        public CharSequence filter(CharSequence source, int start, int end, Spanned dest, int dstart, int dend) {
            String s = "";
            for (int i = start; i < end; i++) {
                if (Character.isSpaceChar(source.charAt(i))) {
                    s = null;
                } else if (!Character.isLetterOrDigit(source.charAt(i))) {
                    s = "";
                } else {
                    s = null;
                }
            }
            return s;
        }
    };

    /**
     * @brief Default constructor for PersonalAccountChangeNameFragment.
     */
    public PersonalAccountChangeNameFragment() {
        super();
        mLogUtility.info(LogUtilityConstants.PA_CHANGE_NAME_FRAGMENT_CONSTRUCTOR);
        super.setCancelable(false);
    }

    /**
     * @brief Method to create and returns the view hierarchy associated with the fragment.
     * @param inflater : The LayoutInflater object that can be used to inflate any views
     *                  in the fragment,
     * @param container : Parent view that the fragment's UI should be attached to.
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                            onSaveInstanceState(Bundle).
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = null;
        if (savedInstanceState == null) {
            mLogUtility.info(LogUtilityConstants.PA_CHANGE_NAME_FRAGMENT_ON_CREATE_VIEW);
            view = inflater.inflate(R.layout.fragment_dialog_change_name, container, false);
            mContext = view.getContext();
            mTextAccountName = view.findViewById(R.id.text_profile_name);
            mBackSpace = view.findViewById(R.id.image_back_space);
            mScreenResolution = ScreenResolution.getInstance(mContext);
            LinearLayout closeLinearLayout = view.findViewById(R.id.image_button_close_container);
            closeLinearLayout.setOnClickListener(this);
            mPersonalAccountChangeNamePresenter.setFullScreenVisible(true);
            initKeyboard();
        }
        return view;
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
        mLogUtility.info(LogUtilityConstants.PA_CHANGE_NAME_FRAGMENT_ON_VIEW_CREATED);
        if (getArguments() != null) {
            mAccountId = getArguments().getInt(UiConstants.ACCOUNT_ID_BUNDLE_KEY);
            String accountName = getArguments().getString(UiConstants.ACCOUNT_NAME_BUNDLE_KEY);
            if (accountName != null && accountName.equalsIgnoreCase(UiConstants.DEFAULT_NAME)) {
                accountName = mContext.getString(hmi.common.resources.R.string.pa_default_account_name);
            } else if (accountName != null && accountName.equalsIgnoreCase(UiConstants.DEFAULT_SECOND_NAME)) {
                accountName = mContext.getString(hmi.common.resources.R.string.pa_default_second_account_name);
            } else {
                mLogUtility.info(LogUtilityConstants.PA_CHANGE_NAME_FRAGMENT_ON_VIEW_CREATED_CUSTOM_ACCOUNT);
            }
            mTextHeading = view.findViewById(R.id.text_change_name_heading);
            mTextAccountName.setHint(accountName);
            mTextAccountName.setOnClickListener(this);
            mTextAccountName.setSelection(mTextAccountName.getText().toString().length());
            mBackSpace.setOnClickListener(this);

            onSendData(view);
            mTextAccountName.setOnFocusChangeListener(new View.OnFocusChangeListener() {
                @Override
                public void onFocusChange(View v, boolean hasFocus) {
                    if (hasFocus) {
                        onSendData(v);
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
                            onSendData(view);
                        }

                        @Override
                        public void afterTextChanged(Editable s) {
                        }
                    }
            );
        } else {
            mLogUtility.info(LogUtilityConstants.PA_CHANGE_NAME_FRAGMENT_ON_VIEW_CREATED_NO_ACC_DATA);
        }

        view.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                Rect r = new Rect();
                view.getWindowVisibleDisplayFrame(r);
                int heightDiff = view.getRootView().getHeight() - r.height();
                float count = .25F;
                if (mScreenResolution != null) {
                    int screenSize = mScreenResolution.getScreenSize();
                    if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                            || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                        count = .30F;
                    }
                }
                if (heightDiff > count * view.getRootView().getHeight()) {
                    PersonalAccountUtilities.setKeyBoardVisiblility(true);
                } else {
                    PersonalAccountUtilities.setKeyBoardVisiblility(false);
                }
            }
        });

        Objects.requireNonNull(getDialog().getWindow()).setLayout(ViewGroup.LayoutParams
                .MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
    }

    /**
     * @brief Method for send data to smart keyboard
     * @param v view
     */
    private void onSendData(View v) {
        if (mTextAccountName.getText().toString().trim().length() > 0) {
            PersonalAccountMeaaKeyBoard.getInstance().onSendData(v, UiConstants.TEXT_DATA);
        } else {
            PersonalAccountMeaaKeyBoard.getInstance().onSendData(v, UiConstants.TEXT_DATA_EMPTY);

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
        setStyle(STYLE_NORMAL, R.style.DialogTheme);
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
     * @brief : Method used to Handle back space press event.
     */
    public void onKeyBoardBackSpacePress() {
        mLogUtility.info(LogUtilityConstants.PA_CHANGE_NAME_FRAGMENT_BACKSPACE_PRESS);
        int cursorPosition = mTextAccountName.getSelectionStart();
        String fullName = mTextAccountName.getText().toString();
        String cursorLeftNumber = fullName.substring(UiConstants.ACCOUNT_NAME_BEGIN_INDEX,
                cursorPosition);
        String cursorRightNumber = fullName.substring(cursorPosition, fullName.length());
        if (cursorLeftNumber.length() >= UiConstants.ACCOUNT_NAME_FIRST_INDEX) {
            fullName = cursorLeftNumber.substring(UiConstants.ACCOUNT_NAME_BEGIN_INDEX,
                    cursorLeftNumber.length() - UiConstants
                            .ACCOUNT_NAME_FIRST_INDEX) + cursorRightNumber;
            cursorPosition -= UiConstants.ACCOUNT_NAME_FIRST_INDEX;
        }
        //If the edit text is auto filled with search result, then it need to be cleared.
        mTextAccountName.setText(fullName);
        mTextAccountName.setSelection(cursorPosition);
    }

    /**
     * @brief Method used to init custom keyboard.
     */
    private void initKeyboard() {
        if (!PersonalAccountUtilities.isAddNameKeyboardShowing()) {
            mLogUtility.info(LogUtilityConstants.PA_CHANGE_NAME_FRAGMENT_INIT_KEYBOARD);
            mTextAccountName.setOnEditorActionListener(new PersonalAccountEditorAction());
            PersonalAccountUtilities.PersonalAccountTextWatcher accountTextWatcher =
                    new PersonalAccountUtilities.PersonalAccountTextWatcher();
            accountTextWatcher.setChangeNamePresenter(mPersonalAccountChangeNamePresenter);
            mTextAccountName.addTextChangedListener(accountTextWatcher);
            mTextAccountName.setFilters(new InputFilter[]{new InputFilter
                    .LengthFilter(UiConstants.ACCOUNT_NAME_LENGTH_MAX)});
            mLogUtility.info(LogUtilityConstants.PA_KEYBOARD_SHOWING_TRUE);
            PersonalAccountUtilities.setChangeNameKeyboardShowing(true);
        }
    }

    /**
     * @brief Method used to handle click events for the view buttons.
     * @param view : Instance of View.
     */
    @Override
    public void onClick(View view) {
        String text = mTextAccountName.getText().toString();
        mTextLength = text.length();
        if (view != null) {
            int viewId = view.getId();
            switch (viewId) {
                case R.id.image_back_space:
                    onKeyBoardBackSpacePress();
                    hideKeyboard();
                    break;
                case R.id.image_button_close_container:
                    hideKeyboard();
                    PersonalAccountUtilities.setChangeNameKeyboardShowing(false);
                    PersonalAccountUtilities.setNewProfileSetupValue(UiConstants.FINISH_PROFILE_SETUP);
                    mLogUtility.info(LogUtilityConstants.PA_CHANGE_NAME_FRAGMENT_KEYBOARD_CLOSE_CLICK);
                    mLogUtility.info(LogUtilityConstants.PA_KEYBOARD_SHOWING_FALSE);
                    dismiss();
                    break;
                case R.id.text_profile_name:
                    if (!PersonalAccountUtilities.isKeyBoardVisible()) {
                        toggleSoftInputFromWindow();
                    }
                    break;
                default:
                    mLogUtility.info(LogUtilityConstants.PA_CHANGE_NAME_FRAGMENT_ONCLICK_INVALID_KEY_EVENT);
                    break;
            }
        } else {
            mLogUtility.info(LogUtilityConstants.PA_CHANGE_NAME_FRAGMENT_ONCLICK_NULL_VIEW);
        }
    }

    /**
     * @brief Method used to update edit tab view.
     */
    @Override
    public void updateEditTabView() {
        mLogUtility.info(LogUtilityConstants.PA_CHANGE_NAME_FRAGMENT_UPDATE_EDIT_VIEW);
        updateAccountScreens();
    }

    /**
     * @breif Method to update root view
     */
    @Override
    public void onRootViewUpdate() {
        if (mTextHeading != null && mContext != null) {
            mTextHeading.setText(mContext.getString(hmi.common.resources.R.string.pa_title_enter_user_name));
        }
    }

    /**
     * @param context : Instance of context
     * @brief Method is called when fragment is first attached to its context
     */
    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        if (context instanceof PersonalAccountThemeBaseActivity) {
            ((PersonalAccountThemeBaseActivity) context)
                    .setRootUpdater(UiConstants.PA_CHANGE_NAME_FRAGMENT, this);
        } else {
            mLogUtility.info(LogUtilityConstants.PA_CHANGE_NAME_FRAGMENT_ONATTACH_CONTEXTIS_NOT_AN_INSTANCE);
        }
    }

    /**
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
                    onChangeClick();
                    actionStatus = false;
                } else {
                    actionStatus = true;
                }
            }
            return actionStatus;
        }

        /**
         * @brief Method implementing action on CHANGE button click
         */
        private void onChangeClick() {
            hideKeyboard();
            PersonalAccountUtilities.setChangeNameKeyboardShowing(false);
            mLogUtility.info(LogUtilityConstants.PA_KEYBOARD_SHOWING_FALSE);
            mLogUtility.info(LogUtilityConstants.PA_CHANGE_NAME_FRAGMENT_CHANGE_CLICK);
            mLogUtility.info(LogUtilityConstants.PA_CHANGE_NAME_FRAGMENT_CHANGE_CLICK);
            String newAccountName = mTextAccountName.getText().toString().trim();

            mPersonalAccountChangeNamePresenter.setAccountName(mAccountId, newAccountName);
        }
    }

    /**
     * @brief Method to toggleSoftInputFromWindow
     */
    public void toggleSoftInputFromWindow() {
        InputMethodManager imm = (InputMethodManager) Objects.requireNonNull(getActivity())
                .getSystemService(Context.INPUT_METHOD_SERVICE);
        Objects.requireNonNull(imm).toggleSoftInput(InputMethodManager
                .SHOW_IMPLICIT, InputMethodManager.HIDE_IMPLICIT_ONLY);
    }

    /**
     * @brief Method is called when destroying a view.
     */
    @Override
    public void onDestroyView() {
        if (requireContext() instanceof PersonalAccountThemeBaseActivity) {
            ((PersonalAccountThemeBaseActivity) requireContext()).removeRootUpdate(UiConstants.PA_CHANGE_NAME_FRAGMENT);
        }
        super.onDestroyView();
        mContext = null;
    }

    /**
     * @brief Lifecycle method which is called when fragment is destroyed.
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        if (!PersonalAccountUtilities.isChangeNameKeyboardShowing()) {
            PersonalAccountUtilities.setChangeUserTempName(null);
        }
    }

    /**
     * @brief Method is called when view is no more visible
     */
    @Override
    public void onPause() {
        super.onPause();
        if (PersonalAccountUtilities.isChangeNameKeyboardShowing() && mTextAccountName.getText() != null) {
            PersonalAccountUtilities.setChangeUserTempName(mTextAccountName.getText().toString());
        } else {
            PersonalAccountUtilities.setChangeUserTempName(null);
        }
    }

    /**
     * @brief Method is called when view is visible
     */
    @Override
    public void onResume() {
        super.onResume();
        getDialog().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
        mTextAccountName.requestFocus();
        mTextAccountName.requestFocusFromTouch();
        mTextAccountName.setShowSoftInputOnFocus(true);
        String userName = PersonalAccountUtilities.getChangeUserTempName();
        if (!TextUtils.isEmpty(userName)) {
            mTextAccountName.setText(userName);
            mTextAccountName.setSelection(userName.length());
        }
    }
}
