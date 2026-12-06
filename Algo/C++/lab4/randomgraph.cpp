// Реализация генераторов случайных графов.
#include "randomgraph.h"

#include <algorithm>
#include <cmath>
#include <cstddef>
#include <stdexcept>
#include <string>
#include <utility>
#include <vector>

namespace
{
    void validateVertexCount(int vertexCount)
    {
        if (vertexCount <= 0 ||
            vertexCount > random_graph::maxRandomVertices)
        {
            throw std::invalid_argument(
                "Число вершин должно быть от 1 до " +
                std::to_string(random_graph::maxRandomVertices) + "."
            );
        }
    }

    long long maximumEdgeCount(int vertexCount)
    {
        return 1LL * vertexCount * (vertexCount - 1) / 2;
    }
}

namespace random_graph
{
    Graph generateExactEdges(
        int vertexCount,
        int edgeCount,
        std::mt19937_64& generator)
    {
        validateVertexCount(vertexCount);

        const long long maxEdges = maximumEdgeCount(vertexCount);

        if (edgeCount < 0 || edgeCount > maxEdges)
        {
            throw std::invalid_argument(
                "Число рёбер должно быть от 0 до n(n-1)/2."
            );
        }

        std::vector<std::pair<int, int>> possibleEdges;
        possibleEdges.reserve(static_cast<std::size_t>(maxEdges));

        for (int u = 0; u < vertexCount; ++u)
        {
            for (int v = u + 1; v < vertexCount; ++v)
            {
                possibleEdges.emplace_back(u, v);
            }
        }

        std::shuffle(
            possibleEdges.begin(),
            possibleEdges.end(),
            generator);

        Graph graph(vertexCount);

        for (int i = 0; i < edgeCount; ++i)
        {
            const auto& edge =
                possibleEdges[static_cast<std::size_t>(i)];

            graph.addEdge(edge.first, edge.second);
        }

        return graph;
    }

    Graph generateByProbability(
        int vertexCount,
        double probability,
        std::mt19937_64& generator)
    {
        validateVertexCount(vertexCount);

        if (!std::isfinite(probability) ||
            probability < 0.0 ||
            probability > 1.0)
        {
            throw std::invalid_argument(
                "Вероятность p должна находиться в диапазоне [0, 1]."
            );
        }

        std::bernoulli_distribution includeEdge(probability);
        Graph graph(vertexCount);

        for (int u = 0; u < vertexCount; ++u)
        {
            for (int v = u + 1; v < vertexCount; ++v)
            {
                if (includeEdge(generator))
                {
                    graph.addEdge(u, v);
                }
            }
        }

        return graph;
    }
}