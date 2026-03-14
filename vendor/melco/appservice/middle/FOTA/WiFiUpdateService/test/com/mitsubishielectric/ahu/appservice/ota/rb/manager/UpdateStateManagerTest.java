/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.manager;

import com.mitsubishielectric.ahu.appservice.ota.common.persist.PersistentStore;
import com.mitsubishielectric.ahu.appservice.ota.rb.condition.UpdateType;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class UpdateStateManagerTest {
    private final static String UPDATE_SUCCESSFUL_KEY = "update_state_update_successful";
    private final static String DOWNLOAD_PAUSED_KEY = "update_state_is_paused";
    private final static String UPDATE_TYPE_KEY = "update_state_type";
    private final static String DP_FILE_SIZE_KEY = "update_state_dp_file_size";
    private final static String INSTALLATION_TIME_KEY = "installation_time";

    private UpdateStateManager mUpdateStateManager;
    private PersistentStore mPersistentStoreMock;

    @Before
    public void setUp() {
        mPersistentStoreMock = mock(PersistentStore.class);
        mUpdateStateManager = new UpdateStateManager(mPersistentStoreMock);
    }

    @Test
    public void setUpdateSuccessful() {
        mUpdateStateManager.setUpdateSuccessful(true);
        verify(mPersistentStoreMock).writeBoolean(UPDATE_SUCCESSFUL_KEY, true);

        mUpdateStateManager.setUpdateSuccessful(false);
        verify(mPersistentStoreMock).writeBoolean(UPDATE_SUCCESSFUL_KEY, false);
    }

    @Test
    public void setDownloadPaused() {
        mUpdateStateManager.setDownloadPaused(true);
        verify(mPersistentStoreMock).writeBoolean(DOWNLOAD_PAUSED_KEY, true);

        mUpdateStateManager.setDownloadPaused(false);
        verify(mPersistentStoreMock).writeBoolean(DOWNLOAD_PAUSED_KEY, false);
    }

    @Test
    public void setUpdateType() {
        mUpdateStateManager.setUpdateType(UpdateType.CRITICAL);
        verify(mPersistentStoreMock).writeInt(UPDATE_TYPE_KEY, 3);

        mUpdateStateManager.setUpdateType(UpdateType.REGULAR);
        verify(mPersistentStoreMock).writeInt(UPDATE_TYPE_KEY, 2);

        mUpdateStateManager.setUpdateType(UpdateType.SILENT);
        verify(mPersistentStoreMock).writeInt(UPDATE_TYPE_KEY, 1);

        mUpdateStateManager.setUpdateType(UpdateType.UNKNOWN);
        verify(mPersistentStoreMock).writeInt(UPDATE_TYPE_KEY, 0);
    }

    @Test
    public void setDpFileSize() {
        final int size = 42;
        mUpdateStateManager.setDpFileSize(size);
        verify(mPersistentStoreMock).writeInt(DP_FILE_SIZE_KEY, size);
    }

    @Test
    public void setInstallationTime() {
        final int size = 7;
        mUpdateStateManager.setInstallationTime(size);
        verify(mPersistentStoreMock).writeInt(INSTALLATION_TIME_KEY, size);
    }

    @Test
    public void isUpdateSuccessful() {
        final boolean expectedValue1 = false;
        final boolean expectedValue2 = true;

        when(mPersistentStoreMock.readBoolean(UPDATE_SUCCESSFUL_KEY, false)).thenReturn(expectedValue1);

        final boolean actualValue1 = mUpdateStateManager.isUpdateSuccessful();
        assertEquals(expectedValue1, actualValue1);

        when(mPersistentStoreMock.readBoolean(UPDATE_SUCCESSFUL_KEY, false)).thenReturn(expectedValue2);

        final boolean actualValue2 = mUpdateStateManager.isUpdateSuccessful();
        assertEquals(expectedValue2, actualValue2);

        verify(mPersistentStoreMock, times(2)).readBoolean(UPDATE_SUCCESSFUL_KEY, false);
    }

    @Test
    public void isDownloadPaused() {
        final boolean expectedValue1 = false;
        final boolean expectedValue2 = true;

        when(mPersistentStoreMock.readBoolean(DOWNLOAD_PAUSED_KEY, false)).thenReturn(expectedValue1);

        final boolean actualValue1 = mUpdateStateManager.isDownloadPaused();
        assertEquals(expectedValue1, actualValue1);

        when(mPersistentStoreMock.readBoolean(DOWNLOAD_PAUSED_KEY, false)).thenReturn(expectedValue2);

        final boolean actualValue2 = mUpdateStateManager.isDownloadPaused();
        assertEquals(expectedValue2, actualValue2);

        verify(mPersistentStoreMock, times(2)).readBoolean(DOWNLOAD_PAUSED_KEY, false);

    }

    @Test
    public void isSilentUpdate() {
        when(mPersistentStoreMock.readInt(UPDATE_TYPE_KEY, 0)).thenReturn(UpdateType.CRITICAL.getValue());
        assertFalse(mUpdateStateManager.isSilentUpdate());

        when(mPersistentStoreMock.readInt(UPDATE_TYPE_KEY, 0)).thenReturn(UpdateType.SILENT.getValue());
        assertTrue(mUpdateStateManager.isSilentUpdate());
    }

    @Test
    public void getDpFileSize() {
        final int expectedValue1 = 0;
        final int expectedValue2 = 42;

        when(mPersistentStoreMock.readInt(DP_FILE_SIZE_KEY, 0)).thenReturn(expectedValue1);

        final int actualValue1 = mUpdateStateManager.getDpFileSize();
        assertEquals(expectedValue1, actualValue1);

        when(mPersistentStoreMock.readInt(DP_FILE_SIZE_KEY, 0)).thenReturn(expectedValue2);

        final int actualValue2 = mUpdateStateManager.getDpFileSize();
        assertEquals(expectedValue2, actualValue2);

        verify(mPersistentStoreMock, times(2)).readInt(DP_FILE_SIZE_KEY, 0);

    }

    @Test
    public void getInstallationTime() {
        final int expectedValue1 = 0;
        final int expectedValue2 = 7;

        when(mPersistentStoreMock.readInt(INSTALLATION_TIME_KEY, 0)).thenReturn(expectedValue1);

        final int actualValue1 = mUpdateStateManager.getInstallationTime();
        assertEquals(expectedValue1, actualValue1);

        when(mPersistentStoreMock.readInt(INSTALLATION_TIME_KEY, 0)).thenReturn(expectedValue2);

        final int actualValue2 = mUpdateStateManager.getInstallationTime();
        assertEquals(expectedValue2, actualValue2);

        verify(mPersistentStoreMock, times(2)).readInt(INSTALLATION_TIME_KEY, 0);

    }

    @Test
    public void reset() {
        mUpdateStateManager.reset();

        verify(mPersistentStoreMock).remove(DOWNLOAD_PAUSED_KEY);
        verify(mPersistentStoreMock).remove(UPDATE_TYPE_KEY);
        verify(mPersistentStoreMock).remove(DP_FILE_SIZE_KEY);
        verify(mPersistentStoreMock).remove(INSTALLATION_TIME_KEY);
    }
}