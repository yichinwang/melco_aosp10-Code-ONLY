/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.navigationbar.view.animation;

import android.view.View;

/**
 * Interface to start animation NavBarItem
 * <p>
 * Created by Andrii Dyptan (andrii.dyptan@globallogic.com)
 */
public interface NavBarItemTitleAnimation {
    /**
     * Use to start the animation, hide the title and shift the icon along the Y-axis to the
     * height {@link View#getBaseline()} titleView in the NavBar
     *
     */
    void startTitleHidingAnimation();

    /**
     * Use to start the animation, hide the title and shift the icon along the Y-axis to the
     * height {@link View#getBaseline()} titleView in the NavBar
     *
     */
    void startTitleShowingAnimation();

    void setup(boolean isSelected, int parentViewHeight);

    /**
     * Use for apply startTitleHiding animation
     * @param isTitleAnimationEnable true is applied with animation, false without
     *                               for example during drag
     */
    void setTitleAnimationEnable(boolean isTitleAnimationEnable);
}
