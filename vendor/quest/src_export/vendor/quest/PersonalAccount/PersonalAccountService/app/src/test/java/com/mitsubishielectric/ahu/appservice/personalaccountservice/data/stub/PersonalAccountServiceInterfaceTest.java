/**
 * @file PersonalAccountServiceInterfaceTest.java
 * @brief test case for PersonalAccountServiceInterface.class
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED.
 * @author Vishnu Muraleedharan.
 */

package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.stub;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.externalinputkey.ExternalInputKeyServiceManager;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.personalaccount.PersonalAccountManager;

import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.vehiclefunction.VehicleSettingManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountData;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAvatarData;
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

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.AVR;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_FOUR;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_INVALIDACATAR;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_KEEP_CURRENT;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_ONE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_THREE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_TWO;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_TWOFIFTYFIVE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_ZERO;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.PROFILE_SWITCH_DELAY;
import static junit.framework.Assert.assertEquals;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @brief test case for PersonalAccountServiceInterface.class
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({PersonalAccountServiceInterface.class
        , ExternalInputKeyServiceManager.class, LogUtility.class
        , ExternalInputKeyManager.class
        , PersonalAccountManager.class})
public class PersonalAccountServiceInterfaceTest {

    /**
     * instance of PersonalAccountServiceInterface
     */
    @InjectMocks
    private PersonalAccountServiceInterface mPersonalAccountServiceInterface;

    /**
     * instance of AccountList
     */
    @Mock
    private List<String> mAccountList;

    /**
     * instance of PersonalAccountManager
     */
    @Mock
    private PersonalAccountManager mPersonalAccountManagerInstance;

    /**
     * instance of ExternalInputKeyServiceManager
     */
    @Mock
    ExternalInputKeyServiceManager externalInputKeyServiceManager;

    /**
     * instance of ExternalInputKeyManager
     */
    @Mock
    ExternalInputKeyManager externalInputKeyManager;

    /**
     * instance of PersonalAccountData
     */
    @Mock
    private PersonalAccountData mPersonalAccountData;

    /**
     * instance of PersonalAccountDataList
     */
    @Mock
    private List<PersonalAccountData> mPersonalAccountDataList;

    /**
     * instance of PersonalAccountData
     */
    @Mock
    List<PersonalAccountData> personalAccountDataList;

    /**
     * instance of Context
     */
    @Mock
    Context context;

    /**
     * instance of SharedPreferences
     */
    @Mock
    SharedPreferences mSharedPreferences;

    /**
     * instance of LogUtility
     */
    @Mock
    private LogUtility mLogUtility;

