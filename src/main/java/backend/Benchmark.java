package backend;

/**
 * @author Assiele Meragi MN:3654398
 * @author  Eliana Elshani MN:3682263
 * @author Philipp Roth MN: 3662018
 */

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Scanner;

public class Benchmark {

    public static void main(String[] args) {
        // read parameters (parameters are expected in exactly this order)
        String graphPath = args[1];
        double lon = Double.parseDouble(args[3]);
        double lat = Double.parseDouble(args[5]);
        String quePath = args[7];
        int sourceNodeId = Integer.parseInt(args[9]);

        System.out.println("Reading graph file and creating graph data structure...");
        long graphReadStart = System.currentTimeMillis();

        Graph myGraph;
        try {
            myGraph = GraphFileReader.readGraphFile(graphPath);
        } catch (IOException e) {
            System.err.println("[ERROR] Failed to read the graph file.");
            e.printStackTrace();
            return;
        }

        long graphReadEnd = System.currentTimeMillis();
        System.out.println("\tgraph read took " + (graphReadEnd - graphReadStart) + "ms");

        System.out.println("Finding closest node to coordinates Lon:" + lon + " Lat:" + lat);
        long nodeFindStart = System.currentTimeMillis();
        double[] coords = {0.0, 0.0};

        // Nutze die Breiten- und Längengrade aus dem Graph-Objekt
        double[] latitudes = myGraph.getAllNodeLatitudes();
        double[] longitudes = myGraph.getAllNodeLongitudes();


        ClosestNodeFinder nodeFinder = new ClosestNodeFinder(latitudes, longitudes);

        int closestNode = nodeFinder.findClosestNode(lat, lon);
        coords[1] = latitudes[closestNode];
        coords[0] = longitudes[closestNode];

        System.out.println("Closest Node ID is: " + closestNode + " Lat is: " + coords[1] + " Lon is: " + coords[0]);
        long nodeFindEnd = System.currentTimeMillis();
        System.out.println("\tfinding node took " + (nodeFindEnd - nodeFindStart) + "ms: " + coords[1] + ", " + coords[0]);

        System.out.println("Running one-to-one Dijkstras for queries in .que file " + quePath);
        long queStart = System.currentTimeMillis();
        try (BufferedReader bufferedReader = new BufferedReader(new FileReader(quePath))) {
            String currLine;
            while ((currLine = bufferedReader.readLine()) != null) {
                int oneToOneSourceNodeId = Integer.parseInt(currLine.substring(0, currLine.indexOf(" ")));
                int oneToOneTargetNodeId = Integer.parseInt(currLine.substring(currLine.indexOf(" ") + 1));
                //int oneToOneDistance = -42;
                Dijkstra oneToOneDistance = new Dijkstra(myGraph);
                oneToOneDistance.runOneToOne(oneToOneSourceNodeId, oneToOneTargetNodeId);

                // Berechne die Distanz zum Zielknoten
                int distance = oneToOneDistance.getDistanceToNode(oneToOneTargetNodeId);

                // Gebe nur die Distanz aus
                System.out.println(distance);
            }
        } catch (Exception e) {
            System.out.println("Exception...");
            e.printStackTrace();
        }
        long queEnd = System.currentTimeMillis();
        System.out.println("\tprocessing .que file took " + (queEnd - queStart) + "ms");

        System.out.println("Computing one-to-all Dijkstra from node id " + sourceNodeId);
        long oneToAllStart = System.currentTimeMillis();

        Dijkstra oneToAllDijkstra = new Dijkstra(myGraph);
        oneToAllDijkstra.runOneToAll(sourceNodeId);
        // TODO: run one-to-all Dijkstra here
        long oneToAllEnd = System.currentTimeMillis();
        System.out.println("\tone-to-all Dijkstra took " + (oneToAllEnd - oneToAllStart) + "ms");

        // ask user for a target node id
        System.out.print("Enter target node id... ");
        int targetNodeId = (new Scanner(System.in)).nextInt();
        int oneToAllDistance = oneToAllDijkstra.getDistanceToNode(targetNodeId);
        // TODO set oneToAllDistance to the distance from sourceNodeId to
        // targetNodeId as computed by the one-to-all Dijkstra
        System.out.println("Distance from " + sourceNodeId + " to " + targetNodeId + " is " + oneToAllDistance);

    }

}
