# Homework 2 - Interfaccia grafica e controller

Per avviare l'applicazione eseguire il `main` di `gui.Home` in IntelliJ IDEA.

## Contenuto

- [Class diagram di dettaglio](class-diagram.png), anche in [SVG](class-diagram.svg) e [PlantUML](class-diagram.puml)
- [Descrizione delle classi e dei collegamenti](descrizione-diagramma.md)
- [Package gui](../../src/main/java/gui)
- [Controller](../../src/main/java/controller/Controller.java)

I form `Home.form`, `Finestra.form` e `ModuloDati.form` si aprono con il plugin Swing UI Designer.
`Finestra.form` contiene la parte comune alle finestre dell'amministratore e del medico.
I sorgenti Java comprendono il codice di inizializzazione dei form, così il progetto si può
compilare anche con Maven. Per aggiornare il layout dal Designer usare la generazione in
**Java source files** nelle impostazioni del GUI Designer.

## Utenti di prova

| Login | Password | Ruolo |
| --- | --- | --- |
| admin | admin | Amministratore |
| rossi | rossi | Medico di Cardiologia |
| bianchi | bianchi | Medico di Neurologia |

I dati restano in memoria durante l'esecuzione, anche dopo un logout. Chiudendo e riavviando
l'applicazione vengono ricaricati i dati di esempio.

## Funzioni

L'amministratore può inserire e modificare pazienti e ricoveri, registrare le dimissioni,
cercare letti liberi, consultare le dimissioni previste e assegnare turni ai medici.
Il medico può consultare i propri turni e l'agenda, registrare prestazioni sui ricoveri aperti
o programmati e inserire o modificare l'esito delle proprie prestazioni concluse.

**Situazione letti** mostra i posti letto del reparto: i codici dei letti occupati sono rossi.
La tabella si aggiorna ogni tre secondi. **Letti disponibili** permette invece di cercare
la disponibilità in una data e ora inserite dall'utente.

Le date e ore si scrivono nel formato `gg/mm/aaaa hh:mm`, le sole date come `gg/mm/aaaa`
e le ore dei turni come `hh:mm`. La dimissione effettiva è facoltativa nel modulo di modifica.

Il pulsante Logout e la chiusura della finestra del ruolo riportano alla schermata di login.
La chiusura della schermata di login termina l'applicazione.
