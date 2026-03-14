/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EngineeringMode/EMWrapper/DisplayInfoListWrapper.h"
#include "EngineeringMode/EMConfiguration/MockIDisplayConfig.h"
#include "EngineeringMode/EMConfiguration/MockIDisplayInfoList.h"
#include "EngineeringMode/EMConfigurationManager/MockIEMConfigSelectedListener.h"
#include "EngineeringMode/EMWrapper/DisplayConfigWrapper.h"
#include "EngineeringMode/EMWrapper/EMWrapperConfigFactory.h"
#include "EngineeringMode/EMWrapper/MockDisplayConfigWrapper.h"
#include "EngineeringMode/EMWrapper/MockIEMWrapperConfigFactory.h"
#include "EngineeringMode/EMWrapper/MockIInterfaceWrapper.h"

#include <com/mitsubishielectric/ahu/normalrvc/IEMDisplayConfig.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using android::sp;
using android::binder::Status;
using testing::_;
using testing::Return;

class DisplayInfoListWrapperTest : public ::testing::Test {
protected:
    std::shared_ptr<MockIDisplayConfig> mDisplayConfig;
    std::shared_ptr<MockIDisplayInfoList> mDisplayList;
    MockIEMConfigSelectedListener mConfigListener;
    MockIEMWrapperConfigFactory mConfigFactory;

public:
    void config()
    {
        mDisplayConfig = std::make_shared<MockIDisplayConfig>();
        mDisplayList = std::make_shared<MockIDisplayInfoList>();
    }
};

TEST_F(DisplayInfoListWrapperTest, pass_to_ctor_nullptr_argument_getSize)
{
    const int32_t zero{0};

    DisplayInfoListWrapper displayInfoListWrapper{mDisplayList, mConfigListener, mConfigFactory};
    int32_t _aidl_return{-1};

    EXPECT_EQ(displayInfoListWrapper.getSize(&_aidl_return), Status::ok());
    EXPECT_EQ(_aidl_return, zero);
}

TEST_F(DisplayInfoListWrapperTest, getSize_argument_is_null)
{
    DisplayInfoListWrapper displayInfoListWrapper{mDisplayList, mConfigListener, mConfigFactory};

    EXPECT_EQ(displayInfoListWrapper.getSize({}),
              Status::fromExceptionCode(Status::EX_ILLEGAL_ARGUMENT));
}

TEST_F(DisplayInfoListWrapperTest, getSize_valid_argument)
{
    config();

    const int32_t size{1};

    sp<MockIInterfaceWrapper<BnEMDisplayConfig>> configWrapper{new MockDisplayConfigWrapper};

    EXPECT_CALL(*mDisplayList, getSize()).WillRepeatedly(Return(size));
    EXPECT_CALL(*mDisplayList, getItem(_)).Times(size).WillRepeatedly(Return(mDisplayConfig));
    EXPECT_CALL(mConfigFactory, createDisplayConfig(_, _)).WillOnce(Return(configWrapper));

    DisplayInfoListWrapper displayInfoListWrapper{mDisplayList, mConfigListener, mConfigFactory};
    int32_t _aidl_return{-1};

    EXPECT_EQ(displayInfoListWrapper.getSize(&_aidl_return), Status::ok());
    EXPECT_EQ(_aidl_return, size);
}

TEST_F(DisplayInfoListWrapperTest, getSize_empty_display_config)
{
    const int32_t size{1};
    const int32_t zero{0};
    mDisplayList = std::make_shared<MockIDisplayInfoList>();

    sp<MockIInterfaceWrapper<BnEMDisplayConfig>> configWrapper{new MockDisplayConfigWrapper};

    EXPECT_CALL(*mDisplayList, getSize()).WillRepeatedly(Return(size));
    EXPECT_CALL(*mDisplayList, getItem(_)).Times(size).WillRepeatedly(Return(mDisplayConfig));
    EXPECT_CALL(mConfigFactory, createDisplayConfig(_, _)).Times(0);

    int32_t _aidl_return{-1};

    DisplayInfoListWrapper displayInfoListWrapper{mDisplayList, mConfigListener, mConfigFactory};
    EXPECT_EQ(displayInfoListWrapper.getSize(&_aidl_return), Status::ok());
    EXPECT_EQ(_aidl_return, zero);
}

