/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.presentation.view.androidshortcuts;

import android.content.pm.ShortcutInfo;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.presentation.view.androidshortcuts.reader.AndroidShortcutsReader;
import com.mitsubishielectric.ahu.launcher.presentation.view.androidshortcuts.utils.AndroidShortcutCategoryMapper;
import com.mitsubishielectric.ahu.launcher.presentation.view.androidshortcuts.utils.AndroidShortcutCategoryMapperImpl;
import com.mitsubishielectric.ahu.launcher.presentation.view.androidshortcuts.utils.AndroidShortcutHelper;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.robolectric.RobolectricTestRunner;

import java.util.List;

import static com.mitsubishielectric.ahu.launcher.presentation.view.androidshortcuts.AndroidShortcutUtils.*;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThat;

/**
 * Created by Taras Butkevych (taras.butkevych@globallogic.com) on 05.05.2021
 */

@PrepareForTest({GLog.class, AndroidShortcutsReader.class})
@RunWith(RobolectricTestRunner.class)
public class AndroidShortcutMapperTest {
    public static final int SHORTCUTS_AMOUNT = 3;
    private AndroidShortcutsReader mAndroidShortcutsReader;
    private AndroidShortcutCategoryMapper mAndroidShortcutCategoryMapper;

    @Before
    public void setup() {
        mAndroidShortcutsReader = Mockito.mock(AndroidShortcutsReader.class);
        AndroidShortcutHelper androidShortcutHelper = Mockito.mock(AndroidShortcutHelper.class);
        mAndroidShortcutCategoryMapper = new AndroidShortcutCategoryMapperImpl(
                mAndroidShortcutsReader, androidShortcutHelper);
        setupAllTypesShortcut(mAndroidShortcutsReader);
    }

    @Test
    public void shortcutReader_success_returnDynamicShortcut() {
        List<ShortcutInfo> shortcutInfo = mAndroidShortcutsReader.getDynamicShortcuts(null);
        assertFalse(shortcutInfo.isEmpty());
        for (ShortcutInfo info : shortcutInfo) {
            assertThat(info.getId(), is(DYNAMIC_SHORTCUT_ID));
            assertThat(info.getShortLabel(), is(DYNAMIC_SHORTCUT_LABEL));
            assertThat(info.getPackage(), is(DYNAMIC_PACKAGE_NAME));
        }
    }

    @Test
    public void shortcutReader_success_returnStaticShortcut() {
        List<ShortcutInfo> shortcutInfo = mAndroidShortcutsReader.getStaticShortcuts(null);
        assertFalse(shortcutInfo.isEmpty());
        for (ShortcutInfo info : shortcutInfo) {
            assertThat(info.getId(), is(STATIC_SHORTCUT_ID));
            assertThat(info.getShortLabel(), is(STATIC_SHORTCUT_LABEL));
            assertThat(info.getPackage(), is(STATIC_PACKAGE_NAME));
        }
    }

    @Test
    public void shortcutReader_success_returnPinnedShortcut() {
        List<ShortcutInfo> shortcutInfo = mAndroidShortcutsReader.getPinnedShortcuts(null);
        assertFalse(shortcutInfo.isEmpty());
        for (ShortcutInfo info : shortcutInfo) {
            assertThat(info.getId(), is(PINNED_SHORTCUT_ID));
            assertThat(info.getShortLabel(), is(PINNED_SHORTCUT_LABEL));
            assertThat(info.getPackage(), is(PINNED_PACKAGE_NAME));
        }
    }

    @Test
    public void shortcutReader_success_returnAllShortcut() {
        List<ShortcutInfo> shortcutInfo = mAndroidShortcutsReader.getAllShortcuts(null);
        assertFalse(shortcutInfo.isEmpty());
        assertThat(shortcutInfo.size(), is(SHORTCUTS_AMOUNT));
    }

    @Test
    public void shortcutMapper_success_mapAllCategories() {
        List<AndroidShortcutCategory> categories = mAndroidShortcutCategoryMapper.
                loadAndMapShortcutsCategory();
        assertThat(categories, notNullValue());
        assertFalse(categories.isEmpty());
        assertThat(categories.size(), is(SHORTCUTS_AMOUNT));
        for (AndroidShortcutCategory category : categories) {
            assertThat(category.getId(), notNullValue());
            assertThat(category.getComponentName(), notNullValue());
            assertThat(category.getLabel(), notNullValue());
        }
    }
}
