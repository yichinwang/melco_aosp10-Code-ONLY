/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "Camera/CameraHandler/QCarCamWrapper.h"
#include "QCarCam/MockQCarCam.h"
#include "QCarCam/QCarCamMockHolder.h"

#include <memory>

using testing::_;
using testing::Mock;
using testing::Return;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class QCarCamWrapperTest
    : public testing::Test
    , public QCarCamMockHolder {
protected:
    std::vector<qcarcam_input_t> mInputs;
    uint32_t mRetSize = 1u;
    qcarcam_param_value_t mParamValue;
    qcarcam_buffers_t mBuffers;
    qcarcam_frame_info_t mFrameInfo;
};

TEST_F(QCarCamWrapperTest, QCarCamWrapperSuccessfull_test)
{
    EXPECT_CALL(getQCarCamMock(), qcarcam_initialize(_)).WillOnce(Return(QCARCAM_RET_OK));
    EXPECT_CALL(getQCarCamMock(), qcarcam_power_suspend(_)).WillRepeatedly(Return(QCARCAM_RET_OK));
    EXPECT_CALL(getQCarCamMock(), qcarcam_stop(_))
        .WillOnce(Return(QCARCAM_RET_FAILED))
        .WillOnce(Return(QCARCAM_RET_OK));
    EXPECT_CALL(getQCarCamMock(), qcarcam_start(_))
        .WillOnce(Return(QCARCAM_RET_FAILED))
        .WillOnce(Return(QCARCAM_RET_OK));
    EXPECT_CALL(getQCarCamMock(), qcarcam_s_param(_, _, _)).WillOnce(Return(QCARCAM_RET_OK));
    EXPECT_CALL(getQCarCamMock(), qcarcam_g_param(_, _, _)).WillOnce(Return(QCARCAM_RET_OK));
    EXPECT_CALL(getQCarCamMock(), qcarcam_s_buffers(_, _)).WillOnce(Return(QCARCAM_RET_OK));
    EXPECT_CALL(getQCarCamMock(), qcarcam_get_frame(_, _, _, _)).WillOnce(Return(QCARCAM_RET_OK));
    EXPECT_CALL(getQCarCamMock(), qcarcam_uninitialize());
    EXPECT_CALL(getQCarCamMock(), qcarcam_open(qcarcam_input_desc_t::QCARCAM_INPUT_MAX))
        .WillOnce(Return(HANDLER));

    QCarCamWrapper mQCarCamWrapper;

    EXPECT_TRUE(mQCarCamWrapper.open(qcarcam_input_desc_t::QCARCAM_INPUT_MAX));
    EXPECT_TRUE(mQCarCamWrapper.isOpened());
    EXPECT_EQ(mQCarCamWrapper.start(), QCARCAM_RET_FAILED);
    EXPECT_EQ(mQCarCamWrapper.start(), QCARCAM_RET_OK);
    EXPECT_EQ(mQCarCamWrapper.releaseFrame(0u), QCARCAM_RET_OK);
    EXPECT_EQ(mQCarCamWrapper.queryInputs(mInputs, mRetSize), QCARCAM_RET_OK);
    EXPECT_FALSE(mQCarCamWrapper.isEqual(nullptr));
    EXPECT_NE(mQCarCamWrapper.getParam(qcarcam_param_t::QCARCAM_PARAM_BRIGHTNESS, mParamValue),
              QCARCAM_RET_FAILED);
    EXPECT_NE(mQCarCamWrapper.setParam(qcarcam_param_t::QCARCAM_PARAM_BRIGHTNESS, mParamValue),
              QCARCAM_RET_FAILED);
    EXPECT_NE(mQCarCamWrapper.setBuffers(mBuffers), QCARCAM_RET_FAILED);
    EXPECT_NE(mQCarCamWrapper.getFrame(mFrameInfo, std::chrono::nanoseconds::min(), 1),
              QCARCAM_RET_FAILED);
    EXPECT_EQ(mQCarCamWrapper.stop(), QCARCAM_RET_FAILED);
    EXPECT_EQ(mQCarCamWrapper.stop(), QCARCAM_RET_OK);
    EXPECT_EQ(mQCarCamWrapper.close(), QCARCAM_RET_OK);
    EXPECT_EQ(mQCarCamWrapper.close(), QCARCAM_RET_OK);
}

