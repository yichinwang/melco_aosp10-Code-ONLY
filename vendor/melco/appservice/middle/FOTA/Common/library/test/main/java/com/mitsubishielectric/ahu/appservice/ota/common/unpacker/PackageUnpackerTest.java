package com.mitsubishielectric.ahu.appservice.ota.common.unpacker;

import com.mitsubishielectric.ahu.swdl.securelib.SecurePackageHandler;
import com.mitsubishielectric.ahu.appservice.ota.common.Error;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.channels.FileChannel;

import org.json.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Matchers;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import static junit.framework.TestCase.assertEquals;
import static junit.framework.TestCase.assertNotNull;
import static junit.framework.TestCase.fail;
import static org.mockito.Mockito.doThrow;
import static org.powermock.api.mockito.PowerMockito.mock;

@RunWith(PowerMockRunner.class)
@PrepareForTest({PackageUnpacker.class,
        JSONObject.class,
        FileInputStream.class,
        FileOutputStream.class,
        FileChannel.class})
public class PackageUnpackerTest {
    private PackageUnpacker mPackageUnpacker;
    private SecurePackageHandler mSecurePackageHandler;

    private final String FILENAME = "UnpackerTestFile";
    private final String PACKAGE_HEADER = "{\"Package_Version\":\"00.06.02.03\",\"Format_Version\":\"VUPFMT01\",\"Package_member\":[{\"name\":\"FWEK_M-CPU\",\"size\":256},{\"name\":\"MCPU\",\"size\":1632},{\"name\":\"FWEK_V-CPU\",\"size\":256},{\"name\":\"VCPU\",\"size\":2097584}]}";
    private final String MCPU_HEADER = "{\"Package_member\":[{\"name\":\"MCPU.sgn\",\"size\":256},{\"name\":\"MCPU.crt\",\"size\":1103},{\"name\":\"MCPU\",\"size\":157}]}";
    private final String WRONG_MCPU_HEADER = "{\"Package_member\":[{\"name\":\"MCPU.sgn\",\"size\":256},{\"name\":\"MCPU.crt\",\"size\":1103}]}";
    private final String MCPU_FILES = "{\"Package_Version\":\"00.06.02.03\",\"Software_PN_MCPU\":\"19.05.01\",\"Software_PN_VCPU\":\"19.05.11\",\"Package_member\":[{\"name\":\"delta.mld\",\"size\":14}]}";
    private final String VCPU_HEADER = "{\"Package_member\":[{\"name\":\"DLVC_UC1\",\"size\":262330}]}";
    private final String WRONG_VCPU_HEADER = "{\"Package_member\":}]}";
    private final String VCPU_FILES = "{\"Software_PN_VCPU\":\"19.05.11\",\"Package_member\":[{\"name\":\"DlVC_UC1.bin\",\"size\":262144}],\"Security_Section\":[{\"signature_MAC\":16,\"signature\":256,\"certificate_MAC\":16,\"certificate\":1103}]}";
    private final String WRONG_VCPU_FILES = "{\"Software_PN_VCPU\":\"19.05.11\",\"Package_member\":[{2144}],\"Security_Section\":[{\"signature_MAC\":16,\"signature\":256,\"certificate_MAC\":16,\"certificate\":1103}]}";

    @Before
    public void setup() {
        mSecurePackageHandler = mock(SecurePackageHandler.class);
        try {
            String mStoreDir = ".";
            mPackageUnpacker = new PackageUnpacker(mSecurePackageHandler, FILENAME, mStoreDir);
        } catch (IOException ioException) {
            fail("setup(): PackageUnpacker not found. Failed to start.");
        }
    }

    @Test
    public void secondConstructorTest() {
        PackageUnpacker packageUnpacker;
        SecurePackageHandler securePackageHandler = mock(SecurePackageHandler.class);
        try {
            File storeDir = new File(".");
            packageUnpacker = new PackageUnpacker(securePackageHandler, FILENAME, storeDir);
        } catch (IOException ioException) {
            fail("secondConstructorTest(): PackageUnpacker not found. Failed to start.");
            return;
        }
        assertNotNull(packageUnpacker);
    }

    @Test
    public void loadPackage() {
        try {
            PowerMockito.whenNew(FileInputStream.class).withArguments(FILENAME).thenThrow(new FileNotFoundException());
            PackageVersionInfo result = mPackageUnpacker.unpack();
            assertNotNull(result);
        } catch (IOException ioException) {
            String exceptionMessage = ioException.getMessage();
            assertEquals("Unable to open file " + FILENAME, exceptionMessage);
        } catch (Exception exception) {
            fail("loadPackage(): Exception");
        }
    }

    @Test
    public void unpack_ErrorReadingFromFile() {
        FileInputStream fileInputStream = mock(FileInputStream.class);
        try {
            PowerMockito.whenNew(FileInputStream.class).withArguments(FILENAME).thenReturn(fileInputStream);
            PackageVersionInfo result = mPackageUnpacker.unpack();
            assertNotNull(result);
            assertEquals(Error.ERROR_GENERAL_FILE_IO, result.packageError);
        } catch (IOException ioException) {
            fail("unpack_ErrorReadingFromFile(): IOException");
        } catch (Exception exception) {
            fail("unpack_ErrorReadingFromFile(): Exception");
        }
    }

