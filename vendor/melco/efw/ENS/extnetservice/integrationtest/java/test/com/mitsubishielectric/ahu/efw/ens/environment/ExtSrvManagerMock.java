/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ens.environment;

import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.isNull;

import android.os.IBinder;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import org.junit.Before;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;

@PrepareForTest(ExtSrvManager.class)
public class ExtSrvManagerMock implements IEnsEnvironment {

    private final Map<String, IBinder> mCache = Collections.synchronizedMap(new HashMap<>());
    @Mock private ExtSrvManager mEsm;
    @Mock IBinder mVpsBinder;
    private int mNumberOfSetBinderCalls;

    @Override
    @Before
    public void before() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(ExtSrvManager.class);
        PowerMockito.when(ExtSrvManager.getInstance()).thenReturn(mEsm);

        Mockito.doAnswer(
                        invocation -> {
                            mCache.put(invocation.getArgument(0), invocation.getArgument(1));
                            return null;
                        })
                .when(mEsm)
                .addService(anyString(), any(IBinder.class));

        Mockito.doAnswer(
                        invocation -> {
                            String key = invocation.getArgument(0);
                            mCache.remove(key);
                            return null;
                        })
                .when(mEsm)
                .addService(anyString(), isNull());

        Mockito.doAnswer(
                        invocation -> {
                            return mCache.get(invocation.getArgument(0));
                        })
                .when(mEsm)
                .getService(anyString());

        try {
            PowerMockito.doAnswer(
                            invocation -> {
                                mNumberOfSetBinderCalls++;
                                return null;
                            })
                    .when(ExtSrvManager.class, "setBinder", any(IBinder.class));
        } catch (Exception e) {
            fail("Unexpected exception: " + e.getMessage());
        }

        mCache.put(Const.VEHICLE_POWER_SERVICE, mVpsBinder);
    }

    @Override
    public <T> T getInstance() {
        return (T) mEsm;
    }

    public int getNumberOfSetBinderCalls() {
        return mNumberOfSetBinderCalls;
    }
}
