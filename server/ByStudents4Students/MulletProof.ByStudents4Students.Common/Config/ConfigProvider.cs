using Microsoft.Extensions.Configuration;

namespace MulletProof.ByStudents4Students.Common.Config
{
    public static class ConfigProvider
    {
        #region ConnectionStrings
        public static string ConnectionString { get; private set; } = string.Empty;

        #endregion

        #region JWT

        public static string JwtKey { get; private set; } = string.Empty;
        public static int JwtExpire { get; private set; } = 0;

        #endregion

        #region SMTP

        public static string SmtpHost { get; private set; } = string.Empty;
        public static int SmtpPort { get; private set; } = 0;
        public static string SmtpUser { get; private set; } = string.Empty;
        public static string SmtpPass { get; private set; } = string.Empty;

        #endregion

        #region AppSettings
        public static string FrontendUrl { get; private set; } = string.Empty;
        public static string FrontendBaseUrl { get; private set; } = string.Empty;
        public static string ApiBaseUrl { get; private set; } = string.Empty;

        #endregion

        #region CORS
        public static string[] AllowUrls { get; private set; } = Array.Empty<string>();

        #endregion

        private static bool _isConfigurationSetUp = false;

        public static void ConfigurationSetup(this IConfiguration configuration)
        {
            if (_isConfigurationSetUp)
            {
                return;
            }

            #region ConnectionStrings

            ConnectionString = configuration.GetConnectionString("DefaultConnection") ?? string.Empty;

            #endregion

            #region JWT

            JwtKey = configuration["JWT:Key"] ?? string.Empty;
            JwtExpire = int.Parse(configuration["JWT:TokenLifetimeInHours"]!);

            #endregion

            #region AppSettings

            FrontendUrl = configuration["AppSettings:FrontendUrl"] ?? string.Empty;
            FrontendBaseUrl = configuration["AppSettings:FrontendBaseUrl"] ?? string.Empty;
            ApiBaseUrl = configuration["AppSettings:ApiBaseUrl"] ?? string.Empty;

            #endregion

            #region SMTP

            SmtpHost = configuration["Smtp:Host"] ?? string.Empty;
            SmtpPort = int.Parse(configuration["Smtp:Port"] ?? "25");
            SmtpUser = configuration["Smtp:User"] ?? string.Empty;
            SmtpPass = configuration["Smtp:Pass"] ?? string.Empty;

            #endregion

            #region CORS 

            IConfigurationSection urlsSection = configuration.GetSection("CORS:Urls");
            IEnumerable<IConfigurationSection> urlsArray = urlsSection.GetChildren();
            AllowUrls = urlsArray.Select(url => url.Value ?? string.Empty).ToArray();

            #endregion

            _isConfigurationSetUp = true;
        }
    }
}