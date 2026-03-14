/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Formater.h"

#include <gtest/gtest.h>

#include <string>
#include <vector>

namespace {

enum class SomeEnum : int {
    FIELD_1 = 0x00,
    FIELD_2,
    FIELD_3,
    FIELD_4 = -1,
    FIELD_5 = -2,
};

std::string castFunc(const SomeEnum& item) { return std::to_string(static_cast<int>(item)); }

}  // namespace

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace common {

using namespace testing;

class FormaterTest : public Test {
protected:
    void SetUp() override {}
    void TearDown() override {}

    const std::string mEmptyString{""};
    const std::string mFullString{"SomeString"};

    const std::vector<int> mEmptyVectorInt{};
    const std::vector<int> mFullVectorInt{0, 1, 2, -1, -2};

    const std::vector<int8_t> mFullVectorInt8{0, 1, 2, -1, -2};
    const std::vector<uint8_t> mFullVectorUInt8{0, 1, 2, 0xFF};

    const std::vector<SomeEnum> mEmptyVectorEnum{};
    const std::vector<SomeEnum> mFullVectorEnum{SomeEnum::FIELD_1, SomeEnum::FIELD_2,
                                                SomeEnum::FIELD_3, SomeEnum::FIELD_4,
                                                SomeEnum::FIELD_5};

    const std::string mResultEmptyString{""};
    const std::string mResultFullString{"SomeString"};

    const std::string mResultEmptyVector{"[]"};
    const std::string mResultFullVector{"[0, 1, 2, -1, -2]"};
    const std::string mResultFullUVector{"[0, 1, 2, 255]"};
};

TEST_F(FormaterTest, formatCollection)
{
    ASSERT_EQ(mResultEmptyVector, formatCollection(mEmptyVectorInt));
    ASSERT_EQ(mResultFullVector, formatCollection(mFullVectorInt));
    ASSERT_EQ(mResultFullVector, formatCollection(mFullVectorInt8));
    ASSERT_EQ(mResultFullUVector, formatCollection(mFullVectorUInt8));
    ASSERT_EQ(mResultFullVector, formatCollection(mFullVectorEnum, castFunc));

    ASSERT_EQ(mResultEmptyString + mResultEmptyVector,
              formatCollection(mEmptyString, mEmptyVectorInt));
    ASSERT_EQ(mResultEmptyString + mResultFullVector,
              formatCollection(mEmptyString, mFullVectorInt));
    ASSERT_EQ(mResultEmptyString + mResultFullVector,
              formatCollection(mEmptyString, mFullVectorInt8));
    ASSERT_EQ(mResultEmptyString + mResultFullUVector,
              formatCollection(mEmptyString, mFullVectorUInt8));
    ASSERT_EQ(mResultEmptyString + mResultFullVector,
              formatCollection(mEmptyString, mFullVectorEnum, castFunc));

    ASSERT_EQ(mResultFullString + mResultEmptyVector,
              formatCollection(mFullString, mEmptyVectorInt));
    ASSERT_EQ(mResultFullString + mResultFullVector, formatCollection(mFullString, mFullVectorInt));
    ASSERT_EQ(mResultFullString + mResultFullVector,
              formatCollection(mFullString, mFullVectorInt8));
    ASSERT_EQ(mResultFullString + mResultFullUVector,
              formatCollection(mFullString, mFullVectorUInt8));
    ASSERT_EQ(mResultFullString + mResultFullVector,
              formatCollection(mFullString, mFullVectorEnum, castFunc));
}

}  // namespace common
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
