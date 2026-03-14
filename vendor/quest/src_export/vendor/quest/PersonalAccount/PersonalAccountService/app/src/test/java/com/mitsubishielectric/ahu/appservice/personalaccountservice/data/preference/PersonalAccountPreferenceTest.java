/**
 * @file VehicleSettingsManagerTest.java
 * @brief This file contains the Junit test cases for VehicleSettingsManager class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Sandeep CG
 */


package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.preference;

import android.content.Context;
import android.content.SharedPreferences;

import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.personalaccount.PersonalAccountManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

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
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_ZERO;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.INVALID_DATA_VALUE;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.verify;

@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, PersonalAccountPreference.class, PersonalAccountPreferenceWrapper.class, PersonalAccountManager.class})
public class PersonalAccountPreferenceTest {
    /**
     * instance of PersonalAccountPreference
     */
    @InjectMocks
    private PersonalAccountPreference mPersonalAccountPreference;
    /**
     * instance of PersonalAccountPreferenceWrapper
     */
    @Mock
    private PersonalAccountPreferenceWrapper mPersonalAccountPreferenceWrapper;
    /**
     * instance of PersonalAccountManager
     */
    @Mock
    private PersonalAccountManager mPersonalAccountManager;
    /**
     * instance of Context
     */
    @Mock
    private Context mContext;
    /**
     * instance of SharedPreferences
     */
    @Mock
    private SharedPreferences mSharedPreferences;
    /**
     * instance of SharedPreferences Editor
     */
    @Mock
    private SharedPreferences.Editor editor;
    /**
     * instance of LogUtility
     */
    @Mock
    private LogUtility mLogUtility;

    /**
     * @brief setUp method to initialize all objects
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(PersonalAccountPreference.class);
        PowerMockito.mockStatic(PersonalAccountManager.class);
        PowerMockito.mockStatic(PersonalAccountPreferenceWrapper.class);
        PowerMockito.when(mContext.getSharedPreferences(anyString(), anyInt())).thenReturn(mSharedPreferences);
        PowerMockito.when(mContext.getSharedPreferences(anyString(), anyInt()).edit()).thenReturn(editor);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.PA_SRV_FUNCTION_ID)).thenReturn(mLogUtility);
        PowerMockito.when(PersonalAccountManager.getAccountManagerInstance()).thenReturn(mPersonalAccountManager);
        mPersonalAccountManager.init(mContext);
        mPersonalAccountPreference = new PersonalAccountPreference(mContext);
        //mPersonalAccountPreferenceWrapper = new PersonalAccountPreferenceWrapper(mContext);
    }

    /**
     * @brief Test case for saveLastActiveProfileScreen
     */
    @Test
    public void test_saveLastActiveProfileScreen() {
        mPersonalAccountPreference.saveLastActiveProfileScreen(DATA_VALUE_ONE);
        verify(editor, atLeast(DATA_VALUE_ONE)).putInt(PersonalAccountServiceConstants
                .LAST_ACTIVE_PROFILE_SCREEN, DATA_VALUE_ONE);
    }

    /**
     * @brief Test case for getLastActiveProfileScreen
     */
    @Test
    public void test_getLastActiveProfileScreen() {
        mPersonalAccountPreference.getLastActiveProfileScreen();
        verify(mSharedPreferences, atLeast(DATA_VALUE_ONE)).getInt(PersonalAccountServiceConstants
                .LAST_ACTIVE_PROFILE_SCREEN, DATA_VALUE_ZERO);
    }

    /**
     * @brief Test case for saveLastCreatedAccountId
     */
    @Test
    public void test_saveLastCreatedAccountId() {
        mPersonalAccountPreference.saveLastCreatedAccountId(1);
        verify(editor, atLeast(DATA_VALUE_ONE)).putInt(PersonalAccountServiceConstants
                .LAST_ACCOUNT_ID, DATA_VALUE_ONE);
    }

    /**
     * @brief Test case for getLastCreatedAccountId
     */
    @Test
    public void test_getLastCreatedAccountId() {
        mPersonalAccountPreference.getLastCreatedAccountId();
        verify(mSharedPreferences, atLeast(DATA_VALUE_ONE)).getInt(PersonalAccountServiceConstants
                .LAST_ACCOUNT_ID, DATA_VALUE_ZERO);
    }

    /**
     * @brief Test case for updateCountryCode
     */
    @Test
    public void test_updateCountryCode() {
        mPersonalAccountPreference.updateCountryCode(DATA_VALUE_ONE);
        verify(editor, atLeast(DATA_VALUE_ONE)).putInt(PersonalAccountServiceConstants
                .LAST_KNOWN_COUNTRY_CODE, DATA_VALUE_ONE);
    }

    /**
     * @brief Test case for getPrevCountryConfig
     */
    @Test
    public void test_getPrevCountryConfig() {
        mPersonalAccountPreference.getPrevCountryConfig();
        verify(mSharedPreferences, atLeast(DATA_VALUE_ONE)).getInt(PersonalAccountServiceConstants
                .LAST_KNOWN_COUNTRY_CODE, INVALID_DATA_VALUE);
    }
}
