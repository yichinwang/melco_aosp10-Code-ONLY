/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.cpucomsamplehmi.presentation.firsthmi;

import android.app.Activity;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib.LogdogSerialExt;
import com.mitsubishielectric.ahu.hmi.cpucomsamplehmi.R;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import static com.google.common.truth.Truth.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.doReturn;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({
        "com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib.LogdogSerialExt"
})
public class FirstHmiFragmentTest {

    @Mock
    private Activity mockActivity;

    @Mock
    private Bundle mockBundle;

    @Mock
    private Button mockButton1;

    @Mock
    private Button mockButton2;

    @Mock
    private LayoutInflater mockLayoutInflater;

    @Mock
    private FirstHmiContract.Presenter mockPresenter;

    @Mock
    private TextView mockTextView;

    @Mock
    private View mockView;

    @Mock
    private ViewGroup mockViewGroup;

    private FirstHmiFragment testClass;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        PowerMockito.mockStatic(LogdogSerialExt.class);

        testClass = PowerMockito.spy(new FirstHmiFragment());
    }

    @Test
    public void onCreateView() {
        doReturn(mockView).when(mockLayoutInflater).inflate(R.layout.fragment_first, mockViewGroup, false);
        doReturn(mockButton1).when(mockView).findViewById(R.id.button1);
        doReturn(mockButton2).when(mockView).findViewById(R.id.button2);
        ArgumentCaptor<View.OnClickListener> onClickListenerCaptor1 = ArgumentCaptor.forClass(View.OnClickListener.class);
        ArgumentCaptor<View.OnClickListener> onClickListenerCaptor2 = ArgumentCaptor.forClass(View.OnClickListener.class);
        Whitebox.setInternalState(testClass, "mPresenter", mockPresenter);

        // call tested API
        View actual = testClass.onCreateView(mockLayoutInflater, mockViewGroup, mockBundle);

        // verify test result
        verify(mockButton1).setOnClickListener(onClickListenerCaptor1.capture());
        verify(mockButton2).setOnClickListener(onClickListenerCaptor2.capture());
        assertThat(actual).isEqualTo(mockView);

        // obtain internal class
        View.OnClickListener captured1 = onClickListenerCaptor1.getValue();

        // call internal tested API
        captured1.onClick(mockView);

        // verify test result
        verify(mockPresenter).button1Task();

        // obtain internal class
        View.OnClickListener captured2 = onClickListenerCaptor2.getValue();

        // call internal tested API
        captured2.onClick(mockView);

        // verify test result
        verify(mockPresenter).button2Task();
    }

    @Test
    public void setPresenter() {
        // call tested API
        testClass.setPresenter(mockPresenter);

        // verify test result
        FirstHmiContract.Presenter mPresenter = Whitebox.getInternalState(testClass, "mPresenter");
        assertThat(mPresenter).isEqualTo(mockPresenter);
    }

    @Test
    public void isActive() {
        doReturn(true).when(testClass).isAdded();

        // call tested API
        boolean actual = testClass.isActive();

        // verify test result
        verify(testClass).isAdded();
        assertThat(actual).isTrue();
    }

    @Test
    public void showTextView1() {
        Whitebox.setInternalState(testClass, "mTextView1", mockTextView);
        doReturn(mockActivity).when(testClass).getActivity();
        ArgumentCaptor<Runnable> runnableCaptor = ArgumentCaptor.forClass(Runnable.class);

        // call tested API
        testClass.showTextView1("Test");

        // verify test result
        verify(mockActivity).runOnUiThread(runnableCaptor.capture());

        // obtain internal class
        Runnable captured = runnableCaptor.getValue();

        // call internal tested API
        captured.run();

        // verify test result
        verify(mockTextView).setText(anyString());
    }
}