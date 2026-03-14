/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>
#include <thread>

int app_main();

int main(int argc, char* argv[])
{
    ::testing::InitGoogleTest(&argc, argv);

    // start sandbox app
    std::thread app(app_main);
    app.detach();

    sleep(10);

    int r = RUN_ALL_TESTS();
    //    pause();
    return r;
}
