/**
 * @file       PersonalAccountBroadcastReceiverTest.java
 * @brief      test case for PersonalAccountBroadcastReceiver.class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Vishnu Muraleedharan
 */

package com.mitsubishielectric.ahu.app.personalaccount;

import android.content.Context;
import android.content.Intent;

import com.mitsubishielectric.ahu.app.personalaccount.common.constant.UiConstants;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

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

@RunWith(PowerMockRunner.class)
@PrepareForTest({PersonalAccountBroadcastReceiver.class,LogUtility.class })
public class PersonalAccountBroadcastReceiverTest {

    /**
     * Instance of Context.
     */
    @Mock
    Context mContext;
    /**
     * Instance of Intent.
     */
    @Mock
    Intent mIntent;
    /**
     * Instance of PersonalAccountData.
     */
    @Mock
    PersonalAccountData personalAccountData;
    /**
     * Instance of PersonalAccountBroadcastReceiver.
     */
    @InjectMocks
    private PersonalAccountBroadcastReceiver mPersonalAccountBroadcastReceiver;

    @Mock
    LogUtility logUtility;

    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID)).thenReturn(logUtility);
    }

    @Test
    public void test_onReceive_Null() {
        Mockito.when(mIntent.getAction()).thenReturn(UiConstants.ACTION_CLEAR_POPUP);
         mPersonalAccountBroadcastReceiver.onReceive(mContext, mIntent);
    }

    @Test
    public void test_onReceive_clear_popup() {
        Mockito.when(mIntent.getAction()).thenReturn(UiConstants.ACTION_WELCOME_POPUP);
        Mockito.when(personalAccountData.getPopUpSize()).thenReturn(UiConstants.POPUP_SIZE_LARGE);
        Mockito.when(mIntent.getParcelableExtra(UiConstants.PERSONAL_ACCOUNT_DATA_KEY)).thenReturn(personalAccountData);
        mPersonalAccountBroadcastReceiver.onReceive(mContext, mIntent);
    }

    @Test
    public void test_onReceive_clear_popup_off() {
        Mockito.when(mIntent.getAction()).thenReturn(UiConstants.ACTION_WELCOME_POPUP);
        Mockito.when(personalAccountData.getPopUpSize()).thenReturn(UiConstants.POPUP_SIZE_OFF);
        Mockito.when(mIntent.getParcelableExtra(UiConstants.PERSONAL_ACCOUNT_DATA_KEY)).thenReturn(personalAccountData);
        mPersonalAccountBroadcastReceiver.onReceive(mContext, mIntent);
    }

    @Test
    public void test_onReceive_hard_key_memory_seat(){
        Mockito.when(mIntent.getAction()).thenReturn(UiConstants.ACTION_HARD_KEY_MEMORY_SEAT_CHANGE_POPUP);
        Mockito.when(mIntent.getIntExtra(UiConstants.KEY_SELECTED_MEMORY_SEAT,UiConstants.DATA_VALUE_ONE)).thenReturn(UiConstants.DATA_VALUE_ONE);
        Mockito.when(mIntent.getParcelableExtra(UiConstants.PERSONAL_ACCOUNT_DATA_KEY)).thenReturn(personalAccountData);
        mPersonalAccountBroadcastReceiver.onReceive(mContext, mIntent);
    }

    @Test
    public void test_onReceive_hard_key_memory_seat_recall(){
        Mockito.when(mIntent.getAction()).thenReturn(UiConstants.ACTION_HARD_KEY_MEMORY_SEAT_RECALL_POPUP);
        Mockito.when(mIntent.getIntExtra(UiConstants.KEY_SELECTED_MEMORY_SEAT,UiConstants.DATA_VALUE_ONE)).thenReturn(UiConstants.DATA_VALUE_ONE);
        Mockito.when(mIntent.getParcelableExtra(UiConstants.PERSONAL_ACCOUNT_DATA_KEY)).thenReturn(personalAccountData);
        mPersonalAccountBroadcastReceiver.onReceive(mContext, mIntent);
    }

    @Test
    public void test_onReceive_hard_key_memory_seat_else(){
        Mockito.when(mIntent.getAction()).thenReturn(UiConstants.ACTION_HARD_KEY_MEMORY_SEAT_RECALL_POPUP);
        Mockito.when(mIntent.getIntExtra(UiConstants.KEY_SELECTED_MEMORY_SEAT,UiConstants.DATA_VALUE_ONE)).thenReturn(UiConstants.INVALID_DATA_VALUE);
        Mockito.when(mIntent.getParcelableExtra(UiConstants.PERSONAL_ACCOUNT_DATA_KEY)).thenReturn(personalAccountData);
        mPersonalAccountBroadcastReceiver.onReceive(mContext, mIntent);
    }

    @Test
    public void test_onReceive_invalid(){
        Mockito.when(mIntent.getAction()).thenReturn("");
        Mockito.when(mIntent.getParcelableExtra(UiConstants.PERSONAL_ACCOUNT_DATA_KEY)).thenReturn(personalAccountData);
        mPersonalAccountBroadcastReceiver.onReceive(mContext, mIntent);
    }

    @Test
    public void test_onReceive_NotNull() {
        Mockito.when(mIntent.getAction()).thenReturn(UiConstants.ACTION_WELCOME_POPUP);
        Mockito.when(mIntent.getParcelableExtra(UiConstants.PERSONAL_ACCOUNT_DATA_KEY)).thenReturn(null);
        mPersonalAccountBroadcastReceiver.onReceive(mContext, mIntent);
    }
}