TEST_F(QCarCamWrapperTest, QCarCamWrapperFalse_test)
{
    EXPECT_CALL(getQCarCamMock(), qcarcam_initialize(_)).WillOnce(Return(QCARCAM_RET_OK));
    EXPECT_CALL(getQCarCamMock(), qcarcam_pause(_)).Times(0);
    EXPECT_CALL(getQCarCamMock(), qcarcam_resume(_)).Times(0);
    EXPECT_CALL(getQCarCamMock(), qcarcam_close(_)).WillRepeatedly(Return(QCARCAM_RET_OK));
    EXPECT_CALL(getQCarCamMock(), qcarcam_stop(_)).Times(0);
    EXPECT_CALL(getQCarCamMock(), qcarcam_uninitialize());
    EXPECT_CALL(getQCarCamMock(), qcarcam_s_param(_, _, _)).Times(0);
    EXPECT_CALL(getQCarCamMock(), qcarcam_g_param(_, _, _)).Times(0);
    EXPECT_CALL(getQCarCamMock(), qcarcam_s_buffers(_, _)).Times(0);
    EXPECT_CALL(getQCarCamMock(), qcarcam_get_frame(_, _, _, _)).Times(0);
    EXPECT_CALL(getQCarCamMock(), qcarcam_open(qcarcam_input_desc_t::QCARCAM_INPUT_MAX))
        .WillRepeatedly(Return(nullptr));

    QCarCamWrapper mQCarCamWrapper;

    EXPECT_FALSE(mQCarCamWrapper.open(qcarcam_input_desc_t::QCARCAM_INPUT_MAX));
    EXPECT_EQ(mQCarCamWrapper.close(), QCARCAM_RET_OK);
    EXPECT_FALSE(mQCarCamWrapper.open(qcarcam_input_desc_t::QCARCAM_INPUT_MAX));
    EXPECT_FALSE(mQCarCamWrapper.isOpened());
    EXPECT_NE(mQCarCamWrapper.start(), QCARCAM_RET_OK);
    EXPECT_NE(mQCarCamWrapper.releaseFrame(0u), QCARCAM_RET_OK);
    EXPECT_NE(mQCarCamWrapper.getParam(qcarcam_param_t::QCARCAM_PARAM_BRIGHTNESS, mParamValue),
              QCARCAM_RET_OK);
    EXPECT_NE(mQCarCamWrapper.setParam(qcarcam_param_t::QCARCAM_PARAM_BRIGHTNESS, mParamValue),
              QCARCAM_RET_OK);
    EXPECT_NE(mQCarCamWrapper.setBuffers(mBuffers), QCARCAM_RET_OK);
    EXPECT_NE(mQCarCamWrapper.getFrame(mFrameInfo, std::chrono::nanoseconds::min(), 1),
              QCARCAM_RET_OK);
    EXPECT_EQ(mQCarCamWrapper.queryInputs(mInputs, mRetSize), QCARCAM_RET_OK);
    EXPECT_TRUE(mQCarCamWrapper.isEqual(nullptr));
    EXPECT_NE(mQCarCamWrapper.stop(), QCARCAM_RET_OK);
    EXPECT_EQ(mQCarCamWrapper.close(), QCARCAM_RET_OK);
}

TEST_F(QCarCamWrapperTest, QCarCamWrapper_InitFalse_test)
{
    EXPECT_CALL(getQCarCamMock(), qcarcam_initialize(_)).WillOnce(Return(QCARCAM_RET_FAILED));

    QCarCamWrapper mQCarCamWrapper;

    EXPECT_FALSE(mQCarCamWrapper.open(qcarcam_input_desc_t::QCARCAM_INPUT_MAX));
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
