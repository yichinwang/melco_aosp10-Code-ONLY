/************************************************************************
 *                                                                      *
 *            SXM_HALR_GPIO.C                                           *
 *            ==================                                        *
 *                                                                      *
 *                                 Copyright 2014 Sirius XM Radio, Inc. *
 *                                                 All Rights Reserved. *
 *               Licensed Materials - Property of Sirius XM Radio, Inc. *
 *                                                                      *
 *    Control Handler for Radio with reset, and pin remapping           *
 *    This uses the DTR/RTS pins to control a module or mimosa          *
 *                                                                      *
 ************************************************************************/
#include <sys/socket.h>
#include <arpa/inet.h>
#include <errno.h>
#include <time.h>
#include <string.h>

#include "sxm_hal_options.h"

//for init_network functionality:
#include <dlfcn.h>
#if defined(ANDROID)
  #if (__ANDROID_API__ >= 23)
    #include <android/multinetwork.h>
  #endif
  #include <sys/system_properties.h>
  #include <stdlib.h>  // for atoi
  #include <unistd.h> // for read/close
#else
  #include <fcntl.h> // for open
  #include <unistd.h> // for close
  #include "system_properties_stub.h"
  #include "multinetwork_stub.h"
#endif

#include "gpioip.h"


#define INVALID_FD               -1

#define GPIOIP_SRV_IP_DEF "10.0.0.2"
#define GPIOIP_SRV_PORT_DEF GPIOIP_PORT

#define PROP_NAME_NETWORK_ID "sys.shark.net.id"
#define PROP_NAME_GPIOIP_SRV_IP "sys.shark.gpioip.ip"
#define PROP_NAME_GPIOIP_SRV_PORT "sys.shark.gpioip.port"
#define PROP_VAL_MAX_LEN 128

#define GPIOIP_READ_BUF_LEN 60

#define SYMBOL_NAME_SET_NET_FOR_PROC "setNetworkForProcess"


#define NANOSEC_PER_MILLISEC 1000000ull
/************************************************************************
 *                                                                      *
 *                 Implementation for gpioip.h                          *
 *                 ===========================                          *
 *                                                                      *
 ************************************************************************/
void pack_uint32_t(int pack, uint32_t *num) {
    if (pack) {
    	*num = htonl(*num);
    } else {
        *num = ntohl(*num);
    }
}

void pack_uint16_t(int pack, uint16_t *num) {
    if (pack) {
    	*num = htons(*num);
    } else {
        *num = ntohs(*num);
    }
}

/************************************************************************
 *                                                                      *
 *                        Helper Functions                              *
 *                        ================                              *
 *                                                                      *
 ************************************************************************/

#if (__ANDROID_API__ < 23)
typedef int (*setNetworkFunc)(unsigned );

// This function connects to the bionic libc, find the setNetworkForProcess from libnetd_client and calls it - and set
// a network to the network id specified by shark.netid property.
static void setNetId(unsigned netId) {
    void* setFunc = NULL;
    const char *error;
    
    SXM_HAL_ENTER_API(" ");

    //clear any existing error:
    dlerror();

    //find the first occurrence of the symbol using the default library search order
    setFunc = dlsym(RTLD_DEFAULT, SYMBOL_NAME_SET_NET_FOR_PROC);
    
    //take a human readable string describing the most recent error 
    //that occurred from dlsym() since the last call to dlerror():
    error = dlerror();
    
    if ( (NULL != setFunc) && (NULL == error) ) {
        int err;

        setNetworkFunc setNetwork = (setNetworkFunc) setFunc;
        err = setNetwork(netId);
        SXM_HAL_DEBUG(" SetNetworkForProcess(%d) returned [%d]", netId, err);
    } else {
        SXM_HAL_ERROR("dlsym(RTLD_DEFAULT, %s) call returned [%p] and dlerror() call returned [%s].\nNo netd client in the process. Using default routing", 
                    SYMBOL_NAME_SET_NET_FOR_PROC, setFunc, error);
    }
    
    SXM_HAL_LEAVE_API(" ");
    
    return;
}

