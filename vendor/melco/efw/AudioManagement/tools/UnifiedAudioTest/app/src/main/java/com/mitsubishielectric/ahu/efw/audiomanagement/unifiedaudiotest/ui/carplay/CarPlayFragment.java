package com.mitsubishielectric.ahu.efw.audiomanagement.unifiedaudiotest.ui.carplay;

import static android.content.Context.AUDIO_SERVICE;
import static android.content.Context.BIND_AUTO_CREATE;

import android.Manifest;
import android.app.Activity;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.PackageManager;
import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioRecord;
import android.media.AudioTrack;
import android.media.MediaRecorder;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.support.annotation.NonNull;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioMicManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSignalProcessingService;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSourceIdConstants;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.audiomanagement.unifiedaudiotest.utils.ServiceConnector;

import com.mitsubishielectric.ahu.efw.audiomanagement.unifiedaudiotest.R;
import com.mitsubishielectric.ahu.efw.audiomanagement.unifiedaudiotest.ui.main.PageFragment;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Locale;

public class CarPlayFragment extends PageFragment {
    private static final String ESM_SERVICE = "ExtSrvMngService";
    private static final String ESM_PACKAGE =
            "com.mitsubishielectric.ahu.efw.extendedservicemanager";
    private static final String AMM_PACKAGE =
            "com.mitsubishielectric.ahu.efw.audiomanagement";
    private static final String AUDIO_MODE_SERVICE = "AudioModeService";

    // All differences between R1L(gen2) and HAC are above this comment
    // The corresponding sources should be identical below

    private static String LOG_TAG = "callHalFromApp64";

    private final String CONFIG_DATA_AA_VR_FILE = "SSE_AA_VR.scd";
    private final String CONFIG_DATA_CP_FT_FILE = "SSE_CP_FT.scd";
    private final String CONFIG_DATA_CP_SIRI_FILE = "SSE_CP_Siri.scd";
    private final String CONFIG_DATA_CP_TEL_8K_FILE = "SSE_CP_Tel_NB.scd";
    private final String CONFIG_DATA_CP_TEL_16K_FILE = "SSE_CP_Tel_WB.scd";
    private final String CONFIG_DATA_CP_TEL_32K_FILE = "SSE_CP_Tel_SWB.scd";
    private final String CONFIG_DATA_CP_TEL_48K_FILE = "SSE_CP_Tel_FB.scd";

    private final int READ_BUFFER_SIZE = 1024;

    private boolean startPlay = false;
    private boolean startRead = false;

    private final int MUSIC = 1;
    private final int SINE = 0;

    private final int CARPLAY_TELEPHONY_NB = 97;
    private final int CARPLAY_TELEPHONY_WB = 64;
    private final int CARPLAY_TELEPHONY_SWB = 110;
    private final int CARPLAY_TELEPHONY_FB = 111;
    private final int CARPLAY_FACETIME = 65;
    private final int CARPLAY_SPEECHRECOGNITION = 66;
    private final int AA_MICROPHONE = 60;

    private final int RATE_8000 = 8000;
    private final int RATE_16000 = 16000;
    private final int RATE_24000 = 24000;
    private final int RATE_32000 = 32000;
    private final int RATE_48000 = 48000;
    private String configData = null;
    private int mSampleRateDm = RATE_8000;
    private int mSampleRateFw = RATE_8000;
    private int mSource = 64;
    private int mSoundType = SINE;
    private int signalProcessingSampling = AudioSignalProcessingService.SAMPLING_8000;

    private final int PLAY_WAIT_FOR_STOP = 100;
    private final int PLAY_WAIT_FOR_LOOP = 10000;

    private boolean CarPlay = false;

    private boolean readInterrupt = false;
    private boolean writeInterrupt = false;

    private AudioRecord audioRecord;
    private AudioTrack audioTrack;

    boolean stopLoop = false;
    private Thread loop = null;
    private Thread loop_play = null;
    private Thread loop_read = null;

    TextView tvSampleRate = null;

    private OnMicEventListener mOnMicEventListener = new OnMicEventListener();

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

    public CarPlayFragment withServices(ServiceConnector serviceConnector) {
        setServiceConnector(serviceConnector);
        setTitleResource(R.string.title_carplay);
        return this;
    }

