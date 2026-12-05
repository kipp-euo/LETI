#ifndef TREE_H
#define TREE_H

#include <algorithm>
#include <cstddef>
#include <iostream>
#include <queue>
#include <random>
#include <string>
#include <utility>
#include <vector>

class Node {
private:
  int data;
  Node *left;
  Node *right;

public:
  explicit Node(int val, Node *l = nullptr, Node *r = nullptr)
      : data(val), left(l), right(r) {}
  ~Node() {
    delete left;
    delete right;
  }

  Node(const Node &) = delete;
  Node &operator=(const Node &) = delete;

  friend class Tree;
};

class Tree {
private:
  Node *root;
  int num;
  int max_num;
  size_t max_row;
  size_t max_data_width;

  // Запрет копирования и перемещения
  Tree(const Tree &) = delete;
  Tree(Tree &&) = delete;
  Tree &operator=(const Tree &) = delete;
  Tree &operator=(Tree &&) = delete;

  // Рекурсивная функция для создания дерева
  Node *build_tree(size_t row) {
    if (row >= max_row || num >= max_num || (row > 0 && rand() % 3 == 0)) {
      return nullptr;
    }

    num++;
    Node *node = new Node(0);
    node->left = build_tree(row + 1);
    node->right = build_tree(row + 1);

    return node;
  }

  // Построение дерева по последовательности A (обход в ширину):
  // A[0] - есть ли корень; затем для каждой существующей вершины в порядке
  // обхода в ширину идут два значения: есть ли левый и есть ли правый потомок.
  // Если значения закончились раньше, недостающие считаются нулями.
  Node *build_from_values(const std::vector<int> &values) {
    if (values.empty()) {
      return nullptr;
    }

    size_t val_idx = 0;
    
    // Создаем корень из первого элемента
    Node *new_root = new Node(values[val_idx++]);
    num++;
    
    std::queue<Node *> q;
    q.push(new_root);

    while (!q.empty() && val_idx < values.size()) {
      Node *curr = q.front();
      q.pop();

      // Добавляем левого потомка, если есть данные
      if (val_idx < values.size()) {
        curr->left = new Node(values[val_idx++]);
        num++;
        q.push(curr->left);
      }

      // Добавляем правого потомка, если есть данные
      if (val_idx < values.size()) {
        curr->right = new Node(values[val_idx++]);
        num++;
        q.push(curr->right);
      }
    }

    return new_root;
  }

  // Рекурсивная функция для симметричной маркировки дерева
  void make_symmetric_marking(Node *node, int &counter) {
    if (!node) {
      return;
    }

    make_symmetric_marking(node->left, counter);
    node->data = ++counter;
    max_data_width = std::max(max_data_width, std::to_string(counter).length());
    make_symmetric_marking(node->right, counter);
  }

public:
  Tree(int start_num = 0, int maxnum = 10, size_t maxrow = 4)
      : root(nullptr), num(start_num), max_num(maxnum), max_row(maxrow),
        max_data_width(1) {}

  ~Tree() { delete root; }

  void make_tree() {
    delete root;
    root = nullptr;
    num = 0;
    max_data_width = 1;
    root = build_tree(0);
    int counter = 0;
    make_symmetric_marking(root, counter);
  }

  // Ручной ввод: сначала N, затем N чисел (0 или 1).
  // Возвращает false при некорректном вводе (дерево при этом не меняется)
  bool read_tree(std::istream &in = std::cin) {
    size_t n;
    if (!(in >> n)) {
      return false;
    }

    std::vector<int> a(n);
    for (size_t i = 0; i < n; i++) {
      if (!(in >> a[i]) || (a[i] != 0 && a[i] != 1)) {
        return false;
      }
    }

    delete root;
    root = nullptr;
    num = 0;
    max_data_width = 1;

    root = build_from_values(a);
    int counter = 0;
    make_symmetric_marking(root, counter);
    return true;
  }

  bool exist() const { return root != nullptr; }

  // Обход в ширину + вычисление Варианта 7
  void bfs() const {
    if (!root) {
      return;
    }

    std::queue<const Node *> q;
    q.push(root);

    // Счетчик вершин с <= 1 потомком
    int countTargetNodes = 0;

    std::cout << "BFS traversal (Symmetrically marked values): ";

    while (!q.empty()) {
      const Node *curr = q.front();
      q.pop();

      std::cout << curr->data << " ";

      int childrenCount = 0;
      if (curr->left) {
        childrenCount++;
        q.push(curr->left);
      }
      if (curr->right) {
        childrenCount++;
        q.push(curr->right);
      }

      // Условие варианта 7: не более одного потомка (0 или 1)
      if (childrenCount <= 1) {
        countTargetNodes++;
      }
    }

    std::cout << "\nVariant 7 result (nodes with <= 1 child): "
              << countTargetNodes << "\n";
  }

