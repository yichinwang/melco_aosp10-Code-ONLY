/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "QCarCamWrapper.h"
#include "QCarCamMockHolder.h"
#include <gmock/gmock.h>
#include <gtest/gtest.h>
#include <qcarcam.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

using ::testing::_;
using ::testing::AtLeast;
using ::testing::DoAll;
using ::testing::Return;
using ::testing::SaveArg;
using ::testing::SaveArgPointee;
using ::testing::SetArgPointee;

class QCarCamWrapperTest
    : public ::testing::Test
    , public QCarCamMockHolder {
protected:
    QCarCamWrapper mQCarCamWrapper;

    void setUpQCarCam()
    {
        qcarcam_init_t init;

        EXPECT_CALL(getQCarCamMock(), qcarcam_initialize(_))
            .WillOnce(DoAll(SaveArgPointee<0>(&init), Return(QCARCAM_RET_OK)));

        EXPECT_TRUE(mQCarCamWrapper.initialize());

        EXPECT_STREQ(init.debug_tag, DEBUG_TAG);
        EXPECT_EQ(init.version, static_cast<unsigned int>(QCARCAM_VERSION));

        uint32_t numInputs = 1;
        qcarcam_input_t descriptor{QCARCAM_INPUT_TYPE_EXT_REAR,
                                   "Rear",
                                   "",
                                   {{640, 480, 30.}},
                                   1,
                                   {QCARCAM_FMT_RGB_888},
                                   1,
                                   (QCARCAM_VERSION_MAJOR << 8) | (QCARCAM_VERSION_MINOR)};

        EXPECT_CALL(getQCarCamMock(), qcarcam_query_inputs(nullptr, 0, _))
            .WillOnce(DoAll(SetArgPointee<2>(numInputs), Return(QCARCAM_RET_OK)));
        EXPECT_CALL(getQCarCamMock(), qcarcam_query_inputs(_, 1, _))
            .WillOnce(DoAll(SetArgPointee<0>(descriptor), SetArgPointee<2>(numInputs),
                            Return(QCARCAM_RET_OK)));

        EXPECT_TRUE(mQCarCamWrapper.queryInputs());

        EXPECT_CALL(getQCarCamMock(), qcarcam_open(QCARCAM_INPUT_TYPE_EXT_REAR))
            .WillOnce(Return(HANDLER));

        EQCarCamInput digitalInput = EQCarCamInput::EDigitalInput;

        auto qinput = mQCarCamWrapper.open(digitalInput);

        EXPECT_EQ(digitalInput, qinput->input);
    }
};

TEST_F(QCarCamWrapperTest, initialize_success)
{
    qcarcam_init_t init;

    EXPECT_CALL(getQCarCamMock(), qcarcam_initialize(_))
        .WillOnce(DoAll(SaveArgPointee<0>(&init), Return(QCARCAM_RET_OK)));

    EXPECT_TRUE(mQCarCamWrapper.initialize());

    EXPECT_STREQ(init.debug_tag, DEBUG_TAG);
    EXPECT_EQ(init.version, static_cast<unsigned int>(QCARCAM_VERSION));
}

TEST_F(QCarCamWrapperTest, initialize_failed)
{
    qcarcam_init_t init;

    EXPECT_CALL(getQCarCamMock(), qcarcam_initialize(_))
        .Times(ATTEMPT)
        .WillRepeatedly(DoAll(SaveArgPointee<0>(&init), Return(QCARCAM_RET_FAILED)));

    EXPECT_FALSE(mQCarCamWrapper.initialize());

    EXPECT_STREQ(init.debug_tag, DEBUG_TAG);
    EXPECT_EQ(init.version, static_cast<unsigned int>(QCARCAM_VERSION));
}

TEST_F(QCarCamWrapperTest, queryInputs_success)
{
    uint32_t numInputs = 1;
    qcarcam_input_t descriptor{QCARCAM_INPUT_TYPE_EXT_REAR,
                               "Rear",
                               "",
                               {{640, 480, 30.}},
                               1,
                               {QCARCAM_FMT_RGB_888},
                               1,
                               (QCARCAM_VERSION_MAJOR << 8) | (QCARCAM_VERSION_MINOR)};

    EXPECT_CALL(getQCarCamMock(), qcarcam_query_inputs(nullptr, 0, _))
        .WillOnce(DoAll(SetArgPointee<2>(numInputs), Return(QCARCAM_RET_OK)));
    EXPECT_CALL(getQCarCamMock(), qcarcam_query_inputs(_, 1, _))
        .WillOnce(DoAll(SetArgPointee<0>(descriptor), SetArgPointee<2>(numInputs),
                        Return(QCARCAM_RET_OK)));

    EXPECT_TRUE(mQCarCamWrapper.queryInputs());
}

