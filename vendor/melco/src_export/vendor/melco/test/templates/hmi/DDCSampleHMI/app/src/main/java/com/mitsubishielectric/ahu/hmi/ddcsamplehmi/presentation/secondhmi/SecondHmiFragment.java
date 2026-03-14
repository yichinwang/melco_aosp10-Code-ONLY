/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.ddcsamplehmi.presentation.secondhmi;

import android.app.Fragment;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib.LogdogSerialExt;
import com.mitsubishielectric.ahu.hmi.ddcsamplehmi.R;

public class SecondHmiFragment extends Fragment implements SecondHmiContract.View {

    private static final String TAG = "DdcSampleHMI:SecondHmiFragment";
    // BuffId values is needed to apply permission from MELCO.
    private static final int SAMPLE_BUFFER_ID = 1000;

    private Button mBtnType3;
    private Button mBtnType4;
    private SecondHmiContract.Presenter mPresenter;

    /**
     * Lifecycle onCreateView.
     */
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "onCreateView()");

        View root = inflater.inflate(R.layout.fragment_second, container, false);

        mBtnType3 = root.findViewById(R.id.btnType3);
        mBtnType4 = root.findViewById(R.id.btnType4);

        mBtnType3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mPresenter.buttonType3Task();
            }
        });

        mBtnType4.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mPresenter.buttonType4Task();
            }
        });

        return root;
    }

    /**
     * Function to set Presenter instance to view.
     * @param presenter Presenter instance
     */
    @Override
    public void setPresenter(SecondHmiContract.Presenter presenter) {
        mPresenter = presenter;
    }

    /**
     * This function will be called when the DriverDistraction state change
     * @param isEnabled Enabled or Disabled status for Type3 Button
     */
    @Override
    public void setEnabledButtonType3(final boolean isEnabled) {
        getActivity().runOnUiThread(new Runnable() {
            @Override
            public void run() {
                mBtnType3.setEnabled(isEnabled);
            }
        });
    }

    /**
     * This function will be called when the DriverDistraction state change
     * @param isEnabled Enabled or Disabled status for Type4 Button
     */
    @Override
    public void setEnabledButtonType4(final boolean isEnabled) {
        getActivity().runOnUiThread(new Runnable() {
            @Override
            public void run() {
                mBtnType4.setEnabled(isEnabled);
            }
        });
    }

    /**
     * Lifecycle onDestroyView.
     */
    @Override
    public void onDestroyView() {
        mPresenter.unsubscribeTask();
        super.onDestroyView();
    }

    /**
     * This function returns whether Fragment is added to the screen or not
     * @return Whether fragment is added to the Screen
     */
    @Override
    public boolean isActive() {
        return isAdded();
    }
}
