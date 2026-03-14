/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.ddcsamplehmi.presentation.firsthmi;

import android.app.Fragment;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib.LogdogSerialExt;
import com.mitsubishielectric.ahu.hmi.ddcsamplehmi.R;

public class FirstHmiFragment extends Fragment implements FirstHmiContract.View {

    private static final String TAG = "DdcSampleHMI:FirstHmiFragment";
    // BuffId values is needed to apply permission from MELCO.
    private static final int SAMPLE_BUFFER_ID = 1000;
    private FirstHmiContract.Presenter mPresenter;
    private Button mBtnType1;
    private Button mBtnType2;

    /**
     * Lifecycle onCreateView.
     */
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "onCreateView()");

        View root = inflater.inflate(R.layout.fragment_first, container, false);

        mBtnType1 = root.findViewById(R.id.btnType1);
        mBtnType2 = root.findViewById(R.id.btnType2);

        mBtnType1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mPresenter.buttonType1Task();
            }
        });

        mBtnType2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mPresenter.buttonType2Task();
            }
        });

        return root;
    }

    /**
     * Function to set Presenter instance to view.
     * @param presenter Presenter instance
     */
    @Override
    public void setPresenter(FirstHmiContract.Presenter presenter) {
        mPresenter = presenter;
    }

    /**
     * This function will be called when the DriverDistraction state change
     * @param isEnabled Enabled or Disabled status for Type1 Button
     */
    @Override
    public void setEnabledButtonType1(final boolean isEnabled) {
        getActivity().runOnUiThread(new Runnable() {
            @Override
            public void run() {
                mBtnType1.setEnabled(isEnabled);
            }
        });
    }

    /**
     * This function will be called when the DriverDistraction state change
     * @param isEnabled Enabled or Disabled status for Type2 Button
     */
    @Override
    public void setEnabledButtonType2(final boolean isEnabled) {
        getActivity().runOnUiThread(new Runnable() {
            @Override
            public void run() {
                mBtnType2.setEnabled(isEnabled);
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
