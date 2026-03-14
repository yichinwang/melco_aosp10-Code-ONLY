/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.adapters;

import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.logdogservice.LogdogConstants;
import com.mitsubishielectric.ahu.efw.lib.logdogservice.LogdogLogRequestManager;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class LogDogSnapshotAdapterTest {
    @Mock private LogdogLogRequestManager mLogdogLogRequestManagerMock;

    @InjectMocks private LogDogSnapshotAdapter mLogDogSnapshotAdapter;

    @Before
    public void setUp() {
        mockStatic(MLog.class);
        mLogDogSnapshotAdapter = new LogDogSnapshotAdapter(mLogdogLogRequestManagerMock);
    }

    @Test
    public void doSnapshotSuccess() throws RemoteException {
        doNothing()
                .when(mLogdogLogRequestManagerMock)
                .requestSnapshotLog(
                        LogdogConstants.OUTPUT_KIND_STANDARD,
                        LogdogConstants.PRIORITY_RESET,
                        false,
                        "TEST_TAG");
        mLogDogSnapshotAdapter.doSnapshot("TEST_TAG");
        verify(mLogdogLogRequestManagerMock)
                .requestSnapshotLog(
                        LogdogConstants.OUTPUT_KIND_STANDARD,
                        LogdogConstants.PRIORITY_RESET,
                        false,
                        "TEST_TAG");
    }

    @Test
    public void doSnapshotRemoteException() throws RemoteException {
        doThrow(new RemoteException())
                .when(mLogdogLogRequestManagerMock)
                .requestSnapshotLog(
                        LogdogConstants.OUTPUT_KIND_STANDARD,
                        LogdogConstants.PRIORITY_RESET,
                        false,
                        "TEST_TAG");
        mLogDogSnapshotAdapter.doSnapshot("TEST_TAG");
        verify(mLogdogLogRequestManagerMock)
                .requestSnapshotLog(
                        LogdogConstants.OUTPUT_KIND_STANDARD,
                        LogdogConstants.PRIORITY_RESET,
                        false,
                        "TEST_TAG");
    }

    @Test
    public void backupEventLogSuccess() throws RemoteException {
        mLogDogSnapshotAdapter.backupEventLog();

        verify(mLogdogLogRequestManagerMock).backupEventLog();
    }

    @Test
    public void backupEventLogRemoteException() throws RemoteException {
        doThrow(new RemoteException()).when(mLogdogLogRequestManagerMock).backupEventLog();

        mLogDogSnapshotAdapter.backupEventLog();

        verify(mLogdogLogRequestManagerMock).backupEventLog();
    }
}