#else 
static void setNetId(net_handle_t netHandle) {

    SXM_HAL_ENTER_API(" ");

    int err = android_setprocnetwork(netHandle);
    SXM_HAL_DEBUG(" setprocnetwork(%ull) returned [%d]", netHandle, err);

    SXM_HAL_LEAVE_API(" ");
}
#endif

static void init_network() {
    int len;
    char value[PROP_VAL_MAX_LEN];

    //read network ID from system properties:
    len = __system_property_get(PROP_NAME_NETWORK_ID, value);
    if (len > 0) {
#if (__ANDROID_API__ >= 23)
        net_handle_t netId = strtoull(value, NULL, 0);
#else
        unsigned netId = atoi(value);
#endif
        setNetId(netId);
    } else {
        SXM_HAL_ERROR("__system_property_get(%s,...) call returned [%d].\nNo network ID specified. Using platform default", 
                        PROP_NAME_NETWORK_ID, len);
    }
}

static void deinit_network() {
#if (__ANDROID_API__ >= 23)
    setNetId(NETWORK_UNSPECIFIED);
#else
    setNetId(0u);
#endif
}
 

static int send_wrap(int fd, const void *vptr, size_t n) {
    size_t ntail = 0;
    int nwritten = 0;
    const char *ptr = NULL;
    int err = 0;

    ptr = vptr;
    ntail = n;

    while (ntail > 0) {
        if ((nwritten = send(fd, ptr, ntail, 0)) < 0) {
            err = errno;
            SXM_HAL_ERROR("send() call failed: result = %d: (%d) %s", nwritten, err, strerror(err));

            switch (err) {
                case EINTR:
                case EWOULDBLOCK:
#if (EAGAIN != EWOULDBLOCK)
                    case EAGAIN:
#endif
                    nwritten = 0;
                    break;
                case ENOBUFS: {
                        struct timespec sleepSpec = {0,0};
                        nwritten = 0;
                        sleepSpec.tv_sec  = 0; //0 seconds
                        sleepSpec.tv_nsec = 100*NANOSEC_PER_MILLISEC; //100 milliseconds
                        SXM_HAL_DEBUG("waiting %d sec %d nsec for output queue release...", sleepSpec.tv_sec, sleepSpec.tv_nsec);
                        nanosleep(&sleepSpec, NULL);
                        break;
                    }
                default:
                    return -1;
                    break;
            }
        }

        ntail -= nwritten;
        ptr += nwritten;
    }
    return (n);
}

static int send_level(int sockfd, uint8_t gpio, uint8_t level) {
    struct gpioip_op_common header;
    struct gpioip_op_level lvl;
    int result = SXM_HAL_EXIT_OK;
    int err = 0;
    
    SXM_HAL_ENTER_API(" ");
    
    memset(&header, 0, sizeof(header));
    header.version = GPIOIP_VERSION;
    header.code = GPIOIP_OP_FLAG_REQUEST | GPIOIP_OP_LEVEL;
    SXM_HAL_DEBUG("header.version = %d, header.code = %d", header.version, header.code);
    
    GPIOIP_PACK_OP_COMMON(1, &header);
    
    if ((int)sizeof(header) > send_wrap(sockfd, &header, sizeof(header))) {
        err = errno;
        SXM_HAL_ERROR("failed to send header");
        goto error;
    }

    
    memset(&lvl, 0, sizeof(lvl));
    lvl.gpio = gpio;
    lvl.level = level;
    SXM_HAL_DEBUG("lvl.gpio = %d, lvl.level = %d", lvl.gpio, lvl.level);

    UART_PACK_OP_LEVEL(1, &lvl);

    if ((int)sizeof(lvl) > send_wrap(sockfd, &lvl, sizeof(lvl))) {
        err = errno;
        SXM_HAL_ERROR("failed to send level");
        goto error;
    }
    
    result = SXM_HAL_EXIT_OK;
    goto success;

    error:
    result = SXM_HAL_EXIT_FAIL;
    SXM_HAL_ERROR("(%d) %s", err, strerror(err));
    errno = err;
    
    success:
    SXM_HAL_LEAVE_API(" ");
    return result;
}

