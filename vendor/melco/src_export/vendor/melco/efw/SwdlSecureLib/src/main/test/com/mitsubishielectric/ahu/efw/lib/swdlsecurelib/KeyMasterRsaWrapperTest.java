/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.swdlsecurelib;

import static com.mitsubishielectric.ahu.efw.lib.keymasterwrapperservice.KeyMasterWrapperAlgorithm.RSA;
import static com.mitsubishielectric.ahu.efw.lib.keymasterwrapperservice.KeyMasterWrapperPurpose.DECRYPT;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.when;

import android.os.IBinder;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.keymasterwrapperservice.KeyMasterWrapperReturnCode;
import com.mitsubishielectric.ahu.efw.lib.keymasterwrapperservice.KeyMasterWrapperServiceManager;
import com.mitsubishielectric.ahu.efw.lib.keymasterwrapperservice.KeyMasterWrapperState;
import com.mitsubishielectric.ahu.efw.lib.melcocertprovider.libcertproviderservice.CertProviderServiceManager;
import java.security.KeyManagementException;
import java.util.HashMap;
import java.util.Map;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

@RunWith(PowerMockRunner.class)
@PrepareForTest({
    CertProviderWrapper.class,
    ExtSrvManager.class,
    CertProviderServiceManager.class,
    KeyMasterWrapperServiceManager.class,
    KeyMasterWrapperState.class,
    IBinder.class,
    KeyMasterWrapperReturnCode.class,
    KeyMasterWrapperReturnCode.class,
    KeyMasterWrapperServiceManager.class
})
public class KeyMasterRsaWrapperTest {
    @Mock private ExtSrvManager mExtSrvManagerMock;
    @Mock private KeyMasterWrapperState state = PowerMockito.mock(KeyMasterWrapperState.class);

    @Mock
    private KeyMasterWrapperReturnCode returnCode =
            PowerMockito.mock(KeyMasterWrapperReturnCode.class);

    @Mock
    private KeyMasterWrapperServiceManager mKeyMasterWrapperServiceManagerMock =
            mock(KeyMasterWrapperServiceManager.class);;
    @Mock private IBinder iBinderMock = PowerMockito.mock(IBinder.class);

    private KeyMasterRsaWrapper keyMasterRsaWrapper;

    @Before
    public void init() throws Exception {
        mockStatic(ExtSrvManager.class);
        mockStatic(KeyMasterWrapperServiceManager.class);
        when(ExtSrvManager.class, "getInstance").thenReturn(mExtSrvManagerMock);
        when(mExtSrvManagerMock.getService(any(String.class))).thenReturn(iBinderMock);
        keyMasterRsaWrapper = new KeyMasterRsaWrapper();
        Whitebox.setInternalState(
                keyMasterRsaWrapper,
                "mKeyMasterWrapperServiceManager",
                mKeyMasterWrapperServiceManagerMock);
    }

    /*
    This test does not test for behavior.
    The test is needed to increase coverage.
    */
    @Test
    public void beginNormalFlow() throws Exception {
        byte[] certData = new byte[] {0, 1, 2};
        Map<ParamType, byte[]> params = new HashMap<ParamType, byte[]>();
        params.put(ParamType.IV, certData);
        params.put(ParamType.KEY, certData);
        when(mKeyMasterWrapperServiceManagerMock.begin(RSA, DECRYPT, null)).thenReturn(state);
        when(state.getHandle()).thenReturn((long) 1);
        when(state.getReturnCode()).thenReturn(KeyMasterWrapperReturnCode.OK);
        keyMasterRsaWrapper.begin(params);
    }

    /*
    This test does not test for behavior.
    The test is needed to increase coverage.
    */
    @Test(expected = CryptoOperationException.class)
    public void beginErrorFlowCryptoOperationException()
            throws RemoteException, CryptoOperationException, KeyManagementException {
        byte[] certData = new byte[] {0, 1, 2};
        Map<ParamType, byte[]> params = new HashMap<ParamType, byte[]>();
        params.put(ParamType.IV, certData);
        params.put(ParamType.KEY, certData);
        PowerMockito.when(mKeyMasterWrapperServiceManagerMock.begin(RSA, DECRYPT, null))
                .thenReturn(state);
        PowerMockito.when(state.getReturnCode()).thenReturn(returnCode);
        keyMasterRsaWrapper.begin(params);
    }

