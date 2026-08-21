using Microsoft.Extensions.Hosting;
using Microsoft.Extensions.Logging;

namespace ConsoleWorkerHost
{
    public class WorkerService(ILogger<WorkerService> logger, IHostApplicationLifetime lifetime) : BackgroundService
    {
        protected override async Task ExecuteAsync(CancellationToken stoppingToken)
        {
            // Con ILogger<T>, SourceContext sarà "WorkerService"
            logger.LogInformation("WorkerService avviato correttamente.");

            logger.LogWarning("Attenzione: rilevato carico elevato su WorkerService!");

            for (int i = 1; i <= 3; i++)
            {
                logger.LogDebug("Host elaborazione ciclo {Step}", i);
                await Task.Delay(400, stoppingToken);
            }

            logger.LogError(new InvalidOperationException("Errore interno nel Worker"), "Eccezione intercettata nel ciclo di execution");

            logger.LogInformation("Task completati. Chiusura in corso...");

            // Ferma l'Host automaticamente per concludere la prova
            lifetime.StopApplication();
        }
    }
}
