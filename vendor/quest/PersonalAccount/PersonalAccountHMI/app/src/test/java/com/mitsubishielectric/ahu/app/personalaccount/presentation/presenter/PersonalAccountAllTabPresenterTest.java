/**
 * @file       PersonalAccountAllTabPresenterTest.java
 * @brief      test case for PersonalAccountAllTabPresenter.class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Vishnu Muraleedharan
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter;

import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountAllTabModel;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.view.IPersonalAccountAllProfileTabView;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.view
        .PersonalAccountAllTabFragment;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.runners.MockitoJUnitRunner;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.atMost;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


/**
 * @brief test case for PersonalAccountAllTabPresenter.class
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest(LogUtility.class)
public class PersonalAccountAllTabPresenterTest {

    /**
     * variable to store mock object of PersonalAccountAllTabPresenter.
     */
    @InjectMocks
    private PersonalAccountAllTabPresenter mPersonalAccountAllTabPresenter;

    /**
     * variable to store mock object of PersonalAccountAllTabFragment.
     */
    @Mock
    private PersonalAccountAllTabFragment mPersonalAccountAllTabFragment;

    /**
     * variable to store mock object of PersonalAccountData ArrayList.
     */
    @Mock
    private ArrayList<PersonalAccountData> mPersonalAccountDataList;

    /**
     * variable to store mock object of PersonalAccountAllTabModel.
     */
    @Mock
    private PersonalAccountAllTabModel mPersonalAccountAllTabModel;

    @Mock
    private IPersonalAccountAllProfileTabView mProfileAllTabView;

    /**
     * @brief Method to be called before a test case
     */
    @Before
    public void setup() {
        mPersonalAccountAllTabPresenter = new PersonalAccountAllTabPresenter(mPersonalAccountAllTabFragment);
    }

    /**
     * @brief method to test loadAllAccountView() with PersonalAccountDataList not null.
     */
    @Test
    public void test_loadAllAccountView_AccountListNotNull() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountAllTabPresenter.getClass()
                .getDeclaredField("mProfileAllTabModel");
        field.setAccessible(true);
        field.set(mPersonalAccountAllTabPresenter, mPersonalAccountAllTabModel);
        PersonalAccountData profile1 = Mockito.mock(PersonalAccountData.class);
        PersonalAccountData profile2 = Mockito.mock(PersonalAccountData.class);
        PersonalAccountData profile3 = Mockito.mock(PersonalAccountData.class);
        PersonalAccountData profile4 = Mockito.mock(PersonalAccountData.class);
        PersonalAccountData profile5 = Mockito.mock(PersonalAccountData.class);
        mPersonalAccountDataList.add(profile1);
        mPersonalAccountDataList.add(profile2);
        mPersonalAccountDataList.add(profile3);
        mPersonalAccountDataList.add(profile4);
        mPersonalAccountDataList.add(profile5);
        when(mPersonalAccountAllTabModel.getAllAccounts()).thenReturn(mPersonalAccountDataList);
        mPersonalAccountAllTabPresenter.loadAllProfileView();

    }

    /**
     * @brief method to test loadAllAccountView() with PersonalAccountDataList null.
     */
    @Test
    public void test_loadAllAccountView_ProfileListNull() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountAllTabPresenter.getClass()
                .getDeclaredField("mProfileAllTabModel");
        field.setAccessible(true);
        field.set(mPersonalAccountAllTabPresenter, mPersonalAccountAllTabModel);
        when(mPersonalAccountAllTabModel.getAllAccounts())
                .thenReturn(null);
        mPersonalAccountAllTabPresenter.loadAllProfileView();

    }

    /**
     * @brief method to test loadAllAccountView() with judgment state restricted.
     */
    @Test
    public void test_loadAllAccountView_WithJudgmentStateRestricted() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException {
        int mAllProfileCount = 10;
        int mDistractionStatus = 0;
        Field field2 = mPersonalAccountAllTabPresenter.getClass()
                .getDeclaredField("mAllProfileCount");
        field2.setAccessible(true);
        field2.set(mPersonalAccountAllTabPresenter, mAllProfileCount);
        Field field3 = mPersonalAccountAllTabPresenter.getClass()
                .getDeclaredField("mDistractionStatus");
        field3.setAccessible(true);
        field3.set(mPersonalAccountAllTabPresenter, mDistractionStatus);
        Method method = mPersonalAccountAllTabPresenter.getClass()
                .getDeclaredMethod("loadAllProfileView");
        method.setAccessible(true);
        verify(mPersonalAccountAllTabFragment, times(0))
                .enableRestrictionMode();
    }

    /**
     * @brief method to test loadAllAccountView() with greater than maximum profiles.
     */
    @Test
    public void test_loadAllAccountView_WithGreaterThanMaximumProfile() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {

        Field field2 = mPersonalAccountAllTabPresenter.getClass()
                .getDeclaredField("mAllProfileCount");
        field2.setAccessible(true);
        PersonalAccountData personalAccountData1 = Mockito.mock(PersonalAccountData.class);
        PersonalAccountData personalAccountData2 = Mockito.mock(PersonalAccountData.class);
        PersonalAccountData personalAccountData3 = Mockito.mock(PersonalAccountData.class);
        PersonalAccountData personalAccountData4 = Mockito.mock(PersonalAccountData.class);
        PersonalAccountData personalAccountData5 = Mockito.mock(PersonalAccountData.class);
        PersonalAccountData personalAccountData6 = Mockito.mock(PersonalAccountData.class);
        PersonalAccountData personalAccountData7 = Mockito.mock(PersonalAccountData.class);
        ArrayList<PersonalAccountData> arrayList = new ArrayList<>();
        arrayList.add(personalAccountData1);
        arrayList.add(personalAccountData2);
        arrayList.add(personalAccountData3);
        arrayList.add(personalAccountData4);
        arrayList.add(personalAccountData5);
        arrayList.add(personalAccountData6);
        arrayList.add(personalAccountData7);
        int mAllProfileCount = arrayList.size();
        field2.set(mPersonalAccountAllTabPresenter, mAllProfileCount);
        Field field = mPersonalAccountAllTabPresenter.getClass()
                .getDeclaredField("mProfileAllTabModel");
        field.setAccessible(true);
        field.set(mPersonalAccountAllTabPresenter, mPersonalAccountAllTabModel);
        when(mPersonalAccountAllTabModel.getAllAccounts())
                .thenReturn(arrayList);
        int mDistractionStatus = 1;
        Field field3 = mPersonalAccountAllTabPresenter.getClass()
                .getDeclaredField("mDistractionStatus");
        field3.setAccessible(true);
        field3.set(mPersonalAccountAllTabPresenter, mDistractionStatus);

        Field field4 = mPersonalAccountAllTabPresenter.getClass()
                .getDeclaredField("mProfileAllTabView");
        field4.setAccessible(true);
        field4.set(mPersonalAccountAllTabPresenter, mProfileAllTabView);

        Method method = mPersonalAccountAllTabPresenter.getClass()
                .getDeclaredMethod("loadAllProfileView");
        method.setAccessible(true);
        method.invoke(mPersonalAccountAllTabPresenter);


        mPersonalAccountAllTabPresenter.loadAllProfileView();
    }

    /**
     * @brief method to test switchAccount() with Profile.
     */
    @Test
    public void test_switchAccount_WithAccountName() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountAllTabPresenter.getClass()
                .getDeclaredField("mProfileAllTabModel");
        field.setAccessible(true);
        field.set(mPersonalAccountAllTabPresenter, mPersonalAccountAllTabModel);
        when(mPersonalAccountAllTabModel.switchAccount(2))
                .thenReturn(PersonalAccountConstants.OperationStatus.SUCCESS);
        mPersonalAccountAllTabPresenter.switchAccount(2);
        verify(mPersonalAccountAllTabFragment, times(1))
                .onProfileSwitchCompleted();
    }

    /**
     * @brief method to test switchAccount() with null profile.
     */
    @Test
    public void test_switchAccount_with_NoAccountName() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountAllTabPresenter.getClass()
                .getDeclaredField("mProfileAllTabModel");
        field.setAccessible(true);
        field.set(mPersonalAccountAllTabPresenter, mPersonalAccountAllTabModel);
        when(mPersonalAccountAllTabModel.switchAccount(2))
                .thenReturn(PersonalAccountConstants.OperationStatus.FAILURE);
        mPersonalAccountAllTabPresenter.switchAccount(2);
        verify(mPersonalAccountAllTabFragment, times(0))
                .onProfileSwitchCompleted();

    }

    /**
     * @brief method to test setProfileOrder with List of Profile Name in order as input
     */
    @Test
    public void test_setProfileOrder_WithProfile() throws NoSuchFieldException,
            IllegalAccessException {
        List<String> profileOrderTest = Arrays.asList("Driver2", "Driver1", "Driver3");
        Field field = mPersonalAccountAllTabPresenter.getClass()
                .getDeclaredField("mProfileAllTabModel");
        field.setAccessible(true);
        field.set(mPersonalAccountAllTabPresenter, mPersonalAccountAllTabModel);
        when(mPersonalAccountAllTabModel.setProfileOrder(profileOrderTest))
                .thenReturn(PersonalAccountConstants.OperationStatus.SUCCESS);
        mPersonalAccountAllTabPresenter.setProfileOrder(profileOrderTest);
    }

    /**
     * @brief method to test setProfileOrder with null Profile List
     */
    @Test
    public void test_setProfileOrder_WithNoProfileOrder() throws NoSuchFieldException,
            IllegalAccessException {
        List<String> profileOrderTest = new ArrayList<>();
        Field field = mPersonalAccountAllTabPresenter.getClass()
                .getDeclaredField("mProfileAllTabModel");
        field.setAccessible(true);
        field.set(mPersonalAccountAllTabPresenter, mPersonalAccountAllTabModel);
        when(mPersonalAccountAllTabModel.setProfileOrder(profileOrderTest))
                .thenReturn(PersonalAccountConstants.OperationStatus.FAILURE);
        mPersonalAccountAllTabPresenter.setProfileOrder(profileOrderTest);
    }

    /**
     * @brief test case for method setProfileOrder with invalid profile order list.
     */
    @Test
    public void test_setProfileOrder_WithInvalidProfileOrder() throws NoSuchFieldException,
            IllegalAccessException {
        List<String> profileOrderTest = Arrays.asList("Driver2", " ", "Driver3");
        Field field = mPersonalAccountAllTabPresenter.getClass()
                .getDeclaredField("mProfileAllTabModel");
        field.setAccessible(true);
        field.set(mPersonalAccountAllTabPresenter, mPersonalAccountAllTabModel);
        when(mPersonalAccountAllTabModel.setProfileOrder(profileOrderTest))
                .thenReturn(PersonalAccountConstants.OperationStatus.FAILURE);
        mPersonalAccountAllTabPresenter.setProfileOrder(profileOrderTest);
    }

    /**
     * @brief method to test getDriverDistractionStatus() not restricted.
     */
    @Test
    public void test_getDriverDistractionStatus_NotRestricted() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountAllTabPresenter.getClass()
                .getDeclaredField("mProfileAllTabModel");
        field.setAccessible(true);
        field.set(mPersonalAccountAllTabPresenter, mPersonalAccountAllTabModel);
        mPersonalAccountAllTabPresenter.getDriverDistractionStatus();
        verify(mPersonalAccountAllTabModel, times(1)).getDriverDistractionStatus();
    }

    /**
     * @brief method to test getDriverDistractionStatus() with judgment type 3.
     */
    @Test
    public void test_getDriverDistractionStatus_WithJudgmentType3() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountAllTabPresenter.getClass()
                .getDeclaredField("mProfileAllTabModel");
        field.setAccessible(true);
        field.set(mPersonalAccountAllTabPresenter, mPersonalAccountAllTabModel);
        mPersonalAccountAllTabPresenter.getDriverDistractionStatus();
        verify(mPersonalAccountAllTabModel, times(1))
                .getDriverDistractionStatus();

    }

    /**
     * @brief method to test startObserving() true.
     */
    @Test
    public void test_startObserving_True() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountAllTabPresenter.getClass()
                .getDeclaredField("mProfileAllTabModel");
        field.setAccessible(true);
        field.set(mPersonalAccountAllTabPresenter, mPersonalAccountAllTabModel);
        mPersonalAccountAllTabPresenter.startObserving();
        verify(mPersonalAccountAllTabModel, times(1))
                .startObserving();

    }

    /**
     * @brief method to test startObserving() false.
     */
    @Test
    public void test_startObserving_False() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountAllTabPresenter.getClass()
                .getDeclaredField("mProfileAllTabModel");
        field.setAccessible(true);
        field.set(mPersonalAccountAllTabPresenter, mPersonalAccountAllTabModel);
        mPersonalAccountAllTabPresenter.startObserving();
        verify(mPersonalAccountAllTabModel, times(1))
                .startObserving();
    }

    /**
     * @brief method to test stopObserving() true.
     */
    @Test
    public void test_stopObserving_True() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountAllTabPresenter.getClass()
                .getDeclaredField("mProfileAllTabModel");
        field.setAccessible(true);
        field.set(mPersonalAccountAllTabPresenter, mPersonalAccountAllTabModel);
        mPersonalAccountAllTabPresenter.stopObserving();
        verify(mPersonalAccountAllTabModel, times(1))
                .stopObserving();
    }

    /**
     * @brief method to test stopObserving() false.
     */
    @Test
    public void test_stopObserving_False() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountAllTabPresenter.getClass()
                .getDeclaredField("mProfileAllTabModel");
        field.setAccessible(true);
        field.set(mPersonalAccountAllTabPresenter, mPersonalAccountAllTabModel);
        mPersonalAccountAllTabPresenter.stopObserving();
        verify(mPersonalAccountAllTabModel, times(1))
                .stopObserving();
    }

    /**
     * @brief method to test onDistractionStatusChanged().
     */
    @Test
    public void test_onDistractionStatusChanged() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        Field field = mPersonalAccountAllTabPresenter.getClass()
                .getDeclaredField("mProfileAllTabModel");
        field.setAccessible(true);
        field.set(mPersonalAccountAllTabPresenter, mPersonalAccountAllTabModel);

        mPersonalAccountAllTabPresenter.getDriverDistractionStatus();
        int status = mPersonalAccountAllTabModel.getDriverDistractionStatus();
        mPersonalAccountAllTabPresenter.onDistractionStatusChanged(status);
        Method method = mPersonalAccountAllTabPresenter.getClass()
                .getDeclaredMethod("notifyDistractionStatus", int.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountAllTabPresenter, status);
        verify(mPersonalAccountAllTabFragment, atMost(1))
                .enableRestrictionMode();
    }

    /**
     * @brief method to test notifyDistractionStatus() with minimum profiles.
     */
    @Test
    public void test_notifyDistractionStatus_WithMinimumProfile() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        Field field = mPersonalAccountAllTabPresenter.getClass()
                .getDeclaredField("mProfileAllTabModel");
        field.setAccessible(true);
        field.set(mPersonalAccountAllTabPresenter, mPersonalAccountAllTabModel);
        mPersonalAccountAllTabPresenter.getDriverDistractionStatus();
        int status = mPersonalAccountAllTabModel.getDriverDistractionStatus();
        mPersonalAccountAllTabPresenter.onDistractionStatusChanged(status);
        Method method = mPersonalAccountAllTabPresenter.getClass()
                .getDeclaredMethod("notifyDistractionStatus", int.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountAllTabPresenter, status);
        verify(mPersonalAccountAllTabFragment, atMost(1))
                .enableRestrictionMode();

    }

    /**
     * @brief method to test notifyDistractionStatus() with maximum profiles.
     */
    @Test
    public void test_notifyDistractionStatus_WithMaximumProfile() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        Field field = mPersonalAccountAllTabPresenter.getClass()
                .getDeclaredField("mProfileAllTabModel");
        field.setAccessible(true);
        field.set(mPersonalAccountAllTabPresenter, mPersonalAccountAllTabModel);
        mPersonalAccountAllTabPresenter.getDriverDistractionStatus();
        int status = mPersonalAccountAllTabModel.getDriverDistractionStatus();
        mPersonalAccountAllTabPresenter.onDistractionStatusChanged(status);
        int mAllProfileCount = 6;
        Field field2 = mPersonalAccountAllTabPresenter.getClass()
                .getDeclaredField("mAllProfileCount");
        field2.setAccessible(true);
        field2.set(mPersonalAccountAllTabPresenter, mAllProfileCount);
        Method method = mPersonalAccountAllTabPresenter.getClass()
                .getDeclaredMethod("notifyDistractionStatus", int.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountAllTabPresenter, status);
        verify(mPersonalAccountAllTabFragment, times(0))
                .enableRestrictionMode();
    }

    /**
     * @brief method to test notifyDistraction
     * @throws NoSuchMethodException
     * @throws InvocationTargetException
     * @throws IllegalAccessException
     */
    @Test
    public void test_notifyDistraction() throws NoSuchMethodException, InvocationTargetException,
            IllegalAccessException {
        Method method = mPersonalAccountAllTabPresenter.getClass()
                .getDeclaredMethod("notifyDistractionStatus", int.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountAllTabPresenter, 1);
    }

    /**
     * @brief Method to test play bonk tone
     */
    @Test
    public void test_playBonkTone() throws NoSuchFieldException, IllegalAccessException {
        Field field2 = mPersonalAccountAllTabPresenter.getClass()
                .getDeclaredField("mProfileAllTabModel");
        field2.setAccessible(true);
        field2.set(mPersonalAccountAllTabPresenter, mPersonalAccountAllTabModel);
        mPersonalAccountAllTabPresenter.playBonkTone();
    }


    /**
     * @brief Method to test get vehicle model
     */
    @Test
    public void test_getVehicleModel() throws NoSuchFieldException, IllegalAccessException {
        Field field2 = mPersonalAccountAllTabPresenter.getClass()
                .getDeclaredField("mProfileAllTabModel");
        field2.setAccessible(true);
        field2.set(mPersonalAccountAllTabPresenter, mPersonalAccountAllTabModel);
        mPersonalAccountAllTabPresenter.getVehicleModel();
    }

    /**
     * @brief Method to test getValetModeStatus
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     */
    @Test
    public void test_getValetModeStatus() throws NoSuchFieldException, IllegalAccessException {
        Field field2 = mPersonalAccountAllTabPresenter.getClass()
                .getDeclaredField("mProfileAllTabModel");
        field2.setAccessible(true);
        field2.set(mPersonalAccountAllTabPresenter, mPersonalAccountAllTabModel);
        mPersonalAccountAllTabPresenter.getValetModeStatus();
    }

    /**
     * @brief Method to test getCloudConnectionStatus
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     */
    @Test
    public void test_getCloudConnectionStatus() throws NoSuchFieldException, IllegalAccessException {
        Field field2 = mPersonalAccountAllTabPresenter.getClass()
                .getDeclaredField("mProfileAllTabModel");
        field2.setAccessible(true);
        field2.set(mPersonalAccountAllTabPresenter, mPersonalAccountAllTabModel);
        mPersonalAccountAllTabPresenter.getCloudConnectionStatus();
    }

    /**
     * @brief Method to test getAccountSwitchStatus
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     */
    @Test
    public void test_getAccountSwitchStatus() throws NoSuchFieldException, IllegalAccessException {
        Field field2 = mPersonalAccountAllTabPresenter.getClass()
                .getDeclaredField("mProfileAllTabModel");
        field2.setAccessible(true);
        field2.set(mPersonalAccountAllTabPresenter, mPersonalAccountAllTabModel);
        mPersonalAccountAllTabPresenter.getAccountSwitchStatus();
    }

    /**
     * @brief Method to test setRestrictionStatus
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     */
    @Test
    public void test_setRestrictionStatus() throws NoSuchFieldException, IllegalAccessException {
        Field field2 = mPersonalAccountAllTabPresenter.getClass()
                .getDeclaredField("mProfileAllTabModel");
        field2.setAccessible(true);
        field2.set(mPersonalAccountAllTabPresenter, mPersonalAccountAllTabModel);
        mPersonalAccountAllTabPresenter.setRestrictionStatus(true);
    }

    /**
     * @brief Method to test getCurrentCpaAccountName
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     */
    @Test
    public void test_getCurrentCpaAccountName() throws NoSuchFieldException, IllegalAccessException {
        Field field2 = mPersonalAccountAllTabPresenter.getClass()
                .getDeclaredField("mProfileAllTabModel");
        field2.setAccessible(true);
        field2.set(mPersonalAccountAllTabPresenter, mPersonalAccountAllTabModel);
        mPersonalAccountAllTabPresenter.getCurrentCpaAccountName();
    }


    /**
     * @brief Method to test getRestrictionStatus
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     */
    @Test
    public void test_getRestrictionStatus() throws NoSuchFieldException, IllegalAccessException {
        Field field2 = mPersonalAccountAllTabPresenter.getClass()
                .getDeclaredField("mProfileAllTabModel");
        field2.setAccessible(true);
        field2.set(mPersonalAccountAllTabPresenter, mPersonalAccountAllTabModel);
        mPersonalAccountAllTabPresenter.getRestrictionStatus();
    }

    /**
     * @brief Method to test getTopActivity
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     */
    @Test
    public void test_getTopActivity() throws NoSuchFieldException, IllegalAccessException {
        Field field2 = mPersonalAccountAllTabPresenter.getClass()
                .getDeclaredField("mProfileAllTabModel");
        field2.setAccessible(true);
        field2.set(mPersonalAccountAllTabPresenter, mPersonalAccountAllTabModel);
        mPersonalAccountAllTabPresenter.getTopActivity();
    }

    /**
     * @brief Method to test setHardKeyMemorySeatToAccount
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     */
    @Test
    public void test_setHardKeyMemorySeatToAccount() throws NoSuchFieldException, IllegalAccessException {
        Field field2 = mPersonalAccountAllTabPresenter.getClass()
                .getDeclaredField("mProfileAllTabModel");
        field2.setAccessible(true);
        field2.set(mPersonalAccountAllTabPresenter, mPersonalAccountAllTabModel);
        mPersonalAccountAllTabPresenter.setHardKeyMemorySeatToAccount(1, 1);
    }

    /**
     * @brief Method to test isMemorySeatAvailable
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     */
    @Test
    public void test_isMemorySeatAvailable() throws NoSuchFieldException, IllegalAccessException {
        Field field2 = mPersonalAccountAllTabPresenter.getClass()
                .getDeclaredField("mProfileAllTabModel");
        field2.setAccessible(true);
        field2.set(mPersonalAccountAllTabPresenter, mPersonalAccountAllTabModel);
        mPersonalAccountAllTabPresenter.isMemorySeatAvailable();
    }

    /**
     * @brief Method to test setLastActiveProfileScreen
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     */
    @Test
    public void test_setLastActiveProfileScreen() throws NoSuchFieldException, IllegalAccessException {
        Field field2 = mPersonalAccountAllTabPresenter.getClass()
                .getDeclaredField("mProfileAllTabModel");
        field2.setAccessible(true);
        field2.set(mPersonalAccountAllTabPresenter, mPersonalAccountAllTabModel);
        mPersonalAccountAllTabPresenter.setLastActiveProfileScreen(1);
    }

    /**
     * @brief Method to test updateProfileViewWithMemorySeat
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     */
    @Test
    public void test_updateProfileViewWithMemorySeat() throws NoSuchFieldException, IllegalAccessException {
        Field field2 = mPersonalAccountAllTabPresenter.getClass()
                .getDeclaredField("mProfileAllTabView");
        field2.setAccessible(true);
        field2.set(mPersonalAccountAllTabPresenter, mProfileAllTabView);
        mPersonalAccountAllTabPresenter.updateProfileViewWithMemorySeat();
    }

    /**
     * @brief Method to test onIgnOffEvent
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     */
    @Test
    public void test_onIgnOffEvent() throws NoSuchFieldException, IllegalAccessException {
        Field field2 = mPersonalAccountAllTabPresenter.getClass()
                .getDeclaredField("mProfileAllTabView");
        field2.setAccessible(true);
        field2.set(mPersonalAccountAllTabPresenter, mProfileAllTabView);
        mPersonalAccountAllTabPresenter.onIgnOffEvent();
    }

    /**
     * @brief Method to test onValetModeStatusChanged
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     */
    @Test
    public void test_onValetModeStatusChanged() throws NoSuchFieldException, IllegalAccessException {
        Field field2 = mPersonalAccountAllTabPresenter.getClass()
                .getDeclaredField("mProfileAllTabView");
        field2.setAccessible(true);
        field2.set(mPersonalAccountAllTabPresenter, mProfileAllTabView);
        mPersonalAccountAllTabPresenter.onValetModeStatusChanged(1);
    }
}