TEST_F(QCarCamWrapperTest, queryInputs_failed_ret)
{
    uint32_t numInputs = 1;

    EXPECT_CALL(getQCarCamMock(), qcarcam_query_inputs(nullptr, 0, _))
        .Times(OPEN_ATTEMPT)
        .WillRepeatedly(DoAll(SetArgPointee<2>(numInputs), Return(QCARCAM_RET_FAILED)));

    EXPECT_FALSE(mQCarCamWrapper.queryInputs());
}

TEST_F(QCarCamWrapperTest, queryInputs_failed_numInputs)
{
    uint32_t numInputs = 0;

    EXPECT_CALL(getQCarCamMock(), qcarcam_query_inputs(nullptr, 0, _))
        .Times(OPEN_ATTEMPT)
        .WillRepeatedly(DoAll(SetArgPointee<2>(numInputs), Return(QCARCAM_RET_OK)));

    EXPECT_FALSE(mQCarCamWrapper.queryInputs());
}

TEST_F(QCarCamWrapperTest, open_success)
{
    uint32_t numInputs = 1;
    qcarcam_input_t descriptor{QCARCAM_INPUT_TYPE_EXT_REAR,
                               "Rear",
                               "",
                               {{640, 480, 30.}},
                               1,
                               {QCARCAM_FMT_RGB_888},
                               1,
                               (QCARCAM_VERSION_MAJOR << 8) | (QCARCAM_VERSION_MINOR)};

    EXPECT_CALL(getQCarCamMock(), qcarcam_query_inputs(nullptr, 0, _))
        .WillOnce(DoAll(SetArgPointee<2>(numInputs), Return(QCARCAM_RET_OK)));
    EXPECT_CALL(getQCarCamMock(), qcarcam_query_inputs(_, 1, _))
        .WillOnce(DoAll(SetArgPointee<0>(descriptor), SetArgPointee<2>(numInputs),
                        Return(QCARCAM_RET_OK)));

    EXPECT_TRUE(mQCarCamWrapper.queryInputs());

    EXPECT_CALL(getQCarCamMock(), qcarcam_open(QCARCAM_INPUT_TYPE_EXT_REAR))
        .WillOnce(Return(HANDLER));

    EQCarCamInput digitalInput = EQCarCamInput::EDigitalInput;

    auto qinput = mQCarCamWrapper.open(digitalInput);

    EXPECT_EQ(digitalInput, qinput->input);
}

TEST_F(QCarCamWrapperTest, open_failed_handle)
{
    uint32_t numInputs = 1;
    qcarcam_input_t descriptor{QCARCAM_INPUT_TYPE_EXT_REAR,
                               "Rear",
                               "",
                               {{640, 480, 30.}},
                               1,
                               {QCARCAM_FMT_RGB_888},
                               1,
                               (QCARCAM_VERSION_MAJOR << 8) | (QCARCAM_VERSION_MINOR)};

    EXPECT_CALL(getQCarCamMock(), qcarcam_query_inputs(nullptr, 0, _))
        .WillOnce(DoAll(SetArgPointee<2>(numInputs), Return(QCARCAM_RET_OK)));
    EXPECT_CALL(getQCarCamMock(), qcarcam_query_inputs(_, 1, _))
        .WillOnce(DoAll(SetArgPointee<0>(descriptor), SetArgPointee<2>(numInputs),
                        Return(QCARCAM_RET_OK)));

    EXPECT_TRUE(mQCarCamWrapper.queryInputs());

    EXPECT_CALL(getQCarCamMock(), qcarcam_open(QCARCAM_INPUT_TYPE_EXT_REAR))
        .Times(OPEN_ATTEMPT)
        .WillRepeatedly(Return(nullptr));

    EXPECT_EQ(mQCarCamWrapper.open(EQCarCamInput::EDigitalInput), nullptr);
}

TEST_F(QCarCamWrapperTest, open_failed_input)
{
    uint32_t numInputs = 1;
    EXPECT_CALL(getQCarCamMock(), qcarcam_query_inputs(nullptr, 0, _))
        .Times(OPEN_ATTEMPT)
        .WillRepeatedly(DoAll(SetArgPointee<2>(numInputs), Return(QCARCAM_RET_FAILED)));

    EXPECT_FALSE(mQCarCamWrapper.queryInputs());

    EXPECT_CALL(getQCarCamMock(), qcarcam_open(QCARCAM_INPUT_TYPE_EXT_REAR)).Times(0);

    EXPECT_EQ(mQCarCamWrapper.open(EQCarCamInput::EDigitalInput), nullptr);
}

