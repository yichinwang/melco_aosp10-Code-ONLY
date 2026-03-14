/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.xml;

import java.util.List;

public class ReleaseNotes {
    private final String mSoftwarePackageRelease;
    private final List<ReleaseNote> mReleaseNotes;

    public ReleaseNotes(String softwarePackageRelease, List<ReleaseNote> releaseNotes) {
        mSoftwarePackageRelease = softwarePackageRelease;
        mReleaseNotes = releaseNotes;
    }

    public String getSoftwarePackageRelease() {
        return mSoftwarePackageRelease;
    }

    public List<ReleaseNote> getReleaseNotes() {
        return mReleaseNotes;
    }
}
