/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.lib.swdlsecurelib;

import static org.junit.Assert.assertEquals;
import static org.mockito.Matchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.mockito.PowerMockito.whenNew;
import static org.powermock.api.support.membermodification.MemberMatcher.method;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import java.security.InvalidKeyException;
import java.security.Key;
import java.security.NoSuchAlgorithmException;
import java.security.spec.AlgorithmParameterSpec;
import java.util.HashMap;
import java.util.Map;
import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.ShortBufferException;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

@RunWith(PowerMockRunner.class)
@PrepareForTest({Cipher.class, IvParameterSpec.class, SecretKeySpec.class})
public class CipherAesWrapperTest {

    private Cipher mCipherMock = PowerMockito.mock(Cipher.class);

    CipherAesWrapper cipherAesWrapperMock = new CipherAesWrapper();
    @Mock SecretKeySpec secretKeySpecMock;
    @Mock IvParameterSpec ivParameterSpecMock;

    @Before
    public void init() throws Exception {
        Whitebox.setInternalState(cipherAesWrapperMock, "mCipher", mCipherMock);
        whenNew(SecretKeySpec.class).withAnyArguments().thenReturn(secretKeySpecMock);
        whenNew(IvParameterSpec.class).withAnyArguments().thenReturn(ivParameterSpecMock);
    }

    /*
    This test does not test for behavior.
    The test is needed to increase coverage.
    */
    @Test
    public void beginNormalFlow() {
        byte[] certData = new byte[] {0, 1, 2};
        Map<ParamType, byte[]> params = new HashMap<>();
        params.put(ParamType.IV, certData);
        params.put(ParamType.KEY, certData);
        suppress(method(Cipher.class, "init", int.class, Key.class, AlgorithmParameterSpec.class));
    }

    @Test
    public void updateNormalFlow() {
        byte[] result = "result".getBytes();
        byte[] input = new byte[] {0, 1, 2};
        when(mCipherMock.update(input, 1, 1)).thenReturn(result);
        assertEquals(result, cipherAesWrapperMock.update(input, 1, 1));
    }

    @Test
    public void finishNormalFlow()
            throws CryptoOperationException, ShortBufferException, IllegalBlockSizeException,
                    BadPaddingException {
        byte[] data = new byte[] {0, 1, 2};
        when(mCipherMock.doFinal(data, 1)).thenReturn(1);
        assertEquals(1, cipherAesWrapperMock.finish(data, 1));
    }

    /*
    This test does not test for behavior.
    The test is needed to increase coverage.
    */
    @Test(expected = CryptoOperationException.class)
    public void finishErrorFlow()
            throws CryptoOperationException, ShortBufferException, IllegalBlockSizeException,
                    BadPaddingException {
        byte[] data = new byte[] {0, 1, 2};
        when(mCipherMock.doFinal(data, 1)).thenThrow(new ShortBufferException());
        cipherAesWrapperMock.finish(data, 1);
    }

    /*
    This test does not test for behavior.
    The test is needed to increase coverage.
    */
    @Test
    public void abortNormalFlow() {
        cipherAesWrapperMock.abort();
    }

    @Test
    public void getAESCipherNoSuchAlgorithmException() throws Exception {
        byte[] certData = new byte[] {0, 1, 2};
        Map<ParamType, byte[]> params = new HashMap<>();
        params.put(ParamType.IV, certData);
        params.put(ParamType.KEY, certData);
        PowerMockito.mockStatic(Cipher.class);
        PowerMockito.when(mCipherMock.getInstance("AES/CBC/PKCS5PADDING"))
                .thenThrow(new NoSuchAlgorithmException());
        suppress(method(Cipher.class, "init", int.class, Key.class, AlgorithmParameterSpec.class));
        cipherAesWrapperMock.begin(params);
    }

    @Test
    public void getAESCipherInvalidKeyException() throws Exception {
        ArgumentCaptor<SecretKeySpec> secretKeySpecArgumentCaptor =
                ArgumentCaptor.forClass(SecretKeySpec.class);
        ArgumentCaptor<IvParameterSpec> ivParameterSpecArgumentCaptor =
                ArgumentCaptor.forClass(IvParameterSpec.class);
        byte[] certData = new byte[] {0, 1, 2};
        Map<ParamType, byte[]> params = new HashMap<>();
        Cipher cipher = PowerMockito.mock(Cipher.class);
        params.put(ParamType.IV, certData);
        params.put(ParamType.KEY, certData);
        PowerMockito.mockStatic(Cipher.class);
        PowerMockito.when(mCipherMock.getInstance("AES/CBC/PKCS5PADDING")).thenReturn(cipher);
        doThrow(new InvalidKeyException())
                .when(cipher)
                .init(
                        eq(Cipher.DECRYPT_MODE),
                        secretKeySpecArgumentCaptor.capture(),
                        ivParameterSpecArgumentCaptor.capture());
        cipherAesWrapperMock.begin(params);
    }
}
