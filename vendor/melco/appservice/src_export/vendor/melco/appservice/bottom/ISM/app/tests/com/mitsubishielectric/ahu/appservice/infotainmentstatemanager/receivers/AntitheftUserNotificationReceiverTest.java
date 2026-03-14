package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.ANTITHEFT_STATE_OFF;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.ANTITHEFT_STATE_ON;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.USER_OFF;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.USER_ON;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.InterCpuMessageIndexes;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IAntitheftUserOnNotificationProcessor;
import java.io.InvalidObjectException;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
public class AntitheftUserNotificationReceiverTest {
    @Mock private IAntitheftUserOnNotificationProcessor mAntitheftUserOnNotificationProcessorMock;

    private AntitheftUserNotificationReceiver uut;

    private byte[] mGivenData;

    @Before
    public void setUp() {
        uut = new AntitheftUserNotificationReceiver(mAntitheftUserOnNotificationProcessorMock);

        mGivenData = new byte[8];
    }

    @Test
    public void notifyProcessor_ANTITHEFT_STATE_ON() throws InvalidObjectException {
        mGivenData[InterCpuMessageIndexes.ANTI_THEFT_INDEX] = ANTITHEFT_STATE_ON;
        mGivenData[InterCpuMessageIndexes.USER_MODE_INDEX] = USER_ON; // ignored

        uut.notifyProcessor(mGivenData);

        verify(mAntitheftUserOnNotificationProcessorMock)
                .onAntitheftUserOnStateChanged(eq(true), anyBoolean());
    }

    @Test
    public void notifyProcessor_ANTITHEFT_STATE_OFF() throws InvalidObjectException {
        mGivenData[InterCpuMessageIndexes.ANTI_THEFT_INDEX] = ANTITHEFT_STATE_OFF;
        mGivenData[InterCpuMessageIndexes.USER_MODE_INDEX] = USER_ON; // ignored

        uut.notifyProcessor(mGivenData);

        verify(mAntitheftUserOnNotificationProcessorMock)
                .onAntitheftUserOnStateChanged(eq(false), anyBoolean());
    }

    @Test(expected = InvalidObjectException.class)
    public void notifyProcessor_InvalidObjectException_ANTITHEFT_STATE()
            throws InvalidObjectException {
        mGivenData[InterCpuMessageIndexes.ANTI_THEFT_INDEX] = 100; // out of data range
        mGivenData[InterCpuMessageIndexes.USER_MODE_INDEX] = USER_ON; // ignored

        uut.notifyProcessor(mGivenData);
    }

    @Test
    public void notifyProcessor_USER_ON() throws InvalidObjectException {
        mGivenData[InterCpuMessageIndexes.ANTI_THEFT_INDEX] = ANTITHEFT_STATE_ON; // ignored
        mGivenData[InterCpuMessageIndexes.USER_MODE_INDEX] = USER_ON;

        uut.notifyProcessor(mGivenData);

        verify(mAntitheftUserOnNotificationProcessorMock)
                .onAntitheftUserOnStateChanged(anyBoolean(), eq(true));
    }

    @Test
    public void notifyProcessor_USER_OFF() throws InvalidObjectException {
        mGivenData[InterCpuMessageIndexes.ANTI_THEFT_INDEX] = ANTITHEFT_STATE_ON; // ignored
        mGivenData[InterCpuMessageIndexes.USER_MODE_INDEX] = USER_OFF;

        uut.notifyProcessor(mGivenData);

        verify(mAntitheftUserOnNotificationProcessorMock)
                .onAntitheftUserOnStateChanged(anyBoolean(), eq(false));
    }

    @Test(expected = InvalidObjectException.class)
    public void notifyProcessor_InvalidObjectException_USER() throws InvalidObjectException {
        mGivenData[InterCpuMessageIndexes.ANTI_THEFT_INDEX] = ANTITHEFT_STATE_ON; // ignored
        mGivenData[InterCpuMessageIndexes.USER_MODE_INDEX] = 100; // out of data range

        uut.notifyProcessor(mGivenData);
    }
}
