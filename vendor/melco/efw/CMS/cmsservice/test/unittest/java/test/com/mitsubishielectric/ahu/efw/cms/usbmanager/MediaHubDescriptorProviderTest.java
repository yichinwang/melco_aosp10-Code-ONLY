/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.usbmanager;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;

import android.content.res.AssetManager;

import com.mitsubishielectric.ahu.efw.cms.ICmsContext;
import com.mitsubishielectric.ahu.efw.cms.service.IVehicleInfoProvider;
import com.mitsubishielectric.ahu.efw.cms.service.VehicleLine;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubDescriptor;
import com.mitsubishielectric.ahu.efw.lib.common.Error;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;

import junit.framework.TestCase;

import org.mockito.Mockito;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.stream.Collectors;

public class MediaHubDescriptorProviderTest extends TestCase {

    private ICmsContext mContext = Mockito.mock(ICmsContext.class);
    private IVehicleInfoProvider mVehicleInfoProvider = Mockito.mock(IVehicleInfoProvider.class);

    private MediaHubDescriptorProvider mProvider = new MediaHubDescriptorProvider(mContext);

    public void testGetDescriptors() {
        mockVehicleLine((byte) 0x35, "Toro", (byte) 0xFF);
        mProvider.setMediaHubId(10646, 279);
        List<InternalMHDescriptor> descriptors = mProvider.getMediaHubDescriptors();
        assertNotNull(descriptors);
        assertEquals(3, descriptors.size());
    }

    public void testGetDescriptorsWithIncorrectModel() {
        mockVehicleLine((byte) 0x69, "Toro", (byte) 0xFF);
        mProvider.setMediaHubId(10646, 279);
        List<InternalMHDescriptor> descriptors = mProvider.getMediaHubDescriptors();
        assertNotNull(descriptors);
        assertEquals(1, descriptors.size());
    }

    public void testMediahubDescriptorsIfVehicleConfigNull() {
        Mockito.doAnswer(i -> null).when(mContext).getMelcoService(
                eq(VehicleConfigManager.class));

        mProvider.setMediaHubId(10646, 279);
        List<InternalMHDescriptor> descriptors = mProvider.getMediaHubDescriptors();
        assertNotNull(descriptors);
        assertEquals(1, descriptors.size());

        MediaHubDescriptor descriptor = descriptors.get(0).getDescriptor();
        assertEquals(MediaHubDescriptor.Location.FRONT, descriptor.getLocation());
        assertEquals(MediaHubDescriptor.Usb.USB1, descriptor.getUsb());
    }

    public void testVehicleReadError() {
        VehicleConfigManager vcMng = mock(VehicleConfigManager.class);
        doAnswer(i -> vcMng).when(mContext).getMelcoService(VehicleConfigManager.class);
        Mockito.when(vcMng.getByte(eq("PROXI_VEHICLE_LINE_CONFIGURATION"), any())).then(i -> {
            VCByte b = i.getArgument(1);
            b.value = 102; // strada
            return Error.ERR_FAILED;
        });

        mProvider.setMediaHubId(10646, 279);
        List<MediaHubDescriptor> descriptors = mProvider.getMediaHubDescriptors()
                .stream()
                .map(InternalMHDescriptor::getDescriptor)
                .collect(Collectors.toList());
        assertNotNull(descriptors);
        assertEquals(1, descriptors.size());
    }

    public void testIncorrectDescriptors() throws IOException {
        mockServices("/media-hub-descriptor/incorrect-media-hub-descriptors");

        mProvider.setMediaHubId(10646, 279);
        assertEquals(0, mProvider.getMediaHubDescriptors().size());
    }

    public void testIncorrectDescriptorMissingElement() throws IOException {
        mockServices("/media-hub-descriptor/incorrect-media-hub-descriptor-missing-element");

        mProvider.setMediaHubId(10646, 279);
        assertEquals(0, mProvider.getMediaHubDescriptors().size());
    }

    public void testIncorrectDescriptorEmptyElement() throws IOException {
        mockServices("/media-hub-descriptor/incorrect-media-hub-descriptor-empty-element");

        mProvider.setMediaHubId(10646, 279);
        assertEquals(0, mProvider.getMediaHubDescriptors().size());
    }

    public void testGetMediaHubDescriptors500Bev() {
        mockVehicleLine((byte) 0x69, "", (byte) 0xFF);
        int bev500Vid = 1060;
        int bev500Pid = 18706;
        mProvider.setMediaHubId(bev500Vid, bev500Pid);
        assertEquals(2, mProvider.getMediaHubDescriptors().size());
    }

