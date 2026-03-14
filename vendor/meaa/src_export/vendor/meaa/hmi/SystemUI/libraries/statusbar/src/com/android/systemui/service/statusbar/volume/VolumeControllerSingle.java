/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 *
 */

package com.android.systemui.service.statusbar.volume;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import android.view.View;
import androidx.annotation.NonNull;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

import com.android.systemui.R;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.android.systemui.service.statusbar.Constants;
import com.mitsubishielectric.ahu.hmi.support.volume.IVolumeCallback;

import static com.android.systemui.service.statusbar.volume.VolumeController.UNDEFINED;
import static com.mitsubishielectric.ahu.hmi.support.systemui.StatusBarSupport.EXTRA_TOP_TASK_PACKAGE;
import static com.mitsubishielectric.ahu.hmi.support.systemui.StatusBarSupport.TOP_TASK_CHANGED_ACTION;

/**
 * Created by Sergii Muzychuk (sergii.muzychuk@globallogic.com) on 11.07.19.
 */
public class VolumeControllerSingle implements SeekBar.OnSeekBarChangeListener, View.OnClickListener {

    private static final String TAG = VolumeControllerSingle.class.getSimpleName();

    private VolumeViewHolderSingle mVolumeView;
    private int mVolumeGroup;
    private int mVolumeLevel;
    private int mVolumeMinValue;
    private int mVolumeMaxValue;
    private final RemoteCallbackList<IVolumeCallback> mListeners =
            new RemoteCallbackList<IVolumeCallback>();

    public VolumeControllerSingle() {
        clear();
    }

    private void clear() {
        GLog.i(TAG, "clear");
        mVolumeGroup = UNDEFINED;
        mVolumeLevel = UNDEFINED;
    }

    public void setView(VolumeViewHolderSingle volumeView) {
        GLog.i(TAG, "setView mVolumeView=" + mVolumeView + ",volumeView=" + volumeView);

        clear();
        mVolumeView = volumeView;

        if (mVolumeView != null) {
            populateSeekBar(mVolumeView.getSeekBar());
            updateExpandButton(mVolumeView.getExpandButton());
        }
    }

    public void updateUI(VolumeData data) {
        updateView();
        if (mVolumeMinValue == UNDEFINED || mVolumeMaxValue == UNDEFINED) {
            GLog.w(TAG,"updateUI mVolumeMinValue=" + mVolumeMinValue
                    + " mVolumeMaxValue= " + mVolumeMaxValue);
        }
        int volumeLevel = data.getValue();
        volumeLevel = Math.max(mVolumeMinValue, volumeLevel);
        volumeLevel = Math.min(mVolumeMaxValue, volumeLevel);
        GLog.i(TAG, "updateUI mVolumeMinValue=" + mVolumeMinValue +
                " mVolumeMaxValue= " + mVolumeMaxValue + ",volumeLevel=" + volumeLevel);
        updateGroup(data);
        updateLevel(volumeLevel);
    }

    private void updateView() {
        GLog.i(TAG, "updateView mVolumeView=" + mVolumeView);
        if (mVolumeView != null) {
            ImageView icon = mVolumeView.getIcon();
            if (icon.getVisibility() == View.VISIBLE) {
                GLog.i(TAG, "updateView return");
                return;
            }
            icon.setVisibility(View.VISIBLE);
            mVolumeView.getSeekBar().setVisibility(View.VISIBLE);
            mVolumeView.getExpandedRootView().setVisibility(View.GONE);

            updateTextView();
            updateExpandButton(mVolumeView.getExpandButton());
        }
    }

    private void updateExpandButton(ImageView expandButton) {
        Context context = expandButton.getContext();
        expandButton.setOnClickListener(this);
        expandButton.setBackgroundDrawable(context.getResources().getDrawable(hmi.common.resources.R.drawable.popup_notification_bt_1_bg));
        expandButton.setImageResource(hmi.common.resources.R.drawable.ic_popup_notification_arrow_down);

        int marginStart = expandButton.getResources()
                .getDimensionPixelSize(R.dimen.volume_dialog_expand_margin_start);
        LinearLayout.LayoutParams layoutParams =
                (LinearLayout.LayoutParams) expandButton.getLayoutParams();
        layoutParams.setMarginStart(marginStart);
    }

    private void updateTextView() {
        TextView volumeValue = mVolumeView.getVolumeValueTextView();
        volumeValue.setVisibility(View.VISIBLE);
        volumeValue.setText(Integer.toString(mVolumeLevel));

        mVolumeView.getVolumeHeaderExpendedTextView().setVisibility(View.GONE);
    }

