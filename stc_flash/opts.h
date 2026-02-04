//
// Created by bczhc on 04/02/26.
//

#ifndef STCFLASH_CPP_OPTS_H
#define STCFLASH_CPP_OPTS_H

#ifdef __cplusplus
extern "C" {
#endif

#include <stdint.h>
#define bool int
struct Opts {
    uint32_t aispbaud{4800};
    char *aispmagic{};
    bool erase_eeprom{};
    char *image{};
    uint32_t lowbaud{2400};
    bool not_erase_eeprom{};
    char *port{};
    char *protocol{};
    int loglevel{};
};

#ifdef __cplusplus
}
#endif

#endif //STCFLASH_CPP_OPTS_H
