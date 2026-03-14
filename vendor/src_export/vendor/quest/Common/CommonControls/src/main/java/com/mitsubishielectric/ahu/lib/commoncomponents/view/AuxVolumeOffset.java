package com.mitsubishielectric.ahu.lib.commoncomponents.view;

import static com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants.AUDIO_SETTING_AUX_MAX;
import static com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants.AUDIO_SETTING_MIN;

import android.content.Context;
import android.graphics.Rect;
import android.os.Build;

import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;

import com.mitsubishielectric.ahu.lib.commoncomponents.R;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;


public class AuxVolumeOffset extends LinearLayout implements View.OnTouchListener {

    /**
     * Instance to store the center position
     */
    private static final int CENTER_POSITION = 3;

    /**
     * LayoutInflater
     */
    private LayoutInflater mInflater;

    /**
     * Image view instance
     */
    private ImageView mImageView;

    /**
     * Instance to store the context
     */
    private Context mContext;

    /**
     * View to store the main layout
     */
    private View mView;

    /**
     * to store the initial selected position
     */
    private int mSelectedPosition = CENTER_POSITION;

    /**
     * array to all image views id
     */
    private int[] mImageId;

    /**
     * Equalizer value to return
     */
    private int mOffsetValue = 0;

    /**
     * array list to store all image views
     */
    private ArrayList<ImageView> mImageViews;

    /**
     * Instance to check the move over image views
     */
    private boolean mIsMovingOverViews = false;

    /**
     * Instance to store the last known view id while moving over image views
     */
    private int mLastKnownViewId;

    /**
     * Instance to hold the value change listener interface
     */
    private AuxOffsetValueIntegrationListener mAuxOffsetValueIntegrationListener;

    /**
     * Constructor
     */
    public AuxVolumeOffset(Context context) {
        super(context);
        TraceLog.entryLog();
        init(context);
        TraceLog.exitLog();
    }

    /**
     * Constructor
     */
    public AuxVolumeOffset(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        TraceLog.entryLog();
        init(context);
        TraceLog.exitLog();
    }

    /**
     * Constructor
     */
    public AuxVolumeOffset(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        TraceLog.entryLog();
        init(context);
        TraceLog.exitLog();
    }

    /**
     * Constructor
     */
    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    public AuxVolumeOffset(Context context, @Nullable AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        TraceLog.entryLog();
        init(context);
        TraceLog.exitLog();
    }

    /**
     * @param context : context
     * @brief : method start the initialization
     */
    private void init(Context context) {
        TraceLog.entryLog();
        mContext = context;
        setupIds();
        initAuxOffset();
        TraceLog.exitLog();
    }