    public byte[] readFile(String filename) {
        File file = new File(filename);
        if (!file.exists()) {
            Log.e(LOG_TAG, "filename:" + filename
                    + " is not exist return");
            return null;
        }

        try (
            ByteArrayOutputStream bos = new ByteArrayOutputStream((int) file.length());
            BufferedInputStream in = new BufferedInputStream(new FileInputStream(file));
        ) {
            byte[] buffer = new byte[READ_BUFFER_SIZE];
            int len = 0;
            while (-1 != (len = in.read(buffer, 0, READ_BUFFER_SIZE))) {
                bos.write(buffer, 0, len);
            }
            return bos.toByteArray();
        } catch (IOException ioException) {
            Log.e(LOG_TAG, "read ioException :" + ioException.toString());
            return null;
        }
    }

    class OnMicEventListener implements AudioMicManager.OnMicEventListener {
        @Override
        public void onMicEvent(int micEvent) {
            switch (micEvent) {
                case AudioMicManager.EVENT_GRANTED:
                    Log.d(LOG_TAG, "OnMicEventListener EVENT_GRANTED"
                            + Thread.currentThread().getId());
                    startLoopTread();
                    break;
                case AudioMicManager.EVENT_RELEASE_NOTIFICATION:
                    Log.d(LOG_TAG, "OnMicEventListener EVENT_RELEASE_NOTIFICATION"
                            + Thread.currentThread().getId());
                    break;
                case AudioMicManager.EVENT_NOT_GRANTED:
                    Log.d(LOG_TAG, "OnMicEventListener EVENT_NOT_GRANTED"
                            + Thread.currentThread().getId());
                    break;
                case AudioMicManager.EVENT_ERROR:
                    Log.d(LOG_TAG, "OnMicEventListener EVENT_ERROR"
                            + Thread.currentThread().getId());
                    break;
            }
        }
    }

    private AdapterView.OnItemSelectedListener sourceIdListener =
            new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                    switch (i) {
                        case 0:
                            mSource = CARPLAY_TELEPHONY_NB;
                            tvSampleRate.setText(String.valueOf(RATE_8000));
                            mSampleRateFw = RATE_8000;
                            configData = CONFIG_DATA_CP_TEL_8K_FILE;
                            signalProcessingSampling = AudioSignalProcessingService.SAMPLING_8000;
                            break;
                        case 1:
                            mSource = CARPLAY_TELEPHONY_WB;
                            tvSampleRate.setText(String.valueOf(RATE_16000));
                            mSampleRateFw = RATE_16000;
                            configData = CONFIG_DATA_CP_TEL_16K_FILE;
                            signalProcessingSampling = AudioSignalProcessingService.SAMPLING_16000;
                            break;
                        case 2:
                            mSource = CARPLAY_FACETIME;
                            tvSampleRate.setText(String.valueOf(RATE_24000));
                            mSampleRateFw = RATE_24000;
                            configData = CONFIG_DATA_CP_FT_FILE;
                            signalProcessingSampling = AudioSignalProcessingService.SAMPLING_24000;
                            break;
                        case 3:
                            mSource = CARPLAY_SPEECHRECOGNITION;
                            tvSampleRate.setText(String.valueOf(RATE_24000));
                            mSampleRateFw = RATE_24000;
                            configData = CONFIG_DATA_CP_SIRI_FILE;
                            signalProcessingSampling = AudioSignalProcessingService.SAMPLING_24000;
                            break;
                        case 4:
                            mSource = AA_MICROPHONE;
                            tvSampleRate.setText(String.valueOf(RATE_16000));
                            mSampleRateFw = RATE_16000;
                            configData = CONFIG_DATA_AA_VR_FILE;
                            signalProcessingSampling = AudioSignalProcessingService.SAMPLING_16000;
                            break;
                        case 5:
                            mSource = CARPLAY_TELEPHONY_SWB;
                            tvSampleRate.setText(String.valueOf(RATE_32000));
                            mSampleRateFw = RATE_32000;
                            configData = CONFIG_DATA_CP_TEL_32K_FILE;
                            signalProcessingSampling = AudioSignalProcessingService.SAMPLING_32000;
                            break;
                        case 6:
                            mSource = CARPLAY_TELEPHONY_FB;
                            tvSampleRate.setText(String.valueOf(RATE_48000));
                            mSampleRateFw = RATE_48000;
                            configData = CONFIG_DATA_CP_TEL_48K_FILE;
                            signalProcessingSampling = AudioSignalProcessingService.SAMPLING_48000;
                            break;
                    }
                }

                @Override
                public void onNothingSelected(AdapterView<?> adapterView) {

                }
            };

