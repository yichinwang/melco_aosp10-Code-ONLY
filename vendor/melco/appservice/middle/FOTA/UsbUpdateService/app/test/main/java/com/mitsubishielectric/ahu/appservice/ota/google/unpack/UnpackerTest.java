package com.mitsubishielectric.ahu.appservice.ota.google.unpack;

import android.content.Context;
import android.content.res.Resources;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.ota.common.Error;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.IUnpackListener;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.PackageUnpacker;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.PackageVersionInfo;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.mcpu.UAHelper;
import com.mitsubishielectric.ahu.appservice.ota.google.R;
import com.mitsubishielectric.ahu.swdl.securelib.SecurePackageHandler;
import com.mitsubishielectric.ahu.swdl.securelib.SwdlException;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.BDDMockito;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.whenNew;


@RunWith(PowerMockRunner.class)
@PrepareForTest({UAHelper.class,
                 Unpacker.class,
                 Log.class})
public class UnpackerTest {
    private static final int MCPU = 1;
    private static final int VCPU = 2;
    private static final int MCPU_VCPU = 4;

    private static final String MCPU_VCPU_ERROR_MSG = "Unpack error";
    private static final String MCPU_ERROR_MSG = "MCPU unpack error";
    private static final String VCPU_ERROR_MSG = "VCPU unpack error";
    private static final String EXC_ERROR_MSG = "no file";

    private Unpacker mInstance;

    private PackageUnpacker mPackageUnpacker = mock(PackageUnpacker.class);
    private IUnpackListener mListener = mock(IUnpackListener.class);

    private Unpacker createInstance(IUnpackListener listener, Context context, Resources resources) {
        InputStream inputstream = mock(InputStream.class);

        when(context.getResources()).thenReturn(resources);
        when(resources.openRawResource(R.raw.ee2cert)).thenReturn(inputstream);
        when(resources.openRawResource(R.raw.ee2key)).thenReturn(inputstream);
        when(resources.openRawResource(R.raw.fca_crl)).thenReturn(inputstream);

        return new Unpacker(listener, context);
    }

    @Before
    public void setup() {
        try {
            whenNew(PackageUnpacker.class).withAnyArguments().thenReturn(mPackageUnpacker);
        } catch (Exception e) {
            fail("PackageUnpacker whenNew()");
        }
        mInstance = createInstance(mListener, mock(Context.class), mock(Resources.class));
    }

    @Test
    public void create() {
        Context context = mock(Context.class);
        Resources resources = mock(Resources.class);

        PowerMockito.mockStatic(UAHelper.class);

        Field listenerField = Whitebox.getField(Unpacker.class, "mUnpackListener");
        Field unpackerField = Whitebox.getField(Unpacker.class, "mPackageUnpacker");

        Unpacker instance = createInstance(mListener, context, resources);
        assertNotNull(instance);

        IUnpackListener listenerValue = (IUnpackListener)Whitebox.getFieldValue(listenerField, instance);
        assertEquals(mListener, listenerValue);

        PackageUnpacker unpackerValue = (PackageUnpacker)Whitebox.getFieldValue(unpackerField, instance);
        assertEquals(mPackageUnpacker, unpackerValue);

        PowerMockito.verifyStatic(times(1));
        UAHelper.getPathToTemporaryDwlFile();

        PowerMockito.verifyStatic(times(1));
        UAHelper.getUpdateDir();

        verify(context, times(3)).getResources();
        verify(resources, times(1)).openRawResource(R.raw.ee2cert);
        verify(resources, times(1)).openRawResource(R.raw.ee2key);
        verify(resources, times(1)).openRawResource(R.raw.fca_crl);
    }

    @Test
    public void createWithSwdlException() {
        final String SWDL_EXC_LOG_MSG = "SecurePackageHandler init exception";
        PowerMockito.mockStatic(Log.class);
        SwdlException exception = mock(SwdlException.class);
        try {
            whenNew(SecurePackageHandler.class).withAnyArguments().thenThrow(exception);
        } catch (Exception e) {
            e.printStackTrace();
        }
        Unpacker instance = createInstance(mListener, mock(Context.class), mock(Resources.class));

        PowerMockito.verifyStatic(times(1));
        Log.e(Unpacker.class.getSimpleName(), SWDL_EXC_LOG_MSG, exception);
    }

