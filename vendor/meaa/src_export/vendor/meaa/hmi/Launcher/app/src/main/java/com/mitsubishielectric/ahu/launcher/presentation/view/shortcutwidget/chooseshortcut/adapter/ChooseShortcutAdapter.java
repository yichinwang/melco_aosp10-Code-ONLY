/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.chooseshortcut.adapter;

import android.os.Handler;
import android.os.Looper;
import android.os.RemoteException;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.common.appsdisabler.TBMAppsStatusHelper;
import com.mitsubishielectric.ahu.launcher.R;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.common.LauncherExtServiceManager;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.shortcutcategory.DefinedShortcutCategory;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.shortcutcategory.GetShortcutCategoriesInteractor;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.shortcutcategory.ShortcutCategory;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.LauncherAudioManager;
import com.mitsubishielectric.ahu.launcher.presentation.view.androidshortcuts.AndroidShortcutCategory;
import com.mitsubishielectric.ahu.launcher.presentation.view.common.notification.NotificationsManager;
import com.mitsubishielectric.ahu.launcher.presentation.view.common.scroll.ItemIteratorController;
import com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.chooseshortcut.ChooseShortcutFragment;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerConnectionCallbacks;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerService;

import java.util.List;
import java.util.Locale;

import static com.mitsubishielectric.ahu.launcher.presentation.view.common.scroll.ItemIteratorController.CHANGE_SELECTION;

/**
 * Created by artur.menchenko@globallogic.com
 */

