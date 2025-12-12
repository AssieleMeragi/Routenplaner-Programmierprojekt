var map = L.map('map').setView([48.7452, 9.1061], 15);

L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
    attribution: '&copy; OpenStreetMap Contributors'
}).addTo(map);

var startMarker, zielMarker;
var germanyPolygon = null;  // Hier wird das Deutschland-Polygon gespeichert

fetch('/germany.json')
    .then(response => {
        if (!response.ok) {
            throw new Error(" Fehler: GeoJSON konnte nicht geladen werden!");
        }
        return response.json();
    })
    .then(data => {
        let geometry = data.features[0].geometry;
        if (geometry.type === "MultiPolygon") {
            germanyPolygon = turf.multiPolygon(geometry.coordinates);
        } else {
            germanyPolygon = turf.polygon(geometry.coordinates);
        }
        console.log(" Deutschland-Grenzen erfolgreich geladen!");
    })
    .catch(error => console.error(error));

// 🌍 Prüfen, ob ein Punkt in Deutschland liegt
function isInGermany(lat, lon) {
    if (!germanyPolygon) {
        console.warn(" Deutschland-Grenzen noch nicht geladen!");
        return false;
    }

    let point = turf.point([lon, lat]);
    let inside = turf.booleanPointInPolygon(point, germanyPolygon);

    console.log(` Prüfe Punkt: ${lat}, ${lon} | Ergebnis: ${inside ? "Innerhalb Deutschlands" : " Außerhalb"}`);

    return inside;
}

map.on('click', async function (e) {
    let lat = e.latlng.lat;
    let lon = e.latlng.lng;

    if (!isInGermany(lat, lon)) {
        let errorModal = new bootstrap.Modal(document.getElementById('errorModal'));
        errorModal.show();
        return;
    }

    if (!startMarker) {
        await setStart(e.latlng);
    } else if (!zielMarker) {
        await setZiel(e.latlng);
    }
});




async function getClosestNode(lat, lon) {
    try {
        let response = await fetch(`/api/closest-node?lat=${lat}&lon=${lon}`);
        let data = await response.json();

        console.log(" Gefundener nächster Knoten:", data);
        return data;
    } catch (error) {
        console.error(" Fehler bei der Knotenberechnung:", error);
        return null;
    }
}


// Holen von Breiten- und Längengrad basierend auf Knoten-ID
async function getNodeInfo(nodeId) {
    try {
        let response = await fetch(`/api/node-info?id=${nodeId}`);
        if (!response.ok) throw new Error("Knoten nicht gefunden!");
        let data = await response.json();
        return data;
    } catch (error) {
        console.error("Fehler beim Abrufen der Knoten-Infos:", error);
        return null;
    }
}

// Setzt den Startpunkt basierend auf dem nächstgelegenen Knoten
async function setStart(latlng) {
    let nodeData = await getClosestNode(latlng.lat, latlng.lng);

    if (!nodeData || !nodeData.id) {
        console.error(" Kein nächster Knoten gefunden!");
        return;
    }

    let nodeLatLng = L.latLng(nodeData.lat, nodeData.lon); // Knoten-Koordinaten

    if (startMarker) {
        map.removeLayer(startMarker);
    }

    startMarker = L.marker(nodeLatLng, { draggable: false }).addTo(map)
        .bindPopup(`<b>Startpunkt</b><br>ID: ${nodeData.id}`).openPopup();

    document.getElementById("start-lat").value = nodeData.lat.toFixed(6);
    document.getElementById("start-lng").value = nodeData.lon.toFixed(6);
    document.getElementById("start-node-id").value = nodeData.id;
}

// Setzt den Zielpunkt basierend auf dem nächstgelegenen Knoten
async function setZiel(latlng) {
    let nodeData = await getClosestNode(latlng.lat, latlng.lng);

    if (!nodeData || !nodeData.id) {
        console.error(" Kein nächster Knoten gefunden!");
        return;
    }

    let nodeLatLng = L.latLng(nodeData.lat, nodeData.lon); // Knoten-Koordinaten

    if (zielMarker) {
        map.removeLayer(zielMarker);
    }

    zielMarker = L.marker(nodeLatLng, { draggable: false}).addTo(map)
        .bindPopup(`<b>Zielpunkt</b><br>ID: ${nodeData.id}`).openPopup();

    document.getElementById("ziel-lat").value = nodeData.lat.toFixed(6);
    document.getElementById("ziel-lng").value = nodeData.lon.toFixed(6);
    document.getElementById("ziel-node-id").value = nodeData.id;
}

