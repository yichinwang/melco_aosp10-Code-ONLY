/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appdrawer.utils;

import android.content.ContentValues;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appdrawer.AppDrawerServiceManager;
import com.mitsubishielectric.ahu.hmi.common.platformservices.PlatformServicesManager;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.lib.commonappdrawer.IAppDrawerService;
import com.mitsubishielectric.ahu.lib.commonappdrawer.PlatformServicesManagerProvider;
import com.mitsubishielectric.ahu.lib.commonappdrawer.utils.ApplicationRepositoryUtils;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceInterface;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceListener;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.lang.ref.WeakReference;
import java.util.Arrays;

import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.APP_DRAWER_URI;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.SORT_A_TO_Z;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.SORT_TYPE;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.COLUMN_DATA_KEY;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.COLUMN_DATA_VALUE;

/**
 * Created by artur.menchenko@globallogic.com on 01/10/20.
 */
public final class ResetToDefaultHelper {
    private static final String TAG = ResetToDefaultHelper.class.getSimpleName();
    private PlatformServicesManager mPlatformServicesManager;
    private PlatformServicesManager.ServiceStateChangedCallback mSystemSettingsCallback;
    private final SystemSettingServiceListener mSystemSettingServiceListener =
            new SystemSettingServiceListener(this);
    private ISystemSettingServiceInterface mSystemSettingServiceInterface;
    private Context mContext;
    private static IAppDrawerService mAppDrawerService;
    private AppDrawerServiceManager.OnAppDrawerServiceReadyListener mOnAppDrawerServiceReadyListener;

    public ResetToDefaultHelper(Context context) {
        mContext = context;

        mOnAppDrawerServiceReadyListener = appDrawerService -> mAppDrawerService = appDrawerService;
        AppDrawerServiceManager.getInstance().addOnAppDrawerServiceReadyListener(
                mOnAppDrawerServiceReadyListener);

        mPlatformServicesManager = PlatformServicesManagerProvider.getInstance()
                .getPlatformServicesManager();
        mSystemSettingsCallback = (binder) -> {
            if (binder != null) {
                mSystemSettingServiceInterface = ISystemSettingServiceInterface.Stub.asInterface(binder);
                try {
                    mSystemSettingServiceInterface.subscribe(mSystemSettingServiceListener);
                } catch (RemoteException e) {
                    GLog.w(TAG, "Failed to register System Setting Service callback");
                }
            }
        };
        mPlatformServicesManager.subscribeSystemSettingsService(mSystemSettingsCallback);
    }

    public void onDestroy() {
        if (mPlatformServicesManager != null && mSystemSettingsCallback != null) {
            mPlatformServicesManager.unsubscribe(mSystemSettingsCallback);
        }
        if (mOnAppDrawerServiceReadyListener != null) {
            AppDrawerServiceManager.getInstance().removeOnAppDrawerServiceReadyListener(
                    mOnAppDrawerServiceReadyListener);
            mOnAppDrawerServiceReadyListener = null;
        }
        mPlatformServicesManager = null;
    }

    public void saveSortState() {
        ContentValues contentValues = new ContentValues();
        contentValues.put(COLUMN_DATA_KEY, SORT_TYPE);
        contentValues.put(COLUMN_DATA_VALUE, SORT_A_TO_Z);
        int saveOperationStatus = mContext.getContentResolver().update(
                APP_DRAWER_URI, contentValues, null, null);
        GLog.d(TAG, "Save sort status: " + saveOperationStatus);
    }

    private void saveDefaultFavorites() {
        ApplicationRepositoryUtils.saveDefaultFavorites(mContext);
    }

    private static class SystemSettingServiceListener extends ISystemSettingServiceListener.Stub {

        private final WeakReference<ResetToDefaultHelper> mWeakRef;

        public SystemSettingServiceListener(ResetToDefaultHelper sc) {
            mWeakRef = new WeakReference<>(sc);
        }

        @Override
        public void notifyStatus(int kind, int value) {
            switch (kind) {
                case SysInterfaceConstant.Kind.RESET_APP_DRAWER_TO_DEFAULT_ORDER:
                    GLog.d(TAG, "RESET_APP_DRAWER_TO_DEFAULT_ORDER");
                    new Handler(Looper.getMainLooper()).post(() -> {
                        if (mWeakRef.get() != null) {
                            mWeakRef.get().saveDefaultFavorites();
                            try {
                                if (mAppDrawerService != null) {
                                    GLog.d(TAG, "mAppDrawerService.reloadAll()");
                                    mAppDrawerService.reloadAll();
                                }
                            } catch (RemoteException e) {
                                GLog.d(TAG, "Remote exception in notifyStatus");
                            }
                        } else {
                            GLog.d(TAG, "SystemSettingServiceListener mWeakRef.get() == null");
                        }
                    });
                    break;
                case SysInterfaceConstant.Kind.RESET_RESTORE_APPS:
                    GLog.d(TAG, "RESET_RESTORE_APPS");
                    new Handler(Looper.getMainLooper()).post(() -> {
                        if (mWeakRef.get() != null) {
                            mWeakRef.get().saveSortState();
                            try {
                                if (mAppDrawerService != null) {
                                    GLog.d(TAG, "mAppDrawerService.reloadAll()");
                                    mAppDrawerService.resetFavoritesOrder();
                                    mAppDrawerService.reloadAll();
                                }
                            } catch (RemoteException e) {
                                GLog.d(TAG, "Remote exception in notifyStatus");
                            }
                        } else {
                            GLog.d(TAG, "SystemSettingServiceListener mWeakRef.get() == null");
                        }
                    });
                    break;
                default:
                    break;
            }
        }
    }
}
