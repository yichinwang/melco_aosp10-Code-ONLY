/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.usbmanager;

import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.MHDESCRIPTOR_READER;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.MHDescriptorReaderEnum.OPEN_DEFAULT_STREAM;

import android.content.res.AssetManager;
import android.support.annotation.NonNull;
import com.mitsubishielectric.ahu.efw.cms.CmsUtils;
import com.mitsubishielectric.ahu.efw.cms.ICmsContext;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import com.mitsubishielectric.ahu.efw.cms.service.VehicleLine;
import com.mitsubishielectric.ahu.efw.cms.statemachine.BaseCsvTableProvider;
import com.mitsubishielectric.ahu.efw.cms.statemachine.TableValidationException;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubDescriptor;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class MHDescriptorReader extends BaseCsvTableProvider {
    private static final LogdogCMS mLog = new LogdogCMSImpl(MHDESCRIPTOR_READER);
    public static final String FILE_NAME = "media-hub-descriptors";
    private static final int MEDIAHUB_COLUMN_NUM = 8;
    private static final String RUNTIME_DESCR_FILE_NAME = "/vendor/data/media-hub-descriptors";

    public MHDescriptorReader(@NonNull ICmsContext ctx) throws IOException {
        super(openDefaultStream(ctx));
    }

    @NonNull
    public List<InternalMHDescriptor> readTable() throws TableValidationException, IOException {
        String fileContent = getTableFromResources();
        String[] rows = fileContent.split(ROW_SEPARATOR);

        List<InternalMHDescriptor> codes = new ArrayList<>();
        for (int i = 1; i < rows.length; ++i) {
            codes.add(parseRow(rows[i]));
        }
        return codes;
    }

    @NonNull
    private InternalMHDescriptor parseRow(@NonNull String row) {
        String[] parts = row.split(COLUMN_SEPARATOR);
        if (parts.length < MEDIAHUB_COLUMN_NUM) {
            throw new TableValidationException(
                    "Row must have at least " + MEDIAHUB_COLUMN_NUM + " columns");
        }
        VehicleLine line = VehicleLine.valueOf(parts[0].trim());

        String pathEntryMatcher = checkPath(parts[1].trim());

        int vid = CmsUtils.getHexIntFromString(parts[2].trim(), -1);

        int pid = CmsUtils.getHexIntFromString(parts[3].trim(), -1);

        MediaHubDescriptor.Usb usb = MediaHubDescriptor.Usb.valueOf(parts[4].trim());

        MediaHubDescriptor.Location location = MediaHubDescriptor.Location.valueOf(parts[5].trim());

        MediaHubDescriptor.GroupMode groupMode =
                MediaHubDescriptor.GroupMode.valueOf(parts[6].trim());

        int port = checkPort(parts[7].trim());

        MediaHubDescriptor mhd =
                new MediaHubDescriptor(pathEntryMatcher, usb, location, groupMode, vid, pid, port);
        return new InternalMHDescriptor(line, pathEntryMatcher, mhd);
    }

    private int checkPort(@NonNull String port) {
        try {
            return Integer.parseInt(port);
        } catch (NumberFormatException e) {
            throw new TableValidationException("Port cannot be parsed: " + port);
        }
    }

    @NonNull
    private String checkPath(@NonNull String path) {
        if (path.isEmpty()) {
            throw new TableValidationException("Path cannot be empty");
        }
        return path;
    }

    @NonNull
    private static InputStream openDefaultStream(@NonNull ICmsContext ctx) throws IOException {
        InputStream result = null;
        File f = new File(RUNTIME_DESCR_FILE_NAME);
        if (f.exists()) {
            try {
                result = new FileInputStream(f);
            } catch (IOException e) {
                mLog.w(OPEN_DEFAULT_STREAM, e);
                result = null;
            }
        }
        if (result == null) {
            AssetManager am = ctx.getAndroidService(AssetManager.class);
            if (am != null) {
                result = am.open(FILE_NAME);
            } else {
                mLog.e(
                        OPEN_DEFAULT_STREAM,
                        "Can't open" + FILE_NAME + " because AssetManager is null!");
                throw new IOException("Can't open" + FILE_NAME + " because AssetManager is null!");
            }
        }
        return result;
    }
}
