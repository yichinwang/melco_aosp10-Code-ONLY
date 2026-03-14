/**
 * @file PersonalAccountVehicleConfigManagerTest.java
 * @brief test case for PersonalAccountVehicleConfigManager.class
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED.
 * @author Sandeep CG.
 */

package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.personalaccount;

import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_EIGHT;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_ELEVEN;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_FIFTEEN;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_FIFTYTHREE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_FIVE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_FORTEEN;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_FOUR;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_HUNDREDONE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_HUNDREDTWO;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_NINE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_ONE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_SIX;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_TEN;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_THIRTEEN;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_THREE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_TWELVE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_ZERO;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

@RunWith(PowerMockRunner.class)
@PrepareForTest({PersonalAccountVehicleConfigManager.class, LogUtility.class, VehicleConfigManager.class, VCByte.class,
        VCString.class, ExtSrvManager.class})
public class PersonalAccountVehicleConfigManagerTest {
    /**
     * instance of PersonalAccountVehicleConfigManager
     */
    @InjectMocks
    PersonalAccountVehicleConfigManager mPersonalAccountVehicleConfigManager;
    /**
     * instance of VehicleConfigManager
     */
    @Mock
    VehicleConfigManager vehicleConfigManager;
    /**
     * instance of ExtSrvManager
     */
    @Mock
    ExtSrvManager mExtSrvManager;
    /**
     * instance of VCByte
     */
    @Mock
    VCByte vcByte;

    /**
     * instance of VCString
     */
    @Mock
    VCString vcString;

    /**
     * instance of LogUtility
     */
    @Mock
    private LogUtility mLogUtility;

    /**
     * @brief Method to set up the instances
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(VehicleConfigManager.class);
        PowerMockito.mockStatic(ExtSrvManager.class);
        mExtSrvManager = mock(ExtSrvManager.class);
        Mockito.when(ExtSrvManager.getInstance()).thenReturn(mExtSrvManager);
        IBinder iBinder = mock(IBinder.class);
        Mockito.when(mExtSrvManager.getService(Const.VEHICLE_CONFIG_READER_SERVICE)).thenReturn(iBinder);
        when(VehicleConfigManager.getInstance()).thenReturn(vehicleConfigManager);
        VCByte vcByte = mock(VCByte.class);
        PowerMockito.whenNew(VCByte.class).withNoArguments().thenReturn(vcByte);

        PowerMockito.whenNew(VCString.class).withNoArguments().thenReturn(vcString);

    }

    /**
     * @brief Method to test getInstance
     */
    @Test
    public void test_instanceTest() throws RemoteException {
        mPersonalAccountVehicleConfigManager = PersonalAccountVehicleConfigManager.getInstance();
        Assert.assertNotNull(mPersonalAccountVehicleConfigManager);
    }

    /**
     * @brief Method to test getCountryCode
     */
    @Test
    public void test_getCountryCode() throws Exception {
        vcByte.value = DATA_VALUE_ZERO;
        PowerMockito.whenNew(VCByte.class).withNoArguments().thenReturn(vcByte);
        int countryCode = mPersonalAccountVehicleConfigManager.getCountryCode();
        Assert.assertEquals(DATA_VALUE_ZERO, countryCode);
    }

    /**
     * @brief Method to test getProxiValue
     */
    @Test
    public void test_getProxiValue() throws Exception {
        vcByte.value = DATA_VALUE_ZERO;
        String CAN_NODE_35 = "PROXI_CAN_NODE_35";
        PowerMockito.whenNew(VCByte.class).withNoArguments().thenReturn(vcByte);
        int proxiValue = mPersonalAccountVehicleConfigManager.getProxiValue(CAN_NODE_35);
        Assert.assertEquals(DATA_VALUE_ZERO, proxiValue);
    }

