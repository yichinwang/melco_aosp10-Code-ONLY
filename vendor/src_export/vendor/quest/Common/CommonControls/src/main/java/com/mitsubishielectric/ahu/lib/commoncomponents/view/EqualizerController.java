package com.mitsubishielectric.ahu.lib.commoncomponents.view;

import static com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants.AUDIO_SETTING_EQL_MAX;
import static com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants.AUDIO_SETTING_MIN;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Point;
import android.graphics.Rect;
import android.os.Build;
import android.os.Handler;
import android.util.AttributeSet;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;

import com.mitsubishielectric.ahu.lib.commoncomponents.R;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;



public class EqualizerController extends LinearLayout implements View.OnTouchListener {

    /**
     * Instance to store the center position
     */
    private static final int CENTER_POSITION = 9;

    /**
     * Instance to store the last known view
     * while dragging
     */
    private int mLastKnownViewId;

    /**
     * Instance to store the context
     */
    private Context mContext;

    /**
     * array to all image views id
     */
    private int[] mImageId;

    /**
     * View to store the main layout
     */
    private View mView;

    /**
     * array list to all image views
     */
    private ArrayList<ImageView> mImageViews;

    /**
     * to store the initial selected position
     */
    private int mSelectedPosition = CENTER_POSITION;

    /**
     * Image view instance
     */
    private ImageView mImageView;

    /**
     * EqualizerController view instance
     */
    private View mRootView;

    /**
     * Instance of the EqualizerInteractionListener.
     */
    private EqualizerInteractionListener mEqualizerInteractionListener;

    /**
     * Equalizer value to return
     */
    private int mEqualizerValue = 0;

    /**
     * Boolean value to identify action move
     */
    private boolean mIsMovingOverViews = false;

    /**
     * Handler to handle long press
     */
    private Handler mRepeatUpdateHandler = new Handler();

    /**
     * Boolean to identify auto increment
     */
    private boolean mAutoIncrement = false;

    /**
     * Boolean to identify auto increment
     */
    private boolean mAutoDecrement = false;

    /**
     * Auto update delay time out
     */
    private long mAutoUpdateDelay = 200;

    /**
     * Touch area instance
     */
    private LinearLayout mTouchAreaLayout;

    /**
     * boolean value to check touch move outside of toucharea
     */
    private boolean mIsMovedOutsideOfTouchArea = false;
    /**
     * Auto update start delay time
     */
    private long mAutoUpdateHandelerDelay = 500;
    /**
     * rect of increase button
     */
    private Rect mIncreaseRect;
    /**
     * rect of decrease button
     */
    private Rect mDecreaseRect;

    /**
     * Runnable to do auto increment / decrement
     */
    private Runnable mRepeatUpdater = new Runnable() {
        @Override
        public void run() {
            if (mAutoIncrement) {
                increaseButtonHandle();
                mRepeatUpdateHandler.postDelayed(this, mAutoUpdateDelay);
            } else {
                if (mAutoDecrement) {
                    decreaseButtonHandle();
                    mRepeatUpdateHandler.postDelayed(this, mAutoUpdateDelay);
                }
            }
        }
    };

    /**
     * Default constructor
     */
    public EqualizerController(Context context) {
        super(context);
        TraceLog.entryLog();
        mRootView = this;
        init(context);
    }

    /**
     * Default constructor
     */
    public EqualizerController(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        TraceLog.entryLog();
        mRootView = this;
        init(context);
        TraceLog.exitLog();
    }

    /**
     * Default constructor
     */
    public EqualizerController(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        TraceLog.entryLog();
        mRootView = this;
        init(context);
        TraceLog.exitLog();
    }

    /**
     * Default constructor
     */
    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    public EqualizerController(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        TraceLog.entryLog();
        mRootView = this;
        init(context);
        TraceLog.exitLog();
    }

    /**
     * @param context : context
     * @brief : method to initialize the EqualizerController
     */
    private void init(Context context) {
        TraceLog.entryLog();
        mContext = context;
        setupId();
        initEqualizerView();
        TraceLog.exitLog();
    }

