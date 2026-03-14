/**
 * @file MultiStateButton.java
 * @brief MultiStateButton class provides multi state button, Which handel different state of a button
 *        according to the given drawables {@see setImageList()} method, According to is it sets the
 *        High mode.
 *        Handel the switch between different states of the button and changes the drawable on each click
 *        on button,
 *        It rotated the states once it reaches to high.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Suresh Kispotta.
 */

package com.mitsubishielectric.ahu.app.climate.common.components;

import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.TAG;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.mitsubishielectric.ahu.app.climate.R;
import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.app.climate.exception.ImageNotFoundError;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief MultiStateButton loads Relative for given Custom States properties.
 */
public class MultiStateButton extends RelativeLayout implements View.OnTouchListener, View.OnClickListener {

    /**
     * Constant to denote off button  mode.
     */
    private static final int STATE_OFF_MODE = 0;

    /**
     * Constant to denote high button mode.
     */
    private static final int HEIGHTS_THIRD_MODE = 3;

    /**
     * Constant for the level high.
     */
    private static final int LEVEL_HIGH = 3;

    /**
     * Constant for the level mid.
     */
    private static final int LEVEL_MID = 2;

    /**
     * Constant for the level low.
     */
    private static final int LEVEL_LOW = 1;

    /**
     * Instance for the context.
     */
    protected Context mContext;

    /**
     * R1Image view object.
     */
    protected ImageView mHeatedSeat;

    /**
     * R1Image view object.
     */
    protected ImageView mIndicatorImage;

    /**
     * Text View object to hold text in button.
     */
    protected TextView mSeatName;

    /**
     * Instance for the level one.
     */
    protected ImageView mLevelOne;

    /**
     * Instance for the level two.
     */
    protected ImageView mLevelTwo;

    /**
     * Instance for the level three.
     */
    protected ImageView mLevelThree;

    /**
     * @breif constant for indicator position.
     */
    protected int mIndicatorPosition = Constants.INDICATOR_POSITION_LEFT;

    /**
     * Constant to denote high button mode.
     */
    private int mAvailableOption = 0;

    /**
     * @breif Instance of button type.
     */
    private Type mButtonType = null;

    /**
     * @breif Instance of button type.
     */
    private Action mButtonAction = Action.TOUCH;

    /**
     * Denote seat mode.
     */
    private int mSeatMode = Constants.DEFAULT_INDEX_VALUE;

    /**
     * Denote seat mode.
     */
    private int mCurrentSelectedMode = Constants.DEFAULT_INDEX_VALUE;

    /**
     * Name of seat (Driver or Passenger )
     */
    private String mName;

    /**
     * Current image list.
     */
    private Drawable[] mCurrentImageList;

    /**
     * Current level indicator list.
     */
    private Drawable[] mLevelIndicatorList;

    /**
     * Current option selected image.
     */
    private Drawable mLevelSelectedImage;

    /**
     * Current option un selected image.
     */
    private Drawable mLevelUnSelectedImage;

    /**
     * Current option disabled image.
     */
    private Drawable mDisabledImage;

    /**
     * Current option disabled image.
     */
    private Drawable mIndicatorDisabledImage;

    /**
     * Instance of the Callback.
     */
    private OnClickCallback mClickCallback;

    /**
     * Instance for the view disability.
     */
    private boolean mDisable;

    /**
     * Instance for the click action.
     */
    private boolean mActionDown = false;

    /**
     * Instance of the LogUtil.
     */
    private LogUtility mLogUtility;

    /**
     * @brief Method invokes when view is created.
     * @param context : Application Context.
     */
    public MultiStateButton(Context context) {
        super(context);
        init(context);
    }