TEST_F(DisplayInfoListWrapperTest, getItem_wrong_aidl_return)
{
    config();

    const int32_t size{1};

    sp<MockIInterfaceWrapper<BnEMDisplayConfig>> configWrapper{new MockDisplayConfigWrapper};
    EXPECT_CALL(*mDisplayList, getSize()).WillRepeatedly(Return(size));
    EXPECT_CALL(*mDisplayList, getItem(_)).Times(size).WillRepeatedly(Return(mDisplayConfig));
    EXPECT_CALL(mConfigFactory, createDisplayConfig(_, _)).WillOnce(Return(configWrapper));

    DisplayInfoListWrapper displayInfoListWrapper{mDisplayList, mConfigListener, mConfigFactory};

    EXPECT_EQ(displayInfoListWrapper.getItem(size - 1, {}),
              Status::fromExceptionCode(Status::EX_ILLEGAL_ARGUMENT));
}

TEST_F(DisplayInfoListWrapperTest, getItem_mList_is_not_empty)
{
    config();

    const int32_t size{1};

    sp<MockIInterfaceWrapper<BnEMDisplayConfig>> configWrapper{new MockDisplayConfigWrapper};

    EXPECT_CALL(*mDisplayList, getSize()).WillRepeatedly(Return(size));
    EXPECT_CALL(*mDisplayList, getItem(_)).Times(size).WillRepeatedly(Return(mDisplayConfig));
    EXPECT_CALL(mConfigFactory, createDisplayConfig(_, _)).WillOnce(Return(configWrapper));

    DisplayInfoListWrapper displayInfoListWrapper{mDisplayList, mConfigListener, mConfigFactory};
    sp<IEMDisplayConfig> _aidl_return;

    EXPECT_EQ(displayInfoListWrapper.getItem(size - 1, &_aidl_return), Status::ok());
    EXPECT_EQ(_aidl_return, configWrapper);
}

TEST_F(DisplayInfoListWrapperTest, getItem_invalid_index)
{
    config();

    const int32_t size{1};
    const int32_t invalid_index{-1};

    sp<MockIInterfaceWrapper<BnEMDisplayConfig>> configWrapper{new MockDisplayConfigWrapper};

    EXPECT_CALL(*mDisplayList, getSize()).WillRepeatedly(Return(size));
    EXPECT_CALL(*mDisplayList, getItem(_)).Times(size).WillRepeatedly(Return(mDisplayConfig));
    EXPECT_CALL(mConfigFactory, createDisplayConfig(_, _)).WillOnce(Return(configWrapper));

    DisplayInfoListWrapper displayInfoListWrapper{mDisplayList, mConfigListener, mConfigFactory};
    sp<IEMDisplayConfig> _aidl_return;

    EXPECT_EQ(displayInfoListWrapper.getItem(invalid_index, &_aidl_return),
              Status::fromExceptionCode(Status::EX_ILLEGAL_ARGUMENT));
}

TEST_F(DisplayInfoListWrapperTest, reset_test)
{
    config();

    const int32_t size{1};

    sp<MockIInterfaceWrapper<BnEMDisplayConfig>> configWrapper{new MockDisplayConfigWrapper};

    EXPECT_CALL(*mDisplayList, getSize()).WillRepeatedly(Return(size));
    EXPECT_CALL(*mDisplayList, getItem(_)).Times(size).WillRepeatedly(Return(mDisplayConfig));
    EXPECT_CALL(mConfigFactory, createDisplayConfig(_, _)).WillOnce(Return(configWrapper));

    DisplayInfoListWrapper displayInfoListWrapper{mDisplayList, mConfigListener, mConfigFactory};

    EXPECT_CALL(*configWrapper, reset());
    displayInfoListWrapper.reset();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
