/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.audiomanagement.unifiedaudiotest.ui.audiomode;


import android.app.Activity;
import android.content.Context;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.Toast;

import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;

import com.mitsubishielectric.ahu.efw.audiomanagement.unifiedaudiotest.R;
import com.mitsubishielectric.ahu.efw.audiomanagement.unifiedaudiotest.actions.AudioModeActions;
import com.mitsubishielectric.ahu.efw.audiomanagement.unifiedaudiotest.ui.main.PageFragment;
import com.mitsubishielectric.ahu.efw.audiomanagement.unifiedaudiotest.utils.AudioSourceUtil;

import java.util.Calendar;
import java.util.stream.IntStream;

public class AudioModeFragment extends PageFragment implements View.OnClickListener,
        Spinner.OnItemSelectedListener {

    private static final String LOG_TAG = AudioModeFragment.class.getSimpleName();

    private AudioModeActions mActions;

    private Spinner mSrcIdSpinner;
    private Spinner mSrcIdInterruptSpinner;
    private Spinner mVolumeGroupSpinner;

    private Spinner mFadeSpinner;
    private Spinner mBalanceSpinner;
    private Spinner mBassSpinner;
    private Spinner mMidSpinner;
    private Spinner mTrebleSpinner;
    private Spinner mAuxVolOffsSpinner;
    private Spinner mConfirmationSpinner;
    private Spinner mAlertsSpinner;
    private Spinner mListenersSpinner;
    private Spinner mAFUsageSpinner;
    private Spinner mAFRequestTypeSpinner;

    private SeekBar mVolumeSeek;

    private View mRootView;

    long timeToActivateSetting = 0;

    public AudioModeFragment withActions(AudioModeActions actions) {
        setServiceConnector(actions.getServiceConnector());
        setTitleResource(R.string.title_audiomode);
        mActions = actions;

        Context context = mActions.getServiceConnector().getContext();

        int usagesCount = context.getResources().getStringArray(R.array.af_usage_array).length;
        int requestTypesCount =
                context.getResources().getStringArray(R.array.af_request_type_array).length;
        mActions.setFocusRequestCounts(usagesCount, requestTypesCount);

        return this;
    }

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState) {
        Log.d(LOG_TAG, "onCreateView T=" + Thread.currentThread().getId());

        mRootView = inflater.inflate(R.layout.fragment_audiomode, container, false);

        mVolumeSeek = mRootView.findViewById(R.id.editTextVolumeSeek);

        mSrcIdSpinner = mRootView.findViewById(R.id.srcIdSpinner);
        mSrcIdInterruptSpinner = mRootView.findViewById(R.id.srcIdInterruptSpinner);
        mVolumeGroupSpinner = mRootView.findViewById(R.id.VolumeGroupSpinner);

        mFadeSpinner = mRootView.findViewById(R.id.spinnerFade);
        mBalanceSpinner = mRootView.findViewById(R.id.spinnerBalance);
        mBassSpinner = mRootView.findViewById(R.id.spinnerBass);
        mMidSpinner = mRootView.findViewById(R.id.spinnerMid);
        mTrebleSpinner = mRootView.findViewById(R.id.spinnerTreble);
        mAuxVolOffsSpinner = mRootView.findViewById(R.id.spinnerAuxVolOffs);
        mConfirmationSpinner = mRootView.findViewById(R.id.spinnerConfirmation);
        mAlertsSpinner = mRootView.findViewById(R.id.spinnerAlerts);
        mListenersSpinner = mRootView.findViewById(R.id.spinnerListener);
        mAFUsageSpinner = mRootView.findViewById(R.id.spinnerAFusage);
        mAFRequestTypeSpinner = mRootView.findViewById(R.id.spinnerAFRequestType);

        Spinner spdAdjVolSpinner = mRootView.findViewById(R.id.spinnerSpdAdjVol);
        Spinner surrSpinner = mRootView.findViewById(R.id.spinnerSurrState);
        Spinner loudnessSpinner = mRootView.findViewById(R.id.spinnerLdnsState);

        mListenersSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view,
                    int position, long id) {
                mActions.setCrash(mListenersSpinner.getSelectedItem().toString());
            }

            @Override
            public void onNothingSelected(AdapterView<?> arg0) {
            }
        });
        // 4 sec waiting to avoid OnItemSelected spinner events on activity creation
        timeToActivateSetting = Calendar.getInstance().getTimeInMillis() + 4000;

        mFadeSpinner.setOnItemSelectedListener(this);
        mBalanceSpinner.setOnItemSelectedListener(this);
        mBassSpinner.setOnItemSelectedListener(this);
        mMidSpinner.setOnItemSelectedListener(this);
        mTrebleSpinner.setOnItemSelectedListener(this);
        mAuxVolOffsSpinner.setOnItemSelectedListener(this);
        spdAdjVolSpinner.setOnItemSelectedListener(this);
        surrSpinner.setOnItemSelectedListener(this);
        loudnessSpinner.setOnItemSelectedListener(this);

        ViewGroup mainContent = mRootView.findViewById(R.id.mainContent);

        IntStream.range(0, mainContent.getChildCount())
                .mapToObj(mainContent::getChildAt)
                .filter(x -> (x instanceof Button))
                .forEach(x-> x.setOnClickListener(this));

        return mRootView;
    }

    @Override
    public void onDestroyView() {
        mActions.releaseMediaPlayers();
        super.onDestroyView();
        mRootView = null;
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.btnReinitModManager:
                mServiceConnector.reinit();
                break;
            case R.id.btnTAStart:
                mActions.taStart(getSourceId(mSrcIdSpinner));
                break;
            case R.id.btnTAEnd:
                mActions.taEnd(getSourceId(mSrcIdSpinner));
                break;
            case R.id.btnTACancel:
                mActions.taCancel();
                break;
            case R.id.btnSourceChangeStart:
                mActions.sourceChangeStart(getSourceId(mSrcIdSpinner));
                break;
            case R.id.btnStartInterrupt:
                mActions.startInterrupt(getSourceId(mSrcIdInterruptSpinner));
                break;
            case R.id.btnStopInterrupt:
                mActions.stopInterrupt(getSourceId(mSrcIdInterruptSpinner));
                break;
            case R.id.btnCancelInterrupt:
                onCancelInterrupt();
                break;
            case R.id.btnAudioModeRequest:
                mActions.requestAudioMode(this::onAudioModeRequestCallback);
                break;
            case R.id.btnConfTonesPlay:
                onConfTonesPlay();
                break;
            case R.id.btnAlertPlay:
                onAlertPlay();
                break;
            case R.id.btnMuteOff:
                mActions.mute(AudioModeManager.MUTE_OFF);
                break;
            case R.id.btnMuteOn:
                mActions.mute(AudioModeManager.MUTE_ON);
                break;
            case R.id.btnMuteToggle:
                mActions.mute(AudioModeManager.MUTE_TOGGLE);
                break;
            case R.id.btnMuteGetState:
                mActions.muteGetState();
                break;
            case R.id.btnVolRequest:
                mActions.volumeRequest();
                break;
            case R.id.btnVolumeChange:
                onVolumeChange();
                break;
            case R.id.buttonRequestSettings:
                mActions.requestSettings();
                break;
            case R.id.btnReqSrcInfo:
                mActions.requestSourceInfo();
                break;
            case R.id.btnReqAFocus:
                onRequestAudioFocus();
                break;
            case R.id.btnAbandonAFocus:
                onAbandonAudioFocus();
                break;
            case R.id.ringMuteOn:
                mActions.ringtoneMuteChange(AudioModeManager.RINGTONE_MUTE_ON);
                break;
            case R.id.ringMuteOff:
                mActions.ringtoneMuteChange(AudioModeManager.RINGTONE_MUTE_OFF);
                break;

            case R.id.volumeChangeIgnoreOn:
                mActions.requestIgnoringVolumeChange(true);
                break;
            case R.id.volumeChangeIgnoreOff:
                mActions.requestIgnoringVolumeChange(false);
                break;
            case R.id.btnDuckAudio:
                mActions.duckAudio();
                break;
            case R.id.btnUnduckAudio:
                mActions.unDuckAudio();
                break;
            case R.id.btnForceSourceChange:
                mActions.forceSourceChange(getSourceId(mSrcIdSpinner));
                break;
            case R.id.btnSurroundRequest:
                onSurroundSoundRequest();
                break;
            case R.id.exit:
                System.exit(0);
                break;
        }
    }

    private final AudioModeManager.Callback<Integer> mOnSurroundSoundAvailableListener
            = (throwable, integer) -> {
        String res;
        if (throwable == null) {
            switch (integer) {
                case AudioModeManager.SURROUND_AVAILABLE_FALSE:
                    res = "not available";
                    break;
                case AudioModeManager.SURROUND_AVAILABLE_TRUE:
                    res = "available";
                    break;
                default:
                    res = "unknown";
            }
            Log.d(LOG_TAG, "Surround sound is " + res);
        } else {
            Log.d(LOG_TAG, throwable.getMessage());
        }
    };

    private void onVolumeChange() {
        mActions.setVolumeGroup(Integer.parseInt(mVolumeGroupSpinner.getSelectedItem().toString()));
        mActions.setVolumeLevel(mVolumeSeek.getProgress());
        mActions.volumeChange();
    }

    private void onAlertPlay() {
        int alert;
        switch (mAlertsSpinner.getSelectedItemPosition()) {
            case 0:
                alert = AudioModeManager.ALERT_TYPE_1;
                break;
            case 1:
                alert = AudioModeManager.ALERT_TYPE_2;
                break;
            case 2:
                alert = AudioModeManager.ALERT_TYPE_3;
                break;
            case 3:
                alert = AudioModeManager.ALERT_TYPE_4;
                break;
            case 4:
                alert = AudioModeManager.ALERT_TYPE_5;
                break;
            case 5:
                alert = AudioModeManager.ALERT_TYPE_6;
                break;
            case 6:
                alert = AudioModeManager.ALERT_TYPE_7;
                break;
            case 7:
                alert = AudioModeManager.ALERT_TYPE_8;
                break;
            default:
                Log.e(LOG_TAG, "Wrong alert type");
                return;
        }
        mActions.alertPlay(alert);
    }

    private void onConfTonesPlay() {
        int tone;
        switch (mConfirmationSpinner.getSelectedItemPosition()) {
            case 0:
                tone = AudioModeManager.CONFIRMATION_TONE_1;
                break;
            case 1:
                tone = AudioModeManager.CONFIRMATION_TONE_2;
                break;
            case 2:
                tone = AudioModeManager.CONFIRMATION_TONE_3;
                break;
            default:
                Log.e(LOG_TAG, "Wrong confirmation tone");
                return;
        }
        mActions.confTonePlay(tone);
    }

    private void onRequestAudioFocus() {
        mActions.setFocusUsage(mAFUsageSpinner.getSelectedItemPosition());
        mActions.setFocusRequestType(mAFRequestTypeSpinner.getSelectedItemPosition());
        mActions.requestAudioFocus();
    }

    private void onAbandonAudioFocus() {
        mActions.setFocusUsage(mAFUsageSpinner.getSelectedItemPosition());
        mActions.setFocusRequestType(mAFRequestTypeSpinner.getSelectedItemPosition());
        mActions.abandonAudioFocus();
    }

    private void onCancelInterrupt() {
        int priorityType = AudioSourceUtil.getPriorityTypeForId(
                getSourceId(mSrcIdInterruptSpinner));

        mActions.cancelInterrupt(priorityType);
    }

    private void onAudioModeRequestCallback(Throwable e, String msg) {
        ((Activity) mServiceConnector.getContext()).runOnUiThread(
                () -> Toast.makeText(mServiceConnector.getContext(), msg,
                        Toast.LENGTH_LONG).show()
        );
    }

    private int getSourceId(Spinner spinner) {
        String[] sourceText = spinner.getSelectedItem().toString().split("= ");

        if (sourceText.length == 2) {
            Log.d(LOG_TAG, "Source ID is: " + sourceText[0]);
            return Integer.parseInt(sourceText[1]);
        } else {
            Log.e(LOG_TAG, "Bag source ID");
            return 4;
        }
    }

    @Override
    public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
        int viewId = parent.getId();
        int settingId, settingValue;

        if (timeToActivateSetting > Calendar.getInstance().getTimeInMillis()) {
            //avoiding item select event on activity creation
            return;
        }

        if (viewId == R.id.spinnerFade) {
            settingId = AudioModeManager.AUDIO_SETTING_FADE;
            settingValue = Integer.parseInt(mFadeSpinner.getSelectedItem().toString());
        } else if (viewId == R.id.spinnerBalance) {
            settingId = AudioModeManager.AUDIO_SETTING_BALANCE;
            settingValue = Integer.parseInt(mBalanceSpinner.getSelectedItem().toString());
        } else if (viewId == R.id.spinnerBass) {
            settingId = AudioModeManager.AUDIO_SETTING_EQ_BASS;
            settingValue = Integer.parseInt(mBassSpinner.getSelectedItem().toString());
        } else if (viewId == R.id.spinnerLdnsState) {
            settingId = AudioModeManager.AUDIO_SETTING_LOUDNESS_ENABLED;
            if (id == 0) {
                settingValue = AudioModeManager.AUDIO_SETTING_VALUE_ENABLED;
            } else {
                settingValue = AudioModeManager.AUDIO_SETTING_VALUE_DISABLED;
            }
        } else if (viewId == R.id.spinnerMid) {
            settingId = AudioModeManager.AUDIO_SETTING_EQ_MID;
            settingValue = Integer.parseInt(mMidSpinner.getSelectedItem().toString());
        } else if (viewId == R.id.spinnerSpdAdjVol) {
            settingId = AudioModeManager.AUDIO_SETTING_SPEED_ADJ_VOLUME;
            if (id == 0) {
                settingValue = AudioModeManager.AUDIO_SETTING_SPEED_ADJ_VOLUME_OFF;
            } else if (id == 1) {
                settingValue = AudioModeManager.AUDIO_SETTING_SPEED_ADJ_VOLUME_LEVEL1;
            } else if (id == 2) {
                settingValue = AudioModeManager.AUDIO_SETTING_SPEED_ADJ_VOLUME_LEVEL2;
            } else {
                settingValue = AudioModeManager.AUDIO_SETTING_SPEED_ADJ_VOLUME_LEVEL3;
            }
        } else if (viewId == R.id.spinnerSurrState) {
            settingId = AudioModeManager.AUDIO_SETTING_SURROUND_SOUND_ENABLED;
            if (id == 0) {
                settingValue = AudioModeManager.AUDIO_SETTING_VALUE_ENABLED;
            } else {
                settingValue = AudioModeManager.AUDIO_SETTING_VALUE_DISABLED;
            }
        } else if (viewId == R.id.spinnerTreble) {
            settingId = AudioModeManager.AUDIO_SETTING_EQ_TREBLE;
            settingValue = Integer.parseInt(mTrebleSpinner.getSelectedItem().toString());
        } else if (viewId == R.id.spinnerAuxVolOffs) {
            settingId = AudioModeManager.AUDIO_SETTING_AUX_VOL_OFFSET;
            settingValue = Integer.parseInt(mAuxVolOffsSpinner.getSelectedItem().toString());
        } else {
            return;
        }

        mActions.changeAudioSetting(settingId, settingValue);
    }

    @Override
    public void onNothingSelected(AdapterView<?> parent) {
        // nothing to do here
    }

    private void onSurroundSoundRequest() {
        Log.d(LOG_TAG, "requestSurroundSoundAvailable()");
        AudioModeManager.getInstance()
                .requestSurroundSoundAvailable(mOnSurroundSoundAvailableListener);
    }
}
