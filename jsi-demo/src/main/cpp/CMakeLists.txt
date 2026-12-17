cmake_minimum_required(VERSION 3.22.1)
project(inf_jsi LANGUAGES CXX)

# 使用 brownfieldlib 传递引入的 React Native 和 Hermes AAR。
find_package(ReactAndroid REQUIRED CONFIG)
find_package(hermes-engine REQUIRED CONFIG)

add_library(inf_jsi SHARED JsiDemo.cpp)
target_compile_features(inf_jsi PRIVATE cxx_std_20)
target_link_libraries(inf_jsi PRIVATE ReactAndroid::jsi hermes-engine::hermesvm)