    @Test
    public void unpack_WrongFileContent() {
        try {
            byte[] wrongData = "Wrong string".getBytes();
            int bytesInFile = wrongData.length;
            FileInputStream fileInputStream = mock(FileInputStream.class);
            PowerMockito.whenNew(FileInputStream.class).withArguments(FILENAME).thenReturn(fileInputStream);
            PowerMockito.when(fileInputStream.available()).thenReturn(bytesInFile);

            PackageVersionInfo result = mPackageUnpacker.unpack();
            assertNotNull(result);
            assertEquals(Error.ERROR_UNPACK_PACKAGE_HEADER, result.packageError);
        } catch (IOException ioException) {
            fail("unpack_WrongFileContent(): IOException");
        } catch (Exception exception) {
            fail("unpack_WrongFileContent(): Exception");
        }
    }

    @Test
    public void unpack_ErrorUnpackFWEK() {
        try {
            int bytesInFile = PACKAGE_HEADER.length();
            FileOutputStream fileOutputStream = mock(FileOutputStream.class);
            FileInputStream fileInputStream = mock(FileInputStream.class);
            FileChannel fileInChannel = mock(FileChannel.class);
            FileChannel fileOutChannel = mock(FileChannel.class);
            PowerMockito.whenNew(FileInputStream.class).withArguments(FILENAME).thenReturn(fileInputStream);
            PowerMockito.whenNew(FileOutputStream.class).withAnyArguments().thenReturn(fileOutputStream);
            PowerMockito.whenNew(String.class).withAnyArguments().thenReturn(PACKAGE_HEADER);
            PowerMockito.when(fileInputStream.available()).thenReturn(bytesInFile);
            PowerMockito.when(fileInputStream.getChannel()).thenReturn(fileInChannel);
            PowerMockito.when(fileOutputStream.getChannel()).thenReturn(fileOutChannel);
            PowerMockito.when(fileOutChannel.transferFrom(fileInChannel, 0L, 256L)).thenThrow(new IOException());

            PackageVersionInfo result = mPackageUnpacker.unpack();
            assertNotNull(result);
            assertEquals(Error.ERROR_UNPACK_FWEK, result.packageError);
        } catch (IOException ioException) {
            fail("unpack_ErrorUnpackFWEK(): IOException");
        } catch (Exception exception) {
            fail("unpack_ErrorUnpackFWEK(): Exception");
        }
    }

    @Test
    public void unpack_ErrorMCPUDecryption() {
        try {
            int bytesInFile = PACKAGE_HEADER.length();
            FileOutputStream fileOutputStream = mock(FileOutputStream.class);
            FileInputStream fileInputStream = mock(FileInputStream.class);
            FileChannel fileInChannel = mock(FileChannel.class);
            FileChannel fileOutChannel = mock(FileChannel.class);
            PowerMockito.whenNew(FileInputStream.class).withArguments(FILENAME).thenReturn(fileInputStream);
            PowerMockito.whenNew(FileOutputStream.class).withAnyArguments().thenReturn(fileOutputStream);
            PowerMockito.whenNew(String.class).withAnyArguments().thenReturn(PACKAGE_HEADER, MCPU_HEADER);
            PowerMockito.when(fileInputStream.available()).thenReturn(bytesInFile);
            PowerMockito.when(fileInputStream.getChannel()).thenReturn(fileInChannel);
            PowerMockito.when(fileOutputStream.getChannel()).thenReturn(fileOutChannel);
            PowerMockito.when(mSecurePackageHandler.decryptPackage(Matchers.anyString(), Matchers.anyString(), Matchers.anyString())).thenReturn(false);

            PackageVersionInfo result = mPackageUnpacker.unpack();
            assertNotNull(result);
            assertEquals(Error.ERROR_SECURITY_MCPU_DECRYPTION, result.packageError);
        } catch (IOException ioException) {
            fail("unpack_ErrorMCPUDecryption(): IOException");
        } catch (Exception exception) {
            fail("unpack_ErrorMCPUDecryption(): Exception");
        }
    }

    @Test
    public void unpack_ErrorDataTransfer() {
        try {
            int bytesInFile = PACKAGE_HEADER.length();
            FileOutputStream fileOutputStream = mock(FileOutputStream.class);
            FileInputStream fileInputStream = mock(FileInputStream.class);
            FileChannel fileInChannel = mock(FileChannel.class);
            FileChannel fileOutChannel = mock(FileChannel.class);
            PowerMockito.whenNew(FileInputStream.class).withArguments(FILENAME).thenReturn(fileInputStream);
            PowerMockito.whenNew(FileOutputStream.class).withAnyArguments().thenReturn(fileOutputStream);
            PowerMockito.whenNew(String.class).withAnyArguments().thenReturn(PACKAGE_HEADER, MCPU_HEADER);
            PowerMockito.when(fileInputStream.available()).thenReturn(bytesInFile);
            PowerMockito.when(fileInputStream.getChannel()).thenReturn(fileInChannel);
            PowerMockito.when(fileOutputStream.getChannel()).thenReturn(fileOutChannel);
            PowerMockito.when(fileOutChannel.transferFrom(fileInChannel, 0L, 1632L)).thenThrow(new IOException());
            PackageVersionInfo result = mPackageUnpacker.unpack();
            assertNotNull(result);
            assertEquals(Error.ERROR_GENERAL_FILE_IO, result.packageError);
        } catch (IOException ioException) {
            fail("unpack_ErrorMCPUDecryption(): IOException");
        } catch (Exception exception) {
            fail("unpack_ErrorMCPUDecryption(): Exception");
        }
    }

