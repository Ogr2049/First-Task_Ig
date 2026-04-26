public class MyHashMap<K, V> {
    private static final int INITIAL_SIZE = 16;
    private static final float LOAD_FACTOR = 0.75f;

    private Node<K, V>[] bucketsArray;
    private int mySize;
    private int myThreshold;

    @SuppressWarnings("unchecked")
    public MyHashMap() {
        bucketsArray = new Node[INITIAL_SIZE];
        myThreshold = (int) (INITIAL_SIZE * LOAD_FACTOR);
        mySize = 0;
    }

    @SuppressWarnings("unchecked")
    public MyHashMap(int initialCapacity) {
        if (initialCapacity <= 0) {
            throw new IllegalArgumentException("Illegal initial capacity: " + initialCapacity);
        }
        bucketsArray = new Node[initialCapacity];
        myThreshold = (int) (initialCapacity * LOAD_FACTOR);
        mySize = 0;
    }

    private static class Node<K, V> {
        final K myKeyData;
        V myValueData;
        Node<K, V> nextNode;

        Node(K myKeyData, V myValueData, Node<K, V> nextNode) {
            this.myKeyData = myKeyData;
            this.myValueData = myValueData;
            this.nextNode = nextNode;
        }
    }

    public V put(K myKeyData, V myValueData) {
        int myIndex = calculateIndex(myKeyData);
        Node<K, V> currentNode = bucketsArray[myIndex];

        while (currentNode != null) {
            if (myKeysEqual(myKeyData, currentNode.myKeyData)) {
                V oldMyValueData = currentNode.myValueData;
                currentNode.myValueData = myValueData;
                return oldMyValueData;
            }
            currentNode = currentNode.nextNode;
        }

        bucketsArray[myIndex] = new Node<>(myKeyData, myValueData, bucketsArray[myIndex]);
        mySize++;

        if (mySize >= myThreshold) {
            resize();
        }
        return null;
    }

    public V get(K myKeyData) {
        int myIndex = calculateIndex(myKeyData);
        Node<K, V> currentNode = bucketsArray[myIndex];

        while (currentNode != null) {
            if (myKeysEqual(myKeyData, currentNode.myKeyData)) {
                return currentNode.myValueData;
            }
            currentNode = currentNode.nextNode;
        }
        return null;
    }

    public V remove(K myKeyData) {
        int myIndex = calculateIndex(myKeyData);
        Node<K, V> currentNode = bucketsArray[myIndex];
        Node<K, V> previous_Node = null;

        while (currentNode != null) {
            if (myKeysEqual(myKeyData, currentNode.myKeyData)) {
                if (previous_Node == null) {
                    bucketsArray[myIndex] = currentNode.nextNode;
                } else {
                    previous_Node.nextNode = currentNode.nextNode;
                }
                mySize--;
                return currentNode.myValueData;
            }
            previous_Node = currentNode;
            currentNode = currentNode.nextNode;
        }
        return null;
    }

    public int size() {
        return mySize;
    }

    private boolean myKeysEqual(K key1, K key2) {
        if (key1 == null) {
            return key2 == null;
        }
        return key1.equals(key2);
    }

    private int calculateIndex(K myKeyData) {
        if (myKeyData == null) {
            return 0;
        }
        int hashCode = myKeyData.hashCode();
        return (hashCode & 0x7FFFFFFF) % bucketsArray.length;
    }

    @SuppressWarnings("unchecked")
    private void resize() {
        Node<K, V>[] oldArray = bucketsArray;
        bucketsArray = new Node[oldArray.length * 2];
        myThreshold = (int) (bucketsArray.length * LOAD_FACTOR);

        for (int i = 0; i < oldArray.length; i++) {
            Node<K, V> currentNode = oldArray[i];
            while (currentNode != null) {
                Node<K, V> nextNode = currentNode.nextNode;

                int newIndex = calculateIndex(currentNode.myKeyData);
                currentNode.nextNode = bucketsArray[newIndex];
                bucketsArray[newIndex] = currentNode;

                currentNode = nextNode;
            }
        }
    }
}