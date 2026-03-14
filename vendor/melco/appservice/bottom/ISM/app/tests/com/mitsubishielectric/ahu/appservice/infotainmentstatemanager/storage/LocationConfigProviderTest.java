/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.storage;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.LCP_PERSIST_STORAGE_EXCEPTION;
import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.doThrow;
import static org.powermock.api.mockito.PowerMockito.when;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.locationcontrol.ELocationState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.storage.exceptions.PersistentStorageException;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class LocationConfigProviderTest {
    private static final String LOCATION_STATE_KEY = "LOCATION_STATE";
    private static final int LOCATION_STATE_DEFAULT_VALUE = -1;
    private static final int LOCATION_STATE_DISABLED_VALUE = 0;
    private static final int LOCATION_STATE_ENABLED_VALUE = 1;
    private static final int LOCATION_STATE_UNDEFINED_VALUE = 2;

    @Mock private IPersistentStorage mPersistentStorageMock;

    private LocationConfigProvider mLocationConfigProvider;

    @Before
    public void setUp() {
        PowerMockito.mockStatic(MLog.class);
        mLocationConfigProvider = new LocationConfigProvider(mPersistentStorageMock);
    }

    @Test(expected = NullPointerException.class)
    public void instantiate_NullPersistentStorage() {
        new LocationConfigProvider(null);
    }

    @Test
    public void loadLocationState_Disabled() {
        when(mPersistentStorageMock.getInt(LOCATION_STATE_KEY, LOCATION_STATE_DEFAULT_VALUE))
                .thenReturn(LOCATION_STATE_DISABLED_VALUE);

        assertEquals(ELocationState.DISABLED, mLocationConfigProvider.loadLocationState());
    }

    @Test
    public void loadLocationState_Enabled() {
        when(mPersistentStorageMock.getInt(LOCATION_STATE_KEY, LOCATION_STATE_DEFAULT_VALUE))
                .thenReturn(LOCATION_STATE_ENABLED_VALUE);

        assertEquals(ELocationState.ENABLED, mLocationConfigProvider.loadLocationState());
    }

    @Test
    public void loadLocationState_Undefined() {
        when(mPersistentStorageMock.getInt(LOCATION_STATE_KEY, LOCATION_STATE_DEFAULT_VALUE))
                .thenReturn(LOCATION_STATE_UNDEFINED_VALUE);

        assertEquals(ELocationState.UNDEFINED, mLocationConfigProvider.loadLocationState());
    }

    @Test
    public void loadLocationState_StorageException() {
        when(mPersistentStorageMock.getInt(LOCATION_STATE_KEY, LOCATION_STATE_DEFAULT_VALUE))
                .thenThrow(PersistentStorageException.class);

        assertEquals(ELocationState.UNDEFINED, mLocationConfigProvider.loadLocationState());

        PowerMockito.verifyStatic(MLog.class);
        MLog.w(
                ISM_FUNCTION_ID,
                LCP_PERSIST_STORAGE_EXCEPTION,
                PersistentStorageException.class.getCanonicalName());
    }

    @Test(expected = IllegalArgumentException.class)
    public void saveLocationState_NullState() {
        mLocationConfigProvider.saveLocationState(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void saveLocationState_Undefined() {
        mLocationConfigProvider.saveLocationState(ELocationState.UNDEFINED);
    }

    @Test
    public void saveLocationState_Enabled() {
        mLocationConfigProvider.saveLocationState(ELocationState.ENABLED);

        verify(mPersistentStorageMock).putInt(LOCATION_STATE_KEY, LOCATION_STATE_ENABLED_VALUE);
    }

    @Test
    public void saveLocationState_Disabled() {
        mLocationConfigProvider.saveLocationState(ELocationState.DISABLED);

        verify(mPersistentStorageMock).putInt(LOCATION_STATE_KEY, LOCATION_STATE_DISABLED_VALUE);
    }

    @Test
    public void saveLocationState_StorageException() {
        doThrow(new PersistentStorageException())
                .when(mPersistentStorageMock)
                .putInt(LOCATION_STATE_KEY, LOCATION_STATE_ENABLED_VALUE);

        mLocationConfigProvider.saveLocationState(ELocationState.ENABLED);

        PowerMockito.verifyStatic(MLog.class);
        MLog.w(
                ISM_FUNCTION_ID,
                LCP_PERSIST_STORAGE_EXCEPTION,
                PersistentStorageException.class.getCanonicalName());
    }
}
