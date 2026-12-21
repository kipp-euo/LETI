#ifndef GRAPH_H
#define GRAPH_H

#include "node.hpp"

class Graph {
private:
	Node* root = nullptr;

public:
	Graph() { root = new Node(); };
	Graph(Node* r) : root(r) {};
	~Graph() {
		while (root) {
			
		}
	}
};

#endif /* GRAPH_H */
