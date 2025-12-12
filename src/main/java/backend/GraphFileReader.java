package backend;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

/**
 * A utility class for reading graph data from a file and constructing a Graph object.
 * The input file must follow a specific format with node and edge information.
 *
 * @author Assiele Meragi MN:3654398
 * @author Eliana Elshani MN:3682263
 * @author Philipp Roth MN: 3662018
 */

public class GraphFileReader {

    /**
     * Reads a graph file and constructs a Graph object.
     *
     * @param graphPath The file path to the graph file.
     * @return A Graph object containing the nodes and edges read from the file.
     * @throws IOException If an error occurs while reading the file.
     */
    public static Graph readGraphFile(String graphPath) throws IOException {
        System.out.println("Reading graph file: " + graphPath);

        try (BufferedReader reader = new BufferedReader(new FileReader(graphPath))) {
            String line;

            // Skip first 5 lines
            for (int i = 0; i < 5; i++) {
                line = reader.readLine();
            }

            // Read the number of nodes and edges
            int numNodes = Integer.parseInt(reader.readLine());
            int numEdges = Integer.parseInt(reader.readLine());

            System.out.printf("Node amount: %d\n", numNodes);
            System.out.printf("Edges amount: %d\n", numEdges);

            // Initialize arrays for nodes and edges
            int[] ids = new int[numNodes];
            double[] lats = new double[numNodes];
            double[] lons = new double[numNodes];
            int[] dikstraWeights = new int[numNodes];

            int[] edgeSrcs = new int[numEdges];
            int[] edgeTrgs = new int[numEdges];
            int[] edgeWeights = new int[numEdges];

            // Read nodes
            for (int i = 0; i < numNodes; i++) {
                line = reader.readLine();
                String[] data = line.split(" ");

                ids[i] = Integer.parseInt(data[0]);
                lats[i] = Double.parseDouble(data[2]);
                lons[i] = Double.parseDouble(data[3]);
                dikstraWeights[i] = Integer.MAX_VALUE;

                // Debug progress for every 1 million nodes
                if (i % 1000000 == 0) {
                    System.out.println( + i + " nodes");
                }
            }

            // Read edges
            for (int i = 0; i < numEdges; i++) {
                line = reader.readLine();
                String[] data = line.split(" ");

                edgeSrcs[i] = Integer.parseInt(data[0]);
                edgeTrgs[i] = Integer.parseInt(data[1]);
                edgeWeights[i] = Integer.parseInt(data[2]);

                // Debug progress for every 1 million edges
                if (i % 1000000 == 0) {
                    System.out.println( i+ " edges");
                }
            }

            // Return a new Graph object
            return new Graph(lats, lons, dikstraWeights, edgeSrcs, edgeTrgs, edgeWeights);
        }
    }
}
