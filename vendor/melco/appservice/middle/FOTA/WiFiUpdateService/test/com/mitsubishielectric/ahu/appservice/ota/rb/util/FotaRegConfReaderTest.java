/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.util;

import android.os.FileUtils;

import com.mitsubishielectric.ahu.appservice.ota.rb.OtaLog;
import com.mitsubishielectric.ahu.appservice.ota.rb.OtaWifiRBUpdateLog;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;

@RunWith(PowerMockRunner.class)
@PrepareForTest({
        OtaLog.class,
        FileInputStream.class,
        FotaRegConfReader.class,
})

public class FotaRegConfReaderTest {

    @Rule
    protected TemporaryFolder tempFolder = new TemporaryFolder();

    private String createConfigFile(String fileName, String fileContent) {
        if (fileName != null) {
            try {
                File configFile = tempFolder.newFile(fileName);
                if (fileContent != null) {
                    FileUtils.stringToFile(configFile, fileContent);
                }
                return configFile.getAbsolutePath();
            } catch (IOException e) {
                return null;
            }
        }
        return null;
    }

    private String createConfigFile(String fileContent) {
        return createConfigFile("reg.conf", fileContent);
    }

        private String createConfigFileEntry(String key, String value) {
        return key + "=" + value + System.lineSeparator();
    }

    private String createConfigFileEntry(String key, long value) {
        return key + "=" + Long.toString(value) + System.lineSeparator();
    }

    @Test
    public void FotaRegConfReaderTest_constructor_without_input_parameter() {
        try {
            // mock behaviour
            final ArgumentCaptor<String> captorConfigFileName = ArgumentCaptor.forClass(String.class);

            FileInputStream mocked = Mockito.mock(FileInputStream.class);
            PowerMockito.whenNew(FileInputStream.class).withParameterTypes(String.class)
                                .withArguments(captorConfigFileName.capture()).thenReturn(mocked);

            // execute
            FotaRegConfReader reader = new FotaRegConfReader();

            // verify
            String expectedParamValue = FotaRegConfReader.DEFAULT_REG_CONG_FILE_NAME;
            String actualParamValue = captorConfigFileName.getValue();
            assertEquals(expectedParamValue, actualParamValue);
        } catch (Exception e){
            fail();
        }
    }

    @Test
    public void FotaRegConfReaderTest_constructor_with_null_input_parameter() {
        try {
            // mock behaviour
            final ArgumentCaptor<String> captorConfigFileName = ArgumentCaptor.forClass(String.class);

            FileInputStream mocked = Mockito.mock(FileInputStream.class);
            PowerMockito.whenNew(FileInputStream.class).withParameterTypes(String.class)
                    .withArguments(captorConfigFileName.capture()).thenReturn(mocked);

            // execute
            FotaRegConfReader reader = new FotaRegConfReader(null);

            // verify
            String expectedParamValue = FotaRegConfReader.DEFAULT_REG_CONG_FILE_NAME;
            String actualParamValue = captorConfigFileName.getValue();
            assertEquals(expectedParamValue, actualParamValue);
        } catch (Exception e){
            fail();
        }
    }

    @Test
    public void FotaRegConfReaderTest_constructor_with_parameter() {
        try {
            // mock behaviour
            final ArgumentCaptor<String> captorConfigFileName = ArgumentCaptor.forClass(String.class);

            FileInputStream mocked = Mockito.mock(FileInputStream.class);
            PowerMockito.whenNew(FileInputStream.class).withParameterTypes(String.class)
                    .withArguments(captorConfigFileName.capture()).thenReturn(mocked);

            // execute
            String expectedParamValue = "test";
            FotaRegConfReader reader = new FotaRegConfReader(expectedParamValue);

            // verify
            String actualParamValue = captorConfigFileName.getValue();
            assertEquals(expectedParamValue, actualParamValue);
        } catch (Exception e){
            fail();
        }
    }

    @Test
    public void FotaRegConfReaderTest_config_file_not_exists() {
        try {
            // mock behaviour
            mockStatic(OtaLog.class);

            // execute
            String fname = "file not exists";
            FotaRegConfReader reader = new FotaRegConfReader(fname);

            // verify
            String expectedParamValue = "File not found: " + fname + ", error: file not exists (No such file or directory)";
            verifyStatic(OtaLog.class);
            OtaLog.w(OtaWifiRBUpdateLog.LogID.WIFI_GENERAL, expectedParamValue);
        } catch (Exception e){
            fail();
        }
    }

    @Test
    public void FotaRegConfReaderTest_config_file_exists() {
        try {
            // mock behaviour
            mockStatic(OtaLog.class);
            String fname = createConfigFile("config.txt", null);

            // execute
            FotaRegConfReader reader = new FotaRegConfReader(fname);

            // verify
            String expectedParamValue = "File not found: " + fname + ", error: file not exists (No such file or directory)";
            verifyStatic(OtaLog.class, never());
            OtaLog.w(OtaWifiRBUpdateLog.LogID.WIFI_GENERAL, expectedParamValue);
        } catch (Exception e){
            fail();
        }
    }

    @Test
    public void FotaRegConfReaderTest_config_file_is_empty() {
        try {
            // mock behaviour
            mockStatic(OtaLog.class);
            String fname = createConfigFile("config.txt", "");

            // execute
            FotaRegConfReader reader = new FotaRegConfReader(fname);

            // verify
            String expectedParamValue = "File not found: " + fname + ", error: file not exists (No such file or directory)";
            verifyStatic(OtaLog.class, never());
            OtaLog.w(OtaWifiRBUpdateLog.LogID.WIFI_GENERAL, expectedParamValue);
        } catch (Exception e){
            fail();
        }
    }

