package backend;

import io.javalin.Javalin;
import io.javalin.http.Context;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
public class Server {

    private static Graph graph;
    private static ClosestNodeFinder nodeFinder;

    public static void main(String[] args) {


        String graphPath = args[1];
        System.out.println(" Lade Graph-Datei: " + graphPath);

        try {
            graph = GraphFileReader.readGraphFile(graphPath);
            nodeFinder = new ClosestNodeFinder(graph.getAllNodeLatitudes(), graph.getAllNodeLongitudes());
        } catch (Exception e) {
            e.printStackTrace();
            System.exit(1);
        }

        // Starte Javalin-Server auf Port 8080
        Javalin app = Javalin.create(config -> {
            config.staticFiles.add("/public");
        }).start(8080);

        app.get("/api/closest-node", ctx -> {
            double lat = Double.parseDouble(ctx.queryParam("lat"));
            double lon = Double.parseDouble(ctx.queryParam("lon"));
            int closestNodeId = nodeFinder.findClosestNode(lat, lon);
            ctx.json(Map.of("id", closestNodeId, "lat", graph.getNodeLatitude(closestNodeId), "lon", graph.getNodeLongitude(closestNodeId)));
        });

        app.get("/api/node-info", ctx -> {
            int nodeId = Integer.parseInt(ctx.queryParam("id"));
            if (nodeId < 0 || nodeId >= graph.getNumNodes()) {
                ctx.status(400).result("Ungültige Knoten-ID!");
                return;
            }

            double lat = graph.getNodeLatitude(nodeId);
            double lon = graph.getNodeLongitude(nodeId);

            ctx.json(Map.of("id", nodeId, "lat", lat, "lon", lon));
        });

        app.get("/api/route", Server::getRoute); // Die oben definierte getRoute()-Methode wird verwendet

        System.out.println(" Javalin-Server läuft auf http://localhost:8080/");
    }

    //  Nächstgelegenen Knoten finden
    private static void getClosestNode(Context ctx) {
        double lat = Double.parseDouble(ctx.queryParam("lat"));
        double lon = Double.parseDouble(ctx.queryParam("lon"));

        int nodeId = nodeFinder.findClosestNode(lat, lon);
        double nodeLat = graph.getNodeLatitude(nodeId);
        double nodeLon = graph.getNodeLongitude(nodeId);

        Map<String, Object> response = new HashMap<>();
        response.put("id", nodeId);
        response.put("lat", nodeLat);
        response.put("lon", nodeLon);

        ctx.json(response);
    }

    // Route berechnen
    private static void getRoute(Context ctx) {
        int start = Integer.parseInt(ctx.queryParam("start"));
        int ziel = Integer.parseInt(ctx.queryParam("ziel"));

        System.out.println("Berechne Route: Start=" + start + ", Ziel=" + ziel);

        Dijkstra dijkstra = new Dijkstra(graph); // Nutze deinen bestehenden Dijkstra-Algorithmus
        dijkstra.runOneToOne(start, ziel); // Berechne den kürzesten Pfad
        List<Integer> path = dijkstra.reconstructPath(start, ziel); // Rekonstruiere den Pfad

        if (path.isEmpty()) {
            ctx.status(404).result(" Keine Route gefunden!");
            return;
        }


        Map<String, Object> geoJson = new HashMap<>();
        geoJson.put("type", "FeatureCollection");

        Map<String, Object> feature = new HashMap<>();
        feature.put("type", "Feature");

        Map<String, Object> geometry = new HashMap<>();
        geometry.put("type", "LineString");

        List<double[]> coordinates = new ArrayList<>();
        for (int nodeId : path) {
            double lat = graph.getNodeLatitude(nodeId);
            double lon = graph.getNodeLongitude(nodeId);
            coordinates.add(new double[]{lon, lat});
        }

        geometry.put("coordinates", coordinates);
        feature.put("geometry", geometry);
        geoJson.put("features", List.of(feature));

        // JSON-Antwort zurückgeben
        ctx.json(geoJson);
    }

}
