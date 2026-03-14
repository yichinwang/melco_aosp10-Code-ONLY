package com.mitsubishielectric.ahu.app.personalaccount.presentation.view.adapter.infomenu;

import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountServiceInterfaceManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import static org.junit.Assert.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
public class InfoModelManagerTest {

    /**
     * Instance of InfoModelManager
     */
    private InfoModelManager infoModelManager;

    /**
     * @brief Method to be called before a test case
     */
    @Before
    public void setup() {
        infoModelManager = new InfoModelManager(PersonalAccountConstants.VehicleModel.G_CHEROKEE,
                CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR);
    }

    @After
    public void tearDown() {
        infoModelManager = null;
    }

    /**
     * @brief Method used to test getModels
     */
    @Test
    public void test_getModels() {
        infoModelManager = new InfoModelManager(PersonalAccountConstants.VehicleModel.G_CHEROKEE,
                CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR);
        assertNotNull(infoModelManager.getModels());
    }

    /**
     * Method used to test getModelsToroTest
     */
    @Test
    public void getModelsToroTest() {
        infoModelManager = new InfoModelManager(PersonalAccountConstants.VehicleModel.TORO,
                CommonControlConstants.ScreenSize.SEVEN_INCH);
        infoModelManager.getModels();
        assertNotNull(infoModelManager.getModels());
    }

    /**
     * Method used to check getOtherInfoModelTest
     * @throws NoSuchMethodException
     * @throws InvocationTargetException
     * @throws IllegalAccessException
     */
    @Test
    public void getOtherInfoModelTest() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        PersonalAccountServiceInterfaceManager mockPersonalAccountServiceInterfaceManager = mock(PersonalAccountServiceInterfaceManager.class);
        when(mockPersonalAccountServiceInterfaceManager.getCloudConnectionStatus()).thenReturn(true);
        Method method = infoModelManager.getClass().getDeclaredMethod("getOtherInfoModel");
        method.setAccessible(true);
        method.invoke(infoModelManager);
    }

    /**
     * Method used to check getToroInfoModelTest
     * @throws NoSuchMethodException
     * @throws InvocationTargetException
     * @throws IllegalAccessException
     */
    @Test
    public void getToroInfoModelTest() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        Method method = infoModelManager.getClass().getDeclaredMethod("getToroInfoModel");
        method.setAccessible(true);
        method.invoke(infoModelManager);
    }

    /**
     * Method used to check getMemorySeatInfoTest
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     * @throws NoSuchMethodException
     * @throws InvocationTargetException
     */
    @Test
    public void getMemorySeatInfoTest() throws NoSuchFieldException, IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        Field field = infoModelManager.getClass().getDeclaredField("mScreenSize");
        field.setAccessible(true);
        field.set(infoModelManager, CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR);
        Method method = infoModelManager.getClass().getDeclaredMethod("getMemorySeatInfo");
        method.setAccessible(true);
        method.invoke(infoModelManager);
    }

    /**
     * Method used to check getScreenCustomInfoTest
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     * @throws NoSuchMethodException
     * @throws InvocationTargetException
     */
    @Test
    public void getScreenCustomInfoTest() throws NoSuchFieldException, IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        Field field = infoModelManager.getClass().getDeclaredField("mScreenSize");
        field.setAccessible(true);
        field.set(infoModelManager, CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR);
        Method method = infoModelManager.getClass().getDeclaredMethod("getScreenCustomInfo");
        method.setAccessible(true);
        method.invoke(infoModelManager);
    }

    /**
     * Method used to getAppsInfoTest
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     * @throws NoSuchMethodException
     * @throws InvocationTargetException
     */
    @Test
    public void getAppsInfoTest() throws NoSuchFieldException, IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        Field field = infoModelManager.getClass().getDeclaredField("mScreenSize");
        field.setAccessible(true);
        field.set(infoModelManager, CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR);
        Method method = infoModelManager.getClass().getDeclaredMethod("getAppsInfo");
        method.setAccessible(true);
        method.invoke(infoModelManager);
    }

    /**
     * Method used to check getNavigationInfoTest
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     * @throws NoSuchMethodException
     * @throws InvocationTargetException
     */
    @Test
    public void getNavigationInfoTest() throws NoSuchFieldException, IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        Field field = infoModelManager.getClass().getDeclaredField("mScreenSize");
        field.setAccessible(true);
        field.set(infoModelManager, CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR);
        Method method = infoModelManager.getClass().getDeclaredMethod("getNavigationInfo");
        method.setAccessible(true);
        method.invoke(infoModelManager);
    }

    /**
     * Method used to test getConnectedProfileInfo
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     * @throws NoSuchMethodException
     * @throws InvocationTargetException
     */
    @Test
    public void test_getConnectedProfileInfo() throws NoSuchFieldException, IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        Field field = infoModelManager.getClass().getDeclaredField("mScreenSize");
        field.setAccessible(true);
        field.set(infoModelManager, CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR);
        Method method = infoModelManager.getClass().getDeclaredMethod("getConnectedProfileInfo");
        method.setAccessible(true);
        method.invoke(infoModelManager);
    }
}