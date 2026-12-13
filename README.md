# ProjectWork22 — Sistema di Gestione Prenotazione Aule

Applicazione desktop sviluppata in **Java / JavaFX** per la gestione delle prenotazioni delle aule universitarie, dei docenti e dell'archiviazione dei dati.  
Progetto realizzato dal **Gruppo 22** nell'ambito dei corsi di *Programmazione ad Oggetti (OOP)* / *Ingegneria del Software* presso il **DIEM — Università degli Studi di Salerno (UNISA)**.

---

## Funzionalità principali

* **Gestione Aule (`AuleView`)**: inserimento, modifica, eliminazione e consultazione delle aule disponibili.
* **Gestione Docenti (`DocentiView`)**: registrazione e gestione dell'anagrafica dei docenti.
* **Gestione Prenotazioni (`PrenotazioniView`)**: creazione, modifica, cancellazione e verifica dei conflitti per le prenotazioni delle aule, distinte per tipologia di attività (`TipoAttivita`).
* **Persistenza su File (`ArchivioView`)**: salvataggio e caricamento dello stato completo dell'archivio (`DatiArchivio`) su file locale tramite serializzazione/persistenza dedicata.

---

## Architettura e Struttura del Repository

Il progetto segue un'architettura modulare basata sul pattern **MVC (Model-View-Controller)** con separazione tra logica di business e livello di persistenza:

```text
ProjectWork22/
├── DOCUMENTAZIONE/
│   ├── Diagramma delle classi/
│   │   └── diagramma delle classi.pdf
│   ├── Documentazione Doxygen/
│   │   └── html/                         # Documentazione navigabile generata con Doxygen
│   ├── Documentazione Requisiti/
│   │   └── SRS_v1.2.docx                 # Software Requirements Specification
│   └── Documento di Design/
│       └── DOCUMENTAZIONE DESIGN - Gruppo 22.pdf
├── src/
│   ├── main/java/it/unisa/diem/oop/progetto/
│   │   ├── App.java                      # Entry-point dell'applicazione JavaFX
│   │   ├── gui/                          # Viste FXML, Controller JavaFX e fogli di stile CSS
│   │   ├── model/                        # Entità di dominio (Aula, Docente, Prenotazione, TipoAttivita)
│   │   ├── persistenza/                  # Gestione salvataggio/caricamento (InterfacciaArchivio, ArchivioFile, DatiArchivio)
│   │   └── service/                      # Logica applicativa e controllo conflitti (GestorePrenotazioni)
│   └── test/java/it/unisa/diem/oop/progetto/
│       ├── model/                        # Unit test sul dominio e contratti
│       ├── persistenza/                  # Test su salvataggio e caricamento file
│       └── service/                      # Test sulla logica di gestione e copertura requisiti
├── Doxyfile                              # Configurazione Doxygen
└── pom.xml                               # Configurazione Maven e dipendenze
```

---

## Requisiti e Installazione

### Prerequisiti
* **Java Development Kit (JDK)** 11 o superiore (con supporto JavaFX)
* **Apache Maven** 3.6+
* *(Opzionale)* IDE con supporto Maven/JavaFX (es. Apache NetBeans, IntelliJ IDEA, Eclipse)

### Avvio dell'applicazione da terminale

1. **Clona il repository:**
   ```bash
   git clone https://github.com/agrompone22/projectwork22.git
   cd projectwork22
   ```

2. **Compila ed esegui tramite Maven:**
   ```bash
   mvn clean javafx:run
   ```
   *(In alternativa, compila il pacchetto con `mvn clean package` ed eseguilo dal tuo IDE tramite la classe `it.unisa.diem.oop.progetto.App`).*

### Esecuzione dei Test

Per lanciare l'intera suite di test unitari (JUnit):
```bash
mvn test
```

---

## Documentazione

Tutta la documentazione tecnica e progettuale è raccolta nella cartella `DOCUMENTAZIONE/`:

* **Specifica dei Requisiti (SRS):** `DOCUMENTAZIONE/Documentazione Requisiti/SRS_v1.2.docx`
* **Documento di Design:** `DOCUMENTAZIONE/Documento di Design/DOCUMENTAZIONE DESIGN - Gruppo 22.pdf`
* **Diagramma delle Classi UML:** `DOCUMENTAZIONE/Diagramma delle classi/diagramma delle classi.pdf`
* **Documentazione del Codice (Doxygen):** apri il file `DOCUMENTAZIONE/Documentazione Doxygen/html/index.html` in un qualsiasi browser per esplorare classi, package, metodi e gerarchie.

---

## Autori

* **Gruppo 22** — Università degli Studi di Salerno (DIEM)
Armando Grompone 	Mat. 0612711554
Luigi Bologna 		Mat. 0612711470
Gennaro Cinelli 		Mat. 0612711578	
Francesco Fabbricatore           Mat. 0612710428
