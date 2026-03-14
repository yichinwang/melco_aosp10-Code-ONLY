package com.mitsubishielectric.ahu.lib.commoncomponents;

import android.content.Context;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.util.AttributeSet;
import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;


/**
 * @brief This is class is used to populate stepper view.
 */
public class NumericStepper extends RelativeLayout {
    /**
     * Constant to store default step value.
     */
    public static final int DEFAULT_STEP_VALUE = 1;

    /**
     * Constant to store default font size.
     */
    public static final int DEFAULT_FONT_SIZE = 23;

    /**
     * Constant to store stepper default minimum value.
     */
    public static final int DEFAULT_MINIMUM_VALUE = 0;

    /**
     * Constant to store stepper initial value.
     */
    public static final int INITIAL_STEPPER_VALUE = 0;

    /**
     * Constant to store default resource id.
     */
    public static final int DEF_STYLE_RES = 0;
    /**
     * Variable to store context.
     */
    private Context mContext;

    /**
     * Variable to store attributes
     */
    private AttributeSet mAttrs;

    /**
     * Variable to store default style attributes.
     */
    private int mStyleAttr;

    /**
     * Instance of TextView to display stepper value.
     */
    private TextView mTextView;

    /**
     * Instance of OnValueChangeListener.
     */
    private OnValueChangeListener mOnValueChangeListener;

    /**
     * Variable to store stepper minimum value.
     */
    private int mMin;

    /**
     * Variable to store stepper current value.
     */
    private int mValue;

    /**
     * Variable to store stepper maximum value.
     */
    private int mMax;

    /**
     * Variable to store default stepper value or the initial value.
     */
    private int mInitialValue;

    /**
     * Variable to store step value.
     */
    private int mStepValue;

    /**
     * @brief Constructor for NumericStepper.
     * @param context : Application context.
     */
    public NumericStepper(Context context) {
        super(context);
        this.mContext = context;
        initView();
    }

    /**
     * @brief Constructor for NumericStepper.
     * @param context : Application context.
     * @param attrs : Layout attributes.
     */
    public NumericStepper(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.mContext = context;
        this.mAttrs = attrs;
        initView();
    }

    /**
     * @brief Constructor for NumericStepper.
     * @param context : Application context.
     * @param attrs : Layout attributes.
     * @param defStyleAttr :Layout default attributes.
     */
    public NumericStepper(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        this.mContext = context;
        this.mAttrs = attrs;
        this.mStyleAttr = defStyleAttr;
        initView();
    }

    /**
     * @brief Method to initialize views
     */
    private void initView() {
        inflate(mContext, R.layout.layout_stepper, this);
        final Resources res = getResources();
        final int defaultTextColor = res.getColor(hmi.common.resources.R.color.color_text, mContext.getTheme());

        TypedArray a = mContext.obtainStyledAttributes(mAttrs,
                R.styleable.NumericStepper, mStyleAttr, DEF_STYLE_RES);

        mMin = a.getInt(R.styleable.NumericStepper_minValue, DEFAULT_MINIMUM_VALUE);
        mMax = a.getInt(R.styleable.NumericStepper_maxValue, Integer.MAX_VALUE);
        mInitialValue = a.getInt(R.styleable.NumericStepper_initialValue, INITIAL_STEPPER_VALUE);
        mStepValue = a.getInt(R.styleable.NumericStepper_stepValue, DEFAULT_STEP_VALUE);

        float textSize = a.getDimension(R.styleable.NumericStepper_textSize, DEFAULT_FONT_SIZE);
        int textColor = a.getColor(R.styleable.NumericStepper_textColor, defaultTextColor);

        mTextView = (TextView) findViewById(R.id.text_label_value);
        mTextView.setTextColor(textColor);
        mTextView.setTextSize(textSize);

        if (mInitialValue > mMax) {
            mInitialValue = mMax;
        }
        if (mInitialValue < mMin) {
            mInitialValue = mMin;
        }
        mValue = mInitialValue;
        mTextView.setText(String.valueOf(mValue));

        ImageView  mDecreaseButton = (ImageView) findViewById(R.id.image_minus);
        ImageView mIncreaseButton = (ImageView) findViewById(R.id.image_plus);

        mDecreaseButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                updateValue(mValue - mStepValue);
            }
        });
        mIncreaseButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                updateValue(mValue + mStepValue);
            }
        });
        a.recycle();
    }

    /**
     * @brief This method returns current stepper value.
     * @return int : Stepper value.
     */
    public int getValue() {
        return mValue;
    }

    /**
     * @brief This method is used to set stepper value.
     * @param number : Stepper value
     */
    private void updateValue(int number) {
        this.mValue = number;
        if (this.mValue > mMax) {
            this.mValue = mMax;
        }
        if (this.mValue < mMin) {
            this.mValue = mMin;
        }
        mTextView.setText(String.valueOf(mValue));
        if (mOnValueChangeListener != null) {
            mOnValueChangeListener.onValueChange(mValue);
        }
    }

    /**
     * @brief Method to initialise OnValueChangeListener object.
     * @param onValueChangeListener : Pass OnValueChangeListener object.
     */
    public void setOnValueChangeListener(OnValueChangeListener onValueChangeListener) {
        mOnValueChangeListener = onValueChangeListener;
    }

    /**
     * @brief Method to set stepper minimum and maximum values.
     * @param min : stepper minimum value.
     * @param max : stepper maximum value.
     */
    public void setRange(Integer min, Integer max) {
        this.mMin = min;
        this.mMax = max;
    }

    /**
     * @brief Method to set stepper text color.
     * @param textColor : Pass hexadecimal value of the color.
     */
    public void updateColors(int textColor) {
        this.mTextView.setTextColor(textColor);
    }

    /**
     * @brief Method to update text font size.
     * @param newSize : Font size.
     */
    public void updateTextSize(float newSize) {
        this.mTextView.setTextSize(newSize);
    }

    /**
     * @brief Method to set stepper initial value.
     * @param initialValue : pass initial value.
     */
    public void setInitialValue(int initialValue) {
        this.mValue = initialValue;
        this.mInitialValue = initialValue;
        mTextView.setText(String.valueOf(mValue));
    }

    /**
     * @brief Method to set step value.
     * @param stepValue : step value.
     */
    public void setStepValue(int stepValue) {
        this.mStepValue = stepValue;
    }

    /**
     * @brief Callback interface for responding to change of stepper value.
     */
    public interface OnValueChangeListener {
        void onValueChange(int updatedValue);
    }
}