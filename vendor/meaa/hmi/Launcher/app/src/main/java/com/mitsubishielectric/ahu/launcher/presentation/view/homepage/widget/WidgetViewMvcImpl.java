/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.presentation.view.homepage.widget;

import static com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.widgettype.DefinedWidgetType.PHONE_FAVORITES;
import static com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.widgettype.DefinedWidgetType.PHONE_RECENTS;

import android.animation.Animator;
import android.app.Activity;
import android.content.Context;
import android.graphics.Rect;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import android.view.DragEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewGroupOverlay;
import android.view.Window;
import android.view.animation.AccelerateDecelerateInterpolator;

import com.mitsubishielectric.ahu.hmi.common.appsdisabler.TBMAppsStatusHelper;
import com.mitsubishielectric.ahu.hmi.common.fragment.MeaaFragmentWrapper;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.common.utils.Utils;
import com.mitsubishielectric.ahu.launcher.R;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.Widget;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.WidgetSize;
import com.mitsubishielectric.ahu.launcher.presentation.navigation.Navigator;
import com.mitsubishielectric.ahu.launcher.presentation.view.activityviewwidget.FragmentActivityView;
import com.mitsubishielectric.ahu.launcher.presentation.view.addwidget.FragmentAddWidget;
import com.mitsubishielectric.ahu.launcher.presentation.view.common.customview.R1ImageView;
import com.mitsubishielectric.ahu.launcher.presentation.view.common.mvc.BaseObservableViewMvc;
import com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.WidgetShortcutsFragment;

import java.util.List;
import java.util.Locale;

/**
 * Created by Sergii Muzychuk (sergii.muzychuk@globallogic.com) on 06.09.19.
 */
final class WidgetViewMvcImpl extends BaseObservableViewMvc<WidgetViewMvc.Listener> implements WidgetViewMvc {

    private static final String TAG = WidgetViewMvcImpl.class.getSimpleName();

    private static final float ALPHA_VISIBLE = 1F;
    private static final float ALPHA_INVISIBLE = 0F;

    private static final int DROP_ANIMATION_DURATION = 400;

    private Widget mWidget;
    private Fragment mFragment;
    private MeaaFragmentWrapper mMeaaFragmentWrapper;

    private final int mWidgetContentViewId = View.generateViewId();
    private final int mFullscreenButtonViewId = View.generateViewId();
    private final int mEditButtonViewId = View.generateViewId();

    private View mEditIcon;
    private R1ImageView mFullscreenIcon;

    private boolean mIsCarInMotion;

    private boolean mIsEmptyWidget;
    private boolean mIsActivityView;

    private int mDragShadowHalfWidth;
    private int mDragShadowHalfHeight;

    private boolean mIsActive = true;
    private boolean mDragged = false;
    private int mTbmStatus;

    WidgetViewMvcImpl(Widget widget) {
        if (Utils.isDebug(getTag())) {
            String log = String.format(Locale.US, "CONSTRUCTOR WidgetViewMvcImpl(%s)", widget);
            GLog.d(getTag(), log);
        }

        mWidget = widget;
        mIsEmptyWidget = true;
        mIsCarInMotion = false;
        mTbmStatus = 0;
    }

    private String getTag() {
        if (mWidget == null) {
            return TAG;
        } else {
            return String.format(Locale.US, "%s(%d)", TAG, mWidget.getWidgetIndex());
        }
    }

    @Override
    public int getWidgetContentViewId() {
        return mWidgetContentViewId;
    }

    /**
     * Get widget size for selected widget view.
     * @return {@link WidgetSize}
     */
    @Override
    public WidgetSize getWidgetSize() {
        return mWidget.getWidgetSize();
    }

    /**
     * Assign new {@link WidgetSize} for widget view.
     * {@link WidgetShortcutsFragment} needs to update content due to new widget size.
     * @param widgetSize The new widget size.
     */
    @Override
    public void setWidgetSize(@NonNull WidgetSize widgetSize) {
        String log = String.format(Locale.US, "setWidgetSize (%s)", widgetSize);
        GLog.d(getTag(), log);
        mWidget.setWidgetSize(widgetSize);
        invalidateWidgetSize();
    }

