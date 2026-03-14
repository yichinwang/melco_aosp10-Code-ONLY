/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.availability;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAvailabilityType;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EPhoneCallState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EPhoneDisplayState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.availability.processor.IAvailabilityStateProcessorListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.phonecall.processor.IPhoneCallStateProcessorListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.phonedisplay.processor.IPhoneDisplayStateProcessorListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IUserNotificationProcessor;

/**
 * Handles phone display status notifications and phone call state notifications to manage current
 * user availability state
 */
public class PhoneDisplayHandler
        implements IAvailabilityStateProcessorListener,
                IPhoneCallStateProcessorListener,
                IPhoneDisplayStateProcessorListener {

    private IUserNotificationProcessor mUserNotificationProcessor;

    private HandlerState mHandlerState = HandlerState.Unknown;

    public void setUserNotificationProcessor(IUserNotificationProcessor userNotificationProcessor) {
        mUserNotificationProcessor = userNotificationProcessor;
    }

    @Override
    public void onStateChanged(EAvailabilityType availabilityType, boolean state) {
        if (availabilityType == EAvailabilityType.UserOnOff) {
            if (mHandlerState != HandlerState.HandlerUserOn) {
                mHandlerState = state ? HandlerState.UserOn : HandlerState.UserOff;
            }
        }
    }

    @Override
    public void onPhoneCallStateChanged(EPhoneCallState callState) {
        if (callState != EPhoneCallState.UNKNOWN) {
            if (callState == EPhoneCallState.ACTIVE) {
                if (mHandlerState == HandlerState.UserOff) {
                    mHandlerState = HandlerState.HandlerUserOn;
                    mUserNotificationProcessor.onUserNotification(true);
                }
            }
            if (callState == EPhoneCallState.NOT_ACTIVE) {
                if (mHandlerState == HandlerState.HandlerUserOn) {
                    mHandlerState = HandlerState.Unknown;
                    mUserNotificationProcessor.onUserNotification(false);
                } else if (mHandlerState == HandlerState.HandlerPhoneDisplayOff) {
                    mHandlerState = HandlerState.HandlerPhoneOff;
                }
            }
        }
    }

    @Override
    public void onPhoneDisplayStateChanged(EPhoneDisplayState state) {
        if (state == EPhoneDisplayState.HIDE && mHandlerState == HandlerState.HandlerUserOn) {
            mHandlerState = HandlerState.HandlerPhoneDisplayOff;
        }
    }

    enum HandlerState {
        Unknown,
        UserOff,
        UserOn,
        HandlerUserOn,
        HandlerPhoneDisplayOff,
        HandlerPhoneOff
    }
}
