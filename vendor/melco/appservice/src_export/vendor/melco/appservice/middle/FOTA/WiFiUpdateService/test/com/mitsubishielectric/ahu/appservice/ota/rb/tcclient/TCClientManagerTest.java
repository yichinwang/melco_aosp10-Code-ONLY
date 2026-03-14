/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.tcclient;

import org.junit.Before;
import org.junit.Test;
import org.mockito.MockitoAnnotations;

import java.util.Base64;

public class TCClientManagerTest {

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void parseResponse() {
        // Simple example of message which might be received  from TCU app side.
        final byte[] data = Base64.getDecoder().decode("CPDl5I66LxhCKoEBghl+Cj4aPGJjZTg0YmY2N2M0NzIzMWVlYjJmYWYxZTcyMDljMDVlMDJkODAwMDAwMGZmZmYwNjYzNjE2YzZjNzU3MBI8YmNlODRiZjY3YzQ3MjMxZWViMmZhZjFlNzIwOWMwNWUwMmQ4MDAwMDAwZmZmZjA2NjM2MTZjNmM3NTcw");

        //TCClientManager.parseResponse(data);
    }
}