/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.hwkeyeventhandler;

import static org.mockito.ArgumentMatchers.any;

import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.tbm.ECallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ECallType;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EVehicleModel;
import com.mitsubishielectric.ahu.appservice.tbm.fssadapter.FssAdapter;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.callstate.ICallStateProcessorListener;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.KeyPriorityPair;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnit;
import org.mockito.junit.MockitoRule;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

@RunWith(Parameterized.class)
public class ExtInputKeyInterceptorBuilderTest {

    // Needed for mocks to initialize in parameterized test
    @Rule public MockitoRule mRule = MockitoJUnit.rule();

    private final List<KeyPriorityPair> mKeyPriorityPairs = new ArrayList<>();
    private final EVehicleModel mVehicleModel;
    private final boolean mIsHybrid;

    @Mock private FssAdapter mFssAdapter;
    @Mock private ExternalInputKeyManager mManager;

    @Parameterized.Parameters
    public static Collection<Object[]> vehicleModels() {
        return Arrays.asList(
                initModel(EVehicleModel.R1L_WL),
                initModel(EVehicleModel.R1L_DUV),
                initModel(EVehicleModel.R1L_500BEV),
                initModel(EVehicleModel.R1L_FASTBACK),
                initModel(EVehicleModel.R1L_RENEGADE),
                initModel(EVehicleModel.R1L_DT23),
                initModel(EVehicleModel.R1L_DT23, true),
                initModel(EVehicleModel.R1L_HDCC23),
                initModel(EVehicleModel.R1L_HDCC23, true),
                initModel(EVehicleModel.R1L_DT25)
        );
    }

    public ExtInputKeyInterceptorBuilderTest(EVehicleModel model, boolean isHybrid) {
        mVehicleModel = model;
        mIsHybrid = isHybrid;
    }

    @Before
    public void setUp() {
        Mockito.when(mFssAdapter.isHybridButtonAvailable()).thenReturn(mIsHybrid);

        Mockito.doAnswer(invocation -> {
            mKeyPriorityPairs.add(invocation.getArgument(0));
            return null;
        }).when(mManager).subscribeKeyPress(any(), any());
    }

    @Test
    public void verifyExtInputKeySubscription() {
        mKeyPriorityPairs.clear();
        int expectedAmountOfKeysToHandle;
        switch (mVehicleModel) {
            case R1L_WL:
            case R1L_DUV:
            case R1L_DT25:
                expectedAmountOfKeysToHandle = 9;
                break;
            case R1L_HDCC23:
                expectedAmountOfKeysToHandle = 6;
                break;
            case R1L_DT23:
                expectedAmountOfKeysToHandle = mIsHybrid ? 6 : 7;
                break;
            default:
                expectedAmountOfKeysToHandle = 7;
                break;
        }

        ExtInputKeyInterceptorBuilder builder =
                new ExtInputKeyInterceptorBuilder(mManager, mFssAdapter, mVehicleModel);
        Assert.assertNotNull(builder);

        ICallStateProcessorListener listener = builder.getCallStateProcessorListener();
        listener.onCallStateChanged(ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_LOADING);
        listener.onCallStateChanged(ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_DIALING);

        Assert.assertEquals(expectedAmountOfKeysToHandle, mKeyPriorityPairs.size());
        Mockito.verify(mManager, Mockito.times(expectedAmountOfKeysToHandle))
                .subscribeKeyPress(any(KeyPriorityPair.class), any());
        if (mIsHybrid) {
            Assert.assertFalse(mKeyPriorityPairs
                    .stream()
                    .anyMatch(k -> k.getKeyCode() == EKey.VOICE_RECOGNITION));
        } else {
            if (mVehicleModel == EVehicleModel.R1L_DT23) {
                Assert.assertTrue(mKeyPriorityPairs
                        .stream()
                        .anyMatch(k -> k.getKeyCode() == EKey.VOICE_RECOGNITION));
            }
            if (mVehicleModel == EVehicleModel.R1L_HDCC23) {
                Assert.assertTrue(mKeyPriorityPairs
                        .stream()
                        .anyMatch(k -> k.getKeyCode() == EKey.VOICE_RECOGNITION));
                Assert.assertTrue(mKeyPriorityPairs
                        .stream()
                        .anyMatch(k -> k.getKeyCode() == EKey.PHONE));
                Assert.assertTrue(mKeyPriorityPairs
                        .stream()
                        .noneMatch(k -> k.getKeyCode() == EKey.PHONE_ANSWER));
                Assert.assertTrue(mKeyPriorityPairs
                        .stream()
                        .noneMatch(k -> k.getKeyCode() == EKey.PHONE_HANGUP));
            }
        }

        builder.onFwServiceRestarted(Const.CMS_SERVICE, Mockito.mock(IBinder.class));
        Mockito.verifyNoMoreInteractions(mManager);

        builder.onFwServiceRestarted(Const.EXTERNAL_INPUT_KEY_SERVICE, Mockito.mock(IBinder.class));
        Mockito.verify(mManager, Mockito.times(expectedAmountOfKeysToHandle * 2))
                .subscribeKeyPress(any(KeyPriorityPair.class), any());

        listener.onCallStateChanged(ECallType.TYPE_CALL_NO_CALL, ECallStatus.STATE_CALL_IDLE);
        Mockito.verify(mManager, Mockito.times(expectedAmountOfKeysToHandle))
                .unsubscribeKeyPress(Mockito.anyInt(), any());
    }

    private static Object[] initModel(EVehicleModel model, boolean isHybrid) {
        return new Object[]{ model, isHybrid };
    }

    private static Object[] initModel(EVehicleModel model) {
        return initModel(model, false);
    }
}
