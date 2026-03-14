package com.mitsubishielectric.ahu.app.climate;

import static org.powermock.api.mockito.PowerMockito.when;

import com.mitsubishielectric.ahu.app.climate.domain.model.ClimatePropertyPool;
import com.mitsubishielectric.ahu.app.climate.presentation.view.shortcut.ComfortShortcutListItem;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.ArrayList;

@RunWith(PowerMockRunner.class)
public class ShortcutCacheManagerTest {

    /**
     * Instance of ShortcutCacheManager.
     */
    @InjectMocks
    ShortcutCacheManager mShortcutCacheManager;

    /**
     * Instance of ComfortShortcutListItem.
     */
    @Mock
    ComfortShortcutListItem comfortShortcutListItem;

    /**
     * Array of ComfortShortcutListItem.
     */
    @Mock
    ArrayList<ComfortShortcutListItem> mComfortShortcutListItems;

    /**
     * Instance of ClimatePropertyPool.
     */
    @Mock
    ClimatePropertyPool mClimatePropertyPool;

    /**
     * @brief setUp method to initialize all objects.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.whenNew(ClimatePropertyPool.class).withNoArguments().thenReturn(mClimatePropertyPool);

        mComfortShortcutListItems = new ArrayList<>();
        when(mClimatePropertyPool.getComfortShortcutListItems()).thenReturn(mComfortShortcutListItems);

        mComfortShortcutListItems.add(comfortShortcutListItem);

    }

    /**
     * @brief test case to run getInstance method.
     */
    @Test
    public void test_getInstance() {
        mShortcutCacheManager = new ShortcutCacheManager();
        Assert.assertNotNull(mShortcutCacheManager);
    }

    /**
     * @brief test case to run saveShortcutList method.
     */
    @Test
    public void test_saveShortcutList() {
        mShortcutCacheManager.saveShortcutList(mComfortShortcutListItems);
    }

    /**
     * @brief test case to run getComfortShortcutList method.
     */
    @Test
    public void test_getComfortShortcutList() {
        mShortcutCacheManager.getComfortShortcutList();
    }

    /**
     * @brief test case to run saveShortcutItem method.
     */
    @Test
    public void test_saveShortcutItem() {
        mShortcutCacheManager.saveShortcutItem(comfortShortcutListItem);
    }

    /**
     * @brief test case to run deleteSavedShortcut method.
     */
    @Test
    public void test_deleteSavedShortcut() {
        when(comfortShortcutListItem.getComfortShortcutId()).thenReturn(
                ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.PASSENGER_VENTED_SEAT);
        mShortcutCacheManager.deleteSavedShortcut(
                ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.PASSENGER_VENTED_SEAT);
    }

}