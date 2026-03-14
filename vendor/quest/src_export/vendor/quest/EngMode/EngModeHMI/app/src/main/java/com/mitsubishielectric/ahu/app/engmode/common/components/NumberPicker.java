/**
 * @file      NumberPicker.java
 * @brief     NumberPicker class provides increment and decrement button for a value.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *            ALL RIGHTS RESERVED
 * @author    Elakiya R
 */

package com.mitsubishielectric.ahu.app.engmode.common.components;

import static com.mitsubishielectric.ahu.app.engmode.common.constants.CameraConstants.CAMERAINFO_BRIGHTNESS_MIN_VALUE;
import static com.mitsubishielectric.ahu.app.engmode.common.constants.CameraConstants.CAMERAINFO_COMMON_MAX_VALUE;
import static com.mitsubishielectric.ahu.app.engmode.common.constants.CameraConstants.CAMERAINFO_COMMON_MIN_VALUE;
import static com.mitsubishielectric.ahu.app.engmode.common.constants.CameraConstants.CAMERAINFO_HUE_MAX_VALUE;
import static com.mitsubishielectric.ahu.app.engmode.common.constants.CameraConstants.CAMERAINFO_HUE_MIN_VALUE;
import static com.mitsubishielectric.ahu.app.engmode.common.constants.CameraConstants.IC_DECREMENT;
import static com.mitsubishielectric.ahu.app.engmode.common.constants.CameraConstants.IC_GREYOUT_DECREMENT;
import static com.mitsubishielectric.ahu.app.engmode.common.constants.CameraConstants.IC_GREYOUT_INCREMENT;
import static com.mitsubishielectric.ahu.app.engmode.common.constants.CameraConstants.IC_INCREMENT;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.log;

import android.content.Context;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.os.Handler;
import android.util.AttributeSet;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.mitsubishielectric.ahu.app.engmode.R;
import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeHmiConstants;
import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeLogIds;
import com.mitsubishielectric.ahu.app.engmode.domain.model.PositionOnScreen;
import com.mitsubishielectric.ahu.app.engmode.presentation.view.CameraRvcFragment;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief NumberPicker class provides increment and decrement button for a value.
 */
