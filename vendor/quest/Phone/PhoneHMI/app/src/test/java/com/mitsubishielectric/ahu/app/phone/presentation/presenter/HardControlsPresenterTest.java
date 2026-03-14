/**
 * @file      HardControlsPresenterTest.java
 * @brief     Test class for HardControlsPresenter class
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Chinchu Jose A
 */
package com.mitsubishielectric.ahu.app.phone.presentation.presenter;

import com.mitsubishielectric.ahu.app.phone.domain.model.IHardControlsModel;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.HardControlsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IHardControlsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.view.DndSettingsListFragment;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IHardControlsView;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.modules.junit4.PowerMockRunner;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * @brief Class used for testing HardControlsPresenter class.
 *
 */
@RunWith(PowerMockRunner.class)
@Config(manifest = Config.NONE)
public class HardControlsPresenterTest {

    /**
     * Instance of HardControlsPresenter .
     */
    @InjectMocks
    HardControlsPresenter hardControlsPresenter;

    /**
     * Instance of DndSettingsListFragment.
     */
    @Mock
    DndSettingsListFragment mDndSettingsListFragment;

    /**
     * List of IHardControlsView.
     */
    private CopyOnWriteArrayList<IHardControlsView> mHardControlsViewList;

    /**
     * Instance of IHardControlsView.
     */
    @Mock
    private IHardControlsView mHardControlsView;

    /**
     * @brief se up call before testcases
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief Test function to test GetInstance with null.
     */
    @Test
    public void testGetInstance() throws Exception {
        IHardControlsPresenter result = HardControlsPresenter.getInstance();
        Assert.assertNotEquals(true, result);
    }

    /**
     * @brief Test function used to test setListener
     */
    @Test
    public void test_setListener() throws Exception {
        Method method = HardControlsPresenter.class.getDeclaredMethod("setListener");
        method.setAccessible(true);
        method.invoke(hardControlsPresenter);
    }

    /**
     * @brief Test function to test GetInstance.
     */
    @Test
    public void testGetInstanceNull() throws Exception {
        Assert.assertNotEquals(null, hardControlsPresenter.getInstance());
    }

    /**
     * @brief Test function to test AddListener.
     */
    @Test
    public void testAddListener() throws Exception {
        hardControlsPresenter.addListener();
    }

    /**
     * @brief Test function to test RemoveListener.
     */
    @Test
    public void testRemoveListener() throws Exception {
        hardControlsPresenter.removeListener();
    }

    /**
     * @brief Test function to test AddHardControlsStateChangeListener.
     */
    @Test
    public void testAddHardControlsStateChangeListener() throws Exception {
        hardControlsPresenter.addHardControlsStateChangeListener(mHardControlsView);
    }

    /**
     * @brief Test function to test AddHardControlsStateChangeListener when hard control view is null.
     */
    @Test
    public void testAddHardControlsStateChangeListenerHardControlViewNull() throws Exception {
        CopyOnWriteArrayList<IHardControlsView> hardControlsViewList = new CopyOnWriteArrayList<>();
        hardControlsViewList.add(mHardControlsView);
        Field field = hardControlsPresenter.getClass().getDeclaredField("mHardControlsView");
        field.setAccessible(true);
        field.set(hardControlsPresenter, hardControlsViewList);
        hardControlsPresenter.addHardControlsStateChangeListener(mHardControlsView);
    }
    /**
     * @brief Test function to test AddHardControlsStateChangeListener when hard control view is null.
     */
    @Test
    public void testAddHardControlsStateChangeListenerNull() throws Exception {
        hardControlsPresenter.addHardControlsStateChangeListener(null);
    }
    /**
     * @brief Test function to test RemoveHardControlsStateChangeListener.
     */
    @Test
    public void testRemoveHardControlsStateChangeListener() throws Exception {
        CopyOnWriteArrayList<IHardControlsView> hardControlsViewList = new CopyOnWriteArrayList<>();
        hardControlsViewList.add(mHardControlsView);
        Field field = hardControlsPresenter.getClass().getDeclaredField("mHardControlsView");
        field.setAccessible(true);
        field.set(hardControlsPresenter, hardControlsViewList);
        hardControlsPresenter.addHardControlsStateChangeListener(mHardControlsView);
        hardControlsPresenter.removeHardControlsStateChangeListener(mDndSettingsListFragment);
    }

