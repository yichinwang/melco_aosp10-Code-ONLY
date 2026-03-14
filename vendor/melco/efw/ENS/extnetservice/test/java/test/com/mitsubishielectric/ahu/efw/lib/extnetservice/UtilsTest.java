package com.mitsubishielectric.ahu.efw.lib.extnetservice;

import static android.net.NetworkCapabilities.NET_CAPABILITY_INTERNET;
import static android.net.NetworkCapabilities.NET_CAPABILITY_TCU;
import static android.net.NetworkCapabilities.TRANSPORT_ETHERNET;
import static android.net.NetworkCapabilities.TRANSPORT_NCM;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Utils.packBits;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Utils.unpackBits;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.mockito.Mockito.when;

import android.net.NetworkCapabilities;
import android.os.ParcelUuid;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.IReader;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import junit.framework.TestCase;
import org.junit.rules.TemporaryFolder;

public class UtilsTest extends TestCase {

    private TemporaryFolder mTemporaryFolder = new TemporaryFolder();

    public void testGetParcelUuidNullParam() {
        Entity entity = mock(Entity.class);
        when(entity.getId()).thenReturn(null);
        assertNull(Utils.getParcelUuid(entity));
        ParcelUuid parcelUuid = new ParcelUuid(UUID.randomUUID());
        when(entity.getId()).thenReturn(parcelUuid);
        assertEquals(parcelUuid, Utils.getParcelUuid(entity));
    }

    public void testLoggingOnErrorResultCode() {
        Consumer<String> log = mock(Consumer.class);
        Utils.logIfNotOk(ResultCode.RC_OK.getCode(), log);
        Utils.logIfNotOk(ResultCode.RC_OK.getCode(), log, "prefix");
        verifyZeroInteractions(log);

        int code = ResultCode.RC_ERROR.getCode();
        Utils.logIfNotOk(code, log);
        Utils.logIfNotOk(code, log, "prefix");
        verify(log, times(1)).accept(ResultCode.getStringRepresentationFor(code));
    }

    public void testGetIntFromEntityExtraData() {
        Entity entity = mock(Entity.class);
        when(entity.getExtraData(anyString())).thenReturn(null);
        when(entity.getName()).thenReturn("name");
        assertEquals(-1, Utils.getIntFromEntityExtraData(entity, "string"));
        when(entity.getExtraData(anyString())).thenReturn("42");
        assertEquals(42, Utils.getIntFromEntityExtraData(entity, "string"));
    }

    public void testIsNull() {
        assertEquals("null", Utils.isNull(null));
        assertEquals("not null", Utils.isNull("not null"));
    }

    public void testShortenUuid() {
        ParcelUuid uuid = new ParcelUuid(new UUID(0, 0));
        assertEquals("0000..0000", Utils.shortenUuid(uuid));
        assertEquals("00..00000", Utils.shortenUuid(uuid, 2, 5));
        assertEquals(uuid.toString(), Utils.shortenUuid(uuid, 100, 100));

        List<ParcelUuid> uuidList = Arrays.asList(uuid, uuid);
        assertEquals("[0000..0000,0000..0000]", Utils.shortenUuidList(uuidList));
        assertEquals("null", Utils.shortenUuidList(null));
    }

    public void testShortedInstanceOutput() {
        assertEquals("null", Utils.shortenInstanceOutput(null));

        String str = "";
        String id = Integer.toHexString(System.identityHashCode(str));
        assertEquals("String@" + id, Utils.shortenInstanceOutput(str));

        class A {
            void f() {}
        }
        A obj1 = new A();
        id = Integer.toHexString(System.identityHashCode(obj1));
        assertEquals("A@" + id, Utils.shortenInstanceOutput(obj1));

        A obj2 =
                new A() {
                    void f() {}
                };
        id = Integer.toHexString(System.identityHashCode(obj2));
        assertEquals("UtilsTest$1@" + id, Utils.shortenInstanceOutput(obj2));
    }

    public void testIsEmpty() {
        assertEquals("null", Utils.isEmpty(null));
        assertEquals("empty", Utils.isEmpty(Collections.EMPTY_LIST));
        assertEquals("not empty", Utils.isEmpty(Collections.singletonList(null)));
    }

    public void testQuote() {
        assertEquals("\"null\"", Utils.quote(null));
    }

    public void testGetIntFromStr() {
        assertEquals(10, Utils.getIntFromStr("test", 10));
        assertEquals(42, Utils.getIntFromStr("42", 10));
        assertEquals(-1, Utils.getIntFromStr("test"));
        assertEquals(42, Utils.getIntFromStr("42"));

        assertEquals(10, Utils.getIntFromHexStr("test", 10));
        assertEquals(42, Utils.getIntFromHexStr("2a", 10));
        assertEquals(-1, Utils.getIntFromHexStr("test"));
        assertEquals(42, Utils.getIntFromHexStr("2a"));
    }

    public void testGetIntFromEntityExtraDataWithRadix() {
        Entity entity = mock(Entity.class);
        when(entity.getExtraData("int")).thenReturn("42");
        assertEquals(42, Utils.getIntFromEntityExtraDataWithRadix(entity, "int", 10));
        when(entity.getExtraData("int")).thenReturn(null);
        when(entity.getName()).thenReturn("name");
        assertEquals(-1, Utils.getIntFromEntityExtraDataWithRadix(entity, "int", 10));
    }

