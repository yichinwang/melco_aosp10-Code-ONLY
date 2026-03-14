//******************************************************************************************************************************
// Copyright (c) 2016-2019 Qualcomm Technologies, Inc.
// All Rights Reserved.
// Confidential and Proprietary - Qualcomm Technologies, Inc.
//******************************************************************************************************************************

/**
********************************************************************************************************************************
* @file  habmenu.c
* @brief Implements uhabtest menu handling
********************************************************************************************************************************
*/
#include <errno.h>
#include <fcntl.h>
#ifndef WIN32
#include <unistd.h>
#else
#include <Windows.h>
#include <io.h>
#endif
#include <stdio.h>
#include <string.h>
#include <stdint.h>
#include <stdlib.h>
#include <pthread.h>

#include "habtest.h"
#define PAGE_SIZE 4096

#if defined(__INTEGRITY)
#include <util/getopt.h>
#endif

#ifdef WIN32
#define usleep(_us_) Sleep(_us_/1000)
#endif

static char habtestapp_ver[]="$Date: 2020/03/02 $ $Change: 22790002 $ $Revision: #35 $";

static struct hab_operations uhabops = {
	.open				= vc_open,
	.close				= vc_close,
	.send				= vc_send,
	.recv				= vc_recv,
	.export				= vc_export,
	.export_from_fd			= vc_export_from_fd,
#ifdef TEST_ION_EXPORT
	.export_ion			= vc_export_ion,
	.export_ion_multiple		= vc_export_ion_multiple,
	.unexport_ion_multiple		= vc_unexport_ion_multiple,
#endif
	.import				= vc_import,
	.import_to_fd			= vc_import_to_fd,
	.unexport			= vc_unexport,
	.unimport			= vc_unimport,
	.check				= vc_check,
#if 0
	.test_grant			= test_grant,
	.test_map			= test_map,
#endif
	.test_mem			= test_mem,
	.test_mem_multiple_export	= test_mem_multiple_export,
    .echo               = vc_echo,
    .ping               = vc_ping,
};

#if !defined(__QNXNTO__) && !defined(__INTEGRITY) && !defined(WIN32)
static struct hab_operations khabops = {
	.open				= khabtest_open,
	.close				= khabtest_close,
	.send				= khabtest_send,
	.recv				= khabtest_recv,
	.export				= khabtest_export,
	.export_ion			= NULL,
	.export_ion_multiple		= NULL,
	.unexport_ion_multiple		= NULL,
	.import				= NULL,
	.unexport			= khabtest_unexport,
	.unimport			= NULL,
	.check				= NULL,
	.test_grant			= NULL,
	.test_map			= NULL,

	.test_mem			= khabtest_test_mem,
	.test_mem_multiple_export	= NULL,
    .echo               = NULL,
    .ping               = NULL
};
#else
static struct hab_operations khabops = {0};
extern char    *optarg;                /* argument associated with option */ // for getopt
#endif

static struct hab_operations habops;

struct open_thread_param {
	int32_t *vcid;
	int32_t  mmid;
	uint32_t timeout_ms;
	uint32_t flags;
} op;

