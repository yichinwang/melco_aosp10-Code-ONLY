/**
 * @file SegmentProgress.java
 * @brief SegmentProgress class provides Progress bar view.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Suresh
 */

package com.mitsubishielectric.ahu.app.climate.common.components;

import android.content.Context;
import android.content.res.TypedArray;
import android.os.Build;
import android.util.AttributeSet;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;

import com.mitsubishielectric.ahu.app.climate.R;
import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.app.climate.common.constant.ResourceConstants;
import com.mitsubishielectric.ahu.app.climate.common.constant.ScreenConfig;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief SegmentProgress class provides Segmented Progress bar view.
 */
public class SegmentProgress extends LinearLayout implements View.OnTouchListener {

    /**
     * Max allowed distance to move during a "click", in DP.
     */
    private static final int MAX_CLICK_DISTANCE = 5;

    /**
     * Max allowed distance to move during a long press drag.
     */
    private static final float TOUCH_AREA_DISTANCE = 30;

    /**
     * Variable that holds the default selected index
     */
    private static final int DEFAULT_SELECTED = 0;

    /**
     * Variable that holds the weight sum of container LinearLayout
     */
    private static final float WEIGHT_SUM_7 = 7;

    /**
     * Variable that holds the weight sum of container LinearLayout
     */
    private static final float WEIGHT_SUM_4 = 4;

    /**
     * Variable that holds the layout weight of child views
     */
    private static final float LAYOUT_WEIGHT = 1.0F;

    /**
     * Variable that holds the layout weight of space child views
     */
    private static final float SPACE_LAYOUT_WEIGHT = 0.0676F;

    /**
     * Variable that holds the starting index of child views
     */
    private static final int START_INDEX = 1;

    /**
     * Variable that holds the width for child views
     */
    private static final int ZERO_WIDTH = 0;

    /**
     * Instance of the value.
     */
    protected double mCenterWidth;

    /**
     * Variable that holds the count of child views
     */
    private int mDefaultChildCount = 7;

    /**
     * Variable that holds the weight sum of container LinearLayout
     */
    private float mWeightSum = 7F;

    /**
     * Variable to keep the current context
     */
    private Context mContext;

    /**
     * Variable that holds the LayoutParams
     */
    private LayoutParams mParams;

    /**
     * Variable that holds the LayoutParams for parent layout
     */
    private LayoutParams mParentLayoutParams;

    /**
     * Variable that holds the LayoutParams for tem space
     */
    private LayoutParams mItemSpaceParams;

    /**
     * Instance of OnClickSegmentProgress
     */
    private OnClickSegmentProgress mOnClickSegmentProgress;

    /**
     * Variable that holds the default margin
     */
    private int mLastSelected = DEFAULT_SELECTED;

    /**
     * Variable that holds the default margin
     */
    private int mPressedSentindex = DEFAULT_SELECTED;

    /**
     * Instance of the fan speed.
     */
    private boolean mEnableSts;

    /**
     * Instance of the auto mode.
     */
    private boolean mIsAutoMode;

    /**
     * Instance of the value.
     */
    private double mCenterHeight;

    /**
     * Instance of the value.
     */
    private double mSegmentItemWidth;

    /**
     * Instance of the value.
     */
    private float mPressedX;

    /**
     * Instance of the value.
     */
    private float mPressedY;

    /**
     * Instance of the value.
     */
    private double mViewX;

    /**
     * Instance of the value.
     */
    private double mViewY;

    /**
     * Instance of the Util class
     */
    private IUtil mUtil;

    /**
     * Instance of the LogUtil.
     */
    private  LogUtility mLogUtility = LogUtility.getLogUtilityInstance(Constants.COMFORT_LOGGER_ID);


    /**
     * @brief Constructor class
     * @param context : Pass the SegmentProgress a context from calling Class.
     */
    public SegmentProgress(Context context) {
        super(context);
        init(context, null);
    }