    public void testGetMediaHubDescriptorsToro() {
        mockVehicleLine((byte) 0x35, "Toro", (byte) 0xFF);
        int toroVid = 10646;
        int toroPid = 279;
        mProvider.setMediaHubId(toroVid, toroPid);
        assertEquals(3, mProvider.getMediaHubDescriptors().size());
    }

    public void testGetMediaHubDescriptorsToroWithToroMcaMediaHub() {
        mockVehicleLine((byte) 0x35, "Toro", (byte) 0xFF);
        int toroMcaVid = 10646;
        int toroMcaPid = 334;
        mProvider.setMediaHubId(toroMcaVid, toroMcaPid);
        assertEquals(3, mProvider.getMediaHubDescriptors().size());
    }

    public void testGetMediaHubDescriptorsCompass() {
        mockVehicleLine((byte) 0x62, "", (byte) 0xFF);
        int compassVid = 10646;
        int compassPid = 334;
        mProvider.setMediaHubId(compassVid, compassPid);
        assertEquals(3, mProvider.getMediaHubDescriptors().size());
    }

    public void testGetMediaHubDescriptorsCheroke() {
        mockVehicleLine((byte) 0x65, "", (byte) 0xFF);
        int gCherokeVid = 1060;
        int gCherokePid = 18710;
        mProvider.setMediaHubId(gCherokeVid, gCherokePid);
        assertEquals(5, mProvider.getMediaHubDescriptors().size());
    }

    public void testGetMediaHubDescriptorsStrada() {
        mockVehicleLine((byte) 0x66, "", (byte) 0xFF);
        int stradaVid = 10646;
        int stradaPid = 279;
        mProvider.setMediaHubId(stradaVid, stradaPid);
        assertEquals(3, mProvider.getMediaHubDescriptors().size());
    }

    public void testGetMediaHubDescriptorsStradaWithToroMcaMediaHub() {
        mockVehicleLine((byte) 0x66, "", (byte) 0xFF);
        int toroMcaVid = 10646;
        int toroMcaPid = 279;
        mProvider.setMediaHubId(toroMcaVid, toroMcaPid);
        assertEquals(3, mProvider.getMediaHubDescriptors().size());
    }

    public void testGetMediaHubDescriptorsTipo() {
        mockVehicleLine((byte) 0x5A, "", (byte) 0xFF);
        int tipoVid = 1060;
        int tipoPid = 18706;
        mProvider.setMediaHubId(tipoVid, tipoPid);
        assertEquals(2, mProvider.getMediaHubDescriptors().size());
    }

    public void testGetMediaHubDescriptorsDucato() {
        mockVehicleLine((byte) 0x71, "", (byte) 0xFF);
        int ducatoVid = 1060;
        int ducatoPid = 18706;
        mProvider.setMediaHubId(ducatoVid, ducatoPid);
        assertEquals(2, mProvider.getMediaHubDescriptors().size());
    }

    public void testGetMediaHubDescriptorsMobi() {
        mockVehicleLine((byte) 0x5C, "", (byte) 0xFF);
        int mobiVid = 10646;
        int mobiPid = 279;
        mProvider.setMediaHubId(mobiVid, mobiPid);
        assertEquals(3, mProvider.getMediaHubDescriptors().size());
    }

    public void testGetMediaHubDescriptorsRenegade() {
        mockVehicleLine((byte) 0x58, "", (byte) 0xFF);
        int renegadeVid = 10646;
        int renegadePid = 279;
        mProvider.setMediaHubId(renegadeVid, renegadePid);
        assertEquals(3, mProvider.getMediaHubDescriptors().size());
    }

    public void testGetMediaHubDescriptorsRenegadeWithToroMcaMediaHub() {
        mockVehicleLine((byte) 0x58, "", (byte) 0xFF);
        int toroMcaVid = 10646;
        int toroMcaPid = 334;
        mProvider.setMediaHubId(toroMcaVid, toroMcaPid);
        assertEquals(3, mProvider.getMediaHubDescriptors().size());
    }

    public void testGetMediaHubDescriptorsToroMca() {
        mockVehicleLine((byte) 0x35, "Toro MCA", (byte) 0xFF);
        int toroMcaVid = 10646;
        int toroMcaPid = 334;
        mProvider.setMediaHubId(toroMcaVid, toroMcaPid);
        assertEquals(3, mProvider.getMediaHubDescriptors().size());
    }

