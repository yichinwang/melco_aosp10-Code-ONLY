/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <climits>
#include <memory>
#include <stdlib.h>
#include <time.h>

#include <gtest/gtest.h>

#include <ChangeSignalBuilder.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using namespace testing;

class ChangeSignalBuilderTest : public Test {
public:
    ~ChangeSignalBuilderTest();

protected:
    ChangeSignalBuilder mChangeSignalBuilder;
};

ChangeSignalBuilderTest::~ChangeSignalBuilderTest(){};

TEST_F(ChangeSignalBuilderTest, trigger_all_destructors_for_different_memory_types)
{
    auto changeSignalBuilder{std::make_unique<ChangeSignalBuilder>()};
}

TEST_F(ChangeSignalBuilderTest, build)
{
    srand(static_cast<unsigned int>(time(nullptr)));

    uint8_t givenSigIdU = rand() % 255 + 1;
    uint8_t givenSigIdL = rand() % 255 + 1;
    uint8_t givenData1 = rand() % 255 + 1;
    uint8_t givenData2 = rand() % 255 + 1;
    uint8_t givenData3 = rand() % 255 + 1;

    uint16_t givenSignalId = static_cast<uint16_t>(givenSigIdU << 8 | givenSigIdL);
    std::vector<uint8_t> givenSignal{givenSigIdU, givenSigIdL, 3,
                                     givenData3,  givenData2,  givenData1};

    std::vector<uint8_t> resultSignal =
        mChangeSignalBuilder.build({givenData1, givenData2, givenData3}, givenSignalId);

    ASSERT_EQ(givenSignal, resultSignal);
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
