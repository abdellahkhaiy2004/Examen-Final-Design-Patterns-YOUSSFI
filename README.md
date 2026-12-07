# Expédition de colis : Design Patterns

Exam project (Design Patterns, GLSID, ENSET). A Java system that prepares and tracks parcel shipments between logistics sites.

An `Expedition` carries one `Colis` along an ordered itinerary of `Troncon` (sections between two `Site`s).
Its cost is the sum of the cost of every section, options included.

## Design patterns

| Exam constraint | Pattern | Main classes |
|---|---|---|
| a) interchangeable pricing policies | Strategy | `PolitiqueTarifaire`, `TarifStandard`, `TarifExpress` |
| b) reuse of the legacy calculator (grams, centimes) | Adapter | `AncienCalculateurAdapter` → `AncienCalculateur` |
| c) Préparation → En transit → Livrée | State | `EtatExpedition`, `EtatPreparation`, `EtatEnTransit`, `EtatLivree` |
| d) notification of each successful state change | Observer | `ExpeditionObserver`, `TableauDeBord`, `ServiceInformationClient` |
| e) cumulative options per section (+3 DH, +7 DH) | Decorator | `OptionTroncon`, `SuiviRenforce`, `ManutentionSpeciale` |
| f) logging of every model method call | Aspect (AspectJ) | `JournalisationAspect`, `Journal` |
| g) only the AGENT role can ship or confirm delivery | Aspect (AspectJ) | `SecuriteAspect`, `@RoleRequis`, `SecurityContext` |

The aspects are woven at compile time with the `aspectj-maven-plugin`, so the plain model objects created with `new` are intercepted too.

## Project layout

```
src/main/java/ma/enset/expedition
├── model       domain + Strategy, Adapter, State, Observer, Decorator
├── legacy      legacy calculator (adaptee)
├── observers   dashboard and customer information service
├── securite    roles, connected user, @RoleRequis
├── aspects     logging and access-control aspects
├── ui          JavaFX interface
└── Main.java   console demo (itinerary of figure 1)
```

## Requirements

- JDK 21
- Maven 3.9+

## Run

```bash
mvn test            # unit tests (one test class per constraint)
mvn exec:java       # console demo: Casablanca -> Rabat -> Kénitra
mvn javafx:run      # JavaFX interface
```

Example (figure 1, parcel of 2.5 kg): Casablanca → Rabat, 90 km, standard = 15.95 DH; Rabat → Kénitra, 45 km, express = 20.40 DH; estimated cost = **36.35 DH**.
