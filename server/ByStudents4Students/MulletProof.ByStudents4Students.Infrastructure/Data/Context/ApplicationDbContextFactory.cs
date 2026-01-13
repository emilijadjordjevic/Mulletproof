using Microsoft.EntityFrameworkCore;
using Microsoft.EntityFrameworkCore.Design;
using MulletProof.ByStudents4Students.Common.Config;

namespace MulletProof.ByStudents4Students.Infrastructure.Data.Context
{
    public class ApplicationDbContextFactory : IDesignTimeDbContextFactory<ApplicationDbContext>
    {
        public ApplicationDbContext CreateDbContext(string[] args)
        {
            var optionsBuilder = new DbContextOptionsBuilder<ApplicationDbContext>();

            optionsBuilder.UseNpgsql("Host=localhost;Port=5432;Database=mulletproof_db;Username=mulletproof;Password=Mullettproof1!");

            return new ApplicationDbContext(optionsBuilder.Options);
        }
    }
}