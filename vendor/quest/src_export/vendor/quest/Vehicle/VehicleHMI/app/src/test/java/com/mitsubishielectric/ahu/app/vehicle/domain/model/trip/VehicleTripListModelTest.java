/**
 * @file       VehicleTripListModelTest.java
 * @brief      This file contains test implementation of VehicleTripListModel class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Jayadev
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.trip;

import com.mitsubishielectric.ahu.app.vehicle.common.components.Util;
import com.mitsubishielectric.ahu.app.vehicle.common.components.VehicleTripProperty;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.ExternalInputKeyServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.SystemSettingsInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.VehicleSettingsModel;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.VsmServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.widget.TripServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.widget.VehicleServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.trip.VehicleTripListPresenter;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.KeyPriorityPair;
import com.mitsubishielectric.ahu.lib.tripserviceinterface.ITripServiceListener;
import com.mitsubishielectric.ahu.lib.tripserviceinterface.TripServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants.TripId;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.listeners.MockitoListener;
import org.mockito.stubbing.Answer;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.whenNew;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief Test for VehicleTripListPresenter class.
 */
@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({ "org.mockito.*", "org.robolectric.*", "android.*" })
@PrepareForTest({ITripServiceListener.Stub.class, Util.class, TripServiceInterfaceManager.class, VehicleServiceInterfaceManager.class,
        VehicleTripServiceInterfaceManager.class, ExtSrvManager.class, KeyPriorityPair.class,
        IExternalInputKeyServiceListener.Stub.class,  VsmServiceInterfaceManager.class,
        ExternalInputKeyServiceInterfaceManager.class, LogUtility.class})
public class VehicleTripListModelTest {

    @Rule
    public PowerMockRule powerMockRule=new PowerMockRule();

    /**
     * variable to store mock object of TripServiceInterfaceManager.
     */
    private TripServiceInterfaceManager mTripServiceInterfaceManager;

    /**
     * variable to store mock object of VehicleServiceInterfaceManager.
     */


    private VehicleServiceInterfaceManager mVehicleServiceInterfaceManager;
    /**
     * variable to store mock object of VehicleTripListModel.
     */


    private VehicleTripListModel mVehicleTripListModel;

    /**
     * Instance of VsmServiceInterfaceManager
     */

    private VehicleTripServiceInterfaceManager mVehicleTripServiceInterfaceManager;

    /**
     * Instance of VehicleTripProperty denoting Trip ID.
     */
    @Mock
    private VehicleTripProperty mTripId;

    /**
     * variable to store mock object of VehicleTripListPresenter.
     */
    @Mock
    private VehicleTripListPresenter mVehicleTripListPresenter;

    /**
     * Variable to hold invalid trip id.
     */
    private static final int INVALID_TRIP_ID = -1;

    /**
     * Instance of LogUtility
     */
    @Mock
    private LogUtility mLoggerInstance;

    /**
     * Instance of Util
     */
    @Mock
    Util sUtil;

    /**
     * Variable to hold tripList.
     */
    private ArrayList<Integer> tripList = new ArrayList<>();

    /**
     * Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */


