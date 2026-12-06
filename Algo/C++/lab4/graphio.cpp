// Реализация чтения графа из текстового файла.
#include "graphio.h"

#include <cstddef>
#include <fstream>
#include <sstream>
#include <stdexcept>
#include <utility>

namespace
{
	// Читает поток целиком, отбрасывая комментарии и метку UTF-8 (BOM),
	// которую добавляет Блокнот Windows.
	std::string readWithoutComments(std::istream& input)
	{
		std::string text;
		std::string line;

		while (std::getline(input, line))
		{
			const std::size_t hash = line.find('#');

			if (hash != std::string::npos)
			{
				line.erase(hash);
			}

			text += line;
			text += '\n';
		}

		const std::string bom = "\xEF\xBB\xBF";

		if (text.compare(0, bom.size(), bom) == 0)
		{
			text.erase(0, bom.size());
		}

		return text;
	}
}

void checkGraphSize(int vertexCount, int edgeCount)
{
	if (vertexCount < 1 || vertexCount > maxInputVertices)
	{
		throw std::invalid_argument(
			"Число вершин должно быть от 1 до " +
			std::to_string(maxInputVertices) + ".");
	}

	const long long maxEdges =
		1LL * vertexCount * (vertexCount - 1) / 2;

	if (edgeCount < 0 || edgeCount > maxEdges)
	{
		throw std::invalid_argument(
			"Число рёбер должно быть от 0 до n(n-1)/2.");
	}
}

LoadedGraph readGraph(std::istream& input)
{
	std::istringstream tokens(readWithoutComments(input));

	int vertexCount = 0;
	int edgeCount = 0;

	if (!(tokens >> vertexCount >> edgeCount))
	{
		throw std::invalid_argument(
			"Первая строка должна содержать два целых числа: n и m.");
	}

	checkGraphSize(vertexCount, edgeCount);

	Graph graph(vertexCount);

	for (int i = 1; i <= edgeCount; ++i)
	{
		int u = 0;
		int v = 0;

		if (!(tokens >> u >> v))
		{
			throw std::invalid_argument(
				"Ожидалось рёбер: " + std::to_string(edgeCount) +
				", прочитано: " + std::to_string(i - 1) + ".");
		}

		try
		{
			graph.addEdge(u, v);
		}
		catch (const std::exception& error)
		{
			throw std::invalid_argument(
				"Ребро " + std::to_string(i) +
				" (" + std::to_string(u) + " " + std::to_string(v) +
				"): " + error.what());
		}
	}

	std::optional<int> expectedComponents;
	std::string word;

	if (tokens >> word)
	{
		int count = 0;

		if (word != "components" ||
			!(tokens >> count) ||
			count < 1 ||
			count > vertexCount)
		{
			throw std::invalid_argument(
				"После рёбер допустима только строка "
				"\"components K\", где 1 <= K <= n.");
		}

		expectedComponents = count;

		if (tokens >> word)
		{
			throw std::invalid_argument("Лишние данные в конце файла.");
		}
	}

	return LoadedGraph{std::move(graph), expectedComponents};
}

LoadedGraph readGraphFromFile(const std::string& fileName)
{
	std::ifstream file(fileName);

	if (!file)
	{
		throw std::runtime_error("Не удалось открыть файл: " + fileName);
	}

	return readGraph(file);
}
