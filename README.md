# Lagerlogistik

Desktop-Anwendung zur Verwaltung von Lagerbeständen (JavaFX + SQLite).

## Voraussetzungen

- Java JDK 20 oder neuer
- Maven (oder IntelliJ IDEA, das Maven mitbringt)
- Internetverbindung beim ersten Start (Maven lädt JavaFX und den SQLite-Treiber)

## Starten

**IntelliJ IDEA**

1. Ordner `Lagerlogistik` über *File → Open* öffnen.
2. Im Maven-Fenster rechts *Plugins → javafx → javafx:run* doppelklicken.

**Kommandozeile**
s
```bash
cd Lagerlogistik
mvn clean javafx:run
```

Die Anwendung immer aus dem Projektordner starten, da dort die Datenbank `database.db` liegt.