    /**
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     * @brief Private Method used to initialize the data members in Util class
     */

    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mVehicleTripListModel.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mVehicleTripListModel, value);
    }


    /**
     * @brief Method for reflection of private method with parameter
     * @param name ; Name of method to be used reflection
     * @param parameterTypes ; Types of parameter in the method
     * @return Method ; reflection of the method
     * @throws Exception ; Handles unhandled exception
     */
    public Method setPrivateMethod(String name, Class<?>... parameterTypes) throws Exception {
        Method method = mVehicleTripListModel.getClass().getDeclaredMethod(name,parameterTypes);
        method.setAccessible(true);
        return method;
    }

    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
        whenNew(Util.class).withNoArguments().thenReturn(sUtil);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID))
                .thenAnswer((Answer<LogUtility>) invocation
                        -> mLoggerInstance);
        suppress(constructor(ITripServiceListener.Stub.class));
        PowerMockito.mockStatic(TripServiceInterfaceManager.class);
        PowerMockito.mockStatic(VehicleServiceInterfaceManager.class);
        PowerMockito.mockStatic(VehicleTripServiceInterfaceManager.class);
        mTripServiceInterfaceManager = mock(TripServiceInterfaceManager.class);
        mVehicleServiceInterfaceManager=mock(VehicleServiceInterfaceManager.class);
        mVehicleTripServiceInterfaceManager=mock(VehicleTripServiceInterfaceManager.class);
        PowerMockito.when(TripServiceInterfaceManager.getInstance())
                .thenAnswer((Answer<TripServiceInterfaceManager>) invocation
                        -> mTripServiceInterfaceManager);
        PowerMockito.when(VehicleServiceInterfaceManager.getInstance())
                .thenAnswer((Answer<VehicleServiceInterfaceManager>) invocation
                        -> mVehicleServiceInterfaceManager);
        PowerMockito.when(VehicleTripServiceInterfaceManager.getInstance())
                .thenAnswer((Answer<VehicleTripServiceInterfaceManager>) invocation
                        -> mVehicleTripServiceInterfaceManager);
        suppress(constructor(IExternalInputKeyServiceListener.Stub.class));
        mVehicleTripListModel = new VehicleTripListModel();
        setPrivateField("mTripServiceInterfaceManager", mVehicleTripServiceInterfaceManager);
        tripList.add(0);
        tripList.add(1);
        tripList.add(2);

    }

    /**
     * Method to test getTripList.
     */
    @Test
    public void test_updateTripDetails() throws Exception {
        try {
            when(mVehicleTripServiceInterfaceManager.getStatus(TripServiceInterfaceConstants
                    .Kind.PROXI_CLUSTER_DISPLAY_TYPE)).thenReturn(TripServiceInterfaceConstants.ClusterDisplayType.BASE_DISPLAY);
            when(mVehicleTripServiceInterfaceManager.getStatus(TripServiceInterfaceConstants
                    .Kind.PROXI_FUEL_TYPE)).thenReturn(TripServiceInterfaceConstants.FuelType.HYBRID);
            int tripAvailability[] = {1, 2, 3, 4, 5, 6};
            for (int i = 0; i < tripAvailability.length; i++) {
                when(mVehicleTripServiceInterfaceManager.getIntStatus(TripServiceInterfaceConstants
                        .Kind.TRIP_AVAILABILITY)).thenReturn(tripAvailability[i]);
                mVehicleTripListModel.updateTripDetails(VehicleHmiConstants.DEFAULT_INT_VALUE);
                verify(mTripId, times(0)).setData(TripId.TRIP_A_ID);
            }
        }
        catch (NumberFormatException e) {
            e.printStackTrace();
        }
    }

    /**
     * @brief Method to test getTripList with tripAvailability six and index one.
     */
    @Test
    public void test_updateTripDetails_indexOne() throws Exception {
        try {
            when(mVehicleTripServiceInterfaceManager.getIntStatus(TripServiceInterfaceConstants
                    .Kind.TRIP_AVAILABILITY)).thenReturn(6);
            mVehicleTripListModel.updateTripDetails(1);
            verify(mTripId, times(0)).setData(TripId.TRIP_A_ID);

        } catch (NumberFormatException e) {
            e.printStackTrace();
        }
    }

    /**
     * Method to test getTripList for ValueList1.
     */
    @Test
    public void test_getTripList_Valuelist1() throws Exception{
        when(mVehicleTripServiceInterfaceManager.getIntStatus(TripServiceInterfaceConstants
                .Kind.TRIP_AVAILABILITY)).thenReturn(TripServiceInterfaceConstants.TripAvailability.VALUE_LIST1);
        mVehicleTripListModel.getTripList();
    }

    /**
     * Method to test startObserving for ValueList1.
     */
    @Test
    public void test_startObserving() throws Exception{
        mVehicleTripListModel.startObserving();
    }

    /**
     * Method to test stopObserving for ValueList2.
     */
    @Test
    public void test_stopObserving() throws Exception{
        mVehicleTripListModel.stopObserving();

    }


    /**
     * Method to test notifyPropertyChange for ValueList3.
     */
    @Test
    public void test_notifyPropertyChange() throws Exception{
        mVehicleTripListModel.notifyPropertyChange(12, 1);
    }


    /**
     * Method to test getTripList for ValueList4.
     */
    @Test
    public void test_getTripList_Valuelist4() throws Exception{
        when(mVehicleTripServiceInterfaceManager.getIntStatus(TripServiceInterfaceConstants
                .Kind.TRIP_AVAILABILITY)).thenReturn(TripServiceInterfaceConstants.TripAvailability.VALUE_LIST4);
        mVehicleTripListModel.getTripList();

    }


    /**
     * Method to test getTripList for ValueList5.
     */
    @Test
    public void test_getTripList_Valuelist5() throws Exception{
//        when(mVehicleTripServiceInterfaceManager.getIntStatus(TripServiceInterfaceConstants
//                .Kind.TRIP_AVAILABILITY)).thenReturn(TripServiceInterfaceConstants.TripAvailability.VALUE_LIST5);
        mVehicleTripListModel.getTripList();

    }

    @Test
    public void test_addPresenterListener() {
        VehicleTripListPresenter presenter= PowerMockito.mock(VehicleTripListPresenter.class);
      mVehicleTripListModel.addPresenterListener(presenter);
    }
}
