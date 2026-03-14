/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.ens;

import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.EPMS_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.LEH_ON_ADD_MONITORING_TARGET;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.LEH_ON_ADD_UNKNOWN_INTERFACE;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.LEH_ON_CHANGE_AVB_DEVICE_LINK_STATE;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.LEH_ON_CHANGE_LINK_STATE;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.LEH_ON_CHANGE_LINK_STATE_UNKNOWN_INTERFACE;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.LEH_ON_IP_ADDR_ATTACH;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.LEH_ON_IP_ADDR_ATTACH_UNKNOWN_INTERFACE;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.LEH_ON_IP_ADDR_DETACH;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.LEH_ON_IP_ADDR_DETACH_UNKNOWN_INTERFACE;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.LEH_ON_REMOVE_LINK_MONITORING_TARGET;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.LEH_ON_REMOVE_UNKNOWN_INTERFACE;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.TAG_EPMS_LINKEVENTHANDLER;

import android.net.LinkAddress;
import android.os.ParcelUuid;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.IUsbInterfaceEventListener;
import com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.ens.IEnsEventTaskCreator;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.linkmonitor.ILinkEventListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.Executor;

/** LinkEventHandler a callback class for USB device connection events */
public final class LinkEventHandler extends ILinkEventListener.Stub {
    private static final ParcelUuid DEFAULT_UUID = new ParcelUuid(new UUID(0, 0));
    private final IEnsEventTaskCreator mEnsEventTaskCreator;
    private final Executor mExecutor;
    private final IAvbInterfaceUuidProvider mAvbInterfaceUuidProvider;
    private final IUsbInterfaceEventListener mUsbInterfaceEventListener;

    public LinkEventHandler(
            IEnsEventTaskCreator ensEventTaskCreator,
            Executor executor,
            IAvbInterfaceUuidProvider avbInterfaceUuidProvider,
            IUsbInterfaceEventListener usbInterfaceEventListener) {
        mEnsEventTaskCreator =
                Objects.requireNonNull(
                        ensEventTaskCreator,
                        TAG_EPMS_LINKEVENTHANDLER + "EnsEventTaskCreator is NULL.");
        mExecutor =
                Objects.requireNonNull(executor, TAG_EPMS_LINKEVENTHANDLER + "Executor is NULL.");
        mUsbInterfaceEventListener =
                Objects.requireNonNull(
                        usbInterfaceEventListener,
                        TAG_EPMS_LINKEVENTHANDLER + "IUsbInterfaceEventListener is NULL.");
        mAvbInterfaceUuidProvider =
                Objects.requireNonNull(
                        avbInterfaceUuidProvider,
                        TAG_EPMS_LINKEVENTHANDLER + "AvbInterfaceUuidProvider is NULL.");
    }

    @Override
    public void onAddMonitoringTarget(ParcelUuid parcelUuid) throws RemoteException {
        MLog.v(EPMS_FUNCTION_ID, LEH_ON_ADD_MONITORING_TARGET, parcelUuid.toString());
    }

    @Override
    public void onAddUnknownInterface(String s) throws RemoteException {
        MLog.v(EPMS_FUNCTION_ID, LEH_ON_ADD_UNKNOWN_INTERFACE, s);
    }

    @Override
    public void onChangeLinkStateUnknownInterface(String s, boolean b) throws RemoteException {
        final EEnsEvent eEnsEvent = EEnsEvent.fromBoolean(b);
        MLog.i(EPMS_FUNCTION_ID, LEH_ON_CHANGE_LINK_STATE_UNKNOWN_INTERFACE, eEnsEvent + ":" + s);
    }

    @Override
    public void onIpAddrAttachUnknownInterface(String s, LinkAddress linkAddress)
            throws RemoteException {
        MLog.v(EPMS_FUNCTION_ID, LEH_ON_IP_ADDR_ATTACH_UNKNOWN_INTERFACE, s + ":" + linkAddress);
    }

    @Override
    public void onIpAddrDetachUnknownInterface(String s, LinkAddress linkAddress)
            throws RemoteException {
        MLog.v(EPMS_FUNCTION_ID, LEH_ON_IP_ADDR_DETACH_UNKNOWN_INTERFACE, s + ":" + linkAddress);
    }

    @Override
    public void onChangeLinkState(ParcelUuid incomeUuid, boolean b) throws RemoteException {
        final EEnsEvent eEnsEvent = EEnsEvent.fromBoolean(b);
        MLog.i(EPMS_FUNCTION_ID, LEH_ON_CHANGE_LINK_STATE, eEnsEvent + ":" + incomeUuid);

        final ParcelUuid uuid = mAvbInterfaceUuidProvider.getEavbUuid().orElse(DEFAULT_UUID);
        if (uuid.equals(incomeUuid) && uuid != DEFAULT_UUID) {
            if (b) {
                mUsbInterfaceEventListener.onUsbConnected();
            } else {
                mUsbInterfaceEventListener.onUsbDisconnected();
            }

            MLog.i(EPMS_FUNCTION_ID, LEH_ON_CHANGE_AVB_DEVICE_LINK_STATE, eEnsEvent.toString());
            mExecutor.execute(mEnsEventTaskCreator.createUsbConnectionNotificationTask(eEnsEvent));
        }
    }

    @Override
    public void onIpAddrAttach(ParcelUuid parcelUuid, LinkAddress linkAddress)
            throws RemoteException {
        MLog.v(EPMS_FUNCTION_ID, LEH_ON_IP_ADDR_ATTACH, parcelUuid + ":" + linkAddress);
    }

    @Override
    public void onIpAddrDetach(ParcelUuid parcelUuid, LinkAddress linkAddress)
            throws RemoteException {
        MLog.v(EPMS_FUNCTION_ID, LEH_ON_IP_ADDR_DETACH, parcelUuid + ":" + linkAddress);
    }

    @Override
    public void onRemoveLinkMonitoringTarget(ParcelUuid parcelUuid) throws RemoteException {
        MLog.v(EPMS_FUNCTION_ID, LEH_ON_REMOVE_LINK_MONITORING_TARGET, parcelUuid.toString());
    }

    @Override
    public void onRemoveUnknownInterface(String s) throws RemoteException {
        MLog.v(EPMS_FUNCTION_ID, LEH_ON_REMOVE_UNKNOWN_INTERFACE, s);
    }
}