void show(void) {
  printf(
	 "open <mm_id> <timeout in ms> <&>        return virtual channel # (vc_id) in HEX\n"
	 "close <virtual channel # in hex>        return status\n"
	 "send <vc_id> <bytes> <pattern>          return status\n"
	 "recv <vc_id> <bytes> <&>                return status\n"
#ifdef TEST_ION_EXPORT
	 "export_ion <vc_id> <bytes> <pattern>    return export_id and ion memory address\n"
	 "export_ion_m <vc_id> <num_export> <export_size> return export_id and memory address\n"
	 "unexport_ion_m <vcid>                   return status\n"
#endif
	 "export <vc_id> <bytes> <pattern>        return export_id and memory address\n"
	 "export_from_fd <vc_id> <bytes> <pattern>  return export_id and memory address\n"
	 "unexport <vc_id> <export_id>            return status\n"
	 "import <vc_id> <export_id> <bytes>      return status\n"
	 "import_to_fd <vc_id> <export_id> <bytes>  return status\n"
	 "unimport <vc_id> <export_id> <mem addr> return status\n"
	 "unimport_from_fd <vc_id> <export_id> <fd> return status\n"
	 "query <vc_id>                           return status\n"
	 "check <size> <tick> <mem addr>          print memory contents before and after tick is added\n"
	 "grant <domid>                           Test-only: grant one page to the remote dom, return refId and mem address in print\n"
	 "map <domid> <gRef>                      Test-only: map remotely granted one page and return memory address through print\n"
	 "test_mem <tx_rx> <mm_id> <mem_size> <loop>\n"
	 "fork                                    no rv\n"
	 "echo                                    no rv, put existing session to echo mode and service remote ping\n"
	 "ping <vcid> <sec> <test_type> <pg_cnt> <interval_sec> <print_period_sec> no rv, print ping round trip speed as type 1, measure export/import performance as type 2 and tested memory size as page count, type 3 as cross-VM profiling, type 4 as cross-VM throughput test, type 5 as cross-VM scheduler profiling\n"
	 "sleep <milliseconds>                    no rv\n"
	 "exit | q                                no rv\n"
	 "[ use %%vc and %%ei for substitution of last vc_id and export_id, respectively ]\n"
	 );
}

static void keyword_subst(
    char words[][64],
    unsigned int num_words,
    int32_t vcid,
    int32_t exportid)
{
    unsigned int i;
    for(i = 0; i < num_words; i++)
    {
        if(!strcmp(words[i], "%vc"))
        {
            snprintf(words[i], 64, "%u", vcid);
        }
        else if(!strcmp(words[i], "%ei"))
        {
            snprintf(words[i], 64, "%u", exportid);
        }
    }
}

void fork_prepare() {
	printf("%s: pid %d\n", __FUNCTION__, getpid());
}

void fork_parent() {
	printf("%s: pid %d\n", __FUNCTION__, getpid());

}

void fork_child() {
	printf("%s: pid %d\n", __FUNCTION__, getpid());

}

void vc_fork(void) {
	pid_t pid = 0;
#if !defined(__INTEGRITY) && !defined(WIN32)
	pid = fork();
#else
	printf("fork is NOT supported!\n");
#endif
	printf("fork return %d\n", pid);
	if (0 == pid) {
		printf("this is child\n");
	} else {
		printf("this is parent\n");
	}
}

pthread_t open_thread_id = {0};
int bopen_thread = 0;
void *spawn_open_thread(void *p) {
	struct open_thread_param *op = (struct open_thread_param *)p;

	printf("open thread vcid %p mmid %d timeout %d flag %d\n", op->vcid, op->mmid, op->timeout_ms, op->flags);
	habops.open(op->vcid, op->mmid, op->timeout_ms, op->flags);
	printf("open thread exits\n");
	return NULL;
}

