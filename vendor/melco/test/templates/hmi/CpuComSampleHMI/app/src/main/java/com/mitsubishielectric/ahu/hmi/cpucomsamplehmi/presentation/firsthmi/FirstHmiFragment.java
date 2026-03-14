/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.cpucomsamplehmi.presentation.firsthmi;

import android.app.Fragment;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib.LogdogSerialExt;
import com.mitsubishielectric.ahu.hmi.cpucomsamplehmi.R;

public class FirstHmiFragment extends Fragment implements FirstHmiContract.View {

    private static final String TAG = "CpuComSampleHMI:FirstHmiFragment";

    // BuffId values is needed to apply permission from MELCO.
    private static final int SAMPLE_BUFFER_ID = 1000;

    private FirstHmiContract.Presenter mPresenter;
    private TextView mTextView1;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "onCreateView()");

        View root = inflater.inflate(R.layout.fragment_first, container, false);

        //Button1
        Button button1 = root.findViewById(R.id.button1);
        button1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mPresenter.button1Task();
            }
        });

        //Button2
        Button button2 = root.findViewById(R.id.button2);
        button2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mPresenter.button2Task();
            }
        });

        //TextView1
        mTextView1 = root.findViewById(R.id.textView1);

        return root;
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

    @Override
    public boolean isActive() {
        return isAdded();
    }

    /**
     * Function to set text to UI that get from service.
     *
     * @param message Text that get from service.
     */
    @Override
    public void showTextView1(final String message) {
        LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "showTextView1():" + message);

        getActivity().runOnUiThread(new Runnable() {
            @Override
            public void run() {
                mTextView1.setText(message);
            }
        });
    }
}
