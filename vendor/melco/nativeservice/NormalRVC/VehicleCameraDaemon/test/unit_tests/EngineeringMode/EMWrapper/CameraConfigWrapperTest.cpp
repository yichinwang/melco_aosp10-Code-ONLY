/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EngineeringMode/EMWrapper/CameraConfigWrapper.h"
#include "EngineeringMode/EMConfiguration/MockICameraConfig.h"
#include "EngineeringMode/EMConfiguration/MockIDisplayInfoList.h"
#include "EngineeringMode/EMConfigurationManager/MockIEMConfigSelectedListener.h"
#include "EngineeringMode/EMWrapper/MockDisplayInfoListWrapper.h"
#include "EngineeringMode/EMWrapper/MockIEMWrapperConfigFactory.h"
#include "binder/Status.h"

#include <gtest/gtest.h>

using android::binder::Status;
using std::make_shared;
using std::shared_ptr;
using testing::_;
using testing::Ref;
using testing::Return;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class CameraConfigWrapperTest : public testing::Test {
protected:
    MockIEMConfigSelectedListener mEMConfigSelectedListener;
    MockIEMWrapperConfigFactory mEMWrapperConfigFactory;

    shared_ptr<MockICameraConfig> mCameraConfig;
    shared_ptr<IDisplayInfoList> mDisplayInfoList;

    android::sp<MockIInterfaceWrapper<BnEMDisplayInfoList>> mDisplayInfoListWrapper;

    void configure()
    {
        mCameraConfig = make_shared<MockICameraConfig>();
        mDisplayInfoList = make_shared<MockIDisplayInfoList>();

        EXPECT_CALL(*mCameraConfig, getDisplayInfoList()).WillOnce(Return(mDisplayInfoList));

        EXPECT_CALL(mEMWrapperConfigFactory,
                    createDisplayConfigList(mDisplayInfoList, Ref(mEMConfigSelectedListener)));
    }

    void valid_listener_and_reset_configure()
    {
        mCameraConfig = make_shared<MockICameraConfig>();
        mDisplayInfoList = make_shared<MockIDisplayInfoList>();

        EXPECT_CALL(*mCameraConfig, getDisplayInfoList()).WillOnce(Return(mDisplayInfoList));

        android::sp<MockIInterfaceWrapper<BnEMDisplayInfoList>> tmp(new MockDisplayInfoListWrapper);
        mDisplayInfoListWrapper.swap(tmp);
        EXPECT_CALL(mEMWrapperConfigFactory,
                    createDisplayConfigList(mDisplayInfoList, Ref(mEMConfigSelectedListener)))
            .WillOnce(Return(mDisplayInfoListWrapper));
    }
};

TEST_F(CameraConfigWrapperTest, CameraConfigWrapper_empty_camera_config_test)
{
    EXPECT_CALL(mEMWrapperConfigFactory, createDisplayConfigList(_, _)).Times(0);

    CameraConfigWrapper mCameraConfigWrapper{mCameraConfig, mEMConfigSelectedListener,
                                             mEMWrapperConfigFactory};
}

TEST_F(CameraConfigWrapperTest, CameraConfigWrapper_invalid_display_info_list_test)
{
    mCameraConfig = make_shared<MockICameraConfig>();

    EXPECT_CALL(*mCameraConfig, getDisplayInfoList()).WillOnce(Return(mDisplayInfoList));

    EXPECT_CALL(mEMWrapperConfigFactory, createDisplayConfigList(_, _)).Times(0);

    CameraConfigWrapper mCameraConfigWrapper{mCameraConfig, mEMConfigSelectedListener,
                                             mEMWrapperConfigFactory};
}

TEST_F(CameraConfigWrapperTest, CameraConfigWrapper_valid_display_info_list_test)
{
    configure();

    CameraConfigWrapper mCameraConfigWrapper{mCameraConfig, mEMConfigSelectedListener,
                                             mEMWrapperConfigFactory};
}

TEST_F(CameraConfigWrapperTest, getCameraResolutionWidth_empty_aidl_test)
{
    configure();

    CameraConfigWrapper mCameraConfigWrapper{mCameraConfig, mEMConfigSelectedListener,
                                             mEMWrapperConfigFactory};

    EXPECT_EQ(mCameraConfigWrapper.getCameraResolutionWidth(nullptr),
              Status::fromExceptionCode(Status::EX_ILLEGAL_ARGUMENT));
}

TEST_F(CameraConfigWrapperTest, getCameraResolutionWidth_empty_camera_config_test)
{
    CameraConfigWrapper mCameraConfigWrapper{mCameraConfig, mEMConfigSelectedListener,
                                             mEMWrapperConfigFactory};

    int32_t width{0};
    EXPECT_EQ(mCameraConfigWrapper.getCameraResolutionWidth(&width),
              Status::fromExceptionCode(Status::EX_ILLEGAL_STATE));
}

TEST_F(CameraConfigWrapperTest, getCameraResolutionWidth_valid_test)
{
    configure();

    EXPECT_CALL(*mCameraConfig, getCameraResolutionWidth()).WillOnce(Return(5));

    CameraConfigWrapper mCameraConfigWrapper{mCameraConfig, mEMConfigSelectedListener,
                                             mEMWrapperConfigFactory};

    int32_t width{0};
    EXPECT_EQ(mCameraConfigWrapper.getCameraResolutionWidth(&width), Status::ok());
    EXPECT_EQ(width, 5);
}

