/**
 * @file VehicleFcaContainerModelTest.java
 * @brief This file contains test implementation of VehicleFcaContainerModel class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Binet B
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.fcaapp;

import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.SystemSettingsInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.fcaapp.IVehicleFcaContainerPresenter;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.IVsmServiceListener;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.stubbing.Answer;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.io.PipedOutputStream;

import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief Test for VehicleFcaContainerModel class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ISystemSettingServiceListener.Stub.class,
        IVsmServiceListener.Stub.class, LogUtility.class,SystemSettingsInterfaceManager.class})
public class VehicleFcaContainerModelTest {

    /**
     * Instance of IVehicleFcaContainerView.
     */
    VehicleFcaContainerModel mVehicleFcaContainerModel;

    /**
     * Instance of LogUtility.
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * @brief: Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        IVehicleFcaContainerPresenter iVehicleFcaContainerPresenter
                = Mockito.mock(IVehicleFcaContainerPresenter.class);
        suppress(constructor(ISystemSettingServiceListener.Stub.class));
        suppress(constructor(IVsmServiceListener.Stub.class));
        PowerMockito.mockStatic(LogUtility.class);

        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID))
                .thenAnswer((Answer<LogUtility>) invocation
                        -> mLogUtility);

        suppress(constructor(ISystemSettingServiceListener.Stub.class));
        PowerMockito.mockStatic(SystemSettingsInterfaceManager.class);
        SystemSettingsInterfaceManager mSystemSettingsInterfaceManager=PowerMockito.mock(SystemSettingsInterfaceManager.class);
        PowerMockito.when(SystemSettingsInterfaceManager.getInstance())
            .thenAnswer((Answer<SystemSettingsInterfaceManager>) invocation
                -> mSystemSettingsInterfaceManager);


        mVehicleFcaContainerModel = new VehicleFcaContainerModel(iVehicleFcaContainerPresenter);
    }

    /**
     * @brief Method to test openSecondPartyApp() method.
     */
    @Test
    public void test_openSecondPartyApp() throws Exception {
        mVehicleFcaContainerModel.openSecondPartyApp(0);
    }

    /**
     * @brief Method to test getPackageList() method.
     */
    @Test
    public void test_getPackageList() throws Exception {
        mVehicleFcaContainerModel.getPackageList();
    }

    }