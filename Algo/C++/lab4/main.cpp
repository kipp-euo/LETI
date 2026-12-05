// Интерфейс программы построения ширинного стягивающего леса.

#ifndef NOMINMAX
#define NOMINMAX
#endif

#ifdef _WIN32
#include <windows.h>
#endif

#include "graphvizexport.h"
#include "randomgraph.h"
#include "testcases.h"
#include "graph.h"

#include <cstdint>
#include <exception>
#include <iostream>
#include <limits>
#include <random>
#include <stdexcept>

namespace
{
    constexpr int maxDetailedVertices = 30;

    int readInt(const char* prompt)
    {
        while (true)
        {
            std::cout << prompt;
            int value = 0;

            if (std::cin >> value)
            {
                return value;
            }

            if (std::cin.eof())
            {
                throw std::runtime_error("Ввод завершён.");
            }

            std::cin.clear();
            std::cin.ignore(
                std::numeric_limits<std::streamsize>::max(),
                '\n');

            std::cout << "Введите целое число.\n";
        }
    }

    double readDouble(const char* prompt)
    {
        while (true)
        {
            std::cout << prompt;
            double value = 0.0;

            if (std::cin >> value)
            {
                return value;
            }

            if (std::cin.eof())
            {
                throw std::runtime_error("Ввод завершён.");
            }

            std::cin.clear();
            std::cin.ignore(
                std::numeric_limits<std::streamsize>::max(),
                '\n');

            std::cout << "Введите вещественное число.\n";
        }
    }

    void printResult(
        const Graph& graph,
        const SpanningForest& forest)
    {
        int forestEdgeCount = 0;

        for (int v = 0; v < graph.vertexCount(); ++v)
        {
            if (forest.parent[v] != -1)
            {
                ++forestEdgeCount;
            }
        }

        std::cout << "\nРезультат BFS:\n"
                  << "Вершин: " << graph.vertexCount() << '\n'
                  << "Рёбер исходного графа: " << graph.edgeCount() << '\n'
                  << "Компонент: " << forest.componentCount << '\n'
                  << "Рёбер леса: " << forestEdgeCount << '\n';

        if (graph.vertexCount() > maxDetailedVertices)
        {
            std::cout
                << "Подробная таблица не выведена: "
                << "она показывается только при n <= "
                << maxDetailedVertices << ".\n";
            return;
        }

        std::cout << "\nСписки смежности:\n";

        for (int v = 0; v < graph.vertexCount(); ++v)
        {
            std::cout << v << ": ";

            for (int neighbor : graph.neighbors(v))
            {
                std::cout << neighbor << ' ';
            }

            std::cout << '\n';
        }

        std::cout << "\nВершина | Родитель | Глубина | Компонента\n";

        for (int v = 0; v < graph.vertexCount(); ++v)
        {
            std::cout << "   " << v
                      << "    |    " << forest.parent[v]
                      << "     |    " << forest.depth[v]
                      << "    |     " << forest.component[v]
                      << '\n';
        }
    }

    void processRandomGraph(const Graph& graph)
    {
        const int startVertex =
            readInt("Стартовая вершина (нумерация с 0): ");

        const SpanningForest forest =
            graph.buildBreadthFirstForest(startVertex);

        printResult(graph, forest);

        const int exportChoice =
            readInt("Сохранить Graphviz-файл? (1 — да, 0 — нет): ");

        if (exportChoice == 1)
        {
            const char* fileName = "random_graph.dot";

            exportGraphAndForestToDot(graph, forest, fileName);

            std::cout << "Записан файл " << fileName << ".\n"
                      << "Для создания SVG выполните:\n"
                      << "dot -Tsvg random_graph.dot -o random_graph.svg\n";
        }
    }

    void runRandomGraph(std::mt19937_64& generator)
    {
        std::cout << "\nСлучайный граф:\n"
                  << "1. Задать точное число рёбер n, m\n"
                  << "2. Задать вероятность n, p\n";

        const int mode = readInt("Ваш выбор: ");
        const int vertexCount = readInt(
            "Число вершин n (от 1 до 300): ");

        if (mode == 1)
        {
            const int edgeCount = readInt("Число рёбер m: ");

            Graph graph = random_graph::generateExactEdges(
                vertexCount,
                edgeCount,
                generator);

            processRandomGraph(graph);
        }
        else if (mode == 2)
        {
            const double probability = readDouble(
                "Вероятность появления ребра p (от 0 до 1): ");

            Graph graph = random_graph::generateByProbability(
                vertexCount,
                probability,
                generator);

            processRandomGraph(graph);
        }
        else
        {
            std::cout << "Неизвестный режим генерации.\n";
        }
    }
}

int main()
{
#ifdef _WIN32
    SetConsoleOutputCP(CP_UTF8);
    SetConsoleCP(CP_UTF8);
#endif

    std::random_device randomDevice;
    const std::uint64_t seed =
        (static_cast<std::uint64_t>(randomDevice()) << 32) ^
        static_cast<std::uint64_t>(randomDevice());

    std::mt19937_64 generator(seed);

    std::cout << "Начальное значение генератора: " << seed << '\n';

    while (true)
    {
        std::cout << "\n=== Построение ширинного стягивающего леса ===\n"
                  << "1. Подготовленные тесты\n"
                  << "2. Случайный граф\n"
                  << "0. Выход\n";

        try
        {
            const int choice = readInt("Ваш выбор: ");

            if (choice == 0)
            {
                return 0;
            }

            if (choice == 1)
            {
                if (!runBuiltInTests())
                {
                    std::cout << "Не все тесты пройдены.\n";
                }
            }
            else if (choice == 2)
            {
                runRandomGraph(generator);
            }
            else
            {
                std::cout << "Выберите пункт 0, 1 или 2.\n";
            }
        }
        catch (const std::exception& error)
        {
            std::cout << "Ошибка: " << error.what() << '\n';

            if (std::cin.eof())
            {
                return 1;
            }
        }
    }
}