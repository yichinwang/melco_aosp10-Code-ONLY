/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.eiksamplehmi.firsthmi;

import android.app.Fragment;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib.LogdogSerialExt;
import com.mitsubishielectric.ahu.hmi.eiksamplehmi.R;

public class FirstHmiFragment extends Fragment implements FirstHmiContract.View {

    private static final String TAG = "EikSampleHMI:FirstHmiFragment";
    // BuffId values is needed to apply permission from MELCO.
    private static final int SAMPLE_BUFFER_ID = 1000;

    private FirstHmiContract.Presenter mPresenter;
    private TextView mTxtBrowseEnter;

    /**
     * Lifecycle onCreateView.
     */
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "onCreateView()");

        View root = inflater.inflate(R.layout.fragment_first, container, false);

        mTxtBrowseEnter = root.findViewById(R.id.txtBrowseEnter);

        return root;
    }

    /**
     * Lifecycle onResume.
     */
    @Override
    public void onResume() {
        super.onResume();
        mPresenter.registerBrowseEnterTask();
    }

    /**
     * Function to set Presenter instance to view.
     *
     * @param presenter Presenter instance
     */
    @Override
    public void setPresenter(FirstHmiContract.Presenter presenter) {
        mPresenter = presenter;
    }

    /**
     * This function will be called when the BROWSE_ENTER pressed
     *
     * @param action The action occurred
     */
    @Override
    public void setBrowseEnterAction(final String action) {
        getActivity().runOnUiThread(new Runnable() {
            @Override
            public void run() {
                mTxtBrowseEnter.setText("action:" + action);
            }
        });
    }

    /**
     * This function returns whether Fragment is added to the screen or not
     *
     * @return Whether fragment is added to the Screen
     */
    @Override
    public boolean isActive() {
        return isAdded();
    }

}