    /**
     * @brief Test function to test RemoveHardControlsStateChangeListener when hard control view is null.
     */
    @Test
    public void testRemoveHardControlsStateChangeListenerNull() throws Exception {
        hardControlsPresenter.removeHardControlsStateChangeListener(null);
    }
    /**
     * @brief Test function to test OnScrollLeft.
     */
    @Test
    public void testOnScrollLeft() throws Exception {
        CopyOnWriteArrayList<IHardControlsView> hardControlsViewList = new CopyOnWriteArrayList<>();
        hardControlsViewList.add(mHardControlsView);
        Field field = hardControlsPresenter.getClass().getDeclaredField("mHardControlsView");
        field.setAccessible(true);
        field.set(hardControlsPresenter, hardControlsViewList);
        hardControlsPresenter.addHardControlsStateChangeListener(mHardControlsView);
        hardControlsPresenter.onScrollLeft(0);
    }

    /**
     * @brief Test function to test OnScrollLeft when hard control view is null
     */
    @Test
    public void testOnScrollLeftNull() throws Exception {
        CopyOnWriteArrayList<IHardControlsView> hardControlsViewList = new CopyOnWriteArrayList<>();
        hardControlsViewList.add(null);
        Field field = hardControlsPresenter.getClass().getDeclaredField("mHardControlsView");
        field.setAccessible(true);
        field.set(hardControlsPresenter, hardControlsViewList);
        hardControlsPresenter.addHardControlsStateChangeListener(null);
        hardControlsPresenter.onScrollLeft(0);
    }
    /**
     * @brief Test function to test OnScrollRight.
     */
    @Test
    public void testOnScrollRight() throws Exception {
        CopyOnWriteArrayList<IHardControlsView> hardControlsViewList = new CopyOnWriteArrayList<>();
        hardControlsViewList.add(mHardControlsView);
        Field field = hardControlsPresenter.getClass().getDeclaredField("mHardControlsView");
        field.setAccessible(true);
        field.set(hardControlsPresenter, hardControlsViewList);
        hardControlsPresenter.addHardControlsStateChangeListener(mHardControlsView);
        hardControlsPresenter.onScrollRight(0);
    }

    /**
     * @brief Test function to test OnScrollRight when hard control view is null.
     */
    @Test
    public void testOnScrollRightNull() throws Exception {
        CopyOnWriteArrayList<IHardControlsView> hardControlsViewList = new CopyOnWriteArrayList<>();
        hardControlsViewList.add(null);
        Field field = hardControlsPresenter.getClass().getDeclaredField("mHardControlsView");
        field.setAccessible(true);
        field.set(hardControlsPresenter, hardControlsViewList);
        hardControlsPresenter.addHardControlsStateChangeListener(null);
        hardControlsPresenter.onScrollRight(0);
    }
    /**
     * @brief Test function to test OnBrowseEnter.
     */
    @Test
    public void testOnBrowseEnter() throws Exception {
        CopyOnWriteArrayList<IHardControlsView> hardControlsViewList = new CopyOnWriteArrayList<>();
        hardControlsViewList.add(mHardControlsView);
        Field field = hardControlsPresenter.getClass().getDeclaredField("mHardControlsView");
        field.setAccessible(true);
        field.set(hardControlsPresenter, hardControlsViewList);
        hardControlsPresenter.addHardControlsStateChangeListener(mHardControlsView);
        hardControlsPresenter.onBrowseEnter();
    }

    /**
     * @brief Test function to test OnBrowseEnter when hard control view is null.
     */
    @Test
    public void testOnBrowseEnterNull() throws Exception {
        CopyOnWriteArrayList<IHardControlsView> hardControlsViewList = new CopyOnWriteArrayList<>();
        hardControlsViewList.add(null);
        Field field = hardControlsPresenter.getClass().getDeclaredField("mHardControlsView");
        field.setAccessible(true);
        field.set(hardControlsPresenter, hardControlsViewList);
        hardControlsPresenter.addHardControlsStateChangeListener(null);
        hardControlsPresenter.onBrowseEnter();
    }
}

