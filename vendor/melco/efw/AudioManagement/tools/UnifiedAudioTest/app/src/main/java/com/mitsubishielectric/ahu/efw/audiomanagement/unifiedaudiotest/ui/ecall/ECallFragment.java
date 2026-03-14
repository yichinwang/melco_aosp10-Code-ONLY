package com.mitsubishielectric.ahu.efw.audiomanagement.unifiedaudiotest.ui.ecall;

import android.os.Bundle;
import android.support.annotation.NonNull;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.Spinner;

import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSignalProcessingService;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSourceIdConstants;
import com.mitsubishielectric.ahu.efw.audiomanagement.unifiedaudiotest.utils.ServiceConnector;

import com.mitsubishielectric.ahu.efw.audiomanagement.unifiedaudiotest.R;
import com.mitsubishielectric.ahu.efw.audiomanagement.unifiedaudiotest.ui.main.PageFragment;

import java.util.ArrayDeque;
import java.util.Queue;
import java.util.stream.IntStream;

public class ECallFragment extends PageFragment implements View.OnClickListener {
    private static final String LOG_TAG = ECallFragment.class.getSimpleName();

    private Integer mEndPointResult;
    private Queue<Integer> mEndPointResultQueue = new ArrayDeque<>();

    private AudioSignalProcessingService mSignalProcManager = null;
    private AudioModeManager mAudioModeManager = null;

    private int mSource = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ECALL; //ECALL

    private final String CONFIG_DATA_ECALL_16K_FILE = "SSE_ECALL_16K.scd";

    public ECallFragment withServices(ServiceConnector serviceConnector) {
        setServiceConnector(serviceConnector);
        setTitleResource(R.string.title_ecall);
        return this;
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState) {
        Log.d(LOG_TAG, "onCreateView T=" + Thread.currentThread().getId());

        View root = inflater.inflate(R.layout.fragment_ecall, container, false);

        mServiceConnector.registerDelayConstructor(this::onServicesConnected);

        if(mAudioModeManager == null){
            onServicesConnected();
        }

        Spinner mEndPointSpinner = root.findViewById(R.id.spinnerEndPointResult);
        mEndPointSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view,
                                       int position, long id) {
                mEndPointResult = position;
            }

