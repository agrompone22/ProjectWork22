package it.unisa.diem.oop.progetto.service;

import it.unisa.diem.oop.progetto.model.*;
import it.unisa.diem.oop.progetto.persistenza.*;
import java.io.*;
import java.nio.file.*;
import java.time.*;
import java.util.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

/** Test integrativi derivati dalla SRS 1.0, gruppo 22, 30/11/2026. */
public class CoperturaRequisitiTest {
    private static final LocalDate DATA = LocalDate.of(2026, 12, 10);
    private static final LocalDateTime RIF = DATA.minusDays(1).atTime(10, 0);
    private static final LocalTime INIZIO = LocalTime.of(9, 0), FINE = LocalTime.of(11, 0);
    private GestorePrenotazioni g;
    private Aula a, b;
    private Docente d, e;

    private static class ArchivioMemoria implements InterfacciaArchivio {
        DatiArchivio dati = new DatiArchivio();
        boolean errore;
        public void salva(DatiArchivio nuovi) throws IOException {
            if (errore) throw new IOException("Errore simulato");
            dati = nuovi;
        }
        public DatiArchivio carica() { return dati; }
    }
    private ArchivioMemoria archivio;

    @BeforeEach
    public void prepara() throws IOException {
        archivio = new ArchivioMemoria();
        g = new GestorePrenotazioni(archivio);
        a = new Aula("A1", "Aula Magna", "F2", 0, 120);
        b = new Aula("B2", "Laboratorio", "F3", 1, 40);
        d = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
        e = new Docente("l.verdi@unisa.it", "Luigi", "Verdi");
        g.aggiungiAula(b); g.aggiungiAula(a);
        g.aggiungiDocente(e); g.aggiungiDocente(d);
        g.salvaArchivio();
    }
    private Prenotazione p(Aula aula, Docente docente, LocalDate data, LocalTime inizio, LocalTime fine) {
        return new Prenotazione(aula, docente, TipoAttivita.LEZIONE, "IS", data, inizio, fine);
    }
    private Prenotazione serie(Aula aula, Docente docente, LocalDate data, LocalDate termine) {
        return new Prenotazione(aula, docente, TipoAttivita.LEZIONE, "IS", data, INIZIO, FINE, termine);
    }
    private void aggiungi(Prenotazione p) { g.aggiungiPrenotazione(p, RIF); }

