/**
 * @file NavigationManagerTest.java
 * @brief Test class for NavigationManager.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.navigation;

import static org.mockito.ArgumentMatchers.any;
import static org.powermock.api.mockito.PowerMockito.doThrow;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.config.VehicleCfgManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.IpcCpuComServiceListener;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.exceptions.DataInitializationError;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;

import org.junit.After;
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
import org.powermock.reflect.Whitebox;

/**
 * @breif junit test class for the NavigationManager.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({NavigationManager.class, VehicleCfgManager.class, Util.class, LaneGuidanceMessage.class,
        TurnByTurnInfoMessage.class, NavigationMessage.class, TelematicsNavigationRequest.class, DuvTelematicsNavigationRequest.class})
public class NavigationManagerTest {

    @InjectMocks
    NavigationManager navigationManager;

    @Mock
    VehicleCfgManager vehicleCfgManager;

    @Mock
    LaneGuidanceMessage laneGuidanceMessage;

    @Mock
    TurnByTurnInfoMessage turnByTurnInfoMessage;

    @Mock
    NavigationMessage navigationMessage;

    @Mock
    TelematicsNavigationRequest telematicsNavigationRequest;

    @Mock
    DuvTelematicsNavigationRequest duvTelematicsNavigationRequest;

    @Mock
    Util util;

    @Mock
    AbstractCommand mRequest;

    @Mock
    IpcCpuComServiceListener mIpcCpuComServiceListener;

    /**
     * @brief Method to be called before a test case.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(Util.class);
        when(Util.getInstance()).thenReturn(util);
        PowerMockito.mockStatic(VehicleCfgManager.class);
        when(VehicleCfgManager.getInstance()).thenReturn(vehicleCfgManager);
        whenNew(TelematicsNavigationRequest.class).withArguments(any(byte.class), any(String.class)).thenReturn(telematicsNavigationRequest);
        whenNew(DuvTelematicsNavigationRequest.class).withArguments(any(TurnByTurnInfoMessage.class), any(boolean.class), any(boolean.class))
                .thenReturn(duvTelematicsNavigationRequest);
        navigationManager = NavigationManager.getInstance();

    }

    /**
     * @brief Method to be called before a test case.
     */
    @After
    public void tearDown() {
        navigationManager = null;
    }

    /**
     * @brief Method to check NavigationManager.
     */
    @Test
    public void test_getInstance() {
        Assert.assertNotNull(navigationManager);
    }

    /**
     * @brief Method to check NavigationManager.
     */
    @Test
    public void test_vehicleConfigServiceBinderReceived() {
        when(vehicleCfgManager.getByte(any(String.class), any(VCByte.class))).thenReturn(1);
        navigationManager.vehicleConfigServiceBinderReceived();
    }

    /**
     * @brief Method to check NavigationManager.
     */
    @Test
    public void test_prepareTelematicsInformationRequestForLaneGuidance() {
        navigationManager.prepareTelematicsInformationRequestForLaneGuidance(laneGuidanceMessage);
        when(util.getNavRepetitionStatus()).thenReturn(true);
        when(util.isNavRepetition()).thenReturn(true);
        navigationManager.prepareTelematicsInformationRequestForLaneGuidance(laneGuidanceMessage);
    }

    /**
     * @brief Method to check NavigationManager.
     */
    @Test
    public void test_prepareTelematicsInformationRequest() {
        navigationManager.prepareTelematicsInformationRequest(turnByTurnInfoMessage);
        when(util.getNavRepetitionStatus()).thenReturn(true);
        when(util.isNavRepetition()).thenReturn(true);
        navigationManager.prepareTelematicsInformationRequest(turnByTurnInfoMessage);
    }

    /**
     * @brief Method to check NavigationManager.
     */
    @Test
    public void test_prepareNavigationInformationNotification() {
        navigationManager.prepareNavigationInformationNotification(turnByTurnInfoMessage, true);
        when(util.getNavRepetitionStatus()).thenReturn(true);
        when(util.isNavRepetition()).thenReturn(true);
        navigationManager.prepareNavigationInformationNotification(turnByTurnInfoMessage, true);
        when(turnByTurnInfoMessage.getInfoCode()).thenReturn(IpcManagerConstants.NavigationInfoCode.NAVIGATION);
        navigationManager.prepareNavigationInformationNotification(turnByTurnInfoMessage, true);
    }

    /**
     * @brief Method to check NavigationManager.
     */
    @Test
    public void test_prepareNavigationMessage() {
        navigationManager.prepareNavigationMessage(navigationMessage);
        Whitebox.setInternalState(navigationManager, "mProxyAvailable", true);
        navigationManager.prepareNavigationMessage(navigationMessage);
        when(util.isVehicleCherokee()).thenReturn(true);
        Whitebox.setInternalState(navigationManager, "mUtil", util);
        navigationManager.prepareNavigationMessage(navigationMessage);
    }

    /**
     * @brief Method to check NavigationManager.
     */
    @Test
    public void test_prepareNavigationMessageForTurnByTurn() {
        navigationManager.prepareNavigationMessageForTurnByTurn(turnByTurnInfoMessage, true);
        when(util.getNavRepetitionStatus()).thenReturn(true);
        when(util.isNavRepetition()).thenReturn(true);
        navigationManager.prepareNavigationMessageForTurnByTurn(turnByTurnInfoMessage, true);
    }

    /**
     * @brief Method to check NavigationManager.
     */
    @Test
    public void test_checkDisplayProxy() throws Exception  {
        Whitebox.invokeMethod(navigationManager, "checkDisplayProxy", 3);
        Whitebox.invokeMethod(navigationManager, "checkDisplayProxy", 6);
    }

    /**
     * @brief Method to check NavigationManager.
     */
    @Test
    public void test_getActualInfoCode() throws Exception  {
        Whitebox.invokeMethod(navigationManager, "getActualInfoCode", "info");
        doThrow(new DataInitializationError("msg")).when(util).getDirectionIdList("info");
        Whitebox.setInternalState(navigationManager, "mUtil", util);
        Whitebox.invokeMethod(navigationManager, "getActualInfoCode", "info");
    }

    /**
     * @brief Method to check NavigationManager.
     */
    @Test
    public void test_getNavGrpTyp() throws Exception  {
        Whitebox.invokeMethod(navigationManager, "getNavGrpTyp", "info");
        Whitebox.invokeMethod(navigationManager, "getNavGrpTyp", "");
    }

    /**
     * @brief Method to check NavigationManager.
     */
    @Test
    public void test_getLaneGuidanceText() throws Exception  {
        boolean[] laneGuidanceList = new boolean[]{true, false, false};
        Whitebox.invokeMethod(navigationManager, "getLaneGuidanceText", laneGuidanceList);
    }

    /**
     * @brief Method to check NavigationManager.
     */
    @Test
    public void test_setNavigationRequest() {
        navigationManager.setNavigationRequest(mRequest);
    }

    /**
     * @brief Method to check NavigationManager.
     */
    @Test
    public void test_setLaneGuidanceRequest() {
        navigationManager.setLaneGuidanceRequest(mRequest);
    }

    /**
     * @brief Method to check getLaneGuidanceRequest.
     */
    @Test
    public void test_getLaneGuidanceRequest() {
        navigationManager.getLaneGuidanceRequest();
    }

    /**
     * @brief Method to check getTurnByTurnObject.
     */
    @Test
    public void test_getTurnByTurnObject() {
        navigationManager.getTurnByTurnObject();
    }

    /**
     * @brief Method to check NavigationManager.
     */
    @Test
    public void test_setTurnByTurnObject() {
        navigationManager.setTurnByTurnObject(mRequest);
    }

    /**
     * @brief Method to check NavigationManager.
     */
    @Test
    public void test_compassDisplayAvailable() {
        navigationManager.compassDisplayAvailable();
    }

    /**
     * @brief Method to check getNavigationRequest.
     */
    @Test
    public void test_getNavigationRequest() {
        navigationManager.getNavigationRequest();
    }


}