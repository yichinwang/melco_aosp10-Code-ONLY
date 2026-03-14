/**
 * @file VolumeNumberPicker.java
 * @brief VolumeNumberPicker class provides increment and decrement button for a value.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 * ALL RIGHTS RESERVED
 * @author Sandra Skaria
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
 * @brief VolumeNumberPicker class provides increment and decrement button for a value.
 */
public class VolumeNumberPicker extends RelativeLayout implements View.OnClickListener, View.OnTouchListener,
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
     * Member variable to store object of AudioManager.
     */
    private AudioManager mAudioManager;

    /**
     * @brief Constructor class
     * @param context : Pass the VolumeNumberPicker a context from calling Class.
     */
    public VolumeNumberPicker(Context context) {

        super(context);
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
        this.mContext = context;
        setup(context);
    }

    /**
     * @brief Constructor class
     * @param context : Pass the VolumeNumberPicker a context from calling Class.
     * @param attrs   : Pass the VolumeNumberPicker a Attributes from calling Class.
     */
    public VolumeNumberPicker(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
        this.mContext = context;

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
     * @brief Constructor class
     * @param context      : Pass the VolumeNumberPicker a context from calling Class.
     * @param attrs        : Pass the VolumeNumberPicker a Attributes from calling Class.
     * @param defStyleAttr : Pass the VolumeNumberPicker a defined Style attribute.
     */
    public VolumeNumberPicker(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
        this.mContext = context;
        setup(context);
    }

    /**
     * @brief To listen to the Interface INumberPicker
     * @param numberPicker : Instance of INumberPicker
     */
    public void addPresenterListener(INumberPicker numberPicker) {
        mNumberPicker = numberPicker;
    }

    /**
     * @brief Method to get the mIndex of the array
     * @param settingPossibleValues : Possible value of setting list
     * @param settingValue          : setting value
     * @return int                  : mIndex of the number picker list
     */
    private int getIndexOfPossibleValues(int[] settingPossibleValues, int settingValue) {
        entryLog();
        int index = VehicleHmiConstants.SETTING_VALUES_ARRAY_INDEX;
        TraceLog.log(Log.INFO, "VolumeNumberPicker", "settingPossibleValues size : "
                + settingPossibleValues.length + " settingValue : " + settingValue);
        if (settingPossibleValues.length != 0) {
            for (int i = VehicleHmiConstants.ZERO_INDEX; i < settingPossibleValues.length; i++) {
                if (settingPossibleValues[i] == settingValue) {
                    index = i;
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
        entryLog();
        int currentNumber;
        handleTonePlay(false);
        if (mStep != VehicleHmiConstants.STEP_VALUE) {
            String[] strValues = mTextViewCurrentValue.getText().toString().split(" ");
            currentNumber = Integer.parseInt(strValues[0]);
            currentNumber = currentNumber - mStep;
            TraceLog.log(Log.INFO, "VolumeAdjustment", "Picker NegtivClick currentNumber"
                    + currentNumber + ",minVal: " + mMinValue);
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
                playConfirmationTone(AudioManager.FX_KEY_CLICK);
            } else {
                currentNumber = mMinValue;
                enableDisableNegativeClick(false);
                enableDisablePositiveClick(true);
                playConfirmationTone(AudioManager.FX_KEYPRESS_INVALID);
                mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_INVALID_INDEX_NEGETIVE_BUTTON);
            }
        } else {
            String[] strValues = mTextViewCurrentValue.getText().toString().split(" ");
            currentNumber = Integer.parseInt(strValues[0]);
            TraceLog.log(Log.INFO, "VolumeAdjustment",
                    "Picker NegtivClick else, INVALID tone b4 currentNumber: " + currentNumber);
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
                TraceLog.log(Log.INFO, "VolumeAdjustment",
                        "Picker NegtivClick else, INVALID tone aftr currentNumber: " + currentNumber);
                playConfirmationTone(AudioManager.FX_KEYPRESS_INVALID);
                mNumberPicker.onClick();
            } else {
                mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_INVALID_INDEX_NEGETIVE_BUTTON);
            }

        }
        setUnitText(currentNumber);

        exitLog();
    }

    @Override
    public void setOnKeyListener(OnKeyListener l) {
        super.setOnKeyListener(l);
    }

    /**
     * @brief Method to decrement the current value when there is positive button click.
     */
    public void onPositivButtonClick() {
        int currentNumber;
        handleTonePlay(false);
        if (mStep != VehicleHmiConstants.STEP_VALUE) {
            String[] strValues = mTextViewCurrentValue.getText().toString().split(" ");
            currentNumber = Integer.parseInt(strValues[0]);
            currentNumber = currentNumber + mStep;
            TraceLog.log(Log.INFO, "VolumeAdjustment", "Picker PostivClick currentNumber"
                    + currentNumber + ",maxVal: " + mMaxValue);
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
                playConfirmationTone(AudioManager.FX_KEY_CLICK);
            } else {
                currentNumber = mMaxValue;
                enableDisablePositiveClick(false);
                enableDisableNegativeClick(true);
                playConfirmationTone(AudioManager.FX_KEYPRESS_INVALID);
                mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_INVALID_INDEX_NEGETIVE_BUTTON);
            }

        } else {
            String[] strValues = mTextViewCurrentValue.getText().toString().split(" ");
            currentNumber = Integer.parseInt(strValues[0]);
            TraceLog.log(Log.INFO, "VolumeAdjustment",
                    "Picker PostivClick else, INVALID tone b4 currentNumber: " + currentNumber);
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
                    enableDisableNegativeClick(false);
                } else {
                    mTextViewCurrentValue.setText(String.valueOf(currentNumber));
                }
                enableDisableNegativeClick(true);
                TraceLog.log(Log.INFO, "VolumeAdjustment",
                        "Picker PostivClick else, INVALID tone aftr currentNumber: " + currentNumber);
                playConfirmationTone(AudioManager.FX_KEYPRESS_INVALID);
                mNumberPicker.onClick();
            } else {
                mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_INVALID_INDEX_POSITIVE_BUTTON);
            }

        }
        setUnitText(currentNumber);
    }

    /**
     * @brief Method to decrement the current value when there is negative button click.
     */
    public void onPositiveButtonLongClick() {
        handleTonePlay(false);
        if (mStep != VehicleHmiConstants.STEP_VALUE) {
            String[] strValues = mTextViewCurrentValue.getText().toString().split(" ");
            int currentNumber = Integer.parseInt(strValues[0]);
            currentNumber = currentNumber + mStep;
            TraceLog.log(Log.INFO, "VolumeAdjustment", "Picker PostivLongClick currentNumber"
                    + currentNumber + ",maxVal: " + mMaxValue);
            if (currentNumber <= mMaxValue) {
                setUnitText(currentNumber);
                if (currentNumber == mMaxValue) {
                    enableDisablePositiveClick(false);
                    enableDisableNegativeClick(true);
                    playConfirmationTone(AudioManager.FX_KEYPRESS_INVALID);
                } else {
                    enableDisablePositiveClick(true);
                    enableDisableNegativeClick(true);
                    playConfirmationTone(AudioManager.FX_KEY_CLICK);
                }
            } else {
                mRepeatUpdateHandler.removeCallbacksAndMessages(null);
                enableDisablePositiveClick(false);
                enableDisableNegativeClick(true);
                playConfirmationTone(AudioManager.FX_KEYPRESS_INVALID);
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
                    enableDisableNegativeClick(false);
                } else {
                    mTextViewCurrentValue.setText(String.valueOf(currentNumber));
                }
                enableDisableNegativeClick(true);
                setUnitText(currentNumber);
                playConfirmationTone(AudioManager.FX_KEYPRESS_INVALID);
            } else {
                mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_INVALID_INDEX_POSITIVE_BUTTON);
            }

        }
    }

    /**
     * @brief Method to decrement the current value when there is negative button click.
     */
    public void onNegativeButtonLongClick() {
        handleTonePlay(false);
        if (mStep != VehicleHmiConstants.STEP_VALUE) {

            String[] strValues = mTextViewCurrentValue.getText().toString().split(" ");
            int currentNumber = Integer.parseInt(strValues[0]);
            currentNumber = currentNumber - mStep;
            TraceLog.log(Log.INFO, "VolumeAdjustment", "Picker NegtivLongClick currentNumber"
                    + currentNumber + ",minVal: " + mMinValue);
            if (currentNumber >= mMinValue) {
                setUnitText(currentNumber);
                if (currentNumber == mMinValue) {
                    enableDisableNegativeClick(true);
                    enableDisablePositiveClick(true);
                } else {
                    enableDisableNegativeClick(true);
                    enableDisablePositiveClick(true);
                }
                playConfirmationTone(AudioManager.FX_KEY_CLICK);
            } else {
                mRepeatUpdateHandler.removeCallbacksAndMessages(null);
                enableDisableNegativeClick(false);
                enableDisablePositiveClick(true);
                playConfirmationTone(AudioManager.FX_KEYPRESS_INVALID);
                TraceLog.log("oPositivButtonClickk", "invalid mIndex");
                mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_INVALID_INDEX_NEGETIVE_BUTTON);
            }

        }  else {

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
                setUnitText(currentNumber);
                playConfirmationTone(AudioManager.FX_KEYPRESS_INVALID);
            } else {
                TraceLog.log("onNegativeButtonClick", "invalid mIndex");
                mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_INVALID_INDEX_NEGETIVE_BUTTON);
            }

        }

    }

    /**
     * @brief Method to setup the Number Picker.
     * @param context : Context of the view.
     */
    private void setup(@NonNull Context context) {
        entryLog();
        if (mAudioManager == null) {
            mAudioManager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
        }
        LayoutInflater inflater = (LayoutInflater) context
                .getSystemService(Context.LAYOUT_INFLATER_SERVICE);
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
     * @brief Method for On click Listener.
     * @param view : View to be clicked.
     */
    @Override
    public void onClick(View view) {
        entryLog();
        if (view.getId() == R.id.constraint_layout_decrease || view.getId() == R.id.image_button_decrease) {
            mImageButtonPositive.setBackground(mContext.getResources().getDrawable(
                    hmi.common.resources.R.drawable.list_item_bt_1_bg_disabled, null));
            mImageButtonNegative.setBackground(mContext.getResources().getDrawable(
                    hmi.common.resources.R.drawable.list_item_bt_1_bg, null));
            onNegativeButtonClick();
        } else {
            mImageButtonNegative.setBackground(mContext.getResources().getDrawable(
                    hmi.common.resources.R.drawable.list_item_bt_1_bg_disabled, null));
            mImageButtonPositive.setBackground(mContext.getResources().getDrawable(
                    hmi.common.resources.R.drawable.list_item_bt_1_bg, null));
            onPositivButtonClick();
        }
        exitLog();
    }

    /**
     * @brief Method to update trip list items.
     * @param arrayOfNumPicker : Array of values for VolumeNumberPicker.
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
     * @brief Method to set min and max value for selector based on mIndex.
     * @param arrayOfNumPicker : Array of values for VolumeNumberPicker.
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
     * @brief Method to set value for NumberPicker unit.
     * @param arrayOfNumPickerUnit : Array of values for VolumeNumberPicker unit.
     */
    public void setArrayOfNumPickerUnit(String[] arrayOfNumPickerUnit) {
        entryLog();
        this.mArrayOfNumPickerUnit = new String[arrayOfNumPickerUnit.length];
        this.mArrayOfNumPickerUnit = arrayOfNumPickerUnit.clone();
        exitLog();
    }

    /**
     * @brief Method to set value in the Volume Number Picker current value.
     * @param value : Value to set in the mTextViewCurrentValue picker.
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
                setUnitText(currValue);
            } else {
                currValue = value;
                mIsDisabled = false;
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
                setUnitText(currValue);
                TraceLog.log("value in setNumberPickerCurrentValue", String.valueOf(value));

                mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_NUMBER_PICKER_CURRENT_VALUE, value);
            }
        }
        exitLog();
    }

    /**
     * @brief Method to set value in the Number Picker unit.
     * @param currentValue : Current value to set in the mTextViewCurrentValue.
     * @param unitValue    : Unit value to set in the mTextViewCurrentValue.
     */
    public void setUnitValue(int currentValue, String unitValue) {
        entryLog();
        if (unitValue != null && !unitValue.isEmpty()) {
            TraceLog.log(Log.INFO, "NumbePicker", "setUnitValue  currentValue: "
                    + currentValue + " unitValue : " + unitValue);
            mTextViewCurrentValue.setText(currentValue + " " + unitValue);
        } else {
            TraceLog.log(Log.INFO, "setUnitValue", "unitValue "
                    + unitValue + " currentValue " + currentValue);
        }
        exitLog();
    }


    /**
     * @brief Method to On Long click .
     * @param view : View to be on long clicked.
     */
    @Override
    public boolean onLongClick(final View view) {
        entryLog();
        if (R.id.constraint_layout_increase == view.getId()
                || R.id.image_button_increase == view.getId()) {
            TraceLog.log(VehicleHmiConstants.TAG, "Button increase selected");
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_INCREASE_SELECTED);
            mImageButtonPositive.setBackground(mContext.getResources().getDrawable(
                    hmi.common.resources.R.drawable.list_item_bt_1_bg, null));
            mAutoIncrement = true;
            mAutoDecrement = false;
            mRepeatUpdateHandler.post(new LongPressUpdater());
        } else if (R.id.constraint_layout_decrease == view.getId()
                || R.id.image_button_decrease == view.getId()) {
            TraceLog.log(VehicleHmiConstants.TAG, "Button decrease selected");
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_DECREASE_SELECTED);
            mImageButtonNegative.setBackground(mContext.getResources().getDrawable(
                    hmi.common.resources.R.drawable.list_item_bt_1_bg, null));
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
     * @brief Method for On touch listener.
     * @param view        : View for touch to be listened.
     * @param event       : View for touch to be listened .
     * @return TouchEvent : false
     */
    @Override
    public boolean onTouch(View view, MotionEvent event) {
        entryLog();
        if (view != null) {
            view.setSoundEffectsEnabled(false);
        }
        if (mAutoIncrement && (MotionEvent.ACTION_UP == event.getAction()
                || MotionEvent.ACTION_CANCEL == event.getAction())) {
            mAutoIncrement = false;
            mLongPress = false;
            mRepeatUpdateHandler.removeCallbacks(null);
            mNumberPicker.onClick();
        } else if (mAutoDecrement && (MotionEvent.ACTION_UP == event.getAction()
                || MotionEvent.ACTION_CANCEL == event.getAction())) {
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
     * @brief Get the numberPicker value.
     * @return numberPicker : Return the current value of type int.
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
            if (mAutoIncrement && mLongPress) {
                mImageButtonNegative.setBackground(mContext.getResources().getDrawable(
                        hmi.common.resources.R.drawable.list_item_bt_1_bg_disabled, null));
                onPositiveButtonLongClick();
                mRepeatUpdateHandler.postDelayed(new LongPressUpdater(),
                        VehicleHmiConstants.LONG_PRESS_DELAY);
            } else if (mAutoDecrement && mLongPress) {
                mImageButtonPositive.setBackground(mContext.getResources().getDrawable(
                        hmi.common.resources.R.drawable.list_item_bt_1_bg_disabled, null));
                onNegativeButtonLongClick();
                mRepeatUpdateHandler.postDelayed(new LongPressUpdater(),
                        VehicleHmiConstants.LONG_PRESS_DELAY);
            } else {
                mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_LONG_PRESS_UPDATE);
            }
            exitLog();
        }
    }

    /**
     * @brief Method to set text in number picker unit textview.
     * @param currentValue : Current value on number picker.
     */
    public void setUnitText(int currentValue) {
        entryLog();

        if (mArrayOfNumPickerUnit != null && mArrayOfNumPicker != null
                && mArrayOfNumPickerUnit.length == mArrayOfNumPicker.length) {

            int index = getIndexOfPossibleValues(mArrayOfNumPicker,
                    currentValue);
            if (index != VehicleHmiConstants.SETTING_VALUES_ARRAY_INDEX) {
                String unitText = mArrayOfNumPickerUnit[index];
                TraceLog.log(Log.INFO, "VolumeNumberPicker", "unitText string : " + unitText);
                setUnitValue(currentValue, Util.getStringResource(mContext, unitText));
            } else {
                TraceLog.log(Log.INFO, "VolumeNumberPicker", "setUnitText index value : " + index);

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
     * @brief Method to enable / disable tone play on positive and negative button click.
     * @param tonePlayStatus : Status of tone play.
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
     * @brief Method to check Positive button can be clickable or not.
     * @return boolean : Positive button clickable status.
     */
    public boolean checkPositiveButtonClickable() {
        entryLog();
        exitLog();
        return getScreenSize() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || getScreenSize() == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                ? mConstraintIncrease.isClickable() : mImageButtonPositive.isClickable();
    }

    /**
     * @brief Method to check Negative button can be clickable or not.
     * @return boolean : Negative button clickable status.
     */
    public boolean checkNegativeButtonClickable() {
        entryLog();
        exitLog();
        return getScreenSize() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || getScreenSize() == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                ? mConstraintLayoutDecrease.isClickable() : mImageButtonNegative.isClickable();
    }

    /**
     * @brief Method to enable/disable and handle the click of Positive button.
     * @param enableClick : Boolean flag to enable/disable the button.
     */
    private void enableDisablePositiveClick(boolean enableClick) {
        entryLog();
        if (! mIsDisabled) {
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
                        hmi.common.resources.R.drawable.list_item_bt_1_bg_disabled, null));
                mImageButtonNegative.clearColorFilter();
            }
        } else {
            // Button disabled
            playConfirmationTone(AudioManager.FX_KEYPRESS_INVALID);
        }
        exitLog();
    }

    /**
     * @brief Method to enable/disable and handle the click of Negative button.
     * @param enableClick : Boolean flag to enable/disable the button.
     */
    private void enableDisableNegativeClick(boolean enableClick) {
        entryLog();
        if (! mIsDisabled) {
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
                        hmi.common.resources.R.drawable.list_item_bt_1_bg_disabled, null));
                mImageButtonPositive.clearColorFilter();
            }
        } else {
            // Button disabled
            playConfirmationTone(AudioManager.FX_KEYPRESS_INVALID);
        }
        exitLog();
    }

    /**
     * @brief This method is called to play button press tone based on the tone type.
     * @param  toneType : Type of tone to be played.
     */
    public void playConfirmationTone(int toneType) {
        TraceLog.entryLog();
        if (mAudioManager != null) {
            mAudioManager.playSoundEffect(toneType);
        }
        TraceLog.exitLog();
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
                hmi.common.resources.R.drawable.list_item_bt_1_bg_disabled, null));
        mImageButtonNegative.setImageDrawable(Util.getImageFromResourceManager(mContext,
                getScreenSize() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                        || getScreenSize() == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                        ? UiResourceConstant.IC_MINUS_40_DISABLED
                        : UiResourceConstant.IC_MINUS_DISABLED));
        mImageButtonNegative.setBackground(mContext.getResources().getDrawable(
                hmi.common.resources.R.drawable.list_item_bt_1_bg_disabled, null));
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

        int value = getNumberPickerValue();
        TraceLog.log(Log.INFO, "VolumeNumberPicker", "enableNumberPicker value " + value
                + " mMinValue :" + mMinValue + " mMaxValue : " + mMaxValue);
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