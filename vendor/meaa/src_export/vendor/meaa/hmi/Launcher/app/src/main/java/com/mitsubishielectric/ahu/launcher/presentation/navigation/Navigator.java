/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.presentation.navigation;

import android.content.Context;
import android.os.Bundle;
import android.os.RemoteException;

import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.FragmentManager;

import com.mitsubishielectric.ahu.hmi.common.ddpopup.DDPopupServiceManager;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.WidgetSize;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.LauncherAudioManager;
import com.mitsubishielectric.ahu.launcher.presentation.view.chooselayout.ChoosePageLayoutDialogFragment;
import com.mitsubishielectric.ahu.launcher.presentation.view.choosewidget.ChooseWidgetFragment;
import com.mitsubishielectric.ahu.launcher.presentation.view.deletepages.HomeDeletePageDialogFragment;
import com.mitsubishielectric.ahu.launcher.presentation.view.reorderpages.ReorderPagesFragment;
import com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.chooseshortcut.ChooseShortcutFragment;
import com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.manageshortcuts.ManageShortcutsFragment;

import java.util.ArrayList;
import java.util.Locale;
import java.util.Stack;
import java.util.function.Supplier;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com) 03.05.2019
 */

public class Navigator {
    private static final String TAG = Navigator.class.getSimpleName();
    private static final Navigator sOurInstance = new Navigator();
    private final Stack<DialogFragment> mDialogStack = new Stack<>();
    private boolean mIsLaunchShortcutActivity;
    private final DDPopupServiceManager mDDPopupServiceManager = DDPopupServiceManager.getInstance();
    private boolean mDelayedShowPopup;
    private final DDPopupServiceManager.OnDDPopupServiceReadyListener onDDPopupServiceListener =
            () -> {
                if (mDelayedShowPopup) {
                    mDelayedShowPopup = false;
                    try {
                        mDDPopupServiceManager.showDDPopup(Navigator.class.getName());
                    } catch (RemoteException e) {
                        GLog.d(TAG, "Could not show dd popup, RemoteException");
                    }
                }
            };

    private Navigator() {
    }

    public static Navigator getInstance() {
        return sOurInstance;
    }

    public void showManageShortcuts(FragmentManager fragmentManager, Bundle bundle,
                                    VisibleHintSettable homePageVisibility) {
        GLog.d(TAG, String.format(Locale.US, "showManageShortcuts();" +
                        "fragmentManager = %s; bundle = %s; homePageVisibility = %s",
                fragmentManager, bundle, homePageVisibility));
        Supplier<DialogFragment> dialogFragmentSupplier = ManageShortcutsFragment::new;
        showDialog(ManageShortcutsFragment.TAG, fragmentManager, bundle,
                dialogFragmentSupplier, homePageVisibility);
    }

    public void showDialog(String tag, FragmentManager fragmentManager, Bundle bundle,
                           Supplier<DialogFragment> supplier,
                           VisibleHintSettable homePageVisibility) {
        GLog.d(TAG, String.format(TAG, "showDialog: %s; homePageVisibility = %s",
                tag, homePageVisibility));
        if (isFragmentAdded(tag)) {
            GLog.d(TAG, String.format(Locale.US,
                    "showDialog: %s; skip, has been already added", tag));
            return;
        }
        DialogFragment fragment = (DialogFragment) fragmentManager.findFragmentByTag(tag);
        if (fragment == null) {
            fragment = supplier.get();
        } else {
            fragment.dismissAllowingStateLoss();
        }
        fragment.setArguments(bundle);
        fragment.show(fragmentManager, tag);

        setHomePageVisibility(homePageVisibility, false);
        pushDialogFragment(fragment);
    }

    public void pushDialogFragment(DialogFragment dialogFragment) {
        setUserVisibilityLastFragment(false);
        mDialogStack.push(dialogFragment);
        dialogFragment.setUserVisibleHint(true);
    }

