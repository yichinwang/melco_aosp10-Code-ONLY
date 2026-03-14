package com.mitsubishielectric.ahu.appservice.ota.common.updater.mcpu;

import android.os.UpdateEngine;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.ota.common.sync.IUpdateSyncListener;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.versioning.AbstractVersion;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.IUpdateListener;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.mcpu.MCPUUpdaterGoogle.UpdateEngineCallbackImpl;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.BDDMockito;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Matchers.anyLong;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.doCallRealMethod;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.validateMockitoUsage;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.mockito.PowerMockito.whenNew;

@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"android.os.IBinder"})
@PrepareForTest({UAHelper.class,
        Files.class,
        Log.class,
        UpdateEngine.class,
        MCPUUpdaterGoogle.class})
public class MCPUUpdaterGoogleTest {
    @Mock private UpdateEngine mockUpdateEngine;
    @Mock private AbstractVersion mockAbstractVersion;
    @Mock private IUpdateSyncListener mockIUpdateSyncListener;
    @Mock private IUpdateListener mockIUpdateListener;

    private MCPUUpdaterGoogle mMCPUUpdater;

    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(UAHelper.class);
        PowerMockito.mockStatic(Files.class);
        PowerMockito.mockStatic(UpdateEngine.class);
        PowerMockito.whenNew(UpdateEngine.class).withNoArguments().thenReturn(mockUpdateEngine);
        PowerMockito.whenNew(UpdateEngine.class).withAnyArguments().thenReturn(mockUpdateEngine);
        mMCPUUpdater = new MCPUUpdaterGoogle(mockIUpdateListener, mockIUpdateSyncListener);
    }

    @Test
    public void startUpdate() throws Exception {
        BDDMockito.given(UAHelper.getUpdateDir()).willReturn("");

        String string = "a\na\na\na\n";
        ZipFile zipFile = mock(ZipFile.class);
        ZipEntry zipEntry = mock(ZipEntry.class);
        InputStream inputStream = mock(InputStream.class);

        String coreMapFile = "care_map.txt";
        String payloadPropertiesFile = "payload_properties.txt";

        whenNew(String.class).withAnyArguments().thenReturn(string);
        whenNew(ZipFile.class).withAnyArguments().thenReturn(zipFile);
        when(zipFile.getEntry(payloadPropertiesFile)).thenReturn(zipEntry);
        when(zipFile.getEntry(coreMapFile)).thenReturn(zipEntry);
        when(zipFile.getInputStream(zipEntry)).thenReturn(inputStream);

        Whitebox.setInternalState(mMCPUUpdater, "mUpdateEngine", mockUpdateEngine);
        mMCPUUpdater.startUpdate(mockAbstractVersion);

        verify(zipFile, times(1)).getEntry(payloadPropertiesFile);
        verify(zipFile, times(1)).getEntry(coreMapFile);
        validateMockitoUsage();
    }

    @Test
    public void startUpdate_UpdateConfigNull(){
        mMCPUUpdater.startUpdate(mockAbstractVersion);
    }

    @Test
    public void startUpdate_isSyncInProgressFalse() throws Exception {
        BDDMockito.given(UAHelper.getUpdateDir()).willReturn("");

        String string = "a\na\na\na\n";
        ZipFile zipFile = mock(ZipFile.class);
        ZipEntry zipEntry = mock(ZipEntry.class);
        InputStream inputStream = mock(InputStream.class);

        String coreMapFile = "care_map.txt";
        String metadataFile = "META-INF/com/android/metadata";
        String payloadPropertiesFile = "payload_properties.txt";

        whenNew(String.class).withAnyArguments().thenReturn(string);
        whenNew(ZipFile.class).withAnyArguments().thenReturn(zipFile);
        when(zipFile.getEntry(payloadPropertiesFile)).thenReturn(zipEntry);
        when(zipFile.getEntry(coreMapFile)).thenReturn(zipEntry);
        when(zipFile.getEntry(metadataFile)).thenReturn(zipEntry);
        when(zipFile.getInputStream(zipEntry)).thenReturn(inputStream);
        Whitebox.setInternalState(mMCPUUpdater, "isSyncInProgress", true);
        doCallRealMethod().when(mockUpdateEngine).applyPayload(anyString(), anyInt(), anyInt(), any(String[].class));
        mMCPUUpdater.startUpdate(mockAbstractVersion);
    }

    @Test
    public void getConfig_FileNotFoundException() throws Exception {
        ZipFile zipFile = mock(ZipFile.class);
        ZipEntry zipEntry = mock(ZipEntry.class);
        InputStream inputStream = mock(InputStream.class);

        String string = "a\na\na\n";
        String coreMapFile = "care_map.txt";
        String metadataFile = "META-INF/com/android/metadata";
        String payloadPropertiesFile = "payload_properties.txt";

        whenNew(String.class).withAnyArguments().thenReturn(string);
        whenNew(ZipFile.class).withAnyArguments().thenReturn(zipFile);
        when(zipFile.getEntry(payloadPropertiesFile)).thenReturn(zipEntry);
        when(zipFile.getEntry(coreMapFile)).thenReturn(zipEntry);
        when(zipFile.getEntry(metadataFile)).thenReturn(zipEntry);
        when(zipFile.getInputStream(zipEntry)).thenReturn(inputStream);

        PowerMockito.when(Files.copy(inputStream, Paths.get("/data/ota_package/care_map.txt"))).thenThrow(new FileNotFoundException());

        mMCPUUpdater.startUpdate(mockAbstractVersion);
    }

    @Test
    public void getConfig_IOException() throws Exception {
        ZipFile zipFile = mock(ZipFile.class);
        ZipEntry zipEntry = mock(ZipEntry.class);
        InputStream inputStream = mock(InputStream.class);

        String string = "a\na\na\na\n";
        String coreMapFile = "care_map.txt";
        String metadataFile = "META-INF/com/android/metadata";
        String payloadPropertiesFile = "payload_properties.txt";

        whenNew(String.class).withAnyArguments().thenReturn(string);
        whenNew(ZipFile.class).withAnyArguments().thenReturn(zipFile);
        when(zipFile.getEntry(payloadPropertiesFile)).thenReturn(zipEntry);
        when(zipFile.getEntry(coreMapFile)).thenReturn(zipEntry);
        when(zipFile.getEntry(metadataFile)).thenReturn(zipEntry);
        when(zipFile.getInputStream(zipEntry)).thenReturn(inputStream);

        PowerMockito.when(Files.copy(inputStream, Paths.get("/data/ota_package/care_map.txt"))).thenThrow(new IOException());

        mMCPUUpdater.startUpdate(mockAbstractVersion);
    }

    @Test
    public void startUpdate_genConfigHasOtaPropertyLine() throws Exception {
        BDDMockito.given(UAHelper.getUpdateDir()).willReturn("");

        String string = "a\na\na\nota-streaming-property-files=1:1:1,1";

        ZipFile zipFile = mock(ZipFile.class);
        ZipEntry zipEntry = mock(ZipEntry.class);
        InputStream inputStream = mock(InputStream.class);

        String coreMapFile = "care_map.txt";
        String metadataFile = "META-INF/com/android/metadata";
        String payloadPropertiesFile = "payload_properties.txt";

        whenNew(String.class).withAnyArguments().thenReturn(string);
        whenNew(ZipFile.class).withAnyArguments().thenReturn(zipFile);
        when(zipFile.getEntry(payloadPropertiesFile)).thenReturn(zipEntry);
        when(zipFile.getEntry(coreMapFile)).thenReturn(zipEntry);
        when(zipFile.getEntry(metadataFile)).thenReturn(zipEntry);
        when(zipFile.getInputStream(zipEntry)).thenReturn(inputStream);
        Whitebox.setInternalState(mMCPUUpdater, "isSyncInProgress", true);

        mMCPUUpdater.startUpdate(mockAbstractVersion);
    }

    @Test
    public void finishUpdate() {
        mMCPUUpdater.finishUpdate();
    }


    @Test
    public void startABSync(){
        mMCPUUpdater.startABSync();
        verify(mockUpdateEngine).applyPayload(anyString(),anyLong(), anyLong(),any());
    }

    @Test
    public void startABSync_Exception(){
        doCallRealMethod().when(mockUpdateEngine).applyPayload(anyString(), anyInt(), anyInt(), any(String[].class));
        mMCPUUpdater.startABSync();
    }

    @RunWith(PowerMockRunner.class)
    @PrepareForTest({
            UpdateEngine.class,
            MCPUUpdaterGoogle.class})
    public static class UpdateEngineCallbackImplTest{

        private UpdateEngineCallbackImpl updateEngineCallback;
        @Mock private IUpdateSyncListener mockIUpdateSyncListener;
        @Mock private IUpdateListener mockIUpdateListener;
        @Mock private UpdateEngine mockUpdateEngine;

        @Before
        public void setup() throws Exception {
            PowerMockito.whenNew(UpdateEngine.class).withNoArguments().thenReturn(mockUpdateEngine);
            MCPUUpdaterGoogle mMCPUUpdater = new MCPUUpdaterGoogle(mockIUpdateListener, mockIUpdateSyncListener);
            updateEngineCallback = new UpdateEngineCallbackImpl(mMCPUUpdater);
        }

        @Test
        public void onStatusUpdateTest(){
            updateEngineCallback.onStatusUpdate(3,1f);
        }

        @Test
        public void onPayloadApplicationCompleteTest_ErrorCodeOne(){
            updateEngineCallback.onPayloadApplicationComplete(1);
        }

        @Test
        public void onPayloadApplicationCompleteTest_ErrorCodeZero(){
            updateEngineCallback.onPayloadApplicationComplete(0);
        }
    }

    @RunWith(PowerMockRunner.class)
    @PrepareForTest({
            UpdateEngine.class,
            MCPUUpdaterGoogle.class})
    public static class UpdateEngineCallbackSyncImplTest{

        private MCPUUpdaterGoogle.UpdateEngineSyncCallbackImpl updateEngineSyncCallback;
        @Mock private IUpdateSyncListener mockIUpdateSyncListener;
        @Mock private IUpdateListener mockIUpdateListener;
        @Mock private UpdateEngine mockUpdateEngine;

        @Before
        public void setup() throws Exception {
            PowerMockito.whenNew(UpdateEngine.class).withNoArguments().thenReturn(mockUpdateEngine);
            MCPUUpdaterGoogle mMCPUUpdater = new MCPUUpdaterGoogle(mockIUpdateListener, mockIUpdateSyncListener);
            updateEngineSyncCallback = new MCPUUpdaterGoogle.UpdateEngineSyncCallbackImpl(mMCPUUpdater);
        }

        @Test
        public void onStatusUpdateTest(){
            updateEngineSyncCallback.onStatusUpdate(5,1f);
        }

        @Test
        public void onPayloadApplicationCompleteTest_ErrorCodeOne(){
            updateEngineSyncCallback.onPayloadApplicationComplete(1);
        }

        @Test
        public void onPayloadApplicationCompleteTest_ErrorCodeZero(){
            updateEngineSyncCallback.onPayloadApplicationComplete(0);
        }
    }
}