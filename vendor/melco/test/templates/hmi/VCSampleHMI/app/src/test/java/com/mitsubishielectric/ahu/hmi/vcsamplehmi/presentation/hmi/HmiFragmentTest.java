/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.vcsamplehmi.presentation.hmi;

import android.os.Bundle;
import android.text.Editable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib.LogdogSerialExt;
import com.mitsubishielectric.ahu.hmi.vcsamplehmi.R;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import static com.google.common.truth.Truth.assertThat;
import static org.mockito.ArgumentMatchers.anyObject;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.doReturn;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({
        "com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib.LogdogSerialExt"
})
public class HmiFragmentTest {

    @Mock
    private Bundle mockBundle;

    @Mock
    private Button mockReadConfig;

    @Mock
    private EditText mockConfigname;

    @Mock
    private EditText mockConfigValue;

    @Mock
    private Spinner mockSpinnerType;

    @Mock
    private Editable mockEditable;

    @Mock
    private TextView mockConfigResult;

    @Mock
    private LayoutInflater mockLayoutInflater;

    @Mock
    private HmiContract.Presenter mockPresenter;

    @Mock
    private View mockView;

    @Mock
    private ViewGroup mockViewGroup;

    private HmiFragment testClass;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        PowerMockito.mockStatic(LogdogSerialExt.class);

        testClass = PowerMockito.spy(new HmiFragment());
    }

    @Test
    public void onCreateView1() {
        doReturn(mockView).when(mockLayoutInflater).inflate(R.layout.fragment_layout, mockViewGroup, false);
        doReturn(mockReadConfig).when(mockView).findViewById(R.id.btnReadConfig);
        doReturn(mockConfigname).when(mockView).findViewById(R.id.editconfigname);
        doReturn(mockConfigValue).when(mockView).findViewById(R.id.configValueEditText);
        doReturn(mockSpinnerType).when(mockView).findViewById(R.id.spinnerType);
        doReturn(mockConfigResult).when(mockView).findViewById(R.id.configResultTextView);
        doReturn(mockEditable).when(mockConfigname).getText();
        doReturn(0).when(mockEditable).length();
        ArgumentCaptor<View.OnClickListener> onClickListenerCaptor1 = ArgumentCaptor.forClass(View.OnClickListener.class);
        Whitebox.setInternalState(testClass, "mPresenter", mockPresenter);

        // call tested API
        View actual = testClass.onCreateView(mockLayoutInflater, mockViewGroup, mockBundle);

        // verify test result
        verify(mockReadConfig).setOnClickListener(onClickListenerCaptor1.capture());
        assertThat(actual).isEqualTo(mockView);

        // obtain internal class
        View.OnClickListener captured1 = onClickListenerCaptor1.getValue();

        // call internal tested API
        captured1.onClick(mockView);

        // verify test result
        verify(testClass).onClick(mockView);

    }

    @Test
    public void setPresenter1() {
        // call tested API
        testClass.setPresenter(mockPresenter);

        // verify test result
        HmiContract.Presenter mPresenter = Whitebox.getInternalState(testClass, "mPresenter");
        assertThat(mPresenter).isEqualTo(mockPresenter);
    }

//    @Test
//    public void setConfigValueEditText1() {
//        Whitebox.setInternalState(testClass, "mEditTextConfValue", mockConfigValue);
//
        // call tested API
//        testClass.setConfigValueEditText("TEST");

        // verify test result
//        verify(mockConfigValue).setText(eq("TEST"));
//    }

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
    public void onClick1() {
        Whitebox.setInternalState(testClass, "mEditTextConfName", mockConfigname);
        Whitebox.setInternalState(testClass, "mConfigResult", mockConfigResult);
        doReturn(mockEditable).when(mockConfigname).getText();
        doReturn(0).when(mockEditable).length();

        // call tested API
        testClass.onClick(mockView);

        // verify test result
        verify(mockConfigResult).setText(R.string.input_error_name);
    }

    @Test
    public void onClick2() {
        Whitebox.setInternalState(testClass, "mConfigResult", mockConfigResult);
        Whitebox.setInternalState(testClass, "mEditTextConfName", mockConfigname);
        Whitebox.setInternalState(testClass, "mPresenter", mockPresenter);
        Whitebox.setInternalState(testClass, "mSpinnerConfType", mockSpinnerType);
        doReturn(mockEditable).when(mockConfigname).getText();
        doReturn(4).when(mockEditable).length();
        doReturn("TEST").when(mockEditable).toString();
        doReturn(1).when(mockSpinnerType).getSelectedItemPosition();
        doReturn(R.id.btnReadConfig).when(mockView).getId();

        // call tested API
        testClass.onClick(mockView);

        // verify test result
        verify(mockPresenter).readConfig(eq("TEST"), eq(1), (Bundle) anyObject() );
    }

    @Test
    public void onClick3() {
        Whitebox.setInternalState(testClass, "mConfigResult", mockConfigResult);
        Whitebox.setInternalState(testClass, "mEditTextConfName", mockConfigname);
        Whitebox.setInternalState(testClass, "mPresenter", mockPresenter);
        Whitebox.setInternalState(testClass, "mSpinnerConfType", mockSpinnerType);
        doReturn(mockEditable).when(mockConfigname).getText();
        doReturn(4).when(mockEditable).length();
        doReturn("TEST").when(mockEditable).toString();
        doReturn(1).when(mockSpinnerType).getSelectedItemPosition();
        doReturn(R.id.editconfigname).when(mockView).getId();
        doReturn(true).when(testClass).isActive();

        // call tested API
        testClass.onClick(mockView);

        // verify test result
        verify(mockPresenter, never()).readConfig(eq("TEST"), eq(1), (Bundle) anyObject() );
    }
}
