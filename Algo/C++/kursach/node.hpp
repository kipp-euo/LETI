#ifndef NODE_H
#define NODE_H

class Node {
public:
	char data = 0;
	Node* prev = nullptr;
	Node* next = nullptr;

	Node(char c = 0, Node* p = nullptr, Node* n = nullptr)
	    : data(c), prev(p), next(n) {};
	~Node() {
		delete prev;
		delete next;
	};
	Node(const Node&) = delete;
	Node& operator=(const Node&) = delete;

	friend class Graph;
};

#endif /* NODE_H */