TEST_F(CameraConfigWrapperTest, getCameraResolutionHeight_empty_aidl_test)
{
    configure();

    CameraConfigWrapper mCameraConfigWrapper{mCameraConfig, mEMConfigSelectedListener,
                                             mEMWrapperConfigFactory};

    EXPECT_EQ(mCameraConfigWrapper.getCameraResolutionHeight(nullptr),
              Status::fromExceptionCode(Status::EX_ILLEGAL_ARGUMENT));
}

TEST_F(CameraConfigWrapperTest, getCameraResolutionHeight_empty_camera_config_test)
{
    CameraConfigWrapper mCameraConfigWrapper{mCameraConfig, mEMConfigSelectedListener,
                                             mEMWrapperConfigFactory};

    int32_t height{0};
    EXPECT_EQ(mCameraConfigWrapper.getCameraResolutionHeight(&height),
              Status::fromExceptionCode(Status::EX_ILLEGAL_STATE));
}

TEST_F(CameraConfigWrapperTest, getCameraResolutionHeight_valid_test)
{
    configure();

    EXPECT_CALL(*mCameraConfig, getCameraResolutionHeight()).WillOnce(Return(5));

    CameraConfigWrapper mCameraConfigWrapper{mCameraConfig, mEMConfigSelectedListener,
                                             mEMWrapperConfigFactory};

    int32_t height{0};
    EXPECT_EQ(mCameraConfigWrapper.getCameraResolutionHeight(&height), Status::ok());
    EXPECT_EQ(height, 5);
}

TEST_F(CameraConfigWrapperTest, getName_empty_aidl_test)
{
    configure();

    CameraConfigWrapper mCameraConfigWrapper{mCameraConfig, mEMConfigSelectedListener,
                                             mEMWrapperConfigFactory};

    EXPECT_EQ(mCameraConfigWrapper.getName(nullptr),
              Status::fromExceptionCode(Status::EX_ILLEGAL_ARGUMENT));
}

TEST_F(CameraConfigWrapperTest, getName_empty_camera_config_test)
{
    CameraConfigWrapper mCameraConfigWrapper{mCameraConfig, mEMConfigSelectedListener,
                                             mEMWrapperConfigFactory};

    android::String16 name;
    EXPECT_EQ(mCameraConfigWrapper.getName(&name),
              Status::fromExceptionCode(Status::EX_ILLEGAL_STATE));
}

TEST_F(CameraConfigWrapperTest, getName_valid_test)
{
    configure();

    EXPECT_CALL(*mCameraConfig, getName()).WillOnce(Return("RVC"));

    CameraConfigWrapper mCameraConfigWrapper{mCameraConfig, mEMConfigSelectedListener,
                                             mEMWrapperConfigFactory};

    android::String16 name;
    EXPECT_EQ(mCameraConfigWrapper.getName(&name), Status::ok());
    EXPECT_EQ(name, android::String16("RVC"));
}

TEST_F(CameraConfigWrapperTest, select_empty_aidl_test)
{
    configure();

    CameraConfigWrapper mCameraConfigWrapper{mCameraConfig, mEMConfigSelectedListener,
                                             mEMWrapperConfigFactory};

    EXPECT_EQ(mCameraConfigWrapper.select(nullptr),
              Status::fromExceptionCode(Status::EX_ILLEGAL_ARGUMENT));
}

TEST_F(CameraConfigWrapperTest, select_invalid_listener_test)
{
    configure();

    EXPECT_CALL(mEMConfigSelectedListener, onCameraInfoSelected(Ref(*mCameraConfig)))
        .WillOnce(Return(false));

    CameraConfigWrapper mCameraConfigWrapper{mCameraConfig, mEMConfigSelectedListener,
                                             mEMWrapperConfigFactory};

    android::sp<IEMDisplayInfoList> displayInfoListResponse;
    EXPECT_EQ(mCameraConfigWrapper.select(&displayInfoListResponse), Status::ok());
}

TEST_F(CameraConfigWrapperTest, select_invalid_cameraConfig)
{
    CameraConfigWrapper mCameraConfigWrapper{mCameraConfig, mEMConfigSelectedListener,
                                             mEMWrapperConfigFactory};

    EXPECT_CALL(mEMConfigSelectedListener, onCameraInfoSelected(_)).Times(0);

    android::sp<IEMDisplayInfoList> displayInfoListResponse;
    EXPECT_EQ(mCameraConfigWrapper.select(&displayInfoListResponse), Status::ok());
}

TEST_F(CameraConfigWrapperTest, valid_listener_select_test)
{
    valid_listener_and_reset_configure();

    EXPECT_CALL(mEMConfigSelectedListener, onCameraInfoSelected(Ref(*mCameraConfig)))
        .WillOnce(Return(true));

    CameraConfigWrapper mCameraConfigWrapper{mCameraConfig, mEMConfigSelectedListener,
                                             mEMWrapperConfigFactory};

    android::sp<IEMDisplayInfoList> displayInfoListResponse;
    EXPECT_EQ(mCameraConfigWrapper.select(&displayInfoListResponse), Status::ok());
    EXPECT_EQ(mDisplayInfoListWrapper, displayInfoListResponse);
}

TEST_F(CameraConfigWrapperTest, reset_test)
{
    valid_listener_and_reset_configure();

    EXPECT_CALL(*mDisplayInfoListWrapper, reset());
    EXPECT_CALL(*mCameraConfig, destroy());

    CameraConfigWrapper mCameraConfigWrapper{mCameraConfig, mEMConfigSelectedListener,
                                             mEMWrapperConfigFactory};

    mCameraConfigWrapper.reset();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
