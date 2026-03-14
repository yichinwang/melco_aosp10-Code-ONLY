/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CrtcInfoProvider.h"
#include "IDrmDeviceMock.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

using namespace ::testing;

enum {
    ERROR_VALUE = -1,
};

class CrtcInfoProviderTest : public ::testing::Test {
public:
    CrtcInfoProviderTest()
        : mCrtcInfoProvider(mIDrmDeviceMock)
    {
        mSavedDeviceCrtcs.push_back(100); /*rand val*/
        mSavedDeviceCrtcs.push_back(101); /*rand val*/
    }

protected:
    drmModeRes mRes;
    drmModeConnector mConnector;
    std::vector<drmModeEncoder> mEncoders{2}; /*two encoders for test*/
    std::vector<uint32_t> mSavedDeviceCrtcs;
    NiceMock<IDrmDeviceMock> mIDrmDeviceMock;
    CrtcInfoProvider mCrtcInfoProvider;
};

TEST_F(CrtcInfoProviderTest, connector_have_not_enc_fail_test)
{
    mConnector.encoder_id = 0;
    mConnector.count_encoders = 0;
    auto returnValue = mCrtcInfoProvider.getCrtc(mConnector, mSavedDeviceCrtcs);
    EXPECT_EQ(returnValue, ERROR_VALUE);
}

TEST_F(CrtcInfoProviderTest, encoder_have_not_crtc_fail_test)
{
    mConnector.encoder_id = 99; /*not 0 value*/
    mEncoders[0].crtc_id = 0;
    mConnector.count_encoders = 0;
    EXPECT_CALL(mIDrmDeviceMock, drmModeGetEncoder(_)).WillRepeatedly(Return(&mEncoders[0]));
    EXPECT_CALL(mIDrmDeviceMock, drmModeFreeEncoder(&mEncoders[0]));
    auto returnValue = mCrtcInfoProvider.getCrtc(mConnector, mSavedDeviceCrtcs);
    EXPECT_EQ(returnValue, ERROR_VALUE);
}

TEST_F(CrtcInfoProviderTest, crtc_connected_to_other_device_fail_test)
{
    mConnector.encoder_id = 99;                      /*not 0 value*/
    mEncoders[0].crtc_id = mSavedDeviceCrtcs.back(); /*last val to iterate through 'for'*/
    mConnector.count_encoders = 0;
    EXPECT_CALL(mIDrmDeviceMock, drmModeGetEncoder(_)).WillRepeatedly(Return(&mEncoders[0]));
    EXPECT_CALL(mIDrmDeviceMock, drmModeFreeEncoder(&mEncoders[0]));
    auto returnValue = mCrtcInfoProvider.getCrtc(mConnector, mSavedDeviceCrtcs);
    EXPECT_EQ(returnValue, ERROR_VALUE);
}

TEST_F(CrtcInfoProviderTest, find_connected_crtc_success_test)
{
    mConnector.encoder_id = 99; /*not 0 value*/
    mEncoders[0].crtc_id = 89;  /*last val to iterate through 'for'*/
    mConnector.count_encoders = 0;
    EXPECT_CALL(mIDrmDeviceMock, drmModeGetEncoder(_)).WillRepeatedly(Return(&mEncoders[0]));
    EXPECT_CALL(mIDrmDeviceMock, drmModeFreeEncoder(&mEncoders[0]));
    auto returnValue = mCrtcInfoProvider.getCrtc(mConnector, mSavedDeviceCrtcs);
    EXPECT_EQ(returnValue, static_cast<int>(mEncoders[0].crtc_id));
}

TEST_F(CrtcInfoProviderTest, drm_get_encoder_success_test)
{
    mConnector.encoder_id = 0;
    mConnector.count_encoders = 2;
    mRes.count_crtcs = 2;
    uint32_t encoders[]{1, 3};
    mConnector.encoders = encoders;
    uint32_t scopedCrtc[]{121, 122};
    mRes.crtcs = scopedCrtc;
    mEncoders[1].possible_crtcs = 2;
    mSavedDeviceCrtcs[0] = 102; /*rand value*/
    mSavedDeviceCrtcs[1] = 103;
    EXPECT_CALL(mIDrmDeviceMock, drmModeGetResources()).WillOnce(Return(&mRes));
    EXPECT_CALL(mIDrmDeviceMock, drmModeGetEncoder(_))
        .WillOnce(Return(nullptr))
        .WillOnce(Return(&mEncoders[1]));
    EXPECT_CALL(mIDrmDeviceMock, drmModeFreeEncoder(&mEncoders[1])).Times(1);
    EXPECT_CALL(mIDrmDeviceMock, drmModeFreeResources(&mRes)).Times(1);
    auto returnValue = mCrtcInfoProvider.getCrtc(mConnector, mSavedDeviceCrtcs);
    EXPECT_EQ(returnValue, static_cast<int>(scopedCrtc[1]));
}

TEST_F(CrtcInfoProviderTest, drm_get_encoder_fail_test)
{
    mConnector.encoder_id = 0;
    mConnector.count_encoders = 2;
    mRes.count_crtcs = 2;
    uint32_t encoders[]{1, 3};
    mConnector.encoders = encoders;
    uint32_t scopedCrtc[]{121, 122};
    mRes.crtcs = scopedCrtc;
    mEncoders[1].possible_crtcs = 2;
    mSavedDeviceCrtcs[0] = 102; /*rand value*/
    mSavedDeviceCrtcs[1] = scopedCrtc[1];
    EXPECT_CALL(mIDrmDeviceMock, drmModeGetResources()).WillOnce(Return(&mRes));
    EXPECT_CALL(mIDrmDeviceMock, drmModeGetEncoder(_))
        .WillOnce(Return(nullptr))
        .WillOnce(Return(&mEncoders[1]));
    EXPECT_CALL(mIDrmDeviceMock, drmModeFreeEncoder(&mEncoders[1])).Times(1);
    EXPECT_CALL(mIDrmDeviceMock, drmModeFreeResources(&mRes)).Times(1);
    auto returnValue = mCrtcInfoProvider.getCrtc(mConnector, mSavedDeviceCrtcs);
    EXPECT_EQ(returnValue, ERROR_VALUE);
}

TEST_F(CrtcInfoProviderTest, get_related_crtc_success_test)
{
    drmModeEncoder encoder;
    drmModeCrtc crtc;
    EXPECT_CALL(mIDrmDeviceMock, drmModeGetEncoder(_)).WillOnce(Return(&encoder));
    EXPECT_CALL(mIDrmDeviceMock, drmModeGetCrtc(_)).WillOnce(Return(&crtc));
    EXPECT_CALL(mIDrmDeviceMock, drmModeFreeEncoder(_));
    auto returnValue = mCrtcInfoProvider.getConnectorRelatedCrtc(mConnector);
    EXPECT_EQ(returnValue, &crtc);
}

TEST_F(CrtcInfoProviderTest, get_related_crtc_fail_test)
{
    EXPECT_CALL(mIDrmDeviceMock, drmModeGetEncoder(_)).WillOnce(Return(nullptr));
    auto returnValue = mCrtcInfoProvider.getConnectorRelatedCrtc(mConnector);
    EXPECT_EQ(returnValue, nullptr);
}

TEST_F(CrtcInfoProviderTest, trigger_all_destructors_test)
{
    std::make_unique<CrtcInfoProvider>(mIDrmDeviceMock);
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
