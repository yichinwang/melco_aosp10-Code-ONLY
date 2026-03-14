/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.statusbar.hvac;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.graphics.Point;
import android.os.IBinder;
import android.view.Display;
import android.view.WindowManager;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

/**
 * Created by sergii.muzychuk@globallogic.com on 21.07.20.
 */
public final class HvacDialogHelper {

    private static final String TAG = HvacDialogHelper.class.getSimpleName();
    private static final int UNDEFINED = -1;

    private int mHvacPositionX;
    private int mHvacPositionY;

    private ServiceConnection mConnection;
    private HvacService.HvacStub mHvacBinder;
    private final boolean mIsHorizontalNavigationBar;
    private int mIndex;
    private int mHeight;

    public HvacDialogHelper(Context context) {
        mIndex = UNDEFINED;
        initConnectionListener();
        String serviceName = HvacService.class.getCanonicalName();
        mIsHorizontalNavigationBar = com.android.systemui.service.navigationbar.utils.
                GraphicUtils.isHorizontalNavigationBar(context);
        bind(context, new ComponentName(context.getPackageName(), serviceName));
        initHeight(context);
        GLog.d(TAG, "HvacDialogHelper: " + mIsHorizontalNavigationBar);
    }

    /**
     * Calculate position of HvacDialog which should be located near climate icon in navigation
     * Take to account the placement of navigation horizontal and vertical
     * if navBar vertical
     *     positionX = (item width)
     *     positionY = (item height) * index
     * else
     *     positionX = (item width) * index
     *     positionY = height of screen without navigation - (item height)
     *
     * @param index the index of climate in navigation bar
     * @param itemWidth width of navigation item
     * @param itemHeight height of navigation
     */
    public final void updateDialogPosition(int index, int itemWidth, int itemHeight) {
        GLog.d(TAG, "updateDialogPosition: index: " + index + "; itemWidth:" +
                itemWidth + "; itemHeight: " + itemHeight);
        if (mIndex == index) {
            return;
        }
        mIndex = index;
        if (mIsHorizontalNavigationBar) {
            mHvacPositionX = index * itemWidth;
            mHvacPositionY = mHeight - itemHeight;
        } else {
            mHvacPositionX = itemWidth;
            mHvacPositionY = index * itemHeight;
        }
        GLog.d(TAG, "updateDialogPosition: x: " + mHvacPositionX +
                "; y:" + mHvacPositionY + ", binder="+mHvacBinder);

        if (mHvacBinder != null) {
            mHvacBinder.setPosition(mHvacPositionX, mHvacPositionY);
        }
    }

    private void initHeight(Context context) {
        WindowManager windowManager
                = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
        Display display = windowManager.getDefaultDisplay();
        Point size = new Point();
        display.getSize(size);
        mHeight = size.y;
    }

    private void bind(Context context, ComponentName componentName) {
        Intent intent = new Intent();
        intent.setComponent(componentName);
        context.bindService(intent, mConnection, Context.BIND_AUTO_CREATE);
    }

    private void initConnectionListener() {
        mConnection = new ServiceConnection() {
            public void onServiceConnected(ComponentName className,
                                           IBinder binder) {
                GLog.i(TAG, "onServiceConnected: " + className);
                String serviceName = HvacService.class.getCanonicalName();
                if (className.getClassName().equals(serviceName)) {
                    mHvacBinder = ((HvacService.HvacStub)binder);
                    mHvacBinder.setPosition(mHvacPositionX, mHvacPositionY);
                }
            }

            public void onServiceDisconnected(ComponentName className) {
                GLog.i(TAG, "onServiceDisconnected: " + className);
                mHvacBinder = null;
            }
        };
    }
}