    @Test
    public void unpack_FileNotFound() {
        try {
            int bytesInFile = PACKAGE_HEADER.length();
            FileOutputStream fileOutputStream = mock(FileOutputStream.class);
            FileInputStream fileInputStream = mock(FileInputStream.class);
            FileChannel fileInChannel = mock(FileChannel.class);
            FileChannel fileOutChannel = mock(FileChannel.class);
            PowerMockito.whenNew(FileInputStream.class).withArguments(FILENAME).thenReturn(fileInputStream);
            PowerMockito.whenNew(FileOutputStream.class).withAnyArguments().thenReturn(fileOutputStream);
            PowerMockito.whenNew(String.class).withAnyArguments().thenReturn(PACKAGE_HEADER, MCPU_HEADER);
            PowerMockito.when(fileInputStream.available()).thenReturn(bytesInFile);
            PowerMockito.when(fileInputStream.getChannel()).thenReturn(fileInChannel);
            PowerMockito.when(fileOutputStream.getChannel()).thenReturn(fileOutChannel);
            PowerMockito.when(fileOutChannel.transferFrom(fileInChannel, 0L, 1632L)).thenThrow(new FileNotFoundException());
            PackageVersionInfo result = mPackageUnpacker.unpack();
            assertNotNull(result);
            assertEquals(Error.ERROR_GENERAL_FILE_IO, result.packageError);
        } catch (IOException ioException) {
            fail("unpack_ErrorMCPUDecryption(): IOException");
        }  catch (Exception exception) {
            fail("unpack_ErrorMCPUDecryption(): Exception");
        }
    }

    @Test
    public void unpack_ErrorSecurityMCPUSignature() {
        try {
            int bytesInFile = PACKAGE_HEADER.length();
            FileInputStream fileInputStream = mock(FileInputStream.class);
            FileOutputStream fileOutputStream = mock(FileOutputStream.class);
            FileChannel fileInChannel = mock(FileChannel.class);
            FileChannel fileOutChannel = mock(FileChannel.class);
            PowerMockito.whenNew(FileInputStream.class).withAnyArguments().thenReturn(fileInputStream);
            PowerMockito.whenNew(FileOutputStream.class).withAnyArguments().thenReturn(fileOutputStream);
            PowerMockito.whenNew(String.class).withAnyArguments().thenReturn(PACKAGE_HEADER, MCPU_HEADER, MCPU_FILES, VCPU_HEADER, VCPU_FILES);
            PowerMockito.when(fileInputStream.available()).thenReturn(bytesInFile);
            PowerMockito.when(fileInputStream.getChannel()).thenReturn(fileInChannel);
            PowerMockito.when(fileOutputStream.getChannel()).thenReturn(fileOutChannel);
            PowerMockito.when(fileOutChannel.transferFrom(fileInChannel, 0L, 256L)).thenReturn(256L);
            PowerMockito.when(fileOutChannel.transferFrom(fileInChannel, 0L, 1632L)).thenReturn(1632L);
            PowerMockito.when(mSecurePackageHandler.decryptPackage(Matchers.anyString(), Matchers.anyString(), Matchers.anyString())).thenReturn(true);
            PowerMockito.when(mSecurePackageHandler.verifyData(Matchers.anyString(), Matchers.anyString(), Matchers.anyString())).thenReturn(false);

            PackageVersionInfo result = mPackageUnpacker.unpack();
            assertNotNull(result);
            assertEquals(Error.ERROR_SECURITY_MCPU_SIGNATURE, result.packageError);
        } catch (IOException ioException) {
            fail("unpack_ErrorSecurityMCPUSignature(): IOException");
        } catch (Exception exception) {
            fail("unpack_ErrorSecurityMCPUSignature(): Exception");
        }
    }

