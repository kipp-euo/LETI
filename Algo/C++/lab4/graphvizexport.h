#ifndef GRAPHVIZ_EXPORT_H
#define GRAPHVIZ_EXPORT_H

#include <string>

#include "graph.h"

void exportGraphAndForestToDot(
    const Graph& graph,
    const SpanningForest& forest,
    const std::string& fileName);

#endif // GRAPHVIZ_EXPORT_H