TEST_F(QCarCamWrapperTest, start_success)
{
    setUpQCarCam();
    EXPECT_CALL(getQCarCamMock(), qcarcam_start(HANDLER)).WillOnce(Return(QCARCAM_RET_OK));

    EXPECT_TRUE(mQCarCamWrapper.start());
}

TEST_F(QCarCamWrapperTest, start_failed)
{
    setUpQCarCam();

    EXPECT_CALL(getQCarCamMock(), qcarcam_start(HANDLER))
        .Times(ATTEMPT)
        .WillRepeatedly(Return(QCARCAM_RET_FAILED));

    EXPECT_FALSE(mQCarCamWrapper.start());
}

TEST_F(QCarCamWrapperTest, stop_success)
{
    setUpQCarCam();
    EXPECT_CALL(getQCarCamMock(), qcarcam_stop(HANDLER)).WillOnce(Return(QCARCAM_RET_OK));

    EXPECT_TRUE(mQCarCamWrapper.stop());
}

TEST_F(QCarCamWrapperTest, stop_failed)
{
    setUpQCarCam();

    EXPECT_CALL(getQCarCamMock(), qcarcam_stop(HANDLER))
        .Times(ATTEMPT)
        .WillRepeatedly(Return(QCARCAM_RET_FAILED));

    EXPECT_FALSE(mQCarCamWrapper.stop());
}

TEST_F(QCarCamWrapperTest, setBuffersInfo_success)
{
    setUpQCarCam();
    uint32_t testdescriptor = 1;
    VideoBuffersInfo buffers(Resolution16_t{20, 30}, QCARCAM_FMT_NV21);
    buffers.addBuffer(testdescriptor);
    qcarcam_buffers_t buffer;
    EXPECT_CALL(getQCarCamMock(), qcarcam_s_buffers(HANDLER, _))
        .WillOnce(DoAll(SaveArgPointee<1>(&buffer), Return(QCARCAM_RET_OK)));

    EXPECT_TRUE(mQCarCamWrapper.setBuffersInfo(buffers));

    EXPECT_NE(buffer.buffers, nullptr);
}

TEST_F(QCarCamWrapperTest, setBuffersInfo_failed)
{
    setUpQCarCam();
    uint32_t testdescriptor = 1;
    VideoBuffersInfo buffers(Resolution16_t{20, 30}, QCARCAM_FMT_NV21);
    buffers.addBuffer(testdescriptor);
    qcarcam_buffers_t buffer;

    EXPECT_CALL(getQCarCamMock(), qcarcam_s_buffers(HANDLER, _))
        .Times(ATTEMPT)
        .WillRepeatedly(DoAll(SaveArgPointee<1>(&buffer), Return(QCARCAM_RET_FAILED)));

    EXPECT_FALSE(mQCarCamWrapper.setBuffersInfo(buffers));
    EXPECT_NE(buffer.buffers, nullptr);
}

TEST_F(QCarCamWrapperTest, setEventMask_success)
{
    setUpQCarCam();
    qcarcam_param_value_t value;
    qcarcam_event_t events = static_cast<qcarcam_event_t>(
        QCARCAM_EVENT_FRAME_READY | QCARCAM_EVENT_INPUT_SIGNAL | QCARCAM_EVENT_ERROR);

    EXPECT_CALL(getQCarCamMock(), qcarcam_s_param(HANDLER, QCARCAM_PARAM_EVENT_MASK, _))
        .WillRepeatedly(DoAll(SaveArgPointee<2>(&value), Return(QCARCAM_RET_OK)));

    EXPECT_TRUE(mQCarCamWrapper.setEventMask(events));

    EXPECT_EQ(static_cast<uint32_t>(events), value.uint_value);
}

TEST_F(QCarCamWrapperTest, setEventMask_failed)
{
    setUpQCarCam();
    qcarcam_param_value_t value;
    qcarcam_event_t events = static_cast<qcarcam_event_t>(
        QCARCAM_EVENT_FRAME_READY | QCARCAM_EVENT_INPUT_SIGNAL | QCARCAM_EVENT_ERROR);

    EXPECT_CALL(getQCarCamMock(), qcarcam_s_param(HANDLER, QCARCAM_PARAM_EVENT_MASK, _))
        .Times(ATTEMPT)
        .WillRepeatedly(DoAll(SaveArgPointee<2>(&value), Return(QCARCAM_RET_FAILED)));

    EXPECT_FALSE(mQCarCamWrapper.setEventMask(events));

    EXPECT_EQ(static_cast<uint32_t>(events), value.uint_value);
}

