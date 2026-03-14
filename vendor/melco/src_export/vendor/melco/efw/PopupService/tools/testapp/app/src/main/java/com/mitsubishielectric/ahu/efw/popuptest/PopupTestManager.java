/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.popuptest;

import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.os.RemoteException;
import android.util.Log;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.IPopupObserver;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupStatus;


public class PopupTestManager {

    static private String TAG = "PopupTest:Manager";
    private boolean mSwitcher = false;
    private int mReceiptNumber;

    private static PopupTestManager sInstance;

    public static synchronized PopupTestManager getInstance() {
        if (sInstance == null) {
            sInstance = new PopupTestManager();
        }

        return sInstance;
    }

    private final IPopupObserver mObserver = new IPopupObserver.Stub() {
        @Override
        public void onChange(PopupStatus popupStatus) throws RemoteException {
            Log.i(TAG, "onChange popupStatus: " + popupStatus);
        }
    };

    private final ExtPopupNotificationListener mListener = new ExtPopupNotificationListener() {
        @Override
        public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
            Log.i(TAG, "onStateChanged displayStatus: " + displayStatus + ", extInfo: " + extInfo
                    + ", receiptNumber: " + receiptNumber);
        }
    };

    public void popup(Resources res, String message, int showPriority, int displayTime,
                      boolean consumeOutsideTouches, boolean shade,
                      boolean cancelOnTouchOutside) throws RemoteException {
        Log.i(TAG, "popup message: " + message + ", showPriority: " + showPriority
                + ", displayTime: " + displayTime);

        RemoteViews views = new RemoteViews("com.mitsubishielectric.ahu.efw.popuptest",
                R.layout.button_popup);
        views.setCharSequence(R.id.title, "setText", "Title");
        views.setCharSequence(R.id.message, "setText", message);

        ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
        reqInfo.setShowPriority(showPriority)
                .setRemovalType(PopupConstants.DISPLAY_STATUS_REMAIN)
                .setMinimumDisplayTime(0)
                .setDisplayTime(displayTime)
                .setContent(views)
                .setUserOperation(true)
                .setDisplayPosition(null)
                .setConsumeOutsideTouches(consumeOutsideTouches)
                .setShade(shade)
                .setCanceledOnTouchOutside(cancelOnTouchOutside);

        Bundle colors = new Bundle();
        colors.putInt(String.valueOf(R.id.title), 0xffc0c0c0);
        reqInfo.setTextColor(colors);

        Bundle images = new Bundle();
        mSwitcher = !mSwitcher;
        if (mSwitcher) {
            Bitmap bmp_icon1 = BitmapFactory.decodeResource(res, R.drawable.test);
            views.setImageViewBitmap(R.id.image2, bmp_icon1);
        }
        else {
            Bitmap bmp_icon2 = BitmapFactory.decodeResource(res, R.drawable.test2);
            views.setImageViewBitmap(R.id.image1, bmp_icon2);
        }
        reqInfo.setDisplayImages(images);

        Bundle bg_images = new Bundle();
        Bitmap bmp_bg = BitmapFactory.decodeResource(res, R.drawable.background);
        bg_images.putParcelable(String.valueOf(R.id.background), bmp_bg);
        reqInfo.setDisplayBackgroundImages(bg_images);

        PopupManager.getInstance().addObserver(mObserver);

        try {
            mReceiptNumber = PopupManager.getInstance().show(reqInfo, mListener);
        } catch (IllegalArgumentException e) {
            Log.i(TAG, "popup IllegalArgumentException: " + e);
        } catch (RemoteException e) {
            Log.i(TAG, "popup RemoteException: " + e);
        }
    }
}
