/**
 * @file PersonalAccountPreferenceWrapperTest.java
 * @brief This file contains the Junit test cases for PersonalAccountPreferenceWrapper class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Sandeep CG
 */


package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.preference;

import android.content.Context;
import android.content.SharedPreferences;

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
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_TWO;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_ZERO;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.verify;

@RunWith(PowerMockRunner.class)
@PrepareForTest({PersonalAccountPreferenceWrapper.class, LogUtility.class})

public class PersonalAccountPreferenceWrapperTest {

    /**
     * instance of Context
     */
    @Mock
    private Context mContext;

    /**
     * instance of LogUtility
     */
    @Mock
    private LogUtility mLogUtility;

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
     * instance of PersonalAccountPreferenceWrapper
     */
    @InjectMocks
    PersonalAccountPreferenceWrapper mPersonalAccountPreferenceWrapper;

    /**
     * @brief setUp method to initialize all objects
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(PersonalAccountPreferenceWrapper.class);
        PowerMockito.when(mContext.getSharedPreferences(anyString(), anyInt())).thenReturn(mSharedPreferences);
        PowerMockito.when(mContext.getSharedPreferences(anyString(), anyInt()).edit()).thenReturn(editor);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.PA_SRV_FUNCTION_ID)).thenReturn(mLogUtility);
        mPersonalAccountPreferenceWrapper = new PersonalAccountPreferenceWrapper(mContext);

    }
    /**
     * @brief Test case for putIntPref
     */
    @Test
    public void test_putIntPref() {
        mPersonalAccountPreferenceWrapper.putIntPref("test", DATA_VALUE_ONE, DATA_VALUE_ZERO);
        verify(editor, atLeast(DATA_VALUE_ONE)).putInt("test", DATA_VALUE_ONE);
        mPersonalAccountPreferenceWrapper.putIntPref("test", DATA_VALUE_ONE, DATA_VALUE_ONE);
        verify(editor, atLeast(DATA_VALUE_ONE)).putInt("test", DATA_VALUE_ONE);
        mPersonalAccountPreferenceWrapper.putIntPref("test", DATA_VALUE_ONE, DATA_VALUE_TWO);
        verify(editor, atLeast(DATA_VALUE_ONE)).putInt("test", DATA_VALUE_ONE);
    }
    /**
     * @brief Test case for putStringPref
     */
    @Test
    public void test_putStringPref() {
        mPersonalAccountPreferenceWrapper.putStringPref("test", "abc", DATA_VALUE_ZERO);
        verify(editor, atLeast(DATA_VALUE_ONE)).putString("test", "abc");
        mPersonalAccountPreferenceWrapper.putStringPref("test", "abc", DATA_VALUE_ONE);
        verify(editor, atLeast(DATA_VALUE_ONE)).putString("test", "abc");
    }
    /**
     * @brief Test case for getIntPref
     */
    @Test
    public void test_getIntPref() {
        mPersonalAccountPreferenceWrapper.getIntPref("test", DATA_VALUE_ZERO, DATA_VALUE_ZERO);
        verify(mSharedPreferences, atLeast(DATA_VALUE_ONE)).getInt("test", DATA_VALUE_ZERO);
        mPersonalAccountPreferenceWrapper.getIntPref("test", DATA_VALUE_ZERO, DATA_VALUE_ONE);
        verify(mSharedPreferences, atLeast(DATA_VALUE_ONE)).getInt("test", DATA_VALUE_ZERO);
        mPersonalAccountPreferenceWrapper.getIntPref("test", DATA_VALUE_ZERO, DATA_VALUE_TWO);
        verify(mSharedPreferences, atLeast(DATA_VALUE_ONE)).getInt("test", DATA_VALUE_ZERO);
    }
    /**
     * @brief Test case for getStringPref
     */
    @Test
    public void test_getStringPref() {
        mPersonalAccountPreferenceWrapper.getStringPref("test", "abc", DATA_VALUE_ZERO);
        verify(mSharedPreferences, atLeast(DATA_VALUE_ONE)).getString("test", "abc");
        mPersonalAccountPreferenceWrapper.getStringPref("test", "abc", DATA_VALUE_ONE);
        verify(mSharedPreferences, atLeast(DATA_VALUE_ONE)).getString("test", "abc");
    }
}
