/**
 * @file EngModeMainModelTest.java
 * @brief This file contains test implementation of EngModeMainModel class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Mounika A
 */

package com.mitsubishielectric.ahu.app.engmode.domain.model;

import android.content.Context;
import android.content.ServiceConnection;
import android.os.IBinder;

import com.mitsubishielectric.ahu.app.engmode.common.components.EngModeProperty;
import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeHmiConstants;
import com.mitsubishielectric.ahu.app.engmode.data.EngModeDataSource;
import com.mitsubishielectric.ahu.app.engmode.external.ExternalInputKeyServiceInterfaceManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioServiceDiagCallback;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioServiceInterface;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.runners.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Field;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exceptionLog;
import static org.hamcrest.CoreMatchers.anyOf;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * @brief Test for EngModeMainModel class.
 */
@RunWith(RobolectricTestRunner.class)
@PrepareForTest({EngModeMainModel.class})
public class EngModeMainModelTest {

    /**
     * variable to store mock object of EngModeMainModel.
     */
    @InjectMocks
    EngModeMainModel mEngModeMainModel;

    /**
     * variable to store mock object of BtServiceInterfaceManager.
     */
    @Mock
    BtServiceInterfaceManager mBtServiceInterfaceManager;


    /**
     * variable to store mock object of RadioServiceInterfaceManager.
     */
    @Mock
    RadioServiceInterfaceManager mRadioServiceInterfaceManager;

    /**
     * variable to store mock object of DeviceMirrorInterfaceManager.
     */
    @Mock
    DeviceMirrorInterfaceManager mDeviceMirrorInterfaceManager;

    /**
     * Vehicle property denoting EngMode view.
     */
    @Mock
    private EngModeProperty mEngModeView;

    /**
     * Instance of EngMode Model notify interface.
     */
    @Mock
    private IEngModeModelNotify mEngModePresenter;

    /**
     * Instance of Context.
     */
    @Mock
    Context mContext;

    /**
     * Instance of IEngModeModelNotify interface.
     */
    @Mock
    IEngModeModelNotify mEngModeModelNotify ;

    /**
     * Variable for invalid property id.
     */
    private static final int INVALID_PROPERTY_VIEW_ID = -1;

    /**
     * Method to be called before a test case
     *
     * @throws Exception: Handle unhandled exception
     */
    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
        mEngModeMainModel = new EngModeMainModel();
    }

    /**
     * Method to be called after a test case
     * to release the resources
     */
    @After
    public void tearDown() {
        mEngModeView = null;
        mEngModeMainModel = null;
        mEngModePresenter = null;
    }

    /**
     * Method to test add presenter listener.
     */
    @Test
    public void test_addPresenterListener() {
        mEngModeMainModel.addPresenterListener(mEngModePresenter);
    }

    /**
     * Method to test add presenter listener.
     */
    @Test
    public void test_addPresenterListener_null() {
        mEngModeMainModel.addPresenterListener(null);
    }

    /**
     * Method to test startObserving.
     */
    @Test
    public void test_startObserving() {
        mEngModeMainModel.startObserving();
    }

    /**
     * Method to test stopObserving.
     */
    @Test
    public void test_stopObserving() {
        mEngModeMainModel.stopObserving();
    }

    /**
     * Method to test setActiveEngModeId.
     */
    @Test
    public void test_setActiveEngModeId() {
        mEngModeMainModel.setActiveEngModeId();
    }

    /**
     * Method to test getActiveEngModeView list View.
     */
    @Test
    public void test_getActiveEngModeView() {
        mEngModeMainModel.getActiveEngModeView();
    }

    /**
     * Method to test notifyPropertyChange list view.
     */
    @Test
    public void test_notifyPropertyChange_listView() {
        mEngModeMainModel.addPresenterListener(mEngModePresenter);
        int propertyId = EngModeHmiConstants.EngModePropertyId.ENG_MODE_VIEW;
        int data = EngModeHmiConstants.EngModeViewId.ENG_MODE_LIST_VIEW;
        mEngModeMainModel.notifyPropertyChange(propertyId, data);
        verify(mEngModePresenter, times(1)).onViewChanged(data);
    }

    /**
     * Method to test notifyPropertyChange detail view.
     */
    @Test
    public void test_notifyPropertyChange_detailView() {
        int propertyId = EngModeHmiConstants.EngModePropertyId.ENG_MODE_VIEW;
        int data = EngModeHmiConstants.EngModeViewId.ENG_MODE_DETAIL_LIST_VIEW;
        mEngModeMainModel.notifyPropertyChange(propertyId, data);
    }

    /**
     * Method to test notifyPropertyChange for list view with invalid Property Id.
     */
    @Test
    public void test_notifyPropertyChange_invalidPropertyId_listView() {
        int propertyId = INVALID_PROPERTY_VIEW_ID;
        int data = EngModeHmiConstants.EngModeViewId.ENG_MODE_LIST_VIEW;
        mEngModeMainModel.notifyPropertyChange(propertyId, data);
    }

    /**
     * Method to test notifyPropertyChange for detail view with invalid Property Id.
     */
    @Test
    public void test_notifyPropertyChange_invalidPropertyId_detailView() {
        int propertyId = INVALID_PROPERTY_VIEW_ID;
        int data = EngModeHmiConstants.EngModeViewId.ENG_MODE_DETAIL_LIST_VIEW;
        mEngModeMainModel.notifyPropertyChange(propertyId, data);
    }

    /**
     * Method to test notifyPropertyChange with invalid detail view and invalid Property Id.
     */
    @Test
    public void test_notifyPropertyChange_invalidPropertyId_invalidViewId() {
        int propertyId = INVALID_PROPERTY_VIEW_ID;
        int data = INVALID_PROPERTY_VIEW_ID;
        mEngModeMainModel.notifyPropertyChange(propertyId, data);
    }

    /**
     * Method to test notifyPropertyChange with invalid view.
     */
    @Test
    public void test_notifyPropertyChange_invalidViewId() {
        int propertyId = EngModeHmiConstants.EngModePropertyId.ENG_MODE_VIEW;
        int data = INVALID_PROPERTY_VIEW_ID;
        mEngModeMainModel.notifyPropertyChange(propertyId, data);
    }

    /**
     * Method to test Intialize service with invalid view.
     */
    @Test
    public void test_initializeService() {
        mEngModeMainModel.initializeService(mContext);
    }


    /**
     * Method to test Intialize service with invalid view.
     */
    @Test
    public void test_deInitialize() {
        mEngModeMainModel.deInitialize(mContext);

    }

    /**
     * Method to test initializePerAccService.
     */
    @Test
    public void test_initializePerAccService() {
        mEngModeMainModel.initializePerAccService(mContext);

    }
    /**
     * Method to test deInitializePerAccService.
     */
    @Test
    public void test_deInitializePerAccService() {
        mEngModeMainModel.deInitializePerAccService(mContext);

    }

    /**
     * Method to test exitEngMode.
     */
    @Test
    public void test_exitEngMode() throws Exception {
        Field privateFiled = mEngModeMainModel
                .getClass().getDeclaredField("mEngModeModelNotify");
        privateFiled.setAccessible(true);
        privateFiled.set(mEngModeMainModel, mEngModeModelNotify);
        mEngModeMainModel.exitEngMode();

    }
}