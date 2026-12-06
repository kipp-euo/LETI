#ifndef GRAPH_H
#define GRAPH_H

#include <vector>

struct SpanningForest 
{
    std::vector<int> parent; 
    std::vector<int> depth;
    std::vector<int> component;
    int componentCount = 0;  
};

class Graph 
{
public:
    explicit Graph(int vertexCount);

    Graph() = delete;
    Graph(const Graph&) = delete;
    Graph& operator=(const Graph&) = delete;

    Graph(Graph&&) noexcept = default;
    Graph& operator=(Graph&&) noexcept = default;

    ~Graph() = default;

    void addEdge(int u, int v);

    int vertexCount() const noexcept;
    int edgeCount() const noexcept;

    SpanningForest buildBreadthFirstForest(int startVertex = 0) const;

    const std::vector<int>& neighbors(int vertex) const;

private:
    int vertexCount_;
    int edgeCount_;
    std::vector<std::vector<int>> adjacency_;
};

#endif // GRAPH_H