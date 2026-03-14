/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.availability;

import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAvailabilityType;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EPhoneCallState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EPhoneDisplayState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IUserNotificationProcessor;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class PhoneDisplayHandlerTest {
    @Mock private IUserNotificationProcessor mUserNotificationProcessor;

    private PhoneDisplayHandler mHandler;

    @Before
    public void setup() {
        mHandler = new PhoneDisplayHandler();
        mHandler.setUserNotificationProcessor(mUserNotificationProcessor);

        doAnswer(
                        (args) -> {
                            boolean value = args.getArgument(0);
                            mHandler.onStateChanged(EAvailabilityType.UserOnOff, value);

                            return null;
                        })
                .when(mUserNotificationProcessor)
                .onUserNotification(anyBoolean());
    }

    /*
     * Expected:
     * User OFF -> Phone ON -> User ON
     */
    @Test
    public void switchUserOnPhoneOn() {
        mHandler.onStateChanged(EAvailabilityType.UserOnOff, false);
        mHandler.onPhoneCallStateChanged(EPhoneCallState.ACTIVE);

        verify(mUserNotificationProcessor, times(1)).onUserNotification(true);
        verify(mUserNotificationProcessor, never()).onUserNotification(false);
    }

    /*
     * Expected (2 times):
     * User OFF -> Phone ON -> User ON -> Phone OFF -> User OFF
     */
    @Test
    public void switchUserOnPhoneOnDoubleLoop() {
        mHandler.onStateChanged(EAvailabilityType.UserOnOff, false);
        mHandler.onPhoneCallStateChanged(EPhoneCallState.ACTIVE);
        mHandler.onPhoneCallStateChanged(EPhoneCallState.NOT_ACTIVE);
        mHandler.onPhoneCallStateChanged(EPhoneCallState.ACTIVE);
        mHandler.onPhoneCallStateChanged(EPhoneCallState.NOT_ACTIVE);

        verify(mUserNotificationProcessor, times(2)).onUserNotification(true);
        verify(mUserNotificationProcessor, times(2)).onUserNotification(false);
    }

    /*
     * Expected:
     * User ON -> Phone ON
     */
    @Test
    public void ignorePhoneOnOnUserOn() {
        mHandler.onStateChanged(EAvailabilityType.UserOnOff, true);
        mHandler.onPhoneCallStateChanged(EPhoneCallState.ACTIVE);

        verify(mUserNotificationProcessor, never()).onUserNotification(true);
        verify(mUserNotificationProcessor, never()).onUserNotification(false);
    }

    /*
     * Expected:
     * User OFF -> Phone ON -> Phone OFF -> User OFF
     */
    @Test
    public void switchUserStateViaPhoneNotifications() {
        mHandler.onStateChanged(EAvailabilityType.UserOnOff, false);
        mHandler.onPhoneCallStateChanged(EPhoneCallState.ACTIVE);
        mHandler.onPhoneCallStateChanged(EPhoneCallState.NOT_ACTIVE);

        verify(mUserNotificationProcessor, times(1)).onUserNotification(true);
        verify(mUserNotificationProcessor, times(1)).onUserNotification(false);
    }

    /*
     * Expected:
     * User ON -> PhoneON -> Phone OFF -> User ON
     */
    @Test
    public void ignorePhoneNotificationsOnUserOn() {
        mHandler.onStateChanged(EAvailabilityType.UserOnOff, true);
        mHandler.onPhoneCallStateChanged(EPhoneCallState.ACTIVE);
        mHandler.onPhoneCallStateChanged(EPhoneCallState.NOT_ACTIVE);

        verify(mUserNotificationProcessor, never()).onUserNotification(true);
        verify(mUserNotificationProcessor, never()).onUserNotification(false);
    }

    /*
     * Expected:
     * User OFF -> Phone ON -> Phone Display OFF -> Phone OFF
     */
    @Test
    public void stayUserOnOnPhoneAndPhoneDisplayNotifications() {
        mHandler.onStateChanged(EAvailabilityType.UserOnOff, false);
        mHandler.onPhoneCallStateChanged(EPhoneCallState.ACTIVE);
        mHandler.onPhoneDisplayStateChanged(EPhoneDisplayState.HIDE);
        mHandler.onPhoneCallStateChanged(EPhoneCallState.NOT_ACTIVE);

        verify(mUserNotificationProcessor, times(1)).onUserNotification(true);
        verify(mUserNotificationProcessor, never()).onUserNotification(false);
    }

    /*
     * Expected (2 times):
     * User OFF -> Phone ON -> Phone Display OFF -> Phone OFF
     */
    @Test
    public void stayUserOnOnPhoneAndPhoneDisplayNotificationsDoubleLoop() {
        mHandler.onStateChanged(EAvailabilityType.UserOnOff, false);
        mHandler.onPhoneCallStateChanged(EPhoneCallState.ACTIVE);
        mHandler.onPhoneDisplayStateChanged(EPhoneDisplayState.HIDE);
        mHandler.onPhoneCallStateChanged(EPhoneCallState.NOT_ACTIVE);

        mHandler.onStateChanged(EAvailabilityType.UserOnOff, false);
        mHandler.onPhoneCallStateChanged(EPhoneCallState.ACTIVE);
        mHandler.onPhoneDisplayStateChanged(EPhoneDisplayState.HIDE);
        mHandler.onPhoneCallStateChanged(EPhoneCallState.NOT_ACTIVE);

        verify(mUserNotificationProcessor, times(2)).onUserNotification(true);
        verify(mUserNotificationProcessor, never()).onUserNotification(false);
    }

    /*
     * Expected:
     * User OFF -> Phone ON -> Phone Display ACTIVE -> Phone OFF -> User OFF
     */
    @Test
    public void switchUserStatesIgnorePhoneDisplayOnNotification() {
        mHandler.onStateChanged(EAvailabilityType.UserOnOff, false);
        mHandler.onPhoneCallStateChanged(EPhoneCallState.ACTIVE);
        mHandler.onPhoneDisplayStateChanged(EPhoneDisplayState.SHOW);
        mHandler.onPhoneCallStateChanged(EPhoneCallState.NOT_ACTIVE);

        verify(mUserNotificationProcessor, times(1)).onUserNotification(true);
        verify(mUserNotificationProcessor, times(1)).onUserNotification(false);
    }

    /*
     * Expected:
     * User ON -> Phone ON
     */
    @Test
    public void ignorePhoneAndPhoneDisplayNotificationsOnUserOn() {
        mHandler.onStateChanged(EAvailabilityType.UserOnOff, true);
        mHandler.onPhoneCallStateChanged(EPhoneCallState.ACTIVE);
        mHandler.onPhoneDisplayStateChanged(EPhoneDisplayState.SHOW);
        mHandler.onPhoneCallStateChanged(EPhoneCallState.NOT_ACTIVE);

        verify(mUserNotificationProcessor, never()).onUserNotification(true);
        verify(mUserNotificationProcessor, never()).onUserNotification(false);
    }

    /*
     * Expected:
     * User OFF -> Phone ON -> Phone OFF
     */
    @Test
    public void phoneDisplayStatusAfterUserStatesSwitched() {
        mHandler.onStateChanged(EAvailabilityType.UserOnOff, false);
        mHandler.onPhoneCallStateChanged(EPhoneCallState.ACTIVE);
        mHandler.onPhoneCallStateChanged(EPhoneCallState.NOT_ACTIVE);
        mHandler.onPhoneDisplayStateChanged(EPhoneDisplayState.HIDE);
        mHandler.onPhoneCallStateChanged(EPhoneCallState.NOT_ACTIVE);

        verify(mUserNotificationProcessor, times(1)).onUserNotification(true);
        verify(mUserNotificationProcessor, times(1)).onUserNotification(false);
    }

    @Test
    public void onStateChangedEAvailabilityTypeIsNotUserOnOff() {
        mHandler.onStateChanged(EAvailabilityType.Unknown, true);
        verifyZeroInteractions(mUserNotificationProcessor);
    }

    @Test
    public void onPhoneCallStateChangedEPhoneCallStateIsUNKNOWN() {
        mHandler.onPhoneCallStateChanged(EPhoneCallState.UNKNOWN);
        verifyZeroInteractions(mUserNotificationProcessor);
    }
}
