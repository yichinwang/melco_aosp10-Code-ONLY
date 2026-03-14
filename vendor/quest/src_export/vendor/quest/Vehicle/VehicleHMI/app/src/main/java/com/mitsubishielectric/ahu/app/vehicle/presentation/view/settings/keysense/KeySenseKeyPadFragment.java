package com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.keysense;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;

import android.os.Handler;
import android.telephony.TelephonyManager;
import android.text.Editable;
import android.text.TextWatcher;
import android.text.method.PasswordTransformationMethod;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.mitsubishielectric.ahu.app.vehicle.R;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Util;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.UiResourceConstant;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiLogId;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.keysense.KeySensePresenter;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.keysense.animation.ButtonBounceInterpolator;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.Utils;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

public class KeySenseKeyPadFragment extends DialogFragment implements View.OnClickListener, IKeySenseView {

    /**
     * Delay for close keypad
     */
    public static final int DELAY_TO_CLOSE_KEYPAD = 250;

    /**
     * Integer Constant for index values
     */
    public static final int INDEX_ZERO = 0;
    public static final int INDEX_ONE = 1;

    /**
     * Variable to store valet mode pin entry time
     */
    private static final int MAX_NO_OF_PIN_ENTRY = 3;

    /**
     * Variable to denote pin number cleared
     */
    //private static final int CLEAR_PIN_NUMBER = 0;


    /**
     * Variable to store pin number entered
     */
    private static int sIncorrectPinEnterCount = 1;

    /**
     * Boolean variable to set sattus for keysens
     */
    private static boolean sIsKeySenseOnForeground = false;

    /**
     * Constant to store key as amplitude.
     */
    private static final double AMPLITUDE = 0.1;

    /**
     * Constant to store key as frequency.
     */
    private static final double FREQUENCY = 20;

    /**
     * Characters corresponding to each button in keypad
     */
    private static final char KEY_ZERO = '0';
    private static final char KEY_ONE = '1';
    private static final char KEY_TWO = '2';
    private static final char KEY_THREE = '3';
    private static final char KEY_FOUR = '4';
    private static final char KEY_FIVE = '5';
    private static final char KEY_SIX = '6';
    private static final char KEY_SEVEN = '7';
    private static final char KEY_EIGHT = '8';
    private static final char KEY_NINE = '9';

    TelephonyManager mTelephonyManager;

    /**
     * Ui components
     */
    private EditText mEditNumber;
    private Button mButtonOne;
    private Button mButtonTwo;
    private Button mButtonThree;
    private Button mButtonFour;
    private Button mButtonFive;
    private Button mButtonSix;
    private Button mButtonSeven;
    private Button mButtonEight;
    private Button mButtonNine;
    private Button mButtonZero;
    private RelativeLayout mImageButtonClose;
    private ImageView mImageViewDone;
    private RelativeLayout mImageViewClear;
    private TextView mTextViewDone;
    private TextView mTextViewKeypad;
    private TextView mTextViewTitle;

    /**
     * Variable to track event time
     */
    private long mLastClickTime = 0;

    /**
     * Variable used for storing the auto filled status.
     */
    private boolean mIsAutoFilled;

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Instance of PersonalAccountValetKeypadPresenter.
     */
    private final KeySensePresenter mKeySensePresenter =
        new KeySensePresenter(this);



    /**
     * Instance of Util
     */
    private Util mUtil = new Util();

    /**
     * Instance of Handler to generate a delay
     */
    private Handler mHandler = new Handler();

