package com.mitsubishielectric.ahu.app.personalaccount.presentation.view.animation;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Point;
import android.view.View;
import android.widget.LinearLayout;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.junit.Assert.*;

@RunWith(PowerMockRunner.class)
public class ProfileDragShadowBuilderTest {

    @Mock
    ProfileDragShadowBuilder shadowBuilder;

    @Mock
    View view;

    @Mock
    Point point;

    @Mock
    Canvas canvas;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        view = Mockito.mock(View.class);
        canvas = Mockito.mock(Canvas.class);
        point = Mockito.mock(Point.class);
        shadowBuilder = Mockito.spy(new ProfileDragShadowBuilder(view));

    }

    @After
    public void tearDown() throws Exception {
        shadowBuilder = null;
    }

    @Test
    public void onProvideShadowMetrics() {
        Mockito.when(shadowBuilder.getView()).thenReturn(view);
        Mockito.when(shadowBuilder.getView().getWidth()).thenReturn(100);
        Mockito.when(shadowBuilder.getView().getHeight()).thenReturn(100);
        shadowBuilder.onProvideShadowMetrics(point, point);
    }

    @Test
    public void onDrawShadow() {
        Mockito.when(shadowBuilder.getView()).thenReturn(view);
        Mockito.when(shadowBuilder.getView().getWidth()).thenReturn(100);
        Mockito.when(shadowBuilder.getView().getHeight()).thenReturn(100);
        shadowBuilder.onDrawShadow(canvas);
    }
}