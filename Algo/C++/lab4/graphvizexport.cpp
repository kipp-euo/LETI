// GraphvizExport.cpp
// Запись исходного графа и ширинного леса в формат DOT.

#include "graphvizexport.h"

#include <algorithm>
#include <array>
#include <cstddef>
#include <fstream>
#include <stdexcept>

void exportGraphAndForestToDot(
    const Graph& graph,
    const SpanningForest& forest,
    const std::string& fileName)
{
    const int n = graph.vertexCount();
    const std::size_t expectedSize = static_cast<std::size_t>(n);

    if (forest.parent.size() != expectedSize ||
        forest.depth.size() != expectedSize ||
        forest.component.size() != expectedSize)
    {
        throw std::invalid_argument(
            "Размер результата не совпадает с числом вершин графа."
        );
    }

    if (forest.componentCount <= 0 || forest.componentCount > n)
    {
        throw std::invalid_argument(
            "Некорректное число компонент в результате."
        );
    }

    int rootCount = 0;

    for (int v = 0; v < n; ++v)
    {
        if (forest.component[v] < 0 ||
            forest.component[v] >= forest.componentCount)
        {
            throw std::invalid_argument(
                "Для вершины указан некорректный номер компоненты."
            );
        }

        if (forest.parent[v] == -1)
        {
            ++rootCount;

            if (forest.depth[v] != 0)
            {
                throw std::invalid_argument(
                    "Глубина корня должна быть равна нулю."
                );
            }
        }
        else
        {
            const int parent = forest.parent[v];

            if (parent < 0 || parent >= n || parent == v)
            {
                throw std::invalid_argument(
                    "Для вершины указан некорректный родитель."
                );
            }

            if (forest.component[parent] != forest.component[v] ||
                forest.depth[v] != forest.depth[parent] + 1)
            {
                throw std::invalid_argument(
                    "Родитель, компонента или глубина заданы некорректно."
                );
            }

            const auto& parentNeighbors = graph.neighbors(parent);

            if (std::find(
                    parentNeighbors.begin(),
                    parentNeighbors.end(),
                    v) == parentNeighbors.end())
            {
                throw std::invalid_argument(
                    "Ребро леса отсутствует в исходном графе."
                );
            }
        }
    }

    if (rootCount != forest.componentCount)
    {
        throw std::invalid_argument(
            "Число корней не совпадает с числом компонент."
        );
    }

    std::ofstream output(fileName);

    if (!output)
    {
        throw std::runtime_error(
            "Не удалось создать DOT-файл: " + fileName
        );
    }

    constexpr std::array<const char*, 6> componentColors = {
        "#DBEAFE", "#DCFCE7", "#FEF3C7",
        "#FCE7F3", "#EDE9FE", "#CFFAFE"
    };

    output << "graph BFS_Forest {\n"
           << "    graph [rankdir=TB, overlap=false, splines=true];\n"
           << "    node [shape=circle, style=filled, "
              "color=\"#334155\", fontname=\"Arial\"];\n"
           << "    edge [fontname=\"Arial\"];\n\n";

    for (int v = 0; v < n; ++v)
    {
        const std::size_t colorIndex =
            static_cast<std::size_t>(forest.component[v]) %
            componentColors.size();

        output << "    " << v
               << " [label=\"" << v
               << "\\nd=" << forest.depth[v]
               << ", comp=" << forest.component[v]
               << "\", fillcolor=\""
               << componentColors[colorIndex] << "\"";

        if (forest.parent[v] == -1)
        {
            output << ", shape=doublecircle";
        }

        output << "];\n";
    }

    output << '\n';

    for (int u = 0; u < n; ++u)
    {
        for (int v : graph.neighbors(u))
        {
            // В неориентированном графе ребро хранится дважды.
            // Записываем его только один раз.
            if (u >= v)
            {
                continue;
            }

            const bool isForestEdge =
                forest.parent[u] == v || forest.parent[v] == u;

            output << "    " << u << " -- " << v;

            if (isForestEdge)
            {
                output << " [color=\"#2563EB\", penwidth=3, style=solid]";
            }
            else
            {
                output << " [color=\"#A8B0BB\", penwidth=1, style=dashed]";
            }

            output << ";\n";
        }
    }

    output << "}\n";

    if (!output)
    {
        throw std::runtime_error(
            "Ошибка при записи DOT-файла: " + fileName
        );
    }
}