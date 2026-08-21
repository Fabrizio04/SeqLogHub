using Serilog;

// Sostituisci con la tua API Key generata su Seq
const string seqUrl = "http://localhost:5341";
const string apiKey = "";

Log.Logger = new LoggerConfiguration()
    .MinimumLevel.Debug()
    .Enrich.WithProperty("Application", AppDomain.CurrentDomain.FriendlyName)
    .Enrich.WithProperty("Environment", "Development")
    .Enrich.WithProcessName() // Aggiunge la proprietà ProcessName
    .Enrich.WithProcessId()   // Aggiunge la proprietà ProcessId
    .WriteTo.Seq(seqUrl, apiKey: apiKey)
    .CreateLogger();

try
{
    // Prefissiamo il template con il nome dell'app per averlo subito visibile nel testo
    Log.Information("Avvio applicazione Console Tradizionale .NET 10");

    // Simulazione Warning per utilizzo memoria
    Log.Warning("Utilizzo memoria sopra la soglia di guardia: {MemoryUsage}%", 87.5);

    for (int i = 1; i <= 5; i++)
    {
        if (i == 3)
        {
            // Simulazione Warning contestuale al ciclo
            Log.Warning("Rilevato rallentamento nell'elaborazione dell'item {ItemIndex}", i);
        }

        Log.Debug("Elaborazione item {ItemIndex} di {TotalCount}", i, 5);
        await Task.Delay(300);
    }

    // Simulazione Errore
    try
    {
        throw new InvalidOperationException("Simulazione errore nel processo batch");
    }
    catch (Exception ex)
    {
        Log.Error(ex, "Si è verificato un errore durante l'esecuzione del task {TaskId}", "TASK-404");
    }
}
finally
{
    Log.Information("Chiusura applicazione Console Tradizionale");
    await Log.CloseAndFlushAsync();
}