    @Test
    public void unpack_ErrorUnpackMCPUFileList() {
        try {
            int bytesInFile = PACKAGE_HEADER.length();
            String wrongJSONFileList = "{[{}]}";
            FileInputStream fileInputStream = mock(FileInputStream.class);
            FileOutputStream fileOutputStream = mock(FileOutputStream.class);
            FileChannel fileInChannel = mock(FileChannel.class);
            FileChannel fileOutChannel = mock(FileChannel.class);
            PowerMockito.whenNew(FileInputStream.class).withAnyArguments().thenReturn(fileInputStream);
            PowerMockito.whenNew(FileOutputStream.class).withAnyArguments().thenReturn(fileOutputStream);
            PowerMockito.whenNew(String.class).withAnyArguments().thenReturn(PACKAGE_HEADER, wrongJSONFileList);
            PowerMockito.when(fileInputStream.available()).thenReturn(bytesInFile);
            PowerMockito.when(fileInputStream.getChannel()).thenReturn(fileInChannel);
            PowerMockito.when(fileOutputStream.getChannel()).thenReturn(fileOutChannel);
            PowerMockito.when(fileOutChannel.transferFrom(fileInChannel, 0L, 256L)).thenReturn(256L);
            PowerMockito.when(mSecurePackageHandler.decryptPackage(Matchers.anyString(), Matchers.anyString(), Matchers.anyString())).thenReturn(true);

            PackageVersionInfo result = mPackageUnpacker.unpack();
            assertNotNull(result);
            assertEquals(Error.ERROR_UNPACK_MCPU_FILELIST, result.packageError);
        } catch (IOException ioException) {
            fail("unpack_ErrorUnpackMCPUFileList(): IOException");
        } catch (Exception exception) {
            fail("unpack_ErrorUnpackMCPUFileList(): Exception");
        }
    }

    @Test
    public void unpack_ErrorUnpackMCPUHeader() {
        try {
            int bytesInFile = PACKAGE_HEADER.length();
            String wrongString = "Wrong string";
            FileInputStream fileInputStream = mock(FileInputStream.class);
            FileOutputStream fileOutputStream = mock(FileOutputStream.class);
            FileChannel fileInChannel = mock(FileChannel.class);
            FileChannel fileOutChannel = mock(FileChannel.class);
            PowerMockito.whenNew(FileInputStream.class).withAnyArguments().thenReturn(fileInputStream);
            PowerMockito.whenNew(FileOutputStream.class).withAnyArguments().thenReturn(fileOutputStream);
            PowerMockito.whenNew(String.class).withAnyArguments().thenReturn(PACKAGE_HEADER, MCPU_HEADER, wrongString);
            PowerMockito.when(fileInputStream.available()).thenReturn(bytesInFile);
            PowerMockito.when(fileInputStream.getChannel()).thenReturn(fileInChannel);
            PowerMockito.when(fileOutputStream.getChannel()).thenReturn(fileOutChannel);
            PowerMockito.when(fileOutChannel.transferFrom(fileInChannel, 0L, 256L)).thenReturn(256L);
            PowerMockito.when(mSecurePackageHandler.decryptPackage(Matchers.anyString(), Matchers.anyString(), Matchers.anyString())).thenReturn(true);
            PowerMockito.when(mSecurePackageHandler.verifyData(Matchers.anyString(), Matchers.anyString(), Matchers.anyString())).thenReturn(true);

            PackageVersionInfo result = mPackageUnpacker.unpack();
            assertNotNull(result);
            assertEquals(Error.ERROR_UNPACK_MCPU_HEADER, result.packageError);
        } catch (IOException ioException) {
            fail("unpackMCPU_ErrorUnpackFWEK(): IOException");
        } catch (Exception exception) {
            fail("unpackMCPU_ErrorUnpackFWEK(): Exception");
        }
    }

    @Test
    public void unpack_WrongMCPUPart() {
        try {
            int bytesInFile = PACKAGE_HEADER.length();
            String wrongString = "Wrong string";
            FileInputStream fileInputStream = mock(FileInputStream.class);
            FileOutputStream fileOutputStream = mock(FileOutputStream.class);
            FileChannel fileInChannel = mock(FileChannel.class);
            FileChannel fileOutChannel = mock(FileChannel.class);
            PowerMockito.whenNew(FileInputStream.class).withAnyArguments().thenReturn(fileInputStream);
            PowerMockito.whenNew(FileOutputStream.class).withAnyArguments().thenReturn(fileOutputStream);
            PowerMockito.whenNew(String.class).withAnyArguments().thenReturn(PACKAGE_HEADER, WRONG_MCPU_HEADER, wrongString);
            PowerMockito.when(fileInputStream.available()).thenReturn(bytesInFile);
            PowerMockito.when(fileInputStream.getChannel()).thenReturn(fileInChannel);
            PowerMockito.when(fileOutputStream.getChannel()).thenReturn(fileOutChannel);
            PowerMockito.when(fileOutChannel.transferFrom(fileInChannel, 0L, 256L)).thenReturn(256L);
            PowerMockito.when(mSecurePackageHandler.decryptPackage(Matchers.anyString(), Matchers.anyString(), Matchers.anyString())).thenReturn(true);
            PowerMockito.when(mSecurePackageHandler.verifyData(Matchers.anyString(), Matchers.anyString(), Matchers.anyString())).thenReturn(true);
            PackageVersionInfo result = mPackageUnpacker.unpack();
            assertNotNull(result);
            assertEquals(Error.ERROR_UNPACK_MCPU_HEADER, result.packageError);
        } catch (IOException ioException) {
            fail("unpackMCPU_ErrorUnpackFWEK(): IOException");
        } catch (Exception exception) {
            fail("unpackMCPU_ErrorUnpackFWEK(): Exception");
        }
    }

