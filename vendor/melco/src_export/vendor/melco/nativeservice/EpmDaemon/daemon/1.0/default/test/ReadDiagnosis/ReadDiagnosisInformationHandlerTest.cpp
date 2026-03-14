/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ReadDiagnosisInformationHandler.h"

#include "EGetCountersError.h"
#include "MockAvnuCountersLogger.h"
#include "MockGetCountersRequestSender.h"
#include "MockSystemLogReader.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

using ::testing::_;
using ::testing::NiceMock;
using ::testing::Test;

class ReadDiagnosisInformationHandlerTest : public Test {
public:
    ReadDiagnosisInformationHandlerTest()
        : mReadDiagnosisInformationHandler{
              std::make_shared<ReadDiagnosisInformationHandler>(mMockGetCountersRequestSender,
                                                                mMockAvnuCountersLogger,
                                                                mMockSystemLogReader)}
    {
        mReadDiagnosisInformationHandler->updateCurrentLogFileSize(LOGFILE_SIZE);
    }

protected:
    static constexpr uint32_t LOGFILE_SIZE{10};

    NiceMock<MockGetCountersRequestSender> mMockGetCountersRequestSender;
    NiceMock<MockAvnuCountersLogger> mMockAvnuCountersLogger;
    NiceMock<MockSystemLogReader> mMockSystemLogReader;
    std::shared_ptr<ReadDiagnosisInformationHandler> mReadDiagnosisInformationHandler;
};

TEST_F(ReadDiagnosisInformationHandlerTest, onReceive_first_time)
{
    const AvnuCounters TEST_COUNTERS{std::vector<uint32_t>(AVNU_COUNTERS_INPUT_VECTOR_SIZE, 0)};
    const std::map<ECounterGroup, AvnuCounters> TEST_DATA{
        {ECounterGroup::AVB_INTERFACE, TEST_COUNTERS},
        {ECounterGroup::CLOCK_DOMAIN, TEST_COUNTERS},
        {ECounterGroup::STREAM_INPUT, TEST_COUNTERS},
    };

    EXPECT_CALL(mMockGetCountersRequestSender, sendGetCountersRequest(_)).Times(1);

    mReadDiagnosisInformationHandler->onReceive(TEST_DATA);
}

TEST_F(ReadDiagnosisInformationHandlerTest, onGetCountersResponse_no_changes)
{
    const AvnuCounters TEST_COUNTERS{std::vector<uint32_t>(AVNU_COUNTERS_INPUT_VECTOR_SIZE, 0)};
    const std::map<ECounterGroup, AvnuCounters> TEST_DATA{
        {ECounterGroup::AVB_INTERFACE, TEST_COUNTERS},
        {ECounterGroup::CLOCK_DOMAIN, TEST_COUNTERS},
        {ECounterGroup::STREAM_INPUT, TEST_COUNTERS},
    };
    const std::vector<uint32_t> TEST_COMO_COUNTERS(6, 1);
    mReadDiagnosisInformationHandler->onReceive(TEST_DATA);
    mReadDiagnosisInformationHandler->onGetCountersResponse(0, 0, 0, TEST_COMO_COUNTERS);
    mReadDiagnosisInformationHandler->onReceive(TEST_DATA);

    EXPECT_CALL(mMockAvnuCountersLogger, logCounters(_, _, _, _)).Times(0);
    EXPECT_CALL(mMockSystemLogReader, readSystemLog(LOGFILE_SIZE)).Times(1);

    mReadDiagnosisInformationHandler->onGetCountersResponse(0, 0, 0, TEST_COMO_COUNTERS);
}

TEST_F(ReadDiagnosisInformationHandlerTest, onGetCountersResponse_FramesTx_changed)
{
    const AvnuCounters TEST_COUNTERS{std::vector<uint32_t>(AVNU_COUNTERS_INPUT_VECTOR_SIZE, 0)};
    const std::map<ECounterGroup, AvnuCounters> TEST_DATA{
        {ECounterGroup::AVB_INTERFACE, TEST_COUNTERS},
        {ECounterGroup::CLOCK_DOMAIN, TEST_COUNTERS},
        {ECounterGroup::STREAM_INPUT, TEST_COUNTERS},
    };
    std::vector<uint32_t> TEST_COMO_COUNTERS(6, 1);
    mReadDiagnosisInformationHandler->onReceive(TEST_DATA);
    mReadDiagnosisInformationHandler->onGetCountersResponse(0, 0, 0, TEST_COMO_COUNTERS);
    mReadDiagnosisInformationHandler->onReceive(TEST_DATA);

    EXPECT_CALL(mMockAvnuCountersLogger, logCounters(_, _, _, _)).Times(1);
    EXPECT_CALL(mMockSystemLogReader, readSystemLog(LOGFILE_SIZE)).Times(1);

    TEST_COMO_COUNTERS[5] = 0xFF;
    mReadDiagnosisInformationHandler->onGetCountersResponse(0, 0, 0, TEST_COMO_COUNTERS);
}