    private boolean isFragmentAdded(String tag) {
        GLog.d(TAG, String.format(Locale.US,
                "isFragmentAdded(%s), mDialogStack[%s]", tag, mDialogStack));
        for (int i = mDialogStack.size() - 1; i >= 0; --i) {
            if (tag.equals(mDialogStack.get(i).getTag())) {
                return true;
            }
        }
        return false;
    }

    private void setUserVisibilityLastFragment(boolean isVisible) {
        if (mDialogStack.isEmpty()) {
            return;
        }
        DialogFragment dialogFragment = mDialogStack.peek();
        GLog.d(TAG, String.format(Locale.US,
                "setUserVisibilityLastFragment %s; isVisible %b", dialogFragment, isVisible));
        if (dialogFragment != null) {
            dialogFragment.setUserVisibleHint(isVisible);
        }
    }

    public void showChooseShortcut(FragmentManager fragmentManager, boolean isInEditMode,
                                   WidgetSize widgetSize, String widgetId, int shortcutPosition,
                                   VisibleHintSettable homePageVisibility) {
        GLog.d(TAG, String.format(Locale.US, "showChooseShortcut(); " +
                        "isInEditMode = %s; widgetSize = %s; widgetId = %s; shortcutPosition = %d",
                isInEditMode, widgetSize, widgetId, shortcutPosition));
        int widgetSizeEnumIndex = widgetSize.ordinal();
        Bundle bundle = ChooseShortcutFragment.createBundle(isInEditMode, widgetSizeEnumIndex,
                widgetId, shortcutPosition);
        Supplier<DialogFragment> dialogFragmentSupplier = ChooseShortcutFragment::new;
        showDialog(ChooseShortcutFragment.TAG, fragmentManager, bundle,
                dialogFragmentSupplier, homePageVisibility);
    }

    public void closeDialog(DialogFragment fragment) {
        GLog.d(TAG, String.format(Locale.US, "closeDialog: %s", fragment));
        if (mDialogStack.isEmpty()) {
            GLog.d(TAG, "closeDialog: Error stack is empty");
            return;
        }
        boolean isRemoved = mDialogStack.remove(fragment);
        if (!isRemoved) {
            GLog.d(TAG, "closeDialog: Error fragment not exist " + fragment);
        }
        if (fragment != null) {
            fragment.setUserVisibleHint(false);
        }
        setUserVisibilityLastFragment(true);
    }

    public void setHomePageVisibility(VisibleHintSettable homePageVisibility, boolean isVisible) {
        if (mDialogStack.empty() && homePageVisibility != null) {
            GLog.d(TAG, String.format(Locale.US, "setHomePageVisibility(%s): %b",
                    homePageVisibility, isVisible));
            homePageVisibility.setUserVisibleHint(isVisible);
        }
    }

    public void showChooseNewPageLayout(FragmentManager fragmentManager,
                                        VisibleHintSettable homePageVisibility) {
        GLog.d(TAG, "showChooseNewPageLayout()");
        Supplier<DialogFragment> dialogFragmentSupplier = ChoosePageLayoutDialogFragment::new;
        showDialog(ChoosePageLayoutDialogFragment.TAG, fragmentManager, null,
                dialogFragmentSupplier, homePageVisibility);
    }

    public void showReorderPages(FragmentManager fragmentManager,
                                 VisibleHintSettable homePageVisibility) {
        GLog.d(TAG, String.format(Locale.US, "showReorderPages(%s)", fragmentManager));
        Supplier<DialogFragment> dialogFragmentSupplier = ReorderPagesFragment::new;
        showDialog(ReorderPagesFragment.TAG, fragmentManager, null,
                dialogFragmentSupplier, homePageVisibility);
    }

    public boolean isReorderPageShown() {
        boolean reorderPageShown = isFragmentAdded(ReorderPagesFragment.TAG);
        GLog.i(TAG, "isReorderPageShown = " + reorderPageShown);
        return reorderPageShown;
    }