    /**
     * @param mEqualizerInteractionListener callback.
     * @brief method to add callback value change listener.
     */
    public void addValueChangeListener(EqualizerInteractionListener mEqualizerInteractionListener) {
        TraceLog.entryLog();
        this.mEqualizerInteractionListener = mEqualizerInteractionListener;
        TraceLog.exitLog();
    }

    /**
     * @brief : method to initialize the Image view ids
     */
    private void setupId() {
        TraceLog.entryLog();
        mImageId = new int[]{R.id.iv_one, R.id.iv_two, R.id.iv_three, R.id.iv_four,
                                R.id.iv_five, R.id.iv_six, R.id.iv_seven, R.id.iv_eight,
                                R.id.iv_nine, 0, R.id.iv_ten, R.id.iv_eleven, R.id.iv_twelve,
                                R.id.iv_thirteen, R.id.iv_fourteen, R.id.iv_fifteen, R.id.iv_sixteen,
                                R.id.iv_seventeen, R.id.iv_eighteen};
        TraceLog.exitLog();
    }

    /**
     * @brief : method to initialize the image view and set touch listener
     */
    private void initViews() {
        TraceLog.entryLog();
        mImageViews = new ArrayList<>();
        for (int i = 0; i < mImageId.length; i++) {
            ImageView imageView = mView.findViewById(mImageId[i]);
            mImageViews.add(imageView);
        }
        for (int i = 0; i < mImageViews.size(); i++) {
            if (i != CENTER_POSITION) {
                mImageViews.get(i).setBackgroundColor(mContext.getResources()
                        .getColor(hmi.common.resources.R.color.color_master_equalizer_active_bar));
                mImageViews.get(i).setOnTouchListener(this);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief : method to handle increase button click
     */
    private void increaseButtonHandle() {
        TraceLog.entryLog();
        if (mSelectedPosition > CENTER_POSITION) {
            mImageView = mView.findViewById(mImageId[mSelectedPosition]);
            if (mImageView != null) {
                mImageView.setBackgroundColor(mContext.getResources()
                        .getColor(hmi.common.resources.R.color.color_master_equalizer_active_bar));
                if (mSelectedPosition == CENTER_POSITION + 1) {
                    mEqualizerValue = 0;
                }
                mEqualizerValue = Integer.parseInt(mImageView.getTag().toString()) + 1;
            }
            --mSelectedPosition;
            ImageView decrease = mView.findViewById(R.id.iv_decrement_value);
            decrease.setImageDrawable(mContext.getResources()
                    .getDrawable(hmi.common.resources.R.drawable.ic_minus_40, null));
            decrease.setBackground(mContext.getResources()
                    .getDrawable(hmi.common.resources.R.drawable.app_bt_2_bg, null));
        } else if (mSelectedPosition < CENTER_POSITION && mSelectedPosition - 1 >= 0) {
            --mSelectedPosition;
            for (int j = CENTER_POSITION; j >= mSelectedPosition; j--) {
                mImageView = mView.findViewById(mImageId[j]);
                if (mImageView != null) {
                    mImageView.setBackgroundColor(mContext.getResources()
                            .getColor(hmi.common.resources.R.color.color_master_equalizer_selected_bar));
                    mEqualizerValue = Integer.parseInt(mImageView.getTag().toString());
                }
            }
            ImageView increase = mView.findViewById(R.id.iv_increment_value);
            if (mSelectedPosition == AUDIO_SETTING_MIN) {
                increase.setImageDrawable(mContext.getResources()
                        .getDrawable(hmi.common.resources.R.drawable.ic_plus_disabled_40, null));
                increase.setBackground(mContext.getResources()
                        .getDrawable(hmi.common.resources.R.drawable.app_bt_2_bg_disabled, null));
            } else {
                increase.setImageDrawable(mContext.getResources()
                        .getDrawable(hmi.common.resources.R.drawable.ic_plus_40, null));
                increase.setBackground(mContext.getResources()
                        .getDrawable(hmi.common.resources.R.drawable.app_bt_2_bg, null));
            }
        } else if (mSelectedPosition == CENTER_POSITION) {
            --mSelectedPosition;
            mImageView = mView.findViewById(mImageId[mSelectedPosition]);
            if (mImageView != null) {
                mImageView.setBackgroundColor(mContext.getResources()
                        .getColor(hmi.common.resources.R.color.color_master_equalizer_selected_bar));
                mEqualizerValue = Integer.parseInt(mImageView.getTag().toString());
            }
        } else {
            TraceLog.log(Log.INFO, CommonControlConstants.TAG, "No selection");
        }
        if (mEqualizerInteractionListener != null) {
            mEqualizerInteractionListener.onValueChange(mEqualizerValue, mRootView);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief : method to handle decrease button click
     */
    private void decreaseButtonHandle() {
        TraceLog.entryLog();
        if (mSelectedPosition > CENTER_POSITION && mSelectedPosition + 1 < 19) {
            ++mSelectedPosition;
            for (int j = CENTER_POSITION + 1; j <= mSelectedPosition; j++) {
                mImageView = mView.findViewById(mImageId[j]);
                if (mImageView != null) {
                    mImageView.setBackgroundColor(mContext.getResources()
                            .getColor(hmi.common.resources.R.color.color_master_equalizer_selected_bar));
                    mEqualizerValue = Integer.parseInt(mImageView.getTag().toString());
                    ImageView decrease = mView.findViewById(R.id.iv_decrement_value);
                    if (mSelectedPosition == AUDIO_SETTING_EQL_MAX) {
                        decrease.setImageDrawable(mContext.getResources()
                                .getDrawable(hmi.common.resources.R.drawable.ic_minus_disabled_40, null));
                        decrease.setBackground(mContext.getResources()
                                .getDrawable(hmi.common.resources.R.drawable.app_bt_2_bg_disabled, null));
                    } else {
                        decrease.setImageDrawable(mContext.getResources()
                                .getDrawable(hmi.common.resources.R.drawable.ic_minus_40, null));
                        decrease.setBackground(mContext.getResources()
                                .getDrawable(hmi.common.resources.R.drawable.app_bt_2_bg, null));
                    }
                }
            }
        } else if (mSelectedPosition < CENTER_POSITION) {
            mImageView = mView.findViewById(mImageId[mSelectedPosition]);
            if (mImageView != null) {
                mImageView.setBackgroundColor(mContext.getResources()
                        .getColor(hmi.common.resources.R.color.color_master_equalizer_active_bar));
                if (mSelectedPosition == CENTER_POSITION - 1) {
                    mEqualizerValue = 0;
                }
                mEqualizerValue = Integer.parseInt(mImageView.getTag().toString()) - 1;
            }
            ++mSelectedPosition;
            ImageView increase = mView.findViewById(R.id.iv_increment_value);
            increase.setImageDrawable(mContext.getResources()
                    .getDrawable(hmi.common.resources.R.drawable.ic_plus_40, null));
            increase.setBackground(mContext.getResources()
                    .getDrawable(hmi.common.resources.R.drawable.app_bt_2_bg, null));
        } else {
            if (mSelectedPosition == CENTER_POSITION) {
                ++mSelectedPosition;
                mImageView = mView.findViewById(mImageId[mSelectedPosition]);
                if (mImageView != null) {
                    mImageView.setBackgroundColor(mContext.getResources()
                            .getColor(hmi.common.resources.R.color.color_master_equalizer_selected_bar));
                    mEqualizerValue = Integer.parseInt(mImageView.getTag().toString());
                }
            }
        }
        if (mEqualizerInteractionListener != null) {
            mEqualizerInteractionListener.onValueChange(mEqualizerValue, mRootView);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief : method to inflate the view and initialize the component
     */
    @SuppressLint("ClickableViewAccessibility")
    private void initEqualizerView() {
        TraceLog.entryLog();
        LayoutInflater mInflater = (LayoutInflater) mContext.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        mView = mInflater.inflate(R.layout.equilizer_controller, null);
        mTouchAreaLayout = mView.findViewById(R.id.touch_area);
        ImageView increase = mView.findViewById(R.id.iv_increment_value);
        ImageView decrease = mView.findViewById(R.id.iv_decrement_value);
        increase.setImageDrawable(mContext.getResources()
                .getDrawable(hmi.common.resources.R.drawable.ic_plus_40, null));
        increase.setBackground(mContext.getResources()
                .getDrawable(hmi.common.resources.R.drawable.app_bt_2_bg, null));
        decrease.setImageDrawable(mContext.getResources()
                .getDrawable(hmi.common.resources.R.drawable.ic_minus_40, null));
        decrease.setBackground(mContext.getResources()
                .getDrawable(hmi.common.resources.R.drawable.app_bt_2_bg, null));
        View viewCenter = mView.findViewById(R.id.view_center);
        viewCenter.setBackgroundColor(mContext.getResources()
                .getColor(hmi.common.resources.R.color.color_master_equalizer_central_bar));
        viewCenter.setOnTouchListener(new OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent motionEvent) {
                if (motionEvent.getAction() == MotionEvent.ACTION_UP) {
                    resetAllViews();
                    if (mEqualizerInteractionListener != null) {
                        mEqualizerInteractionListener.onValueChange(0, mRootView);
                        mSelectedPosition = CENTER_POSITION;
                    }
                }
                return true;
            }
        });
        initViews();
        increase.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                increaseButtonHandle();
            }
        });
        increase.setOnTouchListener(new OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        // Construct a rect of the view's bounds
                        mIncreaseRect = new Rect(v.getLeft(), v.getTop(), v.getRight(), v.getBottom());
                        mAutoIncrement = true;
                        mRepeatUpdateHandler.postDelayed(mRepeatUpdater, mAutoUpdateHandelerDelay);
                        break;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        mAutoIncrement = false;
                        mRepeatUpdateHandler.removeCallbacks(mRepeatUpdater);
                        break;
                    case MotionEvent.ACTION_MOVE:
                        if (!mIncreaseRect.contains(v.getLeft() + (int) event.getX(), v.getTop() + (int) event.getY())) {
                            mRepeatUpdateHandler.removeCallbacks(mRepeatUpdater);
                        }
                        break;
                    default:
                        break;
                }
                if (mSelectedPosition == AUDIO_SETTING_MIN) {
                    mEqualizerInteractionListener.onTouchEventAction(false);
                } else {
                    mEqualizerInteractionListener.onTouchEventAction(true);
                }
                return false;
            }
        });
        decrease.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                decreaseButtonHandle();
            }
        });
        decrease.setOnTouchListener(new OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        // Construct a rect of the view's bounds
                        mDecreaseRect = new Rect(v.getLeft(), v.getTop(), v.getRight(), v.getBottom());
                        mAutoDecrement = true;
                        mRepeatUpdateHandler.postDelayed(mRepeatUpdater, mAutoUpdateHandelerDelay);
                        break;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        mAutoDecrement = false;
                        mRepeatUpdateHandler.removeCallbacks(mRepeatUpdater);
                        break;
                    case MotionEvent.ACTION_MOVE:
                        if (!mDecreaseRect.contains(v.getLeft() + (int) event.getX(), v.getTop() + (int) event.getY())) {
                            mRepeatUpdateHandler.removeCallbacks(mRepeatUpdater);
                        }
                        break;
                    default:
                        break;
                }
                mEqualizerInteractionListener.onTouchEventAction(mSelectedPosition != AUDIO_SETTING_EQL_MAX);
                return false;
            }
        });
        removeAllViews();
        addView(mView);
        TraceLog.exitLog();
    }

    private void resetAllViews() {
        TraceLog.entryLog();
        for (int k = 0; k < mImageId.length; k++) {
            mImageView = mView.findViewById(mImageId[k]);
            if (mImageView != null) {
                mImageView.setBackgroundColor(mContext.getResources()
                        .getColor(hmi.common.resources.R.color.color_master_equalizer_active_bar));
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @param value : progress value rang from 9 to -9
     * @brief : method to set the progress.
     */
    public void setEqualizerValue(int value) {
        if (value >= CommonControlConstants.INDEX_ZERO && value <= CENTER_POSITION) {
            setBackground(mImageId[CENTER_POSITION - value]);
        } else {
            if (value < CENTER_POSITION && value >= (CommonControlConstants.INDEX_ZERO - CENTER_POSITION)) {
                setBackground(mImageId[CENTER_POSITION + Math.abs(value)]);
            }
        }
    }

    /**
     * @param selectedId : selected image view id
     * @brief : method to handle background change based on the selection
     */
    private void setBackground(int selectedId) {
        TraceLog.entryLog();
        resetAllViews();
        if (selectedId == mImageId[CENTER_POSITION]) {
            resetAllViews();
            mEqualizerValue = 0;
        } else {
            for (int i = 0; i < mImageId.length; i++) {
                if (mImageId[i] == selectedId) {
                    mSelectedPosition = i;
                    if (i > CENTER_POSITION) {
                        for (int j = CENTER_POSITION + 1; j <= i; j++) {
                            mImageView = mView.findViewById(mImageId[j]);
                            if (mImageView != null) {
                                mImageView.setBackgroundColor(mContext.getResources()
                                        .getColor(hmi.common.resources.R.color.color_master_equalizer_selected_bar));
                                mEqualizerValue = Integer.parseInt(mImageView.getTag().toString());
                            }
                            ImageView decrease = mView.findViewById(R.id.iv_decrement_value);
                            ImageView increase = mView.findViewById(R.id.iv_increment_value);

                            if (mSelectedPosition == AUDIO_SETTING_EQL_MAX) {
                                decrease.setImageDrawable(mContext.getResources()
                                        .getDrawable(hmi.common.resources.R.drawable.ic_minus_disabled_40, null));
                                decrease.setBackground(mContext.getResources()
                                        .getDrawable(hmi.common.resources.R.drawable.app_bt_2_bg_disabled, null));
                            } else {
                                decrease.setImageDrawable(mContext.getResources()
                                        .getDrawable(hmi.common.resources.R.drawable.ic_minus_40, null));
                                decrease.setBackground(mContext.getResources()
                                        .getDrawable(hmi.common.resources.R.drawable.app_bt_2_bg, null));
                            }
                            increase.setImageDrawable(mContext.getResources()
                                    .getDrawable(hmi.common.resources.R.drawable.ic_plus_40, null));
                            increase.setBackground(mContext.getResources()
                                    .getDrawable(hmi.common.resources.R.drawable.app_bt_2_bg, null));
                        }
                    } else if (i < CENTER_POSITION) {
                        for (int j = CENTER_POSITION; j >= i; j--) {
                            mImageView = mView.findViewById(mImageId[j]);
                            if (mImageView != null) {
                                mImageView.setBackgroundColor(mContext.getResources()
                                        .getColor(hmi.common.resources.R.color.color_master_equalizer_selected_bar));
                                mEqualizerValue = Integer.parseInt(mImageView.getTag().toString());
                            }
                        }
                        ImageView increase = mView.findViewById(R.id.iv_increment_value);
                        ImageView decrease = mView.findViewById(R.id.iv_decrement_value);
                        if (mSelectedPosition == AUDIO_SETTING_MIN) {
                            increase.setImageDrawable(mContext.getResources()
                                    .getDrawable(hmi.common.resources.R.drawable.ic_plus_disabled_40, null));
                            increase.setBackground(mContext.getResources()
                                    .getDrawable(hmi.common.resources.R.drawable.app_bt_2_bg_disabled, null));
                        } else {
                            increase.setImageDrawable(mContext.getResources()
                                    .getDrawable(hmi.common.resources.R.drawable.ic_plus_40, null));
                            increase.setBackground(mContext.getResources()
                                    .getDrawable(hmi.common.resources.R.drawable.app_bt_2_bg, null));
                        }
                        decrease.setImageDrawable(mContext.getResources()
                                .getDrawable(hmi.common.resources.R.drawable.ic_minus_40, null));
                        decrease.setBackground(mContext.getResources()
                                .getDrawable(hmi.common.resources.R.drawable.app_bt_2_bg, null));
                    } else {
                        TraceLog.log(Log.INFO, CommonControlConstants.TAG, "No selection");
                    }
                }
            }
        }
        if (mEqualizerInteractionListener != null) {
            mEqualizerInteractionListener.onValueChange(mEqualizerValue, mRootView);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief : method to handle Touch listener
     * @deprecated : method is deprecated
     */
    @Deprecated
    private void onTouchHandler(View view) {
        TraceLog.entryLog();
        for (int i = 0; i < mImageId.length; i++) {
            if (view.getId() == mImageId[i]) {
                setBackground(mImageId[i]);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @param viewId : id of the view to perform touch
     * @brief : method to handle Touch listener
     */
    private void onTouchHandler(int viewId) {
        TraceLog.entryLog();
        for (int i = 0; i < mImageId.length; i++) {
            if (viewId == mImageId[i]) {
                setBackground(mImageId[i]);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @param x : x vale of the view location.
     * @param y : y value of the view location.
     * @return : id of the view were drag stop.
     * @brief : Method to check view position.
     */
    private int isViewInBounds(int x, int y) {
        TraceLog.entryLog();
        int viewId = CommonControlConstants.INVALID_PAGE;
        Rect outRect = new Rect();
        int[] location = new int[2];
        for (int i = 0; i < mImageViews.size(); i++) {
            if (i != CENTER_POSITION) {
                mImageViews.get(i).getDrawingRect(outRect);
                mImageViews.get(i).getLocationOnScreen(location);
                outRect.offset(location[0], location[1]);
                if (outRect.contains(x, y)) {
                    viewId = mImageViews.get(i).getId();
                }
            }
        }
        TraceLog.exitLog();
        return viewId;
    }

    /**
     * @brief This method find x and y points of a view
     * @param view : view.
     * @return point : points of view.
     */
    public Point getCoordinateOfView(View view) {
        int[] location = new int[2];
        view.getLocationInWindow(location);
        int x = location[0];
        int y = location[1];
        return new Point(x, y);
    }

    /**
     * @brief Method called when a touch event is dispatched to a view.
     * @param view : view of the touch event.
     * @param event : touch event associated with the view.
     * @return boolean : True if the listener has consumed the event, false otherwise.
     */
    @Override
    public boolean onTouch(View view, MotionEvent event) {
        TraceLog.entryLog();
        Point touchAreaLayoutPoints = getCoordinateOfView(mTouchAreaLayout);
        int touchAreaWidth = (touchAreaLayoutPoints.x + mTouchAreaLayout.getWidth());
        int touchAreaHeight = (touchAreaLayoutPoints.y + mTouchAreaLayout.getHeight());

        int x = (int) event.getRawX();
        int y = (int) event.getRawY();
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                if (mIsMovingOverViews) {
                    mIsMovingOverViews = false;
                    onTouchHandler(mLastKnownViewId);
                }
                int viewId = isViewInBounds(x, y);
                if (viewId == view.getId()) {
                    onTouchHandler(view.getId());
                } else {
                    onTouchHandler(viewId);
                }
                mIsMovedOutsideOfTouchArea = false;
                break;
            case MotionEvent.ACTION_MOVE:
                mIsMovingOverViews = true;
                //Checking touch going outside of touch area.
                if (touchAreaLayoutPoints.x >= event.getRawX()
                        || event.getRawX() >= touchAreaWidth
                        || touchAreaLayoutPoints.y >= event.getRawY() || event.getRawY() >= touchAreaHeight) {
                    mIsMovedOutsideOfTouchArea = true;
                }
                if (!mIsMovedOutsideOfTouchArea) {
                    viewId = isViewInBounds(x, y);
                    onTouchHandler(viewId);
                    if (viewId != -1) {
                        mLastKnownViewId = viewId;
                    }
                }
                break;
            case MotionEvent.ACTION_UP:
                mIsMovedOutsideOfTouchArea = false;
                break;
            case MotionEvent.ACTION_CANCEL:
                mIsMovedOutsideOfTouchArea = false;
                break;
            default:
                break;
        }
        TraceLog.exitLog();
        return true;
    }

    /**
     * @brief : Interface for notify the value change
     */
    public interface EqualizerInteractionListener {

        /**
         * @brief : method to notify the value change
         * @param value : equalizer changed value
         * @param view  : current view
         */
        void onValueChange(int value, View view);

        /**
         * @brief : method to notify the onTouch event
         * @param status : onTouch event status
         */
        void onTouchEventAction(boolean status);
    }
}







