/**
 * @file        CameraFragment.java
 * @brief       This file contains the camera fragment implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Revathy Surendran
 */

package com.mitsubishielectric.ahu.app.normalrvc.presentation.view;

import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraConstants.TAG;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_FRAGMENT_RVC_FRAG_REMOVED_SUCCESSFULLY;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_FRAGMENT_RVC_FRAG_REMOVED_UNSUCCESSFULLY;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.normalrvc.R;
import com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief   Implementation for CameraFragment class.
 *          CameraFragment contains the implementations required for CameraFragment class.
 *          CameraFragment contains objects of other fragments
 *          for loading different fragments from CameraFragment.
 */

public class CameraFragment extends Fragment {

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * @brief Fragment life cycle method onCreateView
     * @param inflater :           object of LayoutInflater
     * @param container :          object of ViewGroup
     * @param savedInstanceState : object of Bundle
     * @return View : current view instance.
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.RVC_HMI_FUNCTION_ID);
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_camera, container, false);
        Bundle bundle = getArguments();
        loadCameraRvcFragment(bundle);
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief Function used to load camera rvc fragment.
     */
    private void loadCameraRvcFragment(Bundle bundle) {
        TraceLog.entryLog();
        FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
        CameraRvcFragment mCameraRvcFragment = new CameraRvcFragment();
        mCameraRvcFragment.setArguments(bundle);
        fragmentTransaction.replace(R.id.frame_layout_camera_container,
                mCameraRvcFragment, CameraConstants.CAMERA_RVC_FRAGMENT_TAG).commitAllowingStateLoss();
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment life cycle method onDestroyView.
     */
    @Override
    public void onDestroyView() {
        TraceLog.entryLog();
        FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
        Fragment fragment = getChildFragmentManager().findFragmentByTag(CameraConstants.CAMERA_RVC_FRAGMENT_TAG);
        if (fragment != null) {
            fragmentTransaction.remove(fragment).commitAllowingStateLoss();
            mLogUtility.info(CAMERA_FRAGMENT_RVC_FRAG_REMOVED_SUCCESSFULLY);
            TraceLog.log(Log.INFO, TAG, "camera rvc fragment removed successfully");
        } else {
            mLogUtility.info(CAMERA_FRAGMENT_RVC_FRAG_REMOVED_UNSUCCESSFULLY);
            TraceLog.log(Log.INFO, TAG, "fragment null in CF onDestroyView");
        }
        super.onDestroyView();
        TraceLog.exitLog();
    }
}
