cmake_minimum_required(VERSION 3.22.1)
project(tomate_engine LANGUAGES CXX)

add_library(tomate_engine SHARED tomate_engine.cpp)
target_compile_features(tomate_engine PRIVATE cxx_std_17)
target_compile_options(tomate_engine PRIVATE -O2 -fno-exceptions -fno-rtti)