    @Test
    public void unpack_ValidateTest() {
        int bytesInFile = PACKAGE_HEADER.length();
        FileInputStream fileInputStream = mock(FileInputStream.class);
        FileOutputStream fileOutputStream = mock(FileOutputStream.class);
        FileChannel fileInChannel = mock(FileChannel.class);
        FileChannel fileOutChannel = mock(FileChannel.class);
        try {
            PowerMockito.whenNew(FileInputStream.class).withAnyArguments().thenReturn(fileInputStream);
            PowerMockito.whenNew(FileOutputStream.class).withAnyArguments().thenReturn(fileOutputStream);
            PowerMockito.whenNew(String.class).withAnyArguments().thenReturn(PACKAGE_HEADER, MCPU_HEADER, MCPU_FILES, VCPU_HEADER, VCPU_FILES);
            PowerMockito.when(fileInputStream.available()).thenReturn(bytesInFile);
            PowerMockito.when(fileInputStream.getChannel()).thenReturn(fileInChannel);
            PowerMockito.when(fileOutputStream.getChannel()).thenReturn(fileOutChannel);
            PowerMockito.when(fileOutChannel.transferFrom(fileInChannel, 0L, 256L)).thenReturn(256L);
            PowerMockito.when(fileOutChannel.transferFrom(fileInChannel, 0L, 1632L)).thenReturn(1632L);
            PowerMockito.when(mSecurePackageHandler.decryptPackage(Matchers.anyString(), Matchers.anyString(), Matchers.anyString())).thenReturn(true);
            PowerMockito.when(mSecurePackageHandler.verifyData(Matchers.anyString(), Matchers.anyString(), Matchers.anyString())).thenReturn(true);

            PackageVersionInfo result = mPackageUnpacker.unpack();
            assertNotNull(result);
            assertEquals(Error.ERROR_OK, result.packageError);
        } catch (IOException ioException) {
            fail("unpack_ValidateTest(): IOException");
        } catch (Exception exception) {
            fail("unpack_ValidateTest(): Exception");
        }
    }

    @Test
    public void unpack_ErrorParsingPackageMembers() {
        int bytesInFile = PACKAGE_HEADER.length();
        FileInputStream fileInputStream = mock(FileInputStream.class);
        FileOutputStream fileOutputStream = mock(FileOutputStream.class);
        FileChannel fileInChannel = mock(FileChannel.class);
        FileChannel fileOutChannel = mock(FileChannel.class);
        try {
            PowerMockito.whenNew(FileInputStream.class).withAnyArguments().thenReturn(fileInputStream);
            PowerMockito.whenNew(FileOutputStream.class).withAnyArguments().thenReturn(fileOutputStream);
            PowerMockito.whenNew(String.class).withAnyArguments().thenReturn(PACKAGE_HEADER, MCPU_HEADER, MCPU_FILES, VCPU_HEADER, WRONG_VCPU_FILES);
            PowerMockito.when(fileInputStream.available()).thenReturn(bytesInFile);
            PowerMockito.when(fileInputStream.getChannel()).thenReturn(fileInChannel);
            PowerMockito.when(fileOutputStream.getChannel()).thenReturn(fileOutChannel);
            PowerMockito.when(fileOutChannel.transferFrom(fileInChannel, 0L, 256L)).thenReturn(256L);
            PowerMockito.when(fileOutChannel.transferFrom(fileInChannel, 0L, 1632L)).thenReturn(1632L);
            PowerMockito.when(mSecurePackageHandler.decryptPackage(Matchers.anyString(), Matchers.anyString(), Matchers.anyString())).thenReturn(true);
            PowerMockito.when(mSecurePackageHandler.verifyData(Matchers.anyString(), Matchers.anyString(), Matchers.anyString())).thenReturn(true);
            PackageVersionInfo result = mPackageUnpacker.unpack();
            assertNotNull(result);
            assertEquals(Error.ERROR_UNPACK_VCPU_FILELIST, result.packageError);
        } catch (IOException ioException) {
            fail("unpack_ValidateTest(): IOException");
        } catch (Exception exception) {
            fail("unpack_ValidateTest(): Exception");
        }
    }