/************************************************************************
 *                                                                      *
 *                        Internal GPIOIP Interface                     *
 *                        =========================                     *
 *                                                                      *
 ************************************************************************/
 
/*******************************************************************************
*
* Function    : gpioip_open
*
* Description : open connection with GPIOIP server 
*               on default or system (from system properties) ip address and port 
*
* Parameters  : none
*
* Returns     : file descriptor number in case of success, 
*               otherwise INVALID_FD
*
*******************************************************************************/
static int gpioip_open(void){
    int result = SXM_HAL_EXIT_OK;
    int err = 0;
    int fd = INVALID_FD;
    const char* ipAddr = NULL;
    int ipPort2 = 0;
    char prop_value[PROP_VAL_MAX_LEN];
    int len = 0;
    struct sockaddr_in sockaddr;

    SXM_HAL_ENTER_API(" ");

    //read port number from system properties:
    len = __system_property_get(PROP_NAME_GPIOIP_SRV_PORT, prop_value);
    if (len > 0) {
        ipPort2 = atoi(prop_value);
        SXM_HAL_DEBUG("__system_property_get(%s,...) returned property value [%s]", 
                    PROP_NAME_GPIOIP_SRV_PORT, prop_value);
    } else {
        //set default:
        ipPort2 = GPIOIP_SRV_PORT_DEF;
        SXM_HAL_ERROR("__system_property_get(%s,...) returned [%d]. Using default port.", PROP_NAME_GPIOIP_SRV_PORT, len);
    }

    //read ip address from system properties:
    len = __system_property_get(PROP_NAME_GPIOIP_SRV_IP, prop_value);
    if (len > 0) {
        ipAddr = prop_value;
        SXM_HAL_DEBUG("__system_property_get(%s,...) returned property value [%s]", 
                    PROP_NAME_GPIOIP_SRV_IP, prop_value);
    } else {
        //set default:
        ipAddr = GPIOIP_SRV_IP_DEF;
        SXM_HAL_ERROR("__system_property_get(%s,...) returned [%d]. Using default port.", PROP_NAME_GPIOIP_SRV_IP, len);
    }
    
    SXM_HAL_DEBUG("GPIOIP Server IP address [%s] and port number [%d] were specified for GPIOIP client.", ipAddr, ipPort2);


    //OPEN EXTERNAL TCP SOCKET:
    fd = socket(AF_INET, SOCK_STREAM, 0);
    if (INVALID_FD == fd) {
        err = errno;
        SXM_HAL_ERROR("AF_INET SOCK_STREAM socket creating failed!");
        result = SXM_HAL_EXIT_FAIL;
        goto error;
    }

    memset(&sockaddr, 0, sizeof(sockaddr));
    sockaddr.sin_family = AF_INET;

    // Set destination IP number
    if ((result = inet_pton(AF_INET, ipAddr, &(sockaddr.sin_addr))) == 0)
    {
        SXM_HAL_ERROR("Invalid address: %s", ipAddr);
        err = EFAULT;
        goto error;
    }
    else if (-1 == result) {
        err = errno;
        SXM_HAL_ERROR("Failed inet_pton() call!");
        goto error;
    }

    // Set destination port number
    sockaddr.sin_port = htons(ipPort2);

    //Connect to server
    result = connect(fd, (struct sockaddr *)&sockaddr, sizeof(struct sockaddr));
    if (0 != result)
    {
        err = errno;
        SXM_HAL_ERROR("socket connection failed");
        goto error;
    }

    SXM_HAL_DEBUG("Successfully connected to GPIOIP server.");
    result = fd;
    goto success;


    error:
    if (INVALID_FD != fd){
        if(close(fd) == -1){
            SXM_HAL_ERROR("(%d) %s", errno, strerror(errno));
        }
        fd = INVALID_FD;
    }
    SXM_HAL_ERROR("(%d) %s", err, strerror(err));
    result = INVALID_FD;
    errno = err;

    success:
    SXM_HAL_LEAVE_API(" ");
    return result;
}

