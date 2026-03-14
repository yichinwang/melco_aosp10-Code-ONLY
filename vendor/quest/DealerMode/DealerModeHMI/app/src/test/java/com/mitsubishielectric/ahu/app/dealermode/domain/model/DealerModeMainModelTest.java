/**
 * @file DealerModeMainModelTest.java
 * @brief This file contains test implementation of DealerModeMainModel class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Devaraju B S
 */

package com.mitsubishielectric.ahu.app.dealermode.domain.model;

import android.content.Context;

import com.mitsubishielectric.ahu.app.dealermode.common.components.DealerModeProperty;
import com.mitsubishielectric.ahu.app.dealermode.common.constants.DealerModeHmiConstants;
import com.mitsubishielectric.ahu.app.dealermode.data.DealerModeDataSource;
import com.mitsubishielectric.ahu.app.dealermode.data.navinfo.NavInfoManager;
import com.mitsubishielectric.ahu.app.dealermode.external.ExternalInputKeyServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.dealermode.presentation.view.DealerModeMainFragment;
import com.mitsubishielectric.ahu.app.dealermode.siriusxm.SiriusxmServiceInterfaceManager;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exceptionLog;
import static org.hamcrest.CoreMatchers.anyOf;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;


/**
 * @brief Test for DealerModeMainModel class.
 */

@RunWith(PowerMockRunner.class)
@PrepareForTest({ExternalInputKeyServiceInterfaceManager.class})
public class DealerModeMainModelTest {

    /**
     * Constants to denote DATA VALUE ZERO.
     */
    public static final int DATA_VALUE_ZERO = 0;

    /**
     * Constants to denote DATA VALUE ONE.
     */
    public static final int DATA_VALUE_ONE = 1;

    @InjectMocks
    private DealerModeMainModel mDealerModeMainModel;

    /**
     * DealerMode property denoting DealerMode view.
     */
    @Mock
    private DealerModeProperty mDealerModeMainView;

    /**
     * Instance of DealerMode  Model notify interface.
     */
    @Mock
    private IDealerModelNotify mDealerModelNotify;

    /**
     * Variable for invalid property id.
     */
    private static final int INVALID_PROPERTY_VIEW_ID = -1;

    /**
     * Instance of DealerMode DealerModeDataSource.
     */
    @Mock
    private DealerModeDataSource mDealerModeDataSource;

    /**
     * Instance of DealerModeInterfaceManager.
     */
    @Mock
    DealerModeInterfaceManager mDealerModeInterfaceManager;

    /**
     * Instance of Context.
     */
    @Mock
    Context mContext;

    /**
     * variable to store mock object of DealerModeMainFragment.
     */
    @Mock
    DealerModeMainFragment mDealerModeMainFragment;


    /**
     * Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * Method to be called after a test case
     * to release the resources
     */
    @After
    public void tearDown() {
        mDealerModeMainView = null;
        mDealerModeMainModel = null;
        mDealerModelNotify = null;
    }

    /**
     * Method to test add presenter listener.
     */
    @Test
    public void test_addPresenterListener() {
        try {
            mDealerModeMainModel.addPresenterListener(mDealerModelNotify);
            Field dealerModelField = DealerModeMainModel.class
                    .getDeclaredField("mDealerModePresenter");
            dealerModelField.setAccessible(true);
            IDealerModeDetailModelNotify mIDealerModeModelNotify = (IDealerModeDetailModelNotify)
                    dealerModelField.get(mDealerModeMainModel);
            Assert.assertEquals(mDealerModelNotify, mIDealerModeModelNotify);
        } catch (NoSuchFieldException exception) {
            exceptionLog("field not found", exception);
        } catch (IllegalAccessException exception) {
            exceptionLog("access exception", exception);
        }
    }

    /**
     * Method to test add presenter listener.
     */
    @Test
    public void test_addPresenterListener_null() {
        mDealerModeMainModel.addPresenterListener(mDealerModelNotify);
        verify(mDealerModeDataSource, times(DATA_VALUE_ZERO)).addPresenterListener(null);
    }

    /**
     * Method to test startObserving.
     */
    @Test
    public void test_startObserving() {
        mDealerModeMainModel.startObserving();
        verify(mDealerModeMainView, times(DATA_VALUE_ONE)).
                registerObserver(mDealerModeMainModel);
    }

    /**
     * Method to test stopObserving.
     */
    @Test
    public void test_stopObserving() {
        mDealerModeMainModel.stopObserving();
        verify(mDealerModeMainView, times(DATA_VALUE_ONE)).
                unRegisterObserver(mDealerModeMainModel);
    }


