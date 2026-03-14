/**
 * @file       PersonalAccountServiceInterfaceManagerTest.java
 * @brief      test case for PersonalAccountServiceInterfaceManager.class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Vishnu Muraleedharan
 */

package com.mitsubishielectric.ahu.app.personalaccount.domain.model;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.app.personalaccount.common.constant.UiConstants;
import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountBaseModel;
import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountPropertyPool;
import com.mitsubishielectric.ahu.app.personalaccount.domain.model
        .PersonalAccountServiceInterfaceManager;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.IPersonalAccountKeyCallback;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.IPersonalAccountListener;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.IPersonalAccountServiceCallback;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.IPersonalAccountServiceInterface;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountData;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAvatarData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.ExpectedException;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.internal.matchers.NotNull;
import org.mockito.runners.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static junit.framework.Assert.assertEquals;
import static junit.framework.Assert.assertFalse;
import static junit.framework.Assert.assertNotNull;
import static junit.framework.Assert.assertTrue;
import static junit.framework.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atMost;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;

/**
 * @brief Test class for PersonalAccountServiceInterfaceManager.class
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest(LogUtility.class)
public class PersonalAccountServiceInterfaceManagerTest {

    /**
     * Instance of PersonalAccountServiceInterfaceManager
     */
    @InjectMocks
    private PersonalAccountServiceInterfaceManager mPersonalAccountServiceInterfaceManager;

    /**
     * Instance of IPersonalAccountServiceCallback
     */
    @Mock
    private IPersonalAccountServiceCallback mPersonalAccountServiceCallback;

    /**
     * instance of IPersonalAccountServiceInterface
     */
    @Mock
    private IPersonalAccountServiceInterface mPersonalAccountServiceInterface;

    /**
     * instance of IBinder
     */
    @Mock
    private IBinder mIBinder;

    /**
     * instance of ComponentName
     */
    @Mock
    private ComponentName mComponentName;

    /**
     * instance of ServiceConnection
     */
    @Mock
    private ServiceConnection mPersonalAccountServiceConnection;

    /**
     * Application context instance
     */
    @Mock
    private Context mContext;

    /**
     * Application PersonalAccountData List
     */
    @Mock
    private List<PersonalAccountData> mPersonalAccountDataList;

    /**
     * Instance of PersonalAccountBaseModel
     */
    @Mock
    private PersonalAccountBaseModel mPersonalAccountBaseModel;

    /**
     * Instance of IPersonalAccountListener
     */
    @Mock
    private IPersonalAccountListener.Stub mPersonalAccountListener;

    @Mock
    private IPersonalAccountKeyCallback.Stub mPersonalAccountKeyCallBack;

    @Mock
    private PersonalAccountPropertyPool mPersonalAccountPropertyPool;

    /**
     * @brief method to run before all test methods.
     */
    @Before
    public void setup() {
        mPersonalAccountServiceInterfaceManager = new PersonalAccountServiceInterfaceManager();
    }

    /**
     * @brief This method will run to reset singleton
     * instance and to close Db
     */
    @After
    public void tearDown() {
        resetSingleton(PersonalAccountServiceInterfaceManager.class, "sInstance");
    }
    /**
     * @brief Method to reset Singleton instance
     * @param className:  The SingleTon class name
     * @param fieldName: SingleTon field name
     */
    private void resetSingleton(Class className, String fieldName) {
        Field instance;
        try {
            instance = className.getDeclaredField(fieldName);
            instance.setAccessible(true);
            instance.set(null, null);
        } catch (Exception e) {
            throw new RuntimeException();
        }
    }

    /**
     * @brief Test case to check getInstance() method
     */
    @Test
    public void test_getInstance() {
        mPersonalAccountServiceInterfaceManager.getInstance();
    }

    /**
     * @brief Test case to check getAllAccounts() method with PersonalAccountDataList
     */
    @Test
    public void test_getAllAccounts_WithPersonalAccountDataList() throws NoSuchFieldException,
            IllegalAccessException, RemoteException {

        Field field = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountServiceInterface");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceInterface);
        when(mPersonalAccountServiceInterface.getAllAccounts())
                .thenReturn(mPersonalAccountDataList);
        assertEquals(mPersonalAccountDataList, mPersonalAccountServiceInterfaceManager
                .getAllAccounts());
    }

    /**
     * @brief Test case to check getAllAccounts() method with empty List
     */
    @Test
    public void test_getAllAccounts_WithEmptyList() throws NoSuchFieldException,
            IllegalAccessException, RemoteException {
        Assert.assertNotNull(mPersonalAccountServiceInterfaceManager.getAllAccounts());
    }

    /**
     * @brief Test case to check getAllAccounts() method with RemoteException
     */
    @Test
    public void test_getAllAccounts_WithRemoteExeception() throws NoSuchFieldException,
            IllegalAccessException, RemoteException {

        Field field = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountServiceInterface");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceInterface);
        when(mPersonalAccountServiceInterface.getAllAccounts())
                .thenThrow(RemoteException.class);
        Assert.assertNotNull(mPersonalAccountServiceInterfaceManager
                .getAllAccounts());
    }

    /**
     * @brief Test case to check switchAccount() method On Operation Status Success
     */
    @Test
    public void test_switchAccount_OperationStatusSuccess() throws NoSuchFieldException,
            IllegalAccessException, RemoteException {
        int accountId = 2;
        Field field = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountServiceInterface");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceInterface);
        when(mPersonalAccountServiceInterface.setActiveAccount(2))
                .thenReturn(PersonalAccountConstants.OperationStatus.SUCCESS);
        assertEquals(PersonalAccountConstants.OperationStatus
                .SUCCESS, mPersonalAccountServiceInterfaceManager
                .switchAccount(accountId));
    }

    /**
     * @brief Test case to check switchAccount() method On Operation Status Failure with
     * invalid account
     */
    @Test
    public void test_switchAccount_OperationStatusFailureWithNullAccount() {
        int accountId = 2;
        assertEquals(PersonalAccountConstants.OperationStatus.FAILURE, mPersonalAccountServiceInterfaceManager
                .switchAccount(accountId));
    }

    /**
     * @brief Test case to check switchAccount() method On Operation Status Failure
     * with RemoteException
     */
    @Test
    public void test_switchAccount_OperationStatusFailureWithRemoteException() throws
            NoSuchFieldException, IllegalAccessException, RemoteException {
        int accountId = 2;
        Field field = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountServiceInterface");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceInterface);
        when(mPersonalAccountServiceInterface.setActiveAccount(2))
                .thenThrow(RemoteException.class);
        assertEquals(PersonalAccountConstants.OperationStatus.FAILURE, mPersonalAccountServiceInterfaceManager
                .switchAccount(accountId));
    }

    /**
     * @brief Test case to check getAvailableAvatar() with invalid avatarList
     */
    @Test
    public void test_getAvailableAvatar_WithInvalidAvatarList() {
        assertNotNull(mPersonalAccountServiceInterfaceManager.getAvailableAvatar());
    }

    /**
     * @brief Test case to check getAvailableAvatar() with avatarList
     */
    @Test
    public void test_getAvailableAvatar_SuccessWithAvatarPresentInList() throws NoSuchFieldException
            , IllegalAccessException, RemoteException {
        List<PersonalAvatarData> avatarList = new ArrayList<>();
        Field field = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountServiceInterface");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceInterface);
        when(mPersonalAccountServiceInterface.getAvailableAvatars())
                .thenReturn(avatarList);
        Assert.assertNotNull(mPersonalAccountServiceInterfaceManager
                .getAvailableAvatar());
    }

    /**
     * @brief Test case to check getAvailableAvatar() with empty avatarList
     */
    @Test
    public void test_getAvailableAvatar_SuccessWithEmptyAvatarList() throws NoSuchFieldException
            , IllegalAccessException, RemoteException {
        List<PersonalAvatarData> avatarList = new ArrayList<>();
        Field field = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountServiceInterface");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceInterface);
        when(mPersonalAccountServiceInterface.getAvailableAvatars())
                .thenReturn(avatarList);
        Assert.assertNotNull(mPersonalAccountServiceInterfaceManager
                .getAvailableAvatar());
    }

    /**
     * @brief Test case to check getAvailableAvatar() with RemoteException
     */
    @Test
    public void test_getAvailableAvatar_FailureWithRemoteException() throws NoSuchFieldException,
            IllegalAccessException, RemoteException {
        Field field = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountServiceInterface");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceInterface);
        when(mPersonalAccountServiceInterface.getAvailableAvatars())
                .thenThrow(RemoteException.class);
        Assert.assertNotNull(mPersonalAccountServiceInterfaceManager
                .getAvailableAvatar());
    }

    /**
     * @brief Test case to check addAccount() method On Operation Status Failure
     */
    @Test
    public void test_addAccount_OperationStatusFailure() {
        mPersonalAccountServiceInterfaceManager
                .addAccount("DummyAccount", 0, 0);
    }

    /**
     * @brief Test case to check addAccount() method On Operation Status Success
     */
    @Test
    public void test_addAccount_OperationStatusSuccess() throws NoSuchFieldException,
            IllegalAccessException, RemoteException {
        String accountName = "Driver_1";
        int avatar = 1;
        int keepCurrent = 0;
        Field field = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountServiceInterface");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceInterface);
        when(mPersonalAccountServiceInterface.addAccount(accountName, avatar, keepCurrent))
                .thenReturn(PersonalAccountConstants.OperationStatus.SUCCESS);
        assertEquals(PersonalAccountConstants.OperationStatus.SUCCESS, mPersonalAccountServiceInterfaceManager
                .addAccount(accountName, avatar, keepCurrent));
    }

    /**
     * @brief Test case to check addAccount() On Operation Status Failure with invalid avatar id
     */
    @Test
    public void test_addAccount_OperationStatusFailureWithInvalidAvatarId()
            throws NoSuchFieldException, IllegalAccessException, RemoteException {
        String accountName = "Driver_1";
        int avatar = 1000000;
        int keepCurrent = 0;
        Field field = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountServiceInterface");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceInterface);
        mPersonalAccountServiceInterface.addAccount(accountName, avatar, keepCurrent);
    }

    /**
     * @brief Test case to check addAccount() On Operation Status Failure with
     * invalid keep current value
     */
    @Test
    public void test_addAccount_OperationStatusFailureWithInvalidKeepCurrentValue()
            throws NoSuchFieldException, IllegalAccessException, RemoteException {
        String accountName = "Driver1";
        int avatar = 1;
        int keepCurrent = 5000000;
        Field field = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountServiceInterface");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceInterface);
        mPersonalAccountServiceInterface.addAccount(accountName, avatar, keepCurrent);
    }

    /**
     * @brief Test case to check addAccount() On Operation Status Failure with
     * account name preceding white space
     */
    @Test
    public void test_addAccount_OperationStatusFailureWithProfilePrecedingSpace()
            throws NoSuchFieldException, IllegalAccessException, RemoteException {
        String accountName = "  Driver1";
        int avatar = 1;
        int keepCurrent = 1;
        Field field = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountServiceInterface");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceInterface);
        mPersonalAccountServiceInterface.addAccount(accountName, avatar, keepCurrent);
    }

    /**
     * @brief Test case to check addAccount() method On Operation Status Failure with
     * RemoteException
     */
    @Test
    public void test_addAccount_OperationStatusFailureWithRemoteException()
            throws NoSuchFieldException, IllegalAccessException, RemoteException {
        String accountName = "Driver1";
        int avatar = 1;
        int keepCurrent = 1;
        Field field = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountServiceInterface");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceInterface);
        mPersonalAccountServiceInterface.addAccount(accountName, avatar, keepCurrent);
    }

    /**
     * @brief Test case to check getActiveAccount() method with no Account
     */
    @Test
    public void test_getActiveAccount_NoActiveAccount() {
        Assert.assertNotNull(mPersonalAccountServiceInterfaceManager.getActiveAccount());
    }

    /**
     * @brief Test case to check getActiveAccount() method with active Account
     */
    @Test
    public void test_getActiveAccount_WithActiveAccount() throws NoSuchFieldException,
            IllegalAccessException, RemoteException {
        PersonalAccountData mPersonalAccountData = Mockito.mock(PersonalAccountData.class);
        Field field = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountServiceInterface");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceInterface);
        when(mPersonalAccountServiceInterface.getActiveAccount())
                .thenReturn(mPersonalAccountData);
        assertEquals(mPersonalAccountData, mPersonalAccountServiceInterfaceManager
                .getActiveAccount());
    }

    /**
     * @brief Test case to check getActiveAccount() method with RemoteException
     */
    @Test
    public void test_getActiveAccount_FailureWithRemoteException()
            throws NoSuchFieldException, IllegalAccessException, RemoteException {
        PersonalAccountData mPersonalAccountData = Mockito.mock(PersonalAccountData.class);
        Field field = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountServiceInterface");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceInterface);
        when(mPersonalAccountServiceInterface.getActiveAccount())
                .thenThrow(RemoteException.class);
        Assert.assertNotNull(mPersonalAccountServiceInterfaceManager
                .getActiveAccount());
    }

    /**
     * @brief Test case to check setAccountName() method On Operation Status Failure with
     * invalid AccountName
     */
    @Test
    public void test_setAccountName_OperationStatusFailureWithInvalidAccountName() {
        String newAccount = "245454";
        Assert.assertEquals(PersonalAccountConstants.OperationStatus
                .FAILURE, mPersonalAccountServiceInterfaceManager
                .setAccountName(2, newAccount));
    }

    /**
     * @brief Test case to check setAccountName() method On Operation Status Success
     */
    @Test
    public void test_setAccountName_OperationStatusSuccess()
            throws NoSuchFieldException, IllegalAccessException, RemoteException {
        String accountName = "Driver2";
        Field field = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountServiceInterface");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceInterface);
        when(mPersonalAccountServiceInterface.setAccountName(3, accountName))
                .thenReturn(PersonalAccountConstants.OperationStatus.SUCCESS);
        assertEquals(PersonalAccountConstants.OperationStatus.SUCCESS, mPersonalAccountServiceInterfaceManager
                .setAccountName(2, accountName));
    }

    /**
     * @brief Test case to check setAccountName() method On Operation Status Failure with
     * RemoteException
     */
    @Test
    public void test_setAccountName_OperationStatusFailureWithRemoteException()
            throws NoSuchFieldException, IllegalAccessException, RemoteException {
        String accountName = "Driver2";
        Field field = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountServiceInterface");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceInterface);
        when(mPersonalAccountServiceInterface.setAccountName(2, accountName))
                .thenThrow(RemoteException.class);
        assertEquals(PersonalAccountConstants.OperationStatus.FAILURE, mPersonalAccountServiceInterfaceManager
                .setAccountName(2, accountName));
    }

    /**
     * @brief Test case to check setAccountPopupSize() method On Operation Status Failure with
     * invalid popup size
     */
    @Test
    public void test_setAccountPopupSize_OperationStatusFailureWithInvalidPopupSize() {
        Assert.assertEquals(PersonalAccountConstants.OperationStatus.FAILURE, mPersonalAccountServiceInterfaceManager.
                setAccountPopupSize(2, 5000));
    }


    /**
     * @brief Test case to check setAccountPopupSize() method On Operation Status success
     */
    @Test
    public void test_setAccountPopupSize_OperationStatusSuccessWithValidPopupSize()
            throws NoSuchFieldException, IllegalAccessException, RemoteException {
        Field field = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountServiceInterface");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceInterface);
        when(mPersonalAccountServiceInterface.setAccountPopupSize(2, 1))
                .thenReturn(PersonalAccountConstants.OperationStatus.SUCCESS);
        assertEquals(PersonalAccountConstants.OperationStatus.SUCCESS, mPersonalAccountServiceInterfaceManager
                .setAccountPopupSize(2, 1));
    }

    /**
     * @brief Test case to check setAccountPopupSize() method On Operation Status Failure
     * with invalid Account
     */
    @Test
    public void test_setAccountPopupSize_OperationStatusFailureWithValidAccount()
            throws NoSuchFieldException, IllegalAccessException, RemoteException {
        Field field = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountServiceInterface");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceInterface);
        when(mPersonalAccountServiceInterface.setAccountPopupSize(2, 1))
                .thenReturn(PersonalAccountConstants.OperationStatus.FAILURE);
        assertEquals(PersonalAccountConstants.OperationStatus.FAILURE, mPersonalAccountServiceInterfaceManager
                .setAccountPopupSize(2, 1));
    }

    /**
     * @brief Test case to check setAccountPopupSize() method On Operation Status Failure
     * with RemoteException
     */
    @Test
    public void test_setAccountPopupSize_OperationStatusFailureWithRemoteException()
            throws NoSuchFieldException, IllegalAccessException, RemoteException {
        Field field = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountServiceInterface");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceInterface);
        when(mPersonalAccountServiceInterface.setAccountPopupSize(2, 1))
                .thenThrow(RemoteException.class);
        assertEquals(PersonalAccountConstants.OperationStatus.FAILURE, mPersonalAccountServiceInterfaceManager
                .setAccountPopupSize(2, 1));
    }

    /**
     * @brief Test case to check setAccountMemorySeat() method On Operation Status Failure with
     * invalid memorySeat
     */
    @Test
    public void test_setAccountMemorySeat_OperationStatusFailureWithInvalidMemorySeat() {
        Assert.assertEquals(PersonalAccountConstants.OperationStatus.FAILURE, mPersonalAccountServiceInterfaceManager
                .setAccountMemorySeat(2, 255));
    }

    /**
     * @brief Test case to check setAccountMemorySeat() method On Operation Status Success
     */
    @Test
    public void test_setAccountMemorySeat_OperationStatusSuccessWithValidMemorySeat()
            throws NoSuchFieldException, IllegalAccessException, RemoteException {
        Field field = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountServiceInterface");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceInterface);
        when(mPersonalAccountServiceInterface
                .setAccountMemorySeat(2, 1))
                .thenReturn(PersonalAccountConstants.OperationStatus.SUCCESS);
        assertEquals(PersonalAccountConstants.OperationStatus.SUCCESS, mPersonalAccountServiceInterfaceManager
                .setAccountMemorySeat(2, 1));
    }


    /**
     * @brief Test case to check setAccountMemorySeat() method On Operation Status
     * Failure with RemoteException
     */
    @Test
    public void test_setAccountMemorySeat_OperationStatusFailureWithRemoteException()
            throws NoSuchFieldException, IllegalAccessException, RemoteException {
        Field field = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountServiceInterface");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceInterface);
        when(mPersonalAccountServiceInterface
                .setAccountMemorySeat(2, 1))
                .thenThrow(RemoteException.class);
        assertEquals(PersonalAccountConstants.OperationStatus.FAILURE, mPersonalAccountServiceInterfaceManager
                .setAccountMemorySeat(2, 1));
    }

    /**
     * @brief Test case to check setAccountAvatar() method On Operation Status Failure
     * with invalid avatar id
     */
    @Test
    public void test_setAccountAvatar_OperationStatusFailureWithInvalidAvatar() {
        Assert.assertEquals(PersonalAccountConstants.OperationStatus.FAILURE, mPersonalAccountServiceInterfaceManager
                .setAccountAvatar(2, 1544));
    }

    /**
     * @brief Test case to check setAccountAvatar() method with success
     */
    @Test
    public void test_setAccountAvatar_OperationStatusSuccessWithValidAvatar()
            throws NoSuchFieldException, IllegalAccessException, RemoteException {
        Field field = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountServiceInterface");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceInterface);
        when(mPersonalAccountServiceInterface.setAccountAvatar(2, 1))
                .thenReturn(PersonalAccountConstants.OperationStatus.SUCCESS);
        assertEquals(PersonalAccountConstants.OperationStatus.SUCCESS, mPersonalAccountServiceInterfaceManager
                .setAccountAvatar(2, 1));
    }

    /**
     * @brief Test case to check setAccountAvatar() method with RemoteException
     */
    @Test
    public void test_setAccountAvatar_OperationStatusFailureWithRemoteException()
            throws NoSuchFieldException, IllegalAccessException, RemoteException {
        Field field = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountServiceInterface");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceInterface);
        when(mPersonalAccountServiceInterface.setAccountAvatar(2, 1))
                .thenThrow(RemoteException.class);
        assertEquals(PersonalAccountConstants.OperationStatus.FAILURE, mPersonalAccountServiceInterfaceManager
                .setAccountAvatar(2, 1));
    }

    /**
     * @brief Test case to check setProfileOrder() method with success
     */
    @Test
    public void test_setProfileOrder_OperationStatusSuccessWithProfileOrder()
            throws NoSuchFieldException, IllegalAccessException, RemoteException {
        Field field = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountServiceInterface");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceInterface);
        List<String> profileOrderTest = Arrays.asList("Driver2", "Driver1", "Driver3");
        when(mPersonalAccountServiceInterface.setAccountOrder(profileOrderTest))
                .thenReturn(PersonalAccountConstants.OperationStatus.SUCCESS);
        assertEquals(PersonalAccountConstants.OperationStatus.SUCCESS, mPersonalAccountServiceInterfaceManager
                .setProfileOrder(profileOrderTest));
    }

    /**
     * @brief Test case to check setProfileOrder() method with null
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     */
    @Test
    public void test_setProfileOrder_null() throws NoSuchFieldException, IllegalAccessException {
        Field field = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountServiceInterface");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterfaceManager, null);
        List<String> profileOrderTest = new ArrayList<>();
        mPersonalAccountServiceInterfaceManager.setProfileOrder(profileOrderTest);
    }

    /**
     * @brief Test case to check setProfileOrder() method with failure
     */
    @Test
    public void test_setProfileOrder_OperationStatusFailureWithNoProfileOrder()
            throws NoSuchFieldException, IllegalAccessException, RemoteException {
        Field field = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountServiceInterface");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceInterface);
        List<String> profileOrderTest = new ArrayList<>();
        when(mPersonalAccountServiceInterface.setAccountOrder(profileOrderTest))
                .thenReturn(PersonalAccountConstants.OperationStatus.FAILURE);
        assertEquals(PersonalAccountConstants.OperationStatus.FAILURE, mPersonalAccountServiceInterfaceManager
                .setProfileOrder(profileOrderTest));
    }

    /**
     * @brief Test case to check setProfileOrder() method with invalid profile order
     */
    @Test
    public void test_setProfileOrder_OperationStatusFailureWithInvalidProfileOrder()
            throws NoSuchFieldException, IllegalAccessException, RemoteException {
        List<String> profileOrderTest = Arrays.asList("Driver2", " ", "Driver3");
        Field field = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountServiceInterface");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceInterface);
        when(mPersonalAccountServiceInterface.setAccountOrder(profileOrderTest))
                .thenReturn(PersonalAccountConstants.OperationStatus.FAILURE);
        assertEquals(PersonalAccountConstants.OperationStatus.FAILURE, mPersonalAccountServiceInterfaceManager
                .setProfileOrder(profileOrderTest));
    }

    /**
     * @brief Test case to check setProfileAvatar() method with invalid profile
     */
    @Test
    public void test_deleteProfile_FailureWithInvalidProfile() {
        Assert.assertEquals(PersonalAccountConstants.OperationStatus.FAILURE, mPersonalAccountServiceInterfaceManager
                .deleteAccount(2));
    }

    /**
     * @brief Test case to check setProfileAvatar() method with valid profile
     */
    @Test
    public void test_deleteProfile_SuccessWithValidProfile()
            throws NoSuchFieldException, IllegalAccessException, RemoteException {
        Field field = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountServiceInterface");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceInterface);
        when(mPersonalAccountServiceInterface.deleteAccount(2))
                .thenReturn(PersonalAccountConstants.OperationStatus.SUCCESS);
        assertEquals(PersonalAccountConstants.OperationStatus.SUCCESS, mPersonalAccountServiceInterfaceManager
                .deleteAccount(2));
    }

    /**
     * @brief Test case to check setProfileAvatar() method with RemoteException
     */
    @Test
    public void test_deleteProfile_FailureWithRemoteException()
            throws NoSuchFieldException, IllegalAccessException, RemoteException {
        Field field = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountServiceInterface");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceInterface);
        when(mPersonalAccountServiceInterface.deleteAccount(2))
                .thenThrow(RemoteException.class);
        assertEquals(PersonalAccountConstants.OperationStatus.FAILURE, mPersonalAccountServiceInterfaceManager
                .deleteAccount(2));
    }

    /**
     * @brief Test case to check onServiceDisconnected()
     */
    @Test(expected = IllegalArgumentException.class)
    public void test_onServiceDisconnected() throws Exception {
        IPersonalAccountListener mIPersonalAccountListener = Mockito.mock(IPersonalAccountListener.class);
        Field field = mPersonalAccountServiceInterfaceManager
                .getClass().getDeclaredField("mPersonalAccountServiceConnection");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceConnection);
        mPersonalAccountServiceConnection.onServiceDisconnected(mComponentName);
        verify(mPersonalAccountServiceCallback, atMost(1))
                .unRegisterCallback(mIPersonalAccountListener);
    }

    /**
     * @brief Test case to check onServiceDisconnected()
     */
    @Test(expected = IllegalArgumentException.class)
    public void test_onServiceDisconnected_WithRemoteExceptn() throws NoSuchFieldException,
            IllegalAccessException,
            NoSuchMethodException, InvocationTargetException, RemoteException {
        IPersonalAccountListener mIPersonalAccountListener = Mockito.mock(IPersonalAccountListener.class);
        Field field = mPersonalAccountServiceInterfaceManager
                .getClass().getDeclaredField("mPersonalAccountServiceConnection");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceConnection);
        mPersonalAccountServiceConnection.onServiceDisconnected(mComponentName);
        Field privateFiled1 = mPersonalAccountServiceInterfaceManager
                .getClass().getDeclaredField("mProfileServiceCallback");
        privateFiled1.setAccessible(true);
        privateFiled1.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceCallback);
        mPersonalAccountServiceCallback.unRegisterCallback(mIPersonalAccountListener);

        Object fieldValue = field.get(mPersonalAccountServiceInterfaceManager);
        Method mMethod = fieldValue.getClass()
                .getDeclaredMethod("onServiceDisconnected",
                        new Class[]{ComponentName.class});
        mMethod.invoke(fieldValue, mComponentName);
    }

    /**
     * @brief Test case to check getDistractionJudgementState() with IDDControlService null.
     */
    @Test
    public void test_getDistractionJudgementState_WithNullIDDControl() throws NoSuchFieldException, IllegalAccessException {
        Field field1 = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountServiceInterface");
        field1.setAccessible(true);
        field1.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceInterface);
        Assert.assertNotNull(mPersonalAccountServiceInterfaceManager.getDistractionJudgementState());
    }

    /**
     * @brief Test case to check updateValueToProfilePropertyPool().
     */
    @Test
    public void test_updateValueToProfilePropertyPool() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException {
        Method method = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredMethod("updateValueToProfilePropertyPool", int.class, int.class);
        method.setAccessible(true);
    }

    /**
     * @brief Test case to check bindProfileService().
     */
    @Test(expected = IllegalArgumentException.class)
    public void test_bindProfileService() throws NoSuchFieldException, IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {
        ServiceConnection mPersonalAccountServiceConnection = Mockito.spy(ServiceConnection.class);
        Intent mIntent = Mockito.spy(Intent.class);
        Context mcontext = Mockito.spy(Context.class);
        Field privateFiled = mPersonalAccountServiceInterfaceManager
                .getClass().getDeclaredField("mPersonalAccountServiceConnection");
        privateFiled.setAccessible(true);
        privateFiled.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceConnection);
        mcontext.bindService(mIntent, mPersonalAccountServiceConnection, Context
                .BIND_AUTO_CREATE);
        mPersonalAccountServiceInterfaceManager.bindServices(mContext);
        Method method = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredMethod("bindProfileService", Context.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountServiceInterfaceManager, mcontext);
    }

    /**
     * @brief Test case to check onServiceConnected()
     */
    @Test(expected = IllegalArgumentException.class)
    public void test_onServiceconnected() throws NoSuchFieldException, IllegalAccessException {
        Field privateFiled = mPersonalAccountServiceInterfaceManager
                .getClass().getDeclaredField("mPersonalAccountServiceConnection");
        privateFiled.setAccessible(true);
        privateFiled.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceConnection);
        mPersonalAccountServiceConnection.onServiceConnected(mComponentName, mIBinder);
    }

    /**
     * @brief method to test switchToLastActiveProfile() success.
     */
    @Test
    public void test_switchToLastActiveProfile_Success() throws NoSuchFieldException,
            IllegalAccessException, RemoteException {
        Field field = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountServiceInterface");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceInterface);
        when(mPersonalAccountServiceInterface.switchToLastActiveAccount())
                .thenReturn(PersonalAccountConstants.OperationStatus.SUCCESS);
        Assert.assertEquals(PersonalAccountConstants.OperationStatus.SUCCESS, mPersonalAccountServiceInterfaceManager
                .switchToLastActiveAccount());
    }

    /**
     * @brief method to test switchToLastActiveProfile() failure.
     */
    @Test
    public void test_switchToLastActiveProfile_Failure() {
        Assert.assertNotNull(mPersonalAccountServiceInterfaceManager.switchToLastActiveAccount());
    }

    /**
     * @brief method to test switchToLastActiveProfile() failure with RemoteException.
     */
    @Test
    public void test_switchToLastActiveProfile_FailureWithRemoteException()
            throws NoSuchFieldException, IllegalAccessException, RemoteException {
        Field field = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountServiceInterface");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceInterface);
        when(mPersonalAccountServiceInterface.switchToLastActiveAccount())
                .thenThrow(RemoteException.class);
        Assert.assertEquals(PersonalAccountConstants.OperationStatus.FAILURE, mPersonalAccountServiceInterfaceManager
                .switchToLastActiveAccount());
    }

    /**
     * @brief method to test notifyProfilePropertyChange().
     */
    @Test(expected = InvocationTargetException.class)
    public void test_notifyProfilePropertyChange() throws Exception {
        Field field = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountPropertyListener");
        field.setAccessible(true);
        Object o = field.get(mPersonalAccountServiceInterfaceManager);
        Method method = o.getClass().getDeclaredMethod("notifyProfilePropertyChange", int.class,
                int.class, int.class);
        method.setAccessible(true);
        method.invoke(o, 0, 0, 1);
    }

    /**
     * @brief method to test notifyRestrictionStateChange().
     */
    @Test
    public void test_notifyRestrictionStateChange() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        Field field = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountPropertyListener");
        field.setAccessible(true);
        Object o = field.get(mPersonalAccountServiceInterfaceManager);
        Method method = o.getClass().getDeclaredMethod("notifyRestrictionStateChange", int.class,
                int.class);
        method.setAccessible(true);
        method.invoke(o, 0, 1);
    }

    /**
     * @brief method to test onTuneKnobBrowseEnter().
     */
    @Test
    public void test_onTuneKnobBrowseEnter() throws Exception {
        Field field = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountKeyCallbackListener");
        field.setAccessible(true);
        Object o = field.get(mPersonalAccountServiceInterfaceManager);
        List<PersonalAvatarData> avatarList = new ArrayList<>();
        when(mPersonalAccountServiceInterface.getAvatarByCategory("Text"))
                .thenReturn(avatarList);
        Assert.assertNotNull(mPersonalAccountServiceInterfaceManager
                .getAvatarByCategory("text"));
        Method method = o.getClass().getDeclaredMethod("onTuneKnobBrowseEnter");
        method.setAccessible(true);
        method.invoke(o);
    }

    /**
     * @brief method to test onTuneKnobScrollRight().
     */
    @Test
    public void test_onTuneKnobScrollRight() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        Field field = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountKeyCallbackListener");
        field.setAccessible(true);
        Object o = field.get(mPersonalAccountServiceInterfaceManager);
        Method method = o.getClass().getDeclaredMethod("onTuneKnobScrollRight", int.class);
        method.setAccessible(true);
        method.invoke(o, 1);
    }

    /**
     * @brief method to test onTuneKnobScrollLeft().
     */
    @Test
    public void test_onTuneKnobScrollLeft() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        Field field = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountKeyCallbackListener");
        field.setAccessible(true);
        Object o = field.get(mPersonalAccountServiceInterfaceManager);
        Method method = o.getClass().getDeclaredMethod("onTuneKnobScrollLeft", int.class);
        method.setAccessible(true);
        method.invoke(o, 1);
    }

    /**
     * @brief method to test noScreenOffEvent
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     * @throws NoSuchMethodException
     * @throws InvocationTargetException
     */
    @Test
    public void test_noScreenOffEvent() throws NoSuchFieldException, IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        Field field = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountKeyCallbackListener");
        field.setAccessible(true);
        Object o = field.get(mPersonalAccountServiceInterfaceManager);
        Method method = o.getClass().getDeclaredMethod("onScreenOffEvent");
        method.setAccessible(true);
        method.invoke(o);
    }

    /**
     * @brief method to test onServiceConnected().
     */
    @Test(expected = InvocationTargetException.class)
    public void test_onServiceConnected() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException,
            RemoteException {
        ComponentName name = Mockito.mock(ComponentName.class);
        IBinder binder = Mockito.mock(IBinder.class);
        Field field = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountServiceConnection");
        field.setAccessible(true);
        Field field1 = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountServiceCallback");
        field1.setAccessible(true);
        field1.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceCallback);
        when(mPersonalAccountServiceCallback.registerSyncConnection()).thenReturn(mPersonalAccountServiceInterface);
        Object o = field.get(mPersonalAccountServiceInterfaceManager);
        Method method = o.getClass().getDeclaredMethod("onServiceConnected", ComponentName.class, IBinder.class);
        method.setAccessible(true);
        method.invoke(o, name, binder);
    }

    /**
     * @brief method to test onServiceDisconnected().
     */
    @Test
    public void test_onServiceDisconnected_ServiceConnection() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException,
            RemoteException {
        ComponentName name = Mockito.mock(ComponentName.class);
        Field field = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountServiceConnection");
        field.setAccessible(true);
        Field field1 = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountServiceCallback");
        field1.setAccessible(true);
        field1.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceCallback);
        when(mPersonalAccountServiceCallback.registerSyncConnection()).thenReturn(mPersonalAccountServiceInterface);
        Object o = field.get(mPersonalAccountServiceInterfaceManager);
        Method method = o.getClass().getDeclaredMethod("onServiceDisconnected", ComponentName.class);
        method.setAccessible(true);
