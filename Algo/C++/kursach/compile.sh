g++ -std=c++20 -Wall -Wextra -Wpedantic -Werror \
	-Wshadow -Wnon-virtual-dtor -Wold-style-cast -Wcast-align \
	-Wunused -Woverloaded-virtual -Wconversion -Wsign-conversion \
	-Wnull-dereference -Wdouble-promotion -Wformat=2 -Wimplicit-fallthrough \
	main.cpp \
	-o main
