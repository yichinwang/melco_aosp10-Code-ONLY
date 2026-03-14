/**
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "dcsd_client_socket.h"
#include "dcsd_server_socket.h"
#include "messages_client.h"
#include <chrono>
#include <iostream>
#include <mutex>
#include <thread>

using std::chrono::milliseconds;

int main(int, char const*[])
{
    std::condition_variable checkExit_;
    std::mutex check;

    char x = ' ';
    std::string server_name{"dcsd_server_socket_example"};

#ifdef TEST_WITHOUT_DCSD
    std::thread server = std::thread([&] {
        std::cout << "server created" << std::endl;
        std::unique_ptr<DcsdServerSocket> msg_server = DcsdServerSocket::create(server_name);

        std::unique_lock<std::mutex> lk(check);
        checkExit_.wait(lk, [&x]() -> bool { return x == 'x'; });

        std::cout << "server died" << std::endl;
    });

    std::thread client = std::thread([&] {
        std::cout << "client created" << std::endl;
        std::unique_ptr<DcsdClientSocket> msg_client = DcsdClientSocket::create();
        msg_client->connect(server_name);

        std::unique_lock<std::mutex> lk(check);
        checkExit_.wait(lk, [&x]() -> bool { return x == 'x'; });

        msg_client->disconnect();
        std::cout << "client died" << std::endl;
    });
#else  // TEST_WITHOUT_DCSD
    std::thread message_client = std::thread([&] {
        std::cout << "message_client created" << std::endl;
        std::unique_ptr<MessagesClient> msg_client =
            std::make_unique<MessagesClient>(MessagesClient::makeMessenger());

        std::unique_lock<std::mutex> lk(check);
        checkExit_.wait(lk, [&x]() -> bool { return x == 'x'; });

        std::cout << "message_client died" << std::endl;
    });
#endif  // TEST_WITHOUT_DCSD

#ifdef TEST_WITHOUT_DCSD
    server.detach();
    client.detach();
#else // TEST_WITHOUT_DCSD
    message_client.detach();
#endif  // TEST_WITHOUT_DCSD

    std::cout << "Press \'x\' to exit" << std::endl;
    while (x != 'x') {
        std::cin >> x;
    }
    checkExit_.notify_all();
    std::this_thread::sleep_for(milliseconds(300));

    return 0;
}
