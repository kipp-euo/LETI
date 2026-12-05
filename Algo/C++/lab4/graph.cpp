// Graph.cpp
// Реализация методов класса Graph.

#include "graph.h"

#include <algorithm>
#include <cstddef>
#include <stdexcept>
#include <queue>

Graph::Graph(int vertexCount)
    : vertexCount_(vertexCount),
      edgeCount_(0)
{
    if (vertexCount_ <= 0)
    {
        throw std::invalid_argument(
            "Число вершин должно быть положительным."
        );
    }

    adjacency_.resize(static_cast<std::size_t>(vertexCount_));
}

void Graph::addEdge(int u, int v)
{
    if (u < 0 || u >= vertexCount_ ||
        v < 0 || v >= vertexCount_)
    {
        throw std::out_of_range(
            "Номер вершины находится вне допустимого диапазона."
        );
    }

    if (u == v)
    {
        throw std::invalid_argument(
            "Петли в простом графе не допускаются."
        );
    }

    auto& neighborsU = adjacency_[static_cast<std::size_t>(u)];
    auto& neighborsV = adjacency_[static_cast<std::size_t>(v)];

    if (std::find(neighborsU.begin(), neighborsU.end(), v)
        != neighborsU.end())
    {
        throw std::invalid_argument(
            "Такое ребро уже добавлено."
        );
    }

    neighborsU.push_back(v);

    try
    {
        neighborsV.push_back(u);
    }
    catch (...)
    {
        neighborsU.pop_back();
        throw;
    }

    ++edgeCount_;
}

int Graph::vertexCount() const noexcept
{
    return vertexCount_;
}

int Graph::edgeCount() const noexcept
{
    return edgeCount_;
}

SpanningForest Graph::buildBreadthFirstForest(int startVertex) const
{
    if (startVertex < 0 || startVertex >= vertexCount_)
    {
        throw std::out_of_range(
            "Стартовая вершина находится вне допустимого диапазона."
        );
    }

    SpanningForest result;

    const std::size_t n = static_cast<std::size_t>(vertexCount_);
    result.parent.assign(n, -1);
    result.depth.assign(n, 0);
    result.component.assign(n, -1);
    result.componentCount = 0;

    auto visitComponent = [this, &result](int root)
    {
        const int componentId = result.componentCount;
        std::queue<int> pending;

        result.component[root] = componentId;
        pending.push(root);

        while (!pending.empty())
        {
            const int u = pending.front();
            pending.pop();

            for (int v : adjacency_[u])
            {
                if (result.component[v] == -1)
                {
                    result.parent[v] = u;
                    result.depth[v] = result.depth[u] + 1;
                    result.component[v] = componentId;
                    pending.push(v);
                }
            }
        }

        ++result.componentCount;
    };

    visitComponent(startVertex);

    for (int v = 0; v < vertexCount_; ++v)
    {
        if (result.component[v] == -1)
        {
            visitComponent(v);
        }
    }

    return result;
}

const std::vector<int>& Graph::neighbors(int vertex) const
{
    if (vertex < 0 || vertex >= vertexCount_)
    {
        throw std::out_of_range(
            "Номер вершины находится вне допустимого диапазона."
        );
    }

    return adjacency_[static_cast<std::size_t>(vertex)];
}