    // RF1.0, RF1.1, RF1.2, RF1.7; UC01-02, BF2
    @Test public void rf11ModificaCodiceDuplicatoNonAlteraArchivio() {
        assertThrows(IllegalArgumentException.class, () -> g.modificaAula("A1", "b2", "Nuovo", "F9", 3, 10));
        assertEquals("A1", a.getCodice()); assertEquals("Aula Magna", a.getNome());
        assertEquals("F2", a.getEdificio()); assertEquals(0, a.getPiano()); assertEquals(120, a.getCapienza());
        assertEquals(Arrays.asList(a, b), g.getElencoAule()); assertFalse(g.isModificato());
    }
    @Test public void rf17ModificaAulaNonValidaNonAlteraDati() {
        assertThrows(IllegalArgumentException.class, () -> g.modificaAula("A1", "C3", "Nuovo", "F9", 3, 0));
        assertThrows(IllegalArgumentException.class, () -> g.modificaAula("A1", "C3", " ", "F9", 3, 5));
        assertEquals("A1", a.getCodice()); assertEquals("Aula Magna", a.getNome());
        assertEquals(120, a.getCapienza()); assertFalse(g.isModificato());
    }
    @Test public void rf12ModificaSenzaCambioCodiceEIdentificativoInesistente() {
        g.modificaAula("A1", "Nuovo nome", "F4", -1, 1);
        assertEquals("A1", a.getCodice()); assertEquals("Nuovo nome", a.getNome());
        assertEquals("F4", a.getEdificio()); assertEquals(-1, a.getPiano()); assertEquals(1, a.getCapienza());
        assertThrows(IllegalArgumentException.class, () -> g.modificaAula("Z9", "X", "F4", 1, 10));
    }
    @Test public void rf14AulaConPrenotazionePassataNonEliminabile() throws IOException {
        Prenotazione passata = p(a, d, DATA.minusWeeks(1), INIZIO, FINE);
        g.aggiungiPrenotazione(passata, RIF.minusWeeks(2)); g.salvaArchivio();
        assertThrows(IllegalStateException.class, () -> g.rimuoviAula("A1"));
        assertEquals(Arrays.asList(a, b), g.getElencoAule());
        assertEquals(Collections.singletonList(passata), g.getElencoPrenotazioni()); assertFalse(g.isModificato());
    }
    @Test public void rf13RimozioneAulaInesistenteONulla() {
        assertThrows(IllegalArgumentException.class, () -> g.rimuoviAula("Z9"));
        assertThrows(IllegalArgumentException.class, () -> g.rimuoviAula(null));
        assertEquals(2, g.getElencoAule().size()); assertFalse(g.isModificato());
    }
    @Test public void rf15OrdinamentoAuleEDifesaLista() {
        assertEquals(Arrays.asList(a, b), g.getElencoAule());
        assertEquals(Arrays.asList(b, a), g.getElencoAuleOrdinate(Comparator.comparingInt(Aula::getCapienza)));
        assertEquals(Arrays.asList(a, b), g.getElencoAuleOrdinate(null));
        g.getElencoAule().clear(); assertEquals(2, g.getElencoAule().size()); assertFalse(g.isModificato());
    }
    @Test public void rf16FiltriAulePerCodiceEdificioECapienzaLimite() {
        assertEquals(Collections.singletonList(a), g.cercaAule(null, " a1 ", null, 0));
        assertEquals(Collections.singletonList(b), g.cercaAule(null, null, " f3 ", 40));
        assertTrue(g.cercaAule(null, null, "F3", 41).isEmpty());
        assertTrue(g.cercaAule("magna", null, "F3", 0).isEmpty());
        assertEquals(Arrays.asList(a, b), g.cercaAule(" ", null, null, 0)); assertFalse(g.isModificato());
    }