TEST_F(ReadDiagnosisInformationHandlerTest, onGetCountersResponse_AvbInterface_changed)
{
    const AvnuCounters TEST_COUNTERS1{std::vector<uint32_t>(AVNU_COUNTERS_INPUT_VECTOR_SIZE, 0)};
    const AvnuCounters TEST_COUNTERS2{
        std::vector<uint32_t>(AVNU_COUNTERS_INPUT_VECTOR_SIZE, 0xFFFF)};
    const std::map<ECounterGroup, AvnuCounters> TEST_DATA1{
        {ECounterGroup::AVB_INTERFACE, TEST_COUNTERS1},
        {ECounterGroup::CLOCK_DOMAIN, TEST_COUNTERS1},
        {ECounterGroup::STREAM_INPUT, TEST_COUNTERS1},
    };
    const std::map<ECounterGroup, AvnuCounters> TEST_DATA2{
        {ECounterGroup::AVB_INTERFACE, TEST_COUNTERS2},
        {ECounterGroup::CLOCK_DOMAIN, TEST_COUNTERS1},
        {ECounterGroup::STREAM_INPUT, TEST_COUNTERS1},
    };
    std::vector<uint32_t> TEST_COMO_COUNTERS(6, 1);
    mReadDiagnosisInformationHandler->onReceive(TEST_DATA1);
    mReadDiagnosisInformationHandler->onGetCountersResponse(0, 0, 0, TEST_COMO_COUNTERS);
    mReadDiagnosisInformationHandler->onReceive(TEST_DATA2);

    EXPECT_CALL(mMockAvnuCountersLogger, logCounters(_, _, _, _)).Times(1);
    EXPECT_CALL(mMockSystemLogReader, readSystemLog(LOGFILE_SIZE)).Times(1);

    mReadDiagnosisInformationHandler->onGetCountersResponse(0, 0, 0, TEST_COMO_COUNTERS);
}

TEST_F(ReadDiagnosisInformationHandlerTest, onGetCountersResponse_AvbInterface_FramesTx_changed)
{
    const AvnuCounters TEST_COUNTERS1{std::vector<uint32_t>(AVNU_COUNTERS_INPUT_VECTOR_SIZE, 0)};
    const AvnuCounters TEST_COUNTERS2{
        std::vector<uint32_t>(AVNU_COUNTERS_INPUT_VECTOR_SIZE, 0xFFFF)};
    const std::map<ECounterGroup, AvnuCounters> TEST_DATA1{
        {ECounterGroup::AVB_INTERFACE, TEST_COUNTERS1},
        {ECounterGroup::CLOCK_DOMAIN, TEST_COUNTERS1},
        {ECounterGroup::STREAM_INPUT, TEST_COUNTERS1},
    };
    const std::map<ECounterGroup, AvnuCounters> TEST_DATA2{
        {ECounterGroup::AVB_INTERFACE, TEST_COUNTERS2},
        {ECounterGroup::CLOCK_DOMAIN, TEST_COUNTERS1},
        {ECounterGroup::STREAM_INPUT, TEST_COUNTERS1},
    };
    std::vector<uint32_t> TEST_COMO_COUNTERS(6, 1);
    mReadDiagnosisInformationHandler->onReceive(TEST_DATA1);
    mReadDiagnosisInformationHandler->onGetCountersResponse(0, 0, 0, TEST_COMO_COUNTERS);
    mReadDiagnosisInformationHandler->onReceive(TEST_DATA2);

    EXPECT_CALL(mMockAvnuCountersLogger, logCounters(_, _, _, _)).Times(2);
    EXPECT_CALL(mMockSystemLogReader, readSystemLog(LOGFILE_SIZE)).Times(1);

    TEST_COMO_COUNTERS[5] = 0xFF;
    mReadDiagnosisInformationHandler->onGetCountersResponse(0, 0, 0, TEST_COMO_COUNTERS);
}