// Falls Nutzer Knoten-ID eingibt, Breiten-/Längengrad automatisch setzen

    document.getElementById("start-node-id").addEventListener("input", async function () {
        let nodeId = this.value.trim();
        if (nodeId) {
            let data = await getNodeInfo(nodeId);
            if (data && data.lat && data.lon) {
                document.getElementById("start-lat").value = data.lat;
                document.getElementById("start-lng").value = data.lon;

                if (!startMarker) {
                    startMarker = L.marker([data.lat, data.lon], { draggable: false }).addTo(map)
                        .bindPopup("<b>Startpunkt</b>").openPopup();
                } else {
                    startMarker.setLatLng([data.lat, data.lon]);
                }
            } else {
                console.warn(" Keine gültigen Knoten-Daten!");
            }
        }
    });

    document.getElementById("ziel-node-id").addEventListener("input", async function () {
        let nodeId = this.value.trim();
        if (nodeId) {
            let data = await getNodeInfo(nodeId);
            if (data && data.lat && data.lon) {
                document.getElementById("ziel-lat").value = data.lat;
                document.getElementById("ziel-lng").value = data.lon;

                if (!zielMarker) {
                    zielMarker = L.marker([data.lat, data.lon], { draggable: false }).addTo(map)
                        .bindPopup("<b>Zielpunkt</b>").openPopup();
                } else {
                    zielMarker.setLatLng([data.lat, data.lon]);
                }
            } else {
                console.warn(" Keine gültigen Knoten-Daten!");
            }
        }
    });
// Event-Listener für den Anleitung-Button
document.getElementById("anleitungButton").addEventListener("click", function () {
    let anleitungModal = new bootstrap.Modal(document.getElementById('anleitungModal'));
    anleitungModal.show();
});

// Route berechnen
// Route berechnen
function berechneRoute() {
    let startNode = document.getElementById("start-node-id").value;
    let zielNode = document.getElementById("ziel-node-id").value;

    if (!startNode || !zielNode) {
        zeigeFehler("Bitte wähle Start- und Zielpunkt!");
        return;
    }

    console.log(`Starte Dijkstra: Von ${startNode} nach ${zielNode}`);

    fetch(`/api/route?start=${startNode}&ziel=${zielNode}`)
        .then(res => {
            console.log("API Response erhalten, Status:", res.status);
            return res.json();
        })
        .then(routeData => {
            console.log("Route empfangen:", routeData);

            // Prüfen, ob die Route tatsächlich Daten enthält
            if (!routeData || routeData.features.length === 0) {
                zeigeFehler("Keine Route gefunden! Bitte überprüfe die Start- und Zielpunkte.");
                return;
            }

            // Route auf der Karte anzeigen
            zeigeRoute(routeData);
        })
        .catch(error => {
            console.error("Fehler beim Abrufen der Route:", error);
            zeigeFehler("Es ist ein Fehler beim Berechnen der Route aufgetreten. Bitte versuche es erneut.");
        });
}

// Route auf der Karte anzeigen
var routeLayer;

function zeigeRoute(geoJsonData) {
    // Alte Route entfernen
    if (routeLayer) {
        map.removeLayer(routeLayer);
    }

    if (!geoJsonData || geoJsonData.features.length === 0) {
        console.warn("Keine GeoJSON-Daten erhalten.");
        alert(" Keine gültige Route zum Anzeigen.");
        return;
    }

    console.log(" Route wird auf der Karte angezeigt.");

    routeLayer = L.geoJSON(geoJsonData, {
        style: { color: "blue", weight: 5 }
    }).addTo(map);
}


// Alle Punkte löschen
function loeschePunkte() {
    if (startMarker) {
        map.removeLayer(startMarker);
        startMarker = null;
    }
    if (zielMarker) {
        map.removeLayer(zielMarker);
        zielMarker = null;
    }
    if (routeLayer) {
        map.removeLayer(routeLayer);
        routeLayer = null;
    }
    document.getElementById("start-lat").value = "";
    document.getElementById("start-lng").value = "";
    document.getElementById("start-node-id").value = "";
    document.getElementById("ziel-lat").value = "";
    document.getElementById("ziel-lng").value = "";
    document.getElementById("ziel-node-id").value = "";

    console.log("Alle Punkte und Routen gelöscht.");
}
function zeigeFehler(nachricht) {
    document.getElementById("fehlerNachricht").innerText = nachricht;
    let fehlerModal = new bootstrap.Modal(document.getElementById("fehlerModal"));
    fehlerModal.show();
}
document.getElementById("start-node-id").addEventListener("input", function () {
    this.value = this.value.replace(/\D/g, '');
});

document.getElementById("ziel-node-id").addEventListener("input", function () {
    this.value = this.value.replace(/\D/g, '');
});

