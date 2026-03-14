/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.popupsamplehmi.presentation.firsthmi;

import android.app.Fragment;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib.LogdogSerialExt;
import com.mitsubishielectric.ahu.hmi.popupsamplehmi.R;

public class FirstHmiFragment extends Fragment implements FirstHmiContract.View {

    private static final String TAG = "PopupSampleHMI:FirstHmiFragment";
    private FirstHmiContract.Presenter mPresenter;

    // BuffId values is needed to apply permission from MELCO.
    private static final int SAMPLE_BUFFER_ID = 1000;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "onCreateView()");

        View root = inflater.inflate(R.layout.fragment_first, container, false);

        final EditText message = root.findViewById(R.id.editText1);
        Button button1 = root.findViewById(R.id.button1);
        button1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String text = message.getText().toString();
                mPresenter.button1Task(text);
            }
        });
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
}
