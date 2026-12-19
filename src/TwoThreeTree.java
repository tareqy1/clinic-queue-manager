public class TwoThreeTree {

    private Node root;
    private final Comparable minKey, maxKey;

    TwoThreeTree(Comparable minKey, Comparable maxKey) {
        this.minKey = minKey;
        this.maxKey = maxKey;
        Init();
    }

    // Init(T)
    private void Init() {
        Node x = new Node();
        Node l = newLeaf(minKey, null, true, 0, 0);
        Node m = newLeaf(maxKey, null, true, 0, 0);
        SetChildren(x, l, m, null);
        root = x;
    }

    Object get(Comparable k) {
        Node leaf = Search(root, k);
        if (leaf == null)
            return null;
        else
            return leaf.value;
    }

    void put(Comparable k, Object v) {
        put(k, v, 1, 0);
    }

    void put(Comparable k, Object v, long leafCount, long leafSum) {
        Node existing = Search(root, k);
        if (existing != null) {
            existing.value = v;
            return;
        }
        Node z = newLeaf(k, v, false, leafCount, leafSum);
        Insert(z);
    }

    void delete(Comparable k) {
        Node leaf = Search(root, k);
        if (leaf == null)
            return;
        Delete(leaf);
    }

    LoadStats BoundStats(Comparable bound) {
        Node x = root;
        long c = 0;
        long s = 0;

        while (!x.isLeaf()) {
            if (cmp(bound, x.left.key) <= 0) {
                x = x.left;
            } else if (cmp(bound, x.middle.key) <= 0 || x.right == null) {
                c += x.left.count;
                s += x.left.sumLoads;
                x = x.middle;
            } else {
                c += x.left.count + x.middle.count;
                s += x.left.sumLoads + x.middle.sumLoads;
                x = x.right;
            }
        }

        if (cmp(x.key, bound) <= 0) {
            c += x.count;
            s += x.sumLoads;
        }

        return new LoadStats(c, s);
    }

    private static int cmp(Comparable a, Comparable b) {
        return a.compareTo(b);
    }

    private Node newLeaf(Comparable k, Object v, boolean sentinel, long leafCount, long leafSum) {
        Node z = new Node();
        z.key = k;
        z.value = v;
        z.sentinel = sentinel;

        if (sentinel) {
            z.count = 0;
        } else {
            z.count = leafCount;
        }

        if (sentinel) {
            z.sumLoads = 0;
        } else {
            z.sumLoads = leafSum;
        }

        return z;
    }

    /* ---------------- Search(x,k) ---------------- */
    private Node Search(Node x, Comparable k) {
        while (!x.isLeaf()) {
            if (cmp(k, x.left.key) <= 0) x = x.left;
            else if (cmp(k, x.middle.key) <= 0 || x.right == null) x = x.middle;
            else x = x.right;
        }
        return (cmp(k, x.key) == 0) ? x : null;
    }

    /* ---------------- UpdateKey(x) ---------------- */
    private void UpdateKey(Node x) {
        if (x == null || x.isLeaf()) return;

        Comparable k = x.left.key;
        long c = x.left.count;
        long s = x.left.sumLoads;

        if (x.middle != null) {
            k = x.middle.key;
            c += x.middle.count;
            s += x.middle.sumLoads;
        }
        if (x.right != null) {
            k = x.right.key;
            c += x.right.count;
            s += x.right.sumLoads;
        }

        x.key = k;
        x.count = c;
        x.sumLoads = s;
    }

    /* ---------------- SetChildren(x,l,m,r) ---------------- */
    private void SetChildren(Node x, Node l, Node m, Node r) {
        x.left = l;
        x.middle = m;
        x.right = r;

        if (l != null) l.p = x;
        if (m != null) m.p = x;
        if (r != null) r.p = x;

        UpdateKey(x);
    }

    /* ---------------- Insert(T,z) ---------------- */
    private void Insert(Node z) {
        Node y = root;
        while (!y.isLeaf()) {
            if (cmp(z.key, y.left.key) < 0) y = y.left;
            else if (cmp(z.key, y.middle.key) < 0 || y.right == null) y = y.middle;
            else y = y.right;
        }

        Node x = y.p;
        Node split = InsertAndSplit(x, z);

        while (x != root) {
            x = x.p;
            if (split != null) split = InsertAndSplit(x, split);
            else UpdateKey(x);
        }

        if (split != null) {
            Node w = new Node();
            SetChildren(w, x, split, null);
            w.p = null;
            root = w;
        }
    }

    /* ---------------- InsertAndSplit(x,z) ---------------- */
    private Node InsertAndSplit(Node x, Node z) {
        Node l = x.left, m = x.middle, r = x.right;

        if (r == null) {
            if (cmp(z.key, l.key) < 0) SetChildren(x, z, l, m);
            else if (cmp(z.key, m.key) < 0) SetChildren(x, l, z, m);
            else SetChildren(x, l, m, z);
            return null;
        }

        Node y = new Node();

        if (cmp(z.key, l.key) < 0) {
            SetChildren(x, z, l, null);
            SetChildren(y, m, r, null);
        } else if (cmp(z.key, m.key) < 0) {
            SetChildren(x, l, z, null);
            SetChildren(y, m, r, null);
        } else if (cmp(z.key, r.key) < 0) {
            SetChildren(x, l, m, null);
            SetChildren(y, z, r, null);
        } else {
            SetChildren(x, l, m, null);
            SetChildren(y, r, z, null);
        }

        return y;
    }

    /* ---------------- Delete(T,x) ---------------- */
    private void Delete(Node x) {
        Node y = x.p;

        if (x == y.left) SetChildren(y, y.middle, y.right, null);
        else if (x == y.middle) SetChildren(y, y.left, y.right, null);
        else SetChildren(y, y.left, y.middle, null);

        while (y != null) {
            if (y.middle != null) {
                UpdateKey(y);
                y = y.p;
            } else {
                if (y != root) y = BorrowOrMerge(y);
                else {
                    root = y.left;
                    root.p = null;
                    return;
                }
            }
        }
    }

    /* ---------------- BorrowOrMerge(y) ---------------- */
    private Node BorrowOrMerge(Node y) {
        Node z = y.p;

        if (y == z.left) {
            Node x = z.middle;
            if (x.right != null) {
                SetChildren(y, y.left, x.left, null);
                SetChildren(x, x.middle, x.right, null);
            } else {
                SetChildren(x, y.left, x.left, x.middle);
                SetChildren(z, x, z.right, null);
            }
            return z;
        }

        if (y == z.middle) {
            Node x = z.left;
            if (x.right != null) {
                SetChildren(y, x.right, y.left, null);
                SetChildren(x, x.left, x.middle, null);
            } else {
                SetChildren(x, x.left, x.middle, y.left);
                SetChildren(z, x, z.right, null);
            }
            return z;
        }

        Node x = z.middle;
        if (x.right != null) {
            SetChildren(y, x.right, y.left, null);
            SetChildren(x, x.left, x.middle, null);
        } else {
            SetChildren(x, x.left, x.middle, y.left);
            SetChildren(z, z.left, x, null);
        }

        return z;
    }
}
