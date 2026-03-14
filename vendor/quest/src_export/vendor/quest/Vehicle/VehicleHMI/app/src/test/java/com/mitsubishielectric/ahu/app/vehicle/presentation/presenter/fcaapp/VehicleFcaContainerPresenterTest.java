/**
 * @file VehicleFcaContainerPresenterTest.java
 * @brief This file contains test implementation of VehicleFcaContainerPresenter class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Binet B
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.fcaapp;

import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.fcaapp.VehicleFcaContainerModel;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.SystemSettingsInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.fcaapp.IVehicleFcaContainerView;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceListener;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.IVsmServiceListener;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.SettingsListItem;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.stubbing.Answer;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.util.ArrayList;

import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief Test for VehicleFcaContainerPresenter class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ISystemSettingServiceListener.Stub.class,
        IVsmServiceListener.Stub.class, LogUtility.class,SystemSettingsInterfaceManager.class})
public class VehicleFcaContainerPresenterTest {

    /**
     * Instance of IVehicleFcaContainerView.
     */
    @Mock
    IVehicleFcaContainerView mVehicleFcaContainerFragment;

    /**
     * Instance of LogUtility.
     */
    @Mock
    LogUtility mLoggerInstance;

    /**
     * Instance of VehicleFcaContainerModel.
     */
    @Mock
    VehicleFcaContainerModel mVehicleFcaContainerModel;

    /**
     * Instance of VehicleFcaContainerPresenter.
     */
    VehicleFcaContainerPresenter mVehicleFcaContainerPresenter;

    /**
     * @brief: Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */



    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        suppress(constructor(IVsmServiceListener.Stub.class));
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID))
                .thenAnswer((Answer<LogUtility>) invocation
                        -> mLoggerInstance);
        suppress(constructor(ISystemSettingServiceListener.Stub.class));
        PowerMockito.mockStatic(SystemSettingsInterfaceManager.class);
        SystemSettingsInterfaceManager mSystemSettingsInterfaceManager=PowerMockito.mock(SystemSettingsInterfaceManager.class);
        PowerMockito.when(SystemSettingsInterfaceManager.getInstance())
            .thenAnswer((Answer<SystemSettingsInterfaceManager>) invocation
                -> mSystemSettingsInterfaceManager);
        mVehicleFcaContainerPresenter =
                new VehicleFcaContainerPresenter(mVehicleFcaContainerFragment);
    }

    /**
     * @brief Method to test setSecondPartyAppPackageName() method.
     */
    @Test
    public void test_setSecondPartyAppPackageName() throws Exception {
        String [] packageNames = {SysInterfaceConstant.SecondAppPackage.AOTA_UPDATER,
                SysInterfaceConstant.SecondAppPackage.AOTA, SysInterfaceConstant.SecondAppPackage
                .ASSIST, SysInterfaceConstant.SecondAppPackage.BATTERY_VEHICLE, SysInterfaceConstant
                .SecondAppPackage.ECO_ALGORITHM_SERVICE, SysInterfaceConstant.SecondAppPackage
                .ECO_CACHING, SysInterfaceConstant.SecondAppPackage.IVA, SysInterfaceConstant
                .SecondAppPackage.IVM, SysInterfaceConstant.SecondAppPackage.MARKET,
                SysInterfaceConstant.SecondAppPackage.PHEV, SysInterfaceConstant.SecondAppPackage
                .SOS, SysInterfaceConstant.SecondAppPackage.TC, SysInterfaceConstant.SecondAppPackage
                .WIFI_HOTSTOP, ""};
        for (String packageName : packageNames) {
            mVehicleFcaContainerPresenter.setSecondPartyAppPackageName(packageName);
           Field field = VehicleFcaContainerPresenter.class.getDeclaredField("mPackageNo");
           field.setAccessible(true);
           field.set(mVehicleFcaContainerPresenter, -1);
        }
    }


    /**
     * @brief Method to test setSecondPartyAppPackageName() method default case.
     */
    @Test
    public void test_setSecondPartyAppPackageName_default() {
            mVehicleFcaContainerPresenter.setSecondPartyAppPackageName("defaultPackage");
    }

    /**
     * @brief Method to test openSecondPartyAppRequest() method.
     */
    @Test
    public void test_openSecondPartyAppRequest() throws Exception {
        mVehicleFcaContainerPresenter.openSecondPartyAppRequest();
    }

    /**
     * @brief Method to test getButtonStatus() method.
     */
    @Test
    public void test_getButtonStatus() throws Exception {
        mVehicleFcaContainerPresenter.getButtonStatus();
    }

}