/*******************************************************************************
*
* Function    : gpioip_close
*
* Description : close connection with GPIOIP server 
*               with waiting last message delivery confirmation
*
* Parameters  :
*           1 : fd  = file descriptor
*
* Returns     : SXM_HAL_EXIT_OK => ok, 
*               otherwise SXM_HAL_EXIT_FAIL
*
*******************************************************************************/
static int gpioip_close(int fd){
    int result = SXM_HAL_EXIT_OK;
    int err = 0;
    char buf[GPIOIP_READ_BUF_LEN];

    SXM_HAL_ENTER_API(" ");
    
    if (INVALID_FD == fd){
        err = EINVAL;
        SXM_HAL_ERROR("Invalid file descriptor");
        goto error;
    }
    
    result = shutdown(fd, SHUT_WR);
    SXM_HAL_DEBUG("shutdown(%d, SHUT_WR) returned [%d]", fd, result);
    if (0 != result) {
        err = errno;
        goto error;
    }
    
    SXM_HAL_DEBUG("Waiting EOF for GPIOIP connection...");
    while((result = read(fd, buf, GPIOIP_READ_BUF_LEN)) >= 0 || (result < 0 && (err = errno) == EINTR)){
        SXM_HAL_DEBUG("read(%d, buf, %d) returned [%d]", fd, GPIOIP_READ_BUF_LEN, result);
        if(0 == result){
            SXM_HAL_DEBUG("EOF was successfully received!");
            break;
        }
    }
    err = errno;
    if (result < 0) {
        SXM_HAL_ERROR("read() call failed: (%d) %s; continue...", err, strerror(err));
    }
    
    result = close(fd);
    if(0 != result){
        err = errno;
        SXM_HAL_ERROR("close(%d) call failed", fd);
    }
    fd = INVALID_FD;

    
    SXM_HAL_DEBUG("Successfully closed connection with GPIOIP server.");
    result = SXM_HAL_EXIT_OK;
    goto success;

    error:
    SXM_HAL_ERROR("(%d) %s", err, strerror(err));
    result = SXM_HAL_EXIT_FAIL;
    errno = err;

    success:
    SXM_HAL_LEAVE_API(" ");
    return result;
}

/*******************************************************************************
*
* Function    : gpioip_set_level
*
* Description : set low/high level on shdn/reset_m remote gpio line  
*
* Parameters  :
*           1 : fd    = file descriptor
*           2 : gpio  = GPIOIP_INDEX_SXM_SHDN or GPIOIP_INDEX_SXM_RESET_M
*           3 : level = GPIOIP_LEVEL_HIGH or GPIOIP_LEVEL_LOW
*
* Returns     : SXM_HAL_EXIT_OK => ok, 
*               otherwise SXM_HAL_EXIT_FAIL
*
*******************************************************************************/
static int gpioip_set_level(int fd, uint8_t gpio, uint8_t level) {
    int result = SXM_HAL_EXIT_OK;
    int err = 0;

    SXM_HAL_ENTER_API(" ");
    
    if (INVALID_FD == fd) {
        err = EINVAL;
        SXM_HAL_ERROR("Invalid file descriptor");
        goto error;
    }
    
    if (GPIOIP_INDEX_SXM_SHDN != gpio && GPIOIP_INDEX_SXM_RESET_M != gpio) {
        err = EINVAL;
        SXM_HAL_ERROR("unknown GPIOIP index: [%d]", gpio);
        goto error;
    }
    
    if (GPIOIP_LEVEL_LOW != level && GPIOIP_LEVEL_HIGH != level) {
        err = EINVAL;
        SXM_HAL_ERROR("unknown GPIOIP level: [%d]", level);
        goto error;
    }

    SXM_HAL_DEBUG("send_level: fd = %d, gpio = %d, level = %d (GPIOIP_LEVEL_LOW=%d, GPIOIP_LEVEL_HIGH=%d)", 
                fd, gpio, level, GPIOIP_LEVEL_LOW, GPIOIP_LEVEL_HIGH);
                
    result = send_level(fd, gpio, level);
    if (SXM_HAL_EXIT_OK != result) {
        err = errno;
        SXM_HAL_ERROR("send_level() call failed");
        goto error;
    }
 
    result = SXM_HAL_EXIT_OK;
    goto success;

    error:
    result = SXM_HAL_EXIT_FAIL;
    SXM_HAL_ERROR("(%d) %s", err, strerror(err));
    errno = err;
    
    success:
    SXM_HAL_LEAVE_API(" ");
    return result;
}

