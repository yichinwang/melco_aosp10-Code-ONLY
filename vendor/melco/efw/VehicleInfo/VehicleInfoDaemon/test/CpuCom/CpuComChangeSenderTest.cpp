/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CpuComChangeSender.h"

#include <mock/mock_CpuCom.h>

#include <gtest/gtest.h>

#include <memory>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

static const common::CpuCommand CHANGE_REQUEST_COMMAND{0xF9, 0x0E};

using namespace testing;

class CpuComChangeSenderTest : public Test {
public:
    ~CpuComChangeSenderTest();

    CpuComChangeSenderTest()
        : mockCpuCom{std::make_shared<cpucom::mock_ICpuCom>()}
    {
    }

    std::shared_ptr<cpucom::mock_ICpuCom> mockCpuCom;
};

/*
 * Define empty destructor to avoid out-of-line definition warning.
 */
CpuComChangeSenderTest::~CpuComChangeSenderTest() {}

TEST_F(CpuComChangeSenderTest, trigger_all_destructors_for_different_memory_types)
{
    auto cpuComChangeSender{std::make_unique<CpuComChangeSender>(mockCpuCom)};
}

TEST_F(CpuComChangeSenderTest, sendData)
{
    CpuComChangeSender cpuComChangeSender{mockCpuCom};
    std::vector<uint8_t> testData = {0x01, 0x02, 0x03};
    EXPECT_CALL(*mockCpuCom, send(CHANGE_REQUEST_COMMAND, testData)).Times(1);

    cpuComChangeSender.send(testData);
}

TEST_F(CpuComChangeSenderTest, sendEmptyData)
{
    CpuComChangeSender cpuComChangeSender{mockCpuCom};
    std::vector<uint8_t> testData = {};
    EXPECT_CALL(*mockCpuCom, send(CHANGE_REQUEST_COMMAND, testData)).Times(1);

    cpuComChangeSender.send(testData);
}

TEST_F(CpuComChangeSenderTest, cpuComIsNullptr)
{
    CpuComChangeSender cpuComChangeSender{nullptr};
    std::vector<uint8_t> testData = {0x01, 0x02, 0x03};
    EXPECT_CALL(*mockCpuCom, send(CHANGE_REQUEST_COMMAND, testData)).Times(0);

    cpuComChangeSender.send(testData);
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