public class NumberPicker extends RelativeLayout implements View.OnLongClickListener,
        View.OnClickListener, View.OnTouchListener {

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Instance of TextView for current value.
     */
    private TextView mTextViewCurrentValue;
    /**
     * Instance of Imagebutton for negative button.
     */
    private ImageButton mImageButtonNegative;
    /**
     * Instance of Imagebutton for positive button.
     */
    private ImageButton mImageButtonPositive;

    /**
     * Variable for Settings Minimum value.
     */
    private double mMinSaturationValue = -1.0;
    /**
     * Variable for Settings Maximum value.
     */
    private double mMaxSaturationValue = 1.0;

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
     * Variable for long press is clicked
     */
    private boolean mLongPress;

    /**
     * Instance of context
     */
    private Context mContext;

    /**
     * Instance of Number Picker.
     */
    private INumberPicker mNumberPicker = null;

    /**
     * @brief Constructor class
     * @param context : Pass the NumberPicker a context from calling Class.
     */
    public NumberPicker(Context context) {
        super(context);
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.ENG_MODE_HMI_FUNCTION_ID);
        this.mContext = context;
    }


    /**
     * @brief Constructor class
     * @param context : Pass the NumberPicker a context from calling Class.
     * @param attrs :   Pass the NumberPicker a Attributes from calling Class.
     */
    public NumberPicker(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.ENG_MODE_HMI_FUNCTION_ID);
        this.mContext = context;
    }

    /**
     * @brief Constructor class
     * @param context : Pass the NumberPicker a context from calling Class.
     * @param attrs : Pass the NumberPicker a Attributes from calling Class.
     * @param defStyleAttr : Pass the NumberPicker a defined Style attribute.
     */
    public NumberPicker(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.ENG_MODE_HMI_FUNCTION_ID);
        this.mContext = context;
    }


    /**
     * @brief To listen to the Interface INumberPicker
     * @param numberPicker : Instance of INumberPicker
     */
    public void addPresenterListener(INumberPicker numberPicker) {
        mNumberPicker = numberPicker;
    }

    /**
     * @brief Method to increment the current value when there is positive button click
     */
    public int onPositiveButtonClick() {
        TraceLog.entryLog();
        int result = 0;
        mLoggerInstance.info(EngModeLogIds.NUMBERPICKER_ONCLICK_BUTTON_INCREMENT_CLICKED);
        log(EngModeHmiConstants.TAG, "On Click Button increase selected");
        if (mTextViewCurrentValue.getText().toString().contains(".")) {
            double currentNumber = Double.parseDouble(mTextViewCurrentValue.getText().toString());
            currentNumber = currentNumber + EngModeHmiConstants.UPDATE_NUMBERPICKER_VALUE_FLOAT;
            if (currentNumber >= mMaxSaturationValue) {
                enableDisablePositiveClick(false);
                mImageButtonPositive.setColorFilter(new PorterDuffColorFilter(ContextCompat
                        .getColor(mContext, R.color
                                .btnDisabled), PorterDuff.Mode.SRC_IN));
                mTextViewCurrentValue.setText(String.valueOf(mMaxSaturationValue));
                onLongClickStepChange();
            } else {
                mTextViewCurrentValue.setText(String.valueOf(currentNumber));
                onLongClickStepChange();
            }
            enableDisableNegativeClick(true);
        } else {
            int currentNumber = Integer.parseInt(mTextViewCurrentValue.getText().toString());
            currentNumber = currentNumber + EngModeHmiConstants.UPDATE_NUMBERPICKER_VALUE_INT;

            switch (mImageButtonPositive.getId()) {
                case R.id.brightness_increase:
                case R.id.contrast_increase:
                    result = updateNumberPickerIncrease(currentNumber, CAMERAINFO_COMMON_MAX_VALUE);
                    break;
                case R.id.positionx_increase:
                    result = updateNumberPickerIncrease(currentNumber, CameraUtils.getInstance().getStartPositionX());
                    break;
                case R.id.positiony_increase:
                    result = updateNumberPickerIncrease(currentNumber, CameraUtils.getInstance().getStartPositionY());
                    break;
                case R.id.pixeltop_increase:
                    result = updateNumberPickerIncrease(currentNumber, CameraUtils.getInstance()
                            .getPixelTopBottomMaxValue());
                    break;
                case R.id.pixeldown_increase:
                    result = updateNumberPickerIncrease(currentNumber, CameraUtils.getInstance()
                            .getPixelTopBottomMaxValue());
                    break;
                case R.id.pixelleft_increase:
                    result = updateNumberPickerIncrease(currentNumber, CameraUtils.getInstance()
                            .getPixelLeftRightMaxValue());
                    break;
                case R.id.pixelright_increase:
                    result = updateNumberPickerIncrease(currentNumber, CameraUtils.getInstance()
                            .getPixelLeftRightMaxValue());
                    break;
                case R.id.hue_increase:
                    result = updateNumberPickerIncrease(currentNumber, CAMERAINFO_HUE_MAX_VALUE);
                    break;
                default:
                    break;
            }
        }
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief Method to handle long click event
     */
    private void onLongClickStepChange() {
        mNumberPicker.onLongClick(mTextViewCurrentValue.getId(),
                mTextViewCurrentValue.getText().toString());
    }

    private void enableDisablePositiveClick(boolean enableClick) {
        entryLog();
        if (enableClick) {
            PositionOnScreen positionOnScreen = CameraRvcFragment.getViewIds()
                    .get(mImageButtonPositive.getId());
            positionOnScreen.setmDrawableName(IC_INCREMENT);
            mImageButtonPositive.setClickable(true);
            mImageButtonPositive.setLongClickable(true);
        } else {
            PositionOnScreen positionOnScreen = CameraRvcFragment.getViewIds()
                    .get(mImageButtonPositive.getId());
            positionOnScreen.setmDrawableName(IC_GREYOUT_INCREMENT);
            mImageButtonPositive.setClickable(false);
            mImageButtonPositive.setLongClickable(false);
        }
        exitLog();
    }

    private int updateNumberPickerIncrease(int currentNumber, int mMaxValue) {
        int result;
        if (currentNumber >= mMaxValue) {
            enableDisablePositiveClick(false);
            mImageButtonPositive.setColorFilter(new PorterDuffColorFilter(ContextCompat
                    .getColor(mContext, R.color
                            .btnDisabled), PorterDuff.Mode.SRC_IN));
            result = mMaxValue;
            mTextViewCurrentValue.setText(String.valueOf(mMaxValue));
            onLongClickStepChange();
        } else {
            result = currentNumber;
            mTextViewCurrentValue.setText(String.valueOf(currentNumber));
            onLongClickStepChange();
        }
        enableDisableNegativeClick(true);
        return result;
    }

    /**
     * @brief Method to decrement the current value when there is negative button click.
     */
    public int onNegativeButtonClick() {
        TraceLog.entryLog();
        int result = 0;
        mLoggerInstance.info(EngModeLogIds.NUMBERPICKER_ONCLICK_BUTTON_DECREMENT_CLICKED);
        log(EngModeHmiConstants.TAG, "Button decrease selected");
        if (mTextViewCurrentValue.getText().toString().contains(".")) {
            double currentNumber = Double.parseDouble(mTextViewCurrentValue.getText().toString());
            currentNumber = currentNumber - EngModeHmiConstants.UPDATE_NUMBERPICKER_VALUE_FLOAT;
            if (currentNumber <= mMinSaturationValue) {
                enableDisableNegativeClick(false);
                mTextViewCurrentValue.setText(String.valueOf(mMinSaturationValue));
                onLongClickStepChange();
            } else {
                mTextViewCurrentValue.setText(String.valueOf(currentNumber));
                onLongClickStepChange();
            }
            enableDisablePositiveClick(true);
        } else {
            int currentNumber = Integer.parseInt(mTextViewCurrentValue.getText().toString());
            currentNumber = currentNumber - EngModeHmiConstants.UPDATE_NUMBERPICKER_VALUE_INT;
            switch (mImageButtonNegative.getId()) {
                case R.id.positionx_decrease:
                case R.id.positiony_decrease:
                case R.id.pixeltop_decrease:
                case R.id.pixeldown_decrease:
                case R.id.pixelleft_decrease:
                case R.id.pixelright_decrease:
                case R.id.contrast_decrease:
                    result = updateNumberPickerDecrease(currentNumber, CAMERAINFO_COMMON_MIN_VALUE);
                    break;
                case R.id.brightness_decrease:
                    result = updateNumberPickerDecrease(currentNumber, CAMERAINFO_BRIGHTNESS_MIN_VALUE);
                    break;
                case R.id.hue_decrease:
                    result = updateNumberPickerDecrease(currentNumber, CAMERAINFO_HUE_MIN_VALUE);
                    break;
                default:
                    break;

            }
        }
        TraceLog.exitLog();
        return result;
    }

    private void enableDisableNegativeClick(boolean enableClick) {
        entryLog();
        if (enableClick) {
            PositionOnScreen positionOnScreen = CameraRvcFragment.getViewIds()
                    .get(mImageButtonNegative.getId());
            positionOnScreen.setmDrawableName(IC_DECREMENT);
            mImageButtonNegative.setClickable(true);
            mImageButtonNegative.setLongClickable(true);
        } else {
            PositionOnScreen positionOnScreen = CameraRvcFragment.getViewIds()
                    .get(mImageButtonNegative.getId());
            positionOnScreen.setmDrawableName(IC_GREYOUT_DECREMENT);
            mImageButtonNegative.setClickable(false);
            mImageButtonNegative.setLongClickable(false);
        }
        exitLog();
    }

    private int updateNumberPickerDecrease(int currentNumber, int mMinValue) {
        int result;
        if (currentNumber <= mMinValue) {
            enableDisableNegativeClick(false);
            mTextViewCurrentValue.setText(String.valueOf(mMinValue));
            mImageButtonNegative.setColorFilter(new PorterDuffColorFilter(ContextCompat
                    .getColor(mContext, R.color
                            .btnDisabled), PorterDuff.Mode.SRC_IN));
            result = mMinValue;
            onLongClickStepChange();
        } else {
            mTextViewCurrentValue.setText(String.valueOf(currentNumber));
            result = currentNumber;
            onLongClickStepChange();
        }
        enableDisablePositiveClick(true);
        return result;
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        Log.d("onMeasure", "setup: m " + getChildCount());
        LinearLayout mLinearlayout = (LinearLayout) getChildAt(0);
        mImageButtonNegative = (ImageButton) mLinearlayout.getChildAt(0);
        mTextViewCurrentValue = (TextView) mLinearlayout.getChildAt(1);
        mImageButtonPositive = (ImageButton) mLinearlayout.getChildAt(2);
        mImageButtonPositive.setOnClickListener(this);
        mImageButtonPositive.setOnLongClickListener(this);
        mImageButtonNegative.setOnClickListener(this);
        mImageButtonPositive.setOnTouchListener(this);
        mImageButtonNegative.setOnClickListener(this);
        mImageButtonNegative.setOnLongClickListener(this);
        mImageButtonNegative.setOnClickListener(this);
        mImageButtonNegative.setOnTouchListener(this);
        mRepeatUpdateHandler = new Handler();
        mAutoIncrement = false;
        mAutoDecrement = false;

    }

    @Override
    public boolean onLongClick(View v) {
        TraceLog.entryLog();

        if (mImageButtonPositive.getId() == v.getId()) {
            mLoggerInstance.info(EngModeLogIds.NUMBERPICKER_LONGCLICK_BUTTON_INCREMENT_CLICKED);
            log(EngModeHmiConstants.TAG, "Button increase selected");
            mAutoIncrement = true;
            mAutoDecrement = false;
            mRepeatUpdateHandler.post(new LongPressUpdater());
        } else if (mImageButtonNegative.getId() == v.getId()) {
            mLoggerInstance.info(EngModeLogIds.NUMBERPICKER_LONGCLICK_BUTTON_DECREMENT_CLICKED);
            log(EngModeHmiConstants.TAG, "Button decrease selected");
            mAutoDecrement = true;
            mAutoIncrement = false;
            mRepeatUpdateHandler.post(new LongPressUpdater());
        } else {
            log(EngModeHmiConstants.TAG, "Invalid button selected");
        }
        mLongPress = true;

        TraceLog.exitLog();
        return false;
    }

    @Override
    public void onClick(View v) {
        if (v.getId() == mImageButtonPositive.getId()) {
            onPositiveButtonClick();
        } else if (v.getId() == mImageButtonNegative.getId()) {
            onNegativeButtonClick();
        } else {
            log(EngModeHmiConstants.TAG, "Invalid button clicked");
        }
    }

    /**
     * @brief LongPressUpdater class on Long press operation to Number Picker Class.
     */
    public class LongPressUpdater implements Runnable {
        @Override
        public void run() {
            TraceLog.entryLog();

            if (mAutoIncrement && mLongPress) {
                onPositiveButtonClick();
                mRepeatUpdateHandler.postDelayed(new LongPressUpdater(),
                        EngModeHmiConstants.LONG_PRESS_DELAY);
            } else if (mAutoDecrement && mLongPress) {
                onNegativeButtonClick();
                mRepeatUpdateHandler.postDelayed(new LongPressUpdater(),
                        EngModeHmiConstants.LONG_PRESS_DELAY);
            } else {
                mLoggerInstance.warn(EngModeLogIds.NUMBERPICKER_LONGPRESS_NUMBERPICKER_NULL);
                log(EngModeHmiConstants.TAG, "HMI null");
            }

            TraceLog.exitLog();
        }
    }

    /**
     * @param view  : View for touch to be listened.
     * @param event : View for touch to be listened .
     * @return TouchEvent : false
     * @brief Method for On touch listener.
     */
    @Override
    public boolean onTouch(View view, MotionEvent event) {
        TraceLog.entryLog();

        if (mLongPress && MotionEvent.ACTION_UP == event.getAction()) {
            if (mAutoIncrement) {
                mAutoIncrement = false;
            } else if (mAutoDecrement) {
                mAutoDecrement = false;
            } else {
                TraceLog.log(EngModeHmiConstants.TAG, String.valueOf(event.getAction()));
            }
            mNumberPicker.onLongClick(mTextViewCurrentValue.getId(),
                    mTextViewCurrentValue.getText().toString());
            mLongPress = false;
        } else if (mLongPress && (MotionEvent.ACTION_DOWN == event.getAction()
                || MotionEvent.ACTION_CANCEL == event.getAction())) {
            mNumberPicker.onLongClick(mTextViewCurrentValue.getId(),
                    mTextViewCurrentValue.getText().toString());
            mLongPress = false;
        } else {
            TraceLog.log(EngModeHmiConstants.TAG, String.valueOf(event.getAction()));
        }
        TraceLog.exitLog();
        return false;
    }

    /**
     * @brief Method to update keys.
     */
    public void updateIncrementDecrementKeys(int type) {
        if (type == EngModeHmiConstants.EngModeMainList.CAMERAMODE_SATURATION) {
            double currentNumber = Double.parseDouble(mTextViewCurrentValue.getText().toString());
            enableDisablePositiveClick(true);
            enableDisableNegativeClick(true);
            if (currentNumber >= mMaxSaturationValue) {
                enableDisablePositiveClick(false);
                mImageButtonPositive.setColorFilter(new PorterDuffColorFilter(ContextCompat
                        .getColor(mContext, R.color
                                .btnDisabled), PorterDuff.Mode.SRC_IN));
            }
            if (currentNumber <= mMinSaturationValue) {
                enableDisableNegativeClick(false);
                mImageButtonNegative.setColorFilter(new PorterDuffColorFilter(ContextCompat
                        .getColor(mContext, R.color
                                .btnDisabled), PorterDuff.Mode.SRC_IN));
            }

        } else {
            int currentNumber = Integer.parseInt(mTextViewCurrentValue.getText().toString());
            switch (type) {
                case EngModeHmiConstants.EngModeMainList.CAMERAMODE_BRIGHTNESS:
                    updateIncreaseDecreaseButton(CAMERAINFO_COMMON_MIN_VALUE,
                            CAMERAINFO_COMMON_MAX_VALUE, currentNumber);
                    break;

                case EngModeHmiConstants.EngModeMainList.CAMERAMODE_POSITION_SATRT_X:
                    updateIncreaseDecreaseButton(CAMERAINFO_COMMON_MIN_VALUE, CameraUtils.getInstance()
                            .getStartPositionX(), currentNumber);
                    break;

                case EngModeHmiConstants.EngModeMainList.CAMERAMODE_CONTRAST:
                    updateIncreaseDecreaseButton(CAMERAINFO_COMMON_MIN_VALUE,
                            CAMERAINFO_COMMON_MAX_VALUE, currentNumber);
                    break;

                case EngModeHmiConstants.EngModeMainList.CAMERAMODE_POSITION_SATRT_Y:
                    updateIncreaseDecreaseButton(CAMERAINFO_COMMON_MIN_VALUE, CameraUtils.getInstance()
                            .getStartPositionY(), currentNumber);
                    break;

                case EngModeHmiConstants.EngModeMainList.CAMERAMODE_PIXEL_CUT_TOP:
                    updateIncreaseDecreaseButton(CAMERAINFO_COMMON_MIN_VALUE, CameraUtils.getInstance()
                            .getPixelTopBottomMaxValue(), currentNumber);
                    break;

                case EngModeHmiConstants.EngModeMainList.CAMERAMODE_PIXEL_CUT_BOTTOM:
                    updateIncreaseDecreaseButton(CAMERAINFO_COMMON_MIN_VALUE, CameraUtils.getInstance()
                            .getPixelTopBottomMaxValue(), currentNumber);
                    break;

                case EngModeHmiConstants.EngModeMainList.CAMERAMODE_PIXEL_CUT_RIGHT:
                    updateIncreaseDecreaseButton(CAMERAINFO_COMMON_MIN_VALUE, CameraUtils.getInstance()
                            .getPixelLeftRightMaxValue(), currentNumber);
                    break;

                case EngModeHmiConstants.EngModeMainList.CAMERAMODE_PIXEL_CUT_LEFT:
                    updateIncreaseDecreaseButton(CAMERAINFO_COMMON_MIN_VALUE, CameraUtils.getInstance()
                            .getPixelLeftRightMaxValue(), currentNumber);

                    break;

                case EngModeHmiConstants.EngModeMainList.CAMERAMODE_HUE:
                    updateIncreaseDecreaseButton(CAMERAINFO_HUE_MIN_VALUE, CAMERAINFO_HUE_MAX_VALUE, currentNumber);
                    break;

                default:
                    break;

            }
        }
    }

    private void updateIncreaseDecreaseButton(int minValue, int maxValue, int currentValue) {
        enableDisableNegativeClick(true);
        enableDisablePositiveClick(true);
        if (currentValue >= maxValue) {
            enableDisablePositiveClick(false);
            mImageButtonPositive.setColorFilter(new PorterDuffColorFilter(ContextCompat
                    .getColor(mContext, R.color
                            .btnDisabled), PorterDuff.Mode.SRC_IN));
        }
        if (currentValue <= minValue) {
            enableDisableNegativeClick(false);
            mImageButtonNegative.setColorFilter(new PorterDuffColorFilter(ContextCompat
                    .getColor(mContext, R.color
                            .btnDisabled), PorterDuff.Mode.SRC_IN));
        }
    }

}
