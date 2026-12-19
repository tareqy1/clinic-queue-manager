public class Node {
    Node left, middle, right, p;
    Comparable key;
    Object value;

    long count;
    long sumLoads;

    boolean sentinel;

    boolean isLeaf() {
        if (left == null)
            return true;
        else
            return false;
    }
}