public class ChooseShortcutAdapter extends
        RecyclerView.Adapter<ChooseShortcutAdapter.ChooseShortcutHolder> {
    private static final String TAG = ChooseShortcutAdapter.class.getSimpleName();
    private final DeviceManagerCallback mDeviceManagerCallback;
    private final ChooseShortcutFragment mChooseShortcutFragment;
    private final LauncherExtServiceManager mExtServiceManager;
    private final GetShortcutCategoriesInteractor mGetShortcutCategoriesInteractor;
    private List<ShortcutCategory> mShortcutCategories;
    private final ItemIteratorController mItemIteratorController;

    public ChooseShortcutAdapter(ChooseShortcutFragment chooseShortcutFragment,
                                 GetShortcutCategoriesInteractor getShortcutCategoriesInteractor,
                                 LauncherExtServiceManager extServiceManager,
                                 ItemIteratorController iteratorController) {
        GLog.d(TAG, "ChooseShortcutAdapter()");
        mChooseShortcutFragment = chooseShortcutFragment;
        mGetShortcutCategoriesInteractor = getShortcutCategoriesInteractor;
        mExtServiceManager = extServiceManager;
        mDeviceManagerCallback = new DeviceManagerCallback();
        mExtServiceManager.subscribeOnDmConnect(mDeviceManagerCallback::initDeviceManager);
        mItemIteratorController = iteratorController;
    }

    public void setupWidgetShortcuts() {
        GLog.d(TAG, "setup()");
        List<ShortcutCategory> shortcutCategories =
                mGetShortcutCategoriesInteractor.getShortcutCategories();
        ShortcutCategoriesSorter shortcutCategoriesSorter =
                new ShortcutCategoriesSorter(shortcutCategories);
        mShortcutCategories = shortcutCategoriesSorter.sortAndGet();
    }

    public void setupAndroidShortcuts(List<AndroidShortcutCategory> shortcuts) {
        GLog.d(TAG, "setupAndroidShortcuts shortcuts size " + shortcuts.size());
        mShortcutCategories.addAll(shortcuts);
    }

    @NonNull
    @Override
    public ChooseShortcutHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View shortcutView = LayoutInflater.from(parent.getContext()).inflate(
                R.layout.item_choose_shortcut, parent, false);
        return new ChooseShortcutHolder(shortcutView);
    }

    @Override
    public void onBindViewHolder(@NonNull ChooseShortcutHolder holder, int position) {
        ShortcutCategory shortcutCategory = mShortcutCategories.get(position);
        holder.mName.setText(shortcutCategory.getLabel());
        holder.mIcon.setImageDrawable(shortcutCategory.getIcon());

        String categoryClassName = shortcutCategory.getName();
        View.OnClickListener onEnabledShortcutClickListener = v -> {
            boolean isVisible = mChooseShortcutFragment.getUserVisibleHint();
            GLog.d(TAG, "shortcut category clicked. isVisible: " + isVisible);
            if (isVisible) {
                if (shortcutCategory instanceof AndroidShortcutCategory) {
                    mChooseShortcutFragment.addAndroidShortcut(
                            (AndroidShortcutCategory) shortcutCategory);
                } else {
                    mChooseShortcutFragment.openConfigurationActivity(shortcutCategory);
                }
            }
        };
        if (categoryClassName.equals(DefinedShortcutCategory.MAKE_A_CALL.getCategoryName())) {
            updateMakeACallHolderView(holder, onEnabledShortcutClickListener);
        } else {
            boolean enabled = true;
            if (shortcutCategory instanceof AndroidShortcutCategory) {
                enabled = !((AndroidShortcutCategory) shortcutCategory).isDisabled();
            }
            holder.updateView(enabled, onEnabledShortcutClickListener);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull ChooseShortcutHolder holder, int position, @NonNull List<Object> payloads) {
        if (!payloads.isEmpty() && payloads.contains(CHANGE_SELECTION)) {
            setItemViewBackground(position, holder.itemView);
        } else {
            super.onBindViewHolder(holder, position, payloads);
        }
    }

    private void setItemViewBackground(int itemPosition, View itemView) {
        int backgroundResId;
        if (mItemIteratorController.isSelected(itemPosition)) {
            backgroundResId = hmi.common.resources.R.drawable.app_grp_bt_1_bg_focused;
        } else {
            backgroundResId = hmi.common.resources.R.drawable.app_grp_bt_1_bg;
        }
        itemView.setBackground(itemView.getContext().getDrawable(backgroundResId));
    }

    public int getNextEnabledItemIndex(int currentIndex) {
        if (mShortcutCategories.isEmpty()) {
            return ItemIteratorController.UNDEFINED;
        }
        for(int i = currentIndex + 1; i < mShortcutCategories.size(); i++) {
            if (isItemEnabled(mShortcutCategories.get(i))) {
                return i;
            }
        }
        return currentIndex;
    }

    public int getPreviousEnabledItemIndex(int currentIndex) {
        if (mShortcutCategories.isEmpty()) {
            return ItemIteratorController.UNDEFINED;
        }
        if (currentIndex == ItemIteratorController.UNDEFINED) {
            return getNextEnabledItemIndex(currentIndex);
        }
        for(int i = currentIndex - 1; i >= 0; i--) {
            if (isItemEnabled(mShortcutCategories.get(i))) {
                return i;
            }
        }
        return currentIndex;
    }

    public boolean isItemEnabled(ShortcutCategory shortcutCategory) {
        String categoryClassName = shortcutCategory.getName();
        if (categoryClassName.equals(DefinedShortcutCategory.MAKE_A_CALL.getCategoryName())) {
            int appStatusCode = mChooseShortcutFragment.getTBMAppsStatusCode();
            return !TBMAppsStatusHelper.isAppDisabledByTBM(appStatusCode)
                    && mDeviceManagerCallback.isDeviceConnected();
        } else {
            if (shortcutCategory instanceof AndroidShortcutCategory) {
                return !((AndroidShortcutCategory) shortcutCategory).isDisabled();
            } else {
                return true;
            }
        }
    }

    private void updateMakeACallHolderView(ChooseShortcutHolder holder,
                                           View.OnClickListener onEnabledShortcutClickListener) {
        int appStatusCode = mChooseShortcutFragment.getTBMAppsStatusCode();
        GLog.d(TAG, "updateMakeACallHolderView(); appStatusCode = " + appStatusCode);
        if (TBMAppsStatusHelper.isAppDisabledByTBM(appStatusCode)) {
            holder.updateView(false, v -> {
                GLog.d(TAG, "updateMakeACallHolderView(); send broadcast appStatusCode = "
                        + appStatusCode);
                v.getContext().sendBroadcast(TBMAppsStatusHelper.getBroadcastIntent(appStatusCode));
            });
        } else {
            if (!mDeviceManagerCallback.isDeviceConnected()) {
                GLog.d(TAG, "updateMakeACallHolderView(); no device connected");
                holder.updateView(false, v -> {
                    GLog.d(TAG, "updateMakeACallHolderView(); show no phone popup");
                    LauncherAudioManager.getInstance().playRejectionTone();
                    NotificationsManager.getInstance().showNoPhonePopup();
                });
            } else {
                holder.updateView(true, onEnabledShortcutClickListener);
            }
        }

        boolean isRightToLeft = TextUtils.getLayoutDirectionFromLocale(Locale.getDefault())
                == View.LAYOUT_DIRECTION_RTL;
        GLog.d(TAG, "updateMakeACallHolderView(); isRightToLeft: " + isRightToLeft);
        if (isRightToLeft) {
            holder.mIcon.setScaleX(-1);
        } else {
            holder.mIcon.setScaleX(1);
        }
    }

    @Override
    public int getItemCount() {
        return mShortcutCategories.size();
    }

    public void onDestroy() {
        GLog.d(TAG, "onDestroy()");
        mDeviceManagerCallback.destroy();
        mExtServiceManager.unsubscribeOnDmConnect();
    }

    static class ChooseShortcutHolder extends RecyclerView.ViewHolder {
        final TextView mName;
        final ImageView mIcon;

        ChooseShortcutHolder(View v) {
            super(v);
            mName = v.findViewById(R.id.choose_shortcut_label);
            mIcon = v.findViewById(R.id.choose_shortcut_icon);
        }

        void updateView(boolean enabled, View.OnClickListener onClickListener) {
            setEnabled(enabled);
            itemView.setSoundEffectsEnabled(enabled);
            itemView.setOnClickListener(onClickListener);
        }

        private void setEnabled(boolean enabled) {
            mName.setEnabled(enabled);
            mIcon.setEnabled(enabled);
        }
    }

    class DeviceManagerCallback extends IDeviceManagerConnectionCallbacks.Stub {
        private IDeviceManagerService mDMService;

        @Override
        public void notifyProfileStatusChanged(String deviceId, int profileType,
                                               int profileStatus) {
            GLog.d(TAG, "notifyProfileStatusChanged()");
            new Handler(Looper.getMainLooper()).post(
                    ChooseShortcutAdapter.this::notifyDataSetChanged);
        }

        void initDeviceManager(IDeviceManagerService dm) {
            GLog.d(TAG, "initDeviceManager()");
            mDMService = dm;
            mExtServiceManager.subscribeDeviceConnectionListener(this);
        }

        void destroy() {
            GLog.d(TAG, "destroy()");
            mExtServiceManager.unsubscribeDeviceConnectionListener();
        }

        boolean isDeviceConnected() {
            GLog.d(TAG, "updateView()");
            if (mDMService != null) {
                try {
                    List<DeviceData> devices = mDMService.getConnectedDeviceList(
                            DeviceConstants.PROFILE_HFP);
                    if (devices != null) {
                        boolean status = !devices.isEmpty();
                        GLog.d(TAG, "isDeviceConnected(); status = " + status);
                        return status;
                    }
                } catch (RemoteException e) {
                    GLog.w(TAG, "isDeviceConnected() has remote exception");
                }
            }
            return false;
        }
    }
}
