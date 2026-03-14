/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.storage;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.OLCP_PERSIST_STORAGE_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.OLCP_PERSIST_STORAGE_FAIL;
import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.doThrow;
import static org.powermock.api.mockito.PowerMockito.when;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EOtaLockState;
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
public class OtaLockConfigProviderTest {
    private static final String OTA_LOCK_STATE_KEY = "OTA_LOCK_STATE";
    private static final int OTA_LOCK_ON = 1;
    private static final int OTA_LOCK_OFF = 0;
    private static final int DEFAULT_VALUE = -1;

    @Mock private IPersistentStorage mPersistentStorageMock;

    private OtaLockConfigProvider mOtaLockConfigProvider;

    @Before
    public void setUp() {
        PowerMockito.mockStatic(MLog.class);
        mOtaLockConfigProvider = new OtaLockConfigProvider(mPersistentStorageMock);
    }

    @Test(expected = NullPointerException.class)
    public void instantiate_NullPersistentStorage() {
        new OtaLockConfigProvider(null);
    }

    @Test
    public void loadOtaLockState_Off() {
        when(mPersistentStorageMock.getInt(OTA_LOCK_STATE_KEY, DEFAULT_VALUE))
                .thenReturn(OTA_LOCK_OFF);

        assertEquals(EOtaLockState.OFF, mOtaLockConfigProvider.loadOtaLockState());
    }

    @Test
    public void loadOtaLockState_On() {
        when(mPersistentStorageMock.getInt(OTA_LOCK_STATE_KEY, DEFAULT_VALUE))
                .thenReturn(OTA_LOCK_ON);

        assertEquals(EOtaLockState.ON, mOtaLockConfigProvider.loadOtaLockState());
    }

    @Test
    public void loadOtaLockState_StorageFail() {
        when(mPersistentStorageMock.getInt(OTA_LOCK_STATE_KEY, DEFAULT_VALUE))
                .thenReturn(DEFAULT_VALUE);

        assertEquals(EOtaLockState.OFF, mOtaLockConfigProvider.loadOtaLockState());

        PowerMockito.verifyStatic(MLog.class);
        MLog.i(ISM_FUNCTION_ID, OLCP_PERSIST_STORAGE_FAIL);
    }

    @Test
    public void loadOtaLockState_StorageException() {
        when(mPersistentStorageMock.getInt(OTA_LOCK_STATE_KEY, DEFAULT_VALUE))
                .thenThrow(PersistentStorageException.class);

        assertEquals(EOtaLockState.OFF, mOtaLockConfigProvider.loadOtaLockState());

        PowerMockito.verifyStatic(MLog.class);
        MLog.w(
                ISM_FUNCTION_ID,
                OLCP_PERSIST_STORAGE_EXCEPTION,
                PersistentStorageException.class.getCanonicalName());
    }

    @Test(expected = IllegalArgumentException.class)
    public void saveOtaLockState_NullState() {
        mOtaLockConfigProvider.saveOtaLockState(null);
    }

    @Test
    public void saveOtaLockState_StateOn() {
        mOtaLockConfigProvider.saveOtaLockState(EOtaLockState.ON);

        verify(mPersistentStorageMock).putInt(OTA_LOCK_STATE_KEY, OTA_LOCK_ON);
    }

    @Test
    public void saveOtaLockState_StateOff() {
        mOtaLockConfigProvider.saveOtaLockState(EOtaLockState.OFF);

        verify(mPersistentStorageMock).putInt(OTA_LOCK_STATE_KEY, OTA_LOCK_OFF);
    }

    @Test
    public void saveOtaLockState_StorageException() {
        doThrow(new PersistentStorageException())
                .when(mPersistentStorageMock)
                .putInt(OTA_LOCK_STATE_KEY, OTA_LOCK_OFF);

        mOtaLockConfigProvider.saveOtaLockState(EOtaLockState.OFF);

        PowerMockito.verifyStatic(MLog.class);
        MLog.w(
                ISM_FUNCTION_ID,
                OLCP_PERSIST_STORAGE_EXCEPTION,
                PersistentStorageException.class.getCanonicalName());
    }
}
