/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "HDCC_SVC_Judge_the_type_of_Optional_Cameras_REF_21703.h"
#include "NCDMain/CarLineBase.h"

#include <gtest/gtest.h>

namespace com::mitsubishielectric::ahu::normalrvc {

using ::android::binder::Status;

class HDCC_SVC_Judge_the_type_of_Optional_Cameras_REF_21703_TEST
    : public testing::TestWithParam<VehicleLineIdSR22> {
public:
    void TearDown() override { mJudgeOptionalCameras.stopSequence(); }

protected:
    HDCC_SVC_Judge_the_type_of_Optional_Cameras_REF_21703 mJudgeOptionalCameras;
};

TEST_P(HDCC_SVC_Judge_the_type_of_Optional_Cameras_REF_21703_TEST, checkSVC_AUX_AUX)
{
    mJudgeOptionalCameras.setUpCarline(GetParam());
    mJudgeOptionalCameras.setProxiTGWMPresent(OPTION_CAMERA_TYPE_ABSENT);
    mJudgeOptionalCameras.setProxiAuxPresent(OPTION_CAMERA_TYPE_PRESENT);
    mJudgeOptionalCameras.setUpSequence();
    mJudgeOptionalCameras.startSequence();

    int cameraType{INormalRVCService::CAMTYPE_NOCAM};
    auto cameraService = getCameraService();
    ASSERT_NE(cameraService, nullptr);
    auto res = cameraService->getCameraType(&cameraType);
    EXPECT_EQ(res, Status::ok());
    EXPECT_EQ(cameraType, static_cast<int32_t>(CamType::CT_SVC));

    std::vector<uint8_t> optionalCameras;
    android::sp<ICameraOptionsManager> optionCamerasManager;
    res = cameraService->getICameraOptionsManager(&optionCamerasManager);
    EXPECT_EQ(res, Status::ok());
    optionCamerasManager->getCameraOptions(&optionalCameras);
    ASSERT_THAT(optionalCameras, testing::ElementsAre(CameraOptionsManager::OPTION_CAMTYPE_AUX1,
                                                      CameraOptionsManager::OPTION_CAMTYPE_AUX2));
}

TEST_P(HDCC_SVC_Judge_the_type_of_Optional_Cameras_REF_21703_TEST, checkSVC_Trailer_AUX)
{
    mJudgeOptionalCameras.setUpCarline(GetParam());
    mJudgeOptionalCameras.setProxiTGWMPresent(OPTION_CAMERA_TYPE_PRESENT);
    mJudgeOptionalCameras.setProxiAuxPresent(OPTION_CAMERA_TYPE_PRESENT);
    mJudgeOptionalCameras.setUpSequence();
    mJudgeOptionalCameras.startSequence();

    int cameraType{INormalRVCService::CAMTYPE_NOCAM};
    auto cameraService = getCameraService();
    ASSERT_NE(cameraService, nullptr);
    auto res = cameraService->getCameraType(&cameraType);
    EXPECT_EQ(res, Status::ok());
    EXPECT_EQ(cameraType, static_cast<int32_t>(CamType::CT_SVC));

    std::vector<uint8_t> optionalCameras;
    android::sp<ICameraOptionsManager> optionCamerasManager;
    res = cameraService->getICameraOptionsManager(&optionCamerasManager);
    EXPECT_EQ(res, Status::ok());
    optionCamerasManager->getCameraOptions(&optionalCameras);
    ASSERT_THAT(optionalCameras, testing::ElementsAre(CameraOptionsManager::OPTION_CAMTYPE_TRAILER,
                                                      CameraOptionsManager::OPTION_CAMTYPE_AUX2));
}

TEST_P(HDCC_SVC_Judge_the_type_of_Optional_Cameras_REF_21703_TEST, checkSVC_Trailer_None)
{
    mJudgeOptionalCameras.setUpCarline(GetParam());
    mJudgeOptionalCameras.setProxiTGWMPresent(OPTION_CAMERA_TYPE_PRESENT);
    mJudgeOptionalCameras.setProxiAuxPresent(OPTION_CAMERA_TYPE_ABSENT);
    mJudgeOptionalCameras.setUpSequence();
    mJudgeOptionalCameras.startSequence();

    int cameraType{INormalRVCService::CAMTYPE_NOCAM};
    auto cameraService = getCameraService();
    ASSERT_NE(cameraService, nullptr);
    auto res = cameraService->getCameraType(&cameraType);
    EXPECT_EQ(res, Status::ok());
    EXPECT_EQ(cameraType, static_cast<int32_t>(CamType::CT_SVC));

    std::vector<uint8_t> optionalCameras;
    android::sp<ICameraOptionsManager> optionCamerasManager;
    res = cameraService->getICameraOptionsManager(&optionCamerasManager);
    EXPECT_EQ(res, Status::ok());
    optionCamerasManager->getCameraOptions(&optionalCameras);
    ASSERT_THAT(optionalCameras, testing::ElementsAre(CameraOptionsManager::OPTION_CAMTYPE_TRAILER,
                                                      CameraOptionsManager::OPTION_CAMTYPE_NONE));
}

INSTANTIATE_TEST_SUITE_P(OptionalCameras,
                         HDCC_SVC_Judge_the_type_of_Optional_Cameras_REF_21703_TEST,
                         testing::Values(VehicleLineIdSR22::VL_DJ, VehicleLineIdSR22::VL_D2));

}  // namespace com::mitsubishielectric::ahu::normalrvc
