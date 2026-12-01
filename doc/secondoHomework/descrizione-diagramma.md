# Descrizione del diagramma

Il diagramma comprende le classi dei package `gui`, `controller` e `model`.
La GUI passa le richieste al `Controller`, che recupera gli oggetti e usa le operazioni del modello.
I dati sono conservati in memoria dalla classe `Ospedale`.

## Interfaccia grafica

`Home` contiene il login e il `main` del programma. Dopo l'accesso apre la finestra corrispondente
al ruolo dell'utente. Il Controller è lo stesso per tutta l'esecuzione: un logout cambia l'utente,
ma non cancella i dati inseriti.

`Finestra` è la classe astratta con le parti comuni: pulsanti, area degli elenchi, messaggi di errore
e logout. La finestra dell'amministratore e quella del medico la estendono e gestiscono i propri
pulsanti nel metodo `eseguiComando`.

`FinestraAmministratore` contiene le operazioni su pazienti, ricoveri, dimissioni e turni.
Quando si sceglie un paziente o un ricovero da modificare, i campi vengono riempiti con i dati
attuali. Il codice fiscale del paziente non si modifica.

`FinestraMedico` mostra i turni e l'agenda del medico collegato. Permette di registrare una visita
o un intervento e di aggiornare l'esito di una prestazione. Nell'elenco degli esiti compaiono
soltanto le prestazioni del medico che ha effettuato l'accesso.

`ModuloDati` prepara i moduli usati nelle finestre di dialogo. Riceve le etichette e i componenti
Swing, senza conoscere le classi del modello. I tre file `.form` sono associati a `Home`, `Finestra`
e `ModuloDati`; i pulsanti dei due ruoli e i campi dei singoli moduli vengono aggiunti a questi pannelli.

La tabella dei letti è nella classe `Finestra`, quindi è disponibile per entrambi i ruoli.
Il Controller fornisce codice, stanza e stato del letto. Un renderer colora in rosso il codice
quando lo stato è Occupato. Un `Timer` Swing aggiorna la tabella ogni tre secondi e si ferma
quando si passa a un altro elenco o si esce dalla finestra.

## Controller

Nel package `controller` è presente soltanto la classe `Controller`. Questa mantiene i riferimenti
all'ospedale e all'utente corrente. L'utente corrente può essere assente prima dell'accesso
e dopo il logout, perciò l'associazione ha molteplicità 0..1.

I metodi ricevono stringhe, indici ed altri tipi semplici. Gli oggetti del modello non vengono
passati alla GUI: gli elenchi sono restituiti come `List<String>` e i dati per riempire i campi
come array di stringhe. Per la tabella dei letti viene usata una lista di array.

Il Controller controlla anche il ruolo dell'utente. Le operazioni di amministrazione richiedono
un amministratore, mentre agenda, prestazioni ed esiti fanno riferimento al medico corrente.
Le date inserite vengono convertite controllando che siano valide: per esempio, il 31 febbraio
viene rifiutato. Un errore viene mostrato nella GUI tramite un messaggio.

Gli indici si riferiscono agli elenchi mostrati nei menu. Per i letti viene invece usato il codice,
mentre per il reparto si usa il nome. Nel costruttore sono caricati alcuni dati di esempio.

## Modello

Le classi del modello mantengono i compiti del primo homework. `Ospedale` controlla la disponibilità
dei letti e i vincoli sui ricoveri e sulle prestazioni. Questi controlli vengono eseguiti anche
quando una richiesta arriva dal Controller.

Un medico appartiene a un reparto e può avere più turni e prestazioni. Un paziente e un letto
possono essere associati a più ricoveri nel tempo. Un ricovero può comprendere più prestazioni.
Nel calcolo della fine del ricovero si usa la dimissione effettiva, se presente, altrimenti quella prevista.

Nel diagramma i collegamenti rappresentano gli attributi che fanno riferimento ad altre classi.
Sono omessi i getter più semplici e i metodi di inizializzazione dei form.
`TestModel` resta come classe di prova del primo homework; l'avvio dell'applicazione avviene da `Home`.
