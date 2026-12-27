cmake_minimum_required(VERSION 3.22)
project(rumble C)
set(CMAKE_POSITION_INDEPENDENT_CODE ON)

# SDL3 diunduh otomatis saat build pertama. Versinya harus sama dengan Java di app/src/main/java/org/libsdl.
include(FetchContent)
FetchContent_Declare(sdl3
  URL https://github.com/libsdl-org/SDL/archive/refs/tags/release-3.2.8.zip
  URL_HASH SHA256=50efc4716a134dd7d4f0dd8ea8d5774db9afd238c523ebb915568e32659ead6d)
FetchContent_MakeAvailable(sdl3)

# Engine: source di folder utama repo
set(NR_BUILD_SDL OFF CACHE BOOL "" FORCE)
set(NR_BUILD_TESTS OFF CACHE BOOL "" FORCE)
add_subdirectory(${CMAKE_CURRENT_SOURCE_DIR}/../../.. nr EXCLUDE_FROM_ALL)

if(ANDROID)
  add_library(main SHARED android_main.c)
else()
  add_executable(main android_main.c)
endif()
target_link_libraries(main nrcore SDL3::SDL3)