/************************************************************************
 *                                                                      *
 *                           External Interface                         *
 *                           ==================                         *
 *                                                                      *
 ************************************************************************/

/*******************************************************************************
*
* Function    : sxm_hw_gpio_init
*
* Description : 
*
* Parameters  : none
*
* Returns     : none
*
*******************************************************************************/
void sxm_hw_gpio_init(void) {
    int result = SXM_HAL_EXIT_FAIL;
    int fd = INVALID_FD;
    
    SXM_HAL_ENTER_API(" ");
    
    do {
        struct timespec sleepSpec = {0,0};

        init_network();
    
        SXM_HAL_DEBUG("put the board in reset and remove power");

        fd = gpioip_open();
        if (INVALID_FD == fd) {
            SXM_HAL_ERROR("gpioip_open() call failed: (%d) %s", errno, strerror(errno));
            break;
        }
        
        result = gpioip_set_level(fd, GPIOIP_INDEX_SXM_RESET_M, GPIOIP_LEVEL_LOW);
        if (SXM_HAL_EXIT_OK != result) {
            SXM_HAL_ERROR("setting failed: GPIOIP_INDEX_SXM_RESET_M to GPIOIP_LEVEL_LOW");
            break;
        }

        result = gpioip_set_level(fd, GPIOIP_INDEX_SXM_SHDN, GPIOIP_LEVEL_LOW);
        if (SXM_HAL_EXIT_OK != result) {
            SXM_HAL_ERROR("setting failed: GPIOIP_INDEX_SXM_SHDN to GPIOIP_LEVEL_LOW");
            break;
        }

        sleepSpec.tv_sec  = UART_SHDN_RESET_TIME_SEC;
        sleepSpec.tv_nsec = UART_SHDN_RESET_TIME_NSEC;
        SXM_HAL_DEBUG("waiting %d sec %d nsec...", sleepSpec.tv_sec, sleepSpec.tv_nsec);
        nanosleep(&sleepSpec, NULL);
        
        SXM_HAL_DEBUG("success setting");
    } while (0);

    if(INVALID_FD != fd) {
        result = gpioip_close(fd);
        if (SXM_HAL_EXIT_OK != result) {
            SXM_HAL_ERROR("gpioip_close() call failed: (%d) %s", errno, strerror(errno));
        }
    }
    
    SXM_HAL_LEAVE_API(" ");
    return;
}

/*******************************************************************************
*
* Function    :  sxm_hal_hw_powerdown

* Description :  This functions performs SAT receiver power down sequence with required timings
*
* Parameters  :  None
*
* Returns     :  None
*
*
*******************************************************************************/
void sxm_hal_hw_powerdown(void) {
    int result = SXM_HAL_EXIT_FAIL;
    int fd = INVALID_FD;
    
    SXM_HAL_ENTER_API(" ");

    do {
        struct timespec sleepSpec = {0,0};
        SXM_HAL_DEBUG("POWER DOWN");
        
        fd = gpioip_open();
        if (INVALID_FD == fd) {
            SXM_HAL_ERROR("gpioip_open() call failed: (%d) %s", errno, strerror(errno));
            break;
        }
        
        result = gpioip_set_level(fd, GPIOIP_INDEX_SXM_RESET_M, GPIOIP_LEVEL_LOW);
        if (SXM_HAL_EXIT_OK != result) {
            SXM_HAL_ERROR("setting failed: GPIOIP_INDEX_SXM_RESET_M to GPIOIP_LEVEL_LOW");
            break;
        }
        
        sleepSpec.tv_sec  = UART_SHDN_RESET_TIME_SEC;
        sleepSpec.tv_nsec = UART_SHDN_RESET_TIME_NSEC;
        SXM_HAL_DEBUG("waiting %d sec %d nsec...", sleepSpec.tv_sec, sleepSpec.tv_nsec);
        nanosleep(&sleepSpec, NULL);

        result = gpioip_set_level(fd, GPIOIP_INDEX_SXM_SHDN, GPIOIP_LEVEL_LOW);
        if (SXM_HAL_EXIT_OK != result) {
            SXM_HAL_ERROR("setting failed: GPIOIP_INDEX_SXM_SHDN to GPIOIP_LEVEL_LOW");
            break;
        }
        
        sleepSpec.tv_sec  = UART_RESET_CONTINUE_TIME_SEC;
        sleepSpec.tv_nsec = UART_RESET_CONTINUE_TIME_NSEC;
        SXM_HAL_DEBUG("waiting %d sec %d nsec...", sleepSpec.tv_sec, sleepSpec.tv_nsec);
        nanosleep(&sleepSpec, NULL);
        
        SXM_HAL_DEBUG("success setting");
    } while (0);
    
    if(INVALID_FD != fd) {
        result = gpioip_close(fd);
        if (SXM_HAL_EXIT_OK != result) {
            SXM_HAL_ERROR("gpioip_close() call failed: (%d) %s", errno, strerror(errno));
        }
    }
    
    SXM_HAL_LEAVE_API(" ");
    return;
}