    public void testGetMediaHubDescriptorsToroMcaWithToroMediaHub() {
        mockVehicleLine((byte) 0x35, "Toro MCA", (byte) 0xFF);
        int toroVid = 10646;
        int toroPid = 279;
        mProvider.setMediaHubId(toroVid, toroPid);
        assertEquals(3, mProvider.getMediaHubDescriptors().size());
    }

    public void testGetMediaHubDescriptorsB_UvWithToroHub() {
        mockVehicleLine((byte) 0x67, "", (byte) 0xFF);
        int toroVid = 10646;
        int toroPid = 279;
        mProvider.setMediaHubId(toroVid, toroPid);
        assertEquals(3, mProvider.getMediaHubDescriptors().size());
    }

    public void testGetMediaHubDescriptorsB_UvWithToroMcaHub() {
        mockVehicleLine((byte) 0x67, "", (byte) 0xFF);
        int toroMcaVid = 10646;
        int toroMcaPid = 334;
        mProvider.setMediaHubId(toroMcaVid, toroMcaPid);
        assertEquals(3, mProvider.getMediaHubDescriptors().size());
    }

    public void testGetMediaHubDescriptorsD_UvWithToroHub() {
        mockVehicleLine((byte) 0x6E, "", (byte) 0xFF);
        int toroVid = 10646;
        int toroPid = 279;
        mProvider.setMediaHubId(toroVid, toroPid);
        assertEquals(3, mProvider.getMediaHubDescriptors().size());
    }

    public void testGetMediaHubDescriptorsD_UvWithToroMcaHub() {
        mockVehicleLine((byte) 0x6E, "", (byte) 0xFF);
        int toroMcaVid = 10646;
        int toroMcaPid = 334;
        mProvider.setMediaHubId(toroMcaVid, toroMcaPid);
        assertEquals(3, mProvider.getMediaHubDescriptors().size());
    }

    public void testGetMediaHubDescriptorsRAM1500_25DT() {
        mockVehicleLine((byte) 0x7C, "DT", (byte) 0xFF);
        int ram150025dtVid = 1060;
        int ram150025Pid = 18710;
        mProvider.setMediaHubId(ram150025dtVid, ram150025Pid);
        List<InternalMHDescriptor> res = mProvider.getMediaHubDescriptors();
        assertEquals(5, res.size());
    }

    public void testGetMediaHubDescriptorsRAM_3500_25HDCC() {
        mockVehicleLine((byte) 0x7C, "DT", (byte) 0x82);
        int ram150025dtVid = 1060;
        int ram150025Pid = 18710;
        mProvider.setMediaHubId(ram150025dtVid, ram150025Pid);
        List<InternalMHDescriptor> res = mProvider.getMediaHubDescriptors();
        assertEquals(5, res.size());
    }

    public void testGetMediaHubDescriptorsWithIncorrectPid() {
        mockVehicleLine((byte) 0x35, "Toro MCA", (byte) 0xFF);
        int toroMcaVid = 10646;
        int toroMcaPid = 444444;
        mProvider.setMediaHubId(toroMcaVid, toroMcaPid);
        assertEquals(1, mProvider.getMediaHubDescriptors().size());
    }

    private void mockServices(String s) throws IOException {
        doAnswer(i -> VehicleLine.JEEP_GRAND_CHEROKEE).when(mVehicleInfoProvider).getVehicleLine();

        AssetManager am = mock(AssetManager.class);
        doAnswer(i -> am).when(mContext).getAndroidService(eq(AssetManager.class));
        InputStream mediaHubDescrStream = UsbManagerImplTest.class
                .getResourceAsStream(s);
        doAnswer(i -> mediaHubDescrStream).when(am).open(anyString());
    }

    private void mockVehicleLine(byte line, String model, byte config) {
        IVehicleInfoProvider vcm = mock(IVehicleInfoProvider.class);
        doAnswer(i -> vcm).when(mContext).getMelcoService(eq(IVehicleInfoProvider.class));
        doAnswer(i -> VehicleLine.findValueBy(line, model, config))
                .when(vcm)
                .getVehicleLine();
    }

    @Override
    protected void setUp() throws Exception {
        mockServices("/media-hub-descriptor/media-hub-descriptors");
        doAnswer(i -> mVehicleInfoProvider)
                .when(mContext)
                .getMelcoService(eq(IVehicleInfoProvider.class));
        doAnswer(i -> VehicleLine.JEEP_GRAND_CHEROKEE).when(mVehicleInfoProvider).getVehicleLine();
    }
}