    /**
     * @brief Constructor class
     * @param context : Pass the SegmentProgress a context from calling Class.
     * @param attrs   : Attributes for progress bar
     */
    public SegmentProgress(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context, attrs);
    }

    /**
     * @brief Constructor class
     * @param context      : Pass the SegmentProgress a context from calling Class.
     * @param attrs        : Attributes for progress bar
     * @param defStyleAttr : Style attributes for constructor
     */
    public SegmentProgress(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context, attrs);
    }

    /**
     * @brief Constructor class
     * @param context      : Pass the SegmentProgress a context from calling Class.
     * @param attrs        : Attributes for progress bar
     * @param defStyleAttr : Style attributes for constructor
     * @param defStyleRes  : Style Resource identifier for constructor
     */
    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    public SegmentProgress(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        init(context, attrs);
    }

    /**
     * @brief Initialization of the class
     * @param context : Pass the SegmentProgress a context from calling Class.
     * @param attrs : Attributes for progress bar
     */
    private void init(Context context, AttributeSet attrs) {
        int mMargin;
        this.mContext = context;
        mUtil = Util.getInstance();

        if (null != attrs) {
            TypedArray typedArray = context.obtainStyledAttributes(attrs, R.styleable.SegmentProgress,
                    mDefaultChildCount, DEFAULT_SELECTED);
            mWeightSum = typedArray.getInt(R.styleable.SegmentProgress_blowerCount, 7);
            typedArray.recycle();
        }

        setOnTouchListener(this);
        if (ScreenConfig.getInstance().isSevenInch() || ScreenConfig.getInstance().isTenPointTwoFive()) {
            mMargin = context.getResources().getInteger(R.integer.segment_progress_bar_mgr_seven_inch);
        } else {
            mMargin = ScreenConfig.getInstance().isTenPointOne() || ScreenConfig.getInstance().isEightPointFour()
                    || ScreenConfig.getInstance().isTenPointOneP()
                    ? context.getResources().getInteger(R.integer.segment_progress_bar_mgr) : 0;
        }
        setWeightSum(mWeightSum);
        createLayoutParam(mMargin);
        createButtonView();
        mCenterWidth = getWidth();
        mSegmentItemWidth = mCenterWidth / mWeightSum;
        mCenterHeight = getHeight();
        getViewTreeObserver().addOnGlobalLayoutListener(
                new ViewTreeObserver.OnGlobalLayoutListener() {
                    public void onGlobalLayout() {
                        getViewTreeObserver().removeOnGlobalLayoutListener(this);
                        mCenterHeight = getHeight();
                        mCenterWidth = getWidth();
                        mViewX = getX();
                        mViewY = getY();
                        mSegmentItemWidth = mCenterWidth / mWeightSum;
                    }
                }
        );
    }

    /**
     * @breif Method called when ui got updated.
     * @param widthMeasureSpec height measure.
     * @param heightMeasureSpec weight measure.
     */
    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        mCenterWidth = getWidth();
        mCenterHeight = getHeight();
        mSegmentItemWidth = mCenterWidth / mWeightSum;
    }

    /**
     * @brief Initialise Layout Params of progress view
     */
    private void createLayoutParam(int margin) {
        TraceLog.entryLog();
        mParams = new LayoutParams(
                ZERO_WIDTH,
                LayoutParams.MATCH_PARENT,
                LAYOUT_WEIGHT
        );
        mParams.gravity = Gravity.CENTER;

        mParentLayoutParams = new LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                LayoutParams.MATCH_PARENT,
                LAYOUT_WEIGHT
        );
        mParentLayoutParams.gravity = Gravity.CENTER;

        mItemSpaceParams = new LayoutParams(
                ZERO_WIDTH,
                LayoutParams.WRAP_CONTENT,
                SPACE_LAYOUT_WEIGHT);
        if (ScreenConfig.getInstance().isSevenInch()) {
            if (!mUtil.isPnetArchitecture()) {
                for (int index = START_INDEX; index < mWeightSum; index++) {
                    mParams.setMarginEnd(margin);
                }
            }
        } else {
            //Note: Commented below line for Ticket CACDF-142396 Fix
            //mParams.setMargins(margin, margin, margin, margin);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Build segments of Progress bar.
     */
    private void createButtonView() {
        for (int index = START_INDEX; index <= mWeightSum; index++) {
            LinearLayout layout = new LinearLayout(mContext);
            layout.setLayoutParams(mParentLayoutParams);
            View view = getDefaultView(index, true);
            TextView textView = view.findViewById(R.id.index);
            view.setLayoutParams(mParams);
            if (index == START_INDEX) {
                view.setBackground(Util.getDrawableResource(getContext(),
                        ResourceConstants.CLIMATE_FAN_SPEED));
                textView.setTextColor(Util.getColorResource(getContext(), ResourceConstants.COLOR_CLIMATE_FAN_SPEED));
            } else if (index == mWeightSum) {
                view.setBackground(Util.getDrawableResource(getContext(),
                        ResourceConstants.CLIMATE_FAN_SPEED_END));
                textView.setTextColor(Util.getColorResource(getContext(),
                        ResourceConstants.COLOR_CLIMATE_FAN_SPEED_END));
            } else {
                view.setBackground(Util.getDrawableResource(getContext(),
                        ResourceConstants.CLIMATE_FAN_SPEED_NORMAL_SELECTED));
                textView.setTextColor(Util.getColorResource(getContext(),
                        ResourceConstants.COLOR_CLIMATE_FAN_SPEED_NORMAL_SELECTED));
            }
            layout.addView(view);
            addSpaceBetweenBlower(layout, index);
            this.addView(layout);
        }
    }

    /**
     * @brief Method to listen the changes.
     * @param v Current view.
     * @param event Motion event.
     * @return Consume or not.
     */
    @Override
    public boolean onTouch(View v, MotionEvent event) {
        performClick();
        checkMoveMent(event);
        return true;
    }

    /**
     * @breif Method to update the perform clicked.
     * @return Clicked or not.
     */
    @Override
    public boolean performClick() {
        return super.performClick();
    }

    /**
     * @breif Method to handle the view changes.
     * @param event Current event.
     */
    public  void checkMoveMent(MotionEvent event) {
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                getParent().requestDisallowInterceptTouchEvent(true);
                mPressedX = event.getX();
                mPressedY = event.getY();
                if (mWeightSum == WEIGHT_SUM_7) {
                    mPressedSentindex = checkCurrentSelection(event.getX());
                } else {
                    mPressedSentindex = checkNewCurrentSelection(event.getX());
                }
                handlePressedSelection(mPressedSentindex);
                handleViewSelection(mPressedSentindex, true);
                break;

            case MotionEvent.ACTION_MOVE:
                int currentSelection;
                if (distance(mPressedX, mPressedY, event.getX(), event.getY()) > MAX_CLICK_DISTANCE
                        && !isOutsideDrag(event)) {
                    TraceLog.log(Constants.TAG, " Not Pressed handled ");
                    if (mWeightSum == WEIGHT_SUM_7) {
                        currentSelection = checkCurrentSelection(event.getX());
                    } else {
                        currentSelection = checkNewCurrentSelection(event.getX());
                    }
                    if (mPressedSentindex != currentSelection) {
                        handleNotPressedSelection(mPressedSentindex);
                        handleViewSelection(mPressedSentindex, false);
                        mPressedSentindex = currentSelection;
                        handlePressedSelection(mPressedSentindex);
                        handleViewSelection(mPressedSentindex, true);
                    }
                } else if (isOutsideDrag(event)) {
                    getParent().requestDisallowInterceptTouchEvent(false);
                    handleViewSelection(mPressedSentindex, false);
                    handleNotPressedSelection(mPressedSentindex);
                } else {
                    TraceLog.log(Log.DEBUG, Constants.TAG, "Not valid");
                }
                break;

            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                getParent().requestDisallowInterceptTouchEvent(false);
                handleViewSelection(mPressedSentindex, false);
                handleNotPressedSelection(mPressedSentindex);
                break;
            default:
                TraceLog.log(Log.DEBUG, Constants.TAG, "Default case");
        }
    }

    private boolean isOutsideDrag(MotionEvent event) {
        boolean isOutsideView = !((event.getX() < (mViewX + mCenterWidth + TOUCH_AREA_DISTANCE)
                && event.getY() < (mViewY + mCenterHeight + TOUCH_AREA_DISTANCE))
                && (event.getX() > (mViewX - TOUCH_AREA_DISTANCE) && event.getY() > (mViewY - TOUCH_AREA_DISTANCE)));
        TraceLog.log(Constants.TAG, "Blower view drag outside x,y : " + mViewX + "," + mViewY
                + " Event x,y : " + event.getX() + " , " + event.getY()
                + " Width : " + mCenterWidth + " height : " + mCenterHeight);
        TraceLog.log(Constants.TAG, " isOutsideView : " + isOutsideView);
        return isOutsideView;
    }

    /**
     * @brief Collecting current selection.
     * @param x Current x positon.
     * @return Current selection.
     */
    private int checkCurrentSelection(float x) {
        int currentSelection;
        if (x < mSegmentItemWidth) {
            currentSelection = 1;
        } else if (x > (mSegmentItemWidth * (mWeightSum - 1.0))) {
            currentSelection = 7;
        } else if (x > (mSegmentItemWidth * (mWeightSum - 2.0))
                && x < (mSegmentItemWidth * (mWeightSum - 1.0))) {
            currentSelection = 6;
        } else if (x > (mSegmentItemWidth * (mWeightSum - 3.0))
                && x < (mSegmentItemWidth * (mWeightSum - 2.0))) {
            currentSelection = 5;
        } else if (x > (mSegmentItemWidth * (mWeightSum - 4.0))
                && x < (mSegmentItemWidth * (mWeightSum - 3.0))) {
            currentSelection = 4;
        } else if (x > (mSegmentItemWidth * (mWeightSum - 5.0))
                && x < (mSegmentItemWidth * (mWeightSum - 4.0))) {
            currentSelection = 3;
        }  else if (x > (mSegmentItemWidth * (mWeightSum - 6.0))
                && x < (mSegmentItemWidth * (mWeightSum - 5.0))) {
            currentSelection = 2;
        }  else {
            currentSelection = 1;
        }
        return currentSelection;
    }

    /**
     * @brief Collecting current selection.
     * @param x Current x positon.
     * @return Current selection.
     */
    private int checkNewCurrentSelection(float x) {
        int currentSelection;
        if (x < mSegmentItemWidth) {
            currentSelection = 1;
        } else if (x > (mSegmentItemWidth * (mWeightSum - 1.0))) {
            currentSelection = 4;
        } else if (x > (mSegmentItemWidth * (mWeightSum - 2.0))
                && x < (mSegmentItemWidth * (mWeightSum - 1.0))) {
            currentSelection = 3;
        } else if (x > (mSegmentItemWidth * (mWeightSum - 3.0))
                && x < (mSegmentItemWidth * (mWeightSum - 2.0))) {
            currentSelection = 2;
        } else {
            currentSelection = 1;
        }
        return currentSelection;
    }

    /**
     * @brief Method to handle the current selection.
     * @param selection Selection index.
     */
    private void handlePressedSelection(int selection) {
        if (mOnClickSegmentProgress != null) {
            mOnClickSegmentProgress.onItemSelected(selection, HvacServiceInterfaceConstants
                    .PressStatus.PRESSED);
        }
    }

    /**
     * @brief Method to handle the current selection.
     * @param selection Selection index.
     */
    private void handleNotPressedSelection(int selection) {
        if (mOnClickSegmentProgress != null) {
            mOnClickSegmentProgress.onItemSelected(selection, HvacServiceInterfaceConstants
                    .PressStatus.NOT_PRESSED);
        }
    }

    /**
     * @brief Handled view selection.
     * @param selection current view selection on move.
     */
    private synchronized void handleViewSelection(int selection, boolean isPressed) {
        selection = selection - Constants.DEFAULT_INT_VALUE_ONE;
        selection = selection < Constants.DEFAULT_INDEX_VALUE ? Constants.DEFAULT_INDEX_VALUE : selection;
        final int childCount = this.getChildCount();
        if (childCount > Constants.DEFAULT_INDEX_VALUE) {
            View v = this.getChildAt(selection);
            if (v != null) {
                v.setPressed(isPressed);
            }
        }
    }

    /**
     * @breif Method to redraw the Button with the selelcted value.
     * @param selected Current selected value.
     */
    private void reDrawOnClick(int selected) {
        this.removeAllViews();
        for (int index = START_INDEX; index <= mWeightSum; index++) {
            View view;
            LinearLayout layout = new LinearLayout(mContext);
            layout.setLayoutParams(mParentLayoutParams);
            if (index < selected) {
                view = getUnselectedView(index);
                view.setLayoutParams(mParams);
                setBackground(view, index, selected);
                layout.addView(view);
                addSpaceBetweenBlower(layout, index);
                this.addView(layout);
            } else if (index == selected) {
                view = getSelectedView(index);
                view.setLayoutParams(mParams);
                setBackground(view, index, selected);
                layout.addView(view);
                addSpaceBetweenBlower(layout, index);
                this.addView(layout);
            } else {
                view = getDefaultView(index, true);
                view.setLayoutParams(mParams);
                setBackground(view, index, selected);
                layout.addView(view);
                addSpaceBetweenBlower(layout, index);
                this.addView(layout);
            }

            if (ScreenConfig.getInstance().isTenPointOne()) {
                view.setSelected(index == selected);
            } else {
                if (index < selected) {
                    if (ScreenConfig.getInstance().isTenPointOneP()
                        || (ScreenConfig.getInstance().isSevenInch()
                        && ScreenConfig.getInstance().isToroMcaVehicle())) {
                        view.setSelected(true);
                    } else {
                        if (ScreenConfig.getInstance().isSevenInch()
                                || ScreenConfig.getInstance().isTenPointTwoFive()) {
                            view.setActivated(true);
                        } else {
                            view.setEnabled(true);
                        }
                    }
                } else if (index > selected) {
                    view.setActivated(true);
                } else {
                    view.setSelected(index == selected);
                }
            }
        }
    }

    private void setBackground(View view, int index, int selected) {

        TextView textView = view.findViewById(R.id.index);
        boolean needToBackgroundChange = ScreenConfig.getInstance().isTenPointTwoFive()
                || (ScreenConfig.getInstance().isSevenInch() && !ScreenConfig.getInstance().isToroMcaVehicle());
        mLogUtility.info(Constants.LOG_CLIMATE_SET_BACKGROUND, "needToBackgroundChange" + needToBackgroundChange
                + "isPnetArchitecture" + mUtil.isPnetArchitecture());
        if (needToBackgroundChange && index < selected) {
            if (!mUtil.isPnetArchitecture()) {
                textView.setSelected(true);
            }
            switch (index) {
                case START_INDEX:
                    view.setBackground(Util.getDrawableResource(getContext(),
                            ResourceConstants.CLIMATE_FAN_SPEED));
                    textView.setTextColor(Util.getColorResource(getContext(),
                            ResourceConstants.COLOR_CLIMATE_FAN_SPEED));
                    textView.setEnabled(true);
                    // textView.setSelected(true);
                    break;
                case (int) WEIGHT_SUM_7:
                case (int) WEIGHT_SUM_4:
                    if (!mUtil.isPnetArchitecture()
                            && (index == (int) WEIGHT_SUM_4 && mWeightSum != WEIGHT_SUM_4)) {
                        view.setBackground(Util.getDrawableResource(getContext(),
                                ResourceConstants.CLIMATE_FAN_SPEED_END_ENABLED));
                    } else {
                        if (index == (int) WEIGHT_SUM_4 && mWeightSum != WEIGHT_SUM_4) {
                            view.setBackground(Util.getDrawableResource(getContext(),
                                    ResourceConstants.CLIMATE_FAN_SPEED_NORMAL_SELECTED));
                            textView.setTextColor(Util.getColorResource(getContext(),
                                    ResourceConstants.COLOR_CLIMATE_FAN_SPEED_NORMAL_SELECTED));
                            textView.setEnabled(true);
                        } else {
                            view.setBackground(Util.getDrawableResource(getContext(),
                                    ResourceConstants.CLIMATE_FAN_SPEED_END));
                        }
                    }
                    break;
                default:
                    view.setBackground(Util.getDrawableResource(getContext(),
                            ResourceConstants.CLIMATE_FAN_SPEED_NORMAL_SELECTED));
                    textView.setTextColor(Util.getColorResource(getContext(),
                            ResourceConstants.COLOR_CLIMATE_FAN_SPEED_NORMAL_SELECTED));
                    textView.setEnabled(true);

            }
        }

    }

    /**
     * @brief Method to add space between blower fan speed.
     * @param layout : Parent container view for blower view and space view.
     * @param index  : Selected index.
     */
    private void addSpaceBetweenBlower(LinearLayout layout, int index) {
        if (ScreenConfig.getInstance().isSevenInch() && mUtil.isPnetArchitecture() && index < mWeightSum) {
            View spaceView = new View(mContext);
            spaceView.setLayoutParams(mItemSpaceParams);
            layout.addView(spaceView);
        }
    }

    /**
     * @breif Method to set the listener.
     * @param listener Click listener for the view.
     */
    public void setItemSelectedListener(OnClickSegmentProgress listener) {
        this.mOnClickSegmentProgress = listener;
    }

    /**
     * @param selected : index of selected segment
     * @brief Update view with currently selected index
     */
    public void setCurrentSelected(int selected, boolean isAuto) {
        mLogUtility.info(Constants.LOG_CLIMATE_SET_SELECTED, selected);
        if (selected < 1) {
            selected = DEFAULT_SELECTED;
        } else if (selected > mDefaultChildCount) {
            selected = mDefaultChildCount;
        }  else {
            TraceLog.log(Log.DEBUG, Constants.TAG, "Not Valid Range");
        }
        mIsAutoMode = isAuto;
        mLastSelected = selected;
        mPressedSentindex = selected;
        reDrawOnClick(selected);
    }

    /**
     * @brief Provides interface to Segment Progress selection
     */
    public interface OnClickSegmentProgress {
        /**
         * @param selected : selected index.
         * @param pressStatus : press status.
         * @brief Method to handle item selected event
         */
        void onItemSelected(int selected, int pressStatus);
    }

    /**
     * @brief Method to set dispbled view
     *
     */
    public void setDisabledView() {
        this.removeAllViews();
        for (int index = START_INDEX; index <= mWeightSum; index++) {
            LinearLayout layout = new LinearLayout(mContext);
            layout.setLayoutParams(mParentLayoutParams);
            View view = getDefaultView(index, false);
            view.setLayoutParams(mParams);
            view.setBackground(Util.getDrawableResource(getContext(),
                    ResourceConstants.CLIMATE_FAN_SPEED_DISABLED));
            layout.addView(view);
            addSpaceBetweenBlower(layout, index);
            this.addView(layout);
        }

    }

    /**
     * @param index : index of segment
     * @return view : Selected view
     * @brief Create and return segment selected view
     */
    private View getSelectedView(int index) {
        mEnableSts = getResources()
                .getBoolean(hmi.common.resources.R.bool.comfort_fan_speed_label_visibility);
        View view;
        mLogUtility.info(Constants.LOG_CLIMATE_GET_SELECTED, mEnableSts);
        if (mEnableSts) {
            view = LayoutInflater.from(mContext)
                    .inflate(R.layout.selected_button_view, null, false);
            TextView textView = view.findViewById(R.id.index);
            textView.setText(String.format("%s", index));
        } else {
            view = LayoutInflater.from(mContext)
                    .inflate(R.layout.selected_image_view, null, false);
        }
        view.setTag(index);
        if (index == START_INDEX) {
            view.setBackground(Util.getDrawableResource(getContext(),
                    ResourceConstants.CLIMATE_FAN_SPEED));
        } else if (index == mWeightSum) {
            view.setBackground(Util.getDrawableResource(getContext(),
                    ResourceConstants.CLIMATE_FAN_SPEED_END));
        } else {
            view.setBackground(Util.getDrawableResource(getContext(),
                    ResourceConstants.CLIMATE_FAN_SPEED_NORMAL_SELECTED));
        }
        return view;
    }

    /**
     * @param index : index of the segment
     * @return view : Unselected view
     * @brief Create and return segment default view
     */
    private View getUnselectedView(int index) {
        View view = LayoutInflater.from(mContext)
                .inflate(R.layout.unselected_button_view, null, false);
        TextView textView = view.findViewById(R.id.index);

        textView.setText(String.format("%s", index));
        view.setTag(index);
        if (index == START_INDEX) {
            view.setBackground(Util.getDrawableResource(getContext(),
                    ResourceConstants.CLIMATE_FAN_SPEED));
        } else if (index == mWeightSum) {
            view.setBackground(Util.getDrawableResource(getContext(),
                    ResourceConstants.CLIMATE_FAN_SPEED_END));
        } else {
            view.setBackground(Util.getDrawableResource(getContext(),
                    ResourceConstants.CLIMATE_FAN_SPEED_NORMAL_SELECTED));
        }
        return view;
    }

    /**
     * @brief Create and return segment default view
     * @param index : index of the segment
     * @param isEnabled : Enabled status
     * @return view : default view
     */
    private View getDefaultView(int index, boolean isEnabled) {
        View view = LayoutInflater.from(mContext)
                .inflate(R.layout.default_button_view, null, false);
        TextView textView = view.findViewById(R.id.index);
        textView.setEnabled(isEnabled);
        view.setTag(index);
        if (mIsAutoMode) {
            textView.setText("");
        } else {
            textView.setText(String.format("%s", index));
        }
        if (index == START_INDEX) {
            view.setBackground(Util.getDrawableResource(getContext(),
                    ResourceConstants.CLIMATE_FAN_SPEED));
        } else if (index == mWeightSum) {
            view.setBackground(Util.getDrawableResource(getContext(),
                    ResourceConstants.CLIMATE_FAN_SPEED_END));
        } else {
            view.setBackground(Util.getDrawableResource(getContext(),
                    ResourceConstants.CLIMATE_FAN_SPEED_NORMAL_SELECTED));
        }
        return view;
    }

    /**
     * @brief Method to calculate the distance.
     * @param x1 Initial X position
     * @param y1 Initial Y position.
     * @param x2 final X position.
     * @param y2 final Y position.
     * @return calculate distance.
     */
    private float distance(float x1, float y1, float x2, float y2) {
        double dx = (double) x1 - (double) x2;
        double dy = (double) y1 - (double) y2;
        float distanceInPx = (float) Math.sqrt(dx * dx + dy * dy);
        return pxToDp(distanceInPx);
    }

    /**
     * @brief Method to convert Px value to Dp.
     * @param px Current px value.
     * @return converted value.
     */
    private float pxToDp(float px) {
        return px / mContext.getResources().getDisplayMetrics().density;
    }
}
