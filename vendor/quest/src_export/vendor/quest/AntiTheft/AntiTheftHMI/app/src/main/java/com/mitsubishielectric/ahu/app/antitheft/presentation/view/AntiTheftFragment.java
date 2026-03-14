/**
 * @file      AntiTheftFragment.java
 * @brief     AntiTheftFragment loads the Fragments for antiTheft key entering.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Praveen Dewangan & Kavya B
 */

package com.mitsubishielectric.ahu.app.antitheft.presentation.view;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.SystemClock;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.mitsubishielectric.ahu.app.antitheft.R;
import com.mitsubishielectric.ahu.app.antitheft.common.AntiTheftLogIds;
import com.mitsubishielectric.ahu.app.antitheft.common.components.Util;
import com.mitsubishielectric.ahu.app.antitheft.common.constant.AntiTheftConstants;
import com.mitsubishielectric.ahu.app.antitheft.common.constant.UiResourceConstant;
import com.mitsubishielectric.ahu.app.antitheft.presentation.presenter.AntiTheftPresenter;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

/**
 * @brief AntiTheftFragment loads the Fragments for antiTheft key entering.
 */
public class AntiTheftFragment extends Fragment implements IAntiTheftView,
        View.OnClickListener {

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
    private ImageButton mImageButtonClose;
    private ImageView mImageViewDone;
    private ImageView mImageViewClear;
    private TextView mTextViewDone;

    /**
     * Instance of Util
     */
    private Util mUtil = new Util();

    /**
     * Variable used for storing the auto filled status.
     */
    private boolean mIsAutoFilled;

    /**
     * Instance of AntiTheftPresenter
     */
    private AntiTheftPresenter mAntiTheftPresenter = new AntiTheftPresenter(this);

    /**
     * instance of Cyclic Log
     */
    private LogUtility mLogerInstance;

    /**
     * @brief Constructor for AntiTheftFragment.
     */
    public AntiTheftFragment() {
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.ANTI_THEFT_HMI_ID);
    }

    /**
     * @brief Method invokes when view is created.
     *
     * @param inflater           LayoutInflater object that can be used to inflate any views
     *                           in the fragment
     * @param container          Contains the view to be attached
     * @param savedInstanceState Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle)
     * @return AntiTheftFragmentView.
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        entryLog();
        if (getActivity().getWindow() != null) {
            getActivity().getWindow().setSoftInputMode(WindowManager.LayoutParams
                    .SOFT_INPUT_STATE_ALWAYS_HIDDEN);
        }
        // View to inflate the layout for this fragment
        final View view = inflater.inflate(R.layout.fragment_anti_theft,
                container, false);
        mLogerInstance.debug(AntiTheftLogIds.ANTITHEFT_FRAGMENT_ONCREATEVIEW,
                "AntiTheftFragment onCreateView() is called");
        initializeView(view);
        exitLog();
        return view;
    }

    /**
     * @brief Method to get the screen resolution
     * @param applicationContext : variable of context
     */
    private int getScreenSize(Context applicationContext) {
        int screenSize;
        ScreenResolution screenResolution = ScreenResolution.getInstance(applicationContext);
        screenSize = screenResolution.getScreenSize();
        return screenSize;
    }

    /**
     * @brief Method to initialize UI components.
     */
    private void initializeView(View view) {
        entryLog();
        TextView title = view.findViewById(R.id.text_view_status);
        title.setText(mUtil.getStringResource(getContext(),
                hmi.common.resources.R.string.antitheft_radio_locked));
        TextView header = view.findViewById(R.id.text_view_antitheft_header);
        header.setText(mUtil.getStringResource(getContext(),
                hmi.common.resources.R.string.antitheft_enter_code));
        mButtonOne = view.findViewById(R.id.button_one);
        mButtonOne.setText(UiResourceConstant.BTN_ONE);
        mButtonTwo = view.findViewById(R.id.button_two);
        mButtonTwo.setText(UiResourceConstant.BTN_TWO);
        mButtonThree = view.findViewById(R.id.button_three);
        mButtonThree.setText(UiResourceConstant.BTN_THREE);
        mButtonFour = view.findViewById(R.id.button_four);
        mButtonFour.setText(UiResourceConstant.BTN_FOUR);
        mButtonFive = view.findViewById(R.id.button_five);
        mButtonFive.setText(UiResourceConstant.BTN_FIVE);
        mButtonSix = view.findViewById(R.id.button_six);
        mButtonSix.setText(UiResourceConstant.BTN_SIX);
        mButtonSeven = view.findViewById(R.id.button_seven);
        mButtonSeven.setText(UiResourceConstant.BTN_SEVEN);
        mButtonEight = view.findViewById(R.id.button_eight);
        mButtonEight.setText(UiResourceConstant.BTN_EIGHT);
        mButtonNine = view.findViewById(R.id.button_nine);
        mButtonNine.setText(UiResourceConstant.BTN_NINE);
        mButtonZero = view.findViewById(R.id.button_zero);
        mButtonZero.setText(UiResourceConstant.BTN_ZERO);
        mImageButtonClose = view.findViewById(R.id.button_close);
        mImageViewClear = view.findViewById(R.id.image_view_backspace);
        mImageViewDone = view.findViewById(R.id.image_view_done);
        mTextViewDone = view.findViewById(R.id.text_view_button_done);
        mTextViewDone.setEnabled(false);
        mImageViewDone.setEnabled(false);

        if (getScreenSize(getActivity().getApplicationContext()) == CommonControlConstants
                .ScreenSize.EIGHT_POINT_FOUR || getScreenSize(getActivity().getApplicationContext())
                == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
            mImageViewDone.setVisibility(View.GONE);
            mTextViewDone.setText(mUtil.getStringResource(getContext(),
                    hmi.common.resources.R.string.antitheft_done));
        } else {
            mImageViewDone.setVisibility(View.VISIBLE);
            mTextViewDone.setText(mUtil.getStringResource(getContext(),
                    hmi.common.resources.R.string.antitheft_done));
        }
        mEditNumber = view.findViewById(R.id.edit_text_number);
        mEditNumber.setText(AntiTheftConstants.EMPTY_TEXT);
        mEditNumber.setCursorVisible(true);
        getCursorFocus(mEditNumber);
        initViews();
        exitLog();
    }



    /**
     *@brief Invokes when Fragment is started.
     */
    @Override
    public void onStart() {
        entryLog();

        super.onStart();
        initialize();
        mEditNumber.setFocusable(true);
        mLogerInstance.debug(AntiTheftLogIds.ANTITHEFT_FRAGMENT_ONSTART,
                "AntiTheftFragment onStart() is called");
        exitLog();
    }

    /**
     *@brief Invokes when Fragment is resumed.
     */
    @Override
    public void onResume() {
        entryLog();
        super.onResume();
        mEditNumber.setFocusable(true);
        mEditNumber.setCursorVisible(true);
        mLogerInstance.debug(AntiTheftLogIds.ANTITHEFT_FRAGMENT_ONRESUME,
                "AntiTheftFragment onResume() is called");
        exitLog();
    }

    /**
     *@brief Method to initialize the AntiTheftPresenter
     */
    @Override
    public void initialize() {
        entryLog();
        mAntiTheftPresenter.initialize(getContext());
        exitLog();
    }

    /**
     * @brief Overridden method used to set click listeners for Ui components.
     * @param view : Instance of View
     */
    @Override
    public void onClick(View view) {
        entryLog();
        char digit = Character.MAX_VALUE;
        int i = view.getId();
        mLogerInstance.debug(AntiTheftLogIds.KEYPADFRAGMENT_ONCLICK, i);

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

        }  else if (i == R.id.button_close) {
            onClickOfClose();
        } else if (i == R.id.image_view_backspace) {
            String value = removeLastString(mEditNumber.getText().toString());
            mEditNumber.clearComposingText();
            mEditNumber.setText(value);
            mEditNumber.setSelection(mEditNumber.getText().length());
        } else if (i == R.id.image_view_done || i == R.id.text_view_button_done) {
            onClickOfDone(mEditNumber.getText().toString());
        } else {
            Integer idValue = view.getId();
            mLogerInstance.debug(AntiTheftLogIds.KEYPADFRAGMENT_ONCLICK, idValue);
        }
        if (!((i == R.id.image_view_backspace) || i == R.id.image_view_done)) {
            addNumber(digit);
        }

        exitLog();
    }

    /**
     * @brief Method to get cusor focus on EditTextfield
     * @param primaryTextField  EditTextfield
     */
    public void getCursorFocus(final EditText primaryTextField) {
        (new Handler()).postDelayed(new Runnable() {
            public void run() {
                primaryTextField.dispatchTouchEvent(MotionEvent.obtain(SystemClock.uptimeMillis(),
                        SystemClock.uptimeMillis(), MotionEvent.ACTION_DOWN, 0, 0, 0));
                primaryTextField.dispatchTouchEvent(MotionEvent.obtain(SystemClock.uptimeMillis(),
                        SystemClock.uptimeMillis(), MotionEvent.ACTION_UP, 0, 0, 0));
                mLogerInstance.debug(AntiTheftLogIds.ANTITHEFT_FRAGMENT_CHANGE_KEYPAD_STATE,
                        "After cursor focus on" + "Cursor visibility" + mEditNumber.isCursorVisible());

            }
        }, 100);
    }

    /**
     * @brief Method to remove Last String of teh entered code
     * @param lastString : last String to be removed
     * @return String : returns the trimmed string
     */
    public String removeLastString(String lastString) {
        entryLog();

        if (lastString != null && lastString.length() > 0) {
            lastString = lastString.substring(0, lastString.length() - 1);
        }

        exitLog();
        return lastString;
    }

    /**
     * @brief Function is used to set click listeners.
     */
    private void initViews() {
        entryLog();
        final float disableText = mUtil.getFloatFromId(getContext(),
                R.dimen.antitheft_text_disable_alpha_value);
        // Setting onClickListener for all the buttons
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
        mEditNumber.setFocusable(true);
        mImageViewClear.setAlpha(disableText);
        mImageViewClear.setEnabled(false);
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
                float enableText = mUtil.getFloatFromId(getContext(),
                        R.dimen.antitheft_text_enable_alpha_value);
                mEditNumber.setFocusable(true);
                if (count >= AntiTheftConstants.ANTITHEFT_MIN_PIN_LENGHTH) {
                    mImageViewClear.setAlpha(enableText);
                    mImageViewClear.setEnabled(true);
                } else {
                    mImageViewClear.setAlpha(disableText);
                    mImageViewClear.setEnabled(false);
                }
                if (count == AntiTheftConstants.ANTITHEFT_PIN_LENGHTH) {
                    mTextViewDone.setTextColor(mUtil.getColor(getContext(),
                            hmi.common.resources.R.color.color_media_tune_bt_fg_text_color_1));
                    mTextViewDone.setEnabled(true);
                    mImageViewDone.setEnabled(true);
                    mEditNumber.setCursorVisible(false);
                    changeKeypadState(false);
                } else {
                    mTextViewDone.setTextColor(mUtil.getColor(getContext(),
                            hmi.common.resources.R.color.color_media_tune_bt_disabled_fg_text_color_1));
                    mImageViewDone.setEnabled(false);
                    mTextViewDone.setEnabled(false);
                    mEditNumber.setCursorVisible(true);
                    changeKeypadState(true);
                }
                mLogerInstance.debug(AntiTheftLogIds.ANTITHEFT_FRAGMENT_CHANGE_KEYPAD_STATE,
                        "text change" + count + "Cursor visibility" + mEditNumber.isCursorVisible());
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

        mImageViewClear.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                mEditNumber.clearComposingText();
                mEditNumber.setText(AntiTheftConstants.EMPTY_TEXT);
                mEditNumber.setCursorVisible(true);
                return true;
            }
        });

        exitLog();
    }

    /**
     * @brief Method to call to change keypad state
     */
    private void changeKeypadState(boolean numpadState) {
        entryLog();
        final boolean state = numpadState;
        getActivity().runOnUiThread(new Runnable() {
            @Override
            public void run() {
                mButtonOne.setEnabled(state);
                mButtonTwo.setEnabled(state);
                mButtonThree.setEnabled(state);
                mButtonFour.setEnabled(state);
                mButtonFive.setEnabled(state);
                mButtonSix.setEnabled(state);
                mButtonSeven.setEnabled(state);
                mButtonEight.setEnabled(state);
                mButtonNine.setEnabled(state);
                mButtonZero.setEnabled(state);
            }
        });
        exitLog();
    }

    /**
     * @brief Method to call to reset UI components
     */
    public void resetUiComponents() {
        entryLog();
        float disableText = mUtil.getFloatFromId(getContext(),
                R.dimen.antitheft_text_disable_alpha_value);
        mImageViewClear.setAlpha(disableText);
        mImageViewClear.setEnabled(false);
        mTextViewDone.setTextColor(mUtil.getColor(getContext(),
                hmi.common.resources.R.color.color_media_tune_bt_disabled_fg_text_color_1));
        if (getScreenSize(getActivity().getApplicationContext()) == CommonControlConstants
                .ScreenSize.EIGHT_POINT_FOUR || getScreenSize(getActivity()
                .getApplicationContext()) == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
            mTextViewDone.setEnabled(false);
        } else {
            mImageViewDone.setEnabled(false);
            mTextViewDone.setEnabled(false);
        }
        exitLog();
    }

    /**
     * @brief Method call to reset UI components
     */
    @Override
    public void reInitiateUiComponents() {
        entryLog();
        float disableText = mUtil.getFloatFromId(getContext(),
                R.dimen.antitheft_text_disable_alpha_value);
        mLogerInstance.debug(AntiTheftLogIds.ANTITHEFT_FRAGMENT_REINITIATEUI_CALLED);
        mEditNumber.setText(AntiTheftConstants.EMPTY_TEXT);
        mEditNumber.setCursorVisible(true);
        mImageViewClear.setAlpha(disableText);
        mImageViewClear.setEnabled(false);
        mTextViewDone.setTextColor(mUtil.getColor(getContext(),
                hmi.common.resources.R.color.color_media_tune_bt_disabled_fg_text_color_1));
        if (getScreenSize(getActivity().getApplicationContext()) == CommonControlConstants
                .ScreenSize.EIGHT_POINT_FOUR || getScreenSize(getActivity()
                .getApplicationContext()) == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
            mTextViewDone.setEnabled(false);
        } else {
            mImageViewDone.setEnabled(false);
            mTextViewDone.setEnabled(false);
        }
        changeKeypadState(true);
        mLogerInstance.debug(AntiTheftLogIds.ANTITHEFT_FRAGMENT_REINITIATED);
        exitLog();
    }

    /**
     * @brief Method to call when Done button is clicked
     * @param enteredCode : String - Entered anti Theft Code
     */
    @Override
    public void onClickOfDone(String enteredCode) {
        entryLog();
        if (enteredCode.length() == AntiTheftConstants.ANTITHEFT_PIN_LENGHTH) {
            resetUiComponents();
            mAntiTheftPresenter.checkAntiTheftCode(enteredCode);
        }
        exitLog();
    }

    /**
     * @brief Method on click of close button
     */
    @Override
    public void onClickOfClose() {
        entryLog();
        mLogerInstance.debug(AntiTheftLogIds.ANTITHEFT_ANTITHEFTFRAGMENT_ONCLOSE,
                "Close button of AntiTheftFragment has been clicked");
        mAntiTheftPresenter.launchAppDrawer();
        resetUiComponents();
        finishAntiTheftView();
        exitLog();
    }

    /**
     * @brief Method used to set entered number to the edit field.
     * @param digit : The digit entered in the keypad
     */
    private void addNumber(char digit) {
        entryLog();

        if (mEditNumber.getText().length() < AntiTheftConstants.ANTITHEFT_PIN_LENGHTH) {

            String fullNumber = mEditNumber.getText().toString();
            int cursorPosition = mEditNumber.getSelectionStart();
            //If number field is auto filled with search result, then full number will be upto
            // cursor position.
            if (mIsAutoFilled) {
                fullNumber = fullNumber.substring(UiResourceConstant.INDEX_ZERO,
                        cursorPosition);
            }
            mLogerInstance.debug(AntiTheftLogIds.KEYPADFRAGMENT_ADDNUMBER_ISAUTOFILLED, cursorPosition);
            String cursorLeftNumber = fullNumber.substring(UiResourceConstant.INDEX_ZERO,
                    cursorPosition);
            String cursorRightNumber = fullNumber.substring(cursorPosition, fullNumber.length());
            String finalNumber = cursorLeftNumber + digit + cursorRightNumber;
            mIsAutoFilled = false;
            mEditNumber.setText(finalNumber);
            mEditNumber.setSelection(cursorPosition + UiResourceConstant.INDEX_ONE);
        } else {
            mLogerInstance.debug(AntiTheftLogIds.KEYPADFRAGMENT_ADDNUMBER_VALIDATION,
                    "Code cannot be more than Four digits");
        }

        exitLog();
    }

    /**
     *@brief Method to finish AntiTheft.
     */
    @Override
    public void finishAntiTheftView() {
        entryLog();
        getActivity().finish();
        exitLog();
    }

    /**
     * @brief This method is called when AntiTheftfragment is destroyed
     */
    @Override
    public void onDestroy() {
        entryLog();
        super.onDestroy();
        mLogerInstance.debug(AntiTheftLogIds.ANTITHEFT_FRAGMENT_ONDESTROY,
                "AntiTheft Fragment onDestroy() method is called");
        mAntiTheftPresenter.serviceUnbind();
        exitLog();
    }



}

