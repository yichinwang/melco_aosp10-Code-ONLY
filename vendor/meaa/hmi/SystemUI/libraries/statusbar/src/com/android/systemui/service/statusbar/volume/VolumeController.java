/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 *
 */
package com.android.systemui.service.statusbar.volume;

import android.content.Context;
import android.content.pm.PackageManager;
import android.content.res.Resources;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.view.ViewGroup;

import com.android.systemui.service.statusbar.StatusBar;
import com.android.systemui.service.statusbar.volume.expanded.VolumeControllerExpanded;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.support.volume.IVolumeCallback;
import com.mitsubishielectric.ahu.hmi.support.volume.VolumeManager;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Created by Sergii Muzychuk (sergii.muzychuk@globallogic.com) on 02.07.19.
 */
public class VolumeController implements VolumeDialog.Callback {

    private static final String TAG = VolumeController.class.getSimpleName();
    private final Object mLock = new Object();

    public static int UNDEFINED = -1;

    private final VolumeDialog mVolumeDialog;

    private UIHandler mHandler;

    private VolumeControllerSingle mVolumeControllerSingle;
    private VolumeControllerExpanded mVolumeControllerExpanded;

    private VolumeViewHolderSingle mVolumeView;

    private VolumeBarShowState mVolumeBarState = VolumeBarShowState.INACTIVE;

    public VolumeController() {
        mHandler = new UIHandler();

        mVolumeDialog = VolumeDialog.getInstance();
        mVolumeDialog.addCallback(this);

        mVolumeControllerSingle = new VolumeControllerSingle();

        mVolumeControllerExpanded = new VolumeControllerExpanded();
        mVolumeControllerExpanded.setOnClickListener(v -> mVolumeDialog.dismiss());
    }

    public void setVolumeRange(int volumeMinValue, int volumeMaxValue) {
        GLog.d(TAG, "setVolumeRange: volumeMinValue: " + volumeMinValue + "; volumeMaxValue"
                + volumeMaxValue);
        mVolumeControllerSingle.setVolumeRange(volumeMinValue, volumeMaxValue);
        mVolumeControllerExpanded.setVolumeRange(volumeMinValue, volumeMaxValue);
    }

    public void initView(Context context) {
        synchronized (mLock) {
            if (mVolumeView == null) {
                mVolumeView = new VolumeViewHolderSingle(context);
                VolumeDialog.getInstance().setContext(context);
                GLog.d(TAG, "initView: " + mVolumeView);
                setViewSingle(mVolumeView);
            }
        }
    }

    public void showExpandedVolumePopup(int currentVolumeGroup, int[] volumes, int[] groupIds) {
        GLog.d(TAG, "showExpandedVolumePopup: currentVolumeGroup - " + currentVolumeGroup
                + ", volumes - " + Arrays.toString(volumes) + ", groupIds - " + Arrays.toString(groupIds));
        if (mVolumeView == null || volumes.length != groupIds.length) {
            GLog.w(TAG, "showExpandedVolumePopup: mVolumeView == null || volumes.length != channelIcons.length");
            return;
        }
        final List<VolumeData> listData = new ArrayList<>(groupIds.length);
        for (int i = 0; i < volumes.length; ++i) {
            if (volumes[i] != -1 && groupIds[i] != -1) {
                VolumeManager.EVolumeGroup group = getGroupById(groupIds[i]);
                boolean isActive = (group.getGroup() == currentVolumeGroup);
                VolumeData data = new VolumeData(group.getGroup(), volumes[i],
                        group.getIconResourceExpandedId());
                data.setLabelResId(group.getLabelResourceName());
                data.setActive(isActive);
                listData.add(data);
            }
        }
        mVolumeDialog.setDialogTimeout(VolumeDialog.EXPANDED_DIALOG_SHOW_TIMEOUT_MILLIS);
        mVolumeDialog.show();
        mHandler.sendMessage(mHandler.obtainMessage(UIHandler.SHOW_VOLUME_POP_EXPANDED_MSG, listData));
    }

