/**
 * @file       CompassFragment.java
 * @brief      Main Fragment class of Compass HMI.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Shilpy Samaddar
 */

package com.mitsubishielectric.ahu.app.compass.presentation.view;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.Configuration;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.RotateAnimation;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.mitsubishielectric.ahu.app.compass.R;
import com.mitsubishielectric.ahu.app.compass.common.component.Util;
import com.mitsubishielectric.ahu.app.compass.common.constant.CompassHmiConstant;
import com.mitsubishielectric.ahu.app.compass.common.constant.CompassHmiLogIds;
import com.mitsubishielectric.ahu.app.compass.presentation.presenter.CompassPresenter;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief CompassFragment loads the main UI of compass.
 */
public class CompassFragment extends Fragment implements ICompassView, View.OnClickListener {

    /**
     * Instance of RelativeLayout which will display compass dial.
     */
    private RelativeLayout mRelativeLayoutCompassCircle;

    /**
     * Instance of RelativeLayout which will display compass rose.
     */
    private RelativeLayout mRelativeLayoutCompassRose;

    /**
     * TextView to display current direction.
     */
    private TextView mTextViewCurrentDirection;

    /**
     * TextView to display north direction.
     */
    private TextView mTextViewNorth;

    /**
     * TextView to display north east direction.
     */
    private TextView mTextViewNorthEast;

    /**
     * TextView to display north west direction.
     */
    private TextView mTextViewNorthWest;

    /**
     * TextView to display east direction.
     */
    private TextView mTextViewEast;
    /**
     * TextView to display south east direction.
     */
    private TextView mTextViewSouthEast;

    /**
     * TextView to display south direction.
     */
    private TextView mTextViewSouth;

    /**
     * TextView to display south west direction.
     */
    private TextView mTextViewSouthWest;

    /**
     * TextView to display West direction.
     */
    private TextView mTextViewWest;

    /**
     * TextView to display current mDegree of direction.
     */
    private TextView mTextViewCurrentDirectionDegree;

    /**
     * TextView to display no signal message
     */
    private TextView mTextViewNoSignal;

    /**
     * TextView to display current latitude.
     */
    private TextView mTextViewLatitude;

    /**
     * TextView to display current longitude.
     */
    private TextView mTextViewLongitude;

    /**
     * TextView to display day.
     */
    private TextView mTextViewDay;

    /**
     * TextView to display date.
     */
    private TextView mTextViewDate;

    /**
     * TextView to display latitude title
     */
    private TextView mTextViewLatitudeTitle;

    /**
     * TextView to display latitude title
     */
    private TextView mTextViewLongitudeTitle;


    /**
     * Variable to hold current mDegree to which vehicle is moving
     */
    private int mEndDegree = CompassHmiConstant.COMPASS_DEFAULT_INT_VALUE;

    /**
     * Variable to hold current direction to which vehicle is moving
     */
    private String mDirection;

    /**
     * variable will store initial mDegree to which vehical is moving currently.
     */
    private int mStartDegree = CompassHmiConstant.COMPASS_DEFAULT_INT_VALUE;

    /**
     * Instance of Util class.
     */
    private Util mUtil = new Util();

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Context instance
     */
    private Context mContext;

    /**
     * Instance of CompassPresenter.
     */
    private CompassPresenter mCompassPresenter =
            new CompassPresenter(this);

