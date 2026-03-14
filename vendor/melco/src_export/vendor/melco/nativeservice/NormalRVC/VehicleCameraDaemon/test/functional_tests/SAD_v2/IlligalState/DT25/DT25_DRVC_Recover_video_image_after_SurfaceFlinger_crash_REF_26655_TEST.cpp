/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "DT25_DRVC_Recover_video_image_after_SurfaceFlinger_crash_REF_26655.h"

namespace com::mitsubishielectric::ahu::normalrvc {

TEST(DT25_DRVC_Recover_video_image_after_SurfaceFlinger_crash_REF_26655,
     generalTestCase_preview_AM_SurfaceInitilaized)
{
    DT25_DRVC_Recover_video_image_after_SurfaceFlinger_crash_REF_26655<
        DT25_DRVC_TRSC_RVCM_Activate_Camera_Screen_By_ShiftLeverPosition_REF_27502>
        test;

    test.setUpIgnition(EIgnition::RUN);
    test.setUpSurfaceInitialized(true);
    test.setUpMainCameraType(CamType::CT_DRVC);
    test.setUpSuppression();
    test.setUpSequence();
    test.startSequence();

    test.stopSequence();
}

TEST(DT25_DRVC_Recover_video_image_after_SurfaceFlinger_crash_REF_26655,
     generalTestCase_preview_MM_SurfaceInitilaized)
{
    DT25_DRVC_Recover_video_image_after_SurfaceFlinger_crash_REF_26655<
        DT25_DRVC_TRSC_RVCM_Activate_Camera_Image_By_Camera_Icon_REF_27571>
        test;

    test.setUpIgnition(EIgnition::RUN);
    test.setUpSurfaceInitialized(true);
    test.setUpMainCameraType(CamType::CT_DRVC);
    test.setUpSuppression();
    test.setUpSequence();
    test.startSequence();

    test.stopSequence();
}

TEST(DT25_DRVC_Recover_video_image_after_SurfaceFlinger_crash_REF_26655,
     generalTestCase_preview_AM_SurfaceUninitilaized)
{
    DT25_DRVC_Recover_video_image_after_SurfaceFlinger_crash_REF_26655<
        DT25_DRVC_TRSC_RVCM_Activate_Camera_Screen_By_ShiftLeverPosition_REF_27502>
        test;

    test.setUpIgnition(EIgnition::RUN);
    test.setUpSurfaceInitialized(false);
    test.setUpMainCameraType(CamType::CT_DRVC);
    test.setUpSuppression();
    test.setUpSequence();
    test.startSequence();

    test.stopSequence();
}

TEST(DT25_DRVC_Recover_video_image_after_SurfaceFlinger_crash_REF_26655,
     generalTestCase_preview_MM_SurfaceUninitilaized)
{
    DT25_DRVC_Recover_video_image_after_SurfaceFlinger_crash_REF_26655<
        DT25_DRVC_TRSC_RVCM_Activate_Camera_Image_By_Camera_Icon_REF_27571>
        test;

    test.setUpIgnition(EIgnition::RUN);
    test.setUpSurfaceInitialized(false);
    test.setUpMainCameraType(CamType::CT_DRVC);
    test.setUpSuppression();
    test.setUpSequence();
    test.startSequence();

    test.stopSequence();
}

}  // namespace com::mitsubishielectric::ahu::normalrvc
