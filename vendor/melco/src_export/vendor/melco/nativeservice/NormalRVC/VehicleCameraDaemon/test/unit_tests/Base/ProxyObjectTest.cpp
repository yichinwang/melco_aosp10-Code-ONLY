/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Base/ProxyObject.h"
#include <gtest/gtest.h>

using namespace com::mitsubishielectric::ahu::normalrvc;

using std::make_shared;
using std::shared_ptr;

class ProxyObjectTest : public ::testing::Test {
protected:
    ProxyObjectTest()
        : mProxyObject{make_shared<int>(5)}
    {
    }

    ProxyObject<shared_ptr<int>> mProxyObject;
};

TEST_F(ProxyObjectTest, InvokeFunctionBranchTest)
{
    bool gotCalled = false;
    auto func = [&gotCalled](shared_ptr<int> a) { gotCalled = true; };

    // .:: invoke with mObject != nullptr
    mProxyObject.invoke(func);
    ASSERT_TRUE(gotCalled);

    // .:: invoke with mObject == nullptr
    gotCalled = false;
    mProxyObject.reset();
    mProxyObject.invoke(func);
    ASSERT_FALSE(gotCalled);
}