    private final BroadcastReceiver mdateChangeBroadcastReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            final String action = intent.getAction();
            if (action.equals(Intent.ACTION_DATE_CHANGED)) {
                mCompassPresenter.onDayChange();
            }
        }
    };

    /**
     * @brief Method invokes when view is created.
     *
     * @param inflater           LayoutInflater object that can be used to inflate any views
     *                           in the fragment.
     * @param container          Contains the view to be attached.
     * @param savedInstanceState Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle)
     * @return CompassFragmentView.
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.COMPASS_HMI_FUNCTION_ID);
        // View to inflate the layout for this fragment
        View compassFragmentView = inflater.inflate(R.layout.fragment_compass_main,
                container, false);
        initView(compassFragmentView);
        exitLog();
        return compassFragmentView;
      
    }

    /**
     * @brief Method used to initialize all views.
     */
    private void initView(View view) {

        entryLog();

        mRelativeLayoutCompassCircle = view.findViewById(R.id.relative_layout_compass_circle);
        mRelativeLayoutCompassRose = view.findViewById(R.id.relative_layout_compass_rose);
        mTextViewCurrentDirection = view.findViewById(R.id.compass_textview_current_direction);
        mTextViewCurrentDirectionDegree = view.findViewById(R.id.compass_textview_current_direction_degree);
        mTextViewNoSignal = view.findViewById(R.id.compass_textview_no_signal);


        //Register intent to  listen broadcast of date change
        IntentFilter dateChangeIntentFilter = new IntentFilter(Intent.ACTION_DATE_CHANGED);
        getActivity().registerReceiver(mdateChangeBroadcastReceiver, dateChangeIntentFilter);


        mTextViewDate = view.findViewById(R.id.compass_textview_date);
        mTextViewDay = view.findViewById(R.id.compass_textview_day);

        mTextViewLatitude = view.findViewById(R.id.compass_textview_latitude);
        mTextViewLongitude = view.findViewById(R.id.compass_textview_longitude);
        mTextViewLatitudeTitle = view.findViewById(R.id.compass_textview_latitude_title);
        mTextViewLongitudeTitle = view.findViewById(R.id.compass_textview_longitude_title);

        mTextViewNorth = view.findViewById(R.id.compass_textview_north);
        mTextViewNorthEast = view.findViewById(R.id.compass_textview_north_east);
        mTextViewNorthWest = view.findViewById(R.id.compass_textview_north_west);
        mTextViewSouth = view.findViewById(R.id.compass_textview_south);
        mTextViewSouthEast = view.findViewById(R.id.compass_textview_south_east);
        mTextViewSouthWest = view.findViewById(R.id.compass_textview_south_west);
        mTextViewEast = view.findViewById(R.id.compass_textview_east);
        mTextViewWest = view.findViewById(R.id.compass_textview_west);

        ImageView imageViewClose = view.findViewById(R.id.compass_imageview_close);
        imageViewClose.setOnClickListener(this);
        setDefaultValues();
        exitLog();

    }

    /**
     * @brief Method used to set default values and images.
     */
    private void setDefaultValues() {
        mTextViewLatitude.setText(CompassHmiConstant.COMPASS_DEFAULT_VALUE);
        mTextViewLongitude.setText(CompassHmiConstant.COMPASS_DEFAULT_VALUE);
        mTextViewCurrentDirectionDegree.setText(Integer.toString(CompassHmiConstant.COMPASS_DEFAULT_INT_VALUE)
                + CompassHmiConstant.DEGREE_CHAR);
        mTextViewDate.setText(CompassHmiConstant.COMPASS_DEFAULT_VALUE);
        mTextViewDay.setText(CompassHmiConstant.COMPASS_DEFAULT_VALUE);
        mTextViewCurrentDirection.setText(mUtil.getStringResource(getContext(),
                hmi.common.resources.R.string.compass_textview_north));
        mTextViewLatitudeTitle.setText(mUtil.getStringResource(getActivity(),
                hmi.common.resources.R.string.compass_textview_latitude));
        mTextViewLongitudeTitle.setText(mUtil.getStringResource(getActivity(),
                hmi.common.resources.R.string.compass_textview_longitude));
        updateViewForNoData();
        String sNoSignal = (mUtil.getStringResource(getActivity(),
                hmi.common.resources.R.string.compass_textview_no_direction)).replaceAll("\\s+", "\n");

        mTextViewNoSignal.setText(sNoSignal);
    }

    /**
     * @brief Method is called when fragment starts.
     */
    @Override
    public void onStart() {
        entryLog();
        super.onStart();
        mContext = getContext();
        initialize();
        exitLog();
    }

    /**
     * @brief Method to call bindService.
     */
    private void initialize() {
        mCompassPresenter.bindService(mContext);
    }

    /**
     * @brief Method to set day and date.
     * @param day Current day
     * @param date Current date
     */
    @Override
    public void setDayAndDate(String day, String date) {
        entryLog();
        mTextViewDay.setText(day);
        mTextViewDate.setText(date);
        exitLog();
    }

    /**
     * @brief Method to update direction change in the view.
     * @param direction : Current direction in which vehical is moving.
     * @param degree : Current mDegree of direction.
     */
    @Override
    public void updateDirection(String direction, int degree) {
        entryLog();
        if (direction != null && !direction.isEmpty()) {
            if (degree == CompassHmiConstant.DEGREE_ACQUIRING_SIGNAL) {
                updateViewForNoData();
                mTextViewNoSignal.setText(mUtil.getStringResource(getActivity(),
                        hmi.common.resources.R.string.compass_textview_acquiring_signal));
            } else if (degree == CompassHmiConstant.DEGREE_SNA) {
                updateViewForNoData();
                String sNoSignal = (mUtil.getStringResource(getActivity(),
                        hmi.common.resources.R.string.compass_textview_no_direction)).replaceAll("\\s+", "\n");

                mTextViewNoSignal.setText(sNoSignal);
            } else {
                checkCompassVisibility();
                mEndDegree = degree;
                mDirection = direction;
                mLogUtility.info(CompassHmiLogIds.COMPASS_HMI_COMPASS_FRAGMENT_DIRECTION,
                        mDirection);
                rotateCompassCircle();
            }
        } else {
            updateViewForNoData();
            String sNoSignal = (mUtil.getStringResource(getActivity(),
                    hmi.common.resources.R.string.compass_textview_no_direction)).replaceAll("\\s+", "\n");

            mTextViewNoSignal.setText(sNoSignal);
            mEndDegree = CompassHmiConstant.COMPASS_DEFAULT_INT_VALUE;
            rotateCompassCircle();
        }
        exitLog();
    }

    /**
     * @brief Method to check resetting data if data is available again.
     */
    private void checkCompassVisibility() {
        entryLog();
        mTextViewSouthWest.setVisibility(View.VISIBLE);
        mTextViewSouthEast.setVisibility(View.VISIBLE);
        mTextViewNorthWest.setVisibility(View.VISIBLE);
        mTextViewNorthEast.setVisibility(View.VISIBLE);
        mTextViewNoSignal.setVisibility(View.GONE);
        mTextViewCurrentDirection.setText(mUtil.getStringResource(getContext(),
                hmi.common.resources.R.string.compass_textview_north));
        mTextViewCurrentDirection.setVisibility(View.VISIBLE);
        mTextViewCurrentDirectionDegree.setVisibility(View.VISIBLE);
        exitLog();
    }

    /**
     * @brief Method is used to rotate the dial and text the dial whenever the direction changes.
     */
    private void rotateCompassCircle() {
        entryLog();
        checkAndRemoveAnimation();

        mLogUtility.info(CompassHmiLogIds.COMPASS_HMI_COMPASS_FRAGMENT_START_DEGREE, mStartDegree);
        mLogUtility.info(CompassHmiLogIds.COMPASS_HMI_COMPASS_FRAGMENT_END_DEGREE, mEndDegree);

        RotateAnimation rotateAnimationDial;
        RotateAnimation rotateAnimationText;
        if ((mStartDegree > 270) && (mStartDegree <= 360) && (mEndDegree >= 0) && (mEndDegree <= 90)) {
            rotateAnimationDial = new RotateAnimation(360 - mStartDegree, -mEndDegree,
                    Animation.RELATIVE_TO_SELF, CompassHmiConstant.ROTATION_PIVOT,
                    Animation.RELATIVE_TO_SELF, CompassHmiConstant.ROTATION_PIVOT);
            rotateAnimationText = new RotateAnimation(mStartDegree - 360, mEndDegree,
                    Animation.RELATIVE_TO_SELF, CompassHmiConstant.ROTATION_PIVOT,
                    Animation.RELATIVE_TO_SELF, CompassHmiConstant.ROTATION_PIVOT);
        } else if ((mStartDegree >= 0) && (mStartDegree <= 90) && (mEndDegree >= 270) && (mEndDegree <= 360)) {
            rotateAnimationDial = new RotateAnimation(-mStartDegree, 360 - mEndDegree,
                    Animation.RELATIVE_TO_SELF, CompassHmiConstant.ROTATION_PIVOT,
                    Animation.RELATIVE_TO_SELF, CompassHmiConstant.ROTATION_PIVOT);
            rotateAnimationText = new RotateAnimation(mStartDegree, mEndDegree - 360,
                    Animation.RELATIVE_TO_SELF, CompassHmiConstant.ROTATION_PIVOT,
                    Animation.RELATIVE_TO_SELF, CompassHmiConstant.ROTATION_PIVOT);
        } else {
            rotateAnimationDial = new RotateAnimation(-mStartDegree, -mEndDegree,
                    Animation.RELATIVE_TO_SELF, CompassHmiConstant.ROTATION_PIVOT,
                    Animation.RELATIVE_TO_SELF, CompassHmiConstant.ROTATION_PIVOT);
            rotateAnimationText = new RotateAnimation(mStartDegree, mEndDegree,
                    Animation.RELATIVE_TO_SELF, CompassHmiConstant.ROTATION_PIVOT,
                    Animation.RELATIVE_TO_SELF, CompassHmiConstant.ROTATION_PIVOT);
        }

        rotateAnimationDial.setDuration(CompassHmiConstant.ROTATION_DURATION);
        rotateAnimationDial.setFillAfter(true);

        rotateAnimationText.setDuration(CompassHmiConstant.ROTATION_DURATION);
        rotateAnimationText.setFillAfter(true);

        mTextViewNorthEast.startAnimation(rotateAnimationText);
        mTextViewNorth.startAnimation(rotateAnimationText);
        mTextViewSouth.startAnimation(rotateAnimationText);
        mTextViewSouthEast.startAnimation(rotateAnimationText);
        mTextViewSouthWest.startAnimation(rotateAnimationText);
        mTextViewEast.startAnimation(rotateAnimationText);
        mTextViewWest.startAnimation(rotateAnimationText);
        mTextViewNorthWest.startAnimation(rotateAnimationText);
        mRelativeLayoutCompassCircle.startAnimation(rotateAnimationDial);

        mStartDegree = mEndDegree;
        mTextViewCurrentDirection.setText(mDirection);
        mTextViewCurrentDirectionDegree.setText(Integer.toString(mEndDegree)
                + CompassHmiConstant.DEGREE_CHAR);

        exitLog();
    }

    /**
     * @brief Method to remove animation if already exist.
     */
    private void checkAndRemoveAnimation() {
        entryLog();
        RotateAnimation rotateAnimation = (RotateAnimation) mRelativeLayoutCompassCircle
                .getAnimation();
        if (rotateAnimation != null) {
            rotateAnimation.cancel();
            mRelativeLayoutCompassCircle.clearAnimation();
        }
        exitLog();
    }


    /**
     * @brief Method to update view if data is not available.
     */
    private void updateViewForNoData() {
        entryLog();
        mTextViewSouthWest.setVisibility(View.GONE);
        mTextViewSouthEast.setVisibility(View.GONE);
        mTextViewNorthWest.setVisibility(View.GONE);
        mTextViewNorthEast.setVisibility(View.GONE);
        mTextViewCurrentDirection.setVisibility(View.GONE);
        mTextViewCurrentDirectionDegree.setVisibility(View.GONE);
        mTextViewNoSignal.setVisibility(View.VISIBLE);
        exitLog();
    }

    /**
     * @brief Method to update latitude and longitude in the View
     * @param latitude : Current Latitude.
     * @param longitude : Current Longitude.
     */
    @Override
    public void updateLatitudeAndLongitude(String latitude, String longitude) {
        entryLog();
        mTextViewLatitude.setText(latitude);
        mTextViewLongitude.setText(longitude);

        exitLog();
    }

    /**
     * @brief Method to reset view on language change
     */
    @Override
    public void reSetView() {
        mTextViewNorthEast.setText(mUtil.getStringResource(getContext(),
                hmi.common.resources.R.string.compass_textview_north_east));
        mTextViewNorth.setText(mUtil.getStringResource(getContext(),
                hmi.common.resources.R.string.compass_textview_north));
        mTextViewSouth.setText(mUtil.getStringResource(getContext(),
                hmi.common.resources.R.string.compass_textview_south));
        mTextViewSouthEast.setText(mUtil.getStringResource(getContext(),
                hmi.common.resources.R.string.compass_textview_south_east));
        mTextViewSouthWest.setText(mUtil.getStringResource(getContext(),
                hmi.common.resources.R.string.compass_textview_south_west));
        mTextViewEast.setText(mUtil.getStringResource(getContext(),
                hmi.common.resources.R.string.compass_textview_east));
        mTextViewWest.setText(mUtil.getStringResource(getContext(),
                hmi.common.resources.R.string.compass_textview_west));
        mTextViewNorthWest.setText(mUtil.getStringResource(getContext(),
                hmi.common.resources.R.string.compass_textview_north_west));
        mTextViewLatitudeTitle.setText(mUtil.getStringResource(getContext(),
                hmi.common.resources.R.string.compass_textview_latitude));
        mTextViewLongitudeTitle.setText(mUtil.getStringResource(getContext(),
                hmi.common.resources.R.string.compass_textview_longitude));
    }

    /**
     * @brief Method is called on click of an item which has OnClickListener.
     * @param view : Insance of View which is clicked
     */
    @Override
    public void onClick(View view) {
        entryLog();
        if (view.getId() == R.id.compass_imageview_close) {
            getActivity().finish();
        }
        exitLog();
    }

    /**
     * @brief Method is called when fragment is stopped.
     */
    @Override
    public void onStop() {
        entryLog();
        super.onStop();
        if (mContext == null) {
            mLogUtility.info(LogUtility.COMPASS_HMI_FUNCTION_ID,
                    "context is null");
        }
        mCompassPresenter.unbindService(mContext);
        getActivity().finish();
        exitLog();
    }

    /**
     * @brief called when configuration is changed to update locale.
     */
    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        mCompassPresenter.onLocaleChange();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        getActivity().unregisterReceiver(mdateChangeBroadcastReceiver);
    }

}
