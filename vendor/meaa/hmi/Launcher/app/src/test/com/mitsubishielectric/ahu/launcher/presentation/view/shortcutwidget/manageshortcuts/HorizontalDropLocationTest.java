/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.manageshortcuts;


import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.robolectric.RobolectricTestRunner;

import static com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.manageshortcuts.HorizontalDropLocation.CENTER;
import static com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.manageshortcuts.HorizontalDropLocation.LEFT;
import static com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.manageshortcuts.HorizontalDropLocation.OUTSIDE;
import static com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.manageshortcuts.HorizontalDropLocation.RIGHT;
import static org.junit.Assert.assertEquals;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com) on 10.07.20
 */
@PrepareForTest({GLog.class})
@RunWith(RobolectricTestRunner.class)
public class HorizontalDropLocationTest {

    private static final double LEFT_CENTER_BORDER = 0.33F;
    private static final double RIGHT_CENTER_BORDER = 0.67F;
    private static final double MAXIMUM_X = 1F;
    private static final double ERROR = 0.001F;

    @Test
    public void dropLeft() {
        HorizontalDropLocation dropLocation = HorizontalDropLocation.create(LEFT_CENTER_BORDER - ERROR, MAXIMUM_X);
        assertEquals(dropLocation, LEFT);
    }

    @Test
    public void dropCenter() {
        HorizontalDropLocation dropLocation1 = HorizontalDropLocation.create(LEFT_CENTER_BORDER + ERROR, MAXIMUM_X);
        HorizontalDropLocation dropLocation2 = HorizontalDropLocation.create(RIGHT_CENTER_BORDER - ERROR, MAXIMUM_X);
        assertEquals(dropLocation1, CENTER);
        assertEquals(dropLocation2, CENTER);
    }

    @Test
    public void dropRight() {
        HorizontalDropLocation dropLocation = HorizontalDropLocation.create(RIGHT_CENTER_BORDER + ERROR, MAXIMUM_X);
        assertEquals(dropLocation, RIGHT);
    }

    @Test
    public void dropOutside() {
        HorizontalDropLocation dropLocation1 = HorizontalDropLocation.create(-ERROR, MAXIMUM_X);
        HorizontalDropLocation dropLocation2 = HorizontalDropLocation.create(MAXIMUM_X + ERROR, MAXIMUM_X);
        assertEquals(dropLocation1, OUTSIDE);
        assertEquals(dropLocation2, OUTSIDE);
    }
}