TEST_F(QCarCamWrapperTest, setCallback_success)
{
    setUpQCarCam();

    qcarcam_param_value_t value;
    QCarCamCallback* callback = &QCarCamCallback::getInstance();

    EXPECT_CALL(getQCarCamMock(), qcarcam_s_param(HANDLER, QCARCAM_PARAM_EVENT_CB, _))
        .WillOnce(DoAll(SaveArgPointee<2>(&value), Return(QCARCAM_RET_OK)));

    EXPECT_TRUE(mQCarCamWrapper.setCallback(callback));

    EXPECT_NE(callback, nullptr);
}

TEST_F(QCarCamWrapperTest, setCallback_failed)
{
    setUpQCarCam();
    qcarcam_param_value_t value;
    QCarCamCallback* callback = nullptr;

    EXPECT_CALL(getQCarCamMock(), qcarcam_s_param(HANDLER, QCARCAM_PARAM_EVENT_CB, _))
        .Times(ATTEMPT)
        .WillRepeatedly(DoAll(SaveArgPointee<2>(&value), Return(QCARCAM_RET_FAILED)));

    EXPECT_FALSE(mQCarCamWrapper.setCallback(callback));

    EXPECT_EQ(callback, value.ptr_value);
}

TEST_F(QCarCamWrapperTest, getFrame_success)
{
    setUpQCarCam();
    using std::chrono_literals::operator""ms;
    std::chrono::nanoseconds timeout = 10ms;
    uint8_t index = 10;
    EXPECT_CALL(getQCarCamMock(), qcarcam_get_frame(HANDLER, _, timeout.count(), 0))
        .WillOnce(Return(QCARCAM_RET_OK));
    EXPECT_TRUE(mQCarCamWrapper.getFrame(index, timeout));
}

TEST_F(QCarCamWrapperTest, getFrame_failed)
{
    setUpQCarCam();
    using std::chrono_literals::operator""ms;
    std::chrono::nanoseconds timeout = 10ms;
    uint8_t index = 10;

    EXPECT_CALL(getQCarCamMock(), qcarcam_get_frame(HANDLER, _, timeout.count(), 0))
        .Times(FRAME_ATTEMPT)
        .WillRepeatedly(Return(QCARCAM_RET_FAILED));

    EXPECT_FALSE(mQCarCamWrapper.getFrame(index, timeout));
}

TEST_F(QCarCamWrapperTest, releaseFrame_success)
{
    setUpQCarCam();
    uint8_t idx = 1;
    EXPECT_CALL(getQCarCamMock(), qcarcam_release_frame(HANDLER, idx))
        .WillOnce(Return(QCARCAM_RET_OK));

    EXPECT_TRUE(mQCarCamWrapper.releaseFrame(idx));
}

TEST_F(QCarCamWrapperTest, releaseFrame_failed)
{
    setUpQCarCam();
    uint8_t idx = 1;

    EXPECT_CALL(getQCarCamMock(), qcarcam_release_frame(HANDLER, idx))
        .Times(FRAME_ATTEMPT)
        .WillRepeatedly(Return(QCARCAM_RET_FAILED));

    EXPECT_FALSE(mQCarCamWrapper.releaseFrame(idx));
}

TEST_F(QCarCamWrapperTest, close_success)
{
    setUpQCarCam();
    EXPECT_CALL(getQCarCamMock(), qcarcam_close(HANDLER)).WillOnce(Return(QCARCAM_RET_OK));

    EXPECT_TRUE(mQCarCamWrapper.close());
}

TEST_F(QCarCamWrapperTest, close_failed)
{
    setUpQCarCam();

    EXPECT_CALL(getQCarCamMock(), qcarcam_close(HANDLER)).WillOnce(Return(QCARCAM_RET_FAILED));

    EXPECT_FALSE(mQCarCamWrapper.close());
}

TEST_F(QCarCamWrapperTest, uninitialize_success)
{
    setUpQCarCam();
    EXPECT_CALL(getQCarCamMock(), qcarcam_uninitialize()).WillOnce(Return(QCARCAM_RET_OK));

    EXPECT_TRUE(mQCarCamWrapper.uninitialize());
}

TEST_F(QCarCamWrapperTest, uninitialize_failed)
{
    setUpQCarCam();

    EXPECT_CALL(getQCarCamMock(), qcarcam_uninitialize()).WillOnce(Return(QCARCAM_RET_FAILED));

    EXPECT_FALSE(mQCarCamWrapper.uninitialize());
}

TEST_F(QCarCamWrapperTest, uninitialize_failed_not_initialized)
{
    EXPECT_CALL(getQCarCamMock(), qcarcam_uninitialize()).Times(0);

    EXPECT_FALSE(mQCarCamWrapper.uninitialize());
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
