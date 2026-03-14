/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.statusbar;


import android.app.ActivityManager;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.UserInfo;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Process;
import android.os.UserHandle;
import android.os.UserManager;
import androidx.annotation.NonNull;
import android.view.View;
import android.view.ViewStub;

import com.android.internal.util.UserIcons;
import com.android.systemui.statusbar.policy.UserSwitcherController;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.concurrent.CopyOnWriteArraySet;


/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 */

public class MeaaFullscreenUserSwitcher {

    private static final String TAG = MeaaFullscreenUserSwitcher.class.getSimpleName();

    private View mParent;
    private UserSwitcherController mUserSwitcherController;
    private StatusBar mStatusBar;
    private boolean mShowing;
    private UserManager mUserManager;
    private Context mContext;
    private int mSecondaryUser = UserHandle.USER_OWNER;//USEmR_NULL;

    private final CopyOnWriteArraySet<MeaaFullscreenUserSwitcher.UserChangeListener> mUserChangeListeners = new CopyOnWriteArraySet<>();
    private Intent mSecondaryUserServiceIntent;

    private static MeaaFullscreenUserSwitcher sMeaaFullscreenUserSwitcher;

    public static MeaaFullscreenUserSwitcher getInstance() {
        if (sMeaaFullscreenUserSwitcher == null) {
            sMeaaFullscreenUserSwitcher = new MeaaFullscreenUserSwitcher();
        }
        return sMeaaFullscreenUserSwitcher;
    }

    private MeaaFullscreenUserSwitcher() {
    }


    public void init(StatusBar statusBar,
                     UserSwitcherController userSwitcherController,
                     ViewStub containerStub) {

        mStatusBar = statusBar;
        mUserSwitcherController = userSwitcherController;
        mParent = containerStub.inflate();
        mContext = containerStub.getContext();
        mUserManager = UserManager.get(mContext);

        IntentFilter filter = new IntentFilter();
        filter.addAction(Intent.ACTION_USER_SWITCHED);
        filter.addAction(Intent.ACTION_USER_UNLOCKED);
        filter.addAction(Intent.ACTION_USER_INFO_CHANGED);

        mContext.registerReceiverAsUser(mReceiver, UserHandle.SYSTEM, filter,
                null /* permission */, null /* scheduler */);

        mSecondaryUserServiceIntent = new Intent();
        mSecondaryUserServiceIntent.setComponent(new ComponentName("com.mitsubishielectric.ahu.hmi",
                "com.mitsubishielectric.ahu.hmi.MeaaHMISecondaryUserService"));


    }

    public void onUserSwitched(int newUserId) {
        Starter.getInstance().onUserChanged(newUserId);
        mParent.post(this::showOfflineAuthUi);
    }

    public void show() {
        mShowing = true;
        mParent.setVisibility(View.GONE);
        automaticallySelectUser();
    }

    public void hide() {
        mShowing = false;
        mParent.setVisibility(View.GONE);
    }


    private void automaticallySelectUser() {
        // TODO: Switch according to some policy. This implementation just tries to drop the
        //       keyguard for the current user.
        showOfflineAuthUi();
    }

    void showOfflineAuthUi() {
        // TODO: Show keyguard UI in-place.
        mStatusBar.executeRunnableDismissingKeyguard(null, null, true, true, true);
    }

    public void addUserChangeListener(@NonNull MeaaFullscreenUserSwitcher.UserChangeListener userChangeListener) {
        mUserChangeListeners.add(userChangeListener);
    }

    public final void removeUserChangeListener(@NonNull MeaaFullscreenUserSwitcher.UserChangeListener userChangeListener) {
        mUserChangeListeners.remove(userChangeListener);
    }

    private void notifyUserChanges() {
        for (MeaaFullscreenUserSwitcher.UserChangeListener listener : mUserChangeListeners) {
            listener.onUserChanged();
        }
    }


    /**
     * @return UserRecord of current user, can be null
     * @hide
     */
    public UserSwitcherController.UserRecord getCurrentUser() {
        ArrayList<UserSwitcherController.UserRecord> users = mUserSwitcherController.getUsers();
        if (!users.isEmpty()) {
            return users.get(0);
        }
        return null;
    }

