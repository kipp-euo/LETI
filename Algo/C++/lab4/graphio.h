// Чтение графа из текстового файла.
//
// Формат файла:
//     n m              - число вершин и число рёбер
//     u v              - m строк, по одному ребру (вершины нумеруются с 0)
//     components K     - необязательная строка: ожидаемое число компонент
//
// Всё от символа '#' до конца строки считается комментарием.
#ifndef GRAPHIO_H
#define GRAPHIO_H

#include <istream>
#include <optional>
#include <string>

#include "graph.h"
#include "randomgraph.h"

inline constexpr int maxInputVertices = random_graph::maxRandomVertices;

struct LoadedGraph
{
	Graph graph;
	std::optional<int> expectedComponents;
};

// Проверяет, что n и m допустимы для простого графа. Бросает std::invalid_argument.
void checkGraphSize(int vertexCount, int edgeCount);

LoadedGraph readGraph(std::istream& input);
LoadedGraph readGraphFromFile(const std::string& fileName);

#endif // GRAPHIO_H
