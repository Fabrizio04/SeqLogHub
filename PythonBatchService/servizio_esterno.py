import logging

# __name__ prenderà automaticamente il nome del modulo: "servizio_esterno"
logger = logging.getLogger(__name__)

def elabora_dati_secondari():
    logger.info("Avvio elaborazione dal modulo secondario")
    
    for i in range(1, 3):
        logger.debug("Elaborazione sotto-task %s", i)
        
    logger.warning("Completato con piccoli avvisi di performance")