/**
 * @file       VehicleMainPresenterTest.java
 * @brief      This file contains test implementation of VehicleMainPresenter class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Jayadev
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.presenter;

import android.content.Context;

import com.mitsubishielectric.ahu.app.vehicle.domain.model.VehicleMainModel;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.VehicleMainPresenter;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.IVehicleMainView;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.VehicleMainFragment;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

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

import java.util.ArrayList;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @brief Test for VehicleMainPresenter class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({VehicleMainPresenter.class, LogUtility.class})
public class VehicleMainPresenterTest {
    /**
     * variable to store mock object of VehicleMainPresenter.
     */

    private VehicleMainPresenter mVehicleMainPresenter;

    /**
     * variable to store mock object of VehicleMainModel.
     */
    @Mock
    private VehicleMainModel mVehicleMainModel;

    /**
     * variable to store mock object of IVehicleMainView.
     */
    @Mock
    private IVehicleMainView mIVehicleMainView;

    /**
     * variable to store mock object of IVehicleMainView.
     */
    @Mock
    private Context mContext;
    /**
     * variable to store mock object of VehicleMainFragment.
     */

    @Mock
    private VehicleMainFragment mVehicleMainView;

    /**
     * Variable to store the tab list details.
     */
    private ArrayList<Integer> mTabList = new ArrayList<Integer>();

    /**
     * variable to store mock object of LogUtility.
     */
    @Mock
    LogUtility mLoggerInstance;

    /**
     * Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID))
                .thenAnswer((Answer<LogUtility>) invocation -> mLoggerInstance);
        PowerMockito.whenNew(VehicleMainModel.class).withNoArguments().thenReturn(mVehicleMainModel);
        mVehicleMainPresenter = new VehicleMainPresenter(mIVehicleMainView);
    }

    /**
     * Method to add data to mTabList integer
     */
    @Before
    public void initializeTabList() {
        mTabList.add(VsmServiceInterfaceConstants.TabId.SETTINGS_TAB_ID);
        mTabList.add(VsmServiceInterfaceConstants.TabId.TRIP_TAB_ID);
    }

    /**
     * Method to test loadAvailableTabs.
     */
    @Test
    public void test_loadAvailableTabs() {
        when(mVehicleMainModel.getAvailableTabList()).thenReturn(mTabList);
        mVehicleMainPresenter.loadAvailableTabs();
        mVehicleMainView. updateTabs(mVehicleMainModel.getAvailableTabList());
       /* verify(mVehicleMainView, times(1)).
                updateTabs(mVehicleMainModel.getAvailableTabList());*/
    }

    /**
     * Method to test loadAvailableTabs.
     */
    @Test
    public void test_loadAvailableTabs_invalid() {
        when(mVehicleMainModel.getAvailableTabList()).thenReturn(null);
        mVehicleMainPresenter.loadAvailableTabs();
        verify(mVehicleMainView, times(0)).
                updateTabs(mVehicleMainModel.getAvailableTabList());
    }

    /**
     * Method to test initialize.
     */
    @Test
    public void test_initialize() {
        mVehicleMainPresenter.initialize(mContext);
    }

    /**
     * Method to test unSubscribeExternalKeyPress.
     */
    @Test
    public void test_unSubscribeExternalKeyPress() {
        mVehicleMainPresenter.unSubscribeExternalKeyPress();
    }

    /**
     * Method to test getLastModeStatus.
     */
    @Test
    public void test_getLastModeStatus() {
        mVehicleMainPresenter.getLastModeStatus();
    }

    /**
     * Method to test updateLastMode.
     */
    @Test
    public void test_updateLastMode() {
        mVehicleMainPresenter.updateLastMode(0);
    }

    /**
     * Method to test settingTabSelected.
     */
    @Test
    public void test_settingTabSelected() {
        mVehicleMainPresenter.settingTabSelected();
    }

    /**
     * Method to test getIgnStatus.
     */
    @Test
    public void test_getIgnStatus() {
        mVehicleMainPresenter.getIgnStatus();
    }

    /**
     * Method to test isVehicleHmiOpen.
     */
    @Test
    public void test_isVehicleHmiOpen() {
        mVehicleMainPresenter.isVehicleHmiOpen();
    }

    /**
     * Method to test updateSelectedPage.
     */
    @Test
    public void test_updateSelectedPage() {
        mVehicleMainPresenter.updateSelectedPage(0);
    }

    /**
     * Method to test stopInitialize.
     */
    @Test
    public void test_stopInitialize() {
        mVehicleMainPresenter.stopInitialize();
//        mVehicleMainModel.stopInitializeService(mContext);
    }

    /**
     * Method to test hideIgnOffPopup.
     */
    @Test
    public void test_hideIgnOffPopup() {
        mVehicleMainPresenter.hideIgnOffPopup();
    }

    /**
     * Method to test startObserver.
     */
    @Test
    public void test_startObserver() {
        mVehicleMainPresenter.startObserver();    }

    /**
     * @brief Method to test stopObserver.
     */
    @Test
    public void test_stopObserver() {
        mVehicleMainPresenter.stopObserver();
    }

    /**
     * @brief Method to test switchTab.
     */
    @Test
    public void test_switchTab() {
        mVehicleMainPresenter.switchTab(0);
    }

    /**
     * @brief Method to test tripEnableStatus.
     */
    @Test
    public void test_tripEnableStatus() {
        mVehicleMainPresenter.tripEnableStatus(true);    }

    /**
     * @brief Method to test rearCameraOpened.
     */
    @Test
    public void test_rearCameraOpened() {
        mVehicleMainPresenter.rearCameraOpened(true);
    }

    /**
     * @brief Method to test tripEnableStatus.
     */
    @Test
    public void test_getAvailableTabList() {
        mVehicleMainPresenter.getAvailableTabList();
    }

    /**
     * @brief Method to test closeIgnPopup.
     */
    @Test
    public void test_closeIgnPopup() {
        mVehicleMainPresenter.closeIgnPopup();
    }

    /**
     * @brief Method to test setLanguageChange.
     */
    @Test
    public void test_setLanguageChange() {
        mVehicleMainPresenter.setLanguageChange(true);
    }

    /**
     * @brief Method to test setTabNo.
     */
    @Test
    public void test_setTabNo() {
        mVehicleMainPresenter.setTabNo(23);
    }

    /**
     * @brief Method to test getFcaTabAvailability.
     */
    @Test
    public void test_getFcaTabAvailability() {
        mVehicleMainPresenter.getFcaTabAvailability();
    }

    /**
     * @brief Method to test initializeTuneknob.
     */
    @Test
    public void test_initializeTuneknob() {
        mVehicleMainPresenter.initializeTuneknob(mContext);
    }

    /**
     * @brief Method to test loadAvailableControlTabs.
     */
    @Test
    public void test_loadAvailableControlTabs() {
        mVehicleMainPresenter.loadAvailableControlTabs();
    }

    @Test
    public void test_moduleSwitchPopUp() {
        mVehicleMainPresenter.moduleSwitchPopUp();
    }


}
