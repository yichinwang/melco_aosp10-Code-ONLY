/**
 * @file NumberPicker.java
 * @brief NumberPicker class provides increment and decrement button for a value.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 * ALL RIGHTS RESERVED
 * @author Praveen Dewangan
 */

package com.mitsubishielectric.ahu.app.vehicle.common.components;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.content.Context;
import android.content.res.TypedArray;
import android.media.AudioManager;
import android.os.Handler;

import android.util.AttributeSet;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;

import com.mitsubishielectric.ahu.app.vehicle.R;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.UiResourceConstant;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiLogId;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.trip.VehicleTripPropertyPool;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief NumberPicker class provides increment and decrement button for a value.
 */
public class NumberPicker extends RelativeLayout implements View.OnClickListener, View.OnTouchListener,
        View.OnLongClickListener {

    /**
     * Variable for array of Number Picker
     */
    private int[] mArrayOfNumPicker;

    /**
     * Variable for array of Number Picker unit
     */
    private String[] mArrayOfNumPickerUnit;

    /**
     * Variable for boolean AutoIncrement.
     */
    private boolean mAutoIncrement;
    /**
     * Variable for boolean AutoDecrement.
     */
    private boolean mAutoDecrement;
    /**
     * Instance for OnLongPress handler for repeat update handler.
     */
    private Handler mRepeatUpdateHandler;

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Instance of TextView for current value.
     */
    private TextView mTextViewCurrentValue;

    /**
     * Instance of ImageView for negative button.
     */
    private ImageView mImageButtonNegative;

    /**
     * Instance of ConstraintLayout for negative button.
     */
    private ConstraintLayout mConstraintLayoutDecrease;

    /**
     * Instance of ImageView for positive button.
     */
    private ImageView mImageButtonPositive;

    /**
     * Instance of ConstraintLayout for positive button.
     */
    private ConstraintLayout mConstraintIncrease;

    /**
     * Variable for Settings Minimum value.
     */
    private int mMinValue;
    /**
     * Variable for Settings Maximum value.
     */
    private int mMaxValue;
    /**
     * Variable for Settings step/difference value.
     */
    private int mStep;
    /**
     * Instance of Number Picker.
     */
    private INumberPicker mNumberPicker = null;

    /**
     * Variable for long press is clicked
     */
    private boolean mLongPress;

    /**
     * Instance of context
     */
    private Context mContext;

    /**
     * Variable for boolean isVolumeAdjust.
     */
    private boolean mIsVolumeAdjust = false;

    /**
     * Variable to know the number picker is disabled or not.
     */
    private boolean mIsDisabled = false;

    /**
     * Variable to store longpress delay value.
     */
    private int mLongPressDelay = VehicleHmiConstants.SETTINGS_LONG_PRESS_DELAY;

    /**
     * Variable to store country name..
     */
    private String mCountryName = VehicleHmiConstants.DEFAULT_STRING_VALUE;

    /**
     * Member variable to hold the instance of AudioControlManager.
     */
    private AudioManager mAudioManager;

    /**
     * @param context : Pass the NumberPicker a context from calling Class.
     * @brief Constructor class
     */
    public NumberPicker(Context context) {
        super(context);
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
        this.mContext = context.getApplicationContext();
        setup(context);
    }

    /**
     * @param context : Pass the NumberPicker a context from calling Class.
     * @param attrs   :   Pass the NumberPicker a Attributes from calling Class.
     * @brief Constructor class
     */
    public NumberPicker(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
        this.mContext = context.getApplicationContext();

        TypedArray typedArray = context.getTheme().obtainStyledAttributes(
                attrs, R.styleable.NumberPicker, 0, 0);
        try {
            mIsVolumeAdjust = typedArray.getBoolean(R.styleable.NumberPicker_isVolumeAdjust, mIsVolumeAdjust);
        } finally {
            typedArray.recycle();
        }

        setup(context);
    }

    /**
     * @param context      : Pass the NumberPicker a context from calling Class.
     * @param attrs        : Pass the NumberPicker a Attributes from calling Class.
     * @param defStyleAttr : Pass the NumberPicker a defined Style attribute.
     * @brief Constructor class
     */
    public NumberPicker(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
        this.mContext = context.getApplicationContext();
        setup(context);
    }

    /**
     * @param numberPicker : Instance of INumberPicker
     * @brief To listen to the Interface INumberPicker
     */
    public void addPresenterListener(INumberPicker numberPicker) {
        mNumberPicker = numberPicker;
    }

    /**
     * @param settingPossibleValues : Possible value of setting list
     * @param settingValue          : setting value
     * @return int : mIndex of the number picker list
     * @brief Method to get the mIndex of the array
     */
    private int getIndexOfPossibleValues(int[] settingPossibleValues, int settingValue) {
        entryLog();

        int index = VehicleHmiConstants.SETTING_VALUES_ARRAY_INDEX;
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_NUMBER_PICKER_SETTING_VALUE, settingValue);
        if (settingPossibleValues == null) {
            TraceLog.log(Log.INFO, "NUMBERPICKER",
                    "getIndexOfPossibleValues() settingPossibleValues is Null");
        } else {
            TraceLog.log(Log.INFO, "NumbePicker",
                    "settingPossibleValues size : " + settingPossibleValues.length);
            if (settingPossibleValues.length != 0) {
                for (int i = VehicleHmiConstants.ZERO_INDEX; i < settingPossibleValues.length; i++) {
                    if (settingPossibleValues[i] == settingValue) {
                        index = i;
                    }
                }
            }
        }
        exitLog();
        return index;
    }

    /**
     * @brief Method to decrement the current value when there is negative button click.
     */
    public void onNegativeButtonClick() {
        TraceLog.entryLog();
        int currentNumber;
        if (mStep != VehicleHmiConstants.STEP_VALUE) {
            String[] strValues = mTextViewCurrentValue.getText().toString().split(" ");
            currentNumber = Integer.parseInt(strValues[0]);
            currentNumber = currentNumber - mStep;

            if (currentNumber >= mMinValue) {
                mTextViewCurrentValue.setText(String.valueOf(currentNumber));
                mNumberPicker.onClick();
                if (currentNumber == mMinValue) {
                    enableDisableNegativeClick(false);
                    enableDisablePositiveClick(true);
                } else {
                    enableDisableNegativeClick(true);
                    enableDisablePositiveClick(true);
                }

            } else {
                enableDisableNegativeClick(false);
                enableDisablePositiveClick(true);
                TraceLog.log("onNegativeButtonClickk", "invalid mIndex");
                mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_INVALID_INDEX_NEGETIVE_BUTTON);
            }
        } else {
            String[] strValues = mTextViewCurrentValue.getText().toString().split(" ");
            currentNumber = Integer.parseInt(strValues[0]);
            if (getIndexOfPossibleValues(mArrayOfNumPicker, currentNumber)
                    - VehicleHmiConstants.DECREMENT_VALUE
                    >= VehicleHmiConstants.ZERO_INDEX) {
                currentNumber = mArrayOfNumPicker[getIndexOfPossibleValues(mArrayOfNumPicker,
                        currentNumber)
                        - VehicleHmiConstants.DECREMENT_VALUE];
                if (getIndexOfPossibleValues(mArrayOfNumPicker, currentNumber)
                        <= getIndexOfPossibleValues(mArrayOfNumPicker,
                        mMinValue)) {
                    mTextViewCurrentValue.setText(String.valueOf(mMinValue));
                    currentNumber = mMinValue;
                    enableDisableNegativeClick(false);
                    mAutoDecrement = false;
                } else {
                    mTextViewCurrentValue.setText(String.valueOf(currentNumber));
                }
                enableDisablePositiveClick(true);
                setUnitText(currentNumber, mCountryName);
                mNumberPicker.onClick();
            } else {
                TraceLog.log("onNegativeButtonClick", "invalid mIndex");
                mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_INVALID_INDEX_NEGETIVE_BUTTON);
            }
        }
        TraceLog.exitLog();
    }

    @Override
    public void setOnKeyListener(OnKeyListener l) {
        super.setOnKeyListener(l);
    }

    /**
     * @brief Method to decrement the current value when there is positive button click.
     */
    public void onPositivButtonClick() {
        TraceLog.entryLog();
        if (mStep != VehicleHmiConstants.STEP_VALUE) {
            String[] strValues = mTextViewCurrentValue.getText().toString().split(" ");
            int currentNumber = Integer.parseInt(strValues[0]);
            currentNumber = currentNumber + mStep;
            if (currentNumber <= mMaxValue) {
                mTextViewCurrentValue.setText(String.valueOf(currentNumber));
                mNumberPicker.onClick();
                if (currentNumber == mMaxValue) {
                    enableDisablePositiveClick(false);
                    enableDisableNegativeClick(true);
                } else {
                    enableDisablePositiveClick(true);
                    enableDisableNegativeClick(true);
                }
            } else {
                enableDisablePositiveClick(false);
                enableDisableNegativeClick(true);
                TraceLog.log("onPositivButtonClickk", "invalid mIndex");
                mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_INVALID_INDEX_NEGETIVE_BUTTON);
            }

        } else {
            String[] strValues = mTextViewCurrentValue.getText().toString().split(" ");
            int currentNumber = Integer.parseInt(strValues[0]);
            if (getIndexOfPossibleValues(mArrayOfNumPicker, currentNumber) + VehicleHmiConstants
                    .INCREMENT_VALUE
                    <= mArrayOfNumPicker.length - VehicleHmiConstants.INCREMENT_VALUE) {
                currentNumber = mArrayOfNumPicker[getIndexOfPossibleValues(mArrayOfNumPicker,
                        currentNumber)
                        + VehicleHmiConstants.INCREMENT_VALUE];
                if (getIndexOfPossibleValues(mArrayOfNumPicker, currentNumber)
                        >= getIndexOfPossibleValues(mArrayOfNumPicker,
                        mMaxValue)) {

                    mTextViewCurrentValue.setText(String.valueOf(mMaxValue));
                    currentNumber = mMaxValue;
                    enableDisablePositiveClick(false);
                    mAutoIncrement = false;
                } else {
                    mTextViewCurrentValue.setText(String.valueOf(currentNumber));
                }
                enableDisableNegativeClick(true);
                setUnitText(currentNumber, mCountryName);
                mNumberPicker.onClick();
            } else {
                TraceLog.log("onPositiveButtonClick", "invalid mIndex");
                mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_INVALID_INDEX_POSITIVE_BUTTON);
            }

        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to decrement the current value when there is negative button click.
     */
    public void positiveButtonLongClick() {
        TraceLog.entryLog();
        if (mStep != VehicleHmiConstants.STEP_VALUE) {
            String[] strValues = mTextViewCurrentValue.getText().toString().split(" ");
            int currentNumber = Integer.parseInt(strValues[0]);
            currentNumber = currentNumber + mStep;
            if (currentNumber <= mMaxValue) {
                mTextViewCurrentValue.setText(String.valueOf(currentNumber));
                if (currentNumber == mMaxValue) {
                    enableDisablePositiveClick(false);
                    enableDisableNegativeClick(true);
                } else {
                    enableDisablePositiveClick(true);
                    enableDisableNegativeClick(true);
                }
            } else {
                mRepeatUpdateHandler.removeCallbacksAndMessages(null);
                enableDisablePositiveClick(false);
                enableDisableNegativeClick(true);
                TraceLog.log("oPositiveButtonLongClickk", "invalid mIndex");
                mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_INVALID_INDEX_NEGETIVE_BUTTON);
            }

        } else {
            String[] strValues = mTextViewCurrentValue.getText().toString().split(" ");
            int currentNumber = Integer.parseInt(strValues[0]);
            if (getIndexOfPossibleValues(mArrayOfNumPicker, currentNumber) + VehicleHmiConstants
                    .INCREMENT_VALUE
                    <= mArrayOfNumPicker.length - VehicleHmiConstants.INCREMENT_VALUE) {
                currentNumber = mArrayOfNumPicker[getIndexOfPossibleValues(mArrayOfNumPicker,
                        currentNumber)
                        + VehicleHmiConstants.INCREMENT_VALUE];
                if (getIndexOfPossibleValues(mArrayOfNumPicker, currentNumber)
                        >= getIndexOfPossibleValues(mArrayOfNumPicker,
                        mMaxValue)) {

                    mTextViewCurrentValue.setText(String.valueOf(mMaxValue));
                    currentNumber = mMaxValue;
                    enableDisablePositiveClick(false);
                } else {
                    mTextViewCurrentValue.setText(String.valueOf(currentNumber));
                }
                enableDisableNegativeClick(true);
                setUnitText(currentNumber, mCountryName);
            } else {
                TraceLog.log("onPositiveButtonClick", "invalid mIndex");
                mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_INVALID_INDEX_POSITIVE_BUTTON);
            }

        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to decrement the current value when there is negative button click.
     */
    public void negativeButtonLongClick() {
        TraceLog.entryLog();
        if (mStep != VehicleHmiConstants.STEP_VALUE) {

            String[] strValues = mTextViewCurrentValue.getText().toString().split(" ");
            int currentNumber = Integer.parseInt(strValues[0]);
            currentNumber = currentNumber - mStep;
            if (currentNumber >= mMinValue) {
                mTextViewCurrentValue.setText(String.valueOf(currentNumber));
                if (currentNumber == mMinValue) {
                    enableDisableNegativeClick(false);
                    enableDisablePositiveClick(true);
                } else {
                    enableDisableNegativeClick(true);
                    enableDisablePositiveClick(true);
                }
            } else {
                mRepeatUpdateHandler.removeCallbacksAndMessages(null);
                enableDisableNegativeClick(false);
                enableDisablePositiveClick(true);
                TraceLog.log("oPositivButtonClickk", "invalid mIndex");
                mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_INVALID_INDEX_NEGETIVE_BUTTON);
            }

        } else {

            String[] strValues = mTextViewCurrentValue.getText().toString().split(" ");
            int currentNumber = Integer.parseInt(strValues[0]);
            if (getIndexOfPossibleValues(mArrayOfNumPicker, currentNumber)
                    - VehicleHmiConstants.DECREMENT_VALUE
                    >= VehicleHmiConstants.ZERO_INDEX) {
                currentNumber = mArrayOfNumPicker[getIndexOfPossibleValues(mArrayOfNumPicker,
                        currentNumber)
                        - VehicleHmiConstants.DECREMENT_VALUE];
                if (getIndexOfPossibleValues(mArrayOfNumPicker, currentNumber)
                        <= getIndexOfPossibleValues(mArrayOfNumPicker,
                        mMinValue)) {
                    mTextViewCurrentValue.setText(String.valueOf(mMinValue));
                    currentNumber = mMinValue;
                    enableDisableNegativeClick(false);
                } else {
                    mTextViewCurrentValue.setText(String.valueOf(currentNumber));
                }
                enableDisablePositiveClick(true);
                setUnitText(currentNumber, mCountryName);
            } else {
                TraceLog.log("onNegativeButtonClick", "invalid mIndex");
                mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_INVALID_INDEX_NEGETIVE_BUTTON);
            }

        }
        TraceLog.exitLog();
    }

    /**
     * @param longPressDelay : long press delay value
     * @brief Method to setup the long press delay for brightness and compass
     */
    public void setLongPressDelay(int longPressDelay) {

        mLongPressDelay = longPressDelay;
    }

    /**
     * @param context : context of the view.
     * @brief Method to setup the Number Picker.
     */
    private void setup(@NonNull Context context) {
        entryLog();

        LayoutInflater inflater = (LayoutInflater) context
                .getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        mAudioManager = (AudioManager) mContext.getSystemService(Context.AUDIO_SERVICE);
        if (mIsVolumeAdjust) {
            inflater.inflate(R.layout.volume_adjust_number_picker, this, true);
        } else {
            inflater.inflate(R.layout.view_number_picker, this, true);
        }
        mTextViewCurrentValue = findViewById(R.id.text_view_number_picker);
        mImageButtonNegative = findViewById(R.id.image_button_decrease);
        mImageButtonPositive = findViewById(R.id.image_button_increase);

        if (getScreenSize() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || getScreenSize() == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
            mConstraintLayoutDecrease = findViewById(R.id.constraint_layout_decrease);
            mConstraintIncrease = findViewById(R.id.constraint_layout_increase);
            mConstraintLayoutDecrease.setOnClickListener(this);
            mConstraintLayoutDecrease.setOnLongClickListener(this);
            mConstraintLayoutDecrease.setOnTouchListener(this);
            mConstraintIncrease.setOnClickListener(this);
            mConstraintIncrease.setOnLongClickListener(this);
            mConstraintIncrease.setOnTouchListener(this);

            mImageButtonPositive.setOnClickListener(this);
            mImageButtonNegative.setOnClickListener(this);
            mImageButtonPositive.setOnLongClickListener(this);
            mImageButtonNegative.setOnLongClickListener(this);
            mImageButtonNegative.setOnTouchListener(this);
            mImageButtonPositive.setOnTouchListener(this);

        }
        mImageButtonPositive.setOnClickListener(this);
        mImageButtonNegative.setOnClickListener(this);
        mImageButtonPositive.setOnLongClickListener(this);
        mImageButtonNegative.setOnLongClickListener(this);
        mImageButtonNegative.setOnTouchListener(this);
        mImageButtonPositive.setOnTouchListener(this);
        mRepeatUpdateHandler = new Handler();
        mAutoIncrement = false;
        mAutoDecrement = false;

        exitLog();
    }

    /**
     * @param view : views to be clicked.
     * @brief Method for On click Listener.
     */
    @Override
    public void onClick(View view) {
        entryLog();
        if (view.getId() == R.id.constraint_layout_decrease || view.getId() == R.id.image_button_decrease) {
            mImageButtonPositive.setBackground(mContext.getResources().getDrawable(
                    hmi.common.resources.R.drawable.list_item_bt_2_bg_disabled, null));
            mImageButtonNegative.setBackground(mContext.getResources().getDrawable(
                    hmi.common.resources.R.drawable.list_item_bt_2_bg, null));
            onNegativeButtonClick();
        } else {
            mImageButtonNegative.setBackground(mContext.getResources().getDrawable(
                    hmi.common.resources.R.drawable.list_item_bt_2_bg_disabled, null));
            mImageButtonPositive.setBackground(mContext.getResources().getDrawable(
                    hmi.common.resources.R.drawable.list_item_bt_2_bg, null));
            onPositivButtonClick();
        }
        exitLog();
    }

    /**
     * @param arrayOfNumPicker : Array of values for NumberPicker.
     * @brief Method to update trip list items.
     */
    public void setMinMax(int[] arrayOfNumPicker) {
        entryLog();
        this.mArrayOfNumPicker = new int[arrayOfNumPicker.length];
        mMinValue = arrayOfNumPicker[VehicleHmiConstants.ZERO_INDEX];
        mMaxValue = arrayOfNumPicker[arrayOfNumPicker.length - 1];
        mStep = arrayOfNumPicker[1] - arrayOfNumPicker[VehicleHmiConstants.ZERO_INDEX];
        this.mArrayOfNumPicker = arrayOfNumPicker.clone();
        if (mTextViewCurrentValue.getText() == null) {
            setNumberPickerCurrentValue(mMinValue);
        }

        exitLog();
    }

    /**
     * @param arrayOfNumPicker : Array of values for NumberPicker.
     * @brief Method to set min and max value for selector based on mIndex.
     */

    public void setMinMaxBasedOnIndex(int[] arrayOfNumPicker) {
        entryLog();
        this.mArrayOfNumPicker = new int[arrayOfNumPicker.length];
        mMinValue = arrayOfNumPicker[VehicleHmiConstants.ZERO_INDEX];
        mMaxValue = arrayOfNumPicker[arrayOfNumPicker.length - 1];
        mStep = 0;
        this.mArrayOfNumPicker = arrayOfNumPicker.clone();
        if (mTextViewCurrentValue.getText() == null) {
            setNumberPickerCurrentValue(mMinValue);
        }

        exitLog();
    }

    /**
     * @param arrayOfNumPickerUnit : Array of values for NumberPicker unit.
     * @brief Method to set value for NumberPicker unit.
     */
    public void setArrayOfNumPickerUnit(String[] arrayOfNumPickerUnit) {
        entryLog();
        this.mArrayOfNumPickerUnit = new String[arrayOfNumPickerUnit.length];
        this.mArrayOfNumPickerUnit = arrayOfNumPickerUnit.clone();
        exitLog();
    }

    /**
     * @param value : value to set in the mTextViewCurrentValue picker.
     * @brief Method to set value in the Number Picker current value.
     */
    public void setNumberPickerCurrentValue(int value) {
        entryLog();

        int currValue;
        if (!mLongPress) {

            if (mStep != 0) {

                if (value == mMinValue) {
                    currValue = value;
                    enableDisablePositiveClick(true);
                    enableDisableNegativeClick(false);
                } else if (value == mMaxValue) {
                    currValue = value;
                    enableDisablePositiveClick(false);
                    enableDisableNegativeClick(true);
                } else if (value < mMaxValue) {
                    currValue = value;
                    enableDisablePositiveClick(true);
                    enableDisableNegativeClick(true);
                } else {
                    currValue = mMaxValue;
                    enableDisablePositiveClick(false);
                    enableDisableNegativeClick(true);
                }

                mTextViewCurrentValue.setText(String.valueOf(currValue));
                setUnitText(currValue, mCountryName);


            } else {

                mIsDisabled = false;
                int index = getIndexOfPossibleValues(mArrayOfNumPicker, value);
                if (index == VehicleHmiConstants.ZERO_INDEX) {
                    mTextViewCurrentValue.setText(String.valueOf(value));
                    enableDisablePositiveClick(true);
                    enableDisableNegativeClick(false);
                } else if ((index + VehicleHmiConstants.FIRST_INDEX) == mArrayOfNumPicker.length) {
                    mTextViewCurrentValue.setText(String.valueOf(value));
                    enableDisablePositiveClick(false);
                    enableDisableNegativeClick(true);
                } else {
                    mTextViewCurrentValue.setText(String.valueOf(value));
                    enableDisablePositiveClick(true);
                    enableDisableNegativeClick(true);
                }
                setUnitText(value, mCountryName);
                TraceLog.log("value in setNumberPickerCurrentValue", String.valueOf(value));

                mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_NUMBER_PICKER_CURRENT_VALUE, value);
            }
        }
        exitLog();
    }

    /**
     * @param currentValue : current value to set in the mTextViewCurrentValue.
     * @param unitValue    : unit value to set in the mTextViewCurrentValue.
     * @brief Method to set value in the Number Picker unit.
     */
    public void setUnitValue(int currentValue, String unitValue) {
        entryLog();
        if (unitValue != null && !unitValue.isEmpty()) {
            mTextViewCurrentValue.setText(currentValue + " " + unitValue);
        }
        exitLog();
    }

    /**
     * @param countryName : parameter is used to hold country name..
     * @brief Method to set value of country name..
     */
    public void setSpeedLimitCountryName(String countryName) {
        entryLog();
        Log.e("setSpeedLimitCountryName", "KEYSENSE_MAXIMUM_VEHICLE_SPEED" + countryName);

        this.mCountryName = countryName;
        exitLog();
    }

    /**
     * @param view : View to be on clicked.
     * @brief Method to On Long click .
     */
    @Override
    public boolean onLongClick(final View view) {
        entryLog();
        if (R.id.constraint_layout_increase == view.getId()
                || R.id.image_button_increase == view.getId()) {
            TraceLog.log(VehicleHmiConstants.TAG, "Button increase selected");
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_INCREASE_SELECTED);
            mImageButtonPositive.setBackground(mContext.getResources().getDrawable(
                    hmi.common.resources.R.drawable.list_item_bt_2_bg, null));
            mAutoIncrement = true;
            mAutoDecrement = false;
            mRepeatUpdateHandler.post(new LongPressUpdater());
        } else if (R.id.constraint_layout_decrease == view.getId()
                || R.id.image_button_decrease == view.getId()) {
            TraceLog.log(VehicleHmiConstants.TAG, "Button decrease selected");
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_DECREASE_SELECTED);
            mImageButtonNegative.setBackground(mContext.getResources().getDrawable(
                    hmi.common.resources.R.drawable.list_item_bt_2_bg, null));
            mAutoDecrement = true;
            mAutoIncrement = false;
            mRepeatUpdateHandler.post(new LongPressUpdater());
        } else {
            TraceLog.log(VehicleHmiConstants.TAG, "Button decrease selected auto");

            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_AUTO_DECREASE_SELECTED);
        }
        mLongPress = true;

        exitLog();
        return false;
    }

    /**
     * @param view  : View for touch to be listened.
     * @param event : View for touch to be listened .
     * @return TouchEvent : false
     * @brief Method for On touch listener.
     */
    @Override
    public boolean onTouch(View view, MotionEvent event) {
        entryLog();
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "mLongPress : " + mLongPress
                + "mAutoIncrement : " + mAutoDecrement + "AutoDecrement : " + mAutoDecrement);
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_NUMBER_PICKER_ON_TOUCH_ACTION, event.getAction());

        if (view.getId() == R.id.constraint_layout_decrease || view.getId() == R.id.image_button_decrease) {
            if (! checkNegativeButtonClickable()) {
                mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
            }
        } else if (view.getId() == R.id.constraint_layout_increase || view.getId() == R.id.image_button_increase) {
            if (! checkPositiveButtonClickable()) {
                mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
            }
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Unknown view");
        }
        if (mAutoIncrement && (MotionEvent.ACTION_UP == event.getAction()
                || MotionEvent.ACTION_CANCEL == event.getAction()
                || MotionEvent.ACTION_MOVE == event.getAction()
                || MotionEvent.ACTION_OUTSIDE == event.getAction())) {
            mAutoIncrement = false;
            mLongPress = false;
            mRepeatUpdateHandler.removeCallbacks(null);
            mNumberPicker.onClick();
        } else if (mAutoDecrement && (MotionEvent.ACTION_UP == event.getAction()
                || MotionEvent.ACTION_CANCEL == event.getAction()
                || MotionEvent.ACTION_MOVE == event.getAction()
                || MotionEvent.ACTION_OUTSIDE == event.getAction())) {
            mLongPress = false;
            mAutoDecrement = false;
            mRepeatUpdateHandler.removeCallbacks(null);
            mNumberPicker.onClick();
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Unknown event");
        }
        mNumberPicker.onTouch(event);
        exitLog();
        return false;
    }

    /**
     * @return numberPicker : int  return the current value
     * @brief Get the numberPicker value.
     */
    public int getNumberPickerValue() {
        String[] strValues = mTextViewCurrentValue.getText().toString().split(" ");
        int currentNumber = Integer.parseInt(strValues[0]);
        return currentNumber;
    }

    /**
     * @brief LongPressUpdater class on Long press operation to Number Picker Class.
     */
    public class LongPressUpdater implements Runnable {
        @Override
        public void run() {
            entryLog();
            TraceLog.log(Log.INFO, "NumbePicker LongPressUpdater",
                    "mAutoIncrement : " + mAutoIncrement + "mAutoDecrement" + mAutoDecrement
                            + "mLongPress" + mLongPress);
            if (mAutoIncrement && mLongPress) {
                mImageButtonNegative.setBackground(mContext.getResources().getDrawable(
                        hmi.common.resources.R.drawable.list_item_bt_2_bg_disabled, null));
                positiveButtonLongClick();
                mRepeatUpdateHandler.postDelayed(new LongPressUpdater(),
                        mLongPressDelay);
            } else if (mAutoDecrement && mLongPress) {
                mImageButtonPositive.setBackground(mContext.getResources().getDrawable(
                        hmi.common.resources.R.drawable.list_item_bt_2_bg_disabled, null));
                negativeButtonLongClick();
                mRepeatUpdateHandler.postDelayed(new LongPressUpdater(),
                        mLongPressDelay);
            } else {
                mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_LONG_PRESS_UPDATE);
            }
            exitLog();
        }
    }

    /**
     * @param currentValue : current value on number picker.
     * @brief Method to set text in number picker unit textview.
     */
    public void setUnitText(int currentValue, String countryName) {
        entryLog();

        if (!countryName.equalsIgnoreCase(VehicleHmiConstants.DEFAULT_STRING_VALUE)) {
            if (countryName.equalsIgnoreCase(VehicleHmiConstants.COUNTRY_USA)) {
                setUnitValue(currentValue, "MPH");
            } else {
                setUnitValue(currentValue, "km/h");
            }
        } else if (mArrayOfNumPickerUnit != null && mArrayOfNumPicker != null
                && mArrayOfNumPickerUnit.length == mArrayOfNumPicker.length) {

            int index = getIndexOfPossibleValues(mArrayOfNumPicker,
                    currentValue);

            if (index != VehicleHmiConstants.SETTING_VALUES_ARRAY_INDEX) {
                String unitText = mArrayOfNumPickerUnit[index];
                TraceLog.log(Log.INFO, "NumbePicker", "unitText string : " + unitText);
                setUnitValue(currentValue, Util.getStringResource(mContext, unitText));
            } else {
                TraceLog.log(Log.INFO, "NumbePicker", "setUnitText index value : " + index);

            }
        } else {
            if (currentValue != getNumberPickerValue()) {
                mTextViewCurrentValue.setText(String.valueOf(currentValue));
            } else {
                TraceLog.log(Log.INFO, "NumbePicker", "same value" + currentValue);
            }
        }
        exitLog();
    }

    /**
     * @param tonePlayStatus : status of tone play.
     * @brief Method to enable / disable tone play on positive and negative button click.
     */
    public void handleTonePlay(boolean tonePlayStatus) {
        entryLog();
        if (getScreenSize() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || getScreenSize() == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
            mConstraintLayoutDecrease.setSoundEffectsEnabled(tonePlayStatus);
            mConstraintIncrease.setSoundEffectsEnabled(tonePlayStatus);
        } else {
            mImageButtonPositive.setSoundEffectsEnabled(tonePlayStatus);
            mImageButtonNegative.setSoundEffectsEnabled(tonePlayStatus);
        }
        exitLog();
    }

    /**
     * @return boolean : positive button clickable status.
     * @brief Method to check Positive button can be clickable or not.
     */
    public boolean checkPositiveButtonClickable() {
        entryLog();
        exitLog();
        return getScreenSize() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || getScreenSize() == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                ? mConstraintIncrease.isClickable() : mImageButtonPositive.isClickable();
    }

    /**
     * @return boolean : negative button clickable status.
     * @brief Method to check Negative button can be clickable or not.
     */
    public boolean checkNegativeButtonClickable() {
        entryLog();
        exitLog();
        return getScreenSize() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || getScreenSize() == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                ? mConstraintLayoutDecrease.isClickable() : mImageButtonNegative.isClickable();
    }

    /**
     * @param enableClick : boolean to check and  enable/disable the button.
     * @brief Method to enable/disable and handle the click of Positive button.
     */
    private void enableDisablePositiveClick(boolean enableClick) {
        entryLog();
        if (!mIsDisabled) {
            if (enableClick) {
                mImageButtonPositive.setImageDrawable(Util.getImageFromResourceManager(mContext,
                        getScreenSize() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                                || getScreenSize() == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                                ? UiResourceConstant.IC_PLUS_40 : UiResourceConstant.IC_PLUS));
                mImageButtonNegative.clearColorFilter();
                mImageButtonPositive.setClickable(true);
                mImageButtonPositive.setLongClickable(true);
                if (getScreenSize() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                        || getScreenSize() == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                    mConstraintIncrease.setClickable(true);
                    mConstraintIncrease.setLongClickable(true);
                }
            } else {
                mImageButtonPositive.setImageDrawable(Util.getImageFromResourceManager(mContext,
                        getScreenSize() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                                || getScreenSize() == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                                ? UiResourceConstant.IC_PLUS_40_DISABLED : UiResourceConstant.IC_PLUS_DISABLED));
                mImageButtonPositive.setBackground(mContext.getResources().getDrawable(
                        hmi.common.resources.R.drawable.list_item_bt_2_bg_disabled, null));
                mImageButtonNegative.clearColorFilter();
                mImageButtonPositive.setClickable(false);
                mImageButtonPositive.setLongClickable(false);
                if (getScreenSize() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                        || getScreenSize() == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                    mConstraintIncrease.setClickable(false);
                    mConstraintIncrease.setLongClickable(false);
                }

            }
        }
        exitLog();
    }

    /**
     * @param enableClick : boolean to check and enable/disable the button.
     * @brief Method to enable/disable and handle the click of Negative button.
     */
    private void enableDisableNegativeClick(boolean enableClick) {
        entryLog();
        if (!mIsDisabled) {
            if (enableClick) {
                mImageButtonNegative.setImageDrawable(Util.getImageFromResourceManager(mContext,
                        getScreenSize() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                                || getScreenSize() == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                                ? UiResourceConstant.IC_MINUS_40 : UiResourceConstant.IC_MINUS));
                mImageButtonPositive.clearColorFilter();
                mImageButtonNegative.setClickable(true);
                mImageButtonNegative.setLongClickable(true);
                if (getScreenSize() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                        || getScreenSize() == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                    mConstraintLayoutDecrease.setClickable(true);
                    mConstraintLayoutDecrease.setLongClickable(true);
                }
            } else {
                mImageButtonNegative.setImageDrawable(Util.getImageFromResourceManager(mContext,
                        getScreenSize() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                                || getScreenSize() == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                                ? UiResourceConstant.IC_MINUS_40_DISABLED : UiResourceConstant.IC_MINUS_DISABLED));
                mImageButtonNegative.setBackground(mContext.getResources().getDrawable(
                        hmi.common.resources.R.drawable.list_item_bt_2_bg_disabled, null));
                mImageButtonPositive.clearColorFilter();
                mImageButtonNegative.setClickable(false);
                mImageButtonNegative.setLongClickable(false);
                if (getScreenSize() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                        || getScreenSize() == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                    mConstraintLayoutDecrease.setClickable(false);
                    mConstraintLayoutDecrease.setLongClickable(false);
                }

            }
        }
        exitLog();
    }

    /**
     * @brief Method to disable button click.
     */
    public void disableNumberPicker() {
        entryLog();
        mIsDisabled = true;
        mImageButtonPositive.setImageDrawable(Util.getImageFromResourceManager(mContext,
                getScreenSize() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                        || getScreenSize() == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                        ? UiResourceConstant.IC_PLUS_40_DISABLED : UiResourceConstant.IC_PLUS_DISABLED));
        mImageButtonPositive.setBackground(mContext.getResources().getDrawable(
                hmi.common.resources.R.drawable.list_item_bt_2_bg_disabled, null));
        mImageButtonNegative.setImageDrawable(Util.getImageFromResourceManager(mContext,
                getScreenSize() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                        || getScreenSize() == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                        ? UiResourceConstant.IC_MINUS_40_DISABLED
                        : UiResourceConstant.IC_MINUS_DISABLED));
        mImageButtonNegative.setBackground(mContext.getResources().getDrawable(
                hmi.common.resources.R.drawable.list_item_bt_2_bg_disabled, null));
        mTextViewCurrentValue.setEnabled(false);
        exitLog();
    }

    /**
     * @brief Method to enable button click.
     */
    public void enableNumberPicker() {
        entryLog();
        mIsDisabled = false;
        mImageButtonPositive.setImageDrawable(Util.getImageFromResourceManager(mContext,
                getScreenSize() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                        || getScreenSize() == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                        ? UiResourceConstant.IC_PLUS_40 : UiResourceConstant.IC_PLUS));
        mImageButtonNegative.setImageDrawable(Util.getImageFromResourceManager(mContext,
                getScreenSize() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                        || getScreenSize() == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                        ? UiResourceConstant.IC_MINUS_40 : UiResourceConstant.IC_MINUS));
        String strValue = mTextViewCurrentValue.getText().toString();
        strValue = strValue.replaceAll("\\D", "");
        int value = Integer.parseInt(strValue);
        mTextViewCurrentValue.setEnabled(true);

        TraceLog.log(Log.WARN, "NumbePicker", "enableNumberPicker value " + value
                + " mMinValue :" + mMinValue + " mMaxValue : " + mMaxValue);
        if (mStep != 0) {
            if (value == mMinValue) {
                enableDisablePositiveClick(true);
                enableDisableNegativeClick(false);
            } else if (value == mMaxValue) {
                enableDisablePositiveClick(false);
                enableDisableNegativeClick(true);
            } else if (value < mMaxValue) {
                enableDisablePositiveClick(true);
                enableDisableNegativeClick(true);
            } else {
                enableDisablePositiveClick(false);
                enableDisableNegativeClick(true);
            }
        } else {
            int index = getIndexOfPossibleValues(mArrayOfNumPicker, value);
            if (index == VehicleHmiConstants.ZERO_INDEX) {
                enableDisablePositiveClick(true);
                enableDisableNegativeClick(false);
            } else if ((index + VehicleHmiConstants.FIRST_INDEX) == mArrayOfNumPicker.length) {
                enableDisablePositiveClick(false);
                enableDisableNegativeClick(true);
            } else {
                enableDisablePositiveClick(true);
                enableDisableNegativeClick(true);
            }
        }
        exitLog();
    }

    /**
     * @brief Method to get the screen resolution
     */
    public int getScreenSize() {
        return VehicleTripPropertyPool.getInstance()
                .getObservable(VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE).getData();
    }
}