    @Test
    public void unpack_ErrorUnpackVCPUHeader() {
        int bytesInFile = PACKAGE_HEADER.length();
        FileInputStream fileInputStream = mock(FileInputStream.class);
        FileOutputStream fileOutputStream = mock(FileOutputStream.class);
        FileChannel fileInChannel = mock(FileChannel.class);
        FileChannel fileOutChannel = mock(FileChannel.class);
        try {
            PowerMockito.whenNew(FileInputStream.class).withAnyArguments().thenReturn(fileInputStream);
            PowerMockito.whenNew(FileOutputStream.class).withAnyArguments().thenReturn(fileOutputStream);
            PowerMockito.whenNew(String.class).withAnyArguments().thenReturn(PACKAGE_HEADER, MCPU_HEADER, MCPU_FILES, WRONG_VCPU_HEADER, VCPU_FILES);
            PowerMockito.when(fileInputStream.available()).thenReturn(bytesInFile);
            PowerMockito.when(fileInputStream.getChannel()).thenReturn(fileInChannel);
            PowerMockito.when(fileOutputStream.getChannel()).thenReturn(fileOutChannel);
            PowerMockito.when(fileOutChannel.transferFrom(fileInChannel, 0L, 256L)).thenReturn(256L);
            PowerMockito.when(fileOutChannel.transferFrom(fileInChannel, 0L, 1632L)).thenReturn(1632L);
            PowerMockito.when(mSecurePackageHandler.decryptPackage(Matchers.anyString(), Matchers.anyString(), Matchers.anyString())).thenReturn(true);
            PowerMockito.when(mSecurePackageHandler.verifyData(Matchers.anyString(), Matchers.anyString(), Matchers.anyString())).thenReturn(true);
            PackageVersionInfo result = mPackageUnpacker.unpack(PackageUnpacker.MCPU_VCPU);
            assertNotNull(result);
            assertEquals(Error.ERROR_UNPACK_VCPU_HEADER, result.packageError);
        } catch (IOException ioException) {
            fail("unpack_ValidateTest(): IOException");
        } catch (Exception exception) {
            fail("unpack_ValidateTest(): Exception");
        }
    }

    @Test
    public void unpackMCPU_ErrorsReadingFromFile() {
        try {
            FileInputStream fileInputStream = mock(FileInputStream.class);
            PowerMockito.whenNew(FileInputStream.class).withArguments(FILENAME).thenReturn(fileInputStream);

            PackageVersionInfo result = mPackageUnpacker.unpack(PackageUnpacker.MCPU);
            assertNotNull(result);
            assertEquals(Error.ERROR_GENERAL_FILE_IO, result.packageError);
        } catch (IOException ioException) {
            fail("unpackMCPU_ErrorsReadingFromFile(): IOException");
        } catch (Exception exception) {
            fail("unpackMCPU_ErrorsReadingFromFile(): Exception");
        }
    }

    @Test
    public void unpackMCPU_WrongFileContent() {
        try {
            byte[] wrongData = "Wrong string".getBytes();
            int bytesInFile = wrongData.length;
            FileInputStream fileInputStream = mock(FileInputStream.class);
            PowerMockito.whenNew(FileInputStream.class).withArguments(FILENAME).thenReturn(fileInputStream);
            PowerMockito.when(fileInputStream.available()).thenReturn(bytesInFile);

            PackageVersionInfo result = mPackageUnpacker.unpack(PackageUnpacker.MCPU);
            assertNotNull(result);
            assertEquals(Error.ERROR_UNPACK_PACKAGE_HEADER, result.packageError);
        } catch (IOException ioException) {
            fail("unpackMCPU_WrongFileContent(): IOException");
        } catch (Exception exception) {
            fail("unpackMCPU_WrongFileContent(): Exception");
        }
    }

    @Test
    public void unpackMCPU_ErrorUnpackFWEK() {
        try {
            int bytesInFile = PACKAGE_HEADER.length();
            FileInputStream fileInputStream = mock(FileInputStream.class);
            FileOutputStream fileOutputStream = mock(FileOutputStream.class);
            FileChannel fileInChannel = mock(FileChannel.class);
            FileChannel fileOutChannel = mock(FileChannel.class);
            PowerMockito.whenNew(FileInputStream.class).withArguments(FILENAME).thenReturn(fileInputStream);
            PowerMockito.whenNew(FileOutputStream.class).withAnyArguments().thenReturn(fileOutputStream);
            PowerMockito.whenNew(String.class).withAnyArguments().thenReturn(PACKAGE_HEADER, MCPU_HEADER);
            PowerMockito.when(fileInputStream.available()).thenReturn(bytesInFile);
            PowerMockito.when(fileInputStream.getChannel()).thenReturn(fileInChannel);
            PowerMockito.when(fileOutputStream.getChannel()).thenReturn(fileOutChannel);
            PowerMockito.when(fileOutChannel.transferFrom(fileInChannel, 0L, 256L)).thenThrow(new IOException());

            PackageVersionInfo result = mPackageUnpacker.unpack(PackageUnpacker.MCPU);
            assertNotNull(result);
            assertEquals(Error.ERROR_UNPACK_FWEK, result.packageError);
        } catch (IOException ioException) {
            fail("unpackMCPU_ErrorUnpackFWEK(): IOException");
        } catch (Exception exception) {
            fail("unpackMCPU_ErrorUnpackFWEK(): Exception");
        }
    }

