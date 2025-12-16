Generating a JPG from the PlantUML `class_diagram.puml` file

Prerequisites:
- Java (JRE/JDK) installed and on PATH.
- Graphviz installed (PlantUML uses it to layout diagrams).
- PlantUML JAR (download from https://plantuml.com/download).
- (Optional) ImageMagick (`magick`) if you want to convert PNG -> JPG.

Steps (recommended):

1. Place `class_diagram.puml` in the project folder (already done).
2. Download `plantuml.jar` into the same folder or a known location.

Generate PNG (reliable):
```sh
# from project folder
java -jar plantuml.jar -tpng class_diagram.puml
```
This produces `class_diagram.png`.

Convert PNG -> JPG (if you need JPG):

Windows (ImageMagick):
```powershell
magick convert class_diagram.png class_diagram.jpg
```

Linux/macOS (ImageMagick):
```sh
convert class_diagram.png class_diagram.jpg
```

Direct JPG output (may work depending on PlantUML version):
```sh
java -jar plantuml.jar -tjpg class_diagram.puml
```

Alternative: Use the PlantUML online server to render quickly (paste the `.puml` content into an online PlantUML editor or use the server API). Example using the web editor: https://plantuml.com/plantuml

If you'd like, I can:
- Render and attach a JPG for you (I will need permission to run PlantUML locally or an external renderer), or
- Generate a PNG here and embed it (if you prefer PNG instead of JPG). Let me know which option you prefer.