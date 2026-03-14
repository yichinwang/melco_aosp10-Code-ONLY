/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SignalNameConverter.h"

#include "gmock/gmock.h"
#include "gtest/gtest.h"

#include <string>

using ::testing::Eq;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace common {

class SignalNameConverterTest : public ::testing::Test {
public:
    SignalNameConverterTest()
        : mDelim{","}
        , mChannelName{"sample_channel_name_1"}
        , mFrameName{"sample_frame_name_1"}
        , mSignalName{"sample_signal_name_1"}
    {
    }

    ~SignalNameConverterTest();

    const std::string mDelim;

    const std::string mChannelName;
    const std::string mFrameName;
    const std::string mSignalName;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
SignalNameConverterTest::~SignalNameConverterTest() {}

TEST_F(SignalNameConverterTest, assembleFullName_method_must_assemble_correct_name)
{
    const auto expectedName{mChannelName + mDelim + mFrameName + mDelim + mSignalName};
    const auto name{SignalNameConverter::assembleFullName(mChannelName, mFrameName, mSignalName)};
    EXPECT_THAT(name, Eq(expectedName));
}

TEST_F(SignalNameConverterTest,
       disassembleFullName_method_must_disassemble_correctly_if_input_name_is_correct)
{
    const auto expectedName{mChannelName + mDelim + mFrameName + mDelim + mSignalName};
    SignalNameConverter::SignalName signalName;
    const auto validity{SignalNameConverter::disassembleFullName(expectedName, signalName)};

    ASSERT_THAT(validity, Eq(true));
    EXPECT_THAT(signalName.channelName, Eq(mChannelName));
    EXPECT_THAT(signalName.frameName, Eq(mFrameName));
    EXPECT_THAT(signalName.signalName, Eq(mSignalName));
}

TEST_F(SignalNameConverterTest,
       disassembleFullName_method_must_disassemble_correctly_if_input_name_has_delimiters_only)
{
    const auto expectedName{"" + mDelim + "" + mDelim + ""};
    SignalNameConverter::SignalName signalName;
    const auto validity{SignalNameConverter::disassembleFullName(expectedName, signalName)};

    ASSERT_THAT(validity, Eq(true));
    EXPECT_THAT(signalName.channelName.length(), Eq(std::string::size_type{0}));
    EXPECT_THAT(signalName.frameName.length(), Eq(std::string::size_type{0}));
    EXPECT_THAT(signalName.signalName.length(), Eq(std::string::size_type{0}));
}

TEST_F(SignalNameConverterTest,
       disassembleFullName_notifies_invalid_name_if_input_name_is_missing_delimiters)
{
    const auto expectedName{mChannelName + mFrameName + mDelim + mSignalName};
    SignalNameConverter::SignalName signalName;
    const auto validity{SignalNameConverter::disassembleFullName(expectedName, signalName)};

    ASSERT_THAT(validity, Eq(false));
}

}  // namespace common
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
