#include "tree.h"
#include <clocale>
#include <ctime>

int main() {
    setlocale(LC_ALL, "Russian");
    srand(static_cast<unsigned int>(time(nullptr)));

    Tree myTree(0, 50, 5);

    // Указываем количество элементов (например, 10)
    // Программа сгенерирует их сама, а вы введете маску из 0 и 1
    if (myTree.make_tree_from_random_source_with_mask(10)) {
        std::cout << "\nДерево успешно построено из выбранных элементов!\n";
        myTree.print_tree();
        std::cout << '\n';
        myTree.bfs();
		myTree.post_order();
    } else {
        std::cout << "Не удалось построить дерево.\n";
    }

    return 0;
}