    private void invalidateWidgetSize() {
        WidgetSize widgetSize = getWidgetSize();

        if (mMeaaFragmentWrapper != null) {
            List<Fragment> meaaChildFragments = mMeaaFragmentWrapper.getChildFragmentManager().getFragments();
            meaaChildFragments
                    .stream()
                    .filter(fragment -> fragment instanceof WidgetShortcutsFragment)
                    .forEach(fragment -> ((WidgetShortcutsFragment) fragment).updateWidgetSize(widgetSize));
        }

    }

    @Override
    public void populateView(@NonNull final View view) {
        if (Utils.isDebug(getTag())) {
            String log = String.format(Locale.US, "populateView(%s)", view);
            GLog.d(getTag(), log);
        }

        setRootView(view);

        // set root view settings
        // set unique identifiers for views to be able to add a fragment by id
        findViewById(R.id.widget_content).setId(mWidgetContentViewId);
        findViewById(R.id.widget_fullscreen_button).setId(mFullscreenButtonViewId);
        findViewById(R.id.widget_edit_button).setId(mEditButtonViewId);
        setFullScreenIcon();
        setEditIcon();

        getRootView().setOnLongClickListener(v -> {
            String log2 = String.format(Locale.US, "onLongClicked(%s)", v);
            GLog.d(getTag(), log2);

            if (mIsCarInMotion) {
                Navigator.getInstance().showDdcPopup(getContext());
            } else {
                mDragged = true;
                v.startDragAndDrop(null, new View.DragShadowBuilder(v), v, 0);
            }
            return true;
        });
        getRootView().setOnDragListener(createDragListener());
    }

    private void setFullScreenIcon() {
        if (Utils.isDebug(getTag())) {
            GLog.d(getTag(), "setFullScreenIcon()");
        }

        mFullscreenIcon = getRootView().findViewById(mFullscreenButtonViewId);
        if (mFullscreenIcon != null) {
            mFullscreenIcon.setOnClickListener(v -> {
                GLog.d(getTag(), "onFullScreenButtonClicked() "  + mIsActivityView);
                if (!mIsActivityView) {
                    if (mMeaaFragmentWrapper != null) {
                        mMeaaFragmentWrapper.requestFullscreen();
                    }
                } else {
                    ((FragmentActivityView) mFragment).requestFullScreen();
                }
            });
            updateTMBStatusUi(mTbmStatus);
        }
    }

    private void setEditIcon() {
        if (Utils.isDebug(getTag())) {
            GLog.d(getTag(), "setEditIcon()");
        }

        mEditIcon = getRootView().findViewById(mEditButtonViewId);
        if (mEditIcon != null) {
            mEditIcon.setOnClickListener(v -> {
                if (Utils.isDebug(getTag())) {
                    GLog.d(getTag(), "onEditButtonClicked()");
                }
                if (!mIsEmptyWidget && !mIsCarInMotion) {
                    for (Listener listener : getListeners()) {
                        listener.onEditButtonClick(mWidget);
                    }
                }
            });
        }
    }

    @Override
    public void setWidget(@NonNull final Widget newWidget) {
        if (Utils.isDebug(getTag())) {
            String log = String.format(Locale.US, "setWidget(%s)", newWidget);
            GLog.d(getTag(), log);
        }

        mWidget = newWidget;
    }

    public Widget getWidget() {
        if (Utils.isDebug(getTag())) {
            GLog.d(getTag(), "getWidget()");
        }

        return mWidget;
    }

