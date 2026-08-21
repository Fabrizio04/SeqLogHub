import time
import seqlog
import logging
import threading
from pathlib import Path

# Importiamo la funzione dal nostro modulo personalizzato
from servizio_esterno import elabora_dati_secondari

from pathlib import Path

# 1. Silenziamo i log di rete interni
logging.getLogger("urllib3").setLevel(logging.WARNING)
logging.getLogger("requests").setLevel(logging.WARNING)

# 2. Configurazione di Seq
seqlog.log_to_seq(
    server_url="http://localhost:5341",
    api_key="",
    level=logging.DEBUG,
    batch_size=1,
    auto_flush_timeout=1
)

# 3. Proprietà globali
seqlog.set_global_log_properties(
    Application=Path(__file__).resolve().parent.name,
    Environment="Development",
    ThreadId=lambda: threading.get_ident(),
    ThreadName=lambda: threading.current_thread().name
)

# __name__ qui valdrà "__main__" o "program"
logger = logging.getLogger(__name__)

print("Avvio invio log multi-modulo da Python...")

logger.info("Avvio applicazione principale")
logger.info("Avvio dello script per la lavorazione dati")

logger.warning("Attenzione, la connessione al database secondario è lenta")

for i in range(1, 4):
    logger.debug(f"Elaborazione record {i} di 3")
    time.sleep(0.3)

try:
    risultato = 100 / 0
except ZeroDivisionError:
    logger.exception("Errore durante il calcolo della media dati")

logger.info("Operazione completata, chiusura script")

# Chiamiamo il modulo esterno che genererà i propri log
elabora_dati_secondari()

logger.info("Chiusura applicazione principale")

time.sleep(0.5)
logging.shutdown()