static int handle_command(const char* line)
{
    int32_t vc_id = 0;
    int32_t export_id = 0;
#ifndef WIN32
    const unsigned int num_words = 7;
#else
#define num_words 7
#endif
	char words[num_words][64];
	int32_t a = 0, b, d, e = 0, f = 0;
    uint64_t c;
    int scan_result = 0;
    int rc = 0;
	int ret;

	memset(words, 0, sizeof(words));
    scan_result =
		sscanf(line, "%s %s %s %s %s %s %s", words[0], words[1], words[2], words[3],
			words[4], words[5], words[6]);

    if(scan_result == EOF)
        return 0;
    keyword_subst(words, num_words, vc_id, export_id);
    a = strtol(words[1], NULL, 0); // support 0x as hex
    b = strtol(words[2], NULL, 0);
    c = strtol(words[3], NULL, 0); // 64b int
    d = strtol(words[4], NULL, 0);
    e = strtol(words[5], NULL, 0);
    f = strtol(words[6], NULL, 0);

    if (!strcmp(words[0], "open")) {
		uint32_t timeout_ms = (uint32_t)-1;
		uint32_t flags = HABMM_SOCKET_OPEN_FLAGS_SINGLE_BE_SINGLE_FE;

        if (scan_result < 2) {
            a = MM_MISC; // lazy testing, no actual mm id lookup from the user
#if defined(__QNXNTO__) || defined(__INTEGRITY)
            habops = uhabops; // user mode only
#else
            habops = khabops;
            printf("scan_result %d, khabtest starts...\n", scan_result);
#endif
        } else {
            habops = uhabops;
        }
        if (scan_result == 3) {
            timeout_ms = b;
		} else if (scan_result >= 4 && words[3][0] == '&') {
			// dual threaded
			op.vcid = &vc_id;
			op.mmid = a;
			op.timeout_ms = b;
			op.flags = flags;

			bopen_thread = 1;
			ret = pthread_create(&open_thread_id, NULL, spawn_open_thread, &op);
			if (ret) {
				printf("pthread_create failed: %s\n", strerror(ret));
				exit(EXIT_FAILURE);
			}
			printf("Create thread successfully, thread id:0x%lx\n", open_thread_id);

		} else {
			// single threaded
			habops.open(&vc_id, a, timeout_ms, flags);
		}
    } else if (!strcmp(words[0], "close")) {
        habops.close(a);
		if (bopen_thread == 1) {
			printf("Try to join thread id:0x%lx......\n", open_thread_id);
			ret = pthread_join(open_thread_id, NULL);
			if (ret) {
				printf("pthread_join failed: %s\n", strerror(ret));
				exit(EXIT_FAILURE);
			}
			printf("Join thread successfully, thread id:0x%lx\n", open_thread_id);
			bopen_thread = 0;
#ifndef WIN32
			open_thread_id = 0;
#else
			pthread_t tmp_clean = { 0 };
			open_thread_id = tmp_clean;
#endif
		}
    } else if (!strcmp(words[0], "send")) {
        habops.send(a, b, c);
    } else if (!strcmp(words[0], "recv")) {
        habops.recv(a, b);
#ifdef TEST_ION_EXPORT
    } else if (!strcmp(words[0], "export_ion")) {
        vc_export_ion(a, b, c, &export_id, NULL, 0 /* non-cached */);
    } else if (!strcmp(words[0], "export_ion_m")) {
    	vc_export_ion_multiple(a, b, c, 3, NULL, NULL, 0 /* non-cached */);
    } else if (!strcmp(words[0], "unexport_ion_m")){
    	vc_unexport_ion_multiple(a);
#endif
    } else if (!strcmp(words[0], "export")) {
        habops.export(a, b, c, &export_id, NULL, 0 /* non-cached */);
    } else if (!strcmp(words[0], "export_from_fd")) {
        habops.export_from_fd(a, b, c, &export_id, 0 /* non-cached */);
    } else if (!strcmp(words[0], "unexport")) {
        habops.unexport(a, b);
    } else if (!strcmp(words[0], "import")) {
		vc_import(a, b, c);
    } else if (!strcmp(words[0], "import_to_fd")) {
		vc_import_to_fd(a, b, c);
    } else if (!strcmp(words[0], "unimport")) {
      vc_unimport(a, b, c);
    } else if (!strcmp(words[0], "unimport_from_fd")) {
      vc_unimport_from_fd(a, b, c);
    } else if (!strcmp(words[0], "test_mem")) {
	  int tx_rx = a;
	  int mm_id = b;
	  int mem_size = c;
	  int loop = d;
	  printf("tx_rx %d, mmid %d, mem_size %d, loop %d\n",
        tx_rx, mm_id, mem_size, loop);
	habops.test_mem(-1, tx_rx, mm_id, mem_size, loop);
    } else if (!strcmp(words[0], "check")) {
      vc_check(a, b, c);
    } else if (!strcmp(words[0], "query")) {
      vc_query(a);
    } else if (!strcmp(words[0], "fork")) {
      vc_fork();
#if 0
// test only
    } else if (!strcmp(words[0], "grant")) {
      test_grant(a);
    } else if (!strcmp(words[0], "map")) {
      test_map(a, b);
// test end
#endif
	} else if (!strcmp(words[0], "sleep")) {
      usleep(a * 1000);
	} else if (words[0][0] == '#') {
      // comment
	} else if (!strcmp(words[0], "ping")) {
		habops.ping(a, b, c, d, e, f);
	} else if (!strcmp(words[0], "echo")) {
		habops.echo(a);
	} else if (!strcmp(words[0], "exit") || !strcmp(words[0], "q")) {
      printf("bye\n");
      rc = 1;
    } else {
      show();
    }

    return rc;
}