    @Test
    public void createWithIOException() {
        final String IO_EXC_LOG_MSG = "Unpacker init exception";
        PowerMockito.mockStatic(Log.class);
        IOException exception = mock(IOException.class);
        try {
            whenNew(PackageUnpacker.class).withAnyArguments().thenThrow(exception);
        } catch (Exception e) {
            e.printStackTrace();
        }
        Unpacker instance = createInstance(mListener, mock(Context.class), mock(Resources.class));

        PowerMockito.verifyStatic(times(1));
        Log.e(Unpacker.class.getSimpleName(), IO_EXC_LOG_MSG, exception);
    }

    @Test
    public void unpack() {
        Thread thread = mock(Thread.class);
        PackageVersionInfo versionInfo = mock(PackageVersionInfo.class);
        versionInfo.packageError = Error.ERROR_OK;
        try {
            when(mPackageUnpacker.unpack()).thenReturn(versionInfo);
        } catch (IOException e) {
            fail("IOException");
        }

        try {
            whenNew(Thread.class).withArguments(mInstance).thenReturn(thread);
        } catch (Exception e) {
            fail("Exception");
        }

        doAnswer(invocation -> {
            mInstance.run();
            return null;
        }).when(thread).start();

        Field field = Whitebox.getField(Unpacker.class, "mUnpackTask");

        mInstance.unpack();

        int result = (int)Whitebox.getFieldValue(field, mInstance);
        assertEquals(MCPU_VCPU, result);

        verify(thread, times(1)).start();
        verify(mListener, times(1)).onUnpackStart();
        verify(mListener, times(1)).onUnpackSuccess(versionInfo);
        try {
            verify(mPackageUnpacker, times(1)).unpack();
        } catch (IOException e) {
            fail("IOException");
        }
    }

    @Test
    public void unpackMCPU() {
        Thread thread = mock(Thread.class);
        PackageVersionInfo versionInfo = mock(PackageVersionInfo.class);
        versionInfo.packageError = Error.ERROR_OK;
        try {
            when(mPackageUnpacker.unpack(PackageUnpacker.MCPU)).thenReturn(versionInfo);
        } catch (IOException e) {
            fail("IOException");
        }

        try {
            whenNew(Thread.class).withArguments(mInstance).thenReturn(thread);
        } catch (Exception e) {
            fail("Exception");
        }

        doAnswer(invocation -> {
            mInstance.run();
            return null;
        }).when(thread).start();

        Field field = Whitebox.getField(Unpacker.class, "mUnpackTask");

        mInstance.unpackMCPU();

        int result = (int)Whitebox.getFieldValue(field, mInstance);
        assertEquals(MCPU, result);

        verify(thread, times(1)).start();
        verify(mListener, times(1)).onUnpackStart();
        verify(mListener, times(1)).onUnpackSuccess(versionInfo);
        try {
            verify(mPackageUnpacker, times(1)).unpack(PackageUnpacker.MCPU);
        } catch (IOException e) {
            fail("IOException");
        }
    }

    @Test
    public void unpackVCPU() {
        Thread thread = mock(Thread.class);
        PackageVersionInfo versionInfo = mock(PackageVersionInfo.class);
        versionInfo.packageError = Error.ERROR_OK;
        try {
            when(mPackageUnpacker.unpack(PackageUnpacker.VCPU)).thenReturn(versionInfo);
        } catch (IOException e) {
            fail("IOException");
        }

        try {
            whenNew(Thread.class).withArguments(mInstance).thenReturn(thread);
        } catch (Exception e) {
            fail("Exception");
        }

        doAnswer(invocation -> {
            mInstance.run();
            return null;
        }).when(thread).start();

        Field field = Whitebox.getField(Unpacker.class, "mUnpackTask");

        mInstance.unpackVCPU();

        int result = (int)Whitebox.getFieldValue(field, mInstance);
        assertEquals(VCPU, result);

        verify(thread, times(1)).start();
        verify(mListener, times(1)).onUnpackStart();
        verify(mListener, times(1)).onUnpackSuccess(versionInfo);
        try {
            verify(mPackageUnpacker, times(1)).unpack(PackageUnpacker.VCPU);
        } catch (IOException e) {
            fail("IOException");
        }
    }