  // Выдача дерева на экран снизу вверх с удлиненными ветками из связей
  void print_tree() const {
    if (!exist()) {
      std::cout << "Tree is empty.\n";
      return;
    }

    // Разворачиваем дерево по уровням как полное бинарное (с nullptr на месте пустых)
    std::vector<std::vector<const Node*>> levels;
    levels.push_back(std::vector<const Node*>{root});

    while (true) {
      std::vector<const Node*> next;
      bool has_children = false;
      for (const Node* n : levels.back()) {
        next.push_back(n ? n->left : nullptr);
        next.push_back(n ? n->right : nullptr);
        if (n && (n->left || n->right)) {
          has_children = true;
        }
      }
      if (!has_children) {
        break;
      }
      levels.push_back(std::move(next));
    }

    const size_t depth = levels.size();
    const size_t cell = max_data_width + 6; // Увеличиваем ячейку для запаса под длинные ветки

    std::vector<std::string> lines;

    for (size_t i = 0; i < depth; i++) {
      const size_t slot = cell * (1ULL << (depth - 1 - i));
      std::string line;

      for (const Node* n : levels[i]) {
        std::string s = n ? std::to_string(n->data) : "";

        size_t total_pad = (slot > s.length()) ? slot - s.length() : 0;
        size_t left_pad = total_pad / 2;
        size_t right_pad = total_pad - left_pad;

        // Формируем красивую длинную ветку слева, если есть левый потомок
        std::string left_part = "";
        if (n && n->left) {
          size_t branch_len = left_pad > 3 ? left_pad - 2 : left_pad;
          if (branch_len == 0) branch_len = 1;
          left_part = std::string(branch_len, '`');
          left_part = std::string(left_pad > left_part.length() ? left_pad - left_part.length() : 0, ' ') + left_part;
        } else {
          left_part = std::string(left_pad, ' ');
        }

        // Формируем длинную ветку справа, если есть правый потомок
        std::string right_part = "";
        if (n && n->right) {
          size_t branch_len = right_pad > 3 ? right_pad - 2 : right_pad;
          if (branch_len == 0) branch_len = 1;
          right_part = std::string(branch_len, '`');
          right_part = right_part + std::string(right_pad > right_part.length() ? right_pad - right_part.length() : 0, ' ');
        } else {
          right_part = std::string(right_pad, ' ');
        }

        line += left_part + s + right_part;
      }

      lines.push_back(line);
    }

    // Переворачиваем порядок строк для вывода снизу вверх
    std::reverse(lines.begin(), lines.end());

    for (const auto& line : lines) {
      std::string trimmed = line;
      trimmed.erase(trimmed.find_last_not_of(' ') + 1);
      std::cout << trimmed << '\n';
    }
  }

  bool make_tree_from_vector(const std::vector<int> &values) {
    if (values.empty()) return false;

    delete root;
    root = nullptr;
    num = 0;
    max_data_width = 1;

    root = build_from_values(values);

    // ВАЖНО: Если вы хотите, чтобы метки после построения 
    // перезаписались симметричной разметкой (как требует ЛЭТИ), оставьте эту строку.
    // Если хотите сохранить оригинальные числа из вашего набора как data, закомментируйте make_symmetric_marking.
    
    int counter = 0;
    make_symmetric_marking(root, counter); 

    return true;
  }

  // Построение дерева из случайно сгенерированного массива по маске (0 и 1) с клавиатуры
    bool make_tree_from_random_source_with_mask(size_t n, std::istream &in = std::cin) {
        if (n == 0) return false;

        // 1. Программа сама генерирует случайный массив чисел (например, от 1 до 99)
        std::vector<int> source_values(n);
        std::cout << "Сгенерированный программой набор из " << n << " чисел:\n[ ";
        for (size_t i = 0; i < n; i++) {
            source_values[i] = rand() % 90 + 10; // случайные двузначные числа
            std::cout << source_values[i] << " ";
        }
        std::cout << "]\n\n";

        // 2. Пользователь вводит маску (0 или 1) для каждого элемента
        std::cout << "Введите " << n << " признаков (0 — исключить, 1 — включить в дерево) через пробел:\n> ";
        std::vector<int> mask(n);
        for (size_t i = 0; i < n; i++) {
            if (!(in >> mask[i]) || (mask[i] != 0 && mask[i] != 1)) {
                std::cout << "Ошибка: ожидалось число 0 или 1.\n";
                return false;
            }
        }

        // 3. Отбираем элементы, для которых введена единица
        std::vector<int> filtered_values;
        for (size_t i = 0; i < n; i++) {
            if (mask[i] == 1) {
                filtered_values.push_back(source_values[i]);
            }
        }

        if (filtered_values.empty()) {
            std::cout << "Внимание: не выбрано ни одного элемента (все нули).\n";
            return false;
        }

        // 4. Очищаем старое дерево и строим новое по методу BFS из отфильтрованных данных
        delete root;
        root = nullptr;
        num = 0;
        max_data_width = 1;

        root = build_from_values(filtered_values);
        
        //int counter = 0;
        //make_symmetric_marking(root, counter); // Симметричная разметка по варианту 7
        return true;
    }

    // Рекурсивная функция для обратного обхода (Post-order)
  void post_order_rec(const Node* node) const {
      if (!node) {
          return;
      }
      post_order_rec(node->left);   // 1. Левое поддерево
      post_order_rec(node->right);  // 2. Правое поддерево
      std::cout << node->data << " "; // 3. Корень
  }

  // Публичный метод для запуска обратного обхода
  void post_order() const {
      if (!root) {
          std::cout << "Tree is empty.\n";
          return;
      }
      std::cout << "Post-order traversal (Обратный обход): ";
      post_order_rec(root);
      std::cout << "\n";
  }
};

#endif
