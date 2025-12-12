# Routenplaner

Willkommen beim Routenplaner-Projekt!
Diese Java-basierte Anwendung verarbeitet Graph-Daten, bestimmt die nächstgelegenen Knoten und berechnet die kürzesten Wege mit dem Dijkstra-Algorithmus.
### Project Structure

- **`backend/`**:
- `Graph.java`→ Repräsentiert den Graphen und enthält Methoden zur Abfrage von Graph-Eigenschaften.
- `Dijkstra.java`→ Implementiert den Dijkstra-Algorithmus zur Berechnung des kürzesten Pfades zwischen zwei Knoten.
- `ClosestNodeFinder.java`→ Ermittelt den nächstgelegenen Knoten zu einer gegebenen Position.
- `GraphFileReader.java`→ Liest und verarbeitet Graph-Daten aus Dateien.
- `Benchmark.java`→ Dient zur Leistungsmessung (Benchmarking) des Algorithmus.
- `Server.java`→ Ein einfacher Webserver
- **`frontend/`**:
- `index.html`
- `styles.css`
- `script.js`
- `germany.json`

### Voraussetzungen
Stelle sicher, dass die folgende Software auf deinem Rechner installiert ist:
- Java Development Kit (JDK) Version 16.0 oder höher
- Eine Entwicklungsumgebung (IDE) (z. B. IntelliJ IDEA)
- Maven



### **Schritt-für-Schritt Anleitung (IntelliJ IDEA)**
1. **Projekt in IntelliJ IDEA öffnen**
2. **Projekt bauen:**
    - Öffne das **Terminal in IntelliJ** und führe aus:
      ```sh
      mvn clean package
      ```
    - Alternativ kannst du über **Maven → Lifecycle → clean & install** gehen
3. **`Server.java` auswählen:**
    - Navigiere zu `Server.java`
    - Öffne die Datei und stelle sicher, dass `main()` korrekt implementiert ist.
   
4. **Programmargumente hinzufügen:**
    - Gehe zu **Run → Edit Configurations...**
    - Wähle die `Server`-Konfiguration aus.
    - Füge im Feld **"Program arguments"** folgende Werte hinzu:
      ```
      graphPath "C:\Users\YourName\Downloads\germany.fmi\germany.fmi" 
      ```
5. **Speichern & Starten:**
    - Klicke auf **"Apply"**, dann **"OK"**.
    - Starte das Programm mit **Run ▶ oder Shift+F10**.

### **Schritt-für-Schritt Anleitung (CMD/Powershell/Terminal)**

1. **Öffne ein Terminal oder die Eingabeaufforderung (`cmd`).**
2. **Navigiere zum Projektverzeichnis, das die `pom.xml`-Datei enthält.**
3. **Baue das Projekt mit Maven:**
    ```sh
      mvn clean package
      ```
4. **Starte den Server**
    - Falls du Windows (cmd) benutzt:
   ```
    java -jar target/FinalRoutenPlaner-1.0-SNAPSHOT.jar graphPath "C:\\Users\\Assiele Meragi\\Downloads\\germany.fmi\\germany.fmi"
    ```
   - Falls du Linux benutzt:
   ```
    java -jar target/FinalRoutenPlaner-1.0-SNAPSHOT.jar graphPath="/Users/Assiele Meragi/Downloads/germany.fmi/germany.fmi"
    ```
5. Der **Server** ist jetzt unter **localhost:8080** erreichbar!


### Schlussfolgerung

Vielen Dank, dass Sie unser Projekt erkundet haben! Wir hoffen, dass Sie es nützlich finden und dass es Ihren Erwartungen entspricht.

## Mitwirkende

- **Assiele Meragi**  
  Matriculation Number: 3654398  
  Email: st183006@stud.uni-stuttgart.de

- **Eliana Elshani**  
  Matriculation Number: 3682263  
  Email: st184472@stud.uni-stuttgart.de

- **Philipp Roth**  
  Matriculation Number: 3662018 
  
