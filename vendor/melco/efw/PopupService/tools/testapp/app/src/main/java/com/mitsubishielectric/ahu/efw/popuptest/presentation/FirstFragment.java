/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.popuptest.presentation;

import android.app.Fragment;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.NumberPicker;
import android.widget.Switch;
import android.widget.TextView;
import com.mitsubishielectric.ahu.efw.popuptest.R;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class FirstFragment extends Fragment implements FirstContract.View {

    private static final String TAG = "PopupTest:FirstFragment";
    private FirstContract.Presenter mPresenter;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        Log.d(TAG, "onCreateView()");

        View root = inflater.inflate(R.layout.fragment_first, container, false);
        fillLayout(root);

        return root;
    }

    private void fillLayout(View root) {
        final EditText message = root.findViewById(R.id.editText1);
        final Switch swtchConsumeOutsideTouches = root.findViewById(R.id.swtchConsumeOutsideTouches);
        final Switch swtchShade = root.findViewById(R.id.swtchShade);
        final Switch swtchCanceledOnTouchOutside = root.findViewById(R.id.swtchCanceledOnTouchOutside);
        final NumberPicker npDisplayTime = root.findViewById(R.id.npDisplayTime);
        npDisplayTime.setMaxValue(20);  // max timeout is 20 seconds
        npDisplayTime.setMinValue(0);  // infinite popup
        npDisplayTime.setValue(14);

        final EditText message2 = root.findViewById(R.id.editText2);
        final Switch swtchConsumeOutsideTouches2 = root.findViewById(R.id.swtchConsumeOutsideTouches2);
        final Switch swtchShade2 = root.findViewById(R.id.swtchShade2);
        final Switch swtchCanceledOnTouchOutside2 = root.findViewById(R.id.swtchCanceledOnTouchOutside2);
        final NumberPicker npDisplayTime2 = root.findViewById(R.id.npDisplayTime2);
        npDisplayTime2.setMaxValue(20);  // max timeout is 20 seconds
        npDisplayTime2.setMinValue(0);  // infinite popup
        npDisplayTime2.setValue(4);
        final EditText etTimeoutDelay2 = root.findViewById(R.id.etTimeoutDelay2);

        Button button1 = root.findViewById(R.id.button1);
        button1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                processClick(message, swtchConsumeOutsideTouches, swtchShade,
                        swtchCanceledOnTouchOutside, npDisplayTime);
                ExecutorService executor = Executors.newSingleThreadExecutor();
                executor.execute(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            Integer nTimeoutDelay2 = Integer.parseInt(etTimeoutDelay2.getText().toString());

                            Thread.sleep(nTimeoutDelay2.intValue() * 1000);
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }
                        processClick(message2, swtchConsumeOutsideTouches2, swtchShade2,
                                swtchCanceledOnTouchOutside2, npDisplayTime2);
                    }
                });
            }
        });
    }

    private void processClick(EditText message, Switch swtchConsumeOutsideTouches, Switch swtchShade,
                              Switch swtchCanceledOnTouchOutside, NumberPicker npDisplayTime) {
        String text = message.getText().toString();
        boolean consumeOutsideTouches = swtchConsumeOutsideTouches.isChecked();
        boolean shade = swtchShade.isChecked();
        boolean cancelendOnTouch = swtchCanceledOnTouchOutside.isChecked();
        int displayTime = npDisplayTime.getValue();
        mPresenter.button1Task(text, consumeOutsideTouches, shade, cancelendOnTouch,
                displayTime);
    }

    /**
     * Function to set Presenter instance to view.
     * @param presenter Presenter instance
     */
    @Override
    public void setPresenter(FirstContract.Presenter presenter) {
        mPresenter = presenter;
    }

    @Override
    public boolean isActive() {
        return isAdded();
    }
}
