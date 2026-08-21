using ConsoleWorkerHost;
using Microsoft.Extensions.DependencyInjection;
using Microsoft.Extensions.Hosting;
using Serilog;
using Serilog.Formatting.Display;

const string seqUrl = "http://localhost:5341";
const string apiKey = "";

// Creiamo un formatter personalizzato che include il SourceContext davanti al messaggio
// Se SourceContext esiste verrà mostrato [NomeContext]: Messaggio, altrimenti solo il Messaggio
//var templateFormatter = new MessageTemplateTextFormatter(
//    "{Timestamp:HH:mm:ss} [{Level:u3}] {SourceContext}: {Message:lj}{NewLine}{Exception}"
//);

Log.Logger = new LoggerConfiguration()
    .MinimumLevel.Debug()
    .Enrich.WithProperty("Application", AppDomain.CurrentDomain.FriendlyName)
    .Enrich.WithProperty("Environment", "Development")
    .Enrich.WithProcessName() // Aggiunge la proprietà ProcessName
    .Enrich.WithProcessId()   // Aggiunge la proprietà ProcessId
    .Enrich.FromLogContext() // Aggiunge automaticamente il SourceContext (nome classe/servizio)
    .WriteTo.Seq(seqUrl, apiKey: apiKey)
    .CreateLogger();

try
{
    Log.Information("Avvio dell'Host Container...");

    var host = Host.CreateDefaultBuilder(args)
        .UseSerilog()
        .ConfigureServices((hostContext, services) =>
        {
            services.AddHostedService<WorkerService>();
        })
        .Build();

    await host.RunAsync();
}
catch (Exception ex)
{
    Log.Fatal(ex, "L'applicazione Host è terminata in modo inaspettato");
}
finally
{
    await Log.CloseAndFlushAsync();
}