// Реализация подготовленных тестов.
#include "testcases.h"

#include "graph.h"
#include "graphvizexport.h"

#include <cstddef>
#include <iostream>
#include <string>

namespace
{
bool runTest(
    const std::string& testName,
    const Graph& graph,
    int startVertex,
    int expectedComponents,
    const std::string& dotFileName = "")
    {
    const SpanningForest forest =
        graph.buildBreadthFirstForest(startVertex);

    const std::size_t expectedSize =
        static_cast<std::size_t>(graph.vertexCount());

    if (forest.parent.size() != expectedSize ||
        forest.depth.size() != expectedSize ||
        forest.component.size() != expectedSize)
    {
        std::cout << "[FAIL] " << testName
                  << ": размер результата не совпадает с числом вершин.\n";
        return false;
    }

    int rootCount = 0;
    int forestEdgeCount = 0;
    bool allVerticesAssigned = true;

    for (int v = 0; v < graph.vertexCount(); ++v)
    {
        if (forest.parent[v] == -1)
        {
            ++rootCount;
        }
        else
        {
            ++forestEdgeCount;
        }

        if (forest.component[v] == -1)
        {
            allVerticesAssigned = false;
        }
    }

    if (!dotFileName.empty())
    {
        exportGraphAndForestToDot(graph, forest, dotFileName);
    }

    const bool passed =
        forest.componentCount == expectedComponents &&
        rootCount == expectedComponents &&
        forestEdgeCount == graph.vertexCount() - expectedComponents &&
        allVerticesAssigned;

    std::cout << (passed ? "[OK]   " : "[FAIL] ")
              << testName
              << " | n = " << graph.vertexCount()
              << ", m = " << graph.edgeCount()
              << ", компонент = " << forest.componentCount
              << ", рёбер леса = " << forestEdgeCount
              << '\n';

    std::cout << "Вершина | Родитель | Глубина | Компонента\n";

    for (int v = 0; v < graph.vertexCount(); ++v)
    {
        std::cout << "   " << v
                  << "    |    " << forest.parent[v]
                  << "     |    " << forest.depth[v]
                  << "    |     " << forest.component[v]
                  << '\n';
    }

    std::cout << '\n';
    return passed;
}
}

bool runBuiltInTests()
{
    int passedTests = 0;
    const int totalTests = 4;

    {
        Graph graph(5);
        graph.addEdge(0, 1);
        graph.addEdge(1, 2);
        graph.addEdge(2, 0);
        graph.addEdge(2, 3);
        graph.addEdge(3, 4);

        if (runTest("Связный граф с циклом", graph, 0, 1, "cycle_example.dot"))
        {
            ++passedTests;
        }
    }

    {
        Graph graph(7);
        graph.addEdge(0, 1);
        graph.addEdge(1, 2);
        graph.addEdge(3, 4);
        graph.addEdge(5, 6);

        if (runTest("Несвязный граф", graph, 1, 3))
        {
            ++passedTests;
        }
    }

    {
        Graph graph(4);

        if (runTest("Граф без рёбер", graph, 0, 4))
        {
            ++passedTests;
        }
    }

    {
        Graph graph(6);
        graph.addEdge(0, 1);
        graph.addEdge(0, 2);
        graph.addEdge(1, 3);
        graph.addEdge(1, 4);
        graph.addEdge(4, 5);

        if (runTest("Связное дерево", graph, 0, 1))
        {
            ++passedTests;
        }
    }

    std::cout << "Итог: пройдено "
              << passedTests << " из " << totalTests
              << " тестов.\n";

    return passedTests == totalTests;
}