    /**
     * @brief : method to initialize the view
     */
    private void initAuxOffset() {
        TraceLog.entryLog();
        mInflater = (LayoutInflater) mContext.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        mView = mInflater.inflate(R.layout.aux_volume_ofset, null);
        initViews();

        ImageView ivAdd = mView.findViewById(R.id.iv_increment_value);

        ivAdd.setImageDrawable(mContext.getResources()
                .getDrawable(hmi.common.resources.R.drawable.ic_plus_56, null));
        ivAdd.setBackground(mContext.getResources()
                .getDrawable(hmi.common.resources.R.drawable.volume_bar_bt_bg, null));

        ImageView ivMinus = mView.findViewById(R.id.iv_decrement_value);
        ivMinus.setImageDrawable(mContext.getResources()
                .getDrawable(hmi.common.resources.R.drawable.ic_minus_56, null));
        ivMinus.setBackground(mContext.getResources()
                .getDrawable(hmi.common.resources.R.drawable.volume_bar_bt_bg, null));


        ivAdd.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                incrementButtonHandler();
            }
        });
        ivAdd.setOnTouchListener(new OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                if (mSelectedPosition == AUDIO_SETTING_AUX_MAX) {
                    mAuxOffsetValueIntegrationListener.onTouchEventAction(false);
                } else {
                    mAuxOffsetValueIntegrationListener.onTouchEventAction(true);
                }
                return false;
            }

        });
        ivMinus.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                decrementButtonHandler();
            }
        });
        ivMinus.setOnTouchListener(new OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                if (mSelectedPosition == AUDIO_SETTING_MIN) {
                    mAuxOffsetValueIntegrationListener.onTouchEventAction(false);
                } else {
                    mAuxOffsetValueIntegrationListener.onTouchEventAction(true);
                }
                return false;
            }
        });

        removeAllViews();
        addView(mView);
        TraceLog.exitLog();
    }

    /**
     * @param auxOffsetValueIntegrationListener callback.
     * @brief method to add callback value change listener.
     */
    public void addValueChangeListener(AuxOffsetValueIntegrationListener auxOffsetValueIntegrationListener) {
        TraceLog.entryLog();
        this.mAuxOffsetValueIntegrationListener = auxOffsetValueIntegrationListener;
        TraceLog.exitLog();
    }

    /**
     * @brie : method to handle the minus button press
     */
    private void decrementButtonHandler() {
        TraceLog.entryLog();
        if (mSelectedPosition == CENTER_POSITION) {
            selectedPositionCheck(0);
        } else if (mSelectedPosition < CENTER_POSITION && mSelectedPosition - 1 >= 0) {
            selectedPositionCheck(0);
            ImageView ivMinus = mView.findViewById(R.id.iv_decrement_value);
            if (mSelectedPosition == AUDIO_SETTING_MIN) {
                ivMinus.setImageDrawable(mContext.getResources()
                        .getDrawable(hmi.common.resources.R.drawable.ic_minus_disabled_56, null));
                ivMinus.setBackground(mContext.getResources()
                        .getDrawable(hmi.common.resources.R.drawable.volume_bar_bt_bg_disabled, null));
            } else {
                ivMinus.setImageDrawable(mContext.getResources()
                        .getDrawable(hmi.common.resources.R.drawable.ic_minus_56, null));
                ivMinus.setBackground(mContext.getResources()
                        .getDrawable(hmi.common.resources.R.drawable.volume_bar_bt_bg, null));
            }
        } else {
            if (mSelectedPosition > CENTER_POSITION && mSelectedPosition < mImageId.length) {
                mImageViews.get(mSelectedPosition).setSelected(false);
                mOffsetValue = Integer.parseInt(mImageViews.get(mSelectedPosition).getTag().toString()) - 1;
                mSelectedPosition--;
            }
            ImageView ivAdd = mView.findViewById(R.id.iv_increment_value);
            ivAdd.setImageDrawable(mContext.getResources()
                    .getDrawable(hmi.common.resources.R.drawable.ic_plus_56, null));
            ivAdd.setBackground(mContext.getResources()
                    .getDrawable(hmi.common.resources.R.drawable.volume_bar_bt_bg, null));
        }

        if (mAuxOffsetValueIntegrationListener != null) {
            mAuxOffsetValueIntegrationListener.onOffsetValueChange(mOffsetValue);
        }
        TraceLog.exitLog();
    }

    /**
     * @brie : method to handle the plus button press
     */
    private void incrementButtonHandler() {
        TraceLog.entryLog();
        if (mSelectedPosition == CENTER_POSITION) {
            selectedPositionCheck(1);
        } else if (mSelectedPosition > CENTER_POSITION && mSelectedPosition + 1 < mImageId.length) {
            selectedPositionCheck(1);
            ImageView ivAdd = mView.findViewById(R.id.iv_increment_value);
            if (mSelectedPosition == AUDIO_SETTING_AUX_MAX) {
                ivAdd.setImageDrawable(mContext.getResources()
                        .getDrawable(hmi.common.resources.R.drawable.ic_plus_disabled_56, null));
                ivAdd.setBackground(mContext.getResources()
                        .getDrawable(hmi.common.resources.R.drawable.volume_bar_bt_bg_disabled, null));

            } else {
                ivAdd.setImageDrawable(mContext.getResources()
                        .getDrawable(hmi.common.resources.R.drawable.ic_plus_56, null));
                ivAdd.setBackground(mContext.getResources()
                        .getDrawable(hmi.common.resources.R.drawable.volume_bar_bt_bg, null));
            }
        } else {
            if (mSelectedPosition < CENTER_POSITION) {
                mImageViews.get(mSelectedPosition).setSelected(false);
                mOffsetValue = Integer.parseInt(mImageViews.get(mSelectedPosition).getTag().toString()) + 1;
                mSelectedPosition++;
            }
            ImageView ivMinus = mView.findViewById(R.id.iv_decrement_value);
            ivMinus.setImageDrawable(mContext.getResources()
                    .getDrawable(hmi.common.resources.R.drawable.ic_minus_56, null));
            ivMinus.setBackground(mContext.getResources()
                    .getDrawable(hmi.common.resources.R.drawable.volume_bar_bt_bg, null));
        }

        if (mAuxOffsetValueIntegrationListener != null) {
            mAuxOffsetValueIntegrationListener.onOffsetValueChange(mOffsetValue);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief : method to handle the button selected position
     */

    private void selectedPositionCheck(int flag) {
        if (flag == 0) {
            mSelectedPosition--;
        } else {
            mSelectedPosition++;
        }
        mImageViews.get(mSelectedPosition).setSelected(true);
        mOffsetValue = Integer.parseInt(mImageViews.get(mSelectedPosition).getTag().toString());
    }



    /**
     * @brief : method to setup the ids of all views
     */
    private void setupIds() {
        TraceLog.entryLog();
        mImageId = new int[]{R.id.iv_aux_offset_btn_one, R.id.iv_aux_offset_btn_two,
            R.id.iv_aux_offset_btn_three, R.id.iv_aux_offset_btn_divider, R.id.iv_aux_offset_btn_four,
            R.id.iv_aux_offset_btn_five, R.id.iv_aux_offset_btn_six};
        TraceLog.exitLog();
    }

    /**
     * @brie : method to initialize the views and click listeners
     */
    private void initViews() {
        TraceLog.entryLog();
        mImageViews = new ArrayList<>();

        for (int i = 0; i < mImageId.length; i++) {
            ImageView imageView = mView.findViewById(mImageId[i]);
            mImageViews.add(imageView);
        }

        for (int i = 0; i < mImageViews.size(); i++) {
            mImageViews.get(i).setBackground(mContext.getResources()
                    .getDrawable(hmi.common.resources.R.drawable.app_bt_2_bg, null));
            mImageViews.get(i).setOnTouchListener(this);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief : method to reset all views
     */
    private void resetViews() {
        TraceLog.entryLog();
        for (int k = 0; k < mImageId.length; k++) {
            mImageView = mView.findViewById(mImageId[k]);
            if (mImageView != null) {
                mImageView.setSelected(false);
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
        int viewId = -1;
        Rect outRect = new Rect();
        int[] location = new int[2];
        for (int i = 0; i < mImageViews.size(); i++) {
            mImageViews.get(i).getDrawingRect(outRect);
            mImageViews.get(i).getLocationOnScreen(location);
            outRect.offset(location[0], location[1]);
            if (outRect.contains(x, y)) {
                viewId = mImageViews.get(i).getId();
            }
        }
        TraceLog.exitLog();
        return viewId;
    }

    /**
     * @brief Method called when a touch event is dispatched to a view.
     * @param view : view of the touch event.
     * @param motionEvent : touch event associated with the view.
     * @return boolean : True if the listener has consumed the event, false otherwise.
     */
    @Override
    public boolean onTouch(View view, MotionEvent motionEvent) {
        TraceLog.entryLog();
        int x = (int) motionEvent.getRawX();
        int y = (int) motionEvent.getRawY();
        int viewId;
        switch (motionEvent.getAction()) {
            case MotionEvent.ACTION_UP:
                if (mIsMovingOverViews) {
                    mIsMovingOverViews = false;
                    onTouchHandler(mLastKnownViewId);
                } else {
                    onTouchHandler(view.getId());
                }
                break;
            case MotionEvent.ACTION_MOVE:
                mIsMovingOverViews = true;
                viewId = isViewInBounds(x, y);
                onTouchHandler(viewId);
                if (viewId != -1) {
                    mLastKnownViewId = viewId;
                }
                break;
            default:
                break;
        }
        TraceLog.exitLog();
        return true;
    }

    /**
     * @brief : method to handle the views touch event
     * @deprecated : deprecated method
     */
    @Deprecated
    private void onTouchHandler(View view) {
        TraceLog.entryLog();
        for (int i = 0; i < mImageId.length; i++) {
            if (view.getId() == mImageId[i]) {
                setBackground(i);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @param viewId : id of the selected View
     * @brief : method to handle the views touch event
     */
    private void onTouchHandler(int viewId) {
        TraceLog.entryLog();
        for (int i = 0; i < mImageId.length; i++) {
            if (viewId == mImageId[i]) {
                setBackground(i);
            }
        }
        TraceLog.exitLog();
    }


    /**
     * @param value : progress value range from 3 to -3
     * @brief : method to set the progress
     */
    public void setOffsetValue(int value) {
        if (value <= CENTER_POSITION && value >= 0 - CENTER_POSITION) {
            setBackground(CENTER_POSITION + value);
        }
    }

    /**
     * @brief : Method to set the background based on the offset selection
     */
    private void setBackground(int selectedId) {
        TraceLog.entryLog();
        mSelectedPosition = selectedId;
        resetViews();
        if (selectedId == CENTER_POSITION) {
            resetViews();
            mOffsetValue = 0;
        } else if (selectedId > CENTER_POSITION) {
            mOffsetValue = Integer.parseInt(mImageViews.get(mSelectedPosition).getTag().toString());
            for (int i = CENTER_POSITION + 1; i <= selectedId; i++) {
                mImageViews.get(i).setSelected(true);
                ImageView ivAdd = mView.findViewById(R.id.iv_increment_value);
                ImageView ivMinus = mView.findViewById(R.id.iv_decrement_value);
                if (mSelectedPosition == AUDIO_SETTING_AUX_MAX) {
                    ivAdd.setImageDrawable(mContext.getResources()
                            .getDrawable(hmi.common.resources.R.drawable.ic_plus_disabled_56, null));
                    ivAdd.setBackground(mContext.getResources()
                            .getDrawable(hmi.common.resources.R.drawable.volume_bar_bt_bg_disabled, null));

                } else {
                    ivAdd.setImageDrawable(mContext.getResources()
                            .getDrawable(hmi.common.resources.R.drawable.ic_plus_56, null));
                    ivAdd.setBackground(mContext.getResources()
                            .getDrawable(hmi.common.resources.R.drawable.volume_bar_bt_bg, null));
                }
                ivMinus.setImageDrawable(mContext.getResources()
                        .getDrawable(hmi.common.resources.R.drawable.ic_minus_56, null));
                ivMinus.setBackground(mContext.getResources()
                        .getDrawable(hmi.common.resources.R.drawable.volume_bar_bt_bg, null));
            }
        } else {
            if (selectedId < CENTER_POSITION) {
                mOffsetValue = Integer.parseInt(mImageViews.get(mSelectedPosition).getTag().toString());
                for (int i = CENTER_POSITION - 1; i >= selectedId; i--) {
                    mImageViews.get(i).setSelected(true);
                    ImageView ivMinus = mView.findViewById(R.id.iv_decrement_value);
                    ImageView ivAdd = mView.findViewById(R.id.iv_increment_value);
                    if (mSelectedPosition == AUDIO_SETTING_MIN) {
                        ivMinus.setImageDrawable(mContext.getResources()
                                .getDrawable(hmi.common.resources.R.drawable.ic_minus_disabled_56, null));
                        ivMinus.setBackground(mContext.getResources()
                                .getDrawable(hmi.common.resources.R.drawable.volume_bar_bt_bg_disabled, null));
                    } else {
                        ivMinus.setImageDrawable(mContext.getResources()
                                .getDrawable(hmi.common.resources.R.drawable.ic_minus_56, null));
                        ivMinus.setBackground(mContext.getResources()
                                .getDrawable(hmi.common.resources.R.drawable.volume_bar_bt_bg, null));
                    }
                    ivAdd.setImageDrawable(mContext.getResources()
                            .getDrawable(hmi.common.resources.R.drawable.ic_plus_56, null));
                    ivAdd.setBackground(mContext.getResources()
                            .getDrawable(hmi.common.resources.R.drawable.volume_bar_bt_bg, null));
                }
            }

        }
        if (mAuxOffsetValueIntegrationListener != null && !mIsMovingOverViews) {
            mAuxOffsetValueIntegrationListener.onOffsetValueChange(mOffsetValue);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief : interface to notify the value change
     */
    public interface AuxOffsetValueIntegrationListener {
        /**
         * @param offsetValue : offset change value
         * @brief : method to notify the value change to user
         */
        void onOffsetValueChange(int offsetValue);

        /**
         * @brief : method to notify the onTouch event
         * @param status : onTouch event status
         */
        void onTouchEventAction(boolean status);
    }
}
