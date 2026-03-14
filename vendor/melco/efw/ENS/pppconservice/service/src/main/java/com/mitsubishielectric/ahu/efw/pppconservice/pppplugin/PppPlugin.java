/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.pppconservice.pppplugin;

import static com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.PPP_PLUGIN_GET_ENTITY_CONTROLLER;
import static com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.PPP_PLUGIN_GET_PLUGIN_CONFIG;
import static com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.PPP_PLUGIN_GET_REGISTER_CAPABILITY_RESOLVER;

import android.annotation.NonNull;
import android.content.Context;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.IEntityController;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.common.BasePlugin;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.common.ChainHolder;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.common.PluginConfigProvider;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.IReader;
import com.mitsubishielectric.ahu.efw.pppconservice.Constants;
import com.mitsubishielectric.ahu.efw.pppconservice.PppLogWrapper;
import com.mitsubishielectric.ahu.efw.pppconservice.Properties;
import com.mitsubishielectric.ahu.efw.pppconservice.R;

public class PppPlugin extends BasePlugin {
    private final PppLogWrapper mLog = new PppLogWrapper();
    //    private final ConnectionManagementServiceManager mCmsManager =
    //            ConnectionManagementServiceManager.getInstance();
    private final PppEntityController mPppController;
    private final PluginConfigProvider mConfigProvider;
    private ChainHolder mChainHolder;

    public PppPlugin(Context context) {
        super("PppConPlugin");
        PppActionWrapper pppActionWrapper = new PppActionWrapper();
        PppConfigurationHelper pppConfigurationHelper =
                new PppConfigurationHelper(context.getAssets());
        mPppController = new PppEntityController(pppActionWrapper, pppConfigurationHelper);
        mConfigProvider = new PluginConfigProvider(context);
    }

    @Override
    public IReader getPluginConfig() {
        mLog.i(PPP_PLUGIN_GET_PLUGIN_CONFIG);
        int xmlResourceId = R.xml.pppconfig;
        String configPath = Properties.getStringProp(Constants.PROP_PLUGIN_CONF_PATH);
        return mConfigProvider.getPluginConfig(xmlResourceId, configPath);
    }

    @Override
    public IEntityController getEntityController() {
        mLog.i(PPP_PLUGIN_GET_ENTITY_CONTROLLER);
        return mPppController;
    }

    @Override
    public boolean chainPostActions(@NonNull ChainHolder chainHolder) {
        mChainHolder = chainHolder;
        return true;
    }

    @Override
    public int registerCapabilityResolver() {
        mLog.i(PPP_PLUGIN_GET_REGISTER_CAPABILITY_RESOLVER);
        int result = ResultCode.RC_OK.getCode();
        //        int result = ResultCode.RC_ERROR.getCode();
        //
        //        UsbSerialResolver resolver = new UsbSerialResolver(mChainHolder);
        //        Capabilities capabilities = new Capabilities();
        //        capabilities.add(CAP_ENS_TCU);
        //        capabilities.add(CAP_ENS_LUF);
        //        int resolverRegistrationStatus =
        //                mCmsManager.registerCapabilityResolver(resolver, 0,
        // capabilities).getStatus();
        //
        //        int systemMask = EventListenerAdapter.FLAG_SUBSYSTEM_CMS_EVENTS;
        //        int typeMask = EventListenerAdapter.FLAG_TYPE_CMS_DEVICE_CAPABILITY_EVENTS;
        //        IEventListener eventListener = resolver.getCapabilityUpdateListener();
        //        int eventListenerRegistrationStatus =
        //                mCmsManager.registerEventListener(eventListener, systemMask,
        // typeMask).getStatus();
        //
        //        if (resolverRegistrationStatus == SUCCESS && eventListenerRegistrationStatus ==
        // SUCCESS) {
        //            result = ResultCode.RC_OK.getCode();
        //        }

        return result;
    }
}