/*******************************************************************************
*
* Function    :  sxm_hal_hw_powerup

* Description :  This functions performs SAT receiver power up sequence with required timings
*
* Parameters  :  None
*
* Returns     :  None
*
*
*******************************************************************************/
void sxm_hal_hw_powerup(void) {
    int result = SXM_HAL_EXIT_FAIL;
    int fd = INVALID_FD;
    struct timespec sleepSpec = {0,0};
    
    SXM_HAL_ENTER_API(" ");
    
    do {
        SXM_HAL_DEBUG("POWER UP");
    
        fd = gpioip_open();
        if (INVALID_FD == fd) {
            SXM_HAL_ERROR("gpioip_open() call failed: (%d) %s", errno, strerror(errno));
            break;
        }
        
        result = gpioip_set_level(fd, GPIOIP_INDEX_SXM_SHDN, GPIOIP_LEVEL_HIGH);
        if (SXM_HAL_EXIT_OK != result) {
            SXM_HAL_ERROR("setting failed: GPIOIP_INDEX_SXM_SHDN to GPIOIP_LEVEL_HIGH");
            break;
        }
        
        sleepSpec.tv_sec = UART_SHDN_RESET_TIME_SEC;
        sleepSpec.tv_nsec = UART_SHDN_RESET_TIME_NSEC;
        SXM_HAL_DEBUG("waiting %d sec %d nsec...", sleepSpec.tv_sec, sleepSpec.tv_nsec);
        nanosleep(&sleepSpec, NULL);

        result = gpioip_set_level(fd, GPIOIP_INDEX_SXM_RESET_M, GPIOIP_LEVEL_HIGH);
        if (SXM_HAL_EXIT_OK != result) {
            SXM_HAL_ERROR("setting failed: GPIOIP_INDEX_SXM_RESET_M to GPIOIP_LEVEL_HIGH");
            break;
        }

        sleepSpec.tv_sec = UART_RESET_CONTINUE_TIME_SEC;
        sleepSpec.tv_nsec = UART_RESET_CONTINUE_TIME_NSEC;
        SXM_HAL_DEBUG("waiting %d sec %d nsec...", sleepSpec.tv_sec, sleepSpec.tv_nsec);
        nanosleep(&sleepSpec, NULL);
        
        SXM_HAL_DEBUG("success setting");
    } while (0);
    
    if(INVALID_FD != fd) {
        result = gpioip_close(fd);
        if (SXM_HAL_EXIT_OK != result) {
            SXM_HAL_ERROR("gpioip_close() call failed: (%d) %s", errno, strerror(errno));
        }
    }
    
    SXM_HAL_LEAVE_API(" ");
    return;
}


/*******************************************************************************
*
* Function    :  sxm_hw_gpio_term

* Description :  
*
* Parameters  :  None
*
*
* Returns     :  None
*
*
*******************************************************************************/
void sxm_hw_gpio_term(void) {
    deinit_network();
}
