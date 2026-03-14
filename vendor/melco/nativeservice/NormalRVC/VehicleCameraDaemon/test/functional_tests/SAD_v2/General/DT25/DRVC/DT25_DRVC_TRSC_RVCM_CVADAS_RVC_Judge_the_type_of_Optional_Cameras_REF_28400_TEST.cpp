/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DT25_DRVC_TRSC_RVCM_CVADAS_RVC_Judge_the_type_of_Optional_Cameras_REF_28400.h"

#include "NCDMain/CarLineBase.h"
#include "com/mitsubishielectric/ahu/normalrvc/ICameraOptionsManager.h"

#include <gtest/gtest.h>

namespace com::mitsubishielectric::ahu::normalrvc {
using namespace ::testing;
using ::android::binder::Status;

class DT25_DRVC_TRSC_RVCM_CVADAS_RVC_Judge_the_type_of_Optional_Cameras_REF_28400_TEST
    : public ::testing::TestWithParam<std::tuple<CamType, uint8_t>> {
protected:
    void TearDown() override { mJudgeOptionalCameras.stopSequence(); }
    enum { MAINCAMERATYPE = 0, OPTCAMERAPRESENCE };
    std::map<uint8_t, std::vector<int>> OPTION_CAMERA_CONFIG = {
        {OPTION_CAMERA_TYPE_PRESENT,
         {CameraOptionsManager::OPTION_CAMTYPE_AUX1, CameraOptionsManager::OPTION_CAMTYPE_AUX2}},
        {OPTION_CAMERA_TYPE_ABSENT,
         {CameraOptionsManager::OPTION_CAMTYPE_NONE, CameraOptionsManager::OPTION_CAMTYPE_NONE}}};

protected:
    DT25_DRVC_TRSC_RVCM_CVADAS_RVC_Judge_the_type_of_Optional_Cameras_REF_28400
        mJudgeOptionalCameras;
};

TEST_P(DT25_DRVC_TRSC_RVCM_CVADAS_RVC_Judge_the_type_of_Optional_Cameras_REF_28400_TEST, checkAUX)
{
    mJudgeOptionalCameras.setUpMainCameraType(std::get<MAINCAMERATYPE>(GetParam()));
    mJudgeOptionalCameras.setProxiAuxiliaryCamera(std::get<OPTCAMERAPRESENCE>(GetParam()));
    mJudgeOptionalCameras.setUpSuppression();
    mJudgeOptionalCameras.setUpSequence();
    mJudgeOptionalCameras.startSequence();
    mJudgeOptionalCameras.stopSequence();

    int cameraType{INormalRVCService::CAMTYPE_NOCAM};
    auto cameraService = getCameraService();
    ASSERT_NE(cameraService, nullptr);
    auto res = cameraService->getCameraType(&cameraType);
    EXPECT_EQ(res, Status::ok());
    EXPECT_EQ(cameraType, static_cast<int32_t>(std::get<MAINCAMERATYPE>(GetParam())));
    std::vector<uint8_t> optionalCameras;
    android::sp<ICameraOptionsManager> optionCamerasManager;
    res = cameraService->getICameraOptionsManager(&optionCamerasManager);
    EXPECT_EQ(res, Status::ok());
    optionCamerasManager->getCameraOptions(&optionalCameras);

    ASSERT_THAT(optionalCameras,
                ElementsAreArray(OPTION_CAMERA_CONFIG.at(std::get<OPTCAMERAPRESENCE>(GetParam()))));
}

INSTANTIATE_TEST_CASE_P(
    DT25_DRVC_TRSC_RVCM_CVADAS_RVC,
    DT25_DRVC_TRSC_RVCM_CVADAS_RVC_Judge_the_type_of_Optional_Cameras_REF_28400_TEST,
    testing::Combine(testing::Values(CamType::CT_DRVC, CamType::CT_TRSC_RVCM, CamType::CT_CVADAS),
                     testing::Values(OPTION_CAMERA_TYPE_PRESENT, OPTION_CAMERA_TYPE_ABSENT)));

}  // namespace com::mitsubishielectric::ahu::normalrvc
