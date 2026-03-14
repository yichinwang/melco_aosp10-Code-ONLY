/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// If NDEBUG is defined as a macro name at the point in the source code
// where <cassert> is included, then assert does nothing.
// undef NDEBUG to test that asserts work.
#ifdef NDEBUG
#undef NDEBUG
#endif  // NDEBUG

#include "StateMachine.h"
#include "gtest/gtest.h"

#include <memory>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace common {

enum class TestEvent { Pass, Fail };

struct TestContext {
    int counter;
};

class StateMachineTest : public ::testing::Test {
public:
    void SetUp()
    {
        tc.counter = 0;
        fst.reset(new FiniteStateMachine<TestEvent, TestContext>());
    }

    void TearDown() {}

    TestContext tc;
    std::unique_ptr<FiniteStateMachine<TestEvent, TestContext>> fst;
};

TestEvent IncreaseCounter(TestContext& c)
{
    c.counter++;
    return TestEvent::Pass;
}

TestEvent ResetCounter(TestContext& c)
{
    c.counter = -1;
    return TestEvent::Fail;
}

TestEvent PassState(TestContext&) { return TestEvent::Pass; }

TestEvent FailState(TestContext&) { return TestEvent::Fail; }

TEST_F(StateMachineTest, MachineFinishesThroughPassState)
{
    fst->addState("begin", PassState);
    fst->addState("midle", IncreaseCounter);
    fst->addState("end", PassState);
    fst->addState("error", ResetCounter);
    fst->setInitialState("begin");
    fst->setFinalState("end");
    fst->addTransition("begin", TestEvent::Pass, "midle");
    fst->addTransition("begin", TestEvent::Fail, "error");
    fst->addTransition("midle", TestEvent::Pass, "end");
    fst->addTransition("midle", TestEvent::Fail, "error");
    fst->addTransition("error", TestEvent::Pass, "end");
    fst->addTransition("error", TestEvent::Fail, "end");
    fst->run(tc);
    EXPECT_EQ(tc.counter, 1);
}

TEST_F(StateMachineTest, MachineFinishesThroughFailState)
{
    fst->addState("begin", FailState);
    fst->addState("midle", IncreaseCounter);
    fst->addState("end", PassState);
    fst->addState("error", ResetCounter);
    fst->setInitialState("begin");
    fst->setFinalState("end");
    fst->addTransition("begin", TestEvent::Pass, "midle");
    fst->addTransition("begin", TestEvent::Fail, "error");
    fst->addTransition("midle", TestEvent::Pass, "end");
    fst->addTransition("midle", TestEvent::Fail, "error");
    fst->addTransition("error", TestEvent::Pass, "end");
    fst->addTransition("error", TestEvent::Fail, "end");
    fst->run(tc);
    EXPECT_EQ(tc.counter, -1);
}

using StateMachineTestDeathTest = StateMachineTest;

TEST_F(StateMachineTestDeathTest, RunMachineWithOutFinalState)
{
    fst->addState("begin", PassState);
    fst->addState("end", PassState);
    fst->addTransition("begin", TestEvent::Pass, "end");
    fst->setInitialState("begin");
    ASSERT_DEATH(fst->run(tc), "");
}

TEST_F(StateMachineTestDeathTest, RunMachineWithOutInitialState)
{
    fst->addState("begin", PassState);
    fst->addState("end", PassState);
    fst->addTransition("begin", TestEvent::Pass, "end");
    fst->setFinalState("end");
    ASSERT_DEATH(fst->run(tc), "");
}

TEST_F(StateMachineTestDeathTest, RunMachineWithOutAnyTransition)
{
    fst->addState("begin", PassState);
    fst->addState("end", PassState);
    fst->setInitialState("begin");
    fst->setFinalState("end");
    ASSERT_DEATH(fst->run(tc), "");
}

TEST_F(StateMachineTestDeathTest, TryAddTransitionWithInvalidAfterState)
{
    fst->addState("begin", PassState);
    fst->addState("end", PassState);
    fst->setInitialState("begin");
    fst->setFinalState("end");
    ASSERT_DEATH(fst->addTransition("begin", TestEvent::Fail, "FAKE"), "");
}

TEST_F(StateMachineTestDeathTest, TryAddTransitionWithInvalidBeforeState)
{
    fst->addState("begin", PassState);
    fst->addState("end", PassState);
    fst->setInitialState("begin");
    fst->setFinalState("end");
    ASSERT_DEATH(fst->addTransition("FAKE", TestEvent::Pass, "end"), "");
}

TEST_F(StateMachineTestDeathTest, TryAddDuplicateTransition)
{
    fst->addState("begin", PassState);
    fst->addState("end", PassState);
    fst->addTransition("begin", TestEvent::Pass, "end");
    fst->setInitialState("begin");
    fst->setFinalState("end");
    ASSERT_DEATH(fst->addTransition("begin", TestEvent::Pass, "end"), "");
}

TEST_F(StateMachineTestDeathTest, TryAddFakeNameForInitialState)
{
    fst->addState("begin", PassState);
    fst->addState("end", PassState);
    fst->addTransition("begin", TestEvent::Pass, "end");
    ASSERT_DEATH(fst->setInitialState("FAKE"), "");
}

TEST_F(StateMachineTestDeathTest, TryAddFakeNameForFinalState)
{
    fst->addState("begin", PassState);
    fst->addState("end", PassState);
    fst->addTransition("begin", TestEvent::Pass, "end");
    ASSERT_DEATH(fst->setFinalState("FAKE"), "");
}

}  // namespace common
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