    public void testGetDecimalCapabilitiesString() {
        IReader readerCaps = mock(IReader.class);
        when(readerCaps.getAttributeValue(anyString())).thenReturn("");
        when(readerCaps.getAttributeValue("capabilities"))
                .thenReturn("NET_CAPABILITY_INTERNET NET_CAPABILITY_TCU");

        assertEquals(
                Long.toString((1L << NET_CAPABILITY_INTERNET) | (1L << NET_CAPABILITY_TCU)),
                Utils.getDecimalCapabilitiesString(readerCaps));
    }

    public void testGetDecimalCapabilityStringException() {
        IReader readerCaps = mock(IReader.class);
        when(readerCaps.getAttributeValue(anyString())).thenReturn("");
        when(readerCaps.getAttributeValue("capabilities"))
                .thenReturn("NET_CAPABILITY_INTERNET NOT_A_CAPABILITY");

        assertEquals(Long.toString(0), Utils.getDecimalCapabilitiesString(readerCaps));
    }

    public void testGetDecimalCapabilityStringEmptyString() {
        IReader readerCaps = mock(IReader.class);
        when(readerCaps.getAttributeValue(anyString())).thenReturn("");

        assertEquals("0", Utils.getDecimalCapabilitiesString(readerCaps));
    }

    public void testGetDecimalTransportString() {
        IReader readerTransport = mock(IReader.class);
        when(readerTransport.getAttributeValue(anyString())).thenReturn("");
        when(readerTransport.getAttributeValue("transport"))
                .thenReturn("TRANSPORT_ETHERNET TRANSPORT_NCM");

        assertEquals(
                Long.toString((1L << TRANSPORT_ETHERNET) | (1L << TRANSPORT_NCM)),
                Utils.getDecimalTransportString(readerTransport));
    }

    public void testGetDecimalTransportStringException() {
        IReader readerTransport = mock(IReader.class);
        when(readerTransport.getAttributeValue(anyString())).thenReturn("");
        when(readerTransport.getAttributeValue("transport"))
                .thenReturn("TRANSPORT_ETHERNET NOT_A_TRANSPORT");

        assertEquals(Long.toString(0), Utils.getDecimalTransportString(readerTransport));
    }

    public void testGetDecimalTransportStringEmptyString() {
        IReader readerTransport = mock(IReader.class);
        when(readerTransport.getAttributeValue(anyString())).thenReturn("");
        assertEquals("0", Utils.getDecimalTransportString(readerTransport));
    }

    public void testFileExists() throws IOException {
        String invalidPath = "path/to/file";
        assertFalse(Utils.fileExists(invalidPath));

        File folder = mTemporaryFolder.newFolder("testFolder");
        assertFalse(Utils.fileExists(folder.getPath()));

        File file = mTemporaryFolder.newFile("testFile");
        assertTrue(Utils.fileExists(file.getPath()));
    }

    public void testCreateNetworkCapabilities() {
        long capMask = (1L << NET_CAPABILITY_INTERNET) | (1L << NET_CAPABILITY_TCU);
        long transportMask = (1L << TRANSPORT_ETHERNET) | (1L << TRANSPORT_NCM);

        String capStr = Long.toString(capMask);
        String transportStr = Long.toString(transportMask);

        NetworkCapabilities caps = Utils.createNetworkCapabilities(capStr, transportStr);
        assertNotNull(caps);
        int[] capArray = caps.getCapabilities();
        int[] transportArray = caps.getTransportTypes();
        assertNotNull(capArray);
        assertNotNull(transportArray);

        long capMaskFromCaps = packBits(capArray);
        long transportMaskFromCaps = packBits(transportArray);
        assertEquals(capMask, (capMask & capMaskFromCaps));
        assertEquals(transportMask, (transportMask & transportMaskFromCaps));
    }

    public void testCreateNetworkCapabilitiesCapsTransportNull() {
        NetworkCapabilities caps = Utils.createNetworkCapabilities(null, null);
        assertNotNull(caps);
        NetworkCapabilities capsDefault = new NetworkCapabilities();
        assertEquals(packBits(caps.getCapabilities()), packBits(capsDefault.getCapabilities()));
        assertEquals(packBits(caps.getTransportTypes()), packBits(capsDefault.getTransportTypes()));
    }

    public void testCreateNetworkCapabilitiesCapsTransportException() {
        String notLong = "notLong";
        NetworkCapabilities caps = Utils.createNetworkCapabilities(notLong, notLong);
        assertNotNull(caps);
    }

    public void testPackBits() {
        int[] testArray = new int[] {12, 61};
        long testMask = (1L << NET_CAPABILITY_TCU) | (1L << NET_CAPABILITY_INTERNET);
        long packedMask = packBits(testArray);

        assertEquals(testMask, packedMask);
    }

    public void testUnpackBits() {
        int[] testArray = new int[] {12, 61};
        long testMask = (1L << NET_CAPABILITY_TCU) | (1L << NET_CAPABILITY_INTERNET);
        int[] resultArray = unpackBits(testMask);

        assertEquals(testArray.length, resultArray.length);

        for (int i = 0; i < resultArray.length; i++) {
            assertEquals(testArray[i], resultArray[i]);
        }
    }

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        mTemporaryFolder.create();
    }
}