static void do_interactive_mode(void)
{
  char line[80];

  show();

  while (1) {
    printf("\n> ");
    fflush(stdout);
    fgets(line, 80, stdin);
    if(handle_command(line))
        break;
  }

}

void print_usage(void)
{
	printf("Usage:\n"
		"\thabtest [-t|-r -d mm_id -m mem_size -l loop_cnt [-p thread_number] [-k]] | [-i]\n"
		"\t\t-t|-r               : Tx end or Rx end\n"
		"\t\t-d mm_id            : Multimedia channel id\n"
		"\t\t-m mem_size         : memory size to export(Tx) or import(Rx)\n"
		"\t\t-l loop_cnt         : times of memory pattern verification\n"
		"\t\t-p thread_number    : optional, specify it's multi-thread or single thread\n"
		"\t\t-k                  : optional, specify it's khab test\n"
		"\t\t-c \"commandline\"  : commandline mode\n"
		"\t\t-i                  : interactive mode\n");
	return;
}

void *mt_fn(void *arg)
{
	struct hab_mem_test_params *mt_params = (struct hab_mem_test_params *)arg;
#ifndef HAB_PING_TEST
	habops.test_mem(-1, mt_params->tx_rx, mt_params->mm_id, mt_params->mem_size, mt_params->loop_cnt);
#else
	if (mt_params->vc_id != -1) {
		printf("%s vcid is %x good calling ping\n", __func__, mt_params->vc_id);
		habops.ping(mt_params->vc_id, 60, 1, 10, 1, 2);
	}
	else {
		printf("%s vcid is -1, not testing ping\n", __func__);
	}
#endif
	return NULL;
}

void set_test_mode(struct hab_mem_test_params mt_params)
{
	if (mt_params.usermode == 0) {
		printf("Through kernel habtest interface\n");
		habops = khabops;
		/* TODO: incompatible interface between khabtest and uhabtest */
		habops.open(NULL, mt_params.mm_id, (uint32_t)-1, 0);
	} else {
		printf("Through hab device interface\n");
		habops = uhabops;
	}
}

