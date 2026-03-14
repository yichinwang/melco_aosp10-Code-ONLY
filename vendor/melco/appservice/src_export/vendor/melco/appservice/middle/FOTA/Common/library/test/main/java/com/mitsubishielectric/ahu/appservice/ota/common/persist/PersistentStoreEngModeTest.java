/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.persist;

import android.content.Context;
import android.content.SearchRecentSuggestionsProvider;
import android.content.SharedPreferences;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import static org.junit.Assert.assertNotNull;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class PersistentStoreEngModeTest {
    @Mock private Context mockContext;
    @Mock private SharedPreferences mockPrefs;

    @Test
    public void constructor() {
        final int MODE = 0;
        final String PREFERENCES_NAME = "com.mitsubishielectric.ahu.appservice.ota.rb.ENG_MODE_UPDATE_PREFS";
        when(mockContext.getSharedPreferences(anyString(), anyInt())).thenReturn(mockPrefs);
        PersistentStoreEngMode persistentStore = new PersistentStoreEngMode(mockContext);
        verify(mockContext).getSharedPreferences(PREFERENCES_NAME, MODE);
        assertNotNull(persistentStore);
    }
}
