package backend;

import java.util.*;
import java.util.stream.IntStream;

/**
 * Represents a graph using primitive arrays for node coordinates and Dijkstra weights,
 * and an adjacency list for edge relationships.
 *
 * @author Assiele Meragi MN:3654398
 * @author  Eliana Elshani MN:MN: 3682263
 * @author Philipp Roth MN: 3662018
 */

public class Graph {

    //number of nodes in the graph
    private final int numNodes;


    //Number of edges in the graph
    private final int numEdges;

    //Array for node coordinate
    private final double[] nodeLatitudes; //Array of latitude
    private final double[] nodeLongitudes; // Array of longitude

    //Array for Dijkstra weights of nodes
    private final int[] dijkstraWeights;

    //Array for graph structure
    private final int[] offsets; //Array storing offsets for adjacency list
    private final int[] adjacencyArray; // Adjacency list storing destination nodes for each source node
    private final int[] edgeWeights; // Array storing weights for each edge


    /**
     * Constructs a graph with the specified parameters
     * @param latitudes
     * @param longitudes
     * @param dijkstraWeights
     * @param sources
     * @param targets
     * @param edgeWeights
     */
    public Graph(double[] latitudes, double[] longitudes, int[] dijkstraWeights, int[] sources, int[] targets, int[] edgeWeights){

        if(latitudes.length != longitudes.length || latitudes.length != dijkstraWeights.length){
            throw new IllegalArgumentException("Input is invalid");
        }

        // lats ist ein Array von Breitengraden, die Länge des Arrays repräsentiert die Anzahl der Knoten im Graphen
        // sources ist ein Array, das die Quellknoten für jede Kante im Graphen enthält, Länge dieses Arrays = Anzahl der Kanten
        this.numNodes = latitudes.length;
        this.numEdges = sources.length;

        this.nodeLatitudes = latitudes;
        this.nodeLongitudes = longitudes;
        this.dijkstraWeights = dijkstraWeights;

        this.offsets = buildOffsets(numNodes,numEdges,sources);
        this.adjacencyArray = targets;
        this.edgeWeights = edgeWeights;
    }

    /**
     * gibt die Anzahl der Knoten im Graph zurück
     *
     * @return Anzahl der Knoten
     */
    public int getNumNodes(){
        return this.numNodes;
    }

    /**
     * gibt Anzahl der Kanten im Graph zurück
     * @return Anzahl der Kanten
     */
    public int getNumEdges() {
        return this.numEdges;
    }

    /**
     * Gibt die Breitengrade aller Knoten im Graphen zurück
     * @return Ein Array der Breitengrade
     */
    public double[] getAllNodeLatitudes() {
        return nodeLatitudes.clone();
    }

    /**
     * Gibt die Längengrade aller Knoten im Graphen zurück
     * @return Ein Array der Längengrade
     */
    public double[] getAllNodeLongitudes() {
        return nodeLongitudes.clone();
    }

    /**
     * Gibt die komplette Adjazenzliste zurück
     * @return Array der Zielknoten für jeden Quellknoten
     */
    public int[] getAllAdjacencyArray(){
        return adjacencyArray.clone();
    }

    public double[] getNodePosition(int node){
        if (node < 0 || node >= numNodes) {
            throw new IndexOutOfBoundsException("INVALID INDEX FOR NODE");
        }
        return new double[]{nodeLatitudes[node], nodeLongitudes[node]};
    }
    /**
     * gibt die Breitengrad-Koordinate eines Knotens mit dem angeg. Index zurück
     * @param index der index des Knotens
     * @return der Breitengrad des Knotens
     */
    public double getNodeLongitude(int index) {
        return nodeLongitudes[index];
    }

    /**
     * Gibt die Längengrad-Koordinate eines Knotens mit dem angegebenen Index zurück.
     *
     * @param index Der Index des Knotens.
     * @return Der Längengrad des Knotens.
     */
    public double getNodeLatitude(int index){
        return nodeLatitudes[index];
    }

    /**
     * Gibt das Dijkstra-Gewicht eines Knotens mit dem angegebenen Index zurück.
     *
     * @param index Der Index des Knotens.
     * @return Das Dijkstra-Gewicht des Knotens.
     */
    public int getNodeDijkstraWeight(int index){
        return dijkstraWeights[index];
    }

    /**
     * gibt die Offsets für die Adjazenzliste eines Knotens mit dem ang. Index zurück
     * @param index
     * @return die Offsets für die Adjazenzliste des Knotens
     */
    public int[] getOffsets(int index) {
        // Erzeugt einen IntStream, der Werte im Bereich [offsets[index], offsets[index + 1]) enthält.
        // Diese Werte repräsentieren die Indizes der Kanten für den gegebenen Knoten (index).
        return IntStream.range(offsets[index], offsets[index + 1]).toArray();
    }

    /**
     * Gibt die Adjazenzliste eines Knotens mit dem angegebenen Index zurück.
     *
     * @param index Der Index des Knotens.
     * @return Die Adjazenzliste des Knotens.
     */
    public int[] getAdjacencyArray(int index) {
        return Arrays.copyOfRange(adjacencyArray, offsets[index], offsets[index+1]);
    }

    /**
     * Gibt das Gewicht einer Kante zwischen den beiden angegebenen Knoten zurück.
     *
     * @param sourceIndex Der Index des Quellknotens.
     * @param targetIndex Der Index des Zielknotens.
     * @return Das Gewicht der Kante zwischen den beiden Knoten.
     * @throws IndexOutOfBoundsException Wenn die angegebenen Indizes ungültig sind.
     */
    public int getEdgeWeight(int sourceIndex, int targetIndex) {
        if (sourceIndex < 0 || sourceIndex >= numNodes || targetIndex < 0 || targetIndex >= numNodes) {
            throw new IndexOutOfBoundsException("Ungültige Indizes für Knoten.");
        }

        // Durchsuche die Adjazenzliste des Quellknotens nach der Kante zum Zielknoten
        for (int i = offsets[sourceIndex]; i < offsets[sourceIndex + 1]; i++) {
            if (adjacencyArray[i] == targetIndex) {
                return edgeWeights[i];
            }
        }

        // Wenn keine Kante gefunden wurde, ist das Gewicht unendlich (oder ein Platzhalterwert).
        return Integer.MAX_VALUE; // Du kannst dies anpassen, je nachdem, wie du ungewichtete Kanten behandeln möchtest.
    }

    // Private helper method to build the offset table for adjacency list
    private static int[] buildOffsets(int numNodes, int numEdges, int[]sources){
        int[] offsets=new int[numNodes+1]; //Array wird erstellt, das die Offsets für jeden Knoten und einen zusätzl. Eintrag für den Endpunkt der letzten Kante

        for(int i=0, offset=0;i<numNodes;i++){ // durchläuft alle Knoten
            while(offset<numEdges && sources[offset]==i){ // zählt die Kanten für den akt. Knoten, geht durch das Array sources und erhöht den Offset wenn aources und index übereinstimmen
                offset++;
            }
            offsets[i+1] = offset;
        }
        return offsets;
    }
}
