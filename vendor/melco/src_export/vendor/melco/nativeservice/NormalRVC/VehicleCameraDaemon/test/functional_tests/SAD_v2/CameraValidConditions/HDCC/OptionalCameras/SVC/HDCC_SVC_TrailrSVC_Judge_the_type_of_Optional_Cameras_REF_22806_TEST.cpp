/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "HDCC_SVC_TrailrSVC_Judge_the_type_of_Optional_Cameras_REF_22806.h"
#include "ConfigProvider/Config.h"
#include "NCDMain/CarLineBase.h"
#include "com/mitsubishielectric/ahu/normalrvc/ICameraOptionsManager.h"

#include <gtest/gtest.h>

namespace com::mitsubishielectric::ahu::normalrvc {

using namespace ::testing;
using ::android::binder::Status;

class HDCC_SVC_TrailrSVC_Judge_the_type_of_Optional_Cameras_REF_22806_TEST
    : public TestWithParam<VehicleLineIdSR22> {
public:
    void TearDown() override { mJudgeTypeOfOptionalCameras.stopSequence(); }

protected:
    HDCC_SVC_TrailrSVC_Judge_the_type_of_Optional_Cameras_REF_22806 mJudgeTypeOfOptionalCameras;
};

TEST_P(HDCC_SVC_TrailrSVC_Judge_the_type_of_Optional_Cameras_REF_22806_TEST,
       checkSVCTrailerAndAuxCamerasPresent)
{
    mJudgeTypeOfOptionalCameras.setUpCarline(GetParam());
    mJudgeTypeOfOptionalCameras.setProxiTGWMPresent(OPTION_CAMERA_TYPE_PRESENT);
    mJudgeTypeOfOptionalCameras.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mJudgeTypeOfOptionalCameras.setUpSequence();
    mJudgeTypeOfOptionalCameras.startSequence();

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

TEST_P(HDCC_SVC_TrailrSVC_Judge_the_type_of_Optional_Cameras_REF_22806_TEST,
       checkSVCTrailerCameraPresent)
{
    mJudgeTypeOfOptionalCameras.setUpCarline(GetParam());
    mJudgeTypeOfOptionalCameras.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_ABSENT);
    mJudgeTypeOfOptionalCameras.setProxiTGWMPresent(OPTION_CAMERA_TYPE_PRESENT);
    mJudgeTypeOfOptionalCameras.setUpSequence();
    mJudgeTypeOfOptionalCameras.startSequence();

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
    ASSERT_THAT(optionalCameras, ElementsAre(CameraOptionsManager::OPTION_CAMTYPE_TRAILER,
                                             CameraOptionsManager::OPTION_CAMTYPE_NONE));
}

TEST_P(HDCC_SVC_TrailrSVC_Judge_the_type_of_Optional_Cameras_REF_22806_TEST,
       checkSVCAuxCameraPresent)
{
    mJudgeTypeOfOptionalCameras.setUpCarline(GetParam());
    mJudgeTypeOfOptionalCameras.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mJudgeTypeOfOptionalCameras.setProxiTGWMPresent(OPTION_CAMERA_TYPE_ABSENT);
    mJudgeTypeOfOptionalCameras.setUpSequence();
    mJudgeTypeOfOptionalCameras.startSequence();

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
    ASSERT_THAT(optionalCameras, ElementsAre(CameraOptionsManager::OPTION_CAMTYPE_AUX1,
                                             CameraOptionsManager::OPTION_CAMTYPE_AUX2));
}

TEST_P(HDCC_SVC_TrailrSVC_Judge_the_type_of_Optional_Cameras_REF_22806_TEST,
       checkSVCNoneCameraPresent)
{
    mJudgeTypeOfOptionalCameras.setUpCarline(GetParam());
    mJudgeTypeOfOptionalCameras.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_ABSENT);
    mJudgeTypeOfOptionalCameras.setProxiTGWMPresent(OPTION_CAMERA_TYPE_ABSENT);
    mJudgeTypeOfOptionalCameras.setUpSequence();
    mJudgeTypeOfOptionalCameras.startSequence();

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
    ASSERT_THAT(optionalCameras, ElementsAre(CameraOptionsManager::OPTION_CAMTYPE_NONE,
                                             CameraOptionsManager::OPTION_CAMTYPE_NONE));
}

INSTANTIATE_TEST_SUITE_P(OptionalCameras,
                         HDCC_SVC_TrailrSVC_Judge_the_type_of_Optional_Cameras_REF_22806_TEST,
                         Values(VehicleLineIdSR22::VL_DJ, VehicleLineIdSR22::VL_D2));

}  // namespace com::mitsubishielectric::ahu::normalrvc
