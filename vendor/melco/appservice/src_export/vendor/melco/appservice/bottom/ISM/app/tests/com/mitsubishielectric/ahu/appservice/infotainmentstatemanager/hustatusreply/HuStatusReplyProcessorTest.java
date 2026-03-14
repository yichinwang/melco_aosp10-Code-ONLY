package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hustatusreply;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EResetReason;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.adapters.ILogSnapshotWriter;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class HuStatusReplyProcessorTest {

    private HuStatusReplyProcessor mReplyProcessor;

    @Mock ILogSnapshotWriter mSnapshotWriterMock;

    @Before
    public void initHuStatusReplyProcessorTest() {
        mockStatic(MLog.class);
        mReplyProcessor = new HuStatusReplyProcessor(mSnapshotWriterMock);
    }

    @Test
    public void processResetReasonVCPUReset() {
        mReplyProcessor.processResetReason(EResetReason.VCPUReset);

        verify(mSnapshotWriterMock, times(1))
                .doSnapshot(EResetReason.getSysTag(EResetReason.VCPUReset));
    }

    @Test
    public void processResetReasonHighVoltage() {
        mReplyProcessor.processResetReason(EResetReason.HighVoltage);

        verify(mSnapshotWriterMock, times(1))
                .doSnapshot(EResetReason.getSysTag(EResetReason.HighVoltage));
    }

    @Test
    public void processResetReasonLowVoltage() {
        mReplyProcessor.processResetReason(EResetReason.LowVoltage);

        verify(mSnapshotWriterMock, times(1))
                .doSnapshot(EResetReason.getSysTag(EResetReason.LowVoltage));
    }

    @Test
    public void processResetReasonHUHighTemp() {
        mReplyProcessor.processResetReason(EResetReason.HUHighTemp);

        verify(mSnapshotWriterMock, times(1))
                .doSnapshot(EResetReason.getSysTag(EResetReason.HUHighTemp));
    }

    @Test
    public void processResetReasonMainSanity() {
        mReplyProcessor.processResetReason(EResetReason.MainSanity);

        verify(mSnapshotWriterMock, times(1))
                .doSnapshot(EResetReason.getSysTag(EResetReason.MainSanity));
    }

    @Test
    public void processResetReasonOther() {
        mReplyProcessor.processResetReason(EResetReason.Other);

        verify(mSnapshotWriterMock, times(1))
                .doSnapshot(EResetReason.getSysTag(EResetReason.Other));
    }

    @Test
    public void processNotRelevant() {
        mReplyProcessor.processResetReason(EResetReason.NoReset);
        mReplyProcessor.processResetReason(EResetReason.ResetByResetReq);
        mReplyProcessor.processResetReason(EResetReason.FactoryReset);
        mReplyProcessor.processResetReason(EResetReason.ManualReset);

        verify(mSnapshotWriterMock, times(0)).doSnapshot(any());
    }

    @Test(expected = IllegalArgumentException.class)
    public void processException() {
        doThrow(IllegalArgumentException.class).when(mSnapshotWriterMock).doSnapshot(any());
        mReplyProcessor.processResetReason(EResetReason.Other);

        mSnapshotWriterMock.doSnapshot(EResetReason.getSysTag(EResetReason.VCPUReset));
    }
}