//    private AdapterView.OnItemSelectedListener sampleRateFwListener = new AdapterView
// .OnItemSelectedListener()
//    {
//        @Override
//        public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
//            mSampleRateFw = Integer.parseInt(adapterView.getItemAtPosition(i).toString());
//        }
//
//        @Override
//        public void onNothingSelected(AdapterView<?> adapterView) {
//
//        }
//    };

//    private AdapterView.OnItemSelectedListener sampleRateDmListener = new AdapterView
// .OnItemSelectedListener()
//    {
//        @Override
//        public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
//            mSampleRateDm = Integer.parseInt(adapterView.getItemAtPosition(i).toString());
//        }
//
//        @Override
//        public void onNothingSelected(AdapterView<?> adapterView) {
//
//        }
//    };

    private AdapterView.OnItemSelectedListener soundTypeListener =
            new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                    mSoundType = i;
                }

                @Override
                public void onNothingSelected(AdapterView<?> adapterView) {

                }
            };

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        Log.d(LOG_TAG, "onCreateView T=" + Thread.currentThread().getId());

        View root = inflater.inflate(R.layout.fragment_carplay, container, false);


        Spinner sourceId = root.findViewById(R.id.carPlaySourceId);
        Spinner soundType = root.findViewById(R.id.carPlaySoundType);
        tvSampleRate = root.findViewById(R.id.sampleRateTV);

        ArrayAdapter<CharSequence> sourceAdapter = ArrayAdapter.createFromResource(
                mServiceConnector.getContext(), R.array.carPlaySourceId,
                android.R.layout.simple_spinner_item);
        sourceAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        sourceId.setAdapter(sourceAdapter);
        sourceId.setOnItemSelectedListener(sourceIdListener);

        ArrayAdapter<CharSequence> soundTypeAdapter = ArrayAdapter.createFromResource(
                mServiceConnector.getContext(), R.array.carPlaySoundTypes,
                android.R.layout.simple_spinner_item);
        soundTypeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        soundType.setAdapter(soundTypeAdapter);
        soundType.setOnItemSelectedListener(soundTypeListener);

        assignListener(root, R.id.btnCarPlayStart, this::Start_CarPlay);
        assignListener(root, R.id.btnCarPlayStop, this::Stop_CarPlay);
        assignListener(root, R.id.btnCarPlayStartLoop, this::Start_Loop);
        assignListener(root, R.id.btnCarPlayStopLoop, this::Stop_Loop);
        assignListener(root, R.id.btnCarPlayStartRecordFile, this::Start_ToFile);
        assignListener(root, R.id.btnCarPlayStopRecordFile, this::Stop_ToFile);
        assignListener(root, R.id.btnCarPlayStartWriteFile, this::Start_FromFile);
        assignListener(root, R.id.btnCarPlayStopWriteFile, this::Stop_FromFile);
        assignListener(root, R.id.btnCarPlayStartAudio8to16, this::Start_Audio_Plays_8to16);
        assignListener(root, R.id.btnCarPlayStartAudio16to8, this::Start_Audio_Plays_16to8);
        assignListener(root, R.id.btnCarPlayStartInterrupt, this::Start_Interrupt);
        assignListener(root, R.id.btnCarPlayStartCheck, this::CheckAudioPaths);
        assignListener(root, R.id.btnCarPlayStopInterrupt, this::Stop_Interrupt);
        assignListener(root, R.id.btnCarPlayEnable, this::enableSignalProcessing);
        assignListener(root, R.id.btnCarPlayDisable, this::disableSignalProcessing);
        assignListener(root, R.id.btnCarPlayReinit, this::ReInit_Services);

        return root;
    }


    @Override
    public void onDestroy() {
        super.onDestroy();
        if (CarPlay) {
            mServiceConnector.getAudioSignalProcessingService().stop();
            mServiceConnector.getAudioManager().setParameters("CAR_PLAY_AA=false");
        }
    }

    public void enableSignalProcessing(View view) {
        mServiceConnector.getAudioSignalProcessingService().enable();
    }

    public void disableSignalProcessing(View view) {
        mServiceConnector.getAudioSignalProcessingService().disable();
    }

    public void Start_CarPlay(View view) {
        CarPlay = true;
        if (configData == null) {
            return;
        }

        if (configData.equals(CONFIG_DATA_AA_VR_FILE)) {
            mServiceConnector.getAudioSignalProcessingService()
                    .setMode(AudioSignalProcessingService.USECASE_MIC_ONLY,
                            signalProcessingSampling);
        } else {
            mServiceConnector.getAudioSignalProcessingService()
                    .setMode(AudioSignalProcessingService.USECASE_CARPLAY,
                            signalProcessingSampling);
        }
        mServiceConnector.getAudioSignalProcessingService().setConfigData(configData);
        mServiceConnector.getAudioSignalProcessingService().start();
    }

    public void Stop_CarPlay(View view) {
        CarPlay = false;
        mServiceConnector.getAudioSignalProcessingService().stop();
    }

    public void Start_Loop(View view) {
        mServiceConnector.getAudioModeManager().startInterrupt(mSource, mOnInformationActionListener);

        mServiceConnector.getAudioMicManager().requestMic(AudioSourceIdConstants
                .AUDIOSOURCE_ID_INF_ANDROIDAUTO_MICROPHONE,mOnMicEventListener);
//        startLoopTread();
    }

    public void Stop_Loop(View view) {
        mServiceConnector.getAudioModeManager().stopInterrupt(mSource, mOnInformationActionListener);

        mServiceConnector.getAudioMicManager().releaseMic(AudioSourceIdConstants
                .AUDIOSOURCE_ID_INF_ANDROIDAUTO_MICROPHONE,mOnMicEventListener);
        stopLoopTread();
    }

    public void Start_Interrupt(View view) {
        mServiceConnector.getAudioModeManager().startInterrupt(mSource, mOnInformationActionListener);
    }
    public void Stop_Interrupt(View view) {
        try {
            mServiceConnector.getAudioModeManager().stopInterrupt(mSource, mOnInformationActionListener);
        } catch (IllegalStateException e) {
            Log.d(LOG_TAG, "IllegalStateException: " + e.getMessage());
        }
    }

    public void CheckAudioPaths(View view) {
        Log.d(LOG_TAG, "Check audio Paths ");
        checkAllRoute();
        //checkAllRoute();
    }

    public void startLoopTread(){
        loop = new Thread() {
            @Override
            public void run() {
                try {
                    recordAndPlay();
                } catch (IOException e) {
                    Log.e(LOG_TAG, "startLoopThread IOException: ", e);
                }
            }
        };
        stopLoop = false;
        loop.start();
    }

    public void stopLoopTread(){
        stopLoop = true;
        try {
            loop.join();
        } catch (InterruptedException e) {
            Log.e(LOG_TAG, "stop interrupted: ", e);
            Thread.currentThread().interrupt();
        }
    }

    private int bufferSizeFrames(int sampleRate) {
        switch (sampleRate) {
            case RATE_8000:
                return 128;
            case RATE_16000:
            case RATE_24000:
            default:
                return 256;
        }
    }


    private void recordAndPlay() throws IOException {
        short[] lin = new short[3840];//3840
        int num = 0;

        //mAudioManager.setMode(AudioManager.MODE_IN_CALL);
        startAR();
        startAT();

        while (!stopLoop) {
            num = audioRecord.read(lin, 0, 256);
            Log.i("audio_", "underruns: " + audioTrack.getUnderrunCount());
            audioTrack.write(lin, 0, num);
        }
        stopAT();
        stopAR();
    }

    private void startAR() {
        int min = AudioRecord.getMinBufferSize(mSampleRateFw, AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT);

        audioRecord = new AudioRecord.Builder()
                .setAudioSource(MediaRecorder.AudioSource.MIC)
                .setAudioFormat(new AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(mSampleRateFw)
                        .setChannelMask(AudioFormat.CHANNEL_IN_MONO)
                        .build())
                .setBufferSizeInBytes(bufferSizeFrames(mSampleRateFw) * 2)
                .build();

        audioRecord.startRecording();
    }

    private void stopAR() {
        if (audioRecord != null) {
            audioRecord.stop();
            audioRecord.release();
            audioRecord = null;
        }
    }

    private void startAT() {
        int maxJitter = AudioTrack.getMinBufferSize(mSampleRateFw, AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT);
        AudioAttributes attr = null;
        AudioAttributes.Builder builder = null;

//        if (mSource == CARPLAY_TELEPHONY_NB) {
//            builder = new AudioAttributes.Builder()
//                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
//                    .setUsage(AudioAttributes.USAGE_VOICE_COMMUNICATION);
//        } else {
        attr = mServiceConnector.getAudioModeManager().getAudioAttributes(mSource);
//        builder = new AudioAttributes.Builder()
//                .setContentType(attr.getContentType())
//                .setUsage(attr.getUsage());
//        }

//        AudioAttributes.Builder builder = new AudioAttributes.Builder()
//                .setContentType(attr.getContentType())
//                .setUsage(attr.getUsage());
//        try {
//            if (mSampleRateFw == RATE_24000) {
//                builder = setTag(builder, 8);
//            }
//            else if (mSampleRateFw == RATE_16000)
//            {
//                builder = setTag(builder, 4);
//            }
//            else
//            {
//                builder = setTag(builder, 32);
//            }
//        } catch (InvocationTargetException e) {
//            e.printStackTrace();
//        } catch (IllegalAccessException e) {
//            e.printStackTrace();
//        } catch (NoSuchMethodException e) {
//            e.printStackTrace();
//        }

        audioTrack = new AudioTrack.Builder()
                .setAudioAttributes(attr)
                .setAudioFormat(new AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(mSampleRateFw)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build())
                .setBufferSizeInBytes(bufferSizeFrames(mSampleRateFw) * 2)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .setPerformanceMode(AudioTrack.PERFORMANCE_MODE_LOW_LATENCY)
                .build();

        /*audioTrack = new AudioTrack.Builder()
                .setAudioAttributes(mServiceConnector.getAudioModeManager().getAudioAttributes(mSource))
                .setAudioFormat(new AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(mSampleRateFw)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build())
                .setBufferSizeInBytes(maxJitter)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build();*/

        audioTrack.play();
        Log.i("audio", "audio_track sample rate: " + audioTrack.getSampleRate());
    }


    private void checkAllRoute() {
        int maxJitter = AudioTrack.getMinBufferSize(mSampleRateFw, AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT);
        AudioAttributes attr = null;
        AudioAttributes.Builder builder = null;
        ArrayList<AudioTrack> listAudioTracks = new ArrayList<>(5);

        AudioTrack at;

        //type: Entertainment
        mSource = 56;

        attr = mServiceConnector.getAudioModeManager().getAudioAttributes(mSource);
        Log.e("audio dbg", "source " + mSource);


        at = new AudioTrack.Builder()
                .setAudioAttributes(attr)
                .setAudioFormat(new AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(48000)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build())
                .setBufferSizeInBytes(bufferSizeFrames(mSampleRateFw) * 2)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .setPerformanceMode(AudioTrack.PERFORMANCE_MODE_LOW_LATENCY)
                .build();
        at.play();

        Log.i("audio", "audio_track sample rate: " + at.getSampleRate());
        listAudioTracks.add(at);

        //type: Navi
        mSource = 57;

        attr = mServiceConnector.getAudioModeManager().getAudioAttributes(mSource);
        Log.e("audio dbg", "source " + mSource);

        at = new AudioTrack.Builder()
                .setAudioAttributes(attr)
                .setAudioFormat(new AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(mSampleRateFw)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build())
                .setBufferSizeInBytes(bufferSizeFrames(mSampleRateFw) * 2)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .setPerformanceMode(AudioTrack.PERFORMANCE_MODE_LOW_LATENCY)
                .build();
        at.play();

        Log.i("audio", "audio_track sample rate: " + at.getSampleRate());
        listAudioTracks.add(at);

        //type: Tel_XX
        mSource = 60;

        attr = mServiceConnector.getAudioModeManager().getAudioAttributes(mSource);
        Log.e("audio dbg", "source " + mSource);

        at = new AudioTrack.Builder()
                .setAudioAttributes(attr)
                .setAudioFormat(new AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(48000)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build())
                .setBufferSizeInBytes(bufferSizeFrames(mSampleRateFw) * 2)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .setPerformanceMode(AudioTrack.PERFORMANCE_MODE_LOW_LATENCY)
                .build();
        at.play();

        Log.i("audio", "audio_track sample rate: " + at.getSampleRate());
        listAudioTracks.add(at);

        //Type: alternate
        mSource = 69;

        attr = mServiceConnector.getAudioModeManager().getAudioAttributes(mSource);
        Log.e("audio dbg", "source " + mSource);

        at = new AudioTrack.Builder()
                .setAudioAttributes(attr)
                .setAudioFormat(new AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(48000)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build())
                .setBufferSizeInBytes(bufferSizeFrames(mSampleRateFw) * 2)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .setPerformanceMode(AudioTrack.PERFORMANCE_MODE_LOW_LATENCY)
                .build();
        at.play();

        Log.i("audio", "audio_track sample rate: " + at.getSampleRate());
        listAudioTracks.add(at);
    }

    private void stopAT() {
        if (audioTrack != null) {
            audioTrack.stop();
            audioTrack.release();
            audioTrack = null;
        }
    }

    public void Start_ToFile(View view) {

        if (!writeInterrupt) {
            mServiceConnector.getAudioModeManager().startInterrupt(mSource, mOnInformationActionListener);
        }
        readInterrupt = true;

        loop_read = new Thread() {
            @Override
            public void run() {
                try {
                    readPlay();
                } catch (IOException e) {
                    Log.e(LOG_TAG, "Start_ToFile IOException: ", e);
                }
            }
        };
        startRead = true;
        loop_read.start();
    }

    public void Stop_ToFile(View view) {
        if (!writeInterrupt) {
            mServiceConnector.getAudioModeManager().stopInterrupt(mSource, mOnInformationActionListener);
        }
        readInterrupt = false;
        startRead = false;

        try {
            loop_read.join();
        } catch (InterruptedException e) {
            Log.e(LOG_TAG, "Stop_ToFile interrupted: ", e);
            Thread.currentThread().interrupt();
        }
    }


    private void filePlay() throws IOException {
        int bufferSize = 256;
        int i = 0;
        byte[] s = new byte[bufferSize * 2];
        int resource = 0;

        if (mSoundType == MUSIC) {
            if (mSampleRateFw == RATE_24000) {
                resource = R.raw.music24;
            } else if (mSampleRateFw == RATE_16000) {
                resource = R.raw.music16;
            } else {
                resource = R.raw.music8;
            }
        } else if (mSoundType == SINE) {
            if (mSampleRateFw == RATE_24000) {
                resource = R.raw.sine24;
            } else if (mSampleRateFw == RATE_16000) {
                resource = R.raw.sine16;
            } else {
                resource = R.raw.sine8;
            }
        }

        if (resource != 0) {
            try (DataInputStream dis =
                         new DataInputStream(getResources().openRawResource(resource))) {

                startAT();
                while ((i = dis.read(s, 0, bufferSize)) > -1 && startPlay) {
                    audioTrack.write(s, 0, i);
                }
                stopAT();
            }
        }
    }

    private void readPlay() throws IOException {
        int bufferSize = 256;
        byte[] r = new byte[bufferSize * 2];

        startAR();
        while (startRead) {
            audioRecord.read(r, 0, bufferSize);
        }
        stopAR();
    }

    public void Start_FromFile(View view) {
        if (!readInterrupt) {
            mServiceConnector.getAudioModeManager().startInterrupt(mSource, mOnInformationActionListener);
        }
        writeInterrupt = true;

        loop_play = new Thread() {
            @Override
            public void run() {
                try {
                    filePlay();
                } catch (IOException e) {
                    Log.e(LOG_TAG, "Start_FromFile IOException: ", e);
                }
            }
        };
        startPlay = true;
        loop_play.start();
    }

    public void Stop_FromFile(View view) {
        if (!readInterrupt) {
            mServiceConnector.getAudioModeManager().stopInterrupt(mSource, mOnInformationActionListener);
        }
        writeInterrupt = false;
        startPlay = false;
        try {
            loop_play.join();
        } catch (InterruptedException e) {
            Log.e(LOG_TAG, "Stop_FromFile interrupted: ", e);
            Thread.currentThread().interrupt();
        }

    }


    public void setRate8000() {
        mSource = CARPLAY_TELEPHONY_NB;
        tvSampleRate.setText(String.valueOf(RATE_8000));
        mSampleRateFw = RATE_8000;
        configData = CONFIG_DATA_CP_TEL_8K_FILE;
        signalProcessingSampling = AudioSignalProcessingService.SAMPLING_8000;
        CarPlay = true;
        mServiceConnector.getAudioSignalProcessingService().setMode(AudioSignalProcessingService.USECASE_CARPLAY,
                signalProcessingSampling);
        if (configData != null) {
            mServiceConnector.getAudioSignalProcessingService().setConfigData(configData);
        }
        mServiceConnector.getAudioSignalProcessingService().start();
        mServiceConnector.getAudioModeManager().startInterrupt(mSource, mOnInformationActionListener);
        startLoopTread();
    }


    public void setRate16000() {
        mSource = CARPLAY_TELEPHONY_WB;
        tvSampleRate.setText(String.valueOf(RATE_16000));
        mSampleRateFw = RATE_16000;
        configData = CONFIG_DATA_CP_TEL_16K_FILE;
        signalProcessingSampling = AudioSignalProcessingService.SAMPLING_16000;
        CarPlay = true;
        mServiceConnector.getAudioSignalProcessingService().setMode(AudioSignalProcessingService.USECASE_CARPLAY,
                signalProcessingSampling);
        if (configData != null) {
            mServiceConnector.getAudioSignalProcessingService().setConfigData(configData);
        }
        mServiceConnector.getAudioSignalProcessingService().start();
        mServiceConnector.getAudioModeManager().startInterrupt(mSource, mOnInformationActionListener);
        startLoopTread();
    }

    public void setRateStop() {
        CarPlay = false;
        stopLoopTread();
        mServiceConnector.getAudioModeManager().stopInterrupt(mSource, mOnInformationActionListener);
        mServiceConnector.getAudioSignalProcessingService().stop();
    }

    public void Start_Audio_Plays_8to16(View view) {
        Context context = mServiceConnector.getContext();

        setRate8000();
        final Handler handler = new Handler();
        Runnable runnable = new Runnable() {
            int count = 2;
            public void run() {
                count--;
                if(count == 1) {
                    setRateStop();
                    handler.postDelayed(this, PLAY_WAIT_FOR_STOP);
                } else if(count == 0) {
                    setRate16000();
                    handler.postDelayed(this, PLAY_WAIT_FOR_LOOP);
                    Toast.makeText(context, "16K PLAY", Toast.LENGTH_SHORT).show();
                } else {
                    setRateStop();
                    Toast.makeText(context, "STOP", Toast.LENGTH_SHORT).show();
                }
            }
        };
        handler.postDelayed(runnable, PLAY_WAIT_FOR_LOOP);
        Toast.makeText(context, "8K PLAY", Toast.LENGTH_SHORT).show();
    }

    public void Start_Audio_Plays_16to8(View view) {
        Context context = mServiceConnector.getContext();

        setRate16000();
        final Handler handler = new Handler();
        Runnable runnable = new Runnable() {
            int count = 2;
            public void run() {
                count--;
                if(count == 1) {
                    setRateStop();
                    handler.postDelayed(this, PLAY_WAIT_FOR_STOP);
                } else if(count == 0) {
                    setRate8000();
                    handler.postDelayed(this, PLAY_WAIT_FOR_LOOP);
                    Toast.makeText(context, "8K PLAY", Toast.LENGTH_SHORT).show();
                } else {
                    setRateStop();
                    Toast.makeText(context, "STOP", Toast.LENGTH_SHORT).show();
                }
            }
        };
        handler.postDelayed(runnable, PLAY_WAIT_FOR_LOOP);
        Toast.makeText(context, "16K PLAY", Toast.LENGTH_SHORT).show();
    }

    public void ReInit_Services(View view) {
        mServiceConnector.reinit();
    }
}
