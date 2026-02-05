stcflash-cpp
==

A command line programmer for STC 8051/8052 microcontroller.

This is a C++ port of https://github.com/laborer/stcflash, plus an Android app which enables one to program STC
chips on Android via OTG.

---

## CLI

The CLI parser part is written in Rust. Rust toolchains requires to be available.

### Building

```shell
mkdir build
cd build
cmake .. -G Ninja
ninja
```

### Programming Demonstration for STC89C52RC

Create a demo C file:

```c
#include <mcs51/8051.h>

static void delay(unsigned int t) {
  while (t--);
}

void main(void) {
  for(;;) {
    P2_0 = 0;
    delay(30000);
    P2_0 = 1;
    delay(30000);
  }
}
```

Then:
```shell
sdcc demo.c
packihx demo.ihx > demo.hex
stcflash demo.hex
```

Meanwhile, power on the STC chip, and... it's done.

## Android

First `cd` to `./android` folder.

### Configuring

1. Create `config.toml` under the Android project root. You can modify as needed.

   ```toml
   [ndk]
   targets = ["arm64-v8a-21"]
   build_type = "release"
   ```
   
2. Create `local.properties` under the Android project root. This is an example. Change them to paths of valid toolchains.

   ```properties
   sdk.dir=/home/bczhc/bin/AndroidSdk
   ndk.dir=/mnt/nvme/AndroidSdk/ndk/25.1.8937393
   cmake-bin.dir=/mnt/nvme/AndroidSdk/cmake/3.22.1/bin
   ```

### Building

```shell
./gradlew asD
```

**Screenshot:**

<img width="400px" src="https://github.com/user-attachments/assets/45f2f504-4cc6-4cf2-b520-7cce81ceaf76"/>

## About

The C++ code was written in 2021 originally for achieving STC programming on Android. Five years later, I revisited these
old things and decided to consolidate them into a single project.

Sources:
- https://github.com/bczhc/cpp/tree/066e0c5a6dad6415a888db0600cead5cc2747572/app/stc_flash
- https://github.com/bczhc/some-tools/tree/6c1b969318e08f729ca7bc73cab2208f1cacd758/app/src/main/cpp/src/stc_flash
- https://github.com/bczhc/some-tools/tree/6c1b969318e08f729ca7bc73cab2208f1cacd758/app/src/main/java/pers/zhc/tools/stcflash
 
