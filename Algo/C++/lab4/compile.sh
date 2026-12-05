#!/usr/bin/env bash
set -e

g++ -std=c++17 -Wall -Wextra -pedantic \
    main.cpp graph.cpp testcases.cpp randomgraph.cpp graphvizexport.cpp \
    -o graph_app

./graph_app