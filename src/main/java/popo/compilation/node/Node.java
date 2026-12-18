package popo.compilation.node;

import java.util.ArrayList;


public class Node {
    public int type;        // ValidNode.ValidTypes.get("TYPE_NAME")
    public String value;
    public String Ident;    // si "IDENT" ou "FUNC"
    public int index;       // si "REF"
    public int nbVar;       // si "FUNC"

    public int lineNumber;

    public int nbChildren;
    public ArrayList<Node> children;

    public Node(int type) {
        this.type = type;
        this.nbChildren = 0;
        this.children = new ArrayList<>();
    }

    public Node (int type, int valeur) {
        this.type = type;
        this.value = String.valueOf(valeur);
        this.nbChildren = 0;
        this.children = new ArrayList<>();
    }

    public Node (int type, String ident) {
        this.type = type;
        this.Ident = ident;
        this.nbChildren = 0;
        this.children = new ArrayList<>();
    }

    public Node (int type, Node child1) {
        this.type = type;
        this.nbChildren = 1;
        this.children = new ArrayList<Node>() {
            {
                add(child1);
            }
        };
    }

    public Node (int type, Node child1, Node child2) {
        this.type = type;
        this.nbChildren = 2;
        this.children = new ArrayList<Node>()  {
            {
                add(child1);
                add(child2);
            }
        };
    }

    public void addNode (Node child) {
        this.nbChildren++;
        this.children.add(child);
    }
}