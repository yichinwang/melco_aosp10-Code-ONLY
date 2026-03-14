/**
 * @file        PersonalAccountValetKeypadActivateFragment.java
 * @brief       This Class to show personal account valet mode keypad
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION .
 *              ALL RIGHTS RESERVED.
 * @author      Anila Baby
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.view;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.SystemClock;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.mitsubishielectric.ahu.app.personalaccount.R;
import com.mitsubishielectric.ahu.app.personalaccount.common.PersonalAccountUtilities;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.LogUtilityConstants;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.UiConstants;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter.PersonalAccountValetKeypadPresenter;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.view.animation.ButtonBounceInterpolator;
import com.mitsubishielectric.ahu.hmi.support.systemui.StatusBarSupport;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.util.Objects;



/**
 * @brief Class to show personal account valet mode keypad
 */
public class PersonalAccountValetKeypadFragment extends PersonalAccountDialogFragment
        implements View.OnClickListener, IPersonalAccountValetDeactivatedListener {

    /**
     * Variable to store valet mode pin number length
     */
    private static final int PIN_NUMBER_LENGTH = 4;

    /**
     * Variable to store valet mode pin entry time
     */
    private static final int MAX_NO_OF_PIN_ENTRY = 10;
    /**
     * Variable to denote pin number cleared
     */
    private static final int CLEAR_PIN_NUMBER = 0;

    /**
     * Constant to store key as amplitude.
     */
    private static final double AMPLITUDE = 0.1;

    /**
     * Constant to store key as frequency.
     */
    private static final double FREQUENCY = 20;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);


    /**
     * Instance of PersonalAccountValetKeypadPresenter.
     */
    private final PersonalAccountValetKeypadPresenter mPersonalAccountValetKeypadPresenter =
            new PersonalAccountValetKeypadPresenter();



    /**
     * Button to store button zero
     */
    private Button mButtonZero;

    /**
     * Button to store button one
     */
    private Button mButtonOne;

    /**
     * Button to store button two
     */
    private Button mButtonTwo;

    /**
     * Button to store button three
     */
    private Button mButtonThree;

    /**
     * Button to store button four
     */
    private Button mButtonFour;

    /**
     * Button to store button five
     */
    private Button mButtonFive;

    /**
     * Button to store button six
     */
    private Button mButtonSix;

    /**
     * Button to store button seven
     */
    private Button mButtonSeven;

    /**
     * Button to store button eight
     */
    private Button mButtonEight;

    /**
     * Button to store button nine
     */
    private Button mButtonNine;
    /**
     * Button to store button backspace
     */
    private ImageButton mButtonBackspace;

    /**
     * Button to store button ok
     */
    private Button mButtonOk;

    /**
     * ImageButton to store valet mode go button
     */
    private ImageButton mGo;

    /**
     * TextView to show go button text
     */
    private TextView mTextViewGo;

    /**
     * ImageView to clear text
     */
    private ImageView mImgBackSpace;

    /**
     * Variable to store valet mode pin number
     */
    private String mValetModePinNumber = "";

    /**
     * EditText to edit field text.
     */
    private EditText mTextEntryField;

    /**
     * Instance of context
     */
    private Context mContext;

    /**
     * Variable to store keypad mode
     */
    private boolean mKeypadMode;

    /**
     * Variable to store valet mode activation click status
     */
    private  Boolean mIsValetActivationCalled = true;

    /**
     * Instance of IPopupDismissListener
     */
    private IPopupDismissListener mPopupDismissListener;

    /**
     * Variable to store pin number entered
     */
    private int mIncorrectPinEnterCount;

    /**
     * Variable to track event time
     */
    private long mLastClickTime = 0;


    /**
     * Instance of the StatusBarSupport
     */
    private StatusBarSupport mStatusBarSupport;


    /**
     * @brief Default constructor of PersonalAccountValetKeypadActivateFragment
     */
    public PersonalAccountValetKeypadFragment() {
    }

    /**
     * @brief Method to create and returns the view hierarchy associated with the fragment.
     * @param inflater :  The LayoutInflater object that can be used to inflate any views
     *                    in the fragment,
     * @param container : Parent view that the fragment's UI should be attached to.
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                            onSaveInstanceState(Bundle).
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        Objects.requireNonNull(getDialog().getWindow()).setLayout(ViewGroup.LayoutParams
                .MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        View view = inflater.inflate(R.layout.fragment_valet_mode_keypad, container, false);
        mContext = view.getContext();
        initializeUi(view);
        initializeTextView(view);
        mPersonalAccountValetKeypadPresenter.setFullScreenVisible(true);
        return view;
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
     * @brief Method to initialize ui components of valet mode keypad
     * @param view : Instance of view
     */
    private void initializeUi(View view) {
        mButtonZero = view.findViewById(R.id.button_zero);
        mButtonOne = view.findViewById(R.id.button_one);
        mButtonTwo = view.findViewById(R.id.button_two);
        mButtonThree = view.findViewById(R.id.button_three);
        mButtonFour = view.findViewById(R.id.button_four);
        mButtonFive = view.findViewById(R.id.button_five);
        mButtonSix = view.findViewById(R.id.button_six);
        mButtonSeven = view.findViewById(R.id.button_seven);
        mButtonEight = view.findViewById(R.id.button_eight);
        mButtonNine = view.findViewById(R.id.button_nine);
        mButtonBackspace = view.findViewById(R.id.button_back);
        mButtonOk = view.findViewById(R.id.button_ok);
        mGo = view.findViewById(R.id.button_valet_mode_go);
        mTextViewGo = view.findViewById(R.id.valet_mode_keypad_go);
        mTextEntryField = view.findViewById(R.id.edit_valet_mode_number);
        mButtonOk.setSoundEffectsEnabled(false);
        // Setting listeners to valet mode buttons
        mButtonZero.setOnClickListener(this);
        mButtonOne.setOnClickListener(this);
        mButtonTwo.setOnClickListener(this);
        mButtonThree.setOnClickListener(this);
        mButtonFour.setOnClickListener(this);
        mButtonFive.setOnClickListener(this);
        mButtonSix.setOnClickListener(this);
        mButtonSeven.setOnClickListener(this);
        mButtonEight.setOnClickListener(this);
        mButtonNine.setOnClickListener(this);
        mButtonBackspace.setOnClickListener(this);
        mButtonOk.setOnClickListener(this);
        mGo.setOnClickListener(this);
        mGo.setSoundEffectsEnabled(false);
        mImgBackSpace = view.findViewById(R.id.button_backspace);
        RelativeLayout close = view.findViewById(R.id.layout_button_close);
        mImgBackSpace.setOnClickListener(this);
        close.setOnClickListener(this);

    }

    /**
     * @brief Method to call when fragment goes to foreground.
     */
    @Override
    public void onResume() {
        super.onResume();

        setValetActivation(true);
        if (mValetModePinNumber.length() == PIN_NUMBER_LENGTH) {
            disableKeypad();
        } else {
            enableKeypad();
        }

        mTextEntryField.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                if (mTextEntryField.length() == PIN_NUMBER_LENGTH) {
                    disableKeypad();
                } else {
                    enableKeypad();
                }

                if (mTextEntryField.length() == 0) {
                    float disableText = PersonalAccountUtilities.getFloatFromId(mContext,
                            R.dimen.pa_text_disable_alpha_value);
                    mGo.setEnabled(false);
                    mGo.setSoundEffectsEnabled(false);
                    mTextViewGo.setAlpha(disableText);
                    mButtonOk.setAlpha(disableText);
                    mButtonOk.setEnabled(false);
                    mButtonBackspace.setAlpha(disableText);
                    mButtonBackspace.setEnabled(false);
                    mImgBackSpace.setAlpha(disableText);
                    mImgBackSpace.setEnabled(false);
                }
                mTextEntryField.setSelection(mTextEntryField.getText().length());
            }
        });
    }

    /**
     * @brief Method for set valet mode click restriction
     * @param isValetActivationCalled set the status
     */
    private void setValetActivation(boolean isValetActivationCalled) {
        mIsValetActivationCalled = isValetActivationCalled;
    }

    /**
     * @brief Method to get valet mode click restriction status
     * @return status of go button click status
     */
    private boolean isValetActivationCalled() {
        return mIsValetActivationCalled;
    }


    /**
     * @brief Method to call when fragment goes to background.
     */
    @Override
    public void onPause() {
        dismiss();
        super.onPause();
    }

    /**
     * @brief Method to set keypad mode
     * @param keypadMode : mode of keypad; true for activation, false for deactivation
     */
    public void setKeyPadMode(boolean keypadMode) {
        mKeypadMode = keypadMode;
    }

    /**
     * @brief Method to initialize text view
     * @param view : Instance of view
     */
    private void initializeTextView(View view) {
        TextView keypadText = view.findViewById(R.id.valet_mode_keypad_text);
        TextView keypadSubtext = view.findViewById(R.id.valet_mode_keypad_subtext);
        String text;
        String subText;
        if (mKeypadMode) {
            text = mContext.getString(
                    hmi.common.resources.R.string.pa_valet_mode_keypad_activation_pin_text);
            subText = mContext.getString(
                    hmi.common.resources.R.string.pa_valet_mode_keypad_activation_pin_subtext);
        } else {
            text = mContext.getString(
                    hmi.common.resources.R.string.pa_valet_mode_keypad_deactivation_pin_text);
            subText = mContext.getString(
                    hmi.common.resources.R.string.pa_valet_mode_keypad_deactivation_pin_subtext);
        }
        keypadText.setText(text);
        keypadSubtext.setText(subText);
    }

    /**
     * @brief Method to handle click
     * @param view : Instance of view
     */
    @Override
    public void onClick(View view) {
        int viewId = view.getId();
        switch (viewId) {
            case R.id.layout_button_close:
                mPersonalAccountValetKeypadPresenter.setRestrictionStatus(false);
                onButtonClose();
                break;
            case R.id.button_valet_mode_go:
                onClickOkGo();
                if (mKeypadMode) {
                    validateActivatePinNumber();
                } else {
                    validateDeactivatePinNumber();
                }
                break;
            case R.id.button_backspace:
                onClickBackspace();
                break;
            case R.id.button_back:
                onClickBackspace();
                break;
            case R.id.button_ok:
                onclickOkButton();
                break;
            default:
                onClickKeyboard(view);
                break;
        }

    }

    /**
     * @brief Method called on click of ok and go button.
     */
    private void onClickOkGo() {
        if (SystemClock.elapsedRealtime() - mLastClickTime < UiConstants.ONE_SECOND) {
            return;
        }
        mLastClickTime = SystemClock.elapsedRealtime();
        clickGoButtonWithAnimation();
    }

    /**
     * @brief Method to animate pin go button press and perform it's functionality.
     */
    public void clickGoButtonWithAnimation() {
        // Load the animation
        final Animation myAnim = AnimationUtils.loadAnimation(mContext, R.anim.bounce_interpolator);
        // Use custom animation interpolator to achieve the bounce effect
        ButtonBounceInterpolator interpolator = new ButtonBounceInterpolator(AMPLITUDE, FREQUENCY);
        mGo.startAnimation(myAnim);
        myAnim.setInterpolator(interpolator);
        myAnim.setAnimationListener(new Animation.AnimationListener() {
            @Override
            public void onAnimationStart(Animation arg0) {
                // Nothing to perform
            }

            @Override
            public void onAnimationRepeat(Animation arg0) {
                // Nothing to perform
            }

            @Override
            public void onAnimationEnd(Animation arg0) {
            }
        });
    }

    /**
     * @brief Method to handle button close of keypad
     */
    private void onButtonClose() {
        if (mKeypadMode) {
            PersonalAccountValetModeNotActivatedPopup personalAccountValetModeNotActivatedPopup
                    = new PersonalAccountValetModeNotActivatedPopup(mContext.getApplicationContext());
            personalAccountValetModeNotActivatedPopup.showPopup(null);
            dismiss();
        } else {
            PersonalAccountUtilities.dismissAllDialogs(getFragmentManager());
        }
    }

    /**
     * @brief Method for keypad numbers button press.
     * @param view : view.
     */
    private void onClickKeyboard(View view) {
        switch (view.getId()) {
            case R.id.button_zero:
                mValetModePinNumber = mTextEntryField.getText().toString() + UiConstants.VALET_MODE_NUMBER_ZERO;
                break;
            case R.id.button_one:
                mValetModePinNumber = mTextEntryField.getText().toString() + UiConstants.VALET_MODE_NUMBER_ONE;
                break;
            case R.id.button_two:
                mValetModePinNumber = mTextEntryField.getText().toString() + UiConstants.VALET_MODE_NUMBER_TWO;
                break;
            case R.id.button_three:
                mValetModePinNumber = mTextEntryField.getText().toString() + UiConstants.VALET_MODE_NUMBER_THREE;
                break;
            case R.id.button_four:
                mValetModePinNumber = mTextEntryField.getText().toString() + UiConstants.VALET_MODE_NUMBER_FOUR;
                break;
            case R.id.button_five:
                mValetModePinNumber = mTextEntryField.getText().toString() + UiConstants.VALET_MODE_NUMBER_FIVE;
                break;
            case R.id.button_six:
                mValetModePinNumber = mTextEntryField.getText().toString() + UiConstants.VALET_MODE_NUMBER_SIX;
                break;
            case R.id.button_seven:
                mValetModePinNumber = mTextEntryField.getText().toString() + UiConstants.VALET_MODE_NUMBER_SEVEN;
                break;
            case R.id.button_eight:
                mValetModePinNumber = mTextEntryField.getText().toString() + UiConstants.VALET_MODE_NUMBER_EIGHT;
                break;
            case R.id.button_nine:
                mValetModePinNumber = mTextEntryField.getText().toString() + UiConstants.VALET_MODE_NUMBER_NINE;
                break;
            default:
                break;
        }
        mTextEntryField.setText(mValetModePinNumber);
    }

    /**
     * @brief Method to greyed out keypad
     */
    private void disableKeypad() {
        float disableText = PersonalAccountUtilities.getFloatFromId(mContext,
                R.dimen.pa_text_disable_alpha_value);
        mButtonZero.setAlpha(disableText);
        mButtonOne.setAlpha(disableText);
        mButtonTwo.setAlpha(disableText);
        mButtonThree.setAlpha(disableText);
        mButtonFour.setAlpha(disableText);
        mButtonFive.setAlpha(disableText);
        mButtonSix.setAlpha(disableText);
        mButtonSeven.setAlpha(disableText);
        mButtonEight.setAlpha(disableText);
        mButtonNine.setAlpha(disableText);
        float enableText = PersonalAccountUtilities.getFloatFromId(mContext,
                R.dimen.pa_text_enable_alpha_value);
        mButtonOk.setAlpha(enableText);
        mButtonOk.setEnabled(true);
        mButtonBackspace.setAlpha(enableText);
        mButtonBackspace.setEnabled(true);
        mImgBackSpace.setAlpha(enableText);
        mImgBackSpace.setEnabled(true);
        mTextViewGo.setAlpha(enableText);
        mGo.setEnabled(true);
        mGo.setSoundEffectsEnabled(true);
        mGo.setActivated(true);

        mButtonZero.setEnabled(false);
        mButtonOne.setEnabled(false);
        mButtonTwo.setEnabled(false);
        mButtonThree.setEnabled(false);
        mButtonFour.setEnabled(false);
        mButtonFive.setEnabled(false);
        mButtonSix.setEnabled(false);
        mButtonSeven.setEnabled(false);
        mButtonEight.setEnabled(false);
        mButtonNine.setEnabled(false);
    }

    /**
     * @brief Method to greyed out keypad
     */
    private void enableKeypad() {
        float enableText = PersonalAccountUtilities.getFloatFromId(mContext,
                R.dimen.pa_text_enable_alpha_value);
        mButtonZero.setAlpha(enableText);
        mButtonOne.setAlpha(enableText);
        mButtonTwo.setAlpha(enableText);
        mButtonThree.setAlpha(enableText);
        mButtonFour.setAlpha(enableText);
        mButtonFive.setAlpha(enableText);
        mButtonSix.setAlpha(enableText);
        mButtonSeven.setAlpha(enableText);
        mButtonEight.setAlpha(enableText);
        mButtonNine.setAlpha(enableText);

        float disableText = PersonalAccountUtilities.getFloatFromId(mContext,
                R.dimen.pa_text_disable_alpha_value);

        mButtonZero.setEnabled(true);
        mButtonOne.setEnabled(true);
        mButtonTwo.setEnabled(true);
        mButtonThree.setEnabled(true);
        mButtonFour.setEnabled(true);
        mButtonFive.setEnabled(true);
        mButtonSix.setEnabled(true);
        mButtonSeven.setEnabled(true);
        mButtonEight.setEnabled(true);
        mButtonNine.setEnabled(true);

        mGo.setActivated(false);
        if (mValetModePinNumber.trim().isEmpty()) {
            mButtonOk.setAlpha(disableText);
            mButtonOk.setEnabled(false);
            mButtonBackspace.setAlpha(disableText);
            mButtonBackspace.setEnabled(false);
            mImgBackSpace.setAlpha(disableText);
            mImgBackSpace.setEnabled(false);
            mTextViewGo.setAlpha(disableText);
            mGo.setEnabled(false);
            mGo.setSoundEffectsEnabled(false);
        } else if (isValetActivationCalled()) {
            mButtonBackspace.setAlpha(enableText);
            mButtonBackspace.setEnabled(true);
            mImgBackSpace.setAlpha(enableText);
            mImgBackSpace.setEnabled(true);
            mButtonOk.setAlpha(disableText);
            mButtonOk.setEnabled(true);
            mTextViewGo.setAlpha(disableText);
            mGo.setEnabled(true);
            mGo.setSoundEffectsEnabled(true);
        } else {
            mLogUtility.info(LogUtilityConstants.PA_VALET_KEYPAD_FRAGMNT_DISABLE_KEYPAD_INVALID);
        }
    }

    /**
     * @brief Method to validate activation pin number
     */
    private void validateActivatePinNumber() {
        if (isValetActivationCalled()) {
            if (mValetModePinNumber.length() == PIN_NUMBER_LENGTH) {
                setValetActivation(false);
                mPersonalAccountValetKeypadPresenter.setValetModePinNumber(mValetModePinNumber);
                //Valet mode activated popup  needed as per QA CACAQ-2835
                PersonalAccountUtilities.dismissAllDialogs(getFragmentManager());
                int valetModeEnableStatus = mPersonalAccountValetKeypadPresenter.activateValeMode();
                mLogUtility.info(LogUtilityConstants.PA_VALET_KEYPAD_FRAGMNT_VALIDATE_ACTIVATE_PIN_NMBR);
                if (valetModeEnableStatus == PersonalAccountConstants.OperationStatus.SUCCESS) {
                    Fragment parentFragment = getParentFragment();
                    if (parentFragment instanceof PersonalAccountBaseFragment) {
                        ((PersonalAccountBaseFragment) getParentFragment()).updateEditTabView();
                        ((PersonalAccountBaseFragment) getParentFragment()).onAccountDetailsUpdate();
                        ((PersonalAccountBaseFragment) getParentFragment()).onSwitchToLastAccount();
                        ((PersonalAccountBaseFragment) getParentFragment()).onAccountSwitchCompleted();
                    } else {
                        mLogUtility.info(LogUtilityConstants.PA_VALET_KEYPAD_FRAGMNT_VALIDATE_ACTIVATE_PIN_ERROR);
                    }
                } else {
                    mLogUtility.info(LogUtilityConstants.PA_VALET_KEYPAD_FRAGMNT_VALIDATE_ACTIVATE_PIN_NOT_ENABLED);
                }
                //delay added for theme change
                new Handler().postDelayed(() -> {
                    if (mContext != null) {
                        PersonalAccountValetModeActivatedPopup valetModeActivatedPopup
                                = new PersonalAccountValetModeActivatedPopup(mContext);
                        valetModeActivatedPopup.showPopup(null);
                    }
                }, UiConstants.VALET_MODE_POPUP_DELAY_MILLIS);
            } else {
                setValetActivation(true);
                mPersonalAccountValetKeypadPresenter.playBonkTone();
                String content = mContext.getString(
                        hmi.common.resources.R.string.pa_valet_mode_pin_must_be_4_text);
                PersonalAccountValetModePinConditionPopup valetModePinConditionPopup
                        = new PersonalAccountValetModePinConditionPopup(mContext);
                valetModePinConditionPopup.setLayoutContent(content);
                valetModePinConditionPopup.showPopup(null);
            }
        }
    }

    /**
     * @brief Method to validate deactivation pin number
     */
    private void validateDeactivatePinNumber() {
        if (mValetModePinNumber.length() == PIN_NUMBER_LENGTH) {
            String validPinNumber = mPersonalAccountValetKeypadPresenter.getValetModePin();
            if (mValetModePinNumber.equalsIgnoreCase(validPinNumber)) {
                PersonalAccountValetDeactivatedPopup deactivatedPopup
                        = new PersonalAccountValetDeactivatedPopup(mContext);
                deactivatedPopup.setValetModeDeactivatedListener(this);
                deactivatedPopup.showPopup(null);
                mPopupDismissListener.onValetModeDeactivatedPopupShow(true);
                int deactivatedStatus = mPersonalAccountValetKeypadPresenter.deactivateValetMode();
                mLogUtility.info(LogUtilityConstants
                        .PA_VALET_KEYPAD_FRAGMNT_VALIDATE_DEACTIVATE_STATUS, deactivatedStatus);
                if (deactivatedStatus == PersonalAccountConstants.OperationStatus.SUCCESS) {
                    mPopupDismissListener.onPopupDismissed();
                    mIncorrectPinEnterCount = CLEAR_PIN_NUMBER;
                    mLogUtility.info(LogUtilityConstants
                            .PA_VALET_KEYPAD_FRAGMNT_VALIDATE_DEACTIVATE_STATUS_DEACTIVATED);
                    PersonalAccountUtilities.dismissAllDialogs(getFragmentManager());
                } else {
                    mLogUtility.info(LogUtilityConstants
                            .PA_VALET_KEYPAD_FRAGMNT_VALIDATE_DEACTIVATE_STATUS_NOT_DEACTIVATED);
                }
            } else {
                mIncorrectPinEnterCount++;
                mLogUtility.info(LogUtilityConstants
                        .PA_VALET_KEYPAD_FRAGMNT_VALIDATE_DEACTIVATE_INVALID_PIN_COUNT, mIncorrectPinEnterCount);
                handleIncorrectPin();
            }
        } else {
            handlePinCondition();
        }
    }

    /**
     * @brief Method to handle backspace button
     */
    private void onClickBackspace() {
        String text = mTextEntryField.getText().toString();
        if (text.length() > UiConstants.KEYPAD_TEXT_LENGTH_ZERO) {
            mTextEntryField.setText(text.substring(UiConstants.KEYPAD_TEXT_BEGIN_INDEX,
                    text.length() - UiConstants.KEYPAD_TEXT_END_INDEX));
            mValetModePinNumber = mTextEntryField.getText().toString();
        }
    }

    /**
     * @brief Method to handle entry pin condition
     */
    private void handlePinCondition() {
        mPersonalAccountValetKeypadPresenter.playBonkTone();
        String content = mContext.getString(
                hmi.common.resources.R.string.pa_valet_mode_pin_must_be_4_text);
        PersonalAccountValetModePinConditionPopup valetModePinConditionPopup
                = new PersonalAccountValetModePinConditionPopup(mContext);
        valetModePinConditionPopup.setLayoutContent(content);
        valetModePinConditionPopup.showPopup(null);
    }

    /**
     * @brief Method to handle incorrect valet mode pin
     */
    private void handleIncorrectPin() {
        if (mIncorrectPinEnterCount < MAX_NO_OF_PIN_ENTRY) {
            mPersonalAccountValetKeypadPresenter.playBonkTone();
            String content = mContext.getString(
                    hmi.common.resources.R.string.pa_valet_mode_pin_incorrect_text);
            PersonalAccountValetModePinConditionPopup valetModePinConditionPopup
                    = new PersonalAccountValetModePinConditionPopup(mContext);
            valetModePinConditionPopup.setLayoutContent(content);
            valetModePinConditionPopup.showPopup(null);
        } else {
            dismiss();
            if (mPopupDismissListener != null) {
                mPopupDismissListener.onValetModeDeactivateBlocked();
            }
            mPersonalAccountValetKeypadPresenter.startTimer();
        }
    }

    /**
     * @brief Method to set dismiss listener
     * @param popupDismissListener : Instance of IPopupDismissListener
     */
    public void setDismissListener(IPopupDismissListener popupDismissListener) {
        mPopupDismissListener = popupDismissListener;
    }

    /**
     * @brief Method to handle valet mode deactivated popup dismiss
     */
    @Override
    public void onValetModeDeactivatedPopupDismiss() {
        mPopupDismissListener.onValetModeDeactivatedPopupShow(false);
    }

    /**
     * @brief Method is called when fragment is destroyed
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        mPersonalAccountValetKeypadPresenter.setFullScreenVisible(false);
    }

    /**
     * @brief Method to pin ok button press and perform it's functionality.
     */
    public void onclickOkButton() {
        if (mKeypadMode) {
            validateActivatePinNumber();
        } else {
            validateDeactivatePinNumber();
        }
    }
}