    public boolean isChooseWidgetFragmentShown() {
        boolean chooseWidgetPageShown = isFragmentAdded(ChooseWidgetFragment.TAG);
        GLog.i(TAG, "isChooseWidgetFragmentShown = " + chooseWidgetPageShown);
        return chooseWidgetPageShown;
    }

    public boolean isManageShortcutsPageShown() {
        boolean manageShortcutsPageShown = isFragmentAdded(ManageShortcutsFragment.TAG);
        GLog.i(TAG, "isManageShortcutsPageShown = " + manageShortcutsPageShown);
        return manageShortcutsPageShown;
    }

    public void clearHomeScreen(FragmentManager fragmentManager) {
        GLog.d(TAG, String.format(Locale.US, "clearHomeScreen(%s)", fragmentManager));
        dismissChooseShortcutFragment(fragmentManager);
        dismissManageShortcutFragment(fragmentManager);
    }

    private void dismissChooseShortcutFragment(FragmentManager fragmentManager) {
        ChooseShortcutFragment fragment = (ChooseShortcutFragment) fragmentManager
                .findFragmentByTag(ChooseShortcutFragment.TAG);
        if (fragment != null) {
            GLog.i(TAG, "dismissChooseShortcutFragment, ChooseShortcutFragment = " + fragment);
            fragment.dismissAllowingStateLoss();
        }
    }

    private void dismissManageShortcutFragment(FragmentManager fragmentManager) {
        ManageShortcutsFragment fragment = (ManageShortcutsFragment) fragmentManager
                .findFragmentByTag(ManageShortcutsFragment.TAG);
        if (fragment != null) {
            GLog.i(TAG, "dismissManageShortcutFragment, ManageShortcutsFragment = " + fragment);
            fragment.dismissAllowingStateLoss();
        }
    }

    public void showDeletePage(FragmentManager fragmentManager,
                               VisibleHintSettable homePageVisibility) {
        GLog.d(TAG, String.format(Locale.US, "showDeletePage(%s)", fragmentManager));
        Supplier<DialogFragment> dialogFragmentSupplier = HomeDeletePageDialogFragment::new;
        showDialog(HomeDeletePageDialogFragment.TAG, fragmentManager, null,
                dialogFragmentSupplier, homePageVisibility);
    }

    public void showDdcPopup(Context context) {
        GLog.d(TAG, String.format(Locale.US, "showPopup(context(%s))", context.toString()));
        LauncherAudioManager.getInstance().playRejectionToneForced();
        try {
            int result = mDDPopupServiceManager.showDDPopup(Navigator.class.getName());
            if (result == DDPopupServiceManager.SERVICE_NOT_READY) {
                mDelayedShowPopup = true;
                mDDPopupServiceManager.init(context);
                mDDPopupServiceManager.addDDPopupServiceReadyListener(onDDPopupServiceListener);
            }
        } catch (RemoteException w) {
            GLog.w(TAG, "Unable to showDriverDistractionPopup");
        }
    }

    public void closeAllDialogs() {
        GLog.d(TAG, "closeAllDialogs: stack size = " + mDialogStack.size());
        new ArrayList<>(mDialogStack).forEach(DialogFragment::dismissAllowingStateLoss);
        if (!mDialogStack.empty()) {
            GLog.d(TAG, "closeAllDialogs clear stack");
            mDialogStack.clear();
        }
    }

    public boolean isAllDialogsClosed() {
        return mDialogStack.isEmpty();
    }

    public void onResume() {
        GLog.d(TAG, "onResume");
        setUserVisibilityLastFragment(true);
    }

    public void onPause() {
        GLog.d(TAG, "onPause");
        setUserVisibilityLastFragment(false);
    }

    public void setLaunchShortcutActivity(boolean isLaunchShortcutActivity) {
        GLog.d(TAG, "setLaunchShortcutActivity " + isLaunchShortcutActivity);
        mIsLaunchShortcutActivity = isLaunchShortcutActivity;
    }

    public boolean isLaunchShortcutActivity() {
        return mIsLaunchShortcutActivity;
    }
}
