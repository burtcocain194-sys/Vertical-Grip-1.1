# Vertical GRIP — Geschlechterfaktoren, Smooth-Charakter-Mesh & Textil-UV-Maps

Erweitert das bestehende Kletter- und Trainingssystem um den versteckten Flexibilitätsfaktor **0,7** für Männer (analog zum bestehenden Kraftfaktor **0,7** für Frauen), verfeinert sämtliche 3D-Charakter-Meshes für einen weichen, organischen Look und stattet alle Kleidungsstile mit generierten, nahtlosen Textil-UV-Maps aus — bei vollständigem Erhalt der bestehenden App-Struktur.

---

## User Review & Critical Decisions

> [!IMPORTANT]
> Da die Rückfragen übersprungen wurden, verwendet der Plan die empfohlenen Standardentscheidungen passend zur bestehenden Spielarchitektur.

- **Geschlechterfaktoren (Empfohlener Standard)**: Frauen behalten den Kraftfaktor `0,7` (bei Flexibilitätsfaktor `1,0`), Männer erhalten den Flexibilitätsfaktor `0,7` (bei Kraftfaktor `1,0`). Beide Faktoren wirken versteckt (die UI zeigt weiterhin volle Skill-Werte 5–100) in der Kletterphysik, der persönlichen Dehngrenze im Training sowie in der effektiven UIAA-Routenbewertung.
- **Smooth-Charakter-Mesh (Empfohlener Standard)**: Erhöhung der Ring-Auflösung auf 20–24 Segmente mit zusätzlichen vertikalen Zwischenringen, durchgängig weichen Vertex-Normalen (`smoothRings`) und abgerundeten, organisch modellierten Formen für Kopf, Nase, Ohren, Torso, Schultern, Gliedmaßen, Hände und Kletterschuhe.
- **Generierte Textil-UV-Maps (Empfohlener Standard)**: Erstellung von 5 nahtlos kachelbaren, farbneutralen Stofftexturen (Feinripp-Strick, Stretch-Lycra, Baumwoll-Jersey, Outdoor-Kletter-Canvas/Ripstop und Nylon-Gurtband) und direktes Mesh-UV-Mapping (`uUseTex = 2`) pro Kleidungsstil, getönt in den jeweiligen Charakterfarben von Julia, Sunny, Johnny und Gary.

---

## 1. Overview & Core Concept

- **Was geändert wird**:
  1. **Symmetrische Geschlechter-Balance**: Neben der weiblichen Kraftskalierung (`0,7`) erhalten männliche Charaktere (Johnny & Gary) einen versteckten Flexibilitätsfaktor von `0,7`, der ihre maximale Beinspreizung, High-Step-Höhe, Überkreuz-Reichweite, High-Foot-Ausdauerentlastung, persönliche Dehngrenze beim Training sowie ihren effektiven Gesamt-Skill beeinflusst.
  2. **Organisch-smoother 3D-Charakter-Look**: Das bisher teilweise facettierte/eckige Low-Poly-Mesh wird durch feinere Ring-Geometrien mit weichen Normalen und sauberen UV-Koordinaten ersetzt.
  3. **Hochwertige Textil-Optik über echte UV-Maps**: Jedes Kleidungsstück (Tanktop, enges Top, T-Shirt, Leggings, Kletterhose, Gurtband) erhält echte Mesh-UVs und eine eigene generierte Stofftextur mit feiner Webstruktur, Falten-Mikrorelief und dezentem Stoff-Sheen.
- **Was unverändert bleibt**: Sämtliche Screens, Navigation, Routen-Katalog, Trainings-Minispiele, Room-Datenbank, Build-Konfiguration, Workflow sowie Charakter-Identitäten, Outfits und Farbpaletten bleiben strukturell exakt erhalten.

---

## 2. User Experience & Visual Design

- **Key User Flows**:
  - Die Bedienung im Career Hub, im 3D-Routenwähler, beim Klettern und in den Trainings-Minispielen bleibt unverändert.
  - Beim Klettern spüren Spieler den Unterschied zwischen weiblichen Kletterinnen (höhere effektive Beweglichkeit bei High-Steps und weiten Tritten, geringere Rohkraft) und männlichen Kletterern (volle Rohkraft, dafür kompakterer High-Step- und Spreiz-Radius durch Faktor `0,7`).
  - Sowohl beim Klettern als auch auf der 3D-Slackline erscheinen die Charaktere deutlich runder, glatter und mit klar erkennbaren Stofftexturen auf Oberteilen, Hosen und Klettergurt.
- **Visual Identity & Theme**:
  - *Ästhetische Richtung*: Naturnahes, modernes Alpin-Design (`FelsgriffTheme` mit `SlateDeep`, `SafetyOrange`, `CarabinerGold`, `AlpinePine`) bleibt unangetastet.
  - *Charakter-Oberflächen & Stoff-Look*:
    - **Feinripp-Strick** für Johnnys weißes Tanktop mit erkennbarer vertikaler Rippenstruktur.
    - **Stretch-Lycra** für Julias enges Top und matte Stretch-Leggings mit sanftem Seidenglanz.
    - **Baumwoll-Jersey** für Garys weinrotes T-Shirt und Sunnys lockeres cremefarbenes Oberteil.
    - **Outdoor-Canvas / Ripstop** für robuste Kletterhosen mit Diagonalwebung.
    - **Nylon-Gurtband** für Hüftgurt und Beinschlaufen.
  - *Smooth Shading & Silhouette*: Weiche Übergänge an Wangen, Kinn, Nasenrücken, Schulterkappen, Bizeps/Unterarm, Oberschenkel/Waden, Zehenbox der Kletterschuhe und Fingern/Daumen.