    // RF2.0-2.7; UC06-10, BF3
    @Test public void rf21ModificaEmailDuplicataNonAlteraArchivio() {
        assertThrows(IllegalArgumentException.class, () -> g.modificaDocente(d.getEmail(), "L.VERDI@UNISA.IT", "Nuovo", "Nuovo"));
        assertEquals("m.rossi@unisa.it", d.getEmail()); assertEquals("Mario", d.getNome()); assertEquals("Rossi", d.getCognome());
        assertEquals(Arrays.asList(d, e), g.getElencoDocenti()); assertFalse(g.isModificato());
    }
    @Test public void rf27ModificaDocenteConDatiNonValidi() {
        assertThrows(IllegalArgumentException.class, () -> g.modificaDocente(d.getEmail(), "m.rossi@gmail.com", "Nuovo", "Nuovo"));
        assertThrows(IllegalArgumentException.class, () -> g.modificaDocente(d.getEmail(), "nuova@unisa.it", " ", "Rossi"));
        assertEquals("m.rossi@unisa.it", d.getEmail()); assertEquals("Mario", d.getNome()); assertFalse(g.isModificato());
    }
    @Test public void rf22ModificaAnagraficaSenzaCambioEmail() {
        Prenotazione pren = p(a, d, DATA, INIZIO, FINE); aggiungi(pren);
        g.modificaDocente(d.getEmail(), "Marco", "Bianchi");
        assertEquals("m.rossi@unisa.it", d.getEmail()); assertEquals("Marco", d.getNome()); assertEquals("Bianchi", d.getCognome());
        assertSame(d, g.getElencoPrenotazioni().get(0).getDocente());
        assertThrows(IllegalArgumentException.class, () -> g.modificaDocente("assente@unisa.it", "X", "Y"));
    }
    @Test public void rf24CascataPreservaPrenotazioniAltruiELiberaAule() {
        aggiungi(serie(a, d, DATA, DATA.plusWeeks(2)));
        Prenotazione altra = p(b, e, DATA, INIZIO, FINE); aggiungi(altra);
        g.rimuoviDocente(d.getEmail());
        assertEquals(Collections.singletonList(e), g.getElencoDocenti());
        assertEquals(Collections.singletonList(altra), g.getElencoPrenotazioni());
        assertEquals(Collections.singletonList(a), g.cercaAuleDisponibili(DATA, INIZIO, FINE));
    }
    @Test public void rf23RimozioneDocenteInesistenteONullo() {
        assertThrows(IllegalArgumentException.class, () -> g.rimuoviDocente("assente@unisa.it"));
        assertThrows(IllegalArgumentException.class, () -> g.rimuoviDocente(null));
        assertEquals(2, g.getElencoDocenti().size()); assertFalse(g.isModificato());
    }
    @Test public void rf25OrdinamentoDocentiPerCognomeENomeEAlternativo() {
        Docente anna = new Docente("a.rossi@unisa.it", "Anna", "Rossi"); g.aggiungiDocente(anna);
        assertEquals(Arrays.asList(anna, d, e), g.getElencoDocenti());
        assertEquals(Arrays.asList(anna, e, d), g.getElencoDocentiOrdinati(Comparator.comparing(Docente::getNome)));
        assertEquals(Arrays.asList(anna, d, e), g.getElencoDocentiOrdinati(null));
        g.getElencoDocenti().clear(); assertEquals(3, g.getElencoDocenti().size());
    }
    @Test public void rf26FiltriDocentiPerNomeCombinatiENessunRisultato() {
        assertEquals(Collections.singletonList(d), g.cercaDocenti(" MAR ", "rossi", "@unisa.it"));
        assertEquals(Collections.singletonList(e), g.cercaDocenti("luigi", null, null));
        assertTrue(g.cercaDocenti("Mario", "Verdi", null).isEmpty());
        assertEquals(Arrays.asList(d, e), g.cercaDocenti(null, " ", null)); assertFalse(g.isModificato());
    }

