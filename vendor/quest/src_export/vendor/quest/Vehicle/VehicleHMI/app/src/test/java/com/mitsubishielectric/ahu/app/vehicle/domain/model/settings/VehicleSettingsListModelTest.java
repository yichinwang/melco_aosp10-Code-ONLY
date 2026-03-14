/**
 * @file       VehicleSettingsListModelTest.java
 * @brief      This file contains test implementation of VehicleSettingsListModel class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Abhilash
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.settings;

import android.os.Bundle;
import android.os.Message;

import com.mitsubishielectric.ahu.app.vehicle.common.components.VehicleSettingsProperty;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.settings.IVehicleSettingsListPresenter;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.IVsmServiceListener;

import org.junit.After;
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
import java.lang.reflect.Method;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exceptionLog;
import static junit.framework.Assert.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief Test for VehicleSettingsListModel class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({VehicleSettingsListModel.class,VsmServiceInterfaceManager.class,
        IExternalInputKeyServiceListener.Stub.class, ISystemSettingServiceListener.Stub.class,
        IVsmServiceListener.Stub.class, LogUtility.class,SystemSettingsInterfaceManager.class})
public class VehicleSettingsListModelTest {

    /**
     * Variable to store mock object of VehicleSettingsListModel.
     */
    private VehicleSettingsListModel mVehicleSettingsListModel;

    SystemSettingsInterfaceManager systemSettingsInterfaceManager;

    /**
     * Instance of Vehicle Settings Container Model notify interface.
     */
    @Mock
    private IVehicleSettingsListModelNotify mVehicleSettingsListPresenter;

    /**
     * Instance of VehicleSettingsProperty denoting Settings View.
     */
    @Mock
    private VehicleSettingsProperty mSettingsView;

    /**
     * Instance of VehicleSettingsProperty denoting Settings ID.
     */
    @Mock
    private VehicleSettingsProperty mSettingsId;



    /**
     * Instance of VehicleSettingsProperty
     */
    @Mock
    private VehicleSettingsProperty mExternalInputKey;

    /**
     * Instance of IVehicleSettingsListPresenter
     */
    @Mock
    IVehicleSettingsListPresenter mIVehicleSettingsListPresenter;

    /**
     * Variable to hold invalid Setting id.
     */
    private static final int INVALID_SETTING_ID = -1;

    /**
     * Variable to hold invalid Setting id.
     */
    private static final int VALID_SETTING_ID = 0;

    /**
     * Variable to hold invalid setting index.
     */
    private static final int INVALID_LIST_INDEX = -1;

    /**
     * Variable to hold invalid setting index.
     */
    private static final int VALID_LIST_INDEX = 1;

    /**
     * Instance of LogUtility
     */
    @Mock
    LogUtility mLoggerInstance;

    /**
     * Instance of Bundle
     */
    @Mock
    Bundle mBundle;

    /**
     * @brief Private Method used to initialize the data members in TripAWidgetDetailsModel class
     * @param   fieldName : name of the data member
     * @param   value : value of the data member
     */

    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mVehicleSettingsListModel.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mVehicleSettingsListModel, value);

    }

    /**
     * @brief Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
        suppress(constructor(IVsmServiceListener.Stub.class));
        suppress(constructor(IExternalInputKeyServiceListener.Stub.class));
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID))
                .thenAnswer((Answer<LogUtility>) invocation
                        -> mLoggerInstance);
        suppress(constructor(ISystemSettingServiceListener.Stub.class));
        mVehicleSettingsListModel = new VehicleSettingsListModel();
        setPrivateField("mExternalInputKey",mExternalInputKey);

    }

    /**
     * @brief Method to be called after a test case
     * to release the resources
     */
    @After
    public void tearDown() {
        mSettingsView = null;
        mVehicleSettingsListModel = null;
        //    mVsmServiceInterfaceManager = null;
        mSettingsId = null;
    }

    /**
     * @brief Method to test startObserving.
     */
    @Test
    public void test_startObserving() throws Exception {
        mVehicleSettingsListModel.startObserving();
        mExternalInputKey.registerObserver(mVehicleSettingsListModel);
    }

    /**
     * @brief Method to test startObserving.
     */
    @Test
    public void test_getSettingMainList() throws Exception {

        suppress(constructor(ISystemSettingServiceListener.Stub.class));
        PowerMockito.mockStatic(SystemSettingsInterfaceManager.class);
        SystemSettingsInterfaceManager mSystemSettingsInterfaceManager=PowerMockito.mock(SystemSettingsInterfaceManager.class);
        PowerMockito.when(SystemSettingsInterfaceManager.getInstance())
            .thenAnswer((Answer<SystemSettingsInterfaceManager>) invocation
                -> mSystemSettingsInterfaceManager);

        mVehicleSettingsListModel.getSettingMainList();

    }
    /**
     * @brief Method to test stopObserving.
     */
    @Test
    public void test_stopObserving() {
        mVehicleSettingsListModel.stopObserving();
        verify(mExternalInputKey, times(1)).
                unRegisterObserver(mVehicleSettingsListModel);
    }

    /**
     * @brief Method to test updateSettingsDetails.
     */
    @Test
    public void test_updateSettingsDetails() {
        int index = VALID_LIST_INDEX;
        mVehicleSettingsListModel.updateSettingsDetails(index);
        verify(mSettingsView, times(0)).setData(VehicleHmiConstants
                .SettingsViewId.VEHICLE_DETAIL_LIST_VIEW);
        verify(mSettingsId, times(0)).setData(index);
    }

    /**
     * @brief Method to test updateSettingsDetails.
     */
    @Test
    public void test_updateSettingsDetails_invalid() {
        int index = INVALID_LIST_INDEX;
        mVehicleSettingsListModel.updateSettingsDetails(index);
        verify(mSettingsView, times(0)).setData(index);
        verify(mSettingsId, times(0)).setData(index);
    }

    /**
     * @brief Method to test invalid getActiveSettingsId.
     */
    @Test
    public void test_getActiveSettingsId(){
        assertNotNull(mVehicleSettingsListModel.getActiveSettingsId());
    }

    /**
     * @brief Method to test add presenter listener for vehicle setting detail model.
     */
    @Test
    public void test_addPresenterListener() {
        try {
            mVehicleSettingsListModel.addPresenterListener(mVehicleSettingsListPresenter);
            Field mVehicleSettingsDetailModelField = VehicleSettingsListModel.class
                    .getDeclaredField("mVehicleSettingsDetailPresenter");
            mVehicleSettingsDetailModelField.setAccessible(true);
            IVehicleSettingsListModelNotify mIVehicleSettingsDetailModelNotify =
                    (IVehicleSettingsListModelNotify) mVehicleSettingsDetailModelField
                            .get(mVehicleSettingsListModel);
            Assert.assertSame(mVehicleSettingsListPresenter, mIVehicleSettingsDetailModelNotify);
        } catch (NoSuchFieldException exception) {
            exceptionLog("field not found", exception);
        } catch (IllegalAccessException exception){
            exceptionLog("access exception", exception);
        }
    }

    /**
     * @brief Method to test notifySettingsPropertyChange() method.
     */
    @Test
    public void test_notifySettingsPropertyChange() {
        mVehicleSettingsListModel.notifySettingsPropertyChange(100, 100);
    }

    /**
     * @brief Method to test updateAudioSettings() method.
     */
    @Test
    public void test_VehicleSettingsListModelHandler() {
        mVehicleSettingsListModel.updateAudioSettings(0);
    }
    /**
     * @brief Method to test updateSettingsContainerFragment() method.
     */
    @Test
    public void test_updateSettingsContainerFragment() {
        mVehicleSettingsListModel.updateSettingsContainerFragment(0);
    }

    /**
     * @brief Method to test showIgnOffPopup() method.
     */
    @Test
    public void test_showIgnOffPopup() {
        mVehicleSettingsListModel.showIgnOffPopup();
    }

    /**
     * @brief Method to test getKeySenseStatus() method.
     */
    @Test
    public void test_getKeySenseStatus() {
        mVehicleSettingsListModel.getKeySenseStatus();
    }

    /**
     * @brief Method to test getKeySensePinNumber() method.
     */
    @Test
    public void test_getKeySensePinNumber() {
        mVehicleSettingsListModel.getKeySensePinNumber();
    }

    /**
     * @brief Method to test showDDpopup() method.
     */
    @Test
    public void test_showDDpopup() {
        mVehicleSettingsListModel.showDDpopup(11, 1);
    }

    /**
     * @brief Method to test showKeysensePinSetUpPopup() method.
     */
    @Test
    public void test_showKeysensePinSetUpPopup() {
        mVehicleSettingsListModel.showKeysensePinSetUpPopup(11, 1);
    }
}