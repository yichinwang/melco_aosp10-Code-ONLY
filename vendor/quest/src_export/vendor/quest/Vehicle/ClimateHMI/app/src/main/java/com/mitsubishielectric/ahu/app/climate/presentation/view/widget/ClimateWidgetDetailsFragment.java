/**
 * @file       ClimateWidgetDetailsFragment.java
 * @brief      ClimateWidgetDetailsFragment class manage to show the climate widget details.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Suresh Kispotta.
 */

package com.mitsubishielectric.ahu.app.climate.presentation.view.widget;

import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.TAG;

import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.mitsubishielectric.ahu.app.climate.ClimateWidgetFragment;
import com.mitsubishielectric.ahu.app.climate.R;
import com.mitsubishielectric.ahu.app.climate.common.components.CustomImageButton;
import com.mitsubishielectric.ahu.app.climate.common.components.CustomImageView;
import com.mitsubishielectric.ahu.app.climate.common.components.CustomLinearLayout;
import com.mitsubishielectric.ahu.app.climate.common.components.CustomTextView;
import com.mitsubishielectric.ahu.app.climate.common.components.ITouchToneListener;
import com.mitsubishielectric.ahu.app.climate.common.components.IUtil;
import com.mitsubishielectric.ahu.app.climate.common.components.Util;
import com.mitsubishielectric.ahu.app.climate.common.components.verticalprogress.VerticalProgress;
import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.app.climate.common.constant.ResourceConstants;
import com.mitsubishielectric.ahu.app.climate.common.constant.ScreenConfig;
import com.mitsubishielectric.ahu.app.climate.presentation.presenter.widget.ClimateWidgetDetailsPresenter;
import com.mitsubishielectric.ahu.app.climate.presentation.presenter.widget.IClimateWidgetDetailsPresenter;
import com.mitsubishielectric.ahu.hmi.common.fragment.MeaaFragment;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @breif Class to load the details page of the Climate widget.
 */