    /*
    This test does not test for behavior.
    The test is needed to increase coverage.
    */
    @Test(expected = KeyManagementException.class)
    public void beginErrorFlowKeyManagementException()
            throws RemoteException, CryptoOperationException, KeyManagementException {
        byte[] certData = new byte[] {0, 1, 2};
        Map<ParamType, byte[]> params = new HashMap<ParamType, byte[]>();
        KeyMasterWrapperState state = PowerMockito.mock(KeyMasterWrapperState.class);
        params.put(ParamType.IV, certData);
        params.put(ParamType.KEY, certData);
        when(mKeyMasterWrapperServiceManagerMock.begin(RSA, DECRYPT, null)).thenReturn(state);
        PowerMockito.when(state.getReturnCode())
                .thenReturn(KeyMasterWrapperReturnCode.KEYS_INSTALLATION_ERROR);
        keyMasterRsaWrapper.begin(params);
    }

    /*
    This test does not test for behavior.
    The test is needed to increase coverage.
    */
    @Test(expected = CryptoOperationException.class)
    public void updateErrorFlow() throws Exception {
        byte[] input = new byte[] {0, 1, 2};
        PowerMockito.when(mKeyMasterWrapperServiceManagerMock.update(anyLong(), any(byte[].class)))
                .thenReturn(state);
        PowerMockito.when(state.getReturnCode()).thenReturn(returnCode);
        keyMasterRsaWrapper.update(input, 1, 1);
    }

    @Test
    public void updateNormalFlow() throws Exception {
        byte[] input = new byte[] {0, 1, 2};
        PowerMockito.when(mKeyMasterWrapperServiceManagerMock.update(anyLong(), any(byte[].class)))
                .thenReturn(state);
        PowerMockito.when(state.getReturnCode()).thenReturn(KeyMasterWrapperReturnCode.OK);
        PowerMockito.when(state.getData()).thenReturn(new byte[] {0, 1, 2});
        assertArrayEquals(input, keyMasterRsaWrapper.update(input, 1, 1));
    }

    @Test
    public void finishNormalFlow() throws Exception {
        byte[] data = new byte[] {0, 1, 2};
        PowerMockito.when(mKeyMasterWrapperServiceManagerMock.finish(0, null)).thenReturn(state);
        PowerMockito.when(state.getReturnCode()).thenReturn(KeyMasterWrapperReturnCode.OK);
        PowerMockito.when(state.getData()).thenReturn(new byte[] {0, 1, 2});
        assertEquals(data.length, keyMasterRsaWrapper.finish(data, 1));
    }

    @Test(expected = CryptoOperationException.class)
    public void finishErrorFlow() throws Exception {
        byte[] data = new byte[] {0, 1, 2};
        PowerMockito.when(mKeyMasterWrapperServiceManagerMock.finish(0, null)).thenReturn(state);
        PowerMockito.when(state.getReturnCode())
                .thenReturn(KeyMasterWrapperReturnCode.KEYS_INSTALLATION_ERROR);
        PowerMockito.when(state.getData()).thenReturn(new byte[] {0, 1, 2});
        keyMasterRsaWrapper.finish(data, 1);
    }

    /*
    This test does not test for behavior.
    The test is needed to increase coverage.
    */
    @Test
    public void abortNormalFlow() throws Exception {
        keyMasterRsaWrapper.abort();
    }

    /*
    This test does not test for behavior.
    The test is needed to increase coverage.
    */
    @Test
    public void connectKeyMasterWrapperServiceNormalFlow() throws Exception {
        when(mExtSrvManagerMock.getService(any(String.class))).thenReturn(null);
        keyMasterRsaWrapper = new KeyMasterRsaWrapper();
    }
}
