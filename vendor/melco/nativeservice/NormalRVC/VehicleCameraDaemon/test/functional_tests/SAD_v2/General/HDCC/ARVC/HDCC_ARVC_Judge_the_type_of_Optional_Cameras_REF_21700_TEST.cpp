/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "HDCC_ARVC_Judge_the_type_of_Optional_Cameras_REF_21700.h"
#include "ConfigProvider/Config.h"
#include "NCDMain/CarLineBase.h"
#include "com/mitsubishielectric/ahu/normalrvc/ICameraOptionsManager.h"

#include <gtest/gtest.h>

namespace com::mitsubishielectric::ahu::normalrvc {

using namespace ::testing;
using ::android::binder::Status;

class HDCC_ARVC_Judge_the_type_of_Optional_Cameras_REF_21700_TEST
    : public TestWithParam<VehicleLineIdSR22> {
protected:
    HDCC_ARVC_Judge_the_type_of_Optional_Cameras_REF_21700 mJudgeOptionalCameras;
};

TEST_P(HDCC_ARVC_Judge_the_type_of_Optional_Cameras_REF_21700_TEST, checkArvcChmsl)
{
    mJudgeOptionalCameras.setUpCarline(GetParam());
    mJudgeOptionalCameras.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_ABSENT);
    mJudgeOptionalCameras.setProxiChmslCamera(OPTION_CAMERA_TYPE_PRESENT);
    mJudgeOptionalCameras.setUpSequence();
    mJudgeOptionalCameras.startSequence();

    mJudgeOptionalCameras.stopSequence();

    int cameraType{INormalRVCService::CAMTYPE_NOCAM};
    auto cameraService = getCameraService();
    ASSERT_NE(cameraService, nullptr);
    auto res = cameraService->getCameraType(&cameraType);
    EXPECT_EQ(res, Status::ok());
    EXPECT_EQ(cameraType, static_cast<int32_t>(CamType::CT_ARVC));

    std::vector<uint8_t> optionalCameras;
    android::sp<ICameraOptionsManager> optionCamerasManager;
    res = cameraService->getICameraOptionsManager(&optionCamerasManager);
    EXPECT_EQ(res, Status::ok());
    optionCamerasManager->getCameraOptions(&optionalCameras);
    ASSERT_THAT(optionalCameras, ElementsAre(CameraOptionsManager::OPTION_CAMTYPE_NONE,
                                             CameraOptionsManager::OPTION_CAMTYPE_CHMSL));
}

TEST_P(HDCC_ARVC_Judge_the_type_of_Optional_Cameras_REF_21700_TEST, checkArvcAux)
{
    mJudgeOptionalCameras.setUpCarline(GetParam());
    mJudgeOptionalCameras.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mJudgeOptionalCameras.setProxiChmslCamera(OPTION_CAMERA_TYPE_ABSENT);
    mJudgeOptionalCameras.setUpSequence();
    mJudgeOptionalCameras.startSequence();

    mJudgeOptionalCameras.stopSequence();

    int cameraType{INormalRVCService::CAMTYPE_NOCAM};
    auto cameraService = getCameraService();
    ASSERT_NE(cameraService, nullptr);
    auto res = cameraService->getCameraType(&cameraType);
    EXPECT_EQ(res, Status::ok());
    EXPECT_EQ(cameraType, static_cast<int32_t>(CamType::CT_ARVC));

    std::vector<uint8_t> optionalCameras;
    android::sp<ICameraOptionsManager> optionCamerasManager;
    res = cameraService->getICameraOptionsManager(&optionCamerasManager);
    EXPECT_EQ(res, Status::ok());
    optionCamerasManager->getCameraOptions(&optionalCameras);
    ASSERT_THAT(optionalCameras, ElementsAre(CameraOptionsManager::OPTION_CAMTYPE_NONE,
                                             CameraOptionsManager::OPTION_CAMTYPE_AUX1));
}

INSTANTIATE_TEST_SUITE_P(OptionalCameras,
                         HDCC_ARVC_Judge_the_type_of_Optional_Cameras_REF_21700_TEST,
                         Values(VehicleLineIdSR22::VL_DJ, VehicleLineIdSR22::VL_D2));

}  // namespace com::mitsubishielectric::ahu::normalrvc
