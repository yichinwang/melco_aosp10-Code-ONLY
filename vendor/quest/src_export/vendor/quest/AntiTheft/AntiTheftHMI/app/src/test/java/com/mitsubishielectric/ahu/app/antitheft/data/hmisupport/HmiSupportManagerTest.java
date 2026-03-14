/**
 * @file        HmiSupportManagerTest.java
 * @brief       Test case for HmiSupportManager.class
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Soorya s s
 */
package com.mitsubishielectric.ahu.app.antitheft.data.hmisupport;


import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

import android.content.Context;

import com.mitsubishielectric.ahu.hmi.support.systemui.MenuBarSupport;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;

@RunWith(PowerMockRunner.class)
@PrepareForTest({HmiSupportManager.class, MenuBarSupport.class})
/**
 * @brief Test class for HmiSupportManager.class
 */
public class HmiSupportManagerTest {

    /**
     * Instance of mock object of mHmiSupportManager
     */
    @Mock
    HmiSupportManager mHmiSupportManager;

    /**
     * Instance of mock object of mContext
     */
    @Mock
    Context mContext;

    /**
     * Method to be called before a test case
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief Method to test getInstance
     */
    @Test
    public void test_getInstance() {
        mHmiSupportManager = HmiSupportManager.getInstance();
        Assert.assertNotNull(mHmiSupportManager);
    }

    /**
     * @brief Method to test disableMenuBarItems
     */
    @Test
    public void test_disableMenuBarItems() {
        mHmiSupportManager = HmiSupportManager.getInstance();
        try {

            Field field = mHmiSupportManager.getClass().getDeclaredField("mContext");
            field.setAccessible(true);
            field.set(mHmiSupportManager, mContext);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        mHmiSupportManager.disableMenuBarItems();
    }

    /**
     * @brief Method to test disableMenuBarItemsWithExceptionOf
     */
    @Test
    public void test_disableMenuBarItemsWithExceptionOf() {
        mHmiSupportManager = HmiSupportManager.getInstance();
        try {

            Field field = mHmiSupportManager.getClass().getDeclaredField("mContext");
            field.setAccessible(true);
            field.set(mHmiSupportManager, mContext);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        mHmiSupportManager.disableMenuBarItemsWithExceptionOf("itemToBeExcluded");
    }

    /**
     * @brief Method to test setContext
     */
    @Test
    public void test_setContext() {
        mHmiSupportManager = HmiSupportManager.getInstance();
        mHmiSupportManager.setContext(mContext);

    }

    /**
     * @brief Method to test enableMenuBarItems
     */
    @Test
    public void test_enableMenuBarItems() {
        mHmiSupportManager = HmiSupportManager.getInstance();
        try {

            Field field = mHmiSupportManager.getClass().getDeclaredField("mContext");
            field.setAccessible(true);
            field.set(mHmiSupportManager, mContext);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        mHmiSupportManager.enableMenuBarItems();
    }
}