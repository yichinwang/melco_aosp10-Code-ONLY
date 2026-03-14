/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.usbmanager;

import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.PERFORMER_PROVIDER;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.PerformerProviderEnum.PROVIDE2;
import static com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.UsbModeRequest.AOAP_CARLIFE;
import static com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.UsbModeRequest.AOAP_SWITCH;
import static com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.UsbModeRequest.FLAG_WAIT_RECONNECTING;
import static com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.UsbModeRequest.HOST_GENERAL;
import static com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.UsbModeRequest.PERIPHERAL;
import static com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.UsbModeRequest.PERIPHERAL_CARLIFE;
import static com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.UsbModeRequest.PERIPHERAL_CARPLAY;
import static com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.UsbModeRequest.VBUS_RESET;

import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import com.mitsubishielectric.ahu.efw.cms.ICmsContext;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.requestperformers.ICallbackListenerProvider;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.requestperformers.IRequestPerformer;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.requestperformers.NoResponsePerformer;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.requestperformers.UsbAccessoryPerformer;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.requestperformers.UsbAoapCarlifePerformer;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.requestperformers.UsbHostPerformer;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.requestperformers.UsbPeripheralCarlifePerformer;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.requestperformers.UsbPeripheralCarplayPerformer;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.requestperformers.UsbPeripheralPerformer;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.requestperformers.UsbVbusResetPerformer;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.UsbModeRequest;
import java.util.Objects;

public class PerformerProvider {
    private final ICmsContext mContext;
    private final MediaHubDescriptorProvider mMediaHubProvider;
    private final ICallbackListenerProvider mCallbackListenerProvider;
    private static final LogdogCMS mLog = new LogdogCMSImpl(PERFORMER_PROVIDER);

    public PerformerProvider(
            @NonNull ICmsContext context,
            @NonNull MediaHubDescriptorProvider mediaHubDescriptorProvider,
            @NonNull ICallbackListenerProvider callbackListenerProvider) {
        mContext = Objects.requireNonNull(context);
        mMediaHubProvider = Objects.requireNonNull(mediaHubDescriptorProvider);
        mCallbackListenerProvider = Objects.requireNonNull(callbackListenerProvider);
    }

    @Nullable
    public IRequestPerformer provide(@NonNull UsbModeRequest request) {
        mLog.m(PROVIDE2, request.getMode());
        IRequestPerformer performer;
        if (request.getFlag() != FLAG_WAIT_RECONNECTING) {
            if (request.getMode() == HOST_GENERAL) {
                performer =
                        new UsbHostPerformer(
                                mContext, mMediaHubProvider, mCallbackListenerProvider);
            } else {
                performer = new NoResponsePerformer();
            }
        } else {
            performer = providePerformer(request);
        }
        return performer;
    }

    @Nullable
    private IRequestPerformer providePerformer(UsbModeRequest mode) {
        IRequestPerformer performer;
        switch (mode.getMode()) {
            case PERIPHERAL:
                {
                    performer = new UsbPeripheralPerformer(mContext);
                    break;
                }
            case VBUS_RESET:
                {
                    performer =
                            new UsbVbusResetPerformer(
                                    mContext, mMediaHubProvider, mCallbackListenerProvider);
                    break;
                }
            case AOAP_SWITCH:
                {
                    performer = new UsbAccessoryPerformer(mContext, mCallbackListenerProvider);
                    break;
                }
            case HOST_GENERAL:
                {
                    performer =
                            new UsbHostPerformer(
                                    mContext, mMediaHubProvider, mCallbackListenerProvider);
                    break;
                }
            case PERIPHERAL_CARPLAY:
                {
                    performer =
                            new UsbPeripheralCarplayPerformer(
                                    mContext, mMediaHubProvider, mCallbackListenerProvider);
                    break;
                }
            case AOAP_CARLIFE:
                {
                    performer = new UsbAoapCarlifePerformer(mContext, mCallbackListenerProvider);
                    break;
                }
            case PERIPHERAL_CARLIFE:
                {
                    performer =
                            new UsbPeripheralCarlifePerformer(
                                    mContext, mMediaHubProvider, mCallbackListenerProvider);
                    break;
                }
            default:
                {
                    performer = null;
                    break;
                }
        }
        return performer;
    }
}
