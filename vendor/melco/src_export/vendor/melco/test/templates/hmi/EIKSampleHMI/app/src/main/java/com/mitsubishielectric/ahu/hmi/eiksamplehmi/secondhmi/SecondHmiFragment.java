/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.eiksamplehmi.secondhmi;

import android.app.Fragment;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib.LogdogSerialExt;
import com.mitsubishielectric.ahu.hmi.eiksamplehmi.R;

public class SecondHmiFragment extends Fragment implements SecondHmiContract.View {

    private static final String TAG = "EikSampleHMI:SecondHmiFragment";
    // BuffId values is needed to apply permission from MELCO.
    private static final int SAMPLE_BUFFER_ID = 1000;

    private TextView mTxtTuneScroll;
    private SecondHmiContract.Presenter mPresenter;

    /**
     * Lifecycle onCreateView.
     */
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "onCreateView()");

        View root = inflater.inflate(R.layout.fragment_second, container, false);

        mTxtTuneScroll = root.findViewById(R.id.txtTuneScroll);

        return root;
    }


    /**
     * Lifecycle onResume.
     */
    @Override
    public void onResume() {
        super.onResume();
        mPresenter.registerTuneScrollTask();
    }


    /**
     * Function to set Presenter instance to view.
     *
     * @param presenter Presenter instance
     */
    @Override
    public void setPresenter(SecondHmiContract.Presenter presenter) {
        mPresenter = presenter;
    }

    /**
     * This function will be called when the TUNE_SCROLL pressed
     *
     * @param value The value received
     */
    @Override
    public void setTuneScrollValue(final int value) {
        getActivity().runOnUiThread(new Runnable() {
            @Override
            public void run() {
                mTxtTuneScroll.setText("value:" + value);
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
