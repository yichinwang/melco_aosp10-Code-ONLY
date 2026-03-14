/**
 * @file      DriverDistractionPresenterTest.java
 * @brief     Test class for DriverDistractionPresenter class
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Chinchu Jose A
 */
package com.mitsubishielectric.ahu.app.phone.presentation.presenter;

import com.mitsubishielectric.ahu.app.phone.domain.model.DriverDistractionModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.IDriverDistractionModel;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DriverDistractionPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDriverDistractionPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IDriverDistractionView;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.concurrent.CopyOnWriteArrayList;

import static org.mockito.Mockito.*;
/**
 * @brief Class used for testing DriverDistractionPresenter class.
 *
 */
@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE)
public class DriverDistractionPresenterTest {

    /**
     * Instance of IDriverDistractionModel .
     */
    @Mock
    private DriverDistractionModel mDriverDistractionModel;

    /**
     * Instance of DriverDistractionPresenter .
     */
    @InjectMocks
    DriverDistractionPresenter mDriverDistractionPresenter;

    /**
     * Instance of IPhoneBookView class.
     */
    @Mock
    private IDriverDistractionView mDriverDistractionView;

    /**
     * @brief se up call before testcases
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @breif Test method getInstance.
     */
    @Test
    public void testGetInstance() throws Exception {
        mDriverDistractionPresenter.getInstance();
    }

    /**
     * @brief Test function to test GetInstance when null.
     */
    @Test
    public void testGetInstanceNull() throws Exception {
        IDriverDistractionPresenter result = DriverDistractionPresenter.getInstance();
        Assert.assertNotEquals(true, result);
    }

    /**
     * @brief Test function used to test setListener
     */
    @Test
    public void test_setListener() throws Exception {
        Method method = DriverDistractionPresenter.class.getDeclaredMethod("setListener");
        method.setAccessible(true);
        method.invoke(mDriverDistractionPresenter);
    }

    /**
     * @brief Test function to test onDdStateChanged.
     */
    @Test
    public void testOnDdStateChanged() throws Exception {
        CopyOnWriteArrayList<IDriverDistractionView> driverDistractionViewList = new CopyOnWriteArrayList<>();
        driverDistractionViewList.add(mDriverDistractionView);
        Field field = mDriverDistractionPresenter.getClass().getDeclaredField("mDriverDistractionView");
        field.setAccessible(true);
        field.set(mDriverDistractionPresenter, driverDistractionViewList);
        mDriverDistractionPresenter.addDdStateChangeListener(mDriverDistractionView);
        mDriverDistractionPresenter.onDdStateChanged(0, 0);
    }

    /**
     * @brief Test function to test onDdStateChanged with driver distract view as null.
     */
    @Test
    public void testOnDdStateChangedNull() throws Exception {
        CopyOnWriteArrayList<IDriverDistractionView> driverDistractionViewList = new CopyOnWriteArrayList<>();
        driverDistractionViewList.add(null);
        Field field = mDriverDistractionPresenter.getClass().getDeclaredField("mDriverDistractionView");
        field.setAccessible(true);
        field.set(mDriverDistractionPresenter, driverDistractionViewList);
        mDriverDistractionPresenter.addDdStateChangeListener(null);
        mDriverDistractionPresenter.onDdStateChanged(0, 0);
    }

    /**
     * @brief Test function to test AddDdStateChangeListener with driver distraction view as null.
     */
    @Test
    public void testAddDdStateChangeListener() throws Exception {
        mDriverDistractionPresenter.addDdStateChangeListener(null);
    }

    /**
     * @brief Test function to test RemoveDdStateChangeListener.
     */
    @Test
    public void testRemoveDdStateChangeListener() throws Exception {
        mDriverDistractionPresenter.removeDdStateChangeListener(mDriverDistractionView);
    }

    /**
     * @brief Test function to test RemoveDdStateChangeListener with driver distraction view as null.
     */
    @Test
    public void testRemoveDdStateChangeListenerNull() throws Exception {
        mDriverDistractionPresenter.removeDdStateChangeListener(null);
    }

    /**
     * @brief Test function to test AddListener.
     */
    @Test
    public void testAddListener() throws Exception {
        mDriverDistractionPresenter.addListener();
    }

    /**
     * @brief Test function to test RemoveListener.
     */
    @Test
    public void testRemoveListener() throws Exception {
        mDriverDistractionPresenter.removeListener();
    }

    /**
     * @brief Test function to test GetDdState.
     */
    @Test
    public void testGetDdState() throws Exception {
        when(mDriverDistractionModel.getDdState()).thenReturn(0);

        int result = mDriverDistractionPresenter.getDdState();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test function to test PlayRejectionTone.
     */
    @Test
    public void testPlayRejectionTone() throws Exception {
        mDriverDistractionPresenter.playRejectionTone();
    }

    /**
     * @brief Test function to test PlayRejectionTone with driver distraction presenter as null.
     */
    @Test
    public void testPlayRejectionToneNull() throws Exception {
        Field field = mDriverDistractionPresenter.getClass().getDeclaredField("mDriverDistractionModel");
        field.setAccessible(true);
        field.set(mDriverDistractionPresenter, null);
        mDriverDistractionPresenter.playRejectionTone();
    }

    /**
     * @brief Test Method invoked to test setDdPopupDisplayStatus.
     */
    @Test
    public void testSetDdPopupDisplayStatus()  throws Exception {
        mDriverDistractionPresenter.setDdPopupDisplayStatus(true);
    }

    /**
     * @brief Test Method invoked getDdPopupDisplayStatus.
     */
    @Test
    public void testGetDdPopupDisplayStatus() throws Exception {
        boolean result = mDriverDistractionPresenter.getDdPopupDisplayStatus();
        Assert.assertNotEquals(true, result);
    }
}
