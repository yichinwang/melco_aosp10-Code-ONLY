/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.popupinteraction;

import android.content.Context;
import android.content.Intent;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class DisabledIconClickHandlerTest {

    @Mock
    private ITbmPopupManager mTbmPopupManager;

    @Mock
    private Context mContext;

    @Mock
    private Intent mIntent;

    private DisabledIconClickHandler mHandler;

    @Before
    public void setUp() {
        mHandler = new DisabledIconClickHandler(mTbmPopupManager);
    }

    @Test
    public void testOnReceiveWrongIntentAction() {
        Mockito.when(mIntent.getAction()).thenReturn("random_action");
        mHandler.onReceive(mContext, mIntent);
        Mockito.verifyZeroInteractions(mTbmPopupManager);
    }

    @Test
    public void testOnReceiveIntentDoesNotContainExtraData() {
        int defaultValue = -1;
        Mockito.when(mIntent.getAction()).thenReturn(
                TbmPopupConstants.ICON_DISABLED_BROADCAST_ACTION);
        Mockito.when(mIntent.getIntExtra(TbmPopupConstants.ICON_DISABLED_EXTRA_KEY, defaultValue))
                .thenReturn(defaultValue);
        mHandler.onReceive(mContext, mIntent);
        Mockito.verifyZeroInteractions(mTbmPopupManager);
    }

    @Test
    public void testOnReceiveIntentContainsWrongExtraDataValue() {
        int defaultValue = -1;
        Mockito.when(mIntent.getAction()).thenReturn(
                TbmPopupConstants.ICON_DISABLED_BROADCAST_ACTION);
        Mockito.when(mIntent.getIntExtra(TbmPopupConstants.ICON_DISABLED_EXTRA_KEY, defaultValue))
                .thenReturn(42);
        mHandler.onReceive(mContext, mIntent);
        Mockito.verifyZeroInteractions(mTbmPopupManager);
    }

    @Test
    public void testOnReceiveIconDisabledByECall() {
        int defaultValue = -1;
        Mockito.when(mIntent.getAction()).thenReturn(
                TbmPopupConstants.ICON_DISABLED_BROADCAST_ACTION);
        Mockito.when(mIntent.getIntExtra(TbmPopupConstants.ICON_DISABLED_EXTRA_KEY, defaultValue))
                .thenReturn(TbmPopupConstants.IconState.DISABLED_BY_ECALL.ordinal());
        mHandler.onReceive(mContext, mIntent);
        Mockito.verify(mTbmPopupManager, Mockito.times(1))
                .show(InternalPopupNames.FEATURE_NOT_AVAILABLE_EMERGENCY_CALL);
    }

    @Test
    public void testOnReceiveIconDisabledByACall() {
        int defaultValue = -1;
        Mockito.when(mIntent.getAction()).thenReturn(
                TbmPopupConstants.ICON_DISABLED_BROADCAST_ACTION);
        Mockito.when(mIntent.getIntExtra(TbmPopupConstants.ICON_DISABLED_EXTRA_KEY, defaultValue))
                .thenReturn(TbmPopupConstants.IconState.DISABLED_BY_ACALL.ordinal());
        mHandler.onReceive(mContext, mIntent);
        Mockito.verify(mTbmPopupManager, Mockito.times(1))
                .show(InternalPopupNames.FEATURE_NOT_AVAILABLE_ASSIST_CALL);
    }
}
