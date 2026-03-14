/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.externalinputkeyservice.keyconverter;

import static org.junit.Assert.*;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.when;

import java.util.Map;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

@RunWith(PowerMockRunner.class)
public final class SecondPartyAppKeyConverterTest {
    @Mock private Map<Integer, Integer> mSecondPartyAppKeyMapMock;

    private SecondPartyAppKeyConverter mKeyConverter;

    private static final int TEST_KEYCODE = -1;

    @Before
    public void setUp() {
        mKeyConverter = new SecondPartyAppKeyConverter();

        Whitebox.setInternalState(
                mKeyConverter, "mSecondPartyAppKeyMap", mSecondPartyAppKeyMapMock);
    }

    @Test
    public void createDefaultInstance() {
        new SecondPartyAppKeyConverter();
    }

    @Test
    public void toAndroidKeyCodeWithNotExistKey() {
        when(mSecondPartyAppKeyMapMock.containsKey(TEST_KEYCODE)).thenReturn(false);
        when(mSecondPartyAppKeyMapMock.get(TEST_KEYCODE)).thenReturn(TEST_KEYCODE);

        final Integer keyCode = mKeyConverter.toAndroidKeyCode(TEST_KEYCODE);

        assertNull(keyCode);

        verify(mSecondPartyAppKeyMapMock).containsKey(TEST_KEYCODE);
    }

    @Test
    public void toAndroidKeyCodeWithExistKey() {
        when(mSecondPartyAppKeyMapMock.containsKey(TEST_KEYCODE)).thenReturn(true);
        when(mSecondPartyAppKeyMapMock.get(TEST_KEYCODE)).thenReturn(TEST_KEYCODE);

        final Integer keyCode = mKeyConverter.toAndroidKeyCode(TEST_KEYCODE);

        assertNotNull(keyCode);

        verify(mSecondPartyAppKeyMapMock).containsKey(TEST_KEYCODE);
    }
}
