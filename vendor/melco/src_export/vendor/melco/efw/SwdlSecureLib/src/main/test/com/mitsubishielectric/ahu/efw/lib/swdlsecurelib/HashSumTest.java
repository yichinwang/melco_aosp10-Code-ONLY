/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.swdlsecurelib;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.when;

import java.nio.charset.StandardCharsets;
import java.security.DigestException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.Map;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({HashSum.class, MessageDigest.class})
public class HashSumTest {

    @Mock MessageDigest mMessageDigest;

    @Before
    public void init() {
        PowerMockito.mockStatic(MessageDigest.class);
    }

    @Test
    public void beginNF() throws CryptoOperationException, NoSuchAlgorithmException {
        HashSum hashSum = new HashSum();
        Map<ParamType, byte[]> params = new HashMap<>();
        params.put(ParamType.ALGORITHM, "MD5".getBytes());
        when(MessageDigest.getInstance("MD5")).thenReturn(mMessageDigest);
        hashSum.begin(params);
    }

    @Test(expected = CryptoOperationException.class)
    public void beginEF() throws CryptoOperationException, NoSuchAlgorithmException {
        HashSum hashSum = new HashSum();
        Map<ParamType, byte[]> params = new HashMap<>();
        params.put(ParamType.ALGORITHM, "MD5".getBytes());
        when(MessageDigest.getInstance("MD5")).thenThrow(NoSuchAlgorithmException.class);
        hashSum.begin(params);
    }

    @Test
    public void update() throws CryptoOperationException, NoSuchAlgorithmException {
        HashSum hashSum = new HashSum();
        Map<ParamType, byte[]> params = new HashMap<>();
        params.put(ParamType.ALGORITHM, "MD5".getBytes());
        when(MessageDigest.getInstance("MD5")).thenReturn(mMessageDigest);
        hashSum.begin(params);
        assertEquals(hashSum.update("test".getBytes(StandardCharsets.UTF_8), 0, 4).length, 0);
    }

    @Test
    public void finish()
            throws NoSuchAlgorithmException, CryptoOperationException, DigestException {
        HashSum hashSum = new HashSum();
        Map<ParamType, byte[]> params = new HashMap<>();
        params.put(ParamType.ALGORITHM, "MD5".getBytes());
        when(MessageDigest.getInstance("MD5")).thenReturn(mMessageDigest);
        hashSum.begin(params);
        assertEquals(hashSum.update("test".getBytes(StandardCharsets.UTF_8), 0, 4).length, 0);
        byte[] result = new byte[16];
        when(mMessageDigest.digest(result, 0, result.length)).thenReturn(4);
        assertEquals(4, hashSum.finish(result, 0));
    }

    @Test(expected = CryptoOperationException.class)
    public void finishEF()
            throws NoSuchAlgorithmException, CryptoOperationException, DigestException {
        HashSum hashSum = new HashSum();
        Map<ParamType, byte[]> params = new HashMap<>();
        params.put(ParamType.ALGORITHM, "MD5".getBytes());
        when(MessageDigest.getInstance("MD5")).thenReturn(mMessageDigest);
        hashSum.begin(params);
        assertEquals(hashSum.update("test".getBytes(StandardCharsets.UTF_8), 0, 4).length, 0);
        byte[] result = new byte[16];
        when(mMessageDigest.digest(result, 0, result.length)).thenThrow(DigestException.class);
        hashSum.finish(result, 0);
    }

    @Test
    public void abort() {
        HashSum hashSum = new HashSum();
        hashSum.abort();
    }
}
