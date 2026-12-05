// Генераторы случайных простых неориентированных графов.
#ifndef RANDOM_GRAPH_H
#define RANDOM_GRAPH_H

#include <random>

#include "graph.h"

namespace random_graph
{
    inline constexpr int maxRandomVertices = 300;

    Graph generateExactEdges(
        int vertexCount,
        int edgeCount,
        std::mt19937_64& generator);

    Graph generateByProbability(
        int vertexCount,
        double probability,
        std::mt19937_64& generator);
}

#endif // RANDOM_GRAPH_H