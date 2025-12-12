package backend;

import java.util.*;

/**
 * A class implementing Dijkstra's shortest path algorithm for finding the shortest path between nodes in a graph.
 * It supports both one-to-one and one-to-all shortest path computations.
 *
 * @author Assiele Meragi MN:3654398
 * @author Eliana Elshani MN:3682263
 * @author Philipp Roth MN: 3662018
 */

public class Dijkstra{

    private final Graph graph;
    private final int[] distances;
    private final int[] predecessors; // Vorgängerknoten für den Pfad
    private final PriorityQueue<NodeDistancePair> priorityQueue;

    /**
     * Konstruktor für Dijkstra-Algorithmus.
     *
     * @param graph Der Graph, auf dem der Algorithmus ausgeführt wird.
     */
    public Dijkstra(Graph graph) {
        this.graph = graph;
        this.distances = new int[graph.getNumNodes()];
        Arrays.fill(distances, Integer.MAX_VALUE); // Initialisiere alle Distanzen auf unendlich
        this.predecessors = new int[graph.getNumNodes()];
        Arrays.fill(predecessors, -1); // Initialisiere alle Vorgänger mit -1
        this.priorityQueue = new PriorityQueue<>(Comparator.comparingInt(NodeDistancePair::getTotalDistance));
    }
    /**
     * Runs the one-to-one Dijkstra algorithm to find the shortest path between a source node and a destination node.
     *
     * @param sourceNode      The starting node.
     * @param destinationNode The target node.
     */
    public void runOneToOne(int sourceNode, int destinationNode) {
        System.out.println("🚀 Starte Dijkstra: Von " + sourceNode + " nach " + destinationNode);

        distances[sourceNode] = 0;
        priorityQueue.add(new NodeDistancePair(sourceNode, 0));

        while (!priorityQueue.isEmpty()) {
            NodeDistancePair currentPair = priorityQueue.poll();
            int currentNode = currentPair.getNode();


            if (currentNode == destinationNode) {
                System.out.println("Zielknoten erreicht: " + destinationNode);
                break;
            }

            int[] neighbors = graph.getAdjacencyArray(currentNode);
            for (int neighbor : neighbors) {
                int edgeWeight = graph.getEdgeWeight(currentNode, neighbor);
                int newDistance = distances[currentNode] + edgeWeight;

                if (newDistance < distances[neighbor]) {
                    distances[neighbor] = newDistance;
                    predecessors[neighbor] = currentNode;
                    priorityQueue.add(new NodeDistancePair(neighbor, newDistance));

                }
            }
        }
    }


    /**
     * Runs the one-to-all Dijkstra algorithm to find the shortest paths from a source node to all other nodes.
     *
     * @param sourceNode The starting node.
     */
    public void runOneToAll(int sourceNode) {
        distances[sourceNode] = 0; // Entfernung vom Ausgangsknoten zu sich selbst ist 0

        priorityQueue.add(new NodeDistancePair(sourceNode, 0)); // Füge sourceNode zur PriorityQueue hinzu

        while (!priorityQueue.isEmpty()) {
            NodeDistancePair currentPair = priorityQueue.poll();
            int currentNode = currentPair.getNode();
            int currentDistance = distances[currentNode];

            int[] neighbors = graph.getAdjacencyArray(currentNode);

            for (int neighbor : neighbors) {
                int edgeWeight = graph.getEdgeWeight(currentNode, neighbor);
                int newDistance = currentDistance + edgeWeight;

                //Aktualisiere die Distanz, wenn der neu berechnete Weg kürzer ist
                if (newDistance < distances[neighbor]) {
                    distances[neighbor] = newDistance;
                    priorityQueue.add(new NodeDistancePair(neighbor, newDistance));
                }
            }
        }
    }


    /**
     * Rekonstruiert den kürzesten Pfad von einem Quellknoten zu einem Zielknoten.
     *
     * @param sourceNode      Startknoten
     * @param destinationNode Zielknoten
     * @return Liste der Knoten-IDs im Pfad
     */
    public List<Integer> reconstructPath(int sourceNode, int destinationNode) {


        Deque<Integer> path = new LinkedList<>();
        int at = destinationNode;

        while (at != -1) {
            path.addFirst(at);
            at = predecessors[at]; // Gehe zum Vorgänger-Knoten
        }

        // Sicherstellen, dass der Pfad beim Startknoten beginnt
        if (path.isEmpty() || path.getFirst() != sourceNode) {
            System.out.println("⚠️ Fehler: Kein gültiger Pfad gefunden!");
            return Collections.emptyList();
        }

        return new ArrayList<>(path);
    }



    /**
     * Returns the shortest distance from the source node to a specific target node.
     *
     * @param node The target node.
     * @return The shortest distance to the target node.
     * @throws IndexOutOfBoundsException if the node index is invalid.
     */
    public int getDistanceToNode(int node) {
        if (node < 0 || node >= distances.length) {
            throw new IndexOutOfBoundsException("Ungültiger Index für Knoten.");
        }

        return distances[node];
    }

    /**
     * Represents a pair of a graph node and its associated total distance.
     * It implements Comparable to allow comparison based on total distance.
     */
    private static class NodeDistancePair implements Comparable<NodeDistancePair> {

        private final int node; //Der index des Graphenknotens
        private int totalDistance; // Die Gesamtdistanz, die mit dem Graphenknoten verbunden ist

        /**
         * Constructs a new NodeDistancePair with the given node index and total distance.
         *
         * @param node          The index of the graph node.
         * @param totalDistance The total distance associated with the graph node.
         */
        NodeDistancePair(int node, int totalDistance) {
            this.node = node;
            this.totalDistance = totalDistance;
        }

        /**
         * Returns the index of the graph node.
         *
         * @return The index of the graph node.
         */
        private int getNode() {
            return this.node;
        }

        /**
         * Returns the total distance associated with the graph node.
         *
         * @return The total distance.
         */
        private int getTotalDistance() {
            return this.totalDistance;
        }

        /**
         * Compares this NodeDistancePair with another based on their total distances.
         *
         * @param other The object to be compared.
         * @return A negative integer, zero, or a positive integer as this object's total distance
         * is less than, equal to, or greater than the other object's total distance.
         */
        @Override
        public int compareTo(NodeDistancePair other) {
            return Integer.compare(this.totalDistance, other.totalDistance);
        }

    }



    /**
     * A comparator for comparing NodeDistancePair objects based on their total distances.
     */
    private static class NodeDistancePairComparator implements Comparator<NodeDistancePair>{

        /**
         * Compares two NodeDistancePair objects.
         *
         * @param pair1 The first NodeDistancePair to be compared.
         * @param pair2 The second NodeDistancePair to be compared.
         * @return A negative integer, zero, or a positive integer as the first argument is less than,
         * equal to, or greater than the second.
         */
        @Override
        public int compare(NodeDistancePair pair1, NodeDistancePair pair2) {
            return Integer.compare(pair1.getTotalDistance(), pair2.getTotalDistance());
        }

    }
}