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

        //#region Cloudinary 

        //public static string CloudinaryCloudName { get; private set; } = string.Empty;
        //public static string CloudinaryApiKey { get; private set; } = string.Empty;
        //public static string CloudinaryApiSecret { get; private set; } = string.Empty;

        //#endregion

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

            //#region Cloudinary

            //CloudinaryCloudName = configuration["Cloudinary:CloudName"] ?? string.Empty;
            //CloudinaryApiKey = configuration["Cloudinary:ApiKey"] ?? string.Empty;
            //CloudinaryApiSecret = configuration["Cloudinary:ApiSecret"] ?? string.Empty;

            //#endregion

            #region CORS 

            IConfigurationSection urlsSection = configuration.GetSection("CORS:Urls");
            IEnumerable<IConfigurationSection> urlsArray = urlsSection.GetChildren();
            AllowUrls = urlsArray.Select(url => url.Value ?? string.Empty).ToArray();

            #endregion

            _isConfigurationSetUp = true;
        }
    }
}