    @Test
    public void FotaRegConfReaderTest_config_file_contains_valid_entry_SCOMO_DEVINIT_WIAT_TIMEOUT_0() {
        try {
            String key = FotaRegConfReader.SCOMO_DEVINIT_WIAT_TIMEOUT;
            long value = 0;

            // mock behaviour
            String fname = createConfigFile(
                    createConfigFileEntry(key, value)
            );

            // execute
            FotaRegConfReader reader = new FotaRegConfReader(fname);

            // verify
            assertEquals(reader.getLongValue(key), value);
        } catch (Exception e){
            fail();
        }
    }

    @Test
    public void FotaRegConfReaderTest_config_file_contains_valid_entry_SCOMO_DEVINIT_WIAT_TIMEOUT_12345() {
        try {
            String key = FotaRegConfReader.SCOMO_DEVINIT_WIAT_TIMEOUT;
            long value = 12345;

            // mock behaviour
            String fname = createConfigFile(
                    createConfigFileEntry(key, value)
            );

            // execute
            FotaRegConfReader reader = new FotaRegConfReader(fname);

            // verify
            assertEquals(reader.getLongValue(key), value);
        } catch (Exception e){
            fail();
        }
    }

    @Test
    public void FotaRegConfReaderTest_config_file_does_not_contain_entry_SCOMO_DEVINIT_WIAT_TIMEOUT() {
        try {
            String key = FotaRegConfReader.SCOMO_DEVINIT_WIAT_TIMEOUT;
            long expectedValue = 0;

            // mock behaviour
            mockStatic(OtaLog.class);
            String fname = createConfigFile("");

            // execute
            FotaRegConfReader reader = new FotaRegConfReader(fname);

            // verify
            assertEquals(reader.getLongValue(key), expectedValue);
            String expectedParamValue = "Key value '" + key + "' is absent in the file: " + fname;
            verifyStatic(OtaLog.class);
            OtaLog.w(OtaWifiRBUpdateLog.LogID.WIFI_GENERAL, expectedParamValue);
        } catch (Exception e){
            fail();
        }
    }

    @Test
    public void FotaRegConfReaderTest_config_file_contains_not_valid_entry_SCOMO_DEVINIT_WIAT_TIMEOUT() {
        try {
            String key = FotaRegConfReader.SCOMO_DEVINIT_WIAT_TIMEOUT;
            String notValidLongValue = "XXX";

            // mock behaviour
            mockStatic(OtaLog.class);
            String fname = createConfigFile(
                    createConfigFileEntry(key, notValidLongValue)
            );

            // execute
            FotaRegConfReader reader = new FotaRegConfReader(fname);

            // verify
            long expectedValue = 0;
            assertEquals(reader.getLongValue(key), expectedValue);
            assertEquals(reader.getStrValue(key), notValidLongValue);
            String expectedParamValue = "Value '" + notValidLongValue +
                    "' conversion error: " + "For input string: \"" + notValidLongValue + "\", file: " + fname;
            verifyStatic(OtaLog.class);
            OtaLog.w(OtaWifiRBUpdateLog.LogID.WIFI_GENERAL, expectedParamValue);
        } catch (Exception e){
            fail();
        }
    }

    @Test
    public void FotaRegConfReaderTest_config_file_contains_not_valid_entry_SCOMO_DEVINIT_WIAT_TIMEOUT_wrong_format_no_value() {
        try {
            String key = FotaRegConfReader.SCOMO_DEVINIT_WIAT_TIMEOUT;
            String notValidLongValue = "";

            // mock behaviour
            mockStatic(OtaLog.class);
            String fname = createConfigFile(
                    createConfigFileEntry(key, notValidLongValue)
            );

            // execute
            FotaRegConfReader reader = new FotaRegConfReader(fname);

            // verify
            long expectedValue = 0;
            assertEquals(reader.getLongValue(key), expectedValue);
            assertEquals(reader.getStrValue(key), null);
            String expectedParamValue = "Key value '" + key + "' is absent in the file: " + fname;
            verifyStatic(OtaLog.class, times(2));
            OtaLog.w(OtaWifiRBUpdateLog.LogID.WIFI_GENERAL, expectedParamValue);
        } catch (Exception e){
            fail();
        }
    }

    @Test
    public void FotaRegConfReaderTest_gen2_valid_config_file() {
        try {
            // mock behaviour
            File file = new File("test/com/mitsubishielectric/ahu/appservice/ota/rb/util/resources/gen2/reg.conf");
            mockStatic(OtaLog.class);

            // execute
            FotaRegConfReader reader = new FotaRegConfReader(file.getAbsolutePath());

            // verify
            String key = FotaRegConfReader.SCOMO_DEVINIT_WIAT_TIMEOUT;
            long expectedValue = 1617731852;
            assertEquals(reader.getLongValue(key), expectedValue);
        } catch (Exception e){
            fail();
        }
    }

    @Test
    public void FotaRegConfReaderTest_gen3_valid_config_file() {
        try {
            // mock behaviour
            File file = new File("test/com/mitsubishielectric/ahu/appservice/ota/rb/util/resources/gen3/reg.conf");
            mockStatic(OtaLog.class);

            // execute
            FotaRegConfReader reader = new FotaRegConfReader(file.getAbsolutePath());

            // verify
            String key = FotaRegConfReader.SCOMO_DEVINIT_WIAT_TIMEOUT;
            long expectedValue = 1614364964;
            assertEquals(reader.getLongValue(key), expectedValue);
        } catch (Exception e){
            fail();
        }
    }

}