    /**
     * @brief Method invokes when view is created.
     * @param context : Application Context.
     * @param attrs : AttributeSet , additional information/attribute for button.
     */
    public MultiStateButton(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    /**
     * @brief Method invokes when view is created.
     * @param context : Application Context.
     * @param attrs : AttributeSet , additional information/attribute for button.
     * @param defStyle : Default button style.
     */
    public MultiStateButton(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        init(context);
    }

    /**
     * @brief Method invokes when view is created.
     * @param context : Application Context.
     * @param attrs : AttributeSet , additional information/attribute for button.
     * @param defStyleRes : Default button style.
     */
    public MultiStateButton(Context context, AttributeSet attrs, int defStyleAttr,
                            int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        init(context);
    }

    /**
     * @brief Create the text and image components for layout.
     * @param context : Application context.
     */
    private void init(Context context) {
        mDisable = false;
        mContext = context;
        mClickCallback = null;
        mLogUtility = LogUtility.getLogUtilityInstance(Constants.COMFORT_LOGGER_ID);
        initSeatView();
        addDefaultValue();
        setSeatName(mName);
    }

    /**
     * @brief Method to update the default value.
     */
    private void addDefaultValue() {
        mName = "";
    }

    /**
     * Set the state for layout.
     * @param state : Button state.
     */
    private void setState(int state) {

        TraceLog.log(Log.INFO, TAG, "MultiStateButton state :  " + state + " mCurrentImageList length :"
                + mCurrentImageList.length);
        mLogUtility.info(Constants.LOG_CLIMATE_HMI_CURRENT_IMAGE_LIST_LENGTH,
                new Integer[]{state, mCurrentImageList.length});
        if (state < mCurrentImageList.length) {
            mHeatedSeat.setImageDrawable(mCurrentImageList[state]);
        } else {
            TraceLog.log(Log.INFO, TAG, "Image list length : "
                    + mCurrentImageList.length);
        }

        if (mLevelIndicatorList != null) {
            TraceLog.log(TAG, "MultiStateButton mLevelIndicatorList length :" + mLevelIndicatorList.length);
            if (state < mLevelIndicatorList.length) {
                mIndicatorImage.setImageDrawable(mLevelIndicatorList[state]);
            } else {
                TraceLog.log(Log.INFO, TAG, "Image list length : "
                        + mLevelIndicatorList.length);
            }
        }
        setTextColor(true);
        setOptionLevel(state);
    }

    /**
     * @breif Method to update the name of the seat.
     * @param name String name of seat (Driver or passenger )
     */
    public void setSeatName(String name) {
        mName = name;
        mSeatName.setText(name);
    }

    /**
     * @brief Method to set the button type
     * @param type Current button type.
     */
    public void setType(Type type) {
        mButtonType = type;
    }

    /**
     * @brief Method to set the indicator position
     * @param positionOfIndicator Current indicator position.
     */
    public void setIndicatorPosition(int positionOfIndicator) {
        mIndicatorPosition = positionOfIndicator;
        initSeatView();
    }

    /**
     * @brief Call back listener.
     * @param clickCallback callback.
     */
    public void addClickListener(OnClickCallback clickCallback) {
        mClickCallback  = clickCallback;
    }

    /**
     * @brief Set the current seat mode.
     * @return int : Seat mode.
     */
    public int getCurrentSeatMode() {
        return mCurrentSelectedMode;
    }

    /**
     * @brief Set the seat type.
     * @param imageList : image list.
     * @param selected : selected icon
     * @param unSelected : unSelected icon
     * @param disabled : disabled icon
     */
    public void setImageList(Drawable[] imageList, Drawable[] indicatorList, Drawable selected,
                             Drawable unSelected, Drawable disabled, int mode,
                             Drawable indicatorDisabled) throws ImageNotFoundError {
        if (imageList != null) {
            mCurrentImageList = imageList.clone();
            mAvailableOption = mCurrentImageList.length - 1;
        } else {
            mCurrentImageList = null;
        }
        if (indicatorList != null) {
            mLevelIndicatorList = indicatorList.clone();
            mAvailableOption = mLevelIndicatorList.length - 1;
        } else {
            mLevelIndicatorList = null;
        }
        mLevelSelectedImage = selected;
        mLevelUnSelectedImage = unSelected;
        mDisabledImage = disabled;
        mIndicatorDisabledImage = indicatorDisabled;
        handleOptionLevels();
        setSeatMode(mode);
    }

    /**
     * @brief Set the seat type.
     * @param imageList : image list.
     * @param selected : Drawable for selected icon
     * @param unSelected : Drawable for unselected icon
     * @param disabled : Drawable for disabled icon
     */
    public void setImageList(Drawable[] imageList, Drawable[] indicatorList, Drawable selected,
                             Drawable unSelected, Drawable disabled, Drawable indicatorDisabled) {
        if (imageList != null) {
            mCurrentImageList = imageList.clone();
            mAvailableOption = mCurrentImageList.length - 1;
            TraceLog.log(TAG, "MultiStateButton setImageList : imageList length :"
                    + imageList.length + ", mCurrentImageList :" + mCurrentImageList.length);

        } else {
            mCurrentImageList = null;
        }

        if (indicatorList != null) {
            mLevelIndicatorList = indicatorList.clone();
            mAvailableOption = mLevelIndicatorList.length - 1;
            TraceLog.log(TAG, "MultiStateButton mLevelIndicatorList length :" + mLevelIndicatorList.length);
        } else {
            mLevelIndicatorList = null;
        }
        TraceLog.log(TAG, "MultiStateButton mAvailableOption :" + mAvailableOption);
        mLevelSelectedImage = selected;
        mLevelUnSelectedImage = unSelected;
        mDisabledImage = disabled;
        mIndicatorDisabledImage = indicatorDisabled;
        handleOptionLevels();
        if (!mDisable) {
            setState(mSeatMode);
        }  else {
            disableView();
        }
    }

    /**
     * @brief Method to handle the visibility of the options
     *        level icons.
     */
    private void handleOptionLevels() {
        if (mAvailableOption == LEVEL_HIGH) {
            mLevelOne.setVisibility(VISIBLE);
            mLevelTwo.setVisibility(VISIBLE);
            mLevelThree.setVisibility(VISIBLE);
        } else if (mAvailableOption == LEVEL_MID) {
            mLevelOne.setVisibility(VISIBLE);
            mLevelTwo.setVisibility(VISIBLE);
            mLevelThree.setVisibility(INVISIBLE);
        } else if (mAvailableOption == LEVEL_LOW) {
            mLevelOne.setVisibility(VISIBLE);
            mLevelTwo.setVisibility(INVISIBLE);
            mLevelThree.setVisibility(INVISIBLE);
        } else {
            mLevelOne.setVisibility(INVISIBLE);
            mLevelTwo.setVisibility(INVISIBLE);
            mLevelThree.setVisibility(INVISIBLE);
        }
    }

    /**
     * @brief Method to set current seat heat mode.
     * @param mode : heat mode.
     */
    public void setSeatMode(int mode) throws ImageNotFoundError {
        TraceLog.log(Log.INFO, TAG, "MultiStateButton setSeatMode mode : " + mode + ", mButtonType :"
                + mButtonType);
        mLogUtility.info(Constants.LOG_CLIMATE_HMI_SET_SEAT_MODE_STATUS, mode);
        if (mButtonType == null) {
            throw new ImageNotFoundError("Provide button, Button type is Null");
        }

        if (mode < STATE_OFF_MODE) {
            throw new ImageNotFoundError("Error on given mode index :" + mode
                    + " Max mode available is :" + mAvailableOption);
        }

        if (mButtonType == Type.STEERING) {
            mSeatMode = calculateSteeringMode(mode);
        } else {
            mSeatMode = calculateSeatMode(mode);
        }
        enableView(mSeatMode);
    }

    /**
     * @breif Method to get the heat mode controller view.
     * @return Controller view.
     */
    protected void initSeatView() {
        View view;
        if (mIndicatorPosition == Constants.INDICATOR_POSITION_RIGHT) {
            view = LayoutInflater.from(mContext)
                    .inflate(R.layout.climate_seat_controler_view, null);
        } else {
            view = LayoutInflater.from(mContext)
                    .inflate(R.layout.climate_left_seat_controller_view, null);
        }

        mHeatedSeat = view.findViewById(R.id.heated_seat);
        mIndicatorImage = view.findViewById(R.id.level_indicator);
        mSeatName = view.findViewById(R.id.seat_name);
        mLevelOne = view.findViewById(R.id.level_1);
        mLevelTwo = view.findViewById(R.id.level_2);
        mLevelThree = view.findViewById(R.id.level_3);
        removeAllViews();
        addView(view);
    }

    /**
     * @brief Method to update the text color.
     * @param isActive boolean object for active or not active.
     */
    private void setTextColor(boolean isActive) {
        if (isActive) {
            mSeatName.setEnabled(true);
        } else {
            mSeatName.setEnabled(false);
        }
    }

    /**
     * @brief Method to set the selected image drawables.
     * @param state State of the level point.
     */
    private void setOptionLevel(int state) {
        TraceLog.log(TAG, "setOptionLevel state : " + state);
        if (state == LEVEL_HIGH) {
            mLevelThree.setImageDrawable(mLevelSelectedImage);
            mLevelTwo.setImageDrawable(mLevelSelectedImage);
            mLevelOne.setImageDrawable(mLevelSelectedImage);

        } else if (state == LEVEL_MID) {
            mLevelThree.setImageDrawable(mLevelUnSelectedImage);
            mLevelTwo.setImageDrawable(mLevelSelectedImage);
            mLevelOne.setImageDrawable(mLevelSelectedImage);

        } else if (state == LEVEL_LOW) {
            mLevelThree.setImageDrawable(mLevelUnSelectedImage);
            mLevelTwo.setImageDrawable(mLevelUnSelectedImage);
            mLevelOne.setImageDrawable(mLevelSelectedImage);

        } else {
            mLevelThree.setImageDrawable(mLevelUnSelectedImage);
            mLevelTwo.setImageDrawable(mLevelUnSelectedImage);
            mLevelOne.setImageDrawable(mLevelUnSelectedImage);
        }
    }

    /**
     * @brief Method to disable the view, It will disable the view and also the child view.
     *        Update the mode to off mode.
     */
    public void disableView() {
        if (mDisabledImage != null) {
            mHeatedSeat.setImageDrawable(mDisabledImage);
        }
        if (mIndicatorDisabledImage != null) {
            mIndicatorImage.setImageDrawable(mIndicatorDisabledImage);
        }
        this.setEnabled(false);
        mHeatedSeat.setEnabled(false);
        mIndicatorImage.setEnabled(false);
        mSeatName.setEnabled(false);
        mDisable = true;
        setOptionLevel(STATE_OFF_MODE);
        TraceLog.log(Log.INFO, "disableView :", "mDisable" + mDisable);
        mLogUtility.info(Constants.LOG_CLIMATE_HMI_DISABLE_VIEW_STATUS, mDisable);
    }

    /**
     * @brief Method to enable the view, It will enable the view and also the child view.
     *        And update the mode with given mode.
     */
    private void enableView(int mode) throws ImageNotFoundError {
        setState(mode);
        this.setEnabled(true);
        mHeatedSeat.setEnabled(true);
        mSeatName.setEnabled(true);
        mDisable = false;
        setOptionLevel(mode);
        TraceLog.log(Log.INFO, "disableView :", "mDisable" + mDisable);
        mLogUtility.info(Constants.LOG_CLIMATE_HMI_ENABLE_VIEW_STATUS, mDisable);
    }

    /**
     * @brief Method to enable the view, It will enable the view and also the child view.
     *        And update the mode with the previous mode.
     */
    public void enableView() {
        this.setEnabled(true);
        mHeatedSeat.setEnabled(true);
        mIndicatorImage.setEnabled(true);
        mSeatName.setEnabled(true);
        mDisable = false;
        setOptionLevel(mSeatMode);
        setState(mSeatMode);
        TraceLog.log(Log.INFO, "disableView :", "mDisable" + mDisable);
        mLogUtility.info(Constants.LOG_CLIMATE_HMI_ENABLE_VIEW_STATUS, mDisable);
    }

    /**
     * @brief Method will invoke on touch of view .
     * @param v Current click view.
     */
    @Override
    public boolean onTouch(View v, MotionEvent event) {
        boolean value;
        if (mButtonAction != Action.CLICK) {
            if (!mDisable) {
                int i = event.getAction();
                if (i == MotionEvent.ACTION_DOWN) {
                    mActionDown = true;
                    v.setPressed(true);
                    onTouchIn(v);
                } else if ((i == MotionEvent.ACTION_UP
                        || i == MotionEvent.ACTION_CANCEL) && mActionDown) {
                    mActionDown = false;
                    onTouchUp(v);
                    v.setPressed(false);
                } else {
                    TraceLog.log(Log.DEBUG, TAG, "Not Valid action");
                }
            }
            value =  true;
        } else {
            value = false;
        }
        return  value;
    }

    /**
     * @brief Method to update the touch in.
     * @param view Current view instance.
     */
    private void onTouchIn(View view) {
        if (mAvailableOption != STATE_OFF_MODE) {
            if (mAvailableOption == LEVEL_MID) {
                mCurrentSelectedMode = getLevelTwoNextMode(mSeatMode);
            } else if (mAvailableOption == LEVEL_LOW) {
                mCurrentSelectedMode = getLevelOneNextMode(mSeatMode);
            } else {
                mCurrentSelectedMode = getNextMode(mSeatMode);
            }
            if (mClickCallback != null) {
                mClickCallback.onTouchIn(view, mCurrentSelectedMode);
            }
        } else {
            TraceLog.log(Log.INFO, Constants.TAG, "Add state image list.");
        }
    }

    /**
     * @brief Method to update the touch up.
     * @param view Current view instance.
     */
    private void onTouchUp(View view) {
        if (mAvailableOption != STATE_OFF_MODE) {
            if (mClickCallback != null) {
                mClickCallback.onTouchUp(view, mCurrentSelectedMode);
            }
        } else {
            TraceLog.log(Log.INFO, Constants.TAG, "Add state image list.");
        }
    }

    /**
     * @breif Method to get the next level for the level 2.
     *        Level two case we need to show Off-High-Low
     * @param currentMode Current mode.
     * @return Next selected mode.
     */
    private int getLevelOneNextMode(int currentMode) {
        int nextMode;
        if (mButtonType == Type.STEERING) {
            nextMode = getNextMode(currentMode);
        } else {
            nextMode = getLevelTwoNextMode(currentMode);
        }
        return nextMode;
    }

    /**
     * @breif Method to get the next level for the level 3 and level 1.
     *        Level three case we need to show Off-High-Mid-Low
     *        for level one case Off-On
     * @param currentMode Current mode.
     * @return Next selected mode.
     */
    private int getNextMode(int currentMode) {
        int nextMode;
        if (currentMode <= STATE_OFF_MODE) {
            nextMode = mAvailableOption;
        } else {
            nextMode = currentMode - 1;
        }
        return nextMode;
    }

    /**
     * @breif Method to get the next level for the level 2.
     *        Level two case we need to show Off-High-Low
     * @param currentMode Current mode.
     * @return Next selected mode.
     */
    private int getLevelTwoNextMode(int currentMode) {
        int nextMode;
        if (currentMode <= STATE_OFF_MODE) {
            nextMode = HEIGHTS_THIRD_MODE;
        } else {
            nextMode = currentMode - 1;
        }
        return nextMode;
    }

    /**
     * @brief Method to map the high level option when there is max available option is lss then 3.
     *        Because the option available for the max available option is 3,this will work for the
     *        as usal.
     *        For level less then, The max mode is always we get as 3 and we have
     *        max image option is less then 3.
     * @param currentOpt current selected option.
     * @return Seat image mode.
     */
    private int calculateSeatMode(int currentOpt) {
        int mode;

        if (mAvailableOption == LEVEL_HIGH) {
            mode = currentOpt;
        } else if (mAvailableOption == LEVEL_MID) {
            if (currentOpt == HEIGHTS_THIRD_MODE) {
                mode =  LEVEL_MID;
            } else if (currentOpt == LEVEL_MID) {
                mode = mSeatMode;
            } else {
                mode = currentOpt;
            }
        } else if (mAvailableOption == LEVEL_LOW) {
            if (currentOpt == HEIGHTS_THIRD_MODE) {
                mode =  LEVEL_LOW;
            } else if (currentOpt == LEVEL_MID
                    || currentOpt == LEVEL_LOW) {
                mode = mSeatMode;
            } else {
                mode = currentOpt;
            }
        } else {
            mode = STATE_OFF_MODE;
        }

        TraceLog.log(Log.INFO, TAG, "MultiStateButton calculateSeatMode currentOpt : " + currentOpt
                + ", mAvailableOption :" + mAvailableOption + "calculatedSeatMode mode :" + mode);
        mLogUtility.info(Constants.LOG_CLIMATE_HMI_CALCULATE_SEAT_MODE,
                new Integer[]{currentOpt, mAvailableOption, mode});

        return mode;
    }

    /**
     * @brief Method to map the high level option when there is max available option is lss then 3.
     *        Because the option available for the max available option is 3,this will work for the
     *        as usal.
     *        For level less then, The max mode is always we get as 3 and we have
     *        max image option is less then 3.
     * @param currentOpt current selected option.
     * @return Seat image mode.
     */
    private int calculateSteeringMode(int currentOpt) {
        TraceLog.entryLog();
        int mode;
        if (mAvailableOption == LEVEL_HIGH || mAvailableOption == LEVEL_LOW) {
            mode = currentOpt;
        } else if (mAvailableOption == LEVEL_MID) {
            if (currentOpt == HEIGHTS_THIRD_MODE) {
                mode =  LEVEL_MID;
            } else if (currentOpt == LEVEL_MID) {
                mode = mSeatMode;
            } else {
                mode = currentOpt;
            }
        } else {
            mode = STATE_OFF_MODE;
        }

        TraceLog.log(Log.INFO, TAG, "MultiStateButton calculateSteeringMode "
                + ", mAvailableOption :" + mAvailableOption + "calculatedSteeringMode mode :" + mode);
        mLogUtility.info(Constants.LOG_CLIMATE_HMI_CALCULATE_STEERING_MODE,
                new Integer[]{mAvailableOption, mode});
        TraceLog.exitLog();
        return mode;
    }

    @Override
    public void onClick(View view) {
        TraceLog.log(Log.INFO, TAG, "MultiStateButton onClick "
                + ", mAvailableOption :" + mAvailableOption + "mSeatMode :" + mSeatMode);
        mLogUtility.info(Constants.LOG_CLIMATE_HMI_MULTISTATE_BUTTON_ONCLICK,
                new Integer[]{mAvailableOption, mSeatMode});
        if (mAvailableOption != STATE_OFF_MODE) {
            if (mAvailableOption == LEVEL_MID) {
                mCurrentSelectedMode = getLevelTwoNextMode(mSeatMode);
            } else if (mAvailableOption == LEVEL_LOW) {
                mCurrentSelectedMode = getLevelOneNextMode(mSeatMode);
            } else {
                mCurrentSelectedMode = getNextMode(mSeatMode);
            }
            if (mClickCallback != null) {
                mClickCallback.onClick(view, mCurrentSelectedMode);
            }
        } else {
            TraceLog.log(Log.INFO, Constants.TAG, "Add state image list.");
        }
    }

    /**
     * @brief Method to set the button action
     * @param action Current button type.
     */
    public void setAction(Action action) {
        mButtonAction = action;

        TraceLog.log(Log.INFO, TAG, "MultiStateButton init "
                + ", mButtonAction :" + mButtonAction);
        mLogUtility.info(Constants.LOG_CLIMATE_HMI_MULTISTATE_BUTTON_SETACTION);
        if (mButtonAction == Action.TOUCH) {
            setOnTouchListener(this);
        } else {
            setOnClickListener(this);
        }
    }

    /**
     * @breif Interface for the custom click button.
     */
    public interface OnClickCallback {

        /**
         * @brief Method to update the touch in.
         * @param view Current view instance.
         */
        void onTouchIn(View view, int mode);

        /**
         * @brief Method to update the touch up.
         * @param view Current view instance.
         */
        void onTouchUp(View view, int mode);

        /**
         * Method to update the click
         * @param view : View
         * @param mode : mode
         */
        void onClick(View view, int mode);
    }

    /**
     * Button type
     */
    public enum Type {
        SEAT, STEERING
    }

    /**
     * Button action
     */
    public enum Action {
        CLICK, TOUCH
    }
}
