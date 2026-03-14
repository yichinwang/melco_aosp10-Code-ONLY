/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.presentation.view.pageslist.managepopup;

import android.view.View;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.R;
import com.mitsubishielectric.ahu.launcher.presentation.model.CarInMotionManager;
import com.mitsubishielectric.ahu.launcher.presentation.navigation.Navigator;
import com.mitsubishielectric.ahu.launcher.presentation.view.common.customview.R1LinearLayout;

import java.util.Locale;

/*
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public final class ManagePagesViewHandler {
    private static final String LOG_TAG = ManagePagesViewHandler.class.getSimpleName();
    private final R1LinearLayout mManagePagesBtn;
    private ManagePagePopupHandler mManagePagePopupHandler;
    @SuppressWarnings("FieldCanBeLocal")
    private CarInMotionManager.Listener mCarInMotionListener;
    private boolean mIsCarInMotion = false;

    public ManagePagesViewHandler(View view) {
        String logString = String.format(Locale.US, "ManagePagesViewHandler(%s)", view);
        GLog.d(LOG_TAG, logString);

        mManagePagesBtn = view.findViewById(R.id.manage_pages_btn);
        mManagePagesBtn.setOnClickListener(v -> mManagePagePopupHandler.showPopup());
        mManagePagesBtn.setOnDisabledStateClickListener(v ->
                Navigator.getInstance().showDdcPopup(view.getContext()));
        initDdcListener();
    }

    private void initDdcListener() {
        GLog.d(LOG_TAG, "initDdcListener()");
        mCarInMotionListener = isCarInMotion -> {
            GLog.d(LOG_TAG, "DDC onStatusChanged(); isCarInMotion = " + isCarInMotion);
            mIsCarInMotion = isCarInMotion;
            mManagePagesBtn.post(this::updateViews);
        };
        CarInMotionManager.getInstance().add(mCarInMotionListener);
    }

    public void setManagePopupHandler(ManagePagePopupHandler managePagePopupHandler) {
        String logString = String.format(Locale.US, "setManagePopupHandler(%s)",
                managePagePopupHandler);
        GLog.d(LOG_TAG, logString);
        mManagePagePopupHandler = managePagePopupHandler;
        mManagePagePopupHandler.setAnchorView(mManagePagesBtn);
    }

    public void show() {
        GLog.d(LOG_TAG, "show(), btn=" + mManagePagesBtn);
        if (mManagePagesBtn != null) {
            mManagePagesBtn.setVisibility(View.VISIBLE);
        } else {
            GLog.d(LOG_TAG, "show(), but mManagePagesBtn is Null");
        }
    }

    public void hide() {
        GLog.d(LOG_TAG, "hide()");
        if (mManagePagesBtn != null) {
            mManagePagesBtn.setVisibility(View.GONE);
        } else {
            GLog.d(LOG_TAG, "hide(), but mManagePagesBtn is Null");
        }
    }

    private void updateViews() {
        GLog.d(LOG_TAG, "updateViews()");
        if (mManagePagesBtn != null) {
            mManagePagesBtn.setPressed(false);
            mManagePagesBtn.setSelected(false);
            mManagePagesBtn.setEnabled(!mIsCarInMotion);
        } else {
            GLog.d(LOG_TAG, "updateViews(), but mManagePagesBtn is Null");
        }
        if (mIsCarInMotion) {
            mManagePagePopupHandler.hidePopup();
        }
    }

    public void onDestroy() {
        if (mCarInMotionListener != null) {
            CarInMotionManager.getInstance().remove(mCarInMotionListener);
        }
    }
}
