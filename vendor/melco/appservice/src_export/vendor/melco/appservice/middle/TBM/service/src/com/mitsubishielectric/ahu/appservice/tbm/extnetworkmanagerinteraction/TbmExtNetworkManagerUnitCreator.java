/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.extnetworkmanagerinteraction;

import static com.mitsubishielectric.ahu.appservice.tbm.extnetworkmanagerinteraction.TbmPluginConstants.ETH_TBM_EXT_LINK_ENTITY_NAME;
import static com.mitsubishielectric.ahu.appservice.tbm.extnetworkmanagerinteraction.TbmPluginConstants.ETH_TBM_EXT_PATH_ENTITY_NAME;
import static com.mitsubishielectric.ahu.appservice.tbm.extnetworkmanagerinteraction.TbmPluginConstants.ETH_TBM_PATHNODE_ENTITY_NAME;
import static com.mitsubishielectric.ahu.appservice.tbm.extnetworkmanagerinteraction.TbmPluginConstants.ETH_TBM_PATH_ENTITY_NAME;
import static com.mitsubishielectric.ahu.appservice.tbm.extnetworkmanagerinteraction.TbmPluginConstants.USB_TBM_EXT_LINK_ENT_NAME;
import static com.mitsubishielectric.ahu.appservice.tbm.extnetworkmanagerinteraction.TbmPluginConstants.USB_TBM_EXT_PATH_ENT_NAME;
import static com.mitsubishielectric.ahu.appservice.tbm.extnetworkmanagerinteraction.TbmPluginConstants.USB_TBM_PATHNODE_ENTITY_NAME;
import static com.mitsubishielectric.ahu.appservice.tbm.extnetworkmanagerinteraction.TbmPluginConstants.USB_TBM_PATH_ENTITY_NAME;

import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType;
import com.mitsubishielectric.ahu.appservice.tbm.fwrestart.IFwServiceRestartEventReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.IInternalVcpuSubscription;
import com.mitsubishielectric.ahu.appservice.tbm.vpsnotification.IAppStopListener;
import com.mitsubishielectric.ahu.appservice.tbm.vpsnotification.IVpsNotification;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IResultCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.IEntityController;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.IEntityEventListener;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.DefaultController;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.PluginCallback;

import java.util.Objects;

public final class TbmExtNetworkManagerUnitCreator {

    private final IEntityController mEntityController;
    private final IResultCallback mResultCallback;

    private final ITbmEntityController mTbmEntityController;
    private final IEntityProcessor mEntityProcessor;
    private final IEntityEventListener mEntityEventListener;
    private final ExtNetworkManagerNotificator mExtNetworkManagerNotificator;
    private final IAppStopListener mStopListener;

    public TbmExtNetworkManagerUnitCreator(ExtNetworkManager manager,
            IVpsNotification vpsNotification, IInternalVcpuSubscription subscription,
            EArchitectureType architectureType, INetworkBindingProcessor networkBindingProcessor) {
        Objects.requireNonNull(manager, "TBM.TbmExtNetworkManagerUnitCreator: " +
                               "ExtNetworkManager shouldn't be null");
        Objects.requireNonNull(vpsNotification, "TBM.TbmExtNetworkManagerUnitCreator: " +
                               "VpsNotification shouldn't be null");
        Objects.requireNonNull(subscription, "TBM.TbmExtNetworkManagerUnitCreator: " +
                               "IInternalVcpuSubscription shouldn't be null");

        mEntityController = new DefaultController();
        mResultCallback = new PluginCallback();

        String tbmExtLinkName;
        String tbmExtPathName;
        String tbmPathnodeName;
        String tbmPathName;
        if (architectureType == EArchitectureType.ATL_HI) {
            tbmExtLinkName = ETH_TBM_EXT_LINK_ENTITY_NAME;
            tbmExtPathName = ETH_TBM_EXT_PATH_ENTITY_NAME;
            tbmPathnodeName = ETH_TBM_PATHNODE_ENTITY_NAME;
            tbmPathName = ETH_TBM_PATH_ENTITY_NAME;
        } else {
            tbmExtLinkName = USB_TBM_EXT_LINK_ENT_NAME;
            tbmExtPathName = USB_TBM_EXT_PATH_ENT_NAME;
            tbmPathnodeName = USB_TBM_PATHNODE_ENTITY_NAME;
            tbmPathName = USB_TBM_PATH_ENTITY_NAME;
        }

        mTbmEntityController = new TbmEntityController(manager, tbmPathnodeName, mResultCallback);
        SignalStrengthProcessorListener signalStrengthProcessorListener =
                new SignalStrengthProcessorListener(mTbmEntityController);
        mEntityProcessor = new TbmEntityProcessor(manager, tbmPathnodeName, tbmPathName,
                mEntityController, mResultCallback, signalStrengthProcessorListener);
        mEntityEventListener = new EntityEventListener(mEntityProcessor, networkBindingProcessor);
        mExtNetworkManagerNotificator = new ExtNetworkManagerNotificator(manager, mEntityProcessor,
                mEntityEventListener, mTbmEntityController, tbmExtLinkName, tbmExtPathName);
        AppStartListener startListener = new AppStartListener(mExtNetworkManagerNotificator);
        mStopListener = new AppStopListener(mTbmEntityController, networkBindingProcessor);

        subscription.subscribeSignalStrength(signalStrengthProcessorListener);
        vpsNotification.subscribeAppStart(startListener);
        vpsNotification.subscribeAppRestart(startListener);
        vpsNotification.subscribeAppResume(startListener);
        vpsNotification.subscribeAppStop(mStopListener);
    }

    public IFwServiceRestartEventReceiver getFwServiceRestartReceiver() {
        return mExtNetworkManagerNotificator;
    }
}
