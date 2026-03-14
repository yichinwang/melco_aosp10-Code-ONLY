/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#ifndef com_mitsubishielectric_ahu_normalrvc_CACDF_150003_H_
#define com_mitsubishielectric_ahu_normalrvc_CACDF_150003_H_

#include "AndroidInit/AndroidInitMockHolder.h"
#include "Base/FileWrapper/FileWrapperFactoryMockHolder.h"
#include "ISM/BootdClientCreatorMockHolder.h"
#include "MeDevinfo/MeDevinfoConstants.h"
#include "PowerManagement/MockNativeClient.h"
#include "QCarCam/QCarCamMockHolder.h"
#include "VehicleConfig/VehicleConfigReaderMockHolder.h"
#include "test/functional_tests/SAD_v2/General/NCDCreator.h"
#include "test/functional_tests/SAD_v2/General/SequenceBase.h"
#include <AndroidPropertyManager/MockIAndroidInit.h>

using namespace ::testing;
using ::android::binder::Status;

namespace {
const uint8_t PROXI_VALUE_PRESENT{1};
const uint8_t PROXI_VALUE_ABSENT{0};
const std::string DELAY_PROPERTY_NAME{"persist.NCD.DELAY"};
const std::string VALUE_ZERO{"0"};
}  // namespace

namespace com::mitsubishielectric::ahu::normalrvc {

class CACDF_150003
    : public Test
    , public SequenceBase
    , public VehicleConfigReaderMockHolder
    , public BootdClientCreatorMockHolder
    , public AndroidInitMockHolder
    , public QCarCamMockHolder {
public:
    void setUpSequence() override
    {
        // HDCC initialization expectations
        EXPECT_CALL(getQCarCamMock(), qcarcam_initialize(_));

        EXPECT_CALL(*getMockFileWrapperFactory(),
                    createFileWrapper(me_devinfo::DEVICE_PATH, EOpenMode::ReadFromFile));

        EXPECT_CALL(getVehicleConfigMock(), getByte(_, _))
            .WillRepeatedly(Return(common::ERR_SUCCESS));

        EXPECT_CALL(getVehicleConfigMock(), getByte("CAN_ARCHI", _))
            .Times(AtLeast(1))
            .WillRepeatedly(DoAll(SetArgReferee<1>(static_cast<uint8_t>(ECanArchType::PNET)),
                                  Return(common::ERR_SUCCESS)));

        EXPECT_CALL(getVehicleConfigMock(), getByte("PNET_PROXI_VEHICLE_LINE", _))
            .Times(AtLeast(1))
            .WillRepeatedly(DoAll(SetArgReferee<1>(static_cast<uint8_t>(VehicleLineIdSR22::VL_RU)),
                                  Return(common::ERR_SUCCESS)));

        EXPECT_CALL(getVehicleConfigMock(), getByte("PNET_PROXI_REAR_VIEW_CAMERA", _))
            .Times(testing::AtLeast(1))
            .WillRepeatedly(
                DoAll(SetArgReferee<1>(PROXI_VALUE_PRESENT), Return(common::ERR_SUCCESS)));

        EXPECT_CALL(getVehicleConfigMock(), getByte("PNET_PROXI_TRANSMISSION_EQUIPED", _))
            .Times(testing::AtLeast(1))
            .WillRepeatedly(
                DoAll(SetArgReferee<1>(static_cast<uint8_t>(true)), Return(common::ERR_SUCCESS)));

        EXPECT_CALL(getBootdClientCreatorMock(), createCameraDaemonClient(_));
        auto mockNativeClient = getMockINativeClient();
        EXPECT_NE(nullptr, mockNativeClient);
        EXPECT_CALL(*mockNativeClient, subscribe(_))
            .WillOnce(DoAll(SaveArg<0>(&mPowerManager), Return()));
        EXPECT_CALL(*mockNativeClient, unsubscribe());

        EXPECT_CALL(getAndroidInitMock(), property_get(_, _, _)).WillRepeatedly(Return(false));
        EXPECT_CALL(getAndroidInitMock(), property_set(_, _)).WillRepeatedly(Return(false));

        mNCDCreator.createNCD();
    }

    void TearDown() { EXPECT_CALL(getQCarCamMock(), qcarcam_uninitialize()); }

protected:
    vehiclepwrmgr::lib::INativeCallback* mPowerManager{nullptr};
    NCDCreator mNCDCreator;
};

TEST_F(CACDF_150003, check_if_correct_guideline_setting_is_set_after_coldboot)
{
    setUpSequence();

    auto cameraService = getCameraService();
    ASSERT_NE(cameraService, nullptr);

    android::sp<ISettingManager> settingManager{nullptr};
    cameraService->getSettingManager(&settingManager);

    // check if proper camera type was detected
    int cameraType{INormalRVCService::CAMTYPE_NOCAM};
    auto res = cameraService->getCameraType(&cameraType);
    EXPECT_EQ(res, Status::ok());
    EXPECT_EQ(cameraType, static_cast<int32_t>(CamType::CT_ARVC));

    // check if guideline setting is ON by default
    bool isDefaultSettingValue{false};
    settingManager->getSetting(settingManager->GUIDELINE_SETTING, &isDefaultSettingValue);
    EXPECT_TRUE(isDefaultSettingValue);

    mPowerManager->onSystemStateChange(vehiclepwrmgr::common::EVpdState::APP_STOP);
    mPowerManager->onSystemStateChange(vehiclepwrmgr::common::EVpdState::APP_START_COLDBOOT);

    settingManager->getSetting(settingManager->GUIDELINE_SETTING, &isDefaultSettingValue);
    EXPECT_TRUE(isDefaultSettingValue);
}

}  // namespace com::mitsubishielectric::ahu::normalrvc

#endif  // com_mitsubishielectric_ahu_normalrvc_CACDF_150003_H_
