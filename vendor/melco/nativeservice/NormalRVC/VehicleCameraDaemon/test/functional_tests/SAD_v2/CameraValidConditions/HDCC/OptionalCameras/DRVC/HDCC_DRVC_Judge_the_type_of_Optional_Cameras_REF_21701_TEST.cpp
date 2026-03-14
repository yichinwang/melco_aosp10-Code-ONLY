/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "HDCC_DRVC_Judge_the_type_of_Optional_Cameras_REF_21701.h"
#include "ConfigProvider/Config.h"
#include "NCDMain/CarLineBase.h"
#include "com/mitsubishielectric/ahu/normalrvc/ICameraOptionsManager.h"

#include <gtest/gtest.h>

namespace com::mitsubishielectric::ahu::normalrvc {

using namespace ::testing;
using ::android::binder::Status;

class HDCC_DRVC_Judge_the_type_of_Optional_Cameras_REF_21701_TEST
    : public TestWithParam<VehicleLineIdSR22> {
protected:
    HDCC_DRVC_Judge_the_type_of_Optional_Cameras_REF_21701 mJudgeTypeOfOptionalCameras;
};

TEST_P(HDCC_DRVC_Judge_the_type_of_Optional_Cameras_REF_21701_TEST,
       checkDrvcChmslAndAuxCamerasPresent)
{
    mJudgeTypeOfOptionalCameras.setUpCarline(GetParam());
    mJudgeTypeOfOptionalCameras.setProxiChmslCamera(OPTION_CAMERA_TYPE_PRESENT);
    mJudgeTypeOfOptionalCameras.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mJudgeTypeOfOptionalCameras.setUpSequence();
    mJudgeTypeOfOptionalCameras.startSequence();

    int cameraType{INormalRVCService::CAMTYPE_NOCAM};
    auto cameraService = getCameraService();
    ASSERT_NE(cameraService, nullptr);
    auto res = cameraService->getCameraType(&cameraType);
    EXPECT_EQ(res, Status::ok());
    EXPECT_EQ(cameraType, static_cast<int32_t>(CamType::CT_DRVC));

    std::vector<uint8_t> optionalCameras;
    android::sp<ICameraOptionsManager> optionCamerasManager;
    res = cameraService->getICameraOptionsManager(&optionCamerasManager);
    EXPECT_EQ(res, Status::ok());
    optionCamerasManager->getCameraOptions(&optionalCameras);
    ASSERT_THAT(optionalCameras, ElementsAre(CameraOptionsManager::OPTION_CAMTYPE_AUX1,
                                             CameraOptionsManager::OPTION_CAMTYPE_CHMSL));

    mJudgeTypeOfOptionalCameras.stopSequence();
}

TEST_P(HDCC_DRVC_Judge_the_type_of_Optional_Cameras_REF_21701_TEST, checkDrvcChmslCameraPresent)
{
    mJudgeTypeOfOptionalCameras.setUpCarline(GetParam());
    mJudgeTypeOfOptionalCameras.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_ABSENT);
    mJudgeTypeOfOptionalCameras.setProxiChmslCamera(OPTION_CAMERA_TYPE_PRESENT);
    mJudgeTypeOfOptionalCameras.setUpSequence();
    mJudgeTypeOfOptionalCameras.startSequence();

    int cameraType{INormalRVCService::CAMTYPE_NOCAM};
    auto cameraService = getCameraService();
    ASSERT_NE(cameraService, nullptr);
    auto res = cameraService->getCameraType(&cameraType);
    EXPECT_EQ(res, Status::ok());
    EXPECT_EQ(cameraType, static_cast<int32_t>(CamType::CT_DRVC));

    std::vector<uint8_t> optionalCameras;
    android::sp<ICameraOptionsManager> optionCamerasManager;
    res = cameraService->getICameraOptionsManager(&optionCamerasManager);
    EXPECT_EQ(res, Status::ok());
    optionCamerasManager->getCameraOptions(&optionalCameras);
    ASSERT_THAT(optionalCameras, ElementsAre(CameraOptionsManager::OPTION_CAMTYPE_NONE,
                                             CameraOptionsManager::OPTION_CAMTYPE_CHMSL));

    mJudgeTypeOfOptionalCameras.stopSequence();
}

TEST_P(HDCC_DRVC_Judge_the_type_of_Optional_Cameras_REF_21701_TEST, checkDrvcAuxCameraPresent)
{
    mJudgeTypeOfOptionalCameras.setUpCarline(GetParam());
    mJudgeTypeOfOptionalCameras.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mJudgeTypeOfOptionalCameras.setProxiChmslCamera(OPTION_CAMERA_TYPE_ABSENT);
    mJudgeTypeOfOptionalCameras.setUpSequence();
    mJudgeTypeOfOptionalCameras.startSequence();

    int cameraType{INormalRVCService::CAMTYPE_NOCAM};
    auto cameraService = getCameraService();
    ASSERT_NE(cameraService, nullptr);
    auto res = cameraService->getCameraType(&cameraType);
    EXPECT_EQ(res, Status::ok());
    EXPECT_EQ(cameraType, static_cast<int32_t>(CamType::CT_DRVC));

    std::vector<uint8_t> optionalCameras;
    android::sp<ICameraOptionsManager> optionCamerasManager;
    res = cameraService->getICameraOptionsManager(&optionCamerasManager);
    EXPECT_EQ(res, Status::ok());
    optionCamerasManager->getCameraOptions(&optionalCameras);
    ASSERT_THAT(optionalCameras, ElementsAre(CameraOptionsManager::OPTION_CAMTYPE_AUX1,
                                             CameraOptionsManager::OPTION_CAMTYPE_AUX2));

    mJudgeTypeOfOptionalCameras.stopSequence();
}

INSTANTIATE_TEST_SUITE_P(OptionalCameras,
                         HDCC_DRVC_Judge_the_type_of_Optional_Cameras_REF_21701_TEST,
                         Values(VehicleLineIdSR22::VL_DJ, VehicleLineIdSR22::VL_D2));

}  // namespace com::mitsubishielectric::ahu::normalrvc