    /**
     * Method to test getActiveDealerModeView list View.
     */
    @Test
    public void test_getActiveDealerModeView() {
        assertThat(mDealerModeMainModel.getActiveDealerModeView(), anyOf(is(DealerModeHmiConstants
                .DealerModeViewId
                .DEALER_MODE_LIST_VIEW), is(DealerModeHmiConstants.DealerModeViewId
                .DEALER_MODE_DETAIL_LIST_VIEW)));
    }


    /**
     * Method to test notifyPropertyChange list view.
     */
    @Test
    public void test_notifyPropertyChange_listView() {
        int propertyId = DealerModeHmiConstants.DealerModePropertyId.DEALER_MODE_VIEW;
        int data = DealerModeHmiConstants.DealerModeViewId.DEALER_MODE_LIST_VIEW;
        mDealerModeMainModel.notifyPropertyChange(propertyId, data);
        verify(mDealerModelNotify, times(DATA_VALUE_ONE)).onViewChanged(data);
    }

    /**
     * Method to test notifyPropertyChange detail view.
     */
    @Test
    public void test_notifyPropertyChange_detailView() {
        int propertyId = DealerModeHmiConstants.DealerModePropertyId.DEALER_MODE_VIEW;
        int data = DealerModeHmiConstants.DealerModeViewId.DEALER_MODE_DETAIL_LIST_VIEW;
        mDealerModeMainModel.notifyPropertyChange(propertyId, data);
        verify(mDealerModelNotify, times(DATA_VALUE_ONE)).onViewChanged(data);
    }

    /**
     * Method to test notifyPropertyChange for list view with invalid Property Id.
     */
    @Test
    public void test_notifyPropertyChange_invalidPropertyId_listView() {
        int propertyId = INVALID_PROPERTY_VIEW_ID;
        int data = DealerModeHmiConstants.DealerModeViewId.DEALER_MODE_LIST_VIEW;
        mDealerModeMainModel.notifyPropertyChange(propertyId, data);
        verify(mDealerModelNotify, times(DATA_VALUE_ZERO)).onViewChanged(data);
    }

    /**
     * Method to test notifyPropertyChange for detail view with invalid Property Id.
     */
    @Test
    public void test_notifyPropertyChange_invalidPropertyId_detailView() {
        int propertyId = INVALID_PROPERTY_VIEW_ID;
        int data = DealerModeHmiConstants.DealerModeViewId.DEALER_MODE_DETAIL_LIST_VIEW;
        mDealerModeMainModel.notifyPropertyChange(propertyId, data);
        verify(mDealerModelNotify, times(DATA_VALUE_ZERO)).onViewChanged(data);
    }

    /**
     * Method to test notifyPropertyChange with invalid detail view and invalid Property Id.
     */
    @Test
    public void test_notifyPropertyChange_invalidPropertyId_invalidViewId() {
        int propertyId = INVALID_PROPERTY_VIEW_ID;
        int data = INVALID_PROPERTY_VIEW_ID;
        mDealerModeMainModel.notifyPropertyChange(propertyId, data);
        verify(mDealerModelNotify, times(DATA_VALUE_ZERO)).onViewChanged(data);
    }

    /**
     * Method to test notifyPropertyChange with invalid view.
     */
    @Test
    public void test_notifyPropertyChange_invalidViewId() {
        int propertyId = DealerModeHmiConstants.DealerModePropertyId.DEALER_MODE_VIEW;
        int data = INVALID_PROPERTY_VIEW_ID;
        mDealerModeMainModel.notifyPropertyChange(propertyId, data);
        verify(mDealerModelNotify, times(DATA_VALUE_ZERO)).onViewChanged(data);
    }


    /**
     * Method to test setActiveDealerModeId list View.
     */
    @Test
    public void test_setActiveDealerModeId() {
        mDealerModeMainModel.setActiveDealerModeId();
        verify(mDealerModeMainView, times(DATA_VALUE_ONE)).setPropertyData(
                DealerModeHmiConstants.DealerModeViewId.DEALER_MODE_LIST_VIEW);

    }

    /**
     * Method to test initializeService.
     */
    @Test
    public void test_initializeService() throws Exception{
        Field dealerModelField = DealerModeMainModel.class
                .getDeclaredField("sNavInfoManager");
        dealerModelField.setAccessible(true);
        dealerModelField.set(mDealerModeMainModel,mock(NavInfoManager.class));
        mDealerModeMainModel.initializeService(mContext);    }

    /**
     * Method to test deInitialize.
     */
    @Test
    public void test_deInitialize(){
        mDealerModeMainModel.deInitialize(mContext);
    }

    /**
     * Method to test exitDealerMode.
     */
    @Test
    public void test_exitDealerMode() {
        mDealerModeMainModel.exitDealerMode();
    }
}
