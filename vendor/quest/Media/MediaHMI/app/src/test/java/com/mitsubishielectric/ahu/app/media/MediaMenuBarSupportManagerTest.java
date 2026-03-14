package com.mitsubishielectric.ahu.app.media;

import android.content.Context;
import android.view.Menu;

import com.mitsubishielectric.ahu.hmi.support.systemui.MenuBarSupport;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * @brief Test for MediaMenuBarSupportManager class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, MenuBarSupport.class})
public class MediaMenuBarSupportManagerTest {

    /**
     * Variable to store object of MediaKeySenseManager
     */
    MediaMenuBarSupportManager mMediaMenuBarSupportManager;

    /**
     * Instance of MenuBarSupport.
     */
    @Mock
    private MenuBarSupport mMenuBarSupport;

    /**
     * Variable to store mock object of Context
     */
    @Mock
    Context mContext;
    private LogUtility logUtility;

    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        logUtility = mock(LogUtility.class);
        when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(logUtility);
        PowerMockito.mockStatic(MenuBarSupport.class);
        MockitoAnnotations.initMocks(this);
        mMediaMenuBarSupportManager = MediaMenuBarSupportManager.getInstance(mContext);
    }


    /**
     * Method to test setCaretIconState.
     **/
    @Test
    public void test_setCaretIconState() throws Exception {
        Whitebox.setInternalState(mMediaMenuBarSupportManager, "mMenuBarSupport", mMenuBarSupport);
        mMediaMenuBarSupportManager.setCaretIconState(1);
    }
}