//        method.invoke(o,name);
    }

    /**
     * @brief method to test bindServices
     */
    @Test
    public void test_bindServices() {
        mPersonalAccountServiceInterfaceManager.bindServices(mContext);
    }

    /**
     * @brief method to test unBindServices
     */
    @Test
    public void test_unBindServices() throws Exception {
        mPersonalAccountServiceInterfaceManager.unBindServices(mContext);
    }

    /**
     * @brief method to test isMemorySeatApplicable
     */
    @Test
    public void test_isMemorySeatApplicable() throws Exception {
        mPersonalAccountServiceInterfaceManager.isMemorySeatApplicable(1);
        Mockito.doThrow(new RemoteException()).when(mPersonalAccountServiceInterface).getMemorySeatProxiAvailability(1);
    }

    /**
     * @brief method to test getAvatarByCategory
     */
    @Test
    public void test_getAvatarByCategory() {
        mPersonalAccountServiceInterfaceManager.getAvatarByCategory("Text");
    }

    /**
     * @brief method to test onAccountSwitching
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     * @throws RemoteException
     */
    @Test
    public void test_onAccountSwitching() throws NoSuchFieldException, IllegalAccessException, RemoteException {

        Field field1 = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountServiceInterface");
        field1.setAccessible(true);
        field1.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceInterface);

        PersonalAccountData personalAccountData1 = Mockito.mock(PersonalAccountData.class);
        personalAccountData1.setId(1);
        personalAccountData1.setSelected(1);
        personalAccountData1.setName("aaa");
        personalAccountData1.setMemorySeat(1);
        personalAccountData1.setPopUpSize(1);
        PersonalAccountData personalAccountData2 = Mockito.mock(PersonalAccountData.class);
        personalAccountData2.setId(1);
        personalAccountData2.setSelected(1);
        personalAccountData2.setName("aaa");
        personalAccountData2.setMemorySeat(1);
        personalAccountData2.setPopUpSize(1);

        mPersonalAccountDataList.add(personalAccountData1);
        mPersonalAccountDataList.add(personalAccountData2);
        mPersonalAccountServiceInterfaceManager.onAccountSwitching(1);
    }

    /**
     * @brief method to test test playBonkTone
     * @throws IllegalAccessException
     * @throws NoSuchFieldException
     */
    @Test
    public void test_playBonkTone() throws IllegalAccessException, NoSuchFieldException {
        Field field1 = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountServiceInterface");
        field1.setAccessible(true);
        field1.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceInterface);
        mPersonalAccountServiceInterfaceManager.playBonkTone();
    }

    /**
     * @brief method to test getVehicleModel
     * @throws IllegalAccessException
     * @throws NoSuchFieldException
     */
    @Test
    public void test_getVehicleModel() throws IllegalAccessException, NoSuchFieldException {
        Field field1 = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountServiceInterface");
        field1.setAccessible(true);
        field1.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceInterface);
        mPersonalAccountServiceInterfaceManager.getVehicleModel();
    }

    /**
     * @brief method to test tuneKnobRegister
     * @throws IllegalAccessException
     * @throws NoSuchFieldException
     * @throws RemoteException
     */
    @Test
    public void test_tuneKnobRegister() throws IllegalAccessException, NoSuchFieldException, RemoteException {
        Field field1 = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountServiceInterface");
        field1.setAccessible(true);
        field1.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceInterface);
        mPersonalAccountServiceInterfaceManager.tuneKnobRegisterService();
    }

    /**
     * @brief method to test tuneKnobUnRegister
     * @throws Exception
     */
    @Test
    public void test_tuneKnobUnRegister() throws Exception {
        Field field1 = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountServiceInterface");
        field1.setAccessible(true);
        field1.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceInterface);
        mPersonalAccountServiceInterface.tuneKnobUnRegisterService();
    }

    /**
     * @brief method to test setFullScreenStatus
     */
    @Test
    public void test_setFullScreenStatus() {
        mPersonalAccountServiceInterfaceManager.setFullScreenStatus(true);
    }

    /**
     * @brief method to test getFullScreenStatus
     */
    @Test
    public void test_getFullScreenStatus() {
        mPersonalAccountServiceInterfaceManager.getFullScreenStatus();
    }

    /**
     * @brief method to test getRestrictionStatus
     */
    @Test
    public void test_getRestrictionStatus() {
        mPersonalAccountServiceInterfaceManager.getRestrictionStatus();
    }

    /**
     * @throws RemoteException
     * @brief method to test backKeyUnRegisterService
     */
    @Test
    public void test_backKeyUnRegisterService() throws Exception {
        mPersonalAccountServiceInterfaceManager.backKeyUnRegisterService();
    }

    /**
     * @throws RemoteException
     * @brief method to test backKeyRegisterService
     */
    @Test
    public void test_backKeyRegisterService() throws RemoteException {
        mPersonalAccountServiceInterfaceManager.backKeyRegisterService();
    }

    /**
     * @brief method to test getValetModePinNumber
     */
    @Test
    public void test_getValetModePinNumber() {
        mPersonalAccountServiceInterfaceManager.getValetModePinNumber();
    }

    /**
     * @brief method to test deactivateValetMode
     */
    @Test
    public void test_deactivateValetMode() {
        mPersonalAccountServiceInterfaceManager.deactivateValetMode();
    }

    /**
     * @brief method to test activateValetMode
     */
    @Test
    public void test_activateValetMode() {
        mPersonalAccountServiceInterfaceManager.activateValetMode();
    }

    /**
     * @brief method to test getValetModeStatus
     */
    @Test
    public void test_getValetModeStatus() {
        mPersonalAccountServiceInterfaceManager.getValetModeStatus();
    }

    /**
     * @brief method to test_getAccountSwitchStatus
     */
    @Test
    public void test_getAccountSwitchStatus() {
        mPersonalAccountServiceInterfaceManager.getAccountSwitchStatus();
    }

    /**
     * @brief method to test startTimer
     */
    @Test
    public void test_startTimer() {
        mPersonalAccountServiceInterfaceManager.startTimer();
    }

    /**
     * @brief method to test getTimerRunningStatus
     */
    @Test
    public void test_getTimerRunningStatus() {
        mPersonalAccountServiceInterfaceManager.getTimerRunningStatus();
    }

    /**
     * @brief method to test getTopActivity
     */
    @Test
    public void test_getTopActivity() {
        mPersonalAccountServiceInterfaceManager.getTopActivity();
    }

    /**
     * @brief method to test nullifyActivityContext
     */
    @Test
    public void test_nullifyActivityContext() {
        mPersonalAccountServiceInterfaceManager.nullifyActivityContext();
    }

    /**
     * @brief method to test setLastActiveProfileScreen
     */
    @Test
    public void test_setLastActiveProfileScreen() {
        mPersonalAccountServiceInterfaceManager.setLastActiveProfileScreen(1);
    }

    /**
     * @brief method to test getLastActiveProfileScreen
     */
    @Test
    public void test_getLastActiveProfileScreen() {
        mPersonalAccountServiceInterfaceManager.getLastActiveProfileScreen();
    }

    /**
     * @brief method to test changeAccountMemorySeat
     */
    @Test
    public void test_changeAccountMemorySeat() throws Exception {
        mPersonalAccountServiceInterfaceManager.changeAccountMemorySeat(1, 1);
    }

    /**
     * @brief method to test setValetModePinNumber
     */
    @Test
    public void test_setValetModePinNumber() throws Exception {
        mPersonalAccountServiceInterfaceManager.setValetModePinNumber("1234");
        Mockito.doThrow(RemoteException.class).when(mPersonalAccountServiceInterface).setValetModePinNumber("1234");
    }

    /**
     * @brief method to test setHardKeyMemorySeatToAccount
     */
    @Test
    public void test_setHardKeyMemorySeatToAccount() {
        mPersonalAccountServiceInterfaceManager.setHardKeyMemorySeatToAccount(1, 1);
    }

    /**
     * @brief method to test playKeyPressTone
     */
    @Test
    public void test_playKeyPressTone() {
        mPersonalAccountServiceInterfaceManager.playKeyPressTone();
    }

    /**
     * @brief method to test playKeyPressTone
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     * @throws RemoteException
     */
    @Test
    public void test_playKey_PressTone()
            throws NoSuchFieldException, IllegalAccessException, RemoteException {
        Field field = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountServiceInterface");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceInterface);
        mPersonalAccountServiceInterfaceManager.playKeyPressTone();
    }

    /**
     * @brief method to test getCurrentCpaAccountName
     */
    @Test
    public void test_getCurrentCpaAccountName() throws Exception {
        Field field = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountServiceInterface");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceInterface);
        mPersonalAccountServiceInterfaceManager.getCurrentCpaAccountName();
    }


    /**
     * @brief method to test onEisStateChangeEvent
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     * @throws NoSuchMethodException
     * @throws InvocationTargetException
     */
    @Test
    public void test_onEisStateChangeEvent() throws NoSuchFieldException, IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        Field field = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountKeyCallbackListener");
        field.setAccessible(true);
        Object o = field.get(mPersonalAccountServiceInterfaceManager);
        Method method = o.getClass().getDeclaredMethod("onEisStateChangeEvent");
        method.setAccessible(true);
        method.invoke(o);
    }

    /**
     * @brief method to test onBackPress
     * @throws Exception
     */
    @Test
    public void test_onBackPress() throws Exception {
        Field field = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountKeyCallbackListener");
        field.setAccessible(true);
        Object o = field.get(mPersonalAccountServiceInterfaceManager);
        Method method = o.getClass().getDeclaredMethod("onBackPress");
        method.setAccessible(true);
        method.invoke(o);
    }

    /**
     * @brief method to test onBlackScreen
     * @throws Exception
     */
    @Test
    public void test_onBlackScreen() throws Exception {
        Field field = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountKeyCallbackListener");
        field.setAccessible(true);
        Object o = field.get(mPersonalAccountServiceInterfaceManager);
        Method method = o.getClass().getDeclaredMethod("onBlackScreen");
        method.setAccessible(true);
        method.invoke(o);
    }

    /**
     * @brief method to test addKeepCurrentRestoreDefaultDetailsForValid
     */
    @Test
    public void test_addKeepCurrentRestoreDefaultDetailsForValid() {
        Assert.assertEquals(PersonalAccountConstants.OperationStatus.FAILURE, mPersonalAccountServiceInterfaceManager.addKeepCurrentRestoreDefaultDetails(1, 1));
    }

    /**
     * @brief method to test addKeepCurrentRestoreDefaultDetailsForInvalid
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     * @throws RemoteException
     */
    @Test
    public void test_addKeepCurrentRestoreDefaultDetailsForInvalid()
            throws NoSuchFieldException, IllegalAccessException, RemoteException {
        Field field = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountServiceInterface");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceInterface);
        when(mPersonalAccountServiceInterface.addKeepCurrentRestoreDefaultDetails(1, 1))
                .thenReturn(PersonalAccountConstants.OperationStatus.SUCCESS);
        assertEquals(PersonalAccountConstants.OperationStatus.SUCCESS, mPersonalAccountServiceInterfaceManager
                .addKeepCurrentRestoreDefaultDetails(1, 2));
    }

    /**
     * @brief method to test getAvatarbycategory_SuccessWithEmptyAvatarList
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     * @throws RemoteException
     */
    @Test
    public void test_getAvatarbycategory_SuccessWithEmptyAvatarList() throws NoSuchFieldException
            , IllegalAccessException, RemoteException {
        List<PersonalAvatarData> avatarList = new ArrayList<>();
        Field field = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountServiceInterface");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceInterface);
        when(mPersonalAccountServiceInterface.getAvatarByCategory("Text"))
                .thenReturn(avatarList);
        Assert.assertNotNull(mPersonalAccountServiceInterfaceManager
                .getAvatarByCategory("text"));
    }

    /**
     * @brief method to test getAvatarbycategory_FailureWithRemoteException
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     * @throws RemoteException
     */
    @Test
    public void test_getAvatarbycategory_FailureWithRemoteException() throws NoSuchFieldException,
            IllegalAccessException, RemoteException {
        Field field = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountServiceInterface");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceInterface);
        when(mPersonalAccountServiceInterface.getAvatarByCategory("text"))
                .thenThrow(RemoteException.class);
        Assert.assertNotNull(mPersonalAccountServiceInterfaceManager
                .getAvatarByCategory("text"));
    }


    /**
     * @brief method to test getAvailableAvatarCategory_SuccessWithEmptyAvatarList
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     * @throws RemoteException
     */
    @Test
    public void test_getAvailableAvatarCategory_SuccessWithEmptyAvatarList() throws NoSuchFieldException
            , IllegalAccessException, RemoteException {
        List<PersonalAvatarData> avatarList = new ArrayList<>();
        Field field = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountServiceInterface");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceInterface);
        when(mPersonalAccountServiceInterface.getAvatarCategories(true, 1))
                .thenReturn(avatarList);
        Assert.assertNotNull(mPersonalAccountServiceInterfaceManager.getAvailableAvatarCategory(true, 1));
    }

    /**
     * @brief method to test getAvailableAvatarCategory_FailureWithRemoteException
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     * @throws RemoteException
     */
    @Test
    public void test_getAvailableAvatarCategory_FailureWithRemoteException() throws NoSuchFieldException,
            IllegalAccessException, RemoteException {
        Field field = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountServiceInterface");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceInterface);
        when(mPersonalAccountServiceInterface.getAvatarCategories(true, 1))
                .thenThrow(RemoteException.class);
        Assert.assertNotNull(mPersonalAccountServiceInterfaceManager.getAvailableAvatarCategory(true, 1));
    }


    /**
     * @brief method to test setHardKeyMemorySeatToAccount_OperationStatusFailureWithInvalidAvatar
     */
    @Test
    public void test_setHardKeyMemorySeatToAccount_OperationStatusFailureWithInvalidAvatar() {
        Assert.assertEquals(PersonalAccountConstants.OperationStatus.FAILURE, mPersonalAccountServiceInterfaceManager
                .setHardKeyMemorySeatToAccount(2, 1544));
    }

    /**
     * @brief Test case to check setHardKeyMemorySeatToAccount() method with success
     */
    @Test
    public void test_setHardKeyMemorySeatToAccount_OperationStatusSuccessWithValidAvatar()
            throws NoSuchFieldException, IllegalAccessException, RemoteException {
        Field field = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountServiceInterface");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceInterface);
        when(mPersonalAccountServiceInterface.setHardKeyMemorySeatToAccount(2, 1))
                .thenReturn(PersonalAccountConstants.OperationStatus.SUCCESS);
        assertEquals(PersonalAccountConstants.OperationStatus.SUCCESS, mPersonalAccountServiceInterfaceManager
                .setHardKeyMemorySeatToAccount(2, 1));
    }

    /**
     * @brief Test case to check setHardKeyMemorySeatToAccount() method with RemoteException
     */
    @Test
    public void test_setHardKeyMemorySeatToAccount_OperationStatusFailureWithRemoteException()
            throws NoSuchFieldException, IllegalAccessException, RemoteException {
        Field field = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountServiceInterface");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceInterface);
        when(mPersonalAccountServiceInterface.setHardKeyMemorySeatToAccount(2, 1))
                .thenThrow(RemoteException.class);
        Assert.assertEquals(PersonalAccountConstants.OperationStatus.FAILURE, mPersonalAccountServiceInterfaceManager
                .setHardKeyMemorySeatToAccount(2, 1));
    }

    /**
     * @brief Test case to check getDistractionJudgementState() method with RemoteException
     */
    @Test
    public void test_getDistractionJudgementState_OperationStatusFailureWithRemoteException()
            throws Exception {
        Field field = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountServiceInterface");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceInterface);
        when(mPersonalAccountServiceInterface.getDriverDistractionState())
                .thenThrow(RemoteException.class);
        Assert.assertEquals(PersonalAccountConstants.OperationStatus.SUCCESS, mPersonalAccountServiceInterfaceManager
                .getDistractionJudgementState());
    }


    /**
     * @brief Test case to check getVehicleModel() method with RemoteException
     */
    @Test
    public void test_getVehicleModel_OperationStatusFailureWithRemoteException()
            throws Exception {
        Field field = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountServiceInterface");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceInterface);
        when(mPersonalAccountServiceInterface.getVehicleModel())
                .thenThrow(RemoteException.class);
        Assert.assertEquals(PersonalAccountConstants.OperationStatus.SUCCESS, mPersonalAccountServiceInterfaceManager
                .getVehicleModel());
    }

    /**
     * @brief Test case to check getLastActiveProfileScreen() method with RemoteException
     * @throws Exception
     */
    @Test
    public void test_getLastActiveProfileScreen_OperationStatusFailureWithRemoteException()
            throws Exception {
        Field field = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountServiceInterface");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceInterface);
        when(mPersonalAccountServiceInterface.getLastActiveProfileScreen())
                .thenThrow(RemoteException.class);
        Assert.assertEquals(PersonalAccountConstants.OperationStatus.SUCCESS, mPersonalAccountServiceInterfaceManager
                .getLastActiveProfileScreen());
    }

    /**
     * @brief Test case to check activateValetMode() method with RemoteException
     */
    @Test
    public void test_activateValetMode_OperationStatusFailureWithRemoteException()
            throws NoSuchFieldException, IllegalAccessException, RemoteException {
        Field field = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountServiceInterface");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceInterface);
        when(mPersonalAccountServiceInterface.activateValetMode())
                .thenThrow(RemoteException.class);
        Assert.assertEquals(PersonalAccountConstants.OperationStatus.FAILURE, mPersonalAccountServiceInterfaceManager
                .activateValetMode());
    }

    /**
     * @brief Test case to check deactivateValetMode() method with RemoteException
     * @throws Exception
     */
    @Test
    public void test_deactivateValetMode_OperationStatusFailureWithRemoteException()
            throws Exception {
        Field field = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountServiceInterface");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceInterface);
        when(mPersonalAccountServiceInterface.deactivateValetMode())
                .thenThrow(RemoteException.class);
        Assert.assertEquals(PersonalAccountConstants.OperationStatus.FAILURE, mPersonalAccountServiceInterfaceManager
                .deactivateValetMode());
    }

    /**
     * @brief Test case to check getValetModeStatus() method with RemoteException
     * @throws Exception
     */
    @Test
    public void test_getValetModeStatus_OperationStatusFailureWithRemoteException()
            throws Exception {
        Field field = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountServiceInterface");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceInterface);
        when(mPersonalAccountServiceInterface.valetModeStatus())
                .thenThrow(RemoteException.class);
        Assert.assertEquals(PersonalAccountConstants.OperationStatus.SUCCESS, mPersonalAccountServiceInterfaceManager
                .getValetModeStatus());
    }

    /**
     * @brief Test case to check getAccountSwitchStatus() method with RemoteException
     * @throws Exception
     */
    @Test
    public void test_getAccountSwitchStatus_OperationStatusFailureWithRemoteException()
            throws Exception {
        Field field = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountServiceInterface");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceInterface);
        when(mPersonalAccountServiceInterface.accountSwitchStatus())
                .thenThrow(RemoteException.class);
        Assert.assertEquals(PersonalAccountConstants.OperationStatus.SUCCESS, mPersonalAccountServiceInterfaceManager
                .getAccountSwitchStatus());
    }

    /**
     * @brief Test case to check getTimerRunningStatus() method with RemoteException
     * @throws Exception
     */
    @Test
    public void test_getTimerRunningStatus_OperationStatusFailureWithRemoteException()
            throws Exception {
        Field field = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountServiceInterface");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceInterface);
        when(mPersonalAccountServiceInterface.getTimerRunningStatus())
                .thenThrow(RemoteException.class);
        Assert.assertEquals(PersonalAccountConstants.OperationStatus.SUCCESS, mPersonalAccountServiceInterfaceManager
                .getTimerRunningStatus());
    }

    /**
     * @brief Test case to check setProfileOrder() method with RemoteException
     * @throws Exception
     */
    @Test
    public void test_setProfileOrder_OperationStatusFailureWithRemoteException()
            throws Exception {
        List<String> accountOrder = new ArrayList<>();
        Field field = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountServiceInterface");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceInterface);
        when(mPersonalAccountServiceInterface.setAccountOrder(accountOrder))
                .thenThrow(RemoteException.class);
        Assert.assertEquals(PersonalAccountConstants.OperationStatus.FAILURE, mPersonalAccountServiceInterfaceManager
                .setProfileOrder(accountOrder));
    }

    /**
     * @brief Test case to check addKeepCurrentRestoreDefaultDetails() method with RemoteException
     * @throws Exception
     */
    @Test
    public void test_addKeepCurrentRestoreDefaultDetails_OperationStatusFailureWithRemoteException()
            throws Exception {
        Field field = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountServiceInterface");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceInterface);
        when(mPersonalAccountServiceInterface.addKeepCurrentRestoreDefaultDetails(1, 1))
                .thenThrow(RemoteException.class);
        Assert.assertEquals(PersonalAccountConstants.OperationStatus.FAILURE, mPersonalAccountServiceInterfaceManager
                .addKeepCurrentRestoreDefaultDetails(1, 1));
    }


    /**
     * @brief Test case to check addAccount() method with RemoteException
     * @throws Exception
     */
    @Test
    public void test_addAccounts_OperationStatusFailureWithRemoteException()
            throws Exception {
        Field field = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountServiceInterface");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceInterface);
        when(mPersonalAccountServiceInterface.addAccounts("d", 1, 1))
                .thenThrow(RemoteException.class);
        Assert.assertEquals(PersonalAccountConstants.OperationStatus.ADD_PROFILE_FAILED, mPersonalAccountServiceInterfaceManager
                .addAccount("d", 1, 1));
    }

    /**
     * @brief Test case to check changeAccountMemorySeats() method with RemoteException
     * @throws Exception
     */
    @Test
    public void test_changeAccountMemorySeats() throws Exception {
        Field field = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountServiceInterface");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceInterface);
        mPersonalAccountServiceInterfaceManager.changeAccountMemorySeat(1, 1);
        Mockito.doThrow(new RemoteException()).when(mPersonalAccountServiceInterface).changeAccountMemorySeat(1, 1);
        mPersonalAccountServiceInterfaceManager.changeAccountMemorySeat(1, 1);
    }

    /**
     * @brief Test case to check playBonkTones() method with RemoteException
     * @throws Exception
     */
    @Test
    public void test_playBonkTones() throws Exception {
        Field field = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountServiceInterface");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceInterface);
        mPersonalAccountServiceInterfaceManager.playBonkTone();
        Mockito.doThrow(new RemoteException()).when(mPersonalAccountServiceInterface).playBonkTone();
        mPersonalAccountServiceInterfaceManager.playBonkTone();
    }

    /**
     * @brief Test case to check playKeyPressTones() method with RemoteException
     * @throws Exception
     */
    @Test
    public void test_playKeyPressTones() throws Exception {
        Field field = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountServiceInterface");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceInterface);
        mPersonalAccountServiceInterfaceManager.playKeyPressTone();
        Mockito.doThrow(new RemoteException()).when(mPersonalAccountServiceInterface).playKeyPressTone();
        mPersonalAccountServiceInterfaceManager.playKeyPressTone();
    }

    /**
     * @brief method to test notifyAppEvent
     */
    @Test
    public void test_notifyAppEvent() throws Exception {
        Field field = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountServiceInterface");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceInterface);
        mPersonalAccountServiceInterfaceManager.notifyAppEvent(1);
        Mockito.doThrow(new RemoteException()).when(mPersonalAccountServiceInterface).notifyAppEvent(1);
        mPersonalAccountServiceInterfaceManager.notifyAppEvent(1);
    }

    /**
     * @brief Test case to check setValetModePinNumbers() method with RemoteException
     * @throws Exception
     */
    @Test
    public void test_setValetModePinNumbers() throws Exception {
        Field field = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountServiceInterface");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceInterface);
        mPersonalAccountServiceInterfaceManager.setValetModePinNumber("1234");
        Mockito.doThrow(new RemoteException()).when(mPersonalAccountServiceInterface).setValetModePinNumber("1234");
        mPersonalAccountServiceInterfaceManager.setValetModePinNumber("1234");
    }

    /**
     * @brief Test case to check setLastActiveProfileScreens() method with RemoteException
     * @throws Exception
     */
    @Test
    public void test_setLastActiveProfileScreens() throws Exception {
        Field field = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountServiceInterface");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceInterface);
        mPersonalAccountServiceInterfaceManager.setLastActiveProfileScreen(1);
        Mockito.doThrow(new RemoteException()).when(mPersonalAccountServiceInterface).setLastActiveProfileScreen(1);
        mPersonalAccountServiceInterfaceManager.setLastActiveProfileScreen(1);
    }

    /**
     * @brief Test case to check startTimers() method with RemoteException
     * @throws Exception
     */
    @Test
    public void test_startTimers() throws Exception {
        Field field = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountServiceInterface");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceInterface);
        mPersonalAccountServiceInterfaceManager.startTimer();
        Mockito.doThrow(new RemoteException()).when(mPersonalAccountServiceInterface).startTimer();
        mPersonalAccountServiceInterfaceManager.startTimer();
    }

    /**
     * @brief Test case to check backKeyUnRegisterServices() method with RemoteException
     * @throws Exception
     */
    @Test
    public void test_backKeyUnRegisterServices() throws Exception {
        Field field = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountServiceInterface");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceInterface);
        mPersonalAccountServiceInterfaceManager.backKeyUnRegisterService();
    }

    /**
     * @brief Test case to check backKeyRegisterServices() method with RemoteException
     * @throws Exception
     */
    @Test
    public void test_backKeyRegisterServices() throws Exception {
        Field field = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountServiceInterface");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceInterface);
        mPersonalAccountServiceInterfaceManager.backKeyRegisterService();
    }

    /**
     * @brief Test case to check getCurrentCpaAccountNames() method with RemoteException
     * @throws Exception
     */
    @Test
    public void test_getCurrentCpaAccountNames() throws Exception {
        Field field = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountServiceInterface");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceInterface);
        mPersonalAccountServiceInterfaceManager.getCurrentCpaAccountName();
        Mockito.doThrow(new RemoteException()).when(mPersonalAccountServiceInterface).getCurrentCpaAccountName();
        mPersonalAccountServiceInterfaceManager.getCurrentCpaAccountName();
    }

    /**
     * @brief Test case to check getValetModePinNumbers() method with RemoteException
     * @throws Exception
     */
    @Test
    public void test_getValetModePinNumbers() throws Exception {
        Field field = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountServiceInterface");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceInterface);
        mPersonalAccountServiceInterfaceManager.getValetModePinNumber();
        Mockito.doThrow(new RemoteException()).when(mPersonalAccountServiceInterface).getValetModePinNumber();
        mPersonalAccountServiceInterfaceManager.getValetModePinNumber();
    }

    /**
     * @brief Test case to check getTopActivity() method with RemoteException
     * @throws Exception
     */
    @Test
    public void test_getTopActivitys() throws Exception {
        Field field = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountServiceInterface");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceInterface);
        mPersonalAccountServiceInterfaceManager.getTopActivity();
        Mockito.doThrow(new RemoteException()).when(mPersonalAccountServiceInterface).getTopActivity();
        mPersonalAccountServiceInterfaceManager.getTopActivity();
    }

    /**
     * @brief Test case to check isAvatarShapeSquares() method with RemoteException
     * @throws Exception
     */
    @Test
    public void test_isAvatarShapeSquares() throws Exception {
        Field field = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountServiceInterface");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceInterface);
        mPersonalAccountServiceInterfaceManager.isAvatarShapeSquare();
        Mockito.doThrow(new RemoteException()).when(mPersonalAccountServiceInterface).isAvatarShapeSquare();
        mPersonalAccountServiceInterfaceManager.isAvatarShapeSquare();
    }

    /**
     * @brief Test case to check getCloudConnectionStatus() method with RemoteException
     * @throws Exception
     */
    @Test
    public void test_getCloudConnectionStatus() throws Exception {
        Field field = mPersonalAccountServiceInterfaceManager.getClass()
                .getDeclaredField("mPersonalAccountServiceInterface");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceInterfaceManager, mPersonalAccountServiceInterface);
        mPersonalAccountServiceInterfaceManager.getCloudConnectionStatus();
        Mockito.doThrow(new RemoteException()).when(mPersonalAccountServiceInterface).getCloudConnectionStatus();
        mPersonalAccountServiceInterfaceManager.getCloudConnectionStatus();
    }
}