    @Test
    public void run() {
        PackageVersionInfo versionInfo = mock(PackageVersionInfo.class);
        try {
            when(mPackageUnpacker.unpack(PackageUnpacker.VCPU)).thenReturn(versionInfo);
        } catch (IOException e) {
            fail("IOException");
        }
        Whitebox.setInternalState(mInstance, "mUnpackTask", VCPU);
        mInstance.run();

        verify(mListener, times(1)).onUnpackSuccess(versionInfo);
        try {
            verify(mPackageUnpacker, times(1)).unpack(PackageUnpacker.VCPU);
        } catch (IOException e) {
            fail("IOException");
        }

        try {
            when(mPackageUnpacker.unpack(PackageUnpacker.MCPU)).thenReturn(versionInfo);
        } catch (IOException e) {
            fail("IOException");
        }

        Whitebox.setInternalState(mInstance, "mUnpackTask", MCPU);
        mInstance.run();

        verify(mListener, times(2)).onUnpackSuccess(versionInfo);
        try {
            verify(mPackageUnpacker, times(1)).unpack(PackageUnpacker.MCPU);
        } catch (IOException e) {
            fail("IOException");
        }

        try {
            when(mPackageUnpacker.unpack()).thenReturn(versionInfo);
        } catch (IOException e) {
            fail("IOException");
        }

        Whitebox.setInternalState(mInstance, "mUnpackTask", MCPU_VCPU);
        mInstance.run();

        verify(mListener, times(3)).onUnpackSuccess(versionInfo);
        try {
            verify(mPackageUnpacker, times(1)).unpack(PackageUnpacker.MCPU);
        } catch (IOException e) {
            fail("IOException");
        }
    }

    @Test
    public void runError() {
        PackageVersionInfo versionInfo = mock(PackageVersionInfo.class);
        versionInfo.packageError = Error.ERROR_GENERAL;

        try {
            when(mPackageUnpacker.unpack()).thenReturn(versionInfo);
        } catch (IOException e) {
            fail("IOException");
        }
        Whitebox.setInternalState(mInstance, "mUnpackTask", MCPU_VCPU);
        mInstance.run();

        verify(mListener, times(1)).onUnpackError(MCPU_VCPU_ERROR_MSG, Error.ERROR_GENERAL);

        try {
            when(mPackageUnpacker.unpack(PackageUnpacker.MCPU)).thenReturn(versionInfo);
        } catch (IOException e) {
            fail("IOException");
        }
        Whitebox.setInternalState(mInstance, "mUnpackTask", MCPU);
        mInstance.run();

        verify(mListener, times(1)).onUnpackError(MCPU_ERROR_MSG, Error.ERROR_GENERAL);

        try {
            when(mPackageUnpacker.unpack(PackageUnpacker.VCPU)).thenReturn(versionInfo);
        } catch (IOException e) {
            fail("IOException");
        }
        Whitebox.setInternalState(mInstance, "mUnpackTask", VCPU);
        mInstance.run();

        verify(mListener, times(1)).onUnpackError(VCPU_ERROR_MSG, Error.ERROR_GENERAL);
    }

    @Test
    public void runException() {
        try {
            when(mPackageUnpacker.unpack(PackageUnpacker.VCPU)).thenThrow(new IOException(EXC_ERROR_MSG));
        } catch (IOException e) {
            fail("IOException");
        }
        Whitebox.setInternalState(mInstance, "mUnpackTask", MCPU_VCPU);
        mInstance.run();

        verify(mListener, times(1)).onUnpackError(MCPU_VCPU_ERROR_MSG + ": " + EXC_ERROR_MSG, Error.ERROR_GENERAL_FILE_IO);

        try {
            when(mPackageUnpacker.unpack(PackageUnpacker.MCPU)).thenThrow(new IOException(EXC_ERROR_MSG));
        } catch (IOException e) {
            fail("IOException");
        }
        Whitebox.setInternalState(mInstance, "mUnpackTask", MCPU);
        mInstance.run();

        verify(mListener, times(1)).onUnpackError(MCPU_ERROR_MSG + ": " + EXC_ERROR_MSG, Error.ERROR_GENERAL_FILE_IO);

        try {
            when(mPackageUnpacker.unpack(PackageUnpacker.VCPU)).thenThrow(new IOException(EXC_ERROR_MSG));
        } catch (IOException e) {
            fail("IOException");
        }
        Whitebox.setInternalState(mInstance, "mUnpackTask", VCPU);
        mInstance.run();

        verify(mListener, times(1)).onUnpackError(VCPU_ERROR_MSG + ": " + EXC_ERROR_MSG, Error.ERROR_GENERAL_FILE_IO);
    }
}