TEST_F(ReadDiagnosisInformationHandlerTest, onGetCountersResponse_all_changed)
{
    const AvnuCounters TEST_COUNTERS1{std::vector<uint32_t>(AVNU_COUNTERS_INPUT_VECTOR_SIZE, 0)};
    const AvnuCounters TEST_COUNTERS2{
        std::vector<uint32_t>(AVNU_COUNTERS_INPUT_VECTOR_SIZE, 0xFFFF)};
    const std::map<ECounterGroup, AvnuCounters> TEST_DATA1{
        {ECounterGroup::AVB_INTERFACE, TEST_COUNTERS1},
        {ECounterGroup::CLOCK_DOMAIN, TEST_COUNTERS1},
        {ECounterGroup::STREAM_INPUT, TEST_COUNTERS1},
    };
    const std::map<ECounterGroup, AvnuCounters> TEST_DATA2{
        {ECounterGroup::AVB_INTERFACE, TEST_COUNTERS2},
        {ECounterGroup::CLOCK_DOMAIN, TEST_COUNTERS2},
        {ECounterGroup::STREAM_INPUT, TEST_COUNTERS2},
    };
    std::vector<uint32_t> TEST_COMO_COUNTERS(6, 1);
    mReadDiagnosisInformationHandler->onReceive(TEST_DATA1);
    mReadDiagnosisInformationHandler->onGetCountersResponse(0, 0, 0, TEST_COMO_COUNTERS);
    mReadDiagnosisInformationHandler->onReceive(TEST_DATA2);

    EXPECT_CALL(mMockAvnuCountersLogger, logCounters(_, _, _, _)).Times(3);
    EXPECT_CALL(mMockSystemLogReader, readSystemLog(LOGFILE_SIZE)).Times(1);

    TEST_COMO_COUNTERS[5] = 0xFF;
    mReadDiagnosisInformationHandler->onGetCountersResponse(0, 0, 0, TEST_COMO_COUNTERS);
}

TEST_F(ReadDiagnosisInformationHandlerTest, onGetCountersResponse_avnu_counters_receive_error)
{
    const AvnuCounters TEST_COUNTERS1{std::vector<uint32_t>(AVNU_COUNTERS_INPUT_VECTOR_SIZE, 0)};
    const AvnuCounters TEST_COUNTERS2{
        std::vector<uint32_t>(AVNU_COUNTERS_INPUT_VECTOR_SIZE, 0xFFFF)};
    const std::map<ECounterGroup, AvnuCounters> TEST_DATA1{
        {ECounterGroup::AVB_INTERFACE, TEST_COUNTERS1},
        {ECounterGroup::CLOCK_DOMAIN, TEST_COUNTERS1},
        {ECounterGroup::STREAM_INPUT, TEST_COUNTERS1},
    };
    const std::map<ECounterGroup, AvnuCounters> TEST_DATA2{
        // AVB_INTERFACE counters was not received because
        // of an error, so it is considered unchanged
        {ECounterGroup::CLOCK_DOMAIN, TEST_COUNTERS2},
        {ECounterGroup::STREAM_INPUT, TEST_COUNTERS2},
    };
    std::vector<uint32_t> TEST_COMO_COUNTERS(6, 1);
    mReadDiagnosisInformationHandler->onReceive(TEST_DATA1);
    mReadDiagnosisInformationHandler->onGetCountersResponse(0, 0, 0, TEST_COMO_COUNTERS);
    mReadDiagnosisInformationHandler->onReceive(TEST_DATA2);

    EXPECT_CALL(mMockAvnuCountersLogger, logCounters(_, _, _, _)).Times(2);
    EXPECT_CALL(mMockSystemLogReader, readSystemLog(LOGFILE_SIZE)).Times(1);

    TEST_COMO_COUNTERS[5] = 0xFF;
    mReadDiagnosisInformationHandler->onGetCountersResponse(0, 0, 0, TEST_COMO_COUNTERS);
}

TEST_F(ReadDiagnosisInformationHandlerTest, onGetCountersError)
{
    const AvnuCounters TEST_COUNTERS1{std::vector<uint32_t>(AVNU_COUNTERS_INPUT_VECTOR_SIZE, 0)};
    const AvnuCounters TEST_COUNTERS2{
        std::vector<uint32_t>(AVNU_COUNTERS_INPUT_VECTOR_SIZE, 0xFFFF)};
    const std::map<ECounterGroup, AvnuCounters> TEST_DATA1{
        {ECounterGroup::AVB_INTERFACE, TEST_COUNTERS1},
        {ECounterGroup::CLOCK_DOMAIN, TEST_COUNTERS1},
        {ECounterGroup::STREAM_INPUT, TEST_COUNTERS1},
    };
    const std::map<ECounterGroup, AvnuCounters> TEST_DATA2{
        {ECounterGroup::AVB_INTERFACE, TEST_COUNTERS2},
        {ECounterGroup::CLOCK_DOMAIN, TEST_COUNTERS2},
        {ECounterGroup::STREAM_INPUT, TEST_COUNTERS2},
    };
    std::vector<uint32_t> TEST_COMO_COUNTERS(6, 1);
    mReadDiagnosisInformationHandler->onReceive(TEST_DATA1);
    mReadDiagnosisInformationHandler->onGetCountersResponse(0, 0, 0, TEST_COMO_COUNTERS);
    mReadDiagnosisInformationHandler->onReceive(TEST_DATA2);

    EXPECT_CALL(mMockAvnuCountersLogger, logCounters(_, _, _, _)).Times(3);
    EXPECT_CALL(mMockSystemLogReader, readSystemLog(LOGFILE_SIZE)).Times(1);

    mReadDiagnosisInformationHandler->onGetCountersError(0, EGetCountersError::NOT_FOUND);
}

