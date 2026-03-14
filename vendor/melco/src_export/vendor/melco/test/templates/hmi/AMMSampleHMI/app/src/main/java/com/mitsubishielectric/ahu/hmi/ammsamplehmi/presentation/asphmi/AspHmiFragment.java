/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.ammsamplehmi.presentation.asphmi;

import android.app.Fragment;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib.LogdogSerialExt;
import com.mitsubishielectric.ahu.hmi.ammsamplehmi.R;

public class AspHmiFragment extends Fragment implements AspHmiContract.View, View.OnClickListener {

    private static final String TAG = "AmmHMI:AspHmiFragment";
    private AspHmiContract.Presenter mPresenter;
    private static final int DEFAULT_SAMPLE_RATE = 8000;
    boolean initUI              = true;
    Spinner mSourceID           = null;
    TextView mTextSanpleRate    = null;
    TextView mTextResult        = null;
    Button mBtnEnable            = null;
    Button mBtnDisable           = null;
    Button mBtnStartAsp          = null;
    Button mBtnStopAsp           = null;
    Button mBtnMicGain           = null;
    Button mBtnMicMute           = null;
    Button mBtnConfigData        = null;
    Button mBtnMode              = null;
    // BuffId values is needed to apply permission from MELCO.
    private static final int SAMPLE_BUFFER_ID = 1000;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "onCreateView()");
        View root           = inflater.inflate(R.layout.asp_layout, container, false);

        mSourceID           = root.findViewById(R.id.source_id);
        mTextSanpleRate     = root.findViewById(R.id.sampleRateTextView);
        mTextResult         = root.findViewById(R.id.resultTextView);
        mBtnConfigData       = root.findViewById(R.id.setconfigdata);
        mBtnMode             = root.findViewById(R.id.setMode);
        mBtnMicMute          = root.findViewById(R.id.setmicmute);
        mBtnMicGain          = root.findViewById(R.id.setmicgain);
        mBtnStopAsp          = root.findViewById(R.id.stopAsp);
        mBtnStartAsp         = root.findViewById(R.id.startAsp);
        mBtnEnable           = root.findViewById(R.id.enable);
        mBtnDisable          = root.findViewById(R.id.disable);

        mBtnEnable.setOnClickListener(this);
        mBtnDisable.setOnClickListener(this);
        mBtnStartAsp.setOnClickListener(this);
        mBtnStopAsp.setOnClickListener(this);
        mBtnMicGain.setOnClickListener(this);
        mBtnMicMute.setOnClickListener(this);
        mBtnConfigData.setOnClickListener(this);
        mBtnMode.setOnClickListener(this);

        ArrayAdapter<CharSequence> sourceAdapter = ArrayAdapter.createFromResource(getActivity(),
            R.array.sourceId, android.R.layout.simple_spinner_item);
        sourceAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        mSourceID.setAdapter(sourceAdapter);
        mSourceID.setOnItemSelectedListener(mSourceIdListener);
        setSampleRateTextView(DEFAULT_SAMPLE_RATE);
        return root;
    }

    /**
     * Function to set Presenter instance to view.
     * @param presenter Presenter instance
     */
    @Override
    public void setPresenter(AspHmiContract.Presenter presenter) {
        mPresenter = presenter;
    }

    @Override
    public boolean isActive() {
        return isAdded();
    }

    /**
     * Update AMM service returing result to textview.
     * @param result string
     */
    @Override
    public void setResultTextView(final String result) {
        getActivity().runOnUiThread(new Runnable() {
            @Override
            public void run() {
                mTextResult.setText(result);
            }
        });
    }

    /**
     * Update UI sample rate based on source selection.
     * @param sampleRate rate
     */
    @Override
    public void setSampleRateTextView(final int sampleRate) {
        getActivity().runOnUiThread(new Runnable() {
            @Override
            public void run() {
                mTextSanpleRate.setText(getString(R.string.samplerate) + sampleRate);
            }
        });
    }

    /**
     * View.OnclickListener.
     * @param v clicked view.
     */
    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.enable:
                mPresenter.toggleAsp(true);
                break;
            case R.id.disable:
                mPresenter.toggleAsp(false);
                break;
            case R.id.setmicgain:
                mPresenter.setMicGain();
                break;
            case R.id.setmicmute:
                mPresenter.setMicMute();
                break;
            case R.id.setconfigdata:
                mPresenter.setConfigData();
                break;
            case R.id.setMode:
                mPresenter.setMode();
                break;
            case R.id.startAsp:
                mPresenter.enableAsp(true);
                break;
            case R.id.stopAsp:
                mPresenter.enableAsp(false);
                break;
            default:
                break;
        }
    }

    /**
     * Source ID spinner adapter.
     */
    private AdapterView.OnItemSelectedListener mSourceIdListener =
        new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int position, long l) {
                // To Fix crash when onItemSelected is called for initial time
                if(initUI) {
                    initUI = false;
                }
                else {
                    mPresenter.setSource(position);
                }
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
    };
}