    // RF3.0-3.9; UC11-16, BF0, BF1, BF4
    @Test public void rf30RicercaDisponibilitaNessunaAulaEFasceAdiacenti() {
        aggiungi(p(a, d, DATA, INIZIO, FINE)); aggiungi(p(b, e, DATA, INIZIO, FINE));
        assertTrue(g.cercaAuleDisponibili(DATA, INIZIO, FINE).isEmpty());
        assertEquals(Arrays.asList(a, b), g.cercaAuleDisponibili(DATA, FINE, FINE.plusHours(1)));
        assertEquals(Arrays.asList(a, b), g.cercaAuleDisponibili(DATA.plusDays(1), INIZIO, FINE));
        assertThrows(IllegalArgumentException.class, () -> g.cercaAuleDisponibili(null, INIZIO, FINE));
        assertThrows(IllegalArgumentException.class, () -> g.cercaAuleDisponibili(DATA, INIZIO, INIZIO));
        assertThrows(IllegalArgumentException.class, () -> g.cercaAuleDisponibili(DATA, FINE, INIZIO));
    }
    @Test public void rf31PrenotazioneRegistraTuttiICampi() {
        Prenotazione pren = new Prenotazione(a, d, TipoAttivita.ESAME, "Esame IS", DATA, INIZIO, FINE); aggiungi(pren);
        Prenotazione ottenuta = g.getElencoPrenotazioni().get(0);
        assertSame(a, ottenuta.getAula()); assertSame(d, ottenuta.getDocente());
        assertEquals(TipoAttivita.ESAME, ottenuta.getTipoAttivita()); assertEquals("Esame IS", ottenuta.getDenominazione());
        assertEquals(DATA, ottenuta.getData()); assertEquals(INIZIO, ottenuta.getOraInizio()); assertEquals(FINE, ottenuta.getOraFine());
        assertFalse(ottenuta.isRicorrente()); assertTrue(g.isModificato());
    }
    @Test public void rf31RiferimentiNonRegistratiRifiutati() {
        Aula sconosciuta = new Aula("Z9", "X", "F2", 0, 5);
        Docente sconosciuto = new Docente("x@unisa.it", "X", "Y");
        assertThrows(IllegalArgumentException.class, () -> aggiungi(p(sconosciuta, d, DATA, INIZIO, FINE)));
        assertThrows(IllegalArgumentException.class, () -> aggiungi(p(a, sconosciuto, DATA, INIZIO, FINE)));
        assertTrue(g.getElencoPrenotazioni().isEmpty()); assertFalse(g.isModificato());
    }
    @Test public void rf32RicorrenzaDateEsatteTermineNonAllineato() {
        LocalDate termine = DATA.plusDays(15); aggiungi(serie(a, d, DATA, termine));
        List<Prenotazione> lista = g.getElencoPrenotazioni(); assertEquals(3, lista.size());
        for (int i = 0; i < lista.size(); i++) {
            Prenotazione pren = lista.get(i); assertEquals(DATA.plusWeeks(i), pren.getData());
            assertEquals(termine, pren.getDataFineRicorrenza()); assertSame(a, pren.getAula()); assertSame(d, pren.getDocente());
            assertEquals(INIZIO, pren.getOraInizio()); assertEquals(FINE, pren.getOraFine());
            assertEquals("IS", pren.getDenominazione()); assertEquals(TipoAttivita.LEZIONE, pren.getTipoAttivita());
        }
    }
    @Test public void rf33ConflittoAulaSerieRifiutataIntegralmente() throws IOException {
        Prenotazione esistente = p(a, e, DATA.plusWeeks(1), INIZIO, FINE); aggiungi(esistente); g.salvaArchivio();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> aggiungi(serie(a, d, DATA, DATA.plusWeeks(3))));
        assertTrue(ex.getMessage().contains(DATA.plusWeeks(1).format(Prenotazione.FORMATO_DATA_IT)));
        assertEquals(Collections.singletonList(esistente), g.getElencoPrenotazioni()); assertFalse(g.isModificato());
    }
    @Test public void rf34ConflittoDocenteSerieRifiutataIntegralmente() throws IOException {
        Prenotazione esistente = p(b, d, DATA.plusWeeks(2), INIZIO, FINE); aggiungi(esistente); g.salvaArchivio();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> aggiungi(serie(a, d, DATA, DATA.plusWeeks(3))));
        assertTrue(ex.getMessage().contains(DATA.plusWeeks(2).format(Prenotazione.FORMATO_DATA_IT)));
        assertEquals(Collections.singletonList(esistente), g.getElencoPrenotazioni()); assertFalse(g.isModificato());
    }
    @Test public void rf35IstanteEsattoAmmessoEUnMinutoPrimaRifiutato() {
        LocalDateTime istante = DATA.atTime(INIZIO);
        assertThrows(IllegalArgumentException.class, () -> g.aggiungiPrenotazione(p(a, d, DATA, INIZIO.minusMinutes(1), FINE), istante));
        assertTrue(g.getElencoPrenotazioni().isEmpty()); assertFalse(g.isModificato());
        g.aggiungiPrenotazione(p(a, d, DATA, INIZIO, FINE), istante); assertEquals(1, g.getElencoPrenotazioni().size());
    }
    @Test public void rf35SerieConTermineUgualeAllInizio() {
        g.aggiungiPrenotazione(serie(a, d, DATA, DATA), DATA.atTime(INIZIO));
        assertEquals(1, g.getElencoPrenotazioni().size()); assertTrue(g.getElencoPrenotazioni().get(0).isRicorrente());
    }
    @Test public void rf36OrdinamentoCronologicoEFiltri() {
        Prenotazione tardi = p(a, d, DATA, FINE, FINE.plusHours(1));
        Prenotazione domani = p(a, d, DATA.plusDays(1), INIZIO, FINE);
        Prenotazione presto = p(b, e, DATA, INIZIO, FINE);
        aggiungi(domani); aggiungi(tardi); aggiungi(presto);
        assertEquals(Arrays.asList(presto, tardi, domani), g.getElencoPrenotazioni());
        assertEquals(Arrays.asList(tardi, domani), g.filtraPrenotazioni(a, d));
        assertEquals(Arrays.asList(presto, tardi, domani), g.filtraPrenotazioni(null, null));
        assertTrue(g.filtraPrenotazioni(a, e).isEmpty());
    }
    @Test public void rf38RimuoveUnaSolaOccorrenzaELiberaFascia() {
        aggiungi(serie(a, d, DATA, DATA.plusWeeks(2)));
        List<Prenotazione> prima = g.getElencoPrenotazioni(); g.rimuoviPrenotazione(prima.get(1));
        assertEquals(Arrays.asList(prima.get(0), prima.get(2)), g.getElencoPrenotazioni());
        assertTrue(g.cercaAuleDisponibili(DATA.plusWeeks(1), INIZIO, FINE).contains(a));
        assertFalse(g.cercaAuleDisponibili(DATA, INIZIO, FINE).contains(a));
    }
    @Test public void rf39ConservaPassatoInCorsoEAltraSerie() {
        aggiungi(serie(a, d, DATA, DATA.plusWeeks(3))); aggiungi(serie(b, e, DATA, DATA.plusWeeks(3)));
        Prenotazione rif = g.filtraPrenotazioni(a, d).get(0);
        LocalDateTime conferma = DATA.plusWeeks(1).atTime(10, 0);
        List<Prenotazione> altre = g.filtraPrenotazioni(b, e);
        assertEquals(2, g.individuaOccorrenzeFutureSerie(rif, conferma.toLocalDate(), conferma).size());
        assertEquals(2, g.rimuoviSerieRicorrenteDaData(rif, conferma.toLocalDate(), conferma));
        List<Prenotazione> rimaste = g.filtraPrenotazioni(a, d);
        assertEquals(2, rimaste.size());
        assertEquals(DATA, rimaste.get(0).getData()); assertEquals(DATA.plusWeeks(1), rimaste.get(1).getData());
        assertEquals(altre, g.filtraPrenotazioni(b, e));
        assertTrue(g.cercaAuleDisponibili(DATA.plusWeeks(2), INIZIO, FINE).contains(a));
    }
    @Test public void rf39InizioUgualeAllaConfermaNonEliminato() {
        aggiungi(serie(a, d, DATA, DATA.plusWeeks(1)));
        Prenotazione rif = g.getElencoPrenotazioni().get(0);
        assertEquals(1, g.rimuoviSerieRicorrenteDaData(rif, DATA, DATA.atTime(INIZIO)));
        assertEquals(Collections.singletonList(rif), g.getElencoPrenotazioni());
    }
    @Test public void rf39DataNonValidaONessunaOccorrenzaNonModificaArchivio() throws IOException {
        aggiungi(serie(a, d, DATA, DATA.plusWeeks(1))); g.salvaArchivio();
        List<Prenotazione> prima = g.getElencoPrenotazioni(); Prenotazione rif = prima.get(0);
        assertThrows(IllegalArgumentException.class, () -> g.rimuoviSerieRicorrenteDaData(rif, DATA.minusDays(1), DATA.atTime(8, 0)));
        assertEquals(0, g.rimuoviSerieRicorrenteDaData(rif, DATA.plusWeeks(2), DATA.atTime(8, 0)));
        assertEquals(prima, g.getElencoPrenotazioni()); assertFalse(g.isModificato());
    }
    @Test public void rf39OverloadConDataCorrente() {
        LocalDate futura = LocalDate.now().plusDays(10);
        Prenotazione s = serie(a, d, futura, futura.plusWeeks(2)); g.aggiungiPrenotazione(s);
        assertEquals(3, g.individuaOccorrenzeFutureSerie(s, futura).size());
        assertEquals(1, g.rimuoviSerieRicorrenteDaData(s, futura.plusWeeks(2)));
        g.rimuoviSerieRicorrente(s); assertTrue(g.getElencoPrenotazioni().isEmpty());
    }

    // RF3.10; UC17-18, BF5, NF8 (solo logica, non finestre GUI)
    @Test public void rf310ErroreSalvataggioConservaModificheEPermetteNuovoTentativo() throws IOException {
        aggiungi(p(a, d, DATA, INIZIO, FINE)); archivio.errore = true;
        assertThrows(IOException.class, g::salvaArchivio);
        assertTrue(g.isModificato()); assertEquals(1, g.getElencoPrenotazioni().size()); assertTrue(archivio.dati.getPrenotazioni().isEmpty());
        archivio.errore = false; g.salvaArchivio(); assertFalse(g.isModificato()); assertEquals(1, archivio.dati.getPrenotazioni().size());
    }
    @Test public void rf310CaricamentoCorrottoPreservaSessione(@TempDir Path dir) throws IOException {
        aggiungi(p(a, d, DATA, INIZIO, FINE)); List<Prenotazione> prima = g.getElencoPrenotazioni();
        Path file = dir.resolve("corrotto.obj"); Files.write(file, new byte[]{1, 2, 3});
        assertThrows(IOException.class, () -> g.caricaArchivioDaFile(file.toFile()));
        assertEquals(prima, g.getElencoPrenotazioni()); assertEquals(2, g.getElencoAule().size());
        assertEquals(2, g.getElencoDocenti().size()); assertTrue(g.isModificato());
    }
    @Test public void rf310ImportazioneSostituisceSessioneSoloSalvataggioAggiornaDisco(@TempDir Path dir) throws Exception {
        ArchivioFile locale = new ArchivioFile(dir.resolve("locale.obj").toString());
        ArchivioFile esterno = new ArchivioFile(dir.resolve("esterno.obj").toString());
        GestorePrenotazioni gestore = new GestorePrenotazioni(locale); gestore.aggiungiAula(a); gestore.salvaArchivio();
        Prenotazione nuova = p(b, e, DATA, INIZIO, FINE);
        esterno.salva(new DatiArchivio(Collections.singletonList(b), Collections.singletonList(e), Collections.singletonList(nuova)));
        gestore.caricaArchivioDaFile(new File(esterno.getPercorsoFile()));
        assertEquals(Collections.singletonList(b), gestore.getElencoAule()); assertEquals(Collections.singletonList(e), gestore.getElencoDocenti());
        assertEquals(Collections.singletonList(nuova), gestore.getElencoPrenotazioni()); assertTrue(gestore.isModificato());
        assertEquals(Collections.singletonList(a), locale.carica().getAule()); assertTrue(locale.carica().getPrenotazioni().isEmpty());
        gestore.salvaArchivio(); assertFalse(gestore.isModificato()); assertEquals(Collections.singletonList(b), locale.carica().getAule());
        assertEquals(Collections.singletonList(nuova), locale.carica().getPrenotazioni());
    }
    @Test public void rf310SostituzioneRicollegaRiferimentiCanonici() {
        Aula cloneA = new Aula("A1", "Clone", "F2", 0, 10);
        Docente cloneD = new Docente(d.getEmail(), "Altro", "Nome");
        Prenotazione pren = p(cloneA, cloneD, DATA, INIZIO, FINE);
        g.sostituisciArchivio(new DatiArchivio(Collections.singletonList(a), Collections.singletonList(d), Collections.singletonList(pren)), false);
        assertSame(a, g.getElencoPrenotazioni().get(0).getAula()); assertSame(d, g.getElencoPrenotazioni().get(0).getDocente());
        assertFalse(g.isModificato()); assertThrows(IllegalArgumentException.class, () -> g.sostituisciArchivio(null, true));
        assertEquals(1, g.getElencoAule().size()); assertEquals(1, g.getElencoDocenti().size());
    }
}
