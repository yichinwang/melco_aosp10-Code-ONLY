/**
 * @file       VehicleTripContainerModelTest.java
 * @brief      This file contains test implementation of VehicleTripContainerModel class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Jayadev
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.trip;

import com.mitsubishielectric.ahu.app.vehicle.common.components.IVehiclePropertyObserver;
import com.mitsubishielectric.ahu.app.vehicle.common.components.VehicleTripProperty;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.trip.VehicleTripContainerPresenter;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.stubbing.Answer;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Field;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exceptionLog;
import static org.hamcrest.CoreMatchers.anyOf;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

/**
 * @brief Test for VehicleTripContainerModel class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, VehicleTripPropertyPool.class})
public class VehicleTripContainerModelTest {

    /**
     * variable to store mock object of VehicleTripContainerModel.
     */
    @Mock
    private VehicleTripContainerModel mVehicleTripContainerModel;

    /**
     * Vehicle property denoting Trip view.
     */
    @Mock
    private VehicleTripProperty mTripView;

    /**
     * variable to store mock object of VehicleTripContainerPresenter.
     */
    @Mock
    private VehicleTripContainerPresenter mVehicleTripContainerPresenter;

    /**
     * variable to store mock object of IVehicleTripContainerModelNotify.
     */
    @Mock
    private IVehicleTripContainerModelNotify presenterListener;

    @Mock
    IVehiclePropertyObserver iVehiclePropertyObserver;

    /**
     * Variable for invalid property id.
     */
    private static final int INVALID_PROPERTY_ID = -2;

    /**
     * Variable for invalid property id.
     */
    private static final int INVALID_TRIP_VIEW_ID = 100;

    /**
     * variable to store mock object of LogUtility.
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID))
                .thenAnswer((Answer<LogUtility>) invocation
                        -> mLogUtility);
        mVehicleTripContainerModel=new VehicleTripContainerModel();
    }

    /**
     * @brief Private Method used to initialize the data members in VehicleTripContainerModel class
     * @param fieldName : name of the data member
     * @param value : value of the data member
     */
    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mVehicleTripContainerModel.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mVehicleTripContainerModel, value);

    }

    /**
     * Method to test notifyPropertyChange.
     */
    @Test
    public void test_notifyPropertyChange_invalidPropertyId_listView()throws Exception {
        int propertyId = INVALID_PROPERTY_ID;
        int data = VehicleHmiConstants.TripViewId.TRIP_LIST_VIEW;
        mVehicleTripContainerModel.notifyPropertyChange(propertyId, data);
        verify(mVehicleTripContainerPresenter, times(0)).onViewChanged(data);
    }

    /**
     * Method to test notifyPropertyChange.
     */
    @Test
    public void test_notifyPropertyChange_invalidPropertyId_detailView() throws Exception{
        int propertyId = INVALID_PROPERTY_ID;
        int data = VehicleHmiConstants.TripViewId.TRIP_DETAIL_VIEW;
        mVehicleTripContainerModel.notifyPropertyChange(propertyId, data);
        verify(mVehicleTripContainerPresenter, times(0)).onViewChanged(data);
    }

    /**
     * Method to test notifyPropertyChange.
     */
    @Test
    public void test_notifyPropertyChange_invalidPropertyId_invalidViewId() throws Exception {
        int propertyId = INVALID_PROPERTY_ID;
        int data = INVALID_TRIP_VIEW_ID;
        mVehicleTripContainerModel.notifyPropertyChange(propertyId, data);
        verify(mVehicleTripContainerPresenter, times(0)).onViewChanged(data);
    }

    /**
     * Method to test add presenter listener.
     */
    @Test
    public void test_addPresenterListener() {
        try {
            mVehicleTripContainerModel.addPresenterListener(presenterListener);

            Field mVehicleTripContainerModel1 = VehicleTripContainerModel.class
                    .getDeclaredField("mVehicleTripContainerPresenter");
            mVehicleTripContainerModel1.setAccessible(true);

            IVehicleTripContainerModelNotify mIVehicleTripContainerModelNotify =
                    (IVehicleTripContainerModelNotify) mVehicleTripContainerModel1
                            .get(mVehicleTripContainerModel);

            Assert.assertSame(presenterListener, mIVehicleTripContainerModelNotify);
        } catch (NoSuchFieldException exception) {
            exceptionLog("field not found", exception);
        } catch (IllegalAccessException exception){
            exceptionLog("access exception", exception);
        }
    }

    /**
     * Method to test start Observing.
     */
    @Test
    public void test_startObserving() throws Exception {
        mTripView.registerObserver(iVehiclePropertyObserver);
        mVehicleTripContainerModel.startObserving();
    }

    /**
     * Method to test stop Observing.
     */
    @Test
    public void test_stopObserving() throws Exception{
        mTripView.unRegisterObserver(iVehiclePropertyObserver);
        mVehicleTripContainerModel.stopObserving();
    }

    /**
     * Method to test getActiveTripView list View.
     */
    @Test
    public void test_getActiveTripView() throws Exception{
        assertThat(mVehicleTripContainerModel.getActiveTripView(), anyOf(
                is(VehicleHmiConstants.TripViewId.TRIP_LIST_VIEW), is(
                        VehicleHmiConstants.TripViewId.TRIP_DETAIL_VIEW)));
    }

    /**
     * Method to test resetToMain().
     */
    @Test
    public void test_resetToMain() throws Exception{
        mTripView.setData(0);
        mVehicleTripContainerModel.resetToMain();
        verify(mTripView, times(1)).
                setData(VehicleHmiConstants.TripViewId.TRIP_LIST_VIEW);
    }

    /**
     * Method to test updateTripShortcutDetails().
     */
    @Test
    public void test_updateTripShortcutDetails() throws Exception{
        int tripId = VsmServiceInterfaceConstants.TripId.TRIP_A_ID;
        mVehicleTripContainerModel.updateTripShortcutDetails(tripId);
    }

    /**
     * Method to test updateTripShortcutDetails().
     */
    @Test
    public void test_updateTripShortcutDetails_invalid() throws Exception{
        int tripId = VehicleHmiConstants.INVALID_INT_VALUE;
        mVehicleTripContainerModel.updateTripShortcutDetails(tripId);
    }

    /**
     * Method to test constructor VehicleTripContainerModel() with VehicleTripPropertyPool null.
     */
    @Test
    public void test_VehicleTripContainerModel_vehicleTripPropertyPoolNull() throws Exception {
        PowerMockito.mockStatic(VehicleTripPropertyPool.class);
        PowerMockito.when(VehicleTripPropertyPool.getInstance())
                .thenAnswer((Answer<VehicleTripPropertyPool>) invocation
                        -> null);
        mVehicleTripContainerModel = new VehicleTripContainerModel();
     }
}