    /**
     * Provides drawable of current user
     *
     * @return
     */
    public final Drawable getCurrentUserDrawable(Context context) {
        int currentUser = ActivityManager.getCurrentUser();
        Bitmap bitmap = mUserManager.getUserIcon(currentUser);
        if (bitmap != null) {
            int avatarSize = mContext.getResources()
                    .getDimensionPixelSize(R.dimen.max_avatar_size);
            bitmap = Bitmap.createScaledBitmap(
                    bitmap, avatarSize, avatarSize, true);
            return new BitmapDrawable(context.getResources(), bitmap);
        }
        return UserIcons.getDefaultUserIcon(context.getResources(), currentUser, false);
    }


    /**
     * Provides the users without current and system
     *
     * @return
     */
    @NonNull
    public final ArrayList<UserSwitcherController.UserRecord> getSwitchableUsers() {
        ArrayList<UserSwitcherController.UserRecord> originalUsers = mUserSwitcherController.getUsers();
        ArrayList<UserSwitcherController.UserRecord> switchableUsers = new ArrayList<>();
        for (UserSwitcherController.UserRecord userRecord : originalUsers) {
            if (userRecord.info != null && userRecord.info.supportsSwitchTo() && !userRecord.isCurrent) {
                switchableUsers.add(userRecord);
            }
        }
        return switchableUsers;
    }

    private BroadcastReceiver mReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            boolean unpauseRefreshUsers = false;
            int forcePictureLoadForId = UserHandle.USER_NULL;

            GLog.d(TAG, "BroadcastReceiver user =" + Process.myUserHandle() + " action  " + intent.getAction());

            if (Intent.ACTION_USER_SWITCHED.equals(intent.getAction())) {

                final int currentId = intent.getIntExtra(Intent.EXTRA_USER_HANDLE, -1);
                final UserInfo userInfo = mUserManager.getUserInfo(currentId);
                // Disconnect from the old secondary user's service
                if (mSecondaryUser != UserHandle.USER_NULL) {
                    GLog.d(TAG, "stop user =" + mSecondaryUser);
                    context.stopServiceAsUser(mSecondaryUserServiceIntent,
                            UserHandle.of(mSecondaryUser));
                    mSecondaryUser = UserHandle.USER_NULL;
                }
                // Connect to the new secondary user's service (purely to ensure that a persistent
                // SystemUI application is created for that user)
                if (userInfo != null && userInfo.id != UserHandle.USER_SYSTEM) {
                    GLog.d(TAG, "start user =" + userInfo.id);

                    context.startServiceAsUser(mSecondaryUserServiceIntent,
                            UserHandle.of(userInfo.id));
                    mSecondaryUser = userInfo.id;
                }
                Starter.getInstance().onUserChanged(mSecondaryUser);
                notifyUserChanges();
            } else if (Intent.ACTION_USER_UNLOCKED.equals(intent.getAction())) {
                // Unlocking the system user may require a refresh
                int userId = intent.getIntExtra(Intent.EXTRA_USER_HANDLE, UserHandle.USER_NULL);
                mSecondaryUser = userId;
                Starter.getInstance().onUserUnlocked(mSecondaryUser);
            } else if (Intent.ACTION_USER_INFO_CHANGED.equals(intent.getAction())) {
                forcePictureLoadForId = intent.getIntExtra(Intent.EXTRA_USER_HANDLE,
                        UserHandle.USER_NULL);
                notifyUserChanges();
            }
        }
    };


    public void logout() {
        mUserSwitcherController.logoutCurrentUser();
    }


    public final void addUser() {
        ArrayList<UserSwitcherController.UserRecord> originalUsers = mUserSwitcherController.getUsers();
        UserSwitcherController.UserRecord userRecordIsAdd = null;
        for (UserSwitcherController.UserRecord userRecord : originalUsers) {
            if (userRecord.isAddUser) {
                userRecordIsAdd = userRecord;
                break;
            }
        }
        if (userRecordIsAdd != null) {
            mUserSwitcherController.switchTo(userRecordIsAdd);
        }
    }

    public boolean isSystemUser() {
        int currentUser = ActivityManager.getCurrentUser();
        return currentUser == UserHandle.USER_SYSTEM;
    }


    public final void addAdapter(WeakReference<UserSwitcherController.BaseUserAdapter> adapterWeakReference) {
        mUserSwitcherController.addAdapter(adapterWeakReference);
    }

    public abstract static class InnerBaseAdapter extends UserSwitcherController.BaseUserAdapter {

        public InnerBaseAdapter(MeaaFullscreenUserSwitcher meaaFullscreenUserSwitcher) {
            super(meaaFullscreenUserSwitcher.mUserSwitcherController);
        }
    }

    public interface UserChangeListener {
        void onUserChanged();
    }

}

