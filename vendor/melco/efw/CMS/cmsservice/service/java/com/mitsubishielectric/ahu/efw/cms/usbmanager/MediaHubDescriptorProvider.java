/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.usbmanager;

import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.MEDIA_HUB_DESCRIPTOR_PROVIDER;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.MediaHubDescriptorProviderEnum.LOAD_DESCRIPTORS;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.MediaHubDescriptorProviderEnum.SET_MEDIA_HUB_ID;

import android.support.annotation.NonNull;
import com.mitsubishielectric.ahu.efw.cms.ICmsContext;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import com.mitsubishielectric.ahu.efw.cms.service.IVehicleInfoProvider;
import com.mitsubishielectric.ahu.efw.cms.service.VehicleLine;
import com.mitsubishielectric.ahu.efw.cms.statemachine.TableValidationException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class MediaHubDescriptorProvider {

    public static final int INVALID_MEDIAHUB_ID = -1;

    private static final LogdogCMS mLog = new LogdogCMSImpl(MEDIA_HUB_DESCRIPTOR_PROVIDER);
    private final ICmsContext mContext;
    private final List<InternalMHDescriptor> mDescriptors = new ArrayList<>();
    private final List<InternalMHDescriptor> mAllDescriptors = new ArrayList<>();

    private int mMediaHubVid = INVALID_MEDIAHUB_ID;
    private int mMediaHubPid = INVALID_MEDIAHUB_ID;

    public MediaHubDescriptorProvider(@NonNull ICmsContext context) {
        mContext = context;
    }

    public boolean isMediaHubDetected() {
        return mMediaHubPid != INVALID_MEDIAHUB_ID && mMediaHubVid != INVALID_MEDIAHUB_ID;
    }

    @NonNull
    public MediaHubType getMediaHubType() {
        return MediaHubType.getHubType(mMediaHubVid);
    }

    public synchronized void setMediaHubId(int vid, int pid) {
        mLog.m(SET_MEDIA_HUB_ID, "vid: " + vid + ", pid: " + pid);
        mMediaHubVid = vid;
        mMediaHubPid = pid;
        mDescriptors.clear();
    }

    @NonNull
    public synchronized List<InternalMHDescriptor> getMediaHubDescriptors() {
        List<InternalMHDescriptor> result;

        if (mDescriptors.isEmpty()) {
            VehicleLine line =
                    mContext.getMelcoService(IVehicleInfoProvider.class).getVehicleLine();

            List<InternalMHDescriptor> all = getAllMediaHubDescriptors();
            result =
                    all.stream()
                            .filter(
                                    d ->
                                            line == d.getVehicleLine()
                                                    || VehicleLine.DEFAULT == d.getVehicleLine())
                            .filter(
                                    d ->
                                            d.getVid() == INVALID_MEDIAHUB_ID
                                                    || d.getVid() == mMediaHubVid)
                            .filter(
                                    d ->
                                            d.getPid() == INVALID_MEDIAHUB_ID
                                                    || d.getPid() == mMediaHubPid)
                            .collect(Collectors.toList());

            if (line != VehicleLine.DEFAULT) {
                mDescriptors.addAll(result);
            }
        } else {
            result = new ArrayList<>(mDescriptors);
        }

        return result;
    }

    @NonNull
    public List<InternalMHDescriptor> getAllMediaHubDescriptors() {
        synchronized (mAllDescriptors) {
            if (mAllDescriptors.isEmpty()) {
                mAllDescriptors.addAll(loadDescriptors(mContext));
            }
        }
        return new ArrayList<>(mAllDescriptors);
    }

    @NonNull
    private List<InternalMHDescriptor> loadDescriptors(@NonNull ICmsContext ctx) {
        List<InternalMHDescriptor> result = Collections.emptyList();
        try {
            MHDescriptorReader reader = new MHDescriptorReader(ctx);
            result = reader.readTable();
        } catch (IOException | TableValidationException e) {
            mLog.w(LOAD_DESCRIPTORS, e);
        }
        return result;
    }
}
