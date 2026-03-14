/* COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.keyinstall;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.powermock.api.mockito.PowerMockito.doReturn;
import static org.powermock.api.mockito.PowerMockito.spy;

import com.mitsubishielectric.ahu.efw.keyinstall.NativeMelcoKeymaster.Algorithm;
import com.mitsubishielectric.ahu.efw.keyinstall.NativeMelcoKeymaster.Purpose;
import com.mitsubishielectric.ahu.efw.keyinstall.NativeMelcoKeymaster.State;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({State.class})
@SuppressStaticInitializationFor("com.mitsubishielectric.ahu.efw.keyinstall.NativeMelcoKeymaster")
public class NativeMelcoKeymasterTest {
    private final long HANDLE = 3;
    private final long UPDATED_HANDLE = 4;
    private final byte[] UPDATED_DATA = "hello".getBytes();
    @Mock private State mStateMock;

    @Before
    public void setUp() {
        spy(NativeMelcoKeymaster.class);

        mStateMock.handle = UPDATED_HANDLE;
        mStateMock.data = UPDATED_DATA;
        mStateMock.result = NativeMelcoKeymaster.ReturnCode.OK;
    }

    @Test
    public void begin() throws Exception {
        doReturn(mStateMock)
                .when(
                        NativeMelcoKeymaster.class,
                        "n_begin",
                        any(Algorithm.class),
                        any(byte[].class),
                        any(Purpose.class),
                        any(byte[].class));

        State state =
                NativeMelcoKeymaster.begin(
                        Algorithm.AES, "kblob".getBytes(), Purpose.SIGN, "nonce".getBytes());
        verifyState(state);
    }

    @Test
    public void update() throws Exception {
        doReturn(mStateMock)
                .when(NativeMelcoKeymaster.class, "n_update", anyLong(), any(byte[].class));

        NativeMelcoKeymaster.State state = NativeMelcoKeymaster.update(HANDLE, "data".getBytes());
        verifyState(state);
    }

    @Test
    public void finish() throws Exception {
        doReturn(mStateMock)
                .when(NativeMelcoKeymaster.class, "n_finish", anyLong(), any(byte[].class));

        NativeMelcoKeymaster.State state = NativeMelcoKeymaster.finish(HANDLE, "sign".getBytes());
        verifyState(state);
    }

    @Test
    public void abort() throws Exception {
        doReturn(mStateMock).when(NativeMelcoKeymaster.class, "n_abort", anyLong());

        NativeMelcoKeymaster.State state = NativeMelcoKeymaster.abort(HANDLE);
        verifyState(state);
    }

    private void verifyState(NativeMelcoKeymaster.State state) {
        assertEquals(UPDATED_HANDLE, state.handle);
        assertArrayEquals(UPDATED_DATA, state.data);
        assertEquals(NativeMelcoKeymaster.ReturnCode.OK, state.result);
    }
}
