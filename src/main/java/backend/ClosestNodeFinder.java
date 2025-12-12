package backend;

import java.util.LinkedList;
import java.util.List;

/**
 * @author Assiele Meragi MN:3654398
 * @author  Eliana Elshani MN:MN: 3682263
 * @author Philipp Roth MN: 3662018
 */

/**
 *
 */
public class ClosestNodeFinder {
    private static final double EARTH_RADIUS = 6371 ;
    private final double[] nodeLatitudes;
    private final double[] nodeLongitudes;

    /**
     * Constructs a ClosestNodeFinder instance with the given node coordinates.
     *
     * @param lats Array of node latitudes.
     * @param lons Array of node longitudes.
     */
    public ClosestNodeFinder(double[] lats, double[] lons) {
        this.nodeLatitudes = lats;
        this.nodeLongitudes = lons;
    }

    /**
     * Finds the index of the closest node to the given source coordinates.
     *
     * @param sourceLatitude The latitude of the source point.
     * @param sourceLongitude The longitude of the source point.
     * @return The index of the closest node.
     */
    public int findClosestNode(double sourceLatitude, double sourceLongitude) {
        // Schritt 1: Sammle alle Knoten, die innerhalb des Suchradius liegen
        List<Integer> nearbyNodes = findNearbyNodes(sourceLatitude, sourceLongitude);

        // Schritt 2: Finde den nächsten Knoten aus der Liste
        return findClosest(nearbyNodes, sourceLatitude, sourceLongitude);
    }

    /**
     * Collects all nodes within an expanding search radius until at least one node is found.
     *
     * @param sourceLatitude The latitude of the source point.
     * @param sourceLongitude The longitude of the source point.
     * @return A list of indices of nodes within the search radius.
     */
    private List<Integer> findNearbyNodes(double sourceLatitude, double sourceLongitude) {
        List<Integer> nearbyNodes = new LinkedList<>();
        double searchRadius = 0.1; // Start-Radius in Grad

        // Suche Knoten, die innerhalb des wachsenden Radius liegen
        while (nearbyNodes.isEmpty()) {
            for (int i = 0; i < nodeLatitudes.length; i++) {
                if (isNodeWithinRadius(sourceLatitude, sourceLongitude, nodeLatitudes[i], nodeLongitudes[i], searchRadius)) {
                    nearbyNodes.add(i);
                }
            }
            searchRadius += 0.1; // Erhöhe den Radius, falls keine Knoten gefunden wurden
        }

        return nearbyNodes;
    }

    /**
     * Checks if a node is within the given radius of the source point.
     *
     * @param sourceLatitude The latitude of the source point.
     * @param sourceLongitude The longitude of the source point.
     * @param nodeLatitude The latitude of the node.
     * @param nodeLongitude The longitude of the node.
     * @param radius The search radius in degrees.
     * @return True if the node is within the radius, false otherwise.
     */
    private boolean isNodeWithinRadius(double sourceLatitude, double sourceLongitude, double nodeLatitude, double nodeLongitude, double radius) {
        // Verwende eine optimierte Radiusberechnung, aber bleibe bei Grad-Differenzen
        return Math.abs(sourceLatitude - nodeLatitude) <= radius && Math.abs(sourceLongitude - nodeLongitude) <= radius;
    }

    /**
     * Finds the closest node from a list of nearby nodes based on the Haversine distance.
     *
     * @param nearbyNodes A list of indices of nearby nodes.
     * @param sourceLatitude The latitude of the source point.
     * @param sourceLongitude The longitude of the source point.
     * @return The index of the closest node.
     */
    private int findClosest(List<Integer> nearbyNodes, double sourceLatitude, double sourceLongitude) {
        double minimumDistance = Double.MAX_VALUE;
        int closestNode = -1;

        // Berechne die Haversine-Distanz und finde den nächsten Knoten
        for (int nodeIndex : nearbyNodes) {
            double currentDistance = computeHaversineDistance(sourceLatitude, sourceLongitude, nodeLatitudes[nodeIndex], nodeLongitudes[nodeIndex]);
            if (currentDistance < minimumDistance) {
                minimumDistance = currentDistance;
                closestNode = nodeIndex;
            }
        }

        return closestNode;
    }

    /**
     * Computes the Haversine distance between two geographical points.
     *
     * @param startLat The latitude of the starting point.
     * @param startLong The longitude of the starting point.
     * @param endLat The latitude of the ending point.
     * @param endLong The longitude of the ending point.
     * @return The distance in kilometers.
     */
    private double computeHaversineDistance(double startLat, double startLong, double endLat, double endLong) {

        double dLat = Math.toRadians((endLat - startLat));
        double dLong = Math.toRadians((endLong - startLong));

        startLat = Math.toRadians(startLat);
        endLat = Math.toRadians(endLat);

        double a = haversine(dLat) + Math.cos(startLat) * Math.cos(endLat) * haversine(dLong);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return EARTH_RADIUS * c;
    }


    /**
     * Computes the haversine of an angle.
     *
     * @param distance The angle in radians.
     * @return The haversine of the angle.
     */
    private double haversine(double distance) {
        return Math.pow(Math.sin(distance/2),2);
    }
}