TEST_F(ReadDiagnosisInformationHandlerTest, onGetCountersTimeout)
{
    const AvnuCounters TEST_COUNTERS1{std::vector<uint32_t>(AVNU_COUNTERS_INPUT_VECTOR_SIZE, 0)};
    const AvnuCounters TEST_COUNTERS2{
        std::vector<uint32_t>(AVNU_COUNTERS_INPUT_VECTOR_SIZE, 0xFFFF)};
    const std::map<ECounterGroup, AvnuCounters> TEST_DATA1{
        {ECounterGroup::AVB_INTERFACE, TEST_COUNTERS1},
        {ECounterGroup::CLOCK_DOMAIN, TEST_COUNTERS1},
        {ECounterGroup::STREAM_INPUT, TEST_COUNTERS1},
    };
    const std::map<ECounterGroup, AvnuCounters> TEST_DATA2{
        {ECounterGroup::AVB_INTERFACE, TEST_COUNTERS2},
        {ECounterGroup::CLOCK_DOMAIN, TEST_COUNTERS2},
        {ECounterGroup::STREAM_INPUT, TEST_COUNTERS2},
    };
    std::vector<uint32_t> TEST_COMO_COUNTERS(6, 1);
    mReadDiagnosisInformationHandler->onReceive(TEST_DATA1);
    mReadDiagnosisInformationHandler->onGetCountersResponse(0, 0, 0, TEST_COMO_COUNTERS);
    mReadDiagnosisInformationHandler->onReceive(TEST_DATA2);

    EXPECT_CALL(mMockAvnuCountersLogger, logCounters(_, _, _, _)).Times(3);
    EXPECT_CALL(mMockSystemLogReader, readSystemLog(LOGFILE_SIZE)).Times(1);

    mReadDiagnosisInformationHandler->onGetCountersTimeout(0);
}

TEST_F(ReadDiagnosisInformationHandlerTest, onGetCountersResponse_invalid_size_exceeds_max_size)
{
    const AvnuCounters TEST_COUNTERS{std::vector<uint32_t>(AVNU_COUNTERS_INPUT_VECTOR_SIZE, 0)};
    const std::map<ECounterGroup, AvnuCounters> TEST_DATA{
        {ECounterGroup::AVB_INTERFACE, TEST_COUNTERS},
        {ECounterGroup::CLOCK_DOMAIN, TEST_COUNTERS},
        {ECounterGroup::STREAM_INPUT, TEST_COUNTERS},
    };
    const std::vector<uint32_t> TEST_COMO_COUNTERS(6, 1);
    mReadDiagnosisInformationHandler->onReceive(TEST_DATA);

    // Set file size that exceeds normal value
    mReadDiagnosisInformationHandler->updateCurrentLogFileSize(0xFFFF);

    EXPECT_CALL(mMockSystemLogReader, readSystemLog(_)).Times(0);

    mReadDiagnosisInformationHandler->onGetCountersResponse(0, 0, 0, TEST_COMO_COUNTERS);
}

TEST_F(ReadDiagnosisInformationHandlerTest, onGetCountersResponse_invalid_size_less_minimum_size)
{
    const AvnuCounters TEST_COUNTERS{std::vector<uint32_t>(AVNU_COUNTERS_INPUT_VECTOR_SIZE, 0)};
    const std::map<ECounterGroup, AvnuCounters> TEST_DATA{
        {ECounterGroup::AVB_INTERFACE, TEST_COUNTERS},
        {ECounterGroup::CLOCK_DOMAIN, TEST_COUNTERS},
        {ECounterGroup::STREAM_INPUT, TEST_COUNTERS},
    };
    const std::vector<uint32_t> TEST_COMO_COUNTERS(6, 1);
    mReadDiagnosisInformationHandler->onReceive(TEST_DATA);

    // Set file size that exceeds normal value
    mReadDiagnosisInformationHandler->updateCurrentLogFileSize(0);

    EXPECT_CALL(mMockSystemLogReader, readSystemLog(_)).Times(0);

    mReadDiagnosisInformationHandler->onGetCountersResponse(0, 0, 0, TEST_COMO_COUNTERS);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