---

## 3. Key Product Decisions & Trade-Offs

- **Entscheidung 1 — Versteckter Flexibilitätsfaktor analog zum Kraftfaktor**:
  - *Gewählter Ansatz*: Einführung von `Sex.flexibilityFactor` (`0.7f` für `MALE`, `1.0f` für `FEMALE`) und Übergabe an die Kletterphysik sowie `effectiveAverage(strengthFactor, flexibilityFactor)`.
  - *Warum*: Hält die angezeigten UI-Balken (5–100) fair und vergleichbar, spiegelt aber reale physiologische Schwerpunkte konsistent in Reichweite, Trittentlastung, Trainings-Dehngrenze und UIAA-Empfehlung wider.
  - *Verworfene Alternative*: Direkte Kürzung der angezeigten Flexibilitäts-Balken in der UI — verworfen, um die bisherige Logik des versteckten Kraftfaktors exakt zu spiegeln.
- **Entscheidung 2 — Neutrale, kachelbare Stoff-UV-Maps statt vorgefärbter Einzeltexturen**:
  - *Gewählter Ansatz*: 5 neutrale Graustufen-/Struktur-Maps je Stofftyp, die im Shader über echte Mesh-UV-Koordinaten (`uUseTex = 2`) mit der jeweiligen Charakterfarbe multipliziert werden.
  - *Warum*: Bewahrt exakt die definierten Charakterfarben (inkl. Akzenten wie Garys gelbe Hose oder Julias Berry-Top), vermeidet sichtbare Kachelnähte und funktioniert ohne GPU-Overhead sowohl in der Kletter- als auch in der Slackline-Szene.
  - *Verworfene Alternative*: Rein prozedurales World-Space-Sampling — verworfen, da sich dabei Stoffmuster bei Arm- und Beinbewegungen nicht organisch mit der Kleidung mitbewegen.
- **Entscheidung 3 — Verfeinertes prozedurales Smooth-Mesh statt externer 3D-Modelle**:
  - *Gewählter Ansatz*: Erhöhung der Ring- und Höhenunterteilung direkt im bestehenden Mesh-Generator mit durchgängig weichen Normalen und sauberem UV-Unwrapping entlang der Ringe.
  - *Warum*: Hält volle Kompatibilität zur Zwei-Knochen-IK, Muskelgruppen-Skalierung (UA/OA/OS/WD/RU) und dynamischer Haarsimulation bei weiterhin hoher Bildrate.

---

## 4. Technical Architecture & Data Strategy *(Technical Reference)*

- **Komponenten- & Datenfluss-Diagramm**:

```text
┌──────────────────────────────────────────────────────────────────────┐
│                      CareerModels (Sex Factors)                      │
│   FEMALE: strength=0.7, flex=1.0  │  MALE: strength=1.0, flex=0.7   │
└──────────────┬────────────────────────────────────────┬──────────────┘
               │                                        │
               ▼                                        ▼
┌──────────────────────────────┐      ┌────────────────────────────────┐
│   ClimbingPhysicsEngine      │      │   CareerCatalog & ViewModel    │
│ • clampToAnatomy (flex*fF)   │      │ • effectiveAverage(sF, fF)     │
│ • highFootBonus (flex*fF)    │      │ • UIAA-Empfehlung & Bewertung  │
│ • Dehngrenze-Telemetrie      │      └────────────────────────────────┘
└──────────────────────────────┘

┌──────────────────────────────────────────────────────────────────────┐
│              Charakter-Optik & Textil-UV-Pipeline                    │
│                                                                      │
│  Generierte Textil-Drawables (5 Stoff-Maps)                          │
│         │                                                            │
│         ▼                                                            │
│  ClimbingGLRenderer & SlacklineGLRenderer ──► bindUvTex (uUseTex=2)  │
│         │                                           │                │
│         ▼                                           ▼                │
│  CharacterMeshBuilders (Smooth 20-24-Ring Lofts) ──► SOLID_FRAGMENT  │
│  • Weiche Normalen + echte zylindrische (u,v)-Maps  (Falten & Sheen) │
└──────────────────────────────────────────────────────────────────────┘
```

- **Datenmodell & State**:
  - `Sex` erhält zusätzlich `val flexibilityFactor: Float` (`1.0f` weiblich, `0.7f` männlich); `CareerCharacter` exponiert `flexibilityFactor`.
  - `CharacterSkills.effectiveAverage(strengthFactor, flexibilityFactor)` wendet `strengthFactor` auf `muscleAverage` und `flexibilityFactor` auf `gelenkigkeit` an.
  - `ClimbingPhysicsEngine` speichert `flexibilityFactor` neben `strengthFactor` und nutzt beide konsistent bei Anatomie-Grenzen, Ermüdung, Trainings-Telemetrie und Abschlussbericht.
- **Mesh- & Shader-Integration**:
  - Alle Charakter-Meshes in `CharacterMeshBuilders` (`head`, `hair`, `beard`, `torso`, `pelvisGlutes`, `shoulderGirdle`, `sculptedLimb`, `hand`, `clipHand`, `bootUpper`, `bootSole`) werden auf weiche Normalen (`smoothRings = true`), höhere Ring-Auflösung und durchgängige `(u, v)`-Texturkoordinaten aufgerüstet.
  - Beide 3D-Renderer (`ClimbingGLRenderer` und `SlacklineGLRenderer`) laden die 5 generierten Textil-Maps und binden je nach `TopStyle` und `PantsStyle` die passende UV-Textur via `bindUvTex`.
