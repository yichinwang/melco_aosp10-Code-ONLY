package com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient;

import static org.junit.Assert.assertNotEquals;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import android.os.Parcel;
import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import junit.framework.TestCase;
import org.junit.runner.RunWith;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({FileUtils.class, Pattern.class})
public class NetworkDeviceInformationTest extends TestCase {

    public void testConstructorException() {
        boolean exceptionFlag = false;
        try {
            NetworkDeviceInformation info = new NetworkDeviceInformation(null);
        } catch (IllegalArgumentException e) {
            exceptionFlag = true;
        }
        assertTrue(exceptionFlag);
    }

    public void testConstructorIfaceNotExists() {
        NetworkDeviceInformation deviceInformation = new NetworkDeviceInformation("test");
        assertEquals("", deviceInformation.getIfname());
        assertEquals(-1, deviceInformation.getDeviceId());
        assertEquals(-1, deviceInformation.getVendorId());
    }

    public void testInitDeviceInfoWithGetIfnameVlanId() throws IOException {
        PowerMockito.mockStatic(FileUtils.class);
        when(FileUtils.exists(anyString())).thenReturn(true);
        when(FileUtils.getCanonicalPath(anyString())).thenReturn("path/eth");
        when(FileUtils.readStringValue(anyString())).thenReturn("");
        NetworkDeviceInformation deviceInformation = new NetworkDeviceInformation("iface.0");
        assertEquals("iface.0", deviceInformation.getIfname());
    }

    public void testInitDeviceInfoWithGetDetailedDevInfo() throws IOException {
        PowerMockito.mockStatic(FileUtils.class);
        when(FileUtils.exists(anyString())).thenReturn(true);
        when(FileUtils.readStringValue(anyString())).thenReturn("");
        when(FileUtils.getCanonicalPath(anyString()))
                .thenReturn(
                        "/sys/devices/pci0000:00/0000:00:14.0/usb0/2-1/2-1.1/2-1.1:1.0/net/iface.0");
        NetworkDeviceInformation deviceInformation = new NetworkDeviceInformation("iface.0");
        assertEquals("iface.0", deviceInformation.getIfname());
    }

    public void testInitDeviceInfoWithGetCanonicalPathFailed() throws IOException {
        Matcher matcherMock = mock(Matcher.class);
        when(matcherMock.find()).thenReturn(true);
        when(matcherMock.group(anyInt())).thenReturn("123");
        Pattern patternMock = mock(Pattern.class);
        when(patternMock.matcher(anyString())).thenReturn(matcherMock);

        PowerMockito.mockStatic(Pattern.class);
        when(Pattern.compile(anyString())).thenReturn(patternMock);

        PowerMockito.mockStatic(FileUtils.class);
        when(FileUtils.exists(anyString())).thenReturn(true);
        when(FileUtils.getCanonicalPath(anyString())).thenThrow(IOException.class);
        when(FileUtils.readIntFromFile(anyString(), anyInt())).thenReturn(-1);
        NetworkDeviceInformation deviceInformation = new NetworkDeviceInformation("test");

        assertEquals("test", deviceInformation.getIfname());
        assertEquals(-1, deviceInformation.getVendorId());
        assertEquals(-1, deviceInformation.getDeviceId());
    }

    public void testDeviceInfoAsParcelable() {
        Parcel parcel = mock(Parcel.class);
        NetworkDeviceInformation deviceInformation = new NetworkDeviceInformation("test");
        doNothing().when(parcel).writeString(anyString());
        doNothing().when(parcel).writeInt(anyInt());
        deviceInformation.writeToParcel(parcel, 1);
        when(parcel.readString()).thenReturn("123");
        when(parcel.readInt()).thenReturn(123);

        deviceInformation = NetworkDeviceInformation.CREATOR.createFromParcel(parcel);
        assertEquals(123, deviceInformation.getDeviceId());
        assertEquals(5, NetworkDeviceInformation.CREATOR.newArray(5).length);
        assertEquals(0, deviceInformation.describeContents());
    }

    public void testGetIfacePath() throws IOException {
        PowerMockito.mockStatic(FileUtils.class);
        when(FileUtils.exists(anyString())).thenReturn(true);
        when(FileUtils.getCanonicalPath(anyString())).thenReturn("path/eth");
        when(FileUtils.readStringValue(anyString())).thenReturn("");
        NetworkDeviceInformation deviceInformation = new NetworkDeviceInformation("iface.0");
        assertEquals("path/eth", deviceInformation.getIfacePath());
    }

    public void testEquals() throws IOException {
        NetworkDeviceInformation[] info = generateInfo();

        assertEquals(info[0], info[0]);
        assertEquals(info[0], info[1]);
        assertNotEquals(info[0], info[2]);
        assertNotEquals(info[0], info[3]);
        assertNotEquals(null, info[0]);
        assertNotEquals("", info[0]);
    }

    public void testHashCode() throws IOException {
        NetworkDeviceInformation[] info = generateInfo();

        assertEquals(info[0].hashCode(), info[0].hashCode());
        assertEquals(info[0].hashCode(), info[1].hashCode());
        assertNotEquals(info[0].hashCode(), info[2].hashCode());
        assertNotEquals(info[0].hashCode(), info[3].hashCode());
    }

    private NetworkDeviceInformation[] generateInfo() throws IOException {
        String[] str = new String[] {""};

        PowerMockito.mockStatic(FileUtils.class);
        when(FileUtils.exists(anyString())).thenReturn(true);
        when(FileUtils.getCanonicalPath(anyString())).thenAnswer(i -> "path/" + i.getArgument(0));
        when(FileUtils.readStringValue(anyString())).thenAnswer(i -> str[0]);

        NetworkDeviceInformation[] info = new NetworkDeviceInformation[4];

        info[0] = new NetworkDeviceInformation("iface0");
        info[1] = new NetworkDeviceInformation("iface0");
        // Create info with same iface but different data
        str[0] = " ";
        info[2] = new NetworkDeviceInformation("iface0");
        info[3] = new NetworkDeviceInformation("iface1");

        return info;
    }
}