    /**
     * @brief Method to test getVehicleModel
     */
    @Test
    public void test_getVehicleModelInvalid() throws Exception {
        vcByte.value = DATA_VALUE_TEN;
        PowerMockito.whenNew(VCByte.class).withNoArguments().thenReturn(vcByte);
        int countryCode = mPersonalAccountVehicleConfigManager.getVehicleModel();
        Assert.assertEquals(DATA_VALUE_TEN, countryCode);
    }

    /**
     * @brief Method to test getVehicleModel
     */
    @Test
    public void test_getVehicleModelToro() throws Exception {
        vcByte.value = DATA_VALUE_FIFTYTHREE;
        PowerMockito.whenNew(VCByte.class).withNoArguments().thenReturn(vcByte);
        int countryCode = mPersonalAccountVehicleConfigManager.getVehicleModel();
        Assert.assertEquals(DATA_VALUE_FIFTYTHREE, countryCode);
    }

    /**
     * @brief Method to test getVehicleModel
     */
    @Test
    public void test_getVehicleModelStrada() throws Exception {
        vcByte.value = DATA_VALUE_HUNDREDTWO;
        PowerMockito.whenNew(VCByte.class).withNoArguments().thenReturn(vcByte);
        int countryCode = mPersonalAccountVehicleConfigManager.getVehicleModel();
        Assert.assertEquals(DATA_VALUE_HUNDREDTWO, countryCode);
    }

    /**
     * @brief Method to test getVehicleModel
     */
    @Test
    public void test_getVehicleModelWL() throws Exception {
        vcByte.value = DATA_VALUE_HUNDREDONE;
        PowerMockito.whenNew(VCByte.class).withNoArguments().thenReturn(vcByte);
        int countryCode = mPersonalAccountVehicleConfigManager.getVehicleModel();
        Assert.assertEquals(DATA_VALUE_HUNDREDONE, countryCode);
    }

    /**
     * @brief Method to test getVehicleModelString
     */
    @Test
    public void test_getVehicleModelStringInvalid() throws Exception {
        vcString.value = "test";
        PowerMockito.whenNew(VCString.class).withNoArguments().thenReturn(vcString);
        int model = mPersonalAccountVehicleConfigManager.getVehicleModelString();
        Assert.assertEquals(DATA_VALUE_ZERO, model);
    }

    /**
     * @brief Method to test getVehicleModelString
     */
    @Test
    public void test_getVehicleModelStringToro() throws Exception {
        vcString.value = "Toro";
        PowerMockito.whenNew(VCString.class).withNoArguments().thenReturn(vcString);
        int model = mPersonalAccountVehicleConfigManager.getVehicleModelString();
        Assert.assertEquals(DATA_VALUE_ZERO, model);
    }

    /**
     * @brief Method to test getVehicleModelString
     */

    @Test
    public void test_getVehicleModelStringStrada() throws Exception {
        vcString.value = "Strada";
        PowerMockito.whenNew(VCString.class).withNoArguments().thenReturn(vcString);
        int model = mPersonalAccountVehicleConfigManager.getVehicleModelString();
        Assert.assertEquals(DATA_VALUE_ONE, model);
    }

    /**
     * @brief Method to test getVehicleModelString
     */
    @Test
    public void test_getVehicleModelStringBEV() throws Exception {
        vcString.value = "500BEV";
        PowerMockito.whenNew(VCString.class).withNoArguments().thenReturn(vcString);
        int model = mPersonalAccountVehicleConfigManager.getVehicleModelString();
        Assert.assertEquals(DATA_VALUE_TWELVE, model);
    }

    /**
     * @brief Method to test getVehicleModelString
     */
    @Test
    public void test_getVehicleModelStringWL() throws Exception {
        vcString.value = "G.Cherokee";
        PowerMockito.whenNew(VCString.class).withNoArguments().thenReturn(vcString);
        int model = mPersonalAccountVehicleConfigManager.getVehicleModelString();
        Assert.assertEquals(DATA_VALUE_THREE, model);
    }