    private void updateLevel(int volumeLevel) {
        GLog.d(TAG, "updateLevel: mVolumeLevel=" + mVolumeLevel + ",volumeLevel=" + volumeLevel);
        if (setVolumeLevel(volumeLevel) && mVolumeView!=null) {
            mVolumeView.getSeekBar().setProgress(volumeLevel - mVolumeMinValue);
            mVolumeView.getVolumeValueTextView().setText(Integer.toString(volumeLevel));
        }
    }

    private boolean setVolumeLevel(int volumeLevel) {
        if (mVolumeLevel == volumeLevel) {
            return false;
        }
        mVolumeLevel = volumeLevel;
        return true;
    }

    private void populateSeekBar(@NonNull SeekBar seekBar) {
        seekBar.setOnSeekBarChangeListener(this);
        seekBar.setMin(0);
        updateMaxValue(seekBar);
    }

    private void updateMaxValue(@NonNull SeekBar seekBar) {
        GLog.d(TAG, "updateMaxValue: ");
        seekBar.setMax(mVolumeMaxValue - mVolumeMinValue);
    }

    private void updateGroup(VolumeData data) {
        GLog.d(TAG, "updateGroup: mVolumeGroup=" + mVolumeGroup + ",volumeGroup=" + data.getGroup());
        if (setGroup(data.getGroup()) && mVolumeView!=null) {
            ImageView icon = mVolumeView.getIcon();
            GLog.d(TAG, "updateGroup: channelIconRes=" + data.getChannelIconId());
            icon.setImageResource(data.getChannelIconId());
        }
    }

    private boolean setGroup(int volumeGroup) {
        if (mVolumeGroup == volumeGroup) {
            return false;
        }
        mVolumeGroup = volumeGroup;
        return true;
    }

    @Override
    public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
        if (fromUser) {
            update(progress + mVolumeMinValue);
        }
    }

    private void update(int progress) {
        if (mVolumeView != null) {
            setVolumeLevel(progress);
            mVolumeView.getVolumeValueTextView().setText(Integer.toString(progress));
        }
        notifyListenersGroupChangeVolume(mVolumeGroup, progress);
    }

    public void setVolumeRange(int volumeMinValue, int volumeMaxValue) {
        GLog.d(TAG, "setVolumeMinMaxValue: min: " + volumeMinValue +
                "; max: " + volumeMaxValue);
        mVolumeMinValue = volumeMinValue;
        mVolumeMaxValue = volumeMaxValue;
        if (mVolumeView != null) {
            updateMaxValue(mVolumeView.getSeekBar());
        }
    }

    public void addCallback(IVolumeCallback callback) {
        GLog.i(TAG, "addCallback: " + callback);
        if (callback != null) {
            mListeners.register(callback);
        }
    }

    @Override
    public void onClick(View v) {
        GLog.d(TAG, "onClick: ");
        notifyListenersDropDownButtonClick();
    }


    private void notifyListenersGroupChangeVolume(int volumeGroup, int progress) {
        GLog.i(TAG, "notifyListenerGroupChangeVolume: " + mListeners);
        synchronized (mListeners) {
            RemoteCallbackList list = mListeners;
            int count = list.beginBroadcast();
            while (count > 0) {
                count--;
                final IVolumeCallback l =
                        (IVolumeCallback) list.getBroadcastItem(count);
                if (l != null) {
                    notifyListenersGroupChangeVolume(l, volumeGroup, progress);
                }
            }
            list.finishBroadcast();
        }
    }

    private void notifyListenersGroupChangeVolume(IVolumeCallback listener, int volumeGroup, int progress) {
        GLog.i(TAG, "notifyListenersGroupChangeVolume: " + mListeners);
        if (listener != null) {
            try {
                listener.onGroupChangeVolume(volumeGroup, progress);
            } catch (RemoteException ignored) {
            }

        }
    }

    private void notifyListenersDropDownButtonClick() {
        GLog.i(TAG, "notifyListenersDropDownButtonClick: " + mListeners);
        synchronized (mListeners) {
            RemoteCallbackList list = mListeners;
            int count = list.beginBroadcast();
            while (count > 0) {
                count--;
                final IVolumeCallback l =
                        (IVolumeCallback) list.getBroadcastItem(count);
                if (l != null) {
                    try {
                        l.onDropDownButtonClick();
                    } catch (RemoteException ignored) {
                    }
                }
            }
            list.finishBroadcast();
        }
    }

    @Override
    public void onStartTrackingTouch(SeekBar seekBar) {

    }

    @Override
    public void onStopTrackingTouch(SeekBar seekBar) {

    }

    public View getView() {
        return mVolumeView.getView();
    }
}