    @Test
    public void unpackMCPU_ValidateTest() {
        try {
            int bytesInFile = PACKAGE_HEADER.length();
            FileInputStream fileInputStream = mock(FileInputStream.class);
            FileOutputStream fileOutputStream = mock(FileOutputStream.class);
            FileChannel fileInChannel = mock(FileChannel.class);
            FileChannel fileOutChannel = mock(FileChannel.class);
            PowerMockito.whenNew(FileInputStream.class).withAnyArguments().thenReturn(fileInputStream);
            PowerMockito.whenNew(FileOutputStream.class).withAnyArguments().thenReturn(fileOutputStream);
            PowerMockito.whenNew(String.class).withAnyArguments().thenReturn(PACKAGE_HEADER, MCPU_HEADER, MCPU_FILES);
            PowerMockito.when(fileInputStream.available()).thenReturn(bytesInFile);
            PowerMockito.when(fileInputStream.getChannel()).thenReturn(fileInChannel);
            PowerMockito.when(fileOutputStream.getChannel()).thenReturn(fileOutChannel);
            PowerMockito.when(fileOutChannel.transferFrom(fileInChannel, 0L, 256L)).thenReturn(256L);
            PowerMockito.when(fileOutChannel.transferFrom(fileInChannel, 0L, 1632L)).thenReturn(1632L);
            PowerMockito.when(mSecurePackageHandler.decryptPackage(Matchers.anyString(), Matchers.anyString(), Matchers.anyString())).thenReturn(true);
            PowerMockito.when(mSecurePackageHandler.verifyData(Matchers.anyString(), Matchers.anyString(), Matchers.anyString())).thenReturn(true);

            PackageVersionInfo result = mPackageUnpacker.unpack(PackageUnpacker.MCPU);
            assertNotNull(result);
            assertEquals(Error.ERROR_OK, result.packageError);
        } catch (IOException ioException) {
            fail("unpackMCPU_ValidateTest(): IOException");
        } catch (Exception exception) {
            fail("unpackMCPU_ValidateTest(): Exception");
        }
    }

    @Test
    public void unpackVCPU_ErrorsReadingFromFile() {
        FileInputStream fileInputStream = mock(FileInputStream.class);

        try {
            PowerMockito.whenNew(FileInputStream.class).withArguments(FILENAME).thenReturn(fileInputStream);
            PackageVersionInfo result = mPackageUnpacker.unpack(PackageUnpacker.VCPU);
            assertNotNull(result);
            assertEquals(Error.ERROR_GENERAL_FILE_IO, result.packageError);
        } catch (IOException ioException) {
            fail("unpackMCPU_ErrorsReadingFromFile(): IOException");
        } catch (Exception exception) {
            fail("unpackMCPU_ErrorsReadingFromFile(): Exception");
        }
    }

    @Test
    public void unpackVCPU_WrongFileContent() {
        byte[] wrongData = "Wrong string".getBytes();
        int bytesInFile = wrongData.length;
        FileInputStream fileInputStream = mock(FileInputStream.class);

        try {
            PowerMockito.whenNew(FileInputStream.class).withArguments(FILENAME).thenReturn(fileInputStream);
            PowerMockito.when(fileInputStream.available()).thenReturn(bytesInFile);
            PackageVersionInfo result = mPackageUnpacker.unpack(PackageUnpacker.VCPU);
            assertNotNull(result);
            assertEquals(Error.ERROR_UNPACK_PACKAGE_HEADER, result.packageError);
        } catch (IOException ioException) {
            fail("unpackMCPU_WrongFileContent(): IOException");
        } catch (Exception exception) {
            fail("unpackMCPU_WrongFileContent(): Exception");
        }
    }

    @Test
    public void unpackVCPU_ErrorUnpackFWEK() {
        int bytesInFile = PACKAGE_HEADER.length();
        FileInputStream fileInputStream = mock(FileInputStream.class);
        FileOutputStream fileOutputStream = mock(FileOutputStream.class);
        FileChannel fileInChannel = mock(FileChannel.class);
        FileChannel fileOutChannel = mock(FileChannel.class);

        try {
            PowerMockito.whenNew(FileInputStream.class).withArguments(FILENAME).thenReturn(fileInputStream);
            PowerMockito.whenNew(FileOutputStream.class).withAnyArguments().thenReturn(fileOutputStream);
            PowerMockito.whenNew(String.class).withAnyArguments().thenReturn(PACKAGE_HEADER);
            PowerMockito.when(fileInputStream.available()).thenReturn(bytesInFile);
            PowerMockito.when(fileInputStream.getChannel()).thenReturn(fileInChannel);
            PowerMockito.when(fileOutputStream.getChannel()).thenReturn(fileOutChannel);
            PowerMockito.when(fileOutChannel.transferFrom(fileInChannel, 0L, 256L)).thenThrow(new IOException());
            PackageVersionInfo result = mPackageUnpacker.unpack(PackageUnpacker.VCPU);
            assertNotNull(result);
            assertEquals(Error.ERROR_UNPACK_FWEK, result.packageError);
        } catch (IOException ioException) {
            fail("unpackMCPU_ErrorUnpackFWEK(): IOException");
        } catch (Exception exception) {
            fail("unpackMCPU_ErrorUnpackFWEK(): Exception");
        }
    }

