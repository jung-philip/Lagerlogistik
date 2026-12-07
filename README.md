# Lagerlogistik (JavaFX + SQLite)

Eine schlanke Desktop-Anwendung zur Verwaltung von Lagerbeständen auf Basis von **JavaFX** und **SQLite**. Artikel werden über eine Artikelnummer (**SKU**), eine **Artikelbezeichnung** und eine **Menge** erfasst, aktualisiert und in einer übersichtlichen Liste angezeigt.

## Funktionen

- **Bestand erfassen & aktualisieren:** Eingabe von SKU, Artikelbezeichnung und Menge über das Formular und Speichern per Button oder `Enter`-Taste.
- **Persistente Speicherung:** Lokale Speicherung aller Artikeldaten in einer SQLite-Datenbank (`lager.db`).
- **Live-Aktualisierung:** Automatische Aktualisierung der Bestandsliste (`ListView`) nach jeder Buchung.
- **Fehlerbehandlung:** Visuelle Fehlermeldungen (`Alert`-Dialoge) bei unvollständigen Eingaben, ungültigen Zahlenwerten oder Datenbankfehlern.
- **Komfortable Bedienung:** Übernahme von SKU und Bezeichnung durch Klick auf einen Eintrag in der Liste sowie sauberes Schließen der Datenbankverbindung beim Beenden der App.

## Projektstruktur

```text
src/main/java/org/example/lager/
├── StorageApp.java   # JavaFX-Frontend und UI-Steuerung
└── Database.java     # SQLite-Zugriff und Tabellenverwaltung
