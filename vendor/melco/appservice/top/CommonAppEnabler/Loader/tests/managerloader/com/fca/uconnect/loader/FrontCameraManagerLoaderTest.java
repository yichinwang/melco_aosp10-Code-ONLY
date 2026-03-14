/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnect.loader;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import android.content.ServiceConnection;
import android.content.ComponentName;
import android.os.IBinder;

public class FrontCameraManagerLoaderTest {

    private FrontCameraManagerLoader mManager;

    @BeforeEach
    public void init() {
        mManager = new FrontCameraManagerLoader("prm1", "prm2", "prm3");
    }

    @Test
    public void MRL_53444_UT_001_createManmager() {
        assertNotNull(mManager.createManager("prm"));
    }

    @Test
    public void MRL_53444_UT_002_createServiceConnection_onServiceConnected() {
        ServiceConnection connection = mManager.createServiceConnection();
        connection.onServiceConnected(new ComponentName("prm1", "prm2"), new IBinder() {

            @Override
            public void create() {

            }

        });
    }

    @Test
    public void MRL_53444_UT_003_createServiceConnection_onServiceConnected_nulledBinder() {
        ServiceConnection connection = mManager.createServiceConnection();
        connection.onServiceConnected(new ComponentName("prm1", "prm2"), null);
    }

    @Test
    public void MRL_53444_UT_004_createServiceConnection_onServiceDisconnected() {
        ServiceConnection connection = mManager.createServiceConnection();
        connection.onServiceDisconnected(new ComponentName("prm1", "prm2"));
    }

}
