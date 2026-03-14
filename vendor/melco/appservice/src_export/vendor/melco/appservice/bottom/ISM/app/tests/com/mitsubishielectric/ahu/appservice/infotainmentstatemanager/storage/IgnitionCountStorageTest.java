/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.storage;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ICS_PERSISTENT_STORAGE_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.when;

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
public class IgnitionCountStorageTest {
    private static final String IGNITION_COUNT_KEY = "IGNITION_COUNT";
    private static final int IGNITION_COUNT_INITIAL_VALUE = 0;
    private static final int IGNITION_COUNT_VALUE = 1;

    @Mock private IPersistentStorage mPersistentStorageMock;

    private IgnitionCountStorage mIgnitionCountStorage;

    @Before
    public void setUp() {
        PowerMockito.mockStatic(MLog.class);
        mIgnitionCountStorage = new IgnitionCountStorage(mPersistentStorageMock);
    }

    @Test(expected = NullPointerException.class)
    public void instantiate_NullPersistentStorage() {
        new IgnitionCountStorage(null);
    }

    @Test
    public void readIgnitionCount() {
        when(mPersistentStorageMock.getInt(IGNITION_COUNT_KEY, IGNITION_COUNT_INITIAL_VALUE))
                .thenReturn(IGNITION_COUNT_VALUE);

        assertEquals(mIgnitionCountStorage.readIgnitionCount(), IGNITION_COUNT_VALUE);
    }

    @Test
    public void readIgnitionCount_StorageException() {
        when(mPersistentStorageMock.getInt(IGNITION_COUNT_KEY, IGNITION_COUNT_INITIAL_VALUE))
                .thenThrow(PersistentStorageException.class);

        assertEquals(mIgnitionCountStorage.readIgnitionCount(), IGNITION_COUNT_INITIAL_VALUE);

        PowerMockito.verifyStatic(MLog.class);
        MLog.w(
                ISM_FUNCTION_ID,
                ICS_PERSISTENT_STORAGE_EXCEPTION,
                PersistentStorageException.class.getCanonicalName());
    }

    @Test
    public void writeIgnitionCount() {
        mIgnitionCountStorage.writeIgnitionCount(IGNITION_COUNT_VALUE);

        verify(mPersistentStorageMock).putInt(IGNITION_COUNT_KEY, IGNITION_COUNT_VALUE);
    }

    @Test
    public void writeIgnitionCount_StorageException() {
        doThrow(PersistentStorageException.class)
                .when(mPersistentStorageMock)
                .putInt(IGNITION_COUNT_KEY, IGNITION_COUNT_VALUE);

        mIgnitionCountStorage.writeIgnitionCount(IGNITION_COUNT_VALUE);

        PowerMockito.verifyStatic(MLog.class);
        MLog.w(
                ISM_FUNCTION_ID,
                ICS_PERSISTENT_STORAGE_EXCEPTION,
                PersistentStorageException.class.getCanonicalName());
    }
}
