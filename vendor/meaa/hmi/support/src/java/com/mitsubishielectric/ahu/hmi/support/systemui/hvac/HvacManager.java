/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.support.systemui.hvac;

import android.annotation.NonNull;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.Message;
import android.os.RemoteException;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import com.mitsubishielectric.ahu.hmi.common.utils.RemoteViewsOverflowChecker;

import java.util.Locale;

/**
 * Created by sergii.muzychuk@globallogic.com on 10.06.20.
 */
public final class HvacManager {

    private static final String TAG = HvacManager.class.getSimpleName();

    private static final String SYSTEM_UI_PACKAGE_NAME = "com.android.systemui";
    private static final String SERVICE_NAME = "com.android.systemui.service.statusbar.hvac.HvacService";
    private static final int REMOTE_VIEW_MAX_SIZE_BYTES = 1024 * 100;//100kb

    private static final int MSG_POPUP_OPENED = 1;
    private static final int MSG_POPUP_CLOSED = 2;
    private static final int MSG_POPUP_SEEK_BAR = 3;
    private static final int MSG_POPUP_BUTTON = 4;

    private ServiceConnection mConnection;
    private IHvacManagerListener mHvacManagerListener;
    private IHvacInterface mService;
    private IHvacCallback.Stub mCallback;

    public HvacManager(@NonNull Context context, @NonNull IHvacManagerListener hvacManagerListener) {
        init(hvacManagerListener);
        bind(context, new ComponentName(SYSTEM_UI_PACKAGE_NAME, SERVICE_NAME));
        GLog.i(TAG, "constructor: " + context + " listener " + hvacManagerListener + this);
    }

    private void init(IHvacManagerListener hvacManagerListener) {
        mHvacManagerListener = hvacManagerListener;
        initCallback();
        initConnectionListener();
    }

    private void bind(Context context, ComponentName componentName) {
        Intent intent = new Intent();
        intent.setComponent(componentName);
        context.bindService(intent, mConnection, Context.BIND_AUTO_CREATE);
    }

    private void initConnectionListener() {
        mConnection = new ServiceConnection() {
            public void onServiceConnected(ComponentName className,
                                           IBinder service) {
                GLog.i(TAG, "onServiceConnected: " + className);
                if (className.getClassName().equals(SERVICE_NAME)) {
                    serviceReady(service);
                }
            }

            public void onServiceDisconnected(ComponentName className) {
                GLog.i(TAG, "onServiceDisconnected: " + className);
                mService = null;
            }
        };
    }

    private final Handler mHandler = new Handler(Looper.getMainLooper()) {
        @Override
        public void handleMessage(android.os.Message msg) {
            switch (msg.what) {
                case MSG_POPUP_OPENED: {
                    GLog.d(TAG, "handleMessage: onPopupShowed");
                    mHvacManagerListener.onPopupShowed();
                    break;
                }
                case MSG_POPUP_CLOSED: {
                    GLog.d(TAG, "handleMessage: onPopupClosed");
                    mHvacManagerListener.onPopupClosed();
                    break;
                }
                case MSG_POPUP_SEEK_BAR: {
                    GLog.d(TAG, "handleMessage: onSeekBarProgressChanged");
                    ViewChangeResponse viewChangeResponse = (ViewChangeResponse) msg.obj;
                    mHvacManagerListener.onSeekBarProgressChanged(viewChangeResponse.getValue(),
                            viewChangeResponse.getResourceId(), viewChangeResponse.isFromUser());
                    break;
                }
                case MSG_POPUP_BUTTON: {
                    GLog.d(TAG, "handleMessage: onButtonStateChanged");
                    ViewChangeResponse viewChangeResponse = (ViewChangeResponse) msg.obj;
                    mHvacManagerListener.onButtonStateChanged(viewChangeResponse.getValue(),
                            viewChangeResponse.getResourceId());
                    break;
                }
                default:
                    super.handleMessage(msg);
            }
        }
    };

    private void initCallback() {
        mCallback = new IHvacCallback.Stub() {
            @Override
            public void onPopupShowed() throws RemoteException {
                mHandler.obtainMessage(MSG_POPUP_OPENED).sendToTarget();
            }

            @Override
            public void onPopupClosed() throws RemoteException {
                mHandler.obtainMessage(MSG_POPUP_CLOSED).sendToTarget();
            }

            @Override
            public void onSeekBarProgressChanged(int progress, int resourceId, boolean fromUser) throws RemoteException {
                Message message = mHandler.obtainMessage(MSG_POPUP_SEEK_BAR);
                message.obj = new ViewChangeResponse(progress, resourceId, fromUser);
                message.sendToTarget();
            }

            @Override
            public void onButtonStateChanged(int action, int resourceId) throws RemoteException {
                Message message = mHandler.obtainMessage(MSG_POPUP_BUTTON);
                message.obj = new ViewChangeResponse(action, resourceId, true);
                message.sendToTarget();
            }
        };
    }

