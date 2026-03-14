package com.mitsubishielectric.ahu.efw.audiomanagement.unifiedaudiotest.actions;

import android.util.Log;

import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSignalProcessingService;
import com.mitsubishielectric.ahu.efw.audiomanagement.unifiedaudiotest.command.ICommandSetup;
import com.mitsubishielectric.ahu.efw.audiomanagement.unifiedaudiotest.command.IHandleCommand;
import com.mitsubishielectric.ahu.efw.audiomanagement.unifiedaudiotest.ui.signalprocessing.SignalProcessingFragment;
import com.mitsubishielectric.ahu.efw.audiomanagement.unifiedaudiotest.utils.ServiceConnector;

import java.util.Map;

public class SignalProcessingActions implements ICommandSetup {
    private final String LOG_TAG = SignalProcessingFragment.class.getSimpleName();
    private final String MEASURE_TAG = "AudioSignalProcessingServiceTimeMeasure";

    private int mSampleRate;
    private int mUseCase;

    private final ServiceConnector mServiceConnector;
    private AudioSignalProcessingService mSignalProcManager;

    public SignalProcessingActions(ServiceConnector serviceConnector) {
        mServiceConnector = serviceConnector;
        mServiceConnector.registerDelayConstructor(this::onServiceConnected);
    }

    private void onServiceConnected() {
        mSignalProcManager = mServiceConnector.getAudioSignalProcessingService();
    }

    public int getMicGain() {
        int gain = mSignalProcManager.getMicGain();
        Log.d(LOG_TAG, "Mic gain is: " + gain);
        return gain;
    }

    public void setMicGain(int gain) {
        Log.d(LOG_TAG, "Setting mic gain to: " + gain);
        mSignalProcManager.setMicGain(gain);
    }

    public boolean getMicMute() {
        boolean mute = mSignalProcManager.getMicMute();
        Log.d(LOG_TAG, "Mic mute is: " + onOffStr(mute));
        return mute;
    }

    public void setMicMute(boolean mute) {
        Log.d(LOG_TAG, "Setting mic mute to " + onOffStr(mute));
        mSignalProcManager.setMicMute(mute);
    }

    public void setSignalProcessingMode() {
        Log.d(LOG_TAG, "Setting mode with sRate: " + mSampleRate + " and : uCase" + mUseCase);
        Log.d(MEASURE_TAG, "Setting mode with sRate: " + mSampleRate + " and : uCase" + mUseCase);
        long start = System.currentTimeMillis();
        mSignalProcManager.setMode(mUseCase , mSampleRate);
        long end = System.currentTimeMillis();
        Log.d(MEASURE_TAG, String.format("setMode took %d ms", end - start));
    }

    public void setSignalProcessingConfigData(String textId) {
        Log.d(LOG_TAG, "Sending config data to SignalProcessingService");
        Log.d(LOG_TAG, "Id is: " + textId);
        Log.d(LOG_TAG, "Set config data with name: " + textId);
        long start = System.currentTimeMillis();
        mSignalProcManager.setConfigData(textId);
        long end = System.currentTimeMillis();
        Log.d(MEASURE_TAG, String.format("setConfigData took %d ms", end - start));
    }

    public void startSignalProcessing() {
        Log.d(LOG_TAG, "Starting SignalProcessing");
        Log.d(MEASURE_TAG, "Starting SignalProcessing");
        long start = System.currentTimeMillis();
        mSignalProcManager.start();
        long end = System.currentTimeMillis();
        Log.d(MEASURE_TAG, String.format("start signal processing took %d ms", end - start));
    }

    public void stopSignalProcessing() {
        Log.d(LOG_TAG, "Stopping SignalProcessing");
        mSignalProcManager.stop();
    }

    public void startSPDebug() {
        Log.d(LOG_TAG, "Starting SignalProcessing debug service");
        mSignalProcManager.startAudioSignalProcessingDebugService();
    }

    public void stopSPDebug() {
        Log.d(LOG_TAG, "Stopping SignalProcessing debug service");
        mSignalProcManager.stopAudioSignalProcessingDebugService();    }

    public void enableSP() {
        Log.d(LOG_TAG, "Enabling SignalProcessing service");
        mSignalProcManager.enable();
    }

    public void disableSP() {
        Log.d(LOG_TAG, "Disabling SignalProcessing service");
        mSignalProcManager.disable();
    }

    private String onOffStr(boolean val) {
        return val ? "ON" : "OFF";
    }

    @Override
    public void setupCommandCallbacks(Map<String, IHandleCommand> callbacks) {

        callbacks.put("SP_getMicGain", (n, v) -> getMicGain());
        callbacks.put("SP_setMicGain", (n, v) -> setMicGain((int)v));
        callbacks.put("SP_getMicMute", (n, v) -> getMicMute());
        callbacks.put("SP_setMicMute", (n, v) -> setMicMute((boolean)v));

        callbacks.put("SP_setSampleRate", (n, v) -> setSampleRate((int)v));
        callbacks.put("SP_setUseCase", (n, v) -> setUseCase((int)v));
        callbacks.put("SP_setProcessingMode", (n, v) -> setSignalProcessingMode());
        callbacks.put("SP_setConfigData", (n, v) -> setSignalProcessingConfigData(v.toString()));

        callbacks.put("SP_startSP", (n, v) -> startSignalProcessing());
        callbacks.put("SP_stopSP", (n, v) -> stopSignalProcessing());
        callbacks.put("SP_startSPDebug", (n, v) -> startSPDebug());
        callbacks.put("SP_stopSPDebug", (n, v) -> stopSPDebug());
        callbacks.put("SP_enableSP", (n, v) -> enableSP());
        callbacks.put("SP_disableSP", (n, v) -> disableSP());
    }

    @Override
    public void close() {
        // Possibly need to stop and disable SP?
    }

    public ServiceConnector getServiceConnector() {
        return mServiceConnector;
    }

    public void setSampleRate(int sampleRate) {
        mSampleRate = sampleRate;
    }

    public void setUseCase(int useCase) {
        mUseCase = useCase;
    }
}
