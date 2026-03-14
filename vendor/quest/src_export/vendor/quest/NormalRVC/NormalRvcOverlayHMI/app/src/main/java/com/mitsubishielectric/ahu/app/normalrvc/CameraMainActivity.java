/**
 * @file        CameraMainActivity.java
 * @brief       CameraMainActivity class act as the base activity of camera fragments
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Revathy Surendran
 */

package com.mitsubishielectric.ahu.app.normalrvc;

import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraConstants.TAG;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_MAIN_ACTIVITY_ON_TOUCH_GET_ACTION;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_MAIN_ACTIVITY_SAVEDINSTANCESTATE_NOT_NULL;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_MAIN_ACTIVITY_SAVEDINSTANCESTATE_NULL;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CMA_ACTIVITY_ON_DESTROY;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.CAMERA_ACTIVATION_MODE;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.CAMERA_LAUNCH_MODE;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility.RVC_HMI_FUNCTION_ID;

import android.content.Context;
import android.graphics.PixelFormat;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.FrameLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.normalrvc.presentation.view.CameraFragment;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief   Implementation for CameraMainActivity class.
 *          CameraMainActivity is the entry point to the application which extends AppCompatActivity.
 *          CameraMainActivity is responsible for initial loading different fragments based on
 *          conditions.
 */

public class CameraMainActivity extends AppCompatActivity implements View.OnTouchListener {
    /**
     * variable to store object of RelativeLayout.
     */
    private FrameLayout mFrameLayout;
    /**
     * variable to store mWindowmanagerview values.
     */
    private View mWindowmanagerview = null;
    /**
     * variable to store object of WindowManager.
     */
    private WindowManager mWindowManager;
    /**
     * instance of Cyclic Log
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(RVC_HMI_FUNCTION_ID);

    /**
     * @brief Android life cycle function.
     * @param savedInstanceState : object of Bundle
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }
        setContentView(R.layout.activity_camera_main);
        mLogUtility = LogUtility.getLogUtilityInstance(RVC_HMI_FUNCTION_ID);
        if (savedInstanceState == null) {
            TraceLog.log(Log.INFO, TAG, "savedInstanceState is null");
            mLogUtility.info(CAMERA_MAIN_ACTIVITY_SAVEDINSTANCESTATE_NULL);
            int activationMode = getIntent().getIntExtra(CAMERA_ACTIVATION_MODE,  0);
            int cameraLaunchMode = getIntent().getIntExtra(CAMERA_LAUNCH_MODE, 0);
            addBaseFragment(activationMode, cameraLaunchMode);
        } else {
            TraceLog.log(Log.INFO, TAG, "savedInstanceState is not null");
            mLogUtility.info(CAMERA_MAIN_ACTIVITY_SAVEDINSTANCESTATE_NOT_NULL);
        }
        addFilterLayout();
    }

    /**
     * @brief Function used to add Camera Fragment to the view.
     */
    private void addBaseFragment(int activationMode, int cameraLaunchMode) {
        TraceLog.entryLog();
        CameraFragment cameraFragment = new CameraFragment();
        Bundle bundle = new Bundle();
        bundle.putInt(CAMERA_ACTIVATION_MODE, activationMode);
        bundle.putInt(CAMERA_LAUNCH_MODE, cameraLaunchMode);
        FragmentTransaction fragmentTransaction = getSupportFragmentManager().beginTransaction();
        cameraFragment.setArguments(bundle);
        fragmentTransaction.replace(R.id.frame_layout_camera_fragment,
                cameraFragment).commitAllowingStateLoss();
        TraceLog.log(Log.INFO, TAG, "CAMERA_LAUNCH_MODE:" + cameraLaunchMode);
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to add Filter Layout to the Catch Unwanted Touch input.
     */
    private void addFilterLayout() {
        TraceLog.entryLog();
        if (mWindowmanagerview == null) {
            LayoutInflater inflater = (LayoutInflater)
                    getApplicationContext().getSystemService(Context.LAYOUT_INFLATER_SERVICE);
            if (inflater != null) {
                mWindowmanagerview = inflater.inflate(R.layout.layout_windowmanager_filter, null);
            }
        }
        mFrameLayout = mWindowmanagerview.findViewById(R.id.relative_layout_window_manager_filter);
        if (getApplicationContext() != null) {
            mWindowManager = (WindowManager) getApplicationContext().getSystemService(WINDOW_SERVICE);
            WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.TYPE_DISPLAY_OVERLAY,
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                            | WindowManager.LayoutParams.FLAG_LOCAL_FOCUS_MODE,
                    PixelFormat.TRANSPARENT);
            mWindowManager.addView(mFrameLayout, params);
            TraceLog.log(Log.INFO, TAG, "Inside MainActivity addFilterLayout");
        }
        mFrameLayout.setFocusableInTouchMode(true);
        mFrameLayout.setOnTouchListener((View.OnTouchListener) this);
        TraceLog.exitLog();
    }

    /**
     * @brief Touch listeners of the class.
     * @param v : object of View.
     * @param event : MotionEvent of touch.
     */
    @Override
    public boolean onTouch(View v, MotionEvent event) {
        mLogUtility.info(CAMERA_MAIN_ACTIVITY_ON_TOUCH_GET_ACTION);
        TraceLog.log(Log.INFO, TAG, "Inside MainActivity onTouch");
        return true;
    }

    /**
     * @brief Method to destroy the view.
     */
    @Override
    public void onDestroy() {
        TraceLog.entryLog();
        super.onDestroy();
        mLogUtility.info(CMA_ACTIVITY_ON_DESTROY);
        TraceLog.log(Log.INFO, TAG, "Inside MainActivity OnDestroy ");
        if ((getApplicationContext() != null) && (mFrameLayout != null && mFrameLayout.getParent() != null)) {
            mFrameLayout.setFocusableInTouchMode(false);
            mWindowManager.removeView(mFrameLayout);
        }
        TraceLog.exitLog();
    }
}