public class ClimateWidgetDetailsFragment extends MeaaFragment implements IClimateWidgetDetailsPage,
        View.OnTouchListener, View.OnClickListener {

    /**
     * Instance of ITouchToneListener
     */
    ITouchToneListener mToneListener;

    /**
     * Instance of Fragment
     */
    Fragment mParentFragment;

    /**
     * Parent view width.
     */
    int mWidth;

    /*
     * Button for Max AC
     */
    private CustomTextView mBtnMaxAc;

    /*
     * Image button for Auto
     */
    private CustomTextView mBtnAutoStatus;

    /*
     * View for Title view
     */
    private CustomTextView mTitleView;

    /*
     * Image button for Auto
     */
    private TextView mLeftTempText;

    /*
     * Image button for Auto
     */
    private TextView mRightTempText;

    /*
     * Image button for Sync
     */
    private CustomTextView mBtnSyncTemp;

    /*
     * View for Air flow to panel
     */
    private CustomLinearLayout mAirflowPanelBg;

    /*
     * View for Air flow to floor
     */
    private CustomLinearLayout mAirflowFloorBg;

    /*
     * View for Air flow defrost
     */
    private CustomLinearLayout mAirflowWindshieldBg;

    /*
     * View for divider
     */
    private View mDivider;

    /**
     * Parent activity context.
     */
    private Context mContext;

    /*
     * Image button for Air flow defrost
     */
    private CustomImageView mBtnAirflowWindshield;

    /*
     * Image button for Air flow to panel/floor
     */
    private CustomImageView mBtnAirPanelFloor;

    /*
     * View for Air flow panel/feet
     */
    private CustomLinearLayout mAirflowPanelFloorBg;

    /*
     * Image button for Air flow to Windshield/Feet
     */
    private CustomImageView mBtnAirWindshieldFloor;

    /*
     * View for Air flow windshield/feet
     */
    private CustomLinearLayout mAirflowWindshieldFloorBg;

    /*
     * Image button for Air flow to panel
     */
    private CustomImageView mBtnAirPanel;

    /*
     * Image button for Air flow to floor
     */
    private CustomImageView mBtnAirFloor;

    /*
     * Image button for Right Temp Up
     */
    private CustomImageButton mBtnRightTempArrowUp;

    /*
     * Image button for Right Temp Down
     */
    private CustomImageButton mBtnRightTempArrowDown;

    /*
     * Image button for Left Temp Up
     */
    private CustomImageButton mBtnLeftTempArrowUp;

    /*
     * Image button for Left Temp Down
     */
    private CustomImageButton mBtnLeftTempArrowDown;

    /**
     * Instance of the progress.
     */
    private VerticalProgress mLeftVerticalProgress;

    /**
     * Instance of the progress.
     */
    private VerticalProgress mRightVerticalProgress;

    /**
     * Instance off the  arrow
     */
    private View mRightTempContainer;

    /**
     * Instance off the  arrow
     */
    private View mLeftTempContainer;

    /*
     * View for Max AC container
     */
    private View mBtnMaxAcContainer;

    /*
     * View for Auto container
     */
    private View mBtnAutoStatusContainer;

    /*
     * View for Sync container
     */
    private View mBtnSyncTempContainer;

    /**
     * Instance of action tracker.
     */
    private boolean mActionDown;

    /**
     * Variable to decide whether its transparent or not.
     */
    private boolean mIsTrnsparent;

    /**
     * Variable to decide whether its transparent or not.
     */
    private ScreenConfig mScreenConfig;

    /**
     * Instance of Util
     */
    private IUtil mUtil;

    /**
     * Instance of LinearLayout
     */
    private LinearLayout mWidgetTitle;

    /**
     * Instance of the LogUtil.
     */
    private LogUtility mLogUtility;

    /**
     * Instance of the IClimateWidgetDetailsPresenter class.
     */
    private IClimateWidgetDetailsPresenter mClimateWidgetDetailsPresenter;

    /**
     * Default constructor.
     */
    public ClimateWidgetDetailsFragment() {
        mScreenConfig = ScreenConfig.getInstance();
        mLogUtility = LogUtility.getLogUtilityInstance(Constants.COMFORT_LOGGER_ID);
        mUtil = Util.getInstance();
    }

    /**
     * @brief Method will get called on create of the fragment on fragment transition or
     *        on activity creation if the fragment is already launched.
     * @param savedInstanceState Activity bundle instance.
     */
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mContext = getContext();
        mClimateWidgetDetailsPresenter
                = new ClimateWidgetDetailsPresenter(this, getContext());

        Bundle bundle = getArguments();
        if (bundle != null) {
            mIsTrnsparent = bundle.getBoolean(Constants.IS_TRANSPARENT);
        }
    }

    /**
     * @brief Method will get called on fragment creation after onCreate method of the fragment.
     * @param inflater Activity inflater.
     * @param container Container for the fragment ot be launched.
     * @return View current fragment view instance.
     */
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container) {
        View view;
        ClimateWidgetFragment climateWidgetFragment = (ClimateWidgetFragment) getParentFragment();
        if (climateWidgetFragment != null) {
            mWidth = climateWidgetFragment.getWidth();
        }

        TraceLog.log(Log.INFO, TAG, "Width = [" + mWidth + "]");
        mLogUtility.debug(Constants.LOG_CLIMATE_HMI_DETAILS_WIDGET_WIDTH, mWidth);
        if (Util.isTenPointOneP(getActivity()) && mWidth == Constants.WIDGET_ONE_FULL_WIDTH_POTRAIT) {
            TraceLog.log(TAG, "layout 25 X 50 ");
            if (mScreenConfig.isWidgetAirflowView()) {
                view = inflater.inflate(R.layout.fragment_climate_widget_airflow_details_50_50,
                        container, false);
            } else {
                view = inflater.inflate(R.layout.fragment_climate_widget_details_50_50,
                        container, false);
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "layout 100 X 50 ");
            mLogUtility.debug(Constants.LOG_CLIMATE_HMI_DETAILS_WIDGET_WIDTH_100_50);
            view = inflater.inflate(mScreenConfig.getClimateMaxWidgetViewId(),
                    container, false);
        }
        return view;
    }

    /**
     * @brief Method will get called on fragment creation after onCreateView  method of the fragment.
     * @param view Current fragment view instance
     * @param savedInstanceState Current activity bundle instance.
     */
    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        TraceLog.entryLog();
        super.onViewCreated(view, savedInstanceState);
        init(view);
        if (mClimateWidgetDetailsPresenter != null) {
            mClimateWidgetDetailsPresenter.initObserver();
        } else {
            TraceLog.log(Log.INFO, TAG, "mClimateWidgetDetailsPresenter is null");
            mLogUtility.debug(Constants.LOG_CLIMATE_HMI_WIDGET_DETAILS_PRESENTER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method will get called on fragment on resume of the fragment.
     *        On onResume method collecting the property adaptability details.
     */
    @Override
    public void onResume() {
        TraceLog.entryLog();
        if (mScreenConfig.getWidgetVisible()) {
            mClimateWidgetDetailsPresenter.updateWidgetVisibilityChanged(true);
        }
        super.onResume();
        if (isAdded()) {
            updateDetails();
            if (mUtil.isPnetArchitecture()) {
                // Set background for icons
                setBackgroundForPnet();
            } else {
                if (mBtnAirflowWindshield != null) {
                    mBtnAirflowWindshield.setImageDrawable(Util.getAirflowWindshieldDrawable(mContext));
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method will get called on fragment on resume of the fragment.
     *        On onResume method collecting the property adaptability details.
     */
    private void updateDetails() {
        if (mClimateWidgetDetailsPresenter != null) {
            mClimateWidgetDetailsPresenter.collectPropertyAvailability();
        }
    }

    /**
     * @brief Method will get called on fragment on resume of the fragment.
     *        On onResume method collecting the property adaptability details.
     */
    public void reUpdateDetails() {
        if (mClimateWidgetDetailsPresenter != null) {
            mClimateWidgetDetailsPresenter.reUpdatePropertyDetails();
        }
    }

    /**
     * @brief Method to init the the fragment page view.
     * @param view Current fragment view instance.
     */
    @Override
    public void init(View view) {
        TraceLog.entryLog();
        try {
            mToneListener = null;
            mParentFragment = getParentFragment();
            mToneListener = (ITouchToneListener) mParentFragment;
            generalView(view);
        } catch (RuntimeException exception) {
            TraceLog.exceptionLog("Exception while initializing the views", exception);
        }

        if (Util.isTenPointOneP(getActivity())
                && mWidth != Constants.WIDGET_ONE_FULL_WIDTH_POTRAIT) {
            TraceLog.log(TAG, "Ten point one P large view layout 100 X 50 ");
            initTenPointOnePLargeView(view);
        } else if (mScreenConfig.isEightPointFour() || mScreenConfig.isTenPointOne()) {
            initWlView(view);
        } else {
            TraceLog.log(TAG, "Screen type is 7 or 10.25");
        }
        TraceLog.exitLog();
    }

    /**
     * @breif general view the image details.
     * @param view Current view.
     */
    private void generalView(View view) {


        mBtnMaxAc = view.findViewById(R.id.widget_button_max_ac);
        mBtnMaxAc.setOnClickListener(this);
        mBtnMaxAc.setOnTouchToneListener(mToneListener);

        mBtnAutoStatus = view.findViewById(R.id.button_auto);
        mBtnAutoStatus.setOnClickListener(this);
        mBtnAutoStatus.setOnTouchToneListener(mToneListener);

        mBtnSyncTemp = view.findViewById(R.id.widget_button_sync);
        mBtnSyncTemp.setOnClickListener(this);
        mBtnSyncTemp.setOnTouchToneListener(mToneListener);

        mAirflowPanelBg = view.findViewById(R.id.li_airflow_panel);
        mAirflowPanelBg.setOnClickListener(this);
        mAirflowPanelBg.setOnTouchToneListener(mToneListener);

        mAirflowFloorBg = view.findViewById(R.id.li_airflow_floor);
        mAirflowFloorBg.setOnClickListener(this);
        mAirflowFloorBg.setOnTouchToneListener(mToneListener);
        if (!mUtil.isPnetArchitecture()) {
            mAirflowWindshieldBg = view.findViewById(R.id.li_airflow_windshield);
            mAirflowWindshieldBg.setOnClickListener(this);
            mAirflowWindshieldBg.setOnTouchToneListener(mToneListener);

            mBtnAirflowWindshield = view.findViewById(R.id.button_airflow_windshield);
            mBtnAirflowWindshield.setOnClickListener(this);
            mBtnAirflowWindshield.setOnTouchToneListener(mToneListener);
        }

        mBtnAirPanel = view.findViewById(R.id.button_air_panel);
        mBtnAirPanel.setOnClickListener(this);
        mBtnAirPanel.setOnTouchToneListener(mToneListener);

        mBtnAirFloor =  view.findViewById(R.id.button_air_floor);
        mBtnAirFloor.setOnClickListener(this);
        mBtnAirFloor.setOnTouchToneListener(mToneListener);


        mTitleView = view.findViewById(R.id.text_widget_title);
        mTitleView.setOnClickListener(this);
        mTitleView.setOnTouchToneListener(mToneListener);
        //CACDF-137479 fix : widget title and bg refresh with activity context
        mWidgetTitle = view.findViewById(R.id.layout_widget_title);
        mWidgetTitle.setBackground(Util.getDrawableResource(getActivity(), ResourceConstants.WIDGET_TITLE_BAKCGROUND));
        mTitleView.setTextColor(Util.getColorResource(getActivity(),
                ResourceConstants.WIDGET_TITLE_TEXTCOLOR));

        /*Checking the airflow view is there or not before initialization. */
        mBtnAirPanelFloor = view.findViewById(R.id.button_air_panel_floor);
        mBtnAirPanelFloor.setOnClickListener(this);
        mBtnAirPanelFloor.setOnTouchToneListener(mToneListener);

        mAirflowPanelFloorBg = view.findViewById(R.id.li_airflow_panel_floor);
        view.findViewById(R.id.li_airflow_panel_floor).setOnClickListener(this);
        mAirflowPanelFloorBg.setOnTouchToneListener(mToneListener);


        mAirflowWindshieldFloorBg = view.findViewById(R.id.li_airflow_windshield_floor);
        view.findViewById(R.id.li_airflow_windshield_floor).setOnClickListener(this);
        mAirflowWindshieldFloorBg.setOnTouchToneListener(mToneListener);

        mBtnAirWindshieldFloor = view.findViewById(R.id.button_air_windshield_feet);
        mBtnAirWindshieldFloor.setOnClickListener(this);
        mBtnAirWindshieldFloor.setOnTouchToneListener(mToneListener);

        mDivider = view.findViewById(R.id.v_divider);
        if (mIsTrnsparent) {
            if (mDivider != null) {
                mDivider.setVisibility(View.GONE);
            }
            if (mScreenConfig.isTenPointOne() || mScreenConfig.isEightPointFour()) {
                mBtnMaxAc.setVisibility(View.GONE);
            } else {
                mBtnMaxAc.setVisibility(View.INVISIBLE);
            }
            mBtnAutoStatus.setVisibility(View.INVISIBLE);
            mBtnSyncTemp.setVisibility(View.INVISIBLE);
        }
    }

    /**
     * @breif Method to init the view related to TenPoint one P large view.
     * @param view Current ot view.
     */
    private void initTenPointOnePLargeView(View view) {
        mRightTempContainer = view.findViewById(R.id.li_automatic_left);
        mLeftTempContainer = view.findViewById(R.id.li_automatic_right);
        mRightTempContainer.setVisibility(View.GONE);
        mLeftTempContainer.setVisibility(View.GONE);
        mLeftTempText = view.findViewById(R.id.text_left_value);
        mRightTempText = view.findViewById(R.id.text_right_value);

        /*
         * Init arrow buttons.*/
        initArrowButton(view);
    }

    /**
     * @breif Method to init the view realted ro Wl and compass.
     * @param view Current ot view.
     */
    private void initWlView(View view) {
        TraceLog.log(Log.INFO, TAG, "initWlView Entry");
        mLogUtility.debug(Constants.LOG_CLIMATE_HMI_INIT_WL_VIEW);
        mRightTempContainer = view.findViewById(R.id.right_temp_container);
        mLeftTempContainer = view.findViewById(R.id.left_temp_container);
        if (mRightTempContainer != null && mLeftTempContainer != null) {
            mRightTempContainer.setVisibility(View.GONE);
            mLeftTempContainer.setVisibility(View.GONE);
        } else {
            TraceLog.log(Log.INFO, TAG, "null reference");
            mLogUtility.debug(Constants.LOG_CLIMATE_HMI_NULL_REFERENCE);
        }

        mBtnMaxAcContainer = view.findViewById(R.id.li_widget_button_max_ac);
        mBtnAutoStatusContainer = view.findViewById(R.id.li_button_auto);
        mBtnSyncTempContainer = view.findViewById(R.id.li_widget_button_sync);

        if (mScreenConfig.isEightPointFour()) {
            mBtnMaxAcContainer.setVisibility(View.GONE);
        }
        if (mScreenConfig.isTenPointOne() || mScreenConfig.isEightPointFour()) {
            View [] views  = {mBtnMaxAcContainer, mBtnAutoStatusContainer, mBtnSyncTempContainer,
                mAirflowPanelBg, mAirflowFloorBg, mAirflowWindshieldBg,
                mAirflowPanelFloorBg, mAirflowWindshieldFloorBg};
            setLongClickListener(views);
        }
        if (mIsTrnsparent) {
            if (mScreenConfig.isEightPointFour()) {
                mBtnSyncTempContainer.setVisibility(View.INVISIBLE);
                mBtnAutoStatusContainer.setVisibility(View.INVISIBLE);
            }
        }
        Drawable drawable = Util.getDrawableResource(getContext(),
                ResourceConstants.IC_TEMP_CONTROL_THUMB_BG);
        int iconWidth = (int) getContext().getResources().getDimension(R.dimen.widget_circle_thumb_image_width);
        int iconHeight = (int) getContext().getResources().getDimension(R.dimen.widget_circle_thumb_image_height);

        mLeftVerticalProgress = view.findViewById(R.id.progressBar_temp_left);
        if (drawable != null) {
            mLeftVerticalProgress.setThumb(drawable, iconWidth, iconHeight);
        }

        mLeftVerticalProgress.setListener(new VerticalProgress.ProgressListener() {
            @Override
            public void onPressed() {}

            @Override
            public void onProgress(int value) {
                TraceLog.log(Log.INFO, TAG, "WidgetLeft tmp progress value : " + value);
                mLogUtility.debug(Constants.LOG_CLIMATE_HMI_LEFT_TEMP_PROGRESS_VALUE, value);
                mClimateWidgetDetailsPresenter.onStatusLeftTemperatureSelect(value);
            }

            @Override
            public void onReleased(int value) {
                TraceLog.log(Log.INFO, TAG, "WidgetLeft tmp select value : " + value);
                mLogUtility.debug(Constants.LOG_CLIMATE_HMI_LEFT_TEMP_SELECTED_VALUE, value);
                mClimateWidgetDetailsPresenter.onLeftTemperatureSelect(value);
            }
        });

        mRightVerticalProgress = view.findViewById(R.id.progressBar_temp_right);
        if (drawable != null) {
            mRightVerticalProgress.setThumb(drawable, iconWidth, iconHeight);
        }

        mRightVerticalProgress.setListener(new VerticalProgress.ProgressListener() {
            @Override
            public void onPressed() {}

            @Override
            public void onProgress(int value) {
                TraceLog.log(Log.INFO, TAG, "WidgetRight tmp progress value : " + value);
                mLogUtility.debug(Constants.LOG_CLIMATE_HMI_RIGHT_TEMP_PROGRESS_VALUE, value);
                mClimateWidgetDetailsPresenter.onStatusRightTemperatureSelect(value);
            }

            @Override
            public void onReleased(int value) {
                TraceLog.log(Log.INFO, TAG, "WidgetRight tmp select value : " + value);
                mLogUtility.debug(Constants.LOG_CLIMATE_HMI_RIGHT_TEMP_SELECTED_VALUE, value);
                mClimateWidgetDetailsPresenter.onRightTemperatureSelect(value);
            }
        });

        /*
         * Init arrow buttons.*/
        initArrowButton(view);
    }

    /**
     * @brefi Arrow button are not available for every widget. Some particular widget are having
     *         Temperature arrow button.
     * @param view Current view
     */
    private void initArrowButton(View view) {
        mBtnRightTempArrowUp = view.findViewById(R.id.button_right_up_arrow);
        mBtnRightTempArrowUp.setImageDrawable(mUtil.getTempUpArrow(getContext()));
        mBtnRightTempArrowDown = view.findViewById(R.id.button_right_down_arrow);
        mBtnRightTempArrowDown.setImageDrawable(mUtil.getTempDownArrow(getContext()));
        mBtnLeftTempArrowUp = view.findViewById(R.id.button_left_up_arrow);
        mBtnLeftTempArrowUp.setImageDrawable(mUtil.getTempUpArrow(getContext()));
        mBtnLeftTempArrowDown = view.findViewById(R.id.button_left_down_arrow);
        mBtnLeftTempArrowDown.setImageDrawable(mUtil.getTempDownArrow(getContext()));

        view.findViewById(R.id.button_right_up_arrow).setOnTouchListener(this::onTouch);
        view.findViewById(R.id.button_right_down_arrow).setOnTouchListener(this::onTouch);
        view.findViewById(R.id.button_left_up_arrow).setOnTouchListener(this::onTouch);
        view.findViewById(R.id.button_left_down_arrow).setOnTouchListener(this::onTouch);

        TraceLog.log(Log.INFO, TAG, "button_right_up_arrow id " + mBtnRightTempArrowUp);
        TraceLog.log(Log.INFO, TAG, "button_right_down_arrow id " + mBtnRightTempArrowDown);
        TraceLog.log(Log.INFO, TAG, "button_left_up_arrow id " + mBtnLeftTempArrowUp);
        TraceLog.log(Log.INFO, TAG, "button_left_down_arrow id " + mBtnLeftTempArrowDown);

        mBtnRightTempArrowUp.setOnTouchToneListener(mToneListener);
        mBtnRightTempArrowDown.setOnTouchToneListener(mToneListener);
        mBtnLeftTempArrowUp.setOnTouchToneListener(mToneListener);
        mBtnLeftTempArrowDown.setOnTouchToneListener(mToneListener);



    }

    /**
     * @brief Method to update teh user touch event.*/
    @Override
    public void onViewTouchEvent(int id, int pressStatus) {
        if (id == R.id.button_right_up_arrow) {
            mClimateWidgetDetailsPresenter.onRightTemperatureUp(pressStatus);
        } else if (id == R.id.button_right_down_arrow) {
            mClimateWidgetDetailsPresenter.onRightTemperatureDown(pressStatus);
        } else if (id == R.id.button_left_up_arrow) {
            mClimateWidgetDetailsPresenter.onLeftTemperatureUp(pressStatus);
        } else if (id == R.id.button_left_down_arrow) {
            mClimateWidgetDetailsPresenter.onLeftTemperatureDown(pressStatus);
        } else {
            TraceLog.log(Log.DEBUG, Constants.TAG, "Unhandled touch event.");
        }
    }

    /**
     * @brief Method will gets called on touch of the view of given touch listener.
     * @param v Current touched view.
     * @param event Touch event on the view.
     * @return Boolean value for touch handle status.
     */
    @Override
    public boolean onTouch(View v, MotionEvent event) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "onTouch view  " + v);
        TraceLog.log(Log.INFO, TAG, "onTouch view  " + v.toString());
        mLogUtility.debug(Constants.LOG_CLIMATE_HMI_ON_TOUCH, v.toString());
        int i = event.getAction();
        if (i == MotionEvent.ACTION_DOWN) {
            mActionDown = true;
            v.setPressed(true);
            mClimateWidgetDetailsPresenter.onViewTouchEvent(v.getId(), mActionDown);
        } else if ((i == MotionEvent.ACTION_UP
                || i == MotionEvent.ACTION_CANCEL) && mActionDown) {
            mActionDown = false;
            v.setPressed(false);
            mClimateWidgetDetailsPresenter.onViewTouchEvent(v.getId(), mActionDown);
        }  else {
            TraceLog.log(Log.DEBUG, TAG, "ACTION - not the expected");
        }
        return true;
    }

    /**
     * @brief Method to update view for Temperature on Right Side
     * @param temperature Temperature
     */
    @Override
    public void updateRightTemperatureView(String temperature) {
        if (isAdded() && mRightTempText != null) {
            mRightTempText.setText(temperature);
        }
    }

    /**
     * @brief Interface to update the Sync View.
     *        Interface provided by Climate Front Fragment Class to update the Sync View.
     */
    @Override
    public void updateRightTemperatureView(int temperature) {
        if (isAdded() &&  mRightVerticalProgress != null) {
            mRightVerticalProgress.updateProgress(temperature);
        }
    }

    /**
     * @brief Method to update view for Temperature on Right Side
     * @param temperature Temperature
     */
    @Override
    public void updateLeftTemperatureView(String temperature) {
        if (isAdded() && mLeftTempText != null) {
            mLeftTempText.setText(temperature);
        }
    }

    @Override
    public void updateLeftTemperatureView(int temperature) {
        if (isAdded() &&  mLeftVerticalProgress != null) {
            mLeftVerticalProgress.updateProgress(temperature);
        }
    }

    /**
     * @brief Interface to update the Sync View.
     *        Interface provided by Climate Front Fragment Class to update the Sync View.
     * @param colorId status of Sync View color id.
     */
    @Override
    public void updateSyncView(int colorId, boolean status) {
        if (isAdded()) {
            if (mScreenConfig.isEightPointFour() || mScreenConfig.isTenPointOne()) {
                if (mBtnSyncTempContainer != null) {
                    mBtnSyncTempContainer.setSelected(status);
                }
                mBtnSyncTemp.setSelected(status);
            } else {
                mBtnSyncTemp.setTextColor(colorId);
            }
        }
    }

    /**
     * @brief Interface to update the Max AC View.
     *        Interface provided by Climate Front Fragment Class to update the Max AC View.
     * @param colorId status of Max AC View color id.
     */
    @Override
    public void updateMaxAcView(int colorId, boolean status) {
        if (isAdded()) {
            if (mScreenConfig.isTenPointOne() || mScreenConfig.isEightPointFour()) {
                if (mBtnMaxAcContainer != null) {
                    mBtnMaxAcContainer.setSelected(status);
                }
                mBtnMaxAc.setSelected(status);
            } else {
                mBtnMaxAc.setTextColor(colorId);
            }
        }
    }

    /**
     * @brief Interface to update the Auto View.
     *        Interface provided by Climate Front Fragment Class to update the Auto View.
     * @param colorId status of Auto  color id.
     */
    @Override
    public void updateAutoView(int colorId, boolean status) {
        if (isAdded()) {
            if (mScreenConfig.isTenPointOne() || mScreenConfig.isEightPointFour()) {
                if (mBtnAutoStatusContainer != null) {
                    mBtnAutoStatusContainer.setSelected(status);
                }
                mBtnAutoStatus.setSelected(status);
            } else {
                mBtnAutoStatus.setTextColor(colorId);
            }
        }
    }

    /**
     * @brief Method for converting drawable state
     * @param drawable icon background
     * @return  selected drawable icon background
     */
    public Drawable getDrawableSelectedState(Drawable drawable) {
        if (drawable != null) {
            if (drawable.getState().length > 0) {
                drawable.setState(new int[]{android.R.attr.state_selected});
            }
        }
        return drawable;
    }

    /**
     * @brief Method to update view for Air Flow on WindShield
     * @param colorId icon background
     * @param drawable icon drawable to be updated
     */
    @Override
    public void updateAirFlowWindShieldView(int colorId, Drawable drawable, boolean status) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "updateAirFlowWindShieldView_Pnet" + status);
        mLogUtility.info(Constants.LOG_CLIMATE_HMI_AIRFLOW_WINDSHIELD_VIEW_PNET, status);
        if (isAdded() && !mUtil.isPnetArchitecture()) {
            mAirflowWindshieldBg.setVisibility(View.VISIBLE);
            mAirflowWindshieldBg.setClickable(true);
            if (status) {
                mAirflowWindshieldBg.setBackground(Util
                        .getAirflowPanelbackgroundSelected(mContext));
                mBtnAirflowWindshield.setImageDrawable(getDrawableSelectedState(drawable));
            } else {
                mAirflowWindshieldBg.setBackground(Util
                        .getAirflowPanelbackground(mContext));
                mBtnAirflowWindshield.setImageDrawable(drawable);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update view for Air Flow on Face
     * @param colorId icon background
     * @param drawable icon drawable to be updated
     */
    @Override
    public void updateAirFlowPanelView(int colorId, Drawable drawable, boolean status) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "updateAirFlowPanelView_Pnet" + status);
        mLogUtility.info(Constants.LOG_CLIMATE_HMI_AIRFLOW_PANEL_VIEW_PNET, status);
        if (isAdded()) {
            mAirflowPanelBg.setVisibility(View.VISIBLE);
            mAirflowPanelBg.setSelected(status);
            mBtnAirPanel.setImageDrawable(drawable);
            mBtnAirPanel.setSelected(status);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update view for Air Flow on Feet
     * @param colorId icon background
     * @param drawable icon drawable to be updated
     */
    @Override
    public void updateAirFlowFloorView(int colorId, Drawable drawable, boolean status) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "updateAirFlowFloorView_Pnet" + status);
        mLogUtility.info(Constants.LOG_CLIMATE_HMI_AIRFLOW_FLOOR_VIEW_PNET, status);
        if (isAdded()) {
            mAirflowFloorBg.setVisibility(View.VISIBLE);
            mAirflowFloorBg.setSelected(status);
            mBtnAirFloor.setImageDrawable(drawable);
            mBtnAirFloor.setSelected(status);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update view for Air Flow on Feet
     * @param colorId icon background
     * @param drawable icon drawable to be updated
     */
    @Override
    public void updateAirFlowPanelFloorView(int colorId, Drawable drawable, boolean status) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "updateAirFlowPanelFloorView_Pnet" + status);
        mLogUtility.info(Constants.LOG_CLIMATE_HMI_AIRFLOW_PANEL_FLOOR_VIEW_PNET, status);
        if (isAdded() && mScreenConfig.isWidgetAirflowView()) {
            mAirflowPanelFloorBg.setVisibility(View.VISIBLE);
            mAirflowPanelFloorBg.setSelected(status);
            mBtnAirPanelFloor.setImageDrawable(drawable);
            mBtnAirPanelFloor.setSelected(status);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update view for Air Flow on Feet
     * @param colorId icon background
     * @param drawable icon drawable to be updated
     */
    @Override
    public void updateAirFlowWindshieldFloorView(int colorId, Drawable drawable, boolean status) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "updateAirFlowWindshieldFloorView_Pnet" + status);
        mLogUtility.info(Constants.LOG_CLIMATE_HMI_AIRFLOW_WINDSHIELD_FLOOR_VIEW_PNET, status);
        if (isAdded() && mScreenConfig.isWidgetAirflowView() && mAirflowWindshieldFloorBg != null) {
            mAirflowWindshieldFloorBg.setVisibility(View.VISIBLE);
            mAirflowWindshieldFloorBg.setSelected(status);
            mBtnAirWindshieldFloor.setImageDrawable(drawable);
            mBtnAirWindshieldFloor.setSelected(status);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Interface to update the Sync View.
     *        Interface provided by Climate Front Fragment Class to update the Sync View.
     */
    @Override
    public void hideLeftTemperatureFeatureView() {
        if (isAdded() && mLeftTempContainer != null) {
            mLeftTempContainer.setVisibility(View.GONE);
        }
    }

    /**
     * @brief Interface to update the Sync View.
     *        Interface provided by Climate Front Fragment Class to update the Sync View.
     */
    @Override
    public void showLeftTemperatureFeatureView() {
        if (isAdded() && mLeftTempContainer != null) {
            mLeftTempContainer.setVisibility(View.VISIBLE);
        }
    }

    /**
     * @brief Interface to update the Sync View.
     *        Interface provided by Climate Front Fragment Class to update the Sync View.
     */
    @Override
    public void hideRightTemperatureFeatureView() {
        if (isAdded() && mRightTempContainer != null) {
            mRightTempContainer.setVisibility(View.GONE);
        }
    }

    /**
     * @brief Interface to update the Sync View.
     *        Interface provided by Climate Front Fragment Class to update the Sync View.
     */
    @Override
    public void showRightTemperatureFeatureView() {
        if (isAdded() && mRightTempContainer != null) {
            mRightTempContainer.setVisibility(View.VISIBLE);
        }
    }

    /**
     * @brief Interface to update the Sync View.
     *        Interface provided by Climate Front Fragment Class to update the Sync View.
     */
    @Override
    public void hideSyncFeatureView() {
        if (isAdded()) {
            if (mScreenConfig.isTenPointOne() || mScreenConfig.isEightPointFour()) {
                if (mUtil.isPnetArchitecture()) {
                    mBtnSyncTempContainer.setVisibility(View.INVISIBLE);
                } else {
                    mBtnSyncTempContainer.setVisibility(View.GONE);
                }
                mBtnSyncTemp.setVisibility(View.INVISIBLE);
            } else {
                mBtnSyncTemp.setVisibility(View.GONE);
            }
        }
    }

    /**
     * @brief Interface to update the Sync View.
     *        Interface provided by Climate Front Fragment Class to update the Sync View.
     */
    @Override
    public void showSyncFeatureView() {
        if (isAdded() && !mIsTrnsparent) {
            if (mScreenConfig.isWidgetAirflowView()
                    && (mScreenConfig.isTenPointOne() || mScreenConfig.isEightPointFour())
                    && !mUtil.isPnetArchitecture()) {
                hideSyncFeatureView();
            } else {
                if (mScreenConfig.isTenPointOne() || mScreenConfig.isEightPointFour()) {
                    mBtnSyncTempContainer.setVisibility(View.VISIBLE);
                    mBtnSyncTemp.setVisibility(View.VISIBLE);
                } else {
                    mBtnSyncTemp.setVisibility(View.VISIBLE);
                }
            }
        }
    }

    /**
     * @brief Interface to update the MaxAc View.
     *        Interface provided by Climate Front Fragment Class to update the MaxAc View.
     */
    @Override
    public void hideMaxAcFeatureView() {
        if (isAdded()) {
            if (mScreenConfig.isTenPointOne() || mScreenConfig.isEightPointFour()) {
                if (mBtnMaxAcContainer != null) {
                    mBtnMaxAcContainer.setVisibility(View.GONE);
                }
            } else {
                mBtnMaxAc.setVisibility(View.GONE);
            }
        }
    }

    /**
     * @brief Interface to update the MaxAc View.
     *        Interface provided by Climate Front Fragment Class to update the MaxAc View.
     */
    @Override
    public void showMaxAcFeatureView() {
        if (isAdded() && !mIsTrnsparent) {
            if (mScreenConfig.isWidgetAirflowView()
                    && (mScreenConfig.isTenPointOne() || mScreenConfig.isEightPointFour())) {
                if (mBtnMaxAcContainer != null) {
                    mBtnMaxAcContainer.setVisibility(View.GONE);
                }
                if (mBtnMaxAc != null) {
                    mBtnMaxAc.setVisibility(View.GONE);
                }
            } else {
                if (mScreenConfig.isTenPointOne() || mScreenConfig.isEightPointFour()) {
                    if (mBtnMaxAcContainer != null) {
                        mBtnMaxAcContainer.setVisibility(View.VISIBLE);
                    }
                    mBtnMaxAc.setVisibility(View.VISIBLE);
                } else {
                    mBtnMaxAc.setVisibility(View.VISIBLE);
                }
            }
        }
    }

    /**
     * @brief Interface to update the Auto View.
     *        Interface provided by Climate Front Fragment Class to update the Auto View.
     */
    @Override
    public void hideAutoFeatureView() {
        if (isAdded()) {
            if (mScreenConfig.isTenPointOne() || mScreenConfig.isEightPointFour()) {
                if (mBtnAutoStatusContainer != null) {
                    mBtnAutoStatusContainer.setVisibility(View.INVISIBLE);
                }
            } else {
                mBtnAutoStatus.setVisibility(View.GONE);
            }
        }
    }

    /**
     * @brief Interface to update the Auto View.
     *        Interface provided by Climate Front Fragment Class to update the Auto View.
     */
    @Override
    public void showAutoFeatureView() {
        if (isAdded() && !mIsTrnsparent) {
            if (mScreenConfig.isTenPointOne() || mScreenConfig.isEightPointFour()) {
                if (mBtnAutoStatusContainer != null) {
                    mBtnAutoStatusContainer.setVisibility(View.VISIBLE);
                }
                mBtnAutoStatus.setVisibility(View.VISIBLE);
            } else {
                mBtnAutoStatus.setVisibility(View.VISIBLE);
            }
        }
    }

    /**
     * @brief Method will get called just before on Fragment pause.
     */
    @Override
    public void onPause() {
        super.onPause();
    }

    /**
     * @brief Method will get called just before on Fragment destroy.
     */
    @Override
    public void onDestroy() {
        mClimateWidgetDetailsPresenter.updateWidgetVisibilityChanged(false);
        mClimateWidgetDetailsPresenter = null;
        super.onDestroy();
    }

    /**
     * @brief Method will get called just before on Fragment destroy.
     */
    @Override
    public void onDestroyView() {
        TraceLog.log(Log.INFO, Constants.TAG, "onDestroyView Entry");
        mLogUtility.debug(Constants.LOG_CLIMATE_HMI_DETAILS_DESTROY_VIEW);
        if (mClimateWidgetDetailsPresenter != null) {
            TraceLog.log(Log.INFO, Constants.TAG, "onDestroyView unRegisterObserver");
            mLogUtility.debug(Constants.LOG_CLIMATE_HMI_DETAILS_DESTROY_VIEW_UNREGISTER_OBSERVER);
            mClimateWidgetDetailsPresenter.unRegisterObserver();
        }
        destroyView();
        super.onDestroyView();
    }

    /**
     * @brief Method to remove all view references on destroy */
    private void destroyView() {
        TraceLog.log(Log.INFO, Constants.TAG, "destroyView Entry");
        mLogUtility.debug(Constants.LOG_CLIMATE_HMI_DETAILS_DESTROY_VIEW_ENTRY);
        if (mBtnMaxAc != null) {
            mBtnMaxAc.setOnClickListener(null);
            mBtnMaxAc.setOnTouchToneListener(null);
            mBtnMaxAc = null;
        }
        if (mBtnAutoStatus != null) {
            mBtnAutoStatus.setOnClickListener(null);
            mBtnAutoStatus.setOnTouchToneListener(null);
            mBtnAutoStatus = null;
        }
        if (mBtnSyncTemp != null) {
            mBtnSyncTemp.setOnClickListener(null);
            mBtnSyncTemp.setOnTouchToneListener(null);
            mBtnSyncTemp = null;
        }
        if (mTitleView != null) {
            mTitleView.setOnClickListener(null);
            mTitleView = null;
        }
        if (mBtnRightTempArrowUp != null) {
            mBtnRightTempArrowUp.setOnTouchListener(null);
            mBtnRightTempArrowUp = null;
        }
        if (mBtnRightTempArrowDown != null) {
            mBtnRightTempArrowDown.setOnTouchListener(null);
            mBtnRightTempArrowDown = null;
        }
        if (mBtnLeftTempArrowUp != null) {
            mBtnLeftTempArrowUp.setOnTouchListener(null);
            mBtnLeftTempArrowUp = null;
        }
        if (mBtnLeftTempArrowDown != null) {
            mBtnLeftTempArrowDown.setOnTouchListener(null);
            mBtnLeftTempArrowDown = null;
        }
        if (mRightVerticalProgress != null) {
            mRightVerticalProgress.setListener(null);
            mRightVerticalProgress = null;
        }
        if (mLeftVerticalProgress != null) {
            mLeftVerticalProgress.setListener(null);
            mLeftVerticalProgress = null;
        }
        if (mAirflowWindshieldFloorBg != null) {
            mAirflowWindshieldFloorBg.setOnClickListener(null);
            mAirflowWindshieldFloorBg = null;
        }
        if (mAirflowPanelFloorBg != null) {
            mAirflowPanelFloorBg.setOnClickListener(null);
            mAirflowPanelFloorBg = null;
        }
        if (mAirflowWindshieldBg != null) {
            mAirflowWindshieldBg.setOnClickListener(null);
            mAirflowWindshieldBg = null;
        }

        if (mAirflowFloorBg != null) {
            mAirflowFloorBg.setOnClickListener(null);
            mAirflowFloorBg = null;
        }

        if (mAirflowPanelBg != null) {
            mAirflowPanelBg.setOnClickListener(null);
            mAirflowPanelBg = null;
        }

        if (mBtnAirflowWindshield != null) {
            mBtnAirflowWindshield.setOnClickListener(null);
            mBtnAirflowWindshield = null;
        }

        if (mBtnAirFloor != null) {
            mBtnAirFloor.setOnClickListener(null);
            mBtnAirFloor = null;
        }

        if (mBtnAirPanel != null) {
            mBtnAirPanel.setOnClickListener(null);
            mBtnAirPanel = null;
        }

        //WL views
        if (mScreenConfig.isEightPointFour() || mScreenConfig.isTenPointOne()) {
            View [] views = {mBtnMaxAcContainer, mBtnAutoStatusContainer, mBtnSyncTempContainer,
                mAirflowPanelBg, mAirflowFloorBg, mAirflowWindshieldBg,
                mAirflowPanelFloorBg, mAirflowWindshieldFloorBg};
            removeLongClickListener(views);
        }
        mBtnMaxAcContainer = null;
        mBtnAutoStatusContainer = null;
        mBtnSyncTempContainer = null;
        mBtnMaxAcContainer = null;
        mAirflowFloorBg = null;
        mAirflowPanelBg = null;
        mRightTempContainer = null;
        mLeftTempContainer = null;
        mLeftTempText = null;
        mRightTempText = null;
        mDivider = null;
    }

    /**
     * @brief Method to set dummy long click listener to avoid inherit clickable effect.
     */
    public void setLongClickListener(View [] views) {
        for (View view:views) {
            if (null != view) {
                view.setOnLongClickListener(v -> false);
            }
        }
    }

    /**
     * @brief Method to remove long click listeners registered
     */
    public void removeLongClickListener(View [] views) {
        for (View view:views) {
            if (null != view) {
                view.setOnLongClickListener(null);
            }
        }
    }

    /**
     * Method to handle click events
     * @param view : View instance.
     */
    @Override
    public void onClick(View view) {
        TraceLog.log(Log.INFO, Constants.TAG, "ClimateWidgetDetailsFragment onClick id : " + view.getId());
        mLogUtility.debug(Constants.LOG_CLIMATE_HMI_ON_CLICK_ID, view.getId());
        if (view.getId() == R.id.widget_button_max_ac) {
            mClimateWidgetDetailsPresenter.setMaxAcViewChanged();
        } else if (view.getId() == R.id.button_auto) {
            mClimateWidgetDetailsPresenter.setAutoViewChanged();
        } else if (view.getId() == R.id.widget_button_sync) {
            mClimateWidgetDetailsPresenter.setSyncViewChanged();
        } else if (view.getId() == R.id.button_air_floor || view.getId() == R.id.li_airflow_floor) {
            mClimateWidgetDetailsPresenter.setAirFlowFloorViewChanged();
        } else if (view.getId() == R.id.button_airflow_windshield || view.getId() == R.id.li_airflow_windshield) {
            mClimateWidgetDetailsPresenter.setAirflowWindshieldChanged();
        } else if (view.getId() == R.id.button_air_panel || view.getId() == R.id.li_airflow_panel) {
            mClimateWidgetDetailsPresenter.setAirFlowPanelViewChanged();
        } else if (view.getId() == R.id.button_air_panel_floor
                || view.getId() == R.id.li_airflow_panel_floor) {
            mClimateWidgetDetailsPresenter.onAirFlowPanelFloorViewChanged();
            TraceLog.log(TAG, "Air_panel Floor press status : Clicked ");

        } else if (view.getId() == R.id.button_air_windshield_feet
                || view.getId() == R.id.li_airflow_windshield_floor) {
            mClimateWidgetDetailsPresenter.onAirFlowWindshieldFloorViewChanged();
            TraceLog.log(TAG, "Air_Windshild FLoor press status : Clicked ");

        } else if (view.getId() == R.id.text_widget_title) {
            super.onFullScreenMode();
            Intent intent = getApplicationContext().getPackageManager()
                    .getLaunchIntentForPackage(Constants.CLIMATE_HMI_PACKAGE_NAME);
            intent.putExtra(Constants.EXTRA_CLIMATE_TAB_INDEX,
                    Constants.CLIMATE_TAB_INDEX);
            startActivity(intent);
        } else {
            TraceLog.log(Log.DEBUG, Constants.TAG, "Unhandled click event.");
        }
    }

    /**
     * @brief Set initial background image.
     */
    private void setBackgroundForPnet() {
        TraceLog.entryLog();
        if (ScreenConfig.getInstance().isAirflowModeAvailable()) {
            mBtnAirPanel.setImageDrawable(Util.getAirflowDashboardDrawable(mContext));
            mBtnAirFloor.setImageDrawable(Util.getAirflowFloorDrawable(mContext));
            mBtnAirPanelFloor.setImageDrawable(Util.getAirflowPanelFloorDrawable(mContext));
            mBtnAirWindshieldFloor.setImageDrawable(Util.getAirflowWindshieldFloorDrawable(mContext));
        }
        TraceLog.exitLog();
    }
}
