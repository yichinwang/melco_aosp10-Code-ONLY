package com.mitsubishielectric.ahu.app.vehicle.domain.model.controls;

import com.mitsubishielectric.ahu.app.vehicle.common.components.VehicleControlsProperty;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.controls.ControlListItem;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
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

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;

import static org.powermock.api.mockito.PowerMockito.when;


@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, VehicleControlsPropertyPool.class})
public class VehicleControlsPropertyPoolTest {

    /**
     * Instance of LogUtility.
     */
    @Mock
    private LogUtility mLoggerInstance;

    /**
     * Instance of VehicleControlsPropertyPool.
     */
    private VehicleControlsPropertyPool mVehicleControlsPropertyPool;

    /**
     * list to store ControlListItems.
     */
    private ArrayList<ControlListItem> mControlListItems = new ArrayList<>();

    /**
     * @brief: Method to be called before a test case
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        when(LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID))
                .thenAnswer((Answer<LogUtility>) invocation -> mLoggerInstance);
        mVehicleControlsPropertyPool = VehicleControlsPropertyPool.getInstance();
        ControlListItem controlListItem = Mockito.mock(ControlListItem.class);
        mControlListItems.add(controlListItem);
        setPrivateField("mControlListItems", mControlListItems);
    }

    /**
     * @brief Private Method used to initialize the data members in VehicleControlsPropertyPool class.
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     */
    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mVehicleControlsPropertyPool.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mVehicleControlsPropertyPool, value);
    }

    /**
     * @brief Method for reflection of private method with parameter
     * @param name ; Name of method to be used reflection
     * @param parameterTypes ; Types of parameter in the method
     * @return Method ; reflection of the method
     * @throws Exception ; Handles unhandled exception
     */
    public Method setPrivateMethod(String name, Class<?>... parameterTypes) throws Exception {
        Method method = mVehicleControlsPropertyPool.getClass().getDeclaredMethod(name,parameterTypes);
        method.setAccessible(true);
        return method;
    }

    /**
     * @brief Method to test getInstance() method.
     */
    @Test
    public void test_getInstance() throws Exception {
        VehicleControlsPropertyPool result = VehicleControlsPropertyPool.getInstance();
        Assert.assertNotEquals(null, result);
    }

    /**
     * @brief Method to test getObservable() method.
     */
    @Test
    public void test_getObservable() throws Exception {
        VehicleControlsProperty result = mVehicleControlsPropertyPool.getObservable(0);
        Assert.assertEquals(null, result);
    }

    /**
     * @brief Method to test setVehicleControlsList() method.
     */
    @Test
    public void test_setVehicleControlsList() throws Exception {
        mVehicleControlsPropertyPool.setVehicleControlsList(Arrays
                .<ControlListItem>asList(new ControlListItem(0, 0, "drawableId",
                        "title", true, 0,true)));
    }

    /**
     * @brief Method to test setVehicleControlsList() method with controlsList null.
     */
    @Test
    public void test_setVehicleControlsList_controlsListNull() throws Exception {
        mVehicleControlsPropertyPool.setVehicleControlsList(null);
    }

    /**
     * @brief Method to test updatePropertyList() method.
     */
    @Test
    public void test_updatePropertyList() throws Exception {
        mVehicleControlsPropertyPool.updatePropertyList(0, 0);
    }

    /**
     * @brief Method to test updateThirdRowHeadRestEnableStatus() method.
     */
    @Test
    public void test_updateThirdRowHeadRestEnableStatus() {
        mVehicleControlsPropertyPool.updateThirdRowHeadRestEnableStatus(0, 0);
    }

    /**
     * @brief Method to test updateThirdRowHeadRestEnableStatus() method with status one.
     */
    @Test
    public void test_updateThirdRowHeadRestEnableStatus_withStatusOne() {
        mVehicleControlsPropertyPool.updateThirdRowHeadRestEnableStatus(0, 1);
    }

    /**
     * @brief Method to test updateThirdRowHeadSelectionStatus() method.
     */
    @Test
    public void test_updateThirdRowHeadSelectionStatus()  {
        mVehicleControlsPropertyPool.updateThirdRowHeadSelectionStatus(0, 0);
    }

    /**
     * @brief Method to test updatePowerSideStepEnableStatus() method.
     */
    @Test
    public void test_updatePowerSideStepEnableStatus()  {
        when(mControlListItems.get(0).getTitleKey()).thenReturn("controlTitle");
        mVehicleControlsPropertyPool.updatePowerSideStepEnableStatus(0, 0);
    }

    /**
     * @brief Method to test updatePowerSideStepItem() method.
     */
    @Test
    public void test_updatePowerSideStepItem()  {
        when(mControlListItems.get(0).getTitleKey()).thenReturn("controlTitle");
        mVehicleControlsPropertyPool.updatePowerSideStepItem(0, 8);
    }

    /**
     * @brief Method to test updateThirdRowHeadRestSelectionState() method.
     */
    @Test
    public void test_updateThirdRowHeadRestSelectionState()  {
        mVehicleControlsPropertyPool.updateThirdRowHeadRestSelectionState(0, 0);
    }

    /**
     * @brief Method to test setVehicleShortcutControlsList() method.
     */
    @Test
    public void test_setVehicleShortcutControlsList()  {
        mVehicleControlsPropertyPool.setVehicleShortcutControlsList(null);
    }

    /**
     * @brief Method to test getVehicleProperty() method.
     */
    @Test
    public void test_getVehicleProperty() throws Exception {
        int propertyType[] = {1394, 1393, 1428, 1402, 1428, 1403, 1391, 3053, 3643, 3135, 3136, 3137,
            3138, 3107, 3108 ,99,1326,3045,3096,3051,3077,3078,1409,1385,1386,1387,1388,1439,5,1408,4,3054,3151,3152,3150,3153,3128,1311};

        for (int i = 0; i < propertyType.length; i++) {
            setPrivateMethod("getVehicleProperty", int.class)
                    .invoke(mVehicleControlsPropertyPool, propertyType[i]);
        }
    }
}