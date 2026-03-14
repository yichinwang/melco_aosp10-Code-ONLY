/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.hmi;

import android.content.Context;
import android.content.Intent;

import com.mitsubishielectric.ahu.appservice.ota.common.Const;

import org.junit.Before;
import org.junit.Test;

import java.util.NoSuchElementException;

import static junit.framework.Assert.fail;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class HMIAdapterTest {
    private HMIAdapter mHMIAdapter;

    private IHMIListener mHMIListener;
    private Context mContext;
    private Intent mIntent;

    @Before
    public void setup() {
        try {
            mHMIListener = mock(IHMIListener.class);
            mIntent = mock(Intent.class);
            mContext = mock(Context.class);
            mHMIAdapter = new HMIAdapter(mHMIListener, mContext);
        } catch (NoSuchElementException e) {
            fail("setup(): HMIAdapter not found. Failed to start.");
        }
    }

    @Test
    public void onReceiveTest_WIFI_Intents() {
        assertNotNull(mHMIAdapter);

        when(mIntent.hasCategory(Const.CATEGORY_WIFI_UPDATE)).thenReturn(true);

        when(mIntent.getAction()).thenReturn(Const.ACTION_OTA_CHECK_FOR_UPDATE_NOW);
        mHMIAdapter.onReceive(mContext, mIntent);
        verify(mHMIListener).onHMIEvent(eq(HMIEvent.WIFI_EVENT_CHECK_FOR_UPDATE_NOW));

        when(mIntent.getAction()).thenReturn(Const.ACTION_OTA_DM_START_DOWNLOAD_RESPONSE);

        when(mIntent.getBooleanExtra(Const.EXTRA_OTA_DM_DOWNLOAD_ACCEPTED_BOOL, false)).thenReturn(true);
        mHMIAdapter.onReceive(mContext, mIntent);
        verify(mHMIListener).onHMIEvent(eq(HMIEvent.WIFI_EVENT_DOWNLOAD_ACCEPTED));

        when(mIntent.getBooleanExtra(Const.EXTRA_OTA_DM_DOWNLOAD_ACCEPTED_BOOL, false)).thenReturn(false);
        mHMIAdapter.onReceive(mContext, mIntent);
        verify(mHMIListener).onHMIEvent(eq(HMIEvent.WIFI_EVENT_DOWNLOAD_REJECTED));

        when(mIntent.getAction()).thenReturn(Const.ACTION_OTA_UPDATE_RESPONSE);

        when(mIntent.getIntExtra(Const.EXTRA_OTA_UPDATE_RESPONSE, Const.CANCELED_BY_USER)).thenReturn(Const.ACCEPTED_BY_USER);
        mHMIAdapter.onReceive(mContext, mIntent);
        verify(mHMIListener).onHMIEvent(eq(HMIEvent.WIFI_EVENT_INSTALLATION_ACCEPTED));

        when(mIntent.getIntExtra(Const.EXTRA_OTA_UPDATE_RESPONSE, Const.CANCELED_BY_USER)).thenReturn(Const.CANCELED_BY_USER);
        mHMIAdapter.onReceive(mContext, mIntent);
        verify(mHMIListener).onHMIEvent(eq(HMIEvent.WIFI_EVENT_INSTALLATION_CANCELED));

        when(mIntent.getIntExtra(Const.EXTRA_OTA_UPDATE_RESPONSE, Const.CANCELED_BY_USER)).thenReturn(Const.POSTPONED_BY_USER);
        mHMIAdapter.onReceive(mContext, mIntent);
        verify(mHMIListener).onHMIEvent(eq(HMIEvent.WIFI_EVENT_INSTALLATION_POSTPONED));

        when(mIntent.getIntExtra(Const.EXTRA_OTA_UPDATE_RESPONSE, Const.CANCELED_BY_USER)).thenReturn(Const.RESCHEDULED_BY_USER);
        mHMIAdapter.onReceive(mContext, mIntent);
        verify(mHMIListener).onHMIEvent(eq(HMIEvent.WIFI_EVENT_INSTALLATION_RESCHEDULED));

        when(mIntent.getAction()).thenReturn(Const.ACTION_OTA_REBOOT_RESPONSE);
        mHMIAdapter.onReceive(mContext, mIntent);
        verify(mHMIListener).onHMIEvent(eq(HMIEvent.WIFI_EVENT_REBOOT_RESPONSE));

        when(mIntent.getAction()).thenReturn(Const.ACTION_OTA_UPDATE_CONFIG_CANCELED);
        mHMIAdapter.onReceive(mContext, mIntent);
        verify(mHMIListener).onHMIEvent(eq(HMIEvent.WIFI_EVENT_UPDATE_CONFIG_CANCELED));

        when(mIntent.getAction()).thenReturn(Const.ACTION_OTA_UPDATE_CONFIG_ENABLE);
        mHMIAdapter.onReceive(mContext, mIntent);
        verify(mHMIListener).onHMIEvent(eq(HMIEvent.WIFI_EVENT_UPDATE_CONFIG_ENABLE));

        when(mIntent.getAction()).thenReturn(Const.ACTION_OTA_UPDATE_CONFIG_DISABLE);
        mHMIAdapter.onReceive(mContext, mIntent);
        verify(mHMIListener).onHMIEvent(eq(HMIEvent.WIFI_EVENT_UPDATE_CONFIG_DISABLE));

        when(mIntent.getAction()).thenReturn(Const.ACTION_OTA_UPDATE_REMINDER_CANCELLED);
        mHMIAdapter.onReceive(mContext, mIntent);
        verify(mHMIListener).onHMIEvent(eq(HMIEvent.WIFI_EVENT_UPDATE_REMINDER_CANCELED));

        when(mIntent.getAction()).thenReturn(Const.ACTION_OTA_UPDATE_REMINDER_DOWNLOAD_ACCEPTED);
        mHMIAdapter.onReceive(mContext, mIntent);
        verify(mHMIListener).onHMIEvent(eq(HMIEvent.WIFI_EVENT_UPDATE_REMINDER_DOWNLOAD_ACCEPTED));
    }

    @Test
    public void onReceiveTest_USB_Intents() {
        assertNotNull(mHMIAdapter);

        when(mIntent.hasCategory(Const.CATEGORY_USB_UPDATE)).thenReturn(true);

        when(mIntent.getAction()).thenReturn(Const.ACTION_OTA_UPDATE_RESPONSE);

        when(mIntent.getIntExtra(Const.EXTRA_OTA_UPDATE_RESPONSE, Const.CANCELED_BY_USER)).thenReturn(Const.ACCEPTED_BY_USER);
        mHMIAdapter.onReceive(mContext, mIntent);
        verify(mHMIListener).onHMIEvent(eq(HMIEvent.USB_EVENT_INSTALLATION_ACCEPTED));

        when(mIntent.getIntExtra(Const.EXTRA_OTA_UPDATE_RESPONSE, Const.CANCELED_BY_USER)).thenReturn(Const.CANCELED_BY_USER);
        mHMIAdapter.onReceive(mContext, mIntent);
        verify(mHMIListener).onHMIEvent(eq(HMIEvent.USB_EVENT_INSTALLATION_CANCELED));

        when(mIntent.getIntExtra(Const.EXTRA_OTA_UPDATE_RESPONSE, Const.CANCELED_BY_USER)).thenReturn(Const.POSTPONED_BY_USER);
        mHMIAdapter.onReceive(mContext, mIntent);
        verify(mHMIListener).onHMIEvent(eq(HMIEvent.USB_EVENT_INSTALLATION_POSTPONED));

        when(mIntent.getIntExtra(Const.EXTRA_OTA_UPDATE_RESPONSE, Const.CANCELED_BY_USER)).thenReturn(Const.RESCHEDULED_BY_USER);
        mHMIAdapter.onReceive(mContext, mIntent);
        verify(mHMIListener).onHMIEvent(eq(HMIEvent.USB_EVENT_INSTALLATION_RESCHEDULED));

        when(mIntent.getAction()).thenReturn(Const.ACTION_OTA_REBOOT_RESPONSE);
        mHMIAdapter.onReceive(mContext, mIntent);
        verify(mHMIListener).onHMIEvent(eq(HMIEvent.USB_EVENT_REBOOT_RESPONSE));
    }

    @Test
    public void sendEventToHMI() {
        assertNotNull(mHMIAdapter);
        Intent intent = new Intent();
        assertNotNull(intent);
        mHMIAdapter.sendEventToHMI(intent);
        verify(mContext).sendBroadcast(any(Intent.class));
    }
}