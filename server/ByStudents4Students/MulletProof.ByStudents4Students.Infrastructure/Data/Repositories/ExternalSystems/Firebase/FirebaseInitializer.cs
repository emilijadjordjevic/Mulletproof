using FirebaseAdmin;
using Google.Apis.Auth.OAuth2;
using Microsoft.Extensions.Configuration;
using Microsoft.Extensions.Logging;

namespace MulletProof.ByStudents4Students.Infrastructure.Data.Repositories.ExternalSystems.Firebase
{
    public static class FirebaseInitializer
    {
        private static bool _initialized = false;
        private static readonly object _lock = new object();

        public static void Initialize(IConfiguration configuration, ILogger logger)
        {
            lock (_lock)
            {
                if (_initialized)
                {
                    logger.LogInformation("Firebase already initialized");
                    return;
                }

                try
                {
                    var credentialPath = configuration["Firebase:CredentialPath"] ?? "firebase-adminsdk.json";

                    if (!File.Exists(credentialPath))
                    {
                        logger.LogWarning("Firebase credential file not found at {Path}. Push notifications will not work.", credentialPath);
                        return;
                    }

                    if (FirebaseApp.DefaultInstance == null)
                    {
                        var credential = GoogleCredential.FromFile(credentialPath);
                        FirebaseApp.Create(new AppOptions
                        {
                            Credential = credential
                        });

                        logger.LogInformation("Firebase initialized successfully");
                    }

                    _initialized = true;
                }
                catch (Exception ex)
                {
                    logger.LogError(ex, "Failed to initialize Firebase");
                }
            }
        }

        public static bool IsInitialized => _initialized;
    }
}
