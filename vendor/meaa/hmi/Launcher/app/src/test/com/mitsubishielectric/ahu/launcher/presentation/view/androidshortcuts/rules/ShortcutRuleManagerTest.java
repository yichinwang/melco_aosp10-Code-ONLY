/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.presentation.view.androidshortcuts.rules;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.model.Shortcut;
import com.mitsubishielectric.ahu.launcher.presentation.view.androidshortcuts.AndroidShortcutCategory;
import com.mitsubishielectric.ahu.launcher.presentation.view.androidshortcuts.reader.AndroidShortcutsReader;
import com.mitsubishielectric.ahu.launcher.presentation.view.androidshortcuts.utils.AndroidShortcutCategoryMapper;
import com.mitsubishielectric.ahu.launcher.presentation.view.androidshortcuts.utils.AndroidShortcutCategoryMapperImpl;
import com.mitsubishielectric.ahu.launcher.presentation.view.androidshortcuts.utils.AndroidShortcutHelper;
import com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.common.ShortcutCommon;

import junit.framework.TestCase;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.robolectric.RobolectricTestRunner;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

import static com.mitsubishielectric.ahu.launcher.presentation.view.androidshortcuts.AndroidShortcutUtils.*;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.junit.Assert.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * Created by Taras Butkevych (taras.butkevych@globallogic.com) on 05.05.2021
 */

@PrepareForTest({GLog.class, AndroidShortcutsReader.class})
@RunWith(RobolectricTestRunner.class)
public class ShortcutRuleManagerTest extends TestCase {
    private ShortcutRuleManager mShortcutRuleManager;
    private ShortcutCommon mShortcutCommon;
    private final String mFakeWidgetId = "widget_id";

    @Before
    public void setUp() {
        mShortcutCommon = Mockito.mock(ShortcutCommon.class);
        AndroidShortcutsReader androidShortcutsReader = Mockito.mock(AndroidShortcutsReader.class);
        AndroidShortcutHelper androidShortcutHelper = Mockito.mock(AndroidShortcutHelper.class);
        AndroidShortcutCategoryMapper androidShortcutCategoryMapper =
                new AndroidShortcutCategoryMapperImpl(androidShortcutsReader,
                        androidShortcutHelper);
        mShortcutRuleManager = new ShortcutRuleManager(new AllowAllStrategy(),
                androidShortcutCategoryMapper, mShortcutCommon);
        setupShortcutCommon();
        setupAllTypesShortcut(androidShortcutsReader);
    }

    @Test
    public void ruleManager_success_AllowAllStrategy()
            throws ExecutionException, InterruptedException {
        mShortcutRuleManager.setAndroidShortcutAddStrategy(new AllowAllStrategy());
        List<AndroidShortcutCategory> categories = mShortcutRuleManager.getShortcutsForAdd(
                mFakeWidgetId).get();
        assertThat(categories, notNullValue());
        assertThat(categories.size(), is(3));
        for (AndroidShortcutCategory category : categories) {
            assertFalse(category.isDisabled());
        }
    }

    @Test
    public void ruleManager_success_AllowOneDisabledStrategy()
            throws ExecutionException, InterruptedException {
        mShortcutRuleManager.setAndroidShortcutAddStrategy(new AllowOnePerWidgetDisabled());
        List<AndroidShortcutCategory> categories = mShortcutRuleManager.getShortcutsForAdd(
                mFakeWidgetId).get();
        assertThat(categories, notNullValue());
        assertThat(categories.size(), is(3));
        for (AndroidShortcutCategory category : categories) {
            if (DYNAMIC_SHORTCUT_ID.equals(category.getId())) {
                assertTrue(category.isDisabled());
            } else {
                assertFalse(category.isDisabled());
            }
        }
    }

    @Test
    public void ruleManager_success_AllowOneStrategy()
            throws ExecutionException, InterruptedException {
        mShortcutRuleManager.setAndroidShortcutAddStrategy(new AllowOnePerWidget());
        List<AndroidShortcutCategory> categories = mShortcutRuleManager.getShortcutsForAdd(
                mFakeWidgetId).get();
        assertThat(categories, notNullValue());
        assertThat(categories.size(), is(2));
        for (AndroidShortcutCategory category : categories) {
            assertFalse(category.isDisabled());
        }
    }

    private void setupShortcutCommon() {
        when(mShortcutCommon.getShortcuts(any()))
                .thenReturn(CompletableFuture.supplyAsync(() ->
                        Collections.singletonList(new Shortcut(DYNAMIC_SHORTCUT_ID,
                                DYNAMIC_PACKAGE_NAME, 0))));
    }
}