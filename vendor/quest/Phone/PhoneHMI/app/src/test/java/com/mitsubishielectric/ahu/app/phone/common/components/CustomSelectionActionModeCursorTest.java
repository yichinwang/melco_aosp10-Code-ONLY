/**
 * @file      CustomSelectionActionModeCursorTest.java
 * @brief     Test class for CustomSelectionActionModeCursor class
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sandhya V K
 */

package com.mitsubishielectric.ahu.app.phone.common.components;

import android.view.ActionMode;
import android.view.Menu;
import android.view.MenuItem;

import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.junit.Rule;

/*
 *@brief   This class is for JUNIT test cases of  CustomSelectionActionModeCursor.
 */
@Config(manifest = Config.NONE)
@PrepareForTest({LogUtility.class,  PhoneUtilities.class, CustomSelectionActionModeCursor.class})
@RunWith(RobolectricTestRunner.class)
public class CustomSelectionActionModeCursorTest {
    @Rule
    public  PowerMockRule rule = new PowerMockRule();
    /**
     * Instance of CustomSelectionActionModeCursor
     */
    @InjectMocks
    private CustomSelectionActionModeCursor mCustomSelectionActionModeCursor;

    /**
     * Instance of ActionMode
     */
    @Mock
    private ActionMode mMode;

    /**
     * Instance of Menu
     */
    @Mock
    private Menu mMenu;

    /**
     * Instance of MenuItem
     */
    @Mock
    private MenuItem mItem;

    /**
     * @brief method used to set all object
     */
    @Before
    public void setUp() throws Exception {
        mCustomSelectionActionModeCursor = new CustomSelectionActionModeCursor();
    }

    /**
     * @brief Test function used to test OnCreateActionMode
     */
    @Test
    public void testOnCreateActionMode () throws Exception {
        mCustomSelectionActionModeCursor.onCreateActionMode(mMode,mMenu);
    }

    /**
     * @brief Test function used to test OnPrepareActionMode
     */
    @Test
    public void testOnPrepareActionMode() throws Exception {
        mCustomSelectionActionModeCursor.onPrepareActionMode(mMode, mMenu);
    }

    /**
     * @brief Test function used to test OnActionItemClicked
     */
    @Test
    public void testOnActionItemClicked() throws Exception {
        mCustomSelectionActionModeCursor.onActionItemClicked(mMode, mItem);
    }

    /**
     * @brief Test function used to test OnDestroyActionMode
     */
    @Test
    public void testOnDestroyActionMode() throws Exception {
        mCustomSelectionActionModeCursor.onDestroyActionMode(mMode);
    }
}