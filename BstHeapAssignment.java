import java.util.PriorityQueue;

/*
 * Programming Assignment 4: Trees and Heaps
 * Part A - Binary Search Tree: insert, search, delete, inorder
 * Part B - Kth largest element using a min-heap (PriorityQueue)
 *
 * Student : Rutuja Lokhande
 * Roll No.: 150096725202
 * Class   : Larry Page
 */
public class BstHeapAssignment {

    // ------------------------------------------------------------------
    // Node class: a key, a left child and a right child
    // (no TreeSet / TreeMap used anywhere)
    // ------------------------------------------------------------------
    static class Node {
        int key;
        Node left;
        Node right;

        Node(int key) {
            this.key = key;
        }
    }

    // When true, insert() and kthLargest() print their dry-run rows.
    static boolean TRACE = false;
    static StringBuilder path = new StringBuilder();

    // ------------------------------------------------------------------
    // Part A, function 1: insert a key (no duplicates); returns the root
    // ------------------------------------------------------------------
    static Node insert(Node root, int key) {
        if (root == null) {
            return new Node(key);             // empty spot: new node goes here
        }
        if (key < root.key) {
            if (TRACE) path.append(path.length() > 0 ? ", then " : "").append("left of ").append(root.key);
            root.left = insert(root.left, key);
        } else if (key > root.key) {
            if (TRACE) path.append(path.length() > 0 ? ", then " : "").append("right of ").append(root.key);
            root.right = insert(root.right, key);
        }
        // key == root.key: duplicate, do nothing
        return root;
    }

    // ------------------------------------------------------------------
    // Part A, function 2: search for a key (iterative)
    // ------------------------------------------------------------------
    static boolean search(Node root, int key) {
        Node cur = root;
        while (cur != null) {
            if (key == cur.key) {
                return true;
            }
            cur = (key < cur.key) ? cur.left : cur.right;
        }
        return false;
    }

    // ------------------------------------------------------------------
    // Part A, function 3: delete a key; returns the (possibly new) root
    // ------------------------------------------------------------------
    static Node delete(Node root, int key) {
        if (root == null) {
            return null;                      // key not in the tree: do nothing
        }
        if (key < root.key) {
            root.left = delete(root.left, key);
        } else if (key > root.key) {
            root.right = delete(root.right, key);
        } else {
            // found the node to delete
            if (root.left == null) {          // case (a) no child, or (b) only right child
                return root.right;
            }
            if (root.right == null) {         // case (b) only left child
                return root.left;
            }
            // case (c) two children: copy the smallest key of the right subtree,
            // then delete that smallest key from the right subtree
            Node smallest = root.right;
            while (smallest.left != null) {
                smallest = smallest.left;
            }
            root.key = smallest.key;
            root.right = delete(root.right, smallest.key);
        }
        return root;
    }

    // ------------------------------------------------------------------
    // Part A, function 4: print keys in increasing order (left, root, right)
    // ------------------------------------------------------------------
    static void inorder(Node root) {
        if (root == null) {
            return;
        }
        inorder(root.left);
        System.out.print(root.key + " ");
        inorder(root.right);
    }

    // Helper used only to check results: same order, but returns text.
    static String inorderString(Node root) {
        StringBuilder sb = new StringBuilder();
        fill(root, sb);
        return sb.toString().trim();
    }

    private static void fill(Node root, StringBuilder sb) {
        if (root == null) {
            return;
        }
        fill(root.left, sb);
        sb.append(root.key).append(' ');
        fill(root.right, sb);
    }

    // ------------------------------------------------------------------
    // Part B: kth largest using a min-heap that never holds more than k numbers
    // ------------------------------------------------------------------
    static int kthLargest(int[] nums, int k) {
        PriorityQueue<Integer> heap = new PriorityQueue<>();   // min-heap
        for (int num : nums) {
            heap.add(num);
            if (heap.size() > k) {
                heap.poll();                  // remove the smallest
            }
            if (TRACE) {
                PriorityQueue<Integer> copy = new PriorityQueue<>(heap);
                StringBuilder sb = new StringBuilder();
                while (!copy.isEmpty()) {
                    sb.append(sb.length() > 0 ? ", " : "").append(copy.poll());
                }
                System.out.println("  add " + num + " -> heap holds {" + sb + "}");
            }
        }
        return heap.peek();                   // top of the heap = kth largest
    }

