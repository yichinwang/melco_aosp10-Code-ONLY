/**
 * @file       SharedPreferenceManagerTest.java
 * @brief      This file contains test implementation of SharedPreferenceManager class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Binet B
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.shortcut;

import android.content.Context;
import android.content.SharedPreferences;

import com.mitsubishielectric.ahu.app.vehicle.presentation.view.shortcut.ShortcutControlListItem;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.lang.reflect.Field;
import java.util.HashMap;

import static org.mockito.ArgumentMatchers.anyString;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * @brief Test for SharedPreferenceManager class.
 */
public class SharedPreferenceManagerTest {

    /**
     * variable to store mock object of SharedPreferences.
     */
    @Mock
    SharedPreferences mSharedPreferences;

    /**
     * variable to store mock object of Context.
     */
    @Mock
    Context mContext;

    /**
     * variable to store mock object of SharedPreferenceManager.
     */
    @InjectMocks
    SharedPreferenceManager mSharedPreferenceManager;

    /**
     * variable to store mock object of ShortcutControlListItem.
     */
    @Mock
    ShortcutControlListItem shortcutControlListItem;

    /**
     * @brief Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        SharedPreferences.Editor editor= Mockito.mock(SharedPreferences.Editor.class);
        when(mSharedPreferences.edit()).thenReturn(editor);
        when(editor.remove(anyString())).thenReturn(editor);
        setPrivateField("mSharedPreferences", mSharedPreferences);
    }

    /**
     * @brief Private Method used to initialize the data members in SharedPreferenceManager class
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     */
    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mSharedPreferenceManager.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mSharedPreferenceManager, value);
    }

    /**
     * @brief Method to test saveMap() method.
     */
    @Test
    public void test_saveMap() throws Exception {

        mSharedPreferenceManager.saveMap(new HashMap<String, ShortcutControlListItem>() {{
            put("String", new ShortcutControlListItem(0, 0, "drawableId",
                    "title", true, 0));
        }});
    }

    /**
     * @brief Method to test deleteSavedShortcut() method.
     */
    @Test
    public void test_deleteSavedShortcut() throws Exception {
        mSharedPreferenceManager.deleteSavedShortcut(0);
    }

    /**
     * @brief Method to test updateMap() method.
     */
    @Test
    public void test_updateMap() throws Exception {
        mSharedPreferenceManager.updateMap(shortcutControlListItem);
    }

    /**
     * @brief Method to test containsWidgetId() method.
     */
    @Test
    public void test_containsWidgetId() throws Exception {
        boolean result = mSharedPreferenceManager.containsWidgetId("widgetId");
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Method to test getSavedMap() method.
     */
    @Test
    public void test_getSavedMap() throws Exception {
        mSharedPreferenceManager.getSavedMap();
    }

    /**
     * @brief Method to test getSavedShortcutItemList method.
     */
    @Test
    public void test_getSavedShortcutItemList() throws Exception {
        mSharedPreferenceManager.getSavedShortcutItemList(1);
    }
}