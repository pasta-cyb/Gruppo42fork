# Homework 3

Per avviare il programma eseguire il `main` di `gui.Home` in IntelliJ, dalla cartella principale
del progetto. PostgreSQL deve essere attivo. La connessione è configurata in `database.properties`,
che contiene la password locale ed è escluso da Git.

Per preparare un database vuoto chiamato `ospedale`, eseguire nell'ordine gli script
[01_creazione_tabelle.sql](../../sql/01_creazione_tabelle.sql) e
[02_dati_prova.sql](../../sql/02_dati_prova.sql).

## Accesso

| Login | Password | Ruolo |
| --- | --- | --- |
| admin | admin | Amministratore |
| rossi | rossi | Medico di Cardiologia |
| bianchi | bianchi | Medico di Neurologia |

Le date e ore si inseriscono come `gg/mm/aaaa hh:mm`. I dati vengono salvati dopo ogni operazione.
Con il parametro `--demo` si può usare la versione in memoria, senza salvataggi.

## Diagrammi

- [Classi (schema sintetico)](class-diagram.png) ([sorgente](class-diagram.puml))
- [Login](sequenza-login.png) ([sorgente](sequenza-login.puml))
- [Registrazione ricovero](sequenza-ricovero.png) ([sorgente](sequenza-ricovero.puml))