    @Override
    public void setFragment(@NonNull final Context context,
                            @NonNull final Fragment fragment) {
        if (Utils.isDebug(getTag())) {
            String log = String.format(Locale.US, "setFragment(%s, %s)",
                    context, fragment);
            GLog.d(getTag(), log);
        }
        mFragment = fragment;
        mIsEmptyWidget = mFragment.getClass().getSimpleName()
                .equals(FragmentAddWidget.class.getSimpleName());

        mIsActivityView = mFragment.getClass().getSimpleName()
                .equals(FragmentActivityView.class.getSimpleName());

        if (mIsEmptyWidget) {
            mMeaaFragmentWrapper = null;
            FragmentAddWidget fragmentAddWidget = (FragmentAddWidget) fragment;
            fragmentAddWidget.setOnAddFragmentClickListener(() -> {
                GLog.d(getTag(), "onAddClicked()");
                if (mIsActive) {
                    for (Listener listener : getListeners()) {
                        listener.onEditButtonClick(mWidget);
                    }
                }
            });
        } else {
            if (mFragment instanceof MeaaFragmentWrapper) {
                mMeaaFragmentWrapper = (MeaaFragmentWrapper) mFragment;
            }

            if (mMeaaFragmentWrapper != null) {
                mMeaaFragmentWrapper.setLoadingFinishedCallback(() -> {
                    GLog.d(getTag(), "onLoadingFinished()");
                    updateCarInMotionUi(mIsCarInMotion);
                    updateTMBStatusUi(mTbmStatus);
                });
            }
        }

        updateTMBStatusUi(mTbmStatus);
        updateCarInMotionUi(mIsCarInMotion);
    }

    @Override
    public Fragment getFragment() {
        return mFragment;
    }

    @Override
    public void updateCarInMotionUi(final boolean isCarInMotion) {
        if (Utils.isDebug(getTag())) {
            String log = String.format(Locale.US, "updateCarInMotionUi(%b)", isCarInMotion);
            GLog.d(getTag(), log);
        }

        mIsCarInMotion = isCarInMotion;

        if (mEditIcon != null) {
            mEditIcon.setVisibility((isCarInMotion || mIsEmptyWidget) ? View.GONE : View.VISIBLE);
        }
        updateFullScreen();

        if (mIsCarInMotion && mDragged && mFragment != null && mFragment.getView() != null) {
            mFragment.getView().cancelDragAndDrop();
        }
    }

    public void updateTMBStatusUi(int tbmStatus) {
        if (Utils.isDebug(getTag())) {
            String log = String.format(Locale.US, "updateTMBStatusUi(%d)", tbmStatus);
            GLog.d(getTag(), log);
        }

        mTbmStatus = tbmStatus;
        updateFullScreen();
    }

    private boolean isWidgetDependFromTbm() {
        return PHONE_FAVORITES.getName().equals(getWidget().getType())
                || PHONE_RECENTS.getName().equals(getWidget().getType());
    }

    private void updateFullScreen() {
        if (mFullscreenIcon != null) {
            if (isFullScreenSupported()) {
                mFullscreenIcon.setVisibility(View.VISIBLE);
                if (isWidgetDependFromTbm()) {
                    boolean isActive = mTbmStatus == TBMAppsStatusHelper.APP_CODE_AVAILABLE;
                    mFullscreenIcon.setActivated(isActive);
                    mFullscreenIcon.setSoundEffectsEnabled(isActive);
                } else {
                    mFullscreenIcon.setActivated(true);
                }
            } else {
                mFullscreenIcon.setVisibility(View.GONE);
            }
        }
    }

    private boolean isFullScreenSupported() {
        return mIsActivityView || (mMeaaFragmentWrapper != null && mMeaaFragmentWrapper.isFullScreenSupported());
    }

    @Override
    public void setActiveState(boolean activeState) {
        mIsActive = activeState;
    }

    @Override
    public void setUserVisibleHint(final boolean isVisibleToUser) {
        if (Utils.isDebug(getTag())) {
            String log = String.format(Locale.US, "setUserVisibilityHint(%b)", isVisibleToUser);
            GLog.d(getTag(), log);
        }

        if (!isVisibleToUser && mDragged && getRootView() != null) {
            getRootView().cancelDragAndDrop();
        }
        if (mFragment != null) {
            mFragment.setUserVisibleHint(isVisibleToUser);
        }
    }

