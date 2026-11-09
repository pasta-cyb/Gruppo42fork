# Descrizione del class diagram

In questo secondo homework al modello del primo homework sono state aggiunte l'interfaccia grafica (package `gui`) e il controller (package `controller`). L'architettura segue lo schema Boundary - Control - Entity: la GUI comunica solo con il `Controller` e il `Controller` è l'unica classe che usa le classi del `model`. I dati restano in memoria; il database sarà aggiunto nella consegna successiva.

## Package gui

`Home` è la finestra di login e contiene il `main` dell'applicazione. Crea il `Controller` e, dopo l'autenticazione, apre la finestra adatta al ruolo dell'utente.

`Finestra` è una classe astratta con la parte comune alle due finestre principali: una colonna di pulsanti a sinistra, un'area di testo dove vengono mostrati gli elenchi e il pulsante di logout. Contiene anche il metodo `chiediDati`, che mostra un piccolo modulo con etichette e campi dentro una finestra di dialogo. Gli errori segnalati dal modello con `IllegalArgumentException` vengono mostrati all'utente in un messaggio.

`FinestraAmministratore` permette di gestire i pazienti (inserimento e modifica), i ricoveri (inserimento, modifica e dimissione), di cercare i letti disponibili in un reparto, di vedere i pazienti con dimissione prevista in una data e di assegnare i turni ai medici.

`FinestraMedico` permette di consultare i propri turni e l'agenda giornaliera o settimanale, di registrare una prestazione su un ricovero in corso e di inserire o modificare l'esito di una prestazione.

L'interfaccia è volutamente semplice e realizzata con componenti Swing standard.

## Package controller

`Controller` conserva l'`Ospedale` e l'utente che ha effettuato l'accesso (`utenteCorrente`). Le sue operazioni ricevono e restituiscono solo tipi semplici (`String`, `int`, `List<String>`), in modo che la GUI non dipenda dalle classi del modello. Il controller si occupa di:

- convertire le date e le ore inserite come testo;
- ritrovare gli oggetti del modello a partire dal codice (per esempio il codice del letto o il nome del reparto) oppure dalla posizione nell'elenco mostrato nella GUI;
- controllare che l'operazione sia consentita all'utente corrente (amministratore o medico);
- trasformare gli oggetti del modello in righe di testo da mostrare.

Tutti i controlli sui dati restano nel modello, come descritto nel primo homework. Nel costruttore il controller carica alcuni dati iniziali (reparti, stanze, letti, utenti, turni e ricoveri) per poter provare l'applicazione.

## Package model

Il modello è quello del primo homework. Nel diagramma sono riportati gli attributi e i metodi principali usati dal controller. `Ospedale` resta la classe che raccoglie i dati ed esegue i controlli che riguardano più oggetti.

## Relazioni tra i package

- `Home` e `Finestra` hanno un riferimento al `Controller`; `Home` crea `FinestraAmministratore` o `FinestraMedico` in base al ruolo.
- `FinestraAmministratore` e `FinestraMedico` estendono `Finestra`.
- `Controller` ha un'associazione con `Ospedale` e con l'`Utente` corrente (0..1, perché prima del login non c'è nessun utente).