    @Test
    public void unpackVCPU_ErrorSecurityVCPUDecryption() {
        int bytesInFile = PACKAGE_HEADER.length();
        FileInputStream fileInputStream = mock(FileInputStream.class);
        FileOutputStream fileOutputStream = mock(FileOutputStream.class);
        FileChannel fileInChannel = mock(FileChannel.class);
        FileChannel fileOutChannel = mock(FileChannel.class);

        try {
            PowerMockito.whenNew(FileInputStream.class).withAnyArguments().thenReturn(fileInputStream);
            PowerMockito.whenNew(FileOutputStream.class).withAnyArguments().thenReturn(fileOutputStream);
            PowerMockito.whenNew(String.class).withAnyArguments().thenReturn(PACKAGE_HEADER, VCPU_HEADER, VCPU_FILES);
            PowerMockito.when(fileInputStream.available()).thenReturn(bytesInFile);
            PowerMockito.when(fileInputStream.getChannel()).thenReturn(fileInChannel);
            PowerMockito.when(fileOutputStream.getChannel()).thenReturn(fileOutChannel);
            PowerMockito.when(fileOutChannel.transferFrom(fileInChannel, 0L, 1632L)).thenThrow(new FileNotFoundException());
            PackageVersionInfo result = mPackageUnpacker.unpack(PackageUnpacker.VCPU);
            assertNotNull(result);
            assertEquals(Error.ERROR_SECURITY_VCPU_DECRYPTION, result.packageError);
        } catch (IOException ioException) {
            fail("unpackMCPU_ErrorSecurityVCPUDecryption(): IOException");
        } catch (Exception exception) {
            fail("unpackMCPU_ErrorSecurityVCPUDecryption(): Exception");
        }
    }

    @Test
    public void unpackVCPU_ErrorUnpackVCPUFileList() {
        int bytesInFile = PACKAGE_HEADER.length();
        String wrongString = "Wrong string";
        FileInputStream fileInputStream = mock(FileInputStream.class);
        FileOutputStream fileOutputStream = mock(FileOutputStream.class);
        FileChannel fileInChannel = mock(FileChannel.class);
        FileChannel fileOutChannel = mock(FileChannel.class);

        try {
            PowerMockito.whenNew(FileInputStream.class).withAnyArguments().thenReturn(fileInputStream);
            PowerMockito.whenNew(FileOutputStream.class).withAnyArguments().thenReturn(fileOutputStream);
            PowerMockito.whenNew(String.class).withAnyArguments().thenReturn(PACKAGE_HEADER, VCPU_HEADER, wrongString);
            PowerMockito.when(fileInputStream.available()).thenReturn(bytesInFile);
            PowerMockito.when(fileInputStream.getChannel()).thenReturn(fileInChannel);
            PowerMockito.when(fileOutputStream.getChannel()).thenReturn(fileOutChannel);
            PowerMockito.when(mSecurePackageHandler.decryptPackage(Matchers.anyString(), Matchers.anyString(), Matchers.anyString())).thenReturn(true);
            PowerMockito.when(mSecurePackageHandler.verifyData(Matchers.anyString(), Matchers.anyString(), Matchers.anyString())).thenReturn(true);
            PackageVersionInfo result = mPackageUnpacker.unpack(PackageUnpacker.VCPU);
            assertNotNull(result);
            assertEquals(Error.ERROR_UNPACK_VCPU_FILELIST, result.packageError);
        } catch (IOException ioException) {
            fail("unpackMCPU_ErrorSecurityVCPUDecryption(): IOException");
        } catch (Exception exception) {
            fail("unpackMCPU_ErrorSecurityVCPUDecryption(): Exception");
        }
    }

    @Test
    public void unpackVCPU_ValidateTest() {
        int bytesInFile = PACKAGE_HEADER.length();
        FileInputStream fileInputStream = mock(FileInputStream.class);
        FileOutputStream fileOutputStream = mock(FileOutputStream.class);
        FileChannel fileInChannel = mock(FileChannel.class);
        FileChannel fileOutChannel = mock(FileChannel.class);

        try {
            PowerMockito.whenNew(FileInputStream.class).withAnyArguments().thenReturn(fileInputStream);
            PowerMockito.whenNew(FileOutputStream.class).withAnyArguments().thenReturn(fileOutputStream);
            PowerMockito.whenNew(String.class).withAnyArguments().thenReturn(PACKAGE_HEADER, VCPU_HEADER, VCPU_FILES);
            PowerMockito.when(fileInputStream.available()).thenReturn(bytesInFile);
            PowerMockito.when(fileInputStream.getChannel()).thenReturn(fileInChannel);
            PowerMockito.when(fileOutputStream.getChannel()).thenReturn(fileOutChannel);
            PowerMockito.when(fileOutChannel.transferFrom(fileInChannel, 0L, 256L)).thenReturn(256L);
            PowerMockito.when(fileOutChannel.transferFrom(fileInChannel, 0L, 1632L)).thenReturn(1632L);
            PowerMockito.when(mSecurePackageHandler.decryptPackage(Matchers.anyString(), Matchers.anyString(), Matchers.anyString())).thenReturn(true);
            PowerMockito.when(mSecurePackageHandler.verifyData(Matchers.anyString(), Matchers.anyString(), Matchers.anyString())).thenReturn(true);

            PackageVersionInfo result = mPackageUnpacker.unpack(PackageUnpacker.VCPU);
            assertNotNull(result);
            assertEquals(Error.ERROR_OK, result.packageError);
        } catch (IOException ioException) {
            fail("unpackVCPU_ValidateTest(): IOException");
        } catch (Exception exception) {
            fail("unpackVCPU_ValidateTest(): Exception - can't mock FileInputStream class");
        }
    }
}
