#include "AndroidProperty.h"

#include "Utils/Actions.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {
AndroidProperty::~AndroidProperty()
{
    if (mPropertySetsExpected) {
        ADD_FAILURE() << "Error: property_set(\"" << mName.c_str() << "\") was called "
                      << mPropertySetsExpected << " times less than expected";
    }

    if (mPropertyGetsExpected) {
        ADD_FAILURE() << "Error: property_get(\"" << mName.c_str() << "\") was called "
                      << mPropertyGetsExpected << " times less than expected";
    }
}

void AndroidProperty::expectSet(const std::string value)
{
    mPropertySetsExpected++;
    EXPECT_CALL(getAndroidInitMock(), property_set(StrEq(mName.c_str()), StrEq(value.c_str())))
        .WillOnce(
            DoAll(testing::InvokeUnrelated([this]() { mPropertySetsExpected--; }), Return(0)));
}

void AndroidProperty::expectGet(const std::string value)
{
    mPropertyGetsExpected++;
    EXPECT_CALL(getAndroidInitMock(), property_get(StrEq(mName.c_str()), _, _))
        .WillOnce(DoAll(::testing::SetCStringArg<1>(value.c_str()),
                        testing::InvokeUnrelated([this]() { mPropertyGetsExpected--; }),
                        Return(value.size())));
}

void AndroidProperty::expectGetFalse()
{
    EXPECT_CALL(getAndroidInitMock(), property_get(StrEq(mName.c_str()), _, _))
        .WillRepeatedly(Return(0));
}
}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
