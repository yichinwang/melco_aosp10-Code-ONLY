/**
 * @file       ClimateWidgetSmallDetailsFragment.java
 * @brief      ClimateWidgetSmallDetailsFragment class manage to show the climate widget details.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Suresh Kispotta.
 */

package com.mitsubishielectric.ahu.app.climate.presentation.view.widget;

import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.mitsubishielectric.ahu.app.climate.R;
import com.mitsubishielectric.ahu.app.climate.common.components.CustomImageView;
import com.mitsubishielectric.ahu.app.climate.common.components.CustomLinearLayout;
import com.mitsubishielectric.ahu.app.climate.common.components.CustomTextView;
import com.mitsubishielectric.ahu.app.climate.common.components.ITouchToneListener;
import com.mitsubishielectric.ahu.app.climate.common.components.Util;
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
public class ClimateWidgetSmallDetailsFragment extends MeaaFragment implements IClimateWidgetDetailsPage,
        View.OnTouchListener, View.OnClickListener {

    /*
     * Button for Max AC
     */
    private CustomTextView mBtnMaxAc;

    /*
     * Image button for Auto
     */
    private CustomTextView mBtnAutoStatus;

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
     * Image button for Air flow defrost
     */
    private CustomImageView mBtnAirflowWindshield;

    /*
     * Image button for Air flow to panel
     */
    private CustomImageView mBtnAirPanel;

    /*
     * Image button for Air flow to floor
     */
    private CustomImageView mBtnAirFloor;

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

    /*
     * View for Title view
     */
    private CustomTextView mTitleView;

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
     * Instance of the IClimateWidgetDetailsPresenter class.
     */
    private IClimateWidgetDetailsPresenter mClimateWidgetDetailsPresenter;

    /**
     * Instance for Linearlayout
     */
    private LinearLayout mWidgetTitle;

    /**
     * Instance of the LogUtil.
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(Constants.COMFORT_LOGGER_ID);

    /**
     * Default constructor.
     */
    public ClimateWidgetSmallDetailsFragment() {
        mScreenConfig = ScreenConfig.getInstance();
    }

    /**
     * @brief Method will get called on create of the fragment on fragment transition or
     *        on activity creation if the fragment is already launched.
     * @param savedInstanceState Activity bundle instance.
     */
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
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
        if (mScreenConfig.isWidgetAirflowView()) {
            view = inflater.inflate(R.layout.fragment_climate_widget_airflow_details_50_50,
                    container, false);
        } else {
            view = inflater.inflate(R.layout.fragment_climate_widget_details_50_50,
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
        super.onViewCreated(view, savedInstanceState);
        init(view);
        mClimateWidgetDetailsPresenter.initObserver();
    }

    /**
     * @brief Method will get called on fragment on resume of the fragment.
     *        On onResume method collecting the property adaptability details.
     */
    @Override
    public void onResume() {
        super.onResume();
        updateDetails();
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
        try {
            generalView(view);
        } catch (RuntimeException exception) {
            TraceLog.exceptionLog("Exception while initializing the views", exception);
        }
        if (mScreenConfig.isEightPointFour() || mScreenConfig.isTenPointOne()) {
            initWlView(view);
        }
    }

    /**
     * @breif general view the image details.
     * @param view Current view.
     */
    private void generalView(View view) {
        ITouchToneListener toneListener = null;
        Fragment parentFragment = getParentFragment();
        toneListener = (ITouchToneListener) parentFragment;

        mBtnAutoStatus = view.findViewById(R.id.button_auto);
        mBtnAutoStatus.setOnClickListener(this);
        mBtnAutoStatus.setOnTouchToneListener(toneListener);
        if (!mScreenConfig.isWidgetAirflowView()) {
            mBtnMaxAc = view.findViewById(R.id.widget_button_max_ac);
            mBtnMaxAc.setOnClickListener(this);
            mBtnMaxAc.setOnTouchToneListener(toneListener);
            mBtnSyncTemp = view.findViewById(R.id.widget_button_sync);
            mBtnSyncTemp.setOnClickListener(this);
            mBtnSyncTemp.setOnTouchToneListener(toneListener);
        }

        view.findViewById(R.id.button_airflow_windshield).setOnClickListener(this);
        mBtnAirflowWindshield = view.findViewById(R.id.button_airflow_windshield);
        mBtnAirflowWindshield.setOnTouchToneListener(toneListener);


        view.findViewById(R.id.button_air_panel).setOnClickListener(this);
        mBtnAirPanel = view.findViewById(R.id.button_air_panel);

        view.findViewById(R.id.button_air_floor).setOnClickListener(this);
        mBtnAirFloor =  view.findViewById(R.id.button_air_floor);

        mAirflowPanelBg = view.findViewById(R.id.li_airflow_panel);
        mAirflowPanelBg.setOnClickListener(this);
        mAirflowPanelBg.setOnTouchToneListener(toneListener);


        mAirflowFloorBg = view.findViewById(R.id.li_airflow_floor);
        mAirflowFloorBg.setOnClickListener(this);
        mAirflowFloorBg.setOnTouchToneListener(toneListener);

        mAirflowWindshieldBg = view.findViewById(R.id.li_airflow_windshield);
        mAirflowWindshieldBg.setOnClickListener(this);
        mAirflowWindshieldBg.setOnTouchToneListener(toneListener);

        mTitleView = view.findViewById(R.id.text_widget_title);
        mTitleView.setOnClickListener(this);
        mTitleView.setOnTouchToneListener(toneListener);
        // CACDF-137479 fix : widget title and bg refresh with activity context
        mWidgetTitle = view.findViewById(R.id.layout_widget_title);
        mWidgetTitle.setBackground(Util.getDrawableResource(getActivity(), ResourceConstants.WIDGET_TITLE_BAKCGROUND));
        mTitleView.setTextColor(Util.getColorResource(getActivity(), ResourceConstants.WIDGET_TITLE_TEXTCOLOR));

        /*
         *Checking the airflow view is there or not before initialization. */
        if (mScreenConfig.isWidgetAirflowView()) {
            mBtnAirPanelFloor = view.findViewById(R.id.button_air_panel_floor);
            mBtnAirPanelFloor.setOnClickListener(this);
            mBtnAirPanelFloor.setOnTouchToneListener(toneListener);

            mAirflowPanelFloorBg = view.findViewById(R.id.li_airflow_panel_floor);
            view.findViewById(R.id.li_airflow_panel_floor).setOnClickListener(this);
            mAirflowPanelFloorBg.setOnTouchToneListener(toneListener);

            mAirflowWindshieldFloorBg = view.findViewById(R.id.li_airflow_windshield_floor);
            view.findViewById(R.id.li_airflow_windshield_floor).setOnClickListener(this);
            mAirflowWindshieldFloorBg.setOnTouchToneListener(toneListener);

            mBtnAirWindshieldFloor = view.findViewById(R.id.button_air_windshield_feet);
            mBtnAirWindshieldFloor.setOnClickListener(this);
            mBtnAirWindshieldFloor.setOnTouchToneListener(toneListener);
        }

        if (mIsTrnsparent) {
            mBtnAutoStatus.setVisibility(View.INVISIBLE);
            if (!mScreenConfig.isWidgetAirflowView()) {
                mBtnMaxAc.setVisibility(View.INVISIBLE);
                mBtnSyncTemp.setVisibility(View.INVISIBLE);
            }
        }
    }

    /**
     * @breif Method to init the view related ro Wl and compass.
     * @param view Current ot view.
     */
    private void initWlView(View view) {
        mBtnAutoStatusContainer = view.findViewById(R.id.li_button_auto);
        if (!mScreenConfig.isWidgetAirflowView()) {
            mBtnMaxAcContainer = view.findViewById(R.id.li_widget_button_max_ac);
            mBtnSyncTempContainer = view.findViewById(R.id.li_widget_button_sync);
        }
        if (mScreenConfig.isTenPointOne() || mScreenConfig.isEightPointFour()) {
            View [] views = {mBtnMaxAcContainer, mBtnAutoStatusContainer, mBtnSyncTempContainer,
                mAirflowPanelBg, mAirflowFloorBg, mAirflowWindshieldBg};
            setLongClickListener(views);
        }

    }

    /**
     * @brief Method to remove all view references on destroy */
    private void destroyView() {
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
            mTitleView.setOnClickListener(null);
            mTitleView = null;
        }

        if (mBtnAirflowWindshield != null) {
            mBtnAirflowWindshield.setOnClickListener(null);
            mBtnAirflowWindshield.setOnTouchToneListener(null);
            mBtnAirflowWindshield = null;
        }

        if (mBtnAirPanel != null) {
            mBtnAirPanel.setOnClickListener(null);
            mBtnAirPanel.setOnClickListener(null);
            mBtnAirPanel = null;
        }

        if (mBtnAirFloor != null) {
            mBtnAirFloor.setOnClickListener(null);
            mBtnAirFloor.setOnClickListener(null);
            mBtnAirFloor = null;
        }

        //WL views
        if (mScreenConfig.isEightPointFour() || mScreenConfig.isTenPointOne()) {
            View [] views = {mBtnMaxAcContainer, mBtnAutoStatusContainer, mBtnSyncTempContainer,
                mAirflowPanelBg, mAirflowFloorBg, mAirflowWindshieldBg};
            removeLongClickListener(views);
        }
        mBtnMaxAcContainer = null;
        mBtnAutoStatusContainer = null;
        mBtnSyncTempContainer = null;
        mBtnMaxAcContainer = null;
        mAirflowFloorBg = null;
        mAirflowPanelBg = null;
        mAirflowWindshieldBg = null;
        mScreenConfig = null;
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
            TraceLog.log(Log.DEBUG, Constants.TAG, "ACTION - not the expected");
        }

        return true;
    }

    /**
     * @brief Interface to update the Sync View.
     *        Interface provided by Climate Front Fragment Class to update the Sync View.
     * @param colorId status of Sync View color id.
     */
    @Override
    public void updateSyncView(int colorId, boolean status) {
        if (isAdded() && !mScreenConfig.isWidgetAirflowView()) {
            if (ScreenConfig.getInstance().isEightPointFour()) {
                mBtnSyncTempContainer.setBackgroundColor(colorId);
            } else if (ScreenConfig.getInstance().isTenPointOne()) {
                mBtnSyncTemp.setSelected(status);
                if (mBtnSyncTempContainer != null) {
                    mBtnSyncTempContainer.setSelected(status);
                }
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
        if (isAdded() && !mScreenConfig.isWidgetAirflowView()) {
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
        if (isAdded() && !mScreenConfig.isWidgetAirflowView()) {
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
     * @brief Method to update view for Air Flow on WindShield
     * @param colorId icon background
     * @param drawable icon drawable to be updated
     */
    @Override
    public void updateAirFlowWindShieldView(int colorId, Drawable drawable, boolean status) {
        if (isAdded() && mAirflowWindshieldBg != null && mBtnAirflowWindshield != null) {
            mAirflowWindshieldBg.setSelected(status);
            mBtnAirflowWindshield.setImageDrawable(drawable);
            mBtnAirflowWindshield.setSelected(status);
        }
    }

    /**
     * @brief Method to update view for Air Flow on Face
     * @param colorId icon background
     * @param drawable icon drawable to be updated
     */
    @Override
    public void updateAirFlowPanelView(int colorId, Drawable drawable, boolean status) {
        if (isAdded() && mAirflowPanelBg != null && mBtnAirPanel != null) {
            mAirflowPanelBg.setSelected(status);
            mBtnAirPanel.setImageDrawable(drawable);
            mBtnAirPanel.setSelected(status);
        }
    }

    /**
     * @brief Method to update view for Air Flow on Feet
     * @param colorId icon background
     * @param drawable icon drawable to be updated
     */
    @Override
    public void updateAirFlowFloorView(int colorId, Drawable drawable, boolean status) {
        if (isAdded() && mAirflowFloorBg != null && mBtnAirFloor != null) {
            mAirflowFloorBg.setSelected(status);
            mBtnAirFloor.setImageDrawable(drawable);
            mBtnAirFloor.setSelected(status);
        }
    }

    /**
     * @brief Method to update view for Air Flow on Feet
     * @param colorId icon background
     * @param drawable icon drawable to be updated
     */
    @Override
    public void updateAirFlowPanelFloorView(int colorId, Drawable drawable, boolean status) {
        if (isAdded() && !mScreenConfig.isWidgetAirflowView()) {
            mAirflowPanelFloorBg.setVisibility(View.VISIBLE);
            mAirflowPanelFloorBg.setSelected(status);
            mBtnAirPanelFloor.setImageDrawable(drawable);
            mBtnAirPanelFloor.setSelected(status);
        }
    }

    /**
     * @brief Method to update view for Air Flow on Feet
     * @param colorId icon background
     * @param drawable icon drawable to be updated
     */
    @Override
    public void updateAirFlowWindshieldFloorView(int colorId, Drawable drawable, boolean status) {
        if (isAdded() && !mScreenConfig.isWidgetAirflowView()) {
            mAirflowWindshieldFloorBg.setVisibility(View.VISIBLE);
            mAirflowWindshieldFloorBg.setSelected(status);
            mBtnAirWindshieldFloor.setImageDrawable(drawable);
            mBtnAirWindshieldFloor.setSelected(status);
        }
    }

    /**
     * @brief Interface to update the Sync View.
     *        Interface provided by Climate Front Fragment Class to update the Sync View.
     */
    @Override
    public void hideLeftTemperatureFeatureView() {
    }

    /**
     * @brief Interface to update the Sync View.
     *        Interface provided by Climate Front Fragment Class to update the Sync View.
     */
    @Override
    public void showLeftTemperatureFeatureView() {

    }

    /**
     * @brief Interface to update the Sync View.
     *        Interface provided by Climate Front Fragment Class to update the Sync View.
     */
    @Override
    public void hideRightTemperatureFeatureView() {
    }

    /**
     * @brief Interface to update the Sync View.
     *        Interface provided by Climate Front Fragment Class to update the Sync View.
     */
    @Override
    public void showRightTemperatureFeatureView() {
    }

    /**
     * @brief Interface to update the Sync View.
     *        Interface provided by Climate Front Fragment Class to update the Sync View.
     */
    @Override
    public void updateLeftTemperatureView(int temperature) {
    }

    /**
     * @brief Interface to update the Sync View.
     *        Interface provided by Climate Front Fragment Class to update the Sync View.
     */
    @Override
    public void updateLeftTemperatureView(String temperature) {

    }

    /**
     * @brief Interface to update the Sync View.
     *        Interface provided by Climate Front Fragment Class to update the Sync View.
     */
    @Override
    public void updateRightTemperatureView(int temperature) {
    }

    @Override
    public void updateRightTemperatureView(String temperature) {

    }

    /**
     * @brief Interface to update the Sync View.
     *        Interface provided by Climate Front Fragment Class to update the Sync View.
     */
    @Override
    public void hideSyncFeatureView() {
        if (isAdded() && !mScreenConfig.isWidgetAirflowView()) {
            if (mScreenConfig.isTenPointOne() || mScreenConfig.isEightPointFour()) {
                mBtnSyncTempContainer.setVisibility(View.GONE);
                mBtnSyncTemp.setVisibility(View.GONE);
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
        if (isAdded() && !mScreenConfig.isWidgetAirflowView() && !mIsTrnsparent) {
            if (mScreenConfig.isTenPointOne() || mScreenConfig.isEightPointFour()) {
                mBtnSyncTempContainer.setVisibility(View.VISIBLE);
                mBtnSyncTemp.setVisibility(View.VISIBLE);
            } else {
                mBtnSyncTemp.setVisibility(View.VISIBLE);
            }
        }
    }

    /**
     * @brief Interface to update the MaxAc View.
     *        Interface provided by Climate Front Fragment Class to update the MaxAc View.
     */
    @Override
    public void hideMaxAcFeatureView() {
        if (isAdded() && !mScreenConfig.isWidgetAirflowView()) {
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
        if (isAdded() &&  !mScreenConfig.isWidgetAirflowView() && !mIsTrnsparent) {
            if (mScreenConfig.isTenPointOne() || mScreenConfig.isEightPointFour()) {
                if (mBtnMaxAcContainer != null) {
                    mBtnMaxAcContainer.setVisibility(View.VISIBLE);
                }
            } else {
                mBtnMaxAc.setVisibility(View.VISIBLE);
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
            } else {
                mBtnAutoStatus.setVisibility(View.VISIBLE);
            }
        }
    }

    /**
     * @brief Method will get called just before on Fragment destroy.
     */
    @Override
    public void onDestroy() {
        mClimateWidgetDetailsPresenter.unRegisterObserver();
        mClimateWidgetDetailsPresenter = null;
        super.onDestroy();
    }

    @Override
    public void onDestroyView() {
        destroyView();
        super.onDestroyView();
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
    public void removeLongClickListener(View []  views) {
        for (View view:views) {
            if (null != view) {
                view.setOnLongClickListener(null);
            }
        }
    }

    /**
     * Method to handle click events
     * @param v : View Instance
     */
    @Override
    public void onClick(View v) {
        TraceLog.log(Log.INFO, Constants.TAG, "ClimateWidgetSmallDetailsFragment onClick id : " + v.getId());
        mLogUtility.info(Constants.LOG_CLIMATE_WIDGET_SMALL_DETAILS_FRAGMENT,
                "ClimateWidgetSmallDetailsFragment onClick id : " + v.getId());
        if (v.getId() == R.id.widget_button_max_ac) {
            mClimateWidgetDetailsPresenter.setMaxAcViewChanged();
        } else if (v.getId() == R.id.button_auto) {
            mClimateWidgetDetailsPresenter.setAutoViewChanged();
        } else if (v.getId() == R.id.widget_button_sync) {
            mClimateWidgetDetailsPresenter.setSyncViewChanged();
        } else if (v.getId() == R.id.button_air_floor  || v.getId() == R.id.li_airflow_floor) {
            mClimateWidgetDetailsPresenter.setAirFlowFloorViewChanged();
        } else if (v.getId() == R.id.button_airflow_windshield || v.getId() == R.id.li_airflow_windshield) {
            mClimateWidgetDetailsPresenter.setAirflowWindshieldChanged();
        } else if (v.getId() == R.id.button_air_panel || v.getId() == R.id.li_airflow_panel) {
            mClimateWidgetDetailsPresenter.setAirFlowPanelViewChanged();
        } else if (v.getId() == R.id.button_air_panel_floor
                || v.getId() == R.id.li_airflow_panel_floor) {
            mClimateWidgetDetailsPresenter.onAirFlowPanelFloorViewChanged();
            TraceLog.log(Constants.TAG, "Air_panel Floor press status : Clicked ");

        } else if (v.getId() == R.id.button_air_windshield_feet
                || v.getId() == R.id.li_airflow_windshield_floor) {
            mClimateWidgetDetailsPresenter.onAirFlowWindshieldFloorViewChanged();
            TraceLog.log(Constants.TAG, "Air_Windshild FLoor press status : Clicked ");

        }  else if (v.getId() == R.id.text_widget_title) {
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
}