    /**
     * @brief constructor
     */
    public KeySenseKeyPadFragment() {
        entryLog();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
        exitLog();
    }

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, Bundle savedInstanceState) {
        entryLog();
        if (getActivity().getWindow() != null) {
            getActivity().getWindow().setSoftInputMode(WindowManager.LayoutParams
                .SOFT_INPUT_STATE_ALWAYS_HIDDEN);
        }
        // View to inflate the layout for this fragment
        final View view = inflater.inflate(R.layout.fragment_keysense_keypad,
            container, false);
        mTelephonyManager = (TelephonyManager) getActivity()
            .getSystemService(Context.TELEPHONY_SERVICE);
        initializeUi(view);
        exitLog();
        return view;
    }

    /**
     * @param view               : Contains the view to be attached.
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle).
     * @brief Method invokes when view is created.
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        entryLog();
        exitLog();
    }

    /**
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle).
     * @return dialog : returns the instance of the currently shown dialog.
     * @brief method invoked when the dialog is created
     */
    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        TraceLog.entryLog();
        setStyle(STYLE_NORMAL, R.style.DialogTheme);
        exitLog();
        return super.onCreateDialog(savedInstanceState);
    }

    /**
     * @param view : Instance of view
     * @brief Method to initialize ui components of valet mode keypad
     */
    private void initializeUi(View view) {
        entryLog();
        mButtonOne = view.findViewById(R.id.button_one);
        mButtonOne.setText(VehicleHmiConstants.BTN_ONE);
        mButtonTwo = view.findViewById(R.id.button_two);
        mButtonTwo.setText(VehicleHmiConstants.BTN_TWO);
        mButtonThree = view.findViewById(R.id.button_three);
        mButtonThree.setText(VehicleHmiConstants.BTN_THREE);
        mButtonFour = view.findViewById(R.id.button_four);
        mButtonFour.setText(VehicleHmiConstants.BTN_FOUR);
        mButtonFive = view.findViewById(R.id.button_five);
        mButtonFive.setText(VehicleHmiConstants.BTN_FIVE);
        mButtonSix = view.findViewById(R.id.button_six);
        mButtonSix.setText(VehicleHmiConstants.BTN_SIX);
        mButtonSeven = view.findViewById(R.id.button_seven);
        mButtonSeven.setText(VehicleHmiConstants.BTN_SEVEN);
        mButtonEight = view.findViewById(R.id.button_eight);
        mButtonEight.setText(VehicleHmiConstants.BTN_EIGHT);
        mButtonNine = view.findViewById(R.id.button_nine);
        mButtonNine.setText(VehicleHmiConstants.BTN_NINE);
        mButtonZero = view.findViewById(R.id.button_zero);
        mButtonZero.setText(VehicleHmiConstants.BTN_ZERO);
        mImageButtonClose = view.findViewById(R.id.button_close);
        mImageViewClear = view.findViewById(R.id.image_view_backspace);
        mImageViewDone = view.findViewById(R.id.image_view_done);
        mTextViewDone = view.findViewById(R.id.text_view_button_done);
        mTextViewKeypad = view.findViewById(R.id.text_view_antitheft_header);
        if (getScreenSize(getActivity().getApplicationContext()) == CommonControlConstants
            .ScreenSize.EIGHT_POINT_FOUR || getScreenSize(getActivity().getApplicationContext())
            == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
            mImageViewDone.setVisibility(View.GONE);
        } else {
            mImageViewDone.setVisibility(View.VISIBLE);
        }
        mEditNumber = view.findViewById(R.id.edit_text_number);
        mEditNumber.setText("");
        mTextViewTitle = view.findViewById(R.id.text_view_status);

        mTextViewTitle.setText(Util.getStringResource(getContext(),
            UiResourceConstant.CONST_KEYSENSE_TITLE));
        mTextViewDone.setText(Util.getStringResource(getContext(),
            UiResourceConstant.CONST_KEYSENSE_OK_BUTTON));

        initViews();
        exitLog();
    }

    /**
     * @brief Function is used to set click listeners.
     */
    private void initViews() {
        mButtonOne.setOnClickListener(this);
        mButtonTwo.setOnClickListener(this);
        mButtonThree.setOnClickListener(this);
        mButtonFour.setOnClickListener(this);
        mButtonFive.setOnClickListener(this);
        mButtonSix.setOnClickListener(this);
        mButtonSeven.setOnClickListener(this);
        mButtonEight.setOnClickListener(this);
        mButtonNine.setOnClickListener(this);
        mButtonZero.setOnClickListener(this);
        mImageViewClear.setOnClickListener(this);
        mImageButtonClose.setOnClickListener(this);
        mEditNumber.setShowSoftInputOnFocus(false);
        mImageViewClear.setEnabled(false);

        if (mKeySensePresenter.getKeySenseStatus() == VehicleHmiConstants.KeySenseStatus.SUCCESS) {
            mEditNumber.setTransformationMethod(new AsteriskPasswordTransformationMethod());
            mTextViewKeypad.setText(Utils.getStringResource(getActivity(),
                UiResourceConstant.CONST_KEYSENSE_KEYSENSE_ENTER_PIN));
        } else {
            mTextViewKeypad.setText(Utils.getStringResource(getActivity(),
                UiResourceConstant.CONST_KEYSENSE_KEYPAD_NEW_PIN));
        }
        resetUiComponents();
        if (getScreenSize(getActivity().getApplicationContext()) == CommonControlConstants
            .ScreenSize.EIGHT_POINT_FOUR || getScreenSize(getActivity().getApplicationContext())
            == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
            mTextViewDone.setOnClickListener(this);
        } else {
            mImageViewDone.setOnClickListener(this);
        }
        mEditNumber.addTextChangedListener(new TextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (count >= VehicleHmiConstants.KEYSENSE_MIN_PIN_LENGHTH) {
                    mImageViewClear.setEnabled(true);
                } else {
                    mImageViewClear.setEnabled(false);
                }

                if (count == VehicleHmiConstants.KEYSENSE_PIN_LENGHTH) {
                    mTextViewDone.setEnabled(true);
                    mImageViewDone.setEnabled(true);
                    changeKeypadState(false);
                    mImageViewDone.setBackground(Util.getImageFromResourceManager(getActivity().getApplicationContext(),
                        UiResourceConstant.IC_KEYSENSE_OK_BUTTON_ENABLED));
                } else {
                    changeKeypadState(true);
                    mImageViewDone.setBackground(Util.getImageFromResourceManager(getActivity().getApplicationContext(),
                        UiResourceConstant.IC_KEYSENSE_OK_BUTTON_DISABLED));
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {
                /**
                 * This method is not required so implementation has not been provided.
                 */
            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                /**
                 * This method is not required so implementation has not been provided.
                 */
            }
        });
        exitLog();
    }

    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        char digit = Character.MAX_VALUE;
        int i = view.getId();
        if (i == R.id.button_one) {
            digit = KEY_ONE;
        } else if (i == R.id.button_two) {
            digit = KEY_TWO;
        } else if (i == R.id.button_three) {
            digit = KEY_THREE;
        } else if (i == R.id.button_four) {
            digit = KEY_FOUR;
        } else if (i == R.id.button_five) {
            digit = KEY_FIVE;
        } else if (i == R.id.button_six) {
            digit = KEY_SIX;
        } else if (i == R.id.button_seven) {
            digit = KEY_SEVEN;
        } else if (i == R.id.button_eight) {
            digit = KEY_EIGHT;
        } else if (i == R.id.button_nine) {
            digit = KEY_NINE;
        } else if (i == R.id.button_zero) {
            digit = KEY_ZERO;
        } else if (i == R.id.button_close) {
            onClickOfClose();
        } else if (i == R.id.image_view_backspace) {
            String value = removeLastString(mEditNumber.getText().toString());
            mEditNumber.clearComposingText();
            mEditNumber.setText(value);
            mEditNumber.setSelection(mEditNumber.getText().length());
        } else if (i == R.id.image_view_done || i == R.id.text_view_button_done) {
            onClickOfDone(mEditNumber.getText().toString());
        } else {
            view.getId();
        }
        if (!((i == R.id.image_view_backspace) || i == R.id.image_view_done)) {

            addNumber(digit);
        }
        TraceLog.exitLog();
    }

    private void changeKeypadState(boolean numpadState) {
        mButtonOne.setEnabled(numpadState);
        mButtonTwo.setEnabled(numpadState);
        mButtonThree.setEnabled(numpadState);
        mButtonFour.setEnabled(numpadState);
        mButtonFive.setEnabled(numpadState);
        mButtonSix.setEnabled(numpadState);
        mButtonSeven.setEnabled(numpadState);
        mButtonEight.setEnabled(numpadState);
        mButtonNine.setEnabled(numpadState);
        mButtonZero.setEnabled(numpadState);
    }

    /**
     * @param applicationContext : variable of context
     * @brief Method to get the screen resolution
     */
    private int getScreenSize(Context applicationContext) {
        int screenSize;
        ScreenResolution screenResolution = ScreenResolution.getInstance(applicationContext);
        screenSize = screenResolution.getScreenSize();
        return screenSize;
    }

    /**
     * @param lastString : last String to be removed
     * @return String : returns the trimmed string
     * @brief Method to remove Last String of teh entered code
     */
    public String removeLastString(String lastString) {
        entryLog();
        if (lastString != null && lastString.length() > 0) {
            lastString = lastString.substring(0, lastString.length() - 1);
        }
        exitLog();
        return lastString;
    }

    @Override
    public void initialize() {

    }

    /**
     * @param enteredCode : String - Entered anti Theft Code
     * @brief Method to call when Done button is clicked
     */
    @Override
    public void onClickOfDone(String enteredCode) {
        TraceLog.entryLog();
        // Load the animation
        final Animation myAnim = AnimationUtils.loadAnimation(getActivity(), R.anim.bounce_interpolator);
        // Use custom animation interpolator to achieve the bounce effect
        ButtonBounceInterpolator interpolator = new ButtonBounceInterpolator(AMPLITUDE, FREQUENCY);
        mImageViewDone.startAnimation(myAnim);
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
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "anim end");
                if (enteredCode.trim().length() == VehicleHmiConstants.KEYSENSE_PIN_LENGHTH) {
                    int status = mKeySensePresenter.getKeySenseStatus();
                    TraceLog.log(Log.INFO, VehicleHmiConstants.KEYSENSE_TAG, "status" + status);
                    if (status == VehicleHmiConstants.KeySenseStatus.SUCCESS) {
                        if (mKeySensePresenter.comparePiN(Integer.parseInt(enteredCode))
                            == VehicleHmiConstants.KeySensePinComparison.STATUS_EQUAL
                            && (getInCorrectPinCountValue() <= MAX_NO_OF_PIN_ENTRY)) {
                            setInCorrectPinCountValue(VehicleHmiConstants.DEFAULT_INT_VALUE_ONE);
                            mKeySensePresenter.startKeySenseSettingsList(VsmServiceInterfaceConstants
                                .Kind.KEY_SENSE);
                            mHandler.postDelayed(() -> {
                                closeKeyPad();
                            }, DELAY_TO_CLOSE_KEYPAD);
                        } else {
                            TraceLog.log(Log.INFO, VehicleHmiConstants.KEYSENSE_TAG, "count"
                                + sIncorrectPinEnterCount);
                            sIncorrectPinEnterCount = sIncorrectPinEnterCount + 1;
                            setInCorrectPinCountValue(sIncorrectPinEnterCount);
                            handleIncorrectPin();
                        }
                    } else {
                        setInCorrectPinCountValue(VehicleHmiConstants.DEFAULT_INT_VALUE_ONE);
                        mKeySensePresenter.setPinNumber(VsmServiceInterfaceConstants
                            .Kind.KEYSENSE_PIN_SETUP, enteredCode);
                    }
                } else {
                    setInCorrectPinCountValue(VehicleHmiConstants.DEFAULT_INT_VALUE_ONE);
                    mKeySensePresenter.errorPinNumber(VsmServiceInterfaceConstants
                        .Kind.KEY_SENSE_PIN_VALIDATION);
                }
            }
        });
        TraceLog.exitLog();
    }

    @Override
    public void onResume() {
        super.onResume();
        setKeySenseOnForeground(true);
    }

    /**
     * @breif Method for close Key sense key pad
     */
    @Override
    public void closeKeyPad() {
        mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_KEYSENSE_KEYPAD_FRAGMENT_CLOSE_KEYPAD);
        setKeySenseOnForeground(false);
        dismiss();
    }

    @Override
    public void onClickOfClose() {
        setKeySenseOnForeground(false);
        dismiss();
    }

    /**
     * @brief Method to handle incorrect valet mode pin
     */
    private void handleIncorrectPin() {
        entryLog();
        int pincount = getInCorrectPinCountValue();

        if (pincount <= MAX_NO_OF_PIN_ENTRY) {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                "Incorect PIN");
            mKeySensePresenter.showIncorrectPinPopUp(VsmServiceInterfaceConstants
                .Kind.KEY_SENSE_INCORRECT_PIN);
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                "timer");
            closeKeyPad();
            setInCorrectPinCountValue(VehicleHmiConstants.DEFAULT_INT_VALUE_ONE);
            mKeySensePresenter.showKeysensePinEntryBlocked(VsmServiceInterfaceConstants
                .Kind.KEY_SENSE_SETUP_BLOCKED);
            mKeySensePresenter.startTimer();
        }
        exitLog();
    }

    /**
     * @brief Method to call to reset UI components
     */
    public void resetUiComponents() {
        entryLog();
        mImageViewClear.setEnabled(false);
        if (getScreenSize(getActivity().getApplicationContext()) == CommonControlConstants
            .ScreenSize.EIGHT_POINT_FOUR || getScreenSize(getActivity()
            .getApplicationContext()) == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
            mTextViewDone.setEnabled(false);
        } else {
            mImageViewDone.setBackground(Util.getImageFromResourceManager(getActivity().getApplicationContext(),
                UiResourceConstant.IC_KEYSENSE_OK_BUTTON_DISABLED));
        }
        exitLog();
    }

    /**
     * @param digit : The digit entered in the keypad
     * @brief Method used to set entered number to the edit field.
     */
    private void addNumber(char digit) {
        entryLog();
        if (mEditNumber.getText().length() < VehicleHmiConstants.KEYSENSE_PIN_LENGHTH) {
            String fullNumber = mEditNumber.getText().toString();
            int cursorPosition = mEditNumber.getSelectionStart();
            if (mIsAutoFilled) {
                fullNumber = fullNumber.substring(INDEX_ZERO,
                    cursorPosition);
            }
            String cursorLeftNumber = fullNumber.substring(INDEX_ZERO,
                cursorPosition);
            String cursorRightNumber = fullNumber.substring(cursorPosition, fullNumber.length());
            String finalNumber = cursorLeftNumber + digit + cursorRightNumber;
            mIsAutoFilled = false;
            mEditNumber.setText(finalNumber);
            mEditNumber.setSelection(cursorPosition + INDEX_ONE);
        }
        exitLog();
    }

    @Override
    public void onPause() {
        dismiss();
        setKeySenseOnForeground(false);
        super.onPause();
    }

    private class AsteriskPasswordTransformationMethod extends PasswordTransformationMethod {
        @Override
        public CharSequence getTransformation(CharSequence source, View view) {
            return new PasswordCharSequence(source);
        }

        private class PasswordCharSequence implements CharSequence {
            private CharSequence mSource;

            public PasswordCharSequence(CharSequence source) {
                mSource = source; // Store char sequence
            }

            public char charAt(int index) {
                return '*'; // This is the important part
            }

            public int length() {
                return mSource.length(); // Return default
            }

            public CharSequence subSequence(int start, int end) {
                return mSource.subSequence(start, end); // Return default
            }
        }
    }

    /**
     * @return mIncorrectPinEnterCount
     * @brief method to get the incorrect pin count
     */
    public static int getInCorrectPinCountValue() {
        return sIncorrectPinEnterCount;
    }

    /**
     * @brief method to set the incorrect pin count
     */
    public static void setInCorrectPinCountValue(int count) {
        sIncorrectPinEnterCount = count;
    }


    /**
     * @param isAvailable status
     * @breif Method to set keySense status
     */
    public static void setKeySenseOnForeground(boolean isAvailable) {
        sIsKeySenseOnForeground = isAvailable;
    }

    /**
     * @return isAvailable
     * @breif Method for keySense on foreground
     */
    public static boolean isKeySenseOnForeground() {
        return sIsKeySenseOnForeground;
    }

}
