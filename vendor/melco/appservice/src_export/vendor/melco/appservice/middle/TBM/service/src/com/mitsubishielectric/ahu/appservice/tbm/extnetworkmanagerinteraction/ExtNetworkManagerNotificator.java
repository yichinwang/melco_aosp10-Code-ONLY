/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.extnetworkmanagerinteraction;

import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.tbm.fwrestart.IFwServiceRestartEventReceiver;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IExtNetworkControllerBinder;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.EntityQuery;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.IEntityEventListener;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_ENMN_ON_FW_RESTART;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_EXNTM_ON_PLUGIN_REGISTERED;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_EXNTM_REGISTER_ENTITY_EVENT_LSTNR;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_EXNTM_REGISTER_PLUGIN;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.EXTNETWORK_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity.EntityType.LINK;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity.EntityType.PATH;

/**
 * Class for sending notification (and interaction) from TBM service to ExtNetworkManager
 */
public final class ExtNetworkManagerNotificator implements
        IExtNetworkManagerNotificator,
        IFwServiceRestartEventReceiver {
    private final ExtNetworkManager mExtNetworkManager;
    private final IEntityProcessor mEntityProcessor;
    private final IEntityEventListener mEntityEventListener;
    private final ITbmEntityController mTbmEntityController;
    private final TbmNetworkPlugin mExtNetworkPlugin;
    private final String mTbmExtLinkName;
    private final String mTbmExtPathName;

    private AtomicBoolean isPluginRegistered = new AtomicBoolean(false);

    public ExtNetworkManagerNotificator(ExtNetworkManager manager, IEntityProcessor entityProcessor,
            IEntityEventListener entityEventListener, ITbmEntityController tbmEntityController,
            String tbmLinkName, String tbmExtPathName) {
        Objects.requireNonNull(manager, "TBM.ExtNetworkManagerNotificator: " +
                               "ExtNetworkManager shouldn't be null");
        Objects.requireNonNull(entityProcessor, "TBM.ExtNetworkManagerNotificator: " +
                               "IEntityProcessor shouldn't be null");
        Objects.requireNonNull(entityEventListener, "TBM.ExtNetworkManagerNotificator: " +
                               "IEntityEventListener shouldn't be null");
        Objects.requireNonNull(tbmEntityController, "TBM.ExtNetworkManagerNotificator: " +
                               "ITbmEntityController shouldn't be null");

        mExtNetworkManager = manager;
        mEntityProcessor = entityProcessor;
        mEntityEventListener = entityEventListener;
        mTbmEntityController = tbmEntityController;
        mTbmExtLinkName = tbmLinkName;
        mTbmExtPathName = tbmExtPathName;
        mExtNetworkPlugin = new TbmNetworkPlugin(this::onPluginRegistered);
    }

    @Override
    public void registerPlugin() {
        MLog.i(TBM_FUNCTION_ID, TBM_EXNTM_REGISTER_PLUGIN);
        int status = mExtNetworkManager.registerPlugin(mExtNetworkPlugin);
        isPluginRegistered.set(status == ResultCode.RC_OK.getCode());
    }

    private void onPluginRegistered() {
        MLog.i(TBM_FUNCTION_ID, TBM_EXNTM_ON_PLUGIN_REGISTERED);
        final IExtNetworkControllerBinder binder = mExtNetworkPlugin.getBinder();
        mTbmEntityController.setBinder(binder);
        mEntityProcessor.setBinder(binder);

        EntityQuery linkQuery = new EntityQuery().eqType(LINK)
                .and(new EntityQuery().eqName(mTbmExtLinkName));
        EntityQuery pathQuery = new EntityQuery().eqType(PATH)
                .and(new EntityQuery().eqName(mTbmExtPathName));
        EntityQuery resultQuery = linkQuery.or(pathQuery);
        MLog.i(TBM_FUNCTION_ID, TBM_EXNTM_REGISTER_ENTITY_EVENT_LSTNR, resultQuery.toString());
        mExtNetworkManager.registerEntityEventListener(mEntityEventListener, resultQuery);

        mExtNetworkManager.getEntitiesByQuery(resultQuery)
                .forEach(entity -> mEntityProcessor.processEntities(entity.getId()));
    }

    @Override
    public void onFwServiceRestarted(String serviceName, IBinder binder) {
        if (serviceName.equals(EXTNETWORK_SERVICE)) {
            MLog.i(TBM_FUNCTION_ID, TBM_ENMN_ON_FW_RESTART);
            if (isPluginRegistered.get()) {
                registerPlugin();
            }
        }
    }
}
