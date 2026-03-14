/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appdrawer.listeners;

import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.RemoteException;
import android.view.View;

import com.mitsubishielectric.ahu.appdrawer.AppDrawerApplication;
import com.mitsubishielectric.ahu.appdrawer.AppDrawerServiceManager;
import com.mitsubishielectric.ahu.appdrawer.R;
import com.mitsubishielectric.ahu.appdrawer.adapters.PageAdapter;
import com.mitsubishielectric.ahu.appdrawer.utils.AppDrawerNotificationManager;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.lib.commonappdrawer.AppIntentFactory;
import com.mitsubishielectric.ahu.lib.commonappdrawer.IAppDrawerService;
import com.mitsubishielectric.ahu.lib.commonappdrawer.R1LApplication;
import com.mitsubishielectric.ahu.lib.commonappdrawer.controllers.ItemIteratorController;

import java.util.Objects;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import static com.mitsubishielectric.ahu.appdrawer.utils.AppDrawerNotificationManager.UNDEFINED;
import static com.mitsubishielectric.ahu.appdrawer.utils.AppDrawerNotificationManager.UNDO_ACTION_ADD_FAVORITE;
import static com.mitsubishielectric.ahu.appdrawer.utils.AppDrawerNotificationManager.UNDO_ACTION_REMOVE_FAVORITE;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.intents.AppIntentBuilder.IS_SEND_BROADCAST;

/**
 * Created by Andrii Dyptan (andrii.dyptan@globallogic.com)
 */
public class AdapterItemClickListener {
    private static final String TAG = AdapterItemClickListener.class.getSimpleName();

    private Context mContext;
    private final int mMaxFavoriteApps;
    private ItemIteratorController mItemIteratorController;
    private PageAdapter mAdapter;
    private IAppDrawerService mAppDrawerService;
    private AppDrawerServiceManager.OnAppDrawerServiceReadyListener mOnAppDrawerServiceReadyListener;

    public AdapterItemClickListener(Context context, @Nullable ItemIteratorController iic,
                                    PageAdapter adapter) {
        mContext = context;
        mMaxFavoriteApps = mContext.getResources().getInteger(R.integer.max_favorite_apps);
        mItemIteratorController = iic;
        mAdapter = adapter;
        mOnAppDrawerServiceReadyListener = appDrawerService -> mAppDrawerService = appDrawerService;
        AppDrawerServiceManager.getInstance().addOnAppDrawerServiceReadyListener(
                mOnAppDrawerServiceReadyListener);
    }

    public void onItemClick(View view, int position) throws RemoteException {
        GLog.d(TAG, "onItemClick: view = [" + view + "], position = [" + position + "]");
        if (mContext == null) {
            GLog.w(TAG, "Can't start application: Context == null");
            return;
        }
        R1LApplication app = mAdapter.getItem(position);
        if (isAppEnabled(app)) {
            mAppDrawerService.addApplicationToRecent(app.getPackageName());
        }
        Intent launchIntent = AppIntentFactory.createAppIntent(mContext, app);

        if (launchIntent == null) {
            GLog.d(TAG, "Cannot launch app, launchIntent == null" +
                    " with name: " + app.getUniqueName());
        } else if (launchIntent.getBooleanExtra(IS_SEND_BROADCAST, false)) {
            mContext.sendBroadcast(launchIntent);
            GLog.d(TAG, "sendBroadcast() " + launchIntent.toString());
        } else if (launchIntent.resolveActivity(mContext.getPackageManager()) != null) {
            GLog.d(TAG, "startActivity " + launchIntent.toString());
            mContext.startActivity(launchIntent);
        } else {
            GLog.d(TAG, "Cannot launch app with name: " + app.getUniqueName());
        }
    }

    public void swapFavorites(String one, String two) throws RemoteException {
        mAppDrawerService.swapFavorites(one, two);
    }

    public void moveFavorite(String packageName, String packageTo) throws RemoteException {
        mAppDrawerService.moveFavorite(packageName, packageTo);
    }

    public void onFavoriteClick(View v, int position, Drawable drawable) throws RemoteException {
        if (0 <= position && position < mAdapter.getItemCount()) {
            R1LApplication app = mAdapter.getItem(position);
            GLog.d(TAG, "onFavoriteClick: v = [" + v + "], position = [" + position + "]," +
                    " drawable = [" + drawable + "]");
            if (v.isSelected()) {
                int favouritePosition = mAppDrawerService.getFavoritesPosition(app.getPackageName());
                if (favouritePosition == UNDEFINED) {
                    favouritePosition = 0;
                }
                mAppDrawerService.removeApplicationFromFavourites(app.getPackageName());
                showNotificationWithUndoAction(app, favouritePosition,
                        hmi.common.resources.R.string.app_drawer_favorite_removed_app,
                        UNDO_ACTION_REMOVE_FAVORITE, false, drawable);
            } else {
                if (mAppDrawerService.getFavoritesCount() < mMaxFavoriteApps) {
                    mAppDrawerService.addApplicationToFavouritesToPosition(0, app.getPackageName());
                    showNotificationWithUndoAction(app, UNDEFINED,
                            hmi.common.resources.R.string.app_drawer_favorite_added_app,
                            UNDO_ACTION_ADD_FAVORITE, true, drawable);
                } else {
                    AppDrawerNotificationManager appDrawerNotificationManager =
                            ((AppDrawerApplication) v.getContext().getApplicationContext())
                                    .getAppDrawerNotificationManager();
                    appDrawerNotificationManager.
                            showNotificationUnableToAddFavorites(app, drawable);
                }
            }
            if (mItemIteratorController != null) {
                mItemIteratorController.unSelectAndUnsubscribe();
            }
        } else {
            GLog.d(TAG, "app with position=" + position + " is already removed");
        }
    }

    private void showNotificationWithUndoAction(@NonNull R1LApplication app, int position,
                                                int stringConstId, @NonNull String undoAction,
                                                boolean isFavourite, Drawable drawable) {
        final String subTitle = String.format(Objects.requireNonNull(
                mContext.getResources().getString(stringConstId)),
                app.getLabel());

        AppDrawerNotificationManager appDrawerNotificationManager =
                ((AppDrawerApplication) mContext.getApplicationContext())
                        .getAppDrawerNotificationManager();

        appDrawerNotificationManager.showNotificationWithUndoAction(
                app.getLabel(),
                subTitle,
                undoAction, app, position, isFavourite, drawable);
    }

    public void clear() {
        mContext = null;
        mItemIteratorController = null;
        mAdapter = null;

        if (mOnAppDrawerServiceReadyListener != null) {
            AppDrawerServiceManager.getInstance().removeOnAppDrawerServiceReadyListener(
                    mOnAppDrawerServiceReadyListener);
            mOnAppDrawerServiceReadyListener = null;
        }
    }

    private boolean isAppEnabled(R1LApplication app) {
        return app.isEnabled() && !(app.isDisabledByOta() || app.isDisabledByAppManager() ||
                app.isDisabledByTBM() || app.isDisabledByAntiTheft() ||
                app.isDisabledByCarInMotion());
    }
}