    /**
     * @brief method to run before all test methods.
     */
    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(PersonalAccountManager.class);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(ExternalInputKeyManager.class);
        PowerMockito.mockStatic(ExternalInputKeyServiceManager.class);
        when(PersonalAccountManager.getAccountManagerInstance()).thenReturn(mPersonalAccountManagerInstance);
        when(ExternalInputKeyServiceManager.getInstance()).thenReturn(externalInputKeyServiceManager);
        when(ExternalInputKeyManager.getInstance()).thenReturn(externalInputKeyManager);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.PA_SRV_FUNCTION_ID)).thenReturn(mLogUtility);
        PowerMockito.when(context.getSharedPreferences(anyString(), anyInt())).thenReturn(mSharedPreferences);
        mPersonalAccountServiceInterface = new PersonalAccountServiceInterface();
    }


    /**
     * @brief Test case to check getAllAccounts() method with AccountDataList
     */
    @Test
    public void test_getAllAccounts_WithAccountDataList() {
        when(mPersonalAccountManagerInstance
                .getAllAccounts()).thenReturn(mPersonalAccountDataList);
        mPersonalAccountServiceInterface.getAllAccounts();
    }

    /**
     * @brief Test case to check getAvailableAvatar() with avatarList
     */
    @Test
    public void test_getAvailableAvatar_SuccessWithAvatarPresentInList() throws NoSuchFieldException
            , IllegalAccessException {
        List<PersonalAvatarData> avatarList = new ArrayList<>();
        Field field = mPersonalAccountServiceInterface.getClass()
                .getDeclaredField("mPersonalAccountManagerInstance");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterface, mPersonalAccountManagerInstance);
        when(mPersonalAccountManagerInstance.getAvailableAvatars()).thenReturn(avatarList);
        Assert.assertNotNull(mPersonalAccountServiceInterface
                .getAvailableAvatars());
    }

    /**
     * @brief Test case to check addAccount() method On Operation Status Failure
     */
    @Test
    public void test_addAccount_OperationStatusFailure() throws NoSuchFieldException,
            IllegalAccessException {
        String accountName = "Driver_1";
        int avatar = DATA_VALUE_ONE;
        int keepCurrent = DATA_VALUE_ZERO;
        Field field = mPersonalAccountServiceInterface.getClass()
                .getDeclaredField("mPersonalAccountManagerInstance");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterface, mPersonalAccountManagerInstance);
        when(mPersonalAccountManagerInstance.addAccount(accountName, avatar, keepCurrent))
                .thenReturn(PersonalAccountConstants.OperationStatus.FAILURE);
        assertEquals(PersonalAccountConstants.OperationStatus.FAILURE, mPersonalAccountServiceInterface
                .addAccount(accountName, avatar, keepCurrent));
    }

    /**
     * @brief Test case to check addAccount() method On Operation Status Success
     */
    @Test
    public void test_addAccount_OperationStatusSuccess() throws NoSuchFieldException,
            IllegalAccessException {
        String accountName = "Driver_1";
        int avatar = DATA_VALUE_ONE;
        int keepCurrent = DATA_VALUE_ZERO;
        Field field = mPersonalAccountServiceInterface.getClass()
                .getDeclaredField("mPersonalAccountManagerInstance");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterface, mPersonalAccountManagerInstance);
        when(mPersonalAccountManagerInstance.addAccount(accountName, avatar, keepCurrent))
                .thenReturn(PersonalAccountConstants.OperationStatus.SUCCESS);
        assertEquals(PersonalAccountConstants.OperationStatus.SUCCESS, mPersonalAccountServiceInterface
                .addAccount(accountName, avatar, keepCurrent));
    }

    /**
     * @brief Test case to check addAccount() On Operation Status Failure with invalid avatar id
     */
    @Test
    public void test_addAccount_OperationStatusFailureWithInvalidAvatarId()
            throws NoSuchFieldException, IllegalAccessException {
        String accountName = "Driver_1";
        int avatar = AVR;
        int keepCurrent = DATA_VALUE_ZERO;
        Field field = mPersonalAccountServiceInterface.getClass()
                .getDeclaredField("mPersonalAccountManagerInstance");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterface, mPersonalAccountManagerInstance);
        when(mPersonalAccountManagerInstance.addAccount(accountName, avatar, keepCurrent))
                .thenReturn(PersonalAccountConstants.OperationStatus.FAILURE);
        assertEquals(PersonalAccountConstants.OperationStatus.FAILURE, mPersonalAccountServiceInterface
                .addAccount(accountName, avatar, keepCurrent));
    }

    /**
     * @brief Test case to check addAccount() On Operation Status Failure with
     * invalid keep current value
     */
    @Test
    public void test_addAccount_OperationStatusFailureWithInvalidKeepCurrentValue()
            throws NoSuchFieldException, IllegalAccessException {
        String accountName = "Driver1";
        int avatar = DATA_VALUE_ONE;
        int keepCurrent = DATA_VALUE_KEEP_CURRENT;
        Field field = mPersonalAccountServiceInterface.getClass()
                .getDeclaredField("mPersonalAccountManagerInstance");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterface, mPersonalAccountManagerInstance);
        when(mPersonalAccountManagerInstance.addAccount(accountName, avatar, keepCurrent))
                .thenReturn(PersonalAccountConstants.OperationStatus.FAILURE);
        assertEquals(PersonalAccountConstants.OperationStatus.FAILURE, mPersonalAccountServiceInterface
                .addAccount(accountName, avatar, keepCurrent));
    }

    /**
     * @brief Test case to check addAccount() On Operation Status Failure with
     * account name preceding white space
     */
    @Test
    public void test_addAccount_OperationStatusFailureWithAccountPrecedingSpace()
            throws NoSuchFieldException, IllegalAccessException {
        String accountName = "  Driver1";
        int avatar = DATA_VALUE_ONE;
        int keepCurrent = DATA_VALUE_ONE;
        Field field = mPersonalAccountServiceInterface.getClass()
                .getDeclaredField("mPersonalAccountManagerInstance");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterface, mPersonalAccountManagerInstance);
        when(mPersonalAccountManagerInstance.addAccount(accountName, avatar, keepCurrent))
                .thenReturn(PersonalAccountConstants.OperationStatus.FAILURE);
        assertEquals(PersonalAccountConstants.OperationStatus.FAILURE, mPersonalAccountServiceInterface
                .addAccount(accountName, avatar, keepCurrent));
    }

    /**
     * @brief Test case to check getActiveAccount() method with no Account
     */
    @Test
    public void test_getActiveAccount_NoActiveAccount() throws NoSuchFieldException,
            IllegalAccessException {
        PersonalAccountData mPersonalAccountData = Mockito.mock(PersonalAccountData.class);
        Field field = mPersonalAccountServiceInterface.getClass()
                .getDeclaredField("mPersonalAccountManagerInstance");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterface, mPersonalAccountManagerInstance);
        when(mPersonalAccountManagerInstance.getActiveAccount())
                .thenReturn(mPersonalAccountData);
        assertEquals(mPersonalAccountData, mPersonalAccountServiceInterface
                .getActiveAccount());
    }

    /**
     * @brief Test case to check getActiveAccount() method with active Account
     */
    @Test
    public void test_getActiveAccount_WithActiveAccount() throws NoSuchFieldException,
            IllegalAccessException {
        PersonalAccountData mPersonalAccountData = Mockito.mock(PersonalAccountData.class);
        Field field = mPersonalAccountServiceInterface.getClass()
                .getDeclaredField("mPersonalAccountManagerInstance");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterface, mPersonalAccountManagerInstance);
        when(mPersonalAccountManagerInstance.getActiveAccount())
                .thenReturn(mPersonalAccountData);
        assertEquals(mPersonalAccountData, mPersonalAccountServiceInterface
                .getActiveAccount());
    }

    /**
     * @brief Test case to check setAccountName() method On Operation Status Failure with
     * invalid AccountName
     */
    @Test
    public void test_setAccountName_OperationStatusFailureWithInvalidAccountName()
            throws NoSuchFieldException, IllegalAccessException {
        int accountId = DATA_VALUE_THREE;
        String accountName = "Driver1";
        Field field = mPersonalAccountServiceInterface.getClass()
                .getDeclaredField("mPersonalAccountManagerInstance");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterface, mPersonalAccountManagerInstance);
        when(mPersonalAccountManagerInstance.setAccountName(accountId, accountName))
                .thenReturn(PersonalAccountConstants.OperationStatus.FAILURE);
        assertEquals(PersonalAccountConstants.OperationStatus.FAILURE, mPersonalAccountServiceInterface
                .setAccountName(accountId, accountName));
    }

    /**
     * @brief Test case to check setAccountName() method On Operation Status Success
     */
    @Test
    public void test_setAccountName_OperationStatusSuccess()
            throws NoSuchFieldException, IllegalAccessException {
        int accountId = DATA_VALUE_THREE;
        String accountName = "Driver1";
        Field field = mPersonalAccountServiceInterface.getClass()
                .getDeclaredField("mPersonalAccountManagerInstance");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterface, mPersonalAccountManagerInstance);
        when(mPersonalAccountManagerInstance.setAccountName(accountId, accountName))
                .thenReturn(PersonalAccountConstants.OperationStatus.SUCCESS);
        assertEquals(PersonalAccountConstants.OperationStatus.SUCCESS, mPersonalAccountServiceInterface
                .setAccountName(accountId, accountName));
    }


    /**
     * @brief Test case to check setAccountPopupSize() method On Operation Status Failure with
     * invalid popup size
     */
    @Test
    public void test_setAccountPopupSize_OperationStatusFailureWithInvalidPopupSize()
            throws NoSuchFieldException, IllegalAccessException {
        Field field = mPersonalAccountServiceInterface.getClass()
                .getDeclaredField("mPersonalAccountManagerInstance");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterface, mPersonalAccountManagerInstance);
        when(mPersonalAccountManagerInstance.setAccountPopupSize(DATA_VALUE_THREE, PROFILE_SWITCH_DELAY, true))
                .thenReturn(PersonalAccountConstants.OperationStatus.FAILURE);
        assertEquals(PersonalAccountConstants.OperationStatus.FAILURE, mPersonalAccountServiceInterface
                .setAccountPopupSize(DATA_VALUE_THREE, PROFILE_SWITCH_DELAY));
    }

    /**
     * @brief Test case to check setAccountPopupSize() method On Operation Status success
     */
    @Test
    public void test_setAccountPopupSize_OperationStatusSuccessWithValidPopupSize()
            throws NoSuchFieldException, IllegalAccessException {
        Field field = mPersonalAccountServiceInterface.getClass()
                .getDeclaredField("mPersonalAccountManagerInstance");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterface, mPersonalAccountManagerInstance);
        when(mPersonalAccountManagerInstance.setAccountPopupSize(DATA_VALUE_THREE, DATA_VALUE_ONE, true))
                .thenReturn(PersonalAccountConstants.OperationStatus.SUCCESS);
        assertEquals(PersonalAccountConstants.OperationStatus.SUCCESS, mPersonalAccountServiceInterface
                .setAccountPopupSize(DATA_VALUE_THREE, DATA_VALUE_ONE));
    }

    /**
     * @brief Test case to check setAccountPopupSize() method On Operation Status Failure
     * with invalid account
     */
    @Test
    public void test_setAccountPopupSize_OperationStatusFailureWithValidAccount()
            throws NoSuchFieldException, IllegalAccessException {
        Field field = mPersonalAccountServiceInterface.getClass()
                .getDeclaredField("mPersonalAccountManagerInstance");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterface, mPersonalAccountManagerInstance);
        when(mPersonalAccountManagerInstance.setAccountPopupSize(DATA_VALUE_THREE, PROFILE_SWITCH_DELAY, true))
                .thenReturn(PersonalAccountConstants.OperationStatus.FAILURE);
        assertEquals(PersonalAccountConstants.OperationStatus.FAILURE, mPersonalAccountServiceInterface
                .setAccountPopupSize(DATA_VALUE_THREE, PROFILE_SWITCH_DELAY));
    }

    /**
     * @brief Test case to check setAccountMemorySeat() method On Operation Status Failure with
     * invalid memorySeat
     */
    @Test
    public void test_setAccountMemorySeat_OperationStatusFailureWithInvalidMemorySeat()
            throws NoSuchFieldException, IllegalAccessException {
        Field field = mPersonalAccountServiceInterface.getClass()
                .getDeclaredField("mPersonalAccountManagerInstance");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterface, mPersonalAccountManagerInstance);
        when(mPersonalAccountManagerInstance
                .setAccountMemorySeat(DATA_VALUE_TWO, DATA_VALUE_TWOFIFTYFIVE))
                .thenReturn(PersonalAccountConstants.OperationStatus.FAILURE);
        assertEquals(PersonalAccountConstants.OperationStatus.FAILURE, mPersonalAccountServiceInterface
                .setAccountMemorySeat(DATA_VALUE_TWO, DATA_VALUE_TWOFIFTYFIVE));
    }

    /**
     * @brief Test case to check setAccountMemorySeat() method On Operation Status Success
     */
    @Test
    public void test_setAccountMemorySeat_OperationStatusSuccessWithValidMemorySeat()
            throws NoSuchFieldException, IllegalAccessException {
        Field field = mPersonalAccountServiceInterface.getClass()
                .getDeclaredField("mPersonalAccountManagerInstance");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterface, mPersonalAccountManagerInstance);
        when(mPersonalAccountManagerInstance
                .setAccountMemorySeat(DATA_VALUE_TWO, DATA_VALUE_ONE))
                .thenReturn(PersonalAccountConstants.OperationStatus.SUCCESS);
        assertEquals(PersonalAccountConstants.OperationStatus.SUCCESS, mPersonalAccountServiceInterface
                .setAccountMemorySeat(DATA_VALUE_TWO, DATA_VALUE_ONE));
    }

    /**
     * @brief Test case to check setAccountAvatar() method On Operation Status Failure
     * with invalid avatar id
     */
    @Test
    public void test_setAccountAvatar_OperationStatusFailureWithInvalidAvatar()
            throws IllegalAccessException, NoSuchFieldException {
        Field field = mPersonalAccountServiceInterface.getClass()
                .getDeclaredField("mPersonalAccountManagerInstance");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterface, mPersonalAccountManagerInstance);
        when(mPersonalAccountServiceInterface.setAccountAvatar(DATA_VALUE_FOUR, DATA_VALUE_INVALIDACATAR))
                .thenReturn(PersonalAccountConstants.OperationStatus.FAILURE);
        assertEquals(PersonalAccountConstants.OperationStatus.FAILURE, mPersonalAccountServiceInterface
                .setAccountAvatar(DATA_VALUE_FOUR, DATA_VALUE_INVALIDACATAR));
    }

    /**
     * @brief Test case to check setAccountAvatar() method with success
     */
    @Test
    public void test_setAccountAvatar_OperationStatusSuccessWithValidAvatar()
            throws NoSuchFieldException, IllegalAccessException {
        Field field = mPersonalAccountServiceInterface.getClass()
                .getDeclaredField("mPersonalAccountManagerInstance");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterface, mPersonalAccountManagerInstance);
        when(mPersonalAccountServiceInterface.setAccountAvatar(DATA_VALUE_THREE, DATA_VALUE_ONE))
                .thenReturn(PersonalAccountConstants.OperationStatus.SUCCESS);
        assertEquals(PersonalAccountConstants.OperationStatus.SUCCESS, mPersonalAccountServiceInterface
                .setAccountAvatar(DATA_VALUE_THREE, DATA_VALUE_ONE));
    }

    /**
     * @brief Test case to check setAccountAvatar() method with invalid account
     */
    @Test
    public void test_deleteAccount_FailureWithInvalidAccount()
            throws NoSuchFieldException, IllegalAccessException {
        Field field = mPersonalAccountServiceInterface.getClass()
                .getDeclaredField("mPersonalAccountManagerInstance");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterface, mPersonalAccountManagerInstance);
        when(mPersonalAccountServiceInterface.deleteAccount(DATA_VALUE_THREE))
                .thenReturn(PersonalAccountConstants.OperationStatus.FAILURE);
        assertEquals(PersonalAccountConstants.OperationStatus.FAILURE, mPersonalAccountServiceInterface
                .deleteAccount(DATA_VALUE_THREE));
    }

    /**
     * @brief Test case to check setAccountAvatar() method with valid account
     */
    @Test
    public void test_deleteAccount_SuccessWithValidAccount()
            throws NoSuchFieldException, IllegalAccessException {
        Field field = mPersonalAccountServiceInterface.getClass()
                .getDeclaredField("mPersonalAccountManagerInstance");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterface, mPersonalAccountManagerInstance);
        when(mPersonalAccountServiceInterface.deleteAccount(DATA_VALUE_THREE))
                .thenReturn(PersonalAccountConstants.OperationStatus.SUCCESS);
        assertEquals(PersonalAccountConstants.OperationStatus.SUCCESS, mPersonalAccountServiceInterface
                .deleteAccount(DATA_VALUE_THREE));
    }

    /**
     * @brief method to test switchToLastActiveAccount() success.
     */
    @Test
    public void test_switchToLastActiveAccount_Success() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountServiceInterface.getClass()
                .getDeclaredField("mPersonalAccountManagerInstance");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterface, mPersonalAccountManagerInstance);
        when(mPersonalAccountServiceInterface.switchToLastActiveAccount())
                .thenReturn(PersonalAccountConstants.OperationStatus.SUCCESS);
        Assert.assertEquals(PersonalAccountConstants.OperationStatus.SUCCESS, mPersonalAccountServiceInterface
                .switchToLastActiveAccount());
    }

    /**
     * @brief method to test switchToLastActiveAccount() failure.
     */
    @Test
    public void test_switchToLastActiveAccount_Failure()
            throws NoSuchFieldException, IllegalAccessException {
        Field field = mPersonalAccountServiceInterface.getClass()
                .getDeclaredField("mPersonalAccountManagerInstance");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterface, mPersonalAccountManagerInstance);
        when(mPersonalAccountServiceInterface.switchToLastActiveAccount())
                .thenReturn(PersonalAccountConstants.OperationStatus.FAILURE);
        Assert.assertEquals(PersonalAccountConstants.OperationStatus.FAILURE, mPersonalAccountServiceInterface
                .switchToLastActiveAccount());
    }

    /**
     * @brief method to test getAvailableMemorySeatCount() success.
     */
    @Test
    public void test_getAvailableMemorySeatCount_Success()
            throws NoSuchFieldException, IllegalAccessException {
        Field field = mPersonalAccountServiceInterface.getClass()
                .getDeclaredField("mPersonalAccountManagerInstance");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterface, mPersonalAccountManagerInstance);
        when(mPersonalAccountServiceInterface.getAvailableMemorySeatCount())
                .thenReturn(PersonalAccountConstants.OperationStatus.SUCCESS);
        Assert.assertEquals(PersonalAccountConstants.OperationStatus.SUCCESS, mPersonalAccountServiceInterface
                .getAvailableMemorySeatCount());
    }

    /**
     * @brief method to test getAvailableMemorySeatCount() failure.
     */
    @Test
    public void test_getAvailableMemorySeatCount_Failure()
            throws NoSuchFieldException, IllegalAccessException {
        Field field = mPersonalAccountServiceInterface.getClass()
                .getDeclaredField("mPersonalAccountManagerInstance");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterface, mPersonalAccountManagerInstance);
        when(mPersonalAccountServiceInterface.getAvailableMemorySeatCount())
                .thenReturn(PersonalAccountConstants.OperationStatus.FAILURE);
        Assert.assertEquals(PersonalAccountConstants.OperationStatus.FAILURE, mPersonalAccountServiceInterface
                .getAvailableMemorySeatCount());
    }

    /**
     * @brief method to test setActiveAccount() success.
     */
    @Test
    public void test_setActiveAccount_Success()
            throws NoSuchFieldException, IllegalAccessException {
        Field field = mPersonalAccountServiceInterface.getClass()
                .getDeclaredField("mPersonalAccountManagerInstance");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterface, mPersonalAccountManagerInstance);
        when(mPersonalAccountServiceInterface.setActiveAccount(DATA_VALUE_TWO))
                .thenReturn(PersonalAccountConstants.OperationStatus.SUCCESS);
        Assert.assertEquals(PersonalAccountConstants.OperationStatus.SUCCESS, mPersonalAccountServiceInterface
                .setActiveAccount(DATA_VALUE_TWO));
    }

    /**
     * @brief method to test setActiveAccount() failure.
     */
    @Test
    public void test_setActiveAccount_Failure()
            throws NoSuchFieldException, IllegalAccessException {
        Field field = mPersonalAccountServiceInterface.getClass()
                .getDeclaredField("mPersonalAccountManagerInstance");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterface, mPersonalAccountManagerInstance);
        when(mPersonalAccountServiceInterface.setActiveAccount(DATA_VALUE_TWO))
                .thenReturn(PersonalAccountConstants.OperationStatus.FAILURE);
        Assert.assertEquals(PersonalAccountConstants.OperationStatus.FAILURE, mPersonalAccountServiceInterface
                .setActiveAccount(DATA_VALUE_TWO));
    }

    /**
     * @brief method to test getAccountData() Success.
     */
    @Test
    public void test_getAccountData_Success()
            throws NoSuchFieldException, IllegalAccessException {
        Field field = mPersonalAccountServiceInterface.getClass()
                .getDeclaredField("mPersonalAccountManagerInstance");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterface, mPersonalAccountManagerInstance);
        when(mPersonalAccountServiceInterface.getAccountData(DATA_VALUE_TWO))
                .thenReturn(mPersonalAccountData);
        Assert.assertEquals(mPersonalAccountData, mPersonalAccountServiceInterface
                .getAccountData(DATA_VALUE_TWO));
    }

    /**
     * @brief method to test getAccountData() failure.
     */
    @Test
    public void test_getAccountData_Failure()
            throws NoSuchFieldException, IllegalAccessException {

        Field field = mPersonalAccountServiceInterface.getClass()
                .getDeclaredField("mPersonalAccountManagerInstance");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterface, mPersonalAccountManagerInstance);
        when(mPersonalAccountServiceInterface.getAccountData(DATA_VALUE_TWO))
                .thenReturn(null);
        Assert.assertEquals(null, mPersonalAccountServiceInterface
                .getAccountData(DATA_VALUE_TWO));
    }

    /**
     * @brief method to test setAccountOrder() success.
     */
    @Test
    public void test_setAccountOrder_Success()
            throws NoSuchFieldException, IllegalAccessException {

        Field field = mPersonalAccountServiceInterface.getClass()
                .getDeclaredField("mPersonalAccountManagerInstance");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterface, mPersonalAccountManagerInstance);
        when(mPersonalAccountServiceInterface.setAccountOrder(mAccountList))
                .thenReturn(PersonalAccountConstants.OperationStatus.SUCCESS);
        Assert.assertEquals(PersonalAccountConstants.OperationStatus.SUCCESS, mPersonalAccountServiceInterface
                .setAccountOrder(mAccountList));
    }

    /**
     * @brief method to test setAccountOrder() failure.
     */
    @Test
    public void test_setAccountOrder_Failure()
            throws NoSuchFieldException, IllegalAccessException {
        Field field = mPersonalAccountServiceInterface.getClass()
                .getDeclaredField("mPersonalAccountManagerInstance");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterface, mPersonalAccountManagerInstance);
        when(mPersonalAccountServiceInterface.setAccountOrder(null))
                .thenReturn(PersonalAccountConstants.OperationStatus.FAILURE);
        Assert.assertEquals(PersonalAccountConstants.OperationStatus.FAILURE, mPersonalAccountServiceInterface
                .setAccountOrder(null));
    }

    /**
     * @brief Test case to check addAccount
     */
    @Test
    public void addAccounts() {
        try {
            mPersonalAccountServiceInterface.addAccounts("test", DATA_VALUE_ONE, DATA_VALUE_ONE);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
        verify(mPersonalAccountManagerInstance, atLeast(DATA_VALUE_ONE)).addAccounts("test", DATA_VALUE_ONE, DATA_VALUE_ONE);
    }

    /**
     * @brief Test case to check addKeepCurrentRestoreDefaultDetails
     */
    @Test
    public void test_addKeepCurrentRestoreDefaultDetails() {
        try {
            mPersonalAccountServiceInterface.addKeepCurrentRestoreDefaultDetails(DATA_VALUE_ONE, DATA_VALUE_ONE);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
        verify(mPersonalAccountManagerInstance, atLeast(DATA_VALUE_ONE)).addKeepCurrentRestoreDefaultDetails(DATA_VALUE_ONE, DATA_VALUE_ONE);
    }

    /**
     * @brief Test case to check addAccount
     */
    @Test
    public void test_AddAccount() {
        mPersonalAccountServiceInterface.addAccount("test", DATA_VALUE_ONE, DATA_VALUE_ONE);
        verify(mPersonalAccountManagerInstance, atLeast(DATA_VALUE_ONE)).addAccount("test", DATA_VALUE_ONE, DATA_VALUE_ONE);
    }

    /**
     * @brief Test case to check getAllAccounts() method with AccountDataList
     */
    @Test
    public void test_deleteAccount() {
        mPersonalAccountServiceInterface.deleteAccount(DATA_VALUE_ONE);
        verify(mPersonalAccountManagerInstance, atLeast(DATA_VALUE_ONE)).deleteAccount(DATA_VALUE_ONE);
    }

    /**
     * @brief Test case to check getAllAccounts() method with AccountDataList
     */
    @Test
    public void test_getAvailableMemorySeatCount() {
        mPersonalAccountServiceInterface.getAvailableMemorySeatCount();
        verify(mPersonalAccountManagerInstance, atLeast(DATA_VALUE_ONE)).getAvailableMemorySeatCount();
    }

    /**
     * @brief Test case to check getAllAccounts() method with AccountDataList
     */
    @Test
    public void test_setActiveAccount() {
        mPersonalAccountServiceInterface.setActiveAccount(DATA_VALUE_ONE);
        verify(mPersonalAccountManagerInstance, atLeast(DATA_VALUE_ONE)).setActiveAccount(DATA_VALUE_ONE, true, false);
    }

    /**
     * @brief Test case to check getAllAccounts() method with AccountDataList
     */
    @Test
    public void test_getActiveAccountId() {
        mPersonalAccountServiceInterface.setActiveAccount(DATA_VALUE_ZERO);
        int account = mPersonalAccountManagerInstance.getActiveAccountId();
        Assert.assertEquals(DATA_VALUE_ZERO, account);
        verify(mPersonalAccountManagerInstance, atLeast(DATA_VALUE_ONE)).getActiveAccountId();
    }

    /**
     * @brief Test case to getActiveAccount
     */
    @Test
    public void test_getActiveAccount() {
        PersonalAccountData data = mPersonalAccountServiceInterface.getActiveAccount();
        //Assert.assertNotNull( data);
        verify(mPersonalAccountManagerInstance, atLeast(DATA_VALUE_ONE)).getActiveAccount();
    }

    /**
     * @brief Test case to getAccountData
     */
    @Test
    public void test_getActiveAccountData() {
        PersonalAccountData data = mPersonalAccountServiceInterface.getAccountData(DATA_VALUE_ONE);
        //Assert.assertNotNull( data);
        verify(mPersonalAccountManagerInstance, atLeast(DATA_VALUE_ONE)).getAccountData(DATA_VALUE_ONE);
    }

    /**
     * @brief Test case to tuneKnobRegisterService
     */
    @Test
    public void test_TuneKnobRegister() throws NoSuchFieldException, IllegalAccessException {
        Field fieldContext = mPersonalAccountServiceInterface.getClass().getDeclaredField("mLogUtility");
        fieldContext.setAccessible(true);
        fieldContext.set(mPersonalAccountServiceInterface, mLogUtility);
        mPersonalAccountServiceInterface.tuneKnobRegisterService();
    }

    /**
     * @brief Test case to tuneKnobRegisterService
     */
    @Test
    public void test_TuneKnobRegister_null() throws NoSuchFieldException, IllegalAccessException {
        Field fieldContext = mPersonalAccountServiceInterface.getClass().getDeclaredField("mLogUtility");
        fieldContext.setAccessible(true);
        fieldContext.set(mPersonalAccountServiceInterface, mLogUtility);

        Field fieldContext1 = mPersonalAccountServiceInterface.getClass().getDeclaredField("mExternalInputKeyServiceManager");
        fieldContext1.setAccessible(true);
        fieldContext1.set(mPersonalAccountServiceInterface, null);

        mPersonalAccountServiceInterface.tuneKnobRegisterService();
    }

    /**
     * @brief Test case to tuneKnobUnRegisterService null
     */
    @Test
    public void test_TuneKnobUnRegister_null() throws IllegalAccessException, NoSuchFieldException {
        Field fieldContext = mPersonalAccountServiceInterface.getClass().getDeclaredField("mExternalInputKeyServiceManager");
        fieldContext.setAccessible(true);
        fieldContext.set(mPersonalAccountServiceInterface, null);
        mPersonalAccountServiceInterface.tuneKnobUnRegisterService();
    }

    /**
     * @brief Test case to tuneKnobUnRegisterService
     */
    @Test
    public void test_TuneKnobUnRegister() throws IllegalAccessException, NoSuchFieldException {
        mPersonalAccountServiceInterface.tuneKnobUnRegisterService();
        //Assert.assertNotNull( data);
        verify(externalInputKeyServiceManager, atLeast(DATA_VALUE_ONE)).unRegisteringExternalKeyInputService();
    }

    /**
     * @brief Test case to getVehicleModel
     */
    @Test
    public void test_getvehicleModel() {
        mPersonalAccountServiceInterface.getVehicleModel();
        //Assert.assertNotNull( data);
        verify(mPersonalAccountManagerInstance, atLeast(DATA_VALUE_ONE)).getVehicleModel();
    }

    /**
     * @brief Test case to setValetModePinNumber
     */
    @Test
    public void test_setValetModePin() {
        mPersonalAccountServiceInterface.setValetModePinNumber("1");
        verify(mPersonalAccountManagerInstance, atLeast(DATA_VALUE_ONE)).setValetModePinNumber("1");
    }
    /**
     * @brief Test case to getValetModePinNumber
     */
    @Test
    public void test_getValetModePin() {
        mPersonalAccountServiceInterface.getValetModePinNumber();
        //Assert.assertNotNull( data);
        verify(mPersonalAccountManagerInstance, atLeast(DATA_VALUE_ONE)).getValetModePinNumber();
    }
    /**
     * @brief Test case to activateValetMode
     */
    @Test
    public void test_activateValetMode() {
        mPersonalAccountServiceInterface.activateValetMode();
        //Assert.assertNotNull( data);
        verify(mPersonalAccountManagerInstance, atLeast(DATA_VALUE_ONE)).activateValetMode();
    }
    /**
     * @brief Test case to deactivateValetMode
     */
    @Test
    public void test_deactivateValetMode() {
        mPersonalAccountServiceInterface.deactivateValetMode();
        //Assert.assertNotNull( data);
        verify(mPersonalAccountManagerInstance, atLeast(DATA_VALUE_ONE)).deactivateValetMode();
    }
    /**
     * @brief Test case to getLastActiveProfileScreen
     */
    @Test
    public void test_LastActiveScreen() throws RemoteException {
        mPersonalAccountServiceInterface.getLastActiveProfileScreen();
        //Assert.assertNotNull( data);
        verify(mPersonalAccountManagerInstance, atLeast(DATA_VALUE_ONE)).getLastActiveProfileScreen();
    }
    /**
     * @brief Test case to setTouchScreenBeepValue
     */
    @Test
    public void test_playKeyPressTone() throws RemoteException {
        VehicleSettingManager.getInstance().setTouchScreenBeepValue(DATA_VALUE_ONE);
        mPersonalAccountServiceInterface.playKeyPressTone();
        //Assert.assertNotNull( data);
        verify(mPersonalAccountManagerInstance, atLeast(DATA_VALUE_ONE)).playKeyPressTone();
    }
    /**
     * @brief Test case to setTouchScreenBeepValue
     */
    @Test
    public void test_playKeyPressTone0() throws RemoteException {
        VehicleSettingManager.getInstance().setTouchScreenBeepValue(DATA_VALUE_ZERO);
        mPersonalAccountServiceInterface.playKeyPressTone();
        //Assert.assertNotNull( data);
    }
    /**
     * @brief Test case to getDriverDistractionState
     */
    @Test
    public void test_getDriverDistractionState() throws RemoteException {
        mPersonalAccountServiceInterface.getDriverDistractionState();
        //Assert.assertNotNull( data);
        verify(mPersonalAccountManagerInstance, atLeast(DATA_VALUE_ONE)).getDriverDistractionState();
    }
    /**
     * @brief Test case to changeAccountMemorySeat
     */
    @Test
    public void test_changeAccountMemorySeat() throws RemoteException {
        mPersonalAccountServiceInterface.changeAccountMemorySeat(DATA_VALUE_ONE, DATA_VALUE_ONE);
        //Assert.assertNotNull( data);
        verify(mPersonalAccountManagerInstance, atLeast(DATA_VALUE_ONE)).changeAccountMemorySeat(DATA_VALUE_ONE, DATA_VALUE_ONE);
    }
    /**
     * @brief Test case to setHardKeyMemorySeatToAccount
     */
    @Test
    public void test_setHardKeyMemorySeatToAccount() throws RemoteException {
        mPersonalAccountServiceInterface.setHardKeyMemorySeatToAccount(DATA_VALUE_ONE, DATA_VALUE_ONE);
        //Assert.assertNotNull( data);
        verify(mPersonalAccountManagerInstance, atLeast(DATA_VALUE_ONE)).setHardKeyMemorySeatToAccount(DATA_VALUE_ONE, DATA_VALUE_ONE);
    }
    /**
     * @brief Test case to accountSwitchStatus
     */
    @Test
    public void test_accountSwitchStatus() throws RemoteException {
        mPersonalAccountServiceInterface.accountSwitchStatus();
        //Assert.assertNotNull( data);
        verify(mPersonalAccountManagerInstance, atLeast(DATA_VALUE_ONE)).accountSwitchStatus();
    }
    /**
     * @brief Test case to startTimer
     */
    @Test
    public void test_startTimer() throws RemoteException {
        mPersonalAccountServiceInterface.startTimer();
        //Assert.assertNotNull( data);
        verify(mPersonalAccountManagerInstance, atLeast(DATA_VALUE_ONE)).startTimer();
    }
    /**
     * @brief Test case to getAvatarCategories
     */
    @Test
    public void test_getAvatarCategories() throws RemoteException {
        mPersonalAccountServiceInterface.getAvatarCategories(false, DATA_VALUE_ONE);
    }
    /**
     * @brief Test case to getAvatarByCategory
     */
    @Test
    public void test_getAvatarByCategory() throws RemoteException {
        mPersonalAccountServiceInterface.getAvatarByCategory("");
    }
    /**
     * @brief Test case to playBonkTone
     */
    @Test
    public void test_playBonkTone() throws RemoteException {
        mPersonalAccountServiceInterface.playBonkTone();
    }
    /**
     * @brief Test case to valetModeStatus
     */
    @Test
    public void test_valetModeStatus() throws RemoteException {
        mPersonalAccountServiceInterface.valetModeStatus();
    }
    /**
     * @brief Test case to getTimerRunningStatus
     */
    @Test
    public void test_getTimerRunningStatus() throws RemoteException {
        mPersonalAccountServiceInterface.getTimerRunningStatus();
    }
    /**
     * @brief Test case to setLastActiveProfileScreen
     */
    @Test
    public void test_setLastActiveProfileScreen() throws RemoteException {
        mPersonalAccountServiceInterface.setLastActiveProfileScreen(DATA_VALUE_ONE);
    }
    /**
     * @brief Test case to getCurrentCpaAccountName
     */
    @Test
    public void test_getCurrentCpaAccountName() throws RemoteException {
        mPersonalAccountServiceInterface.getCurrentCpaAccountName();
    }
    /**
     * @brief Test case to getCloudConnectionStatus
     */
    @Test
    public void test_getCloudConnectionStatus() throws RemoteException {
        mPersonalAccountServiceInterface.getCloudConnectionStatus();
    }
    /**
     * @brief Test case to getMemorySeatProxiAvailability
     */
    @Test
    public void test_getMemorySeatProxiAvailability() throws RemoteException {
        mPersonalAccountServiceInterface.getMemorySeatProxiAvailability(DATA_VALUE_ONE);
    }
    /**
     * @brief Test case to isAvatarShapeSquare
     */
    @Test
    public void test_isAvatarShapeSquare() throws RemoteException {
        mPersonalAccountServiceInterface.isAvatarShapeSquare();
    }
    /**
     * @brief Test case to notifyAppEvent
     */
    @Test
    public void test_notifyAppEvent() throws RemoteException {
        mPersonalAccountServiceInterface.notifyAppEvent(DATA_VALUE_ONE);
    }
    /**
     * @brief Test case to setHmiIsConnected
     */
    @Test
    public void test_setHmiIsConnected() throws RemoteException {
        mPersonalAccountServiceInterface.setHmiIsConnected(true);
    }
    /**
     * @brief Test case to backKeyRegisterService null
     */
    @Test
    public void test_backKeyRegisterService_null() throws IllegalAccessException, NoSuchFieldException {
        Field fieldContext = mPersonalAccountServiceInterface.getClass().getDeclaredField("mExternalInputKeyServiceManager");
        fieldContext.setAccessible(true);
        fieldContext.set(mPersonalAccountServiceInterface, null);
        mPersonalAccountServiceInterface.backKeyRegisterService();
    }
    /**
     * @brief Test case to backKeyRegisterService
     */
    @Test
    public void test_backKeyRegisterService() {
        mPersonalAccountServiceInterface.backKeyRegisterService();
    }
    /**
     * @brief Test case to backKeyUnRegisterService null
     */
    @Test
    public void test_backKeyUnRegisterService_null() throws IllegalAccessException, NoSuchFieldException {
        Field fieldContext = mPersonalAccountServiceInterface.getClass().getDeclaredField("mExternalInputKeyServiceManager");
        fieldContext.setAccessible(true);
        fieldContext.set(mPersonalAccountServiceInterface, null);
        mPersonalAccountServiceInterface.backKeyUnRegisterService();
    }
    /**
     * @brief Test case to backKeyUnRegisterService
     */
    @Test
    public void test_backKeyUnRegisterService() {
        mPersonalAccountServiceInterface.backKeyUnRegisterService();
        verify(externalInputKeyServiceManager, atLeast(DATA_VALUE_ONE)).unRegisteringBackKeyInputService();
    }
    /**
     * @brief Test case to getTopActivity
     */
    @Test
    public void test_getTopActivity() throws RemoteException {
        mPersonalAccountServiceInterface.getTopActivity();
    }

}