    private void serviceReady(IBinder binder) {
        GLog.d(TAG, "serviceReady" + binder);
        mService = IHvacInterface.Stub.asInterface(binder);
        registerCallback();
    }

    private void registerCallback() {
        GLog.d(TAG, "registerCallback: " + mCallback);
        try {
            mService.registerCallback(mCallback);
        } catch (RemoteException e) {
            GLog.w(TAG, "registerCallback: error");
        }
    }

    public void unregisterCallback() {
        GLog.d(TAG, "unregisterCallback: " + mCallback);
        try {
            mService.unregisterCallback(mCallback);
        } catch (RemoteException e) {
            GLog.w(TAG, "unregisterCallback: error");
        }
    }

    public boolean isAttached() {
        return (mService != null);
    }

    /**
     * Show popup with specified hvac data.
     * After calling {@link package.class#detach(Context)} this method is being skipped,
     * a new instance is required after that.
     *
     * @param hvacData - popup data wrapper
     *
     * @throws IllegalArgumentException if the size of the RemoteViews is exceeded the limit,
     * currently 100kb
     */
    public void showPopup(HvacData hvacData) throws IllegalArgumentException {
        GLog.d(TAG, "showPopup: width: " + hvacData.getWidth() + "; height" +
                hvacData.getHeight() +"; view" + hvacData.getRemoteViews() +
                "; isAttachecd " + isAttached());
        if (isAttached()) {
            try {
                RemoteViewsOverflowChecker.checkOverflow(hvacData.getRemoteViews(),
                        REMOTE_VIEW_MAX_SIZE_BYTES,"showPopup");
                mService.showPopup(hvacData);
            } catch (RemoteException e) {
                GLog.w(TAG, "showPopup: error");
            }
        } else {
            GLog.w(TAG, "Not attached to service or detached");
        }
    }

    /**
     * Update popup with specified hvac update data.
     * After calling {@link package.class#detach(Context)} this method is being skipped,
     * a new instance is required after that.
     *
     * @param hvacUpdateData - popup update data wrapper
     */
    public void updatePopup(HvacUpdateData hvacUpdateData) {
        GLog.d(TAG, "updatePopup");
        if (isAttached()) {
            try {
                mService.updatePopup(hvacUpdateData);
            } catch (RemoteException e) {
                GLog.w(TAG, "updatePopup: error");
            }
        } else {
            GLog.w(TAG, "Not attached to service or detached");
        }
    }

    /**
     * Close previously showed popup.
     * After calling {@link package.class#detach(Context)} this method is being skipped,
     * a new instance is required after that.
     */
    public void closePopup() {
        GLog.d(TAG, "closePopup: ");
        if (isAttached()) {
            try {
                mService.closePopup();
            } catch (RemoteException e) {
                GLog.w(TAG, "closePopup: error");
            }
        } else {
            GLog.w(TAG, "Not attached to service or detached");
        }
    }

    /**
     * Detach from service and remove from listener
     * After call this method instance will be not valid and methods
     * {@link package.class#showPopup(HvacData)},
     * {@link package.class#updatePopup(HvacUpdateData)},
     * and
     * {@link package.class#closePopup()}
     * will be skipped
     *
     * @param context
     */
    public void detach(Context context) {
        GLog.d(TAG, "detach: ");
        if (isAttached()) {
            unregisterCallback();
            context.unbindService(mConnection);
        }
    }

    /**
     * Interface which triggered when HVAC popup is showed or closed
     */
    public interface IHvacManagerListener {
        /**
         * called when popup is showed
         */
        void onPopupShowed();

        /**
         * called when popup is closed
         */
        void onPopupClosed();

        /**
         * called when seek bar progress changed
         */
        void onSeekBarProgressChanged(int progress, int resourceId, boolean fromUser);

        /**
         * called when button state changed
         */
        void onButtonStateChanged(int action, int resourceId);
    }

    private class ViewChangeResponse {
        private final int mValue;
        private final int mResourceId;
        private final boolean mIsFromUser;

        public ViewChangeResponse(int value, int resourceId, boolean fromUser) {
            mValue = value;
            mResourceId = resourceId;
            mIsFromUser = fromUser;
        }

        public int getValue() {
            return mValue;
        }

        public int getResourceId() {
            return mResourceId;
        }

        public boolean isFromUser() {
            return mIsFromUser;
        }
    }
}
