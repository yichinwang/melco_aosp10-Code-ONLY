/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.presentation.view.pageslist.managepopup;

import android.annotation.SuppressLint;
import android.content.res.Resources;
import androidx.fragment.app.FragmentManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.PopupWindow;
import android.widget.LinearLayout;
import android.view.MotionEvent;
import android.graphics.Rect;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.R;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.model.PageLayoutType;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.LauncherAudioManager;
import com.mitsubishielectric.ahu.launcher.presentation.model.HomePagesManager;
import com.mitsubishielectric.ahu.launcher.presentation.navigation.INavigatorBridge;
import com.mitsubishielectric.ahu.launcher.presentation.view.common.notification.NotificationsManager;
import com.mitsubishielectric.ahu.launcher.presentation.view.common.customview.R1TextView;
import java.util.Locale;

/*
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class ManagePagePopupHandler {
    private static final String TAG = ManagePagePopupHandler.class.getSimpleName();
    private final FragmentManager mFragmentManager;
    private final NotificationsManager mNotificationsManager;
    private final HomePagesManager mPagesManager;
    private final INavigatorBridge mNavigatorBridge;
    private View mAnchor;
    private PopupWindow mPopupWindow;
    private PopupWindow mBackgroundPopupWindow;

    private static final float DISABLED_ITEM_ALPHA = 0.5F;
    private static final float ENABLED_ITEM_ALPHA = 1F;

    private final HomePagesManager.OnPageCountChangeListener mOnPageCountListener = () -> {
        final View contentView = mPopupWindow.getContentView();
        initializePopupViews(contentView);
    };

    public ManagePagePopupHandler(FragmentManager fragmentManager, INavigatorBridge navigatorBridge) {
        String logString = String.format(Locale.US, "ManagePagePopupHandler(%s)", fragmentManager);
        GLog.d(TAG, logString);
        mFragmentManager = fragmentManager;
        mNotificationsManager = NotificationsManager.getInstance();
        mPagesManager = HomePagesManager.getInstance();
        mNavigatorBridge = navigatorBridge;
    }

    void setAnchorView(View anchor) {
        String logString = String.format(Locale.US, "setAnchorView(%s)", anchor);
        GLog.d(TAG, logString);
        mAnchor = anchor;
    }

    void showPopup() {
        GLog.d(TAG, "showPopup()");
        if (mPopupWindow != null && mPopupWindow.isShowing()) {
            GLog.d(TAG, "Popup is already shown, skipping");
            return;
        }

        View view = inflateView();
        initializePopupViews(view);
        createAndShowPopup(view);
        mPagesManager.addOnPageCountChangeListener(mOnPageCountListener);
        mPopupWindow.setOnDismissListener(() -> {
            GLog.d(TAG, "removeOnPageCountChangeListener()");
            mPagesManager.removeOnPageCountChangeListener(mOnPageCountListener);
        });
    }

    void hidePopup() {
        GLog.d(TAG, "hidePopup(), mPopupWindow = " + mPopupWindow);
        if (mPopupWindow != null) {
            mPopupWindow.dismiss();
        } else {
            GLog.d(TAG, "hidePopup(), mPopupWindow is null, nothing to do");
        }
        hideBackgroundPopup();
    }

    void hideBackgroundPopup() {
        GLog.d(TAG, "hideBackgroundPopup(), mBackgroundPopupWindow = " + mPopupWindow);
        if (mBackgroundPopupWindow != null) {
            mBackgroundPopupWindow.dismiss();
        } else {
            GLog.d(TAG, "hideBackgroundPopup(), mBackgroundPopupWindow is null, nothing to do");
        }
    }

    public void onPause() {
        GLog.d(TAG, "onPause()");
        hidePopup();
    }

    @SuppressLint("InflateParams")
    private View inflateView() {
        GLog.d(TAG, "inflateView()");
        return LayoutInflater.from(mAnchor.getContext()).inflate(R.layout.manage_pages_popup,
                null);
    }

    private void createAndShowPopup(View view) {
        String logString = String.format(Locale.US, "createAndShowPopup(%s)", view);
        Resources resources = mAnchor.getResources();
        GLog.d(TAG, logString);
        mPopupWindow = new PopupWindow();
        mPopupWindow.setAnimationStyle(R.style.PagePopupAppearanceAnimation);
        mPopupWindow.setContentView(view);
        mPopupWindow.setHeight(resources.getDimensionPixelSize(R.dimen.pages_list_manage_page_popup_complete_height));
        mPopupWindow.setWidth(ViewGroup.LayoutParams.WRAP_CONTENT);
        mPopupWindow.setOutsideTouchable(true);

        mBackgroundPopupWindow = new PopupWindow();
        LinearLayout linearLayout = new LinearLayout(mAnchor.getContext());
        mBackgroundPopupWindow.setContentView(linearLayout);
        mBackgroundPopupWindow.setHeight(ViewGroup.LayoutParams.MATCH_PARENT);
        mBackgroundPopupWindow.setWidth(ViewGroup.LayoutParams.MATCH_PARENT);

        int xOffset = resources.getDimensionPixelSize(R.dimen.pages_list_manage_page_popup_horizontal_offset);
        int yOffset =  - (mAnchor.getHeight()
                + (resources.getDimensionPixelSize(R.dimen.pages_list_manage_page_popup_complete_height)));
        
        boolean isRightToLeft = view.getResources().getConfiguration().getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
        if (isRightToLeft) {
            xOffset = -xOffset;
            view.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED);
            mPopupWindow.setWidth(view.getMeasuredWidth());
        }

        mBackgroundPopupWindow.showAtLocation(mAnchor, 0, 0, 0);
        mBackgroundPopupWindow.setTouchInterceptor(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                if (event.getAction() == MotionEvent.ACTION_DOWN ) {
                    if (isTouchedMyPagesButton(mAnchor, (int) event.getRawX(), (int) event.getRawY())) {
                        //used to handle the state of MyPages button and it's highlight when closing popup
                        mAnchor.setPressed(true);
                    }
                    return true;
                }
                mAnchor.setPressed(false);
                hidePopup();
                return false;
            }
        });

        mPopupWindow.showAsDropDown(mAnchor, xOffset, yOffset);

        String logString2 = String.format(Locale.US,
                "showAsDropDown with anchor = %s; xOffset = %d; yOffset = %d",
                mAnchor, xOffset, yOffset);
        GLog.d(TAG, logString2);
    }

    private boolean isTouchedMyPagesButton(View view, int touchX, int touchY) {
        Rect button = new Rect();
        int[] location = new int[2];
        view.getDrawingRect(button);
        view.getLocationOnScreen(location);
        button.offset(location[0], location[1]);
        return button.contains(touchX, touchY);
    }

    private void initializePopupViews(View view) {
        String logString = String.format(Locale.US, "initializePopupViews(%s)", view);
        GLog.d(TAG, logString);
        final R1TextView addPageItem = view.findViewById(R.id.add_page_item);
        setupViewItem(mPagesManager.canPageBeAdded(),
                addPageItem,
                v -> {
                    GLog.d(TAG, "addPageClicked");
                    if (!mNavigatorBridge.showChooseNewPageLayout(mFragmentManager)) {
                        mPagesManager.onAddPage(PageLayoutType.LAYOUT_50x50);
                        mNotificationsManager.showPageAddedNotification();
                    }
                    hidePopup();
                },
                v -> {
                    GLog.d(TAG, "addPageClicked on disabled button");
                    LauncherAudioManager.getInstance().playRejectionTone();
                    mNotificationsManager.showMaxPageCountWasReachedNotification();
                });

        final R1TextView removePageItem = view.findViewById(R.id.remove_page_item);
        setupViewItem(mPagesManager.canPageBeRearranged(),
                removePageItem,
                v -> {
                    GLog.d(TAG, "removePageClicked");
                    hidePopup();
                    mPagesManager.onRemovePageCurrent();
                    mNotificationsManager.showPageRemovedNotification();
                }, null);

        final R1TextView rearrangePageItem = view.findViewById(R.id.rearrange_pages_item);
        setupViewItem(mPagesManager.canPageBeRearranged(),
                rearrangePageItem,
                v -> {
                    GLog.d(TAG, "reorderPageClicked");
                    hidePopup();
                    mNavigatorBridge.showReorderPages(mFragmentManager);
                }, null);
    }

    private void setupViewItem(boolean isEnabled,
                               R1TextView view,
                               View.OnClickListener enabledClickListener,
                               View.OnClickListener disabledClickListener) {
        String logString = String.format(Locale.US, "setupViewItem(%b, %s, %s, %s)",
                isEnabled, view, enabledClickListener, disabledClickListener);
        GLog.d(TAG, logString);
        view.setEnabled(isEnabled);
        if (isEnabled) {
            view.setAlpha(ENABLED_ITEM_ALPHA);
            view.setOnClickListener(enabledClickListener);
            view.setOnDisabledStateClickListener(null);
        } else {
            view.setAlpha(DISABLED_ITEM_ALPHA);
            view.setOnClickListener(null);
            view.setOnDisabledStateClickListener(disabledClickListener);
        }
    }
}