    /**
     * @brief Method to test getVehicleModelString
     */
    @Test
    public void test_getVehicleModelStringTOROMCA() throws Exception {
        vcString.value = "ToroMCA";
        PowerMockito.whenNew(VCString.class).withNoArguments().thenReturn(vcString);
        int model = mPersonalAccountVehicleConfigManager.getVehicleModelString();
        Assert.assertEquals(DATA_VALUE_SIX, model);
    }

    /**
     * @brief Method to test getVehicleModelString
     */
    @Test
    public void test_getVehicleModelStringCompass() throws Exception {
        vcString.value = "Compass";
        PowerMockito.whenNew(VCString.class).withNoArguments().thenReturn(vcString);
        int model = mPersonalAccountVehicleConfigManager.getVehicleModelString();
        Assert.assertEquals(DATA_VALUE_FOUR, model);
    }


    /**
     * @brief Method to test getVehicleModelString
     */
    @Test
    public void test_getVehicleModelStringRenegade() throws Exception {
        vcString.value = "Renegade";
        PowerMockito.whenNew(VCString.class).withNoArguments().thenReturn(vcString);
        int model = mPersonalAccountVehicleConfigManager.getVehicleModelString();
        Assert.assertEquals(DATA_VALUE_FIVE, model);
    }

    /**
     * @brief Method to test getVehicleModelString
     */
    @Test
    public void test_getVehicleModelStringDucato() throws Exception {
        vcString.value = "250";
        PowerMockito.whenNew(VCString.class).withNoArguments().thenReturn(vcString);
        int model = mPersonalAccountVehicleConfigManager.getVehicleModelString();
        Assert.assertEquals(DATA_VALUE_EIGHT, model);
    }

    /**
     * @brief Method to test getVehicleModelString
     */
    @Test
    public void test_getVehicleModelStringArgox() throws Exception {
        vcString.value = "363";
        PowerMockito.whenNew(VCString.class).withNoArguments().thenReturn(vcString);
        int model = mPersonalAccountVehicleConfigManager.getVehicleModelString();
        Assert.assertEquals(DATA_VALUE_NINE, model);
    }

    /**
     * @brief Method to test getVehicleModelString
     */
    @Test
    public void test_getVehicleModelStringFastBack() throws Exception {
        vcString.value = "376";
        PowerMockito.whenNew(VCString.class).withNoArguments().thenReturn(vcString);
        int model = mPersonalAccountVehicleConfigManager.getVehicleModelString();
        Assert.assertEquals(DATA_VALUE_TEN, model);
    }

    /**
     * @brief Method to test getVehicleModelString
     */
    @Test
    public void test_getVehicleModelStringDT() throws Exception {
        vcString.value = "DT";
        PowerMockito.whenNew(VCString.class).withNoArguments().thenReturn(vcString);
        int model = mPersonalAccountVehicleConfigManager.getVehicleModelString();
        Assert.assertEquals(DATA_VALUE_ELEVEN, model);
    }

    /**
     * @brief Method to test getVehicleModelString
     */
    @Test
    public void test_getVehicleModelStringDS() throws Exception {
        vcString.value = "DS";
        PowerMockito.whenNew(VCString.class).withNoArguments().thenReturn(vcString);
        int model = mPersonalAccountVehicleConfigManager.getVehicleModelString();
        Assert.assertEquals(DATA_VALUE_TWELVE, model);
    }

    /**
     * @brief Method to test getVehicleModelString
     */
    @Test
    public void test_getVehicleModelStringDJ() throws Exception {
        vcString.value = "DJ/D2";
        PowerMockito.whenNew(VCString.class).withNoArguments().thenReturn(vcString);
        int model = mPersonalAccountVehicleConfigManager.getVehicleModelString();
        Assert.assertEquals(DATA_VALUE_THIRTEEN, model);
    }

    /**
     * @brief Method to test getVehicleModelString
     */
    @Test
    public void test_getVehicleModelStringRU() throws Exception {
        vcString.value = "RU";
        PowerMockito.whenNew(VCString.class).withNoArguments().thenReturn(vcString);
        int model = mPersonalAccountVehicleConfigManager.getVehicleModelString();
        Assert.assertEquals(DATA_VALUE_FORTEEN, model);
    }

