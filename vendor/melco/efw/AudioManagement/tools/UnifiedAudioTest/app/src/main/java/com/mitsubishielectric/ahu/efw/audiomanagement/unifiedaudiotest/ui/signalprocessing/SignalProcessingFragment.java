package com.mitsubishielectric.ahu.efw.audiomanagement.unifiedaudiotest.ui.signalprocessing;

import android.content.Context;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.Toast;

import com.mitsubishielectric.ahu.efw.audiomanagement.unifiedaudiotest.actions.SignalProcessingActions;

import com.mitsubishielectric.ahu.efw.audiomanagement.unifiedaudiotest.R;
import com.mitsubishielectric.ahu.efw.audiomanagement.unifiedaudiotest.ui.main.PageFragment;

public class SignalProcessingFragment extends PageFragment {

    private final String LOG_TAG = SignalProcessingFragment.class.getSimpleName();

    private SignalProcessingActions mActions;
    private Context mContext;
    private ViewGroup mRootView;

    public SignalProcessingFragment withActions(SignalProcessingActions actions) {
        setServiceConnector(actions.getServiceConnector());
        setTitleResource(R.string.title_signalprocessing);
        mActions = actions;
        mContext = mServiceConnector.getContext();
        return this;
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState) {
        Log.d(LOG_TAG, "onCreateView T=" + Thread.currentThread().getId());

        mRootView = (ViewGroup) inflater.inflate(R.layout.fragment_signalprocessing, container,
                false);

        assignListener(mRootView, R.id.btnGetGain, this::onBtnGetGain);
        assignListener(mRootView, R.id.btnSetGain, this::onBtnSetGain);
        assignListener(mRootView, R.id.btnMicMuteOn, this::onBtnMicMuteOn);
        assignListener(mRootView, R.id.btnMicMuteOff, this::onBtnMicMuteOff);
        assignListener(mRootView, R.id.btnGetMicMute, this::onBtnGetMicMute);
        assignListener(mRootView, R.id.btnSetConfigData, this::onBtnSetConfigData);
        assignListener(mRootView, R.id.btnSetMode, this::onBtnSetMode);

        assignListener(mRootView, R.id.btnStartSP, mActions::startSignalProcessing);
        assignListener(mRootView, R.id.btnStopSP, mActions::stopSignalProcessing);
        assignListener(mRootView, R.id.btnStartSPdebug, mActions::startSPDebug);
        assignListener(mRootView, R.id.btnStopSPdebug, mActions::stopSPDebug);
        assignListener(mRootView, R.id.btnEnableSP, mActions::enableSP);
        assignListener(mRootView, R.id.btnDisableSP, mActions::disableSP);

        return mRootView;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        mRootView = null;
    }

    private void onBtnGetGain() {
        int gain = mActions.getMicGain();
        Toast.makeText(mContext, "Mic gain is: " + gain, Toast.LENGTH_SHORT).show();
    }

    private void onBtnSetGain() {
        int gain = ((SeekBar) mRootView.findViewById(R.id.seekMicGain)).getProgress() - 20;
        mActions.setMicGain(gain);
    }

    private void onBtnMicMuteOn() {
        mActions.setMicMute(true);
    }

    private void onBtnMicMuteOff() {
        mActions.setMicMute(false);
    }

    private void onBtnGetMicMute() {
        boolean micMute = mActions.getMicMute();
        Toast.makeText(mContext, "Mic gain is: " + (micMute ? "ON" : "OFF"),
                Toast.LENGTH_SHORT).show();
    }

    private void onBtnSetConfigData() {
        Spinner spinnerIds = mRootView.findViewById(R.id.spinnerIds);
        String textId = spinnerIds.getSelectedItem().toString();
        mActions.setSignalProcessingConfigData(textId);
    }

    private void onBtnSetMode() {
        int sampleRate = ((Spinner) mRootView.findViewById(R.id.spinnerSampleRate))
                .getSelectedItemPosition();
        int useCase = ((Spinner) mRootView.findViewById(R.id.spinnerUseCase))
                .getSelectedItemPosition();
        mActions.setSampleRate(sampleRate);
        mActions.setUseCase(useCase);
        mActions.setSignalProcessingMode();
    }
}
