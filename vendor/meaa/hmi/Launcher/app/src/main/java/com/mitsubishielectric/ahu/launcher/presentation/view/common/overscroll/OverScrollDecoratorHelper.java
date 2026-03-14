/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.presentation.view.common.overscroll;

import androidx.viewpager.widget.ViewPager;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com) on 22.05.20
 */
public class OverScrollDecoratorHelper {

    public static void setUpOverScroll(ViewPager viewPager) {
        new BounceOverScrollDecorator(new BounceOverScrollDecoratorAdapter(viewPager));
    }
}