            @Override
            public void onNothingSelected(AdapterView<?> arg0) {
                // nothing to do here
            }
        });

        ViewGroup ecallContent = root.findViewById(R.id.ecallContent);

        IntStream.range(0, ecallContent.getChildCount())
                .mapToObj(ecallContent::getChildAt)
                .filter(x -> (x instanceof Button))
                .forEach(x-> x.setOnClickListener(this));

        return root;
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.btnStartEcallUSB:
                startUSB();
                break;
            case R.id.btnStopEcallUSB:
                stopUSB();
                break;
            case R.id.btnStartEcallEAVB:
                startEAVB();
                break;
            case R.id.btnStopEcallEAVB:
                stopEAVB();
                break;
            case R.id.btnRegisterEndPointListener:
                registerEndPointListener();
                break;
            case R.id.btnUnregisterEndPointListener:
                unregisterEndPointListener();
                break;
            case R.id.btnAddToQueue:
                addResponseToQueue();
                break;
            case R.id.btnClearQueue:
                clearQueue();
                break;
            case R.id.exit:
                System.exit(0);
                break;
        }
    }


    private void onServicesConnected() {
        mSignalProcManager = mServiceConnector.getAudioSignalProcessingService();
        mAudioModeManager = mServiceConnector.getAudioModeManager();
    }

    private AudioModeManager.OnInformationActionListener mOnInformationActionListener =
            new AudioModeManager.OnInformationActionListener() {

                @Override
                public void onRequestInformationAction(int audioSourceId, int action,
                        @NonNull AudioModeManager.ReasonInfo reasonInfo) {
                    Log.d(LOG_TAG,
                            "onRequestInformationAction pid - " + Thread.currentThread().getId()
                                    + "  audioSourceId:  " + audioSourceId + "  Action: " + action);

                    switch (action) {
                        case AudioModeManager.ACTION_START:
                            Log.d(LOG_TAG, "Info start");
                            break;
                        case AudioModeManager.ACTION_PAUSE:
                            Log.d(LOG_TAG, "Info pause");
                            break;
                        case AudioModeManager.ACTION_STOP:
                            Log.d(LOG_TAG, "Info stop");
                            break;
                        case AudioModeManager.ACTION_WAIT:
                            Log.d(LOG_TAG, "Info wait");
                            break;
                        case AudioModeManager.ACTION_RESUME:
                            Log.d(LOG_TAG, "Info resume");
                            break;
                        case AudioModeManager.ACTION_DENY:
                            Log.d(LOG_TAG, "Info deny");
                            break;
                        default:
                            Log.e(LOG_TAG, "Unable to recognize entertainment command");
                    }
                }
            };

    private AudioModeManager.OnEndPointStreamChangeListener mOnEndPointStreamChangeListener =
            new AudioModeManager.OnEndPointStreamChangeListener() {
                @Override
                public void onEndPointStreamChangeAction(int action) {
                    Log.d(LOG_TAG, "onEndPointStreamChangeAction received: " + action);

                    Integer result = mEndPointResultQueue.poll();
                    if (result != null) {
                        mAudioModeManager.setEndPointStreamChangeResult(result);
                        Log.d(LOG_TAG, "onEndPointStreamChangeAction result: " + result);
                    } else {
                        Log.d(LOG_TAG, "EndPointResultQueue is empty");
                    }
                }
            };

    public void startUSB() {
        mAudioModeManager.startInterrupt(mSource, mOnInformationActionListener);

        Log.i(LOG_TAG, "Start USB" + mSignalProcManager.toString());
        mSignalProcManager.setMode(AudioSignalProcessingService.USECASE_ECALL_USB,
                AudioSignalProcessingService.SAMPLING_16000);
        mSignalProcManager.setConfigData(CONFIG_DATA_ECALL_16K_FILE);
        mSignalProcManager.start();
    }

    public void stopUSB() {
        mSignalProcManager = mServiceConnector.getAudioSignalProcessingService();
        AudioModeManager.getInstance().stopInterrupt(mSource, mOnInformationActionListener);
        mSignalProcManager.stop();
    }

    public void startEAVB() {
        mAudioModeManager.startInterrupt(mSource, mOnInformationActionListener);
        Log.i(LOG_TAG, "Start EAVB" + mSignalProcManager.toString());
        mSignalProcManager.setMode(AudioSignalProcessingService.USECASE_ECALL_EAVB,
                AudioSignalProcessingService.SAMPLING_16000);
        mSignalProcManager.setConfigData(CONFIG_DATA_ECALL_16K_FILE);
        mSignalProcManager.start();
        Log.i(LOG_TAG, "Started EAVB" + mSignalProcManager.toString());
    }

    public void stopEAVB() {
        mSignalProcManager = mServiceConnector.getAudioSignalProcessingService();
        AudioModeManager.getInstance().stopInterrupt(mSource, mOnInformationActionListener);
        mSignalProcManager.stop();
    }

    public void registerEndPointListener() {
        mAudioModeManager.registerOnEndPointStreamChangeListener(mOnEndPointStreamChangeListener);
        Log.i(LOG_TAG, "EndPointStreamChangeListener was registered");
    }

    public void unregisterEndPointListener() {
        mAudioModeManager.unregisterOnEndPointStreamChangeListener(mOnEndPointStreamChangeListener);
        Log.i(LOG_TAG, "EndPointStreamChangeListener was unregistered");
    }

    public void addResponseToQueue() {
        mEndPointResultQueue.offer(mEndPointResult);
        Log.i(LOG_TAG, "EndPointResult was added to queue: " + mEndPointResult);
    }

    public void clearQueue() {
        mEndPointResultQueue.clear();
        Log.i(LOG_TAG, "EndPointResult queue was cleared");
    }
}