    public void showVolumePopup(int volumeGroup, int volumeLevel) {
        VolumeManager.EVolumeGroup group = getGroupById(volumeGroup);
        GLog.d(TAG, "showVolumePopup: volumeGroup:" + group + "; volumeLevel:" + volumeLevel);
        if (mVolumeView == null) {
            GLog.d(TAG, "showVolumePopup: SKIP: mVolumeView == null" );
            return;
        }
        final VolumeData data = new VolumeData(group.getGroup(), volumeLevel,
                group.getIconResourceId());
        mVolumeDialog.setDialogTimeout(VolumeDialog.DIALOG_SHOW_TIMEOUT_MILLIS);
        mHandler.sendMessage(mHandler.obtainMessage(UIHandler.SHOW_VOLUME_POP_MSG, data));
    }

    public void closeVolumePopup() {
        GLog.d(TAG, "closeVolumePopup: mVolumeView=" + mVolumeView);
        if (mVolumeView == null) {
            return;
        }
        mVolumeDialog.dismiss();
    }

    private VolumeManager.EVolumeGroup getGroupById(int volumeGroup) {
        return VolumeManager.EVolumeGroup.values()[volumeGroup];
    }

    @Deprecated
    public static Drawable getDrawable(Context context, String channelIcon) {
        final PackageManager manager = context.getPackageManager();
        try {
            final Resources resources = manager.getResourcesForApplication(StatusBar.Constants.HMI_RESOURCES_PACKAGE_NAME);
            final int resId = resources.getIdentifier(channelIcon, "drawable",
                    StatusBar.Constants.HMI_RESOURCES_PACKAGE_NAME);
            if (resId != 0) {
                return resources.getDrawable(resId, null);
            }
        } catch (PackageManager.NameNotFoundException e) {
            GLog.d(TAG, "getDrawable: ", e);
        }
        return null;
    }

    public void registerCallback(IVolumeCallback callback) {
        GLog.d(TAG, "registerCallback: " + callback);
        mVolumeControllerSingle.addCallback(callback);
        mVolumeControllerExpanded.addCallback(callback);
    }

    private void setViewSingle(VolumeViewHolderSingle volumeView) {
        GLog.d(TAG, "setViewSingle: " + volumeView);
        if (volumeView != null) {
            mVolumeControllerSingle.setView(volumeView);
            mVolumeControllerExpanded.setView(volumeView);
            mVolumeDialog.setContentView(volumeView.getView());
        }
    }

    @Override
    public void onDialogStateChanged(boolean isDialogShown) {
        GLog.d(TAG, "onDialogStateChanged() called with: isDialogShown = [" + isDialogShown + "]");
        if (!isDialogShown) mVolumeBarState = VolumeBarShowState.INACTIVE;
    }

    /**
     * Method for use when change the size of display (for example orientation change)
     * @param context context of application activity
     */
    public void reInitView(Context context) {
        GLog.d(TAG, "reInitView: " + context);
        if (mVolumeView != null) {
            mVolumeView.destroy();
            mVolumeView = null;
            mVolumeBarState = VolumeBarShowState.INACTIVE;
        }
        initView(context);
    }

    public int getVolumeBarShowState() {
        return mVolumeBarState.value;
    }

    private final class UIHandler extends Handler {

        private static final int SHOW_VOLUME_POP_MSG = 1;
        private static final int SHOW_VOLUME_POP_EXPANDED_MSG = 2;

        private UIHandler() {
            super(Looper.getMainLooper());
        }

        @Override
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case SHOW_VOLUME_POP_MSG:
                    GLog.d(TAG, "SHOW_VOLUME_POP_MSG Entry");
                    mVolumeControllerSingle.updateUI((VolumeData) msg.obj);
                    mVolumeDialog.onChangeHeight(ViewGroup.LayoutParams.WRAP_CONTENT);
                    mVolumeBarState = VolumeBarShowState.ACTIVE;
                    mVolumeDialog.showH();
                    break;
                case SHOW_VOLUME_POP_EXPANDED_MSG:
                    mVolumeControllerExpanded.updateUI((List<VolumeData>) msg.obj);
                    int height = mVolumeControllerExpanded.getHeight();
                    GLog.d(TAG, "handleMessage: height" + height);
                    mVolumeDialog.onChangeHeight(height);
                    mVolumeBarState = VolumeBarShowState.EXPANDED_ACTIVE;
                    break;
            }
        }
    }

    private enum VolumeBarShowState {
        INACTIVE(0),
        ACTIVE(1),
        EXPANDED_ACTIVE(2);
        private int value;
        private VolumeBarShowState(int value) {
            this.value = value;
        }
    }
}
