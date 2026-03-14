package com.mitsubishielectric.ahu.app.wificlientsettings.domain.model;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import android.content.Context;

import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsHmiConstants;
import com.mitsubishielectric.ahu.app.wificlientsettings.domain.hmidata.DdServiceInterface;
import com.mitsubishielectric.ahu.app.wificlientsettings.domain.hmidata.DriverDistractionInformation;
import com.mitsubishielectric.ahu.app.wificlientsettings.presentation.presenter.IDriverDistractionPresenter;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.DdControlServiceManager;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, DdServiceInterface.class})
public class DriverDistractionModelTest {

    /**
     * Instance of LogUtility.
     */
    @Mock
    LogUtility mLogUtility;
    /**
     * Instance of DdServiceInterface.
     */
    @Mock
    DdServiceInterface mDdServiceInterface;
    /**
     * Instance of IDriverDistractionPresenter.
     */
    @Mock
    IDriverDistractionPresenter mDriverDistractionPresenter;
    /**
     * Instance of DriverDistractionModel.
     */
    @Mock
    DriverDistractionModel driverDistractionModel;

    private void setPrivateField( String fieldName, Object value ) throws NoSuchFieldException,
            IllegalAccessException {
        Field field = driverDistractionModel.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(driverDistractionModel, value);
    }
    /**
     * @brief Method that run before @Test method.
     */
    @Before
    public void setUp() throws Exception{
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(DdServiceInterface.class);
        PowerMockito.when(LogUtility.getLogInstance()).thenReturn(mLogUtility);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.WIFI_CLIENT_STNGS_SRV_FUNCTION_ID)).thenReturn(mLogUtility);
        driverDistractionModel = new DriverDistractionModel(mDriverDistractionPresenter);
        setPrivateField("mDdServiceInterface", mock(DdServiceInterface.class));

    }
    /**
     * @brief Test Method used to initialize the services.
     */
    @Test
    public void testInitialize() throws Exception {
        driverDistractionModel.initialize(mock(Context.class));
    }
    /**
     * @brief TestMethod to notify HMI when vehicle starts moving.
     */
    @Test
    public void testOnVehicleMotionStateChanged_ifIfIfIf() throws Exception {
        Map map = new HashMap();
        DriverDistractionInformation driverDistractionInformation= new DriverDistractionInformation();
        driverDistractionInformation.setJudgementType(EJudgmentType.Type1);
        map.put(WifiClientSettingsHmiConstants.KEY_DDSERVICE_DATA,driverDistractionInformation);
        WifiClientData.setCountryCode(WifiClientSettingsHmiConstants.HONG_KONG_COUNTRY_CODE);
        driverDistractionModel.onVehicleMotionStateChanged(map);
    }

    @Test
    public void testOnVehicleMotionStateChanged_ifIfElseIf() throws Exception {
        Map map = new HashMap();
        DriverDistractionInformation driverDistractionInformation= new DriverDistractionInformation();
        driverDistractionInformation.setJudgementType(EJudgmentType.Type4);
        map.put(WifiClientSettingsHmiConstants.KEY_DDSERVICE_DATA,driverDistractionInformation);
        WifiClientData.setCountryCode(WifiClientSettingsHmiConstants.DEFAULT_COUNTRY_CODE);
        driverDistractionModel.onVehicleMotionStateChanged(map);
    }

    @Test
    public void testOnVehicleMotionStateChanged_else() throws Exception {
        Map map = new HashMap();
        DriverDistractionInformation driverDistractionInformation= new DriverDistractionInformation();
        driverDistractionInformation.setJudgementType(EJudgmentType.Type4);
        WifiClientData.setCountryCode(WifiClientSettingsHmiConstants.DEFAULT_COUNTRY_CODE);
        driverDistractionModel.onVehicleMotionStateChanged(map);
    }
    /**
     * @brief Method to get driver distraction status.
     */
    @Test
    public void testGetDriverDistractionStatus_if() throws Exception {
        when(mDdServiceInterface.getVehicleJudgmentState()).thenReturn(ERestrictionState.RESTRICTED);
        setPrivateField("mDdServiceInterface",mDdServiceInterface);
        int result = driverDistractionModel.getDriverDistractionStatus();
        Assert.assertEquals(1, result);
    }

    @Test
    public void testGetDriverDistractionStatus_elseIf() throws Exception {
        when(mDdServiceInterface.getVehicleJudgmentState()).thenReturn(ERestrictionState.NOT_RESTRICTED);
        setPrivateField("mDdServiceInterface",mDdServiceInterface);
        int result = driverDistractionModel.getDriverDistractionStatus();
        Assert.assertEquals(0, result);
    }

    @Test
    public void testGetDriverDistractionStatus_else() throws Exception {
        when(mDdServiceInterface.getVehicleJudgmentState()).thenReturn(null);
        setPrivateField("mDdServiceInterface",mDdServiceInterface);
        int result = driverDistractionModel.getDriverDistractionStatus();
        Assert.assertEquals(0, result);
    }
}