    // ------------------------------------------------------------------
    // Test runners
    // ------------------------------------------------------------------
    static int passed = 0;
    static int total = 0;

    static void begin(String title) {
        total++;
        System.out.println("Test " + total + " [" + title + "]");
    }

    static void end(boolean ok) {
        if (ok) {
            passed++;
        }
        System.out.println("   Result  : " + (ok ? "PASS" : "FAIL"));
        System.out.println();
    }

    static void checkInorder(String title, Node root, String expected, String extra) {
        begin(title);
        System.out.print("   inorder : ");
        inorder(root);                                  // the required print function
        System.out.println("  (expected " + expected + ")" + extra);
        end(inorderString(root).equals(expected));
    }

    static void testKth(int[] nums, int k, int expected) {
        StringBuilder a = new StringBuilder("[");
        for (int i = 0; i < nums.length; i++) {
            a.append(i == 0 ? "" : ",").append(nums[i]);
        }
        a.append("]");
        begin("Kth largest");
        System.out.println("   nums = " + a + ", k = " + k);
        int actual = kthLargest(nums, k);
        System.out.println("   kthLargest : " + actual + "   (expected " + expected + ")");
        end(actual == expected);
    }

    public static void main(String[] args) {
        // Optional: run with the argument "trace" to print the dry-run rows.
        if (args.length > 0 && args[0].equals("trace")) {
            TRACE = true;
            System.out.println("=== Dry run: building the sample tree ===");
            Node root = null;
            for (int key : new int[]{50, 30, 70, 20, 40, 60, 80}) {
                path.setLength(0);
                root = insert(root, key);
                System.out.println("  insert " + key + ": " + (path.length() == 0 ? "becomes the root" : path));
            }
            System.out.println("=== Dry run: kthLargest on [3,2,1,5,6,4], k=2 ===");
            System.out.println("  result: " + kthLargest(new int[]{3, 2, 1, 5, 6, 4}, 2));
            return;
        }

        System.out.println("===== Part A: Binary Search Tree =====");
        System.out.println();
        Node root = null;
        for (int key : new int[]{50, 30, 70, 20, 40, 60, 80}) {
            root = insert(root, key);                 // always store the result back
        }
        checkInorder("BST insert 50,30,70,20,40,60,80", root, "20 30 40 50 60 70 80", "");

        begin("BST search");
        boolean s60 = search(root, 60);
        boolean s65 = search(root, 65);
        System.out.println("   search(60) : " + s60 + "   (expected true)");
        System.out.println("   search(65) : " + s65 + "   (expected false)");
        end(s60 && !s65);

        root = insert(root, 40);                      // duplicate
        checkInorder("BST insert(40) again", root, "20 30 40 50 60 70 80", "   (no duplicate added)");

        root = delete(root, 20);                      // no child
        checkInorder("BST delete(20), no child", root, "30 40 50 60 70 80", "");

        root = delete(root, 30);                      // one child (40)
        checkInorder("BST delete(30), one child", root, "40 50 60 70 80", "");

        root = delete(root, 50);                      // two children, root changes
        checkInorder("BST delete(50), two children (root)", root, "40 60 70 80", "   new root = " + root.key + " (expected 60)");

        root = delete(root, 99);                      // key not present
        checkInorder("BST delete(99), not present", root, "40 60 70 80", "   (no change, no error)");

        Node empty = null;
        begin("BST empty tree search(5)");
        boolean e5 = search(empty, 5);
        System.out.println("   search(5) : " + e5 + "   (expected false)");
        end(!e5);

        System.out.println("===== Part B: Kth largest element =====");
        System.out.println();
        testKth(new int[]{3, 2, 1, 5, 6, 4}, 2, 5);
        testKth(new int[]{3, 2, 3, 1, 2, 4, 5, 5, 6}, 4, 4);
        testKth(new int[]{7}, 1, 7);
        testKth(new int[]{5, 5, 5}, 2, 5);
        testKth(new int[]{-1, -5, -3}, 3, -5);
        testKth(new int[]{1, 2, 3, 4}, 1, 4);

        System.out.println("===== Summary: " + passed + " / " + total + " tests passed =====");
    }
}