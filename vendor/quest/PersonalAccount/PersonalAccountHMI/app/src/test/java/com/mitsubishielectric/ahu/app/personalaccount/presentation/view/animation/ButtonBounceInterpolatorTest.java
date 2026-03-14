package com.mitsubishielectric.ahu.app.personalaccount.presentation.view.animation;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import static org.junit.Assert.*;

public class ButtonBounceInterpolatorTest {

    @Mock
    ButtonBounceInterpolator interpolator;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        interpolator = Mockito.spy(new ButtonBounceInterpolator(1, 1));
    }

    @After
    public void tearDown() throws Exception {
        interpolator = null;
    }

    @Test
    public void getInterpolation() {
        assertNotEquals(0, interpolator.getInterpolation(2));
    }
}