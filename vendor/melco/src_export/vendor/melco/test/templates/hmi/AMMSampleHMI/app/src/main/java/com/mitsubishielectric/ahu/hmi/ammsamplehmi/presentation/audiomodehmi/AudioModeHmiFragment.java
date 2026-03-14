/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.ammsamplehmi.presentation.audiomodehmi;

import android.app.Fragment;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.SeekBar;
import android.widget.TextView;
import com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib.LogdogSerialExt;
import com.mitsubishielectric.ahu.hmi.ammsamplehmi.R;

public class AudioModeHmiFragment extends Fragment implements AudioModeHmiContract.View, View.OnClickListener, RadioGroup.OnCheckedChangeListener {

    private static final String TAG = "AmmHMI:AudioModeHmiFragment";
    private AudioModeHmiContract.Presenter mPresenter;
    SeekBar mVolumeSeekBar          = null;
    private int mCurrentVolume      = 0;
    TextView mTextResult            = null;
    Button mBtnPlay                  = null;
    Button mBtnStop                  = null;
    Button mBtnStarInterrupt         = null;
    Button mBtnStopInterrupt         = null;
    Button mBtnAudioAttr             = null;
    RadioGroup mRadioGroupSource     = null;
    // BuffId values is needed to apply permission from MELCO.
    private static final int SAMPLE_BUFFER_ID = 1000;
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "onCreateView()");

        View root = inflater.inflate(R.layout.audio_mod_layout, container, false);
        mVolumeSeekBar      = root.findViewById(R.id.volume);
        mTextResult         = root.findViewById(R.id.resultTextView);
        mBtnPlay             = root.findViewById(R.id.playButton);
        mBtnStop             = root.findViewById(R.id.stop);
        mBtnStarInterrupt    = root.findViewById(R.id.startInterrupt);
        mBtnStopInterrupt    = root.findViewById(R.id.stopInterrupt);
        mBtnAudioAttr        = root.findViewById(R.id.audioAttribute);
        mRadioGroupSource    = root.findViewById(R.id.radiogroup_source);

        mBtnPlay.setOnClickListener(this);
        mBtnStop.setOnClickListener(this);
        mBtnStarInterrupt.setOnClickListener(this);
        mBtnStopInterrupt.setOnClickListener(this);
        mBtnAudioAttr.setOnClickListener(this);
        mRadioGroupSource.setOnCheckedChangeListener(this);

        mVolumeSeekBar.setOnSeekBarChangeListener(mVolumeChangeListener);
        mRadioGroupSource.check(R.id.asset_radiobutton);
        return root;
    }

    /**
     * Function to set Presenter instance to view.
     * @param presenter Presenter instance
     */
    @Override
    public void setPresenter(AudioModeHmiContract.Presenter presenter) {
        mPresenter = presenter;
    }

    @Override
    public boolean isActive() {
        return isAdded();
    }

    /**
     * Update media control play button background.
     * @param control play/pause/stop
     */
    @Override
    public void setPlayButton(final AudioModeHmiContract.MediaControl control) {
        getActivity().runOnUiThread(new Runnable() {
            @Override
            public void run() {
                switch (control) {
                    case PLAY:
                        mBtnPlay.setBackground(getResources().getDrawable(R.drawable.play, getActivity().getTheme()));
                        break;
                    case PAUSE:
                        mBtnPlay.setBackground(getResources().getDrawable(R.drawable.pause, getActivity().getTheme()));
                        break;
                    case STOP:
                        mBtnPlay.setBackground(getResources().getDrawable(R.drawable.play, getActivity().getTheme()));
                        break;
                    default:
                        break;
                }
            }
        });
    }

    /**
     * Update result from service in textView.
     * @param result result returned.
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
     * View. Onclick listener.
     * @param view clicked view instance
     */
    @Override
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.playButton:
                mPresenter.playPauseAudio(AudioModeHmiContract.MediaControl.PLAY);
                break;
            case R.id.stop:
                mPresenter.playPauseAudio(AudioModeHmiContract.MediaControl.STOP);
                break;
            case R.id.startInterrupt:
                mPresenter.interruptAudio(true);
                break;
            case R.id.stopInterrupt:
                mPresenter.interruptAudio(false);
                break;
            case R.id.audioAttribute:
                mPresenter.getAudioAttribute();
                break;
            default:
                break;
        }
    }

    /**
     * Seek bar listener.
     */
    private SeekBar.OnSeekBarChangeListener mVolumeChangeListener = new SeekBar.OnSeekBarChangeListener() {
        @Override
        public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
            // assign each changes to mCurrentVolume
            mCurrentVolume = progress;
        }

        @Override
        public void onStartTrackingTouch(SeekBar seekBar) {

        }

        @Override
        public void onStopTrackingTouch(SeekBar seekBar) {
            // change volume on scroll finished
            mPresenter.onVolumeChange(mCurrentVolume);
        }
    };

    @Override
    public void onCheckedChanged(RadioGroup radioGroup, int i) {
        if(i != 1) {
            switch (i) {
                case R.id.asset_radiobutton:
                    mPresenter.changeMediaSource(false);
                    break;
                case R.id.external_radiobutton:
                    mPresenter.changeMediaSource(true);
                    break;
                default:
                    break;
            }

        }

    }
}
