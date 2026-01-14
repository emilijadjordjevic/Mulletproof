using Microsoft.Extensions.Configuration;
using Microsoft.Extensions.DependencyInjection;
using MulletProof.ByStudents4Students.Application.Interfaces.Services;
using MulletProof.ByStudents4Students.Infrastructure.Services;

namespace MulletProof.ByStudents4Students.Infrastructure
{
    public static class DependencyInjection
    {
        public static IServiceCollection AddInfrastructure(
            this IServiceCollection services,
            IConfiguration configuration)
        {
            services.AddHttpClient<IProfileImageValidationService, ProfileImageValidationService>(
                client =>
                {
                    client.BaseAddress = new Uri("http://localhost:8000");
                });

            return services;
        }
    }
}
