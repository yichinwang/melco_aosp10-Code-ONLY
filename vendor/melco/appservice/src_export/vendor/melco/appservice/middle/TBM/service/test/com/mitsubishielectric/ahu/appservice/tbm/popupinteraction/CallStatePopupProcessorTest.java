/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.popupinteraction;

import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.InternalPopupNames.ASSIST_CALL_IN_PROGRESS;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.InternalPopupNames.SOS_CALL_FEATURE_NOT_AVAILABLE;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.InternalPopupNames.SOS_CALL_IN_PROGRESS;

import com.mitsubishielectric.ahu.appservice.tbm.ECallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ECallType;
import com.mitsubishielectric.ahu.appservice.tbm.EFailStatus;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EMarketArea;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class CallStatePopupProcessorTest {

    private final TbmPopupManagerMock mTbmPopupManager = new TbmPopupManagerMock();
    private CallStatePopupProcessor mProcessor;

    @Test
    public void testCallStateProcessing() {
        mProcessor = new CallStatePopupProcessor(mTbmPopupManager, EMarketArea.EMEA);

        mProcessor.onSosFailChanged(EFailStatus.FAIL_STATUS_NOT_PRESENT);
        Assert.assertNull(mTbmPopupManager.getCurrentPopup());

        mProcessor.onCallStateChanged(ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_LOADING);
        Assert.assertEquals(SOS_CALL_FEATURE_NOT_AVAILABLE, mTbmPopupManager.getCurrentPopup());

        mProcessor.onProvisioningChanged(true, ECallType.TYPE_CALL_ECALL);

        // This sleep is added due to provisioning update delay
        try {
            Thread.sleep(200);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        Assert.assertEquals(SOS_CALL_IN_PROGRESS, mTbmPopupManager.getCurrentPopup());

        mProcessor.onCallStateChanged(ECallType.TYPE_CALL_ASSIST,
                ECallStatus.STATE_CALL_CALL_ESTABLISHED);
        Assert.assertEquals(ASSIST_CALL_IN_PROGRESS, mTbmPopupManager.getCurrentPopup());

        mProcessor.onCallStateChanged(ECallType.TYPE_CALL_ASSIST, ECallStatus.STATE_CALL_IDLE);
        Assert.assertNull(mTbmPopupManager.getCurrentPopup());
    }

    @Test
    public void testAssistEndOnECallUpgrade() {
        mProcessor = new CallStatePopupProcessor(mTbmPopupManager, EMarketArea.EMEA);
        mProcessor.onSosFailChanged(EFailStatus.FAIL_STATUS_NOT_PRESENT);
        mProcessor.onProvisioningChanged(true, ECallType.TYPE_CALL_ECALL);
        mProcessor.onCallStateChanged(ECallType.TYPE_CALL_ECALL,
                ECallStatus.STATE_CALL_CALL_UPGRADE);
        Assert.assertEquals(SOS_CALL_IN_PROGRESS, mTbmPopupManager.getCurrentPopup());

        mProcessor.onCallStateChanged(ECallType.TYPE_CALL_ASSIST, ECallStatus.STATE_CALL_IDLE);
        Assert.assertEquals(SOS_CALL_IN_PROGRESS, mTbmPopupManager.getCurrentPopup());

        mProcessor.onCallStateChanged(ECallType.TYPE_CALL_IVA, ECallStatus.STATE_CALL_IDLE);
        Assert.assertEquals(SOS_CALL_IN_PROGRESS, mTbmPopupManager.getCurrentPopup());
    }

    @Test
    public void testAssistEndOnAcnCallUpgrade() {
        mProcessor = new CallStatePopupProcessor(mTbmPopupManager, EMarketArea.EMEA);
        mProcessor.onSosFailChanged(EFailStatus.FAIL_STATUS_NOT_PRESENT);
        mProcessor.onProvisioningChanged(true, ECallType.TYPE_CALL_ACNCALL);
        mProcessor.onCallStateChanged(ECallType.TYPE_CALL_ACNCALL,
                ECallStatus.STATE_CALL_CALL_UPGRADE);
        Assert.assertEquals(SOS_CALL_IN_PROGRESS, mTbmPopupManager.getCurrentPopup());

        mProcessor.onCallStateChanged(ECallType.TYPE_CALL_ASSIST, ECallStatus.STATE_CALL_IDLE);
        Assert.assertEquals(SOS_CALL_IN_PROGRESS, mTbmPopupManager.getCurrentPopup());

        mProcessor.onCallStateChanged(ECallType.TYPE_CALL_IVA, ECallStatus.STATE_CALL_IDLE);
        Assert.assertEquals(SOS_CALL_IN_PROGRESS, mTbmPopupManager.getCurrentPopup());
    }

    @Test
    public void testIvaCall() {
        mProcessor = new CallStatePopupProcessor(mTbmPopupManager, EMarketArea.EMEA);
        mProcessor.onSosFailChanged(EFailStatus.FAIL_STATUS_NOT_PRESENT);
        mProcessor.onProvisioningChanged(true, ECallType.TYPE_CALL_ASSIST);
        mProcessor.onCallStateChanged(ECallType.TYPE_CALL_IVA,
                ECallStatus.STATE_CALL_CALL_ESTABLISHED);
        Assert.assertEquals(ASSIST_CALL_IN_PROGRESS, mTbmPopupManager.getCurrentPopup());
    }

    @Test
    public void testAcnCall() {
        mProcessor = new CallStatePopupProcessor(mTbmPopupManager, EMarketArea.EMEA);
        mProcessor.onSosFailChanged(EFailStatus.FAIL_STATUS_NOT_PRESENT);
        mProcessor.onProvisioningChanged(true, ECallType.TYPE_CALL_ACNCALL);
        mProcessor.onCallStateChanged(ECallType.TYPE_CALL_ACNCALL,
                ECallStatus.STATE_CALL_LOADING);
        Assert.assertEquals(SOS_CALL_IN_PROGRESS, mTbmPopupManager.getCurrentPopup());
    }

    @Test
    public void testDoubleNotification() {
        ITbmPopupManager popupManager = Mockito.mock(TbmPopupManager.class);
        mProcessor = new CallStatePopupProcessor(popupManager, EMarketArea.EMEA);
        mProcessor.onSosFailChanged(EFailStatus.FAIL_STATUS_NOT_PRESENT);
        mProcessor.onProvisioningChanged(true, ECallType.TYPE_CALL_ECALL);
        mProcessor.onCallStateChanged(ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_DIALING);
        mProcessor.onCallStateChanged(ECallType.TYPE_CALL_ECALL,
                ECallStatus.STATE_CALL_CALL_ESTABLISHED);
        Mockito.verify(popupManager, Mockito.times(0)).remove(Mockito.anyInt(), Mockito.eq(false));
        Mockito.verify(popupManager, Mockito.times(1)).show(SOS_CALL_IN_PROGRESS);
    }

    @Test
    public void testFeatureNotActivePopupEmeaCallLoading() {
        mProcessor = new CallStatePopupProcessor(mTbmPopupManager, EMarketArea.EMEA);
        mProcessor.onSosFailChanged(EFailStatus.FAIL_STATUS_NOT_PRESENT);
        mProcessor.onCallStateChanged(ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_LOADING);
        mProcessor.onProvisioningChanged(false, ECallType.TYPE_CALL_ECALL);
        Assert.assertEquals(SOS_CALL_FEATURE_NOT_AVAILABLE, mTbmPopupManager.getCurrentPopup());
    }

    @Test
    public void testFeatureNotActivePopupEmeaCallDialing() {
        mProcessor = new CallStatePopupProcessor(mTbmPopupManager, EMarketArea.EMEA);
        mProcessor.onSosFailChanged(EFailStatus.FAIL_STATUS_NOT_PRESENT);
        mProcessor.onCallStateChanged(ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_DIALING);
        mProcessor.onProvisioningChanged(false, ECallType.TYPE_CALL_ECALL);
        Assert.assertEquals(SOS_CALL_FEATURE_NOT_AVAILABLE, mTbmPopupManager.getCurrentPopup());
    }

    @Test
    public void testFeatureNotActivePopupEmeaCallIncoming() {
        mProcessor = new CallStatePopupProcessor(mTbmPopupManager, EMarketArea.EMEA);
        mProcessor.onSosFailChanged(EFailStatus.FAIL_STATUS_NOT_PRESENT);
        mProcessor.onCallStateChanged(ECallType.TYPE_CALL_ECALL,
                ECallStatus.STATE_CALL_INCOMING_CALL);
        mProcessor.onProvisioningChanged(false, ECallType.TYPE_CALL_ECALL);
        Assert.assertEquals(SOS_CALL_FEATURE_NOT_AVAILABLE, mTbmPopupManager.getCurrentPopup());
    }

    @Test
    public void testFeatureNotActivePopupEmeaCallUpgrade() {
        mProcessor = new CallStatePopupProcessor(mTbmPopupManager, EMarketArea.EMEA);
        mProcessor.onSosFailChanged(EFailStatus.FAIL_STATUS_NOT_PRESENT);
        mProcessor.onCallStateChanged(ECallType.TYPE_CALL_ECALL,
                ECallStatus.STATE_CALL_CALL_UPGRADE);
        mProcessor.onProvisioningChanged(false, ECallType.TYPE_CALL_ECALL);
        Assert.assertEquals(SOS_CALL_FEATURE_NOT_AVAILABLE, mTbmPopupManager.getCurrentPopup());
    }

    @Test
    public void testFeatureNotActivePopupNafta() {
        mProcessor = new CallStatePopupProcessor(mTbmPopupManager, EMarketArea.NAFTA);
        mProcessor.onSosFailChanged(EFailStatus.FAIL_STATUS_NOT_PRESENT);
        mProcessor.onCallStateChanged(ECallType.TYPE_CALL_ECALL,
                ECallStatus.STATE_CALL_CALL_NOT_AVAILABLE);
        mProcessor.onProvisioningChanged(false, ECallType.TYPE_CALL_ECALL);
        Assert.assertEquals(SOS_CALL_FEATURE_NOT_AVAILABLE, mTbmPopupManager.getCurrentPopup());
    }

    @Test
    public void testNationalEmergencyCallPopupNafta() {
        mProcessor = new CallStatePopupProcessor(mTbmPopupManager, EMarketArea.NAFTA);
        mProcessor.onSosFailChanged(EFailStatus.FAIL_STATUS_NOT_PRESENT);
        mProcessor.onProvisioningChanged(false, ECallType.TYPE_CALL_ECALL);
        mProcessor.onCallStateChanged(ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_LOADING);
        Assert.assertNull(mTbmPopupManager.getCurrentPopup());
    }

    @Test
    public void testNationalEmergencyCallPopupApac() {
        mProcessor = new CallStatePopupProcessor(mTbmPopupManager, EMarketArea.APAC);
        mProcessor.onSosFailChanged(EFailStatus.FAIL_STATUS_NOT_PRESENT);
        mProcessor.onProvisioningChanged(false, ECallType.TYPE_CALL_ECALL);
        mProcessor.onCallStateChanged(ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_LOADING);
        Assert.assertNull(mTbmPopupManager.getCurrentPopup());
    }

    @Test
    public void testNationalEmergencyCallPopupEmea() {
        mProcessor = new CallStatePopupProcessor(mTbmPopupManager, EMarketArea.EMEA);
        mProcessor.onSosFailChanged(EFailStatus.FAIL_STATUS_NOT_PRESENT);
        mProcessor.onProvisioningChanged(false, ECallType.TYPE_CALL_ECALL);
        mProcessor.onCallStateChanged(ECallType.TYPE_CALL_ECALL,
                ECallStatus.STATE_CALL_CALL_ESTABLISHED);
        Assert.assertNull(mTbmPopupManager.getCurrentPopup());
    }

    @Test
    public void testNationalEmergencyCallPopupLatam() {
        mProcessor = new CallStatePopupProcessor(mTbmPopupManager, EMarketArea.LATAM);
        mProcessor.onSosFailChanged(EFailStatus.FAIL_STATUS_NOT_PRESENT);
        mProcessor.onProvisioningChanged(false, ECallType.TYPE_CALL_ECALL);
        mProcessor.onCallStateChanged(ECallType.TYPE_CALL_ECALL,
                ECallStatus.STATE_CALL_CALL_ESTABLISHED);
        Assert.assertNull(mTbmPopupManager.getCurrentPopup());
    }

    private static class TbmPopupManagerMock implements ITbmPopupManager {

        private InternalPopupNames mPopupName;

        @Override
        public void schedule(InternalPopupNames popupNames) {
        }

        @Override
        public int show(InternalPopupNames popupName) {
            mPopupName = popupName;
            return 0;
        }

        @Override
        public void remove(int sequenceId, boolean errorPopup) {
            mPopupName = null;
        }

        @Override
        public void clear() {
        }

        @Override
        public void cancelQueuedPopup(InternalPopupNames popupNames) {
        }

        InternalPopupNames getCurrentPopup() {
            return mPopupName;
        }
    }
}
