# SeqLogHub 🚀

**SeqLogHub** è una soluzione dimostrativa per la gestione del logging strutturato e centralizzato su **Seq**, integrando applicazioni multi-stack e multi-linguaggio (**C# / .NET**, **Python** e **Java**).

## 📐 Struttura del Repository

```text
SeqLogHub/
├── ConsoleTradizionale/       # Console App .NET 10 (AOT-compatible) con Serilog nativo
├── ConsoleWorkerHost/         # Console App .NET 10 (AOT-compatible) con Generic Host (IHost & ILogger)
├── PythonBatchService/        # Script Python con seqlog e gestione multi-modulo
├── SpringBootService/         # Java Spring Boot App con SeqLogbackAppender e client HTTP custom
├── docker-compose.yml         # Configurazione Docker Compose per avviare Seq con volume dati
├── SeqLogHub.slnx             # Soluzione unificata di Visual Studio (.NET 9/10+)
├── assets/
├── .gitignore
├── .gitattributes
└── README.md
```

## 🛠️ Tecnologie Utilizzate

- **Piattaforma Logging:** [Seq](https://datalust.co/seq)
- **Containerization:** Docker & Docker Compose
- **.NET (C#):** Serilog (`Serilog.Sinks.Seq`, `Serilog.Extensions.Hosting`, `Serilog.Enrichers.Process`), Native AOT
- **Python:** `seqlog`, `logging`
- **Java:** `Spring Boot`, `Apache Maven`

## 📋 Prerequisiti

Prima di iniziare, assicurati di avere installato:
- **[Docker Desktop](https://www.docker.com/)** (con Docker Compose attivo)
- **[.NET 10 SDK](https://dotnet.microsoft.com/)** (o .NET 9+)
- **[Python 3.10+](https://www.python.org/)**
- **[Java 21+](https://www.java.com/)**

## ⚡ Configurazione e Avvio Rapido

### 1. Avviare Seq con Docker Compose
Dalla radice del repository, avvia l'ambiente Seq preconfigurato:

```bash
docker compose up -d
```
- **Dashboard Web:** `http://localhost:5341`
- **Password Amministratore (verrà richiesta una nuova al primo login):** `PasswordSicura123!`
- **Integrità Dati:** I log e le configurazioni vengono salvati nel volume locale `seq_data`.

> ⚠️ **Nota Autenticazione:** Su Seq, vai in **Settings > API Keys** e abilita il flag *"Require authentication for HTTP/S ingestion"* per bloccare l'invio di log anonimi senza API Key. Genera quindi una nuova **API Key** da usare nei progetti.

---

### 2. Esecuzione Progetti .NET

È possibile aprire la soluzione unica **`SeqLogHub.slnx`** in Visual Studio / Rider oppure eseguire i singoli progetti da riga di comando.

Aggiorna la costante `apiKey` nei file `Program.cs` e avvia la console desiderata:

**Console Tradizionale:**
```bash
cd ConsoleTradizionale
dotnet run
```

**Console Worker Host:**
```bash
cd ConsoleWorkerHost
dotnet run
```

---

### 3. Esecuzione Progetto Python

1. Posizionati nella cartella del servizio Python ed installa la libreria richiesta:
   ```bash
   cd PythonBatchService
   pip install seqlog
   ```

2. Inserisci la tua API Key in `program.py` ed esegui lo script:
   ```bash
   py program.py
   ```

---

### 4. Esecuzione Progetto Java

1. Posizionati nella cartella del servizio Java e compila l'app:
   ```bash
   cd SpringBootService
   mvn clean compile
   ```

2. Inserisci la tua API Key in `SeqLogbackAppender.java` e `logback-spring.xml` ed esegui l'app:
   ```bash
   mvn spring-boot:run
   ```
   Lo swagger è disponibile su http://localhost:8081/swagger-ui/index.html
---

## 🔍 Caratteristiche Principali

- **Arricchimento Dati (Enrichment):** Tracciamento automatico di `Application`, `Environment`, `ProcessId`, `ProcessName` e `SourceContext`.
- **Compatibilità Native AOT:** Utilizzo di proprietà di sistema e tipi primitivi ottimizzati per la compilazione AOT in .NET.
- **Prevenzione Loop Log HTTP in Python:** Isolamento e silenziamento dei logger interni di rete (`urllib3`, `requests`) per evitare loop ricorsivi di invio log.
- **Gestione Multi-Modulo Python:** Mappatura automatica dei moduli Python nel `SourceContext` (`LoggerName`) tramite `logging.getLogger(__name__)`.
- **Client custom HTTP Java:** Appender HTTP/CLEF per Seq (nessuna dipendenza da aggiungere nel pom.xml per evitare problemi di compatibilità tra versioni di librerie di terze parti)

---

## 🖼️ Screenshot esempio

![Seq Dashboard](./assets/seq-dashboard.png)