    /**
     * @brief Method to test getVehicleModelString
     */
    @Test
    public void test_getVehicleModelStringPromaster() throws Exception {
        vcString.value = "637MCA";
        PowerMockito.whenNew(VCString.class).withNoArguments().thenReturn(vcString);
        int model = mPersonalAccountVehicleConfigManager.getVehicleModelString();
        Assert.assertEquals(DATA_VALUE_FIFTEEN, model);
    }

    /**
     * @brief Method to test getMemorySetRecallProxi
     * @throws Exception exception
     */
    @Test
    public void test_getMemorySetRecallProxi() throws Exception {
        vcByte.value = DATA_VALUE_ONE;
        PowerMockito.whenNew(VCByte.class).withNoArguments().thenReturn(vcByte);
        int memorySetRecallProxi = mPersonalAccountVehicleConfigManager.getMemorySetRecallProxi();
        Assert.assertEquals(DATA_VALUE_ONE, memorySetRecallProxi);
    }

    /**
     * @brief Method to test getProxiValue
     */
    @Test
    public void test_getProxiValue_else() throws Exception {
        when(VehicleConfigManager.getInstance()).thenReturn(null);
        mPersonalAccountVehicleConfigManager.getProxiValue(null);
    }

    /**
     * @brief Method to test getMemorySetRecallProxi
     */
    @Test
    public void test_getMemorySetRecallProxi_else() throws Exception {
        when(VehicleConfigManager.getInstance()).thenReturn(null);
        mPersonalAccountVehicleConfigManager.getMemorySetRecallProxi();
    }

    /**
     * @brief Method to test getVehicleModel
     */
    @Test
    public void test_getVehicleModel_else() throws Exception {
        when(VehicleConfigManager.getInstance()).thenReturn(null);
        mPersonalAccountVehicleConfigManager.getVehicleModel();
    }

    /**
     * @brief Method to test getVehicleModelString
     */
    @Test
    public void test_getVehicleModelString_else() throws Exception {
        when(VehicleConfigManager.getInstance()).thenReturn(null);
        mPersonalAccountVehicleConfigManager.getVehicleModelString();
    }

    /**
     * @brief Method to test getVehicleModelString exception
     */
    @Test
    public void test_getVehicleModelString_exception() throws Exception {
        String PROXI_VEHICLE_MODEL = "VEHICLE_MODEL";
        doThrow(NullPointerException.class).when(vehicleConfigManager).getString(PROXI_VEHICLE_MODEL,vcString);
        when(VehicleConfigManager.getInstance()).thenReturn(vehicleConfigManager);
        mPersonalAccountVehicleConfigManager.getVehicleModelString();
    }

    /**
     * @brief Method to test getCountryCode
     */
    @Test
    public void test_getCountryCode_else() throws Exception {
        when(VehicleConfigManager.getInstance()).thenReturn(null);
        mPersonalAccountVehicleConfigManager.getCountryCode();
    }

    /**
     * @brief Method to testgetModelYearProxy_else
     */
    @Test
    public void test_getModelYearProxy_else() throws Exception {
        when(VehicleConfigManager.getInstance()).thenReturn(null);
        mPersonalAccountVehicleConfigManager.getModelYearProxy();
    }

    /**
     * @brief Method to test getCanNode35 null
     */
    @Test
    public void test_getCanNode35_null() throws Exception {
        when(VehicleConfigManager.getInstance()).thenReturn(null);
        mPersonalAccountVehicleConfigManager.getCanNode35();
    }

    /**
     * @brief Method to test getCanNode35
     */
    @Test
    public void test_getCanNode35() throws Exception {
        when(VehicleConfigManager.getInstance()).thenReturn(vehicleConfigManager);
        mPersonalAccountVehicleConfigManager.getCanNode35();
    }


}
