/**
 * @file PersonalAccountUtilInterfacesTest.java
 * @brief test case for PersonalAccountUtilInterface.class
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED.
 * @author Sandeep CG.
 */
package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.stub;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.personalaccount.PersonalAccountManager;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_ONE;
import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.verify;

/**
 * @brief test case for PersonalAccountServiceCallback.class
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({PersonalAccountManager.class, PersonalAccountUtilInterfaces.class})
public class PersonalAccountUtilInterfacesTest {

    /**
     * instance of PersonalAccountServiceCallback
     */
    @InjectMocks
    private PersonalAccountUtilInterfaces mPersonalAccountUtilInterfaces;
    /**
     * instance of PersonalAccountManager
     */
    @Mock
    private PersonalAccountManager mPersonalAccountManagerInstance;

    /**
     * @brief setUp method to initialize all objects
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(PersonalAccountListenerInterface.class);
        PowerMockito.mockStatic(PersonalAccountManager.class);
        PowerMockito.mockStatic(PersonalAccountUtilInterfaces.class);
        PowerMockito.when(PersonalAccountManager.getAccountManagerInstance()).thenReturn(mPersonalAccountManagerInstance);
        mPersonalAccountUtilInterfaces = new PersonalAccountUtilInterfaces();
    }

    /**
     * @brief method to test getLastProfileSxmKey
     */
    @Test
    public void test_getLastProfileSxmKey() {
        mPersonalAccountUtilInterfaces.getLastProfileSxmKey();
        verify(mPersonalAccountManagerInstance, atLeast(DATA_VALUE_ONE)).getLastKnownSxmKey();
    }

    /**
     * @brief method to test getPersonalAccountDataValues
     */
    @Test
    public void test_getPersonalAccountDataValues() {
        mPersonalAccountUtilInterfaces.getPersonalAccountDataValues();
        verify(mPersonalAccountManagerInstance, atLeast(DATA_VALUE_ONE)).getPersonalAccountDataValues();
    }

    /**
     * @brief method to test getActiveAccountId
     */
    @Test
    public void test_getActiveAccountId() {
        mPersonalAccountUtilInterfaces.getActiveAccountId();
        verify(mPersonalAccountManagerInstance, atLeast(DATA_VALUE_ONE)).getActiveAccountId();
    }

    /**
     * @brief method to test getProfilePreferenceStatus
     */
    @Test
    public void test_getPreferenceSTatus() {
        mPersonalAccountUtilInterfaces.getProfilePreferenceStatus();
        verify(mPersonalAccountManagerInstance, atLeast(DATA_VALUE_ONE)).getProfilePreferenceStatus();
    }

    /**
     * @brief method to test notifyProfilePropertyChangeStatus
     */
    @Test
    public void test_notifyProfilePropertyChangeStatus() {
        mPersonalAccountUtilInterfaces.notifyProfilePropertyChangeStatus(DATA_VALUE_ONE, DATA_VALUE_ONE);
    }

    /**
     * @brief method to test notifyKeyValueChange()
     */
    @Test
    public void test_notifyKeyValueChange() {
        try {
            mPersonalAccountUtilInterfaces.notifyKeyValueChange(DATA_VALUE_ONE, true);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }
}