#ifndef WIN32
int main(int argc, char **argv)
#else
int submain(int argc, char **argv)
#endif
{
	int c;
	struct hab_mem_test_params mt_params = {
#ifdef HAB_PING_TEST
			.vc_id = -1,
#endif
			.tx_rx = -1,
			.mm_id = -1,
			.mem_size = -1,
			.loop_cnt = -1,
			.usermode = 1,
			.intermode = 0,
		};

	int thread_number = -1;

	printf("testapp version %s\n", habtestapp_ver);
	hab_test_init();

#if defined(__INTEGRITY)
	getopt_init(argv[0]);
#endif

	while ((c = getopt(argc, argv, "abtrikc:d:m:l:p:")) != -1) {
		switch (c) {
		case 'i':
			printf("Enter interactive mode\n");
			set_test_mode(mt_params);
			do_interactive_mode();
			exit(EXIT_SUCCESS);
			break;
		case 'c':
			printf("Commandline mode: %s\n", optarg);
			set_test_mode(mt_params);
			handle_command(optarg);
			exit(EXIT_SUCCESS);
                        break;
		case 't':
			if (mt_params.tx_rx != -1) {
				print_usage();
				exit(EXIT_FAILURE);
			}
			mt_params.tx_rx = 1;
			break;
		case 'r':
			if (mt_params.tx_rx != -1) {
				print_usage();
				exit(EXIT_FAILURE);
			}
			mt_params.tx_rx = 0;
			break;
		case 'k':
			mt_params.usermode = 0;
			break;
		case 'd':
			mt_params.mm_id = atoi(optarg);
			break;
		case 'm':
			mt_params.mem_size = atoi(optarg);
			break;
		case 'l':
			mt_params.loop_cnt = atoi(optarg);
			break;
		case 'p':
			thread_number = atoi(optarg);
			break;
		case 'a':
			do_ping();
			break;
		case 'b':
			do_pong();
			break;
		default:
			print_usage();
			exit(EXIT_FAILURE);
		}
	}

	if ((mt_params.tx_rx < 0 || mt_params.tx_rx > 1) || (mt_params.mm_id <= 0) || (mt_params.mem_size <= 0) || (mt_params.loop_cnt <= 0)) {
	    printf("Error! batch mode testing parameters are not set properly, tx_rx = %d, mm_id = %d, mem_size = %d, loop_cnt = %d\n",
			 mt_params.tx_rx, mt_params.mm_id, mt_params.mem_size, mt_params.loop_cnt);
		print_usage();
		exit(EXIT_FAILURE);
	}
	printf("Options: tx_rx = %d, mm_id = %d, mem_size = %d, loop_cnt = %d\n",
		mt_params.tx_rx, mt_params.mm_id, mt_params.mem_size, mt_params.loop_cnt);

	set_test_mode(mt_params);

	if (thread_number == -1) {
		printf("Single thread mode\n");
		habops.test_mem(-1, mt_params.tx_rx, mt_params.mm_id, mt_params.mem_size, mt_params.loop_cnt);
	} else {
		int i;
#ifndef WIN32
		pthread_t thread_ids[thread_number];
#else
		pthread_t *thread_ids = malloc(sizeof(pthread_t)*thread_number);
#endif
		uint32_t vc_dummy;
		printf("Multi-thread mode: %d threads\n", thread_number);
		// dummy open to hold the hab fd
		i = habops.open(&vc_dummy, mt_params.mm_id, (uint32_t)-1, 0);
		if (i != 0) {
			printf("failed to open dummy vcid %d ret %d!\n", mt_params.mm_id, i);
			return -1;
		} else {
			printf("open dummy vcid %x on %d OK ret %d\n", vc_dummy, mt_params.mm_id, i);
		}

#if defined (__INTEGRITY) && defined (HAB_PING_TEST)
		mt_params.vc_id = vc_dummy;
		/* Add halt task so that AGL can issue echo command, and then integrity will
		start ping test */
		HaltTask(CurrentTask());
#endif

		for (i = 0; i < thread_number; i++) {
			int ret;
			ret = pthread_create(&thread_ids[i], NULL, mt_fn, &mt_params);
			if (ret) {
				printf("pthread_create failed: %s\n", strerror(ret));
				exit(EXIT_FAILURE);
			}
			printf("Create thread successfully, thread id:0x%lx\n", thread_ids[i]);
		}
		for (i = 0; i < thread_number; i++) {
			int ret;
			ret = pthread_join(thread_ids[i], NULL);
			if (ret) {
				printf("pthread_join failed: %s\n", strerror(ret));
				exit(EXIT_FAILURE);
			}
			printf("Join thread successfully, thread id:0x%lx\n", thread_ids[i]);
		}
		// dummy close to release the hab fd
        i = habops.close(vc_dummy);
		if (i != 0 ) {
			printf("failed to close dummy vcid %d ret %d!\n", vc_dummy, i);
			return -1;
		} else {
			printf("close dummy vcid on %d OK ret %d\n", mt_params.mm_id, i);
		}
#if defined (__INTEGRITY) && defined (HAB_PING_TEST)
		mt_params.vc_id = -1;
#endif
#ifdef WIN32
		free(thread_ids);
#endif
	}
	hab_test_deinit();
	return 0;
}
