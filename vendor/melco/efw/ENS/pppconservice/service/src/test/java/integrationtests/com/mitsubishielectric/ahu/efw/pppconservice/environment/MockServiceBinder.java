/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.pppconservice.environment;

import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkServiceBinderAdapter;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IExtNetworkControllerBinder;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.EntityQuery;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.linkmonitor.ILinkEventListener;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.IExtNetworkPlugin;
import java.util.List;
import org.junit.Assert;

public class MockServiceBinder extends ExtNetworkServiceBinderAdapter {
    private IExtNetworkControllerBinder mControllerBinder;
    private ILinkEventListener mLinkEventListener;

    public void setControllerBinder(IExtNetworkControllerBinder controllerBinder) {
        mControllerBinder = controllerBinder;
    }

    @Override
    public int registerPlugin(IExtNetworkPlugin plugin) {
        int result = ResultCode.RC_ERROR.getCode();
        try {
            if (plugin != null) {
                plugin.onRegister(mControllerBinder);
                result = ResultCode.RC_OK.getCode();
            }
        } catch (RemoteException e) {
            e.printStackTrace();
            Assert.fail("Plugin registration failed");
        }
        return result;
    }

    @Override
    public List<Entity> getEntitiesByQuery(EntityQuery entityQuery) throws RemoteException {
        List<Entity> result = null;
        if (mControllerBinder instanceof MockControllerBinder) {
            MockControllerBinder controllerBinder = (MockControllerBinder) mControllerBinder;
            List<Entity> entities = controllerBinder.getEntities();
            result = entityQuery.eval(entities);
        }
        return result;
    }

    @Override
    public int registerLinkEventListener(
            ILinkEventListener iLinkEventListener, EntityQuery entityQuery) {
        mLinkEventListener = iLinkEventListener;
        return super.registerLinkEventListener(iLinkEventListener, entityQuery);
    }

    public ILinkEventListener getLinkEventListener() {
        return mLinkEventListener;
    }
}