    private View.OnDragListener createDragListener() {
        return (dropView, event) -> {
            String log = String.format(Locale.US, "onDrag(%s, %s)", dropView, event);
            GLog.d(getTag(), log);

            Object myLocalState = event.getLocalState();
            if (myLocalState == null) {
                GLog.d(getTag(), "onDrag() is invoked from a different activity");
                return false;
            }

            if (mIsCarInMotion) {
                Navigator.getInstance().showDdcPopup(dropView.getContext());
            }
            View dragView = ((View) myLocalState);

            switch (event.getAction()) {
                case DragEvent.ACTION_DRAG_STARTED:
                    GLog.d(getTag(), "onDrag()..ACTION_DRAG_STARTED");

                    mDragShadowHalfWidth = dragView.getWidth() / 2;
                    mDragShadowHalfHeight = dragView.getHeight() / 2;

                    dragView.setAlpha(ALPHA_INVISIBLE);

                    for (Listener listener : getListeners()) {
                        listener.onDrag(dragView);
                    }
                    return true;
                case DragEvent.ACTION_DRAG_ENTERED:
                    GLog.d(getTag(), "onDrag()..ACTION_DRAG_ENTERED");

                    if (dragView != dropView) {
                        for (Listener listener : getListeners()) {
                            listener.onDragEnter(dragView, dropView);
                        }
                    }
                    return true;
                case DragEvent.ACTION_DROP:
                    GLog.d(getTag(), "onDrag()..ACTION_DROP");

                    mDragged = false;
                    dropView.setAlpha(ALPHA_VISIBLE);

                    Rect dropRect = new Rect();
                    dropView.getGlobalVisibleRect(dropRect);
                    Rect shadowRect = new Rect(
                            (int) event.getX() - mDragShadowHalfWidth + dropRect.left,
                            (int) event.getY() - mDragShadowHalfHeight + dropRect.top,
                            (int) event.getX() + mDragShadowHalfWidth + dropRect.left,
                            (int) event.getY() + mDragShadowHalfHeight + dropRect.top);

                    animateDropView(dragView, shadowRect, dropRect);
                    return true;
                case DragEvent.ACTION_DRAG_ENDED:
                    GLog.d(getTag(), "onDrag()..ACTION_DRAG_ENDED");

                    mDragged = false;
                    if (dragView.getAlpha() == ALPHA_INVISIBLE) {
                        dragView.setAlpha(ALPHA_VISIBLE);
                    }
                    return true;
                default:
                    break;
            }
            return true;
        };
    }

    private void animateDropView(View dragView, Rect shadowRect, Rect dropRect) {
        String log = String.format(Locale.US, "animateDropView(%s, %s, %s)",
                dragView, shadowRect, dropRect);
        GLog.d(getTag(), log);

        ViewGroup dragViewContent = dragView.findViewById(R.id.widget);

        ViewGroupOverlay viewGroupOverlay = getViewGroupOverlay();
        viewGroupOverlay.add(dragViewContent);

        dragViewContent.setTranslationX(shadowRect.left - dropRect.left);
        dragViewContent.setTranslationY(shadowRect.top - dropRect.top);
        dragViewContent
                .animate()
                .translationX(0)
                .translationY(0)
                .setDuration(DROP_ANIMATION_DURATION)
                .setInterpolator(new AccelerateDecelerateInterpolator())
                .setListener(new Animator.AnimatorListener() {
                    @Override
                    public void onAnimationStart(final Animator animation) {
                        GLog.d(getTag(), "onAnimationStart");
                    }

                    @Override
                    public void onAnimationEnd(final Animator animation) {
                        GLog.d(getTag(), "onAnimationEnd");

                        viewGroupOverlay.remove(dragViewContent);
                        ((ViewGroup) dragView).addView(dragViewContent);
                    }

                    @Override
                    public void onAnimationCancel(final Animator animation) {
                        GLog.d(getTag(), "onAnimationCancel");

                        viewGroupOverlay.remove(dragViewContent);
                        ((ViewGroup) dragView).addView(dragViewContent);
                    }

                    @Override
                    public void onAnimationRepeat(final Animator animation) {
                        GLog.d(getTag(), "onAnimationRepeat");
                    }
                });
    }

    private ViewGroupOverlay getViewGroupOverlay() {
        GLog.d(getTag(), "getViewGroupOverlay");

        Activity activity = (Activity) getContext();
        Window window = activity.getWindow();
        View windowView = window.getDecorView();
        return ((ViewGroup) windowView).getOverlay();
    }
}
